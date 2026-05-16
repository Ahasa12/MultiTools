with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add missing imports
if "ScreenRecorderActivity" not in content:
    content = content.replace(
        "import com.example.tool.tools.remote.RemoteControlActivity;",
        """import com.example.tool.tools.remote.RemoteControlActivity;
import com.example.tool.tools.recorder.ScreenRecorderActivity;
import com.example.tool.tools.network.SpeedTestActivity;
import com.example.tool.tools.sensors.LevelerActivity;
import com.example.tool.tools.health.PedometerActivity;"""
    )

# Add missing cases to switch statement
content = content.replace(
    """            case 15: // Remote Control
                intent = new Intent(this, RemoteControlActivity.class);
                break;
        }""",
    """            case 15: // Remote Control
                intent = new Intent(this, RemoteControlActivity.class);
                break;
            case 16: // Recorder
                intent = new Intent(this, ScreenRecorderActivity.class);
                break;
            case 17: // Speed Test
                intent = new Intent(this, SpeedTestActivity.class);
                break;
            case 18: // Leveler
                intent = new Intent(this, LevelerActivity.class);
                break;
            case 19: // Pedometer
                intent = new Intent(this, PedometerActivity.class);
                break;
        }"""
)

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)

# Verify
for cls in ["ScreenRecorderActivity", "SpeedTestActivity", "LevelerActivity", "PedometerActivity"]:
    print(cls, "ADDED" if cls in content else "MISSING")
