package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** More of what happens where somebody was beaten, see {@link Kills}: the list of all of them, and the ones with a party. */
final class Finishers {
    private Finishers() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.kill("firework", "Frog firework", 3, Finishers::firework).moment(0.42f, 84)
                .style("Frog", 0x3BE87A, 0xFFFFFF).style("Creeper", 0x4FD24C, 0x0F2A14).style("Heart", 0xFF5C7A, 0xE0304C).style("Star", 0xFFD23C, 0xFF9A2E).style("Skull", 0xF2F0E6, 0x2A2A38)
                .style("Diamond", 0x5CE8F0, 0x2BB4D8).style("Pumpkin", 0xF08A24, 0x4AAE3C).style("Theme", 0x4ADE80);
        Wardrobe.kill("jackpot", "Jackpot", 3, Finishers::jackpot).moment(0.42f, 34)
                .style("Gold", 0xFFC93A, 0xFFE9A8).style("Emerald", 0x3BE87A, 0x178F3C).style("Diamond", 0x6FE8F5, 0x2BB4D8).style("Casino", 0xC81E2C, 0xFFC93A).style("Theme", 0x4ADE80);
        Wardrobe.kill("frogs", "Frog rain", 3.3f, Finishers::frogs).moment(0.52f)
                .style("Colorful", 0x4ADE80, 0xFF7FA6).style("Green", 0x4ADE80, 0x1FA55A).style("Vanilla", 0xC8754A, 0x6E9A48).style("Gold", 0xFFC93A, 0xC98A1E).style("Axolotls", 0xFFB3D0, 0xE0669A)
                .style("Slimes", 0x7BD35A, 0x4E9A36).style("Theme", 0x4ADE80);
        Wardrobe.kill("confetti", "Confetti", 2.8f, Finishers::confetti).moment(0.3f, 34)
                .style("Party", 0xFF4D6D, 0x4AA8FF).style("Gold", 0xFFC93A, 0xFFF1BE).style("Pink", 0xFF7FB2, 0xFFD6E6).style("Frost", 0x7FD8FF, 0xFFFFFF).style("Autumn", 0xE8772A, 0xA83A1C).style("Theme", 0x4ADE80);
        Wardrobe.kill("shark", "Shark attack", 3, Hunters::shark).moment(0.46f)
                .style("Blue", 0x4F86BE, 0x3A8FD6).style("Great white", 0x76838E, 0xF6F8F8).style("Hammerhead", 0x8A8F6E, 0x37A28E).style("Gold", 0xF4BC36, 0x2CBCB8).style("Void", 0x241833, 0xA45CFF).style("Magma", 0x40272A, 0xFF8F2E);
        Wardrobe.kill("reaper", "Reaper", 3.2f, Hunters::reaper).moment(0.32f)
                .style("Black", 0x1B1824, 0x7DF5C8).style("White", 0xE4E0EC, 0xE0B24A).style("Blood", 0x5C1019, 0xFF4540).style("Frost", 0x2C5A88, 0x9BF2FF).style("Pumpkin", 0x2A1C17, 0xE8842A).style("Theme", 0x1B1824, 0x4ADE80);
        Wardrobe.kill("kraken", "Kraken", 3.1f, Hunters::kraken).moment(0.39f)
                .style("Purple", 0x5B2A86, 0xF3C4E8).style("Glow squid", 0x1F7F86, 0x7CFFE4).style("Magma", 0x3A1A1C, 0xFF9A1E).style("Ink", 0x20232E, 0xC7CEDD).style("Coral", 0xD9553F, 0x17618A).style("Theme", 0x4ADE80);
        Wardrobe.kill("tnt", "TNT", 3.3f, Hunters::tnt).moment(0.36f, 34)
                .style("TNT", 0xD23A2A, 0xECE6DA).style("End crystal", 0xFF8AF0, 0x3A3A40).style("Candy", 0xFF8FC2, 0x8FE8D8).style("Hazard", 0xF2C21E, 0x23231F).style("Theme", 0x4ADE80);
        Wardrobe.kill("glove", "Boxing glove", 2.2f, Hunters::glove).moment(0.33f, 30)
                .style("Red", 0xD9262F, 0xF4F0E8).style("Gold", 0xF6BE36, 0xFFE58A).style("Iron", 0xC9D0DA, 0x6B7486).style("Frog hand", 0x4ADE80, 0xA6F7BE).style("Theme", 0x4ADE80);
        Wardrobe.kill("dust", "Turned to dust", 2.8f, Finishers::dust).moment(0.36f)
                .style("Sand", 0xE6A15C, 0xFFE0B0).style("Ash", 0x8E9098, 0x4A4C54).style("Ender", 0x1C1624, 0xD27BFF).style("Sculk", 0x0E2A33, 0x3FE0D8).style("Redstone", 0xB01818, 0xFF6A50).style("Theme", 0x4ADE80);
        Wardrobe.kill("tree", "Cherry tree", 3.5f, Finishers::tree).moment(0.5f, 36)
                .style("Cherry", 0xF2A9C9, 0x4A2E33).style("Oak", 0x5FA338, 0x7A5C34).style("Autumn", 0xE0852A, 0xC4481E).style("Azalea", 0x6FA03E, 0xE07BD8).style("Warped", 0x1A9C92, 0xFFC27A).style("Festive", 0x2E5A3A, 0xFF4D4D);
        Wardrobe.kill("gg", "GG", 3.05f, Finishers::gg).moment(0.52f)
                .style("Gold GG", 0xFFC93A, 0xE8A21E).style("Diamond GG", 0x5CE8F0, 0x2BB4D8).style("Lamp GG", 0xFFD98A, 0x6A4426).style("Theme GG", 0x4ADE80).style("Emerald WP", 0x3BE87A, 0x178F3C)
                .style("Copper GF", 0xE07A50, 0x9A4A2E).style("Candy BYE", 0xFF8FC2, 0x8FE8D8).style("Stone RIP", 0x9A9CA2, 0x5E6068);
    }

    // ---------- firework ----------

    /** The pictures that fly apart in the sky, row by row from the top. */
    private static final String[][] SKY = {
            {".aaa......aaa.", "abbba....abbba", "dbccddddddbccd", "dbccddddddbccd", "dddddddddddddd", "dddddddddddddd", "deeddddddddeed", "dcddddddddddcd", "ddccccccccccdd", "gffffffffffffg", ".gffffffffffg.", "..gggggggggg.."},
            {"abbabaab", "babbabba", "bddabddb", "addbadda", "babddabb", "abddddba", "baddddab", "abdbadbb"},
            {"..aaa...aaa..", ".abbba.abbba.", "abccbbabbbbba", "abcbbbbbbbbba", "abbbbbbbbbbba", "abbbbbbbbbbba", ".abbbbbbbbba.", "..abbbbbbba..", "...abbbbba...", "....abbba....", ".....aba.....", "......a......"},
            {"......a......", ".....aba.....", ".....aba.....", "....abbba....", "aaaaabbbaaaaa", "abbbbbbbbbbba", ".abbbcbcbbba.", "..abbcbcbba..", "..abbbbbbba..", ".abbbbabbbba.", ".abbaa.aabba.", "abaa.....aaba", "aa.........aa"},
            {"..aaaaaaa..", ".aaaaaaaaa.", "aaaaaaaaaaa", "abbbaaabbba", "abcbaaabcba", "abbbaaabbba", "aaaaabaaaaa", ".aaaabaaaa.", "..aaaaaaa..", "..abababa..", "..abababa.."},
            {"..aaaaaaaaa..", ".abbcbbbcbba.", "abbcbbbbbcbba", "aaaaaaaaaaaaa", ".cbbcbbbcbbc.", "..cbbcbcbbc..", "...cbbcbbc...", "....cbcbc....", ".....cbc.....", "......c......"},
            {"......aa......", "..ccbbaabbcc..", ".cbbbbbbbbbbc.", "cbbdbbbbbbdbbc", "cbdddbbbbdddbc", "cbbbbbddbbbbbc", "cbbbbbbbbbbbbc", "cbddddddddddbc", "cbbddbddbddbbc", ".cbbbbbbbbbbc.", "..cccccccccc.."}};
    private static final int[][] SKY_COLORS = {{0x9CFFBE, 0xFFFFFF, 0x1C4A2C, 0x3BE87A, 0xFF8FA8, 0xD9FFE4, 0x1FA55A}, {0x8CF57C, 0x4FD24C, 0x2E9A34, 0x12341A}, {0xE0304C, 0xFF5C7A, 0xFFFFFF},
            {0xFF9A2E, 0xFFD23C, 0x7A3A10}, {0xF2F0E6, 0x343448, 0xFF4A3C}, {0xDDFFFF, 0x5CE8F0, 0x2BB4D8}, {0x4AAE3C, 0xF08A24, 0xB8560F, 0xFFE45A}};

    /** The ghost is tied to a rocket. In the sky it becomes a picture out of light. */
    static void firework(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, 8);
        int[] c = kind == 7 ? new int[]{mix(m.color, 0xFFFFFF, 0.5f), 0xFFFFFF, mix(m.color, 0, 0.75f), m.color, 0xFF8FA8, mix(m.color, 0xFFFFFF, 0.8f), mix(m.color, 0, 0.35f)} : SKY_COLORS[kind];
        String[] sky = SKY[kind % 7];
        float start = 0.3f, bang = 0.86f, y = 92, age = t - bang;
        Scene.puffs(b, t - start, 18, 34, 5, 7, 51, 0xE8E4DC, 0xC9C4BA, 0xA9A49A);
        if (age < 0) {
            float p = part(t, start, bang), h = 88 * p * p * (1.6f - 0.6f * p);
            for (int i = 1; i < 16 && p > 0; i++) {
                float q = i / 16f, s = 4.6f * (1 - q);
                if (h - i * 5 > 1) Scene.lamp(b, rnd(i, -3, 3) * q * 2 - s / 2, h - i * 5, rnd(i + 8, -3, 3) * q * 2 - 5 - s / 2, s, s, s, ramp(Props.FIRE, q));
            }
            b.push().move(p > 0 ? 0 : 0.5f * wave(t, 21) * part(t, 0.08f, start), h, 0).turnY(p * 200);
            b.on(0, 5, -5.8f, 7, 16, 7, 0xE8364F).on(0, 7.5f, -5.8f, 7.3f, 2.5f, 7.3f, 0xFFFFFF).on(0, 14.5f, -5.8f, 7.3f, 2.5f, 7.3f, 0xFFFFFF).on(0, 3.4f, -5.8f, 4, 1.8f, 4, 0x4A4A52);
            b.taper(0, 21, -5.8f, 8.6f, 8.6f, 7, 0, 0, c[Math.min(3, c.length - 1)]);
            b.skin(WOOD).on(4.4f, 0, -7, 1.5f, 24, 1.5f, 0xA47C4C).skin(GRAIN).on(0, 15, -3, 9.4f, 1.6f, 12.6f, 0xC9A66A);
            Scene.ghost(b, 0xCDEBFF, 0.8f * part(t, 0, 0.1f), 16 + 140 * smooth(part(t, 0.1f, 0.26f)), 24 * p * wave(t, 5), Scene.SCARED);
            for (int i = 0; i < 4; i++) {
                float s = (p > 0 ? 5 : 2) * (1 - i * 0.2f) * rnd((int) (t * 30) * 7 + i, 0.75f, 1.1f);
                Scene.lamp(b, -s / 2, 2 - (p > 0 ? 3.4f : 1) * i, -5.8f - s / 2, s, s, s, Props.FIRE[i]);
            }
            b.pop();
            return;
        }
        int cols = sky[0].length(), rows = sky.length;
        float gap = 70f / Math.max(cols, rows), k = back(age * 2.6f), fall = Math.max(0, age - 0.95f), fade = b.fade(1 - part(age, 1.6f, 2.1f));
        b.bright(true).skin(SMOOTH);
        for (int r = 0; r < rows; r++) for (int x = 0; x < cols; x++) {
            char dot = sky[r].charAt(x);
            int i = r * 14 + x;
            float gone = part(fall, 0.25f + 0.6f * rnd(i), 0.55f + 0.6f * rnd(i));
            if (dot == '.' || gone >= 1 || b.rough && (r + x) % 2 == 1) continue;
            float s = gap * (b.rough ? 1 : 0.72f) * (0.86f + 0.14f * wave(t + rnd(i) * 3, 5)) * (1 - gone);
            b.cube((x - (cols - 1) / 2f) * gap * k + rnd(i, -5, 5) * fall, y + ((rows - 1) / 2f - r) * gap * k - 24 * fall * fall, rnd(i + 200, -2, 2) * k, s, age < 0.1f ? 0xFFFFFF : c[dot - 'a']);
        }
        b.unfade(fade);
        b.glow(0, y, 0, 210 * out(age * 6), c[Math.min(1, c.length - 1)], 1.4f * (1 - part(age, 0, 0.4f)));
        burst(b, age - 0.45f, -60, 62, -10, c[0], 501);
        burst(b, age - 0.68f, 62, 70, -14, kind == 0 ? 0xFF5F8F : c[1], 601);
        burst(b, age - 0.9f, 0, 42, -30, kind == 0 ? 0x5FB4FF : c[c.length - 1], 701);
        b.bright(false).skin(GRAIN);
    }

    /** A small ball of sparks with tails. */
    private static void burst(Brush b, float t, float x, float y, float z, int color, int seed) {
        if (t <= 0 || t > 1.1f) return;
        for (int i = 0; i < 28; i++) {
            float h = 1 - 2 * (i + 0.5f) / 28, w = i * 137.5f, r = (float) Math.sqrt(1 - h * h), left = 1 - part(t, 0.45f + 0.4f * rnd(seed + i), 0.7f + 0.4f * rnd(seed + i));
            for (int q = 0; q < 2 && left > 0; q++) {
                float f = 30 * out(t * 1.7f) * (1 - q * 0.17f);
                b.cube(x + sin(w) * r * f, y + h * f - 18 * t * t, z + cos(w) * r * f, (2.6f - q) * left, q == 0 ? mix(color, 0xFFFFFF, 0.45f) : color);
            }
        }
        b.glow(x, y, z, 80, color, 1.2f * (1 - part(t, 0, 0.3f)));
    }

    // ---------- jackpot ----------

    private static final String[] DISC = {"....aaaaaa....", "..aabbbbbbaa..", ".abbcccccccba.", ".abcccccccdba.", "abbcccccccdbba", "abccccccccdbda", "abccccccccdbda", "abccccccccdbda", "abccccccccdbda", "abbcccccccdbba", ".abcccccccdba.", ".abbdddddddba.", "..aabbbbbbaa..", "....aaaaaa...."},
            FROG_MARK = {"aa....aa", "ab....ba", "aaaaaaaa", "aaaaaaaa", "abbbbbba", ".aaaaaa."},
            GEM = {"...aaa...", "..abbca..", ".abbbcca.", ".abbbcca.", ".abbbcca.", ".abbbcca.", ".abbbcca.", ".abbbcca.", "..abcca..", "...aaa..."};
    private static final int[] COIN_TONES = {0xB8791A, 0xF2B52E, 0xFFD65C, 0xD9962A}, EMERALD_TONES = {0x0F6E32, 0x5CF598, 0x22C060}, DIAMOND_TONES = {0xD8FFFF, 0x6FF0F5, 0x2BB4D8};

    /** Treasure bursts out of the ground around a giant coin; the casino plays for it first. */
    static void jackpot(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, 5), light = m.pick(0xFFC93A, 0x3BE87A, 0x6FE8F5, 0xFFB03A, m.color);
        float age = t - (kind == 3 ? 1.05f : 0.12f), a = (1 - part(t, 2.5f, 2.95f)) * clamp(age * 6);
        if (kind == 3) machine(b, t);
        else {
            float gold = part(t, 0, 0.14f);
            if (age < 0.05f) Scene.ghost(b, mix(0xCDEBFF, light, gold), 0.8f, 40 * gold, 0, Scene.HAPPY);
            float s = back(part(t, 0.12f, 0.5f)) * (1 - in(part(t, 2.5f, 2.95f)));
            if (s > 0.02f) {
                b.push().move(0, 52 + 3 * wave(t, 0.5f), 0).turnY(t * 200 + 124).size(s * 2.1f);
                if (kind == 1) b.pixels(GEM, -4.5f, -5, -1.5f, 1, 3, EMERALD_TONES);
                else if (kind == 2) b.size(0.85f).pixels(SKY[5], -6.5f, -5, -1.5f, 1, 3, DIAMOND_TONES);
                else {
                    int[] c = kind == 0 ? COIN_TONES : new int[]{mix(m.color, 0, 0.45f), m.color, mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0, 0.2f)};
                    b.pixels(DISC, -7, -7, -1, 1, 2, c);
                    for (int k = 0; k < 2; k++) b.turnY(180).pixels(FROG_MARK, -4, -3, 0.9f, 1, 0.6f, c[0], c[1]);
                }
                b.pop();
                b.glow(0, 52, 0, 80 * s, light, 0.6f);
            }
        }
        Scene.pillar(b, 17, 120, light, 0.9f * a);
        Scene.wave(b, age / 0.6f, 74, 4, light);
        Scene.flash(b, age, 16, 120, light);
        for (int wave = 0; wave < 2; wave++) {
            Scene.toss(b, age - wave * 0.4f, 2.75f - 0.4f * wave - (t - age), 32, 60, 165, 801 + wave * 100, (i, since) -> {
                b.turnY(since * 500 + i * 40).move(0, 3, 0);
                if (kind == 3 && i % 2 == 0 || kind == 4) {
                    int chip = kind == 4 ? m.color : i % 4 == 0 ? 0xD9262F : i % 6 == 0 ? 0x2A2A32 : 0x2F6FD0;
                    b.cube(0, 0, 0, 5, 5, 1.2f, chip).cube(0, 0, 0, 2.6f, 2.6f, 1.6f, 0xFFFFFF);
                    return;
                }
                int what = kind == 0 ? i % 4 : kind == 1 ? 2 : kind == 2 ? 3 : 0;
                b.bright(true).thick(what == 0 ? COIN : what == 1 ? INGOT : what == 2 ? EMERALD : DIAMOND, what == 1 ? 7 : 5.6f, 1.2f, 0xFFFFFF).bright(false);
            });
        }
        b.bright(true);
        if (kind == 0 || kind == 3) for (int i = 0; i < 16; i++) {
            float p = part(age, 0.2f + 0.4f * rnd(i), 1.5f + 0.4f * rnd(i + 3)), w = i * 137.5f, r = 14 + 32 * rnd(i + 9);
            if (p <= 0 || p >= 1) continue;
            b.push().move(sin(w + 40 * p) * r + 5 * sin(p * 900), 92 * (1 - p) + 1, cos(w) * r).turnY(p * 500 + i * 30).turnX(60 * sin(p * 900 + i * 50)).pic(MONEY, 12, 7, 0xFFFFFF).pop();
        }
        b.bright(false);
        for (int i = 0; i < 10 && a > 0; i++) Props.glint(b, sin(i * 137) * rnd(i, 12, 40), 6 + 66 * rnd(i + 5), cos(i * 137) * rnd(i, 12, 40), 9 * a, t * 1.6f, i + 900, 0xFFFFFF);
    }

    /** A slot machine that comes out of the ground and stops at three sevens. */
    private static void machine(Brush b, float t) {
        int[] mark = Scene.mark(b);
        int red = 0xC81E2C, gold = 0xF2B52E;
        boolean won = t > 1;
        b.push().move(won ? 0.8f * wave(t, 9) * (1 - part(t, 1, 2)) : 0, -52 + 52 * back(part(t, 0, 0.28f)) - 54 * in(part(t, 2.55f, 2.95f)), -8);
        b.on(0, 0, 0, 34, 34, 16, red).on(0, 0, 0, 36, 3, 18, gold).on(0, 29, 0, 35, 2, 17, gold).on(0, 4, 9, 22, 4, 5, gold).on(0, 5, 9.4f, 18, 3.2f, 4.4f, 0x5A3A10);
        b.on(0, 12, 8, 30, 14, 1.2f, gold).on(0, 13.4f, 8.4f, 27, 11.2f, 1, 0xF6F2E6);
        for (int i = 0; i < 3; i++) {
            float stop = 0.55f + i * 0.2f;
            char n = t > stop ? '7' : (char) ('0' + (int) (t * 26 + i * 3) % 10);
            b.pixels(Scene.glyph(n), i * 9 - 9 - 3, 15.2f + (t > stop ? 1.4f * Scene.ring(t - stop, 6, 12) : 1.5f * wave(t + i * 0.1f, 9)), 8.95f, 1.2f, 0, t > stop ? 0xD9262F : 0x5A5A66);
            if (i > 0) b.on(i * 9 - 13.5f, 13.4f, 9, 1, 11.2f, 0.8f, gold);
        }
        b.on(0, 34, 0, 26, 9, 9, gold).push().move(0, 35, 4.55f).bright(won).skin(SMOOTH);
        Scene.word(b, "WIN", 1, 0, 0, won && fract(t * 6) < 0.5f ? 0xFFFFFF : red);
        b.bright(false).skin(GRAIN).pop();
        for (int i = 0; i < 9; i++) {
            boolean on = (i + (int) (t * (won ? 14 : 6))) % 3 == 0;
            Scene.lamp(b, i * 3.8f - 16.2f, 31, 8, 2, 2, 1.6f, on ? 0xFFF6C0 : 0xA8701A);
        }
        float pull = hill(part(t, 0.28f, 0.6f));
        b.push().move(18, 14, 0).turnX(75 * pull).box(-0.8f, 0, -0.8f, 1.6f, 15, 1.6f, 0xB9C0CC).cube(0, 16.5f, 0, 4.4f, red).pop();
        b.pop();
        Scene.bury(b, mark);
    }

    // ---------- frogs ----------

    private static final int[][] FROGS = {{0x4ADE80, 0x1FA55A, 0x8CF7B2}, {0xFFC24A, 0xC47A18, 0xFFE08A}, {0x5FB4FF, 0x2A6FC4, 0xA6D6FF}, {0xFF7FA6, 0xC43F6E, 0xFFB3CC}, {0xB07BFF, 0x6F3FC4, 0xD6B8FF}},
            GREENS = {{0x4ADE80, 0x1FA55A, 0x8CF7B2}, {0x37C46A, 0x1A8A48, 0x7BE8A0}, {0x7BEA6A, 0x43A83A, 0xC4FFB0}}, WILD = {{0xC8754A, 0x8F4A2C, 0xE8C9A0}, {0xC9C4BC, 0x8C877E, 0xF2EEE6}, {0x6E9A48, 0x456A2C, 0xC6D69A}},
            GOLDS = {{0xFFC93A, 0xC98A1E, 0xFFF0B0}, {0xF2B02A, 0xB8761A, 0xFFE28A}}, AXOLOTLS = {{0xFFB3D0, 0xE0669A, 0xFFDCE8}, {0x8A6A54, 0x5E4434, 0xB89A80}, {0xFFD65C, 0xE8A82A, 0xFFF0B0}, {0xD8F4F8, 0x7FB8D8, 0xFFFFFF}, {0x7F8CE8, 0xF08A3C, 0xB0B8F8}},
            SLIMES = {{0x7BD35A, 0x4E9A36, 0xB6F59A}, {0x6CC24E, 0x43882E, 0xA6EA8A}};
    private static final String[] FROG_EYE = {"ab", "bb"}, SLIME_FACE = {"aa..aa", "aa..aa", "......", "...a.."};

    /** It rains frogs, and all of them hop away. */
    static void frogs(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, 7);
        int[][] c = switch (kind) {
            case 0 -> FROGS;
            case 1 -> GREENS;
            case 2 -> WILD;
            case 3 -> GOLDS;
            case 4 -> AXOLOTLS;
            case 5 -> SLIMES;
            default -> new int[][]{{m.color, mix(m.color, 0, 0.35f), mix(m.color, 0xFFFFFF, 0.55f)}};
        };
        if (t < 0.42f) {
            Scene.shadow(b, 20 * part(t, 0.05f, 0.42f), 0.6f);
            b.push().size(1 + 0.4f * part(t, 0.38f, 0.42f), 1 - 0.8f * part(t, 0.38f, 0.42f), 1);
            Scene.ghost(b, 0xCDEBFF, 0.75f * part(t, 0, 0.1f), 14 + 130 * smooth(part(t, 0.2f, 0.36f)), 0, t < 0.18f ? Scene.CALM : Scene.SCARED);
            b.pop();
        }
        for (int i = 0; i < 15; i++) {
            float start = 0.06f + i * 0.085f, land = start + 0.36f, age = t - land, w = 45 + i * 137.5f % 360 * 0.75f, r = i == 0 ? 0 : 13 + 22 * rnd(i + 4), s = i == 0 ? 2.8f : 1.25f + 0.75f * rnd(i), left = clamp((3.05f + 0.2f * rnd(i + 20) - t) * 7);
            if (t < start || left <= 0) continue;
            float p = part(t, start, land), y = 125 * (1 - p * p), q = age < 0 ? 0.2f : -0.5f * Scene.ring(age, 3.2f, 8);
            // hops: every half a second a bit further out, but not through the winner
            float beat = Math.max(0, age - 0.45f - 0.2f * rnd(i + 8)) / 0.46f, hop = (float) Math.floor(beat) + smooth(fract(beat) * 1.3f), jump = hill(fract(beat) * 1.3f) * 13;
            if (age > 0) y = beat > 0 ? jump : 0;
            b.push().turnY(w).move(0, y, r + hop * 9).size(left * s / (1 + q * 0.6f), left * s * (1 + q), left * s / (1 + q * 0.6f));
            int[] k = c[i % c.length];
            if (kind == 4) axolotl(b, t + i, k);
            else if (kind == 5) slime(b, k);
            else if (i == 0) Props.frog(b, t, 0, 0, k[0], k[1], k[2]);
            else frog(b, k, fract(t * 0.3f + rnd(i)) > 0.94f);
            b.pop();
            b.push().turnY(w).move(0, 0, r);
            Scene.wave(b, age / 0.38f, 8 + 10 * s, i == 0 ? 4 : 2, k[2]);
            if (i == 0) Scene.puffs(b, age, 12, 40, 5, 6, 77, 0xD9D2C4, 0xBDB5A6);
            b.pop();
        }
    }

    /** A small frog out of few boxes that sits on 0, 0, 0 and looks to +z. */
    private static void frog(Brush b, int[] c, boolean blink) {
        b.on(0, 0.5f, -0.5f, 7, 3.6f, 7.4f, c[0]).on(0, 0.3f, 3.1f, 6, 2.4f, 0.7f, c[2]).on(0, 4, 0.4f, 6.4f, 1.5f, 5.8f, c[0]);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.9f, 0, -1.6f, 2.2f, 2.6f, 4.2f, c[1]).on(s * 2.9f, 0, 3.4f, 1.8f, 0.9f, 2, c[2]).on(s * 2.2f, 5.2f, 1.7f, 2.4f, 1.9f, 2.4f, c[0]);
            b.pixels(FROG_EYE, s * 2.2f - 0.9f, 5.3f, 2.93f, 0.9f, 0, blink ? c[1] : 0xFFFFFF, blink ? c[1] : 0x14241A);
        }
        b.on(0, 3.6f, 3.15f, 6.2f, 0.5f, 0.4f, c[1]);
    }

    /** An axolotl: a flat head with feathers, and a tail that swims. */
    private static void axolotl(Brush b, float t, int[] c) {
        b.on(0, 0.4f, -2, 4.4f, 3, 7, c[0]).on(0, 0.5f, 3.4f, 7, 4, 4.4f, c[0]).on(0, 0.4f, 5.3f, 5.4f, 1.2f, 0.8f, c[2]).on(0, 4.4f, 2.6f, 5.6f, 2.4f, 0.6f, c[1]);
        b.push().move(0, 0.6f, -5).turnY(18 * wave(t, 1.6f)).box(-0.4f, 0, -5, 0.8f, 4, 5.4f, c[2]).pop();
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 3.4f, 1.4f, 2.6f).turnY(s * 24).turnZ(s * 10).box(s > 0 ? 0 : -3, 0, 0, 3, 3.6f, 0.6f, c[1]).pop();
            b.on(s * 2.7f, 0, 0.4f, 1.8f, 0.9f, 1.4f, c[0]).on(s * 2.7f, 0, -4, 1.8f, 0.9f, 1.4f, c[0]).cube(s * 2.4f, 2.8f, 5.62f, 1, 1, 0.1f, 0x14121A);
        }
    }

    /** A slime: a core in jelly. */
    private static void slime(Brush b, int[] c) {
        b.on(0, 1.4f, 0, 5, 5, 5, c[1]).skin(SMOOTH).on(0, 0, 0, 7.8f, 7.8f, 7.8f, alpha(c[0], 0.55f)).pixels(SLIME_FACE, -2.7f, 2.2f, 3.95f, 0.9f, 0, 0x1C3A14).skin(GRAIN);
    }

    // ---------- confetti ----------

    private static final int[] PARTY = {0xFF4D6D, 0xFFD23C, 0x43E07B, 0x4AA8FF, 0xB07BFF, 0xFF8A3C, 0x3FE6E0}, SHINY = {0xFFC93A, 0xFFE58A, 0xD9962A, 0xFFF6D8, 0xF2B02A}, PINK = {0xFF7FB2, 0xFFB3D0, 0xE0467F, 0xFFE6EF, 0xFF9CCB},
            FROST = {0x7FD8FF, 0xFFFFFF, 0x4AA8E8, 0xC4F0FF, 0x9CB8FF}, AUTUMN = {0xE8772A, 0xA83A1C, 0xF2B02A, 0x7A4A1E, 0xD9541E};

    /** The ghost swells up like a balloon and bursts into confetti and paper streamers. */
    static void confetti(Brush b, float t, Motion m) {
        int[] c = m.palette(PARTY, SHINY, PINK, FROST, AUTUMN, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.5f), mix(m.color, 0, 0.35f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.25f)});
        float bang = 0.32f, age = t - bang;
        if (age < 0) {
            float p = t / bang, s = 1 + 0.45f * p * p + 0.05f * wave(t, 12) * p;
            b.push().size(s, 1 + 0.12f * p, s);
            Scene.ghost(b, mix(0xCDEBFF, c[(int) (t * 24) % c.length], 0.6f * p), 0.85f, 14 + 70 * p, 0, p < 0.35f ? Scene.CALM : Scene.SCARED);
            b.pop();
            return;
        }
        b.skin(SMOOTH).bright(true);
        int n = b.rough ? 90 : 230;
        for (int i = 0; i < n; i++) {
            float w = rnd(i * 3) * 360, k = 1 - (float) Math.exp(-3.4f * age), r = rnd(i, 6, 66) * k, top = 18 + rnd(i * 5, 14, 104) * k, y = top - 26 * age * age * rnd(i + 7, 0.5f, 1), left = clamp((2.35f - age + 0.2f * rnd(i)) * 5);
            float flat = y < 0.5f ? 0 : 1;
            if (left <= 0) continue;
            b.push().move(sin(w) * r + 3 * wave(t + rnd(i), 0.8f) * flat, Math.max(0.5f, y), cos(w) * r).turnY(w + t * 200 * flat);
            if (flat > 0) b.turnX(t * 520 * rnd(i + 11, 0.5f, 1) + i * 30).turnZ(i * 50);
            else b.turnX(90);
            b.pic(SMOOTH, 2.8f * left, 1.9f * left, c[i % c.length]).pop();
        }
        // paper streamers
        float left = b.fade(1 - part(t, 2, 2.5f));
        for (int i = 0; i < 10; i++) {
            float w = i * 36 + 10, k = out(age * 1.5f), px = 0, py = 0, pz = 0;
            for (int j = 0; j <= 14; j++) {
                // each one flies free: it is a part of its way that gets longer
                float u = k * (0.35f + 0.65f * j / 14), turn = w + 10 * sin(j * 62 + t * 260), r = 58 * u, y = Math.max(0.6f, 16 + 150 * u * (1 - 0.72f * u) - 24 * age * age), x = sin(turn) * r, z = cos(turn) * r;
                int color = j % 2 == 0 ? c[i % c.length] : mix(c[i % c.length], 0xFFFFFF, 0.4f);
                if (j > 0) b.quad(px, py - 0.9f, pz, color, x, y - 0.9f, z, color, x, y + 0.9f, z, color, px, py + 0.9f, pz, color);
                px = x;
                py = y;
                pz = z;
            }
        }
        b.unfade(left);
        b.bright(false).skin(GRAIN);
        Scene.pieces(b, age, 0.7f, 14, 80, 90, 3.4f, 41, c);
        Scene.wave(b, age / 0.5f, 60, 4, c[1]);
        Scene.flash(b, age, 18, 130, 0xFFFFFF);
    }

    // ---------- dust ----------

    /** The body: lowest corner and size of each part. */
    private static final int[][] BODY = {{-4, 0, -2, 4, 12, 4}, {0, 0, -2, 4, 12, 4}, {-4, 12, -2, 8, 12, 4}, {-8, 12, -2, 4, 12, 4}, {4, 12, -2, 4, 12, 4}, {-4, 24, -4, 8, 8, 8}};
    private static final int[] SAND = {0xE6A15C, 0xC97B3A, 0xF2C48A, 0x9A5A2A, 0xFFE0B0}, ASH = {0x8E9098, 0x6A6C74, 0xB4B6BE, 0x4A4C54, 0xDADCE2}, ENDER = {0x1C1624, 0x2C2238, 0x120E18, 0x8A3FD0, 0xD27BFF}, SCULK = {0x0E2A33, 0x0A1E26, 0x143A44, 0x1F6F78, 0x3FE0D8},
            REDSTONE = {0xB01818, 0x7E0E0E, 0xD93A2A, 0x5A0808, 0xFF6A50};
    private static final String[] SAD = {".bb..bb.", ".ba..ab.", "........", "..aaaa..", ".a....a."};

    /** The ghost turns to dust from the top to the bottom, and the wind takes it. */
    static void dust(Brush b, float t, Motion m) {
        int[] c = m.palette(SAND, ASH, ENDER, SCULK, REDSTONE, new int[]{m.color, mix(m.color, 0, 0.3f), mix(m.color, 0xFFFFFF, 0.35f), mix(m.color, 0, 0.55f), mix(m.color, 0xFFFFFF, 0.7f)});
        boolean shines = m.style >= 2;
        float stone = part(t, 0, 0.3f), run = 0.36f, down = 1.25f;
        // what still stands is one box for each part, everything above falls apart into pixels of 2
        float line = 32 * (1 - (t - run) / down);
        int n = 0;
        for (int[] q : BODY) {
            float top = Math.min(q[1] + q[4], (float) Math.floor(line / 2) * 2);
            int tone = mix(0xCDEBFF, c[0], clamp(stone * 2 - q[1] / 32f));
            if (top > q[1]) b.box(q[0], q[1], q[2], q[3] - 0.04f, top - q[1], q[5], tone);
            for (int y = 0; y < q[4] / 2; y++) for (int x = 0; x < q[3] / 2; x++) for (int z = 0; z < q[5] / 2; z++) {
                boolean inside = q[3] > 4 && x > 0 && x < q[3] / 2 - 1 && z > 0 && z < q[5] / 2 - 1 && y > 0 && y < q[4] / 2 - 1;
                n++;
                float px = q[0] + x * 2 + 1, py = q[1] + y * 2 + 1, pz = q[2] + z * 2 + 1;
                if (inside || b.rough && n % 2 == 0 || py < top) continue;
                float age = t - run - (32 - py) / 32 * down - 0.12f * rnd(n * 7), p = clamp(age / 1.05f);
                if (p >= 1) continue;
                float k = p * p, sway = 8 * p * wave(t * 0.9f + n * 0.13f, 0.8f), s = 2 * (float) Math.ceil((1 - p) * 5) / 5;
                int color = c[(int) (rnd(n * 3) * 5)];
                b.push().move(px + 50 * k + sway * 0.4f, py + 22 * p * (0.3f + rnd(n)) - 8 * k + sway * 0.4f, pz - 14 * k * (rnd(n + 5) - 0.3f) + sway);
                if (age > 0) b.turnY(age * 220);
                b.bright(shines && rnd(n * 3) > 0.6f || age > 0 && age < 0.12f).cube(0, 0, 0, s, age > 0 ? mix(color, 0xFFFFFF, Math.max(0, 0.7f - age * 6)) : color).bright(false).pop();
            }
        }
        if (line > 30) b.bright(shines).pixels(SAD, -4, 25, 4.05f, 1, 0, mix(c[3], 0, 0.3f), shines ? c[4] : 0xFFFFFF).bright(false);
        // a heap stays for a moment and is blown away
        float heap = part(t, 0.7f, 1.5f), blown = part(t, 1.75f, 2.5f);
        for (int i = 0; i < 26; i++) {
            float w = i * 137.5f, r = 11 * (float) Math.sqrt(rnd(i + 50)), go = part(blown, 0.6f * rnd(i + 60), 0.4f + 0.6f * rnd(i + 60)), s = 3 * part(heap, i / 40f, 0.3f + i / 40f) * (1 - go);
            if (s > 0.1f) b.on(sin(w) * r + 40 * go * go, 5 * go * rnd(i) + 1.2f * (1 - r / 11), cos(w) * r - 6 * go, s, s * 0.7f, s, c[i % 5]);
        }
        // the wind: thin lines of pixels
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 9; i++) {
            float p = part(t, 0.35f + i * 0.19f, 0.95f + i * 0.2f);
            if (p > 0 && p < 1) b.cube(-34 + 84 * p, 5 + 27 * rnd(i + 3) + 2 * wave(p, 1), rnd(i + 5, -9, 9), 13 * hill(p) + 1, 0.7f, 0.7f, alpha(mix(c[2], 0xFFFFFF, 0.6f), 0.65f * hill(p)));
        }
        b.bright(false).skin(GRAIN);
        b.glow(0, 18, 0, 60, c[4], 0.4f * hill(part(t, 0.1f, 1.3f)));
    }

    // ---------- tree ----------

    /** How the leaves lie in layers of blocks: radius of each layer from the bottom, for a wide tree, a round one, a mushroom and a fir. */
    private static final float[][] CROWNS = {{3.4f, 4.5f, 4.5f, 3.6f, 2.2f}, {2.6f, 3.3f, 3.3f, 2.3f, 1.3f}, {4.3f, 4.3f, 3.4f, 2.2f}, {3.6f, 2.8f, 3.1f, 2.2f, 2.4f, 1.5f, 1.6f, 0.8f, 0.6f}};
    private static final int[] CROWN_AT = {5, 5, 6, 2};
    /** x, y, z and a number for the color of every leaf that can be seen, for each crown. */
    private static final int[][] LEAVES = new int[CROWNS.length][];

    static {
        for (int kind = 0; kind < CROWNS.length; kind++) {
            int[] out = new int[4 * 400];
            int n = 0;
            for (int y = 0; y < CROWNS[kind].length; y++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                if (!leaf(kind, x, y, z) || leaf(kind, x + 1, y, z) && leaf(kind, x - 1, y, z) && leaf(kind, x, y, z + 1) && leaf(kind, x, y, z - 1) && leaf(kind, x, y + 1, z) && leaf(kind, x, y - 1, z)) continue;
                out[n] = x;
                out[n + 1] = y + CROWN_AT[kind];
                out[n + 2] = z;
                out[n + 3] = (int) (rnd(x * 31 + y * 57 + z * 113) * 1000);
                n += 4;
            }
            LEAVES[kind] = java.util.Arrays.copyOf(out, n);
        }
    }

    private static boolean leaf(int kind, int x, int y, int z) {
        if (y < 0 || y >= CROWNS[kind].length) return false;
        float d = (float) Math.sqrt(x * x + z * z), r = CROWNS[kind][y];
        // the edge has gaps, like the leaves in the game
        return d <= r && (d < r - 0.8f || kind == 3 || rnd(x * 7 + y * 91 + z * 37) > 0.16f);
    }

    /** Four colors of the leaves, bark, light bark, petals. */
    private static final int[][] WOODS = {{0xF2A9C9, 0xF7C3DA, 0xEB8FB6, 0xFBDCE8, 0x4A2E33, 0x6A444A, 0xFFB7D3}, {0x4F8F2E, 0x5FA338, 0x437C27, 0x6DB544, 0x6B5030, 0x8A6A40, 0x7CC24A}, {0xE0852A, 0xD9622A, 0xEFB03A, 0xC4481E, 0x5A4630, 0x7A6040, 0xF2A03A},
            {0x5E8A34, 0x6FA03E, 0x527A2C, 0xE07BD8, 0x7A6444, 0x9A8258, 0xE79AE8}, {0x16867E, 0x1A9C92, 0x127068, 0xFFC27A, 0x2B5F68, 0x3A8288, 0x4FE8D8}, {0x2E5A3A, 0x35683F, 0x274E32, 0xE8F2F4, 0x3E2A1A, 0x5A3E28, 0xFFFFFF}};

    private static final int[] LIGHTS = {0xFF5048, 0xFFD23C, 0x58B4FF, 0xFF8FE0};

    /** The ghost shrinks into a sapling. Out of it a tree grows block by block and loses all its leaves. */
    static void tree(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, 6), crown = kind == 0 ? 0 : kind == 4 ? 2 : kind == 5 ? 3 : 1;
        int[] c = WOODS[kind];
        float away = part(t, 2.95f, 3.4f), s = 8;
        if (t < 0.34f) {
            float p = in(part(t, 0.08f, 0.3f));
            b.push().size(1 - 0.85f * p).turnY(300 * p);
            Scene.ghost(b, mix(0xCDEBFF, c[1], p), 0.8f, 14 + 100 * p, 0, Scene.CALM);
            b.pop();
        }
        // petals or leaves on the ground
        float carpet = out(part(t, 0.5f, 1.4f)) * (1 - away);
        b.skin(SMOOTH);
        Scene.floor(b, 0.3f, 16, 4, (x, y) -> Scene.far(x, y, 16) < 8 * carpet && rnd(x * 19 + y * 71) > 0.62f ? mix(c[(x + y) % 3], 0, 0.12f) : 0);
        b.skin(GRAIN);
        b.push().turnZ(1.1f * wave(t, 0.45f)).turnX(3 * Scene.ring(t - 1.1f, 2, 4));
        int high = crown == 3 ? 10 : CROWN_AT[crown] + 1;
        b.skin(WOOD);
        for (int i = 0; i < high; i++) {
            float k = back(part(t, 0.24f + i * 0.045f, 0.4f + i * 0.045f)) * (1 - in(part(away, 0.5f - i * 0.05f, 1 - i * 0.05f)));
            if (k > 0.02f) b.on(0, i * s, 0, 7.6f * k, s * k + 0.1f, 7.6f * k, i % 2 == 0 ? c[4] : mix(c[4], c[5], 0.5f));
        }
        if (crown == 0) for (int i = 0; i < 3; i++) {
            // branches go out and then up
            float k = part(t, 0.45f, 0.62f) * (1 - away);
            if (k > 0) b.push().turnY(i * 120 + 30).box(-2.6f, (3.2f - i * 0.5f) * s, 3, 5.2f, 5.2f, 15 * k, c[4]).box(-2.7f, (3.2f - i * 0.5f) * s, 13 * k, 5.4f, 14 * k, 5.4f, c[5]).pop();
        }
        b.skin(GRAIN);
        int[] leaves = LEAVES[crown];
        for (int i = 0; i < leaves.length; i += b.rough ? 8 : 4) {
            int x = leaves[i], y = leaves[i + 1], z = leaves[i + 2], tone = leaves[i + 3];
            float d = (float) Math.sqrt(x * x + z * z), born = 0.55f + 0.07f * d + 0.05f * (y - CROWN_AT[crown]) + 0.0001f * tone, dies = 2.3f + 0.0007f * tone + 0.02f * (9 - y);
            float k = back(part(t, born, born + 0.16f)) * (1 - part(t, dies, dies + 0.16f));
            if (k < 0.03f) continue;
            boolean special = kind >= 3 && tone % (kind == 5 ? 5 : 8) == 0;
            int color = special ? c[3] : c[kind >= 3 ? tone % 3 : tone % 4];
            float side = s * k * (b.rough ? 1.25f : 1);
            if (kind == 5 && tone % 7 == 1) Scene.lamp(b, x * s - 2, y * s + 2, z * s - 2 + (z >= 0 ? 3.4f : -3.4f), 4 * k, 4 * k, 4 * k, LIGHTS[i / 4 % 4]);
            b.bright(special && kind == 4).cube(x * s, y * s + 4, z * s, side, side, side, mix(color, 0xFFFFFF, 0.05f * (y - CROWN_AT[crown]))).bright(false);
        }
        b.skin(GRAIN);
        if (kind == 5) {
            float k = back(part(t, 1.05f, 1.25f)) * (1 - part(t, 2.6f, 2.8f));
            if (k > 0.02f) b.push().move(0, 92, 0).turnY(t * 90).size(k * 1.1f).pixels(SKY[3], -6.5f, 0, -0.8f, 1, 1.6f, 0xFFB02E, 0xFFE27A, 0xFFB02E).pop();
        }
        b.pop();
        b.bright(true);
        for (int i = 0; i < 74; i++) {
            float start = i < 26 ? 1.05f + 0.1f * rnd(i) : 1 + 1.7f * rnd(i), age = t - start, p = age / (0.9f + 0.4f * rnd(i + 2));
            if (p <= 0 || p >= 1) continue;
            float a = i * 137.5f, r = 30 * (float) Math.sqrt(rnd(i + 4)) + (i < 26 ? 16 : 8) * p, k = (2.4f + 1.4f * rnd(i + 5)) * Math.min(1, (1 - p) * 4);
            b.push().move(sin(a) * r + 9 * p, Math.max(0.5f, 48 - 52 * p * (0.8f + 0.4f * rnd(i + 8))), cos(a) * r).turnY(a + age * 170).turnX(age * 260 + i * 40).turnZ(i * 60);
            b.pic(kind == 0 || kind == 3 ? PETAL : SMOOTH, k, k, mix(c[6], 0xFFFFFF, 0.25f * (i % 3))).pop();
        }
        b.bright(false);
        Scene.puffs(b, t - 0.24f, 12, 24, 5, 5, 33, 0xA08A68, 0xBFA986, 0x86704E);
        Scene.wave(b, (t - 1.05f) / 0.6f, 56, 4, c[6]);
    }

    // ---------- letters ----------

    private static final String[] TEXT = {"GG", "GG", "GG", "GG", "WP", "GF", "BYE", "RIP"}, EDGE = {"aaaaaaa", "a......", "a......", "a......", "a......", "a......", "a......"};

    /** Giant letters out of blocks fall down, confetti flies, and in the end every block pops away. */
    static void gg(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, 8);
        String text = TEXT[kind];
        int main = m.pick(0xF2B52E, 0x5CE8F0, 0x6A4426, m.color, 0x2ED070, 0xD9734A, 0xFF8FC2, 0x9A9CA2), light = mix(main, 0xFFFFFF, 0.5f), n = text.length();
        float s = n > 2 ? 5.4f : 7, wide = 6 * s;
        if (t < 0.42f) Scene.ghost(b, 0xCDEBFF, 0.75f * part(t, 0, 0.08f) * (1 - part(t, 0.3f, 0.42f)), 14 + 130 * smooth(part(t, 0.12f, 0.3f)), 0, Scene.SCARED);
        for (int i = 0; i < n; i++) {
            float land = 0.4f + i * 0.24f, age = t - land, p = clamp(t / land), y = age < 0 ? 170 * (1 - p * p) : 9 * hill(part(age, 0, 0.2f)) + 2.5f * hill(part(age, 0.2f, 0.32f)), x = (i - (n - 1) / 2f) * wide;
            b.push().move(x, 0, 0);
            if (age < 0) Scene.shadow(b, 6 + 12 * p, 0.6f * p);
            Scene.wave(b, age / 0.45f, 46, 4, light);
            Scene.puffs(b, age, 8, 24, 6, 5, 25 + i, 0xD8CDB8, 0xBDB29C);
            Scene.pieces(b, age, 0.7f, 7, 60, 90, 3, 125 + i, main, light);
            b.move(0, y, 0).turnY(age < 0 ? 50 * (1 - p) * (i % 2 == 0 ? 1 : -1) : 6 * Scene.ring(age, 2.4f, 4) + 5 * wave(t + i * 0.3f, 0.3f));
            String[] rows = Scene.glyph(text.charAt(i));
            for (int r = 0; r < 7; r++) for (int q = 0; q < 5; q++) {
                if (rows[r].charAt(q) != 'a') continue;
                float go = part(t, 2.45f + 0.035f * (q + i * 5) + 0.012f * r, 2.6f + 0.035f * (q + i * 5) + 0.012f * r), k = s * (1 + 0.25f * hill(go * 1.4f)) * (1 - in(go)), cx = (q - 2) * s, cy = (6.5f - r) * s + 14 * go;
                if (k < 0.1f) continue;
                // lamps go on one after another, on metal a shine runs over the front
                boolean lit = kind == 2 && age > 0.12f + 0.014f * (r * 5 + q);
                float shine = kind == 7 ? 0 : clamp(1 - 5 * Math.abs((q + i * 6 + r * 0.6f) / (n * 6 + 3) - fract(t * 0.75f) * 1.6f + 0.1f));
                if (lit) Scene.lamp(b, cx - k / 2, cy - k / 2, -k / 2, k, k, k, 0xFFD98A);
                else b.skin(kind < 2 || kind == 4 || kind == 5 ? METAL : GRAIN).cube(cx, cy, 0, k, k, k * 1.15f, mix(kind == 6 && (r + q) % 2 == 0 ? 0x8FE8D8 : main, 0xFFFFFF, 0.6f * shine));
                if (!b.rough && go == 0) for (int side = 0; side < 2; side++) b.push().move(cx, cy, 0).turnY(side * 180).bright(lit).skin(SMOOTH).pixels(EDGE, -s / 2, -s / 2, s * 0.58f + 0.03f, s / 7, 0, lit ? 0xFFF6D0 : light).bright(false).pop();
            }
            b.skin(GRAIN).pop();
        }
        // confetti from both sides
        float age = t - 0.4f - 0.24f * (n - 1);
        int[] c = kind == 7 ? ASH : kind == 0 ? PARTY : new int[]{main, light, 0xFFFFFF, mix(main, 0, 0.3f), light};
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 110 && age > 0; i++) {
            float side = i % 2 == 0 ? 1 : -1, v = 1.9f, f = (1 - (float) Math.exp(-v * age)) / v, y = 6 + rnd(i + 3, 110, 215) * f - 19 * age * age, left = clamp((2.9f - t + 0.12f * rnd(i)) * 5);
            b.push().move(side * (44 - rnd(i, 20, 110) * f), Math.max(0.5f, y), rnd(i + 5, -56, 56) * f).turnY(i * 50 + age * 200).turnX(y > 0.5f ? age * 420 + i * 30 : 90);
            b.pic(SMOOTH, 2.4f * left, 1.7f * left, c[i % c.length]).pop();
        }
        b.bright(false).skin(GRAIN);
        if (kind != 7) for (int i = 0; i < 12; i++) Props.glint(b, rnd(i, -44, 44), 6 + 44 * rnd(i + 3), 8 + 6 * rnd(i + 7), 7 * (1 - part(t, 2.4f, 2.6f)), t * 2, i + 400, 0xFFFFFF);
    }
}
