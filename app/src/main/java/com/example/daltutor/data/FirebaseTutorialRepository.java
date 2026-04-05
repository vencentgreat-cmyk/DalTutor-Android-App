package com.example.daltutor.data;

import androidx.annotation.NonNull;

import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Firebase Realtime Database implementation of TutorialRepository.
 */
public class FirebaseTutorialRepository implements TutorialRepository {

    private final DatabaseReference tutorialsRef;
    private final DatabaseReference usersRef;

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
        this.usersRef     = database.getReference().child("users");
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
     * Fetches only the tutorials whose createdBy field matches the given tutor UID.
     *
     * @param tutorUid the Firebase UID of the tutor
     * @param callback delivers the filtered list or an error
     */
    @Override
    public void fetchTutorialsByTutor(String tutorUid, TutorialCallback callback) {
        tutorialsRef.orderByChild("createdBy")
                .equalTo(tutorUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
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
     * Resolves the registered students for a tutorial in two steps:
     * 1. Reads registeredUsers UIDs from tutorials/{tutorialId}.
     * 2. Fans out to users/{uid} for each UID to build Student objects.
     * Derives the display name by stripping everything from '@' onward in the email.
     *
     * @param tutorialId the Firebase push-key of the tutorial
     * @param callback   delivers the resolved student list or an error
     */
    @Override
    public void fetchStudentsForTutorial(String tutorialId, StudentCallback callback) {
        tutorialsRef.child(tutorialId)
                .child("registeredUsers")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> uids = new ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            String uid = child.getValue(String.class);
                            if (uid != null) uids.add(uid);
                        }

                        if (uids.isEmpty()) {
                            callback.onSuccess(new ArrayList<>());
                            return;
                        }

                        fetchUsersByUids(uids, callback);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.toException());
                    }
                });
    }

    /**
     * Resolves the tutor ID for a tutorial
     *
     * @param tutorialId the Firebase push-key of the tutorial
     * @param callback   delivers the resolved tutor ID or an error
     */
    @Override
    public void fetchTutorForTutorial(String tutorialId, TutorCallback callback) {
        tutorialsRef.child(tutorialId)
                .child("createdBy")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String uid = snapshot.getValue(String.class);

                        if (uid != null) {
                            callback.onSuccess(uid);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.toException());
                    }
                });
    }

    /**
     * Fans out to users/{uid} for each UID, collecting results and invoking
     * the callback once all fetches have returned.
     *
     * @param uids     the Firebase UIDs to resolve
     * @param callback delivers the assembled student list or an error
     */
    private void fetchUsersByUids(List<String> uids, StudentCallback callback) {
        List<Student> students  = new ArrayList<>();
        int[]         remaining = {uids.size()};

        for (String uid : uids) {
            usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    resolveStudentFromSnapshot(snapshot, uid, students);
                    if (--remaining[0] == 0) callback.onSuccess(students);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (--remaining[0] == 0) callback.onSuccess(students);
                }
            });
        }
    }

    /**
     * Reads email, rating, and numRating from a user snapshot and appends
     * a Student to the list if an email is present.
     *
     * @param snapshot the DataSnapshot for a single user node
     * @param uid      the Firebase UID of the user
     * @param students the list to append the resolved Student to
     */
    private void resolveStudentFromSnapshot(DataSnapshot snapshot, String uid, List<Student> students) {
        String email = snapshot.child("email").getValue(String.class);
        if (email == null) return;

        Double rating = snapshot.child("rating").getValue(Double.class);
        if (rating == null) rating = 0.0;

        Integer numRating = snapshot.child("numRating").getValue(Integer.class);
        if (numRating == null) numRating = 0;

        students.add(new Student(deriveNameFromEmail(email), email, uid, rating, numRating));
    }

    /**
     * Strips everything from the '@' character onward to produce a display name.
     * e.g. "jimmy@dal.ca" → "jimmy"
     *
     * @param email the full email address
     * @return the local part of the email, or the full email if no '@' is present
     */
    private String deriveNameFromEmail(String email) {
        int atIndex = email.indexOf('@');
        return atIndex > 0 ? email.substring(0, atIndex) : email;
    }

    /**
     * Persists the given tutorial under a new auto-generated push key.
     * The generated key is written back to the tutorial via setId().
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
}