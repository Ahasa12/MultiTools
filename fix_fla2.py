with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add missing methods before last closing brace
methods = """
    private boolean selectionMode = false;
    private java.util.List<com.example.tool.models.FileItem> selectedItems = new java.util.ArrayList<>();

    public void setSelectionMode(boolean mode) {
        this.selectionMode = mode;
        if (!mode) selectedItems.clear();
        notifyDataSetChanged();
    }

    public void setSelectedFiles(java.util.List<com.example.tool.models.FileItem> selected) {
        this.selectedItems = selected;
        notifyDataSetChanged();
    }
"""
last = content.rfind("}")
content = content[:last] + methods + "\n}"

with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
