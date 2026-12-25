package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Masks.*;

/** Small things for the face: patches, beards, paint and chewing gum. The measures are explained in {@link Masks}. */
final class Makeup {
    private Makeup() {
    }

    // ---------- patch and monocle ----------

    private static final String[] PATCH = {
            ".bbbbbb.",
            "aaaaaaaa",
            "aaaaaaaa",
            "aaaaaaaa",
            ".aaaaaa.",
            "..aaaa.."}, WOUND = {
            "a...",
            "a...",
            ".ab.",
            "ba..",
            "..ab",
            ".ba.",
            "...a"};

    /** A patch over one eye, or an eye of metal. */
    static void patch(Brush b, float t, Motion m) {
        int pirate = 0, medical = 1, robot = 2, heart = 3, gold = 4;
        if (m.style == robot) {
            robotEye(b, t);
            return;
        }
        int c = m.pick(0x1E1B24, 0xF6F4EE, 0, 0xFF6FAE, 0xF0B83A, 0x23262E);
        b.skin(FUR).push().move(0, 4.4f, 0).turnZ(-13).ring(-0.1f, 0.55f, 3.62f, 0.8f, mix(c, 0, 0.22f)).pop();
        b.skin(m.style == gold ? METAL : SMOOTH).pixels(PATCH, 0, 2, 4.1f, 0.5f, 0.7f, c, mix(c, 0xFFFFFF, 0.3f)).skin(SMOOTH);
        b.push().move(2, 3.6f, 4.84f);
        if (m.style == medical) {
            tile(b, -0.25f, -1, 0, 0.5f, 2, 0xE03038);
            tile(b, -1, -0.25f, 0.01f, 2, 0.5f, 0xE03038);
        } else if (m.style == gold) b.skin(GEM).bright(true).turnZ(45).cube(0, 0, 0.1f, 1.3f, 1.3f, 0.5f, 0xFF3A56).bright(false);
        else if (m.style == heart) b.size(1 + 0.1f * Math.max(0, wave(t, 1.2f))).pic(HEART, 2.2f, 1.95f, 0xFFFFFF);
        else b.pic(m.style == pirate ? SKULL : FROG, m.style == pirate ? 2.2f : 2.6f, 2.2f, 0xFFFFFF);
        b.pop();
        if (m.style == medical) {
            b.push().move(-2.4f, 1.8f, 4.08f).turnZ(-20);
            tile(b, -1.2f, -0.4f, 0, 2.4f, 0.8f, 0xE8B88A);
            tile(b, -0.4f, -0.4f, 0.02f, 0.8f, 0.8f, 0xF8DDBE);
            b.pop();
            return;
        }
        if (m.style == heart) return;
        // a scar on the other side and a ring in the ear
        b.pixels(WOUND, -3.1f, 2.1f, 4.08f, 0.4f, 0, 0xC23E36, 0xF0B4A0);
        if (b.rough) return;
        b.skin(METAL).push().move(-4.4f, 2.2f, 0.5f).turnX(14 * wave(t, 0.8f) * (0.3f + m.speed) - m.swayZ * 20);
        b.box(-0.3f, -1.6f, -0.8f, 0.4f, 0.4f, 1.6f, 0xD8961E).box(-0.29f, -1.2f, -0.8f, 0.38f, 1.2f, 0.4f, 0xFFC93A).box(-0.29f, -1.2f, 0.4f, 0.38f, 1.2f, 0.4f, 0xFFC93A).pop();
        Props.glint(b, -4.9f, 1.2f, 0.8f, 2.2f, t, 19, 0xFFFFFF);
        b.skin(GRAIN);
    }

