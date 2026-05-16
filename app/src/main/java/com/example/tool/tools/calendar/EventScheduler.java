package com.example.tool.tools.calendar;
import android.content.ContentUris;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.CalendarContract;
import android.text.TextUtils;
import com.example.tool.models.Event;
import java.util.Calendar;
import java.util.TimeZone;

public class EventScheduler {
    
    private Context context;
    
    public EventScheduler(Context context) {
        this.context = context;
    }
    
    public long addToDeviceCalendar(Event event) {
        ContentValues values = new ContentValues();
        
        // Set calendar ID (default calendar)
        values.put(CalendarContract.Events.CALENDAR_ID, getDefaultCalendarId());
        
        // Set event details
        values.put(CalendarContract.Events.TITLE, event.getTitle());
        values.put(CalendarContract.Events.DESCRIPTION, event.getDescription());
        values.put(CalendarContract.Events.EVENT_LOCATION, event.getLocation());
        
        // Set time
        Calendar startTime = Calendar.getInstance();
        startTime.setTime(event.getStartDate());
        values.put(CalendarContract.Events.DTSTART, startTime.getTimeInMillis());
        
        Calendar endTime = Calendar.getInstance();
        endTime.setTime(event.getEndDate());
        values.put(CalendarContract.Events.DTEND, endTime.getTimeInMillis());
        
        values.put(CalendarContract.Events.ALL_DAY, event.isAllDay() ? 1 : 0);
        
        // Set timezone
        values.put(CalendarContract.Events.EVENT_TIMEZONE, 
                   !TextUtils.isEmpty(event.getTimeZone()) ? event.getTimeZone() : TimeZone.getDefault().getID());
        
        // Set recurrence rule if exists
        if (!TextUtils.isEmpty(event.getRecurrenceRule())) {
            values.put(CalendarContract.Events.RRULE, event.getRecurrenceRule());
        }
        
        // Set reminders
        if (!TextUtils.isEmpty(event.getReminderTimes())) {
            // Parse and set reminders
            // TODO: Parse JSON array of reminders
        }
        
        // Insert event
        Uri uri = context.getContentResolver().insert(CalendarContract.Events.CONTENT_URI, values);
        
        if (uri != null) {
            String eventId = uri.getLastPathSegment();
            return Long.parseLong(eventId);
        }
        
        return -1;
    }
    
    public boolean updateDeviceCalendarEvent(long eventId, Event event) {
        ContentValues values = new ContentValues();
        
        // Update event details
        values.put(CalendarContract.Events.TITLE, event.getTitle());
        values.put(CalendarContract.Events.DESCRIPTION, event.getDescription());
        values.put(CalendarContract.Events.EVENT_LOCATION, event.getLocation());
        
        // Update time
        Calendar startTime = Calendar.getInstance();
        startTime.setTime(event.getStartDate());
        values.put(CalendarContract.Events.DTSTART, startTime.getTimeInMillis());
        
        Calendar endTime = Calendar.getInstance();
        endTime.setTime(event.getEndDate());
        values.put(CalendarContract.Events.DTEND, endTime.getTimeInMillis());
        
        values.put(CalendarContract.Events.ALL_DAY, event.isAllDay() ? 1 : 0);
        
        // Update recurrence rule
        if (!TextUtils.isEmpty(event.getRecurrenceRule())) {
            values.put(CalendarContract.Events.RRULE, event.getRecurrenceRule());
        }
        
        // Update event
        Uri updateUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId);
        int rows = context.getContentResolver().update(updateUri, values, null, null);
        
        return rows > 0;
    }
    
    public boolean deleteDeviceCalendarEvent(long eventId) {
        Uri deleteUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId);
        int rows = context.getContentResolver().delete(deleteUri, null, null);
        return rows > 0;
    }
    
    private long getDefaultCalendarId() {
        // TODO: Query for default calendar ID
        return 1; // Default to first calendar for now
    }
    
    public void setReminder(long eventId, int minutesBefore) {
        ContentValues values = new ContentValues();
        values.put(CalendarContract.Reminders.EVENT_ID, eventId);
        values.put(CalendarContract.Reminders.MINUTES, minutesBefore);
        values.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT);
        
        context.getContentResolver().insert(CalendarContract.Reminders.CONTENT_URI, values);
    }
}










