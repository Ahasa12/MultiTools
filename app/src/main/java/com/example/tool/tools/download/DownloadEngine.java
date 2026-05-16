package com.example.tool.tools.download;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DownloadEngine {
    
    private Context context;
    private ExecutorService executor;
    private Handler mainHandler;
    
    public DownloadEngine(Context context) {
        this.context = context;
        this.executor = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public void startDownload(String url, String destination, DownloadCallback callback) {
        executor.execute(() -> {
            try {
                URL downloadUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) downloadUrl.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    int fileLength = connection.getContentLength();
                    
                    InputStream inputStream = connection.getInputStream();
                    File outputFile = new File(destination);
                    FileOutputStream outputStream = new FileOutputStream(outputFile);
                    
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long totalBytesRead = 0;
                    
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                        totalBytesRead += bytesRead;
                        
                        if (fileLength > 0) {
                            final int progress = (int) ((totalBytesRead * 100) / fileLength);
                            mainHandler.post(() -> callback.onProgress(progress));
                        }
                    }
                    
                    outputStream.close();
                    inputStream.close();
                    
                    mainHandler.post(() -> callback.onComplete(outputFile.getAbsolutePath()));
                } else {
                    mainHandler.post(() -> callback.onError("Server returned code: " + responseCode));
                }
                
                connection.disconnect();
                
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    public void downloadChunked(String url, String destination, int threads, DownloadCallback callback) {
        // TODO: Implement multi-threaded download
    }
    
    public void resumeDownload(String url, String destination, long resumePosition, DownloadCallback callback) {
        executor.execute(() -> {
            try {
                URL downloadUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) downloadUrl.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Range", "bytes=" + resumePosition + "-");
                
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_PARTIAL) {
                    int fileLength = connection.getContentLength() + (int) resumePosition;
                    
                    InputStream inputStream = connection.getInputStream();
                    File outputFile = new File(destination);
                    FileOutputStream outputStream = new FileOutputStream(outputFile, true);
                    
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long totalBytesRead = resumePosition;
                    
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                        totalBytesRead += bytesRead;
                        
                        if (fileLength > 0) {
                            final int progress = (int) ((totalBytesRead * 100) / fileLength);
                            mainHandler.post(() -> callback.onProgress(progress));
                        }
                    }
                    
                    outputStream.close();
                    inputStream.close();
                    
                    mainHandler.post(() -> callback.onComplete(outputFile.getAbsolutePath()));
                } else {
                    mainHandler.post(() -> callback.onError("Resume not supported"));
                }
                
                connection.disconnect();
                
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    public void cancelDownload(String url) {
        // TODO: Implement download cancellation
    }
    
    public void pauseDownload(String url) {
        // TODO: Implement download pause
    }
    
    public interface DownloadCallback {
        void onProgress(int progress);
        void onComplete(String filePath);
        void onError(String error);
    }
}









