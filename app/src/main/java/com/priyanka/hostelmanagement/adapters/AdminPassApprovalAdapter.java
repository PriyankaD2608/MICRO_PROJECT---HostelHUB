package com.priyanka.hostelmanagement.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.priyanka.hostelmanagement.R;
import com.priyanka.hostelmanagement.databinding.ItemPassApprovalBinding;
import com.priyanka.hostelmanagement.models.Pass;
import java.util.List;

public class AdminPassApprovalAdapter extends RecyclerView.Adapter<AdminPassApprovalAdapter.PassViewHolder> {

    private List<Pass> passList;
    private OnPassActionListener listener;
    private boolean isHistory;

    public interface OnPassActionListener {
        void onApprove(Pass pass);
        void onReject(Pass pass);
    }

    public AdminPassApprovalAdapter(List<Pass> passList, boolean isHistory, OnPassActionListener listener) {
        this.passList = passList;
        this.isHistory = isHistory;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPassApprovalBinding binding = ItemPassApprovalBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new PassViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PassViewHolder holder, int position) {
        Pass pass = passList.get(position);
        holder.binding.tvStudentName.setText(pass.getStudentName());
        holder.binding.tvPassType.setText(pass.getPassType());
        holder.binding.tvRollNumber.setText("Roll: " + pass.getStudentRoll());
        holder.binding.tvOutDate.setText(pass.getOutDate() + " " + pass.getOutTime());
        holder.binding.tvReturnDate.setText(pass.getReturnDate() + " " + pass.getReturnTime());
        holder.binding.tvDestination.setText("Destination: " + pass.getDestination());

        if (isHistory) {
            holder.binding.layoutActions.setVisibility(View.GONE);
            holder.binding.tvStatus.setVisibility(View.VISIBLE);
            holder.binding.tvStatus.setText(pass.getStatus());
            if ("APPROVED".equals(pass.getStatus())) {
                holder.binding.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.success_green));
            } else {
                holder.binding.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.error_red));
            }
        } else {
            holder.binding.layoutActions.setVisibility(View.VISIBLE);
            holder.binding.tvStatus.setVisibility(View.GONE);
            holder.binding.btnApprove.setOnClickListener(v -> listener.onApprove(pass));
            holder.binding.btnReject.setOnClickListener(v -> listener.onReject(pass));
        }
    }

    @Override
    public int getItemCount() {
        return passList.size();
    }

    static class PassViewHolder extends RecyclerView.ViewHolder {
        ItemPassApprovalBinding binding;
        PassViewHolder(ItemPassApprovalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
