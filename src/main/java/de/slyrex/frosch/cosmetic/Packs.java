package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * What is carried on the back with two straps: tanks, shells and bags, and the balloons. It stays between x -4 and 4, because
 * the arms swing back beside it. What hangs across the back is in {@link Gear}, what grows out of it in {@link Limbs}.
 */
final class Packs {
    private Packs() {
    }

    /** Continues the list of {@link Wings}. */
    static void list() {
        Wardrobe.back("tentacles", "Tentacles", Limbs::tentacles).style("Theme", 0x4ADE80).style("Squid", 0x3A5A78, 0x8CB0CC).style("Glow squid", 0x2FB8A0, 0x9CFFE0).style("Sculk", 0x0E3A44, 0x2AE8E0)
                .style("Kraken", 0xA8324A, 0xFFC83A).style("Glow berries", 0x5C8C2C, 0xFFB03A).style("Robot", 0x9AA4B4, 0xFF4A3A);
        Wardrobe.back("katanas", "Crossed katanas", Gear::katanas).style("Theme", 0x4ADE80, 0x1E1C24).style("Samurai", 0xC02E32, 0xE2B04A).style("Steel", 0xC8D0DC, 0x2A3A5C).style("Cherry", 0xF4A8C8, 0x8C2C58)
                .style("Bamboo", 0x8CB84A, 0xD8C078).style("Nether", 0x3A2E34, 0xFF8A2E).style("Ender", 0x1A1424, 0xD084FF).style("Diamond", 0x5CE8DC, 0x2A9C98);
        Wardrobe.back("balloons", "Balloons", Packs::balloons).style("Party", 0xFF4D5E, 0x4FA8FF).style("Theme", 0x4ADE80).style("Hearts", 0xFF3A52, 0xFFA0C4).style("Frogs", 0x4ADE80, 0x1F7A42)
                .style("Creepers", 0x5CB84A, 0x14201A).style("Slimes", 0x7CE070, 0xE8E04A).style("Ghasts", 0xF2F2F6, 0x5C5C6C).style("Lanterns", 0xFFC05A, 0xF08A32);
        Wardrobe.back("shell", "Turtle shell", Packs::shell).style("Turtle", 0x4F9A3E, 0xF2E2A8).style("Sea turtle", 0x2F9AA8, 0xFF9A4A).style("Spiked", 0xC83A2E, 0xF2E6D0).style("Mossy", 0x7E8288, 0x6CA83A)
                .style("Armadillo", 0xB4766A, 0xD8A090).style("Golden", 0xF2B630, 0x2ED07A).style("Theme", 0x4ADE80);
        Wardrobe.back("backpack", "Frog backpack", Packs::backpack).style("Frog", 0x4ADE80, 0xE8FBD0).style("Leather", 0x8A5A34, 0xC23A3A).style("Axolotl", 0xFFB3D0, 0xE0609A).style("Bee", 0xFFC93A, 0x4A2F1C)
                .style("Creeper", 0x5CB84A, 0x14201A).style("Panda", 0xF4F4F4, 0x1E1E24).style("Fox", 0xF08A2A, 0xFFFFFF).style("Theme", 0x4ADE80);
    }

    // ---------- helpers ----------

    static final String[] DOT = {"a"};

    /** A picture that looks to the back. x is its middle and y its lower edge. */
    static void behind(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        b.push().move(x, y, z).turnY(180).pixels(rows, -rows[0].length() * s / 2, 0, 0, s, 0, colors).pop();
    }

    /** The same on a wall that looks to the side: side is 1 for the one at +x and -1 for the one at -x, z is the middle of the picture. */
    private static void beside(Brush b, int side, String[] rows, float x, float y, float z, float s, int... colors) {
        b.push().move(side * x, y, z).turnY(side * 90).pixels(rows, -rows[0].length() * s / 2, 0, 0, s, 0, colors).pop();
    }

    /** The same picture on the front and on the back of something that is seen from everywhere; z is half of its thickness. */
    private static void faces(Brush b, String[] rows, float y, float z, float s, int... colors) {
        b.pixels(rows, -rows[0].length() * s / 2, y, z + 0.03f, s, 0, colors);
        behind(b, rows, 0, y, -z - 0.03f, s, colors);
    }

    /** Two straps over the shoulders and down the chest to a belt, with a buckle on each of them. */
    private static void straps(Brush b, int color, int metal) {
        b.skin(WOOD).box(-4.15f, -9.9f, -2.35f, 8.3f, 1.3f, 4.7f, shade(color, 0.8f));
        for (int s = -1; s <= 1; s += 2) {
            b.skin(WOOD).box(s * 2.7f - 0.7f, -8.6f, 1.9f, 1.4f, 8.9f, 0.5f, color);
            if (!b.rough) b.box(s * 2.7f - 0.7f, 0, -2.6f, 1.4f, 0.3f, 4.5f, shade(color, 0.8f)).skin(METAL).box(s * 2.7f - 0.9f, -3.4f, 2.2f, 1.8f, 1.1f, 0.4f, metal);
        }
        if (!b.rough) b.box(-1, -10.1f, 2.1f, 2, 1.7f, 0.5f, metal);
    }

    /** How high a bag jumps while its wearer runs. */
    private static float hop(float t, Motion m) {
        return 0.4f * m.speed * Math.abs(wave(t, 2.6f));
    }

    // ---------- the jetpack ----------

