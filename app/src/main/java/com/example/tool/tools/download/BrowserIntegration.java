package com.example.tool.tools.download;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.webkit.DownloadListener;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class BrowserIntegration {
    
    private Context context;
    private WebView webView;
    private DownloadManager downloadManager;
    
    public BrowserIntegration(Context context) {
        this.context = context;
        this.downloadManager = new DownloadManager(context);
    }
    
    public void setupWebView(WebView webView) {
        this.webView = webView;
        
        // Enable JavaScript
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        
        // Enable downloads
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, 
                                       String contentDisposition, String mimetype, long contentLength) {
                handleDownload(url, userAgent, contentDisposition, mimetype, contentLength);
            }
        });
        
        // Intercept page loads
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (isDownloadableUrl(url)) {
                    handleDownload(url, view.getSettings().getUserAgentString(), 
                                  null, getMimeTypeFromUrl(url), 0);
                    return true;
                }
                return false;
            }
        });
    }
    
    private void handleDownload(String url, String userAgent, 
                               String contentDisposition, String mimetype, long contentLength) {
        DownloadTask task = new DownloadTask("", "", "");
        task.setUrl(url);
        task.setFileName(extractFileName(url, contentDisposition));
        task.setFileSize(contentLength);
        
        // Show download dialog
        showDownloadDialog(task);
    }
    
    private boolean isDownloadableUrl(String url) {
        // Check for common downloadable file extensions
        String urlLower = url.toLowerCase();
        return urlLower.endsWith(".apk") ||
               urlLower.endsWith(".mp4") ||
               urlLower.endsWith(".mp3") ||
               urlLower.endsWith(".pdf") ||
               urlLower.endsWith(".zip") ||
               urlLower.endsWith(".rar") ||
               urlLower.endsWith(".exe") ||
               urlLower.endsWith(".doc") ||
               urlLower.endsWith(".docx") ||
               urlLower.endsWith(".xls") ||
               urlLower.endsWith(".xlsx");
    }
    
    private String extractFileName(String url, String contentDisposition) {
        if (contentDisposition != null && contentDisposition.contains("filename=")) {
            int start = contentDisposition.indexOf("filename=") + 9;
            int end = contentDisposition.indexOf(';', start);
            if (end == -1) {
                end = contentDisposition.length();
            }
            return contentDisposition.substring(start, end).replace("\"", "");
        }
        
        // Extract from URL
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        if (fileName.contains("?")) {
            fileName = fileName.substring(0, fileName.indexOf('?'));
        }
        return fileName;
    }
    
    private String getMimeTypeFromUrl(String url) {
        String extension = "";
        int lastDot = url.lastIndexOf('.');
        if (lastDot > 0 && lastDot < url.length() - 1) {
            int end = url.indexOf('?', lastDot);
            if (end == -1) {
                end = url.length();
            }
            extension = url.substring(lastDot + 1, end).toLowerCase();
        }
        
        switch (extension) {
            case "mp4": return "video/mp4";
            case "mp3": return "audio/mpeg";
            case "pdf": return "application/pdf";
            case "jpg":
            case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "zip": return "application/zip";
            default: return "application/octet-stream";
        }
    }
    
    private void showDownloadDialog(DownloadTask task) {
        // TODO: Show dialog with download options
    }
    
    public void detectLinks(String html) {
        // Parse HTML to find download links
        // This would require HTML parsing library
    }
    
    public void interceptDownload(Intent intent) {
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            Uri data = intent.getData();
            if (data != null && isDownloadableUrl(data.toString())) {
                handleDownload(data.toString(), "", null, null, 0);
            }
        }
    }
    
    public class DownloadManager {
        private Context context;
        
        public DownloadManager(Context context) {
            this.context = context;
        }
        
        public void startDownload(String url) {
            // Start download using system DownloadManager
            android.app.DownloadManager.Request request = 
                new android.app.DownloadManager.Request(Uri.parse(url));
            request.setNotificationVisibility(
                android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            
            android.app.DownloadManager downloadManager = 
                (android.app.DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            downloadManager.enqueue(request);
        }
    }
}









