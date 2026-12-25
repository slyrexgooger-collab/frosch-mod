package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.ui.Anim;

import java.util.Map;
import java.util.WeakHashMap;

/** The show of a set around one player: when it was put on, a friend with the same set, and the picture for those who are far away. */
final class SetGlow {
    private static final Map<Rig, SetGlow> ALL = new WeakHashMap<>();

    private final Brush brush = new Brush();
    private Sets.Family set;
    private boolean big;
    private long since, painted, friend;
    private float fx, fy, fz;

    static SetGlow of(Rig rig) {
        return ALL.computeIfAbsent(rig, r -> new SetGlow());
    }

    /** For the next moment sparks fly to a friend who stands there, in pixels and not turned with the body. */
    void meet(float x, float y, float z) {
        friend = Anim.now() + 300_000_000L;
        fx = x;
        fy = y;
        fz = z;
    }

    /** The show with its middle at the feet. It is painted again when the last time is longer ago than wait nanoseconds. */
    Brush model(Sets.Found f, Rig rig, float t, long wait) {
        long now = Anim.now();
        if (f.set() != set || f.big() != big) {
            set = f.set();
            big = f.big();
            since = now;
            painted = 0;
        }
        if (now - painted < wait) return brush;
        painted = now;
        brush.rough = rig.rough;
        brush.least = rig.least;
        Sets.draw(brush.clear(), t, rig.motion, set, big, (now - since) / 1e9f);
        if (now < friend) Sets.sparks(brush, t, set, fx, fy, fz);
        return brush;
    }
}
