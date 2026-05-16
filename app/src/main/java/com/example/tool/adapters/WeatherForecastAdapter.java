package com.example.tool.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tool.models.WeatherData;
import java.util.ArrayList;
import java.util.List;
public class WeatherForecastAdapter extends RecyclerView.Adapter<WeatherForecastAdapter.ViewHolder> {
    private Context context;
    private List<WeatherData> forecasts = new ArrayList<>();
    public WeatherForecastAdapter() {}
    public WeatherForecastAdapter(Context context, List<WeatherData> forecasts) {
        this.context = context; this.forecasts = forecasts != null ? forecasts : new ArrayList<>();
    }
    public void setForecastList(List<?> list) { notifyDataSetChanged(); }
    public void updateData(List<WeatherData> d) { this.forecasts = d != null ? d : new ArrayList<>(); notifyDataSetChanged(); }
    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int vt) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(v);
    }
    @Override public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        WeatherData d = forecasts.get(pos);
        h.title.setText(d.getCondition()); h.subtitle.setText(d.getTemperature() + "");
    }
    @Override public int getItemCount() { return forecasts.size(); }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        ViewHolder(View v) { super(v); title=v.findViewById(android.R.id.text1); subtitle=v.findViewById(android.R.id.text2); }
    }
}
