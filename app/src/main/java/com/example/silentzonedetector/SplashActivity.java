package com.example.silentzonedetector;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // Splash screen duration in milliseconds (3 seconds = 3000)
    private static final int SPLASH_DISPLAY_LENGTH = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Hide the action bar for a cleaner full-screen splash
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Use Handler to delay transition to MainActivity
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Create intent to start MainActivity
                Intent mainIntent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(mainIntent);

                // Close SplashActivity so user can't navigate back to it
                finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }
}
