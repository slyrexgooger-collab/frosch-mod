package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Parts that many auras use: walls of light, circles of pixels, small lights. The feet stand on 0, 0, 0. */
final class AuraKit {
    private AuraKit() {
    }

    /** Letters like the ones around an enchanting table. */
    static final Sprite[] LETTERS = {
            new Sprite("aaaa", "a...", "a.aa", "a..a", "...a"), new Sprite("a..a", ".aa.", "....", ".aa.", "a..a"), new Sprite(".a..", ".a..", ".aaa", "...a", "aaaa"),
            new Sprite("aa.a", "...a", "a..a", "a...", "a.aa"), new Sprite("..a.", "a.a.", "aaaa", "..a.", "..a."), new Sprite("aaa.", "..a.", ".aa.", "....", "aa.a"),
            new Sprite("a.a.", "a.a.", "a.aa", "a...", "aaa."), new Sprite("...a", ".aaa", ".a..", "aa..", "a..a")};

    /** Goes to a place on a circle: +z looks away from the player, y is the height. Needs a pop at the end. */
    static Brush at(Brush b, float degrees, float y, float r) {
        return b.push().turnY(degrees).move(0, y, r);
    }

    /** Light that stands on the ground: square columns that grow and sink. */
    static void wall(Brush b, float t, float r, float h, int color, float power) {
        int n = b.rough ? 12 : 24, low = alpha(color, power), none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n, e = a + 360f / n, y = h * (0.5f + 0.7f * noise(t * 0.8f + i * 5.3f, 7));
            b.quad(sin(a) * r, 0.2f, cos(a) * r, low, sin(e) * r, 0.2f, cos(e) * r, low, sin(e) * r, y, cos(e) * r, none, sin(a) * r, y, cos(a) * r, none);
        }
        b.light(false);
    }

    /** A pixel of light: two squares through each other, so it is seen from every side. */
    static void spark(Brush b, float x, float y, float z, float s, float turn, int color) {
        b.push().move(x, y, z).turnY(turn);
        b.pic(SMOOTH, s, s, color);
        b.turnY(90);
        b.pic(SMOOTH, s, s, color);
        b.pop();
    }

    /** Small lights that rise from the ground between two circles; with t running backwards they sink. */
    static void rise(Brush b, float t, int n, float r0, float r1, float h, float s, int c1, int c2, int seed) {
        b.bright(true);
        for (int i = b.rough ? n / 2 : 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.25f, 0.5f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + p * 40, r = lerp(r0, r1, rnd(seed + i * 7));
            float old = b.fade(Math.min(1, hill(p) * 2.5f));
            spark(b, sin(a) * r, p * h, cos(a) * r, s * (1 - p * 0.4f), a + t * 90, rnd(seed + i * 9) > 0.5f ? c1 : c2);
            b.unfade(old);
        }
        b.bright(false);
    }

    /** Soft light around a point: two squares that fade to their edges. Six times cheaper than {@link Brush#glow}. */
    static void gleam(Brush b, float x, float y, float z, float size, int rgb, float power) {
        int in = alpha(rgb, power), out = 0x01000000 | rgb & 0xFFFFFF;
        b.push().move(x, y, z).turnX(90).light(true);
        for (int i = 0; i < 2; i++) {
            b.disc(4, 0, 0, in, size / 2, out);
            b.turnZ(90);
        }
        b.light(false).pop();
    }

    static final int[] FIRE = {0xFFFBD6, 0xFFD23C, 0xFF8A1E, 0xE0340F, 0x64120A}, SOUL = {0xECFFFF, 0x86F7F2, 0x25BEDC, 0x1468B0, 0x0B2650},
            COPPER = {0xF6FFD8, 0xB4F548, 0x4AD338, 0x178F3C, 0x0A4022}, ENDER = {0xFFF0FF, 0xEBA6FF, 0xB44CF0, 0x6A1FB8, 0x2A0A50};

    /** A small soul that looks at you: its color and its eyes. */
    static final Sprite GHOST = new Sprite("..aaaa..", ".aaaaaa.", "aabaabaa", "aabaabaa", "aaaaaaaa", ".aabbaa.", ".aaaaaa.", "..a..a..");

    /** The colors of a flame around one color. */
    static int[] flame(int color) {
        return new int[]{mix(color, 0xFFFFFF, 0.85f), mix(color, 0xFFFFFF, 0.4f), color, mix(color, 0, 0.35f), mix(color, 0, 0.7f)};
    }

    /** A flame out of n boxes that rise, shrink and cool down. */
    static void fire(Brush b, float x, float y, float z, float size, float height, int n, float t, int seed, int[] colors) {
        b.bright(true).skin(SMOOTH);
        height *= 0.8f + 0.35f * noise(t * 3, seed + 400);
        for (int i = 0; i < n; i++) {
            float p = fract(t * 1.25f + i / (float) n + rnd(seed)), s = size * (1 - p * 0.86f) * Math.min(1, 0.6f + p * 3.4f);
            float lean = (noise(t * 1.6f - p, seed) - 0.5f) * size * 2 * p, side = (noise(t * 1.6f - p, seed + 90) - 0.5f) * size * 2 * p;
            float old = b.fade(p > 0.75f ? 1 - (p - 0.75f) * 3 : 1);
            b.push().move(x + lean, y + s * 0.6f + p * height, z + side).turnY(45 * i + t * 40);
            b.cube(0, 0, 0, s, s * 1.25f, s, ramp(colors, 0.1f + p * 0.8f));
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** Lightning from one point to another, with n - 1 corners. */
    static void bolt(Brush b, float x0, float y0, float z0, float x1, float y1, float z1, int n, float w, int seed, int color) {
        float wild = (Math.abs(x1 - x0) + Math.abs(y1 - y0) + Math.abs(z1 - z0)) / n * 0.7f, px = x0, py = y0, pz = z0;
        b.skin(SMOOTH);
        for (int i = 1; i <= n; i++) {
            float q = i / (float) n, e = i == n ? 0 : wild;
            float x = lerp(x0, x1, q) + (rnd(seed * 7 + i * 3) - 0.5f) * e, y = lerp(y0, y1, q) + (rnd(seed * 7 + i * 3 + 1) - 0.5f) * e * 0.7f, z = lerp(z0, z1, q) + (rnd(seed * 7 + i * 3 + 2) - 0.5f) * e;
            b.bright(true).bar(px, py, pz, x, y, z, w, 0xFFFFFF);
            b.bright(false).light(true).bar(px, py, pz, x, y, z, w * 2.8f, alpha(color, 0.3f));
            b.light(false);
            px = x;
            py = y;
            pz = z;
        }
        b.skin(GRAIN);
    }

    /** Streaks of wind that run around the body. */
    static void gusts(Brush b, float t, int n, float speed, int color, float power) {
        b.light(true);
        for (int i = 0; i < n; i++) {
            float life = fract(t * 0.4f + i / (float) n), turn = (float) Math.floor(t * 0.4f + i / (float) n) * 77 + i * 137 + t * speed, y = 3 + 23 * rnd(i * 7 + (int) Math.floor(t * 0.4f + i / (float) n) * 13), r = 15 + 4 * rnd(i + 3);
            for (int k = 0; k < 8; k++) {
                float u = k / 8f, v = u + 0.125f, a = turn + u * 110, e = turn + v * 110, y0 = y + 5 * u * u, y1 = y + 5 * v * v;
                int c0 = alpha(color, power * hill(life) * hill(u)), c1 = alpha(color, power * hill(life) * hill(v));
                b.quad(sin(a) * r, y0, cos(a) * r, c0, sin(e) * r, y1, cos(e) * r, c1, sin(e) * r, y1 + 0.6f, cos(e) * r, c1, sin(a) * r, y0 + 0.6f, cos(a) * r, c0);
            }
        }
        b.light(false);
    }

    /** Circles of pixels, for every radius. */
    private static final Sprite[] RINGS = new Sprite[30];

    static {
        for (int r = 2; r < RINGS.length; r++) RINGS[r] = new Sprite(r * 2).circle(r, 'a');
    }

    /** A circle one pixel wide on the ground; from far away a plain ring with fewer sides. */
    static void ring(Brush b, float y, float r, int color) {
        if (b.rough) b.disc(16, y, r - 0.5f, color, r + 0.5f, color);
        else RINGS[Math.max(2, Math.min(RINGS.length - 1, Math.round(r)))].lay(b, y, 1, color);
    }

    /** A circle that runs over the ground pixel by pixel and fades while p goes from 0 to 1. */
    static void ripple(Brush b, float y, float p, float from, float to, int color, float power) {
        if (p <= 0 || p >= 1) return;
        float old = b.fade(power * Math.min(1, p * 5) * (1 - p));
        ring(b, y, lerp(from, to, p), color);
        b.unfade(old);
    }

    /** Soft light on the ground, brightest under the feet. */
    static void pool(Brush b, float r, int color, float power) {
        b.light(true).disc(b.rough ? 8 : 16, 0.22f, 0, alpha(color, power), r, 0x01000000 | color & 0xFFFFFF);
        b.light(false);
    }
}
