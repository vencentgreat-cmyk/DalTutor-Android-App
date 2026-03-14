package com.example.daltutor.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.logging.Logger;
import androidx.core.content.IntentCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.model.Student;

import java.util.ArrayList;

/**
 * Activity that displays the list of students registered in a tutor session.
 *
 * Accepts an optional "student_list" extra via the launching Intent. If the extra
 * is absent, a set of placeholder students is shown instead. Tapping a student in
 * the list opens an info dialog with their name, email, and ID.
 */
public class ViewTutorSessionActivity extends AppCompatActivity {

    static Logger logger = Logger.getLogger(ViewTutorSessionActivity.class.getName());
    private static final String STUDENT_LIST = "student_list";

    /**
     * Initialises the activity, resolves the student list from the Intent or falls
     * back to placeholder data, binds the ListView adapter, and wires up the
     * item-click listener.
     *
     * @param savedInstanceState the previously saved instance state, or null
     */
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

        ListView listView = findViewById(R.id.registered_students);
        TextView emptyView = findViewById(R.id.no_student_view);

        ArrayList<Student> students = resolveStudentList(getIntent());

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

        final ArrayList<Student> finalStudents = students;
        listView.setOnItemClickListener((parent, view, position, id) ->
                showStudentInfo(finalStudents.get(position)));
    }

    /**
     * Resolves the student list to display, preferring the "student_list" extra
     * from the given Intent. Falls back to a hardcoded list of placeholder students
     * if the extra is absent or empty.
     *
     * @param intent the Intent that launched this activity
     * @return the list of students to display, never null
     */
    private ArrayList<Student> resolveStudentList(Intent intent) {
        if (intent != null && intent.hasExtra(STUDENT_LIST)) {
            ArrayList<Student> extras = getStudentListExtra(intent);
            if (!extras.isEmpty()) {
                return extras;
            }
        }
        return buildPlaceholderStudents();
    }

    /**
     * Retrieves the "student_list" Serializable extra from the given Intent
     *
     * @param intent the Intent from which to extract the extra
     * @return the deserialized list of students, or an empty list if extraction fails
     */
    private ArrayList<Student> getStudentListExtra(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ArrayList<Student> students = IntentCompat.getSerializableExtra(intent, STUDENT_LIST, ArrayList.class);
            return students != null ? students : new ArrayList<>();
        }
        return new ArrayList<>();
    }


    /**
     * Builds and returns a hardcoded list of placeholder students used when no
     * real student data is supplied via the Intent.
     *
     * @return a non-empty list of placeholder Student objects
     */
    private ArrayList<Student> buildPlaceholderStudents() {
        ArrayList<Student> placeholders = new ArrayList<>();
        placeholders.add(new Student("Bob",   "Bob@dal.ca",   "B00123456"));
        placeholders.add(new Student("Alice", "Alice@dal.ca", "B00987654"));
        placeholders.add(new Student("Carol", "Carol@dal.ca", "B01900001"));
        return placeholders;
    }

    /**
     * Logs a student's name, email, and ID at INFO level.
     * Does nothing if the provided student is null.
     *
     * @param student the Student whose information should be logged
     */
    public static void getStudentInfo(Student student) {
        if (student == null) return;
        logger.info("Name: " + student.getName() +
                ", Email: " + student.getEmail() +
                ", Id: " + student.getId());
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
                        "Email: " + student.getEmail() + "\n" +
                        "Id: "    + student.getId()    + "\n")
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }
}