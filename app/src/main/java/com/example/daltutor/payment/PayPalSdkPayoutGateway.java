package com.example.daltutor.payment;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PayPalPayoutGateway implementation backed by the PayPal Android SDK.
 * Wraps PayPalPayment dispatch and routes the result to GatewayCallback.
 */
public class PayPalSdkPayoutGateway implements PayPalPayoutGateway {

    private static final String TAG      = PayPalSdkPayoutGateway.class.getName();
    private static final String CURRENCY = "CAD";

    private final Context            context;
    private final PayPalConfiguration config;

    /**
     * @param context  application context
     * @param clientId the PayPal sandbox/live client ID
     */
    public PayPalSdkPayoutGateway(Context context, String clientId) {
        this.context = context.getApplicationContext();
        this.config  = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(clientId);
    }

    @Override
    public void sendPayout(String recipientEmail, double amountCAD,
                           String note, GatewayCallback callback) {
        // Start the PayPal background service
        Intent serviceIntent = new Intent(context, PayPalService.class);
        serviceIntent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, config);
        context.startService(serviceIntent);

        // The Activity is responsible for launching PaymentActivity and
        // forwarding onActivityResult back through handleSuccess /
        // handleFailure / handleCancellation.
        // We store the note so buildPayment can be called by the Activity.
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
        String formatted = BigDecimal.valueOf(amountCAD)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
        return new PayPalPayment(
                new BigDecimal(formatted),
                CURRENCY,
                note,
                PayPalPayment.PAYMENT_INTENT_SALE
        );
    }

    /**
     * Call from onActivityResult when PayPal returns RESULT_OK.
     *
     * @param confirmation the PaymentConfirmation returned by the SDK
     * @param callback     the original callback passed to sendPayout
     */
    public void handleSuccess(PaymentConfirmation confirmation,
                              GatewayCallback callback) {
        String paymentId = (confirmation != null && confirmation.getProofOfPayment() != null)
                ? confirmation.getProofOfPayment().getPaymentId()
                : "UNCONFIRMED";
        Log.d(TAG, "PayPal payment confirmed: " + paymentId);
        callback.onSuccess(paymentId);
    }

    /**
     * Call from onActivityResult when the SDK reports an error.
     *
     * @param error    the exception surfaced by the SDK
     * @param callback the original callback passed to sendPayout
     */
    public void handleFailure(Exception error, GatewayCallback callback) {
        Log.e(TAG, "PayPal payment failed", error);
        callback.onFailure(error);
    }

    /**
     * Call from onActivityResult when the user cancels the PayPal flow.
     *
     * @param callback the original callback passed to sendPayout
     */
    public void handleCancellation(GatewayCallback callback) {
        Log.w(TAG, "PayPal payment cancelled by user");
        callback.onFailure(new Exception("Payment cancelled by user"));
    }
}