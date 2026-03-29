package com.example.daltutor.payment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Realtime Database-backed implementation of PayPalLinkRepository.
 * Reads and writes paypalEmail under users/{tutorId}/paypalEmail.
 */
public class FirebasePayPalLinkRepository implements PayPalLinkRepository {

    static final String PAYPAL_EMAIL_KEY = "paypalEmail";

    private final FirebaseDatabase db;

    public FirebasePayPalLinkRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /**
     * Package-private constructor for injecting a mock database in tests.
     */
    FirebasePayPalLinkRepository(FirebaseDatabase db) {
        this.db = db;
    }

    @Override
    public void savePayPalEmail(String tutorId, String email, LinkCallback callback) {
        // TODO
    }

    @Override
    public void getPayPalEmail(String tutorId, FetchEmailCallback callback) {
        // TODO
    }
}