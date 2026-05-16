with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Fix order: create toolList BEFORE adapter
content = content.replace(
    """GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);
        // Create tool list
        toolList = createToolList();
        // Setup adapter
        adapter = new ToolGridAdapter(this, toolList, this);
        recyclerViewTools.setAdapter(adapter);""",
    """toolList = createToolList();
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);
        recyclerViewTools.setAdapter(adapter);"""
)

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")

# verify
with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    c = f.read()
idx = c.find("toolList = createToolList")
idx2 = c.find("new ToolGridAdapter")
print("toolList created at index:", idx)
print("adapter created at index:", idx2)
print("Order correct:", idx < idx2)
