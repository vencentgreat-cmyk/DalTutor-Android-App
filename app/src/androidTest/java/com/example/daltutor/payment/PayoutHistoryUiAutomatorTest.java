package com.example.daltutor.payment;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import com.example.daltutor.ui.PayoutHistoryActivity;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PayoutHistoryUiAutomatorTest {

    private static final int TIMEOUT_MS = 3000;
    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, PayoutHistoryActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg(context.getPackageName())), TIMEOUT_MS);
    }

    @Test
    @Ignore("Implementation pending")
    public void paymentHistoryScreen_isVisible() {
        UiObject2 recycler = device.wait(
                Until.findObject(By.res("com.example.daltutor", "rv_payment_history")),
                TIMEOUT_MS
        );
        assertNotNull("RecyclerView should be visible", recycler);
    }

    @Test
    @Ignore("Implementation pending")
    public void progressBar_isNotVisible_byDefault() {
        // progress bar should be gone initially
        UiObject2 progressBar = device.findObject(
                By.res("com.example.daltutor", "progress_bar")
        );
        // shell activity does not show/hide it yet, so this will fail until implemented
        assertNull("Progress bar should not be visible", progressBar);
    }
}