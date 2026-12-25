package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Finishers in which the spirit of the beaten one is taken away, freezes or gets a grave, see {@link Kills}. */
final class Farewells {
    private Farewells() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.kill("ufo", "UFO kidnapping", 3.6f, Farewells::ufo).moment(0.42f, 42).style("Green", 0x7DFFB2, 0xC3CCDB).style("Pink", 0xFF8CC8, 0xFFF1F7).style("Gold", 0xFFC93A, 0xFFF0B0)
                .style("Disco", 0xB98CFF, 0x3A3550).style("Theme", 0x4ADE80, 0xC3CCDB);
        Wardrobe.kill("angel", "Off to heaven", 3.25f, Farewells::angel).moment(0.4f, 48).style("Heaven", 0xFFFFFF, 0xFFE9A0).style("Golden", 0xFFD95E, 0xE8A21E).style("Fallen", 0x2A2430, 0xE0301E).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.kill("tornado", "Tornado", 3, Farewells::tornado).moment(0.45f, 44).style("Dust", 0xCFD6DC, 0x8A6A48).style("Fire", 0xFF8A1E, 0xC42A10).style("Snow", 0xFFFFFF, 0xA9D4F2)
                .style("Leaves", 0x9BD65A, 0xFF9CC2).style("Breeze", 0xB4E2FF, 0xB9A8FF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.kill("ice", "Frozen", 2.6f, Farewells::ice).moment(0.4f).style("Ice", 0xBCE8FF, 0xF4FDFF).style("Amethyst", 0x9A5CFF, 0xDCC2FF).style("Honey", 0xFFB92E, 0xE8861A).style("Slime", 0x74D65A, 0xC8FFB0);
        Wardrobe.kill("grave", "Grave", 4, Farewells::grave).moment(0.52f).style("Stone", 0x8D939C, 0x7E5B3C).style("Golden", 0xF0B429, 0xF6EFD9).style("Frog", 0x7FA08A, 0xFF9CC2).style("Pumpkin", 0xE8801E, 0x5A5566);
        Wardrobe.kill("anvil", "Giant anvil", 2.75f, Farewells::anvil).moment(0.4f).style("Normal", 0x4C515C, 0x9AA2B1).style("Damaged", 0x5A524E, 0x1E1A19).style("Gold", 0xFFD042, 0xFFF3B0).style("Giant gift", 0xE8364F, 0xFFE9A0);
    }

    /** For every kind of saucer: hull, its light and its dark part, the beam, the lamps, skin and dark skin of the pilot. */
    private static final int[][] SAUCERS = {{0xC3CCDB, 0xEEF3FA, 0x7D889C, 0x7DFFB2, 0, 0x4ADE80, 0x1FA55A}, {0xFFC9DE, 0xFFF1F7, 0xD9709C, 0xFF8CC8, 0xFFFFFF, 0xFF8FB8, 0xD9527F}, {0xFFC93A, 0xFFF0B0, 0xB97A18, 0xFFE07A, 0xFF5A4A, 0xFFE28A, 0xC98A1E}, {0x3A3550, 0x6A6192, 0x211D31, 0xFFFFFF, 0, 0xB98CFF, 0x6A3FD0}};
    private static final int LOVE = 1, STARRY = 2, DISCO = 3;

    /** A flying saucer looks for the beaten one with its light, takes it on board and is gone. */
    static void ufo(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < SAUCERS.length ? SAUCERS[kind] : new int[]{0xC3CCDB, 0xEEF3FA, 0x7D889C, m.color, m.color, mix(m.color, 0xFFFFFF, 0.2f), shade(m.color, 0.6f)};
        int beam = kind == DISCO ? mix(hue(t * 0.7f), 0xFFFFFF, 0.25f) : c[3], none = 0x01000000 | beam;
        float come = back(part(t, 0, 0.55f)), go = part(t, 2.7f, 3.2f), high = 66 + 2 * wave(t, 0.6f);
        float open = smooth(part(t, 0.55f, 0.75f)) * (1 - smooth(part(t, 2.3f, 2.5f))), gulp = hill(part(t, 2.28f, 2.55f));
        // it swings in from the left, and gets smaller while it races away
        float x = -96 * (1 - come) + 76 * in(go), y = high + 34 * (1 - come) + 52 * in(go) - 5 * hill(part(t, 2.5f, 2.75f)), z = -34 * in(go), s = 4.3f * (1 - in(go));
        if (s > 0.05f) {
            b.push().move(x, y, z).turnZ(-22 * (1 - come) + 16 * hill(part(t, 2.45f, 2.72f)) - 30 * in(go)).turnY(20 + 400 * in(go)).size(s * (1 + 0.1f * gulp), s * (1 - 0.14f * gulp), s * (1 + 0.1f * gulp));
            saucer(b, t, c, kind, beam, gulp);
            b.pop();
        }
        // the light searches and finds
        float seek = part(t, 0.08f, 0.5f);
        if (seek > 0 && open < 1 && t < 1) {
            float px = lerp(-58, 0, smooth(seek)), pz = 22 * sin(seek * 360) * (1 - seek), r = lerp(12, 25, open);
            b.push().move(px, 0, pz).light(true).disc(14, 0.5f, 0, alpha(beam, 0.5f), r, alpha(beam, 0.16f));
            b.light(false).pop();
        }
        if (open > 0.01f) {
            b.light(true);
            b.tube(16, 0.4f, 25 * open, alpha(beam, 0.14f), y - 7, 9 * open, alpha(beam, 0.45f));
            b.tube(16, 0.4f, 15 * open, alpha(beam, 0.1f), y - 7, 6 * open, alpha(0xFFFFFF, 0.3f));
            for (int i = 0; i < 5; i++) {
                float p = fract(t * 1.1f + i / 5f), r = lerp(24, 9, p) * open;
                b.disc(16, lerp(1, y - 8, p), r * 0.8f, none, r, alpha(mix(beam, 0xFFFFFF, 0.5f), 0.6f * hill(p)));
            }
            b.light(false);
            Stage.ground(b, CIRCLE, 0.4f, 58 * open, beam, 0.9f);
            Stage.sparks(b, t, 22, 5, 17, y - 12, 200, 1.7f * open, 900, 0xFFFFFF, mix(beam, 0xFFFFFF, 0.5f), beam);
        }
        // pieces of the ground come along
        for (int i = 0; i < 7; i++) {
            float p = part(t, 0.7f + i * 0.16f, 1.75f + i * 0.12f), w = i * 137.5f + 200 * p, r = lerp(19, 3, p * p), k = 5.5f * rnd(i + 4, 0.6f, 1.1f) * (1 - 0.7f * p * p);
            if (p <= 0 || p >= 1) continue;
            b.push().move(sin(w) * r, lerp(-k, y - 9, p * p), cos(w) * r).turnY(w * 1.6f).turnX(160 * p).on(0, -k / 2, 0, k, k * 0.74f, k, Stage.EARTH[0]).on(0, k * 0.24f, 0, k, k * 0.26f, k, Stage.EARTH[1]).pop();
        }
        float lift = part(t, 0.7f, 2.3f);
        if (lift < 1) {
            float wave = open > 0 ? 40 * wave(t, 3.2f) : 0, up = open > 0 ? 140 : 30 + 90 * seek;
            b.push().move(0, (y - 12) * smooth(lift) * lift, 0).turnY(lift * 520).turnZ(24 * sin(lift * 720) * lift).size(1 - 0.8f * part(lift, 0.72f, 1));
            Stage.doll(b, mix(beam, 0xFFFFFF, 0.7f), 0.8f * Math.min(1, t * 6), up + wave, up - wave, wave, t > 0.4f);
            b.pop();
        }
        extras(b, t, kind, open, y);
        // a star where it disappears
        float star = part(t, 3.12f, 3.55f);
        if (star > 0 && star < 1) b.push().move(76, high + 50, -34).turnZ(star * 90).bright(true).pic(GLINT, 44 * hill(star), 44 * hill(star), mix(beam, 0xFFFFFF, 0.8f)).bright(false).pop();
    }

