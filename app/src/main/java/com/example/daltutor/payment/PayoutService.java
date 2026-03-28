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
    static final String STATUS_FAILED = "FAILED";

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
        // TODO
    }

    private void fetchSessionsAndPay(String tutorId, String paypalEmail,
                                     String month, PayoutResultCallback callback) {
        // TODO
    }

    private void dispatchPayout(String tutorId, String paypalEmail, double total,
                                String month, int sessionCount,
                                PayoutResultCallback callback) {
        // TODO
    }

    private void persistRecord(String tutorId, double total, String month,
                               int sessionCount, String status,
                               PayoutResultCallback callback) {
        // TODO
    }
}