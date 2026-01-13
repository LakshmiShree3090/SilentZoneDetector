package com.example.silentzonedetector;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ViewZonesActivity extends AppCompatActivity {

    private RecyclerView rvZones;
    private ZoneAdapter adapter;
    private List<Zone> zoneList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_zones);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize RecyclerView
        rvZones = findViewById(R.id.rvZones);
        rvZones.setLayoutManager(new LinearLayoutManager(this));

        // Load zones from database
        loadZones();
    }

    private void loadZones() {
        zoneList = new ArrayList<>();

        // Get all zones from database
        Cursor cursor = dbHelper.getAllZones();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No zones saved yet!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Loop through all zones and add to list
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            double latitude = cursor.getDouble(2);
            double longitude = cursor.getDouble(3);
            int radius = cursor.getInt(4);

            Zone zone = new Zone(id, name, latitude, longitude, radius);
            zoneList.add(zone);
        }

        cursor.close();

        // Set up adapter with long-press listener
        adapter = new ZoneAdapter(zoneList, (zone, position) -> {
            // Show action dialog when zone is long-pressed
            showActionDialog(zone, position);
        });

        rvZones.setAdapter(adapter);

        Toast.makeText(this, "Loaded " + zoneList.size() + " zones", Toast.LENGTH_SHORT).show();
    }

    private void showActionDialog(Zone zone, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(zone.getName());
        builder.setItems(new CharSequence[]{"Edit", "Delete", "Cancel"}, (dialog, which) -> {
            if (which == 0) {
                // EDIT
                showEditDialog(zone, position);
            } else if (which == 1) {
                // DELETE
                showDeleteConfirmation(zone, position);
            }
            // Cancel does nothing (which == 2)
        });
        builder.show();
    }

    private void showEditDialog(Zone zone, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Zone");

        // Inflate dialog layout
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_zone, null);
        EditText etName = view.findViewById(R.id.etZoneName);
        EditText etRadius = view.findViewById(R.id.etZoneRadius);

        // Set current values
        etName.setText(zone.getName());
        etRadius.setText(String.valueOf(zone.getRadius()));

        builder.setView(view);
        builder.setPositiveButton("Save", (dialog, w) -> {
            String newName = etName.getText().toString().trim();
            String radiusStr = etRadius.getText().toString().trim();

            if (newName.isEmpty() || radiusStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int newRadius = Integer.parseInt(radiusStr);

            // Update in database
            dbHelper.updateZone(zone.getId(), newName, newRadius);

            // Update in list
            Zone updatedZone = new Zone(zone.getId(), newName, zone.getLatitude(), zone.getLongitude(), newRadius);
            adapter.updateZone(position, updatedZone);

            Toast.makeText(this, "Zone updated!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);

        builder.show();
    }

    private void showDeleteConfirmation(Zone zone, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Zone?");
        builder.setMessage("Are you sure you want to permanently delete '" + zone.getName() + "'?");
        builder.setPositiveButton("Delete", (dialog, which) -> {
            // Delete from database
            dbHelper.deleteZone(zone.getId());

            // Remove from list
            adapter.removeZone(position);

            Toast.makeText(this, "Zone deleted!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
