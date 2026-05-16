with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add missing activities before </application>
missing = """
        <activity android:name="com.example.tool.tools.notes.NoteEditorActivity"/>
        <activity android:name="com.example.tool.tools.notes.NotesActivity"/>
        <activity android:name="com.example.tool.tools.calendar.CalendarToolActivity"/>
        <activity android:name="com.example.tool.tools.weather.WeatherToolActivity"/>
        <activity android:name="com.example.tool.tools.clock.ClockToolActivity"/>
        <activity android:name="com.example.tool.tools.clock.ClockActivity"/>
        <activity android:name="com.example.tool.tools.mediaplayer.MediaPlayerActivity"/>
        <activity android:name="com.example.tool.tools.maps.MapToolActivity"/>
        <activity android:name="com.example.tool.tools.translator.TranslatorActivity"/>
        <activity android:name="com.example.tool.tools.translator.CameraTranslator"/>
        <activity android:name="com.example.tool.tools.download.DownloadManagerActivity"/>
        <activity android:name="com.example.tool.tools.cleaner.CleanerActivity"/>
        <activity android:name="com.example.tool.tools.health.PedometerActivity"/>
        <activity android:name="com.example.tool.tools.recorder.VoiceRecorderActivity"/>
        <activity android:name="com.example.tool.tools.recorder.ScreenRecorderActivity"/>
        <activity android:name="com.example.tool.tools.network.NetworkAnalyzerActivity"/>
        <activity android:name="com.example.tool.tools.network.SpeedTestActivity"/>
        <activity android:name="com.example.tool.tools.documents.DocumentViewerActivity"/>
        <activity android:name="com.example.tool.tools.documents.TextEditorActivity"/>
        <activity android:name="com.example.tool.tools.converters.UnitConverterActivity"/>
        <activity android:name="com.example.tool.tools.converters.FileConverterActivity"/>
"""

if "NoteEditorActivity" not in content:
    content = content.replace("</application>", missing + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(content)
    print("Added missing activities")
else:
    print("Activities already present")
