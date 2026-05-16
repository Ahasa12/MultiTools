with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add bottom nav setup after bottomNav is found in onCreate
nav_setup = """
        // Setup bottom navigation
        BottomNavigationView bottomNavView = findViewById(R.id.bottomNav);
        if (bottomNavView != null) {
            bottomNavView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_files) {
                    loadDirectory(Environment.getExternalStorageDirectory());
                    return true;
                } else if (id == R.id.nav_storage) {
                    android.widget.Toast.makeText(this, "Storage: " + 
                        Environment.getExternalStorageDirectory().getFreeSpace()/1024/1024 + " MB free", 
                        android.widget.Toast.LENGTH_LONG).show();
                    return true;
                } else if (id == R.id.nav_cloud) {
                    android.widget.Toast.makeText(this, "Cloud storage not configured", 
                        android.widget.Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
        }
"""

# Insert before the last closing brace of onCreate
content = content.replace(
    "private void showFileContextMenu",
    nav_setup + "\n    private void showFileContextMenu"
)

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
