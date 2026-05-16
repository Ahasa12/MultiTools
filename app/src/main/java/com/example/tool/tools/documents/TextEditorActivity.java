package com.example.tool.tools.documents;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class TextEditorActivity extends AppCompatActivity {
    
    private EditText editText;
    private String filePath;
    private boolean isReadOnly;
    private boolean isModified = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_editor);
        
        editText = findViewById(R.id.editText);
        
        filePath = getIntent().getStringExtra("file_path");
        isReadOnly = getIntent().getBooleanExtra("read_only", false);
        
        if (filePath != null) {
            loadFile();
            setTitle(new File(filePath).getName());
        } else {
            setTitle("New Document");
        }
        
        editText.setEnabled(!isReadOnly);
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.text_editor_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_save) {
            saveFile();
            return true;
        } else if (id == R.id.action_save_as) {
            saveFileAs();
            return true;
        } else if (id == R.id.action_undo) {
            undo();
            return true;
        } else if (id == R.id.action_redo) {
            redo();
            return true;
        } else if (id == R.id.action_find) {
            findText();
            return true;
        } else if (id == R.id.action_replace) {
            replaceText();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void loadFile() {
        try {
            FileInputStream fis = new FileInputStream(filePath);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder content = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            reader.close();
            fis.close();
            
            editText.setText(content.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void saveFile() {
        if (filePath == null) {
            saveFileAs();
            return;
        }
        
        try {
            FileOutputStream fos = new FileOutputStream(filePath);
            fos.write(editText.getText().toString().getBytes());
            fos.close();
            
            isModified = false;
            Toast.makeText(this, "File saved", Toast.LENGTH_SHORT).show();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void saveFileAs() {
        // TODO: Show file picker
        Toast.makeText(this, "Save As not implemented", Toast.LENGTH_SHORT).show();
    }
    
    private void undo() {
        // TODO: Implement undo
    }
    
    private void redo() {
        // TODO: Implement redo
    }
    
    private void findText() {
        // TODO: Implement find
    }
    
    private void replaceText() {
        // TODO: Implement replace
    }
    
    @Override
    public void onBackPressed() {
        if (isModified) {
            // TODO: Show save dialog
        }
        super.onBackPressed();
    }
}









