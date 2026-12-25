package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Cutout.DOT;

/** The trails of version 4: footprints, blocks and machines that follow the player. */
final class Tracks {
    private Tracks() {
    }

    static void list() {
        Wardrobe.trail("footprints", "Footprints", 2.6f, Tracks::footprints).style("Shoes", 0x3A2C22, 0xD8CDBE).style("Frog", 0x2FA866, 0x9BE4FF).style("Cat paw", 0x4A3038, 0xFF9DB4).style("Bird", 0x4A3A2A, 0xF2B04A)
                .style("Creeper", 0x4FBF45, 0x12200E).style("Snow boots", 0xFFFFFF, 0x9FB8D0).style("Glowing", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("sculk", "Sculk", 1.8f, Tracks::sculk).style("Sculk", 0x0C2A33, 0x39D6E0).style("Crimson", 0x3A0C12, 0xFF7A2A).style("Amethyst", 0x2A1A44, 0xC79CFF).style("Moss", 0x64843A, 0xE07AC8).style("Theme", 0x0C2A33, 0x4ADE80).fresh();
        Wardrobe.trail("portal", "Portal", 1.5f, Tracks::portal).style("Nether", 0x7A2BE0, 0xD9A0FF).style("Ender", 0x0E4A40, 0x7CF0C8).style("Soul", 0x1468B0, 0x86F7F2).style("Obsidian", 0x1A1026, 0xA04CFF).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("slime", "Slime", 1.9f, Tracks::slime).style("Slime", 0x7CCB62, 0x3E8A34).style("Magma", 0x3A1A14, 0xFF8A1E).style("Sulfur", 0xF2DC3A, 0xB89A12).style("Honey", 0xF2A51C, 0xFFD87A).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("bubbles", "Bubbles", 1.7f, Tracks::bubbles).style("Tropical fish", 0x6FC8FF, 0xFFC93A).style("Clownfish", 0xFF7A1E, 0xFFFFFF).style("Salmon", 0xB8443A, 0x5A6A4A).style("Soap", 0xFFB3E6, 0xA8F0FF).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("leaves", "Leaves", 2, Meadow::leaves).style("Oak", 0x5FA03A, 0x79B84C).style("Cherry", 0xFFC0DA, 0xF59AC2).style("Autumn", 0xE2571E, 0xF2A02A).style("Azalea", 0x6E9A34, 0xE06AC0).style("Pale oak", 0xC9CEC6, 0xFF8A1E)
                .style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("redstone", "Redstone", 1.9f, Tracks::redstone).style("Redstone", 0xFF2A10, 0x5A0A04).style("Lamps", 0xFFC87A, 0x6B3A1E).style("Soul", 0x3AD8F0, 0x0A3A4A).style("Rainbow", 0xFF4256, 0x3FA9FF).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("rails", "Minecart", 1.9f, Tracks::rails).style("Chest", 0xA8742E, 0xB8B8BE).style("TNT", 0xD8301E, 0xFFFFFF).style("Frog", 0x4ADE80, 0xB8B8BE).style("Furnace", 0x77777C, 0xFF8A1E).style("Diamonds", 0x6BF0F5, 0xFFC93A).fresh();
        Wardrobe.trail("blocks", "Block path", 1.6f, Tracks::blocks).style("Grass", 0x6CAE44, 0x8A5E3A).style("Diamond ore", 0x7E7E84, 0x6BF0F5).style("Cherry", 0xFFC0DA, 0x4A2A34).style("Nether", 0x7A2E2E, 0xF2C45A).style("Candy", 0xFF5FA2, 0x7CE0FF)
                .style("Froglights", 0xF6E7B0, 0xB8F0C0).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.trail("ghost", "Afterimage", 0.75f, Tracks::ghost).style("Theme", 0x4ADE80).style("White", 0xE8F2FF).style("Shadow", 0x14121C).style("Ender", 0xB04CFF).style("Rainbow", 0xFF4256, 0x3FA9FF).style("Glitch", 0xFF2048, 0x20F0FF).fresh();
    }

    // ---------- footprints ----------

    private static final Cutout SHOE = new Cutout("""
            .aaa.
            aaaaa
            aaaaa
            aaaaa
            .aaa.
            .....
            .aaa.
            .aaa.
            """), FROG_FOOT = new Cutout("""
            a..a..a
            aa.a.aa
            .aaaaa.
            .aaaaa.
            ..aaa..
            ...a...
            """), PAW = new Cutout("""
            ..a.a..
            a.a.a.a
            a.....a
            ..bbb..
            .bbbbb.
            .bbbbb.
            ..b.b..
            """), CLAW = new Cutout("""
            ...a...
            a..a..a
            .a.a.a.
            ..aaa..
            ...a...
            ...a...
            """), FACE = new Cutout("""
            aaaaaaaa
            aaaaaaaa
            abbaabba
            abbaabba
            aaabbaaa
            aabbbbaa
            aabbbbaa
            aabaabaa
            """), SNOW = new Cutout("""
            .aaaaa..
            aaaaaaa.
            aaaaaaaa
            aaaaaaaa
            aaaaaaaa
            .aaaaaa.
            ..aaaa..
            """);
    private static final Cutout[] SOLES = {SHOE, FROG_FOOT, PAW, CLAW, FACE, SHOE, SHOE};
    /** The print, its second color, and the light edge behind it. */
    private static final int[][] INK = {{0xD02A1E16, 0, 0x90F2E8DA}, {0xF02B9A5C, 0, 0x90D8FFF0}, {0xE0402A34, 0xF0F08CA8, 0x80FFFFFF}, {0xE03E2E20, 0, 0x80FFF0D8}, {0xFF52C247, 0xFF0C160A, 0xA0285A22}, {0xFF9DB6D0, 0, 0xFFFFFFFF}};

    static void footprints(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 13);
        boolean glows = m.style == 6, snow = m.style == 5;
        // others may have a newer version that knows more styles
        int known = m.style < SOLES.length ? m.style : 0;
        int[] c = glows ? new int[]{m.color, 0, mix(m.color, 0xFFFFFF, 0.6f)} : INK[known];
        Cutout sole = SOLES[known];
        w.every(0.6f, true, (n, p) -> {
            float side = Way.side(n), s = p * life, k = Math.min(1, s * 14), old = b.fade(1 - smooth(part(p, 0.6f, 1)));
            b.push().move(side * (sole == FACE ? 4.4f : 3), 0.3f, 0).turnY(side * 9).size(1.35f - 0.35f * k);
            if (snow) {
                SNOW.lie(b, 1.15f, 0xFFFFFF);
                b.move(0, 0.08f, 0);
            } else {
                // a light edge makes it look pressed in
                b.push().move(0, 0, sole == FACE ? 0 : -0.7f);
                sole.lie(b, sole == FACE ? 0.95f : 0.85f, c[2], c[2]);
                b.pop().move(0, 0.06f, 0);
            }
            b.bright(glows);
            sole.lie(b, 0.85f, c[0], c[1]);
            b.bright(false).pop();
            b.unfade(old);
            // a little dust, water or snow flies up
            if (s < 0.4f && !b.rough) for (int i = 0; i < 3; i++) {
                float q = s / 0.4f, a = 180 + 50 * (i - 1) + 20 * rnd(n + i);
                b.bright(glows).cube(side * 3 + sin(a) * 7 * q, 0.6f + 5 * hill(q) * rnd(n * 3 + i, 0.5f, 1), cos(a) * 7 * q, 1.2f * (1 - q), snow ? 0xFFFFFF : glows ? m.color : m.style == 1 ? 0xA8E4FF : m.style == 4 ? 0x5A5A5A : 0xA89878).bright(false);
            }
        });
    }

