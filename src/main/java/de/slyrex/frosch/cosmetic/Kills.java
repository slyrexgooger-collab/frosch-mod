package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * What happens where somebody was beaten. 0, 0, 0 is the ground there, +z points to the winner, t is
 * the time since then. Everything has to be gone at the end of the time given in the wardrobe.
 */
final class Kills {
    private Kills() {
    }

    // ---------- parts that several effects use ----------

    /** A ring of light that runs over the ground while p goes from 0 to 1. */
    private static void shock(Brush b, float p, float r, float h, int color) {
        if (p <= 0 || p >= 1) return;
        float q = r * out(p), a = 1 - p;
        int none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        b.disc(28, 0.5f, q * 0.7f, none, q, alpha(color, 0.75f * a));
        b.disc(28, 0.5f, q, alpha(color, 0.75f * a), q * 1.05f, none);
        b.tube(28, 0.4f, q, alpha(color, 0.5f * a), 0.4f + h * a, q * 1.02f, none);
        b.light(false);
    }

    private interface Piece {
        void paint(int i, float age);
    }

    /** Throws things out of the middle; they fall down, bounce once and stay. */
    private static void toss(Brush b, float t, int n, float wide, float up, float gravity, int seed, Piece piece) {
        if (t <= 0) return;
        for (int i = 0; i < n; i++) {
            float a = rnd(seed + i) * 360, v = wide * rnd(seed + i * 3 + 1, 0.25f, 1), u = up * rnd(seed + i * 5 + 2, 0.45f, 1), land = 2 * u / gravity;
            float far = v * Math.min(t, land * 1.4f), y = t < land ? u * t - gravity * t * t / 2 : hill((t - land) / (land * 0.4f)) * u * u / gravity * 0.08f;
            b.push().move(sin(a) * far, y + 0.6f, cos(a) * far).turnY(a);
            piece.paint(i, t);
            b.pop();
        }
    }

    /** Boxes that fly away and turn. */
    private static void debris(Brush b, float t, int n, float wide, float up, float s, int seed, int... colors) {
        toss(b, t, n, wide, up, 190, seed, (i, age) -> {
            float k = s * rnd(seed + i * 7, 0.5f, 1.2f);
            b.turnX(age * 400 * rnd(i + 3)).turnZ(age * 300 * rnd(i + 9));
            b.cube(0, 0, 0, k, colors[i % colors.length]);
        });
    }

