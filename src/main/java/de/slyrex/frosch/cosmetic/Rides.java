package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.AuraKit.*;
import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The auras of version 5: things from a funfair that go around the player. */
final class Rides {
    private Rides() {
    }

    static void list() {
        Wardrobe.aura("train", "Toy train", Rides::train).style("Steam", 0xC8302C, 0x24242C).style("Minecarts", 0x8C8C98, 0xD8442E).style("Candy", 0xFF9CC8, 0xFFFFFF).style("Night train", 0x24407A, 0xFFD86A).style("Gold", 0xFFC93A, 0x7DF0F5)
                .style("Frog", 0x4CBB5A, 0xF2C84A).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("carousel", "Carousel", Rides::carousel).style("Horses", 0xF4EEE2, 0xD8343C).style("Unicorns", 0xFFFFFF, 0xF58AD0).style("Skeletons", 0xDCDCD2, 0x5FF0E8).style("Pigs", 0xF2A0A8, 0x7CC8FF).style("Gold", 0xFFC93A, 0xFFFFFF)
                .style("Night", 0x2C2440, 0xC07CFF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.aura("cards", "Playing cards", Rides::cards).style("Classic", 0xFFFFFF, 0xD8343C).style("Frog", 0x4CBB5A, 0xE8FFE0).style("Gold", 0x1C1A20, 0xFFC93A).style("Neon", 0x18122C, 0x5CF7FF).style("Magic", 0x5A3AA8, 0xFFE27A)
                .style("Ice", 0xD8F2FF, 0x3F9BE0).style("Theme", 0xFFFFFF, 0x4ADE80).fresh();
    }

    // ---------- train ----------

    private static final float TRACK = 15.5f, SPEED = 38;
    /** Main color, its light, dark metal, brass, lamp, smoke, wood of the track, rail. */
    private static final int[][] TRAINS = {{0xC8302C, 0xE8605A, 0x24242C, 0xF2B84A, 0xFFF0B0, 0xF2F2F6, 0x75542E, 0xB4B4BC}, {0x8C8C98, 0xB4B4C0, 0x4E4E58, 0x6E6E78, 0xFFB040, 0x8A8A92, 0x75542E, 0xB4B4BC}, {0xFF8FC0, 0xFFC4DE, 0xFFFFFF, 0x7CE0D0, 0xFFF6C8, 0xFFC8E6, 0xF6E4EC, 0xFFFFFF},
            {0x24407A, 0x4066B0, 0x12182C, 0xD8A840, 0xFFE27A, 0x5A6890, 0x3A3448, 0x8C94B0}, {0xF2B52E, 0xFFE07A, 0x8A5A10, 0xFFF3C0, 0xFFFFFF, 0xFFF0C0, 0x7A5226, 0xFFD25A}, {0x3FA850, 0x7CDC8A, 0x1C5A30, 0xF2C84A, 0xF6FFC8, 0xD8FFE0, 0x5E7A3A, 0xB4C8B0}};

    static int[] colors(Motion m) {
        int k = m.color;
        return m.style < TRAINS.length ? TRAINS[m.style] : new int[]{k, mix(k, 0xFFFFFF, 0.4f), mix(k, 0x101018, 0.75f), 0xF2C84A, 0xFFF6C8, 0xF2F2F6, 0x75542E, 0xB4B4BC};
    }

    static void train(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = colors(m);
        int ties = b.rough ? 12 : 24;
        b.skin(WOOD);
        for (int i = 0; i < ties; i++) at(b, 360f * i / ties, 0, TRACK).on(0, 0.1f, 0, 1.5f, 0.5f, 6.4f, i % 3 == 0 ? shade(c[6], 1.16f) : c[6]).pop();
        b.skin(SMOOTH).bright(kind == 3);
        for (int s = -1; s <= 1; s += 2) {
            float r = TRACK + s * 1.7f;
            b.disc(24, 1.05f, r - 0.3f, c[7], r + 0.3f, c[7]);
            if (!b.rough) b.tube(24, 0.6f, r + 0.3f, shade(c[7], 0.62f), 1.05f, r + 0.3f, shade(c[7], 0.8f));
        }
        b.bright(false);
        float a = t * SPEED;
        at(b, a, 1.05f, TRACK).turnY(90);
        engine(b, t, kind, c);
        b.pop();
        for (int i = 0; i < 3; i++) {
            at(b, a - 35 - i * 28, 1.05f, TRACK).turnY(90);
            wagon(b, t, kind, i, c);
            b.pop();
        }
        // the smoke stays where it came out and rises
        b.skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 3 : 6); i++) {
            float p = fract(t * 0.55f + i / 6f), old = b.fade(0.85f * (1 - p));
            at(b, a + 9 - SPEED * p * 1.8f, 7.2f + 9 * out(p), TRACK - 2 * p).turnY(i * 40 + 60 * p).cube(0, 0, 0, 1.1f + 2 * p, c[5]).pop();
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    /** The turning wheels on both sides of a car, and the rod between them. */
    private static void wheels(Brush b, float t, float x, float r, int color, int hub, boolean rod, float... z) {
        float turn = t * SPEED * TRACK / r;
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            for (float at : z) {
                b.push().move(s * x, r, at).turnY(s * 90).turnZ(-s * turn);
                b.rect(-r, -r * 0.55f, 0, 2 * r, r * 1.1f, color).rect(-r * 0.55f, -r, 0.02f, r * 1.1f, 2 * r, color);
                if (!b.rough) b.rect(-r * 0.3f, -r * 0.3f, 0.05f, r * 0.6f, r * 0.6f, hub);
                b.pop();
            }
            if (rod && !b.rough) b.cube(s * (x + 0.15f), r + 0.45f * r * cos(turn), (z[0] + z[z.length - 1]) / 2 + 0.45f * r * sin(turn), 0.2f, 0.35f, z[0] - z[z.length - 1] + 0.6f, hub);
        }
    }

