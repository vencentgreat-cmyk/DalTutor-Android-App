package com.example.daltutor.ui;

import static com.example.daltutor.R.*;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import android.content.Intent;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.payment.PayoutNotificationManager;
import com.example.daltutor.payment.PayoutScheduler;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Dashboard for tutors. Handles logout, blocks back navigation,
 * and provides navigation to the tutor's session list.
 */
public class TutorDashboardActivity extends AppCompatActivity {

    /**
     * Sets up logout behaviour, disables back navigation, and wires up
     * the view sessions button to navigate to SessionListActivity.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tutor_dashboard);

        // Check for notifications permissions
        PayoutNotificationManager pnm = new PayoutNotificationManager(this);

        // Create payout scheduler
        PayoutScheduler.schedule(getApplicationContext());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        AuthRepository authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // blocks back button
            }
        });

        Button logoutBtn = findViewById(R.id.btnLogout);
        logoutBtn.setOnClickListener(v -> {
            authRepository.signOut();
            // logout user
            Intent intent = new Intent(TutorDashboardActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button createTutorialBtn = findViewById(R.id.create_tutorial_button);

        // navigate to the tutorial creation screen
        createTutorialBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TutorDashboardActivity.this, CreateTutorialActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button viewSessionsBtn = findViewById(R.id.btnViewSession);
        viewSessionsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TutorDashboardActivity.this, SessionListActivity.class);
            startActivity(intent);
        });

        Button payoutActivityBtn = findViewById(R.id.payout_activity_button);
        payoutActivityBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TutorDashboardActivity.this, PayoutHistoryActivity.class);
            startActivity(intent);
        });

        Button linkPayPalActivityBtn = findViewById(id.link_paypal_btn);
        linkPayPalActivityBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TutorDashboardActivity.this, LinkPayPalActivity.class);
            startActivity(intent);
        });

//        Button debugPayoutActivityBtn = findViewById(id.debug_payout_btn);
//        debugPayoutActivityBtn.setOnClickListener(v -> {
//            Intent intent = new Intent(TutorDashboardActivity.this, DebugPayoutActivity.class);
//            startActivity(intent);
//        });
    }
}