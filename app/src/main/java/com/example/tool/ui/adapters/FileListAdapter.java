package com.example.tool.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.multitool.R;
import com.example.tool.models.FileItem;
import com.example.tool.utils.FileFormatUtils;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.ViewHolder> {
    
    public static final int VIEW_MODE_LIST = 0;
    public static final int VIEW_MODE_GRID = 1;
    
    private Context context;
    private List<FileItem> fileList;
    private OnFileClickListener listener;
    private int viewMode = VIEW_MODE_LIST;
    
    public interface OnFileClickListener {
        void onFileClick(FileItem fileItem);
        void onFileLongClick(FileItem fileItem);
    }
    
    public FileListAdapter(Context context, List<FileItem> fileList, OnFileClickListener listener) {
        this.context = context;
        this.fileList = fileList;
        this.listener = listener;
    }
    
    public void setViewMode(int viewMode) {
        this.viewMode = viewMode;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewMode == VIEW_MODE_LIST) ? R.layout.layout_file_list_item : R.layout.layout_file_grid_item;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FileItem fileItem = fileList.get(position);
        
        // Set icon
        String iconName = fileItem.getIconName();
        int iconResId = getIconResource(iconName);
        holder.imgIcon.setImageResource(iconResId);
        
        // Set name
        holder.txtName.setText(fileItem.getName());
        // Show file size/type in details
        if (holder.txtDetails != null) {
            if (fileItem.isDirectory()) {
                holder.txtDetails.setText("Folder");
            } else {
                holder.txtDetails.setText(fileItem.getFormattedSize() + (fileItem.getExtension() != null ? " ? " + fileItem.getExtension().toUpperCase() : ""));
            }
        }
        // Selection highlight
        if (selectionMode && selectedItems.contains(fileItem)) {
            holder.itemView.setBackgroundColor(0x334285F4);
            android.view.View checkbox = holder.itemView.findViewById(R.id.imgCheckbox);
            if (checkbox != null) checkbox.setVisibility(android.view.View.VISIBLE);
        } else {
            holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            android.view.View checkbox = holder.itemView.findViewById(R.id.imgCheckbox);
            if (checkbox != null) checkbox.setVisibility(android.view.View.GONE);
        }
        // More button
        android.view.View btnMore = holder.itemView.findViewById(R.id.btnMore);
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> {
                if (listener != null && listener instanceof com.example.tool.tools.filemanager.FileManagerActivity) {
                }
            });
        }
        
        if (viewMode == VIEW_MODE_LIST) {
            // List view - show details
            if (fileItem.isDirectory()) {
                holder.txtDetails.setText("Folder");
            } else {
                holder.txtDetails.setText(String.format("%s • %s",
                        FileFormatUtils.getHumanReadableSize(fileItem.getSize()),
                        formatDate(fileItem.getModifiedDate())));
            }
            holder.txtDetails.setVisibility(View.VISIBLE);
        } else {
            // Grid view - hide details
            holder.txtDetails.setVisibility(View.GONE);
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFileClick(fileItem);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onFileLongClick(fileItem);
                return true;
            }
            return false;
        });
    }
    
    @Override
    public int getItemCount() {
        return fileList.size();
    }
    
    private int getIconResource(String iconName) {
        switch (iconName) {
            case "folder":
                return R.drawable.ic_folder;
            case "image":
                return R.drawable.ic_image;
            case "video":
                return R.drawable.ic_video;
            case "audio":
                return R.drawable.ic_audio;
            case "pdf":
                return R.drawable.ic_pdf;
            case "word":
                return R.drawable.ic_word;
            case "excel":
                return R.drawable.ic_excel;
            case "powerpoint":
                return R.drawable.ic_powerpoint;
            case "text":
                return R.drawable.ic_text;
            case "archive":
                return R.drawable.ic_archive;
            case "apk":
                return R.drawable.ic_apk;
            default:
                return R.drawable.ic_file;
        }
    }
    
    private String formatDate(java.util.Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(date);
    }
    
    public void updateFiles(java.util.List<com.example.tool.models.FileItem> newFiles) { this.fileList = newFiles; notifyDataSetChanged(); }
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtName;
        TextView txtDetails;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtName = itemView.findViewById(R.id.txtName);
            txtDetails = itemView.findViewById(R.id.txtDetails);
        }
    }

    private boolean selectionMode = false;
    private java.util.List<com.example.tool.models.FileItem> selectedItems = new java.util.ArrayList<>();

    public void setSelectionMode(boolean mode) {
        this.selectionMode = mode;
        if (!mode) selectedItems.clear();
        notifyDataSetChanged();
    }

    public void setSelectedFiles(java.util.List<com.example.tool.models.FileItem> selected) {
        this.selectedItems = selected;
        notifyDataSetChanged();
    }

}