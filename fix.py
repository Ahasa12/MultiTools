code = """package com.example.tool.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tool.models.MediaItem;
import java.util.ArrayList;
import java.util.List;
public class MediaListAdapter extends RecyclerView.Adapter<MediaListAdapter.ViewHolder> {
    private final Context context;
    private List<MediaItem> items;
    private OnMediaClickListener listener;
    public interface OnMediaClickListener { void onMediaClick(MediaItem item); }
    public MediaListAdapter(Context context, OnMediaClickListener listener) { this(context, new ArrayList<>(), listener); }
    public MediaListAdapter(Context context, List<MediaItem> items, OnMediaClickListener listener) { this.context=context; this.items=items!=null?items:new ArrayList<>(); this.listener=listener; }
    public void setMediaList(List<MediaItem> items) { this.items=items!=null?items:new ArrayList<>(); notifyDataSetChanged(); }
    public void updateItems(List<MediaItem> n) { setMediaList(n); }
    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,int viewType) { View v=LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2,parent,false); return new ViewHolder(v); }
    @Override public void onBindViewHolder(@NonNull ViewHolder holder,int position) { MediaItem item=items.get(position); holder.title.setText(item.getTitle()); String artist=item.getArtist(); holder.subtitle.setText(artist!=null?artist:""); holder.itemView.setOnClickListener(v->{ if(listener!=null)listener.onMediaClick(item); }); }
    @Override public int getItemCount() { return items!=null?items.size():0; }
    public static class ViewHolder extends RecyclerView.ViewHolder { TextView title,subtitle; ViewHolder(View v){super(v);title=v.findViewById(android.R.id.text1);subtitle=v.findViewById(android.R.id.text2);} }
}
"""
with open("app/src/main/java/com/example/tool/adapters/MediaListAdapter.java","w",encoding="utf-8") as f:
    f.write(code)
print("Done")
