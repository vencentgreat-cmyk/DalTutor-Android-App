package com.example.daltutor.core;

import android.util.Patterns;

import java.util.regex.Pattern;

/**
 * Provides static utility methods for validating user registration input.
 * Used to check that an email and password meet the minimum requirements
 * before submitting a registration form.
 */
public class RegistrationValidator {

    /**
     * Checks whether the given email address is non-empty and properly formatted.
     *
     * @param email the email address string to validate
     * @return true if the email is non-null, non-empty, and matches a valid email format, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() &&
                Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // password must contain at least 6 characters, including at least one letter and one number
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );

    /**
     * Checks whether the given password meets the minimum length requirement of 6 characters.
     *
     * @param password the password string to validate
     * @return true if the password is non-null and at least 6 characters long, false otherwise
     */
    public static boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}