with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add imports
imports_to_add = """import com.example.tool.tools.recorder.ScreenRecorderActivity;
import com.example.tool.tools.network.SpeedTestActivity;
import com.example.tool.tools.sensors.LevelerActivity;
import com.example.tool.tools.health.PedometerActivity;
"""
if "ScreenRecorderActivity" not in content:
    content = content.replace(
        "import com.example.tool.tools.remote.RemoteControlActivity;",
        "import com.example.tool.tools.remote.RemoteControlActivity;\n" + imports_to_add
    )

# Fix null activity class names
content = content.replace(
    "R.drawable.ic_recorder, null, false",
    "R.drawable.ic_recorder, ScreenRecorderActivity.class.getName(), false"
)
content = content.replace(
    "R.drawable.ic_speedtest, null, false",
    "R.drawable.ic_speedtest, SpeedTestActivity.class.getName(), false"
)
content = content.replace(
    "R.drawable.ic_leveler, null, false",
    "R.drawable.ic_leveler, LevelerActivity.class.getName(), false"
)
content = content.replace(
    "R.drawable.ic_pedometer, null, false",
    "R.drawable.ic_pedometer, PedometerActivity.class.getName(), false"
)

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)

# Verify
if "ScreenRecorderActivity" in content:
    print("SUCCESS - ScreenRecorder added")
if "SpeedTestActivity" in content:
    print("SUCCESS - SpeedTest added")
if "LevelerActivity" in content:
    print("SUCCESS - Leveler added")
if "PedometerActivity" in content:
    print("SUCCESS - Pedometer added")
