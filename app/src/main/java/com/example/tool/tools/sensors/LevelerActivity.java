package com.example.tool.tools.sensors;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
public class LevelerActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private LevelerView levelerView;
    private TextView txtAngleX, txtAngleY, txtLevel;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leveler);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        levelerView = findViewById(R.id.levelerView);
        txtAngleX = findViewById(R.id.txtAngleX);
        txtAngleY = findViewById(R.id.txtAngleY);
        txtLevel = findViewById(R.id.txtLevel);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }
    @Override protected void onResume() { super.onResume(); if (sensorManager != null && accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI); }
    @Override protected void onPause() { super.onPause(); if (sensorManager != null) sensorManager.unregisterListener(this); }
    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0]; float y = event.values[1]; float z = event.values[2];
            float angleX = (float) Math.toDegrees(Math.atan2(y, z));
            float angleY = (float) Math.toDegrees(Math.atan2(-x, z));
            if (levelerView != null) levelerView.setAngles(angleX, angleY);
            if (txtAngleX != null) txtAngleX.setText(String.format("X: %.1f?", angleX));
            if (txtAngleY != null) txtAngleY.setText(String.format("Y: %.1f?", angleY));
            boolean level = Math.abs(angleX) < 1.5f && Math.abs(angleY) < 1.5f;
            if (txtLevel != null) { txtLevel.setText(level ? "LEVEL" : "NOT LEVEL"); txtLevel.setTextColor(level ? 0xFF4CAF50 : 0xFFFF5722); }
        }
    }
    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    @Override public boolean onOptionsItemSelected(MenuItem item) { if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; } return super.onOptionsItemSelected(item); }
}
