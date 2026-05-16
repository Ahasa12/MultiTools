package com.example.tool.tools.sensors;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;
import java.util.Arrays;

public class SensorCalibration implements SensorEventListener {
    
    private Context context;
    private SensorManager sensorManager;
    private Sensor magnetometer, accelerometer;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "sensor_calibration";
    private static final String KEY_CALIBRATED = "calibrated";
    private static final String KEY_OFFSET_X = "offset_x";
    private static final String KEY_OFFSET_Y = "offset_y";
    private static final String KEY_OFFSET_Z = "offset_z";
    
    private float[] magnetometerValues = new float[3];
    private float[] accelerometerValues = new float[3];
    private boolean magnetometerSet = false;
    private boolean accelerometerSet = false;
    private CalibrationCallback callback;
    private int calibrationSamples = 0;
    private static final int MAX_CALIBRATION_SAMPLES = 100;
    
    public SensorCalibration(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        
        if (sensorManager != null) {
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }
    
    public void startCalibration() {
        if (magnetometer == null || accelerometer == null) {
            Log.e("SensorCalibration", "Required sensors not available");
            if (callback != null) {
                callback.onCalibrationFailed("Sensors not available");
            }
            return;
        }
        
        resetCalibrationData();
        calibrationSamples = 0;
        
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_NORMAL);
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        
        if (callback != null) {
            callback.onCalibrationStarted();
        }
    }
    
    public void stopCalibration() {
        sensorManager.unregisterListener(this);
        
        if (callback != null) {
            callback.onCalibrationStopped();
        }
    }
    
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magnetometerValues, 0, event.values.length);
            magnetometerSet = true;
        } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, accelerometerValues, 0, event.values.length);
            accelerometerSet = true;
        }
        
        if (magnetometerSet && accelerometerSet) {
            calibrationSamples++;
            
            if (callback != null) {
                float progress = (float) calibrationSamples / MAX_CALIBRATION_SAMPLES * 100;
                callback.onCalibrationProgress((int) progress);
            }
            
            if (calibrationSamples >= MAX_CALIBRATION_SAMPLES) {
                finishCalibration();
            }
        }
    }
    
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Handle accuracy changes if needed
    }
    
    private void finishCalibration() {
        stopCalibration();
        
        // Calculate calibration offsets
        // For now, we'll just mark as calibrated
        // In a real implementation, you would calculate proper offsets
        
        saveCalibrationData();
        
        if (callback != null) {
            callback.onCalibrationComplete();
        }
    }
    
    private void resetCalibrationData() {
        Arrays.fill(magnetometerValues, 0);
        Arrays.fill(accelerometerValues, 0);
        magnetometerSet = false;
        accelerometerSet = false;
    }
    
    private void saveCalibrationData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_CALIBRATED, true);
        editor.putFloat(KEY_OFFSET_X, 0.0f); // Calculate actual offsets
        editor.putFloat(KEY_OFFSET_Y, 0.0f);
        editor.putFloat(KEY_OFFSET_Z, 0.0f);
        editor.apply();
    }
    
    public float[] getCalibrationOffsets() {
        float[] offsets = new float[3];
        offsets[0] = prefs.getFloat(KEY_OFFSET_X, 0.0f);
        offsets[1] = prefs.getFloat(KEY_OFFSET_Y, 0.0f);
        offsets[2] = prefs.getFloat(KEY_OFFSET_Z, 0.0f);
        return offsets;
    }
    
    public boolean isCalibrated() {
        return prefs.getBoolean(KEY_CALIBRATED, false);
    }
    
    public boolean needsCalibration() {
        return !isCalibrated();
    }
    
    public void resetCalibration() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }
    
    public float getCalibrationQuality() {
        // Return calibration quality (0-100%)
        if (!isCalibrated()) {
            return 0.0f;
        }
        
        // Calculate quality based on offset magnitudes
        float[] offsets = getCalibrationOffsets();
        float magnitude = (float) Math.sqrt(
            offsets[0] * offsets[0] + 
            offsets[1] * offsets[1] + 
            offsets[2] * offsets[2]
        );
        
        // Normalize to 0-100% (lower magnitude = better quality)
        float quality = Math.max(0, 100 - magnitude * 10);
        return Math.min(100, quality);
    }
    
    public void setCalibrationCallback(CalibrationCallback callback) {
        this.callback = callback;
    }
    
    public interface CalibrationCallback {
        void onCalibrationStarted();
        void onCalibrationProgress(int progress);
        void onCalibrationComplete();
        void onCalibrationFailed(String error);
        void onCalibrationStopped();
    }
    
    public static class CalibrationInstructions {
        public static String getCompassInstructions() {
            return "To calibrate the compass:\n\n" +
                   "1. Hold your device flat\n" +
                   "2. Slowly rotate it in a figure-8 pattern\n" +
                   "3. Make sure to cover all orientations\n" +
                   "4. Keep away from metal objects";
        }
        
        public static String getLevelInstructions() {
            return "To calibrate the level:\n\n" +
                   "1. Place your device on a known level surface\n" +
                   "2. Keep the device still during calibration\n" +
                   "3. Avoid moving or vibrating the device";
        }
    }
    
    public void applyCalibration(float[] values) {
        if (isCalibrated()) {
            float[] offsets = getCalibrationOffsets();
            values[0] -= offsets[0];
            values[1] -= offsets[1];
            values[2] -= offsets[2];
        }
    }
}









