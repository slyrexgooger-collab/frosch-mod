package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Crowns and wreaths; horns and ears are in {@link Ears}, clouds and planets in {@link Skies}. The head is the box from -4, 0, -4 to 4, 8, 4 and looks to +z. Everything is made
 * for the hair on it, which reaches half a pixel further out: bands start inside of the hair, so there is never a gap.
 * {@link Brush#fit} makes them sit on bare heads and over helmets.
 */
final class Crowns {
    private Crowns() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.hat("diamond", "Diamond crown", 7.5f, Crowns::diamond).style("Diamond", 0x4FE3F2, 0x3B4660).style("Emerald", 0x22C765, 0xFFD75A).style("Ruby", 0xEE1F3D, 0xFFC84A).style("Amethyst", 0xA25BF0, 0xEDEAE0)
                .style("Lapis", 0x2456C8, 0xFFD75A).style("Redstone", 0xFF2A14, 0xDCDCE2).style("Quartz", 0xF3EAE0, 0xFFD8A0).style("Echo", 0x2FE6E0, 0x142A33).style("Prismarine", 0x5FB8A6, 0x9BE0CC).style("Theme", 0x4ADE80, 0x3B4660);
        Wardrobe.hat("fire", "Fire crown", 9, Crowns::fire).style("Fire", 0xFF8A1E, 0xE0340F).style("Magma", 0xFF6A12, 0x3B1712).style("Blaze", 0xFFCB45, 0xD9660F).style("Copper fire", 0x3FCB72, 0xE8916A)
                .style("Dragon breath", 0xC94BE8, 0x2C0C4E).style("Rainbow", 0xFF5A5A, 0x5AA0FF).style("Theme", 0x4ADE80, 0x2B2730);
        Wardrobe.hat("soulfire", "Soul fire crown", 9, Crowns::soulFire).style("Soul fire", 0x25BEDC, 0x1468B0).style("Soul sand", 0x25BEDC, 0x5A4334).style("Wither", 0x4C4958, 0x17161A).style("Frostfire", 0x9AD8FF, 0xFFFFFF)
                .style("Ghost", 0xBFC4F4, 0x8F93A8).style("Warped", 0x1FC7A8, 0x1D5C5A).style("Cherry", 0xFFA3C6, 0xFFF0F4);
        Wardrobe.hat("ice", "Ice crown", 7, Crowns::ice).style("Ice", 0x9BDCFF, 0xDFF6FF).style("Blue ice", 0x4C8CF5, 0x3E78E0).style("Snowy", 0xFFFFFF, 0xCBEBFA).style("Black ice", 0x1A2230, 0x6FE8FF)
                .style("Rose ice", 0xFFA9CB, 0xFFE6F0).style("Aurora", 0x5CF5B0, 0xB06CFF).style("Gold and ice", 0xFFD75A, 0x9BDCFF).style("Theme", 0x4ADE80, 0xDFF6FF);
        Wardrobe.hat("void", "Void crown", 8, Crowns::void_).style("Void", 0xB65CFF, 0x2A1850).style("Eclipse", 0x23242C, 0xFFD9A0).style("Little sun", 0xFFC93A, 0xA85A20).style("The End", 0xF0F3C4, 0x4FD8A0)
                .style("Nebula", 0xFF7AD0, 0x5AA8FF).style("Sculk", 0x2FE6E0, 0x0C2A33).style("Theme", 0x4ADE80, 0x22262E);
        Wardrobe.hat("halo", "Halo", 5, Crowns::halo).style("Angel", 0xFFD54A, 0xFFFBE0).style("Fallen", 0x332A2E, 0xFF7A2B).style("Pixels", 0x3CE8FF, 0xFFFFFF).style("Rainbow", 0xFF5A5A, 0x5AA0FF)
                .style("Crescent", 0xC8D4FF, 0xFFFFFF).style("Sun rays", 0xFFC93A, 0xFFF0B0).style("Cherry", 0xFFA3C6, 0xFFFFFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("horns", "Horns", 12, Ears::horns).style("Demon", 0xD0162F, 0xFF6A2B).style("Imp", 0xF02A3C, 0x7A0E1E).style("Ram", 0xDCC7A0, 0xFFC93A).style("Goat", 0xA39584, 0xEDE6DA)
                .style("Dragon", 0x1F1B27, 0xE07BFF).style("Unicorn", 0xFFF6DC, 0xFFB3D3).style("Frost", 0x62AEEF, 0xF2FCFF).style("Theme", 0x4ADE80, 0x252935);
        Wardrobe.hat("antlers", "Antlers", 10.5f, Ears::antlers).style("Reindeer", 0x8A5A34, 0xFF2338).style("Golden", 0xE8A92E, 0xD8262E).style("Snowy", 0xF2F7FF, 0x6FC8FF).style("Forest", 0x6B5136, 0x6FA03E)
                .style("Moose", 0x7A5638, 0xFFA83A).style("Candy cane", 0xE0243A, 0xFFFFFF).style("Cherry", 0xFFB3D1, 0x5A3430).style("Theme", 0x4ADE80, 0x38302E);
        Wardrobe.hat("cat", "Cat ears", 5, Ears::cat).style("Black cat", 0x2B2734, 0xFF8FB5).style("Ginger", 0xE8913E, 0xC46A24).style("Siamese", 0x4B3830, 0xEFE3CF).style("Calico", 0xE8913E, 0x322C36)
                .style("Lynx", 0xC9A578, 0x2A2220).style("Lucky cat", 0xFBF7F2, 0xD81F34).style("Neon", 0x171A24, 0x3CE8FF).style("Theme", 0x4ADE80, 0x26232E);
        Wardrobe.hat("headphones", "Headphones", 3, Ears::headphones).style("Rainbow", 0x1D1F29, 0x5AA0FF).style("Kitty", 0xFFA6CC, 0xFFFFFF).style("Frog", 0x4ADE80, 0x1F7A3E).style("Retro", 0xC4CAD4, 0xF28A2E)
                .style("Jukebox", 0x8E5A36, 0x17171B).style("Gamer", 0x17191F, 0x39FF6A).style("Theme", 0x4ADE80, 0xEEF1F6);
        Wardrobe.hat("flowers", "Flower crown", 5, Crowns::flowers).style("Meadow", 0xFF6FA8, 0xFFD04A).style("Poppies", 0xE5312B, 0x1E1418).style("Cornflowers", 0x466BEB, 0x7C97F5).style("Sunflowers", 0xFFC61A, 0x5B3413)
                .style("Cherry", 0xFFB3D1, 0xE5679A).style("Tulips", 0xF08A24, 0xF4A6D0).style("Wither roses", 0x1D1A20, 0x5A4F5C).style("Glow berries", 0xFFA42B, 0x3F7A34).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("storm", "Cloud", 11, Skies::storm).style("Storm", 0x6A7186, 0x7FC4FF).style("Snow", 0xF4F8FC, 0xB4C2D6).style("Sunny", 0xFFFFFF, 0xFFD23C).style("Frog rain", 0x93A6BA, 0x4ADE80)
                .style("Candy", 0xFFD3E8, 0xF493C2).style("Lava", 0x6E3430, 0xFF8A1E).style("Ender", 0x4A2F78, 0xD07BFF).style("Theme", 0x4ADE80, 0x363A48);
        Wardrobe.hat("ufo", "UFO", 14.5f, Skies::ufo).style("Frog", 0xC3CCDB, 0x4ADE80).style("Cow thief", 0xD9DEE6, 0x4F3A2B).style("Invader", 0x5B4A8A, 0xFF6CF2).style("Slime", 0x7BC96A, 0xD6FF9D)
                .style("Golden", 0xFFC93A, 0xFFF0B0).style("Ghost ship", 0x3A3442, 0xFF9A2E).style("Theme", 0x4ADE80, 0x343A48);
        Wardrobe.hat("royal", "Royal crown", 11, Crowns::royal).style("King", 0xFFC233, 0x57299B).style("Queen", 0xF2A48C, 0xA81238).style("Emperor", 0xFFC233, 0x1C3FA8).style("Frog king", 0xFFCF45, 0x1F9A50)
                .style("Ice queen", 0xF4FAFF, 0x6CBCE8).style("Dark lord", 0x4A424B, 0xFF2A2A).style("Copper king", 0xD8734A, 0x2E9A84).style("Theme", 0xFFC233, 0x4ADE80);
        Wardrobe.hat("laurel", "Golden laurel", 3, Crowns::laurel).style("Gold", 0xF0B93A, 0xD22B45).style("Silver", 0xBCC6D4, 0x3E63C8).style("Copper", 0xC97A48, 0x49B090).style("Olive", 0x6F8F4A, 0x2C2438)
                .style("Holly", 0x1F6B38, 0xE0202E).style("Autumn", 0xD9641E, 0xF2B22E).style("Cherry", 0xF08FB4, 0xFFFFFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("bunny", "Bunny ears", 11, Ears::bunny).style("White", 0xF4F1EE, 0xFFADC6).style("Brown", 0x9A6E4A, 0xE8B49A).style("Black", 0x2E2A2F, 0xF4F1EE).style("Lop ears", 0xE6D3B8, 0x8FB7E0)
                .style("Killer bunny", 0xF4F1EE, 0xC2182B).style("Chocolate", 0x6B3E22, 0xFFC93A).style("Easter", 0xD6BEFF, 0xFFF0A0).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("rainbow", "Rainbow", 11, Skies::rainbow).style("Rainbow", 0xFF4D5E, 0x4DB4FF).style("Pastel", 0xFFADC4, 0xB2DAFF).style("Night", 0x27347E, 0xFFF3C0).style("Pot of gold", 0xFFC93A, 0x2E323C)
                .style("Frog slide", 0x4ADE80, 0xFF9B3D).style("Nether", 0xA81C16, 0xFFB03A).style("Aurora", 0x3CFFB0, 0xC86CFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.hat("foxears", "Fox ears", 6, Ears::fox).style("Red fox", 0xE8792B, 0x33231F).style("Snow fox", 0xF2F5F9, 0x9AA6B8).style("Fennec", 0xE6C08A, 0xF0B49A).style("Kitsune", 0xFAF7F4, 0xD8262E)
                .style("Night fox", 0x23264A, 0x8C7BFF).style("Theme", 0x4ADE80, 0x2A2730).fresh();
        Wardrobe.hat("axolotl", "Axolotl gills", 3.5f, Ears::axolotl).style("Lucy", 0xFFB3D0, 0xE0518C).style("Wild", 0x7B5B46, 0x8A3F5C).style("Gold", 0xFFCF45, 0xF0862C).style("Cyan", 0xBCE9F2, 0xE8658C)
                .style("Blue", 0x5866DB, 0xEC8A26).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.hat("candles", "Candle crown", 7, Skies::candles).style("Wreath", 0x3F8A46, 0xFBF6EA).style("Colorful", 0xFFC93A, 0x3AB3DA).style("Soul", 0x33323C, 0x25BEDC).style("Honey", 0xFFC24A, 0xD98A24)
                .style("Floating", 0xF6EFDD, 0xFF8A1E).style("Theme", 0x4ADE80, 0xEEF1F6).fresh();
        Wardrobe.hat("planets", "Planets", 9, Skies::planets).style("Solar system", 0xFFC93A, 0x2F7BE0).style("Three worlds", 0x62B53C, 0x7E2C2C).style("Black hole", 0x050109, 0xFF9A3C).style("Moon phases", 0xDDE2EC, 0x3A4054)
                .style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.hat("sculk", "Sculk crown", 7, Ears::sculk).style("Sculk", 0x0B2029, 0x35F0E6).style("Warden", 0x10333F, 0x1B6672).style("Calibrated", 0xA25BF0, 0x0B2029).style("Shrieker", 0xF0EAC8, 0x35F0E6)
                .style("Theme", 0x4ADE80, 0x0B2029).fresh();
    }

    // ---------- parts of crowns ----------

    /** Stands in a palette for the theme color of the wearer. */
    static final int THEME = -1;

    static int own(Motion m, int color) {
        return color == THEME ? m.color : color;
    }

    /** A cut stone in its setting that looks to +z, with its middle at x, y: two steps, a light upper edge and a spot of light. */
    private static void stone(Brush b, float x, float y, float z, float w, float h, int color, int setting) {
        b.skin(METAL).cube(x, y, z, w + 0.7f, h + 0.7f, 0.5f, setting);
        b.skin(SMOOTH).bright(true).cube(x, y, z + 0.3f, w, h, 0.5f, shade(color, 0.8f));
        if (!b.rough) {
            b.cube(x, y, z + 0.5f, w * 0.6f, h * 0.6f, 0.5f, color);
            Props.patch(b, x - w * 0.5f, y + h * 0.3f, z + 0.57f, w, h * 0.2f, mix(color, 0xFFFFFF, 0.45f));
            Props.patch(b, x - w * 0.3f, y + h * 0.02f, z + 0.77f, w * 0.26f, h * 0.26f, 0xFFFFFF);
        }
        b.bright(false).skin(METAL);
    }

    /** A brilliant that stands on its point, w wide and nearly as high: two square ones through each other make eight corners. */
    static void brilliant(Brush b, float w, int color) {
        b.skin(SMOOTH).bright(true);
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? w : w * 0.88f;
            b.taper(0, 0, 0, 0.02f, 0.02f, w * 0.58f, s, s, shade(color, i == 0 ? 0.72f : 0.86f));
            b.taper(0, w * 0.58f, 0, s, s, w * (i == 0 ? 0.24f : 0.23f), s * 0.66f, s * 0.66f, mix(color, 0xFFFFFF, i == 0 ? 0.3f : 0.6f));
            b.turnY(45);
        }
        b.turnY(-90).bright(false);
    }

    /** A stone with six corners, like an emerald, that stands on 0. */
    private static void prism(Brush b, float w, float h, int color) {
        b.skin(GEM).bright(true);
        b.taper(0, 0, 0, w * 0.4f, w * 0.4f, h * 0.24f, w, w, shade(color, 0.68f));
        b.on(0, h * 0.24f, 0, w, h * 0.52f, w, color);
        b.taper(0, h * 0.76f, 0, w, w, h * 0.24f, w * 0.4f, w * 0.4f, mix(color, 0xFFFFFF, 0.5f));
        b.bright(false);
    }

    // ---------- crowns ----------

    /** Gold, light gold, velvet, first and second gem, fur, spots in the fur. */
    private static final int[][] ROYAL = {
            {0xFFC233, 0xFFE27A, 0x57299B, 0xFF3B6B, 0x2FE0A0, 0xFFFFFF, 0x17151C},
            {0xF2A48C, 0xFFD2BE, 0xA81238, 0xFF5C8A, 0x9BF2FF, 0xFFF4F6, 0xD98A9C},
            {0xFFC233, 0xFFE27A, 0x1C3FA8, 0xFFFFFF, 0x54A8FF, 0xF4F7FF, 0x1C2A5E},
            {0xFFCF45, 0xFFE98A, 0x1F9A50, 0x3DF08A, 0xFFE04A, 0xF2FFF4, 0x1F7A3E},
            {0xC9D8E8, 0xF4FAFF, 0x6CBCE8, 0xBDF4FF, 0x5AA9FF, 0xFFFFFF, 0x9CCBE8},
            {0x4A424B, 0x7A6E78, 0x3A0D14, 0xFF2A2A, 0xFF7A1E, 0x29252C, 0x8E1B22},
            {0xD8734A, 0xF2A27A, 0x2E9A84, 0x5CE0C4, 0xFFC46B, 0xFFF3E4, 0x7A4A2C},
            {0xFFC233, 0xFFE27A, THEME, THEME, 0xFFFFFF, 0xFFFFFF, 0x17151C}};

    private static final String[] HEART_PIXELS = {
            ".aa.aa.",
            "abaaaaa",
            "aaaaaac",
            ".aaaac.",
            "..aac..",
            "...c..."}, STAR_PIXELS = {
            "...a...",
            "...a...",
            "aaabaaa",
            ".abbba.",
            "..aba..",
            ".aa.aa.",
            ".a...a."};

    /** A square crown in layers: fur, gold with stones, a velvet cap in steps, and arches that carry something else in every style. */
    static void royal(Brush b, float t, Motion m) {
        int[] k = m.palette(ROYAL);
        int gold = k[0], light = k[1], dark = shade(gold, 0.72f), velvet = own(m, k[2]);
        // the fur is a little thicker in the middle of every side, so its corners look soft
        b.skin(FUR).on(0, 6.05f, 0, 10.6f, 1.75f, 10.6f, k[5]);
        b.on(0, 6.3f, 0, 11.3f, 1.2f, 9.2f, k[5]).on(0, 6.32f, 0, 9.2f, 1.16f, 11.3f, k[5]);
        b.skin(METAL).on(0, 7.7f, 0, 10, 1.9f, 10, gold);
        b.on(0, 7.6f, 0, 10.5f, 0.5f, 10.5f, light).on(0, 9.2f, 0, 10.5f, 0.55f, 10.5f, light);
        b.skin(FUR).on(0, 9.6f, 0, 9, 1.7f, 9, shade(velvet, 0.85f)).on(0, 11.2f, 0, 7.6f, 1.2f, 7.6f, velvet).on(0, 12.3f, 0, 5, 0.9f, 5, mix(velvet, 0xFFFFFF, 0.14f));
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            if (!b.rough) for (int s = -2; s <= 2; s++) Props.patch(b, s * 2.1f - 0.2f, s % 2 == 0 ? 6.55f : 6.85f, 5.68f, 0.4f, 0.6f, k[6]);
            stone(b, 0, 8.6f, 5.1f, 1.6f, 1.4f, own(m, i % 2 == 0 ? k[3] : k[4]), dark);
            b.skin(SMOOTH);
            if (!b.rough) for (int s = -1; s <= 1; s += 2) b.cube(s * 2.7f, 8.6f, 5.1f, 0.7f, 0.7f, 0.4f, 0xFFF8F0);
            // half an arch: it bows out, then goes in steps to the middle
            b.skin(METAL).on(0, 9.6f, 4.9f, 1.3f, 2.6f, 0.9f, gold).on(0, 12, 4.25f, 1.32f, 1.4f, 1.1f, gold).on(0, 13.1f, 2.6f, 1.3f, 1.1f, 2.6f, light);
            if (!b.rough) {
                b.skin(SMOOTH);
                for (int s = 0; s < 3; s++) Props.patch(b, -0.35f, s == 2 ? 12.4f : 10.1f + s * 1.1f, s == 2 ? 4.83f : 5.38f, 0.7f, 0.7f, 0xFFF8F0);
            }
            // a lily on every corner
            b.turnY(45).move(0, 9.7f, 6.4f).skin(METAL);
            b.on(0, 0, 0, 1, 1.7f, 0.7f, light).taper(0, 1.7f, 0, 1, 0.7f, 1.3f, 0, 0, light);
            b.on(0, 0.7f, 0, 2.7f, 0.8f, 0.6f, gold);
            b.pop();
        }
        b.on(0, 12.9f, 0, 1.6f, 1.2f, 1.6f, dark);
        b.push().move(0, 14, 0);
        ornament(b, t, m, k);
        b.pop();
        if (!b.rough) for (int i = 0; i < 3; i++) Props.glint(b, sin(i * 120 + 20) * 5.4f, 9.6f + i * 2.2f, cos(i * 120 + 20) * 5.4f, 3, t, i * 7 + 3, 0xFFFFFF);
        b.skin(GRAIN);
    }

    /** What stands on top of the royal crown, from 0 up to about 4 high. */
    private static void ornament(Brush b, float t, Motion m, int[] k) {
        int gold = k[0], light = k[1];
        switch (Math.floorMod(m.style, ROYAL.length)) {
            case 1 -> b.skin(SMOOTH).move(-1.75f, 0.2f, -0.5f).bright(true).pixels(HEART_PIXELS, 0, 0, 0, 0.5f, 1, 0xFF4F7E, 0xFFD3DE, 0xC41F4E).bright(false);
            case 2 -> b.skin(METAL).move(-1.75f, 0.1f, -0.4f).pixels(STAR_PIXELS, 0, 0, 0, 0.5f, 0.8f, gold, light);
            case 3 -> {
                b.move(0, 0.1f, 0.1f).size(0.42f);
                Props.rider(b, t, 5, 0x4ADE80, 0x8CF7B2, 0xDCFFE6);
            }
            case 4 -> {
                for (int i = 0; i < 3; i++) Props.crystal(b, 0, 0.3f, 0, i == 0 ? 1.3f : 0.9f, i == 0 ? 3.4f : 2.3f, i == 0 ? 0 : 34, i * 180 + 90, 0x9BDCFF, 0xF4FDFF);
            }
            case 5 -> {
                b.skin(METAL).on(0, 0, 0, 2, 0.8f, 2, gold);
                Props.fire(b, 0, 0.8f, 0, 1.3f, 3, t, 3, Props.FIRE);
            }
            case 6 -> {
                // a lightning rod
                b.skin(METAL).on(0, 0, 0, 0.7f, 2.2f, 0.7f, gold).on(0, 2.2f, 0, 1.6f, 1.5f, 1.6f, light);
                Props.glint(b, 0, 3.6f, 0, 4, t, 44, 0xBFE4FF);
            }
            case 7 -> {
                b.move(0, 0.4f + 0.25f * wave(t, 0.4f), 0).turnY(t * 50);
                brilliant(b, 2.8f, m.color);
            }
            default -> {
                b.skin(METAL).on(0, 0, 0, 2, 1.8f, 2, gold).on(0, 0.65f, 0, 2.2f, 0.45f, 2.2f, light);
                b.on(0, 1.8f, 0, 0.6f, 2.3f, 0.6f, light).cube(0, 3.1f, 0, 1.8f, 0.6f, 0.62f, light);
            }
        }
    }

    /** Band, trim, line of light, stones, and what shines inside of them. */
    private static final int[][] STONES = {
            {0x3B4660, 0xC9D6EA, 0x7FF6FF, 0x4FE3F2, 0xE9FFFF},
            {0xB87410, 0xFFD75A, 0x7DFFB0, 0x22C765, 0xD6FFE4},
            {0x34181F, 0xFFC84A, 0xFF7A88, 0xEE1F3D, 0xFFD9DE},
            {0x46434F, 0xEDEAE0, 0xD7A8FF, 0xA25BF0, 0xF3DCFF},
            {0x8A6A1C, 0xFFD75A, 0x7FA9FF, 0x2456C8, 0xFFD75A},
            {0x77777F, 0xDCDCE2, 0xFF5A46, 0xFF2A14, 0xFFE0D0},
            {0xCFC3B6, 0xFFFFFF, 0xFFD8A0, 0xF3EAE0, 0xFFFFFF},
            {0x142A33, 0x3C6470, 0x2FE6E0, 0x1B8C98, 0xB8FFF8},
            {0x2E6F66, 0x9BE0CC, 0xD8FFF4, 0x5FB8A6, 0xE4FFF6},
            {0x3B4660, 0xC9D6EA, THEME, THEME, 0xFFFFFF}};

    /** Stones stand around a square band, and the biggest one floats above the head. Every material grows in its own way. */
    static void diamond(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, STONES.length);
        int[] k = STONES[style];
        int line = own(m, k[2]), stone = own(m, k[3]);
        // prismarine changes its color slowly, like the block
        if (style == 8) stone = mix(stone, 0x6E8FD0, 0.5f + 0.5f * wave(t, 0.12f));
        b.skin(METAL).on(0, 6.2f, 0, 9.9f, 2.1f, 9.9f, k[0]);
        b.on(0, 5.9f, 0, 10.5f, 0.6f, 10.5f, k[1]).on(0, 7.95f, 0, 10.5f, 0.5f, 10.5f, k[1]);
        b.skin(SMOOTH).bright(true).on(0, 7, 0, 10.05f, 0.45f, 10.05f, line).bright(false);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            spike(b, t, style, i * 4, 0, 4.6f, 0, 1.7f, 5, stone, k[4]);
            if (style != 3 && !b.rough) for (int s = -1; s <= 1; s += 2) spike(b, t, style, i * 4 + 2 + s, s * 2.35f, 4.6f, s * 8, 1.1f, 2.9f, stone, k[4]);
            spike(b, t, style, i * 4 + 2, 4.6f, 4.6f, 45, 1.4f, 3.9f, stone, k[4]);
            b.pop();
        }
        float y = 12.6f + 0.5f * wave(t, 0.4f);
        b.push().move(0, y, 0).turnY(t * 50);
        jewel(b, t, style, stone, k[4]);
        b.pop();
        if (!b.rough) {
            b.glow(0, y + 2, 0, 11, line, 0.55f + 0.15f * wave(t, 0.8f));
            for (int i = 0; i < 5; i++) Props.glint(b, sin(i * 72 + 15) * 5.6f, 11 + i % 2 * 1.8f, cos(i * 72 + 15) * 5.6f, 2.8f, t, i + 20, 0xFFFFFF);
        }
        b.skin(GRAIN);
    }

    /** One stone on the band at x, z, turned outwards. n is its place around the head. */
    private static void spike(Brush b, float t, int style, int n, float x, float z, float turn, float w, float h, int stone, int core) {
        if (style == 0 || style > 5) {
            Props.crystal(b, x, 8.3f, z, w, h, 6, turn, stone, core);
            return;
        }
        b.push().move(x, 8.2f, z).turnY(turn).turnX(5);
        switch (style) {
            case 3 -> {
                // a cluster like in a geode
                for (int s = -1; s <= 1; s++) {
                    b.push().turnZ(-s * 27);
                    Props.crystal(b, s * 0.5f, 0, s * 0.1f, s == 0 ? w * 0.75f : w * 0.55f, s == 0 ? h : h * 0.62f, 0, s * 20, s == 0 ? stone : mix(stone, 0xE7C6FF, 0.35f), core);
                    b.pop();
                }
            }
            case 4 -> {
                // rough blue blocks with gold in them
                b.skin(GRAIN).on(0, 0, 0, w * 1.15f, h * 0.55f, w * 1.1f, shade(stone, 0.85f)).push().turnY(20).on(0, h * 0.5f, 0, w * 0.8f, h * 0.38f, w * 0.8f, mix(stone, 0xFFFFFF, 0.14f)).pop();
                Props.patch(b, -w * 0.4f, h * 0.18f, w * 0.57f, w * 0.3f, w * 0.3f, core);
                Props.patch(b, w * 0.1f, h * 0.34f, w * 0.57f, w * 0.24f, w * 0.24f, core);
            }
            case 5 -> {
                // redstone torches: an impulse runs around
                float on = 0.35f + 0.65f * Math.max(0, wave(t * 0.6f - n / 16f, 1));
                b.skin(WOOD).on(0, 0, 0, 0.7f, h * 0.62f, 0.7f, 0x8A6238);
                b.skin(SMOOTH).bright(true).on(0, h * 0.62f, 0, w * 0.68f, w * 0.68f, w * 0.68f, mix(0x5A1208, stone, on));
                b.on(0, h * 0.62f + w * 0.1f, 0, w * 0.72f, w * 0.3f, w * 0.72f, mix(0x7A2010, core, on)).bright(false);
            }
            default -> {
                // cut stones with a flat top
                b.skin(GEM).bright(true).on(0, -0.2f, 0, w, h * 0.72f, w, shade(stone, 0.85f));
                b.taper(0, h * 0.72f - 0.2f, 0, w, w, h * 0.2f, w * 0.45f, w * 0.45f, mix(stone, 0xFFFFFF, 0.4f));
                b.skin(SMOOTH);
                Props.patch(b, -w * 0.32f, h * 0.12f, w * 0.5f + 0.03f, w * 0.2f, h * 0.46f, mix(stone, core, 0.6f));
                b.bright(false);
            }
        }
        b.pop();
    }

    /** The big stone of a crown. It stands on 0, is about 4 high and turns. */
    private static void jewel(Brush b, float t, int style, int stone, int core) {
        switch (style) {
            case 1 -> prism(b, 3, 4.6f, stone);
            case 3 -> {
                for (int i = 0; i < 4; i++) Props.crystal(b, 0, 0.6f, 0, i == 0 ? 1.5f : 1, i == 0 ? 4 : 2.6f, i == 0 ? 0 : 38, i * 120, stone, core);
            }
            case 4 -> {
                b.skin(GRAIN).on(0, 0, 0, 2.6f, 2.4f, 2.6f, stone).push().turnY(35).on(0.3f, 1.4f, 0.2f, 2.1f, 2.1f, 2.1f, mix(stone, 0xFFFFFF, 0.14f)).pop();
                for (int i = 0; i < 4; i++) {
                    b.push().turnY(i * 90);
                    Props.patch(b, -0.9f + i % 2 * 0.7f, 0.5f + i * 0.2f, 1.33f, 0.6f, 0.6f, core);
                    b.pop();
                }
            }
            case 6 -> prism(b, 2, 5, stone);
            case 5, 7, 8 -> {
                // a cube of light in a cube of glass
                b.move(0, 1.8f, 0).turnX(45).turnZ(35.3f).bright(true);
                b.skin(SMOOTH).cube(0, 0, 0, 1.5f, core).skin(GEM).cube(0, 0, 0, 2.8f, alpha(stone, 0.6f)).bright(false);
            }
            default -> brilliant(b, 4.6f, stone);
        }
    }

    /** What burns: the band and its edges, the picture that glows on it, and the flames from the hottest to the coldest color. */
    private record Flame(int band, int trim, String[] picture, int[] fire) {
    }

    private static final String[] CRACKS = {
            "aa...bb....aa...b.",
            ".aabbb.bb.aa..bbb.",
            "..a.....bbbaabb..."}, FACES = {
            ".aa.aa....a..a....",
            ".aa.aa.a..a..a..a.",
            "...a...a....a...a."}, SKULLS = {
            "bb.bb..bb.bb..bb.bb",
            "...................",
            ".bbb....bbb....bbb."}, RIVETS = {
            "b...b...bb...b...b",
            "..a...a....a...a..",
            "b...b...bb...b...b"};

    private static final Flame[] FIRES = {
            new Flame(0x2B2730, 0x4A4452, CRACKS, Props.FIRE),
            new Flame(0x3B1712, 0x5A2417, CRACKS, new int[]{0xFFF0A0, 0xFFB52E, 0xFF6A12, 0xC92A08, 0x5A1408}),
            new Flame(0x9A6412, 0xFFCB45, RIVETS, new int[]{0xFFFFE6, 0xFFE45A, 0xFFB01E, 0xD9660F, 0x5B2A0A}),
            new Flame(0xA9553A, 0xE8916A, RIVETS, new int[]{0xF4FFE8, 0xA9F58E, 0x3FCB72, 0x1A8A5C, 0x0A3E34}),
            new Flame(0x1B1326, 0x3D2C58, CRACKS, new int[]{0xFFF0FF, 0xF7A8FF, 0xC94BE8, 0x7A22B8, 0x2C0C4E}),
            new Flame(0x2B2730, 0x4A4452, RIVETS, null),
            new Flame(0x2B2730, 0x4A4452, CRACKS, null)},
            SOULS = {
            new Flame(0x2B2730, 0x4A4452, CRACKS, Props.SOUL),
            new Flame(0x5A4334, 0x3F2D22, FACES, Props.SOUL),
            new Flame(0x17161A, 0x34323A, SKULLS, new int[]{0xE8E8F0, 0x8E8C9C, 0x4C4958, 0x26242E, 0x0C0B10}),
            new Flame(0xBFE4F5, 0xFFFFFF, CRACKS, new int[]{0xFFFFFF, 0xDDF6FF, 0x9AD8FF, 0x5AA0E8, 0x2C5CA8}),
            new Flame(0x8F93A8, 0xDDE2F2, FACES, new int[]{0xFFFFFF, 0xE6E8FF, 0xBFC4F4, 0x8A8ED0, 0x4C4F8C}),
            new Flame(0x1D5C5A, 0x2F8A80, RIVETS, new int[]{0xE6FFF2, 0x7DF5D2, 0x1FC7A8, 0x0E7C78, 0x0A3A40}),
            new Flame(0xF2C4D2, 0xFFF0F4, RIVETS, new int[]{0xFFFFFF, 0xFFE0EC, 0xFFA3C6, 0xE8609A, 0x8E2E62})};

    /** A tongue of fire: boxes that get thinner and colder, stretch and sway. A hot one shines out of the bottom. */
    private static void tongue(Brush b, float x, float y, float z, float w, float h, float t, int seed, int parts, int hot, int low, int middle, int tip) {
        if (parts > 2) b.on(x, y, z, w * 0.7f, h * 0.2f, w * 1.16f, hot);
        for (int i = 0; i < parts; i++) {
            float k = i / (parts - 1f), s = w * (1 - 0.68f * k), high = h * (1.5f - k) / parts * (0.65f + 0.7f * noise(t * 4.5f + k, seed + i * 9));
            float lean = (noise(t * 2.2f - k, seed) - 0.5f) * w * 2.2f * k, side = (noise(t * 2.2f - k, seed + 90) - 0.5f) * w * 2.2f * k;
            b.on(x + lean, y - 0.05f, z + side, s, high + 0.05f, s, k < 0.4f ? mix(low, middle, k * 1.6f) : mix(middle, tip, k * 1.6f - 0.6f));
            y += high;
        }
    }

    static void fire(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, FIRES.length);
        burning(b, t, m, FIRES[style], style == 5, style == 1, style == 2);
    }

    static void soulFire(Brush b, float t, Motion m) {
        burning(b, t, m, SOULS[Math.floorMod(m.style, SOULS.length)], false, false, false);
    }

    /** A crown of flames. rainbow: every flame has another color; lava drips from the band; rods fly around it like around a blaze. */
    private static void burning(Brush b, float t, Motion m, Flame f, boolean rainbow, boolean lava, boolean rods) {
        int c = m.color;
        int[] hot = f.fire != null ? f.fire : new int[]{mix(c, 0xFFFFFF, 0.85f), mix(c, 0xFFFFFF, 0.4f), c, shade(c, 0.62f), shade(c, 0.24f)};
        b.skin(METAL).on(0, 6.2f, 0, 9.9f, 2.1f, 9.9f, f.band);
        b.on(0, 5.85f, 0, 10.6f, 0.65f, 10.6f, f.trim).on(0, 7.95f, 0, 10.5f, 0.5f, 10.5f, f.trim);
        b.skin(SMOOTH).bright(true);
        for (int i = 0; i < 4; i++) {
            float p = 0.5f + 0.5f * noise(t * 2.2f, i * 10), q = 0.5f + 0.5f * noise(t * 2.2f, i * 10 + 5);
            int own = rainbow ? hue(t * 0.1f + i / 4f) : hot[1];
            b.push().turnY(i * 90);
            b.pixels(f.picture, -4.5f, 6.48f, 4.98f, 0.5f, 0, mix(hot[4], own, p), mix(hot[4], rainbow ? own : hot[2], q));
            b.pop();
        }
        int n = b.rough ? 8 : 16;
        for (int i = 0; i < n; i++) {
            float a = i * 360f / n, r = 4.4f / Math.max(Math.abs(sin(a)), Math.abs(cos(a)));
            boolean big = b.rough || i % 2 == 0;
            int own = hue(i / (float) n + t * 0.1f);
            float h = (rods ? 0.6f : lava ? 0.75f : 1) * (big ? i % 4 == 0 ? 7.4f : 6.2f : 3.4f);
            tongue(b, sin(a) * r, 8.3f, cos(a) * r, b.rough ? 2.2f : big ? 1.7f : 1.3f, h, t, i * 17 + 1, b.rough || !big ? 2 : 4,
                    hot[0], rainbow ? mix(own, 0xFFFFFF, 0.4f) : hot[1], rainbow ? own : hot[2], rainbow ? shade(own, 0.7f) : hot[3]);
        }
        if (rods) for (int i = 0; i < 8; i++) {
            b.push().turnY(i * 45 + t * 70).skin(GRAIN);
            b.on(0, 5.4f + 0.9f * wave(t + i * 0.25f, 0.5f), 6.9f, 0.8f, 3.4f, 0.8f, i % 2 == 0 ? 0xFFC62E : 0xF0A21C);
            b.pop();
        }
        b.skin(SMOOTH);
        if (lava) for (int i = 0; i < 6; i++) {
            // drops run down from the band
            float p = fract(t * 0.35f + rnd(i + 11)), x = i % 4 == 0 ? 4 - i * 2 : (rnd(i + 21) - 0.5f) * 8, fall = part(p, 0.45f, 1);
            b.push().turnY(i * 90);
            b.on(x, 5.8f - 1.3f * smooth(p * 2.4f) * (1 - fall) - 7 * fall * fall, 5, 0.6f, fall > 0 ? 0.7f : 0.2f + 1.3f * smooth(p * 2.4f), 0.6f, ramp(hot, 0.2f + 0.4f * fall));
            b.pop();
        }
        // sparks fly up
        if (!b.rough && !rods) for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.55f + rnd(i + 50)), a = rnd(i + 70) * 360 + p * 90, r = 4.5f + p * 1.6f;
            float old = b.fade(1 - p);
            b.cube(sin(a) * r, 10 + p * 9, cos(a) * r, 0.5f, rainbow ? hue(i / 5f) : ramp(hot, 0.2f + p * 0.5f));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** Band, edge, ice, and what shines inside of it. */
    private static final int[][] ICE_COLORS = {
            {0xE07FC8F5, 0xDFF6FF, 0x9BDCFF, 0xF4FDFF},
            {0x3E78E0, 0x8FBCFF, 0x4C8CF5, 0xCFE2FF},
            {0xE0B8DCEE, 0xFFFFFF, 0xCBEBFA, 0xFFFFFF},
            {0x141C2A, 0x4FD8F0, 0x2A5E86, 0x9FF4FF},
            {0xE0F59AC0, 0xFFE6F0, 0xFFA9CB, 0xFFF2F7},
            {0x2A3560, 0xBFF7E4, 0x7CF5C0, 0xFFFFFF},
            {0xC98412, 0xFFD75A, 0x9BDCFF, 0xF4FDFF},
            {0xE07FC8F5, 0xDFF6FF, THEME, 0xFFFFFF}};

    /** A tiara of ice: the tallest point is in front, and they get smaller towards the back. */
    static void ice(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, ICE_COLORS.length);
        int[] k = ICE_COLORS[style];
        boolean snowy = style == 2, aurora = style == 5;
        b.skin(style == 6 ? METAL : GEM).on(0, 6.2f, 0, 10, 2.1f, 10, k[0]);
        b.on(0, 5.9f, 0, 10.5f, 0.6f, 10.5f, k[1]).on(0, 7.9f, 0, 10.5f, 0.5f, 10.5f, k[1]);
        for (int i = 0; i < 16; i++) {
            boolean small = i % 2 == 1;
            if (small && b.rough) continue;
            float a = i * 22.5f, r = 4.7f / Math.max(Math.abs(sin(a)), Math.abs(cos(a))), front = 0.5f + 0.5f * cos(a), h = (2.4f + 5.4f * front * front) * (small ? 0.6f : 1);
            int color = aurora ? mix(0x5CF5B0, 0xB06CFF, 0.5f + 0.5f * wave(t * 0.3f + i / 16f, 1)) : own(m, k[2]);
            Props.crystal(b, sin(a) * r, 8.2f, cos(a) * r, small ? 1 : 1.5f, h, small ? 12 : 5, a, color, k[3]);
        }
        if (snowy) {
            b.skin(GRAIN).on(0, 7.95f, 0, 10.9f, 0.75f, 10.9f, 0xFFFFFF);
            for (int i = 0; i < 4; i++) {
                b.push().turnY(i * 90);
                b.on(-3, 7.3f, 5.1f, 2.6f, 1, 0.9f, 0xF2F8FF).on(1.4f, 7.6f, 5.1f, 3.4f, 0.8f, 0.94f, 0xF2F8FF).on(4.2f, 8.4f, 4.4f, 1.8f, 0.9f, 1.8f, 0xFFFFFF);
                b.pop();
            }
        }
        // the flake on the forehead, and icicles under the band
        b.skin(SMOOTH).bright(true).push().move(0, 7.2f, 5.35f).pic(FLAKE, 2.8f, 2.8f, style == 6 ? 0xBFEFFF : 0xFFFFFF).pop().bright(false);
        if (!b.rough) {
            b.skin(GEM);
            for (int i = 0; i < 10; i++) {
                float a = i * 36 + 18, r = 4.95f / Math.max(Math.abs(sin(a)), Math.abs(cos(a))), h = 0.9f + 1.5f * rnd(i + 4);
                // short ones in front of the eyes
                if (cos(a) > 0.6f) h *= 0.5f;
                b.taper(sin(a) * r, 5.95f - h, cos(a) * r, 0.02f, 0.02f, h, 0.7f, 0.7f, style == 6 ? 0xC8EEFF : k[1]);
            }
        }
        Props.snow(b, t, snowy ? 14 : 8, 6.8f, 13, 14, 0xFFFFFF, 3);
        if (aurora) {
            // curtains of light
            b.light(true).push().turnY(45);
            b.tube(4, 8.4f, 6.6f, alpha(0x4CF5B0, 0.4f), 16, 7.6f, 0x01000000 | 0x9A5CFF);
            b.pop().light(false);
        }
        b.skin(GRAIN);
    }

    /** Splinters, their points, the light on them, the glow, and the dust. */
    private static final int[][] VOID = {
            {0x2A1850, 0x45288A, 0xB65CFF, 0x8A3BFF, 0xFFC9FF},
            {0x23242C, 0x434654, 0xFFD9A0, 0xFFA040, 0xFFFFFF},
            {0x6B3214, 0xA85A20, 0xFFC93A, 0xFF8A1E, 0xFFF3C0},
            {0xCFD49A, 0xF0F3C4, 0xB06CFF, 0x4FD8A0, 0xD8FFE8},
            {0x2C2A6E, 0x5A3CA8, 0xFF7AD0, 0x5AA8FF, 0xFFFFFF},
            {0x0C2A33, 0x14505E, 0x2FE6E0, 0x1FA8B8, 0xB8FFF8},
            {0x22262E, 0x3F4654, THEME, THEME, 0xFFFFFF}};

    private static final String[] ENDER_EYE = {
            ".aaaaa.",
            "abbbbba",
            "abcccba",
            "bccdccb",
            "abcccba",
            "abbbbba",
            ".aaaaa."}, SCULK = {
            "a..a..a",
            "..a....",
            ".a..aa.",
            "...a..a",
            "a.a....",
            "....a..",
            ".a...a."};

    /** Splinters circle around the head, and dust falls into something that floats above it. */
    static void void_(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, VOID.length);
        int[] k = VOID[style];
        int shine = own(m, k[2]);
        float y = 14 + 0.4f * wave(t, 0.35f);
        int n = b.rough ? 5 : 8;
        for (int i = 0; i < n; i++) {
            float bob = 0.6f * wave(t + i * 0.37f, 0.5f), h = 2.4f + 1.8f * rnd(i + 8);
            b.push().turnY(i * 360f / n + t * 42).move(0, 8.3f + bob, 6.2f).turnX(-10).turnY(45);
            b.skin(GEM).on(0, 0, 0, 1.2f, h, 1.2f, k[0]);
            b.taper(0, h, 0, 1.2f, 1.2f, 1.7f, 0, 0, k[1]);
            b.taper(0, -1.5f, 0, 0.02f, 0.02f, 1.5f, 1.2f, 1.2f, shade(k[1], 0.8f));
            b.bright(true).skin(SMOOTH).on(0, h * (0.2f + 0.45f * rnd(i + 3)), 0, 1.36f, 0.4f, 1.36f, i % 2 == 0 ? shine : mix(shine, 0xFFFFFF, 0.45f));
            b.bright(false).pop();
        }
        b.push().move(0, y, 0);
        heart(b, t, style, shine, own(m, k[3]));
        b.pop();
        // dust is pulled in
        b.bright(true).skin(SMOOTH);
        if (!b.rough) for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.5f + rnd(i + 30)), a = rnd(i + 60) * 360 + p * p * 420, r = 7.5f * (1 - p);
            float old = b.fade(Math.min(1, p * 4));
            b.cube(sin(a) * r, lerp(9 + 5 * rnd(i + 90), y, p), cos(a) * r, 0.4f, mix(shine, k[4], p));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** What floats in the middle of the void crown, around 0, 0, 0. */
    private static void heart(Brush b, float t, int style, int shine, int glow) {
        b.bright(true).skin(SMOOTH);
        switch (style) {
            case 1 -> {
                // an eclipse: a black cube in front of light
                b.push().turnY(t * 25).cube(0, 0, 0, 2.8f, 0x050308).light(true);
                for (int i = 0; i < 3; i++) {
                    b.push().turnY(45);
                    b.disc(4, 0, 1.9f, alpha(0xFFFFFF, 0.9f), 2.5f, alpha(shine, 0.75f));
                    b.disc(4, 0, 2.5f, alpha(shine, 0.75f), 4.6f, 0x01000000 | glow);
                    b.pop();
                    if (i == 0) b.turnX(90);
                    else b.turnZ(90);
                }
                b.light(false).pop();
            }
            case 2 -> {
                // a sun with planets
                b.push().turnY(t * 25).cube(0, 0, 0, 2.6f, 0xFFF0A0).cube(0, 0, 0, 3.4f, alpha(shine, 0.5f)).pop();
                for (int i = 0; i < 3; i++) {
                    b.push().turnZ(12 - i * 14).turnY(t * (120 - i * 34) + i * 130);
                    b.cube(0, 0, 3.4f + i * 1.1f, 0.7f + i * 0.15f, i == 0 ? 0xB9B2A6 : i == 1 ? 0x4AA8FF : 0xE8643C).pop();
                }
            }
            case 3 -> {
                b.push().turnY(t * 40).cube(0, 0, 0, 3.2f, 0x0E3B34);
                for (int i = 0; i < 4; i++) b.turnY(90).pixels(ENDER_EYE, -1.575f, -1.575f, 1.64f, 0.45f, 0, 0x14564A, 0x2E9A7C, 0x9BE8A8, 0x0B1F1C);
                b.pop();
            }
            case 4 -> {
                // clouds of stars
                for (int i = 0; i < 4; i++) {
                    b.push().turnY(t * (i % 2 == 0 ? 60 : -45) + i * 50).turnX(i * 40);
                    b.cube(i * 0.35f, 0, 0, 3.3f - i * 0.6f, 1.7f, 1.7f + i * 0.4f, alpha(i % 2 == 0 ? shine : glow, 0.42f)).pop();
                }
                b.cube(0, 0, 0, 1, 0xFFFFFF);
            }
            case 5 -> {
                float beat = Math.max(0, wave(t, 0.8f));
                b.push().turnY(t * 30).bright(false).skin(GRAIN).cube(0, 0, 0, 3.2f, 0x0D2B34).skin(SMOOTH).bright(true);
                for (int i = 0; i < 4; i++) b.turnY(90).pixels(SCULK, -1.575f, -1.575f, 1.64f, 0.45f, 0, mix(0x14505E, shine, 0.35f + 0.65f * beat));
                b.push().turnX(-90).pixels(SCULK, -1.575f, -1.575f, 1.64f, 0.45f, 0, mix(0x14505E, shine, 0.35f + 0.65f * beat)).pop();
                float p = fract(t * 0.8f), r = 1.8f + p * 2.6f;
                b.ring(-0.15f, 0.3f, r, 0.3f, alpha(shine, 0.8f * (1 - p))).pop();
            }
            default -> {
                // a black hole with rings of light
                b.push().turnY(t * 40).cube(0, 0, 0, 2.7f, 0x050109).pop();
                b.push().turnX(16).turnZ(10).turnY(-t * 130);
                b.ring(-0.2f, 0.4f, 2, 0.5f, mix(shine, 0xFFFFFF, 0.75f)).ring(-0.15f, 0.3f, 2.75f, 0.6f, alpha(shine, 0.75f));
                if (!b.rough) b.turnY(45).ring(-0.1f, 0.2f, 3.1f, 0.5f, alpha(glow, 0.4f));
                b.pop();
            }
        }
        b.bright(false);
        if (!b.rough) b.glow(0, 0, 0, 11, glow, 0.7f);
    }

    /** Where the pixels of a round ring lie that is 11 wide: every eighth of it, the others are mirrored. */
    private static final int[][] RING = {{0, 5}, {1, 5}, {2, 5}, {3, 4}, {4, 3}, {5, 2}, {5, 1}};

    /** A ring of light. It can also be broken, made of pixels, a crescent, or stand upright behind the head. */
    static void halo(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 8);
        int color = style == 7 ? m.color : m.pick(0xFFD54A, 0xFF5A1E, 0x3CE8FF, 0xFFFFFF, 0xC8D4FF, 0xFFC93A, 0xFFA3C6);
        float y = 11.2f + 0.45f * wave(t, 0.32f);
        b.push();
        if (style == 5) b.move(0, 7.4f, -5.6f).turnX(90).turnY(t * 9);
        else b.move(0, y, -0.4f).turnX(style == 1 ? 15 : 9).turnZ((style == 1 ? 9 : 0) + 3 * wave(t, 0.2f)).turnY(t * (style == 1 ? 7 : 20));
        b.bright(true).skin(SMOOTH);
        if (style == 1) broken(b, t);
        else if (style == 2) digital(b, t, color);
        else {
            int n = b.rough ? 10 : 20;
            float r = style == 5 ? 5.6f : 4.7f;
            for (int i = 0; i < n; i++) {
                float k = i / (float) n, p = 0.5f + 0.5f * wave(t * 0.5f - k, 1), moon = 0.5f + 0.5f * cos(k * 360), thick = style == 4 ? 0.3f + 1.2f * moon * moon : 0.62f;
                b.push().turnY(k * 360).move(0, 0, r);
                b.cube(0, 0, style == 4 ? -thick * 0.4f : 0, 33.4f / n * r / 4.7f * 0.97f, style == 4 ? 0.5f : 0.62f, thick, style == 3 ? mix(hue(k + t * 0.12f), 0xFFFFFF, 0.2f) : mix(color, 0xFFFFFF, 0.15f + 0.7f * p));
                if (style == 5 && i % 2 == 0) {
                    // rays, long and short ones
                    b.turnX(90).taper(0, 0.5f, 0, 1, 0.5f, i % 4 == 0 ? 3.6f : 2.1f, 0.1f, 0.1f, i % 4 == 0 ? color : mix(color, 0xFFFFFF, 0.4f));
                }
                b.pop();
            }
        }
        if (style != 1 && !b.rough) {
            int in = style == 3 ? 0xFFFFFF : color;
            b.light(true);
            b.disc(12, 0, 3.2f, 0x01000000 | in, 4.7f, alpha(in, 0.4f));
            b.disc(12, 0, 4.7f, alpha(in, 0.4f), 6.6f, 0x01000000 | in);
            b.light(false);
        }
        b.bright(false).pop();
        if (style == 1 || b.rough) {
            b.skin(GRAIN);
            return;
        }
        for (int i = 0; i < (style == 4 ? 7 : 4); i++) Props.glint(b, sin(i * 90 + 20) * (5 + i % 3), y + 0.5f + (style == 4 ? i % 3 : 0), cos(i * 90 + 20) * (5 + i % 3), 3, t, i + 3, 0xFFFFFF);
        if (style == 6) Props.petals(b, t, 7, 5.6f, y + 1, 12, 5);
        else if (style != 5) {
            // light falls down on the head
            b.light(true);
            b.tube(12, 8.3f, 5.2f, 0x01000000 | color, y, 4.4f, alpha(color, 0.13f));
            b.light(false);
        }
        b.skin(GRAIN);
    }

    /** A burnt halo: pieces are missing, others came loose, and embers fall out of it. */
    private static void broken(Brush b, float t) {
        for (int i = 0; i < 20; i++) {
            if (i == 3 || i == 4 || i == 12) continue;
            boolean loose = i == 2 || i == 5 || i == 11 || i == 13;
            float ember = 0.5f + 0.5f * noise(t * 1.6f, i * 7);
            b.push().turnY(i * 18).move(0, loose ? -0.5f + 0.25f * wave(t + i, 0.4f) : 0, 4.7f);
            if (loose) b.turnZ(i % 2 == 0 ? 24 : -20).turnX(14);
            b.bright(false).skin(METAL).cube(0, 0, 0, 1.55f, 0.7f, 0.7f, i % 3 == 0 ? 0x4A3D40 : 0x332A2E);
            b.bright(true).skin(SMOOTH).cube(i % 3 * 0.4f - 0.4f, 0, 0, 0.3f, 0.76f, 0.76f, mix(0x6A160A, 0xFF7A2B, ember));
            b.pop();
        }
        if (b.rough) return;
        for (int i = 0; i < 6; i++) {
            float p = fract(t * 0.3f + rnd(i + 9)), a = i * 60 + 40 * rnd(i);
            float old = b.fade(1 - p);
            b.cube(sin(a) * 4.8f, -0.4f - p * 7, cos(a) * 4.8f, 0.35f, mix(0xFFB04A, 0xB0200A, p));
            b.unfade(old);
        }
    }

    /** A round ring out of pixels that switch on and off. */
    private static void digital(Brush b, float t, int color) {
        int step = (int) (t * 8);
        for (int q = 0; q < 4; q++) {
            b.push().turnY(q * 90);
            for (int i = 0; i < RING.length; i++) {
                int n = q * 7 + i, x = RING[i][0], z = RING[i][1];
                // the light runs around, and now and then a pixel jumps
                float run = fract(n / 28f - t * 0.35f);
                boolean jump = rnd(step / 2 * 31 + n) > 0.94f;
                b.cube(x, jump ? 0.9f : 0, z, 0.9f, run < 0.12f ? 0xFFFFFF : mix(shade(color, 0.45f), color, run));
            }
            b.pop();
        }
    }

    /** Flowers, two colors that take turns, the middle of the flowers, and leaves. */
    private static final int[][] FLOWERS = {
            {0xFF6FA8, 0xFFFFFF, 0xFFDE59, 0x4C9A3A},
            {0xE5312B, 0xF2503A, 0x1E1418, 0x4C9A3A},
            {0x466BEB, 0x7C97F5, 0x27348B, 0x5A9E4A},
            {0xFFC61A, 0xFFD94A, 0x5B3413, 0x4C8A2A},
            {0xFFB3D1, 0xFFD9E8, 0xE5679A, 0x7FBF5A},
            {0xF08A24, 0xF4A6D0, 0xFFFFFF, 0x55A03C},
            {0x1D1A20, 0x2C272E, 0x5A4F5C, 0x3C4030},
            {0xFFA42B, 0xFFD36B, 0xFFF2B0, 0x3F7A34},
            {THEME, 0xFFFFFF, 0xFFDE59, 0x4C9A3A}};

    /** A wreath around the head. Every style has flowers of another shape. */
    static void flowers(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, FLOWERS.length);
        int[] k = FLOWERS[style];
        int leaf = k[3];
        b.skin(WOOD).on(0, 6.9f, 0, 9.8f, 0.9f, 9.8f, shade(leaf, 0.6f));
        b.skin(GRAIN).on(0, 7.3f, 0, 10.2f, 0.7f, 8.4f, shade(leaf, 0.85f)).on(0, 7.32f, 0, 8.4f, 0.66f, 10.2f, shade(leaf, 0.85f));
        int n = style == 3 ? 12 : 16;
        for (int i = 0; i < n; i++) {
            float a = i * 360f / n, r = 5.1f / Math.max(Math.abs(sin(a)), Math.abs(cos(a))), nod = 4 * wave(t + rnd(i), 0.35f);
            boolean bloom = i % 2 == 0;
            if (!bloom && b.rough) continue;
            b.push().move(sin(a) * r, 7.4f + i % 3 * 0.2f, cos(a) * r).turnY(a);
            if (!bloom) {
                // a pair of leaves
                b.skin(GRAIN).push().turnZ(38).turnX(-16 + nod).on(0, 0, 0.1f, 1.1f, 1.9f, 0.4f, leaf).pop();
                b.turnZ(-50).turnX(-10 - nod).on(0, 0, 0.2f, 1.1f, 2, 0.4f, mix(leaf, 0xE8FF9A, 0.25f));
            } else if (style == 5) {
                b.turnX(4 + nod);
                tulip(b, own(m, k[i / 2 % 2]), leaf);
            } else if (style == 7) {
                berries(b, t, i, k);
            } else {
                b.turnX(-22 + nod);
                bloom(b, style, i % 4 == 0 ? 1 : 0.8f, own(m, k[i / 2 % 2]), k[2], i);
            }
            b.pop();
        }
        if (!b.rough) guests(b, t, style);
        b.skin(GRAIN);
    }

    /** A flower that looks to +z, about 3 wide. */
    private static void bloom(Brush b, int style, float size, int color, int middle, int i) {
        int[] meadow = {0xFF6FA8, 0xFFFFFF, 0xFFD04A, 0xB07BFF, 0xFF7B54, 0x74C8FF};
        if (style == 0) color = meadow[i / 2 % meadow.length];
        b.push().size(size).skin(FUR);
        if (style == 1 || style == 6) {
            // cups with a dark heart: poppies and roses
            b.cube(0, 0, 0.3f, 2.9f, 2.1f, 0.8f, color).cube(0, 0, 0.34f, 2.1f, 2.9f, 0.74f, shade(color, 0.88f));
            b.cube(0, 0, 0.6f, 1.1f, 1.1f, 0.7f, middle);
            Props.patch(b, -1.05f, 0.75f, 0.74f, 2.1f, 0.5f, mix(color, 0xFFFFFF, style == 6 ? 0.16f : 0.3f));
        } else if (style == 2 || style == 3) {
            // eight petals
            float w = style == 3 ? 4 : 2.9f;
            b.cube(0, 0, 0.2f, w, w * 0.42f, 0.4f, color).cube(0, 0, 0.23f, w * 0.42f, w, 0.4f, color);
            b.push().turnZ(45).cube(0, 0, 0.14f, w, w * 0.4f, 0.4f, shade(color, 0.84f)).cube(0, 0, 0.17f, w * 0.4f, w, 0.4f, shade(color, 0.84f)).pop();
            b.skin(GRAIN).cube(0, 0, 0.4f, w * 0.42f, w * 0.42f, 0.6f, middle);
        } else {
            b.cube(0, 0, 0.25f, 3.1f, 1.2f, 0.45f, color).cube(0, 0, 0.28f, 1.2f, 3.1f, 0.45f, color);
            b.cube(0, 0, 0.2f, 2.1f, 2.1f, 0.42f, shade(color, 0.86f));
            b.skin(GRAIN).cube(0, 0, 0.45f, 1, 1, 0.6f, middle == 0xFFDE59 && color == 0xFFD04A ? 0x9C5A1E : middle);
        }
        b.pop();
    }

    /** A tulip stands upright on its stem. */
    private static void tulip(Brush b, int color, int leaf) {
        b.skin(GRAIN).on(0, 0, 0, 0.5f, 1.6f, 0.5f, leaf);
        b.skin(FUR).on(0, 1.5f, 0, 1.8f, 1.7f, 1.8f, color);
        b.on(-0.65f, 3.1f, 0, 0.5f, 0.6f, 1.82f, mix(color, 0xFFFFFF, 0.2f)).on(0.65f, 3.1f, 0, 0.5f, 0.6f, 1.82f, mix(color, 0xFFFFFF, 0.2f));
        Props.patch(b, -0.35f, 1.7f, 0.93f, 0.7f, 1.9f, shade(color, 0.82f));
    }

    /** Glow berries hang on short vines. */
    private static void berries(Brush b, float t, int i, int[] k) {
        float on = 0.75f + 0.25f * wave(t + rnd(i), 0.5f), long_ = 0.8f + 1.6f * rnd(i + 5) * (i % 8 == 0 ? 0.4f : 1);
        b.turnX(-6 + 5 * wave(t + rnd(i), 0.3f)).skin(GRAIN).on(0, -long_, 0.4f, 0.4f, long_ + 0.4f, 0.4f, shade(k[3], 0.8f)).on(0, -0.3f, 0.45f, 1.7f, 0.9f, 0.7f, k[3]);
        b.skin(SMOOTH).bright(true).on(0, -long_ - 1, 0.4f, 1.2f, 1.2f, 1.2f, mix(shade(k[0], 0.6f), k[0], on));
        b.on(0, -long_ - 1.2f, 0.4f, 0.7f, 0.5f, 0.7f, k[2]).bright(false);
    }

    /** Who likes the flowers. */
    private static void guests(Brush b, float t, int style) {
        float a = t * 40;
        if (style == 4) Props.petals(b, t, 8, 6.8f, 10, 16, 33);
        if (style == 6) {
            // wither roses smoke a little
            for (int i = 0; i < 7; i++) {
                float p = fract(t * 0.35f + rnd(i + 2)), w = i * 51;
                float old = b.fade(0.7f * hill(p));
                b.cube(sin(w) * (5.4f + p), 8.6f + p * 4, cos(w) * (5.4f + p), 0.5f + p * 0.5f, 0x17141A);
                b.unfade(old);
            }
        }
        if (style != 0 && style != 2 && style != 3 && style != 8) return;
        b.push().move(sin(a) * 7.6f, 11.4f + 1.2f * wave(t, 0.4f), cos(a) * 7.6f).turnY(a + 90);
        if (style == 3 || style == 2) {
            // a bee
            b.skin(FUR).cube(0, 0, 0, 1.5f, 1.3f, 2.1f, 0xF2B62E).cube(0, 0, -0.45f, 1.54f, 1.34f, 0.4f, 0x2A1D14).cube(0, 0, 0.4f, 1.54f, 1.34f, 0.35f, 0x2A1D14);
            Props.patch(b, -0.6f, -0.1f, 1.08f, 0.35f, 0.5f, 0x14121A);
            Props.patch(b, 0.25f, -0.1f, 1.08f, 0.35f, 0.5f, 0x14121A);
            b.skin(SMOOTH);
            for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.4f, 0.7f, 0).turnZ(s * (20 + 30 * wave(t, 9))).cube(s * 0.8f, 0, 0, 1.5f, 0.1f, 1.1f, 0xB0E8F4FF).pop();
        } else Props.butterfly(b, t, 0x6FC4FF, 0xB9E6FF);
        b.pop();
    }

    /** Twig, leaves, light leaves, and what hangs between them. */
    private static final int[][] LAUREL = {
            {0xB07A1E, 0xF0B93A, 0xFFE08A, 0},
            {0x77808C, 0xBCC6D4, 0xF2F7FF, 0},
            {0x7A3E22, 0xC97A48, 0xF0B080, 0x49B090},
            {0x5C4A2E, 0x6F8F4A, 0xA3BE74, 0x2C2438},
            {0x4A3324, 0x1F6B38, 0x3C9A54, 0xE0202E},
            {0x5A3A20, 0xD9641E, 0xF2B22E, 0x8A5A2C},
            {0x6B4030, 0xF08FB4, 0xFFC9DC, 0xFFFFFF},
            {0x3A404C, THEME, THEME, 0}};

    /** Two twigs start at a bow behind the head and follow it to the forehead. */
    static void laurel(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, LAUREL.length);
        int[] k = LAUREL[style];
        boolean metal = k[3] == 0 || style == 2;
        int leaf = own(m, k[1]), light = style == 7 ? mix(m.color, 0xFFFFFF, 0.45f) : k[2];
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).skin(metal ? METAL : WOOD);
            b.box(0, 6.6f, -4.95f, 4.9f, 0.5f, 0.5f, k[0]).box(4.45f, 6.62f, -4.9f, 0.5f, 0.5f, 9.6f, k[0]).box(2.4f, 6.64f, 4.45f, 2.5f, 0.5f, 0.5f, k[0]);
            b.skin(metal ? METAL : GRAIN);
            int n = b.rough ? 5 : 9;
            for (int i = 0; i < n; i++) {
                // the way: along the back, the side, and a part of the front
                float way = 0.5f + i * 16.4f / n, x, z, turn;
                if (way < 4.2f) {
                    x = way;
                    z = -4.95f;
                    turn = 90;
                } else if (way < 14.4f) {
                    x = 4.95f;
                    z = way - 9.4f;
                    turn = way < 5.6f ? 45 : 0;
                } else {
                    x = 19 - way;
                    z = 4.95f;
                    turn = way < 15.6f ? -45 : -90;
                }
                for (int up = 1; up >= -1; up -= 2) {
                    b.push().move(x, 6.85f + up * 0.1f, z).turnY(turn + 7).turnX(90 - up * (34 + 3 * wave(t + i * 0.2f, 0.3f)));
                    int color = style == 5 ? new int[]{0xD9641E, 0xF2B22E, 0xB8321E, 0xE8882A}[(i * 2 + (up > 0 ? 1 : 0)) % 4] : up > 0 ? light : leaf;
                    b.taper(up * 0.06f, 0, 0, 0.45f, 1.5f, b.rough ? 3.4f : 2.7f, 0.2f, 0, color);
                    b.pop();
                }
                if (k[3] != 0 && i % 2 == 1 && !b.rough) {
                    b.push().move(x, 6.9f, z).turnY(turn + 90).skin(SMOOTH);
                    if (style == 6) b.size(0.55f).move(0, 0.4f, 0.6f).skin(FUR).cube(0, 0, 0.3f, 3.1f, 1.2f, 0.5f, k[3]).cube(0, 0, 0.33f, 1.2f, 3.1f, 0.5f, k[3]).cube(0, 0, 0.6f, 1, 1, 0.6f, 0xFFD24A);
                    else {
                        float low = style == 3 || style == 5 ? 1.1f : 0;
                        b.cube(0, -low, 0.7f, 0.95f, style == 3 || style == 5 ? 1.3f : 0.95f, 0.95f, k[3]);
                        if (style == 4) b.cube(0.7f, -0.8f, 0.6f, 0.85f, shade(k[3], 0.8f));
                        if (style == 5) b.cube(0, -0.55f, 0.7f, 1.2f, 0.5f, 1.2f, 0x5E3A1C);
                    }
                    b.skin(metal ? METAL : GRAIN).pop();
                }
            }
            // the ends of the bow
            b.push().move(0.5f, 6.8f, -5.2f).turnZ(16 + 5 * wave(t, 0.4f)).turnX(8 + 14 * Math.max(0, m.swayZ) + 4 * wave(t + 0.4f, 0.5f));
            b.skin(FUR).on(0, -3.4f, 0, 0.9f, 3.4f, 0.25f, ribbon(m, style)).pop();
            b.pop();
        }
        b.skin(FUR).cube(0, 6.85f, -5.3f, 1.4f, 1.2f, 0.7f, mix(ribbon(m, style), 0xFFFFFF, 0.12f));
        if (metal && !b.rough) for (int i = 0; i < 5; i++) Props.glint(b, sin(i * 72 + 30) * 6.4f, 7.6f, cos(i * 72 + 30) * 6.4f, 3, t, i + 100, 0xFFFFFF);
        if (style == 6 && !b.rough) Props.petals(b, t, 5, 6.6f, 8, 13, 61);
        b.skin(GRAIN);
    }

    private static int ribbon(Motion m, int style) {
        return new int[]{0xD22B45, 0x3E63C8, 0x2E9A84, 0xE8DCC0, 0xC62030, 0x8A4A24, 0xFFFFFF, 0xF2F2F6}[style];
    }
}
