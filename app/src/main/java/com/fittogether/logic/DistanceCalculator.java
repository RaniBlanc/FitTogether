// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import com.fittogether.model.WorkoutEvent;

import java.util.List;

/**
 * חישוב מרחק אווירי בין שתי נקודות בנוסחת Haversine (אלגוריתם 1).
 * אינה תלויה ב-Android, ולכן נבדקת בבדיקות יחידה רגילות.
 */
public final class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /** נקודת ייחוס זמנית (תל אביב) לגרסת האלפא, עד שיתווסף GPS בבטא 2. */
    public static final double DEFAULT_LATITUDE = 32.0853;
    public static final double DEFAULT_LONGITUDE = 34.7818;

    private DistanceCalculator() { }

    public static double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /** מעדכן בכל אירוע את המרחק שלו מהנקודה הנתונה. */
    public static void fillDistances(List<WorkoutEvent> events, double latitude, double longitude) {
        for (WorkoutEvent event : events) {
            event.setDistanceKm(calculateHaversineDistance(
                    latitude, longitude, event.getLatitude(), event.getLongitude()));
        }
    }
}
