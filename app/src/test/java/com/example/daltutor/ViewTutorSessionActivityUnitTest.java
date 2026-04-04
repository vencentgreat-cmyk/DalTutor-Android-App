package com.example.daltutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.example.daltutor.model.Student;
import com.example.daltutor.ui.ViewTutorSessionActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ViewTutorSessionActivityUnitTest {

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
        list.add(new Student("Alice", "alice@dal.ca", "001", 0.0, 0));
        list.add(new Student("Bob",   "bob@dal.ca",   "002", 0.0, 0));
        return list;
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

    @Test
    public void student_gettersReturnCorrectValues() {
        Student student = new Student("Bob", "bob@dal.ca", "002", 0.0, 0);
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
        list.add(new Student("Alice", "alice@dal.ca", "001", 0.0, 0));
        assertFalse(list.isEmpty());
    }
}