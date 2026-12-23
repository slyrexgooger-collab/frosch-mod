package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Wings on the back. The body is the box from -4, -12, -2 to 4, 0, 2; its back looks to -z. */
final class Wings {
    /** Where the wings grow out of the back. */
    private static final float Y = -2.6f, Z = -2.5f;

    private Wings() {
    }

    /** What is painted on a wing: called for both sides, x goes outwards. */
    private interface Wing {
        void paint(int side);
    }

    /**
     * Both wings. open: how far they point backwards while resting, swing: how far they beat, lift: how
     * much their tips go up and down.
     */
    private static void pair(Brush b, Motion m, float open, float swing, float lift, Wing w) {
        float s = wave(m.beats, 1), k = 0.35f + 0.65f * m.air;
        for (int side = -1; side <= 1; side += 2) {
            b.push().move(side * 0.9f, Y, Z).size(side * 0.88f, 0.88f, 0.88f);
            b.turnY(open + swing * k * s - 8 * m.air).turnZ(lift * k * wave(m.beats - 0.2f, 1) + 6 * m.air);
            w.paint(side);
            b.pop();
        }
    }

    /** A picture of a wing, bent in strips. rx, ry: where its root is, in pixels of the picture. */
    private static void sail(Brush b, Motion m, Pic p, float size, float rx, float ry, float bend, int color) {
        int n = 5;
        float k = size / 128, w = size / n, turn = (bend * 0.4f + bend * (0.3f + 0.7f * m.air) * wave(m.beats - 0.17f, 1)) / n;
        b.push().move(-rx * k, -(128 - ry) * k, 0);
        for (int i = 0; i < n; i++) {
            int u = p.u() + p.w() * i / n;
            b.pic(new Pic(u, p.v(), p.u() + p.w() * (i + 1) / n - u, p.h()), 0, 0, w, size, 0, color);
            b.move(w, 0, 0).turnY(turn);
        }
        b.pop();
    }

    // ---------- feathers ----------

    static void angel(Brush b, float t, Motion m) {
        pair(b, m, 24, 26, 7, side -> sail(b, m, ANGEL, 32, 11, 70, 26, 0xFFFFFF));
        b.glow(0, Y, Z - 1.5f, 13, 0xFFF1C0, 0.35f);
        feathers(b, t, 0xFFFFFF, 3);
        for (int i = 0; i < 6; i++) glint(b, t, i, 0xFFF3C4);
    }

    static void raven(Brush b, float t, Motion m) {
        pair(b, m, 26, 26, 7, side -> sail(b, m, ANGEL, 32, 11, 70, 26, 0x3E3752));
        b.glow(0, Y, Z - 1.5f, 14, 0x7A2BFF, 0.6f);
        feathers(b, t, 0x2E2840, 3);
        smoke(b, t, 0x9A5CFF);
    }

    static void phoenix(Brush b, float t, Motion m) {
        b.bright(true);
        pair(b, m, 24, 28, 8, side -> sail(b, m, PHOENIX, 33, 11, 70, 28, 0xFFFFFF));
        // sparks fly off the tips
        b.skin(SMOOTH);
        for (int i = 0; i < 26; i++) {
            float p = fract(t * rnd(i, 0.5f, 0.9f) + rnd(i + 7)), x = (4 + 21 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1), y = Y - 4 + 11 * rnd(i + 50) - Math.abs(x) * 0.1f;
            float old = b.fade(1 - p);
            b.cube(x + wave(t + i, 0.6f), y + p * 7, Z - 2 - Math.abs(x) * 0.35f - p * 3, 0.65f * (1 - p * 0.6f), ramp(Hats.FIRE, 0.15f + p * 0.6f));
            b.unfade(old);
        }
        b.glow(0, Y, Z - 2, 18, 0xFF7A1A, 0.8f);
        b.bright(false).skin(GRAIN);
    }

    static void galaxy(Brush b, float t, Motion m) {
        b.bright(true);
        pair(b, m, 25, 25, 7, side -> sail(b, m, GALAXY, 33, 11, 70, 26, 0xFFFFFF));
        b.bright(false);
        b.glow(0, Y, Z - 2, 17, 0x8A3CFF, 0.7f);
        for (int i = 0; i < 12; i++) glint(b, t, i, i % 3 == 0 ? 0x9FE8FF : i % 3 == 1 ? 0xFFC2F4 : 0xFFFFFF);
    }

    /** Feathers that come loose and sail down. */
    private static void feathers(Brush b, float t, int color, int n) {
        for (int i = 0; i < n; i++) {
            float p = fract(t * 0.17f + i / (float) n), side = i % 2 == 0 ? 1 : -1, x = side * (9 + 7 * rnd(i + 3)) + 2 * sin(p * 720), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(x, Y + 1 - p * 21, Z - 6).turnY(p * 200).turnZ(35 * sin(p * 720)).turnX(50);
            b.pic(FEATHER, 2.4f, 2.4f, color);
            b.pop();
            b.unfade(old);
        }
    }

