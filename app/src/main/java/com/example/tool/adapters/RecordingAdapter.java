package com.example.tool.adapters;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.RecordingItem;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class RecordingAdapter extends RecyclerView.Adapter<RecordingAdapter.ViewHolder> {
    
    private Context context;
    private List<RecordingItem> recordings;
    private MediaPlayer mediaPlayer;
    private int currentlyPlaying = -1;
    
    public RecordingAdapter(Context context, List<RecordingItem> recordings) {
        this.context = context;
        this.recordings = recordings;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_recording_item, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecordingItem item = recordings.get(position);
        
        holder.txtName.setText(item.getName());
        holder.txtDuration.setText(item.getDuration() != null ? item.getDuration() : "00:00:00");
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.txtDate.setText(sdf.format(item.getDate()));
        
        holder.btnPlay.setOnClickListener(v -> togglePlayback(holder, position));
        holder.btnShare.setOnClickListener(v -> shareRecording(item));
        holder.btnDelete.setOnClickListener(v -> deleteRecording(item, position));
        
        // Update play button based on playing state
        if (currentlyPlaying == position) {
            holder.btnPlay.setImageResource(R.drawable.ic_pause);
        } else {
            holder.btnPlay.setImageResource(R.drawable.ic_play);
        }
    }
    
    @Override
    public int getItemCount() {
        return recordings.size();
    }
    
    private void togglePlayback(ViewHolder holder, int position) {
        RecordingItem item = recordings.get(position);
        
        if (currentlyPlaying == position) {
            // Pause current
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                holder.btnPlay.setImageResource(R.drawable.ic_play);
                currentlyPlaying = -1;
            }
        } else {
            // Stop previous
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                notifyItemChanged(currentlyPlaying);
                mediaPlayer = null;
            }
            
            // Play new
            try {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(item.getPath());
                mediaPlayer.prepare();
                mediaPlayer.start();
                
                currentlyPlaying = position;
                holder.btnPlay.setImageResource(R.drawable.ic_pause);
                
                mediaPlayer.setOnCompletionListener(mp -> {
                    holder.btnPlay.setImageResource(R.drawable.ic_play);
                    currentlyPlaying = -1;
                    mediaPlayer.release();
                    mediaPlayer = null;
                });
                
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(context, "Error playing recording", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void shareRecording(RecordingItem item) {
        File file = new File(item.getPath());
        if (file.exists()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("audio/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file));
            context.startActivity(Intent.createChooser(shareIntent, "Share Recording"));
        }
    }
    
    private void deleteRecording(RecordingItem item, int position) {
        File file = new File(item.getPath());
        if (file.exists()) {
            file.delete();
        }
        recordings.remove(position);
        notifyItemRemoved(position);
        
        if (currentlyPlaying == position && mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            currentlyPlaying = -1;
        }
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDuration, txtDate;
        ImageButton btnPlay, btnShare, btnDelete;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            txtDate = itemView.findViewById(R.id.txtDate);
            btnPlay = itemView.findViewById(R.id.btnPlay);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}








