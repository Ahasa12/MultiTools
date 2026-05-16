package com.example.tool.tools.clock;

import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ClockToolActivity extends AppCompatActivity {

    private FrameLayout contentContainer;
    private FloatingActionButton fab;
    private TabLayout tabLayout;
    private int currentTab = 0;

    // Stopwatch
    private long stopwatchStart = 0, stopwatchElapsed = 0;
    private boolean stopwatchRunning = false;
    private List<String> laps = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());

    // Timer
    private long timerTotal = 0, timerRemaining = 0;
    private boolean timerRunning = false;

    // Alarms
    private List<AlarmItem> alarms = new ArrayList<>();
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clock_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = getSharedPreferences("alarms", MODE_PRIVATE);
        contentContainer = findViewById(R.id.contentContainer);
        fab = findViewById(R.id.fab);
        tabLayout = findViewById(R.id.tabLayout);

        loadAlarms();
        showAlarmTab();

        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override public void onTabSelected(TabLayout.Tab tab) {
                    currentTab = tab.getPosition();
                    switch (currentTab) {
                        case 0: showAlarmTab(); break;
                        case 1: showWorldClockTab(); break;
                        case 2: showTimerTab(); break;
                        case 3: showStopwatchTab(); break;
                    }
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        if (fab != null) fab.setOnClickListener(v -> onFabClick());
    }

    private void onFabClick() {
        switch (currentTab) {
            case 0: showAddAlarmDialog(); break;
            case 1: showAddWorldClockDialog(); break;
            case 2: case 3: break;
        }
    }

    // ===== ALARM =====
    private void showAlarmTab() {
        View v = LayoutInflater.from(this).inflate(R.layout.fragment_alarm, null);
        contentContainer.removeAllViews();
        contentContainer.addView(v);

        RecyclerView rv = v.findViewById(R.id.recyclerAlarms);
        TextView txtNext = v.findViewById(R.id.txtNextAlarm);
        rv.setLayoutManager(new LinearLayoutManager(this));
        AlarmAdapter adapter = new AlarmAdapter(alarms, this::onAlarmToggle, this::onAlarmDelete);
        rv.setAdapter(adapter);

        if (!alarms.isEmpty()) {
            AlarmItem next = alarms.get(0);
            txtNext.setText("Next alarm: " + next.getTimeString() + (next.getLabel().isEmpty() ? "" : " - " + next.getLabel()));
        }
    }

    private void showAddAlarmDialog() {
        View dialogView = new TimePicker(this);
        TimePicker tp = new TimePicker(this);
        tp.setIs24HourView(false);
        Calendar cal = Calendar.getInstance();
        tp.setHour(cal.get(Calendar.HOUR_OF_DAY));
        tp.setMinute(cal.get(Calendar.MINUTE));

        android.widget.EditText etLabel = new android.widget.EditText(this);
        etLabel.setHint("Alarm label (optional)");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 8);
        layout.addView(tp);
        layout.addView(etLabel);

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        boolean[] selectedDays = new boolean[7];

        new AlertDialog.Builder(this)
            .setTitle("Set Alarm")
            .setView(layout)
            .setPositiveButton("Set", (d, w) -> {
                int hour = tp.getHour();
                int minute = tp.getMinute();
                String label = etLabel.getText().toString().trim();
                AlarmItem alarm = new AlarmItem(hour, minute, label, true);
                alarms.add(alarm);
                saveAlarms();
                scheduleAlarm(alarm);
                showAlarmTab();
                Toast.makeText(this, "Alarm set for " + alarm.getTimeString(), Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void scheduleAlarm(AlarmItem alarm) {
        try {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, com.example.tool.receivers.AlarmReceiver.class);
            intent.putExtra("label", alarm.getLabel());
            PendingIntent pi = PendingIntent.getBroadcast(this, alarm.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, alarm.getHour());
            cal.set(Calendar.MINUTE, alarm.getMinute());
            cal.set(Calendar.SECOND, 0);
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_MONTH, 1);
            if (am != null) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void onAlarmToggle(AlarmItem alarm) {
        alarm.setEnabled(!alarm.isEnabled());
        if (alarm.isEnabled()) scheduleAlarm(alarm);
        saveAlarms();
    }

    private void onAlarmDelete(AlarmItem alarm) {
        alarms.remove(alarm); saveAlarms(); showAlarmTab();
        Toast.makeText(this, "Alarm deleted", Toast.LENGTH_SHORT).show();
    }

    private void saveAlarms() {
        try {
            JSONArray arr = new JSONArray();
            for (AlarmItem a : alarms) {
                JSONObject obj = new JSONObject();
                obj.put("hour", a.getHour()); obj.put("minute", a.getMinute());
                obj.put("label", a.getLabel()); obj.put("enabled", a.isEnabled());
                arr.put(obj);
            }
            prefs.edit().putString("alarms", arr.toString()).apply();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadAlarms() {
        alarms.clear();
        try {
            String json = prefs.getString("alarms", "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                alarms.add(new AlarmItem(obj.getInt("hour"), obj.getInt("minute"), obj.getString("label"), obj.getBoolean("enabled")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ===== WORLD CLOCK =====
    private List<String> worldClockZones = new ArrayList<>();

    private void showWorldClockTab() {
        View v = LayoutInflater.from(this).inflate(R.layout.fragment_world_clock, null);
        contentContainer.removeAllViews();
        contentContainer.addView(v);

        TextView txtLocal = v.findViewById(R.id.txtLocalTime);
        RecyclerView rv = v.findViewById(R.id.recyclerWorldClocks);
        rv.setLayoutManager(new LinearLayoutManager(this));

        if (worldClockZones.isEmpty()) {
            worldClockZones.add("America/New_York");
            worldClockZones.add("Europe/London");
            worldClockZones.add("Asia/Tokyo");
            worldClockZones.add("Asia/Dubai");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
        if (txtLocal != null) {
            handler.post(new Runnable() {
                @Override public void run() {
                    txtLocal.setText("Local: " + sdf.format(new Date()));
                    handler.postDelayed(this, 1000);
                }
            });
        }

        WorldClockAdapter adapter = new WorldClockAdapter(worldClockZones);
        rv.setAdapter(adapter);
        handler.post(new Runnable() {
            @Override public void run() { adapter.notifyDataSetChanged(); handler.postDelayed(this, 1000); }
        });
    }

    private void showAddWorldClockDialog() {
        String[] zones = {"America/New_York", "America/Los_Angeles", "America/Chicago", "Europe/London",
            "Europe/Paris", "Europe/Berlin", "Asia/Dubai", "Asia/Kolkata", "Asia/Tokyo",
            "Asia/Shanghai", "Australia/Sydney", "Pacific/Auckland"};
        new AlertDialog.Builder(this).setTitle("Add World Clock")
            .setItems(zones, (d, w) -> {
                if (!worldClockZones.contains(zones[w])) {
                    worldClockZones.add(zones[w]);
                    showWorldClockTab();
                }
            }).show();
    }

    // ===== TIMER =====
    private TextView txtTimerDisplay;
    private Runnable timerRunnable;

    private void showTimerTab() {
        View v = LayoutInflater.from(this).inflate(R.layout.fragment_timer, null);
        contentContainer.removeAllViews();
        contentContainer.addView(v);

        txtTimerDisplay = v.findViewById(R.id.txtTimer);
        Button btnH = v.findViewById(R.id.btnH);
        Button btnM = v.findViewById(R.id.btnM);
        Button btnS = v.findViewById(R.id.btnS);
        Button btnStart = v.findViewById(R.id.btnTimerStart);
        Button btnReset = v.findViewById(R.id.btnTimerReset);

        updateTimerDisplay();

        if (btnH != null) btnH.setOnClickListener(x -> { timerTotal += 3600000; timerRemaining += 3600000; updateTimerDisplay(); });
        if (btnM != null) btnM.setOnClickListener(x -> { timerTotal += 60000; timerRemaining += 60000; updateTimerDisplay(); });
        if (btnS != null) btnS.setOnClickListener(x -> { timerTotal += 1000; timerRemaining += 1000; updateTimerDisplay(); });

        if (btnStart != null) btnStart.setOnClickListener(x -> {
            if (timerRemaining <= 0) { Toast.makeText(this, "Set a time first", Toast.LENGTH_SHORT).show(); return; }
            timerRunning = !timerRunning;
            btnStart.setText(timerRunning ? "PAUSE" : "RESUME");
            if (timerRunning) startTimer();
            else handler.removeCallbacks(timerRunnable);
        });

        if (btnReset != null) btnReset.setOnClickListener(x -> {
            timerRunning = false;
            if (timerRunnable != null) handler.removeCallbacks(timerRunnable);
            timerRemaining = timerTotal;
            updateTimerDisplay();
            if (btnStart != null) btnStart.setText("START");
        });
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override public void run() {
                if (!timerRunning) return;
                timerRemaining -= 100;
                if (timerRemaining <= 0) {
                    timerRemaining = 0; timerRunning = false;
                    updateTimerDisplay();
                    Toast.makeText(ClockToolActivity.this, "Timer finished!", Toast.LENGTH_LONG).show();
                    return;
                }
                updateTimerDisplay();
                handler.postDelayed(this, 100);
            }
        };
        handler.post(timerRunnable);
    }

    private void updateTimerDisplay() {
        if (txtTimerDisplay == null) return;
        long ms = timerRemaining;
        long h = ms / 3600000; ms %= 3600000;
        long m = ms / 60000; ms %= 60000;
        long s = ms / 1000;
        txtTimerDisplay.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s));
    }

    // ===== STOPWATCH =====
    private TextView txtStopwatchDisplay;
    private RecyclerView recyclerLaps;
    private Runnable stopwatchRunnable;
    private List<String> lapList = new ArrayList<>();

    private void showStopwatchTab() {
        View v = LayoutInflater.from(this).inflate(R.layout.fragment_stopwatch, null);
        contentContainer.removeAllViews();
        contentContainer.addView(v);

        txtStopwatchDisplay = v.findViewById(R.id.txtStopwatch);
        recyclerLaps = v.findViewById(R.id.recyclerLaps);
        Button btnStartStop = v.findViewById(R.id.btnStartStop);
        Button btnLap = v.findViewById(R.id.btnLap);
        Button btnReset = v.findViewById(R.id.btnReset);

        recyclerLaps.setLayoutManager(new LinearLayoutManager(this));
        LapAdapter lapAdapter = new LapAdapter(lapList);
        recyclerLaps.setAdapter(lapAdapter);

        updateStopwatchDisplay();

        if (btnStartStop != null) btnStartStop.setOnClickListener(x -> {
            stopwatchRunning = !stopwatchRunning;
            btnStartStop.setText(stopwatchRunning ? "STOP" : "START");
            if (stopwatchRunning) {
                stopwatchStart = System.currentTimeMillis() - stopwatchElapsed;
                startStopwatch();
            } else handler.removeCallbacks(stopwatchRunnable);
        });

        if (btnLap != null) btnLap.setOnClickListener(x -> {
            if (stopwatchRunning) {
                lapList.add(0, "Lap " + (lapList.size() + 1) + "  " + formatStopwatch(stopwatchElapsed));
                lapAdapter.notifyDataSetChanged();
            }
        });

        if (btnReset != null) btnReset.setOnClickListener(x -> {
            stopwatchRunning = false;
            handler.removeCallbacks(stopwatchRunnable);
            stopwatchElapsed = 0; lapList.clear();
            lapAdapter.notifyDataSetChanged();
            updateStopwatchDisplay();
            if (btnStartStop != null) btnStartStop.setText("START");
        });
    }

    private void startStopwatch() {
        stopwatchRunnable = new Runnable() {
            @Override public void run() {
                if (!stopwatchRunning) return;
                stopwatchElapsed = System.currentTimeMillis() - stopwatchStart;
                updateStopwatchDisplay();
                handler.postDelayed(this, 10);
            }
        };
        handler.post(stopwatchRunnable);
    }

    private void updateStopwatchDisplay() {
        if (txtStopwatchDisplay == null) return;
        txtStopwatchDisplay.setText(formatStopwatch(stopwatchElapsed));
    }

    private String formatStopwatch(long ms) {
        long h = ms / 3600000; ms %= 3600000;
        long m = ms / 60000; ms %= 60000;
        long s = ms / 1000;
        long cs = (ms % 1000) / 10;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d.%02d", h, m, s, cs);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // Inner classes
    static class AlarmItem {
        private int hour, minute; private String label; private boolean enabled;
        AlarmItem(int h, int m, String l, boolean e) { hour=h; minute=m; label=l; enabled=e; }
        public int getHour() { return hour; }
        public int getMinute() { return minute; }
        public String getLabel() { return label; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean e) { enabled = e; }
        public String getTimeString() {
            return String.format(Locale.getDefault(), "%02d:%02d %s", hour > 12 ? hour-12 : (hour==0?12:hour), minute, hour >= 12 ? "PM" : "AM");
        }
    }

    class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.VH> {
        private final List<AlarmItem> items;
        private final java.util.function.Consumer<AlarmItem> onToggle, onDelete;
        AlarmAdapter(List<AlarmItem> items, java.util.function.Consumer<AlarmItem> onToggle, java.util.function.Consumer<AlarmItem> onDelete) {
            this.items=items; this.onToggle=onToggle; this.onDelete=onDelete;
        }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext()).inflate(android.R.layout.simple_list_item_2, p, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            AlarmItem a = items.get(pos);
            h.t1.setText(a.getTimeString());
            h.t2.setText((a.getLabel().isEmpty() ? "Alarm" : a.getLabel()) + (a.isEnabled() ? " ?" : " (off)"));
            h.t1.setTextColor(a.isEnabled() ? 0xFFFFFFFF : 0xFF888888);
            h.itemView.setOnClickListener(v -> onToggle.accept(a));
            h.itemView.setOnLongClickListener(v -> { onDelete.accept(a); return true; });
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder { TextView t1, t2; VH(View v) { super(v); t1=v.findViewById(android.R.id.text1); t2=v.findViewById(android.R.id.text2); if(t1!=null)t1.setTextColor(0xFFFFFFFF); if(t2!=null)t2.setTextColor(0xFF888888); } }
    }

    class WorldClockAdapter extends RecyclerView.Adapter<WorldClockAdapter.VH> {
        private final List<String> zones;
        WorldClockAdapter(List<String> zones) { this.zones = zones; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext()).inflate(android.R.layout.simple_list_item_2, p, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            String zone = zones.get(pos);
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone(zone));
            SimpleDateFormat dateSdf = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
            dateSdf.setTimeZone(TimeZone.getTimeZone(zone));
            h.t1.setText(sdf.format(new Date()));
            h.t2.setText(zone.replace("_", " ") + " ? " + dateSdf.format(new Date()));
            if (h.t1 != null) h.t1.setTextColor(0xFFFFFFFF);
            if (h.t2 != null) h.t2.setTextColor(0xFF888888);
        }
        @Override public int getItemCount() { return zones.size(); }
        class VH extends RecyclerView.ViewHolder { TextView t1, t2; VH(View v) { super(v); t1=v.findViewById(android.R.id.text1); t2=v.findViewById(android.R.id.text2); } }
    }

    class LapAdapter extends RecyclerView.Adapter<LapAdapter.VH> {
        private final List<String> laps;
        LapAdapter(List<String> laps) { this.laps = laps; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext()).inflate(android.R.layout.simple_list_item_1, p, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            h.t1.setText(laps.get(pos));
            h.t1.setTextColor(0xFFFFFFFF);
        }
        @Override public int getItemCount() { return laps.size(); }
        class VH extends RecyclerView.ViewHolder { TextView t1; VH(View v) { super(v); t1=v.findViewById(android.R.id.text1); } }
    }
}

