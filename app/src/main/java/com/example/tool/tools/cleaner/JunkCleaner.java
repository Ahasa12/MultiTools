package com.example.tool.tools.cleaner;
import com.example.tool.models.CleanerItem;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class JunkCleaner {
    
    private Context context;
    
    public JunkCleaner(Context context) {
        this.context = context;
    }
    
    public long calculateJunkSize() {
        long totalSize = 0;
        totalSize += calculateCacheSize();
        totalSize += calculateResidualFilesSize();
        totalSize += calculateApkFilesSize();
        totalSize += calculateTempFilesSize();
        totalSize += calculateThumbnailCacheSize();
        return totalSize;
    }
    
    public long calculateCacheSize() {
        long cacheSize = 0;
        
        // App cache directory
        File cacheDir = context.getCacheDir();
        cacheSize += getDirectorySize(cacheDir);
        
        // External cache directories
        File[] externalCacheDirs = context.getExternalCacheDirs();
        for (File dir : externalCacheDirs) {
            if (dir != null) {
                cacheSize += getDirectorySize(dir);
            }
        }
        
        // Browser cache (common paths)
        String[] browserCachePaths = {
            Environment.getExternalStorageDirectory() + "/Android/data/com.android.chrome/cache",
            Environment.getExternalStorageDirectory() + "/Android/data/com.android.browser/cache",
            Environment.getExternalStorageDirectory() + "/Android/data/org.mozilla.firefox/cache"
        };
        
        for (String path : browserCachePaths) {
            File dir = new File(path);
            if (dir.exists()) {
                cacheSize += getDirectorySize(dir);
            }
        }
        
        return cacheSize;
    }
    
    public long calculateResidualFilesSize() {
        long residualSize = 0;
        
        // Check common residual file locations
        String[] residualPaths = {
            Environment.getExternalStorageDirectory() + "/.temp",
            Environment.getExternalStorageDirectory() + "/tmp",
            Environment.getExternalStorageDirectory() + "/.trash",
            Environment.getExternalStorageDirectory() + "/LOST.DIR"
        };
        
        for (String path : residualPaths) {
            File dir = new File(path);
            if (dir.exists()) {
                residualSize += getDirectorySize(dir);
            }
        }
        
        // Check for files with .tmp extension
        residualSize += scanForExtension(Environment.getExternalStorageDirectory(), ".tmp");
        residualSize += scanForExtension(Environment.getExternalStorageDirectory(), ".temp");
        residualSize += scanForExtension(Environment.getExternalStorageDirectory(), ".bak");
        residualSize += scanForExtension(Environment.getExternalStorageDirectory(), ".old");
        
        return residualSize;
    }
    
    public long calculateApkFilesSize() {
        long apkSize = 0;
        
        // Download directory (common for APKs)
        File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (downloadDir.exists()) {
            apkSize += scanForExtension(downloadDir, ".apk");
        }
        
        // Also check root of external storage
        apkSize += scanForExtension(Environment.getExternalStorageDirectory(), ".apk");
        
        return apkSize;
    }
    
    public long calculateTempFilesSize() {
        long tempSize = 0;
        
        // System temp directory
        File tempDir = new File("/data/local/tmp");
        if (tempDir.exists()) {
            tempSize += getDirectorySize(tempDir);
        }
        
        // App-specific temp directories
        File[] externalDirs = context.getExternalFilesDirs(null);
        for (File dir : externalDirs) {
            if (dir != null) {
                File temp = new File(dir.getParent(), "temp");
                if (temp.exists()) {
                    tempSize += getDirectorySize(temp);
                }
            }
        }
        
        return tempSize;
    }
    
    public long calculateThumbnailCacheSize() {
        long thumbnailSize = 0;
        
        // Thumbnail cache directory
        File thumbnailDir = new File(Environment.getExternalStorageDirectory() + "/DCIM/.thumbnails");
        if (thumbnailDir.exists()) {
            thumbnailSize += getDirectorySize(thumbnailDir);
        }
        
        // Android thumbnail cache
        File androidThumbDir = new File(Environment.getExternalStorageDirectory() + "/Android/data/com.android.providers.media/thumbnail");
        if (androidThumbDir.exists()) {
            thumbnailSize += getDirectorySize(androidThumbDir);
        }
        
        return thumbnailSize;
    }
    
    public List<CleanerItem> getJunkFiles() {
        List<CleanerItem> junkItems = new ArrayList<>();
        
        // Cache files
        addCacheFiles(junkItems);
        
        // Residual files
        addResidualFiles(junkItems);
        
        // APK files
        addApkFiles(junkItems);
        
        // Temp files
        addTempFiles(junkItems);
        
        // Thumbnail cache
        addThumbnailFiles(junkItems);
        
        return junkItems;
    }
    
    private void addCacheFiles(List<CleanerItem> items) {
        // App cache
        File cacheDir = context.getCacheDir();
        addDirectoryFiles(items, cacheDir, "App Cache", "cache");
        
        // External cache
        File[] externalCacheDirs = context.getExternalCacheDirs();
        for (File dir : externalCacheDirs) {
            if (dir != null) {
                addDirectoryFiles(items, dir, "External Cache", "cache");
            }
        }
    }
    
    private void addResidualFiles(List<CleanerItem> items) {
        // Scan for .tmp, .temp, .bak, .old files
        String[] extensions = {".tmp", ".temp", ".bak", ".old"};
        
        for (String ext : extensions) {
            List<File> files = findFilesByExtension(Environment.getExternalStorageDirectory(), ext);
            for (File file : files) {
                CleanerItem item = new CleanerItem();
                item.setName(file.getName());
                item.setPath(file.getAbsolutePath());
                item.setSize(file.length());
                item.setType("residual");
                item.setDescription("Temporary file");
                items.add(item);
            }
        }
    }
    
    private void addApkFiles(List<CleanerItem> items) {
        List<File> apkFiles = findFilesByExtension(Environment.getExternalStorageDirectory(), ".apk");
        for (File file : apkFiles) {
            CleanerItem item = new CleanerItem();
            item.setName(file.getName());
            item.setPath(file.getAbsolutePath());
            item.setSize(file.length());
            item.setType("apk");
            item.setDescription("APK installation file");
            items.add(item);
        }
    }
    
    private void addTempFiles(List<CleanerItem> items) {
        // TODO: Add temp files
    }
    
    private void addThumbnailFiles(List<CleanerItem> items) {
        // TODO: Add thumbnail files
    }
    
    public long cleanAllJunk() {
        long totalFreed = 0;
        
        totalFreed += clearAllCache();
        totalFreed += deleteAllResidualFiles();
        totalFreed += deleteAllApkFiles();
        totalFreed += clearTempFiles();
        totalFreed += clearThumbnailCache();
        
        return totalFreed;
    }
    
    public long clearAllCache() {
        long freed = 0;
        
        // Clear app cache
        freed += clearDirectory(context.getCacheDir());
        
        // Clear external cache
        File[] externalCacheDirs = context.getExternalCacheDirs();
        for (File dir : externalCacheDirs) {
            if (dir != null) {
                freed += clearDirectory(dir);
            }
        }
        
        return freed;
    }
    
    public long clearAppCache(String packageName) {
        // This requires root or system permission
        // For now, we can only clear our own app's cache
        if (packageName.equals(context.getPackageName())) {
            return clearDirectory(context.getCacheDir());
        }
        return 0;
    }
    
    public long deleteResidualFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            long size = file.length();
            if (file.delete()) {
                return size;
            }
        }
        return 0;
    }
    
    public long deleteAllResidualFiles() {
        long freed = 0;
        
        // Delete .tmp, .temp, .bak, .old files
        String[] extensions = {".tmp", ".temp", ".bak", ".old"};
        
        for (String ext : extensions) {
            List<File> files = findFilesByExtension(Environment.getExternalStorageDirectory(), ext);
            for (File file : files) {
                if (file.delete()) {
                    freed += file.length();
                }
            }
        }
        
        return freed;
    }
    
    public long deleteApkFile(String path) {
        File file = new File(path);
        if (file.exists() && file.getName().endsWith(".apk")) {
            long size = file.length();
            if (file.delete()) {
                return size;
            }
        }
        return 0;
    }
    
    public long deleteAllApkFiles() {
        long freed = 0;
        List<File> apkFiles = findFilesByExtension(Environment.getExternalStorageDirectory(), ".apk");
        
        for (File file : apkFiles) {
            if (file.delete()) {
                freed += file.length();
            }
        }
        
        return freed;
    }
    
    public long clearTempFiles() {
        // TODO: Clear temp files
        return 0;
    }
    
    public long clearThumbnailCache() {
        // TODO: Clear thumbnail cache
        return 0;
    }
    
    // Helper methods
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
    
    private void addDirectoryFiles(List<CleanerItem> items, File directory, String category, String type) {
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    CleanerItem item = new CleanerItem();
                    item.setName(file.getName());
                    item.setPath(file.getAbsolutePath());
                    item.setSize(file.length());
                    item.setType(type);
                    item.setDescription(category);
                    items.add(item);
                }
            }
        }
    }
    
    private long scanForExtension(File directory, String extension) {
        long size = 0;
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        size += scanForExtension(file, extension);
                    } else if (file.getName().toLowerCase().endsWith(extension)) {
                        size += file.length();
                    }
                }
            }
        }
        return size;
    }
    
    private List<File> findFilesByExtension(File directory, String extension) {
        List<File> foundFiles = new ArrayList<>();
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        foundFiles.addAll(findFilesByExtension(file, extension));
                    } else if (file.getName().toLowerCase().endsWith(extension)) {
                        foundFiles.add(file);
                    }
                }
            }
        }
        return foundFiles;
    }
}










