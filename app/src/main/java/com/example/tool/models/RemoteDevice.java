package com.example.tool.models;

import java.util.Map;

public class RemoteDevice {
    
    private int id;
    private String name;
    private String brand;
    private String type; // TV, AC, Audio, etc.
    private String model;
    private int irFrequency;
    private String icon;
    private boolean isLearned;
    private Map<String, String> commands; // command name -> IR pattern
    
    public RemoteDevice() {
        this.id = (int) System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public int getIrFrequency() { return irFrequency; }
    public void setIrFrequency(int irFrequency) { this.irFrequency = irFrequency; }
    
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    
    public boolean isLearned() { return isLearned; }
    public void setLearned(boolean learned) { isLearned = learned; }
    
    public Map<String, String> getCommands() { return commands; }
    public void setCommands(Map<String, String> commands) { this.commands = commands; }
    
    public String getCommandPattern(String command) {
        return commands != null ? commands.get(command) : null;
    }
    
    public void setCommandPattern(String command, String pattern) {
        if (commands != null) {
            commands.put(command, pattern);
        }
    }
    
    public String getDisplayName() {
        return brand + " " + name + " (" + type + ")";
    }
    
    public String getIconResourceName() {
        if (icon != null && !icon.isEmpty()) {
            return icon;
        }
        switch (type.toLowerCase()) {
            case "tv":
                return "ic_tv";
            case "ac":
                return "ic_ac";
            case "audio":
                return "ic_speaker";
            case "dvd":
                return "ic_dvd";
            case "projector":
                return "ic_projector";
            default:
                return "ic_remote";
        }
    }
}








