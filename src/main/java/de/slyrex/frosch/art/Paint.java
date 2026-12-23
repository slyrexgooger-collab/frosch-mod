package de.slyrex.frosch.art;

import java.util.Arrays;

/**
 * A small picture that is painted with soft shapes and light. Pure Java, so everything painted with
 * it can be checked without the game. Colors are 0xRRGGBB, the origin is at the top left.
 */
public final class Paint {
    public interface Shader {
        int at(float x, float y);
    }

    public final int w, h;
    private final float[] r, g, b;

    public Paint(int w, int h) {
        this.w = w;
        this.h = h;
        r = new float[w * h];
        g = new float[w * h];
        b = new float[w * h];
    }

    /** The finished pixels as 0xFFRRGGBB, row by row. */
    public void copyTo(int[] out) {
        for (int i = 0; i < out.length; i++) out[i] = 0xFF000000 | to8(r[i]) << 16 | to8(g[i]) << 8 | to8(b[i]);
    }

    private static int to8(float v) {
        return v <= 0 ? 0 : v >= 1 ? 255 : (int) (v * 255 + 0.5f);
    }

    // ---------- filling ----------

    /** Colors from top to bottom, evenly spaced. */
    public void sky(int... colors) {
        for (int y = 0; y < h; y++) rows(y, y + 1, ramp((y + 0.5f) / h, colors));
    }

    /** Colors from y1 down to y2. */
    public void band(int y1, int y2, int... colors) {
        for (int y = Math.max(0, y1); y < Math.min(h, y2); y++) rows(y, y + 1, ramp((y - y1 + 0.5f) / (y2 - y1), colors));
    }

    private void rows(int y1, int y2, int rgb) {
        Arrays.fill(r, y1 * w, y2 * w, (rgb >> 16 & 255) / 255f);
        Arrays.fill(g, y1 * w, y2 * w, (rgb >> 8 & 255) / 255f);
        Arrays.fill(b, y1 * w, y2 * w, (rgb & 255) / 255f);
    }

