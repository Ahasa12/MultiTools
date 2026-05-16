package com.example.tool.tools.converters;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class CurrencyConverter {
    
    private Context context;
    private SharedPreferences prefs;
    private static final String API_KEY = "YOUR_API_KEY"; // Get from exchangerate-api.com
    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/";
    private static final String PREFS_NAME = "currency_rates";
    private static final long CACHE_DURATION = 3600000; // 1 hour
    
    private Map<String, Double> rates;
    private long lastUpdate;
    
    private String[] currencyCodes = {
        "USD", "EUR", "GBP", "JPY", "CNY", "INR", "CAD", "AUD", "CHF", 
        "HKD", "SGD", "SEK", "KRW", "NOK", "NZD", "MXN", "BRL", "RUB",
        "ZAR", "TRY", "AED", "SAR", "THB", "MYR", "IDR", "PHP"
    };
    
    private String[] currencyNames = {
        "US Dollar", "Euro", "British Pound", "Japanese Yen", "Chinese Yuan",
        "Indian Rupee", "Canadian Dollar", "Australian Dollar", "Swiss Franc",
        "Hong Kong Dollar", "Singapore Dollar", "Swedish Krona", "South Korean Won",
        "Norwegian Krone", "New Zealand Dollar", "Mexican Peso", "Brazilian Real",
        "Russian Ruble", "South African Rand", "Turkish Lira", "UAE Dirham",
        "Saudi Riyal", "Thai Baht", "Malaysian Ringgit", "Indonesian Rupiah",
        "Philippine Peso"
    };
    
    public CurrencyConverter(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.rates = new HashMap<>();
        loadRates();
    }
    
    public void updateRates(RatesUpdateCallback callback) {
        new Thread(() -> {
            try {
                URL url = new URL(API_URL + "USD");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                JSONObject json = new JSONObject(response.toString());
                JSONObject ratesJson = json.getJSONObject("rates");
                
                Map<String, Double> newRates = new HashMap<>();
                for (String code : currencyCodes) {
                    if (ratesJson.has(code)) {
                        newRates.put(code, ratesJson.getDouble(code));
                    }
                }
                
                // Save to preferences
                saveRates(newRates);
                
                if (callback != null) {
                    callback.onSuccess();
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) {
                    callback.onError(e.getMessage());
                }
            }
        }).start();
    }
    
    public double convert(double amount, int fromIndex, int toIndex) {
        if (rates.isEmpty()) {
            loadRates();
        }
        
        String fromCode = currencyCodes[fromIndex];
        String toCode = currencyCodes[toIndex];
        
        if (rates.containsKey(fromCode) && rates.containsKey(toCode)) {
            double usdAmount = amount / rates.get(fromCode);
            return usdAmount * rates.get(toCode);
        }
        
        return amount;
    }
    
    public double convert(double amount, String fromCode, String toCode) {
        if (rates.isEmpty()) {
            loadRates();
        }
        
        if (rates.containsKey(fromCode) && rates.containsKey(toCode)) {
            double usdAmount = amount / rates.get(fromCode);
            return usdAmount * rates.get(toCode);
        }
        
        return amount;
    }
    
    private void loadRates() {
        String ratesJson = prefs.getString("rates", "{}");
        lastUpdate = prefs.getLong("last_update", 0);
        
        try {
            JSONObject json = new JSONObject(ratesJson);
            for (String code : currencyCodes) {
                if (json.has(code)) {
                    rates.put(code, json.getDouble(code));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void saveRates(Map<String, Double> newRates) {
        try {
            JSONObject json = new JSONObject();
            for (Map.Entry<String, Double> entry : newRates.entrySet()) {
                json.put(entry.getKey(), entry.getValue());
            }
            
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("rates", json.toString());
            editor.putLong("last_update", System.currentTimeMillis());
            editor.apply();
            
            rates.clear();
            rates.putAll(newRates);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public boolean needsUpdate() {
        return System.currentTimeMillis() - lastUpdate > CACHE_DURATION;
    }
    
    public String[] getCurrencyCodes() {
        return currencyCodes;
    }
    
    public String[] getCurrencyNames() {
        return currencyNames;
    }
    
    public String getFormattedRate(String fromCode, String toCode) {
        if (rates.containsKey(fromCode) && rates.containsKey(toCode)) {
            double rate = rates.get(toCode) / rates.get(fromCode);
            return String.format("1 %s = %.4f %s", fromCode, rate, toCode);
        }
        return "Rate unavailable";
    }
    
    public interface RatesUpdateCallback {
        void onSuccess();
        void onError(String error);
    }
}









