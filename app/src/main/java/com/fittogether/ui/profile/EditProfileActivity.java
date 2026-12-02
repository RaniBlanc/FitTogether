// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.profile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.logic.LocalPrefs;
import com.fittogether.model.User;
import com.fittogether.ui.auth.LoginActivity;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.common.FitnessForm;

import java.util.HashMap;
import java.util.Map;

/** מסך 12: עריכת פרטים אישיים והתנתקות. הפרטים נעולים עד ללחיצה על "ערוך". */
public class EditProfileActivity extends BaseActivity {

    private EditText inputName;
    private EditText inputCity;
    private FitnessForm form;
    private Button buttonEdit;
    private Button buttonSave;

    private final AuthManager authManager = new AuthManager();
    private final FirestoreManager firestoreManager = new FirestoreManager();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        inputName = findViewById(R.id.inputFullName);
        inputCity = findViewById(R.id.inputCity);
        form = new FitnessForm(findViewById(R.id.fitnessForm));
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonSave = findViewById(R.id.buttonSave);

        setEditing(false);
        buttonEdit.setEnabled(false);   // עד שהפרטים נטענים

        buttonEdit.setOnClickListener(v -> setEditing(true));
        buttonSave.setOnClickListener(v -> save());
        findViewById(R.id.buttonLogout).setOnClickListener(v -> logout());

        loadUser();
    }

    private void loadUser() {
        String uid = authManager.getCurrentUid();
        if (uid == null) {
            openAsRoot(LoginActivity.class);
            return;
        }
        firestoreManager.loadUser(uid, new FirestoreManager.OnUserLoadedListener() {
            @Override
            public void onLoaded(User user) {
                if (user != null) {
                    inputName.setText(user.getFullName());
                    inputCity.setText(user.getCity());
                    form.fill(user);
                }
                buttonEdit.setEnabled(true);
            }

            @Override
            public void onError(String message) {
                showMessage(message);
            }
        });
    }

    private void setEditing(boolean editing) {
        inputName.setEnabled(editing);
        inputCity.setEnabled(editing);
        form.setEnabled(editing);
        buttonEdit.setEnabled(!editing);
        buttonSave.setEnabled(editing);
    }

    private void save() {
        String uid = authManager.getCurrentUid();
        if (uid == null) return;

        String name = inputName.getText().toString().trim();
        String city = inputCity.getText().toString().trim();
        if (name.isEmpty() || city.isEmpty()) {
            showMessage(R.string.error_fill_all_fields);
            return;
        }
        Map<String, Object> fields = new HashMap<>();
        int error = form.writeTo(fields);
        if (error != 0) {
            showMessage(error);
            return;
        }
        fields.put("fullName", name);
        fields.put("city", city);

        buttonSave.setEnabled(false);
        firestoreManager.updateUserFields(uid, fields, new FirestoreManager.OnSaveListener() {
            @Override
            public void onSuccess() {
                new LocalPrefs(EditProfileActivity.this).setDisplayName(name);
                showMessage(R.string.profile_saved);
                finish();
            }

            @Override
            public void onError(String message) {
                buttonSave.setEnabled(true);
                showMessage(message);
            }
        });
    }

    private void logout() {
        authManager.signOut();
        new LocalPrefs(this).clear();
        openAsRoot(LoginActivity.class);
    }
}
