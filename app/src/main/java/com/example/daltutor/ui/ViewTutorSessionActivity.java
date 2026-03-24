package com.example.daltutor.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity that displays the list of students registered in a tutor session.
 *
 * Receives a "tutorial_id" String extra from the launching Intent and delegates
 * the two-step Firebase fetch to FirebaseTutorialRepository. Falls back to a
 * "student_list" Serializable extra for use in unit tests.
 */
public class ViewTutorSessionActivity extends AppCompatActivity {

    private static final String TUTORIAL_ID  = "tutorial_id";
    private static final String STUDENT_LIST = "student_list";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_tutor_session);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(ViewTutorSessionActivity.this, TutorDashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ListView listView  = findViewById(R.id.registered_students);
        TextView emptyView = findViewById(R.id.no_student_view);

        listView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        String tutorialId = getIntent().getStringExtra(TUTORIAL_ID);

        if (tutorialId == null) {
            // legacy path used by unit tests
            ArrayList<Student> students = IntentCompat.getSerializableExtra(
                    getIntent(), STUDENT_LIST, ArrayList.class);
            if (students != null) {
                bindStudentList(students, listView, emptyView);
            } else {
                emptyView.setVisibility(View.VISIBLE);
            }
            return;
        }

        TutorialRepository repository = new FirebaseTutorialRepository();

        repository.fetchStudentsForTutorial(tutorialId, new TutorialRepository.StudentCallback() {
            @Override
            public void onSuccess(List<Student> students) {
                bindStudentList(students, listView, emptyView);
            }

            @Override
            public void onFailure(Exception e) {
                emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    /**
     * Binds the resolved student list to the ListView, or shows the empty view
     * if the list is empty.
     *
     * @param students  the list of students to display
     * @param listView  the ListView to populate
     * @param emptyView the TextView to show if the list is empty
     */
    private void bindStudentList(List<Student> students,
                                 ListView listView,
                                 TextView emptyView) {
        if (students.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            return;
        }

        ArrayList<Student> studentList = new ArrayList<>(students);
        listView.setVisibility(View.VISIBLE);
        ArrayAdapter<Student> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                studentList
        );
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) ->
                showStudentInfo(studentList.get(position)));
    }

    /**
     * Displays an AlertDialog showing the given student's name, email, and ID.
     * Does nothing if the provided student is null.
     *
     * @param student the Student whose information should be displayed
     */
    public void showStudentInfo(Student student) {
        if (student == null) return;
        new AlertDialog.Builder(this)
                .setTitle(student.getName() + " Information")
                .setMessage("Name: "  + student.getName()  + "\n" +
                        "Email: " + student.getEmail() + "\n")
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }
}