package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Parts out of boxes that the buddies without fur share: stepped bodies, faces, flames, arms, light, and a carved pumpkin. */
final class Bricks {
    private Bricks() {
    }

    /**
     * Begins a buddy that moves the way it feels; {@link Brush#pop} ends it. Inside a unit is half a pixel, like with the babies
     * of the game, so everything can stand on a grid of whole numbers.
     */
    static Brush start(Brush b, float t, Motion m) {
        return Feel.move(b.push(), t, m, 2.6f).turnY(9 * wave(t, 0.11f)).size(0.5f);
    }

    /** The color of a body in its mood: red with anger, pale with fear. */
    static int feel(int color, Motion m) {
        return mix(mix(color, 0xE83A2A, 0.24f * Feel.of(m, Motion.ANGRY)), 0xDCEBFF, 0.25f * Feel.of(m, Motion.SCARED));
    }

    // ---------- bodies ----------

    /** Boxes that stand on each other. sizes has the width, height and depth of each one, from the bottom to the top. */
    static void tower(Brush b, float y, float[] sizes, int... colors) {
        for (int i = 0, k; i < sizes.length; i = k) {
            float h = sizes[i + 1];
            int big = i;
            // far away a thin step becomes part of the layer next to it
            for (k = i + 3; b.rough && k < sizes.length && Math.min(sizes[k + 1], sizes[big + 1]) < 1; k += 3) {
                h += sizes[k + 1];
                if (sizes[k + 1] > sizes[big + 1]) big = k;
            }
            b.on(0, y, 0, sizes[big], h, sizes[big + 2], colors[big / 3 % colors.length]);
            y += h;
        }
    }

    /** A round plate in steps, like circles that are built out of blocks. r is how far it reaches. */
    static void plate(Brush b, float y, float h, float r, int color) {
        if (b.rough) {
            b.on(0, y, 0, r * 1.9f, h, r * 1.2f, color).on(0, y + 0.02f, 0, r * 1.2f, h - 0.04f, r * 1.9f, color);
            return;
        }
        // every box is a little lower than the one before, or their tops would flicker
        float near = Math.round(r * 0.8f), mid = Math.round(r * 1.25f), far = Math.round(r * 1.75f);
        b.on(0, y, 0, r * 2, h, near, color).on(0, y + 0.02f, 0, far, h - 0.04f, mid, color);
        b.on(0, y + 0.04f, 0, mid, h - 0.08f, far, color).on(0, y + 0.06f, 0, near, h - 0.12f, r * 2, color);
    }

    /** A ball in steps, 12 wide, around 0, 0, 0. It has seven layers from the bottom to the top, each with its own color. */
    static void ball(Brush b, Motion m, int... layers) {
        b.skin(GRAIN);
        for (int i = 0; i < 7; i++) {
            int c = feel(layers[i], m);
            float y = LAYERS[i], h = LAYERS[i + 1] - y;
            boolean mid = i > 1 && i < 5;
            if (i == 0 || i == 6) b.on(0, y, 0, 6, h, 6, c);
            else b.on(0, y, 0, mid ? 12 : 10, h, mid ? 8 : 6, c).on(0, y + 0.02f, 0, mid ? 8 : 6, h - 0.04f, mid ? 12 : 10, c);
            if (i > 0 && i < 6 && !b.rough) b.on(0, y + 0.04f, 0, mid ? 10.4f : 8.4f, h - 0.08f, mid ? 10.4f : 8.4f, c);
        }
    }

    private static final float[] LAYERS = {-6, -5, -3.6f, -1.6f, 1, 3.4f, 5, 6};

    /** The same picture on all four sides of a square body that reaches out r from its middle. x is the left edge of the picture. */
    static void around(Brush b, String[] rows, float x, float y, float r, int... colors) {
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(rows, x, y, r + 0.05f, 1, 0, colors).pop();
    }

    /** A picture with thickness around the middle of z. x and y are the middle of its lower edge. */
    static void slab(Brush b, String[] rows, float x, float y, float depth, int... colors) {
        b.pixels(rows, x - rows[0].length() / 2f, y, -depth / 2, 1, depth, colors);
    }

