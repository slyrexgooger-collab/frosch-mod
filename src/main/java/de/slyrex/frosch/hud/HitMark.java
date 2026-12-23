package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Crosshair;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;

/** The short mark around the crosshair after a hit: gold for a critical hit, red for a kill. */
public final class HitMark {
    public static final String[] STYLES = {"Cross", "Corners", "Ring", "Sparks", "Frog"};
    public static final int[] COLORS = {0xFFFFFF, 0x4ADE80, 0x7DD3FC, 0xF9A8D4, 0xB197FC, 0xFDBA74};
    /** How long the marks stay, in seconds: hit, critical hit, kill. */
    private static final float[] SECONDS = {0.32f, 0.42f, 0.75f};

    private HitMark() {
    }

    /** t: seconds since the hit. */
    public static void draw(float cx, float cy, int kind, float t) {
        float p = t / SECONDS[kind];
        if (p < 0 || p >= 1) return;
        FroschConfig c = FroschConfig.get();
        int color = kind == Hits.KILL ? Gfx.RED : kind == Hits.CRIT ? Gfx.GOLD : 0xFF000000 | c.hitMarkerColor;
        float a = 1 - p * p * p, k = Math.max(50, Math.min(200, c.hitMarkerSize)) / 100f * (1 + 0.22f * kind);
        int style = Math.floorMod(c.hitMarkerStyle, STYLES.length);
        // a dark edge below it, so it is visible in front of the sky too
        shape(cx, cy, style, p, k, 1, Gfx.alpha(0xFF000000, 0.5f * a));
        shape(cx, cy, style, p, k, 0, Gfx.alpha(color, a));
    }

    private static void shape(float cx, float cy, int style, float p, float k, float edge, int color) {
        float open = Anim.out(Math.min(1, p * 2.4f)), rest = 1 - p;
        switch (style) {
            case 0 -> {
                float from = k * (2.5f + 3 * open) - edge / 2, to = from + k * (2 + 4 * rest) + edge;
                for (int i = 0; i < 4; i++) {
                    float dx = (i & 1) == 0 ? -0.7071f : 0.7071f, dy = i < 2 ? -0.7071f : 0.7071f;
                    Gfx.line(cx + dx * from, cy + dy * from, cx + dx * to, cy + dy * to, k * 1.3f + edge, color);
                }
            }
            case 1 -> {
                float r = k * (13 - 6 * open), l = k * 3.6f, w = k * 1.2f + edge;
                for (int i = 0; i < 4; i++) {
                    float sx = (i & 1) == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, x = cx + sx * r, y = cy + sy * r;
                    Gfx.line(x, y, x - sx * l, y, w, color);
                    Gfx.line(x, y, x, y - sy * l, w, color);
                }
            }
            case 2 -> {
                float r = k * (3 + 8 * open);
                Gfx.ellipseLine(cx, cy, r + edge / 2, r + edge / 2, k * (0.5f + 1.6f * rest) + edge, color);
            }
            case 3 -> {
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI / 4 * i + 0.39;
                    float far = k * (3 + (i % 2 == 0 ? 10 : 7) * open), dx = (float) Math.cos(angle), dy = (float) Math.sin(angle), l = k * 3 * rest;
                    Gfx.line(cx + dx * (far - l), cy + dy * (far - l), cx + dx * far, cy + dy * far, k * (0.5f + 0.9f * rest) + edge, color);
                }
            }
            default -> {
                float jump = k * (8 + 6 * (float) Math.sin(Math.PI * Math.min(1, p * 1.3f)));
                Crosshair.frog(cx, cy - jump, k * Anim.back(Math.min(1, p * 5)), edge * 0.8f, color);
            }
        }
    }
}