    private static final String[] PANE = {"aa", "aa"}, FURNACE = {"bbbbbb", "bbaabb", "baaaab", "bbbbbb"};

    /** An engine that drives to +z, about 9 long and 6 high; also the big one that runs over the losers. */
    static void engine(Brush b, float t, int kind, int[] c) {
        if (kind == 1) {
            cart(b, t, c);
            b.skin(GRAIN).on(0, 1.9f, 0, 3, 3.4f, 4, 0x6E6E74).bright(true).pixels(FURNACE, -1.2f, 2.9f, 2.02f, 0.4f, 0, 0xFFB040, 0x3A3A40).bright(false).skin(METAL).on(0, 5.2f, -0.6f, 1.3f, 1.5f, 1.3f, 0x4E4E58);
            return;
        }
        b.skin(METAL).on(0, 0.9f, -0.1f, 3, 0.7f, 9, c[2]);
        b.on(0, 1.6f, 1.2f, 2.7f, 2.7f, 5, c[0]).on(0, 1.5f, 3.7f, 3.1f, 3.1f, 0.9f, c[2]);
        b.on(0, 4.2f, 3.1f, 1, 1.5f, 1, c[2]).on(0, 5.5f, 3.1f, 1.7f, 0.6f, 1.7f, c[3]);
        b.skin(SMOOTH).on(0, 1.6f, -2.7f, 3.5f, 4, 3, c[0]).on(0, 5.6f, -2.7f, 4.3f, 0.5f, 3.9f, c[2]);
        b.bright(true).cube(0, 3, 4.25f, 1.1f, 1.1f, 0.3f, c[4]).bright(false);
        wheels(b, t, 1.62f, 1, c[2], c[3], true, 2.6f, 0.4f, -2.6f);
        if (!b.rough) {
            b.skin(METAL).on(0, 1.55f, 2, 2.86f, 2.86f, 0.4f, c[3]).on(0, 1.55f, 0, 2.86f, 2.86f, 0.4f, c[3]).on(0, 4.2f, 1, 1.2f, 0.9f, 1.2f, c[3]).skin(SMOOTH);
            for (int s = -1; s <= 1; s += 2) b.push().turnY(s * 90).bright(true).pixels(PANE, s * 2.7f - 0.7f, 3.4f, 1.78f, 0.7f, 0, c[4]).bright(false).rect(s * 2.7f - 1.5f, 2.3f, 1.77f, 3, 0.35f, c[3]).pop();
            // the shovel in front
            b.push().move(0, 0.3f, 4.6f).turnX(-24);
            for (int i = -1; i <= 1; i++) b.push().turnY(i * 24).box(i * 1.1f - 0.45f, 0, -0.2f, 0.9f, 1.5f, 0.3f, c[3]).pop();
            b.pop();
        }
        if (kind == 5) for (int s = -1; s <= 1; s += 2) b.on(s * 0.95f, 4.2f, 2.1f, 1.3f, 1.3f, 1.1f, c[1]).pixels(EYE, s * 0.95f - 0.45f, 4.4f, 2.68f, 0.3f, 0, 0xFFFFFF, 0x101410);
        if (kind == 2) for (int i = 0; i < 3 && !b.rough; i++) b.on(0, 5.55f, -1.4f - i * 1.3f, 4.34f, 0.6f, 0.6f, 0xFF5C98);
    }