    /** Two thick pictures of the same size in each other: a thin one for the edge and a thicker one for the body. Far away the body is only painted on. */
    static void layers(Brush b, String[] edge, String[] body, float x, float y, float thin, float thick, int[] edgeColors, int... colors) {
        slab(b, edge, x, y, b.rough ? thick - 0.04f : thin, edgeColors);
        if (b.rough) for (int k = 0; k < 2; k++) b.turnY(180).pixels(body, x - body[0].length() / 2f, y, thick / 2, 1, 0, colors);
        else slab(b, body, x, y, thick, colors);
    }

    /** The twelve edges of a cube around 0, 0, 0. */
    static void frame(Brush b, float s, float w, int color) {
        float h = s / 2;
        for (int i = -1; i <= 1; i += 2) for (int k = -1; k <= 1; k += 2) {
            b.cube(0, i * h, k * h, s + w, w, w, color);
            b.cube(i * h, 0, k * h, w, s - w, w, color);
            b.cube(i * h, k * h, 0, w, w, s - w, color);
        }
    }

    /**
     * A soft arm that hangs down from 0, 0, 0. Every piece follows the one before a little later.
     *
     * @param curl  how much every joint is bent to the front, in degrees
     * @param swing how far every joint swings, in degrees
     */
    static void arm(Brush b, float t, int pieces, float length, float w0, float w1, float curl, float swing, int seed, int... colors) {
        b.push();
        for (int i = 0; i < pieces; i++) {
            float w = lerp(w0, w1, i / (pieces - 1f));
            b.turnX(-curl - swing * wave(t - i * 0.14f + seed * 0.29f, 0.5f)).turnZ(swing * 0.7f * wave(t - i * 0.14f + seed * 0.17f, 0.4f));
            b.on(0, -length, 0, w, length + w * 0.2f, w, colors[i % colors.length]);
            b.move(0, -length, 0);
        }
        b.pop();
    }

    /** A flame that stands on 0, 0, 0: boxes that get smaller and follow each other. The colors go from the bottom to the top. */
    static void flame(Brush b, float t, float w, float h, int seed, int... colors) {
        if (b.rough) {
            b.on(0, 0, 0, w * 0.8f, h * 0.75f, w * 0.8f, colors[0]);
            return;
        }
        int n = colors.length;
        b.push();
        for (int i = 0; i < n; i++) {
            float s = w * (1 - 0.85f * i * i / (n * n)) * (i == 0 ? 0.85f : 1), high = h / n * (1 + 0.2f * wave(t + seed * 0.37f - i * 0.1f, 1.7f));
            b.on(0, 0, 0, s, high, s, colors[i]);
            b.move(0.13f * w * wave(t - i * 0.12f + seed * 0.71f, 1.3f), high, 0.08f * w * wave(t - i * 0.12f + seed * 0.53f, 1.1f));
        }
        b.pop();
    }

    // ---------- light ----------

    /** Soft light behind and around a body, seen from the front and from behind. {@link Brush#glow} would cut through the face. */
    static void halo(Brush b, float y, float size, int rgb, float power) {
        if (b.rough) return;
        int a = alpha(rgb, power * 0.6f), c = alpha(rgb, power * 0.25f), none = 0x01000000 | rgb & 0xFFFFFF;
        b.light(true).push().move(0, y, 0).turnX(90);
        b.disc(12, 0, 0, a, size * 0.25f, c);
        b.disc(12, 0, size * 0.25f, c, size * 0.5f, none);
        b.pop().light(false);
    }

