// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.auth;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.logic.FirestoreManager;
import com.fittogether.logic.LocalPrefs;
import com.fittogether.model.User;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.onboarding.OnboardingActivity;
import com.google.firebase.auth.FirebaseUser;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/** מסך 2: יצירת חשבון ב-Firebase Authentication ושמירת הפרטים באוסף users. */
public class RegisterActivity extends BaseActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private EditText inputFullName;
    private EditText inputEmail;
    private EditText inputPassword;
    private EditText inputCity;
    private Spinner spinnerGender;
    private Button buttonBirthDate;
    private Button buttonRegister;
    private long birthDate;

    private AuthManager authManager;
    private FirestoreManager firestoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authManager = new AuthManager();
        firestoreManager = new FirestoreManager();

        inputFullName = findViewById(R.id.inputFullName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputCity = findViewById(R.id.inputCity);
        spinnerGender = findViewById(R.id.spinnerGender);
        buttonBirthDate = findViewById(R.id.buttonBirthDate);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonBirthDate.setOnClickListener(v -> pickBirthDate());
        buttonRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.buttonBackToLogin).setOnClickListener(v -> openAsRoot(LoginActivity.class));
    }

    private void pickBirthDate() {
        Calendar calendar = Calendar.getInstance();
        if (birthDate != 0) calendar.setTimeInMillis(birthDate);
        else calendar.add(Calendar.YEAR, -18);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.clear();
            chosen.set(year, month, day);
            birthDate = chosen.getTimeInMillis();
            buttonBirthDate.setText(DateFormat.getDateInstance().format(new Date(birthDate)));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void attemptRegister() {
        String fullName = inputFullName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();
        String city = inputCity.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()
                || city.isEmpty() || birthDate == 0) {
            showMessage(R.string.error_fill_all_fields);
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showMessage(R.string.error_short_password);
            return;
        }

        buttonRegister.setEnabled(false);
        authManager.register(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                User user = new User(firebaseUser.getUid(), fullName, email);
                user.setCity(city);
                user.setBirthDate(birthDate);
                user.setGender(String.valueOf(spinnerGender.getSelectedItem()));
                saveProfile(user);
            }

            @Override
            public void onFailure(String errorMessage) {
                buttonRegister.setEnabled(true);
                showMessage(errorMessage);
            }
        });
    }

    private void saveProfile(User user) {
        new LocalPrefs(this).setDisplayName(user.getFullName());
        firestoreManager.saveUser(user, new FirestoreManager.OnSaveListener() {
            @Override
            public void onSuccess() {
                openAsRoot(OnboardingActivity.class);
            }

            @Override
            public void onError(String message) {
                // החשבון כבר נוצר, ולכן ממשיכים; הפרטים ניתנים להשלמה בעריכת הפרופיל
                showMessage(message);
                openAsRoot(OnboardingActivity.class);
            }
        });
    }
}
