
import os
path = 'app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java'
os.makedirs(os.path.dirname(path), exist_ok=True)
with open('calc_src.java', 'r', encoding='utf-8') as f:
    code = f.read()
with open(path, 'w', encoding='utf-8', newline='\n') as f:
    f.write(code)
print('Written', len(code), 'chars')

