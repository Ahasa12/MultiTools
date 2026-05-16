package com.example.tool.tools.recorder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import com.example.multitool.R;
import com.example.tool.tools.recorder.ScreenRecorderActivity;

public class ScreenCaptureService extends Service {
    
    public static final String ACTION_START_RECORDING = "start_recording";
    public static final String ACTION_STOP_RECORDING = "stop_recording";
    public static final String ACTION_PAUSE_RECORDING = "pause_recording";
    
    private static final String CHANNEL_ID = "screen_recorder_channel";
    private static final int NOTIFICATION_ID = 1001;
    
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            
            if (ACTION_START_RECORDING.equals(action)) {
                String videoPath = intent.getStringExtra("video_path");
                startForegroundService(videoPath);
            } else if (ACTION_STOP_RECORDING.equals(action)) {
                stopForegroundService();
            } else if (ACTION_PAUSE_RECORDING.equals(action)) {
                updateNotification("Recording Paused");
            }
        }
        
        return START_STICKY;
    }
    
    private void startForegroundService(String videoPath) {
        Intent notificationIntent = new Intent(this, ScreenRecorderActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0,
            notificationIntent, PendingIntent.FLAG_IMMUTABLE);
        
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Screen Recording")
            .setContentText("Recording screen...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build();
        
        startForeground(NOTIFICATION_ID, notification);
    }
    
    private void stopForegroundService() {
        stopForeground(true);
        stopSelf();
    }
    
    private void updateNotification(String message) {
        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Screen Recording")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build();
        
        notificationManager.notify(NOTIFICATION_ID, notification);
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Screen Recorder",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Screen recording notifications");
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}










