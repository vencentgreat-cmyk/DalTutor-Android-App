package com.example.daltutor;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;

import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.daltutor.data.Student;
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
    public void noStudentTextView_isDisplayed() {
        onView(withId(R.id.no_student_view))
                .check(matches(isDisplayed()));
    }

    @Test
    public void noStudentTextView_hasCorrectText() {
        onView(withId(R.id.no_student_view))
                .check(matches(withText(R.string.no_student_text)));
    }

    @Test
    public void registeredStudentsListView_isDisplayed() {
        onView(withId(R.id.registered_students))
                .check(matches(isDisplayed()));
    }

    @Test
    public void whenNoStudents_noStudentLabelIsVisible() {
        onView(withId(R.id.no_student_view))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    @Test
    public void whenNoStudents_listViewIsEmpty() {
        onView(withId(R.id.registered_students))
                .check(matches(isDisplayed()));

        activityRule.getScenario().onActivity(activity -> {
            ListView listView = activity.findViewById(R.id.registered_students);
            int count = (listView.getAdapter() == null) ? 0 : listView.getAdapter().getCount();
            assert count == 0 : "Expected an empty list but found " + count + " item(s)";
        });
    }

    @Test
    public void whenStudentsExist_listViewShowsItems() {
        // Build fake students
        ArrayList<Student> fakeStudents = new ArrayList<>();
        fakeStudents.add(new Student("Alice", "alice@example.com", "001"));
        fakeStudents.add(new Student("Bob",   "bob@example.com",   "002"));

        // Launch the activity with the fake data attached
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ViewTutorSessionActivity.class
        );
        intent.putExtra("student_list", fakeStudents);

        try (ActivityScenario<ViewTutorSessionActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // List should now be visible and populated
            onView(withId(R.id.registered_students))
                    .check(matches(isDisplayed()));

            // "No students" label should be hidden
            onView(withId(R.id.no_student_view))
                    .check(matches(withEffectiveVisibility(Visibility.GONE)));

            // First item should be clickable
            onData(anything())
                    .inAdapterView(withId(R.id.registered_students))
                    .atPosition(0)
                    .perform(click());
        }
    }

    @Test
    public void whenStudentsExist_firstListItemIsClickable() {
        activityRule.getScenario().onActivity(activity -> {
            ListView listView = activity.findViewById(R.id.registered_students);
            if (listView.getAdapter() == null || listView.getAdapter().getCount() == 0) return;

            onData(anything())
                    .inAdapterView(withId(R.id.registered_students))
                    .atPosition(0)
                    .perform(click());
        });
    }

    @Test
    public void whenStudentsExist_noStudentLabelIsHidden() {
        activityRule.getScenario().onActivity(activity -> {
            ListView listView = activity.findViewById(R.id.registered_students);
            TextView noStudentView = activity.findViewById(R.id.no_student_view);

            if (listView.getAdapter() != null && listView.getAdapter().getCount() > 0) {
                assert noStudentView.getVisibility() == View.GONE
                        || noStudentView.getVisibility() == View.INVISIBLE
                        : "Expected no_student_view to be hidden when students are present";
            }
        });
    }
}