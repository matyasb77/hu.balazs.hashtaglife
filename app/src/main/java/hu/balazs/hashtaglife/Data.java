package hu.balazs.hashtaglife;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;
import java.util.*;

final class Data {
    static final String[] CODES = {"en", "es", "zh", "de", "hu"};
    static final String[] LANGUAGES = {"English", "Español", "中文", "Deutsch", "Magyar"};
    private static final String[][] AREAS = {
        {"Culture", "Cooperation", "Calm", "Learning", "Creating", "Rest", "Nutrition", "Movement", "Sleep"},
        {"Cultura", "Cooperación", "Calma", "Aprendizaje", "Creación", "Descanso", "Nutrición", "Movimiento", "Sueño"},
        {"文化", "协作", "宁静", "学习", "创作", "放松", "营养", "运动", "睡眠"},
        {"Kultur", "Zusammenarbeit", "Stille", "Lernen", "Schaffen", "Erholung", "Ernährung", "Bewegung", "Schlaf"},
        {"Kultúra", "Együttműködés", "Megnyugvás", "Tanulás", "Alkotás", "Pihenés", "Táplálkozás", "Mozgás", "Alvás"}};
    private static final Map<String, String[]> WORDS = new HashMap<>();
    private static void put(String en, String es, String zh, String de) { WORDS.put(en, new String[]{en, es, zh, de}); }
    static {
        put("Soul", "Alma", "心灵", "Seele");
        put("Mind", "Mente", "思维", "Geist");
        put("Body", "Cuerpo", "身体", "Körper");
        put("Nourish", "Nutrir", "滋养", "Nähren");
        put("Action", "Acción", "行动", "Handeln");
        put("Rest", "Reposo", "休息", "Ruhen");
        put("Save", "Guardar", "保存", "Speichern");
        put("Cancel", "Cancelar", "取消", "Abbrechen");
        put("Name", "Nombre", "名称", "Name");
        put("Rate all the areas you haven't rated yet!", "¡Valora todas las áreas que aún no has valorado!", "请为还没评分的方面评分！", "Bewerte alle Bereiche, die du noch nicht bewertet hast!");
        put("You can rate any time today (1–5).", "Puedes valorar en cualquier momento del día (1–5).", "今天你可以随时评分（1–5）。", "Du kannst heute jederzeit bewerten (1–5).");
        put("✓ marks a rated area. Long-press for suggestions.", "✓ indica un área valorada. Mantén pulsado para ver sugerencias.", "✓ 表示已评分。长按查看建议。", "✓ markiert bewertete Bereiche. Lange drücken für Tipps.");
        put("You can't save yet", "Todavía no puedes guardar", "你还不能保存", "Du kannst noch nicht speichern");
        put("You haven't rated these today:", "Hoy aún no has valorado:", "你今天还没有评分：", "Das hast du heute noch nicht bewertet:");
        put("You're doing great, keep an eye on your balance today too!", "¡Vas muy bien, cuida también hoy tu equilibrio!", "你状态很好，今天也要注意平衡！", "Du bist gut unterwegs, achte auch heute auf dein Gleichgewicht!");
        put("Put more emphasis on this today: ", "Hoy pon más énfasis en: ", "今天请更加重视：", "Lege heute mehr Gewicht auf: ");
        put("You missed yesterday's rating. ", "Ayer no valoraste tu día. ", "昨天没有评分。", "Gestern hast du nicht bewertet. ");
        put("Yesterday was missed too, so 3 was recorded everywhere. You can still correct it. ", "Ayer tampoco valoraste, así que se anotó un 3 en todo. Aún puedes corregirlo. ", "昨天又没评分，已全部记为 3 分，你仍可更正。", "Auch gestern fehlte, daher wurde überall eine 3 eingetragen. Du kannst das noch ändern. ");
        put("You can still fill in the last 7 days.", "Aún puedes completar los últimos 7 días.", "最近 7 天仍可补录。", "Die letzten 7 Tage kannst du noch nachtragen.");
        put("Tap an area briefly to record your own 1–5 score for the day! A longer press gives you tips.", "¡Toca brevemente un área para anotar tu puntuación del día, de 1 a 5! Con una pulsación larga verás consejos.", "轻点某个方面，记录你当天的 1–5 分！长按可查看建议。", "Tippe kurz auf einen Bereich, um deinen Tageswert von 1–5 einzutragen! Langes Drücken zeigt dir Tipps.");
        put("Below you see your current totals, with their weight halving every 4 days.", "Abajo ves tus valores acumulados actuales, cuyo peso se reduce a la mitad cada 4 días.", "下方显示你当前的累计值，权重每 4 天减半。", "Unten siehst du deine aktuellen Summenwerte, deren Gewicht sich alle 4 Tage halbiert.");
        put("Reminders", "Recordatorios", "提醒", "Erinnerungen");
        put("Rate your day in all 9 areas (until midnight).", "Valora tu día en las 9 áreas (hasta medianoche).", "请在午夜前为今天的 9 个方面评分。", "Bewerte deinen Tag in allen 9 Bereichen (bis Mitternacht).");
        put("All areas are doing well. Have a good day!", "Todas las áreas van bien. ¡Que tengas un buen día!", "各方面都很好，祝你愉快！", "Alle Bereiche sind im grünen Bereich. Einen schönen Tag!");
        put("Also keep an eye on these today: ", "Hoy presta atención también a: ", "今天也请留意：", "Achte heute auch auf: ");
        put("Rate all 9 areas (1–5).", "Valora las 9 áreas (1–5).", "请为 9 个方面评分（1–5）。", "Bewerte alle 9 Bereiche (1–5).");
        put("Today can be rated from 18:00 to 24:00.", "El día de hoy se valora de 18:00 a 24:00.", "今天可在 18:00 至 24:00 评分。", "Der heutige Tag kann von 18 bis 24 Uhr bewertet werden.");
        put("Past day: view only.", "Día pasado: solo lectura.", "过去的日期：仅可查看。", "Vergangener Tag: nur ansehen.");
        put("Evening reminder: ", "Recordatorio nocturno: ", "晚间提醒：", "Abenderinnerung: ");
        put("Morning notification: ", "Aviso matinal: ", "早间通知：", "Morgenhinweis: ");
        put("✓ marks a rated area. Long-press to rename.", "✓ indica un área valorada. Mantén pulsado para renombrar.", "✓ 表示已评分。长按可重命名。", "✓ markiert bewertete Bereiche. Lange drücken zum Umbenennen.");
        put(" - An aid for changing our habits step by step", " - Una ayuda para cambiar nuestros hábitos paso a paso", " - 逐步改变习惯的辅助工具", " - Eine Hilfe, unsere Gewohnheiten schrittweise zu ändern");
        put("Use it until your new habits become routine and everything turns green again, based on self-report. At least 21 days are recommended!", "Úsala hasta que tus nuevos hábitos sean rutina y todo vuelva a estar en verde, según tu propia valoración. ¡Se recomiendan al menos 21 días!", "基于自我评估，使用到新习惯成为常规、全部重新变绿为止。建议至少坚持 21 天！", "Nutze sie auf Basis deiner Selbsteinschätzung, bis die neuen Gewohnheiten Routine sind und alles wieder grün wird. Mindestens 21 Tage werden empfohlen!");
    }
    static final double KEEP = Math.pow(0.5, 1.0 / 4); // 4 rögzített nap felezési idő

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("d", Context.MODE_PRIVATE); }
    static int lang(Context c) {
        String code = prefs(c).getString("lang", Locale.getDefault().getLanguage());
        return Math.max(0, Arrays.asList(CODES).indexOf(code));
    }
    static String t(Context c, String hu, String en) {
        int l = lang(c);
        if (l == 4) return hu;
        String[] w = WORDS.get(en);
        return w == null ? en : w[l];
    }
    static String name(Context c, int i) { return AREAS[lang(c)][i]; }

    private static final String[][] TITLES = {
        {"Culture", "Cooperation", "Calm", "Learning", "Creativity", "Rest", "Nutrition", "Movement", "Sleep"},
        {"cultura", "cooperación", "calma", "aprendizaje", "creación", "descanso", "nutrición", "movimiento", "sueño"},
        {"文化", "协作", "宁静", "学习", "创作", "放松", "营养", "运动", "睡眠"},
        {"Kultur", "Zusammenarbeit", "Stille", "Lernen", "Schaffen", "Erholung", "Ernährung", "Bewegung", "Schlaf"},
        {"Kulturális", "Együttműködési", "Megnyugvási", "Tanulási", "Alkotási", "Pihenési", "Táplálkozási", "Mozgási", "Alvási"}};
    static String title(Context c, int i) {
        int l = lang(c);
        String w = TITLES[l][i];
        if (l == 0) return w + " habit suggestions:";
        if (l == 1) return "Sugerencias de hábitos de " + w + ":";
        if (l == 2) return w + "习惯建议：";
        if (l == 3) return "Gewohnheitstipps – " + w + ":";
        return w + " szokásjavaslatok:";
    }
    /** A később megadott pár mondatos szövegek helye (területenként, minden nyelven). */
    static String tip(Context c, int i) { return ""; }

    /** Kilenc karakter: 0-5 pont, vagy '-' ha még nincs megadva. */
    static String saved(Context c, LocalDate d) { return prefs(c).getString("r" + d, "---------"); }

    /** Összesített, halványuló összeg felső határa (csupa 5-ös): kb. 31,4. */
    static final double MAX = 5 / (1 - KEEP);

    /** A maximumról indul; a nem rögzített napok nem változtatnak rajta. */
    static final double RED = 3 / (1 - KEEP);   // kb. 18,86: csupa 3-as
    static final double GREEN = 4 / (1 - KEEP); // kb. 25,14: csupa 4-es

    /** Ma és az előző 7 nap rögzíthető. */
    static boolean editable(LocalDate d) {
        LocalDate today = LocalDate.now();
        return !d.isAfter(today) && !d.isBefore(today.minusDays(7));
    }

    private static TreeMap<LocalDate, String> records(Context c) {
        TreeMap<LocalDate, String> days = new TreeMap<>();
        for (Map.Entry<String, ?> e : prefs(c).getAll().entrySet())
            if (e.getKey().matches("r\\d{4}-\\d{2}-\\d{2}"))
                days.put(LocalDate.parse(e.getKey().substring(1)), (String) e.getValue());
        return days;
    }

    /** Hány egymást követő nap maradt ki a megadott nappal bezárólag (az első rögzítés óta). */
    static int missed(Context c, LocalDate end) {
        TreeMap<LocalDate, String> days = records(c);
        if (days.isEmpty()) return 0;
        int n = 0;
        for (LocalDate d = end; d.isAfter(days.firstKey()) && !days.containsKey(d); d = d.minusDays(1)) n++;
        return n;
    }

    static double value(Context c, int i, LocalDate end) { return value(c, i, end, null); }

    /** A maximumról indul. A harmadik egymás utáni kimaradt naptól 3-assal számol. */
    static double value(Context c, int i, LocalDate end, String pending) {
        TreeMap<LocalDate, String> days = records(c);
        if (pending != null && pending.matches(".*[1-5].*")) days.put(end, pending);
        double v = MAX;
        if (days.isEmpty()) return v;
        LocalDate today = LocalDate.now();
        int miss = 0;
        for (LocalDate d = days.firstKey(); !d.isAfter(end); d = d.plusDays(1)) {
            String s = days.get(d);
            if (s == null) {
                if (d.isBefore(today) && ++miss >= 3) v = v * KEEP + 3;
            } else {
                miss = 0;
                if (s.charAt(i) != '-') v = v * KEEP + Math.max(1, s.charAt(i) - '0');
            }
        }
        return v;
    }

    /** Piros a csupa 3-as szintig, zöld a csupa 4-es szinttől, közte barack és vajsárga. */
    static int color(double v) {
        int[] c = {0xF4B6B6, 0xF8CBA6, 0xFAE8A4, 0xB9E4C4};
        double p = Math.max(0, Math.min(3, 3 * (v - RED) / (GREEN - RED)));
        int i = Math.min(2, (int) p);
        double f = p - i;
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8)
            out |= (int) Math.round(((c[i] >> s) & 255) * (1 - f) + ((c[i + 1] >> s) & 255) * f) << s;
        return out;
    }
}