    private static void smoke(Brush b, float t, int n, float r, float h, int color, float power, int seed) {
        if (t <= 0) return;
        b.skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float p = part(t, rnd(seed + i) * 0.35f, 1.1f + rnd(seed + i * 3) * 0.6f), a = rnd(seed + i * 5) * 360, far = r * (0.4f + 0.6f * rnd(seed + i * 7)) * out(p);
            if (p <= 0 || p >= 1) continue;
            b.push().move(sin(a) * far, 2 + h * p * rnd(seed + i, 0.4f, 1), cos(a) * far).turnY(a + t * 40).turnX(t * 30);
            b.cube(0, 0, 0, 3 + 6 * p, alpha(color, power * hill(p)));
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** The spirit of the one who was beaten. from and to choose a part of the body by height. */
    private static void figure(Brush b, int color, float a, float from, float to) {
        if (a <= 0.02f) return;
        b.bright(true).skin(SMOOTH);
        int c = alpha(color, a);
        float[][] p = {{-2.05f, 0, 0, 3.9f, 12, 3.9f}, {2.05f, 0, 0, 3.9f, 12, 3.9f}, {0, 12, 0, 8, 12, 4}, {-6.05f, 12, 0, 3.9f, 12, 3.9f}, {6.05f, 12, 0, 3.9f, 12, 3.9f}, {0, 24.1f, 0, 8, 8, 8}};
        for (float[] q : p) {
            float y0 = Math.max(q[1], from), y1 = Math.min(q[1] + q[4], to);
            if (y1 > y0) b.on(q[0], y0, q[2], q[3], y1 - y0, q[5], c);
        }
        if (to > 29 && from < 26) for (int s = -1; s <= 1; s += 2) b.cube(s * 2, 27.7f, 4.05f, 1.7f, 1.4f, 0.1f, alpha(mix(color, 0, 0.75f), a));
        b.bright(false).skin(GRAIN);
    }

    private static void column(Brush b, float r, float h, int color, float a) {
        if (a <= 0.01f) return;
        int none = 0x01000000 | color & 0xFFFFFF;
        b.light(true);
        b.tube(18, 0.3f, r, alpha(color, 0.2f * a), h, r * 0.8f, none);
        b.tube(18, 0.3f, r * 0.5f, alpha(color, 0.12f * a), h, r * 0.35f, none);
        b.light(false);
    }

    private static void ground(Brush b, Pic p, float y, float size, int color, float a) {
        if (a <= 0.01f) return;
        float old = b.fade(a);
        b.flat(p, y, size, color);
        b.unfade(old);
    }

    // ---------- the effects ----------

    /** A giant frog falls from the sky, looks around and jumps away. */
    static void stomp(Brush b, float t, Motion m) {
        float land = 0.34f, age = t - land, leave = part(t, 2.0f, 2.5f), p = Math.min(1, t / land);
        ground(b, BURNT, 0.3f, 74 * out(age * 6), 0xFFFFFF, age > 0 ? 1 - part(t, 2.1f, 2.6f) : 0);
        if (age < 0) ground(b, SOFT, 0.35f, 26 + 40 * p, 0x000000, p * 0.8f);
        float y = age < 0 ? 170 * (1 - p * p) : 190 * leave * leave, crouch = hill(part(t, 1.78f, 2.06f));
        float q = age < 0 ? 0.18f * p : -0.6f * (float) (Math.exp(-6.5f * age) * Math.cos(17 * age)) - 0.34f * crouch + 0.2f * Math.min(1, leave * 4);
        float old = b.fade(1 - part(leave, 0.6f, 1));
        b.push().move(0, y, 0).turnY(age > 0 ? 30 * sin(part(t, 0.9f, 1.7f) * 360) : 0).size(6 / (float) Math.sqrt(1 + q), 6 * (1 + q), 6 / (float) Math.sqrt(1 + q));
        Hats.frog(b, t, 2, 0.75f * hill(part(t, 0.75f, 1.2f)));
        b.pop();
        b.unfade(old);
        shock(b, age / 0.55f, 84, 13, 0x8CFFB4);
        shock(b, (age - 0.09f) / 0.6f, 62, 8, 0xFFFFFF);
        smoke(b, age, 26, 52, 16, 0xC9BFA6, 0.6f, 5);
        float gone = b.fade(1 - part(age, 0.9f, 1.3f));
        debris(b, age, 34, 90, 95, 4, 11, 0x8A6A48, 0x6F9A46, 0x7A5A3A, 0x9A9A9A);
        b.unfade(gone);
    }

    /** Two fast cuts, then petals. */
    static void slash(Brush b, float t, Motion m) {
        float apart = out(part(t, 0.3f, 1.2f)), a = 0.75f * (1 - part(t, 0.5f, 1.25f));
        // the figure is cut in two halves that slide apart
        b.push().move(-3.4f * apart, 2.6f * apart, 0).turnZ(9 * apart);
        figure(b, 0xFFE3EA, a, 17, 40);
        b.pop();
        b.push().move(2.6f * apart, 0, 0).turnZ(-5 * apart);
        figure(b, 0xFFE3EA, a, 0, 17);
        b.pop();
        cut(b, t, 38, 0xFF3D5E);
        cut(b, t - 0.15f, -34, 0xFF3D5E);
        float line = part(t, 0.27f, 0.6f);
        if (line > 0 && line < 1) {
            b.push().move(0, 17, 5).turnZ(4).bright(true).skin(SMOOTH);
            b.cube(0, 0, 0, 120 * out(line), 0.9f * (1 - line), 0.3f, 0xFFFFFF);
            b.light(true).cube(0, 0, 0, 120 * out(line), 4 * (1 - line), 0.4f, alpha(0xFF6A85, 0.6f));
            b.light(false).bright(false).skin(GRAIN).pop();
        }
        float age = t - 0.27f;
        if (age > 0) {
            b.bright(true);
            for (int i = 0; i < 64; i++) {
                float s = rnd(i, 14, 62) * out(age * 1.3f), w = rnd(i * 3) * 360, y = 17 + (rnd(i * 5) - 0.35f) * 44 * out(age * 1.5f) - age * age * 9, k = 2 + 1.8f * rnd(i + 4);
                float old = b.fade(1 - part(age, 0.8f, 1.35f));
                b.push().move(sin(w) * s, Math.max(0.4f, y), cos(w) * s).turnY(w + age * 160).turnX(age * 230 + i * 40).turnZ(i * 60);
                b.pic(PETAL, k, k, i % 3 == 0 ? 0xFF6F9C : i % 3 == 1 ? 0xFFB3CD : 0xFFE6EF);
                b.pop();
                b.unfade(old);
            }
            b.bright(false);
        }
        b.glow(0, 17, 6, 90, 0xFF5575, 1.3f * hill(part(t, 0.02f, 0.5f)));
        shock(b, (t - 0.27f) / 0.5f, 60, 5, 0xFF8FA8);
    }

    /** One cut: a crescent of light that is drawn fast and fades. */
    private static void cut(Brush b, float t, float roll, int color) {
        float draw = out(part(t, 0, 0.13f)), a = 1 - part(t, 0.16f, 0.5f);
        if (t <= 0 || a <= 0) return;
        int n = 22, none = 0x01000000 | color;
        b.push().move(0, 17, 7).turnZ(roll).turnX(-8).bright(true);
        for (int i = 0; i < n; i++) {
            float u0 = i / (float) n, u1 = (i + 1) / (float) n;
            if (u0 > draw) break;
            float a0 = -78 + 156 * u0, a1 = -78 + 156 * u1, w0 = 7.5f * hill(u0), w1 = 7.5f * hill(u1), r = 40;
            for (int k = 0; k < 2; k++) {
                b.light(k == 1);
                float g = k == 0 ? 0.42f : 1.5f;
                int in = k == 0 ? alpha(0xFFFFFF, a) : alpha(color, 0.85f * a), out = k == 0 ? alpha(0xFFD9E0, a) : none;
                b.quad(sin(a0) * r, cos(a0) * r - r + 12, k * 0.2f, in, sin(a1) * r, cos(a1) * r - r + 12, k * 0.2f, in,
                        sin(a1) * (r + w1 * g), cos(a1) * (r + w1 * g) - r + 12, k * 0.2f, out, sin(a0) * (r + w0 * g), cos(a0) * (r + w0 * g) - r + 12, k * 0.2f, out);
                b.quad(sin(a0) * r, cos(a0) * r - r + 12, k * 0.2f, in, sin(a1) * r, cos(a1) * r - r + 12, k * 0.2f, in,
                        sin(a1) * (r - w1 * g), cos(a1) * (r - w1 * g) - r + 12, k * 0.2f, out, sin(a0) * (r - w0 * g), cos(a0) * (r - w0 * g) - r + 12, k * 0.2f, out);
            }
        }
        b.light(false).bright(false).pop();
    }

    static void lightning(Brush b, float t, Motion m) {
        float[] at = {0, 0.2f, 0.46f};
        ground(b, BURNT, 0.3f, 66, 0xFFFFFF, 1 - part(t, 1.3f, 1.85f));
        for (int k = 0; k < 3; k++) {
            float age = t - at[k];
            if (age < 0 || age > 0.17f || fract(age * 14) > 0.7f && age > 0.05f) continue;
            float w = k == 2 ? 3.4f : 2.1f, x = k == 2 ? 0 : (k * 2 - 1) * 7;
            Hats.bolt(b, x * 3, 210, -10, x, 0, 0, 10, w, k * 11 + 3, 0xA9C4FF);
            for (int i = 0; i < 4; i++) {
                float y = 60 + i * 34, s = i % 2 == 0 ? 1 : -1;
                Hats.bolt(b, x * (1 + y / 105), y, -5 * y / 105, x + s * (22 + 9 * i), y - 32, 14 * (rnd(i + k) - 0.5f), 4, w * 0.42f, k * 17 + i, 0xA9C4FF);
            }
            b.glow(x, 10, 0, 190, 0x9DBBFF, 1.2f * (1 - age / 0.17f));
        }
        shock(b, (t - 0.46f) / 0.6f, 80, 9, 0x9CC0FF);
        shock(b, t / 0.45f, 50, 6, 0xDDE8FF);
        // the ground stays charged for a moment
        int step = (int) (t * 16);
        if (t < 1.35f) for (int i = 0; i < 5; i++) {
            int s = step * 9 + i * 23;
            float a = rnd(s) * 360, d = a + rnd(s + 1, -60, 60), r = 10 + 26 * rnd(s + 2);
            Hats.bolt(b, sin(a) * r, 0.6f, cos(a) * r, sin(d) * (r + 12), 1 + 9 * rnd(s + 3), cos(d) * (r + 12), 4, 0.5f * (1.4f - t), s, 0x7FA8FF);
        }
        b.bright(true).skin(SMOOTH);
        float old = b.fade(1 - part(t, 0.8f, 1.3f));
        debris(b, t, 30, 85, 100, 1.5f, 31, 0xFFFFFF, 0x9CC0FF, 0xFFF3B0);
        b.unfade(old);
        b.bright(false).skin(GRAIN);
        smoke(b, t - 0.3f, 14, 24, 40, 0x4A4F5E, 0.45f, 71);
    }

    static void blades(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.5f);
        float end = part(t, 2.2f, 2.85f), show = 1 - end;
        b.bright(true);
        b.push().turnY(t * 40);
        ground(b, RUNES, 0.35f, 78 * back(t * 3), c, 0.95f * show);
        b.pop().bright(false);
        figure(b, l, 0.6f * (1 - part(t, 1, 1.25f)), 0, 40);
        for (int i = 0; i < 8; i++) {
            float age = t - 0.1f - i * 0.085f, p = part(age, -0.2f, 0), a = i * 135;
            if (p <= 0) continue;
            float y = 80 * (1 - p * p) + 60 * in(end), shake = age > 0 ? 7 * (float) (Math.exp(-9 * age) * Math.sin(50 * age)) : 0, old = b.fade(show);
            b.push().turnY(a).move(0, 12.5f + y, 23).turnX(-15 + shake).turnZ(180);
            Wings.sword(b, 32, l, c, age > 0 ? fract(t * 1.2f - i * 0.1f) : 0);
            b.pop();
            b.unfade(old);
            b.push().turnY(a).move(0, 0, 21);
            shock(b, age / 0.3f, 15, 5, l);
            b.pop();
        }
        // the big one comes last
        float age = t - 1.05f, p = part(age, -0.17f, 0);
        if (p > 0) {
            float shake = age > 0 ? 3 * (float) (Math.exp(-7 * age) * Math.sin(46 * age)) : 0, old = b.fade(show);
            b.push().move(0, 36 + 150 * (1 - p * p) + 80 * in(end), 0).turnX(shake).turnZ(180);
            Wings.sword(b, 92, mix(c, 0xFFFFFF, 0.7f), c, fract(t * 0.9f));
            b.push().turnY(90);
            Wings.sword(b, 92, mix(c, 0xFFFFFF, 0.7f), c, fract(t * 0.9f));
            b.pop().pop();
            b.unfade(old);
        }
        shock(b, age / 0.65f, 92, 16, c);
        shock(b, (age - 0.08f) / 0.6f, 66, 9, 0xFFFFFF);
        b.glow(0, 14, 0, 130, c, age > 0 ? 1.4f * (1 - part(age, 0, 0.4f)) : 0);
        b.bright(true).skin(SMOOTH);
        float old = b.fade(1 - part(age, 0.6f, 1.1f));
        debris(b, age, 34, 95, 100, 1.8f, 51, l, c, 0xFFFFFF);
        b.unfade(old);
        b.bright(false).skin(GRAIN);
    }

