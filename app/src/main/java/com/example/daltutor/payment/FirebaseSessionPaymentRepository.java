package com.example.daltutor.payment;

import com.example.daltutor.model.SessionPayment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Realtime Database-backed implementation of SessionPaymentRepository.
 * Reads and writes under sessionPayments/{tutorId}/{sessionId}.
 */
public class FirebaseSessionPaymentRepository implements SessionPaymentRepository {

    private final FirebaseDatabase db;

    public FirebaseSessionPaymentRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /** Package-private constructor for injecting a mock database in tests. */
    FirebaseSessionPaymentRepository(FirebaseDatabase db) {
        this.db = db;
    }

    @Override
    public void getPendingPayouts(String tutorId, String month, FetchCallback callback) {
        // TODO
    }

    @Override
    public void recordSessionPayment(SessionPayment payment, SaveCallback callback) {
        // TODO
    }
}