// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.logic;

import android.content.Context;
import android.content.SharedPreferences;

/** שמירת העדפות על המכשיר (SharedPreferences). */
public class LocalPrefs {

    private static final String FILE_NAME = "fittogether_prefs";
    private static final String KEY_DISPLAY_NAME = "display_name";

    private final SharedPreferences prefs;

    public LocalPrefs(Context context) {
        prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public String getDisplayName() {
        return prefs.getString(KEY_DISPLAY_NAME, "");
    }

    public void setDisplayName(String name) {
        prefs.edit().putString(KEY_DISPLAY_NAME, name == null ? "" : name).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
