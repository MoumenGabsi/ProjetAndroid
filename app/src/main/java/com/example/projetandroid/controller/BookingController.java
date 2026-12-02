package com.example.projetandroid.controller;

import android.content.Context;

import com.example.projetandroid.R;
import com.example.projetandroid.dao.BookingDao;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.dao.RideDao;
import com.example.projetandroid.model.Booking;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;

import java.util.List;
import java.util.UUID;

/** Contrôleur : réservations (règles sur les places disponibles). */
public class BookingController {
    private final BookingDao bookingDao;
    private final RideDao rideDao;

    public BookingController(Context context) {
        bookingDao = new BookingDao(context);
        rideDao = new RideDao(context);
    }

    /** @return 0 si OK, sinon l'id du message d'erreur. */
    public int book(Ride ride, User passenger, int seats) {
        if (!passenger.isStudent()) return R.string.err_not_student; // seuls les étudiants réservent
        long passengerId = passenger.getId();
        if (ride.getDriverId() == passengerId) return R.string.err_own_ride;
        if (seats < 1 || seats > ride.getSeatsLeft()) return R.string.err_no_seats;
        if (bookingDao.hasActiveBooking(ride.getId(), passengerId)) return R.string.err_already_booked;
        Booking booking = new Booking(ride.getId(), passengerId, seats);
        booking.setRemoteKey(UUID.randomUUID().toString());
        bookingDao.insert(booking);
        FirebaseSync.pushBooking(bookingDao.findByRemoteKey(booking.getRemoteKey()));
        // Les places sont bloquées dès la demande, puis libérées en cas de refus/annulation.
        rideDao.updateSeatsLeft(ride.getId(), ride.getSeatsLeft() - seats);
        FirebaseSync.updateSeats(ride.getRemoteKey(), ride.getSeatsLeft() - seats);
        return 0;
    }

    public void accept(Booking b) {
        if (Booking.PENDING.equals(b.getStatus())) {
            bookingDao.updateStatus(b.getId(), Booking.ACCEPTED);
            FirebaseSync.updateBookingStatus(b.getRemoteKey(), Booking.ACCEPTED);
        }
    }

    public void refuse(Booking b) { release(b, Booking.REFUSED); }

    public void cancel(Booking b) { release(b, Booking.CANCELLED); }

    private void release(Booking b, String status) {
        if (Booking.REFUSED.equals(b.getStatus()) || Booking.CANCELLED.equals(b.getStatus())) return;
        bookingDao.updateStatus(b.getId(), status);
        FirebaseSync.updateBookingStatus(b.getRemoteKey(), status);
        Ride r = rideDao.findById(b.getRideId());
        if (r != null) {
            rideDao.updateSeatsLeft(r.getId(), r.getSeatsLeft() + b.getSeats());
            FirebaseSync.updateSeats(r.getRemoteKey(), r.getSeatsLeft() + b.getSeats());
        }
    }

    public List<Booking> forRide(long rideId) { return bookingDao.findByRide(rideId); }
    public List<Booking> forPassenger(long passengerId) { return bookingDao.findByPassenger(passengerId); }
    public int countByStatus(String s) { return bookingDao.countByStatus(s); }
}
