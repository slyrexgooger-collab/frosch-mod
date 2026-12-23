package de.slyrex.frosch.art;

import static de.slyrex.frosch.art.Paint.*;

/** Animated capes painted by code, 80 x 128 pixels. t is the time in seconds. */
public final class CapeArt {
    public static final int W = 80, H = 128;

    public interface Painter {
        void paint(Paint p, float t);
    }

    private CapeArt() {
    }

    // ---------- shared pieces ----------

    private static void stars(Paint p, float t, int count, int bottom, int seed) {
        for (int i = 0; i < count; i++) {
            float x = random(seed + i * 3) * W, y = random(seed + i * 3 + 1) * bottom, big = random(seed + i * 3 + 2);
            float a = 0.35f + 0.65f * Math.abs(wave(t * (0.5f + big) + i));
            p.light((int) x, (int) y, i % 4 == 0 ? 0xAFC6FF : 0xFFFFFF, a * (0.4f + 0.6f * big));
            if (big > 0.85f) p.glow(x, y, 3.2f, 0xBFD4FF, 0.45f * a);
        }
    }

    private static void fireflies(Paint p, float t, int count, int top, int bottom, int rgb) {
        for (int i = 0; i < count; i++) {
            float bx = random(i * 5 + 1) * W, by = lerp(top, bottom, random(i * 5 + 2)), s = 0.4f + random(i * 5 + 3);
            float x = bx + 7 * wave(t * s * 0.7f + i) + 3 * wave(t * s * 1.9f + i * 2), y = by + 6 * wave(t * s * 0.55f + i * 1.7f);
            float a = step(0.1f, 0.9f, 0.5f + 0.5f * wave(t * (0.9f + s) + i * 2.4f));
            p.glow(x, y, 7, rgb, 0.55f * a);
            p.disc(x, y, 0.8f, 0xFFFFE0, a);
        }
    }

    private interface Ridge {
        float at(float x);
    }

    /** Everything below a line, like hills. */
    private static void hills(Paint p, int rgb, float a, Ridge line) {
        for (int x = 0; x < W; x++) {
            float top = line.at(x);
            for (int y = Math.max(0, floor(top)); y < H; y++) p.mix(x, y, rgb, a * clamp(y + 1 - top));
        }
    }

    private static void ripples(Paint p, float t, int count, int rgb) {
        for (int i = 0; i < count; i++) {
            float at = t * 0.35f + i / (float) count, k = loop(at);
            int n = (int) Math.floor(at) * 7 + i * 31;
            float x = 10 + random(n) * 60, y = 10 + random(n + 1) * 108;
            p.ring(x, y, 2 + 15 * k, 2 + 15 * k, 1.3f, rgb, 0.4f * (1 - k));
            p.ring(x, y, 1 + 8 * k, 1 + 8 * k, 1.1f, rgb, 0.3f * (1 - k));
        }
    }

    private static int water(float x, float y, float t, int deep, int high, int shine) {
        float n = clouds(x * 0.05f + t * 0.06f, y * 0.05f - t * 0.04f, 3);
        float c = 1 - Math.abs(2 * noise(x * 0.09f + t * 0.18f + n * 2, y * 0.09f + n * 2) - 1);
        c = c * c * c;
        return color(color(deep, high, n), shine, c * c * 0.55f);
    }

    /** Round leaf with a notch. */
    private static void lilyPad(Paint p, float cx, float cy, float radius, float angle) {
        p.disc(cx + 1.5f, cy + 2.5f, radius, 0x02100E, 0.45f);
        for (int y = floor(cy - radius - 1); y <= cy + radius + 1; y++) {
            for (int x = floor(cx - radius - 1); x <= cx + radius + 1; x++) {
                float dx = x + 0.5f - cx, dy = y + 0.5f - cy, d = (float) Math.hypot(dx, dy);
                float turn = (float) Math.atan2(dy, dx) - angle;
                turn = Math.abs(turn - 6.2832f * Math.round(turn / 6.2832f));
                float notch = clamp((turn - 0.26f) * d + 0.5f), vein = clamp(1 - Math.abs(wave(turn * 4.5f)) * d * 0.55f);
                int c = color(color(0x1E7F49, 0x43C97C, 0.35f + 0.65f * noise(x * 0.12f + cx, y * 0.12f)), 0x9BF0B8, vein * 0.4f + 0.45f * step(radius - 2.2f, radius - 0.6f, d));
                p.mix(x, y, c, clamp(radius - d + 0.5f) * notch);
            }
        }
    }

    private static void lotus(Paint p, float x, float y, float size, float turn) {
        for (int i = 0; i < 9; i++) {
            float a = turn + i * 40;
            p.oval(x + cos(a) * size * 0.62f, y + sin(a) * size * 0.62f, size * 0.55f, size * 0.25f, a, i % 2 == 0 ? 0xF77FB2 : 0xFF9CC7, 1);
        }
        for (int i = 0; i < 6; i++) {
            float a = turn + 20 + i * 60;
            p.oval(x + cos(a) * size * 0.32f, y + sin(a) * size * 0.32f, size * 0.36f, size * 0.2f, a, 0xFFD3E6, 1);
        }
        p.disc(x, y, size * 0.2f, 0xFFD45E, 1);
    }

    // ---------- the mod's own ----------

    /** The frog king on his lily pad, under a full moon. */
    public static void frog(Paint p, float t) {
        p.sky(0x060E22, 0x0B2136, 0x12434A, 0x0B2C33, 0x051518);
        stars(p, t, 34, 70, 3);
        p.glow(40, 34, 46, 0xCFE8B0, 0.42f);
        p.disc(40, 34, 20, 0xF7F2D4, 1);
        p.disc(33, 29, 3.4f, 0xE4DDB4, 0.7f);
        p.disc(46, 40, 4.6f, 0xE4DDB4, 0.6f);
        p.disc(47, 26, 2.2f, 0xE4DDB4, 0.6f);
        // water with the light of the moon
        p.band(92, H, 0x0F3F44, 0x072226, 0x030E10);
        for (int y = 93; y < H; y++) {
            float half = 7 + (y - 93) * 0.45f + 6 * (noise(y * 0.6f, t * 1.2f) - 0.5f) * 2;
            for (int x = 0; x < W; x++) {
                float d = Math.abs(x + 0.5f - 40 - 2 * wave(y * 0.7f + t * 1.6f));
                p.light(x, y, 0xD9E8B4, 0.3f * clamp((half - d) / 4) * step(0.35f, 0.75f, noise(x * 0.11f, y * 0.8f - t * 0.9f)));
            }
        }
        for (int i = 0; i < 9; i++) {
            boolean left = i < 5;
            float x = left ? 2 + i * 4.2f : 80 - (i - 4) * 4.4f, top = 58 + random(i * 9) * 24, lean = (left ? 1 : -1) * 3 + 2 * wave(t * 0.8f + i);
            p.line(x, 104, x + lean, top, 1.6f, 0.9f, 0x06201C, 1);
            if (i % 2 == 0) p.oval(x + lean, top - 3, 1.7f, 5, 0, 0x120B06, 1);
        }
        ripplesAt(p, t, 40, 108);
        p.oval(40, 109, 29, 6.5f, 0, 0x04211A, 0.8f);
        p.oval(40, 107, 28, 6, 0, 0x1F8A50, 1);
        p.oval(40, 106.2f, 25, 4.6f, 0, 0x35B56C, 1);

        float breath = 0.5f + 0.5f * wave(t * 1.9f), bob = 0.5f * wave(t * 1.9f);
        int green = 0x3DDC84, dark = 0x23A35C, light = 0xC8F8D6;
        for (int s = -1; s <= 1; s += 2) {
            p.oval(40 + s * 14, 97, 8.5f, 7, s * 25, dark, 1);
            p.oval(40 + s * 18, 104, 7, 2.2f, 0, 0x2CB568, 1);
        }
        p.oval(40, 93 + bob, 15, 13, 0, green, 1);
        p.oval(40, 97 + bob, 10.5f, 9.5f, 0, light, 1);
        for (int s = -1; s <= 1; s += 2) {
            p.line(40 + s * 10, 92 + bob, 40 + s * 9.5f, 104, 4.6f, 3.4f, 0x33C876, 1);
            p.oval(40 + s * 9.5f, 104.6f, 3.8f, 1.7f, 0, 0x33C876, 1);
        }
        float hy = 77 + bob * 1.6f;
        p.oval(40, hy + 8, 9 + 2 * breath, 3.5f + 2.2f * breath, 0, light, 1);
        p.oval(40, hy, 18, 11.5f, 0, green, 1);
        p.oval(40, hy + 4.5f, 14, 5.6f, 0, 0x5FE79C, 0.6f);
        float look = 1.5f * wave(t * 0.55f), blink = loop(t / 4.3f) < 0.035f ? 1 : 0;
        for (int s = -1; s <= 1; s += 2) {
            float ex = 40 + s * 10.5f, ey = hy - 10;
            p.disc(ex, ey, 7, green, 1);
            if (blink > 0) {
                p.line(ex - 4.5f, ey + 1, ex + 4.5f, ey + 1, 1.4f, 0x15603A, 1);
                continue;
            }
            p.disc(ex, ey, 5.2f, 0xFFF6D6, 1);
            p.disc(ex, ey, 4.4f, 0xF5B82E, 1);
            p.oval(ex + look, ey, 3.2f, 2.1f, 0, 0x0B120C, 1);
            p.disc(ex + look - 1.4f, ey - 1.3f, 0.9f, 0xFFFFFF, 1);
        }
        for (int x = -13; x < 13; x++) {
            p.line(40 + x, hy + 2.5f + 3.4f * (1 - x * x / 169f), 41 + x, hy + 2.5f + 3.4f * (1 - (x + 1) * (x + 1) / 169f), 1.2f, 0x126035, 0.9f);
        }
        p.disc(37.4f, hy - 3, 0.7f, 0x126035, 0.9f);
        p.disc(42.6f, hy - 3, 0.7f, 0x126035, 0.9f);
        // crown
        float cy = hy - 12;
        p.poly(0xE9A41C, 1, 33.5f, cy + 1, 32, cy - 9, 36.5f, cy - 4.5f, 40, cy - 11, 43.5f, cy - 4.5f, 48, cy - 9, 46.5f, cy + 1);
        p.poly(0xFFD75A, 1, 34.5f, cy, 33.4f, cy - 6.6f, 37, cy - 3, 40, cy - 8.6f, 43, cy - 3, 46.6f, cy - 6.6f, 45.5f, cy);
        p.disc(32, cy - 9.4f, 1.2f, 0xFFF0B8, 1);
        p.disc(40, cy - 11.4f, 1.4f, 0xFF6B7E, 1);
        p.disc(48, cy - 9.4f, 1.2f, 0xFFF0B8, 1);
        p.glow(33 + loop(t / 3) * 14, cy - 4, 5, 0xFFFFFF, 0.5f * step(0.7f, 1, wave(loop(t / 3) * 3.1416f)));
        fireflies(p, t, 9, 48, 118, 0xD8F56A);
    }

