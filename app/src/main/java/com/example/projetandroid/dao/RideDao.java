package com.example.projetandroid.dao;

import static com.example.projetandroid.dao.DbHelper.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.projetandroid.model.Ride;

import java.util.ArrayList;
import java.util.List;

/** DAO : opérations SQLite sur la table rides. */
public class RideDao {
    private static final String SELECT_JOIN = "SELECT r.*, u." + U_NAME + " AS driver_name, u." + U_PHONE
            + " AS driver_phone, u." + U_EMAIL + " AS driver_email FROM " + TABLE_RIDES + " r JOIN " + TABLE_USERS + " u ON r." + R_DRIVER + " = u." + U_ID;

    private final SQLiteDatabase db;

    public RideDao(Context context) {
        db = DbHelper.getInstance(context).getWritableDatabase();
    }

    public long insert(Ride r) {
        ContentValues v = new ContentValues();
        v.put(R_DRIVER, r.getDriverId()); v.put(R_DEPARTURE, r.getDeparture());
        v.put(R_DESTINATION, r.getDestination()); v.put(R_DATE, r.getDate()); v.put(R_TIME, r.getTime());
        v.put(R_SEATS_TOTAL, r.getSeatsTotal()); v.put(R_SEATS_LEFT, r.getSeatsLeft()); v.put(R_PRICE, r.getPrice());
        v.put(R_REMOTE_KEY, r.getRemoteKey());
        return db.insert(TABLE_RIDES, null, v);
    }

    /** Recherche par ville (départ ou destination). Chaîne vide = tous les trajets. */
    public List<Ride> search(String query) {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        return list(SELECT_JOIN + " WHERE (r." + R_DEPARTURE + " LIKE ? OR r." + R_DESTINATION + " LIKE ?)"
                + " AND u." + U_BLOCKED + " = 0 ORDER BY r." + R_DATE + ", r." + R_TIME, new String[]{q, q});
    }

    public List<Ride> findByDriver(long driverId) {
        return list(SELECT_JOIN + " WHERE r." + R_DRIVER + " = ? ORDER BY r." + R_DATE,
                new String[]{String.valueOf(driverId)});
    }

    public List<Ride> findAll() {
        return list(SELECT_JOIN + " ORDER BY r." + R_DATE, null);
    }

    public Ride findById(long id) {
        List<Ride> l = list(SELECT_JOIN + " WHERE r." + R_ID + " = ?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    public Ride findByRemoteKey(String key) {
        List<Ride> l = list(SELECT_JOIN + " WHERE r." + R_REMOTE_KEY + " = ?", new String[]{key});
        return l.isEmpty() ? null : l.get(0);
    }

    public int updateSeatsLeft(long rideId, int seatsLeft) {
        ContentValues v = new ContentValues();
        v.put(R_SEATS_LEFT, seatsLeft);
        return db.update(TABLE_RIDES, v, R_ID + " = ?", new String[]{String.valueOf(rideId)});
    }

    public int delete(long id) {
        return db.delete(TABLE_RIDES, R_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int count() {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_RIDES, null)) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }

    private List<Ride> list(String sql, String[] args) {
        List<Ride> result = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Ride r = new Ride();
                r.setId(c.getLong(c.getColumnIndexOrThrow(R_ID)));
                r.setDriverId(c.getLong(c.getColumnIndexOrThrow(R_DRIVER)));
                r.setDeparture(c.getString(c.getColumnIndexOrThrow(R_DEPARTURE)));
                r.setDestination(c.getString(c.getColumnIndexOrThrow(R_DESTINATION)));
                r.setDate(c.getString(c.getColumnIndexOrThrow(R_DATE)));
                r.setTime(c.getString(c.getColumnIndexOrThrow(R_TIME)));
                r.setSeatsTotal(c.getInt(c.getColumnIndexOrThrow(R_SEATS_TOTAL)));
                r.setSeatsLeft(c.getInt(c.getColumnIndexOrThrow(R_SEATS_LEFT)));
                r.setPrice(c.getDouble(c.getColumnIndexOrThrow(R_PRICE)));
                r.setDriverName(c.getString(c.getColumnIndexOrThrow("driver_name")));
                r.setDriverPhone(c.getString(c.getColumnIndexOrThrow("driver_phone")));
                r.setDriverEmail(c.getString(c.getColumnIndexOrThrow("driver_email")));
                r.setRemoteKey(c.getString(c.getColumnIndexOrThrow(R_REMOTE_KEY)));
                result.add(r);
            }
        }
        return result;
    }
}
