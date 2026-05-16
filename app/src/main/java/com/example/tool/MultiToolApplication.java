package com.example.tool;
import com.example.tool.utils.AppConfig;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class MultiToolApplication extends Application {
    
    public static final String CHANNEL_DOWNLOAD_ID = "download_channel";
    public static final String CHANNEL_WEATHER_ID = "weather_channel";
    public static final String CHANNEL_ALERTS_ID = "alerts_channel";
    
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannels();
        AppConfig.initialize(this);
    }
    
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            
            // Download Channel
            NotificationChannel downloadChannel = new NotificationChannel(
                CHANNEL_DOWNLOAD_ID,
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            );
            downloadChannel.setDescription("Download progress and notifications");
            
            // Weather Channel
            NotificationChannel weatherChannel = new NotificationChannel(
                CHANNEL_WEATHER_ID,
                "Weather Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            weatherChannel.setDescription("Weather forecast and alerts");
            
            // Alerts Channel
            NotificationChannel alertsChannel = new NotificationChannel(
                CHANNEL_ALERTS_ID,
                "Alerts",
                NotificationManager.IMPORTANCE_HIGH
            );
            alertsChannel.setDescription("Important alerts and notifications");
            alertsChannel.enableVibration(true);
            alertsChannel.enableLights(true);
            
            notificationManager.createNotificationChannel(downloadChannel);
            notificationManager.createNotificationChannel(weatherChannel);
            notificationManager.createNotificationChannel(alertsChannel);
        }
    }
}









