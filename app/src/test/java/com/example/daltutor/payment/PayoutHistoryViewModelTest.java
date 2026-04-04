package com.example.daltutor.payment;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.daltutor.model.TutorPayout;
import com.example.daltutor.ui.PayoutHistoryViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PayoutHistoryViewModelTest {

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
    public void loadPayments_setsLoadingTrue_beforeCallback() {
        viewModel.loadPayments("tutor-123");
        assertEquals(Boolean.TRUE, viewModel.getLoading().getValue());
    }

    @Test
    public void loadPayments_onSuccess_updatesPayoutsLiveData() {
        TutorPayout p1 = new TutorPayout("1", "tutor-123", "2026-03", 500.0, "PAID", 1743465600000L, 4);
        TutorPayout p2 = new TutorPayout("2", "tutor-123", "2026-02", 300.0, "PAID", 1740787200000L, 3);

        doAnswer(inv -> {
            ((PayoutRepository.FetchPaymentsCallback) inv.getArgument(1)).onSuccess(Arrays.asList(p1, p2));
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        List<TutorPayout> result = viewModel.getPayouts().getValue();
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void loadPayments_resultsAreMostRecentFirst() {
        TutorPayout older = new TutorPayout("2", "tutor-123", "2026-01", 200.0, "PAID", 1735689600000L, 2);
        TutorPayout newer = new TutorPayout("1", "tutor-123", "2026-03", 500.0, "PAID", 1743465600000L, 4);

        doAnswer(inv -> {
            ((PayoutRepository.FetchPaymentsCallback) inv.getArgument(1)).onSuccess(Arrays.asList(older, newer));
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        List<TutorPayout> result = viewModel.getPayouts().getValue();
        assertNotNull(result);
        assertEquals("2026-03", result.get(0).getMonth());
        assertEquals("2026-01", result.get(1).getMonth());
    }

    @Test
    public void loadPayments_onError_updatesErrorLiveData() {
        doAnswer(inv -> {
            ((PayoutRepository.FetchPaymentsCallback) inv.getArgument(1)).onError(new Exception("Network error"));
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        assertEquals("Network error", viewModel.getError().getValue());
    }

    @Test
    public void loadPayments_onEmptyList_setsEmptyPayouts() {
        doAnswer(inv -> {
            ((PayoutRepository.FetchPaymentsCallback) inv.getArgument(1)).onSuccess(Collections.emptyList());
            return null;
        }).when(mockRepository).getPaymentsForTutor(eq("tutor-123"), any());

        viewModel.loadPayments("tutor-123");

        assertTrue(viewModel.getPayouts().getValue().isEmpty());
    }

    @Test
    public void loadPayments_callsRepositoryWithCorrectTutorId() {
        viewModel.loadPayments("tutor-abc");
        verify(mockRepository).getPaymentsForTutor(eq("tutor-abc"), any());
    }
}