package com.example.projetandroid.dao;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.projetandroid.R;
import com.example.projetandroid.model.Booking;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;
import com.example.projetandroid.util.NotificationHelper;
import com.example.projetandroid.util.PasswordUtil;
import com.example.projetandroid.util.SessionManager;
import com.example.projetandroid.view.MyBookingsActivity;
import com.example.projetandroid.view.RideDetailActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * DAO distant : synchronise les trajets avec Firebase Realtime Database.
 * SQLite reste la source locale (DAO locaux) ; Firebase permet de partager
 * les trajets entre plusieurs téléphones.
 *
 * Structure distante : /rides/{remoteKey} = {departure, destination, date, time,
 * seatsTotal, seatsLeft, price, driverName, driverEmail, driverPhone, deleted}
 */
public final class FirebaseSync {
    private static final String TAG = "FirebaseSync";
    private static final String DB_URL =
            "https://covoit-etudiant-default-rtdb.europe-west1.firebasedatabase.app";

    private FirebaseSync() { }

    private static DatabaseReference rides() {
        return FirebaseDatabase.getInstance(DB_URL).getReference("rides");
    }

    /** Publie (ou republie) un trajet local vers Firebase. */
    public static void pushRide(Ride r) {
        if (r == null || r.getRemoteKey() == null) return;
        Map<String, Object> m = new HashMap<>();
        m.put("departure", r.getDeparture());
        m.put("destination", r.getDestination());
        m.put("date", r.getDate());
        m.put("time", r.getTime());
        m.put("seatsTotal", r.getSeatsTotal());
        m.put("seatsLeft", r.getSeatsLeft());
        m.put("price", r.getPrice());
        m.put("driverName", r.getDriverName());
        m.put("driverEmail", r.getDriverEmail());
        m.put("driverPhone", r.getDriverPhone());
        m.put("deleted", false);
        rides().child(r.getRemoteKey()).setValue(m)
                .addOnFailureListener(e -> Log.w(TAG, "pushRide", e));
    }

    public static void updateSeats(String key, int seatsLeft) {
        if (key == null) return;
        rides().child(key).child("seatsLeft").setValue(seatsLeft);
    }

    /** Suppression logique : les autres téléphones suppriment le trajet au prochain pull. */
    public static void deleteRide(String key) {
        if (key == null) return;
        rides().child(key).child("deleted").setValue(true);
    }

    /**
     * Récupère tous les trajets distants et met à jour la base SQLite :
     * insertion des nouveaux trajets, mise à jour des places, suppression des trajets supprimés.
     * Envoie aussi les trajets locaux absents de Firebase (ex. trajets de démonstration).
     */
    public static void pull(Context context, Runnable onDone) {
        Context app = context.getApplicationContext();
        rides().get().addOnSuccessListener(snapshot -> {
            RideDao rideDao = new RideDao(app);
            UserDao userDao = new UserDao(app);
            for (DataSnapshot s : snapshot.getChildren()) {
                String key = s.getKey();
                Ride local = rideDao.findByRemoteKey(key);
                boolean deleted = Boolean.TRUE.equals(s.child("deleted").getValue(Boolean.class));
                if (deleted) {
                    if (local != null) rideDao.delete(local.getId());
                    continue;
                }
                Integer seatsLeft = s.child("seatsLeft").getValue(Integer.class);
                if (local != null) {
                    if (seatsLeft != null && seatsLeft != local.getSeatsLeft()) {
                        rideDao.updateSeatsLeft(local.getId(), seatsLeft);
                    }
                    continue;
                }
                String email = s.child("driverEmail").getValue(String.class);
                if (email == null) continue;
                long driverId = ensureUser(userDao, email, s.child("driverName").getValue(String.class),
                        s.child("driverPhone").getValue(String.class), User.ROLE_DRIVER);
                Integer total = s.child("seatsTotal").getValue(Integer.class);
                Double price = s.child("price").getValue(Double.class);
                Ride r = new Ride(driverId, s.child("departure").getValue(String.class),
                        s.child("destination").getValue(String.class), s.child("date").getValue(String.class),
                        s.child("time").getValue(String.class), total == null ? 1 : total,
                        price == null ? 0 : price);
                if (seatsLeft != null) r.setSeatsLeft(seatsLeft);
                r.setRemoteKey(key);
                rideDao.insert(r);
            }
            // Trajets locaux jamais envoyés (données initiales, publication hors-ligne)
            for (Ride r : rideDao.findAll()) {
                if (r.getRemoteKey() != null && !snapshot.hasChild(r.getRemoteKey())) pushRide(r);
            }
            // Puis les réservations (elles dépendent des trajets)
            bookings().get().addOnSuccessListener(bs -> {
                syncBookings(app, bs);
                if (onDone != null) onDone.run();
            }).addOnFailureListener(e -> {
                Log.w(TAG, "pull bookings", e);
                if (onDone != null) onDone.run();
            });
        }).addOnFailureListener(e -> Log.w(TAG, "pull", e));
    }

