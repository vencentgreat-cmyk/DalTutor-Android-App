package com.example.daltutor.payment;

import android.util.Base64;
import android.util.Log;

import com.example.daltutor.BuildConfig;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * PayPalPayoutGateway implementation that calls the PayPal Payouts API directly.
 * Uses sandbox credentials — for a real app, credentials must live server-side.
 */
public class PayPalSdkPayoutGateway implements PayPalPayoutGateway {

    private static final String TAG = PayPalSdkPayoutGateway.class.getName();
    private static final String CURRENCY = "CAD";

    private static final String CLIENT_ID =
            "AY_YKOJ6crhZvH3_2cPg5KNzF9JgzsnVv6dQUFcctDEO1To6ZrM6C07wn1ZEwl1PFMwS94bSgqP0slSc";
    private static final String PRIVATE = BuildConfig.PAYPAL_SECRET;

    private static final String BASE_URL =
            "https://api-m.sandbox.paypal.com";

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * Constructs a PayPalSdkPayoutGateway. Context and clientId are unused but
     * kept for signature compatibility.
     *
     * @param context unused, retained for compatibility
     * @param clientId unused, retained for compatibility
     */
    public PayPalSdkPayoutGateway(Object context, String clientId) {
        // context/clientId kept for signature compatibility — not needed for direct calls
    }

    /**
     * Fetches a short-lived OAuth access token from PayPal.
     *
     * @return the access token string
     */
    private String getAccessToken() throws IOException, JSONException {
        String keyPair = CLIENT_ID + ":" + PRIVATE;
        String encoded = Base64.encodeToString(
                keyPair.getBytes(), Base64.NO_WRAP);

        Request request = new Request.Builder()
                .url(BASE_URL + "/v1/oauth2/token")
                .addHeader("Authorization", "Basic " + encoded)
                .addHeader("Accept", "application/json")
                .post(new FormBody.Builder()
                        .add("grant_type", "client_credentials")
                        .build())
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException("Token request failed: " + body);
            }
            return new JSONObject(body).getString("access_token");
        }
    }

    /**
     * Dispatches a payout to a recipient's PayPal account via the Payouts API.
     * Runs on a background thread. Calls onSuccess with the batch ID, or onFailure on error.
     *
     * @param recipientEmail the PayPal email of the recipient
     * @param amountCAD the amount to send in Canadian dollars
     * @param note a short description included in the payout notification
     * @param callback called with the payout batch ID on success, or an exception on failure
     */
    @Override
    public void sendPayout(String recipientEmail, double amountCAD,
                           String note, GatewayCallback callback) {
        executor.execute(() -> {
            try {
                String token = getAccessToken();

                String formatted = BigDecimal.valueOf(amountCAD)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString();

                JSONObject amount = new JSONObject()
                        .put("value", formatted)
                        .put("currency", CURRENCY);

                JSONObject item = new JSONObject()
                        .put("recipient_type", "EMAIL")
                        .put("receiver", recipientEmail)
                        .put("amount", amount)
                        .put("note", note)
                        .put("purpose", "SERVICES");

                JSONObject batchHeader = new JSONObject()
                        .put("email_subject", "Your DalTutor payout is on the way")
                        .put("email_message", note)
                        .put("recipient_type", "EMAIL");

                JSONObject payload = new JSONObject()
                        .put("sender_batch_header", batchHeader)
                        .put("items", new org.json.JSONArray().put(item));

                Request request = new Request.Builder()
                        .url(BASE_URL + "/v1/payments/payouts")
                        .addHeader("Authorization", "Bearer " + token)
                        .post(RequestBody.create(
                                payload.toString(),
                                MediaType.get("application/json")))
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    String body = response.body().string();
                    if (!response.isSuccessful()) {
                        throw new IOException("Payout request failed: " + body);
                    }
                    String batchId = new JSONObject(body)
                            .getJSONObject("batch_header")
                            .getString("payout_batch_id");
                    Log.d(TAG, "Payout accepted, batchId: " + batchId);
                    callback.onSuccess(batchId);
                }

            } catch (Exception e) {
                Log.e(TAG, "Payout failed", e);
                callback.onFailure(e);
            }
        });
    }

    /**
     * Builds a PayPalPayment for the student-side payment UI flow.
     *
     * @param amountCAD the payment amount in Canadian dollars
     * @param note a short description shown to the payer
     * @return a configured PayPalPayment ready to launch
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
     * Handles a successful SDK payment confirmation.
     *
     * @param confirmation the PaymentConfirmation returned by the SDK
     * @param callback the callback to notify with the payment ID
     */
    public void handleSuccess(PaymentConfirmation confirmation,
                              GatewayCallback callback) {
        String paymentId = (confirmation != null
                && confirmation.getProofOfPayment() != null)
                ? confirmation.getProofOfPayment().getPaymentId()
                : "UNCONFIRMED";
        Log.d(TAG, "PayPal payment confirmed: " + paymentId);
        callback.onSuccess(paymentId);
    }

    /**
     * Handles a failed SDK payment.
     *
     * @param error the exception surfaced by the SDK
     * @param callback the callback to notify with the failure
     */
    public void handleFailure(Exception error, GatewayCallback callback) {
        Log.e(TAG, "PayPal payment failed", error);
        callback.onFailure(error);
    }

    /**
     * Handles a payment cancelled by the user.
     *
     * @param callback the callback to notify with a cancellation exception
     */
    public void handleCancellation(GatewayCallback callback) {
        Log.w(TAG, "PayPal payment cancelled by user");
        callback.onFailure(new Exception("Payment cancelled by user"));
    }
}