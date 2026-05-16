
import re

# Check Weather
with open('app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    weather = f.read()

print('=== WEATHER ===')
for line in weather.split('\n'):
    if any(x in line.lower() for x in ['apikey', 'api_key', 'appid', 'openweather', 'http', 'YOUR_API']):
        print(line.strip())

print()
print('=== MEDIA PLAYER VIDEO LAUNCH ===')
with open('app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java', 'r', encoding='utf-8', errors='ignore') as f:
    mp = f.read()

lines = mp.split('\n')
for i, line in enumerate(lines):
    if 'VideoPlayer' in line or ('path' in line.lower() and 'intent' in line.lower()):
        start = max(0, i-2)
        end = min(len(lines), i+5)
        print(f'Line {i}:', '\n'.join(lines[start:end]))
        print('---')

