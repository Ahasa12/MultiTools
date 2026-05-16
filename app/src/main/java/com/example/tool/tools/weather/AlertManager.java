package com.example.tool.tools.weather;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.tool.models.WeatherData;
import java.util.ArrayList;
import java.util.List;

public class AlertManager {
    
    private Context context;
    private SharedPreferences prefs;
    private List<WeatherAlert> activeAlerts;
    private WeatherAlert currentAlert;
    
    public AlertManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences("weather_alerts", Context.MODE_PRIVATE);
        this.activeAlerts = new ArrayList<>();
    }
    
    public boolean checkForAlerts(WeatherData weather) {
        activeAlerts.clear();
        
        // Check temperature alerts
        checkTemperatureAlerts(weather.getTemperature());
        
        // Check wind speed alerts
        checkWindAlerts(weather.getWindSpeed());
        
        // Check precipitation alerts
        checkPrecipitationAlerts(weather.getCondition());
        
        // Check extreme weather
        checkExtremeWeather(weather.getCondition());
        
        return !activeAlerts.isEmpty();
    }
    
    private void checkTemperatureAlerts(double temperature) {
        int tempThreshold = prefs.getInt("temp_threshold", 35);
        
        if (temperature > tempThreshold) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "High Temperature";
            alert.severity = "Warning";
            alert.message = String.format("Temperature above %d°C", tempThreshold);
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
            currentAlert = alert;
        }
        
        int coldThreshold = prefs.getInt("cold_threshold", 0);
        if (temperature < coldThreshold) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "Low Temperature";
            alert.severity = "Warning";
            alert.message = String.format("Temperature below %d°C", coldThreshold);
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
            currentAlert = alert;
        }
    }
    
    private void checkWindAlerts(double windSpeed) {
        int windThreshold = prefs.getInt("wind_threshold", 50);
        
        if (windSpeed > windThreshold) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "High Wind";
            alert.severity = "Warning";
            alert.message = String.format("Wind speed above %d km/h", windThreshold);
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
            currentAlert = alert;
        }
    }
    
    private void checkPrecipitationAlerts(String condition) {
        if (condition.toLowerCase().contains("rain") || condition.toLowerCase().contains("snow")) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "Precipitation";
            alert.severity = "Notice";
            alert.message = "Precipitation expected";
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
        }
    }
    
    private void checkExtremeWeather(String condition) {
        String lowerCondition = condition.toLowerCase();
        
        if (lowerCondition.contains("thunderstorm") || lowerCondition.contains("tornado")) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "Severe Weather";
            alert.severity = "Severe";
            alert.message = "Severe weather detected. Take precautions.";
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
            currentAlert = alert;
        }
        
        if (lowerCondition.contains("hurricane") || lowerCondition.contains("typhoon")) {
            WeatherAlert alert = new WeatherAlert();
            alert.type = "Hurricane Warning";
            alert.severity = "Extreme";
            alert.message = "Hurricane warning in effect";
            alert.timestamp = System.currentTimeMillis();
            activeAlerts.add(alert);
            currentAlert = alert;
        }
    }
    
    public void setAlertThreshold(String type, int value) {
        prefs.edit().putInt(type + "_threshold", value).apply();
    }
    
    public List<WeatherAlert> getActiveAlerts() {
        return activeAlerts;
    }
    
    public String getCurrentAlert() {
        return currentAlert != null ? currentAlert.message : null;
    }
    
    public void clearAlerts() {
        activeAlerts.clear();
        currentAlert = null;
    }
    
    public static class WeatherAlert {
        public String type;
        public String severity;
        public String message;
        public long timestamp;
    }
}









