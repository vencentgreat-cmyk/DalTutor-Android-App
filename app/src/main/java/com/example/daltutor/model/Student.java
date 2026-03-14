package com.example.daltutor.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

/**
 * Class provides Student information.
 * Used to provide student information to the tutor.
 */
public class Student implements Serializable {

    /** The student's name. */
    private String name;

    /** The student's email address. */
    private String email;

    /** The student's unique identifier. */
    private String id;

    /**
     * Constructs a Student with all required details.
     *
     * @param name  the student's name
     * @param email the student's email address
     * @param id    the student's unique identifier
     */
    public Student(String name, String email, String id) {
        this.name = name;
        this.email = email;
        this.id = id;
    }

    /**
     * Returns the student's name.
     *
     * @return the student's name string
     */
    @NonNull
    @Override
    public String toString() {
        return name;
    }

    /**
     * Returns the student's name.
     *
     * @return the name string
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns the student's email address.
     *
     * @return the email string
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Returns the student's unique identifier.
     *
     * @return the ID string
     */
    public String getId() {
        return this.id;
    }

}
