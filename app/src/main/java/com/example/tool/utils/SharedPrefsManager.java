package com.example.tool.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class SharedPrefsManager {
    
    private static SharedPrefsManager instance;
    private SharedPreferences prefs;
    private Gson gson;
    
    private SharedPrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences("multitool_prefs", Context.MODE_PRIVATE);
        gson = new Gson();
    }
    
    public static synchronized SharedPrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefsManager(context);
        }
        return instance;
    }
    
    // String
    public void putString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }
    
    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }
    
    // Boolean
    public void putBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }
    
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }
    
    // Int
    public void putInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }
    
    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }
    
    // Long
    public void putLong(String key, long value) {
        prefs.edit().putLong(key, value).apply();
    }
    
    public long getLong(String key, long defaultValue) {
        return prefs.getLong(key, defaultValue);
    }
    
    // Float
    public void putFloat(String key, float value) {
        prefs.edit().putFloat(key, value).apply();
    }
    
    public float getFloat(String key, float defaultValue) {
        return prefs.getFloat(key, defaultValue);
    }
    
    // String Set
    public void putStringSet(String key, Set<String> value) {
        prefs.edit().putStringSet(key, value).apply();
    }
    
    public Set<String> getStringSet(String key, Set<String> defaultValue) {
        return prefs.getStringSet(key, defaultValue);
    }
    
    // Object (using Gson)
    public <T> void putObject(String key, T object) {
        String json = gson.toJson(object);
        prefs.edit().putString(key, json).apply();
    }
    
    public <T> T getObject(String key, Class<T> clazz) {
        String json = prefs.getString(key, null);
        if (json != null) {
            return gson.fromJson(json, clazz);
        }
        return null;
    }
    
    public <T> T getObject(String key, Type type) {
        String json = prefs.getString(key, null);
        if (json != null) {
            return gson.fromJson(json, type);
        }
        return null;
    }
    
    // List
    public <T> void putList(String key, java.util.List<T> list) {
        String json = gson.toJson(list);
        prefs.edit().putString(key, json).apply();
    }
    
    public <T> java.util.List<T> getList(String key, Class<T> clazz) {
        String json = prefs.getString(key, null);
        if (json != null) {
            Type type = TypeToken.getParameterized(java.util.ArrayList.class, clazz).getType();
            return gson.fromJson(json, type);
        }
        return new java.util.ArrayList<>();
    }
    
    // Clear
    public void clear() {
        prefs.edit().clear().apply();
    }
    
    public void remove(String key) {
        prefs.edit().remove(key).apply();
    }
    
    public boolean contains(String key) {
        return prefs.contains(key);
    }
}








