with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Print around the problem area for debugging
lines = content.split("\n")
for i, line in enumerate(lines[185:195], start=185):
    print(f"{i}: {repr(line)}")
