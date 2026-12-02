package com.example.projetandroid.listener;

import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.projetandroid.MainActivity;
import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;

/**
 * Écouteur EXPLICITE (classe nommée, chapitre 4 – Méthode 1) pour le bouton « Se connecter ».
 */
public class LoginClickListener implements View.OnClickListener {
    private final MainActivity activity;

    public LoginClickListener(MainActivity activity) {
        this.activity = activity;
    }

    @Override
    public void onClick(View v) {
        EditText email = activity.findViewById(R.id.et_email);
        EditText password = activity.findViewById(R.id.et_password);
        AuthController.Result r = new AuthController(activity)
                .login(email.getText().toString(), password.getText().toString());
        if (r.ok()) {
            Toast.makeText(activity, activity.getString(R.string.welcome, r.user.getName()), Toast.LENGTH_SHORT).show();
            activity.openHome(r.user);
        } else {
            Toast.makeText(activity, r.errorRes, Toast.LENGTH_LONG).show();
        }
    }
}
