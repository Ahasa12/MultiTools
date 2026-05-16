package com.example.tool.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.ToolItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ToolGridAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_TOOL = 1;

    private final Context context;
    private final OnToolClickListener listener;
    private List<Object> items = new ArrayList<>(); // mix of String (header) and ToolItem

    public interface OnToolClickListener {
        void onToolClick(ToolItem toolItem);
    }

    public ToolGridAdapter(Context context, List<ToolItem> tools, OnToolClickListener listener) {
        this.context = context;
        this.listener = listener;
        buildItems(tools);
    }

    private void buildItems(List<ToolItem> tools) { if (tools == null) return;
        items.clear();
        LinkedHashMap<String, List<ToolItem>> categories = new LinkedHashMap<>();

        // Define category order
        String[] order = {"Productivity", "Files", "Tools", "Info", "Sensors"};
        for (String cat : order) categories.put(cat, new ArrayList<>());

        for (ToolItem tool : tools) {
            String cat = tool.getCategory();
            if (!categories.containsKey(cat)) categories.put(cat, new ArrayList<>());
            categories.get(cat).add(tool);
        }

        Map<String, String> catIcons = new LinkedHashMap<>();
        catIcons.put("Productivity", "Productivity");
        catIcons.put("Files", "Files & Media");
        catIcons.put("Tools", "Tools & Utilities");
        catIcons.put("Info", "Info & Navigation");
        catIcons.put("Sensors", "Sensors & Health");

        for (Map.Entry<String, List<ToolItem>> entry : categories.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String displayName = catIcons.containsKey(entry.getKey()) ? catIcons.get(entry.getKey()) : entry.getKey();
                items.add(displayName + "|" + entry.getValue().size()); // header
                items.addAll(entry.getValue());
            }
        }
    }

    public GridLayoutManager.SpanSizeLookup getSpanSizeLookup(int spanCount) {
        return new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (position < 0 || position >= items.size()) return 1;
                return items.get(position) instanceof String ? spanCount : 1;
            }
        };
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_TOOL;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_category_header, parent, false);
            return new HeaderViewHolder(v);
        } else {
            View v = LayoutInflater.from(context).inflate(R.layout.item_tool_card, parent, false);
            return new ToolViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String header = (String) items.get(position);
            String[] parts = header.split("\\|");
            ((HeaderViewHolder) holder).txtName.setText(parts[0]);
            ((HeaderViewHolder) holder).txtCount.setText(parts[1] + " tools");
        } else if (holder instanceof ToolViewHolder) {
            ToolItem tool = (ToolItem) items.get(position);
            ToolViewHolder vh = (ToolViewHolder) holder;
            vh.txtName.setText(tool.getName());
            try { vh.imgIcon.setImageResource(tool.getIconResId()); }
            catch (Exception e) { vh.imgIcon.setImageResource(R.drawable.ic_settings); }
            vh.itemView.setOnClickListener(v -> { if (listener != null) listener.onToolClick(tool); });
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtCount;
        HeaderViewHolder(View v) {
            super(v);
            txtName = v.findViewById(R.id.txtCategoryName);
            txtCount = v.findViewById(R.id.txtCategoryCount);
        }
    }

    static class ToolViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtName;
        ToolViewHolder(View v) {
            super(v);
            imgIcon = v.findViewById(R.id.imgToolIcon);
            txtName = v.findViewById(R.id.txtToolName);
        }
    }
}

