package com.example.daltutor.ui;

import android.os.Bundle;
import android.content.Intent;
import android.os.Bundle;
import android.util.AndroidException;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.data.Session;

import com.example.daltutor.R;

import java.util.ArrayList;

public class SessionListActivity extends AppCompatActivity {

    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_session_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        listView = findViewById(R.id.session_list);


        // Fake data for test
        ArrayList<Session> sessions = new ArrayList<>();
        sessions.add(new Session("Calculus", "2026-3-20", "2:30 pm", "McCain Room 101"));
        sessions.add(new Session("French", "2026-3-22", "10:00 am", "McCain Room 103"));
        sessions.add(new Session("Calculus", "2026-3-20", "1:15 pm","McCain Room 105"));


        ArrayAdapter<Session> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, sessions
        );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Session selected = sessions.get(position);
            // Display tutor session information
            Intent intent = new Intent(this, ViewTutorSessionActivity.class);
            intent.putExtra("SESSION_NAME", selected.getName());
            startActivity(intent);
        });
    }


}