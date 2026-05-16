
import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    # Remove BOM if present
    if isinstance(content, bytes) and content.startswith(b'\xef\xbb\xbf'):
        content = content[3:]
    with open(path, 'wb') as f:
        if isinstance(content, str):
            f.write(content.encode('utf-8'))
        else:
            f.write(content)

src = open('dm_src.java', 'rb').read()
lay = open('dm_layout.xml', 'rb').read()
item = open('dm_item.xml', 'rb').read()

# Remove BOM
for data, path in [(src, 'app/src/main/java/com/example/tool/tools/download/DownloadManagerActivity.java'),
                   (lay, 'app/src/main/res/layout/activity_download_manager.xml'),
                   (item, 'app/src/main/res/layout/item_download.xml')]:
    if data.startswith(b'\xef\xbb\xbf'): data = data[3:]
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f: f.write(data)
    print('Written:', path, len(data), 'bytes')

