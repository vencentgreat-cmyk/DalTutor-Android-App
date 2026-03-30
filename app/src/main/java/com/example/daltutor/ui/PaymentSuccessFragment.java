package com.example.daltutor.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.daltutor.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PaymentSuccessFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PaymentSuccessFragment extends BottomSheetDialogFragment {

    private static final String PAYMENT_ID = "payment_id";
    private static final String STATE = "state";

    private String mPaymentId;
    private String mPaymentState;

    public PaymentSuccessFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param paymentId Id of the payment.
     * @param state State of the payment.
     * @return A new instance of fragment PaymentSuccessFragment.
     */
    public static PaymentSuccessFragment newInstance(String paymentId, String state) {
        PaymentSuccessFragment fragment = new PaymentSuccessFragment();
        Bundle args = new Bundle();
        args.putString(PAYMENT_ID, paymentId);
        args.putString(STATE, state);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mPaymentId = getArguments().getString(PAYMENT_ID);
            mPaymentState = getArguments().getString(STATE);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_payment_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView info = view.findViewById(R.id.infoBox);

        info.setText(String.format("ID: %s%nState: %s", mPaymentId, mPaymentState));
    }
}