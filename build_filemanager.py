
import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write(content)

write('app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java', open('fm_src.java', encoding='utf-8').read())
print('Done')

