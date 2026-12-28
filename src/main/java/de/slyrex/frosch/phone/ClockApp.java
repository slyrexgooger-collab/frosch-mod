package de.slyrex.frosch.phone;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Timers;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The time here and in the game, alarms, a stopwatch and timers. The timers are the same as in the menu. */
final class ClockApp extends App {
    private static final String[] TABS = {"Clock", "Alarms", "Stopwatch", "Timer"};
    private static final Icon[] ICONS = {Icon.SUN, Icon.BELL, Icon.REFRESH, Icon.CLOCK};
    private static final int[] QUICK = {60, 180, 300, 600, 900, 1800};

    private final Scroll list = new Scroll();
    private int tab;
    private int hour = 12, minute, length = 300;
    /** The stopwatch: what it had before, and since when it runs (0 = it stands). */
    private long before, since;
    private final List<Long> laps = new ArrayList<>();

    @Override
    void draw() {
        if (Alarms.rings != null) {
            rings();
            return;
        }
        float bottom = y2 - 22;
        int start = list.begin(x1, y1, x2, bottom);
        float y = Kit.title(TABS[tab], start + 3);
        y = switch (tab) {
            case 0 -> clock(y);
            case 1 -> alarms(y);
            case 2 -> stopwatch(y);
            default -> timers(y);
        };
        list.end(start, (int) y);
        Kit.tabs(y2, "clock", ICONS, TABS, null, tab, i -> {
            tab = i;
            list.top();
        });
    }

    private void rings() {
        float shake = 3 * (float) Math.sin(Anim.time() * 40);
        Gfx.push();
        Gfx.turn(shake, cx(), y1 + 80);
        Icon.BELL.draw(cx(), y1 + 80, 46, Style.ORANGE);
        Gfx.pop();
        Gfx.centered(true, 26, Alarms.time(Alarms.rings.minute), cx(), y1 + 118, Style.TEXT);
        Gfx.centered(false, 8, Alarms.rings.name.isEmpty() ? "Alarm" : Alarms.rings.name, cx(), y1 + 150, Style.MUTED);
        Kit.button(x1 + 20, y2 - 50, x2 - 20, y2 - 26, "Stop", Style.ORANGE, 0xFF000000, Alarms::stop);
    }

    // ---------- clock ----------

    private float clock(float y) {
        float r = 45, cy = y + r + 4;
        Gfx.circle(cx(), cy, r, Style.CARD);
        for (int i = 0; i < 60; i++) {
            float a = i * 6 * 0.0174533f, sx = (float) Math.sin(a), sy = -(float) Math.cos(a), in = i % 5 == 0 ? r - 7 : r - 4;
            Gfx.line(cx() + sx * in, cy + sy * in, cx() + sx * (r - 2), cy + sy * (r - 2), i % 5 == 0 ? 1.1f : 0.6f, i % 5 == 0 ? Style.TEXT : Style.FAINT);
        }
        for (int i = 1; i <= 12; i++) {
            float a = i * 30 * 0.0174533f;
            Gfx.centered(false, 7, String.valueOf(i), cx() + (r - 13) * (float) Math.sin(a), cy - (r - 13) * (float) Math.cos(a) - 3.7f, Style.TEXT);
        }
        LocalTime t = LocalTime.now();
        float sec = t.getSecond() + t.getNano() / 1e9f, min = t.getMinute() + sec / 60, h = t.getHour() % 12 + min / 60;
        AppIcon.hand(cx(), cy, h * 30, r * 0.5f, 2.4f, Style.TEXT);
        AppIcon.hand(cx(), cy, min * 6, r * 0.76f, 1.8f, Style.TEXT);
        AppIcon.hand(cx(), cy, sec * 6, r * 0.82f, 0.8f, Style.ORANGE);
        Gfx.circle(cx(), cy, 2.2f, Style.ORANGE);
        y = cy + r + 10;
        Kit.Group g = new Kit.Group("world", y);
        g.link(Icon.HOME, Style.BLUE, "Here", Time.clock(), null);
        if (mc().level != null) {
            g.link(WeatherApp.night() ? Icon.MOON : Icon.SUN, Style.ORANGE, "In the game", WeatherApp.clock(), null);
            g.link(Icon.CLOCK, Style.GREEN, WeatherApp.night() ? "Until the morning" : "Until the night", WeatherApp.until(), null);
            g.link(Icon.CHART, Style.PURPLE, "Day in this world", String.valueOf(mc().level.getOverworldClockTime() / 24000), null);
        }
        return g.end();
    }

