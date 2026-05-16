package com.example.tool.tools.mediaplayer;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class SubtitleManager {

    private final Context context;
    private List<SubtitleItem> subtitles = new ArrayList<>();
    private long offsetMs = 0;

    public SubtitleManager(Context context) {
        this.context = context;
    }

    public boolean loadSubtitleFile(String filePath) {
        subtitles.clear();
        try {
            File file = new File(filePath);
            if (!file.exists()) return false;
            String ext = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
            if (ext.equals("srt")) return parseSRT(file);
            if (ext.equals("vtt")) return parseVTT(file);
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean parseSRT(File file) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try { Integer.parseInt(line); } catch (NumberFormatException e) { continue; }
            String timeLine = reader.readLine();
            if (timeLine == null) break;
            String[] times = timeLine.split(" --> ");
            if (times.length != 2) continue;
            long start = parseSRTTime(times[0].trim());
            long end = parseSRTTime(times[1].trim());
            StringBuilder text = new StringBuilder();
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                if (text.length() > 0) text.append("\n");
                text.append(line.trim());
            }
            subtitles.add(new SubtitleItem(start, end, text.toString()));
        }
        reader.close();
        return !subtitles.isEmpty();
    }

    private boolean parseVTT(File file) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.contains("-->")) continue;
            String[] times = line.split(" --> ");
            if (times.length != 2) continue;
            long start = parseVTTTime(times[0].trim());
            long end = parseVTTTime(times[1].trim());
            StringBuilder text = new StringBuilder();
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                if (text.length() > 0) text.append("\n");
                text.append(line.trim());
            }
            subtitles.add(new SubtitleItem(start, end, text.toString()));
        }
        reader.close();
        return !subtitles.isEmpty();
    }

    private long parseSRTTime(String time) {
        String[] parts = time.replace(',', '.').split("[:.]");
        return Long.parseLong(parts[0]) * 3600000
            + Long.parseLong(parts[1]) * 60000
            + Long.parseLong(parts[2]) * 1000
            + Long.parseLong(parts[3]);
    }

    private long parseVTTTime(String time) {
        String[] parts = time.replace('.', ':').split(":");
        if (parts.length == 4)
            return Long.parseLong(parts[0]) * 3600000
                + Long.parseLong(parts[1]) * 60000
                + Long.parseLong(parts[2]) * 1000
                + Long.parseLong(parts[3]);
        return Long.parseLong(parts[0]) * 60000
            + Long.parseLong(parts[1]) * 1000
            + Long.parseLong(parts[2]);
    }

    public String getSubtitleAt(long positionMs) {
        long adjusted = positionMs + offsetMs;
        for (SubtitleItem item : subtitles) {
            if (adjusted >= item.startMs && adjusted <= item.endMs) return item.text;
        }
        return null;
    }

    public void setOffset(long offsetMs) { this.offsetMs = offsetMs; }
    public long getOffset() { return offsetMs; }
    public List<SubtitleItem> getSubtitles() { return subtitles; }
    public void clear() { subtitles.clear(); }

    public static class SubtitleItem {
        public long startMs, endMs;
        public String text;
        public SubtitleItem(long startMs, long endMs, String text) {
            this.startMs = startMs; this.endMs = endMs; this.text = text;
        }
    }
}



