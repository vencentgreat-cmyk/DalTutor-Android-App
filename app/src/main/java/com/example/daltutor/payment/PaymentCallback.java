package com.example.daltutor.payment;

public interface PaymentCallback {
    void onSuccess(String paymentId, String state);
    void onCancel();
    void onError(Exception e);
}
