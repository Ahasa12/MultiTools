package com.example.tool.tools.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import com.example.tool.tools.sensors.SensorCalibration;
import com.example.tool.utils.GPSTracker;
import java.util.Locale;

public class CompassActivity extends AppCompatActivity implements SensorEventListener {
    
    private ImageView imgCompass;
    private TextView txtDirection, txtCoordinates, txtAccuracy;
    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;
    private float[] lastAccelerometer = new float[3];
    private float[] lastMagnetometer = new float[3];
    private boolean lastAccelerometerSet = false;
    private boolean lastMagnetometerSet = false;
    private float[] rotationMatrix = new float[9];
    private float[] orientation = new float[3];
    private float currentDegree = 0f;
    private GPSTracker gpsTracker;
    private SensorCalibration sensorCalibration;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass);
        // Setup toolbar with back button
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
                getSupportActionBar().setTitle("Compass");
            }
        }
        
        imgCompass = findViewById(R.id.imgCompass);
        txtDirection = findViewById(R.id.txtDirection);
        txtCoordinates = findViewById(R.id.txtCoordinates);
        txtAccuracy = findViewById(R.id.txtAccuracy);
        
        // Initialize sensor manager
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }
        
        // Initialize GPS tracker
        gpsTracker = new GPSTracker(this);
        
        // Initialize sensor calibration
        sensorCalibration = new SensorCalibration(this);
        
        // Start calibration if needed
        if (sensorCalibration.needsCalibration()) {
            sensorCalibration.startCalibration();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        // Register sensor listeners
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
        if (magnetometer != null) {
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
        }
        
        // Start GPS updates
        if (gpsTracker.canGetLocation()) {
            gpsTracker.startUpdates();
        }
        
        // Update location display
        updateLocationDisplay();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        
        // Unregister sensor listeners
        sensorManager.unregisterListener(this);
        
        // Stop GPS updates
        gpsTracker.stopUpdates();
    }
    
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, lastAccelerometer, 0, event.values.length);
            lastAccelerometerSet = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, lastMagnetometer, 0, event.values.length);
            lastMagnetometerSet = true;
        }
        
        if (lastAccelerometerSet && lastMagnetometerSet) {
            SensorManager.getRotationMatrix(rotationMatrix, null, lastAccelerometer, lastMagnetometer);
            SensorManager.getOrientation(rotationMatrix, orientation);
            
            float azimuthInRadians = orientation[0];
            float azimuthInDegrees = (float) Math.toDegrees(azimuthInRadians);
            
            // Normalize to 0-360
            if (azimuthInDegrees < 0) {
                azimuthInDegrees += 360;
            }
            
            updateCompass(azimuthInDegrees);
        }
    }
    
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Update accuracy display
        String accuracyText;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                accuracyText = "High Accuracy";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                accuracyText = "Medium Accuracy";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                accuracyText = "Low Accuracy";
                break;
            default:
                accuracyText = "Unreliable";
                break;
        }
        txtAccuracy.setText("Sensor: " + accuracyText);
    }
    
    private void updateCompass(float degrees) {
        // Animate compass rotation
        RotateAnimation ra = new RotateAnimation(
            currentDegree,
            -degrees,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        );
        
        ra.setDuration(250);
        ra.setFillAfter(true);
        imgCompass.startAnimation(ra);
        currentDegree = -degrees;
        
        // Update direction text
        String direction = getDirectionFromDegrees(degrees);
        txtDirection.setText(String.format(Locale.getDefault(), 
            "%.1f° %s", degrees, direction));
    }
    
    private String getDirectionFromDegrees(float degrees) {
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW", "N"};
        int index = (int) Math.round((degrees % 360) / 45);
        return directions[index];
    }
    
    private void updateLocationDisplay() {
        if (gpsTracker.canGetLocation()) {
            Location location = gpsTracker.getLocation();
            if (location != null) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
                double altitude = location.getAltitude();
                float accuracy = location.getAccuracy();
                
                txtCoordinates.setText(String.format(Locale.getDefault(),
                    "Lat: %.6f\nLon: %.6f\nAlt: %.1fm",
                    latitude, longitude, altitude));
                
                txtAccuracy.setText(String.format(Locale.getDefault(),
                    "GPS Accuracy: %.1fm", accuracy));
            }
        }
    }
    
    public void calibrateCompass() {
        sensorCalibration.startCalibration();
    }
    
    public void saveLocation() {
        if (gpsTracker.canGetLocation()) {
            Location location = gpsTracker.getLocation();
            if (location != null) {
                // Save to favorites or share
                // TODO: Implement location saving
            }
        }
    }
    
    public void shareLocation() {
        if (gpsTracker.canGetLocation()) {
            Location location = gpsTracker.getLocation();
            if (location != null) {
                String locationUrl = String.format(Locale.getDefault(),
                    "https://maps.google.com/?q=%.6f,%.6f",
                    location.getLatitude(), location.getLongitude());
                
                // Share location
                // TODO: Implement sharing
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}