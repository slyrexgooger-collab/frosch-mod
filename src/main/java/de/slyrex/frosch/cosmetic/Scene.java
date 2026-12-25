package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Pixel parts that my finishers share: pictures on the ground, square shock waves, flying pieces, the ghost
 * of the one who was beaten, letters. 0, 0, 0 is the ground where it happened, +z is where the winner stands.
 */
final class Scene {
    private Scene() {
    }

    // ---------- pictures that are made anew in every frame ----------

    /** The color of a pixel, 0 for none. */
    interface Dots {
        int at(int x, int y);
    }

    /** One row of n pixels, for {@link Brush#pixels}. */
    private static final String[][] RUN = new String[65][];

    static {
        for (int i = 0; i < RUN.length; i++) RUN[i] = new String[]{"a".repeat(i)};
    }

    /** A picture that stands upright around the middle and looks to +z; pixel 0, 0 is at the lower left. Neighbors of the same color are one side. */
    static void screen(Brush b, int w, int h, float s, Dots dots) {
        for (int y = 0; y < h; y++) {
            int from = 0, color = dots.at(0, y);
            for (int x = 1; x <= w; x++) {
                int c = x < w ? dots.at(x, y) : 0;
                if (x < w && c == color && x - from < 64) continue;
                if (color != 0) b.pixels(RUN[x - from], (from - w / 2f) * s, (y - h / 2f) * s, 0, s, 0, color);
                from = x;
                color = c;
            }
        }
    }

    /** The same, but it lies on the ground: n x n pixels, and the last row is the furthest away from the winner. */
    static void floor(Brush b, float y, int n, float s, Dots dots) {
        b.push().move(0, y, 0).turnX(-90);
        screen(b, n, n, s, dots);
        b.pop();
    }

    /** How far the middle of a pixel is away from the middle of a picture with n x n pixels. */
    static float far(int x, int y, int n) {
        float a = x + 0.5f - n / 2f, c = y + 0.5f - n / 2f;
        return (float) Math.sqrt(a * a + c * c);
    }

    /** The same for a square with cut corners, the shape of a pond. */
    static float pond(int x, int y, int n) {
        float a = Math.abs(x + 0.5f - n / 2f), c = Math.abs(y + 0.5f - n / 2f);
        return Math.max(Math.max(a, c), (a + c) * 0.68f);
    }

    /** A shock wave out of square pixels that runs over the ground while p goes from 0 to 1. */
    static void wave(Brush b, float p, float r, float s, int color) {
        if (p <= 0 || p >= 1) return;
        if (b.rough) s *= 2;
        float front = r * out(p) / s, a = 1 - p;
        int n = 2 * (int) Math.ceil(front);
        b.light(true);
        floor(b, 0.5f, n, s, (x, y) -> {
            float u = front - far(x, y, n);
            return u < 0 || u > 4 ? 0 : alpha(color, a * (u < 1 ? 0.9f : u < 2 ? 0.5f : u < 3 ? 0.25f : 0.1f));
        });
        b.light(false);
    }

    /** The shadow of something that comes down. */
    static void shadow(Brush b, float r, float a) {
        if (a <= 0.02f) return;
        int n = 2 * Math.max(1, Math.round(r / 4));
        int c = alpha(0x05060A, a);
        b.skin(SMOOTH);
        floor(b, 0.3f, n, 4, (x, y) -> far(x, y, n) < n / 2f ? c : 0);
        b.skin(GRAIN);
    }

    /**
     * A pond of moving pixels: r is how far it reaches, s the size of a pixel.
     *
     * @param tones from the darkest to the lightest one, the last one is the foam at the edge
     */
    static void pool(Brush b, float t, float r, float s, float flow, int... tones) {
        if (r < s) return;
        int n = 2 * (int) Math.ceil(r / s), last = tones.length - 1;
        float edge = r / s;
        floor(b, 0.35f, n, s, (x, y) -> {
            float d = pond(x, y, n);
            if (d > edge) return 0;
            if (d > edge - 1) return tones[last];
            float v = noise(x * 0.36f + t * flow, y * 7) * 0.55f + noise(y * 0.36f - t * flow * 0.7f, x * 13 + 99) * 0.45f;
            // a dark edge makes it look deep
            return d > edge - 2 ? tones[0] : tones[Math.min(last - 1, (int) (clamp(v * 1.5f - 0.25f) * last))];
        });
    }

