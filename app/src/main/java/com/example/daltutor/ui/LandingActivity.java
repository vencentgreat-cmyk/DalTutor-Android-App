package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.data.SearchResult;

import java.util.ArrayList;

public class LandingActivity extends AppCompatActivity {
    private TextView welcomeMessage;
    private Button signupButton;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_landing);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        welcomeMessage = findViewById(R.id.welcome_message);
        signupButton = findViewById(R.id.signup_button);
        loginButton = findViewById(R.id.login_button);

        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(LandingActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        signupButton.setOnClickListener(v -> {
            Intent intent = new Intent(LandingActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });

        // Remove this before merging
//        Intent intent = new Intent(LandingActivity.this, MapsActivity.class);
//        ArrayList<SearchResult> results = new ArrayList<>();
//        results.add(new SearchResult("fakeid", "Killam Stats 1001", 44.637557562581094, -63.59121988618805));
//        intent.putExtra(MapsActivity.EXTRA_SEARCH_RESULTS, results);
//        startActivity(intent);
    }
}
