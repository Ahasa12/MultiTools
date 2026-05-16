import re

# Fix 1: Check manifest for missing activities
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

needed = [
    "com.example.tool.tools.recorder.VoiceRecorderActivity",
    "com.example.tool.tools.recorder.ScreenRecorderActivity",
    "com.example.tool.tools.sensors.LevelerActivity",
    "com.example.tool.tools.health.PedometerActivity",
    "com.example.tool.tools.network.SpeedTestActivity",
    "com.example.tool.tools.remote.RemoteControlActivity",
    "com.example.tool.tools.cleaner.CleanerActivity",
    "com.example.tool.tools.download.DownloadManagerActivity",
]

added = []
for cls in needed:
    if cls not in manifest:
        added.append(f'        <activity android:name="{cls}"/>')
        print("MISSING:", cls)
    else:
        print("OK:", cls)

if added:
    manifest = manifest.replace("</application>", "\n".join(added) + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(manifest)
    print("Added", len(added), "missing activities")

# Fix 2: CleanerActivity - fix RecyclerView inconsistency
# The issue is notifyDataSetChanged called from wrong thread or during layout
cleaner_path = "app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java"
try:
    with open(cleaner_path, "r", encoding="utf-8", errors="ignore") as f:
        content = f.read()
    # Wrap all notifyDataSetChanged calls in runOnUiThread
    content = content.replace(
        "adapter.notifyDataSetChanged();",
        "runOnUiThread(() -> adapter.notifyDataSetChanged());"
    )
    # Also fix any direct list modifications followed by notify
    with open(cleaner_path, "w", encoding="utf-8") as f:
        f.write(content)
    print("Fixed CleanerActivity")
except Exception as e:
    print("CleanerActivity not found:", e)

# Check what MainActivity uses to launch these tools
main_path = "app/src/main/java/com/example/tool/MainActivity.java"
try:
    with open(main_path, "r", encoding="utf-8", errors="ignore") as f:
        main = f.read()
    
    # Check how tools are launched
    if "ScreenRecorderActivity" in main:
        print("ScreenRecorder found in MainActivity")
    if "SpeedTestActivity" in main:
        print("SpeedTest found in MainActivity")
    if "LevelerActivity" in main:
        print("Leveler found in MainActivity")
    if "PedometerActivity" in main:
        print("Pedometer found in MainActivity")
        
    # Search for how tools are mapped
    import re
    tool_lines = [l.strip() for l in main.split("\n") if "Activity" in l and "Intent" in l]
    for line in tool_lines[:20]:
        print("TOOL:", line)
except Exception as e:
    print("MainActivity error:", e)
