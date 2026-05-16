package com.example.tool.tools.calendar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CalendarEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private List<CalendarEvent> events;
    private final java.util.function.Consumer<CalendarEvent> onLongClick;

    public EventAdapter(List<CalendarEvent> events, java.util.function.Consumer<CalendarEvent> onLongClick) {
        this.events = events; this.onLongClick = onLongClick;
    }

    public void setEvents(List<CalendarEvent> events) { this.events = events; notifyDataSetChanged(); }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        CalendarEvent e = events.get(pos);
        h.txtTitle.setText(e.getTitle());
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        String time = sdf.format(new Date(e.getStartTime())) + " - " + sdf.format(new Date(e.getEndTime()));
        if (!e.getRecurrence().equals("None")) time += " (" + e.getRecurrence() + ")";
        h.txtTime.setText(time);
        if (h.txtDesc != null && e.getDescription() != null && !e.getDescription().isEmpty()) {
            h.txtDesc.setText(e.getDescription()); h.txtDesc.setVisibility(View.VISIBLE);
        } else if (h.txtDesc != null) h.txtDesc.setVisibility(View.GONE);
        if (h.colorBar != null) h.colorBar.setBackgroundColor(e.getColor());
        h.itemView.setOnLongClickListener(v -> { onLongClick.accept(e); return true; });
        if (h.btnDelete != null) h.btnDelete.setOnClickListener(v -> onLongClick.accept(e));
    }

    @Override public int getItemCount() { return events != null ? events.size() : 0; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtTime, txtDesc;
        View colorBar;
        ImageView btnDelete;
        ViewHolder(View v) {
            super(v);
            txtTitle = v.findViewById(R.id.txtEventTitle);
            txtTime = v.findViewById(R.id.txtEventTime);
            txtDesc = v.findViewById(R.id.txtEventDesc);
            colorBar = v.findViewById(R.id.colorBar);
            btnDelete = v.findViewById(R.id.btnDeleteEvent);
        }
    }
}
