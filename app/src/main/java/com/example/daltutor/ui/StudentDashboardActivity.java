package com.example.daltutor.ui;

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
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Dashboard for students. Handles logout, blocks back navigation,
 * and provides a placeholder session card for UI testing.
 */
public class StudentDashboardActivity extends AppCompatActivity {

    /**
     * Sets up logout behaviour, disables back navigation, and wires up the placeholder
     * session card, which uses fake data to navigate to TutorialDetailActivity without
     * a real Firebase fetch.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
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


//        Button dummySessionCard = findViewById(R.id.session_card_item);
//        if (dummySessionCard != null) {
//            dummySessionCard.setOnClickListener(v -> {
//                //fake data so it doesn't crash trying to fetch "tutorial_001"
//                TutorialDetailActivity.setUseFakeDataForTests(true);
//
//                Intent intent = new Intent(StudentDashboardActivity.this, TutorialDetailActivity.class);
//                intent.putExtra("SESSION_ID", "tutorial_001");
//                startActivity(intent);
//            });
//        }
    }
}