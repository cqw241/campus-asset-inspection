package com.example.campus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
            holder.tvStatus.setText(R.string.status_repair);
            holder.tvStatus.setTextColor(0xFFD65757);
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_warn);
            holder.ivTypeIcon.setImageResource(android.R.drawable.ic_dialog_alert);
        } else {
            holder.tvStatus.setText(R.string.status_normal);
            holder.tvStatus.setTextColor(0xFF2E9E62);
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_ok);
            holder.ivTypeIcon.setImageResource(android.R.drawable.ic_menu_mylocation);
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
        ImageView ivTypeIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTypeIcon = itemView.findViewById(R.id.iv_type_icon);
            tvName = itemView.findViewById(R.id.tv_asset_name);
            tvInfo = itemView.findViewById(R.id.tv_asset_info);
            tvCoords = itemView.findViewById(R.id.tv_asset_coords);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}
