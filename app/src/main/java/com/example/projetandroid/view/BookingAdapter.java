package com.example.projetandroid.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.projetandroid.R;
import com.example.projetandroid.model.Booking;

import java.util.List;

/**
 * Adaptateur des réservations. Vue conducteur : affiche le passager ;
 * vue passager : affiche le trajet.
 */
public class BookingAdapter extends ArrayAdapter<Booking> {
    private final boolean driverView;

    public BookingAdapter(Context context, List<Booking> bookings, boolean driverView) {
        super(context, R.layout.item_booking, bookings);
        this.driverView = driverView;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_booking, parent, false);
        }
        Booking b = getItem(position);
        Context c = getContext();
        TextView title = convertView.findViewById(R.id.tv_title);
        TextView sub = convertView.findViewById(R.id.tv_subtitle);
        TextView status = convertView.findViewById(R.id.tv_status);
        String seats = c.getResources().getQuantityString(R.plurals.seats, b.getSeats(), b.getSeats());
        if (driverView) {
            title.setText(b.getPassengerName());
            sub.setText(seats + " · " + b.getPassengerPhone());
        } else {
            title.setText(b.getRideRoute());
            sub.setText(b.getRideDate() + " · " + seats);
        }
        status.setText(statusLabel(c, b.getStatus()));
        status.setTextColor(ContextCompat.getColor(c, statusColor(b.getStatus())));
        return convertView;
    }

    public static String statusLabel(Context c, String status) {
        switch (status) {
            case Booking.ACCEPTED: return c.getString(R.string.status_accepted);
            case Booking.REFUSED: return c.getString(R.string.status_refused);
            case Booking.CANCELLED: return c.getString(R.string.status_cancelled);
            default: return c.getString(R.string.status_pending);
        }
    }

    private static int statusColor(String status) {
        switch (status) {
            case Booking.ACCEPTED: return R.color.status_ok;
            case Booking.PENDING: return R.color.status_pending;
            default: return R.color.status_ko;
        }
    }
}
