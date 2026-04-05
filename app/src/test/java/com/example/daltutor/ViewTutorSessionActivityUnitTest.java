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