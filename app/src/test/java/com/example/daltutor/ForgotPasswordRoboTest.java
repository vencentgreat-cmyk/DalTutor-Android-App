package com.example.daltutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.example.daltutor.ui.ForgotPasswordActivity;
import com.google.firebase.FirebaseApp;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.junit.Before;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ForgotPasswordRoboTest {

    ActivityController<ForgotPasswordActivity> controller;
    ForgotPasswordActivity shadow;
    Context context;

    @Before
    public void setup() {
        FirebaseApp.clearInstancesForTest();
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext());

        controller = Robolectric.buildActivity(ForgotPasswordActivity.class).setup();
        shadow = controller.get();
        context = ApplicationProvider.getApplicationContext();
    }

    @After
    public void tearDown() {
        FirebaseApp.clearInstancesForTest();
    }

    @Test
    public void checkIfEmailIsInvalid() {
        EditText emailBox = shadow.findViewById(R.id.emailField);
        emailBox.setText("fakeemail.edu");
        Button submitButton = shadow.findViewById(R.id.submitButton);
        submitButton.performClick();
        TextView statusLabel = shadow.findViewById(R.id.statusLabel);
        assertEquals(statusLabel.getText(), context.getString(R.string.INVALID_EMAIL_FORMAT));
    }
}
