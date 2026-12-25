package de.slyrex.frosch.cosmetic;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Packs.behind;
import static de.slyrex.frosch.cosmetic.Props.patch;

/**
 * What hangs across the back on a belt: katanas, a guitar, a banner and a trident. Below the shoulders it stays between x -4
 * and 4, because of the arms; above them it leans back, so that it does not touch the head.
 */
final class Gear {
    private Gear() {
    }

    /** Everything for the back that is new; it comes after the old things. */
    static void list() {
        Wardrobe.back("shulkerbag", "Shulker backpack", Packs::shulkerbag).style("Shulker", 0x976797).style("White", 0xE4E8EC).style("Black", 0x34343E).style("Red", 0xB4302C).style("Orange", 0xF0761A)
                .style("Yellow", 0xF8C028).style("Lime", 0x70C01E).style("Cyan", 0x1A9098).style("Blue", 0x3C46B0).style("Theme", 0x4ADE80).fresh();
        Wardrobe.back("guitar", "Guitar", Gear::guitar).style("Oak", 0xD8A05A, 0x6E4422).style("Cherry", 0xFFBCD4, 0x8C3A5C).style("Rock", 0xE23B3B, 0xF4F4F4).style("Sunburst", 0xFFC84A, 0x3A2014).style("Nether", 0x26222C, 0xFF7A1E)
                .style("Theme", 0x4ADE80, 0x1E222C).fresh();
        Wardrobe.back("banner", "Banner", Gear::banner).style("Frog", 0x1F7A42, 0x5CF08E).style("Creeper", 0x5CB84A, 0x10180E).style("Skull", 0x1E1C24, 0xF0EEE6).style("Ominous", 0xE4E6E8, 0x1E7A78).style("Royal", 0xB4202C, 0xFFC93A)
                .style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.back("trident", "Trident", Gear::trident).style("Drowned", 0x5CB0A0, 0xB8F0DC).style("Channeling", 0xA8B8CC, 0xFFE04A).style("Riptide", 0x4FA0E8, 0x8CF0FF).style("Golden", 0xFFD04A, 0x7A2430).style("Nether", 0x4A444C, 0xFF7A1E)
                .style("Coral", 0xFF8AB8, 0x2A6A8C).style("Theme", 0x4ADE80).fresh();
        Wardrobe.back("spider", "Spider legs", Limbs::spider).style("Spider", 0x4A3E38, 0xE02424).style("Cave spider", 0x1C5A66, 0xE02424).style("Black widow", 0x17141A, 0xF03030).style("Ender", 0x1E1828, 0xD884FF).style("Bone", 0xE8E0CC, 0x4A4450)
                .style("Theme", 0x9AA4B4, 0x4ADE80).fresh();
        Wardrobe.back("copper", "Copper wings", Frames::copper).style("Patina", 0xD0744E, 0x52A284).style("Copper", 0xD0744E, 0xF0A07A).style("Exposed", 0xA17D68, 0xC8A088).style("Weathered", 0x6C996E, 0x94C090).style("Oxidized", 0x52A284, 0x84D8B4)
                .style("Aging", 0xF0A07A, 0x35745F).fresh();
    }

    // ---------- helpers ----------

    /** A belt from one shoulder across the chest to the hip, and the same way down the back. side: 1 starts at the shoulder at -x. */
    private static void sash(Brush b, int side, int color, int metal) {
        b.skin(WOOD).push().move(0, -5.9f, 0).turnZ(side * 33).box(-0.7f, -6.3f, 1.9f, 1.4f, 12.6f, side > 0 ? 0.5f : 0.4f, color);
        if (!b.rough) b.box(-0.7f, -6.3f, -2.4f, 1.4f, 12.6f, 0.5f, shade(color, 0.85f)).skin(METAL).box(-1, -1.2f, 2.2f, 2, 1.6f, 0.4f, metal);
        b.pop();
    }

