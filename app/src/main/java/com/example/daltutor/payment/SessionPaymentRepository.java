package com.example.daltutor.payment;

import com.example.daltutor.model.SessionPayment;

import java.util.List;

/**
 * Provides access to confirmed session payments pending tutor payout.
 */
public interface SessionPaymentRepository {

    /**
     * Fetches all sessions for the given tutor in the specified month
     * where paidOut is false.
     *
     * @param tutorId  the tutor's Firebase UID
     * @param month    the target month in "YYYY-MM" format
     * @param callback receives the result
     */
    void getPendingPayouts(String tutorId, String month, FetchCallback callback);

    /**
     * Records a confirmed student payment as a new SessionPayment entry.
     *
     * @param payment  the session payment to persist
     * @param callback receives the result
     */
    void recordSessionPayment(SessionPayment payment, SaveCallback callback);

    interface FetchCallback {
        /** @param sessions the list of unpaid sessions for the given month */
        void onSuccess(List<SessionPayment> sessions);
        /** @param error the cause of the failure */
        void onError(Exception error);
    }

    interface SaveCallback {
        void onSuccess();
        /** @param error the cause of the failure */
        void onError(Exception error);
    }
}