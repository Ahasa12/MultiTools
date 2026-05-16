package com.example.tool.tools.notes;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebClipperHelper {

    private final Context context;

    public WebClipperHelper(Context context) {
        this.context = context;
    }

    public void clipWebPage(String url, ClipCallback callback) {
        new Thread(() -> {
            try {
                String html = fetchHtml(url);
                String title = extractTitle(html);
                String content = extractText(html);
                List<String> images = extractImages(html, url);
                ClippedContent clipped = new ClippedContent(title, content, url, images);
                new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(clipped));
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onError(e.getMessage()));
            }
        }).start();
    }

    private String fetchHtml(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line).append("\n");
        reader.close();
        return sb.toString();
    }

    private String extractTitle(String html) {
        Pattern p = Pattern.compile("<title[^>]*>(.*?)</title>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(html);
        return m.find() ? m.group(1).trim() : "Untitled";
    }

    private String extractText(String html) {
        String noScripts = html.replaceAll("(?s)<script[^>]*>.*?</script>", "");
        String noStyles = noScripts.replaceAll("(?s)<style[^>]*>.*?</style>", "");
        String noTags = noStyles.replaceAll("<[^>]+>", " ");
        return noTags.replaceAll("\\s+", " ").trim();
    }

    private List<String> extractImages(String html, String baseUrl) {
        List<String> images = new ArrayList<>();
        Pattern p = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(html);
        while (m.find()) {
            String src = m.group(1);
            if (src != null && !src.isEmpty()) {
                if (!src.startsWith("http")) src = baseUrl + src;
                images.add(src);
            }
        }
        return images;
    }

    public static class ClippedContent {
        public String title, content, url;
        public List<String> images;
        public ClippedContent(String title, String content, String url, List<String> images) {
            this.title = title; this.content = content;
            this.url = url; this.images = images;
        }
    }

    public interface ClipCallback {
        void onSuccess(ClippedContent content);
        void onError(String error);
    }
}



