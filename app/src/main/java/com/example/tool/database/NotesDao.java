package com.example.tool.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.tool.models.Note;

import java.util.List;

@Dao
public interface NotesDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Note note);
    
    @Update
    void update(Note note);
    
    @Delete
    void delete(Note note);
    
    @Query("DELETE FROM notes WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, modifiedDate DESC")
    LiveData<List<Note>> getAllNotes();
    
    @Query("SELECT * FROM notes WHERE isArchived = 0 ORDER BY isPinned DESC, modifiedDate DESC")
    LiveData<List<Note>> getActiveNotes();
    
    @Query("SELECT * FROM notes WHERE isArchived = 1 ORDER BY modifiedDate DESC")
    LiveData<List<Note>> getArchivedNotes();
    
    @Query("SELECT * FROM notes WHERE isPinned = 1 ORDER BY modifiedDate DESC")
    LiveData<List<Note>> getPinnedNotes();
    
    @Query("SELECT * FROM notes WHERE category = :category ORDER BY modifiedDate DESC")
    LiveData<List<Note>> getNotesByCategory(String category);
    
    @Query("SELECT * FROM notes WHERE tags LIKE '%' || :tag || '%' ORDER BY modifiedDate DESC")
    LiveData<List<Note>> getNotesByTag(String tag);
    
    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY modifiedDate DESC")
    LiveData<List<Note>> searchNotes(String query);
    
    @Query("SELECT DISTINCT category FROM notes WHERE category IS NOT NULL AND category != ''")
    LiveData<List<String>> getCategories();
    
    @Query("SELECT * FROM notes WHERE reminderDate IS NOT NULL AND reminderDate != '' AND reminderDate > :currentTime ORDER BY reminderDate ASC")
    LiveData<List<Note>> getNotesWithReminders(String currentTime);
    
    @Query("SELECT COUNT(*) FROM notes WHERE isArchived = 0")
    LiveData<Integer> getActiveCount();
    
    @Query("SELECT COUNT(*) FROM notes WHERE isArchived = 1")
    LiveData<Integer> getArchivedCount();

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    Note getNoteByIdSync(int id);

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY modifiedDate DESC")
    List<Note> searchNotesSync(String query);

    @Query("SELECT * FROM notes ORDER BY modifiedDate DESC")
    List<Note> getNotesSortedByDateSync();

    @Query("SELECT * FROM notes ORDER BY title ASC")
    List<Note> getNotesSortedByTitleSync();

    @Query("SELECT * FROM notes WHERE isArchived = 1 ORDER BY modifiedDate DESC")
    List<Note> getArchivedNotesSync();
}
