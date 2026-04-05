package com.example.daltutor.payment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Realtime Database-backed implementation of PayPalLinkRepository.
 * Reads and writes paypalEmail under users/{tutorId}/paypalEmail.
 */
public class FirebasePayPalLinkRepository implements PayPalLinkRepository {

    static final String PAYPAL_EMAIL_KEY = "paypalEmail";

    private final FirebaseDatabase db;

    /**
     * Constructs a FirebasePayPalLinkRepository using the default FirebaseDatabase instance.
     */
    public FirebasePayPalLinkRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /**
     * Package-private constructor for injecting a mock database in tests.
     *
     * @param db the FirebaseDatabase instance to use
     */
    FirebasePayPalLinkRepository(FirebaseDatabase db) {
        this.db = db;
    }

    /**
     * Saves a tutor's PayPal email to the database.
     *
     * @param tutorId the ID of the tutor
     * @param email the PayPal email to save
     * @param callback called on success or with an exception on failure
     */
    @Override
    public void savePayPalEmail(String tutorId, String email, LinkCallback callback) {
        db.getReference("users").child(tutorId).child(PAYPAL_EMAIL_KEY)
                .setValue(email, (error, ref) -> {
                    if (error != null) {
                        callback.onFailure(error.toException());
                    } else {
                        callback.onSuccess();
                    }
                });
    }

    /**
     * Fetches a tutor's saved PayPal email from the database.
     *
     * @param tutorId the ID of the tutor
     * @param callback called with the email string on success, or an exception on failure
     */
    @Override
    public void getPayPalEmail(String tutorId, FetchEmailCallback callback) {
        db.getReference("users").child(tutorId).child(PAYPAL_EMAIL_KEY)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        callback.onResult(snapshot.getValue(String.class));
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.toException());
                    }
                });
    }
}