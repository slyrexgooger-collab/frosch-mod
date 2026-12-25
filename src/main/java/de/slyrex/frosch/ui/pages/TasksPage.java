package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ProgressSettings;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Stats;
import de.slyrex.frosch.feature.Stats.Unit;
import de.slyrex.frosch.feature.Tasks;
import de.slyrex.frosch.feature.Tasks.Goal;
import de.slyrex.frosch.feature.Tasks.Group;
import de.slyrex.frosch.feature.Tasks.Task;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Badge;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** The three tasks of the day and the one of the week, with a lily pad for each of them, and below them the wall of badges. */
public class TasksPage extends Page {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final int POND = 62, TASK = 60, SHELF = 76, WEEK = 3;
    /** The water lily on the pad of a task that is done: a are petals, b their shade and c the middle. */
    private static final String[] LILY = {"...a...", ".a.a.a.", ".aaaaa.", "baacaab", ".bbabb."};
    private static final int PETAL = 0xFFF9C6E2, PETAL_LOW = 0xFFE07DB4;

    /** The badge under the mouse: its middle, top and bottom. */
    private Goal over;
    private float overX, overTop, overBottom;
    /** The pad the frog sits on: above the task the mouse was on last. */
    private int seat;

    /** Texts that change once a second at most, and when they were made. */
    private int known = -1;
    private final String[] progress = new String[4];
    private final float[] parts = new float[4];
    private final String[] counts = new String[Group.values().length];
    private String left = "", days = "", streak = "", steps = "";

    @Override
    public int render(int y) {
        ProgressSettings p = FroschConfig.get().progress;
        if (!p.tasks || !p.counts) return off(y, p);
        if (known != Stats.version()) remember();
        over = null;
        y = tasks(y);
        y = badges(y + 4);
        y = settings(y, p);
        if (over != null) details(over);
        return y;
    }

    private int off(int y, ProgressSettings p) {
        y = Ui.empty(x1, y, w(), Icon.CHECK, "Tasks are switched off. Nothing in the mod needs them");
        Ui.primary(x1 + (w() - 130) / 2, y + 4, 130, 20, "Switch them on", () -> {
            p.tasks = p.counts = true;
            FroschConfig.save();
        });
        return y + 28;
    }

    private void remember() {
        known = Stats.version();
        List<Task> now = Tasks.now();
        for (int i = 0; i < now.size(); i++) {
            progress[i] = now.get(i).progress();
            parts[i] = now.get(i).part();
        }
        boolean all = now.stream().allMatch(t -> t.weekly() || t.done());
        left = (all ? "All done. New ones in " : "New ones in ") + Unit.TIME.show(86_400 - LocalTime.now().toSecondOfDay());
        days = Tasks.daysLeft() == 1 ? "Last day" : Tasks.daysLeft() + " days left";
        int row = Tasks.streak(), most = 0, reached = 0;
        streak = row < 2 ? "" : row + " days in a row";
        for (Group g : Group.values()) {
            int have = 0, full = 0;
            for (Goal goal : g.goals) {
                have += goal.level();
                full += goal.levels().length;
            }
            counts[g.ordinal()] = have + " of " + full;
            reached += have;
            most += full;
        }
        Goal title = Tasks.title();
        steps = (title == null ? "" : "Your title: " + title.title() + "  ·  ") + reached + " of " + most;
    }

    // ---------- today and this week ----------

    private int tasks(int y) {
        List<Task> now = Tasks.now();
        boolean wide = w() >= 380;
        int cols = wide ? 4 : 2, tw = (w() - (cols - 1) * 8) / cols, week = x1 + WEEK * (tw + 8);
        Ui.section(x1, y, w() / 2, "Today");
        Gfx.smallRight(left, wide ? week - 9 : x2 - 1, y + 5, Gfx.DIM);
        if (wide) {
            Ui.section(week, y, tw, "This week");
            Gfx.smallRight(days, x2 - 1, y + 5, Gfx.DIM);
        }
        y += 18;
        if (wide) y = pond(now, y, tw);
        for (int i = 0; i < now.size(); i++) task(now.get(i), i, x1 + i % cols * (tw + 8), y + i / cols * (TASK + 8), tw);
        return y + (now.size() + cols - 1) / cols * (TASK + 8);
    }

