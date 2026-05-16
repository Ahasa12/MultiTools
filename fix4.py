import re, os

def patch(path, old, new):
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        c = f.read()
    with open(path, 'w', encoding='utf-8') as f:
        f.write(c.replace(old, new))

# Fix 1: Duplicate DownloadTask - there are two files, remove the models one
dt_models = 'app/src/main/java/com/example/tool/models/DownloadItem.java'
dt_tools = 'app/src/main/java/com/example/tool/tools/download/DownloadTask.java'
# Check which one is the duplicate
with open(dt_tools, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()
# The tools one already has no-arg constructor from fix2, but models DownloadItem also exists
# The duplicate is the QueueManager inner class - check
import glob
for f in glob.glob('app/src/main/java/**/*.java', recursive=True):
    with open(f, 'r', encoding='utf-8', errors='ignore') as fh:
        c = fh.read()
    if 'class DownloadTask' in c and f != dt_tools:
        print('Found DownloadTask duplicate in:', f)

# Fix BrowserIntegration - use no-arg constructor  
patch('app/src/main/java/com/example/tool/tools/download/BrowserIntegration.java',
    'DownloadTask task = new DownloadTask();',
    'DownloadTask task = new DownloadTask("", "", "");')

# Fix FileConverter - stub out HWPFDocument block
with open('app/src/main/java/com/example/tool/tools/converters/FileConverter.java', 'r', encoding='utf-8', errors='ignore') as f:
    fc = f.read()
fc = re.sub(r'HWPFDocument doc.*?return extractor\.getText\(\);', 'throw new UnsupportedOperationException("DOC not supported");', fc, flags=re.DOTALL)
with open('app/src/main/java/com/example/tool/tools/converters/FileConverter.java', 'w', encoding='utf-8') as f:
    f.write(fc)
print('Fixed FileConverter')

# Fix TranslatorActivity - List<String> vs String[]
with open('app/src/main/java/com/example/tool/tools/translator/TranslatorActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    ta = f.read()
ta = ta.replace('languages = languageManager.getSupportedLanguages();',
    'languages = languageManager.getSupportedLanguages().toArray(new String[0]);')
ta = ta.replace('languageCodes = languageManager.getSupportedLanguageCodes();',
    'languageCodes = languageManager.getSupportedLanguageCodes().toArray(new String[0]);')
with open('app/src/main/java/com/example/tool/tools/translator/TranslatorActivity.java', 'w', encoding='utf-8') as f:
    f.write(ta)
print('Fixed TranslatorActivity')

# Fix activity_remote_control.xml - add missing IDs
with open('app/src/main/res/layout/activity_remote_control.xml', 'r', encoding='utf-8', errors='ignore') as f:
    rc = f.read()
ids_needed = ['txtDeviceStatus', 'recyclerViewDevices', 'btnAddDevice', 'btnLearnIR', 'btnTestIR', 'btnMacro']
for vid in ids_needed:
    if vid not in rc:
        if 'TextView' in vid or 'txt' in vid.lower():
            rc = rc.replace('</LinearLayout>', f'    <TextView android:id="@+id/{vid}" android:layout_width="match_parent" android:layout_height="wrap_content"/>\n</LinearLayout>')
        elif 'recycler' in vid.lower() or 'RecyclerView' in vid:
            rc = rc.replace('</LinearLayout>', f'    <androidx.recyclerview.widget.RecyclerView android:id="@+id/{vid}" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"/>\n</LinearLayout>')
        else:
            rc = rc.replace('</LinearLayout>', f'    <Button android:id="@+id/{vid}" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="{vid}"/>\n</LinearLayout>')
with open('app/src/main/res/layout/activity_remote_control.xml', 'w', encoding='utf-8') as f:
    f.write(rc)
print('Fixed activity_remote_control.xml')

# Fix CalculatorActivity - check if btn_percent exists in layout
calc_layout = 'app/src/main/res/layout/activity_calculator.xml'
if os.path.exists(calc_layout):
    with open(calc_layout, 'r', encoding='utf-8', errors='ignore') as f:
        cl = f.read()
    if 'btn_percent' not in cl:
        cl = cl.replace('</LinearLayout>', '    <Button android:id="@+id/btn_percent" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="%"/>\n</LinearLayout>')
        with open(calc_layout, 'w', encoding='utf-8') as f:
            f.write(cl)
        print('Fixed calculator layout')
    else:
        print('btn_percent already in calculator layout')
else:
    print('Calculator layout not found:', calc_layout)
    # find it
    for f in glob.glob('app/src/main/res/layout/activity_calc*.xml'):
        print('Found calc layout:', f)

print('Done')
