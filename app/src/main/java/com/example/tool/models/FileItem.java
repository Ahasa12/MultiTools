package com.example.tool.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.File;
import java.util.Date;

@Entity(tableName = "files")
public class FileItem {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String path;
    private String parentPath;
    private long size;
    private boolean isDirectory;
    private String mimeType;
    private String extension;
    private Date modifiedDate;
    private Date accessedDate;
    private boolean isHidden;
    private boolean isFavorite;
    private String tags;
    private String thumbnailPath;
    private String cloudProvider; // null for local, "google_drive", "dropbox", etc.
    private String cloudId;
    private String checksum;
    private String metadata; // JSON string for additional metadata
    
    @Ignore
    private boolean isSelected;
    
    public FileItem() {
        this.modifiedDate = new Date();
        this.accessedDate = new Date();
        this.isHidden = false;
        this.isFavorite = false;
    }
    
    public FileItem(File file) {
        this.name = file.getName();
        this.path = file.getAbsolutePath();
        this.parentPath = file.getParent();
        this.size = file.length();
        this.isDirectory = file.isDirectory();
        this.modifiedDate = new Date(file.lastModified());
        this.accessedDate = new Date();
        this.isHidden = file.isHidden();
        
        if (!isDirectory) {
            int dotIndex = name.lastIndexOf('.');
            if (dotIndex > 0) {
                this.extension = name.substring(dotIndex + 1).toLowerCase();
            }
        }
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    
    public String getParentPath() { return parentPath; }
    public void setParentPath(String parentPath) { this.parentPath = parentPath; }
    
    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }
    
    public boolean isDirectory() { return isDirectory; }
    public void setDirectory(boolean directory) { isDirectory = directory; }
    
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    
    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }
    
    public Date getModifiedDate() { return modifiedDate; }
    public void setModifiedDate(Date modifiedDate) { this.modifiedDate = modifiedDate; }
    
    public Date getAccessedDate() { return accessedDate; }
    public void setAccessedDate(Date accessedDate) { this.accessedDate = accessedDate; }
    
    public boolean isHidden() { return isHidden; }
    public void setHidden(boolean hidden) { isHidden = hidden; }
    
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    
    public String getThumbnailPath() { return thumbnailPath; }
    public void setThumbnailPath(String thumbnailPath) { this.thumbnailPath = thumbnailPath; }
    
    public String getCloudProvider() { return cloudProvider; }
    public void setCloudProvider(String cloudProvider) { this.cloudProvider = cloudProvider; }
    
    public String getCloudId() { return cloudId; }
    public void setCloudId(String cloudId) { this.cloudId = cloudId; }
    
    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
    
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
    
    // Helper methods
    public String getFormattedSize() {
        if (isDirectory) return "";
        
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
    
    public String getIconName() {
        if (isDirectory) {
            return "folder";
        }
        
        if (extension == null) {
            return "file";
        }
        
        switch (extension.toLowerCase()) {
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "bmp":
            case "webp":
                return "image";
                
            case "mp4":
            case "avi":
            case "mkv":
            case "mov":
            case "wmv":
                return "video";
                
            case "mp3":
            case "wav":
            case "flac":
            case "aac":
            case "m4a":
                return "audio";
                
            case "pdf":
                return "pdf";
                
            case "doc":
            case "docx":
                return "word";
                
            case "xls":
            case "xlsx":
                return "excel";
                
            case "ppt":
            case "pptx":
                return "powerpoint";
                
            case "txt":
            case "rtf":
            case "md":
                return "text";
                
            case "zip":
            case "rar":
            case "7z":
            case "tar":
            case "gz":
                return "archive";
                
            default:
                return "file";
        }
    }
}