    // ---------- alarms ----------

    /** Two columns of digits that are turned with the wheel or the arrows. */
    private float wheels(float y, int a, int b, int most, java.util.function.IntConsumer setA, java.util.function.IntConsumer setB) {
        Gfx.round(x1 + Kit.PAD, y, x2 - Kit.PAD, y + 54, 9, Style.CARD);
        Gfx.round(x1 + Kit.PAD + 6, y + 18, x2 - Kit.PAD - 6, y + 36, 5, Style.light ? 0xFFEDEDF0 : 0xFF2A2A2D);
        wheel(cx() - 26, y, a, most, setA);
        wheel(cx() + 26, y, b, 60, setB);
        Gfx.centered(true, 13, ":", cx(), y + 19, Style.TEXT);
        return y + 62;
    }

    private void wheel(float cx, float y, int value, int n, java.util.function.IntConsumer set) {
        String id = "wheel" + tab + (int) (cx - x1);
        float at = Anim.around(Anim.id(id), value, n, 16);
        Ui.clip(cx - 18, y + 1, cx + 18, y + 53);
        for (int i = -2; i <= 2; i++) {
            int v = Math.floorMod(Math.round(at) + i, n);
            float off = Math.round(at) + i - at, a = Math.max(0, 1 - Math.abs(off) * 0.55f);
            Gfx.centered(Math.abs(off) < 0.5f, 13, String.format(Locale.ROOT, "%02d", v), cx, y + 20 + off * 17, Gfx.alpha(Style.TEXT, a));
        }
        Ui.unclip();
        Ui.hitHold(cx - 18, y, cx + 18, y + 18, () -> set.accept(Math.floorMod(value - 1, n)));
        Ui.hitHold(cx - 18, y + 36, cx + 18, y + 54, () -> set.accept((value + 1) % n));
        float from = Ui.mouseY;
        int was = value;
        Ui.hitDrag(cx - 18, y + 18, cx + 18, y + 36, (mx, my) -> set.accept(Math.floorMod(was + Math.round((from - my) / 9), n)));
    }

    private float alarms(float y) {
        y = wheels(y, hour, minute, 24, v -> hour = v, v -> minute = v);
        y = Kit.big(y, "Add an alarm", () -> {
            Store.Alarm a = new Store.Alarm();
            a.minute = hour * 60 + minute;
            Store.get().alarms.removeIf(o -> o.minute == a.minute);
            Store.get().alarms.add(a);
            Store.get().alarms.sort(java.util.Comparator.comparingInt(o -> o.minute));
            Store.save();
        });
        List<Store.Alarm> all = Store.get().alarms;
        if (all.isEmpty()) return Kit.note("An alarm rings at this time on the clock of your computer, while the game runs.", y);
        Kit.Group g = new Kit.Group("alarms", y);
        for (Store.Alarm a : List.copyOf(all)) {
            g.own(27, () -> {
                a.on = !a.on;
                Store.save();
            }, b -> {
                Gfx.text(false, 15, Alarms.time(a.minute), b[0] + 8, b[1] + 5, a.on ? Style.TEXT : Style.FAINT);
                Kit.toggleAt(Anim.id("alarm", a.minute), b[2] - 27, b[1] + 7.5f, a.on);
                Kit.icon(Icon.TRASH, b[2] - 40, b[1] + 13.5f, 9, Style.FAINT, () -> {
                    all.remove(a);
                    Store.save();
                });
            });
        }
        return g.end();
    }

    // ---------- stopwatch ----------

    private long run() {
        return before + (since == 0 ? 0 : System.currentTimeMillis() - since);
    }

    private static String exact(long ms) {
        return String.format(Locale.ROOT, "%02d:%02d.%02d", ms / 60_000, ms / 1000 % 60, ms / 10 % 100);
    }

