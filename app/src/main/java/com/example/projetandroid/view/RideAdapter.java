package com.example.projetandroid.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.projetandroid.R;
import com.example.projetandroid.model.Ride;

import java.util.List;
import java.util.Locale;

/** Adaptateur personnalisé (chapitre 6) : un trajet → une cellule item_ride.xml. */
public class RideAdapter extends ArrayAdapter<Ride> {

    public RideAdapter(Context context, List<Ride> rides) {
        super(context, R.layout.item_ride, rides);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_ride, parent, false);
        }
        Ride r = getItem(position);
        ((TextView) convertView.findViewById(R.id.tv_route)).setText(r.getRoute());
        ((TextView) convertView.findViewById(R.id.tv_when)).setText(
                getContext().getString(R.string.ride_when, r.getDate(), r.getTime()));
        ((TextView) convertView.findViewById(R.id.tv_driver)).setText(
                getContext().getString(R.string.ride_driver, r.getDriverName()));
        ((TextView) convertView.findViewById(R.id.tv_seats)).setText(
                getContext().getResources().getQuantityString(R.plurals.seats_left, r.getSeatsLeft(), r.getSeatsLeft()));
        ((TextView) convertView.findViewById(R.id.tv_price)).setText(
                String.format(Locale.US, "%.1f DT", r.getPrice()));
        return convertView;
    }
}
