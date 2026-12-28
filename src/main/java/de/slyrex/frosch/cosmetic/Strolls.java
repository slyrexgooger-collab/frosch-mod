package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The trails of version 5. */
final class Strolls {
    private Strolls() {
    }

    static void list() {
        Wardrobe.trail("paint", "Paint", 3.4f, Strolls::paint).style("Rainbow", 0xFF5C5C, 0x5CA8FF).style("Neon", 0xFF3CD8, 0x3CF0FF).style("Pastel", 0xFFC4DE, 0xBFE4FF).style("Ink", 0x1E1E28, 0x6E7488).style("Frog", 0x4CBB5A, 0xD8FF8A)
                .style("Lava", 0xFF6A1F, 0x8A1E0E).style("Gold", 0xFFC93A, 0xFFF3C0).style("Theme", 0x4ADE80).fresh();
        Wardrobe.trail("lanterns", "Lanterns", 4.2f, Strolls::lanterns).style("Red", 0xE0342C, 0xFFD25A).style("Wishes", 0xFFE0A0, 0xFF9A3C).style("Soul", 0x3FC8E0, 0xDFFFFF).style("Blossom", 0xFFB0D0, 0xFFFFFF).style("Pumpkin", 0xF08A24, 0xFFE27A)
                .style("Frog", 0x4CBB5A, 0xF6FFC8).style("Theme", 0x4ADE80).fresh();
    }

    // ---------- paint ----------

    /** The colors that follow each other; the first number of a row says how much they shine. */
    private static final int[][] PAINTS = {{0xFF4D4D, 0xFF9A3C, 0xFFE14D, 0x57D96B, 0x4DB8FF, 0x8A6BFF, 0xFF6BD0}, {0xFF2CCB, 0x9A3CFF, 0x2CC8FF, 0x2CFFB0, 0xF4FF3C, 0xFF7A2C}, {0xFFC4DE, 0xFFE0BC, 0xFFF7C4, 0xC8F5CC, 0xBFE4FF, 0xDCCBFF}, {0x1A1A24, 0x2A2A38, 0x20202C, 0x34343F},
            {0x3FA850, 0x7CDC5A, 0xB8F06A, 0x4CC87A}, {0xFF6A1F, 0xFFA52E, 0xE03A14, 0xB3260E}, {0xF2B52E, 0xFFD85A, 0xFFEFA0, 0xE09A20}};
    private static final String[][] SPLATS = {{"..aa..", ".aaaa.", "aaaaaa", "aaaaa.", ".aaaa.", "..a..."}, {".aa..", "aaaa.", "aaaaa", ".aaaa", "..a.."}, {".a.", "aaa", ".a."}, {"a"}, {".aaa..", "aaaaa.", ".aaaaa", ".aaaa.", "aaaa..", "a....."}};
    private static final float STEP = 0.3f;

    private static int[] paints(Motion m) {
        return m.style < PAINTS.length ? PAINTS[m.style] : new int[]{m.color, mix(m.color, 0xFFFFFF, 0.35f), mix(m.color, 0xFFFFFF, 0.6f), mix(m.color, 0, 0.25f)};
    }

    /** The color of the way after so many steps; one color flows into the next one. */
    private static int hue(int[] c, float n) {
        float p = fract(n / (c.length * 5f)) * c.length;
        return mix(c[(int) p % c.length], c[((int) p + 1) % c.length], smooth(p - (int) p));
    }

