
import os
path = 'app/src/main/java/com/example/tool/tools/cleaner/CleanerActivity.java'
os.makedirs(os.path.dirname(path), exist_ok=True)
code = open('cleaner_src.java', 'r', encoding='utf-8').read()
open(path, 'w', encoding='utf-8').write(code)
print('Done')