    /** A pad for each task: flies wait on it until the task is done, then a flower grows there. */
    private int pond(List<Task> now, int y, int tw) {
        float feet = y + POND - 17, step = tw + 8, first = x1 + tw / 2f, t = Anim.time();
        Scene.draw(x1, y, x2, y + POND, 10, 1, BuddyCare.day());
        Ui.clip(x1, y, x2, y + POND);
        for (int i = 0; i < now.size(); i++) {
            float x = first + i * step;
            Scene.pad(x, feet, Math.min(36, tw * 0.33f));
            boolean done = now.get(i).done();
            lily(x + 20, feet, Anim.to(Anim.id("taskLily", i), done ? 1 : 0, 4));
            if (done) continue;
            for (int k = 0; k < (i == WEEK ? 4 : 2); k++) {
                float a = t * (0.9f + 0.13f * k) + i * 1.7f + k * 2.4f;
                BuddyView.fly(x + 22 * (float) Math.sin(a), feet - 27 + 7 * (float) Math.sin(a * 1.7f), 1.5f);
            }
        }
        // the frog hops from pad to pad
        float at = Anim.to("taskFrog", seat, 7), hop = Math.abs((float) Math.sin(Math.PI * at));
        Frog.draw(first + at * step - 12, feet - 18 - 16 * hop, 2);
        if (!streak.isEmpty()) {
            float w = Gfx.smallWidth(streak) + 25;
            Gfx.pill(x1 + 8, y + 7, x1 + 8 + w, y + 21, 0xB4000000 | Gfx.WINDOW_TOP & 0xFFFFFF);
            Icon.FLAME.draw(x1 + 17, y + 14, 8, Gfx.GOLD);
            Gfx.small(streak, x1 + 25, y + 11, Gfx.TEXT);
        }
        Ui.unclip();
        Gfx.outline(x1, y, x2, y + POND, 10, Gfx.STROKE);
        return y + POND + 6;
    }

    /** A water lily that grows from below. open goes from 0 to 1. */
    private static void lily(float x, float y, float open) {
        for (int r = LILY.length - Math.round(LILY.length * open); r < LILY.length; r++) {
            for (int c = 0; c < LILY[r].length(); c++) {
                char k = LILY[r].charAt(c);
                float px = x + 2 * c - 7, py = y - 2 * (LILY.length - r);
                if (k != '.') Gfx.fill(px, py, px + 2, py + 2, k == 'a' ? PETAL : k == 'b' ? PETAL_LOW : Gfx.GOLD);
            }
        }
    }

    private void task(Task t, int i, int x, int y, int w) {
        boolean done = t.done();
        float a = Ui.surface(Anim.id("task", i), x, y, x + w, y + TASK, 8, false), size = 16 * (1 + 0.15f * a);
        if (Ui.over(x, y, x + w, y + TASK)) seat = i;
        Gfx.item(t.stack(), x + 16 - size / 2, y + 17 - size / 2, size);
        int high = Gfx.wrapSmallHeight(t.title, w - 36);
        Gfx.wrapSmall(t.title, x + 29, y + 18 - high / 2, w - 36, done ? Gfx.MUTED : Gfx.TEXT);
        Ui.progress(x + 8, y + 36, w - 16, Anim.to(Anim.id("taskBar", i), parts[i], 5));
        if (done) {
            Icon.CHECK.draw(x + 12, y + 49, 8, Gfx.ACCENT);
            Gfx.small("Done", x + 19, y + 46, Gfx.ACCENT);
        } else {
            String pay = "" + t.pays();
            float pw = Gfx.smallBoldWidth(pay);
            Gfx.small(Gfx.clipSmall(progress[i], w - 36 - pw), x + 8, y + 46, Gfx.MUTED);
            BuddyView.fly(x + w - 15 - pw, y + 49.5f, 1.3f);
            Gfx.smallBold(pay, x + w - 8 - pw, y + 46, Gfx.TEXT);
        }
        Ui.tip(x, y, x + w, y + TASK, t.about + (t.page == null ? "" : ". A click opens the page for it"));
        if (t.page != null) Ui.hit(x, y, x + w, y + TASK, () -> s.open(t.page));
    }

