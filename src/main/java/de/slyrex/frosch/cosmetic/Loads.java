package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Things for the back that came with version 5. The back of the body is at z = -2, the shoulders are at y = 0. */
final class Loads {
    private Loads() {
    }

    static void list() {
        Wardrobe.back("windup", "Wind-up key", Loads::windup).style("Brass", 0xE2B04A, 0x8A5A1E).style("Silver", 0xD0D8E4, 0x6E7A8C).style("Copper", 0xE58355, 0x4FAF8E).style("Pink toy", 0xFF8CC0, 0xFFFFFF).style("Heart", 0xF0405A, 0xFFD6DC)
                .style("Frog", 0x4ADE80, 0x1F7A44).style("Theme", 0x4ADE80).fresh();
        Wardrobe.back("fishtank", "Fish tank", Loads::fishtank).style("Goldfish", 0xFF8A2A, 0x58C8F0).style("Reef", 0xFFD43A, 0x3E7CF0).style("Axolotl", 0xFFB3D0, 0x7ADCE8).style("Jellyfish", 0xB07CFF, 0x1E2C6A).style("Lava", 0xFF6A1E, 0x5A1408)
                .style("Pond", 0x7CC46A, 0x4C8A5A).fresh();
        Wardrobe.back("quiver", "Quiver", Loads::quiver).style("Arrows", 0x8A5632, 0xF4F4F4).style("Spectral", 0xE8B830, 0xFFF6B0).style("Fire", 0x5A2A20, 0xFF8A1E).style("Frost", 0x5F8FC0, 0xDDF8FF).style("Rockets", 0xE0343C, 0xFFFFFF)
                .style("Elf", 0x3F8A4A, 0xF0D890).style("Theme", 0x4ADE80).fresh();
    }

    // ---------- wind-up key ----------

    private static final String[] BOW = {".aaa...aaa.", "aa.aa.aa.aa", "a...aaa...a", "a...aaa...a", "aa.aa.aa.aa", ".aaa...aaa."}, HEARTS = {".aa..aa.", "aaaaaaaa", "aa.aa.aa", "aa....aa", ".aa..aa.", "..aaaa..", "...aa..."},
            FROGS = {"aaa...aaa", "aba...aba", "aaaaaaaaa", "aaaaaaaaa", "abaaaaaba", "aabbbbbaa", ".aaaaaaa."};

    /** The wearer is a toy: the key turns slowly, gets faster in a run, and sometimes somebody winds it up again. */
    static void windup(Brush b, float t, Motion m) {
        int k = m.color, kind = m.style;
        // metal, its shade, its light, the plate on the back
        int[] c = m.palette(new int[]{0xE2B04A, 0xA8762A, 0xFFE08A, 0x8A5A1E}, new int[]{0xD0D8E4, 0x8C97A8, 0xFFFFFF, 0x5E6A7C}, new int[]{0xE58355, 0xA85A3A, 0xFFB890, 0x4FAF8E}, new int[]{0xFF8CC0, 0xD85C96, 0xFFD0E6, 0xFFFFFF}, new int[]{0xF0405A, 0xB4243C, 0xFF8C9C, 0xFFD6DC},
                new int[]{0x4ADE80, 0x2AA85A, 0x9CF5BC, 0x1F7A44}, new int[]{k, mix(k, 0, 0.3f), mix(k, 0xFFFFFF, 0.45f), mix(k, 0, 0.55f)});
        // forward with every step, and back a little; every few seconds two quick turns
        float p = fract(t * 0.09f), turn = m.beats * 170 + 14 * wave(m.beats, 1.6f) + 720 * smooth(part(p, 0.8f, 0.95f));
        b.push().move(0, -5.5f, -2).skin(METAL);
        b.box(-2.6f, -2.6f, -0.5f, 5.2f, 5.2f, 0.7f, c[3]).box(-1.9f, -1.9f, -0.9f, 3.8f, 3.8f, 0.6f, c[1]);
        if (!b.rough) for (int i = 0; i < 4; i++) b.push().turnZ(i * 90).box(1.75f, 1.75f, -0.75f, 0.6f, 0.6f, 0.4f, c[2]).pop();
        b.turnZ(turn).size(1.3f).box(-0.7f, -0.7f, -5.6f, 1.4f, 1.4f, 5, c[0]).box(-1, -1, -2.2f, 2, 2, 0.6f, c[2]);
        String[] rows = kind == 4 ? HEARTS : kind == 5 ? FROGS : BOW;
        float s = kind == 4 ? 1.25f : kind == 5 ? 1.1f : 1;
        b.push().move(0, 0, -6.3f).turnY(180).pixels(rows, -rows[0].length() * s / 2, -rows.length * s / 2, -0.75f, s, 1.5f, c[0], c[3]);
        b.pop();
        if (!b.rough && kind != 4 && kind != 5) b.box(-0.9f, -2.6f, -6.4f, 1.8f, 5.2f, 1.3f, c[2]);
        b.pop();
        // little stars while it is wound up
        float wound = part(p, 0.8f, 0.95f);
        if (wound > 0 && wound < 1 && !b.rough) for (int i = 0; i < 5; i++) {
            float a = i * 72 + wound * 90, r = 5 + 4 * wound, old = b.fade(1 - wound);
            b.bright(true).push().move(sin(a) * r, -5.5f + cos(a) * r, -7).pic(STAR, 2, 2, c[2]).pop().bright(false);
            b.unfade(old);
        }
        b.skin(GRAIN);
    }

