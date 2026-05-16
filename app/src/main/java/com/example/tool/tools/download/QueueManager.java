package com.example.tool.tools.download;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.PriorityBlockingQueue;

public class QueueManager {
    
    private Context context;
    private SharedPreferences prefs;
    private PriorityBlockingQueue<DownloadTask> queue;
    private static final String PREFS_NAME = "download_queue";
    private static final String KEY_QUEUE = "queue";
    
    public QueueManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.queue = new PriorityBlockingQueue<>();
        loadQueue();
    }
    
    public void addToQueue(DownloadTask task) {
        queue.add(task);
        saveQueue();
    }
    
    public DownloadTask getNextTask() {
        return queue.poll();
    }
    
    public boolean removeFromQueue(DownloadTask task) {
        boolean removed = queue.remove(task);
        if (removed) {
            saveQueue();
        }
        return removed;
    }
    
    public void clearQueue() {
        queue.clear();
        saveQueue();
    }
    
    public List<DownloadTask> getAllTasks() {
        return new ArrayList<>(queue);
    }
    
    public int getQueueSize() {
        return queue.size();
    }
    
    public boolean hasPendingTasks() {
        return !queue.isEmpty();
    }
    
    public void reorderQueue(List<DownloadTask> newOrder) {
        queue.clear();
        queue.addAll(newOrder);
        saveQueue();
    }
    
    public void moveToFront(DownloadTask task) {
        if (queue.remove(task)) {
            queue.add(task); // Priority queue will handle priority
            saveQueue();
        }
    }
    
    public void setPriority(DownloadTask task, int priority) {
        if (queue.remove(task)) {
            task.setPriority(priority);
            queue.add(task);
            saveQueue();
        }
    }
    
    private void saveQueue() {
        JSONArray jsonArray = new JSONArray();
        for (DownloadTask task : queue) {
            try {
                JSONObject json = new JSONObject();
                json.put("id", task.getId());
                json.put("url", task.getUrl());
                json.put("destination", task.getDestination());
                json.put("fileName", task.getFileName());
                json.put("fileSize", task.getFileSize());
                json.put("priority", task.getPriority());
                json.put("status", task.getStatus());
                json.put("dateAdded", task.getDateAdded());
                jsonArray.put(json);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit().putString(KEY_QUEUE, jsonArray.toString()).apply();
    }
    
    private void loadQueue() {
        String json = prefs.getString(KEY_QUEUE, "[]");
        try {
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                DownloadTask task = new DownloadTask();
                task.setId(jsonObject.getLong("id"));
                task.setUrl(jsonObject.getString("url"));
                task.setDestination(jsonObject.getString("destination"));
                task.setFileName(jsonObject.getString("fileName"));
                task.setFileSize(jsonObject.getLong("fileSize"));
                task.setPriority(jsonObject.getInt("priority"));
                task.setStatus(jsonObject.getInt("status"));
                task.setDateAdded(jsonObject.getLong("dateAdded"));
                queue.add(task);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    public static class DownloadTask implements Comparable<DownloadTask> {
        public static final int STATUS_QUEUED = 0;
        public static final int STATUS_DOWNLOADING = 1;
        public static final int STATUS_PAUSED = 2;
        public static final int STATUS_COMPLETED = 3;
        public static final int STATUS_ERROR = 4;
        
        private long id;
        private String url;
        private String destination;
        private String fileName;
        private long fileSize;
        private int priority;
        private int status;
        private long dateAdded;
        private long bytesDownloaded;
        private String errorMessage;
        
        public DownloadTask() {
            this.id = System.currentTimeMillis();
            this.dateAdded = System.currentTimeMillis();
            this.status = STATUS_QUEUED;
            this.priority = 5; // Default priority (1-10, 1 highest)
        }
        
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
        
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        
        public int getPriority() { return priority; }
        public void setPriority(int priority) { this.priority = priority; }
        
        public int getStatus() { return status; }
        public void setStatus(int status) { this.status = status; }
        
        public long getDateAdded() { return dateAdded; }
        public void setDateAdded(long dateAdded) { this.dateAdded = dateAdded; }
        
        public long getBytesDownloaded() { return bytesDownloaded; }
        public void setBytesDownloaded(long bytesDownloaded) { this.bytesDownloaded = bytesDownloaded; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        @Override
        public int compareTo(DownloadTask other) {
            // Higher priority first (lower number = higher priority)
            return Integer.compare(this.priority, other.priority);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (obj instanceof DownloadTask) {
                return this.id == ((DownloadTask) obj).id;
            }
            return false;
        }
    }
}









