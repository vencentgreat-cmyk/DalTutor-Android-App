package com.example.daltutor.payment;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import android.content.Context;

import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Unit tests for PayPalSdkPayoutGateway.
 */
@RunWith(MockitoJUnitRunner.class)
public class PayPalSdkPayoutGatewayTest {

    @Mock private Context                          mockContext;
    @Mock private PayPalPayoutGateway.GatewayCallback mockCallback;
    @Mock private PaymentConfirmation              mockConfirmation;

    private static final String CLIENT_ID    = "sandbox-client-id";
    private static final String EMAIL        = "tutor@test.com";
    private static final double AMOUNT       = 99.50;
    private static final String NOTE         = "DalTutor payout for 2025-03";
    private static final String FAKE_BATCH   = "PAYID-TESTBATCH001";

    private PayPalSdkPayoutGateway gateway;

    @Before
    public void setUp() {
        gateway = new PayPalSdkPayoutGateway(mockContext, CLIENT_ID);
    }

    @Test
    @Ignore("Implementation pending")
    public void handleConfirmation_validConfirmation_callsOnSuccess() {
        when(mockConfirmation.getProofOfPayment()).thenReturn(null);// proof present is enough
        // simulate Activity delivering a successful result
        gateway.handleSuccess(mockConfirmation, mockCallback);

        verify(mockCallback).onSuccess(any());
        verify(mockCallback, never()).onFailure(any());
    }

    @Test
    @Ignore("Implementation pending")
    public void handleFailure_callsOnFailure() {
        Exception error = new Exception("User cancelled");
        gateway.handleFailure(error, mockCallback);

        verify(mockCallback).onFailure(error);
        verify(mockCallback, never()).onSuccess(any());
    }

    @Test
    @Ignore("Implementation pending")
    public void handleCancellation_callsOnFailure() {
        gateway.handleCancellation(mockCallback);

        verify(mockCallback).onFailure(any(Exception.class));
        verify(mockCallback, never()).onSuccess(any());
    }

    @Test
    @Ignore("Implementation pending")
    public void buildPayment_isCreatedCorrectly() {
        PayPalPayment payment = gateway.buildPayment(AMOUNT, NOTE);

        assertNotNull("Payment object should be created", payment);
        assertTrue("Payment should be valid", payment.isProcessable());
    }
}