package hu.balazs.hashtaglife;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;

final class Data {
    static final String[] HU = {"Kultúra", "Együttlét", "Megnyugvás", "Tanulás", "Alkotás", "Pihenés",
            "Táplálkozás", "Mozgás", "Alvás"};
    static final String[] EN = {"Culture", "Togetherness", "Calm", "Learning", "Creating", "Rest",
            "Nutrition", "Movement", "Sleep"};

    static boolean hu(Context c) {
        return prefs(c).getString("lang", java.util.Locale.getDefault().getLanguage()).equals("hu");
    }
    static String t(Context c, String hu, String en) { return hu(c) ? hu : en; }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("d", Context.MODE_PRIVATE); }
    static String name(Context c, int i) { return prefs(c).getString("n" + i, (hu(c) ? HU : EN)[i]); }
    static int mask(Context c, LocalDate d) { return prefs(c).getInt("d" + d, 0); }

    /** Pont (0-3) a megadott nappal záruló 7 napban. */
    static int score(Context c, int i, LocalDate end) {
        int n = 0;
        for (int b = 0; b < 7; b++) n += (mask(c, end.minusDays(b)) >> i) & 1;
        return Math.min(n, 3);
    }
}
