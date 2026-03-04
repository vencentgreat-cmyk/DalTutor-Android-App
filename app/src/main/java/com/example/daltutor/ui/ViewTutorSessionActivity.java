package com.example.daltutor.ui;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import android.content.Intent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.data.Student;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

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

        //create array of fake students, for Wiley
        ArrayList<Student> fake_students = null;

        ArrayAdapter<Student> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                fake_students
        );

        if(fake_students.isEmpty()){
            listView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            listView.setAdapter(adapter);
        }

    }

    public static void getStudentInfo(Student student){
        System.out.println(
                "Name: " + student.getName() + ", Email: " + student.getEmail() +
                        ", Id " + student.getId()
        );
    }

}