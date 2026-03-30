package com.example.daltutor;

import static org.junit.Assert.assertEquals;

import com.example.daltutor.model.Student;

import org.junit.Test;

public class StudentTest {
    @Test
    public void studentNameReturnsCorrect(){
        Student s1 = new Student("B00123456", "Bob", "bob@dal.ca");
        assertEquals("Bob", s1.getName());
    }

    @Test
    public void studentEmailReturnsCorrect(){
        Student s1 = new Student("B00123456", "Bob", "bob@dal.ca");
        assertEquals("bob@dal.ca", s1.getEmail());
    }

    @Test
    public void studentIdReturnsCorrect(){
        Student s1 = new Student("B00123456", "Bob", "bob@dal.ca");
        assertEquals("B00123456", s1.getId());
    }
}