package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PerformanceSettings;
import de.slyrex.frosch.feature.Performance;
import de.slyrex.frosch.feature.Performance.Limits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;

import java.util.Locale;

/** What the mod costs, and how much it may cost. */
public class PerformancePage extends Page {
    /** In the chart from the bottom to the top. */
    private static final int[] KINDS = {Performance.OTHERS, Performance.YOURS, Performance.HUD, Performance.SKY};
    /** The players in the small picture stand in rows: how many, how big, and where their feet are. */
    private static final int[] ROWS = {4, 7, 9, 12};
    private static final float[] BIG = {2.2f, 1.55f, 1.15f, 0.85f}, FEET = {0.93f, 0.68f, 0.51f, 0.4f};

    @Override
    public int render(int y) {
        PerformanceSettings p = FroschConfig.get().performance;
        y = Ui.tabs("performance", x1, y, w(), Performance.MODES, Math.clamp(p.mode, 0, 3), i -> {
            // your own limits start with what you see right now
            if (i == Performance.OWN && p.mode != i) own(Performance.limits());
            p.mode = i;
            FroschConfig.save();
        }) + 4;
        int half = half();
        return Math.max(switches(cost(y, half), half), limits(x1 + half + 8, y, half));
    }

    // ---------- what it costs ----------

    private int cost(int y, int w) {
        int h = 164, x = x1 + 10, right = x1 + w - 10, chart = y + 42, low = y + 96;
        Ui.card(x1, y, x1 + w, y + h);
        boolean known = Performance.known() > 0;
        float all = 0;
        for (int kind : KINDS) all += Performance.cost(kind);
        String sum = known ? ms(all) : "0 ms";
        Gfx.text(true, 18, sum, x, y + 9, Gfx.TEXT);
        float after = x + Gfx.measure(true, 18, sum) + 8;
        Gfx.small("for each picture", after, y + 11, Gfx.MUTED);
        if (known) {
            float part = all * Performance.fps() / 10;
            Gfx.small(Gfx.clipSmall((part < 1 ? "Less than 1" : Math.round(part)) + " % of the time at " + Performance.fps() + " FPS", right - after), after, y + 21, Gfx.DIM);
        }
        chart(x, chart, right, low, known);
        int row = low + 8;
        for (int i = 0; i <= KINDS.length; i++) {
            int kind = i < KINDS.length ? KINDS[i] : Performance.MENU;
            if (i < KINDS.length) Gfx.round(x, row + 1, x + 5, row + 6, 1.5f, color(kind));
            else Gfx.outline(x, row + 1, x + 5, row + 6, 1.5f, Gfx.DIM);
            Gfx.small(name(kind), x + 11, row, Gfx.MUTED);
            Gfx.smallRight(known || kind == Performance.MENU ? ms(Performance.cost(kind)) : "-", right, row, Gfx.TEXT);
            Ui.tip(x, row - 2, right, row + 9, about(kind));
            row += 11;
        }
        return y + h + 8;
    }

    /** The last minute, a bar for every second. The newest one comes in from the right. */
    private void chart(int x, int y, int right, int low, boolean known) {
        Gfx.round(x, y, right, low, 4, Gfx.WELL);
        if (!known) {
            Gfx.smallCentered("Join a world to see what the mod costs", (x + right) / 2f, (y + low) / 2f - 3, Gfx.DIM);
            return;
        }
        float top = 0.1f;
        for (int i = 0; i < Performance.SECONDS; i++) top = Math.max(top, total(i));
        top = Anim.to("performanceTop", top * 1.2f, 5);
        float wide = (right - x) / (float) Performance.SECONDS, slide = Performance.second();
        Ui.clip(x, y, right, low);
        for (int i = 0; i < Performance.known(); i++) {
            float bar = right - (i + slide) * wide, from = low;
            for (int kind : KINDS) {
                float high = Performance.past(kind, i) / top * (low - y);
                if (high < 0.1f) continue;
                Gfx.fill(bar, from - high, bar + wide - 0.5f, from, color(kind));
                from -= high;
            }
        }
        Ui.unclip();
        Gfx.fill(x, y + (low - y) / 2f, right, y + (low - y) / 2f + 0.5f, Gfx.STROKE_SOFT);
        Gfx.small(ms(top / 2), x + 4, y + (low - y) / 2f - 8, Gfx.DIM);
        if (!Ui.over(x, y, right, low)) return;
        int ago = Math.clamp((int) ((right - Ui.mouseX) / wide - slide + 1), 0, Performance.known() - 1);
        Ui.tooltip(ms(total(ago)) + (ago == 0 ? " right now" : ago == 1 ? " a second ago" : " " + ago + " seconds ago"));
    }

    private static float total(int secondsAgo) {
        float sum = 0;
        for (int kind : KINDS) sum += Performance.past(kind, secondsAgo);
        return sum;
    }

