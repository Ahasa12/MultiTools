package com.example.tool.tools.calendar;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;
import com.example.tool.models.Event;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MeetingCoordinator {
    
    private Context context;
    
    public MeetingCoordinator(Context context) {
        this.context = context;
    }
    
    public List<String> findAvailableSlots(long startTime, long endTime, int durationMinutes, List<String> attendeeEmails) {
        List<String> availableSlots = new ArrayList<>();
        
        // Get busy times for all attendees
        List<BusyTime> busyTimes = getAttendeesBusyTimes(attendeeEmails, startTime, endTime);
        
        // Find free slots
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startTime);
        
        while (calendar.getTimeInMillis() < endTime) {
            long slotStart = calendar.getTimeInMillis();
            long slotEnd = slotStart + (durationMinutes * 60 * 1000);
            
            if (isSlotAvailable(slotStart, slotEnd, busyTimes)) {
                availableSlots.add(formatTimeSlot(slotStart, slotEnd));
            }
            
            calendar.add(Calendar.MINUTE, 30); // Check every 30 minutes
        }
        
        return availableSlots;
    }
    
    private List<BusyTime> getAttendeesBusyTimes(List<String> emails, long start, long end) {
        List<BusyTime> busyTimes = new ArrayList<>();
        
        for (String email : emails) {
            // Query device calendar for busy times
            String[] projection = new String[]{
                CalendarContract.Events.DTSTART,
                CalendarContract.Events.DTEND
            };
            
            String selection = CalendarContract.Events.DTSTART + " < ? AND " +
                             CalendarContract.Events.DTEND + " > ? AND " +
                             CalendarContract.Attendees.ATTENDEE_EMAIL + " = ?";
            
            String[] selectionArgs = new String[]{
                String.valueOf(end),
                String.valueOf(start),
                email
            };
            
            ContentResolver cr = context.getContentResolver();
            Uri uri = CalendarContract.Events.CONTENT_URI;
            
            Cursor cursor = cr.query(uri, projection, selection, selectionArgs, null);
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    BusyTime busy = new BusyTime();
                    busy.start = cursor.getLong(0);
                    busy.end = cursor.getLong(1);
                    busyTimes.add(busy);
                }
                cursor.close();
            }
        }
        
        return busyTimes;
    }
    
    private boolean isSlotAvailable(long slotStart, long slotEnd, List<BusyTime> busyTimes) {
        for (BusyTime busy : busyTimes) {
            if (slotStart < busy.end && slotEnd > busy.start) {
                return false; // Overlaps with busy time
            }
        }
        return true;
    }
    
    private String formatTimeSlot(long start, long end) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(start);
        String startStr = String.format("%02d:%02d", 
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        
        cal.setTimeInMillis(end);
        String endStr = String.format("%02d:%02d", 
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        
        return startStr + " - " + endStr;
    }
    
    public boolean sendInvitations(Event event, List<String> attendees) {
        // Send email invitations
        // This would integrate with email service
        return true;
    }
    
    public boolean checkAvailability(Event event, List<String> attendees) {
        List<BusyTime> busyTimes = getAttendeesBusyTimes(attendees, 
            event.getStartDate().getTime(), event.getEndDate().getTime());
        
        return busyTimes.isEmpty();
    }
    
    private static class BusyTime {
        long start;
        long end;
    }
}









