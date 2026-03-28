package com.example.daltutor.payment;

import static org.junit.Assert.*;

import com.example.daltutor.model.TutorPayout;
import com.example.daltutor.ui.PayoutHistoryAdapter;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

public class PayoutHistoryAdapterTest {

    private PayoutHistoryAdapter adapter;

    @Before
    public void setUp() {
        adapter = new PayoutHistoryAdapter();
    }

    @Test
    public void setPayouts_updatesItemCount() {
        adapter.setPayouts(Arrays.asList(
                new TutorPayout("1", "t1", "2026-03", 500.0, "PAID", 1743465600000L, 4),
                new TutorPayout("2", "t1", "2026-02", 300.0, "PAID", 1740787200000L, 3)
        ));
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void setPayouts_emptyList_itemCountIsZero() {
        adapter.setPayouts(Arrays.asList());
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void getPayouts_returnsCorrectMonthAndSessionCount() {
        TutorPayout p = new TutorPayout("1", "t1", "2026-03", 500.0, "PAID", 1743465600000L, 4);
        adapter.setPayouts(Arrays.asList(p));
        assertEquals("2026-03", adapter.getPayouts().get(0).getMonth());
        assertEquals(4, adapter.getPayouts().get(0).getSessionCount());
    }
}