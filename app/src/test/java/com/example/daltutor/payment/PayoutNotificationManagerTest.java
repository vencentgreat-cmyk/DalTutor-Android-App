package com.example.daltutor.payment;

import static org.junit.Assert.*;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowNotificationManager;

import static org.robolectric.Shadows.shadowOf;

/**
 * Robolectric tests for PayoutNotificationManager.
 * Runs on the JVM with a simulated Android environment
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = Build.VERSION_CODES.TIRAMISU)
public class PayoutNotificationManagerTest {

    private Context context;
    private PayoutNotificationManager manager;
    private ShadowNotificationManager shadowNm;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();

        ShadowApplication shadowApp = shadowOf((android.app.Application) context);
        shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS);

        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        shadowNm = shadowOf(nm);

        shadowNm.setNotificationsEnabled(true);
        manager = new PayoutNotificationManager(context);
    }

    @Test
    public void constructor_registersNotificationChannel() {
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationChannel channel = nm.getNotificationChannel(
                PayoutNotificationManager.CHANNEL_ID);

        assertNotNull("Channel should be registered on construction", channel);
        assertEquals(PayoutNotificationManager.CHANNEL_NAME, channel.getName());
    }

    @Test
    public void notifySuccess_postsOneNotification() {
        manager.notifySuccess(120.50, "PAY-001");
        assertEquals(1, shadowNm.getAllNotifications().size());
    }

    @Test
    public void notifySuccess_notificationContainsAmount() {
        manager.notifySuccess(75.00, "PAY-002");
        Notification n = shadowNm.getAllNotifications().get(0);
        String ticker = n.tickerText != null ? n.tickerText.toString() : "";
        // Amount should appear somewhere in the visible text
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text  = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        String combined = (title != null ? title : "") + " " + (text != null ? text : "");
        assertTrue("Notification should mention the payout amount",
                combined.contains("75") || combined.contains("75.00"));
    }

    @Test
    public void notifySuccess_usesCorrectChannel() {
        manager.notifySuccess(50.00, "PAY-003");
        Notification n = shadowNm.getAllNotifications().get(0);
        assertEquals(PayoutNotificationManager.CHANNEL_ID, n.getChannelId());
    }

    @Test
    public void notifyFailure_postsOneNotification() {
        manager.notifyFailure();
        assertEquals(1, shadowNm.getAllNotifications().size());
    }

    @Test
    public void notifyFailure_usesCorrectChannel() {
        manager.notifyFailure();
        Notification n = shadowNm.getAllNotifications().get(0);
        assertEquals(PayoutNotificationManager.CHANNEL_ID, n.getChannelId());
    }

    @Test
    public void notifyNoSessions_postsOneNotification() {
        manager.notifyNoSessions();
        assertEquals(1, shadowNm.getAllNotifications().size());
    }

    @Test
    public void multipleNotifications_replaceEachOther_onlyOneVisible() {
        manager.notifySuccess(100.00, "PAY-004");
        manager.notifyFailure();
        assertEquals("Same ID — only one notification should be active",
                1, shadowNm.getAllNotifications().size());
    }
}