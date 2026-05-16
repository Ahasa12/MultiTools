package com.example.tool;
import com.example.multitool.R;
import com.example.tool.utils.AppConfig;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tool.adapters.ToolGridAdapter;
import com.example.tool.models.ToolItem;
import com.example.tool.tools.calculator.CalculatorActivity;
import com.example.tool.tools.calendar.CalendarToolActivity;
import com.example.tool.tools.cleaner.CleanerActivity;
import com.example.tool.tools.clock.ClockToolActivity;
import com.example.tool.tools.sensors.CompassActivity;
import com.example.tool.tools.download.DownloadManagerActivity;
import com.example.tool.tools.filemanager.FileManagerActivity;
import com.example.tool.tools.maps.MapToolActivity;
import com.example.tool.tools.mediaplayer.MediaPlayerActivity;
import com.example.tool.tools.notes.NotesActivity;
import com.example.tool.tools.qrcode.QRCodeActivity;
import com.example.tool.tools.remote.RemoteControlActivity;
import com.example.tool.tools.recorder.ScreenRecorderActivity;
import com.example.tool.tools.network.SpeedTestActivity;
import com.example.tool.tools.sensors.LevelerActivity;
import com.example.tool.tools.health.PedometerActivity;
import com.example.tool.tools.scanner.CamScannerActivity;
import com.example.tool.tools.translator.TranslatorActivity;
import com.example.tool.tools.weather.WeatherToolActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ToolGridAdapter.OnToolClickListener {
    
    private RecyclerView recyclerViewTools;
    private ToolGridAdapter adapter;
    private List<ToolItem> toolList;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize UI components
        recyclerViewTools = findViewById(R.id.recyclerViewTools);
        toolList = createToolList();
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        adapter = new ToolGridAdapter(this, toolList, this);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(4));
        recyclerViewTools.setLayoutManager(layoutManager);
        recyclerViewTools.setAdapter(adapter);
        
        // Check first run
        if (AppConfig.getInstance().isFirstRun()) {
            showWelcomeDialog();
            AppConfig.getInstance().setFirstRun(false);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_settings) {
            // Open settings
            return true;
        } else if (id == R.id.action_about) {
            // Open about dialog
            return true;
        } else if (id == R.id.action_help) {
            // Open help
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onToolClick(ToolItem toolItem) {
        // Handle tool click
        Intent intent = null;
        
        switch (toolItem.getId()) {
            case 1: // Calculator
                intent = new Intent(this, CalculatorActivity.class);
                break;
            case 2: // File Manager
                intent = new Intent(this, FileManagerActivity.class);
                break;
            case 3: // Media Player
                intent = new Intent(this, MediaPlayerActivity.class);
                break;
            case 4: // Notes
                intent = new Intent(this, NotesActivity.class);
                break;
            case 5: // Calendar
                intent = new Intent(this, CalendarToolActivity.class);
                break;
            case 6: // Clock
                intent = new Intent(this, ClockToolActivity.class);
                break;
            case 7: // Weather
                intent = new Intent(this, WeatherToolActivity.class);
                break;
            case 8: // Maps
                intent = new Intent(this, MapToolActivity.class);
                break;
            case 9: // Scanner
                intent = new Intent(this, CamScannerActivity.class);
                break;
            case 10: // Translator
                intent = new Intent(this, TranslatorActivity.class);
                break;
            case 11: // QR Code
                intent = new Intent(this, QRCodeActivity.class);
                break;
            case 12: // Compass
                intent = new Intent(this, CompassActivity.class);
                break;
            case 13: // Download Manager
                intent = new Intent(this, DownloadManagerActivity.class);
                break;
            case 14: // Cleaner
                intent = new Intent(this, CleanerActivity.class);
                break;
            case 15: // Remote Control
                intent = new Intent(this, RemoteControlActivity.class);
                break;
            case 16: // Recorder
                intent = new Intent(this, ScreenRecorderActivity.class);
                break;
            case 17: // Speed Test
                intent = new Intent(this, SpeedTestActivity.class);
                break;
            case 18: // Leveler
                intent = new Intent(this, LevelerActivity.class);
                break;
            case 19: // Pedometer
                intent = new Intent(this, PedometerActivity.class);
                break;
        }
        
        if (intent != null) {
            startActivity(intent);
        }
    }
    
    private List<ToolItem> createToolList() {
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
    }
    private void showWelcomeDialog() {
        // TODO: Implement welcome dialog
    }
}




















