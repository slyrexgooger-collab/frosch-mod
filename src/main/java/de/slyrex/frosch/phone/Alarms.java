package de.slyrex.frosch.phone;

import java.time.LocalTime;

/** Rings when the time of an alarm has come, on the clock of the computer. */
final class Alarms {
    private static int last = -1;
    /** The alarm that rings right now, or null. */
    static Store.Alarm rings;
    private static long since;

    private Alarms() {
    }

    /** Called once a second. */
    static void tick() {
        LocalTime t = LocalTime.now();
        int now = t.getHour() * 60 + t.getMinute();
        if (last >= 0 && now != last) for (Store.Alarm a : Store.get().alarms) if (a.on && a.minute == now) ring(a);
        last = now;
        if (rings != null && System.currentTimeMillis() - since > 60_000) stop();
    }

    private static void ring(Store.Alarm a) {
        rings = a;
        since = System.currentTimeMillis();
        Phone.notice(new Phone.Notice("clock", "", a.name.isEmpty() ? "Alarm" : a.name, "It is " + time(a.minute) + ". Open the phone to stop it.", () -> {
            stop();
            PhoneScreen.app("clock");
        }));
    }

    static void stop() {
        rings = null;
    }

    static String time(int minute) {
        return String.format(java.util.Locale.ROOT, "%02d:%02d", minute / 60 % 24, minute % 60);
    }
}
