package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The list of everything for the face, the masks, and the parts that {@link Glasses} and {@link Makeup} use too. The measures are explained at {@link #face}. */
final class Masks {
    private Masks() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        face("shades", "Pixel shades", Glasses::shades).style("Black", 0x14161D, 0xFFFFFF).style("Gold", 0xE9A92E, 0x4E2E12).style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Pink", 0xFF5FAE, 0x9B2A68)
                .style("Theme", 0x4ADE80, 0x14161D).style("Deal with it", 0x14161D).style("Galaxy", 0x502788, 0x100A28).style("Sunset", 0xF5683C, 0x5A2C8E);
        face("round", "Round glasses", Glasses::round).style("Gold", 0xE0A030, 0xA8DCFF).style("Silver", 0xAEB6C4, 0xD0E4F8).style("Wizard", 0x1D1B22, 0xD8584A).style("Rose", 0xE89A8C, 0xFF7FAE)
                .style("Theme", 0x4ADE80, 0x23262E).style("Steampunk", 0xB06A38, 0xF0A848).style("Hypno", 0x7B2FE0, 0xFFFFFF);
        face("hearts", "Heart glasses", Glasses::hearts).style("Red", 0xFF3F74, 0xD92A5C).style("Pink", 0xFF90CC, 0xFFC6E6).style("Blue", 0x4A98FF, 0x2C6BE0).style("Stars", 0xFFD84A, 0xF2A818)
                .style("Frogs", 0x4ADE80, 0xFF9DB0).style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Theme", 0x4ADE80).style("Broken", 0x3E3546, 0xFF3F5E);
        face("visor", "Cyber visor", Glasses::visor).style("Theme", 0x4ADE80, 0x3A4152).style("Pilot", 0x35E6FF, 0x3A4152).style("Red scanner", 0xFF2A2A, 0x3A4152).style("Sound", 0xB44CFF, 0x3A4152)
                .style("Matrix", 0x38FF5A, 0x0B0E15).style("Sunset", 0xFF7A3C, 0x8A2A92).style("White", 0xE6EAF2, 0x4ADE80);
        face("vr", "VR headset", Glasses::vr).style("White", 0xE4E8F0, 0x0D1018).style("Black", 0x23262F, 0x4ADE80).style("Frog", 0x4ADE80, 0x0E2418).style("Heart eyes", 0xFF9CCB, 0xFF3F74)
                .style("Loading", 0x8D97A8, 0x56C8FF).style("Arcade", 0x6A4FC0, 0xFFD23C).style("Retro", 0xD8D0BA, 0x9BBC0F);
        face("laser", "Laser eyes", Glasses::laser).style("Red", 0xFF2424).style("Green bolts", 0x34FF3C).style("Blue storm", 0x2E8CFF, 0xBFE4FF).style("Purple spiral", 0xB43CFF).style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Theme", 0x4ADE80);
        face("flames", "Burning eyes", Glasses::flames).style("Theme", 0x4ADE80, 0xFFFFFF).style("Fire", 0xFF8A1E, 0xFFD23C).style("Soul fire", 0x25BEDC, 0x86F7F2).style("Toxic", 0x4AD338, 0xB4F548)
                .style("Ender", 0xC850F0, 0x7A1FB0).style("Frost", 0xD8F6FF, 0x5AA8E8).style("Rainbow", 0xFF4A6A, 0x4AA8FF);
        face("oni", "Oni mask", Masks::oni).style("Red", 0xD02430, 0xE9A92E).style("Blue", 0x2C62C8, 0xC4CCDA).style("Black", 0x2A262E, 0xFF3A20).style("Gold", 0xE9AE34, 0xC02430)
                .style("White", 0xF0E8DC, 0xC02430).style("Theme", 0x4ADE80, 0x4A5060);
        face("kitsune", "Fox mask", Masks::kitsune).style("White", 0xFFFAF4, 0xD8222F).style("Black", 0x2A2630, 0xFFB52A).style("Pink", 0xFFE3EC, 0xE8397A).style("Golden", 0xF4BC3C, 0xC01A2C)
                .style("Frost", 0xE4F6FF, 0x2E9BE8).style("Theme", 0xF6F8FA, 0x4ADE80);
        face("plague", "Plague doctor", Masks::plague).style("Leather", 0x7A5434, 0x7FE8FF).style("White", 0xF0E9DA, 0xFF4A4A).style("Raven", 0x2E2B34, 0xB66CFF).style("Brass", 0xC48A34, 0x9CFF6A)
                .style("Theme", 0x3A3E48, 0x4ADE80);
        face("gas", "Gas mask", Masks::gas).style("Green", 0x343A40, 0x5CF070).style("Black", 0x24262C, 0xFF3030).style("Toxic", 0x3A4A2C, 0xB8FF2E).style("Orange", 0xE87820, 0x9ADCFF)
                .style("Army", 0x6A7046, 0xFFC04A).style("Theme", 0x2A2D34, 0x4ADE80);
        face("skull", "Skull mask", Masks::skull).style("Bone", 0xEDE6D3, 0xBDB39A).style("Skeleton", 0xD2D2CE, 0x141416).style("Wither", 0x34343A, 0x9CE8FF).style("Gold", 0xEEB136, 0xFF3048)
                .style("Sugar skull", 0xFFFBF4, 0xFF4F8E).style("Crystal", 0x8AE4F4, 0xE4FFFF).style("Neon", 0x1C1E24, 0x4ADE80);
        face("ninja", "Ninja", Masks::ninja).style("Theme", 0x2A2C36, 0x4ADE80).style("Black", 0x24252C, 0x3E414C).style("Red", 0x7E1420, 0xF0BE4A).style("Blue", 0x1E3A78, 0x4AA8F5)
                .style("White", 0xEEF0F4, 0xC8CED8).style("Green", 0x2E5A34, 0x8FD05A).style("Shadow", 0x1C1626, 0xC88CFF);
        face("patch", "Eye patch", Makeup::patch).style("Pirate", 0x1E1B24, 0xEDE8DA).style("Medical", 0xF6F4EE, 0xE03038).style("Robot eye", 0xA2AAB8, 0xFF2424).style("Heart", 0xFF6FAE, 0xFFFFFF)
                .style("Gold", 0xF0B83A, 0xFF3A56).style("Frog", 0x23262E, 0x4ADE80);
        face("gentleman", "Gentleman", Makeup::gentleman).style("Handlebar", 0x4A2E1C, 0xE0A030).style("Pencil", 0x1A171C, 0x23262E).style("Walrus", 0xB4B8C2, 0xC4CCDA).style("Chevron", 0x7A4A26, 0xE0A030)
                .style("Twisted", 0x241E22, 0xE0A030).style("Long", 0x17151A, 0xC02430).style("Golden", 0xF4BC3C, 0xFFFFFF);
        face("beard", "Big beard", Makeup::beard).style("Santa", 0xFFFFFF, 0xD8E0EC).style("Brown", 0x7A4C2C).style("Ginger", 0xD86E2C).style("Black", 0x2C2830).style("Dwarf braids", 0xBE7430, 0xF4BC3C)
                .style("Frosty", 0xD4F0FC, 0x8AD8F8).style("Wizard", 0xBEC2CE).style("Theme", 0x4ADE80);
        face("gum", "Bubble gum", Makeup::gum).style("Pink", 0xFF7DB8).style("Blue", 0x56B4FF).style("Slime", 0x6CC85A, 0x4E9C40).style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Theme", 0x4ADE80);
        face("ender", "Ender eyes", Glasses::ender).style("Purple", 0xD94CFF, 0x9A00E0).style("Green", 0x3DF56A, 0x0F9A3C).style("Angry", 0xFF3048, 0xA00018).style("Soul", 0x3FE4F0, 0x1488C0)
                .style("Dragon", 0xE060FF, 0x1A0428).style("Theme", 0x4ADE80).style("Blank", 0xF4F8FF).fresh();
        face("glasses3d", "3D glasses", Glasses::glasses3d).style("Cinema", 0xFF2038, 0x18C8FF).style("Black", 0x22242C, 0xFF2038).style("Green and pink", 0x28E05A, 0xFF3CD0).style("Popcorn", 0xFFF3C8, 0xE03038)
                .style("Glitch", 0x18C8FF, 0xFF2038).style("Theme", 0x4ADE80, 0x22242C).fresh();
        face("creeper", "Creeper face", Masks::creeper).style("Creeper", 0x62C452, 0x0C120C).style("Charged", 0x62C452, 0x4AB8FF).style("Snowy", 0xF4FAFF, 0x86BFA4).style("Autumn", 0xE88A2A, 0x86381A)
                .style("Cherry", 0xFFA9CC, 0xC4588C).style("Gold", 0xF5C23E, 0x9A6412).style("Theme", 0x4ADE80).fresh();
        face("bandana", "Bandana", Masks::bandana).style("Red", 0xC8242E, 0xFFFFFF).style("Black", 0x24262E, 0xE4E8F0).style("Blue", 0x2456B0, 0xFFFFFF).style("Skull", 0x1C1D22, 0xF4EEDC)
                .style("Frog", 0x4ADE80, 0xFF9DB0).style("Shark", 0x5A7C96, 0xFFFFFF).style("Camouflage", 0x5C6B3C, 0x3E4A28).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        face("knightvisor", "Iron visor", Masks::knightvisor).style("Iron", 0xC2C8D2, 0xEEF1F6).style("Gold", 0xF2BE3C, 0xD8303C).style("Diamond", 0x54DCD4, 0xB4FFF8).style("Netherite", 0x4A4448, 0xE8B63C)
                .style("Copper", 0xD0764C, 0x5CC49A).style("Dark knight", 0x22222A, 0xFF2A2A).style("Theme", 0x3E4450, 0x4ADE80).fresh();
        face("clown", "Clown nose", Makeup::clown).style("Classic", 0xF0283A, 0x2E7CE8).style("Sad", 0x2E7CE8, 0x6CC4FF).style("Jester", 0xD8283A, 0x1C1A22).style("Creepy", 0xF8F6F2, 0xC00E1E)
                .style("Reindeer", 0xFF2A2A).style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Theme", 0x4ADE80).fresh();
        face("catface", "Cat face", Makeup::catface).style("Cat", 0xFF7AA8, 0xFFFFFF).style("Tiger", 0xE86A7A, 0x2A1A16).style("Bunny", 0xFF9DB0, 0xFFFFFF).style("Fox", 0xF08A32, 0xFFFAF2)
                .style("Frog", 0x4ADE80, 0xD9FFE4).style("Black cat", 0x1C1820).style("Theme", 0x4ADE80).fresh();
        face("steve", "Pixel beard", Makeup::steve).style("Default", 0x5A3A24, 0x9C5A4C).style("Full", 0x3E2818).style("Goatee", 0x1C181C).style("Stubble", 0x8A6A54).style("Sideburns", 0xC8642A)
                .style("Moustache", 0x6A4426).style("Viking", 0xE0B45A, 0xC8D0DC).style("Theme", 0x4ADE80).fresh();
        face("warpaint", "War paint", Makeup::warpaint).style("Stripes", 0xD0202C).style("Highlander", 0x2A66D0, 0xFFFFFF).style("Tribal", 0xE0522A, 0xF6EEDC).style("Sport", 0x15131A).style("Claws", 0xB01420)
                .style("Bandit", 0x17151C).style("Frog feet", 0x4ADE80).style("Theme", 0x4ADE80).fresh();
        face("screen", "Robot screen", Glasses::screen).style("Green", 0x4ADE80, 0x3A4048).style("White", 0xE4E8F0, 0x48D8FF).style("Old TV", 0xFFB02E, 0xCDBF9C).style("Cat", 0xFFB4DA, 0xFF7EC4)
                .style("Rainbow", 0xFF4A6A, 0x4AA8FF).style("Theme", 0x4ADE80, 0x23262E).fresh();
        face("diver", "Diving mask", Glasses::diver).style("Yellow", 0xFFC81E, 0xA8E4FF).style("Black", 0x2A2E38, 0xA8E4FF).style("Pink", 0xFF6FAE, 0xA8E4FF).style("Blue", 0x2E8CFF, 0xA8E4FF)
                .style("Aquarium", 0x2E8CFF, 0xFF7A1E).style("Theme", 0x4ADE80, 0xA8E4FF).style("Copper", 0xD88A2A, 0x6E4020).fresh();
    }

    /** Everything for the face is painted on the second layer of the skin: one unit is one pixel of it, the face lies at z = 4, x goes from -4 to 4 and y from 0 to 8, and the eyes are between 3 and 4. */
    private static Wardrobe.Thing face(String id, String title, Wardrobe.Painter p) {
        return Wardrobe.face(id, title, (b, t, m) -> p.paint(b.move(0, 4, 0).size(1.125f).move(0, -4, 0), t, m));
    }

    /** True for a short moment every few seconds. */
    static boolean blinks(float t, int seed) {
        return fract(t * 0.24f + rnd(seed)) > 0.96f;
    }

    /** The straps that hold a mask or a headset: along both sides of the head from a place further in front, and around the back. */
    static void strap(Brush b, float y, float h, float from, int color) {
        if (b.rough) {
            // far away one box through the head looks the same
            b.box(-4.25f, y, -4.25f, 8.5f, h, Math.min(from, 3.4f) + 4.25f, color);
            return;
        }
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 3.5f : -4.25f, y, -3.5f, 0.75f, h, from + 3.5f, color);
        b.box(-4.25f, y, -4.25f, 8.5f, h, 0.75f, color);
    }

    /** Soft light that looks to the front, for glowing eyes. It costs 8 sides, {@link Brush#glow} costs 48. */
    static void halo(Brush b, float x, float y, float z, float size, int rgb, float power) {
        b.push().move(x, y, z).turnX(90).light(true).disc(8, 0, 0, alpha(rgb, power), size / 2, 0x01000000 | rgb & 0xFFFFFF);
        b.light(false).pop();
    }

    private static final String[] TILE = {"a"};

    /** A flat rectangle from its lower left corner that looks to the front. It costs only one side. */
    static void tile(Brush b, float x, float y, float z, float w, float h, int color) {
        b.push().move(x, y, z).size(w, h, 1).pixels(TILE, 0, 0, 0, 1, 0, color).pop();
    }

    private static final String[] ONI_EYE = {
            ".bbbbb",
            "bbCDCb",
            "bbCDCb",
            ".bbbb."}, ONI_MOUTH = {
            "bbbbbbbbbbb",
            "aabaabaabaa",
            "bbbbbbbbbbb",
            "baabaabaaba"};
    /** Face with its dark and light side, horns from the bottom to the top, eyes, trim. */
    private static final int[] ONI_RED = {0xD02430, 0x8E1420, 0xF0505A, 0xB87818, 0xE9A92E, 0xFFD978, 0xFFC02A, 0xF0BE4A}, ONI_BLUE = {0x2C62C8, 0x1A3A86, 0x5E94F0, 0x8E98AC, 0xC4CCDA, 0xF6F8FC, 0xFFE04A, 0xD4DAE6},
            ONI_BLACK = {0x2A262E, 0x141218, 0x4C4654, 0x5C1418, 0x9C2424, 0xE84A30, 0xFF3A20, 0xC8301E}, ONI_GOLD = {0xE9AE34, 0xA87018, 0xFFDC80, 0x7E1420, 0xC02430, 0xF0606A, 0x38F088, 0xC02430},
            ONI_WHITE = {0xF0E8DC, 0xC2B4A4, 0xFFFFFF, 0x2A262E, 0x4A4450, 0x746C7C, 0xFF3A3A, 0xC02430};

    /** The face of a Japanese demon. The blue one has only one horn, and the black one has lost half of one. */
    static void oni(Brush b, float t, Motion m) {
        int c = m.color, blue = 1, black = 2, white = 4;
        int[] p = m.palette(ONI_RED, ONI_BLUE, ONI_BLACK, ONI_GOLD, ONI_WHITE, new int[]{mix(c, 0, 0.18f), mix(c, 0, 0.5f), mix(c, 0xFFFFFF, 0.35f), 0x2A2E38, 0x4A5060, 0x8A92A6, mix(c, 0xFFFFFF, 0.6f), 0xE4E8F0});
        int bone = 0xFFF6DC, night = 0x120A0C;
        b.skin(GRAIN);
        b.box(-4.5f, 1.5f, 3.4f, 9, 6.25f, 1.35f, p[0]).box(-3.75f, -0.25f, 3.4f, 7.5f, 1.75f, 1.2f, p[1]);
        b.box(-3.25f, 0, 4.4f, 6.5f, 2.1f, 0.6f, m.style == white ? 0xC02430 : p[1]);
        b.box(-1.5f, 5.5f, 4.5f, 3, 2, 0.55f, p[0]).box(-0.5f, 3.25f, 4.6f, 1, 2.5f, 0.75f, p[0]).box(-1, 2.25f, 4.6f, 2, 1.25f, 1.2f, p[2]);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s > 0 ? 3.5f : -4.4f, 1.75f, 1.75f, 0.9f, 5.5f, 1.65f, p[1]);
            b.box(s * 3.1f - 1, 1.9f, 4.5f, 2, 1, 0.75f, p[2]);
            // brows that go up in steps
            b.box(s * 1 - 0.75f, 4.1f, 4.6f, 1.5f, 0.75f, 1, p[1]).box(s * 2.1f - 0.85f, 4.6f, 4.62f, 1.7f, 0.75f, 0.9f, p[1]).box(s * 3.4f - 0.9f, 5.1f, 4.6f, 1.8f, 0.75f, 0.75f, p[1]);
            if (!b.rough) b.box(s * 4.5f - 0.5f, 5.6f, 4, 1, 1, 0.9f, p[1]);
            b.push().size(s, 1, 1).pixels(ONI_EYE, 0.6f, 2.9f, 4.78f, 0.5f, 0, 0, night, p[6], mix(p[6], 0, 0.75f)).pop();
            // tusks out of the lower jaw
            b.box(s * 2.4f - 0.4f, 0.6f, 4.8f, 0.8f, 1.4f, 0.8f, bone).taper(s * 2.4f, 2, 5.2f, 0.8f, 0.8f, 1.1f, 0, 0, bone);
        }
        b.skin(SMOOTH).pixels(ONI_MOUTH, -2.0625f, 0.2f, 5.02f, 0.375f, 0, bone, night);
        for (int s = -1; s <= 1; s += 2) tile(b, s * 0.55f - 0.2f, 2.35f, 5.82f, 0.4f, 0.4f, p[1]);
        b.skin(METAL);
        if (m.style == blue) horn(b, 0, 0, 1.25f, 4, p);
        else for (int s = -1; s <= 1; s += 2) horn(b, s * 2.9f, s * 0.35f, 1, m.style == black && s > 0 ? 2 : 4, p);
        // a jewel, or cracks full of embers
        if (m.style != blue) b.push().move(0, 6.5f, 5.05f).turnZ(45).cube(0, 0, 0, 1, 1, 0.4f, p[7]).pop();
        if (m.style == black) {
            float glow = 0.6f + 0.4f * wave(t, 0.35f);
            b.bright(true).pixels(EMBERS, -4, 5, 4.79f, 0.5f, 0, mix(0x6A1408, 0xFF6A1E, glow)).bright(false);
        }
        strap(b, 4.25f, 0.75f, 1.75f, p[7]);
        b.skin(GRAIN);
    }

    private static final String[] EMBERS = {
            "..a..........a..",
            "..aa.......aaa..",
            "...a.......a....",
            ".aaa............",
            ".a............a."};

    /** A horn out of up to four pieces that get smaller and lighter; without the last ones it is broken off. */
    private static void horn(Brush b, float x, float lean, float size, int pieces, int[] p) {
        b.push().move(x, 7.25f, 4.1f).size(size);
        b.box(-1.05f, 0.35f, -1, 2.1f, 0.6f, 2, p[7]).box(-0.875f, 0, -0.85f, 1.75f, 1.75f, 1.7f, p[3]);
        b.box(-0.7f + lean, 1.75f, -0.6f, 1.4f, 1.25f, 1.45f, p[4]);
        if (pieces > 2) b.box(-0.5f + lean * 1.7f, 3, -0.25f, 1, 1.1f, 1.1f, p[5]);
        if (pieces > 3) b.taper(lean * 1.7f, 4.1f, 0.4f, 0.75f, 0.75f, 1.3f, 0, 0, mix(p[5], 0xFFFFFF, 0.4f));
        b.pop();
    }

    private static final String[] FOX_EYE = {
            ".....aa",
            "..aaaba",
            "aabCCb.",
            ".abbb.."}, FOX_MARK = {
            "a...a",
            "aa.aa",
            ".aaa.",
            "..a..",
            "..a.."}, FOX_CHEEK = {
            ".aaaa",
            ".....",
            "aaaa."}, BLOSSOM = {
            ".a.a.",
            "aaaaa",
            ".aba.",
            "aaaaa",
            ".a.a."};
    /** Fur with its dark side, marks, eyes, bells. */
    private static final int[] FOX_WHITE = {0xFFFAF4, 0xD8CCC4, 0xD8222F, 0xFFC93A, 0xF0B430}, FOX_BLACK = {0x2A2630, 0x18151C, 0xFFB52A, 0xFF5A2A, 0xF0B430}, FOX_PINK = {0xFFE3EC, 0xF2B4CA, 0xE8397A, 0xFFF2A8, 0xFFFFFF},
            FOX_GOLD = {0xF4BC3C, 0xB87C1E, 0xC01A2C, 0xFFFFFF, 0xFFE9A8}, FOX_FROST = {0xE4F6FF, 0xA4CCE8, 0x2E9BE8, 0xC8FFFF, 0xBFE4FF};

    /** The mask of a fox from the shrines. Its ears twitch, its bells swing. */
    static void kitsune(Brush b, float t, Motion m) {
        int c = m.color, black = 1, pink = 2, gold = 3, frost = 4;
        int[] p = m.palette(FOX_WHITE, FOX_BLACK, FOX_PINK, FOX_GOLD, FOX_FROST, new int[]{0xF6F8FA, 0xC4CAD2, c, mix(c, 0xFFFFFF, 0.5f), mix(c, 0xFFFFFF, 0.3f)});
        boolean shines = m.style == black || m.style == frost;
        b.skin(m.style == gold ? METAL : SMOOTH);
        b.box(-4.25f, 2.75f, 3.4f, 8.5f, 5.25f, 1.35f, p[0]).box(-3.75f, 1.25f, 3.4f, 7.5f, 1.5f, 1.3f, p[0]).box(-2.25f, 0, 3.4f, 4.5f, 1.25f, 1.25f, p[1]);
        // the snout
        b.box(-1.75f, 0.75f, 4.6f, 3.5f, 1.9f, 1.4f, p[0]).box(-1.25f, 0.9f, 6, 2.5f, 1.5f, 0.9f, p[0]).box(-1.2f, 0.5f, 4.6f, 2.4f, 0.5f, 1.9f, p[1]);
        b.skin(SMOOTH).box(-0.6f, 1.85f, 6.4f, 1.2f, 0.8f, 0.75f, 0x1B1216);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(m.style == gold ? METAL : SMOOTH);
            // tufts of fur at the cheeks
            b.box(s * 4.5f - 0.5f, 3, 2.6f, 1, 2.25f, 1.7f, p[1]).box(s * 4.6f - 0.65f, 2.25f, 3, 1.3f, 1, 1.35f, p[0]);
            float twitch = fract(t * 0.21f + s * 0.2f) > 0.93f ? 9 * wave(t, 4) : 0;
            b.push().move(s * 3, 7.9f, 4.1f).turnZ(-s * twitch);
            b.box(-1.25f, 0, -0.5f, 2.5f, 1, 1, p[0]).box(s * 0.25f - 1, 1, -0.5f, 2, 1, 1, p[0]).box(s * 0.5f - 0.5f, 2, -0.5f, 1, 1.1f, 1, m.style == gold ? p[4] : p[0]);
            b.bright(shines);
            tile(b, s * 0.1f - 0.75f, 0, 0.53f, 1.5f, 1, p[2]);
            tile(b, s * 0.35f - 0.4f, 1, 0.53f, 0.8f, 0.9f, p[2]);
            b.pop().push().size(s, 1, 1);
            b.pixels(FOX_EYE, 0.6f, 3.1f, 4.78f, 0.5f, 0, p[2], 0x18101A, p[3]);
            b.pixels(FOX_CHEEK, 2, 1.35f, 4.73f, 0.35f, 0, p[2]);
            b.pop().bright(false);
        }
        b.bright(shines).pixels(FOX_MARK, -1.25f, 5.1f, 4.78f, 0.5f, 0, p[2]).bright(false);
        strap(b, 4.25f, 0.5f, 2.6f, m.style == black ? 0xC01A2C : p[2]);
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 4.9f, 4.4f, 2).turnX(16 * wave(t + s * 0.2f, 0.7f) * (0.35f + m.speed) - m.swayZ * 22).turnZ(s * 4 + m.swayX * 14);
            b.box(-0.15f, -2.2f, -0.15f, 0.3f, 2.2f, 0.3f, p[2]).skin(METAL).box(-0.6f, -3.2f, -0.6f, 1.2f, 1.1f, 1.2f, p[4]);
            b.skin(SMOOTH).box(-0.35f, -5, -0.35f, 0.7f, 1.8f, 0.7f, p[2]).pop();
        }
        if (m.style == pink) {
            b.push().move(-3.4f, 7.6f, 4.9f).turnZ(10).pixels(BLOSSOM, -1.25f, -1.25f, 0, 0.5f, 0.2f, 0xFF8AB8, 0xFFE27A).pop();
            Props.petals(b, t, 3, 5.5f, 9, 9, 40);
        }
        if (m.style == frost) Props.snow(b, t, 4, 5.5f, 9, 9, 0xFFFFFF, 40);
        if (m.style == black) for (int s = -1; s <= 1; s += 2) {
            // two small fires follow the black fox
            float x = s * 7.5f + 0.5f * wave(t + s, 0.3f), y = 6.5f + 0.6f * wave(t + s * 0.4f, 0.45f);
            b.bright(true);
            for (int i = 0; i < 3; i++) b.cube(x + 0.25f * Math.round(2 * wave(t * 3 + i, 0.6f)) * i * 0.4f, y + i * 0.75f, 3, 1.1f - i * 0.3f, i == 0 ? 0xF0FFFF : i == 1 ? 0x7CE8FF : 0x2E9BE8);
            b.bright(false);
        }
        b.skin(GRAIN);
    }

    private static final String[] PORTHOLE = {
            ".bbbbb.",
            "bb...bb",
            "b.....a",
            "b.....a",
            "a.....a",
            "aa...aa",
            ".aaaaa."}, PANE = {
            "..aaa..",
            ".aaaaa.",
            ".aaaaa.",
            ".bbbbb.",
            "..bbb.."};
    /** Leather with its dark side and its seams, metal with its light edge, glass. */
    private static final int[] PLAGUE_LEATHER = {0x7A5434, 0x4E331F, 0xD8BE92, 0xC8923A, 0xFFDC90, 0x7FE8FF}, PLAGUE_WHITE = {0xF0E9DA, 0xBFB29C, 0x3A3036, 0x3A3640, 0x6E687A, 0xFF4A4A}, PLAGUE_BLACK = {0x2E2B34, 0x1A181E, 0x6A6474, 0x9AA0B0, 0xDCE2EE, 0xB66CFF},
            PLAGUE_BRASS = {0xC48A34, 0x8A5A1E, 0x5C3A14, 0x9A5A34, 0xE8A878, 0x9CFF6A};

    /** The doctor with the long beak. The black one is half a raven, the brass one runs on steam. */
    static void plague(Brush b, float t, Motion m) {
        int c = m.color, black = 2, brass = 3;
        int[] p = m.palette(PLAGUE_LEATHER, PLAGUE_WHITE, PLAGUE_BLACK, PLAGUE_BRASS, new int[]{0x3A3E48, 0x23262E, mix(c, 0xFFFFFF, 0.2f), mix(c, 0, 0.25f), mix(c, 0xFFFFFF, 0.45f), c});
        b.skin(m.style == brass ? METAL : GRAIN);
        b.box(-4.5f, -0.25f, 3.4f, 9, 8, 1.3f, p[0]).box(-4.6f, 7.25f, 1.5f, 9.2f, 0.75f, 3.35f, p[1]).box(-4.6f, -0.5f, 1.5f, 9.2f, 0.75f, 3.35f, p[1]);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 3.5f : -4.45f, 0.25f, 1.6f, 0.95f, 7, 1.8f, p[0]);
        // the beak gets smaller and bends down
        for (int i = 0; i < BEAK.length; i++) {
            float[] k = BEAK[i];
            b.box(-k[0], k[1], k[3], k[0] * 2, k[2], k[4], i == 5 ? p[1] : mix(p[0], p[1], i * 0.18f));
        }
        b.skin(METAL).box(-1.85f, 0.35f, 7, 3.7f, 2.9f, 0.5f, p[3]);
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(SMOOTH).pixels(PORTHOLE, s * 2.25f - 1.75f, 3.5f, 4.5f, 0.5f, 0.9f, p[3], p[4]);
            float shine = 0.5f + 0.5f * wave(t, 0.4f);
            b.bright(true).pixels(PANE, s * 2.25f - 1.75f, 4, 5.1f, 0.5f, 0, mix(p[5], 0xFFFFFF, 0.3f + 0.4f * shine), mix(p[5], 0xFFFFFF, 0.1f + 0.2f * shine)).bright(false);
            halo(b, s * 2.25f, 5.25f, 5.5f, 4.5f, p[5], 0.3f);
            if (b.rough) continue;
            // holes to breathe at the sides of the beak
            b.push().turnY(s * 90);
            for (int i = 0; i < 3; i++) tile(b, s > 0 ? -5.6f - i * 0.45f : 5.35f + i * 0.45f, 1.5f, 2.28f, 0.25f, 1, p[1]);
            b.pop();
            if (m.style == black) for (int i = 0; i < 3; i++) b.push().move(s * 4.3f, 7 - i * 2.1f, 2.6f).turnZ(-s * (38 + i * 16 + 3 * wave(t + i * 0.2f, 0.6f))).box(-0.6f, 0, -0.3f, 1.2f, 2.6f - i * 0.4f, 0.4f, i % 2 == 0 ? p[1] : p[0]).pop();
        }
        if (!b.rough) for (int i = 0; i < 4; i++) tile(b, -0.5f, 4 + i, 4.73f, 1, 0.3f, p[2]);
        strap(b, 4.5f, 1.25f, 1.6f, p[1]);
        if (m.style == brass && !b.rough) steam(b, t, 0, 0.8f, 11.8f, 0xF4F4F4);
        b.skin(GRAIN);
    }

    /** The pieces of the beak: half of the width, lower edge, height, where it starts and how long it is. */
    private static final float[][] BEAK = {{2.25f, 0.5f, 3.2f, 4.6f, 1.4f}, {1.75f, 0.45f, 2.7f, 6, 1.5f}, {1.4f, 0.2f, 2.3f, 7.5f, 1.25f}, {1.05f, -0.25f, 1.9f, 8.75f, 1.1f}, {0.75f, -0.85f, 1.6f, 9.85f, 0.9f}, {0.4f, -1.5f, 1.2f, 10.75f, 0.7f}};

    /** Two small clouds that leave a mask and get bigger, one after the other. */
    static void steam(Brush b, float t, float x, float y, float z, int color) {
        b.bright(true);
        for (int i = 0; i < 2; i++) {
            float q = fract(t * 0.4f + i / 2f), size = 1 + 2.5f * q, old = b.fade(0.55f * hill(Math.min(1, q + 0.2f)));
            b.push().move(x * (1 + 0.35f * q), y + 1.5f * q * q, z + 2.5f * q).pic(CLOUD, size * 1.4f, size, color).pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    private static final String[] GOGGLE = {
            ".bbbbbb.",
            "b......a",
            "b......a",
            "b......a",
            "a......a",
            "a......a",
            ".aaaaaa."}, SHIELD = {
            ".aaaaaa.",
            ".aaaaaa.",
            ".bbbbbb.",
            ".bbbbbb.",
            ".cccccc."};
    /** Rubber with its light and dark side, metal with its light edge, glass, the ring around the cans. */
    private static final int[] GAS_GREEN = {0x343A40, 0x4C545C, 0x22262A, 0x7E8896, 0xB4BDCA, 0x5CF070, 0xF0C030}, GAS_BLACK = {0x24262C, 0x3C404A, 0x15171B, 0x4A505C, 0x7A8292, 0xFF3030, 0xC02020}, GAS_TOXIC = {0x3A4A2C, 0x56703C, 0x26321C, 0x6E7A60, 0xA4B48E, 0xB8FF2E, 0xB8FF2E},
            GAS_ORANGE = {0xE87820, 0xFFA850, 0xA85010, 0x3A3E46, 0x6A707C, 0x9ADCFF, 0x1C1E22}, GAS_ARMY = {0x6A7046, 0x8A9060, 0x484C2E, 0x4A4C42, 0x7C7E70, 0xFFC04A, 0x9A8A5A};

    /** A gas mask that breathes. The black one has a hose, in the cans of the toxic one something bubbles. */
    static void gas(Brush b, float t, Motion m) {
        int c = m.color, black = 1, toxic = 2, orange = 3;
        int[] p = m.palette(GAS_GREEN, GAS_BLACK, GAS_TOXIC, GAS_ORANGE, GAS_ARMY, new int[]{0x2A2D34, 0x444954, 0x191B20, mix(c, 0, 0.35f), mix(c, 0xFFFFFF, 0.25f), c, 0xE4E8F0});
        b.skin(SMOOTH);
        b.box(-4.5f, 0.25f, 3.4f, 9, 7.5f, 1.3f, p[0]).box(-3.75f, -0.5f, 3.4f, 7.5f, 0.75f, 1.25f, p[2]).box(-0.75f, 4.5f, 4.6f, 1.5f, 3.4f, 0.4f, p[1]);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 3.5f : -4.4f, 0.75f, 1.75f, 0.9f, 6.5f, 1.65f, p[2]);
        // the part in front of the mouth
        b.box(-1.75f, -0.1f, 4.6f, 3.5f, 3, 1.1f, p[1]).skin(METAL).box(-1.4f, 0.2f, 5.7f, 2.8f, 2.4f, 0.6f, p[3]);
        b.skin(SMOOTH);
        for (int i = 0; i < 3; i++) tile(b, -1, 0.6f + i * 0.6f, 6.33f, 2, 0.3f, p[2]);
        for (int s = -1; s <= 1; s += 2) {
            b.pixels(GOGGLE, s * 2.35f - 2, 3.25f, 4.5f, 0.5f, 0.9f, p[3], p[4]);
            b.bright(true).pixels(SHIELD, s * 2.35f - 2, 3.75f, 5.05f, 0.5f, 0, mix(p[5], 0xFFFFFF, 0.35f), p[5], mix(p[5], 0, 0.3f)).bright(false);
            halo(b, s * 2.35f, 5, 5.5f, 4.5f, p[5], 0.22f);
            if (m.style == black) continue;
            // the cans
            b.push().move(s * 3.5f, 0.75f, 4.6f).turnY(s * 24).turnX(8);
            b.skin(METAL).box(-1.25f, -1.25f, -0.4f, 2.5f, 2.5f, 2.6f, p[3]).skin(SMOOTH).box(-1.4f, -1.4f, 0.5f, 2.8f, 2.8f, 0.6f, p[6]).box(-1, -1, 2.2f, 2, 2, 0.35f, p[4]);
            if (m.style == toxic) {
                b.bright(true);
                for (int i = 0; i < 3; i++) tile(b, -0.75f + i * 0.5f, -0.75f, 2.58f, 0.5f, 0.5f + 0.25f * Math.round(2 + 1.6f * wave(t + i * 0.3f + s, 0.5f)), i % 2 == 0 ? 0xB8FF2E : 0x7ADB1A);
                b.bright(false);
            } else for (int i = 0; i < 4; i++) tile(b, i % 2 * 0.8f - 0.65f, i / 2 * 0.8f - 0.65f, 2.58f, 0.5f, 0.5f, p[2]);
            b.pop();
        }
        if (m.style == orange) for (int i = 0; i < 5; i++) b.push().move(-3.6f + i * 1.8f, 7.1f, 4.73f).turnZ(-30).pixels(TILE, -0.35f, -0.45f, 0, 0.8f, 0, p[2]).pop();
        if (m.style == black) {
            // a hose with ribs goes around the side to a small pump
            b.box(1.6f, 0.1f, 4.75f, 4, 1.4f, 1.4f, p[2]).box(4.2f, 0.1f, -0.5f, 1.4f, 1.4f, 5.3f, p[2]).box(4, -0.6f, -3.5f, 1.9f, 3.1f, 3.1f, p[1]);
            for (int i = 0; i < 2; i++) b.box(2.4f + i, 0, 4.65f, 0.5f, 1.6f, 1.6f, p[1]);
            for (int i = 0; i < 5; i++) b.box(4.1f, 0, 0.1f + i, 1.6f, 1.6f, 0.5f, p[1]);
            b.push().turnY(90).bright(true);
            tile(b, 1.6f, 1.4f, 5.92f, 0.6f, 0.6f, fract(t * 0.6f) < 0.5f ? 0xFF3030 : 0x5A1010);
            b.bright(false).pop();
        }
        strap(b, 5.25f, 1, 1.75f, p[2]);
        if (b.rough) return;
        strap(b, 1.25f, 1, 1.75f, p[2]);
        for (int s = -1; s <= 1; s += 2) steam(b, t + s * 0.2f, s * 4.6f, 0.2f, 7, m.style == toxic ? 0xC8FF7A : 0xE8F4F0);
        b.skin(GRAIN);
    }

    private static final String[] SUGAR_EYES = {
            "..a.b.a..",
            ".b.....b.",
            "a.......a",
            "b.......b",
            "a.......a",
            ".b.a.b.a."}, SUGAR_BROW = {
            "......c.......c......",
            "...c...aa.d.aa...c...",
            "..ccc..aaadaaa..ccc..",
            "...c..bbddddddbb..c..",
            "......bb.aadaa.bb....",
            ".a.....aaa.aaa.....a."}, NOSE = {
            ".a.",
            "aaa",
            "a.a"}, HEART_NOSE = {
            "a.a",
            "aaa",
            ".a."};
    /** Bone with its light and dark side, the holes, what glows in them. */
    private static final int[] SKULL_BONE = {0xEDE6D3, 0xFFFBEE, 0xBDB39A, 0x16131A, 0xFFFFFF}, SKULL_PALE = {0xD2D2CE, 0xF0F0EC, 0x9A9A98, 0x141416, 0xE8F4FF}, SKULL_WITHER = {0x34343A, 0x4C4C54, 0x1C1C20, 0x050506, 0x9CE8FF}, SKULL_GOLD = {0xEEB136, 0xFFE28C, 0xA8701A, 0x2E1404, 0xFF3048},
            SKULL_SUGAR = {0xFFFBF4, 0xFFFFFF, 0xD8CCC8, 0x1A1420, 0xFFD23C}, SKULL_CRYSTAL = {0xD48AE4F4, 0xE0E4FFFF, 0xD44EA8D8, 0xE0103A58, 0xFFFFFF};

    /** The lower half of a skull, or a whole one. Its teeth chatter now and then. */
    static void skull(Brush b, float t, Motion m) {
        int wither = 2, sugar = 4, crystal = 5, neon = 6, c = m.color;
        boolean whole = m.style > 0 && m.style < neon;
        int[] p = m.palette(SKULL_BONE, SKULL_PALE, SKULL_WITHER, SKULL_GOLD, SKULL_SUGAR, SKULL_CRYSTAL, new int[]{0x1C1E24, 0x343842, 0x101216, 0x07080A, c});
        Pic skin = m.style == crystal ? GEM : m.style == 3 ? METAL : m.style == neon ? SMOOTH : GRAIN;
        b.skin(skin);
        // upper jaw, cheekbones and nose
        b.box(-4.1f, 1.5f, 3.4f, 8.2f, 1.25f, 1.3f, p[0]).box(-1, 2.5f, 3.4f, 2, whole ? 2.5f : 1.25f, 1.4f, p[0]);
        for (int s = -1; s <= 1; s += 2) b.box(s * 3.2f - 1.35f, 2.2f, 3.4f, 2.7f, 0.9f, 1.75f, p[1]).box(s > 0 ? 3.6f : -4.5f, 0.25f, 1.6f, 0.9f, 2.75f, 1.8f, p[2]);
        if (whole) {
            b.box(-4.5f, 4.75f, 3.4f, 9, 3.1f, 1.3f, p[0]).box(-4, 7.85f, 3.2f, 8, 0.4f, 1.25f, p[1]).box(-3.9f, 2.75f, 3.4f, 7.8f, 2.1f, 0.75f, p[3]);
            for (int s = -1; s <= 1; s += 2) {
                b.box(s > 0 ? 3.7f : -4.5f, 3, 3.4f, 0.8f, 1.8f, 1.28f, p[0]).box(s > 0 ? 3.55f : -4.4f, 3, 1.5f, 0.85f, 4.5f, 1.9f, p[2]);
                b.box(s * 2.4f - 1.4f, 4.6f, 4.4f, 2.8f, 0.6f, 0.65f, p[1]);
                // a light in every hole that looks around
                if (!blinks(t, 21)) b.bright(true).skin(SMOOTH).cube(s * 2.35f + 0.25f * Math.round(2 * wave(t, 0.15f)), 3.75f, 4.2f, 0.9f, 0.9f, 0.2f, p[4]).bright(false).skin(skin);
            }
        }
        b.skin(SMOOTH);
        int teeth = m.style == neon ? c : p[1];
        b.bright(m.style == neon);
        b.pixels(m.style == sugar ? HEART_NOSE : NOSE, -0.6f, 2.6f, 4.83f, 0.4f, 0, m.style == sugar ? 0xFF4F8E : m.style == neon ? c : p[3]);
        b.box(-3.9f, 0.65f, 3.5f, 7.8f, 0.95f, 1.15f, p[3]);
        for (int i = 0; i < 6; i++) b.box(-3.65f + i * 1.25f, 1, 4.3f, 1.05f, 0.65f, 0.55f, teeth);
        // the jaw hangs on its joints
        float open = fract(t * 0.13f) > 0.8f ? 0.45f * Math.abs(wave(t, 3.4f)) : 0;
        b.push().move(0, -open, 0);
        for (int i = 0; i < 5; i++) b.box(-3 + i * 1.25f, 0.45f, 4.3f, 1, 0.5f, 0.5f, teeth);
        b.bright(false);
        b.skin(skin).box(-3.9f, -0.6f, 3.4f, 7.8f, 1.25f, 1.25f, p[0]).box(-2, -0.85f, 3.6f, 4, 0.75f, 1.35f, p[1]).pop();
        b.skin(SMOOTH);
        if (m.style == neon) {
            // glowing lines on the black bone
            b.bright(true);
            for (int s = -1; s <= 1; s += 2) {
                tile(b, s * 3.2f - 1.1f, 2.85f, 5.18f, 2.2f, 0.2f, c);
                tile(b, s * 2.9f - 0.8f, -0.3f - open, 4.68f, 1.6f, 0.2f, c);
            }
            b.bright(false);
        }
        if (m.style == sugar) {
            for (int s = -1; s <= 1; s += 2) b.push().size(s, 1, 1).pixels(SUGAR_EYES, 0.85f, 2.35f, 5.17f, 0.33f, 0, 0xFF4F8E, 0x28C8C8).pop();
            b.pixels(SUGAR_BROW, -3.675f, 5.45f, 4.73f, 0.35f, 0, 0xFF4F8E, 0x3FBF52, 0x28C8C8, 0xFFB52A);
            for (int i = 0; i < 3; i++) tile(b, i - 1.175f, -0.45f - open, 4.98f, 0.35f, 0.35f, i == 1 ? 0xFF4F8E : 0x28C8C8);
        }
        if (m.style == wither && !b.rough) smoke(b, t);
        if (m.style == crystal) for (int i = 0; i < 3; i++) Props.glint(b, -3 + i * 3.2f, 6.8f - i * 2, 5.2f, 2.6f, t, i + 70, 0xFFFFFF);
        strap(b, whole ? 5 : 1.5f, 0.75f, 1.6f, m.style == neon ? 0x15171C : 0x3A3038);
        b.skin(GRAIN);
    }

    /** Dark pixels that rise from a face and fall apart. */
    private static void smoke(Brush b, float t) {
        for (int i = 0; i < 5; i++) {
            float q = fract(t * 0.45f + rnd(i + 30)), old = b.fade(1 - q * q);
            b.cube(rnd(i + 31, -4, 4) + 0.6f * wave(t + i, 0.4f), 2 + 7.5f * q, 5.4f, 0.75f - 0.4f * q, i % 2 == 0 ? 0x15151A : 0x2C2C34);
            b.unfade(old);
        }
    }

    /** What is stamped into the plate of a headband: 7 x 5 pixels. */
    private static final String[][] EMBLEMS = {{
            ".a...a.",
            "aaaaaaa",
            "a.....a",
            "aaaaaaa",
            ".aaaaa."}, {
            "...a...",
            "..aaa..",
            "aaaaaaa",
            "..aaa..",
            "...a..."}, {
            "...a...",
            ".a.aa..",
            ".aaaaa.",
            "aaa.aaa",
            ".aa.aa."}, {
            "..aaa..",
            ".a...a.",
            "a..aa.a",
            "a.a....",
            ".a..aaa"}, {
            "a..a..a",
            ".a.a.a.",
            "..aaa..",
            ".a.a.a.",
            "a..a..a"}, {
            "....aaa",
            "..aaaaa",
            ".aaa.aa",
            ".aa.aa.",
            "a..aa.."}, {
            "..aaa..",
            ".aa....",
            ".aa....",
            ".aaa..a",
            "..aaaa."}};

    /** Cloth over mouth and nose, and a headband with a plate and two long ends that fly in the wind. */
    static void ninja(Brush b, float t, Motion m) {
        int shadow = 6, c = m.color;
        int cloth = m.pick(0x2A2C36, 0x24252C, 0x7E1420, 0x1E3A78, 0xEEF0F4, 0x2E5A34, 0x1C1626), band = m.pick(c, 0x3E414C, 0xF0BE4A, 0x4AA8F5, 0xC8CED8, 0x8FD05A, 0x5A2C9C);
        int fold = mix(cloth, 0xFFFFFF, m.style == 4 ? 0.6f : 0.14f), low = mix(cloth, 0, 0.3f), end = mix(band, 0, 0.35f);
        b.skin(FUR);
        b.ring(0, 2.75f, 3.6f, 0.85f, cloth).ring(-0.5f, 0.75f, 3.6f, 1.05f, low);
        // folds over the nose
        b.box(-4.2f, 0.9f, 4.2f, 8.4f, 1.1f, 0.55f, fold).box(-2.5f, 1.9f, 4.2f, 5, 0.95f, 0.65f, cloth).box(-1, 2.2f, 4.4f, 2, 0.9f, 0.85f, fold);
        if (m.style == shadow) {
            // this one hides the whole head, only the eyes glow
            b.box(-4.45f, 6.6f, -4.45f, 8.9f, 1.75f, 8.9f, cloth).box(-4.3f, 2.6f, -4.3f, 8.6f, 2.75f, 8.45f, 0x0C0912);
            b.bright(true).skin(SMOOTH);
            for (int s = -1; s <= 1; s += 2) if (!blinks(t, 33)) {
                tile(b, s * 2 - 1, 3.4f, 4.2f, 2, 0.7f, 0xC88CFF);
                tile(b, s * 2.4f - 0.6f, 4.1f, 4.2f, 1.2f, 0.4f, 0xC88CFF);
            }
            b.bright(false).skin(FUR);
        }
        b.ring(5.25f, 1.5f, 3.6f, 0.95f, band);
        b.skin(METAL).box(-2.4f, 5.15f, 4.3f, 4.8f, 1.7f, 0.6f, 0xC4CCDA).skin(SMOOTH);
        b.pixels(EMBLEMS[m.pick(0, 1, 2, 3, 4, 5, 6)], -0.875f, 5.375f, 4.93f, 0.25f, 0, 0x3A4252);
        if (!b.rough) for (int i = 0; i < 4; i++) tile(b, i % 2 * 3.85f - 2.1f, 5.4f + i / 2 * 0.95f, 4.93f, 0.25f, 0.25f, 0x7A8496);
        // the knot and the two ends
        b.skin(FUR).box(-0.9f, 5.1f, -5.2f, 1.8f, 1.8f, 0.8f, end);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.5f, 6, -5).turnZ(s * 15).turnX(30 + 48 * m.speed + 18 * m.air);
            for (int i = 0; i < (b.rough ? 2 : 4); i++) {
                b.turnX(-7 - 4 * i * (1 - m.speed) + 14 * wave(t - i * 0.2f + s * 0.15f, 0.8f + 0.8f * m.speed)).turnZ(5 * wave(t - i * 0.2f + s * 0.3f, 0.6f) + m.swayX * 8);
                float w = 1.5f - i * 0.15f;
                b.box(-w / 2, b.rough ? -4.5f : -2.25f, -0.15f, w, b.rough ? 4.5f : 2.4f, 0.3f, i % 2 == 0 ? band : mix(band, end, 0.6f)).move(0, b.rough ? -4.4f : -2.2f, 0);
            }
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** The greens of a creeper, a to d from light to dark. The dots are the holes of the eyes and the mouth. */
    private static final String[] CREEPER = {
            "bacbbadb",
            "cbbabcbc",
            "b..cb..a",
            "a..bc..b",
            "cba..bca",
            "bc....bb",
            "ad....cb",
            "cb.ba.ac"};
    /** The parts that stand out around the holes: x, y, width and height. */
    private static final int[][] CREEPER_BLOCKS = {{0, 6, 8, 2}, {0, 4, 1, 2}, {3, 4, 2, 2}, {7, 4, 1, 2}, {0, 3, 3, 1}, {5, 3, 3, 1}, {0, 0, 2, 3}, {6, 0, 2, 3}, {3, 0, 2, 1}};
    private static final int[] CREEPER_GREEN = {0x8FE07A, 0x62C452, 0x47A23C, 0x2F7A2C}, CREEPER_SNOW = {0xF4FAFF, 0xBFE0D2, 0x86BFA4, 0x5E9A84}, CREEPER_AUTUMN = {0xFFC24A, 0xE88A2A, 0xC05A22, 0x86381A}, CREEPER_CHERRY = {0xFFD6E8, 0xFFA9CC, 0xEE7FB0, 0xC4588C},
            CREEPER_GOLD = {0xFFE89A, 0xF5C23E, 0xD0921E, 0x9A6412};

    /** The face everybody is afraid of. Now and then it hisses, flashes white and swells, but it never explodes. */
    static void creeper(Brush b, float t, Motion m) {
        int charged = 1, snowy = 2, autumn = 3, cherry = 4, c = m.color;
        int[] p = m.palette(CREEPER_GREEN, CREEPER_GREEN, CREEPER_SNOW, CREEPER_AUTUMN, CREEPER_CHERRY, CREEPER_GOLD, new int[]{mix(c, 0xFFFFFF, 0.45f), c, mix(c, 0, 0.25f), mix(c, 0, 0.45f)});
        float fuse = part(fract(t / 9), 0.86f, 1), flash = fuse > 0 && fuse < 1 && (int) (fuse * 9) % 2 == 1 ? 0.65f : 0;
        if (fuse > 0) b.move(0, 4, 0).size(1 + 0.07f * hill(fuse)).move(0, -4, 0);
        if (flash > 0) {
            p = p.clone();
            for (int i = 0; i < 4; i++) p[i] = mix(p[i], 0xFFFFFF, flash);
        }
        b.skin(GRAIN).box(-4.25f, -0.25f, 3.4f, 8.5f, 8.5f, 0.7f, 0x0C120C);
        for (int i = 0; i < CREEPER_BLOCKS.length; i++) {
            int[] k = CREEPER_BLOCKS[i];
            // the outer ones reach over the edge
            float x0 = k[0] == 0 ? -4.4f : k[0] - 4, x1 = k[0] + k[2] == 8 ? 4.4f : k[0] + k[2] - 4, y0 = k[1] == 0 ? -0.4f : k[1], y1 = k[1] + k[3] == 8 ? 8.4f : k[1] + k[3];
            b.box(x0, y0, 3.5f, x1 - x0, y1 - y0, 1.25f, p[i % 2 == 0 ? 2 : 1]);
        }
        b.skin(SMOOTH).bright(flash > 0).pixels(CREEPER, -4, 0, 4.77f, 1, 0, p).bright(false);
        for (int s = -1; s <= 1; s += 2) b.skin(GRAIN).box(s > 0 ? 3.5f : -4.35f, 0.25f, 1.75f, 0.85f, 7.5f, 1.75f, p[3]);
        strap(b, 3.5f, 1, 1.75f, 0x2A3A2A);
        if (m.style == charged) {
            // blue light crawls over it like over a creeper hit by lightning
            b.bright(true);
            for (int i = 0; i < (b.rough ? 4 : 12); i++) {
                float q = fract(t * 0.35f + i / 12f), wide = 0.5f + 0.5f * (int) rnd(i, 1, 4), old = b.fade(0.85f * hill(q));
                b.box(-4.5f + 0.5f * (int) (rnd(i + 3) * 14), 0.5f * (int) (q * 17), 4.95f, wide, 0.5f, 0.2f, i % 3 == 0 ? 0xD8F6FF : 0x4AB8FF);
                b.unfade(old);
            }
            halo(b, 0, 4, 5.2f, 14, 0x3AA0FF, 0.35f + 0.1f * wave(t, 1.1f));
            b.bright(false);
        }
        if (b.rough) return;
        if (m.style == snowy) {
            for (int i = 0; i < 4; i++) b.box(-4.5f + i * 2.4f, 7.9f - i % 2 * 0.5f, 3.3f, 1.8f, 0.75f + i % 2 * 0.5f, 1.6f, 0xFFFFFF);
            Props.snow(b, t, 5, 6, 9, 9, 0xFFFFFF, 60);
        }
        if (m.style == cherry) Props.petals(b, t, 5, 6, 9, 9, 60);
        if (m.style == autumn) for (int i = 0; i < 4; i++) {
            float q = fract(t * 0.22f + rnd(i + 80)), old = b.fade(hill(q) * 2.5f);
            b.push().move(rnd(i + 81, -5, 5) + 1.4f * wave(t + i, 0.35f), 9 - 11 * q, 5.6f + rnd(i)).turnZ(50 * wave(t + i, 0.3f)).pic(LEAF, 1.8f, 1.8f, i % 2 == 0 ? 0xFF9A3A : 0xE05A2A).pop();
            b.unfade(old);
        }
    }

    /** The print of a bandana from the nose to the tip: 16 pixels wide. The first four rows lie on the face, two more on every part that hangs down. */
    private static final String[][] PRINTS = {{
            "................",
            "...a..a..a..a...",
            "................",
            "a....a....a....a",
            "bbbbbbbbbbbbbbbb",
            "...a....a....a..",
            "......a...a.....",
            "....a...b...a...",
            "......a...a.....",
            ".......bb.......",
            "................",
            ".......aa......."}, {
            "................",
            "......bbbb......",
            "......b..b......",
            "................",
            "a.aa.aa.aa.aa.aa",
            "a.aa.aa.aa.aa.aa",
            "................",
            ".a.aa.aa.aa.aa..",
            "...aa.aa.aa.a...",
            "................",
            "......aaaa......",
            "................"}, {
            "................",
            ".....b....b.....",
            "................",
            "cc............cc",
            "ccaaaaaaaaaaaacc",
            "...a........a...",
            "....dddddddd....",
            "....dddddddd....",
            ".....dddddd.....",
            "................",
            "................",
            "................"}, {
            "................",
            "................",
            "..bbbbbbbbbbbb..",
            ".baabaabaabaabb.",
            ".b.b..b..b..b.b.",
            ".cccccccccccccc.",
            "..b..b..b..b.b..",
            "..babaabaabaa...",
            "...bbbbbbbbbb...",
            "................",
            "................",
            "................"}, {
            "aa...bbb...aaaa.",
            "aaaa..bbbb..aa..",
            "..aa.....bb....b",
            "b....aaa.....bbb",
            "bbb.aaaaa..a..bb",
            ".bb..aa...aaa...",
            "......bb..aa....",
            "...a..bbb.......",
            "..aaa..b..bb....",
            ".....a...bbb....",
            "......bb..b.....",
            ".......b........"}};

    /** A cloth over mouth and nose, tied at the back. Its lower half hangs down and moves in the wind. */
    static void bandana(Brush b, float t, Motion m) {
        int c = m.color;
        int cloth = m.pick(0xC8242E, 0x24262E, 0x2456B0, 0x1C1D22, 0x4ADE80, 0x5A7C96, 0x5C6B3C, c), dark = mix(cloth, 0, 0.3f), light = mix(cloth, 0xFFFFFF, 0.12f), kind = m.pick(0, 0, 0, 1, 2, 3, 4, 0);
        String[] print = PRINTS[kind];
        int a = m.pick(0xFFFFFF, 0xE4E8F0, 0xFFFFFF, 0xF4EEDC, 0x0E2418, 0xFFFFFF, 0x3E4A28, 0xFFFFFF), e = m.pick(0xFFB0B4, 0x8E96A6, 0xA8CCFF, 0x0A0A0C, 0x0E2418, 0x3A1018, 0x8A9458, mix(c, 0xFFFFFF, 0.6f)), f = kind == 3 ? 0x5A0E1A : 0xFF9DB0, g = 0xD9FFE4;
        b.skin(FUR);
        b.box(-4.45f, 1, 3.4f, 8.9f, 2, 1.25f, cloth).box(-4.5f, 2.9f, 3.4f, 9, 0.35f, 1.35f, light).box(-1.25f, 2, 4.4f, 2.5f, 1.4f, 0.75f, light);
        b.skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            row(b, print[i], -4, 2.5f - i * 0.5f, 4.67f, 8.9f, a, e, f, g);
            // the upper two go over the nose
            if (i < 2) row(b, print[i], -4, 2.5f - i * 0.5f, 5.17f, 2.5f, a, e, f, g);
        }
        // four parts below each other; every one swings a little later than the one above
        b.push().move(0, 1.05f, 4);
        for (int i = 0; i < 4; i++) {
            float w = 8.7f - i * 2.1f, blow = 5 * wave(t - i * 0.16f, 0.55f + 0.5f * m.speed) * (0.5f + m.speed) + m.swayZ * 9 + (i == 0 ? 0 : 4);
            b.turnX(-blow).turnZ(m.swayX * 5);
            b.skin(FUR).box(-w / 2, -1.02f, 0.1f - i * 0.04f, w, 1.1f, 0.5f, i % 2 == 0 ? cloth : mix(cloth, dark, 0.35f)).skin(SMOOTH);
            for (int k = 0; k < 2; k++) row(b, print[4 + i * 2 + k], -4, -0.5f - k * 0.5f, 0.63f - i * 0.04f, w, a, e, f, g);
            b.move(0, -1, 0);
        }
        b.pop();
        b.skin(FUR);
        strap(b, 1.5f, 1.75f, 3.4f, dark);
        if (b.rough) return;
        b.box(-0.9f, 1.4f, -5, 1.8f, 1.9f, 0.9f, cloth);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.6f, 1.8f, -4.8f).turnZ(s * 28).turnX(18 + 50 * m.speed + 10 * wave(t + s * 0.2f, 0.7f));
            b.box(-0.65f, -2.4f, -0.15f, 1.3f, 2.5f, 0.3f, cloth).move(0, -2.3f, 0).turnX(-14 + 12 * wave(t - 0.2f + s * 0.2f, 0.7f)).box(-0.4f, -1.2f, -0.14f, 0.8f, 1.3f, 0.28f, dark).pop();
        }
        b.skin(GRAIN);
    }

    /** One row of a picture of half pixels, cut off where the cloth ends; wide is how wide the cloth is there. */
    private static void row(Brush b, String row, float x, float y, float z, float wide, int... colors) {
        for (int i = 0; i < row.length(); ) {
            char k = row.charAt(i);
            int from = i;
            while (i < row.length() && row.charAt(i) == k) i++;
            float x0 = Math.max(x + from * 0.5f, -wide / 2), x1 = Math.min(x + i * 0.5f, wide / 2);
            if (k != '.' && x1 - x0 > 0.1f) tile(b, x0, y, z, x1 - x0, 0.5f, colors[k - 'a']);
        }
    }

    private static final String[] HOLES = {
            "a.a.a",
            ".....",
            ".a.a.",
            ".....",
            "a.a.a"};
    /** Metal with its light and dark side, bolts and trim. */
    private static final int[] VISOR_IRON = {0xC2C8D2, 0xEEF1F6, 0x8A92A0, 0xE4B040}, VISOR_GOLD = {0xF2BE3C, 0xFFE99A, 0xB87C1C, 0xD8303C}, VISOR_DIAMOND = {0x54DCD4, 0xB4FFF8, 0x2A9C9C, 0xF4FFFF}, VISOR_NETHERITE = {0x4A4448, 0x6E666C, 0x2C282C, 0xE8B63C},
            VISOR_COPPER = {0xD0764C, 0xF4AE88, 0x924628, 0x5CC49A}, VISOR_DARK = {0x22222A, 0x40404C, 0x121216, 0xB01824};

    /** The visor of a knight. Every now and then somebody opens it to see better. */
    static void knightvisor(Brush b, float t, Motion m) {
        int gold = 1, diamond = 2, netherite = 3, copper = 4, dark = 5, c = m.color;
        int[] p = m.palette(VISOR_IRON, VISOR_GOLD, VISOR_DIAMOND, VISOR_NETHERITE, VISOR_COPPER, VISOR_DARK, new int[]{0x3E4450, 0x646C7C, 0x262A34, c});
        // open for a moment every nine seconds, with a clack at the end
        float q = fract(t / 9) * 9, open = back(part(q, 6, 6.45f)) - in(part(q, 7.9f, 8.15f));
        b.skin(METAL);
        b.box(-4.6f, 5.6f, -1, 9.2f, 1.3f, 5.7f, p[2]).box(-4.7f, 5.9f, 3.4f, 9.4f, 0.7f, 1.4f, p[1]);
        b.push().move(0, 5.25f, 0.5f).turnX(-62 * open).move(0, -5.25f, -0.5f);
        b.box(-4.5f, 3, 3.45f, 9, 2.6f, 1.25f, p[0]).box(-4, -0.25f, 3.45f, 8, 3.3f, 1.55f, p[0]).box(-3.25f, -0.75f, 3.45f, 6.5f, 0.6f, 1.45f, p[2]).box(-4.6f, 2.75f, 3.4f, 9.2f, 0.45f, 1.75f, p[1]);
        b.box(-0.5f, -0.6f, 4.8f, 1, 6.1f, 0.65f, p[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(METAL).box(s > 0 ? 3.6f : -4.5f, 0.5f, 0.75f, 0.9f, 5, 2.75f, p[2]);
            b.skin(SMOOTH);
            // the slit to look through, and holes to breathe
            tile(b, s * 2.2f - 1.6f, 3.9f, 4.72f, 3.2f, 0.65f, 0x08080C);
            if (m.style == dark || m.style == netherite) {
                b.bright(true);
                tile(b, s * 2.2f - 0.5f + 0.25f * Math.round(2 * wave(t, 0.16f)), 4, 4.75f, 1, 0.45f, m.style == dark ? 0xFF2A2A : 0xFFB52A);
                b.bright(false);
            }
            b.pixels(HOLES, s * 2.25f - 1.1f, 0.4f, 5.02f, 0.44f, 0, 0x14141A);
        }
        if (m.style == copper) {
            // it has been out in the rain
            tile(b, -4.2f, 0.6f, 5.03f, 0.9f, 1.6f, p[3]);
            tile(b, 2.6f, -0.2f, 5.03f, 1.3f, 0.6f, p[3]);
            tile(b, 2.4f, 4.8f, 4.73f, 1.6f, 0.5f, p[3]);
            tile(b, -3.4f, 3.25f, 4.73f, 0.9f, 0.5f, p[3]);
        }
        b.pop();
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 4.3f : -5.1f, 4.4f, -0.4f, 0.8f, 1.75f, 1.75f, p[3]).box(s > 0 ? 4.6f : -5.35f, 4.85f, 0.05f, 0.75f, 0.85f, 0.85f, p[1]);
        strap(b, 5.6f, 1.3f, -1, p[2]);
        if (m.style == diamond) b.skin(GEM).bright(true).push().move(0, 6.25f, 4.9f).turnZ(45).cube(0, 0, 0, 1.2f, 1.2f, 0.5f, 0xE8FFFF).pop().bright(false);
        if (m.style == gold) b.skin(SMOOTH).box(-0.3f, 5.6f, 4.75f, 0.6f, 1.3f, 0.35f, p[3]).box(-0.75f, 6.05f, 4.74f, 1.5f, 0.5f, 0.34f, p[3]);
        if (!b.rough && m.style != dark) Props.glint(b, 3.6f, 6.6f, 5.2f, 2.4f, t, 90, 0xFFFFFF);
        b.skin(GRAIN);
    }

}
