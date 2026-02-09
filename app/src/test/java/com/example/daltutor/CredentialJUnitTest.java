package com.example.daltutor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.daltutor.core.CredentialValidator;

import org.junit.Test;

public class CredentialJUnitTest {

    @Test
    public void checkIfEmailIsValid() {
        assertTrue(CredentialValidator.isValidEmail("valid.email@gmail.com"));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        assertFalse(CredentialValidator.isValidEmail("not@real@email.edu/.ca"));
    }

    @Test
    public void checkIfPasswordIsValid() {
        assertTrue(CredentialValidator.isValidPassword("Sup3rSecureP@ssword"));
    }

    @Test
    public void checkIfPasswordIsInvalid() {
        assertFalse(CredentialValidator.isValidPassword("password"));
    }
}
