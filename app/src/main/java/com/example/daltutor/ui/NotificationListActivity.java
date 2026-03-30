package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.daltutor.R;

public class NotificationListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_list);

        View notificationItem = findViewById(R.id.notificationItem);
        notificationItem.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationListActivity.this, TutorialDetailActivity.class);
            startActivity(intent);
        });
    }
}