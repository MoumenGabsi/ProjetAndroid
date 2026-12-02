package com.example.projetandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.controller.BookingController;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.model.Booking;
import com.example.projetandroid.model.User;

/** Réservations du passager connecté (annulation possible). */
public class MyBookingsActivity extends BaseActivity {
    private BookingController controller;
    private User user;
    private ListView list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = new AuthController(this).currentUser();
        if (user == null) { logout(); return; }
        setContentView(R.layout.activity_my_bookings);
        controller = new BookingController(this);
        list = findViewById(R.id.list_bookings);
        list.setEmptyView(findViewById(R.id.tv_empty));

        list.setOnItemClickListener((parent, view, pos, id) -> {
            Booking b = (Booking) parent.getItemAtPosition(pos);
            boolean active = Booking.PENDING.equals(b.getStatus()) || Booking.ACCEPTED.equals(b.getStatus());
            AlertDialog.Builder d = new AlertDialog.Builder(this)
                    .setTitle(b.getRideRoute())
                    .setMessage(BookingAdapter.statusLabel(this, b.getStatus()))
                    .setPositiveButton(R.string.action_view_ride, (dlg, w) ->
                            startActivity(new Intent(this, RideDetailActivity.class)
                                    .putExtra(RideDetailActivity.EXTRA_RIDE_ID, b.getRideId())));
            if (active) {
                d.setNegativeButton(R.string.action_cancel_booking, (dlg, w) -> {
                    controller.cancel(b);
                    refresh();
                });
            }
            d.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controller != null) {
            refresh();
            FirebaseSync.pull(this, this::refresh);
        }
    }

    private void refresh() {
        list.setAdapter(new BookingAdapter(this, controller.forPassenger(user.getId()), false));
    }
}
