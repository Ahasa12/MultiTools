package com.example.tool.tools.calendar;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CalendarEvent;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.function.Consumer;

public class CalendarGridAdapter extends RecyclerView.Adapter<CalendarGridAdapter.DayViewHolder> {
    private final Context context;
    private Calendar currentMonth;
    private final List<CalendarEvent> events;
    private final Consumer<Calendar> onDayClick;
    private List<Calendar> days = new ArrayList<>();
    private Calendar selectedDay = Calendar.getInstance();
    private Calendar today = Calendar.getInstance();

    public CalendarGridAdapter(Context context, Calendar month, List<CalendarEvent> events, Consumer<Calendar> onDayClick) {
        this.context = context; this.currentMonth = month; this.events = events; this.onDayClick = onDayClick;
        buildDays();
    }

    public void updateCalendar(Calendar month) { this.currentMonth = month; buildDays(); notifyDataSetChanged(); }

    private void buildDays() {
        days.clear();
        Calendar cal = (Calendar) currentMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1;
        cal.add(Calendar.DAY_OF_MONTH, -firstDow);
        for (int i = 0; i < 42; i++) {
            days.add((Calendar) cal.clone());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private boolean hasEvents(Calendar day) {
        for (CalendarEvent e : events) {
            Calendar ec = Calendar.getInstance(); ec.setTimeInMillis(e.getStartTime());
            if (ec.get(Calendar.YEAR) == day.get(Calendar.YEAR) && ec.get(Calendar.DAY_OF_YEAR) == day.get(Calendar.DAY_OF_YEAR)) return true;
        }
        return false;
    }

    @NonNull @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        v.getLayoutParams().width = (int)(parent.getWidth() / 7.0f);
        return new DayViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder h, int pos) {
        Calendar day = days.get(pos);
        h.txtDay.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        boolean isCurrentMonth = day.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH);
        boolean isToday = day.get(Calendar.YEAR) == today.get(Calendar.YEAR) && day.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
        boolean isSelected = day.get(Calendar.YEAR) == selectedDay.get(Calendar.YEAR) && day.get(Calendar.DAY_OF_YEAR) == selectedDay.get(Calendar.DAY_OF_YEAR);

        h.txtDay.setTextColor(isCurrentMonth ? Color.parseColor("#212121") : Color.parseColor("#BDBDBD"));
        if (isToday) { h.txtDay.setBackgroundResource(R.drawable.ic_record); h.txtDay.setTextColor(Color.WHITE); }
        else if (isSelected) { h.txtDay.setBackgroundColor(Color.parseColor("#E8F0FE")); h.txtDay.setTextColor(Color.parseColor("#1565C0")); }
        else h.txtDay.setBackground(null);

        if (h.eventDot != null) h.eventDot.setVisibility(hasEvents(day) ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> { selectedDay = (Calendar) day.clone(); onDayClick.accept(day); notifyDataSetChanged(); });
    }

    @Override public int getItemCount() { return days.size(); }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView txtDay; View eventDot;
        DayViewHolder(View v) { super(v); txtDay = v.findViewById(R.id.txtDay); eventDot = v.findViewById(R.id.eventDot); }
    }
}
