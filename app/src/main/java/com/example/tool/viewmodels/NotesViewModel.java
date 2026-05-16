package com.example.tool.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.tool.database.AppDatabase;
import com.example.tool.database.NotesDao;
import com.example.tool.models.Note;
import java.util.List;

public class NotesViewModel extends AndroidViewModel {
    
    private NotesDao notesDao;
    private LiveData<List<Note>> allNotes;
    private MutableLiveData<List<Note>> searchResults;
    
    public NotesViewModel(Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        notesDao = database.notesDao();
        allNotes = notesDao.getAllNotes();
        searchResults = new MutableLiveData<>();
    }
    
    public LiveData<List<Note>> getAllNotes() {
        return allNotes;
    }
    
    public LiveData<List<Note>> getSearchResults() {
        return searchResults;
    }
    
    public void searchNotes(String query) {
        new Thread(() -> {
            List<Note> results = notesDao.searchNotesSync(query);
            searchResults.postValue(results);
        }).start();
    }
    
    public void sortByDate() {
        new Thread(() -> {
            List<Note> sorted = notesDao.getNotesSortedByDateSync();
            searchResults.postValue(sorted);
        }).start();
    }
    
    public void sortByTitle() {
        new Thread(() -> {
            List<Note> sorted = notesDao.getNotesSortedByTitleSync();
            searchResults.postValue(sorted);
        }).start();
    }
    
    public void showArchived() {
        new Thread(() -> {
            List<Note> archived = notesDao.getArchivedNotesSync();
            searchResults.postValue(archived);
        }).start();
    }
    
    // Add these methods to NotesDao:
    // @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY modifiedDate DESC")
    // List<Note> searchNotesSync(String query);
    
    // @Query("SELECT * FROM notes ORDER BY modifiedDate DESC")
    // List<Note> getNotesSortedByDateSync();
    
    // @Query("SELECT * FROM notes ORDER BY title COLLATE NOCASE ASC")
    // List<Note> getNotesSortedByTitleSync();
    
    // @Query("SELECT * FROM notes WHERE isArchived = 1 ORDER BY modifiedDate DESC")
    // List<Note> getArchivedNotesSync();

    public void deleteNote(com.example.tool.models.Note note) {
        new Thread(() -> notesDao.delete(note)).start();
    }

    public void updateNote(com.example.tool.models.Note note) {
        new Thread(() -> notesDao.update(note)).start();
    }

}