import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# Complete FileManagerActivity
write("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", """package com.example.tool.tools.filemanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.adapters.FileListAdapter;
import com.example.tool.models.FileItem;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FileManagerActivity extends AppCompatActivity implements FileListAdapter.OnFileClickListener {

    private RecyclerView recyclerFiles;
    private FileListAdapter adapter;
    private List<FileItem> fileList = new ArrayList<>();
    private TextView txtCurrentPath, txtStorageInfo, txtEmpty, txtSelectionCount;
    private ProgressBar progressBarStorage;
    private BottomNavigationView bottomNav;
    private LinearLayout selectionBar, searchBar;
    private EditText editSearch;
    private ImageView btnViewToggle, btnSearch, btnCloseSearch, btnHome;
    private ImageView btnCopy, btnMove, btnDelete, btnShare;
    private FloatingActionButton fabNewFolder;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private File currentDirectory;
    private boolean isGridView = false;
    private boolean isSelectionMode = false;
    private boolean isSearchMode = false;
    private List<FileItem> selectedFiles = new ArrayList<>();
    private List<FileItem> clipboardFiles = new ArrayList<>();
    private boolean isCutOperation = false;
    private String sortMode = "name";
    private List<File> bookmarks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_manager);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("File Manager");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        initViews();
        setupDrawer(toolbar);
        setupBottomNav();
        setupSearch();
        loadDirectory(Environment.getExternalStorageDirectory());
    }

    private void initViews() {
        recyclerFiles = findViewById(R.id.recyclerFiles);
        txtCurrentPath = findViewById(R.id.txtCurrentPath);
        txtStorageInfo = findViewById(R.id.txtStorageInfo);
        txtEmpty = findViewById(R.id.txtEmpty);
        txtSelectionCount = findViewById(R.id.txtSelectionCount);
        progressBarStorage = findViewById(R.id.progressBarStorage);
        bottomNav = findViewById(R.id.bottomNav);
        fabNewFolder = findViewById(R.id.fabNewFolder);
        btnViewToggle = findViewById(R.id.btnViewToggle);
        btnSearch = findViewById(R.id.btnSearch);
        btnCloseSearch = findViewById(R.id.btnCloseSearch);
        btnHome = findViewById(R.id.btnHome);
        btnCopy = findViewById(R.id.btnCopy);
        btnMove = findViewById(R.id.btnMove);
        btnDelete = findViewById(R.id.btnDelete);
        btnShare = findViewById(R.id.btnShare);
        editSearch = findViewById(R.id.editSearch);
        selectionBar = findViewById(R.id.selectionBar);
        searchBar = findViewById(R.id.searchBar);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        adapter = new FileListAdapter(this, fileList, this);
        recyclerFiles.setLayoutManager(new LinearLayoutManager(this));
        recyclerFiles.setAdapter(adapter);

        if (btnViewToggle != null) btnViewToggle.setOnClickListener(v -> toggleViewMode());
        if (btnSearch != null) btnSearch.setOnClickListener(v -> toggleSearch(true));
        if (btnCloseSearch != null) btnCloseSearch.setOnClickListener(v -> toggleSearch(false));
        if (btnHome != null) btnHome.setOnClickListener(v -> loadDirectory(Environment.getExternalStorageDirectory()));
        if (fabNewFolder != null) fabNewFolder.setOnClickListener(v -> showNewFolderDialog());
        if (btnDelete != null) btnDelete.setOnClickListener(v -> deleteSelected());
        if (btnCopy != null) btnCopy.setOnClickListener(v -> copySelected());
        if (btnMove != null) btnMove.setOnClickListener(v -> moveSelected());
        if (btnShare != null) btnShare.setOnClickListener(v -> shareSelected());
    }

    private void setupDrawer(Toolbar toolbar) {
        if (drawerLayout == null || navigationView == null) return;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_internal) loadDirectory(Environment.getExternalStorageDirectory());
            else if (id == R.id.nav_downloads) loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS));
            else if (id == R.id.nav_documents) loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS));
            else if (id == R.id.nav_pictures) loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES));
            else if (id == R.id.nav_music) loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC));
            else if (id == R.id.nav_movies) loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES));
            else if (id == R.id.nav_bookmarks) showBookmarks();
            else if (id == R.id.nav_apps) showAppManager();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupBottomNav() {
        if (bottomNav == null) return;
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_files) { loadDirectory(currentDirectory != null ? currentDirectory : Environment.getExternalStorageDirectory()); return true; }
            else if (id == R.id.nav_categories) { showCategoriesDialog(); return true; }
            else if (id == R.id.nav_storage) { showStorageAnalysis(); return true; }
            else if (id == R.id.nav_cloud) { showCloudOptions(); return true; }
            return false;
        });
    }

    private void setupSearch() {
        if (editSearch == null) return;
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { searchFiles(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void toggleViewMode() {
        isGridView = !isGridView;
        if (isGridView) {
            recyclerFiles.setLayoutManager(new GridLayoutManager(this, 3));
            if (btnViewToggle != null) btnViewToggle.setImageResource(R.drawable.ic_view_list);
        } else {
            recyclerFiles.setLayoutManager(new LinearLayoutManager(this));
            if (btnViewToggle != null) btnViewToggle.setImageResource(R.drawable.ic_view_grid);
        }
    }

    private void toggleSearch(boolean show) {
        isSearchMode = show;
        if (searchBar != null) searchBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show && editSearch != null) { editSearch.setText(""); loadDirectory(currentDirectory); }
        else if (show && editSearch != null) editSearch.requestFocus();
    }

    private void searchFiles(String query) {
        if (query.isEmpty()) { adapter.updateFiles(fileList); return; }
        List<FileItem> results = new ArrayList<>();
        searchRecursive(currentDirectory != null ? currentDirectory : Environment.getExternalStorageDirectory(), query.toLowerCase(), results);
        adapter.updateFiles(results);
        if (txtEmpty != null) txtEmpty.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void searchRecursive(File dir, String query, List<FileItem> results) {
        if (results.size() > 500) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.getName().toLowerCase().contains(query)) results.add(createFileItem(f));
            if (f.isDirectory()) searchRecursive(f, query, results);
        }
    }

    public void loadDirectory(File directory) {
        if (directory == null || !directory.exists()) directory = Environment.getExternalStorageDirectory();
        currentDirectory = directory;
        selectedFiles.clear();
        isSelectionMode = false;
        if (selectionBar != null) selectionBar.setVisibility(View.GONE);
        if (adapter != null) adapter.setSelectionMode(false);
        if (txtCurrentPath != null) txtCurrentPath.setText(directory.getAbsolutePath());
        updateStorageInfo();

        File[] files = directory.listFiles();
        fileList.clear();
        if (files != null) {
            List<File> filesList = new ArrayList<>(Arrays.asList(files));
            sortFiles(filesList);
            for (File f : filesList) {
                if (!f.getName().startsWith(".")) fileList.add(createFileItem(f));
            }
        }
        if (adapter != null) adapter.updateFiles(fileList);
        if (txtEmpty != null) txtEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void sortFiles(List<File> files) {
        Comparator<File> comp;
        switch (sortMode) {
            case "size": comp = (a, b) -> Long.compare(b.length(), a.length()); break;
            case "date": comp = (a, b) -> Long.compare(b.lastModified(), a.lastModified()); break;
            case "type": comp = (a, b) -> getExt(a).compareTo(getExt(b)); break;
            default: comp = (a, b) -> a.getName().compareToIgnoreCase(b.getName()); break;
        }
        files.sort((a, b) -> {
            if (a.isDirectory() && !b.isDirectory()) return -1;
            if (!a.isDirectory() && b.isDirectory()) return 1;
            return comp.compare(a, b);
        });
    }

    private String getExt(File f) {
        String name = f.getName();
        int dot = name.lastIndexOf(".");
        return dot > 0 ? name.substring(dot+1).toLowerCase() : "";
    }

    private FileItem createFileItem(File f) {
        FileItem item = new FileItem(f);
        return item;
    }

    private void updateStorageInfo() {
        File storage = Environment.getExternalStorageDirectory();
        long total = storage.getTotalSpace();
        long free = storage.getFreeSpace();
        long used = total - free;
        if (txtStorageInfo != null) txtStorageInfo.setText(formatSize(used) + " used of " + formatSize(total) + " ? " + formatSize(free) + " free");
        if (progressBarStorage != null && total > 0) progressBarStorage.setProgress((int)(used * 100 / total));
    }

    private void showCategoriesDialog() {
        String[] categories = {"Images", "Videos", "Audio", "Documents", "APKs", "Archives", "Downloads", "Large Files (>100MB)"};
        new AlertDialog.Builder(this).setTitle("Categories").setItems(categories, (d, w) -> loadCategory(categories[w])).show();
    }

    private void loadCategory(String category) {
        String[] extensions;
        switch (category) {
            case "Images": extensions = new String[]{".jpg",".jpeg",".png",".gif",".bmp",".webp",".heic"}; break;
            case "Videos": extensions = new String[]{".mp4",".mkv",".avi",".mov",".3gp",".wmv",".flv"}; break;
            case "Audio": extensions = new String[]{".mp3",".wav",".flac",".aac",".ogg",".m4a",".wma"}; break;
            case "Documents": extensions = new String[]{".pdf",".doc",".docx",".txt",".xls",".xlsx",".ppt",".pptx",".odt"}; break;
            case "APKs": extensions = new String[]{".apk"}; break;
            case "Archives": extensions = new String[]{".zip",".rar",".tar",".gz",".7z",".bz2"}; break;
            case "Downloads": loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)); return;
            case "Large Files (>100MB)": loadLargeFiles(); return;
            default: extensions = new String[]{}; break;
        }
        List<FileItem> results = new ArrayList<>();
        searchByExtension(Environment.getExternalStorageDirectory(), extensions, results);
        fileList.clear(); fileList.addAll(results);
        if (adapter != null) adapter.updateFiles(fileList);
        if (txtCurrentPath != null) txtCurrentPath.setText(category + " (" + results.size() + " files)");
        if (txtEmpty != null) txtEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadLargeFiles() {
        List<FileItem> results = new ArrayList<>();
        scanLargeFiles(Environment.getExternalStorageDirectory(), 100 * 1024 * 1024L, results);
        fileList.clear(); fileList.addAll(results);
        if (adapter != null) adapter.updateFiles(fileList);
        if (txtCurrentPath != null) txtCurrentPath.setText("Large Files (" + results.size() + ")");
        if (txtEmpty != null) txtEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void scanLargeFiles(File dir, long minSize, List<FileItem> results) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) scanLargeFiles(f, minSize, results);
            else if (f.length() >= minSize) results.add(createFileItem(f));
        }
    }

    private void searchByExtension(File dir, String[] extensions, List<FileItem> results) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) { searchByExtension(f, extensions, results); }
            else { String name = f.getName().toLowerCase(); for (String ext : extensions) { if (name.endsWith(ext)) { results.add(createFileItem(f)); break; } } }
        }
    }

    private void showStorageAnalysis() {
        File storage = Environment.getExternalStorageDirectory();
        long total = storage.getTotalSpace();
        long free = storage.getFreeSpace();
        long used = total - free;
        int pct = total > 0 ? (int)(used * 100 / total) : 0;
        String bar = buildBar(pct);
        new AlertDialog.Builder(this)
            .setTitle("Storage Analysis")
            .setMessage("Total:  " + formatSize(total) + "\\nUsed:   " + formatSize(used) + " (" + pct + "%)\\nFree:   " + formatSize(free) + "\\n\\n" + bar + "\\n\\nTip: Use Categories > Large Files to find files taking up space.")
            .setPositiveButton("Find Large Files", (d, w) -> loadLargeFiles())
            .setNegativeButton("Close", null)
            .show();
    }

    private String buildBar(int pct) {
        StringBuilder sb = new StringBuilder("[");
        int filled = pct / 5;
        for (int i = 0; i < 20; i++) sb.append(i < filled ? "?" : "?");
        sb.append("] ").append(pct).append("%");
        return sb.toString();
    }

    private void showCloudOptions() {
        String[] options = {"Google Drive", "Dropbox", "OneDrive", "FTP Server", "WebDAV", "Wi-Fi Transfer (LAN)", "SMB Network Share"};
        new AlertDialog.Builder(this)
            .setTitle("Cloud & Network Storage")
            .setMessage("Cloud services require account setup.\\nNetwork features require devices on same Wi-Fi.")
            .setItems(options, (d, w) -> Toast.makeText(this, options[w] + ": Coming soon - requires API keys", Toast.LENGTH_LONG).show())
            .show();
    }

    private void showNewFolderDialog() {
        EditText input = new EditText(this);
        input.setHint("Folder name");
        new AlertDialog.Builder(this).setTitle("New Folder").setView(input)
            .setPositiveButton("Create", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty() && currentDirectory != null) {
                    File newDir = new File(currentDirectory, name);
                    if (newDir.mkdir()) loadDirectory(currentDirectory);
                    else Toast.makeText(this, "Failed to create folder", Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("Cancel", null).show();
    }

    private void showNewFileDialog() {
        EditText input = new EditText(this);
        input.setHint("File name (e.g. notes.txt)");
        new AlertDialog.Builder(this).setTitle("New File").setView(input)
            .setPositiveButton("Create", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty() && currentDirectory != null) {
                    File newFile = new File(currentDirectory, name);
                    try { if (newFile.createNewFile()) loadDirectory(currentDirectory); }
                    catch (IOException e) { Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
                }
            }).setNegativeButton("Cancel", null).show();
    }

    private void deleteSelected() {
        if (selectedFiles.isEmpty()) return;
        new AlertDialog.Builder(this).setTitle("Delete " + selectedFiles.size() + " item(s)?").setMessage("This cannot be undone.")
            .setPositiveButton("Delete", (d, w) -> {
                for (FileItem item : selectedFiles) deleteRecursive(new File(item.getPath()));
                exitSelectionMode(); loadDirectory(currentDirectory);
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("Cancel", null).show();
    }

    private void deleteRecursive(File f) {
        if (f.isDirectory()) { File[] c = f.listFiles(); if (c != null) for (File ch : c) deleteRecursive(ch); }
        f.delete();
    }

    private void copySelected() {
        clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCutOperation = false;
        Toast.makeText(this, selectedFiles.size() + " item(s) copied. Navigate to destination and long-press to paste.", Toast.LENGTH_LONG).show();
        exitSelectionMode();
    }

    private void moveSelected() {
        clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCutOperation = true;
        Toast.makeText(this, selectedFiles.size() + " item(s) cut. Navigate to destination and long-press to paste.", Toast.LENGTH_LONG).show();
        exitSelectionMode();
    }

    private void pasteFiles() {
        if (clipboardFiles.isEmpty()) { Toast.makeText(this, "Nothing to paste", Toast.LENGTH_SHORT).show(); return; }
        new Thread(() -> {
            int success = 0;
            for (FileItem item : clipboardFiles) {
                File src = new File(item.getPath());
                File dst = new File(currentDirectory, src.getName());
                try {
                    if (src.isDirectory()) copyDirectory(src, dst);
                    else copyFile(src, dst);
                    if (isCutOperation) deleteRecursive(src);
                    success++;
                } catch (IOException e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
            clipboardFiles.clear();
            int finalSuccess = success;
            runOnUiThread(() -> { loadDirectory(currentDirectory); Toast.makeText(this, finalSuccess + " item(s) pasted", Toast.LENGTH_SHORT).show(); });
        }).start();
    }

    private void shareSelected() {
        if (selectedFiles.isEmpty()) return;
        if (selectedFiles.size() == 1) {
            File f = new File(selectedFiles.get(0).getPath());
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(getMimeType(f.getName()));
            try {
                Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
                intent.putExtra(Intent.EXTRA_STREAM, uri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) { intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f)); }
            startActivity(Intent.createChooser(intent, "Share"));
        } else {
            Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
            intent.setType("*/*");
            ArrayList<Uri> uris = new ArrayList<>();
            for (FileItem item : selectedFiles) {
                try { uris.add(androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", new File(item.getPath()))); }
                catch (Exception e) { uris.add(Uri.fromFile(new File(item.getPath()))); }
            }
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share " + selectedFiles.size() + " files"));
        }
    }

    private void exitSelectionMode() {
        isSelectionMode = false; selectedFiles.clear();
        if (selectionBar != null) selectionBar.setVisibility(View.GONE);
        if (adapter != null) adapter.setSelectionMode(false);
    }

    @Override
    public void onFileClick(FileItem fileItem) {
        if (isSelectionMode) { toggleSelection(fileItem); return; }
        if (fileItem.isDirectory()) {
            if (!clipboardFiles.isEmpty()) {
                String[] opts = {"Open Folder", "Paste Here"};
                new AlertDialog.Builder(this).setItems(opts, (d, w) -> {
                    if (w == 0) loadDirectory(new File(fileItem.getPath()));
                    else pasteFiles();
                }).show();
            } else { loadDirectory(new File(fileItem.getPath())); }
        } else { openFile(fileItem); }
    }

    @Override
    public void onFileLongClick(FileItem fileItem) {
        if (!isSelectionMode) {
            isSelectionMode = true;
            if (selectionBar != null) selectionBar.setVisibility(View.VISIBLE);
            if (adapter != null) adapter.setSelectionMode(true);
        }
        toggleSelection(fileItem);
    }

    private void toggleSelection(FileItem item) {
        if (selectedFiles.contains(item)) selectedFiles.remove(item);
        else selectedFiles.add(item);
        if (txtSelectionCount != null) txtSelectionCount.setText(selectedFiles.size() + " selected");
        if (selectedFiles.isEmpty()) exitSelectionMode();
        else if (adapter != null) adapter.setSelectedFiles(selectedFiles);
    }

    private void openFile(FileItem fileItem) {
        File file = new File(fileItem.getPath());
        String mime = getMimeType(file.getName());
        Intent intent = new Intent(Intent.ACTION_VIEW);
        try {
            Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            intent.setDataAndType(Uri.fromFile(file), mime);
        }
        try { startActivity(intent); }
        catch (Exception e) { Toast.makeText(this, "No app to open " + fileItem.getName(), Toast.LENGTH_SHORT).show(); }
    }

    public void showFileContextMenu(FileItem fileItem) {
        List<String> optList = new ArrayList<>();
        optList.add("Open");
        optList.add("Open With...");
        optList.add("Copy");
        optList.add("Cut");
        if (!clipboardFiles.isEmpty()) optList.add("Paste Here");
        optList.add("Rename");
        optList.add("Delete");
        optList.add("Share");
        optList.add("Properties");
        if (!fileItem.isDirectory()) optList.add("Compress (ZIP)");
        optList.add("Add Bookmark");
        String[] opts = optList.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle(fileItem.getName()).setItems(opts, (d, w) -> {
            String opt = opts[w];
            switch (opt) {
                case "Open": onFileClick(fileItem); break;
                case "Open With...": openWith(fileItem); break;
                case "Copy": clipboardFiles.clear(); clipboardFiles.add(fileItem); isCutOperation=false; Toast.makeText(this,"Copied",Toast.LENGTH_SHORT).show(); break;
                case "Cut": clipboardFiles.clear(); clipboardFiles.add(fileItem); isCutOperation=true; Toast.makeText(this,"Cut",Toast.LENGTH_SHORT).show(); break;
                case "Paste Here": pasteFiles(); break;
                case "Rename": showRenameDialog(fileItem); break;
                case "Delete": selectedFiles.clear(); selectedFiles.add(fileItem); deleteSelected(); break;
                case "Share": selectedFiles.clear(); selectedFiles.add(fileItem); shareSelected(); break;
                case "Properties": showProperties(fileItem); break;
                case "Compress (ZIP)": compressFile(fileItem); break;
                case "Add Bookmark": bookmarks.add(new File(fileItem.getPath())); Toast.makeText(this,"Bookmarked",Toast.LENGTH_SHORT).show(); break;
            }
        }).show();
    }

    private void openWith(FileItem fileItem) {
        File file = new File(fileItem.getPath());
        Intent intent = new Intent(Intent.ACTION_VIEW);
        try {
            Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            intent.setDataAndType(uri, "*/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) { intent.setDataAndType(Uri.fromFile(file), "*/*"); }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(Intent.createChooser(intent, "Open with")); }
        catch (Exception e) { Toast.makeText(this, "No apps available", Toast.LENGTH_SHORT).show(); }
    }

    private void showRenameDialog(FileItem fileItem) {
        EditText input = new EditText(this);
        input.setText(fileItem.getName()); input.selectAll();
        new AlertDialog.Builder(this).setTitle("Rename").setView(input)
            .setPositiveButton("Rename", (d, w) -> {
                String newName = input.getText().toString().trim();
                if (!newName.isEmpty()) {
                    File src = new File(fileItem.getPath());
                    File dst = new File(src.getParent(), newName);
                    if (src.renameTo(dst)) loadDirectory(currentDirectory);
                    else Toast.makeText(this, "Rename failed", Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("Cancel", null).show();
    }

    private void showProperties(FileItem fileItem) {
        File f = new File(fileItem.getPath());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String size = f.isDirectory() ? getFolderSize(f) + " (folder)" : formatSize(f.length());
        String msg = "Name: " + f.getName()
            + "\\nPath: " + f.getParent()
            + "\\nSize: " + size
            + "\\nType: " + (f.isDirectory() ? "Folder" : getMimeType(f.getName()))
            + "\\nModified: " + sdf.format(new Date(f.lastModified()))
            + "\\nReadable: " + f.canRead()
            + "\\nWritable: " + f.canWrite();
        new AlertDialog.Builder(this).setTitle("Properties").setMessage(msg)
            .setPositiveButton("OK", null).show();
    }

    private long getFolderSize(File f) {
        long size = 0;
        File[] files = f.listFiles();
        if (files != null) for (File child : files) size += child.isDirectory() ? getFolderSize(child) : child.length();
        return size;
    }

    private void compressFile(FileItem fileItem) {
        Toast.makeText(this, "Compressing " + fileItem.getName() + "...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                File src = new File(fileItem.getPath());
                File zip = new File(src.getParent(), src.getName() + ".zip");
                java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(new FileOutputStream(zip));
                zipFile(src, src.getName(), zos);
                zos.close();
                runOnUiThread(() -> { loadDirectory(currentDirectory); Toast.makeText(this, "Compressed: " + zip.getName(), Toast.LENGTH_SHORT).show(); });
            } catch (Exception e) { runOnUiThread(() -> Toast.makeText(this, "Compression failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()); }
        }).start();
    }

    private void zipFile(File file, String name, java.util.zip.ZipOutputStream zos) throws IOException {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File c : children) zipFile(c, name + "/" + c.getName(), zos);
        } else {
            zos.putNextEntry(new java.util.zip.ZipEntry(name));
            FileInputStream fis = new FileInputStream(file);
            byte[] buf = new byte[8192]; int len;
            while ((len = fis.read(buf)) > 0) zos.write(buf, 0, len);
            fis.close(); zos.closeEntry();
        }
    }

    private void showBookmarks() {
        if (bookmarks.isEmpty()) { Toast.makeText(this, "No bookmarks yet. Long-press a folder and select 'Add Bookmark'", Toast.LENGTH_LONG).show(); return; }
        String[] names = new String[bookmarks.size()];
        for (int i = 0; i < bookmarks.size(); i++) names[i] = bookmarks.get(i).getName();
        new AlertDialog.Builder(this).setTitle("Bookmarks").setItems(names, (d, w) -> loadDirectory(bookmarks.get(w))).show();
    }

    private void showSortDialog() {
        String[] opts = {"Name", "Size", "Date Modified", "Type"};
        String[] modes = {"name", "size", "date", "type"};
        new AlertDialog.Builder(this).setTitle("Sort By").setItems(opts, (d, w) -> { sortMode = modes[w]; loadDirectory(currentDirectory); }).show();
    }

    private void showAppManager() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        List<String> userApps = new ArrayList<>();
        for (ApplicationInfo app : apps) {
            if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                try { userApps.add(pm.getApplicationLabel(app) + " (" + pm.getPackageInfo(app.packageName, 0).versionName + ")"); }
                catch (Exception e) { userApps.add(app.packageName); }
            }
        }
        String[] appArr = userApps.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Installed Apps (" + appArr.length + ")").setItems(appArr, (d, w) -> {
            String label = appArr[w];
            ApplicationInfo targetApp = null;
            for (ApplicationInfo app : apps) {
                if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                    try { if ((pm.getApplicationLabel(app) + " (" + pm.getPackageInfo(app.packageName, 0).versionName + ")").equals(label)) { targetApp = app; break; } }
                    catch (Exception ignored) {}
                }
            }
            if (targetApp != null) {
                final String pkg = targetApp.packageName;
                String[] opts = {"App Info", "Uninstall"};
                new AlertDialog.Builder(this).setTitle(label).setItems(opts, (d2, w2) -> {
                    if (w2 == 0) { Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg)); startActivity(i); }
                    else { Intent i = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg)); startActivity(i); }
                }).show();
            }
        }).show();
    }

    private void copyFile(File src, File dst) throws IOException {
        FileChannel in = null, out = null;
        try { in = new FileInputStream(src).getChannel(); out = new FileOutputStream(dst).getChannel(); in.transferTo(0, in.size(), out); }
        finally { if (in != null) in.close(); if (out != null) out.close(); }
    }

    private void copyDirectory(File src, File dst) throws IOException {
        dst.mkdirs();
        File[] files = src.listFiles();
        if (files != null) for (File f : files) {
            if (f.isDirectory()) copyDirectory(f, new File(dst, f.getName()));
            else copyFile(f, new File(dst, f.getName()));
        }
    }

    private String getMimeType(String filename) {
        String ext = filename.lastIndexOf(".") > 0 ? filename.substring(filename.lastIndexOf(".")).toLowerCase() : "";
        switch (ext) {
            case ".jpg": case ".jpeg": return "image/jpeg";
            case ".png": return "image/png";
            case ".gif": return "image/gif";
            case ".mp4": case ".mkv": case ".avi": return "video/mp4";
            case ".mp3": return "audio/mpeg";
            case ".pdf": return "application/pdf";
            case ".txt": return "text/plain";
            case ".apk": return "application/vnd.android.package-archive";
            case ".zip": return "application/zip";
            case ".doc": case ".docx": return "application/msword";
            case ".xls": case ".xlsx": return "application/vnd.ms-excel";
            case ".ppt": case ".pptx": return "application/vnd.ms-powerpoint";
            case ".html": return "text/html";
            default: return "*/*";
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0) + " KB";
        if (bytes < 1024L*1024*1024) return new DecimalFormat("#.#").format(bytes/(1024.0*1024)) + " MB";
        return new DecimalFormat("#.#").format(bytes/(1024.0*1024*1024)) + " GB";
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Sort").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "New File").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 3, 0, "Paste").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 4, 0, "App Manager").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 5, 0, "Select All").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                if (drawerLayout != null) drawerLayout.openDrawer(GravityCompat.START);
                else onBackPressed();
                return true;
            case 1: showSortDialog(); return true;
            case 2: showNewFileDialog(); return true;
            case 3: pasteFiles(); return true;
            case 4: showAppManager(); return true;
            case 5: selectAll(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void selectAll() {
        isSelectionMode = true;
        if (selectionBar != null) selectionBar.setVisibility(View.VISIBLE);
        if (adapter != null) adapter.setSelectionMode(true);
        selectedFiles.clear();
        selectedFiles.addAll(fileList);
        if (txtSelectionCount != null) txtSelectionCount.setText(selectedFiles.size() + " selected");
        if (adapter != null) adapter.setSelectedFiles(selectedFiles);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) { drawerLayout.closeDrawer(GravityCompat.START); return; }
        if (isSearchMode) { toggleSearch(false); return; }
        if (isSelectionMode) { exitSelectionMode(); return; }
        if (currentDirectory != null) {
            File root = Environment.getExternalStorageDirectory();
            if (!currentDirectory.getAbsolutePath().equals(root.getAbsolutePath())) {
                File parent = currentDirectory.getParentFile();
                if (parent != null) { loadDirectory(parent); return; }
            }
        }
        super.onBackPressed();
    }
}
""")

