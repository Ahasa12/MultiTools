package com.example.tool.tools.remote;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.ConsumerIrManager;
import android.os.Build;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class IRBlasterHelper {
    
    private Context context;
    private ConsumerIrManager irManager;
    private Map<String, IRCode> irCodes;
    
    public IRBlasterHelper(Context context) {
        this.context = context;
        this.irManager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
        this.irCodes = new HashMap<>();
        loadIRCodes();
    }
    
    public boolean isIRSupported() {
        return irManager != null && irManager.hasIrEmitter();
    }
    
    public boolean hasIRPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.TRANSMIT_IR)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }
    
    public void sendIRCode(String device, String command) {
        IRCode code = irCodes.get(device + "_" + command);
        if (code != null) {
            transmitIR(code.getFrequency(), code.getPattern());
        }
    }
    
    public void sendPowerToggle(String device) {
        sendIRCode(device, "power");
    }
    
    public void sendVolumeUp(String device) {
        sendIRCode(device, "volume_up");
    }
    
    public void sendVolumeDown(String device) {
        sendIRCode(device, "volume_down");
    }
    
    public void sendChannelUp(String device) {
        sendIRCode(device, "channel_up");
    }
    
    public void sendChannelDown(String device) {
        sendIRCode(device, "channel_down");
    }
    
    public void sendMute(String device) {
        sendIRCode(device, "mute");
    }
    
    public void sendSource(String device) {
        sendIRCode(device, "source");
    }
    
    public void sendNumber(String device, int number) {
        sendIRCode(device, "num_" + number);
    }
    
    public void sendOK(String device) {
        sendIRCode(device, "ok");
    }
    
    public void sendUp(String device) {
        sendIRCode(device, "up");
    }
    
    public void sendDown(String device) {
        sendIRCode(device, "down");
    }
    
    public void sendLeft(String device) {
        sendIRCode(device, "left");
    }
    
    public void sendRight(String device) {
        sendIRCode(device, "right");
    }
    
    public void sendBack(String device) {
        sendIRCode(device, "back");
    }
    
    public void sendHome(String device) {
        sendIRCode(device, "home");
    }
    
    public void sendMenu(String device) {
        sendIRCode(device, "menu");
    }
    
    public void sendInfo(String device) {
        sendIRCode(device, "info");
    }
    
    private void transmitIR(int frequency, int[] pattern) {
        if (isIRSupported() && hasIRPermission()) {
            irManager.transmit(frequency, pattern);
        }
    }
    
    private void loadIRCodes() {
        try {
            // Load from JSON file
            InputStream inputStream = context.getAssets().open("ir_codes.json");
            byte[] buffer = new byte[inputStream.available()];
            inputStream.read(buffer);
            inputStream.close();
            
            String json = new String(buffer, "UTF-8");
            JSONArray devices = new JSONArray(json);
            
            for (int i = 0; i < devices.length(); i++) {
                JSONObject device = devices.getJSONObject(i);
                String brand = device.getString("brand");
                String model = device.getString("model");
                int frequency = device.getInt("frequency");
                
                JSONArray commands = device.getJSONArray("commands");
                for (int j = 0; j < commands.length(); j++) {
                    JSONObject command = commands.getJSONObject(j);
                    String name = command.getString("name");
                    JSONArray patternArray = command.getJSONArray("pattern");
                    
                    int[] pattern = new int[patternArray.length()];
                    for (int k = 0; k < patternArray.length(); k++) {
                        pattern[k] = patternArray.getInt(k);
                    }
                    
                    IRCode code = new IRCode(frequency, pattern);
                    irCodes.put(brand + "_" + model + "_" + name, code);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public IRCode learnIRCode(int frequency, int[] pattern) {
        IRCode code = new IRCode(frequency, pattern);
        // TODO: Save learned code
        return code;
    }
    
    public int[] captureIRPattern() {
        // This requires IR receiver hardware
        // Most phones don't have IR receivers, only emitters
        return null;
    }
    
    public static class IRCode {
        private int frequency;
        private int[] pattern;
        
        public IRCode(int frequency, int[] pattern) {
            this.frequency = frequency;
            this.pattern = pattern;
        }
        
        public int getFrequency() { return frequency; }
        public void setFrequency(int frequency) { this.frequency = frequency; }
        
        public int[] getPattern() { return pattern; }
        public void setPattern(int[] pattern) { this.pattern = pattern; }
        
        public String getPatternString() {
            StringBuilder sb = new StringBuilder();
            sb.append(frequency);
            for (int pulse : pattern) {
                sb.append(",").append(pulse);
            }
            return sb.toString();
        }
    }
}