    private static void glint(Brush b, float t, int i, int color) {
        float side = i % 2 == 0 ? 1 : -1, x = 5 + 18 * rnd(i + 11);
        Hats.glint(b, side * x, Y + 2 + 6 * (rnd(i + 31) - 0.4f), Z - 3 - x * 0.42f, 3, t, i + 90, color);
    }

    private static void smoke(Brush b, float t, int color) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 18; i++) {
            float p = fract(t * rnd(i, 0.3f, 0.6f) + rnd(i + 7)), x = (3 + 18 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1);
            float old = b.fade(0.8f * (1 - p));
            b.cube(x, Y - 6 + 9 * rnd(i + 50) + p * 5, Z - 1.5f - Math.abs(x) * 0.4f, 0.55f * (1 - p * 0.5f), mix(0x2A1450, color, rnd(i + 5)));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- skin ----------

    private static void dragon(Brush b, float t, Motion m, int skin, int glow, float power) {
        pair(b, m, 22, 32, 9, side -> {
            sail(b, m, BAT, 29, 2, 70, 34, skin);
            // glowing veins on both sides
            float old = b.fade(power * (0.55f + 0.45f * wave(t, 0.4f)));
            b.bright(true);
            for (int i = -1; i <= 1; i += 2) {
                b.push().move(0, 0, i * 0.14f);
                sail(b, m, BAT_GLOW, 29, 2, 70, 34, glow);
                b.pop();
            }
            b.bright(false);
            b.unfade(old);
        });
    }

    static void red(Brush b, float t, Motion m) {
        dragon(b, t, m, 0xFF4B3A, 0xFFB03C, 0.75f);
        b.glow(0, Y, Z - 1, 12, 0xFF4A1A, 0.5f);
    }

    static void ender(Brush b, float t, Motion m) {
        dragon(b, t, m, 0x4B3F63, 0xD06BFF, 1);
        smoke(b, t, 0xE08CFF);
        b.glow(0, Y, Z - 1, 14, 0x9A35FF, 0.7f);
    }

    static void swamp(Brush b, float t, Motion m) {
        dragon(b, t, m, 0x5CF09A, 0xD8FF6A, 0.8f);
        b.bright(true);
        // fireflies around them
        for (int i = 0; i < 8; i++) {
            float a = t * 0.3f + i * 1.7f, x = 17 * (float) Math.sin(a * 1.3f + i), y = Y - 2 + 8 * (float) Math.sin(a * 1.9f + i * 2), on = Math.max(0, wave(t + rnd(i), 0.5f));
            b.cube(x, y, Z - 5 - 3 * (float) Math.cos(a), 0.5f, mix(0x3A5A1A, 0xF0FF8A, on));
            if (on > 0.2f) b.glow(x, y, Z - 5 - 3 * (float) Math.cos(a), 3, 0xC8FF4A, on * 0.8f);
        }
        b.bright(false);
    }

    // ---------- insects ----------

    static void butterfly(Brush b, float t, Motion m) {
        float s = wave(m.beats * 1.2f, 1);
        b.bright(true);
        for (int side = -1; side <= 1; side += 2) {
            b.push().move(side * 0.6f, Y - 1.5f, Z).size(side, 1, 1).turnY(26 + 30 * s * (0.5f + 0.5f * m.air));
            sail(b, m, BUTTERFLY, 28, 2, 66, 10, 0xFFFFFF);
            b.pop();
        }
        b.bright(false);
        for (int i = 0; i < 8; i++) glint(b, t, i, 0xBFF4FF);
        dust(b, t, 0x6FD4FF, 0xFFFFFF);
    }

    static void fairy(Brush b, float t, Motion m) {
        // so fast that you see three shadows of each wing
        b.bright(true);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 2; i++) for (int k = 0; k < 3; k++) {
            float s = wave(t - k * 0.012f, 4 + 6 * m.air), old = b.fade(k == 0 ? 1 : 0.35f / k);
            b.push().move(side * 0.6f, Y - i * 1.4f, Z).size(side, 1, 1).turnY(22 + 13 * s * (i == 0 ? 1 : -1)).turnZ(i == 0 ? 27 : -21);
            float w = i == 0 ? 25 : 18;
            b.pic(Brush.FAIRY, 0, -w / 2, w, w, 0, i == 0 ? 0xFFFFFF : 0xE4FFF2);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        b.glow(0, Y - 1, Z - 1, 12, 0x7DFFD0, 0.5f);
        dust(b, t, 0x9CFFD8, 0xE6B8FF);
    }

    private static void dust(Brush b, float t, int c1, int c2) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 20; i++) {
            float p = fract(t * rnd(i, 0.2f, 0.4f) + rnd(i + 7)), x = (3 + 18 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1);
            float old = b.fade(hill(p));
            b.cube(x + wave(t + i, 0.3f), Y + 7 - 14 * rnd(i + 50) - p * 6, Z - 2 - Math.abs(x) * 0.4f, 0.4f, i % 2 == 0 ? c1 : c2);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- the rest ----------

    static void leaves(Brush b, float t, Motion m) {
        pair(b, m, 24, 24, 6, side -> sail(b, m, LEAVES, 27, 3, 67, 20, 0xFFFFFF));
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.15f + i * 0.2f), side = i % 2 == 0 ? 1 : -1, old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(side * (7 + 8 * rnd(i + 3)) + 2.4f * sin(p * 640), Y + 3 - p * 22, Z - 5).turnY(p * 260).turnZ(50 * sin(p * 640)).turnX(40);
            b.pic(LEAF, 2, 2, i % 2 == 0 ? 0x7BE36A : 0xC4F27A);
            b.pop();
            b.unfade(old);
        }
    }

    static void ice(Brush b, float t, Motion m) {
        b.bright(true);
        pair(b, m, 22, 22, 6, side -> sail(b, m, Brush.ICE, 30, 6, 67, 12, 0xFFFFFF));
        b.bright(false);
        b.glow(0, Y, Z - 1, 15, 0x6CC8FF, 0.6f);
        b.push().move(0, -8, -6);
        Hats.snow(b, t, 14, 14, 12, 22, 0xFFFFFF, 41);
        b.pop();
        for (int i = 0; i < 8; i++) glint(b, t, i, 0xFFFFFF);
    }

    static void neon(Brush b, float t, Motion m) {
        b.bright(true);
        pair(b, m, 20, 24, 6, side -> {
            for (int k = 2; k >= 0; k--) {
                // copies behind it light up one after the other
                float old = b.fade(k == 0 ? 1 : (0.5f - k * 0.17f) * (0.5f + 0.5f * wave(t - k * 0.12f, 0.8f)));
                b.push().move(0, 0, -k * 1.5f).size(1 + k * 0.05f);
                sail(b, m, NEON, 29, 10, 64, 16, k == 0 ? mix(m.color, 0xFFFFFF, 0.35f) : m.color);
                b.pop();
                b.unfade(old);
            }
        });
        b.glow(0, Y, Z - 1.5f, 18, m.color, 0.9f);
        b.bright(false);
    }

    /** Ten swords that float behind the back like wings. */
    static void blades(Brush b, float t, Motion m) {
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 5; i++) {
            float a = 24 + i * 25 + (4 + 6 * m.air) * wave(m.beats - i * 0.12f, 1), r = 6.4f + 0.7f * wave(t + i * 0.19f, 0.45f) + 3 * m.air, h = 17 - Math.abs(i - 1) * 1.9f;
            b.push().move(0, Y - 0.6f, Z - 1.6f - i * 0.25f).size(side, 1, 1).turnY(17 + i * 2).turnZ(-a).move(0, r + h / 2, 0);
            sword(b, h, mix(m.color, 0xFFFFFF, 0.45f), m.color, fract(t * 0.5f - i * 0.12f));
            b.pop();
        }
        b.glow(0, Y, Z - 1.5f, 13, m.color, 0.9f);
    }

    /** A sword of light, h long, that points up. A shine runs over it while shine goes from 0 to 1. */
    static void sword(Brush b, float h, int color, int glow, float shine) {
        b.bright(true);
        for (int k = 0; k < 3; k++) b.pic(SWORD, -h / 2, -h / 2, h, h, (k - 1) * h * 0.016f, k == 1 ? mix(color, 0, 0.45f) : color);
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) b.cube(0, -h * 0.16f + shine * h * 0.5f, k * h * 0.02f, h * 0.1f, h * 0.14f, 0.04f, alpha(0xFFFFFF, hill(shine) * 0.9f));
        // a veil of light around the blade
        int in = alpha(glow, 0.3f), out = 0x01000000 | glow & 0xFFFFFF;
        float y0 = -h * 0.2f, y1 = h * 0.46f, w = h * 0.05f, o = h * 0.17f;
        b.light(true);
        for (int s = -1; s <= 1; s += 2) b.quad(s * w, y0, 0, in, s * o, y0, 0, out, s * o * 0.6f, y1 + o * 0.6f, 0, out, 0, y1, 0, in);
        b.light(false).bright(false).skin(GRAIN);
    }

    static void jet(Brush b, float t, Motion m) {
        b.skin(METAL);
        b.box(-3.4f, -8.4f, -4.6f, 6.8f, 7, 2.5f, 0x4A5164);
        b.box(-1.1f, -7.4f, -5, 2.2f, 4.6f, 0.6f, 0x2B2F3C);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) b.box(-0.7f, -6.9f + i, -5.1f, 1.4f, 0.6f, 0.15f, fract(t * 1.3f) * 4 > i ? m.color : 0x1C2028);
        b.bright(false).skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 3.7f;
            b.push().move(x, 0, -4.6f);
            b.lathe(14, true, new float[]{1.7f, -9, 1.75f, -5, 1.7f, -1.6f}, 0xD8DEE9);
            b.lathe(14, true, new float[]{1.7f, -1.6f, 1.35f, -0.4f, 0.7f, 0.6f, 0, 1.1f}, 0xE23B3B, 0xE23B3B, 0xF05A5A);
            b.hoop(14, -6.9f, 1.72f, 0.3f, m.color).hoop(14, -3, 1.7f, 0.24f, m.color);
            b.lathe(14, false, new float[]{0.7f, -10.9f, 1.5f, -10.9f, 0.9f, -9.3f, 1.7f, -8.9f}, 0x2B2F3C, 0x5A6276, 0x8B93A5);
            b.pop();
            // small fins
            b.box(x + s * 1.5f - 0.2f, -9.4f, -5.6f, s * 0.1f + 0.4f, 3.4f, 2, 0xE23B3B);
            float power = 0.35f + 0.65f * m.air;
            b.push().move(x, -10.7f, -4.6f).size(1, -1, 1);
            Hats.fire(b, 0, 0, 0, 1.9f * (0.7f + 0.3f * power), 4 + 9 * power, t * 1.6f, s + 4, Hats.FIRE);
            b.pop();
            b.glow(x, -12, -4.6f, 8 * power + 2, 0xFF8A2A, 0.8f);
        }
        b.skin(GRAIN);
    }

    // ---------- new in 3.2 ----------

    static void bones(Brush b, float t, Motion m) {
        int bone = 0xF2ECDC, shade = 0xD8CFB8, c = 0x4FF0C8;
        pair(b, m, 24, 28, 9, side -> {
            float bend = 9 * (0.3f + 0.7f * m.air) * wave(m.beats - 0.15f, 1);
            b.skin(SMOOTH);
            // upper arm, elbow, lower arm and the hand with four long fingers
            b.pipe(8, new float[]{0, 0, 0, 1.1f, 1, 0.8f, 0, 0.75f, 7, 6.4f, 0, 0.6f, 8, 7.2f, 0, 1}, shade, bone, shade);
            b.ball(8.2f, 7.5f, 0, 1.15f, bone);
            b.push().move(8.2f, 7.5f, 0).turnY(bend);
            b.pipe(8, new float[]{0, 0, 0, 0.9f, 1, 0.4f, 0, 0.6f, 8, 1.6f, 0, 0.5f, 9, 1.6f, 0, 0.85f}, shade, bone, shade);
            b.ball(9.4f, 1.6f, 0, 0.95f, bone);
            b.push().move(9.4f, 1.6f, 0).turnY(bend);
            float[][] f = {{10, -2.4f, 14.5f, -8.4f}, {6.6f, -7.2f, 8.6f, -15.4f}, {2, -9, 1.6f, -18.6f}, {-3, -8, -5.6f, -17}};
            for (int i = 0; i < 4; i++) {
                float[] q = f[i];
                b.pipe(6, new float[]{0, 0, 0, 0.6f, q[0], q[1], -0.3f, 0.42f, q[2], q[3], 0, 0}, bone, shade);
                b.ball(q[0], q[1], -0.3f, 0.62f, bone);
                // torn skin of light between the fingers
                float[] n = i < 3 ? f[i + 1] : new float[]{-9, -5, -9.4f, -9};
                b.light(true);
                int in = alpha(c, 0.32f + 0.1f * wave(t + i * 0.2f, 0.5f)), out = 0x01000000 | c;
                b.quad(0, 0, 0, in, q[0], q[1], -0.3f, in, q[0] * 0.6f + n[0] * 0.4f, (q[1] + n[1]) * 0.55f, 0, out, n[0], n[1], -0.3f, in);
                b.quad(q[0], q[1], -0.3f, in, q[2] * 0.9f, q[3] * 0.9f, 0, out, (q[2] + n[2]) * 0.42f, (q[3] + n[3]) * 0.38f, 0, out, n[0], n[1], -0.3f, in);
                b.light(false);
            }
            b.pop().pop();
            // a claw on the elbow
            b.pipe(6, new float[]{8.2f, 8.2f, 0, 0.55f, 8.6f, 9.8f, 0, 0.4f, 9.8f, 11, 0, 0}, 0x3A3540);
        });
        // three ribs hold them
        b.skin(SMOOTH);
        for (int i = 0; i < 4; i++) b.ball(0, -1.6f - i * 1.9f, -2.7f, 0.9f, 0.75f, 0.8f, i % 2 == 0 ? bone : shade);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) b.pipe(6, new float[]{0, -2.2f - i * 1.9f, -2.7f, 0.42f, s * 2.4f, -2 - i * 1.9f, -2.9f, 0.4f, s * 4.1f, -3 - i * 1.9f, -2.2f, 0}, bone);
        b.glow(0, Y, Z - 1.5f, 13, c, 0.5f);
        dust(b, t, c, 0xC8FFF0);
    }

    static void mecha(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.5f), white = 0xE6EAF2, grey = 0x737C90, dark = 0x363C4C;
        // the engine in the middle
        b.skin(METAL).box(-2.6f, -7.6f, -4.4f, 5.2f, 7, 2.3f, dark);
        b.push().move(0, -4, -4.4f).turnX(-90);
        b.lathe(12, false, new float[]{2, 0, 1.9f, 0.7f, 1.3f, 0.9f, 1.2f, 0.4f}, grey, white, grey);
        b.bright(true).skin(SMOOTH).ball(0, 0.45f, 0, 1.15f, 0.5f, 1.15f, mix(c, 0xFFFFFF, 0.4f + 0.3f * wave(t, 0.8f)));
        b.bright(false).pop();
        b.glow(0, -4, -5.4f, 8, c, 0.9f);
        pair(b, m, 22, 18, 5, side -> {
            b.skin(METAL).ball(0.6f, 0, 0, 1.5f, grey);
            b.pipe(8, new float[]{0.6f, 0, 0, 0.95f, 6.2f, 3.4f, 0, 0.85f}, dark);
            b.ball(6.2f, 3.4f, 0, 1.45f, white);
            // six blades, folded like a fan; they open in the air
            for (int i = 0; i < 6; i++) {
                float open = 0.8f + 0.2f * m.air, h = 21.5f - Math.abs(i - 1.4f) * 2.1f, wait = 5 * wave(m.beats - i * 0.05f, 1) * (0.3f + 0.7f * m.air);
                b.push().move(6.2f, 3.4f, -0.45f - i * 0.4f).turnZ(-(26 + i * 26 * open) + wait).skin(METAL);
                // a flat blade with a slanted tip
                b.box(-1.25f, 1, -0.22f, 2.5f, h * 0.62f, 0.44f, i % 2 == 0 ? white : 0xCFD5E1);
                b.taper(0, 1 + h * 0.62f, 0, 2.5f, 0.44f, h * 0.38f - 1, 0.2f, 0.1f, i % 2 == 0 ? white : 0xCFD5E1);
                b.box(-1.5f, 1.4f, -0.32f, 3, 1.3f, 0.64f, dark);
                // the edge lights up one after the other
                b.bright(true).skin(SMOOTH);
                float on = 0.45f + 0.55f * hill(fract(t * 0.6f - i * 0.12f) * 1.6f);
                b.box(-0.24f, 3.4f, -0.3f, 0.48f, h * 0.5f, 0.6f, mix(mix(c, 0, 0.5f), l, on));
                b.bright(false).pop();
            }
        });
        // light behind them when they fly
        if (m.air > 0.05f) b.glow(0, Y - 2, Z - 4, 22 * m.air, c, 0.6f);
        b.skin(GRAIN);
    }

    static void amethyst(Brush b, float t, Motion m) {
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 6; i++) {
            float a = 18 + i * 24 + (3 + 7 * m.air) * wave(m.beats - i * 0.1f, 1), r = 3.4f + 0.6f * wave(t + i * 0.17f, 0.4f) + 2.2f * m.air, h = 15.5f - Math.abs(i - 1.3f) * 2.1f, w = 3 - Math.abs(i - 1.5f) * 0.3f;
            b.push().move(side * 1.2f, Y, Z - 0.6f - i * 0.3f).size(side, 1, 1).turnY(24 + i * 2).turnZ(-a).move(0, r, 0);
            Hats.crystal(b, 0, 0, 0, w, h, 0, 0, i % 2 == 0 ? 0xA25BF0 : 0xC78BFF, 0xF3DCFF);
            b.pop();
        }
        // small ones grow on the back
        for (int i = 0; i < 5; i++) Hats.crystal(b, (i - 2) * 1.5f, -3.4f - (i % 2) * 2.4f, -2.2f, 1.3f, 3.4f - (i % 2), -72, (i - 2) * -16, 0x8D46E0, 0xE7C6FF);
        b.glow(0, Y, Z - 2, 17, 0xA24BFF, 0.7f);
        for (int i = 0; i < 12; i++) glint(b, t, i, 0xF0D0FF);
    }

    static void storm(Brush b, float t, Motion m) {
        int step = (int) (t * 13), c = 0x7FB4FF;
        pair(b, m, 24, 26, 8, side -> {
            for (int i = 0; i < 5; i++) {
                float a = 28 + i * 25, h = 22 - Math.abs(i - 1) * 2.6f, x = sin(a) * h, y = cos(a) * h;
                // a steady one and a second that jumps
                Hats.bolt(b, 0, 0, 0, x, y, -i * 0.3f, 5, 0.75f - i * 0.05f, (step + i * 3) / 4 * 7 + i * 31, c);
                if (rnd(step + i * 7 + side) > 0.45f) Hats.bolt(b, x * 0.4f, y * 0.4f, 0, sin(a + 15) * h * 0.85f, cos(a + 15) * h * 0.85f, -1, 4, 0.35f, step * 5 + i * 17, 0xC9DEFF);
                // a veil between them
                float a2 = a + 25, h2 = 22 - Math.abs(i) * 2.6f;
                if (i < 4) {
                    b.light(true);
                    b.quad(0, 0, 0.2f, alpha(c, 0.34f), x * 0.92f, y * 0.92f, 0.2f, 0x083F6CFF, (x + sin(a2) * h2) * 0.38f, (y + cos(a2) * h2) * 0.38f, 0.2f, 0x103F6CFF, sin(a2) * h2 * 0.92f, cos(a2) * h2 * 0.92f, 0.2f, 0x083F6CFF);
                    b.light(false);
                }
            }
        });
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 12; i++) {
            int s = step * 5 + i * 17;
            float x = (4 + 17 * rnd(s)) * (i % 2 == 0 ? 1 : -1);
            b.cube(x, Y - 6 + 18 * rnd(s + 1), Z - 2 - Math.abs(x) * 0.35f, 0.5f, i % 3 == 0 ? 0xFFFFFF : c);
        }
        b.bright(false).skin(GRAIN);
        b.glow(0, Y, Z - 1.5f, 19, 0x4F86FF, 0.65f + 0.3f * rnd(step));
    }

    /** Two swords in their sheaths, crossed on the back. */
    static void katanas(Brush b, float t, Motion m) {
        int c = m.color, black = 0x1E1C24, gold = 0xE2B04A;
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(0, -5.6f, -3 - (s > 0 ? 1.1f : 0)).turnZ(s * 40 + 1.6f * wave(t + s * 0.2f, 0.5f) * (0.3f + m.speed)).size(1, 1, 0.62f).skin(SMOOTH);
            // the sheath, a little bent
            b.pipe(10, new float[]{-0.7f, -11.4f, 0, 0.75f, -0.35f, -8, 0, 0.95f, 0, -3, 0, 1, 0.05f, 2, 0, 1, 0, 6.2f, 0, 1.02f}, s > 0 ? black : mix(c, 0, 0.45f));
            b.skin(METAL).push().move(-0.7f, -11.4f, 0).turnZ(-6).can(0, -0.5f, 0, 0.86f, 1.3f, gold).pop();
            b.can(0, 5.4f, 0, 1.12f, 0.8f, gold);
            // a knot with two ends
            b.skin(FUR).can(0, 1.6f, 0, 1.18f, 1.2f, s > 0 ? c : 0xEFE7D6);
            for (int k = 0; k < 2; k++) b.pipe(6, new float[]{0.6f, 2, -1.4f, 0.32f, 1.3f + k * 0.9f, 0.6f, -1.9f - 0.8f * m.swayZ, 0.34f, 1.6f + k * 1.3f + m.swayX * 2, -1.8f - k * 0.7f, -1.6f - 2 * m.swayZ, 0.4f}, s > 0 ? c : 0xEFE7D6);
            // guard and handle
            b.skin(METAL).push().move(0, 6.4f, 0).size(1, 1, 1.35f).lathe(12, false, new float[]{0, 0, 1.9f, 0, 2.1f, 0.25f, 1.9f, 0.5f, 0, 0.5f}, gold, 0xF6D07A, 0xF6D07A, gold).pop();
            b.skin(FUR).pipe(8, new float[]{0, 6.8f, 0, 0.78f, 0.05f, 10, 0, 0.72f, 0.2f, 12.6f, 0, 0.78f}, 0xEFE7D6);
            for (int k = 0; k < 5; k++) for (int e = -1; e <= 1; e += 2) b.push().move(0.03f * k, 7.5f + k * 1.1f, e * 0.75f).turnZ(45).box(-0.42f, -0.42f, -0.06f, 0.84f, 0.84f, 0.12f, black).pop();
            b.skin(METAL).push().move(0.2f, 12.5f, 0).can(0, 0, 0, 0.86f, 0.6f, gold).pop();
            b.pop();
        }
        // the belt that holds them
        b.skin(WOOD).push().move(0, -5.8f, 0).turnZ(38).box(-0.7f, -6.4f, -2.35f, 1.4f, 12.8f, 0.35f, 0x4A3220).pop();
        Hats.glint(b, 7, 3.4f, -4.4f, 3.4f, t, 501, 0xFFFFFF);
        Hats.glint(b, -7, 3.4f, -4.4f, 3.4f, t, 507, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void balloons(Brush b, float t, Motion m) {
        int[] c = {0xFF4D5E, 0xFFC93A, 0x4ADE80, 0x4FA8FF, 0xC77BFF, 0xFF8AC2, 0xFF9A3C};
        float[][] p = {{0, 21, -6, 3.2f}, {-5.2f, 18, -7, 3}, {5.4f, 18.6f, -6.5f, 3.1f}, {-2.6f, 14.6f, -9.4f, 2.8f}, {3, 14.4f, -9, 2.9f}, {-7.4f, 13.2f, -5.4f, 2.7f}, {7.6f, 13.6f, -5, 2.6f}};
        for (int i = 0; i < p.length; i++) {
            float lag = 0.6f + 0.4f * rnd(i), x = p[i][0] + 0.9f * wave(t + i * 0.37f, 0.21f) + 5 * m.swayX * lag, y = p[i][1] + 0.8f * wave(t + i * 0.23f, 0.29f) - 3 * m.speed * lag, z = p[i][2] - 9 * m.swayZ * lag + 0.7f * wave(t + i * 0.5f, 0.18f), r = p[i][3];
            b.skin(SMOOTH).push().move(x, y, z).turnX(-m.swayZ * 24).turnZ(-x * 1.3f - 10 * m.swayX);
            b.lathe(14, true, new float[]{0, -r * 1.22f, r * 0.45f, -r * 0.95f, r * 0.88f, -r * 0.4f, r, r * 0.12f, r * 0.8f, r * 0.7f, r * 0.42f, r * 1.02f, 0, r * 1.12f}, mix(c[i], 0, 0.16f), c[i]);
            b.cone(0, -r * 1.42f, 0, 0.5f, 0.55f, 0.16f, mix(c[i], 0, 0.2f));
            b.bright(true).push().turnY(200 + 30 * (i % 2)).turnX(-32).move(0, 0, r * 0.96f).turnZ(20).ball(0, 0, 0, r * 0.13f, r * 0.27f, 0.08f, 0xD0FFFFFF).pop().bright(false);
            float gone = -r * 1.42f;
            b.pop();
            b.pipe(4, new float[]{x + sin(x * 1.3f) * 0.2f, y + gone, z, 0.07f, x * 0.55f + m.swayX * 2, y * 0.45f, z * 0.72f - 1.5f * m.swayZ, 0.07f, 0, -5, -2.9f, 0.07f}, 0xE9EDF2);
        }
        b.skin(FUR).ball(0, -5, -2.9f, 0.75f, m.color);
        b.skin(GRAIN);
    }

    static void shell(Brush b, float t, Motion m) {
        int green = 0x4F9A3E, light = 0x7CC25A, rim = 0xF2E2A8;
        b.push().move(0, -6.4f, -1.9f).turnX(-90).size(1, 1, 1.18f).skin(SMOOTH);
        b.lathe(20, true, new float[]{5.4f, -0.1f, 6, 0.4f, 5.9f, 1.1f, 5.3f, 1.4f}, 0xD9C27E, rim, rim);
        b.lathe(20, true, new float[]{5.3f, 1.2f, 4.9f, 2.6f, 3.9f, 3.9f, 2.2f, 4.8f, 0, 5.1f}, green);
        // plates
        b.skin(GRAIN);
        for (int i = 0; i < 7; i++) {
            float h = i == 6 ? 90 : 42;
            b.push().turnY(i * 60 + 30).move(0, 1.1f + sin(h) * 4, cos(h) * 5.15f).turnX(90 - h);
            b.lathe(6, false, new float[]{1.85f, -0.3f, 1.5f, 0.3f, 0, 0.42f}, 0x3C7A30, light).pop();
        }
        b.pop();
        // straps over the shoulders
        b.skin(WOOD);
        for (int s = -1; s <= 1; s += 2) b.pipe(6, new float[]{s * 2.6f, -1.6f, -2.6f, 0.5f, s * 2.8f, 0.35f, -1.6f, 0.5f, s * 2.8f, 0.4f, 1.6f, 0.5f, s * 2.7f, -2, 2.4f, 0.45f, s * 2.7f, -9, 2.35f, 0.4f, s * 3.4f, -10.4f, 1.4f, 0.4f, s * 4.3f, -10.4f, -0.6f, 0.4f, s * 3.4f, -10, -2.6f, 0.4f}, 0x7A4E2A);
        b.skin(GRAIN);
    }

    /** A backpack that is a frog. */
    static void backpack(Brush b, float t, Motion m) {
        int c = 0x4ADE80, d = 0x2FA85C, belly = 0xE8FBD0;
        float hop = 0.35f * m.speed * Math.abs(wave(t, 2.6f));
        b.push().move(0, -6.4f + hop, -2.2f).skin(FUR);
        b.push().turnX(-90).size(4.5f, 1, 4.9f);
        b.lathe(24, 0, 24, true, new float[]{0.94f, 0, 1, 0.9f, 1, 3.2f, 0.93f, 4.4f, 0.7f, 5.2f, 0, 5.4f}, new float[]{3.2f, 3.2f, 3.2f, 3, 2.7f, 2.5f}, d, c, c, c, c);
        b.pop();
        // a pocket as the belly
        b.push().move(0, -2.1f, -4.9f).turnX(-90).size(3.1f, 1, 2);
        b.lathe(20, 0, 20, true, new float[]{1, -0.6f, 0.98f, 0.8f, 0.8f, 1.2f, 0, 1.3f}, new float[]{3, 3, 3, 3}, belly, belly, mix(belly, 0xFFFFFF, 0.3f));
        b.pop();
        b.skin(METAL).pipe(6, new float[]{-2.4f, -0.75f, -5.9f, 0.16f, 0, -0.55f, -6.25f, 0.16f, 2.4f, -0.75f, -5.9f, 0.16f}, 0xF0C04A);
        b.push().move(1.5f, -0.9f, -6.2f).turnZ(14 * wave(t, 0.8f) * (0.4f + m.speed)).box(-0.22f, -1.2f, -0.1f, 0.44f, 1.2f, 0.2f, 0xF0C04A).pop();
        b.skin(SMOOTH);
        boolean shut = fract(t * 0.23f) > 0.96f;
        for (int s = -1; s <= 1; s += 2) {
            // eyes on top, a smile and a leg on each side
            b.ball(s * 2.7f, 4.7f, -2.8f, 1.65f, c);
            b.push().move(s * 2.75f, 4.95f, -4.05f).turnY(180 - s * 8);
            b.ball(0, 0, 0, 1.12f, shut ? 0.16f : 1.12f, 0.5f, shut ? 0x1B3A26 : 0xFFFFFF);
            if (!shut) {
                b.ball(0, -0.05f, 0.34f, 0.62f, 0.74f, 0.3f, 0x14281C);
                b.bright(true).cube(0.22f, 0.28f, 0.62f, 0.3f, 0.3f, 0.08f, 0xFFFFFF).bright(false);
            }
            b.pop();
            b.ball(s * 3.1f, 1.7f, -4.75f, 0.7f, 0.42f, 0.25f, 0xFF9DB0);
            b.push().move(s * 4.4f, -3.6f, -2.6f).turnX(22 * wave(t + s * 0.25f, 1.3f) * m.speed);
            b.ball(s * 0.5f, 0, 0, 1, 1.7f, 1.4f, d).ball(s * 0.8f, -1.7f, -0.6f, 0.9f, 0.45f, 1.4f, c);
            b.pop();
        }
        b.pipe(6, new float[]{-1.9f, 2.2f, -5.05f, 0.14f, -0.9f, 1.45f, -5.4f, 0.17f, 0.9f, 1.45f, -5.4f, 0.17f, 1.9f, 2.2f, -5.05f, 0.14f}, 0x176B38);
        // a handle and straps
        b.skin(WOOD).pipe(6, new float[]{-0.9f, 4.7f, -1.2f, 0.28f, -0.7f, 6, -1.2f, 0.28f, 0.7f, 6, -1.2f, 0.28f, 0.9f, 4.7f, -1.2f, 0.28f}, 0x23603A);
        b.pop();
        for (int s = -1; s <= 1; s += 2) b.pipe(6, new float[]{s * 2.6f, -1.8f, -2.4f, 0.5f, s * 2.7f, 0.35f, -1.6f, 0.5f, s * 2.7f, 0.4f, 1.6f, 0.5f, s * 2.6f, -2, 2.4f, 0.45f, s * 2.6f, -8, 2.35f, 0.4f, s * 3.4f, -9.6f, 1.6f, 0.4f, s * 4.3f, -9.8f, -0.4f, 0.4f, s * 3.6f, -9.4f, -2.4f, 0.4f}, 0x23603A);
        b.skin(GRAIN);
    }

    /** Four long arms of an octopus. */
    static void tentacles(Brush b, float t, Motion m) {
        int c = mix(m.color, 0x3A1E5A, 0.35f), l = mix(m.color, 0xFFFFFF, 0.45f), d = mix(c, 0, 0.35f);
        b.skin(SMOOTH).ball(0, -4.4f, -2.4f, 3, 3.6f, 1.6f, d);
        for (int i = 0; i < 6; i++) {
            float s = i % 2 == 0 ? 1 : -1, row = i / 2, a = 62 - row * 44;
            float[] way = new float[10 * 4];
            float x = s * 1.4f, y = -2.6f - row * 1.9f, z = -3.2f, turn = 0;
            for (int k = 0; k < 10; k++) {
                way[k * 4] = x;
                way[k * 4 + 1] = y;
                way[k * 4 + 2] = z;
                way[k * 4 + 3] = k == 9 ? 0 : 1.5f - k * 0.145f;
                turn = 26 * wave(t - k * 0.09f + i * 0.31f, 0.33f + 0.3f * m.air) + k * (row == 2 ? 11 : -9) * (1 - 0.6f * m.air);
                float dir = a + turn, back = k < 3 ? 0.85f : 0.25f + 0.3f * m.swayZ;
                x += s * cos(dir) * 2.5f + m.swayX * 0.3f;
                y += sin(dir) * 2.5f;
                z -= 2.5f * back - 0.6f * wave(t - k * 0.11f + i, 0.27f);
            }
            b.pipe(8, way, c, c, c, mix(c, l, 0.15f), mix(c, l, 0.3f), mix(c, l, 0.45f), mix(c, l, 0.6f), l);
            // suckers
            for (int k = 2; k < 8; k++) b.ball(way[k * 4], way[k * 4 + 1] - way[k * 4 + 3] * 0.8f, way[k * 4 + 2], way[k * 4 + 3] * 0.42f, 0.3f, way[k * 4 + 3] * 0.42f, 0xFFE3F0);
        }
        b.glow(0, -4, -4, 13, m.color, 0.45f);
        b.skin(GRAIN);
    }
}
