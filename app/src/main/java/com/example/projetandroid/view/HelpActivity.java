package com.example.projetandroid.view;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.FileProvider;
import androidx.core.os.LocaleListCompat;

import com.example.projetandroid.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Aide : vidéo tutoriel (res/raw), son (res/raw), manuel PDF externe (assets)
 * et changement de langue (ressources values-fr / values-en / values-ar).
 */
public class HelpActivity extends BaseActivity {
    private MediaPlayer player;

    @Override protected boolean hasMainMenu() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        VideoView video = findViewById(R.id.video);
        findViewById(R.id.btn_video).setOnClickListener(v -> {
            int res = getResources().getIdentifier("tutorial", "raw", getPackageName());
            if (res == 0) {
                Toast.makeText(this, R.string.err_no_video, Toast.LENGTH_LONG).show();
                return;
            }
            video.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + res));
            video.setMediaController(new MediaController(this));
            video.start();
        });

        findViewById(R.id.btn_audio).setOnClickListener(v -> {
            if (player != null) player.release();
            player = MediaPlayer.create(this, R.raw.notification_sound);
            player.start();
        });

        findViewById(R.id.btn_pdf).setOnClickListener(v -> openManual());

        findViewById(R.id.btn_lang_fr).setOnClickListener(v -> setLang("fr"));
        findViewById(R.id.btn_lang_en).setOnClickListener(v -> setLang("en"));
        findViewById(R.id.btn_lang_ar).setOnClickListener(v -> setLang("ar"));
    }

    private void setLang(String tag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
    }

    /** Copie le PDF des assets vers le cache puis l'ouvre avec un lecteur PDF (Intent implicite). */
    private void openManual() {
        try {
            File out = new File(getCacheDir(), "manuel_utilisateur.pdf");
            try (InputStream in = getAssets().open("manuel_utilisateur.pdf");
                 OutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", out);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/pdf");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, getString(R.string.help_pdf)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (player != null) player.release();
        super.onDestroy();
    }
}
