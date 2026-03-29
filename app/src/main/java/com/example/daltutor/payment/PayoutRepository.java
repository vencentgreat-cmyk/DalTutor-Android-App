package com.example.daltutor.payment;

import com.example.daltutor.model.TutorPayout;

import java.util.List;

/**
 * Contract for fetching tutor payment data.
 */
public interface PayoutRepository {

    /**
     * Fetches all payment entries for the given tutor, sorted most-recent first.
     * @param tutorId the UID of the tutor
     * @param callback delivers results or an error
     */
    void getPaymentsForTutor(String tutorId, FetchPaymentsCallback callback);

    /**
     * Persists a TutorPayout record under payments/{tutorId}/{paymentId}.
     *
     * @param payout   the record to save
     * @param callback receives the result
     */
    void savePayout(TutorPayout payout, SaveCallback callback);

    /** Already exists in the payment package — declared here for completeness. */
    interface FetchPaymentsCallback {
        /** @param payouts sorted by month descending */
        void onSuccess(List<TutorPayout> payouts);
        /** @param error the cause of the failure */
        void onError(Exception error);
    }

    interface SaveCallback {
        void onSuccess();
        /** @param error the cause of the failure */
        void onError(Exception error);
    }
}