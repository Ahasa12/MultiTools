with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

permissions = """
    <!-- Storage -->
    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" tools:replace="android:maxSdkVersion"/>
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="32" tools:ignore="ScopedStorage" tools:replace="android:maxSdkVersion"/>
    <uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" tools:ignore="ScopedStorage"/>
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES"/>
    <uses-permission android:name="android.permission.READ_MEDIA_VIDEO"/>
    <uses-permission android:name="android.permission.READ_MEDIA_AUDIO"/>

    <!-- Camera & Microphone -->
    <uses-permission android:name="android.permission.CAMERA"/>
    <uses-permission android:name="android.permission.RECORD_AUDIO"/>

    <!-- Location -->
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>

    <!-- Network -->
    <uses-permission android:name="android.permission.INTERNET"/>
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
    <uses-permission android:name="android.permission.ACCESS_WIFI_STATE"/>
    <uses-permission android:name="android.permission.CHANGE_WIFI_STATE"/>

    <!-- Screen Recording -->
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE"/>

    <!-- System -->
    <uses-permission android:name="android.permission.WAKE_LOCK"/>
    <uses-permission android:name="android.permission.VIBRATE"/>
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/>
    <uses-permission android:name="android.permission.USE_EXACT_ALARM"/>
    <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM"/>
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>

    <!-- Bluetooth -->
    <uses-permission android:name="android.permission.BLUETOOTH"/>
    <uses-permission android:name="android.permission.BLUETOOTH_ADMIN"/>
    <uses-permission android:name="android.permission.BLUETOOTH_CONNECT"/>
    <uses-permission android:name="android.permission.BLUETOOTH_SCAN"/>

    <!-- IR Blaster -->
    <uses-permission android:name="android.permission.TRANSMIT_IR"/>

    <!-- Phone -->
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES"/>
    <uses-permission android:name="android.permission.REQUEST_DELETE_PACKAGES"/>

    <!-- Activity Recognition (Pedometer) -->
    <uses-permission android:name="android.permission.ACTIVITY_RECOGNITION"/>
    <uses-permission android:name="android.permission.HIGH_SAMPLING_RATE_SENSORS"/>
"""

# Remove all existing permissions and add fresh ones
import re
# Remove existing uses-permission lines
manifest_clean = re.sub(r'\s*<uses-permission[^/]*/>\s*', '\n', manifest)
manifest_clean = re.sub(r'\s*<uses-permission[^>]*>\s*</uses-permission>\s*', '\n', manifest_clean)

# Add permissions after <manifest ...>
manifest_clean = manifest_clean.replace(
    '<application',
    permissions + '\n    <application'
)

with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
    f.write(manifest_clean)
print("Permissions updated!")

# Also add runtime permission requests to key activities
import os

def add_permissions_request(path, name, perms):
    if not os.path.exists(path):
        print(f"NOT FOUND: {path}"); return
    with open(path, "r", encoding="utf-8", errors="ignore") as f:
        content = f.read()
    
    if "requestPermissions" in content or "checkPermission" in content:
        print(f"Already has permission handling: {name}"); return
    
    perm_code = f"""
    private void checkAndRequestPermissions() {{
        java.util.List<String> needed = new java.util.ArrayList<>();
        String[] perms = {{{perms}}};
        for (String p : perms) {{
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, p) != android.content.pm.PackageManager.PERMISSION_GRANTED) {{
                needed.add(p);
            }}
        }}
        if (!needed.isEmpty()) {{
            androidx.core.app.ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), 9999);
        }}
    }}
"""
    # Add method before last closing brace
    last = content.rfind("}")
    content = content[:last] + perm_code + "\n}"
    
    # Call it in onCreate
    content = content.replace(
        "setContentView(R.layout.activity_",
        "checkAndRequestPermissions();\n        setContentView(R.layout.activity_"
    )
    
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"Added permission request to: {name}")

base = "app/src/main/java/com/example/tool/tools/"

add_permissions_request(
    base + "filemanager/FileManagerActivity.java", "FileManager",
    'android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE, android.Manifest.permission.MANAGE_EXTERNAL_STORAGE'
)
add_permissions_request(
    base + "recorder/ScreenRecorderActivity.java", "ScreenRecorder",
    'android.Manifest.permission.RECORD_AUDIO, android.Manifest.permission.WRITE_EXTERNAL_STORAGE'
)
add_permissions_request(
    base + "recorder/VoiceRecorderActivity.java", "VoiceRecorder",
    'android.Manifest.permission.RECORD_AUDIO, android.Manifest.permission.WRITE_EXTERNAL_STORAGE'
)
add_permissions_request(
    base + "scanner/CamScannerActivity.java", "Scanner",
    'android.Manifest.permission.CAMERA, android.Manifest.permission.WRITE_EXTERNAL_STORAGE'
)
add_permissions_request(
    base + "weather/WeatherToolActivity.java", "Weather",
    'android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION'
)
add_permissions_request(
    base + "maps/MapToolActivity.java", "Maps",
    'android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION'
)
add_permissions_request(
    base + "health/PedometerActivity.java", "Pedometer",
    'android.Manifest.permission.ACTIVITY_RECOGNITION'
)
add_permissions_request(
    base + "download/DownloadManagerActivity.java", "DownloadManager",
    'android.Manifest.permission.WRITE_EXTERNAL_STORAGE, android.Manifest.permission.INTERNET'
)
add_permissions_request(
    base + "cleaner/CleanerActivity.java", "Cleaner",
    'android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE'
)
