package com.example.daltutor.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daltutor.model.TutorPayout;
import com.example.daltutor.payment.FetchPaymentsCallback;
import com.example.daltutor.payment.PayoutRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ViewModel for the payment history screen.
 */
public class PayoutHistoryViewModel extends ViewModel {

    private final PayoutRepository repository;
    private final MutableLiveData<List<TutorPayout>> payouts = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();

    /**
     * @param repository the data source to fetch payouts from
     */
    public PayoutHistoryViewModel(PayoutRepository repository) {
        this.repository = repository;
    }

    /**
     * Triggers a fetch of payouts for the given tutor.
     * @param tutorId the UID of the tutor
     */
    public void loadPayments(String tutorId) {
        loading.setValue(true);
        repository.getPaymentsForTutor(tutorId, new FetchPaymentsCallback() {
            @Override
            public void onSuccess(List<TutorPayout> result) {
                loading.setValue(false);
                List<TutorPayout> sorted = new ArrayList<>(result);
                Collections.sort(sorted, (a, b) -> b.getMonth().compareTo(a.getMonth()));
                payouts.setValue(sorted);
            }

            @Override
            public void onError(Exception e) {
                loading.setValue(false);
                error.setValue(e.getMessage());
            }
        });
    }

    /** @return live list of payouts, most recent first */
    public LiveData<List<TutorPayout>> getPayouts() { return payouts; }

    /** @return live error message, or null */
    public LiveData<String> getError() { return error; }

    /** @return live loading state */
    public LiveData<Boolean> getLoading() { return loading; }
}