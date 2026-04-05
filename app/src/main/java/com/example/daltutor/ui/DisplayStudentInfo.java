package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.model.Student;

/**
 * Activity that displays a student's profile information and allows a tutor to submit a rating.
 * Expects the following intent extras: STUDENT_NAME, STUDENT_EMAIL, STUDENT_ID,
 * STUDENT_RATING, and STUDENT_NUM_RATINGS.
 */
public class DisplayStudentInfo extends AppCompatActivity {

    private TextView studentRating;
    private Student student;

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

        String name    = getIntent().getStringExtra("STUDENT_NAME");
        String email   = getIntent().getStringExtra("STUDENT_EMAIL");
        String id      = getIntent().getStringExtra("STUDENT_ID");
        double rating  = getIntent().getDoubleExtra("STUDENT_RATING", 0.0);
        int numRatings = getIntent().getIntExtra("STUDENT_NUM_RATINGS", 0);

        student = new Student(name, email, id, rating, numRatings);

        TextView studentName   = findViewById(R.id.studentName);
        TextView studentEmail  = findViewById(R.id.studentEmail);
        TextView studentIdView = findViewById(R.id.studentId);
        studentRating          = findViewById(R.id.studentRating);
        Button rateButton      = findViewById(R.id.rateButton);

        studentName.setText(name);
        studentEmail.setText(email);
        studentIdView.setText(id);
        studentRating.setText(String.valueOf(rating));

        rateButton.setOnClickListener(v -> showRatingDialog());
    }

    /**
     * Presents an AlertDialog with a numeric input for submitting a student rating.
     * Validates that the input is a number in the range [0.0, 10.0], then delegates
     * to Student#rateUser and refreshes the rating TextView on success.
     */
    private void showRatingDialog() {
        EditText input = new EditText(this);
        input.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        input.setHint("Enter rating (0.0 – 10.0)");

        new AlertDialog.Builder(this)
                .setTitle("Rate Student")
                .setView(input)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String raw = input.getText().toString().trim();

                    if (raw.isEmpty()) {
                        Toast.makeText(this, "Please enter a rating", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double newRating;
                    try {
                        newRating = Double.parseDouble(raw);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newRating < 0.0 || newRating > 10.0) {
                        Toast.makeText(this, "Rating must be between 0.0 and 10.0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    student.rateUser(newRating);
                    studentRating.setText(String.format("%.2f", student.getRating()));
                    Toast.makeText(this, "Rating updated!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}