package com.example.daltutor.data;

import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Firebase Realtime Database implementation of TutorialRepository
 */
public class FirebaseTutorialRepository implements TutorialRepository {

    private final DatabaseReference tutorialsRef;

    /**
     * Production constructor using the default FirebaseDatabase instance.
     */
    public FirebaseTutorialRepository() {
        this(FirebaseDatabase.getInstance());
    }

    /**
     * Testable constructor with an injected FirebaseDatabase instance.
     *
     * @param database the Firebase database to use
     */
    public FirebaseTutorialRepository(FirebaseDatabase database) {
        this.tutorialsRef = database.getReference().child("tutorials");
    }


    @Override
    public void fetchAllTutorials(TutorialCallback callback) {
        tutorialsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Tutorial> tutorials = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Tutorial tutorial = child.getValue(Tutorial.class);
                    if (tutorial != null) {
                        tutorial.setId(child.getKey());
                        tutorials.add(tutorial);
                    }
                }
                callback.onSuccess(tutorials);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.toException());
            }
        });
    }

    /**
     * Persists the given tutorial under a new auto-generated push key.
     * The generated key is written back to the tutorial via the Tutorial object
     *
     * @param tutorial           the tutorial to save
     * @param completionListener optional callback invoked on success or failure; may be null
     */
    @Override
    public void saveTutorial(Tutorial tutorial,
                             DatabaseReference.CompletionListener completionListener) {
        DatabaseReference newRef = tutorialsRef.push();
        tutorial.setId(newRef.getKey());
        if (completionListener != null) {
            newRef.setValue(tutorial, completionListener);
        } else {
            newRef.setValue(tutorial);
        }
    }

    public void registerUserForTutorial(String tutorialId, String studentId) {
        // TODO
    }

    public void getTutorial(String tutorialId) {
        // TODO
    }
}