    /**
     * Goes to something that hangs on the back. From here on x is to the right for somebody who stands behind the wearer, and z
     * points away from the back. lean: how far the top is away from the head; turn: more than 0 brings the top to the left.
     */
    private static Brush hang(Brush b, float y, float lean, float turn) {
        return b.push().move(0, y, -2.5f).turnY(180).turnX(lean).turnZ(turn);
    }

    // ---------- katanas ----------

    private static final int CHERRY = 3, BAMBOO = 4, NETHER = 5, ENDER = 6;
    private static final String[] WRAP = {"a.", ".a", "a.", ".a", "a.", ".a", "a.", ".a", "a.", ".a"}, BLOSSOM = {".a.", "aba", ".a."};

    static void katanas(Brush b, float t, Motion m) {
        int kind = m.style;
        // both sheaths or blades, their light edge, metal, the two colors of the handle, the two cords
        int[] c = m.palette(new int[]{0x26232E, mix(m.color, 0, 0.4f), mix(m.color, 0xFFFFFF, 0.3f), 0xE2B04A, 0xEFE7D6, 0x26232E, m.color, 0xEFE7D6}, new int[]{0xB42A2E, 0x8C1E26, 0xFF7A6A, 0xE2B04A, 0x26222C, 0xC83A3A, 0xE2B04A, 0xEFE7D6},
                new int[]{0xAEB8C8, 0xAEB8C8, 0xF8FBFF, 0x3A3E4A, 0x2A3A5C, 0xC8D0DC, 0, 0}, new int[]{0xF4A8C8, 0xF8EEF2, 0xFFFFFF, 0xE8A890, 0x8C2C58, 0xFFC8DC, 0xC84A88, 0xF4A8C8}, new int[]{0x8CB84A, 0x7AA63C, 0xC8E07A, 0x5E7E2A, 0xD8C078, 0x8A6A34, 0xD8C078, 0xD8C078},
                new int[]{0x3A2E34, 0x3A2E34, 0xFF8A2E, 0xC89A3C, 0x5A1C20, 0x1E1418, 0, 0}, new int[]{0x1A1424, 0x2A1E3C, 0xD084FF, 0x8A5ED0, 0x3A2C54, 0xC77BFF, 0xC77BFF, 0x8A5ED0}, new int[]{0x3CC8BE, 0x3CC8BE, 0xDCFFFA, 0x1E7A78, 0x6A4A2C, 0x3A2818, 0, 0});
        boolean bare = c[6] == 0 && c[7] == 0;
        sash(b, 1, 0x4A3220, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            hang(b, -7, 5, 0).size(s, 1, 1).turnZ(33 + 1.6f * wave(t + s * 0.2f, 0.5f) * (0.3f + m.speed)).move(0, 0, s > 0 ? 1.9f : 0.5f);
            if (bare) blade(b, t, kind == NETHER, c[0], kind == NETHER ? mix(c[2], 0xFFE25A, 0.5f + 0.5f * wave(t + s * 0.1f, 0.5f)) : c[2], fract(t * 0.23f + s * 0.06f) * 6);
            else sheath(b, t, m, kind, s, c);
            handle(b, c);
            b.pop();
        }
        if (kind == NETHER || kind == ENDER) Wings.dust(b, t, c[2], c[3]);
        else if (kind == CHERRY && !b.rough) petals(b, t);
        else for (int s = -1; s <= 1 && !b.rough; s += 2) Props.glint(b, s * 7.4f, 4.6f, -5.6f, 3, t, 504 + s * 3, 0xFFFFFF);
        b.skin(GRAIN);
    }

