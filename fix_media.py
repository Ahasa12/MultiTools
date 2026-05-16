with open("app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Fix 1: setThumbnailUri -> setThumbnailPath (that's what MediaItem has)
content = content.replace("item.setThumbnailUri(", "item.setThumbnailPath(")
content = content.replace("item.getThumbnailUri()", "item.getThumbnailPath()")

# Fix 2: Add missing android.content.Intent import
content = content.replace(
    "import android.Manifest;",
    "import android.Manifest;\nimport android.content.Intent;"
)

with open("app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
