package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Cutout.DOT;

/**
 * What stays behind where somebody has walked. It is painted on their way, which comes with the motion. Trails are low and
 * airy, nobody can hide in them. Plants are in {@link Meadow}, the water is in {@link Pond}, and {@link Tracks} has the ones that came last.
 */
final class Trails {
    private Trails() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.trail("rainbow", "Rainbow", 1.1f, Trails::rainbow).style("Rainbow", 0xFF4256, 0x3FA9FF).style("Pastel", 0xFFB3BA, 0xB5DDFF).style("Neon", 0xFF2D78, 0x21E6FF).style("Fire colors", 0xD93A10, 0xFFC93A)
                .style("Ocean", 0x1160A8, 0x6ED8EC).style("Theme", 0x4ADE80, 0xFFFFFF).style("Wool blocks", 0xB02E26, 0x80C71F);
        Wardrobe.trail("fire", "Fire", 1.3f, Trails::fire).style("Fire", 0xFF8A1E, 0xFFD23C).style("Soul fire", 0x25BEDC, 0x8CF7F2).style("Green", 0x4AD338, 0xB4F548).style("Purple", 0xB04CFF, 0xE9A0FF)
                .style("Wither", 0x2A262C, 0xD8D4DC).style("Theme", 0x4ADE80, 0xFFFFFF);
        Pond.list();
        Meadow.list();
        Wardrobe.trail("ice", "Ice", 1.7f, Trails::ice).style("Ice", 0x8FC4F8, 0xD6EEFF).style("Packed ice", 0x8DB4F8).style("Blue ice", 0x4A8CF0, 0x8CC0FF).style("Snow", 0xFFFFFF, 0xB8DCFC).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("lightning", "Lightning", 0.9f, Trails::lightning).style("Blue", 0x5FA0FF).style("Yellow", 0xFFD42E).style("Purple", 0xB45CFF).style("Green", 0x4CF06A).style("Redstone", 0xFF2414, 0x7A0A04).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("stardust", "Stardust", 1.3f, Trails::stardust).style("Theme", 0x4ADE80, 0xFFF0B0).style("Gold", 0xFFC93A, 0xFFF0B0).style("Pink", 0xFF7EB8, 0xFFD3E6).style("White", 0xFFFFFF, 0xC8DCFF).style("Galaxy", 0x3A1C8A, 0xFF8AE0);
        Wardrobe.trail("hearts", "Hearts", 1.5f, Trails::hearts).style("Love", 0xFF4D7D, 0xFFB3C9).style("Pink", 0xFF9CC4).style("Blue", 0x4A8CFF, 0x8CC0FF).style("Gold", 0xFFC93A).style("Black", 0x2A262C).style("Health", 0xFF1313, 0x17100E)
                .style("Hardcore", 0xFF1313, 0xFFFFFF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("coins", "Coins", 1.8f, Trails::coins).style("Gold", 0xFFC93A, 0xE0941E).style("Emeralds", 0x2EDC6E, 0x178F3C).style("Diamonds", 0x6BF0F5, 0x2BB8C8).style("Copper", 0xD87850, 0x4FAF8E).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("music", "Music", 1.4f, Trails::music).style("Note block", 0x43E06B, 0xB45CFF).style("Neon", 0xFF2D78, 0x21E6FF).style("Music discs", 0x2A2A30, 0xFF8A2E).style("Piano", 0xFFFFFF, 0x17141A).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.trail("void", "Void", 1.4f, Trails::void_).style("Void", 0x8A2BFF, 0x0B0418).style("Black & white", 0x101014, 0xFFFFFF).style("Ender", 0x1FB89A, 0x0A2A28).style("End portal", 0x0A1420, 0x6FE0D0).style("Theme", 0x4ADE80, 0x0B0B12);
        Tracks.list();
    }

    // ---------- rainbow ----------

    private static final int[][] STRIPES = {{0xFF4256, 0xFF9A2E, 0xFFE23C, 0x43E06B, 0x3FA9FF, 0xB45CFF}, {0xFFB3BA, 0xFFD3A8, 0xFFF3B0, 0xBDF2C4, 0xB5DDFF, 0xDCC4FF}, {0xFF2D78, 0xFF8A00, 0xF9FF21, 0x2CFF6E, 0x21E6FF, 0xB026FF},
            {0x9E1B0C, 0xD93A10, 0xFF6A14, 0xFF9A1E, 0xFFC93A, 0xFFF0A0}, {0x0B3C78, 0x1160A8, 0x1C88D0, 0x2FB3E0, 0x6ED8EC, 0xC8F6FF}, null, {0xB02E26, 0xF9801D, 0xFED83D, 0x80C71F, 0x3AB3DA, 0x8932B8}};

