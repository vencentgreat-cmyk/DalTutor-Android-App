package com.example.daltutor.ui;

import static com.example.daltutor.R.*;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import android.content.Intent;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.auth.AuthRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Dashboard activity for authenticated tutors.
 * Provides navigation to create a tutorial session and the ability to log out.
 * The back button is disabled to prevent unauthenticated users from navigating back.
 */
public class TutorDashboardActivity extends AppCompatActivity {

    /**
     * Sets up the dashboard layout, disables the back button, and wires up
     * the logout and create tutorial buttons.
     *
     * @param savedInstanceState saved state bundle from a previous instance, if any
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AuthRepository authRepository;
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tutor_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        // Disable the back button so tutors cannot navigate back to the login screen
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // blocks back button
            }
        });

        Button logoutBtn = findViewById(R.id.btnLogout);

        // Sign out and return to the landing screen, clearing the back stack
        logoutBtn.setOnClickListener(v -> {
            authRepository.signOut();

            Intent intent = new Intent(TutorDashboardActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button createTutorialBtn = findViewById(R.id.create_tutorial_button);

        // Navigate to the tutorial creation screen, clearing the back stack
        createTutorialBtn.setOnClickListener(v -> {
            Intent intent = new Intent(TutorDashboardActivity.this, CreateTutorialActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}