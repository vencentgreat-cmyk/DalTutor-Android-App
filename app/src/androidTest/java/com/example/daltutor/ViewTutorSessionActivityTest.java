package com.example.daltutor;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;

import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.daltutor.model.Student;
import com.example.daltutor.ui.ViewTutorSessionActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class ViewTutorSessionActivityTest {

    //UI Tests for displaying tutor list

    @Test
    public void headerTextView_isDisplayed() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(ViewTutorSessionActivity.class)) {
            onView(withId(R.id.OwnTutorSessionHead))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void headerTextView_hasCorrectText() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(ViewTutorSessionActivity.class)) {
            onView(withId(R.id.OwnTutorSessionHead))
                    .check(matches(withText(R.string.view_tutor_session)));
        }
    }

    @Test
    public void noStudentTextView_hasCorrectText() {
        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(ViewTutorSessionActivity.class)) {
            onView(withId(R.id.no_student_view))
                    .check(matches(withText(R.string.no_student_text)));
        }
    }

    @Test
    public void whenNoTutorialId_emptyStateIsShown() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );

        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(intent)) {

            onView(withId(R.id.no_student_view))
                    .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

            onView(withId(R.id.registered_students))
                    .check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    @Test
    public void whenTutorialIdExists_screenLaunches() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );
        intent.putExtra("tutorial_id", "test_tutorial_id");

        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(intent)) {

            onView(withId(R.id.OwnTutorSessionHead))
                    .check(matches(isDisplayed()));
        }
    }

}