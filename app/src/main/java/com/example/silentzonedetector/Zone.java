package com.example.silentzonedetector;

public class Zone {
    private int id;
    private String name;
    private double latitude;
    private double longitude;
    private int radius;

    // Constructor with all fields (for ViewZonesActivity)
    public Zone(int id, String name, double latitude, double longitude, int radius) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.radius = radius;
    }

    // Constructor without ID (for creating new zones)
    public Zone(String name, double latitude, double longitude, int radius) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.radius = radius;
    }

    // Old constructor (for backward compatibility)
    public Zone(double latitude, double longitude, float radius) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.radius = (int) radius;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getRadius() { return radius; }
}