    private static void ripplesAt(Paint p, float t, float x, float y) {
        for (int i = 0; i < 3; i++) {
            float k = loop(t * 0.28f + i / 3f);
            p.ring(x, y, 26 + 16 * k, 6 + 5 * k, 1.1f, 0xA8F0D0, 0.3f * (1 - k));
        }
    }

    /** A pond from above. */
    public static void lily(Paint p, float t) {
        p.shade((x, y) -> water(x, y, t, 0x06302F, 0x11645A, 0x7DF0D0));
        ripples(p, t, 4, 0xBFFFEA);
        float w = wave(t * 0.6f);
        lilyPad(p, 24 + w * 0.6f, 30, 17, 0.6f + 0.06f * w);
        lilyPad(p, 60, 55 - w * 0.5f, 14, 2.6f - 0.07f * w);
        lilyPad(p, 20 - w * 0.4f, 74, 11, 4.4f + 0.05f * w);
        lilyPad(p, 48 + w * 0.5f, 98, 19, 5.4f - 0.05f * w);
        lilyPad(p, 68, 14 + w * 0.4f, 8, 1.6f);
        lilyPad(p, 11, 112, 9, 3.4f + 0.05f * w);
        lotus(p, 21 + w * 0.6f, 28, 10, 8 * w);
        lotus(p, 62, 57 - w * 0.5f, 7, 20 - 8 * w);
        // a small frog seen from above
        float x = 48 + w * 0.5f, y = 98, puff = 0.4f * wave(t * 2.4f);
        for (int s = -1; s <= 1; s += 2) {
            p.oval(x + s * 6.5f, y + 5, 5, 2.2f, s * 50, 0x1C9A57, 1);
            p.line(x + s * 8.5f, y + 8, x + s * 11, y + 5.5f, 1.8f, 1, 0x1C9A57, 1);
            p.line(x + s * 4, y - 3, x + s * 8.5f, y - 7, 2.2f, 1.2f, 0x1C9A57, 1);
        }
        p.oval(x, y, 6 + puff, 8.5f, 0, 0x4CE892, 1);
        p.oval(x, y + 1, 2, 6, 0, 0xA5F7C4, 0.7f);
        p.disc(x - 3.6f, y - 6.4f, 2.3f, 0x2DBE70, 1);
        p.disc(x + 3.6f, y - 6.4f, 2.3f, 0x2DBE70, 1);
        p.disc(x - 3.8f, y - 6.8f, 1.2f, 0x0B1A10, 1);
        p.disc(x + 3.8f, y - 6.8f, 1.2f, 0x0B1A10, 1);
    }

    /** Slyrex: a turning crystal in purple and green. */
    public static void slyrex(Paint p, float t) {
        p.shade((x, y) -> {
            float dx = x - 40, dy = y - 60, d = (float) Math.sqrt(dx * dx + dy * dy), a = (float) Math.atan2(dy, dx);
            float ray = Math.max(0, wave(a * 7 + t * 0.35f)) * Math.max(0, wave(a * 4 - t * 0.22f + 1));
            int base = color(0x2B1150, 0x07030F, clamp(d / 78));
            return color(base, 0x9A5CFF, 0.42f * ray * clamp(1.15f - d / 74));
        });
        p.glow(40, 58, 40, 0x7A3FF0, 0.45f);
        for (int i = 0; i < 24; i++) {
            float a = i * 15 + t * 22;
            if (i % 3 != 2) p.glow(40 + 28 * cos(a), 108 + 8 * sin(a), 2.6f, i % 2 == 0 ? 0x7DF0A8 : 0xB57FFF, 0.8f);
        }
        p.ring(40, 108, 28, 8, 1.1f, 0x4FD98C, 0.45f);
        float bob = 2.4f * wave(t * 1.3f);
        float[][] ring = new float[6][];
        for (int i = 0; i < 6; i++) {
            float a = i * 60 + t * 40;
            ring[i] = new float[]{40 + 20 * cos(a), 50 + bob + 5 * sin(a), sin(a)};
        }
        // the sides at the back first
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < 6; i++) {
                float[] m = ring[i], n = ring[(i + 1) % 6];
                float facing = (m[2] + n[2]) / 2;
                if (facing > 0 != (pass == 1)) continue;
                float light = clamp(0.5f + 0.5f * cos(i * 60 + 30 + t * 40 - 130)), a = pass == 1 ? 0.93f : 1;
                p.poly(color(0x5A22C8, 0xD9C2FF, light * light), a, 40, 20 + bob, m[0], m[1], n[0], n[1]);
                p.poly(color(0x12805A, 0xB6FFD6, light * light), a, 40, 97 + bob, m[0], m[1], n[0], n[1]);
                if (pass == 1) {
                    p.line(40, 20 + bob, m[0], m[1], 0.8f, 0xF4EBFF, 0.75f);
                    p.line(40, 97 + bob, m[0], m[1], 0.8f, 0xE4FFF0, 0.6f);
                    p.line(m[0], m[1], n[0], n[1], 0.9f, 0xFFFFFF, 0.7f);
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            float k = loop(t * 0.22f + random(i)), x = 12 + 56 * random(i + 40) + 3 * wave(t + i);
            p.glow(x, 116 - 104 * k, 3, i % 2 == 0 ? 0x7DF0A8 : 0xC79BFF, 0.9f * wave(k * 3.1416f));
        }
        float glint = loop(t / 2.6f);
        if (glint < 0.25f) sparkle(p, 33, 40 + bob, 8 * wave(glint * 12.566f), 0xFFFFFF);
    }

    /** Star with four rays. */
    private static void sparkle(Paint p, float x, float y, float size, int rgb) {
        if (size <= 0.3f) return;
        p.glow(x, y, size, rgb, 0.6f);
        p.line(x - size, y, x, y, 0.2f, 1.3f, rgb, 0.9f);
        p.line(x, y, x + size, y, 1.3f, 0.2f, rgb, 0.9f);
        p.line(x, y - size, x, y, 0.2f, 1.3f, rgb, 0.9f);
        p.line(x, y, x, y + size, 1.3f, 0.2f, rgb, 0.9f);
    }

    /** Silk in the theme color with a frog on it. */
    public static Painter silk(int accent) {
        int dark = color(accent, 0x05080A, 0.82f), mid = color(accent, 0x05080A, 0.35f), light = color(accent, 0xFFFFFF, 0.65f);
        return (p, t) -> {
            p.shade((x, y) -> {
                float n = clouds(x * 0.028f, y * 0.02f + t * 0.05f, 2);
                float v = 0.5f + 0.5f * wave(y * 0.05f + x * 0.09f + n * 9 + t * 0.7f), s = v * v * v;
                return color(color(dark, mid, v), light, s * s * 0.75f);
            });
            for (int i = 0; i < 2; i++) {
                int c = i == 0 ? dark : light;
                float a = i == 0 ? 0.55f : 0.95f, o = i == 0 ? 1.6f : 0;
                p.oval(40, 66 + o, 19, 14, 0, c, a);
                p.disc(29, 53 + o, 7.5f, c, a);
                p.disc(51, 53 + o, 7.5f, c, a);
            }
            for (int s = -1; s <= 1; s += 2) p.oval(40 + s * 11 + wave(t * 0.6f), 53, 3.4f, 2.4f, 0, dark, 1);
            for (int x = -12; x < 12; x++) p.line(40 + x, 68 + 4 * (1 - x * x / 144f), 41 + x, 68 + 4 * (1 - (x + 1) * (x + 1) / 144f), 1.4f, dark, 0.9f);
        };
    }

    public static void midnight(Paint p, float t) {
        p.sky(0x04071A, 0x0B1540, 0x24357A, 0x5A5FA8, 0x8F7FB8);
        stars(p, t, 80, 92, 200);
        for (int y = 0; y < 90; y++) {
            for (int x = 0; x < W; x++) {
                float band = 1 - Math.abs((x - 40) * 0.6f + (y - 40) * 0.5f) / 26;
                if (band > 0) p.light(x, y, 0x8FA2FF, 0.3f * band * clouds(x * 0.09f, y * 0.09f, 3));
            }
        }
        p.glow(54, 32, 34, 0xCBD6FF, 0.35f);
        for (int y = 14; y < 50; y++) {
            for (int x = 36; x < 72; x++) {
                float in = clamp(15 - (float) Math.hypot(x + 0.5f - 54, y + 0.5f - 32) + 0.5f), cut = clamp(13 - (float) Math.hypot(x + 0.5f - 47.5f, y + 0.5f - 28) + 0.5f);
                p.mix(x, y, 0xFFF6D8, in * (1 - cut));
            }
        }
        float s = loop(t / 5.5f) * 5.5f;
        if (s < 0.9f) {
            float k = s / 0.9f, x = 6 + 60 * k, y = 8 + 34 * k;
            for (int i = 0; i < 14; i++) p.glow(x - i * 1.6f, y - i * 0.9f, 2.2f - i * 0.1f, 0xE8F0FF, (1 - i / 14f) * wave(k * 3.1416f));
        }
        for (int y = 50; y < 84; y++) {
            for (int x = 0; x < W; x++) {
                float c = step(0.5f, 0.8f, clouds(x * 0.045f + t * 0.07f, y * 0.1f, 4)) * wave((y - 50) / 34f * 3.1416f);
                p.mix(x, y, 0xC9C3EE, 0.4f * c);
            }
        }
        hills(p, 0x353B78, 1, x -> 84 - 16 * noise(x * 0.07f, 3) - 5 * noise(x * 0.25f, 8));
        hills(p, 0x1E2452, 1, x -> 98 - 18 * noise(x * 0.055f + 9, 5) - 5 * noise(x * 0.22f, 1));
        hills(p, 0x0B0E2A, 1, x -> 112 - 12 * noise(x * 0.06f + 20, 7) - 3 * Math.abs(wave(x * 0.9f)) * noise(x * 0.4f, 2));
    }

