// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.model;

/**
 * ענפי הספורט במערכת. בענן נשמר ה-key (באנגלית), ובמסך מוצג השם בעברית.
 */
public enum SportType {
    RUNNING("running", "ריצה"),
    GYM("gym", "חדר כושר"),
    BASKETBALL("basketball", "כדורסל"),
    FOOTBALL("football", "כדורגל"),
    CYCLING("cycling", "רכיבה"),
    SWIMMING("swimming", "שחייה"),
    YOGA("yoga", "יוגה");

    private final String key;
    private final String label;

    SportType(String key, String label) {
        this.key = key;
        this.label = label;
    }

    public String getKey() { return key; }
    public String getLabel() { return label; }

    /** מחזיר את השם בעברית לפי ה-key, או את ה-key עצמו אם אינו מוכר. */
    public static String labelFor(String key) {
        for (SportType sport : values()) {
            if (sport.key.equals(key)) return sport.label;
        }
        return key == null ? "" : key;
    }
}
