package com.example.daltutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

import com.example.daltutor.model.Student;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class ViewTutorSessionActivityUnitTest {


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