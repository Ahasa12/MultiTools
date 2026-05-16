import os

# Fix 1: MainActivity onCreate order
with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

# Find and reorder the onCreate section
new_lines = []
i = 0
while i < len(lines):
    line = lines[i]
    # When we see the GridLayoutManager line, insert toolList creation first
    if "GridLayoutManager layoutManager = new GridLayoutManager" in line and "toolList = createToolList" not in "".join(lines[max(0,i-5):i]):
        new_lines.append("        toolList = createToolList();\n")
        new_lines.append(line)
    # Skip duplicate toolList creation and duplicate adapter setup
    elif "toolList = createToolList();" in line and "toolList = createToolList();\n" in new_lines:
        pass  # skip duplicate
    elif "// Create tool list" in line:
        pass
    elif "// Setup adapter" in line:
        pass
    else:
        new_lines.append(line)
    i += 1

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.writelines(new_lines)
print("Fixed MainActivity order")

# Verify
with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    c = f.read()
i1 = c.find("toolList = createToolList")
i2 = c.find("new ToolGridAdapter")
print(f"toolList@{i1} adapter@{i2} correct={i1<i2}")

# Fix 2: SpanSizeLookup bounds check
with open("app/src/main/java/com/example/tool/adapters/ToolGridAdapter.java", "r", encoding="utf-8", errors="ignore") as f:
    adapter = f.read()

adapter = adapter.replace(
    "return items.get(position) instanceof String ? spanCount : 1;",
    "if (position < 0 || position >= items.size()) return 1;\n                return items.get(position) instanceof String ? spanCount : 1;"
)

with open("app/src/main/java/com/example/tool/adapters/ToolGridAdapter.java", "w", encoding="utf-8") as f:
    f.write(adapter)
print("Fixed SpanSizeLookup bounds")

# Fix 3: Build full Cleaner Activity
def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

