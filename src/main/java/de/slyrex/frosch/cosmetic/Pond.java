package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Cutout.DOT;

/** Trails from the water: little frogs and lily pads. */
final class Pond {
    private Pond() {
    }

    static void list() {
        Wardrobe.trail("frogs", "Little frogs", 1.7f, Pond::frogs).style("Green", 0x4ADE80, 0x1FA55A).style("Temperate", 0xD07C42, 0xF0CDA0).style("Warm", 0xD5D9CC, 0x9CA392).style("Cold", 0x55803A, 0x3C5A2C)
                .style("Mixed", 0xD07C42, 0x55803A).style("Gold", 0xFFC93A, 0xFFF0A0).style("Tadpoles", 0x6B4C34, 0x4AA8E8).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("lilies", "Lily pads", 1.9f, Pond::lilies).style("Pond", 0x37A548, 0xFF9CC8).style("White lotus", 0x2C7F5A, 0xFFFFFF).style("Autumn", 0xD9822E, 0xB8402A).style("Frozen", 0x9ADAF2, 0xFFFFFF)
                .style("Moonlight", 0x24507E, 0x7DF3FF).style("Golden", 0xFFC93A, 0x3BE07A).style("Dripleaf", 0x7CB342, 0xC8D84A).style("Theme", 0x4ADE80, 0xFFFFFF);
    }

    /** Main color, dark, belly, iris. The vanilla three are the ones of temperate, warm and cold places. */
    static final int[] GREEN = {0x4ADE80, 0x1FA55A, 0xDCFFE6, 0xFBFFF4}, TEMPERATE = {0xD07C42, 0xA3572B, 0xF0CDA0, 0xF6D65A}, WARM = {0xD5D9CC, 0xA7AD9C, 0xF4F2E8, 0xE8B04A}, COLD = {0x55803A, 0x3C5A2C, 0xA9BF78, 0xE0C84A},
            GOLD = {0xFFC93A, 0xE0941E, 0xFFF0A0, 0xFFFFFF};

