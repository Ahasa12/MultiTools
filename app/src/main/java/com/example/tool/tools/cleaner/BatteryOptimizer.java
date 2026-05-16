package com.example.tool.tools.cleaner;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public class BatteryOptimizer {
    
    private Context context;
    private PowerManager powerManager;
    private BatteryManager batteryManager;
    
    public BatteryOptimizer(Context context) {
        this.context = context;
        this.powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            this.batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        }
    }
    
    public BatteryInfo getBatteryInfo() {
        BatteryInfo info = new BatteryInfo();
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            info.level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            info.health = getBatteryHealth();
            info.charging = isCharging();
            info.temperature = getBatteryTemperature();
            info.voltage = batteryManager.getIntProperty(8);
        }
        
        return info;
    }
    
    private String getBatteryHealth() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int health = batteryManager.getIntProperty(7);
            switch (health) {
                case BatteryManager.BATTERY_HEALTH_GOOD:
                    return "Good";
                case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                    return "Overheating";
                case BatteryManager.BATTERY_HEALTH_DEAD:
                    return "Dead";
                default:
                    return "Unknown";
            }
        }
        return "Unknown";
    }
    
    private boolean isCharging() {
        Intent intent = context.registerReceiver(null, 
            new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent != null) {
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            return status == BatteryManager.BATTERY_STATUS_CHARGING ||
                   status == BatteryManager.BATTERY_STATUS_FULL;
        }
        return false;
    }
    
    private int getBatteryTemperature() {
        Intent intent = context.registerReceiver(null, 
            new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent != null) {
            return intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10;
        }
        return 0;
    }
    
    public List<AppBatteryUsage> getTopBatteryConsumingApps() {
        List<AppBatteryUsage> apps = new ArrayList<>();
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            UsageStatsManager usageStatsManager = (UsageStatsManager) 
                context.getSystemService(Context.USAGE_STATS_SERVICE);
            
            Calendar calendar = Calendar.getInstance();
            long endTime = calendar.getTimeInMillis();
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            long startTime = calendar.getTimeInMillis();
            
            List<UsageStats> stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, startTime, endTime);
            
            if (stats != null) {
                SortedMap<Long, UsageStats> sortedMap = new TreeMap<>();
                for (UsageStats usageStats : stats) {
                    sortedMap.put(usageStats.getTotalTimeInForeground(), usageStats);
                }
                
                int count = 0;
                for (Long time : new java.util.ArrayList<>(sortedMap.keySet())) {
                    if (count++ >= 10) break; // Get top 10
                    
                    UsageStats usageStats = sortedMap.get(time);
                    AppBatteryUsage app = new AppBatteryUsage();
                    app.packageName = usageStats.getPackageName();
                    app.timeInForeground = usageStats.getTotalTimeInForeground();
                    
                    try {
                        app.appName = context.getPackageManager()
                            .getApplicationLabel(context.getPackageManager()
                            .getApplicationInfo(app.packageName, 0)).toString();
                    } catch (PackageManager.NameNotFoundException e) {
                        app.appName = app.packageName;
                    }
                    
                    apps.add(app);
                }
            }
        }
        
        return apps;
    }
    
    public boolean isIgnoringBatteryOptimizations(String packageName) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return powerManager.isIgnoringBatteryOptimizations(packageName);
        }
        return false;
    }
    
    public boolean isPowerSaveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return powerManager.isPowerSaveMode();
        }
        return false;
    }
    
    public List<String> getOptimizationTips() {
        List<String> tips = new ArrayList<>();
        BatteryInfo info = getBatteryInfo();
        
        if (info.level < 15) {
            tips.add("Battery level is critical. Connect to charger immediately.");
        } else if (info.level < 30) {
            tips.add("Enable battery saver mode to extend battery life.");
        }
        
        if (info.temperature > 40) {
            tips.add("Battery is overheating. Stop using phone and let it cool down.");
        }
        
        // Add more tips based on usage patterns
        List<AppBatteryUsage> topApps = getTopBatteryConsumingApps();
        if (!topApps.isEmpty()) {
            tips.add("These apps are consuming the most battery: " + 
                topApps.get(0).appName + ", " + topApps.get(1).appName);
        }
        
        return tips;
    }
    
    public static class BatteryInfo {
        public int level;
        public String health;
        public boolean charging;
        public int temperature;
        public int voltage;
    }
    
    public static class AppBatteryUsage {
        public String packageName;
        public String appName;
        public long timeInForeground;
    }
}










