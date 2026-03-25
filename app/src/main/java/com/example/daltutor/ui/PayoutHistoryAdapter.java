package com.example.daltutor.ui;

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
 * Adapter for displaying monthly batch payment entries for a tutor.
 */
public class PayoutHistoryAdapter extends RecyclerView.Adapter<PayoutHistoryAdapter.ViewHolder> {

    private List<TutorPayout> payments = new ArrayList<>();

    /**
     * Replaces the current list and refreshes the view.
     * @param payments new list to display
     */
    public void setPayments(List<TutorPayout> payments) {
        this.payments = payments;
        notifyDataSetChanged();
    }

    /** @return the current list of payments held by the adapter */
    public List<TutorPayout> getPayments() {
        return payments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // TODO
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // TODO
    }

    @Override
    public int getItemCount() {
        // TODO
        return 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonth, tvAmount, tvStatus, tvSessionCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonth        = itemView.findViewById(R.id.tv_payment_month);
            tvAmount       = itemView.findViewById(R.id.tv_payment_amount);
            tvStatus       = itemView.findViewById(R.id.tv_payment_status);
            tvSessionCount = itemView.findViewById(R.id.tv_session_count);
        }
    }
}