    /** A frog that sits on 0, 0, 0 and looks to +z, about 9 wide. croak: how far its throat is blown up, 0 to 1. */
    static void frog(Brush b, float t, int seed, float croak, int[] c) {
        float breath = 0.15f * wave(t + rnd(seed), 0.8f);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.9f, 0, -2, 2.4f, 2.6f, 4.4f, c[1]);
            b.on(s * 2.4f, 4.6f + breath, 1.8f, 2.6f, 2.2f, 2.6f, c[0]);
        }
        b.on(0, 0.7f, -0.4f, 7, 3 + breath, 8, c[0]);
        b.on(0, 3.6f + breath, -0.2f, 7.4f, 1.4f, 8, mix(c[0], c[2], 0.25f));
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.2f, 0, 2.9f, 1.6f, 2, 1.8f, c[1]);
            b.push().move(s * 3.4f, 0.12f, 4.6f).turnX(-90).pic(DOT, 2.6f, 2.6f, c[0]).pop();
            // eyes in front and at the side
            boolean blink = fract(t * 0.3f + rnd(seed)) > 0.95f;
            b.push().move(s * 2.4f, 5.7f + breath, 3.12f);
            if (!blink) b.pic(DOT, 1.9f, 1.5f, c[3]).pic(DOT, -0.5f, -0.75f, 1, 1.4f, 0.03f, 0x14201A);
            b.pop();
            b.push().move(s * 3.72f, 5.7f + breath, 1.8f).turnY(90);
            if (!blink) b.pic(DOT, 1.4f, 1.4f, 0x14201A);
            b.pop();
        }
        b.push().move(0, 2.2f, 3.63f).pic(DOT, 6, 2.6f, c[2]).pic(DOT, -3.6f, 1.2f, 7.2f, 0.5f, 0.2f, shade(c[1], 0.6f)).pop();
        if (croak > 0.05f) b.cube(0, 1.9f, 3.6f, 5 * croak, 2.6f * croak, 3 * croak, c[2]);
    }

    /** A tadpole that wriggles forward to +z. */
    private static void tadpole(Brush b, float t, int n) {
        float wag = 32 * wave(t + rnd(n), 3.2f);
        b.on(0, 0.2f, 0, 2.6f, 2, 3, 0x6B4C34);
        b.push().move(0, 1.2f, -1.5f).turnY(wag).turnY(90).pic(DOT, 0, -0.8f, 2.2f, 1.6f, 0, 0x85634A);
        b.move(2.2f, 0, 0).turnY(wag).pic(DOT, 0, -0.5f, 2, 1, 0, 0xA08060).pop();
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.8f, 1.5f, 1.53f).pic(DOT, 0.7f, 0.7f, 0x120C08).pop();
    }

    private static final Cutout RING = new Cutout("""
            ..aaa..
            .a...a.
            a.....a
            a.....a
            a.....a
            .a...a.
            ..aaa..
            """), WAVE = new Cutout("""
            ....aaaaa....
            ..aa.....aa..
            .a.........a.
            .a.........a.
            a...........a
            a...........a
            a...........a
            a...........a
            a...........a
            .a.........a.
            .a.........a.
            ..aa.....aa..
            ....aaaaa....
            """), PUDDLE = new Cutout("""
            ..aaaa...
            aaaaaaaa.
            aaaabbaaa
            .aaaaaaaa
            ..aaaaa..
            """), PAD = new Cutout("""
            ....a...a....
            ..aaa...aaa..
            .aaaa...aaaa.
            .aaaaa.aaaaa.
            aaaaaa.aaaaaa
            aaaaaa.aaaaaa
            aaaaaaaaaaaaa
            aaaaaaaaaaaaa
            aaaaaaaaaaaaa
            .aaaaaaaaaaa.
            .aaaaaaaaaaa.
            ..aaaaaaaaa..
            ....aaaaa....
            """), TOP = new Cutout("""
            ...a...a...
            .aaa...aaa.
            .aaaa.aaaa.
            aaaaa.aaaaa
            aaaaa.aaaaa
            bbbbbbbbbbb
            aaaaabaaaaa
            aaaaabaaaaa
            .aaaabaaaa.
            .aaaabaaaa.
            ...aabaa...
            """), DRIP = new Cutout("""
            .aaa..aaa.
            aabbaabbaa
            abbbbbbbba
            abbbbbbbba
            abbbbbbbba
            aabbbbbbaa
            .aabbbbaa.
            ..aaaaaa..
            """), LOTUS = new Cutout("""
            ....a....
            .a.aba.a.
            .baabaab.
            abbacabba
            .aabcbaa.
            ..bbbbb..
            """);

    /** A circle of pixels that runs outwards over the water and vanishes while p goes from 0 to 1. */
    private static void ripple(Brush b, Cutout ring, float x, float p, float from, float to, int color) {
        if (p >= 1) return;
        float old = b.fade(1 - p);
        b.push().move(x, 0.35f, 0);
        ring.lie(b, lerp(from, to, out(p)) / ring.w, color);
        b.pop();
        b.unfade(old);
    }

    /** A ring on the water, 13 wide at the end. */
    static void ring(Brush b, float x, float p, int color) {
        ripple(b, RING, x, p, 4, 13, color);
    }

    /** A ring and a few drops that fly up. */
    private static void splash(Brush b, float x, float s) {
        ring(b, x, s / 0.45f, 0xC8F0FF);
        if (b.rough || s > 0.35f) return;
        float q = s / 0.35f;
        for (int i = 0; i < 3; i++) b.cube(x + sin(i * 120 + 40) * (2 + 4 * q), 0.5f + 7 * hill(q), cos(i * 120 + 40) * (2 + 4 * q), 1 - 0.5f * q, 0xA8E4FF);
    }

    static void frogs(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        if (m.style == 6) {
            tadpoles(w, t);
            return;
        }
        int[][] kinds = {GREEN, TEMPERATE, WARM, COLD, null, GOLD, null, {m.color, shade(m.color, 0.7f), mix(m.color, 0xFFFFFF, 0.75f), 0xFFFFFF}};
        w.every(0.95f, true, (n, p) -> {
            // out of the water, two jumps to the side, and into the water again
            float s = p * life, side = Way.side(n), one = part(s, 0.62f, 0.94f), two = part(s, 1.16f, 1.5f), jump = hill(one) + hill(two);
            if (s < 0.45f) splash(b, side * 3, s);
            if (s > 1.4f && !b.rough) splash(b, side * 17, s - 1.4f);
            float size = 0.6f * back(s * 5) * (1 - part(s, 1.44f, 1.52f));
            if (size < 0.02f) return;
            float squash = 0.14f * jump - 0.2f * (hill(part(s, 0.5f, 0.64f)) + hill(part(s, 0.92f, 1.04f)) + hill(part(s, 1.06f, 1.18f)));
            b.move(side * (3 + 6 * one + 8 * two), 0.2f + 6 * hill(part(s, 0, 0.26f)) + 6 * hill(one) + 8 * hill(two), 0);
            b.turnY(side * rnd(n + 9, 70, 130) * smooth(part(s, 0.24f, 0.44f))).turnX(-30 * jump + 60 * two * hill(two));
            b.size(size * (1 - squash), size * (1 + squash), size * (1 - squash));
            frog(b, t, n % 97, hill(part(s, 0.3f, 0.56f)), m.style < kinds.length && kinds[m.style] != null ? kinds[m.style] : kinds[1 + n % 3]);
        });
    }

    private static void tadpoles(Way w, float t) {
        Brush b = w.b;
        w.every(0.6f, true, (n, p) -> {
            float k = w.stay(p), s = p * w.life, side = Way.side(n);
            if (k < 0.03f) return;
            b.move(side * 4, 0, 0);
            ripple(b, RING, 0, s / 0.5f, 5, 13, 0xC8F0FF);
            b.push().move(0, 0.3f + n % 4 * 0.05f, 0).turnY(n * 90 + 20);
            PUDDLE.lie(b, 1.15f * Math.min(1, k), 0xB03F92E8, 0xE0C8ECFF);
            b.pop();
            // they swim in circles and look for the way
            b.turnY(side * (s * 150 + n * 50)).move(-2.6f, 0.3f, 0).size(0.75f * k);
            tadpole(b, t, n % 97);
        });
    }

    /** Rim, leaf and vein of a pad, then the lotus: petal, darker petal and middle. */
    private static final int[][] PADS = {{0x2A8038, 0x3DAA4C, 0x5CC765, 0xFFB3D4, 0xF284B4, 0xFFE06A}, {0x1F6B4E, 0x2F9068, 0x58B88C, 0xFFFFFF, 0xD3DDEC, 0xFFD84A}, {0x9A4A1C, 0xD9822E, 0xF2B04A, 0xE8583A, 0xB0341E, 0xFFD84A},
            {0x6FB4DC, 0xA8DDF4, 0xE4F7FF, 0xFFFFFF, 0xB4DCF6, 0x7FC4F0}, {0x18345A, 0x24507E, 0x3A78AE, 0x9CF4FF, 0x4AC8F0, 0xFFFFFF}, {0xB87A14, 0xF2B72E, 0xFFE07A, 0x5CF0A0, 0x1FB866, 0xFFFFFF}, {0x8FBF3C, 0x5E9A34}};

    static void lilies(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 12);
        int[] c = m.style < PADS.length ? PADS[m.style] : new int[]{shade(m.color, 0.6f), shade(m.color, 0.85f), mix(m.color, 0xFFFFFF, 0.3f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.6f), 0xFFE06A};
        w.every(0.95f, true, (n, p) -> {
            float k = w.stay(p), s = p * life;
            if (k < 0.03f) return;
            b.move(Way.side(n) * 4.5f, 0, 0);
            if (m.style == 6) {
                dripleaf(b, n, s, k, c);
                return;
            }
            ripple(b, WAVE, 0, s / 0.8f, 10, 22, 0xB8E8FF);
            // they float, and everything on them goes along
            b.move(0, 0.6f + 0.25f * wave(t + n * 0.3f, 0.7f), 0).turnX(3 * wave(t + n * 0.4f, 0.5f)).turnY(n * 77).size(k);
            PAD.lie(b, 0.95f, c[0]);
            b.push().move(0, 0.06f, 0);
            TOP.lie(b, 0.95f, c[1], c[2]);
            b.pop();
            if (n % 3 == 0) {
                b.bright(m.style == 4).move(0, 0.1f, -1);
                LOTUS.cross(b, 0.8f, c[3], c[4], c[5]);
                b.bright(false);
            } else if (n % 6 == 1 && (m.style == 0 || m.style == 7)) {
                b.move(0, 0.1f, -1).turnY(150).size(0.55f);
                frog(b, t, n % 97, hill(part(s, 0.4f, 0.8f)), m.style == 0 ? GREEN : new int[]{m.color, shade(m.color, 0.7f), 0xFFFFFF, 0xFFFFFF});
            } else if (m.style == 4 && !b.rough) b.bright(true).cube(5 * sin(s * 120 + n * 60), 5 + 3 * sin(s * 200), 5 * cos(s * 120 + n * 60), 0.8f, 0xC8FFF0).bright(false);
        });
    }

    /** A big dripleaf: it gives way under the feet and comes up again. */
    private static void dripleaf(Brush b, int n, float s, float k, int[] c) {
        float bend = 38 * hill(part(s, 0.12f, 0.75f)) + 5 * wave(s, 1.4f) * (1 - part(s, 0.8f, 1.6f));
        b.turnY(n * 90 + 25).size(k);
        for (int i = 0; i < 2; i++) b.push().turnY(45 + i * 90).pic(DOT, -0.6f, 0, 1.2f, 6, 0, 0x5A8A2E).pop();
        b.move(0, 6, -3.5f).turnX(bend).move(0, 0, 3.5f);
        DRIP.lie(b, 1.1f, c[0], c[1]);
    }
}