    /** Small cubes that rise around the body, turn and vanish. */
    static void sparks(Brush b, float t, int n, float r, float y, float h, float size, int seed, int... colors) {
        if (b.rough) return;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.35f, 0.6f) + rnd(seed + i * 7)), a = 40 + 240 * rnd(seed + i * 3) + p * 50, far = r * rnd(seed + i * 5, 0.6f, 1.1f), old = b.fade(hill(p) * 3);
            b.cube(sin(a) * far, y + h * p, cos(a) * far, size * (1.15f - p * 0.6f), colors[i % colors.length]);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- faces ----------

    private static final String[] BEAD = {"aaB", "aaa", "aaa", "aaa"}, CHEEK = {"aa"};
    /** Size of a pixel in a face on a head of 10 pixels. */
    static final float S = 0.75f;

    /** Colors of a face: the eyes, the light in them, the mouth, and the cheeks (0 for none). */
    static final int[] FACE = {0x1B1722, 0xFFFFFF, 0x2A2433, 0xFFB3C8};

    /** Eyes, mouth and cheeks on a head of 10 pixels. x is how far the middle of an eye is away from the middle, y its height, z the surface of the head. */
    static void face(Brush b, float t, Motion m, float x, float y, float z, int seed, int[] c) {
        face(b, t, m, x, y, z, S, seed, c);
    }

    /** The same on a smaller or bigger head; s is the size of a pixel. */
    static void face(Brush b, float t, Motion m, float x, float y, float z, float s, int seed, int[] c) {
        eyes(b, t, m, x, y, z, s, seed, c);
        Feel.mouth(b, t, m, y - 3.2f * s, z, s, c[2]);
        cheeks(b, m, x + 1.3f * s, y - 3.7f * s, z, s, c[3]);
    }

    /** Only the eyes; s is the size of their pixels. Now and then they look to one side. */
    static void eyes(Brush b, float t, Motion m, float x, float y, float z, float s, int seed, int[] c) {
        int gaze = m.mood == Motion.CALM ? (int) (rnd(seed + (int) (t / 2.3f)) * 5) / 2 - 1 : 0;
        b.skin(SMOOTH).push().move(0.66f * s * gaze, 0, 0);
        Feel.eyes(b, t, m, x, y, z, s, seed, c[0], BEAD, c[0], c[1]);
        b.pop();
    }

    /** Cheeks of about 2 x 1 pixels around a place. */
    static void cheeks(Brush b, Motion m, float x, float y, float z, float s, int color) {
        if (b.rough || color == 0) return;
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) b.pixels(CHEEK, (k * x - 1.3f * s), y - 0.65f * s, z + 0.02f, 1.3f * s, 0, Feel.cheek(m, color));
    }

    // ---------- a carved pumpkin, on ghosts and on snow golems ----------

    /** One face for each mood. */
    private static final String[][] CARVED = {
            {".aa....aa.", "aaa....aaa", "..........", "a.a.aa.a.a", ".aaaaaaaa."},
            {".a......a.", "a.a....a.a", "..........", "aaaaaaaaaa", ".aa.aa.aa.", "..aaaaaa.."},
            {"a.a....a.a", ".a......a.", "..........", "...aaaa..."},
            {"aaa....aaa", "a.a....a.a", "aaa....aaa", "..........", ".a.a.a.a.a", "a.a.a.a.a."},
            {"a........a", "aaa....aaa", ".aa....aa.", "..........", ".aaaaaaaa.", "a.a.aa.a.a"}};
    private static final String[] RIBS = {"a..a..a"};

    /** A pumpkin with a face in the mood of the buddy, 11 wide, that stands on 0, 0, 0. hole is the color of the light inside, or of the dark. */
    static void pumpkin(Brush b, Motion m, int hole, boolean lit) {
        b.skin(GRAIN).on(0, 0, 0, 11, 8, 11, 0xE58A2C).on(0, 8, 0, 9, 0.6f, 9, 0xF0A03E);
        b.skin(SMOOTH);
        if (!b.rough) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(-4, 0, 5.54f).size(1.15f, 8, 1).pixels(RIBS, 0, 0, 0, 1, 0, 0xC66F1E).pop();
        b.skin(WOOD).on(0.5f, 8.6f, 0, 2, 2, 2, 0x6E8A32);
        String[] face = CARVED[m.mood];
        b.skin(SMOOTH).bright(lit).pixels(face, -5, 6.5f - face.length, 5.6f, 1, 0, hole).bright(false);
    }
}
