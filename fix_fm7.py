with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

methods = """
    private void loadDirectory(java.io.File directory) {
        currentDirectory = directory;
        if (txtCurrentPath != null) txtCurrentPath.setText(directory.getAbsolutePath());
        java.util.List<com.example.tool.models.FileItem> items = new java.util.ArrayList<>();
        java.io.File[] files = directory.listFiles();
        if (files != null) {
            java.util.Arrays.sort(files, (a, b) -> {
                if (a.isDirectory() && !b.isDirectory()) return -1;
                if (!a.isDirectory() && b.isDirectory()) return 1;
                return a.getName().compareToIgnoreCase(b.getName());
            });
            for (java.io.File file : files) {
                if (!file.getName().startsWith(".")) {
                    com.example.tool.models.FileItem item = new com.example.tool.models.FileItem();
                    item.setName(file.getName());
                    item.setPath(file.getAbsolutePath());
                    item.setDirectory(file.isDirectory());
                    item.setSize(file.length());
                    items.add(item);
                }
            }
        }
        if (adapter != null) adapter.updateFiles(items);
    }

    private void showFileContextMenu(com.example.tool.models.FileItem fileItem) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle(fileItem.getName());
        String[] options = {"Copy", "Move", "Delete", "Rename", "Share", "Cancel"};
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 2:
                    new java.io.File(fileItem.getPath()).delete();
                    loadDirectory(currentDirectory);
                    break;
                case 5:
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }
"""

# Insert before the last closing brace
last = content.rfind("}")
content = content[:last] + methods + "\n}"

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
