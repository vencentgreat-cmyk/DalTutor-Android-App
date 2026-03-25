package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.payment.FirebasePayoutRepository;
import com.example.daltutor.ui.PayoutHistoryAdapter;
import com.example.daltutor.ui.PayoutHistoryViewModel;
import com.example.daltutor.ui.PayoutHistoryViewModelFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Displays a chronological (most recent first) list of monthly payout entries for the tutor.
 */
public class PayoutHistoryActivity extends AppCompatActivity {

    static final String EXTRA_TUTOR_ID = "extra_tutor_id";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PayoutHistoryViewModel viewModel;
        PayoutHistoryAdapter adapter;
        TextView tvEmpty;
        ProgressBar progressBar;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        RecyclerView recyclerView = findViewById(R.id.rv_payment_history);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);

        adapter = new PayoutHistoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        FirebaseAuthRepository authRepo = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );
        String tutorId = authRepo.getCurrentUserId();

        viewModel = new ViewModelProvider(this,
                new PayoutHistoryViewModelFactory(new FirebasePayoutRepository()))
                .get(PayoutHistoryViewModel.class);



        viewModel.getPayouts().observe(this, payouts -> {
            if (payouts == null || payouts.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                adapter.setPayouts(payouts);
            }
        });

        viewModel.getError().observe(this, msg -> {
            if (msg != null) {
                tvEmpty.setText(msg);
                tvEmpty.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getLoading().observe(this, isLoading ->
            progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE)
        );

        if (tutorId != null) {
            viewModel.loadPayments(tutorId);
        } else {
            tvEmpty.setText(R.string.please_sign_in_to_view_payment_history);
            tvEmpty.setVisibility(View.VISIBLE);
        }
    }
}