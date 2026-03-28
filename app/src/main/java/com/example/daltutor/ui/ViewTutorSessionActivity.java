package com.example.daltutor.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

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
        Student s1 = new Student("Bob", "Bob@dal.ca", "B00123456", 8.5);
        Student s2 = new Student("Alice", "Alice@dal.ca", "B00987654", 7.9);
        Student s3 = new Student("Carol", "Carol@dal.ca", "B01900001", 9.2);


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

        final ArrayList<Student> finalStudents = students;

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

    public static void getStudentInfo(Student student){
        if(student == null){ return; }
        System.out.println(
                "Name: " + student.getName() + ", Email: " + student.getEmail() +
                        ", Id: " + student.getId() + ", Rating: " + student.getRating()
                );
    }


    public void showStudentInfo(Student student) {
        if (student == null) return;
        new AlertDialog.Builder(this).setTitle(student.getName() + " Information")
                .setMessage(
                        "Name: " + student.getName() + "\n" +
                        "Email: " + student.getEmail() + "\n" +
                                "Id: " + student.getId() + "\n" +
                                "Rating: " + student.getRating()
                )
                .setPositiveButton("Close", ((dialog, which) -> dialog.dismiss()))
                .show();

    }

}