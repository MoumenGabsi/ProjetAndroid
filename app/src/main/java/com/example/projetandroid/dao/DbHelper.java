package com.example.projetandroid.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.projetandroid.util.PasswordUtil;

/**
 * Création / mise à jour de la base SQLite (cf. chapitre 6 : MaBaseOpenHelper).
 */
public class DbHelper extends SQLiteOpenHelper {
    private static final String BASE_NOM = "covoiturage.db";
    private static final int BASE_VERSION = 4;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_RIDES = "rides";
    public static final String TABLE_BOOKINGS = "bookings";

    // Colonnes users
    public static final String U_ID = "id";
    public static final String U_NAME = "name";
    public static final String U_EMAIL = "email";
    public static final String U_PASSWORD = "password";
    public static final String U_PHONE = "phone";
    public static final String U_ROLE = "role";
    public static final String U_BLOCKED = "blocked";

    // Colonnes rides
    public static final String R_ID = "id";
    public static final String R_DRIVER = "driver_id";
    public static final String R_DEPARTURE = "departure";
    public static final String R_DESTINATION = "destination";
    public static final String R_DATE = "date";
    public static final String R_TIME = "time";
    public static final String R_SEATS_TOTAL = "seats_total";
    public static final String R_SEATS_LEFT = "seats_left";
    public static final String R_PRICE = "price";
    public static final String R_REMOTE_KEY = "remote_key";

    // Colonnes bookings
    public static final String B_ID = "id";
    public static final String B_RIDE = "ride_id";
    public static final String B_PASSENGER = "passenger_id";
    public static final String B_SEATS = "seats";
    public static final String B_STATUS = "status";
    public static final String B_REMOTE_KEY = "remote_key";

    private static final String CREATE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + U_NAME + " TEXT NOT NULL, "
            + U_EMAIL + " TEXT NOT NULL UNIQUE, "
            + U_PASSWORD + " TEXT NOT NULL, "
            + U_PHONE + " TEXT, "
            + U_ROLE + " TEXT NOT NULL, "
            + U_BLOCKED + " INTEGER DEFAULT 0);";

    private static final String CREATE_RIDES = "CREATE TABLE " + TABLE_RIDES + " ("
            + R_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + R_DRIVER + " INTEGER NOT NULL REFERENCES " + TABLE_USERS + "(" + U_ID + ") ON DELETE CASCADE, "
            + R_DEPARTURE + " TEXT NOT NULL, "
            + R_DESTINATION + " TEXT NOT NULL, "
            + R_DATE + " TEXT NOT NULL, "
            + R_TIME + " TEXT NOT NULL, "
            + R_SEATS_TOTAL + " INTEGER NOT NULL, "
            + R_SEATS_LEFT + " INTEGER NOT NULL, "
            + R_PRICE + " REAL NOT NULL, "
            + R_REMOTE_KEY + " TEXT UNIQUE);";

    private static final String CREATE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + " ("
            + B_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + B_RIDE + " INTEGER NOT NULL REFERENCES " + TABLE_RIDES + "(" + R_ID + ") ON DELETE CASCADE, "
            + B_PASSENGER + " INTEGER NOT NULL REFERENCES " + TABLE_USERS + "(" + U_ID + ") ON DELETE CASCADE, "
            + B_SEATS + " INTEGER NOT NULL, "
            + B_STATUS + " TEXT NOT NULL, "
            + B_REMOTE_KEY + " TEXT UNIQUE);";

    private static DbHelper instance;

    public static synchronized DbHelper getInstance(Context context) {
        if (instance == null) instance = new DbHelper(context.getApplicationContext());
        return instance;
    }

    private DbHelper(Context context) {
        super(context, BASE_NOM, null, BASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_RIDES);
        db.execSQL(CREATE_BOOKINGS);
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIDES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /** Données de démonstration (comptes de test, voir README). */
    private void seed(SQLiteDatabase db) {
        insertUser(db, "Administrateur", "admin@covoit.tn", "admin123", "+21670000000", "ADMIN");
        long ali = insertUser(db, "Ali Ben Ahmed", "ali@etudiant.tn", "ali123", "+21620111222", "DRIVER");
        insertUser(db, "Sara Trabelsi", "sara@etudiant.tn", "sara123", "+21650333444", "STUDENT");
        long karim = insertUser(db, "Karim Mansouri", "karim@etudiant.tn", "karim123", "+21655444555", "DRIVER");
        insertRide(db, "seed_1", ali, "Tunis", "Sousse", "2026-12-12", "08:00", 3, 15);
        insertRide(db, "seed_2", ali, "Ariana", "Campus", "2026-12-08", "07:30", 4, 3);
        insertRide(db, "seed_3", karim, "Sfax", "Tunis", "2026-12-15", "14:00", 2, 25);
        insertRide(db, "seed_4", karim, "Bizerte", "Tunis", "2026-12-09", "09:15", 3, 8);
    }

    private long insertUser(SQLiteDatabase db, String name, String email, String pwd, String phone, String role) {
        ContentValues v = new ContentValues();
        v.put(U_NAME, name); v.put(U_EMAIL, email); v.put(U_PASSWORD, PasswordUtil.hash(pwd));
        v.put(U_PHONE, phone); v.put(U_ROLE, role);
        return db.insert(TABLE_USERS, null, v);
    }

    private void insertRide(SQLiteDatabase db, String key, long driver, String from, String to, String date, String time, int seats, double price) {
        ContentValues v = new ContentValues();
        v.put(R_DRIVER, driver); v.put(R_DEPARTURE, from); v.put(R_DESTINATION, to);
        v.put(R_DATE, date); v.put(R_TIME, time); v.put(R_SEATS_TOTAL, seats);
        v.put(R_SEATS_LEFT, seats); v.put(R_PRICE, price); v.put(R_REMOTE_KEY, key);
        db.insert(TABLE_RIDES, null, v);
    }
}
