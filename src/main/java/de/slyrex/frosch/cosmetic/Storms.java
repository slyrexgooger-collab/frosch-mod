package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Finishers that fall from the sky or pull everything in: a mace, tridents, arrows and a well full of stars, see {@link Kills}. */
final class Storms {
    private Storms() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.kill("mace", "Mace smash", 2.6f, Storms::mace).moment(0.23f, 36).style("Steel", 0x8A94A6, 0x9FE0FF).style("Lava", 0x3A2A2C, 0xFF8A1E).style("Gold", 0xF0B429, 0xFF4B6B)
                .style("Lollipop", 0xFF7AB0, 0xFFFFFF).style("Theme", 0x4ADE80, 0x5C6575).fresh();
        Wardrobe.kill("trident", "Trident storm", 2.8f, Storms::tridents).moment(0.5f, 48).style("Sea", 0x2FA39A, 0x9FE9FF).style("Gold", 0xF0B429, 0xFFE95A).style("Coral", 0xFF7A8A, 0xFFD2DE)
                .style("Storm", 0x3B4252, 0xB98CFF).style("Theme", 0x4ADE80, 0x8A94A6).fresh();
        Wardrobe.kill("arrows", "Arrow rain", 2.7f, Storms::arrows).moment(0.62f, 38).style("Normal", 0x9A7A52, 0xE8364F).style("Spectral", 0xFFE07A, 0xFFFFFF).style("Tipped", 0xB98CFF, 0x4FD8FF)
                .style("Fire", 0xFF6A1E, 0xFFC93A).fresh();
        Wardrobe.kill("portal", "Star well", 3.3f, Storms::well).moment(0.46f, 22).style("Stars", 0x1B1F52, 0x6FE8D0).style("Lava", 0xC4360E, 0xFFB03A).style("Deep sea", 0x0E6A8C, 0xD2FFF6)
                .style("Dawn", 0xFF8CC8, 0xFFE07A).style("Theme", 0x4ADE80, 0x5F6B66).fresh();
    }

    /** For every kind of mace: head, its light and its dark part, glow, handle, bands. */
    private static final int[][] MACES = {{0x5C6575, 0x8A94A6, 0x3C4350, 0x9FE0FF, 0x7A5230, 0xE8B83A}, {0x3A2A2C, 0x5A4346, 0x221718, 0xFF8A1E, 0x4A3A34, 0xFFC93A}, {0xF0B429, 0xFFE07A, 0xB97A18, 0xFF4B6B, 0x8A3A2A, 0xFFF3B0},
            {0xFF7AB0, 0xFFC2DC, 0xE0508C, 0xFFF1B0, 0xFFF6EE, 0x7ADFFF}};
    private static final int LAVA = 1, RICH = 2, SWEET = 3;
    private static final String[] GLOWING = {".A......A..", ".AA....AA..", "..AA..AA...", "...AAAA..A.", "..AA.AAAAA.", ".AA...A..A.", ".A....A...."};

    /** A giant mace falls through rings of wind. The ground jumps up in a wave, then the wind carries the mace home. */
    static void mace(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < MACES.length ? MACES[kind] : new int[]{0x5C6575, 0x8A94A6, 0x3C4350, m.color, 0x7A5230, m.color};
        int wind = kind == LAVA ? 0xFFB05A : kind == SWEET ? 0xFFC2DC : mix(c[3], 0xFFFFFF, 0.5f);
        float land = 0.46f, age = t - land, p = Math.min(1, t / land), off = part(t, 1.45f, 1.92f), small = 1 - part(age, 0.9f, 1.2f);
        Stage.ground(b, SOFT, 0.35f, 26 + 56 * p, 0x000000, age < 0 ? 0.25f + 0.65f * p : 0);
        Stage.ground(b, BURNT, 0.3f, 84 * out(age * 6), 0xFFFFFF, age > 0 ? 1 - part(t, 2.1f, 2.5f) : 0);
        // rings of wind stay where it came through, on the way down and on the way home
        for (int i = 0; i < 6; i++) {
            float from = i < 3 ? 0.3f + i * 0.055f : 1.5f + (i - 3) * 0.1f, q = part(t, from, from + 0.42f), a = 0.85f * (1 - part(q, 0.5f, 1));
            if (q > 0 && q < 1) Blasts.wheel(b, i < 3 ? 95 - 31 * i : 12 + 34 * (i - 3), 17 + 24 * out(q), 3.6f * (1 - 0.7f * q), 3 * (1 - 0.7f * q), i * 30 + 160 * q, alpha(wind, a), alpha(0xFFFFFF, a));
        }
        float y = age < 0 ? 175 * (1 - p * p) : -6 * out(age * 12) + 165 * in(off);
        if (off < 1) {
            float old = b.fade(1 - part(off, 0.7f, 1)), lean = 7 * out(age * 8) * (1 - smooth(part(t, 1.3f, 1.45f)));
            Stage.rush(b, y + 28, 15, 80, wind, age < 0 ? 0.5f * p : 0);
            b.push().move(0, y, 0).turnZ(age < 0 ? 0 : lean + 9 * (float) (Math.exp(-6 * age) * Math.sin(24 * age))).turnY(28 - 200 * (1 - p) + 500 * in(off));
            hammer(b, t, kind, c);
            b.pop();
            b.unfade(old);
        }
        Stage.flash(b, age, 12, 180, mix(c[3], 0xFFFFFF, 0.4f));
        Stage.shock(b, age / 0.5f, 84, 16, wind);
        Stage.shock(b, (age - 0.08f) / 0.55f, 62, 9, 0xFFFFFF);
        Stage.shock(b, (t - 1.45f) / 0.45f, 58, 8, wind);
        swell(b, age, 27);
        Stage.smoke(b, age, 22, 62, 17, 0xD9CDB6, 0.7f, 5);
        Stage.debris(b, age, 30, 78, 100, 5.4f * small, 11, Stage.EARTH);
        Stage.sparks(b, t, 20, 12, 30, 84, 420, 3.4f * hill(part(t, 0.85f, 2)), 213, wind, 0xFFFFFF, c[3]);
        // the spirit is as flat as paper under it. It pops up again and the wind takes it along
        float fly = part(t, 1.78f, 2.42f), tall = age < 0 ? 1 : 0.06f + 0.94f * back(part(t, 1.6f, 1.78f));
        if (age < 0 || t > 1.45f && fly < 1) {
            b.push().move(0, 0.6f + 104 * in(fly), 0).turnY(age < 0 ? 0 : 900 * fly).size(1.25f - 0.25f * tall, tall, 1.25f - 0.25f * tall).size(1 - 0.5f * fly);
            Stage.doll(b, 0xDDF3FF, 0.8f * (1 - part(fly, 0.7f, 1)), age < 0 ? 150 * p : 100 + 30 * wave(t, 4), age < 0 ? 150 * p : 100 - 30 * wave(t, 4), 0, age > 0 || p > 0.3f);
            b.pop();
        }
        if (kind == RICH) Stage.toss(b, age, 20, 62, 130, 200, 215, (i, a) -> Stage.coin(b.move(0, 2, 0).turnX(Math.min(a, 1) * rnd(i, 300, 600)), 3.6f * small));
        if (kind == SWEET) {
            b.bright(true).skin(SMOOTH);
            Stage.toss(b, age, 30, 66, 120, 190, 217, (i, a) -> b.turnX(Math.min(a, 1) * 400).cube(0, 1, 0, 4.6f * small, 3 * small, 3 * small, mix(hue(i / 9f), 0xFFFFFF, 0.35f)));
            b.bright(false).skin(GRAIN);
        }
        if (kind == LAVA) for (int i = 0; i < 6; i++) {
            float f = back(part(age, 0.06f + i * 0.03f, 0.3f + i * 0.03f)) * (1 - part(age, 1.1f, 1.5f));
            if (f > 0.03f) Props.fire(b, sin(i * 60) * 31, 0, cos(i * 60) * 31, 8 * f, 18 * f, t, 219 + i, Props.FIRE);
        }
    }

    /** A wave of blocks runs outwards, the ground jumps as high as up. */
    private static void swell(Brush b, float age, float up) {
        for (int ring = 0; ring < 5; ring++) {
            float p = (age - ring * 0.075f) / 0.4f, high = up * (1 - ring * 0.13f) * hill(p);
            int n = 8 + ring * 4;
            for (int i = 0; i < n && p > 0 && p < 1; i += b.rough ? 2 : 1) {
                float s = rnd(ring * 40 + i + 7, 7, 10);
                b.push().turnY(360f * (i + 0.5f * (ring & 1)) / n).move(0, high * rnd(ring * 40 + i, 0.75f, 1) - s, 21 + ring * 13).turnX(-26 * hill(p));
                b.on(0, 0, 0, s, s * 0.76f, s, Stage.EARTH[0]).on(0, s * 0.76f, 0, s, s * 0.24f, s, Stage.EARTH[1]).pop();
            }
        }
    }

    /** The mace with its head down, 80 high, or a lollipop. */
    private static void hammer(Brush b, float t, int kind, int[] c) {
        b.skin(kind == SWEET ? SMOOTH : METAL).bright(kind == RICH || kind == SWEET);
        b.on(0, 6, 0, 22, 22, 22, c[0]).on(0, 5.2f, 0, 23.4f, 3.6f, 23.4f, c[2]).on(0, 25.2f, 0, 23.4f, 3.6f, 23.4f, c[2]);
        if (kind != SWEET) b.on(0, 2.6f, 0, 11, 2.7f, 11, c[1]).on(0, 0, 0, 5.6f, 2.7f, 5.6f, c[1]);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            if (kind == SWEET) b.move(0, 17, 11.06f).pic(SWIRL, 16, 16, 0xFFFFFF);
            else {
                b.on(0, 11.5f, 12.4f, 11, 11, 3, c[1]).on(0, 14, 15, 6, 6, 3, c[1]).on(0, 15.6f, 17.4f, 2.8f, 2.8f, 2.4f, c[1]);
                b.bright(true).cube(0, 27, 11.8f, 5, 1.8f, 0.6f, c[3]);
                if (kind == LAVA) b.skin(SMOOTH).pixels(GLOWING, -10.4f, 9.4f, 11.06f, 1.9f, 0, mix(c[3], 0xFFF3B0, 0.4f + 0.4f * wave(t, 1.6f))).skin(METAL);
                b.bright(kind == RICH);
            }
            b.pop();
        }
        b.on(0, 28.6f, 0, 8, 3, 8, c[5]).skin(kind == SWEET ? SMOOTH : WOOD).on(0, 31, 0, 4.8f, 45, 4.8f, c[4]);
        for (int i = 0; i < 4; i++) b.on(0, 38 + i * 9, 0, 5.6f, 2.6f, 5.6f, c[5]);
        b.on(0, 75, 0, 8, 5, 8, c[5]).bright(false).skin(GRAIN);
    }

    /** For every kind of trident: metal, its light and its dark part, shaft, lightning, puddle. */
    private static final int[][] FORKS = {{0x2FA39A, 0x8FEBDF, 0x1B6E6C, 0x2A5560, 0x9FE9FF, 0x2F8FC4}, {0xF0B429, 0xFFF0B8, 0xB97A18, 0x6B430C, 0xFFE95A, 0xE8A21E}, {0xFF7A8A, 0xFFD2DE, 0xD9485E, 0xFFF1E6, 0xFFB3D0, 0x3FC4C0},
            {0x4A5468, 0x8A98B4, 0x2A3040, 0x232836, 0xB98CFF, 0x3A3560}};

    /** Tridents rain down in a ring around the spirit. They charge each other up until one big lightning strikes the middle. */
    static void tridents(Brush b, float t, Motion m) {
        int[] c = m.style < FORKS.length ? FORKS[m.style] : new int[]{0x8A94A6, 0xE6EDF7, 0x565F70, 0x3A4254, m.color, shade(m.color, 0.6f)};
        float strike = 1.35f, age = t - strike, charge = part(t, 0.92f, strike);
        int beat = (int) (t * 20);
        Stage.plate(b, 0.3f, 25 * out(part(t, 0.3f, 0.85f)) * (1 - in(part(t, 2.25f, 2.7f))), 0.4f, c[5]);
        for (int i = 0; i < 8; i++) {
            float land = 0.26f + i * 0.08f, q = part(t, land - 0.22f, land), on = t - land, home = part(t, 1.75f + i * 0.06f, 2.12f + i * 0.06f);
            if (q <= 0 || home >= 1) continue;
            // every next one lands far away from the last one
            b.push().turnY(i * 135).move(0, 0, 28);
            Stage.shock(b, on / 0.4f, 15, 5, c[4]);
            Stage.debris(b, on, 6, 16, 46, 2.8f * (1 - part(on, 0.4f, 0.6f)), 231 + i * 9, c[5], 0xFFFFFF, Stage.EARTH[0]);
            b.turnX(13).turnZ(on > 0 ? 11 * (float) (Math.exp(-7 * on) * Math.sin(34 * on)) : 0).move(0, on < 0 ? 130 * (1 - q) : -5 + 150 * in(home), 0);
            Stage.rush(b, on < 0 ? 50 : -34, 3, 44, c[4], on < 0 ? 0.6f : 0.7f * Math.min(1, home * 5));
            fork(b, c, on < 0 ? 0 : 0.2f + 0.8f * charge);
            b.pop();
        }
        float grow = back(part(t, 0.62f, 0.98f)) * (1 - in(part(t, 1.8f, 2.25f)));
        if (grow > 0.03f) for (int i = 0; i < 5; i++) Props.cloud(b, t, sin(i * 72) * 18, 116 + 3 * (i % 2), cos(i * 72) * 13, 11 * grow, 0x6B7690, 0x3F475C);
        b.bright(true);
        float thin = 1 - part(age, 0.18f, 0.4f);
        for (int i = 0; i < 8 && t > 0.92f && thin > 0; i++) {
            float x = sin(i * 45) * 37, z = cos(i * 45) * 37;
            if (rnd(beat + i * 7) < 0.25f + 0.65f * charge) Props.bolt(b, x, 40, z, sin(i * 45 + 45) * 37, 40, cos(i * 45 + 45) * 37, 5, 1.2f * thin, beat + i, c[4]);
            if (age > 0) Props.bolt(b, 0, 14, 0, x, 40, z, 5, 1.6f * thin, beat + i + 50, c[4]);
        }
        if (age > 0 && thin > 0) for (int i = 0; i < 3; i++) Props.bolt(b, i * 9 - 9, 112, 0, 0, 1, 0, 9, (i == 1 ? 4.8f : 2.2f) * thin, beat * 3 + i, i == 1 ? 0xFFFFFF : c[4]);
        b.bright(false);
        Stage.impact(b, age, 94, c[4], Stage.EARTH);
        Stage.sparks(b, t, 14, 4, 24, 44, 120, 3 * hill(part(age, 0.1f, 1.15f)), 243, c[4], 0xFFFFFF);
        // the spirit does not know where to run, then it lights up and falls apart
        if (age < 0.16f) {
            b.push().move(5 * wave(t, 1.3f), age < 0 ? 2.4f * Math.abs(wave(t, 3)) : 0, 0).turnY(age < 0 ? 70 * wave(t, 1.2f) : 0);
            Stage.doll(b, age < 0 ? 0xDDF3FF : (int) (t * 30) % 2 == 0 ? 0x1B1F2A : 0xFFFFFF, age < 0 ? 0.8f : 0.95f, 120 + 40 * wave(t, 3), 120 - 40 * wave(t, 3), 26 * wave(t, 3), true);
            b.pop();
        } else Stage.dissolve(b, part(age, 0.16f, 0.8f), 40, 14, 30, 8, 3.6f, 241, 0x3A4254, 0xDDF3FF, c[4]);
    }

    /** A trident with its points down, 52 long. glow lights up its points and its end. */
    private static void fork(Brush b, int[] c, float glow) {
        int hot = mix(c[1], c[4], glow);
        b.skin(METAL).bright(glow > 0.5f).on(0, 0, 0, 2.4f, 13, 2.4f, hot).on(0, 2.4f, 0, 4.4f, 1.8f, 2.6f, hot);
        for (int s = -1; s <= 1; s += 2) b.on(s * 5.2f, 2, 0, 2.2f, 11, 2.2f, hot).on(s * 6.6f, 4, 0, 1.6f, 1.8f, 2.3f, hot);
        b.bright(false).on(0, 12.6f, 0, 13.4f, 2.8f, 3.2f, c[0]).on(0, 15.2f, 0, 4.6f, 4, 4.6f, c[2]).on(0, 19, 0, 2.4f, 31, 2.4f, c[3]).on(0, 28, 0, 3.2f, 6, 3.2f, c[0]);
        b.bright(glow > 0.5f).on(0, 49, 0, 3.8f, 3.8f, 3.8f, hot).bright(false).skin(GRAIN);
    }

    /** For every kind of arrow: shaft, point, feathers, the two colors of the flags, trail. */
    private static final int[][] QUIVERS = {{0x9A7A52, 0xB8C0CC, 0xF4F6FA, 0xE8364F, 0xFFFFFF, 0xE6EDF7}, {0xD9A62E, 0xFFF8D8, 0xFFE07A, 0xFFC93A, 0xFFF8D8, 0xFFE07A}, {0x9A7A52, 0xB98CFF, 0xF4F6FA, 0x8A5CFF, 0xF3E0FF, 0xD7B8FF},
            {0x4A342A, 0xFFC93A, 0x6B4A3E, 0xE8461E, 0xFFC93A, 0xFF9A2E}};
    private static final int GOLDEN = 1, POTION = 2, BURNING = 3;
    /** The frog on the big flag, cut into strips so that it waves with the cloth. */
    private static final String[] EMBLEM = {"..aa....aa..", ".abba..abba.", ".aaaaaaaaaa.", "aaaaaaaaaaaa", "abaaaaaaaaba", "aabbbbbbbbaa", ".aaaaaaaaaa."};
    private static final String[][] STRIPS = new String[6][EMBLEM.length];

    static {
        for (int i = 0; i < STRIPS.length; i++) for (int y = 0; y < EMBLEM.length; y++) STRIPS[i][y] = EMBLEM[y].substring(2 * i, 2 * i + 2);
    }

    /** A target appears on the ground, a volley of arrows with small flags comes down, and a big one with a frog on its flag. */
    static void arrows(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, QUIVERS.length - 1);
        int[] c = QUIVERS[kind];
        float big = 1.25f, age = t - big, grow = out(part(t, 0, 0.22f)) * (1 - in(part(t, 2.3f, 2.62f)));
        if (kind == BURNING) Stage.ground(b, BURNT, 0.28f, 104 * out(part(t, 0.4f, 1)), 0xFFFFFF, 1 - part(t, 2.2f, 2.6f));
        if (grow > 0.02f) for (int i = 0; i < 4; i++) Stage.plate(b, 0.3f + 0.22f * i, (25 - 6.4f * i) * grow, 0.4f, i % 2 == 0 ? c[3] : c[4]);
        for (int i = 0; i < 36; i += b.rough ? 2 : 1) {
            float land = 0.34f + 0.72f * rnd(i + 5), q = part(t, land - 0.24f, land), on = t - land, sink = in(part(t, 2.1f + 0.25f * rnd(i), 2.35f + 0.25f * rnd(i)));
            if (q <= 0 || sink >= 1) continue;
            float a = i * 137.5f, r = 11 + 36 * (float) Math.sqrt((i + 0.5f) / 36);
            b.push().move(sin(a) * r, 0, cos(a) * r);
            Stage.debris(b, on, 4, 9, 30, 2.2f * (1 - part(on, 0.25f, 0.45f)), 251 + i * 3, Stage.EARTH);
            b.turnZ(-22 + rnd(i + 60, -7, 7) + (on > 0 ? 8 * (float) (Math.exp(-9 * on) * Math.sin(52 * on)) : 0)).turnX(rnd(i + 90, -16, 4)).move(0, 130 * (1 - q) - 26 * sink, 0);
            arrow(b, t, i, kind, c, kind == POTION ? mix(hue(i / 7f), 0xFFFFFF, 0.25f) : i % 2 == 0 ? c[3] : c[4], on < 0, out(on * 6));
            b.pop();
        }
        // the spirit hops from one foot to the other, until the big one comes
        if (age < 0) {
            b.push().move(6 * wave(t, 1.1f), 3 * Math.abs(wave(t, 2.5f)), 0).turnY(50 * wave(t, 0.9f));
            Stage.doll(b, 0xDDF3FF, 0.8f, 150, 150, 34 * wave(t, 2.5f), t > 0.15f);
            b.pop();
        } else Stage.dissolve(b, part(age, 0, 0.7f), 44, 16, 32, 10, 3.8f, 261, 0xDDF3FF, 0xFFFFFF, c[5]);
        float q = part(age, -0.24f, 0), sink = in(part(t, 2.25f, 2.62f)), open = out(part(age, 0.06f, 0.4f));
        if (q > 0 && sink < 1) {
            b.push().turnZ(age > 0 ? 7 * (float) (Math.exp(-6 * age) * Math.sin(34 * age)) : 0).move(0, 150 * (1 - q) - 92 * sink, 0).push().size(3.4f);
            arrow(b, t, 0, kind, c, c[3], age < 0, 0);
            b.pop();
            if (open > 0) for (int i = 0; i < 6; i++) {
                float x = 5 + i * 5.2f * open, z = 2.4f * wave(t - i * 0.12f, 1.1f) * i / 4;
                b.bright(kind == GOLDEN).skin(FUR).on(x, 30, z, 5.3f * open, 22, 1, i % 2 == 0 ? c[3] : shade(c[3], 0.9f)).skin(SMOOTH);
                if (open > 0.9f) b.pixels(STRIPS[i], x - 2.6f, 31.9f, z + 0.54f, 2.6f, 0, c[4], shade(c[3], 0.55f));
            }
            b.bright(false).skin(GRAIN).pop();
        }
        Stage.impact(b, age, 78, c[5], Stage.EARTH);
        if (kind == GOLDEN) for (int i = 0; i < 9; i++) Props.glint(b, sin(i * 137) * 38, 8 + 20 * rnd(i + 5), cos(i * 137) * 38, 12 * grow, t * 1.5f, i + 270, 0xFFF8D8);
        if (kind == POTION) Stage.sparks(b, t, 18, 8, 44, 36, 40, 3 * grow, 263, 0xFF7AB0, 0x7ADFFF, 0x9CFF5A, 0xFFE07A);
        if (kind == BURNING) Stage.sparks(b, t, 18, 8, 44, 44, 60, 2.6f * grow, 265, 0xFFE07A, 0xFF9A2E, 0xE8461E);
    }

    /** One arrow with its point at 0, 23 long. It has a trail while it flies, later its flag opens. */
    private static void arrow(Brush b, float t, int i, int kind, int[] c, int flag, boolean flies, float open) {
        b.bright(kind == GOLDEN).on(0, -2, 0, 1.4f, 23, 1.4f, c[0]).on(0, 16, 0, 4.6f, 5.4f, 0.6f, kind == POTION ? flag : c[2]).on(0, 16.02f, 0, 0.6f, 5.4f, 4.6f, c[2]);
        if (flies) {
            b.on(0, -5, 0, 3, 3.6f, 3, kind == POTION ? flag : c[1]).light(true).tube(4, 22, 1.2f, alpha(c[5], 0.55f), 60, 0.2f, 0x01000000 | c[5]);
            b.light(false);
        } else if (open > 0.02f) {
            float w = 26 * wave(t + i * 0.13f, 1.1f);
            b.push().move(0.5f, 8, 0).turnY(0.6f * w).on(2.5f * open, 0, 0, 5 * open, 5.2f, 0.7f, flag).move(5 * open, 0, 0).turnY(w).on(1.8f * open, 0.8f, 0, 3.6f * open, 3.6f, 0.6f, flag).pop();
        }
        if (kind == BURNING && (flies || i % 2 == 0)) {
            b.bright(true);
            for (int j = 0; j < 3; j++) b.on(0.7f * wave(t + j * 0.3f + i * 0.17f, 3), 14 + 3.4f * j + 0.8f * wave(t + i * 0.2f, 4), 0, 5 - 1.4f * j, 4, 5 - 1.4f * j, j == 0 ? 0xE8461E : j == 1 ? 0xFF9A2E : 0xFFE07A);
        }
        b.bright(false);
    }

    /** For every kind of well: stone, its light and its dark part, lamps, the deep, its rim, stars. */
    private static final int[][] WELLS = {{0x5F6B66, 0x8A9A92, 0x3E4A46, 0x6FE8D0, 0x070A1E, 0x2A2F78, 0xFFFFFF}, {0x4A2A2C, 0x6B3F3E, 0x2E1A1C, 0xFFB03A, 0x5A0F04, 0xE8501E, 0xFFE07A}, {0x3F7F8C, 0x6FB8BE, 0x28545E, 0xD2FFF6, 0x04283F, 0x1286AE, 0xBFF4FF},
            {0xD9C9B0, 0xF4EAD8, 0xB09A7C, 0xFFE07A, 0x4A2470, 0xFF8CC8, 0xFFF6EE}};

    /** Stones close to a ring, their lamps light up one after the other, the stars open and pull everything in. */
    static void well(Brush b, float t, Motion m) {
        int[] c = m.style < WELLS.length ? WELLS[m.style] : new int[]{0x5F6B66, 0x8A9A92, 0x3E4A46, m.color, shade(m.color, 0.12f), shade(m.color, 0.6f), mix(m.color, 0xFFFFFF, 0.7f)};
        float open = back(part(t, 1, 1.28f)) * (1 - in(part(t, 2.2f, 2.42f))), r = 25.6f * open;
        for (int i = 0; i < 12; i++) {
            float come = part(t, 0.04f + i * 0.032f, 0.3f + i * 0.032f), sink = in(part(t, 2.55f + i * 0.03f, 2.88f + i * 0.03f));
            float lamp = part(t, 0.52f + i * 0.04f, 0.58f + i * 0.04f) * (1 - part(t, 2.2f + i * 0.015f, 2.3f + i * 0.015f));
            if (come <= 0 || sink >= 1) continue;
            b.push().turnY(i * 30).move(0, 56 * (1 - smooth(come)) - 14 * sink + 3.6f * hill(part(t, 1, 1.2f)), 31 + 52 * (1 - back(come))).turnX(-200 * (1 - come));
            b.on(0, 0, 0, 15, 6, 10, c[0]).on(0, 6, 0, 13.4f, 1.6f, 8.4f, c[1]).on(0, 1, 4.8f, 9, 3.6f, 1, c[2]).on(0, 7.6f, 0, 6, 1, 6, c[2]);
            b.bright(lamp > 0).on(0, 8.6f, 0, 3.8f, 3.6f, 3.8f, mix(c[2], c[3], lamp)).bright(false).glow(0, 10.4f, 0, 17 + 16 * hill(part(t, 0.52f + i * 0.04f, 0.72f + i * 0.04f)), c[3], 0.6f * lamp);
            b.pop();
        }
        if (r > 0.5f) {
            Stage.plate(b, 0.4f, r, 0.4f, c[4]);
            b.bright(true).skin(SMOOTH).disc(20, 1, 0, 0xFF000000 | c[4], r * 0.97f, 0xFF000000 | c[5]);
            b.push().turnY(-t * 260);
            Stage.ground(b, SWIRL, 1.15f, 46 * open, c[3], 0.5f);
            b.pop().bright(true).skin(SMOOTH);
            for (int i = 0; i < 46; i++) {
                float q = fract(rnd(i) + t * rnd(i + 50, 0.4f, 0.9f)), s = rnd(i + 9, 1.1f, 2.4f) * (0.4f + 0.6f * hill(q));
                b.push().turnY(i * 137 + 260 * q * q + 40 * t).move(0, 1.4f + 0.05f * (i % 5), r * 0.95f * (1 - q)).cube(0, 0, 0, s, 0.3f, s, i % 4 == 0 ? c[3] : c[6]).pop();
            }
            b.bright(false).skin(GRAIN);
            Stage.column(b, 23 * open, 52, c[3], 0.25f * open);
        }
        Stage.flash(b, t - 1, 4, 120, c[3]);
        Stage.shock(b, (t - 1) / 0.5f, 72, 13, c[3]);
        // pieces of the ground and the air are pulled in
        for (int i = 0; i < 28; i += b.rough ? 2 : 1) {
            float from = 1.06f + 0.66f * rnd(i + 3), q = part(t, from, from + 0.5f), s = rnd(i + 20, 4, 8) * (1 - 0.6f * q) * Math.min(1, q * 6);
            if (q > 0 && q < 1) b.push().turnY(i * 137 + 130 * q * q).move(0, 1 + 25 * hill(q), 74 * (1 - q * q)).turnX(-400 * q).turnZ(i * 40).cube(0, 0, 0, s, Stage.EARTH[i % 4]).pop();
        }
        for (int i = 0; i < 4; i++) {
            float q = part(t, 1.05f + i * 0.26f, 1.5f + i * 0.26f), a = 0.6f * hill(q);
            if (q > 0 && q < 1) Blasts.wheel(b, 16 + 10 * (1 - q), 24 + 48 * (1 - q), 1.8f, 1.6f, 200 * q + i * 25, alpha(c[3], a), alpha(c[6], a));
        }
        // the spirit floats, turns faster and faster and gets smaller
        float fall = in(part(t, 1.45f, 2.08f)), hover = smooth(part(t, 1, 1.3f));
        if (fall < 1) {
            b.push().move(0, lerp((15 + 2 * wave(t, 1)) * hover, 1, fall), 0).turnY(120 * hover + 1500 * fall * fall).size(1 - 0.94f * fall);
            Stage.doll(b, 0xDDF3FF, 0.8f, 150 * hover, 150 * hover, 20 * hover * wave(t, 2), t > 0.5f);
            b.pop();
        }
        // it closes, and one star flies up into the sky
        float up = part(t, 2.42f, 2.86f), y = 4 + 112 * out(up), last = 1 - part(t, 2.95f, 3.12f), twinkle = hill(part(t, 2.8f, 3.24f));
        Stage.flash(b, t - 2.42f, 4, 70, c[3]);
        Stage.shock(b, (t - 2.42f) / 0.45f, 46, 9, c[3]);
        if (up <= 0) return;
        b.bright(true).skin(SMOOTH);
        for (int j = 1; j < 8 && up < 1; j++) b.cube(0, Math.max(0, y - 6 * j), 0, (4.4f - 0.5f * j) * (1 - up), j % 2 == 0 ? c[3] : 0xFFFFFF);
        if (last > 0) b.push().move(0, y, 0).turnY(t * 220).thick(STAR, 10 * last, 2, mix(c[3], 0xFFFFFF, 0.6f)).pop();
        if (twinkle > 0) b.push().move(0, y, 0).turnZ(60 * twinkle).thick(GLINT, 28 * twinkle, 1, 0xFFFFFF).pop();
        b.bright(false).skin(GRAIN);
    }
}
