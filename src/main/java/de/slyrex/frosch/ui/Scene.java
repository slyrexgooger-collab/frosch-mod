package de.slyrex.frosch.ui;

import java.util.Random;

/** The pond of the menu as a picture in a box: hills, moon, reeds and moving water, by night or by day. */
public final class Scene {
    private Scene() {
    }

    /** zoom looks closer at the moon (or the sun). */
    public static void draw(float x1, float y1, float x2, float y2, float r, float zoom, boolean day) {
        float w = x2 - x1, h = y2 - y1, t = Anim.time(), mx = x1 + w * 0.70f, my = y1 + h * 0.27f;
        int skyTop = day ? 0xFF4F9BD9 : night(0xFF07131F), skyLow = day ? 0xFFBFE3F2 : Gfx.lerpColor(night(0xFF1C4A4A), Gfx.ACCENT, 0.16f);
        // the water closes the box at the bottom; close to the moon there is only sky and hills
        float shore = my + (y1 + h * 0.70f - my) * zoom;
        boolean wet = shore < y2 - r;
        if (wet) Gfx.round(x1, y1, x2, shore + 2, r, 0, skyTop, skyLow);
        else Gfx.round(x1, y1, x2, y2, r, r, skyTop, skyLow);
        Gfx.clip(x1, y1, x2, y2);
        Random rnd = new Random(5);
        for (int i = 0; i < 46 && !day; i++) {
            float x = mx + (x1 + rnd.nextFloat() * w - mx) * zoom, y = my + (y1 + rnd.nextFloat() * h * 0.6f - my) * zoom, a = rnd.nextFloat() * 6.28f;
            if (x < x1 + 4 || x > x2 - 4 || y < y1 + 4 || y > y2 - 4) continue;
            Gfx.circle(x, y, (0.35f + 0.35f * rnd.nextFloat()) * (float) Math.sqrt(zoom), Gfx.alpha(0xFFFFFFFF, 0.35f + 0.35f * (float) Math.sin(t * 1.7f + a)));
        }
        light(mx, my, h * 0.105f * zoom, day);
        hills(x1, y1, x2, wet ? shore + 1 : y2, wet ? 0 : r, h, zoom, mx, my, 0.60f, 0.15f, 0.021f, 1.3f, day ? 0xFF7FB48F : night(0xFF14373A));
        hills(x1, y1, x2, wet ? shore + 1 : y2, wet ? 0 : r, h, zoom, mx, my, 0.68f, 0.11f, 0.034f, 4.1f, day ? 0xFF4E9560 : night(0xFF0E2A2A));
        if (wet) water(x1, shore, x2, y2, r, h, zoom, mx, day);
        for (int i = 0; i < 9; i++) {
            float x = mx + (x1 + w * (i < 5 ? 0.03f + i * 0.022f : 0.90f + (i - 5) * 0.022f) - mx) * zoom;
            if (x > x1 + 4 && x < x2 - 4) reed(x, Math.min(y2 - 2, bottomAt(x, x1, x2, y2, r)), h * (0.30f + 0.09f * ((i * 7) % 4)) * zoom, t, i, day);
        }
        for (int i = 0; i < 7 && !day; i++) {
            float x = x1 + w * (0.08f + 0.13f * i) + 9 * (float) Math.sin(t * 0.5f + i * 2), y = y1 + h * (0.55f + 0.1f * (i % 3)) + 6 * (float) Math.cos(t * 0.7f + i);
            float a = Math.max(0, (float) Math.sin(t * 1.1f + i * 1.9f));
            Gfx.glow(x, y, 8, 8, Gfx.alpha(Gfx.GOLD, 0.4f * a));
            Gfx.circle(x, y, 0.8f, Gfx.alpha(0xFFFFF3C4, a));
        }
        Gfx.unclip();
    }

    private static void light(float x, float y, float r, boolean day) {
        Gfx.glow(x, y, r * 4.2f, r * 4.2f, Gfx.alpha(day ? 0xFFFFF1B0 : 0xFFCFE9DD, day ? 0.55f : 0.22f));
        Gfx.circle(x, y, r, day ? 0xFFFFE58A : 0xFFE9F3E6);
        if (day) return;
        float[][] craters = {{-0.35f, -0.25f, 0.2f}, {0.3f, 0.1f, 0.26f}, {-0.1f, 0.45f, 0.16f}, {0.38f, -0.42f, 0.12f}, {-0.55f, 0.18f, 0.1f}};
        for (float[] c : craters) Gfx.circle(x + c[0] * r, y + c[1] * r, c[2] * r, 0xFFCBDACB);
    }

