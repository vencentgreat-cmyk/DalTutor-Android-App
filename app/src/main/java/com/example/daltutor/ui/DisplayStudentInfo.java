package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;

/**
 * Displays profile information for a selected student.
 * Expects STUDENT_NAME, STUDENT_EMAIL, and STUDENT_ID as intent extras,
 * passed from ViewTutorSessionActivity.
 */
public class DisplayStudentInfo extends AppCompatActivity {

    /**
     * Retrieves student info from the incoming intent and binds it to the respective TextViews.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_display_student_info);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Retrieve student info passed from ViewTutorSessionActivity
        String name = getIntent().getStringExtra("STUDENT_NAME");
        String email = getIntent().getStringExtra("STUDENT_EMAIL");
        String id = getIntent().getStringExtra("STUDENT_ID");
        Double rating = getIntent().getDoubleExtra("STUDENT_RATING", 0.0);

        // Display in TextViews
        TextView studentName = findViewById(R.id.studentName);
        TextView studentEmail = findViewById(R.id.studentEmail);
        TextView studentId = findViewById(R.id.studentId);
        TextView studentRating = findViewById(R.id.studentRating);

        studentName.setText(name);
        studentEmail.setText(email);
        studentId.setText(id);
        studentRating.setText(String.valueOf(rating));
    }
}