    /** A dragon breaks out of the ground and takes the spirit to the sky. */
    static void dragon(Brush b, float t, Motion m) {
        float a = Math.min(1, t * 5) * (1 - part(t, 2.5f, 3.1f));
        b.bright(true);
        b.push().turnY(-t * 70);
        ground(b, RUNES, 0.35f, 74 * back(t * 2.6f), 0xFFB13D, a);
        b.pop().bright(false);
        column(b, 27, 190, 0xFF9A2E, a);
        Auras.serpent(b, t, (u, o) -> {
            float k = t * 1.02f - u * 1.15f, w = k * 430, r = 24 - 12 * smooth(k / 2.6f);
            o[0] = sin(w) * r;
            o[1] = -46 + 118 * k + 6 * sin(k * 700);
            o[2] = cos(w) * r;
        }, 46, 8, 0xD93A2B, 0xFFD98A, 0xFFB52E, 0.8f);
        b.push().move(0, 60 * in(t / 2.4f), 0).turnY(t * 260);
        figure(b, 0xFFE9B8, 0.6f * (1 - part(t, 0.9f, 1.9f)), 0, 40);
        b.pop();
        shock(b, t / 0.6f, 78, 14, 0xFFB03A);
        smoke(b, t, 22, 40, 18, 0xBFA88A, 0.55f, 91);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 40; i++) {
            float p = fract(t * rnd(i, 0.5f, 0.9f) + rnd(i * 3)), w = rnd(i * 5) * 360 + p * 200, r = 10 + 24 * rnd(i * 7), old = b.fade(a * hill(p));
            b.cube(sin(w) * r, p * 120, cos(w) * r, 1.5f * (1 - p * 0.5f), i % 2 == 0 ? 0xFFD36A : 0xFF7A2A);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void hole(Brush b, float t, Motion m) {
        float s = back(t / 0.45f) * (1 - in(part(t, 2.15f, 2.42f))), y = 24, burst = t - 2.42f;
        if (s > 0.01f) {
            b.push().move(0, y, 0);
            b.skin(SMOOTH).bright(true);
            for (int i = 0; i < 3; i++) {
                b.push().turnY(t * 70 + i * 30).turnX(i * 45).turnZ(i * 30);
                b.cube(0, 0, 0, 15.5f * s, 0x010003);
                b.pop();
            }
            b.push().turnX(20 + 6 * wave(t, 0.3f)).turnZ(12);
            for (int i = 0; i < 3; i++) {
                b.push().turnY(-t * (330 - i * 70) + i * 60).move(0, (i - 1) * 0.6f, 0);
                b.flat(SWIRL, 0, (84 - i * 16) * s, i == 0 ? 0x9A5CFF : i == 1 ? 0xFFC38A : 0xFFFFFF);
                b.pop();
            }
            b.pop();
            b.bright(false).pop();
            b.glow(0, y, 0, 115 * s, 0x7A35FF, 0.9f);
        }
        // the spirit is stretched and pulled in
        float p = in(part(t, 0.25f, 1.15f));
        if (p < 1) {
            b.push().move(0, y * p, 0).turnY(p * 500).size(1 - p, (1 - p) * (1 + 1.6f * p), 1 - p);
            figure(b, 0xC9B0FF, 0.65f, 0, 40);
            b.pop();
        }
        b.bright(true).skin(GRAIN);
        if (t < 2.4f) for (int i = 0; i < 70; i++) {
            float q = fract(t * rnd(i, 0.55f, 1) + rnd(i * 3)), w = rnd(i * 5) * 360 + q * q * 560, r = lerp(66, 3, out(q) * 0.4f + q * 0.6f), h = lerp(50 * rnd(i * 7), y, smooth(q));
            float old = b.fade(Math.min(1, q * 5) * Math.min(1, t * 3));
            b.push().move(sin(w) * r, h, cos(w) * r).turnY(w).turnX(t * 300);
            b.cube(0, 0, 0, (2.6f - 1.8f * q) * (0.5f + rnd(i + 2)), i % 4 == 0 ? mix(0x6F9A46, 0x9A5CFF, q) : i % 4 == 1 ? mix(0x8A6A48, 0xFFB38A, q) : mix(0x5A2AB0, 0xEBC2FF, q));
            b.pop();
            b.unfade(old);
        }
        b.bright(false);
        if (burst > 0) {
            b.glow(0, y, 0, 190 * out(burst * 5), 0xE3C8FF, 2 * (1 - part(burst, 0, 0.35f)));
            b.push().move(0, y, 0).turnX(20).turnZ(12);
            shock(b, burst / 0.55f, 120, 3, 0xB58CFF);
            b.pop();
            shock(b, burst / 0.55f, 80, 10, 0xD9C4FF);
            for (int i = 0; i < 26; i++) {
                float w = i * 137.5f, r = 70 * out(burst * 2.2f) * rnd(i, 0.5f, 1);
                Hats.glint(b, sin(w) * r, y + (rnd(i + 5) - 0.4f) * 60 * out(burst * 2), cos(w) * r, 9 * (1 - part(burst, 0.2f, 0.56f)), 0.37f - rnd(i + 400) / 0.45f, i + 400, 0xF0E0FF);
            }
        }
    }

    /** A flying saucer takes the beaten one away. */
    static void ufo(Brush b, float t, Motion m) {
        float come = back(part(t, 0, 0.6f)), go = in(part(t, 2.65f, 3.3f)), y = 72 + 2 * wave(t, 0.6f), x = -150 * (1 - come) + 210 * go;
        float beam = smooth(part(t, 0.55f, 0.8f)) * (1 - smooth(part(t, 2.35f, 2.6f)));
        if (go < 1) {
            b.push().move(x, y + 90 * go * go + 40 * (1 - come), -30 * go).turnZ(-24 * (1 - come) - 30 * go).turnY(20);
            Hats.saucer(b, t * 1.6f, 4.4f);
            b.pop();
        }
        if (beam > 0.01f) {
            int c = 0x7DFFB2, none = 0x01000000 | c;
            b.light(true);
            b.tube(20, 0.4f, 25 * beam, alpha(c, 0.12f), y - 5, 9 * beam, alpha(c, 0.5f));
            b.tube(20, 0.4f, 16 * beam, alpha(c, 0.1f), y - 5, 6 * beam, alpha(0xFFFFFF, 0.3f));
            for (int i = 0; i < 5; i++) {
                float p = fract(t * 1.1f + i / 5f), r = lerp(24, 9, p) * beam;
                b.disc(20, lerp(1, y - 6, p), r * 0.82f, none, r, alpha(0xC8FFDD, 0.6f * hill(p)));
            }
            b.light(false);
            ground(b, CIRCLE, 0.4f, 58 * beam, c, 0.9f);
        }
        float lift = part(t, 0.75f, 2.35f);
        if (lift < 1) {
            float s = 1 - 0.75f * part(lift, 0.7f, 1);
            b.push().move(0, (y - 14) * smooth(lift) * lift, 0).turnY(lift * 520).turnZ(24 * sin(lift * 720) * lift).size(s);
            figure(b, 0xD6FFE6, 0.75f, 0, 40);
            b.pop();
        }
        // a star where it disappears
        float star = part(t, 3.2f, 3.6f);
        if (star > 0 && star < 1) {
            b.push().move(208, 160, -30).turnZ(star * 90).bright(true);
            b.pic(GLINT, 50 * hill(star), 50 * hill(star), 0xE8FFF2);
            b.bright(false).pop();
        }
    }

    /** The spirit gets wings and a halo and flies up. */
    static void angel(Brush b, float t, Motion m) {
        float a = Math.min(1, t * 4) * (1 - part(t, 2.5f, 3.15f)), up = smooth(t / 3.2f) * 88;
        column(b, 22, 200, 0xFFE9A0, a);
        b.bright(true);
        b.push().turnY(t * 30);
        ground(b, CIRCLE, 0.4f, 60, 0xFFE9A0, a);
        b.pop().bright(false);
        float old = b.fade(a);
        b.push().move(0, up, 0).turnY(30 * sin(t * 90));
        figure(b, 0xFFFFFF, 0.72f, 0, 40);
        Motion w = new Motion();
        w.beats = t * 1.7f;
        w.air = 0.8f;
        b.move(0, 24, 0);
        Wings.angel(b, t, w);
        Hats.halo(b, t, w);
        b.pop();
        b.unfade(old);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 46; i++) {
            float p = fract(t * rnd(i, 0.35f, 0.7f) + rnd(i * 3)), g = rnd(i * 5) * 360 + p * 120, r = 8 + 20 * rnd(i * 7), o = b.fade(a * hill(p));
            b.cube(sin(g) * r, p * 130, cos(g) * r, 1.2f, i % 3 == 0 ? 0xFFFFFF : 0xFFE08A);
            b.unfade(o);
        }
        b.bright(false).skin(GRAIN);
        shock(b, t / 0.7f, 66, 9, 0xFFE9A0);
        for (int i = 0; i < 10; i++) Hats.glint(b, sin(i * 137) * 26, 10 + 100 * rnd(i + 3), cos(i * 137) * 26, 8 * a, t * 1.5f, i + 500, 0xFFFFFF);
    }

