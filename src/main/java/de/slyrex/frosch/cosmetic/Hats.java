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
        int gold = 0xFFC233, light = 0xFFE58A, dark = 0xC98412;
        b.skin(FUR);
        b.on(0, 8.1f, 0, 8.6f, 0.9f, 8.6f, 0x9C1237);
        b.on(0, 9, 0, 6.6f, 0.7f, 6.6f, 0xB91A45);
        b.skin(METAL);
        b.ring(6.35f, 2.1f, 4.3f, 0.6f, gold);
        b.ring(6, 0.55f, 4.3f, 0.85f, light);
        b.ring(8.25f, 0.45f, 4.3f, 0.8f, light);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            // the tall tip in the middle of each side, small ones next to it, one on the corner
            tip(b, 0, 4.65f, 0, 2.7f, 3.9f, gold, light);
            tip(b, 2.3f, 4.65f, 0, 1.6f, 1.8f, dark, light);
            tip(b, -2.3f, 4.65f, 0, 1.6f, 1.8f, dark, light);
            tip(b, 4.5f, 4.5f, 45, 2, 3, gold, light);
            // stones
            int gem = i == 0 ? 0xFF2B55 : i == 2 ? 0x2F7BFF : 0x25D67A;
            b.push().move(0, 7.4f, 4.95f).turnZ(45);
            b.skin(GEM).bright(true);
            b.cube(0, 0, 0, 1.35f, 1.35f, 0.5f, gem);
            b.bright(false).skin(METAL).pop();
            b.cube(2.6f, 7.4f, 5, 0.65f, 0.65f, 0.35f, 0xF7F3FF);
            b.cube(-2.6f, 7.4f, 5, 0.65f, 0.65f, 0.35f, 0xF7F3FF);
            glint(b, 0.4f, 7.9f, 5.5f, 3, t, i * 5 + 1, 0xFFFFFF);
            glint(b, 4.6f, 11.8f, 4.6f, 2.8f, t, i * 5 + 2, 0xFFF6C8);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** A pointed tip with a ball. */
    private static void tip(Brush b, float x, float z, float turn, float w, float h, int color, int ball) {
        b.push().move(x, 8.4f, z).turnY(turn);
        b.taper(0, 0, 0, w, 0.7f, h, 0.2f, 0.55f, color);
        b.push().move(0, h + 0.15f, 0).turnZ(45);
        b.cube(0, 0, 0, 0.45f + w * 0.2f, ball);
        b.pop().pop();
    }

    static void diamond(Brush b, float t, Motion m) {
        b.skin(METAL);
        b.ring(6.25f, 1.7f, 4.3f, 0.55f, 0x3B4660);
        b.ring(5.9f, 0.5f, 4.3f, 0.8f, 0xC9D6EA);
        b.ring(7.75f, 0.4f, 4.3f, 0.72f, 0xC9D6EA);
        b.bright(true).skin(SMOOTH);
        b.ring(6.9f, 0.4f, 4.35f, 0.58f, 0x7FF6FF);
        b.bright(false);
        for (int i = 0; i < 12; i++) {
            float a = i * 30, r = 4.6f + 0.45f * Math.abs(sin(a * 2));
            boolean big = i % 3 == 0;
            crystal(b, sin(a) * r, 7.7f, cos(a) * r, big ? 1.55f : 1.05f, big ? 5 : i % 3 == 1 ? 2.9f : 3.5f, 7, a, 0x4FE3F2, 0xE9FFFF);
        }
        // the big one floats above the head
        float y = 12.9f + 0.5f * wave(t, 0.4f);
        b.push().move(0, y, 0).turnY(t * 70).turnX(45).turnZ(35.3f);
        b.skin(GEM).bright(true);
        b.cube(0, 0, 0, 1.5f, 0xF2FFFF);
        b.cube(0, 0, 0, 2.7f, 0xA05FEFFF);
        b.bright(false).skin(GRAIN).pop();
        b.glow(0, y, 0, 10, 0x48DDF5, 0.7f + 0.15f * wave(t, 0.8f));
        for (int i = 0; i < 6; i++) glint(b, sin(i * 60 + 15) * 5, 10.4f + i % 2 * 1.6f, cos(i * 60 + 15) * 5, 2.8f, t, i + 20, 0xFFFFFF);
    }

    static void flames(Brush b, float t, Motion m, int[] colors) {
        b.skin(METAL);
        b.ring(6.1f, 2.2f, 4.3f, 0.62f, 0x2B2730);
        b.ring(5.8f, 0.5f, 4.3f, 0.85f, 0x46404E);
        b.ring(8.1f, 0.4f, 4.3f, 0.8f, 0x46404E);
        // glowing cracks
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            for (int k = -2; k <= 2; k++) {
                float p = 0.55f + 0.45f * noise(t * 2.2f, i * 10 + k);
                b.cube(k * 1.75f, 7.25f + (k & 1) * 0.35f, 4.93f, 0.9f, 0.45f, 0.1f, mix(colors[4], colors[1], p));
                b.cube(k * 1.75f + 0.45f, 7 - (k & 1) * 0.3f, 4.93f, 0.4f, 0.75f, 0.1f, mix(colors[4], colors[2], p));
            }
            b.pop();
        }
        b.bright(false);
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f, r = 4.5f + 0.6f * Math.abs(sin(a * 2));
            fire(b, sin(a) * r, 8.3f, cos(a) * r, i % 4 == 0 ? 1.6f : i % 2 == 0 ? 1.35f : 1, i % 4 == 0 ? 6.6f : i % 2 == 0 ? 4.8f : 2.6f, t, i * 17 + 1, colors);
        }
        b.light(true);
        b.tube(20, 7.9f, 5, alpha(colors[2], 0.4f), 14.4f, 6, 0x01000000 | colors[2]);
        b.light(false).bright(true).skin(SMOOTH);
        // sparks fly up
        b.bright(true);
        for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.55f + rnd(i + 50)), a = rnd(i + 70) * 360 + p * 90, r = 4.3f + p * 1.6f;
            float old = b.fade(1 - p);
            b.cube(sin(a) * r, 9.5f + p * 10, cos(a) * r, 0.42f, ramp(colors, 0.2f + p * 0.5f));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void ice(Brush b, float t, Motion m) {
        b.skin(GEM);
        b.ring(6.3f, 1.8f, 4.3f, 0.65f, 0xE07FC8F5);
        b.ring(6, 0.5f, 4.3f, 0.85f, 0xDFF6FF);
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f, r = 4.7f + 0.5f * Math.abs(sin(a * 2)), front = 0.6f + 0.4f * Math.abs(cos(a / 2));
            float h = (i % 4 == 0 ? 6.4f : i % 2 == 0 ? 3.9f : 2.4f) * front;
            crystal(b, sin(a) * r, 7.5f, cos(a) * r, i % 4 == 0 ? 1.45f : 0.95f, h, i % 2 == 0 ? 6 : 16, a, 0x9BDCFF, 0xF4FDFF);
        }
        // little icicles under the band
        b.skin(GEM);
        for (int i = 0; i < 12; i++) {
            // the band is a square, so they hang where the way from the middle meets it
            float a = i * 30 + 15, r = 4.75f / Math.max(Math.abs(sin(a)), Math.abs(cos(a))), h = 0.8f + 1.2f * rnd(i + 4);
            if (Math.abs(fract(a / 360 + 0.5f) - 0.5f) < 0.13f) h *= 0.4f;
            b.on(sin(a) * r, 6 - h, cos(a) * r, 0.45f, h, 0.45f, 0xD0C8EEFF);
        }
        snow(b, t, 10, 6.6f, 11.6f, 13.6f, 0xFFFFFF, 3);
        b.light(true);
        b.tube(20, 6.5f, 5.9f, 0x3870C8FF, 12.4f, 6.6f, 0x0170C8FF);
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

    static void void_(Brush b, float t, Motion m) {
        float y = 11.6f + 0.4f * wave(t, 0.35f);
        // dark splinters fly around the head
        for (int i = 0; i < 9; i++) {
            float a = i * 40 + t * 42, bob = 0.6f * wave(t + i * 0.37f, 0.5f), h = 3.2f + 2.2f * rnd(i + 8);
            b.push().turnY(a).move(0, 8.7f + bob, 6.1f).turnX(-10).turnY(45);
            b.skin(GEM);
            b.taper(0, 0, 0, 1.2f, 1.2f, h, 0.95f, 0.95f, 0x2A1850);
            b.taper(0, h, 0, 0.95f, 0.95f, 1.5f, 0, 0, 0x45288A);
            b.taper(0, -1.5f, 0, 0, 0, 1.5f, 1.2f, 1.2f, 0x3A2272);
            b.bright(true).skin(SMOOTH);
            b.on(0, h * 0.12f, 0, 1.32f, h * 0.1f, 1.32f, 0xB65CFF);
            b.on(0, h * 0.62f, 0, 1.18f, h * 0.07f, 1.18f, 0xE29BFF);
            b.bright(false).pop();
        }
        // a small black hole above it
        b.push().move(0, y + 1.6f, 0);
        b.push().turnY(t * 30).turnX(20);
        b.skin(SMOOTH);
        b.cube(0, 0, 0, 2.1f, 0x020006);
        b.turnY(45).turnX(45);
        b.cube(0, 0, 0, 2, 0x020006);
        b.pop();
        b.turnX(18).turnZ(10);
        b.push().turnY(-t * 200);
        b.bright(true);
        b.flat(SWIRL, 0, 9, 0xFFFFFF);
        b.bright(false).pop().pop();
        b.glow(0, y + 1.6f, 0, 12, 0x8A3BFF, 0.8f);
        // dust is pulled in
        b.bright(true);
        for (int i = 0; i < 12; i++) {
            float p = fract(t * 0.5f + rnd(i + 30)), a = rnd(i + 60) * 360 + p * p * 420, r = 7.5f * (1 - p);
            float old = b.fade(Math.min(1, p * 4));
            b.cube(sin(a) * r, lerp(9 + 5 * rnd(i + 90), y + 1.6f, p), cos(a) * r, 0.36f, mix(0x7B3DFF, 0xFFC9FF, p));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void halo(Brush b, float t, Motion m) {
        float y = 11.2f + 0.45f * wave(t, 0.32f);
        b.push().move(0, y, -0.4f).turnX(9).turnZ(3 * wave(t, 0.2f)).turnY(t * 20);
        b.bright(true).skin(SMOOTH);
        int n = 20;
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n, p = 0.5f + 0.5f * wave(t - i / (float) n, 0.5f);
            b.push().turnY(a).move(0, 0, 4.7f);
            b.cube(0, 0, 0, 1.62f, 0.62f, 0.62f, mix(0xFFD54A, 0xFFFBE0, p));
            b.pop();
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
        for (int side = -1; side <= 1; side += 2) {
            b.push().move(side * 2.6f, 7.4f, 1.6f).turnZ(-side * 34).turnX(-6);
            float w = 2.4f, h = 1.9f;
            for (int i = 0; i < 6; i++) {
                b.skin(SCALES);
                b.on(0, 0, 0, w, h + 0.3f, w, mix(0xB3122B, 0x18090D, i / 4.2f));
                float p = 0.5f + 0.5f * wave(t - i * 0.14f, 0.7f);
                b.bright(true).skin(SMOOTH);
                if (i < 5) b.on(0, h - 0.25f, 0, w + 0.12f, 0.28f, w + 0.12f, mix(0x5A0A12, 0xFF6A2B, p));
                b.bright(false);
                b.move(0, h, 0).turnZ(side * 13).turnX(4);
                w *= 0.8f;
                h *= 0.98f;
            }
            b.turnZ(-side * 44);
            fire(b, 0, -0.4f, 0, 0.8f, 3, t, side * 9 + 40, FIRE);
            b.glow(0, 1, 0, 5, 0xFF6A1A, 0.5f);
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
        b.move(0, 6.4f, 1.4f).turnZ(-8);
        b.skin(METAL);
        b.ring(0, 0.9f, 1.15f, 0.3f, 0xFFC233);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.on(0, 0.9f, 1.3f, 0.7f, 1, 0.3f, 0xFFD65C);
            b.on(1.3f, 0.9f, 1.3f, 0.5f, 0.7f, 0.5f, 0xFFD65C);
            b.pop();
        }
        b.bright(true).cube(0, 0.45f, 1.5f, 0.5f, 0.5f, 0.15f, 0xFF2B55);
        b.bright(false).skin(GRAIN).pop();
    }

    static void topHat(Brush b, float t, Motion m) {
        int black = 0x23232B;
        b.push().move(0, 6.7f, 0).turnZ(-4).turnX(-3);
        b.on(0, 0, 0, 12, 0.7f, 12, black);
        b.on(0, 0.3f, 0, 11.2f, 0.6f, 11.2f, 0x2E2E38);
        // the hat has a hole at the top: four walls, and a floor above the hair
        b.ring(0.8f, 7, 4.1f, 0.8f, black);
        b.ring(7.4f, 0.5f, 4.1f, 0.95f, 0x33333F);
        b.on(0, 2, 0, 8.2f, 0.5f, 8.2f, 0x0A0A0E);
        b.skin(FUR);
        b.ring(1.1f, 1.7f, 4.8f, 0.3f, m.color);
        b.skin(METAL);
        b.cube(0, 1.95f, 5.2f, 2.1f, 1.7f, 0.3f, 0xFFD25A);
        b.cube(0, 1.95f, 5.3f, 1.1f, 0.8f, 0.3f, m.color);
        b.skin(GRAIN);
        // a frog lifts itself out of the hat, looks around and goes back in
        float p = fract(t / 8), up = smooth(part(p, 0.3f, 0.36f)) - smooth(part(p, 0.72f, 0.78f));
        if (up > 0.01f) {
            float look = 28 * smooth(part(p, 0.42f, 0.48f)) - 56 * smooth(part(p, 0.52f, 0.58f)) + 28 * smooth(part(p, 0.63f, 0.68f));
            b.push().move(0, 2 + up * 5.3f, -0.6f).turnY(look).size(0.62f);
            frog(b, t, 3, 0.5f * hill(part(p, 0.44f, 0.5f)));
            b.pop();
        }
        b.pop();
    }

    // ---------- hats ----------

    static void santa(Brush b, float t, Motion m) {
        int red = 0xD8202F, dark = 0xB01525, white = 0xFFFFFF;
        b.skin(FUR);
        b.ring(6, 2.2f, 4.2f, 1, white);
        b.push().move(0, 7.9f, 0);
        float w = 9.5f, bend = 9 + m.swayX * 20 + 3 * wave(t, 0.3f);
        for (int i = 0; i < 7; i++) {
            b.on(0, 0, 0, w, 1.7f, w, i % 2 == 0 ? red : mix(red, dark, 0.35f));
            b.move(0, 1.35f, 0).turnZ(-bend * (0.35f + i * 0.3f)).turnX(-m.swayZ * 7);
            w *= 0.79f;
        }
        b.push().turnZ(-20);
        b.cube(0, 1, 0, 2.7f, white);
        b.cube(0, 1, 0, 2, 3.1f, 2, white);
        b.cube(0, 1, 0, 3.1f, 2, 2, white);
        b.cube(0, 1, 0, 2, 2, 3.1f, white);
        b.pop().pop();
        b.skin(GRAIN);
        snow(b, t, 7, 6.8f, 13.4f, 12.6f, 0xFFFFFF, 21);
    }

    static void antlers(Brush b, float t, Motion m) {
        int wood = 0x8A5A34, light = 0xC0905C;
        b.skin(WOOD);
        for (int s = -1; s <= 1; s += 2) {
            float[][] p = {{1.9f, 7.6f, 0}, {3.6f, 10.6f, -0.6f}, {5.9f, 12.6f, -0.8f}, {7.2f, 15.4f, 0}, {7.0f, 18.2f, 1}};
            for (int i = 0; i < p.length - 1; i++) b.bar(s * p[i][0], p[i][1], p[i][2], s * p[i + 1][0], p[i + 1][1], p[i + 1][2], 1.25f - i * 0.2f, i > 2 ? light : wood);
            b.bar(s * 3.5f, 10.4f, -0.5f, s * 3.0f, 13.2f, 1.4f, 0.85f, wood);
            b.bar(s * 3.0f, 13.2f, 1.4f, s * 3.2f, 14.7f, 2, 0.6f, light);
            b.bar(s * 5.8f, 12.5f, -0.8f, s * 8.7f, 12.9f, 0.8f, 0.8f, wood);
            b.bar(s * 8.7f, 12.9f, 0.8f, s * 9.9f, 14.3f, 1.4f, 0.55f, light);
            b.bar(s * 7.1f, 15.3f, 0, s * 5.2f, 17, 1, 0.65f, light);
            // colored lights hang in them
            int[] c = {0xFF3B4E, 0xFFD23C, 0x43E07B, 0x4AA8FF};
            float[][] q = {{3.2f, 12, 0.4f}, {5, 11.6f, -0.2f}, {7.3f, 12.4f, 0.4f}, {6.9f, 16.4f, 0.8f}};
            b.skin(SMOOTH);
            for (int i = 0; i < 4; i++) {
                float on = 0.45f + 0.55f * Math.max(0, wave(t * 0.9f + (i + (s > 0 ? 2 : 0)) * 0.25f, 1));
                b.bright(true).cube(s * q[i][0], q[i][1] - 0.9f, q[i][2], 0.75f, 0.95f, 0.75f, mix(0x301018, c[(i + (s > 0 ? 1 : 0)) % 4], on));
                b.bright(false);
                b.glow(s * q[i][0], q[i][1] - 0.9f, q[i][2], 4, c[(i + (s > 0 ? 1 : 0)) % 4], on);
            }
            b.skin(WOOD);
        }
        b.skin(SMOOTH).bright(true);
        b.cube(0, 3.1f, 4.9f, 1.7f, 1.6f, 1.3f, 0xFF2338);
        b.cube(-0.35f, 3.5f, 5.6f, 0.5f, 0.45f, 0.1f, 0xFFC4CB);
        b.bright(false);
        b.glow(0, 3.1f, 5, 7.5f, 0xFF2338, 0.8f + 0.2f * wave(t, 0.8f));
        b.skin(GRAIN);
    }

    static void wizard(Brush b, float t, Motion m) {
        int blue = 0x3B2A9E, dark = 0x2A1C78;
        b.push().move(0, 6.7f, 0).turnX(-4);
        b.skin(FUR);
        b.on(0, 0, 0, 13.6f, 0.7f, 13.6f, dark);
        b.on(0, 0.45f, 0, 12.2f, 0.6f, 12.2f, blue);
        float w = 9.9f, y = 1;
        b.push().move(0, y, 0);
        for (int i = 0; i < 9; i++) {
            b.on(0, 0, 0, w, 1.75f, w, i % 2 == 0 ? blue : mix(blue, dark, 0.5f));
            if (i == 0) {
                b.skin(METAL);
                b.on(0, 0.15f, 0, w + 0.5f, 1.3f, w + 0.5f, 0xE0A92E);
                b.cube(0, 0.8f, w / 2 + 0.35f, 2, 1.7f, 0.3f, 0xFFE08A);
                b.skin(FUR);
            } else {
                // stars on the cloth
                float a = i * 137, on = 0.5f + 0.5f * wave(t + rnd(i), 0.4f);
                b.push().turnY(a % 90 < 45 ? a - a % 90 : a - a % 90 + 90).move((rnd(i + 5) - 0.5f) * w * 0.5f, 0.9f, w / 2 + 0.08f);
                b.bright(true).pic(STAR, 1.5f + on * 0.5f, 1.5f + on * 0.5f, mix(0xC79A2A, 0xFFF3B0, on));
                b.bright(false).pop();
            }
            b.move(0, 1.5f, 0).turnX(i < 4 ? -3 : -13 - m.swayZ * 5).turnZ(i > 4 ? 8 + m.swayX * 8 : 0);
            w *= 0.8f;
        }
        b.pop();
        // sparkles circle the hat
        for (int i = 0; i < 7; i++) {
            float a = i * 51.4f + t * 55, h = 5 + 3.4f * sin(a * 2 + i * 40);
            glint(b, sin(a) * 7.4f, h, cos(a) * 7.4f, 2.6f, t, i + 60, i % 2 == 0 ? 0xFFE9A0 : 0xB9A8FF);
        }
        b.skin(GRAIN).pop();
    }

    static void ronin(Brush b, float t, Motion m) {
        // a wide straw hat like the wandering swordsmen wear
        b.push().move(0, 6.2f, 0).turnX(3);
        b.skin(STRAW);
        float w = 16.4f;
        for (int i = 0; i < 7; i++) {
            b.on(0, i * 0.86f, 0, w, 0.95f, w, mix(0xD9B66C, 0xB88F48, i % 2 == 0 ? 0 : 0.55f));
            w -= 2.15f;
        }
        b.on(0, 5.9f, 0, 2.2f, 0.9f, 2.2f, 0x8E6A33);
        b.skin(FUR);
        b.ring(1.9f, 0.5f, 6.02f, 0.13f, 0x7A1420);
        // ribbons in front of the ears move in the wind
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 4.8f, 0.1f, 1.2f);
            for (int i = 0; i < 5; i++) {
                b.turnX(6 + 7 * wave(t - i * 0.18f + s * 0.2f, 0.55f) - m.swayZ * 9).turnZ(3 * wave(t - i * 0.2f, 0.4f));
                b.box(-0.5f, -1.7f, -0.15f, 1, 1.75f, 0.3f, i % 2 == 0 ? 0xC4202F : 0xA91827);
                b.move(0, -1.6f, 0);
            }
            b.pop();
        }
        b.skin(GRAIN).pop();
        petals(b, t, 5, 8, 12, 14, 77);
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
        b.on(0, 6.5f, 0, 10, 1.7f, 10, plate);
        b.on(0, 8.1f, 0, 9.1f, 1.2f, 9.1f, 0x2C2F3B);
        b.on(0, 9.2f, 0, 7, 1, 7, 0x353947);
        b.on(0, 10.1f, 0, 2.2f, 0.7f, 2.2f, gold);
        b.on(0, 6.4f, 5.4f, 10.2f, 0.7f, 2, plate);
        b.on(0, 6.3f, 6.4f, 10.4f, 0.5f, 0.4f, gold);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.on(0, 8, 4.7f, 0.7f, 1.4f, 0.3f, gold);
            b.pop();
        }
        // plates that protect the neck: they start at the hair and get a little wider
        for (int i = 0; i < 4; i++) {
            float o = 4.45f + i * 0.32f, y = 5.5f - i * 1.4f, d = o + 1.4f - i * 0.5f;
            b.skin(METAL);
            b.box(-o - 0.6f, y, -o - 0.6f, o * 2 + 1.2f, 1.25f, 0.7f, plate);
            b.box(-o - 0.6f, y, -o, 0.7f, 1.25f, d, plate);
            b.box(o - 0.1f, y, -o, 0.7f, 1.25f, d, plate);
            b.skin(FUR);
            b.box(-o - 0.7f, y - 0.2f, -o - 0.7f, o * 2 + 1.4f, 0.4f, 0.8f, edge);
            b.box(-o - 0.7f, y - 0.2f, -o, 0.8f, 0.4f, d, edge);
            b.box(o - 0.1f, y - 0.2f, -o, 0.8f, 0.4f, d, edge);
        }
        // the big golden crest
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1, 7.9f, 5.1f).turnZ(-s * 30);
            float w = 1.8f;
            for (int i = 0; i < 6; i++) {
                b.on(0, 0, 0, w, 1.75f, 0.5f, i == 5 ? 0xFFE9A8 : gold);
                b.move(0, 1.6f, 0).turnZ(s * 10);
                w *= 0.86f;
            }
            b.pop();
        }
        b.cube(0, 8.5f, 5.4f, 2.4f, 2.4f, 0.6f, gold);
        b.bright(true).skin(GEM);
        b.cube(0, 8.5f, 5.75f, 1.3f, 1.3f, 0.3f, mix(0xC01028, 0xFF5068, 0.5f + 0.5f * wave(t, 0.5f)));
        b.bright(false).skin(GRAIN);
        glint(b, 5.3f, 15.9f, 5.3f, 3.2f, t, 5, 0xFFFFFF);
        glint(b, -5.3f, 15.9f, 5.3f, 3.2f, t, 9, 0xFFFFFF);
    }

    static void cat(Brush b, float t, Motion m) {
        for (int s = -1; s <= 1; s += 2) {
            float twitch = fract(t * 0.21f + (s > 0 ? 0.4f : 0)) > 0.94f ? 12 * wave(t, 6) : 0;
            b.push().move(s * 2.6f, 8.2f, 0.4f).turnZ(-s * (9 + twitch)).turnY(s * 9);
            b.skin(FUR);
            float w = 4.3f;
            for (int i = 0; i < 6; i++) {
                b.on(0, i * 0.75f, 0, w, 0.8f, 1.6f - i * 0.12f, 0x2B2734);
                if (i < 4) b.on(0, i * 0.75f + 0.1f, 0.78f - i * 0.05f, w * 0.55f, 0.75f, 0.2f, 0xFF8FB5);
                w -= 0.72f;
            }
            b.pop();
        }
        // band with a bell
        b.skin(FUR);
        b.box(-4.95f, 8.3f, -0.4f, 9.9f, 0.75f, 1.6f, 0x26232E);
        b.box(-4.98f, 3.6f, -0.4f, 0.6f, 5.3f, 1.6f, 0x26232E);
        b.box(4.38f, 3.6f, -0.4f, 0.6f, 5.3f, 1.6f, 0x26232E);
        b.push().move(3.7f, 9.2f, 1.6f).turnZ(16 * wave(t, 1.1f) * (0.3f + m.speed));
        b.skin(FUR);
        b.cube(-1.1f, 0.4f, 0, 1.4f, 1.2f, 0.7f, 0xE8364F);
        b.cube(1.1f, 0.4f, 0, 1.4f, 1.2f, 0.7f, 0xE8364F);
        b.skin(METAL).cube(0, 0.1f, 0.2f, 1.3f, 0xFFD45A);
        b.skin(GRAIN).pop();
    }

    static void phones(Brush b, float t, Motion m) {
        int dark = 0x1D1F29, mid = 0x343849;
        b.skin(METAL);
        b.box(-4.9f, 8.3f, -1, 9.8f, 0.9f, 2, dark);
        b.box(-4.2f, 9.1f, -0.8f, 8.4f, 0.4f, 1.6f, mid);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnY(s > 0 ? 0 : 180);
            b.box(4.35f, 4.8f, -0.9f, 0.75f, 4.2f, 1.8f, dark);
            b.box(4.35f, 1.6f, -2.3f, 0.9f, 4.6f, 4.6f, 0x12131A);
            b.box(5.2f, 1.9f, -2, 1, 4, 4, dark);
            b.bright(true).skin(SMOOTH);
            int c = hue(t * 0.12f + (s > 0 ? 0.5f : 0));
            // a shining ring
            b.box(6.1f, 2.2f, -1.7f, 0.25f, 0.5f, 3.4f, c);
            b.box(6.1f, 5.1f, -1.7f, 0.25f, 0.5f, 3.4f, c);
            b.box(6.1f, 2.2f, -1.7f, 0.25f, 3.4f, 0.5f, c);
            b.box(6.1f, 2.2f, 1.2f, 0.25f, 3.4f, 0.5f, c);
            // music bars
            for (int i = 0; i < 3; i++) {
                float h = 0.4f + 1.5f * noise(t * 6, i * 13 + s);
                b.box(6.1f, 3.9f - h / 2, -0.85f + i * 0.65f, 0.22f, h, 0.4f, 0xFFFFFF);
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

    static void flowers(Brush b, float t, Motion m) {
        b.skin(WOOD);
        b.ring(6.5f, 0.9f, 4.3f, 0.55f, 0x3F7A34);
        int[] c = {0xFF6FA8, 0xFFFFFF, 0xFFD04A, 0xB07BFF, 0xFF7B54, 0x74C8FF};
        for (int i = 0; i < 16; i++) {
            float a = i * 22.5f, r = 4.65f + 0.6f * Math.abs(sin(a * 2)), nod = 5 * wave(t + rnd(i), 0.35f);
            b.push().turnY(a).move(0, 7 + (i % 2) * 0.4f, r).turnX(-20 + nod);
            if (i % 2 == 0) {
                float k = i % 4 == 0 ? 1.15f : 0.85f;
                b.skin(FUR);
                int f = c[i / 2 % c.length];
                for (int p = 0; p < 5; p++) {
                    b.push().turnZ(p * 72);
                    b.cube(0, 1.05f * k, 0.2f, 1.25f * k, 1.3f * k, 0.5f, f);
                    b.pop();
                }
                b.skin(GRAIN).cube(0, 0, 0.5f, 1.05f * k, 1.05f * k, 0.7f, f == 0xFFD04A ? 0x9C5A1E : 0xFFDE59);
            } else {
                b.skin(GRAIN);
                for (int p = -1; p <= 1; p += 2) {
                    b.push().turnZ(p * 52);
                    b.cube(0, 1.2f, 0, 1.1f, 2, 0.35f, 0x5CBF4C);
                    b.pop();
                }
            }
            b.pop();
        }
        petals(b, t, 6, 6.6f, 9, 16, 33);
        // a butterfly circles
        float a = t * 40;
        b.push().move(sin(a) * 8, 10.5f + 1.2f * wave(t, 0.4f), cos(a) * 8).turnY(a + 90);
        float flap = 55 * Math.abs(wave(t, 2.4f));
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnZ(s * flap);
            b.box(s > 0 ? 0 : -1.6f, 0, -0.4f, 1.6f, 0.1f, 1.7f, 0x6FC4FF);
            b.box(s > 0 ? 0 : -1.1f, 0, -1.4f, 1.1f, 0.1f, 1.1f, 0xB9E6FF);
            b.pop();
        }
        b.cube(0, 0.05f, 0, 0.3f, 0.3f, 2.2f, 0x1A1A2A);
        b.bright(false).skin(GRAIN).pop();
    }

    static void propeller(Brush b, float t, Motion m) {
        int[] c = {0xE8323F, 0x2F7BFF, 0xFFD23C, 0x34C96B};
        b.skin(FUR);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.box(0, 6.3f, 0, 4.8f, 2.7f, 4.8f, c[i]);
            b.box(0, 8.9f, 0, 3.7f, 0.9f, 3.7f, c[i]);
            b.box(0, 9.7f, 0, 2, 0.5f, 2, c[i]);
            b.pop();
        }
        b.on(0, 6.2f, 6.1f, 7.8f, 0.7f, 3.2f, 0xE8323F);
        b.skin(METAL);
        b.on(0, 10.1f, 0, 0.9f, 1.8f, 0.9f, 0xD9DEE8);
        b.push().move(0, 11.9f, 0).turnY(-m.beats * 420);
        b.on(0, 0, 0, 1.3f, 0.9f, 1.3f, 0xF4F6FA);
        for (int i = 0; i < 2; i++) {
            b.push().turnY(i * 180).turnX(16);
            b.box(0.4f, 0.2f, -0.9f, 5.6f, 0.35f, 1.8f, i == 0 ? 0xE8323F : 0xFFD23C);
            b.box(5.6f, 0.15f, -0.9f, 0.7f, 0.45f, 1.8f, 0xFFFFFF);
            b.pop();
        }
        b.pop();
        b.skin(GRAIN);
    }

    static void space(Brush b, float t, Motion m) {
        b.skin(METAL);
        b.ring(-0.9f, 1.8f, 4.7f, 1.2f, 0xE9EDF5);
        b.ring(-0.3f, 0.5f, 4.8f, 1.25f, m.color);
        b.skin(SMOOTH);
        // the glass
        b.cube(0, 5, 0, 11.4f, 10.4f, 11.4f, 0x34A8DCFF);
        b.bright(true);
        float p = fract(t * 0.16f);
        b.cube(-3.6f, 7, 5.75f, 0.9f, 3.4f, 0.06f, 0xB0FFFFFF);
        b.cube(-2.3f, 8, 5.75f, 0.6f, 1.6f, 0.06f, 0xB0FFFFFF);
        // light runs over the glass
        if (p < 0.4f) b.box(-5.6f + p / 0.4f * 10.4f, 0.4f, 5.76f, 0.7f, 9.4f, 0.05f, 0x60FFFFFF);
        b.bright(false).skin(METAL);
        b.box(5.6f, 3.4f, -1.4f, 1, 2.8f, 2.8f, 0xE9EDF5);
        b.box(-6.6f, 3.4f, -1.4f, 1, 2.8f, 2.8f, 0xE9EDF5);
        b.bar(6.1f, 6, 0, 6.6f, 11.6f, -0.8f, 0.35f, 0xB9C1D0);
        boolean on = fract(t * 0.9f) < 0.5f;
        b.bright(true).skin(SMOOTH);
        b.cube(6.65f, 12, -0.85f, 0.95f, on ? 0xFF3048 : 0x5C1420);
        if (on) b.glow(6.65f, 12, -0.85f, 6, 0xFF3048, 1);
        b.bright(false).skin(GRAIN);
    }

    static void storm(Brush b, float t, Motion m) {
        float y = 15 + 0.5f * wave(t, 0.2f), f = fract(t * 0.31f);
        boolean flash = f < 0.035f || f > 0.06f && f < 0.1f;
        b.skin(FUR).bright(flash);
        int c = flash ? 0xDDE6FF : 0x5A6072, d = flash ? 0xB6C2EC : 0x434859;
        float[][] p = {{0, 0, 0, 7.6f, 3.4f, 6}, {-3.6f, -0.3f, 0.6f, 4.8f, 2.6f, 4.8f}, {3.8f, -0.2f, -0.4f, 5, 2.8f, 4.8f}, {0.8f, 1.7f, 0.2f, 5, 2.6f, 4.6f}, {-2, 1.2f, -0.8f, 3.6f, 2.4f, 3.6f}, {0.4f, -1.3f, 0.3f, 8.6f, 1.2f, 5}};
        for (int i = 0; i < p.length; i++) {
            float w = 0.25f * wave(t + i * 0.4f, 0.17f);
            b.cube(p[i][0] + w, y + p[i][1], p[i][2] - w, p[i][3], p[i][4], p[i][5], i == 5 ? d : mix(c, d, rnd(i + 2) * 0.6f));
        }
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 14; i++) {
            float q = fract(t * 1.5f + rnd(i + 5));
            b.box((rnd(i * 3 + 1) - 0.5f) * 9.6f, y - 1.8f - q * 6.4f, (rnd(i * 3 + 2) - 0.5f) * 5.6f, 0.2f, 1.1f, 0.2f, alpha(0x7FC4FF, 0.75f * (1 - q)));
        }
        if (flash) {
            int s = (int) (t * 0.31f);
            bolt(b, 1.5f * (rnd(s) - 0.5f) * 5, y - 1.6f, 1, 2 * (rnd(s + 5) - 0.5f), 8.5f, 0, 5, 0.5f, s, 0xBFD4FF);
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
        b.push().turnY(t * 60);
        for (int i = 0; i < 2; i++) {
            b.push().turnY(i * 45);
            b.on(0, -0.5f, 0, 9.4f, 1, 9.4f, 0xC3CCDB);
            b.on(0, 0.4f, 0, 7, 0.8f, 7, 0xE3E9F2);
            b.on(0, -1.2f, 0, 5.6f, 0.8f, 5.6f, 0x8D98AC);
            b.pop();
        }
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 8; i++) {
            float a = i * 45 + 22.5f;
            boolean on = (int) (t * 5 + i) % 4 == 0;
            b.cube(sin(a) * 5.1f, 0, cos(a) * 5.1f, 0.9f, 0.6f, 0.9f, on ? 0xFFFFFF : hue(i / 8f));
        }
        b.bright(false).pop();
        b.push().move(0, 0.9f, -0.4f).size(0.36f);
        frog(b, t, 5, 0);
        b.pop();
        b.cube(0, 2.4f, 0, 4.6f, 3, 4.6f, 0x4CA6F0FF);
        b.bright(true).cube(-1.2f, 3, 2.34f, 0.5f, 1.2f, 0.05f, 0xC0FFFFFF);
        b.bright(false).skin(GRAIN).pop();
    }
}
