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
            b.ball(0, 0, 0, 10.5f * s, 0x010003);
            b.push().turnX(20 + 6 * wave(t, 0.3f)).turnZ(12);
            for (int i = 0; i < 3; i++) {
                b.push().turnY(-t * (330 - i * 70) + i * 60).move(0, (i - 1) * 0.6f, 0);
                b.flat(SWIRL, 0, (84 - i * 16) * s, i == 0 ? 0x9A5CFF : i == 1 ? 0xFFC38A : 0xFFFFFF);
                b.pop();
            }
            b.hoop(32, 0, 14.5f * s, 0.55f * s, 0xFFEFD8);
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
            b.ball(0, 0, 0, 10.5f, 9.6f, 10, 0x3B2A26, 0x4A332C, 0x43302A, 0x523A31, 0x3B2A26, 0x4A332C, 0x43302A, 0x3B2A26);
            for (int i = 0; i < 9; i++) b.push().turnY(i * 137).turnX(-70 + i * 17).move(0, 0, 9.4f).ball(0, 0, 0, 3 + 1.6f * rnd(i), 3 + 1.6f * rnd(i), 1.1f, 0x2A1D1A).pop();
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 12; i++) b.push().turnY(i * 97).turnX(-60 + i * 11).move(0, 0, 9.7f).ball(0, 0, 0, 1.1f + 1.4f * rnd(i + 7), 1.1f, 0.8f, i % 2 == 0 ? 0xFF7A1E : 0xFFB03A).pop();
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
            b.can(0, 0, 0, 1.7f, 7, 0xE8364F);
            b.lathe(12, false, new float[]{1.75f, 2.2f, 1.75f, 3.6f}, 0xFFFFFF);
            b.cone(0, 7, 0, 2.3f, 3.6f, 0, 0xFFFFFF);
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

    /** A thick golden coin with a frog on both sides. */
    private static void coin(Brush b, float r) {
        b.push().size(r / 10).turnX(90).skin(METAL).bright(true);
        b.lathe(32, false, new float[]{0, -0.9f, 7.6f, -0.9f, 8, -1.5f, 9.6f, -1.5f, 10, -1.1f, 10, 1.1f, 9.6f, 1.5f, 8, 1.5f, 7.6f, 0.9f, 0, 0.9f},
                0xFFC93A, 0xC98A1E, 0xFFE28A, 0xE8A82A, 0xD9962A, 0xE8A82A, 0xFFE28A, 0xC98A1E, 0xFFC93A);
        b.pop();
        for (int s = 0; s < 2; s++) {
            b.push().turnY(s * 180).move(0, 0, r * 0.12f);
            b.pic(FROG, r, r * 0.86f, 0xFFE9B0);
            b.pop();
        }
        b.bright(false).skin(GRAIN);
    }

    static void jackpot(Brush b, float t, Motion m) {
        float a = 1 - part(t, 2.5f, 3);
        column(b, 18, 120, 0xFFC93A, a * Math.min(1, t * 5));
        shock(b, t / 0.6f, 74, 9, 0xFFD65C);
        // a giant coin turns above the place
        float s = back(part(t, 0.05f, 0.5f)) * (1 - in(part(t, 2.5f, 2.95f)));
        if (s > 0.01f) {
            b.push().move(0, 50 + 3 * wave(t, 0.5f), 0).turnY(t * 260);
            coin(b, 15 * s);
            b.pop();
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
            float start = 0.06f + i * 0.085f, land = start + 0.36f, age = t - land, w = 45 + i * 137.5f % 360 * 0.75f, r = i == 0 ? 0 : 12 + 24 * rnd(i + 4), s = i == 0 ? 2.8f : 1.2f + 0.8f * rnd(i);
            if (t < start) continue;
            float p = part(t, start, land), y = 120 * (1 - p * p), q = age < 0 ? 0.2f : -0.5f * (float) (Math.exp(-8 * age) * Math.cos(20 * age));
            // hops: every half a second a bit further out, but not through the winner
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

    // ---------- new in 3.2 ----------

    /** A giant anvil. The spirit is flat afterwards. */
    static void anvil(Brush b, float t, Motion m) {
        float land = 0.42f, age = t - land, p = Math.min(1, t / land), gone = part(t, 2.1f, 2.6f);
        if (age < 0) {
            ground(b, SOFT, 0.35f, 18 + 40 * p, 0x000000, p * 0.85f);
            // it looks up
            figure(b, 0xBFE6FF, 0.6f, 0, 40);
        }
        ground(b, BURNT, 0.3f, 78 * out(age * 6), 0xFFFFFF, age > 0 ? 1 - gone : 0);
        float y = age < 0 ? 230 * (1 - p * p) : 9 * hill(part(age, 0.04f, 0.26f)) + 2 * hill(part(age, 0.27f, 0.38f)), old = b.fade(1 - gone);
        b.push().move(0, y, 0).turnY(18).turnZ(age < 0 ? 6 * (1 - p) : 5 * (float) (Math.exp(-7 * age) * Math.sin(26 * age))).skin(METAL);
        int c = 0x4C515C, l = 0x6B7280, d = 0x363A43;
        b.taper(0, 0, 0, 30, 24, 5, 26, 20, c);
        b.taper(0, 5, 0, 22, 16, 4, 13, 11, d);
        b.on(0, 9, 0, 13, 7, 11, c);
        b.taper(0, 16, 0, 13, 11, 3, 22, 14, d);
        b.on(0, 19, 0, 34, 10, 17, l);
        b.on(0, 29, 0, 33, 0.8f, 16, 0x8E96A5);
        b.push().move(17, 24.5f, 0).turnZ(-90).size(1, 1, 1.25f).cone(0, 0, 0, 4.6f, 13, 0.6f, l).pop();
        b.on(-19.5f, 21, 0, 6, 7.5f, 13, l);
        // a skull was painted on it
        b.bright(true);
        for (int s = 0; s < 2; s++) b.push().turnY(s * 180).move(0, 24, 8.7f).pic(SKULL, 9, 9, 0xE9EDF3).pop();
        b.bright(false).pop();
        b.unfade(old);
        // the flat spirit peeps out on both sides
        if (age > 0) for (int s = -1; s <= 1; s += 2) b.push().move(s * (17 + 3 * out(age * 8)), 0.9f, 3).turnY(s * 14).bright(true).skin(SMOOTH).cube(0, 0, 0, 13, 0.5f, 7, alpha(0xBFE6FF, 0.75f * (1 - gone))).bright(false).skin(GRAIN).pop();
        shock(b, age / 0.5f, 92, 15, 0xE6EDF7);
        shock(b, (age - 0.08f) / 0.55f, 64, 8, 0xFFD9A0);
        smoke(b, age, 28, 56, 16, 0xB9AE98, 0.62f, 15);
        old = b.fade(1 - part(age, 1, 1.4f));
        debris(b, age, 38, 96, 90, 4, 71, 0x8A6A48, 0x6F9A46, 0x7A5A3A, 0x9A9A9A);
        b.unfade(old);
        if (age > 0 && age < 0.2f) b.glow(0, 8, 0, 120, 0xFFF1CF, 1 - age / 0.2f);
        // small stars go around where the head was
        old = b.fade(Math.min(1, part(age, 0.3f, 0.5f)) * (1 - gone));
        b.bright(true);
        for (int i = 0; i < 5; i++) b.push().turnY(i * 72 + t * 210).move(0, 38 + 1.5f * wave(t + i * 0.2f, 1), 13).turnY(-t * 210 - i * 72 + t * 160).thick(STAR, 6, 0.9f, 0xFFD84A).pop();
        b.bright(false);
        b.unfade(old);
    }

    /** A shark jumps out of the ground as if it was water. */
    static void shark(Brush b, float t, Motion m) {
        // it jumps past the winner, not into their face
        b.push().turnY(72);
        float wet = part(t, 0.05f, 0.4f) * (1 - part(t, 2.35f, 2.9f));
        // a pool opens
        if (wet > 0) {
            b.push().turnY(t * 40).flat(SWIRL, 0.35f, 100 * out(wet), 0x3FA8E8);
            b.pop();
            b.bright(true).disc(36, 0.45f, 0, alpha(0x1B6FB8, 0.75f * wet), 44 * out(wet), alpha(0x2C93D8, 0.6f * wet));
            for (int i = 0; i < 3; i++) {
                float p = fract(t * 0.9f + i / 3f);
                b.disc(36, 0.6f, 20 + p * 26, 0x01BFEFFF, 22 + p * 27, alpha(0xD8F6FF, 0.8f * hill(p) * wet));
            }
            b.bright(false);
        }
        // first only the fin goes around
        float round = part(t, 0.1f, 0.85f);
        int c = 0x5F7C94, belly = 0xEAF2F6, dark = 0x48637A;
        if (round > 0 && round < 1) {
            float a = 200 - round * 330;
            b.push().turnY(a).move(0, -5 + 5 * hill(round) * 2, 26).turnY(-90).skin(SMOOTH);
            fin(b, 11, 13, c);
            b.pop();
        }
        float up = part(t, 0.8f, 2.05f);
        if (up > 0 && up < 1) {
            // a big arc from behind to the front, over the spirit
            float a = -78 + 196 * smooth(up), x = 40 * sin(a - 20), y = -26 + 66 * (float) Math.sqrt(Math.max(0, cos(a - 20) + 0.36f)), bite = part(up, 0.3f, 0.5f), open = up < 0.42f ? 34 * smooth(part(up, 0.1f, 0.32f)) : 34 * (1 - out(part(up, 0.42f, 0.48f)));
            b.push().move(0, y, x).turnX(a - 34).size(3.4f).skin(SMOOTH);
            // body from the neck to the tail
            float s = 9 * wave(t, 1.6f);
            b.push().turnX(-90);
            b.pipe(14, new float[]{0, -3.4f, 0.2f, 3.1f, 0, 0, 0, 3.5f, 0, 5, 0, 3, 0.06f * s, 9.5f, 0, 1.9f, 0.16f * s, 13.5f, 0, 0.85f, 0.24f * s, 15.5f, 0, 0.5f}, c, c, c, dark, dark);
            b.pop();
            b.ball(0, -1, -2, 2.7f, 2.9f, 6, belly);
            b.push().move(0, 2.6f, -1.6f).turnY(180).size(0.34f);
            fin(b, 10, 11, dark);
            b.pop();
            b.push().move(0.24f * s, 0, -15.3f).turnY(s * 1.6f);
            for (int k = -1; k <= 1; k += 2) b.push().turnX(k > 0 ? 32 : 148).turnX(-90).size(0.35f, 1, 1).lathe(6, true, new float[]{1.7f, 0, 1.2f, 3, 0, 6.2f}, dark).pop();
            b.pop();
            for (int k = -1; k <= 1; k += 2) b.push().move(k * 2.6f, -1.2f, 0.4f).turnZ(-k * 122).turnX(-24).size(1, 1, 0.3f).lathe(6, true, new float[]{1.7f, 0, 1.2f, 2.6f, 0, 5.4f}, dark).pop();
            // upper half of the head with teeth
            b.push().move(0, 0.4f, 3).turnX(-open * 0.6f);
            b.push().turnX(90).size(1, 1, 0.72f);
            b.lathe(14, true, new float[]{3.3f, -0.6f, 3, 2, 2, 4.4f, 0.8f, 5.8f, 0, 6.1f}, c).pop();
            for (int k = -5; k <= 5; k++) b.push().move(sin(k * 17) * 2.5f, -0.9f, cos(k * 17) * 3.2f + 0.6f).turnX(180).cone(0, 0, 0, 0.42f, 1.2f, 0, 0xFFFFFF).pop();
            for (int k = -1; k <= 1; k += 2) {
                b.ball(k * 2.15f, 1.1f, 2.3f, 0.42f, 0.5f, 0.5f, 0x0E1014);
                b.bright(true).cube(k * 2.45f, 1.35f, 2.55f, 0.2f, 0.22f, 0.22f, 0xFFFFFF).bright(false);
            }
            b.pop();
            // lower jaw
            b.push().move(0, -0.9f, 2.6f).turnX(open);
            b.push().turnX(90).size(1, 1, 0.4f).lathe(14, true, new float[]{2.9f, -0.6f, 2.6f, 1.8f, 1.7f, 3.8f, 0, 5}, belly).pop();
            b.ball(0, 0.5f, 1.4f, 1.9f, 0.4f, 2.6f, 0xD24A5E);
            for (int k = -4; k <= 4; k++) b.push().move(sin(k * 19) * 2.1f, 0.5f, cos(k * 19) * 2.9f + 0.6f).cone(0, 0, 0, 0.36f, 1, 0, 0xFFFFFF).pop();
            b.pop().pop();
        }
        float eaten = part(t, 1.28f, 1.36f);
        figure(b, 0xBFE9FF, 0.7f * part(t, 0, 0.12f) * (1 - eaten), 0, 40);
        splash(b, t - 0.8f, 0, -26);
        splash(b, t - 1.86f, 0, 30);
        if (t > 1.3f && t < 1.5f) b.glow(0, 20, 0, 90, 0xFFFFFF, 0.8f * (1 - part(t, 1.3f, 1.5f)));
        b.skin(GRAIN);
        b.pop();
    }

    /** A fin that points up, its edge looks to +z. */
    private static void fin(Brush b, float w, float h, int color) {
        b.push().size(0.24f, 1, 1).lathe(8, true, new float[]{w * 0.5f, 0, w * 0.44f, h * 0.35f, w * 0.26f, h * 0.75f, 0, h}, color, color, mix(color, 0xFFFFFF, 0.12f)).pop();
    }

    private static void splash(Brush b, float t, float x, float z) {
        if (t <= 0 || t > 1) return;
        b.push().move(x, 0, z).bright(true).skin(SMOOTH);
        for (int i = 0; i < 34; i++) {
            float a = i * 137.5f, v = rnd(i + 3, 14, 46), u = rnd(i + 9, 50, 120), y = u * t - 150 * t * t;
            if (y < 0) continue;
            b.ball(sin(a) * v * t, y, cos(a) * v * t, rnd(i, 0.8f, 2.4f) * (1 - t * 0.5f), alpha(i % 3 == 0 ? 0xFFFFFF : 0x8FDCFF, 0.9f * (1 - t)));
        }
        for (int i = 0; i < 2; i++) {
            float p = part(t, i * 0.1f, 0.7f + i * 0.2f);
            if (p > 0 && p < 1) b.tube(24, 0.4f, 6 + 26 * out(p), alpha(0xBFF0FF, 0.7f * (1 - p)), 0.4f + 16 * hill(p), 9 + 30 * out(p), 0x01BFF0FF);
        }
        b.bright(false).skin(GRAIN).pop();
    }

    /** The spirit turns to dust, and the wind takes it. */
    static void dust(Brush b, float t, Motion m) {
        float[][] parts = {{-4, 0, -2, 4, 12, 4}, {0, 0, -2, 4, 12, 4}, {-4, 12, -2, 8, 12, 4}, {-8, 12, -2, 4, 12, 4}, {4, 12, -2, 4, 12, 4}, {-4, 24, -4, 8, 8, 8}};
        int[] c = {0xE6A15C, 0xC97B3A, 0xF2C48A, 0x9A5A2A, 0xFFE0B0};
        b.bright(true).skin(SMOOTH);
        int n = 0;
        for (float[] q : parts) for (int y = 0; y < q[4] / 2; y++) for (int x = 0; x < q[3] / 2; x++) for (int z = 0; z < q[5] / 2; z++) {
            boolean inside = q[3] > 4 && x > 0 && x < q[3] / 2 - 1 && z > 0 && z < q[5] / 2 - 1 && y > 0 && y < q[4] / 2 - 1;
            n++;
            if (inside) continue;
            float px = q[0] + x * 2 + 1, py = q[1] + y * 2 + 1, pz = q[2] + z * 2 + 1;
            // it starts at one hand and runs through the body
            float start = 0.25f + (px + 8) * 0.045f + (32 - py) * 0.012f + 0.22f * rnd(n * 7), age = t - start, p = clamp(age / 1.25f);
            if (p >= 1) continue;
            float s = 2 * (1 - 0.8f * p), k = p * p, w = 9 * p * wave(t * 0.9f + n * 0.13f, 0.8f);
            int color = c[(int) (rnd(n * 3) * 5)];
            if (age > 0) color = mix(color, 0xFFF3D0, Math.max(0, 1 - age * 5));
            b.push().move(px + 58 * k + w * 0.4f, py + 26 * p * (0.4f + rnd(n)) - 6 * k + w * 0.5f, pz - 16 * k * (rnd(n + 5) - 0.3f) + w);
            if (age > 0) b.turnX(age * 200 * rnd(n + 1)).turnY(age * 260);
            b.cube(0, 0, 0, s, alpha(color, 0.92f * (1 - k)));
            b.pop();
        }
        b.bright(false).skin(GRAIN);
        // a soft wind
        for (int i = 0; i < 5; i++) {
            float p = part(t, 0.35f + i * 0.2f, 1.25f + i * 0.22f);
            if (p <= 0 || p >= 1) continue;
            b.light(true);
            for (int k = 0; k < 10; k++) {
                float u0 = p * 1.5f - k * 0.05f, u1 = u0 - 0.05f, a = 0.4f * hill(p) * (1 - k / 10f);
                if (u1 < 0) break;
                float y = 6 + i * 7;
                b.quad(-30 + 90 * u0, y + 3 * sin(u0 * 500 + i * 60), 4 - i * 2, alpha(0xFFE2B8, a), -30 + 90 * u1, y + 3 * sin(u1 * 500 + i * 60), 4 - i * 2, alpha(0xFFE2B8, a * 0.9f), -30 + 90 * u1, y + 1 + 3 * sin(u1 * 500 + i * 60), 4 - i * 2, 0x01FFE2B8, -30 + 90 * u0, y + 1 + 3 * sin(u0 * 500 + i * 60), 4 - i * 2, 0x01FFE2B8);
            }
            b.light(false);
        }
        b.glow(0, 18, 0, 60, 0xFFB45A, 0.55f * hill(part(t, 0.1f, 1.3f)));
    }

    /** Death comes with its scythe and takes the soul along. */
    static void reaper(Brush b, float t, Motion m) {
        float come = out(part(t, 0, 0.55f)), go = in(part(t, 2.5f, 3.1f)), swing = part(t, 0.95f, 1.2f), a = come * (1 - go);
        int cloth = 0x1C1826, edge = 0x2C2638, c = 0x7DF5C8;
        ground(b, SWIRL, 0.3f, 86 * come, 0x2A7A66, a);
        if (a > 0.02f) {
            float old = b.fade(a);
            b.push().move(-4, 7 + 14 * (1 - come) + 26 * go + 1.6f * wave(t, 0.5f), -23).turnY(8).size(1.5f).skin(FUR);
            // the robe: torn at the bottom, hollow under the hood
            b.lathe(16, true, new float[]{8.4f, -2, 7.4f, 4, 5.6f, 14, 4.6f, 21, 3.4f, 24}, cloth, cloth, edge, cloth);
            for (int i = 0; i < 12; i++) b.push().turnY(i * 30).move(0, -1, 7.9f).turnX(14 + 9 * wave(t + i * 0.27f, 0.7f)).turnX(180).size(1, 1, 0.3f).cone(0, 0, 0, 1.9f, 5 + 3 * rnd(i), 0, cloth).pop();
            b.push().move(0, 27, 0.6f);
            b.lathe(16, 2, 14, true, new float[]{3.6f, -3.6f, 5, -1.6f, 5.2f, 1.6f, 4, 4.4f, 1.4f, 6.4f, 0, 7}, cloth, edge, cloth, cloth, cloth);
            b.pipe(8, new float[]{0, 5.4f, -1.6f, 1.6f, 0, 7.4f, -3.6f, 1, 0, 7.6f, -5.6f, 0}, cloth);
            b.skin(SMOOTH).ball(0, 0, 0, 3.5f, 4, 3.4f, 0x0A080F);
            b.ball(0, 0.4f, 1.5f, 2.6f, 2.7f, 2.2f, 0xEDE6D2);
            for (int s = -1; s <= 1; s += 2) {
                b.ball(s * 1.05f, 0.7f, 3.3f, 0.82f, 0.9f, 0.5f, 0x0A080F);
                b.bright(true).ball(s * 1.05f, 0.7f, 3.65f, 0.36f, c).bright(false);
                b.glow(s * 1.05f, 0.7f, 4, 5, c, 0.9f);
            }
            b.ball(0, -0.3f, 3.6f, 0.3f, 0.5f, 0.2f, 0x0A080F);
            for (int i = -2; i <= 2; i++) b.cube(i * 0.6f, -1.6f, 3.1f - Math.abs(i) * 0.12f, 0.5f, 0.9f, 0.4f, 0xFFF9EA);
            b.pop();
            // the scythe: it goes back and then cuts from right to left
            float ang = swing <= 0 ? 58 * smooth(part(t, 0.45f, 0.9f)) : 58 - 190 * out(swing) + 40 * smooth(part(t, 1.5f, 2.1f));
            b.push().move(0, 17, 2).turnY(ang).move(0, 0, 7.5f);
            b.skin(FUR);
            for (int s = -1; s <= 1; s += 2) b.pipe(8, new float[]{s * 4, 3, -8, 1.9f, s * 3.4f, 0.6f, -3.4f, 1.8f, s * 1.4f, s * 1.6f, 0, 1.5f}, cloth);
            b.turnX(64).skin(WOOD).pipe(8, new float[]{0, -11, 0.4f, 0.55f, 0, -4, -0.4f, 0.6f, 0, 4, 0.2f, 0.6f, 0, 17, 0, 0.55f}, 0x5A3E2A);
            b.skin(METAL).can(0, 15.4f, 0, 0.95f, 1.6f, 0x8A93A5);
            b.push().move(0, 16.4f, 0).turnY(-90).size(1, 1, 0.22f).skin(METAL);
            b.pipe(8, new float[]{0, 0, 0, 1.9f, 4, 1, 0, 2, 8.4f, 0.6f, 0, 1.7f, 12.4f, -1.6f, 0, 1.1f, 15.4f, -5, 0, 0}, 0xC9D2E0, 0xDCE4F0, 0xEFF5FF);
            b.pop().pop().pop();
            b.unfade(old);
        }
        // the cut
        if (swing > 0) cutFlat(b, t - 0.95f, c);
        // the soul leaves the body and follows
        float free = part(t, 1.12f, 2.6f);
        figure(b, mix(0xBFE6FF, 0x5A6478, part(t, 1, 1.4f)), 0.6f * (1 - part(t, 1.15f, 1.9f)) * part(t, 0, 0.15f), 0, 40);
        if (free > 0 && free < 1) {
            float old = b.fade(hill(Math.min(1, free * 1.04f)) * 1.3f > 1 ? 1 : hill(free) * 1.3f);
            b.push().move(-9 * free + 4 * wave(t, 0.7f), 16 + 36 * smooth(free), -20 * smooth(free)).size(1.7f * (1 - 0.35f * free));
            Buddies.ghost(b, t, m);
            b.pop();
            b.unfade(old);
        }
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 40; i++) {
            float p = fract(t * rnd(i, 0.4f, 0.8f) + rnd(i + 7)), w = i * 137.5f + p * 100, r = 34 * (1 - p * 0.6f) * (0.4f + 0.6f * rnd(i + 3)), old = b.fade(hill(p) * a);
            b.cube(sin(w) * r, p * 46, cos(w) * r - 4, 1.1f, i % 2 == 0 ? c : 0x2C6A5A);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        shock(b, (t - 1.05f) / 0.55f, 62, 6, c);
        b.glow(0, 20, 6, 80, c, 0.7f * hill(part(t, 0.98f, 1.35f)));
    }

    /** A cut that lies flat, from the right to the left. */
    private static void cutFlat(Brush b, float t, int color) {
        float draw = out(part(t, 0, 0.18f)), a = 1 - part(t, 0.2f, 0.6f);
        if (a <= 0) return;
        int none = 0x01000000 | color;
        b.push().move(0, 19, -20).turnZ(-7).bright(true);
        for (int i = 0; i < 24; i++) {
            float u0 = i / 24f, u1 = (i + 1) / 24f;
            if (u0 > draw) break;
            float a0 = 80 - 160 * u0, a1 = 80 - 160 * u1, w0 = 9 * hill(u0), w1 = 9 * hill(u1), r = 36;
            for (int k = 0; k < 2; k++) {
                b.light(k == 1);
                float g = k == 0 ? 0.3f : 1.3f;
                int in = k == 0 ? alpha(0xFFFFFF, a) : alpha(color, 0.8f * a), out = k == 0 ? alpha(0xD8FFF0, a) : none;
                b.quad(sin(a0) * r, 0, cos(a0) * r, in, sin(a1) * r, 0, cos(a1) * r, in, sin(a1) * (r - w1 * g), 0, cos(a1) * (r - w1 * g), out, sin(a0) * (r - w0 * g), 0, cos(a0) * (r - w0 * g), out);
            }
        }
        b.light(false).bright(false).pop();
    }

    /** A cherry tree grows within a second and loses all its petals. */
    static void tree(Brush b, float t, Motion m) {
        float grow = back(part(t, 0.1f, 0.9f)), fall = part(t, 2.4f, 3.3f), old = b.fade(1 - fall);
        ground(b, LILY, 0.3f, 60 * out(t * 2.5f), 0x9FDB8A, 1 - fall);
        figure(b, 0xFFD9E6, 0.7f * (1 - part(t, 0.15f, 0.7f)), 0, 40);
        if (grow > 0) {
            b.push().size(0.4f + 0.6f * grow, grow, 0.4f + 0.6f * grow).turnZ(1.6f * wave(t, 0.4f)).skin(WOOD);
            int bark = 0x5E3F36, light = 0x7A564A;
            b.pipe(10, new float[]{0, 0, 0, 5.6f, 0.6f, 5, 0, 3.7f, -1, 17, 0.5f, 3, 1.4f, 29, -0.6f, 2.4f, 0.4f, 40, 0, 1.4f}, bark, light, bark);
            for (int i = 0; i < 5; i++) b.push().turnY(i * 72 + 20).pipe(6, new float[]{0, 2.6f, 2.4f, 1.7f, 0, 1, 6, 1.2f, 0, 0, 10, 0}, bark).pop();
            float[][] arm = {{30, 21, 17, 15}, {150, 25, 19, 14}, {265, 19, 18, 13}, {210, 31, 13, 11}, {80, 32, 13, 12}};
            for (float[] q : arm) b.push().turnY(q[0]).pipe(8, new float[]{0, q[1], 1, 1.9f, 0, q[1] + 5, q[2] * 0.55f, 1.4f, 0, q[1] + q[3] * 0.8f, q[2], 0.7f}, bark, light).pop();
            // clouds of blossoms
            b.skin(FUR);
            float open = back(part(t, 0.5f, 1.15f));
            int[] c = {0xFFB7D3, 0xFFC9DF, 0xFFA3C6, 0xFFDCEA};
            for (int i = 0; i < 19; i++) {
                float a, r, y, s;
                if (i < 5) {
                    a = arm[i][0];
                    r = arm[i][2];
                    y = arm[i][1] + arm[i][3] * 0.9f;
                    s = 9;
                } else {
                    a = i * 137.5f;
                    r = 17 * (float) Math.sqrt(rnd(i));
                    y = 40 + 9 * rnd(i + 3) - r * 0.32f;
                    s = 6 + 4 * rnd(i + 7);
                }
                b.ball(sin(a) * r, y + 0.5f * wave(t + i * 0.3f, 0.6f), cos(a) * r, s * open, s * 0.8f * open, s * open, mix(c[i % 4], 0xE07AA6, 0.45f), c[i % 4], mix(c[i % 4], 0xFFFFFF, 0.25f));
            }
            b.pop();
        }
        b.unfade(old);
        b.bright(true);
        for (int i = 0; i < 90; i++) {
            float start = 0.8f + 2 * rnd(i), age = t - start, p = age / 1.15f;
            if (p <= 0 || p >= 1) continue;
            float a = i * 137.5f, r = 26 * (float) Math.sqrt(rnd(i + 4)) + 14 * p, k = 2.2f + 1.6f * rnd(i + 5), gone = b.fade(Math.min(1, (1 - p) * 4) * (1 - part(t, 3.1f, 3.4f)));
            b.push().move(sin(a) * r + 12 * p, Math.max(0.5f, 42 - 46 * p * (0.8f + 0.4f * rnd(i + 8))), cos(a) * r).turnY(a + age * 170).turnX(age * 260 + i * 40).turnZ(i * 60);
            b.pic(PETAL, k, k, i % 3 == 0 ? 0xFF8FB8 : i % 3 == 1 ? 0xFFC4DA : 0xFFE9F1);
            b.pop();
            b.unfade(gone);
        }
        b.bright(false);
        smoke(b, t - 0.1f, 12, 26, 6, 0xBFA58A, 0.5f, 33);
        shock(b, (t - 0.55f) / 0.7f, 58, 6, 0xFFB7D3);
        b.skin(GRAIN);
    }

    static void tnt(Brush b, float t, Motion m) {
        float land = 0.38f, bang = 1.45f, age = t - bang, p = Math.min(1, t / land);
        if (age < 0) {
            float on = t - land, y = on < 0 ? 120 * (1 - p * p) : 10 * hill(part(on, 0, 0.22f)) + 3 * hill(part(on, 0.22f, 0.34f));
            // it blinks faster and faster and swells
            boolean white = on > 0 && fract(on * on * 5.5f + on * 2) < 0.42f;
            float s = 1 + 0.32f * in(part(t, 1.2f, bang)), q = on < 0 ? 0 : -0.16f * hill(part(on, 0, 0.1f));
            ground(b, SOFT, 0.35f, 46, 0x000000, 0.7f * p);
            b.push().move(0, y, 0).turnY(24).size(s * (1 - q), s * (1 + q), s * (1 - q));
            b.bright(white).skin(white ? SMOOTH : GRAIN);
            int red = white ? 0xFFFFFF : 0xD6362E, paper = white ? 0xFFFFFF : 0xF2EBDD;
            for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) b.can(x * 7.4f - 7.4f, 0, z * 7.4f - 7.4f, 3.6f, 22, red).can(x * 7.4f - 7.4f, 22, z * 7.4f - 7.4f, 2.9f, 0.5f, mix(red, 0xFFFFFF, 0.3f));
            b.box(-11.6f, 7, -11.6f, 23.2f, 8, 23.2f, paper);
            if (!white) {
                b.skin(SMOOTH);
                for (int i = 0; i < 4; i++) {
                    b.push().turnY(i * 90).move(0, 11, 11.8f);
                    letters(b, "TNT", 1.05f, 0.35f, 0x26222A);
                    b.pop();
                }
            }
            b.bright(false).skin(WOOD).pipe(6, new float[]{0, 22, 0, 0.6f, 0.6f, 25, 0.4f, 0.55f, 2.4f, 27.6f, 1, 0.5f}, 0xD8C9A0);
            b.pop();
            b.glow(2.4f * s, y + 28.4f * s, 1, 11, 0xFFC24A, 1.2f + 0.4f * rnd((int) (t * 30)));
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 10; i++) {
                float k = fract(t * 3 + rnd(i)), w = i * 137.5f;
                b.cube(2.4f + sin(w) * 9 * k, y + 28.4f + 7 * k - 9 * k * k, 1 + cos(w) * 9 * k, 0.9f * (1 - k), i % 2 == 0 ? 0xFFF3C0 : 0xFF9A2E);
            }
            b.bright(false).skin(GRAIN);
            figure(b, 0xBFE6FF, 0.55f * (1 - part(t, 0.3f, 0.42f)), 0, 40);
            return;
        }
        float gone = part(age, 1.2f, 1.75f);
        ground(b, BURNT, 0.3f, 100 * out(age * 6), 0xFFFFFF, 1 - gone);
        // the fire ball
        float f = part(age, 0, 0.75f);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 34 && f < 1; i++) {
            float a = i * 137.5f, h = rnd(i + 5), r = (12 + 34 * rnd(i)) * out(f * 1.3f), s = (15 - 7 * rnd(i + 8)) * (float) Math.sqrt(hill(0.12f + f * 0.88f));
            b.push().move(sin(a) * r, 9 + 44 * h * out(f) + 14 * f, cos(a) * r).turnY(a + age * 60).turnX(i * 40);
            float hot = f * 0.8f + 0.1f * rnd(i + 2), clear = 1 - f * f;
            b.ball(0, 0, 0, s * 0.62f, alpha(ramp(Hats.FIRE, hot - 0.06f), clear), alpha(ramp(Hats.FIRE, hot + 0.06f), clear), alpha(ramp(Hats.FIRE, hot + 0.2f), clear), alpha(ramp(Hats.FIRE, hot + 0.34f), clear));
            b.pop();
        }
        b.bright(false).skin(GRAIN);
        shock(b, age / 0.5f, 118, 20, 0xFFE2A8);
        shock(b, (age - 0.1f) / 0.6f, 84, 10, 0xFF9A3C);
        smoke(b, age - 0.12f, 34, 52, 62, 0x4A4648, 0.75f, 45);
        float old = b.fade(1 - part(age, 1.1f, 1.6f));
        debris(b, age, 46, 118, 130, 5, 91, 0x8A6A48, 0x6F9A46, 0xD6362E, 0xF2EBDD, 0x7A5A3A);
        b.unfade(old);
        b.glow(0, 20, 0, 230, 0xFFB45A, 1.4f * (1 - part(age, 0, 0.45f)));
        column(b, 26, 150, 0xFFC27A, 1 - part(age, 0, 0.5f));
    }

    private static final String LETTERS = "TNGWP";
    private static final String[][] FONT = {{"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."}, {"#...#", "##..#", "##..#", "#.#.#", "#..##", "#..##", "#...#"},
            {".###.", "#...#", "#....", "#..##", "#...#", "#...#", ".###."}, {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"}, {"####.", "#...#", "#...#", "####.", "#....", "#....", "#...."}};

    /** Letters of small boxes around the middle; they look to +z. */
    private static void letters(Brush b, String text, float s, float depth, int color) {
        float x0 = -(text.length() * 6 - 1) * s / 2;
        for (int i = 0; i < text.length(); i++) {
            String[] f = FONT[LETTERS.indexOf(text.charAt(i))];
            for (int r = 0; r < 7; r++) for (int c = 0; c < 5; c++) {
                // a row of boxes is drawn as one
                if (f[r].charAt(c) != '#' || c > 0 && f[r].charAt(c - 1) == '#') continue;
                int n = 1;
                while (c + n < 5 && f[r].charAt(c + n) == '#') n++;
                b.box(x0 + (i * 6 + c) * s, (3 - r) * s - s / 2, -depth / 2, n * s, s, depth, color);
            }
        }
    }

    /** Two giant letters of gold: good game. */
    static void gg(Brush b, float t, Motion m) {
        float gone = in(part(t, 2.5f, 3));
        figure(b, 0xFFE9A8, 0.6f * (1 - part(t, 0.1f, 0.4f)), 0, 40);
        for (int i = 0; i < 2; i++) {
            float land = 0.4f + i * 0.28f, age = t - land, p = clamp(t / land), y = age < 0 ? 190 * (1 - p * p) : 11 * hill(part(age, 0, 0.24f)) + 3 * hill(part(age, 0.24f, 0.36f));
            float q = age < 0 ? 0.1f * p : -0.3f * (float) (Math.exp(-8 * age) * Math.cos(20 * age));
            float x = i == 0 ? -20 : 20;
            if (age < 0) b.push().move(x, 0, 0).flat(SOFT, 0.35f, 24 + 20 * p, alpha(0x000000, p * 0.7f));
            if (age < 0) b.pop();
            b.push().move(x, y + 90 * gone, 0).turnY((age < 0 ? 70 * (1 - p) * (i == 0 ? 1 : -1) : 9 * wave(t + i * 0.3f, 0.3f)) + 540 * gone).size((1 - q) * (1 - gone), (1 + q) * (1 - gone), (1 - q) * (1 - gone)).move(0, 24.5f, 0);
            b.skin(METAL);
            letters(b, "G", 7, 9, 0xE8A21E);
            b.bright(true);
            letters(b, "G", 7, 9.6f, 0xFFD23C);
            // a shine runs over the front
            b.skin(SMOOTH);
            float shine = fract(t * 0.8f - i * 0.12f) * 1.6f;
            if (shine < 1) for (int r = 0; r < 7; r++) for (int c = 0; c < 5; c++) {
                float d = Math.abs((c + r * 0.6f) / 8.2f - shine);
                if (FONT[2][r].charAt(c) == '#' && d < 0.13f) b.cube((c - 2) * 7, (3 - r) * 7, 4.95f, 7, 7, 0.1f, alpha(0xFFFFFF, 0.8f * (1 - d / 0.13f)));
            }
            b.bright(false).skin(GRAIN).pop();
            b.push().move(x, 0, 0);
            shock(b, age / 0.45f, 52, 9, 0xFFD86A);
            smoke(b, age, 10, 26, 7, 0xD8C49A, 0.5f, 25 + i);
            b.pop();
        }
        // confetti from both sides
        float age = t - 0.68f;
        int[] c = {0xFF4D5E, 0xFFC93A, 0x4ADE80, 0x4FA8FF, 0xC77BFF, 0xFF8AC2};
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 90 && age > 0; i++) {
            float s = i % 2 == 0 ? 1 : -1, v = 1.9f, f = (1 - (float) Math.exp(-v * age)) / v, x = s * (44 - rnd(i, 20, 120) * f), y = 6 + rnd(i + 3, 120, 230) * f - 30 * age * age * 0.62f, z = rnd(i + 5, -60, 60) * f;
            if (y < 0.4f) y = 0.4f;
            float old = b.fade(1 - part(t, 2.6f, 3));
            b.push().move(x, y, z).turnY(i * 50 + age * 200).turnX(y > 0.5f ? age * 420 + i * 30 : 90);
            b.cube(0, 0, 0, 1.9f, 1.3f, 0.12f, c[i % 6]);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
        for (int i = 0; i < 14; i++) Hats.glint(b, (rnd(i) - 0.5f) * 92, 6 + 48 * rnd(i + 3), 8 + 6 * rnd(i + 7), 7 * (1 - gone), t * 2, i + 400, 0xFFF6D0);
        b.glow(0, 24, 0, 110, 0xFFC93A, 0.4f * Math.min(1, t * 2) * (1 - gone));
    }

    /** Long arms come out of the deep and pull the spirit down. */
    static void kraken(Brush b, float t, Motion m) {
        float open = out(part(t, 0, 0.5f)) * (1 - part(t, 2.5f, 3)), up = out(part(t, 0.15f, 0.8f)), grab = smooth(part(t, 0.85f, 1.25f)), down = in(part(t, 1.55f, 2.35f));
        int c = 0x6A2C8F, l = 0xB565D8, sucker = 0xF7C6E6;
        b.push().turnY(-t * 60).flat(SWIRL, 0.4f, 104 * open, 0x5A3FA8);
        b.pop();
        b.bright(true).disc(36, 0.6f, 0, alpha(0x05020C, open), 26 * open, alpha(0x120726, 0.92f * open));
        b.disc(36, 0.6f, 26 * open, alpha(0x120726, 0.92f * open), 40 * open, 0x01120726);
        b.bright(false).skin(SMOOTH);
        // the spirit struggles
        b.push().move(1.4f * wave(t, 7) * grab * (1 - down), -48 * down, 0).turnZ(5 * wave(t, 4) * grab);
        figure(b, 0xBFE6FF, 0.75f * part(t, 0, 0.15f) * (1 - part(down, 0.75f, 1)), 0, 40);
        b.pop();
        for (int i = 0; i < 8; i++) {
            float a = i * 45 + 12 * wave(t + i * 0.3f, 0.5f), h = (i % 2 == 0 ? 46 : 32) * up, sink = 62 * down;
            float[] way = new float[11 * 4];
            float r = 30, y = -4 - sink, turn;
            for (int k = 0; k < 11; k++) {
                float u = k / 10f;
                // free arms wave outside, then they close around the middle
                float free = 28 + 9 * u + 7 * sin(u * 200) * wave(t - u * 0.5f + i * 0.21f, 0.7f), tight = lerp(24, 4.6f, smooth(u * 1.7f)), rr = lerp(free, tight, grab), aa = a + lerp(14 * u * wave(t + i, 0.4f), 250 * u * u * (i % 2 == 0 ? 1 : -1), grab);
                float yy = -4 + lerp(h * u * 1.2f, u < 0.5f ? h * u : h * 0.5f + (i % 2 == 0 ? 14 : 8) * (u - 0.5f), grab) - sink;
                way[k * 4] = sin(aa) * rr;
                way[k * 4 + 1] = yy;
                way[k * 4 + 2] = cos(aa) * rr;
                way[k * 4 + 3] = k == 10 ? 0 : (4.4f - 3.4f * u) * Math.min(1, up * 1.2f);
            }
            if (up <= 0 || down >= 1) continue;
            b.pipe(8, way, c, c, mix(c, l, 0.12f), mix(c, l, 0.25f), mix(c, l, 0.4f), mix(c, l, 0.55f), mix(c, l, 0.7f), l, l, l);
            for (int k = 2; k < 9; k++) {
                float s = way[k * 4 + 3], q = 1 - s * 0.85f / Math.max(1, (float) Math.hypot(way[k * 4], way[k * 4 + 2]));
                b.ball(way[k * 4] * q, way[k * 4 + 1], way[k * 4 + 2] * q, s * 0.4f, sucker);
            }
        }
        // two eyes in the deep
        float look = part(t, 0.4f, 0.7f) * (1 - part(t, 2.2f, 2.5f));
        if (look > 0) for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 11, 1, 18).size(1, 1, look * (fract(t * 0.9f) > 0.93f ? 0.15f : 1));
            b.bright(true).ball(0, 0, 0, 5, 0.6f, 3.2f, 0xFFD23C).ball(0, 0.4f, 0, 1.2f, 0.5f, 2.9f, 0x12061E);
            b.bright(false).pop();
            b.glow(s * 11, 2, 18, 18, 0xFFC02E, 0.7f * look);
        }
        // bubbles
        b.bright(true);
        for (int i = 0; i < 26; i++) {
            float p = part(t, 0.3f + 1.9f * rnd(i), 0.9f + 2.1f * rnd(i));
            if (p <= 0 || p >= 1) continue;
            float a = i * 137.5f, r = 30 * (float) Math.sqrt(rnd(i + 3));
            b.ball(sin(a) * r, 1 + 26 * p, cos(a) * r, (1 + 1.6f * rnd(i + 5)) * (1 - 0.3f * p), alpha(0xC9A6FF, 0.55f * hill(p)));
        }
        b.bright(false).skin(GRAIN);
        shock(b, (t - 2.32f) / 0.5f, 64, 10, 0xB57BFF);
        splash(b, (t - 2.3f) * 1.5f, 0, 0);
    }

    /** A boxing glove on a spring comes from the winner. */
    static void glove(Brush b, float t, Motion m) {
        float hit = 0.62f, age = t - hit, out = t < 0.4f ? 0 : t < hit ? in(part(t, 0.4f, hit)) : 1, back = smooth(part(t, 1.25f, 1.7f)), gone = part(t, 1.75f, 2.1f), show = back(part(t, 0, 0.25f)) * (1 - gone);
        // from the left of the winner: from behind it would fly through their head
        b.push().turnY(-48);
        // the spirit flies away and becomes a star in the sky
        float fly = part(age, 0, 0.75f);
        if (fly < 1) {
            b.push().move(0, 30 * fly + 60 * fly * fly, -230 * out(fly)).turnX(-age * (age > 0 ? 900 : 0)).size(1 - 0.75f * fly);
            if (age > 0) b.move(0, -14, 0);
            figure(b, 0xBFE6FF, 0.75f * part(t, 0, 0.12f), 0, 40);
            b.pop();
        }
        float star = part(t, hit + 0.68f, hit + 1.3f);
        if (star > 0 && star < 1) {
            b.push().move(0, 92, -228).turnZ(star * 200).bright(true).pic(GLINT, 46 * hill(star), 46 * hill(star), 0xFFFFFF);
            b.turnZ(45).pic(GLINT, 30 * hill(star), 30 * hill(star), 0xFFF3B8);
            b.bright(false).pop();
            b.glow(0, 92, -228, 70 * hill(star), 0xFFE9A0, 1);
        }
        if (show > 0.01f) {
            float z = 50 - 46 * out + 40 * back - (t < 0.4f ? -5 * smooth(part(t, 0.15f, 0.4f)) : 0) + (age > 0 && age < 0.5f ? 5 * (float) (Math.exp(-9 * age) * Math.cos(40 * age)) - 5 : 0), base = 62;
            b.push().move(0, 20, base).size(show).move(0, -20, -base);
            // a box with a spring
            b.skin(METAL).push().move(0, 20, base).turnX(-90);
            b.lathe(16, false, new float[]{0, -9, 11, -9, 11, -2, 9.4f, 0, 0, 0}, 0x5A6276, 0x7D879C, 0xA9B3C6, 0x3A4152).pop();
            int n = 40;
            float[] way = new float[(n + 1) * 4];
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, r = 5.4f * Math.min(1, Math.min(u, 1 - u) * 9);
                way[i * 4] = sin(u * 360 * 7) * r;
                way[i * 4 + 1] = 20 + cos(u * 360 * 7) * r;
                way[i * 4 + 2] = lerp(base, z + 8, u);
                way[i * 4 + 3] = 0.9f;
            }
            b.pipe(6, way, 0xC9D2E0);
            b.push().move(0, 20, z).turnZ(4 * wave(t, 0.6f)).size(2.6f, 2.6f, 2.6f).skin(SMOOTH);
            // the glove: fist, thumb and a white cuff
            b.push().turnX(-90);
            b.lathe(16, true, new float[]{2.4f, -4.4f, 2.7f, -3.6f, 2.5f, -1.4f}, 0xF4F0E8);
            b.lathe(16, false, new float[]{2.55f, -3.1f, 2.85f, -3.1f, 2.85f, -2.3f, 2.55f, -2.3f}, m.color);
            b.pop();
            b.ball(0, 0.3f, -1.1f, 3.9f, 3.7f, 3.8f, 0xA81622, 0xD9222F, 0xE8323F, 0xF04A55);
            b.ball(0, 1.6f, -2.1f, 3.7f, 2.4f, 3, 0xE8323F);
            b.push().move(-3.3f, 0.4f, -1.6f).turnY(16).turnX(12).ball(0, 0, 0, 1.4f, 1.5f, 2.7f, 0xD9222F).pop();
            b.bright(true).push().move(1.7f, 3.3f, -3).turnZ(-24).ball(0, 0, 0, 1.2f, 0.34f, 0.8f, 0xC8FFFFFF).pop().bright(false);
            b.pop().pop();
        }
        if (age > 0) {
            b.push().move(0, 21, -2).turnX(90);
            shock(b, age / 0.42f, 56, 3, 0xFFF0C8);
            b.pop();
        }
        b.pop();
        // POW: a star of the comics
        float pow = age > 0 ? back(part(age, 0, 0.14f)) * (1 - part(age, 0.45f, 0.62f)) : 0;
        if (pow > 0.01f) {
            b.push().move(0, 22, -4).turnZ(9 * wave(t, 2)).size(pow).bright(true).skin(SMOOTH);
            for (int k = 0; k < 2; k++) for (int i = 0; i < 12; i++) {
                float a0 = i * 30, r1 = (k == 0 ? 40 : 30) * (0.8f + 0.35f * rnd(i + 3)), r0 = k == 0 ? 21 : 15, z = k * 0.6f;
                int col = k == 0 ? 0xFFFFB52E : 0xFFFFF3B0;
                b.quad(0, 0, z, col, sin(a0 - 15) * r0, cos(a0 - 15) * r0, z, col, sin(a0) * r1, cos(a0) * r1, z, col, sin(a0 + 15) * r0, cos(a0 + 15) * r0, z, col);
            }
            b.bright(false).skin(GRAIN).pop();
        }
        if (age > 0) b.glow(0, 22, 0, 130, 0xFFE2A0, 1.1f * (1 - part(age, 0, 0.3f)));
        smoke(b, age, 12, 34, 14, 0xE9E3D6, 0.5f, 55);
        b.skin(GRAIN);
    }
}
