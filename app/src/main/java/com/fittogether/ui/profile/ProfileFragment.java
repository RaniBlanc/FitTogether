// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.model.SportType;
import com.fittogether.model.User;

import java.util.ArrayList;
import java.util.List;

/** מסך 11 (ללא לוח מובילים בשלב זה): הצגת הפרופיל ומעבר לעריכה. */
public class ProfileFragment extends Fragment {

    private TextView textName;
    private TextView textStats;
    private TextView textSports;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        textName = view.findViewById(R.id.textProfileName);
        textStats = view.findViewById(R.id.textProfileStats);
        textSports = view.findViewById(R.id.textProfileSports);
        view.findViewById(R.id.buttonEditProfile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        // טעינה בכל חזרה למסך, כדי להציג שינויים מהעריכה
        String uid = new AuthManager().getCurrentUid();
        if (uid == null) return;
        new FirestoreManager().loadUser(uid, new FirestoreManager.OnUserLoadedListener() {
            @Override
            public void onLoaded(User user) {
                if (user != null && isAdded()) showUser(user);
            }

            @Override
            public void onError(String message) {
                if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showUser(User user) {
        textName.setText(user.getFullName());
        textStats.setText(getString(R.string.profile_stats, user.getFitnessLevel(),
                user.getTotalPoints(), user.getCurrentStreak()));
        List<String> labels = new ArrayList<>();
        for (String key : user.getPreferredSports()) {
            labels.add(SportType.labelFor(key));
        }
        textSports.setText(String.join(", ", labels));
    }
}
