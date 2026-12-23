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
            b.on(x, -9, -4.6f, 3.3f, 7.6f, 3.3f, 0xD8DEE9);
            b.on(x, -7.4f, -4.6f, 3.5f, 1, 3.5f, m.color);
            b.taper(x, -1.4f, -4.6f, 3.3f, 3.3f, 2.3f, 0.6f, 0.6f, 0xE23B3B);
            b.taper(x, -10.7f, -4.6f, 3, 3, 1.8f, 1.9f, 1.9f, 0x5A6276);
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
}
