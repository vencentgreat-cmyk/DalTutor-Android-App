package com.example.daltutor.ui;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.model.TutorPayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying monthly batch payout entries for a tutor.
 */
public class PayoutHistoryAdapter extends RecyclerView.Adapter<PayoutHistoryAdapter.ViewHolder> {

    private List<TutorPayout> payouts = new ArrayList<>();

    /**
     * Replaces the current list and refreshes the view.
     * @param payouts new list to display
     */
    @SuppressLint("NotifyDataSetChanged")
    public void setPayouts(List<TutorPayout> payouts) {
        this.payouts = payouts;
        try {
            notifyDataSetChanged();
        } catch (Exception ignored) {
            // no-op in unit test environment where RecyclerView is not initialized
        }
    }

    /** @return the current list of payouts held by the adapter */
    public List<TutorPayout> getPayouts() {
        return payouts;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TutorPayout payout = payouts.get(position);
        holder.tvMonth.setText(payout.getMonth());
        holder.tvAmount.setText(String.format("$%.2f CAD", payout.getAmountCAD()));
        holder.tvStatus.setText(payout.getStatus());
        holder.tvSessionCount.setText(payout.getSessionCount() + " sessions");
    }

    @Override
    public int getItemCount() {
        return payouts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonth;
        TextView tvAmount;
        TextView tvStatus;
        TextView tvSessionCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonth        = itemView.findViewById(R.id.tv_payment_month);
            tvAmount       = itemView.findViewById(R.id.tv_payment_amount);
            tvStatus       = itemView.findViewById(R.id.tv_payment_status);
            tvSessionCount = itemView.findViewById(R.id.tv_session_count);
        }
    }
}