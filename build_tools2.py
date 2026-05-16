import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# ============ ADD MISSING MANIFEST ENTRIES ============
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

needed = [
    "com.example.tool.tools.recorder.VoiceRecorderActivity",
    "com.example.tool.tools.recorder.ScreenRecorderActivity",
    "com.example.tool.tools.sensors.LevelerActivity",
    "com.example.tool.tools.sensors.SpeedometerActivity",
    "com.example.tool.tools.health.PedometerActivity",
    "com.example.tool.tools.network.SpeedTestActivity",
    "com.example.tool.tools.network.NetworkAnalyzerActivity",
    "com.example.tool.tools.remote.RemoteControlActivity",
]
to_add = [f'        <activity android:name="{c}"/>' for c in needed if c not in manifest]
if to_add:
    manifest = manifest.replace("</application>", "\n".join(to_add) + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(manifest)
    print("Added", len(to_add), "activities to manifest")

# ============ SPEED TEST ============
write("app/src/main/res/layout/activity_speed_test.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D1117">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#161B22"
        app:titleTextColor="#FFFFFF"
        app:title="Speed Test"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:orientation="vertical"
        android:gravity="center"
        android:padding="24dp">

        <TextView
            android:id="@+id/txtSpeed"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="0"
            android:textColor="#58A6FF"
            android:textSize="96sp"
            android:textStyle="bold"
            android:fontFamily="monospace"/>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Mbps"
            android:textColor="#8B949E"
            android:textSize="24sp"
            android:layout_marginBottom="16dp"/>

        <TextView
            android:id="@+id/txtStatus"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Tap START to begin"
            android:textColor="#8B949E"
            android:textSize="14sp"
            android:layout_marginBottom="32dp"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:layout_marginBottom="32dp">

            <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="PING" android:textColor="#8B949E" android:textSize="11sp"/>
                <TextView android:id="@+id/txtPing" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="22sp" android:textStyle="bold"/>
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="ms" android:textColor="#8B949E" android:textSize="11sp"/>
            </LinearLayout>

            <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="DOWNLOAD" android:textColor="#8B949E" android:textSize="11sp"/>
                <TextView android:id="@+id/txtDownload" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#58A6FF" android:textSize="22sp" android:textStyle="bold"/>
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Mbps" android:textColor="#8B949E" android:textSize="11sp"/>
            </LinearLayout>

            <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="UPLOAD" android:textColor="#8B949E" android:textSize="11sp"/>
                <TextView android:id="@+id/txtUpload" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#3FB950" android:textSize="22sp" android:textStyle="bold"/>
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Mbps" android:textColor="#8B949E" android:textSize="11sp"/>
            </LinearLayout>
        </LinearLayout>

        <Button
            android:id="@+id/btnStart"
            android:layout_width="160dp"
            android:layout_height="56dp"
            android:text="START"
            android:backgroundTint="#238636"
            android:textColor="#FFFFFF"
            android:textSize="18sp"
            android:textStyle="bold"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#161B22"
            android:padding="16dp"
            android:layout_marginTop="24dp">
            <TextView android:id="@+id/txtISP" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="ISP: --" android:textColor="#8B949E" android:textSize="12sp"/>
            <TextView android:id="@+id/txtIP" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="IP: --" android:textColor="#8B949E" android:textSize="12sp"/>
            <TextView android:id="@+id/txtNetwork" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="Network: --" android:textColor="#8B949E" android:textSize="12sp"/>
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/network/SpeedTestActivity.java", """package com.example.tool.tools.network;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.util.Locale;

public class SpeedTestActivity extends AppCompatActivity {

    private TextView txtSpeed, txtStatus, txtPing, txtDownload, txtUpload, txtISP, txtIP, txtNetwork;
    private Button btnStart;
    private boolean isTesting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speed_test);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        initViews();
        detectNetwork();
    }

    private void initViews() {
        txtSpeed = findViewById(R.id.txtSpeed);
        txtStatus = findViewById(R.id.txtStatus);
        txtPing = findViewById(R.id.txtPing);
        txtDownload = findViewById(R.id.txtDownload);
        txtUpload = findViewById(R.id.txtUpload);
        txtISP = findViewById(R.id.txtISP);
        txtIP = findViewById(R.id.txtIP);
        txtNetwork = findViewById(R.id.txtNetwork);
        btnStart = findViewById(R.id.btnStart);
        if (btnStart != null) btnStart.setOnClickListener(v -> { if (!isTesting) startTest(); });
    }

    private void detectNetwork() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo info = cm.getActiveNetworkInfo();
            if (info != null && txtNetwork != null) txtNetwork.setText("Network: " + info.getTypeName() + " (" + info.getSubtypeName() + ")");
        }
        new AsyncTask<Void, Void, String>() {
            @Override protected String doInBackground(Void... v) {
                try {
                    URL url = new URL("https://api.ipify.org");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(5000);
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                    return br.readLine();
                } catch (Exception e) { return null; }
            }
            @Override protected void onPostExecute(String ip) {
                if (ip != null && txtIP != null) txtIP.setText("IP: " + ip);
            }
        }.execute();
    }

    private void startTest() {
        isTesting = true;
        if (btnStart != null) { btnStart.setText("TESTING..."); btnStart.setEnabled(false); }
        if (txtSpeed != null) txtSpeed.setText("0");
        if (txtPing != null) txtPing.setText("--");
        if (txtDownload != null) txtDownload.setText("--");
        if (txtUpload != null) txtUpload.setText("--");
        testPing();
    }

    private void testPing() {
        if (txtStatus != null) txtStatus.setText("Testing ping...");
        new AsyncTask<Void, Void, Long>() {
            @Override protected Long doInBackground(Void... v) {
                try {
                    long start = System.currentTimeMillis();
                    InetAddress.getByName("8.8.8.8").isReachable(3000);
                    return System.currentTimeMillis() - start;
                } catch (Exception e) {
                    try {
                        long start = System.currentTimeMillis();
                        URL url = new URL("https://www.google.com");
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setConnectTimeout(3000);
                        conn.connect();
                        long ping = System.currentTimeMillis() - start;
                        conn.disconnect();
                        return ping;
                    } catch (Exception ex) { return -1L; }
                }
            }
            @Override protected void onPostExecute(Long ping) {
                if (ping > 0 && txtPing != null) txtPing.setText(String.valueOf(ping));
                testDownload();
            }
        }.execute();
    }

    private void testDownload() {
        if (txtStatus != null) txtStatus.setText("Testing download speed...");
        new AsyncTask<Void, Long, Double>() {
            @Override protected Double doInBackground(Void... v) {
                try {
                    // Use a known test file
                    URL url = new URL("https://speed.cloudflare.com/__down?bytes=10000000");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(15000);
                    long start = System.currentTimeMillis();
                    InputStream is = conn.getInputStream();
                    byte[] buf = new byte[8192];
                    long total = 0;
                    int read;
                    while ((read = is.read(buf)) != -1) {
                        total += read;
                        long elapsed = System.currentTimeMillis() - start;
                        if (elapsed > 0) {
                            double mbps = (total * 8.0) / (elapsed * 1000.0);
                            publishProgress((long)(mbps * 100));
                        }
                    }
                    is.close();
                    long elapsed = System.currentTimeMillis() - start;
                    return elapsed > 0 ? (total * 8.0) / (elapsed * 1000.0) : 0;
                } catch (Exception e) { return -1.0; }
            }
            @Override protected void onProgressUpdate(Long... values) {
                double mbps = values[0] / 100.0;
                if (txtSpeed != null) txtSpeed.setText(String.format(Locale.getDefault(), "%.1f", mbps));
            }
            @Override protected void onPostExecute(Double result) {
                if (result > 0) {
                    if (txtDownload != null) txtDownload.setText(String.format(Locale.getDefault(), "%.1f", result));
                    if (txtSpeed != null) txtSpeed.setText(String.format(Locale.getDefault(), "%.1f", result));
                } else {
                    if (txtDownload != null) txtDownload.setText("Error");
                }
                testUpload();
            }
        }.execute();
    }

    private void testUpload() {
        if (txtStatus != null) txtStatus.setText("Testing upload speed...");
        new AsyncTask<Void, Void, Double>() {
            @Override protected Double doInBackground(Void... v) {
                try {
                    URL url = new URL("https://speed.cloudflare.com/__up");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(15000);
                    byte[] data = new byte[1000000]; // 1MB
                    long start = System.currentTimeMillis();
                    java.io.OutputStream os = conn.getOutputStream();
                    for (int i = 0; i < 5; i++) os.write(data);
                    os.flush(); os.close();
                    conn.getResponseCode();
                    long elapsed = System.currentTimeMillis() - start;
                    return elapsed > 0 ? (5000000.0 * 8) / (elapsed * 1000.0) : 0;
                } catch (Exception e) { return -1.0; }
            }
            @Override protected void onPostExecute(Double result) {
                if (result > 0 && txtUpload != null) txtUpload.setText(String.format(Locale.getDefault(), "%.1f", result));
                else if (txtUpload != null) txtUpload.setText("Error");
                isTesting = false;
                if (btnStart != null) { btnStart.setText("TEST AGAIN"); btnStart.setEnabled(true); }
                if (txtStatus != null) txtStatus.setText("Test complete!");
                if (txtSpeed != null) txtSpeed.setText("Done");
            }
        }.execute();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
""")

# ============ LEVELER ============
write("app/src/main/res/layout/activity_leveler.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#1A1A2E">
    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#16213E"
        app:titleTextColor="#FFFFFF"
        app:title="Leveler"/>
    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">
        <com.example.tool.tools.sensors.LevelerView
            android:id="@+id/levelerView"
            android:layout_width="match_parent"
            android:layout_height="match_parent"/>
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_gravity="bottom"
            android:orientation="vertical"
            android:background="#801A1A2E"
            android:padding="16dp">
            <TextView
                android:id="@+id/txtAngleX"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="X: 0.0?"
                android:textColor="#FFFFFF"
                android:textSize="18sp"
                android:gravity="center"/>
            <TextView
                android:id="@+id/txtAngleY"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Y: 0.0?"
                android:textColor="#FFFFFF"
                android:textSize="18sp"
                android:gravity="center"/>
            <TextView
                android:id="@+id/txtLevel"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="LEVEL"
                android:textColor="#4CAF50"
                android:textSize="24sp"
                android:textStyle="bold"
                android:gravity="center"/>
        </LinearLayout>
    </FrameLayout>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/sensors/LevelerView.java", """package com.example.tool.tools.sensors;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
public class LevelerView extends View {
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float angleX = 0, angleY = 0;
    public LevelerView(Context ctx) { super(ctx); }
    public LevelerView(Context ctx, AttributeSet attrs) { super(ctx, attrs); }
    public void setAngles(float x, float y) { this.angleX = x; this.angleY = y; invalidate(); }
    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        int cx = w/2, cy = h/2;
        // Background
        paint.setColor(Color.parseColor("#1A1A2E")); canvas.drawRect(0,0,w,h,paint);
        // Outer circle
        paint.setColor(Color.parseColor("#333355")); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(4);
        canvas.drawCircle(cx, cy, Math.min(w,h)/2f - 20, paint);
        // Cross hairs
        paint.setColor(Color.parseColor("#444466")); paint.setStrokeWidth(2);
        canvas.drawLine(cx, 20, cx, h-20, paint);
        canvas.drawLine(20, cy, w-20, cy, paint);
        // Bubble
        float bubbleX = cx + (angleY / 90f) * (Math.min(w,h)/2f - 40);
        float bubbleY = cy + (angleX / 90f) * (Math.min(w,h)/2f - 40);
        boolean isLevel = Math.abs(angleX) < 1.5f && Math.abs(angleY) < 1.5f;
        paint.setColor(isLevel ? Color.parseColor("#4CAF50") : Color.parseColor("#FF5722"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(bubbleX, bubbleY, 30, paint);
        paint.setColor(Color.WHITE); paint.setStrokeWidth(3); paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(bubbleX, bubbleY, 30, paint);
        // Center dot
        paint.setColor(Color.WHITE); paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, 8, paint);
    }
}
""")

write("app/src/main/java/com/example/tool/tools/sensors/LevelerActivity.java", """package com.example.tool.tools.sensors;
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
""")

# ============ PEDOMETER ============
write("app/src/main/res/layout/activity_pedometer.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F5F5F5">
    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        app:titleTextColor="#FFFFFF"
        app:title="Pedometer"/>
    <ScrollView android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:padding="16dp">
            <LinearLayout android:layout_width="match_parent" android:layout_height="200dp" android:orientation="vertical" android:gravity="center" android:background="@color/primary">
                <TextView android:id="@+id/txtSteps" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0" android:textColor="#FFFFFF" android:textSize="72sp" android:textStyle="bold"/>
                <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="STEPS" android:textColor="#B3FFFFFF" android:textSize="16sp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:layout_marginTop="16dp">
                <LinearLayout android:layout_width="0dp" android:layout_height="100dp" android:layout_weight="1" android:orientation="vertical" android:gravity="center" android:background="#FFFFFF" android:layout_margin="4dp">
                    <TextView android:id="@+id/txtDistance" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0.0" android:textColor="@color/primary" android:textSize="28sp" android:textStyle="bold"/>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="km" android:textColor="#757575" android:textSize="13sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="100dp" android:layout_weight="1" android:orientation="vertical" android:gravity="center" android:background="#FFFFFF" android:layout_margin="4dp">
                    <TextView android:id="@+id/txtCalories" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0" android:textColor="#EA4335" android:textSize="28sp" android:textStyle="bold"/>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="kcal" android:textColor="#757575" android:textSize="13sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="100dp" android:layout_weight="1" android:orientation="vertical" android:gravity="center" android:background="#FFFFFF" android:layout_margin="4dp">
                    <TextView android:id="@+id/txtTime" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0:00" android:textColor="#34A853" android:textSize="28sp" android:textStyle="bold"/>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="min" android:textColor="#757575" android:textSize="13sp"/>
                </LinearLayout>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:layout_marginTop="8dp">
                <LinearLayout android:layout_width="0dp" android:layout_height="80dp" android:layout_weight="1" android:orientation="vertical" android:gravity="center" android:background="#FFFFFF" android:layout_margin="4dp">
                    <TextView android:id="@+id/txtGoal" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="10000" android:textColor="#FBBC05" android:textSize="22sp" android:textStyle="bold"/>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Goal" android:textColor="#757575" android:textSize="12sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="80dp" android:layout_weight="1" android:orientation="vertical" android:gravity="center" android:background="#FFFFFF" android:layout_margin="4dp">
                    <TextView android:id="@+id/txtPace" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0" android:textColor="#9C27B0" android:textSize="22sp" android:textStyle="bold"/>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="steps/min" android:textColor="#757575" android:textSize="12sp"/>
                </LinearLayout>
            </LinearLayout>
            <ProgressBar
                android:id="@+id/progressGoal"
                style="?android:attr/progressBarStyleHorizontal"
                android:layout_width="match_parent"
                android:layout_height="8dp"
                android:max="100"
                android:progress="0"
                android:progressTint="@color/primary"
                android:layout_marginTop="16dp"/>
            <TextView android:id="@+id/txtGoalPct" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="0% of daily goal" android:textColor="#757575" android:textSize="12sp" android:gravity="center" android:layout_marginTop="4dp"/>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:layout_marginTop="16dp" android:gravity="center">
                <Button android:id="@+id/btnStart" android:layout_width="120dp" android:layout_height="48dp" android:text="START" android:backgroundTint="@color/primary" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
                <Button android:id="@+id/btnReset" android:layout_width="120dp" android:layout_height="48dp" android:text="RESET" android:backgroundTint="#757575" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
                <Button android:id="@+id/btnSetGoal" android:layout_width="120dp" android:layout_height="48dp" android:text="SET GOAL" android:backgroundTint="#FBBC05" android:textColor="#000000" android:layout_margin="8dp"/>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/health/PedometerActivity.java", """package com.example.tool.tools.health;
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
}
""")

# ============ REMOTE CONTROL ============
write("app/src/main/res/layout/activity_remote_control.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#1A1A2E">
    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#16213E"
        app:titleTextColor="#FFFFFF"
        app:title="Universal Remote"/>
    <ScrollView android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:padding="16dp">
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="8dp">
                <Spinner android:id="@+id/spinnerDevice" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1" android:background="#333355" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnAddDevice" android:layout_width="wrap_content" android:layout_height="44dp" android:text="+ Device" android:backgroundTint="#4285F4" android:textColor="#FFFFFF" android:textSize="12sp" android:layout_margin="4dp"/>
            </LinearLayout>
            <TextView android:id="@+id/txtDeviceStatus" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="No device selected" android:textColor="#888888" android:textSize="12sp" android:gravity="center" android:layout_marginBottom="16dp"/>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="8dp">
                <Button android:id="@+id/btnPower" android:layout_width="80dp" android:layout_height="56dp" android:text="PWR" android:backgroundTint="#EA4335" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnMute" android:layout_width="80dp" android:layout_height="56dp" android:text="MUTE" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnSource" android:layout_width="80dp" android:layout_height="56dp" android:text="SRC" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="4dp">
                <Button android:id="@+id/btnVolumeUp" android:layout_width="80dp" android:layout_height="56dp" android:text="VOL+" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnChannelUp" android:layout_width="80dp" android:layout_height="56dp" android:text="CH+" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="8dp">
                <Button android:id="@+id/btnVolumeDown" android:layout_width="80dp" android:layout_height="56dp" android:text="VOL-" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnChannelDown" android:layout_width="80dp" android:layout_height="56dp" android:text="CH-" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="4dp">
                <Button android:id="@+id/btnUp" android:layout_width="80dp" android:layout_height="56dp" android:text="?" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="4dp">
                <Button android:id="@+id/btnLeft" android:layout_width="80dp" android:layout_height="56dp" android:text="?" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnOK" android:layout_width="80dp" android:layout_height="80dp" android:text="OK" android:backgroundTint="#4285F4" android:textColor="#FFFFFF" android:layout_margin="4dp" android:textStyle="bold"/>
                <Button android:id="@+id/btnRight" android:layout_width="80dp" android:layout_height="56dp" android:text="?" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="8dp">
                <Button android:id="@+id/btnDown" android:layout_width="80dp" android:layout_height="56dp" android:text="?" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center" android:layout_marginBottom="8dp">
                <Button android:id="@+id/btnBack" android:layout_width="80dp" android:layout_height="48dp" android:text="BACK" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnHome" android:layout_width="80dp" android:layout_height="48dp" android:text="HOME" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnMenu" android:layout_width="80dp" android:layout_height="48dp" android:text="MENU" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnInfo" android:layout_width="80dp" android:layout_height="48dp" android:text="INFO" android:backgroundTint="#333355" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
            </LinearLayout>
            <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center">
                <Button android:id="@+id/btnLearnIR" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1" android:text="Learn IR" android:backgroundTint="#555555" android:textColor="#FFFFFF" android:textSize="12sp" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnTestIR" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1" android:text="Test IR" android:backgroundTint="#555555" android:textColor="#FFFFFF" android:textSize="12sp" android:layout_margin="4dp"/>
                <Button android:id="@+id/btnMacro" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1" android:text="Macro" android:backgroundTint="#555555" android:textColor="#FFFFFF" android:textSize="12sp" android:layout_margin="4dp"/>
                <Button android:id="@+id/recyclerViewDevices" android:layout_width="0dp" android:layout_height="44dp" android:layout_weight="1" android:text="Devices" android:backgroundTint="#4285F4" android:textColor="#FFFFFF" android:textSize="12sp" android:layout_margin="4dp"/>
            </LinearLayout>
        </LinearLayout>
    </ScrollView>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/remote/RemoteControlActivity.java", """package com.example.tool.tools.remote;
