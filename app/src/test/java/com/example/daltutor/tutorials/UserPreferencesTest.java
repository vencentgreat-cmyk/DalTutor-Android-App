package com.example.daltutor.tutorials;

import static com.google.common.base.CharMatcher.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.daltutor.data.UserPreferences;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

public class UserPreferencesTest {

    @Mock private FirebaseDatabase mockDatabase;
    @Mock private DatabaseReference mockUsersRef;
    @Mock private DatabaseReference mockPreferencesRef;
    @Mock private String mockUserID = "userID123";

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);

        when(mockDatabase.getReference("users")).thenReturn(mockUsersRef);
        when(mockUsersRef.child(mockUserID + "/preferences")).thenReturn(mockPreferencesRef);
        when(mockPreferencesRef.setValue(any())).thenReturn(mock(Task.class));
    }

    @Test
    public void saveTutorPreferences_writesToFirebase() {
        UserPreferences prefs = new UserPreferences(mockDatabase, mockUserID);

        ArrayList<String> list = new ArrayList<>();
        list.add("Paul");
        list.add("Jack");

        prefs.saveTutorPreferences(list);

        verify(mockPreferencesRef).setValue(list);
    }

    @Test
    public void saveCoursePreferences_writesToFirebase() {
        UserPreferences prefs = new UserPreferences(mockDatabase, mockUserID);

        ArrayList<String> list = new ArrayList<>();
        list.add("CSCI 3130");
        list.add("CSCI 2134");

        prefs.saveCoursePreferences(list);

        verify(mockPreferencesRef).setValue(list);
    }
}
