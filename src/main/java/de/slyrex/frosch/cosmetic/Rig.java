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
    /** Where the buddy wants to be: next to the shoulder, seen from the neck. */
    private static final float SIDE = 15, UP = 2, FRONT = 1;

    private static final class Part {
        final Brush brush = new Brush();
        Thing thing;
        long painted;
    }

    private final Part[] parts = new Part[Slot.values().length];
    public final Motion motion = new Motion();
    /** Place of the buddy, seen from the neck of its owner. */
    float buddyX = SIDE, buddyY = UP, buddyZ = FRONT;
    /** From far away round things need fewer sides. */
    boolean rough;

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
        double dx = nx - x, dy = ny - y, dz = nz - z;
        x = nx;
        y = ny;
        z = nz;
        float s = sin(newYaw), c = cos(newYaw);
        // to the left and to the front of the body
        double tx = (c * SIDE - s * FRONT) / PIXELS, ty = UP / PIXELS, tz = (s * SIDE + c * FRONT) / PIXELS;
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

    /** Keeps the figure in the menu alive, which never goes anywhere. */
    public void rest() {
        long now = Anim.now();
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

    /** The painted thing. It is painted again when the last time is longer ago than wait nanoseconds. */
    Brush model(Thing thing, float t, long wait) {
        int i = thing.slot().ordinal();
        if (parts[i] == null) parts[i] = new Part();
        Part p = parts[i];
        long now = Anim.now();
        if (p.thing != thing || now - p.painted >= wait) {
            p.thing = thing;
            p.painted = now;
            p.brush.rough = rough;
            paint(thing, p.brush.clear(), t, motion);
        }
        return p.brush;
    }
}