    /** Hearts, stars or notes that float up around the beam. */
    private static void extras(Brush b, float t, int kind, float open, float y) {
        if (kind != LOVE && kind != STARRY && kind != DISCO || open < 0.05f) return;
        b.bright(true);
        for (int i = 0; i < 12; i++) {
            float p = fract(t * rnd(i, 0.4f, 0.6f) + rnd(i * 3)), w = i * 137.5f + 70 * p, r = lerp(33, 15, p), k = (5 + 3 * rnd(i + 5)) * open * Math.min(1, 3 * hill(p));
            b.push().move(sin(w) * r, 3 + p * (y - 16), cos(w) * r).turnY(20 * wave(t + rnd(i), 0.7f)).turnZ(14 * wave(t + i, 0.9f));
            b.thick(kind == LOVE ? HEART : kind == STARRY ? STAR : i % 2 == 0 ? NOTE : NOTES, k, 0.9f, kind == LOVE ? i % 2 == 0 ? 0xFF5F9A : 0xFFC0DA : kind == STARRY ? 0xFFE07A : hue(i / 12f + t * 0.4f)).pop();
        }
        b.bright(false);
    }

    /** The saucer, 12 wide: three plates, lamps that run around, and a pilot under glass. */
    private static void saucer(Brush b, float t, int[] c, int kind, int beam, float gulp) {
        b.skin(METAL);
        Stage.plate(b, -1.6f, 2.8f, 0.7f, c[2]);
        Stage.plate(b, -0.95f, 4.6f, 0.6f, c[2]);
        Stage.plate(b, -0.4f, 6, 0.75f, c[0]);
        Stage.plate(b, 0.3f, 4.7f, 0.55f, c[1]);
        Stage.plate(b, 0.8f, 3.3f, 0.4f, c[0]);
        b.bright(true).skin(SMOOTH).on(0, -1.85f, 0, 3, 0.3f, 3, beam);
        b.push().turnY(t * 100);
        for (int i = 0; i < 8; i++) {
            boolean on = gulp > 0.1f || (int) (t * 6 + i) % 4 == 0;
            b.push().turnY(i * 45).cube(0, 0, 5.75f, 1, 0.55f, 0.8f, on ? 0xFFFFFF : c[4] == 0 ? hue(i / 8f) : i % 2 == 0 ? c[4] : c[1]).pop();
        }
        b.pop();
        if (kind == DISCO) {
            // a mirror ball hangs below
            b.push().move(0, -3.4f, 0).turnY(-t * 160).skin(GEM);
            Kills.pixelBall(b, 1.5f, hue(t), hue(t + 0.33f), 0xFFFFFF);
            b.pop();
        }
        b.bright(false);
        if (!b.rough) pilot(b, t, c, kind);
        b.skin(SMOOTH).on(0, 1.15f, 0, 5, 2.5f, 5, 0x46A6F0FF).on(0, 3.65f, 0, 3.6f, 0.6f, 3.6f, 0x58C8F8FF);
        b.bright(true).cube(-1.5f, 2.9f, 2.55f, 0.45f, 1.1f, 0.06f, 0xC0FFFFFF).bright(false).skin(GRAIN);
    }

