package com.example.tool.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import com.example.multitool.R;
import com.example.tool.models.Note;
import java.util.Date;

public class CreateNoteDialog extends Dialog {
    
    private EditText editTitle, editContent;
    private Spinner spinnerCategory;
    private Button btnSave, btnCancel;
    private ImageButton btnBold, btnItalic, btnUnderline, btnAttach;
    
    private OnNoteCreatedListener listener;
    
    public interface OnNoteCreatedListener {
        void onNoteCreated(Note note);
    }
    
    public CreateNoteDialog(@NonNull Context context, OnNoteCreatedListener listener) {
        super(context);
        this.listener = listener;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_create_note);
        
        editTitle = findViewById(R.id.editTitle);
        editContent = findViewById(R.id.editContent);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnBold = findViewById(R.id.btnBold);
        btnItalic = findViewById(R.id.btnItalic);
        btnUnderline = findViewById(R.id.btnUnderline);
        btnAttach = findViewById(R.id.btnAttach);
        
        btnBold.setOnClickListener(v -> applyFormatting("bold"));
        btnItalic.setOnClickListener(v -> applyFormatting("italic"));
        btnUnderline.setOnClickListener(v -> applyFormatting("underline"));
        btnAttach.setOnClickListener(v -> attachFile());
        
        btnSave.setOnClickListener(v -> saveNote());
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void applyFormatting(String format) {
        // Apply text formatting to selected text
        int start = editContent.getSelectionStart();
        int end = editContent.getSelectionEnd();
        
        if (start >= 0 && end > start) {
            String selectedText = editContent.getText().subSequence(start, end).toString();
            String formattedText = "";
            
            switch (format) {
                case "bold":
                    formattedText = "<b>" + selectedText + "</b>";
                    break;
                case "italic":
                    formattedText = "<i>" + selectedText + "</i>";
                    break;
                case "underline":
                    formattedText = "<u>" + selectedText + "</u>";
                    break;
            }
            
            editContent.getText().replace(start, end, formattedText);
        }
    }
    
    private void attachFile() {
        // Show file picker
    }
    
    private void saveNote() {
        String title = editTitle.getText().toString().trim();
        String content = editContent.getText().toString().trim();
        
        if (title.isEmpty()) {
            editTitle.setError("Title is required");
            return;
        }
        
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setCategory(spinnerCategory.getSelectedItem().toString());
        note.setCreatedDate(new Date());
        note.setModifiedDate(new Date());
        
        if (listener != null) {
            listener.onNoteCreated(note);
        }
        
        dismiss();
    }
}