    public static void sunset(Paint p, float t) {
        p.sky(0x2A0E57, 0x6B2378, 0xD9486F, 0xFF8A5C, 0xFFD27A, 0xFFD27A, 0xFFD27A);
        p.glow(40, 58, 52, 0xFFB46A, 0.4f);
        for (int y = 32; y < 86; y++) {
            for (int x = 14; x < 66; x++) {
                float d = (float) Math.hypot(x + 0.5f - 40, y + 0.5f - 59), gap = step(0.62f, 0.7f, loop((y - t * 3) / 7f)) * step(56, 84, y);
                p.mix(x, y, ramp((y - 34) / 50f, 0xFFF3A8, 0xFFC25E, 0xFF5E7A), clamp(25 - d + 0.5f) * (1 - gap));
            }
        }
        p.band(84, H, 0xB23A6E, 0x5B1F66, 0x1B0C36);
        for (int y = 85; y < H; y++) {
            for (int x = 0; x < W; x++) {
                float half = 24 - (y - 85) * 0.22f, d = Math.abs(x + 0.5f - 40), n = noise(x * 0.12f, y * 0.7f - t * 1.4f);
                p.light(x, y, 0xFFB35E, 0.95f * clamp((half - d) / 9) * step(0.5f, 0.72f, n));
                p.light(x, y, 0xFF7AA8, 0.18f * step(0.62f, 0.8f, noise(x * 0.1f + 30, y * 0.6f + t)));
            }
        }
        for (int i = 0; i < 4; i++) {
            float x = loop(t * 0.025f + i * 0.23f) * 100 - 10, y = 20 + i * 6 + 3 * wave(t * 0.5f + i), f = 1.6f * wave(t * 6 + i);
            p.line(x - 3.4f, y - 1.4f - f, x, y, 0.9f, 0x3A1244, 0.9f);
            p.line(x, y, x + 3.4f, y - 1.4f - f, 0.9f, 0x3A1244, 0.9f);
        }
        // palm tree
        hills(p, 0x14071F, 1, x -> 119 - 8 * Math.max(0, 1 - (x - 10) * (x - 10) / 700f));
        float sway = 1.6f * wave(t * 0.8f), px = 14, py = 116;
        for (int i = 0; i < 24; i++) {
            float k = i / 24f, k2 = (i + 1) / 24f;
            p.line(px + 9 * k * k + sway * k, py - 58 * k, px + 9 * k2 * k2 + sway * k2, py - 58 * k2, 3.2f - 1.6f * k, 0x14071F, 1);
        }
        float hx = px + 9 + sway, hy = py - 58;
        for (int i = 0; i < 8; i++) {
            float a = -160 + i * 20 + (i > 3 ? 20 : 0) + 3 * wave(t * 1.1f + i), len = 21;
            float lx = hx, ly = hy;
            for (int k = 1; k <= 9; k++) {
                float q = k / 9f, x = hx + cos(a) * len * q, y = hy + sin(a) * len * q * 0.75f + 15 * q * q;
                p.line(lx, ly, x, y, 2.6f * (1 - q) + 0.7f, 0x14071F, 1);
                p.line(x, y, x - 1.2f, y + 4.4f * (1 - q * 0.6f), 0.9f, 0x14071F, 1);
                lx = x;
                ly = y;
            }
        }
    }

    // ---------- new in version 3 ----------

    public static void galaxy(Paint p, float t) {
        float c = cos(-28), s = sin(-28);
        p.shade((x, y) -> {
            float dx = x - 40, dy = y - 60, u = (dx * c - dy * s) / 54, v = (dx * s + dy * c) / 33, r = (float) Math.sqrt(u * u + v * v);
            float a = (float) Math.atan2(v, u), arm = 0.5f + 0.5f * (float) Math.cos(2 * a + 5.4f * Math.log(r + 0.12f) - t * 0.5f);
            float dust = clouds(x * 0.08f + 4, y * 0.08f, 3), d = (float) Math.exp(-r * 2.3f) * (0.22f + 1.25f * arm * arm * (0.45f + dust));
            float core = (float) Math.exp(-r * r * 26);
            int far = color(0x05030F, 0x1A1140, clouds(x * 0.03f, y * 0.03f + 7, 3));
            int col = ramp(r * 0.95f, 0xFFF0D2, 0xFF9ED0, 0x8C6BFF, 0x3F7BFF);
            return color(color(far, col, clamp(d * 2.1f)), 0xFFFBEA, core);
        });
        stars(p, t, 70, H, 900);
        p.glow(40, 60, 17, 0xFFE2B0, 0.35f + 0.08f * wave(t * 1.4f));
        for (int i = 0; i < 3; i++) sparkle(p, 14 + random(i + 77) * 54, 10 + random(i + 87) * 108, 5 * Math.max(0, wave(t * 0.9f + i * 2.1f)), 0xDDE6FF);
    }

    public static void lava(Paint p, float t) {
        p.shade((x, y) -> {
            float q = clouds(x * 0.035f, y * 0.035f - t * 0.035f, 2), n = clouds(x * 0.05f + q * 2.4f, y * 0.05f - t * 0.05f + q * 2.4f, 4);
            float crack = 1 - Math.abs(n - 0.5f) * 5.2f, heat = clamp(crack) * (0.75f + 0.25f * wave(t * 1.7f + q * 12)) + 0.25f * (y / H) * clamp(crack + 0.6f);
            int rock = color(0x120807, 0x3B1B14, clouds(x * 0.16f, y * 0.16f, 3));
            int hot = ramp(heat, 0x5A0E04, 0xE03A06, 0xFF8A1C, 0xFFE28A);
            return color(rock, hot, step(0.12f, 0.55f, heat));
        });
        for (int i = 0; i < 16; i++) {
            float k = loop(t * (0.12f + 0.12f * random(i)) + random(i + 20)), x = random(i + 40) * W + 6 * wave(t * 0.9f + i);
            float a = wave(k * 3.1416f) * (0.7f + 0.3f * wave(t * 9 + i));
            p.glow(x, H - 130 * k, 4, 0xFF7A1C, 0.7f * a);
            p.disc(x, H - 130 * k, 0.7f, 0xFFF0B0, a);
        }
    }

    public static void matrix(Paint p, float t) {
        p.sky(0x010603, 0x03130A, 0x010603);
        for (int col = 0; col < 16; col++) {
            for (int drop = 0; drop < 2; drop++) {
                int seed = col * 137 + drop * 1013 + 5;
                float speed = 5 + 8 * random(seed), tail = 9 + 8 * random(seed + 211);
                float head = loop(t * speed / 40 + col * 0.618f + drop * 0.5f + 0.12f * random(seed + 77)) * 40 - 2;
                for (int row = 0; row < 22; row++) {
                    float d = head - row;
                    if (d < 0 || d > tail) continue;
                    float a = 1 - d / tail;
                    int glyph = Float.floatToIntBits(random(col * 71 + row * 37 + (int) (t * (d < 1 ? 12 : 1.5f) + random(col + row) * 5) * 11));
                    int rgb = d < 1 ? 0xE8FFF0 : color(0x0C6B33, 0x54FF93, a);
                    for (int i = 0; i < 20; i++) {
                        if ((glyph * 0x9E3779B1 >>> 32 - i - 1 & 1) == 0) continue;
                        p.mix(col * 5 + i % 4, row * 6 + i / 4 - 1, rgb, d < 1 ? 1 : a * 0.95f);
                    }
                    if (d < 1) p.glow(col * 5 + 2, row * 6 + 2, 8, 0x3DFF85, 0.35f);
                }
            }
        }
    }

    public static void koi(Paint p, float t) {
        p.shade((x, y) -> water(x, y, t, 0x041C2A, 0x0D4756, 0x74D8E0));
        ripples(p, t, 3, 0xBFF2FF);
        koiFish(p, t, 0, 0xFF6A2B, 0xFFF4E6, 5);
        koiFish(p, t, 180, 0xFFF4E6, 0xF0502A, 17);
        lilyPad(p, 8, 10, 13, 0.7f + 0.05f * wave(t * 0.6f));
        lilyPad(p, 74, 118, 15, 3.8f + 0.05f * wave(t * 0.6f + 1));
        lilyPad(p, 72, 98, 7, 2.2f);
        lotus(p, 73, 119, 8, 6 * wave(t * 0.5f));
        for (int i = 0; i < 6; i++) {
            float x = loop(random(i) + t * 0.012f) * 92 - 6, y = 12 + random(i + 9) * 104 + 3 * wave(t * 0.6f + i);
            p.oval(x, y, 2.3f, 1.3f, 40 * i + 14 * t, 0xFFB7D2, 0.95f);
        }
    }

