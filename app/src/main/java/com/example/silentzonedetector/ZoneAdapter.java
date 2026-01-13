package com.example.silentzonedetector;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ZoneAdapter extends RecyclerView.Adapter<ZoneAdapter.ZoneViewHolder> {
    private List<Zone> zoneList;
    private OnZoneLongClickListener listener;

    // Interface for long-press callbacks
    public interface OnZoneLongClickListener {
        void onZoneLongClick(Zone zone, int position);
    }

    public ZoneAdapter(List<Zone> zoneList, OnZoneLongClickListener listener) {
        this.zoneList = zoneList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ZoneViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.zone_item, parent, false);
        return new ZoneViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ZoneViewHolder holder, int position) {
        Zone zone = zoneList.get(position);
        holder.tvZoneName.setText(zone.getName());
        holder.tvZoneLocation.setText("Location: " + zone.getLatitude() + ", " + zone.getLongitude());
        holder.tvZoneRadius.setText("Radius: " + zone.getRadius() + "m");

        // Set long-press listener
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onZoneLongClick(zone, position);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return zoneList.size();
    }

    // Method to update the list after changes
    public void updateZone(int position, Zone updatedZone) {
        zoneList.set(position, updatedZone);
        notifyItemChanged(position);
    }

    // Method to remove zone from list
    public void removeZone(int position) {
        zoneList.remove(position);
        notifyItemRemoved(position);
    }

    static class ZoneViewHolder extends RecyclerView.ViewHolder {
        TextView tvZoneName, tvZoneLocation, tvZoneRadius;

        ZoneViewHolder(View itemView) {
            super(itemView);
            tvZoneName = itemView.findViewById(R.id.tvZoneName);
            tvZoneLocation = itemView.findViewById(R.id.tvZoneLocation);
            tvZoneRadius = itemView.findViewById(R.id.tvZoneRadius);
        }
    }
}
