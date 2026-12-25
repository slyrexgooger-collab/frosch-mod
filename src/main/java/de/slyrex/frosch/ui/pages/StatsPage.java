package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ProgressSettings;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Stats;
import de.slyrex.frosch.feature.Stats.Area;
import de.slyrex.frosch.feature.Stats.Day;
import de.slyrex.frosch.feature.Stats.Period;
import de.slyrex.frosch.feature.Stats.Stat;
import de.slyrex.frosch.feature.Stats.Unit;
import de.slyrex.frosch.feature.Tasks;
import de.slyrex.frosch.feature.Tasks.Goal;
import de.slyrex.frosch.feature.Tasks.Group;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Badge;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the player did: big numbers, a chart of the last days, all numbers in a list, records, and a card to take a picture of. */
public class StatsPage extends Page {
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH), DAY = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH),
            LONG = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final String[] PERIODS = Arrays.stream(Period.values()).map(p -> p.title).toArray(String[]::new);
    /** The big numbers, also on the card. */
    private static final Stat[] BIG = {Stat.TIME, Stat.WAY, Stat.KILLS, Stat.BROKEN, Stat.PLACED, Stat.HITS};
    private static final Stat[] RECORDS = {Stat.TIME, Stat.WAY, Stat.SPEED, Stat.COMBO, Stat.ROW, Stat.KILLS, Stat.HITS, Stat.BROKEN, Stat.PLACED, Stat.JUMPS};
    private static final String[] RECORD_NAMES = {"Longest day", "Longest way", "Top speed", "Best combo", "Wins in a row", "Most wins", "Most hits", "Most blocks broken", "Most blocks placed", "Most jumps"};
    private static final int[] RANGES = {14, 30};
    private static final int CHART = 128, WORLDS = 5, BADGES = 6;

    /** A line with a number: records, and the time in a world. part is the length of its bar. */
    private record Line(Icon icon, String title, String value, String more, float part) {
    }

    private static Period period = Period.TODAY;
    private static boolean card;

    /** What the chart shows. */
    private Stat stat = Stat.TIME;
    /** Everything written on the page is made once a second, or when something else is chosen (then known is -1). */
    private int known = -1;
    private final String[] texts = new String[Stat.values().length], hints = new String[BIG.length];
    private final List<Line> records = new ArrayList<>(), worlds = new ArrayList<>();
    private final List<Goal> badges = new ArrayList<>();
    private long[] bars = {};
    /** The number at the top line of the chart, also as a text. */
    private long high = 1;
    private String most = "", chartKey = "";
    private boolean empty;

    public StatsPage() {
        for (Stat s : Stat.values()) if (s.name().equals(FroschConfig.get().progress.chart)) stat = s;
    }

    @Override
    public int render(int y) {
        ProgressSettings p = FroschConfig.get().progress;
        if (known != Stats.version()) remember(p);
        Ui.tabs("statsPeriod", x1, y, w() - 92, PERIODS, period.ordinal(), i -> {
            period = Period.values()[i];
            known = -1;
        });
        Ui.button(x2 - 84, y, 84, 18, card ? Icon.CHART : Icon.IMAGE, card ? "Numbers" : "Card", () -> card = !card);
        y += 26;
        if (card) return picture(y, p);
        boolean wide = w() >= 440;
        int lw = wide ? Math.round(w() * 0.6f) : w(), x = wide ? x1 + lw + 12 : x1;
        int left = worlds(records(chart(big(y, lw), lw, p), lw), lw);
        if (wide) return Math.max(settings(left, lw, p), list(x, y - 3, x2 - x));
        return settings(list(x, left, x2 - x), lw, p);
    }

    // ---------- what is written ----------

    private void remember(ProgressSettings p) {
        known = Stats.version();
        for (Stat s : Stat.values()) texts[s.ordinal()] = s.unit.show(Stats.get(period, s));
        for (int i = 0; i < BIG.length; i++) hints[i] = "Yesterday " + BIG[i].unit.show(Stats.ago(1, BIG[i]));
        int days = p.chartDays == RANGES[1] ? RANGES[1] : RANGES[0];
        bars = new long[days];
        for (int i = 0; i < days; i++) bars[i] = Stats.ago(days - 1 - i, stat);
        empty = Arrays.stream(bars).allMatch(n -> n == 0);
        high = Math.max(lowest(stat.unit), Arrays.stream(bars).max().orElse(0));
        most = stat.unit.show(high);
        chartKey = stat + " " + days;

        records.clear();
        for (int i = 0; i < RECORDS.length; i++) {
            Day d = Stats.bestDay(RECORDS[i]);
            if (d != null && (RECORDS[i] != Stat.TIME || d.get(Stat.TIME) >= 60)) records.add(new Line(RECORDS[i].icon, RECORD_NAMES[i], RECORDS[i].unit.show(d.get(RECORDS[i])), when(d.date()), 0));
        }
        worlds.clear();
        List<Map.Entry<String, Long>> all = new ArrayList<>(Stats.worlds(period).entrySet());
        all.removeIf(e -> e.getValue() < 60);
        all.sort(Map.Entry.<String, Long>comparingByValue().reversed());
        for (int i = 0; i < Math.min(WORLDS, all.size()); i++) {
            long n = all.get(i).getValue();
            String name = FroschConfig.get().streamerMode ? "World " + (i + 1) : all.get(i).getKey();
            worlds.add(new Line(Icon.PLACE, name, Unit.TIME.show(n), "", n / (float) all.get(0).getValue()));
        }
        badges.clear();
        for (Group g : Group.values()) for (Goal goal : g.goals) if (goal.level() > 0) badges.add(goal);
        badges.sort((a, b) -> b.level() - a.level());
    }

    /** The chart goes up to at least this number, so that a first small one does not look like a record. */
    private static long lowest(Unit u) {
        return switch (u) {
            case TIME -> 600;
            case WAY -> 100;
            case SPEED -> 100;
            case COUNT -> 5;
        };
    }

    private static String when(LocalDate d) {
        long ago = Stats.date().toEpochDay() - d.toEpochDay();
        return ago == 0 ? "today" : ago == 1 ? "yesterday" : d.format(SHORT);
    }

    private void choose(Stat s, ProgressSettings p) {
        stat = s;
        p.chart = s.name();
        FroschConfig.save();
        known = -1;
    }

    // ---------- the left side ----------

    private int big(int y, int w) {
        int tw = (w - 16) / 3;
        for (int i = 0; i < BIG.length; i++) {
            Stat s = BIG[i];
            int x = x1 + i % 3 * (tw + 8), ty = y + i / 3 * 46;
            float a = Ui.surface(Anim.id("statTile", i), x, ty, x + tw, ty + 38, 8, false);
            boolean shown = s == stat;
            if (shown) Gfx.outline(x, ty, x + tw, ty + 38, 8, Gfx.alpha(Gfx.ACCENT, 0.7f));
            s.icon.draw(x + tw - 14, ty + 13, 11, shown ? Gfx.ACCENT : Gfx.lerpColor(Gfx.DIM, Gfx.MUTED, a));
            Gfx.text(true, 12, Gfx.clip(texts[s.ordinal()], tw - 32, true, 12), x + 9, ty + 7, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(s.title, tw - 14), x + 9, ty + 24, Gfx.MUTED);
            if (period == Period.TODAY) Ui.tip(x, ty, x + tw, ty + 38, hints[i]);
            Ui.hit(x, ty, x + tw, ty + 38, () -> choose(s, FroschConfig.get().progress));
        }
        return y + 92;
    }

    /** One column for every day; the last one is today. */
    private int chart(int y, int w, ProgressSettings p) {
        Ui.card(x1, y, x1 + w, y + CHART);
        int chips = x1 + w - 4;
        for (int n : RANGES) chips -= Gfx.width(n + " days") + 20;
        Gfx.bold(Gfx.clipBold(stat.title, chips - x1 - 16), x1 + 10, y + 11, Gfx.TEXT);
        for (int n : RANGES) {
            chips = Ui.chip(chips, y + 7, n + " days", bars.length == n, () -> {
                p.chartDays = n;
                FroschConfig.save();
                known = -1;
            });
        }
        float left = x1 + 10, right = x1 + w - 10, top = y + 42, base = y + CHART - 19, step = (right - left) / bars.length, bw = step * 0.68f;
        Gfx.rule(left, right, top, Gfx.STROKE_SOFT);
        Gfx.rule(left, right, (top + base) / 2, Gfx.STROKE_SOFT);
        Gfx.small(most, left, top - 9, Gfx.DIM);
        float grown = Anim.fresh("statsChart", chartKey, 0.55f);
        for (int i = 0; i < bars.length; i++) {
            float x = left + i * step, bx = x + (step - bw) / 2, h = (base - top) * bars[i] / high * Anim.out(Anim.clamp(grown * 1.7f - 0.7f * i / bars.length));
            boolean today = i == bars.length - 1, on = Ui.over(x, top - 6, x + step, base + 14);
            if (on) Gfx.round(x, top - 3, x + step, base, 3, 0, Gfx.CARD_HOVER, Gfx.CARD_HOVER);
            int color = today ? Gfx.ACCENT : Gfx.alpha(Gfx.ACCENT, on ? 0.75f : 0.4f);
            if (bars[i] > 0) Gfx.round(bx, base - Math.max(2, h), bx + bw, base, Math.min(2.5f, bw / 2), 0, color, color);
            LocalDate d = Stats.date().minusDays(bars.length - 1 - i);
            if (today) Gfx.smallRight("Today", right, base + 6, Gfx.ACCENT);
            else if ((bars.length - 1 - i) % (bars.length / 7) == 0) Gfx.smallCentered("" + d.getDayOfMonth(), x + step / 2, base + 6, Gfx.DIM);
            if (on) Ui.tooltip(d.format(DAY) + ": " + stat.unit.show(bars[i]));
        }
        Gfx.rule(left, right, base, Gfx.STROKE);
        if (empty) Gfx.smallCentered("Nothing yet. Play a little and it shows up here", (left + right) / 2, (top + base) / 2 - 12, Gfx.MUTED);
        return y + CHART + 6;
    }

    private int records(int y, int w) {
        y = Ui.section(x1, y, w, "Best days");
        if (records.isEmpty()) return Gfx.wrapSmall("Your records and their days will be here.", x1 + 1, y + 2, w - 2, Gfx.DIM) + 6;
        // two columns if there is room
        int cols = w >= 340 ? 2 : 1, cw = (w - (cols - 1) * 16) / cols, rows = (records.size() + cols - 1) / cols;
        for (int i = 0; i < records.size(); i++) {
            Line l = records.get(i);
            int x = x1 + i / rows * (cw + 16), ly = y + i % rows * 15;
            float vw = Gfx.smallBoldWidth(l.value), end = x + cw - 1;
            l.icon.draw(x + 6, ly + 6, 9, Gfx.DIM);
            Gfx.small(Gfx.clipSmall(l.title, cw - 62 - vw), x + 16, ly + 3, Gfx.MUTED);
            Gfx.smallBold(l.value, end - 40 - vw, ly + 3, Gfx.TEXT);
            Gfx.smallRight(l.more, end, ly + 3, Gfx.DIM);
        }
        return y + rows * 15 + 6;
    }

    private int worlds(int y, int w) {
        if (worlds.isEmpty()) return y;
        y = Ui.section(x1, y, w, "Where you play");
        float name = w * 0.36f, value = 52, bar = w - name - value - 12;
        for (int i = 0; i < worlds.size(); i++, y += 15) {
            Line l = worlds.get(i);
            Gfx.small(Gfx.clipSmall(l.title, name - 6), x1 + 1, y + 3, Gfx.MUTED);
            Gfx.pill(x1 + name, y + 3, x1 + name + bar, y + 9, Gfx.TRACK);
            Gfx.pill(x1 + name, y + 3, x1 + name + Math.max(6, bar * Anim.to(Anim.id("statWorld", i), l.part, 6)), y + 9, Gfx.alpha(Gfx.ACCENT, 0.6f));
            Gfx.smallRight(l.value, x1 + w - 1, y + 3, Gfx.TEXT);
        }
        return y + 6;
    }

    // ---------- the right side ----------

    /** All numbers. A click shows one of them in the chart. */
    private int list(int x, int y, int w) {
        for (Area area : Area.values()) {
            y = Ui.section(x, y, w, area.title) - 1;
            for (Stat s : Stat.values()) {
                if (s.area != area) continue;
                if (Ui.visible(y, y + 13)) row(s, x, y, w);
                y += 13;
            }
            y += 4;
        }
        return y;
    }

    private void row(Stat s, int x, int y, int w) {
        boolean shown = s == stat;
        float a = Anim.on(Anim.id("statRow", s.ordinal()), Ui.over(x, y, x + w, y + 13));
        if (a > 0) Gfx.round(x - 3, y, x + w + 1, y + 13, 4, Gfx.alpha(Gfx.CARD_HOVER, a));
        String value = texts[s.ordinal()];
        Gfx.small(Gfx.clipSmall(s.title, w - 10 - Gfx.smallBoldWidth(value)), x + 1, y + 3, shown ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Gfx.smallBold(value, x + w - 2 - Gfx.smallBoldWidth(value), y + 3, Stats.get(period, s) == 0 ? Gfx.DIM : Gfx.TEXT);
        Ui.hit(x, y, x + w, y + 13, () -> choose(s, FroschConfig.get().progress));
    }

    private int settings(int y, int w, ProgressSettings p) {
        y = Ui.section(x1, y, w, "Settings", "Tasks", () -> s.open(Module.TASKS));
        y = Ui.toggle(x1, y, w, "Count what I do", "Only on this computer. The tasks need it too", p.counts, v -> p.counts = v);
        Ui.row("statsReset", x1, y, w);
        Gfx.text("Delete all numbers", x1 + 9, y + 6, Gfx.TEXT);
        Ui.deleteButton(x1 + w - 20, y + 1, "statsReset", "Starts from zero. Your badges stay", () -> {
            Stats.reset();
            known = -1;
        });
        return y + 24;
    }

    // ---------- the card ----------

    /** A picture out of the numbers, made for a screenshot: the player on a lily pad, the name and the best badges. */
    private int picture(int y, ProgressSettings p) {
        float h = Math.min(bottom - y - 34, w() * 0.52f), w = Math.min(w(), h / 0.52f), x = x1 + (w() - w) / 2, pad = h * 0.05f;
        Scene.draw(x, y, x + w, y + h, 12, 1, BuddyCare.day());
        float px = x + w * 0.4f, right = x + w - pad, in = px + pad * 1.2f, room = right - in - pad;
        Gfx.round(px, y + pad, right, y + h - pad, 9, 0xC8000000 | Gfx.WINDOW_TOP & 0xFFFFFF);
        figure(x, y, px, y + h);

        Goal title = Tasks.title();
        String who = p.cardName ? mc().getUser().getName() : title != null ? title.title() : "My numbers";
        float at = y + pad * 2.2f;
        String date = period == Period.TODAY ? Stats.date().format(LONG) : period == Period.WEEK ? "This week" : "All time";
        Gfx.smallRight(date, right - pad, at + 4, Gfx.MUTED);
        // the badge of the title stands in front of the name
        float name = in;
        if (title != null) {
            float one = Badge.fit(28);
            Badge.draw(title, title.level(), in, at - 3, one);
            name += Badge.SIZE * one + 7;
        }
        boolean two = title != null && p.cardName;
        Gfx.text(true, 14, Gfx.clip(who, right - pad - name - Gfx.smallWidth(date) - 8, true, 14), name, two ? at : at + 4, Gfx.TEXT);
        if (two) Gfx.small(title.title(), name, at + 17, Gfx.MUTED);

        // what is left between the name and the badges belongs to the numbers
        float size = Badge.SIZE * Badge.fit(h * 0.14f), low = y + h - pad * 2.2f - size, from = at + 32, step = room / 3, high = (low - from) / 2;
        for (int i = 0; i < BIG.length; i++) {
            float bx = in + i % 3 * step, by = from + i / 3 * high + (high - 24) / 2;
            Gfx.text(true, 12, Gfx.clip(texts[BIG[i].ordinal()], step - 6, true, 12), bx, by, Gfx.TEXT);
            Gfx.small(Gfx.clipSmall(BIG[i].title, step - 6), bx, by + 15, Gfx.MUTED);
        }
        for (int i = 0; i < Math.min(BADGES, badges.size()); i++) Badge.draw(badges.get(i), badges.get(i).level(), in + i * (size + 5), low, size / Badge.SIZE);
        Frog.draw(right - pad - 12, low + size - 10, 1);
        Gfx.smallRight("Frosch Mod", right - pad - 17, low + size - 7, Gfx.DIM);
        Gfx.outline(x, y, x + w, y + h, 12, Gfx.STROKE);

        int below = Math.round(y + h) + 8, half = half();
        Gfx.small(Gfx.clipSmall("Press " + mc().options.keyScreenshot.getTranslatedKeyMessage().getString() + " to take a picture of it", half - 4), x1 + 2, below + 7, Gfx.DIM);
        return Ui.toggle(x2 - half, below, half, "Show my name", "", p.cardName, v -> p.cardName = v);
    }

    private static void figure(float x, float y, float right, float bottom) {
        float cx = (x + right) / 2, h = bottom - y, floor = bottom - h * 0.17f;
        Outfit me = Outfit.mine();
        Portrait.Box box = new Portrait.Box(x + 2, y + 2, right - 2, bottom - 2);
        Scene.pad(cx, floor + 2, h * 0.2f);
        Portrait.turnable(box);
        if (!Portrait.draw(cx, floor, Portrait.under(h * 0.76f, h * 0.56f, me), 0.1f, me, box)) BuddyView.doll(null, cx, floor, h * 0.56f / 32);
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float h = y2 - y1, w = Math.min((x2 - x1) * 0.8f, h * 1.5f), left = (x1 + x2 - w) / 2, base = y2 - h * 0.2f, step = w / 7;
        for (int i = 0; i < 7; i++) {
            float wave = (float) Math.sin(t * 1.3f + i * 1.9f), high = h * (0.2f + 0.045f * i + 0.07f * wave) * (1 + 0.2f * lift), x = left + i * step;
            int color = i == 6 ? Gfx.ACCENT : Gfx.alpha(Gfx.ACCENT, 0.35f + 0.15f * lift);
            Gfx.round(x + step * 0.15f, base - high, x + step * 0.85f, base, Math.min(3, step * 0.3f), 0, color, color);
        }
        Gfx.rule(left, left + w, base, Gfx.STROKE);
    }
}
