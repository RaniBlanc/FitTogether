// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fittogether.R;
import com.fittogether.model.SportType;
import com.fittogether.model.WorkoutEvent;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Adapter להצגת אירועי אימון ב-RecyclerView. לחיצה מדווחת למסך
 * דרך הממשק OnEventClickListener.
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(WorkoutEvent event);
    }

    private final List<WorkoutEvent> events = new ArrayList<>();
    private final OnEventClickListener listener;
    private final boolean showMatchScore;

    public EventAdapter(OnEventClickListener listener, boolean showMatchScore) {
        this.listener = listener;
        this.showMatchScore = showMatchScore;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutEvent event = events.get(position);
        Context context = holder.itemView.getContext();
        String time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(event.getStartTime()));

        holder.title.setText(event.getTitle());
        holder.subtitle.setText(context.getString(R.string.event_subtitle,
                SportType.labelFor(event.getSportType()), time, event.getLocationName()));

        String details = context.getString(R.string.event_details, event.getDistanceKm(),
                event.getParticipantUids().size(), event.getMaxParticipants(), event.getDifficultyLevel());
        if (showMatchScore) {
            details += context.getString(R.string.event_match, event.getMatchScore());
        }
        holder.details.setText(details);
        holder.itemView.setOnClickListener(v -> listener.onEventClick(event));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public void updateData(List<WorkoutEvent> newEvents) {
        events.clear();
        events.addAll(newEvents);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subtitle;
        final TextView details;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textEventTitle);
            subtitle = itemView.findViewById(R.id.textEventSubtitle);
            details = itemView.findViewById(R.id.textEventDetails);
        }
    }
}
