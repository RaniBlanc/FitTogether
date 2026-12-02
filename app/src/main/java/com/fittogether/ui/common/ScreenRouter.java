// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.common;

import com.fittogether.logic.FirestoreManager;
import com.fittogether.model.User;

/** קובע לאן להעביר משתמש מחובר: לאשף הכושר או למסך הראשי. */
public final class ScreenRouter {

    public interface OnRouteListener {
        void onRoute(boolean needsOnboarding);
        void onError(String message);
    }

    private ScreenRouter() { }

    public static void resolve(String uid, OnRouteListener listener) {
        new FirestoreManager().loadUser(uid, new FirestoreManager.OnUserLoadedListener() {
            @Override
            public void onLoaded(User user) {
                listener.onRoute(user == null || !user.hasFitnessProfile());
            }

            @Override
            public void onError(String message) {
                listener.onError(message);
            }
        });
    }
}
