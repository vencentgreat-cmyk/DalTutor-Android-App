package com.example.daltutor.payment;

import android.util.Log;

import com.example.daltutor.model.SessionPayment;
import com.example.daltutor.model.TutorPayout;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * Default implementation of PayoutService.
 * Flow: resolve PayPal email → fetch pending sessions → sum total →
 * send payout via gateway → persist TutorPayout record.
 */
public class PayoutService implements PayoutServiceInterface {

    private static final String TAG = PayoutService.class.getName();
    static final String STATUS_SUCCESS = "SUCCESS";
    static final String STATUS_FAILED  = "FAILED";

    private final PayPalLinkRepository payPalLinkRepository;
    private final SessionPaymentRepository sessionPaymentRepository;
    private final PayPalPayoutGateway payPalPayoutGateway;
    private final PayoutRepository payoutRepository;

    public PayoutService(
            PayPalLinkRepository payPalLinkRepository,
            SessionPaymentRepository sessionPaymentRepository,
            PayPalPayoutGateway payPalPayoutGateway,
            PayoutRepository payoutRepository
    ) {
        this.payPalLinkRepository = payPalLinkRepository;
        this.sessionPaymentRepository = sessionPaymentRepository;
        this.payPalPayoutGateway = payPalPayoutGateway;
        this.payoutRepository = payoutRepository;
    }

    @Override
    public void triggerMonthlyPayout(String tutorId, PayoutResultCallback callback) {
        String previousMonth = YearMonth.now().minusMonths(1).toString();

        payPalLinkRepository.getPayPalEmail(tutorId, new PayPalLinkRepository.FetchEmailCallback() {
            @Override
            public void onResult(String email) {
                if (email == null || email.trim().isEmpty()) {
                    callback.onMissingPayPalAccount();
                    return;
                }
                fetchSessionsAndPay(tutorId, email, previousMonth, callback);
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Failed to fetch PayPal email for tutor " + tutorId, error);
                callback.onFailure(error);
            }
        });
    }

    private void fetchSessionsAndPay(String tutorId, String paypalEmail,
                                     String month, PayoutResultCallback callback) {
        sessionPaymentRepository.getPendingPayouts(tutorId, month,
                new SessionPaymentRepository.FetchCallback() {
                    @Override
                    public void onSuccess(List<SessionPayment> sessions) {
                        if (sessions.isEmpty()) {
                            // No sessions to pay out — not an error
                            callback.onSuccess(null);
                            return;
                        }
                        double total = sessions.stream()
                                .mapToDouble(SessionPayment::getAmountCAD)
                                .sum();
                        String note = "DalTutor payout for " + month;
                        dispatchPayout(tutorId, paypalEmail, total, month,
                                sessions.size(), callback);
                    }

                    @Override
                    public void onError(Exception error) {
                        Log.e(TAG, "Failed to fetch sessions for tutor " + tutorId, error);
                        callback.onFailure(error);
                    }
                });
    }

    private void dispatchPayout(String tutorId, String paypalEmail, double total,
                                String month, int sessionCount,
                                PayoutResultCallback callback) {
        String note = "DalTutor payout for " + month;
        payPalPayoutGateway.sendPayout(paypalEmail, total, note,
                new PayPalPayoutGateway.GatewayCallback() {
                    @Override
                    public void onSuccess(String batchId) {
                        persistRecord(tutorId, total, month, sessionCount,
                                STATUS_SUCCESS, callback);
                    }

                    @Override
                    public void onFailure(Exception error) {
                        Log.e(TAG, "PayPal payout failed for tutor " + tutorId, error);
                        persistRecord(tutorId, total, month, sessionCount,
                                STATUS_FAILED, callback);
                        callback.onFailure(error);
                    }
                });
    }

    private void persistRecord(String tutorId, double total, String month,
                               int sessionCount, String status,
                               PayoutResultCallback callback) {
        String paymentId = UUID.randomUUID().toString();
        TutorPayout record = new TutorPayout(
                paymentId, tutorId, month, total, status,
                System.currentTimeMillis(), sessionCount
        );
        payoutRepository.savePayout(record, new PayoutRepository.SaveCallback() {
            @Override
            public void onSuccess() {
                if (STATUS_SUCCESS.equals(status)) {
                    callback.onSuccess(paymentId);
                }
                // failed path already called callback.onFailure in dispatchPayout
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Failed to persist payout record for tutor " + tutorId, error);
                // best-effort: money was (or wasn't) sent; report whatever we know
                if (STATUS_SUCCESS.equals(status)) {
                    callback.onSuccess(paymentId);
                }
            }
        });
    }
}