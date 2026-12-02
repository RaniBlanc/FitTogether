// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.fittogether.R;
import com.fittogether.ui.common.BaseActivity;
import com.fittogether.ui.events.EventsFragment;
import com.fittogether.ui.home.HomeFragment;
import com.fittogether.ui.profile.ProfileFragment;
import com.fittogether.ui.progress.ProgressFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** המסך הראשי: BottomNavigationView שמחליף בין ארבעה Fragments. */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_events) showFragment(new EventsFragment());
            else if (id == R.id.nav_progress) showFragment(new ProgressFragment());
            else if (id == R.id.nav_profile) showFragment(new ProfileFragment());
            else showFragment(new HomeFragment());
            return true;
        });

        // בסיבוב מסך המערכת משחזרת את ה-Fragment הקיים
        if (savedInstanceState == null) showFragment(new HomeFragment());
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
