package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Packs.DOT;
import static de.slyrex.frosch.cosmetic.Packs.behind;

/** Arms and legs that grow out of the back. They reach backwards first, so that the arms of the wearer can swing in front of them. */
final class Limbs {
    private Limbs() {
    }

    // ---------- tentacles ----------

    private static final int GLOWING = 2, SCULK = 3, KRAKEN = 4, BERRIES = 5, ROBOT = 6;
    /** For the upper, the middle and the lower pair: the direction it starts in, how far every part bends against the one before it, how far the last two bend more, and how far it reaches back. */
    private static final float[] START = {72, 24, -40}, CURL = {-14, -6, 9}, TIP = {-14, -16, 22}, BACK = {24, 34, 28};
    private static final int PARTS = 6;
    private static final String[] SUCKERS = {"a.a"}, SQUID_EYES = {"ab....ba", "ab....ba"}, BIG_EYE = {"..aaaa..", ".aaaaaa.", "aaaaaaaa", "aaaaaaaa", ".aaaaaa.", "..aaaa.."}, CORE = {".aa.", "aBBa", "aBBa", ".aa."}, LEAF = {".aa", "aab", "ab."},
            VENTS = {"aaaa", "....", "aaaa"};

    static void tentacles(Brush b, float t, Motion m) {
        int kind = m.style, own = mix(m.color, 0x3A1E5A, 0.35f);
        // skin, light tip, dark body, suckers
        int[] c = m.palette(new int[]{own, mix(m.color, 0xFFFFFF, 0.45f), mix(own, 0, 0.35f), 0xFFE3F0}, new int[]{0x3F6484, 0x8CB0CC, 0x274058, 0xF0DCE8}, new int[]{0x2A9A8C, 0x9CFFE0, 0x145A5C, 0xE8FFF6}, new int[]{0x124650, 0x2AE8E0, 0x0A2A34, 0x29DFEB},
                new int[]{0xA8324A, 0xF0808A, 0x6A1C30, 0xFFD8C8}, new int[]{0x5C8C2C, 0x9CC84A, 0x3A5E1E, 0xB8E060}, new int[]{0x9AA4B4, 0xD8DEE9, 0x3E4656, m.color});
        trunk(b, t, kind, c);
        for (int i = 0; i < 6; i++) {
            int s = i % 2 == 0 ? 1 : -1, row = i / 2;
            b.push().move(s * 1.5f, -3 - row * 2.1f, -3.3f).size(s, 1, 1).turnY(BACK[row] + 10 * Math.max(0, m.swayZ)).turnZ(START[row] - 14 * m.air);
            for (int k = 0; k < PARTS; k++) {
                // a wave runs from the root to the tip
                float w = 2.3f - k * 0.3f, bend = CURL[row] * (1 - 0.6f * m.air) + (k > 3 ? TIP[row] : 0) + 6.5f * wave(t - k * 0.13f + i * 0.31f, 0.33f) + s * 5 * m.swayX;
                b.turnZ(bend).turnY(4 * wave(t - k * 0.12f + i * 0.17f, 0.23f) - 3);
                boolean light = (kind == GLOWING || kind == SCULK) && k > 3;
                b.bright(light).skin(kind == ROBOT ? METAL : SMOOTH).box(-0.25f, -w / 2, -w / 2, 3.6f, w, w, k < 3 ? kind == ROBOT && k % 2 == 1 ? c[2] : c[0] : mix(c[0], c[1], (k - 2) / 3f)).bright(false);
                if (!b.rough && k < PARTS - 1) details(b, t, kind, k, w, i, c);
                b.move(3.3f, 0, 0);
            }
            tip(b, t, kind, i, c);
            b.pop();
        }
        Wings.halo(b, 0, -5, -5.2f, 13, kind == KRAKEN ? 0xFFB03A : kind == ROBOT || kind == BERRIES ? c[3] : c[1], 0.3f);
        if (kind == GLOWING || kind == SCULK) Wings.dust(b, t, c[1], c[3]);
        b.skin(GRAIN);
    }

