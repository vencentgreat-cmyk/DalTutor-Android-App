package com.example.daltutor.payment;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.daltutor.model.TutorPayout;
import com.example.daltutor.ui.PayoutHistoryViewModel;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PaymentHistoryViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private PayoutRepository mockRepository;
    private PayoutHistoryViewModel viewModel;

    @Before
    public void setUp() {
        mockRepository = mock(PayoutRepository.class);
        viewModel = new PayoutHistoryViewModel(mockRepository);
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_setsLoadingTrue_beforeCallback() {
        viewModel.loadPayments("tutor-123");
        assertEquals(Boolean.TRUE, viewModel.getLoading().getValue());
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_onSuccess_updatesPaymentsLiveData() {
        TutorPayout p1 = new TutorPayout("1", "tutor-123", "2026-03", 500.0, "PAID", 1743465600000L, 4);
        TutorPayout p2 = new TutorPayout("2", "tutor-123", "2026-02", 300.0, "PAID", 1740787200000L, 3);
        List<TutorPayout> expected = Arrays.asList(p1, p2);

        doAnswer(inv -> {
            // cast to the new decoupled interface
            ((FetchPaymentsCallback) inv.getArgument(1)).onSuccess(expected);
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        List<TutorPayout> result = viewModel.getPayments().getValue();
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_resultsAreMostRecentFirst() {
        TutorPayout older = new TutorPayout("2", "tutor-123", "2026-01", 200.0, "PAID", 1735689600000L, 2);
        TutorPayout newer = new TutorPayout("1", "tutor-123", "2026-03", 500.0, "PAID", 1743465600000L, 4);
        List<TutorPayout> ascendingFromDb = Arrays.asList(older, newer);

        doAnswer(inv -> {
            ((FetchPaymentsCallback) inv.getArgument(1)).onSuccess(ascendingFromDb);
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        List<TutorPayout> result = viewModel.getPayments().getValue();
        assertNotNull(result);
        assertEquals("2026-03", result.get(0).getMonth());
        assertEquals("2026-01", result.get(1).getMonth());
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_onError_updatesErrorLiveData() {
        doAnswer(inv -> {
            // Updated to use the new .onError() method instead of .onFailure()
            ((FetchPaymentsCallback) inv.getArgument(1))
                    .onError(new Exception("Network error"));
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        assertEquals("Network error", viewModel.getError().getValue());
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_onEmptyList_setsEmptyPayments() {
        doAnswer(inv -> {
            ((FetchPaymentsCallback) inv.getArgument(1))
                    .onSuccess(Collections.emptyList());
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        assertTrue(viewModel.getPayments().getValue().isEmpty());
    }

    @Test
    @Ignore("Implementation pending")
    public void loadPayments_callsRepositoryWithCorrectTutorId() {
        viewModel.loadPayments("tutor-abc");
        verify(mockRepository).getPaymentsForTutor(eq("tutor-abc"), any());
    }
}