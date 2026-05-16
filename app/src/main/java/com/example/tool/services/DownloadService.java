package com.example.tool.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import com.example.multitool.R;
import com.example.tool.tools.download.DownloadEngine;

public class DownloadService extends Service {
    public static final String ACTION_DOWNLOAD_PROGRESS = "com.example.tool.DOWNLOAD_PROGRESS";
    public static final String ACTION_DOWNLOAD_COMPLETE = "com.example.tool.DOWNLOAD_COMPLETE";
    public static final String ACTION_DOWNLOAD_ERROR = "com.example.tool.DOWNLOAD_ERROR";
    
    private static final String CHANNEL_ID = "download_channel";
    private static final int NOTIFICATION_ID = 1001;
    
    private DownloadEngine downloadEngine;
    private final IBinder binder = new LocalBinder();
    
    public class LocalBinder extends Binder {
        public DownloadService getService() {
            return DownloadService.this;
        }
    }
    
    @Override
    public void onCreate() {
        super.onCreate();
        downloadEngine = new DownloadEngine(this);
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification("Download Service", "Ready"));
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if ("START_DOWNLOAD".equals(action)) {
                String url = intent.getStringExtra("url");
                String destination = intent.getStringExtra("destination");
                downloadEngine.startDownload(url, destination, null);
            } else if ("PAUSE_DOWNLOAD".equals(action)) {
                int downloadId = intent.getIntExtra("download_id", -1);
                downloadEngine.pauseDownload(String.valueOf(downloadId));
            } else if ("RESUME_DOWNLOAD".equals(action)) {
                int downloadId = intent.getIntExtra("download_id", -1);
                // downloadEngine.resumeDownload(downloadId);
            } else if ("CANCEL_DOWNLOAD".equals(action)) {
                int downloadId = intent.getIntExtra("download_id", -1);
                downloadEngine.cancelDownload(String.valueOf(downloadId));
            }
        }
        return START_STICKY;
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Download progress and notifications");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
    
    private Notification createNotification(String title, String content) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_download)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build();
    }
    
    public void updateNotification(String title, String content, int progress) {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_download)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, progress, false)
            .build();
        
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(NOTIFICATION_ID, notification);
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        // cleanup
    }
}