    // ---------- fish tank ----------

    /** Water, its light, sand, plants, the ones that live there: body and stripe, frame. */
    private static final int[][] TANKS = {{0x58C8F0, 0xC8F4FF, 0xE8D49A, 0x4FB04A, 0xFF8A2A, 0xFFF0D8, 0x4A5668}, {0x3E9CF0, 0xBCE6FF, 0xF4E2B0, 0xF07AB0, 0xFFD43A, 0x2A52C8, 0x2E3644}, {0x7ADCE8, 0xE0FCFF, 0x9A8AA8, 0x5FA86A, 0xFFB3D0, 0xE0609A, 0x6E4A5A},
            {0x1E2C6A, 0x7C6CF0, 0x3A3460, 0x5A4AB0, 0xB07CFF, 0xF0DCFF, 0x15182C}, {0xD8400E, 0xFFC24A, 0x3A1A14, 0xFF8A2A, 0x4A2420, 0xFFB02A, 0x2A1C20}, {0x5FA87A, 0xD0F0C0, 0x7A6A48, 0x3F8A3A, 0x6CC05A, 0xD8F0A0, 0x5A4630}};

    /** Glass full of water with somebody in it. The water swings when its wearer turns. */
    static void fishtank(Brush b, float t, Motion m) {
        int kind = Math.floorMod(m.style, TANKS.length);
        int[] c = TANKS[kind];
        boolean lava = kind == 4, jelly = kind == 3;
        b.skin(WOOD).box(-4.15f, -10.2f, -2.35f, 8.3f, 1.1f, 4.7f, shade(c[6], 0.8f));
        for (int s = -1; s <= 1; s += 2) b.box(s * 2.7f - 0.6f, -9.2f, 1.95f, 1.2f, 9.5f, 0.45f, c[6]).box(s * 2.7f - 0.6f, 0, -2.6f, 1.2f, 0.3f, 4.6f, c[6]);
        b.push().move(0, -11, -5.3f).turnX(-2 * Math.max(0, m.swayZ));
        // frame and ground
        b.skin(METAL).on(0, 0, 0, 10, 1, 6, c[6]).on(0, 10.2f, 0, 10, 0.8f, 6, c[6]);
        for (int i = 0; i < 4; i++) b.box(i % 2 == 0 ? -5 : 4.4f, 0.8f, i < 2 ? -3 : 2.4f, 0.6f, 9.5f, 0.6f, c[6]);
        b.skin(GRAIN).on(0, 0.95f, 0, 9, 1, 5, c[2]);
        if (!b.rough) b.on(-2.6f, 1.9f, 0.3f, 2.6f, 0.5f, 2.4f, c[2]).on(3.1f, 1.9f, -0.8f, 1.6f, 1.1f, 1.4f, lava ? 0x5A2A1E : 0x8A8F9A);
        // plants bend with the water
        b.skin(SMOOTH).bright(jelly || lava);
        for (int i = 0; i < 4; i++) {
            float x = i < 2 ? -3.4f + i * 1.1f : 1.6f + (i - 2) * 1.3f, h = 1.5f + 0.6f * rnd(i + 5);
            b.push().move(x, 1.9f, i % 2 == 0 ? -1.2f : 0.9f);
            for (int k = 0; k < (i % 2 == 0 ? 3 : 2); k++) b.turnZ(5 * wave(t + i * 0.3f - k * 0.2f, 0.35f) + 6 * m.swayX).on(0, 0, 0, 0.8f - 0.12f * k, h, 0.5f, k % 2 == 0 ? c[3] : mix(c[3], 0xFFFFFF, 0.2f)).move(0, h - 0.05f, 0);
            b.pop();
        }
        b.bright(false);
        for (int i = 0; i < (jelly ? 2 : 3); i++) {
            // they swim in circles that are long and flat
            float a = t * (26 + 9 * i) * (i % 2 == 0 ? 1 : -1) + i * 130, x = 2.9f * sin(a), z = 1.2f * cos(a), y = 3.4f + i * 2.1f + 0.5f * wave(t + i, 0.3f);
            if (jelly) y = 4.4f + 2.6f * i * 0.6f + 0.9f * wave(t + i * 0.5f, 0.35f);
            b.push().move(jelly ? (i == 0 ? -2 : 2.2f) : x, y, jelly ? 0 : z).turnY(jelly ? 0 : a + (i % 2 == 0 ? 90 : -90));
            if (jelly) jellyfish(b, t + i * 0.7f, c[4], c[5]);
            else if (kind == 2) axolotl(b, t + i, i == 1 ? 0xF7D65A : c[4], i == 1 ? 0xD8963A : c[5]);
            else swimmer(b, t + i * 0.4f, kind == 1 && i == 1 ? 0xFF6B9C : c[4], c[5], kind == 5, lava);
            b.pop();
        }
        for (int i = 0; i < (b.rough ? 0 : 5); i++) {
            float p = fract(t * 0.4f + rnd(i));
            b.cube(-3.6f + 1.8f * i + 0.3f * wave(t + i, 0.9f), 2.4f + 6.6f * p, -0.6f + 0.5f * (i % 3), 0.3f + 0.3f * p, alpha(0xFFFFFF, 0.7f));
        }
        if (jelly || lava) b.glow(0, 5, 0, 16, c[4] == 0x4A2420 ? 0xFF7A1E : c[4], 0.35f);
        // the water, its surface and the light on the glass
        float tilt = 5 * m.swayX + 1.2f * wave(t, 0.45f);
        b.on(0, 1.9f, 0, 9.1f, 7.1f, 5.1f, alpha(c[0], lava ? 0.5f : 0.26f));
        b.push().move(0, 9, 0).turnZ(tilt).cube(0, 0, 0, 9, 0.25f, 5, alpha(c[1], 0.75f)).pop();
        b.bright(true);
        for (int side = 0; side < 2 && !b.rough; side++) Packs.behind(b, SHINE, side == 0 ? 2.9f : -2.6f, side == 0 ? 6.4f : 3.6f, -3.05f, 0.5f, alpha(0xFFFFFF, 0.6f));
        b.bright(false).pop().skin(GRAIN);
    }

