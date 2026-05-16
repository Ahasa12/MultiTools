# Fix activity_main.xml - remove search bar
with open("app/src/main/res/layout/activity_main.xml", "r", encoding="utf-8", errors="ignore") as f:
    layout = f.read()

import re

# Remove the search card view entirely
layout = re.sub(
    r'<com\.google\.android\.material\.card\.MaterialCardView[^>]*>.*?</com\.google\.android\.material\.card\.MaterialCardView>',
    '', layout, flags=re.DOTALL
)

with open("app/src/main/res/layout/activity_main.xml", "w", encoding="utf-8") as f:
    f.write(layout)
print("Removed search bar from layout")

# Fix MainActivity - reorganize tools with category headers
with open("app/src/main/java/com/example/tool/MainActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Replace createToolList with organized version
old_method_start = content.find("private List<ToolItem> createToolList()")
old_method_end = content.find("\n    private void showWelcomeDialog")
if old_method_start > 0 and old_method_end > 0:
    new_method = """private List<ToolItem> createToolList() {
        List<ToolItem> tools = new ArrayList<>();

        // ===== PRODUCTIVITY =====
        tools.add(new ToolItem(1, getString(R.string.tool_calculator),
                getString(R.string.desc_calculator), "Productivity",
                R.drawable.ic_calculator, CalculatorActivity.class.getName(), false, 1));
        tools.add(new ToolItem(4, getString(R.string.tool_notes),
                getString(R.string.desc_notes), "Productivity",
                R.drawable.ic_notes, NotesActivity.class.getName(), false, 2));
        tools.add(new ToolItem(5, getString(R.string.tool_calendar),
                getString(R.string.desc_calendar), "Productivity",
                R.drawable.ic_calendar, CalendarToolActivity.class.getName(), false, 3));
        tools.add(new ToolItem(10, getString(R.string.tool_translator),
                getString(R.string.desc_translator), "Productivity",
                R.drawable.ic_translator, TranslatorActivity.class.getName(), false, 4));

        // ===== FILES & MEDIA =====
        tools.add(new ToolItem(2, getString(R.string.tool_file_manager),
                getString(R.string.desc_file_manager), "Files",
                R.drawable.ic_filemanager, FileManagerActivity.class.getName(), false, 5));
        tools.add(new ToolItem(3, getString(R.string.tool_media_player),
                getString(R.string.desc_media_player), "Files",
                R.drawable.ic_mediaplayer, MediaPlayerActivity.class.getName(), false, 6));
        tools.add(new ToolItem(13, getString(R.string.tool_download),
                getString(R.string.desc_download), "Files",
                R.drawable.ic_download, DownloadManagerActivity.class.getName(), false, 7));

        // ===== TOOLS =====
        tools.add(new ToolItem(9, getString(R.string.tool_scanner),
                getString(R.string.desc_scanner), "Tools",
                R.drawable.ic_scanner, CamScannerActivity.class.getName(), false, 8));
        tools.add(new ToolItem(11, getString(R.string.tool_qrcode),
                getString(R.string.desc_qrcode), "Tools",
                R.drawable.ic_qrcode, QRCodeActivity.class.getName(), false, 9));
        tools.add(new ToolItem(16, getString(R.string.tool_recorder),
                getString(R.string.desc_recorder), "Tools",
                R.drawable.ic_recorder, ScreenRecorderActivity.class.getName(), false, 10));
        tools.add(new ToolItem(14, getString(R.string.tool_cleaner),
                getString(R.string.desc_cleaner), "Tools",
                R.drawable.ic_cleaner, CleanerActivity.class.getName(), false, 11));
        tools.add(new ToolItem(15, getString(R.string.tool_remote),
                getString(R.string.desc_remote), "Tools",
                R.drawable.ic_remote, RemoteControlActivity.class.getName(), false, 12));

        // ===== INFO & NAVIGATION =====
        tools.add(new ToolItem(6, getString(R.string.tool_clock),
                getString(R.string.desc_clock), "Info",
                R.drawable.ic_clock, ClockToolActivity.class.getName(), false, 13));
        tools.add(new ToolItem(7, getString(R.string.tool_weather),
                getString(R.string.desc_weather), "Info",
                R.drawable.ic_weather, WeatherToolActivity.class.getName(), false, 14));
        tools.add(new ToolItem(8, getString(R.string.tool_maps),
                getString(R.string.desc_maps), "Info",
                R.drawable.ic_maps, MapToolActivity.class.getName(), false, 15));
        tools.add(new ToolItem(17, getString(R.string.tool_speed_test),
                getString(R.string.desc_speed_test), "Info",
                R.drawable.ic_speedtest, SpeedTestActivity.class.getName(), false, 16));

        // ===== SENSORS =====
        tools.add(new ToolItem(12, getString(R.string.tool_compass),
                getString(R.string.desc_compass), "Sensors",
                R.drawable.ic_compass, CompassActivity.class.getName(), false, 17));
        tools.add(new ToolItem(18, getString(R.string.tool_leveler),
                getString(R.string.desc_leveler), "Sensors",
                R.drawable.ic_leveler, LevelerActivity.class.getName(), false, 18));
        tools.add(new ToolItem(19, getString(R.string.tool_pedometer),
                getString(R.string.desc_pedometer), "Sensors",
                R.drawable.ic_pedometer, PedometerActivity.class.getName(), false, 19));

        return tools;
    }"""
    content = content[:old_method_start] + new_method + content[old_method_end:]

# Also remove search functionality from MainActivity
content = content.replace(
    'android.widget.EditText editSearch = findViewById(R.id.editTextSearch);',
    ''
)

with open("app/src/main/java/com/example/tool/MainActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Updated MainActivity")

# Update ToolGridAdapter to show category headers
adapter_path = "app/src/main/java/com/example/tool/adapters/ToolGridAdapter.java"
with open(adapter_path, "r", encoding="utf-8", errors="ignore") as f:
    adapter = f.read()
print("Adapter found:", "ToolGridAdapter" in adapter)
