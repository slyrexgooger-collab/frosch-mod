package de.ringsmp.frosch.art;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.UnaryOperator;

/**
 * Animation effects for the originals: shine that runs over the metal, sparkles, blinking
 * eyes, a heartbeat, fire flicker and rising bubbles. Every effect works on a finished
 * still image, so the still frame stays the main drawing.
 */
final class Fx {
    private Fx() {
    }

    static final int WHITE = 0xFFFFFFFF;

    /** Colors of the given palette letters: an effect only touches pixels with these colors. */
    static IntPredicate colors(Pal pal, String letters) {
        Set<Integer> set = new HashSet<>();
        for (char ch : letters.toCharArray()) if (pal.has(ch)) set.add(pal.get(ch));
        return set::contains;
    }

    /** Builds an animation step by step. Frame 0 is the still image. */
    static final class Seq {
        private final Px base;
        private final List<Px> frames = new ArrayList<>();
        private final List<Integer> order = new ArrayList<>(), ticks = new ArrayList<>();
        private int shut = -1;

        Seq(Px base) {
            this.base = base;
            frames.add(base);
        }

        /** Shows the still image for t ticks. */
        Seq hold(int t) {
            order.add(0);
            ticks.add(t);
            return this;
        }

        Seq add(Px frame, int t) {
            frames.add(frame);
            order.add(frames.size() - 1);
            ticks.add(t);
            return this;
        }

        /** Shows an earlier frame again. */
        Seq again(int index, int t) {
            order.add(index);
            ticks.add(t);
            return this;
        }

        int last() {
            return frames.size() - 1;
        }

        /** A light band runs over the shiny pixels: up the blade (x - y) or across the item (x + y). */
        Seq sweep(IntPredicate shiny, boolean blade) {
            for (Px f : sweepFrames(base, shiny, blade)) add(f, 1);
            return this;
        }

        /** A four-point sparkle pops up at (x, y) and fades. */
        Seq twinkle(int x, int y, int color) {
            Px small = base.copy(), big = base.copy();
            star(small, x, y, color, false);
            star(big, x, y, color, true);
            add(small, 2);
            add(big, 3);
            return again(last() - 1, 2);
        }

        /** Two-row eyes close for a moment (top row becomes the lid, bottom row a dark line). */
        Seq blink(int white, int pupil, int lid, int lash) {
            if (shut < 0) {
                add(shutEyes(base, white, pupil, lid, lash), 3);
                shut = last();
                return this;
            }
            return again(shut, 3);
        }

        /** Lub-dub: the chosen pixels light up twice. */
        Seq heartbeat(IntPredicate which, int glow) {
            Px a = tint(base, which, glow, 0.28f), b = tint(base, which, glow, 0.55f);
            add(a, 2);
            int ia = last();
            add(b, 2);
            int ib = last();
            again(ia, 2).hold(3).again(ia, 2).again(ib, 3);
            return again(ia, 2);
        }

        Px build() {
            if (frames.size() == 1) return base;
            int[] o = new int[order.size()], t = new int[ticks.size()];
            for (int i = 0; i < o.length; i++) {
                o[i] = order.get(i);
                t[i] = ticks.get(i);
            }
            return Px.strip(frames, new Anim(o, t));
        }
    }

