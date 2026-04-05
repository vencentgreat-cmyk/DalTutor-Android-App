package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Displays a list of tutorial notifications filtered by the student's preferred subject.
 * Fetches the current user's notification preferences from Firebase before loading tutorials.
 */
public class NotificationListActivity extends AppCompatActivity {

    private LinearLayout notificationList;
    private boolean firstItem = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_list);

        notificationList = findViewById(R.id.notificationList);

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (uid == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseDatabase.getInstance().getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot userSnapshot) {
                        Boolean notificationsEnabled = userSnapshot.child("notificationsEnabled").getValue(Boolean.class);
                        String preferredSubject = userSnapshot.child("preferredSubject").getValue(String.class);

                        if (notificationsEnabled != null && !notificationsEnabled) {
                            Toast.makeText(NotificationListActivity.this,
                                    "Notifications are disabled", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        loadTutorials(preferredSubject);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(NotificationListActivity.this,
                                "Failed to load user data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Fetches all tutorials from Firebase and populates the list with those matching
     * the student's preferred subject. If preferredSubject is null, all tutorials are shown.
     *
     * @param preferredSubject the subject code to filter by, or null to show all
     */
    private void loadTutorials(String preferredSubject) {
        FirebaseDatabase.getInstance().getReference("tutorials")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        notificationList.removeAllViews();
                        firstItem = true;
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Tutorial tutorial = child.getValue(Tutorial.class);
                            if (tutorial != null) {
                                tutorial.setId(child.getKey());
                                if (preferredSubject == null ||
                                        preferredSubject.equals(tutorial.getClassSubjectCode())) {
                                    addNotificationItem(tutorial);
                                }
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(NotificationListActivity.this,
                                "Failed to load notifications", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Creates and adds a button for the given tutorial to the notification list.
     * Clicking the button navigates to TutorialDetailActivity.
     *
     * @param tutorial the tutorial to display as a notification item
     */
    private void addNotificationItem(Tutorial tutorial) {
        Button item = new Button(this);

        if (firstItem) {
            item.setContentDescription("notificationItem");
            firstItem = false;
        }

        String label = tutorial.getTitle() != null ? tutorial.getTitle() :
                tutorial.getClassSubjectCode() + " " + tutorial.getClassNumericCode();
        item.setText("New tutorial: " + label);
        item.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        item.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationListActivity.this, TutorialDetailActivity.class);
            intent.putExtra("SESSION_ID", tutorial.getId());
            intent.putExtra("TITLE", tutorial.getTitle());
            intent.putExtra("COURSE_CODE", tutorial.getClassSubjectCode() + " " + tutorial.getClassNumericCode());
            intent.putExtra("DESCRIPTION", tutorial.getDescription());
            intent.putExtra("DATE_TIME", tutorial.getDateTime());
            intent.putExtra("LOCATION_NAME", tutorial.getLocationName());
            startActivity(intent);
        });

        notificationList.addView(item);
    }
}