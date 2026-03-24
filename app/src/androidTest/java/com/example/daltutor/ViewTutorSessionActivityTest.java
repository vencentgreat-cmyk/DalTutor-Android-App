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
import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.widget.ListView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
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

    @Rule
    public ActivityScenarioRule<ViewTutorSessionActivity> activityRule =
            new ActivityScenarioRule<>(ViewTutorSessionActivity.class);

    private Intent intentWithStudents() {
        ArrayList<Student> fakeStudents = new ArrayList<>();
        fakeStudents.add(new Student("Bob", "Bob@dal.ca", "B00123456"));
        fakeStudents.add(new Student("Alice", "alice@dal.ca", "B00654321"));

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );
        intent.putExtra("student_list", fakeStudents);
        return intent;
    }

    @Test
    public void headerTextView_isDisplayed() {
        onView(withId(R.id.OwnTutorSessionHead))
                .check(matches(isDisplayed()));
    }

    @Test
    public void headerTextView_hasCorrectText() {
        onView(withId(R.id.OwnTutorSessionHead))
                .check(matches(withText(R.string.view_tutor_session)));
    }

    @Test
    public void noStudentTextView_hasCorrectText() {
        onView(withId(R.id.no_student_view))
                .check(matches(withText(R.string.no_student_text)));
    }

    @Test
    public void whenNoStudents_listViewIsEmpty() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );
        intent.putExtra("student_list", new ArrayList<Student>());

        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                ListView listView = activity.findViewById(R.id.registered_students);
                int count = (listView.getAdapter() == null) ? 0 : listView.getAdapter().getCount();
                assertEquals(0, count);
            });
        }
    }

    @Test
    public void noStudentTextView_isGone_whenStudentsExist() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onView(withId(R.id.no_student_view))
                    .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        }
    }

    @Test
    public void whenStudentsExist_listViewShowsItems() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onView(withId(R.id.registered_students))
                    .check(matches(isDisplayed()));
            onView(withId(R.id.no_student_view))
                    .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
            onData(anything())
                    .inAdapterView(withId(R.id.registered_students))
                    .atPosition(0)
                    .perform(click());
        }
    }

    @Test
    public void whenStudentsExist_firstListItemIsClickable() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onData(anything())
                    .inAdapterView(withId(R.id.registered_students))
                    .atPosition(0)
                    .perform(click());
        }
    }

    @Test
    public void whenStudentsExist_noStudentLabelIsHidden() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onView(withId(R.id.no_student_view))
                    .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        }
    }

    @Test
    public void clickingStudent_showsPopupWithStudentName() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onData(anything()).inAdapterView(withId(R.id.registered_students))
                    .atPosition(0).perform(click());
            onView(withText("Bob Information"))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void clickingStudent_showsPopupWithStudentEmail() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onData(anything()).inAdapterView(withId(R.id.registered_students))
                    .atPosition(0).perform(click());
            onView(withText(containsString("Bob@dal.ca")))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void dialog_closesWhenDismissed() {
        try (ActivityScenario<ViewTutorSessionActivity> ignored =
                     ActivityScenario.launch(intentWithStudents())) {
            onData(anything()).inAdapterView(withId(R.id.registered_students))
                    .atPosition(0).perform(click());
            onView(withText("Close")).perform(click());
            onView(withText("Bob Information")).check(doesNotExist());
        }
    }
}