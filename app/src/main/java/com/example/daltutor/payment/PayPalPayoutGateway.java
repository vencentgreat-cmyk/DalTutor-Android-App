package com.example.daltutor.payment;

/**
 * Abstraction over the PayPal Payouts API.
 * The concrete implementation should call a backend endpoint that holds
 * the OAuth credentials — credentials must not live on-device.
 */
public interface PayPalPayoutGateway {

    /**
     * @param recipientEmail the tutor's PayPal email address
     * @param amountCAD      the amount to send in CAD
     * @param note           a human-readable note attached to the payout
     * @param callback       receives the result
     */
    void sendPayout(String recipientEmail, double amountCAD, String note,
                    GatewayCallback callback);

    interface GatewayCallback {
        /** @param batchId the PayPal batch ID returned on acceptance */
        void onSuccess(String batchId);
        /** @param error the cause of the failure */
        void onFailure(Exception error);
    }
}