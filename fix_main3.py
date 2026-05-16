with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Update RecyclerView setup to use GridLayoutManager with span size lookup
content = content.replace(
    "GridLayoutManager layoutManager = new GridLayoutManager(this, 4);",
    """GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));"""
)

# Remove duplicate adapter setup
content = content.replace(
    """        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        // Setup adapter
        adapter = new ToolGridAdapter(this, toolList, this);""",
    """        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));"""
)

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("MainActivity updated")
