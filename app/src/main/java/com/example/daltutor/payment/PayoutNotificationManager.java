package com.example.daltutor.payment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.daltutor.R;

/**
 * Posts Android notifications to inform tutors of payout outcomes.
 * Handles channel creation on API 26+.
 */
public class PayoutNotificationManager {

    static final String CHANNEL_ID   = "payout_channel";
    static final String CHANNEL_NAME = "Payout Notifications";
    static final int    NOTIFICATION_ID = 1001;

    private final Context context;

    /**
     * @param context the application context
     */
    public PayoutNotificationManager(Context context) {
        this.context = context.getApplicationContext();
        createChannel();
    }

    /**
     * @return true if the app has permission to post notifications
     */
    public boolean areNotificationsEnabled() {
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /**
     * Shows a success notification with the payout amount.
     *
     * @param amountCAD the amount paid out in Canadian dollars
     * @param paymentId the payout record ID for reference
     */
    public void notifySuccess(double amountCAD, String paymentId) {
        String title = "Payout Sent!";
        @SuppressLint("DefaultLocale") String text  = String.format("$%.2f CAD has been sent to your PayPal account.", amountCAD);
        post(title, text);
    }

    /**
     * Shows a failure notification prompting the tutor to check the app.
     */
    public void notifyFailure() {
        post("Payout Failed",
                "We couldn't process your payout. Please check the app for details.");
    }

    /**
     * Shows a notification indicating no sessions were found for the period.
     */
    public void notifyNoSessions() {
        post("No Payout This Month",
                "No completed sessions were found for the previous month.");
    }

    @SuppressLint("MissingPermission")
    private void post(String title, String text) {
        // Safety check: If we don't have permission, just bail out.
        if (!areNotificationsEnabled()) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_payment_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID, builder.build());
    }

    private void createChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Notifications about tutor payout status");

        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.createNotificationChannel(channel);
        }
    }
}