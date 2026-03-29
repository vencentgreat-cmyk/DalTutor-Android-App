package com.example.daltutor.payment;

/**
 * Orchestrates the monthly payout flow for a tutor.
 */
public interface PayoutServiceInterface {

    /**
     * Fetches all unpaid session payments for the previous month, sums them,
     * sends a PayPal payout to the tutor's linked email, and records the result
     * under payments/{tutorId}.
     *
     * @param tutorId  the tutor's Firebase UID
     * @param callback receives the result of the payout attempt
     */
    void triggerMonthlyPayout(String tutorId, PayoutResultCallback callback);

    /**
     * Callback for the outcome of a payout attempt.
     */
    interface PayoutResultCallback {
        /**
         * @param payoutId the Firebase key of the persisted TutorPayout record
         */
        void onSuccess(String payoutId);

        /**
         * Called when the tutor has no linked PayPal email.
         */
        void onMissingPayPalAccount();

        /**
         * @param error the cause of the failure
         */
        void onFailure(Exception error);
    }
}