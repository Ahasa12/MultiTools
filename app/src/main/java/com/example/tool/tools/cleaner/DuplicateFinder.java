package com.example.tool.tools.cleaner;
import com.example.tool.models.CleanerItem;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DuplicateFinder {
    
    private Context context;
    
    public DuplicateFinder(Context context) {
        this.context = context;
    }
    
    public List<CleanerItem> findDuplicateFiles() {
        List<CleanerItem> duplicates = new ArrayList<>();
        Map<String, List<File>> fileMap = new HashMap<>();
        
        // Scan common directories for duplicates
        String[] scanPaths = {
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).getAbsolutePath(),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath(),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath(),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).getAbsolutePath()
        };
        
        for (String path : scanPaths) {
            File directory = new File(path);
            if (directory.exists() && directory.isDirectory()) {
                scanDirectoryForDuplicates(directory, fileMap);
            }
        }
        
        // Convert map to CleanerItem list
        for (Map.Entry<String, List<File>> entry : fileMap.entrySet()) {
            List<File> duplicateFiles = entry.getValue();
            if (duplicateFiles.size() > 1) {
                for (File file : duplicateFiles) {
                    CleanerItem item = new CleanerItem();
                    item.setName(file.getName());
                    item.setPath(file.getAbsolutePath());
                    item.setSize(file.length());
                    item.setType("duplicate");
                    item.setDescription("Duplicate file - " + duplicateFiles.size() + " copies");
                    duplicates.add(item);
                }
            }
        }
        
        return duplicates;
    }
    
    public List<CleanerItem> findDuplicateImages() {
        return findDuplicatesByExtension(new String[]{".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"});
    }
    
    public List<CleanerItem> findDuplicateVideos() {
        return findDuplicatesByExtension(new String[]{".mp4", ".avi", ".mkv", ".mov", ".wmv", ".flv"});
    }
    
    public List<CleanerItem> findDuplicateAudio() {
        return findDuplicatesByExtension(new String[]{".mp3", ".wav", ".flac", ".aac", ".m4a", ".ogg"});
    }
    
    public List<CleanerItem> findDuplicateDocuments() {
        return findDuplicatesByExtension(new String[]{".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt"});
    }
    
    private List<CleanerItem> findDuplicatesByExtension(String[] extensions) {
        List<CleanerItem> duplicates = new ArrayList<>();
        Map<String, List<File>> fileMap = new HashMap<>();
        
        for (String extension : extensions) {
            List<File> files = findFilesByExtension(Environment.getExternalStorageDirectory(), extension);
            
            for (File file : files) {
                try {
                    String checksum = calculateChecksum(file);
                    if (!fileMap.containsKey(checksum)) {
                        fileMap.put(checksum, new ArrayList<>());
                    }
                    fileMap.get(checksum).add(file);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        
        // Convert map to CleanerItem list
        for (Map.Entry<String, List<File>> entry : fileMap.entrySet()) {
            List<File> duplicateFiles = entry.getValue();
            if (duplicateFiles.size() > 1) {
                for (File file : duplicateFiles) {
                    CleanerItem item = new CleanerItem();
                    item.setName(file.getName());
                    item.setPath(file.getAbsolutePath());
                    item.setSize(file.length());
                    item.setType("duplicate");
                    item.setDescription("Duplicate " + getFileExtension(file) + " - " + duplicateFiles.size() + " copies");
                    duplicates.add(item);
                }
            }
        }
        
        return duplicates;
    }
    
    private void scanDirectoryForDuplicates(File directory, Map<String, List<File>> fileMap) {
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        scanDirectoryForDuplicates(file, fileMap);
                    } else if (file.length() > 0) {
                        // Skip empty files
                        try {
                            String checksum = calculateQuickChecksum(file);
                            if (!fileMap.containsKey(checksum)) {
                                fileMap.put(checksum, new ArrayList<>());
                            }
                            fileMap.get(checksum).add(file);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }
    
    private String calculateQuickChecksum(File file) {
        // Quick checksum based on file size and first few bytes
        StringBuilder checksum = new StringBuilder();
        checksum.append(file.length()).append("_");
        
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[1024];
            int bytesRead = input.read(buffer);
            if (bytesRead > 0) {
                // Use first 1024 bytes for quick comparison
                checksum.append(bytesToHex(buffer, 0, Math.min(bytesRead, 1024)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return checksum.toString();
    }
    
    private String calculateChecksum(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hash = digest.digest();
        return bytesToHex(hash, 0, hash.length);
    }
    
    private String bytesToHex(byte[] bytes, int offset, int length) {
        StringBuilder hex = new StringBuilder();
        for (int i = offset; i < offset + length && i < bytes.length; i++) {
            String hexByte = Integer.toHexString(0xff & bytes[i]);
            if (hexByte.length() == 1) {
                hex.append('0');
            }
            hex.append(hexByte);
        }
        return hex.toString();
    }
    
    private List<File> findFilesByExtension(File directory, String extension) {
        List<File> foundFiles = new ArrayList<>();
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        foundFiles.addAll(findFilesByExtension(file, extension));
                    } else if (file.getName().toLowerCase().endsWith(extension.toLowerCase())) {
                        foundFiles.add(file);
                    }
                }
            }
        }
        return foundFiles;
    }
    
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot > 0 && lastDot < name.length() - 1) {
            return name.substring(lastDot).toLowerCase();
        }
        return "";
    }
    
    public boolean areFilesIdentical(File file1, File file2) {
        if (file1.length() != file2.length()) {
            return false;
        }
        
        try {
            String checksum1 = calculateChecksum(file1);
            String checksum2 = calculateChecksum(file2);
            return checksum1.equals(checksum2);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public long deleteFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            long size = file.length();
            if (file.delete()) {
                return size;
            }
        }
        return 0;
    }
    
    public long deleteDuplicate(String checksum, boolean keepOne) {
        // This would delete all files with the same checksum
        // keeping one if keepOne is true
        return 0; // Implementation needed
    }
    
    public List<File> getDuplicateGroups() {
        // Returns groups of duplicate files
        List<File> groups = new ArrayList<>();
        // Implementation needed
        return groups;
    }
}










