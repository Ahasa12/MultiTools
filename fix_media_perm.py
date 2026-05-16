with open("app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

content = content.replace(
    """    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 2001);
        } else { loadMedia(); }
    }""",
    """    private void checkPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            String[] perms = {Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO};
            boolean allGranted = true;
            for (String p : perms) {
                if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
            }
            if (!allGranted) ActivityCompat.requestPermissions(this, perms, 2001);
            else loadMedia();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 2001);
            } else loadMedia();
        }
    }"""
)

with open("app/src/main/java/com/example/tool/tools/mediaplayer/MediaPlayerActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
