package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Finishers in which something comes out of the ground and goes off: a keg, a mole, a crystal and an idol, see {@link Kills}. */
final class Blasts {
    private Blasts() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.kill("creeper", "Walking keg", 2.7f, Blasts::keg).moment(0.36f, 30).style("Powder", 0x9A6B3C, 0xFFC93A).style("Toxic", 0x4F7A3A, 0xD6FF5A).style("Firework", 0xE8364F, 0xFFFFFF)
                .style("Treasure", 0xF0B429, 0x8A5A2C).style("Charged", 0x3B4252, 0x7FE9FF).fresh();
        Wardrobe.kill("warden", "Echo mole", 3.4f, Blasts::mole).moment(0.47f, 46).style("Echo", 0x2F4A58, 0x5CF2E6).style("Miner", 0x6B4A36, 0xFFD23C).style("Amethyst", 0x6A48A8, 0xD79CFF)
                .style("Magma", 0x2A2326, 0xFF9A2E).style("Snow", 0xE6EEF5, 0x9FE0FF).fresh();
        Wardrobe.kill("crystal", "Crystal burst", 2.9f, Blasts::gem).moment(0.5f, 38).style("Purple", 0x9A4DFF, 0xE3C8FF).style("Blue", 0x39B8FF, 0xD2F4FF).style("Ruby", 0xFF3B57, 0xFFD0D6)
                .style("Emerald", 0x2FD680, 0xD2FFE6).style("Rainbow", 0xFF5F9A, 0x4FA8FF).style("Theme", 0x4ADE80, 0xFFFFFF).fresh();
        Wardrobe.kill("wither", "Cursed idol", 3.1f, Blasts::idol).moment(0.43f, 34).style("Stone", 0x7D848E, 0x6FD8FF).style("Jungle", 0x5F7A4A, 0xB8FF6A).style("Gold", 0xE8A82A, 0x4FF0E0)
                .style("Ember", 0x5A2A30, 0xFF9A2E).style("Frogs", 0x4FAE5F, 0xFFE07A).fresh();
    }

    /** A ball of pixels that jumps apart, slows down and sinks a little. p goes from 0 to 1. */
    static void bloom(Brush b, float p, int n, float r, float s, int seed, int... colors) {
        if (p <= 0 || p >= 1) return;
        float old = b.fade(1 - part(p, 0.6f, 1));
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < n; i += b.rough ? 2 : 1) {
            // evenly spread over a ball
            float high = 1 - 2 * (i + 0.5f) / n, wide = (float) Math.sqrt(1 - high * high), a = i * 137.5f, far = r * out(p) * rnd(seed + i, 0.7f, 1);
            b.push().move(sin(a) * wide * far, high * far - r * 0.35f * p * p, cos(a) * wide * far).turnY(a).cube(0, 0, 0, s * rnd(seed + i + 40, 0.6f, 1.2f) * (1 - 0.6f * p), colors[i % colors.length]).pop();
        }
        b.bright(false).skin(GRAIN);
        b.unfade(old);
    }

    /** A wheel of ten blocks around the middle, for sound and wind. */
    static void wheel(Brush b, float y, float r, float h, float d, float turn, int c0, int c1) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 10; i++) b.push().move(0, y, 0).turnY(i * 36 + turn).move(0, 0, r).cube(0, 0, 0, r * 0.46f, h, d, i % 2 == 0 ? c0 : c1).pop();
        b.bright(false).skin(GRAIN);
    }

    /** For every kind of keg: wood, light and dark wood, iron, eyes, flash. */
    private static final int[][] KEGS = {{0x9A6B3C, 0xB98449, 0x6B4726, 0x5B6270, 0xFFC93A, 0xFFE9A8}, {0x4F7A3A, 0x6B9A4A, 0x33552A, 0x3F4450, 0xD6FF5A, 0xC8FF6A}, {0xE8364F, 0xFFF6EE, 0xB31F38, 0x3F5FC8, 0xFFE07A, 0xFFF3C4},
            {0x8A5A2C, 0xA8743C, 0x5E3A1A, 0xF0B429, 0x7DF9FF, 0xFFE07A}, {0x3B4252, 0x525C70, 0x262B36, 0x8FA3C0, 0x7FE9FF, 0xBFF4FF}};
    private static final int SLIMY = 1, ROCKET = 2, RICHES = 3, CHARGED = 4;
    private static final String[] GRIN = {"aa.....aa", "BBa...aBB", "BB.....BB", ".........", "aaaaaaaaa", "acacacaca", ".aaaaaaa."};

    /** A keg with boots climbs out under the spirit, marches on the spot with it and goes off. Only the boots are left. */
    static void keg(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, KEGS.length - 1);
        int[] c = KEGS[kind];
        float boom = 1.25f, age = t - boom, end = 1 - part(t, 2.3f, 2.62f);
        Stage.debris(b, t - 0.1f, 18, 44, 62, 3.6f * (1 - part(t, 0.8f, 1.05f)), 31, Stage.EARTH);
        Stage.smoke(b, t - 0.1f, 8, 24, 7, 0xC9B79A, 0.5f, 33);
        if (age < 0) {
            // it flashes faster and faster, and grows while it does
            float p = part(t, 0.42f, boom), steps = part(p, 0, 0.1f), beat = hill(fract(0.5f * p + 5.5f * p * p));
            float white = Math.max(beat * (0.25f + 0.6f * p), part(age, -0.1f, 0)) * part(p, 0.1f, 0.3f), swell = 1 + 0.06f * beat * p + 0.32f * in(part(p, 0.55f, 1)), size = 1.25f * swell;
            float y = -40 * (1 - back(part(t, 0.1f, 0.42f))) + 2.2f * Math.abs(wave(t, 2)) * steps;
            Stage.plate(b, 0.3f, 17 * out(part(t, 0.02f, 0.2f)), 0.5f, 0x5A4230);
            b.push().move(0, y, 0).turnY(16 * wave(t, 0.8f)).turnZ(5 * wave(t, 2) * steps).size(size);
            barrel(b, t, kind, c, white, steps, 1 - p);
            b.pop();
            // the spirit tries not to fall off
            b.push().move(0, Math.max(0, y + 26.4f * size), 0).turnZ(9 * wave(t, 1));
            Stage.doll(b, 0xDDF3FF, 0.8f, 95 + 40 * wave(t, 2), 95 - 40 * wave(t, 2), 14 * wave(t, 1), true);
            b.pop();
            b.glow(0, 16, 0, 60 * white + 20 * p, c[5], 0.7f * white);
            if (kind == CHARGED) sparksAround(b, t, 15 * size, 36, p, c[5]);
            return;
        }
        Stage.ground(b, BURNT, 0.3f, 88 * out(age * 6), 0xFFFFFF, end);
        for (int i = 0; i < 10; i++) {
            float s = rnd(i + 8, 5, 8) * back(part(age, 0.03f, 0.2f));
            b.push().turnY(i * 36 + 12 * rnd(i)).move(0, -8 * (1 - end), 25).turnX(-20).on(0, -1, 0, s, s * 0.8f, s, Stage.EARTH[i % 3]).pop();
        }
        Stage.impact(b, age, 96, c[5], Stage.EARTH);
        b.push().move(0, 20, 0);
        bloom(b, age / 0.75f, 44, 42, 9.4f, 51, c[5], kind == SLIMY ? 0x7FE04A : kind == CHARGED ? 0x5AA8FF : 0xFF9A2E, 0x5A4A44);
        b.pop();
        // staves and hoops fly
        float small = 1 - part(age, 0.95f, 1.25f), k = part(age, 0, 0.9f);
        b.skin(WOOD);
        Stage.toss(b, age, 12, 74, 130, 190, 61, (i, a) -> b.turnX(Math.min(a, 0.95f) * rnd(i, 300, 700)).cube(0, 0, 0, 3.4f * small, 14 * small, 1.8f * small, i % 3 == 0 ? c[1] : c[0]));
        b.skin(METAL);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 50 * k, 1 + 15 * (1 - k) + 60 * hill(k), 12 * k).turnZ(s * 360 * k).turnX(360 * k).hoop(8, 0, 13 * small, 1.7f * small, c[3], c[3]).pop();
        b.skin(GRAIN);
        // the boots come down again, stand there and smoke, then they sneak away
        float down = part(age, 0, 0.55f), off = part(t, 2.1f, 2.6f);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * (5 + 14 * down + 14 * off), 50 * hill(down) + 5 * Math.abs(wave(off, 1)), 9 * down).turnY(s * (18 * down + 60 * off)).turnX(360 * down).size(1.35f * (1 - part(t, 2.5f, 2.66f)));
            boot(b, 0x6B4428);
            if (down >= 1) Stage.sparks(b.move(0, 6, 0), t + s, 4, 0, 2, 15, 40, 1.7f, 62, 0x8A8F98, 0xB4BAC4);
            b.pop();
        }
        // the spirit is shot into the sky and ends as a star
        float fly = part(age, 0, 0.8f), star = hill(part(age, 0.72f, 1.1f));
        if (fly < 1) {
            b.push().move(16 * fly, 34 + 80 * out(fly), -10 * fly).turnZ(-620 * fly).size(1 - 0.72f * fly).move(0, -16, 0);
            Stage.doll(b, 0xDDF3FF, 0.85f, 120, 120, 40, true);
            b.pop();
        }
        if (star > 0) b.bright(true).push().move(16, 114, -10).turnZ(70 * age).thick(GLINT, 24 * star, 1, 0xFFFFFF).pop().bright(false);
        loot(b, age, kind, small, end);
    }

    /** What was in the keg. */
    private static void loot(Brush b, float age, int kind, float small, float end) {
        if (kind == SLIMY) {
            Stage.plate(b, 0.5f, 25 * out(part(age, 0.08f, 0.35f)) * end, 0.5f, 0x7FE04A);
            b.bright(true).skin(SMOOTH);
            Stage.toss(b, age, 30, 62, 120, 190, 77, (i, a) -> b.cube(0, 1, 0, rnd(i, 3, 7) * small, i % 2 == 0 ? 0x9CFF5A : 0x6FD23C));
            for (int i = 0; i < 6; i++) {
                float p = part(age, 0.3f + i * 0.12f, 0.75f + i * 0.12f);
                if (p > 0 && p < 1) b.push().move(sin(i * 137) * 16, 2 + 26 * p, cos(i * 137) * 16).pic(BUBBLE, 8 * hill(p), 8 * hill(p), 0xC8FF9A).pop();
            }
            b.bright(false).skin(GRAIN);
        } else if (kind == ROCKET) {
            for (int i = 0; i < 6; i++) {
                b.push().move(i == 0 ? 0 : sin(i * 72) * 34, i == 0 ? 92 : 62 + 16 * cos(i * 144), i == 0 ? 0 : cos(i * 72) * 20);
                bloom(b, (age - 0.12f - i * 0.12f) / 0.7f, 15, 24, 4.8f, 90 + i, mix(hue(i / 6f), 0xFFFFFF, 0.25f), mix(hue(i / 6f), 0xFFFFFF, 0.7f));
                b.pop();
            }
        } else if (kind == RICHES) {
            Stage.toss(b, age, 11, 60, 145, 200, 81, (i, a) -> Stage.coin(b.move(0, 2, 0).turnX(Math.min(a, 1) * rnd(i, 300, 600)), 4.6f * small));
            for (int i = 0; i < 7; i++) Props.glint(b, sin(i * 137) * 30, 6 + 30 * rnd(i), cos(i * 137) * 30, 12 * end, age * 1.6f, i + 83, 0xFFF3B0);
        } else if (kind == CHARGED) sparksAround(b, age, 20 + 50 * age, 14, 1 - part(age, 0.3f, 0.6f), 0x9FEFFF);
    }

    /** Short lightnings jump around the middle. */
    private static void sparksAround(Brush b, float t, float r, float h, float power, int color) {
        if (power <= 0) return;
        int beat = (int) (t * 18);
        b.bright(true);
        for (int i = 0; i < 5; i++) {
            float a = rnd(beat * 7 + i) * 360, a1 = a + rnd(beat + i * 5, 40, 90), y = rnd(beat * 3 + i, 2, h), y1 = rnd(beat * 5 + i, 2, h);
            if (rnd(beat + i * 11) < 0.3f + 0.7f * power) Props.bolt(b, sin(a) * r, y, cos(a) * r, sin(a1) * r, y1, cos(a1) * r, 4, 1.1f, beat + i, color);
        }
        b.bright(false);
    }

    /** The keg, 27 high. white covers it with light, walk moves the feet, fuse is what is left of the fuse. */
    private static void barrel(Brush b, float t, int kind, int[] c, float white, float walk, float fuse) {
        int iron = mix(c[3], 0xFFFFFF, white), dark = mix(c[2], 0xFFFFFF, white), wood = mix(c[0], 0xFFFFFF, white), pale = mix(c[1], 0xFFFFFF, white);
        for (int s = -1; s <= 1; s += 2) {
            boot(b.push().move(s * 5, Math.max(0, 3.6f * s * wave(t, 2)) * walk, 0), mix(0x6B4428, 0xFFFFFF, white));
            b.pop();
        }
        b.skin(WOOD).bright(white > 0.5f);
        drum(b, 6.4f, 8.8f, 2.7f, dark, dark);
        drum(b, 9, 10.6f, 14.4f, wood, pale);
        drum(b, 23.3f, 8.8f, 2.6f, dark, dark);
        drum(b, 25.8f, 7.2f, 0.7f, pale, wood);
        b.skin(METAL);
        drum(b, 9.8f, 11.1f, 1.9f, iron, iron);
        drum(b, 20.7f, 11.1f, 1.9f, iron, iron);
        b.skin(SMOOTH).bright(true).pixels(GRIN, -4.6f, 12.7f, 10.7f, 1.02f, 0, mix(0x20140E, 0xFFFFFF, white), c[4], 0xFFFFFF);
        if (kind == RICHES) for (int i = 1; i < 4; i++) b.push().turnY(i * 90).move(0, 16.2f, 10.7f).pic(COIN, 7, 7, 0xFFD84A).pop();
        // the fuse gets shorter, its spark comes nearer
        int n = Math.round(6 * fuse);
        b.bright(false);
        for (int i = 0; i < n; i++) b.cube(6 + (i % 2 == 0 ? 0 : 0.9f), 27 + i * 1.7f, 3, 1.5f, 1.9f, 1.5f, i % 2 == 0 ? 0xE6D9B8 : 0xB9A67E);
        b.bright(true);
        for (int i = 0; i < 6; i++) b.push().move(6.4f, 27.6f + n * 1.7f, 3).turnY(i * 60 + t * 500).turnZ(40 + 60 * rnd(i + (int) (t * 20))).cube(0, 1 + 5 * fract(t * 5 + i * 0.17f), 0, 1.1f, i % 2 == 0 ? 0xFFF3B0 : 0xFFA02E).pop();
        b.bright(false).skin(GRAIN).glow(6.4f, 28 + n * 1.7f, 3, 17, 0xFFC93A, 0.9f);
    }

    /** A round thing out of three boxes, the corners in the second color. */
    private static void drum(Brush b, float y, float r, float h, int color, int corner) {
        b.on(0, y, 0, 2 * r, h, 0.9f * r, color).on(0, y + 0.02f, 0, 0.9f * r, h - 0.04f, 2 * r, color).on(0, y + 0.04f, 0, 1.52f * r, h - 0.08f, 1.52f * r, corner);
    }

    private static void boot(Brush b, int leather) {
        b.skin(GRAIN).on(0, 0, 1.2f, 5.6f, 1.2f, 8.8f, shade(leather, 0.55f)).on(0, 1.2f, 1.2f, 5.2f, 2.2f, 8.2f, leather).on(0, 3.4f, -0.8f, 4.8f, 3.2f, 4.6f, leather).on(0, 6.2f, -0.8f, 5.6f, 1.2f, 5.4f, shade(leather, 1.35f));
    }

    /** For every kind of mole: fur, light and dark fur, snout and paws, claws, sound. */
    private static final int[][] MOLES = {{0x3E6475, 0x5C8799, 0x284654, 0xFF9CC2, 0xF2E6CC, 0x5CF2E6}, {0x6B4A36, 0x8F6A4E, 0x4A3226, 0xFFA98F, 0xF2E6CC, 0xFFD23C}, {0x6A48A8, 0x8D6BD0, 0x472E78, 0xFFB3F0, 0xE6D2FF, 0xD79CFF},
            {0x2A2326, 0x433A3E, 0x1A1517, 0xFF7A2E, 0xFFC93A, 0xFF9A2E}, {0xE6EEF5, 0xFFFFFF, 0xB9C8D6, 0xFF9CB8, 0x7FA8C8, 0x9FE0FF}};
    private static final int MINER = 1, GEMMY = 2, LAVA = 3, SNOWY = 4;
    /** What flies up in the scream of each kind of mole. */
    private static final int[][] SCREAMS = {{0x5CF2E6, 0xC8FFFA, 0x2FA8B8}, {0xFFD23C, 0x6FE8FF, 0x4ADE80, 0x9A9A9A}, {0xD79CFF, 0xF3E0FF, 0x9A5CFF}, {0xFFE07A, 0xFF9A2E, 0xE8361E}, {0xFFFFFF, 0xD2F4FF, 0x9FE0FF}};
    private static final String[] GLOWING = {"A....A......", ".A..AA..A...", ".AAAA..AA...", "...AA.AA..A.", "...A.AA.AAA.", "..AA..AAA...", "..A....A...."};

    /** A mole digs itself out, takes a deep breath and screams a column of sound into the sky. Then it goes home. */
    static void mole(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, MOLES.length - 1);
        int[] c = MOLES[kind];
        float roar = 1.1f, loud = smooth(part(t, roar, roar + 0.08f)) * (1 - smooth(part(t, 2.08f, 2.25f))), breath = smooth(part(t, 0.78f, 1.02f)) * (1 - part(t, roar, roar + 0.1f));
        float up = back(part(t, 0.36f, 0.72f)) - in(part(t, 2.42f, 2.8f)), hole = back(part(t, 0.02f, 0.3f)) * (1 - in(part(t, 2.95f, 3.36f)));
        b.push().move(0, 0, -12);
        burrow(b, t, hole, t < 0.8f || t > 2.4f ? 1 : loud);
        Stage.debris(b, t - 0.34f, 22, 46, 74, 4 * (1 - part(t, 1.1f, 1.4f)), 101, Stage.EARTH);
        Stage.debris(b, t - 2.42f, 26, 46, 80, 4 * (1 - part(t, 3.1f, 3.35f)), 103, Stage.EARTH);
        Stage.smoke(b, t - 0.32f, 10, 28, 8, 0xC9B79A, 0.5f, 105);
        Stage.smoke(b, t - 2.45f, 10, 28, 8, 0xC9B79A, 0.5f, 107);
        if (up > 0.02f) {
            b.push().move(0.9f * wave(t, 15) * loud, -62 * (1 - up), 0).size(1.2f + 0.12f * breath);
            digger(b, t, kind, c, loud, 42 * loud + 12 * breath);
            b.pop();
        }
        // air goes in, then the sound goes out
        Stage.shock(b, breath > 0.05f && t < roar ? 1 - part(t, 0.8f, 1.08f) : 0, 46, 5, c[5]);
        for (int i = 0; i < 4; i++) Stage.shock(b, (t - roar - i * 0.24f) / 0.5f, 74, 9, c[5]);
        Stage.flash(b, t - roar, 40, 90, c[5]);
        b.push().move(0, 52, 3);
        Stage.column(b, 12, 74, c[5], 0.45f * loud);
        Stage.sparks(b, t, 18, 3, 20, 70, 220, 4 * loud, 109, SCREAMS[kind]);
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 8; i++) {
            float q = part(t, roar + i * 0.13f, roar + i * 0.13f + 0.6f), a = 0.95f * (1 - part(q, 0.6f, 1));
            if (q > 0 && q < 1) wheel(b, 72 * q, 8 + 18 * q, 3.4f * (1 - 0.5f * q), 2.4f, i * 18 + 60 * q, alpha(c[5], a), alpha(mix(c[5], 0xFFFFFF, 0.55f), a));
        }
        b.bright(false).skin(GRAIN).pop();
        b.pop();
        Stage.quake(b, t - roar, 46, 10, Stage.EARTH[0], Stage.EARTH[1]);
        Stage.quake(b, t - roar - 0.48f, 46, 8, Stage.EARTH[0], Stage.EARTH[1]);
        // the spirit is pushed aside by the earth, and later the scream takes it along
        float aside = out(part(t, 0.08f, 0.34f)), fly = part(t, roar + 0.04f, roar + 0.9f), away = smooth(fly);
        if (fly < 1) {
            b.push().move(-27 * aside * (1 - away), 16 + 7 * hill(part(t, 0.08f, 0.34f)) + 94 * away, 8 * aside - 17 * away).turnY(130 * part(t, 0.4f, 0.55f)).turnZ(10 * hill(part(t, 0.08f, 0.34f)) - 760 * fly).size(1 - 0.5f * fly).move(0, -16, 0);
            Stage.doll(b, 0xDDF3FF, 0.8f, t < 0.4f ? 60 : 150, t < 0.4f ? 60 : 150, 30 * fly, t > 0.4f);
            b.pop();
        }
        b.push().move(0, 108, -9);
        bloom(b, part(t, roar + 0.88f, roar + 1.4f), 44, 26, 4.4f, 95, 0xDDF3FF, c[5], 0xFFFFFF);
        b.pop();
    }

    /** A round pile of earth with a hole in it. k makes it grow, shake lets the blocks jump. */
    private static void burrow(Brush b, float t, float k, float shake) {
        if (k <= 0.02f) return;
        Stage.plate(b, 0.3f, 20 * k, 0.5f, 0x2A1C12);
        for (int i = 0; i < 24; i++) {
            boolean first = i < 14;
            float s = first ? rnd(i + 3, 8, 11) : rnd(i + 3, 4, 7);
            b.push().turnY(first ? i * 360 / 14f + 8 * rnd(i) : i * 36 + 20 * rnd(i)).move(0, -s * (1 - k), first ? 21.5f * k : 31 * k).turnX(-16).turnY(30 * rnd(i + 50));
            b.on(0, -2 + 1.3f * shake * Math.max(0, wave(t + i * 0.13f, 6)), 0, s, s * rnd(i + 20, 0.6f, 1), s, Stage.EARTH[i % 3]).pop();
        }
    }

    /** The mole down to its hips, 36 high. loud opens its mouth, tilt lays the head back. */
    private static void digger(Brush b, float t, int kind, int[] c, float loud, float tilt) {
        b.skin(FUR).on(0, -6, 0, 25, 24, 19, c[0]).on(0, 18, -0.4f, 21, 5, 16, c[0]).on(0, -4, 1.4f, 15, 20, 17.4f, c[1]);
        if (kind == LAVA) b.skin(SMOOTH).bright(true).pixels(GLOWING, -7.2f, 1, 10.2f, 1.2f, 0, mix(c[5], 0xFFF3B0, 0.4f + 0.4f * wave(t, 1.5f))).bright(false);
        if (kind == GEMMY) for (int i = 0; i < 5; i++) Props.crystal(b, -8 + 4 * i, 12 + 3 * (i % 2), -8.6f, 4.4f, 15 + 5 * (i % 2), 38, 180 + (i - 2) * 16, 0xB98CFF, 0xF3E0FF);
        b.skin(FUR).push().move(0, 22, 0).turnX(-tilt).turnY(5 * wave(t, 0.8f) * (1 - loud));
        b.on(0, 0, 0, 20, 13, 16, c[0]).on(0, 13, -0.5f, 15, 1.8f, 12, c[2]).on(0, 4, 10, 10.6f, 6.4f, 6, c[1]);
        // the nose is a star
        b.skin(SMOOTH).bright(loud > 0);
        for (int i = 0; i < 8; i++) b.push().move(0, 7.4f, 13.6f).turnZ(i * 45 + 22.5f).on(0, 1, 0, 1.7f, 3.3f + 0.5f * wave(t + i * 0.12f, 2) + 1.3f * loud, 1.3f, i % 2 == 0 ? c[3] : shade(c[3], 0.86f)).pop();
        b.cube(0, 7.4f, 13.9f, 3.2f, 3.2f, 1.7f, mix(c[3], 0xFFFFFF, 0.35f)).bright(true);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 7.3f, 8.8f, 8.05f, 2.6f, 2.6f - 1.4f * loud, 0.3f, mix(0x14101A, c[5], loud)).push().move(s * 7.2f, 11, 8.2f).turnZ(s * 18).cube(0, 0, 0, 5, 1.3f, 0.6f, c[2]).pop();
        b.bright(false).on(-1.35f, 2.2f, 12.2f, 2.3f, 2.2f, 1, 0xFFFFFF).on(1.35f, 2.2f, 12.2f, 2.3f, 2.2f, 1, 0xF1ECDD);
        b.push().move(0, 3.6f, 7).turnX(52 * loud).on(0, -2.4f, 3, 9.6f, 2.4f, 7.4f, c[2]).on(0, -0.02f, 3, 7.4f, 0.3f, 6, 0xC2405A).pop();
        if (kind == MINER) {
            b.skin(METAL).on(0, 13, 0, 21.4f, 2, 18.4f, 0xE8A21E).on(0, 15, 0, 17, 4.6f, 14, 0xFFD23C).on(0, 19.6f, 0, 5, 1, 14.4f, 0xE8A21E).on(0, 14.6f, 8, 5, 4.6f, 3, 0x5B6270);
            b.bright(true).cube(0, 16.9f, 9.6f, 3.4f, 3.4f, 0.6f, 0xFFFFFF).bright(false).glow(0, 16.9f, 11, 26, 0xFFF3B0, 0.7f);
        }
        if (kind == SNOWY) {
            for (int s = -1; s <= 1; s += 2) b.skin(FUR).cube(s * 11, 7, -1, 3.6f, 8, 8, 0xFF7AA0).cube(s * 11.6f, 7, -1, 3.4f, 5.4f, 5.4f, 0xFF9CB8);
            b.on(0, 14.9f, -1, 22, 1.6f, 3, 0xD9527F).on(-10.6f, 9, -1, 1.6f, 6, 3, 0xD9527F).on(10.6f, 9, -1, 1.6f, 6, 3, 0xD9527F);
        }
        b.pop();
        // arms like shovels
        for (int s = -1; s <= 1; s += 2) {
            b.skin(FUR).push().move(s * 12.4f, 17, 2).turnZ(s * (16 + 58 * loud)).turnX(-24 + 14 * loud).on(0, -13, 0, 7.4f, 14, 8, c[0]).move(0, -14, 2).skin(SMOOTH).on(0, -3, 2, 12.6f, 5, 10, c[3]);
            for (int i = 0; i < 4; i++) b.on(-4.8f + 3.2f * i, -2.6f, 9.4f, 2.1f, 2.6f, 6.4f + (i == 1 || i == 2 ? 1.6f : 0), c[4]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    private static final int[][] GEMS = {{0x9A4DFF, 0xE3C8FF, 0x5B1FB8}, {0x39B8FF, 0xD2F4FF, 0x1463B0}, {0xFF3B57, 0xFFD0D6, 0x9E1230}, {0x2FD680, 0xD2FFE6, 0x0E7A48}};
    private static final int RAINBOW = 4;
    private static final String[] SIGNS = {"A.A.AAA..A.A", "AAA..A..AAA.", "A.A.AA...A.A"};

    /** A dark stone lifts the spirit up, a gem closes around it, turns faster and faster and bursts. */
    static void gem(Brush b, float t, Motion m) {
        int main = m.style == RAINBOW ? mix(hue(t * 0.55f), 0xFFFFFF, 0.22f) : m.color;
        int[] c = m.style < GEMS.length ? GEMS[m.style] : new int[]{main, mix(main, 0xFFFFFF, 0.75f), shade(main, 0.6f)};
        float boom = 1.65f, age = t - boom, s = part(t, 0.5f, boom), spin = 120 * s + 1000 * s * s * s;
        b.push().turnY(t * 50);
        Stage.ground(b, RUNES, 0.4f, 104 * out(part(t, 0.2f, 0.55f)), c[0], (0.5f + 0.5f * s) * (1 - part(age, 0.15f, 0.7f)));
        b.pop();
        Stage.debris(b, t - 0.08f, 16, 46, 60, 3.6f * (1 - part(t, 0.8f, 1.05f)), 131, Stage.EARTH);
        if (age < 0) {
            float up = back(part(t, 0.06f, 0.4f)), held = smooth(part(t, 0.4f, 0.7f)), grow = back(part(t, 0.4f, 0.68f)), y = 47 + 2.5f * wave(t, 0.7f) * (1 - s);
            altar(b.push().move(0.6f * wave(t, 17) * s, -18 * (1 - up), 0), c, held * (0.6f + 0.4f * s));
            b.pop();
            b.push().move(0, 16 * up + 20 * held, 0).turnY(spin * 0.6f).size(1 - 0.38f * held);
            Stage.doll(b, mix(0xDDF3FF, 0xFFFFFF, s), 0.8f, 150 * held, 150 * held, 0, true);
            b.pop();
            b.push().move(0, y, 0).size(Math.max(0.01f, grow) * (1 + 0.2f * in(part(s, 0.75f, 1)))).turnY(spin);
            jewel(b, c, 5 * s);
            for (int i = 0; i < 6; i++) {
                splinter(b.push().turnY(i * 60 - spin * 1.7f).move(0, 7 * wave(t + i / 6f, 0.8f), 24 - 5 * s), 6, i % 2 == 0 ? c[0] : c[1]);
                b.pop();
            }
            b.pop();
            // light breaks out, more and more of it
            b.push().move(0, y, 0).light(true);
            for (int i = 0; i < 10; i++) {
                float k = part(s, 0.25f + i * 0.06f, 0.4f + i * 0.06f);
                if (k <= 0) continue;
                b.push().turnY(i * 137 + spin * 0.35f).turnX(30 + 110 * rnd(i + 7)).tube(4, 8, 1, alpha(c[1], 0.7f), 20 + 60 * k, 3 + 6 * k, 0x01000000 | c[0]);
                b.pop();
            }
            b.light(false).pop();
            b.glow(0, y, 0, 50 + 80 * s, c[0], 0.3f + 0.6f * s);
            return;
        }
        b.push().move(0, 46, 0);
        Stage.flash(b, age, 0, 150, mix(c[0], 0xFFFFFF, 0.5f));
        Stage.shock(b, age / 0.5f, 78, 9, c[1]);
        bloom(b, age / 0.95f, 84, 54, 6, 21, c[0], c[1], 0xFFFFFF, c[2]);
        bloom(b, (age - 0.04f) / 0.7f, 36, 30, 4, 23, 0xFFFFFF, c[1]);
        float k = out(part(age, 0, 1.15f)), size = 1 - part(age, 0.75f, 1.18f);
        for (int i = 0; i < 14 && size > 0; i++) {
            splinter(b.push().turnY(i * 137).turnX(20 + 130 * rnd(i + 3)).move(0, 10 + 48 * k, 0).turnX(rnd(i, 100, 400) * age).turnZ(i * 50), rnd(i + 9, 7, 13) * size, i % 3 == 0 ? c[1] : c[0]);
            b.pop();
        }
        b.pop();
        Stage.quake(b, age, 46, 12, Stage.EARTH[0], Stage.EARTH[1]);
        Stage.shock(b, (age - 0.06f) / 0.5f, 84, 12, c[0]);
        Stage.debris(b, age, 30, 66, 84, 7 * (1 - part(age, 0.85f, 1.2f)), 27, 0x2C2838, 0x231F2E, 0x4A4462);
        // small crystals grow where the stone was
        for (int i = 0; i < 7; i++) {
            float g = back(part(age, 0.12f + 0.04f * i, 0.36f + 0.04f * i)) * (1 - in(part(t, 2.5f, 2.82f))), a = i * 51.4f;
            if (g > 0.02f) Props.crystal(b, sin(a) * 15, 0, cos(a) * 15, 4.6f * g, (12 + 5 * (i % 2)) * g, 24, a, c[0], c[1]);
            Props.glint(b, sin(a) * 19, 12 + 5 * (i % 2), cos(a) * 19, 11 * g, t * 1.4f, i + 140, 0xFFFFFF);
        }
    }

    /** The stone under the gem, 16 high, with signs that light up. */
    private static void altar(Brush b, int[] c, float power) {
        b.on(0, 0, 0, 35, 5, 35, 0x2C2838).on(0, 5, 0, 26, 8, 26, 0x231F2E).on(0, 13, 0, 31, 3, 31, 0x37324A).skin(SMOOTH);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).bright(false).on(13.4f, 5, 13.4f, 4, 8, 4, 0x4A4462).bright(true).pixels(SIGNS, -11.4f, 6.2f, 13.06f, 1.9f, 0, mix(0x3A3450, c[0], power)).pop();
        b.bright(false).skin(GRAIN);
    }

    /** A long gem with two points, 52 high, the middle at 0. Its ends move apart by gap and show the light inside. */
    private static void jewel(Brush b, int[] c, float gap) {
        b.skin(GEM).bright(true);
        b.taper(0, -27 - gap, 0, 1.5f, 1.5f, 15.9f, 20, 20, c[2]);
        b.taper(0, 11 + gap, 0, 20, 20, 18, 1.5f, 1.5f, c[0]);
        b.on(0, -11, 0, 19, 22, 19, alpha(c[0], 0.34f)).on(0, -11.4f - gap, 0, 21.4f, 1.6f, 21.4f, c[1]).on(0, 10 + gap, 0, 21.4f, 1.6f, 21.4f, c[1]);
        b.bright(false).skin(GRAIN);
    }

    /** A small pointed piece of a gem, 2 h high. */
    private static void splinter(Brush b, float h, int color) {
        b.skin(GEM).bright(true);
        b.taper(0, 0.02f, 0, h * 0.6f, h * 0.6f, h, 0.3f, 0.3f, color);
        b.taper(0, -h, 0, 0.3f, 0.3f, h, h * 0.6f, h * 0.6f, shade(color, 0.8f));
        b.bright(false).skin(GRAIN);
    }

    /** For every kind of idol: stone, light and dark stone, glow, armor. */
    private static final int[][] IDOLS = {{0x7D848E, 0x9BA3AE, 0x565C66, 0x6FD8FF, 0xE8B83A}, {0x5F7A4A, 0x7F9A5E, 0x3F5433, 0xB8FF6A, 0xC98A4A}, {0xE8A82A, 0xFFD042, 0xB97A18, 0x4FF0E0, 0x2FA8B8},
            {0x5A2A30, 0x7A3A40, 0x3C1A20, 0xFF9A2E, 0x8A8F98}, {0x4FAE5F, 0x7AD07F, 0x2F7A42, 0xFFE07A, 0xFF9CC2}};
    private static final int FROGS = 4;
    /** The three faces, from the bottom to the top: one cries, one laughs, one is angry. */
    private static final String[][] FACES = {{"...............", ".aBBB.....BBBa.", "aaBBB.....BBBaa", "..B.B.....B.B..", "..B.B.....B.B..", "..B.........B..", "....aaaaaaa....", "...aaaaaaaaa...", "..aaa.....aaa..", "..............."},
            {"..BBB.....BBB..", ".B...B...B...B.", ".B...B...B...B.", "...............", "...............", ".aaaaaaaaaaaaa.", ".accccccccccca.", "..aBBBBBBBBBa..", "...aBBBBBBBa...", "....aaaaaaa...."},
            {"aa...........aa", ".aaa.......aaa.", "..BBa.....aBB..", "..BBB.....BBB..", "...............", "...............", "..aaaaaaaaaaa..", "..acacacacaca..", "..acacacacaca..", "..aaaaaaaaaaa.."}};

    /** An idol of three masks swallows the spirit, charges behind its armor and bursts. The masks fly off, each its own way. */
    static void idol(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, IDOLS.length - 1);
        int[] c = IDOLS[kind];
        float boom = 1.65f, age = t - boom, power = part(t, 0.7f, boom);
        Stage.debris(b, t - 0.1f, 20, 48, 70, 4 * (1 - part(t, 0.9f, 1.15f)), 151, Stage.EARTH);
        Stage.smoke(b, t - 0.1f, 9, 28, 8, 0xC9B79A, 0.5f, 153);
        if (age < 0) {
            float up = back(part(t, 0.08f, 0.46f));
            b.push().move(wave(t, 16) * Math.max(0.9f * (1 - up), 1.3f * power * power), -58 * (1 - up), -12).size(1 + 0.12f * in(power));
            b.on(0, 0, 0, 27, 4, 20, c[2]);
            for (int i = 0; i < 3; i++) {
                mask(b.push().move(0, 4 + 15.6f * i, 0).turnY(3 * wave(t + i * 0.3f, 0.7f)), kind, i, c, part(t, 0.5f + i * 0.16f, 0.58f + i * 0.16f));
                b.pop();
            }
            // feathers on top
            for (int i = -2; i <= 2; i++) b.push().move(0, 49.6f, -3).turnZ(-i * 25 + 2 * wave(t + i * 0.2f, 0.8f)).on(0, 1, 0.02f * i, 4.6f, 14 - 2 * Math.abs(i), 1.5f, i % 2 == 0 ? c[4] : c[1]).on(0, 14 - 2 * Math.abs(i), 0.02f * i, 3.4f, 3.4f, 1.7f, c[3]).pop();
            b.pop();
            b.push().move(0, 0, -12);
            for (int i = 0; i < 10; i++) {
                float come = back(part(t, 0.62f + i * 0.03f, 0.95f + i * 0.03f)), old = b.fade(Math.min(1, come * 2));
                b.push().move(0, i < 5 ? 9 : 31, 0).turnY(i * 72 + (i < 5 ? 1 : -1) * (90 * t + 420 * power * power)).move(0, 0, lerp(62, 25 - 4 * power, come));
                b.skin(METAL).on(0, 0, 0, 10, 13, 1.5f, c[4]).on(0, 1.5f, 0.1f, 7, 10, 1.6f, c[1]).bright(true).cube(0, 6.5f, 0.9f, 3, 3, 0.8f, c[3]).bright(false).skin(GRAIN).pop();
                b.unfade(old);
            }
            // it draws light into itself
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 24; i++) {
                float q = fract(t * 1.4f + rnd(i));
                b.push().move(0, 28, 0).turnY(i * 137 + 120 * q).move(0, rnd(i + 30, -26, 40) * (1 - q), 58 * (1 - q)).cube(0, 0, 0, 3 * hill(q) * Math.min(1, power * 5), i % 3 == 0 ? 0xFFFFFF : c[3]).pop();
            }
            b.bright(false).skin(GRAIN).pop();
            b.glow(0, 30, -4, 40 + 80 * power, c[3], 0.7f * power);
            float step = smooth(part(t, 0.08f, 0.4f)), pull = in(part(t, 0.85f, 1.42f));
            if (pull < 1) {
                b.push().move(25 * step * (1 - pull), 23 * pull, lerp(10 * step, -4, pull)).turnY(-140 * part(t, 0.3f, 0.5f)).turnZ(300 * pull).size(1 - 0.92f * pull);
                Stage.doll(b, 0xDDF3FF, 0.8f, 150 * step, 150 * step, 30 * pull, true);
                b.pop();
            }
            return;
        }
        Stage.ground(b, BURNT, 0.3f, 90 * out(age * 6), 0xFFFFFF, 1 - part(t, 2.7f, 3.05f));
        Stage.impact(b, age, 100, c[3], Stage.EARTH);
        Stage.debris(b, age, 26, 62, 92, 7 * (1 - part(age, 0.95f, 1.25f)), 71, c[0], c[1], c[2]);
        b.push().move(0, 28, -12);
        bloom(b, age / 0.7f, 64, 44, 7, 73, c[3], mix(c[3], 0xFFFFFF, 0.6f), c[2]);
        b.pop();
        for (int i = 0; i < 3; i++) {
            float k = age / (0.74f + 0.13f * i);
            // a trail of smoke and sparks
            for (int j = 1; j < 9 && k > 0; j++) {
                float at = Math.min(k, 1) - j * 0.06f, a = 1 - part(k, 0.9f, 1.3f);
                if (at > 0 && a > 0) course(b.push(), i, at).turnY(j * 50).cube(0, 0, 0, (6.6f - 0.6f * j) * a, j % 2 == 0 ? c[3] : 0x3A3642).pop();
            }
            course(b.push(), i, Math.min(k, 1));
            if (k < 1) mask(b.turnY((i - 1) * 34).turnZ((i - 1) * -14 + 10 * wave(t + i * 0.3f, 2)).size(1 - 0.15f * k).move(0, -7.5f, 0), kind, i, c, 1);
            else bloom(b, (k - 1) / 0.6f, 40, 24, 5, 160 + i, c[3], c[1], 0xFFFFFF, c[0]);
            b.pop();
        }
        // a small flame is left, then it goes out
        float calm = back(part(age, 0.45f, 0.7f)) * (1 - in(part(t, 2.65f, 3)));
        if (calm > 0.03f) Props.fire(b, 0, 0, -12, 9 * calm, 22 * calm, t, 79, new int[]{0xFFFFFF, mix(c[3], 0xFFFFFF, 0.5f), c[3], shade(c[3], 0.6f)});
        if (calm > 0.03f) b.glow(0, 9, -12, 34 * calm, c[3], 0.5f);
    }

    /** Goes to where mask i is after k of its way: to the left, up, and to the right. */
    private static Brush course(Brush b, int i, float k) {
        return b.move(i == 1 ? 9 * sin(k * 420) : (i - 1) * 64 * k, 11.5f + 15.6f * i + (i == 0 ? 38 : i == 1 ? 74 : 26) * k + (i == 1 ? 0 : 6 * sin(k * 480)), -12 + (i == 1 ? -10 : 14) * k);
    }

    /** One mask, 20 wide and 15 high, it stands on 0. glow lights up its eyes. */
    private static void mask(Brush b, int kind, int i, int[] c, float glow) {
        b.on(0, 0, 0, 20, 15, 13, c[0]).on(0, 13.2f, 0, 21.6f, 2.2f, 14.6f, c[1]).on(0, 5.4f, 7, 3.6f, 5.6f, 3, c[1]).on(0, 5.2f, 7.4f, 5, 2, 3.2f, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 11, 3, 0, 3, 8.6f, 8, c[1]).on(s * 12.9f, 1, 0, 1.2f, 4, 4, c[4]);
            if (kind == FROGS) b.on(s * 7.6f, 11.4f, 4.6f, 6.6f, 6, 8, c[1]).on(s * 7.6f, 12.8f, 8.7f, 3, 3, 0.4f, 0x14301C);
        }
        b.skin(SMOOTH).bright(true).pixels(FACES[i], -9, 1, 6.56f, 1.2f, 0, shade(c[2], 0.5f), mix(shade(c[2], 0.7f), c[3], glow), 0xF6EFD9).bright(false).skin(GRAIN);
    }
}
