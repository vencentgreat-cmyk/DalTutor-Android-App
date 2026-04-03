package com.example.daltutor.tutorials;

import static com.google.common.base.CharMatcher.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class UserPreferencesTest {

    @Mock private FirebaseDatabase mockDatabase;
    @Mock private DatabaseReference mockRef;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);

        when(mockDatabase.getReference("users")).thenReturn(mockRef);
        when(mockRef.child(anyString())).thenReturn(mockRef);
        when(mockRef.setValue(any())).thenReturn(mock(Task.class));
    }

}
