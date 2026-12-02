// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fittogether.R;
import com.fittogether.logic.EventComparator;
import com.fittogether.logic.LocalPrefs;
import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;
import com.fittogether.ui.events.BaseEventsFragment;

import java.util.Collections;
import java.util.List;

/** מסך 4: סיכום אישי ופיד האימונים הקרובים לפי מועד. */
public class HomeFragment extends BaseEventsFragment {

    private TextView textWelcome;
    private TextView textSummary;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textWelcome = view.findViewById(R.id.textWelcome);
        textSummary = view.findViewById(R.id.textSummary);
        // השם השמור במכשיר מוצג מיד, עוד לפני הטעינה מהענן
        textWelcome.setText(getString(R.string.welcome_user,
                new LocalPrefs(requireContext()).getDisplayName()));
    }

    @Override
    protected void onUserLoaded(@NonNull User user) {
        String name = user.getFullName() == null ? "" : user.getFullName();
        new LocalPrefs(requireContext()).setDisplayName(name);
        textWelcome.setText(getString(R.string.welcome_user, name));
        textSummary.setText(getString(R.string.home_summary,
                user.getWorkoutsCompleted(), user.getTotalPoints(), user.getCurrentStreak()));
    }

    @Override
    protected boolean showsMatchScore() {
        return false;
    }

    @Override
    protected void sortEvents(List<WorkoutEvent> events, @Nullable User user) {
        Collections.sort(events, new EventComparator(EventComparator.Mode.BY_START_TIME));
    }
}
