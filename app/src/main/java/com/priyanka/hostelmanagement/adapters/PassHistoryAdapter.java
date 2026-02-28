package com.priyanka.hostelmanagement.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ItemPassHistoryBinding;
import com.priyanka.hostelmanagement.models.Pass;
import java.util.List;

public class PassHistoryAdapter extends RecyclerView.Adapter<PassHistoryAdapter.PassViewHolder> {

    private List<Pass> passList;

    public PassHistoryAdapter(List<Pass> passList) {
        this.passList = passList;
    }

    @NonNull
    @Override
    public PassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPassHistoryBinding binding = ItemPassHistoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new PassViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PassViewHolder holder, int position) {
        Pass pass = passList.get(position);
        holder.binding.tvHistoryType.setText(pass.getPassType());
        holder.binding.tvHistoryDate.setText(pass.getOutDate());
        holder.binding.tvHistoryStatus.setText(pass.getStatus());
        holder.binding.tvHistoryTime.setText(pass.getOutTime());

        // Color coding based on status
        if ("APPROVED".equals(pass.getStatus())) {
            holder.binding.tvHistoryStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.success_green));
        } else if ("REJECTED".equals(pass.getStatus())) {
            holder.binding.tvHistoryStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.error_red));
        } else {
            holder.binding.tvHistoryStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_slate_gray));
        }
    }

    @Override
    public int getItemCount() {
        return passList.size();
    }

    static class PassViewHolder extends RecyclerView.ViewHolder {
        ItemPassHistoryBinding binding;
        PassViewHolder(ItemPassHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
