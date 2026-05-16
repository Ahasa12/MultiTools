import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# Main layout
write("app/src/main/res/layout/activity_file_manager.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F5F5F5">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"/>

    <LinearLayout
        android:id="@+id/pathBar"
        android:layout_width="match_parent"
        android:layout_height="40dp"
        android:background="#E3F2FD"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:paddingStart="8dp">
        <ImageView
            android:id="@+id/btnHome"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_filemanager"
            android:tint="@color/primary"/>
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
                android:paddingStart="8dp"
                android:textSize="13sp"
                android:textColor="#1565C0"/>
        </HorizontalScrollView>
        <ImageView
            android:id="@+id/btnViewToggle"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:src="@drawable/ic_view_list"
            android:tint="@color/primary"
            android:padding="4dp"/>
        <ImageView
            android:id="@+id/btnSearch"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:src="@drawable/ic_search"
            android:tint="@color/primary"
            android:padding="4dp"/>
    </LinearLayout>

    <LinearLayout
        android:id="@+id/searchBar"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:orientation="horizontal"
        android:background="#FFFFFF"
        android:visibility="gone"
        android:gravity="center_vertical"
        android:paddingStart="8dp"
        android:paddingEnd="8dp">
        <EditText
            android:id="@+id/editSearch"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:hint="Search files..."
            android:background="@null"
            android:inputType="text"/>
        <ImageView
            android:id="@+id/btnCloseSearch"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:src="@drawable/ic_clear"
            android:tint="#757575"/>
    </LinearLayout>

    <LinearLayout
        android:id="@+id/selectionBar"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:orientation="horizontal"
        android:background="#1565C0"
        android:visibility="gone"
        android:gravity="center_vertical"
        android:paddingStart="8dp"
        android:paddingEnd="8dp">
        <TextView
            android:id="@+id/txtSelectionCount"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:textColor="#FFFFFF"
            android:textSize="14sp"
            android:text="0 selected"/>
        <ImageView android:id="@+id/btnCopy" android:layout_width="32dp" android:layout_height="32dp" android:src="@drawable/ic_file" android:tint="#FFFFFF" android:padding="4dp"/>
        <ImageView android:id="@+id/btnMove" android:layout_width="32dp" android:layout_height="32dp" android:src="@drawable/ic_file" android:tint="#FFFFFF" android:padding="4dp"/>
        <ImageView android:id="@+id/btnDelete" android:layout_width="32dp" android:layout_height="32dp" android:src="@drawable/ic_trash" android:tint="#FFFFFF" android:padding="4dp"/>
        <ImageView android:id="@+id/btnShare" android:layout_width="32dp" android:layout_height="32dp" android:src="@drawable/ic_file" android:tint="#FFFFFF" android:padding="4dp"/>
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
            android:paddingBottom="8dp"/>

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
            xmlns:app="http://schemas.android.com/apk/res-auto"/>
    </FrameLayout>

    <LinearLayout
        android:id="@+id/storageBar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:background="#FFFFFF"
        android:padding="8dp">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/txtStorageInfo"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textSize="11sp"
                android:textColor="#757575"/>
        </LinearLayout>
        <ProgressBar
            android:id="@+id/progressBarStorage"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="4dp"
            android:max="100"
            android:progressTint="@color/primary"/>
    </LinearLayout>

    <com.google.android.material.bottomnavigation.BottomNavigationView
        android:id="@+id/bottomNav"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:menu="@menu/file_manager_bottom_nav.xml"
        xmlns:app="http://schemas.android.com/apk/res-auto"/>
</LinearLayout>
""")

# Update bottom nav menu
write("app/src/main/res/menu/file_manager_bottom_nav.xml", """<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@+id/nav_files" android:icon="@drawable/ic_filemanager" android:title="Files"/>
    <item android:id="@+id/nav_categories" android:icon="@drawable/ic_view_grid" android:title="Categories"/>
    <item android:id="@+id/nav_storage" android:icon="@drawable/ic_settings" android:title="Storage"/>
    <item android:id="@+id/nav_cloud" android:icon="@drawable/ic_wifi" android:title="Cloud"/>
</menu>
""")

# File item layout
write("app/src/main/res/layout/layout_file_list_item.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/itemRoot"
    android:layout_width="match_parent"
    android:layout_height="56dp"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:paddingStart="12dp"
    android:paddingEnd="12dp"
    android:background="?attr/selectableItemBackground">
    <ImageView
        android:id="@+id/imgCheckbox"
        android:layout_width="24dp"
        android:layout_height="24dp"
        android:src="@drawable/ic_check"
        android:tint="@color/primary"
        android:visibility="gone"/>
    <ImageView
        android:id="@+id/imgIcon"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:layout_marginStart="4dp"
        android:scaleType="centerCrop"/>
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical"
        android:paddingStart="12dp">
        <TextView
            android:id="@+id/txtName"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="14sp"
            android:textColor="#212121"
            android:singleLine="true"
            android:ellipsize="middle"/>
        <TextView
            android:id="@+id/txtDetails"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="11sp"
            android:textColor="#757575"/>
    </LinearLayout>
    <ImageView
        android:id="@+id/btnMore"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:src="@drawable/ic_settings"
        android:tint="#9E9E9E"
        android:padding="4dp"
        android:background="?attr/selectableItemBackgroundBorderless"/>
</LinearLayout>
""")

