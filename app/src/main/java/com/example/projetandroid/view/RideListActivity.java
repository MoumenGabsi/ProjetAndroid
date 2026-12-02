package com.example.projetandroid.view;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;

import androidx.core.app.ActivityCompat;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.controller.RideController;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.listener.RideItemClickListener;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;

import java.util.List;

/**
 * Accueil étudiant : liste + recherche des trajets.
 * Avec l'extra MODE_MINE, affiche seulement les trajets publiés par l'utilisateur.
 */
public class RideListActivity extends BaseActivity {
    public static final String EXTRA_MINE = "mine";

    private RideController rideController;
    private User user;
    private boolean mine;
    private ListView listView;
    private EditText search;

    @Override protected boolean showBackArrow() { return mine; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        mine = getIntent().getBooleanExtra(EXTRA_MINE, false);
        super.onCreate(savedInstanceState);
        user = new AuthController(this).currentUser();
        if (user == null) { logout(); return; }
        setContentView(R.layout.activity_ride_list);
        setTitle(mine ? R.string.title_my_rides : R.string.title_rides);

        rideController = new RideController(this);
        listView = findViewById(R.id.list_rides);
        listView.setEmptyView(findViewById(R.id.tv_empty));
        search = findViewById(R.id.et_search);

        // Écouteur explicite (classe nommée) sur les éléments de la liste
        listView.setOnItemClickListener(new RideItemClickListener(this));

        // Écouteur implicite : recherche à chaque frappe
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { refresh(); }
            @Override public void afterTextChanged(Editable s) { }
        });

        // Intent explicite vers la publication d'un trajet
        findViewById(R.id.btn_publish).setOnClickListener(v ->
                startActivity(new Intent(this, PublishRideActivity.class)));
        findViewById(R.id.btn_my_bookings).setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class)));

        // Conducteur : accueil = ses trajets + « Publier ». Étudiant : recherche + « Mes réservations ».
        if (user.isDriver()) mine = true;
        setTitle(mine ? R.string.title_my_rides : R.string.title_rides);
        if (!user.isDriver()) findViewById(R.id.btn_publish).setVisibility(android.view.View.GONE);
        if (mine) {
            search.setVisibility(android.view.View.GONE);
            findViewById(R.id.btn_my_bookings).setVisibility(android.view.View.GONE);
        }

        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rideController != null) {
            refresh();
            // Récupère les trajets publiés depuis d'autres téléphones
            FirebaseSync.pull(this, this::refresh);
        }
    }

    private void refresh() {
        List<Ride> rides = mine ? rideController.myRides(user.getId())
                : rideController.search(search.getText().toString());
        listView.setAdapter(new RideAdapter(this, rides));
    }
}
