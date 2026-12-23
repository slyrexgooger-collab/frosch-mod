package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** What stays behind where somebody has walked. It is painted on their way, which comes with the motion. */
final class Trails {
    private Trails() {
    }

    // ---------- the way ----------

    /** p: 0 when it was just walked on, 1 when it is over. */
    private interface Spot {
        void paint(int n, float p);
    }

    private static Trail way(Brush b, float t, Motion m, float life) {
        if (m.trail != null) return m.trail;
        // in the small pictures a frog shows how it is done
        Trail w = Trail.circle(t, life);
        int e = w.count - 1;
        float hop = fract(t * 2.2f);
        b.push().move(w.x[e], hill(hop) * 4, w.z[e]).turnY(w.turn[e]).size(0.62f);
        Hats.frog(b, t, 3, 0);
        b.pop();
        return w;
    }

    /** Paints something at regular distances (in blocks); the brush stands there and looks to where they went. */
    private static void every(Brush b, Trail w, float gap, float life, boolean onGround, Spot spot) {
        int i = 1, last = w.count - 1;
        if (last < 1) return;
        for (int n = (int) Math.ceil(w.at[0] / gap); n * gap <= w.at[last]; n++) {
            float d = n * gap;
            while (i < last && w.at[i] < d) i++;
            float k = w.at[i] > w.at[i - 1] ? part(d, w.at[i - 1], w.at[i]) : 1, p = lerp(w.age[i - 1], w.age[i], k) / life;
            if (p >= 1 || onGround && !w.ground[i]) continue;
            b.push().move(lerp(w.x[i - 1], w.x[i], k), lerp(w.y[i - 1], w.y[i], k), lerp(w.z[i - 1], w.z[i], k)).turnY(w.turn[i]);
            spot.paint(n, p);
            b.pop();
        }
    }

    private interface Look {
        int color(float p);
    }

    /** A band along the way from left to right, up pixels above it. */
    private static void band(Brush b, Trail w, float life, float left, float right, float up, Look look) {
        for (int i = 1; i < w.count; i++) {
            float p0 = w.age[i - 1] / life, p1 = w.age[i] / life;
            if (p1 >= 1) continue;
            float s0 = cos(w.turn[i - 1]), c0 = -sin(w.turn[i - 1]), s1 = cos(w.turn[i]), c1 = -sin(w.turn[i]);
            int o = look.color(Math.min(1, p0)), n = look.color(p1);
            b.quad(w.x[i - 1] + s0 * left, w.y[i - 1] + up, w.z[i - 1] + c0 * left, o, w.x[i - 1] + s0 * right, w.y[i - 1] + up, w.z[i - 1] + c0 * right, o,
                    w.x[i] + s1 * right, w.y[i] + up, w.z[i] + c1 * right, n, w.x[i] + s1 * left, w.y[i] + up, w.z[i] + c1 * left, n);
        }
    }

    /** Comes fast, stays, and goes at the end. */
    private static float stay(float p) {
        return Math.min(1, back(p * 9)) * (1 - smooth(part(p, 0.7f, 1)));
    }

    // ---------- the trails ----------

