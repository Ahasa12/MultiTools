package com.example.tool.tools.network;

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
