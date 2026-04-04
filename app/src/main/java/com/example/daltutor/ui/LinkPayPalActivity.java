package com.example.daltutor.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.payment.FirebasePayPalLinkRepository;
import com.example.daltutor.payment.PayPalLinkRepository;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Allows a tutor to enter and save their PayPal email address.
 */
public class LinkPayPalActivity extends AppCompatActivity {

    private EditText inputEmail;
    private Button btnSave;
    private TextView textStatus;
    private ProgressBar progress;
    private PayPalLinkRepository linkRepository;
    private String currentTutorId;
    private static PayPalLinkRepository testRepository = null;

    /**
     * Sets a test repository to be injected instead of the real Firebase implementation.
     * Should only be called from tests.
     *
     * @param repository the mock or fake repository to inject, or null to clear it
     */
    public static void setTestRepository(PayPalLinkRepository repository) {
        testRepository = repository;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_link_paypal);

        inputEmail  = findViewById(R.id.input_paypal_email);
        btnSave     = findViewById(R.id.btn_save_paypal);
        textStatus  = findViewById(R.id.text_status);
        progress    = findViewById(R.id.progress_saving);

        if (testRepository != null) {
            linkRepository = testRepository;
        } else {
            linkRepository = new FirebasePayPalLinkRepository();
        }

        String intentId = getIntent().getStringExtra("TUTOR_ID");
        if (intentId != null) {
            currentTutorId = intentId;
        } else {
            FirebaseAuthRepository authRepository = new FirebaseAuthRepository(
                    FirebaseAuth.getInstance(),
                    FirebaseDatabase.getInstance(),
                    this
            );
            currentTutorId = authRepository.getCurrentUserId();
        }

        btnSave.setOnClickListener(v -> onSaveClicked());
    }

    private void onSaveClicked() {
        String email = inputEmail.getText().toString().trim();

        if (email.isEmpty()) {
            showStatus(getString(R.string.error_email_empty));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showStatus(getString(R.string.error_email_invalid));
            return;
        }

        if (currentTutorId == null) {
            showStatus(getString(R.string.error_not_signed_in));
            return;
        }

        setLoading(true);

        linkRepository.savePayPalEmail(currentTutorId, email, new PayPalLinkRepository.LinkCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    setLoading(false);
                    showStatus(getString(R.string.paypal_linked_success));
                    btnSave.setEnabled(false);
                });
            }

            @Override
            public void onFailure(Exception error) {
                runOnUiThread(() -> {
                    setLoading(false);
                    showStatus(getString(R.string.error_save_failed));
                });
            }
        });
    }

    private void showStatus(String message) {
        textStatus.setText(message);
        textStatus.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean isLoading) {
        progress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!isLoading);
    }
}