    /** A stroke with ragged edges, splashes beside it, and the big brush that paints it. */
    static void paint(Brush b, float t, Motion m, float life) {
        int[] c = paints(m);
        boolean shine = m.style == 1 || m.style == 5;
        Way w = new Way(b, t, m, life, 11);
        int[] last = {c[0]};
        b.skin(SMOOTH).bright(shine);
        w.tiles(STEP, true, (n, p) -> {
            last[0] = hue(c, n);
            float wet = part(p * life, 0, 0.25f), dry = 1 - smooth(part(p, 0.62f, 1)), half = 7.2f * (0.55f + 0.45f * wet) * (0.35f + 0.65f * dry);
            if (dry < 0.03f) return;
            int color = hue(c, n);
            float old = b.fade(Math.min(1, dry * 1.6f));
            // the bristles do not reach the edge everywhere
            float left = half - 2.6f * rnd(n * 3) * (rnd(n * 3 + 1) > 0.5f ? 1 : 0.3f), right = half - 2.6f * rnd(n * 5 + 7) * (rnd(n * 5 + 2) > 0.5f ? 1 : 0.3f);
            w.tile(-right, left, 0, 1, 0.4f, color);
            if (!b.rough) {
                int dark = mix(color, 0, 0.22f), light = mix(color, 0xFFFFFF, 0.38f);
                float a = lerp(-0.8f, 0.55f, rnd(n / 3 * 11)) * half, e = lerp(-0.7f, 0.7f, rnd(n / 4 * 13 + 5)) * half;
                w.tile(a, a + 0.9f, 0, 1, 0.5f, dark);
                if (n % 4 != 3) w.tile(e, e + 0.7f, 0, 1, 0.52f, light);
            }
            b.unfade(old);
        });
        w.every(0.75f, true, (n, p) -> {
            float k = back(clamp(p * life * 5 - 0.3f * rnd(n))) * (1 - smooth(part(p, 0.7f, 1)));
            if (k < 0.05f) return;
            int color = hue(c, n * 0.75f / STEP + 9), side = Way.side(n);
            for (int i = 0; i < (b.rough ? 1 : 3); i++) {
                String[] art = SPLATS[i == 0 ? n % 2 == 0 ? 0 : 4 : i == 1 ? 1 : 2 + n % 2];
                float s = k * (i == 0 ? 0.75f : 0.6f), x = side * (i == 0 ? 9.5f + 2.5f * rnd(n) : i == 1 ? -10 - 2 * rnd(n + 9) : 13 + 3 * rnd(n + 4));
                b.push().move(x, 0.42f + 0.04f * i, 5 * rnd(n * 3 + i) - 2.5f).turnY(90 * (n + i)).turnX(-90).pixels(art, -art[0].length() / 2f * s, -art.length / 2f * s, 0, s, 0, color).pop();
            }
            // drops that still fly
            float fly = part(p * life, 0, 0.45f);
            if (fly < 1 && !b.rough) for (int i = 0; i < 2; i++) b.push().move(side * (i == 0 ? 1 : -1) * (6 + 6 * fly), 8 * hill(fly), 0).turnY(n * 40).cube(0, 0, 0, 1.3f * (1 - 0.5f * fly), color).pop();
        });
        b.bright(false);
        w.behind(1.15f, true, (n, p) -> {
            float k = w.stay(p);
            if (k > 0.03f) b.size(k).turnY(10 * wave(t, 1.3f)).move(3.4f * wave(t, 1.3f), 0, 0).turnX(-32).turnZ(13 * wave(t + 0.1f, 1.3f));
            if (k > 0.03f) brush(b, m, last[0], shine);
        });
        b.skin(GRAIN);
    }

    /** A wide brush that stands on its bristles. */
    private static void brush(Brush b, Motion m, int color, boolean shine) {
        boolean ink = m.style == 3;
        int wood = ink ? 0x2A2A30 : m.style == 6 ? 0xFFF3D0 : 0xC8853E, metal = m.style == 6 ? 0xE0A020 : 0xC4CAD4;
        b.bright(shine).skin(STRAW).on(0, 0, 0, ink ? 3 : 8, 2.4f, ink ? 3 : 2.4f, color).bright(false).on(0, 2.3f, 0, ink ? 3.4f : 7.6f, 2, ink ? 3.4f : 2.1f, ink ? 0xF2EEE4 : 0xE8D0A0);
        b.skin(METAL).on(0, 4.2f, 0, ink ? 3.6f : 8.2f, 1.9f, ink ? 3.6f : 2.6f, metal);
        if (!b.rough) b.on(0, 4.8f, 0, ink ? 3.7f : 8.3f, 0.5f, ink ? 3.7f : 2.7f, shade(metal, 0.75f));
        b.skin(WOOD).on(0, 6, 0, ink ? 2 : 6, 1.6f, 2, wood).on(0, 7.5f, 0, 2.2f, 7, 1.7f, wood).on(0, 14.4f, 0, 2.8f, 1.6f, 2, mix(wood, 0xFFFFFF, 0.2f));
        if (!b.rough) b.skin(SMOOTH).on(0, 12.4f, 0, 2.3f, 0.9f, 1.8f, color);
    }

    // ---------- lanterns ----------

    /** Paper, its light, frame, tassel, glow. */
    private static final int[][] LAMPS = {{0xD82C26, 0xFF6A4A, 0x4A1A12, 0xFFC93A, 0xFF8A4A}, {0xFFD890, 0xFFF3CC, 0xC88A4A, 0xFFB45C, 0xFFB45C}, {0x2A9CB8, 0x8CF4FF, 0x1C3A48, 0x5FF0E8, 0x5FE8FF}, {0xFFA8CC, 0xFFE0EE, 0x9A5A78, 0xFFFFFF, 0xFFB7D8}, {0xE87A1C, 0xFFB04A, 0x4A7A2A, 0x6FA33B, 0xFFA83C}, {0x3FA850, 0x9CF08A, 0x1C5A30, 0xF2C84A, 0x9CF08A}};
    private static final String[] LUCK = {"..a..", "aaaaa", ".aaa.", "aaaaa", "..a..", ".aaa."}, GRIN = {"a..a", "aa.aa", ".....", "a.a.a", "aaaaa", ".a.a."}, FROG = {"bb..bb", "ba..ab", "......", "a....a", ".aaaa."}, BLOOM = {".a.a.", "aabaa", ".bbb.", "aabaa", ".a.a."}, FLAMES = {"..a..", ".aa..", ".aaa.", "aabaa", "abbba", ".bbb."};

