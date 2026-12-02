// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;
import java.util.List;

/**
 * אירוע אימון משותף, נשמר באוסף workoutEvents.
 * distanceKm ו-matchScore מחושבים במכשיר ואינם נשמרים בענן (@Exclude).
 */
public class WorkoutEvent {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_FULL = "FULL";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private String eventId;
    private String creatorUid;
    private String title;
    private String description;
    private String sportType;
    private String locationName;
    private double latitude;
    private double longitude;
    private String geohash;
    private long startTime;                 // מילישניות
    private int durationMin;
    private int difficultyLevel = 1;        // 1..5
    private int maxParticipants;
    private List<String> participantUids = new ArrayList<>();
    private String status = STATUS_OPEN;

    private double distanceKm;
    private int matchScore;

    public WorkoutEvent() { }

    public WorkoutEvent(String creatorUid, String title, String sportType, String locationName,
                        double latitude, double longitude, long startTime,
                        int difficultyLevel, int maxParticipants) {
        this.creatorUid = creatorUid;
        this.title = title;
        this.sportType = sportType;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.startTime = startTime;
        setDifficultyLevel(difficultyLevel);
        this.maxParticipants = maxParticipants;
    }

    /** האם נותר מקום פנוי. */
    public boolean hasOpenSpot() {
        return participantUids.size() < maxParticipants;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getCreatorUid() { return creatorUid; }
    public void setCreatorUid(String creatorUid) { this.creatorUid = creatorUid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSportType() { return sportType; }
    public void setSportType(String sportType) { this.sportType = sportType; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getGeohash() { return geohash; }
    public void setGeohash(String geohash) { this.geohash = geohash; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }

    public int getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(int level) { this.difficultyLevel = Math.max(1, Math.min(5, level)); }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public List<String> getParticipantUids() { return participantUids; }
    public void setParticipantUids(List<String> uids) {
        this.participantUids = uids != null ? uids : new ArrayList<>();
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Exclude
    public double getDistanceKm() { return distanceKm; }
    @Exclude
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    @Exclude
    public int getMatchScore() { return matchScore; }
    @Exclude
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
}
