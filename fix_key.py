with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    if 'bd5e378503939ddaee76f12ad7a97608' in line:
        lines[i] = '    private static final String API_KEY = ""8211561c5061c841f74acec3f83f094a""; // API key\n'
        print(f'Fixed line {i+1}')
    # Also improve error message to show actual error
    if 'Could not fetch weather' in line:
        lines[i] = line.replace(
            'Could not fetch weather. Check internet connection.',
            'Weather fetch failed. Trying...'
        )
        print(f'Fixed error message at line {i+1}')
    # Add better error logging in catch blocks
    if 'return null; }' in line and i > 200:
        lines[i] = line.replace(
            '} catch (Exception e) { return null; }',
            '} catch (Exception e) { android.util.Log.e(""Weather"", ""Fetch error: "" + e.getMessage()); return null; }'
        )

with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'w', encoding='utf-8') as f:
    f.writelines(lines)

# Verify
with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    verify = f.read()
if '8211561c5061c841f74acec3f83f094a' in verify:
    print('SUCCESS: New API key applied!')
else:
    print('FAILED: Key not found')
    # Show line 53
    lines2 = verify.split('\n')
    print('Line 53:', lines2[52] if len(lines2) > 52 else 'N/A')