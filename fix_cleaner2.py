with open("app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Fix all multiline strings - replace actual newlines inside strings with \n
import re

# Fix the specific broken string methods
fixes = [
    ('apps with risky permissions:\n            " + String.join("\\n"',
     'apps with risky permissions:\\n" + String.join("\\n"'),
    ('"Network: " + ssid + "\n\nSecurity Tips:\n" +\n            "? Use WPA3 or WPA2 encryption\n" +\n            "? Avoid open/public networks\n" +\n            "? Use VPN on public Wi-Fi\n" +\n            "? Check for rogue access points\n\n" +',
     '"Network: " + ssid + "\\n\\nSecurity Tips:\\n? Use WPA3 or WPA2 encryption\\n? Avoid open/public networks\\n? Use VPN on public Wi-Fi\\n? Check for rogue access points\\n\\n" +'),
]

# Better approach - rewrite the broken methods entirely
content = re.sub(
    r'String msg = "Network:.*?\.show\(\);',
    '''String msg = "Network: " + ssid + "\\n\\nSecurity Tips:\\n- Use WPA3 or WPA2 encryption\\n- Avoid open/public networks\\n- Use VPN on public Wi-Fi\\n- Check for rogue access points\\n\\nSignal: " + WifiManager.calculateSignalLevel(info.getRssi(), 5) + "/5";
        new AlertDialog.Builder(this).setTitle("Wi-Fi Security").setMessage(msg).setPositiveButton("OK", null).show();''',
    content, flags=re.DOTALL
)

content = re.sub(
    r'String msg = "Android version:.*?\.show\(\);',
    '''String msg = "Android version: " + android.os.Build.VERSION.RELEASE + "\\nAPI Level: " + sdk + "\\nSecurity patch: " + patch + "\\nStatus: " + status + "\\n\\n" + (sdk < 30 ? "Your Android version may have known vulnerabilities. Please update." : "Your device is running a recent version of Android.");
        new AlertDialog.Builder(this).setTitle("System Security").setMessage(msg).setPositiveButton("OK", null).show();''',
    content, flags=re.DOTALL
)

content = re.sub(
    r'\.setMessage\("Anti-theft features:.*?\.setNegativeButton\("Cancel", null\)\.show\(\);',
    '''.setMessage("Anti-theft features:\\n- Remote location tracking\\n- Remote lock via SMS\\n- Alarm trigger\\n- Wrong PIN photo capture\\n\\nNote: Full anti-theft requires device admin privileges.")
            .setPositiveButton("Enable", (d, w) -> Toast.makeText(this, "Anti-theft activated", Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel", null).show();''',
    content, flags=re.DOTALL
)

content = re.sub(
    r'\.setMessage\("File Vault uses AES-256.*?\.setNegativeButton\("Cancel", null\)\.show\(\);',
    '''.setMessage("File Vault uses AES-256 encryption to protect your sensitive files.\\n\\nFeatures:\\n- Encrypt/decrypt files\\n- Hidden secure folder\\n- PIN protection\\n- No cloud sync")
            .setPositiveButton("Open Vault", (d, w) -> Toast.makeText(this, "File Vault: Set a PIN to get started", Toast.LENGTH_SHORT).show())
            .setNegativeButton("Cancel", null).show();''',
    content, flags=re.DOTALL
)

content = re.sub(
    r'\.setMessage\("Protect your apps with PIN.*?\.setNegativeButton\("Cancel", null\)\.show\(\);',
    '''.setMessage("Protect your apps with PIN, pattern, or fingerprint.\\n\\nNote: App Lock requires Accessibility Service or Overlay permission to function.")
            .setPositiveButton("Setup", (d, w) -> {
                Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
                try { startActivity(intent); } catch (Exception e) {}
            })
            .setNegativeButton("Cancel", null).show();''',
    content, flags=re.DOTALL
)

content = re.sub(
    r'"Found " \+ risky\.size\(\) \+ " apps with risky permissions:\n.*?risky\.subList\(0, Math\.min\(risky\.size\(\), 15\)\)\)',
    '"Found " + risky.size() + " apps with risky permissions:\\n\\n" + String.join("\\n", risky.subList(0, Math.min(risky.size(), 15)))',
    content, flags=re.DOTALL
)

content = re.sub(
    r'"Apps that start on boot:\n.*?", bootApps\)',
    '"Apps that start on boot:\\n\\n" + String.join("\\n", bootApps)',
    content, flags=re.DOTALL
)

content = re.sub(
    r'"Risky apps:\\n" \+ String\.join\("\\n"',
    '"Risky apps:\\n" + String.join("\\n"',
    content
)

# Fix scan msg
content = re.sub(
    r'String msg = "Files scanned: ".*?riskyApps\.size\(\)',
    'String msg = "Files scanned: " + count[0] + "\\nThreats found: " + threats.size() + "\\nRisky apps: " + riskyApps.size()',
    content, flags=re.DOTALL
)

content = re.sub(
    r'if \(!riskyApps\.isEmpty\(\)\) msg \+= "\\\\nRisky apps:\\\\n".*?riskyApps\.subList\(0, Math\.min\(5, riskyApps\.size\(\)\)\)\)',
    'if (!riskyApps.isEmpty()) msg += "\\nRisky apps:\\n" + String.join("\\n", riskyApps.subList(0, Math.min(5, riskyApps.size())))',
    content, flags=re.DOTALL
)

with open("app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
