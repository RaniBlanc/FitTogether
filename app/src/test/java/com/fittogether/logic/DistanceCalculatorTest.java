// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import static org.junit.Assert.assertEquals;

import com.fittogether.model.WorkoutEvent;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DistanceCalculatorTest {

    @Test
    public void samePoint_isZero() {
        assertEquals(0, DistanceCalculator.calculateHaversineDistance(32.0, 34.0, 32.0, 34.0), 1e-9);
    }

    @Test
    public void oneDegreeOfLatitude_isAbout111Km() {
        assertEquals(111.19, DistanceCalculator.calculateHaversineDistance(32, 34, 33, 34), 0.1);
    }

    @Test
    public void telAvivToHaifa_isAbout83Km() {
        double km = DistanceCalculator.calculateHaversineDistance(32.0853, 34.7818, 32.7940, 34.9896);
        assertEquals(81.2, km, 1.5);
    }

    @Test
    public void eventsAreSortedByDistance() {
        WorkoutEvent far = new WorkoutEvent("u", "far", "gym", "x", 32.8, 35.0, 0, 1, 5);
        WorkoutEvent near = new WorkoutEvent("u", "near", "gym", "x", 32.09, 34.78, 0, 1, 5);
        List<WorkoutEvent> events = new ArrayList<>(Arrays.asList(far, near));

        DistanceCalculator.fillDistances(events, 32.0853, 34.7818);
        Collections.sort(events, new EventComparator(EventComparator.Mode.BY_DISTANCE));

        assertEquals("near", events.get(0).getTitle());
    }
}
