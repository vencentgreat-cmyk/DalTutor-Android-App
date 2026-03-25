package com.example.daltutor.payment;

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
}