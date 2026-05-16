package com.example.tool.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.tool.models.Event;

import java.util.Date;
import java.util.List;

@Dao
public interface CalendarEventsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Event event);
    
    @Update
    void update(Event event);
    
    @Delete
    void delete(Event event);
    
    @Query("DELETE FROM events WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT * FROM events ORDER BY startDate ASC")
    LiveData<List<Event>> getAllEvents();
    
    @Query("SELECT * FROM events WHERE startDate >= :start AND endDate <= :end ORDER BY startDate ASC")
    LiveData<List<Event>> getEventsInRange(Date start, Date end);
    
    @Query("SELECT * FROM events WHERE startDate >= :startDate ORDER BY startDate ASC")
    LiveData<List<Event>> getUpcomingEvents(Date startDate);
    
    @Query("SELECT * FROM events WHERE isCompleted = 0 AND endDate < :now ORDER BY startDate ASC")
    LiveData<List<Event>> getOverdueEvents(Date now);
    
    @Query("SELECT * FROM events WHERE calendarId = :calendarId ORDER BY startDate ASC")
    LiveData<List<Event>> getEventsByCalendar(String calendarId);
    
    @Query("SELECT * FROM events WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY startDate ASC")
    LiveData<List<Event>> searchEvents(String query);
    
    @Query("SELECT DISTINCT calendarId FROM events WHERE calendarId IS NOT NULL")
    LiveData<List<String>> getCalendarIds();
    
    @Query("UPDATE events SET isCompleted = :completed WHERE id = :id")
    void setCompleted(int id, boolean completed);
    
    @Query("SELECT COUNT(*) FROM events WHERE isCompleted = 0 AND startDate <= :date AND endDate >= :date")
    LiveData<Integer> getEventCountForDay(Date date);
}









