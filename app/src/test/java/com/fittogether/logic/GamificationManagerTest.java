// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.fittogether.model.User;
import com.fittogether.model.WorkoutEvent;

import org.junit.Test;

import java.util.Arrays;

public class GamificationManagerTest {

    private static final long HOUR = 60L * 60 * 1000;

    private static WorkoutEvent eventAt(long startTime, String... participants) {
        WorkoutEvent event = new WorkoutEvent("c", "t", "gym", "x", 0, 0, startTime, 1, 10);
        event.setParticipantUids(Arrays.asList(participants));
        return event;
    }

    @Test
    public void firstWorkout_getsBasePartnersAndStreakBonus() {
        User user = new User("u", "name", "mail");
        // (50 + 2*10) * 1.05 = 73.5 ובעיגול 74
        assertEquals(74, GamificationManager.onWorkoutCompleted(user, eventAt(1000 * HOUR, "a", "b", "c")));
        assertEquals(74, user.getTotalPoints());
        assertEquals(1, user.getCurrentStreak());
        assertEquals(1, user.getWorkoutsCompleted());
    }

    @Test
    public void streakGrowsWithin48Hours_andResetsAfter() {
        User user = new User("u", "name", "mail");
        GamificationManager.onWorkoutCompleted(user, eventAt(1000 * HOUR, "a"));
        GamificationManager.onWorkoutCompleted(user, eventAt(1047 * HOUR, "a"));
        assertEquals(2, user.getCurrentStreak());
        GamificationManager.onWorkoutCompleted(user, eventAt(1095 * HOUR, "a"));
        assertEquals(1, user.getCurrentStreak());
    }

    @Test
    public void tenthWorkout_unlocksBadgeOnce() {
        User user = new User("u", "name", "mail");
        for (int i = 1; i <= 11; i++) {
            GamificationManager.onWorkoutCompleted(user, eventAt(i * 100 * HOUR, "a"));
        }
        assertTrue(user.getBadges().contains("ten_workouts"));
        assertEquals(1, user.getBadges().size());
    }
}
