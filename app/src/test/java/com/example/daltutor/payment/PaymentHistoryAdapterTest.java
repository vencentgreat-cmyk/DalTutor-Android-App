package com.example.daltutor.payment;

import static org.junit.Assert.*;

import com.example.daltutor.model.TutorPayout;
import com.example.daltutor.ui.PayoutHistoryAdapter;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Arrays;

public class PaymentHistoryAdapterTest {

    private PayoutHistoryAdapter adapter;

    @Before
    public void setUp() {
        adapter = new PayoutHistoryAdapter();
    }

    @Test
    @Ignore("Implementation pending")
    public void setPayments_updatesItemCount() {
        adapter.setPayments(Arrays.asList(
                new TutorPayout("1", "t1", "2026-03", 500.0, "PAID", 1743465600000L, 4),
                new TutorPayout("2", "t1", "2026-02", 300.0, "PAID", 1740787200000L, 3)
        ));
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    @Ignore("Implementation pending")
    public void setPayments_emptyList_itemCountIsZero() {
        adapter.setPayments(Arrays.asList());
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    @Ignore("Implementation pending")
    public void getPayments_returnsCorrectMonthAndSessionCount() {
        TutorPayout p = new TutorPayout("1", "t1", "2026-03", 500.0, "PAID", 1743465600000L, 4);
        adapter.setPayments(Arrays.asList(p));
        assertEquals("2026-03", adapter.getPayments().get(0).getMonth());
        assertEquals(4, adapter.getPayments().get(0).getSessionCount());
    }
}