import re

for path in ['app/src/main/res/layout/activity_map_tool.xml', 'app/src/main/res/layout/activity_pedometer.xml']:
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    seen_ids = set()
    def dedup(m):
        vid = m.group(1)
        if vid in seen_ids:
            return m.group(0).replace('@+id/' + vid, '@id/' + vid)
        seen_ids.add(vid)
        return m.group(0)
    fixed = re.sub(r'android:id="@\+id/([^"]+)"', dedup, content)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(fixed)
    print('Fixed:', path)
