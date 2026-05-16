package com.example.tool.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.CleanerItem;
import java.util.ArrayList;
import java.util.List;

public class CleanerItemAdapter extends RecyclerView.Adapter<CleanerItemAdapter.ViewHolder> {
    
    private Context context;
    private List<CleanerItem> cleanerItems;
    private List<CleanerItem> selectedItems;
    
    public CleanerItemAdapter(Context context, List<CleanerItem> cleanerItems) {
        this.context = context;
        this.cleanerItems = cleanerItems;
        this.selectedItems = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_cleaner_item, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CleanerItem item = cleanerItems.get(position);
        
        holder.txtName.setText(item.getName());
        holder.txtSize.setText(item.getFormattedSize());
        holder.txtDescription.setText(item.getDescription());
        
        // Set icon based on type
        int iconRes = getIconForType(item.getType());
        holder.imgIcon.setImageResource(iconRes);
        
        // Set checkbox state
        holder.checkBox.setChecked(item.isSelected());
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            item.setSelected(!item.isSelected());
            holder.checkBox.setChecked(item.isSelected());
            
            if (item.isSelected()) {
                selectedItems.add(item);
            } else {
                selectedItems.remove(item);
            }
        });
        
        holder.checkBox.setOnClickListener(v -> {
            item.setSelected(holder.checkBox.isChecked());
            
            if (item.isSelected()) {
                selectedItems.add(item);
            } else {
                selectedItems.remove(item);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return cleanerItems.size();
    }
    
    public List<CleanerItem> getSelectedItems() {
        return selectedItems;
    }
    
    public void clearSelection() {
        for (CleanerItem item : cleanerItems) {
            item.setSelected(false);
        }
        selectedItems.clear();
        notifyDataSetChanged();
    }
    
    public void selectAll() {
        selectedItems.clear();
        for (CleanerItem item : cleanerItems) {
            item.setSelected(true);
            selectedItems.add(item);
        }
        notifyDataSetChanged();
    }
    
    public long getSelectedSize() {
        long totalSize = 0;
        for (CleanerItem item : selectedItems) {
            totalSize += item.getSize();
        }
        return totalSize;
    }
    
    private int getIconForType(String type) {
        switch (type) {
            case "cache":
                return R.drawable.ic_cache;
            case "residual":
                return R.drawable.ic_trash;
            case "apk":
                return R.drawable.ic_apk;
            case "app":
                return R.drawable.ic_app;
            case "duplicate":
                return R.drawable.ic_duplicate;
            case "large_file":
                return R.drawable.ic_file;
            case "system_app":
                return R.drawable.ic_system_app;
            case "user_app":
                return R.drawable.ic_user_app;
            default:
                return R.drawable.ic_file;
        }
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtName, txtSize, txtDescription;
        CheckBox checkBox;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtName = itemView.findViewById(R.id.txtName);
            txtSize = itemView.findViewById(R.id.txtSize);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}








