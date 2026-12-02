// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * עטיפה סביב Firebase Authentication. המסכים פונים רק למחלקה זו.
 */
public class AuthManager {

    /** תוצאת הרשמה או התחברות. */
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String errorMessage);
    }

    /** תוצאת פעולה ללא ערך מוחזר. */
    public interface ResetCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    /** מזהה המשתמש המחובר, או null אם אין. */
    public String getCurrentUid() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void register(String email, String password, @NonNull AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onFailure(e.getLocalizedMessage()));
    }

    public void login(String email, String password, @NonNull AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onFailure(e.getLocalizedMessage()));
    }

    public void sendPasswordReset(String email, @NonNull ResetCallback callback) {
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getLocalizedMessage()));
    }

    public void signOut() {
        firebaseAuth.signOut();
    }
}