    /** What the arms grow out of. */
    private static void trunk(Brush b, float t, int kind, int[] c) {
        boolean shut = fract(t * 0.19f) > 0.96f;
        b.skin(kind == ROBOT ? METAL : kind == BERRIES ? GRAIN : SMOOTH).box(-2.6f, -9.4f, -4.4f, 5.2f, 7.8f, 2.6f, kind == ROBOT ? c[2] : c[0]).box(-1.9f, -8.6f, -5, 3.8f, 6.2f, 0.8f, kind == ROBOT ? c[0] : c[2]);
        switch (kind) {
            case SCULK -> {
                float beat = hill(fract(t * 0.6f) * 2);
                behind(b, CORE, 0, -6.9f, -5.03f, 0.8f, c[0], mix(c[0], c[3], 0.35f + 0.65f * beat));
            }
            case KRAKEN -> {
                // it looks around
                b.bright(true);
                if (!shut) behind(b, BIG_EYE, 0, -7, -5.03f, 0.55f, 0xFFC83A);
                b.bright(false);
                float look = 0.8f * smooth(noise(t * 0.7f, 81)) * 2 - 0.8f;
                b.box(shut ? -1.8f : look - 0.3f, shut ? -5.6f : -6.8f, -5.12f, shut ? 3.6f : 0.6f, shut ? 0.4f : 2.8f, 0.1f, 0x1E0A10);
            }
            case BERRIES -> {
                behind(b, LEAF, -1, -4.6f, -5.06f, 0.8f, c[1], c[3]);
                behind(b, LEAF, 1.1f, -7.4f, -5.06f, 0.8f, c[1], c[3]);
                behind(b, LEAF, -0.7f, -9, -5.06f, 0.6f, c[0], c[1]);
            }
            case ROBOT -> {
                behind(b, VENTS, 0, -8.2f, -5.03f, 0.75f, c[2]);
                b.bright(true).skin(SMOOTH).cube(0, -4.4f, -5, 1.8f, 1.8f, 0.5f, mix(shade(c[3], 0.5f), mix(c[3], 0xFFFFFF, 0.5f), hill(fract(t * 0.5f)))).bright(false);
            }
            default -> behind(b, SQUID_EYES, 0, -7, -5.03f, 0.6f, shut ? c[2] : 0xFFFFFF, shut ? c[2] : 0x10141C);
        }
    }

    /** Suckers, leaves or lamps on one part of an arm, on the side that is seen from behind. */
    private static void details(Brush b, float t, int kind, int k, float w, int i, int[] c) {
        if (kind == BERRIES) {
            if (k % 2 == 0) return;
            b.push().move(1.6f, w / 2 - 0.2f, -w / 2 - 0.05f).turnZ(18 * wave(t + k * 0.2f + i, 0.4f));
            behind(b, LEAF, 0, 0, 0, 0.7f, c[1], c[3]);
            b.pixels(LEAF, -1, 0, 0.1f, 0.7f, 0, c[1], c[3]).pop();
            return;
        }
        boolean lamp = kind == ROBOT || kind == GLOWING || kind == SCULK;
        b.bright(lamp);
        int color = kind == ROBOT || kind == SCULK ? mix(shade(c[3], 0.35f), c[3], hill(fract(t * 0.7f - k * 0.14f + i * 0.21f))) : c[3];
        behind(b, SUCKERS, 1.5f, kind == ROBOT ? -w * 0.14f : -w * 0.4f, -w / 2 - 0.03f, w * 0.3f, color);
        b.bright(false);
    }

    /** What is at the end of an arm. */
    private static void tip(Brush b, float t, int kind, int i, int[] c) {
        if (kind == BERRIES) {
            // the berries grow in small groups and shine
            b.skin(SMOOTH).cube(0.5f, 0.5f, 0, 1, 0.5f, 1, c[2]).bright(true).cube(0.5f, -0.4f, 0, 1.6f, 1.5f, 1.6f, mix(0xFF9A2E, 0xFFD25A, 0.5f + 0.5f * wave(t + i * 0.3f, 0.4f))).bright(false);
        } else if (kind == ROBOT) {
            // a claw that opens and closes
            float open = 24 + 16 * wave(t + i * 0.23f, 0.35f);
            b.skin(METAL).cube(0.2f, 0, 0, 1.2f, c[2]);
            for (int s = -1; s <= 1; s += 2) b.push().move(0.5f, 0, 0).turnZ(s * open).box(0, -0.3f, -0.5f, 1.8f, 0.6f, 1, 0xFF4A3A).pop();
        }
    }

    // ---------- spider legs ----------

    private static final int CAVE = 1, WIDOW = 2, ENDER = 3, BONE = 4, MACHINE = 5;
    /** For the four legs of a side: the direction of the upper part, how far the lower one is bent against it, and how far the leg reaches back. */
    private static final float[] LEG = {62, 36, 6, -26}, KNEE = {-92, -82, -66, -48}, REACH = {22, 30, 36, 42};
    private static final String[] SPIDER_EYES = {"B.B..B.B", "........", ".AA..AA.", ".AA..AA.", "B......B"}, SKULL = {"........", ".aa..aa.", ".aa..aa.", "...bb...", ".b.bb.b."}, VISOR = {"AAAAAA", "A....A"}, HOURGLASS = {"AAAA", ".AA.", ".AA.", "AAAA"}, HAIR = {"a..a.a", "..a..."};