    private static int color(int kind) {
        return switch (kind) {
            case Performance.OTHERS -> Gfx.ACCENT;
            case Performance.YOURS -> 0xFF000000 | Gfx.mix(Gfx.ACCENT & 0xFFFFFF, Gfx.TEXT & 0xFFFFFF, 0.65f);
            case Performance.HUD -> Gfx.MUTED;
            default -> Gfx.DIM;
        };
    }

    private static String name(int kind) {
        return switch (kind) {
            case Performance.OTHERS -> Performance.around() == 0 ? "Cosmetics of others" : Performance.around() == 1 ? "Cosmetics of 1 other player" : "Cosmetics of " + Performance.around() + " other players";
            case Performance.YOURS -> "Your cosmetics";
            case Performance.HUD -> "HUD";
            case Performance.SKY -> "Painted sky";
            default -> "This menu, only while it is open";
        };
    }

    private static String about(int kind) {
        return switch (kind) {
            case Performance.HUD -> "Measured while you play, the menu hides the HUD";
            case Performance.OTHERS, Performance.YOURS -> "Painting and handing over to the game. The work of the graphics card cannot be measured here.";
            default -> "Measured in the last second";
        };
    }

    private static String ms(float v) {
        return String.format(Locale.ROOT, v < 0.0995f ? "%.3f ms" : "%.2f ms", v);
    }

    // ---------- what is shown ----------

    private int limits(int x, int y, int w) {
        Limits l = Performance.limits();
        crowd(x, y, x + w, y + 84, l);
        y = Gfx.wrapSmall(sentence(l), x + 2, y + 91, w - 4, Gfx.MUTED) + 5;
        y = Ui.slider(x, y, w, "Players with everything", l.everything(), 0, 40, 1, "", v -> own(new Limits(v, l.some(), l.distance(), l.rate())));
        y = Ui.slider(x, y, w, "More without aura and trail", l.some(), 0, 60, 2, "", v -> own(new Limits(l.everything(), v, l.distance(), l.rate())));
        y = Ui.slider(x, y, w, "Up to", l.distance(), 16, 96, 8, " blocks", v -> own(new Limits(l.everything(), l.some(), v, l.rate())));
        y = Ui.slider(x, y, w, "Movements in a second", l.rate(), 15, 90, 5, "", v -> own(new Limits(l.everything(), l.some(), l.distance(), v)));
        return y;
    }

    /** Whoever moves a limit makes all of them their own. */
    private static void own(Limits l) {
        PerformanceSettings p = FroschConfig.get().performance;
        p.mode = Performance.OWN;
        p.everything = l.everything();
        p.some = l.some();
        p.distance = l.distance();
        p.rate = l.rate();
        FroschConfig.save();
    }

    private static String sentence(Limits l) {
        return switch (Math.clamp(FroschConfig.get().performance.mode, 0, 3)) {
            case Performance.BEAUTIFUL -> "Everybody around you shows everything, also in a big crowd.";
            case Performance.FAST -> "Only the " + l.everything() + " nearest players show everything. Good for fights and for slow computers.";
            case Performance.OWN -> "Your own limits. Players further away always have fewer details, you cannot see them there.";
            default -> Performance.step() == 0 ? "The game runs well, so nothing is reduced. When it gets slow because of the cosmetics, less is shown until it is fast again."
                    : "The game is slow right now, so less is shown. This is step " + Performance.step() + " of " + Performance.lastStep() + ".";
        };
    }

    /** A crowd as the limits show it: the nearest ones with everything, the next ones with less, the others only with a hat and a cape. */
    private static void crowd(float x1, float y1, float x2, float y2, Limits l) {
        Gfx.round(x1, y1, x2, y2, 10, Gfx.WELL);
        Ui.clip(x1, y1, x2, y2);
        float t = Anim.time();
        int last = 0;
        for (int n : ROWS) last += n;
        // the ones in front cover the ones behind them
        for (int row = ROWS.length - 1, i = last - 1; row >= 0; row--) {
            float gap = (x2 - x1) / (ROWS[row] + 0.6f), feet = y1 + (y2 - y1) * FEET[row];
            for (int k = ROWS[row] - 1; k >= 0; k--, i--) {
                float all = Anim.to(Anim.id("crowdAll", i), i < l.everything() ? 1 : 0, 9), some = Anim.to(Anim.id("crowdSome", i), i < l.everything() + l.some() ? 1 : 0, 9);
                figure(x1 + gap * (k + 0.8f + (row % 2 == 0 ? 0 : 0.12f)), feet, BIG[row], all, some, t + i * 1.7f);
            }
        }
        Ui.unclip();
        Gfx.outline(x1, y1, x2, y2, 10, Gfx.STROKE);
    }

