package com.example.tool.tools.maps;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.google.android.gms.maps.model.LatLng;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class EVRoutingHelper {

    private final Context context;
    private static final String OPEN_CHARGE_MAP_API_KEY = "YOUR_API_KEY";

    public EVRoutingHelper(Context context) {
        this.context = context;
    }

    public void findEVRoute(LatLng start, LatLng end, EVRoutingCallback callback) {
        getRoute(start, end, (route, distance) ->
            findChargingStationsAlongRoute(route, stations ->
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onRouteReady(route, stations))));
    }

    private void getRoute(LatLng start, LatLng end, RouteCallback callback) {
        new Thread(() -> {
            try {
                String urlStr = String.format(
                    "https://maps.googleapis.com/maps/api/directions/json?" +
                    "origin=%f,%f&destination=%f,%f&key=YOUR_GOOGLE_MAPS_API_KEY",
                    start.latitude, start.longitude, end.latitude, end.longitude);

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONArray routes = json.getJSONArray("routes");
                if (routes.length() > 0) {
                    JSONObject route = routes.getJSONObject(0);
                    String points = route.getJSONObject("overview_polyline").getString("points");
                    long distance = route.getJSONArray("legs").getJSONObject(0)
                        .getJSONObject("distance").getLong("value");
                    callback.onRouteReady(decodePoly(points), distance);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void findChargingStationsAlongRoute(List<LatLng> route, StationsCallback callback) {
        new Thread(() -> {
            List<LatLng> stations = new ArrayList<>();
            int interval = Math.max(1, route.size() / 10);
            for (int i = 0; i < route.size(); i += interval) {
                LatLng point = route.get(i);
                try {
                    List<LatLng> found = fetchChargingStations(point, 5000);
                    stations.addAll(found);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            callback.onStationsFound(stations);
        }).start();
    }

    public void findNearbyChargingStations(LatLng location, int radius, StationsCallback callback) {
        new Thread(() -> {
            try {
                List<LatLng> stations = fetchChargingStations(location, radius);
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onStationsFound(stations));
            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onStationsFound(new ArrayList<>()));
            }
        }).start();
    }

    private List<LatLng> fetchChargingStations(LatLng location, int radius) throws Exception {
        String urlStr = String.format(
            "https://api.openchargemap.io/v3/poi?latitude=%f&longitude=%f" +
            "&distance=%d&maxresults=10&key=%s",
            location.latitude, location.longitude, radius, OPEN_CHARGE_MAP_API_KEY);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();

        JSONArray jsonArray = new JSONArray(sb.toString());
        List<LatLng> stations = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject addressInfo = jsonArray.getJSONObject(i).getJSONObject("AddressInfo");
            stations.add(new LatLng(
                addressInfo.getDouble("Latitude"),
                addressInfo.getDouble("Longitude")));
        }
        return stations;
    }

    private List<LatLng> decodePoly(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length(), lat = 0, lng = 0;
        while (index < len) {
            int b, shift = 0, result = 0;
            do { b = encoded.charAt(index++) - 63; result |= (b & 0x1f) << shift; shift += 5; } while (b >= 0x20);
            lat += ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            shift = 0; result = 0;
            do { b = encoded.charAt(index++) - 63; result |= (b & 0x1f) << shift; shift += 5; } while (b >= 0x20);
            lng += ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            poly.add(new LatLng(lat / 1E5, lng / 1E5));
        }
        return poly;
    }

    public interface EVRoutingCallback {
        void onRouteReady(List<LatLng> route, List<LatLng> chargingStations);
        void onError(String error);
    }

    public interface RouteCallback {
        void onRouteReady(List<LatLng> route, long distance);
    }

    public interface StationsCallback {
        void onStationsFound(List<LatLng> stations);
    }
}








