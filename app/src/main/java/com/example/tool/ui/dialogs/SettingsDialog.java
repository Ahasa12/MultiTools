package com.example.tool.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.example.multitool.R;
import com.example.tool.utils.AppConfig;

public class SettingsDialog extends Dialog {
    
    private Switch switchDarkMode, switchNotifications;
    private RadioGroup radioTempUnit;
    private Spinner spinnerLanguage;
    private SeekBar seekCacheSize;
    private TextView txtCacheValue;
    private EditText editWeatherApi, editMapsApi;
    private CheckBox chkAutoSync, chkWifiOnly;
    private Button btnSave, btnCancel;
    
    private AppConfig appConfig;
    
    public SettingsDialog(@NonNull Context context) {
        super(context);
        appConfig = AppConfig.getInstance();
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_settings);
        
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchNotifications = findViewById(R.id.switchNotifications);
        radioTempUnit = findViewById(R.id.radioTempUnit);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        seekCacheSize = findViewById(R.id.seekCacheSize);
        txtCacheValue = findViewById(R.id.txtCacheValue);
        editWeatherApi = findViewById(R.id.editWeatherApi);
        editMapsApi = findViewById(R.id.editMapsApi);
        chkAutoSync = findViewById(R.id.chkAutoSync);
        chkWifiOnly = findViewById(R.id.chkWifiOnly);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        
        loadSettings();
        setupListeners();
        
        btnSave.setOnClickListener(v -> saveSettings());
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void loadSettings() {
        // Load from AppConfig
        switchDarkMode.setChecked(appConfig.getTheme().equals(AppConfig.THEME_DARK));
        
        // Temperature unit
        String tempUnit = appConfig.getTemperatureUnit();
        if (tempUnit.equals("°C")) {
            radioTempUnit.check(R.id.radioCelsius);
        } else {
            radioTempUnit.check(R.id.radioFahrenheit);
        }
        
        // Cache size
        seekCacheSize.setProgress(50);
        txtCacheValue.setText("50 MB");
        
        // APIs
        editWeatherApi.setText(appConfig.getWeatherApiKey());
    }
    
    private void setupListeners() {
        seekCacheSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                txtCacheValue.setText(progress + " MB");
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
    
    private void saveSettings() {
        // Theme
        if (switchDarkMode.isChecked()) {
            appConfig.setTheme(AppConfig.THEME_DARK);
        } else {
            appConfig.setTheme(AppConfig.THEME_LIGHT);
        }
        
        // Temperature unit
        int checkedId = radioTempUnit.getCheckedRadioButtonId();
        if (checkedId == R.id.radioCelsius) {
            appConfig.setTemperatureUnit("°C");
        } else {
            appConfig.setTemperatureUnit("°F");
        }
        
        // API keys
        appConfig.setWeatherApiKey(editWeatherApi.getText().toString());
        
        dismiss();
    }
}








