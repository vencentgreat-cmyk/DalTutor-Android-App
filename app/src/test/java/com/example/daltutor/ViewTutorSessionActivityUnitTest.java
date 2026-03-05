package com.example.daltutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.example.daltutor.R;
import com.example.daltutor.data.Student;
import com.example.daltutor.ui.ViewTutorSessionActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ViewTutorSessionActivityUnitTest {

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    /** Launch the activity with an optional list of students injected via Intent. */
    private ActivityScenario<ViewTutorSessionActivity> launchWith(ArrayList<Student> students) {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );
        if (students != null) {
            intent.putExtra("student_list", students);
        }
        return ActivityScenario.launch(intent);
    }

    private ArrayList<Student> makeStudents() {
        ArrayList<Student> list = new ArrayList<>();
        list.add(new Student("Alice", "alice@dal.ca", "001"));
        list.add(new Student("Bob",   "bob@dal.ca",   "002"));
        return list;
    }

    // -------------------------------------------------------------------------
    // Empty-state logic
    // -------------------------------------------------------------------------

    @Test
    public void onCreate_withNoStudents_listViewIsGone() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(null)) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                assertEquals(View.GONE, listView.getVisibility());
            });
        }
    }

    @Test
    public void onCreate_withNoStudents_emptyLabelIsVisible() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(null)) {
            scenario.onActivity(activity -> {
                TextView emptyView = activity.findViewById(R.id.no_student_view);
                assertEquals(View.VISIBLE, emptyView.getVisibility());
            });
        }
    }

    @Test
    public void onCreate_withEmptyList_listViewIsGone() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     launchWith(new ArrayList<>())) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                assertEquals(View.GONE, listView.getVisibility());
            });
        }
    }

    // -------------------------------------------------------------------------
    // Populated-state logic
    // -------------------------------------------------------------------------

    @Test
    public void onCreate_withStudents_listViewIsVisible() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(makeStudents())) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                assertEquals(View.VISIBLE, listView.getVisibility());
            });
        }
    }

    @Test
    public void onCreate_withStudents_emptyLabelIsGone() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(makeStudents())) {
            scenario.onActivity(activity -> {
                TextView emptyView = activity.findViewById(R.id.no_student_view);
                assertEquals(View.GONE, emptyView.getVisibility());
            });
        }
    }

    @Test
    public void onCreate_withStudents_adapterIsAttached() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(makeStudents())) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                assertNotNull(listView.getAdapter());
            });
        }
    }

    @Test
    public void onCreate_withStudents_adapterCountMatchesInput() {
        ArrayList<Student> students = makeStudents();
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(students)) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                assertEquals(students.size(), listView.getAdapter().getCount());
            });
        }
    }

    @Test
    public void onCreate_withStudents_adapterContainsCorrectFirstItem() {
        ArrayList<Student> students = makeStudents();
        try (ActivityScenario<ViewTutorSessionActivity> scenario = launchWith(students)) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                Student first = (Student) listView.getAdapter().getItem(0);
                assertEquals("Alice", first.getName());
                assertEquals("alice@dal.ca", first.getEmail());
                assertEquals("001", first.getId());
            });
        }
    }

    // -------------------------------------------------------------------------
    // getStudentInfo() — plain unit tests (no Android context needed)
    // -------------------------------------------------------------------------

    @Test
    public void getStudentInfo_printsExpectedOutput() {
        // Capture stdout
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        Student student = new Student("Alice", "alice@dal.ca", "001");
        ViewTutorSessionActivity.getStudentInfo(student);

        String output = out.toString();
        assertTrue(output.contains("Name: Alice"));
        assertTrue(output.contains("Email: alice@dal.ca"));
        assertTrue(output.contains("Id: 001"));

        System.setOut(System.out); // restore
    }

    @Test
    public void getStudentInfo_withNullStudent_doesNotThrow() {
        // Should return silently without NullPointerException
        ViewTutorSessionActivity.getStudentInfo(null);
    }

    @Test
    public void getStudentInfo_withEmptyFields_printsEmptyValues() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        Student student = new Student("", "", "");
        ViewTutorSessionActivity.getStudentInfo(student);

        String output = out.toString();
        assertTrue(output.contains("Name: "));
        assertTrue(output.contains("Email: "));
        assertTrue(output.contains("Id: "));

        System.setOut(System.out);
    }

    // -------------------------------------------------------------------------
    // Student model — plain unit tests
    // -------------------------------------------------------------------------

    @Test
    public void student_gettersReturnCorrectValues() {
        Student student = new Student("Bob", "bob@dal.ca", "002");
        assertEquals("Bob",        student.getName());
        assertEquals("bob@dal.ca", student.getEmail());
        assertEquals("002",        student.getId());
    }

    @Test
    public void studentList_isEmpty_returnsTrueForNewList() {
        ArrayList<Student> list = new ArrayList<>();
        assertTrue(list.isEmpty());
    }

    @Test
    public void studentList_isEmpty_returnsFalseAfterAdd() {
        ArrayList<Student> list = new ArrayList<>();
        list.add(new Student("Alice", "alice@dal.ca", "001"));
        assertFalse(list.isEmpty());
    }
}