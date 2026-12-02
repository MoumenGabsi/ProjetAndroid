package com.example.projetandroid.util;

import android.content.Context;
import android.content.SharedPreferences;

/** Garde l'utilisateur connecté dans les SharedPreferences. */
public class SessionManager {
    private static final String PREFS = "session";
    private static final String KEY_USER_ID = "user_id";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(long userId) { prefs.edit().putLong(KEY_USER_ID, userId).apply(); }
    public long getUserId() { return prefs.getLong(KEY_USER_ID, -1); }
    public boolean isLoggedIn() { return getUserId() != -1; }
    public void logout() { prefs.edit().clear().apply(); }
}
