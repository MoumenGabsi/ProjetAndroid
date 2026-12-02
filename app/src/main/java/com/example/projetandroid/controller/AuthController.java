package com.example.projetandroid.controller;

import android.content.Context;
import android.util.Patterns;

import com.example.projetandroid.R;
import com.example.projetandroid.dao.UserDao;
import com.example.projetandroid.model.User;
import com.example.projetandroid.util.PasswordUtil;
import com.example.projetandroid.util.SessionManager;

/** Contrôleur (C de MVC) : règles métier de l'authentification. */
public class AuthController {
    /** Résultat : soit l'utilisateur, soit l'id d'un message d'erreur (R.string). */
    public static class Result {
        public final User user;
        public final int errorRes;
        Result(User user, int errorRes) { this.user = user; this.errorRes = errorRes; }
        public boolean ok() { return user != null; }
    }

    private final UserDao userDao;
    private final SessionManager session;

    public AuthController(Context context) {
        userDao = new UserDao(context);
        session = new SessionManager(context);
    }

    public Result login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) return new Result(null, R.string.err_fields);
        User u = userDao.findByEmail(email.trim().toLowerCase());
        if (u == null || !u.getPassword().equals(PasswordUtil.hash(password)))
            return new Result(null, R.string.err_credentials);
        if (u.isBlocked()) return new Result(null, R.string.err_blocked);
        session.login(u.getId());
        return new Result(u, 0);
    }

    public Result register(String name, String email, String phone, String password, String role) {
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty())
            return new Result(null, R.string.err_fields);
        email = email.trim().toLowerCase();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return new Result(null, R.string.err_email);
        if (password.length() < 6) return new Result(null, R.string.err_password);
        if (userDao.findByEmail(email) != null) return new Result(null, R.string.err_email_taken);
        User u = new User(name.trim(), email, PasswordUtil.hash(password), phone.trim(),
                User.ROLE_DRIVER.equals(role) ? User.ROLE_DRIVER : User.ROLE_STUDENT); // jamais ADMIN
        u.setId(userDao.insert(u));
        session.login(u.getId());
        return new Result(u, 0);
    }

    /** Utilisateur connecté, ou null (session absente, compte supprimé ou bloqué). */
    public User currentUser() {
        if (!session.isLoggedIn()) return null;
        User u = userDao.findById(session.getUserId());
        if (u == null || u.isBlocked()) { session.logout(); return null; }
        return u;
    }

    public void logout() { session.logout(); }
}
