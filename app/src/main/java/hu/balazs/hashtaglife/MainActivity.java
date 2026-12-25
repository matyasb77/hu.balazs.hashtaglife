package hu.balazs.hashtaglife;

import android.app.*;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.os.*;
import android.text.InputType;
import android.widget.*;
import java.time.LocalDate;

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
        button(list, (day.equals(LocalDate.now()) ? t("Mai nap", "Today") : t("Tegnap", "Yesterday"))
                + " (" + day + ")  ⇄", () -> {
            day = day.equals(LocalDate.now()) ? day.minusDays(1) : LocalDate.now();
            draw();
        });
        LinearLayout row = null;
        for (int i = 0; i < 9; i++) {
            final int n = i;
            if (i % 3 == 0) {
                if (i > 0) line(list, -1, pad / 6);
                row = new LinearLayout(this);
                list.addView(row);
            } else line(row, pad / 6, -1);
            double r = Data.ratio(this, i);
            String mark = r < 0 ? "⚪" : r < .5 ? "🔴" : r < 1 ? "🟡" : "🟢";
            boolean done = (Data.mask(this, day) >> i & 1) == 1;
            TextView cell = new TextView(this);
            cell.setText(mark + (done ? " ✓" : "") + "\n" + Data.name(this, i) + "\n"
                    + Data.count(this, i) + "/" + Data.goal(this, i));
            cell.setTextSize(14);
            cell.setGravity(Gravity.CENTER);
            cell.setMinHeight(7 * pad);
            if (done) cell.setBackgroundColor(0x3324794A);
            cell.setOnClickListener(v -> {
                Data.prefs(this).edit().putInt("d" + day, Data.mask(this, day) ^ (1 << n)).apply();
                draw();
            });
            cell.setOnLongClickListener(v -> { edit(n); return true; });
            row.addView(cell, new LinearLayout.LayoutParams(0, -1, 1));
        }
        button(list, t("Reggeli értesítés időpontja", "Morning notification time"), () -> new TimePickerDialog(this, (v, h, m) -> {
            Data.prefs(this).edit().putInt("hour", h).putInt("min", m).apply();
            Reminder.schedule(this);
        }, Data.prefs(this).getInt("hour", 7), Data.prefs(this).getInt("min", 0), true).show());
        TextView tip = new TextView(this);
        tip.setText(t("Koppints a mai jelöléshez. Hosszan nyomva átírhatod a nevet és a heti célt.",
                "Tap to mark a day. Long-press to edit the name and weekly goal."));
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

    private void edit(int i) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        EditText name = new EditText(this), goal = new EditText(this);
        name.setText(Data.name(this, i));
        goal.setInputType(InputType.TYPE_CLASS_NUMBER);
        goal.setText(String.valueOf(Data.goal(this, i)));
        form.addView(name);
        form.addView(goal);
        new AlertDialog.Builder(this).setTitle(t("Név és heti cél (1–7)", "Name and weekly goal (1–7)")).setView(form)
                .setPositiveButton(t("Mentés", "Save"), (d, w) -> {
                    int g = Data.goal(this, i);
                    try { g = Math.max(1, Math.min(7, Integer.parseInt(goal.getText().toString()))); }
                    catch (NumberFormatException ignored) { }
                    String text = name.getText().toString().trim();
                    SharedPreferences.Editor ed = Data.prefs(this).edit().putInt("g" + i, g);
                    if (!text.isEmpty() && !text.equals(Data.name(this, i))) ed.putString("n" + i, text);
                    ed.apply();
                    draw();
                }).setNegativeButton(t("Mégse", "Cancel"), null).show();
    }
}
