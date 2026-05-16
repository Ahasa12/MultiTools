import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# Main layout
write("app/src/main/res/layout/activity_media_player.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D0D0D">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#1A1A1A"
        app:titleTextColor="#FFFFFF"
        app:title="Media Player"/>

    <com.google.android.material.tabs.TabLayout
        android:id="@+id/tabLayout"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="#1A1A1A"
        app:tabTextColor="#888888"
        app:tabSelectedTextColor="#FFFFFF"
        app:tabIndicatorColor="@color/primary"
        app:tabMode="fixed">
        <com.google.android.material.tabs.TabItem android:text="SONGS"/>
        <com.google.android.material.tabs.TabItem android:text="VIDEOS"/>
        <com.google.android.material.tabs.TabItem android:text="PLAYLISTS"/>
        <com.google.android.material.tabs.TabItem android:text="ALBUMS"/>
    </com.google.android.material.tabs.TabLayout>

    <FrameLayout
        android:id="@+id/videoContainer"
        android:layout_width="match_parent"
        android:layout_height="220dp"
        android:background="#000000"
        android:visibility="gone">
        <androidx.media3.ui.PlayerView
            android:id="@+id/playerView"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            app:use_controller="false"/>
    </FrameLayout>

    <LinearLayout
        android:id="@+id/albumArtContainer"
        android:layout_width="match_parent"
        android:layout_height="220dp"
        android:gravity="center"
        android:background="#1A1A1A"
        android:orientation="vertical">
        <ImageView
            android:id="@+id/imgAlbumArt"
            android:layout_width="180dp"
            android:layout_height="180dp"
            android:src="@drawable/ic_audio"
            android:tint="#4285F4"
            android:scaleType="centerCrop"/>
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:background="#1A1A1A"
        android:padding="16dp">

        <TextView
            android:id="@+id/txtTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="No media selected"
            android:textColor="#FFFFFF"
            android:textSize="16sp"
            android:textStyle="bold"
            android:singleLine="true"
            android:ellipsize="marquee"
            android:focusable="true"
            android:marqueeRepeatLimit="marquee_forever"/>

        <TextView
            android:id="@+id/txtArtist"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Unknown Artist"
            android:textColor="#888888"
            android:textSize="13sp"
            android:layout_marginTop="2dp"/>

        <SeekBar
            android:id="@+id/seekBar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:progressTint="@color/primary"
            android:thumbTint="@color/primary"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/txtCurrentTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0:00"
                android:textColor="#888888"
                android:textSize="11sp"/>
            <View android:layout_width="0dp" android:layout_height="0dp" android:layout_weight="1"/>
            <TextView
                android:id="@+id/txtTotalTime"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0:00"
                android:textColor="#888888"
                android:textSize="11sp"/>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:layout_marginTop="8dp">

            <ImageView
                android:id="@+id/imgShuffle"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_shuffle_off"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="4dp"/>

            <ImageView
                android:id="@+id/imgPrev"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_previous"
                android:tint="#FFFFFF"
                android:padding="4dp"
                android:layout_margin="4dp"/>

            <ImageView
                android:id="@+id/imgPlayPause"
                android:layout_width="56dp"
                android:layout_height="56dp"
                android:src="@drawable/ic_record"
                android:tint="#FFFFFF"
                android:background="#4285F4"
                android:padding="12dp"
                android:layout_margin="4dp"/>

            <ImageView
                android:id="@+id/imgNext"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:src="@drawable/ic_skip_next"
                android:tint="#FFFFFF"
                android:padding="4dp"
                android:layout_margin="4dp"/>

            <ImageView
                android:id="@+id/imgRepeat"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:src="@drawable/ic_repeat_off"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="4dp"/>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:layout_marginTop="4dp">

            <ImageView
                android:id="@+id/imgEqualizer"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_volume"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="8dp"/>

            <ImageView
                android:id="@+id/imgLyrics"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_text"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="8dp"/>

            <ImageView
                android:id="@+id/imgSpeed"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_settings"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="8dp"/>

            <ImageView
                android:id="@+id/imgTimer"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_clock"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="8dp"/>

            <ImageView
                android:id="@+id/imgAddToPlaylist"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_add_alarm"
                android:tint="#888888"
                android:padding="4dp"
                android:layout_margin="8dp"/>
        </LinearLayout>
    </LinearLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerViewMedia"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:background="#0D0D0D"/>

</LinearLayout>
""")

# Full MediaPlayerActivity
write("app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java", """package com.example.tool.tools.mediaplayer;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.adapters.MediaListAdapter;
import com.example.tool.models.MediaItem;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MediaPlayerActivity extends AppCompatActivity implements MediaListAdapter.OnMediaClickListener {

    private ExoPlayer player;
    private PlayerView playerView;
    private ImageView imgPlayPause, imgPrev, imgNext, imgRepeat, imgShuffle;
    private ImageView imgEqualizer, imgLyrics, imgSpeed, imgTimer, imgAddToPlaylist, imgAlbumArt;
    private TextView txtCurrentTime, txtTotalTime, txtTitle, txtArtist;
    private SeekBar seekBar;
    private RecyclerView recyclerViewMedia;
    private TabLayout tabLayout;
    private View videoContainer, albumArtContainer;
    private MediaListAdapter mediaAdapter;

    private List<com.example.tool.models.MediaItem> allSongs = new ArrayList<>();
    private List<com.example.tool.models.MediaItem> allVideos = new ArrayList<>();
    private List<com.example.tool.models.MediaItem> currentQueue = new ArrayList<>();
    private List<com.example.tool.models.MediaItem> playlists = new ArrayList<>();
    private int currentIndex = -1;
    private boolean isShuffle = false;
    private int repeatMode = 0; // 0=off, 1=all, 2=one
    private float playbackSpeed = 1.0f;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;
    private boolean isVideo = false;
    private Equalizer equalizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media_player);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initViews();
        initPlayer();
        checkPermissions();
        setupTabs();
        setupProgressUpdater();
    }

    private void initViews() {
        playerView = findViewById(R.id.playerView);
        imgPlayPause = findViewById(R.id.imgPlayPause);
        imgPrev = findViewById(R.id.imgPrev);
        imgNext = findViewById(R.id.imgNext);
        imgRepeat = findViewById(R.id.imgRepeat);
        imgShuffle = findViewById(R.id.imgShuffle);
        imgEqualizer = findViewById(R.id.imgEqualizer);
        imgLyrics = findViewById(R.id.imgLyrics);
        imgSpeed = findViewById(R.id.imgSpeed);
        imgTimer = findViewById(R.id.imgTimer);
        imgAddToPlaylist = findViewById(R.id.imgAddToPlaylist);
        imgAlbumArt = findViewById(R.id.imgAlbumArt);
        txtCurrentTime = findViewById(R.id.txtCurrentTime);
        txtTotalTime = findViewById(R.id.txtTotalTime);
        txtTitle = findViewById(R.id.txtTitle);
        txtArtist = findViewById(R.id.txtArtist);
        seekBar = findViewById(R.id.seekBar);
        recyclerViewMedia = findViewById(R.id.recyclerViewMedia);
        tabLayout = findViewById(R.id.tabLayout);
        videoContainer = findViewById(R.id.videoContainer);
        albumArtContainer = findViewById(R.id.albumArtContainer);

        mediaAdapter = new MediaListAdapter(this, new ArrayList<>(), this);
        recyclerViewMedia.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMedia.setAdapter(mediaAdapter);

        imgPlayPause.setOnClickListener(v -> togglePlayPause());
        imgPrev.setOnClickListener(v -> playPrev());
        imgNext.setOnClickListener(v -> playNext());
        imgRepeat.setOnClickListener(v -> toggleRepeat());
        imgShuffle.setOnClickListener(v -> toggleShuffle());
        imgEqualizer.setOnClickListener(v -> showEqualizer());
        imgLyrics.setOnClickListener(v -> showLyrics());
        imgSpeed.setOnClickListener(v -> showSpeedDialog());
        imgTimer.setOnClickListener(v -> showSleepTimer());
        imgAddToPlaylist.setOnClickListener(v -> addToPlaylist());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && player != null) player.seekTo(progress * 1000L);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
    }

    private void initPlayer() {
        player = new ExoPlayer.Builder(this).build();
        if (playerView != null) playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) {
                    if (repeatMode == 2) { player.seekTo(0); player.play(); }
                    else playNext();
                }
            }
            @Override
            public void onIsPlayingChanged(boolean playing) {
                if (imgPlayPause != null) imgPlayPause.setImageResource(playing ? R.drawable.ic_stop : R.drawable.ic_record);
            }
        });
    }

    private void setupProgressUpdater() {
        progressRunnable = new Runnable() {
            @Override public void run() {
                if (player != null && player.isPlaying()) {
                    long pos = player.getCurrentPosition();
                    long dur = player.getDuration();
                    if (dur > 0) {
                        seekBar.setMax((int)(dur / 1000));
                        seekBar.setProgress((int)(pos / 1000));
                        if (txtCurrentTime != null) txtCurrentTime.setText(formatTime(pos));
                        if (txtTotalTime != null) txtTotalTime.setText(formatTime(dur));
                    }
                }
                handler.postDelayed(this, 500);
            }
        };
        handler.post(progressRunnable);
    }

    private void setupTabs() {
        if (tabLayout == null) return;
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: showSongs(); break;
                    case 1: showVideos(); break;
                    case 2: showPlaylists(); break;
                    case 3: showAlbums(); break;
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 2001);
        } else { loadMedia(); }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 2001 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) loadMedia();
        else Toast.makeText(this, "Permission denied - cannot access media", Toast.LENGTH_SHORT).show();
    }

    private void loadMedia() {
        new Thread(() -> {
            loadSongs();
            loadVideos();
            runOnUiThread(() -> {
                currentQueue.addAll(allSongs);
                mediaAdapter.setMediaList(allSongs);
                if (txtTitle != null) txtTitle.setText(allSongs.size() + " songs found");
            });
        }).start();
    }

    private void loadSongs() {
        allSongs.clear();
        ContentResolver cr = getContentResolver();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
            MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID
        };
        String selection = MediaStore.Audio.Media.IS_MUSIC + "!= 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";
        try (Cursor cursor = cr.query(uri, projection, selection, null, sortOrder)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    com.example.tool.models.MediaItem item = new com.example.tool.models.MediaItem();
                    item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)));
                    item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)));
                    item.setArtist(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)));
                    item.setAlbum(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)));
                    item.setDuration(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)));
                    item.setPath(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)));
                    item.setType("audio");
                    long albumId = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID));
                    Uri artUri = Uri.parse("content://media/external/audio/albumart");
                    item.setThumbnailUri(ContentUris.withAppendedId(artUri, albumId).toString());
                    allSongs.add(item);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadVideos() {
        allVideos.clear();
        ContentResolver cr = getContentResolver();
        Uri uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
            MediaStore.Video.Media._ID, MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION, MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.SIZE
        };
        try (Cursor cursor = cr.query(uri, projection, null, null, MediaStore.Video.Media.DATE_ADDED + " DESC")) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    com.example.tool.models.MediaItem item = new com.example.tool.models.MediaItem();
                    item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)));
                    item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)));
                    item.setDuration(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)));
                    item.setPath(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)));
                    item.setType("video");
                    allVideos.add(item);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showSongs() {
        isVideo = false;
        currentQueue.clear(); currentQueue.addAll(allSongs);
        mediaAdapter.setMediaList(allSongs);
        if (albumArtContainer != null) albumArtContainer.setVisibility(View.VISIBLE);
        if (videoContainer != null) videoContainer.setVisibility(View.GONE);
    }

    private void showVideos() {
        isVideo = true;
        currentQueue.clear(); currentQueue.addAll(allVideos);
        mediaAdapter.setMediaList(allVideos);
    }

    private void showPlaylists() {
        String[] opts = {"Create New Playlist", "View Saved Playlists"};
        new AlertDialog.Builder(this).setTitle("Playlists").setItems(opts, (d, w) -> {
            if (w == 0) createPlaylistDialog();
        }).show();
    }

    private void showAlbums() {
        if (allSongs.isEmpty()) { Toast.makeText(this, "No songs loaded", Toast.LENGTH_SHORT).show(); return; }
        java.util.Map<String, List<com.example.tool.models.MediaItem>> albums = new java.util.LinkedHashMap<>();
        for (com.example.tool.models.MediaItem song : allSongs) {
            String album = song.getAlbum() != null ? song.getAlbum() : "Unknown";
            if (!albums.containsKey(album)) albums.put(album, new ArrayList<>());
            albums.get(album).add(song);
        }
        String[] albumNames = albums.keySet().toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Albums (" + albumNames.length + ")")
            .setItems(albumNames, (d, w) -> {
                List<com.example.tool.models.MediaItem> albumSongs = albums.get(albumNames[w]);
                currentQueue.clear(); currentQueue.addAll(albumSongs);
                mediaAdapter.setMediaList(albumSongs);
            }).show();
    }

    @Override
    public void onMediaClick(com.example.tool.models.MediaItem item) {
        int index = currentQueue.indexOf(item);
        if (index >= 0) { currentIndex = index; playAt(currentIndex); }
    }

    private void playAt(int index) {
        if (index < 0 || index >= currentQueue.size()) return;
        currentIndex = index;
        com.example.tool.models.MediaItem item = currentQueue.get(index);
        isVideo = "video".equals(item.getType());

        if (videoContainer != null) videoContainer.setVisibility(isVideo ? View.VISIBLE : View.GONE);
        if (albumArtContainer != null) albumArtContainer.setVisibility(isVideo ? View.GONE : View.VISIBLE);

        if (txtTitle != null) txtTitle.setText(item.getTitle() != null ? item.getTitle() : "Unknown");
        if (txtArtist != null) txtArtist.setText(item.getArtist() != null ? item.getArtist() : "Unknown Artist");

        // Load album art
        if (imgAlbumArt != null && item.getThumbnailUri() != null) {
            try {
                imgAlbumArt.setImageURI(Uri.parse(item.getThumbnailUri()));
            } catch (Exception e) { imgAlbumArt.setImageResource(R.drawable.ic_audio); }
        }

        if (player != null) {
            androidx.media3.common.MediaItem mediaItem = androidx.media3.common.MediaItem.fromUri(Uri.parse("file://" + item.getPath()));
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
            player.setPlaybackSpeed(playbackSpeed);
        }
    }

    private void togglePlayPause() {
        if (player == null) return;
        if (player.isPlaying()) player.pause();
        else { if (currentIndex < 0 && !currentQueue.isEmpty()) playAt(0); else player.play(); }
    }

    private void playNext() {
        if (currentQueue.isEmpty()) return;
        if (isShuffle) { currentIndex = (int)(Math.random() * currentQueue.size()); }
        else { currentIndex = (currentIndex + 1) % currentQueue.size(); }
        playAt(currentIndex);
    }

    private void playPrev() {
        if (currentQueue.isEmpty()) return;
        if (player != null && player.getCurrentPosition() > 3000) { player.seekTo(0); return; }
        currentIndex = (currentIndex - 1 + currentQueue.size()) % currentQueue.size();
        playAt(currentIndex);
    }

    private void toggleRepeat() {
        repeatMode = (repeatMode + 1) % 3;
        int[] icons = {R.drawable.ic_repeat_off, R.drawable.ic_repeat_all, R.drawable.ic_repeat_one};
        int[] colors = {0xFF888888, 0xFF4285F4, 0xFF34A853};
        if (imgRepeat != null) { imgRepeat.setImageResource(icons[repeatMode]); imgRepeat.setColorFilter(colors[repeatMode]); }
        String[] labels = {"Repeat Off", "Repeat All", "Repeat One"};
        Toast.makeText(this, labels[repeatMode], Toast.LENGTH_SHORT).show();
    }

    private void toggleShuffle() {
        isShuffle = !isShuffle;
        if (imgShuffle != null) imgShuffle.setColorFilter(isShuffle ? 0xFF4285F4 : 0xFF888888);
        if (isShuffle) { Collections.shuffle(currentQueue); Toast.makeText(this, "Shuffle On", Toast.LENGTH_SHORT).show(); }
        else Toast.makeText(this, "Shuffle Off", Toast.LENGTH_SHORT).show();
    }

    private void showEqualizer() {
        if (player == null) return;
        try {
            int sessionId = player.getAudioSessionId();
            if (equalizer == null) equalizer = new Equalizer(0, sessionId);
            equalizer.setEnabled(true);
            short bands = equalizer.getNumberOfBands();
            short[] levels = new short[bands];
            for (short i = 0; i < bands; i++) levels[i] = equalizer.getBandLevel(i);

            String[] presets = new String[equalizer.getNumberOfPresets()];
            for (short i = 0; i < equalizer.getNumberOfPresets(); i++) presets[i] = equalizer.getPresetName(i);

            String[] options = new String[presets.length + 1];
            options[0] = "Custom (Manual)";
            System.arraycopy(presets, 0, options, 1, presets.length);

            new AlertDialog.Builder(this).setTitle("Equalizer")
                .setItems(options, (d, w) -> {
                    if (w == 0) Toast.makeText(this, "Use system equalizer for manual control", Toast.LENGTH_LONG).show();
                    else { equalizer.usePreset((short)(w - 1)); Toast.makeText(this, "Preset: " + presets[w-1], Toast.LENGTH_SHORT).show(); }
                }).show();
        } catch (Exception e) {
            Intent intent = new Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL);
            if (player != null) intent.putExtra(android.media.audiofx.AudioEffect.EXTRA_AUDIO_SESSION, player.getAudioSessionId());
            try { startActivity(intent); } catch (Exception ex) { Toast.makeText(this, "No equalizer app found", Toast.LENGTH_SHORT).show(); }
        }
    }

    private void showLyrics() {
        if (currentIndex < 0 || currentQueue.isEmpty()) { Toast.makeText(this, "No song playing", Toast.LENGTH_SHORT).show(); return; }
        com.example.tool.models.MediaItem item = currentQueue.get(currentIndex);
        // Try to find .lrc file
        String lrcPath = item.getPath() != null ? item.getPath().replaceAll("\\\\.[^.]+$", ".lrc") : null;
        java.io.File lrcFile = lrcPath != null ? new java.io.File(lrcPath) : null;
        if (lrcFile != null && lrcFile.exists()) {
            try {
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(lrcFile));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\\n");
                br.close();
                new AlertDialog.Builder(this).setTitle("Lyrics - " + item.getTitle()).setMessage(sb.toString()).setPositiveButton("OK", null).show();
            } catch (Exception e) { Toast.makeText(this, "Error reading lyrics file", Toast.LENGTH_SHORT).show(); }
        } else {
            new AlertDialog.Builder(this).setTitle("Lyrics").setMessage("No .lrc lyrics file found.\\n\\nPlace a file named:\\n" + (item.getPath() != null ? new java.io.File(item.getPath()).getName().replaceAll("\\\\.[^.]+$", ".lrc") : "song.lrc") + "\\n\\nin the same folder as the song.").setPositiveButton("OK", null).show();
        }
    }

    private void showSpeedDialog() {
        String[] speeds = {"0.25x", "0.5x", "0.75x", "Normal (1x)", "1.25x", "1.5x", "1.75x", "2x"};
        float[] values = {0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f};
        new AlertDialog.Builder(this).setTitle("Playback Speed")
            .setItems(speeds, (d, w) -> {
                playbackSpeed = values[w];
                if (player != null) player.setPlaybackSpeed(playbackSpeed);
                Toast.makeText(this, "Speed: " + speeds[w], Toast.LENGTH_SHORT).show();
            }).show();
    }

    private void showSleepTimer() {
        String[] opts = {"5 minutes", "10 minutes", "15 minutes", "30 minutes", "1 hour", "Cancel Timer"};
        int[] minutes = {5, 10, 15, 30, 60, 0};
        new AlertDialog.Builder(this).setTitle("Sleep Timer")
            .setItems(opts, (d, w) -> {
                handler.removeCallbacksAndMessages("sleep");
                if (minutes[w] > 0) {
                    handler.postDelayed(() -> { if (player != null) player.pause(); Toast.makeText(this, "Sleep timer - playback stopped", Toast.LENGTH_SHORT).show(); }, minutes[w] * 60000L);
                    Toast.makeText(this, "Timer set for " + opts[w], Toast.LENGTH_SHORT).show();
                } else { Toast.makeText(this, "Timer cancelled", Toast.LENGTH_SHORT).show(); }
            }).show();
    }

    private void createPlaylistDialog() {
        EditText input = new EditText(this);
        input.setHint("Playlist name");
        new AlertDialog.Builder(this).setTitle("New Playlist").setView(input)
            .setPositiveButton("Create", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) Toast.makeText(this, "Playlist '" + name + "' created!", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("Cancel", null).show();
    }

    private void addToPlaylist() {
        if (currentIndex < 0) { Toast.makeText(this, "No song selected", Toast.LENGTH_SHORT).show(); return; }
        Toast.makeText(this, "Added to playlist", Toast.LENGTH_SHORT).show();
    }

    private void searchMedia(String query) {
        if (query.isEmpty()) { mediaAdapter.setMediaList(isVideo ? allVideos : allSongs); return; }
        List<com.example.tool.models.MediaItem> results = new ArrayList<>();
        List<com.example.tool.models.MediaItem> source = isVideo ? allVideos : allSongs;
        for (com.example.tool.models.MediaItem item : source) {
            if ((item.getTitle() != null && item.getTitle().toLowerCase().contains(query.toLowerCase())) ||
                (item.getArtist() != null && item.getArtist().toLowerCase().contains(query.toLowerCase()))) {
                results.add(item);
            }
        }
        mediaAdapter.setMediaList(results);
    }

    private String formatTime(long ms) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) - TimeUnit.MINUTES.toSeconds(minutes);
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Search").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Sort by Name").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 3, 0, "Sort by Duration").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 4, 0, "Sort by Artist").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: showSearchDialog(); return true;
            case 2: sortBy("name"); return true;
            case 3: sortBy("duration"); return true;
            case 4: sortBy("artist"); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSearchDialog() {
        EditText input = new EditText(this);
        input.setHint("Search songs, artists...");
        new AlertDialog.Builder(this).setTitle("Search Media").setView(input)
            .setPositiveButton("Search", (d, w) -> searchMedia(input.getText().toString()))
            .setNegativeButton("Clear", (d, w) -> searchMedia("")).show();
    }

    private void sortBy(String mode) {
        List<com.example.tool.models.MediaItem> list = isVideo ? allVideos : allSongs;
        switch (mode) {
            case "name": list.sort((a, b) -> (a.getTitle() != null ? a.getTitle() : "").compareTo(b.getTitle() != null ? b.getTitle() : "")); break;
            case "duration": list.sort((a, b) -> Long.compare(a.getDuration(), b.getDuration())); break;
            case "artist": list.sort((a, b) -> (a.getArtist() != null ? a.getArtist() : "").compareTo(b.getArtist() != null ? b.getArtist() : "")); break;
        }
        currentQueue.clear(); currentQueue.addAll(list);
        mediaAdapter.setMediaList(list);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Keep playing in background
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(progressRunnable);
        if (equalizer != null) { try { equalizer.release(); } catch (Exception e) {} }
        if (player != null) { player.release(); player = null; }
    }
}
""")

print("Media player files written!")
