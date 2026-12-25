package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Crowns.THEME;
import static de.slyrex.frosch.cosmetic.Crowns.own;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * What grows on a head or is worn on the ears: horns, antlers, ears, gills, feelers and headphones, all out of boxes.
 * The head is the same as in {@link Crowns}. Where left and right are alike only the right side is written, and the brush
 * mirrors it. Soft things stay behind when the wearer moves.
 */
final class Ears {
    private Ears() {
    }

    // ---------- shared ----------

    /** Soft things that stand on the head bend away from where the wearer goes, by this many degrees at full speed. */
    private static Brush lean(Brush b, Motion m, float soft) {
        return b.turnX(-soft * m.swayZ).turnZ(-soft * m.swayX);
    }

    /** Now and then an ear twitches: degrees, and 0 most of the time. */
    private static float twitch(float t, int seed) {
        return 15 * sin(720 * part(fract(t * 0.19f + rnd(seed)), 0.92f, 1));
    }

    /** A headband from one ear to the other; z is its middle, d how wide it is. */
    private static void band(Brush b, float z, float d, int color) {
        b.skin(FUR).on(0, 8.4f, z, 10, 0.75f, d, color);
        for (int s = -1; s <= 1; s += 2) b.on(s * 4.75f, 4, z, 0.6f, 4.45f, d - 0.1f, shade(color, 0.9f));
    }

