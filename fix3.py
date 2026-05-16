import re

def fix_file(path):
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    # Remove any import lines that appear before the package declaration
    lines = content.split('\n')
    pkg_idx = next((i for i, l in enumerate(lines) if l.strip().startswith('package ')), None)
    if pkg_idx is None:
        print('No package found in', path)
        return
    # Find any import lines before package and move them after
    before_pkg = lines[:pkg_idx]
    from_pkg = lines[pkg_idx:]
    # Extract misplaced imports
    misplaced = [l for l in before_pkg if l.strip().startswith('import ')]
    rest_before = [l for l in before_pkg if not l.strip().startswith('import ')]
    # Find insertion point after package line in from_pkg
    insert_after = 1
    new_content = '\n'.join(rest_before + from_pkg[:insert_after] + misplaced + from_pkg[insert_after:])
    with open(path, 'w', encoding='utf-8') as f:
        f.write(new_content)
    print('Fixed:', path)

fix_file('app/src/main/java/com/example/tool/tools/recorder/ScreenRecorderActivity.java')
fix_file('app/src/main/java/com/example/tool/tools/recorder/VoiceRecorderActivity.java')
fix_file('app/src/main/java/com/example/tool/utils/CompressionUtils.java')

# Fix DocumentViewerActivity - remove the dangling .defaultPage chain
with open('app/src/main/java/com/example/tool/tools/documents/DocumentViewerActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()
content = re.sub(r'// pdfView\.fromFile\(file\)\s*\n(\s*\.[\w]+\([^)]*\)\s*\n)*(\s*\.load\(\);)?', '// pdf loading stubbed\n', content)
with open('app/src/main/java/com/example/tool/tools/documents/DocumentViewerActivity.java', 'w', encoding='utf-8') as f:
    f.write(content)
print('Fixed: DocumentViewerActivity.java')
