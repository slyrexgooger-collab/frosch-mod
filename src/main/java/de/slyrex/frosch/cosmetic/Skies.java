package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Crowns.THEME;
import static de.slyrex.frosch.cosmetic.Crowns.own;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Weather, stars and lights over a head: clouds, saucers, rainbows, planets and candles. The head is the same as in
 * {@link Crowns}; its hair ends at a height of 8.5. What floats stays behind a little when the wearer moves.
 */
final class Skies {
    /** A color that is left out. */
    private static final int NONE = 0x01000000;

    private Skies() {
    }

    // ---------- clouds ----------

    /** Top and bottom of the cloud, and what falls out of it. */
    private static final int[][] CLOUDS = {
            {0x6A7186, 0x363A48, 0x7FC4FF},
            {0xF4F8FC, 0xB4C2D6, 0xFFFFFF},
            {0xFFFFFF, 0xD3E2F4, 0xFFD23C},
            {0x93A6BA, 0x56687E, 0x7FC4FF},
            {0xFFD3E8, 0xF493C2, 0xFFFFFF},
            {0x6E3430, 0x2A1214, 0xFF8A1E},
            {0x4A2F78, 0x1A1030, 0xD07BFF},
            {0x6A7186, 0x363A48, THEME}};
    private static final int[] SPRINKLES = {0xFF5D7A, 0xFFD23C, 0x5FD0FF, 0x8BE36A, 0xFFFFFF, 0xB07BFF};
    private static final String[] SMILE = {
            "a...a",
            ".aaa."};

