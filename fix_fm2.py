import re

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Remove the misplaced nav setup block outside methods
content = re.sub(r'\n        // Setup bottom navigation.*?}\n        }\n', '\n', content, flags=re.DOTALL)

# Now insert it properly inside onCreate before the closing brace
# Find the end of onCreate by looking for the pattern
nav_code = """
        // Setup bottom navigation
        BottomNavigationView bottomNavView = findViewById(R.id.bottomNav);
        if (bottomNavView != null) {
            bottomNavView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_files) {
                    loadDirectory(Environment.getExternalStorageDirectory());
                    return true;
                } else if (id == R.id.nav_storage) {
                    android.widget.Toast.makeText(FileManagerActivity.this, "Storage: " +
                        Environment.getExternalStorageDirectory().getFreeSpace()/1024/1024 + " MB free",
                        android.widget.Toast.LENGTH_LONG).show();
                    return true;
                } else if (id == R.id.nav_cloud) {
                    android.widget.Toast.makeText(FileManagerActivity.this, "Cloud storage not configured",
                        android.widget.Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
        }
"""

# Insert inside onCreate - find "loadDirectory" first call and insert after it
content = content.replace(
    "loadDirectory(Environment.getExternalStorageDirectory());\n    }",
    "loadDirectory(Environment.getExternalStorageDirectory());" + nav_code + "\n    }",
    1
)

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
