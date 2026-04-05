package com.example.daltutor.payment;

import static android.app.Activity.RESULT_OK;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.model.SessionPayment;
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
    private final PayPalConfiguration payPalConfig;
    private final AppCompatActivity activity;
    private final FirebaseSessionPaymentRepository paymentRepository;
    private final FirebaseTutorialRepository tutorialRepository;
    private BigDecimal amount;
    private String studentId;
    private String sessionId;

    /**
     * Constructs a PayPalManager with default sandbox configuration and Firebase repositories.
     *
     * @param activity the host activity used to launch the PayPal payment flow
     * @param callback the callback to receive payment results
     */
    public PayPalManager(AppCompatActivity activity, PaymentCallback callback) {
        this(activity, callback, new PayPalConfiguration()
                        .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                        .clientId("AY_YKOJ6crhZvH3_2cPg5KNzF9JgzsnVv6dQUFcctDEO1To6ZrM6C07wn1ZEwl1PFMwS94bSgqP0slSc"),
                new FirebaseSessionPaymentRepository(),
                new FirebaseTutorialRepository());
    }

    /**
     * Constructs a PayPalManager with injected dependencies.
     *
     * @param activity the host activity used to launch the PayPal payment flow
     * @param callback the callback to receive payment results
     * @param config the PayPal SDK configuration to use
     * @param paymentRepository repository for persisting session payment records
     * @param tutorialRepository repository for resolving the tutor associated with a session
     */
    public PayPalManager(
            AppCompatActivity activity,
            PaymentCallback callback,
            PayPalConfiguration config,
            FirebaseSessionPaymentRepository paymentRepository,
            FirebaseTutorialRepository tutorialRepository
    ) {
        this.callback = callback;
        this.activity = activity;
        this.payPalConfig = config;
        this.paymentRepository = paymentRepository;
        this.tutorialRepository = tutorialRepository;

        this.amount = BigDecimal.valueOf(0);
        this.studentId = "studentId";
        this.sessionId = "sessionId";

        initActivityLauncher();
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

                        paymentSuccess(confirmation, studentId, amount.doubleValue());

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

    private void paymentSuccess(PaymentConfirmation confirmation, String studentId, double amount) {
        if (confirmation != null) {
            try {
                String paymentDetails = confirmation.toJSONObject().toString(4);
                Log.i(TAG, paymentDetails);

                JSONObject payObj = new JSONObject(paymentDetails).getJSONObject("response");
                String payID = payObj.getString("id");
                String state = payObj.getString("state");
                String[] dateParts = payObj.getString("create_time").split("-");
                String date = dateParts[0] + "-" + dateParts[1];

                if (callback != null) {
                    tutorialRepository.fetchTutorForTutorial(sessionId, new TutorialRepository.TutorCallback() {
                        @Override
                        public void onSuccess(String tutorId) {
                            SessionPayment payment = new SessionPayment(sessionId,
                                    tutorId,
                                    studentId,
                                    amount,
                                    date);
                            paymentRepository.recordSessionPayment(payment, new SessionPaymentRepository.SaveCallback() {
                                @Override
                                public void onSuccess() {
                                    Log.i(TAG, "SessionPayment saved successfully");
                                    callback.onSuccess(payID, state);
                                }

                                @Override
                                public void onError(Exception error) {
                                    Log.e(TAG, "SessionPayment failed to save");
                                    callback.onError(error);
                                }
                            });
                        }

                        @Override
                        public void onFailure(Exception e) {
                            callback.onError(e);
                        }
                    });
                }

            } catch (JSONException e) {
                Log.e(TAG, "JSON error", e);

                if (callback != null) {
                    callback.onError(e);
                }
            }
        }
    }

    /**
     * Launches the PayPal payment flow for the given session.
     *
     * @param amount the payment amount in CAD
     * @param studentId the ID of the student making the payment
     * @param sessionId the ID of the session being paid for
     */
    public void processPayment(BigDecimal amount, String studentId, String sessionId) {
        final PayPalPayment payPalPayment = new PayPalPayment(
                amount, "CAD", "Purchase Goods", PayPalPayment.PAYMENT_INTENT_SALE);

        this.amount = amount;
        this.studentId = studentId;
        this.sessionId = sessionId;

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