    // ---------- badges ----------

    private int badges(int y) {
        Ui.section(x1, y, 80, "Badges");
        Gfx.smallRight(steps, x2 - 1, y + 5, Gfx.DIM);
        y += 18;
        int cols = w() >= 380 ? 2 : 1, gw = cols == 2 ? half() : w(), cell = 0, number = 0;
        for (Group g : Group.values()) {
            // the secret ones have a shelf of their own over the whole width
            boolean full = g == Group.SECRET;
            shelf(g, number, full ? x1 : x1 + cell % cols * (gw + 8), y + cell / cols * (SHELF + 8), full ? w() : gw);
            cell += full ? cols : 1;
            number += g.goals.size();
        }
        return y + cell / cols * (SHELF + 8);
    }

    private void shelf(Group g, int number, int x, int y, int w) {
        if (!Ui.visible(y, y + SHELF)) return;
        Ui.card(x, y, x + w, y + SHELF);
        Gfx.smallBold(g.title, x + 9, y + 8, Gfx.TEXT);
        Gfx.smallRight(counts[g.ordinal()], x + w - 9, y + 8, Gfx.DIM);
        float step = (w - 10) / (float) g.goals.size(), px = Badge.fit(Math.min(40, step - 3)), size = Badge.SIZE * px, top = y + 21 + (40 - size) / 2;
        for (int i = 0; i < g.goals.size(); i++) {
            Goal goal = g.goals.get(i);
            float cx = x + 5 + (i + 0.5f) * step, left = cx - size / 2;
            boolean on = Ui.over(cx - step / 2, y + 18, cx + step / 2, y + SHELF - 2);
            int level = goal.level();
            float by = top - Gfx.snap(2 * Anim.on(Anim.id("badge", number + i), on));
            Badge.draw(goal, level, left, by, px);
            // now and then the light runs over the best ones
            if (level == goal.levels().length) Badge.shine(g, left, by, px, (Anim.time() * 0.9f + (number + i) * 0.37f) % 7);
            else if (g != Group.SECRET) bar(Gfx.snap(cx), Gfx.snap(y + SHELF - 10), goal, level);
            if (!on) continue;
            over = goal;
            overX = cx;
            overTop = top;
            overBottom = y + SHELF - 5;
            if (level > 0) Ui.hit(cx - step / 2, y + 18, cx + step / 2, y + SHELF - 2, () -> {
                Tasks.wear(goal);
                known = -1;
            });
        }
    }

    /** How far the next level is, in the color of its metal. */
    private static void bar(float cx, float y, Goal goal, int level) {
        float part = goal.part();
        Gfx.fill(cx - 13, y, cx + 13, y + 2, Gfx.TRACK);
        if (part > 0) Gfx.fill(cx - 13, y, cx - 13 + Math.max(1, 26 * part), y + 2, Badge.color(goal, level + 1));
    }

