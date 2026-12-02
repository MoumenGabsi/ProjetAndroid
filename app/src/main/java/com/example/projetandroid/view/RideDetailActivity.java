package com.example.projetandroid.view;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.controller.BookingController;
import com.example.projetandroid.controller.RideController;
import com.example.projetandroid.model.Booking;
import com.example.projetandroid.model.Ride;
import com.example.projetandroid.model.User;
import com.example.projetandroid.service.RideReminderService;
import com.example.projetandroid.dao.FirebaseSync;
import com.example.projetandroid.util.GeoService;
import com.example.projetandroid.util.NotificationHelper;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Détail d'un trajet.
 * - Passager : réserver, appeler / envoyer un SMS au conducteur (Intents implicites).
 * - Conducteur : voir les réservations, accepter / refuser, supprimer le trajet.
 */
public class RideDetailActivity extends BaseActivity {
    public static final String EXTRA_RIDE_ID = "ride_id";
    private static final int REQ_CALL = 10;

    private RideController rideController;
    private BookingController bookingController;
    private User user;
    private Ride ride;
    private String phoneToCall;
    private MapView map;
    private boolean mapLoaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = new AuthController(this).currentUser();
        if (user == null) { logout(); return; }
        // osmdroid : identifiant HTTP exigé par les serveurs de tuiles OpenStreetMap
        Configuration.getInstance().setUserAgentValue("CoVoitEtudiant/1.0");
        setContentView(R.layout.activity_ride_detail);
        map = findViewById(R.id.map);
        // Tuiles OpenStreetMap standard (Mapnik)
        map.setTileSource(TileSourceFactory.MAPNIK);
        CopyrightOverlay copyright = new CopyrightOverlay(this);
        copyright.setAlignRight(true);
        map.getOverlays().add(copyright);
        map.setMultiTouchControls(true);
        map.getController().setZoom(7.0);
        map.getController().setCenter(new GeoPoint(35.8, 10.0));
        rideController = new RideController(this);
        bookingController = new BookingController(this);

