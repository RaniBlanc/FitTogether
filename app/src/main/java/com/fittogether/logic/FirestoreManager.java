// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import com.fittogether.model.ProgressLog;
import com.fittogether.model.SportType;
import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * שכבת הגישה היחידה ל-Cloud Firestore. המסכים אינם פונים למסד ישירות.
 */
public class FirestoreManager {

    public interface OnUserLoadedListener {
        /** user הוא null אם אין עדיין מסמך פרופיל. */
        void onLoaded(User user);
        void onError(String message);
    }

    public interface OnEventsChangedListener {
        void onChanged(List<WorkoutEvent> events);
        void onError(String message);
    }

    public interface OnSaveListener {
        void onSuccess();
        void onError(String message);
    }

    private static final String COL_USERS = "users";
    private static final String COL_EVENTS = "workoutEvents";
    private static final String COL_LOGS = "progressLogs";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void saveUser(User user, OnSaveListener listener) {
        db.collection(COL_USERS).document(user.getUid()).set(user)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onError(e.getLocalizedMessage()));
    }

    /** מעדכן רק את השדות שנשלחו, בלי לדרוס נקודות ושדות אחרים. */
    public void updateUserFields(String uid, Map<String, Object> fields, OnSaveListener listener) {
        db.collection(COL_USERS).document(uid).set(fields, SetOptions.merge())
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onError(e.getLocalizedMessage()));
    }

    public void loadUser(String uid, OnUserLoadedListener listener) {
        db.collection(COL_USERS).document(uid).get()
                .addOnSuccessListener(doc -> listener.onLoaded(doc.toObject(User.class)))
                .addOnFailureListener(e -> listener.onError(e.getLocalizedMessage()));
    }

    /**
     * האזנה בזמן אמת לאירועים פתוחים שטרם התחילו.
     * את ההאזנה יש להסיר ב-onStop (ListenerRegistration.remove).
     * הסינון לפי מועד והמיון נעשים במכשיר, ולכן לא נדרש אינדקס מורכב.
     */
    public ListenerRegistration listenOpenEvents(OnEventsChangedListener listener) {
        return db.collection(COL_EVENTS)
                .whereEqualTo("status", WorkoutEvent.STATUS_OPEN)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        listener.onError(error == null ? "" : error.getLocalizedMessage());
                        return;
                    }
                    long now = System.currentTimeMillis();
                    List<WorkoutEvent> events = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        try {
                            WorkoutEvent event = doc.toObject(WorkoutEvent.class);
                            if (event != null && event.getStartTime() > now) {
                                event.setEventId(doc.getId());
                                events.add(event);
                            }
                        } catch (RuntimeException ignored) {
                            // מסמך עם טיפוסי שדות שגויים: מדלגים עליו ולא מפילים את המסך
                        }
                    }
                    Collections.sort(events, new EventComparator(EventComparator.Mode.BY_START_TIME));
                    listener.onChanged(events);
                });
    }

    /** יוצר שלושה אירועים לדוגמה לצורך הדגמת גרסת האלפא. */
    public void addSampleEvents(String creatorUid, OnSaveListener listener) {
        long day = 24L * 60 * 60 * 1000;
        long now = System.currentTimeMillis();
        WorkoutEvent[] samples = {
                new WorkoutEvent(creatorUid, "ריצת בוקר בפארק", SportType.RUNNING.getKey(),
                        "פארק הירקון", 32.0980, 34.8070, now + day, 2, 8),
                new WorkoutEvent(creatorUid, "כדורסל 5 על 5", SportType.BASKETBALL.getKey(),
                        "מגרש שכונתי", 32.0700, 34.7900, now + 2 * day, 3, 10),
                new WorkoutEvent(creatorUid, "יוגה בחוף", SportType.YOGA.getKey(),
                        "חוף גורדון", 32.0830, 34.7670, now + 3 * day, 1, 12)
        };
        WriteBatch batch = db.batch();
        for (WorkoutEvent event : samples) {
            DocumentReference ref = db.collection(COL_EVENTS).document();
            event.setEventId(ref.getId());
            event.setDurationMin(60);
            event.getParticipantUids().add(creatorUid);
            batch.set(ref, event);
        }
        batch.commit()
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onError(e.getLocalizedMessage()));
    }

    public void addProgressLog(ProgressLog log, OnSaveListener listener) {
        DocumentReference ref = db.collection(COL_LOGS).document();
        log.setLogId(ref.getId());
        ref.set(log)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onError(e.getLocalizedMessage()));
    }
}
