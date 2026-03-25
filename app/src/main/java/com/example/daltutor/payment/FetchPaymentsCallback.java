package com.example.daltutor.payment;

import com.example.daltutor.model.TutorPayout;
import java.util.List;

public interface FetchPaymentsCallback {
    void onSuccess(List<TutorPayout> payments);
    void onError(Exception e);
}