package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Wings.*;

/** Wings that are built out of parts: swords, bones, machines, crystals, lightning and copper. */
final class Frames {
    private static final Joint FLOATING = new Joint(1.2f, -3.8f, 22, 20, 6, 8), HAND = new Joint(1.1f, -3.6f, 26, 28, 10, 9), HEAVY = new Joint(2.2f, -3.6f, 24, 18, 5, 7);

    private Frames() {
    }

    // ---------- swords ----------

    static void blades(Brush b, float t, Motion m) {
        boolean laser = m.style == 5, light = laser || m.style == 0;
        int[] c = m.palette(new int[]{mix(m.color, 0xFFFFFF, 0.75f), mix(m.color, 0xFFFFFF, 0.3f), m.color, shade(m.color, 0.5f), shade(m.color, 0.3f)},
                new int[]{0xF8FBFF, 0xC8D0DC, 0x8A94A6, 0x5A6274, 0x6A4A2C}, new int[]{0xFFF6B0, 0xFFD64A, 0xE0A020, 0x8C5E14, 0x7A2A2A}, new int[]{0xDCFFFA, 0x5CE8DC, 0x2A9C98, 0x1C5E66, 0x5A4028},
                new int[]{0x857C88, 0x4A444C, 0x2E2A30, 0xC89A3C, 0x3A2A24}, new int[]{0xFFFFFF, 0xFF4A5E, 0xFF2A44, 0x5A6274, 0x1C1E26});
        pair(b, t, m, FLOATING, (side, bend) -> {
            for (int i = 0; i < 5; i++) {
                float far = 2.4f + 0.6f * wave(t + i * 0.19f, 0.45f) + 2.6f * m.air;
                b.push().turnZ(66 - i * 27).turnY(bend * (0.6f + 0.2f * i)).move(far, 0, -0.3f * i);
                sword(b, 14.5f - Math.abs(i - 1) * 1.5f, c, light, laser, fract(t * 0.4f - i * 0.11f) * 4);
                b.pop();
            }
        });
        // the plate they float around
        b.skin(METAL).cube(0, -4.4f, -2.8f, 3.8f, 3.8f, 1, c[3]);
        b.push().move(0, -4.4f, -3.3f).turnZ(45).skin(SMOOTH).bright(true).cube(0, 0, 0, 1.7f, 1.7f, 0.8f, mix(c[2], c[0], 0.5f + 0.5f * wave(t, 0.6f))).bright(false).pop();
        if (light) halo(b, 0, -4.4f, -3.9f, 14, c[2], 0.6f);
        b.skin(GRAIN);
    }

    /**
     * A sword along x with steps at its tip, like the ones out of the game.
     *
     * @param c     light, blade, middle line, guard, grip
     * @param light the blade shines
     * @param laser a tube of light instead of a blade
     * @param shine from 0 to 1 a light runs along the blade
     */
    private static void sword(Brush b, float len, int[] c, boolean light, boolean laser, float shine) {
        b.skin(METAL).bright(light && !laser).box(3.1f, -2, -0.6f, 1, 4, 1.2f, c[3]);
        if (!b.rough) b.box(-0.2f, -0.5f, -0.45f, 3.4f, 1, 0.9f, c[4]);
        b.bright(light).skin(light ? SMOOTH : METAL);
        if (laser) b.box(4.1f, -0.45f, -0.35f, len + 0.6f, 0.9f, 0.7f, c[0]).box(4.1f, -1, -0.7f, len + 1, 2, 1.4f, alpha(c[1], 0.45f));
        else b.box(4.1f, -1.1f, -0.3f, len, 2.2f, 0.6f, c[1]);
        if (!laser && !b.rough) {
            line(b, 4.1f, -0.4f, len - 0.8f, 0.8f, 0.33f, c[2]);
            b.box(4.1f + len, -0.65f, -0.28f, 1.2f, 1.3f, 0.56f, c[1]).box(5.3f + len, -0.3f, -0.25f, 0.9f, 0.6f, 0.5f, c[0]);
        }
        if (shine < 1 && !b.rough) b.bright(true).skin(SMOOTH).box(4.1f + shine * (len - 1.5f), -1.15f, -0.5f, 1.4f, 2.3f, 1, c[0]);
        b.bright(false);
    }