    private static final String[] EYE = {"aaa", "aba", "aaa"};

    /** A minecart without its load. */
    private static void cart(Brush b, float t, int[] c) {
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) b.on(s * 1.75f, 0.7f, 0, 0.5f, 2.6f, 6, c[0]).on(0, 0.7f, s * 2.75f, 3, 2.6f, 0.5f, c[1]);
        b.on(0, 0.7f, 0, 3, 0.5f, 5, c[2]);
        wheels(b, t, 1.7f, 0.75f, 0x2E2E36, c[1], false, 1.8f, -1.8f);
    }

    /** The cars behind the engine; every train has its own three. */
    static void wagon(Brush b, float t, int kind, int i, int[] c) {
        float hop = 0.12f * Math.abs(wave(t + i * 0.3f, 3));
        if (kind == 1) {
            cart(b, t, c);
            b.move(0, hop, 0).skin(GRAIN);
            if (i == 0) b.on(0, 1.3f, 0, 2.8f, 2.8f, 4, 0xA8742E).on(0, 3.9f, 0, 3, 0.9f, 4.2f, 0xC08A3C).cube(0, 3.8f, 2.15f, 0.7f, 1, 0.3f, 0xE8E8EE);
            else if (i == 1) {
                boolean flash = fract(t * 1.4f) < 0.2f;
                b.bright(flash).on(0, 1.3f, 0, 2.9f, 3.4f, 4, flash ? 0xFFFFFF : 0xD8442E).on(0, 2.4f, 0, 2.96f, 1.1f, 4.06f, 0xF4F4F0).bright(false);
            } else b.push().move(0, 1.4f, 0).size(1 - hop, 1 + hop * 2, 1 - hop).on(0, 0, 0, 2.8f, 2.8f, 2.8f, 0xE07CC05A).on(0, 0.6f, 0, 1.7f, 1.7f, 1.7f, 0x4F9A3A).pixels(SLIME, -0.9f, 0.7f, 1.45f, 0.36f, 0, 0x16301A).pop();
            return;
        }
        b.skin(METAL).on(0, 0.9f, 0, 3, 0.6f, 6.6f, c[2]).on(0, 1.1f, 3.6f, 0.5f, 0.3f, 1.2f, c[2]);
        wheels(b, t, 1.6f, 0.8f, c[2], c[3], false, 2, -2);
        boolean seats = kind == 3 || (kind == 0 || kind == 6) && i == 2;
        if (seats) {
            b.skin(SMOOTH).on(0, 1.5f, 0, 3.4f, 3.3f, 6.4f, c[0]).on(0, 4.8f, 0, 3.9f, 0.5f, 7, c[2]);
            if (!b.rough) for (int s = -1; s <= 1; s += 2) {
                b.push().turnY(s * 90).rect(-3.2f, 1.9f, 1.72f, 6.4f, 0.35f, c[3]).bright(true);
                for (int w = 0; w < 3; w++) b.rect(-2.6f + w * 1.9f, 2.8f, 1.72f, 1.4f, 1.4f, fract(t * 0.05f + rnd(i * 7 + w)) < 0.2f ? shade(c[4], 0.5f) : c[4]);
                b.bright(false).pop();
            }
            return;
        }
        b.skin(kind == 2 || kind == 4 ? METAL : WOOD).on(0, 1.5f, 0, 3.4f, 1.5f, 6.2f, kind == 0 && i == 0 ? c[2] : c[0]);
        if (!b.rough) b.on(0, 2.75f, 0, 3.6f, 0.35f, 6.4f, c[3]);
        b.move(0, 3 + hop, 0);
        switch (kind) {
            case 2 -> {
                if (i == 0) for (int n = -1; n <= 1; n++) b.skin(SMOOTH).on(0, 0, n * 1.9f, 0.3f, 2, 0.3f, 0xFFFFFF).cube(0, 2.4f, n * 1.9f, 0.7f, 1.7f, 1.7f, CANDY[n + 1]).cube(0, 2.4f, n * 1.9f, 0.76f, 0.7f, 0.7f, 0xFFFFFF);
                else if (i == 1) b.skin(GRAIN).on(0, 0, 0, 3, 1, 4.6f, 0xE8B070).on(0, 1, 0, 3, 0.8f, 4.6f, 0xFFFFFF).on(0, 1.8f, 0, 3.1f, 0.6f, 4.7f, 0xFF5C98).skin(SMOOTH).cube(0, 2.9f, -1.2f, 1, 0xE0243C).cube(0, 2.9f, 1.2f, 1, 0xE0243C);
                else for (int n = 0; n < 5; n++) b.push().move(-0.7f + 1.4f * (n % 2), 0.4f + 0.5f * (n / 4), -2 + n).turnY(n * 50).skin(SMOOTH).cube(0, 0, 0, 1.3f, CANDY[n % 3 == 0 ? 2 : n % 3]).pop();
            }
            case 4 -> {
                b.skin(METAL);
                if (i == 0) for (int n = 0; n < 5; n++) b.taper(n < 3 ? -1 + n : n == 3 ? -0.5f : 0.5f, n < 3 ? 0 : 0.8f, 0, 0.95f, 4, 0.75f, 0.7f, 3.6f, 0xFFD84A);
                else for (int n = 0; n < 4; n++) Props.crystal(b, -0.6f + 1.2f * (n % 2), 0, -2 + 1.3f * n, 1.2f, 2.4f - 0.4f * (n % 3), 12, n * 100, i == 1 ? 0x5FE8F0 : 0x3FE07A, 0xFFFFFF);
                if (!b.rough) for (int n = 0; n < 2; n++) Props.glint(b, 1 - 2 * n, 2.4f, 1.6f - 3 * n, 2.6f, t, n + i * 5 + 40, 0xFFFFFF);
            }
            case 5 -> {
                if (i == 1) {
                    // a pond with a lily for the way
                    b.skin(SMOOTH).on(0, -0.2f, 0, 2.8f, 0.4f, 5.6f, 0x5CB8E8).on(0.3f, 0.2f, -1.2f, 2, 0.15f, 2, 0x2E8F45).on(-0.4f, 0.2f, 1.4f, 1.7f, 0.15f, 1.7f, 0x3FA850).on(-0.4f, 0.3f, 1.4f, 0.9f, 0.8f, 0.9f, 0xFFB0D4).on(-0.4f, 0.5f, 1.4f, 0.4f, 0.8f, 0.4f, 0xFFE27A);
                    break;
                }
                b.push().size(0.42f, 0.42f + hop, 0.42f);
                Props.frog(b, t + i * 0.7f, i + 11, hill(part(fract(t * 0.21f + i * 0.33f), 0.8f, 0.9f)));
                b.pop();
            }
            default -> {
                if (i == 0) for (int n = 0; n < 5; n++) b.skin(GRAIN).push().move(-0.7f + 1.4f * (n % 2), 0, -2.2f + n * 1.1f).turnY(n * 35).on(0, -0.2f, 0, 1.6f, 1.1f + 0.4f * (n % 3), 1.6f, n % 2 == 0 ? 0x26262C : 0x3A3A44).pop();
                else for (int n = 0; n < 3; n++) b.skin(WOOD).push().move(n < 2 ? -0.75f + 1.5f * n : 0, n < 2 ? 0 : 1.3f, 0).on(0, 0, 0, 1.4f, 1.35f, 5.6f, 0x7A5630).on(0, 0.2f, 0, 0.9f, 0.95f, 5.66f, 0xD8B47A).pop();
            }
        }
        b.skin(GRAIN);
    }

    private static final int[] CANDY = {0xFF5C98, 0x7CE0D0, 0xFFE27A};
    private static final String[] SLIME = {"aa.aa", "aa.aa", ".....", "..aa."};

    // ---------- carousel ----------

    /** Coat, its light, mane, boards 1 and 2, rim, pole, lamps. */
    private static final int[][] FAIR = {{0xEFE8DA, 0xFFFFFF, 0xC89A5A, 0xE8D8B8, 0xC8343C, 0xF2B84A, 0xF2C860, 0xFFE9A0}, {0xF4F2F8, 0xFFFFFF, 0xF58AD0, 0xE8D8FF, 0xFFC4E4, 0xF7E08A, 0xFFFFFF, 0xFFD0F0}, {0xC8C8BC, 0xE8E8DE, 0x3A3A40, 0x34343C, 0x22222A, 0x4A4A58, 0x8C8C98, 0x5FF0E8},
            {0xEE9AA2, 0xF8BCC2, 0xD87A86, 0xBFE4FF, 0x5CB0F0, 0xFFFFFF, 0xF2C860, 0xFFE9A0}, {0xF2B52E, 0xFFE07A, 0xFFF6D8, 0xFFF3D0, 0xE0A020, 0xFFD25A, 0xFFFFFF, 0xFFF6C8}, {0x2C2440, 0x453A66, 0xC07CFF, 0x1C1830, 0x3A2E62, 0x8A5CE0, 0xB49CFF, 0xD8A8FF}};
    private static final int[] SADDLES = {0xD8343C, 0x3F78D8, 0x3FAE5C, 0xF2A62E, 0x9A4FC8}, PASTEL = {0xFF9CB8, 0xFFD08A, 0xFFF29A, 0xA8F0B0, 0xA0D0FF};

    static void carousel(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color, n = b.rough ? 5 : 15;
        int[] c = kind < FAIR.length ? FAIR[kind] : new int[]{0xF4F2EE, 0xFFFFFF, k, mix(k, 0xFFFFFF, 0.75f), k, 0xF2C860, 0xF2C860, mix(k, 0xFFFFFF, 0.6f)};
        b.push().turnY(t * 24);
        // the floor out of boards, with lamps at its edge
        b.skin(WOOD);
        for (int i = 0; i < n; i++) {
            float a = 360f * i / n, e = 360f * (i + 1) / n, r = 9.5f, o = 20.5f;
            int color = c[3 + i % 2];
            b.quad(sin(a) * r, 1.2f, cos(a) * r, shade(color, 0.86f), sin(a) * o, 1.2f, cos(a) * o, color, sin(e) * o, 1.2f, cos(e) * o, color, sin(e) * r, 1.2f, cos(e) * r, shade(color, 0.86f));
            b.quad(sin(a) * o, 0.1f, cos(a) * o, shade(c[5], 0.7f), sin(e) * o, 0.1f, cos(e) * o, shade(c[5], 0.7f), sin(e) * o, 1.2f, cos(e) * o, c[5], sin(a) * o, 1.2f, cos(a) * o, c[5]);
            if (b.rough) continue;
            boolean on = (i + (int) (t * 3)) % 3 != 0;
            b.skin(SMOOTH).bright(on);
            at(b, a, 1.2f, 20).on(0, 0, 0, 0.8f, 0.8f, 0.8f, on ? c[7] : shade(c[7], 0.5f)).pop();
            b.bright(false).skin(WOOD);
        }
        for (int i = 0; i < 5; i++) {
            float up = 6.3f + 2 * wave(t + i * 0.9f, 0.36f);
            at(b, i * 72, 1.2f, 15);
            b.skin(METAL).on(0, 0, 0, 0.7f, 16.5f, 0.7f, c[6]);
            if (!b.rough) for (int s = 0; s < 3; s++) b.on(0, 1.5f + s * 6.2f, 0, 0.95f, 1.1f, 0.95f, c[4]);
            b.bright(true).on(0, 16.4f, 0, 1.4f, 1.4f, 1.4f, c[7]).bright(false).push().move(0, up, 0).turnY(90).turnX(-6 * wave(t + i * 0.9f + 0.6f, 0.36f));
            int saddle = kind == 6 ? k : kind == 4 ? 0xFFFFFF : kind == 2 ? 0x3FC8C8 : kind == 5 ? 0x7A4CC8 : SADDLES[i];
            if (kind == 3) pig(b, t, i, c, saddle);
            else horse(b, t, i, kind, kind == 0 && i % 2 == 1 ? new int[]{0x8A5C3A, 0xA8764E, 0x3A2A20} : kind == 1 ? new int[]{c[0], c[1], PASTEL[i]} : c, saddle);
            b.pop().pop();
            // little flags from one pole to the next one
            if (b.rough) continue;
            float x = 15 * sin(i * 72), z = 15 * cos(i * 72), x1 = 15 * sin(i * 72 + 72), z1 = 15 * cos(i * 72 + 72);
            for (int f = 0; f < 4; f++) {
                float p = f / 4f, q = p + 0.25f, y = 17.2f - 6 * p * (1 - p), y1 = 17.2f - 6 * q * (1 - q), mid = (p + q) / 2;
                int color = kind == 1 ? PASTEL[(i + f) % 5] : f % 2 == 0 ? c[4] : kind == 2 || kind == 5 ? c[7] : c[5];
                float ax = lerp(x, x1, p), az = lerp(z, z1, p), bx = lerp(x, x1, q), bz = lerp(z, z1, q), cx = lerp(x, x1, mid), cz = lerp(z, z1, mid), y2 = (y + y1) / 2 - 2.2f;
                b.skin(SMOOTH).quad(ax, y, az, color, bx, y1, bz, color, cx, y2, cz, color, cx, y2, cz, color);
            }
        }
        b.pop().skin(GRAIN);
        pool(b, 23, c[7], 0.22f);
    }

    /** A wooden horse that gallops to +z, its middle is at 0. */
    private static void horse(Brush b, float t, int i, int kind, int[] c, int saddle) {
        b.skin(kind == 4 ? METAL : FUR);
        if (kind == 2) {
            // ribs
            b.cube(0, 0.8f, 0, 1, 1, 5, c[0]);
            for (int r = 0; r < 3; r++) b.cube(0, -0.2f, 1.6f - r * 1.3f, 2.2f, 2.2f, 0.6f, r % 2 == 0 ? c[0] : c[1]);
        } else b.cube(0, 0, 0, 2.5f, 2.7f, 5.4f, c[0]);
        for (int s = -1; s <= 1; s += 2) for (int f = -1; f <= 1; f += 2) {
            b.push().move(s * 0.8f, -1, f * 2.1f).turnX(f > 0 ? -52 + s * 10 : 44 + s * 8).box(-0.42f, -3.2f, -0.42f, 0.85f, 3.2f, 0.85f, c[0]).pop();
        }
        b.push().move(0, 0.6f, 2.1f).turnX(30).box(-0.75f, 0, -0.9f, 1.5f, 3.6f, 1.7f, c[0]).skin(FUR).box(-0.3f, 0.4f, -1.6f, 0.6f, 3.8f, 0.9f, c[2]);
        b.move(0, 3.1f, 0).turnX(14).skin(kind == 4 ? METAL : FUR).box(-0.7f, -0.5f, -0.8f, 1.4f, 1.6f, 3.5f, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s * 0.45f - 0.2f, 1, -0.6f, 0.4f, 0.8f, 0.4f, c[0]);
            if (!b.rough) b.bright(kind == 2 || kind == 5).push().turnY(s * 90).rect(s > 0 ? -0.9f : 0.4f, 0.4f, 0.72f, 0.5f, 0.5f, kind == 2 ? 0x5FF0E8 : kind == 5 ? 0xE0B0FF : 0x14121A).pop().bright(false);
        }
        if (kind == 1) b.taper(0, 1, 0.6f, 0.6f, 0.6f, 2.6f, 0.1f, 0.1f, 0xFFE07A);
        b.pop();
        b.push().move(0, 0.9f, -2.6f).turnX(-138 + 10 * wave(t + i, 0.5f)).box(-0.4f, 0, -0.4f, 0.8f, 3, 0.8f, c[2]).pop();
        b.skin(SMOOTH).cube(0, 0.12f, -0.1f, 2.7f, 2.9f, 1.9f, saddle);
        if (!b.rough) b.cube(0, 1.75f, -0.9f, 1.8f, 0.7f, 0.5f, mix(saddle, 0, 0.3f)).cube(0, 0.2f, 1.6f, 2.66f, 2.6f, 0.4f, mix(saddle, 0xFFFFFF, 0.5f));
    }

    private static final String[] NOSE = {"b..b"};

    /** A flying pig. */
    private static void pig(Brush b, float t, int i, int[] c, int saddle) {
        b.skin(GRAIN).cube(0, 0, -0.3f, 3.3f, 3, 4.8f, c[0]);
        for (int s = -1; s <= 1; s += 2) {
            for (int f = -1; f <= 1; f += 2) b.push().move(s * 1, -1.3f, f * 1.6f - 0.2f).turnX(f > 0 ? -44 : 40).box(-0.5f, -1.7f, -0.5f, 1, 1.8f, 1, c[0]).pop();
            // small wings
            b.push().move(s * 1.7f, 0.9f, -0.4f).turnZ(s * (26 + 30 * wave(t + i * 0.3f, 1.6f))).skin(SMOOTH).box(s > 0 ? 0 : -2.8f, 0, -0.9f, 2.8f, 0.35f, 1.8f, 0xFFFFFF).box(s > 0 ? 1.4f : -3.4f, 0.02f, -1.5f, 2, 0.3f, 1.4f, 0xE4F0FF).skin(GRAIN).pop();
            b.box(s * 1.1f - 0.4f, 1.6f, 2.6f, 0.8f, 0.8f, 0.4f, c[2]);
            if (!b.rough) b.rect(s * 0.95f - 0.35f, 0.6f, 4.03f, 0.35f, 0.5f, 0x14121A).rect(s * 0.95f, 0.6f, 4.03f, 0.35f, 0.5f, 0xFFFFFF);
        }
        b.cube(0, 0.3f, 2.8f, 3, 2.8f, 2.4f, c[0]).cube(0, -0.1f, 4.2f, 1.5f, 1.1f, 0.6f, c[1]);
        if (!b.rough) b.pixels(NOSE, -0.6f, -0.25f, 4.52f, 0.3f, 0, 0, 0xB85A68).push().move(0, 0.8f, -2.8f).turnZ(20 * wave(t, 1)).cube(0, 0, 0, 0.9f, 0.9f, 0.4f, c[2]).pop();
        b.skin(SMOOTH).cube(0, 0.1f, -0.5f, 3.5f, 3.1f, 1.8f, saddle);
    }

    // ---------- cards ----------

    /** Front, back, its pattern, red signs, black signs, chips 1 and 2. */
    private static final int[][] DECKS = {{0xFAF8F2, 0xC8303A, 0xFFE4D8, 0xD8343C, 0x1E1E28, 0xD8343C, 0x2E5FC0}, {0xF2FFEC, 0x3FA850, 0xC8FFC0, 0xF0508A, 0x1E7A3A, 0x4CBB5A, 0xF2C84A}, {0x1C1A20, 0x14121A, 0xFFC93A, 0xFFC93A, 0xFFE79A, 0xFFC93A, 0x2A2630}, {0x18122C, 0x0E0A1E, 0x5CF7FF, 0xFF5CD8, 0x5CF7FF, 0xFF5CD8, 0x5CF7FF},
            {0xF0E6FF, 0x4A2E96, 0xFFE27A, 0xB04CE0, 0x3A2A7A, 0x7A4CD8, 0xFFE27A}, {0xF4FCFF, 0x3F8AD8, 0xD8F4FF, 0x5CC0F0, 0x2A5AA0, 0x8CD8FF, 0xFFFFFF}};
    private static final String[][] SUITS = {{".a.a.", "aaaaa", "aaaaa", ".aaa.", "..a.."}, {"..b..", ".bbb.", "bbbbb", "b.b.b", ".bbb."}, {"..a..", ".aaa.", "aaaaa", ".aaa.", "..a.."}, {".bbb.", ".bbb.", "bbbbb", "bb.bb", "..b.."}},
            RANKS = {{".a.", "a.a", "aaa", "a.a"}, {"a.a", "aa.", "aa.", "a.a"}, {".aa", "a.a", "a.a", ".aa"}, {"..a", "..a", "a.a", ".a."}, {"a.aaa", "a.a.a", "a.a.a", "a.aaa"}};
    private static final String[] LATTICE = {"a.a.a", ".a.a.", "a.a.a", ".a.a.", "a.a.a", ".a.a.", "a.a.a"}, FROGGY = {"aa.aa", "ab.ba", "aaaaa", "acaca", "aaaaa", ".aaa.", "....."}, MOON = {"..aaa", ".aa..", "aa...", "aa..a", "aa...", ".aa..", "..aaa"};

    static void cards(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < DECKS.length ? DECKS[kind] : new int[]{0xFAF8F2, k, mix(k, 0xFFFFFF, 0.7f), k, 0x1E1E28, k, 0xFFFFFF};
        boolean shine = kind == 3;
        // six big ones around the player; a wave runs through them and turns one after the other
        for (int i = 0; i < 6; i++) {
            float flip = smooth(part(fract(t * 0.16f), 0.5f + i * 0.06f, 0.62f + i * 0.06f)) + smooth(part(fract(t * 0.16f), 0.04f + i * 0.06f, 0.16f + i * 0.06f));
            at(b, t * 30 + i * 60, 13 + 1.4f * wave(t + i * 0.7f, 0.3f), 15.5f).turnZ(9 * wave(t + i, 0.23f)).turnY(180 * flip).size(1.05f);
            card(b, c, i, kind, shine);
            b.pop();
        }
        // four small ones above them go the other way
        for (int i = 0; i < 4; i++) {
            at(b, -t * 42 + i * 90, 24 + 1.2f * wave(t + i, 0.4f), 12.5f).turnZ(20).turnY(t * 100 + i * 70).size(0.7f);
            card(b, c, i + 6, kind, shine);
            b.pop();
        }
        // piles of chips and two dice
        for (int i = 0; i < 3 && !b.rough; i++) {
            at(b, i * 120 + 45, 0, 17 + 2 * rnd(i + 3));
            int high = 2 + i % 2;
            for (int n = 0; n < high; n++) {
                int color = (n + i) % 2 == 0 ? c[5] : c[6], edge = mix(color, (n + i) % 2 == 0 || kind != 6 ? 0xFFFFFF : c[5], 0.8f);
                b.skin(SMOOTH).bright(shine).push().move(0.3f * wave(n * 3 + i, 1), n * 0.95f, 0).turnY(n * 30);
                b.on(0, 0, 0, 4.6f, 0.9f, 2.8f, color).on(0, 0.01f, 0, 2.8f, 0.9f, 4.6f, color).on(0, 0.15f, 0, 4.7f, 0.6f, 1, edge).on(0, 0.15f, 0, 1, 0.6f, 4.7f, edge);
                if (n == high - 1) b.on(0, 0.4f, 0, 1.8f, 0.56f, 1.8f, edge);
                b.pop();
            }
            b.bright(false).pop();
        }
        for (int i = 0; i < 2; i++) {
            float p = fract(t * 0.3f + i * 0.5f), y = 2.2f + 9 * hill(p);
            at(b, t * 30 + 30 + i * 180, y, 15.5f).turnY(t * 60).turnX(p * 360).turnZ(p * 180);
            die(b, c[0], kind == 3 || kind == 2 ? c[3] : i == 0 ? c[3] : c[4], shine);
            b.pop();
        }
        for (int i = 0; i < 5 && !b.rough; i++) Props.glint(b, 17 * sin(i * 72 + t * 30), 8 + 3 * i, 17 * cos(i * 72 + t * 30), 3.4f, t, i + 300, mix(c[2], 0xFFFFFF, 0.5f));
        b.skin(GRAIN);
        pool(b, 21, shine ? c[2] : c[5], shine ? 0.45f : 0.24f);
    }

    /** One card around its middle, 5 wide and 7 high; the front looks to +z. */
    private static void card(Brush b, int[] c, int i, int kind, boolean shine) {
        b.skin(SMOOTH).bright(shine).cube(0, 0, 0, 5, 7, 0.16f, c[0]);
        String[] suit = SUITS[i % 4], rank = RANKS[i % 5];
        int red = c[3], black = c[4], sign = i % 2 == 0 ? red : black;
        b.bright(true).pixels(suit, -1.5f, -1.5f, 0.1f, 0.6f, 0, red, black);
        if (!b.rough) for (int s = 0; s < 2; s++) b.pixels(rank, -2.25f, 1.9f, 0.1f, 0.3f, 0, sign).turnZ(180);
        // the back
        b.bright(shine).turnY(180).rect(-2.2f, -3.2f, 0.1f, 4.4f, 6.4f, c[1]);
        if (!b.rough) b.bright(true).pixels(kind == 1 ? FROGGY : kind == 4 ? MOON : LATTICE, -1.5f, -2.1f, 0.13f, 0.6f, 0, kind == 1 ? 0x8CF09A : c[2], 0x10281A, 0xFF9CB4);
        b.bright(false);
    }

    private static final String[][] PIPS = {{"...", ".a.", "..."}, {"a..", "...", "..a"}, {"a..", ".a.", "..a"}, {"a.a", "...", "a.a"}, {"a.a", ".a.", "a.a"}, {"a.a", "a.a", "a.a"}};

    private static void die(Brush b, int color, int sign, boolean shine) {
        b.skin(SMOOTH).bright(shine).cube(0, 0, 0, 3, color).bright(true);
        // opposite sides are always seven
        for (int i = 0; i < 4 && !b.rough; i++) b.pixels(PIPS[new int[]{0, 1, 5, 4}[i]], -1.05f, -1.05f, 1.52f, 0.7f, 0, sign).turnY(90);
        if (!b.rough) b.turnX(90).pixels(PIPS[2], -1.05f, -1.05f, 1.52f, 0.7f, 0, sign).turnX(180).pixels(PIPS[3], -1.05f, -1.05f, 1.52f, 0.7f, 0, sign);
        b.bright(false);
    }
}
