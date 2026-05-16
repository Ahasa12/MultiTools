package com.example.tool.tools.weather;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.tool.models.WeatherData;
import com.example.tool.utils.NetworkUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class WeatherAPIHelper {
    
    private static final String API_KEY = "YOUR_OPENWEATHER_API_KEY";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    private static final String UNITS = "metric"; // metric for Celsius
    
    private Context context;
    private SharedPreferences prefs;
    
    public WeatherAPIHelper(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE);
    }
    
    public WeatherData getWeatherByCity(String city) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return getCachedWeather(city);
        }
        
        try {
            String urlString = BASE_URL + "weather?q=" + city + "&appid=" + API_KEY + "&units=" + UNITS;
            String response = makeApiCall(urlString);
            
            if (response != null) {
                JSONObject json = new JSONObject(response);
                WeatherData data = parseCurrentWeather(json);
                data.setLocation(city);
                
                // Get forecast
                WeatherData forecast = getForecastByCity(city);
                if (forecast != null) {
                    data.setHourlyForecast(forecast.getHourlyForecast());
                    data.setDailyForecast(forecast.getDailyForecast());
                }
                
                // Cache the data
                cacheWeather(city, response);
                
                return data;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return getCachedWeather(city);
    }
    
    public WeatherData getWeatherByCoordinates(double lat, double lon) {
        try {
            String urlString = BASE_URL + "weather?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY + "&units=" + UNITS;
            String response = makeApiCall(urlString);
            
            if (response != null) {
                JSONObject json = new JSONObject(response);
                WeatherData data = parseCurrentWeather(json);
                
                // Get city name
                String city = json.getString("name");
                data.setLocation(city);
                
                // Get forecast
                WeatherData forecast = getForecastByCoordinates(lat, lon);
                if (forecast != null) {
                    data.setHourlyForecast(forecast.getHourlyForecast());
                    data.setDailyForecast(forecast.getDailyForecast());
                }
                
                return data;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public WeatherData getForecastByCity(String city) {
        try {
            String urlString = BASE_URL + "forecast?q=" + city + "&appid=" + API_KEY + "&units=" + UNITS;
            String response = makeApiCall(urlString);
            
            if (response != null) {
                return parseForecast(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public WeatherData getForecastByCoordinates(double lat, double lon) {
        try {
            String urlString = BASE_URL + "forecast?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY + "&units=" + UNITS;
            String response = makeApiCall(urlString);
            
            if (response != null) {
                return parseForecast(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    private WeatherData parseCurrentWeather(JSONObject json) throws Exception {
        WeatherData data = new WeatherData();
        
        // Main weather data
        JSONObject main = json.getJSONObject("main");
        data.setTemperature(main.getDouble("temp"));
        data.setFeelsLike(main.getDouble("feels_like"));
        data.setHumidity(main.getInt("humidity"));
        data.setPressure(main.getInt("pressure"));
        
        // Weather condition
        JSONArray weatherArray = json.getJSONArray("weather");
        if (weatherArray.length() > 0) {
            JSONObject weather = weatherArray.getJSONObject(0);
            data.setCondition(weather.getString("description"));
            data.setIcon(weather.getString("icon"));
        }
        
        // Wind
        JSONObject wind = json.getJSONObject("wind");
        data.setWindSpeed(wind.getDouble("speed"));
        
        // Visibility
        if (json.has("visibility")) {
            data.setVisibility(json.getInt("visibility"));
        }
        
        return data;
    }
    
    private WeatherData parseForecast(String response) throws Exception {
        JSONObject json = new JSONObject(response);
        JSONArray list = json.getJSONArray("list");
        
        WeatherData data = new WeatherData();
        List<WeatherData.Forecast> hourlyForecast = new ArrayList<>();
        List<WeatherData.Forecast> dailyForecast = new ArrayList<>();
        
        for (int i = 0; i < list.length(); i++) {
            JSONObject forecast = list.getJSONObject(i);
            
            WeatherData.Forecast forecastItem = new WeatherData.Forecast();
            forecastItem.setTime(forecast.getLong("dt"));
            
            JSONObject main = forecast.getJSONObject("main");
            forecastItem.setTemperature(main.getDouble("temp"));
            
            JSONArray weatherArray = forecast.getJSONArray("weather");
            if (weatherArray.length() > 0) {
                JSONObject weather = weatherArray.getJSONObject(0);
                forecastItem.setCondition(weather.getString("description"));
                forecastItem.setIcon(weather.getString("icon"));
            }
            
            // Add to appropriate list
            if (i < 8) { // Next 24 hours (3-hour intervals)
                hourlyForecast.add(forecastItem);
            }
            
            // For daily forecast, take one reading per day
            if (i % 8 == 0 && dailyForecast.size() < 5) {
                dailyForecast.add(forecastItem);
            }
        }
        
        data.setHourlyForecast(hourlyForecast);
        data.setDailyForecast(dailyForecast);
        
        return data;
    }
    
    private String makeApiCall(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                return response.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    private void cacheWeather(String city, String data) {
        prefs.edit().putString("weather_cache_" + city, data).apply();
    }
    
    private WeatherData getCachedWeather(String city) {
        String cachedData = prefs.getString("weather_cache_" + city, null);
        if (cachedData != null) {
            try {
                JSONObject json = new JSONObject(cachedData);
                return parseCurrentWeather(json);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}









