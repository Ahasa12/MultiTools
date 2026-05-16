import re

paths = [
    'app/src/main/res/layout/activity_calculator.xml',
    'app/src/main/res/layout/activity_remote_control.xml',
]

for path in paths:
    try:
        with open(path, 'r', encoding='utf-8', errors='ignore') as f:
            lines = f.readlines()
        seen_ids = set()
        out = []
        for line in lines:
            m = re.search(r'android:id="@\+id/([^"]+)"', line)
            if m:
                vid = m.group(1)
                if vid in seen_ids:
                    line = re.sub(r'\s*android:id="@\+id/' + re.escape(vid) + '"', '', line)
                else:
                    seen_ids.add(vid)
            out.append(line)
        with open(path, 'w', encoding='utf-8') as f:
            f.writelines(out)
        print('Fixed:', path)
    except Exception as e:
        print('Error on', path, ':', e)