    static void rainbow(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        int[] c = {0xFF4256, 0xFF9A2E, 0xFFE23C, 0x43E06B, 0x3FA9FF, 0xB45CFF};
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 6; i++) {
            int color = c[i];
            band(b, w, life, -5.4f + i * 1.8f, -3.6f + i * 1.8f, 1 + 0.02f * i, p -> alpha(color, 0.95f * (1 - p * p)));
        }
        // light at both sides
        b.light(true);
        for (int s = -1; s <= 1; s += 2) {
            int k = s;
            band(b, w, life, s * 5.4f, s * 7.4f, 1, p -> alpha(k < 0 ? c[0] : c[5], 0.16f * (1 - p)));
        }
        b.light(false);
        every(b, w, 0.42f, life, false, (n, p) -> {
            b.move((rnd(n) - 0.5f) * 12, 1.5f + p * 9, 0).turnX(-90).turnZ(t * 90 + n * 40);
            float s = 3 * hill(p);
            b.pic(n % 3 == 0 ? STAR : GLINT, s, s, 0xFFFFFF);
        });
        b.bright(false).skin(GRAIN);
    }

    static void fire(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        every(b, w, 0.5f, life, true, (n, p) -> {
            float old = b.fade(0.8f * (1 - p));
            b.push().turnY(n * 70).flat(BURNT, 0.3f + n % 5 * 0.02f, 15, 0xFFFFFF).pop();
            b.unfade(old);
        });
        every(b, w, 0.3f, life, true, (n, p) -> {
            float k = Math.min(1, p * 7 + 0.3f) * (1 - p * 0.85f), x = (n % 2 == 0 ? 1 : -1) * (1.5f + 2 * rnd(n));
            Hats.fire(b, x, 0.2f, 0, 2.6f * k, 8 * k, t * 1.2f, n * 7 % 97, Hats.FIRE);
            b.bright(true).skin(SMOOTH);
            float q = fract(p * 2 + rnd(n));
            b.cube(x + 3 * (rnd(n + 5) - 0.5f), 3 + q * 15, (rnd(n + 9) - 0.5f) * 5, 0.6f * (1 - q) * (1 - p), 0xFFC23C);
            if (n % 3 == 0) b.glow(0, 3, 0, 14, 0xFF7A1E, 0.4f * (1 - p));
            b.bright(false).skin(GRAIN);
        });
    }

    static void frogs(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        every(b, w, 1.05f, life, true, (n, p) -> {
            // each one comes out, jumps to the side and is gone
            float side = n % 2 == 0 ? 1 : -1, jump = part(p, 0.35f, 0.62f), size = 0.42f * Math.min(1, back(p * 6)) * (1 - part(p, 0.86f, 1));
            if (size < 0.01f) return;
            float q = jump > 0 && jump < 1 ? 0.14f : -0.16f * hill(part(p, 0.24f, 0.35f)) - 0.14f * hill(part(p, 0.62f, 0.74f));
            b.move(side * (2.4f + 7 * jump), 0.2f + 9 * hill(jump), -4 * jump).turnY(side * 62 * smooth(part(p, 0.12f, 0.3f)));
            b.size(size * (1 - q), size * (1 + q), size * (1 - q));
            Hats.frog(b, t + n, n % 7, 0.6f * hill(part(p, 0.76f, 0.9f)));
        });
        every(b, w, 0.52f, life, true, (n, p) -> {
            float s = p * 1.6f;
            if (s < 1) b.bright(true).disc(16, 0.3f, 1 + 5 * s, 0x014ADE80, 1.8f + 5.4f * s, alpha(0x8CFFB4, 0.6f * (1 - s)));
            b.bright(false);
        });
    }

    static void lilies(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        every(b, w, 0.62f, life, false, (n, p) -> {
            float side = n % 2 == 0 ? 1 : -1, k = stay(p);
            b.move(side * 3, 0, 0);
            float s = p * 2;
            if (s < 1) b.bright(true).disc(18, 0.25f, 4 + 8 * s, 0x0180D8FF, 5 + 8.4f * s, alpha(0xA8ECFF, 0.7f * (1 - s)));
            b.bright(false);
            b.move(0, 0.5f + 0.25f * wave(t + n * 0.3f, 0.7f), 0).turnY(n * 77);
            b.flat(LILY, 0, 11.5f * k, 0xFFFFFF);
            // every third one blooms
            if (n % 3 == 0) {
                float open = k * back(part(p, 0.1f, 0.35f));
                b.move(0, 0.3f, 0).size(0.5f * open);
                if (open > 0.02f) for (int r = 0; r < 2; r++) for (int i = 0; i < 6; i++) {
                    b.push().turnY(i * 60 + r * 30).turnX(62 - r * 30).skin(SMOOTH).size(1, 1, 0.3f);
                    b.pipe(4, new float[]{0, 0, 0, 0.3f, 0, 2, 0, 1.3f, 0, 4.4f, 0, 0}, r == 0 ? 0xFFA9CF : 0xFFDCEB).pop();
                }
                if (open > 0.02f) b.ball(0, 1, 0, 0.9f, 0xFFD23C).skin(GRAIN);
            }
        });
    }

    static void flowers(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        int[] c = {0xFF6F9C, 0xFFD23C, 0xFFFFFF, 0x8FB4FF, 0xC77BFF, 0xFF8A4C};
        every(b, w, 0.21f, life, true, (n, p) -> {
            float k = stay(p), x = (rnd(n) - 0.5f) * 13, h = (3.4f + 2.6f * rnd(n + 3)) * k;
            b.move(x, 0, (rnd(n + 6) - 0.5f) * 4).turnY(n * 67).turnX(9 * wave(t + n * 0.2f, 0.5f));
            if (k < 0.03f) return;
            if (n % 2 == 0) {
                if (b.rough) return;
                for (int i = 0; i < 3; i++) {
                    b.push().turnY(i * 120).turnX(17);
                    b.taper(0, 0, 0, 0.9f, 0.3f, h * 0.9f, 0.15f, 0.12f, i == 0 ? 0x5CC45A : 0x3FA84E);
                    b.pop();
                }
                return;
            }
            b.skin(SMOOTH).rod(0, 0, 0, 0, h, 0, 0.22f, 0x46A34A);
            b.move(0, h, 0).turnX(-52).size(0.95f * back(part(p, 0.03f, 0.2f)) * k);
            Hats.flower(b, 1, 5 + n % 2, c[(n * 7 & 0x7FFFFFFF) % 6], n % 4 == 1 ? 0xFFF0A0 : 0xFFB52E);
            b.skin(GRAIN);
        });
    }

    static void ice(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        b.bright(true).skin(GEM);
        band(b, w, life, -5.5f, 5.5f, 0.35f, p -> alpha(0xA8E4FF, 0.5f * (1 - p)));
        for (int s = -1; s <= 1; s += 2) band(b, w, life, s * 5.5f, s * 6.3f, 0.4f, p -> alpha(0xFFFFFF, 0.8f * (1 - p)));
        b.bright(false).skin(GRAIN);
        every(b, w, 0.36f, life, true, (n, p) -> {
            float side = n % 2 == 0 ? 1 : -1, k = stay(p), h = (3.4f + 4.4f * rnd(n)) * k;
            if (k > 0.03f) Hats.crystal(b, side * (5.4f + rnd(n + 2)), 0, 0, 1.7f * k, h, 16 + 14 * rnd(n + 4), side * 90, 0x8FDBFF, 0xF2FCFF);
            if (n % 3 == 0) {
                b.bright(true).push().turnY(n * 40);
                float old = b.fade(1 - p);
                b.flat(FLAKE, 0.6f, 8 * out(p * 5), 0xFFFFFF);
                b.unfade(old);
                b.pop().bright(false);
            }
        });
        every(b, w, 0.3f, life, false, (n, p) -> {
            float s = 1.5f * hill(p);
            b.move((rnd(n) - 0.5f) * 14, 2 + 11 * p, 0).turnY(t * 80 + n * 50).bright(true).pic(FLAKE, s, s, 0xE4F7FF).bright(false);
        });
    }

    static void lightning(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        int step = (int) (t * 14), c = 0x7FB4FF;
        b.light(true);
        band(b, w, life, -4, 0, 0.6f, p -> 0x01000000 | c);
        b.light(false);
        // two bolts run along the way
        for (int k = 0; k < 2; k++) for (int i = 4; i < w.count; i += 4) {
            float p = w.age[i - 4] / life;
            if (p >= 1) continue;
            float s0 = 4.4f * (rnd((i - 4) * 7 + step * 3 + k * 91) - 0.5f) * 2, s1 = 4.4f * (rnd(i * 7 + step * 3 + k * 91) - 0.5f) * 2;
            Hats.bolt(b, w.x[i - 4] + cos(w.turn[i - 4]) * s0, w.y[i - 4] + 1.2f, w.z[i - 4] - sin(w.turn[i - 4]) * s0,
                    w.x[i] + cos(w.turn[i]) * s1, w.y[i] + 1.2f, w.z[i] - sin(w.turn[i]) * s1, 4, 0.55f * (1 - p), step + i * 13 + k, k == 0 ? c : 0xC9DEFF);
        }
        every(b, w, 0.45f, life, false, (n, p) -> {
            if (rnd(step + n * 11) > 0.6f) {
                float a = rnd(step * 3 + n) * 360;
                Hats.bolt(b, 0, 0.6f, 0, sin(a) * 6, 4 + 7 * rnd(step + n), cos(a) * 6, 3, 0.4f * (1 - p), step + n * 5, c);
            }
            b.bright(true).skin(SMOOTH).cube((rnd(n + step) - 0.5f) * 14, 9 * rnd(n * 3 + step), (rnd(n * 5 + step) - 0.5f) * 8, 0.5f * (1 - p), 0xFFFFFF).bright(false).skin(GRAIN);
            if (n % 2 == 0) b.glow(0, 2, 0, 13, 0x4F86FF, 0.45f * (1 - p));
        });
    }

    static void stardust(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        b.light(true);
        band(b, w, life, -5, 0, 0.8f, p -> alpha(m.color, 0.24f * (1 - p)));
        band(b, w, life, 0, 5, 0.8f, p -> alpha(mix(m.color, 0xFFFFFF, 0.5f), 0.24f * (1 - p)));
        b.light(false).bright(true);
        every(b, w, 0.085f, life, false, (n, p) -> {
            float a = n * 137.5f, r = 2 + 6 * rnd(n), up = (1.5f + 12 * rnd(n + 3)) * out(p), s = (1.2f + 2.6f * rnd(n + 7)) * hill(0.08f + 0.92f * p) * (0.7f + 0.3f * wave(t + n * 0.17f, 2.2f));
            b.move(sin(a) * r, 1 + up, cos(a) * r).turnY(a + t * 60).turnZ(t * 100 + n * 33);
            int c = n % 3 == 0 ? 0xFFFFFF : n % 3 == 1 ? mix(m.color, 0xFFFFFF, 0.35f) : 0xFFF0B0;
            b.pic(n % 5 == 0 ? STAR : GLINT, s, s, c);
            if (n % 2 == 0) b.turnY(90).pic(GLINT, s, s, c);
        });
        b.bright(false);
    }

    static void hearts(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        int[] c = {0xFF4D7D, 0xFF85A8, 0xFF2F5F, 0xFFB3C9};
        b.bright(true);
        every(b, w, 0.27f, life, false, (n, p) -> {
            float s = (2.4f + 1.8f * rnd(n)) * Math.min(1, back(p * 7)) * (1 + 0.1f * wave(t + n * 0.2f, 1.6f)), old = b.fade(1 - part(p, 0.65f, 1));
            b.move((n % 2 == 0 ? 1 : -1) * (1 + 5 * rnd(n + 3)) + 1.2f * wave(t + n * 0.3f, 0.6f), 2 + 13 * p * rnd(n + 5, 0.6f, 1), 0).turnY(90 + 60 * wave(t + n * 0.2f, 0.3f)).turnZ(12 * wave(t + n, 0.5f));
            b.thick(HEART, s, 0.6f, c[(n & 0x7FFFFFFF) % 4]);
            b.unfade(old);
        });
        every(b, w, 0.7f, life, true, (n, p) -> {
            float old = b.fade(0.75f * (1 - p));
            b.push().turnY(180).flat(HEART, 0.35f, 8 * back(p * 5), 0xFF5F8F).pop();
            b.unfade(old);
        });
        b.bright(false);
    }

    static void coins(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        every(b, w, 0.3f, life, true, (n, p) -> {
            // a small arc, one more bounce, then it lies there
            float s = p * life, side = n % 2 == 0 ? 1 : -1, y = s < 0.4f ? 13 * hill(s / 0.4f) : s < 0.62f ? 3.4f * hill((s - 0.4f) / 0.22f) : 0, far = Math.min(1, s / 0.62f), size = 1 - part(p, 0.86f, 1);
            b.push().move(side * (1.5f + 5.5f * far * rnd(n, 0.5f, 1)), y + 0.4f, -2 * far).size(size);
            if (far < 1) b.turnY(n * 40 + s * 700).turnX(s * 400);
            else b.turnY(n * 40).turnX(-90);
            b.bright(true).thick(n % 4 == 0 ? INGOT : n % 7 == 0 ? EMERALD : COIN, n % 4 == 0 ? 3.6f : 2.9f, 0.6f, 0xFFFFFF).bright(false).pop();
            Hats.glint(b, side * 4, 2.5f, 0, 3.4f * size, t * 1.6f, n % 60 + 700, 0xFFF6C8);
        });
    }

    static void music(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        b.bright(true).skin(SMOOTH);
        // five lines, like on a sheet of music
        for (int i = 0; i < 5; i++) band(b, w, life, -5.6f + i * 2.6f, -5.2f + i * 2.6f, 1, p -> alpha(mix(m.color, 0xFFFFFF, 0.6f), 0.8f * (1 - p)));
        every(b, w, 0.4f, life, false, (n, p) -> {
            float row = (n * 5 % 7) - 3, beat = Math.max(0, wave(t + n * 0.12f, 2.1f)), s = 5.4f * Math.min(1, back(p * 8)) * (1 + 0.12f * beat), old = b.fade(1 - part(p, 0.7f, 1));
            b.move(row * 1.5f, 3.6f + 2 * beat + 5 * p, 0).turnY(90 + 24 * wave(t + n, 0.4f)).turnZ(9 * wave(t + n * 0.3f, 0.8f));
            b.thick(n % 3 == 0 ? NOTES : NOTE, s, 0.7f, hue(n * 0.11f) | 0x404040);
            b.unfade(old);
        });
        b.bright(false).skin(GRAIN);
    }

    static void void_(Brush b, float t, Motion m, float life) {
        Trail w = way(b, t, m, life);
        b.bright(true).skin(SMOOTH);
        band(b, w, life, -4.5f, 4.5f, 0.3f, p -> alpha(0x0B0418, 0.8f * (1 - p)));
        b.light(true);
        for (int s = -1; s <= 1; s += 2) {
            band(b, w, life, s * 4.5f, s * 6.6f, 0.35f, p -> alpha(0x8A2BFF, 0.5f * (1 - p)));
            band(b, w, life, s * 4.5f, s * 3.2f, 0.4f, p -> alpha(0xC86BFF, 0.55f * (1 - p)));
        }
        b.light(false);
        every(b, w, 0.8f, life, false, (n, p) -> {
            float old = b.fade(1 - p);
            b.push().turnY(-t * 200 - n * 50).flat(SWIRL, 0.5f, 12 * Math.min(1, p * 6), 0x9A5CFF).pop();
            // eyes look out of the dark
            if (n % 2 == 0) {
                float open = hill(part(p, 0.12f, 0.85f)) > 0.25f && fract(t * 0.7f + rnd(n)) < 0.93f ? 1 : 0.12f;
                for (int s = -1; s <= 1; s += 2) b.cube(s * 1.5f, 0.9f, -1, 1.5f, 0.2f, 1.1f * open, 0xF3D0FF);
            }
            b.unfade(old);
        });
        every(b, w, 0.14f, life, false, (n, p) -> {
            float a = n * 137.5f, r = 2 + 5 * rnd(n);
            b.move(sin(a) * r, 0.5f + 12 * p * rnd(n + 4), cos(a) * r).turnY(a + t * 100);
            b.cube(0, 0, 0, 0.9f * (1 - p), n % 3 == 0 ? 0xE08CFF : 0x4A1E80);
        });
        b.bright(false).skin(GRAIN);
    }
}
