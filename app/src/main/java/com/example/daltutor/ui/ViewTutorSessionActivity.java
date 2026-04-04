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


import com.example.daltutor.R;
import com.example.daltutor.data.Student;

import java.util.ArrayList;

public class ViewTutorSessionActivity extends AppCompatActivity {

    private ListView listView;
    private TextView emptyView;
    private ArrayAdapter<Student> adapter;
    private ArrayList<Student> finalStudents;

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

        //create array of fake students
        ArrayList<Student> students = new ArrayList<>();
        Student s1 = new Student("Bob", "Bob@dal.ca", "B00123456");
        Student s2 = new Student("Alice", "Alice@dal.ca", "B00987654");
        Student s3 = new Student("Carol", "Carol@dal.ca", "B01900001");


        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("student_list")) {
            ArrayList<Student> extras =
                    (ArrayList<Student>) intent.getSerializableExtra("student_list");
            if (extras != null) {
                students = extras;
            }
        } else {
            students.add(s1);
            students.add(s2);
            students.add(s3);
        }

        finalStudents = students;

        if (students.isEmpty()) {
            listView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }

        ArrayAdapter<Student> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                students
        );
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Student selected = finalStudents.get(position);
            showStudentInfo(selected);
        });


    }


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

                    // Update the student object and refresh the list
                    student.rateUser(newRating);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Rating updated!", Toast.LENGTH_SHORT).show();

                    // Re-open the info dialog to show the updated rating
                    showStudentInfo(student);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    public static void getStudentInfo(Student student) {
        if (student == null) return;
        System.out.println(
                "Name: " + student.getName() + ", Email: " + student.getEmail() +
                        ", Id: " + student.getId()   + ", Rating: " + student.getRating()
        );
    }

}