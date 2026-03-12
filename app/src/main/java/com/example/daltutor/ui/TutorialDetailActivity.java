package com.example.daltutor.ui;

import android.os.Bundle;

import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.data.FirebaseTutorialRegistration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class TutorialDetailActivity extends AppCompatActivity {
    private String tutorialID; // tutorialID will be gotten when merged with US2
    private Button registerButton;
    private FirebaseAuthRepository authRepository;
    private FirebaseTutorialRegistration tutorialRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_detail);

        registerButton = findViewById(R.id.tutorialRegisterButton);

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        registerButton.setOnClickListener(v -> {
            tutorialRegistration = new FirebaseTutorialRegistration(tutorialID, authRepository.getCurrentUserId());
            tutorialRegistration.register();
            // TODO: Add error message and success message Toast's
        });
    }
}
