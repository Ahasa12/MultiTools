package com.example.tool.services;

import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.IBinder;
import androidx.annotation.Nullable;
import com.example.tool.models.WeatherData;
import com.example.tool.tools.weather.AlertManager;
import com.example.tool.tools.weather.WeatherAPIHelper;
import com.example.tool.utils.GPSTracker;
import com.example.tool.utils.NotificationHelper;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WeatherUpdateService extends Service {
    
    private ScheduledExecutorService scheduler;
    private WeatherAPIHelper weatherAPI;
    private AlertManager alertManager;
    private NotificationHelper notificationHelper;
    private GPSTracker gpsTracker;
    
    @Override
    public void onCreate() {
        super.onCreate();
        weatherAPI = new WeatherAPIHelper(this);
        alertManager = new AlertManager(this);
        notificationHelper = new NotificationHelper(this);
        gpsTracker = new GPSTracker(this);
        
        startWeatherUpdates();
    }
    
    private void startWeatherUpdates() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            updateWeather();
        }, 0, 30, TimeUnit.MINUTES); // Update every 30 minutes
    }
    
    private void updateWeather() {
        Location location = gpsTracker.getLocation();
        if (location != null) {
            WeatherData weather = weatherAPI.getWeatherByCoordinates(
                location.getLatitude(), location.getLongitude());
            
            if (weather != null) {
                checkWeatherAlerts(weather);
                saveWeatherData(weather);
            }
        }
    }
    
    private void checkWeatherAlerts(WeatherData weather) {
        if (alertManager.checkForAlerts(weather)) {
            notificationHelper.showWeatherAlertNotification(
                alertManager.getCurrentAlert());
        }
    }
    
    private void saveWeatherData(WeatherData weather) {
        // Save to database
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (scheduler != null) {
            scheduler.shutdown();
        }
        if (gpsTracker != null) {
            gpsTracker.stopUpdates();
        }
    }
    
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}








