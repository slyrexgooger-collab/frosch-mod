package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Hats.*;

/** Things that sit on the head although they are no real hats: crowns, animals, food and blocks. The head is the same as in {@link Hats}. */
final class Toppers {
    private Toppers() {
    }

    // ---------- gold crown ----------

    /** Metal, its light, its dark side, the velvet and its light side, three colors of the stones. */
    private static final int[][] CROWN = {{0xFFC233, 0xFFE58A, 0xC98412, 0x9C1237, 0xC21D4A, 0xFF2B55, 0x25D67A, 0x2F7BFF}, {0xF2A28C, 0xFFD2C2, 0xC06D5C, 0xF3D6D0, 0xFFF0EC, 0xFFFFFF, 0xFF7FB2, 0xFFFFFF}, {0xC3CCDA, 0xF4F8FF, 0x8891A3, 0x243B78, 0x3558A6, 0x4FB4FF, 0xB9E6FF, 0x4FB4FF},
            {0xD07B4E, 0xF3AD80, 0x98522F, 0x2C6B5A, 0x3F8F78, 0x4FE3C1, 0xFFD25A, 0x4FE3C1}, {0x5FB093, 0x93D8BE, 0x3E7F69, 0x8A4A2C, 0xB0643F, 0xFF9A5C, 0xFFD25A, 0xFF9A5C}, {0x2E2B38, 0x57516B, 0x1A1822, 0x3A1650, 0x5A2380, 0xC25CFF, 0xFF3DBE, 0xC25CFF},
            {0xFFC233, 0xFFE58A, 0xC98412, 0x8E1536, 0xB91F49, 0xFF2B55, 0x2F7BFF, 0x25D67A}, null};
    private static final String[] STONE = {".ab.", "aAbb", "abbc", ".bc."}, ERMINE = {"..a.......a.......a...", ".aaa..a..aaa..a..aaa..", "......a.......a......."};

