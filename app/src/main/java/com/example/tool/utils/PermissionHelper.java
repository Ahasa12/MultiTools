package com.example.tool.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class PermissionHelper {
    
    public static final int REQUEST_CODE_ALL_PERMISSIONS = 100;
    
    // Permission groups
    public static final String[] STORAGE_PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };
    
    public static final String[] CAMERA_PERMISSIONS = {
            Manifest.permission.CAMERA
    };
    
    public static final String[] LOCATION_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };
    
    public static final String[] AUDIO_PERMISSIONS = {
            Manifest.permission.RECORD_AUDIO
    };
    
    public static final String[] CONTACTS_PERMISSIONS = {
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS
    };
    
    // Check if all permissions in array are granted
    public static boolean hasPermissions(Context context, String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission) 
                != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
    
    // Request permissions if not granted
    public static void requestPermissions(Activity activity, String[] permissions, int requestCode) {
        List<String> permissionsToRequest = new ArrayList<>();
        
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(activity, permission) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }
        
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(
                activity, 
                permissionsToRequest.toArray(new String[0]), 
                requestCode
            );
        }
    }
    
    // Handle permission result
    public static boolean handlePermissionResult(int requestCode, String[] permissions, 
                                                int[] grantResults) {
        if (grantResults.length > 0) {
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    // Check and request storage permissions (for Android 10 and below)
    public static boolean checkAndRequestStoragePermission(Activity activity) {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (!hasPermissions(activity, STORAGE_PERMISSIONS)) {
                requestPermissions(activity, STORAGE_PERMISSIONS, REQUEST_CODE_ALL_PERMISSIONS);
                return false;
            }
        }
        return true;
    }
    
    // Check and request camera permission
    public static boolean checkAndRequestCameraPermission(Activity activity) {
        if (!hasPermissions(activity, CAMERA_PERMISSIONS)) {
            requestPermissions(activity, CAMERA_PERMISSIONS, REQUEST_CODE_ALL_PERMISSIONS);
            return false;
        }
        return true;
    }
    
    // Check and request location permission
    public static boolean checkAndRequestLocationPermission(Activity activity) {
        if (!hasPermissions(activity, LOCATION_PERMISSIONS)) {
            requestPermissions(activity, LOCATION_PERMISSIONS, REQUEST_CODE_ALL_PERMISSIONS);
            return false;
        }
        return true;
    }
    
    // Check and request audio permission
    public static boolean checkAndRequestAudioPermission(Activity activity) {
        if (!hasPermissions(activity, AUDIO_PERMISSIONS)) {
            requestPermissions(activity, AUDIO_PERMISSIONS, REQUEST_CODE_ALL_PERMISSIONS);
            return false;
        }
        return true;
    }
    
    // Show rationale if needed
    public static boolean shouldShowRequestPermissionRationale(Activity activity, String[] permissions) {
        for (String permission : permissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) {
                return true;
            }
        }
        return false;
    }
}








