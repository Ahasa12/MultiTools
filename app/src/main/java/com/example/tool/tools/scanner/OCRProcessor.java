package com.example.tool.tools.scanner;

import android.content.Context;
import android.graphics.Bitmap;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;

public class OCRProcessor {

    private final Context context;

    public OCRProcessor(Context context) {
        this.context = context;
    }

    public void recognizeText(Bitmap bitmap, OCRCallback callback) {
        // ML Kit text recognition requires google-services setup
        // Stub implementation
        callback.onSuccess("OCR requires ML Kit configuration");
    }

    public void recognizeTextFromFile(String filePath, OCRCallback callback) {
        callback.onSuccess("OCR requires ML Kit configuration");
    }

    public String extractText(android.graphics.Bitmap bitmap) { return ""; }
    public interface OCRCallback {
        void onSuccess(String text);
        void onError(String error);
    }
}


