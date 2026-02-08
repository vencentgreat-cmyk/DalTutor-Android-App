package com.example.daltutor;

import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.example.daltutor.ui.ForgotPasswordActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.junit.Before;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ForgotPasswordRoboTest {

    ActivityController<ForgotPasswordActivity> controller;
    ForgotPasswordActivity shadow;
    Context context;

    @Before
    public void setup() {
        controller = Robolectric.buildActivity(ForgotPasswordActivity.class).setup();
        shadow = controller.get();
        context = ApplicationProvider.getApplicationContext();
    }

    @Test
    public void checkIfEmailIsValid() {
        EditText emailBox = shadow.findViewById(R.id.emailField);
        emailBox.setText("1234student@dal.ca");
        Button submitButton = shadow.findViewById(R.id.submitButton);
        submitButton.performClick();
        TextView statusLabel = shadow.findViewById(R.id.statusLabel);
        assert statusLabel.getText().equals(context.getString(R.string.password_reset_sent));
    }

    @Test
    public void checkIfEmailIsInvalid() {
        EditText emailBox = shadow.findViewById(R.id.emailField);
        emailBox.setText("fakeemail.edu");
        Button submitButton = shadow.findViewById(R.id.submitButton);
        submitButton.performClick();
        TextView statusLabel = shadow.findViewById(R.id.statusLabel);
        assert statusLabel.getText().equals(context.getString(R.string.invalid_email_format));
    }
}