    // ------------------------------------------------------------------
    // Réservations : /bookings/{remoteKey} = {rideKey, seats, status,
    //                passengerName, passengerEmail, passengerPhone}
    // ------------------------------------------------------------------

    private static DatabaseReference bookings() {
        return FirebaseDatabase.getInstance(DB_URL).getReference("bookings");
    }

    public static void pushBooking(Booking b) {
        if (b == null || b.getRemoteKey() == null || b.getRideRemoteKey() == null) return;
        Map<String, Object> m = new HashMap<>();
        m.put("rideKey", b.getRideRemoteKey());
        m.put("seats", b.getSeats());
        m.put("status", b.getStatus());
        m.put("passengerName", b.getPassengerName());
        m.put("passengerEmail", b.getPassengerEmail());
        m.put("passengerPhone", b.getPassengerPhone());
        bookings().child(b.getRemoteKey()).setValue(m)
                .addOnFailureListener(e -> Log.w(TAG, "pushBooking", e));
    }

    public static void updateBookingStatus(String key, String status) {
        if (key == null) return;
        bookings().child(key).child("status").setValue(status);
    }

    /**
     * Fusionne les réservations distantes dans SQLite et notifie l'utilisateur connecté :
     * conducteur → « nouvelle réservation » ; passager → « réservation acceptée / refusée ».
     */
    private static void syncBookings(Context app, DataSnapshot snapshot) {
        RideDao rideDao = new RideDao(app);
        BookingDao bookingDao = new BookingDao(app);
        UserDao userDao = new UserDao(app);
        long me = new SessionManager(app).getUserId();

        for (DataSnapshot s : snapshot.getChildren()) {
            String rideKey = s.child("rideKey").getValue(String.class);
            String status = s.child("status").getValue(String.class);
            String email = s.child("passengerEmail").getValue(String.class);
            if (rideKey == null || status == null || email == null) continue;
            Ride ride = rideDao.findByRemoteKey(rideKey);
            if (ride == null) continue; // trajet supprimé ou inconnu

            Booking local = bookingDao.findByRemoteKey(s.getKey());
            if (local == null) {
                long passengerId = ensureUser(userDao, email,
                        s.child("passengerName").getValue(String.class),
                        s.child("passengerPhone").getValue(String.class), User.ROLE_STUDENT);
                Integer seats = s.child("seats").getValue(Integer.class);
                Booking b = new Booking(ride.getId(), passengerId, seats == null ? 1 : seats);
                b.setStatus(status);
                b.setRemoteKey(s.getKey());
                bookingDao.insert(b);
                if (ride.getDriverId() == me && Booking.PENDING.equals(status)) {
                    NotificationHelper.show(app, app.getString(R.string.notif_new_booking_title),
                            app.getString(R.string.notif_new_booking_text,
                                    s.child("passengerName").getValue(String.class), ride.getRoute()),
                            new Intent(app, RideDetailActivity.class)
                                    .putExtra(RideDetailActivity.EXTRA_RIDE_ID, ride.getId()));
                }
            } else if (!status.equals(local.getStatus())) {
                bookingDao.updateStatus(local.getId(), status);
                if (local.getPassengerId() == me) {
                    if (Booking.ACCEPTED.equals(status)) {
                        NotificationHelper.show(app, app.getString(R.string.notif_accepted_title),
                                app.getString(R.string.notif_accepted_text, ride.getRoute()),
                                new Intent(app, MyBookingsActivity.class));
                    } else if (Booking.REFUSED.equals(status)) {
                        NotificationHelper.show(app, app.getString(R.string.notif_refused_title),
                                app.getString(R.string.notif_refused_text, ride.getRoute()),
                                new Intent(app, MyBookingsActivity.class));
                    }
                }
            }
        }
        // Réservations locales jamais envoyées
        for (Booking b : bookingDao.findAll()) {
            if (b.getRemoteKey() != null && !snapshot.hasChild(b.getRemoteKey())) pushBooking(b);
        }
    }

    /** Retourne l'id local de l'utilisateur, en créant un profil public s'il vient d'un autre téléphone. */
    private static long ensureUser(UserDao userDao, String email, String name, String phone, String role) {
        User u = userDao.findByEmail(email);
        if (u != null) return u.getId();
        return userDao.insert(new User(name, email,
                PasswordUtil.hash(UUID.randomUUID().toString()), phone, role));
    }
}
