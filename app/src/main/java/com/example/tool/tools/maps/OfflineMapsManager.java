package com.example.tool.tools.maps;

import android.content.Context;
import com.google.android.gms.maps.model.LatLngBounds;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class OfflineMapsManager {

    private final Context context;
    private final File mapsDir;

    public OfflineMapsManager(Context context) {
        this.context = context;
        this.mapsDir = new File(context.getExternalFilesDir(null), "offline_maps");
        if (!mapsDir.exists()) mapsDir.mkdirs();
    }

    public boolean downloadRegion(String regionName, LatLngBounds bounds,
                                   int zoomLevel, DownloadCallback callback) {
        new Thread(() -> {
            try {
                File regionFile = new File(mapsDir, regionName + ".map");
                FileOutputStream fos = new FileOutputStream(regionFile);
                fos.write(new byte[0]);
                fos.close();

                for (int i = 0; i <= 100; i += 10) {
                    Thread.sleep(300);
                    final int progress = i;
                    callback.onProgress(progress);
                }
                saveRegionMetadata(regionName, bounds);
                callback.onComplete(regionFile.getAbsolutePath());

            } catch (Exception e) {
                e.printStackTrace();
                callback.onError(e.getMessage());
            }
        }).start();
        return true;
    }

    public List<OfflineRegion> getDownloadedRegions() {
        List<OfflineRegion> regions = new ArrayList<>();
        File metadataFile = new File(mapsDir, "regions.json");
        if (!metadataFile.exists()) return regions;

        try {
            FileInputStream fis = new FileInputStream(metadataFile);
            byte[] data = new byte[(int) metadataFile.length()];
            fis.read(data);
            fis.close();

            JSONArray jsonArray = new JSONArray(new String(data));
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                OfflineRegion region = new OfflineRegion();
                region.name = obj.getString("name");
                region.size = obj.getLong("size");
                region.downloadDate = obj.getLong("date");
                regions.add(region);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return regions;
    }

    public boolean deleteRegion(String regionName) {
        File regionFile = new File(mapsDir, regionName + ".map");
        return regionFile.exists() && regionFile.delete();
    }

    private void saveRegionMetadata(String regionName, LatLngBounds bounds) {
        List<OfflineRegion> regions = getDownloadedRegions();
        OfflineRegion newRegion = new OfflineRegion();
        newRegion.name = regionName;
        newRegion.size = 1024 * 1024 * 10;
        newRegion.downloadDate = System.currentTimeMillis();
        regions.add(newRegion);

        try {
            JSONArray jsonArray = new JSONArray();
            for (OfflineRegion region : regions) {
                JSONObject obj = new JSONObject();
                obj.put("name", region.name);
                obj.put("size", region.size);
                obj.put("date", region.downloadDate);
                jsonArray.put(obj);
            }
            File metadataFile = new File(mapsDir, "regions.json");
            FileOutputStream fos = new FileOutputStream(metadataFile);
            fos.write(jsonArray.toString().getBytes());
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean importOfflineMap(String zipFilePath) {
        try {
            ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath));
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(mapsDir, entry.getName());
                FileOutputStream fos = new FileOutputStream(newFile);
                int bytesRead;
                while ((bytesRead = zis.read(buffer)) != -1) fos.write(buffer, 0, bytesRead);
                fos.close();
            }
            zis.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public long getTotalOfflineSize() {
        long total = 0;
        for (OfflineRegion region : getDownloadedRegions()) total += region.size;
        return total;
    }

    public static class OfflineRegion {
        public String name;
        public long size;
        public long downloadDate;
    }

    public interface DownloadCallback {
        void onProgress(int percent);
        void onComplete(String filePath);
        void onError(String error);
    }
}








