package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Masks.*;

/** Glasses, headsets and everything that glows in front of the eyes. The measures are explained in {@link Masks}. */
final class Glasses {
    private Glasses() {
    }

    // ---------- parts ----------

    /** The two arms of a pair of glasses: from the front along the side of the head, with a hook behind the ears. */
    private static void arms(Brush b, float y, float h, int color) {
        for (int s = -1; s <= 1; s += 2) {
            b.box(s > 0 ? 3.6f : -4.4f, y, -0.5f, 0.8f, h, 5, color);
            if (!b.rough) b.box(s > 0 ? 3.62f : -4.38f, y - 0.75f, -1, 0.76f, 0.75f + h, 0.5f, color);
        }
    }

    /**
     * Two lines of light on a glass, a strong one and a weak one. They rest at the upper left, and every few seconds
     * they run over it in steps of one pixel. rows is the picture of the glass: every sign but a dot belongs to it.
     *
     * @param falls the lines go down to the right and stay on the dark glass, otherwise they go down to the left
     */
    static void gleam(Brush b, String[] rows, boolean falls, float x, float y, float z, float s, float t, float power) {
        int w = rows[0].length(), h = rows.length, way = w + h + 2, at = ((falls ? h : 3) + (int) (part(fract(t / 5), 0.84f, 1) * way)) % way;
        b.bright(true);
        for (int j = 0; j < h; j++) for (int k = 0; k < 2; k++) {
            int i = (falls ? at - h + 1 + j : at - j) + (falls ? k * 2 : k * -2);
            if (i >= 0 && i < w && rows[j].charAt(i) != '.') tile(b, x + i * s, y + (h - 1 - j) * s, z, s, s, alpha(0xFFFFFF, k == 0 ? power : power * 0.4f));
        }
        b.bright(false);
    }

    // ---------- glasses ----------

    private static final String[] SHADE = {
            "aaaaaaa",
            "bbbbbbb",
            ".ccccc.",
            "..ddd.."};
    /** Frame, its upper edge, and the glass from the top to the bottom. */
    private static final int[] SHADES_BLACK = {0x14161D, 0x343A49, 0xEB0B0C10, 0xEB0B0C10, 0xE6101218, 0xE6101218},
            SHADES_GOLD = {0xE9A92E, 0xFFE08A, 0xEB2E1A0C, 0xE64E2E12, 0xE07E4F1C, 0xE0B0782C},
            SHADES_PINK = {0xFF5FAE, 0xFFB9DC, 0xE66E1748, 0xE09B2A68, 0xD8CF4F92, 0xD8F58ABD},
            SHADES_GALAXY = {0x2B1D55, 0x7A5BD6, 0xF0100A28, 0xF01D1145, 0xF0321A68, 0xF0502788},
            SHADES_SUNSET = {0xF3F0EA, 0xFFFFFF, 0xEB5A2C8E, 0xEBC43C80, 0xEBF5683C, 0xEBFFC23A};

    /** The famous ones made of pixels. */
    static void shades(Brush b, float t, Motion m) {
        int c = m.color;
        int[] p = m.palette(SHADES_BLACK, SHADES_GOLD, SHADES_BLACK, SHADES_PINK, new int[]{0x14161D, 0x343A49, alpha(mix(c, 0, 0.72f), 0.9f), alpha(mix(c, 0, 0.55f), 0.88f), alpha(mix(c, 0, 0.35f), 0.85f), alpha(c, 0.85f)},
                SHADES_BLACK, SHADES_GALAXY, SHADES_SUNSET);
        if (m.style == 5) {
            // they float down from above, stay for a while and leave again
            float q = fract(t / 9) * 9, away = 1 - out(q / 1.6f) + in((q - 8.4f) / 0.6f);
            b.move(0, Math.round(away * 18) * 0.5f, 0);
            b.fade(1 - part(away, 0.75f, 1));
        }
        b.skin(m.style == 1 ? METAL : SMOOTH);
        b.box(-4.6f, 4.25f, 3.6f, 9.2f, 0.5f, 1.15f, p[0]).box(-4.6f, 4.75f, 3.6f, 9.2f, 0.25f, 1.15f, p[1]);
        arms(b, 4.25f, 0.75f, p[0]);
        b.skin(SMOOTH);
        for (int s = 0; s < 2; s++) {
            float x = s == 0 ? -4 : 0.5f;
            b.pixels(SHADE, x, 2.25f, 4.1f, 0.5f, 0.5f, p[2], p[3], p[4], p[5]);
            b.bright(true);
            // a rainbow that flows to the side
            if (m.style == 2) for (int i = 0; i < 7; i++) {
                int up = Math.max(0, Math.abs(i - 3) - 1);
                tile(b, x + i * 0.5f, 2.25f + up * 0.5f, 4.62f, 0.5f, 2 - up * 0.5f, alpha(hue((i + s * 8) / 15f - t * 0.12f), 0.85f));
            }
            if (m.style == 6) for (int i = 0; i < 4; i++) {
                float star = hill(fract(t * 0.35f + rnd(i + s * 9)));
                tile(b, x + 0.5f + (i * 5 + s) % 6 * 0.5f, 3.25f + (i + s) % 2 * 0.5f - i / 3 * 0.5f, 4.62f, 0.5f, 0.5f, alpha(i % 2 == 0 ? 0xFFFFFF : 0xFFB8F0, star));
            }
            b.bright(false);
            if (!b.rough && m.style != 6) gleam(b, SHADE, true, x, 2.25f, 4.64f, 0.5f, t, m.style == 2 ? 0.75f : 1);
        }
    }

    private static final String[] RIM = {
            "..bbb..",
            ".b...a.",
            "a.....a",
            "a.....a",
            "a.....a",
            ".a...c.",
            "..ccc.."}, LENS = {
            "..aaa..",
            ".aaaaa.",
            "bbbbbbb",
            "bbbbbbb",
            "bbbbbbb",
            ".ccccc.",
            "..ccc.."}, SPIRAL = {
            "..aaa..",
            ".a...a.",
            "a.aa..a",
            "a.a.a.a",
            "a.a...a",
            "...aaa.",
            "......."}, SCAR = {
            "..a",
            ".a.",
            "aaa",
            "..a",
            ".a."};
    /** Rim with its light and dark side, then the glass from the top to the bottom. */
    private static final int[] ROUND_GOLD = {0xE0A030, 0xFFD978, 0xB87818, 0x5AC8ECFF, 0x4AA8DCFF, 0x4A8CC8FF}, ROUND_SILVER = {0xAEB6C4, 0xF2F5FA, 0x767F90, 0x50E8F4FF, 0x40D0E4F8, 0x40B0CCE8},
            ROUND_WIZARD = {0x1D1B22, 0x4A4754, 0x100F14, 0x44E4F2FF, 0x36D0E4F8, 0x36B0CCE8}, ROUND_ROSE = {0xE89A8C, 0xFFD2C4, 0xB86A60, 0x90FF9AC0, 0x86FF7FAE, 0x86F0609A},
            ROUND_BRASS = {0xB06A38, 0xEBB070, 0x74401E, 0x86FFD27A, 0x86F0A848, 0x86D07A2C}, ROUND_HYPNO = {0x2A2440, 0x6A5C98, 0x181426, 0xF4FFFFFF, 0xF4F6F0FF, 0xF4E6DCFA};