    static void rainbow(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        int[] c = m.style < STRIPES.length && STRIPES[m.style] != null ? STRIPES[m.style] : new int[]{shade(m.color, 0.45f), shade(m.color, 0.7f), m.color, mix(m.color, 0xFFFFFF, 0.3f), mix(m.color, 0xFFFFFF, 0.55f), mix(m.color, 0xFFFFFF, 0.8f)};
        if (m.style == 6) {
            wool(w, t, c);
            return;
        }
        boolean neon = m.style == 2;
        b.bright(true);
        w.tiles(0.25f, false, (n, p) -> {
            if (neon) w.tile(-6, 6, 0, 1, 0.5f, alpha(0x120C22, 0.85f * (1 - part(p, 0.6f, 1))));
            for (int i = 0; i < 6; i++) {
                // at the end the stripes break into pixels that fly off
                float r = rnd(n * 6 + i), gone = part(p, 0.45f + 0.3f * r, 0.7f + 0.3f * r), x = 1.8f * i - 5.4f, in = 0.9f * gone + (neon ? 0.45f * (1 - gone) : 0);
                w.tile(x + in, x + 1.8f - in, gone / 2, 1 - gone / 2, 0.9f + 0.02f * i + 5 * gone * r, shade(c[i], 0.88f + 0.12f * rnd(n * 7 + i)));
                if (neon && gone < 1) w.tile(x, x + 1.8f, 0, 1, 0.7f, alpha(c[i], 0.45f * (1 - gone)));
            }
            if (b.rough) return;
            b.light(true);
            for (int s = 0; s < 2; s++) w.strip(s * 10.8f - 5.4f, 0.8f, s * 18 - 9, 0.8f, 0, 1, alpha(c[s * 5], 0.3f * (1 - p)), 0x01000000 | c[s * 5]);
            b.light(false);
        });
        w.every(0.42f, false, (n, p) -> {
            float s = 3.4f * hill(p);
            b.move(12 * (rnd(n) - 0.5f), 2 + p * 9, 0).turnY(n * 50).pic(n % 3 == 0 ? STAR : GLINT, s, s, 0xFFFFFF);
        });
        b.bright(false);
    }

    /** Rows of small wool blocks that hop one after the other. */
    private static void wool(Way w, float t, int[] c) {
        Brush b = w.b;
        b.skin(FUR);
        w.every(0.45f, true, (n, p) -> {
            for (int i = 0; i < 6; i++) {
                float s = p * w.life - 0.03f * Math.abs(i - 2.5f), k = Math.min(1, s * 9) * (1 - smooth(part(p, 0.75f, 1)));
                if (k > 0.03f) b.on(2.4f * i - 6, 4 * hill(part(s, 0, 0.3f)) + 1.6f * hill(part(s, 0.3f, 0.48f)) - 2.4f * (1 - k), 1.2f * ((i & 1) * 2 - 1), 2.3f, 2.3f, 2.3f, c[i]);
            }
        });
        b.skin(GRAIN);
    }

    // ---------- fire ----------

    /** From the hot bottom to the tips. */
    private static final int[][] HEAT = {{0xFFF8C8, 0xFFD23C, 0xFF8A1E, 0xDE3A0C}, {0xECFFFF, 0x86F7F2, 0x25BEDC, 0x1468B0}, {0xF6FFD8, 0xB4F548, 0x4AD338, 0x178F3C}, {0xFFF0FF, 0xE9A0FF, 0xB04CFF, 0x6A1FC0}, {0xFFFFFF, 0xB8B2BE, 0x57505C, 0x1E1A20}};
    private static final Cutout SCORCH = new Cutout("""
            ..aaaa...
            .aaaaaaa.
            aaaaaaaaa
            .aaaaaaaa
            ..aaaa...
            """);

