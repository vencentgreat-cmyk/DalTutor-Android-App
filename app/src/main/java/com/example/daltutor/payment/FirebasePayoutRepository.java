package com.example.daltutor.payment;

import com.example.daltutor.model.TutorPayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Realtime Database-backed implementation of PayoutRepository.
 * Reads and writes under payments/{tutorId}.
 */
public class FirebasePayoutRepository implements PayoutRepository {

    private final FirebaseDatabase db;

    /**
     * Constructs a FirebasePayoutRepository using the default FirebaseDatabase instance.
     */
    public FirebasePayoutRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /**
     * Package-private constructor for injecting a mock database in tests.
     *
     * @param db the FirebaseDatabase instance to use
     */
    FirebasePayoutRepository(FirebaseDatabase db) {
        this.db = db;
    }

    /**
     * Fetches all payouts for a tutor, sorted by month in descending order.
     *
     * @param tutorId the ID of the tutor whose payouts to fetch
     * @param callback called with the sorted payout list on success, or an exception on failure
     */
    @Override
    public void getPaymentsForTutor(String tutorId, FetchPaymentsCallback callback) {
        db.getReference("payments").child(tutorId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        List<TutorPayout> payouts = new ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            TutorPayout payout = child.getValue(TutorPayout.class);
                            if (payout != null) {
                                payouts.add(payout);
                            }
                        }
                        Collections.sort(payouts,
                                (a, b) -> b.getMonth().compareTo(a.getMonth()));
                        callback.onSuccess(payouts);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.toException());
                    }
                });
    }

    /**
     * Saves a payout to the database under payments/{tutorId}/{paymentId}.
     *
     * @param payout the payout to save
     * @param callback called on success or with an exception on failure
     */
    @Override
    public void savePayout(TutorPayout payout, SaveCallback callback) {
        db.getReference("payments")
                .child(payout.getTutorId())
                .child(payout.getPaymentId())
                .setValue(payout, (error, ref) -> {
                    if (error != null) {
                        callback.onError(error.toException());
                    } else {
                        callback.onSuccess();
                    }
                });
    }
}