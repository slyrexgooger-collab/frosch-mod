package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Parts that many finishers use: impacts, flying pieces, smoke, spirits, letters. 0, 0, 0 is the ground, t the
 * time since the kill. Far away everything small is drawn with half of its pieces.
 */
final class Stage {
    /** What flies around when the ground breaks: soil, grass, dark soil and stone. */
    static final int[] EARTH = {0x8A6A48, 0x6F9A46, 0x7A5A3A, 0x9A9A9A};

    private Stage() {
    }

    interface Piece {
        void paint(int i, float age);
    }

    private static int step(Brush b) {
        return b.rough ? 2 : 1;
    }

    // ---------- impacts ----------

    /** Something heavy hits the ground: a flash, two shock waves, a ring of blocks that jump up, dust and flying pieces. r is how far it reaches. */
    static void impact(Brush b, float age, float r, int light, int... pieces) {
        if (age <= 0) return;
        flash(b, age, r * 0.12f, r * 1.7f, light);
        shock(b, age / 0.5f, r, r * 0.17f, light);
        shock(b, (age - 0.08f) / 0.55f, r * 0.72f, r * 0.1f, 0xFFFFFF);
        quake(b, age, r * 0.62f, r * 0.15f, pieces[0], pieces[1]);
        smoke(b, age, 20, r * 0.62f, r * 0.17f, mix(pieces[0], 0xE6DCC6, 0.62f), 0.7f, 5);
        float old = b.fade(1 - part(age, 0.95f, 1.35f));
        debris(b, age, 28, r * 1.05f, r * 1.1f, r * 0.048f, 11, pieces);
        b.unfade(old);
    }

    /** A flash with rays over the ground. It is gone after an eighth of a second. */
    static void flash(Brush b, float age, float y, float size, int color) {
        float a = 1 - age / 0.125f;
        if (age < 0 || a <= 0) return;
        b.glow(0, y, 0, size, mix(color, 0xFFFFFF, 0.55f), 2.2f * a);
        int in = alpha(0xFFFFFF, 0.9f * a), none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        for (int i = 0; i < 10; i++) {
            float w = i * 36 + 11 * rnd(i), r = size * rnd(i + 20, 0.3f, 0.52f) * (0.6f + 0.4f * out(1 - a)), wide = 5;
            b.quad(sin(w - wide) * size * 0.08f, 0.7f, cos(w - wide) * size * 0.08f, in, sin(w + wide) * size * 0.08f, 0.7f, cos(w + wide) * size * 0.08f, in,
                    sin(w + 0.7f) * r, 0.7f, cos(w + 0.7f) * r, none, sin(w - 0.7f) * r, 0.7f, cos(w - 0.7f) * r, none);
        }
        b.light(false);
    }

    /** A ring of light that runs over the ground while p goes from 0 to 1. */
    static void shock(Brush b, float p, float r, float h, int color) {
        if (p <= 0 || p >= 1) return;
        float q = r * out(p), a = 1 - p;
        int n = b.rough ? 14 : 24, none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        b.disc(n, 0.5f, q * 0.7f, none, q, alpha(color, 0.75f * a));
        b.disc(n, 0.5f, q, alpha(color, 0.75f * a), q * 1.05f, none);
        b.tube(n, 0.4f, q, alpha(color, 0.5f * a), 0.4f + h * a, q * 1.02f, none);
        b.light(false);
    }

    /** The ground jumps: three rings of blocks are thrown up one after the other and fall back into it. */
    static void quake(Brush b, float age, float r, float up, int soil, int grass) {
        for (int ring = 0; ring < 3; ring++) {
            float p = (age - ring * 0.07f) / (0.44f - ring * 0.05f);
            if (p <= 0 || p >= 1) continue;
            int n = 7 + ring * 4;
            for (int i = 0; i < n; i += step(b)) {
                int k = ring * 20 + i;
                float s = up * rnd(k + 60, 0.55f, 0.85f), h = up * (1.25f - ring * 0.25f) * rnd(k + 90, 0.6f, 1) * hill(p);
                b.push().turnY(360f * (i + 0.5f * (ring & 1)) / n).move(0, h - s, r * (0.42f + ring * 0.29f)).turnX(-24 * hill(p)).turnY(20 * rnd(k));
                b.on(0, 0, 0, s, s * 0.76f, s, soil);
                b.on(0, s * 0.76f, 0, s, s * 0.24f, s, grass);
                b.pop();
            }
        }
    }