    static void fire(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        int[] c = m.style < HEAT.length ? HEAT[m.style] : new int[]{mix(m.color, 0xFFFFFF, 0.85f), mix(m.color, 0xFFFFFF, 0.4f), m.color, shade(m.color, 0.6f)};
        w.every(0.9f, true, (n, p) -> {
            float old = b.fade(Math.min(1, p * life * 6) * (1 - p));
            b.push().move(0, 0.25f + n % 4 * 0.04f, 0).turnY(n * 90 + 15);
            SCORCH.lie(b, 1.7f, 0xB0120C0A);
            // embers in the ashes
            b.bright(true).turnX(-90).pic(DOT, 2, 1, 1.4f, 1.4f, 0.05f, c[2]).pic(DOT, -5, -2, 1.4f, 1.4f, 0.05f, c[3]);
            b.bright(false).pop();
            b.unfade(old);
        });
        b.bright(true);
        w.tiles(0.45f, true, (n, p) -> {
            b.light(true);
            for (int s = -1; s <= 1; s += 2) w.strip(0, 0.6f, s * 9, 0.6f, 0, 1, alpha(c[2], 0.3f * (1 - p) * (0.7f + 0.3f * noise(t * 9, n))), 0x01000000 | c[2]);
            b.light(false);
        });
        w.every(0.5f, true, (n, p) -> {
            float k = Math.min(1, p * life * 6 + 0.25f) * (1 - 0.75f * p) * (1 - part(p, 0.88f, 1)), side = Way.side(n) * rnd(n, 1.5f, 4.5f);
            b.move(side, 0.2f, 0).turnY(n * 40);
            flame(b, t, n, k, p > 0.5f || b.rough ? 4 : 6, c);
            // sparks
            if (b.rough) return;
            float q = fract(p * 2.2f + rnd(n + 4));
            b.cube(4 * (rnd(n + 5) - 0.5f) + 2 * sin(q * 300), 4 + 13 * q, 4 * (rnd(n + 9) - 0.5f), 1.1f * (1 - q) * k, c[1]);
        });
        b.bright(false);
    }

    /** A flame like the one in the world: two crossed pictures whose columns of pixels jump up and down. */
    private static void flame(Brush b, float t, int seed, float size, int wide, int[] c) {
        if (size < 0.05f) return;
        b.push().size(size);
        for (int side = 0; side < 2; side++) {
            b.push().turnY(45 + side * 90);
            for (int i = 0; i < wide; i++) {
                float mid = 1 - Math.abs(2f * i + 1 - wide) / wide;
                int h = Math.round((3 + 9 * mid) * (0.55f + 0.7f * noise(t * 8 + i * 0.6f, seed * 17 + i * 5 + side * 40)));
                int hot = Math.round(h * 0.45f * mid), warm = Math.round(h * (0.2f + 0.5f * mid)), last = Math.max(warm, h - 2);
                column(b, i - wide / 2f, 0, hot, c[0]);
                column(b, i - wide / 2f, hot, warm, c[1]);
                column(b, i - wide / 2f, warm, last, c[2]);
                column(b, i - wide / 2f, last, h, c[3]);
            }
            b.pop();
        }
        b.pop();
    }

    private static void column(Brush b, float x, int from, int to, int color) {
        if (to > from) b.pic(DOT, x, from, 1, to - from, 0, color);
    }

    // ---------- ice ----------

    /** Path, edge and streaks. */
    private static final int[][] FROST = {{0x8FC4F8, 0xE2F4FF, 0xC4E2FF}, {0x8DB4F8, 0xD0E2FF, 0xAECBFF}, {0x4A8CF0, 0x9CC8FF, 0x6FAAF8}, {0xF0F6FB, 0xFFFFFF, 0xD2E2F0}};
    private static final Cutout FRAME = new Cutout("""
            aaaaa
            aabba
            abbba
            abbba
            aaaaa
            """);

