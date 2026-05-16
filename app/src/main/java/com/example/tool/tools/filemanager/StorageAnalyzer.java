package com.example.tool.tools.filemanager;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;

import com.example.tool.models.FileItem;
import com.example.tool.utils.FileFormatUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StorageAnalyzer {
    
    private Context context;
    private FileOperations fileOperations;
    
    public StorageAnalyzer(Context context) {
        this.context = context;
        this.fileOperations = new FileOperations(context);
    }
    
    public StorageInfo getStorageInfo() {
        StorageInfo info = new StorageInfo();
        
        // Internal storage
        File internalStorage = Environment.getDataDirectory();
        StatFs stat = new StatFs(internalStorage.getPath());
        
        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        long availableBlocks = stat.getAvailableBlocksLong();
        
        info.internalTotal = totalBlocks * blockSize;
        info.internalFree = availableBlocks * blockSize;
        info.internalUsed = info.internalTotal - info.internalFree;
        
        // External storage (SD card)
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            File externalStorage = Environment.getExternalStorageDirectory();
            stat = new StatFs(externalStorage.getPath());
            
            blockSize = stat.getBlockSizeLong();
            totalBlocks = stat.getBlockCountLong();
            availableBlocks = stat.getAvailableBlocksLong();
            
            info.externalTotal = totalBlocks * blockSize;
            info.externalFree = availableBlocks * blockSize;
            info.externalUsed = info.externalTotal - info.externalFree;
        }
        
        return info;
    }
    
    public List<FileItem> getLargeFiles(long minSize) {
        List<FileItem> largeFiles = new ArrayList<>();
        scanForLargeFiles(Environment.getExternalStorageDirectory(), largeFiles, minSize);
        return largeFiles;
    }
    
    private void scanForLargeFiles(File directory, List<FileItem> largeFiles, long minSize) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    scanForLargeFiles(file, largeFiles, minSize);
                } else if (file.length() >= minSize) {
                    largeFiles.add(new FileItem(file));
                }
            }
        }
    }
    
    public List<FileItem> getDuplicateFiles() {
        List<FileItem> duplicates = new ArrayList<>();
        // TODO: Implement duplicate file detection
        // This would involve hashing files and comparing checksums
        return duplicates;
    }
    
    public List<FileItem> getFilesByCategory(String category) {
        List<FileItem> files = new ArrayList<>();
        scanForCategoryFiles(Environment.getExternalStorageDirectory(), files, category);
        return files;
    }
    
    private void scanForCategoryFiles(File directory, List<FileItem> files, String category) {
        File[] fileList = directory.listFiles();
        if (fileList != null) {
            for (File file : fileList) {
                if (file.isDirectory()) {
                    scanForCategoryFiles(file, files, category);
                } else {
                    String fileCategory = FileFormatUtils.getFileCategory(file);
                    if (fileCategory.toLowerCase().contains(category.toLowerCase())) {
                        files.add(new FileItem(file));
                    }
                }
            }
        }
    }
    
    public List<FileItem> searchFiles(String query) {
        List<FileItem> results = new ArrayList<>();
        scanForSearch(Environment.getExternalStorageDirectory(), results, query.toLowerCase());
        return results;
    }
    
    private void scanForSearch(File directory, List<FileItem> results, String query) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    scanForSearch(file, results, query);
                }
                
                if (file.getName().toLowerCase().contains(query)) {
                    results.add(new FileItem(file));
                }
            }
        }
    }
    
    public long calculateJunkSize() {
        long junkSize = 0;
        
        // Cache directories
        junkSize += calculateDirectorySize(new File(context.getCacheDir().getPath()));
        
        // App specific cache directories
        File[] externalCacheDirs = context.getExternalCacheDirs();
        for (File cacheDir : externalCacheDirs) {
            if (cacheDir != null) {
                junkSize += calculateDirectorySize(cacheDir);
            }
        }
        
        // TODO: Add more junk file locations
        // - Temp files
        // - Thumbnail cache
        // - Download history
        
        return junkSize;
    }
    
    private long calculateDirectorySize(File directory) {
        return fileOperations.calculateDirectorySize(directory);
    }
    
    public static class StorageInfo {
        public long internalTotal;
        public long internalUsed;
        public long internalFree;
        public long externalTotal;
        public long externalUsed;
        public long externalFree;
    }
}









