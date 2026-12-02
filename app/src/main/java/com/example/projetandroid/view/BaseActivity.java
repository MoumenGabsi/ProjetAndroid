package com.example.projetandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projetandroid.MainActivity;
import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Activité de base : ajoute une barre d'outils (toolbar) au-dessus du contenu de chaque écran,
 * gère les marges système (edge-to-edge) et le menu commun (profil, aide, déconnexion).
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Les écrans « connectés » affichent le menu principal. */
    protected boolean hasMainMenu() { return true; }

    /** Les écrans secondaires affichent la flèche retour. */
    protected boolean showBackArrow() { return true; }

    @Override
    public void setContentView(int layoutResID) {
        setContentView(getLayoutInflater().inflate(layoutResID, null, false));
    }

    @Override
    public void setContentView(View content) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        MaterialToolbar toolbar = new MaterialToolbar(
                new ContextThemeWrapper(this, com.google.android.material.R.style.ThemeOverlay_Material3_Dark_ActionBar));
        toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.primary));
        toolbar.setTitleTextColor(Color.WHITE);
        // Menu déroulant (⋮) : thème normal de l'app pour un texte lisible (clair / sombre)
        toolbar.setPopupTheme(R.style.Theme_ProjetAndroid);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        super.setContentView(root);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(showBackArrow());

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            toolbar.setPadding(0, b.top, 0, 0);
            v.setPadding(b.left, 0, b.right, b.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (hasMainMenu()) getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_help) {
            startActivity(new Intent(this, HelpActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected void logout() {
        new AuthController(this).logout();
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
