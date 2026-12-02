// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

/**
 * רשומת מעקב אישית (משקל, אימון או שיא), נשמרת באוסף progressLogs.
 * השדה type קובע אילו מהשדות האחרים רלוונטיים.
 */
public class ProgressLog {

    public static final String TYPE_WEIGHT = "WEIGHT";
    public static final String TYPE_WORKOUT = "WORKOUT";
    public static final String TYPE_PR = "PR";

    private String logId;
    private String uid;
    private long timestamp;
    private String type;
    private String exerciseName;
    private double value;
    private String unit;
    private int sets;
    private int reps;
    private int durationMin;
    private String notes;

    public ProgressLog() { }

    public ProgressLog(String uid, String type, double value, String unit, long timestamp) {
        this.uid = uid;
        this.type = type;
        this.value = value;
        this.unit = unit;
        this.timestamp = timestamp;
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
