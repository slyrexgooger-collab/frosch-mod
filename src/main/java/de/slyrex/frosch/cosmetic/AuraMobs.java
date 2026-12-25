package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.AuraKit.*;
import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Auras with animals and spirits that move around the player. The feet stand on 0, 0, 0. */
final class AuraMobs {
    private AuraMobs() {
    }

    // ---------- frogs ----------

    private static final Sprite PAD = new Sprite("..aaaa..", ".aaaaaa.", "aabaaaaa", "aaab....", "aaab....", "aabaaaaa", ".aaaaaa.", "..aaaa.."),
            LOTUS = new Sprite("...a...", ".a.a.a.", ".aabaa.", "aabbbaa", ".aaaaa.");
    private static final String[] FROG_FACE = {".....a..a.....", "..............", "aaaaaaaaaaaaaa", "bbbbbbbbbbbbbb", "bbbbbbbbbbbbbb"}, FROG_SIDE = {"aaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaa"},
            FROG_BACK = {".aa.......", ".aa...aa..", "......aa..", "..a.......", ".......aa.", "...aa..aa.", "...aa....."}, FROG_EYE = {"aaaa", "abba", "abba"};
    private static final int[] HATS = {0xFF5C8A, 0x4FA8FF, 0xFFD23C, 0xB07BFF};

    /** Four frogs with party hats hop from one lily pad to the next. */
    static void frogs(Brush b, float t, Motion m) {
        int glow = m.pick(0x4ADE80, 0xFF9A4A, 0xE8F0E0, 0x4ADE80, 0x4FA8FF, 0xFFC93A, m.color);
        b.bright(true);
        ring(b, 0.3f, 22, alpha(glow, 0.9f));
        b.bright(false);
        for (int i = 0; i < 8; i++) {
            at(b, i * 45, 0.5f, 16.4f).turnY(i * 97);
            if (b.rough) b.flat(LILY, 0, 9, 0xFFFFFF);
            else {
                PAD.lay(b, 0, 1.12f, 0x2E7D33, 0x52A84B);
                if (i % 3 == 0) {
                    b.move(2.6f, 0, 2.6f);
                    LOTUS.cross(b, 0.5f, 0xFFA6CF, 0xFFE27A);
                }
            }
            b.pop();
        }
        for (int i = 0; i < 4; i++) {
            float beat = t * 1.05f + i * 0.25f, p = part(fract(beat), 0.35f, 0.95f), a = i * 90 + ((float) Math.floor(beat) + smooth(p)) * 45, w = fract(beat) / 0.35f;
            // it stretches while it flies and gets flat when it lands
            float q = p > 0 && p < 1 ? 0.16f * sin(p * 360) : -0.14f * hill(w);
            at(b, a, 0.7f + hill(p) * 7.5f, 16.4f).turnY(90).size(0.62f / (1 + q), 0.62f * (1 + q), 0.62f / (1 + q));
            frog(b, t, i, m, p > 0 && p < 1 ? hill(p) : 0);
            b.pop();
            if (w >= 1) continue;
            // rings on the water, and confetti
            at(b, a, 0.35f, 16.4f).bright(true);
            ripple(b, 0, 0.1f + w * 0.9f, 3, 8, mix(glow, 0xFFFFFF, 0.4f), 1);
            for (int k = 0; k < (b.rough ? 0 : 5); k++) {
                float far = 1.5f + 4 * out(w);
                spark(b, sin(k * 72 + i * 30) * far, 1 + 9 * hill(0.1f + w * 0.9f), cos(k * 72 + i * 30) * far, 0.7f, k * 40, HATS[(k + i) % 4]);
            }
            b.bright(false).pop();
        }
        wall(b, t, 22, 6, glow, 0.3f);
    }