    // ---------- sculk ----------

    /** Ground, spots, and what glows. */
    private static final int[][] SPREAD = {{0x0A222B, 0x134A54, 0x39D6E0}, {0x34090F, 0x641820, 0xFF8A2A}, {0x22143A, 0x4A2E78, 0xD0A8FF}, {0x5C7A32, 0x7A9C44, 0xF08CD4}};

    static void sculk(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        boolean moss = m.style == 3;
        int[] c = m.style < SPREAD.length ? SPREAD[m.style] : new int[]{0x0A222B, mix(0x0A222B, m.color, 0.3f), m.color};
        w.tiles(0.25f, true, (n, p) -> {
            float k = out(p * life * 2.6f) * (1 - smooth(part(p, 0.6f, 1))), l = Way.edge(n, 0, 3, 9, k), r = Way.edge(n, 1, 3, 9, k);
            if (l + r < 1) return;
            w.tile(-l, r, 0, 1, 0.5f, c[0]);
            float x = Math.round(rnd(n * 3, -7, 5));
            if (x >= -l && x + 2 <= r) w.tile(x, x + 2, 0, 1, 0.53f, c[1]);
            if (b.rough) return;
            // the dots answer to a signal that runs after the player
            float light = moss ? 1 : 0.25f + 0.75f * hill(part(fract(t * 1.1f - n * 0.02f), 0, 0.5f));
            b.bright(!moss);
            for (int i = 0; i < 2; i++) {
                float at = Math.round(rnd(n * 5 + i, -8, 7)), z = rnd(n * 7 + i) < 0.5f ? 0 : 0.5f;
                if (at >= -l && at + 1 <= r && rnd(n * 11 + i) > 0.3f) w.tile(at, at + 1, z, z + 0.25f, 0.57f, moss ? i == 0 ? c[2] : 0xFFE0F4 : mix(c[1], c[2], light));
            }
            b.bright(false);
        });
        w.every(1.5f, true, (n, p) -> {
            float k = w.stay(p), light = hill(part(fract(t * 1.1f - n * 0.12f), 0, 0.5f));
            if (k < 0.03f) return;
            b.move(Way.side(n) * 5, 0.4f, 0).turnY(n * 40).size(k);
            if (m.style == 2) {
                for (int i = 0; i < 3; i++) Props.crystal(b, 1.6f * (i - 1), 0, i % 2, 1.5f, 5 - 1.6f * (i % 2), 14, i * 130, 0xB184F0, 0xF2E2FF);
                return;
            }
            if (moss) {
                // a flowering azalea
                b.on(0, 0, 0, 1.2f, 2, 1.2f, 0x6B4A34).on(0, 2, 0, 6, 3.6f, 6, 0x6E9A34);
                for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, 0, 3.03f).pic(DOT, -2, 3.4f, 1.4f, 1.4f, 0, c[2]).pic(DOT, 1, 2.6f, 1, 1, 0, 0xFFE0F4).pop();
                b.push().move(0, 5.63f, 0).turnX(-90).pic(DOT, -2, 0, 1.6f, 1.6f, 0, c[2]).pop();
                return;
            }
            // a sensor with feelers
            b.on(0, 0, 0, 6, 2.4f, 6, 0x0F323C).on(0, 2.4f, 0, 5, 0.3f, 5, mix(c[1], c[2], 0.3f * light));
            b.bright(light > 0.1f);
            for (int i = 0; i < 4; i++) b.push().turnY(45 + i * 90).move(0, 2.4f, 2.6f).turnX(18 + 16 * light * wave(t + i * 0.2f, 5)).pic(DOT, -0.8f, 0, 1.6f, 4, 0, mix(c[1], c[2], 0.35f + 0.65f * light)).pop();
            b.bright(false);
        });
        // souls rise
        b.bright(true);
        if (!moss) w.every(0.7f, true, (n, p) -> b.cube(12 * (rnd(n) - 0.5f) + 2 * sin(p * 500), 1 + 12 * p, 0, 1.5f * hill(p), mix(c[2], 0xFFFFFF, 0.4f)));
        b.bright(false);
    }

    // ---------- portal ----------

    /** Dark, middle, light. */
    private static final int[][] SPIN = {{0x3C0C8C, 0x8A35F0, 0xE0B0FF}, {0x06231F, 0x1F9A84, 0xB4FFDE}, {0x0B2A66, 0x25A4DC, 0xD0FCFF}, {0x2A1048, 0x8A35F0, 0xE0B0FF}};
    private static final Cutout FRAME = new Cutout("""
            aaaaaa.
            a.....a
            a.....a
            a.....a
            a.....a
            a.....a
            .aaaaaa
            """);

    static void portal(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        int[] c = m.style < SPIN.length ? SPIN[m.style] : new int[]{shade(m.color, 0.35f), m.color, mix(m.color, 0xFFFFFF, 0.65f)};
        w.every(0.85f, true, (n, p) -> {
            float k = w.stay(p), side = Way.side(n);
            if (k < 0.03f) return;
            b.push().move(side * 4, 0.35f + n % 3 * 0.05f, 0).size(k).bright(true);
            // squares that turn inside of each other
            for (int i = 0; i < 4; i++) {
                b.push().move(0, i * 0.07f, 0).turnY(-t * (60 + 50 * i) - n * 50);
                if (i == 0) b.turnX(-90).pic(DOT, 9, 9, alpha(c[0], 0.85f));
                else FRAME.lie(b, 1.55f - 0.42f * i, i == 1 ? mix(c[0], c[1], 0.55f) : i == 2 ? c[1] : c[2]);
                b.pop();
            }
            b.bright(false).pop();
            if (m.style != 3) return;
            // crying obsidian
            for (int i = 0; i < 2; i++) b.push().move(side * (i == 0 ? 9 : -2), 0, i * 4 - 2).turnY(n * 70 + i * 40).size(k).on(0, 0, 0, 3.2f, 3.2f, 3.2f, 0x20122E).bright(true).pic(DOT, -1, 1, 1, 1.4f, 1.63f, c[1]).bright(false).pop();
        });
        b.bright(true);
        w.every(0.17f, false, (n, p) -> {
            // drawn into the middle in a curve, like the real ones
            float a = n * 137.5f % 360 + 160 * p, r = rnd(n, 5, 10) * (1 - out(p)) + 1, s = rnd(n + 8, 0.9f, 1.7f) * hill(0.06f + 0.94f * p);
            b.push().move(sin(a) * r, 0.8f + rnd(n + 4, 2, 12) * smooth(p * 1.3f), cos(a) * r).turnY(a).cube(0, 0, 0, s, c[n % 3]).pop();
        });
        b.bright(false);
    }

    // ---------- slime ----------

    private static final Cutout BLOB = new Cutout("""
            ..aaaa...
            .aaaaaaa.
            aaaaaaaaa
            aaaaaaaaa
            .aaaaaaa.
            ...aaaa..
            """), DROP = new Cutout("""
            .bb..
            bbbb.
            .bbbb
            ..bb.
            """);
    /** Skin, middle, eyes. */
    private static final int[][] JELLY = {{0x86D66A, 0x4FA63F, 0x1C3A18}, {0x3A1A14, 0xFF8A1E, 0xFFE25A}, {0xF6E24A, 0xD8B820, 0x5A4608}, {0xF8B840, 0xD88410, 0x5A3208}};

    static void slime(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 10);
        boolean magma = m.style == 1;
        int[] c = m.style < JELLY.length ? JELLY[m.style] : new int[]{mix(m.color, 0xFFFFFF, 0.15f), shade(m.color, 0.7f), shade(m.color, 0.25f)};
        w.every(0.7f, true, (n, p) -> {
            float k = w.stay(p), s = p * life, shake = 0.14f * wave(s, 2.2f) * (1 - part(s, 0, 1.4f)) + 0.03f * wave(t + n * 0.3f, 0.8f);
            if (k < 0.03f) return;
            b.move(Way.side(n) * 3.4f, 0.3f + n % 5 * 0.05f, 0).push().turnY(n * 90 + 20).size(k * (1 + shake), 1, k * (1 - shake));
            b.bright(magma);
            BLOB.lie(b, 1.35f, magma ? 0xE8581A : alpha(c[0], 0.72f));
            b.bright(false).move(1, 0.06f, -0.6f);
            DROP.lie(b, 1.2f, 0, magma ? 0x3A1A14 : alpha(mix(c[0], 0xFFFFFF, 0.5f), 0.9f));
            b.pop();
            if (n % 2 != 0) return;
            // every second puddle lets a small one out: three hops to the side
            float hop = part(s, 0.12f, 1.5f) * 3, q = fract(hop), air = hop < 3 ? hill(q) : 0, size = back(s * 5) * (1 - part(s, 1.5f, 1.72f));
            if (size < 0.03f) return;
            float flat = hop < 3 ? 0.3f * air - 0.28f * (1 - Math.min(1, 7 * q * (1 - q))) : 0;
            b.move(Way.side(n) * (Math.min(3, (int) hop + smooth(q)) * 4.4f), 7 * air, 0).turnY(Way.side(n) * 90 + 40 * wave(t + n, 0.3f));
            b.size(size * (1 - flat * 0.6f), size * (1 + flat), size * (1 - flat * 0.6f));
            if (magma) magmaCube(b, air, c);
            else {
                b.on(0, 0.9f, 0, 3.4f, 3.4f, 3.4f, c[1]).on(0, 0, 0, 5.4f, 5.4f, 5.4f, alpha(c[0], 0.6f));
                b.push().move(0, 2.6f, 2.76f).pic(DOT, -1.7f, 0.4f, 1.2f, 1.2f, 0, c[2]).pic(DOT, 0.5f, 0.4f, 1.2f, 1.2f, 0, c[2]).pic(DOT, 0, -1.2f, 0.9f, 0.8f, 0, c[2]).pop();
            }
        });
    }

    /** Dark plates that come apart when it jumps, so that the heat inside shines out. */
    private static void magmaCube(Brush b, float air, int[] c) {
        float gap = 0.7f * air;
        b.bright(true).on(0, 0.3f, 0, 4.2f, 4.8f + 3 * gap, 4.2f, c[1]).bright(false);
        for (int i = 0; i < 4; i++) b.on(0, i * (1.35f + gap), 0, 5.4f, 1.2f, 5.4f, i % 2 == 0 ? c[0] : 0x4E261C);
        b.bright(true).push().move(0, 3.4f + 2 * gap, 2.74f).pic(DOT, -1.9f, 0, 1.3f, 0.8f, 0, c[2]).pic(DOT, 0.6f, 0, 1.3f, 0.8f, 0, c[2]).pop().bright(false);
    }

    // ---------- bubbles ----------

    private static final int[][] FISH = {{0xFFC93A, 0x2B6FE0}, {0xF25A3A, 0xFFFFFF}, {0x8A4CE0, 0xFFD84A}, {0x3AC8B0, 0xF08CC0}};

    static void bubbles(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 10);
        boolean soap = m.style == 3;
        b.bright(true);
        w.every(0.42f, false, (n, p) -> {
            // blocky bubbles: the picture of a bubble on every side of a box
            float rise = p * rnd(n + 2, 7, 13), s = rnd(n, 2.4f, 4.8f) * Math.min(1, p * 7), pop = part(p, 0.86f + 0.12f * rnd(n + 9), 1);
            int color = soap ? mix(hue(n * 0.13f + t * 0.2f), 0xFFFFFF, 0.45f) : m.style == 4 ? mix(m.color, 0xFFFFFF, 0.4f) : 0xE4F6FF;
            b.move(Way.side(n) * rnd(n + 5, 1, 7) + 1.2f * wave(t + n * 0.3f, 0.6f), 1.5f + s / 2 + rise, 0).turnY(t * 40 + n * 50);
            if (pop > 0) {
                for (int i = 0; i < 4; i++) b.cube(sin(i * 90) * s * (0.5f + pop), cos(i * 90) * s * (0.5f + pop), 0, 0.8f * (1 - pop), color);
                return;
            }
            b.size(1 + 0.08f * wave(t + n * 0.2f, 1.5f), 1 - 0.08f * wave(t + n * 0.2f, 1.5f), 1);
            for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pic(BUBBLE, -s / 2, -s / 2, s, s, s / 2, color).pop();
            b.push().turnX(-90).pic(BUBBLE, -s / 2, -s / 2, s, s, s / 2, color).pop();
        });
        w.every(0.2f, false, (n, p) -> {
            float s = rnd(n + 7, 0.8f, 1.8f) * Math.min(1, 4 * hill(p));
            b.move(13 * (rnd(n) - 0.5f), 1 + 12 * p, 6 * (rnd(n + 3) - 0.5f)).turnY(n * 40).pic(BUBBLE, s, s, soap ? mix(hue(n * 0.17f), 0xFFFFFF, 0.4f) : 0xD4F0FF);
        });
        b.bright(false);
        if (!soap) w.every(1.7f, true, (n, p) -> {
            // a fish jumps over the way
            float s = p * life, q = part(s, 0.08f, 0.85f), side = Way.side(n);
            if (s < 0.5f) Pond.ring(b, -side * 7, s / 0.5f, 0xC8F0FF);
            if (s > 0.8f) Pond.ring(b, side * 7, (s - 0.8f) / 0.5f, 0xC8F0FF);
            if (q <= 0 || q >= 1) return;
            int[] f = m.style == 1 ? new int[]{0xFF7A1E, 0xFFFFFF} : m.style == 2 ? new int[]{0xB8443A, 0x55654A} : m.style == 4 ? new int[]{m.color, 0xFFFFFF} : FISH[n % 4];
            b.move(side * (14 * q - 7), 12 * hill(q) - 1.5f, 0).turnY(side * 90).turnX(130 * q - 65).size(1.15f * Math.min(1, 9 * q * (1 - q)));
            fish(b, t, n, f[0], f[1]);
        });
    }

    private static void fish(Brush b, float t, int n, int body, int stripe) {
        b.cube(0, 0, 0, 1.8f, 2.8f, 4.4f, body).cube(0, 0, 0.4f, 1.94f, 2.94f, 1, stripe);
        b.push().move(0, 0, -2.2f).turnY(90 + 34 * wave(t + n * 0.3f, 3)).pic(DOT, 0, -1.5f, 1.8f, 3, 0, stripe).pop();
        b.push().turnY(90).pic(DOT, -1.2f, 1.4f, 2.4f, 1, 0, stripe).pop();
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.94f, 0.5f, 1.6f).turnY(90).pic(DOT, 0.8f, 0.8f, 0x14121A).pop();
    }

    // ---------- redstone ----------

    /** 0 to 1: a signal that runs along the line after the player. n counts pieces of a quarter block. */
    private static float power(float t, int n) {
        return smooth(4 * hill(part(fract(t * 1.2f - n * 0.032f), 0, 0.62f)));
    }

    static void redstone(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        boolean lamps = m.style == 1;
        w.tiles(0.25f, true, (n, p) -> {
            float k = Math.min(1, p * life * 9) * (1 - smooth(part(p, 0.7f, 1))), on = power(t, n);
            if (k < 0.05f) return;
            int color = wire(m, n), glow = mix(shade(color, 0.32f), color, on), l = Math.round(1 + rnd(n)), r = Math.round(1 + rnd(n + 40));
            b.bright(on > 0.1f);
            w.tile(-l * k, r * k, 0, 1, 0.45f, glow);
            // grains beside the line
            if (!b.rough) for (int s = -1; s <= 1; s += 2) if (rnd(n * 3 + s) > 0.45f) w.tile(s * 3 - 0.5f * k, s * 3 + 0.5f * k, 0.2f, 0.2f + 0.3f * k, 0.45f, shade(glow, 0.8f));
            b.light(true);
            if (on > 0.05f && !b.rough) for (int s = -1; s <= 1; s += 2) w.strip(0, 0.7f, s * 8, 0.7f, 0, 1, alpha(color, 0.4f * on * k), 0x01000000 | color);
            b.light(false);
        });
        b.bright(false);
        w.every(1.5f, true, (n, p) -> {
            float k = w.stay(p), on = power(t, n * 6);
            if (k < 0.03f) return;
            int color = wire(m, n * 6), red = mix(shade(color, 0.32f), color, on);
            b.move(lamps && n % 2 == 0 ? 7 : 0, 0, 0).size(k);
            if (lamps && n % 2 == 0) {
                // a lamp that lights up with the signal
                b.bright(on > 0.3f).on(0, 0, 0, 6, 6, 6, mix(0x5A3420, 0xFFD08A, on)).bright(false);
                if (!b.rough) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, 1.5f, 3.03f).pic(DOT, -1.5f, 0, 3, 3, 0, mix(0x8A5A34, 0xFFF2CC, on)).pop();
                return;
            }
            // a repeater with its two torches
            b.on(0, 0, 0, 8, 1.4f, 8, 0xA6A6AC).on(0, 1.4f, 0, 6.6f, 0.3f, 6.6f, 0xC2C2C8);
            b.bright(on > 0.1f).push().move(0, 1.75f, 0).turnX(-90).pic(DOT, 1, 6, red).pop();
            for (int i = 0; i < 2; i++) b.on(0, 1.7f, 2 - i * 4, 1.1f, 1.4f, 1.1f, 0x7A5A34).on(0, 3.1f, 2 - i * 4, 1.4f, 1.4f, 1.4f, red);
            b.bright(false);
        });
        b.bright(true);
        if (!b.rough) w.every(0.35f, true, (n, p) -> b.cube(5 * (rnd(n) - 0.5f), 1 + 9 * fract(p * 2 + rnd(n + 3)), 4 * (rnd(n + 1) - 0.5f), 1.1f * hill(fract(p * 2 + rnd(n + 3))) * (1 - p), wire(m, n)));
        b.bright(false);
    }

    private static int wire(Motion m, int n) {
        return m.style == 3 ? hue(n * 0.035f) : m.style == 4 ? m.color : m.pick(0xFF2A10, 0xFF2A10, 0x3AD8F0);
    }

    // ---------- rails ----------

    private static final Cutout TNT = new Cutout("""
            aaa.a..a.aaa
            .a..aa.a..a.
            .a..a.aa..a.
            .a..a..a..a.
            """);

    static void rails(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        int metal = m.style == 4 ? 0xF2C23A : 0xB4B4BC;
        // in the air they become a roller coaster
        w.every(0.34f, false, (n, p) -> {
            float k = w.stay(p);
            if (k > 0.03f) b.turnX(-w.slope()).on(0, 0, 0, 12 * k, 0.8f, 2.2f * k, n % 3 == 0 ? 0x8A6538 : 0x75542E);
        });
        w.tiles(0.34f, false, (n, p) -> {
            float k = Math.min(1, p * life * 7) * (1 - smooth(part(p, 0.7f, 1)));
            if (k < 0.05f) return;
            for (int s = -1; s <= 1; s += 2) {
                float x = s * 4, half = 0.6f * k;
                w.tile(x - half, x + half, 0, 1, 1.7f, mix(metal, 0xFFFFFF, 0.25f));
                for (int e = -1; e <= 1; e += 2) w.strip(x + e * half, 0.7f, x + e * half, 1.7f, 0, 1, shade(metal, 0.62f), shade(metal, 0.8f));
            }
            // golden rails have power
            if (m.style == 4) w.tile(-0.7f, 0.7f, 0, 1, 0.95f, power(t, n) > 0.4f ? 0xFF3A20 : 0x7A1A10);
        });
        w.behind(2.1f, false, (n, p) -> {
            b.turnX(-w.slope()).move(0, 1.7f + 0.15f * Math.abs(wave(t, 5)), 0).turnZ(1.5f * wave(t, 2.3f)).size(0.52f * w.stay(p));
            cart(b, t, m);
        });
    }

    /** A minecart that drives to +z, 16 wide, with its cargo. */
    private static void cart(Brush b, float t, Motion m) {
        int iron = 0x6E6E78, light = 0x8C8C98;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 7, 2, 0, 2, 8, 20, iron).on(0, 2, s * 9, 12, 8, 2, light);
            for (int e = -1; e <= 1; e += 2) b.on(s * 7.4f, 0, e * 6, 1.8f, 3.4f, 3.4f, 0x3A3A42);
        }
        b.on(0, 2, 0, 12, 1.5f, 16, 0x4E4E58);
        switch (m.style) {
            case 0 -> {
                float open = 26 * Math.max(0, wave(t, 0.45f));
                b.on(0, 3.5f, 0, 11, 7, 11, 0xA8742E).push().move(0, 10.5f, -5.5f).turnX(-open).on(0, 0, 5.5f, 11.2f, 4, 11.2f, 0xBC8638).on(0, -1.4f, 11.3f, 2, 3.4f, 1, 0xD8D8DE).pop();
                if (open > 4) b.bright(true).on(0, 10.4f, 0, 8, 1.2f, 8, 0xFFD84A).bright(false);
            }
            case 1 -> {
                boolean flash = fract(t * 1.6f) < 0.22f;
                b.bright(flash).on(0, 3.5f, 0, 11, 11.5f, 11, flash ? 0xFFFFFF : 0xD8301E).on(0, 7.4f, 0, 11.2f, 4.6f, 11.2f, 0xF2EEE8).bright(false);
                for (int i = 0; i < 4; i++) {
                    b.push().turnY(i * 90).move(0, 8.2f, 5.66f);
                    TNT.stand(b, 0.75f, 0x201A1A);
                    b.pop();
                }
                b.on(0, 15, 0, 0.8f, 2, 0.8f, 0x4A3A2A).bright(true).cube(0, 17.4f, 0, 1.6f * (0.7f + 0.3f * wave(t, 6)), 0xFFE25A).bright(false);
            }
            case 2 -> {
                b.push().move(0, 5.5f + 0.5f * Math.abs(wave(t, 1.3f)), 0).size(1.3f);
                Pond.frog(b, t, 5, hill(part(fract(t * 0.4f), 0, 0.3f)), Pond.GREEN);
                b.pop();
            }
            case 3 -> {
                b.on(0, 3.5f, 0, 11, 11, 11, 0x77777C).on(0, 14.5f, 0, 9, 0.6f, 9, 0x8E8E94);
                b.bright(true).push().move(0, 6, 5.56f).pic(DOT, -3, 0, 6, 4, 0, 0xFF8A1E).pic(DOT, -2, 0, 4, 2 + wave(t, 3), 0.05f, 0xFFE25A).pop().bright(false);
                for (int i = 0; i < 3; i++) {
                    float q = fract(t * 0.8f + i / 3f);
                    b.cube(2 * sin(q * 300 + i * 90), 15 + 9 * q, -9 * q, 3 * hill(0.2f + 0.8f * q), 0x5A5A60);
                }
            }
            default -> {
                b.on(0, 3.5f, 0, 11, 4.5f, 15, 0x2F8C96);
                for (int i = 0; i < 5; i++) b.push().move(4 * (i % 3 - 1), 9.5f + i % 2, 5 * (i / 2 - 1)).turnY(i * 70).bright(true).thick(DIAMOND, 6, 1.4f, 0xFFFFFF).bright(false).pop();
            }
        }
    }

    // ---------- blocks ----------

    private static final Cutout ORE = new Cutout("""
            .aa..
            .ab..
            ....a
            .....
            a..bb
            """), EDGE = new Cutout("""
            aaaaa
            a...a
            a...a
            a...a
            aaaaa
            """);
    /** Per style some blocks: color, two colors of the spots, color of the top or 0, and 1 if it shines. */
    private static final int[][][] BLOCKS = {{{0x8A5E3A, 0xA3744A, 0x744C2C, 0x6CAE44, 0}}, {{0x7E7E84, 0x6BF0F5, 0x3AC4D2, 0, 0}, {0x7E7E84, 0x6BF0F5, 0xC4FFFF, 0, 0}, {0x8A8A90, 0x9A9AA0, 0x727278, 0, 0}},
            {{0xFFC0DA, 0xFFE0EC, 0xF08CB8, 0, 0}, {0xE4B8AE, 0xF0CCC2, 0xCE9C92, 0, 0}, {0x4A2A34, 0x5E3844, 0x38202A, 0xE4B8AE, 0}}, {{0x7A2E2E, 0x934040, 0x5E2020, 0xB8242E, 0}, {0x7A2E2E, 0x934040, 0x5E2020, 0x1FA79C, 0}, {0xF2C45A, 0xFFF0B0, 0xC8903A, 0, 1}, {0xECE6DF, 0xFFFFFF, 0xD4CCC2, 0, 0}},
            {{0xFF5FA2, 0xFFB3D4, 0, 0, 0}, {0x5FC8FF, 0xB8E8FF, 0, 0, 0}, {0xFFD84A, 0xFFF0B0, 0, 0, 0}, {0x7CE07C, 0xC8F8C0, 0, 0, 0}, {0xB484FF, 0xDCC8FF, 0, 0, 0}},
            {{0xF8E8B4, 0xFFFFFF, 0xF2C878, 0xFFF6DC, 1}, {0xC0F2C4, 0xFFFFFF, 0x84D8A0, 0xE4FFE4, 1}, {0xF2D4F0, 0xFFFFFF, 0xD8A0E0, 0xFFF0FF, 1}}};

    static void blocks(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 10);
        boolean theme = m.style >= BLOCKS.length;
        w.every(0.42f, true, (n, p) -> {
            float s = p * life, up = back(s * 4) * (1 - smooth(part(p, 0.72f, 1))), hop = hill(part(s, 0.05f, 0.5f));
            if (up < 0.02f) return;
            int[] c = theme ? new int[]{n % 2 == 0 ? m.color : shade(m.color, 0.75f), mix(m.color, 0xFFFFFF, 0.45f), 0, 0, 0} : BLOCKS[m.style][Math.floorMod(n * 7 + n / 3, BLOCKS[m.style].length)];
            // out of the ground, once around in the air, and down again
            b.move((n % 3 - 1) * 6, 5.2f * up - 2.6f + 6 * hop, rnd(n, -2, 2)).turnY(rnd(n + 1, -20, 20) + 180 * smooth(part(s, 0.05f, 0.5f)));
            b.bright(c[4] > 0).cube(0, 0, 0, 5, c[0]);
            if (c[3] != 0) b.cube(0, 2.1f, 0, 5.12f, 1, 5.12f, c[3]);
            if (!b.rough) (theme || m.style == 4 ? EDGE : ORE).wrap(b, 5, c[3] == 0, c[1], c[2]);
            b.bright(false);
        });
    }

    // ---------- afterimage ----------

    static void ghost(Brush b, float t, Motion m, float life) {
        // short, so that they are gone before they reach the camera behind the player
        Way w = new Way(b, t, m, life, 3.2f);
        w.every(0.95f, false, (n, p) -> {
            // not before the player is a step away from it
            float a = part(p, 0.12f, 0.35f) * (1 - p);
            if (a < 0.02f) return;
            // light hides nobody; only the shadow is dark, and even more see-through
            boolean dark = m.style == 2;
            // in the menu a frog runs, and it is smaller
            if (m.trail == null) b.size(0.42f);
            b.light(!dark).bright(true).skin(SMOOTH);
            if (m.style == 5) {
                int jump = (int) (t * 14) + n;
                silhouette(b.push().move(1.2f + 1.6f * rnd(jump), 0, 0), n, alpha(0xFF1040, 0.24f * a));
                silhouette(b.pop().push().move(-1.2f - 1.6f * rnd(jump + 9), 0, 0), n, alpha(0x10E8FF, 0.24f * a));
                b.pop();
            } else silhouette(b, n, alpha(m.style == 4 ? hue(n * 0.11f) : m.style == 0 ? m.color : m.pick(0, 0xDCEAFF, 0x100E16, 0xA040F0, 0, 0), (dark ? 0.38f : 0.28f) * a));
            b.light(false);
            // small pieces come off
            if (!b.rough) for (int i = 0; i < 3; i++) b.cube(9 * (rnd(n * 3 + i) - 0.5f), rnd(n * 5 + i, 4, 26) + 5 * p, -5 * p, 1.3f * (1 - p), dark ? 0x201C2A : m.style == 4 ? hue(n * 0.11f) : m.style == 0 ? m.color : m.pick(0, 0xFFFFFF, 0, 0xD080FF, 0, i % 2 == 0 ? 0xFF1040 : 0x10E8FF));
            b.bright(false).skin(GRAIN);
        });
    }

    /** Somebody in the middle of a step, as big as a player. */
    private static void silhouette(Brush b, int n, int color) {
        float swing = Way.side(n) * 34;
        b.push().size(0.92f).turnX(5);
        b.on(0, 24, 0.6f, 8, 8, 8, color).on(0, 12, 0, 8, 12, 4, color);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, 12, 0).turnX(s * swing).cube(0, -6, 0, 3.8f, 12, 3.8f, color).pop();
            b.push().move(s * 6, 22, 0).turnX(-s * swing).cube(0, -4, 0, 3.8f, 12, 3.8f, color).pop();
        }
        b.pop();
    }
}
