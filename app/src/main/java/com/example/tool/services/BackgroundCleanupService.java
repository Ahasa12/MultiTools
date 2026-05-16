package com.example.tool.services;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;
import com.example.tool.tools.cleaner.JunkCleaner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BackgroundCleanupService extends Service {
    
    private ScheduledExecutorService scheduler;
    private JunkCleaner junkCleaner;
    
    @Override
    public void onCreate() {
        super.onCreate();
        junkCleaner = new JunkCleaner(this);
        startScheduledCleanup();
    }
    
    private void startScheduledCleanup() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            long cleaned = junkCleaner.cleanAllJunk();
            // Log or notify if needed
        }, 1, 24, TimeUnit.HOURS); // Run daily
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
    
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}








