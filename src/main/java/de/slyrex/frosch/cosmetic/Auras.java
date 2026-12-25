package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.AuraKit.*;
import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** What happens around the whole figure. The feet stand on 0, 0, 0; the head ends at y = 32. */
final class Auras {
    private Auras() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.aura("magic", "Magic circle", Auras::magic).style("Theme", 0x4ADE80).style("Arcane", 0xA05CFF).style("Fire seal", 0xFF7A22).style("Ice seal", 0x7FD8FF).style("Frog seal", 0x4ADE80).style("Creeper seal", 0x5BC236);
        Wardrobe.aura("frogs", "Frog party", AuraMobs::frogs).style("Green", 0x5DBB4C, 0x3C8A38).style("Orange", 0xDB8147, 0xF6D9A8).style("White", 0xE4DFCB, 0xA9A08C).style("All kinds", 0x5DBB4C, 0xDB8147).style("Dart frogs", 0x2E7BFF, 0xFF4438).style("Golden", 0xFFC93A, 0xFFF0B0).style("Theme", 0x4ADE80);
        Wardrobe.aura("dragon", "Dragon spirit", AuraMobs::dragon).style("Jade", 0x1F9E74, 0x7CFFD2).style("Crimson", 0xB3261E, 0xFF8A2E).style("Golden", 0xE0A020, 0xFFF6D0).style("Ender", 0x1B1624, 0xF07CFF).style("Frost", 0x7CC4EE, 0xFFFFFF).style("Theme", 0x4ADE80);
        Wardrobe.aura("inferno", "Inferno", Auras::inferno).style("Fire", 0xFF8A1E, 0xFFD23C).style("Copper fire", 0x4AD338, 0xB4F548).style("Ender fire", 0xB44CF0, 0xEBA6FF).style("Blue fire", 0x25BEDC, 0x1468B0).style("Theme", 0x4ADE80).style("Rainbow", 0xFF4438, 0x4FA8FF);
        Wardrobe.aura("soulfire", "Soul fire", Auras::soulfire).style("Soul", 0x25BEDC, 0x86F7F2).style("Cursed", 0x4FE08A, 0x4B382D).style("Ender", 0xB44CF0, 0x4B382D).style("Blood", 0xFF4D5E, 0x4B382D).style("Theme", 0x4ADE80, 0x4B382D).style("Pale", 0xE8EEFF, 0x4B382D);
        Wardrobe.aura("thunder", "Thunder", Auras::thunder).style("Copper rods", 0x7FB0FF, 0xE58355).style("Oxidized", 0x6FF0E0, 0x55B59A).style("Golden", 0xFFE25A, 0xFFC93A).style("Nether storm", 0xFF4A3A, 0x3D3339).style("Void storm", 0xC06BFF, 0x33265A).style("Theme", 0x4ADE80, 0xD8DCE4);
        Wardrobe.aura("swords", "Circling swords", Auras::swords).style("Theme", 0x4ADE80).style("Iron", 0xD8D8D8).style("Gold", 0xFCEB5A).style("Diamond", 0x4AEDD9).style("Netherite", 0x4D494D, 0xB06BFF).style("Laser", 0xFF3D3D, 0x3D9BFF).style("Cherry", 0xFFC4DD, 0xF48FB9);
        Wardrobe.aura("rings", "Gyro rings", Auras::rings).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80).style("Golden", 0xFFC93A).style("Redstone", 0xFF3A24, 0x5A0E0E).style("Ender", 0xB44CF0, 0x2C1746).style("Atom", 0x9FF4FF, 0x4A5668).style("Copper", 0xE58355, 0x4F8C78);
        Wardrobe.aura("planets", "Planets", Auras::planets).style("Solar system", 0x3B8CFF, 0xE7B777).style("Dimensions", 0x7CBD4B, 0xB8453A).style("Sun and moon", 0xFFE27A, 0xDDE4F0).style("Slime planets", 0x73C262, 0xFF8A2E).style("Ender pearls", 0x14695C, 0xB9F27C).style("Theme", 0x4ADE80);
        Wardrobe.aura("blackhole", "Black hole", Auras::hole).style("Violet", 0x9A4DF0, 0xE7A8FF).style("Ember", 0xFF9A2E, 0xFFE9A8).style("Ender", 0x2BB59A, 0x14594E).style("Blue giant", 0x4F8CFF, 0xC8E8FF).style("Blood", 0xE02A44, 0x6E0F24).style("Theme", 0x4ADE80);
        Wardrobe.aura("disco", "Disco", Auras::disco).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Neon", 0xFF2FA0, 0x22D8FF).style("Fire", 0xFF3A1E, 0xFFD23C).style("Ice", 0x2F6BFF, 0xD8F6FF).style("Theme", 0x4ADE80).style("Creeper floor", 0x5BC236, 0x14210F).style("Black white", 0xF4F6FA, 0x30343E);
        Wardrobe.aura("matrix", "Matrix", Auras::matrix).style("Green", 0x35F06A).style("Theme", 0x4ADE80).style("Blue", 0x3FA8FF).style("Red alert", 0xFF3A3A).style("Gold", 0xFFC93A).style("Enchanted", 0xB98CFF);
        Wardrobe.aura("money", "Gold rain", Auras::money).style("Treasure", 0xFFC93A, 0x2FD36A).style("Emerald", 0x2FD36A).style("Diamond", 0x5BE3D8).style("Netherite", 0x4D494D, 0xB06BFF).style("Iron", 0xE2E2E2).style("Copper", 0xE58355);
        Wardrobe.aura("hearts", "Hearts", Auras::hearts).style("Red", 0xFF2F5F, 0xFF85A8).style("Pink", 0xFF85A8).style("Blue", 0x3F8CFF).style("Black", 0x2A2438, 0x9A86F0).style("Minecraft", 0xFF1313, 0x14080A).style("Absorption", 0xFFC21E, 0x241804).style("Wither", 0x3A3A3A, 0x0A0A0A).style("Poison", 0x8A9A2A, 0x1A1D08).style("Frozen", 0x7FC8F5, 0x10202E).style("Theme", 0x4ADE80).style("Hardcore", 0xFF1313, 0x14080A);
        Wardrobe.aura("sakura", "Cherry wind", AuraNature::sakura).style("Cherry", 0xFFA9CB, 0xFFDCE9).style("Oak leaves", 0x59AE30).style("Autumn", 0xE6742A, 0xF5B93C).style("White", 0xFFFFFF, 0xE2E8D8).style("Pale oak", 0xC9CEC2, 0x9EA596).style("Azalea", 0xD36BE0, 0x6FB04A).style("Theme", 0x4ADE80);
        Wardrobe.aura("winter", "Winter", AuraNature::winter).style("Snow", 0xF4F9FF).style("Blizzard", 0xDDF0FF, 0x8FB8E0).style("Frost flowers", 0x9FDCFF, 0x6FB8F0).style("Ice spikes", 0x86BFEF, 0xD3EEFF).style("Christmas", 0x2F6B3A, 0xFF4A3A);
        Wardrobe.aura("fireflies", "Fireflies", AuraNature::fireflies).style("Meadow", 0xCBFF4A, 0x63B94A).style("Swamp", 0xFFE45A, 0x3F5A2C).style("Blue orchids", 0x6FC8FF, 0x2C7466).style("Tulips", 0xFF9CCB, 0x79BE58).style("Mushrooms", 0xD03A30, 0xFFB45A).style("End rods", 0xF6ECFF, 0x8E5FA6).style("Theme", 0x4ADE80);
        Wardrobe.aura("aurora", "Northern lights", AuraNature::aurora).style("Polar night", 0x3CFFA0, 0x8F6BFF).style("Violet", 0xB06BFF, 0xFF6BD0).style("Red sky", 0xFF4A5A, 0xFF8A3C).style("Ice", 0x8FE8FF, 0x4F8CFF).style("Sunset", 0xFFC04A, 0xE05AA8).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80);
        Wardrobe.aura("shield", "Force field", Auras::shield).style("Theme", 0x4ADE80).style("Blue", 0x3FA8FF).style("Red alert", 0xFF4A3A).style("Ender", 0xB44CF0).style("Glass", 0xCFEFFF, 0xFFFFFF).style("World border", 0x2FA8FF, 0x1A5E9E).style("Charged", 0x5FB8FF, 0xFFFFFF);
        Wardrobe.aura("koi", "Two koi", AuraMobs::koi).style("Koi", 0xFFF7EE, 0xFF5A2A).style("Golden", 0xF2B52A, 0xEDEBE2).style("Moonlight", 0x2E4FB8, 0x9FE4FF).style("Salmon", 0xB5423C, 0x6E8A5A).style("Tropical fish", 0xFF7A1E, 0x2F7BE8).style("Pufferfish", 0xF2C432, 0xF6EFD8).style("Theme", 0x4ADE80);
        Wardrobe.aura("butterflies", "Butterflies", AuraMobs::butterflies).style("All colors", 0x4FA8FF, 0xFF8A3C).style("Monarch", 0xFF8A1E, 0x1E1712).style("Morpho", 0x2F8CFF, 0x10183A).style("Moon moths", 0xB9F0B0, 0x7A5A86).style("Cherry", 0xFFA9CB, 0xFFFFFF).style("Ender", 0x9A3CE0, 0x140A1E).style("Bees", 0xF2C03A, 0x3A2A1E).style("Theme", 0x4ADE80);
        Wardrobe.aura("roses", "Roses", AuraNature::roses).style("Red roses", 0xD9203A, 0x5FA848).style("Wither roses", 0x2C2932, 0x4C5A3E).style("Peonies", 0xF5B0DC, 0x63AE4C).style("Sunflowers", 0xFFC91E, 0x6A4420).style("White roses", 0xF1EEE6, 0x63AE4C).style("Blue roses", 0x3F9DF0, 0x4FA880).style("Golden", 0xF7C93A, 0xFFF3B0).style("Theme", 0x4ADE80, 0x5FA848);
        Wardrobe.aura("bubbles", "Soap bubbles", AuraNature::bubbles).style("Soap", 0x8FE4FF, 0xFFB8F2).style("Ocean", 0x3F8CE8, 0xFF8A2E).style("Honey", 0xFFC23A, 0x3A2A1E).style("Slime", 0x8BE07A, 0x23451E).style("Lava", 0xFF9A2E, 0xFF5A1E).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80);
        Wardrobe.aura("clock", "Time circle", Auras::clock).style("Gold", 0xF5C542, 0x6FA8F5).style("Copper", 0xD97A4E, 0x5FAE92).style("Compass", 0xC4C8D0, 0xE23A2E).style("Recovery", 0x10303A, 0x4FE8E0).style("Iron", 0xDCDCDC, 0x8E9096).style("Netherite", 0x4D494D, 0xB06BFF).style("Theme", 0x4ADE80);
        Wardrobe.aura("ghosts", "Ghosts", AuraMobs::ghosts).style("Ghosts", 0xEAF4FF, 0x7C828C).style("Vex", 0x93A9BE, 0xD4E0EA).style("Allays", 0x46D4F7, 0xC79BFF).style("Ghastlings", 0xF6F8FA, 0xB9C6D4).style("Pumpkin heads", 0xE3841F, 0xFFE98A).style("Colorful", 0xFF6A6A, 0x6FE4F0).style("Theme", 0x4ADE80);
        AuraBlocks.list();

    }

    /** Pictures for the small circles of the seals: star, moon, flame, snowflake, frog, creeper. */
    private static final Sprite[] SIGNS = {
            new Sprite("...c...", "...c...", "..ccc..", "ccccccc", "..ccc..", "...c...", "...c..."), new Sprite("..ccc..", ".ccc...", "ccc...d", "ccc....", "ccc...c", ".ccccc.", "..ccc.."),
            new Sprite("...d...", "..dd...", "..ddd.d", ".ddcddd", ".dccdd.", ".dcccd.", "..ccc.."), new Sprite("...c...", ".c.c.c.", "..ccc..", "cccdccc", "..ccc..", ".c.c.c.", "...c..."),
            new Sprite(".......", "cc...cc", "cdcccdc", "ccccccc", "cdddddc", ".ccccc.", "......."), new Sprite("cc..cc", "cc..cc", "..cc..", ".cccc.", ".cccc.", ".c..c.")};
    /** The seals, and how they look from far away: without the lines of the star. */
    private static final Sprite[] SEALS = new Sprite[SIGNS.length], FAR_SEALS = new Sprite[SIGNS.length];

    static {
        for (int i = 0; i < SIGNS.length; i++) {
            SEALS[i] = medals(new Sprite(46).circle(23, 'a').circle(7, 'b').star(6, 2, 17, 0, 'b'), SIGNS[i]);
            FAR_SEALS[i] = medals(new Sprite(46).circle(23, 'a'), SIGNS[i]);
        }
    }

    /** Six small circles with a picture in them. */
    private static Sprite medals(Sprite s, Sprite sign) {
        for (int i = 0; i < 6; i++) s.medal(sign, sin(i * 60) * 16.8f, cos(i * 60) * 16.8f, 5.5f, 'a');
        return s;
    }

    static void magic(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, SIGNS.length), c = m.pick(m.color, 0xA05CFF, 0xFF7A22, 0x7FD8FF, 0x4ADE80, 0x5BC236), l = mix(c, 0xFFFFFF, 0.6f), d = mix(c, 0, 0.3f);
        b.bright(true);
        (b.rough ? FAR_SEALS : SEALS)[style].lay(b, 0.35f, 1, alpha(c, 0.95f), alpha(c, 0.6f), l, d);
        // the letters of the spell walk along the circle
        for (int i = 0; i < 12; i += b.rough ? 2 : 1) {
            at(b, i * 30 + t * 14, 1.2f + 0.8f * wave(t + i * 0.37f, 0.3f), 22.5f);
            LETTERS[i % LETTERS.length].stand(b, 0.8f, alpha(l, 0.95f));
            b.pop();
        }
        if (!b.rough) {
            // a circle rises along the body and fades
            float p = fract(t * 0.3f), old = b.fade(hill(p) * 0.8f);
            ring(b, 1 + p * 31, 14 - p * 3, c);
            b.unfade(old);
        }
        b.bright(false);
        for (int i = 0; i < 6; i++) {
            at(b, i * 60, 0.4f, 16.6f);
            charm(b, t, i, style, c, l);
            b.pop();
        }
        wall(b, t, 22.5f, 10, c, 0.34f);
        rise(b, t, 14, 9, 20, 26, 0.8f, c, l, 3);
    }

    /** What stands on a small circle of the seal. */
    private static void charm(Brush b, float t, int i, int style, int c, int l) {
        // small heads come out one after another, look around and hide again
        float p = fract(t * 0.17f + i * 0.382f), up = back(p * 9) * (1 - part(p, 0.5f, 0.56f));
        switch (style) {
            case 1 -> {
                b.move(0, 3.8f + 0.7f * wave(t + i * 0.4f, 0.35f), 0).turnY(t * 60 + i * 50).skin(GEM).bright(true);
                b.taper(0, 0, 0, 2, 2, 3.6f, 0, 0, 0xD9B8FF);
                b.push().turnX(180);
                b.taper(0, 0, 0, 2, 2, 2, 0, 0, 0x9A62F0);
                b.pop().skin(GRAIN).bright(false);
            }
            case 2 -> fire(b, 0, 0, 0, 2.2f, 5.5f, b.rough ? 2 : 4, t, i * 13 + 5, FIRE);
            case 3 -> {
                b.skin(GEM).bright(true);
                for (int k = 0; k < (b.rough ? 1 : 3); k++) {
                    b.push().move(k == 0 ? 0 : 1.6f * (k * 2 - 3), 0, k * 0.4f).turnZ(k == 0 ? 0 : 14 * (3 - k * 2));
                    b.taper(0, 0, 0, 1.6f - k * 0.3f, 1.6f - k * 0.3f, (5.4f - k * 1.4f) * (1 + 0.06f * wave(t + i * 0.3f + k, 0.4f)), 0, 0, k == 0 ? 0xC9EFFF : 0x8FD3FA);
                    b.pop();
                }
                b.skin(GRAIN).bright(false);
            }
            case 4 -> {
                if (up < 0.05f) return;
                b.size(1.15f, 1.15f * up, 1.15f);
                b.on(0, 0, 0, 4.4f, 2.2f, 3.4f, 0x63D670).on(0, 0.7f, 0, 4.5f, 0.4f, 3.5f, 0x2C7A3C);
                for (int s = -1; s <= 1; s += 2) b.on(s * 1.4f, 2.2f, 0.5f, 1.5f, 1.3f, 1.5f, 0x8CEB8F).cube(s * 1.4f, 2.8f, 1.3f, 1, 0.8f, 0.1f, 0x14121A);
            }
            case 5 -> {
                if (up < 0.05f) return;
                b.size(0.5f, 0.5f * up, 0.5f);
                b.on(0, 0, 0, 8, 8, 8, 0x5BB24A);
                b.pixels(CREEPER, -4, 0, 4.05f, 1, 0, 0x14210F);
            }
            default -> {
                // light shines out of it
                b.light(true);
                float h = 7 + 3 * wave(t + i * 0.7f, 0.4f);
                b.tube(b.rough ? 4 : 8, 0, 4, alpha(c, 0.3f), h, 4.3f, 0x01000000 | c);
                b.light(false);
            }
        }
    }

    private static final String[] CREEPER = {"........", "........", ".aa..aa.", ".aa..aa.", "...aa...", "..aaaa..", "..aaaa..", "..a..a.."};

    /** Scorched ground, glowing cracks on it, soul sand and the faces in it. */
    private static final Sprite SCORCHED = new Sprite(42).skin(GRAIN).blob(0, 18.5f, 2, 11, 'a').dots(20, 5, 'b'), CRACKS = cracks(),
            FACE = new Sprite("aa..aa", "aa..aa", "......", "..aa..", "..aa.."), SAND = faces();

    private static Sprite cracks() {
        Sprite s = new Sprite(42);
        for (int i = 0; i < 9; i++) {
            float a = i * 40 + 20 * rnd(i), e = a + rnd(i + 20, -16, 16), f = e + rnd(i + 40, -30, 30);
            s.line(sin(a) * 7, cos(a) * 7, sin(e) * 12, cos(e) * 12, 'b').line(sin(e) * 12, cos(e) * 12, sin(f) * 17, cos(f) * 17, 'a').line(sin(e) * 12, cos(e) * 12, sin(e + 14) * 15, cos(e + 14) * 15, 'a');
        }
        return s;
    }

    private static Sprite faces() {
        Sprite s = new Sprite(42);
        for (int i = 0; i < 6; i++) s.stamp(FACE, sin(i * 60 + 30) * 11.5f, cos(i * 60 + 30) * 11.5f);
        return s;
    }

    /** Fire in a circle on glowing ground. */
    static void inferno(Brush b, float t, Motion m) {
        flames(b, t, m.palette(FIRE, COPPER, ENDER, SOUL, flame(m.color), null));
        int[] c = m.palette(FIRE, COPPER, ENDER, SOUL, flame(m.color), FIRE);
        SCORCHED.lay(b, 0.25f, 1, 0x2B1512, 0x3D211B);
        b.bright(true);
        float hot = 0.7f + 0.3f * wave(t, 0.35f);
        CRACKS.lay(b, 0.33f, 1, mix(c[4], c[2], hot), mix(c[2], c[1], hot));
        b.bright(false);
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            // drops of lava jump out of the ground
            float w = t * 0.55f + i * 0.27f, p = fract(w) * 1.6f, a = rnd((int) Math.floor(w) * 7 + i * 31) * 360, r = 9 + 7 * p;
            if (p >= 1) continue;
            b.push().move(sin(a) * r, 0.3f + 13 * hill(p), cos(a) * r).turnY(a).turnX(p * 300).bright(true);
            b.cube(0, 0, 0, 1.5f - 0.6f * p, ramp(c, 0.2f + 0.6f * p));
            b.bright(false).pop();
        }
    }

    /** Soul fire burns on soul sand, and souls leave it. */
    static void soulfire(Brush b, float t, Motion m) {
        int[] c = m.palette(SOUL, flame(0x4FE08A), ENDER, flame(0xFF4D5E), flame(m.color), flame(0xE8EEFF));
        flames(b, t, c);
        SCORCHED.lay(b, 0.25f, 1, 0x4B382D, 0x5E493C);
        SAND.lay(b, 0.33f, 1, 0x2C1F19);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.16f + i * 0.2f), a = i * 144 + 60 * p, r = 12.5f + 2 * wave(t + i, 0.3f), old = b.fade(Math.min(1, hill(p) * 3) * 0.85f);
            at(b, a, 2 + p * 24, r).turnZ(8 * wave(t + i * 0.3f, 0.7f)).bright(true);
            GHOST.stand(b, 0.55f + 0.1f * p, c[1], c[4]);
            b.bright(false).pop();
            b.unfade(old);
        }
    }

    /** Big and small flames around the feet. A color of null is a rainbow. */
    private static void flames(Brush b, float t, int[] colors) {
        int n = b.rough ? 8 : 12;
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n + t * 9, r = 15.6f + 1.2f * wave(t + i * 0.3f, 0.2f);
            boolean big = i % 2 == 0;
            fire(b, sin(a) * r, 0.2f, cos(a) * r, big ? 3.4f : 2.5f, big ? 11 : 6.5f, b.rough ? 3 : big ? 6 : 4, t, i * 13 + 5, colors != null ? colors : flame(hue(i / (float) n + t * 0.05f)));
        }
        int[] c = colors != null ? colors : flame(hue(t * 0.05f));
        wall(b, t, 15.5f, 15, c[2], 0.35f);
        rise(b, t * 1.4f, 16, 9, 17, 30, 0.9f, c[1], c[2], 60);
    }

    /** Circles of lightning that lie on the ground. */
    private static final Sprite[] ZAPS = new Sprite[4];

    static {
        for (int k = 0; k < ZAPS.length; k++) {
            ZAPS[k] = new Sprite(46);
            for (int i = 0; i < 20; i++) {
                float a = i * 18, e = a + 18, r = 18.5f + 4 * rnd(k * 50 + i), q = 18.5f + 4 * rnd(k * 50 + (i + 1) % 20);
                ZAPS[k].line(sin(a) * r, cos(a) * r, sin(e) * q, cos(e) * q, 'a');
            }
        }
    }

    /** Lightning jumps between four lightning rods. */
    static void thunder(Brush b, float t, Motion m) {
        int rod = m.pick(0xE58355, 0x55B59A, 0xFFC93A, 0x3D3339, 0x33265A, 0xD8DCE4), c = m.pick(0x7FB0FF, 0x6FF0E0, 0xFFE25A, 0xFF4A3A, 0xC06BFF, m.color), step = (int) (t * 11);
        b.bright(true);
        ZAPS[step / 2 % ZAPS.length].lay(b, 0.35f, 1, alpha(mix(c, 0xFFFFFF, 0.25f), 0.9f));
        b.bright(false);
        // which rods are hit right now
        int hot = 0;
        for (int i = 0; i < 4; i++) {
            int s = step * 7 + i * 31, from = i, to = (i + 1) % 4;
            if (rnd(s) < 0.5f) continue;
            hot |= 1 << from;
            float a = 45 + from * 90, e = 45 + to * 90, y = 9;
            if (rnd(s + 1) < 0.5f) {
                // not to the next rod but up into the air
                e = a + rnd(s + 2, -65, 65);
                y = rnd(s + 3, 17, 33);
            } else hot |= 1 << to;
            float r = y == 9 ? 18 : 14;
            bolt(b, sin(a) * 18, 9, cos(a) * 18, sin(e) * r, y, cos(e) * r, b.rough ? 2 : 4, 0.45f, s, c);
        }
        for (int i = 0; i < 4; i++) {
            boolean on = (hot & 1 << i) != 0;
            at(b, 45 + i * 90, 0, 18).skin(METAL).bright(on);
            b.on(0, 0.2f, 0, 2.6f, 0.8f, 2.6f, mix(rod, 0, 0.25f)).on(0, 1, 0, 1, 7, 1, rod);
            b.on(0, 7.8f, 0, 2.4f, 2.4f, 2.4f, on ? 0xFFFFFF : rod);
            b.skin(GRAIN).bright(false).pop();
            if (on) gleam(b, sin(45 + i * 90) * 18, 9, cos(45 + i * 90) * 18, 12, c, 0.8f);
        }
        // small sparks jump
        b.bright(true);
        for (int i = 0; i < (b.rough ? 5 : 12); i++) {
            int s = step * 5 + i * 17;
            float a = rnd(s) * 360, r = 9 + 10 * rnd(s + 1);
            spark(b, sin(a) * r, 26 * rnd(s + 2), cos(a) * r, 0.7f, a, i % 2 == 0 ? 0xFFFFFF : c);
        }
        b.bright(false);
        pool(b, 20, c, 0.2f + 0.25f * rnd(step));
        wall(b, t * 2, 21, 7, c, 0.3f);
    }

    /** What is on the front of a heart: its color, a light and a dark part. The second one is the light and the dark part alone; then the eyes of a hardcore world. */
    private static final String[] HEART_FACE = {".........", ".ba...aa.", ".aaaaaaa.", ".aaaaaaa.", ".aaaaaac.", "..aaaac..", "...acc...", "....c....", "........."}, HEART_LIGHT = {".........", ".bb......", ".b.......", ".........", ".......c.", "......c..", "....cc...", "....c....", "........."},
            HARDCORE_EYES = {"..a...a..", "..aa.aa..", "...a.a...", ".........", "........."};
    /** Lines in the shape of a heart, from small to big. */
    private static final Sprite[] HEART_LINES = new Sprite[16];

    static {
        for (int i = 0; i < HEART_LINES.length; i++) {
            float r = 7 + i;
            HEART_LINES[i] = new Sprite(46).fill((d, a) -> heart(d / r, a) && !heart(d / (r - 1.3f), a) ? 'a' : 0);
        }
    }

    private static boolean heart(float d, float a) {
        float x = -d * sin(a), y = -d * cos(a) + 0.12f, k = x * x + y * y - 1;
        return k * k * k < x * x * y * y * y;
    }

    static void hearts(Brush b, float t, Motion m) {
        // color, light, dark, outline; equal for hearts without an outline
        int[][] kinds = {{0xFF2F5F, 0xFF9DB6, 0xD11B45, 0xFF2F5F}, {0xFF85A8, 0xFFE0EA, 0xF25F8C, 0xFF85A8}, {0x3F8CFF, 0xBFDDFF, 0x2464D8, 0x3F8CFF}, {0x2A2438, 0x9A86F0, 0x17131F, 0x2A2438},
                {0xFF1313, 0xFFC8C8, 0xBB1313, 0x14080A}, {0xFFC21E, 0xFFF6C0, 0xD98A12, 0x241804}, {0x3A3A3A, 0x8A8A8A, 0x262626, 0x0A0A0A}, {0x8A9A2A, 0xDDE88A, 0x646F1C, 0x1A1D08}, {0x7FC8F5, 0xE8FAFF, 0x4F9AD8, 0x10202E},
                {m.color, mix(m.color, 0xFFFFFF, 0.6f), mix(m.color, 0, 0.25f), m.color}, {0xFF1313, 0xFFC8C8, 0xBB1313, 0x14080A}};
        int glow = m.style == 3 || m.style == 6 ? 0x9A7CFF : kinds[m.style % kinds.length][0];
        for (int i = 0; i < (b.rough ? 5 : 9); i++) {
            float p = fract(t * rnd(i, 0.15f, 0.25f) + rnd(i * 3)), a = i * 51.4f + p * 130, r = 13 + 4 * rnd(i + 9), s = (0.34f + 0.2f * rnd(i + 5)) * Math.min(1, 0.4f + p * 3) * (1 + 0.1f * wave(t + i * 0.2f, 1.2f)), old = b.fade(p > 0.7f ? (1 - p) / 0.3f : 1);
            at(b, a, 2 + p * 30, r).turnY(50 * wave(t + i * 0.3f, 0.25f)).turnZ(10 * wave(t + i, 0.4f)).size(s);
            // the red ones come with some pink ones, the ones of the game with all their kinds
            int[] c = kinds[m.style == 0 ? i % 3 == 1 ? 1 : 0 : m.style % kinds.length];
            b.bright(true).skin(SMOOTH);
            b.cube(-2, 2.5f, 0, 3, 1, 2, c[3]).cube(2, 2.5f, 0, 3, 1, 2, c[3]).cube(0, 0.5f, 0, 9, 3, 2, c[3]).cube(0, -1.5f, 0, 7, 1, 2, c[3]).cube(0, -2.5f, 0, 5, 1, 2, c[3]).cube(0, -3.5f, 0, 3, 1, 2, c[3]).cube(0, -4.5f, 0, 1, 1, 2, c[3]);
            for (int k = 0; k < 2 && !b.rough; k++) {
                b.push().turnY(k * 180);
                b.pixels(c[0] == c[3] ? HEART_LIGHT : HEART_FACE, -4.5f, -5, 1.04f, 1, 0, c[0], c[1], c[2]);
                if (m.style == 10) b.pixels(HARDCORE_EYES, -4.5f, -2, 1.1f, 1, 0, 0x14080A);
                b.pop();
            }
            b.skin(GRAIN).bright(false).pop();
            b.unfade(old);
        }
        // two beats, then a pause: hearts run over the ground
        b.bright(true);
        for (int i = 0; i < 2; i++) {
            float p = fract(t * 0.8f - i * 0.22f), old = b.fade(Math.min(1, p * 6) * (1 - p));
            HEART_LINES[Math.min(HEART_LINES.length - 1, (int) (p * HEART_LINES.length))].lay(b, 0.35f + i * 0.08f, 1, glow);
            b.unfade(old);
        }
        b.bright(false);
        wall(b, t, 20, 6, glow, 0.24f);
    }

    /** Radius, height, tilt, speed and size of the five ways around the player. */
    private static final float[][] ORBITS = {{12.5f, 20, 14, 74, 2.6f}, {15.5f, 14, -17, 52, 3.8f}, {18.5f, 17, 9, 37, 3.2f}, {22, 11, -8, 25, 5}, {25.5f, 15, 12, 17, 4.2f}};
    private static final String[] LAND = {".aa..", "aaa.a", ".a..a", "...aa", "..a.."}, STRIPES = {"aaaaa", ".....", "bbbbb", ".....", "aaaaa"}, CRATERS = {".a...", "....a", "..b..", "a....", "...a."},
            SLIME_FACE = {".....", "a...a", ".....", "...a.", "....."}, EYE = {"..a..", ".aba.", "aabaa", ".aba.", "..a.."};

    static void planets(Brush b, float t, Motion m) {
        int[] way = m.palette(new int[]{0xC9A27A, 0x3B8CFF, 0xE2552F, 0xE7B777, 0x9FE3FF}, new int[]{0x7CBD4B, 0xB8453A, 0xDFE1A6, 0, 0}, new int[]{0xFFE27A, 0xDDE4F0, 0, 0, 0}, new int[]{0x73C262, 0xFF8A2E, 0x73C262, 0xFFE14A, 0x73C262},
                new int[]{0x2BB59A, 0x7BE08C, 0x2BB59A, 0x7BE08C, 0x2BB59A}, new int[]{m.color, m.color, m.color, m.color, m.color});
        for (int i = 0; i < ORBITS.length; i++) {
            float[] o = ORBITS[i];
            // the three worlds, and sun and moon, share one way each
            int kind = m.style;
            if (kind == 1 && i > 2 || kind == 2 && i > 1) break;
            float r = kind == 1 ? 21 : kind == 2 ? 22 : o[0], y = kind == 1 ? 13 : kind == 2 ? 17 : o[1], tilt = kind == 1 ? 10 : kind == 2 ? 38 : o[2], speed = kind == 1 ? 26 : kind == 2 ? 24 : o[3];
            float first = kind == 1 ? i * 120 : kind == 2 ? i * 180 : i * 80;
            b.push().move(0, y, 0).turnX(tilt).turnZ(tilt * 0.6f).bright(true);
            int dots = b.rough ? 9 : 18;
            if (kind != 1 && kind != 2 || i == 0) for (int k = 0; k < dots; k++) {
                b.push().turnY(360f * k / dots).move(0, 0, r).turnX(-90);
                b.pic(SMOOTH, 1.8f, 0.35f, alpha(way[i], 0.6f));
                b.pop();
            }
            b.bright(false).turnY(t * speed + first).move(0, 0, r);
            // upright again, so that the worlds do not stand crooked
            if (kind == 1 || kind == 2) b.turnY(-t * speed - first).turnZ(-tilt * 0.6f).turnX(-tilt).turnY(t * (kind == 1 ? 30 : speed) + first);
            else b.turnY(t * 60).turnX(18);
            world(b, t, i, kind, o[4], way[i]);
            b.pop();
        }
        for (int i = 0; i < (b.rough ? 4 : 10); i++) Props.glint(b, sin(i * 137) * (13 + 11 * rnd(i)), 3 + 32 * rnd(i + 5), cos(i * 137) * (13 + 11 * rnd(i)), 2.6f, t, i + 200, 0xDDE8FF);
        pool(b, 18, m.style == 5 ? m.color : m.style == 4 ? 0x2BB59A : 0xFFD88A, 0.3f);
    }

    private static void world(Brush b, float t, int i, int kind, float s, int color) {
        switch (kind) {
            case 1 -> {
                // a piece of each dimension
                b.skin(GRAIN).cube(0, 0, 0, 6, i == 0 ? 0x8A6241 : i == 1 ? 0x7A2F2B : 0xDFE1A6);
                if (i == 0) {
                    b.cube(0, 2.4f, 0, 6.2f, 1.6f, 6.2f, color);
                    b.on(1.2f, 3.2f, -0.8f, 0.9f, 2.2f, 0.9f, 0x6A4B22).on(1.2f, 4.8f, -0.8f, 3.2f, 1.6f, 3.2f, 0x4F9A3A).on(1.2f, 6.4f, -0.8f, 1.8f, 1, 1.8f, 0x5DAE45);
                } else if (i == 1) {
                    b.bright(true).cube(-0.9f, 2.6f, 0.8f, 2.6f, 1, 2.6f, 0xFF9A2E);
                    fire(b, 1.6f, 2.9f, -1.4f, 1.6f, 3.6f, 3, t, 9, FIRE);
                } else {
                    b.on(-1.4f, 3, -1, 1.7f, 3.2f, 1.7f, 0x1B1026);
                    b.push().move(-1.4f, 7.4f, -1).turnY(t * 90).turnX(45).skin(GEM).bright(true);
                    b.cube(0, 0, 0, 1.4f, 0xFF8AE6);
                    b.pop().skin(GRAIN).bright(false);
                }
                for (int k = 0; k < 4 && !b.rough; k++) {
                    b.push().turnY(k * 90);
                    b.pixels(CRATERS, -3, -3, 3.03f, 1.05f, 0, i == 0 ? 0x6F4C30 : i == 1 ? 0x5C1F1E : 0xC6C88A, i == 0 ? 0x9A9A9A : i == 1 ? 0xFF9A2E : 0xF2F3C8);
                    b.pop();
                }
            }
            case 2 -> {
                b.bright(true).skin(SMOOTH).cube(0, 0, 0, 6, 6, 1.6f, color);
                b.cube(0, 0, 0, 4.4f, 4.4f, 1.9f, i == 0 ? 0xFFFBE0 : 0xEFF3FA);
                if (i == 1) for (int k = 0; k < 2; k++) {
                    b.push().turnY(k * 180);
                    b.pixels(CRATERS, -2.2f, -2.2f, 0.98f, 0.88f, 0, 0xC3CCDC, 0xC3CCDC);
                    b.pop();
                }
                b.bright(false).skin(GRAIN);
                gleam(b, 0, 0, 0, i == 0 ? 20 : 13, i == 0 ? 0xFFD23C : 0xAFC4F0, 0.6f);
            }
            case 3 -> {
                boolean magma = color == 0xFF8A2E;
                b.push().size(1 + 0.08f * wave(t + i * 0.3f, 0.8f), 1 - 0.08f * wave(t + i * 0.3f, 0.8f), 1 + 0.08f * wave(t + i * 0.3f, 0.8f)).skin(SMOOTH);
                b.cube(0, 0, 0, s * 0.72f, magma ? 0xFF8A2E : mix(color, 0, 0.3f)).cube(0, 0, 0, s * 1.2f, magma ? 0x4A1410 : alpha(color, 0.55f));
                b.pixels(SLIME_FACE, -s * 0.6f, -s * 0.6f, s * 0.6f + 0.03f, s * 0.24f, 0, magma ? 0xFFD23C : 0x1E3A18);
                b.pop().skin(GRAIN);
            }
            default -> {
                boolean eye = kind == 4 && i % 2 == 1;
                int[] land = {0x9A7550, 0x3FCB6B, 0xA8341C, 0xC98550, 0x5DB4E8};
                int base = kind == 5 ? mix(color, 0, 0.1f * i) : kind == 4 ? eye ? 0x4C9E63 : 0x14695C : color, spot = kind == 5 ? mix(color, 0xFFFFFF, 0.4f) : kind == 4 ? eye ? 0xB9F27C : 0x37C9AC : land[i];
                float w = s * 0.7f, out = s * 1.24f;
                b.skin(kind == 4 ? GEM : GRAIN).bright(true);
                b.cube(0, 0, 0, s, base).cube(0, 0, 0, out, w, w, base).cube(0, 0, 0, w, out, w, base).cube(0, 0, 0, w, w, out, base);
                String[] map = kind == 4 ? eye ? EYE : CRATERS : i == 1 ? LAND : i == 2 ? CRATERS : STRIPES;
                for (int k = 0; k < 4 && !b.rough; k++) {
                    b.push().turnY(k * 90);
                    b.pixels(map, -w / 2, -w / 2, out / 2 + 0.02f, w / 5, 0, spot, eye ? 0x14261C : mix(spot, 0xFFFFFF, 0.35f));
                    b.pop();
                }
                b.skin(GRAIN);
                if (i == 3 && kind != 4) {
                    b.turnX(16);
                    SATURN.lay(b, 0, 0.78f, kind == 5 ? mix(color, 0xFFFFFF, 0.5f) : 0xF3DCAE, kind == 5 ? color : 0xD9B783);
                } else if (i == 1 && kind != 4) b.turnY(t * 160).move(0, 0.6f, 4).cube(0, 0, 0, 1, 0xDDDDDD);
                b.bright(false);
            }
        }
    }

    private static final Sprite SATURN = new Sprite(18).ring(6, 7.6f, 'a').ring(7.6f, 9.2f, 'b');

    /** A face on the dance floor, eight by eight like the one of the creeper. */
    private static final String[] FLOOR_FACE = {"........", ".aa..aa.", ".aa..aa.", "...aa...", "..aaaa..", "..aaaa..", "..a..a..", "........"};

    /** A dance floor that changes its colors with the beat, with bars of sound around it. */
    static void disco(Brush b, float t, Motion m) {
        // 128 beats a minute
        float beat = t * 2.13f, kick = (1 - fract(beat)) * (1 - fract(beat));
        int step = (int) beat, size = 8;
        float s = 4.5f, edge = size * s / 2;
        b.bright(true);
        for (int i = 0; i < size * size; i++) {
            int x = i % size, z = i / size;
            float p = fract((step % 2 == 0 ? x + z : Math.abs(x - 3.5f) + Math.abs(z - 3.5f)) * 0.125f + step * 0.27f), on = 0.35f + 0.5f * rnd(i * 7 + step * 13) * (0.4f + 0.6f * kick);
            int c = floor(m, p, x, z, t);
            if (m.style == 5) on = FLOOR_FACE[z].charAt(x) == 'a' ? 0.95f : 0.35f + 0.25f * kick;
            b.push().move(-edge + (x + 0.5f) * s, 0.3f, -edge + (z + 0.5f) * s).turnX(-90);
            b.pic(SMOOTH, s - 0.5f, s - 0.5f, alpha(mix(c, 0xFFFFFF, 0.25f * kick), on));
            b.pop();
        }
        b.skin(SMOOTH);
        int bars = b.rough ? 4 : 8;
        for (int side = 0; side < 4; side++) for (int i = 0; i < bars; i++) {
            int k = side * bars + i;
            // whole pixels, like the lamps of a real one
            float h = 1 + Math.round(7 * (0.3f + 0.7f * kick) * noise(t * 5 + k * 0.7f, k % 9));
            int c = floor(m, k / (4f * bars) + t * 0.08f, k % 8, 0, t);
            b.push().turnY(side * 90).move(-edge + (i + 0.5f) * size * s / bars, 0.2f, edge + 1);
            b.on(0, 0, 0, size * s / bars - 1.2f, h, 1, mix(c, 0xFFFFFF, 0.12f));
            b.pop();
        }
        // spotlights in the corners
        b.bright(false).light(true);
        for (int i = 0; i < 4; i++) {
            int c = floor(m, i * 0.25f + step * 0.1f, i * 2, 1, t), low = alpha(c, 0.4f), none = 0x01000000 | c;
            b.push().turnY(45 + i * 90).move(0, 0.4f, 24).turnX(-24 + 16 * wave(t + i * 0.6f, 0.27f)).turnZ(22 * wave(t + i * 0.9f, 0.21f));
            b.tube(4, 0, 0.7f, low, 30, 3.4f, none);
            b.pop();
        }
        b.light(false).skin(GRAIN);
    }

    /** Color of the dance floor: p goes from 0 to 1 through all of its colors. */
    private static int floor(Motion m, float p, int x, int z, float t) {
        float w = 0.5f + 0.5f * wave(p, 1);
        return switch (m.style) {
            case 1 -> mix(0xFF2FA0, 0x22D8FF, w);
            case 2 -> mix(0xFF3A1E, 0xFFD23C, w);
            case 3 -> mix(0x2F6BFF, 0xD8F6FF, w);
            case 4 -> mix(mix(m.color, 0, 0.45f), mix(m.color, 0xFFFFFF, 0.35f), w);
            case 5 -> z > 0 && FLOOR_FACE[z % 8].charAt(x) == 'a' ? 0x14210F : mix(0x3F9A34, 0x8BE07A, w);
            case 6 -> w > 0.5f ? 0xF4F6FA : 0x30343E;
            default -> hue(p);
        };
    }

    /** The lines of a chip, with a lamp at the end of each. */
    private static final Sprite CHIP = new Sprite(46);

    static {
        for (int side = 0; side < 4; side++) for (int i = 0; i < 4; i++) {
            float u = -6 + i * 4, v = i == 0 || i == 3 ? 13 : 17, far = u * (i == 0 || i == 3 ? 1.9f : 1.6f);
            chip(side, u, 9, u, v - 3, 'a');
            chip(side, u, v - 3, far, v, 'a');
            chip(side, far, v, far, 20, 'a');
            for (int k = 0; k < 2; k++) chip(side, far - 0.5f, 20 + k, far + 0.5f, 20 + k, 'b');
        }
        CHIP.star(4, 1, 12, 45, 'a');
    }

    /** A line on one of the four sides of the chip: u along the side, v away from the middle. */
    private static void chip(int side, float u0, float v0, float u1, float v1, char c) {
        float s = side == 0 || side == 3 ? 1 : -1;
        if (side % 2 == 0) CHIP.line(u0 * s, v0 * s, u1 * s, v1 * s, c);
        else CHIP.line(v0 * s, u0 * s, v1 * s, u1 * s, c);
    }

    /** Zeros and ones rain down on a chip. */
    static void matrix(Brush b, float t, Motion m) {
        int c = m.pick(0x35F06A, m.color, 0x3FA8FF, 0xFF3A3A, 0xFFC93A, 0xB98CFF), l = mix(c, 0xFFFFFF, 0.85f);
        boolean runes = m.style == 5;
        int n = b.rough ? 7 : runes ? 9 : 15, length = runes ? 5 : 9;
        float high = runes ? 4 : 2.3f, pulse = fract(t * 0.5f) * 26;
        b.bright(true);
        CHIP.lay(b, 0.35f, 1, (letter, x, y) -> {
            float on = Math.max(0, 1 - Math.abs((float) Math.hypot(x, y) - pulse) / 5);
            return alpha(mix(mix(c, 0, 0.35f), l, on), letter == 1 ? 1 : 0.55f + 0.45f * on);
        });
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n, r = 13 + 5 * rnd(i + 4), speed = rnd(i, 13, 25), head = 40 - fract(t * speed / 60 + rnd(i * 3)) * 62;
            at(b, a, 0, r);
            for (int k = 0; k < length; k++) {
                float y = (float) Math.floor(head / high) * high + k * high;
                if (y < 0.5f || y > 36) continue;
                int sign = (int) (rnd((int) (y / high) * 13 + i * 7 + (int) (t * 4 + k * 0.4f)) * 8), color = alpha(k == 0 ? l : c, k == 0 ? 1 : 0.95f - k * 0.85f / length);
                if (runes) {
                    b.push().move(0, y, 0);
                    LETTERS[sign].stand(b, 0.62f, color);
                    b.pop();
                } else b.pic(sign > 3 ? ONE : ZERO, -0.8f, y, 1.5f, 2.1f, 0, color);
            }
            b.pop();
        }
        b.bright(false);
        wall(b, t, 21, 6, c, 0.26f);
    }

    /** Pictures of a whirl with a hole in the middle, each one a little further turned than the one before. */
    private static final Sprite[] WHIRL = new Sprite[8];

    static {
        for (int i = 0; i < WHIRL.length; i++) {
            float turn = i / (float) WHIRL.length;
            WHIRL[i] = new Sprite(46).fill((d, a) -> {
                if (d < 7) return 'e';
                if (d < 8.2f) return 'd';
                float arm = fract(a / 180 + 1.5f * (float) Math.log(d) + turn), wide = 1 - part(d, 8, 23) * 0.75f;
                return d >= 23 || arm > 0.72f * wide ? 0 : arm < 0.2f * wide ? 'a' : arm < 0.46f * wide ? 'b' : 'c';
            });
        }
    }

    /** Pulls in light and small blocks. */
    static void hole(Brush b, float t, Motion m) {
        // three tones of the whirl from light to dark, then its inner edge
        int[] c = m.palette(new int[]{0xE7A8FF, 0x9A4DF0, 0x4A1F96, 0xFFE9FF}, new int[]{0xFFE9A8, 0xFF9A2E, 0xB3401A, 0xFFFBE8}, new int[]{0x9FF6E4, 0x2BB59A, 0x14594E, 0xE8FFF8}, new int[]{0xC8E8FF, 0x4F8CFF, 0x1F3C9E, 0xFFFFFF},
                new int[]{0xFFA3B0, 0xE02A44, 0x6E0F24, 0xFFE8EC}, new int[]{mix(m.color, 0xFFFFFF, 0.6f), m.color, mix(m.color, 0, 0.5f), 0xFFFFFF});
        b.bright(true);
        if (b.rough) {
            b.push().turnY(-t * 60).flat(SWIRL, 0.35f, 44, c[1]);
            b.pop().skin(SMOOTH).disc(8, 0.6f, 0, 0xFF000004, 8, 0xFF000004);
        } else WHIRL[(int) (t * 9) % WHIRL.length].lay(b, 0.35f, 1, c[0], c[1], alpha(c[2], 0.85f), c[3], 0x05030A);
        for (int i = b.rough ? 14 : 0; i < 24; i++) {
            float p = fract(t * rnd(i, 0.22f, 0.4f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * p * 520, r = lerp(23, 4, p), y = lerp(18 * rnd(i * 7), 0.6f, smooth(p)), old = b.fade(Math.min(1, p * 4) * Math.min(1, (1 - p) * 5));
            spark(b, sin(a) * r, y, cos(a) * r, 0.6f + 0.7f * rnd(i + 2), a, mix(c[1], c[3], p));
            b.unfade(old);
        }
        b.bright(false);
        for (int i = 0; i < (b.rough ? 0 : 7); i++) {
            // small blocks get smaller until they are gone
            float p = fract(t * 0.13f + i / 7f), a = i * 137 + p * p * 700, r = lerp(23, 5, p), s = 2.6f * Math.min(1, p * 6) * (1 - p * p * 0.85f);
            at(b, a, lerp(3 + 12 * rnd(i + 5), 0.8f, smooth(p)), r).turnX(t * 80 + i * 40).turnZ(t * 60).size(s);
            boolean grass = i % 3 == 0;
            b.cube(0, 0, 0, 1, grass ? 0x8A6241 : BLOCKS[i]);
            if (grass) b.cube(0, 0.36f, 0, 1.06f, 0.36f, 1.06f, 0x7CBD4B);
            b.pop();
        }
        wall(b, t, 22, 9, c[1], 0.28f);
    }

    /** Stone, oak, sandstone, bricks. */
    private static final int[] BLOCKS = {0, 0x8C8C8C, 0xB8945F, 0, 0xE0D3A0, 0x9A5A48, 0};

    /** The light and the dark edge of a storage block. */
    private static final String[] STORAGE = {"aaaaaaaa", "a......b", "a......b", "a......b", "a......b", "a......b", "a......b", "bbbbbbbb"};

    /** A treasure around the feet, and more of it falls from above. */
    static void money(Brush b, float t, Motion m) {
        // ingots, their storage block, its light and dark edge, light on the ground
        int[] c = m.palette(new int[]{0xFFC93A, 0xF9D849, 0xFFF9B0, 0xD9962A, 0xFFC02E}, new int[]{0x2FD36A, 0x2ACB5E, 0xA8F7C2, 0x0E8A3A, 0x3FF07F}, new int[]{0x5BE3D8, 0x62ECE0, 0xE0FFFC, 0x22A7A0, 0x5FF0E4},
                new int[]{0x4D494D, 0x474246, 0x7D777D, 0x2B262B, 0xB06BFF}, new int[]{0xE2E2E2, 0xDADADA, 0xFFFFFF, 0x9A9A9A, 0xE8F2FF}, new int[]{0xE58355, 0xD97A4E, 0xFFC09A, 0x9C4A2C, 0xFF9A5A});
        for (int i = 0; i < (b.rough ? 10 : 22); i++) {
            float p = fract(t * rnd(i, 0.28f, 0.42f) + rnd(i * 3)), a = i * 137.5f, r = 11 + 8 * rnd(i + 9), old = b.fade(Math.min(1, Math.min(p * 6, (1 - p) * 8)));
            at(b, a, 37 - 36 * p, r).turnY(t * 210 + i * 60).turnX(20);
            // the first style is a mix of everything, the others are of one kind
            loot(b, m.style == 0 ? i % 5 : m.style == 1 ? 1 : m.style == 2 ? 2 : i % 3 == 1 ? 3 : 0, t, i, c);
            b.pop();
            b.unfade(old);
        }
        int n = b.rough ? 7 : 11;
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n, r = 13.5f + 3 * rnd(i + 40);
            at(b, a, 0, r).turnY(rnd(i) * 180);
            if (i % 3 == 1) block(b, 4.6f, c);
            else {
                ingot(b, c[0]);
                if (i % 3 == 0) {
                    b.move(0.4f, 1.4f, 0).turnY(40);
                    ingot(b, mix(c[0], 0xFFFFFF, 0.15f));
                }
            }
            b.pop();
            Props.glint(b, sin(a) * r, 3.4f, cos(a) * r, 3.4f, t, i + 300, 0xFFFFFF);
        }
        wall(b, t, 20, 6, c[4], 0.26f);
        pool(b, 20, c[4], 0.25f);
    }

    private static void ingot(Brush b, int color) {
        b.skin(METAL).taper(0, 0, 0, 4.4f, 2.4f, 1.4f, 3.5f, 1.6f, color);
        b.skin(GRAIN);
    }

    /** A storage block with edges; c holds its color, the light and the dark edge from the second place on. */
    static void block(Brush b, float s, int[] c) {
        b.skin(METAL).on(0, 0, 0, s, s, s, c[1]);
        for (int k = 0; k < 4 && !b.rough; k++) {
            b.push().turnY(k * 90);
            b.pixels(STORAGE, -s / 2, 0, s / 2 + 0.03f, s / 8, 0, c[2], c[3]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** One thing that falls down: ingot, emerald, diamond, coin or banknote. */
    private static void loot(Brush b, int kind, float t, int i, int[] c) {
        b.bright(true);
        switch (kind) {
            case 0 -> ingot(b.size(0.8f), c[0]);
            case 1 -> b.skin(GEM).cube(0, 0, 0, 1.3f, 2.8f, 1, 0x7FF0A5).cube(0, 0, 0, 2.2f, 1.8f, 0.8f, 0x2FD36A).skin(GRAIN);
            case 2 -> {
                b.skin(GEM).taper(0, 0, 0, 2.6f, 2.6f, 0.9f, 1.5f, 1.5f, 0xB5FFF8);
                b.push().turnX(180);
                b.taper(0, 0, 0, 2.6f, 2.6f, 1.9f, 0, 0, 0x4FE0D6);
                b.pop().skin(GRAIN);
            }
            case 3 -> b.skin(METAL).cube(0, 0, 0, 3, 1.8f, 0.5f, c[0]).cube(0, 0, 0, 1.8f, 3, 0.48f, c[0]).cube(0, 0, 0, 0.6f, 1.6f, 0.7f, c[3]).skin(GRAIN);
            default -> {
                b.turnX(50 * wave(t + i, 0.7f)).turnZ(40);
                b.pic(MONEY, 5, 2.9f, 0xFFFFFF);
            }
        }
        b.bright(false);
    }

    /** A sword like the ones of the game, pointing up: its edges, and the bands around its grip. */
    private static final String[] BLADE = {".b.", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b", "a.b"};

    static void swords(Brush b, float t, Motion m) {
        // blade, light edge, dark edge, guard, grip
        int c = m.color;
        int[] p = m.palette(new int[]{mix(c, 0xFFFFFF, 0.35f), mix(c, 0xFFFFFF, 0.8f), c, mix(c, 0, 0.2f), mix(c, 0, 0.5f), c}, new int[]{0xD8D8D8, 0xFFFFFF, 0x8E8E8E, 0x6B6B6B, 0x6A4B22, 0xE8F2FF},
                new int[]{0xFCEB5A, 0xFFFDC8, 0xD9962A, 0xB26411, 0x6A4B22, 0xFFD23C}, new int[]{0x4AEDD9, 0xCFFFF6, 0x1AAAA7, 0x127D78, 0x6A4B22, 0x4AEDD9}, new int[]{0x4D494D, 0x8A858A, 0x2B262B, 0x1D191D, 0x4A2F2A, 0xB06BFF},
                new int[]{0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0x4A5060, 0x2A2E3A, 0xFF3D3D}, new int[]{0xFFC4DD, 0xFFF0F7, 0xF48FB9, 0x8A4A5E, 0x5A3340, 0xFFA3CB});
        boolean spirit = m.style == 0, laser = m.style == 5;
        int n = b.rough ? 5 : 7, glow = p[5];
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n + t * 48, y = 14 + 1.4f * wave(t + i * 0.3f, 0.4f), shine = fract(t * 0.6f - i / (float) n);
            if (laser) glow = i % 2 == 0 ? 0xFF3D3D : 0x3D9BFF;
            // they lean out when you run; the point looks down
            at(b, a, y + 6.5f, 16.5f).turnX(-6 - 12 * m.speed).turnY(90).turnZ(180).skin(METAL).bright(spirit || laser);
            if (laser) {
                b.skin(SMOOTH).on(0, 1, 0, 0.9f, 13, 0.9f, 0xFFFFFF);
                b.light(true).on(0, 0.7f, 0, 2.2f, 13.9f, 2.2f, alpha(glow, 0.6f)).light(false).bright(false);
            } else {
                b.box(-1.5f, 1, -0.5f, 3, 11, 1, p[0]).box(-0.5f, 12, -0.5f, 1, 1.5f, 1, p[0]);
                for (int s = 0; s < 2 && !b.rough; s++) {
                    b.push().turnY(s * 180).bright(true);
                    b.pixels(BLADE, -1.5f, 1, 0.53f, 1, 0, s == 0 ? p[1] : p[2], s == 0 ? p[2] : p[1]);
                    if (shine < 1) b.pixels(SHINE, -1.5f, 1 + shine * 10, 0.56f, 1, 0, alpha(0xFFFFFF, 0.85f * hill(shine)));
                    b.bright(spirit).pop();
                }
            }
            b.skin(METAL).box(-3.5f, 0, -0.8f, 7, 1.2f, 1.6f, p[3]).box(-0.7f, -4, -0.5f, 1.4f, 4, 1, p[4]).box(-1.1f, -5.2f, -0.7f, 2.2f, 1.3f, 1.4f, p[3]);
            b.skin(GRAIN).bright(false).pop();
            // a light on the ground under its point
            at(b, a, 0.4f, 16.5f).bright(true);
            b.flat(SMOOTH, 0, 2.4f, alpha(glow, 0.9f));
            b.bright(false).pop();
        }
        b.bright(true);
        ring(b, 0.35f, 21, alpha(p[5], 0.9f));
        ring(b, 0.35f, 12, alpha(p[5], 0.6f));
        b.bright(false);
        if (m.style == 6) petals(b, t, b.rough ? 6 : 14, 0xFFA9CB, 0xFFDCE9, 80);
        else rise(b, t, 12, 10, 18, 24, 0.7f, p[5], 0xFFFFFF, 80);
        wall(b, t, 21, 6, p[5], 0.28f);
    }

    private static final String[] SHINE = {"aaa", "aaa"};

    /** Petals or leaves that a wind carries down around the body. */
    private static void petals(Brush b, float t, int n, int c1, int c2, int seed) {
        b.bright(true);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.12f, 0.2f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + p * 150, r = 14 + 5 * rnd(seed + i * 7), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, 34 - p * 34, cos(a) * r).turnY(a + t * 90).turnX(60 * sin(t * 160 + i * 70)).turnZ(i * 70);
            b.pic(PETAL, 1.8f, 1.8f, i % 2 == 0 ? c1 : c2);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** Three rings turn around the body, and a light runs along each of them. */
    static void rings(Brush b, float t, Motion m) {
        int c = m.color, n = b.rough ? 12 : 20;
        // the ring, its light, the light on the ground
        int[] p = m.palette(null, new int[]{mix(c, 0, 0.4f), mix(c, 0xFFFFFF, 0.6f), c}, new int[]{0xD9962A, 0xFFFDC8, 0xFFC93A}, new int[]{0x5A0E0E, 0xFF3A24, 0xFF2A1A}, new int[]{0x2C1746, 0xEBA6FF, 0xB44CF0},
                new int[]{0x4A5668, 0x9FF4FF, 0x4FC8FF}, new int[]{0x4F8C78, 0xFFB58A, 0xE58355});
        boolean atom = m.style == 5;
        b.push().move(0, 17.5f, 0).skin(m.style == 2 || m.style == 6 ? METAL : SMOOTH);
        for (int i = 0; i < 3; i++) {
            float r = 15.4f + i * 1.6f;
            int base = p != null ? p[0] : mix(hue(i / 3f + t * 0.06f), 0x101018, 0.3f), light = p != null ? p[1] : mix(hue(i / 3f + t * 0.06f), 0xFFFFFF, 0.75f);
            b.push();
            if (atom) b.turnY(i * 60 + t * 14).turnX(58);
            else b.turnY(i * 60 + t * 22).turnX(t * (48 + i * 17) + i * 60).turnZ(t * 25);
            for (int k = 0; k < n; k++) {
                float shine = fract(k / (float) n - t * 0.5f);
                shine *= shine * shine;
                b.push().turnY(360f * k / n).move(0, 0, r).bright(m.style != 2 && m.style != 6 || shine > 0.2f);
                b.cube(0, 0, 0, r * 0.3f, 0.6f + 0.5f * shine, 0.6f + 0.5f * shine, mix(base, light, shine * 1.2f));
                b.pop();
            }
            // the light has a head
            b.push().turnY(360 * fract(t * 0.5f)).move(0, 0, r).bright(true);
            b.cube(0, 0, 0, atom ? 2.6f : 1.9f, light);
            b.bright(false).pop().pop();
        }
        b.skin(GRAIN).pop();
        b.bright(true);
        int g = p != null ? p[2] : hue(t * 0.06f);
        ring(b, 0.35f, 14, alpha(g, 0.8f));
        b.bright(false);
        pool(b, 17, g, 0.35f);
    }

    // ---------- force field ----------

    private static final Sprite HEXAGON = new Sprite("..aaaaa..", ".a.....a.", ".a.....a.", "a.......a", "a.......a", "a.......a", ".a.....a.", ".a.....a.", "..aaaaa.."),
            PANE = new Sprite("aaaaaaaa", "a.b....a", "ab.....a", "a......a", "a......a", "a.....ba", "a....b.a", "aaaaaaaa");
    /** Rows of plates from the bottom to the top: how many degrees up, and how many plates. */
    private static final int[][] SHELL = {{-48, 8}, {-24, 11}, {0, 12}, {24, 11}, {48, 7}};

    /** A ball out of thin plates. Now and then something hits it, and light runs over them. */
    static void shield(Brush b, float t, Motion m) {
        int c = m.pick(m.color, 0x3FA8FF, 0xFF4A3A, 0xB44CF0, 0xCFEFFF, 0x2FA8FF, 0x5FB8FF), l = mix(c, 0xFFFFFF, 0.55f), hit = (int) (t / 1.7f);
        // where the last hit was, and how long ago
        float since = fract(t / 1.7f) * 1.7f, ha = rnd(hit) * 360, hy = rnd(hit + 5) * 1.1f - 0.5f, hq = (float) Math.sqrt(1 - hy * hy);
        for (int row = 0; row < (m.style == 5 ? 0 : SHELL.length); row++) for (int i = 0; i < SHELL[row][1]; i++) {
            if ((b.rough || m.style == 6) && (i + row) % 2 == 0) continue;
            float up = SHELL[row][0], a = 360f * (i + row % 2 * 0.5f) / SHELL[row][1] + t * 6, y = sin(up);
            float far = (float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, cos(up) * hq * cos(a - ha) + y * hy))));
            float ring = Math.max(0, 1 - Math.abs(far - since * 150) / 28) * Math.max(0, 1 - since / 1.3f), calm = 0.24f + 0.1f * wave(t * 0.5f - y * 0.8f, 0.7f) + 0.08f * m.speed;
            // thinner towards the top, so that the view is free
            float on = (calm + 0.76f * ring) * (1 - 0.65f * part(y, 0.1f, 0.8f));
            b.push().move(0, 16.5f, 0).turnY(a).turnX(-up).move(0, 0, 20.5f - 0.8f * ring).light(true);
            (m.style == 4 ? PANE : HEXAGON).hang(b, 0.95f, alpha(mix(c, l, ring), on), alpha(0xFFFFFF, on));
            if (ring > 0.1f) b.pic(SMOOTH, 6.4f, 6.4f, alpha(c, 0.4f * ring));
            b.light(false).pop();
        }
        if (m.style == 5) border(b, t, c);
        else if (since < 0.5f) gleam(b, sin(ha) * hq * 20, 16.5f + hy * 20, cos(ha) * hq * 20, 16 * (1 - since * 2), l, 1 - since * 2);
        // sparks run over the ball like over a charged creeper
        for (int i = 0; i < (m.style == 6 ? b.rough ? 2 : 4 : 0); i++) {
            int seed = (int) (t * 3 + i * 0.25f) * 7 + i;
            float a = rnd(seed) * 360, y0 = 2 + 12 * rnd(seed + 1), y1 = y0 + 7 + 7 * rnd(seed + 2), e = a + 50;
            bolt(b, sin(a) * 18, y0, cos(a) * 18, sin(e) * 18, y1, cos(e) * 18, 4, 0.35f, seed, c);
        }
        b.bright(true);
        if (m.style != 5) ring(b, 0.35f, 16, alpha(c, 0.85f));
        b.bright(false);
        wall(b, t, 16, 5, c, 0.28f);
    }

    /** The border of the world: steps of light that wander up on four sides. */
    private static void border(Brush b, float t, int c) {
        float s = 4.6f, edge = s * 4.5f;
        int step = (int) (t * 4);
        b.light(true);
        for (int k = 0; k < 4 * 9 * 6; k++) {
            int side = k % 4, i = k / 4 % 9, j = k / 36;
            if (Math.floorMod(i + j - step, 4) > 1 || b.rough && j > 2) continue;
            b.push().turnY(side * 90).move(-edge + i * s, 0.2f + j * s, edge).pic(SMOOTH, 0, 0, s, s, 0, alpha(c, 0.42f * (1 - j / 6f))).pop();
        }
        b.light(false);
    }

    // ---------- clock ----------

    private static final Sprite RIM = new Sprite(46).fill((d, a) -> d < 18.6f || d >= 23 ? 0 : d < 19.6f || d >= 22 ? 'b' : Math.abs((a + 15) % 30 - 15) * d < 57 ? 'c' : 'a'), FAR_RIM = new Sprite(46).ring(19, 22.5f, 'a');
    /** The face of the clock in the game, half day and half night, in all the ways it can be turned. */
    private static final Sprite[] DIALS = new Sprite[24];
    private static final Sprite COMPASS = new Sprite(38).fill((d, a) -> d >= 18.7f ? 0 : d >= 17 ? 'b' : 'a').stamp(new Sprite("c..c", "cc.c", "c.cc", "c..c", "c..c"), 0, 12).stamp(new Sprite("ccc", "c..", "cc.", "c..", "ccc"), 12, 0)
            .stamp(new Sprite("ccc", "c..", "ccc", "..c", "ccc"), 0, -12).stamp(new Sprite("c...c", "c...c", "c.c.c", "cc.cc", "c...c"), -12, 0);

    static {
        for (int i = 0; i < DIALS.length; i++) {
            float turn = 360f * i / DIALS.length;
            int sx = Math.round(sin(turn) * 11), sy = Math.round(cos(turn) * 11);
            DIALS[i] = new Sprite(38).fill((d, a) -> {
                if (d >= 18.7f) return 0;
                float x = sin(a) * d, y = cos(a) * d;
                if (Math.max(Math.abs(x - sx), Math.abs(y - sy)) < 3) return 'c';
                if (Math.max(Math.abs(x + sx), Math.abs(y + sy)) < 2.6f) return 'd';
                return cos(a - turn) > 0 ? 'a' : rnd((int) (x + 40) * 50 + (int) (y + 40)) > 0.97f ? 'e' : 'b';
            });
        }
    }

    /** A big clock on the ground and small cog wheels in the air. Two styles are a compass. */
    static void clock(Brush b, float t, Motion m) {
        // rim: normal, dark, marks; face: day, night, sun, moon, stars; the hands
        int[] c = m.palette(new int[]{0xF5C542, 0xB8801E, 0xFFF6C4, 0x6FA8F5, 0x1C2350, 0xFFE04A, 0xE8ECF5, 0xB8C4F0, 0xFFF0BE, 0xFF5A3C}, new int[]{0xD97A4E, 0x8F4A2C, 0xFFD0AE, 0x6FC0AC, 0x24423E, 0xFFC27A, 0xDDEFE6, 0x9AD0BE, 0xFFE0C8, 0x6FF0C8},
                new int[]{0xC4C8D0, 0x6A6F7A, 0xFFFFFF, 0x4A4E5A, 0x33363F, 0xDCE0E8, 0, 0, 0xF0F2F6, 0xE23A2E}, new int[]{0x32485A, 0x16222E, 0x4FE8E0, 0x10303A, 0x0B1C24, 0x4FE8E0, 0, 0, 0x2A8A94, 0x7FFFF6},
                new int[]{0xDCDCDC, 0x8E9096, 0xFFFFFF, 0x9FB4C8, 0x2C323C, 0xFFF6D8, 0xF4F6FA, 0xB0B8C4, 0xFFFFFF, 0xFF5A3C}, new int[]{0x4D494D, 0x2A272B, 0xC79BFF, 0x6A4A8E, 0x17121F, 0xE8A0FF, 0xCFC4DC, 0x9A7CC8, 0xD8C4F0, 0xB06BFF},
                new int[]{m.color, mix(m.color, 0, 0.4f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.35f), mix(m.color, 0, 0.75f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.7f), m.color, 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.5f)});
        boolean needle = m.style == 2 || m.style == 3;
        b.bright(true);
        if (needle) COMPASS.lay(b, 0.3f, 1, c[3], c[4], c[5]);
        else DIALS[(int) (t * 0.5f) % DIALS.length].lay(b, 0.3f, 1, c[3], c[4], c[5], c[6], c[7]);
        (b.rough ? FAR_RIM : RIM).lay(b, 0.38f, 1, c[0], c[1], c[2]);
        b.skin(SMOOTH);
        if (needle) b.push().turnY(t * 14 + 50 * wave(t, 0.31f) + 16 * wave(t, 0.83f)).box(-1, 0.5f, 0, 2, 0.4f, 16, c[9]).box(-1, 0.5f, -16, 2, 0.4f, 16, c[8]).pop();
        else {
            // the hands jump like in a real clock
            float tick = (float) Math.floor(t * 2) + back(fract(t * 2) * 3.2f);
            b.push().turnY(-tick * 6).box(-0.5f, 0.9f, -4, 1, 0.3f, 22, c[9]).pop().push().turnY(-t * 24).box(-1, 0.7f, -2, 2, 0.3f, 17, c[8]).pop().push().turnY(-t * 2 - 60).box(-1.5f, 0.5f, -2, 3, 0.3f, 12, c[8]).pop();
        }
        b.bright(false);
        for (int i = 0; i < (b.rough ? 3 : 5); i++) {
            at(b, i * 72 + t * 21, 8 + 20 * rnd(i + 2) + 2 * wave(t + i * 0.5f, 0.24f), 16 + 2 * wave(t + i, 0.13f));
            if (m.style == 3) {
                // an echo shard
                b.turnY(t * 40).turnZ(20).bright(true).skin(GEM).taper(0, 0, 0, 2.2f, 1.4f, 3.4f, 0, 0, 0x1E6E80);
                b.push().turnX(180).taper(0, 0, 0, 2.2f, 1.4f, 2, 0, 0, 0x0F4452);
                b.pop().bright(false).skin(GRAIN);
            } else {
                // copper gets green with the time
                int metal = m.style == 1 ? new int[]{0xD97A4E, 0xC0785E, 0x8FA07A, 0x5FAE92, 0x4FA088}[i] : c[0];
                b.turnX(90 + 14 * wave(t + i, 0.2f)).turnY(t * (i % 2 == 0 ? 70 : -92));
                cog(b, 2.4f + 1.6f * rnd(i + 6), metal, mix(metal, 0, 0.25f));
            }
            b.pop();
        }
        // time runs backwards
        rise(b, -t, 14, 10, 21, 28, 0.7f, c[2], c[0], 170);
        wall(b, t, 23, 6, c[needle ? 9 : 0], 0.24f);
    }

    /** A cog wheel out of four crossed bars; s is its radius. */
    private static void cog(Brush b, float s, int light, int dark) {
        b.skin(METAL);
        for (int k = 0; k < (b.rough ? 2 : 4); k++) b.push().turnY(k * 45).cube(0, 0, 0, s * 2, 0.8f + k * 0.04f, s * 0.5f, k % 2 == 0 ? light : dark).pop();
        b.cube(0, 0, 0, s * 1.35f, 1, s * 1.35f, light).cube(0, 0, 0, s * 0.5f, 1.3f, s * 0.5f, dark).skin(GRAIN);
    }
}
