package com.example.tool.tools.weather;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeatherToolActivity extends AppCompatActivity {

    private EditText editCity;
    private Button btnSearch;
    private ImageView btnLocation;
    private TextView txtCity, txtTemp, txtCondition, txtFeelsLike, txtHumidity;
    private TextView txtWind, txtPressure, txtVisibility, txtSunrise, txtSunset, txtUV, txtLastUpdated;
    private RecyclerView recyclerForecast;
    private FusedLocationProviderClient fusedLocationClient;
    private ForecastAdapter forecastAdapter;
    private List<String[]> forecastList = new ArrayList<>();
    private boolean isCelsius = true;
    private double lastTempC = 0;

    // Use OpenWeatherMap free API - user needs to add their own key
    private static final String API_KEY = "8211561c5061c841f74acec3f83f094a";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initViews();
        getLocationWeather();
    }

    private void initViews() {
        editCity = findViewById(R.id.editCity);
        btnSearch = findViewById(R.id.btnSearch);
        btnLocation = findViewById(R.id.btnLocation);
        txtCity = findViewById(R.id.txtCity);
        txtTemp = findViewById(R.id.txtTemp);
        txtCondition = findViewById(R.id.txtCondition);
        txtFeelsLike = findViewById(R.id.txtFeelsLike);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtWind = findViewById(R.id.txtWind);
        txtPressure = findViewById(R.id.txtPressure);
        txtVisibility = findViewById(R.id.txtVisibility);
        txtSunrise = findViewById(R.id.txtSunrise);
        txtSunset = findViewById(R.id.txtSunset);
        txtUV = findViewById(R.id.txtUV);
        txtLastUpdated = findViewById(R.id.txtLastUpdated);
        recyclerForecast = findViewById(R.id.recyclerForecast);

        forecastAdapter = new ForecastAdapter(forecastList);
        recyclerForecast.setLayoutManager(new LinearLayoutManager(this));
        recyclerForecast.setAdapter(forecastAdapter);

        if (btnSearch != null) btnSearch.setOnClickListener(v -> {
            String city = editCity.getText().toString().trim();
            if (!city.isEmpty()) fetchWeatherByCity(city);
        });
        if (btnLocation != null) btnLocation.setOnClickListener(v -> getLocationWeather());
    }

    private void getLocationWeather() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 3001);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) fetchWeatherByCoords(location.getLatitude(), location.getLongitude());
            else fetchWeatherByCity("London");
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 3001 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) getLocationWeather();
        else fetchWeatherByCity("London");
    }

    private void fetchWeatherByCity(String city) {
        new WeatherTask("q=" + city.replace(" ", "+")).execute();
        new ForecastTask("q=" + city.replace(" ", "+")).execute();
    }

    private void fetchWeatherByCoords(double lat, double lon) {
        new WeatherTask("lat=" + lat + "&lon=" + lon).execute();
        new ForecastTask("lat=" + lat + "&lon=" + lon).execute();
    }

    private void updateUI(JSONObject data) {
        try {
            String city = data.getString("name") + ", " + data.getJSONObject("sys").getString("country");
            JSONObject main = data.getJSONObject("main");
            JSONObject wind = data.getJSONObject("wind");
            JSONObject sys = data.getJSONObject("sys");
            String condition = data.getJSONArray("weather").getJSONObject(0).getString("description");
            lastTempC = main.getDouble("temp") - 273.15;
            double feelsLike = main.getDouble("feels_like") - 273.15;
            int humidity = main.getInt("humidity");
            double windSpeed = wind.getDouble("speed");
            int pressure = main.getInt("pressure");
            int visibility = data.optInt("visibility", 0) / 1000;
            long sunrise = sys.getLong("sunrise") * 1000;
            long sunset = sys.getLong("sunset") * 1000;
            SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());

            if (txtCity != null) txtCity.setText(city);
            updateTemp();
            if (txtCondition != null) txtCondition.setText(capitalize(condition));
            if (txtFeelsLike != null) txtFeelsLike.setText(String.format("%.0f?", feelsLike));
            if (txtHumidity != null) txtHumidity.setText(humidity + "%");
            if (txtWind != null) txtWind.setText(String.format("%.1f m/s", windSpeed));
            if (txtPressure != null) txtPressure.setText(pressure + " hPa");
            if (txtVisibility != null) txtVisibility.setText(visibility + " km");
            if (txtSunrise != null) txtSunrise.setText(sdf.format(new Date(sunrise)));
            if (txtSunset != null) txtSunset.setText(sdf.format(new Date(sunset)));
            if (txtUV != null) txtUV.setText("--");
            if (txtLastUpdated != null) txtLastUpdated.setText("Updated: " + new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()));
        } catch (Exception e) { Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
    }

    private void updateTemp() {
        if (txtTemp != null) {
            if (isCelsius) txtTemp.setText(String.format("%.0f?C", lastTempC));
            else txtTemp.setText(String.format("%.0f?F", lastTempC * 9/5 + 32));
        }
    }

    private void updateForecast(JSONObject data) {
        try {
            forecastList.clear();
            JSONArray list = data.getJSONArray("list");
            SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());
            String lastDay = "";
            for (int i = 0; i < list.length() && forecastList.size() < 5; i++) {
                JSONObject item = list.getJSONObject(i);
                String day = dayFmt.format(new Date(item.getLong("dt") * 1000));
                if (!day.equals(lastDay)) {
                    lastDay = day;
                    double tempC = item.getJSONObject("main").getDouble("temp") - 273.15;
                    String cond = item.getJSONArray("weather").getJSONObject(0).getString("main");
                    int humidity = item.getJSONObject("main").getInt("humidity");
                    forecastList.add(new String[]{day, String.format("%.0f?C", tempC), cond, humidity + "%"});
                }
            }
            forecastAdapter.notifyDataSetChanged();
        } catch (Exception e) {}
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        String[] words = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) { if (sb.length() > 0) sb.append(" "); sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)); }
        return sb.toString();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Toggle ?C/?F").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Refresh").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: isCelsius = !isCelsius; updateTemp(); return true;
            case 2: getLocationWeather(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class WeatherTask extends AsyncTask<Void, Void, JSONObject> {
        private final String query;
        WeatherTask(String q) { this.query = q; }
        @Override protected JSONObject doInBackground(Void... v) {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/weather?" + query + "&appid=" + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return new JSONObject(sb.toString());
            } catch (Exception e) { return null; }
        }
        @Override protected void onPostExecute(JSONObject result) {
            if (result != null) updateUI(result);
            else Toast.makeText(WeatherToolActivity.this, "Weather fetch failed. Trying...", Toast.LENGTH_LONG).show();
        }
    }

    private class ForecastTask extends AsyncTask<Void, Void, JSONObject> {
        private final String query;
        ForecastTask(String q) { this.query = q; }
        @Override protected JSONObject doInBackground(Void... v) {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/forecast?" + query + "&appid=" + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return new JSONObject(sb.toString());
            } catch (Exception e) { return null; }
        }
        @Override protected void onPostExecute(JSONObject result) { if (result != null) updateForecast(result); }
    }

    static class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.VH> {
        private final List<String[]> items;
        ForecastAdapter(List<String[]> items) { this.items = items; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            android.widget.LinearLayout ll = new android.widget.LinearLayout(p.getContext());
            ll.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            ll.setPadding(16,12,16,12); ll.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new VH(ll);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            String[] item = items.get(pos);
            h.day.setText(item[0]); h.temp.setText(item[1]); h.cond.setText(item[2]); h.humidity.setText(item[3]);
        }
        @Override public int getItemCount() { return items.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView day, temp, cond, humidity;
            VH(View v) {
                super(v);
                android.widget.LinearLayout ll = (android.widget.LinearLayout) v;
                day = makeTV(ll, 1f, android.view.Gravity.START);
                cond = makeTV(ll, 2f, android.view.Gravity.CENTER);
                temp = makeTV(ll, 1f, android.view.Gravity.CENTER);
                humidity = makeTV(ll, 1f, android.view.Gravity.END);
                for (TextView tv : new TextView[]{day,cond,temp,humidity}) { tv.setTextColor(0xFFFFFFFF); tv.setTextSize(13); }
            }
            static TextView makeTV(android.widget.LinearLayout parent, float weight, int gravity) {
                TextView tv = new TextView(parent.getContext());
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, weight);
                tv.setLayoutParams(lp); tv.setGravity(gravity); parent.addView(tv); return tv;
            }
        }
    }
}