    static void gold(Brush b, float t, Motion m) {
        int[] c = m.style == 7 ? new int[]{0xFFC233, 0xFFE58A, 0xC98412, mix(m.color, 0, 0.45f), mix(m.color, 0, 0.25f), m.color, 0xFFFFFF, m.color} : m.palette(CROWN);
        boolean royal = m.style == 6;
        b.skin(FUR).on(0, 7.5f, 0, 8.8f, 1.5f, 8.8f, c[3]).on(0, 9, 0, 7, royal ? 2.5f : 0.75f, 7, c[4]);
        // the band with a wide edge below and a narrow one above
        b.skin(METAL).ring(6, 2.5f, 4.3f, 0.7f, c[0]).ring(8.25f, 0.5f, 4.3f, 0.95f, c[1]);
        if (royal) {
            b.skin(FUR).on(0, 5.5f, 0, 11, 1.5f, 11, 0xF8F6F1);
            if (!b.rough) around(b, ERMINE, -5.5f, 5.5f, 5.53f, 0.5f, 0x2A2632);
            b.skin(METAL);
        } else b.ring(5.75f, 0.75f, 4.3f, 1, c[1]);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90).skin(METAL);
            // a high point in the middle of each side, one on every corner, and small ones between them
            point(b, 0, 4.65f, 2.75f, 1, c);
            point(b, 4.65f, 4.65f, 1.9f, 0.8f, c);
            if (!b.rough) for (int s = -1; s <= 1; s += 2) b.on(s * 2.5f, 8.7f, 4.65f, 1.25f, 1.1f, 0.6f, c[2]).on(s * 2.5f, 9.8f, 4.65f, 0.6f, 0.5f, 0.55f, c[1]);
            int stone = c[5 + (i == 0 ? 0 : i == 2 ? 2 : 1)];
            b.skin(SMOOTH).bright(true).pixels(STONE, -1.1f, 6.25f, 5.04f, 0.55f, 0, mix(stone, 0xFFFFFF, 0.55f), stone, mix(stone, 0, 0.4f)).bright(false);
            if (!b.rough) {
                for (int s = -1; s <= 1; s += 2) b.cube(s * 2.9f, 7.3f, 5.02f, 0.75f, 0.75f, 0.25f, 0xF7F3FF);
                Props.glint(b, 0.4f, 7.9f, 5.6f, 3, t, i * 5 + 1, 0xFFFFFF);
                Props.glint(b, 4.6f, 12.4f, 4.6f, 2.8f, t, i * 5 + 2, 0xFFF6C8);
            }
            if (royal) b.skin(METAL).push().move(0, 11.2f, 4.4f).turnX(-52).on(0, 0, 0, 1.2f, 5.2f, 0.5f, c[0]).pop();
            b.pop();
        }
        if (royal) b.skin(METAL).on(0, 13.9f, 0, 2, 2, 2, c[1]).on(0, 15.8f, 0, 0.6f, 2.25f, 0.6f, c[0]).on(0, 16.7f, 0, 1.75f, 0.6f, 0.6f, c[0]);
        b.skin(GRAIN);
    }

    /** A point of a crown in three steps with a ball. */
    private static void point(Brush b, float x, float z, float w, float h, int[] c) {
        float y = 8.7f, d = x == 0 ? 0.65f : w;
        b.on(x, y, z, w, 1.4f * h, d, c[0]).on(x, y + 1.4f * h, z, w * 0.62f, 1.4f * h, d * (x == 0 ? 0.9f : 0.62f), c[0]).on(x, y + 2.8f * h, z, w * 0.3f, 0.6f * h, x == 0 ? 0.5f : w * 0.3f, c[2]);
        b.on(x, y + 3.2f * h, z, 1.1f, 1.1f, 1.1f, c[1]);
    }

    // ---------- frog king ----------

    /** Skin, its dark side and spots, belly, the white of the eyes, pupil, crown. */
    private static final int[][] FROGS = {{0x4ADE80, 0x2BAE5E, 0xDCFFE6, 0xF8FFF0, 0x0D2017, 0xFFC233}, {0xD9793F, 0xB2572A, 0xF0CFA0, 0xFFE9C0, 0x2A1408, 0xFFC233}, {0xDEDAD0, 0xB5AD9D, 0xF8F5EC, 0xFFE3A0, 0x2B241C, 0xFFC233}, {0x5B8F4C, 0x3E6A38, 0xBCCB8A, 0xF2E9A8, 0x15200E, 0xFFC233},
            {0x2F7BE8, 0x14203C, 0x7FC4FF, 0xF1F7FF, 0x0A1020, 0xFFC233}, {0xF7C03A, 0xC98412, 0xFFE9A0, 0xFF2B55, 0x6A0A1E, 0xF4F8FF}, {0x1B1626, 0x0E0B15, 0x3A2560, 0xD98CFF, 0xF6D9FF, 0xB65CFF}, null};
    private static final String[] BACK = {".aa....", ".aa..a.", "....aaa", "a....a.", "aa.....", ".a..aa.", "....aa.", ".......", "aaaaaaa"}, SIDE = {".........", ".aa...a..", "..a..aa..", "........."}, PUPIL = {"aaaa", "abbC", "abbb", "aaaa"}, MOUTH = {"aaaaaaaaaaaaaaa", "a.............a"};

    static void frogKing(Brush b, float t, Motion m) {
        int k = m.color;
        int[] c = m.style == 7 ? new int[]{k, mix(k, 0, 0.3f), mix(k, 0xFFFFFF, 0.75f), 0xF8FFF0, 0x0D1420, 0xFFC233} : m.palette(FROGS);
        boolean gold = m.style == 5, dark = m.style == 6;
        // now and then it hops and turns once around; its legs fly to the side
        float p = part(fract(t / 7), 0.8f, 0.93f), up = hill(p), squash = p > 0 && p < 1 ? 1 + 0.14f * sin(p * 360) : 1, breath = 0.15f * wave(t, 0.6f);
        // the throat swells when it croaks
        float croak = hill(part(fract(t / 7), 0.3f, 0.36f)) + hill(part(fract(t / 7), 0.38f, 0.44f));
        b.push().move(0, 8.4f + up * 5, 0).turnY(360 * smooth(p)).size(1 / (float) Math.sqrt(squash), squash, 1 / (float) Math.sqrt(squash));
        b.skin(gold ? METAL : GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            // the legs hang down over the hair
            b.push().move(s * 3.9f, 1.6f, 2.6f).turnZ(s * up * 80).on(s * 0.9f, -4, 0, 1.4f, 4.4f, 2, c[0]).on(s * 1, -4.5f, 0.3f, 1.5f, 0.75f, 3, c[2]).pop();
            b.push().move(s * 3.7f, 2.4f, -2.8f).turnZ(s * up * 70).on(s * 0.9f, -2.4f, 0, 1.9f, 3, 4.2f, c[1]).on(s * 1.2f, -4.6f, 0.6f, 1.4f, 2.6f, 2, c[0]).on(s * 1.3f, -5, 0.9f, 1.5f, 0.75f, 3.2f, c[2]).pop();
        }
        b.on(0, 0, -0.25f, 7.5f, 3, 9, c[0]).on(0, 0.4f, 0.1f, 6.5f, 2.4f, 9, c[2]);
        if (croak > 0.02f) b.on(0, 0.2f, 4, 5, 2.2f, 1 + 2 * croak, c[2]);
        b.push().move(0, 3, -0.2f).turnX(-2 - breath * 8);
        b.on(0, 0, 0, 8, 2.75f + breath, 9, c[0]);
        if (!b.rough) {
            b.skin(SMOOTH).push().move(0, 2.78f + breath, 0).turnX(-90).pixels(BACK, -3.5f, -4.4f, 0, 1, 0, c[1]).pop();
            for (int i = 1; i < 4; i += 2) b.push().turnY(i * 90).pixels(SIDE, -4.5f, 0.2f, 4.03f, 1, 0, c[1]).pop();
            b.pixels(MOUTH, -3.75f, -0.3f, 4.53f, 0.5f, 0, mix(c[1], 0, 0.35f)).cube(-0.75f, 1.6f, 4.5f, 0.4f, 0.4f, 0.1f, c[1]).cube(0.75f, 1.6f, 4.5f, 0.4f, 0.4f, 0.1f, c[1]);
            if (m.style == 0 || m.style == 7) b.cube(-2.9f, 0.9f, 4.52f, 1, 0.5f, 0.06f, 0xFF9DB4).cube(2.9f, 0.9f, 4.52f, 1, 0.5f, 0.06f, 0xFF9DB4);
        }
        boolean blink = fract(t * 0.23f) > 0.965f;
        for (int s = -1; s <= 1; s += 2) {
            b.skin(gold ? METAL : GRAIN).on(s * 2.6f, 2.25f, 2.9f, 3, 2.75f, 3, c[0]);
            if (blink) b.cube(s * 2.6f, 3.7f, 4.4f, 2.25f, 0.3f, 0.12f, c[1]);
            else b.bright(gold || dark).skin(SMOOTH).pixels(PUPIL, s * 2.6f - 1.1f, 2.55f, 4.44f, 0.55f, 0, c[3], c[4], 0xFFFFFF).bright(false);
        }
        b.move(0, 2.7f, -0.6f).turnZ(-7);
        crown(b, c[5]);
        b.pop().pop();
        if (dark && !b.rough) for (int i = 0; i < 6; i++) Props.glint(b, sin(i * 61) * 6, 9 + i * 1.2f, cos(i * 61) * 6, 2.6f, t, i, 0xD98CFF);
        b.skin(GRAIN);
    }

    /** A small square crown that stands on 0, 0, 0; a red stone shines in front. */
    static void crown(Brush b, int color) {
        int light = mix(color, 0xFFFFFF, 0.4f);
        b.skin(METAL).ring(0, 1.1f, 1.4f, 0.4f, color);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).on(0, 1.1f, 1.6f, 0.9f, 0.9f, 0.4f, color).on(1.6f, 1.1f, 1.6f, 0.4f, 1.3f, 0.4f, light).pop();
        b.bright(true).skin(SMOOTH).cube(0, 0.6f, 1.82f, 0.7f, 0.7f, 0.12f, 0xFF2B55).bright(false).skin(GRAIN);
    }

    // ---------- mushroom ----------

    /** Cap, its dark lower edge, its light top, spots, the soft side below, spores. */
    private static final int[][] CAPS = {{0xD0252F, 0xA01822, 0xE23B42, 0xFFF6EA, 0xE8D3AE, 0xFFE8B0}, {0x9A7350, 0x7A5839, 0xB38B65, 0xC9A47E, 0xE3CBA6, 0xE8D3AE}, {0x9B1C2B, 0x6E101D, 0xB92B36, 0xFFA63D, 0x5A1620, 0xFF7A3C}, {0x17858A, 0x0F5F66, 0x1FA89C, 0xFFA052, 0x0D4A50, 0x3FE0C8},
            {0x24386E, 0x182650, 0x31508F, 0x6FF6FF, 0x7FD9E8, 0x8FFBFF}, {0xB8262C, 0x8F1A20, 0xCB363A, 0xF3EEE8, 0xE8B9B0, 0xFFD9D0}, {0xD0252F, 0xA01822, 0xE23B42, 0xFFF6EA, 0xE8D3AE, 0xFFE27A}};
    private static final String[] GILLS = {"a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a", "a.a.a.a.a.a.a"};
    /** The spots on the cap: side (4 is the top), x, y, width and height. */
    private static final float[][] DOTS = {{0, -5, 7, 3, 2}, {0, 1.5f, 7.75f, 2, 2}, {0, -1.5f, 10.4f, 2, 1.2f}, {1, -2, 7, 3, 2}, {1, 3.5f, 8, 2, 1.5f}, {1, 2, 10.4f, 2, 1.2f}, {2, -4.5f, 7.5f, 2, 2}, {2, 0, 7, 3, 2}, {2, -3, 10.4f, 2, 1.2f}, {3, -4, 7.75f, 2, 2}, {3, 1, 7, 3, 2.25f}, {3, 0, 10.4f, 2, 1.2f}, {4, -1.5f, -1.5f, 3, 3}, {4, 2.5f, 2, 2, 2}, {4, -4.5f, 2.75f, 2, 2}, {4, -4.25f, -4.5f, 2, 2.5f}, {4, 2, -4.25f, 3, 2}};

    static void mushroom(Brush b, float t, Motion m) {
        int[] c = m.palette(CAPS);
        boolean brown = m.style == 1, fungus = m.style == 2 || m.style == 3, glow = m.style == 4, cow = m.style == 5, house = m.style == 6;
        float breath = 1 + 0.012f * wave(t, 0.4f);
        b.push().turnZ(-3).turnX(-2).move(0, 6, 0).size(breath, 1 / breath, breath).move(0, -6, 0);
        b.skin(GRAIN);
        if (brown) {
            // wide and flat
            plate(b, 5.75f, 13, 0.75f, 1.5f, c[4]);
            plate(b, 6.25f, 16.5f, 1, 2, c[1]);
            plate(b, 7.2f, 16, 1.75f, 2, c[0]);
            plate(b, 8.9f, 12.5f, 1, 2, c[2]);
            b.on(0, 9.8f, 0, 7, 0.75f, 7, c[2]);
            if (!b.rough) snail(b, t);
        } else if (fungus) {
            plate(b, 5.75f, 12.5f, 1, 1.5f, c[1]);
            plate(b, 6.5f, 13, 3, 1.5f, c[0]);
            plate(b, 9.4f, 11, 2.25f, 1.5f, c[0]);
            b.on(0, 11.6f, 0, 7.5f, 1.75f, 7.5f, c[2]).on(0, 13.2f, 0, 4, 1.25f, 4, c[2]);
            vines(b, t, m, c);
        } else {
            plate(b, 5.6f, 11.5f, 0.75f, 1.5f, c[4]);
            plate(b, 6, 14, 1, 2, c[1]);
            plate(b, 6.9f, 14, 2.75f, 2, c[0]);
            plate(b, 9.6f, 12, 2.25f, 1.5f, c[0]);
            plate(b, 11.8f, 8.5f, 1.25f, 1.25f, c[2]);
        }
        if (!b.rough) b.push().move(0, brown ? 6.23f : 5.98f, 0).turnX(90).skin(SMOOTH).pixels(GILLS, -6.5f, -6.5f, 0, 1, 0, mix(c[4], 0, 0.16f)).pop();
        float shine = glow || fungus ? 0.55f + 0.45f * wave(t, 0.35f) : 0;
        b.bright(glow || fungus).skin(SMOOTH);
        if (!brown) for (float[] d : DOTS) {
            boolean top = d[0] == 4;
            if (b.rough && d[3] < 3) continue;
            b.push();
            if (top) b.move(0, fungus ? 14.45f : 13.05f, 0).turnX(-90);
            else b.turnY(d[0] * 90);
            if (top && fungus) {
                b.pop();
                continue;
            }
            // the upper row belongs to the second step, which is narrower
            float z = top ? Math.abs(d[1] + d[3] / 2) > 3 || Math.abs(d[2] + d[4] / 2) > 3 ? -1.25f : 0 : d[2] > 10 ? fungus ? 5.5f : 6 : fungus ? 6.5f : 7;
            b.box(d[1], d[2], z - 0.1f, d[3], d[4], 0.3f, mix(c[3], c[0], glow || fungus ? 0.45f * shine : 0)).pop();
        }
        b.bright(false).skin(GRAIN);
        if (cow) for (int s = -1; s <= 1; s += 2) {
            // ears and horns, and a small mushroom next to them
            b.push().move(s * 5.6f, 10, 1.5f).turnZ(-s * (14 + 5 * wave(t + s, 0.4f))).skin(FUR).cube(s * 1.8f, 0, 0, 3.6f, 1.6f, 2, c[0]).cube(s * 1.8f, -0.1f, 0.95f, 2.6f, 0.9f, 0.2f, 0xF3C9C0).pop();
            b.skin(GRAIN).on(s * 4, 11, 1.8f, 1.25f, 2.75f, 1.25f, 0xD9D3C6).on(s * 4, 13.6f, 1.8f, 0.8f, 0.75f, 0.8f, 0xF4F0E6);
        }
        if (cow) small(b, 1.5f, 13, -1, 1, 0xD0252F, 0xF3EEE8);
        if (house) house(b, t);
        b.pop();
        if (b.rough) return;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 9; i++) {
            float p = fract(t * 0.2f + rnd(i + 4)), a = rnd(i + 9) * 360 + p * 80, r = 6.5f + 4 * p, old = b.fade(hill(p));
            b.cube(sin(a) * r, 7 - p * 7 + 2 * wave(t + i, 0.3f), cos(a) * r, 0.4f, c[5]);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** A snail crawls slowly around the edge of the cap. */
    private static void snail(Brush b, float t) {
        b.push().turnY(-t * 5).move(5.2f, 9.9f, 0).skin(FUR).on(0, 0, 0.3f, 1.2f, 0.75f, 3.6f, 0xE2C79A).on(0, 0.5f, 1.7f, 1, 1, 0.9f, 0xE2C79A);
        b.skin(SCALES).on(0, 0.6f, -0.4f, 1.5f, 2.2f, 2.2f, 0xC4703A).on(0, 1.1f, -0.4f, 1.7f, 1.2f, 1.2f, 0xE39A5A).skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) b.on(s * 0.35f, 1.4f, 2, 0.2f, 0.8f, 0.2f, 0xE2C79A).cube(s * 0.35f, 2.3f, 2, 0.4f, 0x2A1C12);
        b.pop().skin(GRAIN);
    }

    /** A small mushroom with its stem on y. */
    private static void small(Brush b, float x, float y, float z, float s, int cap, int stem) {
        b.push().move(x, y, z).size(s).skin(GRAIN).on(0, 0, 0, 1.25f, 1.75f, 1.25f, stem).on(0, 1.5f, 0, 3.25f, 1.25f, 3.25f, cap).on(0, 2.7f, 0, 2, 0.6f, 2, cap).on(0.6f, 3.2f, 0.4f, 0.75f, 0.15f, 0.75f, 0xFFF6EA).pop();
    }

    /** Vines hang down from a fungus at the sides and at the back; those of the nether glow at the end. */
    private static void vines(Brush b, float t, Motion m, int[] c) {
        for (int i = 0; i < 9; i++) {
            int n = 2 + (int) (rnd(i + 12) * 3);
            b.push().turnY(90 + i / 3 * 90).move((i % 3 - 1) * 4 + rnd(i) - 0.5f, 6, 6.1f);
            for (int k = 0; k < (b.rough ? 1 : n); k++) {
                b.turnZ(5 * wave(t - k * 0.2f + i, 0.35f) - m.swayX * 6).turnX(m.swayZ * -8 + 3 * wave(t + i * 0.7f - k * 0.2f, 0.27f));
                b.skin(FUR).on(0, -1.75f, 0, 0.9f - k * 0.12f, 1.8f, 0.5f, k % 2 == 0 ? c[0] : c[1]).move(0, -1.65f, 0);
            }
            b.bright(true).skin(SMOOTH).cube(0, -0.2f, 0, 0.7f, c[3]).bright(false).pop();
        }
    }

    /** Windows with light behind them, a door at the back and a chimney: somebody lives in this mushroom. */
    private static void house(Brush b, float t) {
        for (int i = 0; i < 4; i++) {
            float on = 0.75f + 0.25f * noise(t * 2, i * 7);
            b.push().turnY(i * 90).skin(WOOD);
            if (i == 2) b.on(0.5f, 6.9f, 7, 3.4f, 3.6f, 0.5f, 0x6D4527).on(0.5f, 6.9f, 7.1f, 2.6f, 3, 0.5f, 0x9A6638).cube(1.4f, 8.3f, 7.4f, 0.4f, 0.4f, 0.3f, 0xFFD25A);
            else {
                b.on(-0.1f, 6.9f, 7, 3.4f, 2.7f, 0.5f, 0x6D4527);
                b.bright(true).skin(SMOOTH).box(-1.45f, 7.2f, 7.45f, 1.2f, 2, 0.1f, mix(0xC98A2A, 0xFFE27A, on)).box(0.05f, 7.2f, 7.45f, 1.2f, 2, 0.1f, mix(0xC98A2A, 0xFFE27A, on)).bright(false);
            }
            b.pop();
        }
        b.skin(SCALES).on(-3.2f, 11.5f, -2.5f, 2, 3.75f, 2, 0xB06A50).on(-3.2f, 15, -2.5f, 2.5f, 0.6f, 2.5f, 0x8A4A36);
        if (b.rough) return;
        b.skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.22f + i / 4f), old = b.fade((1 - p) * 0.8f);
            b.push().move(-3.2f + p * 1.5f, 15.8f + p * 5, -2.5f).turnY(i * 40).cube(0, 0, 0, 0.8f + p * 1.2f, 0xE8E8EE).pop();
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- cake ----------

    /** Icing, its shade, dough, the dark bottom, the little things on top, the plate. */
    private static final int[][] CAKES = {{0xFFFDF8, 0xE6DDD2, 0xB9743C, 0x7E4A24, 0xD8262F, 0xE8EDF5}, {0x6B3D26, 0x4F2B1B, 0x40241A, 0x2A1610, 0xFFF3E0, 0xE8EDF5}, {0xFF9CC2, 0xF07FAC, 0xF4D9A4, 0xD9AE6E, 0xFFFFFF, 0xFFFFFF}, {0xFFFDF8, 0xE6DDD2, 0xE8323F, 0xE8323F, 0xFF5C9A, 0xE8EDF5},
            {0x5FD97F, 0x43BD66, 0xC8E89A, 0x93BD62, 0x43BD66, 0xE8EDF5}, {0xF7B731, 0xDB8F1B, 0xE0A254, 0xA9601C, 0xFFE9A0, 0x9A6638}, {0xFFFFFF, 0xE6E9F2, 0xFFF3E0, 0xE3D3B4, 0xF3C64E, 0xF3C64E}};
    /** The icing that runs down the side, and what lies on top, like on the block of the game. */
    private static final String[] DRIPS = {"aaaaaaaaaaaaaa", "aaaaaaaaaaaaaa", "aabaaabbaaaaba", ".a.baa..aab.a.", "....a....a...."}, FRUIT = {"..............", ".aa....a...aa.", ".a....aa....a.", "..............", "....a.........", "...aa....aa...", ".........a....", "..............", ".a.........a..", ".aa..aa...aa..", "......a.......", "..............", "..aa.....aa...", ".............."};

    static void cake(Brush b, float t, Motion m) {
        int[] c = m.palette(CAKES);
        boolean berries = m.style == 2, rainbow = m.style == 3, frog = m.style == 4, honey = m.style == 5, wedding = m.style == 6;
        b.push().move(0, 8.3f, 0).turnZ(3 * m.swayX);
        b.skin(METAL);
        plate(b, 0, 12.5f, 0.5f, 1.5f, c[5]);
        b.skin(GRAIN);
        if (rainbow) for (int i = 0; i < 5; i++) b.on(0, 0.5f + i, 0, 10, 1, 10, hue(0.8f - i * 0.19f));
        else b.on(0, 0.5f, 0, 10, 5, 10, c[2]).on(0, 0.5f, 0, 10.1f, 0.75f, 10.1f, c[3]);
        b.skin(SMOOTH).on(0, 5.2f, 0, 10.2f, 0.6f, 10.2f, c[0]);
        around(b, DRIPS, -5, 2.15f, 5.06f, 10 / 14f, c[0], c[1]);
        if (!berries && !frog && !b.rough) b.push().move(0, 5.83f, 0).turnX(-90).pixels(FRUIT, -5, -5, 0, 10 / 14f, 0, c[4]).pop();
        if (berries) for (int i = 0; i < 8; i++) {
            // strawberries and cream take turns at the edge
            b.push().turnY(i * 45).move(0, 5.7f, i % 2 == 0 ? 3.9f : 5.3f);
            if (i % 2 == 0) b.on(0, 0, 0, 1.75f, 1.5f, 1.75f, 0xE2203A).on(0, 1.4f, 0, 1.1f, 0.4f, 1.1f, 0x4FB04A);
            else b.on(0, 0, 0, 1.6f, 0.75f, 1.6f, 0xFFFFFF).on(0, 0.7f, 0, 0.9f, 0.6f, 0.9f, 0xFFF3F7);
            b.pop();
        }
        if (frog) {
            frogEyes(b, t, 2.75f, 5.6f, 3.6f, c[0], 0x8CF7B2);
            b.skin(SMOOTH).pixels(GRIN, -2.75f, 1.4f, 5.12f, 0.5f, 0, 0x17683A, 0xFF9DB4);
        }
        if (honey && !b.rough) bee(b, t);
        float y = 5.8f;
        if (wedding) {
            b.on(0, 5.7f, 0, 6, 3.25f, 6, c[2]).on(0, 8.6f, 0, 6.2f, 0.5f, 6.2f, c[0]);
            around(b, DRIPS, -3, 6.9f, 3.06f, 6 / 14f, c[0], c[1]);
            b.push().move(0, 9, 0).turnY(t * 30).bright(true).pixels(LOVE, -1.75f, 0.2f, -0.3f, 0.5f, 0.6f, 0xFF4F7E, 0xFFFFFF).bright(false).pop();
        } else {
            int[] wax = {0x4DB4FF, 0xFFD23C, 0x55E07A, 0xFF7BB0, 0xA873FF};
            for (int i = frog ? 3 : 0; i < 5; i++) candle(b, t, i == 0 ? 0 : (i & 1) == 0 ? 2.75f : -2.75f, y, i == 0 ? 0 : i > 2 ? -2.75f : 2.75f, m.swayZ, wax[i], i);
            b.glow(0, y + 4.4f, frog ? -2.75f : 0, 11, 0xFFA53A, 0.4f + 0.1f * noise(t * 5, 3));
        }
        b.skin(GRAIN).pop();
    }

    private static final String[] GRIN = {"bb.......bb", "bba.....abb", "..aaaaaaa.."}, LOVE = {".aa.aa.", "abaaaaa", "aaaaaaa", ".aaaaa.", "..aaa..", "...a..."};

    /** A candle that stands on y; its flame bends back when the wearer runs. */
    static void candle(Brush b, float t, float x, float y, float z, float wind, int wax, int seed) {
        float f = 0.85f + 0.3f * noise(t * 7, seed * 9), lean = 0.3f * (noise(t * 3, seed + 40) - 0.5f);
        b.skin(SMOOTH).on(x, y, z, 1.1f, 2.6f, 1.1f, wax).on(x, y + 2.35f, z, 1.2f, 0.3f, 1.2f, mix(wax, 0xFFFFFF, 0.45f)).on(x, y + 2.6f, z, 0.25f, 0.6f, 0.25f, 0x2A2220);
        b.bright(true).on(x + lean * 0.4f, y + 2.95f, z - wind * 0.3f, 0.8f, 0.9f * f, 0.8f, 0xFFB52E).on(x + lean, y + 2.95f + 0.8f * f, z - wind * 0.7f, 0.45f, 0.75f * f, 0.45f, 0xFFF2B0).bright(false);
    }

    /** A bee in love with the honey: it flies around it. */
    private static void bee(Brush b, float t) {
        float a = t * 55, flap = 30 * wave(t, 9);
        b.push().move(sin(a) * 8.5f, 8 + 1.5f * wave(t, 0.31f), cos(a) * 8.5f).turnY(a + 90).skin(FUR);
        b.cube(0, 0, 0, 2, 1.9f, 3, 0xF9C932).cube(0, 0, 0.3f, 2.05f, 1.95f, 0.6f, 0x33291F).cube(0, 0, -0.9f, 2.05f, 1.95f, 0.6f, 0x33291F);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(SMOOTH).push().move(s * 0.4f, 1, 0).turnZ(s * (24 + flap)).cube(s * 1, 0, -0.2f, 1.8f, 0.15f, 1.3f, 0xB0E8F6FF).pop();
            b.cube(s * 0.55f, 0.25f, 1.52f, 0.5f, 0.6f, 0.06f, 0x1A1410).on(s * 0.4f, 0.8f, 1.5f, 0.2f, 0.7f, 0.2f, 0x33291F);
        }
        b.pop().skin(GRAIN);
    }

    // ---------- nest ----------

    /** Feathers, their shade, beak, and the red of the hens. The parrots have a color each. */
    private static final int[][] BIRDS = {{0xFFD94A, 0xF0B32A, 0xFF8A2B, 0}, {0xF8F6F2, 0xD8D3CA, 0xF2B632, 0xD8262F}, {0xC9803F, 0x9A5A28, 0xF2B632, 0xD8262F}, {0x5E7F86, 0x456067, 0xE8AE42, 0xC4303A}}, PARROTS = {{0xE2303E, 0xB01B2A, 0x33333D, 0}, {0x2F86E8, 0xF7C531, 0x33333D, 0}, {0x5FCB4A, 0x3E9A34, 0x33333D, 0}};
    private static final String[] LOOK = {"a...a"}, SCALE = {"a..a.a", ".a....", "a...a.", "..a..a"};

    static void nest(Brush b, float t, Motion m) {
        // it lies around the top of the head like a wreath
        b.skin(WOOD).ring(6.9f, 1.4f, 4.2f, 1.3f, 0x5E4022).ring(8.2f, 1.2f, 4, 1.9f, 0x7A5430).ring(9.3f, 0.7f, 4.4f, 1.2f, 0x94693C);
        b.skin(STRAW).on(0, 8.3f, 0, 9, 0.75f, 9, 0xD9B45E);
        for (int i = 0; i < (b.rough ? 0 : 14); i++) {
            // loose twigs
            b.skin(WOOD).push().turnY(i * 90 + rnd(i) * 40 - 20).move(rnd(i + 30) * 6 - 3, 7.4f + 2.4f * rnd(i + 60), 5.7f).turnZ(rnd(i + 90) * 50 - 25);
            b.cube(0, 0, 0, 4 + 2 * rnd(i + 120), 0.45f, 0.45f, i % 3 == 0 ? 0xB88A56 : i % 3 == 1 ? 0x4E351C : 0x94693C).pop();
        }
        if (m.style == 6) egg(b, t);
        else for (int i = 0; i < 3; i++) {
            // they jump one after the other and cry for food
            float p = fract(t * 0.42f + i / 3f), up = p < 0.3f ? Math.abs(sin(p / 0.3f * 360)) : 0, open = p < 0.3f ? Math.abs(sin(p / 0.3f * 540)) : 0, a = i * 120;
            b.push().move(sin(a) * 2.3f, 9 + up * 1.3f, cos(a) * 2.3f).turnY(a * 0.35f + 24 * wave(t + i * 1.7f, 0.16f));
            if (m.style == 5) froglet(b, t, i, open);
            else bird(b, m.style == 4 ? PARROTS[i] : m.palette(BIRDS), open, up, m.style == 4);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** A young bird with the shape of the chickens in the game, standing on 0, 0, 0. */
    private static void bird(Brush b, int[] c, float open, float up, boolean parrot) {
        b.skin(FUR).on(0, 0, -0.3f, 2.9f, 2.5f, 3.4f, c[0]).on(0, parrot ? 0.2f : 1.4f, -2.2f, 1.5f, 1.5f, parrot ? 1.8f : 0.9f, c[1]);
        b.on(0, 2.2f, 0.9f, 2.4f, 2.9f, 2, c[0]);
        if (parrot) b.on(0, 5, 0.5f, 0.6f, 0.9f, 1.3f, c[1]);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 1.45f, 2.2f, -0.3f).turnZ(s * (6 + 60 * up)).on(s * 0.25f, -1.8f, 0, 0.5f, 1.9f, 2.4f, c[1]).pop();
        b.skin(SMOOTH).pixels(LOOK, -1.12f, 3.7f, 1.93f, 0.45f, 0, 0x1A1512);
        b.on(0, 3.25f, 2.3f, 1.2f, 0.5f, 1, c[2]).on(0, 2.85f - open * 0.6f, 2.2f, 1, 0.4f, 0.8f, mix(c[2], 0, 0.2f));
        if (c[3] != 0) b.on(0, 2.1f, 2, 0.6f, 0.75f, 0.4f, c[3]).on(0, 5, 0.9f, 0.5f, 0.6f, 1.2f, c[3]);
    }

    /** A small frog that croaks. */
    private static void froglet(Brush b, float t, int i, float croak) {
        int[] c = FROGS[i];
        b.skin(GRAIN).on(0, 0, 0, 3, 1.6f, 3.4f, c[2]).on(0, 1.5f, 0, 3.4f, 1.6f, 3.6f, c[0]).on(0, 0.3f, 1.6f, 1.8f, 1.1f, 0.4f + croak, c[2]);
        boolean blink = fract(t * 0.23f + rnd(i)) > 0.96f;
        for (int s = -1; s <= 1; s += 2) {
            b.skin(GRAIN).on(s * 1.1f, 2.9f, 1, 1.25f, 1.25f, 1.25f, c[0]).on(s * 1.7f, 0, 0.9f, 0.8f, 1.2f, 1.1f, c[1]);
            b.skin(SMOOTH).cube(s * 1.1f, 3.5f, 1.65f, 0.8f, blink ? 0.2f : 0.7f, 0.06f, c[4]);
        }
    }

    /** The egg of a dragon. Something in it is alive: it shakes now and then. */
    private static void egg(Brush b, float t) {
        float p = fract(t / 6), shake = 7 * wave(t, 4) * hill(part(p, 0.6f, 0.8f));
        b.push().move(0, 8.9f, 0).turnZ(shake).skin(GEM);
        b.on(0, 0, 0, 5, 1, 5, 0x1C1228).on(0, 1, 0, 6.5f, 3, 6.5f, 0x241634).on(0, 4, 0, 5.5f, 1.25f, 5.5f, 0x2A1A3C).on(0, 5.25f, 0, 4, 1, 4, 0x2F1D44).on(0, 6.25f, 0, 2, 0.75f, 2, 0x3A2456);
        b.skin(SMOOTH).bright(true);
        around(b, SCALE, -2.4f, 1.2f, 3.28f, 0.75f, mix(0x4A2A78, 0xC77BFF, 0.5f + 0.5f * wave(t, 0.4f)));
        for (int i = 0; i < (b.rough ? 0 : 7); i++) {
            float q = fract(t * 0.3f + rnd(i)), a = rnd(i + 9) * 360 + q * 90, r = 3 + 3 * q, old = b.fade(hill(q));
            b.cube(sin(a) * r, 1 + q * 7, cos(a) * r, 0.5f, 0xB65CFF);
            b.unfade(old);
        }
        b.bright(false).pop();
    }

}
