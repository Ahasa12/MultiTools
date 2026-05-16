import re

# Fix FileConverter
path = 'app/src/main/java/com/example/tool/tools/converters/FileConverter.java'
with open(path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()

# Replace entire method block containing HWPFDocument
content = re.sub(
    r'HWPFDocument[^}]+?return[^;]+;',
    'throw new UnsupportedOperationException("DOC not supported");',
    content, flags=re.DOTALL
)
with open(path, 'w', encoding='utf-8') as f:
    f.write(content)
print('Fixed FileConverter')

# Find duplicate DownloadTask
import glob
for f in glob.glob('app/src/main/java/**/*.java', recursive=True):
    with open(f, encoding='utf-8', errors='ignore') as fh:
        c = fh.read()
    if 'class DownloadTask' in c:
        print('Found DownloadTask in:', f)
