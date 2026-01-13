package com.example.silentzonedetector;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsActivity extends AppCompatActivity {
    CheckBox cbVibration, cbDarkMode;
    Button btnSaveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Dark mode logic (loads setting)
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        boolean darkModeOn = prefs.getBoolean("darkmode_enabled", false);
        if (darkModeOn) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        cbVibration = findViewById(R.id.cbVibration);
        cbDarkMode = findViewById(R.id.cbDarkMode);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        // Pre-fill checkboxes with saved values
        boolean vibDefault = prefs.getBoolean("vibration_enabled", true);
        cbVibration.setChecked(vibDefault);
        cbDarkMode.setChecked(darkModeOn);

        btnSaveSettings.setOnClickListener(v -> {
            boolean vibOn = cbVibration.isChecked();
            boolean darkOn = cbDarkMode.isChecked();

            // Save to SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("vibration_enabled", vibOn);
            editor.putBoolean("darkmode_enabled", darkOn);
            editor.apply();

            // Actually change dark mode now!
            if (darkOn) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }

            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();

            // Optional: recreate activity for instant effect
            recreate();
        });
    }
}
