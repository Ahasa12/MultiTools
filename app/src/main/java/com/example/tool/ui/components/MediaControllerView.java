package com.example.tool.ui.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.example.multitool.R;

public class MediaControllerView extends LinearLayout {
    
    private ImageButton btnPlayPause, btnPrev, btnNext, btnRepeat, btnShuffle;
    private SeekBar seekBar;
    private TextView txtCurrentTime, txtTotalTime;
    private OnMediaControlListener listener;
    
    public interface OnMediaControlListener {
        void onPlayPause();
        void onPrevious();
        void onNext();
        void onRepeat();
        void onShuffle();
        void onSeek(int progress);
    }
    
    public MediaControllerView(Context context) {
        super(context);
        init(context);
    }
    
    public MediaControllerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }
    
    public MediaControllerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }
    
    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.component_media_controller, this, true);
        
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnRepeat = findViewById(R.id.btnRepeat);
        btnShuffle = findViewById(R.id.btnShuffle);
        seekBar = findViewById(R.id.seekBar);
        txtCurrentTime = findViewById(R.id.txtCurrentTime);
        txtTotalTime = findViewById(R.id.txtTotalTime);
        
        btnPlayPause.setOnClickListener(v -> {
            if (listener != null) listener.onPlayPause();
        });
        
        btnPrev.setOnClickListener(v -> {
            if (listener != null) listener.onPrevious();
        });
        
        btnNext.setOnClickListener(v -> {
            if (listener != null) listener.onNext();
        });
        
        btnRepeat.setOnClickListener(v -> {
            if (listener != null) listener.onRepeat();
        });
        
        btnShuffle.setOnClickListener(v -> {
            if (listener != null) listener.onShuffle();
        });
        
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && listener != null) {
                    listener.onSeek(progress);
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
    
    public void setOnMediaControlListener(OnMediaControlListener listener) {
        this.listener = listener;
    }
    
    public void setPlayPauseState(boolean isPlaying) {
        btnPlayPause.setImageResource(isPlaying ? 
            R.drawable.ic_pause : R.drawable.ic_play);
    }
    
    public void setRepeatState(int repeatMode) {
        switch (repeatMode) {
            case 0:
                btnRepeat.setImageResource(R.drawable.ic_repeat_off);
                break;
            case 1:
                btnRepeat.setImageResource(R.drawable.ic_repeat_one);
                break;
            case 2:
                btnRepeat.setImageResource(R.drawable.ic_repeat_all);
                break;
        }
    }
    
    public void setShuffleState(boolean isShuffle) {
        btnShuffle.setImageResource(isShuffle ? 
            R.drawable.ic_shuffle_on : R.drawable.ic_shuffle_off);
    }
    
    public void setSeekBarMax(int max) {
        seekBar.setMax(max);
    }
    
    public void setProgress(int progress) {
        seekBar.setProgress(progress);
        updateCurrentTime(progress);
    }
    
    public void setTotalTime(long milliseconds) {
        txtTotalTime.setText(formatTime(milliseconds));
    }
    
    private void updateCurrentTime(long milliseconds) {
        txtCurrentTime.setText(formatTime(milliseconds));
    }
    
    private String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        seconds = seconds % 60;
        minutes = minutes % 60;
        
        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}








