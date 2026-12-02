// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

/**
 * נוכחות של מתאמן באירוע, נשמרת באוסף attendance.
 * המפתח המורכב eventId_uid מונע הרשמה כפולה.
 * בגרסת האלפא המחלקה מוגדרת כמודל; הכתיבה לענן תתווסף עם ההצטרפות לאירוע.
 */
public class Attendance {

    private String attendanceId;
    private String eventId;
    private String uid;
    private long joinedAt;
    private boolean attended;
    private int pointsAwarded;

    public Attendance() { }

    public Attendance(String eventId, String uid, long joinedAt) {
        this.attendanceId = eventId + "_" + uid;
        this.eventId = eventId;
        this.uid = uid;
        this.joinedAt = joinedAt;
    }

    /** מעדכן אם המתאמן נכח, ומחזיר את הנקודות שהוענקו (0 אם לא נכח). */
    public int confirmAttendance(boolean attended, int points) {
        this.attended = attended;
        this.pointsAwarded = attended ? points : 0;
        return pointsAwarded;
    }

    public String getAttendanceId() { return attendanceId; }
    public void setAttendanceId(String attendanceId) { this.attendanceId = attendanceId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public boolean isAttended() { return attended; }
    public void setAttended(boolean attended) { this.attended = attended; }

    public int getPointsAwarded() { return pointsAwarded; }
    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }
}
