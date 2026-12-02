// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.events;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.DistanceCalculator;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;
import com.fittogether.ui.adapters.EventAdapter;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * בסיס למסכים שמציגים פיד אירועים (בית ואימונים): טעינת המשתמש,
 * האזנה בזמן אמת, חישוב מרחק ועדכון הרשימה. כל יורש קובע את סדר המיון.
 */
public abstract class BaseEventsFragment extends Fragment
        implements EventAdapter.OnEventClickListener {

    protected final FirestoreManager firestoreManager = new FirestoreManager();
    private final AuthManager authManager = new AuthManager();

    private ListenerRegistration registration;
    private EventAdapter adapter;
    private View emptyState;
    private User currentUser;
    private List<WorkoutEvent> latestEvents;

    /** האם להציג את ציון ההתאמה בכל כרטיס. */
    protected abstract boolean showsMatchScore();

    /** מיון הרשימה לפני ההצגה. user יכול להיות null אם הפרופיל טרם נטען. */
    protected abstract void sortEvents(List<WorkoutEvent> events, @Nullable User user);

    /** נקרא כשפרופיל המשתמש נטען. */
    protected void onUserLoaded(@NonNull User user) { }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new EventAdapter(this, showsMatchScore());
        RecyclerView recycler = view.findViewById(R.id.recyclerEvents);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        emptyState = view.findViewById(R.id.emptyState);
        view.findViewById(R.id.buttonAddSamples).setOnClickListener(v -> addSampleEvents());
    }

    @Override
    public void onStart() {
        super.onStart();
        String uid = authManager.getCurrentUid();
        if (uid == null) return;

        firestoreManager.loadUser(uid, new FirestoreManager.OnUserLoadedListener() {
            @Override
            public void onLoaded(User user) {
                if (user == null || getView() == null) return;
                currentUser = user;
                onUserLoaded(user);
                showEvents();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });

        registration = firestoreManager.listenOpenEvents(new FirestoreManager.OnEventsChangedListener() {
            @Override
            public void onChanged(List<WorkoutEvent> events) {
                latestEvents = events;
                showEvents();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    @Override
    public void onStop() {
        // הסרת ההאזנה כשהמסך לא גלוי
        if (registration != null) {
            registration.remove();
            registration = null;
        }
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        adapter = null;
        emptyState = null;
        super.onDestroyView();
    }

    private void showEvents() {
        if (getView() == null || latestEvents == null) return;

        List<WorkoutEvent> events = new ArrayList<>(latestEvents);
        double latitude = DistanceCalculator.DEFAULT_LATITUDE;
        double longitude = DistanceCalculator.DEFAULT_LONGITUDE;
        if (currentUser != null && currentUser.getLatitude() != 0) {
            latitude = currentUser.getLatitude();
            longitude = currentUser.getLongitude();
        }
        DistanceCalculator.fillDistances(events, latitude, longitude);
        sortEvents(events, currentUser);

        adapter.updateData(events);
        emptyState.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void addSampleEvents() {
        String uid = authManager.getCurrentUid();
        if (uid == null) return;
        firestoreManager.addSampleEvents(uid, new FirestoreManager.OnSaveListener() {
            @Override
            public void onSuccess() { /* ההאזנה בזמן אמת מעדכנת את הרשימה */ }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    private void showError(String message) {
        if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onEventClick(WorkoutEvent event) {
        // מסך פרטי אירוע יתווסף בבטא 1
        Toast.makeText(requireContext(), R.string.event_details_soon, Toast.LENGTH_SHORT).show();
    }
}