    static void ice(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        boolean snow = m.style == 3, clear = m.style == 0 || m.style == 4;
        int[] c = m.style < FROST.length ? FROST[m.style] : new int[]{mix(m.color, 0xFFFFFF, 0.25f), mix(m.color, 0xFFFFFF, 0.8f), mix(m.color, 0xFFFFFF, 0.5f)};
        w.tiles(0.25f, true, (n, p) -> {
            // it freezes to the sides in whole pixels and melts from there again
            float k = out(p * life * 5) * (1 - smooth(part(p, 0.62f, 1))), l = Way.edge(n, 0, 3, 7, k), r = Way.edge(n, 1, 3, 7, k);
            if (l + r < 1) return;
            w.tile(-l, r, 0, 1, 0.5f, clear ? alpha(c[0], 0.65f) : c[0]);
            w.tile(-l - 1, -l, 0, 1, 0.52f, c[1]);
            w.tile(r, r + 1, 0, 1, 0.52f, c[1]);
            // a slanted streak for every block
            float x = Math.round(rnd(n >> 2, -4, 1)) + (n & 3);
            if (!b.rough && x >= -l && x + 1 <= r) w.tile(x, x + 1, 0, 1, 0.56f, c[2]);
        });
        w.every(0.85f, true, (n, p) -> {
            float k = w.stay(p), side = Way.side(n);
            if (k < 0.03f) return;
            b.move(side * rnd(n, 6.5f, 8.5f), 0, 0).turnY(90 * rnd(n + 3));
            if (snow) {
                b.size(k);
                if (n % 4 == 0) snowman(b, w.toPlayer() - 90 * rnd(n + 3));
                else b.on(0, 0, 0, 5, 1.4f, 4, 0xF4F9FC).on(0.6f, 1.4f, 0.3f, 3, 1.1f, 2.4f, 0xFFFFFF);
                return;
            }
            float size = rnd(n + 8, 3, 5.4f) * k;
            b.turnZ(-side * 14).move(0, size / 2 - 0.4f, 0);
            int inside = clear ? alpha(mix(c[0], 0xFFFFFF, 0.3f), 0.8f) : mix(c[0], 0xFFFFFF, 0.2f);
            if (b.rough) b.cube(0, 0, 0, size, inside);
            else FRAME.wrap(b, size, true, c[1], inside);
        });
        b.bright(true);
        w.every(snow ? 0.2f : 0.4f, false, (n, p) -> {
            float s = 2 * hill(p);
            b.move(14 * (rnd(n) - 0.5f), 2 + 9 * (snow ? 1 - p : p), 6 * (rnd(n + 1) - 0.5f)).turnY(t * 60 + n * 50).pic(FLAKE, s, s, 0xF2FAFF);
        });
        b.bright(false);
    }

