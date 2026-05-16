package com.example.tool.tools.health;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class StepCountEngine {
    
    private Context context;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "step_counter";
    
    private int baseSteps;
    private int currentSteps;
    private int previousTotalSteps;
    private long trackingStartTime;
    private boolean isTracking;
    
    public StepCountEngine(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadData();
    }
    
    public void startTracking() {
        isTracking = true;
        trackingStartTime = System.currentTimeMillis();
        previousTotalSteps = baseSteps;
    }
    
    public void pauseTracking() {
        isTracking = false;
        saveData();
    }
    
    public void updateSteps(int sensorSteps) {
        if (!isTracking) return;
        
        if (baseSteps == 0) {
            baseSteps = sensorSteps;
            previousTotalSteps = sensorSteps;
        }
        
        currentSteps = sensorSteps - baseSteps;
        
        // Save steps for today
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        prefs.edit().putInt(today + "_steps", currentSteps).apply();
    }
    
    public void resetSteps() {
        baseSteps = previousTotalSteps + currentSteps;
        currentSteps = 0;
        saveData();
    }
    
    public int getCurrentSteps() {
        return currentSteps;
    }
    
    public long getTrackingTime() {
        if (isTracking) {
            return System.currentTimeMillis() - trackingStartTime;
        }
        return 0;
    }
    
    public float calculateCalories(int steps, float weightKg) {
        // Average calories burned per step: 0.04 per kg of body weight
        return steps * weightKg * 0.04f;
    }
    
    public float calculateDistance(int steps, float stepLengthMeters) {
        return steps * stepLengthMeters / 1000f; // km
    }
    
    public int getStepsForDate(Date date) {
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
        return prefs.getInt(dateStr + "_steps", 0);
    }
    
    public int getWeeklyTotal() {
        int total = 0;
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 0; i < 7; i++) {
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            total += getStepsForDate(calendar.getTime());
            calendar.add(Calendar.DAY_OF_YEAR, i);
        }
        
        return total;
    }
    
    public int getMonthlyAverage() {
        int total = 0;
        int days = 0;
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 0; i < 30; i++) {
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            int steps = getStepsForDate(calendar.getTime());
            if (steps > 0) {
                total += steps;
                days++;
            }
            calendar.add(Calendar.DAY_OF_YEAR, i);
        }
        
        return days > 0 ? total / days : 0;
    }
    
    public void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("base_steps", baseSteps);
        editor.putInt("previous_total", previousTotalSteps);
        editor.putLong("tracking_time", trackingStartTime);
        editor.putBoolean("is_tracking", isTracking);
        editor.apply();
    }
    
    private void loadData() {
        baseSteps = prefs.getInt("base_steps", 0);
        previousTotalSteps = prefs.getInt("previous_total", 0);
        trackingStartTime = prefs.getLong("tracking_time", 0);
        isTracking = prefs.getBoolean("is_tracking", false);
    }
}