    // ---------- pieces that fly ----------

    /** How long a piece is in the air. */
    private static float flight(int i, float up, float gravity, int seed) {
        return 2 * up * rnd(seed + i * 5 + 2, 0.45f, 1) / gravity;
    }

    /** Throws things out of the middle; they fall down, bounce once and stay. */
    static void toss(Brush b, float t, int n, float wide, float up, float gravity, int seed, Piece piece) {
        if (t <= 0) return;
        for (int i = 0; i < n; i += step(b)) {
            float a = rnd(seed + i) * 360, v = wide * rnd(seed + i * 3 + 1, 0.25f, 1), land = flight(i, up, gravity, seed), u = land * gravity / 2;
            float far = v * Math.min(t, land * 1.4f), y = t < land ? u * t - gravity * t * t / 2 : hill((t - land) / (land * 0.4f)) * u * u / gravity * 0.08f;
            b.push().move(sin(a) * far, y + 0.6f, cos(a) * far).turnY(a);
            piece.paint(i, t);
            b.pop();
        }
    }

    /** Boxes that fly away and tumble. In the end every one of them lies flat on the ground. */
    static void debris(Brush b, float t, int n, float wide, float up, float s, int seed, int... colors) {
        toss(b, t, n, wide, up, 190, seed, (i, age) -> {
            float k = s * rnd(seed + i * 7, 0.5f, 1.2f), done = Math.min(1, age / (flight(i, up, 190, seed) * 1.4f));
            b.move(0, k / 2 - 0.6f, 0).turnX(done * 90 * (1 + (int) (rnd(i + 3) * 5))).turnZ(done * 90 * (int) (rnd(i + 9) * 4));
            b.cube(0, 0, 0, k, colors[i % colors.length]);
        });
    }

