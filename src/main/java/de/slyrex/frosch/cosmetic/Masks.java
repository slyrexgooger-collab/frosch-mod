package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Glasses, masks and beards. The face is the front of the head box: x -4 to 4, y 0 to 8, z 4.5 with hair; the eyes are at y = 3.5. */
final class Masks {
    private Masks() {
    }

    /** The two arms of a pair of glasses, from the front to the ears. */
    private static void arms(Brush b, float y, float r, int color) {
        for (int s = -1; s <= 1; s += 2) b.pipe(6, new float[]{s * 3.7f, y, 4.95f, r, s * 4.6f, y, 4.75f, r, s * 4.75f, y, 4.1f, r, s * 4.75f, y, -0.4f, r, s * 4.72f, y - 0.8f, -1.1f, r}, color);
    }

    /** A round glass with a rim around a point that looks to the front. */
    private static void lens(Brush b, float x, float y, float z, float r, float thick, int rim, int glass, boolean shines) {
        b.push().move(x, y, z).turnX(90);
        b.skin(METAL).hoop(16, 0, r, thick, rim);
        b.skin(SMOOTH).bright(shines).lathe(16, true, new float[]{r, 0, r * 0.6f, r * 0.14f, 0, r * 0.2f}, glass);
        b.bright(true).push().move(-r * 0.35f, r * 0.16f, -r * 0.35f).turnY(45).ball(0, 0, 0, r * 0.34f, 0.05f, r * 0.13f, 0xC8FFFFFF).pop();
        b.bright(false).pop();
    }

    // ---------- glasses ----------