    static List<Px> sweepFrames(Px base, IntPredicate shiny, boolean blade) {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int y = 0; y < base.h; y++) {
            for (int x = 0; x < base.w; x++) {
                if (!base.solid(x, y) || !shiny.test(base.get(x, y))) continue;
                int c = blade ? x - y : x + y;
                lo = Math.min(lo, c);
                hi = Math.max(hi, c);
            }
        }
        List<Px> out = new ArrayList<>();
        for (double pos = lo - 1; pos <= hi + 1.01; pos += 1.5) {
            Px f = base.copy();
            for (int y = 0; y < base.h; y++) {
                for (int x = 0; x < base.w; x++) {
                    int col = base.get(x, y);
                    if ((col >>> 24) == 0 || !shiny.test(col)) continue;
                    double k = 1 - Math.abs((blade ? x - y : x + y) - pos) / 1.7;
                    if (k > 0) f.set(x, y, Px.mix(col, WHITE, (float) (0.8 * k)));
                }
            }
            out.add(f);
        }
        return out;
    }

    static void star(Px img, int x, int y, int color, boolean big) {
        img.set(x, y, color);
        if (!big) return;
        int arm = Px.alpha(color, 170);
        img.blend(x - 1, y, arm);
        img.blend(x + 1, y, arm);
        img.blend(x, y - 1, arm);
        img.blend(x, y + 1, arm);
    }

    static Px shutEyes(Px base, int white, int pupil, int lid, int lash) {
        Px f = base.copy();
        for (int y = 0; y < base.h; y++) {
            for (int x = 0; x < base.w; x++) {
                int c = base.get(x, y);
                if (c != white && c != pupil) continue;
                int below = base.get(x, y + 1);
                f.set(x, y, below == white || below == pupil ? lid : lash);
            }
        }
        return f;
    }

    /** The chosen pixels mixed toward a color. */
    static Px tint(Px base, IntPredicate which, int color, float k) {
        Px f = base.copy();
        for (int i = 0; i < f.p.length; i++) {
            int c = f.p[i];
            if ((c >>> 24) != 0 && which.test(c)) f.p[i] = Px.mix(c, color, k);
        }
        return f;
    }

    /**
     * Fire: every pixel on the ramp (dark to bright, index 0 is the outline and stays) moves a
     * step brighter or darker in waves that rise; loops after n frames.
     */
    static Px flicker(Px base, int[] ramp, int n, int ticks) {
        List<Px> frames = new ArrayList<>();
        for (int f = 0; f < n; f++) {
            Px img = base.copy();
            for (int y = 0; y < base.h; y++) {
                for (int x = 0; x < base.w; x++) {
                    int i = indexOf(ramp, base.get(x, y));
                    if (i <= 0) continue;
                    double wave = Math.sin(y * 1.15 + f * 2 * Math.PI / n + Math.sin(x * 1.7) * 1.3)
                            + 0.45 * Math.sin(x * 2.3 - f * 4 * Math.PI / n);
                    int step = wave > 0.75 ? 1 : wave < -0.85 ? -1 : 0;
                    img.set(x, y, ramp[Math.max(1, Math.min(ramp.length - 1, i + step))]);
                }
            }
            frames.add(img);
        }
        return loop(frames, ticks);
    }

    private static int indexOf(int[] ramp, int c) {
        for (int i = 0; i < ramp.length; i++) if (ramp[i] == c) return i;
        return -1;
    }

    /**
     * n frames of bubbles rising through the liquid of a potion; each bubble needs `cycle`
     * frames from the bottom to the top. They are drawn on the bottle (white, partly
     * see-through), so they show on every potion color.
     */
    static List<Px> bubbleFrames(Px bottle, Px liquid, int[] columns, int n, int cycle) {
        List<Px> frames = new ArrayList<>();
        for (int f = 0; f < n; f++) {
            Px img = bottle.copy();
            for (int b = 0; b < columns.length; b++) {
                int x = columns[b], top = -1, bottom = -1;
                for (int y = 0; y < liquid.h; y++) {
                    if (!liquid.solid(x, y)) continue;
                    if (top < 0) top = y;
                    bottom = y;
                }
                if (top < 0 || bottom - top < 3) continue;
                int span = bottom - top - 1;
                int step = Math.floorMod(f + b * cycle / columns.length, cycle);
                int y = bottom - 1 - (int) Math.round(step * span / (double) (cycle - 1));
                int bx = x + ((y / 2) % 2 == 0 ? 0 : (b % 2 == 0 ? 1 : -1));
                if (!liquid.solid(bx, y)) bx = x;
                if (!liquid.solid(bx, y) || bottle.solid(bx, y)) continue;
                img.set(bx, y, step >= cycle - 2 ? 0x70FFFFFF : 0xD0FFFFFF);
            }
            frames.add(img);
        }
        return frames;
    }

    /** The frames in a row, each for the same time. */
    static Px loop(List<Px> frames, int ticks) {
        int[] o = new int[frames.size()], t = new int[frames.size()];
        for (int i = 0; i < o.length; i++) {
            o[i] = i;
            t[i] = ticks;
        }
        return Px.strip(frames, new Anim(o, t));
    }

    /** Runs a drawing step on every frame and keeps the timing (for menu pictures). */
    static Px perFrame(Px img, UnaryOperator<Px> op) {
        if (img.anim == null) return op.apply(img);
        List<Px> frames = new ArrayList<>();
        for (int i = 0; i < img.frames(); i++) frames.add(op.apply(img.frame(i)));
        return Px.strip(frames, img.anim);
    }
}
