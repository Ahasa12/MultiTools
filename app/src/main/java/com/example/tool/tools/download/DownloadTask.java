package com.example.tool.tools.download;
public class DownloadTask {
    public static final int STATUS_PENDING=0,STATUS_DOWNLOADING=1,STATUS_PAUSED=2,STATUS_COMPLETED=3,STATUS_FAILED=4;
    private String url,fileName,savePath; private int status; private long dateAdded;
    public DownloadTask(){this.status=STATUS_PENDING;this.dateAdded=System.currentTimeMillis();}
    public DownloadTask(String url,String fileName,String savePath){this.url=url;this.fileName=fileName;this.savePath=savePath;this.status=STATUS_PENDING;this.dateAdded=System.currentTimeMillis();}
    public String getUrl(){return url;} public void setUrl(String u){url=u;}
    public String getFileName(){return fileName;} public void setFileName(String n){fileName=n;}
    public String getSavePath(){return savePath;} public void setSavePath(String p){savePath=p;}
    public int getStatus(){return status;} public void setStatus(int s){status=s;} public void setFileSize(long s){}
    public long getDateAdded(){return dateAdded;}
}

