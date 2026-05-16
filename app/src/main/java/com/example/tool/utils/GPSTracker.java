package com.example.tool.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import java.util.List;

public class GPSTracker {
    
    private Context context;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private Location currentLocation;
    private boolean isTracking = false;
    
    // Minimum time between updates in milliseconds
    private static final long MIN_TIME = 1000; // 1 second
    
    // Minimum distance between updates in meters
    private static final float MIN_DISTANCE = 1; // 1 meter
    
    public GPSTracker(Context context) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        initializeLocationListener();
    }
    
    private void initializeLocationListener() {
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                currentLocation = location;
            }
            
            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}
            
            @Override
            public void onProviderEnabled(String provider) {}
            
            @Override
            public void onProviderDisabled(String provider) {}
        };
    }
    
    public boolean canGetLocation() {
        return locationManager != null && 
               (isGPSEnabled() || isNetworkEnabled());
    }
    
    public boolean isGPSEnabled() {
        return locationManager != null && 
               locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }
    
    public boolean isNetworkEnabled() {
        return locationManager != null && 
               locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }
    
    public void startUpdates() {
        if (!canGetLocation() || isTracking) {
            return;
        }
        
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        
        try {
            // Request location from GPS provider first (most accurate)
            if (isGPSEnabled()) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    MIN_TIME,
                    MIN_DISTANCE,
                    locationListener,
                    Looper.getMainLooper()
                );
            }
            
            // Also request from network provider (faster, less accurate)
            if (isNetworkEnabled()) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    MIN_TIME,
                    MIN_DISTANCE,
                    locationListener,
                    Looper.getMainLooper()
                );
            }
            
            isTracking = true;
            
            // Get last known location immediately
            updateLastKnownLocation();
            
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
    
    public void stopUpdates() {
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
            isTracking = false;
        }
    }
    
    private void updateLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        
        try {
            // Try GPS first
            Location gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (gpsLocation != null) {
                currentLocation = gpsLocation;
                return;
            }
            
            // Then try network
            Location networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (networkLocation != null) {
                currentLocation = networkLocation;
            }
            
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
    
    public Location getLocation() {
        return currentLocation;
    }
    
    public double getLatitude() {
        if (currentLocation != null) {
            return currentLocation.getLatitude();
        }
        return 0.0;
    }
    
    public double getLongitude() {
        if (currentLocation != null) {
            return currentLocation.getLongitude();
        }
        return 0.0;
    }
    
    public double getAltitude() {
        if (currentLocation != null && currentLocation.hasAltitude()) {
            return currentLocation.getAltitude();
        }
        return 0.0;
    }
    
    public float getAccuracy() {
        if (currentLocation != null) {
            return currentLocation.getAccuracy();
        }
        return 0.0f;
    }
    
    public float getSpeed() {
        if (currentLocation != null && currentLocation.hasSpeed()) {
            return currentLocation.getSpeed();
        }
        return 0.0f;
    }
    
    public float getBearing() {
        if (currentLocation != null && currentLocation.hasBearing()) {
            return currentLocation.getBearing();
        }
        return 0.0f;
    }
    
    public long getTime() {
        if (currentLocation != null) {
            return currentLocation.getTime();
        }
        return 0;
    }
    
    public String getProvider() {
        if (currentLocation != null) {
            return currentLocation.getProvider();
        }
        return "unknown";
    }
    
    public boolean hasLocation() {
        return currentLocation != null;
    }
    
    public void setLocation(Location location) {
        this.currentLocation = location;
    }
    
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        float[] results = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, results);
        return results[0];
    }
    
    public double calculateBearing(double lat1, double lon1, double lat2, double lon2) {
        double longitude1 = lon1;
        double longitude2 = lon2;
        double latitude1 = Math.toRadians(lat1);
        double latitude2 = Math.toRadians(lat2);
        double longDiff = Math.toRadians(longitude2 - longitude1);
        double y = Math.sin(longDiff) * Math.cos(latitude2);
        double x = Math.cos(latitude1) * Math.sin(latitude2) -
                   Math.sin(latitude1) * Math.cos(latitude2) * Math.cos(longDiff);
        
        double bearing = (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
        return bearing;
    }
    
    public String getFormattedCoordinates() {
        if (currentLocation != null) {
            return String.format("%.6f, %.6f", 
                currentLocation.getLatitude(), 
                currentLocation.getLongitude());
        }
        return "No location available";
    }
    
    public String getFormattedDMS() {
        if (currentLocation != null) {
            return convertToDMS(currentLocation.getLatitude(), currentLocation.getLongitude());
        }
        return "No location available";
    }
    
    private String convertToDMS(double latitude, double longitude) {
        String latDirection = latitude >= 0 ? "N" : "S";
        String lonDirection = longitude >= 0 ? "E" : "W";
        
        latitude = Math.abs(latitude);
        longitude = Math.abs(longitude);
        
        int latDegrees = (int) latitude;
        int latMinutes = (int) ((latitude - latDegrees) * 60);
        double latSeconds = ((latitude - latDegrees) * 60 - latMinutes) * 60;
        
        int lonDegrees = (int) longitude;
        int lonMinutes = (int) ((longitude - lonDegrees) * 60);
        double lonSeconds = ((longitude - lonDegrees) * 60 - lonMinutes) * 60;
        
        return String.format("%d°%d'%.1f\"%s %d°%d'%.1f\"%s",
            latDegrees, latMinutes, latSeconds, latDirection,
            lonDegrees, lonMinutes, lonSeconds, lonDirection);
    }
    
    public boolean isTracking() {
        return isTracking;
    }
    
    public void release() {
        stopUpdates();
        locationListener = null;
        locationManager = null;
    }
}








