package com.example.projetandroid.dao;

import static com.example.projetandroid.dao.DbHelper.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.projetandroid.model.User;

/** DAO : toutes les opérations SQLite sur la table users. */
public class UserDao {
    private final SQLiteDatabase db;

    public UserDao(Context context) {
        db = DbHelper.getInstance(context).getWritableDatabase();
    }

    public long insert(User u) {
        ContentValues v = new ContentValues();
        v.put(U_NAME, u.getName()); v.put(U_EMAIL, u.getEmail());
        v.put(U_PASSWORD, u.getPassword()); v.put(U_PHONE, u.getPhone());
        v.put(U_ROLE, u.getRole()); v.put(U_BLOCKED, u.isBlocked() ? 1 : 0);
        return db.insert(TABLE_USERS, null, v);
    }

    public User findByEmail(String email) {
        try (Cursor c = db.query(TABLE_USERS, null, U_EMAIL + " = ?", new String[]{email}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public User findById(long id) {
        try (Cursor c = db.query(TABLE_USERS, null, U_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** Curseur avec alias _id, utilisable directement par un SimpleCursorAdapter (chapitre 6). */
    public Cursor getAllStudentsCursor() {
        return db.rawQuery("SELECT " + U_ID + " AS _id, " + U_NAME + ", " + U_EMAIL + ", " + U_PHONE
                + ", " + U_ROLE + ", CASE " + U_BLOCKED + " WHEN 1 THEN '⛔' ELSE '✅' END AS state FROM " + TABLE_USERS
                + " WHERE " + U_ROLE + " != ? ORDER BY " + U_ROLE + ", " + U_NAME, new String[]{User.ROLE_ADMIN});
    }

    public int setBlocked(long id, boolean blocked) {
        ContentValues v = new ContentValues();
        v.put(U_BLOCKED, blocked ? 1 : 0);
        return db.update(TABLE_USERS, v, U_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return db.delete(TABLE_USERS, U_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int countByRole(String role) {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE " + U_ROLE + " = ?",
                new String[]{role})) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }

    private User fromCursor(Cursor c) {
        User u = new User();
        u.setId(c.getLong(c.getColumnIndexOrThrow(U_ID)));
        u.setName(c.getString(c.getColumnIndexOrThrow(U_NAME)));
        u.setEmail(c.getString(c.getColumnIndexOrThrow(U_EMAIL)));
        u.setPassword(c.getString(c.getColumnIndexOrThrow(U_PASSWORD)));
        u.setPhone(c.getString(c.getColumnIndexOrThrow(U_PHONE)));
        u.setRole(c.getString(c.getColumnIndexOrThrow(U_ROLE)));
        u.setBlocked(c.getInt(c.getColumnIndexOrThrow(U_BLOCKED)) == 1);
        return u;
    }
}
