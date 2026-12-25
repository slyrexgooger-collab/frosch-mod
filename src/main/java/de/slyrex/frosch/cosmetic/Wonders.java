package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Buddies that are living items: a totem, a book, a sword, an eye of ender and a chest, and a little cloud. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Wonders {
    private Wonders() {
    }

    /** Called by {@link Spirits#list}. */
    static void list() {
        Wardrobe.buddy("totem", "Little totem", Wonders::totem).style("Gold", 0xF2C53A, 0x2ED06A).style("Diamond", 0x4FDDD4, 0x2A5CE8).style("Netherite", 0x51464C, 0xFF8A2A).style("Frog", 0x4ADE80, 0xFFD23E)
                .style("Emerald", 0x2CC46A, 0xFFE27A).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.buddy("book", "Magic book", Wonders::book).style("Enchanting", 0x7A2E3A, 0xC8A0FF).style("Fire", 0x3A1A18, 0xFF8A2A).style("Ice", 0x4C93DB, 0xE6F6FF).style("Void", 0x241848, 0xE68CFF)
                .style("Frog", 0x2FB765, 0xF6FFF2).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.buddy("sword", "Living sword", Wonders::sword).style("Diamond", 0x4FE3D8, 0x1A6E74).style("Netherite", 0x574C52, 0xB07CFF).style("Gold", 0xFFD84A, 0xA8741A).style("Iron", 0xE2E6EC, 0x7A808C)
                .style("Copper", 0xE08A5A, 0x8A4A2E).style("Stone", 0x9A9AA0, 0x55555A).style("Wood", 0xA67C48, 0x5A4024).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.buddy("eye", "Eye of ender", Wonders::eye).style("Ender", 0x2F9A7A, 0xC45CFF).style("Blaze", 0xF2B632, 0xFF8A2A).style("Sculk", 0x123846, 0x2AD8D8).style("Ice", 0xC4E6FF, 0x4C8CE8).style("Frog", 0x4ADE80, 0xFFD23E).fresh();
        Wardrobe.buddy("chest", "Mimic chest", Wonders::chest).style("Oak", 0xA87434, 0x5A3A18).style("Ender chest", 0x1E3A3C, 0x5CF0A8).style("Copper", 0xE08A5A, 0x9A5434).style("Gold", 0xFFD65C, 0xB87F1E).style("Gift", 0xD8343C, 0xFFE27A).fresh();
        Wardrobe.buddy("cloud", "Little cloud", Wonders::cloud).style("Sun", 0xFFFFFF, 0xFFD23E).style("Rain", 0x9DB0C6, 0x4C9CF0).style("Thunder", 0x4A5266, 0xFFF08A).style("Snow", 0xF2F8FF, 0xBFE0FF).style("Rainbow", 0xFF6A6A, 0x6AA8FF)
                .style("Night", 0x3A4678, 0xFFF3C0).style("Cherry", 0xFFC4DC, 0xFF8FB8).fresh();
    }

    // ---------- the totem ----------

    /** Colors of a totem: gold, light, dark, its eyes, and the sparks when it saves somebody. */
    private static final int[][] TOTEMS = {{0xF2C53A, 0xFFEC96, 0xB8801E, 0x1FB45A, 0xC8F55A}, {0x4FDDD4, 0xC4FFF8, 0x1F8F98, 0x2A5CE8, 0xB4FFF6}, {0x51464C, 0x7E7078, 0x2C2529, 0xFF8A2A, 0xFFB45A}, {0x4ADE80, 0xA8FFC4, 0x23854A, 0xFFC22E, 0x9CFFBE},
            {0x2CC46A, 0x9CF5BE, 0x11763E, 0xFFE27A, 0xD6FFE4}};
    private static final String[] IRIS = {"aaB", "aaa", "aaa"}, JEWEL = {".a.", "aBa", ".a."};

    static void totem(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < TOTEMS.length ? TOTEMS[style] : new int[]{m.color, mix(m.color, 0xFFFFFF, 0.6f), mix(m.color, 0, 0.35f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.4f)};
        int main = Bricks.feel(c[0], m), light = Bricks.feel(c[1], m), dark = Bricks.feel(c[2], m);
        float jump = Feel.jump(m);
        Bricks.start(b, t, m).move(0, 0.8f + 0.7f * wave(t, 0.6f), 0).skin(METAL);
        Bricks.tower(b, 0, new float[]{3, 1, 3, 4.6f, 1.8f, 3.6f, 6, 2.2f, 4.4f, 7, 3, 5}, dark, dark, main, main);
        b.skin(SMOOTH).pixels(JEWEL, -1.5f, 4, 2.56f, 1, 0, c[3], mix(c[3], 0xFFFFFF, 0.6f));
        // small wings that beat, three feathers on each side
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 3.3f, 6.6f, -0.6f).turnZ(k * (12 + 26 * wave(t, 1.7f) + 30 * jump)).turnY(k * 14).skin(METAL);
            b.cube(k * 2.2f, 0.6f, 0, 4.4f, 2.2f, 1.4f, main).cube(k * 5.6f, 1.3f, 0, 2.8f, 2, 1.2f, light).cube(k * 7.7f, 2, 0, 1.6f, 1.6f, 1, light);
            if (!b.rough) b.cube(k * 2.6f, -1, 0, 3.2f, 1.2f, 1, dark).cube(k * 5, -0.4f, 0, 2, 1.4f, 0.9f, main);
            b.pop();
        }
        b.push().move(0, 8, 0).turnY(10 * wave(t, 0.14f)).skin(METAL);
        Bricks.tower(b, 0, new float[]{8, 0.8f, 5.6f, 10, 5.4f, 7, 9, 1, 6.2f, 5, 0.9f, 4}, dark, main, light, main);
        // the brow, and the big nose every villager has
        b.on(0, 5.2f, 3.4f, 9, 1, 0.8f, dark).on(0, 1.4f, 3.9f, 2, 3.4f, 1.5f, light);
        b.skin(SMOOTH);
        Feel.eyes(b, t, m, 2.9f, 3.6f, 3.52f, 0.8f, 40, 0x2E1C08, IRIS, c[3], mix(c[3], 0xFFFFFF, 0.8f));
        Feel.mouth(b, t, m, 0.9f, 3.52f, 0.6f, 0x4A2C0C);
        if (style == 3) for (int k = -1; k <= 1; k += 2) b.skin(METAL).on(k * 3.2f, 6.6f, 0.8f, 3.2f, 2.6f, 3.2f, main).skin(SMOOTH).cube(k * 3.2f, 8, 2.44f, 2, 1.8f, 0.1f, 0xF6FFF2).cube(k * 3.1f, 7.9f, 2.52f, 1, 1.2f, 0.1f, 0x0D2017);
        m.wearHat(b, t, style == 3 ? 9 : 7.4f, 0, 8.6f);
        b.pop().pop();
        // green and yellow sparks like in the moment it saves you
        Bricks.sparks(b, t * (1 + Feel.of(m, Motion.HAPPY)), m.mood == Motion.HAPPY ? 18 : 6, 4.5f, 2, 8, 0.55f, 400, c[4], c[3], 0xFFF08A);
        Bricks.halo(b, 5, 15, c[4], 0.4f);
        b.skin(GRAIN);
        Feel.show(b, t, m, 8.8f);
    }

    // ---------- the book ----------

    /** Colors of a book: the cover, its corners, the pages, the writing, and the runes. */
    private static final int[][] BOOKS = {{0x8A3240, 0xF2C53A, 0xF6EBD0, 0xB09A78, 0xC8A0FF}, {0x3A1A18, 0xFF7A1E, 0xFFDFA8, 0xD07A3A, 0xFF9A3C}, {0x3F86D0, 0xE6F6FF, 0xEDF8FF, 0x9CC4E6, 0xD8F2FF}, {0x241848, 0xA04CFF, 0x4A3590, 0x9C7CF0, 0xF0B8FF},
            {0x2FB765, 0xF6FFF2, 0xF4F7DC, 0x8CBF8A, 0x8CFFB0}};
    private static final String[] WRITING = {"aaaaa", ".....", "aaaa.", ".....", "aaa.."}, SEAL = {"..a..", ".aba.", "abbba", ".aba.", "..a.."};
    private static final String[][] RUNES = {{"aaa", "a.a", "..a"}, {"a.a", "a..", "aaa"}, {".a.", "aaa", "a.."}, {"a..", "aa.", "a.a"}};

    static void book(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < BOOKS.length ? BOOKS[style] : new int[]{mix(m.color, 0, 0.2f), mix(m.color, 0xFFFFFF, 0.6f), 0xF6EBD0, 0xB09A78, m.color};
        int cover = Bricks.feel(c[0], m), page = Bricks.feel(c[2], m);
        // it closes a little to sleep and to hide, and snaps when it is angry
        float open = 20 + 5 * wave(t, 0.3f) + 16 * Feel.of(m, Motion.ASLEEP) + 24 * Feel.of(m, Motion.SCARED) + 26 * Feel.of(m, Motion.ANGRY) * hill(fract(t * 1.6f)) - 14 * Feel.jump(m);
        Bricks.start(b, t, m).move(0, 1.4f + 0.7f * wave(t, 0.4f), -2).turnX(-7);
        b.skin(FUR).on(0, 0, -0.2f, 1.8f, 12, 1, mix(cover, 0, 0.25f));
        for (int k = -1; k <= 1; k += 2) {
            b.push().turnY(-k * open);
            b.skin(FUR).cube(k * 4.8f, 6, 0, 9, 12, 0.8f, cover);
            b.skin(SMOOTH).cube(k * 4.3f, 6, 1.1f, 8, 10.6f, 1.6f, page).cube(k * 4.3f, 6, 1.1f, 8.2f, 10.2f, 1, mix(page, 0, 0.12f));
            for (int e = 0; e < 2 && !b.rough; e++) b.cube(k * 8.4f, e == 0 ? 0.8f : 11.2f, 0, 2, 1.8f, 1.1f, c[1]);
            // the seal on the cover, for everybody who comes from behind
            b.push().turnY(180).pixels(SEAL, -k * 4.8f - 2.5f, 3.6f, 0.45f, 1, 0, c[1], c[4]).pop();
            b.pixels(WRITING, k * 4.4f - 2.5f, 1.2f, 1.93f, 1, 0, c[3]);
            b.push().move(k * 3.9f, 8, 1.9f);
            Feel.eye(b.bright(style == 3), t, m, k, 0.85f, 41, style == 3 ? 0xF0B8FF : 0x2A1C14, BEAD, style == 3 ? 0xF0B8FF : 0x2A1C14, 0xFFFFFF);
            b.bright(false).pop().pop();
        }
        Feel.mouth(b, t, m, 5.6f, 1.9f, 0.8f, style == 3 ? 0xF0B8FF : 0x5A3A2A);
        // now and then a page turns over
        float p = part(fract(t / 4.4f), 0, 0.24f);
        if (p > 0 && p < 1) b.push().move(0, 0, 0.6f).turnY(-lerp(open, 180 - open, smooth(p))).skin(SMOOTH).cube(4.1f, 6, 1.2f * hill(p), 7.6f, 10, 0.16f, mix(page, 0xFFFFFF, 0.3f)).pop();
        b.push().move(0, 0.4f, 0.4f).turnX(-8 - 20 * m.swayZ).turnZ(7 * wave(t, 0.5f)).skin(FUR).on(0, -3.4f, 0, 1.4f, 3.6f, 0.4f, m.color).on(0, -4.2f, 0, 0.8f, 0.9f, 0.4f, m.color).pop();
        if (style == 4) for (int k = -1; k <= 1; k += 2) b.push().move(k * 4, 11.6f, 1.4f).skin(GRAIN).on(0, 0, 0, 3.6f, 3, 3, 0x4ADE80).skin(SMOOTH).cube(0, 1.6f, 1.54f, 2.4f, 2, 0.1f, 0xF6FFF2).cube(-0.1f, 1.5f, 1.62f, 1.2f, 1.4f, 0.1f, 0x0D2017).pop();
        m.wearHat(b, t, style == 4 ? 14.6f : 12, 1, 9);
        // runes rise over the book, next to a hat if there is one
        b.bright(true).skin(SMOOTH);
        if (!b.rough) for (int i = 0; i < 6; i++) {
            float q = fract(t * 0.34f + i / 6f), old = b.fade(hill(q) * 2.4f);
            b.push().move((i % 2 == 0 ? 1 : -1) * ((m.hat == null ? 1.6f : 6) + 1.7f * (i / 2) + 2 * q) + 0.5f * wave(t + i, 0.3f), (style == 4 ? 14 : 11.5f) + 6 * q, 0.6f + 2 * q).turnY(30 * wave(t + i, 0.23f)).size(0.8f + 0.3f * rnd(i));
            for (int k = 0; k < 2; k++) b.turnY(180).pixels(RUNES[i % 4], -1.5f, -1.5f, 0.02f, 1, 0, i % 3 == 0 ? mix(c[4], 0xFFFFFF, 0.5f) : c[4]);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).pop();
        if (style == 1) Bricks.sparks(b, t, 6, 3, 3, 7, 0.6f, 410, 0xFFD23C, 0xFF8A1E, 0xE0340F);
        if (style == 2) Props.snow(b, t, 5, 4.4f, 9, 9, 0xFFFFFF, 91);
        // behind the cover, or it would shine through the pages
        b.push().move(0, 0, -1.8f);
        Bricks.halo(b, 4.5f, 15, c[4], 0.45f);
        b.pop();
        b.skin(GRAIN);
        Feel.show(b, t, m, 7.6f);
    }

    private static final String[] BEAD = {"aaB", "aaa", "aaa", "aaa"};

    // ---------- the sword ----------

    /** Colors of a sword: the edge, the blade, the light on it, and the guard. */
    private static final int[][] SWORDS = {{0x1A6E74, 0x4FE3D8, 0xD0FFFA, 0x2AA8A4}, {0x2A2327, 0x5E5258, 0x9A8A90, 0x41373C}, {0xA8741A, 0xFFD84A, 0xFFF8C0, 0xE0A32A}, {0x7A808C, 0xE2E6EC, 0xFFFFFF, 0xA4AAB6}, {0x8A4A2E, 0xE08A5A, 0xFFCBA8, 0xB8653C},
            {0x55555A, 0x9A9AA0, 0xC8C8CE, 0x717178}, {0x5A4024, 0xA67C48, 0xD0A870, 0x7A5630}};
    private static final String[] BLADE = {"...a...", "..aaa..", ".aaaaa.", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", "aaaaaaa", ".aaaaa."},
            BLADE_IN = {".......", "...a...", "..aaa..", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", ".aaaaa.", "......."},
            GLOSS = {".......", "...a...", "..a....", ".a.....", ".a.....", ".a.....", ".a.....", ".......", ".......", ".a.....", ".a.....", ".......", "......."};

    static void sword(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < SWORDS.length ? SWORDS[style] : new int[]{mix(m.color, 0, 0.5f), m.color, mix(m.color, 0xFFFFFF, 0.8f), mix(m.color, 0, 0.25f)};
        int edge = Bricks.feel(c[0], m), blade = Bricks.feel(c[1], m);
        // it swings for joy, and strikes when it is angry
        float joy = Feel.of(m, Motion.HAPPY) * wave(m.moodFor, 1.25f), strike = Feel.of(m, Motion.ANGRY) * hill(part(fract(m.moodFor * 1.3f), 0.2f, 0.75f));
        Bricks.start(b, t, m).move(0, 1 + 0.8f * wave(t, 0.45f), 0).turnZ(-9 + 5 * wave(t, 0.28f) + 38 * joy).turnX(58 * strike);
        b.skin(METAL).on(0, 0, 0, 3, 1.8f, 3, c[3]).skin(WOOD).on(0, 1.8f, 0, 2, 3.4f, 2, 0x7A5230);
        if (!b.rough) b.on(0, 2.4f, 0, 2.2f, 0.7f, 2.2f, 0x4E3218).on(0, 3.9f, 0, 2.2f, 0.7f, 2.2f, 0x4E3218);
        b.skin(METAL).on(0, 5, 0, 11, 2, 3, c[3]);
        for (int k = -1; k <= 1; k += 2) b.on(k * 5.6f, 4.5f, 0, 2, 3.4f, 3.4f, mix(c[3], c[2], 0.35f));
        if (!b.rough) b.skin(SMOOTH).bright(true).cube(0, 6, 1.56f, 1.6f, 1.6f, 0.2f, style == 1 ? 0xB07CFF : style == 0 || style == 3 ? 0xFF4A5E : c[2]).bright(false);
        b.skin(SMOOTH);
        Bricks.layers(b, BLADE, BLADE_IN, 0, 7, 1.8f, 2.8f, new int[]{edge}, blade);
        for (int k = 0; k < 2 && !b.rough; k++) b.turnY(180).pixels(GLOSS, -3.5f, 7, 1.44f, 1, 0, c[2]);
        // the shimmer of an enchantment runs up the blade
        if (style < 2 && !b.rough) {
            float p = fract(t * 0.35f);
            b.bright(true).cube(0, 8.6f + 9 * p, 0, 5.1f, 1.6f, 2.9f, alpha(0xC48CFF, 0.55f * hill(p))).cube(0, 8.6f + 9 * fract(p + 0.3f), 0, 5.1f, 0.7f, 2.9f, alpha(0xC48CFF, 0.4f * hill(fract(p + 0.3f)))).bright(false);
        }
        Bricks.face(b, t, m, 1.5f, 11.4f, 1.42f, 0.62f, 42, style == 1 ? new int[]{0xE0C4FF, 0xFFFFFF, 0xC49CFF, 0} : new int[]{mix(c[0], 0, 0.75f), 0xFFFFFF, mix(c[0], 0, 0.6f), 0xFF9CB4});
        m.wearHat(b, t, 19.4f, 0, 6);
        b.skin(GRAIN).pop();
        if (!b.rough) for (int i = 0; i < 3; i++) Props.glint(b, 3 * sin(i * 120 + 30), 4 + 2.4f * i, 1.6f, 1.8f, t, i + 260, c[2]);
        Bricks.halo(b, 6, 15, style == 1 ? 0xA04CFF : c[1], 0.35f);
        Feel.show(b, t, m, 10);
    }

    // ---------- the eye ----------

    /** Colors of an eye: its body, lighter, the iris, the pupil, the lids, and the smoke. */
    private static final int[][] EYES = {{0x1F7A62, 0x2F9A7A, 0x9CF5BE, 0x0A2620, 0x155446, 0xC45CFF}, {0xD08A1E, 0xF2B632, 0xFFEE9C, 0x5A2408, 0xA8601A, 0xFF8A2A}, {0x0E2E3A, 0x164656, 0x2AD8D8, 0x03141A, 0x0A2028, 0x5CF2EE},
            {0x9CD2FA, 0xC8E8FF, 0x4C8CE8, 0x0E1C4A, 0x74B4EE, 0xFFFFFF}, {0x2FB765, 0x4ADE80, 0xFFD23E, 0x14240E, 0x23854A, 0x9CFFBE}};
    private static final String[] LENS = {".aaaaaa.", "aabbbbaa", "abbbbbba", "abbbbbba", "abbbbbba", "aabbbbaa", ".aaaaaa."}, SLIT = {".a.", "aaa", "aaa", "aaa", "aaa", ".a."};

    static void eye(Brush b, float t, Motion m) {
        int[] c = EYES[Math.floorMod(m.style, EYES.length)];
        int lid = Bricks.feel(c[4], m);
        Bricks.start(b, t, m).move(0, 8 + 0.9f * wave(t, 0.4f), 0).turnZ(4 * wave(t, 0.23f));
        Bricks.ball(b, m, c[0], c[0], c[0], c[1], c[1], c[1], c[1]);
        // three short tails
        for (int i = b.rough ? 0 : -1; i <= (b.rough ? 0 : 1); i++) {
            b.push().move(i * 2.4f, i == 0 ? 1 : -1.4f, -5.6f).turnX(66).turnZ(i * 14);
            Bricks.arm(b, t, 3, 2, 1.8f, 0.8f, -6, 10, i + 7, c[0], c[4], c[4]);
            b.pop();
        }
        float close = Feel.of(m, Motion.ASLEEP), wide = Feel.of(m, Motion.SCARED), glad = Feel.of(m, Motion.HAPPY), cross = Feel.of(m, Motion.ANGRY);
        // it looks around, but not when it is busy with its feelings
        int step = (int) (t / 1.9f);
        float k = smooth(part(fract(t / 1.9f), 0, 0.12f)), calm = m.mood == Motion.CALM ? 1 : 0;
        float x = calm * 1.7f * lerp(rnd(step, -1, 1), rnd(step + 1, -1, 1), k) + 0.3f * wide * wave(t, 7), y = calm * 0.8f * lerp(rnd(step + 50, -1, 1), rnd(step + 51, -1, 1), k);
        b.skin(SMOOTH).bright(true).pixels(LENS, -4, -3.5f, 6.06f, 1, 0, mix(c[2], c[0], 0.45f), Bricks.feel(c[2], m));
        float s = 1 - 0.5f * wide;
        b.push().move(x, y, 6.12f).size(s, s, 1).pixels(SLIT, -1.35f, -2.7f, 0, 0.9f, 0, c[3]).pop();
        b.pixels(DOT, x - 0.45f * s, y + 0.9f * s, 6.18f, 0.9f * s, 0, 0xFFFFFF).bright(false);
        // the lids: they blink, sleep, smile from below, or look grim
        boolean blink = Feel.shut(m, t, 43);
        float up = close > 0 || blink ? 4.4f * Math.max(close, blink ? 1 : 0) : 1.5f * (1 - wide) + 1.4f * cross, low = 0.7f * (1 - wide) + 2.6f * glad + 2.8f * close;
        b.skin(GRAIN);
        if (up > 0.1f) b.box(-4.6f, 4 - up, 3.6f, 9.2f, up + 0.3f, 3.1f, lid);
        if (low > 0.1f) b.box(-4.5f, -4.2f, 3.6f, 9, low + 0.4f, 3, mix(lid, c[0], 0.5f));
        if (cross > 0) for (int i = -1; i <= 1; i += 2) b.push().move(i * 2.8f, 3, 6.6f).turnZ(i * 24 * cross).cube(0, 0, 0, 6, 1.8f, 1.4f, mix(lid, 0, 0.4f)).pop();
        if (close > 0) b.skin(SMOOTH).cube(0, -0.9f, 6.75f, 8 * close, 0.7f, 0.1f, mix(lid, 0, 0.5f));
        m.wearHat(b, t, 6, 0, 9);
        b.pop();
        Bricks.sparks(b, t, 9, 4.4f, 1.6f, 7, 0.7f, 420, c[5], mix(c[5], 0, 0.35f), mix(c[5], 0xFFFFFF, 0.4f));
        Bricks.halo(b, 4, 15, c[5], 0.5f);
        b.skin(GRAIN);
        Feel.show(b, t, m, 7.6f);
    }

    private static final String[] DOT = {"a"};

    // ---------- the chest ----------

    /** Colors of a chest: the wood, its frame, the lock, the dark inside, the tongue, and the eyes. */
    private static final int[][] CHESTS = {{0xB07C3A, 0x5A3A18, 0xD4D8DE, 0x24140A, 0xE8506A, 0x1B1008}, {0x24484A, 0x10242A, 0x5CF0A8, 0x07060C, 0xA04CFF, 0x7CF6B8}, {0xE08A5A, 0x9A5434, 0x5FB89C, 0x2A120A, 0xE8506A, 0x2A120A}, {0xFFD65C, 0xB87F1E, 0xFFF6C8, 0x3A2408, 0xE8506A, 0x3A2408},
            {0xD8343C, 0xA01E2C, 0xFFE27A, 0x2A0A10, 0xFF7A9C, 0x2A0A10}};
    private static final int GIFT = 4;
    private static final String[] FRAME = {"aaaaaaaaaaaaaa", "a............a", "a............a", "a............a", "a............a", "a............a", "a............a", "aaaaaaaaaaaaaa"}, LID = {"aaaaaaaaaaaaaa", "a............a", "a............a", "a............a", "aaaaaaaaaaaaaa"};

    static void chest(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, CHESTS.length);
        int[] c = CHESTS[style];
        int wood = Bricks.feel(c[0], m), frame = Bricks.feel(c[1], m);
        // it breathes through its mouth, and bites now and then
        float bite = hill(part(fract(t / 5.3f), 0.72f, 0.8f)) + hill(part(fract(t / 5.3f), 0.8f, 0.88f));
        float open = m.mood == Motion.ASLEEP ? 3 + 2 * wave(t, 0.2f) : m.mood == Motion.SCARED ? 5 + 2 * wave(t, 9) : m.mood == Motion.ANGRY ? 34 * hill(fract(m.moodFor * 1.9f)) + 4 : m.mood == Motion.HAPPY ? 20 + 14 * Feel.jump(m) : 13 + 3 * wave(t, 0.4f) + 16 * bite;
        Bricks.start(b, t, m).skin(style == GIFT ? FUR : style < 2 ? WOOD : METAL).on(0, 0, 0, 14, 8, 14, wood);
        b.skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            if (style == GIFT) b.cube(0, 4, 7.05f, 2.6f, 8, 0.1f, c[2]);
            else b.pixels(FRAME, -7, 0, 7.04f, 1, 0, frame);
            b.pop();
        }
        b.on(0, 8.02f, 0, 12, 0.05f, 12, c[3]);
        for (int i = 0; i < 5; i += b.rough ? 2 : 1) tooth(b, -5 + i * 2.5f, 8, 6.2f, 1.3f, false);
        // the tongue hangs out in front
        b.push().move(1.4f, 8.2f, 1).turnX(3).skin(GRAIN).box(-2, 0, 0, 4, 0.9f, 6.4f, c[4]).move(0, 0.9f, 6.2f);
        for (int i = 0; i < 2; i++) b.turnX(58 + 8 * wave(t - i * 0.2f, 0.6f) - 30 * Feel.jump(m)).box(-2 + i * 0.3f, -0.9f, 0, 4 - i * 0.6f, 0.9f, 2.6f, mix(c[4], 0xFFFFFF, 0.12f * i)).move(0, 0, 2.4f);
        b.pop();
        b.push().move(0, 8.1f, -7).turnX(-open).move(0, 0, 7);
        b.skin(style == GIFT ? FUR : style < 2 ? WOOD : METAL).on(0, 0, 0, style == GIFT ? 14.8f : 14, 5, style == GIFT ? 14.8f : 14, style == GIFT ? mix(wood, 0xFFFFFF, 0.08f) : wood);
        b.skin(SMOOTH).on(0, -0.04f, 0, 12, 0.05f, 12, c[3]);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            if (style == GIFT) b.cube(0, 2.5f, 7.45f, 2.6f, 5, 0.1f, c[2]);
            else b.pixels(LID, -7, 0, 7.04f, 1, 0, frame);
            b.pop();
        }
        for (int i = 0; i < 6; i += b.rough ? 3 : 1) tooth(b, -6 + i * 2.4f, 0, 6.2f, i == 1 || i == 4 ? 2 : 1.3f, true);
        if (style == GIFT) {
            b.on(0, 5.01f, 0, 2.6f, 0.1f, 14.8f, c[2]).on(0, 5.02f, 0, 14.8f, 0.1f, 2.6f, c[2]);
            if (m.hat == null) for (int k = -1; k <= 1; k += 2) b.push().move(0, 5, 0).turnZ(-k * 28).skin(FUR).box(k > 0 ? 0.4f : -4.8f, 0, -1.2f, 4.4f, 2.8f, 2.4f, 0xFFD23E).box(k > 0 ? 1.2f : -4, 0.8f, -1.3f, 2.4f, 1.2f, 2.6f, 0xB87F1E).pop();
        } else b.skin(METAL).cube(0, 0.6f, 7.5f, 2, 3.6f, 1, c[2]);
        float front = style == GIFT ? 7.5f : 7.05f;
        Bricks.eyes(b.bright(style == 1), t, m, 3.6f, 2.6f, front, 0.85f, 44, new int[]{c[5], 0xFFFFFF});
        b.bright(false);
        Bricks.cheeks(b, m, 5.6f, 0.9f, front, 0.8f, style == 1 ? 0 : 0xFF9CB4);
        m.wearHat(b, t, 5, 0, 11);
        b.pop().skin(GRAIN).pop();
        if (style == 1) Bricks.sparks(b, t, 8, 4.6f, 1, 8, 0.6f, 430, 0xC45CFF, 0x7A2AC0, 0xF0B8FF);
        Feel.show(b, t, m, 7.8f);
    }

    /** One tooth of the chest. down: it hangs from the lid. */
    private static void tooth(Brush b, float x, float y, float z, float h, boolean down) {
        b.skin(SMOOTH).on(x, down ? y - h * 0.6f : y, z, 1.4f, h * 0.6f, 1.2f, 0xFFFBEE);
        if (!b.rough) b.on(x, down ? y - h : y + h * 0.6f, z, 0.7f, h * 0.4f, 0.8f, 0xF2E8D0);
    }

    // ---------- the cloud ----------

    /** Colors of a cloud: its top, the middle, and the side below. */
    private static final int[][] CLOUDS = {{0xFFFFFF, 0xF6FAFE, 0xCFDEEC}, {0xC6D2E0, 0xA4B4C8, 0x7E90A8}, {0x646C82, 0x4A5266, 0x363C4E}, {0xFFFFFF, 0xEEF5FC, 0xBFD8EE}, {0xFFFFFF, 0xF8F6FF, 0xD8D0F0}, {0x54629C, 0x3F4C82, 0x2C3564}, {0xFFE3EE, 0xFFC4DC, 0xF59CC0}};
    private static final int SUN = 0, RAIN = 1, THUNDER = 2, SNOW = 3, BOW = 4, NIGHT = 5, CHERRY = 6;
    private static final String[] ARCS = {"......aaaaaaa......", "....aabbbbbbbaa....", "...abbcccccccbba...", "..abccdddddddccba..", ".abcddeeeeeeeddcba.", ".abcde.......edcba.", "abcde.........edcba", "abcde.........edcba", "abcde.........edcba"},
            ZAP = {"..aa", ".aa.", "aaaa", "..a.", ".a..", "a..."}, CRESCENT = {"..aaa.", ".aa...", "aa....", "aa....", "aa...a", ".aaaa.", "..aa.."};

    static void cloud(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, CLOUDS.length);
        int top = Bricks.feel(CLOUDS[style][0], m), mid = Bricks.feel(CLOUDS[style][1], m), low = Bricks.feel(CLOUDS[style][2], m);
        float flash = style == THUNDER ? hill(part(fract(t / 3.1f), 0, 0.06f)) + hill(part(fract(t / 3.1f), 0.09f, 0.16f)) : 0;
        Bricks.start(b, t, m).move(0, 5 + 0.7f * wave(t, 0.3f), 0);
        weather(b, t, style, flash);
        top = mix(top, 0xFFFFFF, flash);
        mid = mix(mid, 0xFFFFFF, flash);
        b.skin(SMOOTH).on(0, 0, 0, 13, 1.2f, 8, low).on(0, 1.2f, 0, 15, 4.4f, 9.4f, mid).on(0, 5.6f, 0, 13, 0.8f, 8, top);
        // the humps breathe, each in its own time
        float[] humps = {-3, 5.8f, -0.6f, 6.6f, 3.4f, 6.4f, 3.4f, 5.8f, 0.2f, 5.4f, 1.9f, 5.4f, -8, 1.8f, 0, 3, 3, 6, 8, 1.6f, -0.4f, 3, 3.4f, 6.4f, -3.4f, 1.6f, -5, 6, 3.4f, 2, 3.8f, 1.8f, -5, 5, 3, 1.8f};
        for (int i = 0; i < (b.rough ? 4 : 6); i++) {
            float w = 0.3f * wave(t + i * 0.7f, 0.22f);
            int o = i * 6;
            b.on(humps[o], humps[o + 1], humps[o + 2], humps[o + 3] + w, humps[o + 4] + w, humps[o + 5] + w, i < 2 ? top : mid);
        }
        int[] look = style == THUNDER || style == NIGHT ? new int[]{0xFFF08A, 0xFFFFFF, 0xFFE27A, 0} : style == RAIN ? new int[]{0x24344E, 0xFFFFFF, 0x34486A, 0xE8A8C0} : Bricks.FACE;
        Bricks.face(b.bright(style == THUNDER || style == NIGHT), t, m, 2.9f, 4, 4.7f, 45, look);
        b.bright(false);
        m.wearHat(b, t, 9, 0, 9);
        b.skin(GRAIN).pop();
        if (style == SNOW) Props.snow(b, t, 9, 3.4f, 3, 7, 0xFFFFFF, 95);
        if (style == CHERRY) Props.petals(b, t, 7, 3.6f, 3.4f, 7, 440);
        if (style == SUN || style == NIGHT) Bricks.halo(b, 6, 15, style == SUN ? 0xFFD23E : 0x8C9CFF, 0.45f);
        Feel.show(b, t, m, 7.6f);
    }

    /** What a cloud brings along: the sun, rain, lightning, a rainbow, or the moon. */
    private static void weather(Brush b, float t, int style, float flash) {
        b.bright(true).skin(SMOOTH);
        switch (style) {
            case SUN -> {
                b.push().move(5.4f, 7.6f, -3.4f).turnZ(t * 22).cube(0, 0, 0, 8, 8, 2.6f, 0xFFD23E).cube(0, 0, 0, 5.6f, 5.6f, 3, 0xFFF08A);
                for (int i = 0; i < 8; i += b.rough ? 2 : 1) b.push().turnZ(i * 45).cube(0, (i % 2 == 0 ? 6 : 7) + 0.4f * wave(t + i * 0.2f, 0.8f), 0, 1.6f, 2.2f, 1.6f, i % 2 == 0 ? 0xFFB62E : 0xFFD23E).pop();
                b.pop();
            }
            case RAIN -> {
                for (int i = 0; i < (b.rough ? 5 : 11); i++) {
                    float p = fract(t * 1.3f + rnd(i)), x = -6 + i * 1.2f, z = rnd(i + 9, -3.4f, 3.4f);
                    b.cube(x, -7.5f * p, z, 0.7f, 2, 0.7f, i % 3 == 0 ? 0xBFE6FF : 0x4C9CF0);
                }
            }
            case THUNDER -> {
                for (int k = -1; k <= 1; k += 2) {
                    float old = b.fade(k > 0 ? 0.35f + flash : 0.35f + hill(part(fract(t / 3.1f + 0.5f), 0, 0.1f)));
                    b.push().move(k * 3.6f, -5.4f, k).pixels(ZAP, -2, 0, -0.5f, 1, 1, 0xFFF08A).pop();
                    b.unfade(old);
                }
            }
            case BOW -> {
                for (int k = 0; k < 2; k++) b.turnY(180).pixels(ARCS, -9.5f, 3.4f, k == 0 ? 2.5f : -2.4f, 1, 0, 0xFF5A5A, 0xFFB03C, 0xFFE85A, 0x5AD86A, 0x5A9CFF);
            }
            case NIGHT -> {
                b.push().move(-6, 6.4f, -3).turnZ(8 * wave(t, 0.2f)).pixels(CRESCENT, -3, 0, -0.8f, 1, 1.6f, 0xFFF3C0).pop();
                for (int i = 0; i < 5; i++) Props.glint(b, -4 + i * 3.4f, 9 + 3 * rnd(i + 2), -2, 3.4f, t, i + 270, 0xFFF8D8);
            }
            default -> {
            }
        }
        b.bright(false);
    }
}
