package com.example.projetandroid.view;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AdminController;

/**
 * Statistiques administrateur — VUE CRÉÉE ENTIÈREMENT EN JAVA (sans fichier XML).
 */
public class StatsActivity extends BaseActivity {

    @Override protected boolean hasMainMenu() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.title_stats);

        int[] s = new AdminController(this).stats();
        int pad = getResources().getDimensionPixelSize(R.dimen.screen_padding);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText(R.string.title_stats);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(ContextCompat.getColor(this, R.color.primary));
        root.addView(title);

        int totalBookings = s[3] + s[4] + s[5] + s[6];
        addRow(root, getString(R.string.stat_students), s[0], 0);
        addRow(root, getString(R.string.stat_drivers), s[1], 0);
        addRow(root, getString(R.string.stat_rides), s[2], 0);
        addRow(root, getString(R.string.stat_pending), s[3], totalBookings);
        addRow(root, getString(R.string.stat_accepted), s[4], totalBookings);
        addRow(root, getString(R.string.stat_refused), s[5], totalBookings);
        addRow(root, getString(R.string.stat_cancelled), s[6], totalBookings);

        setContentView(scroll);
    }

    /** Ajoute une ligne « libellé : valeur » et, si total > 0, une barre de proportion. */
    private void addRow(LinearLayout parent, String label, int value, int total) {
        TextView tv = new TextView(this);
        tv.setText(label + " : " + value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tv.setPadding(0, 32, 0, 8);
        parent.addView(tv);
        if (total > 0) {
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(total);
            bar.setProgress(value);
            parent.addView(bar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }
}