    // ---------- light ----------

    /** A flash that is gone after a tenth of a second. */
    static void flash(Brush b, float age, float y, float size, int color) {
        if (age >= 0 && age < 0.13f) b.glow(0, y, 0, size, color, 1.5f * (1 - age / 0.13f));
    }

    /** A square pillar of light that fades towards the top: r is half of its width. */
    static void pillar(Brush b, float r, float h, int color, float a) {
        if (a <= 0.01f) return;
        int none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        for (int k = 0; k < 2; k++) {
            float w = r * (1 - 0.35f * k);
            int c = alpha(color, a * (0.2f + 0.08f * k));
            for (int i = 0; i < 4; i++) {
                b.quad(-w, 0.4f, w, c, w, 0.4f, w, c, w, h, w, none, -w, h, w, none);
                b.turnY(90);
            }
        }
        b.light(false);
    }

    /** A box from its lowest corner that shines by itself, but still has a light top and darker sides. Without a bottom. */
    static void lamp(Brush b, float x, float y, float z, float w, float h, float d, int color) {
        b.push().move(x + w / 2, y, z + d / 2).bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            boolean front = (i & 1) == 0;
            face(b, front ? w : d, h, (front ? d : w) / 2, i == 0 ? color : shade(color, front ? 0.86f : 0.76f));
            b.turnY(90);
        }
        b.move(0, h, d / 2).turnX(-90);
        face(b, w, d, 0, mix(color, 0xFFFFFF, 0.3f));
        b.bright(false).skin(GRAIN).pop();
    }

    /** One side that stands on 0, w wide and h high. */
    private static void face(Brush b, float w, float h, float z, int color) {
        b.push().size(w, h, 1);
        b.pixels(RUN[1], -0.5f, 0, z, 1, 0, color);
        b.pop();
    }

    // ---------- things that fly ----------

    interface Piece {
        void paint(int i, float age);
    }

    /** Throws things out of the middle: they fall, bounce once, lie there and shrink away at the end of their life. */
    static void toss(Brush b, float t, float life, int n, float wide, float up, int seed, Piece piece) {
        if (t <= 0 || t >= life) return;
        if (b.rough) n = (n + 1) / 2;
        for (int i = 0; i < n; i++) {
            float a = i * 137.5f + 40 * rnd(seed + i), v = wide * rnd(seed + i * 3 + 1, 0.3f, 1), u = up * rnd(seed + i * 5 + 2, 0.45f, 1), land = 2 * u / GRAVITY;
            float left = clamp((life * rnd(seed + i * 11, 0.8f, 1) - t) * 5);
            if (left <= 0) continue;
            float go = v * (Math.min(t, land) + 0.4f * clamp((t - land) / land) * land), y = t < land ? u * t - GRAVITY * t * t / 2 : 0.07f * u * u / GRAVITY * hill((t - land) / (land * 0.4f));
            b.push().move(sin(a) * go, y, cos(a) * go).turnY(a).size(left);
            piece.paint(i, Math.min(t, land));
            b.pop();
        }
    }

    /** Pixels a second, every second. */
    private static final float GRAVITY = 230;

    /** Pieces of a block. */
    static void pieces(Brush b, float t, float life, int n, float wide, float up, float s, int seed, int... colors) {
        toss(b, t, life, n, wide, up, seed, (i, age) -> {
            float k = s * rnd(seed + i * 7, 0.5f, 1.1f);
            b.move(0, k / 2, 0).turnX(age * 420 * rnd(i + 3)).turnZ(age * 300 * rnd(i + 9));
            b.cube(0, 0, 0, k, colors[i % colors.length]);
        });
    }

    /** Small clouds that drift outwards and shrink in steps, like the ones of the game. r and h: how far they go. */
    static void puffs(Brush b, float t, int n, float r, float h, float s, int seed, int... colors) {
        if (t <= 0 || t > 1.2f) return;
        if (b.rough) n = (n + 1) / 2;
        b.skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float start = 0.12f * rnd(seed + i), p = (t - start) / rnd(seed + i * 3, 0.5f, 1.05f);
            if (p <= 0 || p >= 1) continue;
            float a = i * 137.5f + 50 * rnd(seed + i * 5), far = r * (0.35f + 0.65f * rnd(seed + i * 7)) * out(p), k = s * rnd(seed + i * 9, 0.7f, 1.15f) * (float) Math.ceil((1 - p) * 4) / 4;
            b.cube(sin(a) * far, k / 2 + h * rnd(seed + i * 11, 0.2f, 1) * out(p * 0.8f), cos(a) * far, k, colors[i % colors.length]);
        }
        b.skin(GRAIN);
    }

    /** Flat clouds that creep over the ground: r is how far they reach, a how thick they are. */
    static void mist(Brush b, float t, int n, float r, float a, int seed, int color) {
        if (a <= 0.02f) return;
        b.skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.12f, 0.22f) + rnd(seed + i * 3)), w = i * 137.5f + 40 * p, far = r * (0.25f + 0.75f * rnd(seed + i * 5)) * (0.75f + 0.35f * p), s = rnd(seed + i * 7, 9, 19);
            b.on(sin(w) * far, 0.4f + 2.5f * rnd(seed + i * 9), cos(w) * far, s, 2.4f, s * 0.7f, alpha(mix(color, 0xFFFFFF, 0.12f * (i % 3)), a * Math.min(1, 2 * hill(p))));
        }
        b.skin(GRAIN);
    }

    /** Swings out after a hit: 1 at first, then less and less in both directions. */
    static float ring(float age, float perSecond, float calm) {
        return age < 0 ? 0 : (float) (Math.exp(-calm * age) * Math.cos(age * perSecond * 2 * Math.PI));
    }

    // ---------- the ghost ----------

    /** Faces of the ghost. */
    static final int CALM = 0, SCARED = 1, DIZZY = 2, HAPPY = 3;
    private static final String[][] FACES = {
            {"........", "........", "........", "........", ".ba..ab.", "........", "...aa...", "........"},
            {"........", "........", ".bb..bb.", ".ba..ab.", ".bb..bb.", "........", "..aaaa..", "..aaaa.."},
            {"........", "........", "a.a..a.a", ".a....a.", "a.a..a.a", "........", ".a.a.a..", "..a.a.a."},
            {"........", "........", "........", "........", ".ba..ab.", "........", ".a....a.", "..aaaa.."}};

    /** The ghost of the one who was beaten: 32 high, looks to +z. arms: how far they are up in degrees, run: how far the legs swing. */
    static void ghost(Brush b, int color, float a, float arms, float run, int face) {
        if (a <= 0.02f) return;
        int skin = alpha(color, a), shirt = alpha(mix(color, 0x3E8FA8, 0.35f), a), pants = alpha(mix(color, 0x39479A, 0.4f), a), hair = alpha(mix(color, 0x2A3550, 0.5f), a);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, 12, 0).turnX(s * run);
            lamp(b, -1.95f, -12, -1.95f, 3.9f, 12, 3.9f, pants);
            b.pop();
            b.push().move(s * 5, 22, 0).turnZ(s * arms).turnX(-s * run);
            lamp(b, s * 1.05f - 1.95f, -10, -1.95f, 3.9f, 12, 3.9f, skin);
            lamp(b, s * 1.05f - 2.1f, -3, -2.1f, 4.2f, 5.1f, 4.2f, shirt);
            b.pop();
        }
        lamp(b, -3.95f, 12, -2, 7.9f, 12, 4, shirt);
        lamp(b, -4, 24.05f, -4, 8, 8, 8, skin);
        lamp(b, -4.2f, 30, -4.2f, 8.4f, 2.3f, 8.4f, hair);
        lamp(b, -4.2f, 25.5f, -4.2f, 8.4f, 4.5f, 2.6f, hair);
        b.bright(true).skin(SMOOTH).pixels(FACES[face], -4, 24.05f, 4.06f, 1, 0, alpha(0x101828, a), alpha(0xFFFFFF, a)).bright(false).skin(GRAIN);
    }

    // ---------- the ground hides what is below it ----------

    /** Remembers what is painted already, for {@link #bury}. */
    static int[] mark(Brush b) {
        return new int[]{b.faces[0].count, b.faces[1].count, b.faces[2].count};
    }

    /** Cuts off everything below the ground that was painted since the mark, so that things can rise out of it even where nothing hides them. */
    static void bury(Brush b, int[] mark) {
        for (int layer = 0; layer < 3; layer++) {
            Faces f = b.faces[layer];
            int to = mark[layer];
            for (int i = to; i < f.count; i++) {
                boolean seen = false;
                for (int k = i * 20 + 1; k < i * 20 + 20; k += 5) {
                    seen |= f.at[k] > 0.05f;
                    f.at[k] = Math.max(0, f.at[k]);
                }
                if (!seen) continue;
                if (to < i) copy(f, i, to);
                to++;
            }
            f.count = to;
        }
    }

    private static void copy(Faces f, int from, int to) {
        System.arraycopy(f.at, from * 20, f.at, to * 20, 20);
        System.arraycopy(f.color, from * 4, f.color, to * 4, 4);
        System.arraycopy(f.plane, from * 4, f.plane, to * 4, 4);
        f.bright[to] = f.bright[from];
        f.closed[to] = f.closed[from];
        f.round[to] = f.round[from];
        if (f.round[from]) System.arraycopy(f.normal, from * 12, f.normal, to * 12, 12);
    }

    // ---------- letters ----------

    private static final String GLYPHS = "ABEFGIKLMNOPRSTVWY0123456789";
    private static final String[][] FONT = {
            {".aaa.", "a...a", "a...a", "aaaaa", "a...a", "a...a", "a...a"}, {"aaaa.", "a...a", "a...a", "aaaa.", "a...a", "a...a", "aaaa."},
            {"aaaaa", "a....", "a....", "aaaa.", "a....", "a....", "aaaaa"}, {"aaaaa", "a....", "a....", "aaaa.", "a....", "a....", "a...."},
            {".aaa.", "a...a", "a....", "a..aa", "a...a", "a...a", ".aaa."}, {"aaaaa", "..a..", "..a..", "..a..", "..a..", "..a..", "aaaaa"}, {"a...a", "a..a.", "a.a..", "aa...", "a.a..", "a..a.", "a...a"},
            {"a....", "a....", "a....", "a....", "a....", "a....", "aaaaa"},
            {"a...a", "aa.aa", "a.a.a", "a.a.a", "a...a", "a...a", "a...a"}, {"a...a", "aa..a", "aa..a", "a.a.a", "a..aa", "a..aa", "a...a"},
            {".aaa.", "a...a", "a...a", "a...a", "a...a", "a...a", ".aaa."}, {"aaaa.", "a...a", "a...a", "aaaa.", "a....", "a....", "a...."},
            {"aaaa.", "a...a", "a...a", "aaaa.", "a.a..", "a..a.", "a...a"}, {".aaaa", "a....", "a....", ".aaa.", "....a", "....a", "aaaa."}, {"aaaaa", "..a..", "..a..", "..a..", "..a..", "..a..", "..a.."},
            {"a...a", "a...a", "a...a", "a...a", "a...a", ".a.a.", "..a.."}, {"a...a", "a...a", "a...a", "a.a.a", "a.a.a", "aa.aa", "a...a"},
            {"a...a", "a...a", ".a.a.", "..a..", "..a..", "..a..", "..a.."},
            {".aaa.", "a...a", "a..aa", "a.a.a", "aa..a", "a...a", ".aaa."}, {"..a..", ".aa..", "..a..", "..a..", "..a..", "..a..", ".aaa."},
            {".aaa.", "a...a", "....a", "...a.", "..a..", ".a...", "aaaaa"}, {".aaa.", "a...a", "....a", "..aa.", "....a", "a...a", ".aaa."},
            {"...a.", "..aa.", ".a.a.", "a..a.", "aaaaa", "...a.", "...a."}, {"aaaaa", "a....", "aaaa.", "....a", "....a", "a...a", ".aaa."},
            {".aaa.", "a....", "a....", "aaaa.", "a...a", "a...a", ".aaa."}, {"aaaaa", "....a", "...a.", "...a.", "..a..", "..a..", "..a.."},
            {".aaa.", "a...a", "a...a", ".aaa.", "a...a", "a...a", ".aaa."}, {".aaa.", "a...a", "a...a", ".aaaa", "....a", "....a", ".aaa."}};

    /** The 7 rows of a letter or a number, 5 pixels each. */
    static String[] glyph(char c) {
        return FONT[GLYPHS.indexOf(c)];
    }

    /** Letters that stand on 0 around the middle and look to +z. With a depth of 0 they are flat. */
    static void word(Brush b, String text, float s, float z, float depth, int color) {
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) != ' ') b.pixels(glyph(text.charAt(i)), (i * 6 - (text.length() * 6 - 1) / 2f) * s, 0, z, s, depth, color);
    }
}
