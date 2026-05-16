package com.example.tool.tools.filemanager;
import android.Manifest;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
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
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import java.io.*;
import java.security.MessageDigest;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.*;

public class FileManagerActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FileAdapter adapter;
    private TextView txtPath, txtStorage;
    private LinearLayout breadcrumbBar;
    private File currentDir;
    private List<File> fileList = new ArrayList<>();
    private List<File> selectedFiles = new ArrayList<>();
    private List<File> clipboardFiles = new ArrayList<>();
    private List<File> favorites = new ArrayList<>();
    private List<File> recentFiles = new ArrayList<>();
    private boolean isCut = false;
    private boolean isSelectionMode = false;
    private boolean showHidden = false;
    private boolean isGridView = false;
    private String sortMode = "name";
    private SharedPreferences prefs;
    private static final int PERM_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_manager);
        prefs = getSharedPreferences("filemanager", MODE_PRIVATE);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("File Manager");
        }
        initViews();
        checkPermissions();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewFiles);
        txtPath = findViewById(R.id.txtCurrentPath);
        txtStorage = findViewById(R.id.txtStorageInfo);
        breadcrumbBar = findViewById(R.id.breadcrumbBar);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new FileAdapter();
            recyclerView.setAdapter(adapter);
        }
        // Pull to refresh via swipe
        View fab = findViewById(R.id.fabCreate);
        if (fab != null) fab.setOnClickListener(v -> showCreateDialog());
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    navigateTo(Environment.getExternalStorageDirectory());
                }
            } else {
                navigateTo(Environment.getExternalStorageDirectory());
            }
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERM_REQUEST);
        } else {
            navigateTo(Environment.getExternalStorageDirectory());
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms, @NonNull int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        if (req == PERM_REQUEST && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED)
            navigateTo(Environment.getExternalStorageDirectory());
        else toast("Storage permission denied");
    }

    private void navigateTo(File dir) {
        if (dir == null || !dir.exists()) return;
        currentDir = dir;
        loadFiles();
        updateBreadcrumbs();
        updateStorageInfo();
    }

    private void loadFiles() {
        fileList.clear();
        File[] files = currentDir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (!showHidden && f.getName().startsWith(".")) continue;
                fileList.add(f);
            }
        }
        sortFiles();
        if (adapter != null) adapter.notifyDataSetChanged();
        if (txtPath != null) txtPath.setText(currentDir.getAbsolutePath());
    }

    private void sortFiles() {
        fileList.sort((a, b) -> {
            if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
            switch (sortMode) {
                case "size": return Long.compare(a.length(), b.length());
                case "date": return Long.compare(b.lastModified(), a.lastModified());
                case "type": return getExt(a).compareTo(getExt(b));
                default: return a.getName().compareToIgnoreCase(b.getName());
            }
        });
    }

    private void updateBreadcrumbs() {
        if (breadcrumbBar == null) return;
        breadcrumbBar.removeAllViews();
        List<File> path = new ArrayList<>();
        File f = currentDir;
        while (f != null) { path.add(0, f); f = f.getParentFile(); }
        for (File p : path) {
            TextView tv = new TextView(this);
            tv.setText(p.getName().isEmpty() ? "/" : p.getName());
            tv.setTextColor(0xFF4285F4); tv.setPadding(4,4,4,4); tv.setTextSize(12);
            final File fp = p;
            tv.setOnClickListener(v -> navigateTo(fp));
            breadcrumbBar.addView(tv);
            if (path.indexOf(p) < path.size()-1) {
                TextView sep = new TextView(this); sep.setText(" > "); sep.setTextColor(0xFF888888); sep.setTextSize(12);
                breadcrumbBar.addView(sep);
            }
        }
    }

    private void updateStorageInfo() {
        if (txtStorage == null) return;
        try {
            File root = Environment.getExternalStorageDirectory();
            long total = root.getTotalSpace(), free = root.getFreeSpace(), used = total - free;
            txtStorage.setText("Used: " + fmtSize(used) + " / " + fmtSize(total) + " (" + fmtSize(free) + " free)");
        } catch (Exception e) {}
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "View").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Sort by").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 3, 0, "Show hidden").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 4, 0, "Favorites").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 5, 0, "Recent files").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 6, 0, "Search").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 7, 0, "Storage info").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 8, 0, "New folder").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 9, 0, "Select all").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 10, 0, "Paste").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: toggleView(); return true;
            case 2: showSortDialog(); return true;
            case 3: showHidden = !showHidden; loadFiles(); toast(showHidden ? "Hidden files shown" : "Hidden files hidden"); return true;
            case 4: showFavorites(); return true;
            case 5: showRecentFiles(); return true;
            case 6: showSearchDialog(); return true;
            case 7: showStorageInfo(); return true;
            case 8: showCreateFolderDialog(); return true;
            case 9: selectAll(); return true;
            case 10: pasteFiles(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void toggleView() {
        isGridView = !isGridView;
        if (recyclerView != null) {
            recyclerView.setLayoutManager(isGridView ? new GridLayoutManager(this, 3) : new LinearLayoutManager(this));
            if (adapter != null) adapter.notifyDataSetChanged();
        }
        toast(isGridView ? "Grid view" : "List view");
    }

    private void showSortDialog() {
        String[] opts = {"Name", "Size", "Date modified", "File type"};
        String[] modes = {"name", "size", "date", "type"};
        new AlertDialog.Builder(this).setTitle("Sort by").setItems(opts, (d, w) -> {
            sortMode = modes[w]; sortFiles(); if (adapter != null) adapter.notifyDataSetChanged();
        }).show();
    }

    private void showFavorites() {
        if (favorites.isEmpty()) { toast("No favorites added yet"); return; }
        String[] names = new String[favorites.size()];
        for (int i = 0; i < favorites.size(); i++) names[i] = favorites.get(i).getName();
        new AlertDialog.Builder(this).setTitle("Favorites").setItems(names, (d, w) -> {
            File f = favorites.get(w);
            if (f.isDirectory()) navigateTo(f); else openFile(f);
        }).show();
    }

    private void showRecentFiles() {
        if (recentFiles.isEmpty()) { toast("No recent files"); return; }
        String[] names = new String[recentFiles.size()];
        for (int i = 0; i < recentFiles.size(); i++) names[i] = recentFiles.get(i).getName();
        new AlertDialog.Builder(this).setTitle("Recent Files").setItems(names, (d, w) -> openFile(recentFiles.get(w))).show();
    }

    private void showSearchDialog() {
        EditText input = new EditText(this); input.setHint("Search filename...");
        new AlertDialog.Builder(this).setTitle("Search").setView(input).setPositiveButton("Search", (d, w) -> {
            String q = input.getText().toString().trim();
            if (!q.isEmpty()) searchFiles(q);
        }).setNegativeButton("Cancel", null).show();
    }

    private void searchFiles(String query) {
        List<File> results = new ArrayList<>();
        searchRecursive(currentDir, query.toLowerCase(), results);
        if (results.isEmpty()) { toast("No results for: " + query); return; }
        fileList.clear(); fileList.addAll(results);
        if (adapter != null) adapter.notifyDataSetChanged();
        toast("Found " + results.size() + " results");
    }

    private void searchRecursive(File dir, String q, List<File> results) {
        if (dir == null || !dir.canRead()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.getName().toLowerCase().contains(q)) results.add(f);
            if (f.isDirectory()) searchRecursive(f, q, results);
        }
    }

    private void showStorageInfo() {
        File root = Environment.getExternalStorageDirectory();
        long total = root.getTotalSpace(), free = root.getFreeSpace(), used = total - free;
        int pct = (int)(used * 100 / total);
        String msg = "Total: " + fmtSize(total) + "\nUsed: " + fmtSize(used) + " (" + pct + "%)" + "\nFree: " + fmtSize(free) + "\nPath: " + root.getAbsolutePath();
        new AlertDialog.Builder(this).setTitle("Storage Info").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void showCreateDialog() {
        new AlertDialog.Builder(this).setTitle("Create").setItems(new String[]{"New File", "New Folder"}, (d, w) -> {
            if (w == 0) showCreateFileDialog(); else showCreateFolderDialog();
        }).show();
    }

    private void showCreateFileDialog() {
        EditText input = new EditText(this); input.setHint("filename.txt");
        new AlertDialog.Builder(this).setTitle("New File").setView(input).setPositiveButton("Create", (d, w) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) return;
            try { new File(currentDir, name).createNewFile(); loadFiles(); toast("File created"); } catch (Exception e) { toast("Error: " + e.getMessage()); }
        }).setNegativeButton("Cancel", null).show();
    }

    private void showCreateFolderDialog() {
        EditText input = new EditText(this); input.setHint("Folder name");
        new AlertDialog.Builder(this).setTitle("New Folder").setView(input).setPositiveButton("Create", (d, w) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) return;
            if (new File(currentDir, name).mkdir()) { loadFiles(); toast("Folder created"); } else toast("Failed to create folder");
        }).setNegativeButton("Cancel", null).show();
    }

    private void selectAll() {
        isSelectionMode = true;
        selectedFiles.clear();
        selectedFiles.addAll(fileList);
        if (adapter != null) adapter.notifyDataSetChanged();
        toast(selectedFiles.size() + " items selected");
        showSelectionActions();
    }

    private void showFileOptions(File file) {
        List<String> opts = new ArrayList<>(Arrays.asList("Open", "Copy", "Cut", "Rename", "Delete", "Share", "Properties", "Add to Favorites", "Compress to ZIP", "Checksum (MD5)"));
        if (file.isDirectory()) opts.add("Analyze Size");
        new AlertDialog.Builder(this).setTitle(file.getName()).setItems(opts.toArray(new String[0]), (d, w) -> {
            switch (opts.get(w)) {
                case "Open": openFile(file); break;
                case "Copy": clipboardFiles.clear(); clipboardFiles.add(file); isCut = false; toast("Copied: " + file.getName()); break;
                case "Cut": clipboardFiles.clear(); clipboardFiles.add(file); isCut = true; toast("Cut: " + file.getName()); break;
                case "Rename": renameFile(file); break;
                case "Delete": confirmDelete(Collections.singletonList(file)); break;
                case "Share": shareFile(file); break;
                case "Properties": showProperties(file); break;
                case "Add to Favorites": if (!favorites.contains(file)) { favorites.add(file); toast("Added to favorites"); } break;
                case "Compress to ZIP": compressToZip(Collections.singletonList(file)); break;
                case "Checksum (MD5)": computeChecksum(file); break;
                case "Analyze Size": analyzeSize(file); break;
            }
        }).show();
    }

    private void openFile(File file) {
        if (file.isDirectory()) { navigateTo(file); return; }
        if (!recentFiles.contains(file)) { recentFiles.add(0, file); if (recentFiles.size() > 20) recentFiles.remove(recentFiles.size()-1); }
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, getMimeType(file));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) { toast("Cannot open this file type"); }
    }

    private void renameFile(File file) {
        EditText input = new EditText(this); input.setText(file.getName());
        new AlertDialog.Builder(this).setTitle("Rename").setView(input).setPositiveButton("Rename", (d, w) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) return;
            File newFile = new File(file.getParent(), name);
            if (file.renameTo(newFile)) { loadFiles(); toast("Renamed to " + name); } else toast("Rename failed");
        }).setNegativeButton("Cancel", null).show();
    }

    private void confirmDelete(List<File> files) {
        String msg = files.size() == 1 ? "Delete " + files.get(0).getName() + "?" : "Delete " + files.size() + " items?";
        new AlertDialog.Builder(this).setTitle("Delete").setMessage(msg)
            .setPositiveButton("Delete", (d, w) -> { for (File f : files) deleteRecursive(f); loadFiles(); toast("Deleted"); })
            .setNegativeButton("Cancel", null).show();
    }

    private void deleteRecursive(File f) {
        if (f.isDirectory()) { File[] ch = f.listFiles(); if (ch != null) for (File c : ch) deleteRecursive(c); }
        f.delete();
    }

    private void shareFile(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_SEND); intent.setType(getMimeType(file));
            intent.putExtra(Intent.EXTRA_STREAM, uri); intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share"));
        } catch (Exception e) { toast("Cannot share: " + e.getMessage()); }
    }

    private void showProperties(File file) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
        long size = file.isDirectory() ? getFolderSize(file) : file.length();
        String msg = "Name: " + file.getName() + "\nType: " + (file.isDirectory() ? "Folder" : getExt(file)) + "\nSize: " + fmtSize(size) + "\nPath: " + file.getAbsolutePath() + "\nModified: " + sdf.format(new Date(file.lastModified())) + "\nReadable: " + file.canRead() + "\nWritable: " + file.canWrite() + "\nHidden: " + file.isHidden();
        new AlertDialog.Builder(this).setTitle("Properties").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void pasteFiles() {
        if (clipboardFiles.isEmpty()) { toast("Nothing to paste"); return; }
        new Thread(() -> {
            for (File src : clipboardFiles) {
                File dst = new File(currentDir, src.getName());
                try { copyFileOrDir(src, dst); if (isCut) deleteRecursive(src); }
                catch (Exception e) { runOnUiThread(() -> toast("Error: " + e.getMessage())); }
            }
            if (isCut) clipboardFiles.clear();
            runOnUiThread(() -> { loadFiles(); toast("Paste complete"); });
        }).start();
    }

    private void copyFileOrDir(File src, File dst) throws IOException {
        if (src.isDirectory()) {
            dst.mkdirs();
            File[] children = src.listFiles();
            if (children != null) for (File child : children) copyFileOrDir(child, new File(dst, child.getName()));
        } else {
            try (InputStream in = new FileInputStream(src); OutputStream out = new FileOutputStream(dst)) {
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            }
        }
    }

    private void compressToZip(List<File> files) {
        EditText input = new EditText(this); input.setText("archive.zip");
        new AlertDialog.Builder(this).setTitle("ZIP filename").setView(input).setPositiveButton("Compress", (d, w) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) name = "archive.zip";
            final String fname = name.endsWith(".zip") ? name : name + ".zip";
            new Thread(() -> {
                try {
                    File outFile = new File(currentDir, fname);
                    ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outFile));
                    for (File f : files) zipFile(f, f.getName(), zos);
                    zos.close();
                    runOnUiThread(() -> { loadFiles(); toast("Compressed to " + fname); });
                } catch (Exception e) { runOnUiThread(() -> toast("Compress error: " + e.getMessage())); }
            }).start();
        }).setNegativeButton("Cancel", null).show();
    }

    private void zipFile(File file, String name, ZipOutputStream zos) throws IOException {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) zipFile(child, name + "/" + child.getName(), zos);
            return;
        }
        zos.putNextEntry(new ZipEntry(name));
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[8192]; int n;
            while ((n = fis.read(buf)) != -1) zos.write(buf, 0, n);
        }
        zos.closeEntry();
    }

    private void computeChecksum(File file) {
        new Thread(() -> {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buf = new byte[8192]; int n;
                    while ((n = fis.read(buf)) != -1) md.update(buf, 0, n);
                }
                byte[] digest = md.digest();
                StringBuilder sb = new StringBuilder();
                for (byte b : digest) sb.append(String.format("%02x", b));
                final String hash = sb.toString();
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("MD5 Checksum").setMessage(file.getName() + "\n\n" + hash).setPositiveButton("OK", null).show());
            } catch (Exception e) { runOnUiThread(() -> toast("Error: " + e.getMessage())); }
        }).start();
    }

    private void analyzeSize(File dir) {
        new Thread(() -> {
            long size = getFolderSize(dir);
            File[] children = dir.listFiles();
            List<String> lines = new ArrayList<>();
            if (children != null) {
                List<File> sorted = Arrays.asList(children);
                sorted.sort((a, b) -> Long.compare(b.isDirectory() ? getFolderSize(b) : b.length(), a.isDirectory() ? getFolderSize(a) : a.length()));
                for (int i = 0; i < Math.min(10, sorted.size()); i++) {
                    File f = sorted.get(i);
                    long s = f.isDirectory() ? getFolderSize(f) : f.length();
                    lines.add(fmtSize(s) + " - " + f.getName());
                }
            }
            String msg = "Total: " + fmtSize(size) + "\n\nTop items:\n" + String.join("\n", lines);
            runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("Size: " + dir.getName()).setMessage(msg).setPositiveButton("OK", null).show());
        }).start();
    }

    private void showSelectionActions() {
        if (selectedFiles.isEmpty()) return;
        new AlertDialog.Builder(this).setTitle(selectedFiles.size() + " selected").setItems(new String[]{"Copy", "Cut", "Delete", "Share", "Compress to ZIP", "Clear selection"}, (d, w) -> {
            switch (w) {
                case 0: clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCut = false; toast("Copied " + selectedFiles.size() + " items"); break;
                case 1: clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCut = true; toast("Cut " + selectedFiles.size() + " items"); break;
                case 2: confirmDelete(new ArrayList<>(selectedFiles)); break;
                case 3: if (selectedFiles.size() == 1) shareFile(selectedFiles.get(0)); else toast("Select one file to share"); break;
                case 4: compressToZip(new ArrayList<>(selectedFiles)); break;
                case 5: selectedFiles.clear(); isSelectionMode = false; if (adapter != null) adapter.notifyDataSetChanged(); break;
            }
        }).show();
    }

    private long getFolderSize(File dir) {
        if (dir == null || !dir.exists()) return 0;
        long size = 0; File[] files = dir.listFiles();
        if (files != null) for (File f : files) size += f.isDirectory() ? getFolderSize(f) : f.length();
        return size;
    }

    private String fmtSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0) + " KB";
        if (bytes < 1024L*1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0/1024) + " MB";
        return new DecimalFormat("#.#").format(bytes/1024.0/1024/1024) + " GB";
    }

    private String getExt(File f) {
        String n = f.getName(); int i = n.lastIndexOf('.'); return i >= 0 ? n.substring(i+1).toLowerCase() : "";
    }

    private String getMimeType(File f) {
        String ext = getExt(f);
        switch (ext) {
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "gif": return "image/gif";
            case "mp4": case "mkv": case "avi": return "video/*";
            case "mp3": case "wav": case "flac": return "audio/*";
            case "pdf": return "application/pdf";
            case "txt": return "text/plain";
            case "html": return "text/html";
            case "apk": return "application/vnd.android.package-archive";
            case "zip": return "application/zip";
            case "doc": case "docx": return "application/msword";
            default: return "*/*";
        }
    }

    private int getFileIcon(File f) {
        if (f.isDirectory()) return R.drawable.ic_folder;
        switch (getExt(f)) {
            case "jpg": case "jpeg": case "png": case "gif": case "webp": return R.drawable.ic_image;
            case "mp4": case "mkv": case "avi": case "mov": return R.drawable.ic_video;
            case "mp3": case "wav": case "flac": case "aac": return R.drawable.ic_audio;
            case "pdf": return R.drawable.ic_pdf;
            case "txt": case "log": return R.drawable.ic_text;
            case "zip": case "rar": case "7z": return R.drawable.ic_archive;
            case "apk": return R.drawable.ic_apk;
            case "doc": case "docx": return R.drawable.ic_word;
            case "xls": case "xlsx": return R.drawable.ic_excel;
            case "ppt": case "pptx": return R.drawable.ic_powerpoint;
            default: return R.drawable.ic_file;
        }
    }

    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

    @Override
    public void onBackPressed() {
        if (isSelectionMode) { isSelectionMode = false; selectedFiles.clear(); if (adapter != null) adapter.notifyDataSetChanged(); return; }
        if (currentDir != null) {
            File parent = currentDir.getParentFile();
            if (parent != null && parent.canRead()) { navigateTo(parent); return; }
        }
        super.onBackPressed();
    }

    class FileAdapter extends RecyclerView.Adapter<FileAdapter.VH> {
        class VH extends RecyclerView.ViewHolder {
            ImageView icon; TextView name, info; View selOverlay;
            VH(View v) { super(v); icon = v.findViewById(R.id.fileIcon); name = v.findViewById(R.id.fileName); info = v.findViewById(R.id.fileInfo); selOverlay = v.findViewById(R.id.selectionOverlay); }
        }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) { return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_file_item, p, false)); }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            File file = fileList.get(pos);
            if (h.name != null) h.name.setText(file.getName());
            if (h.icon != null) { try { h.icon.setImageResource(getFileIcon(file)); } catch (Exception e) {} }
            if (h.info != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
                String size = file.isDirectory() ? "Folder" : fmtSize(file.length());
                h.info.setText(size + " • " + sdf.format(new Date(file.lastModified())));
            }
            boolean sel = selectedFiles.contains(file);
            if (h.selOverlay != null) h.selOverlay.setVisibility(sel ? View.VISIBLE : View.GONE);
            h.itemView.setBackgroundColor(sel ? 0x334285F4 : 0x00000000);
            h.itemView.setOnClickListener(v -> {
                if (isSelectionMode) {
                    if (sel) selectedFiles.remove(file); else selectedFiles.add(file);
                    if (selectedFiles.isEmpty()) isSelectionMode = false;
                    notifyItemChanged(pos);
                } else { openFile(file); }
            });
            h.itemView.setOnLongClickListener(v -> {
                if (!isSelectionMode) { isSelectionMode = true; selectedFiles.clear(); }
                if (!selectedFiles.contains(file)) selectedFiles.add(file); else selectedFiles.remove(file);
                notifyItemChanged(pos);
                showSelectionActions();
                return true;
            });
            View menu = h.itemView.findViewById(R.id.fileMenu);
            if (menu != null) menu.setOnClickListener(v -> showFileOptions(file));
        }
        @Override public int getItemCount() { return fileList.size(); }
    }
}