        // Écouteurs implicites → Intents implicites
        findViewById(R.id.btn_call).setOnClickListener(v -> call(ride.getDriverPhone()));
        findViewById(R.id.btn_sms).setOnClickListener(v -> sms(ride.getDriverPhone(),
                getString(R.string.sms_body_passenger, ride.getRoute(), ride.getDate())));
        findViewById(R.id.btn_share).setOnClickListener(v -> share());
        findViewById(R.id.btn_map).setOnClickListener(v -> openMap());
        findViewById(R.id.btn_book).setOnClickListener(v -> book());
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());

        ListView bookings = findViewById(R.id.list_bookings);
        bookings.setOnItemClickListener((parent, view, pos, id) ->
                manageBooking((Booking) parent.getItemAtPosition(pos)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) map.onResume();
        if (rideController != null) {
            load();
            FirebaseSync.pull(this, () -> { if (!isFinishing()) load(); });
        }
    }

    @Override
    protected void onPause() {
        if (map != null) map.onPause();
        super.onPause();
    }

    /** Géocode les villes et trace l'itinéraire dans un thread secondaire. */
    private void showMap() {
        if (mapLoaded) return;
        mapLoaded = true;
        final Ride r = ride;
        new Thread(() -> {
            GeoPoint from = GeoService.locate(this, r.getDeparture());
            GeoPoint to = GeoService.locate(this, r.getDestination());
            GeoService.Route route = (from != null && to != null) ? GeoService.route(from, to) : null;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                List<GeoPoint> bounds = new ArrayList<>();
                if (from != null) { addMarker(from, getString(R.string.map_departure), r.getDeparture()); bounds.add(from); }
                if (to != null) { addMarker(to, getString(R.string.map_destination), r.getDestination()); bounds.add(to); }
                if (route != null) {
                    Polyline line = new Polyline(map);
                    line.setPoints(route.points);
                    line.getOutlinePaint().setColor(ContextCompat.getColor(this, R.color.primary));
                    line.getOutlinePaint().setStrokeWidth(10f);
                    map.getOverlays().add(0, line);
                    TextView info = findViewById(R.id.tv_route_info);
                    info.setText(route.road ? getString(R.string.route_info, route.km, route.minutes)
                            : getString(R.string.route_info_straight, route.km));
                    info.setVisibility(View.VISIBLE);
                    bounds = route.points;
                }
                if (bounds.size() == 1) {
                    map.getController().setZoom(13.0);
                    map.getController().setCenter(bounds.get(0));
                } else if (bounds.size() > 1) {
                    final BoundingBox box = BoundingBox.fromGeoPointsSafe(bounds);
                    map.post(() -> map.zoomToBoundingBox(box.increaseByScale(1.3f), false));
                }
                map.invalidate();
            });
        }).start();
    }

    private void addMarker(GeoPoint p, String title, String city) {
        Marker m = new Marker(map);
        m.setPosition(p);
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        m.setTitle(title + " : " + city);
        map.getOverlays().add(m);
    }

    private void load() {
        ride = rideController.get(getIntent().getLongExtra(EXTRA_RIDE_ID, -1));
        if (ride == null) { finish(); return; }
        boolean isDriver = ride.getDriverId() == user.getId();
        showMap();

        ((TextView) findViewById(R.id.tv_route)).setText(ride.getRoute());
        ((TextView) findViewById(R.id.tv_when)).setText(getString(R.string.ride_when, ride.getDate(), ride.getTime()));
        ((TextView) findViewById(R.id.tv_driver)).setText(getString(R.string.ride_driver, ride.getDriverName()));
        ((TextView) findViewById(R.id.tv_seats)).setText(getResources().getQuantityString(
                R.plurals.seats_left, ride.getSeatsLeft(), ride.getSeatsLeft()));
        ((TextView) findViewById(R.id.tv_price)).setText(String.format(Locale.US, "%.1f DT", ride.getPrice()));

        findViewById(R.id.layout_contact).setVisibility(user.isStudent() ? View.VISIBLE : View.GONE);
        findViewById(R.id.layout_passenger).setVisibility(user.isStudent() && ride.getSeatsLeft() > 0 ? View.VISIBLE : View.GONE);
        findViewById(R.id.layout_driver).setVisibility(isDriver ? View.VISIBLE : View.GONE);

        if (isDriver) {
            ListView list = findViewById(R.id.list_bookings);
            list.setEmptyView(findViewById(R.id.tv_no_bookings));
            list.setAdapter(new BookingAdapter(this, bookingController.forRide(ride.getId()), true));
        } else {
            List<Integer> choices = new ArrayList<>();
            for (int i = 1; i <= ride.getSeatsLeft(); i++) choices.add(i);
            Spinner spinner = findViewById(R.id.spinner_seats);
            ArrayAdapter<Integer> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, choices);
            a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(a);
        }
    }

    private void book() {
        Spinner spinner = findViewById(R.id.spinner_seats);
        Integer seats = (Integer) spinner.getSelectedItem();
        if (seats == null) return;
        int err = bookingController.book(ride, user, seats);
        if (err != 0) {
            Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.booking_sent, Toast.LENGTH_SHORT).show();
        // Notification pour le conducteur (base locale : affichée sur l'appareil)
        NotificationHelper.show(this, getString(R.string.notif_new_booking_title),
                getString(R.string.notif_new_booking_text, user.getName(), ride.getRoute()),
                new Intent(this, RideDetailActivity.class).putExtra(EXTRA_RIDE_ID, ride.getId()));
        // Service : rappel du trajet
        Intent service = new Intent(this, RideReminderService.class);
        service.putExtra(RideReminderService.EXTRA_ROUTE, ride.getRoute());
        service.putExtra(RideReminderService.EXTRA_WHEN, ride.getDate() + " " + ride.getTime());
        startService(service);
        load();
    }

    private void manageBooking(Booking b) {
        String[] actions = {getString(R.string.action_accept), getString(R.string.action_refuse),
                getString(R.string.action_call), getString(R.string.action_sms)};
        new AlertDialog.Builder(this)
                .setTitle(b.getPassengerName() + " – " + BookingAdapter.statusLabel(this, b.getStatus()))
                .setItems(actions, (d, which) -> {
                    switch (which) {
                        case 0:
                            bookingController.accept(b);
                            NotificationHelper.show(this, getString(R.string.notif_accepted_title),
                                    getString(R.string.notif_accepted_text, ride.getRoute()),
                                    new Intent(this, MyBookingsActivity.class));
                            load();
                            break;
                        case 1:
                            bookingController.refuse(b);
                            load();
                            break;
                        case 2:
                            call(b.getPassengerPhone());
                            break;
                        default:
                            sms(b.getPassengerPhone(), getString(R.string.sms_body_driver, ride.getRoute()));
                    }
                })
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_delete_ride)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    rideController.delete(ride.getId());
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // ---------- Intents implicites ----------

    /** Appel téléphonique : ACTION_CALL si la permission est accordée, sinon ACTION_DIAL. */
    private void call(String phone) {
        phoneToCall = phone;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            startActivity(new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phone)));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_CALL && phoneToCall != null) {
            boolean granted = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
            String action = granted ? Intent.ACTION_CALL : Intent.ACTION_DIAL;
            startActivity(new Intent(action, Uri.parse("tel:" + phoneToCall)));
        }
    }

    /** Envoi de SMS via l'application de messagerie par défaut. */
    private void sms(String phone, String body) {
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
        i.putExtra("sms_body", body);
        safeStart(i);
    }

    /** Partage avec choix de l'application à chaque fois (createChooser). */
    private void share() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, ride.getRoute(),
                ride.getDate(), ride.getTime(), ride.getDriverName()));
        startActivity(Intent.createChooser(send, getString(R.string.action_share)));
    }

    /** Carte : URI geo: (Google Maps, OsmAnd...), sinon OpenStreetMap dans le navigateur. */
    private void openMap() {
        String q = Uri.encode(ride.getDestination());
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + q)));
        } catch (ActivityNotFoundException e) {
            safeStart(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.openstreetmap.org/search?query=" + q)));
        }
    }

    private void safeStart(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
