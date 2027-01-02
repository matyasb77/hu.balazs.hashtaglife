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
            notify(c, 2, Data.t(c, "Értékeld az összes területet, amit még nem értékeltél!",
                    "Rate all the areas you haven't rated yet!"));
        schedule(c);
    }

    private void morning(Context c) {
        LocalDate today = LocalDate.now();
        List<Integer> low = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (Data.value(c, i, today) < Data.GREEN - 0.01) low.add(i);
        low.sort(Comparator.comparingDouble(i -> Data.value(c, i, today)));
        StringJoiner text = new StringJoiner(", ");
        for (int i : low.subList(0, Math.min(3, low.size()))) text.add(Data.name(c, i));
        int missed = Data.missed(c, today.minusDays(1));
        String lead = missed == 0 ? "" : missed < 3
                ? Data.t(c, "Tegnap kimaradt az értékelés. ", "You missed yesterday's rating. ")
                : Data.t(c, "Tegnap is kimaradt, ezért mindenhova 3-as került. Még javíthatod. ",
                        "Yesterday was missed too, so 3 was recorded everywhere. You can still correct it. ");
        notify(c, 1, lead + (low.isEmpty()
                ? Data.t(c, "Jó vagy ma, figyelj az egyensúlyra ma is!", "You're doing great, keep an eye on your balance today too!")
                : Data.t(c, "Ma helyezz nagyobb hangsúlyt erre: ", "Put more emphasis on this today: ") + text));
    }

    private void notify(Context c, int id, String msg) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("m", Data.t(c, "Emlékeztetők", "Reminders"),
                NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        nm.notify(id, new Notification.Builder(c, "m").setSmallIcon(R.drawable.ic).setContentTitle("# life")
                .setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg))
                .setContentIntent(open).setAutoCancel(true).build());
    }
}