    /** Half of the face is a machine with a red eye that looks around. */
    private static void robotEye(Brush b, float t) {
        int metal = 0xA2AAB8, light = 0xDCE2EC, dark = 0x444A56;
        float look = 0.25f * Math.round(2 * wave(t, 0.2f));
        b.skin(METAL).box(0.25f, 1.75f, 3.4f, 4.25f, 5.5f, 1.3f, metal).box(1.5f, 0.75f, 3.4f, 2.95f, 1.1f, 1.2f, dark).box(3.6f, 1, 1, 0.85f, 6, 2.5f, dark);
        b.skin(SMOOTH).box(0.9f, 2.2f, 4.6f, 2.8f, 2.8f, 0.55f, dark);
        b.bright(true).box(1.4f + look, 2.7f, 5, 1.8f, 1.8f, 0.25f, 0xFF2424);
        tile(b, 1.9f + look, 3.5f, 5.27f, 0.6f, 0.6f, 0xFFE0D0);
        halo(b, 2.3f + look, 3.6f, 5.5f, 5.5f, 0xFF2020, 0.45f + 0.15f * wave(t, 0.8f));
        b.bright(false);
        for (int i = 0; i < 4; i++) tile(b, i % 2 * 3.3f + 0.45f, i / 2 * 4.6f + 1.95f, 4.73f, 0.4f, 0.4f, light);
        for (int i = 0; i < 3; i++) tile(b, 1.3f + i * 0.75f, 5.4f, 4.73f, 0.4f, 1.1f, dark);
        if (b.rough) return;
        // two cables to a plug behind the ear
        b.box(4.2f, 3.6f, -2, 0.5f, 0.5f, 4, 0xD03030).box(4.2f, 2.4f, -2, 0.5f, 0.5f, 4, 0x2E70D8).box(3.6f, 1.75f, -3.25f, 1.3f, 3, 1.4f, dark);
    }

    /** Moustaches as boxes for one half of the face: x, y, width, height and how far they stand out. */
    private static final float[][] HANDLEBAR = {{0, 1.9f, 1.25f, 0.8f, 1}, {1, 1.5f, 1.6f, 0.9f, 0.9f}, {2.4f, 1.6f, 1.2f, 0.65f, 0.75f}, {3.3f, 1.9f, 0.75f, 1.2f, 0.65f}, {2.75f, 2.9f, 0.9f, 0.5f, 0.55f}},
            PENCIL = {{0.2f, 1.9f, 1.4f, 0.4f, 0.4f}, {1.5f, 1.6f, 1, 0.4f, 0.35f}},
            WALRUS = {{0, 1.6f, 2.2f, 1.2f, 1.15f}, {2, 1, 1.4f, 1.5f, 1}, {0.05f, 0.75f, 0.85f, 1, 1.05f}, {0.95f, 0.35f, 0.9f, 1.35f, 1.1f}, {2.1f, 0, 0.9f, 1.2f, 0.9f}},
            CHEVRON = {{0, 2, 1.5f, 0.6f, 0.8f}, {0, 1.4f, 2.25f, 0.65f, 0.9f}, {1.25f, 0.9f, 1.5f, 0.65f, 0.75f}},
            TWISTED = {{0, 1.9f, 1.25f, 0.6f, 0.8f}, {1.1f, 1.65f, 1.4f, 0.5f, 0.7f}, {2.4f, 1.75f, 0.9f, 0.45f, 0.6f}, {3.1f, 2.1f, 0.4f, 2.4f, 0.5f}},
            LONG = {{0, 1.9f, 1.5f, 0.6f, 0.8f}, {1.3f, 1.4f, 1.1f, 0.9f, 0.75f}};

    private static final String[] MONOCLE = {
            ".bbbb.",
            "b....a",
            "b....a",
            "a....a",
            "a....a",
            ".aaaa."}, GLASS_EYE = {
            ".aaaa.",
            "aaaaaa",
            "aaaaaa",
            "bbbbbb",
            "bbbbbb",
            ".bbbb."};