    private static final String[] SHINE = {"...aa", "..aa.", ".aa..", "aa..."}, FIN = {"a..", "aa.", "aaa", "aa.", "a.."};

    /** A fish that swims to +z. The one of the pond is a tadpole, the one in the lava has a bright mouth. */
    private static void swimmer(Brush b, float t, int body, int stripe, boolean tadpole, boolean lava) {
        float tail = 24 * wave(t, 1.6f);
        b.skin(SCALES).bright(true).cube(0, 0, 0, 1.1f, tadpole ? 1.6f : 1.9f, tadpole ? 1.9f : 3, body).bright(false);
        b.skin(SMOOTH);
        if (!tadpole) b.cube(0, 0, 0.35f, 1.14f, 1.94f, 0.5f, stripe).on(0, 0.9f, -0.2f, 0.3f, 0.6f, 1.5f, body);
        b.push().move(0, 0, tadpole ? -0.8f : -1.3f).turnY(tail).box(-0.12f, tadpole ? -0.3f : -0.8f, tadpole ? -2 : -1.1f, 0.24f, tadpole ? 0.6f : 1.6f, tadpole ? 2 : 1.1f, tadpole ? body : stripe).pop();
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) b.cube(s * 0.58f, 0.25f, tadpole ? 0.5f : 1.05f, 0.08f, 0.45f, 0.45f, 0x0E1016);
        if (lava) b.bright(true).cube(0, -0.4f, 1.42f, 0.7f, 0.3f, 0.1f, 0xFFD23C).bright(false);
    }

    private static void axolotl(Brush b, float t, int body, int gills) {
        b.skin(SMOOTH).bright(true).cube(0, 0, -0.4f, 1.3f, 1.1f, 2.4f, body).cube(0, 0.1f, 1.3f, 1.9f, 1.3f, 1.4f, body).bright(false);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.9f, 0.4f, 0.9f).turnZ(-s * (30 + 12 * wave(t, 0.8f))).box(-0.12f, 0, -0.2f, 0.24f, 1.2f, 0.5f, gills).turnZ(-s * 40).box(-0.12f, 0, -0.2f, 0.24f, 1.1f, 0.5f, gills).pop();
            if (!b.rough) b.cube(s * 0.6f, 0.2f, 2.02f, 0.3f, 0.35f, 0.08f, 0x1A1018);
        }
        b.push().move(0, 0, -1.6f).turnY(20 * wave(t, 1.2f)).box(-0.12f, -0.6f, -1.5f, 0.24f, 1.3f, 1.6f, mix(body, gills, 0.4f)).pop();
    }

    private static void jellyfish(Brush b, float t, int body, int light) {
        float beat = 0.5f + 0.5f * wave(t, 0.8f), w = 2.4f + 0.5f * beat;
        b.skin(SMOOTH).bright(true).on(0, 0, 0, w, 0.8f, w, alpha(body, 0.85f)).on(0, 0.7f, 0, w * 0.7f, 0.6f, w * 0.7f, alpha(light, 0.9f));
        for (int i = 0; i < 4; i++) b.push().move((i % 2 - 0.5f) * w * 0.6f, 0, (i / 2 - 0.5f) * w * 0.6f).turnZ(9 * wave(t + i * 0.2f, 0.8f)).box(-0.14f, -2.4f + 0.5f * beat, -0.14f, 0.28f, 2.4f - 0.5f * beat, 0.28f, alpha(light, 0.8f)).pop();
        b.bright(false);
    }

    // ---------- quiver ----------

    /** Leather, its shade, metal, shafts, two colors of the feathers, tips. */
    private static final int[][] QUIVERS = {{0x8A5632, 0x633A20, 0xD79A3C, 0xB08A58, 0xF4F4F4, 0xD8DCE4}, {0x9A6A24, 0x6E4814, 0xFFE07A, 0xE8C050, 0xFFF6B0, 0xFFD43A}, {0x5A2A20, 0x3A1812, 0xE07A2A, 0x5E3A28, 0xFF8A1E, 0xFFD23C}, {0x5F8FC0, 0x426A94, 0xE8F4FF, 0x9CC4E4, 0xDDF8FF, 0x7CD0F4},
            {0x4A4E5C, 0x333642, 0xC8D0DC, 0xE8E0D0, 0xE0343C, 0x3E7CF0}, {0x3F8A4A, 0x2A6034, 0xE8D08A, 0xC8A868, 0xF0D890, 0x7CC46A}};
    private static final String[] VANE = {".a", "ab", "ab", "ab", "a."};

    /** Arrows over the shoulder, and the bow on top of them. They rattle in a run. */
    static void quiver(Brush b, float t, Motion m) {
        int k = m.color, kind = m.style;
        int[] c = kind < 6 ? m.palette(QUIVERS) : new int[]{mix(k, 0, 0.45f), mix(k, 0, 0.62f), 0xE2B04A, 0xB08A58, k, mix(k, 0xFFFFFF, 0.6f)};
        boolean rockets = kind == 4;
        // the belt across the chest
        b.push().move(0, -5.5f, 0).turnZ(-38).skin(WOOD).box(-6.1f, -0.7f, 2, 12.2f, 1.4f, 0.45f, c[0]).box(-6.1f, -0.7f, -2.45f, 12.2f, 1.4f, 0.45f, c[0]).skin(METAL).box(-0.9f, -1, 2.2f, 1.8f, 2, 0.5f, c[2]).pop();
        b.push().move(0.6f, -6.2f, -3.9f).turnZ(-30).turnX(-3 - 5 * Math.max(0, m.swayZ));
        b.skin(WOOD).box(-1.9f, -6, -1.6f, 3.8f, 10.5f, 3.2f, c[0]).box(-1.7f, -6.5f, -1.4f, 3.4f, 0.8f, 2.8f, c[1]);
        b.skin(METAL).box(-2.1f, 3.6f, -1.8f, 4.2f, 1, 3.6f, c[2]).box(-2.05f, -5, -1.75f, 4.1f, 0.7f, 3.5f, c[2]);
        if (!b.rough) b.skin(WOOD).box(-0.9f, -3.6f, -1.95f, 1.8f, 6, 0.4f, c[1]).skin(METAL).box(-0.5f, -1.2f, -2.1f, 1, 1.4f, 0.3f, c[2]);
        for (int i = 0; i < 6; i++) {
            float x = -1.1f + (i % 3) * 1.1f, z = i < 3 ? -0.6f : 0.7f, jump = m.speed * 0.7f * Math.abs(wave(t + rnd(i) * 0.4f, 2.2f)), h = 2.4f + 1.6f * rnd(i + 3) + jump;
            b.push().move(x, 4.4f, z).turnZ((1 - i % 3) * 5).turnX((i < 3 ? -1 : 1) * 3).turnY(i * 25);
            if (rockets) {
                int paper = i % 2 == 0 ? c[4] : c[5];
                b.skin(SMOOTH).on(0, 0, 0, 0.35f, h, 0.35f, c[3]).on(0, h - 0.3f, 0, 1.25f, 2.6f, 1.25f, paper).on(0, h + 0.5f, 0, 1.3f, 0.6f, 1.3f, 0xFFFFFF).taper(0, h + 2.3f, 0, 1.5f, 1.5f, 1.2f, 0, 0, i % 2 == 0 ? c[5] : c[4]);
            } else {
                b.skin(WOOD).on(0, 0, 0, 0.42f, h + 2.4f, 0.42f, c[3]).skin(SMOOTH);
                for (int s = 0; s < (b.rough ? 1 : 2); s++) b.push().turnY(s * 90 + 45).pixels(VANE, 0.1f, h, 0, 0.55f, 0, c[4], c[5]).turnY(180).pixels(VANE, 0.1f, h, 0, 0.55f, 0, c[4], c[5]).pop();
                if (kind == 2 && i % 2 == 0) Props.fire(b, 0, h + 2.2f, 0, 1.3f, 2.6f, t, i, AuraKit.FIRE);
                if (kind == 1) b.bright(true).cube(0, h + 2.6f, 0, 0.7f, 0xFFF6B0).bright(false);
                if (kind == 3) b.skin(GEM).cube(0, h + 2.5f, 0, 0.8f, 1.1f, 0.8f, 0xC8F0FF);
            }
            b.pop();
        }
        b.pop();
        // the bow hangs over it the other way
        b.push().move(-0.4f, -6.2f, -6.2f).turnZ(24 + 2 * m.swayX).skin(WOOD);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(1, s, 1).box(-0.6f, 0, -0.5f, 1.1f, 2.4f, 1, c[0]).move(0, 2.2f, 0).turnZ(-16).box(-0.5f, 0, -0.45f, 0.9f, 2.6f, 0.9f, kind == 0 ? 0x9A6A3A : c[1]).move(0, 2.4f, 0).turnZ(-20).box(-0.4f, 0, -0.4f, 0.75f, 2.2f, 0.8f, kind == 0 ? 0x9A6A3A : c[1]);
            b.skin(METAL).box(-0.5f, 2, -0.5f, 0.9f, 0.6f, 1, c[2]).skin(WOOD).pop();
        }
        b.skin(SMOOTH).box(2.05f, -6.5f, -0.08f, 0.16f, 13, 0.16f, 0xF0F0F0).pop();
        if (kind == 1) for (int i = 0; i < 4; i++) Props.glint(b, 2 + 2 * rnd(i), -2 + 4 * rnd(i + 5), -5, 2.4f, t, i + 7, 0xFFF6B0);
        if (kind == 3) Props.snow(b, t, 6, 4, 2, 9, 0xE8FAFF, 4);
        b.skin(GRAIN);
    }
}
