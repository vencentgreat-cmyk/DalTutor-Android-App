package com.example.daltutor.core;

/**
 * Business logic for tutorial registration.
 */
public class TutorialValidator {

    /**
     * Checks if a tutorial has reached its capacity.
     * @param current The number of students currently registered.
     * @param capacity The maximum allowed students.
     * @return true if the tutorial is full, false otherwise.
     */
    public static boolean isFull(int current, int capacity) {
        // Must be >= to satisfy the test case where 10/10 is full
        return current >= capacity;
    }
}