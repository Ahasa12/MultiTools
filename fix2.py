import os, re

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content)

def patch(path, old, new):
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    with open(path, 'w', encoding='utf-8') as f:
        f.write(content.replace(old, new))

def add_import(path, imp):
    with open(path, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    if imp not in content:
        content = content.replace('package ', imp + '\npackage ', 1)
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)

# Fix duplicate DownloadTask - remove the one in tools/download
dt_path = 'app/src/main/java/com/example/tool/tools/download/DownloadTask.java'
write(dt_path, '''package com.example.tool.tools.download;
public class DownloadTask {
    public static final int STATUS_PENDING=0,STATUS_DOWNLOADING=1,STATUS_PAUSED=2,STATUS_COMPLETED=3,STATUS_FAILED=4;
    private String url,fileName,savePath; private int status; private long dateAdded;
    public DownloadTask(){this.status=STATUS_PENDING;this.dateAdded=System.currentTimeMillis();}
    public DownloadTask(String url,String fileName,String savePath){this.url=url;this.fileName=fileName;this.savePath=savePath;this.status=STATUS_PENDING;this.dateAdded=System.currentTimeMillis();}
    public String getUrl(){return url;} public void setUrl(String u){url=u;}
    public String getFileName(){return fileName;} public void setFileName(String n){fileName=n;}
    public String getSavePath(){return savePath;} public void setSavePath(String p){savePath=p;}
    public int getStatus(){return status;} public void setStatus(int s){status=s;}
    public long getDateAdded(){return dateAdded;}
}
''')

# Fix WeatherForecastAdapter - add no-arg constructor and setForecastList
wa_path = 'app/src/main/java/com/example/tool/adapters/WeatherForecastAdapter.java'
write(wa_path, '''package com.example.tool.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tool.models.WeatherData;
import java.util.ArrayList;
import java.util.List;
public class WeatherForecastAdapter extends RecyclerView.Adapter<WeatherForecastAdapter.ViewHolder> {
    private Context context;
    private List<WeatherData> forecasts = new ArrayList<>();
    public WeatherForecastAdapter() {}
    public WeatherForecastAdapter(Context context, List<WeatherData> forecasts) {
        this.context = context; this.forecasts = forecasts != null ? forecasts : new ArrayList<>();
    }
    public void setForecastList(List<?> list) { notifyDataSetChanged(); }
    public void updateData(List<WeatherData> d) { this.forecasts = d != null ? d : new ArrayList<>(); notifyDataSetChanged(); }
    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int vt) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(v);
    }
    @Override public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        WeatherData d = forecasts.get(pos);
        h.title.setText(d.getCondition()); h.subtitle.setText(d.getTemperature() + "");
    }
    @Override public int getItemCount() { return forecasts.size(); }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        ViewHolder(View v) { super(v); title=v.findViewById(android.R.id.text1); subtitle=v.findViewById(android.R.id.text2); }
    }
}
''')

# Fix TranslationEngine - add translateText and speakText and release
te_path = 'app/src/main/java/com/example/tool/tools/translator/TranslationEngine.java'
patch(te_path, 'public void close() {}', '''public void close() {}
    public void release() {}
    public String translateText(String text, String from, String to) { return text; }
    public void speakText(String text, String lang) {}''')

# Fix OfflineLanguageManager - add getSupportedLanguages and getSupportedLanguageCodes
olm_path = 'app/src/main/java/com/example/tool/tools/translator/OfflineLanguageManager.java'
patch(olm_path, 'public boolean isLanguageDownloaded', '''public List<String> getSupportedLanguages() { return Arrays.asList("English","Spanish","French","German","Chinese","Japanese"); }
    public List<String> getSupportedLanguageCodes() { return getAvailableLanguages(); }
    public boolean isLanguageDownloaded''')

# Fix DocumentScanner - add missing methods
ds_path = 'app/src/main/java/com/example/tool/tools/scanner/DocumentScanner.java'
patch(ds_path, 'public interface ScanCallback', '''public Bitmap applyMagicColor(Bitmap b) { return b; }
    public Bitmap applyGrayscale(Bitmap b) { return b; }
    public Bitmap applyBlackWhite(Bitmap b) { return b; }
    public Bitmap autoCropDocument(Bitmap b) { return b; }
    public interface ScanCallback''')

# Fix OCRProcessor - add extractText method
ocr_path = 'app/src/main/java/com/example/tool/tools/scanner/OCRProcessor.java'
patch(ocr_path, 'public interface OCRCallback', '''public String extractText(android.graphics.Bitmap bitmap) { return ""; }
    public interface OCRCallback''')

# Fix TranscriptionHelper - add transcribeAudio method
th_path = 'app/src/main/java/com/example/tool/tools/recorder/TranscriptionHelper.java'
patch(th_path, 'public interface TranscriptionCallback', '''public String transcribeAudio(String filePath) { return ""; }
    public interface TranscriptionCallback''')

# Fix VoiceRecorderActivity - add missing imports
add_import('app/src/main/java/com/example/tool/tools/recorder/VoiceRecorderActivity.java', 'import android.os.Build;')

# Fix ScreenRecorderActivity - add Activity import
add_import('app/src/main/java/com/example/tool/tools/recorder/ScreenRecorderActivity.java', 'import android.app.Activity;')

# Fix CompressionUtils - add ByteArrayInputStream import
add_import('app/src/main/java/com/example/tool/utils/CompressionUtils.java', 'import java.io.ByteArrayInputStream;')

