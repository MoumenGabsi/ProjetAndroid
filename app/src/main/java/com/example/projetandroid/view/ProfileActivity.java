package com.example.projetandroid.view;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.model.User;

/**
 * Profil de l'utilisateur — VUE CRÉÉE ENTIÈREMENT EN JAVA (sans fichier XML).
 */
public class ProfileActivity extends BaseActivity {

    @Override protected boolean hasMainMenu() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        User user = new AuthController(this).currentUser();
        if (user == null) { logout(); return; }
        setTitle(R.string.title_profile);
        int pad = getResources().getDimensionPixelSize(R.dimen.screen_padding);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, pad, pad, pad);

        ImageView avatar = new ImageView(this);
        avatar.setImageResource(R.drawable.ic_person);
        int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 96, getResources().getDisplayMetrics());
        root.addView(avatar, new LinearLayout.LayoutParams(size, size));

        TextView name = new TextView(this);
        name.setText(user.getName());
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setGravity(Gravity.CENTER);
        root.addView(name);

        TextView info = new TextView(this);
        info.setText(user.getEmail() + "\n" + user.getPhone() + "\n"
                + getString(user.isAdmin() ? R.string.role_admin : user.isDriver() ? R.string.role_driver : R.string.role_student));
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 16, 0, 32);
        root.addView(info);

        // Écouteurs implicites + Intents explicites (boutons selon le rôle)
        if (user.isStudent()) {
            root.addView(button(R.string.title_my_bookings,
                    v -> startActivity(new Intent(this, MyBookingsActivity.class))));
        }
        if (user.isDriver()) {
            root.addView(button(R.string.title_my_rides,
                    v -> startActivity(new Intent(this, RideListActivity.class)
                            .putExtra(RideListActivity.EXTRA_MINE, true))));
        }
        root.addView(button(R.string.action_logout, new View.OnClickListener() {
            @Override
            public void onClick(View v) { logout(); }
        }));

        setContentView(root);
    }

    private Button button(int text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(l);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return b;
    }
}
