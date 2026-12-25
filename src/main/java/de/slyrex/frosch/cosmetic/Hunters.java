package de.slyrex.frosch.cosmetic;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Finishers in which something comes for the ghost: a shark, death, a kraken, TNT and a boxing glove. Listed in {@link Finishers}. */
final class Hunters {
    private Hunters() {
    }

    // ---------- shark ----------

    /** Back, fins, belly, eye, then the water from dark to light. */
    private static final int[] BLUE = {0x4F86BE, 0x376594, 0xEDF4F8, 0x0E1014, 0x1D5CA6, 0x2874C0, 0x3A8FD6, 0x5BB2EC, 0xDDF5FF},
            GREAT_WHITE = {0x76838E, 0x56626C, 0xF6F8F8, 0x0E1014, 0x17506A, 0x1F6880, 0x2F869C, 0x4DA8B8, 0xE4FBFF},
            HAMMER = {0x8A8F6E, 0x676C50, 0xE9E6CC, 0x15160E, 0x1B6E6A, 0x24877C, 0x37A28E, 0x5FC2A6, 0xE6FFF2},
            GOLDEN = {0xF4BC36, 0xC98A1C, 0xFFF1BE, 0x5A2E00, 0x0E8088, 0x149CA0, 0x2CBCB8, 0x62DCCF, 0xFFF3B0},
            VOID = {0x241833, 0x140D1E, 0x4A3170, 0xE77BFF, 0x05060F, 0x0A0E22, 0x10203A, 0x1C4A66, 0xA45CFF},
            MAGMA = {0x40272A, 0x2A181B, 0xFF8F2E, 0xFFE45A, 0xB8380A, 0xD9560C, 0xF27A14, 0xFFA62E, 0xFFE27A};

    /** Where the head of the shark breaks out of the pond, and the way of its jump: half of its width and its height. */
    private static final float JUMP = 1.02f, DIVE = 1.95f, WIDE = 36, HIGH = 31;

    /** A shark circles around the ghost, jumps out of the pond and swallows it. */
    static void shark(Brush b, float t, Motion m) {
        int[] c = m.palette(BLUE, GREAT_WHITE, HAMMER, GOLDEN, VOID, MAGMA);
        boolean hot = m.style >= 4;
        float wet = out(part(t, 0, 0.45f)) * (1 - in(part(t, 2.45f, 3)));
        // it jumps past the winner, not into their face
        b.push().turnY(-16);
        b.bright(hot).skin(SMOOTH);
        Scene.pool(b, t, 46 * wet, 4, 0.9f, c[4], c[5], c[6], c[7], c[8]);
        b.bright(false).skin(GRAIN);
        if (m.style == 4) stars(b, t, 40 * wet);

        // first only the fin goes around
        float round = part(t, 0.12f, 0.95f);
        if (round > 0 && round < 1) {
            float a = 210 - 400 * round, dive = Math.min(1, Math.min(round, 1 - round) * 7);
            for (int i = 1; i < 7; i++) b.push().turnY(a + i * 11).move(0, 0.5f, 28).turnY(45).box(-1, 0, -1, 7 - i * 0.8f, 0.3f, 3, c[8]).pop();
            b.push().turnY(a).move(0, -9 + 9 * dive, 28).turnY(-90).size(1.6f);
            b.on(0, 0, -1, 5, 1.6f, 11, c[0]);
            fin(b, 1.6f, c[1]);
            b.pop();
        }

        float chomp = 1.43f, eaten = part(t, chomp - 0.09f, chomp);
        float up = part(t, JUMP - 0.08f, DIVE + 0.35f);
        if (up > 0 && up < 1) {
            int[] mark = Scene.mark(b);
            float open = 38 * smooth(part(t, JUMP + 0.05f, chomp - 0.1f)) * (1 - part(t, chomp - 0.05f, chomp + 0.01f)) + 3 * Scene.ring(t - chomp, 9, 9);
            jump(b, t, -34 + 292 * lerp(up, smooth(up), 0.35f), open, c, m.style);
            Scene.bury(b, mark);
        }
        if (eaten < 1) {
            // it looks at the fin, is afraid and gets sucked into the mouth
            b.push().move(-9 * eaten, 28 * eaten, 0).turnY(16 + 40 * wave(t, 1.1f) * part(t, 0.25f, 0.5f)).size(1 - 0.8f * eaten);
            Scene.ghost(b, 0xCDEBFF, 0.72f * part(t, 0, 0.12f), 12 + 130 * smooth(part(t, 0.95f, 1.2f)) + 8 * wave(t, 6) * part(t, 0.9f, 1), 0, t < 0.5f ? Scene.CALM : Scene.SCARED);
            b.pop();
        }
        Scene.pieces(b, t - chomp, 0.6f, 12, 70, 60, 2.6f, 11, 0xE6F6FF, 0xBFE4FF);
        Scene.flash(b, t - chomp, 30, 90, 0xFFFFFF);
        splash(b, t - JUMP, -35, 0.8f, c);
        splash(b, t - DIVE, 35, 1, c);
        // it is full
        for (int i = 0; i < 5; i++) {
            float p = part(t, 2.2f + i * 0.07f, 2.5f + i * 0.09f);
            if (p > 0 && p < 1) b.cube(22 + 7 * rnd(i, -1, 1), 1 + 13 * p, 6 * rnd(i + 5, -1, 1), (1.5f + 2 * rnd(i + 9)) * (p > 0.85f ? 1.5f : 1), alpha(c[8], 0.8f));
        }
        b.pop();
    }

