// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import com.fittogether.model.WorkoutEvent;

import java.util.Comparator;

/** מיון אירועים: לפי מרחק (עולה), ציון התאמה (יורד) או מועד התחלה (עולה). */
public class EventComparator implements Comparator<WorkoutEvent> {

    public enum Mode { BY_DISTANCE, BY_MATCH_SCORE, BY_START_TIME }

    private final Mode mode;

    public EventComparator(Mode mode) {
        this.mode = mode;
    }

    @Override
    public int compare(WorkoutEvent a, WorkoutEvent b) {
        switch (mode) {
            case BY_MATCH_SCORE:
                return Integer.compare(b.getMatchScore(), a.getMatchScore());
            case BY_START_TIME:
                return Long.compare(a.getStartTime(), b.getStartTime());
            default:
                return Double.compare(a.getDistanceKm(), b.getDistanceKm());
        }
    }
}
