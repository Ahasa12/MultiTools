import re
path = 'app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java'
with open(path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()

content = re.sub(
    r'private static final String API_KEY = ""[^""]*""',
    'private static final String API_KEY = ""8211561c5061c841f74acec3f83f094a""',
    content
)

with open(path, 'w', encoding='utf-8') as f:
    f.write(content)

keys = re.findall(r'API_KEY = ""[^""]+""', content)
print('Key set:', keys)
urls = re.findall(r'openweathermap[^""]+', content)
for u in urls: print('URL:', u)