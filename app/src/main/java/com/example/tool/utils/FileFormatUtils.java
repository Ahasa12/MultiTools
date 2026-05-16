package com.example.tool.utils;

import android.webkit.MimeTypeMap;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class FileFormatUtils {
    
    private static final Map<String, String> MIME_TYPE_MAP = new HashMap<>();
    private static final Map<String, String> FILE_ICON_MAP = new HashMap<>();
    
    static {
        // Initialize MIME type mappings
        MIME_TYPE_MAP.put("jpg", "image/jpeg");
        MIME_TYPE_MAP.put("jpeg", "image/jpeg");
        MIME_TYPE_MAP.put("png", "image/png");
        MIME_TYPE_MAP.put("gif", "image/gif");
        MIME_TYPE_MAP.put("bmp", "image/bmp");
        MIME_TYPE_MAP.put("webp", "image/webp");
        MIME_TYPE_MAP.put("mp4", "video/mp4");
        MIME_TYPE_MAP.put("avi", "video/x-msvideo");
        MIME_TYPE_MAP.put("mkv", "video/x-matroska");
        MIME_TYPE_MAP.put("mov", "video/quicktime");
        MIME_TYPE_MAP.put("wmv", "video/x-ms-wmv");
        MIME_TYPE_MAP.put("mp3", "audio/mpeg");
        MIME_TYPE_MAP.put("wav", "audio/wav");
        MIME_TYPE_MAP.put("flac", "audio/flac");
        MIME_TYPE_MAP.put("aac", "audio/aac");
        MIME_TYPE_MAP.put("m4a", "audio/mp4");
        MIME_TYPE_MAP.put("pdf", "application/pdf");
        MIME_TYPE_MAP.put("doc", "application/msword");
        MIME_TYPE_MAP.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        MIME_TYPE_MAP.put("xls", "application/vnd.ms-excel");
        MIME_TYPE_MAP.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        MIME_TYPE_MAP.put("ppt", "application/vnd.ms-powerpoint");
        MIME_TYPE_MAP.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        MIME_TYPE_MAP.put("txt", "text/plain");
        MIME_TYPE_MAP.put("rtf", "application/rtf");
        MIME_TYPE_MAP.put("html", "text/html");
        MIME_TYPE_MAP.put("htm", "text/html");
        MIME_TYPE_MAP.put("zip", "application/zip");
        MIME_TYPE_MAP.put("rar", "application/x-rar-compressed");
        MIME_TYPE_MAP.put("7z", "application/x-7z-compressed");
        MIME_TYPE_MAP.put("tar", "application/x-tar");
        MIME_TYPE_MAP.put("gz", "application/gzip");
        
        // Initialize icon mappings
        FILE_ICON_MAP.put("image", "ic_image");
        FILE_ICON_MAP.put("video", "ic_video");
        FILE_ICON_MAP.put("audio", "ic_audio");
        FILE_ICON_MAP.put("pdf", "ic_pdf");
        FILE_ICON_MAP.put("word", "ic_word");
        FILE_ICON_MAP.put("excel", "ic_excel");
        FILE_ICON_MAP.put("powerpoint", "ic_powerpoint");
        FILE_ICON_MAP.put("text", "ic_text");
        FILE_ICON_MAP.put("archive", "ic_archive");
        FILE_ICON_MAP.put("folder", "ic_folder");
        FILE_ICON_MAP.put("file", "ic_file");
    }
    
    public static String getMimeType(String filePath) {
        String extension = getFileExtension(filePath);
        
        if (extension == null || extension.isEmpty()) {
            return "application/octet-stream";
        }
        
        String mimeType = MIME_TYPE_MAP.get(extension.toLowerCase());
        if (mimeType != null) {
            return mimeType;
        }
        
        // Fallback to Android's MimeTypeMap
        mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
        return mimeType != null ? mimeType : "application/octet-stream";
    }
    
    public static String getFileExtension(String filePath) {
        if (filePath == null) {
            return null;
        }
        
        int lastDotIndex = filePath.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filePath.length() - 1) {
            return filePath.substring(lastDotIndex + 1);
        }
        return null;
    }
    
    public static String getFileIcon(String filePath, boolean isDirectory) {
        if (isDirectory) {
            return FILE_ICON_MAP.get("folder");
        }
        
        String extension = getFileExtension(filePath);
        if (extension == null) {
            return FILE_ICON_MAP.get("file");
        }
        
        String iconKey = getFileType(extension);
        return FILE_ICON_MAP.getOrDefault(iconKey, FILE_ICON_MAP.get("file"));
    }
    
    public static String getFileType(String extension) {
        if (extension == null) {
            return "file";
        }
        
        String ext = extension.toLowerCase();
        
        if (ext.matches("jpg|jpeg|png|gif|bmp|webp")) {
            return "image";
        } else if (ext.matches("mp4|avi|mkv|mov|wmv|flv|3gp|mpeg|mpg")) {
            return "video";
        } else if (ext.matches("mp3|wav|flac|aac|m4a|ogg|wma")) {
            return "audio";
        } else if (ext.equals("pdf")) {
            return "pdf";
        } else if (ext.matches("doc|docx")) {
            return "word";
        } else if (ext.matches("xls|xlsx")) {
            return "excel";
        } else if (ext.matches("ppt|pptx")) {
            return "powerpoint";
        } else if (ext.matches("txt|rtf|md|xml|json|java|kt")) {
            return "text";
        } else if (ext.matches("zip|rar|7z|tar|gz|bz2")) {
            return "archive";
        } else if (ext.matches("apk")) {
            return "apk";
        } else {
            return "file";
        }
    }
    
    public static boolean isImageFile(String filePath) {
        String extension = getFileExtension(filePath);
        if (extension == null) return false;
        
        String ext = extension.toLowerCase();
        return ext.matches("jpg|jpeg|png|gif|bmp|webp");
    }
    
    public static boolean isVideoFile(String filePath) {
        String extension = getFileExtension(filePath);
        if (extension == null) return false;
        
        String ext = extension.toLowerCase();
        return ext.matches("mp4|avi|mkv|mov|wmv|flv|3gp|mpeg|mpg");
    }
    
    public static boolean isAudioFile(String filePath) {
        String extension = getFileExtension(filePath);
        if (extension == null) return false;
        
        String ext = extension.toLowerCase();
        return ext.matches("mp3|wav|flac|aac|m4a|ogg|wma");
    }
    
    public static boolean isDocumentFile(String filePath) {
        String extension = getFileExtension(filePath);
        if (extension == null) return false;
        
        String ext = extension.toLowerCase();
        return ext.matches("pdf|doc|docx|xls|xlsx|ppt|pptx|txt|rtf|md");
    }
    
    public static boolean isArchiveFile(String filePath) {
        String extension = getFileExtension(filePath);
        if (extension == null) return false;
        
        String ext = extension.toLowerCase();
        return ext.matches("zip|rar|7z|tar|gz|bz2");
    }
    
    public static String getHumanReadableSize(long size) {
        if (size <= 0) return "0 B";
        
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        
        return String.format("%.1f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }
    
    public static String getFileCategory(File file) {
        if (file.isDirectory()) {
            return "Folder";
        }
        
        String extension = getFileExtension(file.getAbsolutePath());
        if (extension == null) {
            return "Unknown";
        }
        
        String ext = extension.toLowerCase();
        
        if (ext.matches("jpg|jpeg|png|gif|bmp|webp")) {
            return "Images";
        } else if (ext.matches("mp4|avi|mkv|mov|wmv|flv|3gp|mpeg|mpg")) {
            return "Videos";
        } else if (ext.matches("mp3|wav|flac|aac|m4a|ogg|wma")) {
            return "Audio";
        } else if (ext.matches("pdf")) {
            return "PDF";
        } else if (ext.matches("doc|docx")) {
            return "Word";
        } else if (ext.matches("xls|xlsx")) {
            return "Excel";
        } else if (ext.matches("ppt|pptx")) {
            return "PowerPoint";
        } else if (ext.matches("txt|rtf|md|xml|json|java|kt")) {
            return "Text";
        } else if (ext.matches("zip|rar|7z|tar|gz|bz2")) {
            return "Archives";
        } else if (ext.matches("apk")) {
            return "APK";
        } else {
            return "Other";
        }
    }
}








