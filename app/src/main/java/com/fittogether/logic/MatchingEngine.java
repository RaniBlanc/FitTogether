// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;

import java.util.Calendar;
import java.util.List;

/**
 * אלגוריתם ההתאמה החכמה (אלגוריתם 2): ציון 0..100 לאירוע מול פרופיל המתאמן.
 */
public final class MatchingEngine {

    // משקלות הציון (סכומם 100)
    private static final int WEIGHT_LEVEL = 40;
    private static final int WEIGHT_SPORT = 30;
    private static final int WEIGHT_DISTANCE = 20;
    private static final int WEIGHT_TIME = 10;

    /** מתחת למספר אימונים זה אין מספיק נתונים, וסומכים על ההצהרה העצמית. */
    private static final int MIN_WORKOUTS_FOR_DATA = 5;
    private static final double FULL_SCORE_WORKOUTS_PER_MONTH = 12.0;

    private MatchingEngine() { }

    /** רמת כושר אפקטיבית: 60% נתונים אמיתיים ו-40% הצהרה עצמית. */
    public static double calcEffectiveLevel(User user, int workoutsLast30Days) {
        int declared = user.getFitnessLevel();
        if (user.getWorkoutsCompleted() < MIN_WORKOUTS_FOR_DATA) {
            return declared;
        }
        double freqScore = Math.min(1.0, workoutsLast30Days / FULL_SCORE_WORKOUTS_PER_MONTH);
        double dataLevel = 1 + 4 * (0.6 * freqScore + 0.4 * user.getConsistencyRatio());
        return 0.6 * dataLevel + 0.4 * declared;
    }

    /** ציון התאמה. event.getDistanceKm() חייב להיות מחושב לפני הקריאה. */
    public static int calculateMatchScore(User user, WorkoutEvent event) {
        boolean useDeclared = user.getWorkoutsCompleted() < MIN_WORKOUTS_FOR_DATA
                || user.getEffectiveFitnessLevel() <= 0;
        double userLevel = useDeclared ? user.getFitnessLevel() : user.getEffectiveFitnessLevel();

        double gap = Math.abs(userLevel - event.getDifficultyLevel());
        double levelScore = Math.max(0, 1 - gap / 4.0);

        double sportScore = user.getPreferredSports().contains(event.getSportType()) ? 1.0 : 0.2;

        double radius = Math.max(user.getSearchRadiusKm(), 0.1);
        double distScore = Math.max(0, 1 - event.getDistanceKm() / radius);

        double timeScore = isPreferredHour(user, event.getStartTime()) ? 1.0 : 0.3;

        double total = WEIGHT_LEVEL * levelScore + WEIGHT_SPORT * sportScore
                + WEIGHT_DISTANCE * distScore + WEIGHT_TIME * timeScore;
        return (int) Math.round(total);
    }

    /** האם שעת ההתחלה בטווח המועדף (כולל טווח שעובר את חצות). */
    private static boolean isPreferredHour(User user, long startTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startTime);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int from = user.getPreferredStartHour();
        int to = user.getPreferredEndHour();
        if (from == to) return true;
        if (from < to) return hour >= from && hour < to;
        return hour >= from || hour < to;
    }

    /** מחשב ציון לכל אירוע ברשימה. */
    public static void scoreAll(User user, List<WorkoutEvent> events) {
        for (WorkoutEvent event : events) {
            event.setMatchScore(calculateMatchScore(user, event));
        }
    }
}
