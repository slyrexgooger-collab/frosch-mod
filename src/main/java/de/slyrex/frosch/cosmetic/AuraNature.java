package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.AuraKit.*;
import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Auras of plants and weather. The feet stand on 0, 0, 0. */
final class AuraNature {
    private AuraNature() {
    }

    // ---------- wind ----------

    /** What lies on the ground: a flower of four petals, a leaf. */
    private static final Sprite BLOSSOM = new Sprite("aa.aa", "aa.aa", "..b..", "aa.aa", "aa.aa"), LEAFLET = new Sprite("..aa.", "aaaa.", ".aaaa", "..ab.", "...b.");

    /** A warm wind carries petals or leaves upwards in a spiral. */
    static void sakura(Brush b, float t, Motion m) {
        // three tones and the light, then what is in the middle of the flower
        int[] c = m.palette(new int[]{0xFFA9CB, 0xFFDCE9, 0xF584B4, 0xFF9CC4, 0xFFE27A}, new int[]{0x59AE30, 0x86CC52, 0x3E8A22, 0x9BE27A, 0x2F6A1A}, new int[]{0xE6742A, 0xF5B93C, 0xB8402A, 0xFFA04A, 0x7A4420},
                new int[]{0xFFFFFF, 0xF1F4E4, 0xE2E8D8, 0xFFFFFF, 0xFFD23C}, new int[]{0xC9CEC2, 0xE4E6DE, 0x9EA596, 0xD8E0E8, 0x6E746A}, new int[]{0xD36BE0, 0x6FB04A, 0x96D06A, 0xE8A0F0, 0xFFE27A}, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.6f), mix(m.color, 0, 0.2f), m.color, mix(m.color, 0, 0.5f)});
        boolean petals = m.style == 0 || m.style == 3 || m.style > 4;
        for (int i = 0; i < (b.rough ? 5 : 12); i++) {
            at(b, i * 137.5f, 0.3f + i * 0.03f, 9 + 11 * rnd(i + 2)).turnY(i * 67);
            (petals ? BLOSSOM : LEAFLET).lay(b, 0, petals ? 0.8f : 1, c[i % 3], c[4]);
            b.pop();
        }
        b.bright(true);
        for (int i = 0; i < (b.rough ? 16 : 38); i++) {
            float p = fract(t * rnd(i, 0.13f, 0.22f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * 430, r = 12 + 6 * rnd(i * 7) + 3 * p, s = (petals ? 1.8f : 2.3f) + 1.1f * rnd(i + 2), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, 0.6f + p * 35, cos(a) * r).turnY(a + t * 80).turnX(70 * sin(t * 140 + i * 70)).turnZ(i * 70);
            b.pic(petals ? PETAL : LEAF, s, s, c[i % 3]);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        gusts(b, t, 3, 150, mix(c[3], 0xFFFFFF, 0.5f), 0.5f);
        pool(b, 20, c[3], 0.2f);
    }

    // ---------- winter ----------

    private static final Sprite SNOWY = new Sprite(44).skin(GRAIN).blob(0, 18, 3, 21, 'a'), FROST = new Sprite(44).fill((d, a) -> d > 9 && d < 22 && Math.abs(fract(a / 30) - 0.5f) < 0.9f / d * (1 + 3 * fract(d * 0.21f)) ? 'a' : 0);
    private static final int[] LIGHTS = {0xFF4A3A, 0xFFD23C, 0x4FA8FF, 0x5BE06A};

    static void winter(Brush b, float t, Motion m) {
        boolean storm = m.style == 1, frost = m.style == 2;
        if (!frost) SNOWY.lay(b, 0.3f, 1, 0xF4F9FF);
        switch (m.style) {
            case 1 -> gusts(b, t * 1.4f, 7, 330, 0xDDF0FF, 0.9f);
            case 2 -> {
                b.bright(true);
                FROST.lay(b, 0.3f, 1, 0xB0A8E0FF);
                // flowers of ice grow and melt again
                for (int i = 0; i < 9; i++) {
                    float p = fract(t * 0.14f + i / 9f), s = 0.95f * out(p * 2.2f), old = b.fade(p > 0.7f ? (1 - p) / 0.3f : 1);
                    at(b, i * 137, 0.3f, 10 + 9 * rnd(i + 3)).size(s);
                    FROST_FLOWER.cross(b, 0.8f, 0xEAF9FF, 0x9FDCFF, 0x6FB8F0);
                    b.flat(FLAKE, 0.1f + i * 0.03f, 9, 0xBFE9FF);
                    b.pop();
                    b.unfade(old);
                }
                b.bright(false);
            }
            case 3 -> {
                b.skin(GEM);
                for (int i = 0; i < (b.rough ? 6 : 9); i++) {
                    float a = i * 40 + 14 * rnd(i), h = 6 + 8 * rnd(i + 7);
                    at(b, a, 0, 16 + 2.5f * rnd(i + 2)).turnY(i * 30).turnX(14 * rnd(i + 5) - 4);
                    b.taper(0, 0, 0, 3.4f, 3.4f, h, 0, 0, i % 2 == 0 ? 0xA9D8F7 : 0x86BFEF);
                    if (!b.rough) b.taper(1.7f, 0, 1, 2, 2, h * 0.45f, 0, 0, 0xD3EEFF);
                    b.pop();
                }
                b.skin(GRAIN);
            }
            case 4 -> {
                for (int i = 0; i < 5; i++) {
                    at(b, i * 72 + 20, 0.3f, 17);
                    if (i % 2 == 1) b.size(0.8f);
                    tree(b, t, i);
                    b.pop();
                }
                for (int i = 0; i < (b.rough ? 0 : 3); i++) {
                    at(b, i * 72 + 56, 0.3f, 15.5f).turnY(i * 40);
                    b.on(0, 0, 0, 3, 2.4f, 3, LIGHTS[i]).on(0, 0, 0, 0.7f, 2.45f, 3.05f, 0xFFF6D8).on(0, 0, 0, 3.05f, 2.5f, 0.7f, 0xFFF6D8).cube(0, 2.8f, 0, 1.2f, 0.7f, 1.2f, 0xFFF6D8);
                    b.pop();
                }
            }
            default -> {
                for (int i = 0; i < 6; i++) {
                    at(b, i * 60 + 20 * rnd(i), 0.3f, 14.5f + 2 * rnd(i + 4)).turnY(i * 50);
                    b.on(0, 0, 0, 4.4f, 1.1f, 3.2f, 0xF2F8FF);
                    if (i % 2 == 0) b.on(0.4f, 1.1f, 0, 2.6f, 0.9f, 2, 0xFFFFFF);
                    b.pop();
                }
            }
        }
        flakes(b, storm ? t * 2.4f : t, storm ? 46 : 28, storm ? 150 : 50);
        wall(b, t, 20, 6, 0x9FD4FF, 0.22f);
    }

    private static final Sprite FROST_FLOWER = new Sprite("..a..", "a.b.a", ".aba.", "..c..", "b.c.b", ".bcb.", "..c..");

    /** Flakes sink around the body; wind turns them further on their way down. */
    private static void flakes(Brush b, float t, int n, float wind) {
        b.bright(true);
        for (int i = b.rough ? n / 2 : 0; i < n; i++) {
            float p = fract(t * rnd(i + 100, 0.14f, 0.24f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * wind, r = 13 + 8 * rnd(i * 11), s = 1.1f + 1.3f * rnd(i * 13), old = b.fade(Math.min(1, hill(p) * 3));
            at(b, a, 36 - p * 35, r).turnY(t * 60).turnZ(t * 80 + i * 40);
            b.pic(FLAKE, s, s, 0xFFFFFF);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** A small spruce with lights that blink. */
    private static void tree(Brush b, float t, int i) {
        b.on(0, 0, 0, 1.4f, 1.6f, 1.4f, 0x5A3D22);
        for (int k = 0; k < 3; k++) {
            float w = 6 - k * 1.7f, y = 1.4f + k * 2.4f;
            b.on(0, y, 0, w, 2, w, k % 2 == 0 ? 0x2F6B3A : 0x377A44).on(0, y + 2, 0, w - 0.9f, 0.4f, w - 0.9f, 0xF4F9FF);
        }
        b.bright(true).skin(SMOOTH).cube(0, 9.4f, 0, 1.3f, 0xFFE27A);
        for (int k = 0; k < (b.rough ? 0 : 6); k++) {
            float w = k < 3 ? 3.1f : 2.3f, y = k < 3 ? 2.3f : 4.7f;
            b.push().turnY(k * 120 + (k < 3 ? 20 : 70) - (k * 120 + (k < 3 ? 20 : 70)) % 90).move((k % 3 - 1) * w * 0.5f, y, w);
            b.pic(SMOOTH, 0.8f, 0.8f, (int) (t * 1.6f + k + i) % 3 == 0 ? 0xFFFFFF : LIGHTS[(k + i) % 4]);
            b.pop();
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- northern lights ----------

    /** Curtains of light out of square columns that wave around the body. */
    static void aurora(Brush b, float t, Motion m) {
        // for each of the three curtains: color below and above
        int[] c = m.palette(new int[]{0x3CFFA0, 0x2FC8FF, 0x35E8D8, 0x8F6BFF, 0x5FA8FF, 0xE86BFF}, new int[]{0xB06BFF, 0xFF6BD0, 0x7A6BFF, 0xD06BFF, 0xFF7AC0, 0x8F6BFF}, new int[]{0xFF4A5A, 0xFF8A3C, 0xFF3A78, 0xB03AFF, 0xFF7A3C, 0xFFD23C},
                new int[]{0x8FE8FF, 0x4F8CFF, 0xDDF8FF, 0x6FB8FF, 0x5FA8FF, 0xBFA8FF}, new int[]{0xFFC04A, 0xFF6A5A, 0xFF8A4A, 0xE05AA8, 0xFFE07A, 0xFF9A4A}, null, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.5f), mix(m.color, 0xFFFFFF, 0.3f), m.color, m.color, mix(m.color, 0, 0.3f)});
        b.light(true);
        int n = b.rough ? 18 : 34;
        for (int layer = 0; layer < 3; layer++) {
            float r = 15 + layer * 3, turn = t * (9 - layer * 7) + layer * 50;
            for (int i = 0; i < n; i++) {
                float a = 360f * i / n, e = a + 360f / n, on = 0.45f * smooth(0.55f + 0.6f * sin(a * 2 + t * 31 + layer * 120)) * (0.75f + 0.25f * sin(a * 11 + t * 160));
                if (on < 0.03f) continue;
                float q = r + 1.9f * sin(a * 3 + t * 50 + layer * 70) + 1.1f * sin(a * 5 - t * 77), next = r + 1.9f * sin(e * 3 + t * 50 + layer * 70) + 1.1f * sin(e * 5 - t * 77);
                // whole pixels, so the edges are steps
                float low = Math.round(2.5f + layer * 2 + 2.6f * sin(a * 2 + t * 36 + layer * 90)), high = low + Math.round(15 + 7 * sin(a * 3 - t * 42 + layer * 40)), mid = lerp(low, high, 0.35f);
                int c0 = c != null ? c[layer * 2] : hue(i / (float) n + t * 0.05f), c1 = c != null ? c[layer * 2 + 1] : hue(i / (float) n + t * 0.05f + 0.15f);
                float x0 = sin(a + turn) * q, z0 = cos(a + turn) * q, x1 = sin(e + turn) * next, z1 = cos(e + turn) * next;
                int bottom = alpha(c0, on), middle = alpha(mix(c0, c1, 0.45f), on * 0.55f), top = 0x01000000 | c1;
                b.quad(x0, low, z0, bottom, x1, low, z1, bottom, x1, mid, z1, middle, x0, mid, z0, middle);
                b.quad(x0, mid, z0, middle, x1, mid, z1, middle, x1, high, z1, top, x0, high, z0, top);
            }
        }
        b.light(false).bright(true);
        // small stars
        for (int i = 0; i < (b.rough ? 5 : 14); i++) Props.glint(b, sin(i * 137.5f) * (13 + 9 * rnd(i)), 3 + 33 * rnd(i + 5), cos(i * 137.5f) * (13 + 9 * rnd(i)), 2.4f, t, i + 340, 0xE4FFF4);
        int g = c != null ? c[0] : hue(t * 0.05f);
        for (int i = 0; i < 3; i++) ripple(b, 0.35f + i * 0.05f, fract(t * 0.2f + i / 3f), 8, 22, g, 0.7f);
        b.bright(false);
        pool(b, 19, g, 0.25f);
    }

    // ---------- meadow ----------

    /** Small plants: 'a' and 'b' are the petals and their middle, 'c' and 'd' a light and a dark green. */
    static final Sprite GRASS = new Sprite("....c..", "c...c..", "c.d.c.d", "c.d.c.d", ".cd.cd.", ".cdccd."), DAISY = new Sprite(".aaa.", "aabaa", ".aaa.", "..c..", "..cd.", ".dc..", "..c.."),
            TULIP = new Sprite(".a.a.", ".aaa.", ".aab.", "..c..", "d.c.d", ".dcd.", "..c.."), ORCHID = new Sprite("aa.a.", ".ba..", "a.aba", "..c.a", "..c..", "d.c.d", ".dcd."),
            BUSH = new Sprite("..cc..d..", ".cccc.dd.", "ccccccdd.", "dccccccdd", ".dcccccdd", "..dddddd.", "...dd...."), PAD = new Sprite("..cccc..", ".cccccc.", "ccdccdcc", "cccd....", "cccd....", "ccdccdcc", ".cccccc.", "..cccc..");

    /** Lights in the evening, and what grows under them. */
    static void fireflies(Brush b, float t, Motion m) {
        // the light, then petals, their middle and two greens
        int[] c = m.palette(new int[]{0xCBFF4A, 0xFFFFFF, 0xFFD23C, 0x63B94A, 0x3F8A38}, new int[]{0xFFE45A, 0xFFE45A, 0xFFF6B8, 0x5E7A3E, 0x3F5A2C}, new int[]{0x6FC8FF, 0x3FA8FF, 0xE4F6FF, 0x4BA58A, 0x2C7466},
                new int[]{0xFF9CCB, 0xFFAFD2, 0xFFF2A8, 0x79BE58, 0x4A8F40}, new int[]{0xFFB45A, 0xD03A30, 0xF4ECE0, 0x6E9A4C, 0x4C7038}, new int[]{0xF6ECFF, 0xE9D3F7, 0x8E5FA6, 0xDDE0A6, 0xB9BE85},
                new int[]{m.color, mix(m.color, 0xFFFFFF, 0.35f), 0xFFFFFF, 0x63B94A, 0x3F8A38});
        for (int i = b.rough ? 7 : 0; i < 14; i++) {
            at(b, i * 137.5f, 0, 12 + 6.5f * rnd(i + 30)).turnY(i * 50).turnX(3 * wave(t + i * 0.2f, 0.3f)).size(0.8f + 0.3f * rnd(i + 8));
            plant(b, t, m.style, i, c);
            b.pop();
        }
        for (int i = 0; i < (b.rough ? 9 : 16); i++) {
            float a = t * 26 * rnd(i, 0.5f, 1.2f) + i * 137, r = 12 + 7 * rnd(i + 5) + 2 * wave(t + i, 0.2f), y = 4 + 30 * rnd(i + 9) + 3 * wave(t + i * 0.4f, 0.17f), on = smooth(0.5f + 0.9f * wave(t + rnd(i + 2) * 5, 0.4f));
            at(b, a, y, r).turnY(90);
            b.bright(true).skin(SMOOTH).cube(0, 0, -0.5f, 0.9f, 0.9f, 0.9f, mix(mix(c[0], 0, 0.7f), mix(c[0], 0xFFFFFF, 0.55f), on)).bright(false).skin(GRAIN);
            if (!b.rough) b.cube(0, 0, 0.4f, 0.8f, 0.7f, 0.9f, 0x2C2A24);
            b.pop();
            if (on > 0.15f) gleam(b, sin(a) * r, y, cos(a) * r, 5.5f, c[0], on * 0.8f);
        }
        pool(b, 20, c[0], 0.2f);
    }

    /** What grows under the lights. */
    private static void plant(Brush b, float t, int style, int i, int[] c) {
        boolean first = i % 2 == 0;
        switch (style) {
            case 1 -> {
                if (i % 3 == 0) {
                    BUSH.cross(b, 0.9f, 0, 0, c[3], c[4]);
                    // the lights sit in the leaves
                    b.bright(true);
                    for (int k = 0; k < 4 && !b.rough; k++) if (wave(t + rnd(i + k) * 4, 0.35f) > -0.2f) spark(b, 3.4f * (rnd(i * 3 + k) - 0.5f), 2 + 3.6f * rnd(i * 5 + k), 3.4f * (rnd(i * 7 + k) - 0.5f), 0.9f, 45, c[0]);
                    b.bright(false);
                } else if (i % 3 == 1) PAD.lay(b, 0.3f + i * 0.02f, 0.8f, 0, 0, 0x5C9A3E, 0x3D7A2C);
                else GRASS.cross(b, 1, 0, 0, c[3], c[4]);
            }
            case 4 -> {
                if (first) mushroom(b, i % 4 == 0, c);
                else GRASS.cross(b, 0.9f, 0, 0, c[3], c[4]);
            }
            case 5 -> {
                if (first) {
                    b.on(0, 0, 0, 2.4f, 0.7f, 2.4f, 0x8C7F9A).bright(true).skin(SMOOTH).on(0, 0.7f, 0, 1.1f, 7, 1.1f, 0xFFF9F0).bright(false).skin(GRAIN);
                } else {
                    b.on(0, 0, 0, 1.3f, 3.4f, 1.3f, 0x6A4A72).on(0, 3.4f, 0, 2.6f, 2.2f, 2.6f, c[2]).on(0, 5.6f, 0, 1.4f, 0.8f, 1.4f, c[1]);
                }
            }
            default -> (first ? style == 2 ? ORCHID : style == 3 ? TULIP : DAISY : GRASS).cross(b, 1, i % 4 == 0 && style == 0 ? 0xFFE24A : c[1], c[2], c[3], c[4]);
        }
    }

    /** A red one with white dots, or a flat brown one. */
    static void mushroom(Brush b, boolean red, int[] c) {
        b.on(0, 0, 0, 1.6f, 2.4f, 1.6f, 0xE2D6C2);
        if (!red) {
            b.on(0, 2.4f, 0, 5, 1.2f, 5, 0x9A7456);
            return;
        }
        b.on(0, 2.2f, 0, 4.4f, 1.6f, 4.4f, c[1]).on(0, 3.8f, 0, 3, 0.9f, 3, mix(c[1], 0xFFFFFF, 0.1f));
        for (int k = 0; k < 4 && !b.rough; k++) {
            b.push().turnY(k * 90).move(k % 2 - 0.5f, 3, 2.23f);
            b.pic(SMOOTH, 1, 1, c[2]);
            b.pop();
        }
    }

    // ---------- roses ----------

    /** The front of a flower: a rose that opens, and the seeds of a sunflower. */
    private static final String[] ROSE = {".aab.", "abbca", "acdba", "bcdca", ".bcb."}, SEEDS = {".aba.", "ababa", "babab", "ababa", ".aba."};
    private static final Sprite ROSE_BUSH = new Sprite("..aa....", ".caacaa.", "cccccaac", "caaccccc", ".aacdddd", "..dddd.."), ROSE_LEAF = new Sprite(".a.", "aab", "aab", ".b.");

    /** Two vines with roses wind up around the body. */
    static void roses(Brush b, float t, Motion m) {
        // petals: light, normal, dark, inside; then stem, leaf and dark leaf
        int[] c = m.palette(new int[]{0xFF5A6A, 0xD9203A, 0xA3122A, 0x6E0A1C, 0x4A7A34, 0x5FA848, 0x3C7A34}, new int[]{0x4A4650, 0x2C2932, 0x1C1A22, 0x0C0B10, 0x3A4030, 0x4C5A3E, 0x2E3828},
                new int[]{0xFFE0F2, 0xF5B0DC, 0xDE86C2, 0xB85C9A, 0x4A7A34, 0x63AE4C, 0x3C7A34}, new int[]{0xFFE75A, 0xFFC91E, 0xE09A12, 0x6A4420, 0x4F8A2E, 0x66B03C, 0x3F7E2A},
                new int[]{0xFFFFFF, 0xF1EEE6, 0xD6D2C4, 0xB5B09C, 0x4A7A34, 0x63AE4C, 0x3C7A34}, new int[]{0x8FD4FF, 0x3F9DF0, 0x2469C8, 0x143E8A, 0x3A7A5C, 0x4FA880, 0x2F6E54},
                new int[]{0xFFF3B0, 0xF7C93A, 0xC98A1E, 0x8A5A10, 0xB98A2E, 0xE8C050, 0xA87A20}, new int[]{mix(m.color, 0xFFFFFF, 0.45f), m.color, mix(m.color, 0, 0.3f), mix(m.color, 0, 0.55f), 0x4A7A34, 0x5FA848, 0x3C7A34});
        boolean sun = m.style == 3;
        int n = b.rough ? 7 : 12;
        for (int s = 0; s < 2; s++) {
            float px = 0, py = 0, pz = 0;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, a = s * 180 + u * 370 + t * 9, r = 15.5f - 1.5f * u + 0.7f * wave(t + u * 2 + s, 0.23f), y = 0.4f + u * 22 + 0.5f * wave(t + u * 3, 0.31f), x = sin(a) * r, z = cos(a) * r;
                if (i > 0) b.skin(WOOD).bar(px, py, pz, x, y, z, 1.1f - 0.5f * u, i % 2 == 0 ? c[4] : mix(c[4], 0xFFFFFF, 0.12f));
                b.skin(GRAIN);
                at(b, a, y, r);
                if (i % 3 == 1) {
                    b.move(0, 0, 0.5f).turnX(-12).size(0.85f + 0.12f * wave(t + i * 0.37f, 0.3f));
                    rose(b, sun, c);
                } else if (i > 0 && !b.rough) for (int k = -1; k <= 1; k += 2) {
                    b.push().turnZ(k * 58 + 20 * rnd(i)).turnX(-24 + 8 * wave(t + i * 0.3f, 0.5f)).move(0, 0.4f, 0);
                    ROSE_LEAF.stand(b, 1, c[5], c[6]);
                    b.pop();
                }
                b.pop();
                px = x;
                py = y;
                pz = z;
            }
        }
        // small bushes, and petals that fell down
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            at(b, i * 90 + 20, 0, 17).turnY(i * 40);
            ROSE_BUSH.cross(b, 0.8f, c[1], 0, c[5], c[6]);
            b.pop();
        }
        b.bright(true);
        for (int i = b.rough ? 8 : 0; i < 18; i++) {
            float p = fract(t * rnd(i, 0.12f, 0.2f) + rnd(i * 3)), a = i * 137.5f + p * 200, r = 12 + 7 * rnd(i + 9), s = 1.6f + rnd(i), old = b.fade(Math.min(1, hill(p) * 3));
            at(b, a, 32 - p * 31.6f, r).turnY(t * 70).turnX(t * 90 + i * 50).turnZ(i * 60);
            b.pic(PETAL, s, s, c[i % 3]);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        if (m.style == 1) rise(b, t, 14, 12, 18, 20, 1.3f, 0x2A2730, 0x4A4654, 210);
        pool(b, 19, c[m.style == 1 ? 0 : 1], 0.25f);
    }

    /** A flower that looks to +z, about five wide. */
    private static void rose(Brush b, boolean sun, int[] c) {
        if (!b.rough) b.cube(0, 0, -0.2f, 3, 3, 0.6f, c[6]);
        b.cube(0, 0, 0.5f, 5, sun ? 2 : 3, 1, c[1]).cube(0, 0, 0.5f, sun ? 2 : 3, 5, 0.96f, c[1]);
        if (sun) b.push().turnZ(45).cube(0, 0, 0.4f, 4.6f, 1.8f, 0.9f, c[0]).cube(0, 0, 0.4f, 1.8f, 4.6f, 0.86f, c[0]).pop();
        b.cube(0, 0, 1, 3.2f, 3.2f, sun ? 0.8f : 1.8f, sun ? c[3] : c[2]);
        if (!b.rough) b.pixels(sun ? SEEDS : ROSE, -1.6f, -1.6f, sun ? 1.43f : 1.94f, 0.64f, 0, sun ? c[3] : c[0], sun ? 0x8E6232 : c[1], c[2], c[3]);
    }

    // ---------- bubbles ----------

    /** One side of a bubble: its edge, a strong and a weak shine. */
    private static final Sprite FILM = new Sprite(".aaaa.", "abb..a", "ab...a", "a....a", "a...ca", ".aaaa.");
    private static final String[] SLIME = {"a..a", "a..a", "....", ".a.."};
    private static final Sprite FIN = new Sprite("a.", "aa", "a.");

    /** Square bubbles rise, wobble and burst. */
    static void bubbles(Brush b, float t, Motion m) {
        // two colors that flow into each other, the water on the ground
        int[] c = m.palette(new int[]{0x8FE4FF, 0xFFB8F2, 0x9BE8FF}, new int[]{0x5FD0F0, 0x3F8CE8, 0x3FA8E8}, new int[]{0xFFC23A, 0xFFA01E, 0xF5A623}, new int[]{0x8BE07A, 0x5CBF52, 0x6FCF5C}, new int[]{0xFF9A2E, 0xFF5A1E, 0xFF6A1E}, null, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.5f), m.color});
        for (int i = 0; i < (b.rough ? 7 : 11); i++) {
            float p = fract(t * rnd(i, 0.12f, 0.21f) + rnd(i * 3)), pop = part(p, 0.94f, 1), a = i * 137.5f + 40 * sin(p * 360 + i * 40), s = (2.4f + 3 * rnd(i + 5)) * Math.min(1, 0.15f + p * 8), old = b.fade(1 - pop);
            int color = c == null ? hue(i / 13f + t * 0.05f) : mix(c[0], c[1], 0.5f + 0.5f * wave(t * 0.4f + i * 0.21f, 0.5f));
            at(b, a, 1.5f + s / 2 + p * (22 + 9 * rnd(i + 2)), 12.5f + 6 * rnd(i + 9)).turnY(i * 40 + t * 20).turnX(8 * wave(t + i, 0.3f));
            b.bright(true);
            if (pop > 0) {
                // it bursts into drops
                for (int k = 0; k < 8; k++) spark(b, (k % 2 - 0.5f) * s * (1 + pop), (k / 2 % 2 - 0.5f) * s * (1 + pop), (k / 4 - 0.5f) * s * (1 + pop), 0.9f, 0, mix(color, 0xFFFFFF, 0.6f));
            } else {
                float w = 0.08f * wave(t + i * 0.3f, 0.9f);
                b.size(1 + w, 1 - w, 1 + w);
                if (i % 3 == 0 || m.style == 3 || m.style == 4) inside(b, t, m.style, i, s, color);
                bubble(b, s, color, m.style >= 2 && m.style <= 4 ? 0.34f : 0.16f);
            }
            b.bright(false).pop();
            b.unfade(old);
        }
        b.bright(true);
        int water = c == null ? hue(t * 0.05f) : c[2];
        for (int i = 0; i < (b.rough ? 1 : 2); i++) ripple(b, 0.3f + i * 0.06f, fract(t * 0.3f + i / 2f), 7, 21, mix(water, 0xFFFFFF, 0.25f), 0.9f);
        b.bright(false);
        pool(b, 20, water, 0.3f);
    }

    private static void bubble(Brush b, float s, int color, float power) {
        b.skin(SMOOTH).cube(0, 0, 0, s, alpha(color, power)).skin(GRAIN);
        int edge = alpha(mix(color, 0xFFFFFF, 0.35f), 0.8f);
        for (int k = 0; k < (b.rough ? 0 : 5); k++) {
            b.push();
            if (k == 4) b.turnX(-90);
            else b.turnY(k * 90);
            b.move(0, 0, s / 2 + 0.03f);
            FILM.hang(b, s / 6, edge, 0xFFFFFF, alpha(0xFFFFFF, 0.6f));
            b.pop();
        }
    }

    /** Who sits in a bubble: a fish, a bee, or it is a slime or a drop of lava. */
    private static void inside(Brush b, float t, int style, int i, float s, int color) {
        if (b.rough || style != 1 && style < 2 || style > 4) return;
        b.push().size(s / 5);
        switch (style) {
            case 1 -> {
                int body = i % 2 == 0 ? 0xFF8A2E : 0xFFD84A;
                b.cube(0, 0, 0.2f, 0.9f, 1.8f, 2.4f, body).cube(0, 0, 0.4f, 0.96f, 1.86f, 0.6f, 0xFFFFFF);
                b.push().move(0, 0, -1).turnY(90 + 24 * wave(t + i, 1.6f)).move(0.5f, 0, 0);
                FIN.hang(b, 0.7f, body);
                b.pop();
            }
            case 2 -> AuraMobs.bee(b.size(0.7f), t, i);
            default -> {
                b.cube(0, 0, 0, 2.8f, style == 3 ? mix(color, 0, 0.18f) : color);
                for (int k = 0; k < 2; k++) {
                    b.push().turnY(k * 180);
                    b.pixels(SLIME, -1.2f, -1.2f, 1.43f, 0.6f, 0, style == 3 ? 0x23451E : 0xFFF3B0);
                    b.pop();
                }
            }
        }
        b.pop();
    }
}
