package com.example.daltutor.payment;

import com.google.firebase.database.FirebaseDatabase;

/**
 * Realtime Database-backed implementation of PaymentRepository.
 * Reads from payments/{tutorId} and sorts by month descending.
 */
public class FirebasePayoutRepository implements PayoutRepository {

    private final FirebaseDatabase db;

    public FirebasePayoutRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /** Package-private constructor for injecting a mock database in tests. */
    FirebasePayoutRepository(FirebaseDatabase db) {
        this.db = db;
    }

    @Override
    public void getPaymentsForTutor(String tutorId, FetchPaymentsCallback callback) {
        // TODO
    }
}