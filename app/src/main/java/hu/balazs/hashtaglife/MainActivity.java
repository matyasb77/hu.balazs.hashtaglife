package hu.balazs.hashtaglife;

import android.app.*;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.os.*;
import android.widget.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class MainActivity extends Activity {
    private LocalDate day = LocalDate.now();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (getActionBar() != null) getActionBar().hide();
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        Reminder.schedule(this);
    }

    @Override protected void onResume() { super.onResume(); day = LocalDate.now(); draw(); }

    private void draw() {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        list.setPadding(pad, pad, pad, pad);

        LinearLayout langs = new LinearLayout(this);
        for (int step : new int[]{-1, 0, 1}) {
            Button x = new Button(this);
            x.setText(step < 0 ? "‹" : step > 0 ? "›" : Data.LANGUAGES[Data.lang(this)]);
            x.setAllCaps(false);
            x.setOnClickListener(v -> {
                Data.prefs(this).edit().putString("lang", Data.CODES[(Data.lang(this) + step + 5) % 5]).apply();
                Reminder.schedule(this);
                draw();
            });
            langs.addView(x, new LinearLayout.LayoutParams(0, -2, step == 0 ? 3 : 1));
        }
        TextView header = new TextView(this);
        header.setText("# life" + t(" - Segédeszköz a szokásaink fokozatos átalakításához", " - An aid for changing our habits step by step"));
        header.setTextSize(20);
        header.setGravity(Gravity.CENTER);
        list.addView(header);
        list.addView(langs);
        TextView intro = new TextView(this);
        SpannableStringBuilder help = new SpannableStringBuilder(t("Elég addig használni, amíg az új szokásokból rutin lesz, és újra minden zölddé válik önbevallásos alapon, de 21 napig mindenképp ajánlott!",
                "Use it until your new habits become routine and everything turns green again, based on self-report. At least 21 days are recommended!"));
        int from = help.length() + 1;
        help.append(" ").append(t("Érintsd meg röviden a területet, hogy az aznapi saját 1-5 értéked rögzíthesd! Hosszabb érintéssel tippeket kapsz.",
                "Tap an area briefly to record your own 1–5 score for the day! A longer press gives you tips."));
        help.setSpan(new StyleSpan(Typeface.BOLD), from, help.length(), 0);
        help.append(" ").append(t("Alul az aktuális aggregált értékeid láthatóak 4 naponta felezett súllyal.",
                "Below you see your current totals, with their weight halving every 4 days."));
        intro.setText(help);
        intro.setGravity(Gravity.CENTER);
        intro.setPadding(0, pad / 2, 0, pad / 2);
        list.addView(intro);
        LocalDate today = LocalDate.now();
        boolean editable = Data.editable(day);
        // a mai, még el nem mentett pontok piszkozatban maradnak
        String draft = (editable ? Data.prefs(this).getString("draft" + day, Data.saved(this, day)) : Data.saved(this, day)).replace('0', '-');
        LinearLayout nav = new LinearLayout(this);
        int[] steps = {-7, -1, 0, 1, 7};
        String[] labels = {"«", "‹", day.toString(), "›", "»"};
        for (int k = 0; k < 5; k++) {
            final int step = steps[k];
            Button x = new Button(this);
            x.setText(labels[k]);
            x.setMinWidth(0);
            x.setMinimumWidth(0);
            x.setEnabled(step <= 0 || !day.equals(today));
            x.setOnClickListener(v -> {
                if (step == 0) { pick(); return; }
                LocalDate next = day.plusDays(step);
                day = next.isAfter(LocalDate.now()) ? LocalDate.now() : next;
                draw();
            });
            nav.addView(x, new LinearLayout.LayoutParams(0, -2, step == 0 ? 2.4f : 1));
        }
        list.addView(nav);
        TextView info = new TextView(this);
        info.setText(day.equals(today) ? t("Ma bármikor értékelhetsz (1–5).", "You can rate any time today (1–5).")
                : editable ? t("Az elmúlt 7 napot még pótolhatod.", "You can still fill in the last 7 days.")
                : t("Korábbi nap: csak megtekinthető.", "Past day: view only."));
        info.setGravity(Gravity.CENTER);
        list.addView(info);

        // oszlop: lélek, szellem, test; sor: táplálás, akció, pihenés
        int[][] grid = {{0, 3, 6}, {1, 4, 7}, {2, 5, 8}};
        String[] cols = {t("Lélek", "Soul"), t("Szellem", "Mind"), t("Test", "Body")};
        String[] rows = {t("Táplálás", "Nourish"), t("Akció", "Action"), t("Pihenés", "Rest")};
        int side = pad * 3 / 2, gap = pad / 6;
        FrameLayout box = new FrameLayout(this);
        LinearLayout table = new LinearLayout(this);
        table.setOrientation(LinearLayout.VERTICAL);
        box.addView(table);
        list.addView(box);
        LinearLayout head = new LinearLayout(this);
        head.addView(new View(this), new LinearLayout.LayoutParams(side, 1));
        for (String c : cols) head.addView(label(c), new LinearLayout.LayoutParams(0, -2, 1));
        table.addView(head);
        boolean auto = day.isBefore(today) && draft.equals("---------") && Data.missed(this, day) >= 3;
        for (int y = 0; y < 3; y++) {
            if (y > 0) line(table, -1, gap);
            LinearLayout row = new LinearLayout(this);
            table.addView(row);
            FrameLayout axis = new FrameLayout(this);
            TextView name = label(rows[y]);
            name.setRotation(-90);
            axis.addView(name, new FrameLayout.LayoutParams(7 * pad, side, Gravity.CENTER));
            axis.setClipChildren(false);
            row.setClipChildren(false);
            row.addView(axis, new LinearLayout.LayoutParams(side, 7 * pad));
            for (int x = 0; x < 3; x++) {
                if (x > 0) line(row, gap, -1);
                final int n = grid[y][x];
                double value = Data.value(this, n, day, editable ? draft : null);
                char p = draft.charAt(n);
                TextView cell = new TextView(this);
                String mark = p != '-' ? p + " ✓" : auto ? "3 ⟳" : "–";
                cell.setText(Data.name(this, n) + "\n" + mark + "\n" + String.format("%.1f", value));
                cell.setTextSize(14);
                cell.setTextColor(0xFF222222);
                cell.setBackgroundColor(Data.color(value));
                cell.setGravity(Gravity.CENTER);
                cell.setOnClickListener(v -> { if (editable) rate(n); });
                cell.setOnLongClickListener(v -> { suggest(box, table.getHeight(), n); return true; });
                row.addView(cell, new LinearLayout.LayoutParams(0, 7 * pad, 1));
            }
        }
        if (editable) {
            boolean late = day.equals(today) && !LocalTime.now().isBefore(LocalTime.of(Data.prefs(this).getInt("ehour", 20),
                    Data.prefs(this).getInt("emin", 0)));
            Button save = new Button(this);
            save.setText(t("Mentés", "Save"));
            save.setEnabled(!draft.equals(Data.saved(this, day)) || (late && draft.contains("-")));
            save.setOnClickListener(v -> {
                if (!Data.editable(day)) { draw(); return; }
                // az esti figyelmeztetés ideje után már csak teljes értékelés menthető
                boolean now = day.equals(LocalDate.now()) && !LocalTime.now().isBefore(LocalTime.of(Data.prefs(this).getInt("ehour", 20),
                        Data.prefs(this).getInt("emin", 0)));
                if (now && draft.contains("-")) {
                    StringBuilder missing = new StringBuilder();
                    for (int i = 0; i < 9; i++)
                        if (draft.charAt(i) == '-') missing.append("\n• ").append(Data.name(this, i));
                    new AlertDialog.Builder(this).setTitle(t("Még nem menthetsz", "You can't save yet"))
                            .setMessage(t("Ezeket ma még nem értékelted:", "You haven't rated these today:") + missing)
                            .setPositiveButton("OK", null).show();
                    return;
                }
                Data.prefs(this).edit().putString("r" + day, draft).putString("draft" + day, draft).apply();
                draw();
            });
            list.addView(save);
        }
        button(list, t("Esti emlékeztető: ", "Evening reminder: ") + time("ehour", "emin", 20), () -> new TimePickerDialog(this, (v, h, mi) -> {
            Data.prefs(this).edit().putInt("ehour", h).putInt("emin", mi).apply();
            Reminder.schedule(this);
            draw();
        }, Data.prefs(this).getInt("ehour", 20), Data.prefs(this).getInt("emin", 0), true).show());
        button(list, t("Reggeli értesítés: ", "Morning notification: ") + time("hour", "min", 7), () -> new TimePickerDialog(this, (v, h, m) -> {
            Data.prefs(this).edit().putInt("hour", h).putInt("min", m).apply();
            Reminder.schedule(this);
            draw();
        }, Data.prefs(this).getInt("hour", 7), Data.prefs(this).getInt("min", 0), true).show());
        TextView tip = new TextView(this);
        tip.setText(t("A ✓ a már értékelt területet jelzi. Nyomd hosszan a javaslatokért.",
                "✓ marks a rated area. Long-press for suggestions."));
        list.addView(tip);

        ScrollView s = new ScrollView(this);
        s.setFitsSystemWindows(true);
        s.addView(list);
        setContentView(s);
    }

    private String t(String hu, String en) { return Data.t(this, hu, en); }

    private void line(LinearLayout parent, int w, int h) {
        View v = new View(this);
        v.setBackgroundColor(0xFF24794A);
        parent.addView(v, new LinearLayout.LayoutParams(w, h));
    }

    private void button(LinearLayout parent, String label, Runnable action) {
        Button x = new Button(this);
        x.setText(label);
        x.setOnClickListener(v -> action.run());
        parent.addView(x);
    }

    private TextView label(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private String time(String h, String m, int def) {
        return String.format("%02d:%02d", Data.prefs(this).getInt(h, def), Data.prefs(this).getInt(m, 0));
    }

    private void rate(int i) {
        String[] options = {"1", "2", "3", "4", "5"};
        new AlertDialog.Builder(this).setTitle(Data.name(this, i)).setItems(options, (d, which) -> {
            if (Data.editable(day)) {
                StringBuilder s = new StringBuilder(Data.prefs(this).getString("draft" + day, Data.saved(this, day)));
                s.setCharAt(i, (char) ('1' + which));
                SharedPreferences.Editor ed = Data.prefs(this).edit().putString("draft" + day, s.toString());
                // ha mind a kilenc megvan, magától mentődik
                if (s.indexOf("-") < 0 && s.indexOf("0") < 0) ed.putString("r" + day, s.toString());
                ed.apply();
            }
            draw();
        }).show();
    }

    private void pick() {
        DatePickerDialog d = new DatePickerDialog(this, (v, y, mo, dd) -> {
            day = LocalDate.of(y, mo + 1, dd);
            draw();
        }, day.getYear(), day.getMonthValue() - 1, day.getDayOfMonth());
        d.getDatePicker().setMaxDate(System.currentTimeMillis());
        d.show();
    }

    private void suggest(FrameLayout box, int height, int i) {
        TextView panel = new TextView(this);
        SpannableStringBuilder text = new SpannableStringBuilder(Data.title(this, i));
        text.setSpan(new StyleSpan(Typeface.BOLD), 0, text.length(), 0);
        text.append("\n\n").append(Data.tip(this, i));
        panel.setText(text);
        panel.setTextSize(17);
        panel.setTextColor(0xFF222222);
        panel.setBackgroundColor(0xFFF7F7F2);
        panel.setGravity(Gravity.START | Gravity.TOP);
        int p = (int) (16 * getResources().getDisplayMetrics().density);
        panel.setPadding(p, p, p, p);
        panel.setOnClickListener(v -> box.removeView(panel));
        box.addView(panel, new FrameLayout.LayoutParams(-1, height));
    }
}
