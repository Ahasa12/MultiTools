package com.example.tool.tools.remote;
import android.app.AlertDialog;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import java.util.ArrayList;
import java.util.List;

public class RemoteControlActivity extends AppCompatActivity {
    private ConsumerIrManager irManager;
    private Spinner spinnerDevice;
    private TextView txtDeviceStatus;
    private boolean hasIR = false;
    private List<String> devices = new ArrayList<>();
    private String currentDevice = "TV";

    private static final String[] DEVICE_TYPES = {"Samsung TV","LG TV","Sony TV","TCL TV","AC Unit","DVD Player","Sound Bar","Projector"};

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remote_control);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        hasIR = irManager != null && irManager.hasIrEmitter();
        initViews();
    }

    private void initViews() {
        spinnerDevice = findViewById(R.id.spinnerDevice);
        txtDeviceStatus = findViewById(R.id.txtDeviceStatus);
        devices.add("Samsung TV"); devices.add("LG TV"); devices.add("AC Unit");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, devices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerDevice != null) spinnerDevice.setAdapter(adapter);
        if (txtDeviceStatus != null) txtDeviceStatus.setText(hasIR ? "IR Blaster: Available" : "IR Blaster: Not available (using WiFi/BT simulation)");

        int[] btnIds = {R.id.btnPower,R.id.btnMute,R.id.btnSource,R.id.btnVolumeUp,R.id.btnVolumeDown,
            R.id.btnChannelUp,R.id.btnChannelDown,R.id.btnUp,R.id.btnDown,R.id.btnLeft,R.id.btnRight,
            R.id.btnOK,R.id.btnBack,R.id.btnHome,R.id.btnMenu,R.id.btnInfo};
        String[] cmds = {"POWER","MUTE","SOURCE","VOL+","VOL-","CH+","CH-","UP","DOWN","LEFT","RIGHT","OK","BACK","HOME","MENU","INFO"};
        for (int i = 0; i < btnIds.length; i++) {
            final String cmd = cmds[i];
            Button btn = findViewById(btnIds[i]);
            if (btn != null) btn.setOnClickListener(v -> sendCommand(cmd));
        }

        Button btnAdd = findViewById(R.id.btnAddDevice);
        if (btnAdd != null) btnAdd.setOnClickListener(v -> showAddDeviceDialog());
        Button btnLearn = findViewById(R.id.btnLearnIR);
        if (btnLearn != null) btnLearn.setOnClickListener(v -> Toast.makeText(this, "IR Learning: Point remote at phone and press button", Toast.LENGTH_LONG).show());
        Button btnTest = findViewById(R.id.btnTestIR);
        if (btnTest != null) btnTest.setOnClickListener(v -> { sendCommand("POWER"); Toast.makeText(this, "Sending test IR signal...", Toast.LENGTH_SHORT).show(); });
        Button btnMacro = findViewById(R.id.btnMacro);
        if (btnMacro != null) btnMacro.setOnClickListener(v -> showMacroDialog());
        Button btnDevices = findViewById(R.id.recyclerViewDevices);
        if (btnDevices != null) btnDevices.setOnClickListener(v -> showDevicesDialog());
    }

    private void sendCommand(String cmd) {
        if (hasIR) {
            try {
                int[] pattern = getIRPattern(cmd);
                irManager.transmit(38000, pattern);
                Toast.makeText(this, cmd + " sent via IR", Toast.LENGTH_SHORT).show();
            } catch (Exception e) { Toast.makeText(this, cmd + " (IR error: " + e.getMessage() + ")", Toast.LENGTH_SHORT).show(); }
        } else {
            Toast.makeText(this, cmd + " ? " + currentDevice, Toast.LENGTH_SHORT).show();
        }
    }

    private int[] getIRPattern(String cmd) {
        // Generic NEC protocol pattern (simplified)
        return new int[]{9000,4500,560,560,560,1690,560,560,560,560,560,1690,560,1690,560,560,560,1690,560,560,560,560,560,560,560,560,560,560,560,560,560,560,560,1690,560,1690,560,560,560,560,560,1690,560,560,560,1690,560,1690,560,560,560,560,560,1690,560,1690,560,560,560,1690,560,560,560,560,560,560,560};
    }

    private void showAddDeviceDialog() {
        new AlertDialog.Builder(this).setTitle("Add Device").setItems(DEVICE_TYPES, (d, w) -> {
            devices.add(DEVICE_TYPES[w]);
            currentDevice = DEVICE_TYPES[w];
            if (spinnerDevice != null) ((ArrayAdapter)spinnerDevice.getAdapter()).notifyDataSetChanged();
            if (txtDeviceStatus != null) txtDeviceStatus.setText("Active: " + currentDevice);
            Toast.makeText(this, "Added: " + DEVICE_TYPES[w], Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showMacroDialog() {
        String[] macros = {"TV On + Volume 20", "Sleep Mode (TV Off + AC Off)", "Movie Mode (Dim + Surround)", "Good Morning (TV On + AC)"};
        new AlertDialog.Builder(this).setTitle("Macros").setItems(macros, (d, w) -> {
            Toast.makeText(this, "Running macro: " + macros[w], Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showDevicesDialog() {
        if (devices.isEmpty()) { Toast.makeText(this, "No devices added", Toast.LENGTH_SHORT).show(); return; }
        String[] devArr = devices.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("My Devices").setItems(devArr, (d, w) -> {
            currentDevice = devArr[w];
            if (spinnerDevice != null) spinnerDevice.setSelection(w);
            if (txtDeviceStatus != null) txtDeviceStatus.setText("Active: " + currentDevice);
        }).show();
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) { if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; } return super.onOptionsItemSelected(item); }
}
