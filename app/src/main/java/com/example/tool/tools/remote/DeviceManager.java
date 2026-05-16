package com.example.tool.tools.remote;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.tool.models.RemoteDevice;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeviceManager {

    private final Context context;
    private final SharedPreferences prefs;
    private static final String KEY_DEVICES = "remote_devices";

    public DeviceManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences("device_manager", Context.MODE_PRIVATE);
    }

    public void addDevice(RemoteDevice device) {
        List<RemoteDevice> devices = getSavedDevices();
        device.setId(devices.size() + 1);
        devices.add(device);
        saveDevices(devices);
    }

    public void updateDevice(RemoteDevice device) {
        List<RemoteDevice> devices = getSavedDevices();
        for (int i = 0; i < devices.size(); i++) {
            if (devices.get(i).getId() == device.getId()) {
                devices.set(i, device);
                break;
            }
        }
        saveDevices(devices);
    }

    public void deleteDevice(int deviceId) {
        List<RemoteDevice> devices = getSavedDevices();
        devices.removeIf(d -> d.getId() == deviceId);
        saveDevices(devices);
    }

    public List<RemoteDevice> getSavedDevices() {
        List<RemoteDevice> devices = new ArrayList<>();
        String json = prefs.getString(KEY_DEVICES, null);
        if (json == null) return devices;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                RemoteDevice device = new RemoteDevice();
                device.setId(obj.getInt("id"));
                device.setName(obj.getString("name"));
                device.setType(obj.getString("type"));
                device.setBrand(obj.getString("brand"));
                devices.add(device);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return devices;
    }

    public List<RemoteDevice> getDevicesByType(String type) {
        List<RemoteDevice> result = new ArrayList<>();
        for (RemoteDevice d : getSavedDevices()) {
            if (type.equals(d.getType())) result.add(d);
        }
        return result;
    }

    public RemoteDevice getDevice(int deviceId) {
        for (RemoteDevice d : getSavedDevices()) {
            if (d.getId() == deviceId) return d;
        }
        return null;
    }

    public RemoteDevice getDefaultDevice(String type) {
        List<RemoteDevice> devices = getDevicesByType(type);
        return devices.isEmpty() ? null : devices.get(0);
    }

    public RemoteDevice createDefaultDevice(String type) {
        RemoteDevice device = new RemoteDevice();
        device.setName(type + " Device");
        device.setType(type);
        device.setBrand("Generic");
        return device;
    }

    private void saveDevices(List<RemoteDevice> devices) {
        try {
            JSONArray array = new JSONArray();
            for (RemoteDevice d : devices) {
                JSONObject obj = new JSONObject();
                obj.put("id", d.getId());
                obj.put("name", d.getName());
                obj.put("type", d.getType());
                obj.put("brand", d.getBrand());
                array.put(obj);
            }
            prefs.edit().putString(KEY_DEVICES, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Map<String, String> parseCommands(JSONObject obj) throws Exception {
        Map<String, String> map = new HashMap<>();
        JSONArray keys = obj.names();
        if (keys != null) {
            for (int i = 0; i < keys.length(); i++) {
                String key = keys.getString(i);
                map.put(key, obj.getString(key));
            }
        }
        return map;
    }
}


