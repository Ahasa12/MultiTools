package com.example.tool.tools.recorder;
import android.os.Build;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.adapters.RecordingAdapter;
import com.example.tool.models.RecordingItem;
import com.example.tool.tools.recorder.TranscriptionHelper;
import com.google.android.material.slider.Slider;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VoiceRecorderActivity extends AppCompatActivity {
    
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;
    
    private Button btnRecord, btnPause, btnStop, btnPlay, btnTranscribe;
    private TextView txtTimer, txtAmplitude, txtStatus, txtTranscription;
    private Slider sliderAmplitude;
    private RecyclerView recyclerViewRecordings;
    
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private RecordingAdapter recordingAdapter;
    private List<RecordingItem> recordingItems;
    private TranscriptionHelper transcriptionHelper;
    
    private boolean isRecording = false;
    private boolean isPaused = false;
    private boolean isPlaying = false;
    private String currentRecordingPath;
    private long startTime = 0;
    
    private Handler handler = new Handler();
    private Runnable updateTimerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRecording && !isPaused) {
                long millis = System.currentTimeMillis() - startTime;
                int seconds = (int) (millis / 1000);
                int minutes = seconds / 60;
                int hours = minutes / 60;
                seconds = seconds % 60;
                minutes = minutes % 60;
                
                txtTimer.setText(String.format(Locale.getDefault(), 
                    "%02d:%02d:%02d", hours, minutes, seconds));
                
                // Update amplitude
                if (mediaRecorder != null) {
                    int amplitude = mediaRecorder.getMaxAmplitude();
                    txtAmplitude.setText(amplitude + " dB");
                    sliderAmplitude.setValue(amplitude);
                }
                
                handler.postDelayed(this, 100);
            }
        }
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_recorder);
        
        btnRecord = findViewById(R.id.btnRecord);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);
        btnPlay = findViewById(R.id.btnPlay);
        btnTranscribe = findViewById(R.id.btnTranscribe);
        txtTimer = findViewById(R.id.txtTimer);
        txtAmplitude = findViewById(R.id.txtAmplitude);
        txtStatus = findViewById(R.id.txtStatus);
        txtTranscription = findViewById(R.id.txtTranscription);
        sliderAmplitude = findViewById(R.id.sliderAmplitude);
        recyclerViewRecordings = findViewById(R.id.recyclerViewRecordings);
        
        transcriptionHelper = new TranscriptionHelper(this);
        
        recordingItems = new ArrayList<>();
        recordingAdapter = new RecordingAdapter(this, recordingItems);
        recyclerViewRecordings.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecordings.setAdapter(recordingAdapter);
        
        btnRecord.setOnClickListener(v -> startRecording());
        btnPause.setOnClickListener(v -> pauseRecording());
        btnStop.setOnClickListener(v -> stopRecording());
        btnPlay.setOnClickListener(v -> playRecording());
        btnTranscribe.setOnClickListener(v -> transcribeRecording());
        
        btnPause.setEnabled(false);
        btnStop.setEnabled(false);
        btnPlay.setEnabled(false);
        btnTranscribe.setEnabled(false);
        
        checkPermissions();
        loadRecordings();
    }
    
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO},
                REQUEST_RECORD_AUDIO_PERMISSION);
        }
    }
    
    private void startRecording() {
        if (!hasPermissions()) {
            Toast.makeText(this, "Permission required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            currentRecordingPath = getRecordingFilePath();
            
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setOutputFile(currentRecordingPath);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setAudioChannels(2);
            mediaRecorder.setAudioSamplingRate(44100);
            // mediaRecorder.setAudioBitRate(128000);
            
            mediaRecorder.prepare();
            mediaRecorder.start();
            
            isRecording = true;
            startTime = System.currentTimeMillis();
            handler.post(updateTimerRunnable);
            
            btnRecord.setEnabled(false);
            btnPause.setEnabled(true);
            btnStop.setEnabled(true);
            txtStatus.setText("Recording...");
            
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to start recording", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void pauseRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (isPaused) {
                mediaRecorder.resume();
                isPaused = false;
                btnPause.setText("Pause");
                txtStatus.setText("Recording...");
            } else {
                mediaRecorder.pause();
                isPaused = true;
                btnPause.setText("Resume");
                txtStatus.setText("Paused");
            }
        } else {
            Toast.makeText(this, "Pause not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        isRecording = false;
        isPaused = false;
        
        handler.removeCallbacks(updateTimerRunnable);
        txtTimer.setText("00:00:00");
        sliderAmplitude.setValue(0);
        
        btnRecord.setEnabled(true);
        btnPause.setEnabled(false);
        btnStop.setEnabled(false);
        btnPlay.setEnabled(true);
        btnTranscribe.setEnabled(true);
        txtStatus.setText("Stopped");
        
        // Save to list
        if (currentRecordingPath != null) {
            RecordingItem item = new RecordingItem();
            item.setPath(currentRecordingPath);
            item.setName(new File(currentRecordingPath).getName());
            item.setDuration(txtTimer.getText().toString());
            item.setDate(new Date());
            recordingItems.add(0, item);
            recordingAdapter.notifyItemInserted(0);
        }
    }
    
    private void playRecording() {
        if (currentRecordingPath == null) return;
        
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(currentRecordingPath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            
            isPlaying = true;
            btnPlay.setText("Stop");
            txtStatus.setText("Playing...");
            
            mediaPlayer.setOnCompletionListener(mp -> {
                isPlaying = false;
                btnPlay.setText("Play");
                txtStatus.setText("Stopped");
            });
            
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to play recording", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void transcribeRecording() {
        if (currentRecordingPath == null) return;
        
        txtTranscription.setText("Transcribing...");
        btnTranscribe.setEnabled(false);
        
        new Thread(() -> {
            String transcription = transcriptionHelper.transcribeAudio(currentRecordingPath);
            
            runOnUiThread(() -> {
                txtTranscription.setText(transcription);
                btnTranscribe.setEnabled(true);
            });
        }).start();
    }
    
    private void loadRecordings() {
        File recordingDir = new File(Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_MUSIC), "VoiceRecordings");
        
        if (recordingDir.exists()) {
            File[] files = recordingDir.listFiles((dir, name) -> 
                name.endsWith(".m4a") || name.endsWith(".mp4"));
            
            if (files != null) {
                for (File file : files) {
                    RecordingItem item = new RecordingItem();
                    item.setPath(file.getAbsolutePath());
                    item.setName(file.getName());
                    item.setDate(new Date(file.lastModified()));
                    recordingItems.add(item);
                }
            }
        }
        
        recordingAdapter.notifyDataSetChanged();
    }
    
    private String getRecordingFilePath() {
        File recordingDir = new File(Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_MUSIC), "VoiceRecordings");
        
        if (!recordingDir.exists()) {
            recordingDir.mkdirs();
        }
        
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        return new File(recordingDir, "recording_" + timestamp + ".m4a").getAbsolutePath();
    }
    
    private boolean hasPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (isRecording) {
            stopRecording();
        }
        if (isPlaying && mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaRecorder != null) {
            mediaRecorder.release();
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        handler.removeCallbacks(updateTimerRunnable);
    }
}









