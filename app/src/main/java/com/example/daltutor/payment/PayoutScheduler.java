package com.example.daltutor.payment;

import android.content.Context;
import android.util.Log;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

/**
 * Schedules PayoutWorker to run once a month.
 */
public class PayoutScheduler {
    private PayoutScheduler() {
        /* This utility class should not be instantiated */
    }

    private static final String WORK_NAME = "monthly_payout";

    /**
     * Enqueues a periodic monthly payout job if one isn't already scheduled.
     * Called every time the app starts.
     *
     * @param context application context
     */
    public static void schedule(Context context) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextFirst = now.withDayOfMonth(1)
                .withHour(9).withMinute(0).withSecond(0)
                .plusMonths(now.getDayOfMonth() == 1 ? 0 : 1);

        long initialDelayMinutes = ChronoUnit.MINUTES.between(now, nextFirst);
        if (initialDelayMinutes < 0) initialDelayMinutes = 0;

        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                PayoutWorker.class, 30, TimeUnit.DAYS)
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }
}