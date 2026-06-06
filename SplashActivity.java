package com.example.pincam;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pincam.R;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION_MS = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo        = findViewById(R.id.splash_logo);
        TextView  appTitle    = findViewById(R.id.splash_title);
        TextView  appSubtitle = findViewById(R.id.splash_subtitle);

        // Fade-in logo + title together
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(1000);
        fadeIn.setFillAfter(true);
        logo.startAnimation(fadeIn);
        appTitle.startAnimation(fadeIn);

        // Subtitle fades in slightly later
        AlphaAnimation fadeInDelayed = new AlphaAnimation(0f, 1f);
        fadeInDelayed.setDuration(1000);
        fadeInDelayed.setStartOffset(500);
        fadeInDelayed.setFillAfter(true);
        appSubtitle.startAnimation(fadeInDelayed);

        // Auto-redirect after splash duration
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish(); // remove from back stack so back button can't return here
        }, SPLASH_DURATION_MS);
    }

    @Override
    public void onBackPressed() {
        // Intentionally disabled on splash screen
    }
}
