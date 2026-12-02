// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.progress;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.model.ProgressLog;

/** מסך 9 (גרסה ראשונית): הזנת משקל ושמירה בענן. הגרפים יתווספו בבטא 1. */
public class ProgressFragment extends Fragment {

    private static final double MIN_WEIGHT_KG = 20;
    private static final double MAX_WEIGHT_KG = 300;

    private EditText inputWeight;
    private Button buttonSave;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);
        inputWeight = view.findViewById(R.id.inputWeight);
        buttonSave = view.findViewById(R.id.buttonSaveWeight);
        buttonSave.setOnClickListener(v -> saveWeight());
        return view;
    }

    private void saveWeight() {
        String uid = new AuthManager().getCurrentUid();
        if (uid == null) return;

        double weight;
        try {
            weight = Double.parseDouble(inputWeight.getText().toString().trim());
        } catch (NumberFormatException e) {
            showMessage(getString(R.string.error_weight_range));
            return;
        }
        if (weight < MIN_WEIGHT_KG || weight > MAX_WEIGHT_KG) {
            showMessage(getString(R.string.error_weight_range));
            return;
        }

        ProgressLog log = new ProgressLog(uid, ProgressLog.TYPE_WEIGHT, weight, "kg",
                System.currentTimeMillis());
        buttonSave.setEnabled(false);
        new FirestoreManager().addProgressLog(log, new FirestoreManager.OnSaveListener() {
            @Override
            public void onSuccess() {
                if (!isAdded()) return;
                buttonSave.setEnabled(true);
                inputWeight.setText("");
                showMessage(getString(R.string.weight_saved));
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                buttonSave.setEnabled(true);
                showMessage(message);
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
