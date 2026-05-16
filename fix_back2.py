import os

def fix_activity(path, name):
    if not os.path.exists(path):
        print(f"NOT FOUND: {path}")
        return
    with open(path, "r", encoding="utf-8", errors="ignore") as f:
        content = f.read()

    # Step 1: Ensure setDisplayHomeAsUpEnabled(true) after setSupportActionBar
    if "setSupportActionBar" in content:
        # Remove any existing setDisplayHomeAsUpEnabled to avoid duplicates
        import re
        content = re.sub(r'\s*if\s*\(getSupportActionBar\(\)[^}]+setDisplayHomeAsUpEnabled[^}]+\}\s*', '\n', content)
        content = re.sub(r'\s*getSupportActionBar\(\)\.setDisplayHomeAsUpEnabled[^;]+;\s*', '\n', content)
        # Now add it fresh after every setSupportActionBar call
        content = content.replace(
            "setSupportActionBar(toolbar);",
            "setSupportActionBar(toolbar);\n        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setHomeButtonEnabled(true); }"
        )

    # Step 2: Ensure onOptionsItemSelected handles home
    if "onOptionsItemSelected" not in content:
        last = content.rfind("}")
        content = content[:last] + """
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}"""
    else:
        # Make sure home is handled inside existing method
        if "android.R.id.home" not in content:
            idx = content.find("public boolean onOptionsItemSelected(")
            if idx >= 0:
                brace = content.find("{", idx)
                content = content[:brace+1] + "\n        if (item.getItemId() == android.R.id.home) { finish(); return true; }" + content[brace+1:]

    with open(path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"Fixed: {name}")

# Fix Calculator specially - add toolbar to layout and activity
calc_layout = "app/src/main/res/layout/activity_calculator.xml"
with open(calc_layout, "r", encoding="utf-8", errors="ignore") as f:
    layout = f.read()
if "Toolbar" not in layout and "toolbar" not in layout:
    layout = layout.replace(
        "<LinearLayout xmlns:android",
        """<LinearLayout xmlns:android"""
    )
    # Add toolbar at top of ScrollView's inner LinearLayout
    layout = layout.replace(
        """    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="4dp">""",
        """    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="4dp">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="#1a1a2e"
            xmlns:app="http://schemas.android.com/apk/res-auto"
            app:titleTextColor="#FFFFFF"
            app:title="Calculator"/>"""
    )
    with open(calc_layout, "w", encoding="utf-8") as f:
        f.write(layout)
    print("Added toolbar to calculator layout")

# Fix CalculatorActivity to setup toolbar
calc_path = "app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java"
with open(calc_path, "r", encoding="utf-8", errors="ignore") as f:
    calc = f.read()
if "setSupportActionBar" not in calc:
    calc = calc.replace(
        "setContentView(R.layout.activity_calculator);",
        """setContentView(R.layout.activity_calculator);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) { setSupportActionBar(toolbar); if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setHomeButtonEnabled(true); } }"""
    )
    if "onOptionsItemSelected" not in calc:
        last = calc.rfind("}")
        calc = calc[:last] + """
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}"""
    with open(calc_path, "w", encoding="utf-8") as f:
        f.write(calc)
    print("Fixed Calculator activity")

base = "app/src/main/java/com/example/tool/tools/"
activities = [
    (base + "filemanager/FileManagerActivity.java", "FileManager"),
    (base + "notes/NotesActivity.java", "Notes"),
    (base + "scanner/CamScannerActivity.java", "Scanner"),
    (base + "download/DownloadManagerActivity.java", "DownloadManager"),
    (base + "cleaner/CleanerActivity.java", "Cleaner"),
    (base + "qrcode/QRCodeActivity.java", "QRCode"),
    (base + "sensors/CompassActivity.java", "Compass"),
]

for path, name in activities:
    fix_activity(path, name)

print("Done!")
