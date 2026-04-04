package com.example.daltutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.daltutor.model.Student;

import org.junit.Test;

public class StudentTest {
    @Test
    public void studentNameReturnsCorrect(){
        Student s1 = new Student("Bob", "bob@dal.ca", "B00123456",0.0, 0);
        assertEquals("Bob", s1.getName());
    }

    @Test
    public void studentEmailReturnsCorrect(){
        Student s1 = new Student("Bob", "bob@dal.ca", "B00123456", 0.0, 0);
        assertEquals("bob@dal.ca", s1.getEmail());
    }

    @Test
    public void studentIdReturnsCorrect(){
        Student s1 = new Student("Bob", "bob@dal.ca", "B00123456", 0.0, 0);
        assertEquals("B00123456", s1.getId());
    }

    @Test
    public void studentRatingReturnsCorrect(){
        Student s1 = new Student("Bob", "bob@dal.ca", "B00123456", 0.0, 0);
        assertEquals(0.0, s1.getRating(), 0.0001);
    }

    @Test
    public void studentNumRatingReturnsCorrect(){
        Student s1 = new Student("Bob", "bob@dal.ca", "B00123456",0.0, 0);
        assertEquals(0, s1.getNumRating());
    }
}
