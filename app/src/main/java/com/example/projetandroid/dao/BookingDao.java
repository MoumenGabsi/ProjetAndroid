package com.example.projetandroid.dao;

import static com.example.projetandroid.dao.DbHelper.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.projetandroid.model.Booking;

import java.util.ArrayList;
import java.util.List;

/** DAO : opérations SQLite sur la table bookings. */
public class BookingDao {
    private static final String SELECT_JOIN = "SELECT b.*, u." + U_NAME + " AS p_name, u." + U_PHONE + " AS p_phone, u." + U_EMAIL + " AS p_email, r." + R_REMOTE_KEY + " AS r_key, "
            + "r." + R_DEPARTURE + " || ' → ' || r." + R_DESTINATION + " AS route, r." + R_DATE + " AS r_date, "
            + "r." + R_DRIVER + " AS r_driver"
            + " FROM " + TABLE_BOOKINGS + " b"
            + " JOIN " + TABLE_USERS + " u ON b." + B_PASSENGER + " = u." + U_ID
            + " JOIN " + TABLE_RIDES + " r ON b." + B_RIDE + " = r." + R_ID;

    private final SQLiteDatabase db;

    public BookingDao(Context context) {
        db = DbHelper.getInstance(context).getWritableDatabase();
    }

    public long insert(Booking b) {
        ContentValues v = new ContentValues();
        v.put(B_RIDE, b.getRideId()); v.put(B_PASSENGER, b.getPassengerId());
        v.put(B_SEATS, b.getSeats()); v.put(B_STATUS, b.getStatus());
        v.put(B_REMOTE_KEY, b.getRemoteKey());
        return db.insert(TABLE_BOOKINGS, null, v);
    }

    public int updateStatus(long id, String status) {
        ContentValues v = new ContentValues();
        v.put(B_STATUS, status);
        return db.update(TABLE_BOOKINGS, v, B_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public Booking findByRemoteKey(String key) {
        List<Booking> l = list(SELECT_JOIN + " WHERE b." + B_REMOTE_KEY + " = ?", new String[]{key});
        return l.isEmpty() ? null : l.get(0);
    }

    public List<Booking> findAll() {
        return list(SELECT_JOIN, null);
    }

    public List<Booking> findByRide(long rideId) {
        return list(SELECT_JOIN + " WHERE b." + B_RIDE + " = ? ORDER BY b." + B_ID + " DESC",
                new String[]{String.valueOf(rideId)});
    }

    public List<Booking> findByPassenger(long passengerId) {
        return list(SELECT_JOIN + " WHERE b." + B_PASSENGER + " = ? ORDER BY r." + R_DATE,
                new String[]{String.valueOf(passengerId)});
    }

    public boolean hasActiveBooking(long rideId, long passengerId) {
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_BOOKINGS + " WHERE " + B_RIDE + " = ? AND "
                + B_PASSENGER + " = ? AND " + B_STATUS + " IN ('PENDING','ACCEPTED')",
                new String[]{String.valueOf(rideId), String.valueOf(passengerId)})) {
            return c.moveToFirst();
        }
    }

    public int countByStatus(String status) {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKINGS + " WHERE " + B_STATUS + " = ?",
                new String[]{status})) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }

    private List<Booking> list(String sql, String[] args) {
        List<Booking> result = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Booking b = new Booking();
                b.setId(c.getLong(c.getColumnIndexOrThrow(B_ID)));
                b.setRideId(c.getLong(c.getColumnIndexOrThrow(B_RIDE)));
                b.setPassengerId(c.getLong(c.getColumnIndexOrThrow(B_PASSENGER)));
                b.setSeats(c.getInt(c.getColumnIndexOrThrow(B_SEATS)));
                b.setStatus(c.getString(c.getColumnIndexOrThrow(B_STATUS)));
                b.setPassengerName(c.getString(c.getColumnIndexOrThrow("p_name")));
                b.setPassengerPhone(c.getString(c.getColumnIndexOrThrow("p_phone")));
                b.setRideRoute(c.getString(c.getColumnIndexOrThrow("route")));
                b.setRideDate(c.getString(c.getColumnIndexOrThrow("r_date")));
                b.setDriverId(c.getLong(c.getColumnIndexOrThrow("r_driver")));
                b.setPassengerEmail(c.getString(c.getColumnIndexOrThrow("p_email")));
                b.setRideRemoteKey(c.getString(c.getColumnIndexOrThrow("r_key")));
                b.setRemoteKey(c.getString(c.getColumnIndexOrThrow(B_REMOTE_KEY)));
                result.add(b);
            }
        }
        return result;
    }
}