    /** A bell with a bow. It looks to +z and swings. */
    private static void bell(Brush b, float swing, int ribbon, int gold) {
        b.push().turnZ(swing).skin(FUR);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 1.3f, 0.45f, 0, 1.6f, 1.4f, 0.7f, ribbon);
            Props.patch(b, s * 1.35f - 0.35f, 0.15f, 0.37f, 0.7f, 0.6f, shade(ribbon, 0.68f));
        }
        b.skin(METAL).cube(0, 0, 0.25f, 1.45f, gold);
        Props.patch(b, -0.5f, -0.4f, 1, 1, 0.28f, shade(gold, 0.35f));
        Props.patch(b, -0.48f, 0.25f, 1, 0.35f, 0.3f, 0xFFFFFF);
        b.pop();
    }

    /** A flame with its foot at the brush; from far away it is only a spark. */
    private static void flame(Brush b, float t, int seed, float size, int[] colors) {
        if (b.rough) b.bright(true).skin(SMOOTH).on(0, 0, 0, size, size * 2.6f, size, colors[1]).bright(false);
        else {
            Props.fire(b, 0, 0, 0, size, size * 3.6f, t, seed, colors);
            Props.shine(b, 0, size, 0, size * 6, colors[2], 0.6f);
        }
    }

    // ---------- horns ----------

    /** A horn out of n pieces: width of the first one, how much of it the next ones keep, length, and how far each one is turned to the middle and to the front. */
    private record Horn(int n, float w, float thin, float h, float in, float front) {
    }

    private static final Horn DEMON = new Horn(6, 2.5f, 0.82f, 2.1f, 14, 3), IMP = new Horn(4, 2.2f, 0.8f, 1.25f, 20, 0), GOAT = new Horn(5, 1.9f, 0.86f, 1.9f, 2, -8),
            DRAGON = new Horn(5, 2.3f, 0.84f, 2.2f, 5, 13), SPUR = new Horn(3, 1.4f, 0.8f, 1.4f, 4, 14);

    /** Color of the bottom and of the tip, and of the light between the pieces when it is weak and strong; 0 for plain edges. */
    private static final int[][] HORNS = {
            {0xB3122B, 0x18090D, 0x5A0A12, 0xFF6A2B},
            {0xF02A3C, 0x7A0E1E, 0, 0},
            {0xDCC7A0, 0x86694A, 0, 0},
            {0xA39584, 0x4E443B, 0, 0},
            {0x1F1B27, 0x8F8998, 0x3A1258, 0xE07BFF},
            {0, 0, 0, 0},
            {0x62AEEF, 0xF2FCFF, 0xCDEBFF, 0xFFFFFF},
            {0x252935, THEME, THEME, THEME}};

    private static final int[] PASTEL = {0xFFB3D3, 0xFFD3A3, 0xFFF0A0, 0xB9F0C6, 0xB0DBFF, 0xD6BEFF};

    /** Paints a horn from the brush upwards and leaves the brush at its end. */
    private static void horn(Brush b, float t, Horn a, Pic skin, int low, int high, int weak, int strong) {
        float w = a.w;
        boolean lit = strong != 0;
        for (int i = 0; i < a.n; i++) {
            int color = mix(low, high, i / (a.n - 1f));
            b.skin(skin).bright(skin == GEM).on(0, 0, 0, w, a.h + 0.3f, w, color);
            if (!b.rough && i < a.n - 1) {
                int edge = lit ? mix(weak, strong, 0.5f + 0.5f * wave(t - i * 0.14f, 0.7f)) : shade(color, 0.72f);
                b.bright(lit).skin(lit ? SMOOTH : skin).on(0, a.h - 0.2f, 0, w + 0.16f, 0.32f, w + 0.16f, edge);
            }
            b.move(0, a.h, 0).turnZ(a.in).turnX(a.front);
            w *= a.thin;
        }
        b.skin(skin).bright(skin == GEM).taper(0, -0.1f, 0, w, w, w * 1.5f, 0, 0, high);
        b.bright(false);
    }

    /** Horns of all kinds: long ones that light runs through, short ones, curled ones, and the one of a unicorn. */
    static void horns(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, HORNS.length);
        int[] k = HORNS[style];
        int low = k[0], high = own(m, k[1]), weak = k[2] == THEME ? shade(m.color, 0.3f) : k[2], strong = k[3] == THEME ? mix(m.color, 0xFFFFFF, 0.35f) : k[3];
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            switch (style) {
                case 1 -> {
                    b.move(2.5f, 8.1f, 1.8f).turnZ(-34);
                    horn(b, t, IMP, METAL, low, high, 0, 0);
                }
                case 2 -> ram(b, low, high);
                case 3 -> {
                    ear(b.push().move(4.1f, 7, 0.4f).turnZ(-98 - twitch(t, s + 5)), 1.8f, 3.2f, 0xEDE6DA, 0xDDA79C);
                    b.pop().move(1.8f, 7.9f, 1.8f).turnZ(-10).turnX(-10);
                    horn(b, t, GOAT, GRAIN, low, high, 0, 0);
                }
                case 4 -> {
                    b.push().move(4, 6.4f, -1).turnZ(-58).turnX(-34);
                    horn(b, t, SPUR, SCALES, low, high, weak, strong);
                    b.pop().move(2.5f, 7.7f, 1).turnZ(-24).turnX(-50);
                    horn(b, t, DRAGON, SCALES, low, high, weak, strong);
                }
                case 5 -> ear(b.move(3, 8.2f, 0.4f).turnZ(-12 - twitch(t, s + 9)).turnY(12), 2, 2.2f, 0xFFFFFF, 0xFFC2D8);
                default -> {
                    if (style == 6 && !b.rough) {
                        // icicles hang from the outer edge
                        b.skin(GEM).bright(true);
                        b.taper(5.95f, 11, 1.1f, 0, 0, 2.7f, 0.65f, 0.65f, 0xBFE6FF);
                        b.taper(5.5f, 9.2f, 1.1f, 0, 0, 2.1f, 0.55f, 0.55f, 0xDFF4FF);
                        b.bright(false);
                    }
                    b.move(2.5f, 7.7f, 1.2f).turnZ(-42).turnX(-5);
                    horn(b, t, DEMON, style == 6 ? GEM : SCALES, low, high, weak, strong);
                    // the horn is bent, but its flame stands upright
                    if (style != 6) flame(b.turnX(-13).turnZ(-42).move(0, 0.3f, 0), t, s * 9 + 40, 0.8f, style == 7 ? tones(m.color) : Props.FIRE);
                }
            }
            b.pop();
        }
        b.skin(FUR);
        if (style == 1) {
            // a will-o'-the-wisp plays with the imp
            b.push().move(sin(t * 70) * 6.2f, 12 + 0.8f * wave(t, 0.4f), cos(t * 70) * 6.2f);
            flame(b, t, 7, 0.8f, Props.FIRE);
            b.pop();
        } else if (style == 3) {
            // wool between the horns
            b.cube(0, 8.7f, 2.7f, 3.4f, 1.1f, 2.8f, 0xEDE6DA).cube(0.3f, 9.25f, 2.3f, 2, 0.8f, 1.7f, 0xFBF7F0).cube(-0.8f, 7.7f, 4.6f, 1.3f, 2, 0.6f, 0xFBF7F0).cube(0.6f, 8.1f, 4.63f, 1.4f, 1.2f, 0.6f, 0xEDE6DA);
        } else if (style == 4) {
            // the plates of the ender dragon
            b.skin(SCALES);
            for (int i = 0; i < 3; i++) b.on(0, 8.3f, 2.6f - i * 2.8f, 0.9f, 1.6f, 1.9f, 0x6E6878).on(0, 9.8f, 2.3f - i * 2.8f, 0.7f, 0.7f, 1.1f, 0x9A94A4);
        } else if (style == 5) unicorn(b, t, m);
        else if (style == 6) Props.snow(b, t, 8, 6.4f, 17, 13, 0xFFFFFF, 71);
        b.skin(GRAIN);
    }

    /** From light to dark, for flames in the theme color. */
    private static int[] tones(int c) {
        return new int[]{mix(c, 0xFFFFFF, 0.85f), mix(c, 0xFFFFFF, 0.45f), c, shade(c, 0.6f), shade(c, 0.3f)};
    }

    /** The soft ear of a goat or a horse, h high with a narrow end. */
    private static void ear(Brush b, float w, float h, int fur, int inside) {
        b.skin(FUR).on(0, 0, 0, w, h - 0.9f, 0.9f, fur).on(0, h - 1, 0, w * 0.6f, 1, 0.84f, shade(fur, 0.94f));
        Props.patch(b, -w * 0.25f, 0.4f, 0.47f, w * 0.5f, h - 1.4f, inside);
    }

    /** Thick horns that curl around the ears, with a golden ring. */
    private static void ram(Brush b, int low, int high) {
        for (int i = 0; i < 10; i++) {
            float a = 100 + i * 34, r = 3.7f - i * 0.22f, w = 2.9f - i * 0.21f, len = r * 0.6f + 0.5f;
            int color = mix(low, high, i / 9f);
            b.push().move(Math.min(3.6f + i * 1.1f, 5.7f + i * 0.15f), 5.4f + r * sin(a), -0.4f + r * cos(a)).turnX(-a);
            b.skin(GRAIN).cube(0, 0, 0, w, len, w, color);
            if (!b.rough) {
                boolean gold = i == 5;
                b.skin(gold ? METAL : GRAIN).cube(0, len * 0.5f - 0.3f, 0, w + 0.3f, gold ? 0.9f : 0.5f, w + 0.3f, gold ? 0xFFC93A : shade(color, 0.74f));
            }
            b.pop();
        }
    }

    /** One horn that is wound up, and a mane in soft colors: on the forehead, over the head and down behind it. */
    private static void unicorn(Brush b, float t, Motion m) {
        b.push().move(0, 7.6f, 3).turnX(20).skin(METAL).bright(true);
        float w = 2.4f;
        for (int i = 0; i < 6; i++) {
            b.on(0, i * 1.6f, 0, w, 1.68f, w, i % 2 == 0 ? 0xFFF6DC : 0xFFCF5E).turnY(24);
            w *= 0.83f;
        }
        b.taper(0, 9.6f, 0, w, w, 1.4f, 0, 0, 0xFFFFFF);
        b.bright(false).pop().skin(FUR);
        for (int i = 0; i < 3; i++) b.on(1.5f - i * 1.45f, 6.9f - i * 0.55f, 4.7f, 1.4f, 1.9f + i * 0.55f, 0.7f + i % 2 * 0.1f, PASTEL[i]);
        for (int i = 0; i < 4; i++) b.cube(i % 2 * 0.5f - 0.25f, 8.75f, 1.4f - i * 1.75f, 2.4f, 1.3f - i % 2 * 0.2f, 1.9f, PASTEL[i + 1]);
        b.push().move(0, 8.9f, -4.6f).turnX(7 + 26 * Math.max(0, m.swayZ) + 3 * wave(t, 0.5f)).turnZ(12 * m.swayX + 3 * wave(t, 0.37f));
        for (int i = 0; i < 3; i++) b.on(i * 1.1f - 1.1f, -5.4f + i % 2 * 1.3f, -0.1f * i, 1.15f, 5.4f - i % 2 * 1.3f, 0.9f, PASTEL[i + 3]);
        b.pop();
        if (!b.rough) for (int i = 0; i < 4; i++) Props.glint(b, sin(i * 90 + 30) * 4, 11 + i % 3 * 2, 3 + cos(i * 90) * 3, 2.6f, t, i + 120, 0xFFFFFF);
    }

    // ---------- antlers ----------

    /** Antlers, their light ends, and the nose. */
    private static final int[][] DEER = {
            {0x8A5A34, 0xC0905C, 0xFF2338},
            {0xE8A92E, 0xFFE28A, 0xFFC93A},
            {0xC9D6E4, 0xFFFFFF, 0x6FC8FF},
            {0x6B5136, 0x9A7A50, 0x2E2220},
            {0x7A5638, 0xC49A6A, 0x3A2A22},
            {0xE0243A, 0xFF5A6A, 0xFF2338},
            {0x5A3430, 0x8A5650, 0xFF8FB8},
            {0x38302E, 0x6A5C56, THEME}};
    private static final int[] LIGHTS = {0xFF3B4E, 0xFFD23C, 0x43E07B, 0x4AA8FF};

    /** Where something hangs in the right antler, counted from its foot: two at the bottom, two at the top. */
    private static final float[][] SPOTS = {{1.9f, 2.2f}, {4.6f, 4.4f}, {3.2f, 5.8f}, {1.8f, 7.9f}};

    /** The right antler of a moose. */
    private static final String[] MOOSE = {
            "..b...b...b...",
            "..bb..b..bb..b",
            "..aab.ab.ab.bb",
            ".baaaaaaaaaaab",
            ".baaaaaaaaaaa.",
            "...aaaaaaaaaab",
            "....aaaaaaaaa.",
            "....aaaaaaa...",
            "aaaaaaa.......",
            "aaaa.........."};

    /** Two antlers with something in them, and the nose that belongs to it. */
    static void antlers(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, DEER.length);
        int[] k = DEER[style];
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.1f, 7.9f, 0.3f).size(s, 1, 1).turnY(14);
            if (style == 4) {
                b.turnZ(8).turnX(-10).skin(WOOD);
                if (b.rough) Props.sheet(b, MOOSE, -0.3f, 0, 0.45f, 0.75f, k[0], k[1]);
                else {
                    b.pixels(MOOSE, -0.3f, 0, -0.45f, 0.75f, 0.9f, k[0], k[1]);
                    lantern(b.move(8.2f, 2.4f, 0).turnZ(-8 + 9 * wave(t + s * 0.2f, 0.5f)).turnX(10 + 14 * m.swayZ), t);
                }
            } else {
                b.push();
                antler(b, style, k[0], k[1]);
                b.pop();
                for (int i = 0; i < SPOTS.length; i++) {
                    b.push().move(SPOTS[i][0], SPOTS[i][1], 0);
                    hang(b, t, m, style, i, s);
                    b.pop();
                }
            }
            b.pop();
        }
        int nose = own(m, k[2]);
        boolean shines = style != 3 && style != 4;
        b.skin(SMOOTH).bright(shines).cube(0, 3, 4.75f, 2, 1.35f, 1.4f, shade(nose, 0.86f)).cube(0, 3, 4.8f, 1.35f, 2, 1.5f, nose);
        Props.patch(b, -0.5f, 3.3f, 5.57f, 0.45f, 0.45f, mix(nose, 0xFFFFFF, 0.75f));
        b.bright(false);
        if (shines) Props.shine(b, 0, 3, 5.2f, 7.5f, nose, 0.75f + 0.2f * wave(t, 0.8f));
        if (style == 1 && !b.rough) for (int i = 0; i < 5; i++) Props.glint(b, (i - 2) * 3, 11 + i % 3 * 2.4f, 1, 3, t, i + 140, 0xFFFFFF);
        if (style == 2) Props.snow(b, t, 10, 7, 19, 15, 0xFFFFFF, 44);
        if (style == 6) Props.petals(b, t, 7, 6.4f, 16, 14, 52);
        b.skin(GRAIN);
    }

    /** The right antler: a beam of three pieces, one tine to the front, one to the outside, one to the middle. */
    private static void antler(Brush b, int style, int wood, int light) {
        b.skin(style == 1 ? METAL : style == 5 ? SMOOTH : WOOD);
        if (!b.rough) b.on(0, 0, 0, 2, 0.8f, 2, shade(wood, 0.8f));
        b.turnZ(-40);
        branch(b, style, 1.3f, 4, wood);
        b.push().move(0, 2, 0).turnX(52);
        branch(b, style, 0.85f, 2.9f, wood);
        if (!b.rough) branch(b.move(0, 2.8f, 0).turnX(-36), style, 0.65f, 1.7f, light);
        b.pop().move(0, 3.9f, 0).turnZ(26);
        branch(b, style, 1.1f, 3.5f, wood);
        b.push().move(0, 0.9f, 0).turnZ(-58);
        branch(b, style, 0.85f, 3, wood);
        branch(b.move(0, 2.8f, 0).turnZ(40), style, 0.65f, 1.9f, light);
        b.pop().move(0, 3.3f, 0).turnZ(24);
        branch(b, style, 0.85f, 3, wood);
        b.push().move(0, 0.8f, 0).turnZ(46);
        branch(b, style, 0.65f, 2.3f, light);
        b.pop();
        if (!b.rough) branch(b.move(0, 2.9f, 0).turnZ(-8), style, 0.6f, 1.6f, light);
    }

    /** A piece of an antler that stands on the brush. The candy cane has white stripes. */
    private static void branch(Brush b, int style, float w, float h, int color) {
        b.on(0, -0.2f, 0, w, h + 0.2f, w, color);
        if (style == 5 && !b.rough) for (float y = 0.5f; y < h - 0.4f; y += 1.7f) b.on(0, y, 0, w + 0.1f, 0.6f, w + 0.1f, 0xFFFFFF);
    }

    /** What hangs or sits at a spot of the antlers. i counts the spots, side is 1 on the right and -1 on the left. */
    private static void hang(Brush b, float t, Motion m, int style, int i, int side) {
        int n = i + (side > 0 ? 1 : 0);
        float swing = 8 * wave(t + n * 0.3f, 0.5f);
        switch (style) {
            case 1 -> {
                b.turnZ(swing).skin(METAL).cube(0, -1.7f, 0, 1.35f, n % 2 == 0 ? 0xD8262E : 0xF6F1E4);
                if (!b.rough) b.cube(0, -0.85f, 0, 0.5f, 0.5f, 0.5f, 0xFFE28A);
            }
            case 2 -> {
                b.skin(FUR).on(0, 0.35f, 0, 1.7f, 0.5f, 1.5f, 0xFFFFFF);
                b.skin(GEM).bright(true).taper(0, -2.2f - n % 2 * 0.6f, 0, 0, 0, 1.9f + n % 2 * 0.6f, 0.6f, 0.6f, 0xB5E2FF);
                b.bright(false);
            }
            case 3 -> forest(b, t, i, side);
            case 5 -> {
                if (i != 1 || b.rough) return;
                b.turnZ(swing).skin(METAL).cube(0, -1.5f, 0, 1.3f, 0xFFCF45).cube(0, -2, 0, 1.6f, 0.4f, 1.6f, 0xE8A92E).cube(0, -2.3f, 0, 0.5f, 0x6A4A14);
            }
            case 6 -> {
                b.skin(FUR).cube(0, 0.1f, 0, 2.1f, 1.5f, 1.9f, n % 2 == 0 ? 0xFFB3D1 : 0xF79CC2);
                if (!b.rough) b.cube(0.5f, 0.7f, 0.4f, 1.3f, 1.1f, 1.4f, 0xFFD9E8);
            }
            default -> {
                float on = 0.45f + 0.55f * Math.max(0, wave(t * 0.9f + (i + (side > 0 ? 2 : 0)) * 0.25f, 1));
                int color = style == 7 ? m.color : LIGHTS[n % 4];
                b.turnZ(swing).skin(SMOOTH).bright(true).cube(0, -1.5f, 0, 0.9f, 1.1f, 0.9f, mix(shade(color, 0.3f), color, on)).bright(false);
                if (b.rough) return;
                b.cube(0, -0.75f, 0, 0.55f, 0.5f, 0.55f, 0x2F6B3A);
                Props.shine(b, 0, -1.5f, 0, 4, color, on * 0.8f);
            }
        }
    }

    /** Moss and vines, a flower, and on one side a little bird that looks around. */
    private static void forest(Brush b, float t, int i, int side) {
        b.skin(GRAIN).on(0, 0.3f, 0, 1.9f, 0.5f, 1.6f, 0x6FA03E);
        if (b.rough) return;
        b.push().turnZ(5 * wave(t + i * 0.3f, 0.3f)).on(0.3f, -2.4f, 0.4f, 0.4f, 2.7f, 0.4f, 0x4C7A30).on(0.3f, -1.6f, 0.4f, 1, 0.7f, 0.5f, 0x5E8F3A).pop();
        if (i == 2) b.skin(FUR).cube(0.2f, 0.9f, 0.75f, 1.5f, 1.5f, 0.4f, side > 0 ? 0xFF8FB8 : 0xF4F1FF).cube(0.2f, 0.9f, 0.9f, 0.6f, 0.6f, 0.4f, 0xFFD23C);
        if (i != 1 || side < 0) return;
        b.move(-0.4f, 0.8f, 0).turnY(-35).skin(FUR);
        b.on(0, 0, 0, 1.4f, 1.3f, 2, 0x3E86D8).on(0, 0.05f, 0.4f, 1.1f, 0.9f, 1.3f, 0xF6B26B).on(0, 0.6f, -1.5f, 0.8f, 0.35f, 1.4f, 0x2A5FA8);
        b.push().move(0, 1.2f, 0.5f).turnY(40 * wave(t, 0.21f)).on(0, 0, 0, 1.2f, 1.1f, 1.2f, 0x4E98EA).on(0, 0.25f, 0.8f, 0.4f, 0.35f, 0.6f, 0xF2A23A);
        Props.eyes(b, t, 0.4f, 0.7f, 0.56f, 0.25f, 0.4f, 12);
        b.pop();
    }

    /** A little lantern on a chain that hangs from the brush. */
    private static void lantern(Brush b, float t) {
        b.skin(METAL).on(0, -1.1f, 0, 0.3f, 1.2f, 0.3f, 0x3A3F4A).on(0, -1.5f, 0, 0.9f, 0.45f, 0.9f, 0x4A505E).on(0, -3.4f, 0, 1.7f, 0.4f, 1.7f, 0x4A505E);
        b.bright(true).skin(SMOOTH).on(0, -3.1f, 0, 1.4f, 1.65f, 1.4f, mix(0xFFA83A, 0xFFD27A, noise(t * 2, 5))).bright(false);
        Props.shine(b, 0, -2.3f, 0, 6, 0xFFA63A, 0.6f);
    }

    // ---------- cat ears ----------

    /** The shape of an ear, and what can be seen of its inside: skin and tufts of hair. */
    private static final String[] CAT_EAR = {
            "...b...",
            "..bbb..",
            "..aaa..",
            ".aaaaa.",
            ".aaaaa.",
            "aaaaaaa",
            "aaaaaaa"}, CAT_INSIDE = {
            ".......",
            ".......",
            "...a...",
            "...a...",
            "..aaa..",
            "..aaa..",
            ".baaab."}, CAT_EDGE = {
            "...A...",
            "..A.A..",
            "..A.A..",
            ".A...A.",
            ".A...A.",
            "A.....A",
            "A.....A"}, COIN = {
            "..a..",
            ".aaa.",
            "..a..",
            "aaaaa",
            "..a.."};

    /** Fur, tip of the ears, inside, tufts, band, bow, bell. */
    private static final int[][] CATS = {
            {0x2B2734, 0x3A3546, 0xFF8FB5, 0x4A4458, 0x26232E, 0xE8364F, 0xFFD45A},
            {0xE8913E, 0xC46A24, 0xFFC2A8, 0xFFF0DC, 0xC9702C, 0x2F9F6A, 0xFFD45A},
            {0x4B3830, 0x33261F, 0xC98F86, 0xEFE3CF, 0xEFE3CF, 0x3E7FD0, 0xE8EEF6},
            {0xE8913E, 0xE8913E, 0xFFB3C6, 0xFFFFFF, 0xF6F1EA, 0xE8364F, 0xFFD45A},
            {0xC9A578, 0x2A2220, 0xF6E9D6, 0xFFFFFF, 0x9A7A54, 0, 0},
            {0xFBF7F2, 0xFFFFFF, 0xF0505F, 0xFFFFFF, 0xD81F34, 0xD81F34, 0xFFC93A},
            {0x171A24, 0x171A24, 0x10121A, 0x10121A, 0x171A24, 0, 0},
            {THEME, THEME, 0xFFE3EC, 0xFFFFFF, 0x26232E, 0xF2F4F8, 0xFFD45A}};

    /** A cat ear that stands on the brush, 5.3 wide and as high. */
    private static void catEar(Brush b, int fur, int tip, int inside, int tuft) {
        b.skin(FUR).pixels(CAT_EAR, -2.625f, 0, -0.6f, 0.75f, 1.2f, fur, tip).pixels(CAT_INSIDE, -2.625f, 0, 0.62f, 0.75f, 0, inside, tuft);
    }

    /** Ears on a band. They twitch, and lie back when their wearer runs. */
    static void cat(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, CATS.length);
        int[] k = CATS[style];
        band(b, 0.4f, 1.2f, k[4]);
        for (int s = -1; s <= 1; s += 2) {
            int fur = style == 3 && s > 0 ? 0x322C36 : own(m, k[0]), tip = style == 3 ? fur : style == 7 ? shade(m.color, 0.7f) : k[1];
            b.push().move(s * 2.9f, 8.4f, 0.4f);
            lean(b, m, 14).size(s, 1, 1).turnZ(-9 - twitch(t, s + 1)).turnY(10);
            catEar(b, fur, tip, k[2], k[3]);
            if (style == 4) b.on(0.15f, 5.2f, 0, 0.4f, 1.6f, 0.5f, tip);
            if (style == 6) Props.sheet(b.skin(SMOOTH), CAT_EDGE, -2.625f, 0, 0.64f, 0.75f, hue(t * 0.1f + s * 0.08f));
            b.pop();
        }
        if (style == 1 || style == 4) {
            // stripes on the forehead
            for (int i = 0; i < 3; i++) Props.patch(b, i * 1.7f - 2.05f, i == 1 ? 6 : 6.7f, 4.57f, 0.7f, i == 1 ? 2.4f : 1.7f, style == 1 ? 0xC46A24 : 0x6A5034);
        }
        if (style == 4) {
            // cheeks
            for (int s = -1; s <= 1; s += 2) b.skin(FUR).on(s * 4.8f, 1.8f, 1.4f, 0.8f, 2.8f, 2.6f, 0xF6E9D6).on(s * 4.85f, 0.6f, 1, 0.7f, 1.3f, 1.3f, 0xFFFFFF);
        } else if (style == 5) {
            // the coin that brings luck
            b.skin(METAL).cube(0, 6.6f, 4.7f, 2.2f, 3, 0.5f, 0xFFC93A).cube(0, 6.6f, 4.68f, 2.9f, 2.2f, 0.46f, 0xFFC93A);
            b.pixels(COIN, -0.75f, 5.85f, 4.97f, 0.3f, 0, 0x9A6410);
        } else if (style == 6) {
            int light = hue(t * 0.1f);
            b.bright(true).skin(SMOOTH).on(0, 9.1f, 0.4f, 10.04f, 0.12f, 0.4f, light).bright(false);
            b.glow(0, 10.5f, 0.4f, 13, light, 0.4f);
        }
        if (k[6] != 0) {
            b.push().move(style == 5 ? 0 : 3.9f, 9.5f, style == 5 ? 1.4f : 1.5f);
            bell(b, 14 * wave(t, 1.1f) * (0.3f + m.speed) + 10 * m.swayX, k[5], k[6]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    // ---------- headphones ----------

    /** Band, cushion, pads, shell, light. */
    private static final int[][] PHONES = {
            {0x1D1F29, 0x343849, 0x12131A, 0x1D1F29, 0xFFFFFF},
            {0xFFA6CC, 0xFFFFFF, 0xFFF3F8, 0xFF8FBE, 0xFF5FA8},
            {0x36B866, 0x1F7A3E, 0x1B5E32, 0x4ADE80, 0xB8FFD0},
            {0xC4CAD4, 0, 0xF28A2E, 0x2E323C, 0xFFB46A},
            {0x7A4B2C, 0xA87348, 0x2E1D12, 0x8E5A36, 0xFFFFFF},
            {0x17191F, 0x2C313C, 0x0E0F13, 0x252932, 0x39FF6A},
            {0xEEF1F6, 0xC9D0DC, 0x3A404C, 0xEEF1F6, THEME}};
    private static final String[] ROUND = {
            "..aaa..",
            ".a...a.",
            "a.....a",
            "a.....a",
            "a.....a",
            ".a...a.",
            "..aaa.."}, RECORD = {
            "..aaa..",
            ".aacaa.",
            "aabbbaa",
            "aababca",
            "acbbbaa",
            ".aacaa.",
            "..aaa.."}, PAW = {
            ".a.a.",
            "a...a",
            "..a..",
            ".aaa.",
            ".aaa."};

    /** Headphones with moving lights. The music floats out of them. */
    static void headphones(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, PHONES.length);
        int[] k = PHONES[style];
        b.skin(METAL);
        if (style == 3) b.on(0, 8.45f, 0, 9.7f, 0.45f, 1, k[0]);
        else b.on(0, 9.55f, 0, 6.8f, 0.9f, 1.9f, k[0]).skin(FUR).on(0, 8.4f, 0, 6.4f, 1.25f, 1.5f, k[1]);
        for (int s = -1; s <= 1; s += 2) {
            int light = style == 0 || style == 4 ? hue(t * 0.12f + (s > 0 ? 0.5f : 0)) : own(m, k[4]);
            b.skin(METAL);
            if (style == 3) b.on(s * 4.78f, 4.4f, 0, 0.44f, 4.3f, 0.94f, shade(k[0], 0.85f));
            else {
                b.on(s * 4.2f, 9, 0, 2, 0.95f, 1.86f, shade(k[0], 0.94f)).on(s * 5.12f, 5, 0, 0.8f, 4.3f, 1.8f, shade(k[0], 0.88f));
                if (!b.rough) b.on(s * 5.16f, 6.2f, 0, 0.84f, 1.5f, 1.1f, mix(k[0], 0xFFFFFF, 0.35f));
            }
            b.push().move(s * 4.3f, 3.9f, 0).turnY(s * 90);
            cup(b, t, style, light, s);
            b.pop();
            b.push().move(s * 2.5f, 10.2f, 0).size(s, 1, 1);
            if (style == 1) {
                b.size(0.72f).turnZ(-10 - twitch(t, s + 20));
                catEar(b, k[0], k[0], 0xFFFFFF, 0xFFFFFF);
            } else if (style == 2) {
                b.skin(GRAIN).on(0, 0, 0, 2.7f, 2.4f, 2.5f, k[3]).on(0, 2.3f, 0, 2, 0.4f, 1.9f, 0x8CF7B2);
                if (fract(t * 0.23f) > 0.965f) Props.patch(b, -1, 1.1f, 1.28f, 2, 0.3f, k[2]);
                else b.pixels(Props.EYE, -1, 0.2f, 1.28f, 0.4f, 0, 0xFBFFF4, 0x0D2017, 0xFFFFFF);
            }
            b.pop();
        }
        if (style == 5 && !b.rough) {
            // the microphone in front of the mouth
            b.skin(METAL);
            b.bar(5.5f, 2.9f, 1.4f, 5, 1.3f, 4.9f, 0.4f, 0x3A404C);
            b.bar(5, 1.3f, 4.7f, 2.4f, 1.1f, 5.4f, 0.4f, 0x3A404C);
            b.skin(FUR).cube(2.1f, 1.1f, 5.5f, 1.5f, 1, 1, 0x0E0F13);
            b.bright(true).cube(3.1f, 1.45f, 5.35f, 0.4f, wave(t, 0.8f) > 0 ? 0xFF3344 : 0x5A1018).bright(false);
        }
        notes(b, t, style == 0 || style == 4 ? 0 : own(m, k[4]));
        b.skin(GRAIN);
    }

    /** One side of the headphones; it looks to +z, and the head is behind it. */
    private static void cup(Brush b, float t, int style, int light, int side) {
        int[] k = PHONES[style];
        b.skin(FUR);
        if (style == 3) {
            // a ball of foam with a small cap
            b.cube(0, 0, 0.6f, 3.9f, 2.8f, 1.2f, k[2]).cube(0, 0, 0.58f, 2.8f, 3.9f, 1.16f, k[2]).skin(METAL).cube(0, 0, 1.3f, 1.9f, 1.9f, 0.5f, k[3]);
            Props.patch(b, -0.35f, -0.35f, 1.57f, 0.7f, 0.7f, k[0]);
            return;
        }
        b.cube(0, 0, 0.55f, 4.8f, 3.6f, 1.1f, k[2]);
        if (!b.rough) b.cube(0, 0, 0.53f, 3.6f, 4.8f, 1.06f, k[2]);
        if (style == 4) {
            // a jukebox with a record that turns
            b.skin(WOOD).cube(0, 0, 1.5f, 4.4f, 4.4f, 0.9f, k[3]);
            b.skin(SMOOTH).push().turnZ(side * t * 70).pixels(RECORD, -1.925f, -1.925f, 1.98f, 0.55f, 0, 0x17171B, light, 0x4A4A56).pop();
            return;
        }
        b.skin(METAL).cube(0, 0, 1.5f, 4, 2.9f, 0.9f, k[3]).cube(0, 0, 1.48f, 2.9f, 4, 0.86f, k[3]);
        b.bright(true).skin(SMOOTH);
        if (style == 1) b.pixels(PAW, -1.25f, -1.25f, 1.98f, 0.5f, 0, 0xFFFFFF);
        else {
            b.pixels(ROUND, -1.75f, -1.75f, 1.98f, 0.5f, 0, light);
            // the music as three bars
            for (int i = 0; i < 3; i++) {
                float h = 0.4f + 1.5f * noise(t * 6, i * 13 + side);
                Props.patch(b, i * 0.6f - 0.78f, -h / 2, 1.99f, 0.36f, h, 0xFFFFFF);
            }
        }
        b.bright(false);
        if (!b.rough) b.glow(0, 0, 2, 9, light, 0.8f);
    }

    /** Notes that rise at both sides; a color of 0 lets them have all colors. */
    private static void notes(Brush b, float t, int color) {
        b.bright(true);
        for (int i = 0; i < (b.rough ? 2 : 5); i++) {
            float p = fract(t * 0.28f + i * 0.2f), side = i % 2 == 0 ? 1 : -1, old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(side * (7.4f + 1.4f * wave(t + i, 0.5f)), 5 + p * 11, rnd(i) * 4 - 2).turnY(40 * wave(t + i * 0.3f, 0.3f)).turnZ(14 * wave(t + i * 0.2f, 0.6f));
            b.thick(i % 2 == 0 ? NOTE : NOTES, 2.6f, 0.35f, color == 0 ? hue(i * 0.21f + t * 0.1f) | 0x303030 : mix(color, 0xFFFFFF, rnd(i) * 0.5f));
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    // ---------- bunny ears ----------

    /** Fur, end of the ears, inside, band. */
    private static final int[][] BUNNIES = {
            {0xF4F1EE, 0xFFFFFF, 0xFFADC6, 0xFFC9DA},
            {0x9A6E4A, 0x7A5436, 0xE8B49A, 0x5E4130},
            {0x2E2A2F, 0xF4F1EE, 0x9A6472, 0xF4F1EE},
            {0xE6D3B8, 0xC9AE8A, 0xF0B5A6, 0x8FB7E0},
            {0xF4F1EE, 0xC2182B, 0xA01A28, 0x2A2226},
            {0x6B3E22, 0x5A321A, 0x9A6238, 0xFFC93A},
            {0xD6BEFF, 0xFFB3D3, 0xFFFFFF, 0x9BD86A},
            {THEME, THEME, 0xFFFFFF, 0xF2F4F8}};

    /** How wide and how long the four parts of an ear are. */
    private static final float[][] LONG_EAR = {{1.9f, 2.2f}, {2.7f, 3}, {2.5f, 2.7f}, {1.5f, 1.3f}};

    /** Long ears on a band: one listens, the other one is bent. Both fly up when their wearer falls. */
    static void bunny(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, BUNNIES.length);
        int[] k = BUNNIES[style];
        band(b, 0.2f, 1.1f, k[3]);
        float fly = clamp(-m.rise * 0.07f);
        for (int s = -1; s <= 1; s += 2) {
            float calm = 2.5f * wave(t + s * 0.4f, 0.4f) + 0.6f * twitch(t, s + 3), back = 2 + 8 * m.swayZ + 1.5f * wave(t + s, 0.3f);
            b.push().move(s * 2.3f, 8.5f, 0.2f).turnZ(-8 * m.swayX).size(s, 1, 1);
            if (style == 3) longEar(b, m, style, false, back * 0.7f, 62, 84 - 70 * fly, 22 - 12 * fly + calm, 6);
            else if (s > 0) longEar(b, m, style, false, back, 7, 9 + calm, 76 - 55 * fly + 2 * calm, 24 + 2 * calm);
            else longEar(b, m, style, style == 5, back, 6, 1 + calm, 2 + calm, 3 + calm);
            b.pop();
        }
        if (style == 5) {
            b.push().move(4, 9.6f, 1);
            bell(b, 10 * wave(t, 0.9f) * (0.3f + m.speed), 0xD8262E, 0xFFE28A);
            b.pop();
        } else if (style == 6 && !b.rough) {
            // two eggs in the grass
            for (int s = -1; s <= 1; s += 2) {
                int egg = s > 0 ? 0xFFF0A0 : 0x9FDCFF;
                b.skin(SMOOTH).on(s * 0.72f, 9, 0.4f, 1.3f, 1.2f, 1.3f, egg).on(s * 0.72f, 10.1f, 0.4f, 0.9f, 0.5f, 0.9f, egg).on(s * 0.72f, 9.45f, 0.4f, 1.36f, 0.35f, 1.36f, s > 0 ? 0xFF8FB8 : 0xFFFFFF);
                b.skin(GRAIN).on(s * 4.4f, 9, 0.5f, 0.5f, 1.3f, 0.5f, 0x7FC04E).on(s * 3.9f, 9, 0.1f, 0.4f, 0.9f, 0.4f, 0x6BAA40);
            }
        }
        b.skin(GRAIN);
    }

    /** An ear out of four parts from the brush upwards. turns: degrees to the outside at the foot and at each joint. */
    private static void longEar(Brush b, Motion m, int style, boolean bitten, float back, float... turns) {
        int[] k = BUNNIES[style];
        for (int i = 0; i < 4; i++) {
            // the parts reach into each other, more where the ear is bent
            float w = LONG_EAR[i][0], h = LONG_EAR[i][1], d = 1.2f - i * 0.06f, low = i == 0 ? 0 : turns[i] > 40 ? 0.9f : 0.3f;
            b.turnZ(-turns[i]);
            if (i > 0) b.turnX(-back);
            int fur = style == 6 ? PASTEL[(i * 2 + 5) % 6] : own(m, i == 3 ? k[1] : k[0]);
            b.skin(style == 5 ? SMOOTH : FUR);
            if (bitten && i > 1) {
                // somebody has tasted the chocolate
                if (i == 3) break;
                b.on(-0.5f, -low, 0, w - 1, h * 0.8f + low, d, fur).on(0, -low, 0, w, h * 0.4f + low, d - 0.02f, fur).on(-0.8f, h * 0.7f, 0, 0.8f, h * 0.3f, d - 0.04f, fur);
            } else b.on(0, -low, 0, w, h + low, d, i == 3 && style == 7 ? shade(fur, 0.85f) : fur);
            if (i < 3) Props.patch(b, -w * 0.28f, i == 0 ? 0.4f : 0.1f - low, d / 2 + 0.02f, w * (bitten && i == 2 ? 0.3f : 0.56f), h * (i == 2 ? 0.75f : 1) - (i == 0 ? 0.4f : 0.1f - low), k[2]);
            if (style == 4 && i == 1) b.push().skin(SMOOTH).move(0, 0, 0.62f).pixels(SCAR, -1.3f, 0.4f, 0.02f, 0.4f, 0, 0xC2182B).pop();
            b.move(0, h, 0);
        }
    }

    private static final String[] SCAR = {
            "a.....",
            "aa...a",
            "....aa",
            ".....a"};

    // ---------- fox ears ----------

    private static final String[] FOX_EAR = {
            "...b...",
            "..bbb..",
            "..aaa..",
            ".aaaaa.",
            ".aaaaa.",
            "aaaaaaa",
            "aaaaaaa",
            "aaaaaaa"}, FOX_INSIDE = {
            ".......",
            ".......",
            "...a...",
            "..aaa..",
            "..aaa..",
            "..aba..",
            ".babab.",
            ".bbbbb."}, FOX_STARS = {
            ".......",
            "...A...",
            ".......",
            ".A.....",
            ".....A.",
            ".......",
            "A.....A",
            "......."}, CHEEK = {
            "aaa",
            "abb",
            ".bb",
            "..b"};

    /** Fur, tips, inside, white fur, size. */
    private static final int[][] FOXES = {
            {0xE8792B, 0x33231F, 0x4A2E26, 0xFFF3E2},
            {0xF2F5F9, 0x9AA6B8, 0x8A94A8, 0xFFFFFF},
            {0xE6C08A, 0xC9995E, 0xF0B49A, 0xFFF6E8},
            {0xFAF7F4, 0xD8262E, 0xF08A90, 0xFFFFFF},
            {0x23264A, 0x8C7BFF, 0x4A3F8E, 0x6C62B8},
            {THEME, 0x2A2730, 0x3A3540, 0xFFFFFF}};

    /** Big pointed ears with white fur inside, and the cheeks of a fox. */
    static void fox(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, FOXES.length);
        int[] k = FOXES[style];
        int fur = own(m, k[0]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.9f, 8.1f, 0.2f);
            lean(b, m, 16).size(s * (style == 2 ? 1.32f : 1), style == 2 ? 1.32f : 1, 1).turnZ(-13 - twitch(t, s + 31)).turnY(12);
            b.skin(FUR).pixels(FOX_EAR, -2.73f, 0, -0.7f, 0.78f, 1.4f, fur, k[1]).pixels(FOX_INSIDE, -2.73f, 0, 0.72f, 0.78f, 0, k[2], k[3]);
            // tufts at the foot of the ear
            if (!b.rough) b.on(-1.3f, 0, 0.8f, 1.2f, 1.3f, 0.6f, k[3]).on(0.3f, 0, 0.85f, 1.7f, 0.9f, 0.7f, k[3]);
            if (style == 4) Props.sheet(b.skin(SMOOTH), FOX_STARS, -2.73f, 0, 0.75f, 0.78f, 0xE6E0FF);
            b.pop();
            b.push().size(s, 1, 1).move(4.45f, 1.1f, 2.9f).turnY(90).skin(FUR).pixels(CHEEK, 0, 0, 0, 1, 0.7f, fur, k[3]).pop();
        }
        if (style == 0 && !b.rough) {
            // sweet berries behind the ear
            b.push().move(-4.7f, 8, 1.4f).turnZ(24 + 3 * wave(t, 0.4f)).skin(GRAIN);
            b.on(0, 0, 0, 0.5f, 2.6f, 1.5f, 0x3F7A34).on(0.2f, 1.2f, 1, 0.5f, 1.9f, 1.2f, 0x5E9A40);
            b.skin(SMOOTH).cube(-0.3f, 0.6f, 0.8f, 1.1f, 0xD8262E).cube(-0.4f, 1.5f, -0.3f, 0.95f, 0xF04A44).pop();
        } else if (style == 1) Props.snow(b, t, 9, 6, 16, 11, 0xFFFFFF, 91);
        else if (style == 3) {
            // two foxfires circle around the head
            for (int i = 0; i < 2; i++) {
                float a = t * 34 + i * 180;
                b.push().move(sin(a) * 7.4f, 10 + 1.2f * wave(t + i * 0.7f, 0.3f), cos(a) * 7.4f);
                flame(b, t, i + 60, 0.9f, Props.SOUL);
                b.pop();
            }
        } else if (style == 4 && !b.rough) for (int i = 0; i < 4; i++) Props.glint(b, sin(i * 100) * 5, 11 + i, cos(i * 100) * 3, 3, t, i + 160, 0xCFC6FF);
        b.skin(GRAIN);
    }

    // ---------- gills ----------

    /** Body, gills, light ends of the gills: the colors of the axolotl buddy. */
    private static final int[][] AXOLOTLS = {
            {0xFFB3D0, 0xE0518C, 0xF98DB8},
            {0x7B5B46, 0x8A3F5C, 0xBB6C86},
            {0xFFCF45, 0xF0862C, 0xFFB765},
            {0xBCE9F2, 0xE8658C, 0xFFA3BC},
            {0x5866DB, 0xEC8A26, 0xFFC861},
            {THEME, THEME, THEME}};
    private static final String[] GILL = {
            "..c..",
            ".cac.",
            "cbabc",
            ".bab.",
            "cbabc",
            ".bab.",
            "cbabc",
            ".bab."}, FRILL = {
            "b..b.b..b",
            "aa.aaa.aa",
            "aaaaaaaaa"};

    /** Three gills on each side and a frill on top. They wave slowly like in water, and fold back when their wearer runs. */
    static void axolotl(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, AXOLOTLS.length);
        int[] k = AXOLOTLS[style];
        boolean theme = style == 5;
        int body = theme ? mix(m.color, 0xFFFFFF, 0.45f) : k[0], gill = theme ? shade(m.color, 0.85f) : k[1], light = theme ? mix(m.color, 0xFFFFFF, 0.3f) : k[2];
        band(b, -0.3f, 2, body);
        b.push().move(0, 9, -0.3f).turnX(-14 - 26 * Math.max(0, m.swayZ) + 4 * wave(t, 0.35f)).skin(FUR).pixels(FRILL, -4.5f, 0, -0.3f, 1, 0.6f, gill, light).pop();
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {
            float flow = wave(t + s * 0.12f - i * 0.35f, 0.4f);
            b.push().size(s, 1, 1).move(4.5f, 7.3f - i * 2.1f, -0.2f - i * 0.4f).turnY(24 + i * 6 + 7 * flow + 34 * Math.max(0, m.swayZ)).turnZ(-44 - i * 33 + 5 * flow);
            b.skin(FUR).on(0, -0.4f, 0, 0.95f, 5, 0.9f, mix(body, gill, 0.35f));
            Props.sheet(b, b.rough ? FAR_GILL : GILL, -1.75f, 0.3f, 0.12f, 0.7f, light, gill, light);
            b.pop();
        }
        if (!b.rough) for (int i = 0; i < 4; i++) {
            // bubbles
            float p = fract(t * 0.3f + rnd(i + 70)), old = b.fade(Math.min(1, hill(p) * 4));
            b.skin(SMOOTH).cube((i % 2 == 0 ? 1 : -1) * (6.4f + rnd(i)) + 0.5f * wave(t + i, 0.7f), 6 + p * 9, rnd(i + 3) * 5 - 3, 0.6f + 0.5f * rnd(i + 9), alpha(0xBFF0FF, 0.55f));
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    private static final String[] FAR_GILL = {
            ".bbb.",
            ".bbb.",
            "bbbbb",
            "bbbbb",
            "bbbbb",
            "bbbbb",
            ".bbb.",
            ".bbb."};

    // ---------- sculk ----------

    private static final String[] SCULK = {
            "a..aa..a",
            ".aB..a..",
            "a..aB..a"}, WARDEN = {
            "......C..",
            "..C..bb.C",
            "..b..bb.b",
            ".bb.abb.b",
            ".bbaabbbb",
            "..aaaabb.",
            "..aaaaa..",
            "aaaaaa...",
            "aaa......"};

    /** Sculk has grown around the head. Its feelers listen: they shake and shine when they hear something, first of all steps. */
    static void sculk(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 5), glow = style == 4 ? m.color : style == 2 ? 0xC98BFF : 0x35F0E6;
        float heard = clamp(hill(part(fract(t * 0.2f), 0, 0.22f)) + m.speed * (0.5f + 0.5f * wave(t, 2)));
        int lit = mix(shade(glow, 0.5f), glow, 0.35f + 0.65f * heard);
        b.skin(GRAIN).ring(6.7f, 2.1f, 4.4f, 0.8f, 0x0B2029);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.skin(GRAIN).on(4.75f, 6.5f, 4.75f, 1.8f, 3, 1.8f, 0x10333F);
            if (!b.rough) {
                b.pixels(SCULK, -4, 6.75f, 5.23f, 1, 0, 0x17505C, lit);
                b.on(i % 2 == 0 ? 2 : -2, 8.6f, 4.8f, 1.7f, 0.8f, 0.9f, 0x10333F).on(i % 2 == 0 ? -2.4f : 1.9f, 8.6f, 4.85f, 1, 0.5f, 0.8f, 0x17505C);
            }
            boolean teeth = style == 3;
            if (style != 1) feeler(b.push().move(4.75f, 9.4f, 4.75f).turnY(45), t, i, teeth ? 0.75f : 1, glow, heard).pop();
            if (teeth) {
                // the teeth of a shrieker
                for (int x = -1; x <= 1; x += 2) b.push().move(x * 1.5f, 8.6f, 4.9f).turnX(14).skin(GRAIN).on(0, 0, 0, 1.6f, 1.6f, 0.9f, 0xB9B08A).on(-x * 0.2f, 1.5f, 0, 0.8f, 1.1f, 0.8f, 0xF0EAC8).pop();
            } else if (i > 0 && !b.rough) feeler(b.push().move(0, 8.7f, 4.8f), t, i + 9, 0.7f, glow, heard).pop();
            b.pop();
        }
        if (style != 3) echo(b, t, lit, heard);
        if (style == 1) for (int s = -1; s <= 1; s += 2) {
            // the big feelers of the warden
            b.push().move(s * 4.6f, 8, -0.6f).size(s, 1, 1).turnY(18 + 3 * wave(t, 0.3f)).turnZ(6 + 5 * wave(t + s * 0.1f, 0.35f) + 5 * heard * wave(t, 8));
            b.skin(GRAIN).pixels(WARDEN, -0.4f, -0.5f, -0.45f, 0.9f, 0.9f, 0x10333F, 0x1B6672, lit).pop();
        } else if (style == 2) {
            // the amethyst of a calibrated sensor
            b.skin(GRAIN).on(0, 8.3f, 0, 5, 0.6f, 5, 0x10333F);
            Props.crystal(b, 0, 8.9f, 0, 1.9f, 5, 0, 20, 0xA25BF0, 0xF0D8FF);
            for (int i = 0; i < (b.rough ? 0 : 3); i++) Props.crystal(b, sin(i * 120 + 40) * 1.4f, 8.9f, cos(i * 120 + 40) * 1.4f, 1.1f, 2.8f, 22, i * 120 + 40, 0x8F4CE0, 0xE8C8FF);
        } else if (style == 3) shriek(b, t, glow);
        b.skin(GRAIN);
    }

    /** A feeler that leans to +z. It gets thinner in three pieces, and its end shines when it hears something. */
    private static Brush feeler(Brush b, float t, int seed, float size, int glow, float heard) {
        float bend = 8 * wave(t + rnd(seed), 0.3f) + 8 * heard * wave(t + rnd(seed) * 0.1f, 8);
        int lit = mix(shade(glow, 0.6f), glow, heard);
        b.size(size).skin(GRAIN).on(0, 0, 0, 1.2f, 2.4f, 1.2f, 0x17505C).move(0, 2.2f, 0).turnX(16 + bend).turnZ(bend * 0.7f);
        b.on(0, 0, 0, 0.9f, 2.2f, 0.9f, 0x1F7682);
        if (!b.rough) b.on(seed % 2 == 0 ? 0.8f : -0.8f, 0.9f, 0, 0.8f, 0.6f, 0.6f, 0x1F7682);
        return b.move(0, 2, 0).turnX(12 + bend).turnZ(-bend).bright(true).skin(SMOOTH).on(0, 0, 0, 0.65f, 1.5f, 0.65f, lit).on(0, 1.4f, 0, 1, 0.9f, 1, mix(lit, 0xFFFFFF, 0.3f)).bright(false);
    }

    /** An echo shard at the forehead that beats like a heart. */
    private static void echo(Brush b, float t, int lit, float heard) {
        float beat = 1 + 0.12f * heard + 0.05f * wave(t, 0.8f);
        b.push().move(0, 8.4f, 5.5f).size(beat).skin(GEM).bright(true);
        b.taper(0, 0, 0, 1.9f, 1.1f, 2.1f, 0.2f, 0.2f, lit);
        b.taper(0, -1.7f, 0, 0.2f, 0.2f, 1.7f, 1.9f, 1.1f, shade(lit, 0.75f));
        b.bright(false).pop();
        if (!b.rough) Props.shine(b, 0, 8.6f, 6, 8, lit, 0.35f + 0.4f * heard);
    }

    /** Rings of sound that rise now and then, and lost souls between them. */
    private static void shriek(Brush b, float t, int glow) {
        b.skin(SMOOTH).on(0, 8.3f, 0, 6.6f, 0.5f, 6.6f, 0x06141A).bright(true);
        for (int i = 0; i < (b.rough ? 1 : 3); i++) {
            float p = part(fract(t * 0.2f - i * 0.05f), 0, 0.3f);
            if (p > 0 && p < 1) b.ring(9 + p * 8, 0.3f, 1 + p * 3.4f, 0.4f, alpha(glow, 0.7f * hill(p)));
            float q = fract(t * 0.24f + i / 3f), old = b.fade(Math.min(1, hill(q) * 3));
            b.cube(1.6f * sin(i * 120 + q * 200), 9 + q * 5, 1.6f * cos(i * 120 + q * 200), 0.9f - 0.4f * q, mix(glow, 0xFFFFFF, 0.4f));
            b.unfade(old);
        }
        b.bright(false);
    }
}