    /** A small cloud with its own weather. */
    static void storm(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, CLOUDS.length);
        int[] k = CLOUDS[style];
        int drop = own(m, k[2]), top = style == 7 ? mix(k[0], m.color, 0.45f) : k[0], bottom = style == 7 ? mix(k[1], m.color, 0.3f) : k[1];
        float y = 15.4f + 0.5f * wave(t, 0.2f), hair = 8.5f - y, f = fract(t * 0.31f);
        boolean flash = (style == 0 || style > 5) && (f < 0.035f || f > 0.06f && f < 0.1f);
        b.push().move(m.swayX * 1.4f, y, -m.swayZ * 1.8f);
        if (style == 2) sun(b, t, hair);
        b.skin(FUR).bright(flash);
        Props.cloud(b, t, 0, 0, 0, 1, flash ? mix(drop, 0xFFFFFF, 0.8f) : top, flash ? mix(drop, 0xFFFFFF, 0.5f) : bottom);
        if (style == 4 || style == 6) b.cube(0, 0.3f, 2.3f, 6, 3.2f, 3, mix(bottom, top, 0.8f));
        b.bright(false);
        switch (style) {
            case 1 -> {
                // some of it stays on the head
                b.on(0, hair - 0.1f, 0, 8.3f, 0.6f, 8.3f, 0xE8F1FA).on(-0.3f, hair + 0.4f, 0.2f, 6, 0.7f, 5.6f, 0xFFFFFF).on(0.7f, hair + 1, -0.4f, 3, 0.5f, 2.8f, 0xFFFFFF);
                Props.snow(b, t, 14, 4.8f, -1.6f, 8, 0xFFFFFF, 21);
            }
            case 2 -> {
            }
            case 3 -> {
                rain(b, t, 6, hair, drop);
                for (int i = 0; i < (b.rough ? 2 : 5); i++) littleFrog(b, t * 0.32f + i * 0.2f, i, hair);
            }
            case 4 -> {
                Props.eyes(b, t, 1.55f, 0.75f, 3.8f, 0.75f, 1.2f, 8);
                b.pixels(SMILE, -0.75f, -0.35f, 3.83f, 0.3f, 0, 0x14121A);
                for (int s = -1; s <= 1; s += 2) Props.patch(b, s * 2.2f - 0.5f, -0.35f, 3.83f, 1, 0.5f, 0xFF6FA4);
                b.bright(true).skin(SMOOTH);
                for (int i = 0; i < (b.rough ? 5 : 12); i++) {
                    float q = fract(t * 0.55f + rnd(i + 5)), old = b.fade(Math.min(1, 4 - 4 * q));
                    b.push().move((rnd(i * 3 + 1) - 0.5f) * 9.6f, lerp(-1.8f, hair, q), (rnd(i * 3 + 2) - 0.5f) * 6).turnZ(i * 50 + t * 120).cube(0, 0, 0, 0.35f, 1, 0.35f, SPRINKLES[i % 6]).pop();
                    b.unfade(old);
                }
            }
            case 5 -> {
                // the bottom glows, and lava drips out of it
                b.bright(true).skin(SMOOTH).on(0.1f, -2.8f, 0.2f, 8, 0.6f, 3.8f, 0xF2601A).on(0.8f, -3.1f, 0.4f, 4, 0.5f, 2, 0xFFC23C);
                for (int i = 0; i < (b.rough ? 4 : 9); i++) {
                    float q = in(fract(t * 0.7f + rnd(i + 5)));
                    b.on((rnd(i * 3 + 1) - 0.5f) * 8, lerp(-3, hair, q), (rnd(i * 3 + 2) - 0.5f) * 3.6f, 0.45f, 0.5f + 0.8f * q, 0.45f, mix(0xFFD23C, 0xE0470F, q));
                }
            }
            case 6 -> {
                // somebody looks out of the cloud
                boolean blink = fract(t * 0.21f) > 0.95f;
                b.bright(true);
                for (int s = -1; s <= 1 && !blink; s += 2) {
                    Props.patch(b, s * 1.6f - 0.85f, 0.1f, 3.83f, 1.7f, 0.65f, 0xC04DF0);
                    Props.patch(b, s * 1.6f - 0.3f, 0.1f, 3.86f, 0.6f, 0.65f, 0xFFD6FF);
                }
                b.skin(SMOOTH);
                for (int i = 0; i < (b.rough ? 5 : 12); i++) {
                    // sparks of a portal are drawn into it
                    float q = fract(t * 0.5f + rnd(i + 5)), a = rnd(i) * 360 + q * 120, r = 5.4f * (1 - q * 0.6f), old = b.fade(Math.min(1, hill(q) * 3));
                    b.cube(sin(a) * r, lerp(hair, -2, q), cos(a) * r, 0.6f - 0.25f * q, i % 3 == 0 ? 0x8A3FE0 : drop);
                    b.unfade(old);
                }
            }
            default -> rain(b, t, 14, hair, drop);
        }
        if (flash) {
            int s = (int) (t * 0.31f);
            Props.bolt(b, 7 * (rnd(s) - 0.5f), -2, 1, 2 * (rnd(s + 5) - 0.5f), hair, 0, b.rough ? 3 : 5, 0.5f, s, mix(drop, 0xFFFFFF, 0.4f));
        }
        b.bright(false).skin(GRAIN).pop();
    }

    /** Drops that fall from the cloud and splash on the hair. */
    private static void rain(Brush b, float t, int n, float hair, int color) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? n / 2 : n); i++) {
            float q = fract(t * 1.5f + rnd(i + 5)), x = (rnd(i * 3 + 1) - 0.5f) * 9.4f, z = (rnd(i * 3 + 2) - 0.5f) * 7;
            if (q < 0.85f) b.on(x, lerp(-3, hair, q / 0.85f), z, 0.22f, 1.1f, 0.22f, alpha(color, 0.8f));
            else if (Math.abs(x) < 4.4f) b.push().move(x, 0, z).flat(GLINT, hair + 0.08f, 1 + 9 * (q - 0.85f), alpha(color, 5 * (1 - q))).pop();
        }
        b.bright(false);
    }

    /** The square sun looks out behind the cloud. */
    private static void sun(Brush b, float t, float hair) {
        b.push().move(3.6f, 3 + 0.4f * wave(t, 0.15f), -1.8f).turnZ(t * 9).bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) b.push().turnZ(i * 90).on(0, 3.2f + 0.3f * wave(t, 0.6f), 0, 1.5f, 1.1f, 0.6f, 0xFFD84A).turnZ(45).on(0, 3.1f, 0, 0.9f, 0.8f, 0.6f, 0xFFC02E).pop();
        b.cube(0, 0, 0, 5, 5, 1.2f, 0xFFDF5E).cube(0, 0, 0, 3.6f, 3.6f, 1.5f, 0xFFF3B0);
        b.pop().bright(false);
        if (b.rough) return;
        b.glow(3.6f, 3, -1.8f, 15, 0xFFC93A, 0.6f);
        b.light(true);
        b.tube(8, hair, 5.4f, 0x02FFE28A, -2, 3.2f, 0x3AFFE28A);
        b.light(false);
    }

    /** A little frog falls out of the cloud, lands on the head and hops away. way counts its rounds. */
    private static void littleFrog(Brush b, float way, int i, float hair) {
        float p = fract(way), fall = part(p, 0, 0.42f), hop = part(p, 0.46f, 1), a = 360 * rnd(i * 7 + (int) way);
        float r = 1.6f + 6.5f * hop, y = hop > 0 ? hair + 9 * hop - 15 * hop * hop : lerp(-2, hair, in(fall)), old = b.fade(Math.min(1, 4 - 4 * hop));
        b.push().move(sin(a) * r, y, cos(a) * r).turnY(a).turnX(hop > 0 ? -20 + 50 * hop : 360 * (1 - fall)).skin(GRAIN);
        b.on(0, 0, 0, 1.9f, 1.2f, 1.8f, i % 2 == 0 ? 0x4ADE80 : 0x35B868);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 0.6f, 1.1f, 0.4f, 0.7f, 0.65f, 0.7f, 0x8CF7B2);
            if (b.rough) continue;
            b.on(s * 1, 0, -0.3f, 0.6f, 0.8f, 1.5f, 0x1FA55A);
            Props.patch(b, s * 0.6f - 0.16f, 1.25f, 0.77f, 0.32f, 0.4f, 0x0D2017);
        }
        Props.patch(b, -0.7f, 0.05f, 0.92f, 1.4f, 0.6f, 0xDCFFE6);
        b.pop();
        b.unfade(old);
    }

    // ---------- saucers ----------

    /** Hull, dark hull, lens, glass, beam. */
    private static final int[][] SAUCERS = {
            {0xC3CCDB, 0x7D889C, 0x9DFFC4, 0xA6F0FF, 0x80FFB0},
            {0xD9DEE6, 0x8A93A3, 0xF4FF9D, 0xD6F4FF, 0xEAFF8A},
            {0x5B4A8A, 0x2C2350, 0xFF6CF2, 0xE9B0FF, 0xD873FF},
            {0x7BC96A, 0x3F7A3A, 0xD6FF9D, 0xC9FFB0, 0x9DFF6A},
            {0xFFC93A, 0xB87A1E, 0xFFF0B0, 0xFFF3C9, 0xFFE27A},
            {0x3A3442, 0x1C1822, 0xFF9A2E, 0xD9D2FF, 0xFFA23A},
            {0x343A48, 0x1C2029, THEME, 0xDDEBFF, THEME}};

    /** A small saucer over the head whose beam pulls at the hair, or at a cow. */
    static void ufo(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, SAUCERS.length);
        int[] k = SAUCERS[style];
        int beam = own(m, k[4]);
        float y = 17.5f + 0.8f * wave(t, 0.3f), x = m.swayX * 1.2f, z = -m.swayZ * 1.6f;
        b.push().move(x, y, z).turnZ(5 * wave(t, 0.23f) - 8 * m.swayX).turnX(4 * wave(t, 0.31f) + 8 * m.swayZ);
        Props.saucer(b, t, k[0], k[1], own(m, k[2]), k[3]);
        b.move(0, 1.2f, -0.2f).size(0.36f);
        switch (style) {
            case 1, 2 -> alien(b, style == 1 ? 0xB9C4C9 : 0x8BE36A);
            case 3 -> slime(b, t);
            case 5 -> ghost(b, t);
            default -> {
                Props.rider(b, t, 5, style == 6 ? m.color : 0x4ADE80, style == 6 ? mix(m.color, 0xFFFFFF, 0.4f) : 0x8CF7B2, 0xDCFFE6);
                if (style == 4) {
                    b.skin(METAL).on(0, 5.9f, -0.8f, 4, 1.2f, 3.2f, 0xFFC93A);
                    for (int i = -1; i <= 1; i++) b.on(i * 1.5f, 7, -0.8f, 1, i == 0 ? 1.5f : 1, 3, 0xFFE28A);
                }
            }
        }
        b.pop();
        b.push().move(x * 0.5f, 0, z * 0.5f).light(true);
        b.tube(b.rough ? 4 : 8, 8.3f, 6.2f, alpha(beam, 0.03f), y - 1.2f, 2, alpha(beam, 0.36f));
        for (int i = 0; i < (b.rough ? 0 : 3); i++) {
            float p = fract(t * 0.6f + i / 3f), r = lerp(6, 2, p);
            b.disc(8, lerp(8.6f, y - 1.4f, p), r - 0.7f, alpha(beam, 0.01f), r, alpha(beam, 0.32f));
        }
        b.light(false).pop();
        if (style == 1) {
            b.push().move(x * 0.5f, 11 + 1.3f * wave(t, 0.13f), z * 0.5f).turnY(t * 38).turnZ(14 * wave(t, 0.19f)).turnX(10 * wave(t, 0.23f)).size(0.86f);
            cow(b, t);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** A head with big black eyes; like all pilots it is about 7 wide and stands on the brush. */
    private static void alien(Brush b, int skin) {
        b.skin(SMOOTH).on(0, 0, -0.2f, 3.4f, 2.4f, 3, shade(skin, 0.75f)).on(0, 2.2f, 0, 6.6f, 4, 5.2f, skin).on(0, 6.1f, -0.1f, 5, 0.9f, 4, mix(skin, 0xFFFFFF, 0.25f));
        for (int s = -1; s <= 1; s += 2) {
            Props.patch(b, s * 1.75f - 1, 3, 2.64f, 2, 2.4f, 0x0E0F16);
            Props.patch(b, s * 1.75f - 0.6f, 4.4f, 2.68f, 0.6f, 0.6f, 0xFFFFFF);
        }
    }

    private static void slime(Brush b, float t) {
        float squash = 0.09f * wave(t, 0.9f);
        b.size(1 + squash, 1 - squash, 1 + squash).skin(SMOOTH).on(0, 1, 0, 4.4f, 4.2f, 4.4f, 0x58A844);
        for (int s = -1; s <= 1; s += 2) Props.patch(b, s * 1.2f - 0.5f, 3.2f, 2.24f, 1, 1, 0x1C3A18);
        Props.patch(b, 0.1f, 2, 2.24f, 0.7f, 0.6f, 0x1C3A18);
        b.on(0, 0, 0, 6.6f, 6.2f, 6.6f, alpha(0x9AF07A, 0.5f));
    }

    private static void ghost(Brush b, float t) {
        b.move(0, 0.5f + 0.4f * wave(t, 0.5f), 0).skin(SMOOTH).on(0, 1, 0, 6, 5, 5, 0xF4F6FF).on(0, 6, 0, 4.4f, 0.8f, 3.6f, 0xFFFFFF);
        for (int i = -1; i <= 1; i++) b.on(i * 2.1f, i == 0 ? 0.3f : 0, 0, 1.6f, 1.1f, 4.8f, 0xDDE2F6);
        for (int s = -1; s <= 1; s += 2) Props.patch(b, s * 1.4f - 0.55f, 3.4f, 2.54f, 1.1f, 1.6f, 0x1A1824);
        Props.patch(b, -0.6f, 1.7f, 2.54f, 1.2f, 1.1f, 0x1A1824);
    }

    /** A cow that has lost the ground under its feet, 6 long. */
    private static void cow(Brush b, float t) {
        int hide = 0x4F3A2B, white = 0xEFEAE2;
        b.skin(FUR).cube(0, 0, 0, 2.6f, 2.2f, 3.8f, hide);
        b.push().move(0, 0.7f, 2.4f).turnX(9 * wave(t, 0.4f)).cube(0, 0, 0, 1.9f, 1.9f, 1.5f, hide).cube(0, -0.5f, 0.75f, 1.5f, 0.8f, 0.4f, 0xD9B8A8);
        Props.eyes(b, t, 0.6f, 0.3f, 0.76f, 0.45f, 0.5f, 3);
        if (!b.rough) for (int s = -1; s <= 1; s += 2) b.cube(s * 1.05f, 0.85f, 0, 0.35f, 0.7f, 0.35f, 0xD8D2C4);
        b.pop();
        if (!b.rough) b.cube(0.72f, 0.5f, 0.5f, 1.3f, 1.3f, 1.4f, white).cube(-0.74f, 0.1f, -1.1f, 1.25f, 1.7f, 1.3f, white).cube(0, -1.2f, -0.9f, 1.1f, 0.4f, 1.1f, 0xE8A9A0);
        for (int i = 0; i < 4; i++) b.push().move(i % 2 == 0 ? 0.85f : -0.85f, -0.9f, i < 2 ? 1.35f : -1.35f).turnX(24 * wave(t + i * 0.27f, 1.2f)).on(0, -1.6f, 0, 0.78f, 1.7f, 0.78f, shade(hide, 0.8f)).pop();
    }

    // ---------- rainbows ----------

    /** Six colors around each other, one pixel each: half a circle that is 18 wide and 9 high. */
    private static final String[] BOW = {
            "......aaaaaa......",
            "....aabbbbbbaa....",
            "...abbccccccbba...",
            "..abbccddddccbba..",
            ".abbcddeeeeddcbba.",
            ".abcdeeffffeedcba.",
            "abccdef....fedccba",
            "abcdef......fedcba",
            "abcdef......fedcba"}, MOON = {
            "..aa.",
            ".aa..",
            "aa...",
            "aa...",
            ".aa.a",
            "..aa."};
    private static final int[][] BOWS = {
            {0xFF4D5E, 0xFF9B3D, 0xFFE14D, 0x55E07A, 0x4DB4FF, 0xA873FF},
            {0xFFADC4, 0xFFCDA3, 0xFFF1AC, 0xBDF0C7, 0xB2DAFF, 0xD6C0FF},
            {0x27347E, 0x3A4FB0, 0x5573DC, 0x7C9CF2, 0xA9C4FF, 0xE6EFFF},
            {0x6A0F14, 0xA81C16, 0xE0470F, 0xFF7A1E, 0xFFB03A, 0xFFE68A}};

    /** Top and bottom of the clouds at both ends. */
    private static final int[][] FEET = {
            {0xFFFFFF, 0xD5E2F4},
            {0xFFE9F3, 0xF7B9D5},
            {0x6474B4, 0x2E3766},
            {0xFFFFFF, 0xD5E2F4},
            {0xFFFFFF, 0xD5E2F4},
            {0x7A302C, 0x3A1416},
            {0xF4FCFF, 0xA9CFE8},
            {0xFFFFFF, 0xD5E2F4}};
    private static final int[] AURORA = {0x3CFFB0, 0x2FE0C8, 0x3FB4FF, 0x7F7BFF, 0xC86CFF, 0x7F7BFF, 0x3FB4FF, 0x2FE0C8, 0x3CFFB0};

    /** The colors of a rainbow from the outside to the inside. */
    private static int[] bow(float t, Motion m, int style) {
        if (style < 6) return BOWS[style == 5 ? 3 : style > 2 ? 0 : style];
        int[] c = new int[6];
        // the aurora flows, and the theme color goes from dark to light
        for (int i = 0; i < 6; i++) c[i] = style == 6 ? ramp(AURORA, fract(i / 9f + t * 0.12f)) : i < 3 ? shade(m.color, 0.5f + i * 0.2f) : mix(m.color, 0xFFFFFF, (i - 2) * 0.2f);
        return c;
    }

    /** A rainbow of pixels that stands with both ends in small clouds on the head. */
    static void rainbow(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, FEET.length);
        int[] c = bow(t, m, style), feet = FEET[style];
        b.push().move(m.swayX * 0.6f, 9.6f + 0.25f * wave(t, 0.3f), -m.swayZ * 0.8f).turnX(-4 * m.swayZ).bright(true).skin(SMOOTH);
        if (b.rough) Props.sheet(b, BOW, -9, 0, 0.6f, 1, c);
        else {
            // the first and the last color are thick and close the sides, the ones between them need only a front and a back
            b.pixels(BOW, -9, 0, -0.6f, 1, 1.2f, c[0], NONE, NONE, NONE, NONE, c[5]);
            Props.sheet(b, BOW, -9, 0, 0.6f, 1, NONE, c[1], c[2], c[3], c[4], NONE);
        }
        b.bright(false).skin(FUR);
        Props.cloud(b, t, -6.2f, -0.1f, 0, 0.6f, feet[0], feet[1]);
        if (style == 3) pot(b);
        else Props.cloud(b, t + 3, 6.2f, -0.1f, 0, 0.6f, feet[0], feet[1]);
        if (style == 2) {
            b.bright(true).skin(SMOOTH).push().move(0, 6.4f + 0.2f * wave(t, 0.4f), 1.3f).turnZ(8 * wave(t, 0.2f)).pixels(MOON, -1.75f, -2.1f, -0.35f, 0.7f, 0.7f, 0xFFF3C0).pop();
            for (int i = 0; i < (b.rough ? 3 : 7); i++) {
                float a = i * 27 - 81, r = 10.6f + i % 2 * 1.4f, s = 1.5f + 0.5f * wave(t + rnd(i), 0.5f);
                b.push().move(sin(a) * r, cos(a) * r, i % 3 - 1).pic(STAR, s, s, i % 2 == 0 ? 0xFFF3C0 : 0xDCE8FF).pop();
            }
            b.bright(false);
        } else if (style == 4) {
            // a frog slides from one cloud to the other
            float p = fract(t * 0.17f), a = lerp(-80, 80, smooth(part(p, 0.1f, 0.85f)));
            b.push().move(sin(a) * 8.9f, cos(a) * 8.9f, 0).turnZ(-a).size(0.36f * Math.min(1, hill(p) * 6) + 0.01f).turnY(50);
            Props.rider(b, t, 9, 0x4ADE80, 0x8CF7B2, 0xDCFFE6);
            b.pop();
        } else if (style == 5) for (int s = -1; s <= 1; s += 2) Props.fire(b, s * 8.6f, 1, 0.8f, 1.1f, 3.6f, t, s + 30, Props.FIRE);
        // light runs along the bow
        if (!b.rough) for (int i = 0; i < 5; i++) {
            float a = -80 + 160 * fract(t * 0.16f + i / 5f);
            Props.glint(b, sin(a) * 8.6f, cos(a) * 8.6f, 0.9f, 3, t, i + 80, 0xFFFFFF);
        }
        b.skin(GRAIN).pop();
    }

    /** A pot full of gold at the right end of the rainbow. */
    private static void pot(Brush b) {
        b.push().move(6, 0, 0).skin(METAL).on(0, -1.3f, 0, 6.8f, 2.6f, 4.6f, 0x2E323C).on(0, -1.7f, 0, 5.4f, 0.5f, 3.6f, 0x23262E).on(0, 1.2f, 0, 7.4f, 0.6f, 5.2f, 0x434958);
        b.on(0, 1.5f, 0, 6.4f, 0.6f, 4.2f, 0xE8A92E);
        if (!b.rough) {
            b.on(-1.7f, 1.8f, 1.2f, 2.2f, 0.8f, 1.6f, 0xFFC93A).on(1.5f, 1.8f, 1.1f, 2.6f, 0.6f, 1.7f, 0xFFD75A).on(0.4f, 1.8f, -1.3f, 3.6f, 0.7f, 1.4f, 0xFFC93A).on(1.8f, 2.3f, 1.2f, 1.2f, 0.5f, 1, 0xFFF0B0);
            for (int s = -1; s <= 1; s += 2) b.on(s * 3.8f, -0.4f, 0, 0.6f, 1.3f, 1.6f, 0x434958);
        }
        b.pop();
    }

    // ---------- planets ----------

    /** A planet: its kind, size, how far it is from the middle, degrees per second, where it starts, and its two colors. */
    private record World(int kind, float size, float way, float speed, float start, int color, int second) {
    }

    private static final int ROCK = 0, EARTH = 1, STRIPES = 2, RINGS = 3, MEADOW = 4, NETHER = 5, END = 6;
    private static final World[][] SYSTEMS = {
            {new World(ROCK, 1.3f, 3.9f, 62, 20, 0xCC5230, 0x8E3418), new World(EARTH, 1.9f, 5.6f, 44, 130, 0x2F7BE0, 0x4FA84A), new World(STRIPES, 2.3f, 7.4f, 31, 250, 0xE6C695, 0xB07A4A), new World(RINGS, 1.6f, 9.2f, 22, 330, 0xEBD39A, 0xC9A865)},
            {new World(MEADOW, 1, 6.4f, 26, 0, 0, 0), new World(NETHER, 1, 6.4f, 26, 120, 0, 0), new World(END, 1, 6.4f, 26, 240, 0, 0)},
            {new World(ROCK, 1.4f, 4.6f, 75, 40, 0xB46CFF, 0x6A2FC0), new World(EARTH, 1.8f, 6.4f, 48, 160, 0x2C1F66, 0xFF7AD0), new World(RINGS, 1.6f, 8.6f, 30, 290, 0x5AA8FF, 0x9FE3FF)}};

    /** The moon as it gets smaller and bigger again: 'a' is lit, 'b' is dark. */
    private static final String[][] PHASES = new String[8][5];

    static {
        for (int p = 0; p < 8; p++) for (int y = 0; y < 5; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < 5; x++) {
                boolean corner = (x == 0 || x == 4) && (y == 0 || y == 4), lit = p <= 4 ? x < 5 - p * 1.25f : x >= (8 - p) * 1.25f;
                row.append(corner ? '.' : lit ? 'a' : 'b');
            }
            PHASES[p][y] = row.toString();
        }
    }

    /** Small planets out of blocks circle over the head. */
    static void planets(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 5);
        b.push().move(m.swayX, 13.2f + 0.3f * wave(t, 0.25f), -m.swayZ * 1.4f).turnX(11).turnZ(-7);
        switch (style) {
            case 1 -> portal(b, t);
            case 2 -> hole(b, t);
            case 3 -> moons(b, t);
            default -> {
                int light = style == 4 ? m.color : 0xFFC93A;
                b.bright(true).skin(SMOOTH).push().turnY(t * 25).cube(0, 0, 0, 2.9f, mix(light, 0xFFFFFF, 0.25f)).turnY(45).cube(0, 0, 0, 3.1f, 2, 3.1f, light).turnX(45).cube(0, 0, 0, 2, 3, 3, mix(light, 0xFFFFFF, 0.55f)).pop().bright(false);
                b.glow(0, 0, 0, 11, light, 0.7f);
            }
        }
        if (style != 3) {
            World[] all = SYSTEMS[style == 4 ? 0 : style];
            for (int i = 0; i < all.length; i++) {
                World w = all[i];
                float a = w.start + t * w.speed;
                if (!b.rough) orbit(b, w.way, style == 4 ? m.color : 0xFFFFFF);
                b.push().move(sin(a) * w.way, 0, cos(a) * w.way).size(w.size).turnZ(14).turnY(t * 30 + i * 50);
                // the theme gives every planet another shade
                planet(b, t, w.kind, style == 4 ? i % 2 == 0 ? mix(m.color, 0xFFFFFF, 0.55f) : shade(m.color, 0.75f) : w.color, style == 4 ? i % 2 == 0 ? m.color : mix(m.color, 0xFFFFFF, 0.4f) : w.second);
                b.pop();
            }
        }
        b.skin(GRAIN).pop();
        if (!b.rough) for (int i = 0; i < 4; i++) Props.glint(b, sin(i * 100 + 40) * 7, 12 + i % 3 * 2.2f, cos(i * 100 + 40) * 6, 2.4f, t, i + 180, 0xFFFFFF);
    }

    /** A thin line of light where a planet flies. */
    private static void orbit(Brush b, float r, int color) {
        b.light(true).disc(16, 0, r - 0.08f, alpha(color, 0.22f), r + 0.08f, alpha(color, 0.22f));
        b.light(false);
    }

    /** Another material around a corner of a cube of size 1: x, y and z are 1 or -1, w and h how much of the sides it takes. */
    private static void corner(Brush b, int x, int y, int z, float w, float h, int color) {
        b.cube(x * (0.52f - w / 2), y * (0.52f - h / 2), z * (0.52f - w / 2), w, h, w, color);
    }

    /** One planet around the brush. The first four kinds have a size of 1, the worlds of the game are about 3 wide. */
    private static void planet(Brush b, float t, int kind, int color, int second) {
        b.skin(GRAIN);
        if (kind < MEADOW) b.cube(0, 0, 0, 1, color);
        switch (kind) {
            case ROCK -> {
                if (b.rough) return;
                corner(b, 1, 1, 1, 0.45f, 0.4f, second);
                corner(b, -1, -1, -1, 0.5f, 0.35f, second);
            }
            case EARTH -> {
                corner(b, 1, 1, 1, 0.55f, 0.55f, second);
                corner(b, -1, -1, -1, 0.6f, 0.5f, second);
                if (b.rough) return;
                corner(b, -1, -1, 1, 0.35f, 0.4f, second);
                b.cube(0, 0.5f, 0, 0.6f, 0.08f, 0.6f, 0xFFFFFF);
                // its moon
                b.push().turnY(t * 70).cube(1.15f, 0.25f, 0, 0.32f, 0xC9CED8).pop();
            }
            case STRIPES -> {
                b.cube(0, 0.22f, 0, 1.03f, 0.15f, 1.03f, second);
                if (!b.rough) b.cube(0, -0.12f, 0, 1.03f, 0.2f, 1.03f, mix(second, color, 0.35f)).cube(0, -0.38f, 0, 1.02f, 0.1f, 1.02f, second).cube(0.2f, -0.12f, 0.45f, 0.3f, 0.16f, 0.18f, shade(second, 0.75f));
            }
            case RINGS -> {
                b.cube(0, 0.1f, 0, 1.03f, 0.18f, 1.03f, second).turnX(-16).ring(-0.05f, 0.1f, 0.75f, 0.4f, mix(color, 0xFFFFFF, 0.25f));
            }
            case MEADOW -> {
                // a piece of the overworld with a tree and a pond
                b.cube(0, -0.5f, 0, 2.9f, 1.4f, 2.9f, 0x8A5C3A).cube(0, -1.4f, 0, 1.7f, 0.8f, 1.7f, 0x7C7F86).cube(0, 0.45f, 0, 3, 0.7f, 3, 0x62B53C);
                b.skin(WOOD).on(-0.5f, 0.8f, -0.4f, 0.55f, 1.3f, 0.55f, 0x6B4A2C).skin(GRAIN).on(-0.5f, 1.8f, -0.4f, 2, 1.1f, 2, 0x3F8F34).on(-0.5f, 2.9f, -0.4f, 1.1f, 0.6f, 1.1f, 0x4FA63F);
                if (!b.rough) b.skin(SMOOTH).on(0.85f, 0.5f, 0.85f, 1.1f, 0.36f, 1.1f, 0x3F8FE8);
            }
            case NETHER -> {
                b.cube(0, -0.1f, 0, 2.9f, 1.8f, 2.9f, 0x7E2C2C).cube(0.2f, -1.4f, -0.1f, 1.8f, 1, 1.8f, 0x5C1F22);
                b.bright(true).skin(SMOOTH).on(0.7f, 0.5f, 0.7f, 1.6f, 0.4f, 1.6f, 0xFF7A1E).on(0.95f, -0.6f, 0.95f, 1.1f, 1.2f, 1.1f, 0xFFA22E);
                if (!b.rough) b.cube(-0.9f, -1.35f, 0.7f, 0.8f, 0.7f, 0.8f, 0xFFD98A);
                b.bright(false).skin(GRAIN).on(-0.7f, 0.8f, -0.6f, 0.5f, 1.4f, 0.5f, 0xE8D8C8).on(-0.7f, 2, -0.6f, 1.6f, 0.7f, 1.6f, 0xC2282E);
            }
            default -> {
                b.cube(0, 0.1f, 0, 3, 1.3f, 3, 0xE6E8AE).cube(0.1f, -0.9f, -0.1f, 1.9f, 0.9f, 1.9f, 0xC9CB90).cube(0, -1.6f, 0, 0.9f, 0.7f, 0.9f, 0xB3B57C);
                b.skin(METAL).on(-0.4f, 0.7f, -0.3f, 1, 1.9f, 1, 0x1E1530).bright(true).skin(GEM);
                b.push().move(-0.4f, 3.3f + 0.15f * wave(t, 0.7f), -0.3f).turnY(t * 80).turnX(45).cube(0, 0, 0, 0.95f, 0xF29BFF).pop().bright(false);
            }
        }
    }

    /** A portal to all three worlds stands in the middle. */
    private static void portal(Brush b, float t) {
        b.push().turnY(t * 22).skin(METAL);
        b.cube(0, 2, 0, 3.6f, 0.8f, 0.9f, 0x1E1530).cube(0, -2, 0, 3.6f, 0.8f, 0.9f, 0x1E1530).cube(-1.45f, 0, 0, 0.75f, 3.3f, 0.86f, 0x2A1E42).cube(1.45f, 0, 0, 0.75f, 3.3f, 0.86f, 0x2A1E42);
        b.bright(true).skin(GEM).cube(0, 0, 0, 2.2f, 3.3f, 0.35f, mix(0x7A2BE0, 0xB45CFF, noise(t * 2, 3))).bright(false).pop();
        b.glow(0, 0, 0, 9, 0x9A3CFF, 0.6f);
    }

    /** A black hole with a bright ring; small pieces fall into it. */
    private static void hole(Brush b, float t) {
        b.bright(true).skin(SMOOTH).push().turnY(t * 40).cube(0, 0, 0, 2.7f, 0x050109).pop();
        b.push().turnZ(12).turnY(-t * 120).ring(-0.2f, 0.4f, 1.9f, 0.5f, 0xFFF0D0).ring(-0.15f, 0.3f, 2.6f, 0.5f, 0xFF9A3C).pop();
        for (int i = 0; i < (b.rough ? 0 : 7); i++) {
            float p = fract(t * 0.35f + i / 7f), a = i * 140 + p * p * 400, r = lerp(8, 1.6f, p);
            b.cube(sin(a) * r, 0.2f * wave(t + i, 0.6f), cos(a) * r, 0.7f * (1 - p) + 0.15f, i % 2 == 0 ? 0xFFB45A : 0xB98CFF);
        }
        b.bright(false);
        b.glow(0, 0, 0, 11, 0xFF8A3C, 0.6f);
    }

    /** The full moon, and all the shapes it has during a month around it. */
    private static void moons(Brush b, float t) {
        b.bright(true).skin(GRAIN).push().turnY(t * 14).size(3.8f).cube(0, 0, 0, 1, 0xDDE2EC);
        if (!b.rough) {
            corner(b, 1, 1, 1, 0.4f, 0.35f, 0x9AA4B8);
            corner(b, -1, -1, 1, 0.3f, 0.45f, 0x9AA4B8);
            corner(b, 1, -1, -1, 0.5f, 0.3f, 0x9AA4B8);
            corner(b, -1, 1, -1, 0.35f, 0.3f, 0x9AA4B8);
        }
        b.pop();
        for (int i = 0; i < 8; i++) {
            b.push().turnY(i * 45 + t * 16).move(0, 0.5f * wave(t + i * 0.25f, 0.4f), 6.8f);
            Props.sheet(b, PHASES[i], -1.25f, -1.25f, 0.02f, 0.5f, 0xF4F1DC, 0x3A4054);
            b.pop();
        }
        b.bright(false);
        orbit(b, 6.8f, 0xBFD0FF);
        b.glow(0, 0, 0, 12, 0xAFC4FF, 0.3f);
    }

    // ---------- candles ----------

    /** Ring, its light parts, wax. */
    private static final int[][] CANDLES = {
            {0x24562F, 0x3F8A46, 0xFBF6EA},
            {0xFFC93A, 0xFFE28A, 0},
            {0x25272F, 0x4A505E, 0x33323C},
            {0xD98A24, 0xFFC24A, 0xFFD36B},
            {0, 0, 0xF6EFDD},
            {0xEEF1F6, 0xFFFFFF, THEME}};
    private static final int[] DYES = {0xD8322E, 0xF9801D, 0xFED83D, 0x80C71F, 0x3AB3DA, 0x4B5BD0, 0x9A3FC8, 0xF38BAA};
    private static final String[] COMB = {
            ".bb..bb..bb..bb..",
            "b..bb..bb..bb..bb",
            "b..bb..bb..bb..bb",
            ".bb..bb..bb..bb.."};

    /** Eight candles in a ring around the head. Their flames flicker and lean away from the wind. */
    static void candles(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, CANDLES.length);
        int[] k = CANDLES[style], fire = style == 2 ? Props.SOUL : Props.FIRE;
        if (style != 4) holder(b, t, style, k);
        for (int i = 0; i < 8; i++) {
            float a = i * 45, r = 5 / Math.max(Math.abs(sin(a)), Math.abs(cos(a))), h = i == 0 ? 4 : i % 2 == 0 ? 3 : 2.3f + 0.7f * cos(a);
            int wax = style == 1 ? DYES[i] : own(m, k[2]);
            b.push();
            if (style == 4) b.turnY(a + t * 12).move(0, 9.6f + i * 3 % 8 * 0.45f + 0.5f * wave(t + rnd(i) * 3, 0.25f), 6.6f);
            else b.move(sin(a) * r, 8.3f, cos(a) * r).turnY(a);
            candle(b, t, m, i, style == 4 ? 2.6f + i % 3 * 0.7f : h, wax, fire, a);
            b.pop();
        }
        if (style == 4 && !b.rough) for (int i = 0; i < 6; i++) Props.glint(b, sin(i * 60) * 5, 10 + i % 4 * 1.6f, cos(i * 60) * 5, 2.6f, t, i + 200, 0xFFE9A8);
        b.skin(GRAIN);
    }

    /** What the candles stand on: a wreath, a golden ring, iron, or a honeycomb. */
    private static void holder(Brush b, float t, int style, int[] k) {
        if (style == 0) {
            b.skin(GRAIN).on(0, 6.8f, 0, 10.6f, 1.3f, 10.6f, k[0]).on(0, 7, 0, 11.3f, 0.9f, 8.6f, k[1]).on(0, 7.02f, 0, 8.6f, 0.86f, 11.3f, k[1]);
            for (int i = 0; i < (b.rough ? 0 : 8); i++) {
                // needles and berries between the candles
                float a = i * 45 + 22.5f, r = 5.5f / Math.max(Math.abs(sin(a)), Math.abs(cos(a)));
                b.push().move(sin(a) * r, 7.3f, cos(a) * r).turnY(Math.round(a / 90) * 90).skin(GRAIN).turnX(30).on(0.5f, 0, 0, 1.5f, 1.6f, 0.4f, 0x4F9C50);
                b.skin(SMOOTH).cube(-0.6f, 0.3f, 0.5f, 0.95f, 0xE0202E).pop();
            }
            return;
        }
        b.skin(style == 3 ? GRAIN : METAL).ring(6.8f, 1.6f, 4.35f, 0.9f, k[0]);
        if (style == 2) b.ring(8, 0.4f, 4.3f, 1.1f, k[1]).ring(6.7f, 0.4f, 4.3f, 1.1f, k[1]);
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            b.push().turnY(i * 90);
            if (style == 3) b.pixels(COMB, -4.25f, 6.95f, 5.28f, 0.5f, 0, 0, k[1]).skin(SMOOTH).on(i - 1.5f, 5.6f, 5, 0.7f, 1.4f, 0.6f, 0xFFB52E);
            else if (style == 2) {
                // chains
                for (int x = -1; x <= 1; x += 2) b.push().move(x * 2.5f, 6.8f, 5.2f).turnZ(6 * wave(t + i * 0.2f + x, 0.4f)).on(0, -1.2f, 0, 0.7f, 1.3f, 0.25f, 0x5A6070).on(0, -2.2f, 0, 0.25f, 1.3f, 0.7f, 0x4A505E).pop();
            } else {
                b.skin(SMOOTH).bright(true).push().move(2.4f, 7.6f, 5.3f).turnZ(45).cube(0, 0, 0, 0.9f, 0.9f, 0.4f, style == 1 ? DYES[i * 2 + 1] : k[1]).pop().bright(false).skin(METAL);
            }
            b.pop();
        }
    }

    /** A candle on the brush, h high, with a drip of wax. turned says how far the brush looks away from the front. */
    private static void candle(Brush b, float t, Motion m, int i, float h, int wax, int[] fire, float turned) {
        int light = mix(wax, 0xFFFFFF, 0.35f);
        b.skin(SMOOTH).on(0, 0, 0, 1.6f, h, 1.6f, wax);
        if (!b.rough) {
            b.on(0, h - 0.35f, 0, 1.76f, 0.4f, 1.76f, light);
            float drip = 0.8f + 1.2f * rnd(i + 3);
            Props.patch(b, rnd(i) * 0.9f - 0.7f, h - drip - 0.35f, 0.83f, 0.5f, drip, light);
        }
        float tall = 0.8f + 0.4f * noise(t * 5, i * 17);
        b.push().move(0, h + 0.15f, 0).turnY(-turned).turnX(-42 * m.swayZ).turnZ(-42 * m.swayX + 7 * wave(t + rnd(i), 0.8f)).bright(true);
        b.on(0, 0.15f, 0, 0.95f, 0.9f, 0.95f, fire[2]).on(0, 0.95f, 0, 0.6f, 1.1f * tall, 0.6f, fire[1]);
        b.bright(false).pop();
        if (!b.rough) Props.shine(b, 0, h + 1.2f, 0, 5, fire[2], 0.5f);
    }
}
