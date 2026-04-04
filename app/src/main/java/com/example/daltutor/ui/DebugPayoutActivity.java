package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.payment.PayPalPayoutGateway;
import com.example.daltutor.payment.PayPalSdkPayoutGateway;

/**
 * Scratch activity for manually testing the PayPal payout call.
 * Enter a sandbox recipient email and amount, press Send, see the result.
 */
public class DebugPayoutActivity extends AppCompatActivity {

    private EditText inputEmail;
    private EditText inputAmount;
    private TextView outputLog;
    private ScrollView scroll;

    private final PayPalSdkPayoutGateway gateway =
            new PayPalSdkPayoutGateway(null, null);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug_payout);

        inputEmail  = findViewById(R.id.input_email);
        inputAmount = findViewById(R.id.input_amount);
        outputLog   = findViewById(R.id.output_log);
        scroll      = findViewById(R.id.scroll);
        Button btn  = findViewById(R.id.btn_send);

        btn.setOnClickListener(v -> sendPayout());
    }

    private void sendPayout() {
        String email  = inputEmail.getText().toString().trim();
        String amtStr = inputAmount.getText().toString().trim();

        if (email.isEmpty() || amtStr.isEmpty()) {
            log("Fill in both fields first.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
        } catch (NumberFormatException e) {
            log("Invalid amount.");
            return;
        }

        log("Sending $" + amtStr + " CAD to " + email + " ...");

        gateway.sendPayout(email, amount, "DalTutor debug payout",
                new PayPalPayoutGateway.GatewayCallback() {
                    @Override
                    public void onSuccess(String batchId) {
                        log("Success! batchId: " + batchId);
                    }

                    @Override
                    public void onFailure(Exception error) {
                        log("Failed: " + error.getMessage());
                    }
                });
    }

    private void log(String msg) {
        runOnUiThread(() -> {
            outputLog.append(msg + "\n\n");
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        });
    }
}