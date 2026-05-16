package com.example.tool.tools.filemanager;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import com.example.tool.models.FileItem;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileSearchHelper {
    
    private Context context;
    private ExecutorService executor;
    
    public FileSearchHelper(Context context) {
        this.context = context;
        this.executor = Executors.newSingleThreadExecutor();
    }
    
    public void searchFiles(String query, SearchCallback callback) {
        executor.execute(() -> {
            List<FileItem> results = new ArrayList<>();
            
            // Search in MediaStore (quick search)
            results.addAll(searchMediaStore(query));
            
            // Search in file system (comprehensive search)
            results.addAll(searchFileSystem(query));
            
            callback.onSearchComplete(results);
        });
    }
    
    private List<FileItem> searchMediaStore(String query) {
        List<FileItem> results = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();
        
        // Search images
        Uri imageUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.TITLE,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.SIZE
        };
        String selection = MediaStore.Images.Media.TITLE + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%"};
        
        Cursor cursor = contentResolver.query(imageUri, projection, selection, selectionArgs, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                FileItem item = new FileItem();
                item.setName(cursor.getString(1));
                item.setPath(cursor.getString(2));
                item.setSize(cursor.getLong(4));
                results.add(item);
            }
            cursor.close();
        }
        
        // Search videos, audio, documents similarly...
        
        return results;
    }
    
    private List<FileItem> searchFileSystem(String query) {
        List<FileItem> results = new ArrayList<>();
        File root = Environment.getExternalStorageDirectory();
        searchDirectory(root, query, results);
        return results;
    }
    
    private void searchDirectory(File directory, String query, List<FileItem> results) {
        if (directory == null || !directory.exists()) return;
        
        File[] files = directory.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                // Limit recursion depth
                searchDirectory(file, query, results);
            } else if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(new FileItem(file));
            }
            
            // Limit results to prevent too many
            if (results.size() > 100) break;
        }
    }
    
    public void searchByType(String mimeType, SearchCallback callback) {
        executor.execute(() -> {
            List<FileItem> results = new ArrayList<>();
            ContentResolver contentResolver = context.getContentResolver();
            
            Uri uri = MediaStore.Files.getContentUri("external");
            String[] projection = {
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.MIME_TYPE
            };
            String selection = MediaStore.Files.FileColumns.MIME_TYPE + " LIKE ?";
            String[] selectionArgs = new String[]{mimeType + "%"};
            
            Cursor cursor = contentResolver.query(uri, projection, selection, selectionArgs, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    FileItem item = new FileItem();
                    item.setName(cursor.getString(1));
                    item.setPath(cursor.getString(2));
                    item.setSize(cursor.getLong(3));
                    item.setMimeType(cursor.getString(4));
                    results.add(item);
                }
                cursor.close();
            }
            
            callback.onSearchComplete(results);
        });
    }
    
    public void searchBySize(long minSize, long maxSize, SearchCallback callback) {
        executor.execute(() -> {
            List<FileItem> results = new ArrayList<>();
            ContentResolver contentResolver = context.getContentResolver();
            
            Uri uri = MediaStore.Files.getContentUri("external");
            String[] projection = {
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.SIZE
            };
            String selection = MediaStore.Files.FileColumns.SIZE + " BETWEEN ? AND ?";
            String[] selectionArgs = new String[]{String.valueOf(minSize), String.valueOf(maxSize)};
            
            Cursor cursor = contentResolver.query(uri, projection, selection, selectionArgs, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    FileItem item = new FileItem();
                    item.setName(cursor.getString(1));
                    item.setPath(cursor.getString(2));
                    item.setSize(cursor.getLong(3));
                    results.add(item);
                }
                cursor.close();
            }
            
            callback.onSearchComplete(results);
        });
    }
    
    public void searchByDate(long startDate, long endDate, SearchCallback callback) {
        executor.execute(() -> {
            List<FileItem> results = new ArrayList<>();
            ContentResolver contentResolver = context.getContentResolver();
            
            Uri uri = MediaStore.Files.getContentUri("external");
            String[] projection = {
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.DATE_MODIFIED
            };
            String selection = MediaStore.Files.FileColumns.DATE_MODIFIED + " BETWEEN ? AND ?";
            String[] selectionArgs = new String[]{String.valueOf(startDate), String.valueOf(endDate)};
            
            Cursor cursor = contentResolver.query(uri, projection, selection, selectionArgs, null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    FileItem item = new FileItem();
                    item.setName(cursor.getString(1));
                    item.setPath(cursor.getString(2));
                    results.add(item);
                }
                cursor.close();
            }
            
            callback.onSearchComplete(results);
        });
    }
    
    public void cancelSearch() {
        executor.shutdownNow();
    }
    
    public interface SearchCallback {
        void onSearchComplete(List<FileItem> results);
    }
}









