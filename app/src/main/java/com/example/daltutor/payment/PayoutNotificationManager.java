package com.example.daltutor.payment;

import android.content.Context;

/**
 * Posts Android notifications to inform tutors of payout outcomes.
 */
public class PayoutNotificationManager {

    static final String CHANNEL_ID   = "payout_channel";
    static final String CHANNEL_NAME = "Payout Notifications";
    static final int    NOTIFICATION_ID = 1001;
    private final Context context = null;

    /**
     * @param context application context
     */
    public PayoutNotificationManager(Context context) {
        // TODO
    }

    /**
     * Shows a success notification with the payout amount.
     *
     * @param amountCAD  the amount paid out in CAD
     * @param paymentId  the payout record ID for reference
     */
    public void notifySuccess(double amountCAD, String paymentId) {
        // TODO
    }

    /**
     * Shows a failure notification prompting the tutor to check the app.
     */
    public void notifyFailure() {
        // TODO
    }

    /**
     * Shows a notification telling the tutor no sessions were found for the period.
     */
    public void notifyNoSessions() {
        // TODO
    }

    private void createChannel() {
        // TODO
    }
}