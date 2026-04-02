package com.example.daltutor.payment;

import android.content.Context;

import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PaymentConfirmation;

/**
 * PayPalPayoutGateway implementation backed by the PayPal Android SDK.
 * Wraps PayPalPayment dispatch and routes the result to GatewayCallback.
 */
public class PayPalSdkPayoutGateway implements PayPalPayoutGateway {

    // TODO initialize vars
    private final Context context = null;
    private final String  clientId = null;

    /**
     * @param context  application context
     * @param clientId the PayPal sandbox/live client ID
     */
    public PayPalSdkPayoutGateway(Context context, String clientId) {
        // TODO
    }

    @Override
    public void sendPayout(String recipientEmail, double amountCAD,
                           String note, GatewayCallback callback) {
        // TODO
    }

    /**
     * Builds a PayPalPayment for the given amount and note.
     * Call this from your Activity to get the Intent extra for PaymentActivity.
     *
     * @param amountCAD payout amount in CAD
     * @param note      short description shown to the payer
     * @return a configured PayPalPayment
     */
    public PayPalPayment buildPayment(double amountCAD, String note) {
        // TODO
        return null;
    }

    /**
     * Call from onActivityResult when PayPal returns RESULT_OK.
     *
     * @param confirmation the PaymentConfirmation returned by the SDK
     * @param callback     the original callback passed to sendPayout
     */
    public void handleSuccess(PaymentConfirmation confirmation,
                              GatewayCallback callback) {
        // TODO
        callback.onSuccess(null);
    }

    /**
     * Call from onActivityResult when the SDK reports an error.
     *
     * @param error    the exception surfaced by the SDK
     * @param callback the original callback passed to sendPayout
     */
    public void handleFailure(Exception error, GatewayCallback callback) {
        // TODO
        callback.onFailure(null);
    }

    /**
     * Call from onActivityResult when the user cancels the PayPal flow.
     *
     * @param callback the original callback passed to sendPayout
     */
    public void handleCancellation(GatewayCallback callback) {
        // TODO
        callback.onFailure(null);
    }
}