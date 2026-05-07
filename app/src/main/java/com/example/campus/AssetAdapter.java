package com.example.campus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AssetAdapter extends RecyclerView.Adapter<AssetAdapter.ViewHolder> {

    private List<AssetItem> assetList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(AssetItem item);
    }

    public AssetAdapter(List<AssetItem> assetList, OnItemClickListener listener) {
        this.assetList = assetList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_asset, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AssetItem item = assetList.get(position);
        holder.tvName.setText(item.getName());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String info = item.getType() + " | " + sdf.format(new Date(item.getCreateTime()));
        holder.tvInfo.setText(info);
        
        String coords = String.format(Locale.getDefault(), "%.6f, %.6f", item.getLatitude(), item.getLongitude());
        holder.tvCoords.setText(coords);

        if (item.getStatus() == 1) {
            holder.tvStatus.setText("需维修");
            holder.tvStatus.setTextColor(0xFFFF4444); // Red
        } else {
            holder.tvStatus.setText("正常");
            holder.tvStatus.setTextColor(0xFF669900); // Green
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return assetList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvCoords, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_asset_name);
            tvInfo = itemView.findViewById(R.id.tv_asset_info);
            tvCoords = itemView.findViewById(R.id.tv_asset_coords);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}
