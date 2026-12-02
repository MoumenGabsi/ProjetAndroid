package com.example.projetandroid.controller;

import android.content.Context;

import com.example.projetandroid.R;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.dao.RideDao;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;

import java.util.List;
import java.util.UUID;

/** Contrôleur : publication, recherche et suppression de trajets. */
public class RideController {
    private final RideDao rideDao;

    public RideController(Context context) { rideDao = new RideDao(context); }

    /** @return 0 si OK, sinon l'id du message d'erreur. */
    public int publish(User driver, String from, String to, String date, String time, String seats, String price) {
        if (from.isEmpty() || to.isEmpty() || date.isEmpty() || time.isEmpty() || seats.isEmpty() || price.isEmpty())
            return R.string.err_fields;
        if (!driver.isDriver()) return R.string.err_not_driver; // seuls les conducteurs publient
        long driverId = driver.getId();
        int nb;
        double p;
        try {
            nb = Integer.parseInt(seats);
            p = Double.parseDouble(price);
        } catch (NumberFormatException e) {
            return R.string.err_number;
        }
        if (nb < 1 || nb > 8 || p < 0) return R.string.err_number;
        Ride ride = new Ride(driverId, from.trim(), to.trim(), date, time, nb, p);
        ride.setRemoteKey(UUID.randomUUID().toString());
        rideDao.insert(ride);
        // Synchronisation distante (Firebase)
        FirebaseSync.pushRide(rideDao.findByRemoteKey(ride.getRemoteKey()));
        return 0;
    }

    public List<Ride> search(String q) { return rideDao.search(q); }
    public List<Ride> myRides(long driverId) { return rideDao.findByDriver(driverId); }
    public List<Ride> all() { return rideDao.findAll(); }
    public Ride get(long id) { return rideDao.findById(id); }
    public void delete(long id) {
        Ride r = rideDao.findById(id);
        rideDao.delete(id);
        if (r != null) FirebaseSync.deleteRide(r.getRemoteKey());
    }
    public int count() { return rideDao.count(); }
}
