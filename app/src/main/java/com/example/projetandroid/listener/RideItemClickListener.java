package com.example.projetandroid.listener;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;

import com.example.projetandroid.model.Ride;
import com.example.projetandroid.view.RideDetailActivity;

/**
 * Écouteur EXPLICITE (classe nommée) pour un clic sur un trajet d'une ListView :
 * ouvre le détail via un Intent explicite en transportant l'id du trajet (putExtra).
 */
public class RideItemClickListener implements AdapterView.OnItemClickListener {
    private final Activity activity;

    public RideItemClickListener(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Ride ride = (Ride) parent.getItemAtPosition(position);
        Intent intent = new Intent(activity, RideDetailActivity.class);
        intent.putExtra(RideDetailActivity.EXTRA_RIDE_ID, ride.getId());
        activity.startActivity(intent);
    }
}
