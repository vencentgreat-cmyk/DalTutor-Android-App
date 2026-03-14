package com.example.daltutor.ui;

import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.daltutor.R;
import com.example.daltutor.data.SearchResult;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * A simple {@link BottomSheetDialogFragment} subclass.
 * Use the {@link TutorSessionInfo#newInstance} factory method to
 * create an instance of this fragment.
 */
public class TutorSessionInfo extends BottomSheetDialogFragment {

    private static final String SEARCH_PARAM = "search_result";

    private SearchResult mResult;

    private TextView text;

    public TutorSessionInfo() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param searchResult Session information.
     * @return A new instance of fragment TutorSessionInfo.
     */
    public static TutorSessionInfo newInstance(SearchResult searchResult) {
        TutorSessionInfo fragment = new TutorSessionInfo();
        Bundle args = new Bundle();
        args.putSerializable(SEARCH_PARAM, searchResult);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mResult = (SearchResult) getArguments().get(SEARCH_PARAM);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tutor_session_info, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SearchResult result = null;

        Bundle args = getArguments();
        if (args != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result = args.getSerializable(SEARCH_PARAM, SearchResult.class);
        }

        if (result == null)
            return;

        TextView title = view.findViewById(R.id.sessionTitle);
        TextView location = view.findViewById(R.id.location);
        TextView description = view.findViewById(R.id.description);

        title.setText(result.sessionName);
        location.setText(result.locationName);
        description.setText(result.description);
    }

}