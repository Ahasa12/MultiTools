package com.example.tool.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {
    
    private Context context;
    private NotificationManager notificationManager;
    
    public NotificationHelper(Context context) {
        this.context = context;
        notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }
    
    public void createNotificationChannel(String channelId, String channelName, String description, int importance) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    public Notification buildNotification(String channelId, String title, String content, 
                                         int smallIcon, PendingIntent pendingIntent) {
        return new NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(smallIcon)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build();
    }
    
    public Notification buildProgressNotification(String channelId, String title, String content, 
                                                 int smallIcon, int progress, int max, boolean indeterminate) {
        return new NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(smallIcon)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(max, progress, indeterminate)
            .setOngoing(true)
            .build();
    }
    
    public void showNotification(int notificationId, Notification notification) {
        notificationManager.notify(notificationId, notification);
    }
    
    public void cancelNotification(int notificationId) {
        notificationManager.cancel(notificationId);
    }
    
    public void cancelAllNotifications() {
        notificationManager.cancelAll();
    }
    
    public PendingIntent createPendingIntent(Class<?> targetClass, int requestCode, int flags) {
        Intent intent = new Intent(context, targetClass);
        return PendingIntent.getActivity(context, requestCode, intent, flags);
    }
    
    public PendingIntent createBroadcastPendingIntent(String action, int requestCode, int flags) {
        Intent intent = new Intent(action);
        return PendingIntent.getBroadcast(context, requestCode, intent, flags);
    }
    
    public boolean areNotificationsEnabled() {
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }
    
    public void showDownloadNotification(String fileName, int progress) {
        String channelId = "downloads";
        createNotificationChannel(channelId, "Downloads", "Download progress notifications", 
                                 NotificationManager.IMPORTANCE_LOW);
        
        Notification notification = buildProgressNotification(
            channelId,
            "Downloading",
            fileName,
            android.R.drawable.stat_sys_download,
            progress,
            100,
            false
        );
        
        showNotification(1001, notification);
    }
    
    public void showAlarmNotification(String alarmLabel) {
        String channelId = "alarms";
        createNotificationChannel(channelId, "Alarms", "Alarm notifications", 
                                 NotificationManager.IMPORTANCE_HIGH);
        
        Notification notification = buildNotification(
            channelId,
            "Alarm",
            alarmLabel,
            android.R.drawable.ic_lock_idle_alarm,
            null
        );
        
        showNotification(1002, notification);
    }
    
    public void showWeatherAlertNotification(String alert) {
        String channelId = "alerts";
        createNotificationChannel(channelId, "Alerts", "Weather and emergency alerts", 
                                 NotificationManager.IMPORTANCE_HIGH);
        
        Notification notification = buildNotification(
            channelId,
            "Weather Alert",
            alert,
            android.R.drawable.ic_dialog_alert,
            null
        );
        
        showNotification(1003, notification);
    }
}








