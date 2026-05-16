import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# ============ CALENDAR ============
write("app/src/main/res/layout/activity_calendar_tool.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F8F9FA">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        app:titleTextColor="#FFFFFF"
        app:title="Calendar"/>

    <com.google.android.material.tabs.TabLayout
        android:id="@+id/tabLayout"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="?attr/colorPrimary"
        app:tabTextColor="#80FFFFFF"
        app:tabSelectedTextColor="#FFFFFF"
        app:tabIndicatorColor="#FFFFFF"
        app:tabMode="fixed">
        <com.google.android.material.tabs.TabItem android:text="DAY"/>
        <com.google.android.material.tabs.TabItem android:text="WEEK"/>
        <com.google.android.material.tabs.TabItem android:text="MONTH"/>
        <com.google.android.material.tabs.TabItem android:text="AGENDA"/>
    </com.google.android.material.tabs.TabLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:background="#FFFFFF"
        android:padding="8dp"
        android:gravity="center_vertical"
        android:elevation="2dp">
        <ImageView
            android:id="@+id/btnPrevMonth"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:src="@drawable/ic_skip_previous"
            android:tint="@color/primary"
            android:padding="4dp"
            android:background="?attr/selectableItemBackgroundBorderless"/>
        <TextView
            android:id="@+id/txtMonthYear"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center"
            android:textSize="18sp"
            android:textStyle="bold"
            android:textColor="#212121"/>
        <ImageView
            android:id="@+id/btnNextMonth"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:src="@drawable/ic_skip_next"
            android:tint="@color/primary"
            android:padding="4dp"
            android:background="?attr/selectableItemBackgroundBorderless"/>
        <ImageView
            android:id="@+id/btnToday"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:src="@drawable/ic_clock"
            android:tint="@color/primary"
            android:padding="4dp"
            android:background="?attr/selectableItemBackgroundBorderless"/>
    </LinearLayout>

    <GridLayout
        android:id="@+id/dayHeaders"
        android:layout_width="match_parent"
        android:layout_height="32dp"
        android:background="#FFFFFF"
        android:columnCount="7"
        android:rowCount="1">
    </GridLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/calendarGrid"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="#FFFFFF"/>

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="#E0E0E0"/>

    <TextView
        android:id="@+id/txtSelectedDate"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="12dp"
        android:textSize="14sp"
        android:textStyle="bold"
        android:textColor="@color/primary"
        android:background="#E8F0FE"/>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerEvents"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:padding="8dp"
        android:clipToPadding="false"/>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddEvent"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:src="@drawable/ic_add_alarm"
        app:backgroundTint="@color/primary"
        app:tint="#FFFFFF"/>

</LinearLayout>
""")

write("app/src/main/res/layout/item_calendar_day.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:orientation="vertical"
    android:gravity="center"
    android:padding="2dp"
    android:background="?attr/selectableItemBackground">
    <TextView
        android:id="@+id/txtDay"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:gravity="center"
        android:textSize="14sp"
        android:textColor="#212121"/>
    <View
        android:id="@+id/eventDot"
        android:layout_width="4dp"
        android:layout_height="4dp"
        android:background="@color/primary"
        android:visibility="gone"/>
</LinearLayout>
""")

