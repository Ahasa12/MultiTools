import re

for path in ['app/src/main/res/layout/activity_map_tool.xml', 'app/src/main/res/layout/activity_pedometer.xml']:
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
    
    seen_ids = set()
    out = []
    for line in lines:
        m = re.search(r'android:id="@[\+]?id/([^"]+)"', line)
        if m:
            vid = m.group(1)
            if vid in seen_ids:
                # Remove the id attribute from duplicate
                line = re.sub(r'\s*android:id="@[\+]?id/' + vid + '"', '', line)
            else:
                seen_ids.add(vid)
        out.append(line)
    
    with open(path, 'w', encoding='utf-8') as f:
        f.writelines(out)
    print('Fixed:', path)