    /** Everything about the badge under the mouse, in a panel next to it. */
    private void details(Goal g) {
        int level = g.level(), all = g.levels().length;
        boolean secret = g.group() == Group.SECRET, worn = level > 0 && Tasks.title() == g;
        float w = 186, h = 44 + (secret ? 0 : 13 * all + 13) + (level > 0 ? 13 : 0);
        float x = Gfx.snap(Math.max(x1, Math.min(x2 - w, overX - w / 2))), y = overBottom + 4;
        if (y + h > bottom) y = Math.max(top, overTop - h - 5);
        float old = Gfx.fade(Anim.fresh("badgePanel", g, 0.12f));
        Ui.panel(x, y, x + w, y + h, 8);
        float px = Badge.fit(29), tx = x + 45;
        Badge.draw(g, level, x + 9, y + 8, px);
        Gfx.bold(Gfx.clipBold(secret && level == 0 ? "A secret" : g.title(), w - 52), tx, y + 9, Gfx.TEXT);
        Gfx.wrapSmall(secret && level == 0 ? g.hint() : g.about(), tx, Math.round(y) + 22, w - 52, Gfx.MUTED);
        float line = y + 42;
        if (!secret) {
            String have = g.unit().show(g.value().getAsLong());
            float bar = w - 24 - Gfx.smallWidth(have);
            Gfx.pill(x + 9, line + 3, x + 9 + bar, line + 6, Gfx.TRACK);
            if (g.part() > 0) Gfx.pill(x + 9, line + 3, x + 9 + Math.max(3, bar * g.part()), line + 6, Badge.color(g, Math.min(all, level + 1)));
            Gfx.smallRight(have, x + w - 9, line + 1, Gfx.TEXT);
            line += 13;
            for (int i = 1; i <= all; i++, line += 13) {
                boolean there = i <= level;
                Gfx.fill(x + 9, line + 2, x + 14, line + 7, there ? Badge.color(g, i) : Gfx.TRACK);
                Gfx.small(Tasks.LEVELS[i] + ", " + g.unit().show(g.levels()[i - 1]), x + 19, line + 1, there ? Gfx.TEXT : Gfx.MUTED);
                Gfx.smallRight(there ? LocalDate.ofEpochDay(g.reached(i)).format(DATE) : "+" + g.pays(i) + " flies", x + w - 9, line + 1, Gfx.DIM);
            }
        }
        if (level > 0) Gfx.small(worn ? "This is your title. A click takes it off" : "Click to wear it as your title", x + 9, line + 1, worn ? Gfx.ACCENT : Gfx.DIM);
        Gfx.unfade(old);
    }

    private int settings(int y, ProgressSettings p) {
        y = Ui.section(x1, y, w(), "Settings", "Statistics", () -> s.open(Module.STATS));
        int cols = w() >= 440 ? 2 : 1, cw = cols == 2 ? half() : w();
        int end = Ui.toggle(x1, y, cw, "Daily tasks and badges", "Without them you still have everything in the mod. What you have reached stays", p.tasks, v -> p.tasks = v);
        return Ui.toggle(x2 - cw, cols == 2 ? y : end, cw, "Tell me when something is done", "A small notification", p.tells, v -> p.tells = v);
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float h = y2 - y1, cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, big = Badge.fit(h * 0.62f), small = Badge.fit(h * 0.42f), away = h * (0.44f + 0.05f * lift);
        mini(Group.EXPLORER, 1, cx - away, cy + h * 0.07f + h * 0.03f * (float) Math.sin(t * 1.7f), small, -1);
        mini(Group.BUILDER, 2, cx + away, cy + h * 0.07f + h * 0.03f * (float) Math.sin(t * 1.7f + 2), small, -1);
        mini(Group.FROG, 3, cx, cy - h * 0.04f * lift, big, t * 0.9f % (lift > 0.5f ? 1.6f : 4));
    }

    /** The first badge of a group around a point. */
    private static void mini(Group g, int level, float cx, float cy, float px, float shine) {
        float x = cx - Badge.SIZE * px / 2, y = cy - Badge.SIZE * px / 2;
        Badge.draw(g.goals.get(0), level, x, y, px);
        Badge.shine(g, x, y, px, shine);
    }
}
