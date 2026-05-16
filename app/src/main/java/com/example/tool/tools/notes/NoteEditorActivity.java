package com.example.tool.tools.notes;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import com.example.tool.models.Note;
import com.example.tool.tools.notes.NoteDatabaseHelper;
import com.example.tool.database.AppDatabase;
import java.util.Date;

public class NoteEditorActivity extends AppCompatActivity {
    
    private EditText editTitle, editContent;
    private NoteDatabaseHelper dbHelper;
    private Note currentNote;
    private int noteId = -1;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);
        
        editTitle = findViewById(R.id.editTitle);
        editContent = findViewById(R.id.editContent);
        
        dbHelper = new NoteDatabaseHelper(AppDatabase.getInstance(this));
        
        // Check if editing existing note
        noteId = getIntent().getIntExtra("note_id", -1);
        if (noteId != -1) {
            loadNote(noteId);
        } else {
            currentNote = new Note();
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.note_editor_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_save) {
            saveNote();
            return true;
        } else if (id == R.id.action_delete) {
            deleteNote();
            return true;
        } else if (id == R.id.action_share) {
            shareNote();
            return true;
        } else if (id == R.id.action_pin) {
            togglePin();
            return true;
        } else if (id == R.id.action_format) {
            showFormatOptions();
            return true;
        } else if (id == R.id.action_attach) {
            addAttachment();
            return true;
        } else if (id == R.id.action_reminder) {
            setReminder();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void loadNote(int id) {
        new Thread(() -> {
            currentNote = dbHelper.getNoteById(id);
            runOnUiThread(() -> {
                if (currentNote != null) {
                    editTitle.setText(currentNote.getTitle());
                    editContent.setText(currentNote.getContent());
                }
            });
        }).start();
    }
    
    private void saveNote() {
        String title = editTitle.getText().toString().trim();
        String content = editContent.getText().toString().trim();
        
        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(content)) {
            finish();
            return;
        }
        
        currentNote.setTitle(title);
        currentNote.setContent(content);
        currentNote.setModifiedDate(new Date());
        
        new Thread(() -> {
            if (noteId == -1) {
                dbHelper.insertNote(currentNote);
            } else {
                dbHelper.updateNote(currentNote);
            }
            runOnUiThread(this::finish);
        }).start();
    }
    
    private void deleteNote() {
        if (noteId != -1) {
            new Thread(() -> {
                dbHelper.deleteNote(currentNote);
                runOnUiThread(this::finish);
            }).start();
        } else {
            finish();
        }
    }
    
    private void shareNote() {
        // TODO: Implement sharing
    }
    
    private void togglePin() {
        currentNote.setPinned(!currentNote.isPinned());
        // Update in database
    }
    
    private void showFormatOptions() {
        // TODO: Show formatting toolbar
    }
    
    private void addAttachment() {
        // TODO: Add image/audio attachment
    }
    
    private void setReminder() {
        // TODO: Set reminder dialog
    }
    
    @Override
    public void onBackPressed() {
        saveNote();
    }
}