    /** The sheath along y, bent at its lower end, with gold at both ends and a cord. */
    private static void sheath(Brush b, float t, Motion m, int kind, int s, int[] c) {
        int color = c[s > 0 ? 0 : 1], cord = c[s > 0 ? 6 : 7], gold = c[3];
        b.skin(kind == BAMBOO ? WOOD : SMOOTH).box(-0.8f, -2.4f, -0.5f, 1.6f, 7.4f, 1, color);
        b.push().move(0, -2.3f, 0).turnZ(-5).box(-0.76f, -5, -0.47f, 1.52f, 5.2f, 0.94f, shade(color, 0.88f)).skin(METAL).box(-0.92f, -6, -0.6f, 1.84f, 1.3f, 1.2f, gold).pop();
        b.skin(METAL).box(-0.95f, 4.6f, -0.62f, 1.9f, 0.9f, 1.24f, gold);
        if (b.rough) return;
        // light falls on one edge
        if (kind == ENDER) b.bright(true);
        patch(b, -0.55f, -2.2f, 0.52f, 0.35f, 6.6f, kind == ENDER ? c[2] : mix(color, 0xFFFFFF, 0.35f));
        b.bright(false);
        if (kind == BAMBOO) {
            for (int k = 0; k < 3; k++) b.skin(WOOD).box(-0.95f, -1.9f + k * 2.2f, -0.65f, 1.9f, 0.4f, 1.3f, c[3]);
            return;
        }
        if (kind == CHERRY) b.pixels(BLOSSOM, -0.75f, 2.8f, 0.55f, 0.5f, 0, s > 0 ? 0xFFFFFF : 0xFF8AB4, 0xFFC93A);
        // the cord is tied around it, and its two ends hang straight down
        b.skin(FUR).box(-1.02f, 1, -0.7f, 2.04f, 1.5f, 1.4f, cord).push().move(-0.3f, 1.5f, 0.7f).turnZ(-33);
        for (int k = -1; k <= 1; k += 2) {
            b.push().turnZ(k * 10 + s * 14 * m.swayX + 4 * wave(t + k * 0.2f, 0.6f)).turnX(-24 * Math.max(0, m.swayZ));
            b.box(-0.25f, -2.6f, 0, 0.5f, 2.6f, 0.4f, cord).box(-0.42f, -3.5f, -0.08f, 0.84f, 1, 0.56f, shade(cord, 0.8f)).pop();
        }
        b.pop();
    }

    /** A blade without its sheath, held by two loops. shine: from 0 to 1 a light runs along it. */
    private static void blade(Brush b, float t, boolean hot, int steel, int edge, float shine) {
        b.skin(METAL).box(-0.6f, -2.4f, -0.22f, 1.05f, 7.9f, 0.44f, steel).push().move(0, -2.35f, 0).turnZ(-5).box(-0.6f, -5, -0.2f, 1.05f, 5.1f, 0.4f, steel).pop();
        b.bright(hot).box(0.45f, -2.4f, -0.14f, 0.45f, 7.9f, 0.28f, edge);
        b.push().move(0, -2.35f, 0).turnZ(-5).box(0.45f, -4.5f, -0.12f, 0.45f, 4.6f, 0.24f, edge).box(-0.6f, -5.9f, -0.18f, 0.6f, 0.9f, 0.36f, edge).pop();
        if (shine < 1 && !b.rough) b.bright(true).skin(SMOOTH).box(-0.65f, -2.2f + shine * 6.6f, -0.28f, 1.5f, 0.9f, 0.56f, 0xFFFFFF);
        b.bright(false).skin(WOOD).box(-0.95f, -4.4f, -0.45f, 2.1f, 1, 0.9f, 0x4A3220).box(-0.95f, 1.4f, -0.45f, 2.1f, 1, 0.9f, 0x4A3220);
    }

    /** Guard, handle with its pattern, and the end. */
    private static void handle(Brush b, int[] c) {
        b.skin(METAL).box(-1.8f, 5.5f, -1.15f, 3.6f, 0.5f, 2.3f, c[3]).skin(FUR).box(-0.6f, 6, -0.5f, 1.2f, 6, 1, c[4]);
        if (b.rough) return;
        b.pixels(WRAP, -0.6f, 6, 0.53f, 0.6f, 0, c[5]);
        behind(b, WRAP, 0, 6, -0.53f, 0.6f, c[5]);
        b.skin(METAL).box(-0.72f, 11.8f, -0.62f, 1.44f, 0.8f, 1.24f, c[3]);
    }