    /** A monocle on a chain and a moustache, a different one in every style. */
    static void gentleman(Brush b, float t, Motion m) {
        int longOne = 5, golden = 6;
        float[][] hair = switch (m.style) {
            case 1 -> PENCIL;
            case 2 -> WALRUS;
            case 3 -> CHEVRON;
            case 4 -> TWISTED;
            case 5 -> LONG;
            default -> HANDLEBAR;
        };
        int c = m.pick(0x4A2E1C, 0x1A171C, 0xB4B8C2, 0x7A4A26, 0x241E22, 0x17151A, 0xF4BC3C), rim = m.pick(0xE0A030, 0x23262E, 0xC4CCDA, 0xE0A030, 0xE0A030, 0xC02430, 0xFFFFFF);
        // it twitches a little
        float lift = 0.12f * wave(t, 0.4f) + (fract(t * 0.17f) > 0.92f ? 0.2f * wave(t, 5) : 0);
        b.skin(m.style == golden ? METAL : FUR);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < hair.length; i++) {
                float[] k = hair[i];
                b.box(s > 0 ? k[0] : -k[0] - k[2], k[1] - 0.25f + (i > 1 ? lift : 0), 3.6f, k[2], k[3], 0.4f + k[4], i % 2 == 0 ? c : mix(c, 0xFFFFFF, 0.1f));
            }
            if (m.style == longOne) {
                b.push().move(s * 2.1f, 1.6f, 4.4f).turnZ(s * 4 + m.swayX * 14).turnX(6 * wave(t + s * 0.1f, 0.5f) - m.swayZ * 18);
                b.box(-0.35f, -2.4f, -0.35f, 0.7f, 2.5f, 0.7f, c).box(-0.25f, -4.2f, -0.25f, 0.5f, 1.9f, 0.5f, mix(c, 0xFFFFFF, 0.1f)).pop();
            }
        }
        b.skin(SMOOTH).pixels(MONOCLE, 0.5f, 2.25f, 4.05f, 0.5f, 0.6f, rim, mix(rim, 0xFFFFFF, 0.5f));
        b.bright(true).pixels(GLASS_EYE, 0.5f, 2.25f, 4.3f, 0.5f, 0, 0x48D8F0FF, 0x38A8D8F8).bright(false);
        if (b.rough) return;
        Glasses.gleam(b, GLASS_EYE, false, 0.5f, 2.25f, 4.36f, 0.5f, t, 0.85f);
        // the chain swings
        float swing = 0.5f * wave(t, 0.5f) + m.swayX * 2;
        for (int i = 0; i < 6; i++) b.cube(3.7f + 0.16f * i + swing * i * 0.07f, 3 - i * 0.8f, 4.5f - i * 0.12f, i % 2 == 0 ? 0.3f : 0.5f, i % 2 == 0 ? 0.8f : 0.5f, 0.3f, i % 2 == 0 ? rim : mix(rim, 0xFFFFFF, 0.5f));
        b.skin(GRAIN);
    }

    // ---------- beards ----------

    /** A big beard that swings with the head. The dwarf has braids with golden beads, the frosty one is full of ice. */
    static void beard(Brush b, float t, Motion m) {
        int dwarf = 4, frosty = 5, wizard = 6;
        int c = m.pick(0xFFFFFF, 0x7A4C2C, 0xD86E2C, 0x2C2830, 0xBE7430, 0xD4F0FC, 0xBEC2CE, m.color), dark = mix(c, m.style == 0 || m.style == frosty ? 0x7A94C0 : 0, 0.2f), light = mix(c, 0xFFFFFF, 0.18f);
        b.skin(FUR).box(-4.5f, 0, 3.4f, 9, 1.75f, 1.45f, dark);
        for (int s = -1; s <= 1; s += 2) {
            // up to the ears, the moustache and the brows
            b.box(s > 0 ? 3.6f : -4.6f, 0.25f, 1.75f, 1, 4, 2, dark);
            b.box(s > 0 ? 0 : -1.9f, 1.55f, 4.4f, 1.9f, 1, 1.3f, light).box(s > 0 ? 1.7f : -3.4f, 1.15f, 4.4f, 1.7f, 0.95f, 1.1f, c).box(s > 0 ? 3.2f : -4.3f, 1.5f, 4.2f, 1.1f, 0.8f, 0.9f, light);
            b.box(s * 2.2f - 1.2f, 4.75f, 3.9f, 2.4f, 0.65f, 0.75f, c);
        }
        int parts = b.rough ? 2 : m.style == wizard ? 6 : 4;
        float high = b.rough ? 2.6f : 1.4f;
        b.push().move(0, 0.4f, 4.2f);
        for (int i = 0; i < parts; i++) {
            float w = lerp(8.4f, 2.4f, i / (parts - 1f)), third = w / 3, thick = 1.7f - i * 0.18f;
            // the lower it hangs, the more it swings
            b.turnX(-(2.5f * wave(t - i * 0.2f, 0.5f) + m.swayZ * 7 + 2)).turnZ(m.swayX * 6 + 1.2f * wave(t - i * 0.2f, 0.35f));
            for (int k = -1; k <= 1; k++) b.box(k * third - third / 2, -high - (k == 0 ? 0.45f : 0), -0.75f - Math.abs(k) * 0.1f, third, high + (k == 0 ? 0.65f : 0.2f), thick + (k == 0 ? 0.25f : 0), k == 0 ? light : (i + k & 1) == 0 ? c : dark);
            if (m.style == frosty && !b.rough) for (int k = -1; k <= 1; k += 2) {
                b.push().move(k * w * 0.36f, -high, 0.3f).turnX(180).skin(GEM);
                b.taper(0, 0, 0, 0.7f, 0.7f, 1.6f - i * 0.2f, 0, 0, 0x8AD8F8);
                b.pop().skin(FUR);
            }
            b.move(0, -high, 0);
        }
        if (m.style == dwarf) b.skin(METAL).box(-1.2f, 0.4f, -0.95f, 2.4f, 0.8f, 1.7f, 0xF4BC3C).skin(FUR);
        b.pop();
        if (b.rough) return;
        if (m.style == dwarf) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 3.3f, 0.6f, 5).turnZ(-s * 3 + m.swayX * 12).turnX(5 * wave(t + s * 0.12f, 0.5f) - m.swayZ * 16);
            for (int i = 0; i < 3; i++) b.cube(0, -0.7f - i * 1.2f, 0, i % 2 == 0 ? 1.4f : 1.1f, 1.25f, i % 2 == 0 ? 1.1f : 0.9f, i % 2 == 0 ? light : c);
            b.skin(METAL).cube(0, -4, 0, 1.3f, 0.7f, 1.2f, 0xF4BC3C).skin(FUR).cube(0, -4.8f, 0, 0.9f, 1, 0.8f, c).pop();
        }
        if (m.style == frosty) Props.snow(b, t, 4, 5.5f, 7, 9, 0xFFFFFF, 44);
        b.skin(GRAIN);
    }

    /** Beards that are only painted on, with some thickness: 8 x 5 pixels from the chin up. b is the mouth. */
    private static final String[][] PAINTED = {{
            "..abba..",
            "..aaaa.."}, {
            "a......a",
            "aaaaaaaa",
            "aaabbaaa",
            "aaaaaaaa"}, {
            "..aaaa..",
            "..abba..",
            "...aa...",
            "...aa..."}, {
            "a......a",
            "aacccaaa",
            "aacbbcaa",
            "aaaaaaaa"}, {
            "a......a",
            "a......a",
            "aa....aa",
            "aa....aa",
            "a......a"}, {
            ".aaaaaa.",
            ".a.bb.a.",
            "........"}, {
            "a......a",
            "aaaaaaaa",
            "aa.bb.aa",
            ".aaaaaa.",
            "..a..a.."}, {
            "a......a",
            "aaaaaaaa",
            "aaabbaaa",
            "aaaaaaaa"}};

    /** The beard everybody knows from the very first skin, and seven more. */
    static void steve(Brush b, float t, Motion m) {
        int stubble = 3, viking = 6, c = m.color;
        int hair = m.pick(0x5A3A24, 0x3E2818, 0x1C181C, 0x5C3A2A1E, 0xC8642A, 0x6A4426, 0xE0B45A, mix(c, 0, 0.15f));
        b.skin(GRAIN);
        if (m.style == stubble) b.pixels(PAINTED[stubble], -4, 0, 4.06f, 1, 0, hair, 0x9C5A4C, 0x3C3A2A1E);
        else b.pixels(PAINTED[Math.floorMod(m.style, PAINTED.length)], -4, m.style == viking ? -1 : 0, 3.6f, 1, 0.7f, hair, 0x9C5A4C);
        if (m.style != viking) return;
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.5f, -0.9f, 4).turnX(5 * wave(t + s * 0.1f, 0.5f) - m.swayZ * 18).turnZ(m.swayX * 14);
            b.box(-0.5f, -1.4f, -0.4f, 1, 1.5f, 0.8f, hair).skin(METAL).box(-0.55f, -2, -0.45f, 1.1f, 0.65f, 0.9f, 0xC8D0DC).skin(GRAIN).box(-0.35f, -2.9f, -0.3f, 0.7f, 1, 0.6f, hair).pop();
        }
    }

    // ---------- chewing gum ----------

    private static final String[] SPLAT = {
            "..a..a.",
            ".aaaaa.",
            "aaaaaaa",
            ".aaaaaa",
            "aa.aa..",
            "....a.."};

    /** A bubble that grows, bursts and sticks to the face. The green one is alive. */
    static void gum(Brush b, float t, Motion m) {
        int slime = 2, rainbow = 3;
        float p = fract(t / 5.2f), grow = p < 0.72f ? smooth(p / 0.72f) : 0, r = 0.4f + 2.5f * grow * (1 + 0.03f * wave(t, 2)), pop = part(p, 0.72f, 0.86f);
        int c = m.pick(0xFF7DB8, 0x56B4FF, 0x6CC85A, hue(t * 0.2f), m.color);
        b.skin(SMOOTH);
        if (p >= 0.72f) {
            for (int i = 0; i < (b.rough ? 4 : 10) && pop < 1; i++) {
                float a = i * 137.5f, h = 1 - 2 * (i + 0.5f) / 10, q = (float) Math.sqrt(1 - h * h), d = 2.5f + 4.5f * out(pop);
                b.cube(sin(a) * q * d, 1.5f + h * d - 5 * pop * pop, 6.6f + cos(a) * q * d, 0.8f * (1 - pop), m.style == rainbow ? hue(i / 10f) : c);
            }
            // the rest hangs around the mouth for a moment
            float old = b.fade(1 - part(p, 0.94f, 1));
            b.pixels(SPLAT, -1.75f, 0, 4.07f, 0.5f, 0, c).unfade(old);
            return;
        }
        b.push().move(0, 1.6f, 4.05f + r).size(r);
        if (m.style == slime) {
            // like the real ones: a dark core with a face in a cube of jelly
            b.cube(0, -0.1f, 0, 1.2f, 0x4E9C40).cube(0, 0, 0, 2, 0x906CC85A);
            for (int s = -1; s <= 1; s += 2) tile(b, s * 0.35f - 0.15f, 0.05f, 0.62f, 0.3f, blinks(t, 41) ? 0.06f : 0.3f, 0x16301A);
            tile(b, 0, -0.3f, 0.62f, 0.15f, 0.15f, 0x16301A);
        } else {
            // a ball out of boxes: a cube and three bars through it
            b.cube(0, 0, 0, 1.7f, mix(c, 0, 0.05f)).cube(0, 0, 0, 2, 1.2f, 1.2f, c).cube(0, 0, 0, 1.2f, 2, 1.2f, mix(c, 0xFFFFFF, 0.12f)).cube(0, 0, 0, 1.2f, 1.2f, 2, c);
        }
        b.bright(true);
        tile(b, -0.6f, 0.3f, 1.02f, 0.3f, 0.3f, 0xE0FFFFFF);
        tile(b, -0.3f, 0.6f - 0.15f, 1.03f, 0.2f, 0.15f, 0xE0FFFFFF);
        b.bright(false).pop().skin(GRAIN);
    }

    // ---------- paint ----------

    /** Paint for a clown: 16 x 14 small pixels from the chin up. a is red, b blue, c white, d black. */
    private static final String[][] CLOWNS = {{
            "................",
            "................",
            "................",
            "...b........b...",
            "...b........b...",
            "................",
            "................",
            "................",
            ".aa..........aa.",
            "aaaa........aaaa",
            ".aac........caa.",
            "...ca......ac...",
            "...ccaaaaaacc...",
            ".....cccccc....."}, {
            "................",
            "................",
            "................",
            "..bb........bb..",
            ".b............b.",
            "................",
            "................",
            "................",
            "...b........b...",
            "...b........b...",
            ".....cccccc.....",
            "....caaaaaac....",
            "...ca......ac...",
            "...ac......ca..."}, {
            "................",
            "................",
            "aaaaaaaadddddddd",
            "aaaaaaaadddddddd",
            "aaacaaaadddadddd",
            "aacccaaaddaaaddd",
            "aa....aadd....dd",
            "aa....aadd....dd",
            "aacccaaaddaaaddd",
            "aaacaaaadddadddd",
            "aacaaaaaddddddcd",
            "aaccaaaadddddccd",
            "aaacccccccccccdd",
            "aaaaaaaadddddddd"}, {
            "................",
            "................",
            "cccaccccccccaccc",
            "cccaccccccccaccc",
            "cccaccccccccaccc",
            "cddaddccccddaddc",
            "cd....dccd....dc",
            "cd....dccd....dc",
            "cddaddccccddaddc",
            "cccaccccccccaccc",
            "aaccccccccccccaa",
            "aaaddddddddddaaa",
            "caaadadadadaaaac",
            "ccaaaaaaaaaaaacc"}};

    /** A red nose that can be squeezed, with paint around it. */
    static void clown(Brush b, float t, Motion m) {
        int sad = 1, jester = 2, creepy = 3, reindeer = 4, rainbow = 5;
        int nose = m.pick(0xF0283A, 0xF0283A, 0xF4BC3C, 0xC00E1E, 0xFF2A2A, hue(t * 0.25f), m.color);
        b.skin(SMOOTH);
        if (m.style != reindeer) {
            int paint = m.style <= creepy ? m.style : 0;
            b.pixels(CLOWNS[paint], -4, 0, 4.06f, 0.5f, 0, m.style == jester ? 0xD8283A : m.style == rainbow ? hue(t * 0.25f + 0.33f) : m.style == 6 ? m.color : 0xE8303E, m.style == rainbow ? hue(t * 0.25f + 0.66f) : 0x2E7CE8, 0xF8F6F2, 0x1C1A22);
        }
        // honk
        float squeeze = fract(t * 0.16f) > 0.9f ? 0.25f * Math.abs(wave(t, 1.6f)) : 0;
        b.push().move(0, 2.8f, 4).size(1 + squeeze, 1 - squeeze, 1 - squeeze * 0.6f).bright(m.style == reindeer);
        b.cube(0, 0, 0.75f, 2, 1.5f, 1.5f, nose).cube(0, 0, 0.7f, 1.5f, 2, 1.4f, mix(nose, 0, 0.1f)).cube(0, 0, 0.8f, 1.45f, 1.45f, 1.9f, mix(nose, 0xFFFFFF, 0.1f));
        b.bright(true);
        tile(b, -0.55f, 0.2f, 1.78f, 0.4f, 0.4f, 0xE8FFFFFF);
        b.bright(false).pop();
        if (m.style == reindeer) {
            halo(b, 0, 2.8f, 5.9f, 8, 0xFF2020, 0.5f + 0.2f * wave(t, 0.7f));
            if (!b.rough) Props.snow(b, t, 5, 6, 9, 9, 0xFFFFFF, 47);
        }
        if (m.style == sad) {
            // a tear rolls down
            float q = fract(t * 0.3f), old = b.fade(4 * (1 - q));
            b.box(-3.25f, 2.6f - 3.6f * in(q), 4.1f, 0.75f, 0.9f, 0.3f, 0x6CC4FF).unfade(old);
        }
        b.skin(GRAIN);
    }

    /** Animal faces: 16 x 14 small pixels. a is the nose, b the lines, c the cheeks, d and e the fur. */
    private static final String[][] ANIMALS = {{
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".cc...aaaa...cc.",
            "cccc...aa...cccc",
            ".cc.b..bb..b.cc.",
            "....bbb..bbb....",
            "................",
            "................"}, {
            "..b....bb....b..",
            "...b...bb...b...",
            "................",
            "................",
            "................",
            "................",
            "................",
            "bb............bb",
            "......aaaa......",
            "bbb....aa....bbb",
            "....b..bb..b....",
            "bb..bbb..bbb..bb",
            "................",
            "................"}, {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".cc...aaaa...cc.",
            "cccc...aa...cccc",
            ".cc.b..bb..b.cc.",
            "....bbbddbbb....",
            "......bddb......",
            "......bddb......"}, {
            "................",
            "................",
            "................",
            "e..............e",
            "ee............ee",
            "eee..........eee",
            "ee............ee",
            "ee............ee",
            "eeddddddddddddee",
            "edddddbbbbddddde",
            "dddddddbbddddddd",
            ".dddbdd..ddbddd.",
            "..dddbbbbbbddd..",
            "....dddddddd...."}, {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".cc..........cc.",
            "cccc.b....b.cccc",
            ".cc..........cc.",
            "b..............b",
            ".bbbbbbbbbbbbbb.",
            "...dddddddddd..."}};

    /** Painted animals with whiskers that twitch. */
    static void catface(Brush b, float t, Motion m) {
        int tiger = 1, bunny = 2, fox = 3, frog = 4, black = 5;
        int nose = m.pick(0xFF7AA8, 0xE86A7A, 0xFF9DB0, 0x1E181C, 0x1F9D58, 0x1C1820, m.color), line = m.pick(0x6A3A44, 0x2A1A16, 0x7A5A60, 0x1E181C, 0x14542E, 0x1C1820, mix(m.color, 0, 0.45f));
        int cheek = m.style == black ? 0x503A3444 : m.style == 6 ? alpha(m.color, 0.5f) : 0xB0FF8AA8;
        b.skin(SMOOTH).pixels(ANIMALS[m.style < black ? m.style : 0], -4, 0, 4.06f, 0.5f, 0, nose, line, cheek, m.style == frog ? 0xD9FFE4 : 0xFFFAF2, 0xF08A32);
        if (m.style == black || m.style == 6) for (int s = -1; s <= 1; s += 2) {
            // a line that makes the eyes longer
            tile(b, s * 3.6f - 0.4f, 4, 4.07f, 0.8f, 0.5f, line);
            tile(b, s * 3.9f - 0.3f, 4.5f, 4.07f, 0.6f, 0.5f, line);
        }
        if (m.style == bunny) b.box(-0.5f, 0, 4, 1, 1.25f, 0.4f, 0xFFFFFF);
        if (m.style != frog) b.box(-0.75f, 2.4f, 3.9f, 1.5f, 0.65f, 0.6f, nose);
        else {
            // little eyes on the forehead
            for (int s = -1; s <= 1; s += 2) {
                b.box(s * 2.5f - 1, 7.2f, 3.6f, 2, 1.6f, 1.2f, 0x4ADE80);
                tile(b, s * 2.5f - 0.5f, 7.4f, 4.83f, 1, blinks(t, 51) ? 0.2f : 1, 0x0E2418);
                if (!blinks(t, 51)) tile(b, s * 2.5f - 0.5f, 8, 4.85f, 0.4f, 0.4f, 0xF4FFE8);
            }
            return;
        }
        int hair = m.style == black || m.style == fox ? 0x2A242C : m.style == tiger ? 0xFFFAF2 : 0xF6F2EE;
        float twitch = fract(t * 0.23f) > 0.9f ? 5 * wave(t, 6) : 1.5f * wave(t, 0.4f);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < (b.rough ? 1 : 3); i++) {
            b.push().move(s * 2.6f, 2.4f - i * 0.6f, 4.15f).turnZ(s * (9 - i * 9 + twitch)).turnY(s * 12);
            b.box(s > 0 ? 0 : -3.8f, -0.1f, 0, 3.8f, 0.2f, 0.2f, hair).pop();
        }
        b.skin(GRAIN);
    }

    /** Paint for a fight: 16 x 14 small pixels from the chin up. */
    private static final String[][] WAR = {{
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "aaaa........aaaa",
            "................",
            "aaaa........aaaa",
            "................",
            "................",
            "................",
            "................"}, {
            "aaaaaaaa........",
            "aaaaaaaa........",
            "aaaaaaaa........",
            "aaaaaaaa........",
            "aaaaaaaab.......",
            "aaaaaaaab.......",
            "aaaaaaaa........",
            "aa....a.........",
            "aa....aa...bb...",
            "aaaaaaaa..b..b..",
            "aaaaaaa...b.....",
            "aaaaaaaa...bb...",
            "aaaaaaaa........",
            "aaaaaaaa........"}, {
            "......b..b......",
            ".b.....bb.....b.",
            "..b....bb....b..",
            "................",
            "................",
            "................",
            "................",
            "................",
            "aaa..........aaa",
            "..aaa......aaa..",
            "bb............bb",
            "..bb........bb..",
            ".......bb.......",
            "......abba......"}, {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "aaaaa......aaaaa",
            "aaaaa......aaaaa",
            ".aaa........aaa.",
            "................",
            "................",
            "................",
            "................"}, {
            ".........a......",
            ".........a..a...",
            "..........a.a..a",
            "..........a..a.a",
            "..........a..a.a",
            "...........a..aa",
            "...........a..a.",
            "...........a..a.",
            "............a..a",
            "............a..a",
            "............a...",
            ".............a..",
            "................",
            "................"}, {
            "................",
            "................",
            "................",
            "aaaaaaaaaaaaaaaa",
            "aa....aaaa....aa",
            "aa....aaaa....aa",
            "aaaaaaaaaaaaaaaa",
            ".aaaaaa..aaaaaa.",
            "...aa......aa...",
            "................",
            "................",
            "................",
            "................",
            "................"}, {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".a.a.a....a.a.a.",
            ".aaaaa....aaaaa.",
            "..aaa......aaa..",
            "..aaa......aaa..",
            "...a........a...",
            "................",
            "................"}};

    /** Colors in the face, each style has another pattern. */
    static void warpaint(Brush b, float t, Motion m) {
        int stripes = 0, theme = 7, c = m.pick(0xD0202C, 0x2A66D0, 0xE0522A, 0x15131A, 0xB01420, 0x17151C, 0x4ADE80, m.color), second = m.pick(0xD0202C, 0xFFFFFF, 0xF6EEDC, 0, 0, 0, 0, 0);
        // every pattern goes down so far that the eyes stay free
        float low = m.pick(2, 0, 1, 2, 0, 3, 2, 2) * 0.5f;
        b.skin(FUR).pixels(WAR[m.style < theme ? m.style : stripes], -4, 0.5f - low, 4.06f, 0.5f, 0, c, second);
        if (b.rough) return;
        // fresh paint runs down a little
        if (m.style == stripes || m.style == theme) for (int s = -1; s <= 1; s += 2) {
            tile(b, s * 3.25f - 0.25f, 2.25f, 4.065f, 0.5f, 0.25f, c);
            tile(b, s * 2.75f - 0.25f, 1.25f, 4.065f, 0.5f, 0.25f, c);
        }
        b.skin(GRAIN);
    }
}
