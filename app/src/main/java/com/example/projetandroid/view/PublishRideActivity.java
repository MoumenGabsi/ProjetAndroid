package com.example.projetandroid.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.controller.RideController;
import com.example.projetandroid.model.User;

import java.util.Calendar;
import java.util.Locale;

/**
 * Publication d'un trajet. L'activité elle-même implémente View.OnClickListener
 * (un seul écouteur pour plusieurs boutons, aiguillage selon l'id de la vue).
 */
public class PublishRideActivity extends BaseActivity implements View.OnClickListener {
    private EditText from, to, seats, price;
    private TextView date, time;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = new AuthController(this).currentUser();
        if (user == null) { logout(); return; }
        if (!user.isDriver()) { finish(); return; }
        setContentView(R.layout.activity_publish_ride);

        from = findViewById(R.id.et_from);
        to = findViewById(R.id.et_to);
        seats = findViewById(R.id.et_seats);
        price = findViewById(R.id.et_price);
        date = findViewById(R.id.tv_date);
        time = findViewById(R.id.tv_time);

        date.setOnClickListener(this);
        time.setOnClickListener(this);
        findViewById(R.id.btn_publish).setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        Calendar now = Calendar.getInstance();
        int id = v.getId();
        if (id == R.id.tv_date) {
            new DatePickerDialog(this, (picker, y, m, d) ->
                    date.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        } else if (id == R.id.tv_time) {
            new TimePickerDialog(this, (picker, h, min) ->
                    time.setText(String.format(Locale.US, "%02d:%02d", h, min)),
                    now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
        } else if (id == R.id.btn_publish) {
            int err = new RideController(this).publish(user,
                    from.getText().toString(), to.getText().toString(),
                    date.getText().toString(), time.getText().toString(),
                    seats.getText().toString(), price.getText().toString());
            if (err == 0) {
                Toast.makeText(this, R.string.ride_published, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            }
        }
    }
}