    /** A little frog from space with two feelers. It looks down and pulls a lever. */
    private static void pilot(Brush b, float t, int[] c, int kind) {
        b.push().move(0, 1.2f, 0).turnX(6 + 6 * wave(t, 0.5f)).skin(GRAIN);
        b.on(0, 0, 0, 1.9f, 0.9f, 1.4f, c[6]).on(0, 0.85f, 0.1f, 2.6f, 0.5f, 2, 0xE8FFF0).on(0, 1.3f, 0.1f, 2.7f, 0.6f, 2.1f, c[5]);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 0.8f, 1.7f, 0.5f, 0.9f, 0.7f, 0.9f, c[5]).cube(s * 0.8f, 2.05f, 0.98f, 0.62f, 0.55f, 0.08f, 0xFFFFFF).cube(s * 0.74f, 2.05f, 1.04f, 0.3f, 0.42f, 0.06f, 0x14121A);
            b.push().move(s * 0.7f, 2.3f, -0.4f).turnZ(-s * (18 + 8 * wave(t + s, 1))).on(0, 0, 0, 0.16f, 0.75f, 0.16f, c[6]).bright(true).cube(0, 0.9f, 0, 0.36f, c[3]).bright(false).pop();
        }
        if (kind == DISCO) b.cube(0, 2.05f, 1.1f, 2.5f, 0.55f, 0.12f, 0x14121A);
        if (kind == LOVE) b.cube(1.2f, 2.3f, 0.2f, 0.5f, 0.6f, 0.3f, 0xFFFFFF).cube(0.6f, 2.3f, 0.2f, 0.5f, 0.6f, 0.3f, 0xFFFFFF);
        b.pop();
    }

    /** For every kind of angel: body, feathers from the inside to the tips, light, halo. */
    private static final int[][] ANGELS = {{0xFFFFFF, 0xFFFFFF, 0xEAF1FA, 0xC9D8EA, 0xFFE9A0, 0xFFD23C}, {0xFFE9A8, 0xFFF3C0, 0xFFD95E, 0xE8A21E, 0xFFD23C, 0xFFF0B0}, {0xC9B8C4, 0x2A2430, 0x3A3040, 0x16121A, 0xFF4A2E, 0xE0301E}};
    private static final int SERAPH = 1, FALLEN = 2;

    /** The spirit gets wings and a halo and flies up to a gate in the clouds. The fallen one is pulled down into the fire. */
    static void angel(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < ANGELS.length ? ANGELS[kind] : new int[]{mix(m.color, 0xFFFFFF, 0.75f), 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.55f), m.color, mix(m.color, 0xFFFFFF, 0.4f), mix(m.color, 0xFFFFFF, 0.3f)};
        boolean fallen = kind == FALLEN;
        float a = Math.min(1, t * 5) * (1 - part(t, 2.65f, 3.2f)), open = back(part(t, 0.18f, 0.6f)), up;
        // three strong beats: with every one it gets a bit higher
        float beat = Math.max(0, t - 0.55f) * 1.55f, step = (float) Math.floor(beat) + smooth(part(fract(beat), 0.05f, 0.75f));
        if (fallen) up = 26 * smooth(part(t, 0.5f, 1.15f)) + 2.5f * wave(t, 3) * part(t, 1, 1.3f) - 74 * in(part(t, 1.35f, 2.35f));
        else up = 26 * Math.min(step, 3.35f) + 2 * wave(t, 0.7f);
        Stage.column(b, 23, fallen ? 70 : 150, c[4], a * (fallen ? 1.3f : 1));
        b.bright(true).push().turnY(t * 30);
        Stage.ground(b, fallen ? RUNES : CIRCLE, 0.4f, 60 * back(t * 4), c[4], a);
        b.pop().bright(false);
        Stage.shock(b, t / 0.6f, 66, 9, c[4]);
        Stage.shock(b, (t - 0.72f) / 0.5f, 52, 6, mix(c[4], 0xFFFFFF, 0.5f));
        if (fallen) abyss(b, t);
        else gate(b, t, kind, c);
        float seen = Math.min(1, t * 6) * (fallen ? 1 : 1 - part(t, 2.45f, 2.75f));
        if (seen > 0 && up > -44) {
            float old = b.fade(seen), flap = fallen ? wave(t, 2.6f) : sin(fract(beat) * 360 + 90), fear = fallen ? part(t, 1.2f, 1.4f) : 0;
            b.push().move(0, up, 0).turnY(fallen ? 14 * wave(t, 1.3f) : 24 * sin(t * 80));
            Stage.doll(b, c[0], 0.85f, 24 + 14 * flap + 110 * fear, 24 + 14 * flap + 110 * fear, 7 + 25 * fear * wave(t, 4), fear > 0.5f);
            for (int s = -1; s <= 1; s += 2) {
                wing(b, s, open, 20 * flap, 1, c);
                if (kind == SERAPH) wing(b.push().move(0, -7, 0.4f), s, open, 16 * sin(fract(beat) * 360 + 20) - 34, 0.74f, c);
                if (kind == SERAPH) b.pop();
            }
            halo(b, t, kind, c);
            b.pop();
            b.unfade(old);
        }
        Stage.sparks(b, t, 34, 8, 27, fallen ? 60 : 124, fallen ? 60 : 120, 1.5f * a, 40, c[4], c[5], mix(c[4], 0xFFFFFF, 0.7f));
        // feathers come loose and sail down
        b.bright(true);
        for (int i = 0; i < 16; i++) {
            float from = 0.35f + 0.1f * i, p = part(t, from, from + 1.25f), w = i * 137.5f, r = 9 + 26 * out(p * 1.4f) * rnd(i + 3, 0.5f, 1), k = 6.5f * Math.min(1, 4 * hill(p));
            if (k < 0.05f) continue;
            b.push().move(sin(w) * r + 5 * wave(p + rnd(i), 1.6f), Math.max(0.5f, lerp(24 + (fallen ? 8 : 16 * i * 0.25f), 0, p)), cos(w) * r).turnY(w).turnZ(50 * wave(p + rnd(i), 1.6f)).pic(FEATHER, k, k, i % 3 == 0 ? c[3] : c[1]).pop();
        }
        b.bright(false);
        for (int i = 0; i < 9; i++) Props.glint(b, sin(i * 137) * 26, 10 + 96 * rnd(i + 3) * (fallen ? 0.4f : 1), cos(i * 137) * 26, 9 * a, t * 1.5f, i + 500, fallen ? 0xFFB08A : 0xFFFFFF);
    }

    /** One wing out of single feathers: s is the side, open goes from 0 to 1, lift is how far it is up right now. */
    private static void wing(Brush b, int s, float open, float lift, float size, int[] c) {
        if (open < 0.05f) return;
        b.push().move(s * 1.6f, 20.5f, -2.3f).turnY(s * (76 - 58 * open)).turnZ(s * (8 + lift)).size(size * (0.45f + 0.55f * open)).skin(FUR);
        // the arm, then the long feathers and the short ones over them
        b.box(s > 0 ? 0 : -11, -1, -0.8f, 11, 2.4f, 1.6f, c[1]);
        b.push().move(s * 10.4f, 0.4f, 0).turnZ(s * 16).box(s > 0 ? 0 : -9, -1, -0.7f, 9, 2, 1.4f, c[1]);
        b.pop();
        for (int i = 0; i < 9; i++) {
            float x = 2 + i * 2.05f, y = i < 5 ? 0 : (i - 4) * 0.62f, l = 8.5f + 9.5f * sin(18 + i * 17);
            b.push().move(s * x, y, -0.2f).turnZ(s * (6 + i * 7.2f));
            b.box(-1.05f, -l, -0.35f + (i % 2) * 0.08f, 2.1f, l, 0.6f, c[2]).box(-1.05f, -l - 1.6f, -0.33f + (i % 2) * 0.08f, 2.1f, 1.7f, 0.56f, c[3]);
            if (i < 8) b.box(-1.15f, -l * 0.46f, 0.2f + (i % 2) * 0.08f, 2.3f, l * 0.46f, 0.6f, c[1]);
            b.pop();
        }
        b.skin(GRAIN).pop();
    }

    /** A halo like a ring of pixels. The golden one has rays, the one of the fallen is broken and flickers. */
    private static void halo(Brush b, float t, int kind, int[] c) {
        if (kind == FALLEN && fract(t * 7) > 0.8f) return;
        b.push().move(kind == FALLEN ? 1.5f : 0, 35.2f + 0.4f * wave(t, 0.7f), 0).turnZ(kind == FALLEN ? -16 : 0).turnX(9).turnY(t * 40).bright(true).skin(SMOOTH);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            if (kind != FALLEN || i != 1) b.on(0, 0, 4.3f, 5, 0.9f, 0.95f, c[5]);
            if (kind != FALLEN || i > 1) b.on(3, 0.02f, 3.35f, 1.1f, 0.86f, 1.1f, mix(c[5], 0xFFFFFF, 0.4f));
            if (kind == SERAPH) for (int k = -1; k <= 1; k++) b.push().turnY(k * 30).box(-0.4f, 0.2f, 6, 0.8f, 0.5f, k == 0 ? 4.4f : 2.8f, 0xFFF3C0).pop();
            b.pop();
        }
        b.bright(false).skin(GRAIN).pop();
        b.glow(0, 35.6f, 0, 24, c[5], 0.55f);
    }

    /** Clouds above that move apart, with light between them. */
    private static void gate(Brush b, float t, int kind, int[] c) {
        float come = back(part(t, 0.7f, 1.2f)), gone = part(t, 2.7f, 3.15f), apart = 7 * smooth(part(t, 1.3f, 1.9f));
        if (come <= 0.02f || gone >= 1) return;
        float old = b.fade(1 - gone);
        int top = kind == 0 ? 0xFFFFFF : mix(c[2], 0xFFFFFF, 0.6f), low = mix(top, c[4], 0.35f);
        b.skin(FUR).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * (17 + apart + 20 * (1 - come)), 113, 0).size(come);
            b.cube(0, 0, 0, 20, 5, 17, low).cube(s * 1.5f, 4, -1, 14, 5, 12, top).cube(s * 10, 0.5f, 2, 9, 4, 10, top).cube(-s * 5, 2.4f, 5, 9, 4, 8, top).pop();
        }
        b.bright(false).skin(GRAIN);
        b.unfade(old);
        float shine = part(t, 1.3f, 1.9f) * (1 - gone);
        b.glow(0, 113, 0, 90 * shine, c[4], 1.1f * shine);
        // it is gone in a flash of light
        float star = part(t, 2.45f, 2.95f);
        if (star > 0 && star < 1) b.push().move(0, 108, 4).turnZ(star * 90).bright(true).pic(GLINT, 52 * hill(star), 52 * hill(star), 0xFFFFFF).bright(false).pop();
    }

    /** The ground opens: a hole that glows, flames around it, and chains that pull. */
    private static void abyss(Brush b, float t) {
        float open = back(part(t, 0.7f, 1.05f)) * (1 - in(part(t, 2.45f, 2.75f)));
        if (open < 0.03f) return;
        b.bright(true).skin(SMOOTH);
        int[] rings = {0x2A0A08, 0xA81E10, 0xFF6A1E, 0xFFD23C};
        for (int i = 0; i < 4; i++) {
            float r = (21 - i * 4.4f) * open;
            b.on(0, 0.45f + i * 0.05f, 0, 2 * r, 0.05f, r * 0.9f, rings[i]).on(0, 0.46f + i * 0.05f, 0, r * 0.9f, 0.05f, 2 * r, rings[i]).on(0, 0.47f + i * 0.05f, 0, r * 1.5f, 0.05f, r * 1.5f, rings[i]);
        }
        b.bright(false).skin(GRAIN);
        for (int i = 0; i < 8; i++) Props.fire(b, sin(i * 45) * 20, 0.3f, cos(i * 45) * 20, 4.4f * open, (12 + 8 * rnd(i)) * open, t, i * 9 + 60, Props.FIRE);
        b.glow(0, 4, 0, 100, 0xFF5A1E, 0.9f * open);
        // two chains around the ankles
        float pull = part(t, 1.05f, 1.3f);
        float up = 26 * smooth(part(t, 0.5f, 1.15f)) + 2.5f * wave(t, 3) * part(t, 1, 1.3f) - 74 * in(part(t, 1.35f, 2.35f));
        if (pull > 0 && up > 0) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) {
            float u = i / 6f;
            if (u > pull) break;
            b.push().move(s * lerp(9, 2.2f, u), up * u, 0).turnZ(-s * 14).turnY(i * 90).skin(METAL).on(0, 0, 0, 2.6f, up / 6 * 1.15f, 0.9f, i % 2 == 0 ? 0x4A4650 : 0x6A6472).skin(GRAIN).pop();
        }
    }

    /** For every kind of wind: three colors from the ground to the top, light, and five colors for what flies around. */
    private static final int[][] WINDS = {{0xB9AE98, 0xCFD6DC, 0x9AA5B0, 0xF2F6FA, 0x7FAF4F, 0x8A6A48, 0x9C9C9C, 0x5C8A3A, 0xB98048}, {0xFFE07A, 0xFF8A1E, 0xC42A10, 0xFFD23C, 0xFFD23C, 0x3B2A26, 0xFF7A1E, 0x5A2A1E, 0xFFF3B0},
            {0xFFFFFF, 0xDDF1FF, 0xA9D4F2, 0xFFFFFF, 0xFFFFFF, 0xCFE8FA, 0xEAF6FF, 0xA9D4F2, 0xFFFFFF}, {0xDCEFC4, 0xC8E6B0, 0xF6C9DC, 0xF4FFE8, 0x6FB83C, 0xFF9CC2, 0x9BD65A, 0xE8A23C, 0xFFC9DE},
            {0xE4F6FF, 0xB4E2FF, 0x8FB8F6, 0xFFFFFF, 0xD6F0FF, 0x9CC8FF, 0xFFFFFF, 0xB9A8FF, 0xCFF6FF}};
    private static final int BLAZING = 1, SNOWY = 2, LEAFY = 3, BREEZE = 4;

    /** How far the wind reaches at a height from 0 to 1. */
    private static float funnel(float u) {
        return 5 + 36 * (float) Math.pow(u, 1.35);
    }

    /** Bands of wind wind themselves up to a tornado. It whirls the spirit to the top and throws it away. */
    static void tornado(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < WINDS.length ? WINDS[kind] : new int[]{mix(m.color, 0xFFFFFF, 0.75f), mix(m.color, 0xFFFFFF, 0.45f), m.color, 0xFFFFFF, m.color, 0x8A6A48, mix(m.color, 0xFFFFFF, 0.5f), 0x5C8A3A, 0x9C9C9C};
        float grow = smooth(part(t, 0.06f, 0.5f)), gone = part(t, 2.35f, 3), h = 104 * grow;
        Stage.shock(b, t / 0.5f, 60, 6, c[3]);
        if (grow > 0.02f) for (int layer = 0; layer < 2; layer++) wind(b, t, layer, h, grow, gone, c, kind);
        // the ground around it is swept in rings
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 1.4f + i / 3f), r = lerp(46, 8, p), a = 0.5f * hill(p) * grow * (1 - gone);
            if (a > 0.02f) b.light(true).disc(18, 0.6f + i * 0.1f, r * 0.86f, 0x01000000 | c[1], r, alpha(c[1], a));
            b.light(false);
        }
        whirled(b, t, h, grow, gone, c, kind);
        // the spirit
        float p = part(t, 0.25f, 2.0f), off = part(t, 1.75f, 2.35f), w = -t * 560 * (1 - 0.35f * off), r = funnel(p) * 0.86f + 34 * out(off), y = 92 * p * p + 14 * hill(off);
        if (off < 1) {
            b.push().move(sin(w) * r, y, cos(w) * r).turnY(w).turnX(t * 420 * Math.min(1, p * 5)).move(0, -14 * Math.min(1, p * 5), 0).size(1 - 0.75f * off);
            Stage.doll(b, mix(c[3], 0xFFFFFF, 0.5f), 0.8f, 150 + 30 * wave(t, 5), 150 - 30 * wave(t, 5), 40 * wave(t, 4), true);
            b.pop();
        }
        float star = part(t, 2.25f, 2.65f), end = -2.35f * 560 * 0.65f;
        if (star > 0 && star < 1) b.push().move(sin(end) * 68, 92, cos(end) * 68).turnZ(star * 90).bright(true).pic(GLINT, 34 * hill(star), 34 * hill(star), 0xFFFFFF).bright(false).pop();
        if (kind == BLAZING) for (int i = 0; i < 8; i++) {
            float k = grow * (1 - gone), a = i * 45 + t * 160;
            if (k > 0.05f) Props.fire(b, sin(a) * 17, 0.3f, cos(a) * 17, 5 * k, 19 * k, t, i * 9 + 30, Props.FIRE);
        }
        else {
            int dust = kind == SNOWY || kind == BREEZE ? 0xEAF6FF : kind == LEAFY ? 0xDCE8C4 : 0xC2B9A2;
            Stage.smoke(b, t, 12, 40, 8, dust, 0.5f, 231);
            Stage.smoke(b, t - 1, 12, 40, 8, dust, 0.5f, 261);
        }
    }

    /** One layer of the funnel: bands of quads that wind upwards with gaps between them. At the end it opens and gets thin. */
    private static void wind(Brush b, float t, int layer, float h, float grow, float gone, int[] c, int kind) {
        int rows = b.rough ? 11 : 22, n = layer == 0 ? 16 : 10;
        float k = (layer == 0 ? 1 : 0.6f) * (1 + 0.5f * gone);
        int[] way = {c[0], c[1], c[2]};
        for (int i = 0; i < rows; i++) {
            float u0 = i / (float) rows, u1 = (i + 1) / (float) rows, r0 = funnel(u0) * k, r1 = funnel(u1) * k;
            float turn = t * (760 - 380 * u0) * (layer == 0 ? 1 : 1.35f);
            b.push().move(sway(t, u0, 0), 0, sway(t, u0, 90)).turnY(-turn).bright(kind == BLAZING);
            for (int q = 0; q < n; q++) {
                // two arms that go around twice; between them one looks through
                float a0 = 360f * q / n, a1 = 360f * (q + 1) / n, thick = 0.5f + 0.5f * sin(a0 * 2 + i * (b.rough ? 104 : 52) + layer * 90);
                if (thick < 0.42f) continue;
                float a = (0.2f + 0.45f * thick) * grow * (1 - gone) * (0.8f + 0.4f * rnd(i * 5 + q));
                int color = alpha(mix(ramp(way, u0), 0xFFFFFF, 0.25f * rnd(i * 7 + q * 3)), a);
                b.quad(cos(a0) * r0, u0 * h, sin(a0) * r0, color, cos(a1) * r0, u0 * h, sin(a1) * r0, color, cos(a1) * r1, u1 * h, sin(a1) * r1, color, cos(a0) * r1, u1 * h, sin(a0) * r1, color);
            }
            b.bright(false).pop();
        }
    }

    /** The funnel bends to the side, more at the top. */
    private static float sway(float t, float u, float from) {
        return 7 * u * sin(t * 190 - u * 180 + from);
    }

    /** What flies around in the wind. At the end it is thrown out and falls down. */
    private static void whirled(Brush b, float t, float h, float grow, float gone, int[] c, int kind) {
        for (int i = 0; i < 40; i += b.rough ? 2 : 1) {
            float p = fract(t * rnd(i, 0.35f, 0.7f) + rnd(i * 3)), stop = Math.min(t, 2.35f), w = -stop * 620 + i * 47 + p * 200, fall = Math.max(0, t - 2.35f);
            if (gone > 0) p = fract(2.35f * rnd(i, 0.35f, 0.7f) + rnd(i * 3));
            if (gone > 0) w = -stop * 620 + i * 47 + p * 200 - 260 * fall;
            float r = funnel(p) + 5 * rnd(i + 2) + 60 * fall * rnd(i + 5, 0.4f, 1), y = Math.max(1.2f, p * h - 200 * fall * fall), s = (2 + 3.2f * rnd(i + 8)) * Math.min(1, 4 * grow) * (1 - part(gone, 0.6f, 1)) * Math.min(1, 5 * hill(p) + gone * 9);
            if (s < 0.1f) continue;
            b.push().move(sin(w) * r + sway(t, p, 0), y, cos(w) * r + sway(t, p, 90)).turnY(w).turnX(Math.min(t, 2.6f) * 380 + i * 30);
            int color = c[4 + i % 5];
            if (kind == LEAFY) b.bright(true).pic(i % 3 == 1 ? PETAL : LEAF, s * 1.9f, s * 1.9f, color).bright(false);
            else if (kind == SNOWY && i % 2 == 0) b.bright(true).pic(FLAKE, s * 1.9f, s * 1.9f, color).bright(false);
            else if (kind == BREEZE && i % 4 == 0) {
                // a little ball of wind with a ring
                b.bright(true).skin(SMOOTH).cube(0, 0, 0, s * 0.9f, 0xFFFFFF).ring(-0.3f, 0.6f, s * 0.75f, 0.6f, alpha(0x9CC8FF, 0.8f)).skin(GRAIN).bright(false);
            } else {
                boolean hot = kind == BLAZING && i % 5 != 1 && i % 5 != 3;
                b.bright(hot).cube(0, 0, 0, s, color).bright(false);
                if (kind == 0 && i % 4 == 0) b.on(0, s / 2 - 0.02f, 0, s * 1.02f, s * 0.24f, s * 1.02f, 0x6F9A46);
            }
            b.pop();
        }
    }

    /** For every kind of block: outside, inside, the spirit in it, spikes and their core, light, and three colors for the pieces. */
    private static final int[][] BLOCKS = {{0xBCE8FF, 0xD8F4FF, 0x8FC7F0, 0x9BDCFF, 0xF4FDFF, 0xBFE9FF, 0xE8F6FF, 0x9BDCFF, 0xFFFFFF}, {0xB98CFF, 0xDCC2FF, 0xA884E0, 0x9A5CFF, 0xF3E0FF, 0xC79AFF, 0xE9D6FF, 0x9A5CFF, 0xFFC9FA},
            {0xFFA81E, 0xFFD25A, 0xC4741A, 0xFFB92E, 0xFFE9A0, 0xFFC04A, 0xFFB92E, 0xFFD25A, 0xE8861A}, {0x74D65A, 0xA8F08A, 0x5FA84F, 0x74D65A, 0xC8FFB0, 0x9CF07A, 0x74D65A, 0xA8F08A, 0x4FA83C}};
    private static final int AMETHYST = 1, HONEY = 2, SLIME = 3;

    /** The spirit is caught in a block. Ice and amethyst break into splinters, honey melts away, slime wobbles and bursts. */
    static void ice(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, BLOCKS.length - 1);
        int[] c = BLOCKS[kind];
        boolean soft = kind == HONEY || kind == SLIME;
        float burst = t - 1.45f, grow = back(part(t, 0.04f, 0.3f)), end = 1 - part(t, 2.05f, 2.6f);
        Stage.shock(b, t / 0.4f, 46, 5, c[5]);
        if (kind == 0) b.bright(true);
        if (kind == 0) Stage.ground(b, FLAKE, 0.35f, 100 * out(t * 2), 0xBFE9FF, end);
        b.bright(false);
        if (soft) puddle(b, t, c, end);
        if (burst < 0) {
            float crack = part(t, 0.95f, 1.45f), shake = crack > 0 ? (0.5f + crack) * wave(t, 17) : 0, fear = part(t, 0.02f, 0.2f);
            // soft blocks wobble, more and more
            float q = kind == SLIME ? (0.12f + 0.16f * crack) * wave(t, 2.4f + 2.2f * crack) * grow : kind == HONEY ? 0.05f * wave(t, 1.6f) : 0;
            b.push().move(soft ? 0 : shake, 0, 0).size((1 - q * 0.5f), 1 + q, (1 - q * 0.5f));
            Stage.doll(b, c[2], 0.85f, 105 * fear, 65 * fear, 10 * fear, true);
            block(b, t, kind, c, grow, crack);
            b.pop();
        } else {
            float old = b.fade(1 - part(burst, 0.62f, 1.05f));
            b.skin(GEM);
            if (soft) {
                b.skin(SMOOTH);
                Stage.toss(b, burst, 46, 92, 92, 200, 301, (i, age) -> {
                    float k = (2.5f + 4 * rnd(i + 5)) * (kind == SLIME && i % 9 == 0 ? 1.7f : 1), flat = part(age, 0.5f, 0.8f);
                    b.move(0, k * 0.4f * (1 - 0.6f * flat), 0).size(1 + 0.3f * flat, 1 - 0.6f * flat, 1 + 0.3f * flat).cube(0, 0, 0, k, alpha(c[6 + i % 3], 0.88f));
                });
            } else Stage.toss(b, burst, 46, 105, 105, 200, 301, (i, age) -> {
                float k = 2.5f + 5 * rnd(i + 5);
                b.turnX(Math.min(age, 1) * 420 * rnd(i + 3)).turnZ(Math.min(age, 1) * 360 * rnd(i + 9)).taper(0, 0, 0, k * 0.7f, k * 0.5f, k * 1.7f, 0, 0, alpha(c[6 + i % 3], 0.88f));
            });
            b.unfade(old);
            b.skin(GRAIN);
            Stage.flash(b, burst, 16, 140, c[5]);
            Stage.shock(b, burst / 0.6f, 88, 12, c[5]);
            Stage.shock(b, (burst - 0.08f) / 0.5f, 60, 7, 0xFFFFFF);
            // the spirit is free and floats away as light
            Stage.dissolve(b, part(burst, 0, 0.9f), 34, 15, 32, 7, 3, 380, c[2], c[5], 0xFFFFFF);
            if (!soft) for (int i = 0; i < 16; i++) Props.glint(b, sin(i * 137) * 60 * out(burst * 2) * rnd(i, 0.4f, 1), 8 + 46 * rnd(i + 6), cos(i * 137) * 60 * out(burst * 2) * rnd(i, 0.4f, 1), 9 * (1 - part(burst, 0.5f, 1)), t, i + 600, 0xFFFFFF);
        }
        if (kind == 0) {
            float old = b.fade(end);
            Props.snow(b.push().move(0, 40, 0), t, 22, 40, 20, 58, 0xFFFFFF, 321);
            b.unfade(old);
            b.pop().skin(GRAIN);
        } else Stage.sparks(b, t, 20, 14, 34, 52, 40, 1.7f * end * Math.min(1, t * 4), 321, c[5], c[6], c[8]);
    }

    /** The block itself with what grows on it: spikes, drops of honey, or nothing on slime. */
    private static void block(Brush b, float t, int kind, int[] c, float grow, float crack) {
        b.skin(kind == HONEY || kind == SLIME ? SMOOTH : GEM);
        if (kind == SLIME) {
            // a big jelly cube with a darker one inside
            b.on(0, 3.5f, 0, 25 * grow, 30 * grow, 19 * grow, alpha(c[8], 0.34f));
            b.on(0, 0, 0, 32 * grow, 38 * grow, 28 * grow, alpha(c[0], 0.42f));
            b.bright(true).on(-10, 30 * grow, 14.05f * grow, 5, 3.4f, 0.1f, 0xB0FFFFFF).on(-5, 32 * grow, 14.05f * grow, 2, 1.6f, 0.1f, 0xB0FFFFFF).bright(false).skin(GRAIN);
            return;
        }
        b.on(0, 0, 0, 21 * grow, 37 * grow, 15 * grow, alpha(c[0], kind == HONEY ? 0.55f : 0.44f));
        b.push().turnY(38).on(0, 0, 0, 16 * grow, 31 * grow, 16 * grow, alpha(c[1], 0.34f)).pop();
        if (kind == HONEY) {
            // it runs down on all sides, long drops and short ones
            for (int i = 0; i < 14; i++) {
                float w = i * 360f / 14, r = 12, l = (9 + 22 * rnd(i + 3)) * smooth(part(t, 0.15f + 0.02f * i, 1.4f));
                b.push().turnY(w).on(0, 36 * grow - l, r * (i % 2 == 0 ? 0.92f : 0.8f), 4.4f, l, 3, c[i % 3 == 0 ? 7 : 6]).on(0, 36 * grow - l - 1.6f, r * (i % 2 == 0 ? 0.92f : 0.8f), 5.2f, 2.6f, 3.8f, c[3]).pop();
            }
            b.on(0, 35.4f * grow, 0, 23 * grow, 3, 17 * grow, c[7]).on(0, 38 * grow, 0, 16 * grow, 2, 12 * grow, c[3]);
            b.bright(true).on(-6.5f, 27 * grow, 7.7f, 3, 6, 0.2f, 0xC0FFFFFF).bright(false).skin(GRAIN);
            for (int i = 0; i < 3; i++) bee(b, t, i, grow);
            return;
        }
        for (int i = 0; i < 13; i++) {
            float a = i * 27.7f, r = 13 + 5 * rnd(i), k = back(part(t, 0.04f + 0.02f * i, 0.34f + 0.02f * i));
            if (k > 0.02f) Props.crystal(b, sin(a) * r, 0, cos(a) * r, 5.5f * k, (13 + 21 * rnd(i + 4)) * k, 24 + 16 * rnd(i + 8), a, c[3], c[4]);
        }
        if (kind == AMETHYST) for (int i = 0; i < 5; i++) {
            // more of them grow out of the block
            float k = back(part(t, 0.3f + 0.05f * i, 0.55f + 0.05f * i));
            if (k > 0.02f) Props.crystal(b, sin(i * 72) * 7, 28 - (i % 2) * 11, cos(i * 72) * 6, 4.4f * k, (13 + 6 * rnd(i)) * k, 48, i * 72, c[3], c[4]);
        }
        // cracks shine before it breaks
        if (crack > 0) for (int i = 0; i < 6; i++) Props.bolt(b, (rnd(i) - 0.5f) * 14, 4 + 30 * rnd(i + 3), 8, (rnd(i + 5) - 0.5f) * 20, 4 + 30 * rnd(i + 9), 8.2f, 4, 0.7f * crack, i + 70, c[5]);
        b.skin(GRAIN);
    }

    /** A flat puddle out of boxes that spreads and dries up. */
    private static void puddle(Brush b, float t, int[] c, float end) {
        float r = (t < 1.45f ? 21 * out(t * 1.6f) : 34) * end;
        if (r < 0.5f) return;
        b.skin(SMOOTH);
        Stage.plate(b, 0.25f, r, 0.7f, alpha(c[6], 0.85f));
        for (int i = 0; i < 6; i++) b.push().turnY(i * 60 + 17).on(0, 0.2f, r * rnd(i + 3, 0.95f, 1.25f), 7 * rnd(i, 0.6f, 1.1f) * end, 0.6f, 7 * rnd(i, 0.6f, 1.1f) * end, alpha(c[7], 0.85f)).pop();
        b.skin(GRAIN);
    }

    /** A small bee that flies around the honey. */
    private static void bee(Brush b, float t, int i, float grow) {
        float w = i * 120 + t * 150, r = 24 * grow;
        b.push().move(sin(w) * r, 24 + i * 6 + 2.5f * wave(t + i * 0.3f, 1.2f), cos(w) * r).turnY(w + 90);
        b.skin(FUR).cube(0, 0, 0, 3.4f, 3.2f, 1.3f, 0xFFC93A).cube(0, 0, 1.3f, 3.4f, 3.2f, 1.3f, 0x3A2A1E).cube(0, 0, 2.5f, 3.4f, 3.2f, 1.2f, 0xFFC93A).cube(0, 0, -1.2f, 3.4f, 3.2f, 1.2f, 0x3A2A1E).cube(0, 0, -2.2f, 2.8f, 2.6f, 0.9f, 0xFFC93A);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 1, 0.3f, 3.15f, 0.8f, 1, 0.1f, 0x14121A);
            b.push().move(s * 1, 1.7f, 0.4f).turnZ(s * (20 + 34 * wave(t + i, 11))).box(s > 0 ? 0 : -3, 0, -1.2f, 3, 0.3f, 2.4f, 0xB0EAF6FF).pop();
        }
        b.skin(GRAIN).pop();
    }

    /** For every kind of grave: stone, its light and its dark part, letters, earth and light earth, glow. */
    private static final int[][] TOMBS = {{0x8D939C, 0xA0A6B0, 0x6F747C, 0x3A3E46, 0x6E4E33, 0x7E5B3C, 0x9FD8FF}, {0xF0B429, 0xFFE07A, 0xB97A18, 0x6B430C, 0x8A6A3A, 0xA58348, 0xFFE07A},
            {0x7FA08A, 0x9CBFA2, 0x5C7A68, 0x2F463A, 0x5C5A34, 0x6F7A3C, 0xA6FFC0}, {0x5A5566, 0x726C80, 0x3F3B4A, 0x201D28, 0x4E3A2C, 0x634A36, 0xFF9A2E}};
    private static final int RICH = 1, FROGGY = 2, PUMPKIN = 3;
    /** The face of a pumpkin lantern, a skull, and the sleeping face on the stone of the frogs. */
    private static final String[] GRIN = {".AA....AA.", "AAA....AAA", "....AA....", "A........A", "AA.A..A.AA", ".AAAAAAAA.", "..A.AA.A.."}, BONY = {"aa..aa", "aa..aa", "..aa..", "......", "a.a.a."}, ASLEEP = {"aa.....aa", ".........", "a.......a", ".aaaaaaa."};

    /** The spirit falls over, earth covers it and a gravestone drops down. Then somebody comes out and waves goodbye. */
    static void grave(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, TOMBS.length - 1);
        int[] c = TOMBS[kind];
        float fall = in(part(t, 0.05f, 0.3f)), mound = back(part(t, 0.26f, 0.56f)), hit = t - 0.66f, p = part(t, 0.34f, 0.66f), sink = in(part(t, 3.45f, 3.98f));
        if (mound < 0.95f) {
            b.push().move(0, 2.4f * fall, 22 * fall).turnX(-90 * fall);
            Stage.doll(b, 0xDDF3FF, 0.75f * (1 - mound), 110 * (1 - fall), 110 * (1 - fall), 0, fall < 0.9f);
            b.pop();
        }
        b.push().move(0, -42 * sink, 0).skin(GRAIN);
        if (mound > 0.02f) {
            b.on(0, 0, 9, 26, 2.2f * mound, 38, c[4]).on(0, 2 * mound, 9, 22, 1.9f * mound, 34, c[5]).on(0, 3.7f * mound, 9, 16, 1.4f * mound, 27, c[4]);
            for (int i = 0; i < 6; i++) b.on(rnd(i, -9, 9), 3.8f * mound, rnd(i + 9, -2, 22), 2.4f, 1.8f, 2.4f, i % 2 == 0 ? c[5] : c[4]);
        }
        if (p > 0) {
            float swing = hit > 0 ? 6 * (float) (Math.exp(-8 * hit) * Math.sin(30 * hit)) : 0;
            tomb(b.push().move(0, hit < 0 ? 96 * (1 - p * p) : 2.5f * hill(part(hit, 0.02f, 0.16f)), -13).turnX(-4 + swing).turnZ(2.5f), t, kind, c);
            b.pop();
        }
        for (int i = 0; i < 6; i++) {
            float k = back(part(t, 0.85f + i * 0.08f, 1.2f + i * 0.08f)), x = (i % 2 == 0 ? -1 : 1) * (15 + 2 * rnd(i));
            if (k > 0.03f) offering(b.push().move(x, 0, -4 + i * 5.4f).size(k), t, i, kind);
            if (k > 0.03f) b.pop();
        }
        b.pop();
        b.push().move(0, 0, -13);
        Stage.flash(b, hit, 8, 60, mix(c[1], 0xFFFFFF, 0.4f));
        Stage.shock(b, hit / 0.45f, 52, 7, mix(c[1], 0xFFFFFF, 0.4f));
        Stage.quake(b, hit, 34, 9, 0x8A6A48, 0x6F9A46);
        Stage.smoke(b, hit, 12, 26, 9, 0xB9AB94, 0.6f, 411);
        b.pop();
        float s = 1 - part(t, 1.3f, 1.6f);
        if (s > 0) Stage.debris(b, t - 0.2f, 20, 46, 80, 3 * s, 401, c[4], c[5], 0x6F9A46);
        float g = part(t, 1.2f, 3.55f), old = b.fade(Math.min(1, g * 6) * (1 - part(g, 0.78f, 1)));
        if (kind == RICH) bones(b, t);
        else if (g > 0 && g < 1) {
            b.push().move(5 * sin(g * 700), -10 + 70 * smooth(g), 8).turnY(16 * sin(t * 160));
            if (kind == FROGGY) {
                float see = b.fade(0.8f);
                b.size(2.3f);
                Kills.giantFrog(b, t, new int[]{0xC8F2D6, 0x9AD4B0, 0xE6FFEE, 0xFFFFFF, 0x5C8A70, 0xFFFFFF, 0x2F463A, 0xFFC0D0}, 0, 0.5f * hill(part(t, 2, 2.4f)), 0, hill(fract(t * 0.8f) * 2));
                b.unfade(see);
                halo(b.move(0, -26.4f, 0), t, 0, ANGELS[0]);
            } else ghost(b.size(2.5f), t, kind == PUMPKIN);
            b.pop();
            b.glow(5 * sin(g * 700), 4 + 70 * smooth(g), 8, 44, c[6], 0.5f);
        }
        b.unfade(old);
        if (kind == PUMPKIN) for (int i = 0; i < 6; i++) {
            float q = part(t, 0.95f + i * 0.1f, 2.5f + i * 0.13f), w = i * 60 + 250 * q, r = 6 + 44 * q;
            if (q > 0 && q < 1) bat(b.push().move(sin(w) * r, 26 + 62 * q + 5 * wave(t + i * 0.2f, 1.5f), cos(w) * r - 10).turnY(w + 60).size(1.5f * Math.min(1, 5 * hill(q))), t + i * 0.13f);
            if (q > 0 && q < 1) b.pop();
        }
    }

    /** The gravestone; it stands on 0, 0, 0 and looks to +z. */
    private static void tomb(Brush b, float t, int kind, int[] c) {
        b.skin(kind == RICH ? METAL : GRAIN).bright(kind == RICH);
        b.on(0, 0, 0, 27, 4, 9, c[2]).on(0, 3, 0, 21, 24, 5.4f, c[0]);
        if (kind == FROGGY) {
            // the eyes of a frog on top, and a face that sleeps
            for (int s = -1; s <= 1; s += 2) b.on(s * 6.4f, 26, 0, 7, 6, 5.2f, c[0]).on(s * 6.4f, 32, 0, 5.4f, 1.4f, 4.4f, c[1]);
            b.on(0, 27, 0, 20.6f, 1, 5.2f, c[1]).skin(SMOOTH).pixels(ASLEEP, -7.7f, 18.5f, 2.75f, 1.7f, 0, c[3]).skin(GRAIN);
        } else b.on(0, 27, 0, 17, 3, 5.2f, c[1]).on(0, 30, 0, 11, 2.2f, 5, c[1]);
        if (kind == RICH) Kills.crown(b.bright(true).push().move(0, 31.6f, 0).size(2.1f));
        if (kind == RICH) b.pop().bright(false).skin(GRAIN);
        else b.on(-10.2f, 4, 1.2f, 3, 4, 4.4f, 0x5E8F48).on(6, 25.4f, 0.8f, 5, 2, 5.2f, 0x5E8F48);
        b.push().move(0, kind == FROGGY ? 11 : 16.5f, 2.95f).pic(RIP, kind == FROGGY ? 17 : 22, kind == FROGGY ? 17 : 22, c[3]).pop();
        if (kind == PUMPKIN) lantern(b.push().move(0, 32, 0).turnZ(5 * wave(t, 0.5f)), t);
        if (kind == PUMPKIN) b.pop();
        b.bright(false).skin(GRAIN);
    }

    /** What lies beside the grave: flowers, candles, lily pads or little pumpkins. */
    private static void offering(Brush b, float t, int i, int kind) {
        b.turnY(i * 50);
        if (kind == FROGGY && i % 2 == 0) b.on(0, 0.1f, 0, 7, 0.6f, 5, 0x5FA83C).on(0, 0.12f, 0, 5, 0.56f, 7, 0x5FA83C).on(0, 0.6f, 0, 2.2f, 1.8f, 2.2f, 0xFF9CC2).on(0, 2.2f, 0, 1.1f, 0.8f, 1.1f, 0xFFE07A);
        else if (kind == PUMPKIN && i % 2 == 0) b.on(0, 0, 0, 5.4f, 4.2f, 5.4f, 0xE8801E).on(0, 0.1f, 0, 3.6f, 4.3f, 5.9f, 0xF59A34).on(0, 4.2f, 0, 1.1f, 1.4f, 1.1f, 0x5C8A3A);
        else if (kind == RICH || kind == PUMPKIN) {
            b.on(0, 0, 0, 3.4f, 1, 3.4f, 0xC98A1E).on(0, 1, 0, 1.9f, 5, 1.9f, 0xFFF6E0);
            b.bright(true).on(0, 6.2f, 0, 1.2f, 2 + 0.5f * wave(t + i * 0.3f, 3), 1.2f, 0xFFB03A).on(0, 6.2f, 0, 0.7f, 1.2f, 1.3f, 0xFFF3B0).bright(false);
        } else {
            int color = i % 3 == 0 ? 0xE8364F : i % 3 == 1 ? 0xFFFFFF : 0xFFD23C;
            b.turnZ(5 * wave(t + i * 0.3f, 0.4f)).on(0, 0, 0, 0.9f, 7, 0.9f, 0x4FA046).cube(0, 7.6f, 0, 4, 1.6f, 1.6f, color).cube(0, 7.6f, 0, 1.6f, 1.6f, 4, color).cube(0, 8, 0, 1.7f, 0xFFDE59);
        }
    }

    /** A little ghost, or one with a pumpkin on its head. It waves. */
    private static void ghost(Brush b, float t, boolean pumpkin) {
        int c = 0xE4F1FAFF, d = 0xD8D3E6F5;
        b.turnZ(4 * wave(t, 0.4f)).skin(SMOOTH).on(0, 2.2f, 0, 4.8f, 4.4f, 4.8f, c).on(0, 6.6f, 0, 3.8f, 0.8f, 3.8f, c);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            float h = 1.6f + 0.7f * wave(t + x * 0.21f + z * 0.33f, 0.8f);
            if (x != 0 || z != 0) b.on(x * 1.6f, 2.2f - h, z * 1.6f, 1.5f, h, 1.5f, (x + z & 1) == 0 ? c : d);
        }
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 2.4f, 4, 0.8f).turnZ(s * (s > 0 ? 40 + 34 * wave(t, 2) : 14)).cube(s * 1.1f, 0, 0, 2.2f, 1.1f, 1.2f, c).pop();
        if (pumpkin) lantern(b.push().move(0, 5, 0).size(0.5f), t);
        else {
            Props.eyes(b, t, 1.15f, 5.1f, 2.46f, 0.95f, 1.5f, 2);
            b.cube(0, 3.7f, 2.46f, 0.9f, 0.8f + 0.3f * wave(t, 0.5f), 0.1f, 0x2A2433).cube(-1.8f, 4, 2.46f, 0.8f, 0.45f, 0.08f, 0xFFB3C8).cube(1.8f, 4, 2.46f, 0.8f, 0.45f, 0.08f, 0xFFB3C8);
        }
        if (pumpkin) b.pop();
        b.skin(GRAIN);
    }

    /** A pumpkin with a face that glows, 14 wide. */
    private static void lantern(Brush b, float t) {
        b.skin(GRAIN).on(0, 0, 0, 14, 10.4f, 12.6f, 0xE8801E).on(0, 0.3f, 0, 9.4f, 10.5f, 14, 0xF59A34).on(0, 10.6f, 0, 2.6f, 3, 2.6f, 0x5C8A3A).on(1.4f, 12.8f, 0, 3, 1.3f, 1.8f, 0x5C8A3A);
        b.skin(SMOOTH).pixels(GRIN, -5, 1.6f, 7.05f, 1, 0, mix(0xFFB92E, 0xFFF3B0, 0.5f + 0.5f * wave(t, 2.3f))).skin(GRAIN);
    }

    private static void bat(Brush b, float t) {
        float flap = 38 * wave(t, 4);
        b.skin(SMOOTH).cube(0, 0, 0, 1.8f, 2, 2.4f, 0x2A2233);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 0.6f, 1.4f, 0.4f, 0.5f, 0.9f, 0.5f, 0x2A2233).push().move(s * 0.9f, 0.3f, 0).turnZ(s * flap).box(s > 0 ? 0 : -3.4f, -0.2f, -1.1f, 3.4f, 0.3f, 2.4f, 0x43374F).move(s * 3.4f, 0, 0).turnZ(-s * flap * 0.8f).box(s > 0 ? 0 : -2.4f, -0.2f, -0.8f, 2.4f, 0.3f, 1.8f, 0x35293F).pop();
        b.skin(GRAIN);
    }

    /** A skeleton climbs out up to its hips, waves, takes off its head for a bow and goes back to bed. */
    private static void bones(Brush b, float t) {
        float up = -30 + 32 * back(part(t, 1.15f, 1.55f)) - 32 * in(part(t, 3.05f, 3.45f)), greet = Math.min(1, 3 * hill(part(t, 1.5f, 2.3f))), bow = smooth(part(t, 2.35f, 2.55f)) * (1 - smooth(part(t, 2.8f, 3)));
        if (up < -29) return;
        int bone = 0xF6EFD9, dark = 0xCFC4A2;
        b.push().move(0, up, 12).turnX(30 * bow).turnZ(4 * wave(t, 1.2f)).size(1.15f).skin(GRAIN);
        b.on(0, 0, 0, 2, 14, 2, dark).on(0, 0.5f, 0, 8, 2.4f, 3.4f, bone).on(0, 13, 0, 11.4f, 1.6f, 3, bone);
        for (int i = 0; i < 3; i++) b.on(0, 5 + i * 2.6f, 0, 7.4f + i * 0.7f, 1.4f, 4.8f, bone);
        b.push().move(-5.6f, 14, 0).turnZ(-16).turnX(-70 * bow).on(0, -11, 0, 2, 11, 2, bone).on(0, -12.6f, 0, 2.8f, 2, 2.6f, dark).pop();
        b.push().move(5.6f, 14, 0).turnZ(16 + greet * (130 + 22 * wave(t, 3))).turnX(-150 * bow).on(0, -11, 0, 2, 11, 2, bone).on(0, -12.6f, 0, 2.8f, 2, 2.6f, dark).pop();
        b.push().move(3 * bow, 14.8f + 9 * bow, 5 * bow).turnZ(14 * bow + 7 * wave(t, 1.6f) * greet);
        b.on(0, 1.8f, 0, 8, 6.4f, 7.6f, bone).on(0, 0, 0.6f, 6, 2, 5.6f, dark).skin(SMOOTH).pixels(BONY, -3, 1.6f, 3.85f, 1, 0, 0x2A2433).skin(GRAIN);
        Kills.crown(b.move(0, 8, 0).size(1.35f));
        b.pop().pop().skin(GRAIN);
    }

    /** For every kind of anvil: main color, light and dark part, the face on top, and the shock wave. */
    private static final int[][] IRON = {{0x4C515C, 0x6B7280, 0x363A43, 0x9AA2B1, 0xE6EDF7}, {0x5A524E, 0x7A706A, 0x3F3937, 0x9C9087, 0xE8DCC8}, {0xE8A82A, 0xFFD042, 0xB97A18, 0xFFF3B0, 0xFFE07A}, {0xE8364F, 0xFF5F76, 0xB31F38, 0xFFFFFF, 0xFFE9A0}};
    private static final int WORN = 1, RICH_IRON = 2, GIFT = 3;
    private static final String[] CRACKS = {"..a......a..", "..aa....aa..", "...a....a...", "..aaa..aa...", "..a.aaaa....", ".a....aa....", ".......aa..."};

    /** A giant anvil, or a gift with a surprise. The spirit under it is flat afterwards and sails away like paper. */
    static void anvil(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, IRON.length - 1);
        int[] c = IRON[kind];
        float land = 0.42f, age = t - land, p = Math.min(1, t / land), gone = part(t, 2.05f, 2.5f), peel = part(t, 2.15f, 2.75f);
        if (age < 0) {
            Stage.ground(b, SOFT, 0.35f, 22 + 50 * p, 0x000000, 0.25f + p * 0.65f);
            Stage.doll(b, 0xBFE6FF, 0.75f, 150 * p, 150 * p, 0, p > 0.3f);
        } else if (peel < 1) {
            b.push().move(8 * wave(peel, 1.5f) * peel, 0.6f + 34 * peel * peel, 6 * peel).turnY(18).turnX(-90 + 60 * peel).turnZ(14 * wave(peel, 2) * peel).size(1.35f, 1.25f, 0.07f).move(0, -16, 0);
            Stage.doll(b, 0xBFE6FF, 0.85f * (1 - part(peel, 0.6f, 1)), 96, 96 + (gone < 1 ? 24 * wave(t, 2.5f) : 0), 0, true);
            b.pop();
        }
        Stage.ground(b, BURNT, 0.3f, 78 * out(age * 6), 0xFFFFFF, age > 0 ? 1 - gone : 0);
        float y = age < 0 ? 190 * (1 - p * p) : 9 * hill(part(age, 0.04f, 0.26f)) + 2 * hill(part(age, 0.27f, 0.38f)), old = b.fade(1 - part(gone, 0, 0.7f));
        Stage.rush(b, y + 32, 16, 80, c[4], age < 0 ? 0.45f * p : 0);
        b.push().move(0, y, 0).turnY(18).turnZ(age < 0 ? 6 * (1 - p) : 5 * (float) (Math.exp(-7 * age) * Math.sin(26 * age)));
        if (kind == GIFT) gift(b, t, age, c);
        else heavy(b, kind, c);
        b.pop();
        b.unfade(old);
        Stage.impact(b, age, 92, c[4], Stage.EARTH);
        if (kind == WORN) Stage.debris(b, t - 2.05f, 30, 48, 46, 6.5f * (1 - part(t, 2.45f, 2.7f)), 71, c[0], c[1], c[2]);
        else Stage.dissolve(b, gone, 40, 34, 32, 20, 4.4f, 640, c[0], c[1], c[3]);
        if (kind == GIFT) return;
        // small stars go around where the head was
        old = b.fade(Math.min(1, part(age, 0.3f, 0.5f)) * (1 - gone));
        b.bright(true);
        for (int i = 0; i < 5; i++) b.push().turnY(i * 72 + t * 210).move(0, 40 + 1.5f * wave(t + i * 0.2f, 1), 14).turnY(-t * 210 - i * 72 + t * 160).thick(STAR, 6.4f, 1, 0xFFD84A).pop();
        b.bright(false);
        b.unfade(old);
        if (kind == RICH_IRON) for (int i = 0; i < 8; i++) Props.glint(b, sin(i * 137) * 24, 8 + 26 * rnd(i + 5), cos(i * 137) * 18, 11 * (age > 0 ? 1 - gone : 0), t * 1.6f, i + 90, 0xFFFFFF);
    }

    /** The anvil of a blacksmith: foot, waist, a long face with a square heel, and a horn in steps. */
    private static void heavy(Brush b, int kind, int[] c) {
        b.skin(METAL).bright(kind == RICH_IRON);
        b.on(0, 0, 0, 30, 5, 24, c[0]).on(0, 5, 0, 24, 3, 18, c[2]).on(0, 8, 0, 13, 9, 12, c[0]).on(0, 17, 0, 20, 3, 14, c[2]);
        b.on(-1, 20, 0, 34, 11, 17, c[1]).on(-1, 31, 0, 33, 1, 16, c[3]).on(-11, 31.9f, 0, 3.4f, 0.2f, 3.4f, c[2]);
        if (kind == WORN) b.on(-20, 23, 2, 4, 5, 7, c[1]);
        else b.on(-20.4f, 22.5f, 0, 5, 8, 13, c[1]).on(-20.4f, 30.5f, 0, 4.6f, 0.8f, 12.4f, c[3]);
        b.on(19, 22.5f, 0, 6, 8, 12.6f, c[1]).on(24.4f, 24, 0, 5, 6.2f, 9, c[1]).on(29, 25.6f, 0, 4.4f, 4.4f, 5.6f, c[0]);
        if (kind != WORN) b.on(32.4f, 27, 0, 2.6f, 2.6f, 2.8f, c[0]);
        b.bright(true).skin(SMOOTH);
        for (int s = 0; s < 2; s++) {
            b.push().turnY(s * 180);
            if (kind == WORN) b.bright(false).pixels(CRACKS, -13, 20.6f, 8.55f, 1.45f, 0, 0x1E1A19).pixels(CRACKS, -11, 0.2f, 12.05f, 0.7f, 0, 0x1E1A19).bright(true);
            b.move(s == 0 ? -1 : 1, 25.5f, 8.7f).pic(SKULL, 9, 9, kind == RICH_IRON ? 0x7A4E10 : 0xE9EDF3).pop();
        }
        b.bright(false).skin(GRAIN);
    }

    /** A giant gift. When it lands, the lid jumps off and a frog on a spring comes out. */
    private static void gift(Brush b, float t, float age, int[] c) {
        float open = part(age, 0.3f, 0.75f), pop = age < 0.3f ? 0 : 1 - (float) (Math.exp(-4 * (age - 0.3f)) * Math.cos(15 * (age - 0.3f)));
        b.skin(FUR).on(0, 0, 0, 34, 25, 34, c[0]).on(0, 0.02f, 0, 34.6f, 25, 7, 0xFFE9A0).on(0, 0.04f, 0, 7, 25, 34.6f, 0xFFE9A0);
        if (open > 0) {
            b.on(0, 24.6f, 0, 31, 0.5f, 31, 0x5A1020);
            for (int i = 0; i < 6; i++) b.push().move(0, 25 + 19 * pop * i / 6f, 0).turnY(i * 30).skin(METAL).ring(0, 1.2f, 3.4f, 1.2f, i % 2 == 0 ? 0xC9D1DC : 0x9AA2B1).skin(GRAIN).pop();
            b.push().move(0, 25 + 19 * pop, 0).turnZ(9 * wave(t, 1.6f)).size(2.6f * Math.min(1, open * 5));
            Kills.giantFrog(b, t, new int[]{0x4ADE80, 0x1FA55A, 0x8CF7B2, 0xDCFFE6, 0x17683A, 0xFBFFF4, 0x0D2017, 0xFF9DB4}, 0, 0.7f * hill(part(age, 0.35f, 0.9f)), 0, 0);
            // a paper hat
            b.skin(SMOOTH).on(0, 6.5f, 1.4f, 3, 1.2f, 3, 0xFF5F9A).on(0, 7.7f, 1.4f, 2, 1.2f, 2, 0xFFE07A).on(0, 8.9f, 1.4f, 1.1f, 1.2f, 1.1f, 0x4FA8FF).cube(0, 10.6f, 1.4f, 1.2f, 0xFFFFFF);
            b.skin(GRAIN).pop();
        }
        b.push().move(46 * open, 25 + 62 * open * (1 - open) * 1.6f - 24 * open, -12 * open).turnZ(-190 * open).skin(FUR);
        b.on(0, 0, 0, 37, 6.4f, 37, c[1]).on(0, 0.02f, 0, 37.5f, 6.6f, 7.4f, 0xFFF3C4).on(0, 0.04f, 0, 7.4f, 6.6f, 37.5f, 0xFFF3C4);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 1.5f, 6.4f, 0).turnZ(-s * 34).on(s * 4, 0, 0, 9, 5.6f, 6, 0xFFE07A).on(s * 4.4f, 1.6f, 0, 5, 2.6f, 6.2f, 0xC98A1E).pop();
        b.on(0, 6.2f, 0, 5, 5, 6.4f, 0xFFF3C4).pop();
        b.skin(SMOOTH).bright(true);
        float s = 1 - part(age, 1.35f, 1.7f);
        if (s > 0) Stage.toss(b, age - 0.3f, 44, 78, 150, 150, 820, (i, a) -> b.move(0, 24 * (1 - Math.min(1, a)), 0).turnY(a * 300 * s + i * 40).turnX(a * 260 * s + i * 20).cube(0, 0, 0, 2.8f * s, 0.4f, 2 * s, hue(i / 9f)));
        b.bright(false).skin(GRAIN);
    }
}
