package com.example.tool.tools.filemanager;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.example.tool.models.FileItem;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.Collator;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class FileOperations {
    
    private Context context;
    
    public FileOperations(Context context) {
        this.context = context;
    }
    
    public boolean copyFile(File source, File destination) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Use MediaStore for Android 10+
                return copyFileUsingMediaStore(source, destination);
            } else {
                // Traditional file copy
                return copyFileTraditional(source, destination);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean copyFileTraditional(File source, File destination) throws IOException {
        FileInputStream inputStream = new FileInputStream(source);
        FileOutputStream outputStream = new FileOutputStream(destination);
        
        FileChannel sourceChannel = inputStream.getChannel();
        FileChannel destChannel = outputStream.getChannel();
        
        destChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
        
        sourceChannel.close();
        destChannel.close();
        inputStream.close();
        outputStream.close();
        
        return true;
    }
    
    private boolean copyFileUsingMediaStore(File source, File destination) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, destination.getName());
        values.put(MediaStore.MediaColumns.MIME_TYPE, getMimeType(destination.getName()));
        
        // Determine location based on destination path
        if (destination.getAbsolutePath().contains(Environment.DIRECTORY_DOWNLOADS)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        } else if (destination.getAbsolutePath().contains(Environment.DIRECTORY_DCIM)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM);
        } else if (destination.getAbsolutePath().contains(Environment.DIRECTORY_DOCUMENTS)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS);
        } else if (destination.getAbsolutePath().contains(Environment.DIRECTORY_PICTURES)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
        } else if (destination.getAbsolutePath().contains(Environment.DIRECTORY_MUSIC)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MUSIC);
        } else if (destination.getAbsolutePath().contains(Environment.DIRECTORY_MOVIES)) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES);
        }
        
        Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), values);
        if (uri == null) return false;
        
        OutputStream outputStream = resolver.openOutputStream(uri);
        if (outputStream == null) return false;
        
        InputStream inputStream = new FileInputStream(source);
        byte[] buffer = new byte[8192];
        int bytesRead;
        
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        
        inputStream.close();
        outputStream.close();
        
        return true;
    }
    
    public boolean moveFile(File source, File destination) {
        if (copyFile(source, destination)) {
            return deleteFile(source);
        }
        return false;
    }
    
    public boolean deleteFile(File file) {
        if (file.isDirectory()) {
            // Delete directory recursively
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    deleteFile(child);
                }
            }
        }
        return file.delete();
    }
    
    public boolean renameFile(File file, String newName) {
        File newFile = new File(file.getParent(), newName);
        return file.renameTo(newFile);
    }
    
    public boolean createDirectory(String path, String name) {
        File dir = new File(path, name);
        return dir.mkdirs();
    }
    
    public boolean createFile(String path, String name) {
        try {
            File file = new File(path, name);
            return file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void sortByName(List<FileItem> fileList) {
        Collections.sort(fileList, new Comparator<FileItem>() {
            @Override
            public int compare(FileItem f1, FileItem f2) {
                // Directories first
                if (f1.isDirectory() && !f2.isDirectory()) {
                    return -1;
                } else if (!f1.isDirectory() && f2.isDirectory()) {
                    return 1;
                }
                
                // Sort by name
                Collator collator = Collator.getInstance(Locale.getDefault());
                collator.setStrength(Collator.SECONDARY); // Case-insensitive
                return collator.compare(f1.getName(), f2.getName());
            }
        });
    }
    
    public void sortBySize(List<FileItem> fileList) {
        Collections.sort(fileList, new Comparator<FileItem>() {
            @Override
            public int compare(FileItem f1, FileItem f2) {
                // Directories first
                if (f1.isDirectory() && !f2.isDirectory()) {
                    return -1;
                } else if (!f1.isDirectory() && f2.isDirectory()) {
                    return 1;
                }
                
                // Sort by size (largest first)
                return Long.compare(f2.getSize(), f1.getSize());
            }
        });
    }
    
    public void sortByDate(List<FileItem> fileList) {
        Collections.sort(fileList, new Comparator<FileItem>() {
            @Override
            public int compare(FileItem f1, FileItem f2) {
                // Directories first
                if (f1.isDirectory() && !f2.isDirectory()) {
                    return -1;
                } else if (!f1.isDirectory() && f2.isDirectory()) {
                    return 1;
                }
                
                // Sort by date (newest first)
                return f2.getModifiedDate().compareTo(f1.getModifiedDate());
            }
        });
    }
    
    private String getMimeType(String fileName) {
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (fileName.endsWith(".png")) {
            return "image/png";
        } else if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        } else if (fileName.endsWith(".txt")) {
            return "text/plain";
        } else if (fileName.endsWith(".mp4")) {
            return "video/mp4";
        } else if (fileName.endsWith(".mp3")) {
            return "audio/mpeg";
        }
        return "application/octet-stream";
    }
    
    public long calculateDirectorySize(File directory) {
        long size = 0;
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        size += calculateDirectorySize(file);
                    } else {
                        size += file.length();
                    }
                }
            }
        }
        return size;
    }
}









