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

public class TutorDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tutor_dashboard);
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
            // Display the list of sessions owned by the tutor
            Intent intent = new Intent(TutorDashboardActivity.this, SessionListActivity.class);
            startActivity(intent);
        });
    }
}