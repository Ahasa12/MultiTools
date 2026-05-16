package com.example.tool.tools.sensors;

import android.location.Location;
import java.util.ArrayList;
import java.util.List;

public class TripComputer {
    
    private float maxSpeed = 0;
    private float totalDistance = 0;
    private long startTime = 0;
    private long elapsedTime = 0;
    private List<Float> speedHistory = new ArrayList<>();
    private Location lastLocation = null;
    private float odometer = 0;
    
    public void startTrip() {
        startTime = System.currentTimeMillis();
        maxSpeed = 0;
        totalDistance = 0;
        speedHistory.clear();
        lastLocation = null;
    }
    
    public void updateSpeed(float currentSpeed, Location currentLocation) {
        speedHistory.add(currentSpeed);
        
        if (currentSpeed > maxSpeed) {
            maxSpeed = currentSpeed;
        }
        
        if (lastLocation != null) {
            float distance = lastLocation.distanceTo(currentLocation) / 1000f; // Convert to km
            totalDistance += distance;
            odometer += distance;
        }
        
        lastLocation = currentLocation;
        elapsedTime = (System.currentTimeMillis() - startTime) / 1000;
    }
    
    public float getMaxSpeed() {
        return maxSpeed;
    }
    
    public float getAverageSpeed() {
        if (speedHistory.isEmpty()) return 0;
        
        float sum = 0;
        for (float speed : speedHistory) {
            sum += speed;
        }
        return sum / speedHistory.size();
    }
    
    public float getDistance() {
        return totalDistance;
    }
    
    public long getElapsedTime() {
        return elapsedTime;
    }
    
    public float getOdometer() {
        return odometer;
    }
    
    public void resetTrip() {
        startTrip();
    }
    
    public void resetOdometer() {
        odometer = 0;
    }
    
    public List<Float> getSpeedHistory() {
        return speedHistory;
    }
}









