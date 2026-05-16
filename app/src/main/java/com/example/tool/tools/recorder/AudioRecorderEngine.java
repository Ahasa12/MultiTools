package com.example.tool.tools.recorder;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class AudioRecorderEngine {
    
    private static final int SAMPLE_RATE = 44100;
    private static final int CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    private static final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    private static final int BUFFER_SIZE = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT);
    
    private AudioRecord audioRecord;
    private Thread recordingThread;
    private boolean isRecording = false;
    private boolean isPaused = false;
    private File outputFile;
    private FileOutputStream fileOutputStream;
    private Handler mainHandler;
    
    private AmplitudeListener amplitudeListener;
    
    public AudioRecorderEngine() {
        mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public boolean startRecording(String filePath) {
        try {
            outputFile = new File(filePath);
            if (outputFile.exists()) {
                outputFile.delete();
            }
            
            audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT, BUFFER_SIZE);
            
            fileOutputStream = new FileOutputStream(outputFile);
            
            audioRecord.startRecording();
            isRecording = true;
            
            recordingThread = new Thread(this::recordAudio);
            recordingThread.start();
            
            return true;
            
        } catch (SecurityException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void recordAudio() {
        byte[] buffer = new byte[BUFFER_SIZE];
        
        while (isRecording) {
            if (!isPaused) {
                int bytesRead = audioRecord.read(buffer, 0, buffer.length);
                
                try {
                    fileOutputStream.write(buffer, 0, bytesRead);
                    
                    // Calculate amplitude for visualization
                    int amplitude = calculateAmplitude(buffer, bytesRead);
                    notifyAmplitude(amplitude);
                    
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private int calculateAmplitude(byte[] buffer, int bytesRead) {
        short[] samples = new short[bytesRead / 2];
        ByteBuffer.wrap(buffer).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);
        
        int max = 0;
        for (short sample : samples) {
            if (Math.abs(sample) > max) {
                max = Math.abs(sample);
            }
        }
        return max;
    }
    
    public void pauseRecording() {
        isPaused = true;
    }
    
    public void resumeRecording() {
        isPaused = false;
    }
    
    public void stopRecording() {
        isRecording = false;
        
        if (recordingThread != null) {
            try {
                recordingThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
        }
        
        try {
            if (fileOutputStream != null) {
                fileOutputStream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void notifyAmplitude(int amplitude) {
        if (amplitudeListener != null) {
            mainHandler.post(() -> amplitudeListener.onAmplitudeUpdate(amplitude));
        }
    }
    
    public void setAmplitudeListener(AmplitudeListener listener) {
        this.amplitudeListener = listener;
    }
    
    public boolean isRecording() {
        return isRecording;
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public File getOutputFile() {
        return outputFile;
    }
    
    public interface AmplitudeListener {
        void onAmplitudeUpdate(int amplitude);
    }
}









