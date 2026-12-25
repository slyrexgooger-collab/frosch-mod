package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.AuraKit.*;
import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Auras out of blocks that everybody knows from the game. The feet stand on 0, 0, 0. */
final class AuraBlocks {
    private AuraBlocks() {
    }

    /** The auras that are new; {@link Auras#list} puts them behind the old ones. */
    static void list() {
        Wardrobe.aura("enchant", "Enchanting", AuraBlocks::enchant).style("Bookshelves", 0xB4905A, 0xB98CFF).style("Warped", 0x3A8E8C, 0x2FE0C8).style("Crimson", 0x8A3A54, 0xFF6A3A).style("Cherry", 0xE8BFB4, 0xFF9CC4).style("Golden", 0x5A4024, 0xFFC93A).style("Theme", 0x4ADE80, 0xB4905A).fresh();
        Wardrobe.aura("beacon", "Beacon", AuraBlocks::beacon).style("Iron", 0xFFFFFF, 0xCFCFCF).style("Gold", 0xFFE25A, 0xE9BE35).style("Emerald", 0x5BF08A, 0x22B050).style("Diamond", 0x6FF2F2, 0x4AD2C8).style("Netherite", 0xFF4A4A, 0x3D383D).style("Amethyst", 0xC77BFF, 0x8457B8).style("Copper", 0xFFA05A, 0xC26A42).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80, 0xCFCFCF).fresh();
        Wardrobe.aura("sculk", "Sculk", AuraBlocks::sculk).style("Sculk", 0x0D2B36, 0x29DFEB).style("Amethyst", 0x6B4A9E, 0xC79BFF).style("Crimson", 0x7A1A1E, 0xFF7A3A).style("Warped", 0x16666A, 0x4FF0D8).style("Mycelium", 0x6F6270, 0xC8B8D0).style("Moss", 0x5A7A2E, 0xF08FD0).style("Theme", 0x4ADE80, 0x10301C).fresh();
        Wardrobe.aura("crystals", "End crystals", AuraBlocks::crystals).style("End", 0xF06AE8, 0xE8DCF4).style("Nether star", 0xFFFBE0, 0xE8D070).style("Sea heart", 0x2F7BE8, 0xBFE8FF).style("Ender eye", 0x3CB878, 0xCFF8D0).style("Blaze", 0xFF8A1E, 0xFFE9A8).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("portal", "Nether portal", AuraBlocks::portal).style("Nether", 0x8A2FE0, 0x1B1228).style("End portal", 0x07070F, 0x3FA88A).style("Ruined", 0xFF8A2E, 0x6E2B2B).style("Blood", 0xE02A44, 0x1B1228).style("Theme", 0x4ADE80, 0x1B1228).fresh();
        Wardrobe.aura("totem", "Totem sparks", AuraBlocks::totem).style("Undying", 0xFFE25A, 0x6FE04A).style("Soul", 0x86F7F2, 0x25BEDC).style("Blood", 0xFF5A5A, 0xFFB45A).style("Ender", 0xE07CFF, 0x7A3AE0).style("Cherry", 0xFFB3D4, 0xFFFFFF).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("music", "Jukebox", AuraBlocks::music).style("Cat", 0x5FD04A, 0xB8F08A).style("Blocks", 0xE8762A, 0xFFC08A).style("Chirp", 0xC83A2A, 0xF0A08A).style("Mellohi", 0xB56AD8, 0xF4E8FF).style("Wait", 0x3F8CE8, 0xA8D8FF).style("Pigstep", 0xB83A2A, 0xF0B83A).style("Otherside", 0x2A6FD0, 0x4FE0A0).style("Rainbow", 0xFF4438, 0x4FA8FF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("redstone", "Redstone", AuraBlocks::redstone).style("Redstone", 0xFF2A1A, 0xFFC96A).style("Copper bulbs", 0xD97A4E, 0x5FAE92).style("Lapis", 0x2F6BFF, 0xBFE8E0).style("Glowstone", 0xFFC93A, 0xFFE9A8).style("Amethyst", 0xB06BFF, 0xE4CCFF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("slimes", "Slime party", AuraMobs::slimes).style("Slimes", 0x73C262, 0x4F9A45).style("Magma cubes", 0x35110E, 0xFF8A2E).style("Sulfur", 0xEBDD55, 0xBFA025).style("All kinds", 0x73C262, 0xFF8A2E).style("Ender", 0x7A3AC0, 0xFFB0FF).style("Theme", 0x4ADE80).fresh();
    }

    // ---------- enchanting ----------

    /** Two rows of books; the wood is the box behind them. */
    private static final String[] BOOKS = {"........", "abcdabec", "abcdabec", "abcdabec", "........", "dbecadba", "dbecadba", "........"};
    private static final int[] COVERS = {0x9A3434, 0x3A5E9E, 0x3F7A46, 0xD0A850, 0x6A4A8A};
    /** The cloth on the table with a diamond in each corner. */
    private static final Sprite CLOTH = new Sprite(26).fill((d, a) -> {
        float x = Math.abs(sin(a) * d), y = Math.abs(cos(a) * d);
        return Math.max(x, y) > 12 ? 'b' : Math.min(x, y) > 9 ? 'c' : Math.abs(x + y - 11) < 0.6f ? 'd' : 'a';
    });

    /** Letters fly out of small bookshelves to the player. */
    static void enchant(Brush b, float t, Motion m) {
        // wood, cloth, its pattern, then the letters in two colors
        int[] c = m.palette(new int[]{0xB4905A, 0x9C1F2A, 0xD0504E, 0xF0E4FF, 0xB98CFF}, new int[]{0x3A8E8C, 0x16505A, 0x2FB8A8, 0xD8FFF6, 0x2FE0C8}, new int[]{0x8A3A54, 0x4A1018, 0xC83A3A, 0xFFE0C0, 0xFF6A3A},
                new int[]{0xE8BFB4, 0xE87FAE, 0xFFD2E4, 0xFFF4F8, 0xFF9CC4}, new int[]{0x5A4024, 0xB8901E, 0xFFE58A, 0xFFF6C8, 0xFFC93A}, new int[]{0xB4905A, mix(m.color, 0, 0.6f), m.color, mix(m.color, 0xFFFFFF, 0.75f), m.color});
        CLOTH.lay(b, 0.3f, 1, c[1], 0x1C1628, 0x4FE8DE, c[2]);
        int n = b.rough ? 5 : 7;
        for (int i = 0; i < n; i++) {
            at(b, i * 360f / n, 0, 19).skin(WOOD).on(0, 0, 0, 5, 5, 5, c[0]).skin(GRAIN);
            for (int k = 0; k < (b.rough ? 0 : 2); k++) b.push().turnY(k * 180).pixels(BOOKS, -2.5f, 0, 2.53f, 0.625f, 0, COVERS).pop();
            b.pop();
        }
        b.bright(true);
        for (int i = b.rough ? 9 : 0; i < 17; i++) {
            float p = fract(t * rnd(i, 0.2f, 0.33f) + rnd(i * 3)), old = b.fade(Math.min(1, Math.min(p * 5, (1 - p) * 4)));
            at(b, i % n * 360f / n + 24 * (rnd(i + 4) - 0.5f) + p * 50, 5 + (13 + 9 * rnd(i + 8)) * out(p), lerp(18, 8.5f, p)).turnY(30 * wave(t + i, 0.3f)).turnZ(12 * wave(t + i, 0.4f)).size(0.55f + 0.25f * rnd(i + 2));
            LETTERS[i % LETTERS.length].hang(b, 1, i % 3 == 0 ? c[4] : c[3]);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        // books with a spell in them
        for (int i = 0; i < 3; i++) at(b, -t * 28 + i * 120, 13 + 3 * wave(t + i * 0.8f, 0.24f), 16).turnY(t * 40 + i * 90).turnZ(14).cube(0, 0, 0, 3, 4, 1.4f, mix(c[1], 0, 0.15f)).cube(0.2f, 0, 0, 3, 3.6f, 0.9f, 0xF2E8CC).pop();
        for (int i = 0; i < 3; i++) Props.glint(b, sin(-t * 28 + i * 120) * 16, 15, cos(-t * 28 + i * 120) * 16, 4, t, i + 500, c[4]);
        pool(b, 21, c[4], 0.28f);
    }

    // ---------- beacon ----------

    /** A pyramid of nine by nine blocks from above: two tones that change from step to step, the gaps, the glass in the middle. */
    private static final Sprite PYRAMID = new Sprite(36).fill((d, a) -> {
        float x = sin(a) * d + 18, y = cos(a) * d + 18, far = Math.max(Math.abs(x - 18), Math.abs(y - 18));
        return far < 2 ? 'd' : (int) x % 4 == 3 || (int) y % 4 == 0 ? 'c' : (int) ((far + 2) / 4) % 2 == 0 ? 'b' : 'a';
    });
    /** The same from far away: only the steps. */
    private static final Sprite FAR_PYRAMID = new Sprite(36).fill((d, a) -> (int) ((Math.max(Math.abs(sin(a) * d), Math.abs(cos(a) * d)) + 2) / 4) % 2 == 0 ? 'b' : 'a');

    /** A soft beam that starts from a pyramid of minerals. */
    static void beacon(Brush b, float t, Motion m) {
        // the light, then the mineral: normal, second tone, gaps, light edge
        int[] c = m.palette(new int[]{0xFFFFFF, 0xE2E2E2, 0xCFCFCF, 0xA0A0A0, 0xFFFFFF}, new int[]{0xFFE25A, 0xF9D849, 0xE9BE35, 0xB8862A, 0xFFF9B0}, new int[]{0x5BF08A, 0x2ACB5E, 0x22B050, 0x0E7A34, 0xA8F7C2}, new int[]{0x6FF2F2, 0x62ECE0, 0x4AD2C8, 0x22908C, 0xE0FFFC},
                new int[]{0xFF4A4A, 0x4E494E, 0x3D383D, 0x262226, 0x8A828A}, new int[]{0xC77BFF, 0x9A6AD0, 0x8457B8, 0x5A3A8A, 0xE0C0FF}, new int[]{0xFFA05A, 0xD97A4E, 0xC26A42, 0x8F4A2C, 0xFFC09A}, new int[]{hue(t * 0.07f), 0xE2E2E2, 0xCFCFCF, 0xA0A0A0, 0xFFFFFF}, new int[]{m.color, 0xE2E2E2, 0xCFCFCF, 0xA0A0A0, 0xFFFFFF});
        boolean rainbow = m.style == 7;
        (b.rough ? FAR_PYRAMID : PYRAMID).lay(b, 0.3f, 1, c[1], c[2], c[3], mix(c[0], 0xFFFFFF, 0.4f));
        for (int i = 0; i < (b.rough ? 0 : 4); i++) {
            b.push().turnY(i * 90).move(17.5f, 0.3f, 17.5f);
            Auras.block(b, 5, new int[]{0, c[1], c[4], c[3]});
            b.pop();
        }
        // like in the game a thin square turns inside of a wide one; above the head there is nothing left of it
        b.light(true);
        for (int i = 0; i < 2; i++) {
            float r = 13 + i * 3.5f, on = 0.17f - 0.07f * i;
            int up = rainbow ? hue(t * 0.07f + 0.3f) : c[0], middle = alpha(mix(c[0], up, 0.5f), on * 0.6f);
            b.push().turnY(t * (i == 0 ? 45 : -22));
            b.tube(4, 0.4f, r, alpha(c[0], on), 15, r, middle);
            b.tube(4, 15, r, middle, 39, r, 0x01000000 | up & 0xFFFFFF);
            b.pop();
        }
        for (int i = 0; i < 3; i++) {
            // waves that climb up the beam
            float p = fract(t * 0.35f + i / 3f), on = 0.34f * hill(p);
            b.push().turnY(t * 45);
            b.tube(4, p * 36, 13.1f, alpha(rainbow ? hue(p) : c[0], on), p * 36 + 1.5f, 13.1f, alpha(c[0], on * 0.3f));
            b.pop();
        }
        b.light(false);
        rise(b, t, 16, 9, 17, 34, 0.8f, mix(c[0], 0xFFFFFF, 0.5f), c[0], 520);
    }

    // ---------- sculk ----------

    /** Something that creeps over the ground: the same patch from small to big. */
    private static final Sprite[] PATCH = new Sprite[6];
    private static final Sprite FEELER = new Sprite("a.a", "a.a", ".aa", ".a.");

    static {
        for (int i = 0; i < PATCH.length; i++) PATCH[i] = new Sprite(46).blob(0, 12.5f + i * 1.2f, 4, 31, 'a').dots(26 + i * 4, 5, 'b', 'b', 'c');
    }

    /** The ground is taken over, and things grow on it. */
    static void sculk(Brush b, float t, Motion m) {
        // the ground, two kinds of dots on it, the light
        int[] c = m.palette(new int[]{0x0D2B36, 0x1FA8B4, 0x0A1E28, 0x29DFEB}, new int[]{0x6B4A9E, 0xC79BFF, 0x573A86, 0xD8B0FF}, new int[]{0x7A1A1E, 0xC83A3A, 0x5C1216, 0xFF7A3A}, new int[]{0x16666A, 0x2FC8B0, 0x0F4A52, 0x4FF0D8}, new int[]{0x6F6270, 0x9C8E9C, 0x5A4E5C, 0xC8B8D0},
                new int[]{0x5A7A2E, 0x7FA43C, 0x48642A, 0xF08FD0}, new int[]{mix(m.color, 0, 0.78f), mix(m.color, 0, 0.25f), mix(m.color, 0, 0.88f), m.color});
        boolean hears = m.style == 0 || m.style == 6;
        PATCH[(int) (2.99f + 2.9f * wave(t, 0.07f))].lay(b, 0.3f, 1, c);
        for (int i = b.rough ? 3 : 0; i < 7; i++) {
            at(b, i * 51.4f + 20 * rnd(i), 0.3f, 14 + 4 * rnd(i + 3)).turnY(i * 50);
            if (hears) {
                if (i % 2 == 0) sensor(b, t, i, c);
                else shrieker(b, c);
            } else if (m.style == 1) cluster(b, i, c);
            else if (m.style == 5) (i % 2 == 0 ? AuraNature.BUSH : AuraNature.TULIP).cross(b, 0.9f, 0xF08FD0, 0xFFD8F0, 0x86B048, 0x5F8A34);
            else if (i % 2 == 0) AuraNature.mushroom(b, m.style != 4 || i % 4 == 0, new int[]{0, m.style == 2 ? 0x9A2226 : m.style == 3 ? 0x1FA090 : 0xC0342C, m.style == 4 ? 0xF4ECE0 : 0xFFA03A});
            else AuraNature.GRASS.cross(b, 0.9f, 0, 0, c[1], c[2]);
            b.pop();
        }
        b.bright(true);
        for (int i = 0; i < (!hears ? 0 : b.rough ? 2 : 4); i++) {
            // souls find their way up
            float p = fract(t * 0.13f + i * 0.25f), old = b.fade(Math.min(1, hill(p) * 2.5f));
            at(b, i * 97 + p * 120, 1 + p * 26, 15 + 2 * wave(t + i, 0.3f)).turnY(20 * wave(t + i, 0.4f));
            GHOST.hang(b, 0.55f, mix(c[3], 0xFFFFFF, 0.35f), mix(c[0], 0, 0.4f));
            b.pop();
            b.unfade(old);
        }
        ripple(b, 0.45f, fract(t * 0.3f), 4, 21, c[3], 0.9f);
        b.bright(false);
        rise(b, t, 16, 9, 20, 20, 0.7f, c[1], c[3], 540);
        pool(b, 21, c[3], 0.2f);
    }

    /** A sensor; its feelers shiver and light up when it hears something. */
    private static void sensor(Brush b, float t, int i, int[] c) {
        float on = smooth(wave(t + i * 0.5f, 0.3f) * 2);
        b.on(0, 0, 0, 5, 2.4f, 5, mix(c[0], c[1], 0.18f)).bright(true).push().move(0, 2.44f, 0).turnX(-90).pic(SMOOTH, 2.6f, 2.6f, mix(c[1], c[3], on)).pop();
        for (int k = 0; k < (b.rough ? 0 : 4); k++) {
            b.push().turnY(45 + k * 90).move(0, 2.3f, 2.8f).turnX(12).turnZ(14 * on * wave(t + k * 0.13f, 5));
            FEELER.stand(b, 0.85f, mix(mix(c[0], c[1], 0.5f), c[3], on));
            b.pop();
        }
        b.bright(false);
    }

    /** A shrieker: four teeth of bone around a dark mouth. */
    private static void shrieker(Brush b, int[] c) {
        b.on(0, 0, 0, 5, 2, 5, mix(c[0], c[1], 0.1f)).push().move(0, 2.04f, 0).turnX(-90).pic(SMOOTH, 3, 3, 0x06141A).pop();
        for (int k = 0; k < (b.rough ? 0 : 4); k++) b.push().turnY(k * 90).on(1.9f, 2, 1.9f, 1.2f, 1.8f, 1.2f, 0xDAD6B4).pop();
    }

    /** Three crystals that grow out of one place. */
    private static void cluster(Brush b, int i, int[] c) {
        b.skin(GEM).bright(true);
        for (int k = 0; k < 3; k++) {
            b.push().turnY(k * 120).turnX(k == 0 ? 4 : 24);
            b.taper(0, 0, 0, 2.2f, 2.2f, (k == 0 ? 7 : 4.4f) * (0.8f + 0.4f * rnd(i + k)), 0.5f, 0.5f, k == 0 ? c[1] : mix(c[1], c[0], 0.35f));
            b.pop();
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- end crystals ----------

    private static final Sprite FRAME = new Sprite("aaaaa", "a...a", "a...a", "a...a", "aaaaa"), TRIANGLE = new Sprite(44).circle(21, 'a').circle(9, 'b').star(3, 1, 20, 0, 'b'), FAR_TRIANGLE = new Sprite(44).circle(21, 'a');

    /** Three crystals circle and feed a ring on the ground with thin beams. */
    static void crystals(Brush b, float t, Motion m) {
        // core, glass, beam, ground
        int[] c = m.palette(new int[]{0xF06AE8, 0xEFE4FA, 0xFF9CF8, 0xB44CD8}, new int[]{0xFFFBE0, 0xFFF0B0, 0xFFF3C0, 0xE8D070}, new int[]{0x2F7BE8, 0xBFE8FF, 0x7FE0FF, 0x2F9BD8}, new int[]{0x3CB878, 0xCFF8D0, 0x9CFFB8, 0x2A9A72}, new int[]{0xFF8A1E, 0xFFE9A8, 0xFFD23C, 0xE0561F},
                new int[]{m.color, mix(m.color, 0xFFFFFF, 0.7f), mix(m.color, 0xFFFFFF, 0.35f), m.color});
        b.bright(true);
        (b.rough ? FAR_TRIANGLE : TRIANGLE).lay(b, 0.35f, 1, c[3], mix(c[3], 0xFFFFFF, 0.3f));
        b.bright(false);
        for (int i = 0; i < 3; i++) {
            float a = t * 32 + i * 120, x = sin(a) * 17, y = 14 + 2.4f * wave(t + i * 0.9f, 0.24f), z = cos(a) * 17, x1 = sin(a + 40) * 9, z1 = cos(a + 40) * 9;
            b.skin(SMOOTH).bright(true).bar(x, y, z, x1, 0.6f, z1, 0.35f, 0xFFFFFF);
            b.bright(false).light(true).bar(x, y, z, x1, 0.6f, z1, 1.4f, alpha(c[2], 0.42f));
            b.light(false).bright(true);
            for (int k = 0; k < (b.rough ? 1 : 3); k++) {
                float p = fract(t * 0.9f + k / 3f);
                spark(b, lerp(x, x1, p), lerp(y, 0.6f, p), lerp(z, z1, p), 1.2f, t * 90, c[2]);
            }
            b.push().move(x, y, z);
            crystal(b, t, i, m.style, c);
            b.pop().bright(false).skin(GRAIN);
            gleam(b, x1, 0.8f, z1, 5, c[2], 0.8f);
        }
        rise(b, t, 12, 8, 19, 22, 0.7f, c[2], c[1], 560);
        wall(b, t, 21, 6, c[3], 0.24f);
    }

    /** Two frames of glass that turn against each other around a core. */
    private static void crystal(Brush b, float t, int i, int style, int[] c) {
        b.push().turnY(t * 80 + i * 40);
        if (style == 1) b.pic(STAR, 4, 4, c[0]).turnY(90).pic(STAR, 4, 4, c[0]);
        else b.turnX(45).turnZ(35).cube(0, 0, 0, 2.1f, c[0]);
        b.pop();
        for (int k = 0; k < (b.rough ? 1 : 2); k++) {
            float s = k == 0 ? 3.7f : 5.4f;
            b.push().turnY(t * (k == 0 ? 90 : -55) + i * 40).turnX(k == 0 ? 55 : 35).turnZ(45);
            for (int f = 0; f < 6; f++) {
                b.push();
                if (f < 4) b.turnY(f * 90);
                else b.turnX(f == 4 ? 90 : -90);
                b.move(0, 0, s / 2);
                FRAME.hang(b, s / 5, alpha(c[1], k == 0 ? 0.95f : 0.75f));
                b.pop();
            }
            b.pop();
        }
    }

    // ---------- portals ----------

    /** The surface of a portal, each picture turned a little further than the one before. */
    private static final Sprite[] VORTEX = new Sprite[8];
    private static final Sprite FAR_VORTEX = new Sprite(30).ring(0, 14.6f, 'a');
    private static final String[] TEARS = {".a..", ".ab.", "..b.", "a...", "ab.."};
    private static final int[] STARS = {0xFFFFFF, 0x6FF0E0, 0x7FE08A, 0x9A7CFF, 0xBFE8FF};

    static {
        for (int i = 0; i < VORTEX.length; i++) {
            float turn = i / (float) VORTEX.length;
            VORTEX[i] = new Sprite(30).fill((d, a) -> {
                float arm = fract(a / 120 + d * 0.085f + turn);
                return d >= 14.6f ? 0 : arm < 0.24f ? 'c' : arm < 0.58f ? 'b' : 'a';
            });
        }
    }

    /** A portal under the feet that pulls small lights in. */
    static void portal(Brush b, float t, Motion m) {
        boolean end = m.style == 1, ruin = m.style == 2;
        // three tones from dark to light
        int[] c = m.palette(new int[]{0x4A12A0, 0x7A28D8, 0xB868FF}, new int[]{0x07070F, 0x2FA88A, 0x9CFFDC}, new int[]{0x4A12A0, 0x7A28D8, 0xB868FF}, new int[]{0x6E0A1C, 0xB81830, 0xFF5A6A}, new int[]{mix(m.color, 0, 0.6f), mix(m.color, 0, 0.25f), mix(m.color, 0xFFFFFF, 0.3f)});
        b.bright(true);
        if (end) endPortal(b, t);
        else {
            (b.rough ? FAR_VORTEX : VORTEX[(int) (t * 7) % VORTEX.length]).lay(b, 0.3f, 1, alpha(c[b.rough ? 1 : 0], 0.88f), alpha(c[1], 0.88f), alpha(c[2], 0.92f));
            b.bright(false);
            for (int i = 0; i < 12; i++) if (i % 6 != 4) stone(b, t, i, ruin);
            b.bright(true);
        }
        for (int i = b.rough ? 12 : 0; i < 22; i++) {
            float p = fract(t * rnd(i, 0.25f, 0.45f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * 120, r = lerp(24, 5, p * p), old = b.fade(Math.min(1, p * 4) * Math.min(1, (1 - p) * 5));
            spark(b, sin(a) * r, lerp(3 + 18 * rnd(i * 7), 0.8f, p * p), cos(a) * r, 0.7f + 0.8f * rnd(i + 2), a, i % 3 == 0 ? mix(c[2], 0xFFFFFF, 0.4f) : c[1 + i % 2]);
            b.unfade(old);
        }
        b.bright(false);
        wall(b, t, end ? 10.5f : 15, 9, c[end ? 1 : 2], 0.3f);
    }

    /** One stone of the ring around a portal: obsidian, some of it cries; in a ruin also burning netherrack and gold. */
    private static void stone(Brush b, float t, int i, boolean ruin) {
        float h = 1.6f + 2.4f * rnd(i + 2);
        int kind = ruin ? i % 4 : i % 3 == 1 ? 1 : 0;
        at(b, i * 30, 0, 18).turnY(8 * rnd(i) - 4).on(0, 0, 0, 5, h, 4.4f, kind == 2 ? 0x7A3030 : kind == 3 ? 0xF0C83C : 0x1F1530);
        if (kind < 2 && !b.rough) b.on(0, h, 0, 4, 0.5f, 3.4f, kind == 0 ? 0x2E2148 : 0x33205C);
        for (int k = 0; k < (kind == 1 && !b.rough ? 2 : 0); k++) b.push().turnY(k * 180).bright(true).pixels(TEARS, -1.4f, 0.1f, 2.23f, Math.min(0.7f, h / 5), 0, 0xC070FF, 0x8A3CE8).bright(false).pop();
        if (kind == 2 && !b.rough) fire(b, 0, h, 0, 2.4f, 5, 4, t, i, FIRE);
        b.pop();
    }

    /** Stars in a hole, and twelve frames with an eye in each one around it. */
    private static void endPortal(Brush b, float t) {
        b.push().move(0, 0.3f, 0).turnX(-90).pic(SMOOTH, 17.4f, 17.4f, 0x07070F);
        for (int i = b.rough ? 18 : 0; i < 34; i++) {
            float s = 0.5f + 0.7f * rnd(i + 9);
            b.pic(SMOOTH, fract(rnd(i * 3) + t * 0.02f * (1 + i % 3)) * 16 - 8, rnd(i * 5) * 16 - 8, s, s, 0.08f, mix(STARS[i % STARS.length], 0x07070F, 0.35f + 0.35f * wave(t + i * 0.7f, 0.3f)));
        }
        b.pop().bright(false);
        for (int i = 0; i < 12; i++) {
            b.push().turnY(i / 3 * 90).move((i % 3 - 1) * 5.8f, 0, 11.7f).on(0, 0, 0, 5.6f, 3.4f, 5.6f, 0xDCDCA6);
            if (!b.rough) b.on(0, 3.4f, 0, 5.4f, 0.5f, 5.4f, 0x2F6E5A).bright(true).on(0, 3.9f, 0, 2.4f, 1, 2.4f, 0x2FA884).push().move(0, 4.95f, 0).turnX(-90).pic(SMOOTH, 0.7f, 1.7f, 0x0B2A24).pop().bright(false);
            b.pop();
        }
        b.bright(true);
    }

    // ---------- totem ----------

    /** The golden figure: gold, dark gold, the color of its eyes, light gold. */
    private static final Sprite FIGURE = new Sprite("..dddd..", ".aaaaaa.", ".acaaca.", ".aabbaa.", "daaaaaad", "dabccbad", ".aabbaa.", "..aaaa..", "..abba..", "..a..a..");

    /** Sparks wind up around the body, and now and then they burst. */
    static void totem(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0xFFE25A, 0x6FE04A}, new int[]{0x86F7F2, 0x25BEDC}, new int[]{0xFF5A5A, 0xFFB45A}, new int[]{0xE07CFF, 0x7A3AE0}, new int[]{0xFFB3D4, 0xFFFFFF}, new int[]{hue(t * 0.1f), hue(t * 0.1f + 0.4f)}, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.55f)});
        // what the figure is made of
        int[] g = m.style == 1 ? new int[]{0xB8CCD8, 0x5E7688, 0x29DFEB, 0xE8F4FA} : m.style == 3 ? new int[]{0x4A3A66, 0x271C3A, 0xF07CFF, 0x7A629E} : m.style == 4 ? new int[]{0xFFC4DA, 0xD884A8, 0xE84A8A, 0xFFF0F6} : new int[]{0xF4CF4E, 0xB07E22, m.style == 0 ? 0x3FC46A : c[0], 0xFFF0A0};
        b.bright(true);
        for (int i = 0; i < 3; i++) {
            at(b, t * 26 + i * 120, 14 + 2.5f * wave(t + i * 0.8f, 0.25f), 17).turnY(16 * wave(t + i, 0.3f)).move(0, 0, -0.35f);
            for (int k = 0; k < (b.rough ? 1 : 2); k++) {
                FIGURE.hang(b, 0.62f, g);
                b.move(0, 0, 0.7f);
            }
            b.pop();
        }
        int n = b.rough ? 12 : 30;
        for (int i = 0; i < n; i++) {
            float p = fract(t * 0.16f + i / (float) n), a = i % 2 * 180 + p * 620, r = 13.5f + 1.5f * rnd(i), old = b.fade(Math.min(1, hill(p) * 3));
            spark(b, sin(a) * r, 0.5f + p * 33, cos(a) * r, 1.3f - 0.6f * p, a + t * 90, i % 2 == 0 ? c[0] : c[1]);
            b.unfade(old);
        }
        float since = fract(t / 3.6f) * 2.4f;
        int burst = (int) (t / 3.6f) * 40;
        for (int i = b.rough ? 14 : 0; i < (since < 1 ? 28 : 0); i++) {
            float a = rnd(burst + i) * 360, r = 7 + 17 * out(since) * rnd(burst + i + 7, 0.5f, 1), old = b.fade(1 - since * since);
            spark(b, sin(a) * r, Math.max(0.6f, 15 + 20 * since * rnd(burst + i + 13) - 26 * since * since), cos(a) * r, 1.6f - 0.6f * since, a + t * 200, m.style == 5 ? hue(i / 28f) : i % 3 == 0 ? c[1] : c[0]);
            b.unfade(old);
        }
        ring(b, 0.35f, 15, alpha(c[1], 0.8f));
        ripple(b, 0.42f, since, 8, 23, c[0], 1);
        b.bright(false);
        wall(b, t, 15.5f, 6, c[0], 0.26f);
        pool(b, 19, c[1], 0.28f);
    }

    // ---------- jukebox ----------

    /** A record in all the ways it can be turned: black, its edge, the label in two colors, the shine on its grooves. */
    private static final Sprite[] RECORD = new Sprite[16];
    private static final Sprite FAR_RECORD = new Sprite(32).ring(5, 16, 'a').ring(0, 5, 'c');

    static {
        for (int i = 0; i < RECORD.length; i++) {
            float turn = 360f * i / RECORD.length;
            RECORD[i] = new Sprite(32).fill((d, a) -> d >= 16 ? 0 : d >= 15 ? 'b' : d < 6 ? cos(a - turn) > 0 ? 'c' : 'd' : Math.abs((a - turn + 360) % 180 - 90) < 17 && (int) d % 3 == 0 ? 'e' : 'a');
        }
    }

    /** A record turns under the feet, bars jump to the beat and notes fly up. */
    static void music(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0x5FD04A, 0xB8F08A}, new int[]{0xE8762A, 0xFFC08A}, new int[]{0xC83A2A, 0xF0A08A}, new int[]{0xB56AD8, 0xF4E8FF}, new int[]{0x3F8CE8, 0xA8D8FF}, new int[]{0xB83A2A, 0xF0B83A}, new int[]{0x2A6FD0, 0x4FE0A0}, null, new int[]{m.color, mix(m.color, 0xFFFFFF, 0.6f)});
        int one = c == null ? hue(t * 0.1f) : c[0], two = c == null ? hue(t * 0.1f + 0.5f) : c[1];
        (b.rough ? FAR_RECORD : RECORD[(int) (t * 9) % RECORD.length]).lay(b, 0.3f, 1, 0x1A1A20, 0x34343E, one, two, 0x5A5A68);
        // the arm with the needle
        b.on(14, 0, -14, 3.4f, 3, 3.4f, 0x8A5A3A).on(14, 3, -14, 2, 1, 2, 0x5E6470).skin(METAL).bar(14, 3.6f, -14, 7.5f + 0.4f * wave(t, 0.55f), 1.2f, -5, 0.8f, 0xC8CCD6);
        b.skin(SMOOTH).bright(true);
        float beat = t * 1.9f, kick = (1 - fract(beat)) * (1 - fract(beat));
        int n = b.rough ? 10 : 22;
        for (int i = 0; i < n; i++) {
            float h = 1 + Math.round(8 * (0.35f + 0.65f * kick) * noise(t * 5 + i * 0.7f, i % 9));
            at(b, 360f * i / n, 0.2f, 19.5f).on(0, 0, 0, 74f / n, h, 1.2f, c == null ? hue(i / (float) n + t * 0.08f) : mix(one, two, (h - 1) / 7)).pop();
        }
        for (int i = 0; i < (b.rough ? 5 : 9); i++) {
            float p = fract(t * rnd(i, 0.16f, 0.26f) + rnd(i * 3)), old = b.fade(Math.min(1, hill(p) * 3));
            at(b, i * 137.5f + 24 * wave(t + i, 0.3f), 3 + p * 29, 14 + 4 * rnd(i + 6)).turnY(30 * wave(t + i, 0.25f)).turnZ(14 * wave(t + i * 0.4f, 0.6f));
            b.pic(i % 3 == 0 ? NOTES : NOTE, i % 3 == 0 ? 4 : 3.1f, 4, c == null ? hue(rnd(i) + t * 0.05f) : i % 2 == 0 ? mix(one, 0xFFFFFF, 0.2f) : two);
            b.pop();
            b.unfade(old);
        }
        ripple(b, 0.36f, fract(beat), 16, 23, one, 0.8f);
        b.bright(false).skin(GRAIN);
        pool(b, 22, one, 0.22f);
    }

