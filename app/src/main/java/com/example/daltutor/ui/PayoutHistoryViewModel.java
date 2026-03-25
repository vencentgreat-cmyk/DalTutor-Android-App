package com.example.daltutor.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daltutor.payment.PayoutRepository;
import com.example.daltutor.model.TutorPayout;

import java.util.List;

/**
 * ViewModel for the payment history screen.
 */
public class PayoutHistoryViewModel extends ViewModel {

    private final PayoutRepository repository;
    private final MutableLiveData<List<TutorPayout>> payments = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();

    /**
     * @param repository the data source to fetch payments from
     */
    public PayoutHistoryViewModel(PayoutRepository repository) {
        this.repository = repository;
    }

    /**
     * Triggers a fetch of payments for the given tutor.
     * @param tutorId the UID of the tutor
     */
    public void loadPayments(String tutorId) {
        // TODO
    }

    /** @return live list of payments, most recent first */
    public LiveData<List<TutorPayout>> getPayments() { return payments; }

    /** @return live error message, or null */
    public LiveData<String> getError() { return error; }

    /** @return live loading state */
    public LiveData<Boolean> getLoading() { return loading; }
}