package com.example.daltutor.tutorials;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.daltutor.data.FirebasePreferenceRepository;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class FirebasePreferenceRepositoryTest {

    @Mock private FirebaseDatabase mockDatabase;
    @Mock private DatabaseReference mockRootRef;
    @Mock private DatabaseReference mockUsersRef;
    @Mock private DatabaseReference mockUserChildRef;
    @Mock private DatabaseReference mockFieldRef; // New mock for the specific field
    @Mock private Task<Void> mockTask;

    private final String mockUserID = "testUserID123";

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // Routing the nested database references
        when(mockDatabase.getReference()).thenReturn(mockRootRef);
        when(mockRootRef.child("users")).thenReturn(mockUsersRef);
        when(mockUsersRef.child(mockUserID)).thenReturn(mockUserChildRef);

        // When we look for a specific field (like preferredSubject), return the mockFieldRef
        when(mockUserChildRef.child(anyString())).thenReturn(mockFieldRef);

        // Mocking both updateChildren and removeValue to return the chainable task
        when(mockUserChildRef.updateChildren(any())).thenReturn(mockTask);
        when(mockFieldRef.removeValue()).thenReturn(mockTask);

        // Keep the listener chain from breaking
        when(mockTask.addOnSuccessListener(any())).thenReturn(mockTask);
        when(mockTask.addOnFailureListener(any())).thenReturn(mockTask);
    }

    @Test
    public void savePreferences_updatesChildrenInFirebase() {
        FirebasePreferenceRepository repo = new FirebasePreferenceRepository(mockDatabase);

        repo.savePreferences(mockUserID, "CSCI", "3130", "James Tutor", new FirebasePreferenceRepository.PreferenceCallback() {
            @Override public void onSuccess() {
                /* do nothing */
            }
            @Override public void onFailure(Exception e) {
                /* do nothing */
            }
        });

        verify(mockUserChildRef).updateChildren(any());
    }

    @Test
    public void removePreferenceField_callsFirebaseRemove() {
        FirebasePreferenceRepository repo = new FirebasePreferenceRepository(mockDatabase);

        repo.removePreferenceField(mockUserID, "preferredSubject", new FirebasePreferenceRepository.PreferenceCallback() {
            @Override public void onSuccess() {
                /* do nothing */
            }
            @Override public void onFailure(Exception e) {
                /* do nothing */
            }
        });

        // Verify that we targeted the right field and called removeValue
        verify(mockUserChildRef).child("preferredSubject");
        verify(mockFieldRef).removeValue();
    }
}