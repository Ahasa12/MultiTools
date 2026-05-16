package com.example.tool.models;

import java.util.List;

public class WeatherData {
    
    private String location;
    private double temperature;
    private double feelsLike;
    private int humidity;
    private int pressure;
    private double windSpeed;
    private int visibility;
    private String condition;
    private String icon;
    private List<Forecast> hourlyForecast;
    private List<Forecast> dailyForecast;
    
    public WeatherData() {}
    
    // Getters and Setters
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    
    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }
    
    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }
    
    public int getPressure() { return pressure; }
    public void setPressure(int pressure) { this.pressure = pressure; }
    
    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    
    public int getVisibility() { return visibility; }
    public void setVisibility(int visibility) { this.visibility = visibility; }
    
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    
    public List<Forecast> getHourlyForecast() { return hourlyForecast; }
    public void setHourlyForecast(List<Forecast> hourlyForecast) { this.hourlyForecast = hourlyForecast; }
    
    public List<Forecast> getDailyForecast() { return dailyForecast; }
    public void setDailyForecast(List<Forecast> dailyForecast) { this.dailyForecast = dailyForecast; }
    
    public static class Forecast {
        private long time;
        private double temperature;
        private String condition;
        private String icon;
        
        public long getTime() { return time; }
        public void setTime(long time) { this.time = time; }
        
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public String getCondition() { return condition; }
        public void setCondition(String condition) { this.condition = condition; }
        
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
    }
}








