package com.example.tool.ui.themes;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.multitool.R;
import com.example.tool.utils.AppConfig;

public class ThemeHelper {
    
    public static void applyTheme(Activity activity) {
        AppConfig appConfig = AppConfig.getInstance();
        String theme = appConfig.getTheme();
        
        switch (theme) {
            case AppConfig.THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                activity.setTheme(R.style.Theme_MultiTool);
                break;
                
            case AppConfig.THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                activity.setTheme(R.style.Theme_MultiTool_Dark);
                break;
                
            case AppConfig.THEME_AUTO:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                if (isNightMode(activity)) {
                    activity.setTheme(R.style.Theme_MultiTool_Dark);
                } else {
                    activity.setTheme(R.style.Theme_MultiTool);
                }
                break;
        }
    }
    
    public static boolean isNightMode(Context context) {
        int nightModeFlags = context.getResources().getConfiguration().uiMode &
                Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }
    
    public static void setNightMode(boolean nightMode) {
        if (nightMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
    
    public static int getPrimaryColor(Context context) {
        if (isNightMode(context)) {
            return context.getColor(R.color.primary_dark);
        } else {
            return context.getColor(R.color.primary);
        }
    }
    
    public static int getBackgroundColor(Context context) {
        if (isNightMode(context)) {
            return context.getColor(R.color.black);
        } else {
            return context.getColor(R.color.background);
        }
    }
    
    public static int getSurfaceColor(Context context) {
        if (isNightMode(context)) {
            return context.getColor(R.color.dark_surface);
        } else {
            return context.getColor(R.color.surface);
        }
    }
    
    public static int getTextColorPrimary(Context context) {
        if (isNightMode(context)) {
            return context.getColor(R.color.white);
        } else {
            return context.getColor(R.color.text_primary);
        }
    }
    
    public static int getTextColorSecondary(Context context) {
        if (isNightMode(context)) {
            return context.getColor(R.color.dark_text_secondary);
        } else {
            return context.getColor(R.color.text_secondary);
        }
    }
}








