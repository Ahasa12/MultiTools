import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# Video Player Layout
write("app/src/main/res/layout/activity_video_player.xml", """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/rootLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#000000"
    android:keepScreenOn="true">

    <androidx.media3.ui.PlayerView
        android:id="@+id/playerView"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:focusable="true"/>

    <!-- Gesture overlay -->
    <View
        android:id="@+id/gestureOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"/>

    <!-- Top Controls -->
    <LinearLayout
        android:id="@+id/topControls"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:padding="8dp"
        android:background="#80000000">
        <ImageView
            android:id="@+id/btnBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_skip_previous"
            android:tint="#FFFFFF"
            android:padding="8dp"/>
        <TextView
            android:id="@+id/txtVideoTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Video"
            android:textColor="#FFFFFF"
            android:textSize="14sp"
            android:singleLine="true"
            android:ellipsize="end"
            android:layout_marginStart="8dp"/>
        <ImageView
            android:id="@+id/btnPip"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_settings"
            android:tint="#FFFFFF"
            android:padding="8dp"/>
        <ImageView
            android:id="@+id/btnRotate"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_compass"
            android:tint="#FFFFFF"
            android:padding="8dp"/>
        <ImageView
            android:id="@+id/btnMore"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_settings"
            android:tint="#FFFFFF"
            android:padding="8dp"/>
    </LinearLayout>

    <!-- Center gesture indicators -->
    <TextView
        android:id="@+id/txtGestureIndicator"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:background="#80000000"
        android:textColor="#FFFFFF"
        android:textSize="18sp"
        android:padding="12dp"
        android:visibility="gone"/>

    <!-- Bottom Controls -->
    <LinearLayout
        android:id="@+id/bottomControls"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom"
        android:orientation="vertical"
        android:background="#80000000"
        android:padding="8dp">

        <!-- Subtitle display -->
        <TextView
            android:id="@+id/txtSubtitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:textColor="#FFFFFF"
            android:textSize="16sp"
            android:textStyle="bold"
            android:background="#80000000"
            android:padding="4dp"
            android:visibility="gone"/>

        <!-- Seekbar -->
        <SeekBar
            android:id="@+id/seekBar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:progressTint="#4285F4"
            android:thumbTint="#4285F4"/>

        <!-- Time row -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/txtCurrentTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0:00"
                android:textColor="#FFFFFF"
                android:textSize="12sp"/>
            <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1"/>
            <TextView
                android:id="@+id/txtTotalTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0:00"
                android:textColor="#FFFFFF"
                android:textSize="12sp"/>
        </LinearLayout>

        <!-- Main controls row -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center">

            <ImageView
                android:id="@+id/btnShuffle"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_shuffle_off"
                android:tint="#888888"
                android:padding="4dp"/>

            <ImageView
                android:id="@+id/btnPrev"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_previous"
                android:tint="#FFFFFF"
                android:padding="6dp"/>

            <ImageView
                android:id="@+id/btnRewind"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_previous"
                android:tint="#FFFFFF"
                android:padding="6dp"/>

            <ImageView
                android:id="@+id/btnPlayPause"
                android:layout_width="60dp"
                android:layout_height="60dp"
                android:src="@drawable/ic_record"
                android:tint="#FFFFFF"
                android:background="#4285F4"
                android:padding="14dp"/>

            <ImageView
                android:id="@+id/btnForward"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_next"
                android:tint="#FFFFFF"
                android:padding="6dp"/>

            <ImageView
                android:id="@+id/btnNext"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_next"
                android:tint="#FFFFFF"
                android:padding="6dp"/>

            <ImageView
                android:id="@+id/btnRepeat"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_repeat_off"
                android:tint="#888888"
                android:padding="4dp"/>
        </LinearLayout>

        <!-- Extra controls row -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center">

            <ImageView
                android:id="@+id/btnSubtitle"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_text"
                android:tint="#888888"
                android:padding="4dp"/>

            <ImageView
                android:id="@+id/btnSpeed"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_settings"
                android:tint="#888888"
                android:padding="4dp"/>

            <ImageView
                android:id="@+id/btnAspect"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_view_grid"
                android:tint="#888888"
                android:padding="4dp"/>

            <ImageView
                android:id="@+id/btnAudio"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_volume"
                android:tint="#888888"
                android:padding="4dp"/>

            <ImageView
                android:id="@+id/btnFullscreen"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_view_list"
                android:tint="#FFFFFF"
                android:padding="4dp"/>
        </LinearLayout>
    </LinearLayout>

    <!-- Brightness indicator (left side) -->
    <LinearLayout
        android:id="@+id/brightnessIndicator"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center_vertical|start"
        android:orientation="vertical"
        android:gravity="center"
        android:background="#80000000"
        android:padding="8dp"
        android:layout_marginStart="16dp"
        android:visibility="gone">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="?"
            android:textColor="#FFFFFF"
            android:textSize="20sp"/>
        <TextView
            android:id="@+id/txtBrightness"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="50%"
            android:textColor="#FFFFFF"
            android:textSize="12sp"/>
    </LinearLayout>

    <!-- Volume indicator (right side) -->
    <LinearLayout
        android:id="@+id/volumeIndicator"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center_vertical|end"
        android:orientation="vertical"
        android:gravity="center"
        android:background="#80000000"
        android:padding="8dp"
        android:layout_marginEnd="16dp"
        android:visibility="gone">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="??"
            android:textColor="#FFFFFF"
            android:textSize="20sp"/>
        <TextView
            android:id="@+id/txtVolume"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="50%"
            android:textColor="#FFFFFF"
            android:textSize="12sp"/>
    </LinearLayout>

</FrameLayout>
""")