    public void shade(Shader s) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = s.at(x + 0.5f, y + 0.5f), i = y * w + x;
                r[i] = (rgb >> 16 & 255) / 255f;
                g[i] = (rgb >> 8 & 255) / 255f;
                b[i] = (rgb & 255) / 255f;
            }
        }
    }

    /** Lays a color over one pixel. */
    public void mix(int x, int y, int rgb, float a) {
        if (x < 0 || y < 0 || x >= w || y >= h || a <= 0) return;
        if (a > 1) a = 1;
        int i = y * w + x;
        r[i] += ((rgb >> 16 & 255) / 255f - r[i]) * a;
        g[i] += ((rgb >> 8 & 255) / 255f - g[i]) * a;
        b[i] += ((rgb & 255) / 255f - b[i]) * a;
    }

    /** Adds light to one pixel. */
    public void light(int x, int y, int rgb, float a) {
        if (x < 0 || y < 0 || x >= w || y >= h || a <= 0) return;
        int i = y * w + x;
        r[i] += (rgb >> 16 & 255) / 255f * a;
        g[i] += (rgb >> 8 & 255) / 255f * a;
        b[i] += (rgb & 255) / 255f * a;
    }

    // ---------- shapes with soft edges ----------

    public void glow(float cx, float cy, float radius, int rgb, float power) {
        for (int y = floor(cy - radius); y <= cy + radius; y++) {
            for (int x = floor(cx - radius); x <= cx + radius; x++) {
                float dx = x + 0.5f - cx, dy = y + 0.5f - cy, d = 1 - (dx * dx + dy * dy) / (radius * radius);
                if (d > 0) light(x, y, rgb, d * d * power);
            }
        }
    }

    public void disc(float cx, float cy, float radius, int rgb, float a) {
        for (int y = floor(cy - radius - 1); y <= cy + radius + 1; y++) {
            for (int x = floor(cx - radius - 1); x <= cx + radius + 1; x++) {
                float d = (float) Math.hypot(x + 0.5f - cx, y + 0.5f - cy);
                mix(x, y, rgb, a * clamp(radius - d + 0.5f));
            }
        }
    }

    public void ring(float cx, float cy, float rx, float ry, float width, int rgb, float a) {
        for (int y = floor(cy - ry - width); y <= cy + ry + width; y++) {
            for (int x = floor(cx - rx - width); x <= cx + rx + width; x++) {
                float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry, d = Math.abs((float) Math.sqrt(dx * dx + dy * dy) - 1) * Math.min(rx, ry);
                light(x, y, rgb, a * clamp(width / 2 - d + 0.5f));
            }
        }
    }

    /** Ellipse turned by an angle in degrees. */
    public void oval(float cx, float cy, float rx, float ry, float degrees, int rgb, float a) {
        float c = cos(degrees), s = sin(degrees), m = Math.max(rx, ry) + 1, small = Math.min(rx, ry);
        for (int y = floor(cy - m); y <= cy + m; y++) {
            for (int x = floor(cx - m); x <= cx + m; x++) {
                float dx = x + 0.5f - cx, dy = y + 0.5f - cy, u = (dx * c + dy * s) / rx, v = (dy * c - dx * s) / ry;
                float d = (float) Math.sqrt(u * u + v * v);
                mix(x, y, rgb, a * clamp((1 - d) * small + 0.5f));
            }
        }
    }

    public void line(float x1, float y1, float x2, float y2, float width, int rgb, float a) {
        line(x1, y1, x2, y2, width, width, rgb, a);
    }

    /** Line that gets thinner or thicker. */
    public void line(float x1, float y1, float x2, float y2, float w1, float w2, int rgb, float a) {
        float m = Math.max(w1, w2) / 2 + 1, dx = x2 - x1, dy = y2 - y1, len = Math.max(1e-4f, dx * dx + dy * dy);
        for (int y = floor(Math.min(y1, y2) - m); y <= Math.max(y1, y2) + m; y++) {
            for (int x = floor(Math.min(x1, x2) - m); x <= Math.max(x1, x2) + m; x++) {
                float px = x + 0.5f - x1, py = y + 0.5f - y1, k = clamp((px * dx + py * dy) / len);
                float d = (float) Math.hypot(px - dx * k, py - dy * k);
                mix(x, y, rgb, a * clamp((w1 + (w2 - w1) * k) / 2 - d + 0.5f));
            }
        }
    }

    /** Polygon: x, y, x, y ... */
    public void poly(int rgb, float a, float... p) {
        float minY = h, maxY = 0, minX = w, maxX = 0;
        for (int i = 0; i < p.length; i += 2) {
            minX = Math.min(minX, p[i]);
            maxX = Math.max(maxX, p[i]);
            minY = Math.min(minY, p[i + 1]);
            maxY = Math.max(maxY, p[i + 1]);
        }
        for (int y = Math.max(0, floor(minY)); y < Math.min(h, maxY + 1); y++) {
            for (int x = Math.max(0, floor(minX)); x < Math.min(w, maxX + 1); x++) {
                int in = 0;
                for (int s = 0; s < 9; s++) if (inside(p, x + (s % 3 + 0.5f) / 3, y + (s / 3 + 0.5f) / 3)) in++;
                if (in > 0) mix(x, y, rgb, a * in / 9);
            }
        }
    }

    private static boolean inside(float[] p, float x, float y) {
        boolean in = false;
        for (int i = 0, j = p.length - 2; i < p.length; j = i, i += 2) {
            if (p[i + 1] > y != p[j + 1] > y && x < (p[j] - p[i]) * (y - p[i + 1]) / (p[j + 1] - p[i + 1]) + p[i]) in = !in;
        }
        return in;
    }

    // ---------- numbers ----------

    public static int floor(float v) {
        return (int) Math.floor(v);
    }

    public static float clamp(float v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    /** 0 below a, 1 above b, soft in between. */
    public static float step(float a, float b, float v) {
        float t = clamp((v - a) / (b - a));
        return t * t * (3 - 2 * t);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float sin(float degrees) {
        return (float) Math.sin(Math.toRadians(degrees));
    }

    public static float cos(float degrees) {
        return (float) Math.cos(Math.toRadians(degrees));
    }

    /** Sine of radians, as a float. */
    public static float wave(float v) {
        return (float) Math.sin(v);
    }

    /** Position in an endless loop, 0 to 1. */
    public static float loop(float v) {
        return v - (float) Math.floor(v);
    }

    public static int color(int a, int b, float t) {
        t = clamp(t);
        int r = Math.round(lerp(a >> 16 & 255, b >> 16 & 255, t)), g = Math.round(lerp(a >> 8 & 255, b >> 8 & 255, t));
        return r << 16 | g << 8 | Math.round(lerp(a & 255, b & 255, t));
    }

    /** Color at t (0 to 1) of evenly spaced colors. */
    public static int ramp(float t, int... colors) {
        float at = clamp(t) * (colors.length - 1);
        int i = Math.min(colors.length - 2, (int) at);
        return colors.length == 1 ? colors[0] : color(colors[i], colors[i + 1], at - i);
    }

    public static int hue(float h, float s, float v) {
        h = loop(h) * 6;
        float r = clamp(Math.abs(h - 3) - 1), g = clamp(2 - Math.abs(h - 2)), b = clamp(2 - Math.abs(h - 4));
        return to8(v * lerp(1, r, s)) << 16 | to8(v * lerp(1, g, s)) << 8 | to8(v * lerp(1, b, s));
    }

    /** Always the same random number for the same n, 0 to 1. */
    public static float random(int n) {
        n = n << 13 ^ n;
        return (n * (n * n * 15731 + 789221) + 1376312589 & 0x7FFFFFFF) / 2147483647f;
    }

    private static final float[] LATTICE = new float[256];
    private static final int[] SHUFFLE = new int[512];

    static {
        for (int i = 0; i < 256; i++) {
            LATTICE[i] = random(i * 71 + 13);
            SHUFFLE[i] = i;
        }
        for (int i = 255; i > 0; i--) {
            int j = (int) (random(i * 31 + 7) * i), o = SHUFFLE[i];
            SHUFFLE[i] = SHUFFLE[j];
            SHUFFLE[j] = o;
        }
        System.arraycopy(SHUFFLE, 0, SHUFFLE, 256, 256);
    }

    /** Smooth random hills, 0 to 1. */
    public static float noise(float x, float y) {
        int xi = floor(x), yi = floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        int a = SHUFFLE[xi & 255], b = SHUFFLE[xi + 1 & 255], v = yi & 255, n = yi + 1 & 255;
        return lerp(lerp(LATTICE[SHUFFLE[a + v]], LATTICE[SHUFFLE[b + v]], fx), lerp(LATTICE[SHUFFLE[a + n]], LATTICE[SHUFFLE[b + n]], fx), fy);
    }

    /** Several layers of noise, like clouds. */
    public static float clouds(float x, float y, int layers) {
        float sum = 0, size = 0.5f, all = 0;
        for (int i = 0; i < layers; i++) {
            sum += noise(x, y) * size;
            all += size;
            size /= 2;
            x = x * 2.03f + 17.3f;
            y = y * 2.03f + 9.1f;
        }
        return sum / all;
    }
}
