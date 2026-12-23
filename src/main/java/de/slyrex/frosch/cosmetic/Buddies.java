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
        b.taper(0, 6.6f, 0, 4.8f, 4.8f, 1.1f, 3, 3, c);
        b.on(0, 2.2f, 0, 4.8f, 4.4f, 4.8f, c);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            float h = 1.6f + 0.7f * wave(t + x * 0.21f + z * 0.33f, 0.8f);
            if (x != 0 || z != 0) b.on(x * 1.6f, 2.2f - h, z * 1.6f, 1.5f, h, 1.5f, (x + z & 1) == 0 ? c : d);
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.4f, 4, 0.8f).turnZ(s * (28 + 16 * wave(t + s * 0.2f, 0.7f)));
            b.cube(s * 1, 0, 0, 2, 1.1f, 1.2f, c);
            b.pop();
        }
        eyes(b, t, 1.15f, 5.1f, 2.46f, 0.95f, 1.5f, 2);
        b.cube(0, 3.7f, 2.46f, 0.9f, 0.8f + 0.3f * wave(t, 0.5f), 0.1f, 0x2A2433);
        b.cube(-1.8f, 4, 2.46f, 0.8f, 0.45f, 0.08f, 0xFFB3C8);
        b.cube(1.8f, 4, 2.46f, 0.8f, 0.45f, 0.08f, 0xFFB3C8);
        b.glow(0, 4.4f, 0, 15, 0x9FD8FF, 0.45f);
        b.skin(GRAIN).pop();
    }

    static void bee(Brush b, float t, Motion m) {
        b.push().turnZ(5 * wave(t, 0.5f)).turnX(4 * wave(t, 0.7f)).skin(FUR);
        for (int i = 0; i < 5; i++) b.cube(0, 3.4f, -2.8f + i * 1.35f, i == 0 ? 2.9f : 3.9f, i == 0 ? 2.8f : 3.7f, 1.36f, i % 2 == 1 ? 0x3A2A1C : 0xFFC93A);
        b.skin(GRAIN).cube(0, 3.4f, 3.2f, 3.5f, 3.3f, 0.7f, 0xFFD65C);
        b.cube(0, 3.2f, -3.9f, 0.5f, 0.5f, 1, 0x2A1C12);
        eyes(b, t, 1.1f, 3.9f, 3.6f, 0.8f, 1.2f, 4);
        b.cube(-1.45f, 2.9f, 3.58f, 0.6f, 0.4f, 0.08f, 0xFF9A6A);
        b.cube(1.45f, 2.9f, 3.58f, 0.6f, 0.4f, 0.08f, 0xFF9A6A);
        for (int s = -1; s <= 1; s += 2) {
            b.bar(s * 0.8f, 5, 3, s * 1.3f, 6.5f, 4.2f, 0.3f, 0x2A1C12);
            b.cube(s * 1.3f, 6.6f, 4.3f, 0.55f, 0x2A1C12);
            b.push().move(s * 0.9f, 5.2f, 0).turnZ(s * (18 + 34 * wave(t, 11))).turnY(s * -14);
            b.bright(true).skin(SMOOTH).box(s > 0 ? 0 : -4.2f, 0, -1.6f, 4.2f, 0.15f, 2.9f, 0xA8E8F8FF);
            b.bright(false).skin(GRAIN).pop();
            for (int i = 0; i < 3; i++) b.on(s * 0.9f, 1, -1.2f + i * 1.4f, 0.4f, 0.8f, 0.4f, 0x2A1C12);
        }
        b.pop();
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
        b.push().move(0, 4, 0).turnY(26 * wave(t, 0.2f)).turnZ(8 * wave(t, 0.33f)).bright(true).skin(GRAIN);
        for (int i = 0; i < 5; i++) {
            b.push().turnZ(i * 72);
            b.taper(0, 0.6f, 0, 2.9f, 2.2f, 3.1f, 0.5f, 0.8f, i % 2 == 0 ? 0xFFD84A : 0xFFCB2E);
            b.pop();
        }
        b.cube(0, 0, 0, 3.6f, 3.4f, 2.4f, 0xFFE272);
        eyes(b, t, 0.85f, 0.5f, 1.26f, 0.6f, 1.1f, 8);
        b.cube(0, -0.7f, 1.24f, 0.9f, 0.35f, 0.1f, 0x7A3E12);
        b.cube(-0.55f, -0.5f, 1.24f, 0.3f, 0.35f, 0.1f, 0x7A3E12);
        b.cube(0.55f, -0.5f, 1.24f, 0.3f, 0.35f, 0.1f, 0x7A3E12);
        b.cube(-1.4f, -0.35f, 1.24f, 0.5f, 0.4f, 0.08f, 0xFF9A7A);
        b.cube(1.4f, -0.35f, 1.24f, 0.5f, 0.4f, 0.08f, 0xFF9A7A);
        b.pop();
        b.glow(0, 4, 0, 16, 0xFFC93A, 0.6f);
        for (int i = 0; i < 6; i++) {
            float a = i * 60 + t * 70;
            Hats.glint(b, sin(a) * 5.4f, 4 + 3 * sin(a * 2), cos(a) * 5.4f, 2, t * 1.6f, i + 130, 0xFFF3B0);
        }
        b.bright(false);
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
        b.on(0, -1.1f, 0, 7.4f, 1, 6.2f, 0xD9F3FF);
        b.on(0, -1.9f, 0, 5.2f, 0.9f, 4.4f, 0x9BD4F2);
        b.pop();
        float waddle = 5 * wave(t, 0.9f);
        b.push().turnZ(waddle).skin(FUR);
        b.on(0, 0.5f, 0, 4.4f, 5.9f, 3.6f, 0x232733);
        b.on(0, 0.6f, 1.75f, 3.3f, 3.3f, 0.25f, 0xF7FAFF);
        b.cube(-0.95f, 5, 1.85f, 1.4f, 1.5f, 0.2f, 0xF7FAFF);
        b.cube(0.95f, 5, 1.85f, 1.4f, 1.5f, 0.2f, 0xF7FAFF);
        b.skin(GRAIN);
        eyes(b, t, 0.85f, 5, 2, 0.6f, 0.85f, 10);
        b.push().move(0, 4.3f, 1.8f).turnX(90);
        b.taper(0, 0, 0, 1.3f, 0.9f, 1.3f, 0.3f, 0.3f, 0xFF9A2E);
        b.pop();
        for (int k = -1; k <= 1; k += 2) {
            b.on(k * 1.1f, 0, 0.9f, 1.5f, 0.55f, 2.3f, 0xFF9A2E);
            b.push().move(k * 2.2f, 4, 0).turnZ(k * (12 + 22 * Math.max(0, wave(t + k * 0.1f, 0.8f))));
            b.cube(k * 0.25f, -1.4f, 0, 0.6f, 3, 1.8f, 0x1B1E28);
            b.pop();
        }
        b.skin(FUR);
        b.on(0, 3.15f, 0, 4.9f, 0.95f, 4.1f, 0xD62839);
        b.push().move(1.5f, 3.2f, 2.1f).turnZ(6 * wave(t, 0.6f));
        b.box(-0.6f, -2, 0, 1.2f, 2.1f, 0.4f, 0xB81E30);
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
        int c = mix(0x7A5CFF, 0xFF6FD8, 0.5f + 0.5f * wave(t, 0.11f));
        b.push().move(0, 0.6f * wave(t - 0.2f, 0.55f), 0).bright(true).skin(SMOOTH);
        b.push().size(w, 1 / w, w);
        b.on(0, 4.8f, 0, 2.6f, 2, 2.6f, mix(c, 0xFFFFFF, 0.65f));
        b.taper(0, 6.4f, 0, 5.8f, 5.8f, 2, 2.6f, 2.6f, alpha(c, 0.62f));
        b.on(0, 4.4f, 0, 5.8f, 2, 5.8f, alpha(c, 0.62f));
        b.on(0, 4, 0, 6.4f, 0.6f, 6.4f, alpha(mix(c, 0xFFFFFF, 0.4f), 0.75f));
        b.pop();
        for (int i = 0; i < 9; i++) {
            float x = (i % 3 - 1) * 1.9f, z = (i / 3 - 1) * 1.9f, y = 4, l = i == 4 ? 1.5f : 1.1f;
            b.push().move(x, y, z);
            for (int k = 0; k < 5; k++) {
                b.turnX(11 * wave(t - k * 0.13f + i * 0.3f, 0.55f)).turnZ(9 * wave(t - k * 0.13f + i * 0.17f, 0.45f));
                b.box(-0.22f, -l, -0.22f, 0.44f, l, 0.44f, alpha(mix(c, 0xFFFFFF, k * 0.15f), 0.85f - k * 0.14f));
                b.move(0, -l, 0);
            }
            b.pop();
        }
        b.cube(-1, 5.1f, 2.95f, 0.6f, 0.8f, 0.08f, 0x1A1030);
        b.cube(1, 5.1f, 2.95f, 0.6f, 0.8f, 0.08f, 0x1A1030);
        b.glow(0, 5, 0, 17, c, 0.75f);
        b.bright(false).skin(GRAIN).pop();
    }

    static void duck(Brush b, float t, Motion m) {
        float s = wave(t, 0.7f);
        b.push().turnZ(5 * s).move(0, 0.3f * s, 0).skin(GRAIN);
        b.on(0, 0, -0.4f, 4.8f, 3, 5.8f, 0xFFD93A);
        b.on(0, 0.4f, 2.4f, 3.8f, 2.4f, 0.6f, 0xFFE46A);
        b.push().move(0, 2.4f, -3).turnX(-24);
        b.taper(0, 0, 0, 3, 1.4f, 1.9f, 1.4f, 0.6f, 0xFFD93A);
        b.pop();
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 2.4f, 2.1f, -0.4f).turnZ(k * (6 + 9 * Math.max(0, wave(t, 1.4f))));
            b.cube(k * 0.2f, -0.4f, 0, 0.6f, 1.7f, 3.2f, 0xF2BE22);
            b.pop();
        }
        b.push().move(0, 2.9f, 1).turnY(12 * wave(t, 0.17f));
        b.on(0, 0, 0, 3.7f, 3.5f, 3.6f, 0xFFE04A);
        b.taper(0, 3.4f, -0.4f, 1.2f, 1.2f, 0.9f, 0.4f, 0.3f, 0xFFD93A);
        b.cube(0, 1.1f, 2.4f, 2.2f, 0.6f, 1.5f, 0xFF8A1E);
        b.cube(0, 0.6f, 2.2f, 1.8f, 0.4f, 1.1f, 0xE46E10);
        // sunglasses
        b.cube(0, 2.45f, 1.85f, 3.9f, 0.4f, 0.2f, 0x0E0F14);
        b.cube(-0.95f, 2.1f, 1.9f, 1.5f, 1.1f, 0.2f, 0x0E0F14);
        b.cube(0.95f, 2.1f, 1.9f, 1.5f, 1.1f, 0.2f, 0x0E0F14);
        b.box(-1.95f, 2.25f, -0.6f, 0.15f, 0.4f, 2.5f, 0x0E0F14);
        b.box(1.8f, 2.25f, -0.6f, 0.15f, 0.4f, 2.5f, 0x0E0F14);
        float p = fract(t * 0.22f) * 3;
        b.bright(true);
        if (p < 1) for (int k = -1; k <= 1; k += 2) b.cube(k * 0.95f - 0.6f + p * 1.2f, 2.1f, 2.02f, 0.25f, 0.9f, 0.04f, alpha(0xFFFFFF, hill(p)));
        b.bright(false).pop().pop();
        // rings on the water
        for (int i = 0; i < 2; i++) {
            float q = fract(t * 0.5f + i * 0.5f);
            b.bright(true).disc(14, -0.1f, 3 + q * 3, 0x0180D8FF, 3.7f + q * 3, alpha(0x9BE4FF, 0.6f * (1 - q)));
        }
        b.bright(false);
    }

    static void cat(Brush b, float t, Motion m) {
        int c = 0x2F2B3A, l = 0x413B50;
        b.skin(FUR);
        float[][] p = {{0, -1.4f, 0, 7.6f, 1.6f, 5.4f}, {-2.6f, -0.8f, 0.6f, 3.6f, 1.6f, 4}, {2.7f, -0.9f, -0.4f, 3.8f, 1.6f, 4.2f}, {0.4f, -2.2f, 0, 5, 1.1f, 3.8f}};
        for (float[] q : p) b.cube(q[0], q[1] + 0.12f * wave(t + q[0], 0.3f), q[2], q[3], q[4], q[5], 0xF4F8FF);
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
        b.push().turnZ(4 * wave(t, 0.4f)).skin(GRAIN);
        b.on(0, 0, 0, 5, 3.6f, 5, 0xFBFDFF);
        b.on(0, 3.3f, 0, 3.9f, 3, 3.9f, 0xF4F9FF);
        b.push().move(0, 6, 0).turnY(16 * wave(t, 0.16f));
        b.on(0, 0, 0, 3.1f, 2.8f, 3.1f, 0xFFFFFF);
        eyes(b, t, 0.7f, 1.7f, 1.6f, 0.5f, 0.6f, 12);
        b.push().move(0, 1.1f, 1.5f).turnX(90);
        b.taper(0, 0, 0, 0.7f, 0.7f, 1.9f, 0.15f, 0.15f, 0xFF8A2A);
        b.pop();
        for (int i = -1; i <= 1; i++) b.cube(i * 0.5f, 0.55f + Math.abs(i) * 0.12f, 1.58f, 0.28f, 0.28f, 0.1f, 0x22222A);
        b.skin(FUR);
        b.on(0, 2.6f, 0, 4.4f, 0.4f, 4.4f, 0x22222C);
        b.on(0, 2.9f, 0, 2.9f, 2.4f, 2.9f, 0x2B2B37);
        b.on(0, 3, 0, 3.05f, 0.6f, 3.05f, m.color);
        b.pop();
        b.on(0, 5.7f, 0, 3.9f, 0.7f, 3.9f, m.color);
        b.box(0.8f, 3.9f, 1.95f, 0.9f, 2, 0.3f, m.color);
        b.skin(WOOD);
        for (int s = -1; s <= 1; s += 2) {
            float a = 9 * wave(t + (s > 0 ? 0.3f : 0), 0.7f);
            b.push().move(s * 1.8f, 4.9f, 0).turnZ(s * (26 + a));
            b.box(s > 0 ? 0 : -2.9f, -0.15f, -0.15f, 2.9f, 0.32f, 0.32f, 0x6B4A2C);
            b.push().move(s * 2.1f, 0, 0).turnZ(s * 44);
            b.box(s > 0 ? 0 : -1.1f, -0.12f, -0.12f, 1.1f, 0.26f, 0.26f, 0x6B4A2C);
            b.pop().pop();
        }
        b.skin(GRAIN);
        for (int i = 0; i < 2; i++) b.cube(0, 4.2f + i * 1.1f, 2, 0.45f, 0.45f, 0.15f, 0x22222A);
        b.pop();
        Hats.snow(b, t, 9, 4.6f, 11, 12, 0xFFFFFF, 61);
    }

    static void capybara(Brush b, float t, Motion m) {
        int c = 0x9A6B42, d = 0x7C5232;
        b.skin(WOOD);
        // it sits in a wooden tub with warm water
        b.ring(-0.6f, 3, 3.1f, 0.6f, 0xB98048);
        b.on(0, -0.9f, 0, 7, 0.5f, 7, 0x8E5C30);
        b.skin(METAL).ring(0.2f, 0.4f, 3.2f, 0.62f, 0x5E6675).ring(1.6f, 0.4f, 3.2f, 0.62f, 0x5E6675);
        b.skin(SMOOTH).on(0, 1.6f, 0, 6.2f, 0.3f, 6.2f, 0xC04FC3E8);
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
        b.on(0, 0, 0, 1.9f, 1.7f, 1.9f, 0xFF9A24);
        b.on(0, 1.7f, 0, 0.3f, 0.4f, 0.3f, 0x5A7A2A);
        b.cube(0.5f, 1.9f, 0, 0.9f, 0.15f, 0.5f, 0x5CBF4C);
        b.pop().pop();
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.3f + i * 0.2f);
            b.cube((rnd(i) - 0.5f) * 5 + wave(t + i, 0.3f) * 0.7f, 2.4f + p * 6, (rnd(i + 6) - 0.5f) * 5, 0.6f + p * 1.1f, alpha(0xFFFFFF, 0.3f * hill(p)));
        }
        b.bright(false).skin(GRAIN);
    }
}