    /** Pixels of light that rise around the middle, between two distances and up to h. Each has its own loop; much is how big they are right now. */
    static void sparks(Brush b, float t, int n, float in, float out, float h, float turn, float much, int seed, int... colors) {
        if (much <= 0.05f) return;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i += step(b)) {
            float p = fract(t * rnd(seed + i, 0.45f, 0.9f) + rnd(seed + i * 3)), w = rnd(seed + i * 5) * 360 + p * turn, r = rnd(seed + i * 7, in, out);
            b.cube(sin(w) * r, p * h, cos(w) * r, much * rnd(seed + i * 11, 0.6f, 1.2f) * Math.min(1, 3 * hill(p)), colors[i % colors.length]);
        }
        b.bright(false).skin(GRAIN);
    }

    /** A thing in the middle, w wide and h high, falls apart into pixels while p goes from 0 to 1: from the top to the bottom they float up and get smaller. */
    static void dissolve(Brush b, float p, int n, float w, float h, float d, float s, int seed, int... colors) {
        if (p <= 0 || p >= 1) return;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i += step(b)) {
            float high = rnd(seed + i * 3), start = 0.45f * (1 - high), q = part(p, start, start + 0.55f);
            if (q <= 0 || q >= 1) continue;
            float x = (rnd(seed + i) - 0.5f) * w * (1 + 0.5f * q), z = (rnd(seed + i * 5) - 0.5f) * d * (1 + 0.5f * q);
            b.cube(x, high * h + 20 * q * q + 5 * q, z, s * (1 - q) * rnd(seed + i * 7, 0.6f, 1.2f), colors[i % colors.length]);
        }
        b.bright(false).skin(GRAIN);
    }

    /** Puffs that grow fast, drift away and get smaller again. */
    static void smoke(Brush b, float t, int n, float r, float h, int color, float power, int seed) {
        if (t <= 0) return;
        b.skin(SMOOTH);
        for (int i = 0; i < n; i += step(b)) {
            float p = part(t, rnd(seed + i) * 0.3f, 0.9f + rnd(seed + i * 3) * 0.7f), a = rnd(seed + i * 5) * 360, far = r * (0.4f + 0.6f * rnd(seed + i * 7)) * out(p);
            if (p <= 0 || p >= 1) continue;
            float s = (4 + 4.5f * rnd(seed + i * 11)) * (0.4f + 0.6f * out(p * 4)) * (1 - 0.75f * p * p);
            b.push().move(sin(a) * far, s / 2 + h * p * rnd(seed + i, 0.4f, 1), cos(a) * far).turnY(a + t * 30);
            b.cube(0, 0, 0, s, alpha(mix(color, 0xFFFFFF, 0.22f * rnd(seed + i * 13)), power * (1 - p * p * p)));
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** Lines of light above something that falls very fast. */
    static void rush(Brush b, float y, float r, float h, int color, float a) {
        if (a <= 0.02f) return;
        int in = alpha(color, a), none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        for (int i = 0; i < 12; i++) {
            float w = i * 30, q = r * rnd(i + 3, 0.65f, 1.05f), far = h * rnd(i + 7, 0.5f, 1), y0 = y + 12 * rnd(i + 11), c = cos(w) * 0.6f, s = sin(w) * 0.6f;
            b.quad(sin(w) * q - c, y0, cos(w) * q + s, in, sin(w) * q + c, y0, cos(w) * q - s, in, sin(w) * q + c, y0 + far, cos(w) * q - s, none, sin(w) * q - c, y0 + far, cos(w) * q + s, none);
        }
        b.light(false);
    }

    // ---------- spirits ----------

    private static final float[][] BODY = {{-2.05f, 0, 0, 3.9f, 12, 3.9f}, {2.05f, 0, 0, 3.9f, 12, 3.9f}, {0, 12, 0, 8, 12, 4}, {-6.05f, 12, 0, 3.9f, 12, 3.9f}, {6.05f, 12, 0, 3.9f, 12, 3.9f}, {0, 24.1f, 0, 8, 8, 8}};
    /** Faces of a spirit, 8 x 8 pixels: calm, and with an open mouth. */
    private static final String[] CALM = {"aa..aa", "aa..aa"}, SCARED = {"aa..aa", "aa..aa", "......", "..aa..", "..aa.."};

    /** The spirit of the one who was beaten. from and to choose a part of the body by height. */
    static void figure(Brush b, int color, float a, float from, float to) {
        if (a <= 0.02f) return;
        b.bright(true).skin(SMOOTH);
        int c = alpha(color, a);
        for (float[] q : BODY) {
            float y0 = Math.max(q[1], from), y1 = Math.min(q[1] + q[4], to);
            if (y1 > y0) b.on(q[0], y0, q[2], q[3], y1 - y0, q[5], c);
        }
        if (to > 29 && from < 26) b.pixels(CALM, -3, 27, 4.05f, 1, 0, alpha(mix(color, 0, 0.75f), a));
        b.bright(false).skin(GRAIN);
    }

    /**
     * The spirit with arms and legs that move, for example when it is pulled away. The arms: 0 hangs down, 170 is
     * up in the air. kick is how far the legs swing, in degrees.
     */
    static void doll(Brush b, int color, float a, float left, float right, float kick, boolean scared) {
        if (a <= 0.02f) return;
        b.bright(true).skin(SMOOTH);
        int c = alpha(color, a);
        b.on(0, 12, 0, 8, 12, 4, c).on(0, 24.1f, 0, 8, 8, 8, c);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.05f, 12, 0).turnX(s * kick).on(0, -12, 0, 3.9f, 12, 3.9f, c).pop();
            b.push().move(s * 5, 22.5f, 0).turnZ(s * (s < 0 ? left : right)).on(s * 1.05f, -10.5f, 0, 3.9f, 12, 3.9f, c).pop();
        }
        b.pixels(scared ? SCARED : CALM, -3, scared ? 24.6f : 27, 4.05f, 1, 0, alpha(mix(color, 0, 0.75f), a));
        b.bright(false).skin(GRAIN);
    }

    // ---------- light and pictures ----------

    static void column(Brush b, float r, float h, int color, float a) {
        if (a <= 0.01f) return;
        int n = b.rough ? 10 : 16, none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        b.tube(n, 0.3f, r, alpha(color, 0.2f * a), h, r * 0.8f, none);
        b.tube(n, 0.3f, r * 0.5f, alpha(color, 0.12f * a), h, r * 0.35f, none);
        b.light(false);
    }

    static void ground(Brush b, Pic p, float y, float size, int color, float a) {
        if (a <= 0.01f) return;
        float old = b.fade(a);
        b.flat(p, y, size, color);
        b.unfade(old);
    }

    /** A round plate out of boxes that stands on y, like a circle of pixels. */
    static void plate(Brush b, float y, float r, float h, int color) {
        b.on(0, y, 0, 2 * r, h, r * 0.86f, color).on(0, y - 0.02f, 0, r * 0.86f, h + 0.04f, 2 * r, color).on(0, y - 0.04f, 0, r * 1.52f, h + 0.08f, r * 1.52f, color);
    }

    /** The field of a coin and its edge, lit from above. */
    private static final String[] FIELD = {"....aaaa....", "..aaaaaaaa..", ".aaaaaaaaaa.", ".aaaaaaaaaa.", "aaaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaaa", ".aaaaaaaaaa.", ".aaaaaaaaaa.", "..aaaaaaaa..", "....aaaa...."},
            EDGE = {"....aaaa....", "..aa....aa..", ".a........a.", ".a........a.", "b..........b", "b..........b", "b..........b", "b..........b", ".c........c.", ".c........c.", "..cc....cc..", "....cccc...."};

    /** A thick golden coin with a frog on both sides. */
    static void coin(Brush b, float r) {
        float s = r / 6;
        b.skin(METAL).bright(true);
        b.pixels(FIELD, -r * 0.98f, -r * 0.98f, -r * 0.09f, s * 0.98f, r * 0.18f, 0xF2B22C);
        b.pixels(EDGE, -r, -r, -r * 0.15f, s, r * 0.3f, 0xFFE28A, 0xFFC93A, 0xC98A1E);
        for (int i = 0; i < 2; i++) b.push().turnY(i * 180).move(0, 0, r * 0.12f).pic(FROG, r, r * 0.86f, 0xFFF1C4).pop();
        b.bright(false).skin(GRAIN);
    }

    static final String LETTERS = "TNGWP";

    static final String[][] FONT = {{"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."}, {"#...#", "##..#", "##..#", "#.#.#", "#..##", "#..##", "#...#"},
            {".###.", "#...#", "#....", "#..##", "#...#", "#...#", ".###."}, {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"}, {"####.", "#...#", "#...#", "####.", "#....", "#....", "#...."}};
    /** The same letters in the way {@link Brush#pixels} reads them. */
    private static final String[][] INK = new String[FONT.length][7];

    static {
        for (int i = 0; i < FONT.length; i++) for (int r = 0; r < 7; r++) INK[i][r] = FONT[i][r].replace('#', 'a');
    }

    /** Letters of small boxes around the middle; they look to +z. */
    static void letters(Brush b, String text, float s, float depth, int color) {
        float x0 = -(text.length() * 6 - 1) * s / 2;
        for (int i = 0; i < text.length(); i++) b.pixels(INK[LETTERS.indexOf(text.charAt(i))], x0 + i * 6 * s, -3.5f * s, -depth / 2, s, depth, color);
    }
}
