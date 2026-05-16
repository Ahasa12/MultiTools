package com.example.tool.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AppConfig {
    
    private static final String PREFS_NAME = "multitool_prefs";
    private static AppConfig instance;
    private SharedPreferences prefs;
    
    // Preference keys
    public static final String KEY_THEME = "theme";
    public static final String KEY_TEMP_UNIT = "temp_unit";
    public static final String KEY_LANGUAGE = "language";
    public static final String KEY_FIRST_RUN = "first_run";
    public static final String KEY_WEATHER_API_KEY = "weather_api_key";
    
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_AUTO = "auto";
    
    private AppConfig(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public static void initialize(Context context) {
        if (instance == null) {
            instance = new AppConfig(context);
        }
    }
    
    public static AppConfig getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AppConfig not initialized");
        }
        return instance;
    }
    
    // Theme methods
    public String getTheme() {
        return prefs.getString(KEY_THEME, THEME_AUTO);
    }
    
    public void setTheme(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }
    
    // Temperature unit methods
    public String getTemperatureUnit() {
        return prefs.getString(KEY_TEMP_UNIT, "°C");
    }
    
    public void setTemperatureUnit(String unit) {
        prefs.edit().putString(KEY_TEMP_UNIT, unit).apply();
    }
    
    // First run check
    public boolean isFirstRun() {
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }
    
    public void setFirstRun(boolean firstRun) {
        prefs.edit().putBoolean(KEY_FIRST_RUN, firstRun).apply();
    }
    
    // API Keys
    public String getWeatherApiKey() {
        return prefs.getString(KEY_WEATHER_API_KEY, "");
    }
    
    public void setWeatherApiKey(String apiKey) {
        prefs.edit().putString(KEY_WEATHER_API_KEY, apiKey).apply();
    }
    
    // Clear all preferences
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}








