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

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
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
        navigateToTutorialSearch.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, TutorialSearchActivity.class);
            startActivity(intent);
        });

        // --- New code for Notification UI Tests ---

        Button bellBtn = findViewById(R.id.notificationBellIcon);
        bellBtn.setOnClickListener(v -> {
            // NOTE: NotificationListActivity will be red, this is normal!
            Intent intent = new Intent(StudentDashboardActivity.this, NotificationListActivity.class);
            startActivity(intent);
        });

        Button settingsBtn = findViewById(R.id.settingsButton);
        settingsBtn.setOnClickListener(v -> {
            // NOTE: SettingsActivity will be red, this is normal!
            Intent intent = new Intent(StudentDashboardActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}