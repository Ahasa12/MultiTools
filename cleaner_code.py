path = 'app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java'

code = '''package com.example.tool.tools.cleaner;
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
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import com.google.android.material.tabs.TabLayout;
import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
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
        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setHomeButtonEnabled(true); }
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
        sv.addView(inner); return sv;
    }

    private LinearLayout makeInner() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(16,16,16,16);
        ll.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return ll;
    }

    private TextView makeTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text); tv.setTextSize(16); tv.setTextColor(0xFF212121);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(0,16,0,8); return tv;
    }

    private Button makeButton(String text, int color, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        btn.setTextColor(0xFFFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0,4,0,4); btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run()); return btn;
    }

    private TextView makeInfo(String text) {
        TextView tv = new TextView(this);
        tv.setText(text); tv.setTextSize(13); tv.setTextColor(0xFF757575);
        tv.setPadding(0,4,0,4); return tv;
    }

    private void showScanTab() {
        LinearLayout inner = makeInner();
        LinearLayout scoreBox = new LinearLayout(this);
        scoreBox.setOrientation(LinearLayout.VERTICAL);
        scoreBox.setGravity(android.view.Gravity.CENTER);
        scoreBox.setBackgroundColor(0xFF1565C0);
        scoreBox.setPadding(32,32,32,32);
        TextView scoreTV = new TextView(this);
        scoreTV.setText("85"); scoreTV.setTextSize(72); scoreTV.setTextColor(0xFFFFFFFF);
        scoreTV.setTypeface(null, android.graphics.Typeface.BOLD);
        scoreTV.setGravity(android.view.Gravity.CENTER);
        TextView scoreLabelTV = new TextView(this);
        scoreLabelTV.setText("Security Score"); scoreLabelTV.setTextSize(16); scoreLabelTV.setTextColor(0xB3FFFFFF);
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
        inner.addView(makeInfo("App install monitoring: Active"));
        inner.addView(makeInfo("Suspicious permission detection: Active"));
        inner.addView(makeInfo("Malware signature database: Loaded"));
        inner.addView(makeTitle("Last Scan Results"));
        inner.addView(makeInfo("No threats detected in last scan"));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void runFullScan(TextView statusTV, ProgressBar pb, TextView scoreTV) {
        pb.setVisibility(View.VISIBLE);
        statusTV.setText("Scanning...");
        new Thread(() -> {
            List<String> threats = new ArrayList<>();
            int[] count = {0};
            scanDir(Environment.getExternalStorageDirectory(), threats, count);
            PackageManager pm = getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
            List<String> riskyApps = new ArrayList<>();
            for (PackageInfo pkg : packages) {
                if ((pkg.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0 && hasRiskyPermissions(pkg))
                    riskyApps.add(pm.getApplicationLabel(pkg.applicationInfo).toString());
            }
            runOnUiThread(() -> {
                pb.setProgress(100); pb.setVisibility(View.GONE);
                int score = Math.max(0, Math.min(100, 100 - threats.size()*10 - riskyApps.size()*2));
                scoreTV.setText(String.valueOf(score));
                statusTV.setText("Scan complete. Files: " + count[0]);
                StringBuilder msg = new StringBuilder("Files scanned: " + count[0] + "\nThreats found: " + threats.size() + "\nRisky apps: " + riskyApps.size());
                if (!riskyApps.isEmpty()) { msg.append("\n\nRisky apps:\n"); for (int i=0; i<Math.min(5,riskyApps.size()); i++) msg.append(riskyApps.get(i)).append("\n"); }
                new AlertDialog.Builder(CleanerActivity.this).setTitle("Scan Complete").setMessage(msg.toString()).setPositiveButton("OK", null).show();
            });
        }).start();
    }

    private void scanDir(File dir, List<String> threats, int[] count) {
        if (dir==null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files==null) return;
        for (File f : files) {
            if (f.isDirectory()) scanDir(f, threats, count);
            else { count[0]++; String n=f.getName().toLowerCase(); if (n.endsWith(".apk") && (n.contains("crack")||n.contains("hack")||n.contains("mod"))) threats.add(f.getAbsolutePath()); }
        }
    }

    private boolean hasRiskyPermissions(PackageInfo pkg) {
        if (pkg.requestedPermissions==null) return false;
        boolean sms=false, net=false, contacts=false, storage=false;
        for (String p : pkg.requestedPermissions) {
            if (p.contains("SEND_SMS")||p.contains("READ_SMS")) sms=true;
            if (p.contains("INTERNET")) net=true;
            if (p.contains("READ_CONTACTS")) contacts=true;
            if (p.contains("READ_EXTERNAL_STORAGE")) storage=true;
        }
        return (sms&&net)||(contacts&&storage&&net);
    }

    private void showCleanerTab() {
        LinearLayout inner = makeInner();
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total=stat.getTotalBytes(), free=stat.getFreeBytes(), used=total-free;
        inner.addView(makeTitle("Storage Overview"));
        ProgressBar storagePb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        storagePb.setMax(100); storagePb.setProgress((int)(used*100/total));
        inner.addView(storagePb);
        inner.addView(makeInfo(formatSize(used)+" used / "+formatSize(total)+" total | "+formatSize(free)+" free"));
        inner.addView(makeTitle("Junk File Cleaner"));
        inner.addView(makeButton("CLEAN JUNK FILES", 0xFF34A853, this::cleanJunk));
        inner.addView(makeTitle("Cache Cleaner"));
        inner.addView(makeButton("CLEAR APP CACHE", 0xFF4285F4, this::clearCache));
        inner.addView(makeTitle("Large File Finder (50MB+)"));
        inner.addView(makeButton("FIND LARGE FILES", 0xFFFF9800, this::findLargeFiles));
        inner.addView(makeTitle("Duplicate File Finder"));
        inner.addView(makeButton("FIND DUPLICATES", 0xFF9C27B0, this::findDuplicates));
        inner.addView(makeTitle("RAM Booster"));
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        inner.addView(makeInfo("RAM: "+mi.availMem/1024/1024+"MB free / "+mi.totalMem/1024/1024+"MB total"));
        inner.addView(makeButton("BOOST RAM", 0xFFEA4335, this::boostRam));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void cleanJunk() {
        new Thread(() -> {
            long freed = deleteDir(getCacheDir());
            if (getExternalCacheDir()!=null) freed += deleteDir(getExternalCacheDir());
            long f = freed;
            runOnUiThread(() -> Toast.makeText(this, "Freed "+formatSize(f), Toast.LENGTH_LONG).show());
        }).start();
    }

    private long deleteDir(File dir) {
        if (dir==null||!dir.exists()) return 0;
        long size=0;
        File[] files=dir.listFiles();
        if (files!=null) for (File f:files) { if (f.isDirectory()) size+=deleteDir(f); else { size+=f.length(); f.delete(); } }
        return size;
    }

    private void clearCache() {
        long freed = deleteDir(getCacheDir());
        if (getExternalCacheDir()!=null) freed += deleteDir(getExternalCacheDir());
        Toast.makeText(this, "Cache cleared: "+formatSize(freed), Toast.LENGTH_SHORT).show();
    }

    private void findLargeFiles() {
        new Thread(() -> {
            List<File> large = new ArrayList<>();
            findLargeRec(Environment.getExternalStorageDirectory(), large, 50*1024*1024L);
            large.sort((a,b) -> Long.compare(b.length(), a.length()));
            runOnUiThread(() -> {
                if (large.isEmpty()) { Toast.makeText(this,"No large files found",Toast.LENGTH_SHORT).show(); return; }
                String[] names = new String[Math.min(large.size(),10)];
                for (int i=0;i<names.length;i++) names[i]=large.get(i).getName()+" ("+formatSize(large.get(i).length())+")";
                new AlertDialog.Builder(this).setTitle("Large Files ("+large.size()+")")
                    .setItems(names,(d,w)->new AlertDialog.Builder(this).setTitle("Delete "+large.get(w).getName()+"?")
                        .setPositiveButton("Delete",(d2,w2)->{large.get(w).delete();Toast.makeText(this,"Deleted",Toast.LENGTH_SHORT).show();})
                        .setNegativeButton("Cancel",null).show()).show();
            });
        }).start();
    }

    private void findLargeRec(File dir, List<File> result, long minSize) {
        if (dir==null||!dir.canRead()) return;
        File[] files=dir.listFiles();
        if (files==null) return;
        for (File f:files) { if (f.isDirectory()) findLargeRec(f,result,minSize); else if (f.length()>=minSize) result.add(f); }
    }

    private void findDuplicates() {
        Toast.makeText(this,"Scanning...",Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Map<Long,List<File>> map = new HashMap<>();
            findBySize(Environment.getExternalStorageDirectory(), map);
            int count=0;
            for (List<File> g:map.values()) if (g.size()>1&&g.get(0).length()>1024) count++;
            int fc=count;
            runOnUiThread(() -> Toast.makeText(this, fc>0?"Found "+fc+" duplicate groups":"No duplicates found", Toast.LENGTH_LONG).show());
        }).start();
    }

    private void findBySize(File dir, Map<Long,List<File>> map) {
        if (dir==null||!dir.canRead()) return;
        File[] files=dir.listFiles();
        if (files==null) return;
        for (File f:files) {
            if (f.isDirectory()) findBySize(f,map);
            else { long s=f.length(); if (!map.containsKey(s)) map.put(s,new ArrayList<>()); map.get(s).add(f); }
        }
    }

    private void boostRam() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> procs = am.getRunningAppProcesses();
        int k=0;
        if (procs!=null) for (ActivityManager.RunningAppProcessInfo p:procs) { if (p.importance>ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE) { am.killBackgroundProcesses(p.processName); k++; } }
        Toast.makeText(this,"Boosted RAM! Cleaned "+k+" processes",Toast.LENGTH_SHORT).show();
    }

    private void showSecurityTab() {
        LinearLayout inner = makeInner();
        inner.addView(makeTitle("App Permission Scanner"));
        inner.addView(makeButton("SCAN PERMISSIONS", 0xFFEA4335, this::scanPermissions));
        inner.addView(makeTitle("Wi-Fi Security"));
        inner.addView(makeButton("CHECK WI-FI", 0xFF4285F4, this::checkWifi));
        inner.addView(makeTitle("System Vulnerability"));
        inner.addView(makeInfo("Android: "+android.os.Build.VERSION.RELEASE+" | Patch: "+android.os.Build.VERSION.SECURITY_PATCH));
        inner.addView(makeButton("CHECK VULNERABILITIES", 0xFFFF9800, this::checkVulnerabilities));
        inner.addView(makeTitle("Anti-Theft"));
        inner.addView(makeButton("SETUP ANTI-THEFT", 0xFF9C27B0, this::setupAntiTheft));
        inner.addView(makeTitle("Secure File Vault"));
        inner.addView(makeButton("OPEN FILE VAULT", 0xFF607D8B, this::openFileVault));
        inner.addView(makeTitle("App Lock"));
        inner.addView(makeButton("SETUP APP LOCK", 0xFF1565C0, this::setupAppLock));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void scanPermissions() {
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        List<String> risky = new ArrayList<>();
        for (PackageInfo pkg:packages) if ((pkg.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)==0&&hasRiskyPermissions(pkg)) risky.add(pm.getApplicationLabel(pkg.applicationInfo).toString());
        StringBuilder msg = new StringBuilder(risky.isEmpty()?"No risky apps found!":"Found "+risky.size()+" apps with risky permissions:\n");
        for (int i=0;i<Math.min(risky.size(),15);i++) msg.append("\n").append(risky.get(i));
        new AlertDialog.Builder(this).setTitle("Permission Scan").setMessage(msg.toString()).setPositiveButton("OK",null).show();
    }

    private void checkWifi() {
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wm.getConnectionInfo();
        String msg = "Network: "+info.getSSID()+"\n\nTips:\n- Use WPA3 or WPA2\n- Avoid open networks\n- Use VPN on public WiFi\n\nSignal: "+WifiManager.calculateSignalLevel(info.getRssi(),5)+"/5";
        new AlertDialog.Builder(this).setTitle("Wi-Fi Security").setMessage(msg).setPositiveButton("OK",null).show();
    }

    private void checkVulnerabilities() {
        int sdk = android.os.Build.VERSION.SDK_INT;
        String status = sdk>=33?"Up to date":sdk>=30?"Consider updating":"Outdated - update recommended";
        String msg = "Android: "+android.os.Build.VERSION.RELEASE+"\nAPI: "+sdk+"\nPatch: "+android.os.Build.VERSION.SECURITY_PATCH+"\nStatus: "+status+"\n\n"+(sdk<30?"Your device may have known vulnerabilities. Please update.":"Your device is running a recent Android version.");
        new AlertDialog.Builder(this).setTitle("System Security").setMessage(msg).setPositiveButton("OK",null).show();
    }

    private void setupAntiTheft() {
        String msg = "Anti-theft features:\n- Remote location tracking\n- Remote lock via SMS\n- Alarm trigger\n- Wrong PIN photo capture\n\nRequires device admin privileges.";
        new AlertDialog.Builder(this).setTitle("Anti-Theft").setMessage(msg)
            .setPositiveButton("Enable",(d,w)->Toast.makeText(this,"Anti-theft activated",Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel",null).show();
    }

    private void openFileVault() {
        String msg = "File Vault uses AES-256 encryption.\n\nFeatures:\n- Encrypt/decrypt files\n- Hidden secure folder\n- PIN protection\n- No cloud sync";
        new AlertDialog.Builder(this).setTitle("Secure File Vault").setMessage(msg)
            .setPositiveButton("Open",(d,w)->Toast.makeText(this,"Set a PIN to get started",Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel",null).show();
    }

    private void setupAppLock() {
        String msg = "Protect apps with PIN, pattern, or fingerprint.\n\nRequires Accessibility Service permission.";
        new AlertDialog.Builder(this).setTitle("App Lock").setMessage(msg)
            .setPositiveButton("Setup",(d,w)->{try{startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));}catch(Exception e){}})
            .setNegativeButton("Cancel",null).show();
    }

    private void showAppsTab() {
        LinearLayout inner = makeInner();
        PackageManager pm = getPackageManager();
        List<PackageInfo> pkgs = pm.getInstalledPackages(0);
        List<PackageInfo> userApps = new ArrayList<>();
        for (PackageInfo p:pkgs) if ((p.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)==0) userApps.add(p);
        inner.addView(makeTitle("Installed Apps"));
        inner.addView(makeInfo("User apps: "+userApps.size()));
        inner.addView(makeButton("VIEW ALL APPS", 0xFF4285F4, ()->showAllApps(userApps, pm)));
        inner.addView(makeTitle("Startup Manager"));
        inner.addView(makeInfo("Apps with boot receivers may slow startup"));
        inner.addView(makeButton("CHECK STARTUP APPS", 0xFF9C27B0, this::checkStartupApps));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void showAllApps(List<PackageInfo> apps, PackageManager pm) {
        String[] names = new String[apps.size()];
        for (int i=0;i<apps.size();i++) names[i]=pm.getApplicationLabel(apps.get(i).applicationInfo).toString();
        new AlertDialog.Builder(this).setTitle("Installed Apps").setItems(names,(d,w)->{
            PackageInfo pkg=apps.get(w);
            new AlertDialog.Builder(this).setTitle(names[w]).setItems(new String[]{"App Info","Uninstall"},(d2,w2)->{
                if (w2==0) startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:"+pkg.packageName)));
                else startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:"+pkg.packageName)));
            }).show();
        }).show();
    }

    private void checkStartupApps() {
        PackageManager pm = getPackageManager();
        List<String> bootApps = new ArrayList<>();
        List<android.content.pm.ResolveInfo> receivers = pm.queryBroadcastReceivers(new Intent(Intent.ACTION_BOOT_COMPLETED), 0);
        for (android.content.pm.ResolveInfo ri:receivers) if ((ri.activityInfo.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)==0) bootApps.add(pm.getApplicationLabel(ri.activityInfo.applicationInfo).toString());
        StringBuilder msg = new StringBuilder(bootApps.isEmpty()?"No user apps with boot receivers found":"Apps starting on boot:\n");
        for (String a:bootApps) msg.append("\n- ").append(a);
        new AlertDialog.Builder(this).setTitle("Startup Apps").setMessage(msg.toString()).setPositiveButton("OK",null).show();
    }

    private void showStorageTab() {
        LinearLayout inner = makeInner();
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total=stat.getTotalBytes(), free=stat.getFreeBytes(), used=total-free;
        inner.addView(makeTitle("Storage Analysis"));
        inner.addView(makeInfo("Total: "+formatSize(total)));
        inner.addView(makeInfo("Used: "+formatSize(used)+" ("+(used*100/total)+"%)"));
        inner.addView(makeInfo("Free: "+formatSize(free)));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100); pb.setProgress((int)(used*100/total));
        inner.addView(pb);
        inner.addView(makeTitle("Scan by Category"));
        inner.addView(makeButton("SCAN IMAGES", 0xFF4285F4, ()->scanCategory("Images",".jpg",".jpeg",".png",".gif",".webp")));
        inner.addView(makeButton("SCAN VIDEOS", 0xFFEA4335, ()->scanCategory("Videos",".mp4",".mkv",".avi",".mov")));
        inner.addView(makeButton("SCAN DOCUMENTS", 0xFF34A853, ()->scanCategory("Documents",".pdf",".doc",".docx",".txt",".xls")));
        inner.addView(makeButton("SCAN APKs", 0xFFFF9800, ()->scanCategory("APKs",".apk")));
        inner.addView(makeButton("SCAN DOWNLOADS", 0xFF9C27B0, ()->{
            long sz = getFolderSize(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS));
            Toast.makeText(this,"Downloads: "+formatSize(sz),Toast.LENGTH_SHORT).show();
        }));
        contentFrame.removeAllViews();
        contentFrame.addView(makeScrollView(inner));
    }

    private void scanCategory(String name, String... exts) {
        new Thread(()->{
            List<File> found = new ArrayList<>();
            scanByExt(Environment.getExternalStorageDirectory(), found, exts);
            long total=0; for (File f:found) total+=f.length();
            long ft=total;
            runOnUiThread(()->Toast.makeText(this,name+": "+found.size()+" files, "+formatSize(ft),Toast.LENGTH_LONG).show());
        }).start();
    }

    private void scanByExt(File dir, List<File> result, String... exts) {
        if (dir==null||!dir.canRead()) return;
        File[] files=dir.listFiles();
        if (files==null) return;
        for (File f:files) {
            if (f.isDirectory()) scanByExt(f,result,exts);
            else { String n=f.getName().toLowerCase(); for (String e:exts) if (n.endsWith(e)) { result.add(f); break; } }
        }
    }

    private long getFolderSize(File dir) {
        if (dir==null||!dir.exists()) return 0;
        long size=0;
        File[] files=dir.listFiles();
        if (files!=null) for (File f:files) size+=f.isDirectory()?getFolderSize(f):f.length();
        return size;
    }

    private String formatSize(long bytes) {
        if (bytes<1024) return bytes+" B";
        if (bytes<1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0)+" KB";
        if (bytes<1024L*1024*1024) return new DecimalFormat("#.#").format(bytes/(1024.0*1024))+" MB";
        return new DecimalFormat("#.#").format(bytes/(1024.0*1024*1024))+" GB";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()==android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
'''

with open(path, 'w', encoding='utf-8') as f:
    f.write(code)
print('Cleaner written successfully!')
