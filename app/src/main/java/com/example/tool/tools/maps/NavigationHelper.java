package com.example.tool.tools.maps;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class NavigationHelper {

    private final Context context;
    private static final String TAG = "NavigationHelper";
    private static final String API_KEY = "YOUR_GOOGLE_MAPS_API_KEY";

    public NavigationHelper(Context context) {
        this.context = context;
    }

    public void searchLocation(String query, SearchCallback callback) {
        new Thread(() -> {
            try {
                String urlStr = "https://maps.googleapis.com/maps/api/geocode/json?address="
                    + query.replace(" ", "+") + "&key=" + API_KEY;
                String response = fetchUrl(urlStr);
                JSONObject json = new JSONObject(response);
                JSONArray results = json.getJSONArray("results");

                if (results.length() > 0) {
                    JSONObject location = results.getJSONObject(0)
                        .getJSONObject("geometry")
                        .getJSONObject("location");
                    double lat = location.getDouble("lat");
                    double lng = location.getDouble("lng");
                    String address = results.getJSONObject(0).getString("formatted_address");
                    new Handler(Looper.getMainLooper()).post(() ->
                        callback.onResult(new LatLng(lat, lng), address));
                } else {
                    new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("Location not found"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Search error: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onError(e.getMessage()));
            }
        }).start();
    }

    public void getDirections(LatLng origin, LatLng destination, DirectionsCallback callback) {
        new Thread(() -> {
            try {
                String urlStr = String.format(
                    "https://maps.googleapis.com/maps/api/directions/json?" +
                    "origin=%f,%f&destination=%f,%f&key=%s",
                    origin.latitude, origin.longitude,
                    destination.latitude, destination.longitude, API_KEY);

                String response = fetchUrl(urlStr);
                JSONObject json = new JSONObject(response);
                JSONArray routes = json.getJSONArray("routes");

                if (routes.length() > 0) {
                    JSONObject route = routes.getJSONObject(0);
                    String encodedPolyline = route
                        .getJSONObject("overview_polyline")
                        .getString("points");
                    List<LatLng> points = decodePoly(encodedPolyline);

                    JSONObject leg = route.getJSONArray("legs").getJSONObject(0);
                    String distance = leg.getJSONObject("distance").getString("text");
                    String duration = leg.getJSONObject("duration").getString("text");

                    new Handler(Looper.getMainLooper()).post(() ->
                        callback.onRouteReady(points, distance, duration));
                } else {
                    new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("No route found"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Directions error: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onError(e.getMessage()));
            }
        }).start();
    }

    public void drawRoute(GoogleMap map, List<LatLng> points) {
        PolylineOptions options = new PolylineOptions()
            .addAll(points)
            .width(10)
            .color(Color.BLUE)
            .geodesic(true);
        map.addPolyline(options);
    }

    private String fetchUrl(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) response.append(line);
        reader.close();
        return response.toString();
    }

    private List<LatLng> decodePoly(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;
        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            lat += ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            shift = 0; result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            lng += ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            poly.add(new LatLng(lat / 1E5, lng / 1E5));
        }
        return poly;
    }

    public interface SearchCallback {
        void onResult(LatLng location, String address);
        void onError(String error);
    }

    public interface DirectionsCallback {
        void onRouteReady(List<LatLng> points, String distance, String duration);
        void onError(String error);
    }
}








