with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

print('Total lines:', len(lines))
for i, line in enumerate(lines):
    l = line.lower()
    if any(x in l for x in ['api_key', 'appid', 'openweather', 'http', 'catch', 'error', 'fetch', 'connect', 'response']):
        print(f'{i+1}: {line.rstrip()}')