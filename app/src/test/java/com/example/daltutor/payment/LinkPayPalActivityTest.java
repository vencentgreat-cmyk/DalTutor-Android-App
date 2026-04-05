package com.example.daltutor.payment;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.payment.PayPalLinkRepository;
import com.example.daltutor.ui.LinkPayPalActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;

@RunWith(AndroidJUnit4.class)
@Config(sdk = 34)
public class LinkPayPalActivityTest {

    /**
     * Fake repository that simulates a successful save without touching Firebase.
     */
    private static class FakePayPalLinkRepository implements PayPalLinkRepository {

        @Override
        public void savePayPalEmail(String tutorId, String email, LinkCallback callback) {
            new Handler(Looper.getMainLooper()).post(callback::onSuccess);
        }

        @Override
        public void getPayPalEmail(String tutorId, FetchEmailCallback callback) {
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(null));
        }
    }

    @Before
    public void setUp() {
        LinkPayPalActivity.setTestRepository(new FakePayPalLinkRepository());
    }

    @After
    public void tearDown() {
        LinkPayPalActivity.setTestRepository(null);
    }

    private ActivityScenario<LinkPayPalActivity> launchActivity() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(),
                LinkPayPalActivity.class);
        intent.putExtra("TUTOR_ID", "test-tutor-123");
        return ActivityScenario.launch(intent);
    }

    @Test
    public void inputAndButton_areDisplayed() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(ViewMatchers.withId(R.id.input_paypal_email)).check(matches(isDisplayed()));
            onView(withId(R.id.btn_save_paypal)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void saveWithEmptyEmail_showsEmptyError() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email)).perform(clearText());
            onView(withId(R.id.btn_save_paypal)).perform(click());
            onView(withId(R.id.text_status))
                    .check(matches(isDisplayed()))
                    .check(matches(withText(R.string.error_email_empty)));
        }
    }

    @Test
    public void saveWithInvalidEmail_showsFormatError() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email))
                    .perform(typeText("not-an-email"), closeSoftKeyboard());
            onView(withId(R.id.btn_save_paypal)).perform(click());
            onView(withId(R.id.text_status))
                    .check(matches(isDisplayed()))
                    .check(matches(withText(R.string.error_email_invalid)));
        }
    }

    @Test
    public void saveWithValidEmail_disablesButtonWhileLoading() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email))
                    .perform(typeText("tutor@paypal.com"), closeSoftKeyboard());
            onView(withId(R.id.btn_save_paypal)).perform(click());
            onView(withId(R.id.btn_save_paypal)).check(matches(isNotEnabled()));
        }
    }
}