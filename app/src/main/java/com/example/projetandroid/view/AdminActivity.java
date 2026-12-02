package com.example.projetandroid.view;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AdminController;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.controller.RideController;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;

/**
 * Tableau de bord administrateur : gestion des étudiants (SimpleCursorAdapter, chapitre 6)
 * et des trajets (RideAdapter).
 */
public class AdminActivity extends BaseActivity {
    private AdminController admin;
    private RideController rides;
    private ListView list;
    private SimpleCursorAdapter usersAdapter;
    private boolean showUsers = true;

    @Override protected boolean showBackArrow() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        User u = new AuthController(this).currentUser();
        if (u == null || !u.isAdmin()) { logout(); return; }
        setContentView(R.layout.activity_admin);
        admin = new AdminController(this);
        rides = new RideController(this);
        list = findViewById(R.id.list_admin);
        list.setEmptyView(findViewById(R.id.tv_empty));

        Button btnUsers = findViewById(R.id.btn_users);
        Button btnRides = findViewById(R.id.btn_rides);
        btnUsers.setOnClickListener(v -> { showUsers = true; refresh(); });
        btnRides.setOnClickListener(v -> { showUsers = false; refresh(); });
        // Intent explicite vers l'écran de statistiques (vue construite en Java)
        findViewById(R.id.btn_stats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));

        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (showUsers) manageUser(id);
            else manageRide((Ride) parent.getItemAtPosition(pos));
        });

        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (admin != null) {
            refresh();
            FirebaseSync.pull(this, this::refresh);
        }
    }

    private void refresh() {
        setTitle(showUsers ? R.string.admin_users : R.string.admin_rides);
        if (showUsers) {
            if (usersAdapter == null) {
                usersAdapter = new SimpleCursorAdapter(this, R.layout.item_user, admin.studentsCursor(),
                        new String[]{"name", "email", "phone", "state", "role"},
                        new int[]{R.id.tv_name, R.id.tv_email, R.id.tv_phone, R.id.tv_state, R.id.tv_role}, 0);
                // Traduit le code du rôle (STUDENT / DRIVER) en libellé localisé
                usersAdapter.setViewBinder((view, cursor, col) -> {
                    if (view.getId() != R.id.tv_role) return false;
                    boolean driver = User.ROLE_DRIVER.equals(cursor.getString(col));
                    ((android.widget.TextView) view).setText(driver ? R.string.role_driver : R.string.role_student);
                    return true;
                });
            } else {
                usersAdapter.changeCursor(admin.studentsCursor());
            }
            list.setAdapter(usersAdapter);
        } else {
            list.setAdapter(new RideAdapter(this, rides.all()));
        }
    }

    private void manageUser(long userId) {
        User u = admin.getUser(userId);
        if (u == null) return;
        String[] actions = {
                getString(u.isBlocked() ? R.string.action_unblock : R.string.action_block),
                getString(R.string.action_delete),
                getString(R.string.action_call),
                getString(R.string.action_sms)};
        new AlertDialog.Builder(this)
                .setTitle(u.getName())
                .setItems(actions, (d, which) -> {
                    switch (which) {
                        case 0: admin.toggleBlock(userId); refresh(); break;
                        case 1: confirm(R.string.confirm_delete_user, () -> { admin.deleteUser(userId); refresh(); }); break;
                        case 2: safeStart(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + u.getPhone()))); break;
                        default: safeStart(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + u.getPhone())));
                    }
                })
                .show();
    }

    private void manageRide(Ride r) {
        new AlertDialog.Builder(this)
                .setTitle(r.getRoute())
                .setItems(new String[]{getString(R.string.action_view_ride), getString(R.string.action_delete)},
                        (d, which) -> {
                            if (which == 0) {
                                startActivity(new Intent(this, RideDetailActivity.class)
                                        .putExtra(RideDetailActivity.EXTRA_RIDE_ID, r.getId()));
                            } else {
                                confirm(R.string.confirm_delete_ride, () -> { rides.delete(r.getId()); refresh(); });
                            }
                        })
                .show();
    }

    private void confirm(int message, Runnable action) {
        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.action_delete, (d, w) -> action.run())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void safeStart(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (usersAdapter != null) usersAdapter.changeCursor(null);
        super.onDestroy();
    }
}
