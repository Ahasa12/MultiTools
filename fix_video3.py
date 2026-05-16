with open("app/src/main/java/com/example/tool/tools/mediaplayer/VideoPlayerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

content = content.replace(
    'String srtPath = videoPath.replaceAll("\\.[^.]+$", ".srt");',
    'String srtPath = videoPath.replaceAll("\\\\.[^.]+$", ".srt");'
)
content = content.replace(
    '!line.trim().matches("\\d+")',
    '!line.trim().matches("\\\\d+")'
)

with open("app/src/main/java/com/example/tool/tools/mediaplayer/VideoPlayerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
