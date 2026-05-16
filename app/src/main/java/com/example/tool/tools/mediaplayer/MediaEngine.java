package com.example.tool.tools.mediaplayer;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import androidx.media3.exoplayer.ExoPlayer;
import com.example.tool.models.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.ui.PlayerView;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MediaEngine {
    
    public static final int REPEAT_OFF = 0;
    public static final int REPEAT_ONE = 1;
    public static final int REPEAT_ALL = 2;
    
    private Context context;
    private ExoPlayer exoPlayer;
    private PlayerView playerView;
    private List<MediaItem> playlist;
    private int currentPosition = 0;
    private int repeatMode = REPEAT_OFF;
    private boolean isShuffle = false;
    private List<MediaItem> originalPlaylist;
    private Handler progressHandler;
    
    public MediaEngine(Context context, PlayerView playerView) {
        this.context = context;
        this.playerView = playerView;
        this.playlist = new ArrayList<>();
        this.progressHandler = new Handler();
        
        initializePlayer();
    }
    
    private void initializePlayer() {
        exoPlayer = new ExoPlayer.Builder(context).build();
        playerView.setPlayer(exoPlayer);
        
        // Setup player listeners
        exoPlayer.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_ENDED) {
                    playNext();
                }
            }
            
            @Override
            public void onPlayerError(PlaybackException error) {
                error.printStackTrace();
            }
        });
    }
    
    public void play(MediaItem mediaItem) {
        if (mediaItem != null) {
            Uri mediaUri = Uri.parse(mediaItem.getPath());
            androidx.media3.common.MediaItem exoItem = androidx.media3.common.MediaItem.fromUri(mediaUri);
            
            exoPlayer.setMediaItem(exoItem);
            exoPlayer.prepare();
            exoPlayer.play();
            
            // Update current position in playlist
            currentPosition = findMediaItemPosition(mediaItem);
        }
    }
    
    public void play(List<MediaItem> playlist, int position) {
        this.playlist = playlist;
        this.currentPosition = position;
        
        if (position >= 0 && position < playlist.size()) {
            play(playlist.get(position));
        }
    }
    
    public void pause() {
        exoPlayer.pause();
    }
    
    public void play() {
        exoPlayer.play();
    }
    
    public void stop() {
        exoPlayer.stop();
    }
    
    public void playNext() {
        if (playlist.isEmpty()) return;
        
        if (repeatMode == REPEAT_ONE) {
            // Repeat current song
            play(playlist.get(currentPosition));
        } else {
            // Move to next song
            currentPosition++;
            
            if (currentPosition >= playlist.size()) {
                if (repeatMode == REPEAT_ALL) {
                    currentPosition = 0; // Loop back to start
                } else {
                    currentPosition = playlist.size() - 1; // Stay at last song
                    return;
                }
            }
            
            play(playlist.get(currentPosition));
        }
    }
    
    public void playPrevious() {
        if (playlist.isEmpty()) return;
        
        currentPosition--;
        if (currentPosition < 0) {
            if (repeatMode == REPEAT_ALL) {
                currentPosition = playlist.size() - 1; // Loop to end
            } else {
                currentPosition = 0; // Stay at first song
                return;
            }
        }
        
        play(playlist.get(currentPosition));
    }
    
    public void seekTo(long position) {
        exoPlayer.seekTo(position);
    }
    
    public boolean isPlaying() {
        return exoPlayer.isPlaying();
    }
    
    public long getCurrentPosition() {
        return exoPlayer.getCurrentPosition();
    }
    
    public long getDuration() {
        return exoPlayer.getDuration();
    }
    
    public int toggleRepeat() {
        repeatMode = (repeatMode + 1) % 3; // Cycle through 0, 1, 2
        return repeatMode;
    }
    
    public boolean toggleShuffle() {
        isShuffle = !isShuffle;
        
        if (isShuffle) {
            // Save original playlist
            originalPlaylist = new ArrayList<>(playlist);
            
            // Shuffle playlist
            Collections.shuffle(playlist, new Random());
            
            // Find current song in shuffled list
            MediaItem current = originalPlaylist.get(currentPosition);
            int newPosition = findMediaItemPosition(current);
            if (newPosition != -1) {
                currentPosition = newPosition;
            }
        } else {
            // Restore original playlist
            if (originalPlaylist != null) {
                MediaItem current = playlist.get(currentPosition);
                playlist = originalPlaylist;
                
                // Find current song in original list
                currentPosition = findMediaItemPosition(current);
            }
        }
        
        return isShuffle;
    }
    
    public List<MediaItem> scanAudioFiles() {
        List<MediaItem> audioFiles = new ArrayList<>();
        
        ContentResolver contentResolver = context.getContentResolver();
        Uri audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        
        String[] projection = {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.MIME_TYPE
        };
        
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";
        
        Cursor cursor = contentResolver.query(audioUri, projection, selection, null, sortOrder);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                com.example.tool.models.MediaItem mediaItem = new com.example.tool.models.MediaItem();
                mediaItem.setId(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)));
                mediaItem.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)));
                mediaItem.setArtist(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)));
                mediaItem.setAlbum(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)));
                mediaItem.setDuration(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)));
                mediaItem.setPath(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)));
                mediaItem.setMimeType(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)));
                mediaItem.setType("audio");
                
                audioFiles.add(mediaItem);
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        // Set as playlist
        playlist = audioFiles;
        
        return audioFiles;
    }
    
    public List<MediaItem> scanVideoFiles() {
        List<MediaItem> videoFiles = new ArrayList<>();
        
        ContentResolver contentResolver = context.getContentResolver();
        Uri videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        
        String[] projection = {
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.RESOLUTION
        };
        
        String sortOrder = MediaStore.Video.Media.TITLE + " ASC";
        
        Cursor cursor = contentResolver.query(videoUri, projection, null, null, sortOrder);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                com.example.tool.models.MediaItem mediaItem = new com.example.tool.models.MediaItem();
                mediaItem.setId(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)));
                mediaItem.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)));
                mediaItem.setDuration(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)));
                mediaItem.setPath(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)));
                mediaItem.setMimeType(cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)));
                mediaItem.setType("video");
                
                videoFiles.add(mediaItem);
            } while (cursor.moveToNext());
            
            cursor.close();
        }
        
        // Set as playlist
        playlist = videoFiles;
        
        return videoFiles;
    }
    
    public MediaItem getCurrentMedia() {
        if (currentPosition >= 0 && currentPosition < playlist.size()) {
            return playlist.get(currentPosition);
        }
        return null;
    }
    
    private int findMediaItemPosition(MediaItem mediaItem) {
        for (int i = 0; i < playlist.size(); i++) {
            if (playlist.get(i).getPath().equals(mediaItem.getPath())) {
                return i;
            }
        }
        return -1;
    }
    
    public void release() {
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        
        if (progressHandler != null) {
            progressHandler.removeCallbacksAndMessages(null);
        }
    }
}



















