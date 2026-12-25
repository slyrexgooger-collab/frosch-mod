package de.slyrex.frosch.cosmetic;

/** Small functions that make things move nicely. */
final class Curves {
    /** Sines of a whole turn. Between two of them it is a straight line; that is exact to seven digits and much faster than Math.sin. */
    private static final int TURN = 8192;
    private static final float[] SINES = new float[TURN + 1];

    static {
        for (int i = 0; i <= TURN; i++) SINES[i] = (float) Math.sin(i * 2 * Math.PI / TURN);
    }

    private Curves() {
    }

    static float clamp(float v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    /** 0 to 1 while v goes from a to b. */
    static float part(float v, float a, float b) {
        return clamp((v - a) / (b - a));
    }

    static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    static float smooth(float t) {
        t = clamp(t);
        return t * t * (3 - 2 * t);
    }

    /** Fast at first. */
    static float out(float t) {
        t = 1 - clamp(t);
        return 1 - t * t * t;
    }

    /** Slow at first. */
    static float in(float t) {
        t = clamp(t);
        return t * t * t;
    }

    /** Goes a little too far and comes back. */
    static float back(float t) {
        t = clamp(t) - 1;
        return 1 + 2.7f * t * t * t + 1.7f * t * t;
    }

    /** Up and down again: 0, 1, 0. */
    static float hill(float t) {
        t = clamp(t);
        return 4 * t * (1 - t);
    }

    static float fract(float v) {
        return v - (float) Math.floor(v);
    }

    /** The sine at a place in the table; it may be far outside. */
    private static float sine(double place) {
        double whole = Math.floor(place);
        int i = (int) ((long) whole & TURN - 1);
        return SINES[i] + (SINES[i + 1] - SINES[i]) * (float) (place - whole);
    }

    static float sin(float degrees) {
        return sine(degrees * (TURN / 360.0));
    }

    static float cos(float degrees) {
        return sine(degrees * (TURN / 360.0) + TURN / 4);
    }

    /** Swings between -1 and 1, so many times a second. */
    static float wave(float t, float perSecond) {
        return sine(t * perSecond * (double) TURN);
    }

    /** Always the same "random" number from 0 to 1 for the same i. */
    static float rnd(int i) {
        i = (i ^ 61) ^ i >>> 16;
        i *= 9;
        i ^= i >>> 4;
        i *= 0x27D4EB2D;
        i ^= i >>> 15;
        return (i & 0xFFFFFF) / (float) 0x1000000;
    }

    static float rnd(int i, float from, float to) {
        return from + (to - from) * rnd(i);
    }

    /** Random numbers that flow into each other, 0 to 1. */
    static float noise(float x, int seed) {
        int i = (int) Math.floor(x);
        return lerp(rnd(i * 31 + seed), rnd(i * 31 + 31 + seed), smooth(x - i));
    }

    /** Darker, with the same alpha. */
    static int shade(int color, float light) {
        int k = (int) (light * 256);
        return color & 0xFF000000 | (color >> 16 & 255) * k >> 8 << 16 | (color >> 8 & 255) * k >> 8 << 8 | (color & 255) * k >> 8;
    }

    /** Keeps the alpha of a. */
    static int mix(int a, int b, float t) {
        t = clamp(t);
        int r = Math.round(lerp(a >> 16 & 255, b >> 16 & 255, t)), g = Math.round(lerp(a >> 8 & 255, b >> 8 & 255, t)), l = Math.round(lerp(a & 255, b & 255, t));
        return a & 0xFF000000 | r << 16 | g << 8 | l;
    }

    /** Color at t on a row of colors. */
    static int ramp(int[] colors, float t) {
        float f = clamp(t) * (colors.length - 1);
        int i = Math.min((int) f, colors.length - 2);
        return mix(colors[i], colors[i + 1], f - i);
    }

    static int alpha(int rgb, float a) {
        return Math.max(1, Math.round(255 * clamp(a))) << 24 | rgb & 0xFFFFFF;
    }

    static int hue(float h) {
        float f = fract(h) * 6;
        float x = 1 - Math.abs(f % 2 - 1);
        float r = f < 1 || f >= 5 ? 1 : f < 2 || f >= 4 ? x : 0, g = f < 1 ? x : f < 3 ? 1 : f < 4 ? x : 0, b = f < 2 ? 0 : f < 3 ? x : f < 5 ? 1 : x;
        return Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }
}