# Navigation drawer menu
write("app/src/main/res/menu/file_manager_nav.xml", """<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <group android:checkableBehavior="single">
        <item android:id="@+id/nav_internal" android:icon="@drawable/ic_filemanager" android:title="Internal Storage"/>
        <item android:id="@+id/nav_downloads" android:icon="@drawable/ic_download" android:title="Downloads"/>
        <item android:id="@+id/nav_documents" android:icon="@drawable/ic_pdf" android:title="Documents"/>
        <item android:id="@+id/nav_pictures" android:icon="@drawable/ic_image" android:title="Pictures"/>
        <item android:id="@+id/nav_music" android:icon="@drawable/ic_audio" android:title="Music"/>
        <item android:id="@+id/nav_movies" android:icon="@drawable/ic_video" android:title="Movies"/>
    </group>
    <group>
        <item android:id="@+id/nav_bookmarks" android:icon="@drawable/ic_check" android:title="Bookmarks"/>
        <item android:id="@+id/nav_apps" android:icon="@drawable/ic_app" android:title="App Manager"/>
    </group>
</menu>
""")

# Updated layout with DrawerLayout
write("app/src/main/res/layout/activity_file_manager.xml", """<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/drawerLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:background="#F5F5F5">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            app:titleTextColor="#FFFFFF"/>

        <LinearLayout
            android:id="@+id/pathBar"
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:background="#E3F2FD"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:paddingStart="8dp"
            android:paddingEnd="4dp">
            <ImageView
                android:id="@+id/btnHome"
                android:layout_width="28dp"
                android:layout_height="28dp"
                android:src="@drawable/ic_filemanager"
                android:tint="@color/primary"
                android:padding="2dp"/>
            <HorizontalScrollView
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:scrollbars="none">
                <TextView
                    android:id="@+id/txtCurrentPath"
                    android:layout_width="wrap_content"
                    android:layout_height="match_parent"
                    android:gravity="center_vertical"
                    android:paddingStart="6dp"
                    android:paddingEnd="6dp"
                    android:textSize="12sp"
                    android:textColor="#1565C0"
                    android:singleLine="true"/>
            </HorizontalScrollView>
            <ImageView
                android:id="@+id/btnSearch"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_search"
                android:tint="@color/primary"
                android:padding="4dp"
                android:background="?attr/selectableItemBackgroundBorderless"/>
            <ImageView
                android:id="@+id/btnViewToggle"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_view_grid"
                android:tint="@color/primary"
                android:padding="4dp"
                android:background="?attr/selectableItemBackgroundBorderless"/>
        </LinearLayout>

        <LinearLayout
            android:id="@+id/searchBar"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:orientation="horizontal"
            android:background="#FFFFFF"
            android:visibility="gone"
            android:gravity="center_vertical"
            android:paddingStart="12dp"
            android:paddingEnd="8dp"
            android:elevation="2dp">
            <EditText
                android:id="@+id/editSearch"
                android:layout_width="0dp"
                android:layout_height="match_parent"
                android:layout_weight="1"
                android:hint="Search files..."
                android:background="@null"
                android:inputType="text"
                android:imeOptions="actionSearch"/>
            <ImageView
                android:id="@+id/btnCloseSearch"
                android:layout_width="32dp"
                android:layout_height="32dp"
                android:src="@drawable/ic_clear"
                android:tint="#757575"
                android:background="?attr/selectableItemBackgroundBorderless"/>
        </LinearLayout>

        <LinearLayout
            android:id="@+id/selectionBar"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:orientation="horizontal"
            android:background="#1565C0"
            android:visibility="gone"
            android:gravity="center_vertical"
            android:paddingStart="12dp"
            android:paddingEnd="8dp">
            <TextView
                android:id="@+id/txtSelectionCount"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textColor="#FFFFFF"
                android:textSize="14sp"
                android:text="0 selected"/>
            <ImageView android:id="@+id/btnCopy" android:layout_width="36dp" android:layout_height="36dp" android:src="@drawable/ic_file" android:tint="#FFFFFF" android:padding="6dp" android:background="?attr/selectableItemBackgroundBorderless"/>
            <ImageView android:id="@+id/btnMove" android:layout_width="36dp" android:layout_height="36dp" android:src="@drawable/ic_swap" android:tint="#FFFFFF" android:padding="6dp" android:background="?attr/selectableItemBackgroundBorderless"/>
            <ImageView android:id="@+id/btnDelete" android:layout_width="36dp" android:layout_height="36dp" android:src="@drawable/ic_trash" android:tint="#FFFFFF" android:padding="6dp" android:background="?attr/selectableItemBackgroundBorderless"/>
            <ImageView android:id="@+id/btnShare" android:layout_width="36dp" android:layout_height="36dp" android:src="@drawable/ic_wifi" android:tint="#FFFFFF" android:padding="6dp" android:background="?attr/selectableItemBackgroundBorderless"/>
        </LinearLayout>

        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1">

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/recyclerFiles"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:clipToPadding="false"
                android:paddingBottom="72dp"/>

            <TextView
                android:id="@+id/txtEmpty"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center"
                android:text="Empty folder"
                android:textColor="#9E9E9E"
                android:textSize="16sp"
                android:visibility="gone"/>

            <com.google.android.material.floatingactionbutton.FloatingActionButton
                android:id="@+id/fabNewFolder"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="bottom|end"
                android:layout_margin="16dp"
                android:src="@drawable/ic_add_alarm"
                app:tint="#FFFFFF"
                app:backgroundTint="@color/primary"/>
        </FrameLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#FFFFFF"
            android:padding="6dp"
            android:elevation="4dp">
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">
                <TextView
                    android:id="@+id/txtStorageInfo"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:textSize="11sp"
                    android:textColor="#757575"/>
            </LinearLayout>
            <ProgressBar
                android:id="@+id/progressBarStorage"
                style="?android:attr/progressBarStyleHorizontal"
                android:layout_width="match_parent"
                android:layout_height="3dp"
                android:max="100"
                android:progressTint="@color/primary"
                android:layout_marginTop="2dp"/>
        </LinearLayout>

        <com.google.android.material.bottomnavigation.BottomNavigationView
            android:id="@+id/bottomNav"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            app:menu="@menu/file_manager_bottom_nav"/>

    </LinearLayout>

    <com.google.android.material.navigation.NavigationView
        android:id="@+id/navigationView"
        android:layout_width="280dp"
        android:layout_height="match_parent"
        android:layout_gravity="start"
        app:menu="@menu/file_manager_nav"
        app:headerLayout="@layout/nav_header_file_manager"/>

</androidx.drawerlayout.widget.DrawerLayout>
""")