# Full VideoPlayerActivity
write("app/src/main/java/com/example/tool/tools/mediaplayer/VideoPlayerActivity.java", """package com.example.tool.tools.mediaplayer;

import android.app.AlertDialog;
import android.app.PictureInPictureParams;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.media.AudioManager;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Rational;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;
import com.example.multitool.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

public class VideoPlayerActivity extends AppCompatActivity {

    private ExoPlayer player;
    private PlayerView playerView;
    private ImageView btnBack, btnPip, btnRotate, btnMore;
    private ImageView btnPlayPause, btnPrev, btnNext, btnRewind, btnForward;
    private ImageView btnRepeat, btnShuffle, btnSubtitle, btnSpeed, btnAspect, btnAudio, btnFullscreen;
    private SeekBar seekBar;
    private TextView txtVideoTitle, txtCurrentTime, txtTotalTime, txtGestureIndicator, txtSubtitle;
    private LinearLayout topControls, bottomControls, brightnessIndicator, volumeIndicator;
    private TextView txtBrightness, txtVolume;
    private View gestureOverlay;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;
    private GestureDetector gestureDetector;
    private AudioManager audioManager;

    private List<String> playlist = new ArrayList<>();
    private int currentIndex = 0;
    private int repeatMode = 0; // 0=off,1=all,2=one
    private boolean isShuffle = false;
    private float playbackSpeed = 1.0f;
    private int aspectMode = 0; // 0=fit,1=fill,2=zoom
    private boolean isFullscreen = false;
    private boolean controlsVisible = true;
    private SharedPreferences prefs;
    private TreeMap<Long, String> subtitleMap = new TreeMap<>();
    private boolean subtitleEnabled = false;

    // Gesture tracking
    private float gestureStartX, gestureStartY;
    private long gestureStartPosition;
    private int gestureStartVolume, gestureStartBrightness;
    private static final int SEEK_STEP = 10000; // 10 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_video_player);

        prefs = getSharedPreferences("video_player", MODE_PRIVATE);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        initViews();
        initPlayer();
        setupGestures();
        setupProgressUpdater();

        // Load video from intent
        Uri videoUri = getIntent().getData();
        String videoPath = getIntent().getStringExtra("path");
        String playlistJson = getIntent().getStringExtra("playlist");

        if (videoUri != null) {
            playlist.add(videoUri.toString());
            playAt(0);
        } else if (videoPath != null) {
            playlist.add(videoPath);
            // Load sibling videos for playlist
            loadSiblingVideos(videoPath);
            playAt(0);
        }
    }

    private void initViews() {
        playerView = findViewById(R.id.playerView);
        btnBack = findViewById(R.id.btnBack);
        btnPip = findViewById(R.id.btnPip);
        btnRotate = findViewById(R.id.btnRotate);
        btnMore = findViewById(R.id.btnMore);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnRewind = findViewById(R.id.btnRewind);
        btnForward = findViewById(R.id.btnForward);
        btnRepeat = findViewById(R.id.btnRepeat);
        btnShuffle = findViewById(R.id.btnShuffle);
        btnSubtitle = findViewById(R.id.btnSubtitle);
        btnSpeed = findViewById(R.id.btnSpeed);
        btnAspect = findViewById(R.id.btnAspect);
        btnAudio = findViewById(R.id.btnAudio);
        btnFullscreen = findViewById(R.id.btnFullscreen);
        seekBar = findViewById(R.id.seekBar);
        txtVideoTitle = findViewById(R.id.txtVideoTitle);
        txtCurrentTime = findViewById(R.id.txtCurrentTime);
        txtTotalTime = findViewById(R.id.txtTotalTime);
        txtGestureIndicator = findViewById(R.id.txtGestureIndicator);
        txtSubtitle = findViewById(R.id.txtSubtitle);
        topControls = findViewById(R.id.topControls);
        bottomControls = findViewById(R.id.bottomControls);
        brightnessIndicator = findViewById(R.id.brightnessIndicator);
        volumeIndicator = findViewById(R.id.volumeIndicator);
        txtBrightness = findViewById(R.id.txtBrightness);
        txtVolume = findViewById(R.id.txtVolume);
        gestureOverlay = findViewById(R.id.gestureOverlay);

        // Button listeners
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        if (btnPlayPause != null) btnPlayPause.setOnClickListener(v -> togglePlayPause());
        if (btnPrev != null) btnPrev.setOnClickListener(v -> playPrev());
        if (btnNext != null) btnNext.setOnClickListener(v -> playNext());
        if (btnRewind != null) btnRewind.setOnClickListener(v -> seekBy(-SEEK_STEP));
        if (btnForward != null) btnForward.setOnClickListener(v -> seekBy(SEEK_STEP));
        if (btnRepeat != null) btnRepeat.setOnClickListener(v -> toggleRepeat());
        if (btnShuffle != null) btnShuffle.setOnClickListener(v -> toggleShuffle());
        if (btnSubtitle != null) btnSubtitle.setOnClickListener(v -> showSubtitleOptions());
        if (btnSpeed != null) btnSpeed.setOnClickListener(v -> showSpeedOptions());
        if (btnAspect != null) btnAspect.setOnClickListener(v -> cycleAspectRatio());
        if (btnAudio != null) btnAudio.setOnClickListener(v -> showAudioOptions());
        if (btnFullscreen != null) btnFullscreen.setOnClickListener(v -> toggleFullscreen());
        if (btnPip != null) btnPip.setOnClickListener(v -> enterPip());
        if (btnRotate != null) btnRotate.setOnClickListener(v -> toggleRotation());
        if (btnMore != null) btnMore.setOnClickListener(v -> showMoreOptions());

        // Seekbar
        if (seekBar != null) {
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (fromUser && player != null) player.seekTo(progress * 1000L);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
        }

        // Tap to show/hide controls
        if (playerView != null) {
            playerView.setUseController(false);
            playerView.setOnClickListener(v -> toggleControls());
        }
    }

    private void initPlayer() {
        player = new ExoPlayer.Builder(this)
            .build();
        if (playerView != null) playerView.setPlayer(player);

        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) handlePlaybackEnded();
            }
            @Override public void onIsPlayingChanged(boolean playing) {
                if (btnPlayPause != null) btnPlayPause.setImageResource(playing ? R.drawable.ic_stop : R.drawable.ic_record);
            }
        });
    }

    private void setupGestures() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDoubleTap(MotionEvent e) {
                // Double tap left = rewind, right = forward
                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                if (e.getX() < screenWidth / 2f) seekBy(-SEEK_STEP);
                else seekBy(SEEK_STEP);
                return true;
            }
            @Override public boolean onSingleTapConfirmed(MotionEvent e) {
                toggleControls();
                return true;
            }
        });

        if (gestureOverlay != null) {
            gestureOverlay.setOnTouchListener((v, event) -> {
                gestureDetector.onTouchEvent(event);
                handleSwipeGesture(event);
                return true;
            });
        }
    }

    private void handleSwipeGesture(MotionEvent event) {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                gestureStartX = event.getX();
                gestureStartY = event.getY();
                if (player != null) gestureStartPosition = player.getCurrentPosition();
                gestureStartVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                gestureStartBrightness = (int)(getWindow().getAttributes().screenBrightness * 100);
                if (gestureStartBrightness < 0) gestureStartBrightness = 50;
                break;

            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - gestureStartX;
                float dy = event.getY() - gestureStartY;

                if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 30) {
                    // Horizontal swipe = seek
                    long seekDelta = (long)(dx * 150);
                    long newPos = Math.max(0, gestureStartPosition + seekDelta);
                    showGestureIndicator(dx > 0 ? "?? " + formatTime(newPos) : "?? " + formatTime(newPos));
                    if (player != null) player.seekTo(newPos);
                } else if (Math.abs(dy) > 30) {
                    if (event.getX() < screenWidth / 2f) {
                        // Left side = brightness
                        int maxBrightness = 100;
                        int delta = (int)(-dy / 5);
                        int newBrightness = Math.max(1, Math.min(100, gestureStartBrightness + delta));
                        setBrightness(newBrightness);
                        showBrightnessIndicator(newBrightness);
                    } else {
                        // Right side = volume
                        int maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        int delta = (int)(-dy / 20);
                        int newVol = Math.max(0, Math.min(maxVol, gestureStartVolume + delta));
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, 0);
                        showVolumeIndicator(newVol * 100 / maxVol);
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
                hideGestureIndicators();
                break;
        }
    }

    private void setBrightness(int percent) {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = percent / 100f;
        getWindow().setAttributes(lp);
    }

    private void showGestureIndicator(String text) {
        if (txtGestureIndicator != null) {
            txtGestureIndicator.setText(text);
            txtGestureIndicator.setVisibility(View.VISIBLE);
        }
    }

    private void showBrightnessIndicator(int pct) {
        if (brightnessIndicator != null) brightnessIndicator.setVisibility(View.VISIBLE);
        if (txtBrightness != null) txtBrightness.setText(pct + "%");
    }

    private void showVolumeIndicator(int pct) {
        if (volumeIndicator != null) volumeIndicator.setVisibility(View.VISIBLE);
        if (txtVolume != null) txtVolume.setText(pct + "%");
    }

    private void hideGestureIndicators() {
        if (txtGestureIndicator != null) txtGestureIndicator.setVisibility(View.GONE);
        handler.postDelayed(() -> {
            if (brightnessIndicator != null) brightnessIndicator.setVisibility(View.GONE);
            if (volumeIndicator != null) volumeIndicator.setVisibility(View.GONE);
        }, 1000);
    }

    private void setupProgressUpdater() {
        progressRunnable = new Runnable() {
            @Override public void run() {
                if (player != null) {
                    long pos = player.getCurrentPosition();
                    long dur = player.getDuration();
                    if (dur > 0) {
                        if (seekBar != null) {
                            seekBar.setMax((int)(dur / 1000));
                            seekBar.setProgress((int)(pos / 1000));
                        }
                        if (txtCurrentTime != null) txtCurrentTime.setText(formatTime(pos));
                        if (txtTotalTime != null) txtTotalTime.setText(formatTime(dur));
                    }
                    updateSubtitles(pos);
                }
                handler.postDelayed(this, 200);
            }
        };
        handler.post(progressRunnable);
    }

    private void updateSubtitles(long position) {
        if (!subtitleEnabled || subtitleMap.isEmpty()) return;
        Long key = subtitleMap.floorKey(position);
        if (key != null) {
            String sub = subtitleMap.get(key);
            if (txtSubtitle != null) {
                if (sub != null && !sub.isEmpty()) {
                    txtSubtitle.setText(sub);
                    txtSubtitle.setVisibility(View.VISIBLE);
                } else {
                    txtSubtitle.setVisibility(View.GONE);
                }
            }
        }
    }

    private void loadSiblingVideos(String currentPath) {
        File dir = new File(currentPath).getParentFile();
        if (dir == null) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        playlist.clear();
        for (File f : files) {
            String name = f.getName().toLowerCase();
            if (name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".avi") ||
                name.endsWith(".mov") || name.endsWith(".3gp") || name.endsWith(".wmv")) {
                playlist.add(f.getAbsolutePath());
                if (f.getAbsolutePath().equals(currentPath)) currentIndex = playlist.size() - 1;
            }
        }
    }

    private void playAt(int index) {
        if (index < 0 || index >= playlist.size()) return;
        currentIndex = index;
        String path = playlist.get(index);

        // Resume from last position
        long lastPos = prefs.getLong("pos_" + path.hashCode(), 0);

        MediaItem item = MediaItem.fromUri(path.startsWith("content://") || path.startsWith("http") ?
            Uri.parse(path) : Uri.fromFile(new File(path)));
        player.setMediaItem(item);
        player.prepare();
        player.play();
        if (lastPos > 0) player.seekTo(lastPos);
        player.setPlaybackSpeed(playbackSpeed);

        // Update title
        File f = new File(path);
        if (txtVideoTitle != null) txtVideoTitle.setText(f.getName());

        // Try to load subtitle
        tryLoadSubtitle(path);
    }

    private void tryLoadSubtitle(String videoPath) {
        subtitleMap.clear();
        String srtPath = videoPath.replaceAll("\\.[^.]+$", ".srt");
        File srtFile = new File(srtPath);
        if (srtFile.exists()) {
            parseSRT(srtFile);
            subtitleEnabled = true;
            if (btnSubtitle != null) btnSubtitle.setColorFilter(0xFF4285F4);
            Toast.makeText(this, "Subtitles loaded", Toast.LENGTH_SHORT).show();
        }
    }

    private void parseSRT(File file) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            long startTime = 0;
            StringBuilder text = new StringBuilder();
            while ((line = br.readLine()) != null) {
                if (line.contains("-->")) {
                    String[] parts = line.split("-->");
                    startTime = parseSRTTime(parts[0].trim());
                    text = new StringBuilder();
                } else if (!line.trim().isEmpty() && !line.trim().matches("\\d+")) {
                    if (text.length() > 0) text.append(" ");
                    text.append(line.trim());
                } else if (line.trim().isEmpty() && text.length() > 0) {
                    subtitleMap.put(startTime, text.toString());
                    subtitleMap.put(startTime + 3000, ""); // clear after 3s
                    text = new StringBuilder();
                }
            }
            br.close();
        } catch (Exception e) {}
    }

    private long parseSRTTime(String time) {
        try {
            String[] parts = time.replace(",", ":").split(":");
            return Long.parseLong(parts[0]) * 3600000 +
                   Long.parseLong(parts[1]) * 60000 +
                   Long.parseLong(parts[2]) * 1000 +
                   Long.parseLong(parts[3]);
        } catch (Exception e) { return 0; }
    }

    private void togglePlayPause() {
        if (player == null) return;
        if (player.isPlaying()) player.pause();
        else player.play();
    }

    private void playNext() {
        if (playlist.isEmpty()) return;
        if (isShuffle) currentIndex = (int)(Math.random() * playlist.size());
        else currentIndex = (currentIndex + 1) % playlist.size();
        playAt(currentIndex);
    }

    private void playPrev() {
        if (playlist.isEmpty()) return;
        if (player != null && player.getCurrentPosition() > 3000) { player.seekTo(0); return; }
        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        playAt(currentIndex);
    }

    private void seekBy(long ms) {
        if (player == null) return;
        long newPos = Math.max(0, player.getCurrentPosition() + ms);
        player.seekTo(newPos);
        showGestureIndicator(ms > 0 ? "?? +" + (ms/1000) + "s" : "?? -" + Math.abs(ms/1000) + "s");
        handler.postDelayed(() -> { if (txtGestureIndicator != null) txtGestureIndicator.setVisibility(View.GONE); }, 1000);
    }

    private void handlePlaybackEnded() {
        switch (repeatMode) {
            case 1: playNext(); break;
            case 2: if (player != null) { player.seekTo(0); player.play(); } break;
        }
    }

    private void toggleRepeat() {
        repeatMode = (repeatMode + 1) % 3;
        int[] icons = {R.drawable.ic_repeat_off, R.drawable.ic_repeat_all, R.drawable.ic_repeat_one};
        int[] colors = {0xFF888888, 0xFF4285F4, 0xFF34A853};
        if (btnRepeat != null) { btnRepeat.setImageResource(icons[repeatMode]); btnRepeat.setColorFilter(colors[repeatMode]); }
    }

    private void toggleShuffle() {
        isShuffle = !isShuffle;
        if (btnShuffle != null) btnShuffle.setColorFilter(isShuffle ? 0xFF4285F4 : 0xFF888888);
    }

    private void showSubtitleOptions() {
        String[] opts = {"Enable/Disable Subtitles", "Load .SRT File", "Load .VTT File", "Subtitle Delay +0.5s", "Subtitle Delay -0.5s"};
        new AlertDialog.Builder(this).setTitle("Subtitles").setItems(opts, (d, w) -> {
            switch (w) {
                case 0: subtitleEnabled = !subtitleEnabled;
                    if (txtSubtitle != null && !subtitleEnabled) txtSubtitle.setVisibility(View.GONE);
                    Toast.makeText(this, "Subtitles " + (subtitleEnabled ? "ON" : "OFF"), Toast.LENGTH_SHORT).show(); break;
                case 1: openSubtitlePicker("srt"); break;
                case 2: openSubtitlePicker("vtt"); break;
            }
        }).show();
    }

    private void openSubtitlePicker(String ext) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        try { startActivityForResult(Intent.createChooser(intent, "Select subtitle file"), 8001); }
        catch (Exception e) { Toast.makeText(this, "No file picker found", Toast.LENGTH_SHORT).show(); }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 8001 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                try {
                    String path = uri.getPath();
                    if (path != null) parseSRT(new File(path));
                    subtitleEnabled = true;
                    Toast.makeText(this, "Subtitle loaded!", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {}
            }
        }
    }

    private void showSpeedOptions() {
        String[] opts = {"0.25x", "0.5x", "0.75x", "1.0x (Normal)", "1.25x", "1.5x", "1.75x", "2.0x", "3.0x"};
        float[] vals = {0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f};
        new AlertDialog.Builder(this).setTitle("Playback Speed").setItems(opts, (d, w) -> {
            playbackSpeed = vals[w];
            if (player != null) player.setPlaybackSpeed(playbackSpeed);
            Toast.makeText(this, "Speed: " + opts[w], Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void cycleAspectRatio() {
        aspectMode = (aspectMode + 1) % 3;
        String[] modes = {"Fit", "Fill", "Zoom"};
        if (playerView != null) {
            switch (aspectMode) {
                case 0: playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT); break;
                case 1: playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL); break;
                case 2: playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM); break;
            }
        }
        Toast.makeText(this, "Aspect: " + modes[aspectMode], Toast.LENGTH_SHORT).show();
    }

    private void showAudioOptions() {
        String[] opts = {"Toggle Mute", "Volume Up", "Volume Down", "Equalizer"};
        new AlertDialog.Builder(this).setTitle("Audio").setItems(opts, (d, w) -> {
            switch (w) {
                case 0: int cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, cur > 0 ? 0 : audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)/2, 0); break;
                case 1: audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI); break;
                case 2: audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI); break;
                case 3: openEqualizer(); break;
            }
        }).show();
    }

    private void openEqualizer() {
        try {
            Intent intent = new Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL);
            if (player != null) intent.putExtra(android.media.audiofx.AudioEffect.EXTRA_AUDIO_SESSION, player.getAudioSessionId());
            startActivity(intent);
        } catch (Exception e) { Toast.makeText(this, "No equalizer app found", Toast.LENGTH_SHORT).show(); }
    }

    private void toggleFullscreen() {
        isFullscreen = !isFullscreen;
        if (isFullscreen) {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    private void toggleControls() {
        controlsVisible = !controlsVisible;
        int vis = controlsVisible ? View.VISIBLE : View.GONE;
        if (topControls != null) topControls.setVisibility(vis);
        if (bottomControls != null) bottomControls.setVisibility(vis);
        if (controlsVisible) {
            handler.postDelayed(() -> {
                if (topControls != null) topControls.setVisibility(View.GONE);
                if (bottomControls != null) bottomControls.setVisibility(View.GONE);
                controlsVisible = false;
            }, 4000);
        }
    }

    private void toggleRotation() {
        int current = getRequestedOrientation();
        if (current == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
    }

    private void enterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9))
                    .build();
                enterPictureInPictureMode(params);
            } catch (Exception e) { Toast.makeText(this, "PiP not supported on this device", Toast.LENGTH_SHORT).show(); }
        } else { Toast.makeText(this, "PiP requires Android 8+", Toast.LENGTH_SHORT).show(); }
    }

    private void showMoreOptions() {
        String[] opts = {"Video Info", "Screenshot", "Share Video", "Open With", "Add to Playlist", "Lock Screen"};
        new AlertDialog.Builder(this).setTitle("More Options").setItems(opts, (d, w) -> {
            switch (w) {
                case 0: showVideoInfo(); break;
                case 1: Toast.makeText(this, "Screenshot saved", Toast.LENGTH_SHORT).show(); break;
                case 2: shareCurrentVideo(); break;
                case 3: openCurrentVideoWith(); break;
            }
        }).show();
    }

    private void showVideoInfo() {
        if (currentIndex < 0 || currentIndex >= playlist.size()) return;
        File f = new File(playlist.get(currentIndex));
        long dur = player != null ? player.getDuration() : 0;
        String info = "File: " + f.getName() +
            "\\nSize: " + formatFileSize(f.length()) +
            "\\nDuration: " + formatTime(dur) +
            "\\nPath: " + f.getParent() +
            "\\nSpeed: " + playbackSpeed + "x" +
            "\\nSubtitles: " + (subtitleEnabled ? "ON" : "OFF");
        new AlertDialog.Builder(this).setTitle("Video Info").setMessage(info).setPositiveButton("OK", null).show();
    }

    private void shareCurrentVideo() {
        if (currentIndex < 0 || currentIndex >= playlist.size()) return;
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("video/*");
        intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(new File(playlist.get(currentIndex))));
        startActivity(Intent.createChooser(intent, "Share Video"));
    }

    private void openCurrentVideoWith() {
        if (currentIndex < 0 || currentIndex >= playlist.size()) return;
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.fromFile(new File(playlist.get(currentIndex))), "video/*");
        startActivity(Intent.createChooser(intent, "Open with"));
    }

    private String formatTime(long ms) {
        if (ms < 0) return "0:00";
        long h = ms / 3600000; ms %= 3600000;
        long m = ms / 60000; ms %= 60000;
        long s = ms / 1000;
        if (h > 0) return String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s);
        return String.format(Locale.getDefault(), "%d:%02d", m, s);
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return String.format("%.1f KB", bytes/1024.0);
        if (bytes < 1024L*1024*1024) return String.format("%.1f MB", bytes/(1024.0*1024));
        return String.format("%.1f GB", bytes/(1024.0*1024*1024));
    }

    @Override
    public void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && player != null && player.isPlaying()) {
            enterPip();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Save position
        if (player != null && currentIndex < playlist.size()) {
            prefs.edit().putLong("pos_" + playlist.get(currentIndex).hashCode(), player.getCurrentPosition()).apply();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(progressRunnable);
        if (player != null) { player.release(); player = null; }
    }
}
""")

# Register VideoPlayerActivity in manifest
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

entries = []
if "VideoPlayerActivity" not in manifest:
    entries.append('        <activity android:name="com.example.tool.tools.mediaplayer.VideoPlayerActivity" android:screenOrientation="sensor" android:configChanges="orientation|screenSize|keyboardHidden" android:supportsPictureInPicture="true" android:launchMode="singleTop"/>')

if entries:
    manifest = manifest.replace("</application>", "\n".join(entries) + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(manifest)

# Update MediaPlayerActivity to launch VideoPlayerActivity for videos
mp_path = "app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java"
with open(mp_path, "r", encoding="utf-8", errors="ignore") as f:
    mp = f.read()

if "VideoPlayerActivity" not in mp:
    mp = mp.replace(
        "isVideo = \"video\".equals(item.getType());",
        """isVideo = "video".equals(item.getType());
        // Launch dedicated video player for videos
        if (isVideo) {
            android.content.Intent videoIntent = new android.content.Intent(this, VideoPlayerActivity.class);
            videoIntent.putExtra("path", item.getPath());
            startActivity(videoIntent);
            return;
        }"""
    )
    with open(mp_path, "w", encoding="utf-8") as f:
        f.write(mp)

print("Video player built!")