    private static void hills(float x1, float y1, float x2, float y2, float r, float h, float zoom, float mx, float my, float base, float size, float f, float at, int color) {
        float fromX = x1, fromY = hill(x1, y1, h, zoom, mx, my, base, size, f, at);
        for (int i = 1; i <= 72; i++) {
            // short steps where the corners are round
            float x = i <= 6 ? x1 + r * i / 6 : i >= 66 ? x2 - r * (72 - i) / 6 : x1 + r + (x2 - x1 - 2 * r) * (i - 6) / 60;
            float y = hill(x, y1, h, zoom, mx, my, base, size, f, at);
            float fb = bottomAt(fromX, x1, x2, y2, r), b = bottomAt(x, x1, x2, y2, r);
            if (fromY < fb && y < b) Gfx.strip(fromX, Math.max(y1 + r, fromY), x, Math.max(y1 + r, y), fb, b, color, color);
            fromX = x;
            fromY = y;
        }
    }

    private static float hill(float x, float y1, float h, float zoom, float mx, float my, float base, float size, float f, float at) {
        float u = mx + (x - mx) / zoom;
        float v = y1 + h * (base - size * (0.5f + 0.32f * (float) Math.sin(u * f + at) + 0.18f * (float) Math.sin(u * f * 2.7f + at * 3)));
        return my + (v - my) * zoom;
    }

    private static void water(float x1, float top, float x2, float y2, float r, float h, float zoom, float mx, boolean day) {
        float t = Anim.time();
        int light = day ? 0xFF4F9FB8 : Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.10f), deep = day ? 0xFF2C6E8C : Gfx.DEEP;
        Gfx.round(x1, top, x2, y2, 0, r, light, deep);
        // the light lies on the water in shaking lines
        float rows = (y2 - top) / (3.2f * zoom);
        for (int i = 0; i < rows - 1; i++) {
            float y = top + (i + 0.8f) * 3.2f * zoom, w = h * (0.07f + 0.018f * i) * zoom * (0.75f + 0.25f * (float) Math.sin(t * 2.1f + i * 1.7f));
            Gfx.ellipse(mx + 2.2f * zoom * (float) Math.sin(t * 1.4f + i), y, w, 0.55f * zoom, Gfx.alpha(day ? 0xFFFFF6CF : 0xFFE9F3E6, 0.42f - 0.035f * i));
        }
        for (int i = 0; i < 8; i++) {
            float room = Math.max(1, x2 - x1 - 28), at = (i * 83 + t * (3 + i % 3)) % room, y = top + 4 + i * 37 % Math.max(1, y2 - top - 8);
            // it starts again on the other side, so it is invisible at both ends
            float a = (0.5f + 0.5f * (float) Math.sin(t + i * 2)) * Anim.clamp(Math.min(at, room - at) / 20);
            Gfx.ellipse(x1 + 14 + at, y, 5 + i % 3 * 4, 0.5f, Gfx.alpha(0x30FFFFFF, a));
        }
    }

    private static void reed(float x, float bottom, float h, float t, int i, boolean day) {
        int color = day ? 0xFF3C7A46 : night(0xFF0A1F1C);
        float sway = (float) Math.sin(t * 0.9f + i * 0.8f) * h * 0.07f, px = x, py = bottom;
        for (int k = 1; k <= 5; k++) {
            float f = k / 5f, nx = x + sway * f * f, ny = bottom - h * f;
            Gfx.line(px, py, nx, ny, 1.5f - f * 0.6f, color);
            px = nx;
            py = ny;
        }
        if (i % 2 == 0) Gfx.pill(px - 1.6f, py - 3, px + 1.6f, py + 7, day ? 0xFF7A4B2A : 0xFF2A1C14);
    }

    /** The night takes on the color of the water, if the design has its own: just as bright, but in that color. */
    private static int night(int color) {
        if (!Gfx.theme().tinted) return color;
        int w = Gfx.WATER;
        float k = Gfx.luminance(color) / Math.max(0.05f, Gfx.luminance(w));
        int r = Math.min(255, Math.round((w >> 16 & 255) * k)), g = Math.min(255, Math.round((w >> 8 & 255) * k)), b = Math.min(255, Math.round((w & 255) * k));
        return Gfx.lerpColor(color, 0xFF000000 | r << 16 | g << 8 | b, 0.8f);
    }

    /** The picture follows the round corners of its box. */
    private static float bottomAt(float x, float x1, float x2, float y2, float r) {
        float d = Math.min(x - x1, x2 - x);
        if (d >= r) return y2;
        float k = r - Math.max(0, d);
        return y2 - r + (float) Math.sqrt(Math.max(0, r * r - k * k));
    }

    /** A lily pad seen from the side. */
    public static void pad(float x, float y, float rx) {
        float ry = rx * 0.24f;
        Gfx.ellipse(x, y + 2.2f, rx * 1.05f, ry * 1.1f, 0x50000000);
        Gfx.ellipse(x, y + 1.2f, rx, ry, Gfx.theme().padSide);
        Gfx.ellipse(x, y, rx, ry, Gfx.theme().pad, Gfx.theme().padLow);
        for (int i = 0; i < 5; i++) {
            double a = Math.toRadians(80 + i * 50);
            Gfx.line(x, y, x + rx * 0.8f * (float) Math.cos(a), y + ry * 0.8f * (float) Math.sin(a), 0.5f, 0x38D8FFE4);
        }
    }
}