    static void meteor(Brush b, float t, Motion m) {
        float land = 0.5f, p = t / land, age = t - land;
        if (age < 0) {
            float x = -110 * (1 - p), y = 170 * (1 - p), z = -50 * (1 - p);
            b.push().move(x, y + 9, z);
            b.push().turnX(t * 500).turnZ(t * 300).skin(GRAIN);
            b.cube(0, 0, 0, 17, 0x3B2A26);
            b.turnX(45).turnZ(45);
            b.cube(0, 0, 0, 16, 0x4A332C);
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 6; i++) b.cube((rnd(i) - 0.5f) * 9, (rnd(i + 7) - 0.5f) * 9, (rnd(i + 3) - 0.5f) * 9, 11, 0xFF7A1E);
            b.bright(false).pop();
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 26; i++) {
                float q = fract(t * 3 + i / 26f), s = 15 * (1 - q) + 1;
                b.cube(-42 * q + (rnd(i) - 0.5f) * 14 * q, 65 * q + (rnd(i + 5) - 0.5f) * 14 * q, -19 * q + (rnd(i + 9) - 0.5f) * 14 * q, s, alpha(ramp(Hats.FIRE, 0.1f + q * 0.8f), 1 - q * q));
            }
            b.bright(false).skin(GRAIN).pop();
            b.glow(x, y + 9, z, 80, 0xFF8A2A, 0.9f);
            ground(b, SOFT, 0.35f, 20 + 50 * p, 0x000000, p * 0.7f);
            return;
        }
        ground(b, BURNT, 0.3f, 96, 0xFFFFFF, 1 - part(age, 1.3f, 1.8f));
        b.glow(0, 12, 0, 210 * out(age * 6), 0xFFB04A, 1.8f * (1 - part(age, 0, 0.45f)));
        shock(b, age / 0.6f, 105, 18, 0xFF9A3A);
        shock(b, (age - 0.08f) / 0.6f, 74, 10, 0xFFF0C0);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 60; i++) {
            float q = part(age, 0.12f * rnd(i), 0.5f + 0.5f * rnd(i * 3)), w = rnd(i * 5) * 360, r = 46 * out(q) * rnd(i * 7), s = 15 * hill(q * 0.8f + 0.12f) * rnd(i + 2, 0.5f, 1);
            if (q <= 0 || q >= 1) continue;
            b.push().move(sin(w) * r, 6 + 40 * out(q) * rnd(i * 11), cos(w) * r).turnY(w).turnX(age * 90);
            b.cube(0, 0, 0, s, alpha(ramp(Hats.FIRE, q * 1.05f), 1 - q * q));
            b.pop();
        }
        float old = b.fade(1 - part(age, 1, 1.5f));
        b.skin(GRAIN).bright(false);
        debris(b, age, 40, 115, 125, 5, 131, 0x3B2A26, 0x5A4036, 0x6F9A46, 0x7A5A3A);
        b.bright(true).skin(SMOOTH);
        debris(b, age, 30, 100, 140, 1.8f, 171, 0xFFC83C, 0xFF7A1E, 0xFFF3B0);
        b.unfade(old);
        for (int i = 0; i < 7; i++) {
            float w = i * 51, r = 14 + 12 * rnd(i + 3), k = 1 - part(age, 0.8f, 1.6f);
            if (k > 0.05f) Hats.fire(b, sin(w) * r, 0.3f, cos(w) * r, 5 * k, 18 * k, t, i * 9 + 200, Hats.FIRE);
        }
        b.bright(false).skin(GRAIN);
        smoke(b, age - 0.1f, 26, 40, 60, 0x3A3436, 0.6f, 211);
    }

    static void tornado(Brush b, float t, Motion m) {
        float grow = smooth(part(t, 0, 0.5f)), a = grow * (1 - part(t, 2.4f, 3));
        int rows = 20;
        float h = 104 * grow;
        for (int i = 0; i < rows; i++) {
            float u0 = i / (float) rows, u1 = (i + 1) / (float) rows, r0 = 5 + 36 * (float) Math.pow(u0, 1.35), r1 = 5 + 36 * (float) Math.pow(u1, 1.35);
            float sx = 6 * u0 * sin(t * 210 - u0 * 190), sz = 6 * u0 * cos(t * 170 - u0 * 170), turn = t * (760 - 380 * u0) + i * 25;
            for (int layer = 0; layer < 2; layer++) {
                float k = layer == 0 ? 1 : 0.62f;
                b.push().move(sx, 0, sz).turnY(-turn * (layer == 0 ? 1 : 1.4f));
                int n = 14;
                for (int q = 0; q < n; q++) {
                    float a0 = 360f * q / n, a1 = 360f * (q + 1) / n, p = 0.16f + 0.5f * (float) Math.pow(0.5f + 0.5f * sin(a0 * 2 + i * 40), 2);
                    int c = alpha(mix(0xDDE6EE, 0x8E9AA6, rnd(i * 5 + q)), p * a * 0.8f);
                    b.quad(cos(a0) * r0 * k, u0 * h, sin(a0) * r0 * k, c, cos(a1) * r0 * k, u0 * h, sin(a1) * r0 * k, c, cos(a1) * r1 * k, u1 * h, sin(a1) * r1 * k, c, cos(a0) * r1 * k, u1 * h, sin(a0) * r1 * k, c);
                }
                b.pop();
            }
        }
        float old = b.fade(a);
        for (int i = 0; i < 46; i++) {
            float p = fract(t * rnd(i, 0.4f, 0.8f) + rnd(i * 3)), w = -t * 620 + i * 47 + p * 200, r = 9 + 38 * (float) Math.pow(p, 1.3) + 5 * rnd(i + 2);
            b.push().move(sin(w) * r, p * h, cos(w) * r).turnY(w).turnX(t * 380 + i * 30);
            b.cube(0, 0, 0, 1.6f + 3 * rnd(i + 8), new int[]{0x7FAF4F, 0x8A6A48, 0x9C9C9C, 0x5C8A3A, 0xB98048}[i % 5]);
            b.pop();
        }
        b.unfade(old);
        // the spirit is thrown out at the top
        float p = part(t, 0.3f, 2.1f), w = -t * 560, r = 8 + 30 * p, away = in(part(t, 1.7f, 2.3f)) * 130;
        b.push().move(sin(w * (1 - 0.3f * part(t, 1.7f, 2.3f))) * r + away, p * 98, cos(w) * r).turnY(w).turnX(t * 420);
        figure(b, 0xF2F6FA, 0.75f * (1 - part(t, 1.8f, 2.3f)), 0, 40);
        b.pop();
        smoke(b, t, 24, 46, 8, 0xC2B9A2, 0.5f, 231);
        smoke(b, t - 1, 24, 46, 8, 0xC2B9A2, 0.5f, 261);
    }

    static void ice(Brush b, float t, Motion m) {
        float grow = back(part(t, 0, 0.35f)), burst = t - 1.45f;
        b.bright(true);
        ground(b, FLAKE, 0.35f, 100 * out(t * 2), 0xBFE9FF, 1 - part(t, 1.9f, 2.5f));
        b.bright(false);
        if (burst < 0) {
            float shake = t > 1.15f ? 0.8f * wave(t, 17) : 0;
            b.push().move(shake, 0, 0);
            figure(b, 0x8FC7F0, 0.85f, 0, 40);
            b.skin(GEM);
            b.on(0, 0, 0, 21 * grow, 37 * grow, 15 * grow, 0x70BCE8FF);
            b.push().turnY(38);
            b.on(0, 0, 0, 16 * grow, 31 * grow, 16 * grow, 0x58D8F4FF);
            b.pop();
            for (int i = 0; i < 13; i++) {
                float a = i * 27.7f, r = 13 + 5 * rnd(i), k = back(part(t, 0.04f + 0.02f * i, 0.4f + 0.02f * i));
                if (k > 0.02f) Hats.crystal(b, sin(a) * r, 0, cos(a) * r, 5.5f * k, (13 + 21 * rnd(i + 4)) * k, 24 + 16 * rnd(i + 8), a, 0x9BDCFF, 0xF4FDFF);
            }
            // cracks shine before it breaks
            float crack = part(t, 1.0f, 1.45f);
            if (crack > 0) for (int i = 0; i < 6; i++) Hats.bolt(b, (rnd(i) - 0.5f) * 14, 4 + 30 * rnd(i + 3), 8, (rnd(i + 5) - 0.5f) * 20, 4 + 30 * rnd(i + 9), 8.2f, 4, 0.7f * crack, i + 70, 0xBFE9FF);
            b.pop();
        } else {
            float old = b.fade(1 - part(burst, 0.6f, 1.05f));
            b.skin(GEM);
            toss(b, burst, 54, 105, 105, 200, 301, (i, age) -> {
                b.turnX(age * 420 * rnd(i + 3)).turnZ(age * 360 * rnd(i + 9));
                float k = 2.5f + 5 * rnd(i + 5);
                b.taper(0, 0, 0, k * 0.7f, k * 0.5f, k * 1.7f, 0, 0, i % 3 == 0 ? 0xE8F6FFFF : 0xB09BDCFF);
            });
            b.unfade(old);
            b.glow(0, 18, 0, 150, 0xAEE2FF, 1.4f * (1 - part(burst, 0, 0.35f)));
            shock(b, burst / 0.6f, 88, 12, 0x9BDCFF);
            for (int i = 0; i < 20; i++) Hats.glint(b, sin(i * 137) * 60 * out(burst * 2) * rnd(i, 0.4f, 1), 8 + 46 * rnd(i + 6), cos(i * 137) * 60 * out(burst * 2) * rnd(i, 0.4f, 1), 9 * (1 - part(burst, 0.5f, 1)), t, i + 600, 0xFFFFFF);
        }
        b.push().move(0, 40, 0);
        float old = b.fade(1 - part(t, 2, 2.5f));
        Hats.snow(b, t, 26, 40, 20, 58, 0xFFFFFF, 321);
        b.unfade(old);
        b.pop().skin(GRAIN);
    }

    static void grave(Brush b, float t, Motion m) {
        float sink = in(part(t, 3.5f, 4)), mound = back(part(t, 0, 0.4f)), up = back(part(t, 0.3f, 0.75f)), shake = t < 0.75f ? 0.7f * wave(t, 15) : 0;
        b.push().move(0, -40 * sink, 0).skin(GRAIN);
        b.taper(0, 0, 9, 26, 38, 5 * mound, 19, 30, 0x6E4E33);
        b.taper(0, 0, 9, 21, 32, 5.6f * mound, 13, 22, 0x7E5B3C);
        // the stone
        b.push().move(shake, -36 * (1 - up), -13).turnX(-4).turnZ(2.5f);
        b.on(0, 0, 0, 27, 4, 9, 0x6F747C);
        b.on(0, 3, 0, 21, 24, 5.4f, 0x8D939C);
        b.on(0, 27, 0, 17, 3, 5.2f, 0x969CA6);
        b.on(0, 30, 0, 11, 2.2f, 5, 0xA0A6B0);
        b.on(-10.2f, 4, 1.2f, 3, 4, 4.4f, 0x5E8F48);
        b.on(6, 25.4f, 0.8f, 5, 2, 5.2f, 0x5E8F48);
        b.push().move(0, 17.5f, 2.95f);
        b.pic(RIP, 23, 23, 0x3A3E46);
        b.pop().pop();
        // flowers and a lantern
        for (int i = 0; i < 6; i++) {
            float k = back(part(t, 0.7f + i * 0.08f, 1.1f + i * 0.08f)), x = (i % 2 == 0 ? -1 : 1) * (11 + 2 * rnd(i)), z = -4 + i * 5.4f;
            if (k < 0.03f) continue;
            b.push().move(x, 0, z).size(k).turnZ(5 * wave(t + i * 0.3f, 0.4f));
            b.on(0, 0, 0, 0.9f, 7, 0.9f, 0x4FA046);
            b.cube(0, 7.6f, 0, 4, 1.6f, 1.6f, new int[]{0xE8364F, 0xFFFFFF, 0xFFD23C}[i % 3]).cube(0, 7.6f, 0, 1.6f, 1.6f, 4, new int[]{0xE8364F, 0xFFFFFF, 0xFFD23C}[i % 3]).cube(0, 8, 0, 1.6f, 0xFFDE59);
            b.pop();
        }
        b.pop();
        float old = b.fade(1 - part(t, 1, 1.4f));
        debris(b, t, 22, 60, 80, 3, 401, 0x6E4E33, 0x7E5B3C, 0x6F9A46);
        b.unfade(old);
        smoke(b, t, 18, 34, 10, 0xA89A84, 0.5f, 411);
        // a small ghost comes out and waves goodbye
        float g = part(t, 1.1f, 3.7f);
        if (g > 0 && g < 1) {
            float o = b.fade(Math.min(1, g * 5) * (1 - part(g, 0.75f, 1)));
            b.push().move(5 * sin(g * 700), -6 + 74 * smooth(g), 6).turnY(14 * sin(t * 160)).size(2.5f);
            Buddies.ghost(b, t, m);
            b.pop();
            b.unfade(o);
        }
    }

    /** The picture of a frog that flies apart in the sky, row by row from the top. */
    private static final String[] FACE = {".lll......lll.", "lwwwl....lwwwl", "gwkkgggggggkkg", "gwkkgggggggkkg", "gggggggggggggg", "gggggggggggggg", "gppggggggggppg", "gkggggggggggkg", "ggkkkkkkkkkkgg", "dbbbbbbbbbbbbd", ".dbbbbbbbbbbd.", "..dddddddddd.."};

    static void firework(Brush b, float t, Motion m) {
        float fly = 0.62f, y = 92, age = t - fly;
        b.bright(true).skin(SMOOTH);
        if (age < 0) {
            float h = y * out(t / fly * 0.8f) / out(0.8f);
            b.push().move(0, h, 0).turnY(t * 500);
            b.on(0, 0, 0, 3, 7, 3, 0xE8364F);
            b.taper(0, 7, 0, 4, 4, 3.4f, 0, 0, 0xFFFFFF);
            b.pop();
            for (int i = 0; i < 22; i++) {
                float q = fract(t * 4 + i / 22f);
                b.cube((rnd(i) - 0.5f) * 5 * q, Math.max(0, h - q * 34), (rnd(i + 8) - 0.5f) * 5 * q, 2.4f * (1 - q) + 0.3f, alpha(ramp(Hats.FIRE, q), 1 - q));
            }
            b.glow(0, h, 0, 40, 0xFFB04A, 0.8f);
        } else {
            float k = out(age * 1.9f), fall = Math.max(0, age - 1.1f), a = 1 - part(age, 1.5f, 2.3f);
            for (int r = 0; r < FACE.length; r++) for (int c = 0; c < 14; c++) {
                int col = switch (FACE[r].charAt(c)) {
                    case 'l' -> 0x9CFFBE;
                    case 'w' -> 0xFFFFFF;
                    case 'k' -> 0x1C4A2C;
                    case 'g' -> 0x3BE87A;
                    case 'p' -> 0xFF8FA8;
                    case 'b' -> 0xD9FFE4;
                    case 'd' -> 0x1FA55A;
                    default -> 0;
                };
                if (col == 0) continue;
                int i = r * 14 + c;
                float s = (3.4f - 1.3f * part(age, 0.4f, 2)) * (0.75f + 0.25f * wave(t + rnd(i) * 3, 5)), old = b.fade(a * (1 - part(fall, 0.3f + 0.6f * rnd(i), 0.6f + 0.6f * rnd(i))));
                b.cube((c - 6.5f) * 5.4f * k + (rnd(i) - 0.5f) * 10 * fall, y + (6 - r) * 5.4f * k - 26 * fall * fall, (rnd(i + 200) - 0.5f) * 3 * k, s, age < 0.12f ? 0xFFFFFF : col);
                b.unfade(old);
            }
            b.glow(0, y, 0, 210 * out(age * 6), 0x7DFFA8, 1.5f * (1 - part(age, 0, 0.5f)));
            ball(b, age - 0.5f, -62, 62, -10, 0xFFD23C, 501);
            ball(b, age - 0.75f, 64, 70, -14, 0xFF5F8F, 601);
            ball(b, age - 1.0f, 0, 44, -30, 0x5FB4FF, 701);
        }
        b.bright(false).skin(GRAIN);
    }

    private static void ball(Brush b, float t, float x, float y, float z, int color, int seed) {
        if (t <= 0 || t > 1.2f) return;
        float k = 30 * out(t * 1.7f), old = b.fade(1 - part(t, 0.55f, 1.2f));
        for (int i = 0; i < 46; i++) {
            float h = 1 - 2 * (i + 0.5f) / 46, w = i * 137.5f, r = (float) Math.sqrt(1 - h * h);
            for (int q = 0; q < 2; q++) {
                float f = k * (1 - q * 0.16f);
                b.cube(x + sin(w) * r * f, y + h * f - 16 * t * t, z + cos(w) * r * f, (2 - q * 0.8f) * (0.7f + 0.3f * wave(t + rnd(seed + i), 6)), q == 0 ? mix(color, 0xFFFFFF, 0.35f) : color);
            }
        }
        b.unfade(old);
        b.glow(x, y, z, 80, color, 1.2f * (1 - part(t, 0, 0.35f)));
    }

    static void jackpot(Brush b, float t, Motion m) {
        float a = 1 - part(t, 2.5f, 3);
        column(b, 18, 120, 0xFFC93A, a * Math.min(1, t * 5));
        shock(b, t / 0.6f, 74, 9, 0xFFD65C);
        // a giant coin turns above the place
        float s = back(part(t, 0.05f, 0.5f)) * (1 - in(part(t, 2.5f, 2.95f)));
        if (s > 0.01f) {
            b.push().move(0, 50 + 3 * wave(t, 0.5f), 0).turnY(t * 260);
            b.bright(true);
            for (int i = 0; i < 6; i++) {
                b.push().move(0, 0, (i - 2.5f) * 0.9f);
                b.pic(COIN, 30 * s, 30 * s, i == 0 || i == 5 ? 0xFFFFFF : 0xC98A1E);
                b.pop();
            }
            b.bright(false).pop();
            b.glow(0, 50, 0, 85 * s, 0xFFC02E, 0.8f);
        }
        float old = b.fade(a);
        b.bright(true);
        for (int wave = 0; wave < 2; wave++) {
            toss(b, t - wave * 0.45f, 34, 62, 150, 200, 801 + wave * 100, (i, age) -> {
                b.turnY(age * 500 + i * 40);
                b.move(0, 1.6f, 0);
                b.thick(i % 4 == 0 ? COIN : i % 4 == 1 ? INGOT : i % 4 == 2 ? EMERALD : DIAMOND, i % 4 == 1 ? 7 : 5.4f, 1.2f, 0xFFFFFF);
            });
        }
        for (int i = 0; i < 16; i++) {
            float p = part(t, 0.3f + 0.4f * rnd(i), 2.2f + 0.7f * rnd(i + 3)), w = i * 137.5f, r = 14 + 34 * rnd(i + 9);
            if (p <= 0 || p >= 1) continue;
            b.push().move(sin(w + 40 * p) * r + 5 * sin(p * 900), 96 * (1 - p) + 1, cos(w) * r).turnY(p * 500 + i * 30).turnX(60 * sin(p * 900 + i * 50));
            b.pic(MONEY, 12, 7, 0xFFFFFF);
            b.pop();
        }
        b.bright(false);
        b.unfade(old);
        for (int i = 0; i < 12; i++) Hats.glint(b, sin(i * 137) * 40 * rnd(i, 0.3f, 1), 6 + 70 * rnd(i + 5), cos(i * 137) * 40 * rnd(i, 0.3f, 1), 10 * a, t * 1.6f, i + 900, 0xFFFFFF);
    }

    static void confetti(Brush b, float t, Motion m) {
        int[] c = {0xFF4D6D, 0xFFD23C, 0x43E07B, 0x4AA8FF, 0xB07BFF, 0xFF8A3C, 0x3FE6E0};
        b.skin(SMOOTH).bright(true);
        for (int i = 0; i < 150; i++) {
            float w = rnd(i * 3) * 360, k = 1 - (float) Math.exp(-3.4f * t), r = rnd(i, 8, 68) * k, top = rnd(i * 5, 30, 118) * k, y = top - 24 * t * t * rnd(i + 7, 0.5f, 1), land = Math.max(0.5f, y);
            float old = b.fade(1 - part(t, 2.1f, 2.75f)), flat = y < 0.5f ? 0 : 1;
            b.push().move(sin(w) * r + 3 * wave(t + rnd(i), 0.8f) * flat, land, cos(w) * r).turnY(w + t * 200 * flat).turnX((t * 520 * rnd(i + 11, 0.5f, 1) + i * 30) * flat).turnZ(i * 50 * flat);
            b.cube(0, 0, 0, 2.6f, 0.2f, 1.7f, c[i % 7]);
            b.pop();
            b.unfade(old);
        }
        // paper streamers
        for (int i = 0; i < 9; i++) {
            float w = i * 40 + 10, k = out(t * 1.8f), old = b.fade(1 - part(t, 1.9f, 2.5f));
            float px = 0, py = 4, pz = 0;
            for (int j = 1; j <= 12; j++) {
                float u = j / 12f * k, r = 58 * u, y = 4 + 150 * u * (1 - 0.72f * u) - 26 * t * t * u, x = sin(w + 14 * sin(j * 80 + t * 300)) * r, z = cos(w + 14 * sin(j * 80 + t * 300)) * r;
                y = Math.max(0.6f, y);
                b.bar(px, py, pz, x, y, z, 0.9f, j % 2 == 0 ? c[i % 7] : mix(c[i % 7], 0xFFFFFF, 0.45f));
                px = x;
                py = y;
                pz = z;
            }
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        b.glow(0, 14, 0, 130, 0xFFFFFF, 1.3f * (1 - part(t, 0, 0.3f)));
        shock(b, t / 0.5f, 60, 7, 0xFFFFFF);
    }

    /** It rains frogs, and all of them hop away. */
    static void frogs(Brush b, float t, Motion m) {
        int[][] c = {{0x4ADE80, 0x1FA55A, 0x8CF7B2}, {0xFFC24A, 0xC47A18, 0xFFE08A}, {0x5FB4FF, 0x2A6FC4, 0xA6D6FF}, {0xFF7FA6, 0xC43F6E, 0xFFB3CC}, {0xB07BFF, 0x6F3FC4, 0xD6B8FF}};
        for (int i = 0; i < 15; i++) {
            float start = 0.06f + i * 0.085f, land = start + 0.36f, age = t - land, w = i * 137.5f, r = i == 0 ? 0 : 12 + 24 * rnd(i + 4), s = i == 0 ? 2.8f : 1.2f + 0.8f * rnd(i);
            if (t < start) continue;
            float p = part(t, start, land), y = 120 * (1 - p * p), q = age < 0 ? 0.2f : -0.5f * (float) (Math.exp(-8 * age) * Math.cos(20 * age));
            // hops: every half a second a bit further out
            float beat = Math.max(0, age - 0.45f - 0.2f * rnd(i + 8)) / 0.46f, hop = (float) Math.floor(beat) + smooth(fract(beat) * 1.3f), jump = hill(fract(beat) * 1.3f) * 13;
            if (age > 0) y = beat > 0 ? jump : 0;
            float a = 1 - part(t, 2.7f, 3.3f), old = b.fade(a);
            b.push().turnY(w).move(0, y, r + hop * 13).size(s / (1 + q * 0.6f), s * (1 + q), s / (1 + q * 0.6f));
            int[] k = c[i % 5];
            Hats.frog(b, t + i, i, 0, k[0], k[1], k[2]);
            b.pop();
            b.unfade(old);
            b.push().turnY(w).move(0, 0, r);
            shock(b, age / 0.35f, 9 + 8 * s, 4, k[2]);
            b.pop();
        }
    }
}