write("app/src/main/res/layout/item_event.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="8dp"
    android:background="?attr/selectableItemBackground"
    android:gravity="center_vertical">
    <View
        android:id="@+id/colorBar"
        android:layout_width="4dp"
        android:layout_height="match_parent"
        android:background="@color/primary"
        android:layout_marginEnd="8dp"/>
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical">
        <TextView
            android:id="@+id/txtEventTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="14sp"
            android:textStyle="bold"
            android:textColor="#212121"/>
        <TextView
            android:id="@+id/txtEventTime"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="12sp"
            android:textColor="#757575"/>
        <TextView
            android:id="@+id/txtEventDesc"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="11sp"
            android:textColor="#9E9E9E"/>
    </LinearLayout>
    <ImageView
        android:id="@+id/btnDeleteEvent"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:src="@drawable/ic_trash"
        android:tint="#9E9E9E"
        android:padding="4dp"
        android:background="?attr/selectableItemBackgroundBorderless"/>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/calendar/CalendarToolActivity.java", """package com.example.tool.tools.calendar;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CalendarEvent;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarToolActivity extends AppCompatActivity {

    private TextView txtMonthYear, txtSelectedDate;
    private ImageView btnPrevMonth, btnNextMonth, btnToday;
    private RecyclerView recyclerEvents, calendarGrid;
    private GridLayout dayHeaders;
    private FloatingActionButton fabAddEvent;
    private TabLayout tabLayout;

    private Calendar currentCalendar = Calendar.getInstance();
    private Calendar selectedDate = Calendar.getInstance();
    private List<CalendarEvent> allEvents = new ArrayList<>();
    private EventAdapter eventAdapter;
    private CalendarGridAdapter gridAdapter;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "calendar_events";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initViews();
        loadEvents();
        setupDayHeaders();
        updateCalendar();
    }

    private void initViews() {
        txtMonthYear = findViewById(R.id.txtMonthYear);
        txtSelectedDate = findViewById(R.id.txtSelectedDate);
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        btnToday = findViewById(R.id.btnToday);
        recyclerEvents = findViewById(R.id.recyclerEvents);
        calendarGrid = findViewById(R.id.calendarGrid);
        dayHeaders = findViewById(R.id.dayHeaders);
        fabAddEvent = findViewById(R.id.fabAddEvent);
        tabLayout = findViewById(R.id.tabLayout);

        eventAdapter = new EventAdapter(new ArrayList<>(), this::onEventLongClick);
        recyclerEvents.setLayoutManager(new LinearLayoutManager(this));
        recyclerEvents.setAdapter(eventAdapter);

        gridAdapter = new CalendarGridAdapter(this, currentCalendar, allEvents, this::onDayClick);
        calendarGrid.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 7));
        calendarGrid.setAdapter(gridAdapter);

        btnPrevMonth.setOnClickListener(v -> { currentCalendar.add(Calendar.MONTH, -1); updateCalendar(); });
        btnNextMonth.setOnClickListener(v -> { currentCalendar.add(Calendar.MONTH, 1); updateCalendar(); });
        btnToday.setOnClickListener(v -> { currentCalendar = Calendar.getInstance(); selectedDate = Calendar.getInstance(); updateCalendar(); showEventsForDate(selectedDate); });
        fabAddEvent.setOnClickListener(v -> showAddEventDialog());

        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override public void onTabSelected(TabLayout.Tab tab) { handleViewChange(tab.getPosition()); }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private void handleViewChange(int pos) {
        switch (pos) {
            case 0: showDayView(); break;
            case 1: showWeekView(); break;
            case 2: updateCalendar(); break;
            case 3: showAgendaView(); break;
        }
    }

    private void showDayView() {
        showEventsForDate(selectedDate);
        Toast.makeText(this, "Day: " + formatDate(selectedDate), Toast.LENGTH_SHORT).show();
    }

    private void showWeekView() {
        Calendar weekStart = (Calendar) selectedDate.clone();
        weekStart.set(Calendar.DAY_OF_WEEK, weekStart.getFirstDayOfWeek());
        List<CalendarEvent> weekEvents = new ArrayList<>();
        Calendar day = (Calendar) weekStart.clone();
        for (int i = 0; i < 7; i++) {
            weekEvents.addAll(getEventsForDate(day));
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
        eventAdapter.setEvents(weekEvents);
        if (txtSelectedDate != null) txtSelectedDate.setText("Week of " + formatDate(weekStart));
    }

    private void showAgendaView() {
        List<CalendarEvent> sorted = new ArrayList<>(allEvents);
        sorted.sort((a, b) -> Long.compare(a.getStartTime(), b.getStartTime()));
        eventAdapter.setEvents(sorted);
        if (txtSelectedDate != null) txtSelectedDate.setText("All Events (" + sorted.size() + ")");
    }

    private void setupDayHeaders() {
        if (dayHeaders == null) return;
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        dayHeaders.removeAllViews();
        for (String day : days) {
            TextView tv = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            tv.setLayoutParams(params);
            tv.setText(day);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setTextSize(11);
            tv.setTextColor(0xFF757575);
            dayHeaders.addView(tv);
        }
    }

    private void updateCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        if (txtMonthYear != null) txtMonthYear.setText(sdf.format(currentCalendar.getTime()));
        if (gridAdapter != null) gridAdapter.updateCalendar(currentCalendar);
        showEventsForDate(selectedDate);
    }

    private void onDayClick(Calendar day) {
        selectedDate = (Calendar) day.clone();
        showEventsForDate(selectedDate);
    }

    private void showEventsForDate(Calendar date) {
        List<CalendarEvent> dayEvents = getEventsForDate(date);
        eventAdapter.setEvents(dayEvents);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault());
        if (txtSelectedDate != null) txtSelectedDate.setText(sdf.format(date.getTime()) + " ? " + dayEvents.size() + " event(s)");
    }

    private List<CalendarEvent> getEventsForDate(Calendar date) {
        List<CalendarEvent> result = new ArrayList<>();
        for (CalendarEvent event : allEvents) {
            Calendar eventCal = Calendar.getInstance();
            eventCal.setTimeInMillis(event.getStartTime());
            if (eventCal.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                eventCal.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)) {
                result.add(event);
            }
        }
        return result;
    }

    private void showAddEventDialog() {
        View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        EditText etTitle = new EditText(this); etTitle.setHint("Event title"); layout.addView(etTitle);
        EditText etDesc = new EditText(this); etDesc.setHint("Description (optional)"); layout.addView(etDesc);
        EditText etLocation = new EditText(this); etLocation.setHint("Location (optional)"); layout.addView(etLocation);

        final long[] startTime = {selectedDate.getTimeInMillis()};
        final long[] endTime = {selectedDate.getTimeInMillis() + 3600000};

        TextView tvStart = new TextView(this);
        tvStart.setText("Start: " + formatDateTime(startTime[0]));
        tvStart.setTextColor(0xFF4285F4); tvStart.setPadding(0, 8, 0, 0);
        tvStart.setOnClickListener(v -> showDateTimePicker(startTime[0], time -> { startTime[0] = time; tvStart.setText("Start: " + formatDateTime(time)); }));
        layout.addView(tvStart);

        TextView tvEnd = new TextView(this);
        tvEnd.setText("End: " + formatDateTime(endTime[0]));
        tvEnd.setTextColor(0xFF4285F4); tvEnd.setPadding(0, 8, 0, 0);
        tvEnd.setOnClickListener(v -> showDateTimePicker(endTime[0], time -> { endTime[0] = time; tvEnd.setText("End: " + formatDateTime(time)); }));
        layout.addView(tvEnd);

        String[] colors = {"Blue", "Red", "Green", "Orange", "Purple"};
        int[] colorVals = {0xFF4285F4, 0xFFEA4335, 0xFF34A853, 0xFFFF6D00, 0xFF9C27B0};
        final int[] selectedColor = {0xFF4285F4};
        TextView tvColor = new TextView(this);
        tvColor.setText("Color: Blue"); tvColor.setTextColor(0xFF4285F4); tvColor.setPadding(0, 8, 0, 0);
        tvColor.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Event Color").setItems(colors, (d, w) -> { selectedColor[0] = colorVals[w]; tvColor.setText("Color: " + colors[w]); tvColor.setTextColor(colorVals[w]); }).show());
        layout.addView(tvColor);

        String[] recurrOptions = {"None", "Daily", "Weekly", "Monthly", "Yearly"};
        final String[] selectedRecurr = {"None"};
        TextView tvRecurr = new TextView(this);
        tvRecurr.setText("Repeat: None"); tvRecurr.setTextColor(0xFF757575); tvRecurr.setPadding(0, 8, 0, 0);
        tvRecurr.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Repeat").setItems(recurrOptions, (d, w) -> { selectedRecurr[0] = recurrOptions[w]; tvRecurr.setText("Repeat: " + recurrOptions[w]); }).show());
        layout.addView(tvRecurr);

        new AlertDialog.Builder(this)
            .setTitle("New Event")
            .setView(layout)
            .setPositiveButton("Save", (d, w) -> {
                String title = etTitle.getText().toString().trim();
                if (title.isEmpty()) { Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show(); return; }
                CalendarEvent event = new CalendarEvent();
                event.setId(System.currentTimeMillis());
                event.setTitle(title);
                event.setDescription(etDesc.getText().toString());
                event.setLocation(etLocation.getText().toString());
                event.setStartTime(startTime[0]);
                event.setEndTime(endTime[0]);
                event.setColor(selectedColor[0]);
                event.setRecurrence(selectedRecurr[0]);
                allEvents.add(event);
                saveEvents();
                updateCalendar();
                Toast.makeText(this, "Event saved!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showDateTimePicker(long initialTime, java.util.function.Consumer<Long> callback) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(initialTime);
        new DatePickerDialog(this, (dp, y, m, d) -> {
            cal.set(y, m, d);
            new TimePickerDialog(this, (tp, h, min) -> {
                cal.set(Calendar.HOUR_OF_DAY, h);
                cal.set(Calendar.MINUTE, min);
                callback.accept(cal.getTimeInMillis());
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void onEventLongClick(CalendarEvent event) {
        new AlertDialog.Builder(this)
            .setTitle(event.getTitle())
            .setItems(new String[]{"Edit", "Delete"}, (d, w) -> {
                if (w == 1) {
                    allEvents.remove(event);
                    saveEvents();
                    updateCalendar();
                    Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private void saveEvents() {
        try {
            JSONArray arr = new JSONArray();
            for (CalendarEvent e : allEvents) {
                JSONObject obj = new JSONObject();
                obj.put("id", e.getId()); obj.put("title", e.getTitle());
                obj.put("desc", e.getDescription()); obj.put("location", e.getLocation());
                obj.put("start", e.getStartTime()); obj.put("end", e.getEndTime());
                obj.put("color", e.getColor()); obj.put("recurrence", e.getRecurrence());
                arr.put(obj);
            }
            prefs.edit().putString("events", arr.toString()).apply();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadEvents() {
        allEvents.clear();
        try {
            String json = prefs.getString("events", "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                CalendarEvent e = new CalendarEvent();
                e.setId(obj.getLong("id")); e.setTitle(obj.getString("title"));
                e.setDescription(obj.optString("desc")); e.setLocation(obj.optString("location"));
                e.setStartTime(obj.getLong("start")); e.setEndTime(obj.getLong("end"));
                e.setColor(obj.optInt("color", 0xFF4285F4)); e.setRecurrence(obj.optString("recurrence", "None"));
                allEvents.add(e);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String formatDate(Calendar cal) {
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(cal.getTime());
    }

    private String formatDateTime(long ms) {
        return new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(new java.util.Date(ms));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Search Events").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Time Insights").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 3, 0, "Focus Time").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 4, 0, "Go to Date").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: showSearchDialog(); return true;
            case 2: showTimeInsights(); return true;
            case 3: showFocusTime(); return true;
            case 4: showGoToDate(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSearchDialog() {
        EditText input = new EditText(this); input.setHint("Search events...");
        new AlertDialog.Builder(this).setTitle("Search Events").setView(input)
            .setPositiveButton("Search", (d, w) -> {
                String q = input.getText().toString().toLowerCase();
                List<CalendarEvent> results = new ArrayList<>();
                for (CalendarEvent e : allEvents) if (e.getTitle().toLowerCase().contains(q)) results.add(e);
                eventAdapter.setEvents(results);
                if (txtSelectedDate != null) txtSelectedDate.setText("Search results: " + results.size());
            }).setNegativeButton("Cancel", null).show();
    }

    private void showTimeInsights() {
        long totalMs = 0;
        for (CalendarEvent e : allEvents) totalMs += (e.getEndTime() - e.getStartTime());
        long hours = totalMs / 3600000;
        long mins = (totalMs % 3600000) / 60000;
        new AlertDialog.Builder(this).setTitle("Time Insights")
            .setMessage("Total events: " + allEvents.size() + "\\nTotal time scheduled: " + hours + "h " + mins + "m\\n\\nThis month: " + getEventsThisMonth().size() + " events")
            .setPositiveButton("OK", null).show();
    }

    private List<CalendarEvent> getEventsThisMonth() {
        List<CalendarEvent> result = new ArrayList<>();
        Calendar now = Calendar.getInstance();
        for (CalendarEvent e : allEvents) {
            Calendar ec = Calendar.getInstance(); ec.setTimeInMillis(e.getStartTime());
            if (ec.get(Calendar.MONTH) == now.get(Calendar.MONTH) && ec.get(Calendar.YEAR) == now.get(Calendar.YEAR)) result.add(e);
        }
        return result;
    }

    private void showFocusTime() {
        EditText etTitle = new EditText(this); etTitle.setHint("Focus session title");
        etTitle.setText("Focus Time");
        String[] durations = {"30 minutes", "1 hour", "2 hours", "4 hours"};
        final int[] selectedDur = {1};
        new AlertDialog.Builder(this).setTitle("Block Focus Time")
            .setView(etTitle)
            .setItems(durations, (d, w) -> selectedDur[0] = w)
            .setPositiveButton("Block", (d, w) -> {
                CalendarEvent event = new CalendarEvent();
                event.setId(System.currentTimeMillis());
                event.setTitle(etTitle.getText().toString());
                event.setDescription("Focus Time - notifications silenced");
                event.setStartTime(selectedDate.getTimeInMillis());
                int[] durationMs = {1800000, 3600000, 7200000, 14400000};
                event.setEndTime(selectedDate.getTimeInMillis() + durationMs[selectedDur[0]]);
                event.setColor(0xFF34A853);
                event.setRecurrence("None");
                allEvents.add(event); saveEvents(); updateCalendar();
                Toast.makeText(this, "Focus time blocked!", Toast.LENGTH_SHORT).show();
            }).setNegativeButton("Cancel", null).show();
    }

    private void showGoToDate() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (dp, y, m, d) -> {
            currentCalendar.set(y, m, d);
            selectedDate.set(y, m, d);
            updateCalendar();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }
}
""")

# CalendarEvent model
write("app/src/main/java/com/example/tool/models/CalendarEvent.java", """package com.example.tool.models;
public class CalendarEvent {
    private long id;
    private String title;
    private String description;
    private String location;
    private long startTime;
    private long endTime;
    private int color;
    private String recurrence;
    private boolean allDay;
    private String calendarName;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }
    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public String getRecurrence() { return recurrence; }
    public void setRecurrence(String recurrence) { this.recurrence = recurrence; }
    public boolean isAllDay() { return allDay; }
    public void setAllDay(boolean allDay) { this.allDay = allDay; }
    public String getCalendarName() { return calendarName; }
    public void setCalendarName(String calendarName) { this.calendarName = calendarName; }
}
""")

# EventAdapter
write("app/src/main/java/com/example/tool/tools/calendar/EventAdapter.java", """package com.example.tool.tools.calendar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CalendarEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private List<CalendarEvent> events;
    private final java.util.function.Consumer<CalendarEvent> onLongClick;

    public EventAdapter(List<CalendarEvent> events, java.util.function.Consumer<CalendarEvent> onLongClick) {
        this.events = events; this.onLongClick = onLongClick;
    }

    public void setEvents(List<CalendarEvent> events) { this.events = events; notifyDataSetChanged(); }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        CalendarEvent e = events.get(pos);
        h.txtTitle.setText(e.getTitle());
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        String time = sdf.format(new Date(e.getStartTime())) + " - " + sdf.format(new Date(e.getEndTime()));
        if (!e.getRecurrence().equals("None")) time += " (" + e.getRecurrence() + ")";
        h.txtTime.setText(time);
        if (h.txtDesc != null && e.getDescription() != null && !e.getDescription().isEmpty()) {
            h.txtDesc.setText(e.getDescription()); h.txtDesc.setVisibility(View.VISIBLE);
        } else if (h.txtDesc != null) h.txtDesc.setVisibility(View.GONE);
        if (h.colorBar != null) h.colorBar.setBackgroundColor(e.getColor());
        h.itemView.setOnLongClickListener(v -> { onLongClick.accept(e); return true; });
        if (h.btnDelete != null) h.btnDelete.setOnClickListener(v -> onLongClick.accept(e));
    }

    @Override public int getItemCount() { return events != null ? events.size() : 0; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtTime, txtDesc;
        View colorBar;
        ImageView btnDelete;
        ViewHolder(View v) {
            super(v);
            txtTitle = v.findViewById(R.id.txtEventTitle);
            txtTime = v.findViewById(R.id.txtEventTime);
            txtDesc = v.findViewById(R.id.txtEventDesc);
            colorBar = v.findViewById(R.id.colorBar);
            btnDelete = v.findViewById(R.id.btnDeleteEvent);
        }
    }
}
""")

# CalendarGridAdapter
write("app/src/main/java/com/example/tool/tools/calendar/CalendarGridAdapter.java", """package com.example.tool.tools.calendar;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CalendarEvent;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.function.Consumer;

public class CalendarGridAdapter extends RecyclerView.Adapter<CalendarGridAdapter.DayViewHolder> {
    private final Context context;
    private Calendar currentMonth;
    private final List<CalendarEvent> events;
    private final Consumer<Calendar> onDayClick;
    private List<Calendar> days = new ArrayList<>();
    private Calendar selectedDay = Calendar.getInstance();
    private Calendar today = Calendar.getInstance();

    public CalendarGridAdapter(Context context, Calendar month, List<CalendarEvent> events, Consumer<Calendar> onDayClick) {
        this.context = context; this.currentMonth = month; this.events = events; this.onDayClick = onDayClick;
        buildDays();
    }

    public void updateCalendar(Calendar month) { this.currentMonth = month; buildDays(); notifyDataSetChanged(); }

    private void buildDays() {
        days.clear();
        Calendar cal = (Calendar) currentMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        cal.add(Calendar.DAY_OF_MONTH, -firstDow);
        for (int i = 0; i < 42; i++) {
            days.add((Calendar) cal.clone());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private boolean hasEvents(Calendar day) {
        for (CalendarEvent e : events) {
            Calendar ec = Calendar.getInstance(); ec.setTimeInMillis(e.getStartTime());
            if (ec.get(Calendar.YEAR) == day.get(Calendar.YEAR) && ec.get(Calendar.DAY_OF_YEAR) == day.get(Calendar.DAY_OF_YEAR)) return true;
        }
        return false;
    }

    @NonNull @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        v.getLayoutParams().width = (int)(parent.getWidth() / 7.0f);
        return new DayViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder h, int pos) {
        Calendar day = days.get(pos);
        h.txtDay.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        boolean isCurrentMonth = day.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH);
        boolean isToday = day.get(Calendar.YEAR) == today.get(Calendar.YEAR) && day.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
        boolean isSelected = day.get(Calendar.YEAR) == selectedDay.get(Calendar.YEAR) && day.get(Calendar.DAY_OF_YEAR) == selectedDay.get(Calendar.DAY_OF_YEAR);

        h.txtDay.setTextColor(isCurrentMonth ? Color.parseColor("#212121") : Color.parseColor("#BDBDBD"));
        if (isToday) { h.txtDay.setBackgroundResource(R.drawable.ic_record); h.txtDay.setTextColor(Color.WHITE); }
        else if (isSelected) { h.txtDay.setBackgroundColor(Color.parseColor("#E8F0FE")); h.txtDay.setTextColor(Color.parseColor("#1565C0")); }
        else h.txtDay.setBackground(null);

        if (h.eventDot != null) h.eventDot.setVisibility(hasEvents(day) ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> { selectedDay = (Calendar) day.clone(); onDayClick.accept(day); notifyDataSetChanged(); });
    }

    @Override public int getItemCount() { return days.size(); }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView txtDay; View eventDot;
        DayViewHolder(View v) { super(v); txtDay = v.findViewById(R.id.txtDay); eventDot = v.findViewById(R.id.eventDot); }
    }
}
""")

# ============ CLOCK ============
write("app/src/main/res/layout/activity_clock_tool.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D0D0D">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#1A1A1A"
        app:titleTextColor="#FFFFFF"
        app:title="Clock"/>

    <com.google.android.material.tabs.TabLayout
        android:id="@+id/tabLayout"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:background="#1A1A1A"
        app:tabTextColor="#888888"
        app:tabSelectedTextColor="#FFFFFF"
        app:tabIndicatorColor="@color/primary"
        app:tabMode="fixed">
        <com.google.android.material.tabs.TabItem android:text="ALARM"/>
        <com.google.android.material.tabs.TabItem android:text="CLOCK"/>
        <com.google.android.material.tabs.TabItem android:text="TIMER"/>
        <com.google.android.material.tabs.TabItem android:text="STOPWATCH"/>
    </com.google.android.material.tabs.TabLayout>

    <FrameLayout
        android:id="@+id/contentContainer"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"/>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fab"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:src="@drawable/ic_add_alarm"
        app:backgroundTint="@color/primary"
        app:tint="#FFFFFF"/>

</LinearLayout>
""")

write("app/src/main/res/layout/fragment_alarm.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D0D0D">
    <TextView
        android:id="@+id/txtNextAlarm"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp"
        android:textColor="#888888"
        android:textSize="13sp"
        android:text="No upcoming alarms"/>
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerAlarms"
        android:layout_width="match_parent"
        android:layout_height="match_parent"/>
</LinearLayout>
""")

write("app/src/main/res/layout/fragment_stopwatch.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center"
    android:background="#0D0D0D"
    android:padding="24dp">
    <TextView
        android:id="@+id/txtStopwatch"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="00:00:00.00"
        android:textColor="#FFFFFF"
        android:textSize="56sp"
        android:textStyle="bold"
        android:fontFamily="monospace"/>
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center"
        android:layout_marginTop="32dp">
        <Button android:id="@+id/btnLap" android:layout_width="100dp" android:layout_height="48dp" android:text="LAP" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
        <Button android:id="@+id/btnStartStop" android:layout_width="120dp" android:layout_height="56dp" android:text="START" android:backgroundTint="@color/primary" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
        <Button android:id="@+id/btnReset" android:layout_width="100dp" android:layout_height="48dp" android:text="RESET" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
    </LinearLayout>
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerLaps"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:layout_marginTop="16dp"/>
</LinearLayout>
""")

write("app/src/main/res/layout/fragment_timer.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center"
    android:background="#0D0D0D"
    android:padding="24dp">
    <TextView
        android:id="@+id/txtTimer"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="00:00:00"
        android:textColor="#FFFFFF"
        android:textSize="72sp"
        android:textStyle="bold"
        android:fontFamily="monospace"/>
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center"
        android:layout_marginTop="16dp">
        <Button android:id="@+id/btnH" android:layout_width="80dp" android:layout_height="48dp" android:text="+1h" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
        <Button android:id="@+id/btnM" android:layout_width="80dp" android:layout_height="48dp" android:text="+1m" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
        <Button android:id="@+id/btnS" android:layout_width="80dp" android:layout_height="48dp" android:text="+1s" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
    </LinearLayout>
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center"
        android:layout_marginTop="16dp">
        <Button android:id="@+id/btnTimerStart" android:layout_width="120dp" android:layout_height="56dp" android:text="START" android:backgroundTint="@color/primary" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
        <Button android:id="@+id/btnTimerReset" android:layout_width="100dp" android:layout_height="48dp" android:text="RESET" android:backgroundTint="#333333" android:textColor="#FFFFFF" android:layout_margin="8dp"/>
    </LinearLayout>
</LinearLayout>
""")

write("app/src/main/res/layout/fragment_world_clock.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D0D0D">
    <TextView
        android:id="@+id/txtLocalTime"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp"
        android:textColor="#FFFFFF"
        android:textSize="24sp"
        android:textStyle="bold"
        android:gravity="center"/>
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerWorldClocks"
        android:layout_width="match_parent"
        android:layout_height="match_parent"/>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/clock/ClockToolActivity.java", """package com.example.tool.tools.clock;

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

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a\nEEEE, MMM d", Locale.getDefault());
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
""")

# Add missing activities to manifest
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

to_add = []
activities = {
    "com.example.tool.tools.calendar.CalendarToolActivity": "CalendarToolActivity",
    "com.example.tool.tools.clock.ClockToolActivity": "ClockToolActivity",
}
for cls, name in activities.items():
    if cls not in manifest:
        to_add.append(f'        <activity android:name="{cls}"/>')

if to_add:
    manifest = manifest.replace("</application>", "\n".join(to_add) + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(manifest)
    print("Added activities to manifest")

print("Done!")
