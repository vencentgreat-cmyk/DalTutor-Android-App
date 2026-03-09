package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.daltutor.R;

public class TutorialSearchActivity extends AppCompatActivity {

    EditText etSubjectCode;
    EditText etNumericCode;
    EditText etKeyword;
    Button btnSearch;
    Button btnSortDate;
    Button btnSortDistance;
    RecyclerView rvTutorials;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_search);

        etSubjectCode = findViewById(R.id.etSubjectCode);
        etNumericCode = findViewById(R.id.etNumericCode);
        etKeyword = findViewById(R.id.etKeyword);
        btnSearch = findViewById(R.id.btnSearch);
        btnSortDate = findViewById(R.id.btnSortDate);
        btnSortDistance = findViewById(R.id.btnSortDistance);
        rvTutorials = findViewById(R.id.rvTutorials);

        btnSearch.setOnClickListener(v -> {
            String subject = etSubjectCode.getText().toString();
            String numeric = etNumericCode.getText().toString();
            String keyword = etKeyword.getText().toString();
        });

        btnSortDate.setOnClickListener(v -> {
        });

        btnSortDistance.setOnClickListener(v -> {
        });
    }
}