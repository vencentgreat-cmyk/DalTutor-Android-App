package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Settings screen that allows the current user to toggle tutorial notifications on or off.
 * The toggle state is persisted to Firebase under users/{uid}/notificationsEnabled.
 */
public class SettingsActivity extends AppCompatActivity {

    private Switch notificationToggle;
    private boolean isLoading = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DatabaseReference userRef;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        notificationToggle = findViewById(R.id.notificationToggle);

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (uid == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

        userRef.child("notificationsEnabled").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Boolean enabled = snapshot.getValue(Boolean.class);
                isLoading = true;
                notificationToggle.setChecked(enabled == null || enabled);
                isLoading = false;
            }

            @Override
            public void onCancelled(DatabaseError error) {
                isLoading = false;
            }
        });

        notificationToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isLoading) {
                userRef.child("notificationsEnabled").setValue(isChecked);
            }
        });
    }
}