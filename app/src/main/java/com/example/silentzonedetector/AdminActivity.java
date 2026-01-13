package com.example.silentzonedetector;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

// Location
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.location.Location;
import androidx.core.app.ActivityCompat;
import android.content.pm.PackageManager;

public class AdminActivity extends AppCompatActivity {

    EditText etLatitude, etLongitude, etRadius;
    Button btnSave, btnCurrentLocation;
    DatabaseHelper dbHelper;

    FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        etRadius = findViewById(R.id.etRadius);
        btnSave = findViewById(R.id.btnSave);
        btnCurrentLocation = findViewById(R.id.btnCurrentLocation);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveZone();
            }
        });

        // Use Current Location Button Listener
        btnCurrentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Permission check
                if (ActivityCompat.checkSelfPermission(AdminActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(AdminActivity.this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                    return;
                }
                fusedLocationClient.getLastLocation()
                        .addOnSuccessListener(AdminActivity.this, new com.google.android.gms.tasks.OnSuccessListener<Location>() {
                            @Override
                            public void onSuccess(Location location) {
                                if (location != null) {
                                    etLatitude.setText(String.valueOf(location.getLatitude()));
                                    etLongitude.setText(String.valueOf(location.getLongitude()));
                                } else {
                                    Toast.makeText(AdminActivity.this, "Couldn't get location. Try again!", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }

    // Handle Location Permission Result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Permission granted, click location button again to fetch
            Toast.makeText(this, "Permission granted! Press button again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveZone() {
        String latStr = etLatitude.getText().toString().trim();
        String lonStr = etLongitude.getText().toString().trim();
        String radStr = etRadius.getText().toString().trim();

        if(latStr.isEmpty() || lonStr.isEmpty() || radStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitude = Double.parseDouble(latStr);
        double longitude = Double.parseDouble(lonStr);
        float radius = Float.parseFloat(radStr);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_LAT, latitude);
        values.put(DatabaseHelper.COL_LON, longitude);
        values.put(DatabaseHelper.COL_RADIUS, radius);

        long id = db.insert(DatabaseHelper.TABLE_NAME, null, values);
        if(id != -1) {
            Toast.makeText(this, "Zone saved successfully", Toast.LENGTH_SHORT).show();
            etLatitude.setText("");
            etLongitude.setText("");
            etRadius.setText("");
        } else {
            Toast.makeText(this, "Error saving zone", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }
}