    /** A player, 16 pixels high. all: aura; some: wings and buddy; the hat and the cape are always there. */
    private static void figure(float x, float feet, float s, float all, float some, float t) {
        int back = 0xFF000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF, skin = tone(Gfx.TEXT, back, 0.3f), legs = tone(Gfx.MUTED, back, 0.55f);
        int shirt = tone(Gfx.mix(Gfx.DIM & 0xFFFFFF, Gfx.ACCENT & 0xFFFFFF, 0.35f * some + 0.65f * all), back, 0.15f);
        float bob = 0.35f * s * (float) Math.sin(t * 2.2f), top = feet - 16 * s + bob;
        if (all > 0.01f) {
            Gfx.glow(x, feet, 10 * s * all, 3.4f * s * all, Gfx.alpha(Gfx.ACCENT, 0.75f * all));
            for (int k = 0; k < 3; k++) {
                float a = t * 1.4f + k * 2.094f, px = x + 6.4f * s * (float) Math.cos(a) * all, py = feet - (4 + 3 * (float) Math.sin(a * 1.3f)) * s;
                Gfx.fill(px - s / 2, py - s / 2, px + s / 2, py + s / 2, Gfx.alpha(Gfx.ACCENT, all));
            }
        }
        if (some > 0.01f) {
            float beat = (3.6f + 0.7f * (float) Math.sin(t * 3)) * s * some;
            int wing = tone(Gfx.mix(Gfx.TEXT & 0xFFFFFF, Gfx.ACCENT & 0xFFFFFF, 0.35f), back, 0.2f);
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {
                float from = x + side * (2 * s + k * beat / 3), to = from + side * beat / 3;
                Gfx.fill(Math.min(from, to), top + (3.4f - k) * s, Math.max(from, to), top + (9 - 1.6f * k) * s, wing);
            }
        }
        Gfx.fill(x - 2 * s, feet - 6 * s, x + 2 * s, feet, legs);
        Gfx.fill(x - 2 * s, top + 4 * s, x + 2 * s, feet - 5.6f * s, shirt);
        Gfx.fill(x - 4 * s, top + 4 * s, x - 2 * s, top + 9 * s, shirt);
        Gfx.fill(x + 2 * s, top + 4 * s, x + 4 * s, top + 9 * s, shirt);
        Gfx.fill(x - 2 * s, top, x + 2 * s, top + 4 * s, skin);
        Gfx.fill(x - 1.3f * s, top + 1.8f * s, x - 0.5f * s, top + 2.6f * s, back);
        Gfx.fill(x + 0.5f * s, top + 1.8f * s, x + 1.3f * s, top + 2.6f * s, back);
        int hat = tone(Gfx.ACCENT, back, 0.12f);
        Gfx.fill(x - 2.8f * s, top - 0.6f * s, x + 2.8f * s, top + 0.4f * s, hat);
        Gfx.fill(x - 1.7f * s, top - 2.8f * s, x + 1.7f * s, top - 0.6f * s, hat);
        if (some > 0.01f) {
            float bx = x - 6.4f * s, by = top + (3.5f + 0.8f * (float) Math.sin(t * 1.9f)) * s, r = 1.3f * s * some;
            Gfx.fill(bx - r, by - r, bx + r, by + r, tone(Gfx.TEXT, back, 0.12f));
        }
    }

    /** A solid color that is a little closer to the background. */
    private static int tone(int color, int back, float t) {
        return 0xFF000000 | Gfx.mix(color & 0xFFFFFF, back & 0xFFFFFF, t);
    }

    private int switches(int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x1, y, w, "Other players");
        y = Ui.toggle(x1, y, w, "Their cosmetics", "Everything others with the mod wear, also capes", c.seeLooks, v -> c.seeLooks = v);
        y = Ui.toggle(x1, y, w, "Their buddies", c.performance.buddies, v -> c.performance.buddies = v);
        y = Ui.toggle(x1, y, w, "Their auras, trails and finishers", c.seeEffects, v -> c.seeEffects = v);
        y = Ui.section(x1, y, w, "Fights");
        return Ui.toggle(x1, y, w, "No auras and trails in a fight", "Yours and those of others are gone until eight seconds after the last hit between players", c.performance.calmFights, v -> c.performance.calmFights = v);
    }

    /** The small moving picture on the card of this page: a chart that calms down when the mouse is on it. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        int n = 11;
        float w = Math.min(x2 - x1 - 16, 90), h = (y2 - y1) * 0.62f, left = (x1 + x2 - w) / 2, low = (y1 + y2 + h) / 2, wide = w / n, slide = t * 1.1f;
        int first = (int) Math.floor(slide);
        for (int i = 0; i < n; i++) {
            int k = first + i;
            float bar = 0.5f + 0.3f * (float) Math.sin(k * 1.9f) + 0.2f * (float) Math.sin(k * 0.7f + 1), x = left + (i + 1 - (slide - first)) * wide;
            float high = h * Anim.lerp(bar, 0.14f + 0.1f * bar, lift), edge = Anim.clamp(Math.min((x - left) / wide, (left + w - x) / wide + 1));
            Gfx.round(x - wide + 1, low - high, x - 1, low, 1.5f, Gfx.alpha(i >= n - 3 ? Gfx.ACCENT : Gfx.MUTED, (i >= n - 3 ? 1 : 0.45f) * edge));
        }
    }
}
