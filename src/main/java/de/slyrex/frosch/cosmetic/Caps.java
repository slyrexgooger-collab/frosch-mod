package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Masks.*;

/** The hats and faces of version 5. The measures are explained in {@link Masks}. */
final class Caps {
    private Caps() {
    }

    static void list() {
        Wardrobe.hat("goggles", "Aviator", 4, Caps::aviator).style("Leather", 0x8A5632, 0xF0E2C4).style("Night", 0x2A2A34, 0xF0404A).style("Arctic", 0x5F86B8, 0xFFFFFF).style("Rose", 0xD8709C, 0xFFE9F2)
                .style("Frog", 0x2FA85C, 0xB6FF8A).style("Theme", 0x4ADE80).fresh();
        Wardrobe.hat("pancakes", "Pancakes", 9, Caps::pancakes).style("Syrup", 0xE0A85A, 0x8A4412).style("Berries", 0xE0A85A, 0x5B4FD0).style("Chocolate", 0x7A4A2C, 0xFFE27A).style("Strawberry", 0xF2B8A0, 0xF0405A)
                .style("Rainbow", 0xFF6B6B, 0x4DA8FF).style("Frog", 0x8CCB5A, 0x2FA85C).style("Theme", 0x4ADE80).fresh();
        Wardrobe.hat("beehive", "Beehive", 12, Caps::beehive).style("Straw", 0xF0BC48, 0xC98A26).style("Nest", 0xE09A3A, 0x8A5A2C).style("Wasps", 0xB9B2A4, 0x23211E).style("Candy", 0xFFA8CC, 0xFFFFFF)
                .style("Crystal", 0xB07AF0, 0xF0DCFF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.hat("lighthouse", "Lighthouse", 15, Caps::lighthouse).style("Red", 0xE0343C, 0xFFFFFF).style("Blue", 0x2F6FD0, 0xFFFFFF).style("Night", 0x2A2A36, 0xE8E8F0).style("Soul", 0x1F5E66, 0x5FF0E8)
                .style("Sunset", 0xFF8A4A, 0xFFD8A8).style("Theme", 0x4ADE80).fresh();
        Wardrobe.face("lollipop", "Lollipop", Caps::lollipop).style("Cherry", 0xF0304A, 0xFFFFFF).style("Lemon", 0xFFD928, 0xFFFFFF).style("Apple", 0x5FD03A, 0xFFFFFF).style("Cola", 0x7A3A1E, 0xFFE8C8)
                .style("Berry", 0x4D8CFF, 0xFF8CD0).style("Rainbow", 0xFF6B6B, 0x4DD7FF).style("Frog", 0x4ADE80, 0x1F7A44).style("Theme", 0x4ADE80).fresh();
        Wardrobe.face("sleepmask", "Sleeping mask", Caps::sleepmask).style("Night", 0x3A4490, 0xFFE27A).style("Rose", 0xF7A8C8, 0xFFFFFF).style("Frog", 0x4ADE80, 0x1F7A44).style("Panda", 0xF4F4F4, 0x23232B)
                .style("Awake", 0x3A3A46, 0xFFFFFF).style("Gold", 0xFFC93A, 0x8A5A10).style("Theme", 0x4ADE80).fresh();
        Wardrobe.face("fangs", "Fangs", Caps::fangs).style("Vampire", 0xFFFFFF, 0xF0202E).style("Beast", 0xF0E2C0, 0x8A5632).style("Shark", 0xFFFFFF, 0x5F7C94).style("Frost", 0xC8F4FF, 0x38C8F0)
                .style("Gold", 0xFFC93A, 0xFFF0A0).style("Theme", 0x4ADE80).fresh();
    }

    // ---------- the cap of a pilot ----------

    /** Leather, its shade, its light, fur, metal, glass, light on the glass. */
    private static final int[][] LEATHER = {{0x8A5632, 0x633A20, 0xA87048, 0xF0E2C4, 0xD79A3C, 0x2F9CB8, 0xD6F8FF}, {0x2E2E38, 0x1B1B22, 0x474756, 0x8E8E9C, 0xA8B0BC, 0xD0242E, 0xFFC0B8}, {0x5F86B8, 0x43648E, 0x86A8D2, 0xFFFFFF, 0xDCE4EE, 0xF09A2A, 0xFFF0C8},
            {0xD8709C, 0xA84E76, 0xF098BC, 0xFFE9F2, 0xF6CF72, 0x8A5CE0, 0xF0E0FF}, {0x2FA85C, 0x1C7A40, 0x5CD488, 0xE4FFD0, 0xC9D6A8, 0xF4FFE0, 0xFFFFFF}};
    private static final String[] PUPIL = {".aa.", "aaaa", "aaaa", ".aa."}, SPARK = {".a", "a."};

    /** A leather cap with fur. The goggles come down when it gets fast, and now and then for a look around. */
    static void aviator(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style < 5 ? m.palette(LEATHER) : new int[]{k, mix(k, 0, 0.32f), mix(k, 0xFFFFFF, 0.3f), 0xF4F0E4, 0xD8DEE8, mix(k, 0, 0.6f), mix(k, 0xFFFFFF, 0.7f)};
        b.skin(GRAIN).on(0, 5.8f, 0, 10.6f, 2.6f, 10.6f, c[0]).on(0, 8.3f, 0, 9.6f, 0.9f, 9.6f, c[0]).on(0, 9.1f, 0, 7.4f, 0.6f, 7.4f, c[2]).on(0, 8.35f, 0, 1.3f, 1.45f, 10, c[1]);
        b.box(-5.3f, 0.9f, -5.3f, 10.6f, 5, 1.1f, c[0]);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(GRAIN).box(s > 0 ? 4.25f : -5.35f, 0.7f, -4.3f, 1.1f, 5.2f, 5.8f, c[0]);
            if (!b.rough) b.box(s > 0 ? 4.6f : -5.45f, 2.6f, -2.6f, 0.85f, 2.2f, 2.2f, c[1]).box(s > 0 ? 4.6f : -5.5f, 3.1f, -2.1f, 0.9f, 1.2f, 1.2f, c[2]);
            b.skin(FUR).box(s > 0 ? 4.1f : -5.5f, 0.1f, -4.4f, 1.4f, 1.1f, 6, c[3]);
            if (b.rough) continue;
            b.push().move(s * 4.8f, 0.4f, 0.3f).turnX(14 * m.swayZ + 4 * wave(t + s * 0.2f, 0.4f)).skin(WOOD).box(-0.25f, -2.7f, -0.5f, 0.5f, 2.7f, 1, c[1]).skin(METAL).cube(0, -2.2f, 0, 0.7f, 0.8f, 1.3f, c[4]).pop();
        }
        b.skin(FUR).box(-5.45f, 0.1f, -5.45f, 10.9f, 1.1f, 1.4f, c[3]).box(-5.45f, 5.4f, 4.3f, 10.9f, 1.3f, 1.4f, c[3]);
        float p = fract(t * 0.083f), look = smooth(part(p, 0.6f, 0.635f)) - smooth(part(p, 0.86f, 0.9f)), down = Math.max(look, smooth(part(m.speed, 0.5f, 0.95f)));
        b.push().move(0, 8, -5.5f).turnX(22 * down).move(0, 0, 5.5f);
        b.skin(WOOD).ring(-0.5f, 1, 5.5f, 0.35f, c[1]).skin(METAL).cube(0, 0, 6.2f, 1.4f, 0.7f, 0.8f, c[4]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.4f, 0, 6).skin(METAL).cube(0, 0, 0.2f, 3.9f, 2.5f, 1.3f, c[4]).cube(0, 0, 0.2f, 2.7f, 3.7f, 1.32f, c[4]);
            b.skin(SMOOTH).bright(true).cube(0, 0, 0.4f, 2.9f, 1.7f, 1.1f, c[5]).cube(0, 0, 0.4f, 1.9f, 2.7f, 1.12f, c[5]);
            if (m.style == 4) b.pixels(PUPIL, -0.8f, -0.8f, 1, 0.4f, 0, 0x12261A);
            b.pixels(SPARK, -0.95f, 0.15f, 1.02f, 0.45f, 0, c[6]).bright(false).pop();
        }
        b.pop().skin(GRAIN);
    }

    // ---------- pancakes ----------

    /** The fried side, the soft edge, the sauce and its light. */
    private static final int[][] STACKS = {{0xC98640, 0xF4DCA2, 0x8A4412, 0xC4702A}, {0xC98640, 0xF4DCA2, 0x4A3AA8, 0x7C6CF0}, {0x5E341C, 0x9A6844, 0x331A0E, 0x6B3E22}, {0xD8906A, 0xFBE0D0, 0xFFF6F2, 0xFFFFFF}, {0, 0, 0xFFFFFF, 0xFFFFFF}, {0x7DB048, 0xD4F0A0, 0xFFF6E0, 0xFFFFFF}};
    private static final int[] RAINBOW = {0x8E5CF0, 0x3E9CFF, 0x42D66E, 0xFFD43A, 0xFF5C5C};

    /** A warm stack on a plate. The sauce runs down in slow drops. */
    static void pancakes(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < 6 ? m.palette(STACKS) : new int[]{mix(k, 0x5A3010, 0.25f), mix(k, 0xFFFFFF, 0.65f), mix(k, 0, 0.45f), mix(k, 0xFFFFFF, 0.25f)};
        b.skin(SMOOTH);
        Hats.plate(b, 7.6f, 8.6f, 0.6f, 1.6f, 0xCBD3E0);
        Hats.plate(b, 8.1f, 13, 0.6f, 2.4f, 0xF6F8FC);
        int n = 5;
        float h = 1.3f, topX = 0, topZ = 0;
        b.push().move(0, 8.7f, 0);
        for (int i = 0; i < n; i++) {
            float w = 11.2f - 0.7f * rnd(i + 2);
            topX = -m.swayX * 0.16f * i + 0.5f * (rnd(i + 11) - 0.5f);
            topZ = -m.swayZ * 0.16f * i + 0.5f * (rnd(i + 17) - 0.5f);
            int fried = kind == 4 ? RAINBOW[i] : c[0], soft = kind == 4 ? mix(RAINBOW[i], 0xFFFFFF, 0.55f) : c[1];
            b.push().move(topX, i * h, topZ).skin(GRAIN);
            if (b.rough) b.on(0, 0, 0, w, h - 0.1f, w * 0.86f, i % 2 == 0 ? fried : soft);
            else {
                cross(b, 0, w - 0.2f, 0.8f, soft);
                cross(b, 0.75f, w, 0.45f, fried);
            }
            b.pop();
        }
        // the sauce on top and over the edge
        b.move(topX, n * h - 0.12f, topZ).skin(SMOOTH);
        Hats.plate(b, 0, 8.4f, 0.35f, 1.7f, c[2]);
        if (!b.rough) b.on(0.5f, 0.05f, -0.4f, 5.4f, 0.34f, 5.6f, c[3]);
        for (int i = 0; i < 8; i++) {
            float p = fract(t * 0.05f + rnd(i)), long0 = 1.2f + 2.6f * rnd(i + 5), fall = long0 + 1.6f * smooth(p) * (1 - part(p, 0.92f, 1)), x = (i % 2 == 0 ? -1 : 1) * (1 + 1.7f * rnd(i + 8));
            b.push().turnY(i / 2 * 90).box(x - 0.75f, 0, 3.8f, 1.5f, 0.33f, 2.1f, c[2]).box(x - 0.75f, -fall, 5.5f, 1.5f, fall + 0.33f, 0.45f, c[2]);
            if (!b.rough) b.box(x - 0.95f, -fall - 0.6f, 5.45f, 1.9f, 0.9f, 0.6f, c[2]);
            if (!b.rough) tile(b, x - 0.4f, -fall * 0.7f, 5.98f, 0.4f, fall * 0.5f, c[3]);
            b.pop();
        }
        b.move(0, 0.3f, 0);
        topping(b, t, kind, k);
        b.pop();
        if (b.rough || kind == 5) return;
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.3f + i / 3f), old = b.fade(0.4f * hill(p));
            b.bright(true).push().move((i - 1) * 2.4f + 0.7f * wave(t + i, 0.4f), 16.4f + 5 * p, (i % 2) * 2 - 1).turnY(i * 60).cube(0, 0, 0, 0.8f, 1.6f, 0.8f, 0xFFFFFF).pop().bright(false);
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    /** The same shape as {@link Hats#plate} for a third less; its top lies twice in one plane, so something has to lie on it. */
    private static void cross(Brush b, float y, float w, float h, int color) {
        b.on(0, y, 0, w, h, w - 4.4f, color).on(0, y + 0.01f, 0, w - 4.4f, h, w, color);
    }

    private static void topping(Brush b, float t, int kind, int k) {
        switch (kind) {
            case 1 -> {
                Hats.plate(b, 0, 4.6f, 0.9f, 1.2f, 0xFFFAF4);
                for (int i = 0; i < 6; i++) b.push().turnY(i * 72).move(0, 0, i == 5 ? 0 : 1.7f).skin(GRAIN).on(0, 0.8f, 0, 1.7f, 1.6f, 1.7f, i % 2 == 0 ? 0x3E4FC0 : 0x5566DC).skin(SMOOTH).on(0, 2.3f, 0, 0.8f, 0.2f, 0.8f, 0x2A3590).pop();
            }
            case 2 -> {
                for (int i = 0; i < 3; i++) {
                    b.push().turnY(i * 120 + 20).move(0, 0.1f + i * 0.35f, 1.3f).turnX(8);
                    Hats.plate(b, 0, 3.2f, 0.75f, 0.8f, 0xFFE27A);
                    b.on(0, 0.05f, 0, 2.2f, 0.76f, 2.2f, 0xFFF6CC).pop();
                }
            }
            case 3 -> {
                Hats.plate(b, 0, 5, 0.9f, 1.3f, 0xFFFFFF);
                b.push().move(0, 0.8f, 0).turnZ(6 * wave(t, 0.3f)).skin(GRAIN).on(0, 0, 0, 2.6f, 1.6f, 2.6f, 0xF0405A).on(0, 1.5f, 0, 2, 0.9f, 2, 0xE02A48).skin(SMOOTH).on(0, 2.3f, 0, 2.7f, 0.35f, 0.9f, 0x3FB55C).on(0, 2.32f, 0, 0.9f, 0.35f, 2.7f, 0x3FB55C)
                        .on(0, 2.6f, 0, 0.4f, 0.8f, 0.4f, 0x2A8A40).pixels(SEED, -0.9f, 0.2f, 1.33f, 0.36f, 0, 0xFFE27A).pop();
            }
            case 4 -> {
                Hats.plate(b, 0, 4.6f, 0.9f, 1.2f, 0xFFFFFF);
                b.on(0, 0.8f, 0, 3, 0.9f, 3, 0xFFFFFF).skin(GRAIN).on(0, 1.6f, 0, 1.6f, 1.5f, 1.6f, 0xE0263A).skin(SMOOTH).push().move(0, 3, 0).turnZ(-20).box(-0.15f, 0, -0.15f, 0.3f, 1.7f, 0.3f, 0x3FA03A).pop();
            }
            case 5 -> {
                b.push().size(0.55f);
                Props.frog(b, t, 6, 0);
                b.pop();
            }
            default -> b.push().move(0.8f * wave(t, 0.07f), -0.05f, 0.6f * wave(t, 0.05f)).turnY(18).on(0, 0, 0, 4, 0.25f, 4, 0xFFD94A).on(0, 0.2f, 0, 3, 1.1f, 3, 0xFFEE8E).on(0, 1.25f, 0, 2.6f, 0.12f, 2.6f, 0xFFF8C8).pop();
        }
        b.skin(SMOOTH);
    }

    private static final String[] SEED = {"a...a", "..a..", "a...a"};

    // ---------- bees ----------

    /** Light and dark rows, the hole, honey, a bee and its stripes. */
    private static final int[][] HIVES = {{0xF0BC48, 0xD49A30, 0x3A2410, 0xFFA81E, 0xF9C932, 0x33291F}, {0xE8A844, 0x9A6632, 0x2A1A0E, 0xFFA81E, 0xF9C932, 0x33291F}, {0xC9C2B4, 0xA39C8E, 0x23211E, 0xD8D0B0, 0xFFD900, 0x14120E}, {0xFFB4D4, 0xFFF0F6, 0x8A3A60, 0xFF6BAA, 0xFFE6F2, 0xF07AB4},
            {0xB884F2, 0x8C56D0, 0x2C1746, 0xF0C8FF, 0xE8D4FF, 0x6A3AB0}};
    private static final float[] ROWS = {10.2f, 11.4f, 11.6f, 10.8f, 9.2f, 6.8f, 3.6f};
    private static final String[] DOOR = {".bbbb.", "baaaab", "baaaab", "baaaab"}, FACE = {"a..a"};

    /** A basket of straw with a hole. Somebody lives there, and the honey runs over. */
    static void beehive(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style < 5 ? m.palette(HIVES) : new int[]{k, mix(k, 0, 0.22f), mix(k, 0, 0.75f), 0xFFB52E, 0xF9C932, 0x33291F};
        boolean crystal = m.style == 4;
        float h = 1.85f;
        b.push().move(0, 6.6f, 0).turnZ(-3 * m.swayX);
        for (int i = 0; i < ROWS.length; i++) {
            b.skin(crystal ? GEM : STRAW);
            Hats.plate(b, i * h, ROWS[i], h - 0.3f, ROWS[i] * 0.17f, i % 2 == 0 ? c[0] : c[1]);
            if (!b.rough && i < 6) b.on(0, i * h + h - 0.35f, 0, ROWS[i] * 0.86f, 0.4f, ROWS[i] * 0.86f, mix(c[1], 0, 0.35f));
        }
        b.skin(SMOOTH).on(0, ROWS.length * h - 0.3f, 0, 1.6f, 0.8f, 1.6f, c[1]);
        // the door, and the one that looks out of it
        b.pixels(DOOR, -2.4f, 1.9f, 5.84f, 0.8f, 0, c[2], mix(c[1], 0, 0.3f));
        float p = fract(t * 0.11f), out = smooth(part(p, 0.55f, 0.6f)) - smooth(part(p, 0.8f, 0.85f));
        if (out > 0.02f && !b.rough) b.push().move(0, 3.2f, 4.6f + 1.9f * out).turnZ(8 * wave(t, 0.9f)).cube(0, 0, 0, 2.2f, 2, 1.6f, c[4]).pixels(FACE, -0.8f, -0.1f, 0.83f, 0.4f, 0, c[5]).box(-0.7f, 1, 0.3f, 0.25f, 0.8f, 0.25f, c[5]).box(0.45f, 1, 0.3f, 0.25f, 0.8f, 0.25f, c[5]).pop();
        // honey
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            float q = fract(t * 0.07f + rnd(i + 4)), run = 0.6f + rnd(i) + 1.4f * smooth(q) * (1 - part(q, 0.9f, 1)), x = -1.9f + i * 1.1f;
            b.box(x, 1.9f - run, 5.7f, 0.9f, run, 0.45f, c[3]);
        }
        b.bright(false);
        for (int i = 0; i < 3; i++) {
            float a = t * (48 + i * 9) + i * 120, r = 8 + i * 0.7f;
            b.push().move(sin(a) * r, 3 + i * 3.6f + 1.2f * wave(t + i * 0.4f, 0.4f), cos(a) * r).turnY(a + 90).turnZ(-14);
            bee(b, t + i, c[4], c[5], m.style == 2);
            b.pop();
        }
        b.pop().skin(GRAIN);
    }

    /** A small bee that flies to +z. A wasp is thinner and has a longer sting. */
    static void bee(Brush b, float t, int color, int stripe, boolean wasp) {
        float w = wasp ? 1.5f : 2;
        b.skin(FUR).cube(0, 0, 0, w, w, 3, color).skin(SMOOTH).cube(0, 0, 0.35f, w + 0.06f, w + 0.06f, 0.6f, stripe).cube(0, 0, -0.85f, w + 0.06f, w + 0.06f, 0.6f, stripe).box(-0.12f, -0.12f, wasp ? -2.4f : -1.9f, 0.24f, 0.24f, 1, stripe);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.3f, w / 2, 0).turnZ(s * (24 + 30 * wave(t, 9))).cube(s, 0, -0.2f, 1.9f, 0.12f, 1.3f, 0xB0E8F6FF).pop();
            if (!b.rough) b.cube(s * w * 0.28f, 0.2f, 1.52f, 0.5f, 0.6f, 0.06f, 0x14100C);
        }
    }

    // ---------- lighthouse ----------

    /** Two stripes, rock, sea, light, roof. */
    private static final int[][] TOWERS = {{0xE0343C, 0xF6F6F6, 0x7A7F8A, 0x2F86D8, 0xFFE68A, 0xB0222C}, {0x2F6FD0, 0xF6F6F6, 0x8A8478, 0x37A8C8, 0xFFE68A, 0x1F4A96}, {0x2E2E3A, 0xE4E6EE, 0x4A4C58, 0x24406E, 0xFFF2C0, 0x1A1A22}, {0x1F5E66, 0x3FA8A0, 0x2A3A40, 0x0F6F80, 0x6FFFF4, 0x123A40},
            {0xFF8A4A, 0xFFE6C8, 0x8A5A5A, 0xE0608A, 0xFFF0A0, 0xB04A3A}};
    private static final String[] WINDOW = {"aa", "aa", "aa"}, GATE = {".aa.", "aaaa", "aaaa", "aaaa"};

    /** A lighthouse on its rock. The light turns, and a little boat goes around it. */
    static void lighthouse(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style < 5 ? m.palette(TOWERS) : new int[]{k, 0xF6F6F6, 0x7A7F8A, mix(k, 0x2F6FD0, 0.6f), mix(k, 0xFFFFFF, 0.7f), mix(k, 0, 0.4f)};
        int foam = mix(c[3], 0xFFFFFF, 0.6f);
        b.push().move(0, 7.1f, 0).skin(SMOOTH);
        Hats.plate(b, 0, 12.6f, 1.5f, 2.6f, mix(c[3], 0, 0.18f));
        Hats.plate(b, 1.4f, 12.2f, 0.4f, 2.5f, c[3]);
        if (!b.rough) for (int i = 0; i < 8; i++) {
            float p = fract(t * 0.25f + i * 0.37f), old = b.fade(Math.min(1, 3 * hill(p)));
            b.push().turnY(i * 45 + 12).on(1.5f - 3 * p, 1.8f, 4.3f + 0.9f * (i % 2), 1.8f, 0.12f, 0.35f, foam).pop();
            b.unfade(old);
        }
        b.skin(GRAIN).on(0.5f, 1.4f, 0, 8.2f, 1.6f, 7.2f, c[2]).on(-0.8f, 2.7f, 0.4f, 6.8f, 1, 6.2f, mix(c[2], 0xFFFFFF, 0.15f)).on(3.4f, 1.6f, 2.6f, 2.4f, 1.1f, 2, mix(c[2], 0, 0.2f));
        for (int i = 0; i < 5; i++) {
            float w = 5.2f - 0.4f * i;
            b.on(0, 3.6f + i * 1.7f, 0, w, 1.72f, w, c[i % 2]);
        }
        b.skin(SMOOTH).pixels(GATE, -0.9f, 3.6f, 2.63f, 0.45f, 0, 0x4A2E1C);
        if (!b.rough) b.bright(true).pixels(WINDOW, -0.4f, 7.5f, 2.24f, 0.4f, 0, c[4]).push().turnY(90).pixels(WINDOW, -0.4f, 9, 2.06f, 0.4f, 0, c[4]).turnY(180).pixels(WINDOW, -0.4f, 5.8f, 2.44f, 0.4f, 0, c[4]).pop().bright(false);
        // the room with the light
        b.skin(METAL).on(0, 12, 0, 5.2f, 0.5f, 5.2f, 0x3A3E4A);
        if (!b.rough) b.ring(12.5f, 0.2f, 2.15f, 0.2f, 0x3A3E4A).ring(13.1f, 0.2f, 2.15f, 0.2f, 0x3A3E4A);
        b.skin(SMOOTH).bright(true).on(0, 12.4f, 0, 2.4f, 2.1f, 2.4f, c[4]).bright(false);
        if (!b.rough) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).box(1.05f, 12.4f, 1.05f, 0.35f, 2.1f, 0.35f, 0x3A3E4A).pop();
        b.skin(METAL).on(0, 14.4f, 0, 3.8f, 0.6f, 3.8f, c[5]).on(0, 14.9f, 0, 2.6f, 0.7f, 2.6f, c[5]).on(0, 15.5f, 0, 1.4f, 0.7f, 1.4f, c[5]).on(0, 16.1f, 0, 0.4f, 1.1f, 0.4f, 0x3A3E4A);
        b.push().move(0, 13.4f, 0).turnY(t * 75).light(true);
        int near = alpha(c[4], 0.6f), none = 0x01000000 | c[4] & 0xFFFFFF;
        for (int i = 0; i < 2; i++) {
            b.quad(-0.6f, 0, 1.2f, near, 0.6f, 0, 1.2f, near, 3.4f, -0.4f, 17, none, -3.4f, -0.4f, 17, none);
            b.quad(0, -0.7f, 1.2f, near, 0, 0.7f, 1.2f, near, 0, 2.6f, 17, none, 0, -3.2f, 17, none);
            b.turnY(180);
        }
        b.light(false).pop();
        b.glow(0, 13.4f, 0, 11, c[4], 0.55f);
        // the boat
        b.push().turnY(-t * 24).move(0, 1.8f + 0.12f * wave(t, 0.7f), 5.2f).turnZ(6 * wave(t, 0.5f)).skin(WOOD).on(0, 0, 0, 2.6f, 0.55f, 1.2f, 0x8A5632).on(-1.4f, 0.3f, 0, 0.6f, 0.4f, 0.9f, 0x8A5632).on(0, 0.5f, 0, 0.2f, 2.3f, 0.2f, 0x5A3820);
        b.skin(SMOOTH).box(-1.2f, 1, -0.06f, 1.1f, 1.4f, 0.12f, 0xFFFFFF).box(0.15f, 1, -0.06f, 0.8f, 0.9f, 0.12f, c[0]).pop();
        b.pop().skin(GRAIN);
    }

    // ---------- lollipop ----------

    private static final String[] SWIRL = {"..aabb..", ".aaabbb.", "baaabbba", "bbaabaaa", "aaabaabb", "abbbaaab", ".bbbaaa.", "..bbaa.."},
            FROGGY = {".cc..cc.", "cbc..cbc", "aaaaaaaa", "aaaaaaaa", "abaaaaba", "aabbbbaa", ".aaaaaa.", "..aaaa.."};

    /** It sticks out of a corner of the mouth, and after a while it changes the side. */
    static void lollipop(Brush b, float t, Motion m) {
        boolean frog = m.style == 6;
        int color = m.pick(0xF0304A, 0xFFD928, 0x5FD03A, 0x7A3A1E, 0x4D8CFF, hue(t * 0.1f), 0x4ADE80, m.color), other = m.pick(0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xFFE8C8, 0xFF8CD0, hue(t * 0.1f + 0.45f), 0x17402A, 0xFFFFFF);
        float p = fract(t / 11), side = p < 0.5f ? 1 : -1, in = hill(part(p, 0.46f, 0.54f)) + hill(part(p < 0.5f ? p + 1 : p, 0.96f, 1.04f));
        // the mouth, open while it moves through
        b.skin(SMOOTH);
        tile(b, -1.1f, 1.1f, 4.04f, 2.2f, 0.5f + 0.5f * in, 0x7A2A34);
        b.push().move(side * 0.9f * (1 - in), 1.4f, 4.1f).size(side, 1, 1).turnY(-16 * (1 - in)).turnZ((26 + 5 * wave(t, 0.45f)) * (1 - in));
        b.box(-0.2f, -0.2f, 0, 3.3f - 2 * in, 0.4f, 0.4f, 0xFFFFFF).move(4.6f - 4.2f * in, 0, 0.35f).size(1 - 0.35f * in).turnZ(frog ? -26 : -t * 70);
        b.cube(0, 0, 0, 3.8f, 2, 1.3f, color).cube(0, 0, 0, 2.9f, 2.9f, 1.32f, color).cube(0, 0, 0, 2, 3.8f, 1.34f, color);
        for (int i = 0; i < 2; i++) b.push().turnY(i * 180).pixels(frog ? FROGGY : SWIRL, -1.88f, -1.88f, 0.71f, 0.47f, 0, color, other, 0xF6FFE8).pop();
        b.pop();
        if (in < 0.2f) Props.glint(b, side * 5, 4.6f, 5.6f, 2, t, 12, 0xFFFFFF);
        b.skin(GRAIN);
    }

    // ---------- sleeping mask ----------

    private static final String[] LASHES = {"a.....a", ".aaaaa.", "a.a.a.a"}, OPEN = {".bbbbb.", "bbaaabb", "bbacabb", "bbaaabb", ".bbbbb."}, MOON = {".aa", "aa.", "aa.", ".aa"}, LETTER = {"aaaaa", "...a.", "..a..", ".a...", "aaaaa"};

    /** Soft cloth over the eyes. Who stands still falls asleep. */
    static void sleepmask(Brush b, float t, Motion m) {
        int k = m.color;
        // cloth, edge, drawing
        int[] c = m.palette(new int[]{0x3A4490, 0x262E68, 0xFFE27A}, new int[]{0xF7A8C8, 0xD87CA4, 0xFFFFFF}, new int[]{0x4ADE80, 0x2AA85A, 0x17402A}, new int[]{0xF4F4F4, 0xC8CCD6, 0x23232B}, new int[]{0x3A3A46, 0x24242C, 0xFFFFFF}, new int[]{0xFFC93A, 0xC98A1E, 0x6B4208},
                new int[]{k, mix(k, 0, 0.35f), mix(k, 0, 0.7f)});
        strap(b.skin(SMOOTH), 3.1f, 1, 4, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(FUR).box(s > 0 ? 0.35f : -4.35f, 2.1f, 3.95f, 4, 3.4f, 0.7f, c[1]).box(s > 0 ? 0.65f : -4.05f, 2.4f, 4, 3.4f, 2.8f, 0.85f, c[0]);
            if (m.style == 3) b.box(s > 0 ? 1.05f : -3.65f, 2.55f, 4.1f, 2.6f, 2.4f, 0.8f, c[2]);
            b.skin(SMOOTH);
            if (m.style == 4) {
                // painted eyes that look around
                b.pixels(OPEN, s * 2.35f - 1.4f, 2.8f, 4.88f, 0.4f, 0, 0x2F7FE0, 0xFFFFFF, 0x10141C);
                if (blinks(t, 6)) tile(b, s * 2.35f - 1.4f, 3.3f, 4.92f, 2.8f, 1.6f, c[0]);
            } else b.pixels(LASHES, s * 2.35f - 1.225f, 3.1f, 4.93f, 0.35f, 0, m.style == 3 ? 0xFFFFFF : c[2]);
        }
        b.skin(FUR).box(-0.6f, 3.3f, 3.95f, 1.2f, 1.9f, 0.75f, c[1]).skin(SMOOTH);
        if (m.style == 0) b.bright(true).pixels(MOON, -0.4f, 4.4f, 4.95f, 0.3f, 0, c[2]).bright(false);
        if (m.style == 2) for (int s = -1; s <= 1; s += 2) b.skin(GRAIN).box(s * 2.35f - 1.1f, 5.3f, 3.6f, 2.2f, 1.5f, 1.4f, c[0]).skin(SMOOTH).pixels(LASHES, s * 2.35f - 0.8f, 5.6f, 5.03f, 0.23f, 0, c[2]);
        float calm = 1 - part(m.speed, 0.04f, 0.25f);
        if (calm > 0 && m.style != 4 && !b.rough) for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.24f + i / 3f), s = 0.22f + 0.2f * p, old = b.fade(calm * Math.min(1, 3 * hill(p)));
            b.bright(true).push().move(4 + 2.6f * p + 0.5f * wave(p, 1.5f), 6.5f + 6 * p, 3.6f).turnZ(10 * wave(p + i * 0.3f, 1));
            for (int side = 0; side < 2; side++) b.turnY(180 * side).pixels(LETTER, -2.5f * s, -2.5f * s, 0.06f, s, 0, 0xEAF1FF);
            b.pop().bright(false);
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- fangs ----------

    private static final String[] GLARE = {"b...", "bbb.", "AACb", "AAAb"}, TEETH = {"aaaaaaaaaaa", ".a.a.a.a.a."}, LOWER = {"a.a.a.a.a.a", "aaaaaaaaaaa"};

    /** Teeth and eyes at which nobody wants to look for long. */
    static void fangs(Brush b, float t, Motion m) {
        int kind = m.style;
        // teeth, their shade, eyes, the bright middle of the eyes, brows
        int[] c = m.palette(new int[]{0xFFFFFF, 0xD8D4CC, 0xF0202E, 0xFFC8B8, 0x2A1216}, new int[]{0xF4E8C8, 0xCDB98A, 0xF09A1E, 0xFFF0B0, 0x3A2414}, new int[]{0xFFFFFF, 0xD0DCE4, 0x10181E, 0x7ACBF0, 0x3E5668}, new int[]{0xDDF8FF, 0x8CDCF4, 0x38C8F0, 0xF0FFFF, 0x1F4E78},
                new int[]{0xFFD65C, 0xD9962A, 0xFFC93A, 0xFFFBD0, 0x5A3A08}, new int[]{0xFFFFFF, 0xD8DCE0, m.color, mix(m.color, 0xFFFFFF, 0.7f), mix(m.color, 0, 0.75f)});
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, 2.9f, 4.13f).size(-s, 1, 1).bright(true);
            if (blinks(t, 4)) tile(b, -1, 0.3f, 0, 2, 0.4f, c[4]);
            else b.pixels(GLARE, -1, 0, 0, 0.5f, 0, c[2], c[4], c[3]);
            b.bright(false).pop();
            if (!b.rough) halo(b, s * 2, 3.4f, 4.2f, 4 + 0.6f * wave(t, 0.4f), c[2], 0.4f);
        }
        if (kind == 2) {
            // a wide mouth full of teeth that opens and shuts
            float open = Math.max(0, wave(t, 0.25f)), low = 0.1f - 0.55f * open;
            tile(b, -2.7f, low - 0.1f, 4.05f, 5.4f, 2.2f - low, 0x7A1424);
            b.pixels(TEETH, -2.58f, 1.13f, 4.1f, 0.47f, 0.2f, c[0]).pixels(LOWER, -2.58f, low, 4.08f, 0.47f, 0.2f, c[1]);
        } else {
            tile(b, -2, 1.2f, 4.05f, 4, 0.45f, 0x3A0E14);
            for (int s = -1; s <= 1; s += 2) {
                float x = s * 1.35f;
                // the ones of a beast grow up out of the lower jaw
                if (kind == 1) b.box(x - 0.5f, 0.9f, 4, 1, 0.8f, 0.9f, c[1]).box(x - 0.4f + s * 0.15f, 1.6f, 4.05f, 0.8f, 0.9f, 0.75f, c[0]).box(x - 0.25f + s * 0.3f, 2.4f, 4.1f, 0.5f, 0.7f, 0.5f, c[0]);
                else b.box(x - 0.4f, 0.7f, 4, 0.8f, 0.8f, 0.5f, c[0]).box(x - 0.27f, 0.1f, 4.03f, 0.54f, 0.65f, 0.4f, c[0]).box(x - 0.14f, -0.4f, 4.06f, 0.28f, 0.55f, 0.28f, c[1]);
            }
            if (kind != 1) for (int i = 0; i < 3; i++) tile(b, -0.75f + i * 0.52f, 1.05f, 4.09f, 0.42f, 0.45f, c[0]);
        }
        if (kind == 0 || kind == 5) {
            // a drop gets bigger and falls
            float p = fract(t * 0.21f), y = -0.4f - 5 * in(part(p, 0.6f, 1)), s = Math.min(1, p * 2.5f), old = b.fade((1 - p) * 4);
            b.cube(1.35f, y - 0.25f * s, 4.25f, 0.42f * s, 0.6f * s, 0.42f * s, kind == 0 ? 0xC4121E : m.color);
            b.unfade(old);
        }
        if (kind == 3) Props.snow(b, t, 5, 3, 2, 5, 0xE8FAFF, 9);
        if (kind == 4) Props.glint(b, -1.35f, 0.9f, 4.8f, 2.6f, t, 3, 0xFFFFFF);
        b.skin(GRAIN);
    }
}
