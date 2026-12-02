// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.fittogether.R;
import com.fittogether.logic.AuthManager;
import com.fittogether.ui.MainActivity;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.common.ScreenRouter;
import com.fittogether.ui.onboarding.OnboardingActivity;
import com.google.firebase.FirebaseApp;

/** מסך 0: בודק אם יש משתמש מחובר ומנתב למסך המתאים. */
public class SplashActivity extends BaseActivity {

    private View progress;
    private View buttons;
    private TextView textStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progress = findViewById(R.id.progressSplash);
        buttons = findViewById(R.id.splashButtons);
        textStatus = findViewById(R.id.textSplashStatus);

        findViewById(R.id.buttonGoLogin).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        findViewById(R.id.buttonGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // בלי google-services.json אין Firebase, ומציגים הסבר במקום לקרוס
        if (FirebaseApp.getApps(this).isEmpty()) {
            progress.setVisibility(View.GONE);
            textStatus.setText(R.string.error_firebase_missing);
            return;
        }

        String uid = new AuthManager().getCurrentUid();
        if (uid == null) {
            showButtons();
            return;
        }

        ScreenRouter.resolve(uid, new ScreenRouter.OnRouteListener() {
            @Override
            public void onRoute(boolean needsOnboarding) {
                openAsRoot(needsOnboarding ? OnboardingActivity.class : MainActivity.class);
            }

            @Override
            public void onError(String message) {
                textStatus.setText(message);
                showButtons();
            }
        });
    }

    private void showButtons() {
        progress.setVisibility(View.GONE);
        buttons.setVisibility(View.VISIBLE);
    }
}
