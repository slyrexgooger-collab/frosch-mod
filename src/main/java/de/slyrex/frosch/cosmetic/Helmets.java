package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Hats.*;

/** Helmets and hoods: they go around the whole head but leave the face free. The head is the same as in {@link Hats}. */
final class Helmets {
    private Helmets() {
    }

    /** The helmets that came with version 4. */
    static void list() {
        Wardrobe.hat("creeper", "Creeper hood", 6.5f, Helmets::creeper)
                .style("Creeper", 0x62B94E, 0x0F1A0D).style("Charged", 0x62B94E, 0x5CB8FF).style("Zombie", 0x5E9E50, 0x2A9AA0).style("Skeleton", 0xC6C8CC, 0x26272B).style("Enderman", 0x1D1D24, 0xE79BFF).style("Pink", 0xF59AC0, 0x4A1030)
                .style("Theme", 0x4ADE80, 0x0D2017).fresh();
        Wardrobe.hat("shulker", "Shulker shell", 7, Helmets::shulker)
                .style("Wild", SHELLS[0]).style("White", SHELLS[1]).style("Orange", SHELLS[2]).style("Magenta", SHELLS[3]).style("Light blue", SHELLS[4]).style("Yellow", SHELLS[5]).style("Lime", SHELLS[6]).style("Pink", SHELLS[7])
                .style("Gray", SHELLS[8]).style("Light gray", SHELLS[9]).style("Cyan", SHELLS[10]).style("Purple", SHELLS[11]).style("Blue", SHELLS[12]).style("Brown", SHELLS[13]).style("Green", SHELLS[14]).style("Red", SHELLS[15])
                .style("Black", SHELLS[16]).fresh();
        Wardrobe.hat("turtle", "Turtle helmet", 4, Helmets::turtle)
                .style("Turtle", 0x4FA64E, 0xEDE4B4).style("Sand", 0xC99A54, 0xF7EBC6).style("Ocean", 0x2C8FBF, 0xA8EBDE).style("Mossy", 0x76803C, 0xFF8FB8).style("Lava", 0x3A3034, 0xFF7A1E).style("Gold", 0xF2B733, 0xFFF0B8)
                .style("Snow", 0xE9F1FA, 0xA9BFDA).style("Theme", 0x4ADE80, 0xF4EFD8).fresh();
        Wardrobe.hat("jester", "Jester hat", 8, Helmets::jester)
                .style("Red and gold", 0xC62A38, 0xF3BE45).style("Purple green", 0x7B2FBE, 0x58C94A).style("Black white", 0x20212B, 0xF2F2F6).style("Blue white", 0x2B5BD0, 0xE4EAF5).style("Candy", 0xFF8CC0, 0x8FE3FF).style("Frog", 0x4ADE80, 0x1F7A45)
                .style("Theme", 0x4ADE80, 0x262935).fresh();
        Wardrobe.hat("miner", "Miner helmet", 4, Helmets::miner)
                .style("Yellow", 0xF6C21C, 0x33363F).style("White", 0xF0F3F8, 0x2F6FD0).style("Red", 0xD8342E, 0xFFF1B0).style("Iron", 0xAEB7C5, 0x5CE8DC).style("Copper", 0xC9744A, 0x55A78A).style("Candle", 0x7A5230, 0xFFC45A)
                .style("Theme", 0x4ADE80, 0x33363F).fresh();
        Wardrobe.hat("pumpkin", "Carved pumpkin", 9.5f, Helmets::pumpkin)
                .style("Classic", 0xE8872B, 0xFFF08A).style("Scary", 0xC9601A, 0xFF4A1A).style("Happy", 0xF2A03A, 0xFFC52E).style("Creeper", 0x6FB04A, 0xF4FFC8).style("Frog", 0x4ADE80, 0xFFC52E).style("White", 0xEFE9DA, 0xFF9A1F)
                .style("Soul", 0x46525F, 0x1FC4D6).fresh();
        Wardrobe.hat("bucket", "Bucket", 9, Helmets::bucket)
                .style("Iron", IRON, DEEP_IRON).style("Water", IRON, WATER).style("Lava", IRON, 0xFF8A2E).style("Milk", IRON, 0xFDFBF5).style("Powder snow", IRON, 0xDDEEFF).style("Axolotl", WATER, 0xFBC1DA).style("Fish", WATER, 0xFF7A1E)
                .style("Frog", WATER, 0x4ADE80).fresh();
        Wardrobe.hat("knight", "Knight helmet", 9, Helmets::knight)
                .style("Iron", 0xB4BDCB, 0xC62A38).style("Gold", 0xF2B733, 0x2B5BD0).style("Diamond", 0x45D3C8, 0xF2F7FA).style("Netherite", 0x4A444E, 0xC47CFF).style("Copper", 0xC9744A, 0x55A78A).style("Dark", 0x23252F, 0xB3202E)
                .style("Templar", 0xF6F8FC, 0xC62A38).style("Theme", 0xB4BDCB, 0x4ADE80).fresh();
        Wardrobe.hat("tntbox", "TNT", 11, Helmets::tnt)
                .style("TNT", 0xD8402A, 0xEDE8DC).style("Creeper", 0x5DBB4F, 0x14240F).style("Frost", 0x5FB4EC, 0xF4FBFF).style("Dark", 0x2A2C36, 0xB3202E).style("Party", 0x7B4BE0, 0xFFE27A).style("Pink", 0xFF86B8, 0xFFF6FA)
                .style("Theme", 0x4ADE80, 0x20212B).fresh();
        Wardrobe.hat("dragonhead", "Dragon skull", 6.5f, Helmets::dragon)
                .style("Ender", 0x1E1E24, 0xB02CF0).style("Red", 0x9E1F22, 0xFFA82E).style("Ice", 0x7FBCE6, 0xE8FFFF).style("Bone", 0xE2DAC6, 0xD8380F).style("Gold", 0xE8AE2E, 0xE0263A).style("Emerald", 0x1F9A5A, 0xF0B31E)
                .style("Theme", 0x4ADE80, 0x0F1A14).fresh();
    }

    // ---------- samurai ----------

    /** Plates, their light and their dark side, laces, metal, light metal, stone. */
    private static final int[][] ARMOR = {{0x262935, 0x363B4B, 0x15171F, 0xC62A38, 0xF3BE45, 0xFFE9A8, 0xFF3A55}, {0x9E1F2B, 0xBE3240, 0x6E121C, 0xF3BE45, 0xF3BE45, 0xFFE9A8, 0xFFD23C}, {0xE0A630, 0xF7CB5C, 0xA87318, 0x8E1C2E, 0xB3202E, 0xE2404E, 0xFF3A55}, {0x23427E, 0x335BA6, 0x152A55, 0xE8EDF7, 0xD5DEEC, 0xFFFFFF, 0x5CC8FF},
            {0xF3E6EC, 0xFFFFFF, 0xD3B9C6, 0xF27FAE, 0xFF9CC4, 0xE8649A, 0xFFE27A}, {0x1F6E58, 0x2F9274, 0x124838, 0xE9D9A0, 0xE9D9A0, 0xFFF6D0, 0x5FFFC0}};
    private static final String[] HORNS = {"aa.............aa", "aa.............aa", "baa...........aab", ".aa...........aa.", ".baa.........aab.", "..aaa.......aaa..", "...aaaa...aaaa...", "....aaaaaaaaa....", "......aaaaa......"},
            SUNRISE = {"....a..a..a....", ".a..a..a..a..a.", "..a..aaaaa..a..", "...aabbbbbaa...", "a..abbbbbbba..a", ".aaabbbbbbbaaa.", "...abbbbbbba..."}, CRESCENT = {"aa...............aa", ".aa.............aa.", ".aaa...........aaa.", "..aaaa.......aaaa..", "...aaaaaaaaaaaaa...", "......aaaaaaa......"},
            BLOSSOM = {"...aaa...", "...aba...", "aaaabaaaa", "abbbcbbba", "aaabcbaaa", "..abbba..", ".aabaabaa", ".aaa.aaa.", ".aa...aa."}, ANTLERS = {"a..a.....a..a", "a..a.....a..a", "aa.a.a.a.a.aa", ".aaa.a.a.aaa.", "..aaaa.aaaa..", "....aa.aa....", ".....aaa....."},
            RIDGES = {"a...a...a...a...a...", "a...a...a...a...a...", "b...b...b...b...b...", "a...a...a...a...a..."}, SEAL = {".aaa.", "a.a.a", "aaaaa", "a.a.a", ".aaa."};
    private static final String[][] CRESTS = {HORNS, SUNRISE, HORNS, CRESCENT, BLOSSOM, ANTLERS, HORNS};

