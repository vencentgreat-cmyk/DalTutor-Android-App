package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.payment.FirebasePayPalLinkRepository;
import com.example.daltutor.payment.FirebasePayoutRepository;
import com.example.daltutor.payment.FirebaseSessionPaymentRepository;
import com.example.daltutor.payment.PayPalPayoutGateway;
import com.example.daltutor.payment.PayPalSdkPayoutGateway;
import com.example.daltutor.payment.PayoutService;
import com.example.daltutor.payment.PayoutServiceInterface;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Debug activity for testing the PayPal payout integration.
 */
public class DebugPayoutActivity extends AppCompatActivity {

    private EditText inputEmail;
    private EditText inputAmount;
    private TextView outputLog;
    private ScrollView scroll;

    private final PayPalSdkPayoutGateway gateway =
            new PayPalSdkPayoutGateway(null, null);

    private PayoutServiceInterface payoutService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug_payout);

        inputEmail  = findViewById(R.id.input_email);
        inputAmount = findViewById(R.id.input_amount);
        outputLog   = findViewById(R.id.output_log);
        scroll      = findViewById(R.id.scroll);

        payoutService = new PayoutService(
                new FirebasePayPalLinkRepository(),
                new FirebaseSessionPaymentRepository(),
                gateway,
                new FirebasePayoutRepository()
        );

        findViewById(R.id.btn_gateway_test).setOnClickListener(v -> runGatewayTest());
        findViewById(R.id.btn_full_flow).setOnClickListener(v -> runFullFlow());
    }

    private void runGatewayTest() {
        String email  = inputEmail.getText().toString().trim();
        String amtStr = inputAmount.getText().toString().trim();

        if (email.isEmpty() || amtStr.isEmpty()) {
            log("Fill in email and amount first.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
        } catch (NumberFormatException e) {
            log("Invalid amount.");
            return;
        }

        log("[Gateway] Sending $" + amtStr + " CAD to " + email + " ...");

        gateway.sendPayout(email, amount, "DalTutor gateway test",
                new PayPalPayoutGateway.GatewayCallback() {
                    @Override
                    public void onSuccess(String batchId) {
                        log("[Gateway] Accepted — batchId: " + batchId);
                    }

                    @Override
                    public void onFailure(Exception error) {
                        log("[Gateway] Failed: " + error.getMessage());
                    }
                });
    }
    private void runFullFlow() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            log("[Full flow] No user logged in — sign in first.");
            return;
        }

        String tutorId = user.getUid();
        log("[Full flow] Starting for tutorId: " + tutorId);
        log("[Full flow] Fetching PayPal email + sessions from Firebase...");

        payoutService.triggerMonthlyPayout(tutorId,
                new PayoutServiceInterface.PayoutResultCallback() {
                    @Override
                    public void onSuccess(String payoutId) {
                        if (payoutId != null) {
                            log("[Full flow] Complete — payoutId: " + payoutId);
                            log("Check Firebase: payments/" + tutorId);
                            log("Check PayPal sandbox dashboard for the batch.");
                        } else {
                            log("[Full flow] No sessions found for last month.");
                            log("Re-running with a mocked $9.99 session...");
                            runMockFallback(tutorId);
                        }
                    }

                    @Override
                    public void onMissingPayPalAccount() {
                        log("[Full flow] No PayPal email linked for this tutor.");
                        log("Add one in the app before testing.");
                    }

                    @Override
                    public void onFailure(Exception error) {
                        log("[Full flow] Failed: " + error.getMessage());
                    }
                });
    }

    /**
     * Fallback used when no real sessions exist for the previous month.
     * Bypasses session and email Firebase lookups and calls PayPal directly
     * using the sandbox email typed in the gateway test field above.
     *
     * @param tutorId the logged-in tutor's UID, used only for logging
     */
    private void runMockFallback(String tutorId) {
        String email = inputEmail.getText().toString().trim();
        if (email.isEmpty()) {
            log("[Mock] Fill in the sandbox receiver email above, then retry.");
            return;
        }

        double mockAmount = 9.99;
        log("[Mock] Sending $" + mockAmount + " CAD to " + email);

        gateway.sendPayout(email, mockAmount, "DalTutor mock session payout",
                new PayPalPayoutGateway.GatewayCallback() {
                    @Override
                    public void onSuccess(String batchId) {
                        log("[Mock] PayPal accepted — batchId: " + batchId);
                        log("PayPal works. Firebase record was NOT persisted.");
                        log("Seed real sessions to test the full flow.");
                    }

                    @Override
                    public void onFailure(Exception error) {
                        log("[Mock] Failed: " + error.getMessage());
                    }
                });
    }

    private void log(String msg) {
        runOnUiThread(() -> {
            outputLog.append(msg + "\n");
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        });
    }
}