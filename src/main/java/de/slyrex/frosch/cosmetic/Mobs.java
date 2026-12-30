package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Block-shaped creatures as buddies, all of them our own designs. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Mobs {
    private Mobs() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.buddy("ghast", "Little cloud", Mobs::cloud).style("Fluffy", 0xF4F8FF, 0xFFB0C4).style("Rain", 0x9FB2C8, 0x58A8F0).style("Storm", 0x5A6076, 0xFFE04A)
                .style("Snow", 0xDCEBFA, 0xFFFFFF).style("Rainbow", 0xFFFFFF, 0xFF6A6A).style("Sunset", 0xFFB08A, 0xF0709A).style("Night", 0x3C4478, 0xFFE9A0).style("Candy floss", 0xFFB4DC, 0x9ADCF8);
        Wardrobe.buddy("allay", "Glow moth", Mobs::moth).style("Flower", 0xF3E3C2, 0xF2788C).style("Crystal", 0xB9C4DE, 0x6FE3F0).style("Melody", 0xF6BFD0, 0x8A5AD8).style("Cookie", 0xD9A066, 0x7A4A26)
                .style("Lantern", 0x5B4A5E, 0xFFC24A).style("Moon", 0xBFE8B0, 0xFFF3B8);
        Wardrobe.buddy("creeper", "Kettle", Mobs::kettle).style("Copper", 0xD9824A, 0x8A4526).style("Blue enamel", 0x3F74C0, 0xF4F6FA).style("Rose china", 0xFBF3EE, 0xE8708C).style("Cast iron", 0x454954, 0xFF6A2A)
                .style("Gold", 0xFFCB45, 0xB57A1C).style("Mint", 0x8ADBBB, 0xFFFFFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("wolf", "Wolf pup", Mobs::wolf).style("Silver", 0xC3C8D0, 0xD84A4A).style("Timber", 0x9A7B5C, 0x4C9A5A).style("Ash", 0x7E8088, 0x4A86D8).style("Midnight", 0x3A3C4A, 0xF0B63C)
                .style("Chestnut", 0x8C5236, 0x5AC0C8).style("Russet", 0xC8743A, 0x7A5AC8).style("Snowy", 0xF2F5FA, 0x58B8E8).style("Spotted", 0xE0C79C, 0x6A4A32).style("Striped", 0xB08A5A, 0x4A3628);
        Wardrobe.buddy("enderman", "Mole", Mobs::mole).style("Flower pot", 0x6E5A66, 0xF2788C).style("Present", 0x5C5E72, 0xE0484E).style("Pumpkin", 0x7A5C44, 0xF08A24).style("Melon", 0x54605A, 0x58A848)
                .style("Cactus", 0x9A8268, 0x4E9A4A).style("Treasure", 0x4A4654, 0xFFC93A);
        Wardrobe.buddy("warden", "Crystal cub", Mobs::cub).style("Amber", 0x5A4658, 0xFFB03A).style("Rose", 0x6A4A56, 0xFF6F9C).style("Jade", 0x4A5A50, 0x5AE89A).style("Ice", 0xDCE6F2, 0x7AD4FF)
                .style("Ruby", 0x3E3A44, 0xFF4A4A).style("Honey", 0xB07A48, 0xFFE27A).style("Theme", 0x55506A, 0x4ADE80);
        Wardrobe.buddy("golem", "Wind-up", Mobs::windup).style("Tin", 0xB9C2CC, 0xE0484E).style("Brass", 0xD8A84A, 0x7A4A26).style("Old tin", 0x8FA79A, 0xB8683A).style("Red toy", 0xD8443E, 0xFFD25A)
                .style("Sky toy", 0x5AA8E0, 0xFFFFFF).style("Gardener", 0x7AB86A, 0xF2788C).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("sheep", "Sheep", Mobs::sheep).style("White", 0xF4F2EC).style("Rainbow", 0xFF6A6A, 0x6AA8FF).style("Sheared", 0xEBC7B0, 0xF4F2EC).style("Black", 0x34343C).style("Grey", 0x8E929A).style("Brown", 0x85583A)
                .style("Pink", 0xF7A8C4).style("Red", 0xC83C3C).style("Orange", 0xF08A34).style("Yellow", 0xFAD34E).style("Lime", 0x8FD24A).style("Green", 0x4F8A3E).style("Cyan", 0x36A6A8).style("Sky", 0x7CC4F2)
                .style("Blue", 0x3F5CC0).style("Purple", 0x8A4EC0).style("Theme", 0x4ADE80);
        Critters.list();
    }

    // ---------- what they all share ----------

    static final int INK = 0x14121A;
    private static final String[] LIT = {"aaB", "aaa", "caa", "cca"};

    /** How much a buddy walks, 0 to 1. */
    static float walk(Motion m) {
        return m.mood == Motion.ASLEEP ? 0 : part(m.speed, 0.08f, 0.45f);
    }

    /** How far a leg swings, in degrees. Legs that are half a step apart have a phase of 0 and 0.5. */
    static float step(float t, Motion m, float phase) {
        return 34 * walk(m) * wave(t + phase * 0.55f, 1 / 0.55f);
    }

    /** A leg that hangs on its upper end. */
    static void leg(Brush b, float x, float y, float z, float w, float h, float turn, int color, int foot) {
        b.push().move(x, y, z).turnX(turn);
        b.box(-w / 2, -h, -w / 2, w, h, w, color);
        if (!b.rough) b.box(-w / 2 - 0.05f, -h - 0.02f, -w / 2 - 0.05f, w + 0.1f, h * 0.3f, w + 0.3f, foot);
        b.pop();
    }

    /** The shared eyes. On dark fur black ones would get lost: there they have a colored gleam, and closed they are drawn in a light color. */
    static void eyes(Brush b, float t, Motion m, float x, float y, float z, float s, int seed, int fur, int gleam) {
        if ((fur >> 16 & 255) + (fur >> 8 & 255) + (fur & 255) > 240) Feel.eyes(b, t, m, x, y, z, s, seed);
        else Feel.eyes(b, t, m, x, y, z, s, seed, mix(gleam, 0xFFFFFF, 0.4f), LIT, INK, 0xFFFFFF, gleam);
    }

    /** Pixels on the cheeks, two wide. */
    static void cheeks(Brush b, Motion m, float x, float y, float z, float s, int color) {
        if (b.rough) return;
        for (int k = -1; k <= 1; k += 2) b.box(k * x - s, y, z, s * 2, s, 0.05f, Feel.cheek(m, color));
    }

    /** The shared mouth, but only where somebody can see it. */
    static void mouth(Brush b, float t, Motion m, float y, float z, float s, int line) {
        if (!b.rough) Feel.mouth(b, t, m, y, z, s, line);
    }

    /** A flat picture that is seen from both sides, for wings and other thin things. */
    static Brush sheet(Brush b, String[] rows, float x, float y, float s, int... colors) {
        return b.pixels(rows, x, y, 0.03f, s, 0, colors).push().size(1, 1, -1).pixels(rows, x, y, 0.03f, s, 0, colors).pop();
    }

    /** A picture with some depth; from far away it is flat. */
    static void solid(Brush b, String[] rows, float x, float y, float z, float s, float depth, int... colors) {
        if (b.rough) sheet(b.push().move(0, 0, z + depth / 2), rows, x, y, s, colors);
        else b.push().pixels(rows, x, y, z, s, depth, colors);
        b.pop();
    }

    /** The color of a body that gets a little red when the buddy is angry. */
    static int hot(Motion m, int color) {
        return mix(color, 0xF04438, 0.24f * Feel.of(m, Motion.ANGRY));
    }

    // ---------- the little cloud ----------

    private static final int[][] CLOUDS = {{0xFFFFFF, 0xE6EDF8, 0xC3D0E6, 0xFFB0C4}, {0xB4C4D6, 0x94A7BE, 0x71849E, 0xD890A8}, {0x7A8098, 0x5C627A, 0x40455C, 0xC87890}, {0xF6FBFF, 0xD6E6F6, 0xAFC8E2, 0xFFA8C0},
            {0xFFFFFF, 0xEAF0FA, 0xC9D4EA, 0xFFA0B8}, {0xFFD8A8, 0xFFAE90, 0xE67A96, 0xF05A78}, {0x5E68A8, 0x434C86, 0x2C3362, 0xB070B8}, {0xFFD0EA, 0xFFAEDA, 0xD88AD0, 0xFF7AA8}};
    private static final int[] BOW = {0xFF5A5A, 0xFFA03C, 0xFFE24A, 0x5ED86A, 0x4AA8F8, 0xA06AE8};
    private static final String[] RAINBOW = rainbow();
    private static final String[] FLASH = {"..AA", ".AA.", "AAAA", "..A.", ".A..", "A..."};

    /** Six rings of one pixel each, the upper half of a circle that is 22 wide. */
    private static String[] rainbow() {
        String[] rows = new String[11];
        for (int y = 0; y < 11; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < 22; x++) {
                int ring = (int) (11 - Math.hypot(x - 10.5, 10.5 - y));
                row.append(ring < 0 || ring > 5 ? '.' : (char) ('a' + ring));
            }
            rows[y] = row.toString();
        }
        return rows;
    }

    /** A cloud out of steps with feet. What falls out of it depends on the style. */
    static void cloud(Brush b, float t, Motion m) {
        int[] c = m.palette(CLOUDS);
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = hot(m, c[2]), style = m.style;
        boolean angry = m.mood == Motion.ANGRY;
        b.push();
        Feel.move(b, t, m, 2.4f);
        b.move(0, 0.5f + 0.35f * wave(t, 0.33f), 0).turnZ(-5 * m.swayX);
        b.skin(SMOOTH);
        if (style == 4) sheet(b.push().move(0, 2.2f, -1.5f).bright(true), RAINBOW, -5.5f, 0, 0.5f, BOW).bright(false).pop();
        b.on(0, 1.6f, 0, 6.6f, 2.6f, 4.4f, mid);
        b.on(0, 1.2f, 0, 5.4f, 0.5f, 3.6f, dark);
        if (!b.rough) b.on(0, 1.62f, 0, 6.2f, 0.6f, 4.8f, mix(mid, dark, 0.5f)).on(0.2f, 2.3f, -2.4f, 3.6f, 1.8f, 1, mid);
        b.on(-3.2f, 1.9f, -0.2f, 1.6f, 1.6f, 3, mid);
        b.on(3.3f, 2.1f, 0.1f, 1.4f, 1.5f, 2.6f, mid);
        b.on(-0.7f, 3.9f, -0.1f, 4.4f, 1.5f, 3.6f, light);
        b.on(-1.1f, 5.3f, -0.3f, 2.6f, 0.9f, 2.4f, light);
        b.on(2, 3.7f, -0.2f, 2.2f, 1.1f, 2.8f, light);
        eyes(b, t, m, 1.35f, 3.2f, 2.2f, 0.31f, 41, mid, 0x9AA8E0);
        cheeks(b, m, 2.35f, 2.3f, 2.2f, 0.36f, c[3]);
        mouth(b, t, m, 2.45f, 2.4f, 0.22f, INK);
        extras(b, t, style, m.hat != null);
        if (style != 7) for (int k = -1; k <= 1; k += 2) leg(b, k * 1.3f, 1.3f, 0.2f, 1, 1.2f, step(t, m, k > 0 ? 0 : 0.5f) + 8 * wave(t + k, 0.5f), mid, dark);
        weather(b, t, style, angry, b.rough ? 3 : 7);
        m.wearHat(b, t, 6.2f, -0.3f, 4.2f);
        b.pop();
        Feel.show(b, t, m, 6.6f);
        b.bright(false).skin(GRAIN);
    }

    private static final String[] SUN = {"...a...", ".aaaaa.", ".abbba.", "aabbbaa", ".abbba.", ".aaaaa.", "...a..."}, MOON = {".AA.", "AA..", "AA..", "AAA.", ".AAA"};

    /** The sun behind the evening cloud, moon and stars for the night, the paper cone of the candy floss. */
    private static void extras(Brush b, float t, int style, boolean hat) {
        if (style == 5) {
            b.push().move(2.3f, 5.2f, -1.9f).turnZ(t * 12).bright(true).pixels(SUN, -2.1f, -2.1f, 0, 0.6f, 0.5f, 0xFFB43C, 0xFFE27A).bright(false).pop();
        } else if (style == 6) {
            if (!hat) b.push().move(2, 5.6f + 0.2f * wave(t, 0.3f), 0.3f).turnZ(-12).pixels(MOON, -0.8f, 0, 0, 0.5f, 0.5f, 0xFFE9A0).pop();
            if (!b.rough) for (int i = 0; i < 5; i++) b.bright(true).box(rnd(i + 60, -2.9f, 2.6f), i % 2 == 0 ? 1.95f : 3.75f, i % 2 == 0 ? 2.42f : 2.22f, 0.24f, 0.24f, 0.05f, mix(0x8088C8, 0xFFF3C0, 0.5f + 0.5f * wave(t + i * 0.7f, 0.4f))).bright(false);
        } else if (style == 7) {
            for (int i = 0; i < 4; i++) b.on(0, 0.9f - i * 0.75f, 0, 2.2f - i * 0.5f, 0.76f, 2.2f - i * 0.5f, i % 2 == 0 ? 0xFFF6EC : 0x8FD8F4);
            if (!b.rough) for (int i = 0; i < 7; i++) b.box(rnd(i + 80, -2.8f, 2.5f), 4.05f + rnd(i + 90, 0, 0.9f) - (i % 2) * 2.2f, i % 2 == 0 ? 1.72f : 2.22f, 0.5f, 0.2f, 0.06f, BOW[i % 6]);
        }
    }

    private static void weather(Brush b, float t, int style, boolean angry, int n) {
        if (style == 1 || style == 2) for (int i = 0; i < n; i++) {
            float p = fract(t * 1.5f + rnd(i)), old = b.fade(3 - 3 * p);
            b.bright(true).on(rnd(i + 20, -2.7f, 2.7f), 0.9f - 3.2f * p, rnd(i + 40, -1.6f, 1.6f), 0.26f, 0.8f, 0.26f, 0x62B4F8).bright(false);
            b.unfade(old);
        }
        if (style == 2 || angry) {
            float p = fract(t * (angry ? 1.1f : 0.45f));
            if (p < 0.3f) b.bright(true).pixels(FLASH, -0.9f, -2.6f, 0.3f, 0.6f, 0.4f, p > 0.1f && p < 0.15f ? 0xFFFFFF : 0xFFE04A).bright(false);
        }
        if (style == 3) for (int i = 0; i < n; i++) {
            float p = fract(t * 0.4f + rnd(i)), old = b.fade(3 - 3 * p);
            b.pic(FLAKE, rnd(i + 20, -3, 2) + 0.4f * wave(t + i, 0.5f), 0.4f - 3.4f * p, 1, 1, rnd(i + 40, -1.6f, 1.6f), 0xFFFFFF);
            b.unfade(old);
        }
        if (style == 6) for (int i = 0; i < 4; i++) Props.glint(b, rnd(i + 3, -4, 4), rnd(i + 9, 1.5f, 6.5f), 2.5f, 1.5f, t, i, 0xFFE9A0);
    }

    // ---------- the glow moth ----------

    private static final int[][] MOTHS = {{0xFFF6E2, 0xF3DDB6, 0xC99C6C, 0xF2A65A}, {0xC9D3EA, 0xA3B1D2, 0x6F7FA8, 0x6FE3F0}, {0xFAD0DE, 0xF0A6C0, 0xB8688E, 0xA07AE8}, {0xE6B985, 0xCB935A, 0x8A5832, 0xFFE0A8},
            {0x75617A, 0x584860, 0x3A2E42, 0xFFC24A}, {0xD3F2C6, 0xA9DB9C, 0x6BA878, 0xFFF3B8}};
    private static final String[] WING = {"....bbb.", "..bbaaab", ".baaddab", "baaaddab", "baaaaab.", "caaaaab.", ".caaabb.", ".caacb..", "..cc...."},
            FEELER = {"..aa", ".a..", ".a..", "a...", "a..."};
    private static final String[][] GIFTS = {{".aa.aa.", ".aabaa.", "..bbb..", ".aabaa.", ".aacaa.", "...c...", "..cc..."}, {"..aBa..", ".aBBaa.", "aBaaaab", ".aaaab.", "..aab..", "...b..."}, {"..aaaa", "..a..a", "..a..a", "baa.aa", "aa..aa"},
            {".aaaa.", "abaaba", "aaaaaa", "aabaaa", "aaaaba", ".aaaa."}, {"..c..", ".ccc.", "cBAAc", "cAAAc", "cAAAc", ".ccc."}, {"..AA.", ".AA..", "AAB..", "AAA..", ".AAA.", "..AA."}};
    private static final int[][] GIFT_COLORS = {{0xF2788C, 0xFFD85A, 0x5FA84E}, {0x6FE3F0, 0xF2FFFF, 0x3FA0C8}, {0x7A4AC8, 0xB08AF0, 0}, {0xD29A58, 0x5A3420, 0}, {0xFFC24A, 0xFFF6CC, 0x3A3640}, {0xFFF3B8, 0xFFFFFF, 0}};

    /** A moth with a warm light in its body that carries a small thing around. */
    static void moth(Brush b, float t, Motion m) {
        int[] c = m.palette(MOTHS);
        int fur = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2], style = Math.floorMod(m.style, GIFTS.length);
        boolean asleep = m.mood == Motion.ASLEEP;
        float beat = asleep ? 62 + 3 * wave(t, 0.22f) : 22 + 30 * wave(t, m.mood == Motion.SCARED ? 7 : 3.4f);
        b.push();
        Feel.move(b, t, m, 2.2f);
        b.move(0, asleep ? 0.2f : 1 + 0.5f * wave(t, 0.6f), 0).turnX(asleep ? 0 : 6 + 14 * m.speed).skin(FUR);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 0.7f, 2.9f, -1).size(k, 1, 1).turnY(beat);
            sheet(b, WING, 0, -2.6f, 0.72f, mid, dark, shade(dark, 0.8f), c[3]);
            b.pop();
            leg(b, k * 0.7f, 0.7f, 0, 0.6f, 0.9f, step(t, m, k > 0 ? 0 : 0.5f), dark, dark);
        }
        b.on(0, 0.6f, -0.1f, 2.6f, 2.2f, 2.2f, mid);
        b.bright(true).on(0, 0.35f, -0.5f, 1.9f, 1, 2.2f, mix(c[3], 0xFFFFFF, 0.25f + 0.25f * wave(t, 0.5f))).bright(false);
        b.on(0, 2.4f, 0, 3.6f, 1, 3, fur);
        for (int k = -1; k <= 1; k += 2) b.push().move(k * 1.4f, 2.3f, 0.8f).turnX(-62).turnZ(-k * 16).box(-0.35f, -0.35f, -0.35f, 0.7f, 0.7f, 1.7f, mid).pop();
        b.push().move(0, 3.2f, 0.2f).turnY(asleep ? 0 : 9 * wave(t, 0.17f)).turnX(asleep ? 12 : 0).turnZ(5 * wave(t, 0.23f));
        b.on(0, 0, 0, 4.4f, 3.7f, 3.8f, fur);
        if (!b.rough) b.on(0, 3.6f, -0.1f, 3.4f, 0.4f, 3, mix(fur, 0xFFFFFF, 0.35f)).on(0, 0.3f, 1.8f, 1.2f, 0.7f, 0.5f, mix(fur, 0xFFFFFF, 0.4f));
        eyes(b, t, m, 1.15f, 1.75f, 1.9f, 0.37f, 52, fur, c[3]);
        cheeks(b, m, 1.75f, 0.6f, 1.9f, 0.32f, 0xF59AA8);
        mouth(b, t, m, 0.7f, 2.05f, 0.2f, INK);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * (m.hat == null ? 0.8f : 2), m.hat == null ? 3.8f : 3.2f, 0.6f).size(k, 1, 1).turnZ((m.hat == null ? -14 : -58) - 6 * wave(t + k * 0.2f, 0.7f)).turnX(-10 - 8 * m.swayZ);
            solid(b, FEELER, -0.25f, -0.2f, 0, 0.5f, 0.45f, dark);
            b.bright(true).cube(2, 2.3f, 0.22f, 0.9f, c[3]).bright(false);
            b.pop();
        }
        m.wearHat(b, t, 3.8f, 0, 4.4f);
        b.pop();
        String[] gift = GIFTS[style];
        int[] g = GIFT_COLORS[style];
        float s = 0.36f, w = gift[0].length() * s;
        b.push().move(0, 0.35f, 2.5f).turnZ(7 * wave(t, 0.5f)).skin(SMOOTH);
        solid(b, gift, -w / 2, 0, 0, s, 0.4f, g);
        if (!b.rough && (style == 1 || style == 4 || style == 5)) b.glow(0, 1, 0.2f, 5, g[0], 0.55f + 0.15f * wave(t, 0.6f));
        b.pop();
        if (style == 2 && !b.rough) for (int i = 0; i < 2; i++) {
            float p = fract(t * 0.4f + i * 0.5f), old = b.fade(2 - 2 * p);
            b.pic(NOTE, 2 + p * 1.6f + i * 0.4f, 2 + p * 4, 1.2f, 1.5f, 2, i == 0 ? 0xB08AF0 : 0x6FD0F0);
            b.unfade(old);
        }
        b.pop();
        Feel.show(b, t, m, asleep ? 7.4f : 8.4f);
        b.bright(false).skin(GRAIN);
    }

    // ---------- the kettle ----------

    private static final int[][] KETTLES = {{0xEFA066, 0xD9824A, 0xA85A30, 0x6E3A22}, {0x5C90D8, 0x3F74C0, 0x2A5090, 0xF4F6FA}, {0xFFFFFF, 0xF7ECE6, 0xD8C2BC, 0xE8708C}, {0x5E636F, 0x454954, 0x2E3038, 0x8A5A3A},
            {0xFFE27A, 0xFFCB45, 0xD0962A, 0x8A5A1C}, {0xB4F0D8, 0x8ADBBB, 0x58A88C, 0xFFFFFF}};
    private static final String[] ROSE = {".bab.", "baaab", ".bab.", "c.c..", ".cc.."}, SPECKS = {"a....a..", "...a....", ".......a", ".a......", "....a..."};

    /** A tea kettle on feet. It boils now and then: it swells, the lid rattles and the spout whistles. */
    static void kettle(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7);
        int[] c = style == 6 ? new int[]{mix(m.color, 0xFFFFFF, 0.3f), m.color, shade(m.color, 0.65f), 0xF6F8FC} : KETTLES[style];
        boolean asleep = m.mood == Motion.ASLEEP;
        float p = part(fract(t / 7.5f), 0.72f, 0.96f), boil = asleep ? 0 : m.mood == Motion.ANGRY ? 0.85f : smooth(p * 1.6f) * (1 - part(p, 0.86f, 1));
        int light = mix(hot(m, c[0]), 0xFF6A4A, 0.3f * boil), mid = mix(hot(m, c[1]), 0xFF5A3A, 0.3f * boil), dark = c[2];
        float shake = boil * 0.12f * wave(t, 14);
        b.push();
        Feel.move(b, t, m, 2.2f);
        for (int k = -1; k <= 1; k += 2) leg(b, k * 1.4f, 1.3f, 0.2f, 1.2f, 1.3f, step(t, m, k > 0 ? 0 : 0.5f), dark, c[3]);
        b.move(shake, 1.1f, 0).size(1 + 0.12f * boil, 1 + 0.07f * boil, 1 + 0.12f * boil).skin(style == 1 || style == 2 || style == 5 ? SMOOTH : METAL);
        b.on(0, 0, 0, 5, 0.6f, 4.6f, dark);
        b.on(0, 0.5f, 0, 5.8f, 3.1f, 5.2f, mid);
        b.on(0, 3.5f, 0, 5, 0.7f, 4.4f, light);
        if (!b.rough) b.on(0, 0.9f, 0, 6, 0.5f, 5.4f, mix(mid, dark, 0.5f));
        // the spout on one side, the handle on the other
        b.push().move(2.8f, 1.6f, 0).turnZ(-38);
        b.on(0, -0.3f, 0, 1.5f, 1.6f, 1.5f, mid);
        b.on(0, 1.2f, 0, 1.1f, 1.5f, 1.1f, light);
        if (!b.rough) b.on(0, 2.6f, 0, 1.4f, 0.4f, 1.4f, dark);
        b.pop();
        b.box(-4.5f, 3, -0.4f, 1.8f, 0.7f, 0.8f, c[3]);
        b.box(-4.9f, 1.2f, -0.4f, 0.7f, 2.4f, 0.8f, c[3]);
        b.box(-4.5f, 0.9f, -0.4f, 1.7f, 0.7f, 0.8f, c[3]);
        b.skin(SMOOTH);
        eyes(b, t, m, 1.25f, 2.35f, 2.6f, 0.33f, 63, mid, c[3]);
        cheeks(b, m, 2.1f, 1.45f, 2.72f, 0.34f, 0xF58A92);
        if (boil > 0.3f && m.mood == Motion.CALM) b.box(-0.35f, 1.35f, 2.72f, 0.7f, 0.7f, 0.05f, INK);
        else mouth(b, t, m, 1.65f, 2.7f, 0.24f, style == 3 ? 0xF0E6E0 : INK);
        if (style == 2) b.push().turnY(180).pixels(ROSE, -1.2f, 1, 2.64f, 0.5f, 0, 0xE8708C, 0xF6A8B8, 0x6FA85A).pop();
        if (style == 1 && !b.rough) for (int i = 0; i < 4; i++) if (i != 0) b.push().turnY(i * 90).pixels(SPECKS, -2, 1.5f, i == 2 ? 2.64f : 2.94f, 0.45f, 0, 0xF4F6FA).pop();
        // the lid
        b.push().move(0, 4.15f + boil * 0.55f * Math.abs(wave(t, 6)), 0).turnZ(boil * 7 * wave(t, 7)).skin(METAL);
        b.on(0, 0, 0, 3.8f, 0.5f, 3.4f, dark);
        b.on(0, 0.45f, 0, 2.8f, 0.4f, 2.5f, light);
        if (m.hat == null) b.on(0, 0.8f, 0, 1, 0.8f, 1, c[3]);
        m.wearHat(b, t, 0.85f, 0, 4.4f);
        b.pop();
        // steam out of the spout
        b.skin(SMOOTH);
        int n = b.rough ? 2 : boil > 0.3f ? 6 : 3;
        if (!asleep) for (int i = 0; i < n; i++) {
            float q = fract(t * (0.55f + 0.9f * (boil > 0.3f ? 1 : 0)) + i / (float) n), old = b.fade(1.6f - 1.6f * q);
            b.push().move(4.7f + q * (1 + 1.6f * boil), 3.7f + q * 3.4f, 0).turnY(i * 40 + q * 60);
            b.cube(0.4f * wave(q + i, 0.8f), 0, 0, 0.6f + 1.1f * q, 0xC8F4F7FC).pop();
            b.unfade(old);
        }
        if (style == 3 && !b.rough) b.glow(0, 0, 0, 7, 0xFF6A2A, 0.35f + 0.1f * wave(t, 0.7f) + 0.3f * boil);
        b.pop();
        Feel.show(b, t, m, 7);
        b.skin(GRAIN);
    }

    // ---------- the wolf pup ----------

    /** Back, sides, belly and snout, inside of the ears. */
    private static final int[][] WOLVES = {{0xAEB4BF, 0xC9CED7, 0xF0F2F5, 0xD9A0A0}, {0x7E6248, 0xA08263, 0xE6D6BE, 0xC98E80}, {0x63656E, 0x85878F, 0xCFD1D6, 0xB88A8C}, {0x2C2E3A, 0x444656, 0x8A8CA0, 0xA87888},
            {0x6E3E28, 0x94583A, 0xE2BE98, 0xCB8A74}, {0xAE5C28, 0xD27F42, 0xF8E6CC, 0xD89078}, {0xDDE4EE, 0xF4F7FB, 0xFFFFFF, 0xF0B8BE}, {0xCDB186, 0xE4CFA6, 0xF8EEDC, 0xD8A088}, {0x92703F, 0xBA9360, 0xEBD9B4, 0xC98E70}};
    private static final int[] COLLARS = {0xD84A4A, 0x4C9A5A, 0x4A86D8, 0xF0B63C, 0x5AC0C8, 0x7A5AC8, 0x58B8E8, 0xD84A4A, 0xE08A3A};
    private static final String[] SPOTS = {".aa...a.", ".aa.....", ".....aa.", "a....aa.", "aa......"}, STRIPES = {"a.a..a.a", "a.a..a.a", "a....a..", "..a....a"};

    /** A pup with a bushy tail that tilts its head when it listens. */
    static void wolf(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 9);
        int[] c = m.palette(WOLVES);
        int back = c[0], side = c[1], pale = c[2], collar = COLLARS[style], mark = style == 7 ? 0x6A4A32 : 0x4A3628;
        boolean asleep = m.mood == Motion.ASLEEP, happy = m.mood == Motion.HAPPY;
        float down = asleep ? 1.5f : 0;
        b.push();
        Feel.move(b, t, m, 2.6f);
        b.skin(FUR);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) {
            float swing = step(t, m, (k > 0 ? 0 : 0.5f) + (f == 0 ? 0 : 0.5f));
            leg(b, k * 0.95f, 2.1f - down, f == 0 ? 1.1f : -2.1f, 1.1f, 2.1f - down * 0.9f, asleep ? 0 : swing, side, pale);
        }
        b.move(0, -down, 0);
        b.on(0, 1.8f, -0.6f, 3.2f, 2.6f, 4.8f, side);
        b.on(0, 4.2f, -0.7f, 2.6f, 0.4f, 4.4f, back);
        if (!b.rough) b.on(0, 1.65f, -0.4f, 2.4f, 0.4f, 4, pale);
        b.on(0, 2, 1.2f, 3.8f, 2.9f, 2, side);
        b.on(0, 1.9f, 2, 2.6f, 2.4f, 0.7f, pale);
        if (style > 6 && !b.rough) for (int k = -1; k <= 1; k += 2) b.push().turnY(k * 90).pixels(style == 7 ? SPOTS : STRIPES, k > 0 ? -1 : -3, 2.1f, 1.63f, 0.5f, 0, mark).pop();
        // the tail beats fast when it is happy and hides when it is scared
        b.push().move(0, 3.9f, -2.9f).turnY(happy ? 34 * wave(t, 3.2f) : asleep ? 60 : 13 * wave(t, 0.7f)).turnX(m.mood == Motion.SCARED ? -58 : asleep ? -20 : 26 + 6 * m.swayZ);
        b.box(-0.6f, -0.6f, -1.5f, 1.2f, 1.2f, 1.7f, back);
        b.box(-0.9f, -0.9f, -3.4f, 1.8f, 1.8f, 2.1f, side);
        b.box(-0.6f, -0.6f, -4.2f, 1.2f, 1.2f, 0.9f, pale);
        b.pop();
        // the head; it listens to one side for a while, then to the other one
        float listen = 3 * wave(t, 0.09f), tilt = m.mood == Motion.CALM || happy ? 15 * (smooth(listen) - smooth(-listen)) : 0;
        b.push().move(0, asleep ? 2.6f : 4.6f, 1.9f).turnX(asleep ? 6 : m.mood == Motion.ANGRY ? 9 : 0).turnZ(tilt);
        b.skin(SMOOTH).on(0, -0.75f, -0.1f, 4, 0.7f, 3.4f, collar);
        if (!b.rough) b.skin(METAL).on(0, -1.35f, 1.75f, 0.8f, 0.9f, 0.3f, 0xFFD25A);
        b.skin(FUR);
        b.on(0, -0.1f, 0, 5, 3.9f, 3.8f, side);
        b.on(0, 3.7f, -0.1f, 4.2f, 0.4f, 3.2f, back);
        if (!b.rough) b.box(-0.6f, 2.5f, 1.8f, 1.2f, 1.4f, 0.16f, back).on(0, 1.4f, 2.5f, 1.4f, 0.3f, 1.4f, side);
        for (int k = -1; k <= 1; k += 2) {
            b.box(k * 1.55f - 0.75f, 0, 1.8f, 1.5f, 1.2f, 0.14f, pale);
            if (!b.rough) b.box(k * 2.55f - 0.4f, -0.2f, -0.4f, 0.8f, 2, 1.9f, pale);
            float fold = m.hat != null ? 72 : m.mood == Motion.SCARED || asleep ? 44 : 7 + 6 * hill(part(fract(t * 0.31f + k * 0.13f), 0.9f, 1));
            b.push().move(k * (m.hat == null ? 1.65f : 2.3f), m.hat == null ? 3.7f : 3, -0.2f).turnZ(-k * fold);
            b.taper(0, 0, 0, 1.7f, 1, 1.9f, 0.5f, 0.6f, back);
            if (!b.rough) b.taper(0, 0.1f, 0.42f, 1, 0.3f, 1.2f, 0.25f, 0.2f, c[3]);
            b.pop();
        }
        b.on(0, -0.05f, 2.4f, 2.2f, 1.5f, 1.8f, pale);
        b.skin(SMOOTH).on(0, 1, 3.1f, 1.1f, 0.75f, 0.6f, INK);
        if (happy || m.mood == Motion.CALM && fract(t * 0.07f) > 0.6f) b.on(0.1f, -0.75f - 0.1f * wave(t, 2.4f), 3.1f, 0.9f, 0.9f, 0.3f, 0xF58A9C);
        else if (m.mood == Motion.ANGRY) for (int k = -1; k <= 1; k += 2) b.on(k * 0.7f, -0.3f, 3.15f, 0.35f, 0.5f, 0.2f, 0xFFFFFF);
        eyes(b, t, m, 1.5f, 2.1f, 1.94f, 0.34f, 71, side, style == 6 || style == 2 ? 0x6FC0F0 : 0xF0B04A);
        m.wearHat(b, t, 4, -0.1f, 5);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 6 : 9);
        b.skin(GRAIN);
    }

    // ---------- the mole ----------

    private static final int[][] MOLES = {{0x9C8494, 0x87707F, 0x67545F}, {0x8488A4, 0x70748E, 0x54576C}, {0xB48A62, 0x9C7450, 0x74543A}, {0x82988A, 0x6C8074, 0x506056}, {0xD0B48E, 0xB69A78, 0x8E765A}, {0x7A7294, 0x655E7C, 0x4A445C}};
    private static final String[] NOSE = {".a.a.", "aabaa", ".bbb.", "aabaa", ".a.a."};

    /** A mole with big hands that carries something over its head and drops crumbs of earth. */
    static void mole(Brush b, float t, Motion m) {
        int[] c = m.palette(MOLES);
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2], pale = mix(light, 0xFFF0E0, 0.45f), pink = 0xF7A9B4;
        // with a hat on, the load does not fit on the head any more
        boolean asleep = m.mood == Motion.ASLEEP, low = asleep || m.hat != null;
        b.push();
        Feel.move(b, t, m, 1.8f);
        b.skin(FUR);
        for (int k = -1; k <= 1; k += 2) leg(b, k * 1.3f, 0.8f, 0.4f, 1.4f, 0.8f, step(t, m, k > 0 ? 0 : 0.5f), dark, pink);
        b.on(0, 0.5f, 0, 5.6f, 2, 4.4f, mid);
        b.on(0, 2.4f, 0, 4.8f, 0.8f, 3.8f, mid);
        b.on(0, 0.7f, 2.1f, 3.6f, 2, 0.4f, pale);
        if (!b.rough) b.push().move(0, 0.9f, -2.1f).turnX(-24).box(-0.3f, -0.3f, -1.5f, 0.6f, 0.6f, 1.6f, pink).pop();
        b.push().move(0, 2.8f, 0.2f).turnX(asleep ? 10 : 0).turnZ(4 * wave(t, 0.21f));
        b.on(0, 0, 0, 5.4f, 3.3f, 4.2f, mid);
        b.on(0, 3.2f, -0.1f, 4.4f, 0.45f, 3.4f, light);
        b.on(0, 0, 2.2f, 3, 1.5f, 1, pale);
        // the nose sniffs now and then
        float sniff = 1 + 0.16f * Math.max(0, wave(t, 2.8f)) * (fract(t * 0.2f) < 0.4f ? 1 : 0);
        b.push().move(0, 1.35f, 2.7f).size(sniff).skin(SMOOTH).pixels(NOSE, -0.8f, -0.8f, b.rough ? 0.2f : 0, 0.32f, b.rough ? 0 : 0.35f, pink, 0xE07A8C).pop();
        if (!b.rough) for (int k = -1; k <= 1; k += 2) b.on(k * 0.27f, -0.35f, 2.72f, 0.45f, 0.5f, 0.2f, 0xFFFFFF);
        eyes(b, t, m, 1.65f, 2, 2.12f, 0.34f, 83, mid, 0xB98A6A);
        cheeks(b, m, 2.15f, 0.95f, 2.12f, 0.3f, 0xE88A98);
        m.wearHat(b, t, 3.65f, -0.5f, 4.5f);
        b.pop();
        // the load and the arms
        float y = asleep ? 0 : low ? 0.1f : 6.75f + 0.12f * wave(t, 0.8f), z = asleep ? 4.7f : low ? 4.2f : 0.1f;
        for (int k = -1; k <= 1; k += 2) {
            b.skin(FUR);
            if (low) {
                b.push().move(k * 2.6f, 2.1f, 1.2f).turnY(-k * 14).turnX(26).box(-0.5f, -0.5f, 0, 1, 1, 1.9f, mid);
                b.skin(SMOOTH).box(-0.4f, -0.8f, 1.7f, 0.8f, 1.6f, 1.4f, pink).pop();
            } else {
                b.push().move(k * 3, 2.2f, 0.1f).turnZ(k * 3).box(-0.45f, 0, -0.6f, 0.9f, 3.6f, 1.2f, light);
                b.skin(SMOOTH).box(k > 0 ? -1.3f : -0.6f, 3.4f, -0.9f, 1.9f, 1, 1.8f, pink);
                if (!b.rough) for (int i = 0; i < 3; i++) b.box(k > 0 ? 0.55f : -0.95f, 4, -0.8f + i * 0.62f, 0.4f, 0.9f, 0.36f, 0xFFF4EC);
                b.pop();
            }
        }
        b.push().move(0, y, z).turnZ(asleep ? 0 : 3 * wave(t, 0.8f)).size(low ? 0.56f : 0.82f);
        load(b, t, Math.floorMod(m.style, 6));
        b.pop();
        if (!b.rough) for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.5f + rnd(i + 7)), a = i * 97;
            b.skin(GRAIN).cube(sin(a) * (2.8f + p), (low ? 2.4f : 6.4f) * (1 - p * p), cos(a) * (2.4f + p), 0.45f * (1 - 0.6f * p), m.style == 5 ? 0xFFD65A : 0x8A6444);
        }
        b.pop();
        Feel.show(b, t, m, low ? 7 : 6.4f);
        b.skin(GRAIN);
    }

    private static final String[] GRIN = {"a...a", ".....", "a.a.a", ".a.a."};

    /** What the mole carries; it stands on 0, 0, 0 and is about 5 wide. */
    private static void load(Brush b, float t, int style) {
        b.skin(SMOOTH);
        switch (style) {
            case 0 -> {
                b.on(0, 0, 0, 3, 1.8f, 3, 0xC8693F).on(0, 1.7f, 0, 3.6f, 0.8f, 3.6f, 0xDD7F50).on(0, 2.4f, 0, 2.8f, 0.2f, 2.8f, 0x5A3E2C);
                b.push().move(0, 2.5f, 0).turnZ(6 * wave(t, 0.5f)).on(0, 0, 0, 0.4f, 1.8f, 0.4f, 0x5FA84E);
                b.box(0.2f, 0.5f, -0.3f, 1.1f, 0.3f, 0.6f, 0x74C45E);
                solid(b, GIFTS[0], -1.6f, 1.3f, -0.2f, 0.46f, 0.4f, 0xF2788C, 0xFFD85A, 0x5FA84E);
                b.pop();
            }
            case 1 -> {
                b.on(0, 0, 0, 4.4f, 3.2f, 4.4f, 0xE0484E).on(0, 3, 0, 4.8f, 0.9f, 4.8f, 0xF05E62);
                b.on(0, -0.03f, 0, 1, 3.98f, 4.9f, 0xFFF0D0).on(0, -0.02f, 0, 4.9f, 3.96f, 1, 0xFFF0D0);
                for (int k = -1; k <= 1; k += 2) b.push().move(k * 0.2f, 3.9f, 0).turnZ(-k * 38).on(0, 0, 0, 0.8f, 1.6f, 0.9f, 0xFFE2A0).pop();
            }
            case 2 -> {
                b.on(0, 0, 0, 5, 3.8f, 4, 0xF08A24).on(0, 0.15f, 0, 4, 3.8f, 5, 0xE07818).on(0, 0.3f, 0, 5.4f, 3.1f, 2.6f, 0xF89C3C);
                b.on(0, 3.9f, 0, 0.9f, 1.1f, 0.9f, 0x6A8A3A).bright(true).pixels(GRIN, -1.25f, 0.9f, 2.55f, 0.5f, 0, 0xFFE27A).bright(false);
            }
            case 3 -> {
                b.on(0, 0, 0, 5.2f, 3.8f, 4.4f, 0x4E9A44);
                for (int i = 0; i < 4; i++) b.on(-1.95f + i * 1.3f, -0.03f, 0, 0.6f, 3.9f, 4.5f, 0x8CCB62);
                b.on(0, 3.8f, 0, 0.5f, 0.7f, 0.5f, 0x7A8A3A);
            }
            case 4 -> {
                b.on(0, 0, 0, 3, 1.6f, 3, 0x4E78B8).on(0, 1.5f, 0, 3.4f, 0.6f, 3.4f, 0x6A94D4);
                b.on(0, 2, 0, 1.8f, 3, 1.8f, 0x5CAE56).box(0.8f, 2.9f, -0.5f, 1.3f, 0.9f, 1, 0x5CAE56).box(1.4f, 3.4f, -0.5f, 0.8f, 1.3f, 1, 0x74C46A).on(0, 4.9f, 0, 1, 0.5f, 1, 0xF78AB0);
            }
            default -> {
                b.skin(WOOD).on(0, 0, 0, 4.8f, 2.1f, 3.6f, 0x9A6236);
                b.skin(METAL).on(0, 0.02f, 0, 0.8f, 2.12f, 3.8f, 0xF2C24A).skin(SMOOTH).bright(true).on(0, 2, 0.2f, 4, 0.6f, 2.8f, 0xFFD65A).on(-0.8f, 2.5f, 0.2f, 0.8f, 0.7f, 0.8f, 0x6FE3F0).on(0.9f, 2.5f, 0.4f, 0.7f, 0.6f, 0.7f, 0xFF6F9C).bright(false);
                b.push().move(0, 2.1f, -1.8f).turnX(-52).skin(WOOD).box(-2.4f, 0, 0, 4.8f, 1.1f, 3.6f, 0xB0743F).skin(METAL).box(-0.4f, 0.05f, -0.05f, 0.8f, 1.12f, 3.75f, 0xF2C24A).pop();
                Props.glint(b, 1.2f, 3.6f, 1.2f, 1.8f, t, 5, 0xFFF3B8);
            }
        }
    }

    // ---------- the crystal cub ----------

    private static final int[][] CUBS = {{0x94789A, 0x7C6282, 0x5A4660, 0xFFB03A, 0xFFE9A8}, {0xA87C8A, 0x8C6472, 0x684854, 0xFF6F9C, 0xFFD0E0}, {0x7C9684, 0x647C6C, 0x485C50, 0x4FE091, 0xD8FFE4}, {0xEDF3FA, 0xD2DEEC, 0xA8BACF, 0x6CCEFF, 0xE8FAFF},
            {0x6C6678, 0x565162, 0x3C3846, 0xFF4A4A, 0xFFC8B8}, {0xCB935C, 0xB07A48, 0x855832, 0xFFD84A, 0xFFF8D0}};
    private static final String[] CORE = {".a.a.", "aBaaa", "aaaaa", ".aaa.", "..a.."};

    /** A bear cub from a crystal cave. The heart of crystal in its chest beats, and the crystals on its back shine with it. */
    static void cub(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7);
        int[] c = style == 6 ? new int[]{0x827CA0, 0x6A6486, 0x4C4762, m.color, mix(m.color, 0xFFFFFF, 0.7f)} : CUBS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2];
        boolean asleep = m.mood == Motion.ASLEEP;
        // two beats and a rest; faster when it is excited
        float q = fract(t * (asleep ? 0.45f : m.mood == Motion.CALM ? 0.85f : 1.7f)), beat = Math.max(hill(part(q, 0, 0.22f)), 0.7f * hill(part(q, 0.26f, 0.5f)));
        int core = mix(shade(c[3], 0.72f), c[4], beat), gem = mix(shade(c[3], 0.8f), c[3], beat);
        float down = asleep ? 0.9f : 0;
        b.push();
        Feel.move(b, t, m, 2.2f);
        b.skin(FUR);
        for (int k = -1; k <= 1; k += 2) leg(b, k * 1.35f, 1.6f - down, 0.2f, 1.7f, 1.6f - down, step(t, m, k > 0 ? 0 : 0.5f), mid, dark);
        b.move(0, -down, 0);
        b.on(0, 1.2f, 0, 4.6f, 3.4f, 3.6f, mid);
        b.on(0, 1.4f, 1.7f, 3.4f, 2.9f, 0.4f, light);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 2.3f, 4.2f, 0.1f).turnX(step(t, m, k > 0 ? 0.5f : 0) * 0.8f - 130 * Feel.jump(m)).turnZ(k * (10 + 4 * wave(t, 0.4f)));
            b.box(-0.65f, -2.4f, -0.7f, 1.3f, 2.6f, 1.4f, mid);
            if (!b.rough) b.box(-0.72f, -2.6f, -0.77f, 1.44f, 0.8f, 1.54f, dark);
            b.pop();
        }
        // the heart in a small hollow
        b.skin(SMOOTH).box(-1.3f, 1.75f, 2.08f, 2.6f, 2.3f, 0.08f, dark);
        b.push().move(0, 2.9f, 2.22f).size(1 + 0.16f * beat).skin(GEM).bright(true).pixels(CORE, -1, -1, 0, 0.4f, b.rough ? 0 : 0.35f, core, 0xFFFFFF).bright(false).pop();
        if (!b.rough) b.glow(0, 2.9f, 2.5f, 5 + 1.5f * beat, c[3], 0.35f + 0.45f * beat);
        // crystals on the back
        b.skin(GEM).bright(true);
        crystal(b, 0, 3.5f, -1.6f, 1.2f, 3.6f, -38, 0, gem);
        crystal(b, -1.3f, 2.7f, -1.6f, 0.9f, 2.5f, -48, 24, gem);
        crystal(b, 1.3f, 2.4f, -1.6f, 0.95f, 2.8f, -52, -26, gem);
        if (!b.rough) crystal(b, 0.3f, 1.8f, -1.7f, 0.6f, 1.3f, -72, 8, gem);
        b.bright(false).skin(FUR);
        b.push().move(0, 4.4f, 0.3f).turnX(asleep ? 12 : 0).turnY(asleep ? 0 : 8 * wave(t, 0.13f)).turnZ(4 * wave(t, 0.19f));
        b.on(0, 0, 0, 5.8f, 4.1f, 4.4f, mid);
        b.on(0, 4, -0.1f, 4.8f, 0.4f, 3.6f, light);
        for (int k = -1; k <= 1; k += 2) {
            // the ears twitch, one after the other
            float twitch = 16 * hill(part(fract(t * 0.27f + (k > 0 ? 0 : 0.37f)), 0.86f, 0.93f)) + 12 * hill(part(fract(t * 0.27f + (k > 0 ? 0 : 0.37f)), 0.94f, 1));
            b.push().move(k * (m.hat == null ? 2.2f : 2.7f), m.hat == null ? 3.6f : 2.6f, -0.2f).turnZ(-k * ((m.hat == null ? 18 : 74) + twitch + (m.mood == Motion.SCARED ? 26 : 0)));
            b.on(0, 0, 0, 2, 1.7f, 1, light);
            if (!b.rough) b.skin(GEM).bright(true).on(0, 0.3f, 0.42f, 1.1f, 1, 0.3f, gem).bright(false).skin(FUR);
            b.pop();
            if (!b.rough) b.box(k * 2.9f - 0.15f, 0.2f, -1, 0.3f, 1.6f, 2, light);
        }
        b.on(0, 0.15f, 2.4f, 2.4f, 1.6f, 0.9f, light);
        b.skin(SMOOTH).on(0, 1.2f, 2.8f, 1, 0.6f, 0.4f, INK).box(-0.45f, 0.45f, 2.86f, 0.9f, 0.22f, 0.05f, INK);
        eyes(b, t, m, 1.65f, 2.35f, 2.2f, 0.36f, 95, mid, c[3]);
        cheeks(b, m, 2.25f, 0.9f, 2.2f, 0.34f, mix(light, c[3], 0.6f));
        m.wearHat(b, t, 4.3f, -0.1f, 5.8f);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 7.8f : 9);
        b.skin(GRAIN);
    }

    /** A crystal that leans to the back; turn is how far it looks to the side. */
    private static void crystal(Brush b, float x, float y, float z, float w, float h, float lean, float turn, int color) {
        b.push().move(x, y, z).turnY(turn).turnX(lean);
        if (!b.rough) b.on(0, -0.3f, 0, w, h * 0.65f + 0.3f, w, color);
        b.taper(0, b.rough ? 0 : h * 0.65f, 0, w, w, b.rough ? h : h * 0.35f, w * 0.3f, w * 0.3f, mix(color, 0xFFFFFF, 0.35f));
        b.pop();
    }

    // ---------- the wind-up toy ----------

    private static final int[][] TOYS = {{0xD3DAE2, 0xB3BCC7, 0x808A97, 0xE0484E}, {0xF0C86C, 0xD8A84A, 0x9C7430, 0x7A4A26}, {0xA9C0B2, 0x8AA294, 0x647A6E, 0xB8683A}, {0xEE6058, 0xD8443E, 0x9C2C2C, 0xFFD25A},
            {0x84C4F2, 0x5AA8E0, 0x3A78AC, 0xF4F7FB}, {0x9AD088, 0x7AB86A, 0x54884A, 0xF2788C}};
    private static final String[] GRINS = {"a......a", ".aaaaaa."}, FROWN = {".aaaaaa.", "a......a"};
    private static final String[] KEY = {".aa.aa.", "a..a..a", "a..a..a", ".aa.aa.", "...a...", "...a..."}, RUST = {"..a....a", ".aab....", "..ab..a.", ".....aab", "a.....b."};

    /** A toy out of tin with a key in its back that turns. When it sleeps the key stands still. */
    static void windup(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7);
        int[] c = style == 6 ? new int[]{mix(m.color, 0xFFFFFF, 0.3f), m.color, shade(m.color, 0.66f), 0xF4F7FB} : TOYS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2], trim = c[3];
        boolean asleep = m.mood == Motion.ASLEEP;
        // it moves in small ticks like clockwork
        float tick = (float) Math.floor(t * 4) + smooth(fract(t * 4) * 2.5f), rock = asleep ? 0 : 4 * wave(tick / 4, 0.5f);
        b.push();
        Feel.move(b, t, m, 2);
        b.skin(METAL);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.2f, 1.6f, 0).turnX(step(t, m, k > 0 ? 0 : 0.5f));
            b.on(0, -1.2f, 0, 0.9f, 1.4f, 0.9f, dark).on(0, -1.6f, 0.3f, 1.7f, 0.8f, 2.4f, trim).pop();
        }
        b.move(0, 1.5f, 0).turnZ(rock * 0.5f);
        b.on(0, 0, 0, 4.2f, 3.2f, 3.4f, mid);
        b.on(0, -0.15f, 0, 4.5f, 0.5f, 3.7f, dark);
        b.on(0, 2.8f, 0, 4.5f, 0.5f, 3.7f, light);
        // a small dial on the chest
        b.skin(SMOOTH).box(-1, 0.75f, 1.68f, 2, 1.7f, 0.16f, 0xFFF6E0).box(-1.2f, 0.6f, 1.66f, 2.4f, 2, 0.1f, trim);
        if (!b.rough) b.push().move(0, 1.2f, 1.88f).turnZ(asleep ? 60 : 50 * wave(tick / 4, 0.33f)).box(-0.1f, 0, 0, 0.2f, 1, 0.08f, 0xE0484E).pop();
        b.skin(METAL);
        for (int k = -1; k <= 1; k += 2) {
            boolean waves = k > 0 && m.mood == Motion.HAPPY;
            b.push().move(k * 2.3f, 2.6f, 0).turnX(waves ? -165 + 20 * wave(t, 2.4f) : -10 + step(t, m, k > 0 ? 0.5f : 0) + rock * 2 * k - (style == 5 && k > 0 ? 55 : 0));
            b.on(k * 0.35f, -0.4f, 0, 0.9f, 0.9f, 0.9f, trim).on(k * 0.45f, -2.1f, 0, 0.7f, 1.8f, 0.7f, mid);
            if (!b.rough) for (int i = -1; i <= 1; i += 2) b.box(k * 0.45f - 0.45f, -3, i * 0.45f - 0.2f, 0.9f, 1, 0.4f, dark);
            if (style == 5 && k > 0) {
                solid(b.push().move(0.45f, -2.7f, 0).turnX(75).on(0, 0, 0, 0.3f, 2.2f, 0.3f, 0x4F9A44).skin(SMOOTH), GIFTS[0], -1.25f, 1.8f, 0.1f, 0.36f, 0.35f, 0xF2788C, 0xFFD85A, 0x5FA84E);
                b.skin(METAL).pop();
            }
            b.pop();
        }
        // the key
        b.push().move(0, 1.9f, -1.7f).turnY(180).box(-0.5f, -0.5f, 0, 1, 1, 0.4f, dark).turnZ(asleep ? 8 : tick * 22).turnX(90);
        solid(b, KEY, -2.1f, 0, -0.3f, 0.6f, 0.6f, 0xF2C24A);
        b.pop();
        b.push().move(0, 3.3f, 0).turnZ(rock).turnY(asleep ? 0 : 6 * wave(tick / 4, 0.12f)).turnX(asleep ? 14 : 0);
        b.on(0, 0, 0, 1.8f, 0.5f, 1.8f, dark);
        b.move(0, 0.4f, 0).on(0, 0, 0, 5.4f, 3.7f, 4.2f, mid);
        b.on(0, 3.5f, 0, 5, 0.45f, 3.8f, light);
        // the jaw hangs a little lower and has its own edge
        b.on(0, -0.1f, 0.25f, 4.6f, 1.2f, 4.3f, light).skin(SMOOTH).pixels(m.mood == Motion.SCARED || m.mood == Motion.ANGRY ? FROWN : GRINS, -1.5f, 0.2f, 2.42f, 0.375f, 0, INK).skin(METAL);
        for (int k = -1; k <= 1; k += 2) {
            if (!b.rough) b.on(k * 2.85f, 1, 0, 0.5f, 1.7f, 1.7f, trim).box(k * 1.35f - 1, 1.35f, 2.05f, 2, 2, 0.12f, dark);
            b.skin(SMOOTH).box(k * 1.35f - 0.8f, 1.55f, 2.1f, 1.6f, 1.6f, 0.12f, 0xFFF6E0).skin(METAL);
        }
        if (style == 2 && !b.rough) for (int i = 0; i < 4; i++) b.push().turnY(i * 90 + 90).pixels(RUST, -1.8f, 1.2f, i == 0 || i == 2 ? 2.72f : 2.12f, 0.42f, 0, 0xB8683A, 0x9A5230).pop();
        b.skin(SMOOTH);
        Feel.eyes(b, t, m, 1.35f, 2.35f, 2.2f, 0.3f, 17);
        if (m.hat == null) {
            boolean on = !asleep && fract(tick / 8) < 0.5f;
            int lamp = m.mood == Motion.ANGRY ? 0xFF4A3A : 0xFFE27A;
            b.skin(METAL).on(0, 3.9f, 0, 1.6f, 0.5f, 1.6f, dark).skin(SMOOTH).bright(on).on(0, 4.35f, 0, 1.2f, 1.3f, 1.2f, on ? lamp : mix(lamp, 0x6A6A70, 0.6f)).bright(false);
            if (on && !b.rough) b.glow(0, 5, 0, 4.5f, lamp, 0.6f);
        }
        m.wearHat(b, t, 3.95f, -0.2f, 4.7f);
        b.pop().pop();
        Feel.show(b, t, m, 9);
        b.skin(GRAIN);
    }

    // ---------- the sheep ----------

    private static final int[] WOOL = {0xF4F2EC, 0, 0xEBC7B0, 0x3A3A44, 0x9A9EA6, 0x85583A, 0xF7A8C4, 0xCC4040, 0xF08A34, 0xFAD34E, 0x8FD24A, 0x4F8A3E, 0x36A6A8, 0x7CC4F2, 0x4663C8, 0x8A4EC0};

    /** A sheep out of puffs of wool. */
    static void sheep(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 17), wool = style == 16 ? m.color : style == 1 ? softHue(t * 0.12f) : WOOL[style];
        // the rainbow runs from the head to the tail
        int head = style == 1 ? softHue(t * 0.12f + 0.18f) : wool, tail = style == 1 ? softHue(t * 0.12f - 0.18f) : wool;
        sheep(b, t, m, style, wool, head, tail, style == 3 ? 0x6A5C66 : 0xFADFCB, style == 3 ? 0x2E2A30 : 0x5A463C);
    }

    /** Style 1 has stripes of a rainbow, and 2 has lost its wool. */
    static void sheep(Brush b, float t, Motion m, int style, int wool, int head, int tail, int skin, int hoof) {
        boolean asleep = m.mood == Motion.ASLEEP, bare = style == 2;
        int light = mix(wool, 0xFFFFFF, 0.3f), dark = shade(wool, 0.8f);
        float down = asleep ? 1.6f : 0;
        b.push();
        Feel.move(b, t, m, 2.6f);
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) leg(b, k * 1.25f, 1.9f - down, f == 0 ? 1.3f : -1.7f, 1.1f, 1.9f - down, step(t, m, (k > 0 ? 0 : 0.5f) + f * 0.5f), skin, hoof);
        b.move(0, -down, 0).skin(FUR);
        if (bare) {
            b.skin(SMOOTH).on(0, 1.8f, -0.3f, 3.6f, 3, 4.8f, skin).on(0, 4.7f, -0.5f, 2.4f, 0.35f, 3.4f, mix(skin, 0xFFFFFF, 0.3f)).skin(FUR);
            b.on(0, 3.6f, -2.9f, 1.4f, 1.4f, 0.9f, 0xF4F2EC);
        } else {
            if (style == 1) for (int i = 0; i < 5; i++) b.on(0, 1.5f, 1.68f - i * 1.04f, 5, 3.4f, 1.04f, softHue(t * 0.12f + 0.12f - i * 0.075f)).on(0, 4.6f, 1.18f - i * 0.84f, 4, 0.8f, 0.84f, mix(softHue(t * 0.12f + 0.12f - i * 0.075f), 0xFFFFFF, 0.25f));
            else b.on(0, 1.5f, -0.4f, 5, 3.4f, 5.2f, wool).on(0, 4.6f, -0.5f, 4, 0.8f, 4.2f, light);
            b.on(0, 1.2f, -0.4f, 4.2f, 0.6f, 4.4f, dark);
            for (int k = -1; k <= 1; k += 2) {
                if (!b.rough) b.on(k * 2.5f, 2, 0.7f, 0.9f, 2.2f, 2, wool).on(k * 2.5f, 2.4f, -1.7f, 0.9f, 2, 1.8f, light);
                b.on(k * 1.2f, 2.2f, -3.1f, 1.8f, 2, 0.8f, tail);
            }
            b.on(0, 3.4f, -3.3f, 1.2f, 1.2f, 0.8f, mix(tail, 0xFFFFFF, 0.3f));
        }
        b.push().move(0, 3.6f, 2.1f).turnX(asleep ? 18 : 5 * wave(t, 0.23f)).turnZ(asleep ? 0 : 5 * wave(t, 0.14f));
        b.skin(SMOOTH).on(0, 0, 0.6f, 3.8f, 3.6f, 3, skin);
        b.on(0, 0.1f, 2.2f, 2.6f, 1.5f, 0.5f, mix(skin, 0xFFFFFF, 0.35f));
        if (!b.rough) b.box(-0.5f, 1.05f, 2.43f, 1, 0.4f, 0.08f, 0xE8808C).box(-0.15f, 0.65f, 2.43f, 0.3f, 0.42f, 0.06f, 0xC86A78);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.9f, 2.7f, 0.4f).turnZ(-k * (16 + 7 * wave(t + k * 0.3f, 0.6f) + (m.mood == Motion.SCARED ? 34 : 0)));
            b.box(k > 0 ? 0 : -1.7f, -0.45f, -0.4f, 1.7f, 0.9f, 0.8f, skin);
            if (!b.rough) b.box(k > 0 ? 0.3f : -1.4f, -0.25f, 0.34f, 1.1f, 0.5f, 0.12f, 0xE8A0A0);
            b.pop();
        }
        Feel.eyes(b, t, m, 1.1f, 2.2f, 2.12f, 0.31f, 29);
        b.skin(FUR);
        if (!bare) {
            b.on(0, 3.1f, 0.2f, 4.3f, 1.2f, 3.2f, head).on(0, 4.1f, 0.1f, 3.1f, 0.7f, 2.4f, mix(head, 0xFFFFFF, 0.3f)).on(0, 2.9f, 1.75f, 2.4f, 0.8f, 0.8f, mix(head, 0xFFFFFF, 0.3f));
            b.on(0, 0.6f, -0.8f, 4.3f, 2.8f, 1.2f, head);
        } else b.on(0.2f, 3.5f, 1.2f, 1, 0.7f, 1, 0xF4F2EC);
        m.wearHat(b, t, bare ? 3.6f : 4.5f, 0.3f, 4.3f);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 6.4f : 8.4f);
        b.skin(GRAIN);
    }

    /** A soft color of the rainbow. */
    static int softHue(float h) {
        return mix(hue(h), 0xFFFFFF, 0.3f);
    }
}
