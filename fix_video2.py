import re

# Fix 1: Remove duplicate activities from manifest
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

seen = set()
lines = manifest.split("\n")
out = []
for line in lines:
    m = re.search(r'<activity android:name="([^"]+)"', line)
    if m:
        cls = m.group(1)
        if cls in seen:
            print(f"Removed duplicate: {cls}")
            continue
        seen.add(cls)
    out.append(line)

manifest = "\n".join(out)
with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
    f.write(manifest)
print("Manifest deduped")

# Fix 2: Fix activity_video_player.xml line 294 - attr/? error
with open("app/src/main/res/layout/activity_video_player.xml", "r", encoding="utf-8", errors="ignore") as f:
    layout = f.read()

# Remove any attr/? references
layout = re.sub(r'\?attr/\?', '?attr/colorPrimary', layout)
layout = re.sub(r'"\?"', '"#4285F4"', layout)

with open("app/src/main/res/layout/activity_video_player.xml", "w", encoding="utf-8") as f:
    f.write(layout)
print("Fixed video player layout")

# Check line 294
lines = layout.split("\n")
for i, line in enumerate(lines[290:298], start=291):
    print(f"Line {i}: {line.strip()}")
