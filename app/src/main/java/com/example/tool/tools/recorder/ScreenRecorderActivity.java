package com.example.tool.tools.recorder;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.MenuItem;
import android.view.Surface;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import com.example.multitool.R;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScreenRecorderActivity extends AppCompatActivity {

    private static final int REQUEST_CODE = 1000;
    private MediaProjectionManager projectionManager;
    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private MediaRecorder mediaRecorder;
    private Button btnRecord, btnStop, btnSettings, btnViewRecordings;
    private TextView txtStatus, txtTimer, txtResolution, txtBitrate, txtAudioSrc, txtSavePath;

    private boolean isRecording = false;
    private long recordingStartTime = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    private int videoWidth = 1080, videoHeight = 1920, videoBitrate = 8000000;
    private boolean recordAudio = true;
    private String outputFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screen_recorder);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        initViews();
        checkPermissions();
    }

    private void initViews() {
        btnRecord = findViewById(R.id.btnRecord);
        btnStop = findViewById(R.id.btnStop);
        btnSettings = findViewById(R.id.btnSettings);
        btnViewRecordings = findViewById(R.id.btnViewRecordings);
        txtStatus = findViewById(R.id.txtStatus);
        txtTimer = findViewById(R.id.txtTimer);
        txtResolution = findViewById(R.id.txtResolution);
        txtBitrate = findViewById(R.id.txtBitrate);
        txtAudioSrc = findViewById(R.id.txtAudioSrc);
        txtSavePath = findViewById(R.id.txtSavePath);

        if (btnRecord != null) btnRecord.setOnClickListener(v -> startRecording());
        if (btnStop != null) btnStop.setOnClickListener(v -> stopRecording());
        if (btnSettings != null) btnSettings.setOnClickListener(v -> showSettings());
        if (btnViewRecordings != null) btnViewRecordings.setOnClickListener(v -> viewRecordings());
    }

    private void checkPermissions() {
        String[] perms = {Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        boolean allGranted = true;
        for (String p : perms) if (ActivityCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
        if (!allGranted) ActivityCompat.requestPermissions(this, perms, 5001);
    }

    private void startRecording() {
        if (isRecording) return;
        Intent captureIntent = projectionManager.createScreenCaptureIntent();
        startActivityForResult(captureIntent, REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            mediaProjection = projectionManager.getMediaProjection(resultCode, data);
            startCapture();
        }
    }

    private void startCapture() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "ScreenRecorder");
        dir.mkdirs();
        outputFile = new File(dir, "REC_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".mp4").getAbsolutePath();

        try {
            mediaRecorder = new MediaRecorder();
            if (recordAudio) {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            }
            mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            if (recordAudio) mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            mediaRecorder.setVideoSize(metrics.widthPixels, metrics.heightPixels);
            mediaRecorder.setVideoFrameRate(30);
            mediaRecorder.setVideoEncodingBitRate(videoBitrate);
            mediaRecorder.setOutputFile(outputFile);
            mediaRecorder.prepare();

            Surface surface = mediaRecorder.getSurface();
            virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                metrics.widthPixels, metrics.heightPixels, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, surface, null, null);

            mediaRecorder.start();
            isRecording = true;
            recordingStartTime = System.currentTimeMillis();

            if (txtStatus != null) txtStatus.setText("Recording...");
            if (btnRecord != null) { btnRecord.setEnabled(false); btnRecord.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555555)); }
            if (btnStop != null) { btnStop.setEnabled(true); btnStop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFEA4335)); }

            startTimer();
            Toast.makeText(this, "Recording started!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Failed to start recording: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override public void run() {
                if (!isRecording) return;
                long elapsed = System.currentTimeMillis() - recordingStartTime;
                long mins = elapsed / 60000;
                long secs = (elapsed % 60000) / 1000;
                if (txtTimer != null) txtTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopRecording() {
        if (!isRecording) return;
        isRecording = false;
        handler.removeCallbacks(timerRunnable);

        try {
            mediaRecorder.stop();
            mediaRecorder.reset();
            mediaRecorder.release();
        } catch (Exception e) {}

        if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
        if (mediaProjection != null) { mediaProjection.stop(); mediaProjection = null; }

        if (txtStatus != null) txtStatus.setText("Recording Saved");
        if (txtTimer != null) txtTimer.setText("00:00");
        if (btnRecord != null) { btnRecord.setEnabled(true); btnRecord.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFEA4335)); }
        if (btnStop != null) { btnStop.setEnabled(false); btnStop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555555)); }

        Toast.makeText(this, "Saved to: " + outputFile, Toast.LENGTH_LONG).show();

        // Notify media scanner
        sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, android.net.Uri.fromFile(new File(outputFile))));
    }

    private void showSettings() {
        String[] resOptions = {"720p (HD)", "1080p (FHD)", "1440p (QHD)"};
        int[][] resDims = {{1280,720},{1920,1080},{2560,1440}};
        int[] bitrates = {4000000, 8000000, 16000000};

        new AlertDialog.Builder(this).setTitle("Resolution")
            .setItems(resOptions, (d, w) -> {
                videoWidth = resDims[w][0]; videoHeight = resDims[w][1]; videoBitrate = bitrates[w];
                if (txtResolution != null) txtResolution.setText("Resolution: " + resOptions[w]);
                if (txtBitrate != null) txtBitrate.setText("Bitrate: " + (bitrates[w]/1000000) + " Mbps");
            }).show();
    }

    private void viewRecordings() {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "ScreenRecorder");
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) { Toast.makeText(this, "No recordings found", Toast.LENGTH_SHORT).show(); return; }
        String[] names = new String[files.length];
        for (int i = 0; i < files.length; i++) names[i] = files[i].getName();
        File[] finalFiles = files;
        new AlertDialog.Builder(this).setTitle("Recordings (" + files.length + ")")
            .setItems(names, (d, w) -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(android.net.Uri.fromFile(finalFiles[w]), "video/mp4");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { startActivity(intent); }
                catch (Exception e) { Toast.makeText(this, "No video player found", Toast.LENGTH_SHORT).show(); }
            }).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isRecording) stopRecording();
        handler.removeCallbacksAndMessages(null);
    }
}