    static void round(Brush b, float t, Motion m) {
        int c = m.color, steampunk = 5, hypno = 6;
        int[] p = m.palette(ROUND_GOLD, ROUND_SILVER, ROUND_WIZARD, ROUND_ROSE, new int[]{0x23262E, 0x4C515E, 0x14161B, alpha(mix(c, 0xFFFFFF, 0.3f), 0.6f), alpha(c, 0.55f), alpha(mix(c, 0, 0.25f), 0.55f)}, ROUND_BRASS, ROUND_HYPNO);
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 2 - 1.75f;
            b.pixels(RIM, x, 1.75f, 4.05f, 0.5f, 0.6f, p[0], p[1], p[2]);
            b.bright(true).pixels(LENS, x, 1.75f, 4.3f, 0.5f, 0, p[3], p[4], p[5]);
            if (m.style == hypno) b.push().move(s * 2, 3.5f, 0).turnZ(-s * t * 160).size(0.86f, 0.86f, 1).pixels(SPIRAL, -1.75f, -1.75f, 4.32f, 0.5f, 0, 0x7B2FE0).pop();
            b.bright(false);
            if (!b.rough) gleam(b, LENS, false, x, 1.75f, 4.36f, 0.5f, t, m.style == hypno ? 0.5f : 0.85f);
        }
        b.box(-0.5f, 3.75f, 4.1f, 1, 0.5f, 0.6f, p[0]);
        arms(b, 3.75f, 0.5f, p[0]);
        if (m.style == 2) {
            // broken and mended with tape, and the famous scar
            b.box(-0.35f, 3.6f, 4.05f, 0.7f, 0.8f, 0.75f, 0xEDE6D2);
            b.pixels(SCAR, 1.25f, 5.25f, 4.08f, 0.5f, 0, 0xD8584A);
        }
        if (m.style == steampunk) {
            // a small gear turns at the side
            b.skin(METAL).push().move(3.9f, 5, 4.7f).turnZ(t * 45);
            for (int i = 0; i < 4; i++) b.push().turnZ(i * 45).cube(0, 0, 0.02f * i, 2.5f, 0.6f, 0.35f, i % 2 == 0 ? p[0] : p[2]).pop();
            b.cube(0, 0, 0.15f, 1, 1, 0.5f, p[1]).pop();
        }
    }

    private static final String[] HEART_RIM = {
            ".bb.ab.",
            "b..a..a",
            "b.....a",
            ".a...a.",
            "..a.a..",
            "...a..."}, HEART_LENS = {
            ".aa.aa.",
            "aaaaaaa",
            "bbbbbbb",
            ".bbbbb.",
            "..ccc..",
            "...c..."}, STAR_RIM = {
            "...b...",
            "..b.a..",
            "bb...aa",
            ".a...a.",
            "..a.a..",
            ".a.a.a.",
            ".aa.aa."}, STAR_LENS = {
            "...a...",
            "..aaa..",
            "aaaaaaa",
            ".bbbbb.",
            "..bbb..",
            ".ccccc.",
            ".cc.cc."}, CRACK = {
            "...a...",
            "..a....",
            "...a...",
            "..a....",
            "...a..."};

    /** Rim, light edge and three tones of colored glass, all from one color. */
    private static int[] tinted(int c) {
        return new int[]{mix(c, 0, 0.25f), mix(c, 0xFFFFFF, 0.5f), alpha(mix(c, 0xFFFFFF, 0.35f), 0.8f), alpha(c, 0.77f), alpha(mix(c, 0, 0.2f), 0.77f)};
    }

    /** Glasses in the shape of hearts that beat, or of stars, or of frogs. Small ones float up from them. */
    static void hearts(Brush b, float t, Motion m) {
        int stars = 3, frogs = 4, broken = 7;
        int[] p = tinted(m.pick(0xF5386C, 0xFF8CCB, 0x3F88F5, 0xFFC02A, 0x4ADE80, hue(t * 0.12f), m.color, 0x3E3546));
        String[] rim = m.style == stars ? STAR_RIM : HEART_RIM, glass = m.style == stars ? STAR_LENS : HEART_LENS;
        float beat = m.style == broken ? 1 : 1 + 0.07f * Math.max(0, wave(t, 1.3f)), low = m.style == stars ? 1.75f : 2;
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, 3.5f, 4).size(beat).move(-1.75f, low - 3.5f, 0);
            if (m.style == frogs) {
                b.box(0, 0.5f, 0.1f, 3.5f, 2, 0.6f, 0x4ADE80).box(0.25f, 0, 0.1f, 3, 0.5f, 0.55f, 0x1F9D58);
                b.box(0, 2.5f, 0.1f, 1.25f, 0.5f, 0.6f, 0x8CFAB4).box(2.25f, 2.5f, 0.1f, 1.25f, 0.5f, 0.6f, 0x8CFAB4);
                b.pic(FROG, 0, 0, 3.5f, 3, 0.73f, 0xFFFFFF);
                if (blinks(t, 5)) for (int i = 0; i < 2; i++) tile(b, 0.25f + i * 2, 2, 0.76f, 1, 0.75f, 0x36C06A);
            } else {
                b.pixels(rim, 0, 0, 0.1f, 0.5f, 0.6f, p[0], p[1]);
                b.bright(true).pixels(glass, 0, 0, 0.35f, 0.5f, 0, p[2], p[3], p[4]);
                if (m.style == broken) b.pixels(CRACK, 0, 0.5f, 0.38f, 0.5f, 0, 0xFF3F5E);
                b.bright(false);
                if (!b.rough) gleam(b, glass, false, 0, 0, 0.4f, 0.5f, t, 0.8f);
            }
            b.pop();
        }
        int frame = m.style == frogs ? 0x1F9D58 : p[0];
        b.box(-0.5f, 3.75f, 4.1f, 1, 0.5f, 0.5f, frame);
        arms(b, 3.75f, 0.5f, frame);
        b.bright(true);
        for (int i = 0; i < (b.rough ? 2 : 5); i++) {
            float q = fract(t * 0.35f + i / 5f), s = i % 2 == 0 ? 1 : -1, old = b.fade(hill(q) * 1.6f);
            // broken hearts sink down, all others go up
            b.push().move(s * (2.4f + 2.6f * q) + 0.6f * wave(t + i, 0.6f), m.style == broken ? 2.5f - q * 6 : 4.5f + q * 7, 5 + q);
            if (m.style == frogs) b.pic(FROG, 1.9f, 1.6f, 0xFFFFFF);
            else b.pic(m.style == stars ? STAR : HEART, 1.6f, m.style == stars ? 1.6f : 1.4f, i % 2 == 0 ? p[1] : mix(p[1], 0xFFFFFF, 0.5f));
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    // ---------- headsets ----------

    /** One pixel high and one wide, for the lights that move over a visor. The first column is at the left edge. */
    private static final int COLUMNS = 14;

    /**
     * A band of dark glass around the front of the head with something that glows on it: a light that runs to and fro,
     * a sight, a wave of sound, falling signs or a sunset.
     */
    static void visor(Brush b, float t, Motion m) {
        int c = m.pick(m.color, 0x35E6FF, 0xFF2A2A, 0xB44CFF, 0x38FF5A, 0xFF7A3C, m.color), l = mix(c, 0xFFFFFF, 0.55f), scanner = 2, sound = 3, matrix = 4, sunset = 5;
        boolean white = m.style == 6;
        int frame = white ? 0xE6EAF2 : 0x3A4152, edge = white ? 0xFFFFFF : 0x566078, dark = white ? 0xAEB6C6 : 0x232836;
        b.skin(METAL).box(-4.7f, 5, 0.8f, 9.4f, 0.5f, 4.1f, edge).box(-4.7f, 2, 0.8f, 9.4f, 0.5f, 4.1f, frame);
        b.skin(SMOOTH).box(-4.5f, 2.5f, 1, 9, 2.5f, 3.6f, 0x0B0E15).box(-3.5f, 2.55f, 4.6f, 7, 2.4f, 0.25f, 0x11151F);
        for (int s = -1; s <= 1; s += 2) {
            // the ear pieces with a ring of light
            b.skin(METAL).box(s > 0 ? 3.7f : -5.1f, 2.25f, -1.75f, 1.4f, 3, 2.75f, frame).box(s > 0 ? 3.7f : -4.9f, 1.75f, -1.25f, 1.2f, 4, 1.75f, dark);
            b.push().turnY(s * 90).skin(SMOOTH).bright(true);
            if (!b.rough) b.pixels(RING, s * 0.375f - 1, 2.75f, 5.13f, 0.5f, 0, l);
            tile(b, s > 0 ? -4.5f : 1, 3.5f, 4.53f, 3.5f, 0.5f, mix(c, 0, 0.35f));
            b.bright(false).pop();
        }
        if (!b.rough) strap(b, 3, 1.5f, -1.75f, dark);
        b.bright(true);
        float x = -3.5f, z = 4.88f;
        if (m.style == sunset) sunset(b, t, x, z);
        else if (m.style == matrix) signs(b, t, x, z);
        else if (m.style == sound) for (int i = 0; i < 9; i++) {
            // bars that jump, each with a dot that falls down slowly after it
            float loud = 0.35f + 0.65f * cos((i - 4) * 20), h = 0.25f + 0.25f * (int) (8 * loud * noise(t * 7, i * 3 + 20)), top = 0.25f * (int) (9 * loud * noise(t * 1.6f, i * 3 + 21));
            tile(b, x + 0.125f + i * 0.75f, 2.7f, z, 0.5f, h, c);
            tile(b, x + 0.125f + i * 0.75f, 2.7f + Math.max(h, top), z, 0.5f, 0.125f, l);
        }
        else if (m.style == 1) sight(b, t, z, c, l);
        else {
            tile(b, x, 3.5f, z, 7, 0.5f, mix(c, 0, 0.45f));
            // the light leaves a trail behind it
            float pos = fract(t * (m.style == scanner ? 0.55f : 0.4f)) * 2, way = pos < 1 ? 1 : -1;
            int at = (int) ((pos < 1 ? pos : 2 - pos) * COLUMNS * 0.999f);
            for (int i = 0; i < 6; i++) {
                int k = at - (int) way * i;
                if (k >= 0 && k < COLUMNS) tile(b, x + k * 0.5f, i < 2 ? 3 : 3.5f, z + 0.03f, 0.5f, i < 2 ? 1.5f : 0.5f, alpha(i == 0 ? 0xFFFFFF : l, 1 - i * 0.16f));
            }
            halo(b, x + at * 0.5f + 0.25f, 3.75f, z + 0.3f, 6, c, 0.6f);
        }
        b.bright(false);
    }

    private static final String[] RING = {
            ".aa.",
            "a..a",
            "a..a",
            ".aa."}, CORNERS = {
            "aa....aa",
            "a......a",
            "........",
            "a......a",
            "aa....aa"};

    /** What a pilot sees: a frame that follows something, numbers that change and a horizon that tilts. */
    private static void sight(Brush b, float t, float z, int c, int l) {
        float x = Math.round(3 * wave(t, 0.13f)) * 0.5f;
        b.pixels(CORNERS, x - 1, 3.125f, z, 0.25f, 0, l);
        tile(b, x - 0.125f, 3.625f, z, 0.25f, 0.25f, 0xFFFFFF);
        tile(b, -3.25f, 3.75f + 0.25f * Math.round(wave(t, 0.21f)), z, 1.25f, 0.125f, c);
        tile(b, 2, 3.75f - 0.25f * Math.round(wave(t, 0.21f)), z, 1.25f, 0.125f, c);
        for (int i = 0; i < 4; i++) {
            float w = 0.25f * Math.round(1 + 4 * noise(t * 1.5f, i));
            tile(b, i < 2 ? -3.25f : 3.25f - w, i % 2 == 0 ? 4.375f : 2.875f, z, w, 0.25f, mix(c, 0, 0.3f));
        }
    }

    /** Green signs fall down over the glass; the first one of each column is white. */
    private static void signs(Brush b, float t, float x, float z) {
        for (int i = 0; i < COLUMNS; i++) {
            int head = (int) (fract(t * (0.55f + 0.5f * rnd(i)) + rnd(i + 50)) * 9);
            for (int k = 0; k < 4; k++) {
                int row = head - k;
                // now and then a sign is missing, so it looks like writing
                if (row < 0 || row > 4 || rnd(i * 7 + row * 3 + (int) (t * 3)) < 0.18f) continue;
                tile(b, x + i * 0.5f + 0.06f, 4.45f - row * 0.48f, z, 0.38f, 0.38f, k == 0 ? 0xE8FFE8 : mix(0x38FF5A, 0x06300F, k * 0.28f));
            }
        }
    }

    /** A pixel sun that sinks behind stripes of evening light. */
    private static void sunset(Brush b, float t, float x, float z) {
        int[] sky = {0x3A1A78, 0x8A2A92, 0xE0407A, 0xFF7A3C, 0xFFC23A};
        for (int i = 0; i < 5; i++) tile(b, x, 4.45f - i * 0.48f, z, 7, 0.48f, sky[i]);
        float run = fract(t * 0.5f) * 0.48f;
        for (int i = 0; i < 3; i++) tile(b, x, 2.53f + i * 0.48f + run, z + 0.02f, 7, 0.1f, 0xA03A1A78);
        tile(b, -1, 2.55f, z + 0.04f, 2, 1.25f, 0xFFF2B0);
        tile(b, -0.75f, 3.8f, z + 0.04f, 1.5f, 0.25f, 0xFFF2B0);
        for (int i = 0; i < 2; i++) tile(b, -1, 2.75f + i * 0.5f, z + 0.06f, 2, 0.12f, 0xFF7A3C);
    }

    /** The screen of the headset is 16 x 6 small pixels, its lower left corner is at -4, 2.25. */
    private static final String[] HEARTS = {
            ".aa.aa....aa.aa.",
            "abaaaaa..abaaaaa",
            "aaaaaaa..aaaaaaa",
            ".aaaaa....aaaaa.",
            "..aaa......aaa..",
            "...a........a..."}, SMILE = {
            "................",
            "................",
            "bb.a........a.bb",
            "bb.a........a.bb",
            "....aaaaaaaa....",
            "................"}, INVADER = {
            "..a...a..",
            "...aaa...",
            "..a.a.a..",
            ".aaaaaaa.",
            ".a.....a."}, INVADER_WALKS = {
            "..a...a..",
            "a..aaa..a",
            "aaa.a.aaa",
            "..aaaaa..",
            "..a...a.."};
    /** Case, its edges, straps, light, screen. */
    private static final int[] VR_FROG = {0x4ADE80, 0x8CFAB4, 0x1F9D58, 0xD9FFE4, 0x0E2418}, VR_HEARTS = {0xFF9CCB, 0xFFD3E8, 0xC2578C, 0xFFFFFF, 0x2B0F1E}, VR_LOADING = {0x8D97A8, 0xC3CBD8, 0x3C4452, 0x56C8FF, 0x0D1420},
            VR_ARCADE = {0x3B2A78, 0x6A4FC0, 0x1E1540, 0xFFD23C, 0x0B0718}, VR_RETRO = {0xD8D0BA, 0xF2ECDA, 0x7A7264, 0xB0304A, 0x9BBC0F};

    /** A box in front of the eyes. The others see on its screen what is going on in there. */
    static void vr(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.5f), frog = 2;
        int[] p = m.palette(new int[]{0xE4E8F0, 0xFFFFFF, 0x2A2D38, c, 0x0D1018}, new int[]{0x23262F, 0x3D424F, 0x15171D, c, 0x07080C}, VR_FROG, VR_HEARTS, VR_LOADING, VR_ARCADE, VR_RETRO);
        b.skin(SMOOTH).box(-4.25f, 2, 3.5f, 8.5f, 3.5f, 0.75f, p[2]);
        b.box(-4.5f, 2, 4.25f, 9, 3.5f, 2.25f, p[0]).box(-4.25f, 1.75f, 4.5f, 8.5f, 4, 1.75f, p[1]);
        b.bright(true).box(-4.56f, 2.05f, 5.1f, 9.12f, 3.4f, 0.4f, p[3]);
        tile(b, -4, 2.25f, 6.52f, 8, 3, p[4]);
        b.push().move(-4, 2.25f, 6.55f);
        switch (m.style) {
            case 0, 1 -> look(b, t, l, m.style == 1);
            case 2 -> b.pixels(SMILE, 0, 0, 0, 0.5f, 0, 0x4ADE80, 0xFF9DB0);
            case 3 -> {
                float beat = 1 + 0.12f * Math.max(0, wave(t, 1.2f));
                b.move(4, 1.5f, 0).size(beat * 0.86f).pixels(HEARTS, -4, -1.5f, 0, 0.5f, 0, 0xFF3F74, 0xFFD3E8);
            }
            case 4 -> loading(b, t, p[3]);
            case 5 -> {
                // two of them march to the side and back, and somebody shoots at them
                int step = (int) (t * 2) % 8;
                float x = 0.5f * (step < 4 ? step : 8 - step), shot = fract(t * 0.8f);
                for (int i = 0; i < 2; i++) b.pixels(step % 2 == 0 ? INVADER : INVADER_WALKS, x + i * 3, 1.25f, 0, 0.3125f, 0, i == 0 ? 0x54FF7A : 0xFF5CD0);
                tile(b, 3.6f - x, 0.25f, 0, 0.8f, 0.4f, 0x56C8FF);
                tile(b, 3.9f - x, 0.65f + 1.9f * shot, 0, 0.2f, 0.4f, 0xFFF2B0);
            }
            default -> {
                // the first video game: two bats and a ball
                float x = 1 - Math.abs(fract(t * 0.33f) * 2 - 1), y = 1 - Math.abs(fract(t * 0.47f) * 2 - 1);
                int ink = 0x0F380F;
                tile(b, 0.5f, 0.25f + 0.25f * Math.round(y * 6), 0, 0.25f, 1, ink);
                tile(b, 7.25f, 0.25f + 0.25f * Math.round((0.8f * y + 0.1f) * 6), 0, 0.25f, 1, ink);
                tile(b, 0.75f + 0.25f * Math.round(x * 24), 0.25f + 0.25f * Math.round(y * 8), 0, 0.25f, 0.25f, ink);
                for (int i = 0; i < 4 && !b.rough; i++) tile(b, 3.9f, 0.2f + i * 0.75f, 0, 0.2f, 0.4f, 0x306230);
            }
        }
        b.pop().bright(false);
        strap(b, 3, 1.5f, 4, p[2]);
        if (m.style == frog) for (int s = -1; s <= 1; s += 2) {
            // the eyes of the frog sit on top
            b.box(s * 2.75f - 1.25f, 5.5f, 4.5f, 2.5f, 1.75f, 1.75f, p[0]);
            tile(b, s * 2.75f - 0.75f, 5.75f, 6.28f, 1.5f, 1.25f, blinks(t, 9) ? p[2] : 0xF4FFE8);
            if (!blinks(t, 9)) tile(b, s * 2.75f - (s > 0 ? 0.75f : 0), 5.75f, 6.31f, 0.75f, 1, p[4]);
        }
        if (b.rough) return;
        // the strap over the head, and speakers at the ears
        b.box(-0.75f, 5.25f, 3.5f, 1.5f, 3, 0.9f, p[2]).box(-0.75f, 7.5f, -4.2f, 1.5f, 0.75f, 7.7f, p[2]).box(-0.7f, 4, -4.4f, 1.4f, 4.2f, 0.8f, p[2]);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 4 : -5, 2.25f, -1.25f, 1, 2.5f, 2, p[0]);
    }

    /** Two eyes on a screen that look around and blink; happy ones are bent. */
    private static void look(Brush b, float t, int color, boolean happy) {
        float x = 0.5f * Math.round(1.6f * wave(t, 0.17f));
        boolean smile = happy && fract(t * 0.12f) > 0.6f;
        for (int s = 0; s < 2; s++) {
            float at = 1.25f + s * 4 + x;
            if (blinks(t, 3)) tile(b, at, 1.25f, 0, 1.5f, 0.25f, color);
            else if (smile) {
                tile(b, at, 1.5f, 0, 1.5f, 0.5f, color);
                tile(b, at - 0.5f, 1, 0, 0.5f, 0.5f, color);
                tile(b, at + 1.5f, 1, 0, 0.5f, 0.5f, color);
            } else {
                tile(b, at, 0.5f, 0, 1.5f, 2, color);
                tile(b, at + 0.25f, 1.75f, 0.03f, 0.5f, 0.5f, 0xFFFFFF);
            }
        }
        // a line runs over the screen
        tile(b, 0, 0.125f * (int) (24 * fract(t * 0.4f)), 0.05f, 8, 0.125f, alpha(color, 0.3f));
    }

    /** A bar that fills up with a few stops, then a tick. */
    private static void loading(Brush b, float t, int color) {
        float p = fract(t / 6) * 1.25f;
        if (p > 1) {
            for (int i = 0; i < 6; i++) tile(b, 2.5f + i * 0.5f, i < 2 ? 1 - i * 0.5f : i * 0.5f - 0.5f, 0, 0.5f, 0.75f, 0x5CFF8A);
            return;
        }
        tile(b, 0.75f, 0.5f, 0, 6.5f, 1, mix(color, 0, 0.6f));
        tile(b, 1, 0.75f, 0.03f, 0.25f * (int) (24 * smooth(p) * (0.9f + 0.1f * noise(p * 6, 2))), 0.5f, color);
        for (int i = 0; i < 3; i++) tile(b, 3 + i * 0.75f, 2, 0, 0.5f, 0.5f, (int) (t * 4) % 4 > i ? 0xFFFFFF : mix(color, 0, 0.6f));
    }

    // ---------- burning and glowing eyes ----------

    /** Four sides around the way to the front, w wide, that go from one color to another one. */
    private static void beam(Brush b, float w, float from, float to, int c0, int c1) {
        float r = w / 2;
        for (int i = 0; i < 4; i++) {
            b.push().turnZ(i * 90);
            b.quad(-r, r, from, c0, r, r, from, c0, r, r, to, c1, -r, r, to, c1);
            b.pop();
        }
    }

    /** Beams out of the eyes that fade away after three blocks. */
    static void laser(Brush b, float t, Motion m) {
        int bolts = 1, lightning = 2, spiral = 3;
        int c = m.pick(0xFF2020, 0x2CFF38, 0x2A80FF, 0xAE30FF, hue(t * 0.25f), m.color), light = mix(c, 0xFFFFFF, 0.6f);
        float len = 46, solid = 30, p = 0.85f + 0.3f * noise(t * 22, 3);
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.8f, 3.5f, 4.2f).turnY(-s * 0.7f).turnX(0.4f);
            if (m.style == bolts) {
                // short shots one after the other
                for (int i = 0; i < 4; i++) {
                    float at = fract(t * 1.1f + i / 4f + (s > 0 ? 0.125f : 0)) * len, old = b.fade((len - at) / 12);
                    b.box(-0.3f, -0.3f, at, 0.6f, 0.6f, 5, light).light(true).box(-0.65f, -0.65f, at - 0.4f, 1.3f, 1.3f, 5.8f, alpha(c, 0.5f)).light(false);
                    b.unfade(old);
                }
            } else {
                if (m.style == spiral) b.turnZ(t * 200);
                float core = m.style == lightning ? 0.2f : 0.3f * p;
                beam(b, core, 0, solid, light, light);
                beam(b, core, solid, len, light, alpha(light, 0.01f));
                b.light(true);
                for (int i = 0; i < 2; i++) {
                    float w = (i == 0 ? 0.75f : 1.35f) * p, a = i == 0 ? 0.55f : 0.22f;
                    beam(b, w, 0, solid, alpha(c, a), alpha(c, a));
                    beam(b, w, solid, len, alpha(c, a), alpha(c, 0.01f));
                }
                b.light(false);
                // something runs along the beam
                for (int i = 0; i < (b.rough ? 1 : 4); i++) {
                    float at = fract(t * 0.9f + i / 4f + s * 0.1f) * (len - 8), old = b.fade((len - at) / 16);
                    if (m.style == spiral) b.push().turnZ(i * 90 + at * 14).box(0.75f, -0.3f, at, 0.6f, 0.6f, 0.6f, mix(c, 0xFFFFFF, 0.35f)).pop();
                    else b.box(-0.25f, -0.25f, at, 0.5f, 0.5f, 3, 0xFFFFFF);
                    b.unfade(old);
                }
                if (m.style == lightning && !b.rough) jump(b, t, s, solid);
            }
            b.pop();
            b.box(s * 2 - 1, 3, 3.6f, 2, 1, 0.65f, mix(c, 0xFFFFFF, 0.8f));
            halo(b, s * 2, 3.5f, 4.5f, 5.5f, c, 0.4f * p);
        }
        b.bright(false);
    }

    /** Lightning that jumps along a beam in corners, a new one ten times a second. */
    private static void jump(Brush b, float t, int s, float len) {
        int seed = (int) (t * 10) * 13 + s;
        float x = 0, y = 0;
        for (int i = 0; i < 6; i++) {
            float x2 = i == 5 ? 0 : 0.5f * Math.round(rnd(seed + i, -3.4f, 3.4f)), y2 = i == 5 ? 0 : 0.5f * Math.round(rnd(seed + i + 60, -3.4f, 3.4f));
            b.bar(x, y, i * len / 6, x2, y2, (i + 1) * len / 6, 0.25f, 0xBFE4FF);
            x = x2;
            y = y2;
        }
    }

    /** From the inside to the tips. */
    private static final int[] FROST = {0xFFFFFF, 0xD8F6FF, 0x9ADFFF, 0x5AA8E8, 0x2E5C9C}, ENDER = {0xFFF0FF, 0xF0A8FF, 0xC850F0, 0x7A1FB0, 0x35084F};
    /** How high the flames over an eye burn, from the inner column to the outer one. */
    private static final float[] BLAZE = {1.4f, 2.6f, 3.8f, 3, 1.6f};

    /** Eyes on fire. The flames are columns of pixels that grow and shrink in steps, like the fire of the game. */
    static void flames(Brush b, float t, Motion m) {
        int c = m.color, frost = 5, rainbow = 6;
        int[] p = m.palette(new int[]{0xFFFFFF, mix(c, 0xFFFFFF, 0.6f), c, mix(c, 0, 0.3f), mix(c, 0, 0.6f)}, Props.FIRE, Props.SOUL, Props.TOXIC, ENDER, FROST, Props.FIRE);
        float down = m.style == frost ? -1 : 1;
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s * 2 - 1, 3, 3.6f, 2, 1, 0.75f, p[0]);
            for (int i = 0; i < 5; i++) {
                if (m.style == rainbow) {
                    int h = hue(i / 5f + t * 0.3f + s * 0.1f);
                    p = new int[]{0xFFFFFF, mix(h, 0xFFFFFF, 0.5f), h, mix(h, 0, 0.2f), mix(h, 0, 0.4f)};
                }
                float high = Math.max(1, Math.round(BLAZE[i] * (0.6f + 0.7f * noise(t * 7, i * 3 + s * 40 + 60)) * 2)) * 0.5f, y = 3.5f + down * 0.5f;
                float x = s * (1.25f + i * 0.5f) - 0.25f;
                // the lower part is light, the middle has the main color, the dark tip bends outwards and stays behind when the head turns
                for (int k = 0; k < 3; k++) {
                    float h = k == 0 ? high * 0.4f : k == 1 ? high * 0.35f : high * 0.25f;
                    if (k == 2 && high < 1.5f) break;
                    b.box(x + s * k * 0.25f + m.swayX * k * 0.5f, down > 0 ? y : y - h, 3.6f, 0.5f, h, 0.95f - k * 0.12f - 0.02f * i, p[k + 1]);
                    y += down * h;
                }
            }
            // sparks
            for (int i = 0; i < 2 && !b.rough; i++) {
                float q = fract(t * 0.8f + i / 2f + rnd(s + 5)), old = b.fade(1 - q);
                b.cube(s * (2 + i * 0.8f + q) + 0.4f * wave(t + i, 0.9f), 3.5f + down * (1.5f + 4 * q), 4.5f, 0.4f, p[1 + i]);
                b.unfade(old);
            }
            halo(b, s * 2.1f, 3.7f, 4.7f, 6, p[2], 0.3f);
        }
        b.bright(false);
    }

    private static final String[] ENDER_EYE = {"aba"}, DRAGON_EYE = {
            "aa....",
            "aaab..",
            ".aabaa",
            "..abaa"};

    /** The eyes of an enderman. Now and then they jump a little to the side, and small purple pixels fly around them. */
    static void ender(Brush b, float t, Motion m) {
        int angry = 2, dragon = 4, c = m.pick(0xD94CFF, 0x3DF56A, 0xFF3048, 0x3FE4F0, 0xE060FF, m.color, 0xF4F8FF), pupil = m.pick(0x9A00E0, 0x0F9A3C, 0xA00018, 0x1488C0, 0x1A0428, mix(c, 0, 0.4f), 0xD8E4F8);
        float turn = fract(t / 4.6f) * 4.6f;
        int jump = turn < 0.32f ? (int) (turn * 12.5f) % 4 : 0;
        float x = jump == 1 ? 1 : jump == 2 ? -0.5f : 0, y = jump == 2 ? 0.5f : 0, shake = m.style == angry ? 0.12f * wave(t, 9) : 0;
        boolean shut = blinks(t, 14);
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            // a dark edge, so that they can be seen on every skin
            tile(b, s * 2.375f - 1.875f, 2.5f, 4.06f, 3.75f, m.style == dragon ? 2.75f : 2, 0xD8100A16);
            b.bright(true);
            if (shut) tile(b, s * 2.5f - 1.5f, 3.375f, 4.1f, 3, 0.25f, pupil);
            else if (m.style == dragon) b.push().size(s, 1, 1).pixels(DRAGON_EYE, 0.875f, 2.875f, 4.05f, 0.5f, 0.35f, c, pupil).pop();
            else {
                b.pixels(ENDER_EYE, s * 2.5f - 1.5f + x + shake, 3 + y, 4.05f, 1, 0.35f, c, pupil);
                if (jump > 0) b.pixels(ENDER_EYE, s * 2.5f - 1.5f - x, 3 - y, 4.1f, 1, 0, alpha(c, 0.35f), alpha(pupil, 0.35f));
            }
            halo(b, s * 2.5f, 3.5f, 4.5f, 6, c, 0.3f);
            b.bright(false);
        }
        if (m.style == angry) {
            // the mouth stands open, like the one of an enderman somebody has looked at
            tile(b, -3, 0.25f, 4.07f, 6, 1.5f, 0x0B070E);
            for (int i = 0; i < 6 && !b.rough; i++) tile(b, -2.75f + i, i % 2 == 0 ? 1.25f : 0.25f, 4.1f, 0.5f, 0.5f, 0xE8DCF0);
        }
        b.bright(true);
        for (int i = 0; i < (b.rough ? 2 : 7); i++) {
            // they come from outside and vanish in the eyes
            float q = fract(t * 0.55f + rnd(i)), a = rnd(i + 9 + (int) (t * 0.55f + rnd(i)) * 7) * 360, r = 7 * (1 - smooth(q)), old = b.fade(hill(q) * 1.5f);
            b.cube(sin(a) * r * 1.1f, 3.5f + cos(a) * r * 0.8f, 5 + 2.5f * (1 - q), 0.5f * (1 - 0.5f * q), i % 2 == 0 ? c : mix(c, 0, 0.35f));
            b.unfade(old);
        }
        b.bright(false);
    }

    private static final String[] PAPER = {
            "aaaaaaaaaaaaaaaaaa",
            "a......aaaa......a",
            "a......abba......a",
            "a......abba......a",
            "a......b..b......a",
            "bbbbbbbb..bbbbbbbb"}, WINDOW = {
            "aaaaaa",
            "bbbbbb",
            "bbbbbb",
            "bbbbbb"};

    /** The paper glasses of a cinema: one eye sees red, the other one blue. */
    static void glasses3d(Brush b, float t, Motion m) {
        int c = m.color, popcorn = 3, glitch = 4;
        int paper = m.pick(0xF6F4EE, 0x22242C, 0xF6F4EE, 0xFFFFFF, 0x191B22, 0x22242C), left = m.pick(0xFF2038, 0xFF2038, 0x28E05A, 0xFF2038, 0xFF2038, c), right = m.pick(0x18C8FF, 0x18C8FF, 0xFF3CD0, 0x2A6BFF, 0x18C8FF, mix(~c & 0xFFFFFF, 0xFFFFFF, 0.2f));
        int low = mix(paper, m.style == popcorn ? 0xE03038 : 0x8088A0, m.style == popcorn ? 1 : 0.28f);
        b.skin(SMOOTH);
        if (m.style == glitch) {
            // the picture falls apart into its two colors
            boolean wild = noise(t * 3, 8) > 0.62f;
            float x = wild ? 0.25f * Math.round(rnd((int) (t * 14), -4, 4)) : 0.25f, y = wild ? 0.25f * Math.round(rnd((int) (t * 14) + 90, -1.4f, 1.4f)) : 0;
            b.bright(true);
            b.pixels(PAPER, -4.5f - x, 2 + y, 4.66f, 0.5f, 0, alpha(left, 0.75f), alpha(left, 0.75f));
            b.pixels(PAPER, -4.5f + x, 2 - y, 4.7f, 0.5f, 0, alpha(right, 0.75f), alpha(right, 0.75f));
            b.bright(false);
        }
        b.pixels(PAPER, -4.5f, 2, 4.1f, 0.5f, 0.5f, paper, low);
        for (int s = -1; s <= 1; s += 2) {
            int glass = s < 0 ? left : right;
            b.bright(true).pixels(WINDOW, s < 0 ? -4 : 1, 2.5f, 4.35f, 0.5f, 0, alpha(mix(glass, 0xFFFFFF, 0.25f), 0.8f), alpha(glass, 0.75f)).bright(false);
            if (!b.rough) gleam(b, WINDOW, false, s < 0 ? -4 : 1, 2.5f, 4.4f, 0.5f, t + (s < 0 ? 0 : 0.12f), 0.55f);
            // the arms are cut out of the same paper
            float x = s > 0 ? 3.6f : -4.4f;
            b.box(x, 3.25f, 1, 0.8f, 1, 3.5f, paper).box(x + 0.02f, 3.5f, -1, 0.76f, 0.75f, 2, low);
            if (!b.rough) b.box(x + 0.04f, 2.5f, -1.5f, 0.72f, 1.5f, 0.5f, paper);
        }
        if (m.style == popcorn && !b.rough) for (int i = 0; i < 4; i++) {
            // somebody eats popcorn
            float q = fract(t * 0.5f + i / 4f), up = 4 * q * (1 - q) * 6, at = rnd(i + (int) (t * 0.5f + i / 4f) * 5, -1, 1);
            b.push().move(at * 5 * q, -1 + up - 2 * q, 6 + q).turnZ(300 * q).cube(0, 0, 0, 0.9f, 0.9f, 0.6f, 0xFFF3C8).cube(0.3f, 0.3f, 0.1f, 0.6f, 0.5f, 0.7f, 0xFFD868).pop();
        }
    }

    private static final String[] GOGGLES = {
            "..aaaaaaaaaaaaaa..",
            ".a..............a.",
            "a................a",
            "a................a",
            "a................a",
            "b................b",
            ".b....bbbbbb....b.",
            "..bbbb......bbbb.."}, POOL = {
            "..aaaaaaaaaaaaaa..",
            ".aaaaaaaaaaaaaaaa.",
            ".aaaaaaaaaaaaaaaa.",
            ".aaaaaaaaaaaaaaaa.",
            ".aaaaaaaaaaaaaaaa.",
            ".aaaaaaaaaaaaaaaa.",
            "..aaaa......aaaa..",
            ".................."};

    /** A mask for diving with a snorkel. In one of them the water is on the inside, and so is a fish. */
    static void diver(Brush b, float t, Motion m) {
        int aquarium = 4, c = m.pick(0xFFC81E, 0x2A2E38, 0xFF6FAE, 0x2E8CFF, 0x2A3A4A, m.color, 0xD88A2A), light = mix(c, 0xFFFFFF, 0.35f), rubber = m.style == 6 ? 0x6E4020 : 0x1C2029;
        b.skin(SMOOTH);
        b.pixels(GOGGLES, -4.5f, 1.5f, 3.6f, 0.5f, 1.4f, light, c);
        b.bright(true).pixels(POOL, -4.5f, 1.5f, 4.6f, 0.5f, 0, m.style == aquarium ? 0x30B8ECFF : 0x40A0E4FF);
        if (m.style == aquarium) {
            // the water stands lower on one side when the head turns
            for (int i = 0; i < 4; i++) {
                float h = 1.75f + 0.25f * Math.round(1.4f * wave(t - i * 0.2f, 0.4f) + m.swayX * (i - 1.5f) * 2);
                tile(b, -4 + i * 2, 2.5f, 4.64f, 2, h, 0x902E8CFF);
                tile(b, -4 + i * 2, 2.5f + h, 4.66f, 2, 0.25f, 0xC0D8F4FF);
            }
            float way = fract(t * 0.11f) * 2, x = -3.25f + 0.25f * Math.round((way < 1 ? way : 2 - way) * 22), f = way < 1 ? 1 : -1, y = 2.75f + 0.25f * Math.round(1 + wave(t, 0.35f));
            tile(b, x - 0.5f, y, 4.68f, 1, 0.75f, 0xFF7A1E);
            tile(b, x - 0.125f, y, 4.7f, 0.25f, 0.75f, 0xFFFFFF);
            tile(b, x - f * 0.75f - 0.125f, y + (wave(t, 3) > 0 ? 0 : 0.25f), 4.68f, 0.25f, 0.5f, 0xFF7A1E);
            tile(b, x + f * 0.375f - 0.125f, y + 0.375f, 4.72f, 0.25f, 0.25f, 0x14181C);
        }
        b.bright(false);
        if (!b.rough) gleam(b, POOL, false, -4.5f, 1.5f, 4.76f, 0.5f, t, 0.75f);
        // the pocket for the nose, straps and the snorkel
        b.box(-1.25f, 1.25f, 3.6f, 2.5f, 1.25f, 1.9f, c);
        strap(b, 2.75f, 1.25f, 3.6f, rubber);
        b.box(-1, 0.25f, 3.6f, 5.75f, 0.75f, 1.3f, rubber).box(4.5f, 0.27f, 1.75f, 1, 0.71f, 1.85f, rubber);
        b.box(4.5f, 0.98f, 1.75f, 1, 8.5f, 1, c).box(4.4f, 8.5f, 1.65f, 1.2f, 0.5f, 1.2f, 0xFFFFFF).box(4.35f, 9.4f, 1.6f, 1.3f, 0.75f, 1.3f, 0xFF5A2A);
        if (b.rough) return;
        b.box(4.35f, 3, 1.6f, 1.3f, 0.75f, 1.3f, rubber);
        if (m.style == 6) for (int i = 0; i < 8; i++) tile(b, i < 6 ? -3.25f + i * 1.2f : i == 6 ? -4.4f : 4, i < 6 ? 5.1f : 3.1f, 5.03f, 0.4f, 0.3f, 0xFFE0A0);
        b.bright(true);
        for (int i = 0; i < 5; i++) {
            // a breath every four seconds
            float q = part(fract(t / 4) * 4, 0.12f * i, 1.6f + 0.2f * i), size = 0.6f + rnd(i, 0, 0.7f), old = b.fade(hill(q) * 2);
            b.push().move(5 + 0.6f * wave(t + i * 0.3f, 0.8f) + (i - 2) * 0.3f, 10.5f + q * 6, 2.25f).pic(BUBBLE, size, size, 0xFFFFFF).pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    // ---------- the robot ----------

    /** What the robot shows: 13 x 11 pixels. a is the color of the screen, b is lighter, c is red. */
    private static final String[][] EMOTES = {{
            ".............",
            "..bb.....bb..",
            ".a..a...a..a.",
            ".............",
            ".............",
            "..a.......a..",
            "...a.....a...",
            "....aaaaa....",
            "............."}, {
            ".............",
            "..bb.........",
            "..aa.........",
            "..aa....aaaa.",
            ".............",
            "..a.......a..",
            "..aaaaaaaaa..",
            "...aa...aa...",
            "....aaaaa...."}, {
            "..ccc...ccc..",
            ".cbccc.ccccc.",
            ".cbccccccccc.",
            ".ccccccccccc.",
            "..ccccccccc..",
            "...ccccccc...",
            "....ccccc....",
            ".....ccc.....",
            "......c......"}, {
            ".aaa.....aaa.",
            "a...a...a...a",
            "a.b.a...a.b.a",
            "aaaaaaaaaaaaa",
            "aaaaaaaaaaaaa",
            "a.aaaaaaaaa.a",
            "aa.........aa",
            "aaaaaaaaaaaaa",
            ".aaaaaaaaaaa."}, {
            "c...c...c...c",
            ".c.c.....c.c.",
            "..c.......c..",
            ".c.c.....c.c.",
            "c...c...c...c",
            ".............",
            "..cc.ccc.cc..",
            ".c..c...c..c.",
            "............."}};
    private static final String[] SCARED = {
            "..bb.....bb..",
            ".a..a...a..a.",
            ".a..a...a..a.",
            "..aa.....aa..",
            ".............",
            ".....aaa.....",
            "....a...a....",
            "....a...a....",
            ".....aaa....."}, BUSY = {
            "aa.........aa",
            "..aa.....aa..",
            "....a...a....",
            "..aa.....aa..",
            "aa.........aa",
            ".............",
            "..aaaaaaaaa..",
            "..a.b.b.b.a..",
            "..aaaaaaaaa.."};

    /** A little television instead of a face. It changes its mind every few seconds; it is busy when somebody runs and scared when they fall. */
    static void screen(Brush b, float t, Motion m) {
        int cat = 3, retro = 2;
        int c = m.pick(0x4ADE80, 0x48D8FF, 0xFFB02E, 0xFF7EC4, hue(t * 0.15f), m.color), body = m.pick(0x3A4048, 0xE4E8F0, 0xCDBF9C, 0xFFB4DA, 0x24222E, 0x23262E);
        int edge = mix(body, 0xFFFFFF, 0.4f), dark = mix(body, 0, 0.45f), glass = mix(0x080A0E, c, 0.07f);
        b.skin(SMOOTH);
        b.box(-4.75f, 0, 3.4f, 9.5f, 8, 1.35f, body).box(-4.5f, -0.35f, 3.5f, 9, 8.7f, 1.1f, dark);
        // the frame around the glass
        b.box(-4.25f, 7.5f, 4.75f, 8.5f, 0.5f, 0.5f, edge).box(-4.25f, 0.25f, 4.75f, 8.5f, 0.75f, 0.5f, body);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 3.75f : -4.25f, 1, 4.75f, 0.5f, 6.5f, 0.5f, body);
        b.bright(true);
        tile(b, -3.75f, 1, 4.8f, 7.5f, 6.5f, glass);
        float turn = t / 3.4f, q = fract(turn);
        String[] what = m.air > 0.6f && m.rise < -4 ? SCARED : m.speed > 0.85f ? BUSY : EMOTES[(int) turn % EMOTES.length];
        // between two pictures the light shrinks to a line, like on an old television
        float high = q < 0.05f ? q / 0.05f : q > 0.95f ? (1 - q) / 0.05f : 1;
        b.push().move(0, 4.5f + (what == EMOTES[0] ? 0.25f * Math.round(wave(t, 0.8f)) : 0), 4.84f).size(1, Math.max(0.06f, high), 1);
        b.pixels(what, -3.25f, -2.25f, 0, 0.5f, 0, high < 0.5f ? 0xFFFFFF : c, mix(c, 0xFFFFFF, 0.65f), 0xFF3F5E).pop();
        if (!b.rough) {
            // the picture is made of lines, and one of them runs down
            tile(b, -3.75f, 7.25f - 0.25f * (int) (26 * fract(t * 0.35f)), 4.88f, 7.5f, 0.25f, alpha(mix(c, 0xFFFFFF, 0.4f), 0.22f));
            tile(b, 2.75f, 0.45f, 5.28f, 0.5f, 0.35f, fract(t) < 0.5f ? 0xFF3048 : 0x5A1420);
        }
        b.bright(false);
        if (b.rough) return;
        for (int i = 0; i < 3; i++) tile(b, -3.25f + i * 0.6f, 0.45f, 5.28f, 0.35f, 0.35f, dark);
        // bolts at the sides, and something on the top
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 4.5f : -5.4f, 3, 2.75f, 0.9f, 2, 1.5f, edge);
        strap(b, 3.5f, 1, 3.4f, dark);
        if (m.style == cat) for (int s = -1; s <= 1; s += 2) {
            b.box(s * 3 - 1.25f, 8, 3.75f, 2.5f, 0.75f, 0.9f, body).box(s * 3.25f - 0.75f, 8.75f, 3.75f, 1.5f, 0.75f, 0.9f, body).box(s * 3.5f - 0.35f, 9.5f, 3.75f, 0.7f, 0.5f, 0.9f, edge);
            tile(b, s * 3.1f - 0.6f, 8.1f, 4.67f, 1.2f, 0.9f, 0xFF5FA8);
        }
        else if (m.style == retro) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.5f, 8.2f, 4).turnZ(-s * 32).box(-0.15f, 0, -0.15f, 0.3f, 3.25f, 0.3f, 0x9AA2B0).box(-0.3f, 3.1f, -0.3f, 0.6f, 0.6f, 0.6f, 0xE4E8F0).pop();
        }
        else {
            b.box(3.1f, 8.2f, 3.8f, 0.4f, 2, 0.4f, dark);
            b.bright(true).box(2.9f, 10, 3.6f, 0.8f, 0.8f, 0.8f, fract(t * 0.8f) < 0.5f ? c : mix(c, 0, 0.5f)).bright(false);
        }
    }
}
