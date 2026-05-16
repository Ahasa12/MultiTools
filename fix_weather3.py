with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    if 'API_KEY' in line and 'private static final' in line:
        lines[i] = '    private static final String API_KEY = ' + chr(34) + '8211561c5061c841f74acec3f83f094a' + chr(34) + ';\n'
        print('Fixed API key at line', i+1)
    if 'Log.e(' in line and 'Weather' in line:
        lines[i] = '            } catch (Exception e) { return null; }\n'
        print('Fixed catch at line', i+1)

with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'w', encoding='utf-8') as f:
    f.writelines(lines)

# Verify
with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    v = f.read()
print('Key correct:', '8211561c5061c841f74acec3f83f094a' in v)
print('No double quotes:', chr(34)+chr(34) not in v.split('API_KEY')[1][:50])