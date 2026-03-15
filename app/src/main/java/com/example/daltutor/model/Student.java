package com.example.daltutor.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

/**
 * Represents a student registered in a tutor session.
 * Name is derived from the user's email (local part before '@').
 */
public class Student implements Serializable {

    /** The student's display name, derived from their email address. */
    private String name;

    /** The student's email address. */
    private String email;

    /** The student's Firebase user ID. */
    private String id;

    /**
     * Constructs a Student with all details except an id.
     *
     * @param name  the student's display name (derived from email)
     * @param email the student's email address
     */
    public Student(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    /**
     * Constructs a Student with all required details.
     *
     * @param name  the student's display name (derived from email)
     * @param email the student's email address
     * @param id    the student's Firebase user ID
     */
    public Student(String name, String email, String id) {
        this.name  = name;
        this.email = email;
        this.id    = id;
    }

    /** Returns the student's display name. */
    @NonNull
    @Override
    public String toString() { return name; }

    /** Returns the student's display name. */
    public String getName()  { return name; }

    /** Returns the student's email address. */
    public String getEmail() { return email; }

    /** Returns the student's Firebase user ID. */
    public String getId()    { return id; }
}