    static void spider(Brush b, float t, Motion m) {
        int kind = m.style;
        // body, joints and light hair, dark parts, eyes, small eyes, points of the legs
        int[] c = m.palette(new int[]{0x4A3E38, 0x7A6A5E, 0x2A2320, 0xFF2A2A, 0xB01818, 0x1A1614}, new int[]{0x1C5A66, 0x3A8C96, 0x0E343E, 0xFF2A2A, 0xB01818, 0xA8E05A}, new int[]{0x26222C, 0x3E3846, 0x141218, 0xFF3A3A, 0xA82020, 0xF03030}, new int[]{0x1E1828, 0x4A3A64, 0x100C18, 0xE8A0FF, 0xB45CFF, 0xD884FF},
                new int[]{0xE8E0CC, 0xFFFBF0, 0xB0A68C, 0x2E2A34, 0x5A5460, 0x8A8270}, new int[]{0x9AA4B4, 0xD8DEE9, 0x3E4656, m.color, m.color, mix(m.color, 0xFFFFFF, 0.4f)});
        b.skin(kind == MACHINE ? METAL : kind == BONE ? GRAIN : FUR);
        // the head looks back, the rest hangs below it
        b.box(-3, -8.2f, -6.2f, 6, 5.4f, 4.3f, c[0]).box(-2.1f, -9.4f, -5.2f, 4.2f, 1.6f, 3, c[2]).box(-2.7f, -13, -6.6f, 5.4f, 4, 4.4f, kind == WIDOW ? c[2] : shade(c[0], 0.88f));
        face(b, t, kind, c);
        for (int i = 0; i < 8; i++) leg(b, t, m, i, kind, c);
        if (!b.rough) {
            // two claws hold on to the shoulders
            for (int s = -1; s <= 1; s += 2) b.box(s * 3 - 0.5f, -2.4f, 1.9f, 1, 2.7f, 0.6f, c[0]).box(s * 3 - 0.35f, -3.3f, 1.95f, 0.7f, 0.9f, 0.5f, c[5]);
        }
        if (kind == ENDER) Wings.dust(b, t, 0xD884FF, 0x8A3CE0);
        b.skin(GRAIN);
    }

    private static void face(Brush b, float t, int kind, int[] c) {
        if (kind == BONE) behind(b, SKULL, 0, -8, -6.23f, 0.74f, c[3], c[4]);
        else if (kind == MACHINE) {
            // the light runs through the visor
            behind(b, VISOR, 0, -6.4f, -6.23f, 0.8f, shade(c[3], 0.45f));
            b.bright(true).skin(SMOOTH).cube(1.8f * wave(t, 0.4f), -5.1f, -6.25f, 1.4f, 0.8f, 0.2f, c[5]).bright(false).skin(METAL);
        } else behind(b, SPIDER_EYES, 0, -7.4f, -6.23f, 0.7f, c[3], c[4]);
        if (kind == WIDOW) behind(b, HOURGLASS, 0, -12.3f, -6.63f, 0.7f, 0xF03030);
        else if (!b.rough && kind != MACHINE) behind(b, HAIR, 0, -11.8f, -6.63f, 0.75f, c[1]);
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.9f, -8, -6).turnZ(s * 7 * wave(t, 0.7f)).box(-0.45f, -1.4f, -0.8f, 0.9f, 1.5f, 0.9f, c[2]).box(-0.25f, -2, -0.6f, 0.5f, 0.7f, 0.5f, c[5]).pop();
        if (kind == CAVE) {
            // a drop of poison falls down
            float p = fract(t * 0.45f);
            b.bright(true).cube(0.9f, -10.2f - 9 * p * p, -6.4f, 0.55f * Math.min(1, p * 5), 0x9CF04A).bright(false);
        }
    }

    /** One of the eight legs; even numbers are at +x. They feel their way, and in the air they hang down. */
    private static void leg(Brush b, float t, Motion m, int i, int kind, int[] c) {
        int s = i % 2 == 0 ? 1 : -1, k = i / 2;
        float phase = t + k * 0.29f + (s > 0 ? 0 : 0.5f), step = wave(phase, 0.45f), run = m.speed * wave(phase, 2.2f), lift = Math.max(0, wave(phase + 0.35f, 0.45f));
        b.push().move(s * 2.4f, -4.4f - k * 0.9f, -4.2f).size(s, 1, 1).turnY(REACH[k] + 5 * step + 9 * run + 8 * Math.max(0, m.swayZ)).turnZ(LEG[k] + 6 * lift + 8 * run - 12 * m.air);
        b.box(0, -0.75f, -0.75f, 7.6f, 1.5f, 1.5f, c[0]).move(7.4f, 0, 0).turnZ(KNEE[k] - 7 * lift + 16 * m.air);
        boolean light = kind == ENDER || kind == MACHINE;
        if (!b.rough) b.bright(light).cube(0, 0, 0, 1.9f, light ? c[3] : c[1]).bright(false);
        b.box(0, -0.55f, -0.55f, 8.6f, 1.1f, 1.1f, kind == WIDOW || kind == 0 ? c[2] : c[0]);
        b.move(8.5f, 0, 0).turnZ(-90).bright(light);
        b.taper(0, 0, 0, 1, 1, 2.4f, 0, 0, c[5]);
        b.bright(false).pop();
    }
}