    private static void snowman(Brush b, float turn) {
        b.turnY(turn).on(0, 0, 0, 5, 4, 5, 0xF0F6FA).on(0, 4, 0, 3.8f, 3.4f, 3.8f, 0xFFFFFF).cube(0, 5.5f, 2.6f, 0.7f, 0.7f, 1.6f, 0xF08A2E);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 0.9f, 6.3f, 1.93f).pic(DOT, 0.7f, 0.7f, 0x201C24).pop();
    }

    // ---------- lightning ----------

    private static final Cutout ARC = new Cutout("""
            ....a
            ...aa
            ..aa.
            ..aaa
            ...a.
            ..aa.
            .aa..
            .a...
            aa...
            """), FORK = new Cutout("""
            a...a
            aa.aa
            .a.a.
            .aaa.
            ..a..
            ..aa.
            ...a.
            ..aa.
            """);

    static void lightning(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 8);
        int c = m.style == 5 ? m.color : m.pick(0x5FA0FF, 0xFFC81E, 0xB45CFF, 0x4CF06A, 0xFF2414), step = (int) (t * 12);
        b.bright(true);
        w.tiles(0.2f, false, (n, p) -> {
            for (int i = 0; i < 2; i++) {
                // the second bolt is only there in pieces
                if (i == 1 && rnd((n >> 3) * 5 + step / 3) < 0.4f) continue;
                // along the way, then a step to the side: a zigzag of pixels
                float x = zigzag(n, i, step), next = zigzag(n + 1, i, step), low = Math.min(x, next), high = Math.max(x, next), thick = 0.3f + 0.8f * (1 - p);
                int core = i == 0 ? mix(c, 0xFFFFFF, 0.85f) : mix(c, 0xFFFFFF, 0.35f);
                w.tile(x - thick / 2, x + thick / 2, 0, 1, 1, core);
                w.strip(x, 0.3f, x, 0.7f + thick, 0, 1, core, core);
                w.tile(low - thick / 2, high + thick / 2, 1 - thick / 3.2f, 1, 1.02f, core);
                b.light(true);
                w.tile(low - 2 * thick, high + 2 * thick, 0, 1, 0.7f, alpha(c, 0.28f * (1 - p)));
                b.light(false);
            }
        });
        w.every(0.32f, false, (n, p) -> {
            float s = p * life;
            // a bolt that stands up for a moment
            if (n % 2 == 0 && rnd(step * 5 + n * 11) > 0.55f) {
                b.push().move(zigzag(n * 8 / 5, 0, step), 1, 0).turnY(rnd(step + n) * 180);
                (rnd(step * 3 + n) > 0.5f ? ARC : FORK).stand(b, 1.1f * (1 - p), mix(c, 0xFFFFFF, 0.6f));
                b.pop();
            }
            if (s > 0.55f || b.rough) return;
            float a = n * 137.5f % 360, far = 2 + 14 * s;
            b.cube(sin(a) * far, Math.max(0.6f, 1.5f + 34 * s - 90 * s * s), cos(a) * far, 1.1f * (1 - s / 0.6f), m.style == 4 && n % 3 > 0 ? 0xB01208 : mix(c, 0xFFFFFF, 0.3f));
        });
        b.bright(false);
    }

    /** Runs from corner to corner in steps of whole pixels; the corners jump. */
    private static float zigzag(int n, int bolt, int step) {
        int k = n >> 2;
        return Math.round(lerp(corner(k, bolt, step), corner(k + 1, bolt, step), (n & 3) / 4f));
    }

    private static float corner(int k, int bolt, int step) {
        return Way.side(k + bolt) * rnd(k * 13 + bolt * 71 + step * 7, 1, 6);
    }

    // ---------- stardust ----------

    static void stardust(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        boolean galaxy = m.style == 4;
        int[] c = m.palette(new int[]{m.color, mix(m.color, 0xFFFFFF, 0.4f), 0xFFF0B0}, new int[]{0xFFB92E, 0xFFDC7A, 0xFFFFFF}, new int[]{0xFF6CAE, 0xFFB8D8, 0xFFFFFF}, new int[]{0xBBD0FF, 0xFFFFFF, 0xFFFFFF}, new int[]{0x8A5CFF, 0xFF8AE0, 0x9CF0FF});
        b.bright(true);
        w.tiles(0.4f, false, (n, p) -> {
            float a = Math.min(1, p * life * 8) * (1 - p);
            for (int s = -1; s <= 1; s += 2) {
                if (galaxy) w.strip(0, 0.6f, s * 9, 0.6f, 0, 1, alpha(0x140A38, 0.9f * a), 0x01140A38);
                b.light(true);
                w.strip(0, 0.7f, s * 7, 0.7f, 0, 1, alpha(galaxy ? mix(c[0], c[1], noise(n * 0.4f, 3)) : c[0], (galaxy ? 0.5f : 0.32f) * a), 0x01000000 | c[0]);
                b.light(false);
            }
        });
        // stars that twinkle in steps, like pixels do
        w.every(0.1f, false, (n, p) -> {
            float a = n * 137.5f % 360, r = rnd(n, 1.5f, 8), s = rnd(n + 7, 1.6f, 4.6f) * hill(0.08f + 0.92f * p) * (0.4f + 0.3f * ((int) (t * 7 + n * 2.7f) % 3));
            b.move(sin(a) * r, 1.2f + 11 * rnd(n + 3) * out(p), cos(a) * r).turnY(a);
            b.pic(n % 5 == 0 ? STAR : GLINT, s, s, c[n % 3]);
            if (n % 2 == 0) b.turnY(90).pic(GLINT, s, s, c[n % 3]);
        });
        if (!b.rough) w.every(0.24f, false, (n, p) -> b.cube(12 * (rnd(n) - 0.5f), 1 + 8 * (1 - p) * rnd(n + 5), 4 * (rnd(n + 2) - 0.5f), 0.9f * hill(p), c[1 + n % 2]));
        // a small planet with a ring follows
        if (galaxy) w.behind(1.9f, false, (n, p) -> {
            b.move(6 * wave(t, 0.21f), 7 + wave(t, 0.4f), 0).turnZ(24).turnY(t * 60).size(w.stay(p));
            b.cube(0, 0, 0, 3.2f, 0xFFB35C).cube(0, 0.5f, 0, 3.3f, 0.7f, 3.3f, 0xF28A3C);
            b.skin(SMOOTH).turnX(-90);
            for (int i = 0; i < 4; i++) b.push().turnZ(i * 90).pic(DOT, -3.6f, 2.4f, 6, 1.2f, 0, 0xE8D0FF).pop();
            b.skin(GRAIN);
        });
        b.bright(false);
    }

    // ---------- hearts ----------

    private static final int[][] LOVE = {{0xFF4D7D, 0xFF85A8, 0xFF2F5F, 0xFFB3C9}, {0xFF9CC4, 0xFFC4DC, 0xFF7AB0, 0xFFE0EC}, {0x4A8CFF, 0x8CC0FF, 0x2F6AE8, 0xB8DAFF}, {0xFFC93A, 0xFFE38A, 0xF2A51C, 0xFFF0B8}, {0x2E2A32, 0x4A4450, 0x1C191F, 0x5E5766}, {0xFF3030}, {0xFF3030}};
    /** Hearts as they stand above the hotbar, and the ones of a world where nobody comes back. */
    private static final Cutout HEALTH = new Cutout("""
            .aa...aa.
            abba.abba
            abccbabba
            abcbbbbba
            abbbbbbda
            .abbbbda.
            ..abbda..
            ...ada...
            ....a....
            """), HARDCORE = new Cutout("""
            .aa...aa.
            abba.abba
            abbbbbbba
            abaabaaba
            abacbacba
            .abbbbda.
            ..abbda..
            ...ada...
            ....a....
            """);

    static void hearts(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 10);
        int[] c = m.style < LOVE.length ? LOVE[m.style] : new int[]{m.color, mix(m.color, 0xFFFFFF, 0.4f), shade(m.color, 0.8f), mix(m.color, 0xFFFFFF, 0.65f)};
        Cutout real = m.style == 5 ? HEALTH : m.style == 6 ? HARDCORE : null;
        b.bright(true);
        w.every(real == null ? 0.42f : 0.55f, false, (n, p) -> {
            float beat = Math.max(0, wave(t + n * 0.17f, 1.4f)), k = w.stay(p) * (1 + 0.16f * beat * beat);
            if (k < 0.03f) return;
            b.push().move(Way.side(n) * rnd(n + 3, 1.5f, 6.5f) + wave(t + n * 0.3f, 0.5f), 3.4f + 8 * p * rnd(n + 5, 0.5f, 1), 0).turnY(35 * wave(t + n * 0.2f, 0.3f)).turnZ(10 * wave(t + n, 0.5f)).size(k);
            if (real == null) b.thick(HEART, rnd(n, 4, 5.6f), 0.9f, c[n % c.length]);
            else {
                b.thick(HEART, 4.6f, 0.7f, 0x3A0A0C).move(0, -2.7f, 0.4f);
                real.stand(b, 0.6f, 0x17100E, 0xFF2020, 0xFFD0D0, 0xB01010);
                b.move(0, 0, -0.8f);
                // from far away one side is enough
                if (p < 0.4f && !b.rough) real.stand(b, 0.6f, 0x17100E, 0xFF2020, 0xFFD0D0, 0xB01010);
            }
            b.pop();
        });
        // small ones that rise, and prints on the ground
        w.every(0.2f, false, (n, p) -> {
            float s = 1.9f * hill(0.1f + 0.9f * p);
            b.push().move(13 * (rnd(n) - 0.5f), 2 + 13 * p, 5 * (rnd(n + 2) - 0.5f)).turnY(n * 70).pic(HEART, s, s, c[(n + 1) % c.length]).pop();
        });
        w.every(0.8f, true, (n, p) -> {
            float old = b.fade(0.7f * (1 - p));
            b.push().turnY(180).flat(HEART, 0.35f, 9 * back(p * life * 4), c[0]).pop();
            b.unfade(old);
        });
        b.bright(false);
    }

    // ---------- coins ----------

    /** A thick coin out of pixels, 8 wide, around 0, 0, 0. */
    private static void coin(Brush b, int edge, int face, int mark) {
        b.cube(0, 0, 0, 8, 4, 1, edge).cube(0, 0, 0, 6, 6, 1.08f, edge).cube(0, 0, 0, 4, 8, 1.16f, edge);
        for (int s = -1; s <= 1; s += 2) b.push().move(0, 0, s * 0.62f).pic(DOT, 5, 5, face).move(0, 0, s * 0.05f).pic(DOT, 2, 3, mark).pop();
    }

    private static final int[] COPPER = {0xD87850, 0xB8846A, 0x6FA088, 0x4FAF8E};

    static void coins(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 11);
        w.every(0.42f, true, (n, p) -> {
            // a small arc, one more bounce, then it lies there
            float s = p * life, side = Way.side(n), size = 1 - part(p, 0.84f, 1), far = Math.min(1, s / 0.62f), y = s < 0.4f ? 13 * hill(s / 0.4f) : s < 0.62f ? 3.4f * hill((s - 0.4f) / 0.22f) : 0;
            if (size < 0.03f) return;
            b.push().move(side * (1.5f + 6 * far * rnd(n, 0.4f, 1)), y + 0.5f, -2 * far).size(size);
            if (far < 1) b.turnY(n * 40 + s * 700).turnX(s * 400);
            else b.turnY(n * 40).turnX(-90);
            Pic gem = m.style == 1 || m.style == 0 && n % 7 == 3 ? EMERALD : m.style == 2 ? DIAMOND : m.style == 0 && n % 4 == 0 ? INGOT : null;
            if (gem != null) b.bright(true).thick(gem, gem == INGOT ? 5.4f : 4.4f, 1, 0xFFFFFF).bright(false);
            else {
                int c = m.style == 3 ? COPPER[(n & 7) < 5 ? 0 : (n & 7) - 4] : m.style == 4 ? m.color : 0xFFC93A;
                b.size(0.55f);
                coin(b, shade(c, 0.78f), c, mix(c, 0xFFFFFF, 0.6f));
            }
            b.pop();
            if (n % 2 == 0) Props.glint(b, side * 4, 3, 0, 4.4f * size, t * 1.6f, n % 60 + 700, 0xFFFFFF);
        });
    }

    // ---------- music ----------

    static void music(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        boolean neon = m.style == 1, discs = m.style == 2, piano = m.style == 3;
        b.bright(true);
        if (piano) piano(w, t);
        else w.tiles(0.35f, false, (n, p) -> {
            // five lines, like on a sheet of music
            float a = Math.min(1, p * life * 8) * (1 - p);
            if (neon) w.tile(-7, 7, 0, 1, 0.6f, alpha(0x120C22, 0.8f * a));
            for (int i = 0; i < 5; i++) {
                int color = neon ? STRIPES[2][i] : discs ? 0x8A8A96 : mix(m.color, 0xFFFFFF, 0.6f);
                w.tile(2.6f * i - 5.5f, 2.6f * i - 4.9f, 0, 1, 1, alpha(color, 0.85f * a));
            }
        });
        w.every(piano ? 0.6f : 0.45f, false, (n, p) -> {
            float beat = Math.max(0, wave(t + n * 0.12f, 2.1f)), k = w.stay(p) * (1 + 0.14f * beat);
            if (k < 0.03f) return;
            // the colors of the note block, from low to high
            int color = piano ? 0x2A2630 : neon ? STRIPES[2][n % 6] : m.style == 4 ? mix(m.color, 0xFFFFFF, 0.3f * (n % 3)) : hue(0.33f - n * 5 % 24 / 24f) | 0x303030;
            b.push().move((n * 5 % 7 - 3) * 1.6f, 4 + 2 * beat + 5 * p, 0);
            if (discs && n % 2 == 0) {
                // a disc rolls along
                b.move(0, -1.6f - 2 * beat - 5 * p, 0).turnY(90).turnZ(-t * 260).size(0.6f * k).bright(false);
                coin(b, 0x26262C, 0x3A3A42, color);
                b.bright(true);
            } else b.turnY(30 * wave(t + n, 0.4f)).turnZ(9 * wave(t + n * 0.3f, 0.8f)).size(k).thick(n % 3 == 0 ? NOTES : NOTE, 6, 0.9f, color);
            b.pop();
        });
        b.bright(false);
    }

    /** The keys of a piano lie across the way; the ones that are stepped on go down and light up. */
    private static void piano(Way w, float t) {
        Brush b = w.b;
        b.skin(SMOOTH);
        w.every(0.3f, true, (n, p) -> {
            float s = p * w.life, k = Math.min(1, s * 12) * (1 - smooth(part(p, 0.7f, 1))), down = 1 - part(s, 0.08f, 0.3f);
            if (k < 0.03f) return;
            b.bright(down > 0).push().move(0, 1.4f * k - 1.5f - 0.7f * down, 0);
            b.on(0, 0, 0, 14, 1.6f, 4.5f, mix(0xF4F2EC, hue(n * 0.13f), 0.75f * down));
            b.bright(false);
            // black keys in groups of two and three
            int key = Math.floorMod(n, 7);
            if (key != 2 && key != 6) b.on(3, 0.6f, 2.4f, 8, 1.8f, 2.4f, 0x1C1920);
            b.pop();
        });
        b.bright(true).skin(GRAIN);
    }

    // ---------- void ----------

    /** Path, edge, and the small things above it. */
    private static final int[][] DARK = {{0x0B0418, 0x8A2BFF, 0xE08CFF}, {0x08080C, 0xFFFFFF, 0xFFFFFF}, {0x061C1C, 0x1FB89A, 0x7CF0C8}, {0x05080F, 0x2E6E62, 0x9CF0E0}};

    static void void_(Brush b, float t, Motion m, float life) {
        Way w = new Way(b, t, m, life, 9);
        boolean portal = m.style == 3, checked = m.style == 1;
        int[] c = m.style < DARK.length ? DARK[m.style] : new int[]{0x0A0A10, m.color, mix(m.color, 0xFFFFFF, 0.5f)};
        b.bright(true);
        w.tiles(0.25f, false, (n, p) -> {
            float k = out(p * life * 6) * (1 - smooth(part(p, 0.6f, 1))), l = Way.edge(n, 0, 3, 6, k), r = Way.edge(n, 1, 3, 6, k);
            if (l + r < 1) return;
            w.tile(-l, r, 0, 1, 0.5f, c[0]);
            w.tile(-l - 1, -l, 0, 1, 0.52f, c[1]);
            w.tile(r, r + 1, 0, 1, 0.52f, c[1]);
            if (checked) for (int i = -2; i < 2; i++) if ((i + n & 1) == 0 && 2 * i >= -l && 2 * i + 2 <= r) w.tile(2 * i, 2 * i + 2, 0, 1, 0.56f, c[1]);
            // stars deep down in the portal
            if (portal && !b.rough) for (int i = 0; i < 3; i++) {
                float x = Math.round(rnd(n * 3 + i, -5, 4)), z = rnd(n * 5 + i) * 0.75f;
                if (x >= -l && x + 1 <= r && fract(t * 0.8f + rnd(n * 7 + i)) < 0.8f) w.tile(x, x + 1, z, z + 0.25f, 0.56f, i == 0 ? 0xFFFFFF : i == 1 ? 0x5FD8C0 : 0xB06CF0);
            }
            if (b.rough || checked) return;
            b.light(true);
            for (int s = 0; s < 2; s++) w.strip(s == 0 ? -l - 1 : r + 1, 0.5f, s == 0 ? -l - 5 : r + 5, 0.5f, 0, 1, alpha(c[1], 0.4f * k), 0x01000000 | c[1]);
            b.light(false);
        });
        // eyes look out of the dark
        w.every(1.1f, false, (n, p) -> {
            boolean open = p > 0.1f && p < 0.66f && fract(t * 0.7f + rnd(n)) < 0.92f;
            if (open && !checked && !portal) for (int s = -1; s <= 1; s += 2) {
                b.push().move(s * 2, 0.62f, -1).turnX(-90).pic(DOT, 2.4f, 1, c[1]).pic(DOT, -0.5f, -0.5f, 1, 1, 0.05f, mix(c[2], 0xFFFFFF, 0.6f)).pop();
            }
        });
        w.every(0.2f, false, (n, p) -> {
            float a = n * 137.5f % 360 + 200 * p, r = 7 * (1 - p * 0.7f) * rnd(n, 0.5f, 1), s = 1.2f * hill(p);
            b.push().move(sin(a) * r, 1 + 11 * p * rnd(n + 4), cos(a) * r).cube(0, 0, 0, s, checked ? n % 2 == 0 ? 0xFFFFFF : 0x101014 : n % 3 == 0 ? c[2] : c[1]).pop();
        });
        b.bright(false);
    }
}
