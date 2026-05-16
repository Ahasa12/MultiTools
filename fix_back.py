import os, glob

def add_back_support(path, class_name):
    try:
        with open(path, "r", encoding="utf-8", errors="ignore") as f:
            content = f.read()
        
        changed = False
        
        # Add setDisplayHomeAsUpEnabled if missing
        if "setDisplayHomeAsUpEnabled" not in content and "setSupportActionBar" in content:
            content = content.replace(
                "setSupportActionBar(toolbar);",
                """setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);"""
            )
            changed = True
        
        # Add onOptionsItemSelected if missing
        if "onOptionsItemSelected" not in content:
            content = content.replace(
                "\n    @Override\n    protected void onDestroy",
                """\n    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }\n\n    @Override\n    protected void onDestroy"""
            )
            # If onDestroy not found, add before last closing brace
            if "onOptionsItemSelected" not in content:
                last = content.rfind("}")
                content = content[:last] + """
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}"""
            changed = True
        
        # Make sure home button is handled in existing onOptionsItemSelected
        if "onOptionsItemSelected" in content and "android.R.id.home" not in content:
            content = content.replace(
                "public boolean onOptionsItemSelected(",
                """public boolean onOptionsItemSelected("""
            )
            # Find the method and add home handling
            idx = content.find("public boolean onOptionsItemSelected(")
            if idx > 0:
                body_start = content.find("{", idx)
                content = content[:body_start+1] + "\n        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }" + content[body_start+1:]
            changed = True
        
        if changed:
            with open(path, "w", encoding="utf-8") as f:
                f.write(content)
            print(f"Fixed: {class_name}")
        else:
            print(f"Already OK: {class_name}")
            
    except Exception as e:
        print(f"Error on {class_name}: {e}")

def ensure_toolbar_back(path, class_name):
    """Ensure toolbar exists and back is enabled"""
    try:
        with open(path, "r", encoding="utf-8", errors="ignore") as f:
            content = f.read()
        
        # Check if getSupportActionBar back is set
        if "setDisplayHomeAsUpEnabled(true)" not in content:
            # Find setSupportActionBar call and add back button
            if "setSupportActionBar" in content:
                content = content.replace(
                    "setSupportActionBar(toolbar);",
                    """setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);"""
                )
                with open(path, "w", encoding="utf-8") as f:
                    f.write(content)
                print(f"Added back button to: {class_name}")
            elif "Toolbar toolbar" in content or "toolbar = findViewById" in content:
                print(f"Has toolbar but no setSupportActionBar: {class_name}")
        
        # Ensure home key handled
        if "android.R.id.home" not in content and "onOptionsItemSelected" in content:
            idx = content.find("public boolean onOptionsItemSelected(")
            if idx > 0:
                body_start = content.find("{", idx)
                content = content[:body_start+1] + "\n        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }" + content[body_start+1:]
                with open(path, "w", encoding="utf-8") as f:
                    f.write(content)
                print(f"Added home handler to: {class_name}")
                
    except Exception as e:
        print(f"Error: {e}")

base = "app/src/main/java/com/example/tool/tools/"

files = {
    base + "calculator/CalculatorActivity.java": "Calculator",
    base + "filemanager/FileManagerActivity.java": "FileManager", 
    base + "notes/NotesActivity.java": "Notes",
    base + "scanner/CamScannerActivity.java": "Scanner",
    base + "download/DownloadManagerActivity.java": "DownloadManager",
    base + "cleaner/CleanerActivity.java": "Cleaner",
    base + "qrcode/QRCodeActivity.java": "QRCode",
    base + "sensors/CompassActivity.java": "Compass",
}

for path, name in files.items():
    if os.path.exists(path):
        ensure_toolbar_back(path, name)
        add_back_support(path, name)
    else:
        print(f"NOT FOUND: {path}")

# Special fix for Calculator - it may not have a toolbar at all
calc_path = base + "calculator/CalculatorActivity.java"
with open(calc_path, "r", encoding="utf-8", errors="ignore") as f:
    calc = f.read()

if "Toolbar" not in calc:
    # Add toolbar programmatically via onKeyDown
    if "onKeyDown" not in calc and "onBackPressed" not in calc:
        last = calc.rfind("}")
        calc = calc[:last] + """
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}"""
        with open(calc_path, "w", encoding="utf-8") as f:
            f.write(calc)
        print("Added back to Calculator")

# Fix FileManager back button - already has onBackPressed but make sure toolbar shows back arrow
fm_path = base + "filemanager/FileManagerActivity.java"
with open(fm_path, "r", encoding="utf-8", errors="ignore") as f:
    fm = f.read()
if "setDisplayHomeAsUpEnabled" not in fm:
    fm = fm.replace(
        "getSupportActionBar().setTitle",
        "getSupportActionBar().setDisplayHomeAsUpEnabled(true);\n        getSupportActionBar().setTitle"
    )
    with open(fm_path, "w", encoding="utf-8") as f:
        f.write(fm)
    print("Fixed FileManager toolbar back")

print("\nAll done! Building...")
