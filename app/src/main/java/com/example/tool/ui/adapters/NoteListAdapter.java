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
import com.example.tool.models.Note;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NoteListAdapter extends RecyclerView.Adapter<NoteListAdapter.ViewHolder> {
    
    private Context context;
    private List<Note> notes;
    private OnNoteClickListener listener;
    
    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onNoteLongClick(Note note);
    }
    
    public NoteListAdapter(Context context, OnNoteClickListener listener) {
        this.context = context;
        this.listener = listener;
    }
    
    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_note_item, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = notes.get(position);
        
        holder.txtTitle.setText(note.getTitle());
        
        // Show preview of content
        if (note.getContent() != null && note.getContent().length() > 100) {
            holder.txtPreview.setText(note.getContent().substring(0, 100) + "...");
        } else {
            holder.txtPreview.setText(note.getContent());
        }
        
        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        holder.txtDate.setText(sdf.format(note.getModifiedDate()));
        
        // Show pin icon if pinned
        holder.imgPin.setVisibility(note.isPinned() ? View.VISIBLE : View.GONE);
        
        // Show category if exists
        if (note.getCategory() != null && !note.getCategory().isEmpty()) {
            holder.txtCategory.setText(note.getCategory());
            holder.txtCategory.setVisibility(View.VISIBLE);
        } else {
            holder.txtCategory.setVisibility(View.GONE);
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNoteClick(note);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onNoteLongClick(note);
                return true;
            }
            return false;
        });
    }
    
    @Override
    public int getItemCount() {
        return notes != null ? notes.size() : 0;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtPreview, txtDate, txtCategory;
        ImageView imgPin;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtPreview = itemView.findViewById(R.id.txtPreview);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            imgPin = itemView.findViewById(R.id.imgPin);
        }
    }
}








