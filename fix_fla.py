with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Fix the corrupted line
content = content.replace(
    "notifyDataSetChanged(); }`n    static class ViewHolder",
    "notifyDataSetChanged(); }\n    static class ViewHolder"
)

with open("app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
