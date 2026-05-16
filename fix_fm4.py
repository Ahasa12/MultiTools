with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

# Find the broken lines and fix them
output = []
i = 0
while i < len(lines):
    line = lines[i]
    # Detect the orphaned super.onBackPressed() outside a method
    if line.strip() == "super.onBackPressed();" and i > 0:
        prev_stripped = lines[i-1].strip()
        if prev_stripped == "}":
            # Insert the missing method header before this line
            output.append("    @Override\n")
            output.append("    public void onBackPressed() {\n")
            output.append(line)
            i += 1
            continue
    output.append(line)
    i += 1

with open("app/src/main/java/com/example/tool/tools/filemanager/FileManagerActivity.java", "w", encoding="utf-8") as f:
    f.writelines(output)
print("Done")
