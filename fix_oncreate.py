with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

old = """        // Initialize UI components
        recyclerViewTools = findViewById(R.id.recyclerViewTools);

        // Setup RecyclerView
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);

        // Create tool list
        toolList = createToolList();

        // Setup adapter
        adapter = new ToolGridAdapter(this, toolList, this);
        recyclerViewTools.setAdapter(adapter);"""

new = """        // Initialize UI components
        recyclerViewTools = findViewById(R.id.recyclerViewTools);

        // Create tool list FIRST
        toolList = createToolList();

        // Setup RecyclerView
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);
        recyclerViewTools.setAdapter(adapter);"""

if old in content:
    content = content.replace(old, new)
    print("Fixed!")
else:
    print("Pattern not found, doing manual fix...")
    # Find and replace the entire onCreate body
    import re
    content = re.sub(
        r'recyclerViewTools = findViewById[^;]+;\s*'
        r'.*?'
        r'recyclerViewTools\.setAdapter\(adapter\);',
        """recyclerViewTools = findViewById(R.id.recyclerViewTools);
        toolList = createToolList();
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);
        recyclerViewTools.setAdapter(adapter);""",
        content, flags=re.DOTALL
    )
    print("Applied regex fix")

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)

# Verify
with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    c = f.read()
idx1 = c.find("toolList = createToolList")
idx2 = c.find("new ToolGridAdapter")
print(f"toolList at {idx1}, adapter at {idx2}, correct={idx1 < idx2}")
