package hu.balazs.hashtaglife;

import android.app.*;
import android.content.*;
import java.time.*;
import java.util.*;

public class Reminder extends BroadcastReceiver {
    private static final String SHOW = "hu.balazs.hashtaglife.SHOW";

    static void schedule(Context c) {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime next = now.with(LocalTime.of(Data.prefs(c).getInt("hour", 7), Data.prefs(c).getInt("min", 0)));
        if (!next.isAfter(now)) next = next.plusDays(1);
        PendingIntent p = PendingIntent.getBroadcast(c, 0, new Intent(c, Reminder.class).setAction(SHOW),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(AlarmManager.class)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), p);
    }

    @Override public void onReceive(Context c, Intent in) {
        if (SHOW.equals(in.getAction())) show(c);
        schedule(c);
    }

    private void show(Context c) {
        List<Integer> low = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 9; i++) if (Data.score(c, i, today) < 3) low.add(i);
        low.sort(Comparator.comparingInt(i -> Data.score(c, i, today)));
        StringJoiner text = new StringJoiner(", ");
        for (int i : low.subList(0, Math.min(3, low.size()))) text.add(Data.name(c, i));
        String msg = low.isEmpty() ? Data.t(c, "Nézd meg a naplót, és tartsd a ritmust.", "Check your log and keep the rhythm.")
                : Data.t(c, "Ma figyelj erre: ", "Focus today on: ") + text;

        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("m", Data.t(c, "Reggeli javaslat", "Morning suggestion"), NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        nm.notify(1, new Notification.Builder(c, "m").setSmallIcon(R.drawable.ic).setContentTitle("#life")
                .setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg))
                .setContentIntent(open).setAutoCancel(true).build());
    }
}
