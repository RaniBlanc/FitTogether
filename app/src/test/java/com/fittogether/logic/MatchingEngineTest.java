// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import static org.junit.Assert.assertEquals;

import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;

import org.junit.Test;

import java.util.Calendar;
import java.util.Collections;

public class MatchingEngineTest {

    private static long todayAt(int hour) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        return calendar.getTimeInMillis();
    }

    private static User runner() {
        User user = new User("u", "name", "mail");
        user.setFitnessLevel(3);
        user.setPreferredSports(Collections.singletonList("running"));
        user.setSearchRadiusKm(10);
        user.setPreferredStartHour(8);
        user.setPreferredEndHour(20);
        return user;
    }

    private static WorkoutEvent event(String sport, int level, double distanceKm, int hour) {
        WorkoutEvent event = new WorkoutEvent("c", "t", sport, "x", 0, 0, todayAt(hour), level, 5);
        event.setDistanceKm(distanceKm);
        return event;
    }

    @Test
    public void perfectMatch_scores100() {
        assertEquals(100, MatchingEngine.calculateMatchScore(runner(), event("running", 3, 0, 10)));
    }

    @Test
    public void partialMatch_followsWeights() {
        // רמה: 40*0.5, ספורט: 30*0.2, מרחק: 20*0.5, שעה: 10*0.3
        assertEquals(39, MatchingEngine.calculateMatchScore(runner(), event("yoga", 5, 5, 22)));
    }

    @Test
    public void newUser_usesDeclaredLevel() {
        assertEquals(3.0, MatchingEngine.calcEffectiveLevel(runner(), 12), 1e-9);
    }

    @Test
    public void experiencedUser_combinesDataAndDeclaration() {
        User user = runner();
        user.setWorkoutsCompleted(10);
        user.setSignupsCount(10);
        // dataLevel = 5, ולכן 0.6*5 + 0.4*3
        assertEquals(4.2, MatchingEngine.calcEffectiveLevel(user, 12), 1e-9);
    }
}