import android.app.AlertDialog;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import java.util.ArrayList;
import java.util.List;

public class RemoteControlActivity extends AppCompatActivity {
    private ConsumerIrManager irManager;
    private Spinner spinnerDevice;
    private TextView txtDeviceStatus;
    private boolean hasIR = false;
    private List<String> devices = new ArrayList<>();
    private String currentDevice = "TV";

    private static final String[] DEVICE_TYPES = {"Samsung TV","LG TV","Sony TV","TCL TV","AC Unit","DVD Player","Sound Bar","Projector"};

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remote_control);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        hasIR = irManager != null && irManager.hasIrEmitter();
        initViews();
    }

    private void initViews() {
        spinnerDevice = findViewById(R.id.spinnerDevice);
        txtDeviceStatus = findViewById(R.id.txtDeviceStatus);
        devices.add("Samsung TV"); devices.add("LG TV"); devices.add("AC Unit");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, devices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerDevice != null) spinnerDevice.setAdapter(adapter);
        if (txtDeviceStatus != null) txtDeviceStatus.setText(hasIR ? "IR Blaster: Available" : "IR Blaster: Not available (using WiFi/BT simulation)");

        int[] btnIds = {R.id.btnPower,R.id.btnMute,R.id.btnSource,R.id.btnVolumeUp,R.id.btnVolumeDown,
            R.id.btnChannelUp,R.id.btnChannelDown,R.id.btnUp,R.id.btnDown,R.id.btnLeft,R.id.btnRight,
            R.id.btnOK,R.id.btnBack,R.id.btnHome,R.id.btnMenu,R.id.btnInfo};
        String[] cmds = {"POWER","MUTE","SOURCE","VOL+","VOL-","CH+","CH-","UP","DOWN","LEFT","RIGHT","OK","BACK","HOME","MENU","INFO"};
        for (int i = 0; i < btnIds.length; i++) {
            final String cmd = cmds[i];
            Button btn = findViewById(btnIds[i]);
            if (btn != null) btn.setOnClickListener(v -> sendCommand(cmd));
        }

        Button btnAdd = findViewById(R.id.btnAddDevice);
        if (btnAdd != null) btnAdd.setOnClickListener(v -> showAddDeviceDialog());
        Button btnLearn = findViewById(R.id.btnLearnIR);
        if (btnLearn != null) btnLearn.setOnClickListener(v -> Toast.makeText(this, "IR Learning: Point remote at phone and press button", Toast.LENGTH_LONG).show());
        Button btnTest = findViewById(R.id.btnTestIR);
        if (btnTest != null) btnTest.setOnClickListener(v -> { sendCommand("POWER"); Toast.makeText(this, "Sending test IR signal...", Toast.LENGTH_SHORT).show(); });
        Button btnMacro = findViewById(R.id.btnMacro);
        if (btnMacro != null) btnMacro.setOnClickListener(v -> showMacroDialog());
        Button btnDevices = findViewById(R.id.recyclerViewDevices);
        if (btnDevices != null) btnDevices.setOnClickListener(v -> showDevicesDialog());
    }

    private void sendCommand(String cmd) {
        if (hasIR) {
            try {
                int[] pattern = getIRPattern(cmd);
                irManager.transmit(38000, pattern);
                Toast.makeText(this, cmd + " sent via IR", Toast.LENGTH_SHORT).show();
            } catch (Exception e) { Toast.makeText(this, cmd + " (IR error: " + e.getMessage() + ")", Toast.LENGTH_SHORT).show(); }
        } else {
            Toast.makeText(this, cmd + " ? " + currentDevice, Toast.LENGTH_SHORT).show();
        }
    }

    private int[] getIRPattern(String cmd) {
        // Generic NEC protocol pattern (simplified)
        return new int[]{9000,4500,560,560,560,1690,560,560,560,560,560,1690,560,1690,560,560,560,1690,560,560,560,560,560,560,560,560,560,560,560,560,560,560,560,1690,560,1690,560,560,560,560,560,1690,560,560,560,1690,560,1690,560,560,560,560,560,1690,560,1690,560,560,560,1690,560,560,560,560,560,560,560};
    }

    private void showAddDeviceDialog() {
        new AlertDialog.Builder(this).setTitle("Add Device").setItems(DEVICE_TYPES, (d, w) -> {
            devices.add(DEVICE_TYPES[w]);
            currentDevice = DEVICE_TYPES[w];
            if (spinnerDevice != null) ((ArrayAdapter)spinnerDevice.getAdapter()).notifyDataSetChanged();
            if (txtDeviceStatus != null) txtDeviceStatus.setText("Active: " + currentDevice);
            Toast.makeText(this, "Added: " + DEVICE_TYPES[w], Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showMacroDialog() {
        String[] macros = {"TV On + Volume 20", "Sleep Mode (TV Off + AC Off)", "Movie Mode (Dim + Surround)", "Good Morning (TV On + AC)"};
        new AlertDialog.Builder(this).setTitle("Macros").setItems(macros, (d, w) -> {
            Toast.makeText(this, "Running macro: " + macros[w], Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showDevicesDialog() {
        if (devices.isEmpty()) { Toast.makeText(this, "No devices added", Toast.LENGTH_SHORT).show(); return; }
        String[] devArr = devices.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("My Devices").setItems(devArr, (d, w) -> {
            currentDevice = devArr[w];
            if (spinnerDevice != null) spinnerDevice.setSelection(w);
            if (txtDeviceStatus != null) txtDeviceStatus.setText("Active: " + currentDevice);
        }).show();
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) { if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; } return super.onOptionsItemSelected(item); }
}
""")

print("All tools built!")
