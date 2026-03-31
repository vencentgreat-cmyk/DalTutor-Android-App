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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class NotificationListActivity extends AppCompatActivity {

    private LinearLayout notificationList;
    private boolean firstItem = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_list);

        notificationList = findViewById(R.id.notificationList);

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
                                addNotificationItem(tutorial);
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