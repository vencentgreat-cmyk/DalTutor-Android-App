package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.payment.FirebasePayoutRepository;
import com.example.daltutor.payment.PayoutHistoryViewModelFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Displays a chronological (most recent first) list of monthly payout entries for the tutor.
 */
public class PayoutHistoryActivity extends AppCompatActivity {

    static final String EXTRA_TUTOR_ID = "extra_tutor_id";

    private PayoutHistoryViewModel viewModel;
    private PayoutHistoryAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        // RecyclerView recyclerView = findViewById(R.id.rv_payment_history);
        // progressBar = findViewById(R.id.progress_bar);
        // tvEmpty = findViewById(R.id.tv_empty);

        adapter = new PayoutHistoryAdapter();
        // recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // recyclerView.setAdapter(adapter);

        FirebaseAuthRepository authRepo = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );
        String tutorId = authRepo.getCurrentUserId();

        viewModel = new ViewModelProvider(this,
                new PayoutHistoryViewModelFactory(new FirebasePayoutRepository()))
                .get(PayoutHistoryViewModel.class);

        viewModel.getPayments().observe(this, payments -> {
            // TODO: wire up adapter
        });

        viewModel.getError().observe(this, msg -> {
            // TODO: show error
        });

        viewModel.getLoading().observe(this, isLoading -> {
            // TODO: show/hide progress
        });

        viewModel.loadPayments(tutorId);
    }
}