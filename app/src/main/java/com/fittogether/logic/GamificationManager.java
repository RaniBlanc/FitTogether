// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import com.fittogether.model.Badge;
import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * נקודות, רצף ותגים (אלגוריתם 3). הלוגיקה בדוקה בבדיקות יחידה,
 * והחיבור למסכים יתווסף בבטא 2.
 */
public final class GamificationManager {

    public static final int BASE_POINTS = 50;
    public static final int PARTNER_POINTS = 10;
    public static final int PR_POINTS = 100;
    public static final long STREAK_WINDOW_MILLIS = 48L * 60 * 60 * 1000;
    public static final double STREAK_STEP = 0.05;
    public static final double MAX_MULTIPLIER = 2.0;

    /** הוספת תג חדש נעשית כאן בלבד. */
    public static final List<Badge> BADGE_DEFINITIONS = Collections.unmodifiableList(Arrays.asList(
            new Badge("ten_workouts", "עשרת הראשונים", "10 אימונים משותפים",
                    Badge.CONDITION_WORKOUTS, 10),
            new Badge("streak_14", "רצף של ברזל", "רצף של 14 אימונים",
                    Badge.CONDITION_STREAK, 14)
    ));

    private GamificationManager() { }

    /**
     * מעדכן את המשתמש אחרי אימון שהושלם ומחזיר את הנקודות שנצברו.
     * השמירה בענן באחריות הקורא.
     */
    public static int onWorkoutCompleted(User user, WorkoutEvent event) {
        int partners = Math.max(0, event.getParticipantUids().size() - 1);
        int points = BASE_POINTS + PARTNER_POINTS * partners;

        long sinceLast = event.getStartTime() - user.getLastWorkoutAt();
        boolean keepsStreak = user.getLastWorkoutAt() > 0
                && sinceLast >= 0 && sinceLast < STREAK_WINDOW_MILLIS;
        user.setCurrentStreak(keepsStreak ? user.getCurrentStreak() + 1 : 1);

        double multiplier = Math.min(1 + STREAK_STEP * user.getCurrentStreak(), MAX_MULTIPLIER);
        points = (int) Math.round(points * multiplier);

        user.setTotalPoints(user.getTotalPoints() + points);
        user.setWorkoutsCompleted(user.getWorkoutsCompleted() + 1);
        user.setLastWorkoutAt(event.getStartTime());
        checkBadges(user);
        return points;
    }

    /** מוסיף למשתמש תגים שעמד בתנאי שלהם ומחזיר את החדשים. */
    public static List<Badge> checkBadges(User user) {
        List<Badge> earned = new ArrayList<>();
        for (Badge badge : BADGE_DEFINITIONS) {
            if (!user.getBadges().contains(badge.getBadgeId()) && badge.checkCondition(user)) {
                user.getBadges().add(badge.getBadgeId());
                earned.add(badge);
            }
        }
        return earned;
    }
}
