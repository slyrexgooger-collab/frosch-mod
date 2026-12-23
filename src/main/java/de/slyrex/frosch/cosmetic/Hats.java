package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Crowns and hats. The head is the box from -4, 0, -4 to 4, 8, 4 and looks to +z. The hats are made
 * for the hair on it, which reaches half a pixel further out: bands start inside of the hair, so
 * there is never a gap. {@link Brush#fit} makes them sit on bare heads and over helmets.
 */
final class Hats {
    static final int[] FIRE = {0xFFFBD6, 0xFFD23C, 0xFF8A1E, 0xE0340F, 0x64120A}, SOUL = {0xECFFFF, 0x86F7F2, 0x25BEDC, 0x1468B0, 0x0B2650},
            TOXIC = {0xF6FFD8, 0xB4F548, 0x4AD338, 0x178F3C, 0x0A4022};

    private Hats() {
    }

    // ---------- parts that several things use ----------

    /** Flames out of small boxes that rise, shrink and cool down. */
    static void fire(Brush b, float x, float y, float z, float size, float height, float t, int seed, int[] colors) {
        b.bright(true).skin(SMOOTH);
        height *= 0.8f + 0.35f * noise(t * 3, seed + 400);
        for (int i = 0; i < 7; i++) {
            float p = fract(t * 1.25f + i / 7f + rnd(seed)), s = size * (1 - p * 0.86f) * (p < 0.12f ? 0.6f + p * 3.4f : 1);
            float lean = (noise(t * 1.6f - p, seed) - 0.5f) * size * 2 * p, side = (noise(t * 1.6f - p, seed + 90) - 0.5f) * size * 2 * p;
            float old = b.fade(p > 0.75f ? 1 - (p - 0.75f) * 3 : 1);
            b.push().move(x + lean, y + s * 0.4f + p * height, z + side).turnY(45 * i + t * 40);
            b.cube(0, 0, 0, s, s * 1.25f, s, ramp(colors, 0.2f + p * 0.72f));
            b.pop();
            b.unfade(old);
        }
        b.cube(x, y + size * 0.35f, z, size * 0.72f, size * 1.2f, size * 0.72f, colors[0]);
        b.bright(false).skin(GRAIN);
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

    /** A crystal that stands on a point and leans outwards. */
    static void crystal(Brush b, float x, float y, float z, float w, float h, float lean, float turn, int color, int core) {
        b.push().move(x, y, z).turnY(turn).turnX(lean).turnY(45);
        b.skin(GEM);
        b.bright(true);
        b.on(0, 0, 0, w * 0.4f, h * 0.8f, w * 0.4f, core);
        b.bright(false);
        b.taper(0, -0.4f, 0, w * 0.8f, w * 0.8f, h * 0.7f, w, w, alpha(color, 0.8f));
        b.taper(0, h * 0.7f - 0.4f, 0, w, w, h * 0.42f, 0, 0, alpha(mix(color, 0xFFFFFF, 0.35f), 0.88f));
        b.skin(GRAIN).pop();
    }

    // ---------- crowns ----------

    static void gold(Brush b, float t, Motion m) {
        b.move(0, 0.55f, 0);
        int gold = 0xFFC233, light = 0xFFE58A, dark = 0xC98412;
        b.skin(FUR);
        b.dome(0, 8.3f, 0, 4.9f, 2.6f, 0x8E0F31, 0x9C1237, 0xAA163F, 0xB91A45, 0xC7204E);
        b.skin(METAL);
        b.lathe(24, false, new float[]{4.7f, 7.9f, 5.3f, 7.9f, 5.7f, 10.3f, 5.2f, 10.3f, 4.7f, 7.9f}, dark, gold, light, dark);
        b.hoop(24, 8, 5.35f, 0.44f, light);
        b.hoop(24, 10.2f, 5.55f, 0.36f, light);
        for (int i = 0; i < 8; i++) {
            boolean big = i % 2 == 0;
            b.push().turnY(i * 45);
            // the tips lean outwards, tall ones and small ones in turn
            b.push().move(0, 10.1f, 5.5f).turnX(9);
            float h = big ? 3.7f : 2.3f;
            b.taper(0, 0, 0, big ? 3 : 2.3f, 0.6f, h, 0.3f, 0.5f, big ? gold : dark);
            b.ball(0, h + 0.4f, 0, big ? 0.68f : 0.48f, light);
            b.pop();
            b.push().move(0, 9.15f, 5.5f).turnX(9);
            if (big) {
                int gem = i == 0 ? 0xFF2B55 : i == 4 ? 0x2F7BFF : 0x25D67A;
                b.skin(SMOOTH).bright(true).ball(0, 0, 0.1f, 0.78f, 0.78f, 0.55f, mix(gem, 0, 0.35f), gem, gem, mix(gem, 0xFFFFFF, 0.35f), mix(gem, 0xFFFFFF, 0.6f));
                b.bright(false).skin(METAL);
            } else b.ball(0, 0, 0.1f, 0.5f, 0xF7F3FF);
            b.pop();
            if (big) glint(b, 0.4f, 9.7f, 6.3f, 3, t, i * 5 + 1, 0xFFFFFF);
            glint(b, 0, 10.3f + h, 6.2f, 2.8f, t, i * 5 + 2, 0xFFF6C8);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** A crown with arches, a ball on top and white fur around the head. */
    static void royal(Brush b, float t, Motion m) {
        int gold = 0xFFC233, light = 0xFFE58A, dark = 0xC98412;
        b.skin(FUR).trim(7.3f, 5.35f, 1.15f, 5, 0xFFFFFF);
        b.skin(SMOOTH);
        for (int i = 0; i < 14; i++) {
            float a = i * 360 / 14f + 6, r = edge(a, 6.42f, 5);
            b.push().turnY(a).move(0, 7.2f + (i % 2) * 0.35f, r - 0.05f);
            b.taper(0, -0.45f, 0, 0.5f, 0.3f, 0.95f, 0.1f, 0.2f, 0x17151C);
            b.pop();
        }
        b.skin(METAL);
        b.lathe(24, 0, 24, false, new float[]{5, 8, 5.35f, 8, 5.7f, 10.4f, 5, 10.4f}, new float[]{5, 5, 2, 2}, dark, gold, light);
        b.hoop(24, 10.35f, 5.4f, 0.4f, light);
        b.skin(FUR).dome(0, 9.6f, 0, 5, 4.4f, 0x3C1A6E, 0x4A2186, 0x57299B, 0x6331AE, 0x6E3ABF);
        b.skin(METAL);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.pipe(8, new float[]{0, 10.3f, 5.4f, 0.62f, 0, 12.4f, 5.75f, 0.6f, 0, 14.3f, 4.7f, 0.56f, 0, 15, 2.8f, 0.52f, 0, 14.7f, 1.1f, 0.5f, 0, 14.4f, 0, 0.5f}, gold);
            for (int k = 0; k < 4; k++) b.ball(0, 11.6f + k * 1.15f - k * k * 0.08f, 6.15f - k * k * 0.36f, 0.42f, 0xFFF8F0);
            b.pop();
            // a lily between the arches
            b.push().turnY(i * 90 + 45).move(0, 10.4f, 5.5f).turnX(7);
            b.taper(0, 0, 0, 1, 0.5f, 2.6f, 0.2f, 0.4f, light);
            for (int s = -1; s <= 1; s += 2) {
                b.push().turnZ(-s * 42);
                b.taper(0, 0, 0, 0.8f, 0.45f, 1.9f, 0.3f, 0.4f, gold);
                b.ball(0, 1.9f, 0, 0.36f, light);
                b.pop();
            }
            b.pop();
            int gem = i % 2 == 0 ? 0x2FE0A0 : 0xFF3B6B;
            b.push().turnY(i * 90).move(0, 9.2f, 5.5f);
            b.skin(SMOOTH).bright(true).ball(0, 0, 0.15f, 0.8f, 0.8f, 0.5f, mix(gem, 0, 0.35f), gem, gem, mix(gem, 0xFFFFFF, 0.4f), mix(gem, 0xFFFFFF, 0.65f));
            b.bright(false).skin(METAL);
            glint(b, 0, 9.6f, 6.4f, 3, t, i * 7 + 3, 0xFFFFFF);
            b.pop();
        }
        b.ball(0, 15.3f, 0, 1.15f, gold);
        b.hoop(12, 15.3f, 1.12f, 0.2f, light);
        b.on(0, 16.3f, 0, 0.45f, 2, 0.45f, light);
        b.cube(0, 17.4f, 0, 1.5f, 0.45f, 0.45f, light);
        glint(b, 0.3f, 17.8f, 0.3f, 3.6f, t, 44, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void diamond(Brush b, float t, Motion m) {
        b.move(0, 0.55f, 0);
        b.skin(METAL);
        b.lathe(24, false, new float[]{4.7f, 7.9f, 5.3f, 7.9f, 5.5f, 9.7f, 5, 9.7f, 4.7f, 7.9f}, 0x3B4660, 0x46536F, 0xC9D6EA, 0x2C3548);
        b.hoop(24, 7.95f, 5.35f, 0.4f, 0xC9D6EA);
        b.hoop(24, 9.65f, 5.35f, 0.34f, 0xC9D6EA);
        b.bright(true).skin(SMOOTH);
        b.hoop(24, 8.8f, 5.5f, 0.2f, 0x7FF6FF);
        b.bright(false);
        for (int i = 0; i < 12; i++) {
            float a = i * 30;
            boolean big = i % 3 == 0;
            crystal(b, sin(a) * 5.1f, 9.6f, cos(a) * 5.1f, big ? 1.6f : 1.05f, big ? 5 : i % 3 == 1 ? 2.8f : 3.4f, 9, a, 0x4FE3F2, 0xE9FFFF);
        }
        // the big one floats above the head, cut like a real one
        float y = 14 + 0.5f * wave(t, 0.4f);
        b.push().move(0, y, 0).turnZ(8).turnY(t * 70);
        b.skin(GEM).bright(true);
        b.lathe(8, false, new float[]{0, -2.3f, 2.2f, 0.4f, 1.45f, 1.25f, 0, 1.25f}, 0x3FD0EE, 0x9BF6FF, 0xE6FFFF);
        b.bright(false).pop();
        b.glow(0, y, 0, 11, 0x48DDF5, 0.7f + 0.15f * wave(t, 0.8f));
        for (int i = 0; i < 6; i++) glint(b, sin(i * 60 + 15) * 5.6f, 11.4f + i % 2 * 1.8f, cos(i * 60 + 15) * 5.6f, 2.8f, t, i + 20, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void flames(Brush b, float t, Motion m, int[] colors) {
        b.move(0, 0.55f, 0);
        b.skin(METAL);
        b.lathe(24, false, new float[]{4.7f, 7.8f, 5.4f, 7.8f, 5.7f, 10, 5, 10, 4.7f, 7.8f}, 0x201D25, 0x2B2730, 0x46404E, 0x17151B);
        b.hoop(24, 7.9f, 5.45f, 0.42f, 0x46404E);
        b.hoop(24, 9.95f, 5.5f, 0.38f, 0x46404E);
        // glowing cracks
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 20; i++) {
            float p = 0.55f + 0.45f * noise(t * 2.2f, i * 10);
            b.push().turnY(i * 18).move(0, 8.9f, 5.52f).turnX(8);
            b.cube(0, (i & 1) * 0.35f, 0, 0.9f, 0.42f, 0.14f, mix(colors[4], colors[1], p));
            b.cube(0.45f, -(i & 1) * 0.3f, 0, 0.36f, 0.8f, 0.14f, mix(colors[4], colors[2], p));
            b.pop();
        }
        b.bright(false);
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f;
            fire(b, sin(a) * 5.1f, 10, cos(a) * 5.1f, i % 4 == 0 ? 1.6f : i % 2 == 0 ? 1.35f : 1, i % 4 == 0 ? 6.4f : i % 2 == 0 ? 4.6f : 2.6f, t, i * 17 + 1, colors);
        }
        b.light(true);
        b.tube(20, 9.6f, 5.2f, alpha(colors[2], 0.4f), 16, 6.2f, 0x01000000 | colors[2]);
        b.light(false).bright(true).skin(SMOOTH);
        // sparks fly up
        for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.55f + rnd(i + 50)), a = rnd(i + 70) * 360 + p * 90, r = 4.5f + p * 1.6f;
            float old = b.fade(1 - p);
            b.cube(sin(a) * r, 11 + p * 10, cos(a) * r, 0.42f, ramp(colors, 0.2f + p * 0.5f));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void ice(Brush b, float t, Motion m) {
        b.move(0, 0.55f, 0);
        b.skin(GEM);
        b.lathe(24, false, new float[]{4.7f, 7.8f, 5.35f, 7.8f, 5.6f, 9.6f, 5, 9.6f}, 0xE07FC8F5, 0xE08FD2F8, 0xE0C8EEFF);
        b.hoop(24, 7.9f, 5.4f, 0.42f, 0xDFF6FF);
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f, front = 0.6f + 0.4f * Math.abs(cos(a / 2));
            float h = (i % 4 == 0 ? 6.6f : i % 2 == 0 ? 4 : 2.4f) * front;
            crystal(b, sin(a) * 5.15f, 9.3f, cos(a) * 5.15f, i % 4 == 0 ? 1.5f : 0.95f, h, i % 2 == 0 ? 7 : 17, a, 0x9BDCFF, 0xF4FDFF);
        }
        // little icicles under the band
        b.skin(GEM);
        for (int i = 0; i < 14; i++) {
            float a = i * 360 / 14f + 12, h = 0.8f + 1.3f * rnd(i + 4);
            if (Math.abs(fract(a / 360 + 0.5f) - 0.5f) < 0.13f) h *= 0.4f;
            b.push().move(sin(a) * 5.4f, 7.7f - h, cos(a) * 5.4f);
            b.lathe(6, false, new float[]{0, 0, 0.34f, h}, 0xD0C8EEFF);
            b.pop();
        }
        snow(b, t, 10, 6.8f, 13, 14, 0xFFFFFF, 3);
        b.light(true);
        b.tube(20, 7.6f, 6, 0x3870C8FF, 13.6f, 6.9f, 0x0170C8FF);
        b.light(false).skin(GRAIN);
    }

    /** Flakes that sink around the middle. */
    static void snow(Brush b, float t, int n, float radius, float top, float fall, int color, int seed) {
        b.bright(true);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.16f, 0.27f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + 50 * wave(t, 0.1f) + p * 60, r = radius * (0.75f + 0.3f * rnd(seed + i * 11));
            float s = 0.9f + 1.1f * rnd(seed + i * 13), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, top - p * fall, cos(a) * r).turnY(a + t * 60).turnZ(t * 80 + i * 40);
            b.pic(FLAKE, s, s, color);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** A black ball with the ring of light around it that real black holes have. */
    static void hole(Brush b, float t, float x, float y, float z, float r) {
        b.push().move(x, y, z);
        b.skin(SMOOTH).bright(true);
        b.ball(0, 0, 0, r, 0x020006);
        b.push().turnX(18).turnZ(10);
        b.hoop(24, 0, r * 1.45f, r * 0.09f, 0xFFE9FF);
        b.push().turnY(-t * 200);
        b.flat(SWIRL, 0, r * 5, 0xFFFFFF);
        b.pop().pop();
        b.bright(false);
        b.glow(0, 0, 0, r * 6.6f, 0x8A3BFF, 0.8f);
        b.pop();
    }

    static void void_(Brush b, float t, Motion m) {
        float y = 13.4f + 0.4f * wave(t, 0.35f);
        // dark splinters fly around the head
        for (int i = 0; i < 9; i++) {
            float a = i * 40 + t * 42, bob = 0.6f * wave(t + i * 0.37f, 0.5f), h = 3.2f + 2.2f * rnd(i + 8);
            b.push().turnY(a).move(0, 8.9f + bob, 6.3f).turnX(-10).turnY(45);
            b.skin(GEM);
            b.taper(0, 0, 0, 1.2f, 1.2f, h, 0.95f, 0.95f, 0x2A1850);
            b.taper(0, h, 0, 0.95f, 0.95f, 1.5f, 0, 0, 0x45288A);
            b.taper(0, -1.5f, 0, 0, 0, 1.5f, 1.2f, 1.2f, 0x3A2272);
            b.bright(true).skin(SMOOTH);
            b.on(0, h * 0.12f, 0, 1.32f, h * 0.1f, 1.32f, 0xB65CFF);
            b.on(0, h * 0.62f, 0, 1.18f, h * 0.07f, 1.18f, 0xE29BFF);
            b.bright(false).pop();
        }
        hole(b, t, 0, y, 0, 1.75f);
        // dust is pulled in
        b.bright(true);
        for (int i = 0; i < 12; i++) {
            float p = fract(t * 0.5f + rnd(i + 30)), a = rnd(i + 60) * 360 + p * p * 420, r = 7.5f * (1 - p);
            float old = b.fade(Math.min(1, p * 4));
            b.cube(sin(a) * r, lerp(9 + 5 * rnd(i + 90), y, p), cos(a) * r, 0.36f, mix(0x7B3DFF, 0xFFC9FF, p));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void halo(Brush b, float t, Motion m) {
        float y = 11.4f + 0.45f * wave(t, 0.32f), p = 0.5f + 0.5f * wave(t, 0.5f);
        b.push().move(0, y, -0.4f).turnX(9).turnZ(3 * wave(t, 0.2f)).turnY(t * 20);
        b.bright(true).skin(SMOOTH);
        b.hoop(32, 0, 4.7f, 0.44f, 0xFFC93A, 0xFFD95E, 0xFFF0A8, 0xFFFFF0, 0xFFF6C4, mix(0xFFE27A, 0xFFF9D8, p));
        // a bright spot runs around
        for (int i = 0; i < 6; i++) {
            float a = t * 150 - i * 11;
            b.ball(sin(a) * 4.7f, 0, cos(a) * 4.7f, 0.56f - i * 0.05f, alpha(0xFFFFFF, 0.9f - i * 0.15f));
        }
        b.light(true);
        b.disc(24, 0, 3.2f, 0x00FFD54A | 0x01000000, 4.7f, 0x70FFD54A);
        b.disc(24, 0, 4.7f, 0x70FFD54A, 6.6f, 0x01FFD54A);
        b.tube(24, -1.3f, 4.7f, 0x01FFD54A, 0, 4.7f, 0x60FFE07A);
        b.tube(24, 0, 4.7f, 0x60FFE07A, 1.3f, 4.7f, 0x01FFD54A);
        b.light(false).bright(false).pop();
        for (int i = 0; i < 5; i++) glint(b, sin(i * 72 + 20) * 5, y + 0.5f, cos(i * 72 + 20) * 5, 3.2f, t, i + 3, 0xFFFFFF);
        // light falls down on the head
        b.light(true);
        b.tube(16, 8.3f, 5.2f, 0x01FFE9A0, y, 4.4f, 0x24FFE9A0);
        b.light(false).skin(GRAIN);
    }

    static void horns(Brush b, float t, Motion m) {
        float[] way = {2.7f, 7.6f, 1.6f, 1.4f, 3.9f, 9.3f, 1.5f, 1.32f, 4.9f, 11.2f, 1.2f, 1.16f, 5.5f, 13.3f, 0.7f, 0.97f, 5.4f, 15.5f, 0.1f, 0.75f, 4.7f, 17.5f, -0.3f, 0.5f, 3.7f, 19, -0.5f, 0};
        int[] colors = {0xB3122B, 0x8F1226, 0x6A1020, 0x480D19, 0x2C0A12, 0x18090D};
        for (int side = -1; side <= 1; side += 2) {
            b.push().size(side, 1, 1);
            b.skin(SCALES).pipe(12, way, colors);
            b.bright(true).skin(SMOOTH);
            // glowing rings around it
            for (int i = 0; i < 5; i++) {
                int o = i * 4;
                float p = 0.5f + 0.5f * wave(t - i * 0.14f, 0.7f), q = 0.35f, w = q + 0.13f;
                b.pipe(12, new float[]{lerp(way[o], way[o + 4], q), lerp(way[o + 1], way[o + 5], q), lerp(way[o + 2], way[o + 6], q), lerp(way[o + 3], way[o + 7], q) + 0.07f,
                        lerp(way[o], way[o + 4], w), lerp(way[o + 1], way[o + 5], w), lerp(way[o + 2], way[o + 6], w), lerp(way[o + 3], way[o + 7], w) + 0.07f}, mix(0x5A0A12, 0xFF6A2B, p));
            }
            b.bright(false);
            fire(b, 3.8f, 18.6f, -0.5f, 0.8f, 3, t, side * 9 + 40, FIRE);
            b.glow(3.8f, 19.6f, -0.5f, 5, 0xFF6A1A, 0.5f);
            b.pop();
        }
        b.skin(GRAIN);
    }

    // ---------- the frog and its friends ----------

    /** A frog that sits on 0, 0, 0 and looks to +z; about 9 wide. The mouth goes from 0 to 1. */
    static void frog(Brush b, float t, int seed, float mouth, int main, int dark, int light) {
        int belly = 0xDCFFE6;
        float breath = 0.12f * wave(t, 0.7f), look = 9 * wave(t, 0.09f);
        // legs
        b.skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.9f, 0, -1.4f, 2.4f, 2.9f, 4.2f, dark);
            b.on(s * 4.2f, 0, 1.4f, 2.5f, 0.7f, 2.8f, main);
            b.on(s * 2.7f, 0, 3.2f, 1.4f, 2, 1.4f, main);
            b.on(s * 2.7f, 0, 3.7f, 2, 0.5f, 1.6f, light);
        }
        b.push().size(1 + breath * 0.2f, 1, 1);
        b.on(0, 0.4f, -0.4f, 6.8f, 3.4f + breath, 6.4f, main);
        b.on(0, 0.6f, 2.7f, 5, 2.4f, 0.5f, belly);
        b.on(-1.6f, 3.78f + breath, -2, 1.5f, 0.12f, 1.4f, dark);
        b.on(1.3f, 3.78f + breath, -2.4f, 1.1f, 0.12f, 1.1f, dark);
        b.pop();
        // head: the jaw stays, the top opens
        b.push().move(0, 3 + breath, 0.2f).turnY(look);
        b.on(0, 0, 0.4f, 7.6f, 1.2f, 6.4f, belly);
        b.push().move(0, 1.2f, -2.6f).turnX(-34 * mouth);
        if (mouth > 0.02f) b.on(0, -0.1f, 3, 6.6f, 0.2f, 5.6f, 0xC2315B);
        b.on(0, 0, 3, 7.8f, 1.9f, 6.6f, main);
        b.on(0, 1.9f, 2.6f, 6.6f, 0.5f, 5, light);
        b.on(0, -0.12f, 3.05f, 7.9f, 0.3f, 6.7f, 0x17683A);
        b.cube(-0.7f, 1.3f, 6.35f, 0.35f, 0.3f, 0.1f, dark);
        b.cube(0.7f, 1.3f, 6.35f, 0.35f, 0.3f, 0.1f, dark);
        boolean blink = fract(t * 0.23f + rnd(seed)) > 0.965f;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 2.4f, 1.7f, 3.9f, 2.5f, 2.2f, 2.5f, main);
            b.on(s * 2.4f, 3.7f, 3.9f, 2, 0.45f, 2, light);
            if (blink) b.cube(s * 2.4f, 2.9f, 5.2f, 1.7f, 0.25f, 0.12f, dark);
            else {
                b.cube(s * 2.4f, 2.9f, 5.18f, 1.8f, 1.7f, 0.14f, 0xFBFFF4);
                b.cube(s * 2.25f, 2.85f, 5.28f, 1, 1.3f, 0.12f, 0x0D2017);
                b.bright(true).cube(s * 2.25f + 0.25f, 3.25f, 5.36f, 0.4f, 0.4f, 0.06f, 0xFFFFFF);
                b.bright(false);
            }
            b.cube(s * 3.2f, 0.7f, 6.33f, 0.9f, 0.45f, 0.1f, 0xFF9DB4);
        }
        b.pop();
        b.pop();
    }

    static void frog(Brush b, float t, int seed, float mouth) {
        frog(b, t, seed, mouth, 0x4ADE80, 0x1FA55A, 0x8CF7B2);
    }

    static void frogKing(Brush b, float t, Motion m) {
        // now and then it hops and turns once around
        float p = part(fract(t / 7), 0.8f, 0.93f), up = hill(p) * 4.5f, squash = p > 0 && p < 1 ? 1 + 0.18f * sin(p * 360) : 1;
        b.push().move(0, 8.45f + up, -0.2f).turnY(360 * smooth(p)).size(0.94f / (float) Math.sqrt(squash), 0.94f * squash, 0.94f / (float) Math.sqrt(squash));
        frog(b, t, 1, 0);
        b.move(0, 6.5f, 1.4f).turnZ(-8);
        crown(b, 1.5f);
        b.pop();
    }

    /** A small round golden crown that stands on 0, 0, 0. */
    static void crown(Brush b, float r) {
        b.push().size(r);
        b.skin(METAL);
        b.lathe(12, false, new float[]{0.86f, 0, 1, 0, 1.08f, 0.6f, 0.9f, 0.6f, 0.86f, 0}, 0xC98412, 0xFFC233, 0xFFE58A, 0xC98412);
        for (int i = 0; i < 6; i++) {
            b.push().turnY(i * 60).move(0, 0.55f, 1).turnX(8);
            b.taper(0, 0, 0, 0.75f, 0.16f, 0.72f, 0.08f, 0.12f, 0xFFD65C);
            b.ball(0, 0.78f, 0, 0.13f, 0xFFF0B0);
            b.pop();
        }
        b.bright(true).skin(SMOOTH).ball(0, 0.3f, 1.05f, 0.18f, 0xFF2B55);
        b.bright(false).skin(GRAIN).pop();
    }

    static void topHat(Brush b, float t, Motion m) {
        int black = 0x23232B, soft = 0x2E2E38;
        b.push().move(0, 6.8f, 0).turnZ(-4).turnX(-3);
        // brim, wall and the hole at the top with a floor above the hair
        b.curl(0.012f);
        b.lathe(24, 0, 24, false, new float[]{5.2f, 0, 8.8f, 0, 9.2f, 0.35f, 8.9f, 0.7f, 5.4f, 0.75f}, new float[]{5, 2, 2, 2, 5}, black, soft, soft, black);
        b.curl(0);
        b.lathe(24, 0, 24, true, new float[]{5.25f, 0.4f, 5.45f, 2.4f, 5.8f, 5, 6.5f, 8.4f}, new float[]{5, 3.6f, 2.4f, 2}, black, 0x25252E, 0x282832);
        b.lathe(24, false, new float[]{6.5f, 8.4f, 6.55f, 8.8f, 5.95f, 8.8f, 5.2f, 2.3f, 0, 2.3f}, soft, 0x3A3A47, 0x111116, 0x0A0A0E);
        b.skin(FUR);
        b.lathe(24, 0, 24, false, new float[]{5.4f, 0.75f, 5.6f, 0.75f, 5.72f, 2.5f, 5.4f, 2.5f}, new float[]{4.6f, 4.6f, 3.6f, 3.6f}, m.color);
        b.skin(METAL);
        b.cube(0, 1.65f, 5.7f, 2.1f, 1.7f, 0.3f, 0xFFD25A);
        b.cube(0, 1.65f, 5.8f, 1.1f, 0.8f, 0.3f, m.color);
        b.skin(GRAIN);
        // a frog lifts itself out of the hat, looks around and goes back in
        float p = fract(t / 8), up = smooth(part(p, 0.3f, 0.36f)) - smooth(part(p, 0.72f, 0.78f));
        if (up > 0.01f) {
            float look = 28 * smooth(part(p, 0.42f, 0.48f)) - 56 * smooth(part(p, 0.52f, 0.58f)) + 28 * smooth(part(p, 0.63f, 0.68f));
            b.push().move(0, 2.4f + up * 6, -0.6f).turnY(look).size(0.7f);
            frog(b, t, 3, 0.5f * hill(part(p, 0.44f, 0.5f)));
            b.pop();
        }
        b.pop();
    }

    // ---------- hats ----------

    static void santa(Brush b, float t, Motion m) {
        int red = 0xD8202F, dark = 0xB01525, white = 0xFFFFFF;
        float side = m.swayX * 3 + 0.5f * wave(t, 0.3f), back = m.swayZ * 2.5f;
        b.skin(FUR);
        b.trim(7.1f, 5.4f, 1.25f, 5, white);
        // the cloth goes up, falls over to the side and hangs down
        b.lathe(24, 0, 24, true, new float[]{5.2f, 7.4f, 5.1f, 9.2f, 4.7f, 10.8f}, new float[]{5, 3.6f, 2}, red, red);
        b.pipe(16, new float[]{0, 9.6f, 0, 4.7f, 0, 10.8f, 0, 4.72f, 0.5f, 12, 0, 4.2f, 1.9f, 13.5f, -back * 0.2f, 3.3f, 4.1f + side * 0.2f, 14, -back * 0.5f, 2.5f, 6.4f + side * 0.5f, 13.1f, -back * 0.8f, 1.85f, 8 + side * 0.8f, 11, -back, 1.35f, 8.6f + side, 8.6f, -back, 0.95f},
                red, red, mix(red, dark, 0.3f), red, mix(red, dark, 0.3f), red, mix(red, dark, 0.3f));
        b.ball(8.7f + side * 1.1f, 7.4f, -back, 1.9f, white);
        b.skin(GRAIN);
        snow(b, t, 7, 7.4f, 13.4f, 12.6f, 0xFFFFFF, 21);
    }

    static void antlers(Brush b, float t, Motion m) {
        int wood = 0x8A5A34, light = 0xC0905C;
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            b.skin(WOOD);
            b.pipe(8, new float[]{1.9f, 7.6f, 0, 0.8f, 3.6f, 10.6f, -0.6f, 0.68f, 5.9f, 12.6f, -0.8f, 0.6f, 7.2f, 15.4f, 0, 0.45f, 7, 18.4f, 1, 0}, wood, wood, wood, light);
            b.pipe(8, new float[]{3.5f, 10.4f, -0.5f, 0.5f, 3, 13.2f, 1.4f, 0.4f, 3.3f, 15.2f, 2.2f, 0}, wood, light);
            b.pipe(8, new float[]{5.8f, 12.5f, -0.8f, 0.5f, 8.7f, 12.9f, 0.8f, 0.38f, 10.2f, 14.8f, 1.6f, 0}, wood, light);
            b.pipe(6, new float[]{7.1f, 15.2f, 0, 0.38f, 5.8f, 16.2f, 0.6f, 0.3f, 5, 17.6f, 1.2f, 0}, light);
            // colored lights hang in them
            int[] c = {0xFF3B4E, 0xFFD23C, 0x43E07B, 0x4AA8FF};
            float[][] q = {{3.2f, 12, 0.4f}, {5, 11.6f, -0.2f}, {7.3f, 12.4f, 0.4f}, {6.9f, 16.4f, 0.8f}};
            b.skin(SMOOTH);
            for (int i = 0; i < 4; i++) {
                float on = 0.45f + 0.55f * Math.max(0, wave(t * 0.9f + (i + (s > 0 ? 2 : 0)) * 0.25f, 1));
                int color = c[(i + (s > 0 ? 1 : 0)) % 4];
                b.cube(q[i][0], q[i][1] - 0.35f, q[i][2], 0.4f, 0.4f, 0.4f, 0x2F6B3A);
                b.bright(true).ball(q[i][0], q[i][1] - 1.05f, q[i][2], 0.5f, 0.62f, 0.5f, mix(0x301018, color, on));
                b.bright(false);
                b.glow(q[i][0], q[i][1] - 1.05f, q[i][2], 4, color, on);
            }
            b.pop();
        }
        b.skin(SMOOTH).bright(true);
        b.ball(0, 3.1f, 5.1f, 1.05f, 0xC4142A, 0xE81C34, 0xFF2338, 0xFF3A4E, 0xFF6474);
        b.ball(-0.35f, 3.6f, 5.85f, 0.26f, 0xFFD8DD);
        b.bright(false);
        b.glow(0, 3.1f, 5.1f, 7.5f, 0xFF2338, 0.8f + 0.2f * wave(t, 0.8f));
        b.skin(GRAIN);
    }

    static void wizard(Brush b, float t, Motion m) {
        int blue = 0x3B2A9E, dark = 0x2A1C78;
        b.push().move(0, 6.8f, 0).turnX(-4);
        b.skin(FUR);
        b.curl(-0.012f);
        b.lathe(24, 0, 24, false, new float[]{5.2f, 0, 9.6f, 0, 9.9f, 0.3f, 9.6f, 0.65f, 5.4f, 0.9f}, new float[]{5, 2, 2, 2, 5}, dark, dark, blue, blue);
        b.curl(0);
        float x = m.swayX * 1.6f, z = m.swayZ * 1.4f, w = 0.3f * wave(t, 0.3f);
        b.lathe(24, 0, 24, true, new float[]{5.3f, 0.5f, 5.3f, 2, 4.6f, 4}, new float[]{5, 4, 2}, blue);
        // the tip bends to the back
        float[] way = {0, 2.9f, 0, 4.5f, 0, 4, 0, 4.58f, x * 0.1f, 6.2f, -0.2f, 3.65f, x * 0.25f + w * 0.2f, 8.3f, -0.6f - z * 0.2f, 2.75f, x * 0.5f + w * 0.5f, 10.2f, -1.5f - z * 0.5f, 1.95f,
                0.6f + x * 0.7f + w, 11.7f, -2.9f - z * 0.8f, 1.25f, 1.5f + x + w, 12.3f, -4.6f - z, 0.65f, 2.3f + x + w, 12, -6 - z, 0};
        b.pipe(16, way, blue, blue, mix(blue, dark, 0.35f), blue, mix(blue, dark, 0.35f), blue, mix(blue, dark, 0.35f));
        b.skin(METAL);
        b.lathe(24, 0, 24, false, new float[]{5.2f, 0.75f, 5.55f, 0.75f, 5.55f, 2.1f, 5.2f, 2.1f}, new float[]{5, 5, 4, 4}, 0xE0A92E, 0xE0A92E, 0xFFD973);
        b.cube(0, 1.45f, 5.7f, 2.1f, 1.8f, 0.3f, 0xFFE08A);
        b.cube(0, 1.45f, 5.8f, 1.1f, 0.9f, 0.3f, blue);
        // stars on the cloth
        b.skin(SMOOTH);
        for (int i = 0; i < 9; i++) {
            float a = i * 137, h = 2.8f + i * 0.72f, r = h < 4 ? lerp(5.3f, 4.6f, (h - 2) / 2) : lerp(4.6f, 2.75f, (h - 4) / 4.3f), on = 0.5f + 0.5f * wave(t + rnd(i), 0.4f), s = 1.7f + on * 0.5f;
            b.push().turnY(a).move(0, h, r + 0.12f).turnX(-23);
            b.bright(true).pic(STAR, s, s, mix(0xC79A2A, 0xFFF3B0, on));
            b.bright(false).pop();
        }
        // sparkles circle the hat
        for (int i = 0; i < 7; i++) {
            float a = i * 51.4f + t * 55, h = 5 + 3.4f * sin(a * 2 + i * 40);
            glint(b, sin(a) * 7.8f, h, cos(a) * 7.8f, 2.6f, t, i + 60, i % 2 == 0 ? 0xFFE9A0 : 0xB9A8FF);
        }
        b.skin(GRAIN).pop();
    }

    static void ronin(Brush b, float t, Motion m) {
        // a wide, round straw hat like the wandering swordsmen wear
        int straw = 0xDDBA70, dark = 0xB68C45, edge = 0x8E6A33;
        b.push().move(0, 6.9f, 0).turnX(3);
        b.skin(STRAW);
        b.lathe(32, true, new float[]{10.2f, 0, 8.6f, 1.15f, 6.9f, 2.25f, 5.1f, 3.3f, 3.2f, 4.25f, 1.5f, 4.9f, 0, 5.1f}, straw, dark, straw, dark, straw, edge);
        // the inside is darker and can be seen from below
        b.lathe(32, true, new float[]{0, 4.3f, 3.2f, 3.6f, 6.9f, 1.6f, 10.1f, -0.25f}, 0x7A5C2E, 0x86663A, 0x947044);
        b.skin(WOOD).hoop(32, -0.05f, 10.15f, 0.3f, edge);
        b.ball(0, 5.1f, 0, 0.9f, 0.65f, 0.9f, edge);
        // thin ribs of bamboo hold it together
        for (int i = 0; i < 12; i++) {
            b.push().turnY(i * 30);
            b.pipe(6, new float[]{0, 0.12f, 10.15f, 0.13f, 0, 2.38f, 6.9f, 0.13f, 0, 4.38f, 3.2f, 0.12f, 0, 5.1f, 1, 0.1f}, edge);
            b.pop();
        }
        b.skin(FUR);
        b.lathe(32, false, new float[]{6.75f, 2.2f, 7.12f, 2.25f, 6.45f, 2.75f, 6.2f, 2.6f}, 0x7A1420, 0x9C1B2A, 0x7A1420);
        // ribbons in front of the ears move in the wind
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 5, 0.4f, 1.2f);
            for (int i = 0; i < 6; i++) {
                b.turnX(6 + 7 * wave(t - i * 0.18f + s * 0.2f, 0.55f) - m.swayZ * 9).turnZ(3 * wave(t - i * 0.2f, 0.4f));
                b.box(-0.5f, -1.7f, -0.15f, 1, 1.75f, 0.3f, i % 2 == 0 ? 0xC4202F : 0xA91827);
                b.move(0, -1.6f, 0);
            }
            b.pop();
        }
        b.skin(GRAIN).pop();
        petals(b, t, 6, 9.4f, 12, 14, 77);
    }

    /** Cherry petals that sail down. */
    static void petals(Brush b, float t, int n, float radius, float top, float fall, int seed) {
        b.bright(true);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.12f, 0.2f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + p * 150, r = radius * (0.8f + 0.35f * rnd(seed + i * 7)) + 1.2f * sin(p * 540);
            float old = b.fade(Math.min(1, hill(p) * 3)), s = 1.3f + 0.5f * rnd(seed + i);
            b.push().move(sin(a) * r, top - p * fall, cos(a) * r).turnY(a + t * 90).turnX(60 * sin(t * 160 + i * 70)).turnZ(i * 70);
            b.pic(PETAL, s, s, rnd(seed + i * 9) > 0.5f ? 0xFFB3D1 : 0xFFD9E8);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    static void samurai(Brush b, float t, Motion m) {
        int plate = 0x23252F, edge = 0xC62A38, gold = 0xF3BE45;
        b.skin(METAL);
        b.lathe(24, 0, 24, true, new float[]{5.35f, 6.4f, 5.45f, 8, 5.3f, 9.6f, 4.3f, 11.2f, 2.5f, 12.2f, 0, 12.6f}, new float[]{5, 5, 3.4f, 2.2f, 2, 2}, plate, 0x2A2D39, plate, 0x2A2D39, 0x343847);
        // ribs with golden nails run up to the top
        for (int i = 0; i < 12; i++) {
            float a = i * 30 + 15;
            b.push().turnY(a);
            b.pipe(6, new float[]{0, 6.6f, edge(a, 5.4f, 5), 0.2f, 0, 8, edge(a, 5.5f, 5), 0.2f, 0, 9.6f, edge(a, 5.35f, 3.4f), 0.2f, 0, 11.2f, 4.4f, 0.18f, 0, 12.25f, 2.5f, 0.15f, 0, 12.6f, 0.6f, 0.12f}, 0x474C5F);
            b.ball(0, 7.5f, edge(a, 5.6f, 5), 0.24f, gold);
            b.pop();
        }
        b.can(0, 12.4f, 0, 1, 0.5f, gold);
        b.ball(0, 13, 0, 0.62f, gold);
        b.lathe(24, 0, 24, false, new float[]{5.3f, 6, 5.75f, 6, 5.75f, 6.8f, 5.4f, 6.8f}, new float[]{5, 5, 5, 5}, gold, 0xC98F24, gold);
        // the peak above the eyes
        b.lathe(24, -5, 5, false, new float[]{5.2f, 6.1f, 7.7f, 5.5f, 7.8f, 5.85f, 5.3f, 6.7f}, new float[]{5, 3, 3, 5}, 0x15161C, gold, plate);
        // plates that protect the neck, every one a little wider
        for (int i = 0; i < 4; i++) {
            float r = 5.45f + i * 0.55f, y = 5.7f - i * 1.45f;
            int from = 6 + i / 2;
            b.skin(METAL).lathe(24, from, 24 - from, false, new float[]{r - 0.1f, y - 1.1f, r + 0.6f, y - 1.2f, r + 0.15f, y + 0.4f, r - 0.35f, y + 0.4f, r - 0.1f, y - 1.1f}, new float[]{4, 4, 4, 4, 4}, plate, 0x2B2E3A, plate, 0x15161C);
            b.skin(FUR).lathe(24, from, 24 - from, false, new float[]{r - 0.15f, y - 1.25f, r + 0.7f, y - 1.3f, r + 0.58f, y - 0.8f, r - 0.1f, y - 0.85f}, new float[]{4, 4, 4, 4}, edge);
        }
        // the big golden crest like a new moon
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 0.5f);
            b.pipe(8, new float[]{0.4f, 7.7f, 11.8f, 1.1f, 2.6f, 8.7f, 11.9f, 1.05f, 4.6f, 10.6f, 11.8f, 0.92f, 5.8f, 13, 11.5f, 0.74f, 6, 15.4f, 11, 0.5f, 5.4f, 17.6f, 10.6f, 0}, gold, gold, gold, gold, 0xFFE9A8);
            b.pop();
        }
        b.push().move(0, 8.4f, 6).turnX(90);
        b.can(0, -0.3f, 0, 1.5f, 0.6f, gold);
        b.pop();
        b.bright(true).skin(SMOOTH);
        float on = 0.5f + 0.5f * wave(t, 0.5f);
        b.ball(0, 8.4f, 6.35f, 0.95f, 0.95f, 0.5f, mix(0xC01028, 0xFF5068, on));
        b.bright(false).skin(GRAIN);
        glint(b, 5.5f, 17.2f, 5.6f, 3.2f, t, 5, 0xFFFFFF);
        glint(b, -5.5f, 17.2f, 5.6f, 3.2f, t, 9, 0xFFFFFF);
    }

    static void cat(Brush b, float t, Motion m) {
        for (int s = -1; s <= 1; s += 2) {
            float twitch = fract(t * 0.21f + (s > 0 ? 0.4f : 0)) > 0.94f ? 12 * wave(t, 6) : 0;
            b.push().move(s * 2.7f, 8.2f, 0.4f).turnZ(-s * (10 + twitch)).turnY(s * 9).size(1, 1, 0.42f);
            b.skin(FUR);
            b.lathe(12, true, new float[]{2.1f, -0.2f, 2.15f, 0.9f, 1.75f, 2.5f, 1.05f, 4, 0, 5.1f}, 0x2B2734, 0x2B2734, 0x322E3C, 0x3A3546);
            b.push().move(0, 0.1f, 1.05f).size(0.7f, 0.74f, 0.7f);
            b.lathe(12, true, new float[]{2, -0.2f, 2.05f, 0.9f, 1.7f, 2.5f, 1, 4, 0, 5.1f}, 0xFF7FA8, 0xFF8FB5, 0xFFA3C3, 0xFFB8D2);
            b.pop().pop();
        }
        // band with a bell
        b.skin(FUR);
        b.pipe(8, new float[]{-4.95f, 3.4f, 0.3f, 0.5f, -5, 6.4f, 0.3f, 0.5f, -4.8f, 8.2f, 0.3f, 0.5f, -4, 8.95f, 0.3f, 0.5f, 4, 8.95f, 0.3f, 0.5f, 4.8f, 8.2f, 0.3f, 0.5f, 5, 6.4f, 0.3f, 0.5f, 4.95f, 3.4f, 0.3f, 0.5f}, 0x26232E);
        b.push().move(3.7f, 9.3f, 1.5f).turnZ(16 * wave(t, 1.1f) * (0.3f + m.speed));
        b.ball(-1.15f, 0.4f, 0, 0.95f, 0.72f, 0.5f, 0xE8364F);
        b.ball(1.15f, 0.4f, 0, 0.95f, 0.72f, 0.5f, 0xE8364F);
        b.skin(METAL).ball(0, 0.1f, 0.25f, 0.8f, 0xD79A20, 0xFFC93A, 0xFFD45A, 0xFFE28A, 0xFFF0B8);
        b.skin(SMOOTH).cube(0, -0.35f, 0.95f, 0.8f, 0.18f, 0.2f, 0x4A3208);
        b.skin(GRAIN).pop();
    }

    static void phones(Brush b, float t, Motion m) {
        int dark = 0x1D1F29, mid = 0x343849;
        b.skin(METAL);
        b.pipe(8, new float[]{-5.2f, 4.6f, 0, 0.55f, -5.3f, 7.4f, 0, 0.6f, -4.4f, 9.2f, 0, 0.7f, -2.4f, 10, 0, 0.8f, 0, 10.2f, 0, 0.85f, 2.4f, 10, 0, 0.8f, 4.4f, 9.2f, 0, 0.7f, 5.3f, 7.4f, 0, 0.6f, 5.2f, 4.6f, 0, 0.55f}, dark);
        b.skin(FUR).pipe(8, new float[]{-3.2f, 9.2f, 0, 0.8f, 0, 9.5f, 0, 0.9f, 3.2f, 9.2f, 0, 0.8f}, mid);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnY(s > 0 ? 0 : 180).move(4.35f, 3.9f, 0).turnZ(-90);
            b.skin(FUR).lathe(16, true, new float[]{2.2f, 0.1f, 2.7f, 0.5f, 2.6f, 1, 2, 1.2f}, 0x12131A);
            b.skin(METAL).cone(0, 0.8f, 0, 2.3f, 1.1f, 2, dark);
            b.bright(true).skin(SMOOTH);
            int c = hue(t * 0.12f + (s > 0 ? 0.5f : 0));
            // a shining ring
            b.hoop(16, 1.9f, 1.75f, 0.24f, c);
            b.pop();
            // music bars
            b.push().turnY(s > 0 ? 0 : 180);
            for (int i = 0; i < 3; i++) {
                float h = 0.4f + 1.5f * noise(t * 6, i * 13 + s);
                b.box(6.15f, 3.9f - h / 2, -0.85f + i * 0.65f, 0.22f, h, 0.4f, 0xFFFFFF);
            }
            b.glow(6.4f, 3.9f, 0, 9, c, 0.8f);
            b.bright(false).skin(METAL).pop();
        }
        // notes float up
        b.bright(true).skin(GRAIN);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.28f + i * 0.2f), s = i % 2 == 0 ? 1 : -1;
            float old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(s * (7.4f + 1.4f * wave(t + i, 0.5f)), 5 + p * 11, rnd(i) * 4 - 2).turnY(40 * wave(t + i * 0.3f, 0.3f)).turnZ(14 * wave(t + i * 0.2f, 0.6f));
            b.thick(i % 2 == 0 ? NOTE : NOTES, 2.6f, 0.35f, hue(i * 0.21f + t * 0.1f) | 0x303030);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** A flower that looks to +z: petals around a middle. */
    static void flower(Brush b, float size, int petals, int color, int middle) {
        b.push().size(size);
        b.skin(FUR);
        for (int p = 0; p < petals; p++) {
            b.push().turnZ(p * 360f / petals).size(1, 1, 0.36f);
            b.pipe(4, new float[]{0, 0.2f, 0.3f, 0.2f, 0, 1.2f, 0.3f, 0.85f, 0, 1.85f, 0.3f, 0.5f, 0, 2.1f, 0.3f, 0}, color);
            b.pop();
        }
        b.skin(GRAIN).ball(0, 0, 0.3f, 0.68f, 0.68f, 0.45f, middle);
        b.pop();
    }

    static void flowers(Brush b, float t, Motion m) {
        b.skin(WOOD);
        b.hoop(24, 8.5f, 5.35f, 0.42f, 0x3F7A34);
        for (int i = 0; i < 10; i++) {
            // a second twig winds around the first one
            float a = i * 36, c = a + 36;
            b.rod(sin(a) * 5.35f, 8.5f + (i % 2 == 0 ? 0.5f : -0.5f), cos(a) * 5.35f, sin(c) * 5.35f, 8.5f + (i % 2 == 0 ? -0.5f : 0.5f), cos(c) * 5.35f, 0.26f, 0x5C9A48);
        }
        int[] c = {0xFF6FA8, 0xFFFFFF, 0xFFD04A, 0xB07BFF, 0xFF7B54, 0x74C8FF};
        for (int i = 0; i < 18; i++) {
            float a = i * 20, nod = 5 * wave(t + rnd(i), 0.35f);
            b.push().turnY(a).move(0, 8.7f + (i % 3) * 0.25f, 5.75f).turnX(-28 + nod);
            if (i % 2 == 0) {
                int f = c[i / 2 % c.length];
                flower(b, i % 4 == 0 ? 1.1f : 0.85f, 5, f, f == 0xFFD04A ? 0x9C5A1E : 0xFFDE59);
            } else {
                b.skin(GRAIN);
                for (int p = -1; p <= 1; p += 2) {
                    b.push().turnZ(p * 52).size(1, 1, 0.3f);
                    b.pipe(4, new float[]{0, 0.1f, 0, 0.1f, 0, 1.2f, 0, 0.7f, 0, 2.6f, 0, 0}, 0x4FAF40);
                    b.pop();
                }
            }
            b.pop();
        }
        petals(b, t, 6, 6.8f, 10, 16, 33);
        // a butterfly circles
        float a = t * 40;
        b.push().move(sin(a) * 8, 12 + 1.2f * wave(t, 0.4f), cos(a) * 8).turnY(a + 90);
        butterfly(b, t, 0x6FC4FF, 0xB9E6FF);
        b.pop();
    }

    /** A little butterfly around 0, 0, 0 that flies to +z. */
    static void butterfly(Brush b, float t, int color, int light) {
        float flap = 55 * Math.abs(wave(t, 2.4f));
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnZ(s * flap);
            b.ball(s * 0.95f, 0.02f, 0.5f, 0.95f, 0.06f, 0.95f, color);
            b.ball(s * 0.7f, 0.02f, -0.8f, 0.7f, 0.06f, 0.7f, light);
            b.pop();
        }
        b.cube(0, 0.05f, 0, 0.3f, 0.3f, 2.2f, 0x1A1A2A);
        b.bright(false).skin(GRAIN);
    }

    static void propeller(Brush b, float t, Motion m) {
        int[] c = {0xE8323F, 0x2F7BFF, 0xFFD23C, 0x34C96B};
        b.skin(FUR);
        for (int i = 0; i < 8; i++) {
            b.lathe(24, i * 3, i * 3 + 3, true, new float[]{5.25f, 6.3f, 5.35f, 7.8f, 5.1f, 9.3f, 4.2f, 10.6f, 2.4f, 11.5f, 0, 11.8f}, new float[]{5, 5, 3.4f, 2.2f, 2, 2}, c[i % 4]);
        }
        b.trim(6.4f, 5.2f, 0.42f, 5, 0xC92533);
        // the peak of the cap
        b.lathe(24, -4, 4, true, new float[]{5, 6.1f, 8.6f, 5.7f, 9, 6, 8.6f, 6.3f, 5.1f, 6.9f}, new float[]{5, 2.6f, 2.6f, 2.6f, 5}, 0xB91F2D, 0xE8323F, 0xE8323F, 0xE8323F);
        b.ball(0, 11.9f, 0, 0.9f, 0.45f, 0.9f, 0xE8323F);
        b.skin(METAL);
        b.can(0, 12, 0, 0.4f, 1.7f, 0xD9DEE8);
        b.push().move(0, 13.7f, 0).turnY(-m.beats * 420);
        b.ball(0, 0.3f, 0, 0.85f, 0.75f, 0.85f, 0xF4F6FA);
        for (int i = 0; i < 2; i++) {
            b.push().turnY(i * 180).move(0.4f, 0.3f, 0).turnX(18);
            b.ball(3.2f, 0, 0, 3.1f, 0.18f, 1.05f, i == 0 ? 0xE8323F : 0xFFD23C);
            b.pop();
        }
        b.pop();
        b.skin(GRAIN);
    }

    static void space(Brush b, float t, Motion m) {
        b.skin(METAL);
        b.lathe(24, false, new float[]{5.2f, -1.6f, 7, -1.6f, 7.2f, -0.6f, 6.6f, 0.9f, 5.2f, 0.9f}, 0xC8CEDB, 0xE9EDF5, 0xF4F6FA, 0xC8CEDB);
        b.hoop(24, -0.6f, 7.1f, 0.38f, m.color);
        b.skin(SMOOTH);
        // the glass is a real ball now
        b.lathe(32, true, new float[]{6.4f, 0.6f, 7.25f, 2.6f, 7.55f, 4.8f, 7.25f, 7, 6.3f, 9.2f, 4.8f, 10.9f, 2.6f, 12, 0, 12.4f}, 0x30A8DCFF, 0x2CA8DCFF, 0x2CA8DCFF, 0x30B4E2FF, 0x38C0E8FF, 0x44CCEEFF, 0x50D8F4FF);
        b.bright(true);
        // light on the glass
        float[] shine = new float[20], glass = {6, 9.55f, 6.68f, 8.5f, 7.1f, 7.4f, 7.35f, 6.3f, 7.48f, 5.3f};
        for (int i = 0; i < 5; i++) {
            shine[i * 4] = sin(-40) * glass[i * 2];
            shine[i * 4 + 1] = glass[i * 2 + 1];
            shine[i * 4 + 2] = cos(-40) * glass[i * 2];
            shine[i * 4 + 3] = i == 0 || i == 4 ? 0 : 0.27f;
        }
        b.pipe(6, shine, 0xC0FFFFFF);
        b.ball(sin(-40) * 5.1f, 10.55f, cos(-40) * 5.1f, 0.34f, 0xB0FFFFFF);
        b.bright(false).skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 7.1f, 4.4f, 0).turnZ(-s * 90);
            b.cone(0, -0.2f, 0, 1.9f, 1.1f, 1.5f, 0xE9EDF5);
            b.can(0, 0.9f, 0, 0.8f, 0.35f, m.color);
            b.pop();
        }
        b.pipe(6, new float[]{7.7f, 5.6f, 0, 0.2f, 8.1f, 9, -0.4f, 0.17f, 7.9f, 12.4f, -1, 0.14f}, 0xB9C1D0);
        boolean on = fract(t * 0.9f) < 0.5f;
        b.bright(true).skin(SMOOTH);
        b.ball(7.9f, 12.8f, -1, 0.6f, on ? 0xFF3048 : 0x5C1420);
        if (on) b.glow(7.9f, 12.8f, -1, 6, 0xFF3048, 1);
        b.bright(false).skin(GRAIN);
    }

    /** A cloud out of balls, about 11 wide. */
    static void cloud(Brush b, float t, float x, float y, float z, float size, int top, int bottom) {
        float[][] p = {{0, 0.5f, 0, 3.4f, 2.7f, 3}, {-3.2f, -0.2f, 0.5f, 2.6f, 2, 2.4f}, {3.3f, -0.1f, -0.3f, 2.7f, 2.1f, 2.4f}, {1.6f, 1.5f, 0.3f, 2.4f, 1.9f, 2.2f}, {-1.7f, 1.2f, -0.6f, 2.3f, 1.8f, 2.1f}, {-5.2f, -0.7f, 0, 1.6f, 1.2f, 1.5f}, {5.3f, -0.7f, 0.2f, 1.6f, 1.2f, 1.5f}};
        b.push().move(x, y, z).size(size);
        for (int i = 0; i < p.length; i++) {
            float w = 0.2f * wave(t + i * 0.4f, 0.17f);
            b.ball(p[i][0] + w, p[i][1], p[i][2] - w, p[i][3], p[i][4], p[i][5], bottom, mix(bottom, top, 0.35f), mix(bottom, top, 0.7f), top, top, top);
        }
        b.pop();
    }

    static void storm(Brush b, float t, Motion m) {
        float y = 15.4f + 0.5f * wave(t, 0.2f), f = fract(t * 0.31f);
        boolean flash = f < 0.035f || f > 0.06f && f < 0.1f;
        b.skin(FUR).bright(flash);
        cloud(b, t, 0, y, 0, 1, flash ? 0xF0F4FF : 0x6A7186, flash ? 0xB6C2EC : 0x363A48);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 14; i++) {
            float q = fract(t * 1.5f + rnd(i + 5));
            b.box((rnd(i * 3 + 1) - 0.5f) * 9.6f, y - 2.2f - q * 6.4f, (rnd(i * 3 + 2) - 0.5f) * 5.2f, 0.2f, 1.1f, 0.2f, alpha(0x7FC4FF, 0.75f * (1 - q)));
        }
        if (flash) {
            int s = (int) (t * 0.31f);
            bolt(b, 1.5f * (rnd(s) - 0.5f) * 5, y - 2, 1, 2 * (rnd(s + 5) - 0.5f), 8.5f, 0, 5, 0.5f, s, 0xBFD4FF);
        }
        b.bright(false).skin(GRAIN);
    }

    /** Lightning from one point to another, with corners. */
    static void bolt(Brush b, float x0, float y0, float z0, float x1, float y1, float z1, int n, float w, int seed, int color) {
        float len = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)), k = len / n * 0.55f, px = x0, py = y0, pz = z0;
        for (int i = 1; i <= n; i++) {
            float q = i / (float) n, e = i == n ? 0 : k;
            float x = lerp(x0, x1, q) + (rnd(seed * 7 + i * 3) - 0.5f) * 2 * e, y = lerp(y0, y1, q) + (rnd(seed * 7 + i * 3 + 1) - 0.5f) * e, z = lerp(z0, z1, q) + (rnd(seed * 7 + i * 3 + 2) - 0.5f) * 2 * e;
            b.light(false).bright(true).bar(px, py, pz, x, y, z, w, 0xFFFFFF);
            b.light(true).bar(px, py, pz, x, y, z, w * 2.2f, alpha(color, 0.3f));
            b.bar(px, py, pz, x, y, z, w * 4, alpha(color, 0.12f));
            b.light(false);
            px = x;
            py = y;
            pz = z;
        }
    }

    static void ufo(Brush b, float t, Motion m) {
        float y = 17.5f + 0.8f * wave(t, 0.3f);
        b.push().move(0, y, 0).turnZ(5 * wave(t, 0.23f)).turnX(4 * wave(t, 0.31f));
        saucer(b, t, 1);
        b.pop();
        // the beam pulls at the head
        b.light(true);
        b.tube(16, 8.2f, 6.4f, 0x0880FFB0, y - 1.2f, 2, 0x5880FFB0);
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.6f + i / 3f);
            b.disc(16, lerp(8.4f, y - 1.4f, p), lerp(6.2f, 2, p) - 0.7f, 0x0180FFB0, lerp(6.2f, 2, p), 0x50B0FFD0);
        }
        b.light(false);
    }

    /** A flying saucer, 12 wide at size 1, with a frog as the pilot. */
    static void saucer(Brush b, float t, float size) {
        b.push().size(size);
        b.skin(METAL);
        b.lathe(24, true, new float[]{0, -1.5f, 2.4f, -1.35f, 4.6f, -0.7f, 6, 0, 4.8f, 0.6f, 2.9f, 1.15f, 0, 1.3f}, 0x7D889C, 0x8D98AC, 0xB3BDCD, 0xD3DAE5, 0xE3E9F2, 0xE3E9F2);
        b.hoop(24, 0, 5.95f, 0.22f, 0xF4F7FB);
        b.push().turnY(t * 60);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 8; i++) {
            float a = i * 45;
            boolean on = (int) (t * 5 + i) % 4 == 0;
            b.ball(sin(a) * 4.5f, 0.75f, cos(a) * 4.5f, 0.5f, on ? 0xFFFFFF : hue(i / 8f));
        }
        b.bright(false).pop();
        b.push().move(0, 1, -0.4f).size(0.36f);
        frog(b, t, 5, 0);
        b.pop();
        b.skin(SMOOTH).lathe(16, true, new float[]{2.75f, 1, 2.7f, 2.2f, 2.2f, 3.4f, 1.2f, 4.15f, 0, 4.4f}, 0x3CA6F0FF, 0x3CA6F0FF, 0x4CB6F4FF, 0x60C8F8FF);
        b.bright(true).ball(-1.2f, 3.3f, 1.75f, 0.28f, 0.6f, 0.2f, 0xC0FFFFFF);
        b.bright(false).skin(GRAIN).pop();
    }

    // ---------- new in 3.2 ----------

    static void pirate(Brush b, float t, Motion m) {
        int black = 0x24202A, soft = 0x322C3A, gold = 0xF0BE4A;
        b.push().move(0, 0.3f, 0).turnX(-3);
        b.skin(FUR);
        b.lathe(24, 0, 24, true, new float[]{5.3f, 6.2f, 5.35f, 8, 4.9f, 9.8f, 3.4f, 11.2f, 0, 11.8f}, new float[]{5, 5, 3, 2, 2}, black, black, soft, soft);
        b.skin(FUR).trim(6.5f, 5.35f, 0.5f, 5, 0xB3202E);
        // the brim is folded up in front and at the back; at the sides it comes down
        b.curl(-0.05f);
        for (int side = 0; side < 2; side++) {
            float h = side == 0 ? 13.6f : 11.8f;
            int from = side == 0 ? -6 : 6;
            b.lathe(24, from, from + 12, false, new float[]{5.5f, 6.4f, 5.9f, 6.4f, 8.2f, h, 7.8f, h, 5.5f, 6.4f}, new float[]{4, 4, 2.2f, 2.2f, 4}, black, soft, black, 0x1B1820);
            float[] way = new float[13 * 4];
            for (int i = 0; i <= 12; i++) {
                float a = (from + i) * 15, r = edge(a, 8.05f, 2.2f), x = sin(a) * r;
                way[i * 4] = x;
                way[i * 4 + 1] = h - 0.05f * x * x;
                way[i * 4 + 2] = cos(a) * r;
                way[i * 4 + 3] = 0.3f;
            }
            b.curl(0).skin(METAL).pipe(6, way, gold);
            b.curl(-0.05f).skin(FUR);
        }
        b.curl(0);
        b.push().move(0, 10.2f, 7.35f).turnX(17);
        b.bright(true).pic(SKULL, 4.6f, 4.6f, 0xF4F1E6);
        b.bright(false).skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnZ(s * 32).move(0, -2.6f, -0.1f);
            b.cube(0, 0, 0, 5.4f, 0.6f, 0.2f, 0xE4E0D2);
            b.ball(-2.7f, 0.25f, 0, 0.42f, 0xE4E0D2).ball(-2.7f, -0.25f, 0, 0.42f, 0xE4E0D2).ball(2.7f, 0.25f, 0, 0.42f, 0xE4E0D2).ball(2.7f, -0.25f, 0, 0.42f, 0xE4E0D2);
            b.pop();
        }
        b.pop();
        // a red feather
        float sway = 5 * wave(t, 0.4f) - m.swayZ * 14;
        b.push().move(5.4f, 10.4f, 3.6f).turnZ(-24 + sway).turnY(40);
        b.skin(FUR);
        for (int i = 0; i < 6; i++) {
            float w = 1.5f * (1 - Math.abs(i - 2) * 0.17f);
            b.ball(0, 1 + i * 1.05f, 0, w, 0.95f, 0.22f, i % 2 == 0 ? 0xE23142 : 0xC4202F);
            b.turnZ(-6);
        }
        b.pop().pop();
        b.skin(GRAIN);
    }

    static void cowboy(Brush b, float t, Motion m) {
        int brown = 0x9A6638, dark = 0x7A4E2A, light = 0xB07A48;
        b.push().move(0, 6.7f, 0).turnX(-3);
        b.skin(GRAIN);
        b.curl(0.048f);
        b.lathe(32, 0, 32, true, new float[]{5.2f, -0.1f, 8, -0.15f, 10.3f, 0, 10.6f, 0.3f, 10.3f, 0.6f, 8, 0.5f, 5.2f, 0.9f}, new float[]{5, 2.4f, 2, 2, 2, 2.4f, 5}, dark, dark, light, light, brown, brown);
        b.curl(0);
        // the crown with a fold on top
        b.lathe(24, 0, 24, true, new float[]{5.3f, 0.4f, 5.25f, 2.4f, 5, 4.6f, 4.4f, 6.2f, 3.4f, 6.7f}, new float[]{5, 4, 3, 2.4f, 2.2f}, brown, brown, brown, light);
        b.lathe(24, 0, 24, true, new float[]{3.4f, 6.7f, 2.2f, 6.2f, 0, 5.4f}, new float[]{2.2f, 2, 2}, light, dark);
        b.skin(WOOD).lathe(24, 0, 24, false, new float[]{5.3f, 0.7f, 5.55f, 0.7f, 5.5f, 2, 5.2f, 2}, new float[]{4.6f, 4.6f, 4.2f, 4.2f}, 0x3A2312);
        b.skin(METAL);
        for (int i = 0; i < 12; i++) if (i != 0) b.push().turnY(i * 30).move(0, 1.35f, edge(i * 30, 5.55f, 4.4f)).ball(0, 0, 0, 0.32f, 0xE8EDF5).pop();
        // a silver star in front
        b.push().move(0, 1.7f, 5.75f);
        for (int i = 0; i < 5; i++) {
            b.push().turnZ(i * 72);
            b.taper(0, 0, 0, 1.3f, 0.4f, 1.9f, 0.1f, 0.2f, 0xF3C64E);
            b.ball(0, 1.9f, 0, 0.26f, 0xFFE9A8);
            b.pop();
        }
        b.ball(0, 0, 0.15f, 0.6f, 0.6f, 0.3f, 0xFFE08A);
        b.pop().pop();
        glint(b, 0.6f, 9.4f, 6.8f, 3, t, 12, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void sombrero(Brush b, float t, Motion m) {
        int straw = 0xE6C27A, dark = 0xC99F55;
        int[] bands = {0xD8323F, 0x2FA86B, 0xF4C63C};
        b.push().move(0, 6.8f, 0).turnX(-2);
        b.skin(STRAW);
        b.lathe(32, 0, 32, true, new float[]{5.2f, -0.2f, 9, -0.6f, 12.2f, 0.4f, 13.6f, 2.4f, 13.3f, 2.8f, 11.8f, 1, 9, 0.2f, 5.2f, 0.8f}, new float[]{5, 2, 2, 2, 2, 2, 2, 5}, dark, dark, dark, 0xD8323F, straw, straw, straw);
        // colored rings on the brim
        for (int i = 0; i < 3; i++) b.skin(FUR).hoop(32, 0.35f + i * i * 0.12f, 8.4f + i * 1.25f, 0.17f, bands[i]);
        b.skin(STRAW);
        b.lathe(24, 0, 24, true, new float[]{5.3f, 0.5f, 5.1f, 2.6f, 4.2f, 5.4f, 2.8f, 8, 1.4f, 9.3f, 0, 9.6f}, new float[]{5, 3.6f, 2.2f, 2, 2, 2}, straw, straw, dark, straw, straw);
        b.skin(FUR);
        b.lathe(24, 0, 24, false, new float[]{5.25f, 1, 5.5f, 1, 5.3f, 2.8f, 5, 2.8f}, new float[]{4.8f, 4.8f, 3.6f, 3.6f}, bands[0]);
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f;
            b.push().turnY(a).move(0, 1.9f, edge(a, 5.45f, 4.2f)).turnZ(45);
            b.cube(0, 0, 0, 0.9f, 0.9f, 0.25f, i % 2 == 0 ? bands[2] : 0xFFFFFF);
            b.pop();
        }
        // small balls dance at the edge
        for (int i = 0; i < 20; i++) {
            float a = i * 18, swing = 14 * wave(t + i * 0.13f, 0.8f) * (0.4f + m.speed);
            b.push().turnY(a).move(0, 2.3f, 13.5f).turnX(swing);
            b.ball(0, -0.95f, 0, 0.55f, bands[i % 3]);
            b.pop();
        }
        b.skin(GRAIN).pop();
    }

    static void viking(Brush b, float t, Motion m) {
        int iron = 0x8A93A3, dark = 0x5D6573, bronze = 0xC98B3C, bone = 0xF0E6CE;
        b.skin(METAL);
        b.lathe(24, 0, 24, true, new float[]{5.3f, 6.2f, 5.4f, 8, 5, 9.8f, 3.8f, 11.4f, 2, 12.3f, 0, 12.6f}, new float[]{5, 5, 3.2f, 2.2f, 2, 2}, iron, 0x949DAD, iron, 0xA4ADBC, 0xB3BBC8);
        b.lathe(24, 0, 24, false, new float[]{5.2f, 5.7f, 5.8f, 5.7f, 5.8f, 7.2f, 5.2f, 7.2f}, new float[]{5, 5, 5, 5}, 0x8E5E22, bronze, 0xE0A858);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.pipe(6, new float[]{0, 7, 5.5f, 0.55f, 0, 9.6f, 5.15f, 0.5f, 0, 11.4f, 3.9f, 0.45f, 0, 12.5f, 1.6f, 0.4f, 0, 12.8f, 0, 0.4f}, bronze);
            b.pop();
        }
        for (int i = 0; i < 16; i++) b.push().turnY(i * 22.5f + 11).move(0, 6.45f, edge(i * 22.5f + 11, 5.85f, 5)).ball(0, 0, 0, 0.32f, 0xF3D18C).pop();
        b.ball(0, 13, 0, 0.8f, bronze);
        // a guard for the nose
        b.taper(0, 3.4f, 5.4f, 0.9f, 0.4f, 2.6f, 1.7f, 0.6f, bronze);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            b.skin(METAL).push().move(5.3f, 8.4f, 0).turnZ(-80).cone(0, -0.3f, 0, 1.9f, 1.1f, 1.55f, bronze).pop();
            b.skin(GRAIN).pipe(12, new float[]{6, 8.5f, 0, 1.4f, 8, 9, 0.1f, 1.3f, 9.8f, 10.4f, 0.3f, 1.1f, 10.8f, 12.6f, 0.6f, 0.82f, 10.9f, 15, 1, 0.5f, 10.3f, 17.2f, 1.4f, 0}, 0xD9CBA8, bone, bone, 0xFAF3E2, 0xFFFFFF);
            b.pop();
        }
        b.skin(GRAIN);
    }

    static void chef(Brush b, float t, Motion m) {
        int white = 0xF7F7FB, shade = 0xE2E4EE;
        b.push().move(0, 6.4f, 0).turnZ(3).turnX(-3);
        b.skin(SMOOTH);
        b.lathe(24, 0, 24, true, new float[]{5.25f, 0, 5.35f, 1.8f, 5.1f, 4.4f}, new float[]{5, 4.4f, 2.6f}, white, white);
        for (int i = 0; i < 16; i++) b.push().turnY(i * 22.5f).pipe(6, new float[]{0, 0.4f, edge(i * 22.5f, 5.3f, 5), 0.12f, 0, 4.2f, edge(i * 22.5f, 5.14f, 2.8f), 0.12f}, shade).pop();
        // the soft top wobbles
        for (int i = 0; i < 8; i++) {
            float a = i * 45 + 10, w = 0.25f * wave(t + i * 0.3f, 0.5f);
            b.ball(sin(a) * 3.8f + m.swayX, 6.2f + w - m.swayZ * 0.3f, cos(a) * 3.8f - m.swayZ, 3, 2.5f, 3, shade, white, white, white, white, white, white, white);
        }
        b.ball(m.swayX * 1.4f, 7.7f, -m.swayZ * 1.4f, 4.3f, 2.6f, 4.3f, white);
        b.skin(GRAIN).pop();
        // it smells good
        b.light(false);
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.3f + i / 3f), old = b.fade(hill(p) * 0.5f);
            b.push().move((i - 1) * 2.6f + 0.8f * wave(t + i, 0.5f), 16.5f + p * 5, 0);
            b.pic(SOFT, 3 + p * 3, 3 + p * 3, 0xFFFFFF);
            b.pop();
            b.unfade(old);
        }
    }

    static void mushroom(Brush b, float t, Motion m) {
        b.push().move(0, 6.3f, 0).turnZ(-4).turnX(-2);
        b.skin(SMOOTH);
        float breath = 1 + 0.015f * wave(t, 0.5f);
        b.size(breath, 1 / breath, breath);
        b.lathe(32, true, new float[]{8.4f, 0.4f, 8.9f, 1.4f, 8.6f, 2.9f, 7.5f, 4.7f, 5.6f, 6.2f, 3, 7.2f, 0, 7.5f}, 0xB41624, 0xCE1C2C, 0xDC2636, 0xE4303F, 0xEA3C4A, 0xEE4956);
        // the lamellas below
        b.lathe(32, true, new float[]{4.4f, 1.4f, 8.5f, 0.45f}, 0xF3E2C4);
        for (int i = 0; i < 24; i++) b.bar(sin(i * 15) * 4.8f, 1.15f, cos(i * 15) * 4.8f, sin(i * 15) * 8.3f, 0.35f, cos(i * 15) * 8.3f, 0.22f, 0xD9C29A);
        // white dots
        float[][] dots = {{0, 32, 1.7f}, {52, 58, 1.2f}, {75, 22, 1.4f}, {128, 40, 1.8f}, {170, 18, 1.3f}, {205, 55, 1.3f}, {238, 26, 1.6f}, {292, 40, 1.5f}, {325, 14, 1.1f}, {20, 80, 1.7f}, {104, 74, 0.9f}, {262, 72, 1}};
        for (float[] d : dots) {
            float r = cos(d[1]) * 8.7f, y = 1.4f + sin(d[1]) * 6.1f;
            b.push().turnY(d[0]).move(0, y, r).turnX(-d[1] * 1.05f);
            b.ball(0, 0, 0, d[2], d[2], 0.32f, 0xFFF9EE);
            b.pop();
        }
        b.pop();
        // spores
        b.bright(true);
        for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.2f + rnd(i + 4)), a = rnd(i + 9) * 360 + p * 80, r = 6 + 4 * p, old = b.fade(hill(p));
            b.cube(sin(a) * r, 7 - p * 7 + 2 * wave(t + i, 0.3f), cos(a) * r, 0.36f, 0xFFE8B0);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void bunny(Brush b, float t, Motion m) {
        int fur = 0xF4F1EE, pink = 0xFFADC6;
        b.skin(FUR);
        b.pipe(8, new float[]{-4.95f, 4, 0.2f, 0.45f, -4.9f, 8, 0.2f, 0.45f, -4, 8.9f, 0.2f, 0.45f, 4, 8.9f, 0.2f, 0.45f, 4.9f, 8, 0.2f, 0.45f, 4.95f, 4, 0.2f, 0.45f}, 0xFFC9DA);
        for (int s = -1; s <= 1; s += 2) {
            // one ear hangs, the other one listens
            float flop = s > 0 ? 1.7f + 0.35f * wave(t, 0.45f) + m.speed * 0.5f : 0.35f * wave(t + 0.3f, 0.6f) + (fract(t * 0.19f) > 0.94f ? 0.5f * wave(t, 6) : 0), back = -m.swayZ * 1.6f;
            b.push().move(s * 2.4f, 8.6f, 0.2f).size(s, 1, 1).turnZ(-7);
            float[] way = {0, 0, 0, 0.8f, 0, 2.6f, 0, 1.45f, 0.2f * flop, 5.2f, 0.2f * back, 1.6f, 0.9f * flop, 7.8f, 0.6f * back, 1.3f, 2.4f * flop, 9.6f - 0.9f * flop, back, 0.8f, 3.5f * flop, 10.6f - 2.4f * flop, back, 0};
            b.push().size(1, 1, 0.5f);
            b.pipe(12, way, fur);
            b.pop();
            float[] in = way.clone();
            for (int i = 0; i < 6; i++) in[i * 4 + 3] *= 0.62f;
            b.push().move(0, 0, 0.42f).size(1, 0.97f, 0.35f);
            b.pipe(8, in, pink);
            b.pop().pop();
        }
        b.skin(GRAIN);
    }

    static void party(Brush b, float t, Motion m) {
        int[] c = {m.color, 0xFFFFFF, 0xFFD23C, 0xFF5C9A};
        b.push().move(0, 8.2f, 0).turnZ(-7).turnX(-3);
        b.skin(SMOOTH);
        // stripes that wind up to the tip
        int turns = 6;
        for (int k = 0; k < turns; k++) {
            float y0 = k * 1.5f, y1 = y0 + 1.5f, r0 = 4.7f * (1 - y0 / 9.6f), r1 = 4.7f * (1 - y1 / 9.6f);
            for (int i = 0; i < 8; i++) b.lathe(24, i * 3 + k, i * 3 + k + 3, false, new float[]{r0, y0, r1, y1}, c[i % 4]);
        }
        b.skin(FUR);
        for (int i = 0; i < 14; i++) b.push().turnY(i * 360 / 14f).ball(0, 0.1f, 4.75f, 0.62f, i % 2 == 0 ? 0xFFFFFF : c[2]).pop();
        b.push().move(0, 9.2f, 0).turnY(t * 40);
        for (int i = 0; i < 12; i++) {
            b.push().turnY(i * 137).turnX(-70 + i * 14);
            b.taper(0, 0.2f, 0, 0.55f, 0.2f, 2.1f, 0.35f, 0.15f, c[i % 4]);
            b.pop();
        }
        b.pop();
        // confetti jumps out of the tip
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 16; i++) {
            float p = fract(t * 0.45f + rnd(i + 11)), a = rnd(i + 31) * 360, r = p * (3 + 5 * rnd(i + 51)), y = 9.6f + 9 * p - 16 * p * p, old = b.fade(Math.min(1, (1 - p) * 3));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(t * 300 + i * 40).turnX(t * 220 + i * 70);
            b.cube(0, 0, 0, 0.75f, 0.12f, 0.5f, hue(rnd(i + 71)));
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN).pop();
    }

    static void beanie(Brush b, float t, Motion m) {
        int main = m.color, dark = mix(main, 0, 0.35f), light = mix(main, 0xFFFFFF, 0.3f);
        b.skin(STRAW);
        b.lathe(24, 0, 24, true, new float[]{5.25f, 7, 5.35f, 8.6f, 5, 10.2f, 4, 11.7f, 2.3f, 12.7f, 0, 13}, new float[]{5, 4.4f, 3, 2.2f, 2, 2}, main, light, main, light, main);
        b.lathe(24, 0, 24, true, new float[]{5.1f, 5.8f, 5.65f, 5.9f, 5.95f, 6.6f, 5.95f, 7.4f, 5.6f, 8, 5.2f, 8}, new float[]{5, 5, 5, 5, 5, 5}, dark);
        // ribs of the wool
        for (int i = 0; i < 24; i++) {
            float a = i * 15;
            b.push().turnY(a).pipe(6, new float[]{0, 6, edge(a, 5.85f, 5), 0.17f, 0, 7, edge(a, 6, 5), 0.17f, 0, 7.9f, edge(a, 5.72f, 5), 0.17f}, mix(dark, 0, 0.18f)).pop();
        }
        b.skin(FUR);
        b.push().move(m.swayX * 0.7f, 14.1f, -m.swayZ * 0.7f).turnZ(m.swayX * 20 + 4 * wave(t, 0.7f) * m.speed);
        b.ball(0, 0, 0, 1.9f, 0xF7F5FA);
        for (int i = 0; i < 14; i++) {
            float a = i * 137, h = -60 + i * 10.5f;
            b.push().turnY(a).turnX(-h).move(0, 0, 1.7f);
            b.taper(0, -0.3f, 0, 0.7f, 0.5f, 0.6f, 0.3f, 0.3f, i % 3 == 0 ? light : 0xFFFFFF);
            b.pop();
        }
        b.pop();
        b.skin(GRAIN);
    }

    static void rainbow(Brush b, float t, Motion m) {
        int[] c = {0xFF4D5E, 0xFF9B3D, 0xFFE14D, 0x55E07A, 0x4DB4FF, 0xA873FF};
        float bob = 0.3f * wave(t, 0.3f);
        b.push().move(0, 9 + bob, 0).turnX(-90);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < c.length; i++) b.arch(32, -8, 8, 0, 9.4f - i * 0.58f, 0.34f, c[i]);
        b.bright(false).pop();
        b.skin(FUR);
        cloud(b, t, -7.9f, 9 + bob, 0, 0.52f, 0xFFFFFF, 0xD5E2F4);
        cloud(b, t + 3, 7.9f, 9 + bob, 0, 0.52f, 0xFFFFFF, 0xD5E2F4);
        // light runs along the bow
        for (int i = 0; i < 6; i++) {
            float a = -80 + 160 * fract(t * 0.2f + i / 6f);
            glint(b, sin(a) * 9, 9 + bob + cos(a) * 9, 0.6f, 3.2f, t, i + 80, 0xFFFFFF);
        }
        b.light(true);
        b.push().move(0, 9 + bob, 0).turnX(-90);
        for (int i = 0; i < 16; i++) {
            float p = -90 + i * 11.25f, q = p + 11.25f;
            b.quad(sin(p) * 5.6f, 0, cos(p) * 5.6f, 0x01FFFFFF, sin(q) * 5.6f, 0, cos(q) * 5.6f, 0x01FFFFFF, sin(q) * 8, 0, cos(q) * 8, 0x30FFFFFF, sin(p) * 8, 0, cos(p) * 8, 0x30FFFFFF);
            b.quad(sin(p) * 8, 0, cos(p) * 8, 0x30FFFFFF, sin(q) * 8, 0, cos(q) * 8, 0x30FFFFFF, sin(q) * 11, 0, cos(q) * 11, 0x01FFFFFF, sin(p) * 11, 0, cos(p) * 11, 0x01FFFFFF);
        }
        b.pop();
        b.light(false).skin(GRAIN);
    }

    static void cake(Brush b, float t, Motion m) {
        b.push().move(0, 8.4f, 0).turnZ(3 * m.swayX);
        b.skin(METAL).lathe(24, false, new float[]{0, 0, 6.3f, 0, 6.5f, 0.4f, 0, 0.4f}, 0xE8EDF5);
        b.skin(SMOOTH);
        b.lathe(24, false, new float[]{5.1f, 0.4f, 5.2f, 1.7f, 5.1f, 2, 5.2f, 3.2f, 4.9f, 3.5f, 0, 3.5f}, 0xC98A54, 0xFFF3E6, 0xC98A54, 0xFF9CC2, 0xFFB3D1);
        b.lathe(16, false, new float[]{3.2f, 3.5f, 3.3f, 5.6f, 3, 5.9f, 0, 5.9f}, 0xFFF7F0, 0xFFFFFF, 0xFFFFFF);
        // icing runs down the side
        for (int i = 0; i < 14; i++) {
            float a = i * 360 / 14f, h = 0.5f + 1.1f * rnd(i + 3);
            b.push().turnY(a).ball(0, 3.2f - h * 0.6f, 5.1f, 0.72f, h, 0.4f, 0xFF9CC2).pop();
            b.push().turnY(a + 12).ball(0, 0.75f, 5.35f, 0.6f, 0xFFFFFF).pop();
        }
        for (int i = 0; i < 9; i++) {
            b.push().turnY(i * 40);
            b.ball(0, 3.8f, 4.1f, 0.62f, 0xFFFFFF);
            b.ball(0, 4.4f, 4.1f, 0.42f, 0xE8213A);
            b.ball(0, 3.75f, 3.2f, 0.4f, 0xFFD0E2);
            b.pop();
        }
        // candles
        int[] c = {0x4DB4FF, 0xFFD23C, 0x55E07A, 0xFF7BB0, 0xA873FF};
        for (int i = 0; i < 5; i++) {
            float a = i * 72, x = sin(a) * 1.9f, z = cos(a) * 1.9f, f = 0.85f + 0.3f * noise(t * 7, i * 9), lean = 0.25f * (noise(t * 3, i + 40) - 0.5f) - m.swayZ * 0.3f;
            b.skin(SMOOTH);
            b.push().move(x, 5.9f, z).lathe(6, false, new float[]{0.32f, 0, 0.32f, 0.55f, 0.32f, 1.1f, 0.32f, 1.65f, 0.32f, 2.2f, 0, 2.2f}, c[i], 0xFFFFFF).pop();
            b.bright(true);
            b.push().move(x, 8.2f, z);
            b.pipe(6, new float[]{0, 0, 0, 0.12f, lean * 0.4f, 0.5f, 0, 0.36f * f, lean, 1.1f, 0, 0.24f * f, lean * 2, 1.7f * f + 0.2f, 0, 0}, 0xFFB52E, 0xFFD85A, 0xFFF2B0);
            b.pop();
            b.bright(false);
            b.glow(x, 8.9f, z, 4.4f, 0xFFA53A, 0.7f * f);
        }
        b.skin(GRAIN).pop();
    }

    static void nest(Brush b, float t, Motion m) {
        b.push().move(0, 8.3f, 0);
        b.skin(WOOD);
        b.lathe(24, true, new float[]{0, 0, 3.6f, 0.1f, 5.6f, 1.2f, 6, 2.4f, 5.3f, 3, 4.4f, 2.4f, 3, 1.4f, 0, 1.2f}, 0x6E4A28, 0x7A5430, 0x8A6238, 0x9A7044, 0x7A5430, 0x5E4022, 0x5E4022);
        for (int i = 0; i < 26; i++) {
            float a = rnd(i) * 360, c = a + 28 + 26 * rnd(i + 30), y = 0.8f + 2 * rnd(i + 60), r = 5.6f + 0.35f * rnd(i + 90);
            b.rod(sin(a) * r, y, cos(a) * r, sin(c) * r, y + 1.2f * (rnd(i + 120) - 0.4f), cos(c) * r, 0.17f, i % 3 == 0 ? 0xB88A56 : i % 3 == 1 ? 0x5E4022 : 0x94693C);
        }
        for (int i = 0; i < 3; i++) {
            // they jump one after the other and cry for food
            float p = fract(t * 0.42f + i / 3f), up = p < 0.3f ? Math.abs(sin(p / 0.3f * 360)) * 1.3f : 0, open = p < 0.3f ? Math.abs(sin(p / 0.3f * 540)) : 0, look = 24 * wave(t + i * 1.7f, 0.16f);
            float a = i * 120 + 0;
            b.push().move(sin(a) * 2.3f, 1.6f + up, cos(a) * 2.3f).turnY(a * 0.35f + look);
            int yellow = i == 1 ? 0xFFE27A : 0xFFD23C;
            b.skin(FUR);
            b.ball(0, 1.5f, 0, 1.75f, 1.7f, 1.7f, yellow);
            b.ball(0, 3.6f, 0.2f, 1.4f, 1.35f, 1.35f, yellow);
            b.taper(0, 4.7f, 0.1f, 0.6f, 0.3f, 1, 0.1f, 0.1f, 0xFFB52E);
            for (int s = -1; s <= 1; s += 2) {
                b.skin(SMOOTH).ball(s * 0.62f, 3.8f, 1.35f, 0.27f, 0x1A1512);
                b.push().move(s * 1.6f, 1.7f, 0).turnZ(s * (20 + 50 * up / 1.3f)).skin(FUR).ball(0, 0, 0, 0.35f, 0.95f, 0.8f, 0xF2B62A).pop();
            }
            b.skin(SMOOTH);
            b.push().move(0, 3.4f, 1.5f).turnX(-22 * open).turnX(90).cone(0, 0, 0, 0.42f, 0.9f, 0, 0xFF8A2B).pop();
            b.push().move(0, 3.15f, 1.45f).turnX(26 * open).turnX(90).cone(0, 0, 0, 0.36f, 0.7f, 0, 0xE8701C).pop();
            b.pop();
        }
        b.skin(GRAIN).pop();
    }

    static void laurel(Brush b, float t, Motion m) {
        int gold = 0xF6C445, light = 0xFFE79A, dark = 0xC8912A;
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            float[] way = new float[9 * 4];
            for (int i = 0; i < 9; i++) {
                float a = 180 - i * 19.5f, r = edge(a, 5.2f, 4);
                way[i * 4] = sin(a) * r;
                way[i * 4 + 1] = 6.6f + i * 0.14f;
                way[i * 4 + 2] = cos(a) * r;
                way[i * 4 + 3] = i == 8 ? 0 : 0.26f;
            }
            b.pipe(6, way, dark);
            for (int i = 0; i < 9; i++) {
                float a = 176 - i * 18.5f, r = edge(a, 5.35f, 4);
                for (int k = -1; k <= 1; k += 2) {
                    b.push().move(sin(a) * r, 6.6f + i * 0.14f, cos(a) * r).turnY(a - 90);
                    // the leaf looks forward along the twig, up or down
                    b.turnY(-14).turnX(-k * 34).size(0.32f, 1, 1);
                    b.pipe(6, new float[]{0, 0, -0.1f, 0.15f, 0, 0, 0.9f, 0.6f, 0, 0, 1.8f, 0.56f, 0, 0, 2.9f, 0}, k > 0 ? gold : mix(gold, dark, 0.45f), k > 0 ? light : gold, k > 0 ? gold : mix(gold, dark, 0.3f));
                    b.pop();
                }
            }
            b.pop();
        }
        b.ball(0, 6.6f, -5.4f, 0.75f, 0xE8364F);
        for (int i = 0; i < 6; i++) {
            float a = i * 60 + 30;
            glint(b, sin(a) * 6.6f, 7.6f, cos(a) * 6.6f, 3, t, i + 100, 0xFFFFFF);
        }
        b.skin(GRAIN);
    }
}
