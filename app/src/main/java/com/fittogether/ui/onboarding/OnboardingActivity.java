// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.onboarding;

import android.os.Bundle;
import android.widget.Button;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.ui.MainActivity;
import com.fittogether.ui.auth.LoginActivity;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.common.FitnessForm;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;
import java.util.Map;

/** מסך 3: אשף פרופיל כושר (רמה, ענפי ספורט, רדיוס חיפוש ושעות מועדפות). */
public class OnboardingActivity extends BaseActivity {

    private FitnessForm form;
    private Button buttonFinish;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        form = new FitnessForm(findViewById(R.id.fitnessForm));
        buttonFinish = findViewById(R.id.buttonFinishOnboarding);
        buttonFinish.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        FirebaseUser user = new AuthManager().getCurrentUser();
        if (user == null) {
            openAsRoot(LoginActivity.class);
            return;
        }

        Map<String, Object> fields = new HashMap<>();
        int error = form.writeTo(fields);
        if (error != 0) {
            showMessage(error);
            return;
        }
        fields.put("uid", user.getUid());
        fields.put("email", user.getEmail());

        buttonFinish.setEnabled(false);
        new FirestoreManager().updateUserFields(user.getUid(), fields, new FirestoreManager.OnSaveListener() {
            @Override
            public void onSuccess() {
                openAsRoot(MainActivity.class);
            }

            @Override
            public void onError(String message) {
                buttonFinish.setEnabled(true);
                showMessage(message);
            }
        });
    }
}
