import os

# Create item_tool_card layout
content = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:gravity="center"
    android:padding="8dp"
    android:background="@android:color/transparent">

    <androidx.cardview.widget.CardView
        xmlns:card_view="http://schemas.android.com/apk/res-auto"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        card_view:cardCornerRadius="16dp"
        card_view:cardElevation="4dp"
        card_view:cardBackgroundColor="#FFFFFF">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center"
            android:padding="16dp">

            <ImageView
                android:id="@+id/imgToolIcon"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:scaleType="centerInside"/>

            <TextView
                android:id="@+id/txtToolName"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:gravity="center"
                android:textSize="11sp"
                android:textColor="#212121"
                android:textStyle="bold"
                android:layout_marginTop="8dp"
                android:maxLines="2"
                android:ellipsize="end"/>
        </LinearLayout>
    </androidx.cardview.widget.CardView>
</LinearLayout>
"""
os.makedirs("app/src/main/res/layout", exist_ok=True)
with open("app/src/main/res/layout/item_tool_card.xml", "w", encoding="utf-8") as f:
    f.write(content)

# Create category header layout
header = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:paddingStart="8dp"
    android:paddingEnd="8dp"
    android:paddingTop="16dp"
    android:paddingBottom="4dp">
    <View
        android:layout_width="4dp"
        android:layout_height="20dp"
        android:background="@color/primary"
        android:layout_marginEnd="8dp"/>
    <TextView
        android:id="@+id/txtCategoryName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:textSize="14sp"
        android:textStyle="bold"
        android:textColor="#212121"
        android:letterSpacing="0.1"/>
    <TextView
        android:id="@+id/txtCategoryCount"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="11sp"
        android:textColor="#757575"/>
</LinearLayout>
"""
with open("app/src/main/res/layout/item_category_header.xml", "w", encoding="utf-8") as f:
    f.write(header)

print("Layouts created")

# Now rewrite ToolGridAdapter to support categories
adapter_code = """package com.example.tool.adapters;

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

    private void buildItems(List<ToolItem> tools) {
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
            String[] parts = header.split("\\\\|");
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
"""

with open("app/src/main/java/com/example/tool/adapters/ToolGridAdapter.java", "w", encoding="utf-8") as f:
    f.write(adapter_code)
print("ToolGridAdapter updated")