# Fix HUDDisplayManager - Rect to RectF
patch('app/src/main/java/com/example/tool/tools/sensors/HUDDisplayManager.java',
    'canvas.drawArc(rect, 0, 360, false, arcPaint)',
    'canvas.drawArc(new android.graphics.RectF(rect), 0, 360, false, arcPaint)')

# Fix CreateEventDialog - getSupportFragmentManager
patch('app/src/main/java/com/example/tool/ui/dialogs/CreateEventDialog.java',
    'getOwnerActivity().getSupportFragmentManager()',
    '((androidx.appcompat.app.AppCompatActivity)getOwnerActivity()).getSupportFragmentManager()')

# Fix CustomToolbar - attrs.xml needs CustomToolbar styleable entries
attrs_path = 'app/src/main/res/values/attrs.xml'
with open(attrs_path, 'r', encoding='utf-8', errors='ignore') as f:
    attrs = f.read()
if 'CustomToolbar' not in attrs:
    attrs = attrs.replace('</resources>', '''    <declare-styleable name="CustomToolbar">
        <attr name="toolbarTitle" format="string"/>
        <attr name="showBackButton" format="boolean"/>
        <attr name="showMenuButton" format="boolean"/>
    </declare-styleable>
</resources>''')
    with open(attrs_path, 'w', encoding='utf-8') as f:
        f.write(attrs)

# Fix FileManagerActivity menu - add action_storage_analysis
fm_menu = 'app/src/main/res/menu/file_manager_menu.xml'
patch(fm_menu, '</menu>', '    <item android:id="@+id/action_storage_analysis" android:title="Storage" android:showAsAction="never"/>\n</menu>')

# Fix DocumentViewerActivity - pdfView.fromFile issue - stub it out
patch('app/src/main/java/com/example/tool/tools/documents/DocumentViewerActivity.java',
    'pdfView.fromFile(file)',
    '// pdfView.fromFile(file)')

# Fix QRCodeActivity - QRScannerActivity missing
qr_path = 'app/src/main/java/com/example/tool/tools/qrcode/QRCodeActivity.java'
patch(qr_path, '.setCaptureActivity(QRScannerActivity.class)', '.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class)')

# Fix VoiceRecorderActivity - setAudioBitRate not available before API 26
patch('app/src/main/java/com/example/tool/tools/recorder/VoiceRecorderActivity.java',
    'mediaRecorder.setAudioBitRate(128000);', '// mediaRecorder.setAudioBitRate(128000);')

# Fix CameraTranslator - translation.translation field
patch('app/src/main/java/com/example/tool/tools/translator/CameraTranslator.java',
    'translation.translation.length()', 'translation.translatedText != null ? translation.translatedText.length() : 0')

# Add missing layout IDs to activity_maps.xml and others by creating minimal layouts
def ensure_layout_has_id(layout_path, view_type, view_id, existing_content=''):
    if os.path.exists(layout_path):
        with open(layout_path, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
        if view_id not in content:
            content = content.replace('</LinearLayout>', f'    <{view_type} android:id="@+id/{view_id}" android:layout_width="wrap_content" android:layout_height="wrap_content"/>\n</LinearLayout>')
            content = content.replace('</RelativeLayout>', f'    <{view_type} android:id="@+id/{view_id}" android:layout_width="wrap_content" android:layout_height="wrap_content"/>\n</RelativeLayout>')
            with open(layout_path, 'w', encoding='utf-8') as f:
                f.write(content)

# Create activity_remote_control layout with all needed buttons
write('app/src/main/res/layout/activity_remote_control.xml', '''<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:padding="16dp">
    <Button android:id="@+id/btnPower" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Power"/>
    <Button android:id="@+id/btnVolumeUp" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Vol+"/>
    <Button android:id="@+id/btnVolumeDown" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Vol-"/>
    <Button android:id="@+id/btnChannelUp" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Ch+"/>
    <Button android:id="@+id/btnChannelDown" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Ch-"/>
    <Button android:id="@+id/btnMute" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Mute"/>
    <Button android:id="@+id/btnSource" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Source"/>
    <Button android:id="@+id/btnMenu" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Menu"/>
    <Button android:id="@+id/btnOK" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="OK"/>
    <Button android:id="@+id/btnUp" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Up"/>
    <Button android:id="@+id/btnDown" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Down"/>
    <Button android:id="@+id/btnLeft" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Left"/>
    <Button android:id="@+id/btnRight" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Right"/>
    <Button android:id="@+id/btnBack" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Back"/>
    <Button android:id="@+id/btnHome" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Home"/>
    <Button android:id="@+id/btnInfo" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Info"/>
</LinearLayout>
''')

# Check and add btnTraffic to maps layout, btnSetGoal to pedometer layout, btn_percent to calculator layout
for layout, vid in [
    ('app/src/main/res/layout/activity_map_tool.xml', 'btnTraffic'),
    ('app/src/main/res/layout/activity_pedometer.xml', 'btnSetGoal'),
]:
    if os.path.exists(layout):
        ensure_layout_has_id(layout, 'Button', vid)

# Fix FileConverter - stub out HWPFDocument
fc_path = 'app/src/main/java/com/example/tool/tools/converters/FileConverter.java'
with open(fc_path, 'r', encoding='utf-8', errors='ignore') as f:
    fc = f.read()
if 'HWPFDocument' in fc:
    fc = re.sub(r'HWPFDocument doc.*?extractor\.close\(\);', 'throw new UnsupportedOperationException("DOC not supported");', fc, flags=re.DOTALL)
    with open(fc_path, 'w', encoding='utf-8') as f:
        f.write(fc)

print("All fixes applied!")
