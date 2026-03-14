package com.example.daltutor.data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.daltutor.R;
import com.example.daltutor.core.TutorialValidator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Class to handle interactions with the Firebase database regarding tutorial registration.
 */
public class FirebaseTutorialRegistration implements TutorialRegistration {
    private final Context context;
    private final DatabaseReference tutorialRef;
    private final DatabaseReference usersRef;
    private final String userID;
    private List<String> registeredUsers = new ArrayList<>();
    private int registrationCapacity;
    private int registrationCurrent;

    /**
     * Class constructor.
     * @param context context of the method calling
     * @param tutorialID
     * @param userID
     */
    public FirebaseTutorialRegistration(Context context, String tutorialID, String userID) {
        this.tutorialRef = FirebaseDatabase.getInstance().getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
        this.usersRef = tutorialRef.child("registeredUsers");
        this.context = context;
    }

    /**
     * Method to register the user for a tutorial and handle errors that can occur.
     * @param callback a callback to keep the interactions between classes synchronous.
     */
    public void register(TutorialRegistrationCallback callback) {
        tutorialRef.child("maxCapacity").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                registrationCapacity = snapshot.getValue(Integer.class);

                usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        registeredUsers.clear();
                        for (DataSnapshot child : dataSnapshot.getChildren()) {
                            registeredUsers.add(child.getValue(String.class));
                        }

                        registrationCurrent = registeredUsers.size();

                        if (TutorialValidator.isFull(registrationCurrent, registrationCapacity)) {
                            callback.onResult(context.getString(R.string.tutorial_full));
                            return;
                        }

                        if (userInTutorial()) {
                            callback.onResult(context.getString(R.string.tutorial_user_already_registered));
                            return;
                        }

                        usersRef.child(String.valueOf(registrationCurrent))
                                .setValue(userID)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        callback.onResult(context.getString(R.string.tutorial_registration_successful));
                                    } else {
                                        callback.onResult(context.getString(R.string.tutorial_not_found));
                                    }
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onResult(context.getString(R.string.tutorial_not_found));
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResult(context.getString(R.string.tutorial_not_found));
            }
        });
    }

    /**
     * Method to check if the user attempting to register is already in the tutorial.
     * @return if the user is registered already
     */
    public boolean userInTutorial() {
        return registeredUsers.contains(userID);
    }
}
