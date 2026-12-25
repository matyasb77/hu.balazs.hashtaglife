package hu.balazs.hashtaglife;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;

final class Data {
    static final String[] HU = {"Kultúra", "Együttlét", "Megnyugvás", "Tanulás", "Alkotás", "Pihenés",
            "Táplálkozás", "Mozgás", "Alvás"};
    static final String[] EN = {"Culture", "Togetherness", "Calm", "Learning", "Creating", "Rest",
            "Nutrition", "Movement", "Sleep"};
    static final int[] GOALS = {1, 5, 5, 3, 2, 4, 7, 3, 7};

    static boolean hu(Context c) {
        return prefs(c).getString("lang", java.util.Locale.getDefault().getLanguage()).equals("hu");
    }
    static String t(Context c, String hu, String en) { return hu(c) ? hu : en; }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("d", Context.MODE_PRIVATE); }
    static String name(Context c, int i) { return prefs(c).getString("n" + i, (hu(c) ? HU : EN)[i]); }
    static int goal(Context c, int i) { return prefs(c).getInt("g" + i, GOALS[i]); }
    static int mask(Context c, LocalDate d) { return prefs(c).getInt("d" + d, 0); }

    static int count(Context c, int i) {
        int n = 0;
        for (int b = 0; b < 7; b++) n += (mask(c, LocalDate.now().minusDays(b)) >> i) & 1;
        return n;
    }

    /** Teljesítés a heti célhoz képest; -1, ha még nincs adat. */
    static double ratio(Context c, int i) {
        int span = 0;
        for (int b = 0; b < 7; b++) if (mask(c, LocalDate.now().minusDays(b)) != 0) span = b + 1;
        if (span == 0) return -1;
        return count(c, i) / Math.max(1.0, goal(c, i) * span / 7.0);
    }
}
