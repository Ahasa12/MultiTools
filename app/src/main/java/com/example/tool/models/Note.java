package com.example.tool.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String content;
    private String category;
    private String tags;
    private Date createdDate;
    private Date modifiedDate;
    private boolean isPinned;
    private boolean isArchived;
    private String color;
    private String reminderDate;
    private String attachments; // JSON array of attachment paths
    private String voiceNotePath;
    private String handwritingPath;
    
    public Note() {
        this.createdDate = new Date();
        this.modifiedDate = new Date();
        this.isPinned = false;
        this.isArchived = false;
        this.color = "#FFFFFF";
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    
    public Date getModifiedDate() { return modifiedDate; }
    public void setModifiedDate(Date modifiedDate) { this.modifiedDate = modifiedDate; }
    
    public boolean isPinned() { return isPinned; }
    public void setPinned(boolean pinned) { isPinned = pinned; }
    
    public boolean isArchived() { return isArchived; }
    public void setArchived(boolean archived) { isArchived = archived; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getReminderDate() { return reminderDate; }
    public void setReminderDate(String reminderDate) { this.reminderDate = reminderDate; }
    
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
    
    public String getVoiceNotePath() { return voiceNotePath; }
    public void setVoiceNotePath(String voiceNotePath) { this.voiceNotePath = voiceNotePath; }
    
    public String getHandwritingPath() { return handwritingPath; }
    public void setHandwritingPath(String handwritingPath) { this.handwritingPath = handwritingPath; }
}








