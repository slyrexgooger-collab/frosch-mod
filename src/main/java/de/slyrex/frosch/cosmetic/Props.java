package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Parts that many cosmetics use: fire, crystals, frogs, clouds, lightning, swords, eyes. All of them are boxes and flat
 * pixels. With {@link Brush#rough} they leave out what nobody sees from far away.
 */
final class Props {
    static final int[] FIRE = {0xFFFBD6, 0xFFD23C, 0xFF8A1E, 0xE0340F, 0x64120A}, SOUL = {0xECFFFF, 0x86F7F2, 0x25BEDC, 0x1468B0, 0x0B2650},
            TOXIC = {0xF6FFD8, 0xB4F548, 0x4AD338, 0x178F3C, 0x0A4022};

    private static final String[] DOT = {"a"};

    private Props() {
    }

    /** A flat rectangle that looks to +z: one side instead of the six of a box. x and y are its lower left corner. */
    static void patch(Brush b, float x, float y, float z, float w, float h, int color) {
        b.push().move(x, y, z).size(w, h, 1).pixels(DOT, 0, 0, 0, 1, 0, color).pop();
    }

    /** A flat picture for things that can be seen from both sides: the front lies at z, the back, which is mirrored, at -z. */
    static void sheet(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        for (int side = -1; side <= 1; side += 2) b.push().size(1, 1, side).pixels(rows, x, y, z, s, 0, colors).pop();
    }

    /** Soft light around a point for things with many small lights: two upright discs with 12 sides instead of the 48 of {@link Brush#glow}. */
    static void shine(Brush b, float x, float y, float z, float size, int rgb, float power) {
        b.push().move(x, y, z).turnX(90).light(true);
        for (int i = 0; i < 2; i++) {
            b.disc(6, 0, 0, alpha(rgb, power * 0.6f), size / 2, 0x01000000 | rgb & 0xFFFFFF);
            b.turnZ(90);
        }
        b.light(false).pop();
    }

    /** A long dragon that swims through the air. at(u) gives the place of the body, 0 is the head. */
    interface Path {
        void at(float u, float[] out);
    }

    static void serpent(Brush b, float t, Path path, int n, float size, int body, int belly, int mane, float glow) {
        float[] p = new float[3], q = new float[3];
        if (b.rough) n = Math.max(6, n * 3 / 5);
        for (int i = n; i > 0; i--) {
            path.at(i / (float) n, p);
            path.at((i - 0.9f) / n, q);
            float k = i / (float) n, w = size * (k < 0.12f ? 0.82f + k * 1.6f : 1.05f - 0.85f * (k - 0.12f)), dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 1.12f;
            b.push().move(p[0], p[1], p[2]).aim(dx, dy, dz).skin(SCALES);
            b.box(-w / 2, -w / 2, 0, w, w, len, i % 2 == 0 ? body : mix(body, 0, 0.12f));
            b.push().turnX(90);
            patch(b, -w * 0.38f, 0, w * 0.5f + 0.03f, w * 0.76f, len, i % 2 == 0 ? belly : shade(belly, 0.86f));
            b.pop();
            b.bright(true);
            b.taper(0, w * 0.45f, len / 2, w * 0.24f, len * 0.7f, w * 0.75f, 0, 0.1f, mane);
            b.bright(false);
            // four legs
            if (i == n / 4 || i == n * 2 / 3) for (int s = -1; s <= 1; s += 2) {
                b.push().move(s * w * 0.5f, -w * 0.2f, 0).turnZ(s * 38).turnX(26 * wave(t + s * 0.2f, 0.5f));
                b.box(-w * 0.15f, -w * 1.1f, 0, w * 0.32f, w * 1.1f, w * 0.36f, body);
                b.box(-w * 0.24f, -w * 1.3f, -w * 0.06f, w * 0.48f, w * 0.26f, w * 0.7f, mane);
                b.pop();
            }
            if (i == n) {
                b.bright(true);
                b.push().turnX(180);
                for (int s = -1; s <= 1; s++) {
                    b.push().turnY(s * 24);
                    b.push().turnX(90);
                    b.taper(0, 0, 0, w * 1.2f, w * 0.5f, size * (s == 0 ? 2 : 1.4f), 0, 0, mane);
                    b.pop().pop();
                }
                b.pop().bright(false);
            }
            b.pop();
        }
        path.at(0, p);
        path.at(0.04f, q);
        b.push().move(p[0], p[1], p[2]).aim(p[0] - q[0], p[1] - q[1], p[2] - q[2]).size(size / 3.2f);
        serpentHead(b, t, body, belly, mane);
        b.pop();
        if (glow > 0 && !b.rough) b.glow(p[0], p[1], p[2], size * 6, mane, glow);
    }

    /** The head for a body that is 3.2 wide; it looks to +z. */
    private static void serpentHead(Brush b, float t, int body, int belly, int mane) {
        b.skin(SCALES);
        b.cube(0, 0.6f, 1, 4.2f, 3.4f, 4.6f, body);
        b.cube(0, 0.5f, 4.4f, 2.9f, 1.9f, 3, body);
        b.cube(0, 1.5f, 5.3f, 2.2f, 0.7f, 1.4f, mix(body, 0xFFFFFF, 0.25f));
        b.push().move(0, -0.7f, 1.6f).turnX(14 + 8 * wave(t, 0.5f));
        b.cube(0, -0.3f, 2, 2.7f, 0.8f, 4, belly);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1, 0.3f, 3.6f, 0.4f, 0.8f, 0.4f, 0xFFFFFF);
        b.pop();
        for (int s = -1; s <= 1; s += 2) {
            b.bright(true).cube(s * 1.65f, 1.6f, 2.9f, 0.95f, 0.8f, 0.9f, 0xFFF3A0).bright(false);
            b.cube(s * 1.7f, 2.25f, 2.7f, 1.2f, 0.4f, 1.6f, mix(body, 0, 0.3f));
            if (!b.rough) {
                // slit pupils and nostrils
                b.push().turnY(s * 90);
                patch(b, -s * 2.95f - 0.13f, 1.22f, 2.15f, 0.26f, 0.7f, 0x1A1208);
                b.pop();
                patch(b, s * 0.65f - 0.2f, 1.35f, 6.02f, 0.4f, 0.4f, 0x10131A);
            }
            // horns, whiskers and the mane
            b.push().move(s * 1.2f, 2.2f, 0).turnX(-58).turnZ(-s * 16);
            b.taper(0, 0, 0, 0.9f, 0.9f, 3.2f, 0.6f, 0.6f, belly);
            b.move(0, 3, 0).turnX(22);
            b.taper(0, 0, 0, 0.6f, 0.6f, 2.6f, 0.1f, 0.1f, belly);
            b.pop().bright(true).skin(SMOOTH);
            float x = s * 1.4f, y = 0.6f, z = 5.4f;
            for (int k = 0; k < (b.rough ? 0 : 4); k++) {
                float x2 = x + s * 1.65f, y2 = y + 1.3f * wave(t - k * 0.2f + s * 0.1f, 0.7f), z2 = z - 1.7f - k * 0.3f;
                b.bar(x, y, z, x2, y2, z2, 0.32f - k * 0.05f, mane);
                x = x2;
                y = y2;
                z = z2;
            }
            b.push().move(s * 1.9f, 0.4f, -0.6f).turnY(s * 158).turnX(8 * wave(t + s, 0.8f)).turnX(90);
            b.taper(0, 0, 0, 1.6f, 2.6f, 3.8f, 0, 0, mane);
            b.pop().bright(false).skin(SCALES);
        }
        b.push().move(0, 2, -1.2f).turnX(-70);
        b.bright(true).taper(0, 0, 0, 3.4f, 1.2f, 4, 0, 0, mane);
        b.bright(false).skin(GRAIN).pop();
    }

    /** Two eyes that blink. */
    static void eyes(Brush b, float t, float x, float y, float z, float w, float h, int seed) {
        if (fract(t * 0.24f + rnd(seed)) > 0.96f) h = 0.2f;
        for (int s = -1; s <= 1; s += 2) {
            patch(b, s * x - w / 2, y - h / 2, z + 0.06f, w, h, 0x14121A);
            if (h < 0.5f || b.rough) continue;
            b.bright(true);
            patch(b, s * x + w * 0.04f, y + h * 0.06f, z + 0.09f, w * 0.36f, w * 0.36f, 0xFFFFFF);
            b.bright(false);
        }
    }

    /** A four-pointed sparkle that flashes now and then. */
    static void glint(Brush b, float x, float y, float z, float size, float t, int seed, int color) {
        float p = fract(t * 0.45f + rnd(seed)), s = size * hill(p * 3);
        if (s < 0.05f) return;
        b.push().move(x, y, z).turnZ(p * 180);
        b.bright(true);
        b.pic(GLINT, s, s, color);
        b.turnY(90);
        b.pic(GLINT, s, s, color);
        b.bright(false).pop();
    }

    /** A crystal that stands on a point and leans outwards. It shines from the inside, so its color stays clear on the dark side too. */
    static void crystal(Brush b, float x, float y, float z, float w, float h, float lean, float turn, int color, int core) {
        b.push().move(x, y, z).turnY(turn).turnX(lean).turnY(45);
        b.skin(GEM).bright(true);
        if (!b.rough) b.on(0, 0, 0, w * 0.45f, h * 0.8f, w * 0.45f, core);
        b.taper(0, -0.4f, 0, w * 0.8f, w * 0.8f, h * 0.7f, w, w, alpha(shade(color, 0.88f), b.rough ? 0.9f : 0.74f));
        b.taper(0, h * 0.7f - 0.4f, 0, w, w, h * 0.42f, 0, 0, alpha(mix(color, 0xFFFFFF, 0.35f), 0.88f));
        b.bright(false).skin(GRAIN).pop();
    }

    /** Flakes that sink around the middle. */
    static void snow(Brush b, float t, int n, float radius, float top, float fall, int color, int seed) {
        b.bright(true);
        for (int i = 0; i < (b.rough ? n / 2 : n); i++) {
            float p = fract(t * rnd(seed + i, 0.16f, 0.27f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + 50 * wave(t, 0.1f) + p * 60, r = radius * (0.75f + 0.3f * rnd(seed + i * 11));
            float s = 0.9f + 1.1f * rnd(seed + i * 13), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, top - p * fall, cos(a) * r).turnY(a + t * 60).turnZ(t * 80 + i * 40);
            b.pic(FLAKE, s, s, color);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** Cherry petals that sail down. */
    static void petals(Brush b, float t, int n, float radius, float top, float fall, int seed) {
        b.bright(true);
        for (int i = 0; i < (b.rough ? n / 2 : n); i++) {
            float p = fract(t * rnd(seed + i, 0.12f, 0.2f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + p * 150, r = radius * (0.8f + 0.35f * rnd(seed + i * 7)) + 1.2f * sin(p * 540);
            float old = b.fade(Math.min(1, hill(p) * 3)), s = 1.3f + 0.5f * rnd(seed + i);
            b.push().move(sin(a) * r, top - p * fall, cos(a) * r).turnY(a + t * 90).turnX(60 * sin(t * 160 + i * 70)).turnZ(i * 70);
            b.pic(PETAL, s, s, rnd(seed + i * 9) > 0.5f ? 0xFFB3D1 : 0xFFD9E8);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** A flower that looks to +z: petals around a middle. */
    static void flower(Brush b, float size, int petals, int color, int middle) {
        b.push().size(size).skin(FUR);
        for (int p = 0; p < petals; p++) {
            // neighbours never lie at the same depth, so that they do not flicker where they meet
            float z = p == petals - 1 && p % 2 == 0 ? 0.31f : p % 2 == 0 ? 0.25f : 0.19f;
            b.push().turnZ(p * 360f / petals);
            b.cube(0, 1.25f, z, 1.7f, 1.6f, 0.4f, p % 2 == 0 ? color : shade(color, 0.9f));
            if (!b.rough) patch(b, -0.35f, 0.4f, z + 0.23f, 0.7f, 0.7f, shade(color, 0.75f));
            b.pop();
        }
        b.skin(GRAIN).cube(0, 0, 0.45f, 1.2f, 1.2f, 0.7f, middle);
        b.pop();
    }

    /** One side of the wings of a butterfly, its body is at the left: the dark shape, and above it the color with light spots. */
    private static final String[] WING = {
            "..aaa",
            ".aaaa",
            "aaaaa",
            "aaaaa",
            ".aaaa",
            ".aaaa",
            ".aaa.",
            "..a.."}, SPOTS = {
            "..bb.",
            ".bbb.",
            ".bbc.",
            ".....",
            "..cc.",
            "..c..",
            "....."};

    /** A little butterfly around 0, 0, 0 that flies to +z. */
    static void butterfly(Brush b, float t, int color, int light) {
        float flap = 55 * Math.abs(wave(t, 2.4f));
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).turnZ(flap);
            // seen from below, and mirrored from above
            for (int side = -1; side <= 1; side += 2) {
                b.push().size(1, side, 1).turnX(90);
                if (!b.rough) b.pixels(WING, 0, -1.6f, 0.02f, 0.38f, 0, 0x1A1A2A);
                b.pixels(SPOTS, 0, -1.6f, 0.05f, 0.38f, 0, 0, color, light).pop();
            }
            b.pop();
        }
        b.cube(0, 0.05f, 0, 0.3f, 0.3f, 2.2f, 0x1A1A2A);
        b.bright(false).skin(GRAIN);
    }

    /** The puffs of a cloud: middle, size, and how light each of them is. From far away the first four are enough. */
    private static final float[][] PUFFS = {
            {0.2f, 0.3f, 0, 7, 3.6f, 6, 0.7f}, {-4.3f, -0.5f, 0.5f, 5, 2.6f, 4.4f, 0.5f}, {4.4f, -0.3f, -0.4f, 5, 2.8f, 4.6f, 0.55f}, {-1.5f, 2.1f, -0.5f, 4, 2.3f, 3.8f, 1},
            {0.1f, -1.7f, 0.2f, 9.5f, 1.2f, 4.8f, 0}, {2.3f, 1.6f, 0.6f, 3.6f, 2, 3.6f, 0.9f}, {-3.2f, 1, 0.9f, 2.4f, 1.6f, 2.6f, 0.8f}, {1.4f, -0.5f, 2.3f, 3.6f, 2, 2.4f, 0.45f}};

    /** A cloud out of boxes, about 13 wide. */
    static void cloud(Brush b, float t, float x, float y, float z, float size, int top, int bottom) {
        b.push().move(x, y, z).size(size);
        for (int i = 0; i < (b.rough ? 4 : PUFFS.length); i++) {
            float[] p = PUFFS[i];
            float w = 0.2f * wave(t + i * 0.4f, 0.17f);
            b.cube(p[0] + w, p[1], p[2] - w, p[3], p[4], p[5], mix(bottom, top, p[6]));
        }
        b.pop();
    }

    /** Lightning from one point to another, with corners. */
    static void bolt(Brush b, float x0, float y0, float z0, float x1, float y1, float z1, int n, float w, int seed, int color) {
        float len = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)), k = len / n * 0.55f, px = x0, py = y0, pz = z0;
        for (int i = 1; i <= n; i++) {
            float q = i / (float) n, e = i == n ? 0 : k;
            float x = lerp(x0, x1, q) + (rnd(seed * 7 + i * 3) - 0.5f) * 2 * e, y = lerp(y0, y1, q) + (rnd(seed * 7 + i * 3 + 1) - 0.5f) * e, z = lerp(z0, z1, q) + (rnd(seed * 7 + i * 3 + 2) - 0.5f) * 2 * e;
            b.bright(true).bar(px, py, pz, x, y, z, w, 0xFFFFFF);
            b.light(true).bar(px, py, pz, x, y, z, w * 2.6f, alpha(color, 0.34f));
            b.light(false);
            px = x;
            py = y;
            pz = z;
        }
    }

    /** A round plate with steps instead of a smooth edge, out of three boxes. It stands on y; r is half of its width. */
    static void plate(Brush b, float y, float r, float h, int color) {
        // their tops are a little apart, so that they do not flicker
        b.on(0, y, 0, r * 2, h, Math.round(r * 0.8f), color);
        b.on(0, y - 0.02f, 0, Math.round(r * 0.8f), h + 0.04f, r * 2, color);
        b.on(0, y - 0.04f, 0, Math.round(r * 1.5f), h + 0.08f, Math.round(r * 1.5f), color);
    }

    /** A flying saucer, 12 wide at size 1, with a frog as the pilot. */
    static void saucer(Brush b, float t, float size) {
        b.push().size(size);
        saucer(b, t, 0xC3CCDB, 0x7D889C, 0x9DFFC4, 0xA6F0FF);
        b.push().move(0, 1.2f, -0.2f).size(0.36f);
        rider(b, t, 5, 0x4ADE80, 0x8CF7B2, 0xDCFFE6);
        b.pop().pop();
    }

    /** The saucer without a pilot, at size 1: the seat is at a height of 1.2 below a dome that is 4.8 wide and 3 high. */
    static void saucer(Brush b, float t, int hull, int dark, int lens, int glass) {
        b.push().turnY(t * 40).skin(METAL);
        plate(b, -1.3f, 3.5f, 1, dark);
        plate(b, -0.5f, 6, 1, hull);
        plate(b, 0.45f, 4.5f, 0.5f, mix(hull, 0xFFFFFF, 0.5f));
        b.bright(true).skin(SMOOTH);
        b.on(0, -1.6f, 0, 3, 0.4f, 3, lens);
        for (int i = 0; i < (b.rough ? 4 : 8); i++) {
            // a white light runs around the colored ones
            boolean on = (int) (t * 6) % 8 == i;
            b.push().turnY(b.rough ? i * 90 : i * 45);
            if (b.rough) patch(b, -0.6f, -0.25f, 6.1f, 1.2f, 0.5f, hue(i / 4f));
            else b.cube(0, 0, i % 2 == 0 ? 6 : 6.1f, 1.2f, 0.5f, 0.6f, on ? 0xFFFFFF : hue(i / 8f));
            b.pop();
        }
        b.bright(false).pop();
        b.skin(METAL).on(0, 0.8f, 0, 5.4f, 0.45f, 5.4f, dark);
        b.skin(SMOOTH).on(0, 1.2f, 0, 4.8f, 2.2f, 4.8f, alpha(glass, 0.3f)).on(0, 3.4f, 0, 3.4f, 0.8f, 3.4f, alpha(glass, 0.36f));
        b.bright(true);
        patch(b, -1.9f, 2.2f, 2.45f, 0.4f, 0.9f, 0xC0FFFFFF);
        b.bright(false).skin(GRAIN);
    }

    /** A sword of light, h long, that points up. A shine runs over it while shine goes from 0 to 1. */
    static void sword(Brush b, float h, int color, int glow, float shine) {
        int dark = mix(color, 0, 0.55f), edge = mix(color, 0xFFFFFF, 0.55f);
        b.bright(true).skin(METAL);
        // the blade gets thinner in steps, like the one of the sword in the game
        b.on(0, -h * 0.2f, 0, h * 0.17f, h * 0.55f, h * 0.022f, edge);
        b.on(0, -h * 0.2f, 0, h * 0.1f, h * 0.63f, h * 0.04f, color);
        b.on(0, h * 0.42f, 0, h * 0.04f, h * 0.07f, h * 0.02f, edge);
        b.on(0, -h * 0.26f, 0, h * 0.38f, h * 0.06f, h * 0.075f, dark);
        b.on(0, -h * 0.43f, 0, h * 0.055f, h * 0.18f, h * 0.055f, mix(color, 0, 0.72f));
        b.skin(SMOOTH);
        if (!b.rough) {
            b.on(0, -h * 0.5f, 0, h * 0.1f, h * 0.075f, h * 0.08f, dark);
            for (int k = 0; k < 2; k++) {
                b.push().turnY(k * 180);
                patch(b, -h * 0.014f, -h * 0.19f, h * 0.023f, h * 0.028f, h * 0.52f, mix(color, 0, 0.3f));
                patch(b, -h * 0.05f, -h * 0.19f + shine * h * 0.5f, h * 0.026f, h * 0.1f, h * 0.1f, alpha(0xFFFFFF, hill(shine) * 0.9f));
                b.pop();
            }
        }
        // a veil of light around the blade
        int in = alpha(glow, 0.3f), out = 0x01000000 | glow & 0xFFFFFF;
        float y0 = -h * 0.2f, y1 = h * 0.46f, w = h * 0.05f, o = h * 0.17f;
        b.light(true);
        for (int s = -1; s <= 1; s += 2) b.quad(s * w, y0, 0, in, s * o, y0, 0, out, s * o * 0.6f, y1 + o * 0.6f, 0, out, 0, y1, 0, in);
        b.light(false).bright(false).skin(GRAIN);
    }

    /** The big eye of a frog: white, black, and a spot of light. */
    static final String[] EYE = {
            "aaaaa",
            "abbCa",
            "abbba",
            "abbba",
            "aaaaa"};

    /** A frog that sits on 0, 0, 0 and looks to +z; about 9 wide. The mouth goes from 0 to 1. */
    static void frog(Brush b, float t, int seed, float mouth, int main, int dark, int light) {
        int belly = 0xDCFFE6;
        float breath = 0.12f * wave(t, 0.7f), look = 9 * wave(t, 0.09f);
        // legs
        b.skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.9f, 0, -1.4f, 2.4f, 2.9f, 4.2f, dark);
            b.on(s * 2.7f, 0, 3.2f, 1.4f, 2, 1.4f, main);
            if (b.rough) continue;
            b.on(s * 4.2f, 0, 1.4f, 2.5f, 0.7f, 2.8f, main);
            b.on(s * 2.7f, 0, 3.7f, 2, 0.5f, 1.6f, light);
        }
        b.push().size(1 + breath * 0.2f, 1, 1);
        b.on(0, 0.4f, -0.4f, 6.8f, 3.4f + breath, 6.4f, main);
        patch(b, -2.5f, 0.6f, 2.85f, 5, 2.4f, belly);
        b.pop();
        // head: the jaw stays, the top opens
        b.push().move(0, 3 + breath, 0.2f).turnY(look);
        b.on(0, 0, 0.4f, 7.6f, 1.2f, 6.4f, belly);
        if (mouth > 0.02f) {
            // the tongue
            b.push().move(0, 1.2f, 0).turnX(-90);
            patch(b, -3.3f, -3.3f, 0.02f, 6.6f, 6, 0x9E2146);
            patch(b, -1.4f, -3.2f, 0.05f, 2.8f, 4.6f, 0xFF7F9E);
            b.pop();
        }
        b.push().move(0, 1.2f, -2.6f).turnX(-34 * mouth);
        b.on(0, 0, 3, 7.8f, 1.9f, 6.6f, main);
        b.on(0, 1.9f, 2.6f, 6.6f, 0.5f, 5, light);
        if (mouth > 0.02f) {
            b.push().turnX(90);
            patch(b, -3.4f, 0, 0.02f, 6.8f, 6, 0xC2315B);
            b.pop();
        }
        // the line of the mouth runs around the head
        patch(b, -3.92f, -0.12f, 6.33f, 7.84f, 0.3f, 0x17683A);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnY(s * 90);
            patch(b, s > 0 ? -6.32f : 1.3f, -0.12f, 3.93f, 5, 0.3f, 0x17683A);
            b.pop();
        }
        boolean blink = fract(t * 0.23f + rnd(seed)) > 0.965f;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 2.4f, 1.7f, 3.9f, 2.5f, 2.2f, 2.5f, main);
            if (blink) patch(b, s * 2.4f - 0.9f, 2.7f, 5.18f, 1.8f, 0.3f, dark);
            else b.pixels(EYE, s * 2.4f - 0.875f, 2.02f, 5.18f, 0.35f, 0, 0xFBFFF4, 0x0D2017, 0xFFFFFF);
            if (b.rough) continue;
            b.on(s * 2.4f, 3.7f, 3.9f, 2, 0.45f, 2, light);
            patch(b, s * 0.7f - 0.18f, 1.15f, 6.33f, 0.36f, 0.3f, dark);
            patch(b, s * 3.2f - 0.45f, 0.47f, 6.33f, 0.9f, 0.45f, 0xFF9DB4);
        }
        b.pop();
        b.pop();
    }

    /** The same frog where only its head can be seen, as a pilot or a rider; it stands on 0, 0, 0 and is about 8 wide. */
    static void rider(Brush b, float t, int seed, int main, int light, int belly) {
        b.push().turnY(9 * wave(t, 0.09f)).skin(GRAIN);
        b.on(0, 0, -0.4f, 6.4f, 2.9f, 5.6f, main);
        b.on(0, 2.6f, 0.3f, 7.6f, 1.2f, 6.2f, belly);
        b.on(0, 3.8f, 0.2f, 7.8f, 1.9f, 6.6f, main);
        patch(b, -2.5f, 0.2f, 2.42f, 5, 2.4f, belly);
        boolean blink = fract(t * 0.23f + rnd(seed)) > 0.965f;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 2.4f, 5.5f, 1.1f, 2.5f, 2.2f, 2.5f, main);
            if (blink) patch(b, s * 2.4f - 0.9f, 6.5f, 2.38f, 1.8f, 0.3f, shade(main, 0.6f));
            else b.pixels(EYE, s * 2.4f - 0.875f, 5.82f, 2.38f, 0.35f, 0, 0xFBFFF4, 0x0D2017, 0xFFFFFF);
            if (!b.rough) patch(b, s * 3.2f - 0.45f, 4.3f, 3.53f, 0.9f, 0.45f, 0xFF9DB4);
        }
        if (!b.rough) b.on(0, 5.7f, -0.2f, 6.6f, 0.4f, 5, light);
        b.pop();
    }

    static void frog(Brush b, float t, int seed, float mouth) {
        frog(b, t, seed, mouth, 0x4ADE80, 0x1FA55A, 0x8CF7B2);
    }

    /** Flames out of small boxes that rise, shrink and cool down. */
    static void fire(Brush b, float x, float y, float z, float size, float height, float t, int seed, int[] colors) {
        b.bright(true).skin(SMOOTH);
        height *= 0.8f + 0.35f * noise(t * 3, seed + 400);
        int n = b.rough ? 3 : 5;
        for (int i = 0; i < n; i++) {
            float p = fract(t * 1.25f + i / (float) n + rnd(seed)), s = size * (1 - p * 0.8f) * (p < 0.12f ? 0.6f + p * 3.4f : 1);
            float lean = (noise(t * 1.6f - p, seed) - 0.5f) * size * 2 * p, side = (noise(t * 1.6f - p, seed + 90) - 0.5f) * size * 2 * p;
            float old = b.fade(p > 0.75f ? 1 - (p - 0.75f) * 3 : 1);
            b.push().move(x + lean, y + s * 0.4f + p * height, z + side).turnY(45 * i);
            b.cube(0, 0, 0, s, s * (b.rough ? 2.4f : 1.7f), s, ramp(colors, 0.2f + p * 0.72f));
            b.pop();
            b.unfade(old);
        }
        b.cube(x, y + size * 0.35f, z, size * 0.72f, size * 1.2f, size * 0.72f, colors[0]);
        b.bright(false).skin(GRAIN);
    }
}
