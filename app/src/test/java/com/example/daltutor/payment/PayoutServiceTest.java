package com.example.daltutor.payment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.daltutor.model.SessionPayment;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for PayoutService.
 */
@RunWith(MockitoJUnitRunner.class)
public class PayoutServiceTest {

    private static final String TUTOR_ID = "tutor-123";
    private static final String EMAIL    = "tutor@paypal.com";
    private static final String BATCH_ID = "BATCH-XYZ";

    @Mock private PayPalLinkRepository       linkRepo;
    @Mock private SessionPaymentRepository   sessionRepo;
    @Mock private PayPalPayoutGateway        gateway;
    @Mock private PayoutRepository           payoutRepo;

    private PayoutService sut;

    @Before
    public void setUp() {
        sut = new PayoutService(linkRepo, sessionRepo, gateway, payoutRepo);
    }

    // helpers
    private void givenEmail(String email) {
        doAnswer(inv -> {
            ((PayPalLinkRepository.FetchEmailCallback) inv.getArgument(1)).onResult(email);
            return null;
        }).when(linkRepo).getPayPalEmail(eq(TUTOR_ID), any());
    }

    private void givenEmailError() {
        doAnswer(inv -> {
            ((PayPalLinkRepository.FetchEmailCallback) inv.getArgument(1))
                    .onError(new RuntimeException("DB error"));
            return null;
        }).when(linkRepo).getPayPalEmail(eq(TUTOR_ID), any());
    }

    private void givenSessions(List<SessionPayment> sessions) {
        doAnswer(inv -> {
            ((SessionPaymentRepository.FetchCallback) inv.getArgument(2)).onSuccess(sessions);
            return null;
        }).when(sessionRepo).getPendingPayouts(eq(TUTOR_ID), anyString(), any());
    }

    private void givenSessionError() {
        doAnswer(inv -> {
            ((SessionPaymentRepository.FetchCallback) inv.getArgument(2))
                    .onError(new RuntimeException("fetch error"));
            return null;
        }).when(sessionRepo).getPendingPayouts(eq(TUTOR_ID), anyString(), any());
    }

    private void givenGatewaySuccess() {
        doAnswer(inv -> {
            ((PayPalPayoutGateway.GatewayCallback) inv.getArgument(3)).onSuccess(BATCH_ID);
            return null;
        }).when(gateway).sendPayout(anyString(), anyDouble(), anyString(), any());
    }

    private void givenGatewayFailure() {
        doAnswer(inv -> {
            ((PayPalPayoutGateway.GatewayCallback) inv.getArgument(3))
                    .onFailure(new RuntimeException("PayPal error"));
            return null;
        }).when(gateway).sendPayout(anyString(), anyDouble(), anyString(), any());
    }

    private void givenSaveSuccess() {
        doAnswer(inv -> {
            ((PayoutRepository.SaveCallback) inv.getArgument(1)).onSuccess();
            return null;
        }).when(payoutRepo).savePayout(any(), any());
    }

    private SessionPayment session(double amount) {
        return new SessionPayment("s1", TUTOR_ID, "student-1", amount, "2025-04");
    }

    // missing PayPal account tests
    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_whenNoEmailLinked_callsOnMissingPayPalAccount() {
        givenEmail(null);
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onMissingPayPalAccount();
        verifyNoInteractions(gateway, payoutRepo);
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_whenEmailIsBlank_callsOnMissingPayPalAccount() {
        givenEmail("  ");
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onMissingPayPalAccount();
        verifyNoInteractions(gateway);
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_whenEmailFetchFails_callsOnFailure() {
        givenEmailError();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onFailure(any());
        verifyNoInteractions(gateway);
    }

    // payout triggered for paid sessions
    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_withSessions_callsGatewayWithCorrectTotal() {
        givenEmail(EMAIL);
        givenSessions(Arrays.asList(session(50.0), session(75.0)));
        givenGatewaySuccess();
        givenSaveSuccess();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(gateway).sendPayout(eq(EMAIL), eq(125.0), anyString(), any());
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_withNoSessions_skipsGatewayAndCallsOnSuccess() {
        givenEmail(EMAIL);
        givenSessions(Collections.emptyList());
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verifyNoInteractions(gateway, payoutRepo);
        verify(callback).onSuccess(null);
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_whenSessionFetchFails_callsOnFailure() {
        givenEmail(EMAIL);
        givenSessionError();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onFailure(any());
        verifyNoInteractions(gateway);
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_onSuccess_persistsSuccessRecord() {
        givenEmail(EMAIL);
        givenSessions(Collections.singletonList(session(100.0)));
        givenGatewaySuccess();
        givenSaveSuccess();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(payoutRepo).savePayout(
                argThat(p -> PayoutService.STATUS_SUCCESS.equals(p.getStatus())
                        && p.getAmountCAD() == 100.0
                        && TUTOR_ID.equals(p.getTutorId())
                        && p.getSessionCount() == 1),
                any()
        );
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_onSuccess_callsOnSuccess() {
        givenEmail(EMAIL);
        givenSessions(Collections.singletonList(session(100.0)));
        givenGatewaySuccess();
        givenSaveSuccess();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onSuccess(anyString());
        verify(callback, never()).onFailure(any());
    }

    // failed payout
    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_onGatewayFailure_persistsFailedRecord() {
        givenEmail(EMAIL);
        givenSessions(Collections.singletonList(session(80.0)));
        givenGatewayFailure();
        givenSaveSuccess();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(payoutRepo).savePayout(
                argThat(p -> PayoutService.STATUS_FAILED.equals(p.getStatus())
                        && TUTOR_ID.equals(p.getTutorId())),
                any()
        );
    }

    @Test
    @Ignore("Implementation pending")
    public void triggerMonthlyPayout_onGatewayFailure_callsOnFailure() {
        givenEmail(EMAIL);
        givenSessions(Collections.singletonList(session(80.0)));
        givenGatewayFailure();
        givenSaveSuccess();
        PayoutService.PayoutResultCallback callback = mock(PayoutService.PayoutResultCallback.class);

        sut.triggerMonthlyPayout(TUTOR_ID, callback);

        verify(callback).onFailure(any());
        verify(callback, never()).onSuccess(any());
    }
}