    // ---------- redstone ----------

    /** Dust on the ground: a square around the feet, and from the middle of its sides to the lamps. */
    private static final Sprite DUST = new Sprite(40);
    private static final String[] LATTICE = {".a..a.", "a.aa.a", ".abba.", ".abba.", "a.aa.a", ".a..a."};

    static {
        for (int side = 0; side < 4; side++) {
            for (int u = -10; u < 10; u += 2) {
                dust(side, u + 0.5f, 9.5f, u + 1.5f, 'a');
                if (rnd(side * 20 + u + 70) > 0.3f) dust(side, u + 0.5f, rnd(side * 30 + u + 90) > 0.5f ? 10.5f : 8.5f, u + 0.5f, 'b');
            }
            for (int v = 11; v < 16; v++) dust(side, v % 2 - 0.5f, v + 0.5f, 0.5f, v % 2 == 0 ? 'a' : 'b');
        }
    }

    /** A line of dust on one of the four sides: from u to u1 along the side, v away from the middle. */
    private static void dust(int side, float u, float v, float u1, char c) {
        float s = side < 2 ? 1 : -1;
        if (side % 2 == 0) DUST.line(u * s, v * s, u1 * s, v * s, c);
        else DUST.line(v * s, u * s, v * s, u1 * s, c);
    }