    /** Small stars in the black pond. */
    private static void stars(Brush b, float t, float r) {
        int[] c = {0x9BE8FF, 0xFFFFFF, 0xD59BFF, 0x7BFFC8};
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 26; i++) {
            float x = (float) Math.floor(rnd(i, -1, 1) * r * 0.75f), z = (float) Math.floor(rnd(i + 40, -1, 1) * r * 0.75f), a = hill(fract(t * 0.6f + rnd(i + 80)));
            if (a > 0.25f && Math.abs(x) + Math.abs(z) < r) b.push().move(x, 0.5f, z).turnX(-90).pixels(DOT, 0, 0, 0, a > 0.7f ? 2 : 1, 0, c[i % 4]).pop();
        }
        b.bright(false).skin(GRAIN);
    }

    private static final String[] DOT = {"a"};

    /** The fin on the back: steps that lean backwards. s is its thickness. */
    private static void fin(Brush b, float s, int color) {
        b.on(0, 1.2f, -1, s, 2.2f, 6, color).on(0, 3.4f, -1.8f, s, 2, 4.4f, color).on(0, 5.4f, -2.6f, s, 1.6f, 2.8f, color).on(0, 7, -3.2f, s, 1, 1.6f, color);
    }

    private static final String[] GILLS = {"a.a.a", "a.a.a", "a.a.a", "..a.a"}, SCAR = {"..a", ".a.", "a..", ".a."}, CRACKS = {"a..a....a", "aa.a...aa", ".aaaa..a.", "....aaaa."};

    /** The shark on its way through the air: every part of the body follows the head. angle: where the head is, 0 left and 180 right on the ground. */
    private static void jump(Brush b, float t, float angle, float open, int[] c, int style) {
        float s = 1.75f, perPixel = 57.3f / 34 * s;
        // where the parts end, behind the nose
        float[] way = {0, 8, 17, 24, 30};
        float[] x = new float[5], y = new float[5];
        for (int i = 0; i < 5; i++) {
            float a = angle - way[i] * perPixel;
            x[i] = -WIDE * cos(a);
            y[i] = 1 + HIGH * sin(a);
        }
        for (int i = 0; i < 4; i++) {
            float dx = x[i] - x[i + 1], dy = y[i] - y[i + 1], swim = 7 * wave(t - i * 0.09f, 1.7f) * i / 3;
            // a turn around x lifts the nose; it goes on beyond 90 degrees when the shark comes out of the ground
            b.push().move(x[i + 1], y[i + 1], 0).turnZ((float) Math.toDegrees(Math.atan2(dy, dx))).turnY(90).size(s).turnY(swim);
            switch (i) {
                case 0 -> head(b, t, open, c, style);
                case 1 -> {
                    b.box(-4, -1.2f, -0.4f, 8, 5, 9.8f, c[0]).box(-3.7f, -3.6f, -0.2f, 7.4f, 2.5f, 9.3f, c[2]);
                    b.push().move(0, 2.6f, 5);
                    fin(b, 1.4f, c[1]);
                    b.pop();
                    for (int k = -1; k <= 1; k += 2) {
                        b.push().move(k * 4.03f, -0.7f, 4.6f).turnY(k * 90).bright(style >= 4).pixels(style == 5 ? CRACKS : GILLS, style == 5 ? -4 : -2.5f, 0, 0, 1, 0, style == 5 ? 0xFF9A30 : style == 4 ? 0xB05CFF : c[1]).bright(false).pop();
                        b.push().move(k * 3.4f, -1.6f, 5.6f).turnZ(-k * (28 + 5 * wave(t, 1.3f))).turnY(k * 24);
                        b.box(k > 0 ? 0 : -6.5f, -0.5f, -2, 6.5f, 1, 3.6f, c[1]).box(k > 0 ? 6 : -9, -0.45f, -2.4f, 3, 0.9f, 2.4f, c[1]).pop();
                    }
                }
                case 2 -> {
                    b.box(-3.1f, -0.8f, -0.3f, 6.2f, 4.2f, 7.6f, c[0]).box(-2.8f, -2.8f, -0.2f, 5.6f, 2.1f, 7.3f, c[2]).box(-0.6f, 3.2f, 0.4f, 1.2f, 1.6f, 2.2f, c[1]);
                    if (style == 1) for (int k = -1; k <= 1; k += 2) b.push().move(k * 3.13f, 0, 3.4f).turnY(k * 90).pixels(SCAR, -1.5f, 0, 0, 0.8f, 0, 0xB4BDC4).pop();
                }
                default -> {
                    b.box(-1.9f, -1, -0.4f, 3.8f, 3.2f, 6.8f, c[0]).box(-1.7f, -2, -0.2f, 3.4f, 1.1f, 6.2f, c[2]);
                    b.push().move(0, 0.8f, 0.4f).turnY(swim * 2);
                    b.box(-0.6f, 0, -3.4f, 1.2f, 3, 3.6f, c[1]).box(-0.55f, 2.6f, -5.2f, 1.1f, 3, 3, c[1]).box(-0.5f, 5.2f, -6.6f, 1, 2, 2, c[1]);
                    b.box(-0.6f, -3, -3.2f, 1.2f, 3, 3.2f, c[1]).box(-0.55f, -5, -4.4f, 1.1f, 2.4f, 2.4f, c[1]).pop();
                }
            }
            b.pop();
        }
    }

    private static final String[] TEETH = {"a.a.a.a", "a.a.a.a"}, LOW_TEETH = {".a.a.a."}, EYE = {"ab", "aa"}, BROW = {"aa..", ".aaa"};

    /** The head of the shark, its neck at 0, 0, 0 and its nose 8 further on. */
    private static void head(Brush b, float t, float open, int[] c, int style) {
        // the upper half goes up a little, the jaw goes down
        b.push().turnX(-open * 0.45f);
        b.box(-3.5f, -0.4f, -0.4f, 7, 4, 6.4f, c[0]).box(-2.8f, 0, 6, 5.6f, 3, 2.2f, c[0]).box(-3.2f, -1, 0, 6.4f, 0.7f, 5.8f, 0x9A2F3F);
        b.push().move(0, -2, 5.75f).pixels(TEETH, -3.5f, 0, 0, 1, 0.5f, 0xFFFFFF).pop();
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 3, -2, 2.6f).turnY(k * 90).pixels(TEETH, -3.5f, 0, 0, 1, 0.45f, 0xFFFFFF).pop();
            if (style == 2) {
                // a hammerhead has its eyes far outside
                b.box(k > 0 ? 3.2f : -8.2f, 0.4f, 2.2f, 5, 2, 3.4f, c[0]).box(k * 8.1f - 0.4f, 0.8f, 3.2f, 0.8f, 1.4f, 1.6f, c[3]);
                continue;
            }
            b.push().move(k * 3.53f, 0.9f, 3.6f).turnY(k * 90).bright(style >= 4).pixels(EYE, k > 0 ? -1.5f : -0.5f, 0, 0, 1, 0, c[3], 0xFFFFFF).bright(false);
            b.pop();
            b.push().move(k * 3.55f, 2.3f, 3.6f).turnY(k * 90).size(k, 1, 1).pixels(BROW, -2, 0, 0.02f, 1, 0, c[1]).pop();
        }
        b.pop();
        b.push().move(0, -0.8f, 0).turnX(open);
        b.box(-3.1f, -2, 0, 6.2f, 1.5f, 6, c[2]).box(-2.4f, -1.9f, 5.8f, 4.8f, 1.2f, 1.2f, c[2]).box(-2.4f, -0.6f, 0.5f, 4.8f, 0.4f, 5, 0xD8606E);
        b.pixels(LOW_TEETH, -3.5f, -0.6f, 5.5f, 1, 0.5f, 0xFFFFFF);
        for (int k = -1; k <= 1; k += 2) b.push().move(k * 2.7f, -0.6f, 2.8f).turnY(k * 90).pixels(LOW_TEETH, -3.5f, 0, 0, 1, 0.45f, 0xFFFFFF).pop();
        b.pop();
    }

    /** Water that is thrown up: a crown of square posts and drops. */
    private static void splash(Brush b, float age, float x, float size, int[] c) {
        if (age <= 0 || age > 0.9f) return;
        b.push().move(x, 0, 0).size(size).skin(SMOOTH);
        float p = age / 0.6f;
        if (p < 1) for (int i = 0; i < 16; i++) {
            float h = (i % 2 == 0 ? 21 : 12) * hill(0.1f + 0.9f * p) * rnd(i + 3, 0.75f, 1.2f), w = 5.4f * (1 - 0.65f * p * p);
            b.push().turnY(i * 22.5f).move(0, 0, 9 + 13 * out(p)).turnX(26 * p);
            b.on(0, 0, 0, w, h * 0.65f, w, c[6]).on(0, h * 0.65f, 0.6f, w * 0.7f, h * 0.35f, w * 0.7f, c[7]).on(0, h, 0.9f, w * 0.7f, w * 0.5f, w * 0.7f, c[8]).pop();
        }
        Scene.toss(b, age, 0.9f, 22, 55, 135, 31, (i, k) -> b.cube(0, 1, 0, rnd(i, 1.4f, 3.2f), c[6 + i % 3]));
        b.pop();
        b.push().move(x, 0, 0);
        Scene.wave(b, age / 0.6f, 34 * size, 4, c[8]);
        b.pop();
    }

    // ---------- reaper ----------

    /** Robe, its trim, bone, dark bone, light of the soul, steel, edge of the blade. */
    private static final int[] BLACK = {0x1B1824, 0x40385A, 0xE8E1CE, 0xB9AF98, 0x7DF5C8, 0x6B7386, 0xDDE6F2},
            WHITE = {0xE4E0EC, 0xE0B24A, 0x35323C, 0x201E26, 0xFFD66B, 0xC79A3A, 0xFFF0C0},
            BLOOD = {0x5C1019, 0x98222D, 0xDCD0BA, 0xA8987E, 0xFF4540, 0x4A3438, 0xFF9088},
            FROST = {0x2C5A88, 0xA6E2F8, 0xE6F7FF, 0x9CC4DC, 0x9BF2FF, 0x6FB4DC, 0xF2FDFF},
            PUMPKIN = {0x2A1C17, 0x5A3A22, 0xE8842A, 0xB55A14, 0xFFC93A, 0x6B5A4A, 0xFFE2A0};

    private static final String[] SKULL = {"aaaaaaaa", "aaaaaaaa", "accaacca", "acEaaEca", "aaaccaaa", "baaaaaab", "bcacacab", ".bbbbbb."},
            CARVED = {"aabaabaa", "aabaabaa", "aEbaabEa", "EEEabEEE", "aabEEbaa", "EabaabaE", "EEEEEEEE", "aEEaaEEa"},
            HEM = {"aaaaaaaaaaaa", "aaaaaaaaaaaa", "aa.aaaa.aaaa", "a..aaa..aa.a", "a...a....a.."},
            BLADE = {".......aaaaaaaa...", "....aaabbbbbbbbaa.", "..aabbbbbbbbbbbbba", ".abbbbcccccccbbbba", ".abbcc......ccbbba", "abbc..........cbba", "abc............ca.", "ac................", "a.................", "a................."};

    /** Death rises behind the ghost, cuts the soul off with a scythe and locks it into a lantern. */
    static void reaper(Brush b, float t, Motion m) {
        int[] c = m.palette(BLACK, WHITE, BLOOD, FROST, PUMPKIN, BLACK.clone());
        if (m.style == 5) {
            c[1] = mix(m.color, 0, 0.35f);
            c[4] = m.color;
        }
        int glow = c[4];
        float cut = 0.95f, come = out(part(t, 0.05f, 0.6f)), go = in(part(t, 2.55f, 3.15f)), here = come * (1 - go), caught = part(t, 2.02f, 2.1f);
        b.skin(SMOOTH);
        int n = 2 * (int) Math.ceil(11 * here);
        Scene.floor(b, 0.3f, n, 4, (x, y) -> {
            float d = Scene.far(x, y, n) + 2.2f * noise(t * 1.6f, x * 7 + y * 31), edge = 11 * here;
            return d > edge ? 0 : d > edge - 1.4f ? alpha(mix(glow, 0, 0.45f), 0.7f) : alpha(mix(glow, 0x0B0A12, 0.86f + 0.1f * noise(t + x * 0.3f, y * 5)), 0.85f);
        });
        b.skin(GRAIN);
        Scene.mist(b, t, 12, 42, 0.34f * here, 61, mix(glow, 0x20202A, 0.7f));

        int[] mark = Scene.mark(b);
        b.push().move(-3, 7 - 62 * (1 - come) - 66 * go + 1.4f * wave(t, 0.45f), -21).turnY(4 + 3 * wave(t, 0.3f)).size(1.5f);
        robe(b, t, c, m.style);
        // the scythe: it goes back, then it cuts flat from the left to the right
        float back = smooth(part(t, 0.5f, 0.9f)), swing = out(part(t, cut, cut + 0.17f)), rest = smooth(part(t, 1.5f, 2));
        float yaw = lerp(-38 - 52 * back + 172 * swing, -38, rest), tilt = lerp(12 + 26 * back + 50 * swing, 12, rest);
        b.push().move(-4.5f, 18, 0.5f).turnY(yaw).turnX(tilt);
        b.box(-1.6f, -2, 0, 3.4f, 3.6f, 7, c[0]).box(-2.1f, -2.6f, 6, 4.4f, 4.6f, 3, c[1]).box(-1, -1.2f, 8.6f, 2.2f, 2.2f, 3, c[2]);
        b.push().move(0, 0, 10.2f).skin(WOOD).box(-0.7f, -17, -0.7f, 1.4f, 35, 1.4f, 0x5A3E2A).skin(METAL);
        b.box(-1, 14.5f, -1, 2, 2.6f, 2, c[1]).turnY(180).pixels(BLADE, -15.6f, 10.4f, -0.45f, 1, 0.9f, mix(c[5], 0, 0.25f), c[5], c[6]).skin(GRAIN);
        b.pop().pop();
        // the other hand holds a lantern and lifts it for the soul
        float lift = smooth(part(t, 1.3f, 1.8f));
        b.push().move(5, 17.5f, 0.5f).turnY(30 - 14 * lift).turnX(34 - 50 * lift);
        b.box(-1.8f, -2, 0, 3.4f, 3.6f, 7, c[0]).box(-2.3f, -2.6f, 6, 4.4f, 4.6f, 3, c[1]).box(-1.1f, -1.2f, 8.6f, 2.2f, 2.2f, 2.6f, c[2]);
        b.move(0, -1, 10.6f).turnX(-34 + 50 * lift).turnZ(8 * wave(t, 0.8f));
        lantern(b, glow, 0.25f + 0.75f * caught);
        b.pop();
        b.pop();
        Scene.bury(b, mark);

        // the cut goes through the ghost: the body falls apart, the soul is free
        float age = t - cut - 0.05f;
        if (age < 0) {
            b.push().turnY(150 * smooth(part(t, 0.62f, 0.8f)));
            Scene.ghost(b, 0xCDEBFF, 0.7f * part(t, 0, 0.12f), 12 + 110 * smooth(part(t, 0.72f, 0.86f)), 0, t < 0.45f ? Scene.CALM : Scene.SCARED);
            b.pop();
        }
        slash(b, t - cut, glow);
        Scene.pieces(b, age, 0.95f, 26, 42, 50, 3.4f, 21, 0xCDEBFF, 0x9CC9DE, 0x8E9AD0);
        Scene.wave(b, age / 0.5f, 58, 4, glow);
        Scene.flash(b, age, 20, 90, glow);
        float free = part(t, cut + 0.1f, 2.04f);
        if (free > 0 && free < 1) soul(b, t, free, glow);
        if (caught > 0) b.glow(13, 34 - 66 * go, 0, 34 * hill(part(t, 2.02f, 2.4f)) + 14 * (1 - go), glow, 0.8f * (1 - go));
    }

    /** The robe with the hood and what looks out of it: 33 high. */
    private static void robe(Brush b, float t, int[] c, int style) {
        int cloth = c[0], dark = mix(cloth, 0, 0.35f);
        b.skin(FUR);
        b.on(0, 1, 0, 12, 8, 8, cloth).on(0, 8.6f, 0, 10, 10, 6.6f, cloth).on(0, 17.4f, 0, 13, 4, 7.4f, cloth).on(0, 7.4f, 0, 10.6f, 1.6f, 7.2f, c[1]);
        b.on(0, 1.2f, 3.6f, 2.4f, 16, 0.9f, dark);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90).move(0, 1.4f, i % 2 == 0 ? 3.9f : 5.9f).turnX(8 + 7 * wave(t + i * 0.31f, 0.6f)).size(i % 2 == 0 ? 1 : 0.68f, 1, 1);
            b.pixels(HEM, -6, -5, 0, 1, 0.5f, cloth).pop();
        }
        // the hood is open in front and has a tip that hangs back
        b.push().move(0, 21, 0.4f).turnX(5 + 2 * wave(t, 0.45f));
        b.box(-5, 0, -5, 10, 10, 2.5f, cloth).box(-5, 0, -2.6f, 1.6f, 10, 7.2f, cloth).box(3.4f, 0, -2.6f, 1.6f, 10, 7.2f, cloth).box(-5, 9, -2.6f, 10, 2, 7.2f, cloth);
        b.box(-5.4f, -0.6f, 3.7f, 1.7f, 11.8f, 1.6f, c[1]).box(3.7f, -0.6f, 3.7f, 1.7f, 11.8f, 1.6f, c[1]).box(-3.8f, 9.4f, 3.7f, 7.6f, 1.8f, 1.6f, c[1]);
        b.box(-3, 8, -7, 6, 4, 4.4f, cloth).box(-1.6f, 6.6f, -9, 3.2f, 3, 3, cloth).box(-6, -1, -4, 12, 1.6f, 8.6f, dark).skin(GRAIN);
        b.box(-3.6f, 0.6f, -2.8f, 7.2f, 7.8f, 5.4f, c[3]);
        b.skin(SMOOTH).pixels(style == 4 ? CARVED : SKULL, -3.6f, 0.8f, 2.64f, 0.9f, 0, c[2], c[3], 0x0B090F, 0, c[4]).skin(GRAIN);
        b.pop();
        for (int s = -1; s <= 1; s += 2) b.glow(s * 1.7f, 26.4f, 3.6f, 5, c[4], 0.8f);
    }

    /** A lantern that hangs on 0, 0, 0. lit: 0 to 1. */
    private static void lantern(Brush b, int glow, float lit) {
        int iron = 0x3E4456, light = 0x6B7288;
        b.on(0, -2.4f, 0, 0.8f, 2.6f, 0.8f, light).on(0, -4, 0, 3.4f, 1.8f, 3.4f, iron).on(0, -5, 0, 5.6f, 1.1f, 5.6f, light).on(0, -10.6f, 0, 5.6f, 1.1f, 5.6f, iron);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).on(2.2f, -9.6f, 2.2f, 1, 4.7f, 1, iron).pop();
        Scene.lamp(b, -1.9f, -9.5f, -1.9f, 3.8f, 4.4f, 3.8f, mix(0x1A2230, glow, lit));
    }

    private static final String[] SOUL = {"aaaaaa", "aaaaaa", "abaaba", "abaaba", "aaaaaa", "aabbaa"};

    /** The soul: it leaves the body and is pulled into the lantern. way: 0 to 1. */
    private static void soul(Brush b, float t, float way, int glow) {
        float k = smooth(way), s = way < 0.8f ? 1.35f : lerp(1.35f, 0.4f, part(way, 0.8f, 1));
        for (int i = 3; i >= 0; i--) {
            float p = Math.max(0, k - i * 0.045f), x = 14 * p + 9 * sin(p * 400) * (1 - p), y = 18 + 22 * hill(p * 0.8f) - 6 * p, z = 6 * (1 - p) - 2 * p, w = (i == 0 ? 6 : 4.4f - i) * s;
            b.push().move(x, y, z).turnY(30 * sin(t * 300)).size(w / 6);
            Scene.lamp(b, -3, -3, -3, 6, 6, 6, alpha(mix(glow, 0xFFFFFF, 0.55f), i == 0 ? 0.95f : 0.7f - 0.15f * i));
            if (i == 0) b.bright(true).skin(SMOOTH).pixels(SOUL, -3, -3, 3.05f, 1, 0, mix(glow, 0xFFFFFF, 0.55f), 0x15303A).bright(false).skin(GRAIN);
            b.pop();
            if (i == 0) b.glow(x, y, z, 26, glow, 0.8f);
        }
    }

    /** The cut: a flat bow of pixels that follows the blade. */
    private static void slash(Brush b, float age, int color) {
        if (age < 0 || age > 0.42f) return;
        float head = -100 + 215 * out(age / 0.17f), tail = -100 + 215 * out((age - 0.09f) / 0.3f);
        b.push().move(-3, 23, -18).turnX(9).turnZ(-7).light(true);
        Scene.floor(b, 0, 28, 3, (x, y) -> {
            float dx = x - 13.5f, dy = 13.5f - y, d = (float) Math.sqrt(dx * dx + dy * dy), a = (float) Math.toDegrees(Math.atan2(dx, dy));
            if (d > 13.5f || d < 8 || a > head || a < tail) return 0;
            return alpha(d > 12.3f ? 0xFFFFFF : color, (d > 12.3f ? 0.95f : d > 10.6f ? 0.6f : 0.25f) * (0.3f + 0.7f * part(a, tail, head)));
        });
        b.light(false).pop();
    }

    // ---------- kraken ----------

    /** Skin, light skin at the tips, suckers, eyes, then the pond from dark to light. */
    private static final int[] PURPLE = {0x5B2A86, 0xA05AD0, 0xF3C4E8, 0xFFD23C, 0x0B0618, 0x140A2A, 0x21103F, 0x34195E, 0x8A5AD8},
            GLOW_SQUID = {0x1F7F86, 0x6FF0D8, 0xD8FFF2, 0xFFFFFF, 0x04141C, 0x07242E, 0x0C3A44, 0x14585E, 0x7CFFE4},
            LAVA_ARMS = {0x3A1A1C, 0x8A2C1A, 0xFFB03A, 0xFFE45A, 0x7A1D06, 0xB8380A, 0xE8640F, 0xFF9A1E, 0xFFE070},
            INK_ARMS = {0x20232E, 0x4A5064, 0xC7CEDD, 0xF4F7FF, 0x030406, 0x07090E, 0x0E1118, 0x181D28, 0x596176},
            CORAL = {0xD9553F, 0xFFA27A, 0xFFF0DC, 0x2A1420, 0x0A2C48, 0x0F4468, 0x17618A, 0x2A86AC, 0xC9F4FF};

    private static final String[] SUCKERS = {"a.a", "...", "a.a"}, BIG_EYE = {".aaaa.", "aacbaa", "aabbaa", "aabbaa", ".aaaa."}, SPOTS = {"a..aa...a.", "...a....aa", ".a....a...", "aa..a....."};

    /** Long arms come out of the deep, close around the ghost and pull it down, while two eyes watch. */
    static void kraken(Brush b, float t, Motion m) {
        int theme = m.color;
        int[] c = m.palette(PURPLE, GLOW_SQUID, LAVA_ARMS, INK_ARMS, CORAL, new int[]{mix(theme, 0, 0.45f), theme, mix(theme, 0xFFFFFF, 0.7f), 0xFFFFFF, mix(theme, 0, 0.93f), mix(theme, 0, 0.86f), mix(theme, 0, 0.78f), mix(theme, 0, 0.66f), theme});
        boolean shines = m.style == 1 || m.style == 2;
        float open = out(part(t, 0, 0.45f)) * (1 - in(part(t, 2.62f, 3.08f))), grab = smooth(part(t, 0.88f, 1.24f)), down = in(part(t, 1.55f, 2.2f));
        b.bright(true).skin(SMOOTH);
        Scene.pool(b, t, 46 * open, 4, 0.6f, c[4], c[5], c[6], c[7], c[8]);
        b.bright(false).skin(GRAIN);

        int[] mark = Scene.mark(b);
        // the head comes up behind the ghost
        float peek = smooth(part(t, 0.35f, 0.85f)) * (1 - smooth(part(t, 1.7f, 2.25f)));
        if (peek > 0) {
            b.push().move(0, -56 + 52 * peek + 0.8f * wave(t, 0.7f), -31).turnX(7 + 4 * wave(t, 0.35f)).bright(m.style == 1);
            b.on(0, 0, 0, 24, 47, 20, c[0]).on(0, 47, 0, 20, 3, 16, mix(c[0], c[1], 0.3f)).on(0, 50, 0, 12, 2, 10, mix(c[0], c[1], 0.45f));
            b.bright(shines).skin(SMOOTH).pixels(SPOTS, -10, 16, 10.05f, 2, 0, mix(c[0], c[1], 0.55f));
            boolean blink = fract(t * 0.8f + 0.42f) > 0.94f;
            for (int s = -1; s <= 1; s += 2) {
                b.bright(true);
                if (!blink) b.pixels(BIG_EYE, s * 6.4f - 4.5f, 34, 10.1f, 1.5f, 0.6f, c[3], m.style == 4 ? 0xFFFFFF : 0x12061E, 0xFFFFFF);
                b.bright(false).push().move(s * 6.4f, 42, 10.4f).turnZ(s * 16).cube(0, 0, 0, 9.6f, 2, 1.8f, mix(c[0], 0, 0.35f)).pop();
            }
            b.skin(GRAIN).pop();
        }
        for (int i = 0; i < 8; i++) {
            float up = back(part(t, 0.2f + 0.045f * (i * 3 % 8), 0.62f + 0.045f * (i * 3 % 8)));
            arm(b, t, i, i * 45 + 22.5f, 33, -58 + 54 * up - 64 * down, grab, c, shines);
        }
        // one arm comes back and says goodbye
        float bye = smooth(part(t, 2.22f, 2.42f)) * (1 - smooth(part(t, 2.72f, 2.95f)));
        if (bye > 0) {
            b.push().move(0, -40 + 36 * bye, 0);
            for (int k = 0; k < 6; k++) segment(b, k + 2, k < 2 ? 0 : 13 * wave(t - k * 0.05f, 2.6f), true, c, shines);
            b.pop();
        }
        // the ghost struggles
        if (down < 1) {
            b.push().move(1.2f * wave(t, 8) * grab, -50 * down, 0).turnZ(5 * wave(t, 4.5f) * grab);
            Scene.ghost(b, 0xCDEBFF, 0.75f * part(t, 0, 0.12f), 14 + 120 * grab + 25 * wave(t, 5) * grab, 20 * wave(t, 5) * grab, t < 0.3f ? Scene.CALM : Scene.SCARED);
            b.pop();
        }
        Scene.bury(b, mark);
        for (int i = 0; i < 22; i++) {
            float start = 0.2f + 2.2f * rnd(i), p = part(t, start, start + 0.55f), a = i * 137.5f, r = 34 * (float) Math.sqrt(rnd(i + 3));
            if (p <= 0 || p >= 1) continue;
            float s = (1.4f + 1.8f * rnd(i + 5)) * (p > 0.85f ? 1.5f : 1);
            b.cube(sin(a) * r, 0.5f + 12 * p, cos(a) * r, s, alpha(c[8], p > 0.85f ? 0.4f : 0.75f));
        }
        for (int i = 0; i < 8; i++) drops(b, t - 0.24f - 0.045f * (i * 3 % 8), sin(i * 45 + 22.5f) * 33, cos(i * 45 + 22.5f) * 33, c, i);
        splash(b, t - 2.18f, 0, 0.9f, new int[]{0, 0, 0, 0, 0, c[6], c[7], mix(c[7], c[8], 0.4f), c[8]});
    }

    /** One arm that stands around the pond. close: 0 waves freely, 1 is bent around the ghost. */
    private static void arm(Brush b, float t, int i, float angle, float r, float y, float close, int[] c, boolean shines) {
        if (y < -60) return;
        float bend = 21.5f + 2.5f * rnd(i);
        b.push().turnY(angle).move(0, y, -r).turnX(lerp(-9 + 5 * wave(t + i * 0.23f, 0.6f), -10, close));
        for (int k = 0; k < 8; k++) {
            float free = 5 * k / 4f + 15 * wave(t * 0.8f - k * 0.11f + i * 0.29f, 0.75f);
            segment(b, k, lerp(free, k == 0 ? 0 : bend + 2.5f * wave(t + i * 0.2f, 3), close), false, c, shines);
        }
        b.pop();
    }

    /** One piece of an arm, bent against the one before by some degrees (to the front, or to the side). The brush goes on to its end. */
    private static void segment(Brush b, int k, float bend, boolean aside, int[] c, boolean shines) {
        float w = 6.6f - 0.62f * k, len = 7;
        if (aside) b.turnZ(bend);
        else b.turnX(bend);
        b.on(0, -0.6f, 0, w, len + 0.6f, w, mix(c[0], c[1], k / 8f)).skin(SMOOTH);
        b.bright(shines).pixels(SUCKERS, -w * 0.36f, 1.2f, w / 2 + 0.03f, w * 0.24f, 0, c[2]).bright(false).skin(GRAIN);
        b.move(0, len, 0);
    }

    /** A few drops where something breaks through the water. */
    private static void drops(Brush b, float t, float x, float z, int[] c, int seed) {
        b.push().move(x, 0, z);
        Scene.toss(b, t, 0.5f, 7, 26, 70, 70 + seed * 9, (i, age) -> b.cube(0, 0, 0, rnd(i + seed, 1.2f, 2.6f), c[7 + i % 2]));
        b.pop();
    }

    // ---------- TNT ----------

    private static final String[] STICKS = new String[16], PAPER = new String[6], SPECKS = {"a..ab...a...bb..", "aa..b..aaa....a.", "..a...b..a..aa..", ".bb..aa.....a..b"},
            TNT_WORD = {"aaa.a..a.aaa", ".a..aa.a..a.", ".a..a.aa..a.", ".a..a..a..a."}, YUM_WORD = {"a.a.a.a.a...a", "a.a.a.a.aa.aa", ".a..a.a.a.a.a", ".a..aaa.a...a"},
            TOP = {"a...a..a...a", "............", "............", "....bbbb....", "a...bccb...a", "....bccb....", "....bbbb....", "a..........a", "............", "............", "a...a..a...a"};

    static {
        Arrays.fill(STICKS, "a..ba..ba..ba..b");
        Arrays.fill(PAPER, "a".repeat(16));
    }

    /** Block, its dark and light lines, paper, letters, then the fire from hot to cold. */
    private static final int[] RED_TNT = {0xD23A2A, 0x9A2419, 0xE86450, 0xECE6DA, 0x2A2424, 0xFFFBD6, 0xFFD23C, 0xFF8A1E, 0xD0380F, 0x4A3A38},
            CRYSTAL = {0x3A3A40, 0x232328, 0x5C5C66, 0xFF8AF0, 0xD8C6FF, 0xFFF4FF, 0xFFA8F6, 0xC95CF0, 0x7A2CC0, 0x2C1A48},
            CANDY = {0xFF8FC2, 0xFFFFFF, 0xFFC4DE, 0x8FE8D8, 0xD8487E, 0xFFFFFF, 0xFFE27A, 0xFF9CCB, 0x7FE0E8, 0xB58CFF},
            HAZARD = {0xF2C21E, 0x23231F, 0xFFE066, 0x23231F, 0xF2C21E, 0xF6FFD8, 0xC9FF4A, 0x5BE03A, 0x1E9438, 0x24382A};

    /** The ghost builds a tower of TNT under itself, more falls around it, everything blinks and goes off. */
    static void tnt(Brush b, float t, Motion m) {
        int[] c = m.palette(RED_TNT, CRYSTAL, CANDY, HAZARD, new int[]{m.color, mix(m.color, 0, 0.4f), mix(m.color, 0xFFFFFF, 0.35f), 0xF4F4F4, 0x22242C, 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.6f), m.color, mix(m.color, 0, 0.35f), 0x3A3C46});
        float bang = 1.5f, age = t - bang;
        if (age < 0) {
            float on = t - 0.8f, swell = 1 + 0.1f * in(part(t, 1.2f, bang)), high = 0, up = 0;
            boolean white = on > 0 && fract(on * on * 5 + on * 2.6f) < 0.42f;
            for (int i = 0; i < 3; i++) {
                float p = part(t, 0.1f + i * 0.2f, 0.3f + i * 0.2f);
                high += 16 * p + 8 * hill(p);
                up += hill(p);
                if (p > 0.55f) charge(b, t, 0, 16 * i, 0, swell * (0.7f + 0.3f * back((p - 0.55f) * 2.2f)), 0, white, i == 2, c, m.style);
            }
            for (int i = 0; i < 4; i++) {
                float land = 0.72f + 0.07f * i, p = part(t, land - 0.26f, land), a = i * 90 + 45;
                if (p <= 0) continue;
                float since = t - land, y = p < 1 ? 120 * (1 - p * p) : 3 * hill(since / 0.14f);
                b.push().turnY(a).move(0, 0, 17);
                Scene.shadow(b, 9, 0.5f * p);
                charge(b, t, 0, y, 0, swell, 0, white, true, c, m.style);
                if (since > 0) Scene.puffs(b, since, 5, 16, 3, 4, 40 + i, 0xD9D2C4, 0xBDB5A6);
                b.pop();
            }
            b.push().move(0, high * (0.5f + 0.5f * swell), 0).turnY(18).move(0, 0, on > 0.2f ? 0.6f * wave(t, 14) * part(t, 1, bang) : 0);
            Scene.ghost(b, 0xCDEBFF, 0.8f * part(t, 0, 0.1f), 14 + 60 * up + 130 * smooth(part(t, 0.95f, 1.1f)), 0, t < 0.85f ? Scene.HAPPY : Scene.SCARED);
            b.pop();
            return;
        }
        // a burnt place out of pixels that crumbles away
        float burn = out(age * 7), gone = part(age, 0.9f, 1.75f);
        b.skin(SMOOTH);
        Scene.floor(b, 0.3f, 24, 4, (x, y) -> {
            float d = Scene.far(x, y, 24) + 2.6f * rnd(x * 31 + y * 7);
            return d > 12 * burn || rnd(x * 17 + y * 57) < gone ? 0 : d < 6 ? 0xD9141012 : d < 9 ? 0xB01C1614 : 0x7020190F;
        });
        b.skin(GRAIN);
        // the fire ball: cubes that cool down and shrink in steps
        int[] fire = {c[5], c[6], c[7], c[8], c[9]};
        for (int i = 0; i < (b.rough ? 22 : 46); i++) {
            float life = rnd(i + 90, 0.42f, 0.85f), p = age / life;
            if (p >= 1) continue;
            float a = i * 137.5f, h = rnd(i + 5), r = (8 + 34 * rnd(i)) * out(p * 1.2f), s = (17 - 8 * rnd(i + 8)) * (float) Math.ceil((1 - p * p) * 5) / 5;
            b.push().move(sin(a) * r * (1 - 0.35f * h), 8 + 56 * h * out(p) + 10 * p, cos(a) * r * (1 - 0.35f * h)).turnY(a);
            Scene.lamp(b, -s / 2, -s / 2, -s / 2, s, s, s, ramp(fire, p * 0.95f + 0.12f * rnd(i + 2)));
            b.pop();
        }
        Scene.wave(b, age / 0.5f, 92, 4, c[6]);
        Scene.wave(b, (age - 0.12f) / 0.55f, 64, 4, c[7]);
        Scene.puffs(b, age - 0.1f, 30, 58, 52, 11, 71, mix(c[9], 0x8A8686, 0.25f), mix(c[9], 0x8A8686, 0.5f), mix(c[9], 0xB8B4B0, 0.6f));
        Scene.pieces(b, age, 1.5f, 46, 88, 165, 5.5f, 91, c[0], c[3], c[1], 0x8A6A48, c[0], c[4], 0x6F9A46);
        Scene.flash(b, age, 26, 230, c[5]);
        // the ghost is blown into the sky, black with soot
        float fly = part(age, 0, 0.95f);
        if (fly < 1) {
            b.push().move(10 * fly, 48 + 92 * out(fly), -14 * fly).turnZ(-age * 420).turnX(age * 260).size(1 - 0.75f * in(fly)).move(0, -16, 0);
            Scene.ghost(b, 0x4A4650, 0.95f, 120, 30, Scene.DIZZY);
            b.pop();
        }
    }

    /** One block that is about to go off; it stands on y. */
    private static void charge(Brush b, float t, float x, float y, float z, float size, float turn, boolean white, boolean open, int[] c, int style) {
        b.push().move(x, y, z).size(size).turnY(turn);
        if (white && style != 1) {
            Scene.lamp(b, -8, 0, -8, 16, 16, 16, 0xFFFFFF);
            b.pop();
            return;
        }
        if (style == 1) {
            // a crystal like the ones of the End, on a slab of bedrock
            b.on(0, 0, 0, 16, 4, 16, c[0]);
            for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, 0, 8.02f).pixels(SPECKS, -8, 0, 0, 1, 0, c[1], c[2]).pop();
            b.push().move(0, 10.2f, 0).turnY(t * 150).turnX(35).turnZ(45);
            Scene.lamp(b, -2.6f, -2.6f, -2.6f, 5.2f, 5.2f, 5.2f, white ? 0xFFFFFF : c[3]);
            b.bright(true).skin(SMOOTH).cube(0, 0, 0, 9, alpha(c[4], white ? 0.6f : 0.36f)).bright(false).skin(GRAIN).pop().pop();
            return;
        }
        b.on(0, 0, 0, 16, 16, 16, c[0]);
        if (!b.rough) for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90).move(0, 0, 8.02f);
            b.pixels(STICKS, -8, 0, 0, 1, 0, c[1], c[2]).pixels(PAPER, -8, 5, 0.02f, 1, 0, c[3]).pixels(style == 2 ? YUM_WORD : TNT_WORD, style == 2 ? -6.5f : -6, 6, 0.04f, 1, 0, c[4]);
            b.pop();
        }
        if (open) {
            b.push().move(0, 16.02f, 0).turnX(-90).pixels(TOP, -6, -5.5f, 0, 1, 0, c[1], c[3], c[4]).pop();
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 4; i++) {
                float p = fract(t * 3.4f + rnd(i + Math.round(x))), a = i * 137.5f + 60 * t;
                b.cube(sin(a) * 6 * p, 17 + 9 * p - 8 * p * p, cos(a) * 6 * p, 1.6f * (1 - p), i % 2 == 0 ? 0xFFF3C0 : c[7]);
            }
            b.bright(false).skin(GRAIN);
        }
        b.pop();
    }

    // ---------- boxing glove ----------

    /** Glove, its dark and light side, cuff, then the two colors of the block that holds it. */
    private static final int[] BOXER = {0xD9262F, 0x9E1620, 0xF25A60, 0xF4F0E8, 0x7C7C80, 0xB08A52}, GOLD_FIST = {0xF6BE36, 0xC2851A, 0xFFE58A, 0xFFF6D0, 0xD99A22, 0xFFDC6A},
            IRON_FIST = {0xC9D0DA, 0x8A93A3, 0xEEF3F8, 0x6B7486, 0x5C6472, 0xAEB6C2}, FROG_HAND = {0x4ADE80, 0x1FA55A, 0xA6F7BE, 0x1FA55A, 0x5E7A4A, 0x6F9A46};
    private static final String[] WORDS = {"POW", "BAM", "BONK", "SLAP", "POW"};
    private static final String[] KNUCKLES = {"............", ".a..a..a..a.", ".a..a..a..a.", ".a..a..a..a.", ".a..a..a..a.", "............"},
            COBBLE = {"aabbaaab", "abbaabba", "baabbaaa", "bbaaabba", "aabbaaab", "abbaabba", "baabbaaa", "bbaaabba"}, LACES = {"a.a.a", ".a.a.", "a.a.a", ".a.a."};

    /** A piston comes out of the ground and punches the ghost into the sky, where it becomes a star. */
    static void glove(Brush b, float t, Motion m) {
        int[] c = m.palette(BOXER, GOLD_FIST, IRON_FIST, FROG_HAND, new int[]{m.color, mix(m.color, 0, 0.35f), mix(m.color, 0xFFFFFF, 0.4f), 0xF4F4F4, 0x6A6E7C, 0xA8ACBA});
        float hit = 0.6f, age = t - hit, aside = -62;
        float rise = back(part(t, 0, 0.22f)) * (1 - in(part(t, 1.72f, 2.05f))), pull = smooth(part(t, 0.24f, 0.46f)) * (1 - part(t, 0.52f, 0.54f)), punch = in(part(t, 0.52f, hit)), home = smooth(part(t, 1.2f, 1.6f));
        // it comes from the left of the winner, so that it does not go through their head
        b.push().turnY(aside);
        int[] mark = Scene.mark(b);
        b.push().move(0, -36 * (1 - rise), 0);
        float shake = pull * 0.5f * wave(t, 22), out = 40 * punch * (1 - home) - 3 * pull + 5 * Scene.ring(age, 6, 7);
        b.push().move(shake, 0, 60);
        b.on(0, 0, 0, 16, 16, 16, mix(c[4], 0, 0.2f)).on(0, 16, 1.5f, 16, 16, 13, c[4]);
        if (!b.rough) for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90).move(0, 0, 8.02f).pixels(COBBLE, -8, 0, 0, 2, 0, mix(c[4], 0, 0.35f), mix(c[4], 0xFFFFFF, 0.12f)).pop();
            if (i % 2 == 1) b.push().turnY(i * 90).move(-1.5f, 16, 8.02f).pixels(COBBLE, -6.4f, 0, 0, 1.6f, 0, mix(c[4], 0, 0.22f), mix(c[4], 0xFFFFFF, 0.2f)).pop();
        }
        // the head of the piston with its rod
        b.push().move(0, 24, -5 - out).skin(WOOD);
        b.cube(0, 0, -2, 15.9f, 15.9f, 4, c[5]).cube(0, 0, 3 + out / 2, 5, 5, 6 + out, mix(c[5], 0, 0.25f));
        if (out > 12) b.cube(0, 0, out * 0.62f, 7, 7, out * 0.5f, mix(c[5], 0, 0.12f));
        b.skin(GRAIN).move(0, 0, -4).size(1 + 0.12f * hill(part(age, 0, 0.16f)), 1 + 0.12f * hill(part(age, 0, 0.16f)), 1 - 0.3f * hill(part(age, 0, 0.12f)));
        if (m.style == 3) hand(b, t, c);
        else fist(b, c, m.style == 2);
        b.pop().pop();
        // a lever at the side starts it
        b.push().move(-8, 8, 60).turnX(t < 0.5f ? 40 : -40).box(-1.6f, 0, -0.8f, 1.6f, 8, 1.6f, 0x7A5A36).pop();
        b.pop();
        Scene.bury(b, mark);
        b.push().move(0, 0, 60);
        Scene.puffs(b, t - 0.02f, 10, 20, 6, 5, 81, 0x9A8468, 0xB59E7E, 0x7A6852);
        Scene.puffs(b, t - 1.98f, 8, 16, 5, 4, 87, 0x9A8468, 0xB59E7E);
        b.pop();

        // the ghost: it sees it too late, sticks to the glove for a moment and flies away
        float stuck = part(age, 0, 0.09f), fly = part(age, 0.09f, 0.75f);
        if (fly < 1) {
            float far = out(fly);
            b.push().move(0, 74 * far + 10 * hill(fly), -7 * stuck - 74 * far).turnX(-620 * fly);
            float flat = age > 0 ? 1 - 0.45f * hill(stuck * 0.5f) * (1 - fly) : 1;
            b.move(0, -16 * Math.min(1, fly * 5), 0).size(1 - 0.86f * fly).size(2 - flat, 2 - flat, flat);
            b.turnY(-aside * (1 - smooth(part(t, 0.4f, 0.5f))));
            Scene.ghost(b, 0xCDEBFF, 0.78f * part(t, 0, 0.12f), 14 + 110 * part(t, 0.48f, 0.56f), 30 * fly, age > 0 ? Scene.DIZZY : t < 0.48f ? Scene.CALM : Scene.SCARED);
            b.pop();
        }
        float star = part(age, 0.72f, 1.15f);
        if (star > 0 && star < 1) {
            b.push().move(0, 74, -76).turnY(-aside).bright(true).turnZ(star * 90).pic(GLINT, 34 * hill(star), 34 * hill(star), 0xFFFFFF).turnZ(45).pic(GLINT, 18 * hill(star), 18 * hill(star), c[2]);
            b.bright(false).pop();
            b.glow(0, 74, -76, 34 * hill(star), 0xFFF0B8, 0.8f);
        }
        b.pop();
        if (age > 0) {
            Scene.wave(b, age / 0.45f, 58, 4, 0xFFF0C8);
            Scene.pieces(b, age, 0.6f, 12, 70, 60, 2.8f, 15, 0xE6F6FF, 0xBFE4FF, c[2]);
            Scene.flash(b, age, 26, 130, 0xFFF3D0);
            float pop = back(part(age, 0, 0.13f)) * (1 - in(part(age, 0.5f, 0.66f)));
            if (pop > 0.02f) {
                b.push().move(8, 46, 4).turnZ(-7 + 3 * Scene.ring(age, 5, 6)).size(pop);
                shout(b, WORDS[m.style % WORDS.length], c);
                b.pop();
            }
        }
    }

    /** A square boxing glove that looks to -z. */
    private static void fist(Brush b, int[] c, boolean iron) {
        b.skin(iron ? METAL : GRAIN);
        b.cube(0, 0, -2, 11, 11, 4, c[3]).cube(0, 0.5f, -9.5f, 15, 14, 11, c[0]).cube(0, 0.5f, -16, 13, 12, 2.4f, mix(c[0], c[2], 0.35f)).cube(0, 8, -8.5f, 12, 1.4f, 8, mix(c[0], c[2], 0.5f));
        b.cube(-8.6f, -0.5f, -8, 3.6f, 6, 9, c[1]).cube(-8, 0.4f, -13, 3, 5, 2, mix(c[0], c[1], 0.4f)).skin(GRAIN);
        b.push().move(0, 0, -17.25f).turnY(180).pixels(KNUCKLES, -6, -2.5f, 0, 1, 0, c[1]).pop();
        b.push().move(0, 5.55f, -2).turnX(-90).pixels(LACES, -2.5f, -2, 0, 1, 0, c[1]).pop();
    }

    /** The open hand of a frog with four sticky fingers. */
    private static void hand(Brush b, float t, int[] c) {
        b.cube(0, -2, -2.5f, 6, 6, 5, c[1]).cube(0, -1, -6.5f, 13, 12, 4, c[0]).cube(0, -1, -8.7f, 9, 8, 0.6f, c[2]);
        for (int i = 0; i < 4; i++) {
            b.push().move(i * 3.9f - 5.85f, 4, -6.5f).turnZ(24 - i * 16).turnX(-6 + 4 * wave(t + i * 0.1f, 2));
            b.on(0, 0, 0, 3, 8.5f, 3, c[0]).on(0, 8, -0.3f, 4.6f, 4, 4, c[2]).pop();
        }
    }

    /** A word on a star with points, like in a comic. */
    private static void shout(Brush b, String word, int[] c) {
        int w = 30, h = 20;
        for (int k = 0; k < 2; k++) {
            b.push().turnY(k * 180).move(0, 0, 0.6f).bright(true).skin(SMOOTH);
            Scene.screen(b, w, h, 1.9f, (x, y) -> {
                float dx = (x + 0.5f - w / 2f) / (w / 2f), dy = (y + 0.5f - h / 2f) / (h / 2f), a = (float) Math.toDegrees(Math.atan2(dy, dx)), d = (float) Math.sqrt(dx * dx + dy * dy);
                float edge = 0.98f - 0.34f * Math.abs(fract(a / 40 + 0.25f) * 2 - 1);
                return d > edge ? 0 : d > edge - 0.14f ? 0xFF7A1E : d > edge - 0.34f ? 0xFFC93A : 0xFFF3B0;
            });
            float s = word.length() > 3 ? 1.5f : 1.9f;
            b.move(0, -3.5f * s, 0.05f);
            Scene.word(b, word, s, 0, 1, c[1]);
            b.bright(false).skin(GRAIN).pop();
        }
    }
}
