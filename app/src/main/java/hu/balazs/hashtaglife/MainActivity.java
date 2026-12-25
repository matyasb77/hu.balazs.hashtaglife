package hu.balazs.hashtaglife;

import android.app.*;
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

        button(list, Data.hu(this) ? "English" : "Magyar", () -> {
            Data.prefs(this).edit().putString("lang", Data.hu(this) ? "en" : "hu").apply();
            Reminder.schedule(this);
            draw();
        });
        LocalDate today = LocalDate.now();
        boolean editable = day.equals(today) && LocalTime.now().getHour() >= 18;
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
        info.setText(editable ? t("Pontozd mind a 9 területet (1–5).", "Rate all 9 areas (1–5).")
                : day.equals(today) ? t("A mai nap 18:00 és 24:00 között értékelhető.", "Today can be rated from 18:00 to 24:00.")
                : t("Korábbi nap: csak megtekinthető.", "Past day: view only."));
        info.setGravity(Gravity.CENTER);
        list.addView(info);

        // oszlop: lélek, szellem, test; sor: táplálás, akció, pihenés
        int[][] grid = {{0, 3, 6}, {1, 4, 7}, {2, 5, 8}};
        String[] cols = {t("Lélek", "Soul"), t("Szellem", "Mind"), t("Test", "Body")};
        String[] rows = {t("Táplálás", "Nourish"), t("Akció", "Action"), t("Pihenés", "Rest")};
        int side = pad * 3 / 2, gap = pad / 6;
        LinearLayout head = new LinearLayout(this);
        head.addView(new View(this), new LinearLayout.LayoutParams(side, 1));
        for (String c : cols) head.addView(label(c), new LinearLayout.LayoutParams(0, -2, 1));
        list.addView(head);
        double lowest = Data.MAX;
        for (int i = 0; i < 9; i++) lowest = Math.min(lowest, Data.value(this, i, day, editable ? draft : null));
        final double min = lowest;
        for (int y = 0; y < 3; y++) {
            if (y > 0) line(list, -1, gap);
            LinearLayout row = new LinearLayout(this);
            list.addView(row);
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
                cell.setText(Data.name(this, n) + (p == '-' ? "" : "\n✓"));
                cell.setTextSize(14);
                cell.setTextColor(0xFF222222);
                cell.setBackgroundColor(Data.color(value, min));
                cell.setGravity(Gravity.CENTER);
                cell.setOnClickListener(v -> { if (editable) rate(n); });
                cell.setOnLongClickListener(v -> { edit(n); return true; });
                row.addView(cell, new LinearLayout.LayoutParams(0, 7 * pad, 1));
            }
        }
        if (editable) {
            Button save = new Button(this);
            save.setText(t("Mentés", "Save"));
            save.setEnabled(!draft.contains("-") && !draft.equals(Data.saved(this, day)));
            save.setOnClickListener(v -> {
                if (day.equals(LocalDate.now()))
                    Data.prefs(this).edit().putString("r" + day, draft).remove("draft" + day).apply();
                draw();
            });
            list.addView(save);
        }
        button(list, t("Esti emlékeztető: ", "Evening reminder: ") + time("ehour", "emin", 20), () -> new TimePickerDialog(this, (v, h, mi) -> {
            Data.prefs(this).edit().putInt("ehour", Math.max(18, h)).putInt("emin", h < 18 ? 0 : mi).apply();
            Reminder.schedule(this);
            draw();
        }, Data.prefs(this).getInt("ehour", 20), Data.prefs(this).getInt("emin", 0), true).show());
        button(list, t("Reggeli értesítés: ", "Morning notification: ") + time("hour", "min", 7), () -> new TimePickerDialog(this, (v, h, m) -> {
            Data.prefs(this).edit().putInt("hour", h).putInt("min", m).apply();
            Reminder.schedule(this);
            draw();
        }, Data.prefs(this).getInt("hour", 7), Data.prefs(this).getInt("min", 0), true).show());
        TextView tip = new TextView(this);
        tip.setText(t("A ✓ a megadott pontot jelzi. Hosszan nyomva átírhatod a nevet.",
                "✓ marks a rated area. Long-press to rename."));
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
            if (day.equals(LocalDate.now())) {
                StringBuilder s = new StringBuilder(Data.prefs(this).getString("draft" + day, Data.saved(this, day)));
                s.setCharAt(i, (char) ('1' + which));
                Data.prefs(this).edit().putString("draft" + day, s.toString()).apply();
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

    private void edit(int i) {
        EditText name = new EditText(this);
        name.setText(Data.name(this, i));
        new AlertDialog.Builder(this).setTitle(t("Név", "Name")).setView(name)
                .setPositiveButton(t("Mentés", "Save"), (d, w) -> {
                    String text = name.getText().toString().trim();
                    if (!text.isEmpty() && !text.equals(Data.name(this, i)))
                        Data.prefs(this).edit().putString("n" + i, text).apply();
                    draw();
                }).setNegativeButton(t("Mégse", "Cancel"), null).show();
    }
}
