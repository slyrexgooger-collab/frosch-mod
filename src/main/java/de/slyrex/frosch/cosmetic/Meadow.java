package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Cutout.DOT;

/** Trails that grow: flowers and leaves. The plants are crossed pixel pictures like the ones in the world, one pixel is one pixel of a block. */
final class Meadow {
    private Meadow() {
    }

    static void list() {
        Wardrobe.trail("flowers", "Flowers", 2.3f, Meadow::flowers).style("Meadow", 0xED302C, 0xFFE24A).style("Sunflowers", 0xFFC928, 0x6B4422).style("Tulips", 0xF07A2A, 0xF4A8CC)
                .style("Cherry", 0xFFB7D5, 0xFFE3EE).style("Wither roses", 0x2B272C, 0x4E5A2C).style("Nether", 0xB3202C, 0x1FB8A8).style("Mushrooms", 0xD8302E, 0xA8825E)
                .style("Torchflowers", 0xFF9A2E, 0x8A4FB8).style("Theme", 0x4ADE80, 0xFFFFFF);
    }

    /** A plant: its picture, then the colors of stem and leaf and the ones of the bloom. */
    private record Plant(Cutout picture, int... colors) {
    }

    private static final Cutout ROUND = new Cutout("""
            ..ccd..
            .ccccd.
            .cceed.
            .cceed.
            ..ddd..
            ...a...
            ...a.b.
            .b.ab..
            ..ba...
            ...a...
            """), FLUFFY = new Cutout("""
            ..ccc..
            .ccccc.
            .cdddc.
            .cdddc.
            ..eee..
            ...a...
            ...a.b.
            .b.ab..
            ..ba...
            """), STARRY = new Cutout("""
            .c.c.c.
            .ccdcc.
            ..ded..
            .ccdcc.
            ...a...
            ...a...
            ...a.b.
            ...ab..
            ...a...
            """), DAISY = new Cutout("""
            ..ccc..
            .ccccc.
            .ceeec.
            .deeed.
            ..ddd..
            ...a...
            ...a...
            .b.a...
            ..ba...
            ...a...
            """), GLOBE = new Cutout("""
            ..ccd..
            .ccccd.
            .cecdd.
            .ccddd.
            ..ddd..
            ...a...
            ...a...
            ...a...
            .b.a...
            ..ba...
            ...a...
            """), BLUET = new Cutout("""
            .cc....
            .cd.cc.
            .b..cd.
            .bcc.b.
            ..cdb..
            ..bab..
            ...a...
            ...a...
            """), TULIP = new Cutout("""
            .c.d.
            .ccd.
            .ccd.
            .ccd.
            ..d..
            ..a..
            b.a.b
            b.a.b
            .bab.
            ..a..
            """), TORCH = new Cutout("""
            ...C...
            ..CC...
            ..CDC..
            .CDDC..
            .edde..
            ..ee...
            ...a.b.
            .b.ab..
            ..ba...
            ...a...
            """), STALK = new Cutout("""
            ...a...
            ...a...
            ...a.bb
            ...abb.
            bb.a...
            .bba...
            ...a...
            ...a...
            ...a...
            """), SAPLING = new Cutout("""
            ..cccd..
            .cccccd.
            ccdcceec
            dccccedd
            .ddcddd.
            ...a.a..
            ...aa...
            ...a....
            ...a....
            """), ROOTS = new Cutout("""
            c...d...
            .c..d..c
            .c.d..c.
            ..cd..c.
            ..cdcd..
            ...ccd..
            ...cc...
            """), FUNGUS = new Cutout("""
            ..ccc..
            .cEccd.
            ccccEcd
            cEccccd
            .d.a.d.
            ...a...
            ...ab..
            """), GRASS = new Cutout("""
            .....a.
            a....a.
            a.b..a.
            .ab.ba.
            .ab.ba.
            .ab.ba.
            """), PATCH = new Cutout("""
            .aaaaa..
            aabaaaa.
            aaaaabaa
            aaaaaaaa
            .aaaaaa.
            ...aaa..
            """), OAKLEAF = new Cutout("""
            ..ab
            .aab
            aab.
            cb..
            """), PETALS = new Cutout("""
            aa.aa
            aabaa
            ..b..
            aabaa
            aa.aa
            """);

