package hu.balazs.hashtaglife;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;
import java.util.*;

final class Data {
    static final String[] HU = {"Kultúra", "Együttlét", "Megnyugvás", "Tanulás", "Alkotás", "Pihenés",
            "Táplálkozás", "Mozgás", "Alvás"};
    static final String[] EN = {"Culture", "Togetherness", "Calm", "Learning", "Creating", "Rest",
            "Nutrition", "Movement", "Sleep"};
    static final double KEEP = Math.pow(0.5, 1.0 / 4); // 4 rögzített nap felezési idő

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("d", Context.MODE_PRIVATE); }
    static boolean hu(Context c) {
        return prefs(c).getString("lang", Locale.getDefault().getLanguage()).equals("hu");
    }
    static String t(Context c, String hu, String en) { return hu(c) ? hu : en; }
    static String name(Context c, int i) { return prefs(c).getString("n" + i, (hu(c) ? HU : EN)[i]); }

    /** Kilenc karakter: 0-5 pont, vagy '-' ha még nincs megadva. */
    static String saved(Context c, LocalDate d) { return prefs(c).getString("r" + d, "---------"); }

    /** Összesített, halványuló összeg felső határa (csupa 5-ös): kb. 31,4. */
    static final double MAX = 5 / (1 - KEEP);

    /** A maximumról indul; a nem rögzített napok nem változtatnak rajta. */
    static double value(Context c, int i, LocalDate end) { return value(c, i, end, null); }

    /** A pending a még el nem mentett mai pontok, az azonnali színezéshez. */
    static double value(Context c, int i, LocalDate end, String pending) {
        TreeMap<String, String> days = new TreeMap<>();
        for (Map.Entry<String, ?> e : prefs(c).getAll().entrySet())
            if (e.getKey().matches("r\\d{4}-\\d{2}-\\d{2}") && e.getKey().compareTo("r" + end) <= 0)
                days.put(e.getKey(), (String) e.getValue());
        if (pending != null) days.put("r" + end, pending);
        double v = MAX;
        for (String s : days.values()) if (s.charAt(i) != '-') v = v * KEEP + Math.max(1, s.charAt(i) - '0');
        return v;
    }

    /** A kilenc közül a legkisebb a pasztellpiros, a maximum a menta; a többi arányosan. */
    static int color(double v, double min) {
        int[] c = {0xF4B6B6, 0xF8CBA6, 0xFAE8A4, 0xB9E4C4};
        double p = MAX - min < 0.01 ? 3 : Math.max(0, Math.min(3, 3 * (v - min) / (MAX - min)));
        int i = Math.min(2, (int) p);
        double f = p - i;
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8)
            out |= (int) Math.round(((c[i] >> s) & 255) * (1 - f) + ((c[i + 1] >> s) & 255) * f) << s;
        return out;
    }
}
