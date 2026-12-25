package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.ui.Anim;

import java.util.HashSet;
import java.util.Set;

import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Remembers how somebody moved: wings beat faster in the air, soft things swing, and the buddy
 * stays a little behind. It also keeps the painted models, so that far players cost less.
 */
public final class Rig {
    /** Model pixels per block; players are drawn a little smaller than their model. */
    static final float PIXELS = 16 / 0.9375f;
    /** Where the buddy wants to be, seen from the neck: to the left, up and to the front, for each of {@link Fit#PLACES}. */
    private static final float[][] PLACES = {{15, 2, 1}, {-15, 2, 1}, {14, -24, 5}, {0, 4, 0}, {0, 8, 0}, {5, 5, -15}};
    static final int GROUND = 2, CIRCLE = 3, HEAD = 4;

    private static final class Part {
        final Brush brush = new Brush();
        Thing thing;
        int style;
        long painted;
    }

    private final Part[] parts = new Part[Slot.values().length];
    public final Motion motion = new Motion();
    /** Place of the buddy, seen from the neck of its owner. */
    float buddyX = 15, buddyY = 2, buddyZ = 1;
    /** One of {@link Fit#PLACES}. */
    int place;
    /** From far away round things need fewer sides, and sides smaller than this are left out. */
    boolean rough;
    float least;

    /** What is shown of somebody: everything; no aura and no trail; or only the hat and the cape. */
    static final int EVERYTHING = 0, SOME = 1, LITTLE = 2;
    int share;
    /** Your own things are not limited. */
    boolean own;
    /** For others: how many blocks they are away, how many are nearer, and where they are in the row when it is sorted. */
    float far, order;
    int rank;
    /** Already counted for this picture. */
    boolean seen;
    /** How big every thing is right now, 0 to 1, and how much that changes in this picture. */
    private final float[] grown = new float[Slot.values().length];
    private float step = 1;

    /** Nanoseconds that may still be used in this picture for painting what others wear. */
    static long left;
    /** So far below zero nobody new is painted either. */
    private static final long LATE = -2_000_000;
    private static final Brush NOTHING = new Brush();

    private long last;
    private double x, y, z;
    /** The buddy in the world, as a distance from its owner in blocks. */
    private double bx, by, bz;
    private float vx, vy, vz, yaw, turning;

    /** Follows the player to a new place. */
    void move(double nx, double ny, double nz, float newYaw, boolean ground, boolean gliding) {
        long now = Anim.now();
        float dt = (now - last) / 1e9f;
        if (dt <= 0) return;
        last = now;
        step = own || dt > 0.5f ? 1 : dt / 0.3f;
        double dx = nx - x, dy = ny - y, dz = nz - z;
        x = nx;
        y = ny;
        z = nz;
        float s = sin(newYaw), c = cos(newYaw);
        float side = PLACES[place][0], up = PLACES[place][1], front = PLACES[place][2];
        if (place == CIRCLE) {
            float a = (now / 1_000_000 % 9000) * 0.04f;
            side = 17 * sin(a);
            front = 17 * cos(a);
            up += 5 * sin(a * 2);
        }
        // to the left and to the front of the body
        double tx = (c * side - s * front) / PIXELS, ty = up / PIXELS, tz = (s * side + c * front) / PIXELS;
        if (dt > 0.5f || dx * dx + dy * dy + dz * dz > 36) {
            // teleported, or not seen for a while
            vx = vy = vz = turning = 0;
            bx = tx;
            by = ty;
            bz = tz;
        } else {
            float k = 1 - (float) Math.exp(-9 * dt);
            vx += ((float) dx / dt - vx) * k;
            vy += ((float) dy / dt - vy) * k;
            vz += ((float) dz / dt - vz) * k;
            float way = newYaw - yaw;
            turning += ((way - 360 * Math.round(way / 360)) / dt - turning) * k;
            k = 1 - (float) Math.exp(-6 * dt);
            bx += (tx - (bx - dx)) * k - dx;
            by += (ty - (by - dy)) * k - dy;
            bz += (tz - (bz - dz)) * k - dz;
            double away = Math.sqrt((bx - tx) * (bx - tx) + (by - ty) * (by - ty) + (bz - tz) * (bz - tz));
            if (away > 1.3) {
                bx = tx + (bx - tx) * 1.3 / away;
                by = ty + (by - ty) * 1.3 / away;
                bz = tz + (bz - tz) * 1.3 / away;
            }
        }
        yaw = newYaw;
        buddyX = (float) (bx * c + bz * s) * PIXELS;
        buddyY = (float) by * PIXELS;
        buddyZ = (float) (bz * c - bx * s) * PIXELS;
        motion.speed = clamp((float) Math.hypot(vx, vz) / 5.6f);
        motion.rise = vy;
        motion.air += ((ground ? 0 : 1) - motion.air) * (1 - (float) Math.exp(-6 * dt));
        motion.beats += dt * (gliding ? 0.55f : 0.32f + 0.25f * motion.speed + 1.5f * motion.air);
        motion.swayX = Math.max(-1, Math.min(1, turning / 420));
        motion.swayZ = Math.max(-1, Math.min(1, (vz * c - vx * s) / 7));
    }

    /** True if nobody has seen this one for a while. */
    boolean old(long now) {
        return now - last > 10_000_000_000L;
    }

    /** The size of a thing, 0 to 1. What comes into the limits or drops out of them grows or shrinks, so nothing ever jumps. */
    float grow(Slot slot, boolean there) {
        int i = slot.ordinal();
        return smooth(grown[i] = clamp(grown[i] + (there ? step : -step)));
    }

    float size(Slot slot) {
        return smooth(grown[slot.ordinal()]);
    }

    /** Keeps the figure in the menu alive, which never goes anywhere. */
    public void rest() {
        long now = Anim.now();
        buddyX = PLACES[place][0];
        buddyY = PLACES[place][1];
        buddyZ = PLACES[place][2];
        motion.beats += Math.min(0.1f, (now - last) / 1e9f) * 0.42f;
        last = now;
    }

    private static final Set<Thing> BROKEN = new HashSet<>();

    /** Others choose what they wear, so a mistake in one of the painters must never end your game: then it is just not there. */
    public static void paint(Thing thing, Brush brush, float t, Motion motion) {
        try {
            thing.painter().paint(brush, t, motion);
        } catch (RuntimeException e) {
            brush.clear();
            if (BROKEN.add(thing)) FroschClient.LOG.warn("Cosmetic {} {}: ", thing.slot(), thing.id(), e);
        }
    }

    /**
     * The painted thing in one of its styles. It is painted again when the last time is longer ago than wait
     * nanoseconds. When a picture has already cost enough, the things of others wait a little longer: this
     * spreads the work, instead of painting a whole crowd in the same picture.
     */
    Brush model(Thing thing, int style, float t, long wait) {
        int i = thing.slot().ordinal();
        if (parts[i] == null) parts[i] = new Part();
        Part p = parts[i];
        long now = Anim.now(), age = now - p.painted;
        boolean other = p.thing != thing || p.style != style;
        if (!other && (age < wait || !own && left <= 0 && age < wait * 3)) return p.brush;
        // when a crowd comes into view it may take some pictures until everybody is dressed
        if (other && !own && left < LATE) return NOTHING;
        p.thing = thing;
        p.style = motion.style = style;
        p.painted = now;
        p.brush.rough = rough;
        p.brush.least = least;
        long from = System.nanoTime();
        paint(thing, p.brush.clear(), t, motion);
        if (!own) left -= System.nanoTime() - from;
        return p.brush;
    }
}
