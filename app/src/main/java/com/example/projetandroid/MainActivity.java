package com.example.projetandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.listener.LoginClickListener;
import com.example.projetandroid.model.User;
import com.example.projetandroid.util.NotificationHelper;
import com.example.projetandroid.view.AdminActivity;
import com.example.projetandroid.view.BaseActivity;
import com.example.projetandroid.view.HelpActivity;
import com.example.projetandroid.view.RegisterActivity;
import com.example.projetandroid.view.RideListActivity;

/** Écran de connexion (vue XML : activity_main.xml, variante layout-land en paysage). */
public class MainActivity extends BaseActivity {

    @Override protected boolean hasMainMenu() { return false; }
    @Override protected boolean showBackArrow() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationHelper.createChannel(this);

        // Session déjà ouverte → on saute l'écran de connexion.
        User current = new AuthController(this).currentUser();
        if (current != null) {
            openHome(current);
            return;
        }

        setContentView(R.layout.activity_main);

        // Écouteur EXPLICITE : instance d'une classe nommée.
        findViewById(R.id.btn_login).setOnClickListener(new LoginClickListener(this));

        // Écouteur IMPLICITE : classe anonyme + Intent explicite vers l'inscription.
        findViewById(R.id.tv_register).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });

        // Écouteur implicite (expression lambda) vers l'aide.
        findViewById(R.id.tv_help).setOnClickListener(v ->
                startActivity(new Intent(this, HelpActivity.class)));
    }

    /** Navigation selon le rôle : administrateur ou étudiant. */
    public void openHome(User user) {
        Class<?> target = user.isAdmin() ? AdminActivity.class : RideListActivity.class;
        startActivity(new Intent(this, target));
        finish();
    }
}