    private static final int STEM = 0x4C8A2C, LEAF = 0x67A83A;
    private static final Plant[][] BLOOMS = {
            {new Plant(ROUND, STEM, LEAF, 0xF23A34, 0xB81D22, 0x2A1714), new Plant(FLUFFY, STEM, LEAF, 0xFFEC55, 0xFFC930, 0xE49B1E), new Plant(STARRY, STEM, LEAF, 0x6C8CF2, 0x455FD0, 0x2F409C),
                    new Plant(DAISY, STEM, LEAF, 0xFFFFFF, 0xD5DCE6, 0xFFD23C), new Plant(GLOBE, STEM, LEAF, 0xC98CF2, 0x9A5ACD, 0xE8C6FF), new Plant(BLUET, STEM, LEAF, 0xF4F8FF, 0xFFD93A)},
            {new Plant(STALK, 0x5A9A34, 0x7DBB48)},
            {new Plant(TULIP, STEM, 0x7BBF55, 0xF24A3C, 0xB92A24), new Plant(TULIP, STEM, 0x7BBF55, 0xFFA03C, 0xE27420), new Plant(TULIP, STEM, 0x7BBF55, 0xFFFFFF, 0xCFD9E4), new Plant(TULIP, STEM, 0x7BBF55, 0xF9B4D6, 0xE285B4)},
            {new Plant(SAPLING, 0x6B3F4A, 0x8A5560, 0xFFC4DD, 0xF08FB8, 0xFFFFFF)},
            {new Plant(ROUND, 0x3F4A28, 0x55622F, 0x3B353C, 0x1D191E, 0x5A505C)},
            {new Plant(ROOTS, 0, 0, 0xD6283A, 0x8E1626), new Plant(FUNGUS, 0x8A3A4E, 0xA85468, 0xC62A32, 0x861820, 0xFFB03A), new Plant(ROOTS, 0, 0, 0x1FC2AE, 0x0F8478), new Plant(FUNGUS, 0x7A3450, 0x9A4A6A, 0x18AE9E, 0x0D776E, 0xFF9A3C)},
            {},
            {new Plant(TORCH, 0x3E7A5A, 0x58A078, 0xFFD23C, 0xFF7A2A, 0x8A4FB8)},
    };
    private static final int[] WARPED = {0x15807A, 0x1FA79C};
    /** The ground the plants stand on, with a lighter pixel in it, and the small ones between them; for each style. */
    private static final int[][] SOIL = {{0x66A53E, 0x7DBB4E}, {0x66A53E, 0x7DBB4E}, {0x66A53E, 0x7DBB4E}, {0xF4A6C8, 0xFFD3E4}, {0x4A3A30, 0x5E4B3E}, {0x8E1F2A, 0xB83038}, {0x716469, 0x8D7F86}, {0x66A53E, 0x7DBB4E}, {0x66A53E, 0x7DBB4E}},
            TUFTS = {{0x62A53C, 0x4B862F}, {0x62A53C, 0x4B862F}, {0x62A53C, 0x4B862F}, {0x62A53C, 0x4B862F}, {0x6A5238, 0x4E3B28}, {0x1FC2AE, 0x0F8478}, {0x8D7F86, 0x716469}, {0x4F9A6A, 0x3A7A52}, {0x62A53C, 0x4B862F}};

