with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Fix the broken onBackPressed method
content = content.replace(
    "    }\n        super.onBackPressed();\n    }\n}",
    """    }

    @Override
    public void onBackPressed() {
        if (currentDirectory != null && !currentDirectory.getAbsolutePath().equals(
                android.os.Environment.getExternalStorageDirectory().getAbsolutePath())) {
            java.io.File parent = currentDirectory.getParentFile();
            if (parent != null) { loadDirectory(parent); return; }
        }
        super.onBackPressed();
    }
}"""
)

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