    private static void koiFish(Paint p, float t, float phase, int body, int spots, int seed) {
        float at = t * 24 + phase;
        // along the way it swims: head first
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 40; i >= 0; i--) {
                float k = i / 40f, a = at - k * 74, sway = 3.2f * k * wave(t * 4.2f - k * 5 + seed);
                float x = 40 + (24 + sway) * cos(a), y = 63 + (33 + sway) * sin(a);
                float wide = k < 0.12f ? 3.2f + 19 * k : 5.6f * (1 - (k - 0.12f) / 0.88f * 0.88f);
                if (layer == 0) {
                    p.disc(x + 2.5f, y + 4, wide, 0x010A10, 0.16f);
                    continue;
                }
                if (i == 10 || i == 22) {
                    for (int s = -1; s <= 1; s += 2) {
                        float fa = a + 90 + s * 90, flap = s * (28 + 12 * wave(t * 3 + i));
                        p.oval(x + cos(fa) * (wide + 2.4f) - 2 * cos(a + 90), y + sin(fa) * (wide + 2.4f) - 2 * sin(a + 90), i == 10 ? 5 : 3, 1.9f, a - 90 + 90 + flap + 90, color(body, 0xFFFFFF, 0.3f), 0.65f);
                    }
                }
                float spot = step(0.1f, 0.3f, wave(k * 13 + seed * 0.7f) + 0.5f * wave(k * 29 + seed));
                p.disc(x, y, wide, color(body, spots, spot), 1);
                p.disc(x, y, wide * 0.32f, 0xFFFFFF, 0.13f);
                if (i == 40) {
                    for (int s = -1; s <= 1; s += 2) {
                        float ta = a - 90 + s * (22 + 6 * wave(t * 4.2f - 5 + seed));
                        p.oval(x + cos(ta) * 6, y + sin(ta) * 6, 7, 2, ta, color(body, 0xFFFFFF, 0.25f), 0.8f);
                    }
                }
                if (i == 0) {
                    for (int s = -1; s <= 1; s += 2) p.disc(x + 1.6f * sin(a) + cos(a) * s * 3.4f, y - 1.6f * cos(a) + sin(a) * s * 3.4f, 1, 0x0A0A0A, 1);
                }
            }
        }
    }

    /** Swamp at night; somebody is watching. */
    public static void swamp(Paint p, float t) {
        p.sky(0x071A18, 0x123B31, 0x2C6B4E, 0x3E8A5E, 0x1B4A3A, 0x0A211C);
        p.glow(52, 34, 40, 0xCFF5B0, 0.3f);
        p.disc(52, 34, 13, 0xE6F8CC, 0.92f);
        for (int layer = 0; layer < 3; layer++) {
            int rgb = new int[]{0x2A6A50, 0x143D31, 0x061512}[layer];
            for (int i = 0; i < 5 - layer; i++) {
                float x = random(layer * 20 + i + 3) * 84 - 2, w = 2.2f + layer * 1.9f, lean = 5 * (random(layer * 20 + i + 50) - 0.5f);
                p.line(x, 112, x + lean, -4, w * 1.5f, w * 0.7f, rgb, 1);
                for (int k = 0; k < 4; k++) {
                    float y = 14 + k * 17 + 9 * random(i * 9 + k + layer), s = (k + i) % 2 == 0 ? 1 : -1, bx = x + lean * (1 - y / 112);
                    float ex = bx + s * (12 + 8 * random(i + k)), ey = y - 7;
                    p.line(bx, y, ex, ey, w * 0.55f, 0.7f, rgb, 1);
                    float hang = 7 + 9 * random(i * 3 + k), sw = 1.2f * wave(t * 0.7f + i + k);
                    p.line(ex - s * 3, ey + 1, ex - s * 3 + sw, ey + hang, 1.2f, 0.4f, rgb, 0.9f);
                }
            }
            for (int y = 40; y < 112; y++) {
                for (int x = 0; x < W; x++) {
                    p.mix(x, y, 0x5FB58A, 0.34f * step(0.42f, 0.85f, clouds(x * 0.04f + t * (0.05f + layer * 0.03f) + layer * 9, y * 0.09f, 3)) * wave((y - 40) / 72f * 3.1416f));
                }
            }
        }
        for (int y = 104; y < H; y++) {
            for (int x = 0; x < W; x++) {
                p.mix(x, y, 0x0A2A24, 0.9f);
                p.light(x, y, 0x9FE0B0, 0.2f * step(0.6f, 0.8f, noise(x * 0.09f, y * 0.8f - t * 0.7f)));
            }
        }
        float look = 1.1f * wave(t * 0.7f), up = 3 * step(-0.2f, 0.6f, wave(t * 0.45f));
        boolean blink = loop(t / 3.7f) < 0.04f;
        p.oval(26, 116 - up * 0.4f, 11, 4.5f, 0, 0x1E6B42, 1);
        for (int s = -1; s <= 1; s += 2) {
            float x = 26 + s * 6, y = 112 - up;
            p.disc(x, y, 4, 0x2A8A55, 1);
            if (blink) continue;
            p.glow(x, y, 8, 0xFFD84A, 0.35f);
            p.disc(x, y, 2.8f, 0xFFD84A, 1);
            p.oval(x + look, y, 1.9f, 1.1f, 0, 0x0B120C, 1);
        }
        p.band(119, H, 0x0A2A24, 0x04120F);
        p.ring(26, 118, 14 + 2 * wave(t), 3, 1, 0x9FE0B0, 0.35f);
        fireflies(p, t, 17, 40, 108, 0xD8FF6A);
    }

    public static void winter(Paint p, float t) {
        p.sky(0x071030, 0x12275A, 0x2F5590, 0x7FA2CC, 0xC9DCEE);
        stars(p, t, 46, 60, 400);
        p.glow(20, 24, 26, 0xDCE8FF, 0.35f);
        p.disc(20, 24, 8, 0xF6FAFF, 1);
        hills(p, 0x8FB0D4, 1, x -> 84 - 20 * noise(x * 0.06f + 2, 4) - 6 * noise(x * 0.2f, 1));
        hills(p, 0xB9D0E8, 1, x -> 94 - 10 * noise(x * 0.05f + 12, 6));
        for (int i = 0; i < 7; i++) pine(p, 4 + i * 13 + 5 * random(i), 97 + 3 * random(i + 9), 0.55f + 0.2f * random(i + 4), 0x2D5677);
        hills(p, 0xE4EEF8, 1, x -> 100 - 6 * noise(x * 0.05f + 30, 2));
        // cabin with a warm window
        float flicker = 0.85f + 0.15f * noise(t * 5, 1);
        p.poly(0x4A2B1E, 1, 42, 92, 66, 92, 66, 107, 42, 107);
        for (int i = 0; i < 4; i++) p.line(42, 95 + i * 3.6f, 66, 95 + i * 3.6f, 0.6f, 0x2E1911, 0.8f);
        p.poly(0x3A2018, 1, 59, 76, 63, 76, 63, 88, 59, 88);
        p.poly(0xF4F9FF, 1, 38, 94, 54, 80, 70, 94, 67, 95, 54, 84.5f, 41, 95);
        p.poly(0x5A3626, 1, 42, 94, 54, 84.5f, 66, 94);
        p.glow(49, 99, 15, 0xFFB24A, 0.6f * flicker);
        p.poly(0xFFD98A, 1, 46, 96, 52, 96, 52, 102, 46, 102);
        p.line(49, 96, 49, 102, 0.8f, 0x4A2B1E, 1);
        p.line(46, 99, 52, 99, 0.8f, 0x4A2B1E, 1);
        p.poly(0x2E1911, 1, 57, 97, 62, 97, 62, 107, 57, 107);
        for (int i = 0; i < 6; i++) {
            float k = loop(t * 0.16f + i / 6f);
            p.disc(61 + 5 * wave(t * 0.6f + k * 4) * k + 7 * k, 75 - 34 * k, 1.8f + 5 * k, 0xDCE6F2, 0.4f * (1 - k));
        }
        pine(p, 15, 113, 1.35f, 0x1C3F57);
        pine(p, 72, 118, 1.1f, 0x1C3F57);
        hills(p, 0xF7FBFF, 1, x -> 112 - 5 * noise(x * 0.06f + 50, 9));
        for (int i = 0; i < 80; i++) {
            float size = 0.5f + random(i + 300) * 1.1f, y = loop(random(i) + t * (0.05f + 0.07f * size)) * 136 - 4;
            float x = loop(random(i + 100) + 0.012f * t * size + 0.03f * wave(t * 0.8f + i)) * 84 - 2;
            p.disc(x, y, size, 0xFFFFFF, 0.9f);
        }
    }

    private static void pine(Paint p, float x, float bottom, float k, int rgb) {
        p.poly(0x2A1C18, 1, x - 1.4f * k, bottom, x + 1.4f * k, bottom, x + 1.2f * k, bottom - 8 * k, x - 1.2f * k, bottom - 8 * k);
        for (int i = 0; i < 4; i++) {
            float y = bottom - (5 + i * 7.5f) * k, half = (11 - i * 2.4f) * k, top = y - 12 * k;
            p.poly(rgb, 1, x - half, y, x + half, y, x, top);
            p.poly(0xF4F9FF, 0.92f, x - half * 0.55f, y - 5.4f * k, x - half * 0.2f, y - 4 * k, x + half * 0.1f, y - 5.4f * k, x + half * 0.45f, y - 4.6f * k, x, top);
        }
    }

    public static void neon(Paint p, float t) {
        p.sky(0x080118, 0x1C0640, 0x4B0F66, 0xB0267E, 0x120326, 0x05010F);
        stars(p, t, 40, 50, 610);
        p.glow(40, 50, 44, 0xFF2E93, 0.42f);
        for (int y = 26; y < 76; y++) {
            for (int x = 16; x < 64; x++) {
                float d = (float) Math.hypot(x + 0.5f - 40, y + 0.5f - 50), k = (y - 27) / 46f;
                float gap = k < 0.42f ? 0 : step(1.05f - k * 0.72f, 1.12f - k * 0.72f, loop(y / 6f - t * 0.6f));
                p.mix(x, y, ramp(k, 0xFFF27A, 0xFF9A4D, 0xFF2E93), clamp(23 - d + 0.5f) * (1 - gap));
            }
        }
        float[] top = new float[W + 1];
        for (int x = 0; x <= W; x++) top[x] = 75 - (4 + Math.abs(x - 40) * 0.42f) * (0.35f + noise(x * 0.16f, 5));
        hills(p, 0x0D0322, 1, x -> top[(int) x]);
        for (int x = 0; x < W; x++) p.line(x, top[x], x + 1, top[x + 1], 1.1f, 0x35E8FF, 0.95f);
        p.band(75, H, 0x1A0538, 0x090118);
        for (int i = 0; i < 9; i++) {
            float k = (i + loop(t * 0.9f)) / 9, y = 75 + 53 * k * k;
            p.line(0, y, W, y, 0.5f + 1.2f * k, 0xFF3FA8, 0.35f + 0.6f * k);
        }
        for (int i = -9; i <= 9; i++) p.line(40 + i * 2.6f, 75, 40 + i * 17, H, 0.5f, 1.5f, 0xFF3FA8, 0.75f);
        p.line(0, 75, W, 75, 1.4f, 0x9FF6FF, 1);
        for (int y = 72; y < 79; y++) for (int x = 0; x < W; x++) p.light(x, y, 0x35E8FF, 0.3f * (1 - Math.abs(y - 75) / 4f));
    }

    public static void ender(Paint p, float t) {
        p.sky(0x02060C, 0x061418, 0x02040A);
        for (int layer = 0; layer < 5; layer++) {
            float size = 15 - layer * 2.3f, a = layer * 33, c = cos(a), s = sin(a);
            int rgb = new int[]{0x1E7F70, 0x5B3FA8, 0x2FB59A, 0x8A5CE0, 0xA8F0E0}[layer];
            for (int i = 0; i < 26; i++) {
                float u = random(layer * 100 + i) * 170 - 85, v = loop(random(layer * 100 + i + 50) + t * (0.012f + layer * 0.006f)) * 170 - 85;
                float x = 40 + u * c - v * s, y = 64 + u * s + v * c;
                p.glow(x, y, size * 0.32f + 1, rgb, 0.3f + 0.35f * Math.abs(wave(t * 0.7f + i)));
                p.mix((int) x, (int) y, color(rgb, 0xFFFFFF, 0.5f), 0.9f);
            }
        }
        float look = 4 * wave(t * 0.5f) * Math.abs(wave(t * 0.23f)), open = loop(t / 5.1f) < 0.03f ? 0.12f : 1;
        p.glow(40, 58, 48, 0x2BE0A0, 0.35f + 0.08f * wave(t * 1.6f));
        for (int y = 30; y < 87; y++) {
            for (int x = 12; x < 69; x++) {
                float dx = x + 0.5f - 40, dy = y + 0.5f - 58, d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d > 28) continue;
                float swirl = clouds(dx * 0.09f + 3 * wave(d * 0.1f - t * 0.5f), dy * 0.09f + t * 0.12f, 3), round = (float) Math.sqrt(Math.max(0, 1 - d * d / 784));
                int c = ramp(swirl * 0.7f + round * 0.45f - 0.12f, 0x04302B, 0x0E7A62, 0x3FD9A0, 0xC8FFD8);
                p.mix(x, y, color(0x021512, c, 0.3f + 0.7f * round), clamp(27 - d + 0.5f));
            }
        }
        p.oval(40 + look, 58, 5.6f, 20 * open, 0, 0x7DFFC4, 0.55f);
        p.oval(40 + look, 58, 4.2f, 18.5f * open, 0, 0x02100C, 1);
        p.oval(31, 45, 5, 2.6f, -38, 0xFFFFFF, 0.55f);
        p.ring(40, 58, 27.5f, 27.5f, 1.4f, 0x9BFFD6, 0.6f);
        for (int i = 0; i < 18; i++) {
            float a = i * 20 + t * (24 + 14 * random(i)), r = 33 + 7 * wave(t * 0.8f + i * 1.3f);
            p.glow(40 + r * cos(a), 58 + r * 1.12f * sin(a), 3.4f, 0xC05CFF, 0.95f);
        }
    }

    public static void prism(Paint p, float t) {
        p.shade((x, y) -> {
            float u = x * 0.016f, v = y * 0.016f, q = clouds(u + t * 0.05f, v + 3, 2), r = clouds(u + 5.2f, v - t * 0.04f + 1.3f, 2);
            float n = noise(u + 1.7f * q, v + 1.7f * r + t * 0.03f), fold = 0.5f + 0.5f * wave(n * 15 + (x + y) * 0.03f + t * 0.6f);
            int c = ramp(loop(n * 1.25f + (x + y * 0.6f) * 0.003f + t * 0.035f), 0x6FF0DC, 0x5FB0FF, 0x8F7DFF, 0xE07BFF, 0xFF8FC4, 0xA98BFF, 0x6FF0DC);
            float edge = fold * fold * fold * fold;
            return color(color(color(c, 0x1B1440, 0.42f), c, fold), 0xFFFFFF, 0.75f * edge * edge);
        });
        for (int i = 0; i < 6; i++) sparkle(p, 8 + random(i + 7) * 64, 8 + random(i + 17) * 112, 7 * Math.max(0, wave(t * 1.1f + i * 1.9f)), 0xFFFFFF);
    }

    public static void soulFire(Paint p, float t) {
        p.shade((x, y) -> {
            float up = 1 - y / H, bend = 5 * wave(y * 0.045f + t * 2.1f + x * 0.03f) * up;
            float tongue = noise((x + bend) * 0.1f, y * 0.022f + t * 0.9f), small = clouds((x + bend * 1.6f) * 0.17f, y * 0.06f + t * 1.9f, 3);
            float heat = 0.5f * tongue + 0.42f * small + 0.45f - up * 1.22f - 0.16f * Math.abs(x - 40) / 40;
            return color(ramp(heat * 1.12f, 0x02060D, 0x05304A, 0x0C8CB4, 0x35E0E6, 0xCFFFF6, 0xFFFFFF), 0x0B2A4A, 0.35f * clamp(0.35f - heat));
        });
        p.glow(40, 124, 60, 0x0FA3C8, 0.25f);
        for (int i = 0; i < 20; i++) {
            float k = loop(t * (0.16f + 0.16f * random(i)) + random(i + 3)), x = 40 + (random(i + 9) - 0.5f) * 74 + 6 * wave(t * 1.4f + i + k * 5);
            float a = (1 - k) * step(0, 0.1f, k);
            p.glow(x, 108 - 108 * k, 3.4f, 0x3FE8F0, 0.7f * a);
            p.disc(x, 108 - 108 * k, 0.7f, 0xE8FFFF, a);
        }
    }

    public static void deepSea(Paint p, float t) {
        p.shade((x, y) -> {
            int c = ramp(y / H, 0x0B6A8A, 0x063A5C, 0x031B36, 0x010A18);
            float ray = noise(x * 0.11f - y * 0.035f + t * 0.12f, 3) * noise(x * 0.05f - y * 0.02f - t * 0.07f, 8);
            return color(c, 0x9FEFFF, 1.3f * ray * ray * clamp(1 - y / 96));
        });
        jelly(p, t, 24, 0, 0.055f, 13, 0xFF7AC8);
        jelly(p, t, 58, 0.45f, 0.045f, 16, 0x8C7BFF);
        jelly(p, t, 40, 0.78f, 0.065f, 9, 0x5CF0E0);
        for (int i = 0; i < 22; i++) {
            float k = loop(random(i) + t * (0.04f + 0.07f * random(i + 5))), x = random(i + 60) * W + 3 * wave(t * 1.2f + i), r = 0.8f + 1.8f * random(i + 90);
            p.ring(x, 132 - 140 * k, r, r, 0.8f, 0xBFF4FF, 0.55f);
        }
    }

    private static void jelly(Paint p, float t, float x, float phase, float speed, float size, int rgb) {
        float beat = wave(t * 2.4f + phase * 9), y = 150 - 180 * loop(phase + t * speed), w = size * (1 - 0.12f * beat), h = size * (0.82f + 0.1f * beat);
        x += 6 * wave(t * 0.4f + phase * 7);
        int light = color(rgb, 0xFFFFFF, 0.65f);
        for (int i = 0; i < 7; i++) {
            float bx = x + (i - 3) * w * 0.27f, lx = bx, ly = y;
            for (int k = 1; k <= 12; k++) {
                float q = k / 12f, nx = bx + (3.4f * wave(t * 2 - q * 5 + i) + (i - 3) * 0.6f) * q, ny = y + size * 2.5f * q * (i % 2 == 0 ? 1 : 0.75f);
                p.line(lx, ly, nx, ny, 1.2f * (1 - q) + 0.35f, i % 2 == 0 ? rgb : light, 0.75f * (1 - q * 0.75f));
                lx = nx;
                ly = ny;
            }
        }
        p.glow(x, y - h * 0.4f, size * 2.2f, rgb, 0.4f + 0.12f * beat);
        for (int py = floor(y - h - 1); py <= y + 3; py++) {
            for (int px = floor(x - w - 1); px <= x + w + 1; px++) {
                float u = (px + 0.5f - x) / w, v = (py + 0.5f - y) / h, d = (float) Math.sqrt(u * u + v * v);
                float in = clamp((1 - d) * h + 0.5f) * clamp(y + 1.6f * Math.abs(wave(u * 9)) - py);
                p.mix(px, py, color(rgb, light, step(0.55f, 1, d) * 0.9f + 0.25f * step(0.2f, 0.9f, -v)), in * (0.55f + 0.4f * d));
            }
        }
    }

    /** Slime that melts together and falls apart, like in a lava lamp. */
    public static void slime(Paint p, float t) {
        float[] bx = new float[10], by = new float[10], br = new float[10];
        for (int i = 0; i < 10; i++) {
            bx[i] = 40 + 26 * wave(t * (0.22f + 0.1f * random(i)) + i * 2.2f);
            by[i] = 64 + 62 * wave(t * (0.16f + 0.14f * random(i + 30)) + i * 1.3f);
            br[i] = 6 + 6.5f * random(i + 60);
        }
        p.shade((x, y) -> {
            float f = 0, gx = 0, gy = 0;
            for (int i = 0; i < 10; i++) {
                float dx = x - bx[i], dy = y - by[i], d = dx * dx + dy * dy + 4, k = br[i] * br[i] / d;
                f += k;
                gx += dx * k / d;
                gy += dy * k / d;
            }
            float pool = Math.max(0, (y - 112 - 3 * wave(x * 0.12f + t)) / 8), roof = Math.max(0, (9 + 4 * wave(x * 0.17f + 1) + 3 * wave(x * 0.09f - t * 0.6f) - y) / 7);
            f += pool * pool + roof * roof;
            int dark = color(0x04140A, 0x0B3A1C, y / H);
            if (f < 0.75f) return color(dark, 0x2BD96A, 0.32f * step(0.25f, 0.75f, f));
            float edge = 1 - step(0.92f, 1.5f, f), len = (float) Math.sqrt(gx * gx + gy * gy) + 1e-4f, shine = clamp((-gx - gy) / len) * edge;
            int c = ramp(clamp((f - 0.9f) / 2.4f), 0x2FC75F, 0x5BEE7E, 0xA8FF9A);
            return color(color(dark, color(c, 0xF2FFE0, shine * shine * 0.9f), step(0.75f, 1, f)), 0x0E7A38, 0.35f * edge * (1 - shine));
        });
        for (int i = 0; i < 10; i++) {
            float r = br[i] * 0.22f;
            p.disc(bx[i] - r * 1.3f, by[i] - r * 1.6f, r, 0xF6FFE8, 0.55f);
        }
    }

    // ---------- new in version 3.2 ----------

    /** A bird of fire flies up; its long tail burns behind it. */
    public static void phoenix(Paint p, float t) {
        p.shade((x, y) -> {
            float smoke = clouds(x * 0.045f, y * 0.04f + t * 0.16f, 3), low = y / H;
            int c = ramp(low + 0.35f * (smoke - 0.5f), 0x0E0312, 0x2C0718, 0x6A1420, 0xA32A18, 0x3A0A14);
            return color(c, 0xFF7A2A, 0.35f * step(0.55f, 0.85f, smoke) * low);
        });
        float flap = wave(t * 2.1f), cy = 50 - 3 * flap;
        p.glow(40, cy, 54, 0xFF6A1A, 0.5f + 0.07f * wave(t * 5));
        for (int i = -2; i <= 2; i++) {
            float lx = 40 + i, ly = cy + 9, x = lx, y = ly;
            for (int k = 1; k <= 18; k++) {
                float q = k / 18f;
                x = 40 + i * (1.5f + 13 * q) + 4.5f * q * wave(t * 2.1f - q * 4.5f + i * 0.6f);
                y = cy + 9 + (62 - 8 * Math.abs(i)) * q;
                p.line(lx, ly, x, y, 3.4f - 1.9f * q, ramp(q, 0xFFF0A8, 0xFFB52E, 0xFF6A1C, 0xD6301C), 1);
                lx = x;
                ly = y;
            }
            p.glow(x, y, 7, 0xFFA03C, 0.6f);
            p.oval(x, y, 2.6f, 4.2f, 0, 0xFF7A1E, 1);
            p.oval(x, y + 0.4f, 1.4f, 2.2f, 0, 0xFFF2B0, 1);
        }
        for (int s = -1; s <= 1; s += 2) {
            for (int layer = 0; layer < 3; layer++) {
                for (int i = 12 - layer; i >= 0; i--) {
                    float q = i / 12f, bx = 40 + s * (3 + 19 * q), by = cy - 3 - (15 + 8 * flap) * wave(q * 1.9f);
                    float a = lerp(86, -44, q) - 14 * flap * q, len = (12 + 13 * q) * (1 - 0.3f * layer) + wave(t * 3 + i);
                    int c = layer == 0 ? color(0xE8421C, 0xB0122A, q) : layer == 1 ? color(0xFF9A2A, 0xFF6A1E, q) : 0xFFE27A;
                    p.line(bx, by, bx + s * cos(a) * len, by + sin(a) * len, 4.6f - layer, 1.2f, c, 1);
                }
            }
        }
        p.oval(40, cy + 3, 4.6f, 9.5f, 0, 0xFF9A2A, 1);
        p.oval(40, cy + 4, 2.8f, 7, 0, 0xFFE07A, 1);
        p.line(40, cy - 4, 41, cy - 13, 5, 3.6f, 0xFF8A22, 1);
        for (int i = 0; i < 4; i++) p.line(40, cy - 14, 33 - i * 1.3f + wave(t * 4 + i), cy - 20 + i * 2.6f, 1.8f, 0.5f, i % 2 == 0 ? 0xFFE27A : 0xFF5A1C, 1);
        p.disc(41, cy - 14, 3.7f, 0xFFB02E, 1);
        p.poly(0x5A1A10, 1, 44, cy - 15.6f, 50, cy - 12.6f, 44, cy - 12);
        p.disc(42.2f, cy - 14.8f, 1, 0x200408, 1);
        for (int i = 0; i < 26; i++) {
            float k = loop(t * (0.14f + 0.2f * random(i)) + random(i + 30)), x = random(i + 60) * W + 7 * wave(t * 1.1f + i + 4 * k), a = wave(k * 3.1416f);
            p.glow(x, 132 - 136 * k, 3, 0xFF8A2C, 0.7f * a);
            p.disc(x, 132 - 136 * k, 0.6f, 0xFFF0B8, a);
        }
    }

    private static final String[] TOAD = {"..#..#..", ".#w##w#.", ".######.", "#.####.#", ".######.", ".#.##.#.", "#......#", "........"},
            CAR = {"..aaaa..", ".abbbba.", "aaaaaaaa", "aaaaaaaa", ".oo..oo.", "........"};

    private static void sprite(Paint p, String[] rows, int x, int y, boolean mirror, int main, int second) {
        for (int v = 0; v < rows.length; v++) {
            for (int u = 0; u < 8; u++) {
                int c = switch (rows[v].charAt(mirror ? 7 - u : u)) {
                    case '#', 'a' -> main;
                    case 'w', 'b' -> second;
                    case 'o' -> 0x15151C;
                    default -> -1;
                };
                if (c >= 0) p.mix(x + u, y + v, c, 1);
            }
        }
    }

    /** An old arcade game: the frog hops over the road and the river, again and again. */
    public static void arcade(Paint p, float t) {
        // one hop for every row, and a short break at the top
        float hop = 0.42f, round = 15 * hop, time = loop(t / round) * round;
        int row = (int) (time / hop);
        float now = time / hop - row, fx = 4.5f, landed = 4.5f;
        float[] speed = new float[16];
        int[] gap = {5, 5, 6, 5, 6, 5};
        for (int r = 0; r < 12; r++) {
            int lane = r < 6 ? r - 1 : r - 7;
            if (r % 6 == 0) continue;
            int g = gap[r % 6];
            speed[r] = (r % 2 == 0 ? 1 : -1) * g * (2 + lane % 3) / round;
        }
        p.sky(0x05060E, 0x05060E);
        for (int r = 0; r < 14; r++) {
            int y = 118 - r * 8;
            boolean river = r > 6 && r < 12, road = r > 0 && r < 6;
            for (int v = 0; v < 8; v++) for (int x = 0; x < W; x++) {
                int c = river ? noise(x * 0.12f + t * 0.8f + r * 5, v * 0.7f + r) > 0.62f ? 0x2F6BE0 : 0x1B3FA8 : road ? 0x17171F : (x * 7 + v * 13 + r) % 11 == 0 ? 0x46D07A : 0x1F8F4A;
                p.mix(x, y + v, c, 1);
                if (road && r > 1 && v == 7 && x / 4 % 2 == 0) p.mix(x, y + v, 0x6A6A78, 1);
            }
        }
        for (int r = 1; r <= row; r++) if (r > 6 && r < 12) landed += speed[r] * (r < row ? hop : now * hop);
        fx = landed;
        // everything that drives or swims is where the frog needs it at the right time
        float at = 4.5f;
        for (int r = 1; r < 12; r++) {
            if (r == 6) continue;
            int g = gap[r % 6], y = 119 - r * 8;
            boolean river = r > 6;
            float x = at + speed[r] * (time - r * hop - (river ? 0 : hop / 2)) + (river ? 0 : g / 2f);
            if (river) at += speed[r] * hop;
            x = loop(x / g) * g - g;
            for (int i = 0; i < 4; i++, x += g) {
                int px = Math.round(x * 8);
                if (!river) {
                    sprite(p, CAR, px - 4, y + 1, speed[r] < 0, new int[]{0xFF4A5E, 0xFFC93A, 0x5AC8FF, 0xC77BFF, 0xFF8A3C}[r % 5], 0xD8F4FF);
                    p.mix(px + (speed[r] > 0 ? 4 : -5), y + 3, 0xFFFFB0, 1);
                    continue;
                }
                for (int u = -11; u < 11; u++) for (int v = 0; v < 6; v++) {
                    if ((u == -11 || u == 10) && (v == 0 || v == 5)) continue;
                    p.mix(px + u, y + v, r % 2 == 0 ? v == 0 ? 0xB98152 : (u + v * 5) % 7 == 0 ? 0x5E3A20 : 0x8A5A32 : (u + 11) % 7 == 6 ? 0x1B3FA8 : v == 0 || v == 5 ? 0x2FA85A : 0x54D67E, 1);
                }
            }
        }
        float jump = row < 13 ? Math.max(0, now - 0.55f) / 0.45f : 0;
        int y = Math.round(118 - (row + jump) * 8 - 4 * wave(jump * 3.1416f));
        if (row < 14) sprite(p, TOAD, Math.round(fx * 8) - 4, y, false, 0x7CFF9E, 0xFFFFFF);
        // the home of the frog, and the points
        for (int i = 0; i < 5; i++) p.glow(8 + i * 16, 10, 5, 0x3DDC84, 0.35f + 0.3f * (row > 12 && (int) (t * 8) % 2 == 0 ? 1 : 0));
        number(p, (int) (t / round) % 90 * 150 + row * 10 + 10, 78, 1, 0xFFF27A);
        for (int i = 0; i < 3; i++) p.disc(5 + i * 7, 4, 2, 0x3DDC84, 1);
        for (int v = 0; v < H; v += 2) for (int x = 0; x < W; x++) p.mix(x, v, 0, 0.24f);
        for (int v = 0; v < H; v++) for (int x = 0; x < W; x++) p.mix(x, v, 0, 0.5f * step(0.75f, 1.35f, (float) Math.hypot((x - 40) / 40f, (v - 64) / 64f)));
    }

    private static final int[] DIGITS = {0x7B6F, 0x2C97, 0x73E7, 0x73CF, 0x5BC9, 0x79CF, 0x79EF, 0x7249, 0x7BEF, 0x7BCF};

    private static void number(Paint p, int value, int right, int y, int rgb) {
        for (int n = 0, v = value; n < 5; n++, v /= 10) for (int i = 0; i < 15; i++) if ((DIGITS[v % 10] >> 14 - i & 1) == 1) p.mix(right - 3 - n * 4 + i % 3, y + i / 3, rgb, 1);
    }

    /** One wheel with teeth, made of worn brass. */
    private static void gear(Paint p, float cx, float cy, float r, int teeth, float turn, int spokes, int dark, int high) {
        for (int y = floor(cy - r - 4); y <= cy + r + 4; y++) {
            for (int x = floor(cx - r - 4); x <= cx + r + 4; x++) {
                float dx = x + 0.5f - cx, dy = y + 0.5f - cy, d = (float) Math.hypot(dx, dy), a = (float) Math.toDegrees(Math.atan2(dy, dx)) - turn;
                float tooth = clamp((cos(a * teeth) + 0.25f) * 2.4f), edge = r - 1.6f + 3.4f * tooth, in = clamp(edge - d + 0.5f);
                if (d > r + 3) continue;
                // the space between the spokes
                float inner = r * 0.34f, outer = r * 0.72f, off = Math.abs(loop(a * spokes / 360 + 0.5f) - 0.5f) * 360 / spokes;
                if (spokes > 0) in *= 1 - clamp(d - inner + 0.5f) * clamp(outer - d + 0.5f) * clamp((float) Math.toRadians(off) * d - r * 0.07f + 0.5f);
                in *= clamp(d - r * 0.12f + 0.5f);
                float shine = 0.5f + 0.5f * cos((float) Math.toDegrees(Math.atan2(dy, dx)) * 2 + 90), rim = clamp(1 - Math.abs(d - outer) / 1.2f) + clamp(1 - Math.abs(d - inner) / 1.2f) + clamp(1 - Math.abs(d - edge) / 1.3f);
                int c = color(color(dark, high, 0.2f + 0.55f * shine + 0.15f * noise(x * 0.3f, y * 0.3f)), 0xFFF0C0, 0.45f * clamp(rim) * (dx + dy < 0 ? 1 : 0.15f));
                p.mix(x + 1, y + 2, 0x05030A, 0.35f * in);
                p.mix(x, y, c, in);
            }
        }
    }

    /** The inside of a big old clock. */
    public static void clockwork(Paint p, float t) {
        p.shade((x, y) -> color(0x120C12, 0x35202A, 0.75f * clouds(x * 0.06f, y * 0.06f, 3) * (1 - 0.5f * y / H)));
        p.glow(40, 40, 56, 0xFFB45A, 0.16f);
        float turn = t * 9;
        gear(p, 8, 88, 21, 20, turn, 5, 0x3A2A33, 0x6E5560);
        gear(p, 70, 12, 19, 18, -turn * 1.1f, 4, 0x3A2A33, 0x6E5560);
        gear(p, 74, 78, 17, 16, turn * 1.2f, 4, 0x4A2E22, 0x9C6238);
        gear(p, 10, 14, 15, 14, turn * 1.4f, 4, 0x4A2E22, 0x9C6238);
        gear(p, 52, 108, 22, 22, -turn, 6, 0x5E3C16, 0xD9A03E);
        gear(p, 23, 117, 10.5f, 10, turn * 2.2f + 9, 3, 0x6A2E1C, 0xE0824A);
        // the face
        p.disc(41, 46, 25, 0x0A0608, 0.5f);
        p.disc(40, 44, 25, 0x7A4E1C, 1);
        p.disc(40, 44, 23.6f, 0xE8B654, 1);
        p.disc(40, 44, 21.6f, 0x5A3812, 1);
        p.disc(40, 44, 20.8f, 0xF3E6C6, 1);
        p.glow(34, 36, 18, 0xFFFFFF, 0.12f);
        for (int i = 0; i < 60; i++) {
            float a = i * 6, in = i % 5 == 0 ? 16.4f : 18.6f;
            p.line(40 + in * cos(a), 44 + in * sin(a), 40 + 19.8f * cos(a), 44 + 19.8f * sin(a), i % 15 == 0 ? 2.4f : i % 5 == 0 ? 1.4f : 0.5f, 0x3A2418, 1);
        }
        gear(p, 40, 50, 6.4f, 12, -turn * 3, 3, 0x8A5A1E, 0xF0C062);
        // it runs a little too fast
        float tick = (float) Math.floor(t * 2), jerk = tick + step(0, 0.25f, loop(t * 2));
        hand(p, t * 0.9f - 60, 10.5f, 2.6f, 0x2A1A14);
        hand(p, t * 10.8f + 20, 15.5f, 1.8f, 0x2A1A14);
        hand(p, jerk * 6, 17.5f, 0.9f, 0xC2301E);
        p.disc(40, 44, 1.9f, 0xE8B654, 1);
        for (int i = 0; i < 5; i++) {
            float k = loop(t * 0.22f + i / 5f);
            p.disc(66 + 6 * wave(k * 5 + i) + 4 * k, 126 - 46 * k, 2 + 7 * k, 0xE8DCD0, 0.16f * (1 - k) * step(0, 0.15f, k));
        }
    }

    private static void hand(Paint p, float degrees, float len, float width, int rgb) {
        p.line(40 - 3.4f * cos(degrees), 44 - 3.4f * sin(degrees), 40 + len * cos(degrees), 44 + len * sin(degrees), width, width * 0.5f, rgb, 1);
    }

    /** Broken black china that was put together again with gold. */
    public static void kintsugi(Paint p, float t) {
        int n = 15;
        float[] sx = new float[n], sy = new float[n];
        for (int i = 0; i < n; i++) {
            sx[i] = (i % 3 + 0.15f + 0.7f * random(i * 3 + 500)) * W / 3;
            sy[i] = (i / 3 + 0.1f + 0.8f * random(i * 3 + 501)) * H / 5;
        }
        p.shade((x, y) -> {
            float wx = x + 5 * (noise(x * 0.12f, y * 0.12f) - 0.5f), wy = y + 5 * (noise(x * 0.12f + 40, y * 0.12f) - 0.5f), a = 1e9f, b = 1e9f;
            int own = 0, other = 0;
            for (int i = 0; i < n; i++) {
                float dx = wx - sx[i], dy = wy - sy[i], d = dx * dx + dy * dy;
                if (d < a) {
                    b = a;
                    other = own;
                    a = d;
                    own = i;
                } else if (d < b) {
                    b = d;
                    other = i;
                }
            }
            // how far it is to the crack between the two nearest pieces
            float far = (b - a) / (2 * (float) Math.hypot(sx[own] - sx[other], sy[own] - sy[other]) + 1e-3f), wide = 1.1f + 1.1f * noise(x * 0.09f + 7, y * 0.09f);
            float tone = random(own + 90), sheen = step(0.86f, 1, wave((x * 0.7f + y) * 0.035f + tone * 5 + t * 0.35f));
            int glaze = color(color(0x0B0C12, 0x1B1E2C, tone), 0x5A6C9A, 0.28f * sheen + 0.12f * (1 - y / H));
            // some pieces still have their painted waves
            if (own * 5 % 7 < 3) {
                float ry = y / 5, line = (float) Math.floor(ry), cx = (float) Math.floor(x / 10 + (line % 2) * 0.5f) * 10 + 5 - (line % 2) * 5, r = (float) Math.hypot(x - cx, y - (line + 1) * 5) * 1.0f;
                glaze = color(glaze, 0x4F86D8, 0.55f * clamp(1 - Math.abs(loop(r / 2.6f) - 0.5f) * 4) * (r < 6 ? 1 : 0));
            }
            float light = 0.55f + 0.45f * wave((float) Math.hypot(x - 40, y - 64) * 0.09f - t * 1.7f), metal = clouds(x * 0.35f, y * 0.35f, 2);
            int gold = color(ramp(clamp(metal * 0.8f + 0.35f * light), 0x7A4A10, 0xD99A2B, 0xFFD873, 0xFFF8DC), 0xFFFFFF, 0.35f * light * light);
            int c = color(glaze, 0xFFB02E, 0.4f * light * step(6, 0, far));
            c = color(c, 0x050308, 0.5f * step(wide + 1.6f, wide, far));
            return color(c, gold, clamp(wide - far + 0.4f));
        });
        for (int i = 0; i < 5; i++) sparkle(p, 6 + random(i + 540) * 68, 8 + random(i + 550) * 112, 5 * Math.max(0, wave(t * 1.2f + i * 2.3f)), 0xFFF0C0);
    }

    /** Fireworks over the city at midnight. */
    public static void fireworks(Paint p, float t) {
        p.sky(0x03040F, 0x0A0E2A, 0x1B1C4A, 0x3A2A5E);
        stars(p, t, 34, 60, 1300);
        int[] colors = {0xFFD45A, 0xFF5A7E, 0x5AD8FF, 0x7CFF9E, 0xC88AFF, 0xFFFFFF};
        float flash = 0;
        for (int i = 0; i < 6; i++) {
            float at = t / 2.7f + i * 0.317f, k = loop(at);
            int n = (int) Math.floor(at) * 11 + i * 97, c = colors[Math.floorMod(n, 6)], d = colors[Math.floorMod(n / 3 + 2, 6)], kind = Math.floorMod(n, 3);
            float x = 12 + 56 * random(n), y = 14 + 44 * random(n + 1), size = 15 + 9 * random(n + 2);
            if (k < 0.3f) {
                float q = k / 0.3f, up = lerp(104, y, 1 - (1 - q) * (1 - q));
                p.line(x + wave(q * 14), up + 9 * (1 - q), x, up, 0.4f, 1.3f, 0xFFE8B0, 0.8f);
                p.glow(x, up, 4, 0xFFC870, 0.7f);
                continue;
            }
            float q = (k - 0.3f) / 0.7f, open = 1 - (float) Math.pow(1 - q, 3.2), gone = 1 - q * q;
            flash += Math.max(0, 1 - q * 7) * 0.5f;
            p.glow(x, y, size * 1.7f, c, 0.5f * Math.max(0, 1 - q * 2.2f));
            int rays = kind == 2 ? 22 : 30;
            for (int r = 0; r < rays; r++) {
                float a = r * 360f / rays + n * 17, far = size * open * (kind == 1 ? (r % 2 == 0 ? 1 : 0.55f) : kind == 2 ? 1 : 0.35f + 0.65f * (float) Math.sqrt(random(n + r * 3)));
                float back = far * (kind == 0 ? 0.62f : 0.76f), fall = (kind == 0 ? 15 : 7) * q * q;
                float px = x + cos(a) * far, py = y + sin(a) * far + fall;
                p.line(x + cos(a) * back, y + sin(a) * back + fall * 0.6f, px, py, 0.3f, 1.1f, kind == 1 && r % 2 == 1 ? d : c, gone * 0.9f);
                if (q > 0.35f && random(n + r + (int) (t * 14)) > 0.55f) p.light((int) px, (int) py, 0xFFFFFF, gone);
            }
        }
        // the city, lit up by every bang
        flash = Math.min(1, flash);
        int x = -2;
        for (int i = 0; x < W; i++) {
            int w = 7 + (int) (6 * random(i + 1400)), top = 88 - (int) (22 * random(i + 1420) * (i % 2 == 0 ? 1 : 0.5f));
            for (int u = x; u < x + w; u++) for (int y = top; y < 112; y++) p.mix(u, y, color(i % 2 == 0 ? 0x0C0E22 : 0x141633, 0x5A5A9A, 0.35f * flash), 1);
            if (i % 3 == 0) p.line(x + w / 2f, top, x + w / 2f, top - 8, 0.9f, 0x0C0E22, 1);
            for (int u = x + 1; u < x + w - 1; u += 2) for (int y = top + 2; y < 109; y += 3) {
                int lamp = u * 31 + y * 17;
                if (random(lamp) > 0.52f && random(lamp + (int) (t * 0.3f + random(lamp)) * 7) > 0.2f) p.mix(u, y, random(lamp + 3) > 0.8f ? 0x9FE0FF : 0xFFD27A, 0.9f);
            }
            x += w;
        }
        // the river mirrors all of it
        int[] px = new int[W * H];
        p.copyTo(px);
        for (int y = 112; y < H; y++) for (int u = 0; u < W; u++) {
            int from = Math.floorMod(Math.round(u + 1.6f * wave(y * 1.3f + t * 3)), W), up = Math.max(0, 111 - (y - 112) * 6);
            p.mix(u, y, color(px[up * W + from] & 0xFFFFFF, 0x070A20, 0.42f + 0.02f * (y - 112)), 1);
        }
        for (int u = 0; u < W; u++) p.mix(u, 112, 0x05060F, 0.7f);
    }

    /** A black cat on the roof watches the moon. */
    public static void nightCat(Paint p, float t) {
        p.sky(0x060A24, 0x101B48, 0x25356E, 0x4A5590, 0x6A6AA0);
        stars(p, t, 50, 90, 1500);
        float meteor = loop(t / 6.5f) * 7;
        if (meteor < 1) p.line(72 - 50 * meteor, 8 + 26 * meteor, 72 - 50 * meteor + 13, 8 + 26 * meteor - 7, 1.6f, 0.2f, 0xFFFFFF, wave(meteor * 3.1416f));
        p.glow(40, 50, 52, 0xFFF0C0, 0.4f);
        p.disc(40, 50, 27, 0xFFF3CF, 1);
        p.disc(31, 42, 4.6f, 0xEEDDAE, 0.8f);
        p.disc(52, 38, 3.4f, 0xEEDDAE, 0.7f);
        p.disc(55, 60, 5.4f, 0xEEDDAE, 0.7f);
        p.disc(28, 62, 2.6f, 0xEEDDAE, 0.7f);
        for (int i = 0; i < 3; i++) {
            float x = loop(random(i + 1560) + t * (0.008f + 0.006f * i)) * 130 - 25, y = 30 + i * 21;
            for (int k = 0; k < 5; k++) p.oval(x + k * 5 - 10, y + (k % 2) * 1.4f, 7 - Math.abs(k - 2), 2.6f, 0, 0x8A92C4, 0.3f);
        }
        // roofs far away
        hills(p, 0x1B2350, 1, x -> 101 - 8 * Math.max(0, 1 - Math.abs(loop(x / 22) - 0.5f) * 2.6f));
        for (int i = 0; i < 9; i++) {
            float x = 4 + i * 9 + 3 * random(i + 1580), on = random(i + 1590 + (int) (t * 0.2f + random(i))) > 0.3f ? 1 : 0.1f;
            p.glow(x, 105, 4, 0xFFC45A, 0.35f * on);
            p.disc(x, 105, 1, 0xFFE09A, on);
        }
        // the roof
        for (int y = 104; y < H; y++) for (int x = 0; x < W; x++) {
            float top = 108 + 0.16f * Math.abs(x - 34);
            if (y < top) continue;
            float v = (y - top) / 5, line = (float) Math.floor(v), u = loop(x / 8f + (line % 2) * 0.5f), low = v - line;
            float round = (float) Math.sqrt(sq(u - 0.5f) * 3.4f + sq(low - 0.3f));
            int c = color(0x2A2F62, 0x151937, clamp(low * 0.9f + 0.1f * line));
            p.mix(x, y, color(c, 0x7C86C8, 0.55f * clamp(1 - Math.abs(round - 0.62f) * 9)), clamp(y - top + 1));
        }
        for (int s = 0; s < 6; s++) {
            float k = loop(t * 0.13f + s / 6f);
            p.disc(70 + 5 * wave(t * 0.7f + k * 5) - 9 * k, 94 - 46 * k, 2 + 6 * k, 0xA8AEDA, 0.32f * (1 - k) * step(0, 0.12f, k));
        }
        p.poly(0x12163A, 1, 65, 96, 76, 96, 76, 118, 65, 118);
        p.poly(0x1F2554, 1, 63.5f, 93, 77.5f, 93, 77.5f, 97, 63.5f, 97);
        // the cat: tail, body, head
        int cat = 0x090A18;
        float lx = 43, ly = 106, look = 2.2f * step(0.2f, 0.6f, wave(t * 0.5f)) - 2.2f * step(0.2f, 0.6f, -wave(t * 0.5f));
        for (int k = 1; k <= 16; k++) {
            float q = k / 16f, x = 43 + 15 * wave(q * 1.7f), y = 106 - 20 * q * q + 3 + 3 * wave(t * 1.6f - q * 3) * q;
            x += 5 * q * q * wave(t * 1.6f - q * 2.2f);
            p.line(lx, ly, x, y, 3.6f - 1.4f * q, cat, 1);
            lx = x;
            ly = y;
        }
        float breath = 0.4f * wave(t * 1.7f);
        p.oval(33, 98, 8.4f + breath, 12, 0, cat, 1);
        p.oval(35, 104, 11, 6.4f, 0, cat, 1);
        for (int s = -1; s <= 1; s += 2) {
            float x = 32 + look * 0.5f + s * 5.4f, tip = s * (1 + (loop(t / 2.9f + s * 0.2f) < 0.05f ? 1.6f : 0));
            p.poly(cat, 1, x - 3.2f, 81, x + 3.2f, 81, x + tip, 72.6f);
            p.poly(0x3A2A48, 1, x - 1.4f, 80, x + 1.4f, 80, x + tip * 0.8f, 75.4f);
        }
        p.oval(32 + look * 0.5f, 84.5f, 9, 7.4f, 0, cat, 1);
        boolean blink = loop(t / 4.1f) < 0.045f;
        for (int s = -1; s <= 1; s += 2) {
            float x = 32 + look + s * 3.7f;
            if (blink) p.line(x - 1.8f, 84.6f, x + 1.8f, 84.6f, 0.8f, 0x5A7A3A, 1);
            else {
                p.glow(x, 84, 6, 0xB8FF5A, 0.4f);
                p.oval(x, 84, 2.2f, 2.5f, 0, 0xC8FF6A, 1);
                p.oval(x + look * 0.25f, 84, 0.7f, 2.1f, 0, 0x0A0F08, 1);
            }
            for (int k = 0; k < 2; k++) p.line(32 + look + s * 3, 87.4f + k, 32 + look + s * 12, 86 + k * 2.6f, 0.35f, 0x9AA0C8, 0.7f);
        }
        p.disc(32 + look, 86.8f, 0.9f, 0xE88AA0, 1);
    }

    private static float sq(float v) {
        return v * v;
    }

    /** City lights behind a window in the rain. */
    public static void rain(Paint p, float t) {
        float storm = loop(t / 9), flash = storm < 0.012f || storm > 0.03f && storm < 0.045f ? 1 : 0;
        p.sky(color(0x070B1C, 0x8A9AD8, 0.6f * flash), color(0x101A36, 0x9AA8E0, 0.5f * flash), 0x2A2748, 0x3E2A44, 0x1A1426);
        int[] c = {0xFF9A3C, 0xFF5A6E, 0x5AB8FF, 0xFFD27A, 0x7CF0C8, 0xFF7AD0};
        for (int i = 0; i < 26; i++) {
            float x = loop(random(i + 1700) + t * (i % 3 == 0 ? 0.02f : 0.002f) * (i % 2 == 0 ? 1 : -1)) * 100 - 10, y = 34 + 82 * random(i + 1730), r = 4 + 6.5f * random(i + 1760);
            float on = 0.75f + 0.25f * wave(t * (0.4f + random(i)) + i);
            p.disc(x, y, r, c[i % 6], 0.36f * on);
            for (int v = floor(y - r - 1); v <= y + r + 1; v++) for (int u = floor(x - r - 1); u <= x + r + 1; u++) {
                float d = (float) Math.hypot(u + 0.5f - x, v + 0.5f - y);
                p.light(u, v, c[i % 6], 0.13f * on * clamp(1 - Math.abs(d - r + 0.8f)));
            }
        }
        // small drops that stay
        for (int i = 0; i < 120; i++) {
            float x = random(i + 1800) * W, y = random(i + 1930) * H, r = 0.5f + 1.1f * random(i + 2060);
            p.disc(x, y + 0.3f, r, 0x05070F, 0.42f);
            p.light((int) (x - r * 0.3f), (int) (y - r * 0.4f), 0xDCE8FF, 0.55f);
        }
        // big ones that run down, stop, and run on
        for (int i = 0; i < 9; i++) {
            float at = t * (0.09f + 0.07f * random(i + 2200)) + random(i + 2220), k = loop(at);
            int n = (int) Math.floor(at) * 13 + i;
            float steps = k * 6, go = (float) Math.floor(steps) + step(0.45f, 1, loop(steps)), y = -8 + go / 6 * 150, x = 5 + 70 * random(n + 2240), r = 1.9f + 1.2f * random(n + 2260);
            float lx = x + 1.6f * wave((y - 46) * 0.1f + n), ly = y - 46;
            for (int s = 1; s <= 14; s++) {
                float yy = y - 46 + s * 46 / 14f, xx = x + 1.6f * wave(yy * 0.1f + n);
                p.line(lx, ly, xx, yy, r * 1.1f * s / 14, 0xBFD0F4, 0.17f * s / 14);
                lx = xx;
                ly = yy;
            }
            p.oval(lx, y, r, r * 1.45f, 0, 0x070A16, 0.6f);
            p.oval(lx, y + r * 0.5f, r * 0.75f, r * 0.75f, 0, 0xFFC98A, 0.35f);
            p.disc(lx - r * 0.35f, y - r * 0.6f, r * 0.34f, 0xFFFFFF, 0.95f);
        }
        // the frame of the window
        p.line(40, 0, 40, H, 4, 0x15131F, 1);
        p.line(0, 58, W, 58, 4, 0x15131F, 1);
        p.line(38.4f, 0, 38.4f, H, 0.8f, 0x55527A, 1);
        p.line(0, 56.4f, W, 56.4f, 0.8f, 0x55527A, 1);
    }

    /** A church window; the sun moves past behind it. */
    public static void glass(Paint p, float t) {
        int[] rose = {0xFFD23C, 0xE2304A, 0x2F6BE8, 0x8A3CE0, 0x23B07A, 0xFF8A2C}, cool = {0x1F56C8, 0x2B8FE0, 0x6A35C8, 0x1AA88A, 0xC22A52, 0xF0B43A};
        float sun = loop(t * 0.055f) * 260 - 90;
        p.shade((x, y) -> {
            float dx = x - 40, dy = y - 40, d = (float) Math.hypot(dx, dy), a = (float) Math.toDegrees(Math.atan2(dy, dx)) + 360;
            int c;
            float lead;
            if (d < 35.5f) {
                // the rose: rings of petals
                int ring = d < 6 ? 0 : d < 17 ? 1 : d < 28 ? 2 : 3, parts = new int[]{1, 8, 16, 24}[ring];
                float low = new float[]{0, 6, 17, 28}[ring], top = new float[]{6, 17, 28, 35.5f}[ring], at = a * parts / 360 + (ring == 2 ? 0.5f : 0), off = Math.abs(loop(at) - 0.5f);
                int n = (int) Math.floor(at) % parts, more = 0;
                lead = Math.min(Math.min(d - low, top - d), ring == 0 ? 9 : (0.5f - off) * 6.2832f * d / parts);
                if (ring > 0 && ring < 3) {
                    // a round tip on every petal, and a drop of light in it
                    float mid = (low + top) / 2, u = (off * 2) * (off * 2) * 5;
                    lead = Math.min(lead, Math.abs(top - 1.6f - u - d) + 0.25f);
                    if (d > top - 1.6f - u) more = 3;
                    else if (Math.abs(d - mid) < 2.6f && off < 0.14f) more = 2;
                }
                c = rose[(ring * 2 + n % 2 * (ring + 1) + more) % 6];
            } else {
                // panes like diamonds around it and in the three windows below
                float u = (x + y) / 9, v = (x - y) / 9 + 40, e = Math.min(Math.min(loop(u), 1 - loop(u)), Math.min(loop(v), 1 - loop(v))) * 6.4f;
                int n = (int) Math.floor(u) * 7 + (int) Math.floor(v) * 3;
                c = cool[Math.floorMod(n, 6)];
                lead = e;
                if (y > 78) {
                    float cx = 13.5f + 26.5f * Math.min(2, (float) Math.floor(x / 26.7f)), px = Math.abs(x - cx), roof = 90 - (float) Math.sqrt(Math.max(0, 121 - px * px));
                    float wall = Math.min(11 - px, y < 90 ? y - roof : 9);
                    if (wall < 0) return color(0x120E16, 0x2E2734, noise(x * 0.4f, y * 0.4f));
                    lead = Math.min(e, wall);
                } else if (d < 38.5f) return color(0x1A141E, 0x40364A, 0.4f + 0.6f * noise(x * 0.5f, y * 0.5f));
            }
            float beam = (x + y * 0.55f - sun) / 26, sunny = (float) Math.exp(-beam * beam), grain = noise(x * 0.45f + 3, y * 0.45f), wobble = clouds(x * 0.11f, y * 0.11f + t * 0.05f, 2);
            int lit = color(color(0x05040A, c, 0.42f + 0.3f * wobble + 0.55f * sunny), 0xFFFFFF, 0.1f * grain + 0.3f * sunny * grain);
            return color(0x0A080D, lit, step(0.25f, 1.15f, lead));
        });
        for (int i = 0; i < 14; i++) {
            float x = random(i + 2400) * W + 6 * wave(t * 0.3f + i), y = loop(random(i + 2420) - t * 0.018f) * H, d = (x + y * 0.55f - sun) / 26;
            p.light((int) x, (int) y, 0xFFF4D0, 0.75f * (float) Math.exp(-d * d));
        }
    }
}
