package com.example.daltutor.ui;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Dashboard screen for logged-in students. Provides navigation to tutorial search,
 * user preferences, notifications, and settings. Blocks the back button to prevent
 * returning to the auth flow, and handles logout.
 */
public class StudentDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_dashboard);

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
            Intent intent = new Intent(StudentDashboardActivity.this, LandingActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button navigateToTutorialSearch = findViewById(R.id.search_tutorials_btn);
        if (navigateToTutorialSearch != null) {
            navigateToTutorialSearch.setOnClickListener(v -> {
                Intent intent = new Intent(StudentDashboardActivity.this, TutorialSearchActivity.class);
                startActivity(intent);
            });
        }

        Button preferencesBtn = findViewById(R.id.btn_preferences);
        if (preferencesBtn != null) {
            preferencesBtn.setOnClickListener(v -> {
                Intent intent = new Intent(StudentDashboardActivity.this, UserPreferencesActivity.class);
                startActivity(intent);
            });
        }

        Button bellBtn = findViewById(R.id.notificationBellIcon);
        if (bellBtn != null) {
            bellBtn.setOnClickListener(v -> {
                Intent intent = new Intent(StudentDashboardActivity.this, NotificationListActivity.class);
                startActivity(intent);
            });
        }

        Button settingsBtn = findViewById(R.id.settingsButton);
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(v -> {
                Intent intent = new Intent(StudentDashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }
    }
}