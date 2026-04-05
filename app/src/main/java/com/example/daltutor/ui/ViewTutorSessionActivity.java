package com.example.daltutor.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.test.espresso.remote.EspressoRemoteMessage;
import com.example.daltutor.data.FirebaseUserRepository;

import com.example.daltutor.R;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.model.Student;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity that displays the list of students registered for a tutor's tutorial session.
 * Expects the intent extra "tutorial_id" to identify which tutorial to load.
 * Tapping a student opens an info dialog with an option to submit a rating.
 */
public class ViewTutorSessionActivity extends AppCompatActivity {

    private ListView listView;
    private TextView emptyView;
    private ArrayAdapter<Student> adapter;
    private ArrayList<Student> finalStudents;

    private FirebaseTutorialRepository repository;
    private FirebaseUserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_tutor_session);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listView = findViewById(R.id.registered_students);
        emptyView = findViewById(R.id.no_student_view);

        repository = new FirebaseTutorialRepository();
        userRepository = new FirebaseUserRepository();
        finalStudents = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, finalStudents);

        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Student selected = finalStudents.get(position);
            showStudentInfo(selected);
        });

        String tutorialId = getIntent().getStringExtra("tutorial_id");
        if (tutorialId == null) {
            Toast.makeText(this, "No Id", Toast.LENGTH_SHORT).show();
            showEmptyState();
            return;
        }

        fetchStudentsForTutorial(tutorialId);
    }

    /**
     * Loads the registered students for the given tutorial from Firebase and updates the list.
     * Shows the empty state if no students are found or if the fetch fails.
     *
     * @param tutorialId the Firebase push-key of the tutorial to load students for
     */
    private void fetchStudentsForTutorial(String tutorialId) {
        repository.fetchStudentsForTutorial(tutorialId, new FirebaseTutorialRepository.StudentCallback() {
            @Override
            public void onSuccess(List<Student> students) {
                finalStudents.clear();
                finalStudents.addAll(students);
                adapter.notifyDataSetChanged();

                if (finalStudents.isEmpty()) {
                    showEmptyState();
                } else {
                    showListState();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ViewTutorSessionActivity.this,
                        "Failed to load students: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
                showEmptyState();
            }
        });
    }

    private void showEmptyState() {
        listView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
    }

    private void showListState() {
        emptyView.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
    }

    /**
     * Shows an AlertDialog with the student's name, email, ID, and current rating.
     * Provides a "Rate" button that opens the rating dialog.
     *
     * @param student the student whose info to display; does nothing if null
     */
    public void showStudentInfo(Student student) {
        if (student == null) return;

        new AlertDialog.Builder(this)
                .setTitle(student.getName() + " Information")
                .setMessage(
                        "Name: "   + student.getName()   + "\n" +
                                "Email: "  + student.getEmail()  + "\n" +
                                "Id: "     + student.getId()     + "\n" +
                                "Rating: " + String.format("%.2f", student.getRating())
                )
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .setNeutralButton("Rate", (dialog, which) -> showRatingDialog(student))
                .show();
    }

    /**
     * Handles the result of persisting a rating to Firebase.
     * Shows a success or error toast depending on whether an error occurred.
     *
     * @param error the DatabaseError from Firebase, or null if the save succeeded
     */
    private void handleSaveResult(com.google.firebase.database.DatabaseError error) {
        if (error == null) {
            Toast.makeText(this, "Rating created successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Presents an AlertDialog with a numeric input for rating the given student.
     * Validates the input is in [0.0, 10.0], updates the student's running average,
     * persists the new rating to Firebase, and reopens the info dialog on success.
     *
     * @param student the student to rate
     */
    private void showRatingDialog(Student student) {
        EditText input = new EditText(this);
        input.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        input.setHint("Enter rating (0.0 – 10.0)");

        new AlertDialog.Builder(this)
                .setTitle("Rate " + student.getName())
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
                    userRepository.saveUserRating(student, (error, ref) -> runOnUiThread(() -> handleSaveResult(error)));
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Rating updated!", Toast.LENGTH_SHORT).show();
                    showStudentInfo(student);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}