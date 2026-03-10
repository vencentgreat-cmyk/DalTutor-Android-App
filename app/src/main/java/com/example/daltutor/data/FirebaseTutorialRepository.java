package com.example.daltutor.data;

import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseTutorialRepository {

    private final DatabaseReference tutorialsRef;

    public FirebaseTutorialRepository() {
        this(FirebaseDatabase.getInstance());
    }

    public FirebaseTutorialRepository(FirebaseDatabase database) {
        this.tutorialsRef = database.getReference().child("tutorials");
    }

    public void saveTutorial(Tutorial tutorial,
                             DatabaseReference.CompletionListener completionListener) {
        // TODO: implement
    }

}