    /** A signal starts at four torches, runs through the dust and switches lamps on. */
    static void redstone(Brush b, float t, Motion m) {
        // dust, then the lamp off and on, and its lattice off and on
        int[] c = m.palette(new int[]{0xFF2A1A, 0x6A3E22, 0xFFC96A, 0x3A2212, 0xFFF6D0}, new int[]{0xFF2A1A, 0xC0643E, 0xFFB060, 0x7A3A22, 0xFFF0C8}, new int[]{0x3F7BFF, 0x7FA8A4, 0xCFF4EC, 0x5A807E, 0xFFFFFF}, new int[]{0xFFC93A, 0x8A6A3A, 0xFFD87A, 0x5E4422, 0xFFFBE0},
                new int[]{0xB06BFF, 0x5A3E86, 0xC79BFF, 0x3A2660, 0xF6ECFF}, new int[]{m.color, mix(m.color, 0, 0.65f), mix(m.color, 0xFFFFFF, 0.3f), mix(m.color, 0, 0.8f), mix(m.color, 0xFFFFFF, 0.8f)});
        b.bright(true);
        DUST.lay(b, 0.32f, 1, (letter, x, y) -> {
            float u = Math.abs(x), v = Math.abs(y), on = signal(t, 9.5f - Math.min(u, v) + Math.max(0, Math.max(u, v) - 10.5f));
            return mix(mix(c[0], 0, 0.72f), letter == 1 ? mix(c[0], 0xFFFFFF, 0.3f) : c[0], on);
        });
        b.bright(false);
        float torch = signal(t, 0), lamp = signal(t, 15);
        boolean copper = m.style == 1;
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90).move(9.7f, 0, 9.7f).skin(WOOD).on(0, 0, 0, 1, 3.2f, 1, 0x7A5A36).skin(SMOOTH).bright(torch > 0.5f).cube(0, 3.8f, 0, 1.5f, mix(mix(c[0], 0, 0.6f), c[0], torch)).bright(false).skin(GRAIN);
            if (torch > 0.1f) gleam(b, 0, 3.8f, 0, 7, c[0], torch * 0.8f);
            b.pop().push().turnY(i * 90).move(0, 0, 18.4f);
            // copper gets green with the time, but its light stays warm
            int off = copper ? OXIDIZED[i] : c[1];
            b.bright(lamp > 0.5f).on(0, 0, 0, 5, 5, 5, mix(off, c[2], copper ? lamp * 0.35f : lamp));
            for (int k = 0; k < (b.rough ? 0 : 5); k++) {
                b.push().move(0, 2.5f, 0);
                if (k == 4) b.turnX(-90);
                else b.turnY(k * 90);
                b.pixels(LATTICE, -2.1f, -2.1f, 2.53f, 0.7f, 0, mix(copper ? mix(off, 0, 0.35f) : c[3], c[4], lamp), mix(off, copper ? c[2] : c[4], lamp)).pop();
            }
            b.bright(false);
            if (lamp > 0.1f) gleam(b, 0, 2.6f, 0, 13, c[2], lamp * 0.7f);
            b.pop();
        }
        rise(b, t, 16, 9, 19, 14, 0.8f, c[0], mix(c[0], 0, 0.35f), 580);
        pool(b, 20, c[0], 0.1f + 0.16f * lamp);
    }

    /** Copper from new to old. */
    private static final int[] OXIDIZED = {0xC0643E, 0xA8745A, 0x77A08A, 0x4FA088};

    /** How strong the signal is after so many pixels of dust, from 0 to 1. */
    private static float signal(float t, float way) {
        float p = fract(t * 0.55f - way / 34);
        return Math.min(1, p * 12) * Math.min(1, Math.max(0, (0.55f - p) * 9));
    }
}