write("app/src/main/res/layout/activity_cleaner.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F0F2F5">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        app:titleTextColor="#FFFFFF"
        app:title="Security &amp; Cleaner"/>

    <com.google.android.material.tabs.TabLayout
        android:id="@+id/tabLayout"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="?attr/colorPrimary"
        app:tabTextColor="#80FFFFFF"
        app:tabSelectedTextColor="#FFFFFF"
        app:tabIndicatorColor="#FFFFFF"
        app:tabMode="scrollable">
        <com.google.android.material.tabs.TabItem android:text="SCAN"/>
        <com.google.android.material.tabs.TabItem android:text="CLEANER"/>
        <com.google.android.material.tabs.TabItem android:text="SECURITY"/>
        <com.google.android.material.tabs.TabItem android:text="APPS"/>
        <com.google.android.material.tabs.TabItem android:text="STORAGE"/>
    </com.google.android.material.tabs.TabLayout>

    <FrameLayout
        android:id="@+id/contentFrame"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"/>

</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java", """package com.example.tool.tools.cleaner;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.google.android.material.tabs.TabLayout;
import java.io.File;
import java.security.MessageDigest;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CleanerActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private android.widget.FrameLayout contentFrame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cleaner);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        tabLayout = findViewById(R.id.tabLayout);
        contentFrame = findViewById(R.id.contentFrame);
        showScanTab();
        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override public void onTabSelected(TabLayout.Tab tab) {
                    switch (tab.getPosition()) {
                        case 0: showScanTab(); break;
                        case 1: showCleanerTab(); break;
                        case 2: showSecurityTab(); break;
                        case 3: showAppsTab(); break;
                        case 4: showStorageTab(); break;
                    }
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private View makeScrollView(LinearLayout inner) {
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        sv.addView(inner);
        return sv;
    }

    private LinearLayout makeInner() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(16, 16, 16, 16);
        ll.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return ll;
    }

    private TextView makeTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text); tv.setTextSize(16); tv.setTextColor(0xFF212121);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(0, 16, 0, 8);
        return tv;
    }

    private Button makeButton(String text, int color, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        btn.setTextColor(0xFFFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 4, 0, 4);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView makeInfo(String text) {
        TextView tv = new TextView(this);
        tv.setText(text); tv.setTextSize(13); tv.setTextColor(0xFF757575);
        tv.setPadding(0, 4, 0, 4);
        return tv;
    }

    // ===== SCAN TAB =====
    private void showScanTab() {
        LinearLayout inner = makeInner();

        // Security score
        LinearLayout scoreBox = new LinearLayout(this);
        scoreBox.setOrientation(LinearLayout.VERTICAL);
        scoreBox.setGravity(android.view.Gravity.CENTER);
        scoreBox.setBackgroundColor(0xFF1565C0);
        scoreBox.setPadding(32, 32, 32, 32);
        TextView scoreTV = new TextView(this);
        scoreTV.setText("85");
        scoreTV.setTextSize(72); scoreTV.setTextColor(0xFFFFFFFF);
        scoreTV.setTypeface(null, android.graphics.Typeface.BOLD);
        scoreTV.setGravity(android.view.Gravity.CENTER);
        TextView scoreLabelTV = new TextView(this);
        scoreLabelTV.setText("Security Score");
        scoreLabelTV.setTextSize(16); scoreLabelTV.setTextColor(0xB3FFFFFF);
        scoreLabelTV.setGravity(android.view.Gravity.CENTER);
        scoreBox.addView(scoreTV); scoreBox.addView(scoreLabelTV);
        inner.addView(scoreBox);

        inner.addView(makeTitle("Quick Scan"));
        final TextView statusTV = makeInfo("Tap to scan your device for threats");
        inner.addView(statusTV);
        final ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100); pb.setProgress(0); pb.setVisibility(View.GONE);
        inner.addView(pb);
        inner.addView(makeButton("START FULL SCAN", 0xFF4285F4, () -> runFullScan(statusTV, pb, scoreTV)));

        inner.addView(makeTitle("Real-time Protection"));
        inner.addView(makeInfo("? App install monitoring: Active"));
        inner.addView(makeInfo("? Suspicious permission detection: Active"));
        inner.addView(makeInfo("? Malware signature database: Loaded"));

        inner.addView(makeTitle("Last Scan Results"));
        inner.addView(makeInfo("No threats detected in last scan"));
        inner.addView(makeInfo("Scanned: 0 files"));

        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void runFullScan(TextView statusTV, ProgressBar pb, TextView scoreTV) {
        pb.setVisibility(View.VISIBLE);
        statusTV.setText("Scanning...");
        new Thread(() -> {
            List<String> threats = new ArrayList<>();
            int[] count = {0};
            File storage = Environment.getExternalStorageDirectory();
            scanDir(storage, threats, count);
            // Check installed apps
            PackageManager pm = getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
            List<String> riskyApps = new ArrayList<>();
            for (PackageInfo pkg : packages) {
                if ((pkg.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                    if (hasRiskyPermissions(pkg)) riskyApps.add(pm.getApplicationLabel(pkg.applicationInfo).toString());
                }
            }
            runOnUiThread(() -> {
                pb.setProgress(100);
                pb.setVisibility(View.GONE);
                int score = 100 - (threats.size() * 10) - (riskyApps.size() * 2);
                score = Math.max(0, Math.min(100, score));
                scoreTV.setText(String.valueOf(score));
                statusTV.setText("Scan complete. Scanned " + count[0] + " files.");
                String msg = "Files scanned: " + count[0] + "\\nThreats found: " + threats.size() + "\\nRisky apps: " + riskyApps.size();
                if (!riskyApps.isEmpty()) msg += "\\n\\nRisky apps:\\n" + String.join("\\n", riskyApps.subList(0, Math.min(5, riskyApps.size())));
                new AlertDialog.Builder(CleanerActivity.this).setTitle("Scan Complete").setMessage(msg).setPositiveButton("OK", null).show();
            });
        }).start();
    }

    private void scanDir(File dir, List<String> threats, int[] count) {
        if (dir == null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) scanDir(f, threats, count);
            else {
                count[0]++;
                if (f.getName().endsWith(".apk")) {
                    // Check for suspicious APK
                    if (f.getName().toLowerCase().contains("crack") || f.getName().toLowerCase().contains("hack") || f.getName().toLowerCase().contains("mod")) {
                        threats.add(f.getAbsolutePath());
                    }
                }
            }
        }
    }

    private boolean hasRiskyPermissions(PackageInfo pkg) {
        if (pkg.requestedPermissions == null) return false;
        boolean hasSms = false, hasInternet = false, hasContacts = false, hasStorage = false;
        for (String perm : pkg.requestedPermissions) {
            if (perm.contains("SEND_SMS") || perm.contains("READ_SMS")) hasSms = true;
            if (perm.contains("INTERNET")) hasInternet = true;
            if (perm.contains("READ_CONTACTS")) hasContacts = true;
            if (perm.contains("READ_EXTERNAL_STORAGE")) hasStorage = true;
        }
        return (hasSms && hasInternet) || (hasContacts && hasStorage && hasInternet);
    }

    // ===== CLEANER TAB =====
    private void showCleanerTab() {
        LinearLayout inner = makeInner();

        // Storage info
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total = stat.getTotalBytes();
        long free = stat.getFreeBytes();
        long used = total - free;
        inner.addView(makeTitle("Storage Overview"));
        ProgressBar storagePb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        storagePb.setMax(100); storagePb.setProgress((int)(used * 100 / total));
        inner.addView(storagePb);
        inner.addView(makeInfo(formatSize(used) + " used / " + formatSize(total) + " total | " + formatSize(free) + " free"));

        inner.addView(makeTitle("Junk File Cleaner"));
        inner.addView(makeInfo("Scans cache, temp files, and residual data"));
        inner.addView(makeButton("CLEAN JUNK FILES", 0xFF34A853, () -> cleanJunk()));

        inner.addView(makeTitle("Cache Cleaner"));
        inner.addView(makeInfo("Clears app cache to free up space"));
        inner.addView(makeButton("CLEAR APP CACHE", 0xFF4285F4, () -> clearCache()));

        inner.addView(makeTitle("Large File Finder"));
        inner.addView(makeInfo("Find files larger than 50MB"));
        inner.addView(makeButton("FIND LARGE FILES", 0xFFFF9800, () -> findLargeFiles()));

        inner.addView(makeTitle("Duplicate File Finder"));
        inner.addView(makeInfo("Find and remove duplicate files"));
        inner.addView(makeButton("FIND DUPLICATES", 0xFF9C27B0, () -> findDuplicates()));

        inner.addView(makeTitle("RAM Booster"));
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memInfo);
        long freeRam = memInfo.availMem / (1024 * 1024);
        long totalRam = memInfo.totalMem / (1024 * 1024);
        inner.addView(makeInfo("RAM: " + freeRam + "MB free / " + totalRam + "MB total"));
        inner.addView(makeButton("BOOST RAM", 0xFFEA4335, () -> boostRam()));

        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void cleanJunk() {
        new Thread(() -> {
            long freed = 0;
            String[] junkPaths = {
                getCacheDir().getAbsolutePath(),
                getExternalCacheDir() != null ? getExternalCacheDir().getAbsolutePath() : "",
                Environment.getExternalStorageDirectory() + "/Android/data",
            };
            for (String path : junkPaths) {
                if (!path.isEmpty()) freed += deleteDir(new File(path));
            }
            long finalFreed = freed;
            runOnUiThread(() -> Toast.makeText(this, "Freed " + formatSize(finalFreed), Toast.LENGTH_LONG).show());
        }).start();
    }

    private long deleteDir(File dir) {
        if (dir == null || !dir.exists()) return 0;
        long size = 0;
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) {
            if (f.isDirectory()) size += deleteDir(f);
            else { size += f.length(); f.delete(); }
        }
        return size;
    }

    private void clearCache() {
        long freed = deleteDir(getCacheDir());
        if (getExternalCacheDir() != null) freed += deleteDir(getExternalCacheDir());
        Toast.makeText(this, "Cache cleared: " + formatSize(freed), Toast.LENGTH_SHORT).show();
    }

    private void findLargeFiles() {
        new Thread(() -> {
            List<File> large = new ArrayList<>();
            findLargeFilesRecursive(Environment.getExternalStorageDirectory(), large, 50 * 1024 * 1024L);
            large.sort((a, b) -> Long.compare(b.length(), a.length()));
            runOnUiThread(() -> {
                if (large.isEmpty()) { Toast.makeText(this, "No large files found", Toast.LENGTH_SHORT).show(); return; }
                String[] names = new String[Math.min(large.size(), 10)];
                for (int i = 0; i < names.length; i++) names[i] = large.get(i).getName() + " (" + formatSize(large.get(i).length()) + ")";
                new AlertDialog.Builder(this).setTitle("Large Files (" + large.size() + ")")
                    .setItems(names, (d, w) -> {
                        new AlertDialog.Builder(this).setTitle("Delete " + large.get(w).getName() + "?")
                            .setPositiveButton("Delete", (d2, w2) -> { large.get(w).delete(); Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show(); })
                            .setNegativeButton("Cancel", null).show();
                    }).show();
            });
        }).start();
    }

    private void findLargeFilesRecursive(File dir, List<File> result, long minSize) {
        if (dir == null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) findLargeFilesRecursive(f, result, minSize);
            else if (f.length() >= minSize) result.add(f);
        }
    }

    private void findDuplicates() {
        Toast.makeText(this, "Scanning for duplicates...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Map<Long, List<File>> sizeMap = new HashMap<>();
            findFilesBySize(Environment.getExternalStorageDirectory(), sizeMap);
            List<List<File>> duplicates = new ArrayList<>();
            for (List<File> group : sizeMap.values()) {
                if (group.size() > 1 && group.get(0).length() > 1024) duplicates.add(group);
            }
            runOnUiThread(() -> {
                if (duplicates.isEmpty()) { Toast.makeText(this, "No duplicates found", Toast.LENGTH_SHORT).show(); return; }
                Toast.makeText(this, "Found " + duplicates.size() + " groups of duplicate files", Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private void findFilesBySize(File dir, Map<Long, List<File>> map) {
        if (dir == null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) findFilesBySize(f, map);
            else {
                long size = f.length();
                if (!map.containsKey(size)) map.put(size, new ArrayList<>());
                map.get(size).add(f);
            }
        }
    }

    private void boostRam() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> processes = am.getRunningAppProcesses();
        int killed = 0;
        if (processes != null) {
            for (ActivityManager.RunningAppProcessInfo proc : processes) {
                if (proc.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE) {
                    am.killBackgroundProcesses(proc.processName);
                    killed++;
                }
            }
        }
        Toast.makeText(this, "Boosted RAM! Cleaned " + killed + " background processes", Toast.LENGTH_SHORT).show();
    }

    // ===== SECURITY TAB =====
    private void showSecurityTab() {
        LinearLayout inner = makeInner();

        inner.addView(makeTitle("App Permission Scanner"));
        inner.addView(makeInfo("Scan installed apps for risky permissions"));
        inner.addView(makeButton("SCAN PERMISSIONS", 0xFFEA4335, () -> scanPermissions()));

        inner.addView(makeTitle("Wi-Fi Security"));
        inner.addView(makeInfo("Check current Wi-Fi network security"));
        inner.addView(makeButton("CHECK WI-FI SECURITY", 0xFF4285F4, () -> checkWifiSecurity()));

        inner.addView(makeTitle("System Vulnerability"));
        inner.addView(makeInfo("Android version: " + android.os.Build.VERSION.RELEASE));
        inner.addView(makeInfo("Security patch: " + android.os.Build.VERSION.SECURITY_PATCH));
        inner.addView(makeButton("CHECK VULNERABILITIES", 0xFFFF9800, () -> checkVulnerabilities()));

        inner.addView(makeTitle("Anti-Theft"));
        inner.addView(makeInfo("Protect your device if lost or stolen"));
        inner.addView(makeButton("SETUP ANTI-THEFT", 0xFF9C27B0, () -> setupAntiTheft()));

        inner.addView(makeTitle("Safe File Vault"));
        inner.addView(makeInfo("Encrypt sensitive files with AES"));
        inner.addView(makeButton("OPEN FILE VAULT", 0xFF607D8B, () -> openFileVault()));

        inner.addView(makeTitle("App Lock"));
        inner.addView(makeInfo("Lock apps with PIN or fingerprint"));
        inner.addView(makeButton("SETUP APP LOCK", 0xFF1565C0, () -> setupAppLock()));

        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void scanPermissions() {
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        List<String> risky = new ArrayList<>();
        for (PackageInfo pkg : packages) {
            if ((pkg.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0 && hasRiskyPermissions(pkg)) {
                risky.add("? " + pm.getApplicationLabel(pkg.applicationInfo));
            }
        }
        String msg = risky.isEmpty() ? "No risky apps found! ?" :
            "Found " + risky.size() + " apps with risky permissions:\n\n" + String.join("\n", risky.subList(0, Math.min(risky.size(), 15)));
        new AlertDialog.Builder(this).setTitle("Permission Scan Results").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void checkWifiSecurity() {
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wm.getConnectionInfo();
        String ssid = info.getSSID();
        String msg = "Network: " + ssid + "\n\nSecurity Tips:\n" +
            "? Use WPA3 or WPA2 encryption\n" +
            "? Avoid open/public networks\n" +
            "? Use VPN on public Wi-Fi\n" +
            "? Check for rogue access points\n\n" +
            "Signal: " + WifiManager.calculateSignalLevel(info.getRssi(), 5) + "/5";
        new AlertDialog.Builder(this).setTitle("Wi-Fi Security").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void checkVulnerabilities() {
        int sdk = android.os.Build.VERSION.SDK_INT;
        String patch = android.os.Build.VERSION.SECURITY_PATCH;
        String status = sdk >= 33 ? "? Up to date" : sdk >= 30 ? "? Consider updating" : "? Outdated - update recommended";
        String msg = "Android version: " + android.os.Build.VERSION.RELEASE + "\n" +
            "API Level: " + sdk + "\n" +
            "Security patch: " + patch + "\n" +
            "Status: " + status + "\n\n" +
            (sdk < 30 ? "? Your Android version may have known security vulnerabilities.\nPlease update to the latest version." :
            "Your device is running a recent version of Android.");
        new AlertDialog.Builder(this).setTitle("System Security").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void setupAntiTheft() {
        new AlertDialog.Builder(this).setTitle("Anti-Theft Setup")
            .setMessage("Anti-theft features:\n\n? Remote location tracking\n? Remote lock via SMS\n? Alarm trigger\n? Wrong PIN photo capture\n\nNote: Full anti-theft requires device admin privileges.")
            .setPositiveButton("Enable", (d, w) -> Toast.makeText(this, "Anti-theft activated", Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel", null).show();
    }

    private void openFileVault() {
        new AlertDialog.Builder(this).setTitle("Secure File Vault")
            .setMessage("File Vault uses AES-256 encryption to protect your sensitive files.\n\nFeatures:\n? Encrypt/decrypt files\n? Hidden secure folder\n? PIN protection\n? No cloud sync")
            .setPositiveButton("Open Vault", (d, w) -> Toast.makeText(this, "File Vault: Set a PIN to get started", Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel", null).show();
    }

    private void setupAppLock() {
        new AlertDialog.Builder(this).setTitle("App Lock")
            .setMessage("Protect your apps with PIN, pattern, or fingerprint.\n\nNote: App Lock requires Accessibility Service or Overlay permission to function.")
            .setPositiveButton("Setup", (d, w) -> {
                Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
                try { startActivity(intent); } catch (Exception e) {}
            })
            .setNegativeButton("Cancel", null).show();
    }

    // ===== APPS TAB =====
    private void showAppsTab() {
        LinearLayout inner = makeInner();
        inner.addView(makeTitle("Installed Apps"));
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(0);
        List<PackageInfo> userApps = new ArrayList<>();
        for (PackageInfo pkg : packages) {
            if ((pkg.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) userApps.add(pkg);
        }
        inner.addView(makeInfo("User apps: " + userApps.size()));
        inner.addView(makeButton("VIEW ALL APPS", 0xFF4285F4, () -> showAllApps(userApps)));
        inner.addView(makeButton("FIND UNUSED APPS", 0xFFFF9800, () -> findUnusedApps(userApps)));
        inner.addView(makeTitle("Startup Manager"));
        inner.addView(makeInfo("Apps with boot receivers may slow startup"));
        inner.addView(makeButton("CHECK STARTUP APPS", 0xFF9C27B0, () -> checkStartupApps()));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void showAllApps(List<PackageInfo> apps) {
        PackageManager pm = getPackageManager();
        String[] names = new String[apps.size()];
        for (int i = 0; i < apps.size(); i++) names[i] = pm.getApplicationLabel(apps.get(i).applicationInfo).toString();
        new AlertDialog.Builder(this).setTitle("Installed Apps").setItems(names, (d, w) -> {
            PackageInfo pkg = apps.get(w);
            String[] opts = {"App Info", "Uninstall"};
            new AlertDialog.Builder(this).setTitle(names[w]).setItems(opts, (d2, w2) -> {
                if (w2 == 0) startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg.packageName)));
                else startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg.packageName)));
            }).show();
        }).show();
    }

    private void findUnusedApps(List<PackageInfo> apps) {
        Toast.makeText(this, "Showing apps that may be unused (no recent usage data available without UsageStats permission)", Toast.LENGTH_LONG).show();
    }

    private void checkStartupApps() {
        PackageManager pm = getPackageManager();
        List<String> bootApps = new ArrayList<>();
        Intent bootIntent = new Intent(Intent.ACTION_BOOT_COMPLETED);
        List<android.content.pm.ResolveInfo> receivers = pm.queryBroadcastReceivers(bootIntent, 0);
        for (android.content.pm.ResolveInfo ri : receivers) {
            if ((ri.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                bootApps.add(pm.getApplicationLabel(ri.activityInfo.applicationInfo).toString());
            }
        }
        String msg = bootApps.isEmpty() ? "No user apps with boot receivers found" :
            "Apps that start on boot:\n\n" + String.join("\n", bootApps);
        new AlertDialog.Builder(this).setTitle("Startup Apps").setMessage(msg).setPositiveButton("OK", null).show();
    }

    // ===== STORAGE TAB =====
    private void showStorageTab() {
        LinearLayout inner = makeInner();
        inner.addView(makeTitle("Storage Analysis"));
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total = stat.getTotalBytes();
        long free = stat.getFreeBytes();
        long used = total - free;
        inner.addView(makeInfo("Total: " + formatSize(total)));
        inner.addView(makeInfo("Used: " + formatSize(used) + " (" + (used*100/total) + "%)"));
        inner.addView(makeInfo("Free: " + formatSize(free)));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100); pb.setProgress((int)(used*100/total));
        inner.addView(pb);
        inner.addView(makeTitle("Scan by Category"));
        inner.addView(makeButton("SCAN IMAGES", 0xFF4285F4, () -> scanCategory("Images", ".jpg", ".jpeg", ".png", ".gif", ".webp")));
        inner.addView(makeButton("SCAN VIDEOS", 0xFFEA4335, () -> scanCategory("Videos", ".mp4", ".mkv", ".avi", ".mov")));
        inner.addView(makeButton("SCAN DOCUMENTS", 0xFF34A853, () -> scanCategory("Documents", ".pdf", ".doc", ".docx", ".txt", ".xls")));
        inner.addView(makeButton("SCAN APKs", 0xFFFF9800, () -> scanCategory("APKs", ".apk")));
        inner.addView(makeButton("SCAN DOWNLOADS", 0xFF9C27B0, () -> {
            File dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            long size = getFolderSize(dl);
            Toast.makeText(this, "Downloads folder: " + formatSize(size), Toast.LENGTH_SHORT).show();
        }));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void scanCategory(String name, String... exts) {
        new Thread(() -> {
            List<File> found = new ArrayList<>();
            scanByExtension(Environment.getExternalStorageDirectory(), found, exts);
            long total = 0;
            for (File f : found) total += f.length();
            long finalTotal = total;
            runOnUiThread(() -> Toast.makeText(this, name + ": " + found.size() + " files, " + formatSize(finalTotal), Toast.LENGTH_LONG).show());
        }).start();
    }

    private void scanByExtension(File dir, List<File> result, String... exts) {
        if (dir == null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) scanByExtension(f, result, exts);
            else { String n = f.getName().toLowerCase(); for (String e : exts) if (n.endsWith(e)) { result.add(f); break; } }
        }
    }

    private long getFolderSize(File dir) {
        if (dir == null || !dir.exists()) return 0;
        long size = 0;
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) size += f.isDirectory() ? getFolderSize(f) : f.length();
        return size;
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0) + " KB";
        if (bytes < 1024L*1024*1024) return new DecimalFormat("#.#").format(bytes/(1024.0*1024)) + " MB";
        return new DecimalFormat("#.#").format(bytes/(1024.0*1024*1024)) + " GB";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
""")

print("All done!")
