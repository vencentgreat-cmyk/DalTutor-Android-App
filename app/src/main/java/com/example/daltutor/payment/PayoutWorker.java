package com.example.daltutor.payment;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;

/**
 * WorkManager worker that triggers the monthly payout for the logged-in tutor.
 * Scheduled to run on the first of each month via PayoutScheduler.
 */
public class PayoutWorker extends Worker {

    private static final String TAG = PayoutWorker.class.getName();

    /**
     * @param context the application context
     * @param params worker configuration parameters provided by WorkManager
     */
    public PayoutWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /**
     * Executes the monthly payout for the currently logged-in tutor. Skips execution
     * if it is not the 1st of the month or if no user is logged in. Uses a latch to
     * block until the async payout completes.
     *
     * @return success if the payout succeeded or was skipped, retry if it failed or was interrupted
     */
    @NonNull
    @Override
    public Result doWork() {
        // only run on the 1st of the month
        if (LocalDate.now().getDayOfMonth() != 1) {
            Log.d(TAG, "Not the 1st — skipping payout.");
            return Result.success();
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.w(TAG, "No user logged in — skipping payout.");
            return Result.success();
        }

        String tutorId = user.getUid();
        Log.d(TAG, "Running monthly payout for tutor: " + tutorId);

        PayoutService payoutService = new PayoutService(
                new FirebasePayPalLinkRepository(),
                new FirebaseSessionPaymentRepository(),
                new PayPalSdkPayoutGateway(getApplicationContext(), null),
                new FirebasePayoutRepository()
        );

        CountDownLatch latch = new CountDownLatch(1);
        final Result[] outcome = {Result.success()};

        payoutService.triggerMonthlyPayout(tutorId,
                new PayoutServiceInterface.PayoutResultCallback() {
                    @Override
                    public void onSuccess(String payoutId) {
                        Log.d(TAG, "Payout succeeded — payoutId: " + payoutId);
                        outcome[0] = Result.success();
                        latch.countDown();
                    }

                    @Override
                    public void onMissingPayPalAccount() {
                        Log.w(TAG, "Tutor has no PayPal account linked.");
                        outcome[0] = Result.success(); // not retryable
                        latch.countDown();
                    }

                    @Override
                    public void onFailure(Exception error) {
                        Log.e(TAG, "Payout failed — will retry.", error);
                        outcome[0] = Result.retry();
                        latch.countDown();
                    }
                });
        try {
            latch.await();
        } catch (InterruptedException e) {
            Log.e(TAG, "Worker interrupted", e);
            Thread.currentThread().interrupt();
            return Result.retry();
        }

        return outcome[0];
    }
}