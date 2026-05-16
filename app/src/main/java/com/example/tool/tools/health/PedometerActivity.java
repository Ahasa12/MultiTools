package com.example.tool.tools.health;
import android.app.AlertDialog;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import java.util.Locale;
public class PedometerActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor stepSensor, accelSensor;
    private TextView txtSteps, txtDistance, txtCalories, txtTime, txtGoal, txtPace, txtGoalPct;
    private Button btnStart, btnReset, btnSetGoal;
    private ProgressBar progressGoal;
    private int steps = 0, goal = 10000;
    private boolean isRunning = false, useStepCounter = false;
    private long startTime = 0, lastStepTime = 0;
    private float lastX, lastY, lastZ;
    private boolean initialized = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timeUpdater;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkAndRequestPermissions();
        setContentView(R.layout.activity_pedometer);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        initViews();
        setupSensors();
    }

    private void initViews() {
        txtSteps = findViewById(R.id.txtSteps);
        txtDistance = findViewById(R.id.txtDistance);
        txtCalories = findViewById(R.id.txtCalories);
        txtTime = findViewById(R.id.txtTime);
        txtGoal = findViewById(R.id.txtGoal);
        txtPace = findViewById(R.id.txtPace);
        txtGoalPct = findViewById(R.id.txtGoalPct);
        progressGoal = findViewById(R.id.progressGoal);
        btnStart = findViewById(R.id.btnStart);
        btnReset = findViewById(R.id.btnReset);
        btnSetGoal = findViewById(R.id.btnSetGoal);
        if (btnStart != null) btnStart.setOnClickListener(v -> toggleStart());
        if (btnReset != null) btnReset.setOnClickListener(v -> reset());
        if (btnSetGoal != null) btnSetGoal.setOnClickListener(v -> showSetGoalDialog());
    }

    private void setupSensors() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
            if (stepSensor != null) useStepCounter = true;
            else accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (stepSensor == null && accelSensor == null) Toast.makeText(this, "No step sensor available", Toast.LENGTH_SHORT).show();
    }

    private void toggleStart() {
        isRunning = !isRunning;
        if (isRunning) {
            if (btnStart != null) { btnStart.setText("PAUSE"); btnStart.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFEA4335)); }
            startTime = System.currentTimeMillis() - (startTime > 0 ? System.currentTimeMillis() - startTime : 0);
            registerSensors();
            startTimeUpdater();
        } else {
            if (btnStart != null) { btnStart.setText("RESUME"); btnStart.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF4285F4)); }
            unregisterSensors();
            handler.removeCallbacks(timeUpdater);
        }
    }

    private void registerSensors() {
        if (sensorManager == null) return;
        if (useStepCounter && stepSensor != null) sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
        else if (accelSensor != null) sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    private void unregisterSensors() { if (sensorManager != null) sensorManager.unregisterListener(this); }

    private void startTimeUpdater() {
        startTime = System.currentTimeMillis();
        timeUpdater = new Runnable() {
            @Override public void run() {
                if (!isRunning) return;
                long elapsed = System.currentTimeMillis() - startTime;
                long mins = elapsed / 60000; long secs = (elapsed % 60000) / 1000;
                if (txtTime != null) txtTime.setText(String.format(Locale.getDefault(), "%d:%02d", mins, secs));
                if (mins > 0 && txtPace != null) txtPace.setText(String.valueOf(steps / (int)mins));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timeUpdater);
    }

    private void reset() {
        isRunning = false; steps = 0; startTime = 0; initialized = false;
        unregisterSensors();
        handler.removeCallbacks(timeUpdater);
        if (btnStart != null) { btnStart.setText("START"); btnStart.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF4285F4)); }
        updateUI();
    }

    private void showSetGoalDialog() {
        EditText input = new EditText(this); input.setHint("Step goal"); input.setText(String.valueOf(goal)); input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle("Set Daily Goal").setView(input)
            .setPositiveButton("Set", (d, w) -> { try { goal = Integer.parseInt(input.getText().toString()); if (txtGoal != null) txtGoal.setText(String.valueOf(goal)); updateUI(); } catch (Exception e) {} })
            .setNegativeButton("Cancel", null).show();
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (!isRunning) return;
        if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {
            steps++;
        } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0], y = event.values[1], z = event.values[2];
            if (!initialized) { lastX=x; lastY=y; lastZ=z; initialized=true; return; }
            double delta = Math.sqrt(Math.pow(x-lastX,2) + Math.pow(y-lastY,2) + Math.pow(z-lastZ,2));
            long now = System.currentTimeMillis();
            if (delta > 3.0 && now - lastStepTime > 300) { steps++; lastStepTime = now; }
            lastX=x; lastY=y; lastZ=z;
        }
        updateUI();
    }

    private void updateUI() {
        if (txtSteps != null) txtSteps.setText(String.valueOf(steps));
        double dist = steps * 0.762 / 1000.0;
        if (txtDistance != null) txtDistance.setText(String.format(Locale.getDefault(), "%.2f", dist));
        int cal = (int)(steps * 0.04);
        if (txtCalories != null) txtCalories.setText(String.valueOf(cal));
        int pct = Math.min(100, steps * 100 / goal);
        if (progressGoal != null) progressGoal.setProgress(pct);
        if (txtGoalPct != null) txtGoalPct.setText(pct + "% of daily goal");
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    @Override protected void onDestroy() { super.onDestroy(); unregisterSensors(); handler.removeCallbacksAndMessages(null); }
    @Override public boolean onOptionsItemSelected(MenuItem item) { if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; } return super.onOptionsItemSelected(item); }

    private void checkAndRequestPermissions() {
        java.util.List<String> needed = new java.util.ArrayList<>();
        String[] perms = {android.Manifest.permission.ACTIVITY_RECOGNITION};
        for (String p : perms) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, p) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                needed.add(p);
            }
        }
        if (!needed.isEmpty()) {
            androidx.core.app.ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), 9999);
        }
    }

}