    static void flowers(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 13);
        Plant[] blooms = m.style < BLOOMS.length ? BLOOMS[m.style] : theme(m.color);
        // the last ones are for the theme color and for styles that only a newer version knows
        int known = Math.min(m.style, SOIL.length - 1);
        int[] soil = SOIL[known], tuft = TUFTS[known];
        w.every(0.4f, true, (n, p) -> {
            // grass and earth go first, the flowers wither
            boolean small = n % 2 != 0;
            float k = w.stay(p), wither = part(p, 0.55f, 0.8f), earth = b.rough ? 0 : Math.min(1, k) * (1 - smooth(part(p, 0.4f, 0.6f)));
            if (k < 0.03f || small && earth < 0.03f) return;
            b.move(Way.side(n >> 1) * (small ? 2.5f : 6) + 3 * (rnd(n) - 0.5f), 0, 3 * (rnd(n + 50) - 0.5f));
            float sun = w.toPlayer();
            if (earth > 0) around(b, known, n, p * life, small);
            b.push().turnY(n * 67 % 360);
            if (small) {
                b.turnZ(5 * wave(t + n * 0.3f, 0.45f)).size(Math.min(k, earth * 1.1f));
                if (m.style == 3) petals(b, wither);
                else if (m.style == 5) ROOTS.cross(b, 0.7f, dry(blooms[(n & 2) == 0 ? 0 : 2].colors, wither));
                else GRASS.cross(b, 0.9f, dry(tuft, wither));
                b.pop();
                return;
            }
            if (earth > 0.03f) {
                b.push().move(0, 0.3f + n % 8 * 0.03f, 0);
                PATCH.lie(b, earth, m.style == 5 && (n & 4) != 0 ? WARPED : soil);
                b.pop();
            }
            b.turnZ(4 * wave(t + n * 0.3f, 0.45f) + 14 * wither).size(k);
            if (m.style == 6) mushroom(b, n % 4 == 0);
            else {
                Plant q = blooms[Math.floorMod(n >> 1, blooms.length)];
                q.picture.cross(b, 1, dry(q.colors, wither));
            }
            b.pop();
            if (m.style == 1) sunflower(b.push().size(k), sun, wither).pop();
        });
        // something small flies over them
        if (!b.rough) w.behind(1.6f, true, (n, p) -> {
            float k = w.stay(p);
            b.move(7 * noise(t * 0.8f, 5) - 3.5f, 9 + 6 * noise(t * 1.1f, 9), 14 * noise(t * 0.6f, 7) - 7).turnY(50 * wave(t, 0.23f)).size(k);
            if (m.style == 0 || m.style == 8) butterfly(b, t, m.style == 0 ? 0xFF9A3C : mix(m.color, 0xFFFFFF, 0.3f));
            else if (m.style == 1) bee(b, t);
        });
    }

    /** Tulips, daisies and balls in the color of the player. */
    private static Plant[] theme(int color) {
        int dark = shade(color, 0.72f), light = mix(color, 0xFFFFFF, 0.55f);
        return new Plant[]{new Plant(TULIP, STEM, LEAF, color, dark), new Plant(DAISY, STEM, LEAF, light, color, 0xFFD93A), new Plant(GLOBE, STEM, LEAF, color, dark, light)};
    }

    /** What withers gets brown. */
    private static int[] dry(int[] colors, float k) {
        if (k <= 0) return colors;
        int[] out = new int[colors.length];
        for (int i = 0; i < out.length; i++) out[i] = dry(colors[i], k);
        return out;
    }

    private static int dry(int color, float k) {
        return mix(color, 0x7A6238, k * 0.8f);
    }

    /** What is in the air around a plant: leaves when it comes out, then smoke, spores, petals or fireflies. s: how old it is in seconds. */
    private static void around(Brush b, int style, int n, float s, boolean small) {
        b.skin(SMOOTH);
        if (!small && s < 0.4f) for (int i = 0; i < 2; i++) {
            float a = rnd(n * 3 + i) * 360, q = s / 0.4f;
            b.cube(sin(a) * 6 * q, 1 + 7 * hill(q) * rnd(n + i, 0.6f, 1), cos(a) * 6 * q, 0.9f * (1 - q * 0.6f), SOIL[style][1]);
        }
        float q = fract(s * 0.8f + rnd(n + 7));
        int color = style == 4 ? 0x2A262C : style == 5 ? (n & 2) == 0 ? 0xE0434E : 0x35D6C2 : style == 6 ? 0xD9CDB4 : 0;
        if (color != 0 && s > 0.2f && !small) b.cube(3 * (rnd(n + 11) - 0.5f) + 2 * sin(q * 300), 4 + 9 * q, 3 * (rnd(n + 13) - 0.5f), (style == 4 ? 1.5f : 0.7f) * hill(q), color);
        if (style == 3 && !small) {
            b.push().move(5 * sin(q * 400 + n), 11 * (1 - q), 4 * cos(q * 300)).turnY(q * 300).turnX(60 * sin(q * 500));
            b.pic(PETAL, 1.8f * Math.min(1, 4 * hill(q)), 1.8f, 0xFFC4DD).pop();
        }
        if (style == 7) b.bright(true).cube(9 * (rnd(n + 3) - 0.5f) + 3 * sin(q * 260), 5 + 6 * rnd(n + 5) + 2 * sin(q * 360), 4 * cos(q * 260), 0.8f * hill(q), 0xFFE98A).bright(false);
        b.skin(GRAIN);
    }

    /** The head of a sunflower looks up to the player, as if they were the sun. It looks the same from behind, because that is what you see of your own trail. */
    private static Brush sunflower(Brush b, float turn, float wither) {
        int petal = dry(0xFFD838, wither), dark = dry(0xF2A51C, wither);
        b.move(0, 9, 0).turnY(turn).turnX(-30 + 70 * wither);
        b.pic(DOT, 9, 3, dark).pic(DOT, 3, 9, dark).pic(DOT, 7, 7, dark);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(0, 0, s * 0.14f).pic(DOT, 7, 3, petal).pic(DOT, 3, 7, petal).pic(DOT, 5, 5, petal);
            b.move(0, 0, s * 0.42f).pic(DOT, 1, 1, dry(0x9A6230, wither)).pop();
        }
        return b.cube(0, 0, 0, 3, 3, 1, dry(0x6B3F1E, wither));
    }

    /** Two pink petals of four leaves each, close to the ground. */
    private static void petals(Brush b, float wither) {
        int[] c = {dry(0xFFB9D8, wither), dry(0xF3E27A, wither)};
        for (int i = 0; i < 2; i++) {
            b.push().move(i * 5 - 2.5f, 1.4f + i * 1.3f, i * 3 - 1.5f);
            b.pic(DOT, -0.4f, -1.4f - i * 1.3f, 0.8f, 1.4f + i * 1.3f, 0, dry(LEAF, wither));
            PETALS.lie(b, 0.9f, c);
            b.pop();
        }
    }

    private static void mushroom(Brush b, boolean red) {
        b.on(0, 0, 0, 2, 3, 2, 0xE6DCC6);
        if (!red) {
            b.on(0, 2.6f, 0, 7, 1.6f, 7, 0x9C7454).on(0, 4.2f, 0, 5, 0.8f, 5, 0xB48A66);
            return;
        }
        b.on(0, 2.4f, 0, 6, 3, 6, 0xD42A2A).on(0, 5.4f, 0, 4, 0.8f, 4, 0xE2403A);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pic(DOT, i % 2 - 1.8f, 3 + i % 2, 1.6f, 1.6f, 3.03f, 0xF6EFE6).pop();
        b.push().move(0, 6.24f, 0).turnX(-90).pic(DOT, 1.5f, 1.5f, 0xF6EFE6).pop();
    }

    /** Wings of pixels that beat. */
    private static void butterfly(Brush b, float t, int color) {
        b.cube(0, 0, 0, 0.5f, 0.5f, 2.6f, 0x2A2420);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnZ(s * 62 * Math.abs(wave(t, 2.6f))).turnX(-90);
            b.pic(DOT, s > 0 ? 0.2f : -2.4f, -1.5f, 2.2f, 2, 0, color).pic(DOT, s > 0 ? 0.2f : -1.8f, 0.4f, 1.6f, 1.4f, 0, mix(color, 0xFFFFFF, 0.4f)).pop();
        }
    }

    private static void bee(Brush b, float t) {
        b.cube(0, 0, 0, 2.6f, 2.2f, 3.6f, 0xF2BE3A);
        for (int i = 0; i < 2; i++) b.cube(0, 0, -1 + i * 1.5f, 2.7f, 2.3f, 0.7f, 0x3E2A20);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.8f, 0.2f, 1.83f).pic(DOT, 0.8f, 0.8f, 0x201A1E).pop();
            b.push().move(s * 0.5f, 1.2f, 0).turnZ(s * (20 + 25 * wave(t, 9))).turnX(-90).pic(DOT, s > 0 ? 0 : -2.4f, -0.6f, 2.4f, 1.8f, 0, 0xB0E8F4FF).pop();
        }
    }

    private static final int[][] FOLIAGE = {{0x5FA03A, 0x4A8A2C, 0x79B84C, 0x6B4A2C}, {0xFFC0DA, 0xF59AC2, 0xFFE0EC, 0xE07AA8}, {0xE2571E, 0xF2A02A, 0xB8361C, 0x7A4A22}, {0x6E9A34, 0x86B446, 0xE06AC0, 0x5A4030}, {0xC9CEC6, 0xA9B0A6, 0xE6EAE2, 0x6E6A66}};

    /** The wind of the runner whirls up leaves; they circle, sail down again and lie there for a moment. */
    static void leaves(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 10);
        int[] c = m.style < FOLIAGE.length ? FOLIAGE[m.style] : new int[]{m.color, shade(m.color, 0.75f), mix(m.color, 0xFFFFFF, 0.45f), shade(m.color, 0.5f)};
        w.every(0.16f, true, (n, p) -> {
            float s = p * life, up = out(part(s, 0, 0.7f)) * (1 - smooth(part(s, 0.75f, 1.7f))), k = Math.min(1, s * 10) * (1 - part(p, 0.88f, 1));
            if (k < 0.03f) return;
            float a = n * 137.5f % 360 + 420 * out(s * 0.6f), r = 1.5f + rnd(n, 2, 6.5f) * out(s * 1.4f), high = up * rnd(n + 4, 4, 15);
            // in the air they tumble, on the ground they lie flat
            float air = Math.min(1, high * 0.4f);
            b.push().move(sin(a) * r, 0.35f + n % 5 * 0.04f + high, cos(a) * r).turnY(a + n * 60).turnX(-90 + air * (90 + 70 * wave(t + n * 0.37f, 0.9f))).turnZ(air * 30 * wave(t + n * 0.2f, 1.3f)).size(k);
            if (m.style == 1 && n % 3 != 0) b.pic(PETAL, 3, 3, c[n % 3]);
            else OAKLEAF.stand(b, 1, c[n % 3], c[(n + 1) % 3], c[3]);
            b.pop();
        });
        // eyes shine between the pale leaves
        if (m.style == 4) w.every(2.6f, true, (n, p) -> {
            if (fract(t * 0.6f + rnd(n)) > 0.9f || p > 0.8f || p < 0.1f) return;
            b.bright(true).move(5, 3, 0).turnY(180);
            for (int s = -1; s <= 1; s += 2) b.push().move(s * 1.1f, 0, 0).pic(DOT, 1, 1, 0xFF8A1E).pop();
            b.bright(false);
        });
    }
}
