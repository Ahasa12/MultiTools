with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

# Replace lines 187-190 (0-indexed) with proper onBackPressed method
new_lines = lines[:187] + [
    "    @Override\n",
    "    public void onBackPressed() {\n",
    "        if (currentDirectory != null && !currentDirectory.getAbsolutePath().equals(\n",
    "                android.os.Environment.getExternalStorageDirectory().getAbsolutePath())) {\n",
    "            java.io.File parent = currentDirectory.getParentFile();\n",
    "            if (parent != null) { loadDirectory(parent); return; }\n",
    "        }\n",
    "        super.onBackPressed();\n",
    "    }\n",
    "}\n"
]

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.writelines(new_lines)
print("Done")
