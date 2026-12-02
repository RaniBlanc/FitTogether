// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.events;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fittogether.R;
import com.fittogether.logic.EventComparator;
import com.fittogether.logic.MatchingEngine;
import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;

import java.util.Collections;
import java.util.List;

/** מסך 5 (ללא מפה בשלב זה): פיד אימונים ממוין לפי ציון התאמה. */
public class EventsFragment extends BaseEventsFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_events, container, false);
    }

    @Override
    protected boolean showsMatchScore() {
        return true;
    }

    @Override
    protected void sortEvents(List<WorkoutEvent> events, @Nullable User user) {
        if (user != null) {
            MatchingEngine.scoreAll(user, events);
            Collections.sort(events, new EventComparator(EventComparator.Mode.BY_MATCH_SCORE));
        } else {
            Collections.sort(events, new EventComparator(EventComparator.Mode.BY_DISTANCE));
        }
    }
}
