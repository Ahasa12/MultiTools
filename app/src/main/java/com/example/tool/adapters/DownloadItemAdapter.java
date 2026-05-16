package com.example.tool.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.DownloadItem;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DownloadItemAdapter extends RecyclerView.Adapter<DownloadItemAdapter.ViewHolder> {
    
    private Context context;
    private List<DownloadItem> downloadItems;
    private OnDownloadActionListener listener;
    
    public interface OnDownloadActionListener {
        void onPauseClick(DownloadItem item);
        void onResumeClick(DownloadItem item);
        void onCancelClick(DownloadItem item);
        void onRetryClick(DownloadItem item);
        void onOpenClick(DownloadItem item);
        void onShareClick(DownloadItem item);
        void onDeleteClick(DownloadItem item);
    }
    
    public DownloadItemAdapter(Context context, List<DownloadItem> downloadItems) {
        this.context = context;
        this.downloadItems = downloadItems;
    }
    
    public void setOnDownloadActionListener(OnDownloadActionListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_download_item, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DownloadItem item = downloadItems.get(position);
        
        holder.txtFileName.setText(item.getFileName());
        holder.txtUrl.setText(item.getUrl());
        
        // Set icon based on file type
        int iconRes = getIconForFile(item.getFileName());
        holder.imgIcon.setImageResource(iconRes);
        
        // Set progress
        holder.progressBar.setProgress(item.getProgress());
        holder.txtProgress.setText(item.getProgress() + "%");
        
        // Set size info
        String sizeInfo = formatSize(item.getBytesDownloaded()) + " / " + formatSize(item.getBytesTotal());
        holder.txtSize.setText(sizeInfo);
        
        // Set speed
        if (item.getSpeed() > 0) {
            holder.txtSpeed.setVisibility(View.VISIBLE);
            holder.txtSpeed.setText(formatSpeed(item.getSpeed()));
        } else {
            holder.txtSpeed.setVisibility(View.GONE);
        }
        
        // Set status
        holder.txtStatus.setText(getStatusText(item.getStatus()));
        holder.txtStatus.setTextColor(getStatusColor(item.getStatus()));
        
        // Set date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
        holder.txtDate.setText(sdf.format(new Date(item.getDateAdded())));
        
        // Configure action buttons based on status
        setupActionButtons(holder, item);
        
        // Set click listeners
        holder.btnAction1.setOnClickListener(v -> handleAction1(item));
        holder.btnAction2.setOnClickListener(v -> handleAction2(item));
        holder.btnAction3.setOnClickListener(v -> handleAction3(item));
    }
    
    @Override
    public int getItemCount() {
        return downloadItems.size();
    }
    
    private void setupActionButtons(ViewHolder holder, DownloadItem item) {
        switch (item.getStatus()) {
            case DownloadItem.STATUS_QUEUED:
                holder.btnAction1.setImageResource(R.drawable.ic_cancel);
                holder.btnAction2.setVisibility(View.GONE);
                holder.btnAction3.setVisibility(View.GONE);
                break;
                
            case DownloadItem.STATUS_DOWNLOADING:
                holder.btnAction1.setImageResource(R.drawable.ic_pause);
                holder.btnAction2.setImageResource(R.drawable.ic_cancel);
                holder.btnAction2.setVisibility(View.VISIBLE);
                holder.btnAction3.setVisibility(View.GONE);
                break;
                
            case DownloadItem.STATUS_PAUSED:
                holder.btnAction1.setImageResource(R.drawable.ic_play);
                holder.btnAction2.setImageResource(R.drawable.ic_cancel);
                holder.btnAction2.setVisibility(View.VISIBLE);
                holder.btnAction3.setVisibility(View.GONE);
                break;
                
            case DownloadItem.STATUS_COMPLETED:
                holder.btnAction1.setImageResource(R.drawable.ic_open);
                holder.btnAction2.setImageResource(R.drawable.ic_share);
                holder.btnAction3.setImageResource(R.drawable.ic_delete);
                holder.btnAction2.setVisibility(View.VISIBLE);
                holder.btnAction3.setVisibility(View.VISIBLE);
                break;
                
            case DownloadItem.STATUS_ERROR:
                holder.btnAction1.setImageResource(R.drawable.ic_retry);
                holder.btnAction2.setImageResource(R.drawable.ic_delete);
                holder.btnAction2.setVisibility(View.VISIBLE);
                holder.btnAction3.setVisibility(View.GONE);
                break;
        }
    }
    
    private void handleAction1(DownloadItem item) {
        if (listener == null) return;
        
        switch (item.getStatus()) {
            case DownloadItem.STATUS_QUEUED:
                listener.onCancelClick(item);
                break;
            case DownloadItem.STATUS_DOWNLOADING:
                listener.onPauseClick(item);
                break;
            case DownloadItem.STATUS_PAUSED:
                listener.onResumeClick(item);
                break;
            case DownloadItem.STATUS_COMPLETED:
                listener.onOpenClick(item);
                break;
            case DownloadItem.STATUS_ERROR:
                listener.onRetryClick(item);
                break;
        }
    }
    
    private void handleAction2(DownloadItem item) {
        if (listener == null) return;
        
        switch (item.getStatus()) {
            case DownloadItem.STATUS_DOWNLOADING:
            case DownloadItem.STATUS_PAUSED:
            case DownloadItem.STATUS_QUEUED:
                listener.onCancelClick(item);
                break;
            case DownloadItem.STATUS_COMPLETED:
                listener.onShareClick(item);
                break;
            case DownloadItem.STATUS_ERROR:
                listener.onDeleteClick(item);
                break;
        }
    }
    
    private void handleAction3(DownloadItem item) {
        if (listener == null) return;
        
        if (item.getStatus() == DownloadItem.STATUS_COMPLETED) {
            listener.onDeleteClick(item);
        }
    }
    
    private int getIconForFile(String fileName) {
        String extension = "";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            extension = fileName.substring(lastDot + 1).toLowerCase();
        }
        
        switch (extension) {
            case "mp4":
            case "avi":
            case "mkv":
            case "mov":
                return R.drawable.ic_video;
            case "mp3":
            case "wav":
            case "flac":
                return R.drawable.ic_audio;
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
                return R.drawable.ic_image;
            case "pdf":
                return R.drawable.ic_pdf;
            case "doc":
            case "docx":
                return R.drawable.ic_word;
            case "xls":
            case "xlsx":
                return R.drawable.ic_excel;
            case "zip":
            case "rar":
            case "7z":
                return R.drawable.ic_archive;
            case "apk":
                return R.drawable.ic_apk;
            default:
                return R.drawable.ic_file;
        }
    }
    
    private String getStatusText(int status) {
        switch (status) {
            case DownloadItem.STATUS_QUEUED:
                return "Queued";
            case DownloadItem.STATUS_DOWNLOADING:
                return "Downloading";
            case DownloadItem.STATUS_PAUSED:
                return "Paused";
            case DownloadItem.STATUS_COMPLETED:
                return "Completed";
            case DownloadItem.STATUS_ERROR:
                return "Error";
            default:
                return "Unknown";
        }
    }
    
    private int getStatusColor(int status) {
        switch (status) {
            case DownloadItem.STATUS_COMPLETED:
                return context.getColor(R.color.status_success);
            case DownloadItem.STATUS_ERROR:
                return context.getColor(R.color.status_error);
            case DownloadItem.STATUS_PAUSED:
                return context.getColor(R.color.status_warning);
            default:
                return context.getColor(R.color.text_secondary);
        }
    }
    
    private String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
    
    private String formatSpeed(long bytesPerSecond) {
        if (bytesPerSecond < 1024) {
            return bytesPerSecond + " B/s";
        } else if (bytesPerSecond < 1024 * 1024) {
            return String.format("%.1f KB/s", bytesPerSecond / 1024.0);
        } else {
            return String.format("%.1f MB/s", bytesPerSecond / (1024.0 * 1024.0));
        }
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtFileName, txtUrl, txtSize, txtSpeed, txtProgress, txtStatus, txtDate;
        ProgressBar progressBar;
        ImageButton btnAction1, btnAction2, btnAction3;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtFileName = itemView.findViewById(R.id.txtFileName);
            txtUrl = itemView.findViewById(R.id.txtUrl);
            txtSize = itemView.findViewById(R.id.txtSize);
            txtSpeed = itemView.findViewById(R.id.txtSpeed);
            txtProgress = itemView.findViewById(R.id.txtProgress);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDate = itemView.findViewById(R.id.txtDate);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnAction1 = itemView.findViewById(R.id.btnAction1);
            btnAction2 = itemView.findViewById(R.id.btnAction2);
            btnAction3 = itemView.findViewById(R.id.btnAction3);
        }
    }
}








