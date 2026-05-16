package com.example.tool.tools.network;

import android.app.usage.NetworkStats;
import android.app.usage.NetworkStatsManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.os.RemoteException;
import java.util.HashMap;
import java.util.Map;

public class BandwidthMonitor {
    
    private Context context;
    private NetworkStatsManager networkStatsManager;
    private Map<String, AppUsage> appUsageMap;
    
    public BandwidthMonitor(Context context) {
        this.context = context;
        this.networkStatsManager = (NetworkStatsManager) context.getSystemService(Context.NETWORK_STATS_SERVICE);
        this.appUsageMap = new HashMap<>();
    }
    
    public NetworkUsage getTotalUsage() {
        NetworkUsage usage = new NetworkUsage();
        
        try {
            NetworkStats.Bucket bucket = new NetworkStats.Bucket();
            
            // Get mobile data usage
            NetworkStats mobileStats = networkStatsManager.querySummary(
                ConnectivityManager.TYPE_MOBILE,
                null,
                0,
                System.currentTimeMillis()
            );
            
            while (mobileStats.hasNextBucket()) {
                mobileStats.getNextBucket(bucket);
                usage.mobileRx += bucket.getRxBytes();
                usage.mobileTx += bucket.getTxBytes();
            }
            mobileStats.close();
            
            // Get WiFi data usage
            NetworkStats wifiStats = networkStatsManager.querySummary(
                ConnectivityManager.TYPE_WIFI,
                null,
                0,
                System.currentTimeMillis()
            );
            
            while (wifiStats.hasNextBucket()) {
                wifiStats.getNextBucket(bucket);
                usage.wifiRx += bucket.getRxBytes();
                usage.wifiTx += bucket.getTxBytes();
            }
            wifiStats.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return usage;
    }
    
    public Map<String, AppUsage> getAppUsage() {
        appUsageMap.clear();
        
        try {
            NetworkStats.Bucket bucket = new NetworkStats.Bucket();
            
            // Query mobile data
            NetworkStats mobileStats = networkStatsManager.queryDetailsForUid(
                ConnectivityManager.TYPE_MOBILE,
                null,
                0,
                System.currentTimeMillis(),
                0 // 0 means all UIDs
            );
            
            while (mobileStats.hasNextBucket()) {
                mobileStats.getNextBucket(bucket);
                int uid = bucket.getUid();
                AppUsage usage = appUsageMap.getOrDefault(String.valueOf(uid), new AppUsage());
                usage.uid = uid;
                usage.mobileRx += bucket.getRxBytes();
                usage.mobileTx += bucket.getTxBytes();
                usage.totalRx += bucket.getRxBytes();
                usage.totalTx += bucket.getTxBytes();
                appUsageMap.put(String.valueOf(uid), usage);
            }
            mobileStats.close();
            
            // Query WiFi data
            NetworkStats wifiStats = networkStatsManager.queryDetailsForUid(
                ConnectivityManager.TYPE_WIFI,
                null,
                0,
                System.currentTimeMillis(),
                0
            );
            
            while (wifiStats.hasNextBucket()) {
                wifiStats.getNextBucket(bucket);
                int uid = bucket.getUid();
                AppUsage usage = appUsageMap.getOrDefault(String.valueOf(uid), new AppUsage());
                usage.uid = uid;
                usage.wifiRx += bucket.getRxBytes();
                usage.wifiTx += bucket.getTxBytes();
                usage.totalRx += bucket.getRxBytes();
                usage.totalTx += bucket.getTxBytes();
                appUsageMap.put(String.valueOf(uid), usage);
            }
            wifiStats.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return appUsageMap;
    }
    
    public long getCurrentSpeed() {
        // Monitor current network speed in bytes per second
        // This would require real-time monitoring
        return 0;
    }
    
    public interface UsageCallback {
        void onUsageUpdate(NetworkUsage usage);
    }
    
    public static class NetworkUsage {
        public long mobileRx;
        public long mobileTx;
        public long wifiRx;
        public long wifiTx;
        public long totalRx;
        public long totalTx;
        
        public String getFormattedMobileRx() {
            return formatBytes(mobileRx);
        }
        
        public String getFormattedMobileTx() {
            return formatBytes(mobileTx);
        }
        
        public String getFormattedWifiRx() {
            return formatBytes(wifiRx);
        }
        
        public String getFormattedWifiTx() {
            return formatBytes(wifiTx);
        }
        
        public String getFormattedTotalRx() {
            return formatBytes(mobileRx + wifiRx);
        }
        
        public String getFormattedTotalTx() {
            return formatBytes(mobileTx + wifiTx);
        }
        
        private String formatBytes(long bytes) {
            if (bytes < 1024) {
                return bytes + " B";
            } else if (bytes < 1024 * 1024) {
                return String.format("%.1f KB", bytes / 1024.0);
            } else if (bytes < 1024 * 1024 * 1024) {
                return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
            } else {
                return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
            }
        }
    }
    
    public static class AppUsage {
        public int uid;
        public long mobileRx;
        public long mobileTx;
        public long wifiRx;
        public long wifiTx;
        public long totalRx;
        public long totalTx;
        
        public String getPackageName(Context context) {
            return context.getPackageManager().getNameForUid(uid);
        }
    }
}










