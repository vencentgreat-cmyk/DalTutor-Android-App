package com.example.daltutor.ui;

import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.model.Tutorial;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * RecyclerView adapter for displaying a list of Tutorial items.
 * Formats course code, description, date/time, location name, and distance from the user.
 */
public class TutorialAdapter extends RecyclerView.Adapter<TutorialAdapter.TutorialViewHolder> {

    /**
     * Callback for tutorial item click events.
     */
    public interface OnTutorialClickListener {
        void onTutorialClick(Tutorial tutorial);
    }

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a");

    private List<Tutorial> tutorials;
    private OnTutorialClickListener listener;
    private double userLat;
    private double userLng;

    /**
     * @param tutorials the initial list of tutorials to display
     */
    public TutorialAdapter(List<Tutorial> tutorials) {
        this.tutorials = tutorials;
    }

    /**
     * @param listener the click listener to attach to each item
     */
    public void setOnTutorialClickListener(OnTutorialClickListener listener) {
        this.listener = listener;
    }

    /**
     * Replaces the current list and refreshes the RecyclerView.
     * @param tutorials the new list of tutorials
     */
    public void setTutorials(List<Tutorial> tutorials) {
        this.tutorials = tutorials;
        notifyDataSetChanged();
    }

    /**
     * Updates the user's current location used to calculate distances.
     * Triggers a full refresh of the list.
     * @param lat the user's latitude
     * @param lng the user's longitude
     */
    public void setUserLocation(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TutorialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tutorial, parent, false);
        return new TutorialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TutorialViewHolder holder, int position) {
        holder.bind(tutorials.get(position), userLat, userLng, listener);
    }

    @Override
    public int getItemCount() {
        return tutorials.size();
    }

    static class TutorialViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvCourseCode;
        private final TextView tvSubjectMatter;
        private final TextView tvDateTime;
        private final TextView tvDistance;
        private final TextView tvLocationName;

        TutorialViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseCode    = itemView.findViewById(R.id.tvCourseCode);
            tvSubjectMatter = itemView.findViewById(R.id.tvSubjectMatter);
            tvDateTime      = itemView.findViewById(R.id.tvDateTime);
            tvLocationName  = itemView.findViewById(R.id.tvLocationName);
            tvDistance      = itemView.findViewById(R.id.tvDistance);
        }

        void bind(Tutorial tutorial, double userLat, double userLng, OnTutorialClickListener listener) {
            tvCourseCode.setText(tutorial.getClassSubjectCode() + " " + tutorial.getClassNumericCode());
            tvSubjectMatter.setText(tutorial.getDescription());
            tvDateTime.setText(parseDateTime(tutorial.getDateTime()));
            tvLocationName.setText(tutorial.getLocationName());
            tvDistance.setText(formatDistance(userLat, userLng, tutorial.getLatitude(), tutorial.getLongitude()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTutorialClick(tutorial);
            });
        }


        private String parseDateTime(String isoString) {
            if (isoString == null || isoString.isEmpty()) return "";
            try {
                return OffsetDateTime.parse(isoString).format(DISPLAY_FORMAT);
            } catch (Exception e) {
                return isoString;
            }
        }

        private String formatDistance(double userLat, double userLng, double tutLat, double tutLng) {
            if (userLat == 0.0 && userLng == 0.0) return "Distance unknown";
            float[] results = new float[1];
            Location.distanceBetween(userLat, userLng, tutLat, tutLng, results);
            float distanceKm = results[0] / 1000f;
            return String.format("%.1f km away", distanceKm);
        }
    }
}