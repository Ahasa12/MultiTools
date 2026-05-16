package com.example.tool.models;

public class DownloadItem {
    private long id;
    private String url;
    private String fileName;
    private String filePath;
    private long fileSize;
    private long downloadedSize;
    private int status;
    private String mimeType;
    private long speed;
    private long dateAdded;

    public static final int STATUS_QUEUED = 0;
    public static final int STATUS_DOWNLOADING = 1;
    public static final int STATUS_PAUSED = 2;
    public static final int STATUS_COMPLETED = 3;
    public static final int STATUS_ERROR = 4;

    public DownloadItem() {
        this.dateAdded = System.currentTimeMillis();
        this.status = STATUS_QUEUED;
    }

    public DownloadItem(String url, String fileName) {
        this.url = url;
        this.fileName = fileName;
        this.status = STATUS_QUEUED;
        this.dateAdded = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public long getDownloadedSize() { return downloadedSize; }
    public void setDownloadedSize(long downloadedSize) { this.downloadedSize = downloadedSize; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public long getSpeed() { return speed; }
    public void setSpeed(long speed) { this.speed = speed; }
    public long getDateAdded() { return dateAdded; }
    public void setDateAdded(long dateAdded) { this.dateAdded = dateAdded; }
    public long getBytesTotal() { return fileSize; }
    public long getBytesDownloaded() { return downloadedSize; }
    public long getSystemDownloadId() { return id; }
    public void setSystemDownloadId(long id) { this.id = id; }
    public void setProgress(int p) { }
    public void setBytesDownloaded(long b) { this.downloadedSize = b; }
    public void setBytesTotal(long b) { this.fileSize = b; }
    public void setErrorMessage(String e) { }
    public int getProgress() {
        if (fileSize <= 0) return 0;
        return (int) ((downloadedSize * 100) / fileSize);
    }
}

