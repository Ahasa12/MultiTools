with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

perm_code = """
    private void checkStoragePermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            if (!android.os.Environment.isExternalStorageManager()) {
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Storage Permission Required")
                    .setMessage("This app needs full storage access to manage files. Please grant 'All Files Access' permission.")
                    .setPositiveButton("Grant", (d, w) -> {
                        try {
                            android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                            intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        } catch (Exception e) {
                            android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                            startActivity(intent);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            }
        } else {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1001);
            }
        }
    }
"""

# Add method before last closing brace
last = content.rfind("}")
content = content[:last] + perm_code + "\n}"

# Call it in onCreate after initViews
content = content.replace(
    "setupDrawer(toolbar);",
    "checkStoragePermission();\n        setupDrawer(toolbar);"
)

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
