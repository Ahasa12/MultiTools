package com.example.tool.tools.translator;

import android.content.Context;
import java.util.Arrays;
import java.util.List;

public class OfflineLanguageManager {

    private final Context context;

    public OfflineLanguageManager(Context context) {
        this.context = context;
    }

    public List<String> getAvailableLanguages() {
        return Arrays.asList("en", "es", "fr", "de", "it", "pt",
            "ru", "zh", "ja", "ko", "ar", "hi");
    }

    public List<String> getDownloadedLanguages() {
        return Arrays.asList("en");
    }

    public void downloadLanguage(String languageCode, DownloadCallback callback) {
        callback.onError("Offline translation requires ML Kit configuration");
    }

    public void deleteLanguage(String languageCode) {}

    public List<String> getSupportedLanguages() { return Arrays.asList("English","Spanish","French","German","Chinese","Japanese"); }
    public List<String> getSupportedLanguageCodes() { return getAvailableLanguages(); }
    public boolean isLanguageDownloaded(String languageCode) {
        return "en".equals(languageCode);
    }

    public interface DownloadCallback {
        void onProgress(int percent);
        void onComplete();
        void onError(String error);
    }
}

