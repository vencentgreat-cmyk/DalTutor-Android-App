package com.example.daltutor.ui;

import android.os.Bundle;

import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.data.FirebaseTutorialRegistration;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class TutorialDetailActivity extends AppCompatActivity {
    private final String tutorialID = "-OnXk0SP1bFXSt_fMxyM"; // tutorialID will be gotten when merged with US2

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_detail);

        Button registerButton = findViewById(R.id.tutorialRegisterButton);

        FirebaseAuthRepository authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

//        //FOR TESTING PURPOSES ONLY
//        authRepository.signIn("user1@test.com", "Password1", new AuthRepository.AuthCallback() {
//            @Override
//            public void onSuccess(String userId) {
//                Toast.makeText(TutorialDetailActivity.this, "Logged In", Toast.LENGTH_LONG).show();
//            }
//
//            @Override
//            public void onFailure(String error) {
//            }
//        });

        FirebaseTutorialRegistration tutorialRegistration = new FirebaseTutorialRegistration(
                this,
                tutorialID,
                authRepository.getCurrentUserId()
        );

        registerButton.setOnClickListener(v ->
            tutorialRegistration.register(result ->
                    Toast.makeText(this, result, Toast.LENGTH_LONG).show()
            )
        );

    }
}
