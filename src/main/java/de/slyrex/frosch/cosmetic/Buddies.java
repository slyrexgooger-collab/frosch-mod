package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Small friends that float next to the shoulder. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Buddies {
    private Buddies() {
    }

    /** Two eyes that blink. */
    private static void eyes(Brush b, float t, float x, float y, float z, float w, float h, int seed) {
        if (fract(t * 0.24f + rnd(seed)) > 0.96f) h = 0.2f;
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * x, y, z, w, h, 0.12f, 0x14121A);
            if (h > 0.5f) b.bright(true).cube(s * x + w * 0.2f, y + h * 0.24f, z + 0.07f, w * 0.36f, w * 0.36f, 0.05f, 0xFFFFFF);
            b.bright(false);
        }
    }

    /** Round eyes that blink; z is the surface of the head there. */
    private static void beads(Brush b, float t, float x, float y, float z, float r, int seed) {
        boolean shut = fract(t * 0.24f + rnd(seed)) > 0.96f;
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.ball(s * x, y, z, r, shut ? 0.12f : r * 1.2f, r * 0.4f, 0x14121A);
            if (!shut) b.bright(true).cube(s * x + r * 0.3f, y + r * 0.45f, z + r * 0.36f, r * 0.55f, r * 0.55f, 0.08f, 0xFFFFFF).bright(false);
        }
    }

    static void frog(Brush b, float t, Motion m) {
        float p = part(fract(t / 4.5f), 0.55f, 0.72f), up = hill(p) * 4, q = p > 0 && p < 1 ? 0.14f * sin(p * 360) : 0;
        b.push().turnY(t * 14);
        for (int i = 0; i < 3; i++) b.flat(LILY, -0.2f - i * 0.22f, 10.5f, i == 0 ? 0xFFFFFF : 0x6FA57C);
        b.pop();
        b.push().move(0, up, 0).turnY(p > 0 ? 360 * smooth(p) : 0).size(0.68f / (1 + q), 0.68f * (1 + q), 0.68f / (1 + q));
        Hats.frog(b, t, 9, 0.6f * hill(part(fract(t / 4.5f), 0.1f, 0.18f)));
        b.pop();
        // drops splash when it lands
        float d = part(fract(t / 4.5f), 0.71f, 0.8f);
        if (d > 0 && d < 1) for (int i = 0; i < 8; i++) b.bright(true).cube(sin(i * 45) * (2.6f + d * 3.6f), hill(d) * 2.4f, cos(i * 45) * (2.6f + d * 3.6f), 0.5f * (1 - d), 0xA8E4FF);
        b.bright(false);
    }

    static void ghost(Brush b, float t, Motion m) {
        int c = 0xE4F1FAFF, d = 0xD8D3E6F5;
        b.push().turnZ(4 * wave(t, 0.4f)).skin(SMOOTH);
        b.lathe(16, true, new float[]{2.35f, 1.9f, 2.6f, 3.4f, 2.6f, 5, 2.3f, 6.4f, 1.5f, 7.5f, 0, 7.9f}, c);
        // the hem flutters
        for (int i = 0; i < 9; i++) {
            float h = 1 + 0.45f * wave(t + i * 0.23f, 0.8f);
            b.ball(sin(i * 40) * 1.75f, 1.9f - h * 0.35f, cos(i * 40) * 1.75f, 0.72f, h, 0.72f, i % 2 == 0 ? c : d);
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.4f, 4.2f, 0.8f).turnZ(s * (28 + 16 * wave(t + s * 0.2f, 0.7f)));
            b.ball(s * 0.8f, 0, 0, 1.25f, 0.62f, 0.65f, c);
            b.pop();
        }
        beads(b, t, 1, 5.3f, 2.38f, 0.5f, 2);
        b.ball(0, 3.9f, 2.55f, 0.42f, 0.42f + 0.16f * wave(t, 0.5f), 0.15f, 0x2A2433);
        b.ball(-1.75f, 4.3f, 1.95f, 0.45f, 0.26f, 0.2f, 0xFFB3C8);
        b.ball(1.75f, 4.3f, 1.95f, 0.45f, 0.26f, 0.2f, 0xFFB3C8);
        b.glow(0, 4.4f, 0, 15, 0x9FD8FF, 0.45f);
        b.skin(GRAIN).pop();
    }

    static void bee(Brush b, float t, Motion m) {
        int y = 0xFFC93A, k = 0x3A2A1C;
        b.push().turnZ(5 * wave(t, 0.5f)).turnX(4 * wave(t, 0.7f)).skin(FUR);
        b.push().move(0, 3.4f, -0.6f).turnX(90);
        b.ball(0, 0, 0, 2.15f, 3.3f, 2.05f, k, y, y, k, k, y, y, y);
        b.pop();
        b.push().move(0, 3.4f, -3.6f).turnX(-90).cone(0, 0, 0, 0.35f, 1.1f, 0, 0x2A1C12).pop();
        b.skin(SMOOTH).ball(0, 3.5f, 2.4f, 1.85f, 0xFFD65C);
        beads(b, t, 0.85f, 3.9f, 4.02f, 0.5f, 4);
        b.ball(-1.3f, 3, 3.7f, 0.36f, 0.24f, 0.18f, 0xFF9A6A);
        b.ball(1.3f, 3, 3.7f, 0.36f, 0.24f, 0.18f, 0xFF9A6A);
        for (int s = -1; s <= 1; s += 2) {
            b.pipe(6, new float[]{s * 0.7f, 5.1f, 3, 0.14f, s, 6.2f, 3.5f, 0.12f, s * 1.4f, 6.7f, 4.2f, 0.1f}, 0x2A1C12);
            b.ball(s * 1.45f, 6.8f, 4.3f, 0.34f, 0x2A1C12);
            b.push().move(s * 0.8f, 5.3f, -0.2f).turnZ(s * (18 + 34 * wave(t, 11))).turnY(s * -14).bright(true);
            b.ball(s * 2.2f, 0, 0.4f, 2.1f, 0.1f, 1.35f, 0xA8E8F8FF);
            b.ball(s * 1.6f, -0.1f, -1.3f, 1.5f, 0.1f, 0.95f, 0x90E8F8FF);
            b.bright(false).pop();
            for (int i = 0; i < 3; i++) b.rod(s * 0.9f, 1.8f, -1.4f + i * 1.2f, s * 1.1f, 0.8f, -1.5f + i * 1.2f, 0.16f, 0x2A1C12);
        }
        b.skin(GRAIN).pop();
    }

    static void slime(Brush b, float t, Motion m) {
        float p = fract(t * 0.85f), up = hill(part(p, 0.3f, 1)) * 4.4f, q = p < 0.3f ? -0.26f * hill(p / 0.3f) : 0.14f * hill(part(p, 0.3f, 0.75f));
        b.push().move(0, up, 0).size(1 - q * 0.6f, 1 + q, 1 - q * 0.6f).skin(SMOOTH);
        b.on(0, 1, 0, 3.4f, 3.4f, 3.4f, 0x4FC95A);
        b.on(0, 1.4f, 1.75f, 1, 0.5f, 0.1f, 0x173A1C);
        b.cube(-0.95f, 3.5f, 1.8f, 0.9f, 1, 0.2f, 0x173A1C);
        b.cube(0.95f, 3.5f, 1.8f, 0.9f, 1, 0.2f, 0x173A1C);
        b.on(0, 0, 0, 5.4f, 5.4f, 5.4f, 0x8068E87A);
        b.bright(true).cube(-1.7f, 4.4f, 2.72f, 0.8f, 0.8f, 0.05f, 0xC0FFFFFF);
        b.bright(false).skin(GRAIN).pop();
        if (p < 0.24f) for (int i = 0; i < 7; i++) b.cube(sin(i * 51) * (2.8f + p * 12), hill(p * 4) * 1.6f, cos(i * 51) * (2.8f + p * 12), 0.6f * (1 - p * 4), 0x68E87A);
    }

    static void bat(Brush b, float t, Motion m) {
        float s = wave(t, 2.6f);
        b.push().move(0, -0.6f * s, 0).skin(FUR);
        b.on(0, 2, 0, 2.7f, 3, 2.3f, 0x4A3E5C);
        b.on(0, 2.5f, 1.1f, 1.8f, 2, 0.25f, 0x6B5A80);
        b.on(0, 4.7f, 0.3f, 3.5f, 2.9f, 3, 0x55476A);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.2f, 7.3f, 0.2f).turnZ(-k * 14);
            b.taper(0, 0, 0, 1.7f, 0.8f, 2.4f, 0.4f, 0.4f, 0x55476A);
            b.taper(0, 0.2f, 0.4f, 1, 0.15f, 1.6f, 0.2f, 0.1f, 0xE58FB8);
            b.pop();
            b.bright(true).cube(k * 0.85f, 6.3f, 1.85f, 0.8f, 0.9f, 0.1f, 0xFF4B5E).bright(false);
            b.cube(k * 0.45f, 4.8f, 1.85f, 0.3f, 0.6f, 0.15f, 0xFFFFFF);
            b.on(k * 0.7f, 1.3f, 0, 0.5f, 0.9f, 0.6f, 0x3A3048);
            b.push().move(k * 1.3f, 4.2f, 0).turnZ(k * (12 + 38 * s)).turnY(k * 9).skin(GRAIN);
            b.box(k > 0 ? 0 : -3.6f, 0, -1.4f, 3.6f, 0.2f, 3, 0x6B4A86);
            b.box(k > 0 ? 0 : -3.6f, -0.05f, 1.4f, 3.6f, 0.4f, 0.45f, 0x3A3048);
            b.move(k * 3.6f, 0, 0).turnZ(k * (8 + 30 * wave(t - 0.07f, 2.6f)));
            b.box(k > 0 ? 0 : -3.2f, 0, -0.9f, 3.2f, 0.2f, 2.4f, 0x7D589C);
            b.box(k > 0 ? 0 : -3.2f, -0.05f, 1.3f, 3.2f, 0.35f, 0.4f, 0x3A3048);
            b.pop().skin(FUR);
        }
        b.skin(GRAIN).pop();
    }

    static void dragon(Brush b, float t, Motion m) {
        int c = 0xE2473B, d = 0xB02F2E, y = 0xFFD27A;
        float breath = fract(t / 5.5f), fire = hill(part(breath, 0.72f, 0.95f)), s = wave(t, 1.5f);
        b.push().move(0, 0.5f - 0.5f * s, 0).skin(SCALES);
        b.push().move(0, 3.2f, -0.6f).turnX(-8);
        b.cube(0, 0, 0, 3.3f, 3.2f, 4.6f, c);
        b.cube(0, -0.5f, 1.2f, 2.5f, 2.4f, 2.6f, y);
        for (int i = 0; i < 3; i++) b.taper(0, 1.5f, 1.3f - i * 1.4f, 0.7f, 1, 1, 0.1f, 0.1f, y);
        for (int k = -1; k <= 1; k += 2) {
            b.on(k * 1.3f, -2.7f, -1.2f, 1.2f, 1.6f, 1.5f, d);
            b.on(k * 1.2f, -2.4f, 1.6f, 0.9f, 1.4f, 1, d);
            b.push().move(k * 1.4f, 1.2f, -0.4f).size(k, 1, 1).turnY(24 + 34 * s).turnZ(24 + 9 * s);
            b.pic(BAT, 0, -4.6f, 9.5f, 9.5f, 0, 0xFF6A52);
            b.pop();
        }
        // the tail
        b.push().move(0, -0.4f, -2);
        float w = 1.8f;
        for (int i = 0; i < 5; i++) {
            b.turnY(13 * wave(t - i * 0.13f, 0.6f)).turnX(-7);
            b.cube(0, 0, -0.9f, w, w, 2, i % 2 == 0 ? c : d);
            b.move(0, 0, -1.7f);
            w *= 0.78f;
        }
        b.turnX(-90).taper(0, -0.4f, 0, 1.6f, 0.5f, 1.7f, 0, 0.2f, y);
        b.pop().pop();
        // the head
        b.push().move(0, 5, 2).turnY(10 * wave(t, 0.21f)).turnX(-10 * fire);
        b.cube(0, 1, 0.4f, 3.5f, 3, 3.3f, c);
        b.cube(0, 0.5f, 2.6f, 2.5f, 1.5f, 1.8f, c);
        b.push().move(0, -0.4f, 1.6f).turnX(26 * fire);
        b.cube(0, 0, 0.9f, 2.3f, 0.6f, 1.9f, y);
        b.pop();
        b.cube(-0.6f, 1.1f, 3.52f, 0.4f, 0.35f, 0.08f, 0x5A1416);
        b.cube(0.6f, 1.1f, 3.52f, 0.4f, 0.35f, 0.08f, 0x5A1416);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.2f, 2.3f, -0.6f).turnX(-38).turnZ(-k * 14);
            b.taper(0, 0, 0, 0.9f, 0.9f, 2.4f, 0.1f, 0.1f, y);
            b.pop();
        }
        b.skin(GRAIN);
        eyes(b, t, 1.1f, 1.7f, 2.1f, 0.8f, 1.1f, 6);
        if (fire > 0.02f) {
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 9; i++) {
                float p = fract(t * 2.2f + i / 9f);
                b.cube((rnd(i) - 0.5f) * 2.4f * p, 0.3f + (rnd(i + 9) - 0.4f) * 2 * p, 3.6f + p * 6.5f * fire, 0.5f + p * 1.3f, alpha(ramp(Hats.FIRE, 0.1f + p * 0.7f), 1 - p * p));
            }
            b.glow(0, 0.3f, 6, 7 * fire, 0xFF8A2A, 0.9f);
            b.bright(false).skin(GRAIN);
        }
        b.pop().pop();
    }

    static void star(Brush b, float t, Motion m) {
        b.push().move(0, 4, 0).turnY(26 * wave(t, 0.2f)).turnZ(8 * wave(t, 0.33f)).bright(true).skin(SMOOTH);
        b.push().size(1, 1, 0.62f);
        for (int i = 0; i < 5; i++) {
            float x = sin(i * 72), y = cos(i * 72);
            b.pipe(10, new float[]{0, 0, 0, 1.95f, x * 1.6f, y * 1.6f, 0, 1.6f, x * 3, y * 3, 0, 0.95f, x * 3.6f, y * 3.6f, 0, 0.5f, x * 3.8f, y * 3.8f, 0, 0}, 0xFFD23E, i % 2 == 0 ? 0xFFD84A : 0xFFCF38, 0xFFDC5C, 0xFFE88A);
        }
        b.ball(0, 0, 0, 2.05f, 0xFFD84A);
        b.pop();
        beads(b.bright(false), t, 0.75f, 0.45f, 1.2f, 0.42f, 8);
        b.bright(true).pipe(6, new float[]{-0.55f, -0.45f, 1.22f, 0.1f, -0.25f, -0.8f, 1.28f, 0.13f, 0.25f, -0.8f, 1.28f, 0.13f, 0.55f, -0.45f, 1.22f, 0.1f}, 0x7A3E12);
        b.ball(-1.3f, -0.35f, 1.05f, 0.36f, 0.26f, 0.15f, 0xFF9A7A);
        b.ball(1.3f, -0.35f, 1.05f, 0.36f, 0.26f, 0.15f, 0xFF9A7A);
        b.pop();
        b.glow(0, 4, 0, 16, 0xFFC93A, 0.6f);
        for (int i = 0; i < 6; i++) {
            float a = i * 60 + t * 70;
            Hats.glint(b, sin(a) * 5.4f, 4 + 3 * sin(a * 2), cos(a) * 5.4f, 2, t * 1.6f, i + 130, 0xFFF3B0);
        }
        b.bright(false).skin(GRAIN);
    }

    static void ufo(Brush b, float t, Motion m) {
        b.push().move(0, 4.6f, 0).turnZ(7 * wave(t, 0.3f)).turnX(6 * wave(t, 0.41f));
        Hats.saucer(b, t, 0.82f);
        b.pop().light(true);
        float on = smooth(part(wave(t, 0.12f), -0.2f, 0.2f));
        b.tube(12, -2.5f, 3.2f * on, 0x01A0FFC0, 3.8f, 1.3f, alpha(0x80FFB0, 0.4f * on));
        b.light(false);
    }

    static void penguin(Brush b, float t, Motion m) {
        // a small floe carries it
        b.skin(GEM);
        b.push().turnY(20);
        b.lathe(8, false, new float[]{0, -1.9f, 2.6f, -1.9f, 3.9f, -0.9f, 3.7f, -0.1f, 0, -0.1f}, 0x9BD4F2, 0x9BD4F2, 0xC4EAFB, 0xE6F8FF);
        b.pop();
        b.push().turnZ(5 * wave(t, 0.9f)).skin(FUR);
        b.ball(0, 3.4f, 0, 2.35f, 3.3f, 2.1f, 0x232733);
        b.skin(SMOOTH).ball(0, 2.7f, 0.6f, 1.85f, 2.35f, 1.72f, 0xF7FAFF);
        for (int k = -1; k <= 1; k += 2) b.ball(k * 0.75f, 5, 1.05f, 0.95f, 0.95f, 0.85f, 0xF7FAFF);
        beads(b, t, 0.75f, 5.05f, 1.86f, 0.34f, 10);
        b.push().move(0, 4.4f, 1.7f).turnX(96).cone(0, 0, 0, 0.62f, 1.4f, 0, 0xFF9A2E).pop();
        for (int k = -1; k <= 1; k += 2) {
            b.ball(k * 1.05f, 0.25f, 1, 0.8f, 0.32f, 1.25f, 0xFF9A2E);
            b.push().move(k * 2, 4.2f, 0).turnZ(k * (14 + 22 * Math.max(0, wave(t + k * 0.1f, 0.8f))));
            b.ball(k * 0.2f, -1.3f, 0, 0.38f, 1.75f, 0.95f, 0x1B1E28);
            b.pop();
        }
        b.skin(FUR).hoop(16, 3.75f, 1.95f, 0.48f, 0xD62839);
        b.push().move(1.2f, 3.5f, 1.9f).turnZ(6 * wave(t, 0.6f));
        b.pipe(6, new float[]{0, 0, 0, 0.42f, 0.1f, -1, 0.15f, 0.5f, 0.15f, -2.2f, 0.1f, 0.55f}, 0xB81E30);
        b.pop().skin(GRAIN).pop();
    }

    static void axolotl(Brush b, float t, Motion m) {
        int c = 0xFFB3D0, d = 0xF27BAA, k = 0xE0518C;
        b.push().move(0, 2, 0).turnX(4 * wave(t, 0.5f)).turnY(6 * wave(t, 0.35f)).skin(GRAIN);
        b.cube(0, 1, -1.4f, 3.2f, 2.3f, 4.6f, c);
        b.cube(0, 0.6f, -1.3f, 2.4f, 1.7f, 4.7f, 0xFFD9E7);
        b.cube(0, 1.5f, 2.2f, 5, 3.1f, 3.2f, c);
        b.cube(0, 0.5f, 2.3f, 4.3f, 1.2f, 3.2f, 0xFFD9E7);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 1.6f, 1.9f, 3.84f, 0.7f, 0.8f, 0.1f, 0x1A1420);
            b.cube(s * 1.75f, 1.1f, 3.84f, 0.7f, 0.35f, 0.08f, d);
            b.bright(true).cube(s * 1.6f + 0.15f, 2.1f, 3.9f, 0.26f, 0.26f, 0.05f, 0xFFFFFF).bright(false);
            for (int i = 0; i < 3; i++) {
                b.push().move(s * 2.4f, 1.4f + i * 0.8f, 1.6f).turnZ(s * (i * 24 - 12 + 10 * wave(t - i * 0.12f, 0.8f))).turnY(-s * -18);
                b.cube(s * 1.2f, 0, 0, 2.4f, 0.5f, 0.5f, k);
                for (int j = 0; j < 3; j++) b.cube(s * (0.8f + j * 0.7f), 0.45f, 0, 0.35f, 0.6f, 0.3f, d);
                b.pop();
            }
            b.push().move(s * 1.5f, 0.2f, -0.2f).turnY(s * (20 + 20 * wave(t, 0.9f))).turnZ(-s * 24);
            b.cube(s * 0.8f, 0, 0, 1.8f, 0.6f, 0.8f, d);
            b.pop();
            b.push().move(s * 1.4f, 0.2f, -2.8f).turnY(s * (-10 + 20 * wave(t + 0.5f, 0.9f))).turnZ(-s * 24);
            b.cube(s * 0.8f, 0, 0, 1.8f, 0.6f, 0.8f, d);
            b.pop();
        }
        b.cube(0, 1.05f, 3.84f, 1, 0.22f, 0.08f, k);
        b.push().move(0, 1, -3.6f);
        for (int i = 0; i < 4; i++) {
            b.turnY(15 * wave(t - i * 0.14f, 0.9f));
            b.cube(0, 0.2f, -0.8f, 0.5f, 2.9f - i * 0.5f, 1.7f, i % 2 == 0 ? d : c);
            b.move(0, 0, -1.5f);
        }
        b.pop().pop();
        b.bright(true);
        for (int i = 0; i < 6; i++) {
            float p = fract(t * 0.4f + i / 6f), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move((rnd(i) - 0.5f) * 7 + wave(t + i, 0.6f) * 0.6f, 2 + p * 8, (rnd(i + 8) - 0.5f) * 5).turnY(t * 60);
            b.pic(BUBBLE, 0.8f + rnd(i + 3), 0.8f + rnd(i + 3), 0xFFFFFF);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    static void jelly(Brush b, float t, Motion m) {
        float p = wave(t, 0.55f), w = 1 + 0.09f * p;
        int c = mix(0x7A5CFF, 0xFF6FD8, 0.5f + 0.5f * wave(t, 0.11f)), l = mix(c, 0xFFFFFF, 0.5f);
        b.push().move(0, 0.6f * wave(t - 0.2f, 0.55f), 0).bright(true).skin(SMOOTH);
        b.push().move(0, 4.4f, 0).size(w, 1 / w, w);
        b.ball(0, 1.3f, 0, 1.5f, 1.3f, 1.5f, mix(c, 0xFFFFFF, 0.65f));
        b.lathe(16, true, new float[]{2.5f, 0.2f, 3.3f, 0, 3.25f, 1.3f, 2.8f, 2.7f, 1.8f, 3.7f, 0, 4.2f}, alpha(l, 0.8f), alpha(c, 0.62f), alpha(c, 0.62f), alpha(mix(c, 0xFFFFFF, 0.2f), 0.66f), alpha(l, 0.72f));
        for (int i = 0; i < 10; i++) b.ball(sin(i * 36) * 3.1f, 0, cos(i * 36) * 3.1f, 0.5f, alpha(l, 0.85f));
        b.pop();
        for (int i = 0; i < 8; i++) {
            boolean arm = i % 2 == 0;
            float a = i * 45, r = arm ? 1.2f : 2.3f;
            float[] way = new float[24];
            for (int k = 0; k < 6; k++) {
                float s = k * (0.3f + 0.25f * wave(t - k * 0.13f + i * 0.21f, 0.55f));
                way[k * 4] = sin(a) * (r + s * 0.6f) + 0.35f * k * wave(t - k * 0.12f + i * 0.4f, 0.45f);
                way[k * 4 + 1] = 4.4f - k * (arm ? 1.15f : 0.9f);
                way[k * 4 + 2] = cos(a) * (r + s * 0.6f) + 0.35f * k * wave(t - k * 0.12f + i * 0.7f, 0.4f);
                way[k * 4 + 3] = k == 5 ? 0 : arm ? 0.42f - k * 0.06f : 0.22f;
            }
            b.pipe(6, way, alpha(c, 0.85f), alpha(mix(c, 0xFFFFFF, 0.2f), 0.78f), alpha(mix(c, 0xFFFFFF, 0.35f), 0.68f), alpha(l, 0.55f), alpha(l, 0.4f));
        }
        for (int s = -1; s <= 1; s += 2) b.ball(s, 5.5f, 3.05f, 0.34f, 0.45f, 0.16f, 0x1A1030);
        b.glow(0, 5, 0, 17, c, 0.75f);
        b.bright(false).skin(GRAIN).pop();
    }

    static void duck(Brush b, float t, Motion m) {
        // a rubber duck, round and shiny
        float s = wave(t, 0.7f);
        int y = 0xFFD93A, l = 0xFFE46A;
        b.push().turnZ(5 * s).move(0, 0.3f * s, 0).skin(SMOOTH);
        b.lathe(16, true, new float[]{0, 0, 1.9f, 0.1f, 2.7f, 1.1f, 2.65f, 2.2f, 1.8f, 3.1f, 0, 3.4f}, 0xE8B71E, 0xF2C62A, y, y, l);
        b.ball(0, 1.8f, -1.2f, 2.3f, 1.6f, 2.5f, y);
        b.pipe(10, new float[]{0, 2.2f, -2.6f, 1.2f, 0, 3.1f, -3.7f, 0.8f, 0, 4.1f, -4.1f, 0}, y, l);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 2.4f, 2.1f, -0.2f).turnZ(k * (8 + 9 * Math.max(0, wave(t, 1.4f)))).turnX(-8);
            b.ball(k * 0.1f, 0, -0.5f, 0.5f, 1, 1.9f, 0xF2BE22);
            b.pop();
        }
        b.push().move(0, 2.9f, 1).turnY(12 * wave(t, 0.17f));
        b.ball(0, 2, 0, 2.05f, 2, 2, 0xF6CB2E, y, y, 0xFFE04A, 0xFFE76E, 0xFFEE96);
        b.pipe(8, new float[]{0, 3.8f, -0.3f, 0.5f, 0, 4.5f, -0.7f, 0.3f, 0, 4.7f, -1.3f, 0}, y);
        b.ball(0, 1.55f, 2.2f, 1.15f, 0.34f, 1.1f, 0xFF8A1E);
        b.ball(0, 1.05f, 2, 0.9f, 0.24f, 0.8f, 0xE46E10);
        // sunglasses
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 0.92f, 2.5f, 1.8f).turnY(k * 16).turnX(90);
            b.can(0, -0.1f, 0, 0.86f, 0.32f, 0x0E0F14);
            b.pop();
            b.rod(k * 1.65f, 2.75f, 1.45f, k * 1.95f, 2.8f, -0.3f, 0.12f, 0x0E0F14);
        }
        b.cube(0, 2.8f, 2, 0.8f, 0.25f, 0.2f, 0x0E0F14);
        float p = fract(t * 0.22f) * 3;
        b.bright(true);
        if (p < 1) for (int k = -1; k <= 1; k += 2) b.cube(k * 0.95f - 0.5f + p, 2.5f, 2.12f, 0.22f, 0.9f, 0.04f, alpha(0xFFFFFF, hill(p)));
        b.bright(false).pop().pop();
        // rings on the water
        for (int i = 0; i < 2; i++) {
            float q = fract(t * 0.5f + i * 0.5f);
            b.bright(true).disc(20, 0.2f, 3 + q * 3, 0x0180D8FF, 3.7f + q * 3, alpha(0x9BE4FF, 0.6f * (1 - q)));
        }
        b.bright(false).skin(GRAIN);
    }

    static void cat(Brush b, float t, Motion m) {
        int c = 0x2F2B3A, l = 0x413B50;
        b.skin(FUR);
        Hats.cloud(b, t, 0, -1.6f, 0, 0.62f, 0xFFFFFF, 0xC9D8EE);
        b.push().move(0, -0.2f, -0.2f);
        b.on(0, 0, -0.6f, 3.7f, 2.7f + 0.12f * wave(t, 0.35f), 5, c);
        b.on(-1, 0, 2, 1.1f, 0.9f, 1.5f, l);
        b.on(1, 0, 2, 1.1f, 0.9f, 1.5f, l);
        b.push().move(0, 1.9f, 1.6f).turnY(14 * wave(t, 0.13f)).turnZ(5 * wave(t, 0.19f));
        b.on(0, 0, 0, 3.7f, 3, 2.9f, c);
        for (int s = -1; s <= 1; s += 2) {
            b.taper(s * 1.2f, 2.9f, 0, 1.3f, 0.9f, 1.4f, 0.2f, 0.3f, c);
            b.taper(s * 1.2f, 2.95f, 0.42f, 0.7f, 0.2f, 0.9f, 0.1f, 0.1f, 0xFF9CC0);
            boolean shut = fract(t * 0.2f) > 0.9f;
            b.bright(!shut).cube(s * 0.95f, 1.6f, 1.48f, 0.9f, shut ? 0.2f : 0.9f, 0.1f, shut ? 0x17141E : 0xB8F24A);
            if (!shut) b.bright(false).cube(s * 0.95f, 1.6f, 1.55f, 0.28f, 0.8f, 0.06f, 0x0E0C12);
            b.bright(false);
            b.bar(s * 0.7f, 0.9f, 1.5f, s * 2.4f, 1.1f + 0.2f * s, 1.8f, 0.09f, 0xDDDDEA);
        }
        b.cube(0, 1, 1.5f, 0.5f, 0.35f, 0.12f, 0xFF9CC0);
        b.pop();
        b.push().move(0, 1.4f, -3);
        for (int i = 0; i < 5; i++) {
            b.turnX(18).turnZ(14 * wave(t - i * 0.12f, 0.45f));
            b.on(0, 0, 0, 0.9f, 1.4f, 0.9f, i == 4 ? 0xF4F8FF : c);
            b.move(0, 1.25f, 0);
        }
        b.pop().pop().skin(GRAIN);
    }

    static void crystal(Brush b, float t, Motion m) {
        b.push().move(0, 4.4f + 0.7f * wave(t, 0.45f), 0).skin(GEM);
        b.push().turnY(t * 80).turnX(54).turnZ(45);
        b.bright(true);
        b.cube(0, 0, 0, 2.3f, 0xFF8AE6);
        b.cube(0, 0, 0, 1.6f, 1.6f, 2.5f, 0xFFFFFF);
        b.bright(false).pop();
        b.push().turnY(-t * 55).turnX(54).turnZ(45);
        b.cube(0, 0, 0, 4, 0x58E6C8FF);
        frame(b, 4, 0.4f, 0xE8DDF6);
        b.pop();
        b.push().turnY(t * 38).turnX(54).turnZ(45);
        b.cube(0, 0, 0, 5.6f, 0x30E6C8FF);
        frame(b, 5.6f, 0.4f, 0xC9B8E2);
        b.pop();
        b.glow(0, 0, 0, 16, 0xE05CFF, 0.8f);
        b.pop().skin(GRAIN);
    }

    /** The twelve edges of a cube. */
    private static void frame(Brush b, float s, float w, int color) {
        float h = s / 2;
        for (int i = -1; i <= 1; i += 2) for (int k = -1; k <= 1; k += 2) {
            b.cube(0, i * h, k * h, s + w, w, w, color);
            b.cube(i * h, 0, k * h, w, s + w, w, color);
            b.cube(i * h, k * h, 0, w, w, s + w, color);
        }
    }

    static void snowman(Brush b, float t, Motion m) {
        b.push().size(0.86f).turnZ(4 * wave(t, 0.4f)).skin(GRAIN);
        b.ball(0, 2.1f, 0, 2.7f, 2.3f, 2.7f, 0xFBFDFF);
        b.ball(0, 5, 0, 2.05f, 1.9f, 2.05f, 0xF8FBFF);
        b.push().move(0, 6.4f, 0).turnY(16 * wave(t, 0.16f));
        b.ball(0, 1.2f, 0, 1.65f, 1.55f, 1.65f, 0xFFFFFF);
        beads(b, t, 0.62f, 1.6f, 1.42f, 0.24f, 12);
        b.push().move(0, 1.1f, 1.45f).turnX(94).cone(0, 0, 0, 0.36f, 1.9f, 0, 0xFF8A2A).pop();
        for (int i = -2; i <= 2; i++) b.ball(i * 0.32f, 0.5f + i * i * 0.06f, 1.42f - i * i * 0.05f, 0.14f, 0x22222A);
        b.skin(FUR).push().move(0, 2.3f, 0).turnZ(-7);
        b.lathe(16, false, new float[]{0, 0, 2.2f, 0, 2.25f, 0.35f, 1.4f, 0.35f, 1.5f, 2.6f, 0, 2.6f}, 0x22222C, 0x22222C, 0x2B2B37, 0x2B2B37, 0x32323F);
        b.lathe(16, false, new float[]{1.42f, 0.4f, 1.55f, 0.4f, 1.56f, 1, 1.42f, 1}, m.color);
        b.pop().pop();
        b.hoop(16, 6.25f, 1.45f, 0.5f, m.color);
        b.pipe(6, new float[]{0.9f, 6.1f, 1.5f, 0.4f, 1.1f, 5, 2, 0.45f, 1.15f, 3.8f, 2.35f, 0.5f}, m.color);
        b.skin(WOOD);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.8f, 5.2f, 0).turnZ(s * (26 + 9 * wave(t + (s > 0 ? 0.3f : 0), 0.7f)));
            b.rod(0, 0, 0, s * 2.9f, 0, 0, 0.16f, 0x6B4A2C);
            b.rod(s * 2, 0, 0, s * 2.7f, 0.8f, 0, 0.12f, 0x6B4A2C);
            b.pop();
        }
        b.skin(SMOOTH);
        for (int i = 0; i < 2; i++) b.ball(0, 4.6f + i * 0.9f, 2.02f, 0.24f, 0x22222A);
        b.skin(GRAIN).pop();
        Hats.snow(b, t, 9, 4.6f, 11, 12, 0xFFFFFF, 61);
    }

    static void capybara(Brush b, float t, Motion m) {
        int c = 0x9A6B42, d = 0x7C5232;
        b.skin(WOOD);
        // it sits in a wooden tub with warm water
        b.lathe(20, false, new float[]{0, -0.8f, 3.5f, -0.8f, 4, 2.4f, 3.5f, 2.4f, 3.1f, -0.3f, 0, -0.3f}, 0x8E5C30, 0xB98048, 0xCB9258, 0x9A6838, 0x7E522A);
        b.skin(METAL).hoop(20, 0, 3.6f, 0.2f, 0x5E6675).hoop(20, 1.6f, 3.86f, 0.2f, 0x5E6675);
        b.skin(SMOOTH).lathe(20, false, new float[]{3.45f, 1.75f, 0, 1.75f}, 0xC04FC3E8);
        float y = 0.15f * wave(t, 0.3f);
        b.push().move(0, 0.6f + y, 0).skin(FUR);
        b.on(0, 0, -0.9f, 3.7f, 3, 3.9f, c);
        b.on(0, 1.2f, 1.5f, 2.9f, 3.3f, 3, c);
        b.on(0, 1.3f, 2.8f, 2.6f, 2.2f, 0.9f, d);
        b.skin(GRAIN);
        b.cube(-0.6f, 3, 3.3f, 0.45f, 0.35f, 0.1f, 0x2A1A10);
        b.cube(0.6f, 3, 3.3f, 0.45f, 0.35f, 0.1f, 0x2A1A10);
        boolean open = fract(t * 0.11f) < 0.3f;
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 1.47f, 3.6f, 1.9f, 0.1f, open ? 0.6f : 0.2f, 0.8f, 0x1A100A);
            b.cube(s * 1.2f, 4.7f, 0.5f, 0.7f, 0.8f, 0.6f, d);
        }
        // the orange
        b.push().move(0, 4.5f, 1.6f).turnZ(4 * wave(t, 0.3f));
        b.ball(0, 0.9f, 0, 1.05f, 0.95f, 1.05f, 0xFF9A24);
        b.can(0, 1.75f, 0, 0.12f, 0.4f, 0x5A7A2A);
        b.ball(0.55f, 2, 0, 0.55f, 0.1f, 0.3f, 0x5CBF4C);
        b.pop().pop();
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.3f + i * 0.2f);
            b.cube((rnd(i) - 0.5f) * 5 + wave(t + i, 0.3f) * 0.7f, 2.4f + p * 6, (rnd(i + 6) - 0.5f) * 5, 0.6f + p * 1.1f, alpha(0xFFFFFF, 0.3f * hill(p)));
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- new in 3.2 ----------

    /** A small whale that swims through the air and blows water. */
    static void whale(Brush b, float t, Motion m) {
        int blue = 0x4C93DB, dark = 0x3B7AC2, belly = 0xEAF6FF;
        float s = wave(t, 0.45f);
        b.push().move(0, 0.4f * s, 0).turnX(-5 * wave(t - 0.2f, 0.45f)).skin(SMOOTH);
        b.ball(0, 3.4f, 0.4f, 3.3f, 2.9f, 4, 0xDDEEFB, belly, 0x9CC8F0, blue, blue, dark);
        b.pipe(12, new float[]{0, 3.3f, -2.2f, 2.3f, 0, 3.8f + 0.3f * s, -4.4f, 1.3f, 0, 4.8f + 0.8f * s, -6, 0.6f, 0, 5.3f + s, -6.6f, 0.4f}, blue, blue, dark);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(0, 5.2f + s, -6.5f).turnY(k * 38).turnX(-16 - 14 * s);
            b.ball(k * 1.1f, 0, -0.7f, 1.5f, 0.24f, 0.95f, dark);
            b.pop();
            b.push().move(k * 2.9f, 2.4f, 1).turnZ(-k * (26 + 20 * wave(t - 0.15f, 0.45f))).turnY(k * 24);
            b.ball(k * 1.2f, 0, -0.3f, 1.6f, 0.24f, 0.8f, dark);
            b.pop();
            b.push().move(k * 2.35f, 3.1f, 3.1f).turnY(k * 48);
            b.ball(0, 0, 0, 0.42f, fract(t * 0.21f) > 0.96f ? 0.1f : 0.55f, 0.18f, 0x10131C);
            b.bright(true).cube(0.12f, 0.2f, 0.17f, 0.24f, 0.24f, 0.06f, 0xFFFFFF).bright(false);
            b.ball(-0.1f, -0.75f, 0.05f, 0.42f, 0.24f, 0.15f, 0xFF9DB5);
            b.pop();
        }
        // the fountain
        b.bright(true);
        for (int i = 0; i < 16; i++) {
            float p = fract(t * 0.95f + i / 16f), a = i * 137.5f, r = 2.6f * p * rnd(i, 0.5f, 1), y = 6.2f + 7 * p - 7.4f * p * p;
            b.ball(sin(a) * r, y, 0.6f + cos(a) * r, 0.36f * (1.1f - p * 0.5f), alpha(i % 3 == 0 ? 0xFFFFFF : 0x9BDCFF, 0.9f * (1 - p * p)));
        }
        b.bright(false).skin(GRAIN).pop();
    }

    static void turtle(Brush b, float t, Motion m) {
        int skin = 0x7CC46A, dark = 0x5EA552, shell = 0x9A6B3A, plate = 0x7A5028;
        float s = wave(t, 0.5f);
        b.push().move(0, 1.4f + 0.4f * s, 0).turnX(-4 * wave(t - 0.25f, 0.5f)).turnZ(4 * wave(t, 0.27f)).skin(SMOOTH);
        b.lathe(16, true, new float[]{0, 0.7f, 2.8f, 0.9f, 3.7f, 1.6f, 3.5f, 2.6f, 2.7f, 3.7f, 1.4f, 4.4f, 0, 4.6f}, 0xF0E0A8, 0xE6D08C, 0xB98A4E, shell, shell, 0xAC7B46);
        b.skin(WOOD).hoop(16, 1.7f, 3.55f, 0.34f, 0xD9B070);
        // plates on the shell
        b.skin(GRAIN);
        for (int i = 0; i < 7; i++) {
            float h = i == 6 ? 90 : 40, a = i * 60;
            b.push().turnY(a).move(0, 1.5f + sin(h) * 3, cos(h) * 3.35f).turnX(-h);
            b.push().turnX(90).lathe(6, false, new float[]{1.15f, -0.2f, 0.95f, 0.2f, 0, 0.2f}, plate, 0x8C5F32).pop();
            b.pop();
        }
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 2.8f, 1.5f, 1.9f).turnZ(k * -26 * s).turnY(-k * 28);
            b.ball(k * 1.7f, 0, 0, 2.1f, 0.26f, 0.9f, skin);
            b.pop();
            b.push().move(k * 2.3f, 1.4f, -2.4f).turnZ(k * 18 * wave(t - 0.3f, 0.5f)).turnY(k * 38);
            b.ball(k * 1, 0, 0, 1.3f, 0.22f, 0.65f, dark);
            b.pop();
        }
        b.push().move(0, 1.5f, -3.4f).turnX(-105).cone(0, 0, 0, 0.45f, 1.3f, 0, dark).pop();
        b.push().move(0, 2, 3.2f).turnY(12 * wave(t, 0.19f)).turnX(-6);
        b.pipe(10, new float[]{0, -0.2f, -0.6f, 0.85f, 0, 0.3f, 0.9f, 0.85f}, skin);
        b.ball(0, 0.7f, 1.6f, 1.4f, 1.25f, 1.5f, skin);
        beads(b, t, 0.82f, 1.05f, 2.72f, 0.32f, 14);
        b.pipe(6, new float[]{-0.5f, 0.3f, 2.92f, 0.08f, 0, 0.12f, 3.05f, 0.09f, 0.5f, 0.3f, 2.92f, 0.08f}, 0x3C6B34);
        b.pop().skin(GRAIN).pop();
    }

    static void octopus(Brush b, float t, Motion m) {
        int c = 0xB46BE8, l = 0xCF97F5, d = 0x8E47C4;
        b.push().move(0, 0.5f * wave(t, 0.4f), 0).turnZ(4 * wave(t, 0.23f)).skin(SMOOTH);
        for (int i = 0; i < 8; i++) {
            float a = i * 45 + 22;
            float[] way = new float[24];
            for (int k = 0; k < 6; k++) {
                float curl = 0.5f + 0.5f * wave(t - k * 0.1f + i * 0.19f, 0.5f), r = 1.4f + k * 0.75f - 0.05f * k * k * curl;
                way[k * 4] = sin(a + 10 * curl * k * 0.4f) * r;
                way[k * 4 + 1] = 3 - k * 0.75f + (k > 2 ? (k - 2) * (k - 2) * 0.22f * curl : 0);
                way[k * 4 + 2] = cos(a + 10 * curl * k * 0.4f) * r;
                way[k * 4 + 3] = k == 5 ? 0 : 0.78f - k * 0.13f;
            }
            b.pipe(8, way, c, c, l, l, 0xE7C4FF);
        }
        b.ball(0, 5.2f, -0.1f, 2.75f, 2.9f, 2.65f, d, c, c, c, l, l);
        beads(b, t, 1.05f, 4.9f, 2.3f, 0.55f, 16);
        b.ball(0, 3.75f, 2.28f, 0.34f, 0.3f + 0.12f * wave(t, 0.6f), 0.14f, 0x4A1E6E);
        for (int k = -1; k <= 1; k += 2) b.ball(k * 1.75f, 4.1f, 1.95f, 0.42f, 0.25f, 0.16f, 0xFF9AD0);
        for (int i = 0; i < 4; i++) b.push().turnY(150 + i * 25).move(0, 6 + (i % 2) * 0.7f, 2.4f).turnX(-22).ball(0, 0, 0, 0.42f + 0.1f * (i % 2), 0.42f, 0.12f, l).pop();
        // a small top hat
        b.skin(FUR).push().move(0.9f, 7.7f, 0.2f).turnZ(-15 + 3 * wave(t, 0.4f));
        b.lathe(14, false, new float[]{0, 0, 1.75f, 0, 1.8f, 0.28f, 1.1f, 0.28f, 1.2f, 2.1f, 0, 2.1f}, 0x20202A, 0x20202A, 0x2A2A36, 0x2A2A36, 0x343442);
        b.lathe(14, false, new float[]{1.1f, 0.3f, 1.22f, 0.3f, 1.23f, 0.8f, 1.1f, 0.8f}, m.color);
        b.pop().skin(GRAIN).pop();
    }

    /** A little robot with a face on its screen. */
    static void robot(Brush b, float t, Motion m) {
        int white = 0xEEF1F7, grey = 0x8B93A5, dark = 0x12151E, c = m.color, l = mix(c, 0xFFFFFF, 0.35f);
        float look = 12 * wave(t, 0.13f);
        b.push().move(0, 0.6f + 0.35f * wave(t, 0.5f), 0).skin(METAL);
        // the body floats on rings of light
        b.lathe(16, true, new float[]{0, 0.6f, 1, 0.7f, 1.8f, 1.7f, 1.9f, 2.7f, 1.3f, 3.4f, 0, 3.6f}, grey, white, white, white, grey);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.8f + i / 3f);
            b.hoop(12, 0.3f - p * 2.2f, 0.9f + p * 0.9f, 0.1f, alpha(l, 0.9f * (1 - p)));
        }
        b.ball(0, 2.4f, 1.8f, 0.42f, 0.42f, 0.2f, mix(c, 0xFFFFFF, 0.5f + 0.5f * wave(t, 0.8f)));
        b.bright(false).skin(METAL);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.9f, 2.9f, 0).turnZ(k * (18 + 20 * Math.max(0, wave(t + k * 0.15f, 0.6f))));
            b.ball(k * 0.2f, 0, 0, 0.5f, grey);
            b.pipe(8, new float[]{k * 0.3f, -0.2f, 0, 0.32f, k * 0.6f, -1, 0.1f, 0.42f, k * 0.6f, -1.7f, 0.4f, 0.4f}, white);
            b.pop();
        }
        b.push().move(0, 3.9f, 0).turnY(look).turnZ(4 * wave(t, 0.21f));
        b.can(0, -0.5f, 0, 0.6f, 0.7f, grey);
        b.lathe(24, 0, 24, true, new float[]{0, 0, 2.2f, 0.1f, 2.6f, 0.7f, 2.65f, 2.1f, 2.6f, 3.4f, 2.1f, 4, 0, 4.1f}, new float[]{3, 3.4f, 4, 4, 4, 3.4f, 3}, white, white, white, white, white, white);
        b.skin(SMOOTH);
        b.cube(0, 2.05f, 2.6f, 4, 2.4f, 0.3f, dark);
        // the face: looks, blinks, is happy
        float mood = fract(t * 0.13f);
        boolean blink = fract(t * 0.31f) > 0.95f, happy = mood > 0.55f && mood < 0.8f;
        b.bright(true);
        for (int k = -1; k <= 1; k += 2) {
            if (happy) {
                b.push().move(k * 0.95f, 2.2f, 2.78f);
                b.pipe(6, new float[]{-0.5f, -0.15f, 0, 0.13f, 0, 0.35f, 0, 0.15f, 0.5f, -0.15f, 0, 0.13f}, l);
                b.pop();
            } else b.cube(k * 0.95f + look * 0.02f, 2.25f, 2.77f, 0.7f, blink ? 0.14f : 0.95f, 0.06f, l);
        }
        b.cube(0, 1.35f, 2.77f, happy ? 1.1f : 0.7f, 0.2f, 0.06f, l);
        b.bright(false).skin(METAL);
        for (int k = -1; k <= 1; k += 2) b.push().move(k * 2.6f, 2, 0).turnZ(-k * 90).can(0, -0.1f, 0, 0.8f, 0.6f, grey).can(0, 0.4f, 0, 0.45f, 0.3f, c).pop();
        b.pipe(6, new float[]{0, 4, 0, 0.12f, 0, 5.2f, -0.1f, 0.1f}, grey);
        boolean on = fract(t * 1.1f) < 0.5f;
        b.bright(true).skin(SMOOTH).ball(0, 5.5f, -0.1f, 0.42f, on ? l : mix(c, 0, 0.6f));
        if (on) b.glow(0, 5.5f, -0.1f, 4, c, 1);
        b.bright(false).pop();
        b.glow(0, -0.2f, 0, 7, c, 0.6f);
        b.skin(GRAIN).pop();
    }

    static void panda(Brush b, float t, Motion m) {
        int white = 0xF8F6F2, black = 0x26242C;
        float chew = Math.abs(wave(t, 1.2f)) * (fract(t * 0.16f) < 0.7f ? 1 : 0);
        b.skin(WOOD).push().turnY(30);
        // it sits on a stump
        b.lathe(12, false, new float[]{0, -1.8f, 2.9f, -1.8f, 2.6f, 0, 0, 0}, 0x5E4024, 0x7A5632, 0xD2A970);
        b.hoop(12, 0.02f, 1.5f, 0.08f, 0xA97F4C).pop();
        b.skin(FUR);
        b.ball(0, 2.1f, -0.2f, 2.5f, 2.35f, 2.2f, white);
        b.hoop(16, 3.2f, 1.75f, 0.62f, black);
        for (int k = -1; k <= 1; k += 2) {
            b.pipe(8, new float[]{k * 1.3f, 0.8f, 0.6f, 0.95f, k * 1.6f, 0.75f, 2.2f, 0.85f, k * 1.65f, 0.95f, 2.9f, 0.75f}, black);
            b.push().move(k * 1.65f, 0.95f, 3.62f).skin(SMOOTH).ball(0, 0, 0, 0.36f, 0.36f, 0.1f, 0x6A5E6A).pop().skin(FUR);
        }
        // the bamboo and the arms that hold it
        b.pipe(8, new float[]{2, 3.3f, 0.4f, 0.75f, 2, 2.7f, 1.7f, 0.68f, 0.9f, 2.6f, 2.5f, 0.6f}, black);
        b.pipe(8, new float[]{-2, 3.3f, 0.4f, 0.75f, -2.2f, 2.3f, 1.5f, 0.68f, -1.5f, 1.8f, 2.3f, 0.6f}, black);
        b.skin(SMOOTH).push().move(0.8f, 2.7f, 2.9f).turnZ(24 + 4 * chew).turnX(-14);
        for (int i = 0; i < 4; i++) b.can(0, -1.4f + i * 1.15f, 0, 0.3f, 1.1f, i % 2 == 0 ? 0x7CC24A : 0x93D65E);
        for (int k = -1; k <= 1; k += 2) b.push().move(0, 2.6f, 0).turnZ(k * 50).ball(0, 0.9f, 0, 0.28f, 0.95f, 0.1f, 0x5FA83A).pop();
        b.pop();
        b.push().move(0, 4.6f, 0.3f).turnZ(5 * wave(t, 0.3f)).turnX(3 * chew);
        b.skin(FUR).ball(0, 1.2f, 0, 2.25f, 1.95f, 1.95f, white);
        for (int k = -1; k <= 1; k += 2) {
            b.ball(k * 1.65f, 2.75f, -0.1f, 0.85f, 0.85f, 0.5f, black);
            b.push().move(k * 0.92f, 1.4f, 1.72f).turnZ(k * 28).ball(0, 0, 0, 0.55f, 0.72f, 0.25f, black).pop();
            b.skin(SMOOTH).bright(true).ball(k * 0.88f, 1.5f, 1.95f, 0.2f, fract(t * 0.23f) > 0.95f ? 0.05f : 0.22f, 0.1f, 0xFFFFFF).bright(false).skin(FUR);
        }
        b.ball(0, 0.65f, 1.65f, 0.85f, 0.6f, 0.55f, 0xFFFFFF);
        b.skin(SMOOTH).ball(0, 0.95f, 2.15f, 0.32f, 0.22f, 0.18f, black);
        b.ball(0, 0.42f - 0.12f * chew, 2.1f, 0.3f, 0.06f + 0.16f * chew, 0.12f, 0x5A2A34);
        b.pop().skin(GRAIN);
    }

    static void fox(Brush b, float t, Motion m) {
        int c = 0xF08A3C, d = 0xD06E26, white = 0xFFF6EA, black = 0x2E2430;
        b.skin(FUR);
        // it sits, its big tail lies around it
        b.lathe(14, true, new float[]{0, 0, 1.9f, 0.1f, 2.1f, 1, 1.7f, 2.6f, 1.15f, 4, 0, 4.4f}, d, c, c, c, c);
        b.ball(0, 2.4f, 0.85f, 1.2f, 1.7f, 1.12f, white);
        for (int k = -1; k <= 1; k += 2) {
            b.pipe(8, new float[]{k * 0.75f, 2.4f, 0.9f, 0.55f, k * 0.75f, 1, 1.6f, 0.45f, k * 0.75f, 0.35f, 1.8f, 0.48f}, c, black);
            b.ball(k * 1.65f, 0.7f, 0.6f, 0.75f, 0.75f, 1.2f, d);
        }
        float w = wave(t, 0.42f);
        b.pipe(10, new float[]{0, 0.8f, -1.6f, 0.5f, 1.4f, 0.9f, -2.5f, 1.05f, 3, 1.4f + 0.3f * w, -2.2f, 1.35f, 4, 2.4f + 0.8f * w, -1.2f, 1.2f, 4.2f, 3.6f + 1.3f * w, -0.4f, 0.75f, 4, 4.6f + 1.6f * w, 0, 0}, c, c, c, white, white);
        b.push().move(0, 4.4f, 0.5f).turnY(16 * wave(t, 0.15f)).turnZ(7 * wave(t, 0.22f));
        b.ball(0, 1.2f, 0, 1.95f, 1.6f, 1.6f, d, c, c, c, c);
        for (int k = -1; k <= 1; k += 2) {
            float twitch = fract(t * 0.27f + (k > 0 ? 0.3f : 0)) > 0.95f ? 10 * wave(t, 7) : 0;
            b.push().move(k * 1.15f, 2.2f, -0.1f).turnZ(-k * (12 + twitch)).size(1, 1, 0.5f);
            b.lathe(8, true, new float[]{0.95f, -0.3f, 0.85f, 0.7f, 0, 2.3f}, c, black);
            b.push().move(0, 0.1f, 0.6f).size(0.62f).lathe(8, true, new float[]{0.9f, -0.3f, 0.8f, 0.7f, 0, 2}, 0xFFD9C4).pop();
            b.pop();
            b.ball(k * 1.15f, 0.65f, 1.05f, 0.85f, 0.7f, 0.65f, white);
        }
        b.push().move(0, 0.75f, 1.1f).turnX(97);
        b.lathe(10, true, new float[]{0.95f, 0, 0.6f, 1, 0.25f, 1.75f, 0, 1.9f}, c, c, black);
        b.pop();
        b.skin(SMOOTH).ball(0, 0.62f, 3, 0.3f, 0.26f, 0.22f, black);
        beads(b, t, 0.82f, 1.55f, 1.42f, 0.3f, 18);
        b.pop().skin(GRAIN);
    }

    /** A planet with a ring, a moon and a friendly face. */
    static void saturn(Brush b, float t, Motion m) {
        b.push().move(0, 4.2f + 0.4f * wave(t, 0.35f), 0).turnZ(12 + 5 * wave(t, 0.2f)).skin(GRAIN);
        b.ball(0, 0, 0, 2.75f, 0xD9975A, 0xE8B070, 0xF3C98A, 0xE0A062, 0xF6D8A4, 0xEBB97A, 0xF3C98A, 0xE0A062);
        b.push().turnX(14);
        b.skin(METAL);
        for (int i = 0; i < 2; i++) {
            float y = i == 0 ? 0.04f : -0.04f, a = 3.6f, c = 4.5f, d = 4.75f, e = 5.5f;
            b.lathe(28, false, i == 0 ? new float[]{c, y, a, y} : new float[]{a, y, c, y}, 0xF0D9A8);
            b.lathe(28, false, i == 0 ? new float[]{e, y, d, y} : new float[]{d, y, e, y}, 0xC79CE0);
        }
        b.pop();
        beads(b, t, 0.85f, 0.55f, 2.52f, 0.42f, 20);
        b.pipe(6, new float[]{-0.5f, -0.45f, 2.68f, 0.09f, -0.2f, -0.75f, 2.66f, 0.12f, 0.2f, -0.75f, 2.66f, 0.12f, 0.5f, -0.45f, 2.68f, 0.09f}, 0x6E3A1C);
        for (int k = -1; k <= 1; k += 2) b.ball(k * 1.5f, -0.2f, 2.28f, 0.4f, 0.26f, 0.14f, 0xFF8F78);
        b.pop();
        float a = t * 60;
        b.skin(GRAIN).ball(sin(a) * 6.3f, 4.6f + 1.4f * sin(a + 40), cos(a) * 6.3f, 0.75f, 0xCDD3DE);
        for (int i = 0; i < 6; i++) Hats.glint(b, sin(i * 137) * 6, 4.2f + 4 * (rnd(i + 3) - 0.5f) * 2, cos(i * 137) * 6, 2, t, i + 150, 0xDCE6FF);
        b.glow(0, 4.2f, 0, 15, 0xFFC27A, 0.35f);
    }

    /** A small fire with eyes that dances. */
    static void flame(Brush b, float t, Motion m) {
        b.bright(true).skin(SMOOTH);
        for (int layer = 0; layer < 3; layer++) {
            float k = 1 - layer * 0.27f;
            float[] way = new float[7 * 4], w = {1.5f, 2.6f, 2.75f, 2.1f, 1.3f, 0.6f, 0}, y = {0, 1, 2.6f, 4.3f, 5.9f, 7.3f, 8.8f};
            for (int i = 0; i < 7; i++) {
                float s = i * i * 0.035f;
                way[i * 4] = s * (wave(t - i * 0.09f, 1.3f) + 0.6f * wave(t - i * 0.07f, 2.7f)) - m.swayX * i * 0.25f;
                way[i * 4 + 1] = 0.4f + y[i] * k * (1 + 0.05f * wave(t, 2.1f));
                way[i * 4 + 2] = layer * 1.1f - s * 0.6f * wave(t - i * 0.1f + 0.3f, 1.1f);
                way[i * 4 + 3] = w[i] * k * (1 + 0.05f * wave(t + i * 0.2f, 2.3f));
            }
            int c0 = layer == 0 ? 0xFF5A1E : layer == 1 ? 0xFF9A2A : 0xFFD95A, c1 = layer == 0 ? 0xE8321A : layer == 1 ? 0xFF7A22 : 0xFFC23C;
            b.pipe(12, way, c0, c0, c0, mix(c0, c1, 0.5f), c1, c1);
        }
        b.bright(false);
        beads(b, t, 0.8f, 2.9f, 3.05f, 0.5f, 22);
        b.bright(true).ball(0, 1.75f, 3.35f, 0.42f, 0.24f + 0.2f * Math.max(0, wave(t, 0.7f)), 0.15f, 0x7A1A08);
        for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.8f + rnd(i)), a = i * 137 + p * 90, old = b.fade(1 - p);
            b.cube(sin(a) * (1.4f + 2 * p), 3 + p * 9, cos(a) * (1.4f + 2 * p), 0.55f * (1 - p * 0.5f), ramp(Hats.FIRE, 0.2f + p * 0.5f));
            b.unfade(old);
        }
        b.glow(0, 3, 0, 17, 0xFF7A1E, 0.8f + 0.15f * noise(t * 6, 3));
        b.bright(false).skin(GRAIN);
    }

    /** A balloon that looks like a frog. */
    static void balloon(Brush b, float t, Motion m) {
        int c = 0x4ADE80, l = 0x9CFFBE, d = 0x2FB765;
        float sway = 5 * wave(t, 0.27f);
        b.push().move(0, -3, 0).turnZ(sway).turnX(-m.swayZ * 14).skin(SMOOTH);
        b.pipe(6, new float[]{-1.2f - 0.1f * sway, -7, 0, 0.08f, 0.5f * wave(t, 0.5f), -3.5f, 0, 0.08f, 0, 1.6f, 0, 0.08f}, 0xE8F2EC);
        b.cone(0, 1.4f, 0, 0.8f, 0.9f, 0.3f, d);
        b.lathe(20, true, new float[]{0.3f, 2.1f, 1.7f, 3, 3, 4.7f, 3.35f, 6.6f, 2.8f, 8.5f, 1.6f, 9.6f, 0, 10}, d, d, c, c, c, mix(c, l, 0.4f));
        for (int k = -1; k <= 1; k += 2) {
            b.ball(k * 1.65f, 9.3f, 1, 1.15f, c);
            b.ball(k * 1.75f, 9.45f, 1.6f, 0.78f, 0xF6FFF2);
            b.ball(k * 1.75f, 9.45f, 2.2f, 0.36f, 0.48f, 0.24f, 0x12281A);
            b.ball(k * 2.1f, 6.6f, 2.5f, 0.5f, 0.32f, 0.22f, 0xFF9DB0);
        }
        b.pipe(6, new float[]{-1.6f, 6.4f, 2.96f, 0.1f, -0.8f, 5.75f, 3.18f, 0.14f, 0.8f, 5.75f, 3.18f, 0.14f, 1.6f, 6.4f, 2.96f, 0.1f}, 0x176B38);
        // light on the skin
        b.bright(true).push().move(-1.75f, 7.6f, 2.35f).turnY(-36).turnZ(24).ball(0, 0, 0, 0.35f, 0.8f, 0.12f, 0xD8FFFFFF).pop();
        b.bright(false).skin(GRAIN).pop();
    }
}
