package com.example.tool.tools.health;

import android.content.Context;

public class HealthIntegration {

    private final Context context;

    public HealthIntegration(Context context) {
        this.context = context;
    }

    public int getTodaySteps() {
        return 0;
    }

    public float getTodayCalories() {
        return 0f;
    }

    public float getTodayDistance() {
        return 0f;
    }

    public boolean isConnected() {
        return false;
    }

    public void connect(ConnectionCallback callback) {
        callback.onFailure("Google Fit not configured");
    }

    public interface ConnectionCallback {
        void onSuccess();
        void onFailure(String error);
    }
}









