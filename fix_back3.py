import os, re

def inject_back_button(java_path, layout_path, title):
    if not os.path.exists(java_path):
        print(f"NOT FOUND: {java_path}"); return

    # Fix layout - add toolbar if missing
    if os.path.exists(layout_path):
        with open(layout_path, "r", encoding="utf-8", errors="ignore") as f:
            layout = f.read()
        if "toolbar" not in layout.lower():
            # Find root layout opening tag and insert toolbar after it
            # Look for first child element after root
            toolbar_xml = """    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar"/>
"""
            # Insert after the root layout opening tag
            match = re.search(r'(<(?:LinearLayout|RelativeLayout|FrameLayout|CoordinatorLayout|androidx\.\S+)[^>]*>)', layout, re.DOTALL)
            if match:
                insert_pos = match.end()
                layout = layout[:insert_pos] + "\n" + toolbar_xml + layout[insert_pos:]
                with open(layout_path, "w", encoding="utf-8") as f:
                    f.write(layout)
                print(f"Added toolbar to layout: {layout_path}")

    # Fix Java file
    with open(java_path, "r", encoding="utf-8", errors="ignore") as f:
        content = f.read()

    # Add toolbar setup in onCreate after setContentView
    if "setSupportActionBar" not in content:
        content = content.replace(
            "setContentView(",
            "setContentView("
        )
        # Find setContentView line end and insert toolbar setup after
        idx = content.find("setContentView(")
        if idx >= 0:
            end = content.find(";", idx)
            toolbar_setup = """
        // Setup toolbar with back button
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
                getSupportActionBar().setTitle(\"""" + title + """\");
            }
        }"""
            content = content[:end+1] + toolbar_setup + content[end+1:]

    # Add/fix onOptionsItemSelected
    if "onOptionsItemSelected" not in content:
        last = content.rfind("}")
        content = content[:last] + """
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}"""
    elif "android.R.id.home" not in content:
        idx = content.find("public boolean onOptionsItemSelected(")
        if idx >= 0:
            brace = content.find("{", idx)
            content = content[:brace+1] + "\n        if (item.getItemId() == android.R.id.home) { finish(); return true; }" + content[brace+1:]

    with open(java_path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"Fixed: {title}")

base_j = "app/src/main/java/com/example/tool/tools/"
base_l = "app/src/main/res/layout/"

tools = [
    (base_j + "filemanager/FileManagerActivity.java", base_l + "activity_file_manager.xml", "File Manager"),
    (base_j + "notes/NotesActivity.java", base_l + "activity_notes.xml", "Notes"),
    (base_j + "scanner/CamScannerActivity.java", base_l + "activity_cam_scanner.xml", "Scanner"),
    (base_j + "download/DownloadManagerActivity.java", base_l + "activity_download_manager.xml", "Downloads"),
    (base_j + "cleaner/CleanerActivity.java", base_l + "activity_cleaner.xml", "Cleaner"),
    (base_j + "qrcode/QRCodeActivity.java", base_l + "activity_qr_code.xml", "QR Code"),
    (base_j + "sensors/CompassActivity.java", base_l + "activity_compass.xml", "Compass"),
]

for java, layout, title in tools:
    inject_back_button(java, layout, title)

print("All done!")
