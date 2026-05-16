package com.example.tool.models;

import androidx.annotation.DrawableRes;

public class ToolItem {
    private int id;
    private String name;
    private String description;
    private String category;
    private int iconResId;
    private String activityClass;
    private boolean isPremium;
    private int sortOrder;
    
    public ToolItem() {}
    
    public ToolItem(int id, String name, String description, String category, 
                   @DrawableRes int iconResId, String activityClass, boolean isPremium, int sortOrder) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.iconResId = iconResId;
        this.activityClass = activityClass;
        this.isPremium = isPremium;
        this.sortOrder = sortOrder;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }
    
    public String getActivityClass() { return activityClass; }
    public void setActivityClass(String activityClass) { this.activityClass = activityClass; }
    
    public boolean isPremium() { return isPremium; }
    public void setPremium(boolean premium) { isPremium = premium; }
    
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}








