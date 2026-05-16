package com.example.tool.tools.notes;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.adapters.NoteListAdapter;
import com.example.tool.database.AppDatabase;
import com.example.tool.models.Note;
import com.example.tool.tools.notes.NoteDatabaseHelper;
import com.example.tool.viewmodels.NotesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class NotesActivity extends AppCompatActivity implements NoteListAdapter.OnNoteClickListener {
    
    private RecyclerView recyclerViewNotes;
    private NoteListAdapter adapter;
    private FloatingActionButton fabAddNote;
    private NotesViewModel viewModel;
    private NoteDatabaseHelper dbHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);
        // Setup toolbar with back button
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
                getSupportActionBar().setTitle("Notes");
            }
        }
        
        recyclerViewNotes = findViewById(R.id.recyclerViewNotes);
        fabAddNote = findViewById(R.id.fabAddNote);
        
        // Setup RecyclerView
        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteListAdapter(this, this);
        recyclerViewNotes.setAdapter(adapter);
        
        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);
        
        // Initialize database helper
        dbHelper = new NoteDatabaseHelper(AppDatabase.getInstance(this));
        
        // Observe notes
        viewModel.getAllNotes().observe(this, notes -> {
            adapter.setNotes(notes);
        });
        
        // Setup FAB
        fabAddNote.setOnClickListener(v -> {
            Intent intent = new Intent(this, NoteEditorActivity.class);
            startActivity(intent);
        });
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.notes_menu, menu);
        
        // Setup search
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchNotes(query);
                return true;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                searchNotes(newText);
                return true;
            }
        });
        
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        int id = item.getItemId();
        
        if (id == R.id.action_new_note) {
            Intent intent = new Intent(this, NoteEditorActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_view_list) {
            // Switch to list view
            return true;
        } else if (id == R.id.action_view_grid) {
            // Switch to grid view
            return true;
        } else if (id == R.id.action_sort_date) {
            viewModel.sortByDate();
            return true;
        } else if (id == R.id.action_sort_title) {
            viewModel.sortByTitle();
            return true;
        } else if (id == R.id.action_show_archived) {
            viewModel.showArchived();
            return true;
        } else if (id == R.id.action_settings) {
            // Open settings
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void searchNotes(String query) {
        if (query.isEmpty()) {
            viewModel.getAllNotes();
        } else {
            viewModel.searchNotes(query);
        }
    }
    
    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra("note_id", note.getId());
        startActivity(intent);
    }
    
    @Override
    public void onNoteLongClick(Note note) {
        // Show context menu for note
        showNoteContextMenu(note);
    }
    
    private void showNoteContextMenu(Note note) {
        String[] opts = {"Edit", "Delete", "Pin/Unpin", "Share", "Copy"};
        new android.app.AlertDialog.Builder(this).setTitle(note.getTitle()).setItems(opts, (d, w) -> {
            if (w == 0) {
                android.content.Intent it = new android.content.Intent(this, NoteEditorActivity.class);
                it.putExtra("note_id", note.getId()); startActivity(it);
            } else if (w == 1) {
                new android.app.AlertDialog.Builder(this).setTitle("Delete Note")
                    .setMessage("Delete this note? This cannot be undone.")
                    .setPositiveButton("Delete", (d2, w2) -> {
                        viewModel.deleteNote(note);
                        android.widget.Toast.makeText(this, "Note deleted", android.widget.Toast.LENGTH_SHORT).show();
                    }).setNegativeButton("Cancel", null).show();
            } else if (w == 2) {
                note.setPinned(!note.isPinned()); viewModel.updateNote(note);
                android.widget.Toast.makeText(this, note.isPinned() ? "Pinned" : "Unpinned", android.widget.Toast.LENGTH_SHORT).show();
            } else if (w == 3) {
                android.content.Intent sh = new android.content.Intent(android.content.Intent.ACTION_SEND);
                sh.setType("text/plain"); sh.putExtra(android.content.Intent.EXTRA_TEXT, note.getTitle() + "\n\n" + note.getContent());
                startActivity(android.content.Intent.createChooser(sh, "Share"));
            } else if (w == 4) {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cm.setPrimaryClip(android.content.ClipData.newPlainText("note", note.getTitle() + "\n" + note.getContent()));
                android.widget.Toast.makeText(this, "Copied", android.widget.Toast.LENGTH_SHORT).show();
            }
        }).show();
    }
}
