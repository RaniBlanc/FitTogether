// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

/**
 * הגדרת תג הישג. רשימת התגים מוגדרת כקבועים ב-GamificationManager,
 * ואצל המשתמש (User.badges) נשמרים רק מזהי התגים שנפתחו.
 */
public class Badge {

    public static final String CONDITION_WORKOUTS = "WORKOUTS";
    public static final String CONDITION_STREAK = "STREAK";

    private final String badgeId;
    private final String title;
    private final String description;
    private final String conditionType;
    private final int threshold;

    public Badge(String badgeId, String title, String description, String conditionType, int threshold) {
        this.badgeId = badgeId;
        this.title = title;
        this.description = description;
        this.conditionType = conditionType;
        this.threshold = threshold;
    }

    /** האם המשתמש עומד בתנאי של התג. */
    public boolean checkCondition(User user) {
        switch (conditionType) {
            case CONDITION_WORKOUTS:
                return user.getWorkoutsCompleted() >= threshold;
            case CONDITION_STREAK:
                return user.getCurrentStreak() >= threshold;
            default:
                return false;
        }
    }

    public String getBadgeId() { return badgeId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getConditionType() { return conditionType; }
    public int getThreshold() { return threshold; }
}
