package com.example.tool.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.example.tool.models.RemoteDevice;
import java.util.List;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.ViewHolder> {
    
    private Context context;
    private List<RemoteDevice> devices;
    private OnDeviceClickListener listener;
    
    public interface OnDeviceClickListener {
        void onDeviceClick(RemoteDevice device);
        void onEditClick(RemoteDevice device);
        void onDeleteClick(RemoteDevice device);
    }
    
    public DeviceAdapter(Context context, List<RemoteDevice> devices) {
        this.context = context;
        this.devices = devices;
    }
    
    public void setDevices(List<RemoteDevice> devices) {
        this.devices = devices;
        notifyDataSetChanged();
    }
    
    public void setOnDeviceClickListener(OnDeviceClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_device_item, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RemoteDevice device = devices.get(position);
        
        holder.txtName.setText(device.getName());
        holder.txtBrand.setText(device.getBrand() + " " + device.getModel());
        holder.txtType.setText(device.getType());
        
        // Set icon
        int iconRes = getIconForDevice(device);
        holder.imgIcon.setImageResource(iconRes);
        
        // Show learned badge if needed
        holder.imgLearned.setVisibility(device.isLearned() ? View.VISIBLE : View.GONE);
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeviceClick(device);
            }
        });
        
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(device);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(device);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return devices.size();
    }
    
    private int getIconForDevice(RemoteDevice device) {
        switch (device.getType().toLowerCase()) {
            case "tv":
                return R.drawable.ic_tv;
            case "ac":
                return R.drawable.ic_ac;
            case "audio":
                return R.drawable.ic_speaker;
            case "dvd":
                return R.drawable.ic_dvd;
            case "projector":
                return R.drawable.ic_projector;
            case "fan":
                return R.drawable.ic_fan;
            case "light":
                return R.drawable.ic_light;
            default:
                return R.drawable.ic_remote;
        }
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon, imgLearned;
        TextView txtName, txtBrand, txtType;
        ImageButton btnEdit, btnDelete;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            imgLearned = itemView.findViewById(R.id.imgLearned);
            txtName = itemView.findViewById(R.id.txtName);
            txtBrand = itemView.findViewById(R.id.txtBrand);
            txtType = itemView.findViewById(R.id.txtType);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}








