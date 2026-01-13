package com.example.silentzonedetector;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatDelegate;
import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    Button btnStart, btnStop, btnAdmin, btnViewZones, btnSettings;
    TextView tvTitle;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private Vibrator vibrator;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // **DARK MODE LOGIC**
        prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        boolean darkModeOn = prefs.getBoolean("darkmode_enabled", false);
        if (darkModeOn) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        // **END LOGIC**

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnAdmin = findViewById(R.id.btnAdmin);
        btnViewZones = findViewById(R.id.btnViewZones);
        tvTitle = findViewById(R.id.tvTitle);
        btnSettings = findViewById(R.id.btnSettings);

        // Set long-press listener on title for About dialog
        tvTitle.setOnLongClickListener(v -> {
            showAboutDialog();
            return true;
        });

        btnStart.setOnClickListener(v -> {
            vibratePhone();
            startDetector();
        });

        btnStop.setOnClickListener(v -> {
            vibratePhone();
            stopService(new Intent(this, LocationService.class));
            Toast.makeText(this, "Detector Stopped", Toast.LENGTH_SHORT).show();
        });

        btnViewZones.setOnClickListener(v -> {
            vibratePhone();
            startActivity(new Intent(this, ViewZonesActivity.class));
            Toast.makeText(this, "Opening Zones List", Toast.LENGTH_SHORT).show();
        });

        btnAdmin.setOnClickListener(v -> {
            vibratePhone();
            startActivity(new Intent(this, AdminActivity.class));
            Toast.makeText(this, "Opening Admin Panel", Toast.LENGTH_SHORT).show();
        });

        btnSettings.setOnClickListener(v -> {
            vibratePhone();
            startActivity(new Intent(this, SettingsActivity.class));
            Toast.makeText(this, "Opening Settings", Toast.LENGTH_SHORT).show();
        });
    }

    // Show About Dialog
    private void showAboutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("About Silent Zone Detector");

        String message = "Silent Zone Detector\n\n" +
                "Version: 1.0\n\n" +
                "Developer: YLML\n\n" +
                "Description:\n" +
                "Automatically silences your phone when you enter predefined silent zones. " +
                "Perfect for libraries, hospitals, cinemas, and classrooms!\n\n" +
                "Features:\n" +
                "• GPS-based zone detection\n" +
                "• Automatic silent mode\n" +
                "• Custom zone management\n" +
                "• Background monitoring";

        builder.setMessage(message);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.setIcon(android.R.drawable.ic_dialog_info);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Vibration method
    private void vibratePhone() {
        boolean vibrationOn = prefs.getBoolean("vibration_enabled", true);
        if (!vibrationOn) {
            return;
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(100, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(100);
            }
        }
    }

    private void startDetector() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !nm.isNotificationPolicyAccessGranted()) {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            startActivity(intent);
            Toast.makeText(this, "Grant Do Not Disturb access first", Toast.LENGTH_LONG).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        startService(new Intent(this, LocationService.class));
        Toast.makeText(this, "Detector Started Successfully!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                startDetector();
            } else {
                Toast.makeText(this, "Location permissions are required", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
