package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** More buddies that are no animals of the farm: from the sea, from space and from the toy shop. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Toys {
    private Toys() {
    }

    /** Called by {@link Spirits#list}. */
    static void list() {
        Wardrobe.buddy("whale", "Whale", Toys::whale).style("Blue", 0x4C93DB, 0xEAF6FF).style("Orca", 0x1E222C, 0xFFFFFF).style("Narwhal", 0x9FB3C4, 0xF2E2B8).style("Pink", 0xFF9CC0, 0xFFF0F5)
                .style("Void", 0x241848, 0xC8A0FF).style("Beluga", 0xF2F6FA, 0xC8D6E2).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("octopus", "Octopus", Toys::octopus).style("Purple", 0xB46BE8, 0x20202A).style("Red", 0xE2503E, 0xFFB08C).style("Glow squid", 0x1F6E78, 0x7CF6E6).style("Blue ring", 0xF0C860, 0x3A78FF)
                .style("Kraken", 0x1F5450, 0xFFD23C).style("Cherry", 0xFFA6C8, 0xFFE3EE).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("robot", "Robot", Toys::robot).style("White", 0xF2F5FA, 0x4ADE80).style("Copper", 0xE08A5A, 0x5FB89C).style("Redstone", 0x4A4E5A, 0xFF3A2C).style("Gold", 0xFFD65C, 0xA8741A).style("Frog bot", 0x5CE08C, 0xF6FFF2)
                .style("Retro", 0xE4DAC0, 0x5CFF7A).style("Theme", 0x4ADE80, 0x5A6272);
        Wardrobe.buddy("saturn", "Little planet", Toys::saturn).style("Rings", 0xE8B070, 0xC79CE0).style("Earth", 0x3D8AE6, 0x4FB85A).style("Moon", 0xD6DAE2, 0xA2A8B6).style("Mars", 0xDE7046, 0x9E3C20)
                .style("Black hole", 0x120F1E, 0xFFB03C).style("Slime planet", 0x68E87A, 0x4FC95A).style("Cube earth", 0x6CBF4A, 0x9A6B45);
        Wardrobe.buddy("flame", "Fire spirit", Toys::flame).style("Fire", 0xFF6A1E, 0xFFE678).style("Soul", 0x1FA0D8, 0xD0FFFF).style("Green", 0x3CC24A, 0xF0FFB0).style("Purple", 0xA040F0, 0xFFD8FF).style("Blaze", 0xF2B632, 0xB8701A)
                .style("Ice flame", 0x9CD8FF, 0xFFFFFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.buddy("balloon", "Balloon", Toys::balloon).style("Frog", 0x4ADE80, 0x2FB765).style("Creeper", 0x58B84C, 0x12201A).style("Ghast", 0xF4F6F8, 0xC4CBD6).style("Heart", 0xF2405A, 0xA82038).style("Number one", 0xFFCF3E, 0xB88A20)
                .style("Theme", 0x4ADE80, 0xFFFFFF);
    }

    // ---------- the whale ----------

    /** Colors of a whale: its back, darker, the belly, the folds in it, and the water. */
    private static final int[][] WHALES = {{0x4C93DB, 0x3672B8, 0xF2F9FF, 0xB4D2EC, 0x9BDCFF}, {0x262B37, 0x171A22, 0xFFFFFF, 0xD3DBE4, 0x9BDCFF}, {0xA5B8C8, 0x7E94A8, 0xF0F5F8, 0xC6D4DE, 0x9BDCFF},
            {0xFF9CC0, 0xEE779F, 0xFFF3F7, 0xFFC9DB, 0xFF5C8E}, {0x2A1C54, 0x1A1138, 0x6B4AB4, 0x4C3190, 0xE0B8FF}, {0xF4F8FB, 0xD0DDE8, 0xFFFFFF, 0xDCE7F0, 0x9BDCFF}};
    private static final int ORCA = 1, NARWHAL = 2, PINK = 3, VOID = 4, BELUGA = 5;
    private static final String[] FOLDS = {"a.a.a.a.a.a", "a.a.a.a.a.a", "a.a.a.a.a.a"}, MOTTLE = {".a....aa...", "...a.......", "a......a..a", "....aa.....", ".a.......a."};

    static void whale(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < WHALES.length ? WHALES[style] : new int[]{m.color, mix(m.color, 0, 0.25f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.6f), 0x9BDCFF};
        int back = Bricks.feel(c[0], m), dark = Bricks.feel(c[1], m), belly = Bricks.feel(c[2], m);
        float s = wave(t, 0.45f);
        Bricks.start(b, t, m).move(0, 2.5f + 0.6f * s, 0).turnX(-4 * wave(t - 0.2f, 0.45f));
        b.skin(SMOOTH).on(0, 0, 0, 10, 0.8f, 11, c[3]).on(0, 0.8f, 0, 12, 3, 13, belly);
        b.skin(GRAIN).on(0, 3.8f, 0, 12.4f, 5, 13.4f, back).on(0, 8.8f, -0.4f, 10, 1, 11, back);
        b.on(0, 1.8f, 6.6f, 9.4f, 2.8f, 1.6f, belly).on(0, 4.6f, 6.7f, 9.8f, 3.6f, 1.6f, back);
        // the folds of the throat, on the front and on both sides
        b.skin(SMOOTH);
        if (!b.rough) for (int i = -1; i <= 1; i++) b.push().turnY(i * 90).pixels(FOLDS, -5.5f, 0.8f, 6.03f, 1, 0, c[3]).pop();
        tail(b, t, m, back, dark, s);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 5.8f, 2.6f, 1.5f).turnZ(-k * (26 + 20 * wave(t - 0.15f, 0.45f) - 60 * Feel.jump(m))).turnY(k * 20);
            b.skin(GRAIN).cube(k * 2.4f, 0, 0, 4.8f, 1, 3.4f, dark);
            if (!b.rough) b.cube(k * 5.2f, 0, -0.5f, 1.4f, 0.8f, 2, dark);
            b.pop();
        }
        switch (style) {
            case ORCA -> {
                for (int k = -1; k <= 1; k += 2) b.skin(SMOOTH).cube(k * 3.1f, 6.2f, 7.5f, 3.4f, 3.4f, 0.1f, 0xFFFFFF).cube(k * 6.2f, 6.6f, 3.4f, 0.1f, 2, 4, 0xFFFFFF).cube(k * 6.2f, 6, -3.4f, 0.1f, 2, 3, 0x8A93A2);
                b.skin(GRAIN).push().move(0, 9.4f, -1).turnX(-22).taper(0, 0, 0, 1.4f, 4, 5, 1, 1.4f, back);
                b.pop();
            }
            case NARWHAL -> {
                for (int k = -1; k <= 1; k++) b.push().move(0, k == 0 ? 0 : 6.3f, 0).turnZ(-k * 90).push().move(0, k == 0 ? 9.85f : 6.24f, 0).turnX(-90).skin(SMOOTH).pixels(MOTTLE, k == 0 ? -4.5f : -1.5f, -4, 0, k == 0 ? 0.9f : 0.6f, 0, dark).pop().pop();
                b.push().move(0, 7.8f, 6.6f).turnX(44).skin(SMOOTH).bright(true);
                for (int i = 0; i < 7; i++) b.on(0, 0, 0, 2 - i * 0.24f, 1.5f, 2 - i * 0.24f, i % 2 == 0 ? 0xF6EED8 : 0xD8BE8C).move(0, 1.5f, 0).turnY(26);
                b.bright(false).pop();
            }
            case VOID -> {
                b.bright(true).skin(SMOOTH);
                for (int i = 0; i < 14; i++) {
                    float r = 0.5f + 0.8f * hill(fract(t * 0.3f + rnd(i + 20))), x = rnd(i + 3, -4.5f, 4.5f), y = rnd(i + 40, 4.4f, 8.2f);
                    if (i % 3 == 0) b.cube(x, 9.8f, y - 6, r, 0.1f, r, 0xE8D0FF);
                    else b.cube(i % 3 == 1 ? 6.2f : -6.2f, y, x, 0.1f, r, r, 0xFFC8FF);
                }
                b.bright(false);
            }
            case BELUGA -> b.skin(GRAIN).on(0, 7, 3, 9, 4, 8.6f, back).on(0, 11, 3, 6.6f, 0.8f, 6.4f, back);
            default -> b.skin(GRAIN).on(0, 9.6f, -3.6f, 1.2f, 1.4f, 3, dark).on(0, 9.6f, -4.4f, 1.2f, 2.4f, 1.4f, dark);
        }
        Bricks.face(b.bright(style == VOID), t, m, 3.1f, 6.2f, 7.5f, 7, style == VOID ? new int[]{0xE68CFF, 0xFFFFFF, 0xE0B8FF, 0} : Bricks.FACE);
        b.bright(false);
        float top = style == BELUGA ? 11.8f : 9.8f;
        if (m.hat != null) m.wearHat(b, t, top, style == BELUGA ? 3 : 1, 9);
        else fountain(b, t, style, top, c[4]);
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, 9);
    }

    /** The tail of a whale: three pieces that get smaller, and the fin that beats. */
    private static void tail(Brush b, float t, Motion m, int back, int dark, float s) {
        b.push().move(0, 5.5f, -6);
        for (int i = 0; i < 3; i++) {
            float w = 9 - i * 2.8f, h = 6.4f - i * 1.8f;
            b.turnX(12 + 9 * wave(t - i * 0.14f, 0.45f)).turnY(-9 * m.swayX);
            b.skin(GRAIN).cube(0, 0, -1.4f, w, h, 3.4f, i == 2 ? dark : back).move(0, 0, -2.8f);
        }
        b.turnX(-18 + 16 * s);
        for (int k = -1; k <= 1; k += 2) {
            b.push().turnY(k * 30).cube(k * 2.6f, 0, -1.4f, 5, 0.9f, 3, dark);
            if (!b.rough) b.cube(k * 5, 0, -2.2f, 1.6f, 0.8f, 2.2f, dark);
            b.pop();
        }
        b.pop();
    }

    /** Water out of the back of a whale that falls down on four sides. A pink one blows hearts. */
    private static void fountain(Brush b, float t, int style, float y, int color) {
        float up = 3.6f + 0.8f * wave(t, 1.1f), z = style == BELUGA ? 3 : 0.6f;
        b.bright(true).skin(SMOOTH);
        if (style == PINK) for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.4f + i / 4f), h = 3.4f * smooth(p * 4), old = b.fade((1 - p) * 3);
            b.push().move(2.4f * wave(p + i * 0.3f, 0.8f), y + 1 + 8 * p, z).pic(HEART, h, h, color).pop();
            b.unfade(old);
        }
        else {
            b.on(0, y - 0.1f, z, 1.6f, up, 1.6f, alpha(color, 0.8f)).on(0, y + up - 0.1f, z, 3.6f, 0.8f, 3.6f, alpha(mix(color, 0xFFFFFF, 0.6f), 0.9f));
            for (int i = 0; i < 12 && !b.rough; i++) {
                float p = fract(t * 0.9f + i / 4 / 3f), a = i * 90 + 45 * (i / 4), old = b.fade((1 - p) * 2);
                b.cube(sin(a) * (1.4f + 3.6f * p), y + up + 2.6f * p - 7.5f * p * p, z + cos(a) * (1.4f + 3.6f * p), 1.5f - 0.6f * p, i % 3 == 0 ? 0xFFFFFF : color);
                b.unfade(old);
            }
        }
        b.bright(false);
    }

    // ---------- the octopus ----------

    /** Colors of an octopus: its head, darker, the tips of the arms, and its spots. */
    private static final int[][] OCTOPUSES = {{0xB46BE8, 0x8E47C4, 0xE0B4FF, 0xCF97F5}, {0xE8553F, 0xB93A2C, 0xFFB79C, 0xFF7E62}, {0x1F6E78, 0x144A56, 0x7CF6E6, 0x4FE0D4}, {0xF0C860, 0xC99A34, 0xFFE9A8, 0x3A78FF},
            {0x2A6A62, 0x184440, 0x6FB8A0, 0x3F8A7C}, {0xFFA6C8, 0xF07FAA, 0xFFE3EE, 0xFFC6DC}};
    private static final int RED = 1, SQUID = 2, RINGS = 3, KRAKEN = 4, CHERRY = 5;
    private static final String[] SPOTS = {"aa......a.", "aa...a....", ".......aa.", "..a....aa.", "..........", "a...aa...a", "....aa...."}, RING = {".aaa.", "a...a", "a...a", "a...a", ".aaa."}, BLOSSOM = {".a.", "aba", ".a."};

    static void octopus(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < OCTOPUSES.length ? OCTOPUSES[style] : new int[]{m.color, mix(m.color, 0, 0.25f), mix(m.color, 0xFFFFFF, 0.65f), mix(m.color, 0xFFFFFF, 0.3f)};
        int main = Bricks.feel(c[0], m), dark = Bricks.feel(c[1], m), tip = Bricks.feel(c[2], m);
        boolean squid = style == SQUID;
        Bricks.start(b, t, m).move(0, 0.7f * wave(t, 0.4f), 0).turnZ(3 * wave(t, 0.23f)).skin(GRAIN);
        for (int i = 0; i < 8; i += b.rough ? 2 : 1) {
            b.push().turnY(i * 45 + 22.5f).move(0, 5.8f, squid ? 3.6f : 3.2f).turnX(squid ? 0 : -8 - 46 * Feel.jump(m));
            Bricks.arm(b, t, b.rough ? 3 : 4, (squid ? 1.7f : 2.1f) * (b.rough ? 1.33f : 1), squid ? 1.8f : 2.7f, squid ? 1.4f : 1.3f, squid ? 5 : 17, squid ? 9 : 6, i, main, style == RINGS ? c[3] : main, mix(main, tip, 0.5f), tip);
            b.pop();
        }
        Bricks.tower(b, 5, squid ? new float[]{8.6f, 1, 8.6f, 9.6f, 10, 9.6f, 8, 1, 8} : new float[]{9.6f, 1, 9.6f, 11, 7.6f, 11, 9.6f, 1.1f, 9.6f, 6.6f, 0.9f, 6.6f}, dark, main, main, main);
        float front = squid ? 4.8f : 5.5f, top = squid ? 17 : 15.6f;
        b.bright(squid || style == RINGS).skin(SMOOTH);
        if (!b.rough) for (int i = 1; i < 4; i++) {
            b.push().turnY(i * 90);
            if (style == RINGS) b.pixels(RING, -3.6f + i % 2, 7 + i % 2, front + 0.04f, 1, 0, mix(c[3], 0x9CD0FF, 0.5f + 0.5f * wave(t + i * 0.2f, 0.6f))).pixels(RING, 1.6f, 10.4f, front + 0.04f, 0.6f, 0, c[3]);
            else b.pixels(SPOTS, -4.6f, 6.6f, front + 0.04f, 0.92f, 0, c[3]);
            b.pop();
        }
        b.bright(false);
        Bricks.face(b.bright(squid || style == KRAKEN), t, m, squid ? 2.4f : 2.8f, squid ? 9.6f : 9.8f, front, squid ? 0.75f : 0.85f, 16, style == KRAKEN ? new int[]{0xFFD23C, 0xFFFFFF, 0xFFD23C, 0} : squid ? new int[]{0xD8FFFA, 0xFFFFFF, 0x7CF6E6, 0} : new int[]{0x23102E, 0xFFFFFF, 0x4A1E46, mix(c[2], 0xFF5C8A, 0.55f)});
        b.bright(false);
        if (m.hat != null) m.wearHat(b, t, top, 0, 9.5f);
        else octopusHat(b, t, m, style, top);
        b.skin(GRAIN).pop();
        if (squid) {
            Bricks.sparks(b, t, 7, 4, 1, 7, 0.5f, 350, 0x7CF6E6, 0xD8FFFA, 0x2FB8B0);
            Bricks.halo(b, 4.5f, 16, 0x3FE8DC, 0.5f);
        }
        if (style == CHERRY) Props.petals(b, t, b.rough ? 2 : 5, 5, 9, 9, 360);
        Feel.show(b, t, m, squid ? 9 : 8.6f);
    }

    /** What an octopus wears if its owner gives it nothing else. */
    private static void octopusHat(Brush b, float t, Motion m, int style, float y) {
        switch (style) {
            case 0 -> {
                b.push().move(2.2f, y - 0.3f, 0).turnZ(-13 + 3 * wave(t, 0.4f)).skin(FUR);
                b.on(0, 0, 0, 6.6f, 0.7f, 6.6f, 0x20202A).on(0, 0.7f, 0, 4.4f, 3.8f, 4.4f, 0x2A2A36).on(0, 0.75f, 0, 4.8f, 1.1f, 4.8f, m.color).pop();
            }
            case RED -> {
                b.push().move(0, y - 0.2f, 0).turnZ(8).skin(FUR);
                b.on(0, 0, 0, 7.4f, 1.6f, 7.4f, 0xF6F8FC).on(0, 1.6f, 0, 6, 1.4f, 6, 0xFFFFFF).on(0, 0.5f, 0, 7.6f, 0.6f, 7.6f, 0x2F5FB8).cube(0, 0.9f, 3.85f, 1.4f, 1.4f, 0.2f, 0xFFD23E).pop();
            }
            case KRAKEN -> {
                for (int k = -1; k <= 1; k += 2) {
                    b.push().move(k * 3.6f, y - 1.6f, 0).turnZ(-k * 24).skin(SMOOTH).on(0, 0, 0, 2, 2, 2, 0xE8DCBC).taper(0, 2, 0, 1.8f, 1.8f, 3, 0.3f, 0.3f, 0xFFF6DC);
                    b.pop();
                }
                // it caught a ship
                b.push().move(9, 8 + 0.8f * wave(t, 0.5f), 1.5f).turnZ(12 * wave(t, 0.37f)).turnY(-24).skin(WOOD);
                b.on(0, 0, 0, 5, 1.6f, 2.6f, 0x9A6A3C).on(0, 1.6f, 0, 6.4f, 0.8f, 3, 0xB07C48).on(0, 2.4f, 0, 0.6f, 4.6f, 0.6f, 0x6B4A2C);
                b.skin(FUR).on(0, 3.4f, 0.4f, 3.6f, 2.8f, 0.3f, 0xF4EFE0).on(0.9f, 6.4f, 0, 1.6f, 0.9f, 0.2f, 0x23232B).pop();
                b.push().move(5.6f, 6.4f, 1.5f).turnZ(66).skin(GRAIN).on(0, -4, 0, 2, 4.4f, 2, 0x2A6A62).pop();
            }
            case CHERRY -> {
                float[] at = {-3, 0.4f, 2.6f, 1.6f, 0.6f, 3.4f, 3.4f, 0.2f, -1, -1.4f, 0.8f, -2};
                for (int i = 0; i < 4; i++) b.push().move(at[i * 3], y - 0.6f + at[i * 3 + 1], at[i * 3 + 2]).turnY(i * 70).turnX(-64).skin(SMOOTH).pixels(BLOSSOM, -1.8f, -1.8f, 0, 1.2f, 0.5f, i % 2 == 0 ? 0xFFFFFF : 0xFFD6E6, 0xFFC83C).pop();
            }
            default -> {
            }
        }
    }

    // ---------- the robot ----------

    /** Colors of a robot: its shell, the shell in the shadow, its joints, the light of its face (0 for the theme color), the light of its engines. */
    private static final int[][] ROBOTS = {{0xF2F5FA, 0xC9D0DC, 0x8B93A5, 0, 0x7CD8FF}, {0xE08A5A, 0xB8653C, 0x8A4A2E, 0x7CF0C0, 0xFFB45A}, {0x4A4E5A, 0x33363F, 0x24262E, 0xFF3A2C, 0xFF5A3C}, {0xFFD65C, 0xE0A32A, 0xA8741A, 0xFFF0B0, 0xFFD27A},
            {0x5CE08C, 0x35B566, 0x23854A, 0xC8FF6A, 0x9CFF7A}, {0xE4DAC0, 0xC4B794, 0x8F8468, 0x5CFF7A, 0xFFB45A}};
    private static final int COPPER = 1, REDSTONE = 2, FROGBOT = 4, RETRO = 5;
    /** The face on the screen: one for each mood, a blink, and what it shows now and then. */
    private static final String[][] EMOTES = {{".aa...aa.", ".aa...aa.", ".aa...aa.", ".........", "...aaa..."}, {".a.....a.", "a.a...a.a", ".........", "..aaaaa..", "...aaa..."}, {".........", ".........", "aaa...aaa", ".........", "...aa...."},
            {"aaa...aaa", "a.a...a.a", "aaa...aaa", ".........", ".a.a.a.a."}, {"a.......a", ".aa...aa.", "..a...a..", "..aaaaa..", ".a.....a."}, {".........", ".........", ".aa...aa.", ".........", "...aaa..."},
            {"..aa.aa..", "..aaaaa..", "..aaaaa..", "...aaa...", "....a...."}, {"...aaaa..", "...a..a..", "...a..a..", "..aa.aa..", "..aa.aa.."}, {".aa...aa.", ".aa...aa.", "...aaa...", "..aaaaa..", "..a...a.."}, {".aa......", ".aa......", ".aa..aaa.", ".........", "...aaa..."}};
    private static final String[] RUST = {"aa........", "aaa....a..", ".a........", "........aa", "..a....aaa", ".......aa."}, WIRE = {"....a....", "aaaaa....", "a...aaaaa", "a.......a"};

    static void robot(Brush b, float t, Motion m) {
        int style = m.style;
        int[] c = style < ROBOTS.length ? ROBOTS[style] : new int[]{mix(m.color, 0xFFFFFF, 0.15f), mix(m.color, 0, 0.2f), 0x5A6272, 0xFFFFFF, m.color};
        int shell = Bricks.feel(c[0], m), shade = Bricks.feel(c[1], m), joint = c[2], face = c[3] == 0 ? mix(m.color, 0xFFFFFF, 0.35f) : c[3];
        Bricks.start(b, t, m).move(0, 0.8f * wave(t, 0.5f), 0).skin(METAL);
        // the engines
        for (int k = -1; k <= 1; k += 2) {
            b.skin(METAL).on(k * 1.9f, 2.4f, 0, 2.6f, 1.6f, 2.6f, joint);
            b.bright(true).push().move(k * 1.9f, 2.4f, 0).turnX(180);
            Bricks.flame(b, t * 2, 2, 3.4f + Feel.jump(m) * 2, k + 4, mix(c[4], 0xFFFFFF, 0.7f), c[4], alpha(c[4], 0.6f));
            b.pop().bright(false);
        }
        Bricks.tower(b, 3.8f, new float[]{5.4f, 0.8f, 4.4f, 7, 4, 5.4f}, shade, shell);
        if (!b.rough) b.bright(true).skin(SMOOTH).cube(1.6f, 6.8f, 2.75f, 1.2f, 1.2f, 0.1f, fract(t * 0.8f) < 0.5f ? face : mix(face, 0, 0.6f)).bright(false).cube(-1.3f, 6.6f, 2.75f, 2.2f, 1.6f, 0.1f, joint);
        // what it carries on its back
        b.skin(METAL).on(0, 4.8f, -3.4f, 4.6f, 3, 1.6f, joint).bright(true).cube(0, 6.3f, -4.25f, 2.6f, 0.8f, 0.1f, face).bright(false);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 3.6f, 7.8f, 0).turnZ(k * (14 + 16 * Math.max(0, wave(t + k * 0.15f, 0.6f)) + 100 * Feel.jump(m))).turnX(-16);
            b.cube(k * 0.8f, 0, 0, 1.6f, 1.8f, 1.8f, joint).on(k * 1.2f, -3.6f, 0, 1.8f, 3.4f, 1.8f, shell);
            if (!b.rough) b.on(k * 0.5f, -4.8f, 0, 0.6f, 1.3f, 1.4f, joint).on(k * 1.9f, -4.8f, 0, 0.6f, 1.3f, 1.4f, joint);
            b.pop();
        }
        b.push().move(0, 8.6f, 0).turnY(10 * wave(t, 0.13f)).turnZ(3 * wave(t, 0.21f));
        b.on(0, -0.2f, 0, 3, 1.2f, 3, joint);
        Bricks.tower(b, 0.8f, new float[]{11, 0.8f, 8, 13, 7.6f, 9.6f, 11, 0.8f, 8}, shade, shell, shell);
        for (int k = -1; k <= 1; k += 2) {
            b.cube(k * 7, 5, 0, 1.2f, 3.6f, 3.6f, joint);
            if (!b.rough) b.bright(true).cube(k * 7.7f, 5, 0, 0.4f, 1.6f, 1.6f, face).bright(false);
        }
        b.skin(SMOOTH).cube(0, 5.2f, 4.85f, 11, 6.6f, 0.3f, 0x10131C);
        b.bright(true).pixels(emote(t, m.mood), -4.5f, 2.8f, 5.05f, 1, 0, face).bright(false);
        details(b, t, style);
        if (m.hat != null) m.wearHat(b, t, 10, 0, 11);
        else antenna(b, t, m, style, joint, face);
        b.pop();
        Bricks.halo(b, 2, 14, c[4], 0.4f);
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, 10);
    }

    /** What the screen shows right now. */
    private static String[] emote(float t, int mood) {
        int part = (int) (t / 3.4f);
        if (mood != Motion.CALM) return EMOTES[mood];
        if (fract(t / 3.4f) > 0.55f && rnd(part + 11) > 0.35f) return EMOTES[6 + (int) (rnd(part) * 4)];
        return fract(t * 0.31f) > 0.95f ? EMOTES[5] : EMOTES[0];
    }

    /** The parts only one kind of robot has. */
    private static void details(Brush b, float t, int style) {
        b.skin(SMOOTH);
        if (style == COPPER && !b.rough) for (int i = 1; i < 4; i++) b.push().turnY(i * 90).pixels(RUST, -4, 2.2f, i == 2 ? 4.84f : 6.54f, 0.9f, 0, 0x5FB89C).pop();
        if (style == REDSTONE && !b.rough) for (int i = 1; i < 4; i++) b.bright(true).push().turnY(i * 90).pixels(WIRE, -4.5f, 3, i == 2 ? 4.84f : 6.54f, 1, 0, mix(0x7A1410, 0xFF3A2C, 0.5f + 0.5f * wave(t - i * 0.2f, 0.9f))).pop().bright(false);
        if (style == FROGBOT) for (int k = -1; k <= 1; k += 2) b.skin(METAL).on(k * 3.8f, 9.4f, 1.6f, 4, 3.6f, 4, 0x5CE08C).skin(SMOOTH).cube(k * 3.8f, 11.3f, 3.65f, 3, 2.8f, 0.2f, 0xF6FFF2).cube(k * 3.7f, 11.2f, 3.8f, 1.6f, 1.9f, 0.2f, 0x0D2017);
        if (style == RETRO) b.skin(SMOOTH).cube(4.6f, 1.55f, 4.85f, 1.8f, 0.7f, 0.2f, 0xD8453C).cube(-3.6f, 1.55f, 4.85f, 3.6f, 0.5f, 0.2f, 0x8F8468);
    }

    /** What stands on the head of a robot: a lamp, a lightning rod, a redstone torch, or two rods like on an old television. */
    private static void antenna(Brush b, float t, Motion m, int style, int joint, int light) {
        boolean on = fract(t * 1.1f) < 0.5f;
        float bend = 7 * wave(t, 0.7f) - 14 * m.swayX;
        switch (style) {
            case COPPER -> b.skin(METAL).on(0, 10, 0, 1.2f, 3.6f, 1.2f, 0xC8764A).on(0, 13.6f, 0, 2.6f, 2.6f, 2.6f, 0xE99A6A);
            case REDSTONE -> b.skin(WOOD).on(0, 10, 0, 1.4f, 3.4f, 1.4f, 0x7A5A38).bright(true).skin(SMOOTH).on(0, 13, 0, 1.8f, 1.8f, 1.8f, on ? 0xFF5A3C : 0x8E1E14).bright(false);
            case FROGBOT -> {
            }
            case RETRO -> {
                for (int k = -1; k <= 1; k += 2) b.push().move(0, 10, 0).turnZ(-k * 34 + bend).skin(METAL).on(0, 0, 0, 0.6f, 4.6f, 0.6f, joint).on(0, 4.6f, 0, 1.2f, 1.2f, 1.2f, 0x3A3A44).pop();
            }
            default -> {
                b.push().move(0, 10, 0).turnZ(bend).skin(METAL).on(0, 0, 0, 1.6f, 0.6f, 1.6f, joint).on(0, 0.6f, 0, 0.7f, 2.6f, 0.7f, joint);
                b.bright(true).skin(SMOOTH).on(0, 3, 0, 1.9f, 1.9f, 1.9f, on ? light : mix(light, 0, 0.55f)).bright(false).pop();
            }
        }
    }

    // ---------- the planets ----------

    /** The seven layers of every planet from the bottom to the top. The slime planet and the cube earth are no balls. */
    private static final int[][] PLANETS = {{0xC98A50, 0xE8B070, 0xD9975A, 0xF6D8A4, 0xE0A062, 0xF3C98A, 0xC98A50}, {0xF4FAFF, 0x2F74D0, 0x3D8AE6, 0x3D8AE6, 0x3D8AE6, 0x2F74D0, 0xF4FAFF}, {0xA9AFBC, 0xC4C9D4, 0xCDD2DC, 0xD6DAE2, 0xCDD2DC, 0xC4C9D4, 0xB4BAC6},
            {0xF2E6DC, 0xB4492A, 0xD0603A, 0xDE7046, 0xC85634, 0xB4492A, 0xFFF6EE}, {0x07060C, 0x0B0912, 0x100D1A, 0x120F1E, 0x100D1A, 0x0B0912, 0x07060C}};
    private static final int EARTH = 1, MOON = 2, MARS = 3, HOLE = 4, SLIME = 5, CUBE = 6;
    private static final String[] LAND = {".aa....a", "aaaa...a", ".aaab...", "..a..bb.", "..aa.bbb", "...a..b.", ".......b"}, CRATERS = {".aaa....", "abba..aa", "aaa...ab", ".....aaa", ".aa.....", "aba..a..", ".a......"},
            CANYON = {"a.......", ".aaa..a.", "....aaa.", "aa......", ".aaa.aaa", "...aa...", "a......a"}, /* only the corners of the front: the middle is for the face */ EDGE = {"aaa...bb", "........", "........", "........", "........", "aa....bb", "aaa..bbb"}, GRASS = {"aaaaaaaaaaa", "aa.aaa.aa.a", ".a..a...a.."};

    static void saturn(Brush b, float t, Motion m) {
        int style = m.style;
        Bricks.start(b, t, m).move(0, 8.4f + 0.6f * wave(t, 0.35f), 0).turnZ(style == CUBE ? 3 * wave(t, 0.2f) : 9 + 4 * wave(t, 0.2f));
        float front = 6, top = 6;
        if (style == SLIME) {
            b.skin(SMOOTH).cube(0, 0, 0, 7.6f, 7.6f, 7.6f, 0x4FC95A).cube(0, 0, 0, 12, 12, 12, Bricks.feel(0x9068E87A, m)).bright(true).cube(-4, 4, 6.05f, 1.6f, 1.6f, 0.05f, 0xD0FFFFFF).bright(false);
        } else if (style == CUBE) {
            front = 5.5f;
            top = 4.4f;
            cubeEarth(b, t, m);
        } else globe(b, t, m, style, PLANETS[style]);
        int[] look = style == HOLE ? new int[]{0xFFE9B0, 0xFFFFFF, 0xFFB45A, 0} : style == EARTH ? new int[]{0x0E1C3A, 0xFFFFFF, 0x14284E, 0xFFA0B8} : new int[]{0x2A160C, 0xFFFFFF, 0x5A2E18, 0xFF8F78};
        Bricks.face(b.bright(style == HOLE), t, m, 2.2f, 0.9f, front, 20, look);
        b.bright(false);
        m.wearHat(b, t, top, 0, 9);
        if (style == 0 || style == HOLE) ring(b, t, style == HOLE);
        else moons(b, t, style);
        if (style != CUBE && style != SLIME) Bricks.halo(b, 0, 30, style == HOLE ? 0xFF9A3C : PLANETS[style][3], style == HOLE ? 0.8f : 0.4f);
        b.skin(GRAIN).pop();
        if (!b.rough) for (int i = 0; i < 4; i++) Props.glint(b, sin(i * 137) * 5.4f, 4.2f + 7 * (rnd(i + 3) - 0.5f), cos(i * 137) * 5.4f, 1.8f, t, i + 150, 0xDCE6FF);
        Feel.show(b, t, m, style == CUBE ? 9.4f : 7.8f);
    }

    /** A ball in steps, 12 wide, around 0, 0, 0, with the pictures of its surface. */
    private static void globe(Brush b, float t, Motion m, int style, int[] layers) {
        Bricks.ball(b, m, layers);
        String[] map = style == EARTH ? LAND : style == MOON ? CRATERS : style == MARS ? CANYON : null;
        if (map == null || b.rough) return;
        int a = style == EARTH ? 0x4FB85A : style == MOON ? 0xA2A8B6 : 0x9E3C20, d = style == EARTH ? 0x8CC860 : 0x8A90A0;
        b.skin(SMOOTH).pixels(EDGE, -4, -3.5f, 6.05f, 1, 0, a, d);
        for (int i = 1; i < 4; i++) b.push().turnY(i * 90).pixels(map, -4, -3.5f, 6.05f, 1, 0, a, d).pop();
        b.push().move(0, 6.03f, 0).turnX(-90).pixels(map, -3, -3, 0, 0.75f, 0, a, d).pop();
        if (style == MOON && m.hat == null) b.skin(METAL).on(1.6f, 6, -1, 0.5f, 5, 0.5f, 0xE8ECF2).skin(FUR).box(1.8f, 8.6f + 0.1f * wave(t, 0.8f), -1.1f, 3.6f, 2.4f, 0.3f, m.color);
    }

    /** A ring out of two rows of small blocks. Around a black hole they glow and fall in. */
    private static void ring(Brush b, float t, boolean hole) {
        int n = b.rough ? 6 : 14;
        b.push().turnX(13).turnY(t * (hole ? 70 : 24)).skin(hole ? SMOOTH : GRAIN).bright(hole);
        for (int i = 0; i < n; i++) {
            float w = b.rough ? 7 : 2.7f, in = hole ? fract(t * 0.35f + i * 0.37f) : 0;
            b.push().turnY(i * 360f / n);
            b.on(0, -0.35f, 8.6f, w, 0.7f, 1.7f, hole ? 0xFFF2C8 : 0xF3DEB0);
            if (hole) b.on(0, -0.3f, 12.4f - 3 * in, w * (1 - 0.4f * in), 0.6f, 1.4f, ramp(EMBERS, 1 - in));
            else b.on(0, -0.3f, 10.9f, w * 1.2f, 0.6f, 1.6f, i % 2 == 0 ? 0xC79CE0 : 0xB487D2);
            b.pop();
        }
        b.bright(false).pop();
    }

    private static final int[] EMBERS = {0xFFE9A8, 0xFFB03C, 0xF0641E, 0x8E2A4A};

    /** What flies around the other planets: moons, a cloud, or small slimes. */
    private static void moons(Brush b, float t, int style) {
        b.skin(GRAIN);
        for (int i = 0; i < 2; i++) {
            float a = t * (50 - i * 16) + i * 170, x = sin(a) * 10.5f, y = 3 * sin(a + 40 + i * 90), z = cos(a) * 10.5f;
            b.push().move(x, y, z).turnY(a);
            if (style == SLIME) b.skin(SMOOTH).cube(0, 0, 0, 2.6f, 0xB068E87A).cube(0, 0, 0, 1.4f, 0x4FC95A);
            else if (style == CUBE || style == EARTH && i == 1) b.skin(SMOOTH).cube(0, 0, 0, 4.4f, 1.2f, 2.2f, 0xFFFFFF).cube(0.6f, 0.9f, 0, 2.4f, 0.9f, 1.6f, 0xF4F9FF);
            else if (style == MARS) b.cube(0, 0, 0, i == 0 ? 1.8f : 1.3f, 0xA08674);
            else if (i == 0) b.cube(0, 0, 0, 2.4f, style == MOON ? 0x4C93DB : 0xCDD3DE);
            b.pop();
        }
    }

    /** The world as we know it: a block of grass with a pond and a tree. */
    private static void cubeEarth(Brush b, float t, Motion m) {
        b.skin(GRAIN).on(0, -6, 0, 11, 8, 11, Bricks.feel(0x9A6B45, m)).on(0, 2, 0, 11.5f, 2.4f, 11.5f, Bricks.feel(0x6CBF4A, m)).on(0, -6.6f, 0, 9, 0.6f, 9, 0x7C7F86);
        b.skin(SMOOTH);
        if (!b.rough) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(GRASS, -5.5f, i == 0 ? 0.6f : -0.4f, 5.56f, 1, 0, 0x5CAE3E).pop();
        b.box(-4.8f, 4.36f, 0.4f, 4.4f, 0.12f, 4, 0x4C9CF0).box(-3.4f, 4.38f, -0.8f, 3, 0.12f, 1.4f, 0x4C9CF0);
        if (m.hat != null) return;
        b.push().move(2.6f, 4.4f, -1.8f).turnZ(2 * wave(t, 0.4f)).skin(WOOD).on(0, 0, 0, 1.4f, 3, 1.4f, 0x7A5632).skin(GRAIN).on(0, 2.4f, 0, 5, 2.6f, 5, 0x3F9A3C).on(0, 5, 0, 3.2f, 1.4f, 3.2f, 0x4FB048).pop();
        b.skin(SMOOTH).on(3.4f, 4.4f, 3.4f, 0.9f, 1.3f, 0.9f, 0xE8443C).on(-3, 4.4f, -3.4f, 0.9f, 1.3f, 0.9f, 0xFFD23E);
    }

    // ---------- the fire spirit ----------

    /** Colors of a flame: outside, its tips, inside, the heart of the fire, and the sparks. */
    private static final int[][] FLAMES = {{0xFF6A1E, 0xE8321A, 0xFFB02E, 0xFFE678, 0xFF8A2A}, {0x1FA0D8, 0x1468B0, 0x4FE0F0, 0xD0FFFF, 0x5CF0F4}, {0x3CC24A, 0x1E8A4A, 0x9CF05A, 0xF0FFB0, 0x8CF06A}, {0xA040F0, 0x6A22C0, 0xE07CFF, 0xFFD8FF, 0xC86CFF},
            null, {0x9CD8FF, 0x6CB4F4, 0xD8F2FF, 0xFFFFFF, 0xE8F8FF}};
    private static final int BLAZE = 4, FROST = 5;
    private static final String[] INSIDE = {"....a....", "...aa....", "...aaa.a.", ".a.aaa.aa", ".aaaaaaaa", "aaaaaaaaa", "aaaaaaaaa", ".aaaaaaa."}, HEART_OF_FIRE = {"..aaa..", ".aaaaa.", "aaaaaaa", "aaaaaaa", ".aaaaa."};

    static void flame(Brush b, float t, Motion m) {
        int style = m.style;
        if (style == BLAZE) {
            blaze(b, t, m);
            return;
        }
        int[] c = style < FLAMES.length ? FLAMES[style] : new int[]{m.color, mix(m.color, 0, 0.3f), mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0xFFFFFF, 0.8f), mix(m.color, 0xFFFFFF, 0.2f)};
        int out = Bricks.feel(c[0], m), tip = Bricks.feel(c[1], m);
        Bricks.start(b, t, m).bright(true).skin(SMOOTH);
        Bricks.tower(b, 0.6f, new float[]{7, 1.4f, 7, 9.6f, 2, 9.6f, 11, 4.4f, 11}, out, out, out);
        // the upper part dances
        b.push().move(0, 8.4f, 0);
        for (int i = 0; i < 4; i++) {
            float w = 9.4f - i * 2.3f, h = 2.5f + 0.4f * wave(t - i * 0.1f, 1.9f);
            b.on(0, 0, 0, w, h, w, mix(out, tip, i / 3f));
            b.move((0.35f + i * 0.3f) * wave(t - i * 0.12f, 1.1f) - m.swayX * 1.4f, h, 0.4f * wave(t - i * 0.12f, 0.8f) - m.swayZ * 1.6f);
        }
        b.pop();
        for (int i = 0; i < 4; i++) {
            b.push().turnY(45 + i * 90).move(0, 6.6f, 5.6f).size(1 + 0.2f * Feel.jump(m));
            Bricks.flame(b, t, 3, 4.6f, i, out, mix(out, tip, 0.5f), tip);
            b.pop();
            b.push().turnY(i * 90).pixels(INSIDE, -4.5f, 0.9f, 5.54f, 1, 0, c[2]);
            if (i == 0 || !b.rough) b.pixels(HEART_OF_FIRE, -3.5f, 1.3f, 5.58f, 1, 0, c[3]);
            b.pop();
        }
        for (int k = -1; k <= 1; k += 2) b.push().move(k * 7, 3.6f + 1.2f * wave(t + k * 0.2f, 0.7f) + 4 * Feel.jump(m), 1.6f).turnZ(k * 20 * wave(t, 0.9f)).cube(0, 0, 0, 2.6f, 2.6f, 2.6f, out).cube(0, 0, 0.8f, 1.6f, 1.6f, 1.4f, c[2]).pop();
        b.bright(false);
        Bricks.face(b, t, m, 2.2f, 4.8f, 5.6f, 22, new int[]{mix(c[1], 0, 0.75f), 0xFFFFFF, mix(c[1], 0, 0.6f), mix(c[0], 0xFFFFFF, 0.15f)});
        m.wearHat(b, t, 10.6f, 0, 8.5f);
        b.pop();
        if (style == FROST) {
            for (int i = 0; i < 4; i++) {
                b.push().turnY(t * 40 + i * 90).move(0, 2.4f + 1.2f * wave(t + i * 0.4f, 0.5f), 5).size(0.5f).turnX(20).skin(GEM).bright(true);
                b.taper(0, 0, 0, 1.8f, 1.8f, 3.6f, 0, 0, 0xE0F6FF);
                b.turnX(180).taper(0, 0, 0, 1.8f, 1.8f, 2, 0, 0, 0xA8DCFF);
                b.bright(false).pop();
            }
            Props.snow(b, t, 5, 4, 9, 9, 0xFFFFFF, 81);
        } else Bricks.sparks(b, t, 8, 3.2f, 3, 9, 0.55f, 370, c[4], c[2], c[1]);
        Bricks.halo(b, 3.6f, 18, c[0], 0.75f);
        b.skin(GRAIN);
        Feel.show(b, t, m, 9);
    }

    /** The real blaze, only friendlier: a head, and rods that turn around it. */
    private static void blaze(Brush b, float t, Motion m) {
        int gold = Bricks.feel(0xF2B632, m);
        Bricks.start(b, t, m).bright(true).skin(GRAIN);
        Bricks.tower(b, 7.4f, new float[]{8, 1.2f, 8, 9, 6.6f, 9, 8, 0.8f, 8}, 0xB8701A, gold, 0xFFDC6E);
        Bricks.face(b.bright(false), t, m, 2.2f, 11.6f, 4.5f, 22, new int[]{0x3A1A08, 0xFFFFFF, 0x5A2A0C, 0xFF7A3C});
        m.wearHat(b, t, 16, 0, 8.4f);
        b.bright(true).skin(GRAIN);
        for (int i = 0; i < 12; i++) {
            int row = i / 4;
            b.push().turnY((row % 2 == 0 ? 1 : -1) * t * (70 - row * 12) + i * 90 + row * 30).move(0, 4.2f - row * 2.1f + 0.7f * wave(t + i * 0.3f, 0.6f) + 2 * Feel.jump(m), 8.8f - row * 2.2f);
            b.on(0, 0, 0, 1.8f, 5, 1.8f, i % 2 == 0 ? 0xE09A20 : 0xF2B632);
            if (!b.rough) b.on(0, 1.4f, 0, 1.9f, 1.4f, 1.9f, 0xFFE27A);
            b.pop();
        }
        b.bright(false);
        Bricks.halo(b, 11, 30, 0xFFA02A, 0.6f);
        b.pop();
        if (!b.rough) for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.4f + i / 5f), old = b.fade((1 - p) * 0.8f);
            b.skin(GRAIN).cube(1.8f * sin(i * 140 + p * 60), 6 + 6 * p, 1.8f * cos(i * 140 + p * 60), 0.7f + p, 0x3A3A40);
            b.unfade(old);
        }
        Feel.show(b, t, m, 8.6f);
    }

    // ---------- the balloon ----------

    private static final int CREEPER = 1, GHAST = 2, LOVE = 3, ONE = 4;
    private static final String[] FROG_EYE = {"bbbb", "baaC", "baab", "bbbb"}, SSS = {"aa..aa", "aa..aa", "..aa..", ".aaaa.", ".aaaa.", ".a..a."}, LEAVES = {"..aa...b..", "b..a..bb..", "bb......aa", "...bb...a.", ".a..b.....", "aa....b..a", "......bb.."},
            TEARS = {"aa....aa", ".a....a.", ".a....a."}, HEARTS = {"..aaa...aaa..", ".aaaaa.aaaaa.", "aaaaaaaaaaaaa", "aaaaaaaaaaaaa", "aaaaaaaaaaaaa", "aaaaaaaaaaaaa", ".aaaaaaaaaaa.", "..aaaaaaaaa..", "...aaaaaaa...", "....aaaaa....", ".....aaa.....", "......a......"},
            HEART_IN = {".............", "..aaa...aaa..", ".aaaaa.aaaaa.", ".aaaaaaaaaaa.", ".aaaaaaaaaaa.", ".aaaaaaaaaaa.", "..aaaaaaaaa..", "...aaaaaaa...", "....aaaaa....", ".....aaa.....", "......a......", "............."},
            FIRST = {"...aaaaa..", "..aaaaaa..", ".aaaaaaa..", "aaaaaaaa..", "aaaaaaaa..", "...aaaaa..", "...aaaaa..", "...aaaaa..", "...aaaaa..", ".aaaaaaaaa", ".aaaaaaaaa", ".aaaaaaaaa"}, GLEAM = {".aa", "a..", "a.."};

    static void balloon(Brush b, float t, Motion m) {
        int style = m.style;
        int c = Bricks.feel(m.pick(0x4ADE80, 0x58B84C, 0xF4F6F8, 0xF2405A, 0xFFCF3E, m.color), m), d = mix(c, 0, 0.3f), l = mix(c, 0xFFFFFF, 0.4f);
        Bricks.start(b, t, m).turnZ(5 * wave(t, 0.27f) - 8 * m.swayX).turnX(-m.swayZ * 14);
        b.push().move(0, 6.4f, 0).skin(SMOOTH);
        Bricks.arm(b, t, 4, 1.7f, 0.5f, 0.5f, 0, 9, 3, 0xE8F2EC, 0xC8D6CE);
        b.pop().skin(GRAIN).on(0, 5.6f, 0, 2.6f, 0.9f, 2.6f, d).on(0, 6.5f, 0, 1.6f, 0.8f, 1.6f, c);
        b.push().move(0, 7.2f, 0);
        float top = 11, shine = 5.4f;
        switch (style) {
            case CREEPER -> {
                Bricks.tower(b, 0, new float[]{7, 1, 7, 10.6f, 9.6f, 10, 9, 0.8f, 8.6f}, d, c, l);
                for (int i = b.rough ? 4 : 1; i < 4; i++) b.skin(SMOOTH).push().turnY(i * 90).pixels(LEAVES, -4.6f, 1.8f, i == 2 ? 5.04f : 5.34f, 0.95f, 0, l, d).pop();
                if (m.mood == Motion.CALM) b.skin(SMOOTH).pixels(SSS, -3.9f, 1.8f, 5.05f, 1.3f, 0, 0x12201A);
                else Bricks.face(b, t, m, 2.4f, 7, 5, 24, new int[]{0x12201A, 0xFFFFFF, 0x12201A, 0});
                shine = 5;
            }
            case GHAST -> {
                Bricks.tower(b, 1.6f, new float[]{11, 8.6f, 11, 9.4f, 0.8f, 9.4f}, c, 0xFFFFFF);
                for (int i = 0; i < (b.rough ? 4 : 8); i++) b.push().move(sin(i * 45) * 3.9f, 1.8f, cos(i * 45) * 3.9f).turnX(10 * wave(t + i * 0.23f, 0.6f)).turnZ(8 * wave(t + i * 0.31f, 0.5f)).on(0, -2.4f - i * 3 % 5 * 0.5f, 0, 1.6f, 2.6f + i * 3 % 5 * 0.5f, 1.6f, i % 2 == 0 ? 0xE2E6EC : 0xCDD3DC).pop();
                b.skin(SMOOTH).pixels(TEARS, -3.8f, 2.6f, 5.53f, 0.95f, 0, 0xC4CBD6);
                Bricks.face(b, t, m, 2.5f, 7, 5.5f, 24, Bricks.FACE);
                shine = 5.5f;
            }
            case LOVE -> {
                b.skin(SMOOTH);
                Bricks.layers(b, HEARTS, HEART_IN, 0, -0.4f, 5, 8, new int[]{d}, c);
                Bricks.face(b, t, m, 2.3f, 6.6f, 4, 24, new int[]{0x3E0A18, 0xFFFFFF, 0x5E1024, 0xFF9CB0});
                shine = 4;
            }
            case ONE -> {
                b.skin(SMOOTH);
                Bricks.slab(b, FIRST, 0, 0, 5, mix(c, 0xFFE46A, 0.4f));
                Bricks.face(b.push().move(0.5f, 0, 0), t, m, 1.5f, 9.2f, 2.5f, 0.6f, 24, new int[]{0x3E2408, 0xFFFFFF, 0x5E3A10, 0xFF9A5C});
                b.pop();
                top = 12;
                shine = 0;
            }
            case 0 -> {
                Bricks.tower(b, 0, new float[]{6.6f, 1, 6.6f, 9.6f, 1.2f, 9, 12, 6.8f, 10.8f, 10, 1, 9}, d, d, c, l);
                for (int k = -1; k <= 1; k += 2) b.skin(GRAIN).on(k * 3.5f, 8.4f, 2, 4.4f, 4.4f, 4.4f, c).on(k * 3.5f, 12.8f, 2, 3.4f, 0.6f, 3.4f, l);
                b.skin(SMOOTH);
                Feel.eyes(b, t, m, 3.5f, 10.7f, 4.2f, 0.9f, 24, 0x0D2017, FROG_EYE, 0x0D2017, 0xF8FFF4, 0xFFFFFF);
                Feel.mouth(b, t, m, 5.2f, 5.4f, 1.3f, 0x176B38);
                Bricks.cheeks(b, m, 4.4f, 5.6f, 5.4f, 1, 0xFF9DB0);
                top = 14;
            }
            default -> {
                Bricks.tower(b, 0, new float[]{5, 1, 5, 8.4f, 1.4f, 8.4f, 11, 6.4f, 11, 9, 1.4f, 9, 5.6f, 0.8f, 5.6f}, d, d, c, c, l);
                Bricks.face(b, t, m, 2.5f, 6.4f, 5.5f, 24, Bricks.FACE);
                shine = 5.5f;
            }
        }
        // light on the skin
        if (shine > 0) b.skin(SMOOTH).bright(true).pixels(GLEAM, -4.6f, style == 0 ? 6 : style == LOVE ? 7.4f : 7.8f, shine + 0.06f, 0.9f, 0, 0xD0FFFFFF).bright(false);
        m.wearHat(b, t, top, 0, 9);
        b.pop().skin(GRAIN).pop();
        Feel.show(b, t, m, top / 2 + 3.4f);
    }
}
