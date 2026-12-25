package hu.balazs.hashtaglife;

import android.app.*;
import android.content.*;
import java.time.*;
import java.util.*;

public class Reminder extends BroadcastReceiver {
    private static final String MORNING = "hu.balazs.hashtaglife.SHOW";
    private static final String EVENING = "hu.balazs.hashtaglife.EVENING";

    static void schedule(Context c) {
        set(c, 0, MORNING, Data.prefs(c).getInt("hour", 7), Data.prefs(c).getInt("min", 0));
        set(c, 1, EVENING, Data.prefs(c).getInt("ehour", 20), Data.prefs(c).getInt("emin", 0));
    }

    private static void set(Context c, int id, String action, int h, int m) {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime next = now.with(LocalTime.of(h, m));
        if (!next.isAfter(now)) next = next.plusDays(1);
        PendingIntent p = PendingIntent.getBroadcast(c, id, new Intent(c, Reminder.class).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), p);
    }

    @Override public void onReceive(Context c, Intent in) {
        if (MORNING.equals(in.getAction())) morning(c);
        if (EVENING.equals(in.getAction()) && Data.saved(c, LocalDate.now()).contains("-"))
            notify(c, 2, Data.t(c, "Értékeld a mai napodat mind a 9 területen (éjfélig).",
                    "Rate your day in all 9 areas (until midnight)."));
        schedule(c);
    }

    private void morning(Context c) {
        LocalDate today = LocalDate.now();
        List<Integer> low = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (Data.value(c, i, today) < Data.MAX - 0.05) low.add(i);
        low.sort(Comparator.comparingDouble(i -> Data.value(c, i, today)));
        StringJoiner text = new StringJoiner(", ");
        for (int i : low.subList(0, Math.min(3, low.size()))) text.add(Data.name(c, i));
        notify(c, 1, low.isEmpty() ? Data.t(c, "Minden terület rendben. Szép napot!", "All areas are doing well. Have a good day!")
                : Data.t(c, "Mai nap ezekre is figyelj: ", "Also keep an eye on these today: ") + text);
    }

    private void notify(Context c, int id, String msg) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("m", Data.t(c, "Emlékeztetők", "Reminders"),
                NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        nm.notify(id, new Notification.Builder(c, "m").setSmallIcon(R.drawable.ic).setContentTitle("#life")
                .setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg))
                .setContentIntent(open).setAutoCancel(true).build());
    }
}