# Full FileManagerActivity
write("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", """package com.example.tool.tools.filemanager;

import android.app.AlertDialog;
import android.content.Intent;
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
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.FileItem;
import com.example.tool.ui.adapters.FileListAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

    private File currentDirectory;
    private boolean isGridView = false;
    private boolean isSelectionMode = false;
    private boolean isSearchMode = false;
    private List<FileItem> selectedFiles = new ArrayList<>();
    private List<FileItem> clipboardFiles = new ArrayList<>();
    private boolean isCutOperation = false;
    private String currentCategory = "all";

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
        setupBottomNav();
        setupSearch();
        setupSelectionBar();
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

    private void setupBottomNav() {
        if (bottomNav == null) return;
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_files) {
                currentCategory = "all";
                loadDirectory(Environment.getExternalStorageDirectory());
                return true;
            } else if (id == R.id.nav_categories) {
                showCategoriesDialog();
                return true;
            } else if (id == R.id.nav_storage) {
                showStorageAnalysis();
                return true;
            } else if (id == R.id.nav_cloud) {
                showCloudOptions();
                return true;
            }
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

    private void setupSelectionBar() {}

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
    }

    private void searchFiles(String query) {
        if (query.isEmpty()) { adapter.updateFiles(fileList); return; }
        List<FileItem> results = new ArrayList<>();
        searchRecursive(currentDirectory, query.toLowerCase(), results);
        adapter.updateFiles(results);
        if (txtEmpty != null) txtEmpty.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void searchRecursive(File dir, String query, List<FileItem> results) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.getName().toLowerCase().contains(query)) {
                results.add(createFileItem(f));
            }
            if (f.isDirectory()) searchRecursive(f, query, results);
        }
    }

    public void loadDirectory(File directory) {
        currentDirectory = directory;
        selectedFiles.clear();
        isSelectionMode = false;
        if (selectionBar != null) selectionBar.setVisibility(View.GONE);

        if (txtCurrentPath != null) txtCurrentPath.setText(directory.getAbsolutePath());
        updateStorageInfo();

        File[] files = directory.listFiles();
        fileList.clear();
        if (files != null) {
            Arrays.sort(files, (a, b) -> {
                if (a.isDirectory() && !b.isDirectory()) return -1;
                if (!a.isDirectory() && b.isDirectory()) return 1;
                return a.getName().compareToIgnoreCase(b.getName());
            });
            for (File f : files) {
                if (!f.getName().startsWith(".")) fileList.add(createFileItem(f));
            }
        }
        adapter.updateFiles(fileList);
        if (txtEmpty != null) txtEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private FileItem createFileItem(File f) {
        FileItem item = new FileItem();
        item.setName(f.getName());
        item.setPath(f.getAbsolutePath());
        item.setDirectory(f.isDirectory());
        item.setSize(f.length());
        if (f.isDirectory()) {
            item.setMimeType("folder");
            File[] children = f.listFiles();
            int count = children != null ? children.length : 0;
            item.setDetails(count + " items");
        } else {
            item.setMimeType(getMimeType(f.getName()));
            item.setDetails(formatSize(f.length()));
        }
        return item;
    }

    private void updateStorageInfo() {
        File storage = Environment.getExternalStorageDirectory();
        long total = storage.getTotalSpace();
        long free = storage.getFreeSpace();
        long used = total - free;
        if (txtStorageInfo != null) {
            txtStorageInfo.setText(formatSize(used) + " used of " + formatSize(total) + " ? " + formatSize(free) + " free");
        }
        if (progressBarStorage != null && total > 0) {
            progressBarStorage.setProgress((int)(used * 100 / total));
        }
    }

    private void showCategoriesDialog() {
        String[] categories = {"Images", "Videos", "Audio", "Documents", "APKs", "Archives", "Downloads"};
        new AlertDialog.Builder(this)
            .setTitle("Categories")
            .setItems(categories, (d, which) -> loadCategory(categories[which]))
            .show();
    }

    private void loadCategory(String category) {
        currentCategory = category;
        String[] extensions;
        switch (category) {
            case "Images": extensions = new String[]{".jpg",".jpeg",".png",".gif",".bmp",".webp"}; break;
            case "Videos": extensions = new String[]{".mp4",".mkv",".avi",".mov",".3gp"}; break;
            case "Audio": extensions = new String[]{".mp3",".wav",".flac",".aac",".ogg"}; break;
            case "Documents": extensions = new String[]{".pdf",".doc",".docx",".txt",".xls",".xlsx",".ppt"}; break;
            case "APKs": extensions = new String[]{".apk"}; break;
            case "Archives": extensions = new String[]{".zip",".rar",".tar",".gz",".7z"}; break;
            case "Downloads": loadDirectory(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)); return;
            default: extensions = new String[]{}; break;
        }
        List<FileItem> results = new ArrayList<>();
        searchByExtension(Environment.getExternalStorageDirectory(), extensions, results);
        fileList.clear();
        fileList.addAll(results);
        adapter.updateFiles(fileList);
        if (txtCurrentPath != null) txtCurrentPath.setText(category);
        if (txtEmpty != null) txtEmpty.setVisibility(fileList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void searchByExtension(File dir, String[] extensions, List<FileItem> results) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) { searchByExtension(f, extensions, results); }
            else {
                String name = f.getName().toLowerCase();
                for (String ext : extensions) { if (name.endsWith(ext)) { results.add(createFileItem(f)); break; } }
            }
        }
    }

    private void showStorageAnalysis() {
        File storage = Environment.getExternalStorageDirectory();
        long total = storage.getTotalSpace();
        long free = storage.getFreeSpace();
        long used = total - free;
        new AlertDialog.Builder(this)
            .setTitle("Storage Analysis")
            .setMessage("Total: " + formatSize(total) + "\\nUsed: " + formatSize(used) + "\\nFree: " + formatSize(free) + "\\nUsage: " + (used*100/total) + "%")
            .setPositiveButton("OK", null)
            .show();
    }

    private void showCloudOptions() {
        String[] options = {"Google Drive", "Dropbox", "OneDrive", "FTP Server", "WebDAV", "Wi-Fi Transfer"};
        new AlertDialog.Builder(this)
            .setTitle("Cloud & Network Storage")
            .setItems(options, (d, which) -> Toast.makeText(this, options[which] + " - Configure in Settings", Toast.LENGTH_SHORT).show())
            .show();
    }

    private void showNewFolderDialog() {
        EditText input = new EditText(this);
        input.setHint("Folder name");
        new AlertDialog.Builder(this)
            .setTitle("New Folder")
            .setView(input)
            .setPositiveButton("Create", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    File newDir = new File(currentDirectory, name);
                    if (newDir.mkdir()) { loadDirectory(currentDirectory); }
                    else { Toast.makeText(this, "Failed to create folder", Toast.LENGTH_SHORT).show(); }
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteSelected() {
        if (selectedFiles.isEmpty()) return;
        new AlertDialog.Builder(this)
            .setTitle("Delete " + selectedFiles.size() + " item(s)?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete", (d, w) -> {
                for (FileItem item : selectedFiles) deleteRecursive(new File(item.getPath()));
                exitSelectionMode();
                loadDirectory(currentDirectory);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteRecursive(File f) {
        if (f.isDirectory()) { File[] children = f.listFiles(); if (children != null) for (File c : children) deleteRecursive(c); }
        f.delete();
    }

    private void copySelected() {
        clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCutOperation = false;
        Toast.makeText(this, selectedFiles.size() + " item(s) copied", Toast.LENGTH_SHORT).show();
        exitSelectionMode();
    }

    private void moveSelected() {
        clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); isCutOperation = true;
        Toast.makeText(this, selectedFiles.size() + " item(s) cut", Toast.LENGTH_SHORT).show();
        exitSelectionMode();
    }

    private void shareSelected() {
        if (selectedFiles.isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
        intent.setType("*/*");
        ArrayList<Uri> uris = new ArrayList<>();
        for (FileItem item : selectedFiles) uris.add(Uri.fromFile(new File(item.getPath())));
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent, "Share files"));
    }

    private void exitSelectionMode() {
        isSelectionMode = false; selectedFiles.clear();
        if (selectionBar != null) selectionBar.setVisibility(View.GONE);
        adapter.setSelectionMode(false);
    }

    @Override
    public void onFileClick(FileItem fileItem) {
        if (isSelectionMode) {
            toggleSelection(fileItem); return;
        }
        if (!clipboardFiles.isEmpty() && new File(fileItem.getPath()).isDirectory()) {
            pasteFiles(new File(fileItem.getPath())); return;
        }
        if (fileItem.isDirectory()) { loadDirectory(new File(fileItem.getPath())); }
        else { openFile(fileItem); }
    }

    @Override
    public void onFileLongClick(FileItem fileItem) {
        if (!isSelectionMode) {
            isSelectionMode = true;
            if (selectionBar != null) selectionBar.setVisibility(View.VISIBLE);
            adapter.setSelectionMode(true);
        }
        toggleSelection(fileItem);
    }

    private void toggleSelection(FileItem item) {
        if (selectedFiles.contains(item)) selectedFiles.remove(item);
        else selectedFiles.add(item);
        if (txtSelectionCount != null) txtSelectionCount.setText(selectedFiles.size() + " selected");
        if (selectedFiles.isEmpty()) exitSelectionMode();
        adapter.setSelectedFiles(selectedFiles);
    }

    private void pasteFiles(File targetDir) {
        new Thread(() -> {
            for (FileItem item : clipboardFiles) {
                File src = new File(item.getPath());
                File dst = new File(targetDir, src.getName());
                try {
                    if (src.isDirectory()) copyDirectory(src, dst);
                    else copyFile(src, dst);
                    if (isCutOperation) deleteRecursive(src);
                } catch (IOException e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
            clipboardFiles.clear();
            runOnUiThread(() -> { loadDirectory(currentDirectory); Toast.makeText(this, "Paste complete", Toast.LENGTH_SHORT).show(); });
        }).start();
    }

    private void copyFile(File src, File dst) throws IOException {
        FileChannel in = new FileInputStream(src).getChannel();
        FileChannel out = new FileOutputStream(dst).getChannel();
        in.transferTo(0, in.size(), out);
        in.close(); out.close();
    }

    private void copyDirectory(File src, File dst) throws IOException {
        dst.mkdirs();
        File[] files = src.listFiles();
        if (files != null) for (File f : files) {
            if (f.isDirectory()) copyDirectory(f, new File(dst, f.getName()));
            else copyFile(f, new File(dst, f.getName()));
        }
    }

    private void openFile(FileItem fileItem) {
        File file = new File(fileItem.getPath());
        String mime = getMimeType(file.getName());
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        intent.setDataAndType(uri, mime);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { startActivity(intent); }
        catch (Exception e) { Toast.makeText(this, "No app to open " + fileItem.getName(), Toast.LENGTH_SHORT).show(); }
    }

    private void showFileContextMenu(FileItem fileItem) {
        String[] options = {"Open", "Copy", "Move", "Rename", "Delete", "Share", "Properties"};
        new AlertDialog.Builder(this)
            .setTitle(fileItem.getName())
            .setItems(options, (d, which) -> {
                switch (which) {
                    case 0: onFileClick(fileItem); break;
                    case 1: clipboardFiles.clear(); clipboardFiles.add(fileItem); isCutOperation=false; Toast.makeText(this,"Copied",Toast.LENGTH_SHORT).show(); break;
                    case 2: clipboardFiles.clear(); clipboardFiles.add(fileItem); isCutOperation=true; Toast.makeText(this,"Cut",Toast.LENGTH_SHORT).show(); break;
                    case 3: showRenameDialog(fileItem); break;
                    case 4: selectedFiles.clear(); selectedFiles.add(fileItem); deleteSelected(); break;
                    case 5: selectedFiles.clear(); selectedFiles.add(fileItem); shareSelected(); break;
                    case 6: showProperties(fileItem); break;
                }
            }).show();
    }

    private void showRenameDialog(FileItem fileItem) {
        EditText input = new EditText(this);
        input.setText(fileItem.getName());
        input.selectAll();
        new AlertDialog.Builder(this)
            .setTitle("Rename")
            .setView(input)
            .setPositiveButton("Rename", (d, w) -> {
                String newName = input.getText().toString().trim();
                if (!newName.isEmpty()) {
                    File src = new File(fileItem.getPath());
                    File dst = new File(src.getParent(), newName);
                    if (src.renameTo(dst)) loadDirectory(currentDirectory);
                    else Toast.makeText(this, "Rename failed", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null).show();
    }

    private void showProperties(FileItem fileItem) {
        File f = new File(fileItem.getPath());
        String msg = "Name: " + f.getName() + "\\nPath: " + f.getParent() + "\\nSize: " + formatSize(f.length()) + "\\nType: " + (f.isDirectory() ? "Folder" : getMimeType(f.getName())) + "\\nModified: " + new java.util.Date(f.lastModified());
        new AlertDialog.Builder(this).setTitle("Properties").setMessage(msg).setPositiveButton("OK", null).show();
    }

    private String getMimeType(String filename) {
        String ext = filename.lastIndexOf(".") > 0 ? filename.substring(filename.lastIndexOf(".")).toLowerCase() : "";
        switch (ext) {
            case ".jpg": case ".jpeg": return "image/jpeg";
            case ".png": return "image/png";
            case ".gif": return "image/gif";
            case ".mp4": case ".mkv": return "video/mp4";
            case ".mp3": return "audio/mpeg";
            case ".pdf": return "application/pdf";
            case ".txt": return "text/plain";
            case ".apk": return "application/vnd.android.package-archive";
            case ".zip": return "application/zip";
            case ".doc": case ".docx": return "application/msword";
            default: return "*/*";
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return new DecimalFormat("#.#").format(bytes/1024.0) + " KB";
        if (bytes < 1024*1024*1024) return new DecimalFormat("#.#").format(bytes/(1024.0*1024)) + " MB";
        return new DecimalFormat("#.#").format(bytes/(1024.0*1024*1024)) + " GB";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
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

print("Done! All files written.")
