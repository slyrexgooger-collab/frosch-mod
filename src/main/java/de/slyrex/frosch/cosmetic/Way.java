package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Walks along a trail with a brush and paints something there again and again. The places are counted from where the walk
 * began, so everything stays where it is while the player runs on. A trail has a limited length: who is very fast leaves
 * no longer trail behind, it only vanishes earlier. So it never costs more than planned.
 */
final class Way {
    /** p: 0 when it was just walked on, 1 when it is over. */
    interface Spot {
        void paint(int n, float p);
    }

    /** Somewhere on the way: where, in which direction it goes on, how much of its life is over, or that there is nothing. */
    private static final class Place {
        float x, y, z, turn, p;
        boolean gone;
    }

    final Brush b;
    final float life;
    private final Trail w;
    private final float most;
    /** The place where the brush is; for a tile that is where it begins, and next is where it ends. */
    private Place here = new Place(), next = new Place();
    /** How much of the tile has been walked already. */
    private float done;
    private int i;

    /** most: how many blocks long the trail can get. */
    Way(Brush b, float t, Motion m, float life, float most) {
        this.b = b;
        this.life = life;
        // from far away the old end is not worth its price
        this.most = b.rough ? most * 0.5f : most;
        if (m.trail != null) {
            w = m.trail;
            return;
        }
        // in the small pictures of the menu a frog shows how it is done
        w = Trail.circle(t, life);
        int e = w.count - 1;
        b.push().move(w.x[e], hill(fract(t * 2.2f)) * 4, w.z[e]).turnY(w.turn[e]).size(0.62f);
        Props.frog(b, t, 3, 0);
        b.pop();
    }

    /** Where somebody was after so many blocks. Has to be asked with growing distances. */
    private void find(Place o, float d, boolean ground) {
        int last = w.count - 1;
        while (i < last && w.at[i] < d) i++;
        float k = w.at[i] > w.at[i - 1] ? part(d, w.at[i - 1], w.at[i]) : 1;
        o.x = lerp(w.x[i - 1], w.x[i], k);
        o.y = ground ? lerp(w.floor[i - 1], w.floor[i], k) : lerp(w.y[i - 1], w.y[i], k);
        o.z = lerp(w.z[i - 1], w.z[i], k);
        o.turn = w.turn[i - 1] + Trail.near(w.turn[i] - w.turn[i - 1]) * k;
        // who stands still has left the last place long ago, even if it is only a hair's breadth away
        float age = Math.max(lerp(w.age[i - 1], w.age[i], k), w.age[i - 1] - 0.15f);
        o.p = Math.max(age / life, (w.at[last] - d) / most);
        if (ground) {
            // below a jump things come out when the player has landed; then they have to hurry
            float known = lerp(w.known[i - 1], w.known[i], k) / life;
            if (known < o.p) o.p = o.p < 1 ? known / (known + 1 - o.p) : 1;
        }
        // the ground is not known everywhere
        o.gone = o.p >= 1 || Float.isNaN(o.y);
    }

    /**
     * The number of the first place that is not over yet. Never the point where the walk began: who only stands there leaves
     * nothing. And never below 0, because the painters pick colors with these numbers.
     */
    private int first(float gap) {
        return Math.max(0, (int) Math.floor(Math.max(w.at[0], w.at[w.count - 1] - most) / gap) + 1);
    }

    /** Paints something at regular distances (in blocks); the brush stands there and looks to where they went. ground: not in the air. */
    void every(float gap, boolean ground, Spot spot) {
        if (w.count < 2) return;
        i = 1;
        for (int n = first(gap); n * gap <= w.at[w.count - 1]; n++) {
            find(here, n * gap, ground);
            if (here.gone) continue;
            b.push().move(here.x, here.y, here.z).turnY(here.turn);
            spot.paint(n, here.p);
            b.pop();
        }
    }

    /** Paints one thing that follows the player at this distance, in blocks. It is not there while the trail is too short. */
    void behind(float blocks, boolean ground, Spot spot) {
        if (w.count < 2 || w.at[w.count - 1] - blocks < w.at[0]) return;
        i = 1;
        find(here, w.at[w.count - 1] - blocks, ground);
        if (here.gone) return;
        b.push().move(here.x, here.y, here.z).turnY(here.turn);
        spot.paint(0, here.p);
        b.pop();
    }

    /** Goes along the way in pieces without gaps between them, for {@link #tile} and {@link #strip}. The brush stays where the player is. */
    void tiles(float gap, boolean ground, Spot spot) {
        if (w.count < 2) return;
        i = 1;
        float end = w.at[w.count - 1];
        int n = first(gap);
        find(here, n * gap, ground);
        for (; n * gap < end; n++) {
            find(next, (n + 1) * gap, ground);
            done = Math.min(1, end / gap - n);
            if (!here.gone && !next.gone) spot.paint(n, here.p);
            Place old = here;
            here = next;
            next = old;
        }
    }

    /** A flat piece of the tile from left to right, up pixels above the way. from and to: which part of its length, 0 is the older end. */
    void tile(float left, float right, float from, float to, float up, int color) {
        strip(left, up, right, up, from, to, color, color);
    }

    /** A piece of the tile between two lines along the way, each with its place to the side, its height and its color. */
    void strip(float side0, float up0, float side1, float up1, float from, float to, int color0, int color1) {
        from /= done;
        to = Math.min(1, to / done);
        if (from >= to) return;
        float sa = cos(here.turn), ca = -sin(here.turn), sb = cos(next.turn), cb = -sin(next.turn);
        float xa = lerp(here.x, next.x, from), ya = lerp(here.y, next.y, from), za = lerp(here.z, next.z, from), xb = lerp(here.x, next.x, to), yb = lerp(here.y, next.y, to), zb = lerp(here.z, next.z, to);
        float s0 = lerp(sa, sb, from), c0 = lerp(ca, cb, from), s1 = lerp(sa, sb, to), c1 = lerp(ca, cb, to);
        b.quad(xa + s0 * side0, ya + up0, za + c0 * side0, color0, xb + s1 * side0, yb + up0, zb + c1 * side0, color0,
                xb + s1 * side1, yb + up1, zb + c1 * side1, color1, xa + s0 * side1, ya + up1, za + c0 * side1, color1);
    }

    /** Pops up in a moment, stays, and shrinks at the end. */
    float stay(float p) {
        return back(p * life * 4) * (1 - smooth(part(p, 0.72f, 1)));
    }

    /** 1 for the left, -1 for the right, in turn. */
    static int side(int n) {
        return (n & 1) == 0 ? 1 : -1;
    }

    /** How far the ragged edge of a path reaches out on one side (0 or 1) of tile n, in whole pixels. grown: 0 to 1. */
    static float edge(int n, int side, float least, float most, float grown) {
        return Math.round(rnd(n * 2 + side, least, most) * grown);
    }

    /** How steep the way goes up at the place that was painted last, in degrees. */
    float slope() {
        float flat = (float) Math.hypot(w.x[i] - w.x[i - 1], w.z[i] - w.z[i - 1]);
        return flat < 0.2f ? 0 : (float) Math.toDegrees(Math.atan2(w.y[i] - w.y[i - 1], flat));
    }

    /** How far the player has to turn from the direction of the way to be seen from here, in degrees. */
    float toPlayer() {
        return (float) Math.toDegrees(Math.atan2(-here.x, -here.z)) - here.turn;
    }
}
