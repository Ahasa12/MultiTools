package com.example.tool.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import com.example.multitool.R;
import com.example.tool.models.Event;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateEventDialog extends Dialog {
    
    private EditText editTitle, editDescription, editLocation;
    private Button btnStartDate, btnStartTime, btnEndDate, btnEndTime;
    private CheckBox chkAllDay;
    private Spinner spinnerRepeat;
    private Button btnSave, btnCancel;
    
    private OnEventCreatedListener listener;
    private Calendar startCalendar;
    private Calendar endCalendar;
    
    public interface OnEventCreatedListener {
        void onEventCreated(Event event);
    }
    
    public CreateEventDialog(@NonNull Context context, OnEventCreatedListener listener) {
        super(context);
        this.listener = listener;
        this.startCalendar = Calendar.getInstance();
        this.endCalendar = Calendar.getInstance();
        endCalendar.add(Calendar.HOUR, 1); // Default to 1 hour later
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_create_event);
        
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        editLocation = findViewById(R.id.editLocation);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnEndTime = findViewById(R.id.btnEndTime);
        chkAllDay = findViewById(R.id.chkAllDay);
        spinnerRepeat = findViewById(R.id.spinnerRepeat);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        
        updateDateTimeButtons();
        
        btnStartDate.setOnClickListener(v -> showDatePicker(true));
        btnStartTime.setOnClickListener(v -> showTimePicker(true));
        btnEndDate.setOnClickListener(v -> showDatePicker(false));
        btnEndTime.setOnClickListener(v -> showTimePicker(false));
        
        chkAllDay.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnStartTime.setEnabled(!isChecked);
            btnEndTime.setEnabled(!isChecked);
        });
        
        btnSave.setOnClickListener(v -> saveEvent());
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void showDatePicker(boolean isStart) {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(isStart ? "Select Start Date" : "Select End Date")
            .setSelection(isStart ? startCalendar.getTimeInMillis() : endCalendar.getTimeInMillis())
            .build();
        
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar calendar = isStart ? startCalendar : endCalendar;
            calendar.setTimeInMillis(selection);
            updateDateTimeButtons();
        });
        
        datePicker.show(((androidx.appcompat.app.AppCompatActivity)getOwnerActivity()).getSupportFragmentManager(), "DATE_PICKER");
    }
    
    private void showTimePicker(boolean isStart) {
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(isStart ? startCalendar.get(Calendar.HOUR_OF_DAY) : endCalendar.get(Calendar.HOUR_OF_DAY))
            .setMinute(isStart ? startCalendar.get(Calendar.MINUTE) : endCalendar.get(Calendar.MINUTE))
            .setTitleText(isStart ? "Select Start Time" : "Select End Time")
            .build();
        
        timePicker.addOnPositiveButtonClickListener(v -> {
            Calendar calendar = isStart ? startCalendar : endCalendar;
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
            calendar.set(Calendar.MINUTE, timePicker.getMinute());
            updateDateTimeButtons();
        });
        
        timePicker.show(((androidx.appcompat.app.AppCompatActivity)getOwnerActivity()).getSupportFragmentManager(), "TIME_PICKER");
    }
    
    private void updateDateTimeButtons() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        
        btnStartDate.setText(dateFormat.format(startCalendar.getTime()));
        btnStartTime.setText(timeFormat.format(startCalendar.getTime()));
        btnEndDate.setText(dateFormat.format(endCalendar.getTime()));
        btnEndTime.setText(timeFormat.format(endCalendar.getTime()));
    }
    
    private void saveEvent() {
        String title = editTitle.getText().toString().trim();
        if (title.isEmpty()) {
            editTitle.setError("Title is required");
            return;
        }
        
        Event event = new Event();
        event.setTitle(title);
        event.setDescription(editDescription.getText().toString());
        event.setLocation(editLocation.getText().toString());
        event.setStartDate(startCalendar.getTime());
        event.setEndDate(endCalendar.getTime());
        event.setAllDay(chkAllDay.isChecked());
        event.setRecurrenceRule(getRecurrenceRule());
        
        if (listener != null) {
            listener.onEventCreated(event);
        }
        
        dismiss();
    }
    
    private String getRecurrenceRule() {
        String[] repeatOptions = {"None", "Daily", "Weekly", "Monthly", "Yearly"};
        int selected = spinnerRepeat.getSelectedItemPosition();
        
        if (selected == 0) return null;
        
        switch (selected) {
            case 1: return "FREQ=DAILY";
            case 2: return "FREQ=WEEKLY";
            case 3: return "FREQ=MONTHLY";
            case 4: return "FREQ=YEARLY";
            default: return null;
        }
    }
}








