package com.example.daltutor.payment;

import static android.app.Activity.RESULT_OK;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

/**
 * Handles PayPal payment integration for the app.
 * Responsible for configuring the PayPal SDK, launching the payment flow,
 * and returning results through a callback.
 */
public class PayPalManager {

    private static final String TAG = PayPalManager.class.getName();

    private final PaymentCallback callback;
    private ActivityResultLauncher<Intent> activityResultLauncher;
    private PayPalConfiguration payPalConfig;
    private final AppCompatActivity activity;

    public PayPalManager(AppCompatActivity activity, PaymentCallback callback) {
        this(activity, callback, new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId("YOUR_CLIENT_ID"));
    }

    public PayPalManager(
            AppCompatActivity activity,
            PaymentCallback callback,
            PayPalConfiguration config
    ) {
        this.callback = callback;
        this.activity = activity;
        this.payPalConfig = config;

        initActivityLauncher();
    }

    private void configPayPal() {
        String PAYPAL_CLIENT_ID = "AY_YKOJ6crhZvH3_2cPg5KNzF9JgzsnVv6dQUFcctDEO1To6ZrM6C07wn1ZEwl1PFMwS94bSgqP0slSc";
        payPalConfig = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(PAYPAL_CLIENT_ID);
    }

    private void initActivityLauncher() {
        activityResultLauncher = activity.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        PaymentConfirmation confirmation = null;

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            confirmation = result.getData().getParcelableExtra(
                                    PaymentActivity.EXTRA_RESULT_CONFIRMATION,
                                    PaymentConfirmation.class
                            );
                        }

                        if (confirmation != null) {
                            try {
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                Log.i(TAG, paymentDetails);

                                JSONObject payObj = new JSONObject(paymentDetails);
                                String payID = payObj.getJSONObject("response").getString("id");
                                String state = payObj.getJSONObject("response").getString("state");

                                if (callback != null) {
                                    callback.onSuccess(payID, state);
                                }

                            } catch (JSONException e) {
                                Log.e(TAG, "JSON error", e);

                                if (callback != null) {
                                    callback.onError(e);
                                }
                            }
                        }

                    } else if (result.getResultCode() == PaymentActivity.RESULT_EXTRAS_INVALID) {
                        Log.d(TAG, "Launcher Result Invalid");

                        if (callback != null) {
                            callback.onError(new Exception("Invalid payment extras"));
                        }

                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        Log.d(TAG, "Launcher Result Cancelled");

                        if (callback != null) {
                            callback.onCancel();
                        }
                    }
                }
        );
    }

    /**
     * Starts a PayPal payment with the specified amount in CAD.
     *
     * @param amount the payment amount to charge
     */
    public void processPayment(BigDecimal amount) {
        final PayPalPayment payPalPayment = new PayPalPayment(
                amount, "CAD", "Purchase Goods", PayPalPayment.PAYMENT_INTENT_SALE);

        // Create PayPal Payment activity intent
        final Intent intent = new Intent(activity, PaymentActivity.class);
        // Adding PayPal configuration to the intent
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfig);
        // Adding PayPal payment to the intent
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
        // Starting Activity Request launcher
        activityResultLauncher.launch(intent);
    }

}
