package com.example.tool.tools.sensors;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.multitool.R;
import com.example.tool.tools.sensors.TripComputer;
import com.example.tool.utils.GPSTracker;
import com.github.anastr.speedviewlib.SpeedView;
import java.util.Locale;

public class SpeedometerActivity extends AppCompatActivity {
    
    private SpeedView speedView;
    private TextView txtSpeed, txtMaxSpeed, txtAvgSpeed, txtDistance, txtTime, txtOdometer;
    
    private GPSTracker gpsTracker;
    private TripComputer tripComputer;
    private boolean isTracking = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speedometer);
        
        speedView = findViewById(R.id.speedView);
        txtSpeed = findViewById(R.id.txtSpeed);
        txtMaxSpeed = findViewById(R.id.txtMaxSpeed);
        txtAvgSpeed = findViewById(R.id.txtAvgSpeed);
        txtDistance = findViewById(R.id.txtDistance);
        txtTime = findViewById(R.id.txtTime);
        txtOdometer = findViewById(R.id.txtOdometer);
        
        gpsTracker = new GPSTracker(this);
        tripComputer = new TripComputer();
        
        checkPermissions();
        startTracking();
    }
    
    private void checkPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                100);
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startTracking();
            }
        }
    }
    
    private void startTracking() {
        isTracking = true;
        gpsTracker.startUpdates();
        tripComputer.startTrip();
        
        new Thread(() -> {
            while (isTracking) {
                try {
                    Thread.sleep(1000);
                    runOnUiThread(this::updateDisplay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    private void updateDisplay() {
        if (gpsTracker.hasLocation()) {
            Location location = gpsTracker.getLocation();
            float speed = location.getSpeed() * 3.6f; // Convert to km/h
            
            tripComputer.updateSpeed(speed, location);
            
            // Update speed view
            speedView.speedTo((int) speed);
            txtSpeed.setText(String.format(Locale.US, "%.0f km/h", speed));
            
            // Update stats
            txtMaxSpeed.setText(String.format(Locale.US, "%.0f km/h", tripComputer.getMaxSpeed()));
            txtAvgSpeed.setText(String.format(Locale.US, "%.1f km/h", tripComputer.getAverageSpeed()));
            txtDistance.setText(String.format(Locale.US, "%.2f km", tripComputer.getDistance()));
            
            long time = tripComputer.getElapsedTime();
            long hours = time / 3600;
            long minutes = (time % 3600) / 60;
            long seconds = time % 60;
            txtTime.setText(String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds));
            
            txtOdometer.setText(String.format(Locale.US, "%.1f km", tripComputer.getOdometer()));
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        isTracking = false;
        gpsTracker.stopUpdates();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (!isTracking) {
            startTracking();
        }
    }
    
    public void resetTrip() {
        tripComputer.resetTrip();
    }
    
    public void resetOdometer() {
        tripComputer.resetOdometer();
    }
}









