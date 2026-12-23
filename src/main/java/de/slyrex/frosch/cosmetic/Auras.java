package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** What happens around the whole figure. The feet stand on 0, 0, 0; the head ends at y = 32. */
final class Auras {
    private Auras() {
    }

    /** A wall of light that stands on the ground and fades upwards. */
    private static void wall(Brush b, float r, float h, int color, float power) {
        b.light(true);
        b.tube(24, 0.2f, r, alpha(color, power), h, r + 0.8f, 0x01000000 | color);
        b.light(false);
    }

    /** Small lights that rise from the ground. */
    private static void rise(Brush b, float t, int n, float r0, float r1, float h, float s, int c1, int c2, int seed) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float p = fract(t * rnd(seed + i, 0.25f, 0.5f) + rnd(seed + i * 3)), a = rnd(seed + i * 5) * 360 + p * 40, r = lerp(r0, r1, rnd(seed + i * 7));
            float old = b.fade(Math.min(1, hill(p) * 2.5f));
            b.push().move(sin(a) * r, p * h, cos(a) * r).turnY(a + t * 90);
            b.cube(0, 0, 0, s * (1 - p * 0.5f), rnd(seed + i * 9) > 0.5f ? c1 : c2);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void magic(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.5f);
        b.bright(true);
        b.push().turnY(t * 22);
        b.flat(RUNES, 0.35f, 46, c);
        b.pop();
        b.push().turnY(-t * 40);
        b.flat(RUNES, 0.6f, 21, l);
        b.pop();
        // a third one rises along the body and fades
        float p = fract(t * 0.3f), old = b.fade(hill(p) * 0.8f);
        b.push().turnY(t * 60);
        b.flat(CIRCLE, 1 + p * 31, 27 - p * 7, c);
        b.pop();
        b.unfade(old);
        b.bright(false);
        wall(b, 21.6f, 10, c, 0.34f);
        rise(b, t, 26, 8, 20, 26, 0.75f, c, l, 3);
    }

    static void party(Brush b, float t, Motion m) {
        b.bright(true);
        b.push().turnY(-t * 16);
        b.flat(FROG_SEAL, 0.35f, 44, 0x4ADE80);
        b.pop().bright(false);
        wall(b, 20.6f, 6, 0x4ADE80, 0.3f);
        for (int i = 0; i < 4; i++) {
            float beat = t * 1.05f + i * 0.25f, p = part(fract(beat), 0.35f, 0.95f), hop = (float) Math.floor(beat) + smooth(p), a = i * 90 + hop * 30;
            float q = p > 0 && p < 1 ? 0.16f * sin(p * 360) : -0.12f * hill(fract(beat) / 0.35f);
            b.push().turnY(a).move(0, 0.4f + hill(p) * 7, 16.4f).turnY(90).size(0.5f / (1 + q), 0.5f * (1 + q), 0.5f / (1 + q));
            Hats.frog(b, t + i, i + 3, 0);
            b.pop();
            // a ring where it lands
            float w = fract(beat), old = b.fade(w < 0.35f ? 1 - w / 0.35f : 0);
            b.push().turnY(a).move(0, 0.5f, 16.4f).bright(true);
            b.flat(CIRCLE, 0, 5 + w * 14, 0xB8FFD0);
            b.bright(false).pop();
            b.unfade(old);
        }
        rise(b, t, 12, 6, 20, 16, 0.6f, 0x4ADE80, 0xC8FFD8, 40);
    }

    static void inferno(Brush b, float t, Motion m, int[] colors) {
        b.push().turnY(20);
        b.flat(BURNT, 0.25f, 44, 0xFFFFFF);
        b.pop();
        for (int i = 0; i < 14; i++) {
            float a = i * 25.7f + t * 9, r = 14.6f + 1.4f * wave(t + i * 0.3f, 0.2f);
            Hats.fire(b, sin(a) * r, 0.2f, cos(a) * r, i % 2 == 0 ? 3.2f : 2.3f, i % 2 == 0 ? 11 : 7, t, i * 13 + 5, colors);
        }
        wall(b, 15, 15, colors[2], 0.4f);
        rise(b, t * 1.4f, 24, 9, 17, 34, 0.8f, colors[1], colors[2], 60);
    }

    static void thunder(Brush b, float t, Motion m) {
        int c = 0x8FB8FF;
        b.bright(true);
        b.push().turnY(t * 40);
        b.flat(CIRCLE, 0.35f, 38, 0x7FA8FF);
        b.pop().bright(false);
        wall(b, 16, 7, 0x4F7CFF, 0.32f);
        int step = (int) (t * 11);
        for (int i = 0; i < 5; i++) {
            int s = step * 7 + i * 31;
            if (rnd(s) < 0.35f) continue;
            float a = rnd(s + 1) * 360, d = a + rnd(s + 2, -70, 70), r = 13 + 4 * rnd(s + 3), h = 6 + 26 * rnd(s + 4);
            Hats.bolt(b, sin(a) * r, 0.3f, cos(a) * r, sin(d) * (r - 3), h, cos(d) * (r - 3), 5, 0.34f, s, c);
        }
        // small sparks jump
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 16; i++) {
            int s = step * 5 + i * 17;
            float a = rnd(s) * 360, r = 8 + 9 * rnd(s + 1);
            b.cube(sin(a) * r, 34 * rnd(s + 2), cos(a) * r, 0.55f, i % 2 == 0 ? 0xFFFFFF : c);
        }
        b.bright(false).skin(GRAIN);
        b.glow(0, 14, 0, 44, 0x3F6CFF, 0.22f + 0.2f * rnd(step));
    }

    static void hearts(Brush b, float t, Motion m) {
        int[] c = {0xFF4D7D, 0xFF85A8, 0xFF2F5F, 0xFFB3C9};
        b.bright(true);
        for (int i = 0; i < 14; i++) {
            float p = fract(t * rnd(i, 0.16f, 0.27f) + rnd(i * 3)), a = i * 51.4f + p * 130, r = 12 + 3 * rnd(i + 9), s = (2.6f + 2.2f * rnd(i + 5)) * (0.4f + 0.6f * Math.min(1, p * 5)) * (1 + 0.1f * wave(t + i * 0.2f, 1.2f));
            float old = b.fade(p > 0.7f ? (1 - p) / 0.3f : 1);
            b.push().move(sin(a) * r, 2 + p * 33, cos(a) * r).turnY(a + 50 * wave(t + i * 0.3f, 0.25f)).turnZ(10 * wave(t + i, 0.4f));
            b.thick(HEART, s, 0.6f, c[i % 4]);
            b.pop();
            b.unfade(old);
        }
        float p = fract(t * 0.6f), old = b.fade(1 - p);
        b.flat(CIRCLE, 0.35f, 16 + p * 26, 0xFF7FA6);
        b.unfade(old);
        b.bright(false);
        wall(b, 14, 6, 0xFF5F8F, 0.26f);
    }

    static void winter(Brush b, float t, Motion m) {
        Hats.snow(b, t, 34, 14, 40, 40, 0xFFFFFF, 100);
        b.bright(true);
        // ice flowers grow on the ground
        for (int i = 0; i < 7; i++) {
            float p = fract(t * 0.14f + i / 7f), a = i * 137, r = 7 + 9 * rnd(i + 3), s = 9 * out(p * 2.2f), old = b.fade(p > 0.6f ? (1 - p) / 0.4f : 1);
            b.push().move(sin(a) * r, 0, cos(a) * r).turnY(i * 40);
            b.flat(FLAKE, 0.3f + i * 0.02f, s, 0xBFE9FF);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        wall(b, 17, 9, 0x8FD4FF, 0.3f);
    }

    static void sakura(Brush b, float t, Motion m) {
        b.bright(true);
        // a warm wind carries the petals upwards in a spiral
        for (int i = 0; i < 44; i++) {
            float p = fract(t * rnd(i, 0.13f, 0.22f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * 430, r = 10 + 7 * rnd(i * 7) + 3 * p, s = 1.7f + 1.1f * rnd(i + 2);
            float old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, p * 36, cos(a) * r).turnY(a + t * 80).turnX(70 * sin(t * 140 + i * 70)).turnZ(i * 70);
            b.pic(PETAL, s, s, rnd(i * 9) > 0.5f ? 0xFFA9CB : 0xFFDCE9);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        wall(b, 13, 5, 0xFF9CC4, 0.22f);
    }

    static void planets(Brush b, float t, Motion m) {
        // radius, height, tilt, speed, size, color, second color
        float[][] p = {{12.5f, 21, 14, 74, 2.1f}, {15.5f, 15, -17, 52, 3}, {18.5f, 18, 9, 37, 2.6f}, {22.5f, 12, -8, 25, 4.4f}, {26, 16, 12, 17, 3.6f}};
        int[] c = {0xC9A27A, 0x3B8CFF, 0xE2552F, 0xE7B777, 0x9FE3FF}, d = {0x9A7550, 0x3FCB6B, 0xA8341C, 0xC98550, 0x5DB4E8};
        for (int i = 0; i < p.length; i++) {
            b.push().move(0, p[i][1], 0).turnX(p[i][2]).turnZ(p[i][2] * 0.6f);
            b.light(true);
            b.disc(36, 0, p[i][0] - 0.12f, alpha(c[i], 0.5f), p[i][0] + 0.12f, alpha(c[i], 0.5f));
            b.light(false);
            b.turnY(t * p[i][3] + i * 80).move(0, 0, p[i][0]).turnY(t * 60).turnX(18);
            float s = p[i][4];
            b.bright(true).skin(GRAIN);
            int l = mix(c[i], d[i], 0.5f);
            b.ball(0, 0, 0, s * 0.62f, d[i], c[i], l, c[i], d[i], c[i], l, c[i]);
            if (i == 3) {
                b.turnX(16);
                b.disc(20, 0, s * 0.95f, 0xE0F3DCAE, s * 1.5f, 0x70D9B783);
            }
            if (i == 1) {
                b.turnY(t * 160).move(0, 0.6f, 4);
                b.ball(0, 0, 0, 0.5f, 0xDDDDDD);
            }
            b.bright(false).pop();
        }
        for (int i = 0; i < 12; i++) Hats.glint(b, sin(i * 137) * (12 + 12 * rnd(i)), 4 + 32 * rnd(i + 5), cos(i * 137) * (12 + 12 * rnd(i)), 2.6f, t, i + 200, 0xDDE8FF);
    }

    static void disco(Brush b, float t, Motion m) {
        b.bright(true).skin(SMOOTH);
        int n = 28;
        for (int i = 0; i < n; i++) {
            // bars that jump to a beat of 128 a minute
            float a = 360f * i / n, beat = fract(t * 2.13f), kick = (1 - beat) * (1 - beat), h = 1.2f + 7.5f * (0.35f + 0.65f * kick) * noise(t * 5 + i * 0.7f, i % 9);
            int c = hue(i / (float) n + t * 0.08f);
            b.push().turnY(a).move(0, 0.2f, 17.5f);
            for (int k = 0; k * 1.5f < h; k++) b.on(0, k * 1.5f, 0, 2.6f, 1.15f, 1, mix(c, 0xFFFFFF, k * 0.11f));
            b.pop();
        }
        b.bright(false);
        float p = fract(t * 2.13f);
        b.light(true);
        for (int i = 0; i < 3; i++) b.disc(28, 0.3f, 3 + p * 13, 0x01000000 | hue(t * 0.2f), 4.4f + p * 13, alpha(hue(t * 0.2f), 0.55f * (1 - p)));
        b.light(false).bright(true).skin(GRAIN);
        for (int i = 0; i < 9; i++) {
            float q = fract(t * 0.24f + i / 9f), a = i * 80 + q * 60, old = b.fade(Math.min(1, hill(q) * 3));
            b.push().move(sin(a) * 12.5f, 5 + q * 30, cos(a) * 12.5f).turnY(a + 40 * wave(t + i, 0.3f)).turnZ(16 * wave(t + i * 0.3f, 1.06f));
            b.thick(i % 2 == 0 ? NOTE : NOTES, 4.4f, 0.6f, hue(i * 0.13f) | 0x404040);
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    static void matrix(Brush b, float t, Motion m) {
        b.bright(true);
        for (int i = 0; i < 15; i++) {
            float a = i * 24, r = 12 + 5 * rnd(i + 4), speed = rnd(i, 13, 25), head = 44 - fract(t * speed / 60 + rnd(i * 3)) * 62;
            b.push().turnY(a).move(0, 0, r);
            for (int k = 0; k < 9; k++) {
                float y = (float) Math.floor(head / 2.3f) * 2.3f + k * 2.3f;
                if (y < 0.5f || y > 38) continue;
                boolean one = rnd((int) (y / 2.3f) * 13 + i * 7 + (int) (t * 4 + k * 0.4f)) > 0.5f;
                b.pic(one ? ONE : ZERO, -0.8f, y, 1.5f, 2.1f, 0, alpha(k == 0 ? 0xE8FFE8 : 0x35F06A, k == 0 ? 1 : 0.95f - k * 0.1f));
            }
            b.pop();
        }
        b.bright(false);
        wall(b, 15, 6, 0x22D858, 0.3f);
    }

    static void hole(Brush b, float t, Motion m) {
        b.bright(true);
        for (int i = 0; i < 3; i++) {
            b.push().turnY(-t * (60 + i * 35) + i * 50);
            b.flat(SWIRL, 0.3f + i * 0.35f, 42 - i * 9, i == 0 ? 0xB07BFF : 0xFFFFFF);
            b.pop();
        }
        b.skin(SMOOTH);
        b.disc(20, 1.1f, 0, 0xFF000004, 5, 0xE0000004);
        b.disc(20, 1.1f, 5, 0xE0000004, 8, 0x01000004);
        for (int i = 0; i < 40; i++) {
            float p = fract(t * rnd(i, 0.22f, 0.4f) + rnd(i * 3)), a = rnd(i * 5) * 360 + p * p * 520, r = lerp(23, 2, p), y = lerp(20 * rnd(i * 7), 0.6f, smooth(p));
            float old = b.fade(Math.min(1, p * 4) * Math.min(1, (1 - p) * 5));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(a).turnX(t * 90);
            b.cube(0, 0, 0, 0.5f + 0.7f * rnd(i + 2), mix(0x3A1A7A, 0xE7A8FF, p));
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        wall(b, 19, 12, 0x7A2BFF, 0.3f);
    }

    static void money(Brush b, float t, Motion m) {
        for (int i = 0; i < 26; i++) {
            float p = fract(t * rnd(i, 0.3f, 0.45f) + rnd(i * 3)), a = i * 137.5f, r = 10 + 8 * rnd(i + 9), y = 38 - 38 * p, old = b.fade(Math.min(1, Math.min(p * 6, (1 - p) * 8)));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(t * 210 + i * 60);
            b.bright(true);
            if (i % 5 == 0) {
                b.turnX(50 * wave(t + i, 0.7f)).turnZ(40);
                b.pic(MONEY, 5, 2.9f, 0xFFFFFF);
            } else b.thick(i % 5 == 1 ? INGOT : i % 5 == 2 ? EMERALD : i % 5 == 3 ? DIAMOND : COIN, i % 5 == 1 ? 3.6f : 2.6f, 0.6f, 0xFFFFFF);
            b.bright(false).pop();
            b.unfade(old);
        }
        // a heap of ingots around the feet
        b.skin(METAL);
        for (int i = 0; i < 11; i++) {
            float a = i * 32.7f, r = 11 + 3 * rnd(i + 40);
            b.push().move(sin(a) * r, 0, cos(a) * r).turnY(rnd(i) * 180);
            b.taper(0, 0, 0, 4.2f, 2.2f, 1.4f, 3.4f, 1.5f, 0xFFC93A);
            if (i % 3 == 0) {
                b.move(0.4f, 1.4f, 0).turnY(40);
                b.taper(0, 0, 0, 4.2f, 2.2f, 1.4f, 3.4f, 1.5f, 0xFFD65C);
            }
            b.pop();
            Hats.glint(b, sin(a) * r, 2.4f, cos(a) * r, 3.4f, t, i + 300, 0xFFFFFF);
        }
        b.skin(GRAIN);
        wall(b, 15, 5, 0xFFC02E, 0.24f);
    }

    static void swords(Brush b, float t, Motion m) {
        int n = 7;
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n + t * 48, y = 17 + 1.6f * wave(t + i * 0.3f, 0.4f);
            b.push().turnY(a).move(0, y, 16.5f).turnX(-7).turnY(90).turnZ(180);
            Wings.sword(b, 19, mix(m.color, 0xFFFFFF, 0.5f), m.color, fract(t * 0.6f - i / (float) n));
            b.pop();
        }
        b.bright(true);
        b.push().turnY(-t * 30);
        b.flat(CIRCLE, 0.35f, 42, m.color);
        b.pop().bright(false);
        wall(b, 17, 6, m.color, 0.28f);
        rise(b, t, 14, 10, 18, 24, 0.6f, m.color, 0xFFFFFF, 80);
    }

    static void rings(Brush b, float t, Motion m) {
        b.push().move(0, 17, 0).bright(true).skin(SMOOTH);
        for (int i = 0; i < 3; i++) {
            float r = 17.5f + i * 2.4f;
            b.push().turnY(i * 60 + t * 22).turnX(t * (48 + i * 17) + i * 60).turnZ(t * 25);
            int n = 32;
            for (int k = 0; k < n; k++) {
                float a = 360f * k / n, p = fract(k / (float) n - t * 0.5f), q = p * p;
                b.push().turnY(a).move(0, 0, r);
                b.cube(0, 0, 0, r * 0.2f, 0.35f + 0.5f * q, 0.35f + 0.5f * q, mix(mix(hue(i / 3f + t * 0.06f), 0x101018, 0.35f), 0xFFFFFF, q * 0.75f));
                b.pop();
            }
            b.pop();
        }
        b.bright(false).skin(GRAIN).pop();
        b.glow(0, 17, 0, 50, hue(t * 0.06f), 0.2f);
    }

    static void fireflies(Brush b, float t, Motion m) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 22; i++) {
            float a = t * 26 * rnd(i, 0.5f, 1.2f) + i * 137, r = 11 + 7 * rnd(i + 5) + 2 * wave(t + i, 0.2f), y = 3 + 32 * rnd(i + 9) + 3 * wave(t + i * 0.4f, 0.17f), on = smooth(0.5f + 0.9f * wave(t + rnd(i + 2) * 5, 0.4f));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(a + 90);
            b.cube(0, 0, 0, 0.7f, 0.7f, 1.1f, mix(0x4A5A1E, 0xF6FFA0, on));
            b.pop();
            if (on > 0.15f) b.glow(sin(a) * r, y, cos(a) * r, 5, 0xCBFF4A, on * 0.9f);
        }
        b.bright(false).skin(GRAIN);
        // grass and small flowers grow around the feet
        for (int i = 0; i < 20; i++) {
            float a = i * 18 + 7 * rnd(i), r = 13 + 5 * rnd(i + 30), h = 2.4f + 2.6f * rnd(i + 8);
            b.push().move(sin(a) * r, 0, cos(a) * r).turnY(i * 50).turnX(7 * wave(t + i * 0.2f, 0.3f));
            b.taper(0, 0, 0, 0.8f, 0.3f, h, 0.15f, 0.15f, i % 2 == 0 ? 0x3FA84E : 0x5CC45A);
            if (i % 4 == 0) b.cube(0, h, 0, 1.2f, 0.8f, 1.2f, i % 8 == 0 ? 0xFFF08A : 0xFFFFFF);
            b.pop();
        }
    }

    /** A long dragon that swims through the air. at(u) gives the place of the body, 0 is the head. */
    interface Path {
        void at(float u, float[] out);
    }

    static void serpent(Brush b, float t, Path path, int n, float size, int body, int belly, int mane, float glow) {
        float[] p = new float[3], q = new float[3];
        for (int i = n; i > 0; i--) {
            path.at(i / (float) n, p);
            path.at((i - 0.9f) / n, q);
            float k = i / (float) n, w = size * (k < 0.12f ? 0.82f + k * 1.6f : 1.05f - 0.85f * (k - 0.12f)), dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 1.12f;
            b.push().move(p[0], p[1], p[2]).aim(dx, dy, dz).skin(SCALES);
            b.box(-w / 2, -w / 2, 0, w, w, len, i % 2 == 0 ? body : mix(body, 0, 0.12f));
            b.box(-w * 0.36f, -w * 0.58f, 0, w * 0.72f, w * 0.2f, len, belly);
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
            // horns, whiskers and the mane
            b.push().move(s * 1.2f, 2.2f, 0).turnX(-58).turnZ(-s * 16);
            b.taper(0, 0, 0, 0.9f, 0.9f, 3.2f, 0.6f, 0.6f, belly);
            b.move(0, 3, 0).turnX(22);
            b.taper(0, 0, 0, 0.6f, 0.6f, 2.6f, 0.1f, 0.1f, belly);
            b.pop().bright(true).skin(SMOOTH);
            float x = s * 1.4f, y = 0.6f, z = 5.4f;
            for (int k = 0; k < 6; k++) {
                float x2 = x + s * 1.1f, y2 = y + 0.9f * wave(t - k * 0.13f + s * 0.1f, 0.7f), z2 = z - 1.2f - k * 0.2f;
                b.bar(x, y, z, x2, y2, z2, 0.32f - k * 0.035f, mane);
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
        b.bright(false).pop();
        b.skin(GRAIN).pop();
        if (glow > 0) b.glow(p[0], p[1], p[2], size * 6, mane, glow);
    }

    static void spirit(Brush b, float t, Motion m) {
        // it circles up and down around the body
        serpent(b, t, (u, o) -> {
            float a = t * 84 - u * 400, y = 17 + 11 * sin(t * 33 - u * 150);
            float r = 15.5f + 1.6f * sin(t * 90 - u * 500);
            o[0] = sin(a) * r;
            o[1] = y;
            o[2] = cos(a) * r;
        }, 34, 3.3f, 0x1F9E74, 0xFFE3A0, 0x7CFFD2, 0.6f);
        wall(b, 16, 6, 0x3FF0B0, 0.25f);
        rise(b, t, 16, 10, 18, 30, 0.6f, 0x7CFFD2, 0xFFE3A0, 120);
    }

    // ---------- new in 3.2 ----------

    static void bubbles(Brush b, float t, Motion m) {
        // rings on water that nobody sees otherwise
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.35f + i / 3f);
            b.bright(true).disc(32, 0.3f, 9 + p * 11, 0x0180E0FF, 10.4f + p * 11, alpha(0x9BE8FF, 0.5f * (1 - p)));
        }
        b.skin(SMOOTH);
        for (int i = 0; i < 20; i++) {
            float p = fract(t * rnd(i, 0.13f, 0.24f) + rnd(i * 3)), pop = part(p, 0.93f, 1), a = i * 137.5f + 50 * sin(p * 360 + i * 40), r = 11 + 6 * rnd(i + 9), s = (1.1f + 1.7f * rnd(i + 5)) * Math.min(1, p * 9);
            float x = sin(a) * r, y = 1 + p * (26 + 10 * rnd(i + 2)), z = cos(a) * r;
            b.bright(true);
            if (pop > 0) {
                // it bursts into drops
                for (int k = 0; k < 6; k++) b.cube(x + sin(k * 60) * s * (1 + pop), y + 0.6f * (k % 3 - 1) * s, z + cos(k * 60) * s * (1 + pop), 0.45f * (1 - pop), 0xD8F6FF);
                continue;
            }
            float w = 0.09f * wave(t + i * 0.3f, 0.9f);
            int c = mix(mix(0x8FE4FF, 0xFFB8F2, 0.5f + 0.5f * wave(t * 0.4f + i * 0.21f, 0.5f)), 0xD8FFE0, 0.3f * rnd(i));
            b.ball(x, y, z, s * (1 + w), s * (1 - w), s * (1 + w), alpha(c, 0.3f), alpha(c, 0.2f), alpha(c, 0.24f), alpha(0xFFFFFF, 0.42f));
            for (int k = -1; k <= 1; k += 2) b.push().move(x, y, z).turnY(a).turnX(-34 * k).turnY(-24).move(0, 0, s * 0.99f).ball(0, 0, 0, s * (k > 0 ? 0.24f : 0.13f), s * (k > 0 ? 0.13f : 0.08f), 0.05f, 0xE8FFFFFF).pop();
        }
        b.bright(false).skin(GRAIN);
        wall(b, 14, 4, 0x6FD8FF, 0.25f);
    }

    /** A ball of light made of many small plates; waves run over it. */
    static void shield(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.55f), n = 92, hit = (int) (t / 1.7f);
        float since = fract(t / 1.7f) * 1.7f, ha = rnd(hit) * 360, hy = rnd(hit + 5) * 1.2f - 0.3f, hq = (float) Math.sqrt(1 - hy * hy);
        b.push().move(0, 16.5f, 0).size(20.5f, 20, 20.5f).bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float y = 1 - 2 * (i + 0.5f) / n, q = (float) Math.sqrt(1 - y * y), a = i * 137.508f + t * 6;
            float x = sin(a) * q, z = cos(a) * q;
            // how far away from the last hit
            float far = (float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, x * sin(ha) * hq + y * hy + z * cos(ha) * hq))));
            float ring = Math.max(0, 1 - Math.abs(far - since * 150) / 26) * Math.max(0, 1 - since / 1.3f), soft = 0.5f + 0.5f * wave(t * 0.5f - y * 0.8f, 0.7f), on = 0.16f + 0.16f * soft + 0.75f * ring;
            b.push().turnY(a).turnX(-(float) Math.toDegrees(Math.asin(y))).move(0, 0, 1 - 0.04f * ring).turnX(90);
            b.light(true).lathe(6, false, new float[]{0.185f, 0, 0.155f, 0.003f}, alpha(mix(c, l, ring), on));
            b.lathe(6, false, new float[]{0.15f, 0, 0, 0.003f}, alpha(c, 0.05f + 0.32f * ring)).light(false);
            b.pop();
        }
        b.pop();
        if (since < 0.5f) b.glow(sin(ha) * hq * 20.5f, 16.5f + hy * 20, cos(ha) * hq * 20.5f, 20 * (1 - since * 2), l, 1 - since * 2);
        b.push().turnY(t * 30);
        b.flat(CIRCLE, 0.35f, 34, c);
        b.pop().bright(false).skin(GRAIN);
        wall(b, 14.5f, 5, c, 0.28f);
    }

    static void butterflies(Brush b, float t, Motion m) {
        int[][] c = {{0x4FA8FF, 0xBFE4FF}, {0xFF8A3C, 0xFFE09A}, {0xC77BFF, 0xF0D6FF}, {0x4ADE80, 0xD4FFDF}, {0xFF6FA8, 0xFFD2E4}, {0xFFD23C, 0xFFF6C0}};
        for (int i = 0; i < 12; i++) {
            float speed = rnd(i, 26, 44) * (i % 3 == 0 ? -1 : 1), a = t * speed + i * 137.5f, r = 13 + 5 * rnd(i + 7) + 2.4f * wave(t + i * 0.4f, 0.23f);
            float y = 6 + 25 * rnd(i + 3) + 4 * wave(t + i * 0.7f, 0.31f) + 0.7f * wave(t + i * 0.3f, 2.1f);
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(a + (speed > 0 ? 90 : -90) + 24 * wave(t + i, 0.4f)).turnX(-16 - 14 * wave(t + i * 0.7f + 0.8f, 0.31f)).size(1.15f + 0.45f * rnd(i + 11));
            Hats.butterfly(b, t * 1.15f + i * 0.37f, c[i % 6][0], c[i % 6][1]);
            b.pop();
        }
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 26; i++) {
            float p = fract(t * rnd(i, 0.14f, 0.26f) + rnd(i * 3)), a = i * 137.5f + p * 60, r = 11 + 8 * rnd(i + 9), old = b.fade(hill(p));
            b.cube(sin(a) * r, 32 - p * 24 * rnd(i + 4, 0.5f, 1.2f), cos(a) * r, 0.42f, c[i % 6][1]);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        wall(b, 14, 4, 0xBFA0FF, 0.2f);
    }

    /** Two koi that swim around each other. */
    static void koi(Brush b, float t, Motion m) {
        b.bright(true);
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.28f + i / 4f);
            b.disc(36, 0.3f + i * 0.03f, 7 + p * 14, 0x0160D8FF, 8.6f + p * 14, alpha(0x8FE8FF, 0.55f * hill(p)));
        }
        b.push().turnY(t * 26).flat(SWIRL, 0.4f, 40, 0x5FC8F0);
        b.pop().bright(false);
        for (int i = 0; i < 2; i++) {
            int body = i == 0 ? 0xFFF7EE : 0x2A2630, spot = i == 0 ? 0xFF5A2A : 0xF7F0E6;
            float a = t * 62 + i * 180, y = 7 + 4.5f * wave(t + i * 1.6f, 0.23f), r = 15.4f;
            float[] way = new float[8 * 4], w = {1.35f, 2.25f, 2.7f, 2.45f, 1.85f, 1.15f, 0.6f, 0.35f};
            for (int k = 0; k < 8; k++) {
                float u = a - k * 7.2f, s = r + 0.35f * k * wave(t - k * 0.1f + i * 0.5f, 0.9f);
                way[k * 4] = sin(u) * s;
                way[k * 4 + 1] = y - 0.12f * k * wave(t - k * 0.06f, 0.23f);
                way[k * 4 + 2] = cos(u) * s;
                way[k * 4 + 3] = w[k];
            }
            b.skin(SCALES).pipe(12, way, body, spot, spot, body, spot, body, body);
            b.skin(SMOOTH).push().move(way[0], way[1], way[2]).turnY(a + 90);
            b.ball(0, 0, 0.5f, 1.45f, 1.4f, 1.7f, spot);
            for (int s = -1; s <= 1; s += 2) {
                b.ball(s * 1.22f, 0.45f, 1, 0.34f, 0.42f, 0.42f, 0x14121A);
                b.pipe(4, new float[]{s * 0.6f, -0.5f, 2, 0.14f, s * 1.2f, -1.1f, 2.6f, 0.1f, s * 1.5f, -1.8f + 0.3f * wave(t + s, 0.8f), 2.2f, 0}, body);
                // the front fins
                b.push().move(s * 1.7f, -0.6f, -3).turnY(s * 40).turnZ(-s * (16 + 24 * wave(t + s * 0.15f, 0.8f)));
                b.ball(s * 1.9f, 0, -0.6f, 2.2f, 0.12f, 1.2f, alpha(mix(spot, 0xFFFFFF, 0.4f), 0.85f));
                b.pop();
            }
            b.push().move(0, 2.3f, -4.6f).turnX(-22).ball(0, 0.7f, -0.6f, 0.14f, 1.5f, 2.6f, alpha(mix(spot, 0xFFFFFF, 0.35f), 0.9f)).pop();
            b.pop();
            // the tail
            b.push().move(way[28], way[29], way[30]).turnY(a + 90 - 7.2f * 7 + 26 * wave(t - 0.7f + i * 0.5f, 0.9f));
            for (int s = -1; s <= 1; s += 2) b.push().turnX(s * 28).ball(0, 0, -2.6f, 0.13f, 1.05f, 3, alpha(mix(spot, 0xFFFFFF, 0.35f), 0.88f)).pop();
            b.pop();
            b.glow(way[8], y, way[10], 11, i == 0 ? 0xFFB08A : 0x6FD8FF, 0.35f);
        }
        rise(b, t, 16, 8, 19, 20, 0.6f, 0xBFF2FF, 0xFFFFFF, 150);
        b.skin(GRAIN);
    }

    /** A big clock on the ground and small gears in the air. */
    static void clock(Brush b, float t, Motion m) {
        int c = 0xFFC94A, l = 0xFFF0BE;
        b.bright(true).skin(SMOOTH);
        b.hoop(40, 0.3f, 21, 0.45f, c).hoop(40, 0.3f, 18.4f, 0.2f, c).hoop(24, 0.3f, 7.5f, 0.24f, c);
        for (int i = 0; i < 60; i++) {
            if (i % 5 == 0) b.push().turnY(i * 6).box(-0.45f, 0.2f, 14.6f, 0.9f, 0.3f, 3.4f, i % 15 == 0 ? l : c).pop();
            else if (i % 5 == 2 || i % 5 == 3) b.push().turnY(i * 6 + (i % 5 == 2 ? -0.0f : 0)).box(-0.14f, 0.2f, 19, 0.28f, 0.2f, 1.6f, c).pop();
        }
        // the hands jump like in a real clock
        float tick = (float) Math.floor(t * 2) + back(fract(t * 2) * 3.2f);
        b.push().turnY(-tick * 6).box(-0.2f, 0.7f, -3.4f, 0.4f, 0.25f, 20.6f, 0xFF6A4A).pop();
        b.push().turnY(-t * 24).box(-0.5f, 0.5f, -1.5f, 1, 0.25f, 17, l).pop();
        b.push().turnY(-t * 2 - 60).box(-0.7f, 0.35f, -1.5f, 1.4f, 0.25f, 11.5f, l).pop();
        b.bright(false).skin(METAL);
        for (int i = 0; i < 7; i++) {
            float a = i * 51.4f + t * 21, r = 15.5f + 2 * wave(t + i, 0.13f), y = 7 + 24 * rnd(i + 2) + 2 * wave(t + i * 0.5f, 0.24f), s = 2 + 1.7f * rnd(i + 6);
            int teeth = 8 + i % 3 * 2;
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(a).turnX(90 + 14 * wave(t + i, 0.2f)).turnY(t * (i % 2 == 0 ? 70 : -92));
            b.lathe(16, false, new float[]{s * 0.36f, -0.42f, s * 0.86f, -0.42f, s * 0.86f, 0.42f, s * 0.36f, 0.42f, s * 0.36f, -0.42f}, i % 2 == 0 ? 0xD99A2E : 0xB87A3A);
            for (int k = 0; k < teeth; k++) b.push().turnY(360f * k / teeth).box(-s * 0.13f, -0.36f, s * 0.8f, s * 0.26f, 0.72f, s * 0.3f, i % 2 == 0 ? 0xF0B648 : 0xD09552).pop();
            b.pop();
        }
        b.skin(GRAIN);
        wall(b, 21, 7, c, 0.3f);
        // time runs backwards
        rise(b, -t, 18, 8, 20, 30, 0.6f, c, l, 170);
    }

    static void ghosts(Brush b, float t, Motion m) {
        for (int i = 0; i < 4; i++) {
            float a = t * -38 + i * 90 + 10 * wave(t + i, 0.17f), r = 16 + 1.8f * wave(t + i * 0.6f, 0.21f), y = 8 + 7 * i % 13 + 5 * wave(t + i * 0.9f, 0.16f), old = b.fade(0.62f + 0.3f * wave(t + i * 0.4f, 0.3f));
            b.push().move(sin(a) * r, y, cos(a) * r).turnY(a - 90).turnZ(6 * wave(t + i, 0.5f)).size(0.85f);
            // a tail of mist
            b.bright(true);
            for (int k = 0; k < 4; k++) b.push().move(0.6f * wave(t - k * 0.2f + i, 0.6f), 3.5f - k * 0.5f, -3 - k * 2.4f).turnY(180).pic(SOFT, 7 - k * 1.3f, 7 - k * 1.3f, alpha(0xBFE6FF, 0.4f - k * 0.09f));
            for (int k = 0; k < 4; k++) b.pop();
            b.bright(false);
            Buddies.ghost(b, t + i * 1.7f, m);
            b.pop();
            b.unfade(old);
        }
        b.bright(true);
        b.push().turnY(t * -18).flat(SWIRL, 0.35f, 42, 0x5F8FC8);
        b.pop().bright(false);
        wall(b, 17, 9, 0x8FC8FF, 0.26f);
        rise(b, t, 16, 8, 19, 28, 0.6f, 0xCFEAFF, 0x7FB4FF, 190);
    }

    /** Northern lights: curtains of light that wave around the body. */
    static void aurora(Brush b, float t, Motion m) {
        b.light(true);
        int n = 40;
        for (int layer = 0; layer < 3; layer++) {
            float r = 14.5f + layer * 3, turn = t * (9 - layer * 7) + layer * 50;
            float[] x = new float[n + 1], z = new float[n + 1], low = new float[n + 1], high = new float[n + 1], on = new float[n + 1];
            for (int i = 0; i <= n; i++) {
                float a = 360f * i / n, q = r + 1.9f * sin(a * 3 + t * 50 + layer * 70) + 1.1f * sin(a * 5 - t * 77);
                x[i] = sin(a + turn) * q;
                z[i] = cos(a + turn) * q;
                low[i] = 3 + layer * 2.5f + 2.6f * sin(a * 2 + t * 36 + layer * 90);
                high[i] = low[i] + 17 + 8 * sin(a * 3 - t * 42 + layer * 40);
                on[i] = 0.42f * smooth(0.55f + 0.6f * sin(a * 2 + t * 31 + layer * 120)) * (0.8f + 0.2f * sin(a * 11 + t * 160));
            }
            int c0 = layer == 0 ? 0x3CFFA0 : layer == 1 ? 0x35E8D8 : 0x5FA8FF, c1 = layer == 0 ? 0x2FC8FF : layer == 1 ? 0x8F6BFF : 0xE86BFF;
            for (int i = 0; i < n; i++) {
                float u = low[i] + (high[i] - low[i]) * 0.36f, v = low[i + 1] + (high[i + 1] - low[i + 1]) * 0.36f;
                int none0 = 0x01000000 | c0, none1 = 0x01000000 | c1, a0 = alpha(c0, on[i]), a1 = alpha(c0, on[i + 1]), m0 = alpha(mix(c0, c1, 0.45f), on[i] * 0.55f), m1 = alpha(mix(c0, c1, 0.45f), on[i + 1] * 0.55f);
                b.quad(x[i], low[i] - 1.6f, z[i], none0, x[i + 1], low[i + 1] - 1.6f, z[i + 1], none0, x[i + 1], low[i + 1], z[i + 1], a1, x[i], low[i], z[i], a0);
                b.quad(x[i], low[i], z[i], a0, x[i + 1], low[i + 1], z[i + 1], a1, x[i + 1], v, z[i + 1], m1, x[i], u, z[i], m0);
                b.quad(x[i], u, z[i], m0, x[i + 1], v, z[i + 1], m1, x[i + 1], high[i + 1], z[i + 1], none1, x[i], high[i], z[i], none1);
            }
        }
        b.light(false);
        for (int i = 0; i < 18; i++) Hats.glint(b, sin(i * 137.5f) * (12 + 9 * rnd(i)), 3 + 34 * rnd(i + 5), cos(i * 137.5f) * (12 + 9 * rnd(i)), 2.4f, t, i + 340, 0xE4FFF4);
        wall(b, 16, 5, 0x3CFFB0, 0.22f);
    }

    /** Two vines with roses wind up around the body. */
    static void roses(Brush b, float t, Motion m) {
        for (int s = 0; s < 2; s++) {
            int n = 18;
            float[] way = new float[(n + 1) * 4];
            for (int i = 0; i <= n; i++) {
                float a = s * 180 + i * 34 + t * 9, r = 14.6f + 0.8f * wave(t + i * 0.12f + s, 0.23f) - i * 0.09f;
                way[i * 4] = sin(a) * r;
                way[i * 4 + 1] = 0.3f + i * 1.9f + 0.5f * wave(t + i * 0.2f, 0.31f);
                way[i * 4 + 2] = cos(a) * r;
                way[i * 4 + 3] = i == n ? 0 : 0.55f - i * 0.018f;
            }
            b.skin(WOOD).pipe(6, way, 0x3E7A32, 0x4C9040);
            for (int i = 1; i < n; i++) {
                float a = s * 180 + i * 34 + t * 9;
                b.push().move(way[i * 4], way[i * 4 + 1], way[i * 4 + 2]).turnY(a);
                if (i % 3 == 1) {
                    float open = 0.86f + 0.14f * wave(t + i * 0.37f, 0.3f);
                    b.turnX(-14).size(open);
                    rose(b, i % 2 == 0 ? 0xE8234A : i % 4 == 1 ? 0xFF5C86 : 0xC41236);
                } else {
                    b.skin(SMOOTH).turnZ(i % 2 == 0 ? 52 : -52).turnX(-26 + 9 * wave(t + i * 0.3f, 0.5f)).size(1, 1, 0.24f);
                    b.pipe(6, new float[]{0, 0.2f, 0, 0.12f, 0, 1.5f, 0, 0.92f, 0, 3.3f, 0, 0}, i % 2 == 0 ? 0x55A845 : 0x6CC257);
                }
                b.pop();
            }
        }
        b.bright(true);
        for (int i = 0; i < 14; i++) {
            float p = fract(t * rnd(i, 0.12f, 0.2f) + rnd(i * 3)), a = i * 137.5f + p * 200, r = 12 + 6 * rnd(i + 9), k = 1.6f + rnd(i), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(sin(a) * r, 34 - p * 34, cos(a) * r).turnY(a + t * 70).turnX(t * 90 + i * 50).turnZ(i * 60);
            b.pic(PETAL, k, k, i % 2 == 0 ? 0xFF5C86 : 0xE8234A);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        wall(b, 13.5f, 4, 0xFF4D78, 0.2f);
    }

    /** A rose that looks to +z. */
    private static void rose(Brush b, int color) {
        // rings of five petals, each turned against the one around it
        int d = mix(color, 0, 0.22f), l = mix(color, 0xFFFFFF, 0.1f);
        b.skin(SMOOTH).push().move(0, 0, 0.4f).turnX(90);
        b.lathe(5, false, new float[]{0.4f, -0.3f, 1.7f, 0.2f, 2.3f, 0.95f, 1.5f, 0.8f}, 0x3E7A32, color, l);
        b.turnY(36).lathe(5, false, new float[]{1.55f, 0.6f, 1.8f, 1.4f, 1.1f, 1.2f}, d, color);
        b.turnY(36).lathe(5, false, new float[]{1.1f, 0.9f, 1.3f, 1.8f, 0.7f, 1.6f}, d, l);
        b.turnY(36).lathe(5, false, new float[]{0.6f, 1.3f, 0.8f, 2.15f, 0, 1.9f}, d, color);
        b.pop();
    }
}
