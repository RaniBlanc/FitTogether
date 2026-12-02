// נכתב בסיוע כלי AI (Claude), כנדרש לסימון לפי סעיף 3.6 באבן דרך 2.
package com.fittogether.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.fittogether.R;
import com.fittogether.model.SportType;
import com.fittogether.model.User;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * טופס העדפות הכושר (view_fitness_form.xml), משותף לאשף הכושר ולעריכת הפרופיל.
 */
public class FitnessForm {

    private final RadioGroup groupLevel;
    private final ChipGroup groupSports;
    private final EditText inputRadius;
    private final EditText inputStartHour;
    private final EditText inputEndHour;

    public FitnessForm(View root) {
        groupLevel = root.findViewById(R.id.groupLevel);
        groupSports = root.findViewById(R.id.groupSports);
        inputRadius = root.findViewById(R.id.inputRadius);
        inputStartHour = root.findViewById(R.id.inputStartHour);
        inputEndHour = root.findViewById(R.id.inputEndHour);

        LayoutInflater inflater = LayoutInflater.from(groupSports.getContext());
        for (SportType sport : SportType.values()) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_sport_chip, groupSports, false);
            chip.setText(sport.getLabel());
            chip.setTag(sport.getKey());
            chip.setCheckable(true);
            groupSports.addView(chip);
        }
        fill(new User());
    }

    /** מציג בטופס את ערכי המשתמש. */
    public void fill(User user) {
        RadioButton level = (RadioButton) groupLevel.getChildAt(user.getFitnessLevel() - 1);
        groupLevel.check(level.getId());
        for (int i = 0; i < groupSports.getChildCount(); i++) {
            Chip chip = (Chip) groupSports.getChildAt(i);
            chip.setChecked(user.getPreferredSports().contains((String) chip.getTag()));
        }
        inputRadius.setText(String.valueOf(user.getSearchRadiusKm()));
        inputStartHour.setText(String.valueOf(user.getPreferredStartHour()));
        inputEndHour.setText(String.valueOf(user.getPreferredEndHour()));
    }

    public void setEnabled(boolean enabled) {
        for (int i = 0; i < groupLevel.getChildCount(); i++) {
            groupLevel.getChildAt(i).setEnabled(enabled);
        }
        for (int i = 0; i < groupSports.getChildCount(); i++) {
            groupSports.getChildAt(i).setEnabled(enabled);
        }
        inputRadius.setEnabled(enabled);
        inputStartHour.setEnabled(enabled);
        inputEndHour.setEnabled(enabled);
    }

    /**
     * בודק את הקלט ומוסיף אותו למפת השדות לשמירה.
     * @return 0 אם הקלט תקין, אחרת מזהה של הודעת שגיאה.
     */
    public int writeTo(Map<String, Object> fields) {
        List<String> sports = new ArrayList<>();
        for (int i = 0; i < groupSports.getChildCount(); i++) {
            Chip chip = (Chip) groupSports.getChildAt(i);
            if (chip.isChecked()) sports.add((String) chip.getTag());
        }
        if (sports.isEmpty()) return R.string.error_choose_sport;

        double radius;
        int startHour;
        int endHour;
        try {
            radius = Double.parseDouble(inputRadius.getText().toString().trim());
            startHour = Integer.parseInt(inputStartHour.getText().toString().trim());
            endHour = Integer.parseInt(inputEndHour.getText().toString().trim());
        } catch (NumberFormatException e) {
            return R.string.error_invalid_numbers;
        }
        if (radius <= 0 || radius > 100) return R.string.error_radius_range;
        if (startHour < 0 || startHour > 23 || endHour < 0 || endHour > 24) {
            return R.string.error_hours_range;
        }

        View checked = groupLevel.findViewById(groupLevel.getCheckedRadioButtonId());
        fields.put("fitnessLevel", groupLevel.indexOfChild(checked) + 1);
        fields.put("preferredSports", sports);
        fields.put("searchRadiusKm", radius);
        fields.put("preferredStartHour", startHour);
        fields.put("preferredEndHour", endHour);
        return 0;
    }
}
