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

    /**
     * Constructs a FirebaseSessionPaymentRepository using the default FirebaseDatabase instance.
     */
    public FirebaseSessionPaymentRepository() {
        this.db = FirebaseDatabase.getInstance();
    }

    /**
     * Package-private constructor for injecting a mock database in tests.
     *
     * @param db the FirebaseDatabase instance to use
     */
    FirebaseSessionPaymentRepository(FirebaseDatabase db) {
        this.db = db;
    }

    /**
     * Fetches all unpaid session payments for a tutor in a given month.
     *
     * @param tutorId the ID of the tutor
     * @param month the month to filter by (e.g. "2025-03")
     * @param callback called with the list of pending payments on success, or an exception on failure
     */
    @Override
    public void getPendingPayouts(String tutorId, String month, FetchCallback callback) {
        db.getReference("sessionPayments").child(tutorId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        List<SessionPayment> pending = new ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            SessionPayment payment = child.getValue(SessionPayment.class);
                            if (payment != null
                                    && month.equals(payment.getMonth())
                                    && !payment.isPaidOut()) {
                                pending.add(payment);
                            }
                        }
                        callback.onSuccess(pending);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.toException());
                    }
                });
    }

    /**
     * Saves a session payment record to the database under sessionPayments/{tutorId}/{sessionId}.
     *
     * @param payment the session payment to record
     * @param callback called on success or with an exception on failure
     */
    @Override
    public void recordSessionPayment(SessionPayment payment, SaveCallback callback) {
        db.getReference("sessionPayments")
                .child(payment.getTutorId())
                .child(payment.getSessionId())
                .setValue(payment, (error, ref) -> {
                    if (error != null) {
                        callback.onError(error.toException());
                    } else {
                        callback.onSuccess();
                    }
                });
    }
}