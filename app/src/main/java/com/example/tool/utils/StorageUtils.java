package com.example.tool.utils;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import java.io.File;

public class StorageUtils {
    
    public static long getTotalInternalStorage() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        return totalBlocks * blockSize;
    }
    
    public static long getFreeInternalStorage() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long blockSize = stat.getBlockSizeLong();
        long freeBlocks = stat.getAvailableBlocksLong();
        return freeBlocks * blockSize;
    }
    
    public static long getUsedInternalStorage() {
        return getTotalInternalStorage() - getFreeInternalStorage();
    }
    
    public static long getTotalExternalStorage() {
        if (isExternalStorageAvailable()) {
            StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
            long blockSize = stat.getBlockSizeLong();
            long totalBlocks = stat.getBlockCountLong();
            return totalBlocks * blockSize;
        }
        return 0;
    }
    
    public static long getFreeExternalStorage() {
        if (isExternalStorageAvailable()) {
            StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
            long blockSize = stat.getBlockSizeLong();
            long freeBlocks = stat.getAvailableBlocksLong();
            return freeBlocks * blockSize;
        }
        return 0;
    }
    
    public static boolean isExternalStorageAvailable() {
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }
    
    public static long getDirectorySize(File directory) {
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
    
    public static String getStorageInfo(Context context) {
        long total = getTotalInternalStorage();
        long free = getFreeInternalStorage();
        long used = total - free;
        
        return String.format("Internal Storage: %s used of %s",
            formatSize(used), formatSize(total));
    }
    
    public static String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}








