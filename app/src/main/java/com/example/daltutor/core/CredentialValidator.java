package com.example.daltutor.core;

import java.util.regex.Pattern;

/**
 * Provides static utility methods for validating user credentials such as
 * email addresses and passwords. All validation is done locally using
 * regular expressions.
 */
public class CredentialValidator {

    // email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // password must contain at least 6 characters, including at least one letter and one number
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );

    /**
     * Private constructor for SonarQube compliance
     */
    private CredentialValidator() {
        /* This utility class should not be instantiated */
    }

    /**
     * Checks whether the given email address is formatted correctly.
     * Leading and trailing whitespace is ignored before checking.
     *
     * @param email the email address string to validate
     * @return true if the email matches a valid format, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Checks whether the given password meets the application's security requirements.
     * The password must be at least 6 characters long and contain at least
     * one letter and one number.
     *
     * @param password the password string to validate
     * @return true if the password meets all requirements, false otherwise
     */
    public static boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}
