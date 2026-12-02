// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;
import java.util.List;

/**
 * מתאמן במערכת (גם בתפקיד יוצר אירועים). נשמר באוסף users ב-Cloud Firestore,
 * כאשר מזהה המסמך הוא ה-uid מ-Firebase Authentication.
 * כל השדות פרטיים (כימוס), והגישה אליהם דרך get/set.
 */
public class User {

    private String uid;
    private String fullName;
    private String email;
    private String gender;
    private String city;
    private long birthDate;                 // מילישניות
    private double latitude;
    private double longitude;
    private int fitnessLevel = 1;           // 1..5, הצהרה עצמית
    private double effectiveFitnessLevel;   // רמה מחושבת, 0 כל עוד לא חושבה
    private List<String> preferredSports = new ArrayList<>();
    private double searchRadiusKm = 5.0;
    private int preferredStartHour = 6;
    private int preferredEndHour = 22;
    private int totalPoints;
    private int currentStreak;
    private int workoutsCompleted;
    private int signupsCount;
    private long lastWorkoutAt;             // מילישניות, 0 אם עוד לא התאמן
    private List<String> badges = new ArrayList<>();
    private String photoUrl;

    /** בנאי ריק - נדרש ל-Firestore לצורך המרת מסמך לאובייקט. */
    public User() { }

    public User(String uid, String fullName, String email) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
    }

    /** יחס בין אימונים שהושלמו להרשמות (0 כשאין הרשמות, 1 לכל היותר). */
    @Exclude
    public double getConsistencyRatio() {
        if (signupsCount <= 0) return 0;
        return Math.min(1.0, (double) workoutsCompleted / signupsCount);
    }

    /** האם המשתמש השלים את אשף פרופיל הכושר (בחר לפחות ענף ספורט אחד). */
    public boolean hasFitnessProfile() {
        return !preferredSports.isEmpty();
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public long getBirthDate() { return birthDate; }
    public void setBirthDate(long birthDate) { this.birthDate = birthDate; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getFitnessLevel() { return fitnessLevel; }
    public void setFitnessLevel(int fitnessLevel) {
        // שמירה על תקינות המידע: הרמה תמיד בטווח 1..5
        this.fitnessLevel = Math.max(1, Math.min(5, fitnessLevel));
    }

    public double getEffectiveFitnessLevel() { return effectiveFitnessLevel; }
    public void setEffectiveFitnessLevel(double level) { this.effectiveFitnessLevel = level; }

    public List<String> getPreferredSports() { return preferredSports; }
    public void setPreferredSports(List<String> preferredSports) {
        this.preferredSports = preferredSports != null ? preferredSports : new ArrayList<>();
    }

    public double getSearchRadiusKm() { return searchRadiusKm; }
    public void setSearchRadiusKm(double searchRadiusKm) { this.searchRadiusKm = searchRadiusKm; }

    public int getPreferredStartHour() { return preferredStartHour; }
    public void setPreferredStartHour(int hour) { this.preferredStartHour = hour; }

    public int getPreferredEndHour() { return preferredEndHour; }
    public void setPreferredEndHour(int hour) { this.preferredEndHour = hour; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getWorkoutsCompleted() { return workoutsCompleted; }
    public void setWorkoutsCompleted(int workoutsCompleted) { this.workoutsCompleted = workoutsCompleted; }

    public int getSignupsCount() { return signupsCount; }
    public void setSignupsCount(int signupsCount) { this.signupsCount = signupsCount; }

    public long getLastWorkoutAt() { return lastWorkoutAt; }
    public void setLastWorkoutAt(long lastWorkoutAt) { this.lastWorkoutAt = lastWorkoutAt; }

    public List<String> getBadges() { return badges; }
    public void setBadges(List<String> badges) {
        this.badges = badges != null ? badges : new ArrayList<>();
    }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
