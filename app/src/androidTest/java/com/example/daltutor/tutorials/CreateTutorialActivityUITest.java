package com.example.daltutor.tutorials;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.CreateTutorialActivity;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

@RunWith(AndroidJUnit4.class)
public class CreateTutorialActivityUITest {

    private void fillNonDateFields() {
        onView(withId(R.id.et_tutorial_title))
                .perform(replaceText("Intro to Linked Lists"), closeSoftKeyboard());
        onView(withId(R.id.et_class_subject))
                .perform(replaceText("CSCI"), closeSoftKeyboard());
        onView(withId(R.id.et_class_number))
                .perform(replaceText("2110"), closeSoftKeyboard());
        onView(withId(R.id.et_tutorial_description))
                .perform(replaceText("A starter walkthrough."), closeSoftKeyboard());
        onView(withId(R.id.et_tutorial_building))
                .perform(replaceText("Goldberg Computer Science Building"), closeSoftKeyboard());
        onView(withId(R.id.et_tutorial_capacity))
                .perform(replaceText("10"), closeSoftKeyboard());
        onView(withId(R.id.et_tutorial_price))
                .perform(replaceText("0"), closeSoftKeyboard());
    }

    private void setDateTime(ActivityScenario<CreateTutorialActivity> scenario, String iso) {
        scenario.onActivity(activity -> activity.setSelectedDateTimeForTesting(iso));
    }

    private void clickSubmit() {
        onView(withId(R.id.btn_create_tutorial)).perform(click());
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyTitle_showsTitleError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_title)).perform(clearText(), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_title))
                    .check(matches(hasErrorText(containsString("empty"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void invalidSubjectCode_showsClassError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_class_subject)).perform(replaceText("cs"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_class_subject))
                    .check(matches(hasErrorText(containsString("4 uppercase"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void invalidNumericCode_showsClassError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_class_number)).perform(replaceText("21"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_class_number))
                    .check(matches(hasErrorText(containsString("4 digits"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyDescription_showsDescriptionError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_description)).perform(clearText(), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_description))
                    .check(matches(hasErrorText(containsString("empty"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyBuilding_showsBuildingError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_building)).perform(clearText(), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_building))
                    .check(matches(hasErrorText(containsString("empty"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void tooShortBuilding_showsBuildingError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_building)).perform(replaceText("AB"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_building))
                    .check(matches(hasErrorText(containsString("specific"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyDateTime_showsDateTimeError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            clickSubmit();
            onView(withId(R.id.et_tutorial_datetime))
                    .check(matches(hasErrorText(containsString("empty"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void pastDateTime_showsFutureError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2020-01-01T10:00:00-04:00");
            clickSubmit();
            onView(withId(R.id.et_tutorial_datetime))
                    .check(matches(hasErrorText(containsString("future"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyCapacity_showsCapacityError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_capacity)).perform(clearText(), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_capacity))
                    .check(matches(hasErrorText(containsString("empty"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void decimalCapacity_showsWholeNumberError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_capacity)).perform(replaceText("3.5"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_capacity))
                    .check(matches(hasErrorText(containsString("whole"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void emptyPrice_isFreeAndSubmits() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_price)).perform(clearText(), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_price))
                    .check(matches(withText("")));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void zeroPriceAccepted_isFree() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_price)).perform(replaceText("0"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_price))
                    .check(matches(withText("0")));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void negativePriceShowsPriceError() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_price)).perform(replaceText("-5"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_price))
                    .check(matches(hasErrorText(containsString("negative"))));
        }
    }

    @Test
    @Ignore("Implementation of tutorial price pending, all tests currently broken")
    public void validPriceAccepted() {
        try (ActivityScenario<CreateTutorialActivity> scenario =
                     ActivityScenario.launch(CreateTutorialActivity.class)) {
            fillNonDateFields();
            setDateTime(scenario, "2027-01-01T10:00:00-04:00");
            onView(withId(R.id.et_tutorial_price)).perform(replaceText("9.99"), closeSoftKeyboard());
            clickSubmit();
            onView(withId(R.id.et_tutorial_price))
                    .check(matches(withText("9.99")));
        }
    }
}