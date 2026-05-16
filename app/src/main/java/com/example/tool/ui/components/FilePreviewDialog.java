package com.example.tool.ui.components;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import com.example.multitool.R;
import com.example.tool.models.FileItem;
import com.example.tool.utils.FileFormatUtils;
import java.io.File;

public class FilePreviewDialog extends Dialog {
    
    private FileItem fileItem;
    private OnPreviewActionListener listener;
    
    private ImageView imgPreview;
    private VideoView videoPreview;
    private TextView txtPreview;
    private Button btnOpen, btnShare, btnDelete, btnCancel;
    
    public interface OnPreviewActionListener {
        void onOpen(FileItem file);
        void onShare(FileItem file);
        void onDelete(FileItem file);
    }
    
    public FilePreviewDialog(@NonNull Context context, FileItem fileItem, OnPreviewActionListener listener) {
        super(context);
        this.fileItem = fileItem;
        this.listener = listener;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_file_preview);
        
        imgPreview = findViewById(R.id.imgPreview);
        videoPreview = findViewById(R.id.videoPreview);
        txtPreview = findViewById(R.id.txtPreview);
        btnOpen = findViewById(R.id.btnOpen);
        btnShare = findViewById(R.id.btnShare);
        btnDelete = findViewById(R.id.btnDelete);
        btnCancel = findViewById(R.id.btnCancel);
        
        setupPreview();
        
        btnOpen.setOnClickListener(v -> {
            if (listener != null) listener.onOpen(fileItem);
            dismiss();
        });
        
        btnShare.setOnClickListener(v -> {
            if (listener != null) listener.onShare(fileItem);
            dismiss();
        });
        
        btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(fileItem);
            dismiss();
        });
        
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void setupPreview() {
        String extension = FileFormatUtils.getFileExtension(fileItem.getName());
        File file = new File(fileItem.getPath());
        
        if (!file.exists()) {
            txtPreview.setVisibility(View.VISIBLE);
            txtPreview.setText("File not found");
            return;
        }
        
        if (FileFormatUtils.isImageFile(fileItem.getName())) {
            imgPreview.setVisibility(View.VISIBLE);
            Bitmap bitmap = BitmapFactory.decodeFile(fileItem.getPath());
            imgPreview.setImageBitmap(bitmap);
            
        } else if (FileFormatUtils.isVideoFile(fileItem.getName())) {
            videoPreview.setVisibility(View.VISIBLE);
            videoPreview.setVideoURI(Uri.fromFile(file));
            videoPreview.setMediaController(new MediaController(getContext()));
            videoPreview.start();
            
        } else if (FileFormatUtils.isDocumentFile(fileItem.getName())) {
            txtPreview.setVisibility(View.VISIBLE);
            txtPreview.setText("Preview not available for this file type\n\n" +
                              "File: " + fileItem.getName() + "\n" +
                              "Size: " + fileItem.getFormattedSize());
            
        } else if (FileFormatUtils.isAudioFile(fileItem.getName())) {
            txtPreview.setVisibility(View.VISIBLE);
            txtPreview.setText("Audio File\n\n" +
                              "File: " + fileItem.getName() + "\n" +
                              "Size: " + fileItem.getFormattedSize());
            
            // Could add audio playback here
        }
    }
}