    private static final int TNT = 1, FIREWORK = 2, FROGS = 3, COPPER = 4, SOUL = 5;
    private static final String[] EDGES = {"a..b", "a..b", "a..b", "a..b", "a..b", "a..b", "a..b", "a..b", "a..b"}, LETTERS = {"aaa.a..a.aaa", ".a..aa.a..a.", ".a..a.aa..a.", ".a..a..a..a.", ".a..a..a..a."},
            STRIPES = {"aa..", ".aa.", "..aa", "a..a", "aa..", ".aa.", "..aa", "a..a", "aa.."}, PATINA = {"aa..", "aaa.", ".a..", "....", "...a", "..aa", "...a", "a...", "aa.."},
            SOULS = {"A..A", "A..A", "....", ".bb.", ".bb."}, FROG_EYES = {"ab.ba", "ab.ba"}, SMILE = {"a..a", ".aa."};
    private static final int[] HOT = {0xFFFBD6, 0xFFC23C, 0xFF6A1E}, COLD = {0xF2FFFF, 0x6EF0F2, 0x1E8CD0}, GREEN = {0xF6FFE0, 0xA8F58A, 0x2FC85C}, VIOLET = {0xFFF0FF, 0xD08AFF, 0x7A3AE0};

    static void jet(Brush b, float t, Motion m) {
        int band = m.pick(m.color, 0xF2F0E8, 0x3A78E0, 0xE8FBD0, 0x52A284, 0x4FE0EA, 0xE2B04A, 0xF6F9FF);
        // tank, its light and its dark edge, nose, frame, nozzle
        int[] c = m.palette(new int[]{0xD8DEE9, 0xFAFCFF, 0xA4AEC2, 0xE23B3B, 0x4A5164, 0x6A7288}, new int[]{0xD8392A, 0xF26A50, 0x9C2216, 0xD8C49A, 0x5A3A24, 0x5A6276}, new int[]{0xEFEAE0, 0xFFFFFF, 0xC0B8A8, 0xE23B3B, 0x5A3A24, 0x8A6A44},
                new int[]{0x4ADE80, 0x9CF5BA, 0x2FA85C, 0x4ADE80, 0x1F6B3A, 0x2B5A40}, new int[]{0xD0744E, 0xF0A07A, 0x9A4E34, 0x52A284, 0x4A3228, 0x84583E}, new int[]{0x5A4638, 0x7C6450, 0x3C2E24, 0x2A2420, 0x2A2420, 0x5A6276},
                new int[]{0x4A444C, 0x726A74, 0x2E2A30, 0x2E2A30, 0x1E1C22, 0x6A626C}, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.5f), shade(m.color, 0.65f), 0xF6F9FF, 0x3A4254, 0x6A7288});
        int[] flame = m.palette(HOT, HOT, new int[]{0xFFFFFF, mix(hue(t * 0.3f), 0xFFFFFF, 0.4f), hue(t * 0.3f + 0.15f)}, GREEN, HOT, COLD, VIOLET, new int[]{0xFFFFFF, c[1], m.color});
        // a small flame while standing, a long one in the air
        float power = 0.1f + 0.2f * m.speed + 0.7f * m.air;
        straps(b, c[4], 0xC8CED8);
        b.push().move(0, 0.07f * m.air * wave(t, 9), 0).skin(METAL);
        b.box(-3.2f, -8.8f, -3.1f, 6.4f, 6.8f, 1.2f, c[4]).box(-1, -8.4f, -5.7f, 2, 5.8f, 2.7f, shade(c[4], 0.75f));
        // four lamps count up
        for (int i = 0; i < 4 && !b.rough; i++) {
            boolean on = fract(t * 0.7f) * 5 > i;
            b.bright(on);
            behind(b, DOT, 0, -7.9f + i * 1.25f, -5.73f, 0.8f, on ? m.color : 0x12141A);
            b.bright(false);
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.3f, 0, -4.6f);
            tank(b, t, m.style, s, band, c);
            b.move(0, -11, 0);
            Frames.burn(b, t, 1.1f + 1.1f * power, power, s + 4, flame);
            b.pop();
            Wings.halo(b, s * 2.3f, -12 - 4 * power, -6.4f, 4 + 8 * power, flame[2], 0.5f);
        }
        b.pop().skin(GRAIN);
    }

    /** One of the two tanks around x 0 and z 0; it reaches from y -11 to 0. */
    private static void tank(Brush b, float t, int kind, int side, int band, int[] c) {
        boolean plain = kind != TNT && kind != FIREWORK && kind != FROGS;
        b.skin(METAL).on(0, -9.2f, 0, 3.2f, 7.4f, 3.2f, c[0]).on(0, -11, 0, 2.6f, 1.2f, 2.6f, c[5]);
        if (kind != TNT) b.on(0, -8.1f, 0, 3.4f, 1, 3.4f, band);
        if (!b.rough) {
            b.on(0, -9.8f, 0, 1.8f, 0.6f, 1.8f, shade(c[5], 0.55f));
            behind(b, EDGES, 0, -9.2f, -1.63f, 0.8f, c[1], c[2]);
        }
        if (plain) {
            b.on(0, -1.8f, 0, 2.4f, 1, 2.4f, c[3]).on(0, -0.8f, 0, 1.2f, 0.7f, 1.2f, mix(c[3], 0xFFFFFF, 0.25f));
            // a fin with a step
            b.on(0, -10.6f, -2.3f, 0.5f, 4, 1.4f, c[3]).on(0, -11.4f, -3.4f, 0.5f, 2.8f, 0.8f, c[3]);
            if (!b.rough) b.on(0, -3.5f, 0, 3.36f, 0.5f, 3.36f, shade(band, 0.75f));
        }
        if (kind == COPPER) {
            behind(b, PATINA, 0, -9.2f, -1.66f, 0.8f, c[3]);
            beside(b, side, PATINA, 1.63f, -9.2f, 0, 0.8f, c[3]);
        } else if (kind == SOUL) behind(b, SOULS, 0, -6.9f, -1.66f, 0.6f, 0x4FE0EA, 0x1E1612);
        else if (kind == TNT) {
            b.skin(SMOOTH).on(0, -7, 0, 3.36f, 2.6f, 3.36f, band);
            if (!b.rough) {
                behind(b, LETTERS, 0, -6.4f, -1.71f, 0.26f, 0x2A2024);
                beside(b, side, LETTERS, 1.71f, -6.4f, 0, 0.26f, 0x2A2024);
            }
            // a fuse that burns
            b.on(0, -1.8f, 0, 0.5f, 1.1f, 0.5f, c[3]).bright(true).cube(0, -0.6f, 0, 0.8f + 0.25f * wave(t + side * 0.2f, 3.1f), wave(t, 4.3f) > 0 ? 0xFFE25A : 0xFF9A2E).bright(false);
        } else if (kind == FIREWORK) {
            b.skin(SMOOTH).on(0, -1.8f, 0, 3.7f, 0.9f, 3.7f, c[3]).on(0, -0.9f, 0, 2.2f, 0.8f, 2.2f, 0xFF7A6A).on(0, -14.8f, 1.2f, 0.5f, 5.6f, 0.5f, c[5]);
            behind(b, STRIPES, 0, -9.2f, -1.66f, 0.8f, c[3]);
            beside(b, side, STRIPES, 1.63f, -9.2f, 0, 0.8f, c[3]);
        } else if (kind == FROGS) {
            // every tank is a frog
            boolean shut = fract(t * 0.23f + side * 0.02f) > 0.96f;
            b.skin(SMOOTH);
            for (int s = -1; s <= 1; s += 2) b.on(s * 0.95f, -1.9f, -0.3f, 1.3f, 1.4f, 1.7f, c[0]);
            behind(b, FROG_EYES, 0, -1.7f, -1.18f, 0.6f, shut ? c[2] : 0xFFFFFF, shut ? c[2] : 0x12241A);
            behind(b, SMILE, 0, -4.2f, -1.66f, 0.7f, 0x1B6B3A);
            behind(b, DOT, 0, -6.9f, -1.66f, 2.1f, band);
        }
    }

    // ---------- balloons ----------

    private static final int HEARTS = 2, FROG_BALLOONS = 3, CREEPERS = 4, SLIMES = 5, GHASTS = 6, LANTERNS = 7;
    /** Where they float and half of their width. They keep away from each other, also while they swing. */
    private static final float[][] FLOAT = {{0, 21.4f, -9.6f, 2.7f}, {-6.2f, 18.6f, -10, 2.4f}, {6.4f, 19.2f, -9.5f, 2.5f}, {-3, 13.2f, -13.4f, 2.3f}, {3.5f, 13, -13, 2.4f}, {-8.8f, 12.4f, -8.4f, 2.2f}, {8.8f, 12.8f, -8, 2.2f}};
    private static final int[] PARTY = {0xFF4D5E, 0xFFC93A, 0x4ADE80, 0x4FA8FF, 0xC77BFF, 0xFF8AC2, 0xFF9A3C}, REDS = {0xFF3A52, 0xFF7AA8, 0xE8284A, 0xFFA0C4, 0xFF3A52, 0xFF7AB0, 0xD02048},
            FROG_GREENS = {0x4ADE80, 0x7CE070, 0x2FC86A, 0xA0E85A, 0x4ADE80, 0x38C8A0, 0x5CD060}, SLIME_COLORS = {0x7CE070, 0x6CD060, 0xE8E04A, 0x7CE070, 0xF07A2E, 0x8CEC7C, 0x7CE070};
    private static final String[] SHINE = {".aa....", ".a....."}, HEART_SHAPE = {".aa.aa.", "aaaaaaa", "aaaaaaa", ".aaaaa.", "..aaa..", "...a..."}, EYE_PAIR = {"aab..baa", "aab..baa"}, WIDE_SMILE = {"a......a", ".aaaaaa."},
            CREEPER = {"aa..aa", "aa..aa", "..aa..", ".aaaa.", ".aaaa.", ".a..a."}, SLIME_FACE = {"aa..aa", "aa..aa", "......", "...a.."}, GHAST_FACE = {"aa...aa", "b.....b", "..aaa.."}, POSTS = {"a...a", "a...a", "a...a", "a...a"};

    static void balloons(Brush b, float t, Motion m) {
        // the belt with the spool that holds the strings
        b.skin(WOOD).box(-4.2f, -6.4f, -2.4f, 8.4f, 1.2f, 4.8f, 0x6A4428).box(-1.1f, -7.2f, -4.2f, 2.2f, 2.8f, 2, 0x8A5A34).skin(FUR).box(-1.4f, -6.6f, -4.5f, 2.8f, 1.6f, 2.2f, m.color);
        if (!b.rough) b.skin(METAL).box(-0.9f, -6.7f, 2.1f, 1.8f, 1.8f, 0.6f, 0xE2B04A);
        for (int i = 0; i < (b.rough ? 5 : 7); i++) {
            float[] f = FLOAT[i];
            float lag = 0.6f + 0.4f * rnd(i), k = f[3] + 1.1f, lean, back = -24 * m.swayZ;
            float x = f[0] + 0.5f * wave(t + i * 0.37f, 0.21f) + 5 * m.swayX * lag, y = f[1] + 0.5f * wave(t + i * 0.23f, 0.29f) - 3 * m.speed * lag, z = f[2] - 9 * m.swayZ * lag + 0.4f * wave(t + i * 0.5f, 0.18f);
            lean = -x * 1.3f - 10 * m.swayX;
            b.push().move(x, y, z).turnX(back).turnZ(lean).turnY(rnd(i + 3, -18, 18)).skin(SMOOTH);
            balloon(b, t, m, i, f[3]);
            b.pop();
            b.skin(SMOOTH).bar(x + sin(lean) * k, y - cos(lean) * cos(back) * k, z - cos(lean) * sin(back) * k, 0, -5.4f, -4.4f, 0.17f, 0xE9EDF2);
        }
        b.skin(GRAIN);
    }

    /** One balloon around 0, 0, 0. r: half of its width. */
    private static void balloon(Brush b, float t, Motion m, int i, float r) {
        float d = r * 2;
        int c = m.pick(PARTY[i], i % 3 == 0 ? m.color : i % 3 == 1 ? mix(m.color, 0xFFFFFF, 0.55f) : shade(m.color, 0.7f), REDS[i], FROG_GREENS[i], mix(0x5CB84A, i % 2 == 0 ? 0xFFFFFF : 0, 0.06f * i), SLIME_COLORS[i], 0xF2F2F6, 0xFFC05A);
        int light = mix(c, 0xFFFFFF, 0.35f), dark = shade(c, 0.72f);
        if (m.style != GHASTS && m.style != LANTERNS && !b.rough) b.cube(0, -r - 0.7f, 0, 0.9f, dark);
        switch (m.style) {
            case HEARTS -> {
                float s = d / 6.2f;
                b.pixels(HEART_SHAPE, -3.5f * s, -3 * s, b.rough ? 0 : -1, s, b.rough ? 0.5f : 2, c);
                faces(b, SHINE, 0.9f * s, 1, s, 0xFFF0F4);
            }
            case FROG_BALLOONS -> {
                b.cube(0, 0, 0, d, d * 0.9f, d, c);
                for (int s = -1; s <= 1; s += 2) b.cube(s * r * 0.6f, r * 1.1f, 0, r * 0.74f, r * 0.74f, r * 0.9f, c);
                faces(b, EYE_PAIR, r * 0.93f, r * 0.45f, r * 0.24f, 0xFFFFFF, 0x12241A);
                faces(b, WIDE_SMILE, -r * 0.2f, r, r * 0.2f, shade(c, 0.4f));
            }
            case CREEPERS -> {
                b.skin(GRAIN).cube(0, 0, 0, d, c);
                faces(b, CREEPER, -0.72f * r, r, r * 0.25f, 0x14201A);
            }
            case SLIMES -> {
                // soft like jelly, with a core that looks out
                float q = 0.07f * wave(t + i * 0.3f, 0.7f);
                b.push().size(1 + q, 1 - q, 1 + q).cube(0, 0, 0, d * 0.62f, shade(c, 0.8f));
                faces(b, SLIME_FACE, -0.4f * r, r * 0.62f, r * 0.19f, shade(c, 0.2f));
                b.cube(0, 0, 0, d, alpha(c, 0.5f)).pop();
            }
            case GHASTS -> {
                b.cube(0, 0, 0, d, c).box(-r - 0.12f, r * 0.4f, -r - 0.12f, d + 0.24f, r * 0.36f, d + 0.24f, PARTY[i]);
                faces(b, GHAST_FACE, -0.5f * r, r, r * 0.25f, 0x5C5C6C, 0xB4B4C6);
                for (int k = 0; k < 4 && !b.rough; k++) {
                    float h = r * (0.45f + 0.4f * rnd(i * 4 + k)) + 0.2f * wave(t + k * 0.23f + i, 0.6f);
                    b.on((k % 2 == 0 ? -0.5f : 0.5f) * r, -r - h, (k < 2 ? -0.5f : 0.5f) * r, r * 0.34f, h + 0.1f, r * 0.34f, 0xDADAE6);
                }
            }
            case LANTERNS -> {
                // paper with a fire in it
                float warm = noise(t * 2, i + 60);
                b.bright(true).box(-r * 0.8f, -r, -r * 0.8f, r * 1.6f, r * 0.5f, r * 1.6f, mix(0xFFE28A, 0xFFFFFF, 0.6f * warm)).box(-r, -r * 0.5f, -r, d, r * 0.95f, d, mix(c, 0xFFE28A, 0.5f * warm));
                b.box(-r * 0.8f, r * 0.45f, -r * 0.8f, r * 1.6f, r * 0.55f, r * 1.6f, 0xF08A32).bright(false);
                b.cube(0, -r - 0.25f, 0, r, 0.6f, r, 0x5A3420);
                faces(b, POSTS, -r * 0.5f, r, r * 0.24f, 0xE0762A);
                if (!b.rough) b.cube(0, -r - 1.1f, 0, 0.5f, 1.3f, 0.5f, 0xE23B3B);
            }
            default -> {
                // darker below, with a light cap: the four tones make it look round
                b.box(-r, -r * 0.35f, -r, d, r * 1.35f, d, c).box(-r, -r, -r, d, r * 0.65f, d, shade(c, 0.86f));
                if (b.rough) return;
                b.cube(0, r, 0, d - 1.3f, 0.8f, d - 1.3f, light).cube(0, -r, 0, d - 1.3f, 0.8f, d - 1.3f, dark);
                faces(b, SHINE, r * 0.25f, r, r * 0.27f, mix(c, 0xFFFFFF, 0.8f));
            }
        }
    }

    // ---------- shells ----------

    private static final int SEA = 1, SPIKED = 2, MOSSY = 3, ARMADILLO = 4, GOLDEN = 5;
    private static final String[] BEVEL = {"aaa.", "a...", "...b", ".bbb"}, SPECKS = {"a.a.a.a"}, TURTLE_FACE = {"c..c", "a..a", "....", ".bb."}, STARFISH = {"..a..", "aaaaa", ".aba.", ".a.a."}, BLOSSOM = {".a.", "aba", ".a."},
            EMERALD = {".A.", "BAA", "AAA", ".A."};

    static void shell(Brush b, float t, Motion m) {
        int kind = m.style;
        // seams, plates, their light edge, rim, the skin of the one who lives in it
        int[] c = m.palette(new int[]{0x2C6428, 0x4F9A3E, 0x86CC62, 0xF2E2A8, 0x74BE50}, new int[]{0x1A5468, 0x2F9AA8, 0x84E0D4, 0xF0E0C0, 0x5CB4BC}, new int[]{0x7A1C1C, 0xC83A2E, 0xF07A5A, 0xF2E6D0, 0},
                new int[]{0x4A4E54, 0x7E8288, 0xA8ACB0, 0x5E9A3A, 0}, new int[]{0x6E3E3A, 0xB4766A, 0xD8A090, 0x9A5E56, 0xD8A898}, new int[]{0x8A4A1E, 0xF2B630, 0xFFF0A0, 0xFFD75A, 0},
                new int[]{shade(m.color, 0.4f), m.color, mix(m.color, 0xFFFFFF, 0.5f), 0xF4F0E4, mix(m.color, 0xFFFFFF, 0.25f)});
        straps(b, 0x7A4E2A, 0xE2B04A);
        b.skin(kind == GOLDEN ? METAL : GRAIN);
        b.box(-4, -10.8f, -3.2f, 8, 8.2f, 1.3f, c[3]).box(-3.1f, -11.9f, -3.17f, 6.2f, 10.4f, 1.25f, c[3]);
        if (kind == ARMADILLO) {
            for (int i = 0; i < 5; i++) {
                float far = hill((i + 0.8f) / 5.6f), y = -11.3f + i * 1.9f;
                b.box(-2.9f - 0.6f * far, y, -3.9f - 1.9f * far, 5.8f + 1.2f * far, 2, 1.5f + 1.9f * far, i % 2 == 0 ? c[1] : c[2]);
                if (!b.rough) behind(b, SPECKS, 0, y + 0.6f, -3.93f - 1.9f * far, 0.75f, c[0]);
            }
        } else {
            b.box(-3.4f, -10.3f, -4.5f, 6.8f, 7.2f, 1.4f, c[0]).box(-2.5f, -11.2f, -4.47f, 5, 9, 1.35f, c[0]).box(-1.65f, -10.8f, -5.3f, 3.3f, 8.2f, 1, c[0]);
            for (int i = 0; i < 3; i++) plates(b, kind, i, c);
        }
        if (kind == 0 || kind == SEA || kind == ARMADILLO || kind == 6) resident(b, t, m, c[4]);
        if (!b.rough) grown(b, t, kind);
        b.skin(GRAIN);
    }

    /** A row of three plates, counted from the bottom. */
    private static void plates(Brush b, int kind, int i, int[] c) {
        float y = -9.4f + i * 2.75f, y2 = -9 + i * 2.4f;
        b.cube(0, y, -5.5f, 2.7f, 2.4f, 0.9f, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 2.5f, y2, -4.6f, 1.45f, 2.1f, 0.9f, shade(c[1], 0.9f));
            if (kind == SPIKED) spike(b, s * 2.5f, y2, -5, s * -24, 1, 1.5f, c[3]);
            else if (!b.rough) behind(b, DOT, s * 2.5f + 0.35f, y2 + 0.35f, -5.08f, 0.6f, c[2]);
        }
        if (kind == SPIKED) spike(b, 0, y, -5.9f, 0, 1.4f, 2, c[3]);
        else if (!b.rough) behind(b, BEVEL, 0, y - 1.2f, -5.98f, 0.6f, c[2], shade(c[1], 0.75f));
        if (kind == GOLDEN) behind(b, EMERALD, 0, y - 0.9f, -6.01f, 0.45f, 0x2ED07A, 0xC8FFDC);
    }

    /** A spike that points to the back. turn: how far it leans to the side. */
    private static void spike(Brush b, float x, float y, float z, float turn, float w, float h, int color) {
        b.push().move(x, y, z).turnY(turn).turnX(-90);
        b.taper(0, 0, 0, w, w, h, 0, 0, color);
        b.pop();
    }

    /** The one who lives in the shell looks out at the top, paddles, and hides while its wearer runs. */
    private static void resident(Brush b, float t, Motion m, int skin) {
        float p = fract(t * 0.07f + 0.3f), out = smooth(part(p, 0.05f, 0.09f) - part(p, 0.88f, 0.92f)) * (1 - part(m.speed, 0.3f, 0.7f));
        boolean shut = fract(t * 0.29f) > 0.95f, ears = m.style == ARMADILLO;
        int dark = shade(skin, 0.8f);
        b.skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            if (b.rough) break;
            b.push().move(s * 2.9f, -11, -3.9f).turnZ(s * (10 + 9 * wave(t + s * 0.2f, 0.6f) * (0.35f + m.air))).box(-0.8f, -2.1f, -0.5f, 1.6f, 2.2f, 1, skin).pop();
            b.push().move(s * 3.1f, -2.6f, -3.9f).turnZ(s * (-42 + 7 * wave(t + s * 0.2f + 0.4f, 0.6f) * (0.35f + m.air))).box(-0.7f, 0, -0.5f, 1.4f, 2, 1, skin).pop();
        }
        b.push().move(0, -11.6f, -3.9f).turnZ(9 * wave(t, 0.8f)).box(-0.5f, -1.8f, -0.4f, 1, 2, 0.8f, dark).pop();
        if (out < 0.02f) return;
        b.push().move(0.5f * wave(t, 0.11f), -5.3f + 4.6f * out, -4 - 1.9f * out).turnZ(5 * wave(t, 0.17f)).turnY(12 * wave(t, 0.13f));
        b.box(-0.8f, -2.6f, -0.3f, 1.6f, 2.7f, 1.2f, dark).box(-1.3f, 0, -1.3f, 2.6f, 2.3f, 2.5f, skin);
        if (ears) for (int s = -1; s <= 1; s += 2) b.box(s * 0.8f - 0.35f, 2.2f, -0.2f, 0.7f, 1, 0.5f, 0xE8B0A8);
        behind(b, TURTLE_FACE, 0, 0.05f, -1.33f, 0.55f, 0x14181A, dark, shut ? skin : 0x14181A);
        b.pop();
    }

    /** What has grown on an old shell. */
    private static void grown(Brush b, float t, int kind) {
        if (kind == SEA) {
            behind(b, STARFISH, -0.9f, -7.7f, -6.02f, 0.5f, 0xFF9A4A, 0xFFD08A);
            b.skin(GRAIN).box(2, -5, -6.4f, 0.9f, 2.6f, 0.9f, 0xFF6FA0).box(2.9f, -4.2f, -6.2f, 0.7f, 1, 0.7f, 0xFF8AB4).box(1.3f, -3.6f, -6.2f, 0.7f, 1, 0.7f, 0xFF8AB4).box(-3, -10, -5.5f, 0.9f, 0.9f, 0.6f, 0xF0E8D8).box(-2.1f, -10.6f, -5.4f, 0.7f, 0.7f, 0.5f, 0xE0D4C0);
        } else if (kind == MOSSY) {
            int moss = 0x6CA83A, deep = 0x4E8430;
            b.skin(GRAIN).box(-1.5f, -4, -6.2f, 2.3f, 1.4f, 0.6f, moss).box(1.7f, -6.4f, -5.3f, 1.7f, 1.4f, 0.6f, moss).box(-3.4f, -9.9f, -5.3f, 1.7f, 1.3f, 0.6f, deep).box(-0.2f, -10.2f, -6.15f, 1.7f, 1, 0.5f, deep).box(-3, -1.9f, -4.4f, 6, 0.6f, 1.5f, moss);
            // two mushrooms and a flower that nods
            b.skin(SMOOTH).on(0.9f, -2.7f, -5, 0.7f, 1.2f, 0.7f, 0xF0E6D0).on(0.9f, -1.6f, -5, 2, 1, 2, 0xD83A32).on(-1.1f, -2.7f, -4.9f, 0.6f, 0.8f, 0.6f, 0xE0D0B0).on(-1.1f, -2, -4.9f, 1.5f, 0.6f, 1.5f, 0xA87848);
            behind(b, DOT, 1.3f, -1.2f, -6.03f, 0.4f, 0xFFFFFF);
            b.push().move(-2.6f, -6.6f, -5.1f).turnZ(9 * wave(t, 0.4f));
            behind(b, BLOSSOM, 0, 0, -0.4f, 0.6f, 0xFFF0F6, 0xFFC93A);
            b.pop();
        } else if (kind == GOLDEN) for (int i = 0; i < 3; i++) Props.glint(b, -2.5f + i * 2.4f, -9 + i * 3.4f, -6.6f, 2.6f, t, i + 640, 0xFFFFFF);
    }

    // ---------- backpacks ----------

    private static final int LEATHER = 1, AXOLOTL = 2, BEE = 3, CREEPER_BAG = 4, PANDA = 5, FOX = 6;
    /** Faces of the animals: a are the eyes and the mouth, b the cheeks, c the upper half of the eyes, which is gone when they blink. */
    private static final String[] FROG_FACE = {"...a..a...", "..........", "ba......ab", ".aaaaaaaa."}, BIG_EYES = {"aaa...aaa", "abb...bba", "abb...bba"}, LIDS = {"aaa...aaa"}, AXOLOTL_FACE = {"c........c", "a........a", ".b......b.", "...a..a...", "....aa...."},
            BEE_FACE = {".cc....cc.", ".aa....aa.", "..........", "b..a..a..b", "....aa...."}, PANDA_FACE = {".aa....aa.", "aab....baa", "aa......aa", "....aa....", "...a..a..."}, FOX_FACE = {".c......c.", ".a......a.", "bb......bb", "bbb....bbb", "bbbb..bbbb"},
            ZIP = {"aaaaaaaa"};
    private static final int[] FROG_FUR = {0x4ADE80, 0x38C46C, 0x23804A, 0xE8FBD0, 0x12482A, 0xFF9DB0};

    static void backpack(Brush b, float t, Motion m) {
        int kind = m.style;
        if (kind == LEATHER) {
            rucksack(b, t, m);
            return;
        }
        boolean shut = fract(t * 0.23f) > 0.96f;
        // fur, the bag below, feet and straps, pocket, the face and its cheeks
        int[] c = m.palette(FROG_FUR, FROG_FUR, new int[]{0xFFB3D0, 0xF79CC0, 0xE0609A, 0xFFE3EE, 0x2A1A24, 0xFF7AA8}, new int[]{0xFFC93A, 0xF2B020, 0x4A2F1C, 0xFFE9A0, 0x2A1A12, 0xFF9A6A}, new int[]{0x5CB84A, 0x4CA03E, 0x2E6A28, 0x7CD468, 0x10180E, 0},
                new int[]{0xF4F4F4, 0xE4E4E8, 0x1E1E24, 0xFFFFFF, 0x1E1E24, 0xFFFFFF}, new int[]{0xF08A2A, 0xDC7820, 0x5A2E18, 0xFFF6EA, 0x2A1810, 0xFFFFFF},
                new int[]{m.color, shade(m.color, 0.86f), shade(m.color, 0.5f), mix(m.color, 0xFFFFFF, 0.8f), shade(m.color, 0.28f), 0xFF9DB0});
        // the creeper hisses now and then, but nothing happens
        int fur = kind == CREEPER_BAG ? mix(c[0], 0xFFFFFF, 0.6f * hill(fract(3 * part(fract(t * 0.1f), 0.86f, 1)))) : c[0], eye = shut ? fur : c[4];
        straps(b, c[2], 0xE2B04A);
        // the lid is the head, the bag is the body
        b.push().move(0, hop(t, m), 0).skin(kind == CREEPER_BAG ? GRAIN : FUR);
        b.box(-3.5f, -12, -5.6f, 7, 5.4f, 3.7f, c[1]).box(-4, -7.2f, -6.4f, 8, 4.8f, 4.5f, fur).box(-2.5f, -11.4f, -6.9f, 5, 3.3f, 1.5f, c[3]);
        if (!b.rough) {
            for (int s = -1; s <= 1; s += 2) b.box(s * 2.4f - 1.1f, -12.7f, -7.1f, 2.2f, 1.2f, 2.5f, c[2]).box(s * 3.7f - 0.3f, -11, -5, 0.6f, 3, 2.4f, c[1]);
            behind(b, ZIP, 0, -8.9f, -6.93f, 0.55f, shade(c[3], 0.6f));
            b.skin(METAL).push().move(1.5f, -8.6f, -7).turnZ(14 * wave(t, 0.8f) * (0.4f + m.speed)).box(-0.25f, -1.4f, -0.2f, 0.5f, 1.4f, 0.3f, 0xF0C04A).pop().skin(FUR);
        }
        switch (kind) {
            case AXOLOTL -> {
                // the gills wave
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) b.push().move(s * (1.7f + k * 1.1f), -2.6f - k * 0.5f, -4.6f).turnZ(-s * (8 + k * 28 + 6 * wave(t - k * 0.15f, 0.5f))).on(0, 0, 0, 0.9f, 2.3f, 0.6f, k == 1 ? c[5] : c[2]).pop();
                behind(b, AXOLOTL_FACE, 0, -6.8f, -6.43f, 0.75f, c[4], c[5], eye);
            }
            case BEE -> {
                b.box(-3.6f, -10.6f, -5.7f, 7.2f, 1.3f, 3.9f, c[2]);
                for (int s = -1; s <= 1; s += 2) {
                    b.box(s * 1.5f - 0.3f, -2.5f, -5.6f, 0.6f, 1.5f, 0.6f, c[2]).box(s * 1.5f - 0.35f, -1.5f, -6.9f, 0.7f, 0.7f, 1.4f, c[2]);
                    b.push().move(s * 3, -2.6f, -4.7f).turnZ(-s * (34 + 9 * wave(t, 6))).box(-0.9f, 0, -0.12f, 1.8f, 2.6f, 0.24f, alpha(0xE8F6FF, 0.6f)).pop();
                }
                behind(b, BEE_FACE, 0, -6.7f, -6.43f, 0.75f, c[4], c[5], eye);
            }
            case CREEPER_BAG -> behind(b, CREEPER, 0, -7.05f, -6.43f, 0.76f, c[4]);
            case PANDA -> {
                b.box(-3.6f, -8.6f, -5.7f, 7.2f, 1.4f, 3.9f, c[2]);
                for (int s = -1; s <= 1; s += 2) b.box(s * 2.8f - 1, -2.6f, -5.5f, 2, 1.9f, 1.4f, c[2]);
                behind(b, PANDA_FACE, 0, -6.8f, -6.43f, 0.75f, c[4], shut ? c[4] : 0xFFFFFF);
                // bamboo for later
                b.skin(SMOOTH).box(-2.3f, -9, -7.5f, 0.8f, 3.4f, 0.8f, 0x7AB03A).box(-2.4f, -7.4f, -7.6f, 1, 0.3f, 1, 0xA8D060).box(-3.5f, -6.4f, -7.3f, 1.3f, 0.5f, 0.5f, 0x4E8430);
            }
            case FOX -> {
                for (int s = -1; s <= 1; s += 2) b.box(s * 2.7f - 1, -2.6f, -5.6f, 2, 1.5f, 1.2f, fur).box(s * 2.7f - 0.5f, -1.1f, -5.5f, 1, 0.9f, 1, c[2]);
                behind(b, FOX_FACE, 0, -7, -6.43f, 0.78f, c[4], c[5], eye);
                b.box(-1.4f, -7, -7.8f, 2.8f, 1.9f, 1.5f, c[5]);
                behind(b, DOT, 0, -5.8f, -7.83f, 0.8f, c[4]);
                // the tail reaches to the back, away from the legs
                b.push().move(0, -11.7f, -5).turnY(10 * wave(t, 0.6f) + 20 * m.swayX).turnX(-26 + 5 * wave(t + 0.3f, 0.6f)).box(-0.9f, -0.9f, -3.4f, 1.8f, 1.8f, 3.4f, fur);
                b.move(0, 0, -3.2f).turnY(8 * wave(t - 0.2f, 0.6f)).turnX(-14).box(-1.3f, -1.3f, -3, 2.6f, 2.6f, 3, fur).box(-0.9f, -0.9f, -4.6f, 1.8f, 1.8f, 1.7f, c[5]).pop();
            }
            default -> {
                for (int s = -1; s <= 1; s += 2) b.box(s * 2.25f - 1.25f, -2.9f, -6.6f, 2.5f, 2.7f, 2.6f, fur);
                if (shut) behind(b, LIDS, 0, -2, -6.63f, 0.75f, c[4]);
                else behind(b, BIG_EYES, 0, -2.6f, -6.63f, 0.75f, 0xFFFFFF, 0x14281C);
                behind(b, FROG_FACE, 0, -6.6f, -6.43f, 0.78f, c[4], c[5]);
            }
        }
        b.pop().skin(GRAIN);
    }

    /** A bag for long ways, with a blanket on top and a lantern at the side. */
    private static void rucksack(Brush b, float t, Motion m) {
        int leather = 0x8A5A34, light = 0xAC7848, dark = 0x5E3A20, gold = 0xE2B04A, iron = 0x3A3E4A;
        straps(b, dark, gold);
        b.push().move(0, hop(t, m), 0).skin(WOOD);
        b.box(-3.6f, -11.8f, -6, 7.2f, 8.4f, 4.1f, leather).box(-3.9f, -5.8f, -6.5f, 7.8f, 3.4f, 4.6f, light).box(-2.3f, -11, -7.3f, 4.6f, 3.6f, 1.4f, shade(leather, 0.85f));
        // the blanket is rolled up
        b.skin(FUR).box(-3.9f, -2.4f, -6.4f, 7.8f, 2.3f, 2.4f, 0xC23A3A);
        if (!b.rough) {
            b.box(-3, -2.46f, -6.46f, 0.9f, 2.42f, 2.52f, 0xF2E6D0).box(2.1f, -2.46f, -6.46f, 0.9f, 2.42f, 2.52f, 0xF2E6D0);
            b.skin(WOOD).box(-2.5f, -8.6f, -7.6f, 5, 1.4f, 1.8f, light);
            for (int s = -1; s <= 1; s += 2) b.box(s * 1.7f - 0.4f, -7.4f, -6.7f, 0.8f, 5.1f, 0.6f, dark).skin(METAL).box(s * 1.7f - 0.6f, -6.9f, -6.95f, 1.2f, 1.1f, 0.6f, gold).skin(WOOD);
            b.skin(METAL).box(-0.4f, -9.1f, -7.85f, 0.8f, 0.9f, 0.4f, gold);
            // a map sticks out
            b.skin(SMOOTH).push().move(-2.8f, -4, -6.9f).turnZ(9).box(-0.6f, -3, -0.5f, 1.2f, 4.6f, 0.9f, 0xF0E2BC).box(-0.66f, -1.3f, -0.56f, 1.32f, 0.5f, 1.02f, 0xC23A3A).pop();
        }
        b.push().move(3.1f, -5.9f, -7).turnZ(11 * wave(t, 0.7f) * (0.3f + m.speed) + 16 * m.swayX).skin(METAL);
        b.box(-0.12f, -1.1f, -0.12f, 0.24f, 1.1f, 0.24f, iron).box(-0.55f, -1.6f, -0.55f, 1.1f, 0.5f, 1.1f, iron).box(-0.85f, -3.7f, -0.85f, 1.7f, 0.4f, 1.7f, iron);
        b.bright(true).skin(SMOOTH).box(-0.7f, -3.3f, -0.7f, 1.4f, 1.7f, 1.4f, mix(0xFFB03A, 0xFFE9A0, noise(t * 3, 71))).bright(false);
        Wings.halo(b, 0, -2.4f, -0.95f, 6, 0xFFA83A, 0.5f);
        b.pop().pop().skin(GRAIN);
    }

    // ---------- the shulker box ----------

    private static final String[] LID = {"aaaaaaaaaaaaa", "a...........b", "a..bbbbbbb..b", "a..b.....a..b", "a..b.....a..b", "a..baaaaaa..b", "a...........b", "a...........b", "bbbbbbbbbbbbb"},
            LID_SIDE = {"aaaaaaaaaa", "a........b", "a..bbbb..b", "a..b..a..b", "a..b..a..b", "a..baaa..b", "a........b", "a........b", "bbbbbbbbbb"}, BASE = {"a...........b", "bbbbbbbbbbbbb"}, SHULKER_EYES = {"ab..ba", "aa..aa"};

    static void shulkerbag(Brush b, float t, Motion m) {
        int c = m.pick(0x976797, 0xE4E8EC, 0x34343E, 0xB4302C, 0xF0761A, 0xF8C028, 0x70C01E, 0x1A9098, 0x3C46B0, m.color);
        int light = mix(c, 0xFFFFFF, 0.3f), mid = shade(c, 0.8f), dark = shade(c, 0.6f);
        // now and then it opens a little and somebody looks out
        float p = fract(t * 0.11f + 0.3f), open = smooth(part(p, 0.28f, 0.33f) - part(p, 0.72f, 0.77f));
        straps(b, 0x5A3E5A, 0xE8DC9C);
        b.push().move(0, hop(t, m), 0).skin(GRAIN).box(-3.8f, -12, -7.9f, 7.6f, 3.6f, 6, mid);
        if (!b.rough) behind(b, BASE, 0, -11.9f, -7.93f, 0.58f, light, dark);
        if (open > 0.02f) {
            b.skin(SMOOTH).box(-3.2f, -8.45f, -7.3f, 6.4f, 0.12f, 4.9f, 0x1E1420).box(-1.7f, -8.4f, -7, 3.4f, 3, 3.4f, 0xEADF9E);
            boolean shut = fract(t * 0.31f) > 0.93f;
            behind(b, SHULKER_EYES, 0, -7.7f, -7.03f, 0.5f, shut ? 0xC8B870 : 0x2A1C38, shut ? 0xC8B870 : 0xFFFFFF);
            // sparks like those of an end rod
            b.bright(true);
            for (int i = 0; i < 4 && !b.rough; i++) {
                float q = fract(t * 0.5f + i / 4f), old = b.fade(open * (1 - q));
                b.cube((rnd(i + 5) - 0.5f) * 7, -7.4f + q * 3.4f, -8.6f - q * 2, 0.5f, i % 2 == 0 ? 0xFFFFFF : 0xE8C8FF);
                b.unfade(old);
            }
            b.bright(false);
        }
        b.push().move(0, 2.9f * open, 0).skin(GRAIN).box(-3.95f, -9, -8.05f, 7.9f, 5.7f, 6.2f, c).box(-2.5f, -3.3f, -6.8f, 5, 0.4f, 3.6f, light);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s * 3.15f - 0.8f, -10.2f, -8.05f, 1.6f, 1.2f, 1.6f, c);
            if (!b.rough) beside(b, s, LID_SIDE, 3.98f, -8.85f, -4.95f, 0.6f, light, dark);
        }
        behind(b, LID, 0, -8.85f, -8.08f, 0.6f, light, dark);
        b.pop().pop();
    }
}
