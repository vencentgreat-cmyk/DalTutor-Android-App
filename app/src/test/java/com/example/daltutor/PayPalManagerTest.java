package com.example.daltutor;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import android.content.Intent;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.payment.FirebaseSessionPaymentRepository;
import com.example.daltutor.payment.PayPalManager;
import com.example.daltutor.payment.PaymentCallback;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PaymentActivity;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

public class PayPalManagerTest {

    @Mock
    AppCompatActivity activity;

    @Mock
    PaymentCallback callback;

    @Mock
    ActivityResultLauncher<Intent> launcher;

    @Mock
    FirebaseSessionPaymentRepository paymentRepository;

    @Mock
    FirebaseTutorialRepository tutorialRepository;

    private PayPalManager manager;

    private ActivityResultCallback callbackCaptor;

    @Mock
    PayPalConfiguration mockConfig;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);

        when(activity.registerForActivityResult(
                any(),
                any()
        )).thenAnswer(invocation -> {
            callbackCaptor = invocation.getArgument(1);
            return launcher;
        });

        manager = new PayPalManager(activity, callback, mockConfig, paymentRepository, tutorialRepository);
    }

    @Test
    public void processPayment_launchesActivity() {
        BigDecimal amount = new BigDecimal("10.00");

        manager.processPayment(amount, "student_01", "tutorial_01");

        verify(launcher).launch(any(Intent.class));
    }

    @Test
    public void onCancel_callsCallback() {
        androidx.activity.result.ActivityResult result =
                new androidx.activity.result.ActivityResult(RESULT_CANCELED, null);

        callbackCaptor.onActivityResult(result);

        verify(callback).onCancel();
    }

    @Test
    public void onInvalid_callsError() {
        androidx.activity.result.ActivityResult result =
                new androidx.activity.result.ActivityResult(
                        PaymentActivity.RESULT_EXTRAS_INVALID,
                        null
                );

        callbackCaptor.onActivityResult(result);

        verify(callback).onError(any(Exception.class));
    }

    @Test
    public void resultOk_withoutConfirmation_doesNothing() {
        Intent data = new Intent();

        androidx.activity.result.ActivityResult result =
                new androidx.activity.result.ActivityResult(RESULT_OK, data);

        callbackCaptor.onActivityResult(result);

        verify(callback, never()).onSuccess(any(), any());
    }
}