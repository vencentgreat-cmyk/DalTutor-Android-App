package com.example.daltutor;

import android.util.Patterns;

public class RegistrationValidator {
    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() &&
                Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}