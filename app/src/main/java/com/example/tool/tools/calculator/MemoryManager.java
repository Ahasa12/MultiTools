package com.example.tool.tools.calculator;

import android.content.Context;
import android.content.SharedPreferences;

public class MemoryManager {
    private static final String PREFS_NAME = "calculator_memory";
    private static final String KEY_MEMORY = "memory_value";
    private SharedPreferences prefs;
    
    public MemoryManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public void store(double value) {
        prefs.edit().putFloat(KEY_MEMORY, (float) value).apply();
    }
    
    public double recall() {
        return prefs.getFloat(KEY_MEMORY, 0);
    }
    
    public void add(double value) {
        double current = recall();
        store(current + value);
    }
    
    public void subtract(double value) {
        double current = recall();
        store(current - value);
    }
    
    public void clear() {
        prefs.edit().remove(KEY_MEMORY).apply();
    }
}