    /** Cherry petals that sail down behind the back. */
    private static void petals(Brush b, float t) {
        b.skin(SMOOTH);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.16f + i / 5f), old = b.fade(Math.min(1, hill(p) * 4));
            b.push().move((rnd(i + 3) - 0.5f) * 12 + 1.6f * sin(p * 720), 4 - p * 20, -6 - 2 * rnd(i + 9)).turnX(p * 300 + i * 50).turnZ(40 * sin(p * 720)).cube(0, 0, 0, 1, 0.8f, 0.12f, i % 2 == 0 ? 0xFFB8D6 : 0xFFDCEA).pop();
            b.unfade(old);
        }
    }

    // ---------- guitar ----------

    /** Every guitar has its wood and the picture on its top: a is the edge, b the color, c the light middle. */
    private static final String[] ROUND = {"..aaa..", ".aaaaa.", ".aaaaa.", "..aaa..", ".aaaaa.", "aaaaaaa", "aaaaaaa", "aaaaaaa", ".aaaaa."}, ROUND_TOP = {"..aaa..", ".abbba.", ".abbba.", "..bbb..", ".abbba.", "abbbbba", "abbbbba", "abbbbba", ".aaaaa."},
            HORNS = {"a.....a", "aa...aa", "aaaaaaa", ".aaaaa.", ".aaaaa.", "aaaaaaa", "aaaaaaa", ".aaaaa."}, HORNS_TOP = {"a.....a", "ab...ba", "abbbbba", ".bcccb.", ".bcccb.", "abcccba", "abbbbba", ".aaaaa."},
            VEE = {"...a...", "..aaa..", "..aaa..", ".aaaaa.", ".aaaaa.", ".aa.aa.", "aaa.aaa", "aa...aa", "aa...aa"}, VEE_TOP = {"...a...", "..aba..", "..aba..", ".abbba.", ".aCbCa.", ".aC.Ca.", "abC.Cba", "aC...Ca", "aa...aa"},
            HOLE = {".aaa.", "abbba", "abbba", "abbba", ".aaa."}, GUARD = {"aaa..", "aaaa.", "aaaaa", ".aaaa", "..aaa"};

    static void guitar(Brush b, float t, Motion m) {
        int shape = m.pick(0, 0, 1, 1, 2, 1);
        // side, edge, color, light, neck, board, metal, strings
        int[] c = m.palette(new int[]{0x6E4422, 0x8A5A30, 0xD8A05A, 0xF4D8A0, 0x7A4E2A, 0x3A2416, 0xE2B04A, 0xF4F0E4}, new int[]{0x8C3A5C, 0xC8648C, 0xFFBCD4, 0xFFFFFF, 0x9A5A48, 0x4A2430, 0xF2D8B0, 0xFFFFFF},
                new int[]{0x7A1420, 0xA01C2A, 0xE23B3B, 0xFF6A5A, 0xD8B078, 0x3A2416, 0xD8DEE9, 0xF8FBFF}, new int[]{0x2A1810, 0x3A2014, 0xC8581E, 0xFFC84A, 0x8A5A30, 0x2A1810, 0xD8DEE9, 0xF8FBFF},
                new int[]{0x17141A, 0x2A2630, 0x423A48, mix(0xFF6A1E, 0xFFC23C, 0.5f + 0.5f * wave(t, 0.7f)), 0x3A343E, 0x17141A, 0xC89A3C, 0xFFB04A},
                new int[]{0x1E222C, shade(m.color, 0.45f), m.color, mix(m.color, 0xFFFFFF, 0.45f), 0x3A4254, 0x1E222C, 0xD8DEE9, mix(m.color, 0xFFFFFF, 0.7f)});
        sash(b, -1, 0x4A3220, c[6]);
        hang(b, -8, 9, -29 + 1.8f * wave(t, 0.5f) * (0.3f + m.speed) - 5 * m.swayX);
        // how thick the body is; everything else lies on top of it
        float top = shape == 0 ? 1.8f : 1.3f;
        b.skin(WOOD).pixels(shape == 0 ? ROUND : shape == 1 ? HORNS : VEE, -3.5f, -4.5f, 0.1f, 1, top - 0.1f, c[0]);
        b.pixels(shape == 0 ? ROUND_TOP : shape == 1 ? HORNS_TOP : VEE_TOP, -3.5f, -4.5f, top + 0.03f, 1, 0, c[1], c[2], c[3]);
        b.box(-0.6f, shape == 2 ? 3 : 2.4f, top - 0.8f, 1.2f, 10.5f, 0.85f, c[4]).box(-0.65f, 1.2f, top + 0.02f, 1.3f, 11.8f, 0.4f, c[5]);
        b.box(-1, 12.9f, top - 0.75f, 2, 2.8f, 0.8f, c[4]);
        b.skin(METAL).box(-1.4f, -3.3f, top, 2.8f, 0.6f, 0.45f, shape == 0 ? c[5] : c[6]);
        if (!b.rough) {
            b.skin(SMOOTH);
            if (shape == 0) b.pixels(HOLE, -1.25f, -1.4f, top + 0.06f, 0.5f, 0, c[3], 0x1E120A);
            else {
                if (shape == 1) b.pixels(GUARD, -1.9f, -3.4f, top + 0.06f, 0.75f, 0, 0xF4F4F4);
                for (int i = 0; i < 2; i++) b.box(-1.2f, -0.2f - i * 1.7f, top, 2.4f, 0.8f, 0.3f, 0x1E1C24);
                b.skin(METAL).box(1.9f, -2.6f, top, 0.6f, 0.6f, 0.4f, c[6]).box(2.4f, -3.6f, top, 0.6f, 0.6f, 0.4f, c[6]);
            }
            for (int i = 0; i < 5; i++) patch(b, -0.65f, 3.4f + i * 1.9f, top + 0.44f, 1.3f, 0.18f, c[6]);
            for (int i = 0; i < 4; i++) b.box(i % 2 == 0 ? 0.9f : -1.6f, 13.4f + i / 2 * 1.2f, top - 0.6f, 0.7f, 0.6f, 0.5f, c[6]);
            // the strings of the last one shine one after the other
            boolean light = m.style == 5 || shape == 2;
            b.bright(light);
            for (int i = 0; i < 3; i++) patch(b, -0.46f + i * 0.4f, -3, top + 0.48f, 0.12f, 16, light ? mix(c[7], c[2], hill(fract(t * 0.5f - i * 0.2f)) * 0.7f) : c[7]);
            b.bright(false);
        }
        b.pop();
        // it still sounds a little
        b.bright(true);
        for (int i = 0; i < (b.rough ? 1 : 3); i++) {
            float p = fract(t * 0.2f + i / 3f), old = b.fade(Math.min(1, 3 * hill(p)) * 0.9f);
            b.push().move((i - 1) * 3 + 1.5f * wave(t + i * 0.4f, 0.4f), -6 + p * 12, -6 - p * 2).pic(NOTE, 1.9f, 2.4f, m.style == 5 ? c[3] : mix(hue(t * 0.05f + i * 0.33f), 0xFFFFFF, 0.25f)).pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- banner ----------

    /** Cuts a picture into strips of three rows, because every strip of the cloth moves by itself. */
    private static String[][] strips(String... rows) {
        String[][] out = new String[rows.length / 3][];
        for (int i = 0; i < out.length; i++) out[i] = Arrays.copyOfRange(rows, i * 3, i * 3 + 3);
        return out;
    }

    /** What is on the banners: a is the cloth, b the border, the others are free. */
    private static final String[][][] MOTIFS = {
            strips("bbbbbbbbbb", "..........", "..cc..cc..", ".cddccddc.", ".cdeccedc.", ".cccccccc.", "cccccccccc", "cfccccccfc", "ccffffffcc", ".cccccccc.", "..........", ".........."),
            strips("bbbbbbbbbb", "..........", "..cc..cc..", "..cc..cc..", "....cc....", "...cccc...", "...cccc...", "...c..c...", "..........", "..........", "bbbbbbbbbb", ".........."),
            strips("bbbbbbbbbb", "..cccccc..", ".cccccccc.", ".cddccddc.", ".cddccddc.", ".cccddccc.", "..cccccc..", "..c.cc.c..", "cc......cc", "..cc..cc..", "....cc....", "..cc..cc.."),
            strips("bbbbbbbbbb", "b...cc...b", "b..cccc..b", "b.cddddc.b", "bcddddddcb", "bceeddeecb", "bcdfeefdcb", "bcddeeddcb", "b.cdeedc.b", "b.cddddc.b", "b..cccc..b", "b...cc...b"),
            strips("bbbbbbbbbb", "..........", ".c..cc..c.", ".b..bb..b.", ".bb.bb.bb.", ".bbbbbbbb.", ".bdbddbdb.", ".eeeeeeee.", "..........", "b...bb...b", ".b.b..b.b.", "..b....b.."),
            strips("bbbbbbbbbb", "..........", "..cc..cc..", ".cdcccccc.", ".cccccccc.", ".cccccccc.", "..cccccc..", "...cccc...", "....cc....", "..........", "bbbbbbbbbb", "..........")};
    private static final String[] TAIL = {"aaaaaaaaaa", "aaaa..aaaa", "bbb....bbb"};

    static void banner(Brush b, float t, Motion m) {
        String[][] motif = MOTIFS[Math.floorMod(m.style, MOTIFS.length)];
        int[] c = m.palette(new int[]{0x1F7A42, 0xF2D060, 0x5CF08E, 0xFFFFFF, 0x10241A, 0x145A30}, new int[]{0x5CB84A, 0x2E6A28, 0x10180E}, new int[]{0x26232E, 0x6A6674, 0xF0EEE6, 0x26232E}, new int[]{0xE4E6E8, 0x24282C, 0x1E7A78, 0x9CA4A4, 0x2A2E32, 0x3FAE6A},
                new int[]{0xB4202C, 0xFFC93A, 0xFFF0A0, 0x4FA8FF, 0xC88A1E}, new int[]{m.color, shade(m.color, 0.45f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.5f)});
        int gold = m.style == 2 || m.style == 3 ? 0x9AA2B0 : 0xE2B04A;
        sash(b, 1, 0x5A3A24, gold);
        // from here on z points away from the back; the pole leans back, away from the head
        b.push().move(0, -11.4f, -2.6f).turnY(180).turnX(11).skin(WOOD);
        b.box(-1.1f, -0.7f, -0.3f, 2.2f, 3.6f, 2.2f, 0x5A3A24).on(0, 0, 0.8f, 1, 27, 1, 0x8A6238).on(0, 25.9f, 0.8f, 11, 0.9f, 0.9f, 0x9A7044);
        b.skin(METAL).on(0, 27, 0.8f, 1.5f, 0.9f, 1.5f, gold).taper(0, 27.9f, 0.8f, 1.1f, 1.1f, 2, 0, 0, gold);
        if (!b.rough) for (int s = -1; s <= 1; s += 2) b.on(s * 5.7f, 25.7f, 0.8f, 1.1f, 1.3f, 1.3f, gold);
        // the cloth hangs straight down and flies when its wearer runs
        float wind = Math.max(m.speed, m.air);
        b.move(0, 26, 1.5f).turnX(-11 - 22 * Math.max(0, m.swayZ) - 9 * wind).turnZ(5 * m.swayX).skin(FUR);
        for (int i = 0; i < 5; i++) {
            b.turnX((i == 0 ? 2 : 5.5f) * (0.5f + wind) * wave(t - i * 0.17f, 0.5f));
            if (i == 4) {
                b.pixels(TAIL, -5, -3, 0, 1, 0.4f, c[0], c[1]);
                break;
            }
            b.box(-5, -3, 0, 10, 3.02f, 0.4f, c[0]);
            b.pixels(motif[i], -5, -3, 0.43f, 1, 0, c);
            behind(b, motif[i], 0, -3, -0.03f, 1, c);
            b.move(0, -3, 0);
        }
        b.pop().skin(GRAIN);
    }

    // ---------- trident ----------

    private static final int CHANNELING = 1, RIPTIDE = 2, GOLDEN = 3, HOT = 4, CORAL = 5, LIGHT = 6;

    static void trident(Brush b, float t, Motion m) {
        int kind = m.style;
        // light edge, metal, dark metal, grip, gem
        int[] c = m.palette(new int[]{0xC4F4E2, 0x5CB0A0, 0x2F7268, 0x3A4A54, 0x4FE8FF}, new int[]{0xFFFFFF, 0xA8B8CC, 0x5A6A84, 0x2A3246, 0xFFE04A}, new int[]{0xD0F0FF, 0x4FA0E8, 0x2460B0, 0x1E3460, 0x8CF0FF}, new int[]{0xFFF6B0, 0xFFD04A, 0xB87A1E, 0x7A2430, 0x4FA8FF},
                new int[]{0x9A8E9A, 0x4A444C, 0x2A262C, 0x5A1C20, 0xFF7A1E}, new int[]{0xFFE0EC, 0xFF8AB8, 0xC84A88, 0x2A6A8C, 0xFFE04A}, new int[]{mix(m.color, 0xFFFFFF, 0.75f), m.color, shade(m.color, 0.5f), 0x2A3040, 0xFFFFFF});
        sash(b, 1, 0x4A3626, c[1]);
        hang(b, -6.4f, 10, -28 + 1.5f * wave(t, 0.45f) * (0.3f + m.speed) - 4 * m.swayX);
        // pole, grip and lower end
        b.skin(METAL).box(-0.55f, -8.2f, 0.4f, 1.1f, 17, 1.1f, c[1]).box(-0.85f, -9.4f, 0.1f, 1.7f, 1.3f, 1.7f, c[2]).box(-0.45f, -10.4f, 0.5f, 0.9f, 1, 0.9f, c[0]);
        b.skin(FUR).box(-0.75f, -3.2f, 0.2f, 1.5f, 3.4f, 1.5f, c[3]);
        // the head
        b.skin(METAL).box(-3.1f, 8.6f, 0.3f, 6.2f, 1.3f, 1.3f, c[2]).box(-1.2f, 8, -0.05f, 2.4f, 2.5f, 2, c[1]);
        b.bright(kind == LIGHT);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s * 2.5f - 0.55f, 9.9f, 0.45f, 1.1f, 3.9f, 1, c[1]).box(s * 2.5f - 0.3f, 13.8f, 0.6f, 0.6f, 1.1f, 0.7f, c[0]);
            if (!b.rough) b.box(s > 0 ? 3.05f : -3.75f, 11.6f, 0.6f, 0.7f, 1.3f, 0.7f, c[0]).box(s > 0 ? 0.6f : -1.3f, 13.2f, 0.6f, 0.7f, 1.3f, 0.7f, c[0]);
        }
        b.box(-0.6f, 10.5f, 0.35f, 1.2f, 5, 1.2f, c[1]).box(-0.35f, 15.5f, 0.6f, 0.7f, 1.3f, 0.7f, c[0]).bright(false);
        if (!b.rough) {
            b.skin(SMOOTH).box(-0.95f, 0.2f, 0, 1.9f, 0.6f, 1.9f, c[2]).box(-0.95f, -3.7f, 0, 1.9f, 0.6f, 1.9f, c[2]);
            patch(b, -0.4f, -7.6f, 1.53f, 0.35f, 3.8f, c[0]);
            patch(b, -0.4f, 1.2f, 1.53f, 0.35f, 6.6f, c[0]);
        }
        b.skin(SMOOTH).bright(true).box(-0.55f, 8.7f, 1.8f, 1.1f, 1.1f, 0.4f, mix(c[4], 0xFFFFFF, 0.25f + 0.25f * wave(t, 0.5f))).bright(false);
        power(b, t, kind, c);
        b.pop().skin(GRAIN);
    }

    /** What the trident can do. */
    private static void power(Brush b, float t, int kind, int[] c) {
        int step = (int) (t * 8);
        switch (kind) {
            case CHANNELING -> {
                // sparks jump from one point to the next one, but not all the time
                b.bright(true).skin(SMOOTH);
                for (int s = -1; s <= 1; s += 2) {
                    if (rnd(step + s * 5) < 0.45f) continue;
                    float y = 13 + 1.5f * rnd(step + s), mid = 12 + 2 * rnd(step * 3 + s);
                    b.bar(s * 2.5f, y, 1, s * 1.4f, mid, 1.2f, 0.4f, 0xFFFFFF);
                    b.bar(s * 1.4f, mid, 1.2f, 0, 15.6f, 1, 0.4f, c[4]);
                }
                b.bright(false);
                Wings.halo(b, 0, 13, -0.4f, 12, c[4], 0.3f + 0.3f * rnd(step));
            }
            case RIPTIDE -> {
                // water turns around the pole
                b.skin(SMOOTH);
                for (int i = 0; i < 2; i++) {
                    float p = fract(t * 0.3f + i / 2f), old = b.fade(Math.min(1, 3 * hill(p)));
                    b.push().move(0, -7 + 14 * p, 0.95f).turnY(t * 220 + i * 45).ring(0, 0.7f, 1.3f + 0.7f * p, 0.5f, alpha(c[4], 0.75f)).pop();
                    b.unfade(old);
                }
            }
            case GOLDEN -> {
                // two red ribbons below the head
                b.skin(FUR);
                for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.4f, 8.2f, 1.7f).turnZ(28 + s * 16 + 5 * wave(t + s * 0.2f, 0.5f)).box(-0.5f, -4.4f, 0, 1, 4.4f, 0.3f, s > 0 ? 0xD83A3A : 0xB02830).pop();
                Props.glint(b, 0, 15.5f, 1.6f, 3.6f, t, 512, 0xFFFFFF);
                Props.glint(b, 2.5f, 13.6f, 1.6f, 3, t, 517, 0xFFFFFF);
            }
            case HOT -> {
                // fire on the three points: the flame of the jetpack upside down
                int[] fire = {0xFFF4C0, 0xFFB02E, 0xF0501A};
                for (int s = -1; s <= 1; s++) {
                    b.push().move(s * 2.5f, s == 0 ? 16.2f : 14.4f, 0.95f).size(1, -1, 1);
                    Frames.burn(b, t, s == 0 ? 1.3f : 1, 0.16f, s + 2, fire);
                    b.pop();
                }
                Wings.halo(b, 0, 14, -0.4f, 13, 0xFF7A1E, 0.45f);
            }
            case CORAL -> {
                if (b.rough) return;
                b.skin(GRAIN).box(0.5f, -6.4f, 0.8f, 1.5f, 0.6f, 0.6f, 0xFFE04A).box(1.5f, -5.9f, 0.8f, 0.6f, 1.7f, 0.6f, 0xFFE04A).box(-1.9f, 3.4f, 0.7f, 1.5f, 0.6f, 0.6f, 0x4FA8FF).box(-2, 3.9f, 0.7f, 0.6f, 1.9f, 0.6f, 0x4FA8FF);
                b.box(0.8f, 5.6f, 1, 1.2f, 0.5f, 0.6f, 0xC77BFF).box(1.6f, 6, 1, 0.5f, 1.3f, 0.6f, 0xC77BFF);
            }
            case LIGHT -> Wings.halo(b, 0, 12.5f, -0.4f, 14, c[1], 0.5f);
            default -> {
                // it has just come out of the water: drops and bubbles
                b.skin(SMOOTH);
                for (int i = 0; i < (b.rough ? 2 : 5); i++) {
                    float p = fract(t * 0.4f + i / 5f), s = 0.35f + 0.45f * rnd(i + 3);
                    b.cube((rnd(i + 11) - 0.5f) * 5 + 0.5f * wave(t + i, 0.7f), 7 + 11 * p, 1.4f + rnd(i + 21), s, alpha(0xC8F8FF, 0.75f * (1 - p)));
                }
            }
        }
    }
}
