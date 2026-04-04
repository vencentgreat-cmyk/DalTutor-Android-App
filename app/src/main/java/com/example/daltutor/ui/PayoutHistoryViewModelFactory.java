package com.example.daltutor.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.daltutor.payment.PayoutRepository;

/**
 * Factory for constructing PaymentHistoryViewModel with a repository dependency.
 */
public class PayoutHistoryViewModelFactory implements ViewModelProvider.Factory {

    private final PayoutRepository repository;

    /**
     * @param repository the payout data source to inject
     */
    public PayoutHistoryViewModelFactory(PayoutRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new PayoutHistoryViewModel(repository);
    }
}