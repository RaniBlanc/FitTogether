// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.ui.MainActivity;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.common.ScreenRouter;
import com.fittogether.ui.onboarding.OnboardingActivity;
import com.google.firebase.auth.FirebaseUser;

/** מסך 1: התחברות ואיפוס סיסמה. */
public class LoginActivity extends BaseActivity {

    private EditText inputEmail;
    private EditText inputPassword;
    private Button buttonLogin;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authManager = new AuthManager();
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        buttonLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.buttonToRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.buttonForgotPassword).setOnClickListener(v -> resetPassword());
    }

    private void attemptLogin() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            showMessage(R.string.error_fill_all_fields);
            return;
        }

        buttonLogin.setEnabled(false);
        authManager.login(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                openNextScreen(user.getUid());
            }

            @Override
            public void onFailure(String errorMessage) {
                buttonLogin.setEnabled(true);
                showMessage(errorMessage);
            }
        });
    }

    private void openNextScreen(String uid) {
        ScreenRouter.resolve(uid, new ScreenRouter.OnRouteListener() {
            @Override
            public void onRoute(boolean needsOnboarding) {
                openAsRoot(needsOnboarding ? OnboardingActivity.class : MainActivity.class);
            }

            @Override
            public void onError(String message) {
                buttonLogin.setEnabled(true);
                showMessage(message);
            }
        });
    }

    private void resetPassword() {
        String email = inputEmail.getText().toString().trim();
        if (email.isEmpty()) {
            showMessage(R.string.error_enter_email);
            return;
        }
        authManager.sendPasswordReset(email, new AuthManager.ResetCallback() {
            @Override
            public void onSuccess() {
                showMessage(R.string.reset_email_sent);
            }

            @Override
            public void onFailure(String errorMessage) {
                showMessage(errorMessage);
            }
        });
    }
}
