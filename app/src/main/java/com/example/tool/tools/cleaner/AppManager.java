package com.example.tool.tools.cleaner;
import com.example.tool.models.CleanerItem;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AppManager {
    
    private Context context;
    private PackageManager packageManager;
    
    public AppManager(Context context) {
        this.context = context;
        packageManager = context.getPackageManager();
    }
    
    public List<CleanerItem> getInstalledApps() {
        List<CleanerItem> appItems = new ArrayList<>();
        List<PackageInfo> packages = packageManager.getInstalledPackages(0);
        
        for (PackageInfo packageInfo : packages) {
            CleanerItem item = createCleanerItem(packageInfo);
            if (item != null) {
                appItems.add(item);
            }
        }
        
        // Sort by size (largest first)
        Collections.sort(appItems, (a1, a2) -> Long.compare(a2.getSize(), a1.getSize()));
        
        return appItems;
    }
    
    public List<CleanerItem> getUserApps() {
        List<CleanerItem> userApps = new ArrayList<>();
        List<PackageInfo> packages = packageManager.getInstalledPackages(0);
        
        for (PackageInfo packageInfo : packages) {
            if ((packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                CleanerItem item = createCleanerItem(packageInfo);
                if (item != null) {
                    userApps.add(item);
                }
            }
        }
        
        return userApps;
    }
    
    public List<CleanerItem> getSystemApps() {
        List<CleanerItem> systemApps = new ArrayList<>();
        List<PackageInfo> packages = packageManager.getInstalledPackages(0);
        
        for (PackageInfo packageInfo : packages) {
            if ((packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                CleanerItem item = createCleanerItem(packageInfo);
                if (item != null) {
                    systemApps.add(item);
                }
            }
        }
        
        return systemApps;
    }
    
    public List<CleanerItem> getRecentlyInstalledApps(int days) {
        List<CleanerItem> recentApps = new ArrayList<>();
        List<PackageInfo> packages = packageManager.getInstalledPackages(0);
        long cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L);
        
        for (PackageInfo packageInfo : packages) {
            if (packageInfo.firstInstallTime > cutoffTime) {
                CleanerItem item = createCleanerItem(packageInfo);
                if (item != null) {
                    recentApps.add(item);
                }
            }
        }
        
        // Sort by install time (newest first)
        Collections.sort(recentApps, (a1, a2) -> Long.compare(a2.getInstallTime(), a1.getInstallTime()));
        
        return recentApps;
    }
    
    public List<CleanerItem> getRarelyUsedApps(int daysThreshold) {
        List<CleanerItem> rarelyUsedApps = new ArrayList<>();
        // TODO: Implement usage tracking
        // This would require UsageStatsManager and special permission
        return rarelyUsedApps;
    }
    
    public List<CleanerItem> getLargeApps(long minSize) {
        List<CleanerItem> largeApps = new ArrayList<>();
        List<CleanerItem> allApps = getInstalledApps();
        
        for (CleanerItem app : allApps) {
            if (app.getSize() >= minSize) {
                largeApps.add(app);
            }
        }
        
        return largeApps;
    }
    
    public CleanerItem getAppInfo(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            return createCleanerItem(packageInfo);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public long getAppSize(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            File appDir = new File(packageInfo.applicationInfo.sourceDir);
            return appDir.length();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    public long getAppCacheSize(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            File cacheDir = new File(packageInfo.applicationInfo.dataDir, "cache");
            if (cacheDir.exists()) {
                return getDirectorySize(cacheDir);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public long getAppDataSize(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            File dataDir = new File(packageInfo.applicationInfo.dataDir);
            if (dataDir.exists()) {
                return getDirectorySize(dataDir);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public boolean clearAppCache(String packageName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                packageManager.getPackageInfo(packageName, 0);
                // Actually clearing cache requires root or system permission
                // We can only clear our own app's cache
                if (packageName.equals(context.getPackageName())) {
                    File cacheDir = context.getCacheDir();
                    return clearDirectory(cacheDir) > 0;
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean clearAppData(String packageName) {
        // Clearing app data requires root or system permission
        // This is not possible for normal apps
        return false;
    }
    
    public boolean uninstallApp(String packageName) {
        // Uninstalling requires system permission
        // We can only uninstall our own app
        if (packageName.equals(context.getPackageName())) {
            // Can't uninstall ourselves
            return false;
        }
        
        // For other apps, we can only suggest uninstallation
        // by launching the system uninstall dialog
        try {
            android.content.Intent intent = new android.content.Intent(
                android.content.Intent.ACTION_DELETE,
                android.net.Uri.parse("package:" + packageName)
            );
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean forceStopApp(String packageName) {
        // Force stopping requires system permission
        return false;
    }
    
    public boolean disableApp(String packageName) {
        // Disabling requires system permission
        return false;
    }
    
    public List<String> getAppPermissions(String packageName) {
        List<String> permissions = new ArrayList<>();
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 
                PackageManager.GET_PERMISSIONS);
            if (packageInfo.requestedPermissions != null) {
                Collections.addAll(permissions, packageInfo.requestedPermissions);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return permissions;
    }
    
    public Drawable getAppIcon(String packageName) {
        try {
            return packageManager.getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public String getAppVersion(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "Unknown";
        }
    }
    
    public long getLastUpdateTime(String packageName) {
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            return packageInfo.lastUpdateTime;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    private CleanerItem createCleanerItem(PackageInfo packageInfo) {
        try {
            CleanerItem item = new CleanerItem();
            item.setName(packageManager.getApplicationLabel(packageInfo.applicationInfo).toString());
            item.setPackageName(packageInfo.packageName);
            item.setPath(packageInfo.applicationInfo.sourceDir);
            
            // Calculate app size
            File appFile = new File(packageInfo.applicationInfo.sourceDir);
            item.setSize(appFile.length());
            
            // Get additional info
            item.setInstallTime(packageInfo.firstInstallTime);
            item.setUpdateTime(packageInfo.lastUpdateTime);
            item.setVersion(packageInfo.versionName);
            
            // Determine app type
            if ((packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                item.setType("system_app");
                item.setDescription("System Application");
            } else {
                item.setType("user_app");
                item.setDescription("User Application");
            }
            
            return item;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private long getDirectorySize(File directory) {
        long size = 0;
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        size += getDirectorySize(file);
                    } else {
                        size += file.length();
                    }
                }
            }
        }
        return size;
    }
    
    private long clearDirectory(File directory) {
        long freed = 0;
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        freed += clearDirectory(file);
                        file.delete();
                    } else {
                        freed += file.length();
                        file.delete();
                    }
                }
            }
        }
        return freed;
    }
}










