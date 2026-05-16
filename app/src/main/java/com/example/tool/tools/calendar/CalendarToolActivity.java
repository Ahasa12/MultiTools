package com.example.tool.tools.calendar;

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
            .setMessage("Total events: " + allEvents.size() + "\nTotal time scheduled: " + hours + "h " + mins + "m\n\nThis month: " + getEventsThisMonth().size() + " events")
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
