package com.example.daltutor.payment;

/**
 * Manages the PayPal email address linked to a tutor's account.
 * Reads and writes the paypalEmail field under users/{tutorId}.
 */
public interface PayPalLinkRepository {

    /**
     * @param tutorId  the tutor's Firebase UID
     * @param email    the PayPal email address to save
     * @param callback receives the result
     */
    void savePayPalEmail(String tutorId, String email, LinkCallback callback);

    /**
     * @param tutorId  the tutor's Firebase UID
     * @param callback receives the stored email, or null if none is set
     */
    void getPayPalEmail(String tutorId, FetchEmailCallback callback);

    /**
     * Callback for save operations.
     */
    interface LinkCallback {
        void onSuccess();

        /**
         * @param error the cause of the failure
         */
        void onFailure(Exception error);
    }

    /**
     * Callback for email fetch operations.
     */
    interface FetchEmailCallback {
        /**
         * @param email the stored PayPal email, or null if none is linked
         */
        void onResult(String email);

        /**
         * @param error the cause of the failure
         */
        void onError(Exception error);
    }
}