# Nav header layout
write("app/src/main/res/layout/nav_header_file_manager.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="160dp"
    android:background="@color/primary"
    android:orientation="vertical"
    android:gravity="bottom"
    android:padding="16dp">
    <ImageView
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:src="@drawable/ic_filemanager"
        android:tint="#FFFFFF"/>
    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="File Manager"
        android:textColor="#FFFFFF"
        android:textSize="18sp"
        android:textStyle="bold"
        android:layout_marginTop="8dp"/>
    <TextView
        android:id="@+id/txtStorageHeader"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Internal Storage"
        android:textColor="#B3FFFFFF"
        android:textSize="13sp"/>
</LinearLayout>
""")

# Update FileListAdapter to handle selection highlighting and show more info
with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "r", encoding="utf-8", errors="ignore") as f:
    adapter_content = f.read()

# Add onMoreClick support and selection highlighting in onBindViewHolder
if "btnMore" not in adapter_content:
    adapter_content = adapter_content.replace(
        "holder.txtName.setText(fileItem.getName());",
        """holder.txtName.setText(fileItem.getName());
        // Show file size/type in details
        if (holder.txtDetails != null) {
            if (fileItem.isDirectory()) {
                holder.txtDetails.setText("Folder");
            } else {
                holder.txtDetails.setText(fileItem.getFormattedSize() + (fileItem.getExtension() != null ? " ? " + fileItem.getExtension().toUpperCase() : ""));
            }
        }
        // Selection highlight
        if (selectionMode && selectedItems.contains(fileItem)) {
            holder.itemView.setBackgroundColor(0x334285F4);
            android.view.View checkbox = holder.itemView.findViewById(R.id.imgCheckbox);
            if (checkbox != null) checkbox.setVisibility(android.view.View.VISIBLE);
        } else {
            holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            android.view.View checkbox = holder.itemView.findViewById(R.id.imgCheckbox);
            if (checkbox != null) checkbox.setVisibility(android.view.View.GONE);
        }
        // More button
        android.view.View btnMore = holder.itemView.findViewById(R.id.btnMore);
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> {
                if (listener != null && listener instanceof com.example.tool.tools.filemanager.FileManagerActivity) {
                    ((com.example.tool.tools.filemanager.FileManagerActivity) listener).showFileContextMenu(fileItem);
                }
            });
        }"""
    )
    with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "w", encoding="utf-8") as f:
        f.write(adapter_content)
    print("Updated FileListAdapter")

print("All files written successfully!")
