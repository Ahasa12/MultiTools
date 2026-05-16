package com.example.tool.utils;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.MediaStore;
import java.io.File;
import java.util.concurrent.TimeUnit;

public class AudioVideoUtils {
    
    public static Bitmap getVideoThumbnail(Context context, String videoPath) {
        return android.media.ThumbnailUtils.createVideoThumbnail(videoPath,
            android.media.ThumbnailUtils.OPTIONS_RECYCLE_INPUT);
    }
    
    public static Bitmap getAudioAlbumArt(Context context, String audioPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(audioPath);
            byte[] art = retriever.getEmbeddedPicture();
            if (art != null) {
                return android.graphics.BitmapFactory.decodeByteArray(art, 0, art.length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try{retriever.release();}catch(Exception _e){}
        }
        return null;
    }
    
    public static String getVideoDuration(Context context, String videoPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(videoPath);
            String duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (duration != null) {
                long millis = Long.parseLong(duration);
                return formatDuration(millis);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try{retriever.release();}catch(Exception _e){}
        }
        return "00:00";
    }
    
    public static String getAudioDuration(Context context, String audioPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(audioPath);
            String duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (duration != null) {
                long millis = Long.parseLong(duration);
                return formatDuration(millis);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try{retriever.release();}catch(Exception _e){}
        }
        return "00:00";
    }
    
    public static String formatDuration(long millis) {
        long seconds = millis / 1000;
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
    
    public static boolean isAudioFile(String path) {
        String ext = getFileExtension(path).toLowerCase();
        return ext.equals("mp3") || ext.equals("wav") || ext.equals("flac") ||
               ext.equals("aac") || ext.equals("m4a") || ext.equals("ogg");
    }
    
    public static boolean isVideoFile(String path) {
        String ext = getFileExtension(path).toLowerCase();
        return ext.equals("mp4") || ext.equals("avi") || ext.equals("mkv") ||
               ext.equals("mov") || ext.equals("wmv") || ext.equals("flv");
    }
    
    private static String getFileExtension(String path) {
        int lastDot = path.lastIndexOf('.');
        if (lastDot > 0 && lastDot < path.length() - 1) {
            return path.substring(lastDot + 1);
        }
        return "";
    }
}









