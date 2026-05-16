package com.example.tool.tools.translator;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class TranslationEngine {

    private final Context context;
    private String sourceLanguage = "en";
    private String targetLanguage = "es";

    public TranslationEngine(Context context) {
        this.context = context;
    }

    public void translate(String text, TranslationCallback callback) {
        new Thread(() -> {
            try {
                String urlStr = String.format(
                    "https://translate.googleapis.com/translate_a/single?" +
                    "client=gtx&sl=%s&tl=%s&dt=t&q=%s",
                    sourceLanguage, targetLanguage,
                    java.net.URLEncoder.encode(text, "UTF-8"));

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                String response = sb.toString();
                String translated = parseTranslation(response);
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onSuccess(translated));

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() ->
                    callback.onError(e.getMessage()));
            }
        }).start();
    }

    private String parseTranslation(String response) {
        try {
            int start = response.indexOf("\"") + 1;
            int end = response.indexOf("\"", start);
            if (start > 0 && end > start) return response.substring(start, end);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    public void setSourceLanguage(String lang) { this.sourceLanguage = lang; }
    public void setTargetLanguage(String lang) { this.targetLanguage = lang; }
    public String getSourceLanguage() { return sourceLanguage; }
    public String getTargetLanguage() { return targetLanguage; }
    public void close() {}
    public void release() {}
    public String translateText(String text, String from, String to) { return text; }
    public void speakText(String text, String lang) {}

    public interface TranslationCallback {
        void onSuccess(String translatedText);
        void onError(String error);
    }
}

