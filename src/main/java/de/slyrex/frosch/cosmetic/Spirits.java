package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Buddies that are no animals: ghosts, stars, crystals and other things that float. They stand on 0, 0, 0, look to +z and are
 * about 7 pixels wide. More of them are in {@link Toys} and {@link Wonders}.
 */
final class Spirits {
    private Spirits() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.buddy("ghost", "Ghost", (b, t, m) -> ghost(b, t, m, m.style, true)).style("White", 0xF4FAFF, 0xBFD3E6).style("Pumpkin", 0xE58A2C, 0xF1EDF6).style("Soul", 0x7FEDEB, 0x2388A8)
                .style("Pink", 0xFFCFE0, 0xE8447C).style("Void", 0x2B1D49, 0xE68CFF).style("Bed sheet", 0xF1EADB, 0x23232B).style("Frog", 0x6BE895, 0x2A9A55).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("jellyfish", "Jellyfish", Spirits::jelly).style("Glow", 0x9A6CFF, 0xFF6FD8).style("Moon", 0xDCEBFF, 0x8FB4F0).style("Lava", 0x3A1512, 0xFF8A1E).style("Neon", 0x141020, 0x2AF0FF)
                .style("Slime", 0x68E87A, 0x2F9A40).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("star", "Star", Spirits::star).style("Gold", 0xFFD23E, 0xF0A01E).style("Nether star", 0xFFFFFF, 0xA9C2CF).style("Shooting star", 0xFFE05A, 0xFF6FA0).style("Rainbow", 0xFF5A5A, 0x5A9CFF)
                .style("Starfish", 0xFF9A6E, 0xD8583E).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("ufo", "UFO", Spirits::ufo).style("Frog pilot", 0xC3CCDB, 0x4ADE80).style("Alien", 0x5A6478, 0x9CF05A).style("Pink", 0xFFA8CC, 0xFFFFFF).style("Gold", 0xFFC93A, 0xE8A08C)
                .style("Cow catcher", 0x3E4658, 0x7A4E30).style("Theme", 0x4ADE80, 0xC3CCDB);
        Wardrobe.buddy("crystal", "Crystal", Spirits::crystal).style("End crystal", 0xE05CFF, 0xE8DDF6).style("Amethyst", 0xA678F0, 0x6B45B8).style("Emerald", 0x2ED06A, 0x0F8A42).style("Ruby", 0xF0384E, 0x9A1430)
                .style("Ice", 0xA8DCFF, 0xFFFFFF).style("Sculk", 0x0D2A33, 0x2AD8D8).style("Theme", 0x4ADE80, 0xE8DDF6);
        Wardrobe.buddy("snowman", "Snowman", Spirits::snowman).style("Classic", 0xFFFFFF, 0x2B2B37).style("Snow golem", 0xFFFFFF, 0xE58A2C).style("Frog hat", 0xFFFFFF, 0x4ADE80).style("Gold", 0xFFC93A, 0xFFF0B0)
                .style("Chocolate", 0x6E432A, 0xFFF3E0).style("Summer", 0xFFFFFF, 0xF2D27A);
        Toys.list();
        Wonders.list();
    }

    // ---------- the ghost ----------

    /** Colors of a ghost: its top, the body, the hem, the hem in the shadow, and the light around it. */
    private static final int[][] SHEETS = {
            {0xFFFFFF, 0xF4FAFF, 0xDCEAF6, 0xBFD3E6, 0x9FD8FF}, {0xFFFFFF, 0xF1EDF6, 0xD9D0E6, 0xB9ACCF, 0xFF9A3C}, {0xC8FFFA, 0x7FEDEB, 0x3FBFD0, 0x2388A8, 0x4FF0F0},
            {0xFFF0F6, 0xFFCFE0, 0xF9AECB, 0xE58DB2, 0xFF9CC8}, {0x46326E, 0x2B1D49, 0x1E1336, 0x150C28, 0xA04CFF}, {0xFFFDF4, 0xF1EADB, 0xE0D6C2, 0xC7BAA2, 0xE8E0D0},
            {0xB4FFC8, 0x6BE895, 0x3FC46F, 0x2A9A55, 0x5CFF9A}};
    /** The faces that go with them. */
    private static final int[][] LOOKS = {Bricks.FACE, Bricks.FACE, {0x0C4A5E, 0xFFFFFF, 0x0C4A5E, 0}, {0x5A1F3C, 0xFFFFFF, 0x7A2A50, 0xFF7FAE},
            {0xE68CFF, 0xFFFFFF, 0xC45CFF, 0}, Bricks.FACE, {0x123A22, 0xFFFFFF, 0x1C5A34, 0xFF9DB4}};
    private static final int PUMPKIN = 1, SOUL = 2, PINK = 3, VOID = 4, SHEET = 5, FROG = 6;
    private static final String[] GLASSES = {".aaaa.aaaa.", "abbbbabbbba", "abbbbabbbba", "abbbbabbbba", "abbbbabbbba", ".aaaa.aaaa."}, PATCH = {"b.b.b", ".aaa.", "baaab", ".aaa.", "b.b.b"};

    /** A plain white ghost, for auras and finishers. */
    static void ghost(Brush b, float t, Motion m) {
        ghost(b, t, m, 0, false);
    }

    /** buddy: with its hat, and with the signs of its mood. */
    private static void ghost(Brush b, float t, Motion m, int style, boolean buddy) {
        int[] c = style < SHEETS.length ? SHEETS[style] : new int[]{mix(m.color, 0xFFFFFF, 0.75f), mix(m.color, 0xFFFFFF, 0.45f), mix(m.color, 0xFFFFFF, 0.15f), mix(m.color, 0, 0.15f), m.color};
        int[] look = style < LOOKS.length ? LOOKS[style] : Bricks.FACE;
        boolean small = style == PUMPKIN;
        Bricks.start(b, t, m);
        sheet(b, t, m, c, small, style == SHEET);
        if (small) b.push().move(0, 8, 0).turnY(6 * wave(t, 0.17f)).turnZ(4 * wave(t, 0.23f));
        switch (style) {
            case PUMPKIN -> Bricks.pumpkin(b, m, 0xFFE27A, true);
            case SOUL -> {
                b.bright(true).skin(SMOOTH);
                for (int i = -1; i <= 1; i++) {
                    b.push().move(i * 2.8f, 15 - Math.abs(i), 0).turnZ(-i * 12).size(1 - 0.25f * Math.abs(i));
                    Bricks.flame(b, t, 4, 7, i + 5, 0x2AA6D8, 0x45D8EE, 0x9BF6F6, 0xE6FFFF);
                    b.pop();
                }
                b.bright(false);
            }
            case PINK -> bow(b.skin(FUR), 2.4f, 14, 4.6f, 0xE8447C, 0xB82C5E);
            case VOID -> {
                // stars on its cloth; in front only below the face
                b.bright(true).skin(SMOOTH);
                for (int i = 0; i < 12; i++) {
                    float s = 0.4f + 0.7f * hill(fract(t * 0.3f + rnd(i + 20)));
                    b.push().turnY(i * 90).cube(rnd(i, -4, 4), i % 4 == 0 ? rnd(i + 40, 5.3f, 6.6f) : rnd(i + 40, 6, 13.5f), 5.02f, s, s, 0.08f, i % 3 == 0 ? 0xFFC8FF : 0xB9A4FF).pop();
                }
            }
            case SHEET -> {
                b.skin(SMOOTH).pixels(GLASSES, -5.5f, 7, 5.02f, 1, 0, 0x23232B, 0xE2F4FF);
                for (int s = -1; s <= 1; s += 2) {
                    b.box(s * 5.05f - 0.2f, 10, -0.5f, 0.4f, 1, 5.6f, 0x23232B);
                    b.on(s * 2, 0.6f, 0.4f, 2, 2.4f, 2, 0x39466E).on(s * 2, 0, 0.9f, 2.4f, 1.2f, 4, 0xD8453C).on(s * 2, 0, 0.9f, 2.6f, 0.4f, 4.2f, 0xF4F4F4);
                }
                b.push().turnY(180).pixels(PATCH, -4, 6.5f, 5.05f, 1, 0, 0x8FB2DC, 0x6D8FBC).pop();
            }
            default -> {
            }
        }
        if (style == FROG) {
            for (int s = -1; s <= 1; s += 2) b.skin(GRAIN).on(s * 2.75f, 13, 2.5f, 4, 4, 4, Bricks.feel(c[1], m)).on(s * 2.75f, 17, 2.5f, 3, 0.6f, 3, c[0]);
            Bricks.eyes(b, t, m, 2.75f, 15, 4.5f, Bricks.S, 2, look);
            Feel.mouth(b, t, m, 9.5f, 5, 1, look[2]);
            Bricks.cheeks(b, m, 3.5f, 9.5f, 5, Bricks.S, look[3]);
        } else if (!small) Bricks.face(b, t, m, 2.5f, 10, 5.08f, 2, look);
        b.bright(false);
        if (buddy) m.wearHat(b, t, small ? 8.6f : style == FROG ? 18.4f : 15, 0, small ? 10 : 8.5f);
        if (small) b.pop();
        Bricks.halo(b, 9, 30, c[4], 0.45f);
        b.skin(GRAIN).pop();
        if (buddy) Feel.show(b, t, m, small ? 9.5f : 8);
    }

    /** The cloth of a ghost with its arms. small: only up to the neck. still: a real cloth that does not flutter. */
    private static void sheet(Brush b, float t, Motion m, int[] c, boolean small, boolean still) {
        int top = Bricks.feel(c[0], m), body = Bricks.feel(c[1], m), hem = Bricks.feel(c[2], m), dark = Bricks.feel(c[3], m);
        float w = small ? 2.5f : 3, mid = small ? 3 : 4, r = (w + mid) / 2;
        b.skin(SMOOTH).push().move(0, 5, 0).turnX(m.swayZ * 14).turnZ(-m.swayX * 14);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            float h = still ? 3 + (x + z & 1) : 3 + 1.4f * wave(t + x * 0.21f + z * 0.33f, 0.8f);
            if (x != 0 || z != 0) b.on(x * r, -h, z * r, x == 0 ? mid : w, h, z == 0 ? mid : w, (x + z & 1) == 0 ? hem : dark);
        }
        b.pop().skin(GRAIN);
        if (small) b.on(0, 5, 0, 8, 3, 8, body);
        else Bricks.tower(b, 5, new float[]{10, 1.5f, 10, 10, 7.5f, 10, 8, 1, 8, 6, 1, 6}, hem, body, body, top);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * (small ? 4 : 5), small ? 7 : 8, 1.5f).turnZ(s * (24 + 16 * wave(t + s * 0.2f, 0.7f) + 40 * Feel.jump(m))).turnY(s * -20);
            b.cube(s * 1.25f, 0, 0, 3.5f, 2.2f, 2.2f, body).cube(s * 3.25f, 0, 0, 0.7f, 1.6f, 1.6f, top);
            b.pop();
        }
    }

    /** A bow with two wings; x, y and z are its knot. */
    private static void bow(Brush b, float x, float y, float z, int color, int dark) {
        b.push().move(x, y, z).turnZ(-14).cube(0, 0, 0.3f, 1.8f, 1.8f, 1.8f, dark);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1.8f, 0.1f, 0, 1.8f, 2.4f, 1.2f, color).cube(s * 3.4f, 0.2f, 0, 1.4f, 4, 1.4f, color);
        b.pop();
    }

    // ---------- the jellyfish ----------

    /** Colors of a jellyfish: its shell, the edge, the core, the arms and their tips. */
    private static final int[][] JELLIES = {null, {0xC6DAFF, 0xF2F8FF, 0xFFFFFF, 0xDCE8FF, 0xA8C4F4}, {0x3A1512, 0x5A2218, 0xFFB02E, 0xFF7A1E, 0xFFD24A}, {0x141020, 0x141020, 0x2A1E46, 0x2AF0FF, 0xFF3CC8}, {0x68E87A, 0xA4F7AC, 0x2F9A40, 0x54D466, 0x9CF5A6}};
    private static final int MOON = 1, LAVA = 2, NEON = 3, SLIME = 4;
    private static final String[] CLOVER = {".aa.aa.", "a..a..a", "a..a..a", ".aa.aa.", "a..a..a", "a..a..a", ".aa.aa."}, CRACKS = {"a......a..", "aa....aa..", ".a..aaa...", "....a....a", "...aa...aa"}, FRONT = {"aa......aa", "a........a"},
            EDGES = {"aaaaaaaaaaaa", "a..........a", "a..........a", "a..........a"}, STEP = {"aaaaaaaaaa", "a........a"};

    static void jelly(Brush b, float t, Motion m) {
        int style = m.style, glow = mix(0x7A5CFF, 0xFF6FD8, 0.5f + 0.5f * wave(t, 0.11f)), base = style == 0 ? glow : m.color;
        int[] c = style > 0 && style < JELLIES.length ? JELLIES[style] : new int[]{base, mix(base, 0xFFFFFF, 0.4f), mix(base, 0xFFFFFF, 0.65f), base, mix(base, 0xFFFFFF, 0.6f)};
        int shell = Bricks.feel(c[0], m), edge = Bricks.feel(c[1], m);
        boolean solid = style == LAVA || style == NEON;
        float p = wave(t, 0.55f), w = 1 + 0.08f * p, a = solid ? 1 : 0.62f;
        Bricks.start(b, t, m).move(0, 9 + 0.9f * wave(t - 0.2f, 0.55f), 0).bright(!solid).skin(SMOOTH);
        b.push().size(w, 1 / w, w);
        if (!solid) b.on(0, 1.2f, 0, 6, 4.5f, 6, c[2]);
        if (solid) b.skin(GRAIN);
        b.on(0, 1, 0, 12, 4.5f, 12, alpha(shell, a)).on(0, 5.5f, 0, 9.5f, 1.4f, 9.5f, alpha(shell, a)).on(0, 6.9f, 0, 6, 0.8f, 6, alpha(edge, a + 0.1f));
        b.on(0, 0, 0, 13, 1.2f, 13, alpha(edge, a + 0.13f));
        shell(b, t, style, c);
        b.bright(solid);
        Bricks.face(b, t, m, 2.4f, 4.1f, 6, 6, style == NEON ? new int[]{0x2AF0FF, 0xFFFFFF, 0xFF3CC8, 0} : style == LAVA ? new int[]{0xFFC23C, 0xFFFFFF, 0xFFC23C, 0} : new int[]{0x1A1030, 0xFFFFFF, 0x2A1846, mix(c[0], 0xFF5C8A, 0.6f)});
        b.bright(false);
        m.wearHat(b, t, 7.7f, 0, 9);
        b.pop().bright(true).skin(SMOOTH);
        // long arms at the edge, short thick ones in the middle
        for (int i = 0; i < (b.rough ? 4 : 8); i++) {
            float x = sin(i * 45) * (i % 2 == 0 ? 5.2f : 6.6f), z = cos(i * 45) * (i % 2 == 0 ? 5.2f : 6.6f);
            int d = style == NEON && i % 2 == 0 ? c[4] : c[3], e = style == NEON ? d : c[4];
            b.push().move(x * w, 0, z * w).turnY(i * 45);
            Bricks.arm(b, t, 3, 3, 1.1f, 0.7f, 4 - 9 * p, 11, i, alpha(d, 0.9f), alpha(mix(d, e, 0.5f), 0.8f), alpha(e, 0.65f));
            b.pop();
            if (i % 2 == 0) {
                b.push().move(sin(i * 45 + 45) * 2, 0.5f, cos(i * 45 + 45) * 2);
                Bricks.arm(b, t, 2, 2.6f, 2, 1.4f, 0, 9, i + 9, alpha(c[2], 0.85f), alpha(c[4], 0.7f));
                b.pop();
            }
        }
        b.bright(false);
        if (style == LAVA) Bricks.sparks(b, t, 6, 7, 2, 9, 1, 300, 0xFFD23C, 0xFF8A1E, 0xE0340F);
        Bricks.halo(b, 2, 32, style == NEON ? 0x8A5CFF : style == LAVA ? 0xFF7A1E : c[0], 0.6f);
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, 8.8f);
    }

    /** What the shell of a jellyfish has on it. */
    private static void shell(Brush b, float t, int style, int[] c) {
        if (style == MOON) b.push().move(0, 7.75f, 0).turnX(-90).pixels(CLOVER, -3.5f, -3.5f, 0, 1, 0, 0x8FB4F0).pop();
        b.bright(true).skin(SMOOTH);
        if (style == LAVA) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(i == 0 ? FRONT : CRACKS, -5, i == 0 ? 3.4f : 0.8f, 6.05f, 1, 0, mix(0xFF7A1E, 0xFFD24A, 0.5f + 0.5f * wave(t, 0.4f))).pop();
        if (style == NEON) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(EDGES, -6, 1.55f, 6.05f, 1, 0, c[3]).pixels(STEP, -5, 5, 4.8f, 1, 0, c[4]).pop();
        b.bright(style != LAVA && style != NEON).skin(SMOOTH);
        if (style == SLIME) for (int i = 0; i < 4; i++) b.push().turnY(45 + i * 90).cube(0, 2.4f + 2.6f * fract(t * 0.2f + i * 0.27f), 6, 1.2f, 1.2f, 1.2f, 0xD8FFDC).pop();
    }

    // ---------- the star ----------

    /** The outline of a star, its thicker body, and the light on its edges; then the same for the star of the Nether. */
    private static final String[] STAR = {".......a.......", "......aaa......", "......aaa......", ".....aaaaa.....", ".....aaaaa.....", "aaaaaaaaaaaaaaa", ".aaaaaaaaaaaaa.", "..aaaaaaaaaaa..", "...aaaaaaaaa...", "...aaaaaaaaa...", "..aaaaaaaaaaa..", "..aaaaa.aaaaa..", ".aaaa.....aaaa.", ".aa.........aa."},
            STAR_BODY = {"...............", ".......a.......", ".......a.......", "......aaa......", "......aaa......", "..aaaaaaaaaaa..", "..aaaaaaaaaaa..", "...aaaaaaaaa...", "....aaaaaaa....", "....aaaaaaa....", "...aaaaaaaaa...", "...aaa...aaa...", "..aa.......aa..", "..............."},
            STAR_LIGHT = {"...............", ".......a.......", "...............", "......a........", "......a........", "..aaaa.........", "..............."},
            NETHER = {".......a.......", ".......a.......", "......aaa......", "......aaa......", "..aa.aaaaa.aa..", "..aaaaaaaaaaa..", "...aaaaaaaaa...", "aaaaaaaaaaaaaaa", "...aaaaaaaaa...", "..aaaaaaaaaaa..", "..aa.aaaaa.aa..", "......aaa......", "......aaa......", ".......a.......", ".......a......."},
            NETHER_BODY = {"...............", ".......a.......", ".......a.......", ".......a.......", "...a..aaa..a...", "....aaaaaaa....", "....aaaaaaa....", ".aaaaaaaaaaaaa.", "....aaaaaaa....", "....aaaaaaa....", "...a..aaa..a...", ".......a.......", ".......a.......", ".......a.......", "..............."};
    private static final String[] RAINBOW = striped(STAR), RAINBOW_BODY = striped(STAR_BODY);
    private static final String[] DOTS = {"......a......", ".............", "......a......", ".............", ".............", ".a.........a.", ".............", ".............", ".............", ".............", "..a.......a..", ".............", "a...........a"};
    private static final int NETHERSTAR = 1, COMET = 2, STRIPES = 3, STARFISH = 4;

    /** The same picture with another color for every two rows. */
    private static String[] striped(String[] rows) {
        String[] all = new String[rows.length];
        for (int i = 0; i < all.length; i++) all[i] = rows[i].replace('a', (char) ('a' + i / 2));
        return all;
    }

    static void star(Brush b, float t, Motion m) {
        int style = m.style;
        // edge, body, light on it, light around it
        int[] c = m.palette(new int[]{0xF0A01E, 0xFFD23E, 0xFFF4B8, 0xFFC93A}, new int[]{0xA9C2CF, 0xF2FAF8, 0xFFFFFF, 0xBFE8FF}, new int[]{0xFF9A2E, 0xFFE05A, 0xFFFBD8, 0xFFA04A}, null, new int[]{0xF25C36, 0xFF966C, 0xFFE6D2, 0}, new int[]{mix(m.color, 0, 0.25f), mix(m.color, 0xFFFFFF, 0.15f), mix(m.color, 0xFFFFFF, 0.7f), m.color});
        Bricks.start(b, t, m).move(0, 8, 0).turnZ((style == COMET ? -20 : 0) + 7 * wave(t, 0.33f));
        if (style == COMET) tail(b, t);
        b.bright(style != STARFISH).skin(style == STARFISH ? GRAIN : SMOOTH);
        if (style == NETHERSTAR) {
            Bricks.layers(b, NETHER, NETHER_BODY, 0, -7.5f, 3, 5, new int[]{Bricks.feel(c[0], m)}, Bricks.feel(c[1], m));
        } else if (style == STRIPES) {
            int[] edge = new int[7], body = new int[7];
            for (int i = 0; i < 7; i++) {
                body[i] = Bricks.feel(mix(hue(i / 7f + t * 0.06f), 0xFFFFFF, 0.3f), m);
                edge[i] = mix(body[i], 0, 0.25f);
            }
            Bricks.layers(b, RAINBOW, RAINBOW_BODY, 0, -7, 3, 5, edge, body);
        } else {
            Bricks.layers(b, STAR, STAR_BODY, 0, -7, 3, 5, new int[]{Bricks.feel(c[0], m)}, Bricks.feel(c[1], m));
            if (style == STARFISH) for (int k = 0; k < 2 && !b.rough; k++) b.turnY(180).pixels(DOTS, -6.5f, -6.5f, 2.55f, 1, 0, c[2]);
            else for (int k = 0; k < 2 && !b.rough; k++) b.turnY(180).pixels(STAR_LIGHT, -7.5f, 0, 2.55f, 1, 0, c[2]);
        }
        b.bright(false);
        Bricks.face(b, t, m, 2.1f, 0.2f, 2.55f, 8, style == NETHERSTAR ? new int[]{0x2A3A4A, 0xFFFFFF, 0x3A4A5A, 0xBFE0F0} : new int[]{0x3A1E0E, 0xFFFFFF, 0x7A3E12, 0xFF8A6A});
        m.wearHat(b, t, 5.2f, 0, 6);
        b.pop();
        if (style == STARFISH) bubbles(b, t);
        else Bricks.halo(b, 4, 16, style == STRIPES ? hue(t * 0.06f) : c[3], 0.6f);
        if (!b.rough && style != STARFISH) for (int i = 0; i < 5; i++) {
            float a = i * 72 + t * 50;
            Props.glint(b, sin(a) * 5, 4 + 2.6f * sin(a * 2), cos(a) * 5, 1.8f, t * 1.6f, i + 130, style == NETHERSTAR ? 0xE6FFFF : 0xFFF3B0);
        }
        Feel.show(b, t, m, 7.8f);
    }

    /** Bubbles that rise beside a starfish. */
    private static void bubbles(Brush b, float t) {
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.3f + i / 4f), s = 0.8f + rnd(i), old = b.fade((1 - p) * 4);
            b.push().move((i % 2 == 0 ? 1 : -1) * rnd(i + 5, 2.4f, 4.6f) + 0.5f * wave(t + i, 0.6f), 3 + 7 * p, 1.4f).pic(BUBBLE, s, s, 0xD8F4FF).pop();
            b.unfade(old);
        }
    }

    /** Glowing blocks that a shooting star leaves behind. */
    private static void tail(Brush b, float t) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 15; i++) {
            float p = fract(t * 0.8f + i / 15f), s = (3.6f - i % 3 * 0.6f) * (1 - p * 0.8f), side = (i % 3 - 1) * 2.4f * (1 - 0.6f * p), old = b.fade((1 - p) * 2);
            b.cube(-2 - 9 * p + side * 0.7f, 1 + 9 * p + side * 0.7f, -1.5f - 6 * p, s, ramp(COMETS, p));
            b.unfade(old);
        }
        b.bright(false);
    }

    private static final int[] COMETS = {0xFFF6C8, 0xFFC83C, 0xFF7A5A, 0xE85CC0, 0x7A5CFF};

    // ---------- the UFO ----------

    private static final int ALIEN = 1, PIG = 2, PIGLIN = 3, COW = 4;

    static void ufo(Brush b, float t, Motion m) {
        int style = m.style;
        // rim, upper side, lower side, lamps (0 for all colors), beam
        int[] c = m.palette(new int[]{0xC3CCDB, 0xE3E9F2, 0x8D98AC, 0, 0x80FFB0}, new int[]{0x5A6478, 0x76829A, 0x3E4658, 0x9CF05A, 0xA8FF6A}, new int[]{0xFF9CC4, 0xFFC4DC, 0xE0709E, 0xFFFFFF, 0xFFB4DC},
                new int[]{0xF5B62E, 0xFFDC6E, 0xC07F14, 0xFF5A3C, 0xFFE08A}, new int[]{0x4A546A, 0x68748E, 0x30384A, 0x5AD8FF, 0x8CE8FF}, new int[]{mix(m.color, 0xFFFFFF, 0.1f), mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0, 0.35f), 0xFFFFFF, m.color});
        float high = style == COW ? 12 : 9;
        Bricks.start(b, t, m).move(0, high, 0).turnZ(6 * wave(t, 0.3f)).turnX(5 * wave(t, 0.41f));
        b.skin(METAL).push().turnY(t * 30);
        Bricks.plate(b, -2.2f, 1, 5, Bricks.feel(mix(c[2], 0, 0.25f), m));
        Bricks.plate(b, -1.2f, 1, 7.5f, Bricks.feel(c[2], m));
        Bricks.plate(b, -0.2f, 1.6f, 10, Bricks.feel(c[0], m));
        Bricks.plate(b, 1.4f, 0.8f, 7.5f, Bricks.feel(c[1], m));
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 8; i++) {
            boolean on = (int) (t * 5 + i) % 4 == 0;
            b.push().turnY(i * 45).cube(0, 0.6f, i % 2 == 0 ? 10 : 9.4f, 1.6f, 1, 1, on ? 0xFFFFFF : c[3] == 0 ? hue(i / 8f) : i % 2 == 0 ? c[3] : mix(c[3], 0, 0.4f)).pop();
        }
        b.bright(false).pop();
        b.push().move(0, 2.2f, 0).turnY(16 * wave(t, 0.13f));
        pilot(b, t, m, style);
        b.pop();
        b.skin(SMOOTH).on(0, 2.2f, 0, 9, 5.2f, 9, 0x30C4F2FF).on(0, 7.4f, 0, 7, 0.9f, 7, 0x58DCFAFF);
        b.bright(true).cube(-3, 5.6f, 4.55f, 1, 2, 0.05f, 0xC0FFFFFF).cube(-3, 3.9f, 4.55f, 1, 0.6f, 0.05f, 0xC0FFFFFF).bright(false);
        if (m.hat != null) m.wearHat(b, t, 8.3f, 0, 7.5f);
        else if (!b.rough) b.skin(METAL).on(0, 8.3f, 0, 0.6f, 1.8f, 0.6f, c[2]).skin(SMOOTH).bright(true).on(0, 10.1f, 0, 1.4f, 1.4f, 1.4f, fract(t * 0.9f) < 0.5f ? 0xFF5A4A : 0x8E2A2A).bright(false);
        // the beam goes on and off, but nobody drops a cow
        float on = style == COW ? 1 : smooth(part(wave(t, 0.12f), -0.2f, 0.2f));
        b.light(true).push().turnY(45).tube(4, -high, 9.5f * on, alpha(c[4], 0.05f * on), -2, 4.6f, alpha(c[4], 0.42f * on));
        b.pop().light(false);
        if (style == COW) {
            b.push().move(0, -7 + wave(t, 0.35f), 0).turnY(t * 40).turnZ(16 * wave(t, 0.27f)).turnX(-12);
            cow(b, t, m);
            b.pop();
        }
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, style == COW ? 10.6f : 9);
    }

    /** Who flies the UFO: somebody with a head of about 6 wide who sits on 0, 0, 0. */
    private static void pilot(Brush b, float t, Motion m, int style) {
        b.skin(GRAIN);
        switch (style) {
            case ALIEN, COW -> {
                int skin = Bricks.feel(style == COW ? 0xB8C4CC : 0x8CE052, m);
                b.on(0, 0, 0, 3.4f, 1.8f, 3.4f, mix(skin, 0, 0.12f)).on(0, 1.5f, 0, 6.4f, 3.2f, 5, skin);
                Bricks.eyes(b, t, m, 1.6f, 2.9f, 2.5f, 0.7f, 21, new int[]{0x12101A, 0xFFFFFF});
            }
            case PIG -> {
                int skin = Bricks.feel(0xF2A0A8, m);
                b.on(0, 0, 0, 5.6f, 4.6f, 5, skin).cube(0, 1.8f, 2.8f, 2.8f, 1.8f, 0.8f, 0xF7B8BC);
                for (int s = -1; s <= 1; s += 2) b.cube(s * 0.7f, 1.8f, 3.22f, 0.6f, 0.8f, 0.05f, 0x9A4A5A).cube(s * 2.2f, 4.7f, 0.8f, 1.4f, 1, 1.4f, 0xE88A94);
                Bricks.eyes(b, t, m, 1.8f, 3.4f, 2.5f, 0.5f, 22, Bricks.FACE);
            }
            case PIGLIN -> {
                int skin = Bricks.feel(0xEBA584, m);
                b.on(0, 0, 0, 6, 4.6f, 5, skin).cube(0, 1.4f, 2.8f, 3, 1.6f, 0.8f, 0xF2B898);
                for (int s = -1; s <= 1; s += 2) {
                    b.cube(s * 1.7f, 1.2f, 2.9f, 0.6f, 1.4f, 0.6f, 0xFFF6DC).cube(s * 0.6f, 1.5f, 3.22f, 0.5f, 0.6f, 0.05f, 0x9A5A44);
                    b.push().move(s * 3, 4.2f, 0).turnZ(s * (18 + 6 * wave(t, 0.5f))).box(s > 0 ? 0 : -0.7f, -3, -1, 0.7f, 3, 2, 0xD98E70).pop();
                }
                b.skin(METAL).cube(3.7f, 1.2f, 0, 0.9f, 0.9f, 0.9f, 0xFFD23E);
                Bricks.eyes(b, t, m, 1.8f, 3.2f, 2.5f, 0.5f, 23, Bricks.FACE);
            }
            default -> {
                int green = Bricks.feel(0x4ADE80, m);
                b.on(0, 0, 0, 6, 1.6f, 5, 0xCFFFDD).on(0, 1.6f, 0, 6.4f, 1.9f, 5.4f, green);
                for (int s = -1; s <= 1; s += 2) b.on(s * 1.9f, 3.5f, 0.8f, 2.4f, 1.9f, 2.4f, green);
                Bricks.eyes(b, t, m, 1.9f, 4.4f, 2, 0.5f, 20, new int[]{0x0D2017, 0xFFFFFF});
                Feel.mouth(b, t, m, 1.9f, 2.7f, 0.6f, 0x17683A);
            }
        }
    }

    private static final String[] BLAZE = {".aa.", "aaaa", ".aa.", "..a."};

    /** A little cow around 0, 0, 0 that wonders what is going on. */
    private static void cow(Brush b, float t, Motion m) {
        int brown = 0x6B4630, white = 0xEDE6DC;
        b.skin(FUR).cube(0, 0, 0, 4, 3.4f, 6, brown).cube(-0.7f, 0.5f, -1.4f, 2.7f, 2.5f, 2, white).cube(0.9f, 0.2f, 1.2f, 2.3f, 1.9f, 1.8f, white);
        for (int i = 0; i < 4; i++) b.push().move(i % 2 == 0 ? 1.3f : -1.3f, -1.6f, i < 2 ? 2.2f : -2.2f).turnX((i < 2 ? -20 : 20) + 18 * wave(t + i * 0.3f, 0.9f)).on(0, -2.2f, 0, 1.3f, 2.4f, 1.3f, i % 3 == 0 ? white : brown).pop();
        b.push().move(0, 1.3f, 3.2f).turnY(14 * wave(t, 0.4f)).cube(0, 0, 0.9f, 3, 3, 2.2f, brown).cube(0, -1, 2.05f, 3.02f, 1, 0.3f, 0xE0A8A0);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1.8f, 0.9f, 0.6f, 0.9f, 0.7f, 0.6f, brown).cube(s * 1.2f, 1.9f, 0.6f, 0.6f, 1, 0.6f, 0xD9D2C4);
        b.skin(SMOOTH).pixels(BLAZE, -1, -0.5f, 2.03f, 0.5f, 0, white);
        Feel.eyes(b, t, m, 1, 0.3f, 2.05f, 0.3f, 24);
        b.pop();
    }

    // ---------- the crystal ----------

    private static final int AMETHYST = 1, EMERALDS = 2, RUBY = 3, ICECUBE = 4, SCULK = 5;

    static void crystal(Brush b, float t, Motion m) {
        Bricks.start(b, t, m).move(0, 8.6f + wave(t, 0.45f), 0);
        switch (m.style) {
            case AMETHYST -> geode(b, t, m);
            case EMERALDS -> gem(b, t, m, CUT, 0x0B6B33, 0x17944A, 0x2CC46A, 0x6CF09C, 0xD6FFE4);
            case RUBY -> gem(b, t, m, BRILLIANT, 0x7E0C24, 0xAE1734, 0xE02A48, 0xFF7484, 0xFFD8DC);
            case ICECUBE -> iceCube(b, t, m);
            case SCULK -> sensor(b, t, m);
            default -> endCrystal(b, t, m, m.style == 0 ? 0xE05CFF : m.color);
        }
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, 8);
    }

    /** The crystal of the End: two frames that turn around a core. The core looks at you. */
    private static void endCrystal(Brush b, float t, Motion m, int color) {
        b.skin(GEM).bright(true).cube(0, 0, 0, 5.4f, Bricks.feel(mix(color, 0xFFFFFF, 0.25f), m)).cube(0, 3, 0, 4, 0.6f, 4, mix(color, 0xFFFFFF, 0.6f)).cube(0, -3, 0, 4, 0.6f, 4, mix(color, 0, 0.2f)).bright(false);
        Bricks.eyes(b, t, m, 1.4f, 0.5f, 2.7f, 0.66f, 9, new int[]{0x2A0E3A, 0xFFFFFF});
        Feel.mouth(b, t, m, -1.5f, 2.7f, 0.6f, 0x4A1A5E);
        b.skin(SMOOTH);
        for (int i = b.rough ? 1 : 0; i < 2; i++) {
            float s = i == 0 ? 11.5f : 8.4f;
            b.push().turnY(t * (i == 0 ? 38 : -55)).turnX(54).turnZ(45);
            b.cube(0, 0, 0, s, i == 0 ? 0x26E6C8FF : 0x40E6C8FF);
            Bricks.frame(b, s, 0.8f, i == 0 ? 0xCDBDE6 : 0xEEE4FA);
            b.pop();
        }
        m.wearHat(b, t, 3.2f, 0, 5.4f);
        Bricks.halo(b, 0, 32, color, 0.7f);
    }

    /** A block of amethyst with crystals that grow out of it. */
    private static void geode(Brush b, float t, Motion m) {
        int main = Bricks.feel(0x9A6CE0, m);
        b.skin(GEM).on(0, -7, 0, 9, 7, 9, main).on(0, -7.6f, 0, 7, 0.6f, 7, 0x6B45B8).on(0, 0, 0, 7.6f, 0.6f, 7.6f, 0xBE98F7);
        Bricks.face(b, t, m, 2.3f, -2.6f, 4.5f, 9, new int[]{0x24123E, 0xFFFFFF, 0x3A1E62, 0xFF9CE0});
        if (m.hat != null) m.wearHat(b, t, 0.6f, 0, 8.5f);
        else for (int i = 0; i < 6; i++) {
            float a = i * 72, lean = i == 5 ? 0 : 26 + 5 * wave(t + i * 0.4f, 0.3f);
            b.push().move(i == 5 ? 0 : sin(a) * 2.2f, 0, i == 5 ? 0 : cos(a) * 2.2f).turnY(a).turnX(lean);
            shard(b, i == 5 ? 2.6f : 2, i == 5 ? 7 : 4 + i % 2, i % 2 == 0 ? 0xB58CF5 : 0xC9A6FF, 0xE9D6FF);
            b.pop();
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 4, -4.5f, -1).turnZ(-s * 62);
            shard(b, 1.8f, 3.4f, 0xA97BF0, 0xE0C8FF);
            b.pop();
        }
        for (int i = 0; i < 3; i++) Props.glint(b, 5 * sin(i * 130), 3 - i * 2, 5 * cos(i * 130), 3.4f, t, i + 210, 0xF0DCFF);
        Bricks.halo(b, 0, 28, 0xA66CFF, 0.5f);
    }

    /** A crystal that stands on 0, 0, 0: a post with a point. */
    private static void shard(Brush b, float w, float h, int color, int tip) {
        b.on(0, -0.5f, 0, w, h * 0.7f, w, color).taper(0, h * 0.7f - 0.5f, 0, w, w, h * 0.45f, 0, 0, tip);
    }

    /** The outline of a cut stone, its thicker body, and its facets from light to dark. */
    private static final String[][] CUT = {
            {"...aaaa...", "..aaaaaa..", ".aaaaaaaa.", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", "aaaaaaaaaa", ".aaaaaaaa.", "..aaaaaa..", "...aaaa..."},
            {"..........", "...aaaa...", "..aaaaaa..", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", ".aaaaaaaa.", "..aaaaaa..", "...aaaa...", ".........."},
            {"..........", "...aabb...", "..aabb.c..", ".aabb...c.", ".ab.....c.", ".ab.....c.", ".ab.....c.", ".ab.....c.", ".ab.....d.", ".b.....cd.", ".b....ccd.", "..b..ccd..", "...ccdd...", ".........."}},
            BRILLIANT = {
            {"...aaaaaa...", "..aaaaaaaa..", ".aaaaaaaaaa.", "aaaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaaa", ".aaaaaaaaaa.", "..aaaaaaaa..", "...aaaaaa...", "....aaaa....", ".....aa....."},
            {"............", "...aaaaaa...", "..aaaaaaaa..", ".aaaaaaaaaa.", ".aaaaaaaaaa.", ".aaaaaaaaaa.", "..aaaaaaaa..", "...aaaaaa...", "....aaaa....", ".....aa.....", "............"},
            {"............", "...aaabbb...", "..aabb...c..", ".aab......c.", ".ab.......c.", ".b........d.", "..b......d..", "...b....d...", "....b.dd....", ".....cd.....", "............"}};

    /** A cut stone like the item, but with a face. colors: the edge, dark, the body, light and the brightest facets. */
    private static void gem(Brush b, float t, Motion m, String[][] cut, int... colors) {
        float y = -cut[0].length / 2f - 0.5f, w = cut[0][0].length();
        int edge = colors[0], body = Bricks.feel(colors[2], m);
        b.push().turnZ(5 * wave(t, 0.27f)).skin(SMOOTH);
        Bricks.slab(b, cut[0], 0, y, 4, Bricks.feel(edge, m));
        Bricks.slab(b, cut[1], 0, y, 6.5f, body);
        for (int k = 0; k < 2; k++) b.turnY(180).pixels(cut[2], -w / 2, y, 3.3f, 1, 0, colors[4], colors[3], colors[1], mix(colors[1], edge, 0.6f));
        // now and then a shine runs over it
        float p = part(fract(t * 0.23f), 0, 0.3f);
        if (p > 0 && p < 1) b.bright(true).push().move(lerp(-3.2f, 3.2f, p), 0.3f, 3.34f).turnZ(-24).pixels(SHINE, -0.5f, -2.5f, 0, 1, 0, alpha(0xFFFFFF, 0.8f * hill(p))).pop().bright(false);
        Bricks.face(b, t, m, 1.9f, 0.7f, 3.36f, 0.66f, 9, new int[]{mix(edge, 0, 0.75f), 0xFFFFFF, mix(edge, 0, 0.6f), mix(colors[3], 0xFF7AA0, 0.6f)});
        m.wearHat(b, t, y + cut[0].length, 0, 7);
        b.pop();
        if (!b.rough) for (int i = 0; i < 5; i++) Props.glint(b, 7 * sin(i * 72), 5 * sin(i * 137), 5 * cos(i * 72), 4, t, i + 220, colors[4]);
        Bricks.halo(b, 0, 28, colors[3], 0.5f);
    }

    private static final String[] SHINE = {"a", "a", "a", "a", "a"};
    private static final String[] ICING = {"aaaaaaaaaaa", "aa.aaa.aa.a", ".a..a...a.."};

    /** A block of ice with a cap of snow. */
    private static void iceCube(Brush b, float t, Motion m) {
        b.skin(GEM).cube(0, -1, 0, 10, 9, 10, Bricks.feel(0xAEDBFF, m));
        b.skin(GRAIN).on(0, 3.4f, 0, 11, 1.4f, 11, 0xFFFFFF).on(0.5f, 4.8f, -0.5f, 8, 0.8f, 8, 0xF2F8FF);
        Bricks.around(b.skin(SMOOTH), ICING, -5.5f, 1.2f, 5.2f, 0xF4FAFF);
        b.skin(GEM);
        for (int i = 0; i < 7; i++) {
            float h = 2 + 2 * rnd(i + 7);
            b.push().move((i % 3 - 1) * 3.2f + rnd(i, -0.6f, 0.6f), -5.4f, (i / 3 - 1) * 3.2f).turnX(180).taper(0, 0, 0, 1.8f, 1.8f, h, 0.2f, 0.2f, i % 2 == 0 ? 0xC6EAFF : 0xA2D4FA);
            b.pop();
        }
        Bricks.face(b, t, m, 2.4f, -0.8f, 5, 9, new int[]{0x16365E, 0xFFFFFF, 0x1F4A7A, 0xFFA8C8});
        m.wearHat(b, t, 5, 0, 9);
        Props.snow(b, t, 7, 8, 8, 16, 0xFFFFFF, 71);
        Bricks.halo(b, 0, 28, 0x8CD0FF, 0.4f);
    }

    private static final String[] VEINS = {"b.a...ab..", ".ab....a.b", "a...b....a", "..a.....b.", ".b....a...", "a..b.aa..a", "ba...b..ab"}, TENDRIL = {"b..b..", "ab.a.b", ".a.aa.", ".aaa..", "..a...", "..a..."};

    /** A block of sculk with the feelers of a sensor. It hears you. */
    private static void sensor(Brush b, float t, Motion m) {
        int dark = Bricks.feel(0x0B2632, m);
        float hear = hill(part(fract(t * 0.31f), 0, 0.25f));
        b.skin(GRAIN).on(0, -6, 0, 10, 8, 10, dark).on(0, -6.6f, 0, 8, 0.6f, 8, 0x071A24).on(0, 2, 0, 8, 0.8f, 8, 0x123846);
        b.bright(true);
        Bricks.around(b.skin(SMOOTH), VEINS, -5, -5.5f, 5, mix(0x11606E, 0x2AD8D8, 0.4f + 0.6f * hear), 0x0F4452);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) {
            b.push().move(s * 2.8f, 2.8f, 0).turnZ(-s * 12 + (8 + 16 * hear) * wave(t + s * 0.2f, 1.1f + 0.5f * k)).turnY(k * 180);
            b.pixels(TENDRIL, -2.5f, 0, 0.1f, 1, 0, mix(0x1E8C98, 0x7CF6F0, hear), 0xB4FFFA).pop();
        }
        Bricks.face(b, t, m, 2.4f, -1.2f, 5.08f, 9, new int[]{0x5CF2EE, 0xFFFFFF, 0x2AB8C0, 0});
        b.bright(false);
        m.wearHat(b, t, 2.8f, 0, 8.5f);
        Bricks.sparks(b, t, 7, 7, -4, 14, 1, 330, 0x2AD8D8, 0x9CFFF6, 0x11808C);
        Bricks.halo(b, -1, 28, 0x1FC8C8, 0.4f);
    }

    // ---------- the snowman ----------

    private static final int GOLEM = 1, FROGHAT = 2, GOLD = 3, CHOCOLATE = 4, SUMMER = 5;
    private static final String[] SPRINKLES = {"a....c...", "...b....a", ".c....b..", "....a...c", "b.....c.."}, SHADES = {"aaaaaaaa", "abaaabaa", ".aa..aa."};

    static void snowman(Brush b, float t, Motion m) {
        int style = m.style;
        // snow, snow in the shadow, scarf, the other side of the scarf
        int[] c = m.palette(new int[]{0xFDFEFF, 0xDCE8F4, m.color, mix(m.color, 0, 0.25f)}, new int[]{0xFDFEFF, 0xDCE8F4, 0, 0}, new int[]{0xFDFEFF, 0xDCE8F4, 0x3FC46F, 0x2A9A55}, new int[]{0xFFDC64, 0xF0AE2E, 0xC8283C, 0x8E1629},
                new int[]{0x7A4A2E, 0x5A331E, 0xFF8FB4, 0xE0648E}, new int[]{0xFAFDFF, 0xCFE2F4, 0xFF7A4A, 0xD8562A});
        int snow = Bricks.feel(c[0], m), shade = Bricks.feel(c[1], m);
        Bricks.start(b, t, m).skin(style == GOLD ? METAL : GRAIN);
        if (style == SUMMER) {
            b.on(0, 0, 0, 15, 0.3f, 12, 0xB08CD0FF).on(0, 0.05f, 0, 11, 0.4f, 15, 0xB08CD0FF);
            b.on(0, 0.4f, 0, 12, 1.2f, 12, shade);
        }
        b.turnZ(3 * wave(t, 0.4f));
        Bricks.tower(b, 0, new float[]{9, 0.7f, 9, 10, 4.3f, 10, 8.6f, 0.7f, 8.6f}, shade, snow, snow);
        Bricks.tower(b, 5.2f, new float[]{7, 0.6f, 7, 8, 3.6f, 8}, shade, snow);
        if (style == CHOCOLATE) {
            b.on(0, 5, 0, 9.2f, 0.9f, 9.2f, 0xFFF3E0).on(0, 9.1f, 0, 7.4f, 0.7f, 7.4f, 0xFFF3E0);
            Bricks.around(b.skin(SMOOTH), SPRINKLES, -4.5f, 0.2f, 5, 0xFF6FA0, 0x5AD8FF, 0xFFE05A);
        }
        for (int i = 0; i < 2 && style != GOLEM && !b.rough; i++) b.skin(SMOOTH).cube(0, 6.4f + i * 1.8f, 4.05f, 1, 1, 0.4f, style == GOLD ? 0xE83A4E : style == CHOCOLATE ? 0xFFF3E0 : 0x22222A);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 3.9f, 8, 0).turnZ(s * (style == GOLEM ? -26 : 24) + s * (9 * wave(t + (s > 0 ? 0.3f : 0), 0.7f) + 46 * Feel.jump(m)));
            twig(b, style, s);
            b.pop();
        }
        b.push().move(0, 9.6f, 0).turnY(14 * wave(t, 0.16f));
        if (style == GOLEM) {
            b.push().size(0.8f);
            Bricks.pumpkin(b, m, 0x3A1E10, false);
            b.pop();
            m.wearHat(b, t, 6.6f, 0, 8);
        } else {
            Bricks.tower(b.skin(style == GOLD ? METAL : GRAIN), 0, new float[]{7, 5.5f, 7, 6, 0.5f, 6}, snow, snow);
            Bricks.face(b, t, m, 1.9f, 3.5f, 3.5f, 0.6f, 12, style == CHOCOLATE ? new int[]{0x1E0F08, 0xFFFFFF, 0xFFF3E0, 0xFF8FB4} : Bricks.FACE);
            b.skin(GRAIN).push().move(0, 2.6f, 3.4f).turnX(90).taper(0, 0, 0, 1.2f, 1.2f, 3.4f, 0.3f, 0.3f, style == GOLD ? 0xFFF0B0 : style == CHOCOLATE ? 0xE8344A : 0xFF8A2A);
            b.pop();
            if (m.hat != null) m.wearHat(b, t, 5.8f, 0, 7);
            else snowmanHat(b, m, style, c);
        }
        b.pop();
        if (style != GOLEM) scarf(b, t, m, c[2], c[3]);
        b.skin(GRAIN).pop();
        if (style == GOLD) for (int i = 0; i < 4; i++) Props.glint(b, 4 * sin(i * 90 + 40), 2 + i * 2, 4 * cos(i * 90 + 40), 2, t, i + 240, 0xFFF6C8);
        else if (style < GOLD && !b.rough) Props.snow(b, t, 8, 4.6f, 11, 12, 0xFFFFFF, 61);
        Feel.show(b, t, m, 10.5f);
    }

    /** An arm of a snowman: a stick, or a candy cane. In summer one hand holds an ice cream. side: 1 for the right one. */
    private static void twig(Brush b, int style, int side) {
        b.skin(WOOD);
        if (style == CHOCOLATE) for (int i = 0; i < 5; i++) b.cube(side * (0.6f + i * 1.2f), 0, 0, 1.2f, 1.1f, 1.1f, i % 2 == 0 ? 0xFFFFFF : 0xE8344A);
        else {
            int wood = style == GOLD ? 0xB87818 : 0x6B4A2C;
            b.cube(side * 3, 0, 0, 6, 0.8f, 0.8f, wood);
            if (style != GOLEM) for (int k = -1; k <= 1; k += 2) b.push().move(side * 4.4f, 0, 0).turnZ(side * k * 44).cube(side * 1.2f, 0, 0, 2.4f, 0.6f, 0.6f, wood).pop();
        }
        if (style == SUMMER && side > 0) {
            b.push().move(6, 0.5f, 0.5f).turnZ(-24).skin(STRAW).taper(0, -1.4f, 0, 0.8f, 0.8f, 2.6f, 2, 2, 0xE0A860);
            b.skin(GRAIN).on(0, 1.2f, 0, 2.8f, 1.7f, 2.8f, 0xFFB3D0).on(0, 2.9f, 0, 2, 1.2f, 2, 0xFFF3E0).on(0, 4.1f, 0, 0.8f, 0.8f, 0.8f, 0xE8344A).pop();
        }
    }

    /** The hats a snowman brings along. */
    private static void snowmanHat(Brush b, Motion m, int style, int[] c) {
        b.push().move(0, 5.7f, 0).turnZ(-5);
        switch (style) {
            case FROGHAT -> {
                int green = 0x4ADE80;
                b.skin(FUR).on(0, -0.6f, 0, 8, 1.6f, 8, 0x2FB765).on(0, 1, 0, 7, 2.2f, 7, green).on(0, 3.2f, 0, 5, 0.7f, 5, 0x8CF7B2);
                for (int s = -1; s <= 1; s += 2) {
                    b.skin(FUR).on(s * 2.4f, 2, 1.8f, 2.8f, 2.8f, 2.8f, green);
                    b.skin(SMOOTH).cube(s * 2.4f, 3.4f, 3.25f, 1.9f, 1.9f, 0.1f, 0xFBFFF4).cube(s * 2.3f, 3.3f, 3.35f, 1, 1.3f, 0.1f, 0x0D2017);
                }
            }
            case GOLD -> {
                b.skin(METAL).ring(0, 1.4f, 2.6f, 0.7f, 0xFFC233);
                for (int i = 0; i < 4; i++) b.push().turnY(i * 90).on(0, 1.4f, 2.95f, 1.2f, 1.7f, 0.7f, 0xFFE27A).on(2.95f, 1.4f, 2.95f, 0.9f, 1.1f, 0.9f, 0xFFE27A).bright(true).cube(0, 0.7f, 3.35f, 0.9f, 0.9f, 0.2f, i % 2 == 0 ? 0xFF2B55 : 0x3AA8FF).bright(false).pop();
            }
            case CHOCOLATE -> {
                b.skin(GRAIN).on(0, -0.3f, 0, 7.6f, 1, 7.6f, 0xFFF3E0).on(0, 0.7f, 0, 5.4f, 1.1f, 5.4f, 0xFFFAF0).on(0, 1.8f, 0, 3, 1, 3, 0xFFF3E0);
                b.skin(SMOOTH).on(0, 2.6f, 0, 2.2f, 2, 2.2f, 0xE8243E).on(0.3f, 4.5f, 0, 0.5f, 1.6f, 0.5f, 0x5A8A32).cube(0.5f, 4.1f, 1.12f, 0.6f, 0.6f, 0.05f, 0xFFC0C8);
                b.skin(WOOD).push().move(-2, 0.6f, -1.4f).turnZ(22).on(0, 0, 0, 1.2f, 5, 1.2f, 0xD8A05A).pop();
            }
            case SUMMER -> {
                b.skin(STRAW);
                Bricks.plate(b, 0, 0.8f, 6.5f, 0xF2D27A);
                b.on(0, 0.8f, 0, 6.6f, 2.6f, 6.6f, 0xF7DC90).on(0, 0.9f, 0, 6.9f, 1, 6.9f, 0xE8443C);
                // the sunglasses go up when it wants to see something
                boolean cool = m.mood < Motion.ASLEEP;
                b.pop().push().move(0, cool ? 2.4f : 4.4f, 3.55f);
                b.skin(SMOOTH).pixels(SHADES, -4, 0, 0, 1, 0.5f, 0x1A1A24, 0x7A8CC4);
            }
            default -> {
                b.skin(FUR).on(0, 0, 0, 10, 0.9f, 10, 0x22222C).on(0, 0.9f, 0, 6.6f, 4.8f, 6.6f, 0x2B2B37).on(0, 5.7f, 0, 6, 0.3f, 6, 0x3A3A48).on(0, 0.95f, 0, 7, 1.3f, 7, c[2]);
            }
        }
        b.pop();
    }

    /** A scarf around the neck of a snowman with an end that swings. */
    private static void scarf(Brush b, float t, Motion m, int color, int dark) {
        b.skin(FUR).on(0, 9, 0, 8.4f, 1.5f, 8.4f, color);
        b.push().move(2.4f, 9.8f, 4.1f).turnX(-4 - 26 * Math.max(0, m.swayZ) - 4 * wave(t, 0.6f)).turnZ(-5 + 5 * wave(t, 0.43f) - 14 * m.swayX);
        b.on(0, -2.6f, 0.3f, 2, 3, 0.8f, color).on(0, -3.6f, 0.3f, 2.02f, 1, 0.82f, dark).on(0, -5, 0.3f, 2, 1.4f, 0.8f, color);
        b.pop();
    }
}
