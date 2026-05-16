
import os

def w(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write(content)

fm = open('fm_layout.xml', encoding='utf-8').read()
item = open('fm_item.xml', encoding='utf-8').read()
w('app/src/main/res/layout/activity_file_manager.xml', fm)
w('app/src/main/res/layout/item_file_item.xml', item)
print('FM size:', os.path.getsize('app/src/main/res/layout/activity_file_manager.xml'))
print('Item size:', os.path.getsize('app/src/main/res/layout/item_file_item.xml'))

import re
path = 'app/src/main/java/com/example/tool/ui/adapters/FileListAdapter.java'
with open(path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()
content = re.sub(r'[^\n]*showFileContextMenu[^\n]*\n', '', content)
with open(path, 'w', encoding='utf-8') as f:
    f.write(content)
print('FileListAdapter fixed')

