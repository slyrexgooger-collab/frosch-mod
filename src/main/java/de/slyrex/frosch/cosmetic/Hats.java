package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Hats out of cloth, felt and straw. The head is the box from -4, 0, -4 to 4, 8, 4 and looks to +z. The hats are
 * made for the hair on it, which reaches half a pixel further out: they start inside of the hair, so there is never
 * a gap. {@link Brush#fit} makes them sit on bare heads and over helmets. The eyes are between 3 and 5, so nothing
 * in front of the face goes below 5.
 */
final class Hats {
    private Hats() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.hat("gold", "Gold crown", 5, Toppers::gold)
                .style("Gold", 0xFFC233, 0xFF2B55).style("Rose gold", 0xF2A28C, 0xFFFFFF).style("Silver", 0xC3CCDA, 0x4FB4FF).style("Copper", 0xD07B4E, 0x4FE3C1).style("Oxidized", 0x5FB093, 0xFF9A5C)
                .style("Dark", 0x2E2B38, 0xC25CFF).style("Royal", 0xFFC233, 0xF8F6F1).style("Theme", 0xFFC233, 0x4ADE80);
        Wardrobe.hat("frogking", "Frog king", 8.5f, Toppers::frogKing)
                .style("Classic", 0x4ADE80, 0xFFC233).style("Temperate", 0xD9793F, 0xF0CFA0).style("Warm", 0xDEDAD0, 0xF8F5EC).style("Cold", 0x5B8F4C, 0xBCCB8A).style("Poison dart", 0x2F7BE8, 0x14203C)
                .style("Gold", 0xF7C03A, 0xFF2B55).style("Void", 0x1B1626, 0xD98CFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("samurai", "Samurai helmet", 6.5f, Helmets::samurai)
                .style("Black", 0x262935, 0xC62A38).style("Red", 0x9E1F2B, 0xF3BE45).style("Gold", 0xE0A630, 0x8E1C2E).style("Blue", 0x23427E, 0xE8EDF7).style("Sakura", 0xF3E6EC, 0xF27FAE).style("Jade", 0x1F6E58, 0xE9D9A0)
                .style("Theme", 0x4ADE80, 0x262935);
        Wardrobe.hat("ronin", "Ronin hat", 5, Hats::ronin)
                .style("Straw", 0xDDBA70, 0xC4202F).style("Black", 0x2B2A32, 0xC62A38).style("Red", 0xB3262F, 0x2B2A32).style("Snow", 0xFFFFFF, 0x4D7FC4).style("Bamboo", 0x8FB35A, 0xEBDFB4)
                .style("Autumn", 0xC98A45, 0xE0592A).style("Fireflies", 0x2F3B66, 0xF4FF9A);
        Wardrobe.hat("wizard", "Wizard hat", 12, Hats::wizard)
                .style("Blue", 0x3B2A9E, 0xFFD973).style("Purple", 0x8A35B8, 0xDDE6F5).style("Witch", 0x2B2631, 0x5C9A3C).style("White", 0xF2F1EA, 0xF0B93A)
                .style("Fire", 0x8C1D14, 0xFF9A2B).style("Frog", 0x3FAE5C, 0xDCFFE6).style("Enchanter", 0x1E1B2E, 0x62F5E8).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("tophat", "Magic top hat", 9, Hats::topHat)
                .style("Magician", 0x26262F, 0x4ADE80).style("White", 0xF3F1EC, 0xE9B83E).style("Mad hatter", 0x2F7D6B, 0xE8743B).style("Steampunk", 0x7A4E30, 0xD79A3C)
                .style("Snowman", 0x2A2A33, 0xFFFFFF).style("Lucky", 0x2F9A4A, 0xFFD25A).style("Midnight", 0x2B2450, 0x9A5BE0);
        Wardrobe.hat("santa", "Santa hat", 9, Hats::santa)
                .style("Red", 0xD8202F, 0xFFFFFF).style("Green elf", 0x2E9A48, 0xE8B33A).style("Blue frost", 0x4FA8E8, 0xEAF8FF).style("Gold", 0xF2B531, 0xFFF6DC)
                .style("Black", 0x2A2A33, 0x8E95A5).style("Candy cane", 0xE8323F, 0xFFFFFF).style("Gingerbread", 0xA9683A, 0xFFF3E0).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("propeller", "Propeller cap", 5.5f, Hats::propeller)
                .style("Classic", 0xE8323F, 0x2F7BFF).style("Theme", 0x4ADE80, 0xFFFFFF).style("Pastel", 0xFFB3C8, 0xB5DEFF).style("Pilot", 0x8A6B45, 0xD79A3C).style("Bee", 0xF9C932, 0x33291F)
                .style("Frog", 0x4ADE80, 0x2DAE5E).style("Daisy", 0x8FD3F5, 0xFFD23C).style("Neon", 0x2CF0FF, 0xFF3DBE);
        Wardrobe.hat("space", "Space helmet", 5, Helmets::space)
                .style("White", 0xF1F4FA, 0x4ADE80).style("Orange", 0xF07A28, 0xFFFFFF).style("Black", 0x25262F, 0x2CF0FF).style("Retro", 0xC8372D, 0xF3C64E).style("Alien inside", 0x8F98A8, 0x7CFF5A).style("Frog", 0x4ADE80, 0xDCFFE6);
        Wardrobe.hat("viking", "Viking helmet", 7, Helmets::viking)
                .style("Iron", 0x8A93A3, 0xB87D35).style("Gold", 0xF2B733, 0x8E1C2E).style("Netherite", 0x3B373D, 0xFF8A2E).style("Copper", 0xC9744A, 0xE3D6B8).style("Oxidized", 0x55A78A, 0xCFC4A6).style("Frost", 0x6E8FB8, 0xA5DFFF)
                .style("Theme", 0x4ADE80, 0x4A505E);
        Wardrobe.hat("pirate", "Pirate hat", 6, Hats::pirate)
                .style("Captain", 0x2A2632, 0xF0BE4A).style("Ghost ship", 0x2C5A5E, 0x9CFFF0).style("Royal navy", 0x24427E, 0xF1E3B0).style("Gold", 0xF0B93A, 0x8E1C3A).style("Corsair", 0xA92430, 0xF0BE4A)
                .style("Kraken", 0x2F4A34, 0x8A4FB0).style("Theme", 0x4ADE80, 0x2A2632);
        Wardrobe.hat("cowboy", "Cowboy hat", 5, Hats::cowboy)
                .style("Brown", 0x9A6638, 0xF3C64E).style("Outlaw", 0x2C2B33, 0xC9D1DE).style("White", 0xEFE9DD, 0xE9B83E).style("Sheriff", 0xC79A5E, 0xFFD25A).style("Pink", 0xF58BB8, 0xFFFFFF)
                .style("Farmer", 0xE0BE75, 0xC4202F).style("Neon", 0x1F1D29, 0x4ADE80);
        Wardrobe.hat("sombrero", "Sombrero", 8, Hats::sombrero)
                .style("Fiesta", 0xE6C27A, 0xD8323F).style("Mariachi", 0x25232E, 0xE3B23C).style("Red", 0xD13A34, 0xF4C63C).style("Cactus", 0x3FA35B, 0xF25C9A).style("Night of souls", 0x2A2338, 0xFF7A2E)
                .style("Theme", 0x4ADE80, 0xE6C27A);
        Wardrobe.hat("beanie", "Beanie", 8, Hats::beanie)
                .style("Theme", 0x4ADE80, 0xFFFFFF).style("Rainbow", 0xE8323F, 0x3F8CF0).style("Black red gold", 0x2A2A2E, 0xF7C531).style("Nordic", 0xB3222F, 0xF4F1EA).style("Street", 0x4A4F5C, 0xE9DFC8)
                .style("Frog", 0x4ADE80, 0x17683A).style("Bee", 0xF9C932, 0x33291F).style("Strawberry", 0xE93548, 0x4FB04A).style("Bear", 0x8A5C38, 0xE0B48A);
        Wardrobe.hat("chef", "Chef hat", 8, Hats::chef)
                .style("White", 0xFFFFFF, 0x2B2B33).style("Black", 0x33333D, 0xC4202F).style("Pastry", 0xFFC4DC, 0xE8356F).style("Breakfast", 0xFFFFFF, 0xFFC02E)
                .style("Mouse chef", 0xF6EFE0, 0x9A9AA6).style("Golden", 0xFFD65C, 0xC9811B).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("mushroom", "Mushroom", 6, Toppers::mushroom)
                .style("Red", 0xD0252F, 0xFFF6EA).style("Brown", 0x9A7350, 0xC9A47E).style("Crimson", 0x9B1C2B, 0xFFA63D).style("Warped", 0x17858A, 0xFFA052).style("Glowing", 0x24386E, 0x6FF6FF)
                .style("Mooshroom", 0xB8262C, 0xF3EEE8).style("Fairy house", 0xD0252F, 0xFFE27A);
        Wardrobe.hat("party", "Party hat", 12, Hats::party)
                .style("Theme", 0x4ADE80, 0xFFD23C).style("Birthday", 0xFF7FB2, 0xFFFFFF).style("New year", 0x24222C, 0xF7C531).style("Rainbow", 0xE8323F, 0x3F8CF0).style("Mint", 0x7FE3C4, 0xFFFFFF)
                .style("Creeper", 0x4FBF4A, 0x15331A).style("Ice cream", 0xE9B667, 0xFF9FC6).style("Frog", 0x4ADE80, 0x2FB862);
        Wardrobe.hat("cake", "Birthday cake", 10, Toppers::cake)
                .style("Classic", 0xFFFDF8, 0xD8262F).style("Chocolate", 0x6B3D26, 0xFFF3E0).style("Strawberry", 0xFF9CC2, 0xE2203A).style("Rainbow", 0xE8323F, 0x3F8CF0).style("Frog", 0x5FD97F, 0xDCFFE6).style("Honey", 0xF7B731, 0x33291F)
                .style("Wedding", 0xFFFFFF, 0xF3C64E);
        Wardrobe.hat("nest", "Chick nest", 7, Toppers::nest)
                .style("Chicks", 0xFFD94A, 0xFF8A2B).style("White hens", 0xF8F6F2, 0xD8262F).style("Warm hens", 0xC9803F, 0xF2B632).style("Cold hens", 0x5E7F86, 0xE8AE42).style("Parrots", 0xE2303E, 0x2F86E8).style("Froglets", 0x4ADE80, 0xD9793F)
                .style("Dragon egg", 0x241634, 0xC77BFF);
        Helmets.list();
    }

    // ---------- parts that many hats use ----------

    /** The same picture on all four sides of something square that reaches r out to every side. */
    static void around(Brush b, String[] rows, float x, float y, float r, float s, int... colors) {
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(rows, x, y, r, s, 0, colors).pop();
    }

    /** A square plate, w wide, without its corners: at each of them a square of this size is missing. */
    static void plate(Brush b, float y, float w, float h, float corner, int color) {
        float in = w - corner * 2, z = (w - corner) / 2;
        b.on(0, y, 0, w, h, in, color);
        b.on(0, y, z, in, h, corner, color);
        b.on(0, y, -z, in, h, corner, color);
    }

    /** A square, fluffy ball with its middle at y. */
    static void pompom(Brush b, float y, float w, int color, int shade) {
        float in = w * 0.7f;
        b.skin(FUR).cube(0, y, 0, w, in, in, color).cube(0, y, 0, in, w, in, color).cube(0, y, 0, in, in, w, shade);
    }

    /** A golden bell that hangs with its opening down, its middle at y. */
    static void bell(Brush b, float y, int color, int shade) {
        b.skin(METAL).cube(0, y, 0, 2, 2, 2, color).cube(0, y + 0.1f, 0, 2.25f, 0.5f, 2.25f, shade);
        b.cube(0, y + 0.75f, 0, 1.25f, 1, 1.25f, shade);
    }

    private static final String[] EYE = {"aaaa", "abCa", "abba", "aaaa"};

    /** The two eyes of a frog that stand on y, x away from the middle. They blink. */
    static void frogEyes(Brush b, float t, float x, float y, float z, int skin, int light) {
        boolean blink = fract(t * 0.23f) > 0.965f;
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * x, y, z).skin(GRAIN);
            b.on(0, 0, 0, 2.5f, 2.25f, 2.5f, skin).on(0, 2.1f, 0, 2, 0.5f, 2, light);
            if (blink) b.cube(0, 1.1f, 1.25f, 1.75f, 0.3f, 0.1f, mix(skin, 0, 0.4f));
            else b.skin(SMOOTH).pixels(EYE, -1, 0.15f, 1.3f, 0.5f, 0, 0xF8FFF0, 0x0D2017, 0xFFFFFF);
            b.pop();
        }
        b.skin(GRAIN);
    }

    // ---------- Santa ----------

    /** Cloth, its folds, fur, shade of the fur, pompom, shade of the pompom. */
    private static final int[][] SANTA = {{0xD8202F, 0xA81424, 0xFFFFFF, 0xD3DAE8, 0xFFFFFF, 0xDCE3EF}, {0x35A852, 0x1F7638, 0xE2303E, 0xB01B2A, 0xFFD25A, 0xD9962A},
            {0x57AEEB, 0x3380C4, 0xF4FCFF, 0xBCE2F8, 0xDDF5FF, 0x9FD6F5}, {0xF7C445, 0xCB8A1C, 0xFFF9E8, 0xE6D8B4, 0xFFF9E8, 0xE6D8B4}, {0x30303B, 0x1B1B23, 0x9AA2B3, 0x6B7282, 0xE2303E, 0xA81424},
            {0xF6F2F0, 0xDD2C3B, 0xFFFFFF, 0xD3DAE8, 0x5FD9A0, 0x35A874}, {0xB4713F, 0x8A5430, 0xFFF3E0, 0xE0C9A6, 0xFF6B87, 0xD8456A}};
    private static final String[] HOLLY = {"aaa...aaa", "abba.abba", ".abbcbba.", "..accca..", "...cdc..."}, TUFTS = {"aaa....aa.....aaa...aa", ".a......a......a......", "......................", "...aa......aaa.....aa."},
            ZIGZAG = {".a....a....a....a...", ".a....a....a....a...", "aaa..aaa..aaa..aaa..", "aaaaaaaaaaaaaaaaaaaa"},
            ICING = {"aaaaaaaaaaaaaaaaaaaa", "aa.aaa..aaaa.aa.aaaa", ".a..a....aa...a..aa."}, FLAKE7 = {"A..A..A", ".A.A.A.", "..AAA..", "AAA.AAA", "..AAA..", ".A.A.A.", "A..A..A"};
    /** Width and height of each step of the cloth, and how far the next one turns to the side in degrees; the hat of the elf stands up and only its tip rolls in. */
    private static final float[][] CLOTH = {{10, 2.5f, 6, 0}, {8.75f, 2.5f, 14, -7}, {7.25f, 2.5f, 32, -5}, {5.75f, 2.25f, 42, 18}, {4.5f, 2.75f, 32, 42}, {3.5f, 2.75f, 16, 40}, {2.75f, 2.75f, 6, 30}};

    static void santa(Brush b, float t, Motion m) {
        int[] c = m.style == 7 ? new int[]{m.color, mix(m.color, 0, 0.28f), 0xFFFFFF, 0xD3DAE8, 0xFFFFFF, 0xDCE3EF} : m.palette(SANTA);
        boolean elf = m.style == 1, frost = m.style == 2, gold = m.style == 3, candy = m.style == 5, cookie = m.style == 6;
        b.skin(FUR);
        // the fur is thickest in the middle, so it looks soft
        b.on(0, 5.5f, 0, 10.75f, 0.75f, 10.75f, c[3]);
        b.on(0, 6, 0, 11.5f, 1.75f, 11.5f, c[2]);
        b.on(0, 7.5f, 0, 10.75f, 0.75f, 10.75f, c[2]);
        if (!b.rough) around(b, TUFTS, -5.5f, 5.9f, 5.77f, 0.5f, mix(c[2], c[3], 0.6f));
        // the cloth goes up, falls over to the side and hangs down
        float sway = m.swayX * 12 + 3 * wave(t, 0.3f);
        b.push().move(0, 8, 0);
        for (int i = 0; i < CLOTH.length; i++) {
            float w = CLOTH[i][0], h = CLOTH[i][1];
            b.skin(FUR).on(0, 0, 0, w, h, w, candy && i % 2 == 1 ? c[1] : c[0]);
            if (!candy) b.on(0, 0, 0, w + 0.12f, 0.5f, w + 0.12f, c[1]);
            if (cookie && i % 2 == 0 && i < 4) around(b, ICING, -w / 2, h - 1.5f, w / 2 + 0.03f, w / 20, 0xFFF9F0);
            if (frost && i < 3) around(b, FLAKE7, i % 2 == 0 ? -w * 0.4f : w * 0.05f, 0.35f, w / 2 + 0.03f, 0.3f, 0xEFFBFF);
            if (elf && i == 0) around(b, ZIGZAG, -5, 0, 5.1f, 0.5f, 0xE2303E);
            b.move(0, h - 0.5f, 0).turnZ(-CLOTH[i][elf ? 3 : 2] - sway * i * 0.14f).turnX(-m.swayZ * (2 + i));
        }
        if (elf) bell(b, 1.4f, c[4], c[5]);
        else pompom(b, 1.25f, 3.25f, c[4], c[5]);
        b.pop();
        if (frost) for (int i = 0; i < 12; i++) {
            float h = 0.75f + 1.5f * rnd(i + 5);
            // short ones in front of the eyes
            b.push().turnY(i / 3 * 90).move((i % 3 - 1) * 3.6f, 5.6f, 5.2f).turnX(180);
            b.skin(GEM).taper(0, 0, 0, 0.9f, 0.9f, i < 3 ? Math.min(h, 1) : h, 0.2f, 0.2f, 0xCDEEFF);
            b.pop();
        }
        else if (!elf) b.skin(GRAIN).pixels(HOLLY, -5, 5.6f, 5.95f, 0.5f, 0, 0x1F7638, 0x3FB55C, 0xFF3048, 0xB0142A);
        b.skin(GRAIN);
        if (b.rough) return;
        if (gold) for (int i = 0; i < 6; i++) Props.glint(b, sin(i * 61) * 5.2f, 9 + i, cos(i * 61) * 5.2f, 3, t, i, 0xFFF6C8);
        Props.snow(b, t, 7, 7.4f, 13.4f, 12.6f, 0xFFFFFF, 21);
    }

    // ---------- wizard ----------

    /** Cloth, its folds, band, buckle, and what shines on the cloth. */
    private static final int[][] WIZARD = {{0x3F2DAA, 0x291B78, 0xE0A92E, 0xFFE08A, 0xFFE58C}, {0x8433B0, 0x5C1F82, 0xB9C4DA, 0xF6FAFF, 0xE4EEFF}, {0x332C3D, 0x1F1A27, 0x4F9438, 0xFFCB45, 0xB7AFC4},
            {0xF4F2EA, 0xD2CDBE, 0xE0A92E, 0xFFE08A, 0xF0B93A}, {0x7E1A16, 0x55100F, 0x2C2430, 0xFFB52E, 0xFF8A1E}, {0x3FAE5C, 0x277A3D, 0xE9C25A, 0xFFE9A0, 0xC8F56A}, {0x24203A, 0x151226, 0x4A3B78, 0x62F5E8, 0x62F5E8}};
    private static final String[] STAR5 = {"..A..", "..A..", "AAAAA", ".AAA.", ".A.A."}, STAR3 = {".A.", "AAA", ".A."}, MOON = {"..AAA", ".AA..", "AA...", "AA...", ".AA..", "..AAA"}, BUCKLE = {"aaaaa", "abbba", "abbba", "aaaaa"},
            WEB = {"a.a.a.a", ".aaaaa.", "a..a...", ".a.a...", "..a....", ".a.....", "a......"}, SPOTS = {".aa.", "aaaa", ".aa."}, BLAZE = {"....B.......B...", ".B..B..B....BB..", ".BB.BB.B..B.BB.B", "BABBBAABB.BBBABB", "AAABAAAABBAAAAAB", "AAAAAAAAAAAAAAAA"};
    /** Letters like the ones that float around an enchanting table. */
    static final String[][] GLYPHS = {{"A.A", "..A", "AAA", "...", ".A."}, {"AA.", ".A.", ".AA"}, {"A..", "AAA", "..A", "A.."}, {"AAA", "A..", "A.A"}, {".A.", "A.A", "...", "AAA"}, {"A.A", ".A.", "A..", "A.A"}};
    /** Width and height of each step of the hat, and how it leans to the side, to the back, and turns. */
    private static final float[][] CONE = {{10, 2.75f, 3, -2, 0}, {8.5f, 2.5f, -8, -2, 5}, {7, 2.5f, 9, 2, -8}, {5.5f, 2.25f, -5, -12, 9}, {4.25f, 2.25f, 9, -18, -6}, {3.1f, 2, 12, -20, 5}, {2.1f, 2, 14, -14, 0}};

    static void wizard(Brush b, float t, Motion m) {
        int[] c = m.style == 7 ? new int[]{mix(m.color, 0, 0.18f), mix(m.color, 0, 0.45f), 0xE0A92E, 0xFFE08A, 0xFFFFFF} : m.palette(WIZARD);
        boolean witch = m.style == 2, fire = m.style == 4, frog = m.style == 5, runes = m.style == 6;
        b.push().move(0, 6, 0).turnX(-4);
        // the brim hangs down a little in front and at the back
        b.skin(FUR);
        b.on(0, 0, 0, 16, 0.75f, 12, c[1]);
        for (int i = 0; i < 2; i++) b.push().turnY(i * 180).move(0, 0, 5.75f).turnX(9 + 2 * wave(t, 0.25f)).box(-6, 0.02f, 0, 12, 0.75f, 2.5f, c[1]).pop();
        plate(b, 0.5f, 13, 0.5f, 1.5f, c[0]);
        b.push().move(0, 1, 0);
        for (int i = 0; i < CONE.length; i++) {
            float w = CONE[i][0], h = CONE[i][1];
            b.skin(FUR).on(0, 0, 0, w, h, w, c[0]);
            b.on(0, 0, 0, w + 0.12f, 0.5f, w + 0.12f, c[1]);
            if (i == 0) {
                b.skin(METAL).on(0, 0, 0, w + 0.6f, 1.5f, w + 0.6f, c[2]);
                b.pixels(BUCKLE, -1.25f, -0.25f, 5.35f, 0.5f, 0.3f, c[3], c[1]).skin(SMOOTH);
                if (fire) around(b, BLAZE, -4.8f, 1.5f, 5.04f, 0.6f, 0xFFD23C, 0xF2661B);
            } else if (!b.rough && !witch) for (int k = i % 2; k < 4; k += 2) {
                // stars twinkle one after the other
                int seed = i * 4 + k, light = mix(c[0], c[4], 0.65f + 0.35f * wave(t + rnd(seed) * 3, 0.4f));
                String[] sign = frog ? SPOTS : runes ? GLYPHS[seed % 6] : m.style == 1 && i == 1 ? MOON : i < 4 ? STAR5 : STAR3;
                if (fire && i > 3) continue;
                b.push().turnY(k * 90).pixels(sign, (rnd(seed) - 0.5f) * w * 0.5f - 1, h * 0.25f, w / 2 + 0.07f, Math.min(0.5f, w * 0.09f), 0, light).pop();
            }
            b.move(0, h - 0.4f, 0).turnZ(-CONE[i][2] - m.swayX * 3 * i).turnX(CONE[i][3] - m.swayZ * 1.5f * i).turnY(CONE[i][4]);
        }
        // the tip leans, but its flame goes up
        if (fire && !b.rough) Props.fire(b.turnX(66).turnZ(34), 0, -0.4f, 0, 1.4f, 4, t, 7, Props.FIRE);
        b.pop();
        if (frog) frogEyes(b, t, 2.9f, 0.9f, 6, 0x3FAE5C, 0x7BDC8C);
        if (witch && !b.rough) spider(b, t);
        b.pop();
        b.skin(GRAIN);
        if (b.rough) return;
        if (runes) for (int i = 0; i < 8; i++) {
            // letters float up around the hat
            float p = fract(t * 0.14f + i / 8f), old = b.fade(Math.min(1, hill(p) * 2));
            b.push().turnY(i * 135 + t * 14).pixels(GLYPHS[i % 6], -0.75f, 6 + p * 13, 8.4f - p * 3.5f, 0.5f, 0, 0x62F5E8).pop();
            b.unfade(old);
        }
        for (int i = 0; i < 7; i++) {
            float a = i * 51.4f + t * 40, h = 11 + 3.4f * sin(a * 2 + i * 40);
            Props.glint(b, sin(a) * 7.8f, h, cos(a) * 7.8f, 2.6f, t, i + 60, i % 2 == 0 ? 0xFFFFFF : c[4]);
        }
    }

    /** A web on the brim, and a small spider that lets itself down from it and climbs up again. */
    private static void spider(Brush b, float t) {
        float down = 1.5f + 5.5f * smooth(0.5f + 0.5f * wave(t, 0.09f)), step = 12 * wave(t, 1.6f);
        b.skin(SMOOTH).push().move(-7.9f, 0.8f, 7.2f).turnX(-90).pixels(WEB, 0, 0, 0, 0.75f, 0, 0xC8E8E6F0).pop();
        b.push().move(6.6f, 0, 6.8f).turnY(18 * wave(t, 0.17f));
        b.box(-0.06f, -down, -0.06f, 0.12f, down, 0.12f, 0xD8D8E4);
        b.move(0, -down, 0).skin(FUR).cube(0, 0, 0, 1.4f, 1.4f, 1.2f, 0x3A2F33).cube(0, -1, 0.1f, 1, 0.8f, 1, 0x2A2125);
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.5f, -0.3f, 0).turnZ(s * (38 - i * 38 + (i % 2 == 0 ? step : -step))).cube(s * 0.9f, 0, 0, 1.6f, 0.25f, 0.25f, 0x2A2125).pop();
        }
        b.bright(true).skin(SMOOTH).cube(-0.25f, -1.1f, 0.62f, 0.25f, 0xFF3040).cube(0.25f, -1.1f, 0.62f, 0.25f, 0xFF3040);
        b.bright(false).pop();
    }

    // ---------- magic top hat ----------

    /** Felt, its shine, brim, ribbon, shade of the ribbon. */
    private static final int[][] FELT = {null, {0xF3F1EC, 0xFFFFFF, 0xDAD6CC, 0xE9B83E, 0xB98420}, {0x2F7D6B, 0x4FAE97, 0x215A4D, 0xE8743B, 0xB4501F}, {0x7A4E30, 0xA06C46, 0x55341F, 0x2B1D14, 0x1A110B},
            {0x2A2A33, 0x4C4C5A, 0x1D1D25, 0xD8202F, 0xA81424}, {0x2F9A4A, 0x57C46F, 0x1F6E33, 0x20232B, 0x121419}, {0x2B2450, 0x4A3F80, 0x1B1636, 0x9A5BE0, 0x6D35AE}};
    private static final String[] SILK = {"a..b", "a..b", "a..b", "a..b", "a..b", "a...", "a...", "....", "a..."}, HEARTS = {"b......", ".......", ".bb.bb.", ".bbbbb.", "..bbb..", "...b...", ".......", "......b"},
            PRICE = {"b.bbb...b.bbb", "b.b.b..b..b..", "b.b.b..b..bbb", "b.b.b.b...b.b", "b.bbb.b...bbb"}, CLOVER = {".aa.aa.", "aaababa", ".aabaa.", "aababaa", "aaabaaa", ".aa.ba.", "....b.."}, SNOW = {"aaaaaaaaaaaaaaaaaaaaaaaa", "aaa.aaaaa..aaaaaaa.aaaaa", ".a...aaa....aa.aa...aa.."};

    static void topHat(Brush b, float t, Motion m) {
        int[] c = m.style == 0 ? new int[]{0x26262F, 0x4A4A59, 0x1B1B22, m.color, mix(m.color, 0, 0.35f)} : m.palette(FELT);
        boolean mad = m.style == 2, steam = m.style == 3, snow = m.style == 4, lucky = m.style == 5, night = m.style == 6;
        b.push().move(0, 6, 0).turnZ(-4).turnX(-3);
        // the brim is rolled up at the sides
        plate(b, 0, 13.5f, 0.75f, 1.5f, c[2]);
        for (int s = -1; s <= 1; s += 2) b.on(s * 6.6f, 0.5f, 0, 1, 0.75f, 10, c[0]);
        // the hat is open at the top: four walls that get a little wider, and a floor above the hair
        b.skin(FUR).ring(0.7f, 6, 4.1f, 0.9f, c[0]).ring(6.7f, 1.8f, 4.1f, 1.15f, c[0]).ring(8.4f, 0.4f, 4.1f, 1.4f, c[2]);
        b.on(0, 2.75f, 0, 8.3f, 0.25f, 8.3f, 0x0C0C10);
        b.skin(FUR).on(0, 0.7f, 0, 10.6f, 1.9f, 10.6f, c[3]).on(0, 0.65f, 0, 10.75f, 0.45f, 10.75f, c[4]);
        if (!b.rough) {
            b.skin(SMOOTH);
            around(b, SILK, -4.2f, 2.9f, 5.03f, 0.42f, c[1], mix(c[0], c[1], 0.5f));
            // a bow at the side
            b.push().move(5.3f, 1.7f, -1).turnY(90).skin(FUR);
            for (int s = -1; s <= 1; s += 2) b.push().turnZ(s * 14).cube(s * 1.7f, 0, 0.3f, 2.2f, 2, 0.6f, c[3]).cube(s * 1.9f, 0, 0.62f, 1, 1, 0.1f, c[4]).pop();
            b.cube(0, 0, 0.5f, 1, 1.2f, 0.8f, c[4]).pop().skin(SMOOTH);
        }
        if (steam) goggles(b, t);
        else if (snow) {
            around(b, SNOW, -5.52f, 7.35f, 5.53f, 0.46f, 0xFFFFFF);
            b.skin(GRAIN).pixels(HOLLY, -4.8f, 1.1f, 5.45f, 0.5f, 0, 0x1F7638, 0x3FB55C, 0xFF3048, 0xB0142A);
        } else if (lucky) {
            b.skin(METAL).pixels(BUCKLE, -1.6f, 0.4f, 5.35f, 0.64f, 0.3f, 0xFFD25A, 0x121419);
            b.skin(SMOOTH).push().move(2.9f, 2.2f, 5.5f).turnZ(-14).pixels(CLOVER, -1.6f, 0, 0, 0.45f, 0.15f, 0x5FE07E, 0x1F7638).pop();
        } else if (!night) {
            // a card sticks in the ribbon
            b.push().move(2.6f, 1.2f, 5.45f).turnZ(-13).skin(SMOOTH);
            if (mad) b.box(-2.3f, 0, 0, 4.6f, 2.6f, 0.15f, 0xFFF6DC).pixels(PRICE, -1.95f, 0.55f, 0.17f, 0.3f, 0, 0, 0x3A2A1C);
            else b.box(-1.5f, 0, 0, 3, 3.9f, 0.15f, 0xFFFFFF).pixels(HEARTS, -1.4f, 0.35f, 0.17f, 0.4f, 0, 0, 0xE2202F);
            b.pop();
        }
        b.skin(GRAIN);
        // now and then somebody looks out of the hat: first a little, then he comes up and looks around
        float p = fract(t / 8), up = 0.35f * smooth(part(p, 0.26f, 0.3f)) + 0.65f * smooth(part(p, 0.38f, 0.43f)) - smooth(part(p, 0.76f, 0.81f));
        float look = 26 * smooth(part(p, 0.47f, 0.51f)) - 52 * smooth(part(p, 0.57f, 0.62f)) + 26 * smooth(part(p, 0.68f, 0.72f));
        if (lucky) treasure(b, t);
        else if (up > 0.01f && !steam) {
            b.push().move(0, up * 9.8f - 5, -0.4f).turnY(look);
            if (night) bat(b, t, up);
            else if (snow) snowman(b);
            else if (m.style == 0 && (int) (t / 8) % 2 == 1) {
                b.move(0, 1.9f, 0).size(0.72f);
                Props.frog(b, t, 3, 0.5f * hill(part(p, 0.47f, 0.53f)));
            } else rabbit(b, t, mad ? 0xC79A6B : 0xF6F3F1, mad ? 0xA87B50 : 0xDDD6D6);
            b.pop();
        }
        b.pop();
    }

    private static final String[] BUNNY = {".......", "ab...ab", "aa...aa", "...c...", "..d.d.."};

    /** The upper half of a rabbit, 0 is where its body starts. */
    private static void rabbit(Brush b, float t, int fur, int shade) {
        b.skin(FUR).on(0, 0, -0.4f, 4.5f, 5, 3.5f, shade).on(0, 4.5f, 0.2f, 5, 4, 4.5f, fur);
        b.on(-1.1f, 4.6f, 2.5f, 1.9f, 1.4f, 0.5f, 0xFFFFFF).on(1.1f, 4.6f, 2.5f, 1.9f, 1.4f, 0.5f, 0xFFFFFF);
        for (int s = -1; s <= 1; s += 2) {
            // the ears twitch, one after the other
            float twitch = 10 * wave(t, 3) * hill(part(fract(t * 0.4f + s * 0.2f), 0.8f, 1));
            b.push().move(s * 1.3f, 8.2f, -0.6f).turnZ(-s * (7 + twitch)).turnX(-6);
            b.on(0, 0, 0, 1.75f, 5, 0.9f, fur).on(0, 0.5f, 0.42f, 0.9f, 3.9f, 0.15f, 0xFFB0C0).pop();
            b.on(s * 1.7f, 4, 4.9f, 1.6f, 1, 1.4f, fur);
        }
        b.skin(SMOOTH).pixels(BUNNY, -2.1f, 5, 2.47f, 0.6f, 0, 0x2A1A1E, 0xFFFFFF, 0xFF8FA6, 0xC9B4B4);
        b.on(0, 5.9f, 3, 0.8f, 0.5f, 0.3f, 0xFF8FA6).skin(GRAIN);
    }

    private static final String[] COAL = {"aa..aa", "aa..aa", "......", "a....a", ".aaaa."};

    /** The head of a snowman with a carrot. */
    private static void snowman(Brush b) {
        b.skin(GRAIN).on(0, 0, 0, 4, 4.5f, 4, 0xDCE8F4).on(0, 4, 0, 6, 5, 6, 0xFFFFFF);
        b.skin(SMOOTH).pixels(COAL, -1.8f, 4.9f, 3.03f, 0.6f, 0, 0x22222A);
        b.push().move(0, 6.7f, 3).turnX(90).taper(0, 0, 0, 1, 1, 2.6f, 0.3f, 0.3f, 0xFF8A2B);
        b.pop().skin(GRAIN);
    }

    /** A bat like the ones in the caves. It opens its wings when it is out of the hat: out goes from 0 to 1. */
    private static void bat(Brush b, float t, float out) {
        float flap = 34 * wave(t, 2.6f) * out + 78 * (1 - out);
        b.move(0, 4 + (4 + 0.5f * wave(t, 2.6f)) * out, 0).skin(FUR).cube(0, 0, 0, 3, 3, 3, 0x6B5140).cube(0, -2.4f, 0, 2.2f, 2.4f, 2.2f, 0x503A2C);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 1, 1.4f, 0, 1.2f, 1.6f, 0.6f, 0x6B5140);
            b.push().move(s * 1.2f, -1.4f, 0).turnZ(s * flap).cube(s * 1.8f, 0, -0.2f, 3.2f, 3, 0.25f, 0x3D2B20);
            b.move(s * 3.4f, 0, 0).turnZ(s * flap * 0.7f).cube(s * 1.2f, 0.2f, -0.2f, 2.4f, 2.2f, 0.22f, 0x33231A).pop();
            b.skin(SMOOTH).cube(s * 0.7f, 0.3f, 1.52f, 0.5f, 0.6f, 0.05f, 0x120C08).skin(FUR);
        }
        b.skin(GRAIN);
    }

    /** The hat is full of gold, and now and then a coin jumps out of it and falls back in. */
    private static void treasure(Brush b, float t) {
        b.skin(METAL).on(0, 7, 0, 8.2f, 0.9f, 8.2f, 0xF2B92F).skin(GRAIN);
        b.push().move(-1.6f, 7.8f, 1.2f).turnY(24).cube(0, 0.4f, 0, 3.6f, 1.2f, 1.8f, 0xFFD54A).cube(0, 1.1f, 0, 2.8f, 0.3f, 1.2f, 0xFFF0A0).pop();
        b.push().move(1.9f, 7.8f, -0.6f).turnY(-50).turnZ(10).cube(0, 0.3f, 0, 3.4f, 1.2f, 1.8f, 0xF7C63A).cube(0, 1, 0, 2.6f, 0.3f, 1.2f, 0xFFE27A).pop();
        b.push().move(-1.4f, 8, -2.4f).turnY(40).turnX(30).cube(0, 0.4f, 0, 1.6f, 1.6f, 0.9f, 0x4BE38A).pop();
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.42f + i / 3f), a = 120 * i + 60 * (float) Math.floor(t * 0.42f + i / 3f);
            b.push().move(sin(a) * 2.4f * p, 7.6f + 5.5f * hill(p), cos(a) * 2.4f * p).turnY(a + t * 200).skin(METAL).cube(0, 0, 0, 1.8f, 1.8f, 0.4f, 0xFFD54A).cube(0, 0, 0, 0.8f, 0.8f, 0.5f, 0xD9962A).pop();
        }
        b.skin(GRAIN);
    }

    /** Brass goggles, a gear that turns, and a pipe that blows off steam. */
    private static void goggles(Brush b, float t) {
        int brass = 0xD79A3C, light = 0xF5CC74;
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.4f, 1.9f, 5.2f);
            b.cube(0, 0, 0.5f, 3.6f, 2.4f, 1, brass).cube(0, 0, 0.5f, 2.4f, 3.6f, 1.02f, brass).cube(0, 0, 0.75f, 2.4f, 2.4f, 0.9f, 0x3A2414);
            b.bright(true).skin(SMOOTH).cube(0, 0, 1, 1.8f, 1.8f, 0.6f, 0x3FC6C0).cube(-0.4f, 0.4f, 1.3f, 0.6f, 0.6f, 0.06f, 0xD8FFFC);
            b.bright(false).skin(METAL).pop();
        }
        b.cube(0, 1.9f, 5.7f, 1.2f, 0.8f, 0.7f, light);
        b.push().move(5.1f, 5, 1).turnY(90).turnZ(t * 40);
        for (int i = 0; i < 4; i++) b.push().turnZ(i * 45).cube(0, 0, 0.2f, 4, 0.9f, 0.5f - i * 0.02f, brass).pop();
        b.cube(0, 0, 0.3f, 2, 2, 0.7f, light).cube(0, 0, 0.5f, 0.8f, 0.8f, 0.5f, 0x3A2414).pop();
        b.on(-5.7f, 2.4f, -2.4f, 1.6f, 8.5f, 1.6f, brass).on(-5.7f, 10.4f, -2.4f, 2.2f, 0.8f, 2.2f, light);
        if (b.rough) return;
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.35f + i / 4f), old = b.fade(1 - p);
            b.skin(SMOOTH).push().move(-5.7f + 0.6f * wave(t + i, 0.4f), 11.4f + p * 5, -2.4f).turnY(i * 40 + t * 20).cube(0, 0, 0, 0.8f + p * 1.6f, 0xEDEFF4).pop();
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- beanie ----------

    /** The fold, its ribs, four rows of the wool from the bottom to the top, the pompom and its shade. */
    private static final int[][] WOOL = {null, {0xE8323F, 0xB51F2C, 0xF58B2B, 0xF7D23E, 0x46C566, 0x3F8CF0, 0x9A5BE0, 0x7840BC}, {0xF7C531, 0xD49E1B, 0xF7C531, 0xD8202F, 0xD8202F, 0x2A2A2E, 0x2A2A2E, 0x18181B},
            {0xF4F1EA, 0xD0CABD, 0xB3222F, 0xB3222F, 0xF4F1EA, 0xB3222F, 0xF4F1EA, 0xD0CABD}, {0x4A4F5C, 0x373B46, 0x535967, 0x4A4F5C, 0x535967, 0x4A4F5C, 0, 0}, {0x4ADE80, 0x2DAE5E, 0x4ADE80, 0x43CF76, 0x4ADE80, 0x43CF76, 0, 0},
            {0x33291F, 0x211A13, 0xF9C932, 0x33291F, 0xF9C932, 0xF9C932, 0, 0}, {0xE93548, 0xC02235, 0xE93548, 0xE02C40, 0xE93548, 0xE02C40, 0, 0}, {0x8A5C38, 0x6D4527, 0x94643E, 0x8A5C38, 0x94643E, 0x8A5C38, 0, 0}};
    private static final String[] RIBS = {"a.a.a.a.a.a.a.a.a.a.a", "a.a.a.a.a.a.a.a.a.a.a", "a.a.a.a.a.a.a.a.a.a.a", "a.a.a.a.a.a.a.a.a.a.a"}, SMILE = {"a........a", ".a......a.", "..aaaaaa.."},
            STITCH = {"..b...b...b...b...b..", ".bbb.bbb.bbb.bbb.bbb.", "..b...b...b...b...b.."}, SEEDS = {"a.....a.....a", ".............", "...a.....a..."}, LABEL = {".aa.aa.", "abaaaba", "aaaaaaa", "abbbbba", ".aaaaa."};
    /** Width and height of the rows of wool. */
    private static final float[][] ROWS = {{10.4f, 1.75f}, {9.5f, 1.25f}, {8, 1}, {5.5f, 0.75f}};

    static void beanie(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 0 ? new int[]{mix(k, 0, 0.25f), mix(k, 0, 0.45f), k, mix(k, 0xFFFFFF, 0.25f), k, mix(k, 0xFFFFFF, 0.25f), 0xFFFFFF, 0xDCE3EF} : m.palette(WOOL);
        boolean nordic = m.style == 3, street = m.style == 4, frog = m.style == 5, bee = m.style == 6, berry = m.style == 7, bear = m.style == 8;
        // the pattern of straw looks like knitted wool, too
        b.skin(STRAW);
        b.on(0, 5.5f, 0, 10.75f, 3, 10.75f, c[1]).on(0, 5.9f, 0, 11.25f, 2.2f, 11.25f, c[0]);
        float y = 8.5f;
        for (int i = 0; i < 4; i++) {
            // the long one hangs down at the back
            float w = ROWS[i][0], h = ROWS[i][1], back = street ? -1.4f * i : 0;
            b.on(0, y - (street ? 0.3f * i : 0), back, w, h, w, c[2 + i]);
            if (i == 0 && nordic) around(b, STITCH, -5.25f, 8.6f, 5.23f, 0.5f, 0, 0xF4F1EA);
            if (berry && i < 3) around(b, SEEDS, -w * 0.38f, y + 0.1f, w / 2 + 0.03f, w * 0.06f, 0xFFE27A);
            b.skin(STRAW);
            y += h;
        }
        if (!b.rough) around(b, RIBS, -5.25f, 6, 5.66f, 0.5f, c[1]);
        if (street) b.push().skin(SMOOTH).move(2.6f, 5.9f, 5.7f).box(-1.7f, 0.1f, 0, 3.4f, 2, 0.15f, 0xE9DFC8).pixels(LABEL, -1.05f, 0.35f, 0.17f, 0.3f, 0, 0x3FAE5C, 0x17351F).pop();
        else if (frog) {
            frogEyes(b, t, 2.9f, 11.3f, 2.6f, 0x4ADE80, 0x8CF7B2);
            b.skin(SMOOTH).pixels(SMILE, -2.5f, 5.95f, 5.7f, 0.5f, 0, 0x17683A);
        } else if (bear) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 4.1f, 12.4f, 0.5f).turnZ(-s * 18).skin(FUR).cube(0, 0.6f, 0, 3.5f, 2.5f, 1.4f, c[0]).cube(0, 0.6f, 0, 2.5f, 3.5f, 1.38f, c[0]).cube(0, 0.4f, 0.7f, 1.9f, 1.9f, 0.2f, 0xE0B48A).pop();
        }
        else if (bee) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.6f, y - 0.3f, 1.5f).turnZ(-s * (14 + 4 * wave(t + s, 0.6f) + m.swayX * s * 14)).turnX(8 - m.swayZ * 16).skin(SMOOTH);
            b.on(0, 0, 0, 0.5f, 2.6f, 0.5f, 0x33291F).cube(0, 3, 0, 1.4f, 0x33291F).pop();
        }
        else if (berry) {
            b.skin(GRAIN).on(0, y, 0, 1, 1.75f, 1, 0x5B9A3A);
            for (int i = 0; i < 4; i++) b.push().move(0, y + 0.15f, 0).turnY(i * 90 + 20).turnX(15).box(-1.2f, 0, 0.3f, 2.4f, 0.5f, 3.4f, i % 2 == 0 ? 0x4FB04A : 0x3E9440).pop();
        } else b.push().move(m.swayX * 0.8f, y, -m.swayZ * 0.8f).turnZ(-m.swayX * 16 - 4 * wave(t, 0.7f) * m.speed).turnX(-m.swayZ * 12);
        if (c[6] != 0) {
            pompom(b, 1.4f, 3.5f, c[6], c[7]);
            b.pop();
        }
        if (nordic) for (int s = -1; s <= 1; s += 2) {
            // flaps over the ears with plaits that swing
            b.skin(STRAW).on(s * 4.9f, 2.5f, -0.4f, 0.9f, 3.4f, 4.5f, c[0]).on(s * 4.95f, 1.6f, -0.4f, 0.8f, 1.2f, 2.5f, c[2]);
            b.push().move(s * 5, 1.8f, -0.4f);
            for (int i = 0; i < 4; i++) {
                b.turnX(5 * wave(t - i * 0.15f, 0.6f) - m.swayZ * 10).turnZ(-m.swayX * 8);
                b.skin(SMOOTH).on(0, -1.5f, 0, 0.9f - i % 2 * 0.2f, 1.6f, 0.9f - i % 2 * 0.2f, i % 2 == 0 ? c[2] : c[0]).move(0, -1.4f, 0);
            }
            pompom(b, -0.5f, 1.6f, c[6], c[7]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    // ---------- party hat ----------

    /** Four colors that wind up to the tip. */
    private static final int[][] PAPER = {null, {0xFF7FB2, 0xFFFFFF, 0xFF7FB2, 0xFFE45E}, {0x24222C, 0xF7C531, 0x24222C, 0xFFF0B0}, {0xE8323F, 0xFFFFFF, 0xFFD23C, 0x3F8CF0}, {0x7FE3C4, 0xFFFFFF, 0x7FE3C4, 0xFFFFFF}, {0x4FBF4A, 0x3E9E3C, 0x6BD460, 0x348A34}, {0xE9B667, 0xD69A48, 0xE9B667, 0xD69A48}, {0x4ADE80, 0x2FB862, 0x4ADE80, 0x2FB862}};
    private static final String[] DOT = {"a"}, FACE = {".aa..aa.", ".aa..aa.", "...aa...", "..aaaa..", "..aaaa..", "..a..a.."}, WAFFLE = {"a...a...a...a...a...a", ".a.a.a.a.a.a.a.a.a.a.", "..a...a...a...a...a.."};

    static void party(Brush b, float t, Motion m) {
        boolean rainbow = m.style == 3, creeper = m.style == 5, ice = m.style == 6, frog = m.style == 7;
        int[] c = m.style == 0 ? new int[]{m.color, 0xFFFFFF, 0xFFD23C, 0xFF5C9A} : m.palette(PAPER);
        b.push().move(0, 7, 0).turnZ(-5).turnX(-3);
        b.skin(SMOOTH);
        int steps = 7;
        for (int i = 0; i < steps; i++) {
            float w = 9.75f - i * 1.3f, y = i * 1.6f;
            b.on(0, y, 0, w, 1.6f, w, rainbow ? hue(i / 7f) : c[i % 4]);
            // every side has two colors that move on by one with every step, so the stripes go up in a spiral
            if (!b.rough && !rainbow) for (int k = 0; k < 8; k++) {
                b.push().turnY(k / 2 * 90).move(k % 2 == 0 ? -w / 2 : 0, y, w / 2 + 0.03f).size(w / 2, 1.6f, 1).pixels(DOT, 0, 0, 0, 1, 0, c[(k + i) % 4]).pop();
            }
        }
        if (ice) scoop(b, t);
        else {
            // paper balls at the edge
            b.skin(FUR).on(0, -0.3f, 0, 10.5f, 0.8f, 10.5f, c[1]);
            if (!b.rough) for (int i = 0; i < 12; i++) {
                b.push().turnY(i / 3 * 90).cube((i % 3 - 1) * 3.5f + 1.7f, 0.1f, 5.2f, 1.25f, i % 2 == 0 ? c[2] : c[3]).pop();
            }
        }
        if (creeper) b.skin(SMOOTH).pixels(FACE, -3, 0.75f, 4.97f, 0.75f, 0, 0x15331A);
        if (frog) frogEyes(b, t, 2.4f, 2.9f, 3, 0x4ADE80, 0x8CF7B2);
        b.push().move(0, steps * 1.6f - 0.6f, 0).turnY(t * 40);
        if (!ice) {
            pompom(b, 0.9f, 2.4f, c[1], c[2]);
            b.skin(SMOOTH);
            for (int i = 0; i < (b.rough ? 0 : 8); i++) b.push().move(0, 1, 0).turnY(i * 45).turnX(-20 - i % 2 * 40).on(0, 0.6f, 0, 0.6f, 2.2f, 0.15f, rainbow ? hue(i / 8f) : c[i % 4]).pop();
        }
        b.pop();
        if (!b.rough && !ice) confetti(b, t, m.style == 2 || creeper ? c : null);
        b.pop();
        b.skin(SMOOTH);
        // the rubber band under the chin
        for (int s = -1; s <= 1; s += 2) b.box(s * 4.62f - 0.1f, -0.2f, 0.5f, 0.2f, 7.2f, 0.25f, 0xF4F4F4);
        b.box(-4.7f, -0.35f, 0.5f, 9.4f, 0.2f, 0.25f, 0xF4F4F4).skin(GRAIN);
    }

    /** Paper that jumps out of the tip of a party hat, in all colors or in the ones of the hat. */
    private static void confetti(Brush b, float t, int[] colors) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 14; i++) {
            float p = fract(t * 0.45f + rnd(i + 11)), a = rnd(i + 31) * 360, r = p * (3 + 5 * rnd(i + 51)), y = 11.6f + 9 * p - 16 * p * p, old = b.fade(Math.min(1, (1 - p) * 3));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(t * 300 + i * 40).turnX(t * 220 + i * 70);
            b.cube(0, 0, 0, 0.75f, 0.12f, 0.5f, colors == null ? hue(rnd(i + 71)) : colors[1 + i % 3]).pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** Somebody has dropped an ice cream on the head: it melts, and a drop runs down now and then. */
    private static void scoop(Brush b, float t) {
        int pink = 0xFF9FC6, light = 0xFFC2DC;
        b.skin(SMOOTH);
        plate(b, -1, 11.5f, 2.25f, 1, pink);
        plate(b, 1.2f, 10.5f, 1, 1.25f, light);
        for (int i = 0; i < 12; i++) {
            float h = 0.8f + 2.4f * rnd(i + 3);
            if (i < 3) h = Math.min(h, 1);
            b.push().turnY(i / 3 * 90).on((i % 3 - 1) * 3.4f + rnd(i) - 0.5f, -0.9f - h, 5.1f, 1.5f, h, 1, pink).pop();
        }
        if (b.rough) return;
        for (int i = 0; i < 20; i++) b.push().turnY(i / 5 * 90).move((i % 5 - 2) * 2 + rnd(i + 40), -0.6f + 1.5f * rnd(i + 60), 5.78f).turnZ(rnd(i) * 180).cube(0, 0, 0, 0.9f, 0.3f, 0.12f, hue(rnd(i + 80))).pop();
        float p = fract(t * 0.25f);
        b.cube(3.4f, -2.5f - 7 * in(p), 5.4f, 0.7f, 0.9f * Math.min(1, (1 - p) * 8), 0.7f, pink);
    }

    // ---------- chef hat ----------

    /** Cloth, its shade, the band, and the picture on it. */
    private static final int[][] LINEN = {{0xFFFFFF, 0xE3E7F0, 0xF1F3F8, 0x2B2B33}, {0x33333D, 0x24242C, 0xC4202F, 0xFFFFFF}, {0xFFC4DC, 0xF7A3C6, 0xFFF3E6, 0xE8356F}, {0x86C3E8, 0x68A5D0, 0xFFFFFF, 0xFFFFFF}, {0xF6EFE0, 0xDCCFB4, 0x8A5C38, 0xF6EFE0}, {0xFFD65C, 0xE3A72E, 0xFFF3C4, 0xC9811B}, null};
    private static final String[] PLEATS = {"a...a...a...a...a...a"}, CUTLERY = {"a.a.aa", "a.a.aa", "aaa.aa", ".a..a.", ".a..a.", ".a..a."};
    /** The puffs: x, z, width and height of each. */
    private static final float[][] PUFFS = {{-3.6f, 3.5f, 4.25f, 3.5f}, {3.5f, 3.6f, 4.5f, 4}, {3.6f, -3.5f, 4.25f, 3.25f}, {-3.5f, -3.6f, 4.5f, 4}, {0, 4.1f, 4, 4.25f}, {4.1f, 0.1f, 4, 3.5f}, {-0.1f, -4.1f, 4, 4.5f}, {-4.1f, 0, 4, 4.5f}, {-1.4f, -1.2f, 5.5f, 5.75f}, {1.5f, 1.3f, 5, 5.25f}};

    static void chef(Brush b, float t, Motion m) {
        int[] c = m.style == 6 ? new int[]{0xFFFFFF, 0xE3E7F0, m.color, 0xFFFFFF} : m.palette(LINEN);
        boolean pastry = m.style == 2, breakfast = m.style == 3, mouse = m.style == 4;
        b.push().move(0, 5.5f, 0).turnZ(2).turnX(-2);
        b.skin(SMOOTH).on(0, 0, 0, 10.75f, 1.25f, 10.75f, c[2]).on(0, 1.2f, 0, 10.4f, 3, 10.4f, c[0]);
        if (!b.rough) {
            for (int i = 0; i < 4; i++) for (int k = 0; k < 6; k++) b.push().turnY(i * 90).move(-4.6f + k * 1.75f, 1.3f, 5.23f).size(0.5f, 2.8f, 1).pixels(DOT, 0, 0, 0, 1, 0, c[1]).pop();
            b.pixels(CUTLERY, -1.5f, 1.2f, 5.28f, 0.5f, 0, c[3]);
        }
        // the soft top wobbles
        for (int i = b.rough ? 5 : 0; i < PUFFS.length; i++) {
            float[] p = PUFFS[i];
            float w = p[2] + 0.2f * wave(t + i * 0.37f, 0.4f), h = p[3] + 0.25f * wave(t + i * 0.3f, 0.5f);
            b.skin(SMOOTH).on(p[0] + m.swayX * 0.8f, 4, p[1] - m.swayZ * 0.8f, w, h, w, mix(c[0], c[1], i % 3 * 0.35f));
        }
        b.on(0, 3.9f, 0, 9.5f, 0.6f, 9.5f, c[1]);
        if (pastry) sprinkles(b);
        if (breakfast) {
            // a fried egg
            b.on(0.4f, 9.6f, 0.4f, 7, 0.5f, 5, 0xFFFFFF).on(0.2f, 9.58f, 0.6f, 5, 0.5f, 7, 0xFFFFFF).on(0.6f, 10, 0.4f, 3, 1.1f, 3, 0xFFC02E).on(0.2f, 11.05f, 0.8f, 0.9f, 0.12f, 0.9f, 0xFFF1B8);
        }
        if (mouse) mouse(b, t);
        b.pop();
        if (!b.rough) for (int i = 0; i < 3; i++) {
            // it smells good
            float p = fract(t * 0.3f + i / 3f), old = b.fade(hill(p) * 0.6f);
            b.bright(true);
            b.push().move((i - 1) * 2.6f + 0.8f * wave(t + i, 0.5f), 15.5f + p * 5, 0).turnY(i * 40).cube(0, 0, 0, 0.6f + p * 0.9f, 0xFFFFFF).pop();
            b.bright(false).unfade(old);
        }
        b.skin(GRAIN);
    }

    /** Sprinkles and a cherry for a hat like a cupcake. */
    private static void sprinkles(Brush b) {
        for (int i = 0; i < (b.rough ? 6 : 16); i++) {
            float[] p = PUFFS[i % 10];
            float a = rnd(i + 7) * 360;
            b.push().move(p[0] + sin(a) * p[2] * 0.4f, 4.1f + p[3], p[1] + cos(a) * p[2] * 0.4f).turnY(a * 3).cube(0, 0, 0, 1, 0.35f, 0.35f, hue(rnd(i + 90))).pop();
        }
        b.on(0.3f, 9.6f, 0.2f, 2.4f, 2.2f, 2.4f, 0xE2203A).cube(0.8f, 11.2f, 1.45f, 0.5f, 0.5f, 0.1f, 0xFFB9C4).push().move(0.3f, 11.7f, 0.2f).turnZ(-18).on(0, 0, 0, 0.4f, 2, 0.4f, 0x4E8F38).pop();
    }

    /** A mouse lives under the hat. It lifts the front a little and looks out. */
    private static void mouse(Brush b, float t) {
        float p = fract(t / 6), up = smooth(part(p, 0.3f, 0.36f)) - smooth(part(p, 0.8f, 0.86f));
        b.push().move(-2.6f, 6.2f + up * 2.4f, 4.6f).turnY(18 * wave(t, 0.3f)).skin(FUR);
        b.on(0, 0, 0, 2.6f, 2.2f, 2.8f, 0x9A9AA6).cube(0, 0.7f, 1.7f, 1.2f, 1, 1, 0xB4B4C0).cube(0, 1, 2.3f, 0.5f, 0.5f, 0.4f, 0xFF8FA6);
        for (int s = -1; s <= 1; s += 2) b.on(s * 1.3f, 1.7f, -0.3f, 1.5f, 1.5f, 0.5f, 0x9A9AA6).on(s * 1.3f, 1.95f, 0, 0.9f, 0.9f, 0.1f, 0xFFB0C0).cube(s * 0.75f, 1.4f, 1.45f, 0.45f, 0.5f, 0.1f, 0x17131A);
        b.pop().skin(GRAIN);
    }

    // ---------- propeller cap ----------

    /** Four colors of the cap, its edge, and two colors of the propeller. */
    private static final int[][] CAP = {{0xE8323F, 0x2F7BFF, 0xFFD23C, 0x34C96B, 0xB01F2C, 0xE8323F, 0xFFD23C}, null, {0xFFB3C8, 0xB5DEFF, 0xFFF0B0, 0xBFF0CB, 0xF592AE, 0xFFB3C8, 0xB5DEFF}, {0x8A6B45, 0x7C5F3C, 0x8A6B45, 0x7C5F3C, 0x553F27, 0xC8CFDB, 0x9AA3B3},
            {0xF9C932, 0x33291F, 0xF9C932, 0x33291F, 0x211A13, 0xA0E4F4FF, 0xA0E4F4FF}, {0x4ADE80, 0x43CF76, 0x4ADE80, 0x43CF76, 0x2DAE5E, 0x3E9A4C, 0x63C46E}, {0x8FD3F5, 0xA5DDF8, 0x8FD3F5, 0xA5DDF8, 0x5FB0DC, 0xFFFFFF, 0xF1F1F6}, {0x23232D, 0x2B2B37, 0x23232D, 0x2B2B37, 0x15151C, 0x2CF0FF, 0xFF3DBE}};
    /** Half the width and the height of the steps of the cap. */
    private static final float[][] DOME = {{5.2f, 2.75f}, {4.5f, 1.25f}, {3.25f, 1}, {1.75f, 0.5f}};

    static void propeller(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 1 ? new int[]{k, 0xFFFFFF, k, 0xFFFFFF, mix(k, 0, 0.35f), k, 0xFFFFFF} : m.palette(CAP);
        boolean pilot = m.style == 3, bee = m.style == 4, frog = m.style == 5, daisy = m.style == 6, neon = m.style == 7;
        b.skin(FUR).on(0, 5.5f, 0, 10.8f, 0.75f, 10.8f, c[4]);
        float y = 6;
        for (float[] step : DOME) {
            for (int i = 0; i < 4; i++) b.push().turnY(i * 90).box(0, y, 0, step[0], step[1], step[0], c[i]).pop();
            y += step[1];
        }
        // the peak of the cap
        b.push().move(0, 6.1f, 5).turnX(4);
        b.box(-4.5f, 0, 0, 9, 0.75f, 3.5f, c[0]).box(-3.5f, 0.01f, 3.5f, 7, 0.75f, 1, c[0]).box(-4, -0.2f, 0, 8, 0.4f, 4.1f, c[4]).pop();
        if (neon) {
            b.bright(true).skin(SMOOTH).on(0, 6.1f, 0, 10.9f, 0.3f, 10.9f, c[5]);
            b.push().move(0, 6.1f, 5).turnX(4).box(-3.5f, 0.3f, 4.45f, 7, 0.3f, 0.12f, c[6]).pop().bright(false);
        }
        if (pilot) {
            // goggles pushed up on the cap
            b.skin(METAL);
            for (int s = -1; s <= 1; s += 2) b.on(s * 2.2f, 6.75f, 5.4f, 3.6f, 2.4f, 1, 0xD79A3C).bright(true).skin(SMOOTH).on(s * 2.2f, 7.15f, 5.95f, 2.6f, 1.6f, 0.1f, 0x9BE8FF).bright(false).skin(METAL);
            b.skin(FUR).on(0, 7.4f, 0, 10.7f, 1, 10.7f, 0x33261A);
        }
        if (frog) frogEyes(b, t, 2.9f, 8, 3.8f, 0x4ADE80, 0x8CF7B2);
        b.skin(daisy ? GRAIN : METAL);
        b.on(0, y, 0, 1.5f, 0.4f, 1.5f, c[4]).on(0, y, 0, 0.75f, 1.8f, 0.75f, daisy || frog ? 0x4E9A45 : 0xD9DEE8);
        b.push().move(0, y + 1.6f, 0).turnY(-m.beats * 420);
        blades(b, t, m.style, c[5], c[6]);
        b.pop();
        b.skin(GRAIN);
    }

    /** What turns on the cap: two blades, or four of metal, wings, a flower or light. */
    private static void blades(Brush b, float t, int style, int one, int two) {
        boolean bee = style == 4, daisy = style == 6, neon = style == 7;
        int n = style == 3 || bee ? 4 : daisy ? 6 : neon ? 3 : 2;
        for (int i = 0; i < n; i++) {
            int color = i % 2 == 0 ? one : two;
            b.push().turnY(i * 360f / n);
            if (daisy) b.turnZ(8).box(0.8f, 0.2f, -1.1f, 3.6f, 0.4f, 2.2f, color).box(4.4f, 0.21f, -0.7f, 0.5f, 0.38f, 1.4f, color);
            else if (neon) b.bright(true).skin(SMOOTH).box(0.5f, 0.2f, -0.4f, 5.2f, 0.3f, 0.8f, i == 0 ? one : i == 1 ? two : 0xFFF04A).bright(false);
            else {
                b.turnX(16).box(0.4f, 0.2f, -0.9f, 5.1f, 0.35f, 1.8f, color);
                if (!bee) b.box(5.5f, 0.15f, -0.9f, 0.7f, 0.45f, 1.8f, style == 3 ? 0xE8A33A : 0xFFFFFF);
            }
            b.pop();
        }
        b.on(0, 0, 0, 1.4f, 0.9f, 1.4f, daisy ? 0xFFD23C : bee ? 0x33291F : 0xF4F6FA);
        if (daisy) b.on(0, 0.3f, 0, 2.4f, 0.75f, 2.4f, 0xFFD23C);
        if (!neon || b.rough) return;
        // the tips leave a ring of light behind
        b.light(true);
        b.disc(24, 0.35f, 3.4f, 0x012CF0FF, 5.6f, 0x502CF0FF);
        b.light(false);
    }

    // ---------- cowboy hat ----------

    /** Leather, its dark and its light side, the band, metal. */
    private static final int[][] LEATHER = {{0x9A6638, 0x7A4E2A, 0xB57E4C, 0x3A2312, 0xF3C64E}, {0x2C2B33, 0x1D1C23, 0x43424E, 0x5A1D22, 0xC9D1DE}, {0xEFE9DD, 0xCFC7B6, 0xFFFFFF, 0x8A5C34, 0xE9B83E}, {0xC79A5E, 0xA17843, 0xDDB478, 0x4A2E18, 0xFFD25A},
            {0xF58BB8, 0xD9649A, 0xFFB3D3, 0xFFFFFF, 0xFFF0F6}, {0xE0BE75, 0xBE9850, 0xF0D595, 0xC4202F, 0xE0BE75}, {0x1F1D29, 0x15131D, 0x2C2A3A, 0x15131D, 0xFFFFFF}};
    private static final String[] BADGE = {"...b...", "...a...", "b.aaa.b", ".aacaa.", "..aaa..", ".aa.aa.", "b.....b"}, LOVE = {".aa.aa.", "abaaaaa", "aaaaaaa", ".aaaaa.", "..aaa..", "...a..."};

    static void cowboy(Brush b, float t, Motion m) {
        int[] c = m.palette(LEATHER);
        boolean outlaw = m.style == 1, sheriff = m.style == 3, pink = m.style == 4, farmer = m.style == 5, neon = m.style == 6;
        b.push().move(0, 5.9f, 0).turnX(-3);
        b.skin(farmer ? STRAW : GRAIN);
        // the brim: flat in the middle, hanging in front and at the back, and rolled up at the sides in three steps
        b.on(0, 0, 0, 11, 0.75f, 13, c[0]);
        for (int i = 0; i < 2; i++) {
            b.push().turnY(i * 180).move(0, 0, 6.4f).turnX(11);
            b.box(-5.5f, 0.01f, 0, 11, 0.75f, 1.5f, c[0]).box(-4, 0.02f, 1.5f, 8, 0.72f, 1, c[1]).pop();
        }
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 6.25f, 0.4f, 0, 1.6f, 0.75f, 14, c[0]).on(s * 7.4f, 1.1f, 0, 1.2f, 1, 11.5f, c[0]).on(s * 8.1f, 1.9f, 0, 0.8f, 1.4f, 8.5f, c[1]);
            if (neon) b.bright(true).skin(SMOOTH).on(s * 8.1f, 3.25f, 0, 0.9f, 0.25f, 8.6f, m.color).on(s * 7.4f, 2.05f, 5, 1.1f, 0.2f, 1.5f, m.color).on(s * 7.4f, 2.05f, -5, 1.1f, 0.2f, 1.5f, m.color).bright(false).skin(GRAIN);
        }
        // the crown gets narrower, with a fold on top between two ridges
        b.on(0, 0.6f, 0, 10, 3.2f, 10.75f, c[0]).on(0, 3.8f, 0, 9, 1.9f, 10, c[0]);
        b.on(0, 5.6f, 0, 2.5f, 0.35f, 8.5f, c[1]);
        for (int s = -1; s <= 1; s += 2) b.on(s * 2.6f, 5.6f, -0.3f, 3, 1.25f, 8.75f, c[2]).on(s * 2.1f, 6.7f, -0.6f, 1.75f, 0.5f, 7, c[2]);
        b.on(0, 5.6f, 3.9f, 2.6f, 0.9f, 1.2f, c[2]);
        b.skin(pink ? FUR : WOOD).on(0, 0.7f, 0, 10.4f, 1.4f, 11.15f, neon ? 0x0D0C12 : c[3]);
        if (neon) b.bright(true).skin(SMOOTH).on(0, 1.2f, 0, 10.5f, 0.4f, 11.25f, m.color).bright(false);
        b.skin(METAL);
        if (outlaw && !b.rough) for (int i = 0; i < 12; i++) b.push().turnY(i / 3 * 90).cube((i % 3 - 1) * 3, 1.4f, i / 3 % 2 == 0 ? 5.6f : 5.25f, 0.9f, 0.9f, 0.3f, c[4]).pop();
        b.push().move(0, 1.6f, 5.75f);
        if (pink) b.skin(SMOOTH).pixels(LOVE, -1.75f, -1.2f, 0, 0.5f, 0.3f, 0xF0336F, 0xFFFFFF);
        else if (farmer) wheat(b, t, m);
        else if (!neon && !outlaw) b.pixels(BADGE, sheriff ? -2.1f : -1.6f, -1.4f, 0, sheriff ? 0.6f : 0.45f, 0.3f, c[4], 0xFFF3C0, 0xB9842A);
        b.pop();
        if (!b.rough) stitches(b, neon ? m.color : pink ? 0xFFFFFF : c[2], neon);
        b.pop();
        if (!neon && !farmer && !b.rough) Props.glint(b, 0.6f, 8, 6.9f, 3, t, 12, 0xFFFFFF);
        b.skin(GRAIN);
    }

    /** A seam that runs along the front and the back of the brim. */
    private static void stitches(Brush b, int color, boolean shine) {
        b.bright(shine).skin(SMOOTH);
        for (int i = 0; i < 12; i++) b.push().turnY(i / 6 * 180).move((i % 6 - 2.5f) * 1.7f, 0.78f, 6.1f).turnX(-90).size(0.9f, 0.25f, 1).pixels(DOT, 0, 0, 0, 1, 0, color).pop();
        b.bright(false);
    }

    /** Ears of wheat in the band of a straw hat; they nod in the wind. */
    private static void wheat(Brush b, float t, Motion m) {
        b.skin(GRAIN);
        for (int i = 0; i < 3; i++) {
            b.push().move(2.2f + i * 0.7f, -0.6f, 0.1f).turnZ(-14 - i * 13 + 4 * wave(t + i * 0.3f, 0.35f) - m.swayX * 10);
            b.on(0, 0, 0, 0.3f, 3.2f, 0.3f, 0xC79A3C);
            for (int k = 0; k < 3; k++) b.on(0, 3 + k * 0.8f, 0, 1.1f - k * 0.2f, 0.7f, 0.6f, k % 2 == 0 ? 0xF2CB55 : 0xD9AC3C);
            b.pop();
        }
    }

    // ---------- sombrero and ronin hat: circles out of pixels ----------

    /** A circle that is d pixels wide, in one color, with an empty circle in the middle. */
    static String[] disc(int d, int hole) {
        String[] rows = new String[d];
        for (int y = 0; y < d; y++) {
            StringBuilder s = new StringBuilder();
            for (int x = 0; x < d; x++) {
                double r = Math.hypot(x + 0.5 - d / 2.0, y + 0.5 - d / 2.0);
                s.append(r < d / 2.0 + 0.1 && r > hole / 2.0 ? 'a' : '.');
            }
            rows[y] = s.toString();
        }
        return rows;
    }

    /** A lying circle of pixels, w wide, that stands on y. */
    static void round(Brush b, String[] disc, float y, float w, float h, int color) {
        b.push().move(0, y, 0).turnX(-90).pixels(disc, -w / 2, -w / 2, 0, w / disc.length, h, color).pop();
    }

    private static final String[][] DISCS = {disc(20, 0), disc(17, 0), disc(14, 0), disc(11, 0), disc(8, 0), disc(5, 0), disc(2, 0)};
    /** Straw, darker straw, the rim, the ribbon and its shade. */
    private static final int[][] KASA = {{0xDDBA70, 0xC09A52, 0x9A7338, 0xC4202F, 0x94182A}, {0x2B2A32, 0x211F27, 0xC62A38, 0xC62A38, 0x8F1B28}, {0xB3262F, 0x991D28, 0x6D121C, 0x2B2A32, 0x18171D}, {0xE4E9F2, 0xCBD5E4, 0x9FB2CB, 0x4D7FC4, 0x365F9A},
            {0x8FB35A, 0x769B45, 0x567732, 0xEBDFB4, 0xC9BB88}, {0xC98A45, 0xAE7234, 0x7F4E20, 0xE0592A, 0xB23F1A}, {0x2F3B66, 0x26305A, 0x1A2144, 0xF1D36B, 0xC7A445}};

    static void ronin(Brush b, float t, Motion m) {
        // a wide, round straw hat like the wandering swordsmen wear
        int[] c = m.palette(KASA);
        boolean snow = m.style == 3;
        b.push().move(0, 6.1f, 0).turnX(3);
        b.skin(STRAW);
        for (int i = 0; i < DISCS.length; i++) {
            // the ribbon runs around the third step
            round(b, DISCS[b.rough ? Math.max(i, 1) : i], i * 0.9f, 20 - i * 3, 0.95f, i == 0 ? c[2] : snow && i > 1 ? i % 2 == 0 ? 0xFFFFFF : 0xEDF3FB : i == 2 ? c[3] : i % 2 == 0 ? c[0] : c[1]);
        }
        b.skin(WOOD).on(0, 6.2f, 0, 1.25f, 0.75f, 1.25f, c[2]);
        // ribbons in front of the ears move in the wind
        b.skin(FUR);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 5.1f, 0.1f, 1.2f);
            for (int i = 0; i < (b.rough ? 3 : 6); i++) {
                b.turnX(6 + 7 * wave(t - i * 0.18f + s * 0.2f, 0.55f) - m.swayZ * 9).turnZ(3 * wave(t - i * 0.2f, 0.4f));
                b.box(-0.5f, -1.7f, -0.15f, 1, 1.75f, 0.3f, i % 2 == 0 ? c[3] : c[4]);
                b.move(0, -1.6f, 0);
            }
            b.pop();
        }
        b.skin(GRAIN).pop();
        if (b.rough) return;
        if (m.style == 0 || m.style == 1 || m.style == 2) Props.petals(b, t, 6, 9.4f, 12, 14, 77);
        else if (snow) Props.snow(b, t, 9, 9.4f, 13, 14, 0xFFFFFF, 77);
        else if (m.style == 6) fireflies(b, t);
        else leaves(b, t, m.style == 4 ? 0x7FC24E : 0xF08A2E, m.style == 4 ? 0x5C9A38 : 0xD6452A);
    }

    /** Leaves that sail down around the hat. */
    private static void leaves(Brush b, float t, int one, int two) {
        for (int i = 0; i < 7; i++) {
            float p = fract(t * rnd(i + 30, 0.12f, 0.2f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * 150, r = 9.6f + 1.2f * sin(p * 540), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, 12 - p * 14, cos(a) * r).turnY(a + t * 90).turnX(60 * sin(t * 160 + i * 70)).turnZ(i * 70).bright(true).pic(LEAF, 1.9f, 1.9f, i % 2 == 0 ? one : two).pop();
            b.bright(false).unfade(old);
        }
    }

    /** Small lights that wander around the hat and go on and off. */
    private static void fireflies(Brush b, float t) {
        b.bright(true);
        for (int i = 0; i < 7; i++) {
            float a = i * 51 + t * (9 + i), on = clamp(0.5f + 0.8f * wave(t + rnd(i) * 5, 0.24f)), r = 8 + 3 * noise(t * 0.4f, i);
            b.push().move(sin(a) * r, 5 + 9 * noise(t * 0.3f, i + 20), cos(a) * r).skin(SMOOTH).cube(0, 0, 0, 0.5f, mix(0x6A7A2A, 0xF4FF9A, on));
            for (int k = 0; k < 2; k++) b.turnY(90).pic(SOFT, 3.5f, 3.5f, alpha(0xE8FF70, 0.8f * on));
            b.pop();
        }
        b.bright(false);
    }

    /** Woven rings on the brim of the sombrero; the middle one changes its color all the time. */
    private static String[] rings() {
        String[] rows = disc(14, 7);
        for (int y = 0; y < 14; y++) {
            char[] s = rows[y].toCharArray();
            for (int x = 0; x < 14; x++) if (s[x] == 'a') {
                double r = Math.hypot(x - 6.5, y - 6.5), a = Math.atan2(y - 6.5, x - 6.5) / Math.PI * 180 + 360;
                s[x] = r < 4.4 ? '.' : r < 5.5 ? (int) (a / 22.5) % 2 == 0 ? 'b' : 'c' : r < 6.4 ? 'a' : '.';
            }
            rows[y] = new String(s);
        }
        return rows;
    }

    private static final String[] BRIM = disc(14, 0), RIM = disc(16, 14), RINGS = rings(), WAVES = {"b.b.b.b.b.b.b.b.b.b.", "aaaaaaaaaaaaaaaaaaaa"};
    /** Straw, darker straw, the rim, and three colors of the pattern. */
    private static final int[][] FIESTA = {{0xE6C27A, 0xCBA259, 0xD8323F, 0xD8323F, 0xF4C63C, 0x2FA86B}, {0x25232E, 0x191820, 0xE3B23C, 0xE3B23C, 0xFFF0B8, 0xC98F24}, {0xD13A34, 0xA92A28, 0xF4C63C, 0xF4C63C, 0xFFFFFF, 0x2F9E62}, {0x3FA35B, 0x2F8048, 0xFFFFFF, 0xF25C9A, 0xFFFFFF, 0xF25C9A},
            {0x2A2338, 0x1C1727, 0xFF7A2E, 0xFF7A2E, 0xE84393, 0x3FD6C2}, null};

    static void sombrero(Brush b, float t, Motion m) {
        int[] c = m.style == 5 ? new int[]{0xE6C27A, 0xCBA259, m.color, m.color, 0xFFFFFF, mix(m.color, 0, 0.35f)} : m.palette(FIESTA);
        boolean cactus = m.style == 3, dead = m.style == 4;
        b.push().move(0, 5.9f, 0).turnX(-2);
        b.skin(STRAW);
        round(b, BRIM, 0, 22.4f, 0.8f, c[1]);
        if (!b.rough) {
            b.skin(FUR);
            round(b, RIM, 0.7f, 25.6f, 1, c[2]);
            b.push().move(0, 0.83f, 0).turnX(-90).pixels(RINGS, -11.2f, -11.2f, 0, 1.6f, 0, c[3], c[4], c[5]).pop();
        }
        // the high crown
        float y = 0.7f;
        for (int i = 0; i < 5; i++) {
            float w = 10.25f - i * 1.75f, h = i == 0 ? 2.75f : i == 4 ? 1 : 2;
            b.skin(STRAW).on(0, y, 0, w, h, w, i % 2 == 0 ? c[0] : c[1]);
            if ((i == 0 || i == 2) && !b.rough) around(b, WAVES, -w * 0.5f, y + (i == 0 ? 0.7f : 0.1f), w / 2 + 0.03f, w / 20, c[3 + i], c[4 - i / 2]);
            y += h;
        }
        b.skin(FUR);
        if (cactus) cactus(b, y);
        if (dead) {
            b.bright(true).skin(SMOOTH).pixels(SUGAR, -2, 1, 5.3f, 0.5f, 0.2f, 0xFFFFFF, 0x2A2338, 0xFF5C9A).bright(false);
            for (int s = -1; s <= 1; s += 2) bloom(b, s * 3.6f, 1.6f, 5.4f, s < 0 ? 0xFF7A2E : 0xE84393);
        }
        // small balls dance at the edge
        for (int i = 0; i < (b.rough ? 0 : 16); i++) {
            float a = i * 22.5f, swing = 14 * wave(t + i * 0.13f, 0.8f) * (0.4f + m.speed);
            b.push().turnY(a).move(0, 1, 12.1f).turnX(swing).skin(FUR).cube(0, -1, 0, 1, c[3 + i % 3]).pop();
        }
        b.skin(GRAIN).pop();
    }

    private static final String[] SUGAR = {".aaaaaa.", "aaacaaaa", "abbaabba", "abbaabba", "aaabbaaa", ".aaaaaa.", "..a..a.."};

    /** A flower with four petals. */
    static void bloom(Brush b, float x, float y, float z, int color) {
        b.push().move(x, y, z).skin(FUR).cube(0, 0, 0, 2.4f, 0.8f, 0.5f, color).cube(0, 0, 0, 0.8f, 2.4f, 0.48f, color).cube(0, 0, 0.2f, 0.8f, 0.8f, 0.5f, 0xFFE27A).pop();
    }

    /** A little cactus in bloom on top of the hat. */
    private static void cactus(Brush b, float y) {
        int green = 0x4F9E3A, dark = 0x3B7E2B;
        b.skin(SCALES).on(0, y, 0, 2, 4.5f, 2, green).on(1.9f, y + 1.2f, 0, 1.8f, 1, 1, dark).on(2.5f, y + 1.5f, 0, 1, 2, 1, green).on(-1.9f, y + 2, 0, 1.8f, 1, 1, dark).on(-2.5f, y + 2.3f, 0, 1, 1.7f, 1, green);
        b.skin(FUR).on(0, y + 4.4f, 0, 1.6f, 0.6f, 1.6f, 0xF25C9A).on(0, y + 4.9f, 0, 0.7f, 0.4f, 0.7f, 0xFFE27A);
    }

    // ---------- pirate hat ----------

    /** Cloth, its shade, the edge, the scarf, its shade, the emblem, its second color, the feather and its shade. */
    private static final int[][] PIRATE = {{0x2A2632, 0x1D1A24, 0xF0BE4A, 0xC4202F, 0x94182A, 0xF4F1E6, 0x1D1A24, 0xE23142, 0xB01E2E}, {0x2C5A5E, 0x1F4347, 0x7FE8D8, 0x3A6A6A, 0x2A5052, 0x9CFFF0, 0x123538, 0x7FC9C0, 0x5CA59D}, {0x24427E, 0x1A3162, 0xF1E3B0, 0xF4F1E6, 0xD3CDBB, 0xF0BE4A, 0x24427E, 0xFFFFFF, 0xDCE3EF},
            {0xF0B93A, 0xC98F24, 0xFFF3C4, 0x8E1C3A, 0x68132A, 0xFFFFFF, 0xC4202F, 0xC4202F, 0x94182A}, {0xA92430, 0x821A25, 0xF0BE4A, 0x2A2632, 0x1D1A24, 0xF0BE4A, 0x821A25, 0x2A2632, 0x1D1A24}, {0x2F4A34, 0x223726, 0x8E9A4A, 0x5B3F7A, 0x45305E, 0xC7E08A, 0x223726, 0, 0}, null};
    private static final String[] FLAP = {"......aaaaaa......", "...aaaaaaaaaaaa...", ".aaaaaaaaaaaaaaaa.", "aaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaa", ".aaaaaaaaaaaaaaaa."}, TORN = {"......aa..aa......", "...aaaaa..aaaaa...", ".aaaaaaa..aaaaaaa.", "aaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaa.aa", "aaaaaaaaaaaaaaa.aa", ".aaaaaaaaaaaaaaaa."},
            BONES = {"...aaaaaa...", "..aaaaaaaa..", "..abbaabba..", "..abbaabba..", "..aaabbaaa..", "...aaaaaa...", "aa.a.aa.a.aa", ".aa......aa.", "...aaaaaa...", ".aa......aa.", "aa........aa"},
            ANCHOR = {"....aaa....", "....a.a....", "....aaa....", "..aaaaaaa..", ".....a.....", ".....a.....", "a....a....a", "aa...a...aa", ".aaaaaaaaa.", "...aaaaa..."}, SABERS = {"a.........a", "aa.......aa", ".aa.....aa.", "..aa...aa..", "...aa.aa...", "....aaa....", "...aa.aa...", "bbaa...aabb", ".bb.....bb.", "bb.b...b.bb"};

    static void pirate(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 6 ? new int[]{0x2A2632, 0x1D1A24, k, k, mix(k, 0, 0.3f), 0xF4F1E6, 0x1D1A24, k, mix(k, 0, 0.3f)} : m.palette(PIRATE);
        boolean ghost = m.style == 1, navy = m.style == 2, saber = m.style == 4, kraken = m.style == 5;
        // a scarf under the hat, with a knot at the back
        b.skin(FUR).on(0, 5.4f, 0, 10.4f, 1.6f, 10.4f, c[3]).on(0, 5.35f, 0, 10.5f, 0.5f, 10.5f, c[4]);
        b.push().move(3.4f, 6.2f, -5.2f).cube(0, 0, -0.2f, 1.75f, 1.5f, 1, c[4]);
        for (int i = 0; i < 2; i++) b.push().turnX(14 - m.swayZ * 22 + 5 * wave(t + i * 0.3f, 0.5f)).turnZ(i * 24 - 8).on(0, -4, -0.3f - i * 0.2f, 1.4f, 3.8f, 0.35f, i == 0 ? c[3] : c[4]).pop();
        b.pop();
        b.push().move(0, 6.6f, 0).turnX(-3);
        b.on(0, 0, 0, 10.5f, 3.5f, 10.5f, c[0]).on(0, 3.4f, 0, 8.5f, 1.25f, 8.5f, c[1]);
        // the brim is folded up in front and at the back; the edge is a wider plate between two dark ones
        for (int side = 0; side < 2; side++) {
            boolean front = side == 0;
            float s = front ? 0.95f : 0.82f;
            b.push().turnY(side * 180).move(0, 0, 5.3f).turnX(front ? 8 : 12);
            String[] shape = ghost ? TORN : FLAP;
            b.skin(METAL).pixels(shape, -9 * s, 0, 0, s, 0.75f, c[2]);
            b.push().move(0, 0, 0.78f).size(0.95f, 0.93f, 1).skin(FUR).pixels(shape, -9 * s, -0.05f, 0, s, 0, c[0]).pop();
            b.push().turnY(180).move(0, 0, 0.03f).size(0.95f, 0.93f, 1).pixels(shape, -9 * s, -0.05f, 0, s, 0, c[1]).pop();
            if (front) {
                b.skin(SMOOTH).bright(ghost);
                String[] sign = navy ? ANCHOR : saber ? SABERS : BONES;
                b.pixels(sign, -sign[0].length() * 0.225f, 0.7f, 0.81f, 0.45f, 0, c[5], c[6]).bright(false);
                if (ghost) b.glow(0, 3, 1.4f, 9, 0x6FFFE8, 0.35f + 0.1f * wave(t, 0.5f));
            }
            b.pop();
        }
        for (int s = -1; s <= 1; s += 2) b.skin(FUR).on(s * 6, -0.01f, 0, 2.5f, 0.8f, 9, c[1]);
        if (kraken) tentacle(b, t);
        else {
            // a feather that bends back
            b.push().move(5, 2.5f, 3.2f).turnZ(-20 + 4 * wave(t, 0.4f) - m.swayX * 12).turnX(-12 - m.swayZ * 14);
            for (int i = 0; i < 6; i++) {
                float w = i == 5 ? 1 : 2.2f - Math.abs(i - 2) * 0.2f;
                b.on(0, 0, 0, w, 1.5f, 0.5f, i % 2 == 0 ? c[7] : c[8]).on(0, 0, 0, 0.35f, 1.5f, 0.6f, mix(c[7], 0xFFFFFF, 0.5f));
                b.move(0, 1.35f, 0).turnZ(-9).turnX(-9);
            }
            b.pop();
        }
        b.pop();
        if (ghost && !b.rough) for (int i = 0; i < 8; i++) {
            float p = fract(t * 0.2f + i / 8f), a = i * 137, old = b.fade(hill(p) * 0.7f);
            b.bright(true).skin(SMOOTH).cube(sin(a) * (7 + p * 2), 6 + p * 9, cos(a) * (7 + p * 2), 0.8f * (1 - p * 0.5f), 0x9CFFF0).bright(false).unfade(old);
        }
        b.skin(GRAIN);
    }

    /** An arm of the kraken that holds on to the hat and feels around. */
    private static void tentacle(Brush b, float t) {
        b.push().move(5.2f, 3.6f, -1).turnZ(18);
        for (int i = 0; i < 8; i++) {
            float w = 2.4f - i * 0.23f;
            b.skin(SCALES).on(0, 0, 0, w, 1.7f, w, i % 2 == 0 ? 0x8A4FB0 : 0x7A429E);
            b.skin(SMOOTH).on(-w / 2, 0.4f, 0, 0.3f, 0.8f, w * 0.5f, 0xF0B8E0);
            b.move(0, 1.5f, 0).turnZ((i < 3 ? -14 : 30) + 7 * wave(t - i * 0.12f, 0.35f)).turnX(6 * wave(t - i * 0.1f, 0.22f));
        }
        b.pop();
    }

}
