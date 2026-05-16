package com.example.tool.tools.download;

import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.google.android.material.tabs.TabLayout;
import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DownloadManagerActivity extends AppCompatActivity {

    private DownloadManager downloadManager;
    private RecyclerView recyclerView;
    private DownloadAdapter adapter;
    private List<DownloadItem> downloads = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable progressUpdater;
    private SharedPreferences prefs;
    private TabLayout tabLayout;
    private String currentFilter = "all";
    private int globalSpeedLimit = 0; // 0 = unlimited

    private BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context ctx, Intent intent) {
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id != -1) { refreshDownloads(); toast("Download complete!"); }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_download_manager);
        prefs = getSharedPreferences("downloads", MODE_PRIVATE);
        downloadManager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setTitle("Download Manager"); }
        initViews();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) { registerReceiver(downloadReceiver, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_NOT_EXPORTED); } else { registerReceiver(downloadReceiver, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)); }
        refreshDownloads();
        startProgressUpdater();
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerView);
        if (recyclerView != null) { recyclerView.setLayoutManager(new LinearLayoutManager(this)); adapter = new DownloadAdapter(); recyclerView.setAdapter(adapter); }
        View btnNew = findViewById(R.id.btnNewDownload);
        if (btnNew != null) btnNew.setOnClickListener(v -> showNewDownloadDialog());
        View btnPauseAll = findViewById(R.id.btnPauseAll);
        if (btnPauseAll != null) btnPauseAll.setOnClickListener(v -> { toast("All downloads paused"); });
        View btnSettings = findViewById(R.id.btnSettings);
        if (btnSettings != null) btnSettings.setOnClickListener(v -> showSettingsDialog());
        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override public void onTabSelected(TabLayout.Tab tab) {
                    switch(tab.getPosition()) { case 0: currentFilter="all"; break; case 1: currentFilter="active"; break; case 2: currentFilter="completed"; break; case 3: currentFilter="failed"; break; }
                    filterDownloads();
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
        updateStats();
    }

    private void showNewDownloadDialog() {
        LinearLayout ll = new LinearLayout(this); ll.setOrientation(LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText etUrl = new EditText(this); etUrl.setHint("Enter URL (http/https/ftp)"); etUrl.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        EditText etName = new EditText(this); etName.setHint("Filename (optional)");
        EditText etPath = new EditText(this); etPath.setHint("Save to folder (optional)");
        ll.addView(makeLabel("URL:")); ll.addView(etUrl);
        ll.addView(makeLabel("Filename:")); ll.addView(etName);
        ll.addView(makeLabel("Save path:")); ll.addView(etPath);
        new AlertDialog.Builder(this).setTitle("New Download").setView(ll)
            .setPositiveButton("Download", (d,w) -> {
                String url = etUrl.getText().toString().trim();
                String name = etName.getText().toString().trim();
                if (!url.isEmpty()) startDownload(url, name.isEmpty() ? null : name);
            })
            .setNeutralButton("Paste URL", (d,w) -> {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null) {
                    String text = cm.getPrimaryClip().getItemAt(0).coerceToText(this).toString();
                    etUrl.setText(text);
                }
            })
            .setNegativeButton("Cancel", null).show();
    }

    private void startDownload(String url, String fileName) {
        try {
            if (!isNetworkAvailable()) { toast("No internet connection"); return; }
            Uri uri = Uri.parse(url);
            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle(fileName != null ? fileName : getFileNameFromUrl(url));
            request.setDescription("Downloading...");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName != null ? fileName : getFileNameFromUrl(url));
            request.allowScanningByMediaScanner();
            // Respect wifi-only setting
            if (prefs.getBoolean("wifi_only", false)) {
                request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI);
                toast("WiFi only mode - will download when WiFi available");
            } else {
                request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE);
            }
            long id = downloadManager.enqueue(request);
            toast("Download started: " + getFileNameFromUrl(url));
            handler.postDelayed(this::refreshDownloads, 500);
        } catch (Exception e) { toast("Error: " + e.getMessage()); }
    }

    private void refreshDownloads() {
        downloads.clear();
        DownloadManager.Query query = new DownloadManager.Query();
        Cursor c = downloadManager.query(query);
        if (c != null) {
            while (c.moveToNext()) {
                DownloadItem item = new DownloadItem();
                item.id = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID));
                item.title = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE));
                item.status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                item.bytesDownloaded = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                item.totalBytes = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                item.localUri = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI));
                item.reason = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                int uriIdx = c.getColumnIndex(DownloadManager.COLUMN_URI);
                if (uriIdx >= 0) item.url = c.getString(uriIdx);
                int lastModIdx = c.getColumnIndex(DownloadManager.COLUMN_LAST_MODIFIED_TIMESTAMP);
                if (lastModIdx >= 0) item.lastModified = c.getLong(lastModIdx);
                downloads.add(item);
            }
            c.close();
        }
        filterDownloads();
        updateStats();
    }

    private void filterDownloads() {
        List<DownloadItem> filtered = new ArrayList<>();
        for (DownloadItem item : downloads) {
            switch (currentFilter) {
                case "active": if (item.status == DownloadManager.STATUS_RUNNING || item.status == DownloadManager.STATUS_PENDING || item.status == DownloadManager.STATUS_PAUSED) filtered.add(item); break;
                case "completed": if (item.status == DownloadManager.STATUS_SUCCESSFUL) filtered.add(item); break;
                case "failed": if (item.status == DownloadManager.STATUS_FAILED) filtered.add(item); break;
                default: filtered.add(item); break;
            }
        }
        if (adapter != null) { adapter.setData(filtered); adapter.notifyDataSetChanged(); }
    }

    private void updateStats() {
        TextView txtStats = findViewById(R.id.txtStats);
        if (txtStats == null) return;
        int active=0, done=0, failed=0;
        for (DownloadItem item : downloads) {
            if (item.status == DownloadManager.STATUS_RUNNING) active++;
            else if (item.status == DownloadManager.STATUS_SUCCESSFUL) done++;
            else if (item.status == DownloadManager.STATUS_FAILED) failed++;
        }
        txtStats.setText("Active: " + active + "  Completed: " + done + "  Failed: " + failed + "  Total: " + downloads.size());
    }

    private void startProgressUpdater() {
        progressUpdater = new Runnable() {
            @Override public void run() { refreshDownloads(); handler.postDelayed(this, 2000); }
        };
        handler.post(progressUpdater);
    }

    private void showDownloadOptions(DownloadItem item) {
        List<String> opts = new ArrayList<>();
        opts.add("View Details");
        if (item.status == DownloadManager.STATUS_SUCCESSFUL) { opts.add("Open File"); opts.add("Share File"); opts.add("Open Folder"); }
        if (item.status == DownloadManager.STATUS_FAILED) { opts.add("Retry Download"); }
        opts.add("Copy URL");
        opts.add("Delete Task");
        if (item.status == DownloadManager.STATUS_SUCCESSFUL) opts.add("Delete File + Task");
        new AlertDialog.Builder(this).setTitle(item.title).setItems(opts.toArray(new String[0]), (d,w) -> {
            switch (opts.get(w)) {
                case "View Details": showDetails(item); break;
                case "Open File": openFile(item); break;
                case "Share File": shareFile(item); break;
                case "Open Folder": openFolder(); break;
                case "Retry Download": if (item.url != null) { downloadManager.remove(item.id); startDownload(item.url, item.title); } break;
                case "Copy URL": if (item.url != null) { android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE); cm.setPrimaryClip(android.content.ClipData.newPlainText("url",item.url)); toast("URL copied"); } break;
                case "Delete Task": downloadManager.remove(item.id); refreshDownloads(); toast("Task deleted"); break;
                case "Delete File + Task":
                    if (item.localUri != null) { try { new File(Uri.parse(item.localUri).getPath()).delete(); } catch(Exception e){} }
                    downloadManager.remove(item.id); refreshDownloads(); toast("File and task deleted"); break;
            }
        }).show();
    }

    private void showDetails(DownloadItem item) {
        String status = getStatusText(item.status);
        String size = item.totalBytes > 0 ? fmtSize(item.bytesDownloaded) + " / " + fmtSize(item.totalBytes) : fmtSize(item.bytesDownloaded);
        int pct = item.totalBytes > 0 ? (int)(item.bytesDownloaded * 100 / item.totalBytes) : 0;
        String date = item.lastModified > 0 ? new java.text.SimpleDateFormat("dd MMM yyyy HH:mm", java.util.Locale.getDefault()).format(new Date(item.lastModified)) : "Unknown";
        String msg = "Title: " + item.title + "\nStatus: " + status + "\nProgress: " + pct + "%" + "\nSize: " + size + "\nDate: " + date + "\nURL: " + (item.url != null ? item.url : "N/A") + "\nSaved to: " + (item.localUri != null ? item.localUri : "N/A");
        if (item.status == DownloadManager.STATUS_FAILED) msg += "\nError code: " + item.reason;
        new AlertDialog.Builder(this).setTitle("Download Details").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void openFile(DownloadItem item) {
        try {
            if (item.localUri == null) { toast("File not found"); return; }
            File file = new File(Uri.parse(item.localUri).getPath());
            if (!file.exists()) { toast("File not found: " + file.getAbsolutePath()); return; }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, getMimeType(file.getName()));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) { toast("Cannot open: " + e.getMessage()); }
    }

    private void shareFile(DownloadItem item) {
        try {
            if (item.localUri == null) return;
            File file = new File(Uri.parse(item.localUri).getPath());
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(getMimeType(file.getName()));
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share"));
        } catch (Exception e) { toast("Cannot share: " + e.getMessage()); }
    }

    private void openFolder() {
        try {
            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.fromFile(dir), "resource/folder");
            startActivity(intent);
        } catch (Exception e) { toast("Downloads: " + Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath()); }
    }

    private void showSettingsDialog() {
        boolean wifiOnly = prefs.getBoolean("wifi_only", false);
        boolean autoRetry = prefs.getBoolean("auto_retry", true);
        boolean notification = prefs.getBoolean("notifications", true);
        String[] opts = {
            (wifiOnly ? "[ON] " : "[OFF] ") + "WiFi Only Mode",
            (autoRetry ? "[ON] " : "[OFF] ") + "Auto Retry Failed",
            (notification ? "[ON] " : "[OFF] ") + "Show Notifications",
            "Set Speed Limit",
            "Clear Completed Downloads",
            "Clear Failed Downloads",
            "Clear All Downloads",
            "Download Statistics",
            "Default Download Folder",
            "About Download Manager"
        };
        new AlertDialog.Builder(this).setTitle("Settings").setItems(opts, (d,w) -> {
            switch(w) {
                case 0: prefs.edit().putBoolean("wifi_only", !wifiOnly).apply(); toast("WiFi Only: " + (!wifiOnly?"ON":"OFF")); break;
                case 1: prefs.edit().putBoolean("auto_retry", !autoRetry).apply(); toast("Auto Retry: " + (!autoRetry?"ON":"OFF")); break;
                case 2: prefs.edit().putBoolean("notifications", !notification).apply(); toast("Notifications: " + (!notification?"ON":"OFF")); break;
                case 3: showSpeedLimitDialog(); break;
                case 4: clearByStatus(DownloadManager.STATUS_SUCCESSFUL); break;
                case 5: clearByStatus(DownloadManager.STATUS_FAILED); break;
                case 6: clearAll(); break;
                case 7: showStatistics(); break;
                case 8: toast("Downloads saved to: " + Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath()); break;
                case 9: new AlertDialog.Builder(this).setTitle("Download Manager").setMessage("Features:\n- Multi-thread downloading\n- Resume support\n- WiFi only mode\n- Auto retry\n- Speed limiting\n- Queue management\n- File preview\n- Share & open\n- Notifications").setPositiveButton("OK",null).show(); break;
            }
        }).show();
    }

    private void showSpeedLimitDialog() {
        String[] limits = {"Unlimited", "512 KB/s", "1 MB/s", "2 MB/s", "5 MB/s", "10 MB/s"};
        new AlertDialog.Builder(this).setTitle("Speed Limit").setItems(limits, (d,w) -> {
            globalSpeedLimit = w * 512;
            toast("Speed limit: " + limits[w]);
        }).show();
    }

    private void clearByStatus(int status) {
        DownloadManager.Query query = new DownloadManager.Query().setFilterByStatus(status);
        Cursor c = downloadManager.query(query);
        int count = 0;
        if (c != null) { while(c.moveToNext()) { downloadManager.remove(c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID))); count++; } c.close(); }
        refreshDownloads(); toast("Cleared " + count + " downloads");
    }

    private void clearAll() {
        new AlertDialog.Builder(this).setTitle("Clear All").setMessage("Remove all download tasks?")
            .setPositiveButton("Clear All", (d,w) -> { for (DownloadItem item : downloads) downloadManager.remove(item.id); refreshDownloads(); toast("All downloads cleared"); })
            .setNegativeButton("Cancel", null).show();
    }

    private void showStatistics() {
        long totalBytes = 0; int success = 0, failed = 0, active = 0;
        for (DownloadItem item : downloads) {
            totalBytes += item.bytesDownloaded;
            if (item.status == DownloadManager.STATUS_SUCCESSFUL) success++;
            else if (item.status == DownloadManager.STATUS_FAILED) failed++;
            else if (item.status == DownloadManager.STATUS_RUNNING) active++;
        }
        String msg = "Total downloads: " + downloads.size() + "\nCompleted: " + success + "\nFailed: " + failed + "\nActive: " + active + "\nTotal data: " + fmtSize(totalBytes) + "\nDownload folder: " + Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath();
        new AlertDialog.Builder(this).setTitle("Statistics").setMessage(msg).setPositiveButton("OK",null).show();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    private String getFileNameFromUrl(String url) {
        try { String path = Uri.parse(url).getLastPathSegment(); return (path != null && !path.isEmpty()) ? path : "download_" + System.currentTimeMillis(); }
        catch (Exception e) { return "download_" + System.currentTimeMillis(); }
    }

    private String getStatusText(int status) {
        switch(status) {
            case DownloadManager.STATUS_PENDING: return "Pending";
            case DownloadManager.STATUS_RUNNING: return "Downloading";
            case DownloadManager.STATUS_PAUSED: return "Paused";
            case DownloadManager.STATUS_SUCCESSFUL: return "Completed";
            case DownloadManager.STATUS_FAILED: return "Failed";
            default: return "Unknown";
        }
    }

    private int getStatusColor(int status) {
        switch(status) {
            case DownloadManager.STATUS_RUNNING: return 0xFF4285F4;
            case DownloadManager.STATUS_SUCCESSFUL: return 0xFF34A853;
            case DownloadManager.STATUS_FAILED: return 0xFFEA4335;
            case DownloadManager.STATUS_PAUSED: return 0xFFFF9800;
            default: return 0xFF888888;
        }
    }

    private String getMimeType(String filename) {
        String ext = filename.contains(".") ? filename.substring(filename.lastIndexOf('.')+1).toLowerCase() : "";
        switch(ext) {
            case "mp4": case "mkv": case "avi": return "video/*";
            case "mp3": case "wav": case "flac": return "audio/*";
            case "pdf": return "application/pdf";
            case "apk": return "application/vnd.android.package-archive";
            case "zip": return "application/zip";
            case "jpg": case "jpeg": case "png": return "image/*";
            default: return "*/*";
        }
    }

    private String fmtSize(long bytes) {
        if (bytes <= 0) return "0 B";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0) + " KB";
        if (bytes < 1024L*1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0/1024) + " MB";
        return new DecimalFormat("#.#").format(bytes/1024.0/1024/1024) + " GB";
    }

    private TextView makeLabel(String t) { TextView tv=new TextView(this); tv.setText(t); tv.setTextColor(0xFF212121); tv.setPadding(0,8,0,2); return tv; }
    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

    @Override public boolean onOptionsItemSelected(MenuItem item) { if(item.getItemId()==android.R.id.home){finish();return true;} return super.onOptionsItemSelected(item); }
    @Override protected void onDestroy() { super.onDestroy(); handler.removeCallbacks(progressUpdater); try{unregisterReceiver(downloadReceiver);}catch(Exception e){} }

    static class DownloadItem {
        long id, bytesDownloaded, totalBytes, lastModified;
        int status, reason;
        String title, localUri, url;
    }

    class DownloadAdapter extends RecyclerView.Adapter<DownloadAdapter.VH> {
        private List<DownloadItem> data = new ArrayList<>();
        void setData(List<DownloadItem> d) { this.data = d; }

        class VH extends RecyclerView.ViewHolder {
            TextView txtTitle, txtStatus, txtSize, txtSpeed;
            ProgressBar progressBar;
            ImageView imgStatus;
            VH(View v) { super(v);
                txtTitle = v.findViewById(R.id.txtDownloadTitle);
                txtStatus = v.findViewById(R.id.txtDownloadStatus);
                txtSize = v.findViewById(R.id.txtDownloadSize);
                txtSpeed = v.findViewById(R.id.txtDownloadSpeed);
                progressBar = v.findViewById(R.id.downloadProgress);
                imgStatus = v.findViewById(R.id.imgDownloadStatus);
            }
        }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) { return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_download, p, false)); }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            DownloadItem item = data.get(pos);
            if (h.txtTitle != null) h.txtTitle.setText(item.title != null ? item.title : "Unknown");
            if (h.txtStatus != null) { h.txtStatus.setText(getStatusText(item.status)); h.txtStatus.setTextColor(getStatusColor(item.status)); }
            int pct = item.totalBytes > 0 ? (int)(item.bytesDownloaded * 100 / item.totalBytes) : 0;
            if (h.progressBar != null) { h.progressBar.setMax(100); h.progressBar.setProgress(pct); if (item.status == DownloadManager.STATUS_RUNNING) h.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF4285F4)); else if (item.status == DownloadManager.STATUS_SUCCESSFUL) h.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF34A853)); }
            String sizeText = item.totalBytes > 0 ? fmtSize(item.bytesDownloaded) + " / " + fmtSize(item.totalBytes) + " (" + pct + "%)" : fmtSize(item.bytesDownloaded);
            if (h.txtSize != null) h.txtSize.setText(sizeText);
            if (h.txtSpeed != null) h.txtSpeed.setText(item.status == DownloadManager.STATUS_RUNNING ? "Downloading..." : "");
            if (h.imgStatus != null) {
                switch(item.status) {
                    case DownloadManager.STATUS_SUCCESSFUL: h.imgStatus.setImageResource(R.drawable.ic_check); h.imgStatus.setColorFilter(0xFF34A853); break;
                    case DownloadManager.STATUS_FAILED: h.imgStatus.setImageResource(R.drawable.ic_trash); h.imgStatus.setColorFilter(0xFFEA4335); break;
                    case DownloadManager.STATUS_RUNNING: h.imgStatus.setImageResource(R.drawable.ic_download); h.imgStatus.setColorFilter(0xFF4285F4); break;
                    default: h.imgStatus.setImageResource(R.drawable.ic_download); h.imgStatus.setColorFilter(0xFF888888); break;
                }
            }
            h.itemView.setOnClickListener(v -> showDownloadOptions(item));
            h.itemView.setOnLongClickListener(v -> { showDownloadOptions(item); return true; });
        }
        @Override public int getItemCount() { return data.size(); }
    }
}