    static void samurai(Brush b, float t, Motion m) {
        int[] c = m.style == 6 ? new int[]{0x262935, 0x363B4B, 0x15171F, m.color, 0xF3BE45, 0xFFE9A8, m.color} : m.palette(ARMOR);
        b.skin(METAL);
        b.on(0, 6.25f, 0, 10.25f, 2.25f, 10.25f, c[0]).on(0, 8.5f, 0, 9.25f, 1.25f, 9.25f, c[1]).on(0, 9.75f, 0, 7.25f, 1, 7.25f, c[0]).on(0, 10.75f, 0, 4.5f, 0.5f, 4.5f, c[1]);
        b.on(0, 11.1f, 0, 2.25f, 0.6f, 2.25f, c[4]).on(0, 11.6f, 0, 1.1f, 0.9f, 1.1f, c[5]).on(0, 5.9f, 0, 10.6f, 0.6f, 10.6f, c[4]);
        if (!b.rough) around(b, RIDGES, -4.25f, 6.5f, 5.15f, 0.5f, c[1], c[4]);
        // the peak above the eyes
        b.push().move(0, 6.2f, 5).turnX(10).box(-5, 0, 0, 10, 0.6f, 2.4f, c[2]).box(-5.1f, -0.05f, 2.3f, 10.2f, 0.7f, 0.35f, c[4]).pop();
        for (int s = -1; s <= 1; s += 2) {
            // plates that are turned to the front, with the sign of the family
            b.push().move(s * 5.2f, 5.4f, 3.9f).turnY(s * 24).box(s > 0 ? 0 : -2.75f, 0, 0, 2.75f, 3.25f, 0.6f, c[3]);
            b.pixels(SEAL, s > 0 ? 0.25f : -2.5f, 0.5f, 0.63f, 0.45f, 0, c[4]).pop();
        }
        // plates that protect the neck hang on laces, each row a little wider
        for (int i = 0; i < 4; i++) {
            float o = 4.6f + i * 0.42f, y = 5 - i * 1.4f, d = o + 1.6f - i * 0.5f;
            b.skin(METAL).box(-o - 0.6f, y, -o - 0.6f, o * 2 + 1.2f, 1.3f, 0.7f, c[0]).box(-o - 0.6f, y, -o, 0.7f, 1.3f, d, c[0]).box(o - 0.1f, y, -o, 0.7f, 1.3f, d, c[0]);
            b.skin(FUR).box(-o - 0.7f, y - 0.15f, -o - 0.7f, o * 2 + 1.4f, 0.45f, 0.85f, c[3]).box(-o - 0.7f, y - 0.15f, -o, 0.85f, 0.45f, d, c[3]).box(o - 0.15f, y - 0.15f, -o, 0.85f, 0.45f, d, c[3]);
        }
        String[] crest = CRESTS[Math.floorMod(m.style, CRESTS.length)];
        b.push().move(0, crest == HORNS || crest == CRESCENT ? 8 : 9, 5.35f).turnX(-5).skin(METAL).pixels(crest, -crest[0].length() * 0.35f, 0, 0, 0.7f, 0.5f, c[4], c[5], c[6]).pop();
        b.cube(0, 8.3f, 5.6f, 2.5f, 2.5f, 0.7f, c[4]).bright(true).skin(GEM).cube(0, 8.3f, 5.95f, 1.4f, 1.4f, 0.3f, mix(mix(c[6], 0, 0.4f), c[6], 0.5f + 0.5f * wave(t, 0.5f))).bright(false);
        // a bow with two tassels at the back
        b.skin(FUR).cube(0, 8, -5.3f, 3, 1, 0.6f, c[3]).cube(0, 8, -5.35f, 1.1f, 1.5f, 0.75f, c[4]);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.8f, 7.6f, -5.6f).turnX(-m.swayZ * 20 + 5 * wave(t + s * 0.3f, 0.5f) + 8).turnZ(s * 9 - m.swayX * 10).on(0, -2.6f, 0, 0.4f, 2.6f, 0.4f, c[3]).on(0, -4.4f, 0, 0.9f, 1.9f, 0.9f, c[3]).pop();
        b.skin(GRAIN);
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) Props.glint(b, s * 5.4f, 14.2f, 6, 3.2f, t, 7 + s * 2, 0xFFFFFF);
        if (m.style == 4) Props.petals(b, t, 7, 8.5f, 13, 14, 51);
    }

    // ---------- viking ----------

    /** Metal, its light, bands, their light, horns, their tips. */
    private static final int[][] NORTH = {{0x8A93A3, 0xA9B2C0, 0xB87D35, 0xEFC27A, 0xE3D6B8, 0xFFFBF0}, {0xF2B733, 0xFFDC78, 0x8E1C2E, 0xFFE9A8, 0xF0E6CE, 0xFFFFFF}, {0x3B373D, 0x504B53, 0x5D4A48, 0xFF8A2E, 0x2A262C, 0xFF7A2A}, {0xC9744A, 0xE59468, 0x8A4A2C, 0xFFC79A, 0xE3D6B8, 0xFFFBF0}, {0x55A78A, 0x74C5A6, 0x3A7A64, 0xB5EBD5, 0xCFC4A6, 0xEDE6D2},
            {0x6E8FB8, 0x9BBBE0, 0xDDEBF8, 0xFFFFFF, 0xA5DFFF, 0xF0FCFF}};
    private static final String[] RIVETS = {"a...a...a...a...a...a"}, CRACKS = {"..a.......a...", ".aa...a..aa...", "..aa.aa...a..a", "....aa.....aaa"};

    static void viking(Brush b, float t, Motion m) {
        int[] c = m.style == 6 ? new int[]{0x4A505E, 0x666E80, m.color, mix(m.color, 0xFFFFFF, 0.5f), 0xE3D6B8, 0xFFFBF0} : m.palette(NORTH);
        boolean lava = m.style == 2, old = m.style == 4, frost = m.style == 5;
        b.skin(METAL);
        b.on(0, 6.5f, 0, 10.25f, 2, 10.25f, c[0]).on(0, 8.5f, 0, 9.25f, 1.5f, 9.25f, c[1]).on(0, 10, 0, 7, 1.1f, 7, c[0]).on(0, 11.1f, 0, 4, 0.5f, 4, c[1]);
        // two bands cross on top
        for (int i = 0; i < 2; i++) {
            float e = i * 0.04f;
            b.push().turnY(i * 90).on(0, 6.5f, 0, 1.75f, 2.1f + e, 10.6f, c[2]).on(0, 8.5f, 0, 1.75f, 1.6f + e, 9.6f, c[2]).on(0, 10, 0, 1.75f, 1.2f + e, 7.35f, c[2]).on(0, 11.1f, 0, 1.75f, 0.6f + e, 4.35f, c[2]).pop();
        }
        b.on(0, 11.6f, 0, 1.25f, 1, 1.25f, c[3]).on(0, 5.5f, 0, 10.9f, 1.4f, 10.9f, c[2]).on(0, 5.4f, 0, 11, 0.4f, 11, mix(c[2], 0, 0.3f));
        if (frost) b.skin(FUR).on(0, 5.3f, 0, 11.5f, 1.3f, 11.5f, 0xF4FAFF).skin(METAL);
        b.skin(SMOOTH);
        if (!b.rough) around(b, RIVETS, -5.1f, 6.15f, frost ? 5.78f : 5.52f, 0.49f, c[3]);
        if (lava) {
            b.bright(true);
            around(b, CRACKS, -4.6f, 7, 5.36f, 0.66f, mix(0xC8401A, 0xFFB040, 0.5f + 0.5f * wave(t, 0.3f)));
            b.bright(false);
        }
        // guards for the nose and the eyebrows
        b.skin(METAL).on(0, 3.5f, 5.3f, 1.25f, 2.75f, 0.6f, c[2]).on(0, 3.3f, 5.3f, 1.6f, 0.75f, 0.7f, c[2]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.6f, 5.6f, 5.55f).turnZ(s * 6).cube(0, 0, 0, 4, 0.6f, 0.5f, mix(c[2], c[3], 0.3f)).pop();
            // the horns go out to the side and then up
            b.push().move(s * 5.1f, 7.9f, 0).turnZ(-s * 82);
            b.skin(METAL).on(0, 0, 0, 3.25f, 1, 3.25f, c[2]).on(0, 0.9f, 0, 2.9f, 0.5f, 2.9f, c[3]);
            float w = 2.5f;
            int n = old && s > 0 ? 3 : 6;
            for (int i = 0; i < n; i++) {
                b.skin(frost ? GEM : GRAIN).bright(lava && i == 5).on(0, i == 0 ? 1 : 0, 0, w, 2.3f, w, mix(c[4], c[5], i / 5f)).bright(false);
                b.move(0, i == 0 ? 2.9f : 2, 0).turnZ(s * 17).turnX(3);
                w *= 0.82f;
            }
            b.pop();
        }
        if (frost && !b.rough) Props.snow(b, t, 7, 8, 14, 13, 0xFFFFFF, 31);
        b.skin(GRAIN);
    }

    // ---------- space ----------

    /** Shell, its shade, stripes, the light of the antenna, the glass. */
    private static final int[][] SUIT = {null, {0xF07A28, 0xC45A16, 0xFFFFFF, 0x4FE3FF, 0xFFC070}, {0x25262F, 0x17181E, 0x2CF0FF, 0x2CF0FF, 0x70D8FF}, {0xC8372D, 0x952218, 0xF3C64E, 0xF3C64E, 0xB8F0DC}, {0x8F98A8, 0x6B7382, 0x7CFF5A, 0x7CFF5A, 0xA0FFB0}, {0x4ADE80, 0x2BAE5E, 0xDCFFE6, 0xFFD23C, 0xB8FFD8}};
    private static final String[] STREAKS = {".....aa...a", "....aa...aa", "...aa...aa.", "..aa...aa..", ".aa...aa...", "aa....a...."}, UFO = {".aa...aa.", "aaaa.aaaa", "aabb.bbaa"};

    static void space(Brush b, float t, Motion m) {
        int[] c = m.style == 0 ? new int[]{0xF1F4FA, 0xC8CEDB, m.color, 0xFF3048, 0xA8DCFF} : m.palette(SUIT);
        boolean shell = m.style == 1 || m.style == 2 || m.style == 5, retro = m.style == 3, alien = m.style == 4;
        float top = alien ? 14.5f : 11;
        // the collar lies on the shoulders
        b.skin(METAL).ring(-1.6f, 1, 4.6f, 2.2f, c[1]).ring(-0.7f, 1.2f, 4.6f, 1.8f, c[0]).ring(-0.35f, 0.5f, 4.6f, 1.95f, c[2]);
        if (shell) {
            b.on(0, 0.5f, -6.3f, 9.5f, 11, 0.9f, c[0]).on(0, 12.2f, -2.2f, 9, 0.9f, 7.5f, c[0]).on(0, 12.3f, -2.2f, 2, 0.95f, 7.6f, c[2]).on(0, 2, -6.7f, 6, 5, 1.2f, c[1]);
            for (int s = -1; s <= 1; s += 2) b.on(s * 6.3f, 0.5f, -2.3f, 0.9f, 11, 6.5f, c[0]).on(s * 6.35f, 0.5f, 0.75f, 1, 11, 0.6f, c[2]);
        }
        for (int s = -1; s <= 1; s += 2) b.cube(s * 6.6f, 4.5f, 0, 1.2f, 4, 4, c[0]).cube(s * 7.2f, 4.5f, 0, 0.6f, 2.5f, 2.5f, c[2]).cube(s * 7.4f, 4.5f, 0, 0.5f, 1.1f, 1.1f, c[1]);
        if (m.style == 5) frogEyes(b, t, 3.2f, 12.6f, 0.4f, c[0], 0x8CF7B2);
        if (alien) alien(b, t);
        // an antenna with a light that goes on and off
        boolean on = fract(t * 0.9f) < 0.5f;
        b.skin(METAL);
        if (retro) b.on(0, top + 1.4f, 0, 0.5f, 4.5f, 0.5f, c[2]).on(0, top + 2.5f, 0, 3, 0.4f, 3, c[2]).on(0, top + 3.75f, 0, 2, 0.4f, 2, c[2]);
        else b.on(7.4f, 6, 0, 0.4f, 7, 0.4f, 0xB9C1D0).on(7.4f, 6, 0, 0.9f, 1, 0.9f, c[1]);
        float x = retro ? 0 : 7.4f, y = retro ? top + 6.3f : 13.3f;
        b.bright(true).skin(SMOOTH).cube(x, y, 0, 1.1f, on ? c[3] : mix(c[3], 0, 0.65f));
        if (on && !b.rough) b.glow(x, y, 0, 6, c[3], 0.8f);
        glass(b, t, 6, 1.6f, 0.5f, top, c[4]);
        b.bright(false).skin(GRAIN);
    }

    /** A box of glass without hard edges, with the bright stripes that glass has in the game: r to every side, from y0 up to y1. */
    private static void glass(Brush b, float t, float r, float edge, float y0, float y1, int color) {
        int side = alpha(color, 0.17f), corner = alpha(mix(color, 0xFFFFFF, 0.5f), 0.3f), roof = alpha(mix(color, 0xFFFFFF, 0.4f), 0.26f);
        float w = r - edge, y2 = y1 + edge;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.quad(-w, y0, r, side, w, y0, r, side, w, y1, r, side, -w, y1, r, side);
            b.quad(w, y0, r, corner, r, y0, w, corner, r, y1, w, corner, w, y1, r, corner);
            b.quad(-w, y1, r, corner, w, y1, r, corner, w, y2, w, corner, -w, y2, w, corner);
            b.quad(w, y1, r, corner, r, y1, w, corner, w, y2, w, corner, w, y2, w, corner);
            b.pixels(STREAKS, i == 0 ? -4 : -3, i == 0 ? y1 - 3.6f : 2 + i, r + 0.05f, 0.55f, 0, 0x90FFFFFF).pop();
        }
        b.quad(-w, y2, w, roof, w, y2, w, roof, w, y2, -w, roof, -w, y2, -w, roof);
    }

    /** A little visitor who sits on the hair inside of the helmet and looks around. */
    private static void alien(Brush b, float t) {
        int green = 0x8BE86A, dark = 0x5DB548;
        b.push().move(0, 8.5f, 0).turnY(34 * wave(t, 0.11f)).skin(GRAIN);
        b.on(0, 0, -0.3f, 3, 1.75f, 2.5f, dark).on(0, 1.5f, 0, 5.5f, 3, 4, green).on(0, 4.4f, -0.2f, 4, 0.75f, 3, green);
        b.skin(SMOOTH).pixels(UFO, -2.25f, 1.9f, 2.04f, 0.5f, 0, 0x10131A, 0x3A4458);
        for (int s = -1; s <= 1; s += 2) {
            // one of its arms waves now and then
            float wave = s > 0 ? hill(part(fract(t / 5), 0.5f, 0.75f)) * (110 + 25 * wave(t, 2)) : 0;
            b.skin(GRAIN).push().move(s * 1.5f, 1.4f, 0.2f).turnZ(s * (25 + wave)).on(s * 0.2f, -1.6f, 0, 0.7f, 1.7f, 0.7f, dark).pop();
            b.push().move(s * 1.2f, 5, 0).turnZ(-s * (12 + 4 * wave(t + s, 0.5f))).on(0, 0, 0, 0.3f, 1, 0.3f, dark).bright(true).cube(0, 1.2f, 0, 0.7f, 0xE8FF8A).bright(false).pop();
        }
        b.pop();
    }

    // ---------- creeper hood ----------

    /** Cloth, light and dark spots, the face, the hem. */
    private static final int[][] MOBS = {{0x62B94E, 0x8FDB78, 0x479A39, 0x0F1A0D, 0x2F6E28}, {0x62B94E, 0x8FDB78, 0x479A39, 0x0F1A0D, 0x2F6E28}, {0x5E9E50, 0x74B462, 0x35682B, 0x101A0C, 0x2A9AA0}, {0xC6C8CC, 0xE6E8EB, 0xA2A5AB, 0x26272B, 0x6E7178}, {0x1D1D24, 0x2E2E3A, 0x101015, 0xE79BFF, 0x3A1F4E},
            {0xF59AC0, 0xFFC6DD, 0xDB76A3, 0x4A1030, 0xB84F80}};
    private static final String[] CREEPER = {"........", "........", ".aa..aa.", ".aa..aa.", "...aa...", "..aaaa..", "..aaaa..", "..a..a.."}, ZOMBIE = {"bbbbbbbb", "b.bbbb.b", "........", "........", ".aa..aa.", "...bb...", "..bbbb..", "........"},
            SKELETON = {"........", "........", "........", ".aa..aa.", ".aa..aa.", "...bb...", "........", ".bbbbbb."}, ENDERMAN = {"........", "........", "........", "........", "ABA..ABA", "........", "........", "........"};
    private static final String[][] FACES = {CREEPER, CREEPER, ZOMBIE, SKELETON, ENDERMAN, CREEPER, CREEPER};
    private static final String[] MOTTLE = {"a..b...a..", ".a...bb..a", "...a....b.", "b...a..a..", "..b...a..b", "a...b...a.", ".a...a..b.", "b..a..b..a"};
    private static final String[][] SPARKS = {{"a.....", "aa....", ".aaa..", "...a..", "...aaa", ".....a"}, {".....a", "...aaa", "...a..", ".aaa..", ".a....", "aa...."}, {"..a...", "..aa..", "...a..", "..aa..", ".aa...", ".a...."}};

    static void creeper(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 6 ? new int[]{k, mix(k, 0xFFFFFF, 0.35f), mix(k, 0, 0.28f), mix(k, 0, 0.88f), mix(k, 0, 0.5f)} : m.palette(MOBS);
        // now and then it swells and turns pale like before a bang, but nothing happens
        float hiss = hill(part(fract(t / 9), 0.8f, 0.97f)), pale = hiss * (0.5f + 0.5f * wave(t, 2.5f)) * 0.45f;
        int cloth = mix(c[0], 0xFFFFFF, pale);
        b.push().move(0, 5.6f, 0).size(1 + 0.05f * hiss).skin(FUR);
        b.on(0, 0, 0, 10.6f, 8, 10.6f, cloth).on(0, 8, 0, 9.4f, 0.6f, 9.4f, mix(c[1], 0xFFFFFF, pale));
        // the cloth goes down to the shoulders and leaves the face free
        b.box(-5.3f, -6.2f, -5.3f, 10.6f, 6.2f, 0.9f, cloth).box(-5.7f, -7, -5.7f, 11.4f, 1.1f, 1.4f, c[4]);
        for (int s = -1; s <= 1; s += 2) {
            float x = s > 0 ? 4.4f : -5.3f;
            b.box(x, -6.2f, -4.4f, 0.9f, 6.2f, 6.2f, cloth).box(x, -2.4f, 1.8f, 0.9f, 2.4f, 2, cloth);
            b.box(x - 0.1f, -6.2f, 1.8f, 1.1f, 3.8f, 0.6f, c[4]).box(x - 0.1f, -2.5f, 3.8f, 1.1f, 2.5f, 0.6f, c[4]).box(x - 0.1f, -3, 1.8f, 1.1f, 0.6f, 2.6f, c[4]);
            b.box(s > 0 ? 4.7f : -5.7f, -7, -4.3f, 1, 1.1f, 6.7f, c[4]);
            // strings of the hood
            b.push().move(s * 4.2f, -6.2f, 2.9f).turnX(-m.swayZ * 14 + 3 * wave(t + s, 0.4f)).turnZ(-m.swayX * 10).on(0, -3.4f, 0, 0.45f, 3.4f, 0.45f, c[1]).on(0, -4.4f, 0, 0.85f, 1.1f, 0.85f, c[4]).pop();
        }
        b.box(-5.45f, -0.4f, 4.7f, 10.9f, 0.6f, 0.8f, c[4]).skin(SMOOTH);
        b.pixels(FACES[Math.floorMod(m.style, FACES.length)], -4, 0.1f, 5.33f, 1, 0, c[3], m.style == 4 ? 0xC21FFF : c[2]);
        if (!b.rough) for (int i = 1; i < 4; i++) b.push().turnY(i * 90).pixels(MOTTLE, -5, 0, 5.32f, 1, 0, c[1], c[2]).pop();
        if (m.style == 5) bloom(b, 4.6f, 7.2f, 5.3f, 0xFFF3F8);
        if (m.style == 4 && !b.rough) for (int i = 0; i < 7; i++) {
            float p = fract(t * 0.35f + rnd(i)), a = rnd(i + 9) * 360 + p * 70, old = b.fade(hill(p));
            b.bright(true).cube(sin(a) * (7 + p * 2), p * 9 - 3, cos(a) * (7 + p * 2), 0.6f, 0xC25CFF).bright(false).unfade(old);
        }
        if (m.style == 1) {
            // a charged creeper wears a coat of lightning
            int step = (int) (t * 9), blue = mix(0, 0x2F78FF, 0.12f + 0.14f * noise(t * 4, 5));
            b.bright(true).light(true).on(0, -0.6f, 0, 11.8f, 9.8f, 11.8f, blue).light(false);
            for (int i = 0; i < (b.rough ? 1 : 4); i++) b.push().turnY(i * 90).pixels(SPARKS[Math.floorMod(step + i, 3)], rnd(step + i * 7) * 6 - 6, rnd(step + i * 13) * 3, 5.95f, 1, 0, 0xBFE9FF).pop();
            b.bright(false);
        }
        b.pop().skin(GRAIN);
    }

    // ---------- shulker shell ----------

    /** The colors of the shell, the wild one first. */
    private static final int[] SHELLS = {0x976797, 0xE3E6E6, 0xEE7A1E, 0xB944AE, 0x3FB1DB, 0xF6C32C, 0x73BA1D, 0xEE92B1, 0x43494C, 0x8F8F87, 0x17898F, 0x7A2FAC, 0x3A3FA6, 0x77492B, 0x56711E, 0xA32A26, 0x1E1E22};
    private static final String[] LID = {"bbbbbbbbbbbb", "b..........b", "b..aaaaaa..b", "aa........aa"}, SHY = {"......", ".a..a.", ".a..a.", "......", "..bb..", "......"};

    static void shulker(Brush b, float t, Motion m) {
        int c = m.pick(SHELLS), light = mix(c, 0xFFFFFF, 0.24f), dark = mix(c, 0, 0.3f);
        // it peeks out for a moment, and later it opens and looks around
        float p = fract(t / 9), open = smooth(part(p, 0.42f, 0.5f)) - smooth(part(p, 0.88f, 0.93f)), up = Math.max(open, 0.3f * hill(part(p, 0.12f, 0.27f)));
        b.skin(GRAIN).on(0, 5.7f, 0, 10.9f, 0.9f, 10.9f, c).on(0, 6.5f, 0, 10.4f, 2.1f, 10.4f, dark);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).box(-2.5f, 6.6f, 4.5f, 5, 3.6f, 0.9f, c).box(-1.6f, 7.2f, 5.35f, 3.2f, 1.6f, 0.15f, light).pop();
        if (up > 0.02f) {
            b.push().move(0, 8.6f, 0).turnY(open * 48 * wave(t, 0.33f)).on(0, 0, 0, 5.4f, 4.6f, 5.4f, 0xE9DFA8);
            b.skin(SMOOTH).pixels(SHY, -2.7f, -0.3f, 2.72f, 0.9f, 0, fract(t * 0.6f) > 0.94f ? 0xC9BC86 : 0x2A1A2E, 0xB7A46E).skin(GRAIN).pop();
        }
        b.push().move(0, 8.65f + up * 4.4f, 0).turnY(open * 90);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).on(3.98f, 0, 3.98f, 2.85f, 1.8f, 2.85f, c).pop();
        b.on(0, 1.7f, 0, 10.8f, 3.3f, 10.8f, c).on(0, 5, 0, 8.8f, 0.7f, 8.8f, light).on(0, 5.7f, 0, 4.4f, 0.4f, 4.4f, c).skin(SMOOTH);
        around(b, LID, -5.4f, 1.4f, 5.43f, 0.9f, dark, light);
        b.pop();
        float q = part(p, 0.54f, 0.84f);
        if (q > 0 && q < 1 && !b.rough) {
            // its bullet flies once around the hat
            float a = q * 400, old = b.fade(Math.min(1, hill(q) * 3));
            b.bright(true).push().move(sin(a) * 8.5f, 11 + 2 * wave(t, 0.6f), cos(a) * 8.5f).turnY(t * 200).turnX(t * 140);
            b.cube(0, 0, 0, 1.7f, 1.7f, 0.5f, 0xF7F1DC).cube(0, 0, 0, 1.7f, 0.5f, 1.7f, 0xF7F1DC).cube(0, 0, 0, 0.5f, 1.7f, 1.7f, 0xF7F1DC).pop();
            for (int i = 1; i < 4; i++) b.cube(sin(a - i * 13) * 8.5f, 11 + 2 * wave(t - i * 0.1f, 0.6f), cos(a - i * 13) * 8.5f, 0.8f - i * 0.17f, light);
            b.bright(false).unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- turtle helmet ----------

    /** Shell, its light, the lines between the plates, skin, light skin, belly. */
    private static final int[][] TURTLES = {{0x4FA64E, 0x7CCB6D, 0x2C6B34, 0x3E8F4A, 0xB8E0A0, 0xEDE4B4}, {0xC99A54, 0xE8C684, 0x8A6230, 0xA08B48, 0xDCD092, 0xF7EBC6}, {0x2C8FBF, 0x64C6E6, 0x17587F, 0x35A69C, 0xA8EBDE, 0xE6F6EC}, {0x76803C, 0x94A552, 0x49552B, 0x5F7D40, 0xACC87C, 0xDFD9A8}, {0x3A3034, 0x57474D, 0xFF7A1E, 0x4C3B3F, 0x90706A, 0x2A2024},
            {0xF2B733, 0xFFE28E, 0xB87A14, 0xE8A020, 0xFFF0B8, 0xFFF6D8}, {0xE9F1FA, 0xFFFFFF, 0xA9BFDA, 0xBFD3EA, 0xF4FAFF, 0xFFFFFF}};
    private static final String[] SCUTES = {"a..a..a..a..", "a..a..a..a..", "aaaaaaaaaaaa"}, RAYS = {"a........a", ".a..aa..a.", "..........", "..........", ".a......a.", ".a......a.", "..........", "..........", ".a..aa..a.", "a........a"}, HEXAGON = {".aaaa.", "a....a", "a.bb.a", "a.bb.a", "a....a", ".aaaa."};

    static void turtle(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 7 ? new int[]{k, mix(k, 0xFFFFFF, 0.35f), mix(k, 0, 0.45f), mix(k, 0, 0.2f), mix(k, 0xFFFFFF, 0.65f), 0xF4EFD8} : m.palette(TURTLES);
        boolean lava = m.style == 4;
        b.skin(SCALES);
        plate(b, 5.9f, 11.4f, 0.9f, 1.4f, c[5]);
        plate(b, 6.7f, 12.2f, 1.1f, 1.5f, c[0]);
        b.on(0, 7.8f, 0, 10.6f, 1.8f, 10.6f, c[0]).on(0, 9.6f, 0, 9, 1.2f, 9, c[0]).on(0, 10.8f, 0, 5.8f, 0.7f, 5.8f, c[1]);
        b.skin(SMOOTH).bright(lava);
        int line = lava ? mix(0xD8480E, 0xFFB23C, 0.5f + 0.5f * wave(t, 0.25f)) : c[2];
        around(b, SCUTES, -5.4f, 7.4f, 5.33f, 0.9f, line);
        if (!b.rough) b.push().move(0, 10.83f, 0).turnX(-90).pixels(RAYS, -4.5f, -4.5f, 0, 0.9f, 0, line).pop();
        b.push().move(0, 11.53f, 0).turnX(-90).pixels(HEXAGON, -2.7f, -2.7f, 0, 0.9f, 0, line, c[1]).pop().bright(false);
        // it looks around and paddles with its flippers
        boolean blink = fract(t * 0.27f) > 0.95f;
        b.push().move(0, 7.4f, 5.4f).turnY(26 * wave(t, 0.12f)).turnX(5 * wave(t, 0.21f)).skin(SCALES);
        b.on(0, -0.8f, 0.6f, 2.5f, 1.9f, 2.4f, c[3]).on(0, -0.9f, 3.4f, 3.9f, 3.1f, 4, c[3]).on(0, 2.1f, 3.2f, 2.6f, 0.35f, 2.8f, c[4]).on(0, -1.3f, 3.3f, 3.6f, 0.6f, 3.6f, c[4]);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(SMOOTH).cube(s * 1.95f, 0.9f, 4.1f, 0.16f, blink ? 0.3f : 1.3f, 1.2f, 0x10161A);
            if (!blink) b.cube(s * 2, 1.2f, 4.4f, 0.16f, 0.45f, 0.45f, 0xFFFFFF);
        }
        b.pop();
        for (int s = -1; s <= 1; s += 2) {
            float flap = 14 * wave(t + (s > 0 ? 0 : 0.35f), 0.35f + 0.5f * m.speed);
            b.skin(SCALES).push().move(s * 5.4f, 6.7f, 3.3f).turnY(s * (-18 + flap)).turnZ(-s * (12 + flap * 0.7f));
            b.on(s * 1.7f, -0.35f, 0, 3.6f, 0.7f, 2.5f, c[3]).on(s * 4.1f, -0.3f, -0.4f, 1.9f, 0.6f, 1.8f, c[4]).pop();
            b.push().move(s * 5.2f, 6.6f, -4).turnY(s * (30 - flap * 0.6f)).turnZ(-s * 10).on(s * 1.1f, -0.3f, 0, 2.6f, 0.6f, 2, c[3]).pop();
        }
        b.on(0, 6.2f, -6.6f, 1.3f, 0.7f, 1.8f, c[3]);
        if (m.style == 3) {
            // moss and flowers grow on an old turtle
            b.skin(FUR).on(-2.8f, 9.4f, 2.6f, 4, 1.7f, 4.2f, 0x5F8F35).on(3.4f, 7.6f, -3.2f, 4.2f, 2.4f, 4, 0x6EA03D);
            bloom(b, -3, 11.2f, 3.2f, 0xFFD84A);
            bloom(b, 3.6f, 10.2f, -3, 0xFF8FB8);
            mushroomOnShell(b);
        }
        if (m.style == 2 && !b.rough) for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.25f + i / 5f), a = i * 141, old = b.fade(hill(p) * 0.7f);
            b.skin(SMOOTH).cube(sin(a) * 6.8f, 6 + p * 10, cos(a) * 6.8f, 0.6f + 0.4f * rnd(i), 0xD8F6FF).unfade(old);
        }
        if (m.style == 5) Props.glint(b, 3.8f, 11.4f, 3.8f, 4, t, 11, 0xFFFFFF);
        b.skin(GRAIN);
    }

    private static void mushroomOnShell(Brush b) {
        b.skin(SMOOTH).on(0.6f, 11.3f, -1.2f, 0.9f, 1.5f, 0.9f, 0xF0E6D2).on(0.6f, 12.6f, -1.2f, 2.4f, 1.1f, 2.4f, 0xD8262F).on(0.6f, 13.65f, -1.2f, 1, 0.12f, 1, 0xFFFFFF);
    }

    // ---------- jester hat ----------

    /** Two colors of cloth, bells, their shade. */
    private static final int[][] FOOLS = {{0xC62A38, 0xF3BE45, 0xFFD65A, 0xB8821E}, {0x7B2FBE, 0x58C94A, 0xFFD65A, 0xB8821E}, {0x20212B, 0xF2F2F6, 0xDDE3EC, 0x8D96A6}, {0x2B5BD0, 0xE4EAF5, 0xFFD65A, 0xB8821E}, {0xFF8CC0, 0x8FE3FF, 0xFFF3B0, 0xE8B84A}, {0x4ADE80, 0x1F7A45, 0xFFD65A, 0xB8821E}};
    private static final String[] CHECKS = {"a.a.a.a.a.", ".a.a.a.a.a"}, DIAMOND = {"..a..", ".aaa.", "aaaaa", ".aaa.", "..a.."};

    static void jester(Brush b, float t, Motion m) {
        int[] c = m.style == 6 ? new int[]{m.color, 0x262935, 0xFFD65A, 0xB8821E} : m.palette(FOOLS);
        b.skin(FUR).on(0, 5.8f, 0, 10.4f, 2.1f, 10.4f, c[0]).skin(SMOOTH);
        around(b, CHECKS, -5.2f, 5.82f, 5.23f, 1.04f, c[1]);
        b.skin(METAL).on(0, 5.4f, 0, 10.8f, 0.5f, 10.8f, c[2]).on(0, 7.8f, 0, 10.8f, 0.5f, 10.8f, c[2]).skin(FUR);
        for (int s = -1; s <= 1; s += 2) {
            int color = s > 0 ? c[0] : c[1], other = s > 0 ? c[1] : c[0];
            b.box(s > 0 ? 0 : -4.8f, 8.3f, -4.8f, 4.8f, 2, 9.6f, color).box(s > 0 ? 0 : -3.7f, 10.3f, -3.7f, 3.7f, 1.1f, 7.4f, color);
            b.skin(SMOOTH).pixels(DIAMOND, s * 2.4f - 0.95f, 8.35f, 4.83f, 0.38f, 0, other).skin(FUR);
        }
        for (int i = 0; i < 3; i++) horn(b, t, i, m, c);
        b.skin(GRAIN);
    }

    /** One horn of the hat rises, bends over and ends in a bell: 0 on the left, 1 on the right, 2 over the forehead. */
    private static void horn(Brush b, float t, int i, Motion m, int[] c) {
        int s = i == 0 ? -1 : 1, n = 6;
        float bend = i == 2 ? 26 : 22, turned = i == 2 ? -24 : 26, w = i == 2 ? 3.8f : 4.4f;
        b.push();
        if (i == 2) b.move(0, 10.6f, -1.2f).turnY(-90);
        else b.move(s * 2.5f, 9.2f, 0);
        b.turnZ(-s * turned);
        for (int j = 0; j < n; j++) {
            int color = i == 2 ? c[j & 1] : i == 0 ? c[0] : c[1];
            b.skin(FUR).on(0, 0, 0, w, 2.3f, w, j == n - 1 ? c[3] : color);
            float swing = 3.5f * wave(t - j * 0.12f + i * 0.4f, 0.42f) + (i == 2 ? m.swayZ * 5 : s * m.swayX * 4), a = bend + swing;
            b.move(0, 1.95f, 0).turnZ(-s * a).turnX(i == 2 ? 0 : -m.swayZ * 5);
            turned += a;
            w -= 0.5f;
        }
        // the bell always hangs down
        b.turnZ(s * turned + 16 * wave(t + i * 0.3f, 0.8f) * (0.5f + m.speed)).on(0, -1, 0, 0.4f, 1.4f, 0.4f, c[3]);
        bell(b, -1.7f, c[2], c[3]);
        b.pop();
    }

    // ---------- miner helmet ----------

    /** Shell, its light and dark side, strap, lamp, light. */
    private static final int[][] PITS = {{0xF6C21C, 0xFFE06A, 0xC78F0E, 0x33363F, 0x4A505E, 0xFFF1B0}, {0xF0F3F8, 0xFFFFFF, 0xBFC6D4, 0x2F6FD0, 0x4A505E, 0xE4F6FF}, {0xD8342E, 0xF2685A, 0x97201C, 0x33363F, 0x4A505E, 0xFFF1B0}, {0xAEB7C5, 0xDDE3EC, 0x7B8596, 0x5B4630, 0x5D6675, 0xFFE9A8}, {0xC9744A, 0xE59468, 0x8A4A2C, 0x3A7A64, 0x55A78A, 0xFFC27A}, {0x7A5230, 0x9A6B40, 0x51361E, 0x33210F, 0x8A8F9A, 0xFFC45A}};
    private static final String[] PICKAXE = {"..aaa.", "....aa", "...b.a", "..b..a", ".b....", "b....."};

    static void miner(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 6 ? new int[]{k, mix(k, 0xFFFFFF, 0.4f), mix(k, 0, 0.3f), 0x33363F, 0x4A505E, 0xFFF6D0} : m.palette(PITS);
        b.skin(m.style == 5 ? SCALES : SMOOTH).on(0, 5.7f, 0.7f, 11.6f, 0.7f, 13, c[2]).on(0, 6.35f, 0, 10.4f, 2.4f, 10.4f, c[0]).on(0, 8.7f, 0, 9.4f, 1.5f, 9.4f, c[0]).on(0, 10.2f, 0, 7, 0.9f, 7, c[0]);
        for (int i = -1; i <= 1; i++) {
            // ridges that run over the top
            float e = i == 0 ? 0.25f : 0;
            b.on(i * 2.4f, 6.4f, 0, 1.1f, 2.45f + e, 10.7f + e, c[1]).on(i * 2.4f, 8.7f, 0, 1.1f, 1.65f + e, 9.7f + e, c[1]).on(i * 2.4f, 10.2f, 0, 1.1f, 1.05f + e, 7.3f + e, c[1]);
        }
        b.skin(FUR).on(0, 6.35f, 0, 11.1f, 0.8f, 11.1f, c[3]).skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) if (!b.rough) b.push().turnY(s * 90).pixels(PICKAXE, -1.6f, 7.2f, 5.42f, 0.55f, 0, m.style == 3 ? 0x5CE8DC : 0x5D6675, 0x6B4526).pop();
        b.skin(METAL);
        if (m.style == 5) {
            // the oldest lamp of all
            b.on(0, 7.2f, 6, 3, 0.4f, 2.6f, c[4]).on(0, 6.8f, 5.4f, 1.2f, 2, 0.6f, c[4]);
            Toppers.candle(b, t, 0, 7.6f, 6.1f, m.swayZ, 0xF3E8CC, 3);
            b.glow(0, 11.6f, 6.1f, 13, 0xFFA53A, 0.4f + 0.1f * noise(t * 5, 3));
        } else {
            float power = noise(t * 2.3f, 8) > 0.86f ? 0.55f : 1;
            b.cube(0, 8.2f, 5.6f, 3.8f, 3.8f, 0.9f, c[3]).cube(0, 8.2f, 6.3f, 3.1f, 3.1f, 1.3f, c[4]).cube(0, 8.2f, 6.95f, 3.5f, 3.5f, 0.4f, mix(c[4], 0xFFFFFF, 0.35f));
            b.bright(true).skin(SMOOTH).cube(0, 8.2f, 7.1f, 2.5f, 2.5f, 0.3f, mix(c[4], c[5], power));
            beam(b, c[5], 0.13f * power);
            b.glow(0, 8.2f, 7.4f, 10, c[5], 0.65f * power);
            // a cable to the battery at the back
            b.bright(false).skin(METAL).box(5.1f, 7.6f, -5, 0.45f, 0.45f, 10.6f, 0x23252F).cube(0, 7.7f, -5.7f, 3.8f, 2.4f, 1.3f, c[4]).cube(1, 8.2f, -6.4f, 0.6f, 0.6f, 0.2f, fract(t) < 0.5f ? 0x62F08A : 0x1F5A34);
        }
        b.skin(GRAIN);
    }

    /** The light of the lamp: four walls that get wider and vanish. */
    private static void beam(Brush b, int color, float power) {
        int near = alpha(color, power), far = alpha(color, 0);
        b.light(true);
        for (int i = 0; i < 4; i++) {
            b.push().move(0, 8.2f, 7.3f).turnZ(i * 90);
            b.quad(-1.2f, 1.2f, 0, near, 1.2f, 1.2f, 0, near, 3.4f, 3.4f, 10, far, -3.4f, 3.4f, 10, far);
            b.pop();
        }
        b.light(false);
    }

    // ---------- carved pumpkin ----------

    /** Rind, its light and dark side, stem, light of the fire, its hottest part. */
    private static final int[][] GOURDS = {{0xE8872B, 0xF5A347, 0xA9540F, 0x6B7F35, 0xFF9A1F, 0xFFF08A}, {0xC9601A, 0xDF7A30, 0x7A350A, 0x4E5A2A, 0xFF4A1A, 0xFFC04A}, {0xF2A03A, 0xFFBE62, 0xB86C1A, 0x6B8F35, 0xFFC52E, 0xFFFBC0}, {0x6FB04A, 0x90CF66, 0x3F7426, 0x7A5A34, 0xA8FF5A, 0xF4FFC8}, {0x4ADE80, 0x8CF7B2, 0x1F8A48, 0x7A5A34, 0xFFC52E, 0xFFFBC0},
            {0xEFE9DA, 0xFFFDF5, 0xB4AA90, 0x6E7A4A, 0xFF9A1F, 0xFFF08A}, {0x46525F, 0x5C6B7A, 0x232A33, 0x2E3A3A, 0x1FC4D6, 0xC8FFFF}};
    private static final String[][] CARVINGS = {{"..a.....a..", ".aaa...aaa.", "aaaa...aaaa", "...........", "a....a....a", "aa.aaaaa.aa", ".aaaaaaaaa.", "..aa.a.aa.."}, {"aa.......aa", "aaaa...aaaa", ".aaaa.aaaa.", "..aa...aa..", "...........", "a.a.a.a.a.a", "aaaaaaaaaaa", ".a.a.a.a.a."},
            {"..aa...aa..", ".aaaa.aaaa.", ".a..a.a..a.", "...........", "a.........a", "aa.......aa", ".aaaaaaaaa.", "..aaaaaaa.."}, {".aaa...aaa.", ".aaa...aaa.", ".aaa...aaa.", "....aaa....", "..aaaaaaa..", "..aaaaaaa..", "..aaaaaaa..", "..aa...aa.."}, {"...........", "..a.....a..", ".aaa...aaa.", "...........", "a.........a", "aa.......aa", ".aaaaaaaaa.", "..........."},
            {"..aa...aa..", ".aaa...aaa.", ".aaa...aaa.", "...........", "....aaa....", "...aaaaa...", "...aaaaa...", "....aaa...."}, {"a.........a", "aaa.....aaa", ".aaa...aaa.", "..aa...aa..", ".....a.....", "a.a..a..a.a", "aaaaaaaaaaa", ".aa.aaa.aa."}};
    private static final String[] FURROWS = {"a.........a"};

    static void pumpkin(Brush b, float t, Motion m) {
        int[] c = m.palette(GOURDS);
        String[] face = m.style < CARVINGS.length ? CARVINGS[m.style] : CARVINGS[0];
        float flicker = 0.4f + 0.6f * noise(t * 6, 4);
        b.skin(GRAIN).on(0, 5.9f, 0, 10.4f, 8, 10.4f, c[0]).on(0, 5.7f, 0, 8.8f, 8.4f, 11.1f, c[0]).on(0, 5.72f, 0, 11.1f, 8.34f, 8.8f, c[0]).on(0, 14.05f, 0, 7.2f, 0.55f, 7.2f, c[1]).skin(SMOOTH);
        for (int i = 1; i < 4; i++) b.push().turnY(i * 90).move(0, 5.9f, 5.58f).size(1, 20, 1).pixels(FURROWS, -2.2f, 0, 0, 0.4f, 0, c[2]).pop();
        // the dark edge above each hole makes it look deep
        b.pixels(face, -3.96f, 6.9f, 5.58f, 0.72f, 0, c[2]).bright(true).pixels(face, -3.96f, 6.62f, 5.61f, 0.72f, 0, mix(c[4], c[5], flicker)).bright(false);
        b.glow(0, 9.6f, 6, 15, c[4], 0.12f + 0.24f * flicker);
        int leaf = mix(c[3], 0x4FA83A, 0.6f);
        b.skin(WOOD).push().move(0, 14.4f, 0).turnZ(6).on(0, 0, 0, 2.8f, 0.9f, 2.8f, mix(c[3], 0, 0.25f)).on(0, 0.8f, 0, 1.9f, 1.4f, 1.9f, c[3]);
        b.move(0, 2, 0).turnZ(24).on(0, 0, 0, 1.7f, 1.4f, 1.7f, c[3]).on(0, 1.3f, 0, 1.95f, 0.4f, 1.95f, mix(c[3], 0xFFFFFF, 0.4f)).pop();
        b.skin(GRAIN).push().move(1, 14.7f, 0.8f).turnY(-40).turnZ(-12 + 4 * wave(t, 0.3f)).box(0, 0, -1.5f, 3.2f, 0.3f, 3, leaf).box(3.1f, 0.02f, -0.9f, 1.2f, 0.26f, 1.8f, leaf).box(0.2f, 0.25f, -0.2f, 3.8f, 0.12f, 0.4f, mix(leaf, 0xFFFFFF, 0.3f)).pop();
        if (!b.rough) for (int i = 0; i < 6; i++) b.cube(-1.4f - i * 0.75f, 15.1f + 0.7f * sin(i * 75), 1 + 0.9f * cos(i * 75), 0.6f, i % 2 == 0 ? c[3] : leaf);
        if (m.style == 4) frogEyes(b, t, 3.1f, 13.9f, 3, c[0], c[1]);
        if (m.style == 6 && !b.rough) for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.3f + i / 5f), a = i * 141, old = b.fade(hill(p));
            b.bright(true).skin(SMOOTH).cube(sin(a) * 6.6f, 7 + p * 10, cos(a) * 6.6f, 0.5f, 1.1f, 0.5f, 0x5CEFF5).bright(false).unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- bucket ----------

    private static final int IRON = 0xC9CFD9, WHITE_IRON = 0xF1F4F8, DARK_IRON = 0x8F98A7, DEEP_IRON = 0x59616F, WATER = 0x3F76E4;
    private static final String[] SHINE = {"a.........b"}, SPILL = {"aaaaaa.aaa", ".aaaa..aa.", ".a.aa...a.", "...aa.....", "....a....."}, GILLS = {"a......a", "........", ".bbbbbb."}, SMIRK = {"b........b", "b........b", ".bbbbbbbb."};

    /** The empty bucket is worn upside down; a full one has to stand. */
    static void bucket(Brush b, float t, Motion m) {
        b.skin(METAL);
        if (m.style == 0) {
            b.on(0, 5.6f, 0, 11.8f, 1.3f, 11.8f, WHITE_IRON).on(0, 6.9f, 0, 10.8f, 3, 10.8f, IRON).on(0, 9.9f, 0, 10, 3, 10, IRON).on(0, 12.9f, 0, 9.2f, 1.2f, 9.2f, DARK_IRON).on(0, 14.1f, 0, 7.6f, 0.4f, 7.6f, IRON);
            shine(b, 6.9f, 3, 5.4f);
            shine(b, 9.9f, 3, 5);
            for (int s = -1; s <= 1; s += 2) {
                // the handle is the strap under the chin
                b.cube(s * 5.9f, 7.6f, 0, 0.9f, 2, 2, DEEP_IRON);
                b.bar(s * 6.2f, 7.4f, 0, s * 5, -0.5f, 4.7f, 0.6f, DARK_IRON);
            }
            b.cube(0, -0.6f, 4.8f, 10.4f, 0.6f, 0.6f, DARK_IRON).cube(0, -0.6f, 4.8f, 3.4f, 1.1f, 1.1f, 0x7A5230);
            float p = part(fract(t / 3), 0, 0.3f);
            if (p > 0 && p < 1 && !b.rough) b.skin(SMOOTH).cube(-4.6f, 5.4f - p * p * 9, 5.6f, 0.45f, 0.8f, 0.45f, 0x6FA8F5);
            b.skin(GRAIN);
            return;
        }
        b.on(0, 5.7f, 0, 9.8f, 1, 9.8f, DARK_IRON).on(0, 6.7f, 0, 10.4f, 3.4f, 10.4f, IRON).on(0, 10.1f, 0, 11.2f, 3.1f, 11.2f, IRON).ring(13.2f, 1.2f, 5.2f, 1, WHITE_IRON);
        shine(b, 6.7f, 3.4f, 5.2f);
        shine(b, 10.1f, 3.1f, 5.6f);
        b.push().move(0, 13.4f, 0).turnX(-32 + 4 * wave(t, 0.4f) - m.swayZ * 16);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 6.3f, 0, 0, 0.9f, 1.8f, 1.8f, DEEP_IRON);
            b.bar(s * 6.5f, 0, 0, s * 5.7f, 4.6f, 0, 0.6f, DARK_IRON);
            b.bar(s * 5.7f, 4.6f, 0, s * 2.6f, 6.6f, 0, 0.6f, DARK_IRON);
        }
        b.cube(0, 6.6f, 0, 5.8f, 0.7f, 0.7f, DARK_IRON).pop().skin(SMOOTH);
        switch (m.style) {
            case 2 -> lava(b, t);
            case 3 -> b.on(0, 12.8f, 0, 10.4f, 1.1f, 10.4f, 0xFDFBF5).pixels(SPILL, -4.5f, 10.1f, 5.6f, 0.88f, 0.75f, 0xFDFBF5);
            case 4 -> {
                b.skin(FUR).on(0, 12.8f, 0, 10.4f, 1.5f, 10.4f, 0xF4FAFF).on(0.4f, 14.3f, -0.3f, 8, 1.1f, 7.6f, 0xFFFFFF).on(-0.3f, 15.4f, 0.2f, 5, 0.9f, 5, 0xF4FAFF).on(0.2f, 16.3f, 0, 2.4f, 0.6f, 2.4f, 0xFFFFFF);
                b.skin(SMOOTH).pixels(SPILL, -4.5f, 10.1f, 5.6f, 0.88f, 0.75f, 0xF4FAFF);
                if (!b.rough) Props.snow(b, t, 6, 7.5f, 16, 12, 0xFFFFFF, 23);
            }
            default -> {
                water(b, t, m);
                if (m.style == 5) axolotl(b, t);
                if (m.style == 6) fish(b, t);
                if (m.style == 7) {
                    float y = 13.2f + 0.3f * wave(t, 0.35f);
                    b.skin(GRAIN).on(0, y, 0.8f, 7.6f, 2.5f, 6, 0x4ADE80).on(0, y - 0.1f, 0.9f, 6.8f, 1, 6.2f, 0xDCFFE6);
                    frogEyes(b, t, 2.5f, y + 2.2f, 1.9f, 0x4ADE80, 0x8CF7B2);
                    b.skin(SMOOTH).pixels(SMIRK, -2.5f, y + 1, 3.83f, 0.5f, 0, 0x17683A, 0x17683A);
                }
            }
        }
        b.skin(GRAIN);
    }

    /** A light and a dark line on each side of the bucket. */
    private static void shine(Brush b, float y, float h, float r) {
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, y, r + 0.02f).size(1, h / 0.7f, 1).pixels(SHINE, -3.85f, 0, 0, 0.7f, 0, WHITE_IRON, DARK_IRON).pop();
    }

    /** Nine pieces of water go up and down; some of it spills when the wearer runs. */
    private static void water(Brush b, float t, Motion m) {
        for (int i = 0; i < 9; i++) {
            int x = i % 3 - 1, z = i / 3 - 1;
            float up = wave(t + x * 0.4f + z * 0.25f, 0.4f);
            b.on(x * 3.46f, 12.8f, z * 3.46f, 3.47f, 0.95f + 0.3f * up, 3.47f, mix(WATER, 0x9CC8FF, 0.22f + 0.2f * up));
        }
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            float p = fract(t * 0.55f + i / 4f), a = i * 90 + 38;
            b.cube(sin(a) * (6 + p * 1.6f), 14.6f + hill(p) * 1.2f - p * p * (4 + 5 * m.speed), cos(a) * (6 + p * 1.6f), 0.5f, 0.7f, 0.5f, 0x6FA8F5);
        }
    }

    private static void lava(Brush b, float t) {
        b.bright(true);
        for (int i = 0; i < 9; i++) b.on((i % 3 - 1) * 3.46f, 12.8f, (i / 3 - 1) * 3.46f, 3.47f, 0.9f + 0.3f * noise(t * 0.7f, i), 3.47f, mix(0xE0500C, 0xFFC23A, noise(t * 0.5f, i + 20)));
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            // bubbles that grow and burst, and sparks
            float p = fract(t * 0.45f + i / 4f), grow = p < 0.7f ? p / 0.7f : 0;
            b.cube(rnd(i) * 6 - 3, 13.9f, rnd(i + 5) * 6 - 3, 1.5f * grow, 0xFFD860).cube(rnd(i) * 9 - 4.5f, 14.5f + p * 5, rnd(i + 5) * 9 - 4.5f, 0.45f * (1 - p), 0xFF8A2E);
        }
        b.pixels(SPILL, -4.5f, 10.1f, 5.6f, 0.88f, 0.75f, mix(0xF0701A, 0xFFB52E, noise(t, 31))).glow(0, 15, 0, 17, 0xFF8A2E, 0.32f);
        b.bright(false);
    }

    /** It looks over the edge and turns its head. */
    private static void axolotl(Brush b, float t) {
        int skin = 0xFBC1DA, gill = 0xE2508C;
        b.skin(GRAIN).push().move(0, 13.4f + 0.3f * wave(t, 0.35f), 2.6f).turnY(18 * wave(t, 0.14f)).turnZ(4 * wave(t, 0.2f)).on(0, 0, 0, 5.8f, 3.3f, 3.8f, skin);
        for (int j = -1; j <= 1; j++) {
            b.on(j * 1.8f, 3.2f, -0.6f, 0.7f, 1.7f - 0.4f * Math.abs(j), 0.6f, gill);
            for (int s = -1; s <= 1; s += 2) b.push().move(s * 2.9f, 1.7f + j * 1.05f, -0.6f).turnZ(s * (j * 16 + 5 * wave(t + j * 0.2f, 0.5f))).cube(s * 0.9f, 0, 0, 1.9f, 0.6f, 0.6f, gill).pop();
        }
        b.skin(SMOOTH).pixels(GILLS, -2.6f, 0.75f, 1.93f, 0.65f, 0, 0x2A1420, 0xD9789F).pop();
        for (int s = -1; s <= 1; s += 2) b.on(s * 3.9f, 14.3f, 5.6f, 1, 0.6f, 1.8f, skin);
        b.push().move(0, 13.4f, -3.2f).turnY(16 * wave(t, 0.45f)).turnX(-18).on(0, 0, 0, 0.7f, 3.4f, 2.6f, 0xF59AC4).pop();
    }

    /** It swims in a circle, and now and then it jumps out of the water. */
    private static void fish(Brush b, float t) {
        float p = fract(t / 4.5f), q = part(p, 0.62f, 0.95f);
        if (q <= 0 || q >= 1) {
            float a = p / 0.62f * 720 + 90;
            b.push().turnY(a).on(3.2f, 13.6f, 0, 0.5f, 1.5f, 1.7f, 0xFF7A1E).on(3.2f, 13.6f, 0.9f, 0.5f, 0.8f, 0.8f, 0xFFA050).pop();
            return;
        }
        b.push().move((q - 0.5f) * 6, 13 + 6 * (1 - (2 * q - 1) * (2 * q - 1)), 0.5f).turnZ((0.5f - q) * 130).skin(SCALES);
        b.cube(0, 0, 0, 3.4f, 2.2f, 1.2f, 0xFF7A1E).cube(0.6f, 0, 0, 0.6f, 2.25f, 1.25f, 0xFFFFFF).cube(-0.9f, 0, 0, 0.6f, 2.25f, 1.25f, 0xFFFFFF);
        b.cube(-2.2f, 0, 0, 1.2f, 2, 0.4f, 0xFFA050).cube(-0.2f, 1.3f, 0, 1.8f, 0.7f, 0.4f, 0xFFA050).cube(1.2f, 0.35f, 0, 0.45f, 0.55f, 1.3f, 0x14161C).pop().skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 0 : 5); i++) b.cube(-3 + rnd(i) * 2 - 1, 14 + rnd(i + 5) * 5 * hill(part(q, 0, 0.6f)), rnd(i + 9) * 3 - 1.5f, 0.55f * (1 - q), 0x9CC8FF);
    }

    // ---------- knight helmet ----------

    /** Metal, its light and dark side, trim, plume, its tips. */
    private static final int[][] KNIGHTS = {{0xB4BDCB, 0xDFE5EE, 0x3A4250, 0xE3A93B, 0xC62A38, 0xFF8A78}, {0xF2B733, 0xFFDC78, 0x6E4408, 0xF6F8FC, 0x2B5BD0, 0x9CC0FF}, {0x45D3C8, 0xA6F5EC, 0x0F5A58, 0xF2F7FA, 0xF2F7FA, 0x8CF0FF}, {0x4A444E, 0x625A67, 0x17141A, 0xE3A93B, 0x6A2F96, 0xC47CFF}, {0xC9744A, 0xE59468, 0x4A2414, 0x55A78A, 0x2F9274, 0x9CEBCB}, {0x23252F, 0x3B4052, 0x08080B, 0xB3202E, 0xB3202E, 0xFF4A5C},
            {0xD3D8E2, 0xF6F8FC, 0x3A4250, 0xC62A38, 0xF4F4F6, 0xFFFFFF}};
    private static final String[] SLIT = {"aaaa.aaaa"}, HOLES = {"a.a.a.", ".a.a.a", "a.a.a."}, CROSS = {"..aa..", "..aa..", "aaaaaa", "aaaaaa", "..aa..", "..aa..", "..aa.."}, STUDS = {"a..a..a..a..a"};

    static void knight(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 7 ? new int[]{0xB4BDCB, 0xDFE5EE, 0x3A4250, k, k, mix(k, 0xFFFFFF, 0.55f)} : m.palette(KNIGHTS);
        b.skin(METAL).on(0, 5.8f, 0, 10.6f, 3.2f, 10.6f, c[0]).on(0, 9, 0, 9.4f, 1.5f, 9.4f, c[0]).on(0, 10.5f, 0, 6.8f, 0.8f, 6.8f, c[1]).on(0, 5.3f, 0, 11, 0.9f, 11, c[3]);
        b.on(0, 8.9f, 0, 1.3f, 1.75f, 9.7f, c[3]).on(0, 10.5f, 0, 1.3f, 1.05f, 7.1f, c[3]).on(0, 6.2f, 0, 1.3f, 2.85f, 10.9f, c[3]);
        // plates for the neck and the cheeks
        b.box(-5.3f, -0.9f, -5.3f, 10.6f, 6.3f, 0.9f, c[0]).box(-5.9f, -1.6f, -6, 11.8f, 1.1f, 1.5f, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            float x = s > 0 ? 4.4f : -5.3f, edge = s > 0 ? 4.35f : -5.5f;
            b.box(x, -0.9f, -4.4f, 0.9f, 6.3f, 6.4f, c[0]).box(x, -0.9f, 2, 0.9f, 2.7f, 2, c[0]).box(s > 0 ? 4.6f : -5.9f, -1.6f, -4.5f, 1.3f, 1.1f, 7, c[3]);
            b.box(edge, 1.8f, 1.6f, 1.15f, 3.6f, 0.6f, c[3]).box(edge, 1.4f, 1.6f, 1.15f, 0.6f, 2.8f, c[3]);
            b.cube(s * 5.6f, 6.9f, 0.6f, 0.9f, 2.6f, 2.6f, c[3]).cube(s * 5.8f, 6.9f, 0.6f, 0.9f, 1.2f, 1.2f, c[1]);
            if (m.style == 6) b.skin(SMOOTH).push().turnY(s * 90).pixels(CROSS, -0.4f, 0, 5.33f, 0.7f, 0, c[3]).pop().skin(METAL);
        }
        b.skin(SMOOTH);
        if (!b.rough) around(b, STUDS, -4.9f, 5.5f, 5.53f, 0.75f, c[1]);
        // the visor is up; it slips a little now and then
        float slip = 20 * hill(part(fract(t / 9), 0.6f, 0.68f)) + 3 * m.speed * Math.abs(wave(t, 1.7f));
        b.skin(METAL).push().move(0, 6.9f, 0.6f).turnX(-62 + slip);
        b.box(-5.6f, -4, 5, 11.2f, 4.6f, 0.9f, c[0]).box(-5.7f, -4.3f, 4.95f, 11.4f, 0.6f, 1.1f, c[3]).box(-2.6f, -3.6f, 5.8f, 5.2f, 2.7f, 1.3f, c[1]);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 5 : -5.7f, -1.5f, -0.4f, 0.7f, 2.1f, 5.5f, c[0]);
        b.skin(SMOOTH).pixels(SLIT, -4.5f, -0.7f, 5.93f, 1, 0, c[2]).pixels(HOLES, -1.8f, -3.2f, 7.13f, 0.6f, 0, c[2]).pop();
        // feathers that lie down in the wind
        b.skin(METAL).on(0, 11.4f, -2.2f, 1.9f, 1.1f, 1.9f, c[3]).skin(FUR).push().move(0, 12.2f, -2.2f).turnX(14).turnZ(-m.swayX * 10);
        for (int i = 0; i < 8; i++) {
            float w = i == 7 ? 1 : 1.7f + 1.3f * hill((i + 1) / 8f);
            b.on(0, 0, 0, w, 1.75f, w * 1.15f, mix(c[4], c[5], i / 7f)).move(0, 1.5f, 0).turnX(-15 - i * 2 + 4 * wave(t - i * 0.12f, 0.4f) - m.swayZ * 5).turnZ(2.5f * wave(t - i * 0.14f, 0.3f));
        }
        b.pop().skin(GRAIN);
    }

    // ---------- tnt ----------

    /** Sticks, their light and dark side, band, letters, the ends of the sticks. */
    private static final int[][] BOXES = {{0xD8402A, 0xEE6A4A, 0xA0261A, 0xEDE8DC, 0x2A2320, 0xE2BE94}, {0x5DBB4F, 0x8FDB78, 0x3B8330, 0xE2F5D8, 0x14240F, 0xC4E8B6}, {0x5FB4EC, 0x9AD6FA, 0x2F80BE, 0xF4FBFF, 0x23609A, 0xE4F6FF}, {0x2A2C36, 0x40434F, 0x14151B, 0xB3202E, 0xFFE9E0, 0x9A9DAA}, {0x7B4BE0, 0xA27CF5, 0x5228A8, 0xFFE27A, 0xC62A7A, 0xFFF3C0}, {0xFF86B8, 0xFFB3D3, 0xD9588F, 0xFFF6FA, 0xD12F72, 0xFFE4EE}};
    private static final String[] TNT = {"aaa.a...a.aaa", ".a..aa..a..a.", ".a..a.a.a..a.", ".a..a..aa..a.", ".a..a...a..a."};
    private static final String[][] LABELS = {TNT, {"aaa..aa.aa..aaa", "a....aa.aa..a..", "aaa....a....aaa", "..a...aaa.....a", "aaa...a.a...aaa"}, {"aaa.aaa.aaa", ".a..a...a..", ".a..a...aaa", ".a..a...a..", "aaa.aaa.aaa"}, {"aa..aaa.a...a", "a.a.a.a.aa.aa", "aa..aaa.a.a.a", "a.a.a.a.a...a", "aa..a.a.a...a"},
            {"a.a.aaa.a.a", "a.a.a.a.a.a", ".a..aaa..a.", ".a..a.a..a.", ".a..a.a..a."}, {".a.a...a.a...a.a.", "aaaaa.aaaaa.aaaaa", "aaaaa.aaaaa.aaaaa", ".aaa...aaa...aaa.", "..a.....a.....a.."}, TNT};
    private static final String[] STICKS = {"ab.ab.ab.ab.ab"}, ENDS = {"a.a.a.a", ".......", "a.a.a.a", ".......", "a.a.a.a", ".......", "a.a.a.a"};

    static void tnt(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 6 ? new int[]{k, mix(k, 0xFFFFFF, 0.35f), mix(k, 0, 0.35f), 0xF4F4F6, 0x20212B, mix(k, 0xFFFFFF, 0.75f)} : m.palette(BOXES);
        // the fuse burns down, the box blinks and swells, and then only a little smoke comes out
        float p = fract(t / 12), left = 5 * (1 - part(p, 0.04f, 0.78f)), swell = part(p, 0.88f, 0.94f) * (p < 0.94f ? 1 : 0), puff = part(p, 0.94f, 1);
        String[] label = LABELS[Math.floorMod(m.style, LABELS.length)];
        float s = Math.min(0.62f, 9.6f / label[0].length());
        b.push().move(0, 5.7f, 0).size(1 + 0.08f * swell).skin(GRAIN).on(0, 0, 0, 10.4f, 9, 10.4f, c[0]).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            if (!b.rough) b.push().turnY(i * 90).move(0, 0, 5.22f).size(1, 9 / 0.743f, 1).pixels(STICKS, -5.2f, 0, 0, 0.743f, 0, c[1], c[2]).pop();
            b.push().turnY(i * 90).pixels(label, -label[0].length() * s / 2, 2.85f, 5.44f, s, 0, c[4]).pop();
        }
        b.on(0, 2.5f, 0, 10.8f, 3.8f, 10.8f, c[3]).on(0, 2.35f, 0, 10.85f, 0.3f, 10.85f, mix(c[3], 0, 0.2f)).on(0, 6.15f, 0, 10.85f, 0.3f, 10.85f, mix(c[3], 0, 0.2f));
        b.on(0, 8.95f, 0, 9.9f, 0.1f, 9.9f, c[2]).push().move(0, 9.07f, 0).turnX(-90).pixels(ENDS, -4.55f, -4.55f, 0, 1.3f, 0, c[5]).pop();
        fuse(b, t, left);
        if (p > 0.78f && p < 0.94f && fract(t * 2.5f) < 0.5f) b.bright(true).on(0, -0.1f, 0, 11.1f, 9.35f, 11.1f, 0xA8FFFFFF).bright(false);
        for (int i = 0; i < (puff > 0 && !b.rough ? 7 : 0); i++) {
            float a = i * 137, old = b.fade(1 - puff);
            b.cube(sin(a) * puff * 5, 9.5f + puff * (2 + 4 * rnd(i)), cos(a) * puff * 5, 1 + 2 * puff, i % 2 == 0 ? 0xE6E6EA : 0xB9BAC4).unfade(old);
        }
        b.pop().skin(GRAIN);
    }

    /** The cord on top of the box and the sparks at its end. */
    private static void fuse(Brush b, float t, float left) {
        b.push().move(0, 9, 0).on(0, 0, 0, 1.9f, 0.5f, 1.9f, 0x3A322C);
        for (int i = 0; i < left; i++) {
            float h = Math.min(1, left - i);
            b.skin(STRAW).on(0, 0, 0, 0.7f, h + 0.1f, 0.7f, i % 2 == 0 ? 0xCFC3A6 : 0xA89A7A).move(0, h, 0);
            if (h == 1) b.turnZ(-13).turnX(6);
        }
        b.skin(SMOOTH).bright(true);
        if (left > 0) {
            b.cube(0, 0.2f, 0, 0.9f + 0.4f * noise(t * 14, 2), 0xFFF3B0).glow(0, 0.3f, 0, 8, 0xFFB53A, 0.75f);
            for (int i = 0; i < (b.rough ? 0 : 6); i++) {
                float q = fract(t * 1.7f + i / 6f), a = i * 100 + (int) (t * 1.7f + i / 6f) * 47, r = 2.6f * q;
                b.cube(sin(a) * r, 0.4f + 2.2f * q - 2.6f * q * q, cos(a) * r, 0.5f * (1 - q), q < 0.4f ? 0xFFF08A : 0xFF8A2E);
            }
        }
        b.bright(false).pop();
    }

    // ---------- dragon skull ----------

    /** Scales, their light and dark side, horns, eyes, their bright middle. */
    private static final int[][] DRAGONS = {{0x1E1E24, 0x383842, 0x0D0D11, 0x9A9AA6, 0xB02CF0, 0xF8CCFF}, {0x9E1F22, 0xCC453C, 0x5E0F14, 0xEBDDB6, 0xFFA82E, 0xFFF3B0}, {0x7FBCE6, 0xC4E6FA, 0x4680B2, 0xF2FBFF, 0x1FA8E8, 0xE8FFFF}, {0xE2DAC6, 0xF8F4E8, 0xA89D82, 0xC9BFA4, 0xD8380F, 0xFFC27A}, {0xE8AE2E, 0xFFDC78, 0xA06C10, 0xFFF3D0, 0xE0263A, 0xFFC8C0}, {0x1F9A5A, 0x4ADE80, 0x0F5C36, 0xF0E6C0, 0xF0B31E, 0xFFF8C0}};
    private static final String[] GLARE = {"AAB...BAA", ".AB...BA."}, FANGS = {"aa.aa.aa.aa", "a..a...a..a"}, LOWER = {"a..a...a..a", "aa.aa.aa.aa"};

    static void dragon(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 6 ? new int[]{mix(k, 0, 0.45f), k, mix(k, 0, 0.72f), 0xF0E6C0, k, 0xFFFFFF} : m.palette(DRAGONS);
        // it breathes calmly, and now and then it roars
        float roar = hill(part(fract(t / 8), 0.55f, 0.85f)), mouth = 0.12f + 0.1f * wave(t, 0.25f) + 0.85f * roar;
        b.skin(SCALES).on(0, 5.6f, 0, 10.8f, 6, 10.8f, c[0]).on(0, 11.6f, -0.6f, 9, 0.6f, 9, c[1]);
        b.box(-5.4f, -1, -5.4f, 10.8f, 6.7f, 1, c[0]).box(-5.8f, -1.7f, -5.8f, 11.6f, 1, 1.5f, c[2]);
        if (!b.rough) for (int i = 1; i < 4; i++) b.push().turnY(i * 90).pixels(MOTTLE, -5, 5.6f, 5.42f, 0.75f, 0, c[1], c[2]).pop();
        for (int s = -1; s <= 1; s += 2) {
            float x = s > 0 ? 4.4f : -5.4f;
            b.skin(SCALES).box(x, -1, -4.4f, 1, 6.7f, 6.2f, c[0]).box(x, 2.6f, 1.8f, 1, 3, 2, c[0]).box(s > 0 ? 4.6f : -5.8f, -1.7f, -4.3f, 1.2f, 1, 6.3f, c[2]);
            b.push().move(s * 3, 10.7f, 5.4f).turnZ(s * 15).cube(0, 0, 0, 4.4f, 1.1f, 1.5f, c[2]).pop();
            // the horns point back
            b.skin(WOOD).push().move(s * 3.4f, 11.2f, -2.2f).turnX(-52).turnZ(-s * 14);
            for (int i = 0; i < 3; i++) b.on(0, 0, 0, 2.3f - i * 0.6f, 2.8f, 2.3f - i * 0.6f, mix(c[3], c[2], 0.5f - i * 0.25f)).move(0, 2.5f, 0).turnX(18);
            b.pop().skin(SCALES).on(s * 1.7f, 12, 0.8f, 1.2f, 1.7f, 3.4f, c[2]);
        }
        for (int i = 0; i < 3; i++) b.box(-0.8f, 9 - i * 3.6f, -7.2f + i * 0.2f, 1.6f, 1.9f, 1.9f, c[1]);
        b.skin(SMOOTH).pixels(GLARE, -4.5f, 8.7f, 5.43f, 1, 0, c[4], c[5]);
        b.skin(SCALES).push().move(0, 6, 4.8f).turnX(-13 * mouth).box(-3.8f, 0, 0, 7.6f, 2.6f, 7, c[0]).box(-3.2f, 2.5f, 3.6f, 6.4f, 0.5f, 3.2f, c[1]);
        for (int s = -1; s <= 1; s += 2) b.on(s * 1.9f, 2.9f, 5.9f, 1.3f, 0.8f, 1.5f, c[2]).skin(SMOOTH).push().move(0, 0, 3.5f).turnY(s * 90).pixels(FANGS, -3.3f, -1.1f, 3.78f, 0.6f, 0, 0xF6F1E2).pop().skin(SCALES);
        b.skin(SMOOTH).pixels(FANGS, -3.3f, -1.1f, 7.02f, 0.6f, 0, 0xF6F1E2).pop();
        // the lower jaw is under the chin
        b.skin(SCALES).push().move(0, -0.5f, 0.6f).turnX(9 * mouth);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 4.3f : -5.3f, -1.1f, 0, 1, 1.5f, 5.2f, c[0]);
        b.box(-5.3f, -1.3f, 4.3f, 10.6f, 1.2f, 1.6f, c[0]).box(-3.8f, -1.3f, 5.7f, 7.6f, 1.1f, 2.8f, c[0]).box(-1.6f, -0.3f, 4.8f, 3.2f, 0.35f, 3, 0xB8405A);
        b.skin(SMOOTH).pixels(LOWER, -3.3f, -0.4f, 8.53f, 0.6f, 0, 0xF6F1E2).pop();
        if (roar > 0.05f && !b.rough) for (int i = 0; i < 8; i++) {
            float q = fract(t * 0.9f + i / 8f), old = b.fade(roar * (1 - q));
            b.bright(true).cube((rnd(i) - 0.5f) * (3 + 6 * q), 5.8f + (rnd(i + 9) - 0.4f) * 4 * q, 11.5f + 8 * q, 0.7f + 1.3f * q, i % 2 == 0 ? c[4] : c[5]).bright(false).unfade(old);
        }
        b.skin(GRAIN);
    }
}