    /** They come out of the ground, light up and drift away into the sky. */
    static void lanterns(Brush b, float t, Motion m, float life) {
        int kind = m.style, k = m.color;
        int[] c = kind < LAMPS.length ? LAMPS[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.55f), mix(k, 0, 0.6f), 0xFFE27A, k};
        Way w = new Way(b, t, m, life, 13);
        w.every(1.35f, true, (n, p) -> {
            float age = p * life, up = smooth(part(age, 0.1f, 0.7f)), k1 = back(clamp(age * 3.5f)) * (1 - smooth(part(p, 0.8f, 1)));
            if (k1 < 0.04f) return;
            float y = 1.5f * up + 27 * p * p + 7 * p, drift = 5 * p * wave(n + age * 0.35f, 1), x = Way.side(n) * (5 + 3.5f * rnd(n * 3)) + drift;
            // a warm spot on the ground, smaller the higher it flies
            if (!b.rough) {
                b.push().move(x, 0.3f, 0).light(true).disc(8, 0, 0, alpha(c[4], 0.34f * (1 - p)), 7 * k1, 0x01000000 | c[4] & 0xFFFFFF);
                b.light(false).pop();
            }
            b.push().move(x, y, 2 * wave(n * 0.7f + age * 0.3f, 1)).turnY(n * 53 + age * 24).turnZ(6 * wave(age + n, 0.6f)).size(k1 * (0.92f + 0.2f * rnd(n + 2)));
            lantern(b, t + n * 0.37f, kind, n, c);
            b.pop();
        });
        // sparks that rise between them
        b.bright(true);
        w.every(0.8f, true, (n, p) -> {
            if (b.rough) return;
            float a = hill(p);
            float old = b.fade(a);
            AuraKit.spark(b, -Way.side(n) * (3 + 7 * rnd(n)), 2 + 20 * p * rnd(n + 7, 0.6f, 1.2f), 6 * rnd(n + 3) - 3, 0.9f, n * 40 + t * 60, n % 3 == 0 ? 0xFFFFFF : c[4]);
            b.unfade(old);
        });
        b.bright(false).skin(GRAIN);
    }

    /** One lantern that hangs at its top; it is about 7 high. */
    private static void lantern(Brush b, float t, int kind, int n, int[] c) {
        float light = 0.85f + 0.15f * noise(t * 6, n);
        int paper = shade(c[0], light), glow = shade(c[1], light);
        b.skin(SMOOTH).bright(true);
        if (kind == 1) {
            // a wish lantern: wide at the top, open below, with a flame in it
            b.taper(0, 1.2f, 0, 3.8f, 3.8f, 4.6f, 5.4f, 5.4f, paper);
            b.on(0, 5.7f, 0, 4.4f, 0.8f, 4.4f, glow).on(0, 1.1f, 0, 3.4f, 1.6f, 3.4f, glow);
            b.bright(false).ring(0.7f, 0.5f, 1.7f, 0.3f, c[2]);
            if (!b.rough) b.push().move(0, -0.4f, 0).turnY(t * 50).bright(true).pixels(FLAMES, -0.75f, 0, 0, 0.3f, 0, 0xFF9A3C, 0xFFF3B0).turnY(180).pixels(FLAMES, -0.75f, 0, 0, 0.3f, 0, 0xFF9A3C, 0xFFF3B0).bright(false).pop();
        } else if (kind == 4) {
            b.on(0, 0.4f, 0, 5, 4.4f, 5, paper);
            for (int i = 0; i < (b.rough ? 1 : 4); i++) b.pixels(GRIN, -1.5f, 1, 2.53f, 0.6f, 0, 0xFFF0A0).turnY(90);
            b.bright(false).skin(WOOD).on(0, 4.7f, 0, 1.1f, 1.3f, 1.1f, c[2]);
            if (!b.rough) b.skin(SMOOTH).on(1.1f, 4.75f, 0, 1.6f, 0.3f, 1.1f, c[3]);
        } else {
            b.on(0, 0.9f, 0, 4.4f, 4.2f, 4.4f, paper).on(0, 1.9f, 0, 4.9f, 2.2f, 4.9f, glow);
            String[] sign = kind == 5 ? FROG : kind == 3 ? BLOOM : LUCK;
            int ink = kind == 0 ? 0xFFE27A : kind == 5 ? 0x14381C : 0xFFFFFF;
            if (!b.rough) for (int i = 0; i < 4; i++) b.pixels(sign, -sign[0].length() * 0.19f, 1.9f, 2.48f, 0.38f, 0, ink, kind == 5 ? 0xFFFFFF : 0xFFE27A).turnY(90);
            b.bright(false).skin(WOOD).on(0, 5, 0, 3.2f, 0.7f, 3.2f, c[2]).on(0, 0.3f, 0, 3.2f, 0.7f, 3.2f, c[2]);
            if (!b.rough) b.skin(SMOOTH).push().move(0, 0.3f, 0).turnZ(12 * wave(t, 0.8f)).box(-0.2f, -1, -0.2f, 0.4f, 1, 0.4f, c[3]).box(-0.45f, -2.6f, -0.45f, 0.9f, 1.7f, 0.9f, c[3]).pop().on(0, 5.7f, 0, 0.5f, 1, 0.5f, c[3]);
        }
        AuraKit.gleam(b, 0, 3, 0, 15, c[4], 0.4f);
    }
}
