package de.slyrex.frosch.ui;

import de.slyrex.frosch.cosmetic.Brush;
import de.slyrex.frosch.cosmetic.Ink;
import de.slyrex.frosch.cosmetic.Motion;
import de.slyrex.frosch.cosmetic.Print;
import de.slyrex.frosch.cosmetic.Rig;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;

/** A hat, a mask, a pair of wings, a buddy, an aura, a trail or a kill effect as a small moving model in the menu. */
public final class Model3D {
    private static final int DOLL = 0x3D6B58, SHIRT = 0x2F5546, EYES = 0xB9F5D0;
    /** How many models may still be painted in this frame; the others keep their last picture for a moment. */
    private static int left;
    private static long frame;

    private final Thing thing;
    private final Brush brush = new Brush();
    private final Print print = new Print();
    private final Motion motion = new Motion();
    private long painted, last;
    private float spin, effect;

    public Model3D(Thing thing) {
        this.thing = thing;
        effect = still();
    }

    /** Draws it into a square around a point. hover: 0 to 1, how much the mouse is on it: then it turns around, and a kill effect plays. */
    public void draw(float cx, float cy, float size, float hover) {
        long now = Anim.now();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        if (now != frame) {
            frame = now;
            left = 3;
        }
        if (hover > 0.5f) spin += 70 * dt;
        else spin += (360 * Math.round(spin / 360) - spin) * (1 - (float) Math.exp(-7 * dt));
        effect = hover > 0.5f ? (effect + dt) % (thing.size() + 0.4f) : still();
        boolean moves = hover > 0.01f || Math.abs(spin % 360) > 0.5f;
        if (painted == 0 || moves || now - painted > 33_000_000 && left > 0) {
            if (painted != 0 && !moves) left--;
            painted = now;
            paint(dt);
        }
        put(print, cx, cy, size);
    }

    /** Without a world there is no player to put it on, so it is shown alone. */
    public void big(float cx, float cy, float size, float time) {
        effect = time;
        paint(0.016f);
        put(print, cx, cy, size);
    }

    private void put(Print p, float cx, float cy, float size) {
        // how much of the world fits into the picture
        size *= switch (thing.slot()) {
            case HAT -> 0.036f;
            case FACE -> 0.054f;
            case WINGS -> 0.0175f;
            case BUDDY -> 0.053f;
            case AURA -> 0.0175f;
            case TRAIL -> 0.0195f;
            case KILL -> 0.0098f;
        };
        Gfx.picture(Ink.SHEET);
        for (int i = 0, k = 0; i < p.count; i++, k += 4) Gfx.corner(cx + p.at[k] * size, cy + p.at[k + 1] * size, p.at[k + 2], p.at[k + 3], p.color[i]);
        Gfx.picture(null);
    }

    private void paint(float dt) {
        float t = Anim.time(), sway = 9 * (float) Math.sin(t * 0.9f + thing.id().hashCode() % 7);
        motion.color = Gfx.ACCENT & 0xFFFFFF;
        motion.beats = t * 0.42f;
        brush.clear();
        switch (thing.slot()) {
            case HAT -> {
                doll(true, false);
                Rig.paint(thing, brush, t, motion);
                print.take(brush, 24 + sway + spin, 10, 0, 11, 0);
            }
            case FACE -> {
                doll(true, false);
                Rig.paint(thing, brush, t, motion);
                print.take(brush, 26 + sway + spin, 8, 0, 3.6f, 1);
            }
            case WINGS -> {
                doll(true, true);
                Rig.paint(thing, brush, t, motion);
                print.take(brush, 200 + sway + spin, 8, 0, -3, -2);
            }
            case BUDDY -> {
                Rig.paint(thing, brush, t, motion);
                print.take(brush, 20 + sway + spin, 10, 0, 3.5f, 0);
            }
            case AURA -> {
                doll(true, true);
                brush.push().move(0, -24, 0);
                Rig.paint(thing, brush, t, motion);
                brush.pop();
                print.take(brush, 20 + sway + spin, 16, 0, -7, 0);
            }
            case TRAIL -> {
                Rig.paint(thing, brush, t, motion);
                print.take(brush, 20 + sway + spin, 38, 0, 3, 0);
            }
            case KILL -> {
                if (effect < thing.size()) Rig.paint(thing, brush, effect, motion);
                print.take(brush, 25 + spin, 14, 0, thing.id().equals("firework") ? 84 : 24, 0);
            }
        }
    }

    /** Somebody has to wear it. */
    private void doll(boolean head, boolean body) {
        brush.skin(Brush.GRAIN);
        if (head) {
            brush.box(-4, 0, -4, 8, 8, 8, DOLL);
            brush.box(-3, 3, 4, 2, 2, 0.05f, EYES).box(1, 3, 4, 2, 2, 0.05f, EYES);
        }
        if (body) {
            brush.box(-4, -12, -2, 8, 12, 4, SHIRT).box(-8, -12, -2, 4, 12, 4, DOLL).box(4, -12, -2, 4, 12, 4, DOLL);
            brush.box(-4, -24, -2, 4, 12, 4, DOLL).box(0, -24, -2, 4, 12, 4, DOLL);
        }
    }

    /** The best moment of a kill effect, shown while it does not play. */
    private float still() {
        return thing.size() * switch (thing.id()) {
            case "slash" -> 0.12f;
            case "firework" -> 0.42f;
            case "blades", "grave", "frogs", "gg", "tree", "shark" -> 0.52f;
            case "tnt" -> 0.47f;
            case "glove" -> 0.34f;
            case "kraken" -> 0.25f;
            case "dust", "reaper" -> 0.38f;
            default -> 0.3f;
        };
    }
}
