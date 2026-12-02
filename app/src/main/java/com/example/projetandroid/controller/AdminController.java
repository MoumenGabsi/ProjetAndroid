package com.example.projetandroid.controller;

import android.content.Context;
import android.database.Cursor;

import com.example.projetandroid.dao.BookingDao;
import com.example.projetandroid.dao.RideDao;
import com.example.projetandroid.dao.UserDao;
import com.example.projetandroid.model.Booking;
import com.example.projetandroid.model.User;

/** Contrôleur de l'administrateur : gestion des utilisateurs et statistiques. */
public class AdminController {
    private final UserDao userDao;
    private final RideDao rideDao;
    private final BookingDao bookingDao;

    public AdminController(Context context) {
        userDao = new UserDao(context);
        rideDao = new RideDao(context);
        bookingDao = new BookingDao(context);
    }

    public Cursor studentsCursor() { return userDao.getAllStudentsCursor(); }
    public User getUser(long id) { return userDao.findById(id); }

    public void toggleBlock(long id) {
        User u = userDao.findById(id);
        if (u != null && !u.isAdmin()) userDao.setBlocked(id, !u.isBlocked());
    }

    public void deleteUser(long id) {
        User u = userDao.findById(id);
        if (u != null && !u.isAdmin()) userDao.delete(id);
    }

    /** Statistiques : [étudiants, conducteurs, trajets, en attente, acceptées, refusées, annulées]. */
    public int[] stats() {
        return new int[]{
                userDao.countByRole(User.ROLE_STUDENT), userDao.countByRole(User.ROLE_DRIVER), rideDao.count(),
                bookingDao.countByStatus(Booking.PENDING), bookingDao.countByStatus(Booking.ACCEPTED),
                bookingDao.countByStatus(Booking.REFUSED), bookingDao.countByStatus(Booking.CANCELLED)};
    }
}