    /** A frog like the one of the game, 11 wide with its legs; fly goes to 1 at the top of a jump. */
    private static void frog(Brush b, float t, int i, Motion m, float fly) {
        int kind = switch (m.style) {
            case 3 -> i % 3;
            case 4 -> 4 + i;
            case 5 -> 3;
            case 6 -> 8;
            default -> m.style;
        };
        int[][] kinds = {{0x5DBB4C, 0x3C8A38, 0xE3F2B4}, {0xDB8147, 0xA85A2E, 0xF6D9A8}, {0xE4DFCB, 0xA9A08C, 0xFFFBEA}, {0xFFC93A, 0xD9962A, 0xFFF0B0},
                {0x2E7BFF, 0x101A3A, 0x7FB4FF}, {0xFF4438, 0x2A1212, 0xFFB08A}, {0xFFD21E, 0x26200A, 0xFFF3A0}, {0x35D07A, 0x0E2A1C, 0xB8FFD0}, {m.color, mix(m.color, 0, 0.35f), mix(m.color, 0xFFFFFF, 0.7f)}};
        int main = kinds[kind][0], dark = kinds[kind][1], belly = kinds[kind][2];
        b.on(0, 1, -0.5f, 7, 3.6f, 8, main);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 2.3f, 4.6f, 2, 2.4f, 1.9f, 2.6f, main);
            b.on(s * 3.6f, 0.2f, 2, 1.8f, 2.6f, 1.8f, dark);
            b.push().move(s * 4.2f, 2.6f, -2.4f).turnX(-70 * fly);
            b.on(0, -2.4f, -0.4f, 2.4f, 2.8f, 4, dark);
            b.pop();
        }
        if (!b.rough) {
            b.pixels(FROG_FACE, -3.5f, 1, 3.53f, 0.5f, 0, dark, belly);
            for (int s = -1; s <= 1; s += 2) {
                b.push().turnY(s * 90);
                b.pixels(FROG_SIDE, -3.5f + (s > 0 ? 0 : -1), 1, 3.53f, 0.5f, 0, belly);
                b.pop();
                // it looks to the front, and blinks
                boolean shut = fract(t * 0.23f + rnd(i + 3)) > 0.96f;
                b.pixels(FROG_EYE, s * 2.3f - 1, 4.75f, 3.33f, 0.5f, 0, shut ? main : 0xF6FFE4, shut ? dark : 0x14121A);
            }
            b.push().move(0, 4.63f, -1.2f).turnX(-90);
            b.pixels(FROG_BACK, -3, -2.6f, 0, 0.6f, 0, dark);
            b.pop();
        }
        if (kind == 3) {
            // a crown
            b.skin(METAL).on(0, 4.6f, -0.6f, 3, 1.8f, 3, 0xFFE27A);
            for (int k = 0; k < 4; k++) b.on(k < 2 ? -1.1f : 1.1f, 6.4f, k % 2 == 0 ? -1.7f : 0.5f, 0.8f, 1.1f, 0.8f, 0xFFE27A);
            b.skin(GRAIN);
        } else if (m.style != 4) {
            b.push().move(0, 4.6f, 0.4f).turnZ(8 * wave(t + i, 0.5f));
            b.taper(0, 0, 0, 2.6f, 2.6f, 4.4f, 0.3f, 0.3f, HATS[i]);
            b.cube(0, 4.6f, 0, 1.1f, 0xFFFFFF);
            b.pop();
        }
    }

    // ---------- dragon ----------

    /** A corner of an old pattern of lines that never end. */
    private static final Sprite MEANDER = new Sprite("aaaaaa.", "a....a.", "a.aa.a.", "a.a..a.", "a.aaaa.", "a......", "aaaaaaa");

    /** A long dragon that follows a pearl around the legs and the chest. */
    static void dragon(Brush b, float t, Motion m) {
        // body, belly, mane, horns, eyes, light
        int[] c = m.palette(new int[]{0x1F9E74, 0xFFE3A0, 0x7CFFD2, 0xFFE3A0, 0xFFF3A0, 0x3FF0B0}, new int[]{0xB3261E, 0xFFC56B, 0xFF8A2E, 0xFFE3A0, 0xFFF3A0, 0xFF5A2A},
                new int[]{0xE0A020, 0xFFF6D0, 0xFFF0A0, 0xFFFFFF, 0xFF5A3A, 0xFFC93A}, new int[]{0x1B1624, 0x3C3448, 0x9A94A8, 0x9A94A8, 0xF07CFF, 0xB044FF},
                new int[]{0x7CC4EE, 0xF2FCFF, 0xFFFFFF, 0xDDF6FF, 0x2B59D9, 0x9FE4FF}, new int[]{mix(m.color, 0, 0.3f), mix(m.color, 0xFFFFFF, 0.75f), mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0xFFFFFF, 0.75f), 0xFFF3A0, m.color});
        boolean ender = m.style == 3;
        b.bright(true);
        for (int i = 0; i < 16; i++) {
            b.push().turnY(i * 22.5f).move(0, 0, 19);
            MEANDER.lay(b, 0.35f, 1, alpha(c[5], 0.55f + 0.4f * hill(fract(t * 0.35f - i / 16f))));
            b.pop();
        }
        b.bright(false);
        float[] p = new float[3], q = new float[3];
        int n = b.rough ? 12 : 20;
        float size = 3.3f;
        for (int i = n; i > 0; i--) {
            float k = i / (float) n, w = size * (k < 0.12f ? 0.85f + k * 1.6f : 1.05f - 0.85f * (k - 0.12f));
            way(t, k, p);
            way(t, (i - 0.95f) / n, q);
            float dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 1.08f;
            b.push().move(p[0], p[1], p[2]).aim(dx, dy, dz).skin(SCALES);
            b.box(-w / 2, -w * 0.25f, 0, w, w * 0.75f, len, i % 2 == 0 ? c[0] : mix(c[0], 0, 0.14f));
            b.box(-w * 0.4f, -w * 0.52f, 0.02f, w * 0.8f, w * 0.3f, len, c[1]);
            if (ender) b.box(-w * 0.12f, w * 0.5f, len * 0.2f, w * 0.24f, w * 0.42f, len * 0.6f, c[2]);
            else {
                b.bright(true);
                b.taper(0, w * 0.48f, len / 2, w * 0.24f, len * 0.7f, w * 0.75f, 0, 0, c[2]);
                b.bright(false);
            }
            if (i == n / 4 || i == n * 2 / 3) for (int s = -1; s <= 1; s += 2) {
                b.push().move(s * w * 0.5f, -w * 0.2f, 0).turnZ(s * 38).turnX(26 * wave(t + s * 0.2f, 0.5f));
                b.box(-w * 0.16f, -w * 1.1f, 0, w * 0.32f, w * 1.1f, w * 0.36f, c[0]);
                b.box(-w * 0.24f, -w * 1.3f, -w * 0.06f, w * 0.48f, w * 0.26f, w * 0.7f, c[2]);
                b.pop();
            }
            if (i == n) {
                b.bright(true).push().turnX(-90);
                for (int s = -1; s <= 1; s++) {
                    b.push().turnZ(s * 24);
                    b.taper(0, 0, 0, w * 1.2f, w * 0.5f, size * (s == 0 ? 2 : 1.4f), 0, 0, c[2]);
                    b.pop();
                }
                b.pop().bright(false);
            }
            b.pop();
        }
        way(t, 0, p);
        way(t, 0.04f, q);
        b.push().move(p[0], p[1], p[2]).aim(p[0] - q[0], p[1] - q[1], p[2] - q[2]);
        head(b, t, c, ender);
        b.pop();
        way(t, -0.085f, p);
        b.push().move(p[0], p[1], p[2]).turnY(t * 120).turnX(t * 70).bright(true).skin(GEM);
        b.cube(0, 0, 0, 1.9f, ender ? 0x2BB59A : mix(c[5], 0xFFFFFF, 0.7f));
        b.skin(GRAIN).bright(false).pop();
        gleam(b, p[0], p[1], p[2], 9, c[5], 0.7f);
        rise(b, t, 12, 10, 18, 24, 0.8f, c[2], c[5], 120);
        wall(b, t, 22, 6, c[5], 0.25f);
    }

    /** Where the dragon is: 0 is its head, 1 the end of its tail. */
    private static void way(float t, float u, float[] out) {
        float a = t * 84 - u * 400, r = 15.8f + 1.6f * sin(t * 90 - u * 500);
        out[0] = sin(a) * r;
        out[1] = 13.5f + 8 * sin(t * 33 - u * 150);
        out[2] = cos(a) * r;
    }

    private static void head(Brush b, float t, int[] c, boolean ender) {
        b.skin(SCALES);
        b.cube(0, 0.6f, 1, 4.2f, 3.4f, 4.6f, c[0]);
        b.cube(0, 0.5f, 4.4f, 2.9f, 1.9f, 3, c[0]);
        b.cube(0, 1.5f, 5.2f, 2.2f, 0.7f, 1.4f, mix(c[0], 0xFFFFFF, 0.25f));
        b.push().move(0, -0.7f, 1.6f).turnX(14 + 8 * wave(t, 0.5f));
        b.cube(0, -0.3f, 2, 2.7f, 0.8f, 4, c[1]);
        b.pop();
        for (int s = -1; s <= 1; s += 2) {
            b.bright(true).cube(s * 1.7f, 1.5f, 2.9f, 0.95f, 0.8f, 0.9f, c[4]).bright(false);
            b.cube(s * 1.7f, 2.15f, 2.7f, 1.2f, 0.4f, 1.6f, mix(c[0], 0, 0.3f));
            if (ender) {
                b.box(s * 1.4f - 0.5f, 2.2f, -0.8f, 1, 1.6f, 2.4f, c[3]);
                continue;
            }
            // horns, whiskers and the mane
            b.push().move(s * 1.2f, 2.2f, 0).turnX(-58).turnZ(-s * 16);
            b.taper(0, 0, 0, 0.9f, 0.9f, 3.2f, 0.6f, 0.6f, c[3]);
            b.move(0, 3, 0).turnX(22);
            b.taper(0, 0, 0, 0.6f, 0.6f, 2.6f, 0, 0, c[3]);
            b.pop();
            if (b.rough) continue;
            b.bright(true).skin(SMOOTH);
            float x = s * 1.4f, y = 0.6f, z = 5.4f;
            for (int k = 0; k < 3; k++) {
                float x2 = x + s * 1.9f, y2 = y + 1.3f * wave(t - k * 0.2f + s * 0.1f, 0.7f), z2 = z - 1.6f - k * 0.6f;
                b.bar(x, y, z, x2, y2, z2, 0.34f - k * 0.07f, c[2]);
                x = x2;
                y = y2;
                z = z2;
            }
            b.push().move(s * 1.9f, 0.4f, -0.6f).turnY(s * 158).turnX(98 + 8 * wave(t + s, 0.8f));
            b.taper(0, 0, 0, 1.6f, 2.6f, 3.8f, 0, 0, c[2]);
            b.pop().bright(false).skin(SCALES);
        }
        b.skin(GRAIN);
    }

    // ---------- koi ----------

    /** Water with light lines on it that wander by one pixel. */
    private static final Sprite[] POND = new Sprite[3];
    private static final Sprite WATER_LILY = new Sprite("..a..", "a.a.a", "aabaa", ".aba.");
    /** Seen from the side, the end is at the right. */
    private static final Sprite FISH_TAIL = new Sprite("...aa", "..aaa", "aaaa.", "aaa..", "aaaa.", "..aaa", "...aa"), BACK_FIN = new Sprite("..aa.", ".aaaa", "aaaaa"), SPIKES = new Sprite("a.a.a", "a.a.a");
    /** What is on the skin of a koi, a tropical fish and a salmon: on the side of the body, of the back half, and from above. */
    private static final String[][] SKIN = {{"aa..a", "aaa..", ".a...", "....."}, {"a.a.a", "a.a.a", "a.a.a", "a.a.a"}, {"aaaaa", ".a..a", "...a.", "....."}}, SKIN_BACK = {{".aa.", "aaa.", ".a.."}, {".a.a", ".a.a", ".a.a"}, {"aaaa", ".a.a", "a..."}},
            SKIN_TOP = {{"aa", "a.", "..", "aa"}, {"aa", "..", "aa", ".."}, {"aa", "aa", "aa", "aa"}};
    private static final int[][] KOI = {{0xFFF7EE, 0xFF5A2A, 0xFFFFFF, 0xFFD9C4}, {0x34303C, 0xF7F0E6, 0x545060, 0x7A7488}}, GOLDFISH = {{0xF2B52A, 0xFFE38A, 0xFFF0B8, 0xFFD870}, {0xEDEBE2, 0xC9C6BA, 0xFFFFFF, 0xF8F6EE}},
            MOONFISH = {{0x2E4FB8, 0x9FE4FF, 0x5F86E8, 0x7FC4FF}, {0x1C2C60, 0x6FE8FF, 0x34509A, 0x5FB8FF}}, SALMON = {{0xB5423C, 0x6E8A5A, 0xD98A7A, 0x8F9A62}},
            REEF = {{0xFF7A1E, 0xFFFFFF, 0xFF8F3C, 0xFFA45A}, {0x2F7BE8, 0xFFE03A, 0x5F9CF5, 0xFFE03A}, {0xFFD23C, 0x2A2630, 0xFFE48A, 0xFFF0B0}, {0xE84A8A, 0xFFFFFF, 0xF58AB4, 0xFFC0D8}, {0x3CC47A, 0xFFF08A, 0x7FE0A8, 0xFFF6B8}, {0x9A5CF0, 0xFFC4F0, 0xBE92F8, 0xE4CCFF}};

    static {
        for (int i = 0; i < POND.length; i++) {
            POND[i] = new Sprite(44).blob(0, 19.5f, 2.5f, 9, 'a');
            for (int k = 0; k < 12; k++) {
                float r = 8 + 8 * rnd(k + 70), x = sin(k * 137.5f) * r + i, y = cos(k * 137.5f) * r;
                POND[i].line(x - 2, y, x + 2, y, 'b');
            }
        }
    }

    /** Fish swim around the legs over a small pond. */
    static void koi(Brush b, float t, Motion m) {
        int water = m.pick(0x3F9BE0, 0x2FA8C8, 0x2A4F9E, 0x3F8AD0, 0x2FC4D8, 0x46B0E0, mix(m.color, 0x2060A0, 0.35f)), n = m.pick(2, 2, 2, 3, 6, 3, 2);
        int[][] kinds = m.style == 1 ? GOLDFISH : m.style == 2 ? MOONFISH : m.style == 3 ? SALMON : m.style == 4 ? REEF : m.style == 6 ? new int[][]{{m.color, 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0xFFFFFF, 0.6f)}, {mix(m.color, 0, 0.6f), m.color, mix(m.color, 0, 0.35f), mix(m.color, 0xFFFFFF, 0.2f)}} : KOI;
        POND[(int) (t * 1.6f) % POND.length].lay(b, 0.3f, 1, alpha(water, 0.75f), mix(water, 0xFFFFFF, 0.55f));
        for (int i = 0; i < 4; i++) {
            at(b, i * 90 + 30, 0.42f, 16.5f).turnY(i * 70);
            AuraNature.PAD.lay(b, 0, 0.8f, 0, 0, 0x5C9A3E, 0x3D7A2C);
            if (i % 2 == 0 && !b.rough) WATER_LILY.cross(b, 0.8f, 0xFFB0D4, 0xFFE27A);
            b.pop();
        }
        for (int i = 0; i < n; i++) {
            float y = 7.5f + 3.6f * wave(t + i * 1.6f, 0.23f), up = wave(t + i * 1.6f + 1.09f, 0.23f);
            at(b, t * 56 + i * 360f / n, y, n > 3 ? 13 + 5 * rnd(i + 3) : 15).turnY(90).turnX(-15 * up).size(n > 3 ? 0.62f : 1);
            b.bright(m.style == 2 || m.style == 6);
            if (m.style == 5) puffer(b, t, i);
            else fish(b, t + i * 0.4f, m.style == 4 ? 1 : m.style == 3 ? 2 : 0, kinds[i % kinds.length]);
            b.bright(false).pop();
        }
        b.bright(true);
        for (int i = 0; i < 2; i++) ripple(b, 0.5f + i * 0.06f, fract(t * 0.28f + i / 2f), 7, 19, 0xDFF6FF, 0.8f);
        b.bright(false);
        rise(b, t, 10, 9, 18, 16, 0.7f, 0xBFF2FF, 0xFFFFFF, 150);
        pool(b, 21, water, 0.2f);
    }

    /** A fish that swims to +z: a head, a body, a back half that swings, and thin fins. Colors: body, spots, belly, fins. */
    private static void fish(Brush b, float t, int kind, int[] c) {
        float swing = 17 * wave(t, 1.1f);
        b.push().turnY(-swing * 0.35f);
        b.skin(SCALES).cube(0, 0, 0, 2.8f, 4, 5, c[0]).cube(0, -0.2f, 3.4f, 2.3f, 3, 2, kind == 1 ? c[0] : c[1]);
        if (!b.rough) {
            b.cube(0, -1.6f, 0, 2.86f, 0.9f, 5.06f, c[2]);
            for (int s = -1; s <= 1; s += 2) {
                b.push().turnY(s * 90);
                b.pixels(SKIN[kind], -2.5f, -2, 1.45f, 1, 0, c[1]);
                b.move(-s * 3.7f, 0.5f, 1.18f).pic(SMOOTH, 0.9f, 0.9f, 0x14121A);
                b.pop().push().move(s * 1.4f, -1, 1).turnZ(-s * (30 + 20 * wave(t + s * 0.2f, 0.9f))).move(s * 1.3f, 0, -0.6f).turnX(90).pic(SMOOTH, 2.6f, 2, c[3]).pop();
            }
            b.push().move(0, 2.03f, 0).turnX(-90).pixels(SKIN_TOP[kind], -1.25f, -2.5f, 0, 1.25f, 0, c[1]).pop();
            b.push().move(0, 2, 0).turnY(90);
            BACK_FIN.stand(b, 0.9f, c[3]);
            b.pop();
        }
        b.push().move(0, 0, -2.4f).turnY(swing).cube(0, 0.1f, -1.9f, 2.1f, 3, 4, c[0]);
        for (int s = -1; s <= 1 && !b.rough; s += 2) b.push().turnY(s * 90).pixels(SKIN_BACK[kind], s > 0 ? 0 : -4, -1.4f, 1.08f, 1, 0, c[1]).pop();
        b.move(0, 0.1f, -3.7f).turnY(90 + swing * 1.4f).move(2.2f, 0, 0);
        FISH_TAIL.hang(b, 0.9f, c[3]);
        b.pop().pop().skin(GRAIN);
    }

    /** A pufferfish that blows itself up now and then. */
    private static void puffer(Brush b, float t, int i) {
        b.push().size(0.75f + 0.35f * smooth(wave(t + i * 1.9f, 0.16f) * 2));
        b.cube(0, 0.6f, 0, 4.6f, 3.4f, 4.6f, 0xF2C432).cube(0, -1.7f, 0, 4.5f, 1.2f, 4.5f, 0xF6EFD8);
        for (int k = -1; k <= 1; k++) {
            b.push().move(0, 2.3f, k * 1.7f);
            SPIKES.stand(b, 0.9f, 0xD99A1E);
            b.pop().push().move(0, -2.3f, k * 1.7f).turnZ(180);
            SPIKES.stand(b, 0.9f, 0xE8DDB8);
            b.pop();
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.7f, 1.3f, 2.33f).pic(SMOOTH, 1.2f, 1.2f, 0x2A6FD0).move(-s * 0.2f, 0, 0.03f).pic(SMOOTH, 0.5f, 0.6f, 0x101018).pop();
            b.push().move(s * 2.3f, 0, 0).turnY(s * (20 + 25 * wave(t + i, 1.7f))).move(s * 1, 0, 0).pic(SMOOTH, 2, 1.8f, 0xE8B02A).pop();
        }
        b.move(0, 0.4f, -2.8f).turnY(90 + 20 * wave(t + i, 1.3f)).pic(SMOOTH, 1.4f, 2, 0xE8B02A).pop();
    }

    // ---------- butterflies ----------

    /** Right wings from above, with the body at the left and the head below: of a butterfly, and of a moth with tails. */
    private static final Sprite WING = new Sprite(".bbb.", "baacb", "baaab", ".aab.", "aaaab", "aacab", ".aaab", "..bb."), TAILED = new Sprite("..b..", "..a..", ".aa..", ".aaa.", "aaaa.", "aaaab", "aacab", ".aaab", "..bb.");
    private static final String[] BEE_FACE = {"a..a", "a..a", "...."};
    private static final int[][] GARDEN = {{0x4FA8FF, 0x1E4A8A, 0xD4EDFF}, {0xFF8A3C, 0x8A3A12, 0xFFE09A}, {0xC77BFF, 0x5E2A8A, 0xF0D6FF}, {0x4ADE80, 0x1A6E3E, 0xD4FFDF}, {0xFF6FA8, 0x8E2455, 0xFFD2E4}, {0xFFD23C, 0x8A6210, 0xFFF6C0}};

    /** Butterflies, moths or bees over a ring of flowers. */
    static void butterflies(Brush b, float t, Motion m) {
        // the wings, their edge and their spots; null for all kinds together
        int[] one = m.palette(null, new int[]{0xFF8A1E, 0x1E1712, 0xFFFFFF}, new int[]{0x2F8CFF, 0x10183A, 0x9FE4FF}, new int[]{0xB9F0B0, 0x7A5A86, 0xFFF3B0}, new int[]{0xFFA9CB, 0xF06A9E, 0xFFFFFF}, new int[]{0x9A3CE0, 0x140A1E, 0xF0A0FF}, new int[]{0xFFD23C, 0x3A2A1E, 0xFFFFFF},
                new int[]{m.color, mix(m.color, 0, 0.6f), mix(m.color, 0xFFFFFF, 0.6f)});
        for (int i = b.rough ? 4 : 0; i < 9; i++) {
            int[] c = one == null ? GARDEN[i % GARDEN.length] : one;
            at(b, i * 40 + 12 * rnd(i), 0, 14 + 4 * rnd(i + 4)).turnY(i * 50).turnX(3 * wave(t + i * 0.2f, 0.3f));
            (i % 3 == 0 ? AuraNature.DAISY : i % 3 == 1 ? AuraNature.GRASS : AuraNature.TULIP).cross(b, 1, mix(c[0], 0xFFFFFF, 0.15f), i % 3 == 0 ? 0xFFE27A : c[2], m.style == 5 ? 0x6A5A7A : 0x63B94A, m.style == 5 ? 0x463A58 : 0x3F8A38);
            b.pop();
        }
        for (int i = 0; i < (b.rough ? 5 : 8); i++) {
            float speed = rnd(i, 26, 44) * (i % 3 == 0 ? -1 : 1), y = 6 + 24 * rnd(i + 3) + 4 * wave(t + i * 0.7f, 0.31f) + 0.7f * wave(t + i * 0.3f, 2.1f), up = 24 + 46 * wave(t + i * 0.37f, 3.1f);
            int[] c = one == null ? GARDEN[i % GARDEN.length] : one;
            at(b, t * speed + i * 137.5f, y, 14 + 4 * rnd(i + 7) + 2 * wave(t + i * 0.4f, 0.23f)).turnY((speed > 0 ? 90 : -90) + 24 * wave(t + i, 0.4f)).turnX(-14 - 12 * wave(t + i * 0.7f + 0.8f, 0.31f)).size(0.75f + 0.3f * rnd(i + 11));
            if (m.style == 6) bee(b.size(1.2f), t, i);
            else {
                b.skin(FUR).cube(0, 0, 0, 0.9f, 0.9f, 4.6f, c[1]).bright(true);
                for (int s = 0; s < 2; s++) {
                    b.push().turnZ(s == 0 ? up : 180 - up).move(2.8f, 0, 0);
                    if (b.rough) b.turnX(90).pic(SMOOTH, 4, 6, c[0]);
                    else (m.style == 3 ? TAILED : WING).lay(b, 0, 1, c[0], c[1], c[2]);
                    b.pop();
                }
                b.bright(false).skin(GRAIN);
            }
            b.pop();
        }
        rise(b, -t, 14, 11, 19, 26, 0.6f, one == null ? 0xFFF6C0 : one[2], one == null ? 0xD4EDFF : one[0], 330);
        pool(b, 20, one == null ? 0xBFA0FF : one[0], 0.18f);
    }

    /** A bee that flies to +z, about four long. */
    static void bee(Brush b, float t, int i) {
        b.cube(0, 0, 0, 2.8f, 2.6f, 4, 0xF2C03A);
        if (b.rough) return;
        b.cube(0, 0, 0.2f, 2.86f, 2.66f, 0.8f, 0x3A2A1E).cube(0, 0, -1.4f, 2.86f, 2.66f, 0.8f, 0x3A2A1E).cube(0, 0, -2.2f, 0.5f, 0.5f, 0.8f, 0x3A2A1E);
        b.pixels(BEE_FACE, -1.4f, -0.9f, 2.03f, 0.7f, 0, 0x241A14);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.6f, 1.35f, 0.2f).turnZ(s * (18 + 30 * wave(t + i, 6))).move(s * 1.3f, 0, -0.4f).turnX(90).pic(SMOOTH, 2.6f, 2, alpha(0xE8F6FF, 0.7f)).pop();
    }

    // ---------- ghosts ----------

    private static final String[] BOO = {".a..a.", ".a..a.", "......", "..aa.."}, SAD = {"aa..aa", "......", "b....b", "b.aa.b"}, CARVED = {"a....a", "aa..aa", "......", "a.aa.a", ".aaaa."}, LOOK = {"ab..ba", "aa..aa"}, CROSS = {".a.", "aaa", ".a.", ".a."};
    private static final Sprite SPIRIT_WING = new Sprite("...aa", ".aaaa", "aabaa", "aaaa.", ".aa..");

    static void ghosts(Brush b, float t, Motion m) {
        int light = m.pick(0xBFE6FF, 0xA9C4E0, 0x5FE4FF, 0xE8F0FF, 0xFF9A2E, 0xD0B8FF, m.color), n = b.rough ? 3 : m.style == 1 || m.style == 2 ? 5 : 4;
        for (int i = 0; i < n; i++) {
            float y = 6 + 6 * i % 13 + 4 * wave(t + i * 0.9f, 0.16f);
            at(b, t * -34 + i * 360f / n + 10 * wave(t + i, 0.17f), y, 16 + 1.4f * wave(t + i * 0.6f, 0.21f)).turnY(-65).turnZ(6 * wave(t + i, 0.5f)).size(0.95f);
            float old = b.fade(m.style == 3 ? 1 : 0.88f);
            b.bright(true).skin(SMOOTH);
            switch (m.style) {
                case 1, 2 -> spirit(b, t, i, m.style == 1);
                case 3 -> ghastling(b, t, i);
                default -> sheet(b, t, i, m.style == 5 ? new int[]{0xFF6A6A, 0xFFB0DC, 0x6FE4F0, 0xFFB45A}[i] : m.style == 6 ? mix(m.color, 0xFFFFFF, 0.55f) : 0xEAF4FF, m.style == 4);
            }
            b.bright(false).skin(GRAIN).pop();
            b.unfade(old);
        }
        for (int i = 0; i < (b.rough ? 0 : 5); i++) {
            at(b, i * 72 + 36, 0, 17).turnY(12 * rnd(i) - 6);
            if (m.style == 4) {
                b.on(0, 0, 0, 3.6f, 3.2f, 3.6f, 0xDB7A1C).on(0, 3.2f, 0, 0.9f, 0.8f, 0.9f, 0x5F7A2E).bright(true).pixels(CARVED, -1.5f, 0.4f, 1.83f, 0.5f, 0, 0xFFE27A).bright(false);
            } else if (m.style != 2 && m.style != 3) {
                // a tombstone with a cross
                b.turnX(-4 * rnd(i + 7)).on(0, 0, 0, 4, 4.4f, 1.4f, 0x7C828C).on(0, 4.4f, 0, 2.8f, 0.8f, 1.4f, 0x8A909A).on(0, 0, 0, 5, 0.6f, 2.4f, 0x5E646E).pixels(CROSS, -1.05f, 1.2f, 0.73f, 0.7f, 0, 0x4A505A);
            } else gleam(b, 0, 1.5f, 0, 4, light, 0.5f + 0.4f * wave(t + i, 0.4f));
            b.pop();
        }
        b.bright(true);
        for (int i = 0; i < 2; i++) ripple(b, 0.3f + i * 0.06f, 1 - fract(t * 0.16f + i / 2f), 9, 21, light, 0.7f);
        b.bright(false);
        wall(b, t, 20, 7, light, 0.24f);
        rise(b, t, 12, 9, 19, 26, 0.7f, light, 0xFFFFFF, 190);
    }

    /** A ghost under a sheet, about six wide; the lower edge waves. Some wear a pumpkin. */
    private static void sheet(Brush b, float t, int i, int c, boolean pumpkin) {
        int d = mix(c, 0x203048, 0.22f);
        b.on(0, 0, 0, 5.6f, 6.4f, 5, c);
        for (int k = 0; k < (b.rough ? 0 : 6); k++) {
            float h = 1.5f + 0.9f * wave(t + k * 0.23f + i, 0.8f);
            b.cube((k % 3 - 1) * 1.9f, -h / 2, k < 3 ? 1.6f : -1.6f, 1.7f, h, 1.7f, k % 2 == 0 ? c : d);
        }
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 3.1f, 2, 1.2f).turnX(-20 + 14 * wave(t + i + s * 0.2f, 0.6f)).cube(0, 0, 0.6f, 1.4f, 1.4f, 2.6f, d).pop();
        if (pumpkin) b.on(0, 3, 0, 6.4f, 5, 6, 0xE3841F).on(0, 8, 0, 1.2f, 1.2f, 1.2f, 0x5F7A2E).pixels(CARVED, -2.7f, 3.4f, 3.03f, 0.9f, 0, 0xFFE98A);
        else b.on(0, 6.4f, 0, 4.4f, 1, 4, c).pixels(BOO, -2.4f, 2.4f, 2.53f, 0.8f, 0, 0x1E2A3C);
    }

    /** A small spirit with wings: a vex with its sword, or an allay with a gift. */
    private static void spirit(Brush b, float t, int i, boolean vex) {
        int c = vex ? 0x93A9BE : 0x46D4F7, d = vex ? 0x6B8196 : 0x1FA6DC, l = vex ? 0xD4E0EA : 0xB5F4FF;
        b.cube(0, 4, 0, 3.6f, 3.6f, 3.6f, c).cube(0, 1.2f, 0, 2.2f, 2.2f, 1.6f, d).cube(0, -0.6f, -0.1f, 1.5f, 1.6f, 1.1f, mix(d, 0, 0.15f)).pixels(LOOK, -1.8f, 3.2f, 1.83f, 0.6f, 0, vex ? 0xF4F8FF : 0x1B4A78, vex ? 0xB03A3A : 0xFFFFFF);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 1.5f, 1.8f, 0.4f).turnX(vex && s > 0 ? -50 : -12).cube(0, 0, 0.9f, 0.8f, 0.8f, 2.4f, d).pop();
        if (vex) b.push().move(1.5f, 3.4f, 2).turnX(24).cube(0, 1.6f, 0, 0.4f, 4, 1, 0xDDE4EC).cube(0, -0.5f, 0, 0.6f, 0.5f, 2.2f, 0x6A5238).pop();
        else b.push().move(0, 1.6f, 3).turnY(t * 50).cube(0, 0, 0, 1.6f, 0xC79BFF).pop();
        for (int s = 0; s < 2; s++) {
            float w = 38 + 24 * wave(t + i * 0.2f, 3);
            b.push().move(0, 2.4f, -0.9f).turnY(s == 0 ? w : 180 - w).move(2.7f, 0.5f, 0);
            SPIRIT_WING.hang(b, 0.9f, alpha(l, 0.8f), 0xFFFFFF);
            b.pop();
        }
    }

    /** A young ghast with short legs. */
    private static void ghastling(Brush b, float t, int i) {
        b.cube(0, 4, 0, 5.8f, 5.6f, 5.8f, 0xF6F8FA);
        for (int k = 0; k < (b.rough ? 0 : 7); k++) {
            float h = 1.6f + 2.2f * rnd(i * 9 + k);
            b.push().move((k % 3 - 1) * 1.9f, 1.3f, (k / 3 - 1) * 1.9f).turnX(12 * wave(t + k * 0.3f + i, 0.5f)).cube(0, -h / 2, 0, 1.1f, h, 1.1f, k % 2 == 0 ? 0xE2E7EC : 0xD2D9E0).pop();
        }
        b.pixels(SAD, -2.4f, 2.4f, 2.93f, 0.8f, 0, 0x4A525E, 0xB9C6D4);
    }

    // ---------- slimes ----------

    private static final Sprite PUDDLE = new Sprite(9).blob(0, 3.6f, 1.2f, 3, 'a');
    private static final String[] SLIME_FACE = {"aa..aa", "aa..aa", "......", "...a.."}, MAGMA_EYES = {"aa..aa"};
    /** Skin, core and eyes: slime, magma cube, sulfur, ender. */
    private static final int[][] SLIMES = {{0x73C262, 0x4F9A45, 0x1E3A1A}, {0x35110E, 0xFF8A2E, 0xFFD23C}, {0xEBDD55, 0xBFA025, 0x4A3A0A}, {0x7A3AC0, 0x2A0F45, 0xFFB0FF}};

    /** Small slimes jump in a circle, some of them with a party hat. */
    static void slimes(Brush b, float t, Motion m) {
        int n = b.rough ? 4 : 7, light = m.pick(0x8BE07A, 0xFF8A2E, 0xF5E86A, 0x8BE07A, 0xB06BFF, m.color);
        for (int i = 0; i < n; i++) {
            int kind = m.style == 3 ? i % 3 : m.style == 4 ? 3 : m.style;
            int[] c = m.style == 5 ? new int[]{m.color, mix(m.color, 0, 0.3f), mix(m.color, 0, 0.8f)} : SLIMES[kind];
            float beat = t * 0.85f + i * 0.37f, p = fract(beat), hop = part(p, 0.25f, 0.88f), fly = 4 * hop * (1 - hop), a = i * 360f / n + (float) Math.floor(beat) * 24, s = 3.6f + 2 * rnd(i + 3);
            // flat before the jump and after the landing, long in the air
            float q = p < 0.25f ? 0.28f * hill(p / 0.25f) : p > 0.88f ? 0.2f * hill((p - 0.88f) / 0.12f) : -0.16f * fly;
            if (!b.rough) {
                at(b, a, 0.3f + i * 0.01f, 16);
                PUDDLE.lay(b, 0, 0.9f, alpha(kind == 1 ? c[1] : c[0], 0.9f * (1 - p)));
                b.pop();
            }
            at(b, a + hop * 24, 0.3f + 8 * fly, 16).turnY(55).size(s / 5 * (1 + q * 0.6f), s / 5 * (1 - q), s / 5 * (1 + q * 0.6f));
            if (kind == 1) magma(b, c, fly);
            else slime(b, c);
            if (i % 2 == 0 && !b.rough) {
                b.push().move(0, 5 + (kind == 1 ? 2 * fly : 0), 0).turnZ(8).taper(0, 0, 0, 2.6f, 2.6f, 3.4f, 0, 0, GARDEN[i % GARDEN.length][0]);
                b.on(0, 3, 0, 0.9f, 0.9f, 0.9f, 0xFFF6C0).pop();
            }
            b.pop();
        }
        rise(b, t, 14, 11, 19, 16, 0.9f, light, mix(light, 0xFFFFFF, 0.5f), 410);
        wall(b, t, 20, 5, light, 0.24f);
        pool(b, 20, light, 0.25f);
    }

    /** A core with a face inside of a soft skin; five wide. */
    private static void slime(Brush b, int[] c) {
        b.skin(SMOOTH).bright(true).on(0, 0.7f, 0, 3.4f, 3.4f, 3.4f, c[1]).pixels(SLIME_FACE, -1.5f, 1.5f, 1.78f, 0.5f, 0, c[2]);
        b.on(0, 0, 0, 5, 5, 5, alpha(c[0], 0.55f)).bright(false).skin(GRAIN);
    }

    /** Layers with a glow between them; they come apart in the air like the ones in the game. */
    private static void magma(Brush b, int[] c, float fly) {
        b.bright(true).skin(SMOOTH).on(0, 0.4f, 0, 3.6f, 4.2f + 2 * fly, 3.6f, c[1]).bright(false).skin(GRAIN);
        for (int k = 0; k < (b.rough ? 2 : 4); k++) b.on(0, b.rough ? k * (2.6f + fly) : k * (1.3f + 0.65f * fly), 0, 5, b.rough ? 2.2f : 1, 5, k % 2 == 0 ? c[0] : mix(c[0], c[1], 0.18f));
        b.bright(true).pixels(MAGMA_EYES, -2.1f, 2.7f + 1.4f * fly, 2.53f, 0.7f, 0, c[2]).bright(false);
    }
}
