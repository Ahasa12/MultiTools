package com.example.tool.tools.notes;

import com.example.tool.database.AppDatabase;
import com.example.tool.database.NotesDao;
import com.example.tool.models.Note;

public class NoteDatabaseHelper {
    
    private NotesDao notesDao;
    
    public NoteDatabaseHelper(AppDatabase database) {
        this.notesDao = database.notesDao();
    }
    
    public void insertNote(Note note) {
        notesDao.insert(note);
    }
    
    public void updateNote(Note note) {
        notesDao.update(note);
    }
    
    public void deleteNote(Note note) {
        notesDao.delete(note);
    }
    
    public Note getNoteById(int id) {
        // Note: This should run on background thread
        return notesDao.getNoteByIdSync(id);
    }
    
    // Add this method to NotesDao interface:
    // @Query("SELECT * FROM notes WHERE id = :id")
    // Note getNoteByIdSync(int id);
}









