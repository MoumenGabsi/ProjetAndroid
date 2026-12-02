package com.example.projetandroid.dao;

import android.content.Context;
import android.util.Log;

import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;
import com.example.projetandroid.util.PasswordUtil;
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
                User driver = userDao.findByEmail(email);
                long driverId;
                if (driver == null) {
                    // Conducteur inscrit sur un autre téléphone : profil public seulement
                    User u = new User(s.child("driverName").getValue(String.class), email,
                            PasswordUtil.hash(UUID.randomUUID().toString()),
                            s.child("driverPhone").getValue(String.class), User.ROLE_STUDENT);
                    driverId = userDao.insert(u);
                } else {
                    driverId = driver.getId();
                }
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
            if (onDone != null) onDone.run();
        }).addOnFailureListener(e -> Log.w(TAG, "pull", e));
    }
}