    private float stopwatch(float y) {
        long now = run();
        Gfx.centered(false, 27, exact(now), cx(), y + 18, Style.TEXT);
        float cy = y + 76;
        boolean on = since != 0;
        circle(x1 + 32, cy, on || now == 0 ? "Lap" : "Reset", Style.light ? 0xFFDCDCE1 : 0xFF333336, Style.TEXT, () -> {
            if (since != 0) laps.addFirst(run());
            else {
                before = 0;
                laps.clear();
            }
        });
        circle(x2 - 32, cy, on ? "Stop" : "Start", on ? 0xFF3A1412 : 0xFF0F2E17, on ? Style.RED : Style.GREEN, () -> {
            if (since == 0) since = System.currentTimeMillis();
            else {
                before = run();
                since = 0;
            }
        });
        y = cy + 32;
        if (laps.isEmpty()) return y;
        Kit.Group g = new Kit.Group("laps", y);
        for (int i = 0; i < laps.size(); i++) {
            long total = laps.get(i), one = total - (i + 1 < laps.size() ? laps.get(i + 1) : 0);
            g.link(null, 0, "Lap " + (laps.size() - i), exact(one), null);
        }
        return g.end();
    }

    private static void circle(float cx, float cy, String label, int color, int ink, Runnable action) {
        boolean over = Ui.over(cx - 20, cy - 20, cx + 20, cy + 20);
        Gfx.circle(cx, cy, 20, color);
        Gfx.arc(cx, cy, 18.6f, 0.9f, 0, 360, over ? Gfx.alpha(ink, 0.6f) : Style.BACK);
        Gfx.centered(false, 7.5f, label, cx, cy - 4, ink);
        Ui.hit(cx - 20, cy - 20, cx + 20, cy + 20, action);
    }

    // ---------- timers ----------

    private float timers(float y) {
        y = wheels(y, length / 60 % 100, length % 60, 100, v -> length = v * 60 + length % 60, v -> length = length / 60 * 60 + v);
        for (int i = 0; i < QUICK.length; i++) {
            int s = QUICK[i];
            float w = (w() - 2 * Kit.PAD - 10) / 6, a = x1 + Kit.PAD + i * (w + 2);
            boolean on = s == length;
            Gfx.round(a, y, a + w, y + 14, 5, on ? Style.TINT : Style.CARD);
            Gfx.centered(false, 5.6f, s / 60 + " min", a + w / 2, y + 4.2f, on ? Style.on(Style.TINT) : Style.TEXT);
            Ui.hit(a, y, a + w, y + 14, () -> length = s);
        }
        y += 21;
        y = Kit.big(y, "Start", () -> {
            if (length > 0) Timers.start("Timer", length);
        });
        List<FroschConfig.Timer> all = FroschConfig.get().timers;
        if (all.isEmpty()) return y;
        Kit.Group g = new Kit.Group("timers", y);
        for (FroschConfig.Timer t : List.copyOf(all)) g.own(28, null, b -> {
            boolean runs = Timers.started(t);
            Gfx.text(false, 14, Timers.format(Timers.left(t)), b[0] + 8, b[1] + 4, runs && t.left == 0 ? Style.TEXT : Style.MUTED);
            Kit.sub(Gfx.clip(t.name, 80, false, Kit.SUB), b[0] + 9, b[1] + 19, Style.MUTED);
            float done = t.seconds <= 0 || !runs ? 0 : Anim.clamp(Timers.left(t) / (t.seconds * 1000f));
            Gfx.arc(b[2] - 40, b[1] + 14, 9, 1.6f, 0, 360, Style.light ? 0xFFE0E0E5 : 0xFF333336);
            Gfx.arc(b[2] - 40, b[1] + 14, 9, 1.6f, 0, 360 * done, Style.ORANGE);
            Kit.icon(!runs ? Icon.REFRESH : t.left > 0 ? Icon.PLAY : Icon.PAUSE, b[2] - 40, b[1] + 14, 8, Style.ORANGE, () -> {
                if (runs) Timers.pause(t);
                else Timers.restart(t);
            });
            Kit.icon(Icon.CLOSE, b[2] - 15, b[1] + 14, 9, Style.MUTED, () -> {
                all.remove(t);
                FroschConfig.save();
            });
        });
        return g.end();
    }
}
