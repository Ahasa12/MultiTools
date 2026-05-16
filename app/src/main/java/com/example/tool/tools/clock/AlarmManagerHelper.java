package com.example.tool.tools.clock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.example.tool.receivers.AlarmReceiver;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AlarmManagerHelper {
    
    private Context context;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "alarms";
    private static final String KEY_ALARMS = "alarms_list";
    
    public AlarmManagerHelper(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public void setAlarm(Alarm alarm) {
        // Save to shared preferences
        List<Alarm> alarms = getAlarms();
        alarms.add(alarm);
        saveAlarms(alarms);
        
        // Set actual alarm
        setSystemAlarm(alarm);
    }
    
    private void setSystemAlarm(Alarm alarm) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, alarm.getHour());
        calendar.set(Calendar.MINUTE, alarm.getMinute());
        calendar.set(Calendar.SECOND, 0);
        
        // If alarm time has passed, set for next day
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("alarm_id", alarm.getId());
        intent.putExtra("label", alarm.getLabel());
        intent.putExtra("sound", alarm.getSoundUri());
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.getId(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        if (alarmManager != null) {
            if (alarm.isRepeating()) {
                // Set repeating alarm
                long interval = AlarmManager.INTERVAL_DAY;
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    interval,
                    pendingIntent
                );
            } else {
                // Set one-time alarm
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
                );
            }
        }
    }
    
    public void cancelAlarm(int alarmId) {
        // Remove from shared preferences
        List<Alarm> alarms = getAlarms();
        alarms.removeIf(alarm -> alarm.getId() == alarmId);
        saveAlarms(alarms);
        
        // Cancel system alarm
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
    
    public List<Alarm> getAlarms() {
        List<Alarm> alarms = new ArrayList<>();
        String alarmsJson = prefs.getString(KEY_ALARMS, "[]");
        
        try {
            JSONArray jsonArray = new JSONArray(alarmsJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Alarm alarm = new Alarm();
                alarm.setId(jsonObject.getInt("id"));
                alarm.setHour(jsonObject.getInt("hour"));
                alarm.setMinute(jsonObject.getInt("minute"));
                alarm.setLabel(jsonObject.getString("label"));
                alarm.setEnabled(jsonObject.getBoolean("enabled"));
                alarm.setRepeating(jsonObject.getBoolean("repeating"));
                alarm.setSoundUri(jsonObject.getString("sound_uri"));
                
                // Parse days
                JSONArray daysArray = jsonObject.getJSONArray("days");
                boolean[] days = new boolean[7];
                for (int j = 0; j < daysArray.length(); j++) {
                    days[j] = daysArray.getBoolean(j);
                }
                alarm.setDays(days);
                
                alarms.add(alarm);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        return alarms;
    }
    
    private void saveAlarms(List<Alarm> alarms) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Alarm alarm : alarms) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", alarm.getId());
                jsonObject.put("hour", alarm.getHour());
                jsonObject.put("minute", alarm.getMinute());
                jsonObject.put("label", alarm.getLabel());
                jsonObject.put("enabled", alarm.isEnabled());
                jsonObject.put("repeating", alarm.isRepeating());
                jsonObject.put("sound_uri", alarm.getSoundUri());
                
                // Save days
                JSONArray daysArray = new JSONArray();
                for (boolean day : alarm.getDays()) {
                    daysArray.put(day);
                }
                jsonObject.put("days", daysArray);
                
                jsonArray.put(jsonObject);
            }
            
            prefs.edit().putString(KEY_ALARMS, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    public static class Alarm {
        private int id;
        private int hour;
        private int minute;
        private String label;
        private boolean enabled;
        private boolean repeating;
        private String soundUri;
        private boolean[] days = new boolean[7]; // Sun, Mon, Tue, Wed, Thu, Fri, Sat
        
        public Alarm() {
            this.id = (int) System.currentTimeMillis();
            this.label = "Alarm";
            this.enabled = true;
            this.repeating = false;
            this.soundUri = "default";
        }
        
        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        
        public int getHour() { return hour; }
        public void setHour(int hour) { this.hour = hour; }
        
        public int getMinute() { return minute; }
        public void setMinute(int minute) { this.minute = minute; }
        
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public boolean isRepeating() { return repeating; }
        public void setRepeating(boolean repeating) { this.repeating = repeating; }
        
        public String getSoundUri() { return soundUri; }
        public void setSoundUri(String soundUri) { this.soundUri = soundUri; }
        
        public boolean[] getDays() { return days; }
        public void setDays(boolean[] days) { this.days = days; }
        
        public String getFormattedTime() {
            String period = "AM";
            int displayHour = hour;
            
            if (hour >= 12) {
                period = "PM";
                if (hour > 12) {
                    displayHour = hour - 12;
                }
            }
            if (hour == 0) {
                displayHour = 12;
            }
            
            return String.format("%02d:%02d %s", displayHour, minute, period);
        }
    }
}