    static void shades(Brush b, float t, Motion m) {
        // the famous ones made of pixels
        int k = 0x0B0C10;
        b.skin(SMOOTH);
        b.box(-4.8f, 4.1f, 4.6f, 9.6f, 0.75f, 0.5f, k);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 2.15f, 3.55f, 4.85f, 3.5f, 1.15f, 0.5f, k);
            b.cube(s * 2.15f, 2.65f, 4.85f, 2.3f, 0.75f, 0.5f, k);
            b.box(s > 0 ? 4.55f : -5.05f, 4.1f, -0.8f, 0.5f, 0.75f, 5.6f, k);
            b.bright(true);
            for (int i = 0; i < 3; i++) b.cube(s * 2.15f - 0.95f + i * 0.5f, 3.95f - i * 0.5f, 5.12f, 0.5f, 0.5f, 0.05f, i == 2 ? 0xB8C0D0 : 0xFFFFFF);
            b.bright(false);
        }
        Hats.glint(b, 3.6f, 4.6f, 5.5f, 3, t, 7, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void round(Brush b, float t, Motion m) {
        int gold = 0xE9B949;
        for (int s = -1; s <= 1; s += 2) lens(b, s * 2.1f, 3.6f, 4.95f, 1.6f, 0.2f, gold, 0x58A8DCFF, false);
        b.skin(METAL).pipe(6, new float[]{-0.55f, 3.9f, 5, 0.17f, 0, 4.2f, 5.15f, 0.17f, 0.55f, 3.9f, 5, 0.17f}, gold);
        arms(b, 3.9f, 0.16f, gold);
        Hats.glint(b, -1.2f, 4.7f, 5.4f, 2.4f, t, 11, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void hearts(Brush b, float t, Motion m) {
        float beat = 1 + 0.08f * Math.max(0, wave(t, 1.3f));
        b.bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.2f, 3.6f, 5).turnZ(-s * 7).size(beat);
            b.thick(HEART, 4.2f, 0.55f, 0xFF3F74);
            b.bright(true).pic(HEART, 3, 3 * 8 / 9f, 0xFFA3BE);
            b.pop();
        }
        b.bright(false).skin(SMOOTH).rod(-0.5f, 4, 5, 0.5f, 4, 5, 0.2f, 0xD92A5C);
        arms(b, 4, 0.2f, 0xD92A5C);
        b.bright(true);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.35f + i / 5f), s = i % 2 == 0 ? 1 : -1, old = b.fade(hill(p));
            b.push().move(s * (2.6f + 3 * p) + 0.6f * wave(t + i, 0.6f), 4.5f + p * 8, 5.4f + p).turnZ(14 * wave(t + i, 0.5f));
            b.pic(HEART, 1.7f, 1.5f, i % 2 == 0 ? 0xFF6F9A : 0xFFB3CB);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void visor(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.45f);
        b.skin(METAL).wrap(-6, 6, false, new float[]{4.65f, 2.3f, 5.1f, 2.4f, 5.2f, 2.9f}, 0x3A4152, 0x4A5268);
        b.wrap(-6, 6, false, new float[]{5.2f, 4.7f, 5.1f, 5.3f, 4.65f, 5.4f}, 0x4A5268, 0x3A4152);
        b.skin(SMOOTH).wrap(-6, 6, true, new float[]{5.15f, 2.8f, 5.45f, 3.8f, 5.15f, 4.8f}, 0x0B0E15, 0x141926);
        // a light runs from one side to the other
        b.bright(true).wrap(-6, 6, false, new float[]{5.45f, 3.66f, 5.49f, 3.8f, 5.45f, 3.94f}, mix(c, 0, 0.35f));
        float at = 5.5f * wave(t, 0.45f);
        for (int i = -6; i < 6; i++) {
            float near = 1 - Math.abs(i + 0.5f - at) / 2.6f;
            if (near > 0) b.wrap(i, i + 1, false, new float[]{5.44f, 3.45f, 5.53f, 3.8f, 5.44f, 4.15f}, alpha(mix(l, 0xFFFFFF, near), near));
        }
        b.glow(sin(at * 15) * 5.4f, 3.8f, 5.4f, 6, c, 0.8f);
        for (int s = -1; s <= 1; s += 2) {
            b.bright(false).skin(METAL).push().move(s * 4.7f, 3.8f, -0.4f).turnZ(-s * 90);
            b.cone(0, -0.2f, 0, 1.7f, 1, 1.4f, 0x4A5268);
            b.bright(true).skin(SMOOTH).hoop(12, 0.82f, 0.9f, 0.18f, l);
            b.pop();
        }
        b.bright(false).skin(METAL).wrap(6, 18, false, new float[]{4.65f, 3.2f, 4.85f, 3.2f, 4.85f, 4.4f, 4.65f, 4.4f}, 0x2C3140);
        b.skin(GRAIN);
    }

    static void vr(Brush b, float t, Motion m) {
        int c = m.color, l = mix(c, 0xFFFFFF, 0.5f), white = 0xE9EDF5, dark = 0x12151E;
        b.skin(FUR).wrap(0, 24, false, new float[]{4.65f, 3.1f, 4.9f, 3.1f, 4.9f, 4.7f, 4.65f, 4.7f}, 0x2A2D38);
        b.pipe(6, new float[]{0, 5.4f, 4.8f, 0.45f, 0, 8.4f, 4, 0.45f, 0, 8.95f, 0, 0.45f, 0, 8.4f, -4.4f, 0.45f, 0, 4.4f, -4.95f, 0.45f}, 0x2A2D38);
        b.skin(SMOOTH).push().move(0, 3.7f, 4.4f).turnX(90).size(4.5f, 1, 2.1f);
        b.lathe(24, 0, 24, true, new float[]{0.98f, 0, 1, 1.4f, 0.97f, 2.2f, 0.86f, 2.6f}, new float[]{5, 5, 5, 5}, white);
        b.bright(true).lathe(24, 0, 24, false, new float[]{1.005f, 0.9f, 1.012f, 1.15f}, new float[]{5, 5}, c);
        b.bright(false).lathe(24, 0, 24, false, new float[]{0.86f, 2.6f, 0.84f, 2.68f, 0, 2.68f}, new float[]{5, 5, 5}, dark);
        b.pop();
        // two eyes on the outside look around
        float look = 0.7f * smooth(0.5f + 1.4f * wave(t, 0.17f)) - 0.35f;
        boolean shut = fract(t * 0.27f) > 0.95f;
        b.bright(true);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1.7f + look, 3.75f, 7.12f, 1, shut ? 0.16f : 1.5f, 0.06f, l);
        // a line runs over the screen
        b.cube(0, 2.3f + 2.8f * fract(t * 0.4f), 7.1f, 7.2f, 0.1f, 0.04f, alpha(c, 0.5f));
        b.glow(0, 3.7f, 7, 8, c, 0.45f);
        b.bright(false).skin(GRAIN);
    }

    // ---------- eyes ----------

    static void laser(Brush b, float t, Motion m) {
        float p = 0.8f + 0.35f * noise(t * 24, 3), len = 44;
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.bright(true).rod(s * 2, 3.6f, 4.5f, s * 1.6f, 3.4f, 4.5f + len, 0.2f * p, 0xFFFFFF);
            b.light(true);
            b.pipe(8, new float[]{s * 2, 3.6f, 4.5f, 0.55f * p, s * 1.6f, 3.4f, 4.5f + len, 0.5f * p}, alpha(0xFF2A2A, 0.55f));
            b.pipe(8, new float[]{s * 2, 3.6f, 4.5f, 1.1f * p, s * 1.6f, 3.4f, 4.5f + len, 0.9f * p}, alpha(0xFF1414, 0.22f));
            b.light(false);
            b.cube(s * 2, 3.6f, 4.6f, 1.7f, 0.95f, 0.2f, 0xFFF0F0);
            b.glow(s * 2, 3.6f, 4.8f, 8, 0xFF2020, 0.9f * p);
        }
        // sparks at the end
        for (int i = 0; i < 10; i++) {
            float q = fract(t * 1.7f + rnd(i)), a = rnd(i + 5) * 360, r = 4.5f * q, old = b.fade(1 - q);
            b.cube(sin(a) * r, 3.4f + cos(a) * r - 3 * q * q, 4.5f + len - 1 - 3 * q, 0.6f * (1 - q * 0.6f), i % 2 == 0 ? 0xFFFFFF : 0xFF6A4A);
            b.unfade(old);
        }
        b.glow(0, 3.4f, 4.5f + len, 13, 0xFF2A1A, 0.8f * p);
        b.bright(false).skin(GRAIN);
    }

    static void flames(Brush b, float t, Motion m) {
        int c = m.color;
        int[] fire = {0xFFFFFF, mix(c, 0xFFFFFF, 0.55f), c, mix(c, 0, 0.35f), mix(c, 0, 0.65f)};
        for (int s = -1; s <= 1; s += 2) {
            b.bright(true).skin(SMOOTH).cube(s * 2, 3.55f, 4.65f, 2, 1.1f, 0.2f, 0xFFFFFF);
            for (int i = 0; i < 3; i++) {
                b.push().move(s * (1.6f + i * 0.75f), 3.6f + i * 0.1f, 4.9f).turnZ(-s * (28 + i * 14) + m.swayX * 20).turnX(-14 - 26 * m.swayZ);
                Hats.fire(b, 0, 0, 0, 0.95f, 3.2f + i * 1.1f, t * 1.3f, s * 7 + i * 5 + 30, fire);
                b.pop();
            }
            b.glow(s * 2.2f, 3.8f, 5, 7, c, 0.9f);
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- masks ----------

    static void oni(Brush b, float t, Motion m) {
        int red = 0xC0222D, dark = 0x8A151E, gold = 0xF0BE4A, bone = 0xF6EBD2, black = 0x16090B;
        b.skin(SMOOTH);
        b.wrap(-4, 4, true, new float[]{4.7f, 0, 5.1f, 0.3f, 5.15f, 1.6f, 5.05f, 3.4f, 5.35f, 5, 5.2f, 6.3f, 4.7f, 6.8f}, dark, red, red, red, red, dark);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2.05f, 3.75f, 5.12f).turnZ(s * 15);
            b.ball(0, 0, 0, 1.35f, 0.75f, 0.3f, black);
            b.bright(true).ball(0, -0.05f, 0.2f, 0.62f, 0.4f, 0.2f, mix(0xFFB52E, 0xFFF3A0, 0.5f + 0.5f * wave(t, 0.7f)));
            b.bright(false).pop();
            b.glow(s * 2.05f, 3.75f, 5.4f, 4, 0xFFC03A, 0.6f);
            // thick angry brows, cheeks and horns
            b.pipe(8, new float[]{s * 0.45f, 4.35f, 5.5f, 0.35f, s * 1.5f, 4.95f, 5.75f, 0.6f, s * 2.9f, 5.55f, 5.5f, 0.5f, s * 4.1f, 6.5f, 5, 0}, dark);
            b.ball(s * 2.75f, 2.35f, 5.05f, 1.15f, 0.75f, 0.55f, red);
            b.skin(METAL).pipe(10, new float[]{s * 2.3f, 6, 4.8f, 0.95f, s * 3, 7.5f, 5.7f, 0.8f, s * 3.3f, 9.1f, 6.1f, 0.5f, s * 3, 10.8f, 6.1f, 0}, gold, gold, 0xFFE4A0);
            b.skin(SMOOTH).pipe(8, new float[]{s * 1.75f, 0.7f, 5.3f, 0.45f, s * 2, 1.7f, 5.85f, 0.36f, s * 2.1f, 2.9f, 5.9f, 0}, bone);
        }
        b.ball(0, 3, 5.45f, 0.95f, 0.8f, 0.75f, red);
        // the mouth
        b.ball(0, 1.25f, 4.95f, 2.3f, 0.95f, 0.45f, black);
        for (int i = -2; i <= 2; i++) {
            b.cube(i * 0.72f, 1.75f - Math.abs(i) * 0.05f, 5.4f, 0.6f, 0.5f, 0.25f, bone);
            if (Math.abs(i) < 2) b.cube(i * 0.72f, 0.75f, 5.4f, 0.6f, 0.45f, 0.25f, bone);
        }
        cord(b, 4, 4.4f, 0xE8D9B0);
        b.skin(GRAIN);
    }

    /** The string that holds a mask: around the back of the head, from one side of 24. */
    private static void cord(Brush b, int from, float y, int color) {
        b.skin(WOOD).wrap(from, 24 - from, false, new float[]{4.62f, y - 0.25f, 4.8f, y - 0.2f, 4.8f, y + 0.2f, 4.62f, y + 0.25f}, color);
    }

    static void kitsune(Brush b, float t, Motion m) {
        int white = 0xFBF7F2, red = 0xD3222F, shade = 0xE7DED6, black = 0x1B1216;
        b.skin(SMOOTH);
        b.wrap(-4, 4, true, new float[]{4.7f, 0.9f, 5, 1.3f, 5.1f, 3, 5.2f, 5, 5.05f, 6.7f, 4.7f, 7.2f}, shade, white, white, white, white);
        b.pipe(12, new float[]{0, 2.6f, 4.4f, 2.3f, 0, 2.35f, 5.8f, 1.6f, 0, 2, 7.2f, 0.85f, 0, 1.95f, 7.7f, 0.4f, 0, 1.95f, 7.85f, 0}, white, white, white, black);
        for (int s = -1; s <= 1; s += 2) {
            // slanted eyes with red corners
            b.push().move(s * 2.15f, 4, 5.12f).turnZ(s * 24);
            b.ball(0, 0, 0, 1.45f, 0.62f, 0.22f, red);
            b.ball(-s * 0.1f, -0.02f, 0.1f, 1, 0.34f, 0.18f, black);
            b.pop();
            // ears
            b.push().move(s * 2.7f, 6.7f, 4.5f).turnZ(-s * 16).turnX(8).size(1, 1, 0.45f);
            b.lathe(8, true, new float[]{1.35f, -0.4f, 1.25f, 0.9f, 0, 3.6f}, white);
            b.push().move(0, 0.1f, 0.9f).size(0.62f).lathe(8, true, new float[]{1.3f, -0.4f, 1.2f, 0.9f, 0, 3.3f}, red).pop();
            b.pop();
            // lines on the cheeks and the forehead
            for (int i = 0; i < 2; i++) b.pipe(4, new float[]{s * 2.1f, 2.6f - i * 0.65f, 5.25f, 0.16f, s * 3.2f, 2.75f - i * 0.75f, 5.1f, 0.15f, s * 4.2f, 3 - i * 0.8f, 4.95f, 0}, red);
            b.pipe(4, new float[]{s * 0.55f, 5.2f, 5.3f, 0.22f, s * 0.9f, 6.2f, 5.25f, 0.22f, s * 1.7f, 7, 5, 0}, red);
            // bells at the sides
            b.push().move(s * 4.9f, 4.2f, 2.6f).turnX(14 * wave(t + s * 0.2f, 0.7f) * (0.4f + m.speed) - m.swayZ * 20).turnZ(s * 5);
            b.skin(WOOD).rod(0, 0, 0, 0, -2.4f, 0, 0.13f, red);
            b.skin(METAL).ball(0, -2.9f, 0, 0.62f, 0xC98412, 0xFFC93A, 0xFFE28A);
            b.skin(FUR).cone(0, -5.3f, 0, 0.45f, 1.9f, 0.2f, red);
            b.pop().skin(SMOOTH);
        }
        b.ball(0, 5.7f, 5.25f, 0.42f, 0.6f, 0.15f, red);
        cord(b, 4, 4.4f, red);
        b.skin(GRAIN);
    }

    static void plague(Brush b, float t, Motion m) {
        int leather = 0x5A3E2A, dark = 0x3E2A1C, brass = 0xD9A441;
        b.skin(GRAIN);
        b.wrap(-6, 6, true, new float[]{4.7f, -0.2f, 5, 0.2f, 5.05f, 2.5f, 5.1f, 5.2f, 5, 6.8f, 4.7f, 7.2f}, dark, leather, leather, leather, dark);
        b.pipe(14, new float[]{0, 2.3f, 4, 2.7f, 0, 2.35f, 6, 2.2f, 0, 2.1f, 8, 1.65f, 0, 1.4f, 10, 1.05f, 0, 0.3f, 11.8f, 0.5f, 0, -0.9f, 12.9f, 0}, leather, mix(leather, dark, 0.3f), leather, mix(leather, dark, 0.4f), dark);
        // a seam with stitches, and holes to breathe
        for (int i = 0; i < 6; i++) b.cube(0, 4.7f - i * 0.36f - i * i * 0.05f, 5.8f + i * 0.95f, 0.75f, 0.14f, 0.22f, 0xC9B48E);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 3; i++) b.ball(s * (1.98f - i * 0.36f), 2.2f - i * 0.2f, 6.9f + i * 0.9f, 0.2f, 0.26f, 0.26f, 0x1A120C);
            lens(b, s * 2.3f, 4.75f, 5.25f, 1.35f, 0.32f, brass, mix(0x7FE8FF, 0xD8FAFF, 0.5f + 0.5f * wave(t, 0.4f)), true);
            for (int i = 0; i < 6; i++) b.skin(METAL).ball(s * 2.3f + sin(i * 60) * 1.4f, 4.75f + cos(i * 60) * 1.4f, 5.55f, 0.17f, 0xFFE2A0);
            b.glow(s * 2.3f, 4.75f, 5.4f, 5, 0x7FE8FF, 0.5f);
            b.skin(METAL).ball(s * 4.95f, 3.6f, 1, 0.4f, 0.55f, 0.55f, brass);
        }
        b.skin(WOOD).wrap(6, 18, false, new float[]{4.62f, 3.1f, 4.85f, 3.1f, 4.85f, 4.1f, 4.62f, 4.1f}, dark);
        b.wrap(6, 18, false, new float[]{4.62f, 6, 4.85f, 6, 4.85f, 6.7f, 4.62f, 6.7f}, dark);
        b.skin(GRAIN);
    }

    static void gas(Brush b, float t, Motion m) {
        int rubber = 0x2B2F33, light = 0x3E444A, metal = 0x8B93A0;
        float breath = fract(t * 0.3f);
        b.skin(SMOOTH);
        b.wrap(-6, 6, true, new float[]{4.7f, -0.3f, 5.05f, 0.1f, 5.25f, 2, 5.15f, 4, 5.1f, 6, 4.7f, 6.9f}, rubber, rubber, light, rubber, rubber);
        b.push().move(0, 1.5f, 4.7f).turnX(92);
        b.lathe(14, true, new float[]{2.1f, 0, 1.9f, 0.9f, 1.4f, 1.7f, 1.35f, 2}, rubber);
        b.skin(METAL).lathe(14, false, new float[]{1.35f, 1.9f, 1.35f, 2.4f, 0, 2.4f}, metal, 0x5D646F);
        for (int i = -1; i <= 1; i++) b.cube(i * 0.55f, 2.42f, 0, 0.2f, 0.1f, 1.7f, 0x1C1F23);
        b.pop();
        for (int s = -1; s <= 1; s += 2) {
            lens(b, s * 2.15f, 4.35f, 5.3f, 1.5f, 0.3f, metal, mix(0x2FBF5F, 0xA6FF8A, 0.5f + 0.5f * wave(t, 0.33f)), true);
            b.glow(s * 2.15f, 4.35f, 5.5f, 5.5f, 0x6BFF7A, 0.55f);
            b.push().move(s * 2.5f, 0.9f, 4.7f).turnY(s * 52).turnX(98);
            b.skin(METAL).lathe(14, false, new float[]{1, 0, 1, 0.7f, 1.45f, 0.7f, 1.5f, 2.4f, 1.3f, 2.6f, 0, 2.6f}, light, metal, 0x6B737F, 0xA9B1BD, 0x4A515B);
            b.hoop(14, 1.4f, 1.5f, 0.14f, 0xE8B93A);
            b.pop();
            // breath
            float old = b.fade(0.35f * hill(breath));
            b.push().move(s * (4.6f + 3 * breath), 0.6f - breath, 6.6f + 2 * breath).bright(true);
            b.pic(SOFT, 2 + 5 * breath, 2 + 5 * breath, 0xB9FFC0);
            b.bright(false).pop();
            b.unfade(old);
        }
        b.skin(WOOD).wrap(6, 18, false, new float[]{4.62f, 1.2f, 4.85f, 1.2f, 4.85f, 2.2f, 4.62f, 2.2f}, 0x1E2124);
        b.wrap(6, 18, false, new float[]{4.62f, 5, 4.85f, 5, 4.85f, 6, 4.62f, 6}, 0x1E2124);
        b.skin(GRAIN);
    }

    static void skull(Brush b, float t, Motion m) {
        int bone = 0xF3EDDC, shade = 0xCFC6AE, black = 0x14131A;
        // the jaw rattles now and then
        float open = fract(t * 0.12f) > 0.82f ? 10 * Math.abs(wave(t, 3.4f)) : 0;
        b.skin(SMOOTH).wrap(-4, 4, true, new float[]{4.7f, 1.35f, 5.05f, 1.4f, 5.15f, 2.3f, 5.2f, 3, 4.75f, 3.4f}, black, bone, bone, shade);
        for (int s = -1; s <= 1; s += 2) b.ball(s * 2.9f, 2.9f, 4.75f, 1.35f, 0.62f, 0.7f, bone);
        b.push().move(0, 2.75f, 5.3f);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.32f, 0, 0).turnZ(s * 18).ball(0, 0, 0, 0.28f, 0.55f, 0.14f, black).pop();
        b.pop();
        b.push().move(0, 1.4f, 3).turnX(open).move(0, -1.4f, -3);
        b.wrap(-4, 4, true, new float[]{4.65f, -0.5f, 4.95f, -0.2f, 5.05f, 0.6f, 5, 1.15f, 4.7f, 1.2f}, shade, bone, bone, black);
        b.pop();
        b.skin(GRAIN);
        for (int i = -3; i <= 3; i++) {
            b.push().move(i * 0.98f, 1.55f, 5.12f - i * i * 0.012f);
            b.box(-0.4f, -0.5f, -0.1f, 0.8f, 0.85f, 0.32f, 0xFFFBEE);
            b.pop();
            b.push().move(0, 1.4f, 3).turnX(open).move(i * 0.95f, -0.45f, 2.08f - i * i * 0.012f);
            b.box(-0.38f, -0.45f, -0.1f, 0.76f, 0.75f, 0.32f, 0xFFFBEE);
            b.pop();
        }
        cord(b, 4, 2.3f, 0x2A2730);
        b.skin(GRAIN);
    }

    static void ninja(Brush b, float t, Motion m) {
        int cloth = 0x23252F, fold = 0x31343F, c = m.color, d = mix(c, 0, 0.35f);
        b.skin(FUR);
        b.wrap(0, 24, true, new float[]{4.65f, -0.5f, 4.95f, -0.3f, 4.85f, 0.7f, 5, 1.6f, 4.88f, 2.3f, 4.95f, 2.9f, 4.65f, 3.1f}, cloth, fold, cloth, fold, cloth, cloth);
        b.wrap(0, 24, false, new float[]{4.65f, 5, 4.95f, 5, 4.98f, 6.7f, 4.65f, 6.7f}, d, c, c);
        // a metal plate with a frog on it
        b.skin(METAL).box(-2.6f, 5.05f, 4.9f, 5.2f, 1.6f, 0.3f, 0xC9D0DC);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 2; i++) b.ball(s * 2.25f, 5.4f + i * 0.9f, 5.22f, 0.16f, 0x7A8290);
        b.push().move(0, 5.85f, 5.24f).pic(FROG, 1.5f, 1.3f, 0xFFFFFF);
        b.pop();
        // the knot and two long ribbons
        b.skin(FUR).ball(0, 5.85f, -5.15f, 0.85f, 0.7f, 0.5f, d);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.4f, 5.9f, -5.2f).turnZ(s * 16).turnX(38 + 50 * m.speed + 20 * m.air);
            for (int i = 0; i < 7; i++) {
                b.turnX(-6 - 3 * i * (1 - m.speed) + 11 * wave(t - i * 0.13f + s * 0.15f, 0.9f + 0.8f * m.speed)).turnZ(5 * wave(t - i * 0.17f + s * 0.3f, 0.6f) + m.swayX * 5);
                b.box(-0.62f, -1.7f, -0.1f, 1.24f, 1.78f, 0.2f, i % 2 == 0 ? c : mix(c, d, 0.5f));
                b.move(0, -1.65f, 0);
            }
            b.pop();
        }
        b.skin(GRAIN);
    }

    static void patch(Brush b, float t, Motion m) {
        int black = 0x18161C;
        b.push().move(0, 4.6f, 0).turnZ(-13);
        b.skin(WOOD).wrap(0, 24, false, new float[]{4.75f, -0.1f, 4.95f, -0.1f, 4.95f, 0.55f, 4.75f, 0.55f}, black);
        b.pop();
        b.skin(FUR).push().move(2.05f, 3.6f, 4.95f).turnZ(-6);
        b.push().turnX(90).size(1, 1, 0.92f).lathe(14, true, new float[]{1.85f, -0.2f, 1.8f, 0.15f, 1.1f, 0.5f, 0, 0.62f}, black).pop();
        b.skin(METAL).push().turnX(90).size(1, 1, 0.92f).hoop(14, 0.02f, 1.82f, 0.13f, 0x4A4652).pop();
        b.push().move(0, 0.05f, 0.66f).pic(SKULL, 1.9f, 1.9f, 0xEDE8DA);
        b.pop().pop();
        // a scar on the other side and a golden ring in the ear
        b.skin(SMOOTH).rod(-2.7f, 5, 4.62f, -1.9f, 2.1f, 4.62f, 0.1f, 0xB5574F);
        for (int i = 0; i < 3; i++) b.rod(-2.85f + i * 0.28f, 4.3f - i * 0.85f, 4.64f, -2.05f + i * 0.28f, 4.45f - i * 0.85f, 4.64f, 0.07f, 0xB5574F);
        b.skin(METAL).push().move(-4.85f, 1.9f, 0.3f).turnZ(90).turnY(16 * wave(t, 0.8f) * (0.3f + m.speed)).hoop(12, 0, 0.75f, 0.17f, 0xFFC93A).pop();
        Hats.glint(b, -5.1f, 1.4f, 0.6f, 2.2f, t, 19, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void gentleman(Brush b, float t, Motion m) {
        int gold = 0xF0C04A, hair = 0x3A2618;
        lens(b, 2.05f, 3.6f, 4.95f, 1.65f, 0.22f, gold, 0x50B8E4FF, false);
        // the chain swings
        float s = 0.5f * wave(t, 0.5f) + m.swayX;
        b.skin(METAL);
        float[] way = {3.6f, 3.1f, 5, 0.1f, 4.4f, 1, 4.9f + 0.2f * s, 0.1f, 4.9f + 0.2f * s, -1.4f, 4.4f, 0.1f, 5 + 0.3f * s, -3, 3.4f, 0.1f};
        b.pipe(4, way, gold);
        for (int i = 0; i < 7; i++) {
            float q = i / 6f * 3, f = q - (int) Math.min(2, q);
            int k = (int) Math.min(2, q) * 4;
            b.ball(lerp(way[k], way[k + 4], f), lerp(way[k + 1], way[k + 5], f), lerp(way[k + 2], way[k + 6], f), 0.2f, 0xFFE08A);
        }
        // a curled moustache
        float twitch = 0.12f * wave(t, 0.4f);
        b.skin(FUR);
        for (int k = -1; k <= 1; k += 2) b.pipe(8, new float[]{0, 2, 5, 0.35f, k * 0.9f, 1.75f, 5.25f, 0.68f, k * 2.1f, 1.55f, 5.2f, 0.55f, k * 3.3f, 1.8f + twitch, 5, 0.36f, k * 4.1f, 2.6f + twitch, 4.9f, 0.24f, k * 3.9f, 3.35f + twitch, 4.95f, 0.16f, k * 3.3f, 3.3f + twitch, 5, 0}, hair);
        Hats.glint(b, 3, 4.8f, 5.4f, 2.4f, t, 23, 0xFFFFFF);
        b.skin(GRAIN);
    }

    static void beard(Brush b, float t, Motion m) {
        int white = 0xFFFFFF, shade = 0xE4E8F0;
        b.skin(FUR);
        // strands from the ears down over the chin; the lower they hang the more they swing
        for (int i = -4; i <= 4; i++) {
            float k = Math.abs(i), sx = m.swayX * 1.6f + 0.35f * wave(t + i * 0.08f, 0.5f), sz = m.swayZ * 2;
            b.pipe(8, new float[]{i * 1.06f, 1.9f + (k > 2 ? 0.5f : 0), 4.75f, 0.85f, i * 1.02f, 0.3f, 5.5f - k * 0.1f, 1.1f, i * 0.84f + sx * 0.3f, -1.7f, 5.7f - k * 0.16f - sz * 0.3f, 1.05f,
                    i * 0.56f + sx * 0.7f, -3.8f + k * 0.45f, 5.4f - k * 0.16f - sz * 0.7f, 0.75f, i * 0.32f + sx, -6 + k * 0.85f, 4.9f - sz, 0}, i % 2 == 0 ? white : shade);
        }
        for (int s = -1; s <= 1; s += 2) {
            b.ball(s * 4.55f, 2.9f, 3.4f, 0.5f, 1.2f, 1, shade);
            b.pipe(8, new float[]{0, 2.05f, 5.4f, 0.45f, s * 1.1f, 1.85f, 5.75f, 0.85f, s * 2.4f, 1.3f, 5.6f, 0.7f, s * 3.5f, 1.35f, 5.3f, 0.35f, s * 4, 2, 5.1f, 0}, white);
            b.pipe(8, new float[]{s * 0.9f, 4.7f, 4.75f, 0.3f, s * 2, 5.1f, 4.95f, 0.5f, s * 3.3f, 4.6f, 4.75f, 0}, white);
        }
        b.skin(GRAIN);
    }

    static void gum(Brush b, float t, Motion m) {
        float p = fract(t / 5.2f), grow = p < 0.72f ? smooth(p / 0.72f) : 0, r = 0.35f + 2.7f * grow * (1 + 0.03f * wave(t, 2)), pop = part(p, 0.72f, 0.86f);
        int c = 0xFF7DB8;
        b.skin(SMOOTH);
        if (p < 0.72f) {
            b.ball(0, 1.6f - 0.1f * r, 4.5f + r, r, r, r, alpha(c, 0.93f - 0.25f * grow));
            b.bright(true).push().move(-r * 0.4f, 1.6f + r * 0.38f, 4.5f + r * 1.72f).turnY(-24).turnX(-24).ball(0, 0, 0, r * 0.2f, r * 0.13f, 0.06f, 0xE0FFFFFF).pop();
            b.bright(false);
        } else {
            // it bursts, and the rest sticks to the face
            for (int i = 0; i < 12 && pop < 1; i++) {
                float a = i * 137.5f, h = 1 - 2 * (i + 0.5f) / 12, q = (float) Math.sqrt(1 - h * h), d = 3 + 4.5f * out(pop);
                b.ball(sin(a) * q * d, 1.4f + h * d - 5 * pop * pop, 7.2f + cos(a) * q * d, 0.42f * (1 - pop), c);
            }
            float stay = 1 - part(p, 0.93f, 1);
            b.ball(0, 1.5f, 4.55f, 1.7f * stay, 0.95f * stay, 0.22f, c);
            b.ball(1.2f, 2.1f, 4.55f, 0.6f * stay, 0.5f * stay, 0.18f, c);
        }
        b.skin(GRAIN);
    }
}