    /** A flat rectangle on both sides of something thin; z is half of its thickness. */
    private static void line(Brush b, float x, float y, float w, float h, float z, int color) {
        Props.patch(b, x, y, z, w, h, color);
        b.push().move(x + w, y, -z).turnY(180);
        Props.patch(b, 0, 0, 0, w, h, color);
        b.pop();
    }

    // ---------- bones ----------

    /** The fingers of the bone wing, counted from the wrist: the joint in the middle and the tip. The last one is the body. */
    private static final float[][] FINGERS = {{10, -2.2f, 14.6f, -8.2f}, {6.8f, -7, 9, -15}, {2.2f, -8.8f, 2, -17.6f}, {-2.8f, -7.6f, -5.2f, -15.6f}, {-9, -5, -9.4f, -9}};

    static void bones(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0xFFFBF0, 0xE9E0C9, 0xB9AD8F, 0x4A4450}, new int[]{0x6A6672, 0x46424E, 0x2A2630, 0x9C9CB8}, new int[]{0xFFF4B0, 0xFFD75A, 0xD09420, 0x6A4414}, new int[]{0xF6ECDA, 0xD8C8AE, 0xA04A40, 0x7A1418},
                new int[]{0xF0FBFF, 0xC4DCE2, 0x86A4B0, 0x24506A}, new int[]{0xF8F8F8, 0xD8DCE0, 0x9AA2AC, shade(m.color, 0.5f)});
        int glow = m.pick(0x4FF0C8, 0xA05CFF, 0xFFF0A0, 0xFF3A3A, 0x3AD8FF, m.color);
        pair(b, t, m, HAND, (side, bend) -> {
            b.skin(GRAIN);
            bone(b, 7.2f, 6.2f, 1.4f, c);
            b.push().move(7.8f, 6.7f, 0).turnY(bend);
            bone(b, 7.8f, 1.6f, 1.25f, c);
            if (!b.rough) claw(b, 0, 0.6f, -18, 1.1f, 3, c[3]);
            b.push().move(8.6f, 1.7f, 0).turnY(bend);
            for (int i = 0; i < 4; i++) finger(b, t, i, c, glow);
            b.pop().pop();
        });
        // the spine
        b.skin(GRAIN);
        for (int i = 0; i < 4; i++) {
            float y = -1.5f - i * 2.1f;
            b.cube(0, y, -2.95f, 1.8f, 1.5f, 1.3f, c[i % 2]);
            if (!b.rough) b.cube(0, y + 0.2f, -2.75f, 5 - i * 0.5f, 0.6f, 0.7f, c[2]);
        }
        // souls rise from the joints
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 2 : 6); i++) {
            float p = fract(t * rnd(i, 0.25f, 0.45f) + rnd(i + 7)), x = (4 + 14 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1), old = b.fade(1 - p);
            b.cube(x + 0.8f * wave(t + i, 0.5f), 1 - 6 * rnd(i + 9) + p * 8, -4 - Math.abs(x) * 0.45f, 1 - 0.5f * p, mix(glow, 0xFFFFFF, 0.5f * (1 - p)));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** A bone from here to a point: a thin shaft with a knob at both ends. */
    private static void bone(Brush b, float x, float y, float w, int[] c) {
        float len = (float) Math.sqrt(x * x + y * y);
        b.push().turnZ((float) Math.toDegrees(Math.atan2(y, x))).box(0, -w / 2, -w / 2, len, w, w, c[1]);
        if (!b.rough) for (int i = 0; i < 2; i++) b.cube(i == 0 ? 0.3f : len - 0.3f, 0, 0, 1.1f * w, 2 * w, 1.3f * w, c[0]);
        b.pop();
    }

    private static void finger(Brush b, float t, int i, int[] c, int glow) {
        float[] q = FINGERS[i], n = FINGERS[i + 1];
        b.bar(0, 0, 0, q[0], q[1], 0, 0.95f, c[1]);
        b.bar(q[0], q[1], 0, q[2], q[3], 0, 0.7f, c[1]);
        if (!b.rough) {
            b.cube(q[0], q[1], 0, 1.6f, c[0]);
            claw(b, q[2], q[3], (float) Math.toDegrees(Math.atan2(q[3] - q[1], q[2] - q[0])) - 90, 0.95f, 2.2f, c[3]);
        }
        // torn skin of light up to the next one
        int in = alpha(glow, 0.34f + 0.1f * wave(t + i * 0.2f, 0.5f)), out = alpha(glow, 0.02f);
        b.bright(true).light(true);
        b.quad(0, 0, 0, in, q[0], q[1], 0, in, q[0] * 0.6f + n[0] * 0.4f, (q[1] + n[1]) * 0.55f, 0, out, n[0], n[1], 0, in);
        b.quad(q[0], q[1], 0, in, q[2] * 0.9f, q[3] * 0.9f, 0, out, (q[2] + n[2]) * 0.42f, (q[3] + n[3]) * 0.38f, 0, out, n[0], n[1], 0, in);
        b.light(false).bright(false);
    }

    /** A pointed end. turn: 0 is up. */
    private static void claw(Brush b, float x, float y, float turn, float w, float h, int color) {
        b.push().move(x, y, 0).turnZ(turn);
        b.taper(0, 0, 0, w, w, h, 0, 0, color);
        b.pop();
    }

    // ---------- machines ----------

    static void mecha(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0xE6EAF2, 0xC2C9D6, 0x737C90, 0x363C4C}, new int[]{0x4A4E5C, 0x363A46, 0x5C6270, 0x16181E}, new int[]{0xE23B3B, 0xC02E32, 0xF0F0F0, 0x2A2A32}, new int[]{0xFFDF70, 0xF2B630, 0xA8741E, 0x3A2A22},
                new int[]{0x7AA860, 0x5E8C4A, 0x8A8A70, 0x2A3422}, new int[]{0xF2A878, 0xD07A4C, 0x6CA880, 0x3A2822});
        int glow = m.pick(m.color, 0xFF3A3A, 0xFFE04A, 0x5CE8FF, 0xFFA23A, 0x5CF0C8), light = mix(glow, 0xFFFFFF, 0.55f);
        int[] flame = {0xFFFFFF, light, glow};
        // the engine on the back
        b.skin(METAL).box(-2.9f, -8.2f, -4.2f, 5.8f, 7.2f, 1.85f, c[3]).cube(0, -4.2f, -4.3f, 4.4f, 4.4f, 0.9f, c[0]);
        if (!b.rough) b.cube(0, -4.2f, -4.6f, 3.2f, 3.2f, 0.7f, c[3]).box(-2.2f, -7.8f, -4.35f, 4.4f, 0.4f, 0.4f, c[2]).box(-2.2f, -7.1f, -4.35f, 4.4f, 0.4f, 0.4f, c[2]);
        b.bright(true).skin(SMOOTH).cube(0, -4.2f, -4.9f, 1.8f, 1.8f, 0.6f, mix(glow, light, 0.5f + 0.5f * wave(t, 0.8f))).bright(false);
        pair(b, t, m, HEAVY, (side, bend) -> {
            b.skin(METAL).cube(0.2f, 0, 0, 2.8f, 2.8f, 2.2f, c[2]).push().turnZ(31).box(0.8f, -0.8f, -0.7f, 6.4f, 1.6f, 1.4f, c[3]);
            // the piston works when the wing beats
            if (!b.rough) b.box(0.6f, -2.5f, -0.6f, 3.2f, 1.2f, 1.2f, c[1]).box(3.6f, -2.2f, -0.3f, 2.6f + 0.06f * bend, 0.6f, 0.6f, 0xF4F7FA);
            b.pop().push().move(6.4f, 3.9f, 0).turnY(bend * 0.6f);
            for (int i = 0; i < 5; i++) plate(b, t, m, i, bend, c, glow, light);
            if (!b.rough) {
                b.skin(METAL).cube(0, 0, -1.3f, 2.8f, 2.8f, 3.6f, c[0]).cube(0, 0, -1.3f, 1.4f, 1.4f, 4.2f, c[3]);
                // a small thruster under the wrist
                b.push().move(-1.5f, -2.3f, 0.2f).turnZ(8).cube(0, 0, 0, 2, 1.6f, 1.8f, c[2]).cube(0, -1.1f, 0, 1.5f, 0.8f, 1.4f, c[3]).move(0, -1.4f, 0);
                burn(b, t, 1.4f, 0.12f + 0.2f * m.speed + 0.68f * m.air, side + 2, flame);
                b.pop();
            }
            b.pop();
        });
        halo(b, 0, -4.2f, -5.3f, 9 + 6 * m.air, glow, 0.6f);
        b.skin(GRAIN);
    }

    /** One long panel with a second one that slides out of it in the air. A light runs over them one after the other. */
    private static void plate(Brush b, float t, Motion m, int i, float bend, int[] c, int glow, int light) {
        float len = 19.5f - Math.abs(i - 1.3f) * 2, out = 2.2f + len * (0.5f + 0.1f * m.air);
        b.push().turnZ(64 - i * (25 + 3 * m.air) + 0.2f * i * bend).move(0, 0, -0.45f - i * 0.5f).skin(METAL);
        b.box(2.2f, -1.35f, -0.22f, len * 0.55f, 2.7f, 0.44f, c[i % 2]).box(out, -1, -0.15f, len * 0.42f, 2, 0.3f, c[2]);
        if (!b.rough) {
            b.bright(true).skin(SMOOTH);
            line(b, 3.8f, -0.3f, len * 0.36f, 0.6f, 0.25f, mix(shade(glow, 0.5f), light, hill(fract(t * 0.6f - i * 0.12f))));
            b.box(out + len * 0.42f, -0.6f, -0.13f, 1.3f, 1.2f, 0.26f, glow).bright(false);
        }
        b.pop();
    }

    /** A flame out of three blocks that points down. c: from the inside to the tip. */
    static void burn(Brush b, float t, float w, float power, int seed, int[] c) {
        b.bright(true).skin(SMOOTH);
        float y = 0;
        for (int i = 0; i < 3; i++) {
            float h = (0.9f + 2.8f * power) * (0.78f + 0.22f * wave(t + i * 0.13f + seed * 0.4f, 7)), s = w * (1 - i * 0.29f);
            b.cube(0.12f * w * i * wave(t + i * 0.21f + seed, 4), y - h / 2, 0, s, h + 0.1f, s, i == 0 ? c[0] : alpha(c[i], 0.95f - 0.15f * i));
            y -= h;
        }
        b.bright(false);
    }

    // ---------- crystals and lightning ----------

    static void amethyst(Brush b, float t, Motion m) {
        int[] own = tones(m.color);
        int[] c = m.palette(new int[]{0xEBD0FF, 0xB478F4, 0x7A3CC8, 0x4A2A78}, new int[]{0xC8FFDC, 0x3ADB7E, 0x148A4E, 0x5A6066}, new int[]{0xFFC0C8, 0xF0405A, 0xA01838, 0x3A3A42}, new int[]{0xE4FFFF, 0x6CECE8, 0x2A9CB0, 0x5A5E66},
                new int[]{0xFFFFFF, 0xF0E6DC, 0xC8B4A8, 0x6E2A2A}, new int[]{0x9A5CFF, 0x3A2A5A, 0x1C1430, 0x100C1A}, new int[]{own[0], own[1], own[3], 0x3A3E48});
        pair(b, t, m, FLOATING, (side, bend) -> {
            for (int i = 0; i < 6; i++) {
                float far = 2.2f + 0.5f * wave(t + i * 0.17f, 0.4f) + 2.2f * m.air;
                b.push().turnZ(74 - i * 25).turnY(bend * (0.5f + 0.2f * i)).move(far, 0, -0.35f * i).turnZ(-90);
                crystal(b, 2.8f - Math.abs(i - 1.5f) * 0.25f, 15 - Math.abs(i - 1.3f) * 1.9f, i % 2 == 0, c);
                b.pop();
            }
        });
        // they grow out of a rock on the back
        b.skin(GRAIN).cube(0, -4.6f, -2.9f, 5.6f, 6.4f, 1.1f, c[3]).cube(0, -4.6f, -3.5f, 3.8f, 4.4f, 0.8f, mix(c[3], c[2], 0.35f));
        for (int i = 0; i < (b.rough ? 1 : 5); i++) {
            b.push().move((i - 2) * 1.2f, -3.4f - i % 2 * 2.4f, -3.6f).turnX(-74).turnZ((2 - i) * 13);
            crystal(b, 1.4f, 4.4f - i % 2, false, c);
            b.pop();
        }
        halo(b, 0, -4.4f, -4.4f, 15, c[1], 0.6f);
        for (int i = 0; i < 9; i++) glint(b, t, i, c[0]);
        b.skin(GRAIN);
    }

    /** A crystal that stands up, with a point on top and perhaps a small one at its side. */
    private static void crystal(Brush b, float w, float h, boolean child, int[] c) {
        b.skin(GEM).push().turnY(45);
        if (!b.rough) b.taper(0, 0, 0, w * 0.45f, w * 0.45f, h * 0.2f, w, w, c[2]);
        b.on(0, h * 0.2f, 0, w, h * 0.48f, w, c[1]);
        b.taper(0, h * 0.68f, 0, w, w, h * 0.32f, 0, 0, c[0]);
        b.pop();
        if (!child || b.rough) return;
        b.push().move(w * 0.35f, h * 0.24f, 0).turnZ(-30).on(0, 0, 0, w * 0.5f, h * 0.22f, w * 0.5f, c[2]);
        b.taper(0, h * 0.22f, 0, w * 0.5f, w * 0.5f, h * 0.14f, 0, 0, c[0]);
        b.pop();
    }

    static void storm(Brush b, float t, Motion m) {
        int step = (int) (t * 9), c = m.pick(0x5A9CFF, 0xFFC82A, 0xB45CFF, 0xFF4A3A, 0x2AE0D0, m.color), core = mix(c, 0xFFFFFF, 0.72f);
        b.bright(true).skin(SMOOTH);
        pair(b, t, m, HAND, (side, bend) -> {
            for (int i = 0; i < 5; i++) {
                float len = 21.5f - Math.abs(i - 1) * 2.4f;
                b.push().turnZ(64 - i * 26).turnY(bend * 0.7f);
                bolt(b, len, 1.5f - i * 0.09f, 4, (step + i * 2) / 5 * 7 + i * 31, core, c);
                // small ones jump out of two of them
                if (!b.rough && Math.floorMod(step / 2 + side + i * 2, 5) < 2) {
                    b.push().move(len * rnd(step + i, 0.2f, 0.5f), 0, -0.9f).turnZ(rnd(step * 3 + i, -38, 38));
                    bolt(b, len * 0.5f, 0.6f, 2, step * 5 + i, 0xFFFFFF, c);
                    b.pop();
                }
                b.pop();
                // a veil of light up to the next one
                if (i < 4) veil(b, 64 - i * 26, len * 0.9f, 38 - i * 26, (21.5f - Math.abs(i) * 2.4f) * 0.9f, c);
            }
        });
        for (int i = 0; i < (b.rough ? 3 : 6); i++) {
            int s = step * 5 + i * 17;
            float x = (4 + 17 * rnd(s)) * (i % 2 == 0 ? 1 : -1);
            b.cube(x, Y - 6 + 18 * rnd(s + 1), Z - 2 - Math.abs(x) * 0.4f, 0.6f, i % 3 == 0 ? 0xFFFFFF : c);
        }
        // the coil it comes from
        b.bright(false).skin(METAL).cube(0, -4.2f, -2.8f, 3.6f, 5.4f, 1.2f, 0x2A2E3A).cube(0, -2.6f, -3.2f, 2.8f, 0.7f, 1.2f, 0xC07A4A).cube(0, -5.8f, -3.2f, 2.8f, 0.7f, 1.2f, 0xC07A4A);
        b.bright(true).skin(SMOOTH).cube(0, -4.2f, -3.4f, 1.5f, 2, 1, mix(c, 0xFFFFFF, 0.4f + 0.6f * rnd(step))).bright(false).skin(GRAIN);
        halo(b, 0, -4.2f, -4.1f, 18, c, 0.5f + 0.3f * rnd(step));
    }

    /** Lightning along x: n straight pieces that jump from side to side, with a flat glow around them. */
    private static void bolt(Brush b, float len, float w, int n, int seed, int core, int glow) {
        float x = 1.5f, y = 0, g = w * 1.7f;
        for (int k = 1; k <= n; k++) {
            float nx = 1.5f + len * (k + (k < n ? rnd(seed + k * 3, -0.2f, 0.2f) : 0)) / n, ny = k == n ? 0 : (k % 2 == 0 ? 1 : -1) * rnd(seed + k, 0.7f, 2.1f);
            b.bar(x, y, 0, nx, ny, 0, w * (1.1f - 0.17f * k), core);
            if (!b.rough) {
                b.light(true).quad(x, y + g, 0, alpha(glow, 0.45f), nx, ny + g, 0, alpha(glow, 0.3f), nx, ny - g, 0, alpha(glow, 0.3f), x, y - g, 0, alpha(glow, 0.45f));
                b.light(false);
            }
            x = nx;
            y = ny;
        }
    }

    /** Light between two directions, given as angles with lengths. */
    private static void veil(Brush b, float a, float len, float a2, float len2, int c) {
        float x = cos(a) * len, y = sin(a) * len, x2 = cos(a2) * len2, y2 = sin(a2) * len2;
        b.light(true).quad(0, 0, 0.2f, alpha(c, 0.4f), x, y, 0.2f, alpha(c, 0.05f), (x + x2) * 0.4f, (y + y2) * 0.4f, 0.2f, alpha(c, 0.08f), x2, y2, 0.2f, alpha(c, 0.05f));
        b.light(false);
    }

    // ---------- copper ----------

    /** Light, normal and dark copper, from new to completely green. */
    private static final int[][] AGES = {{0xFFB088, 0xE07C52, 0x9A4A2E}, {0xD4A890, 0xB08468, 0x76543F}, {0x98CC94, 0x6FA876, 0x46704F}, {0x8CE8C4, 0x54B494, 0x2F7460}};
    /** How long the feathers of a copper wing are, from the elbow to the tip. */
    private static final float[] LENGTH = {11, 13, 14.4f, 15, 14, 11};

    /** The color of copper that is so old: 0 is new, 3 is green. tone: 0 is light, 1 is normal, 2 is dark. */
    private static int aged(float age, int tone) {
        float a = Math.max(0, Math.min(3, age));
        int i = Math.min((int) a, 2);
        return mix(AGES[i][tone], AGES[i + 1][tone], a - i);
    }

    /** How old a part is. far: 0 at the back, 1 at the tip of the wing. */
    private static float age(float t, int style, float far, int seed) {
        float own = 0.4f * rnd(seed);
        return switch (style) {
            case 0 -> 3.2f * far + own - 0.2f;
            case 5 -> 1.5f - 1.7f * cos(t * 9 - far * 80) + own - 0.2f;
            default -> style - 1 + (style == 4 ? -own : own);
        };
    }

    static void copper(Brush b, float t, Motion m) {
        int style = m.style;
        // two wheels turn each other, and the lamp goes on and off
        b.skin(METAL).box(-2.8f, -9.4f, -3, 5.6f, 7.8f, 1.1f, shade(aged(age(t, style, 0, 1), 2), 0.6f));
        wheel(b, 0, -4.8f, -3.5f, 3, t * 36, aged(age(t, style, 0.1f, 2), 1), aged(age(t, style, 0, 3), 0));
        wheel(b, 2.1f, -8.6f, -3.4f, 1.9f, 11 - t * 36 * 3 / 1.9f, aged(age(t, style, 0.2f, 4), 0), aged(age(t, style, 0.2f, 5), 2));
        float on = smooth(part(fract(t * 0.18f), 0.02f, 0.05f) - part(fract(t * 0.18f), 0.68f, 0.71f));
        b.cube(0, -4.8f, -4.15f, 2, 2, 0.6f, aged(age(t, style, 0, 6), 2)).bright(on > 0.5f).skin(SMOOTH).cube(0, -4.8f, -4.4f, 1.3f, 1.3f, 0.6f, mix(0x6A3E24, 0xFFD07A, on)).bright(false);
        if (on > 0.02f) halo(b, 0, -4.8f, -4.8f, 9, 0xFFB04A, 0.6f * on);
        pair(b, t, m, HEAVY, (side, bend) -> {
            b.skin(METAL).cube(0.2f, 0, 0, 2.6f, 2.6f, 2.2f, aged(age(t, style, 0.05f, 7), 0));
            b.push().turnZ(36).box(0.8f, -0.75f, -0.75f, 6.4f, 1.5f, 1.5f, aged(age(t, style, 0.1f, 8), 2)).pop();
            feather(b, 1.7f, -0.4f, 7.4f, -6, 0, age(t, style, 0.08f, 9));
            feather(b, 3.9f, 1.6f, 9.4f, -3, 1, age(t, style, 0.2f, 10));
            b.push().move(5.9f, 4.3f, 0).turnY(bend * 0.6f);
            b.push().turnZ(5).box(0.6f, -0.65f, -0.65f, 14.4f, 1.3f, 1.3f, aged(age(t, style, 0.5f, 11), 2)).pop();
            for (int i = 0; i < 6; i++) feather(b, 0.7f + i * 2.5f, 0.1f + i * 0.2f, LENGTH[i], 1 + i * (7.5f + 0.15f * bend), i, age(t, style, 0.3f + i * 0.14f, 12 + i));
            if (!b.rough) {
                // a lightning rod stands on the elbow
                b.cube(0, 0, 0, 2.3f, aged(age(t, style, 0.3f, 20), 0)).box(-0.3f, 1.1f, -0.3f, 0.6f, 3.2f, 0.6f, aged(age(t, style, 0.3f, 21), 1)).box(-0.7f, 4.2f, -0.7f, 1.4f, 1.4f, 1.4f, aged(age(t, style, 0.4f, 22), 0));
                Props.glint(b, 0, 5.2f, -0.9f, 3.4f, t, 620 + side, 0xFFF3C4);
            }
            b.pop();
        });
        b.skin(GRAIN);
    }

    /** A wheel with eight teeth. */
    private static void wheel(Brush b, float x, float y, float z, float r, float turn, int color, int hub) {
        b.push().move(x, y, z).turnZ(turn);
        for (int i = 0; i < (b.rough ? 2 : 4); i++) b.push().turnZ(i * 45).cube(0, 0, 0, r * 2, r * 0.42f, 0.8f + i * 0.05f, color).pop();
        b.cube(0, 0, 0, r * 1.25f, r * 1.25f, 1.1f, hub).pop();
    }

    /** A feather out of a long plate, a cover at its upper end and a tip. Every second one lies a little deeper. */
    private static void feather(Brush b, float x, float y, float len, float turn, int i, float age) {
        b.push().move(x, y, i % 2 * 0.5f - 0.25f).turnZ(turn).box(-1.25f, -len, -0.2f, 2.5f, len, 0.4f, aged(age, 1));
        if (!b.rough) b.box(-1.36f, -len * 0.42f, -0.45f, 2.72f, len * 0.42f + 0.3f, 0.9f, aged(age - 0.4f, 0)).box(-0.7f, -len - 1, -0.15f, 1.4f, 1.05f, 0.3f, aged(age + 0.5f, 2));
        b.pop();
    }
}
