package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * What happens where somebody was beaten. 0, 0, 0 is the ground there, +z points to the winner, t is
 * the time since then. Everything has to be gone at the end of the time given in the wardrobe.
 */
final class Kills {
    private Kills() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.kill("stomp", "Giant frog", 2.6f, Kills::stomp).moment(0.41f).style("Green", 0x4ADE80).style("Orange", 0xDB7F43).style("Snow", 0xC4D2D8, 0xD8414F).style("Jungle", 0x4C8A4A, 0xFF9CC2)
                .style("Gold", 0xFFC42E, 0xFFF0B0).style("Toad king", 0x927044, 0xFFC93A).style("Void", 0x2C1D52, 0xB072FF).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.kill("slash", "Samurai cut", 2.15f, Kills::slash).moment(0.115f).style("Sakura", 0xFF3D5E, 0xFFB3CD).style("White", 0xF4F8FF, 0x14161C).style("Red maple", 0xE8331E, 0xFF8A2A)
                .style("Void", 0x9A3DFF, 0x0A0214).style("Lightning", 0x4FB4FF, 0xFFE95C).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.kill("lightning", "Lightning", 2.2f, Kills::lightning).moment(0.29f, 44).style("Blue", 0xA9C4FF).style("Purple", 0x9A5CFF, 0xE9D6FF).style("Yellow", 0xFFD23C, 0xFFF3B0)
                .style("Red", 0xFF5236, 0xFFB03A).style("Green", 0x62F07A, 0xC6FF5A).style("Theme", 0x4ADE80, 0xFFFFFF);
        Wardrobe.kill("blades", "Falling swords", 2.9f, Kills::blades).moment(0.45f, 40).style("Theme", 0x4ADE80, 0xFFFFFF).style("Steel", 0xC9D1DC, 0xB98A3E).style("Diamond", 0x4FE3DC, 0xC9FFFA)
                .style("Netherite", 0x4A4148, 0xE0A93A).style("Gold", 0xFFCB3A, 0xFF3D5E).style("Laser", 0xFF3DC8, 0x3DF0FF);
        Wardrobe.kill("dragon", "Dragon", 3.2f, Kills::dragon).moment(0.52f, 50).style("Red", 0xD93A2B, 0xFFB52E).style("Night", 0x3A2C66, 0xC05CFF).style("Ice", 0x6FB8E8, 0xF2FBFF)
                .style("Gold", 0xF0B429, 0xFFF3C4).style("Jade", 0x2FA27A, 0xFF9CC2).style("Bone", 0xE6DFCB, 0x35C4E8);
        Wardrobe.kill("blackhole", "Black hole", 3, Kills::hole).moment(0.3f).style("Purple", 0x9A5CFF, 0x010003).style("White hole", 0xFFFFFF, 0x2F6BFF).style("Red", 0xE0301E, 0xFFF0C0)
                .style("Galaxy", 0x3F6BFF, 0xFF7AD0).style("Theme", 0x4ADE80, 0x030303);
        Wardrobe.kill("meteor", "Meteor", 2.45f, Kills::meteor).moment(0.17f, 40).style("Fire", 0xFF8A2A, 0x4A332C).style("Ice comet", 0x9BD3F2, 0xEFFCFF).style("Emerald", 0x35E87A, 0x5A6660)
                .style("End stone", 0xE0DDA0, 0xA94DFF).style("Theme", 0x4ADE80, 0x3E3A44);
        Farewells.list();
        Blasts.list();
        Storms.list();
    }

    /** Kinds of the giant frog with something of their own. */
    private static final int SNOW = 2, JUNGLE = 3, GOLD = 4, KING = 5, VOID = 6;
    /** Skin of the giant frog, its dark and light parts, belly, line of the mouth, white of the eyes, pupils, cheeks; the last one is the shock wave. */
    private static final int[][] FROGS = {
            {0x4ADE80, 0x1FA55A, 0x8CF7B2, 0xDCFFE6, 0x17683A, 0xFBFFF4, 0x0D2017, 0xFF9DB4, 0x8CFFB4},
            {0xDB7F43, 0xA5522A, 0xF4AC6C, 0xF7E6C6, 0x6B3218, 0xFFFBEF, 0x2A140A, 0xFF8F7A, 0xFFB46A},
            {0xC4D2D8, 0x8799A3, 0xEAF3F6, 0xFFFFFF, 0x566872, 0xFFFFFF, 0x17222B, 0xFFB3C4, 0xCFF1FF},
            {0x4C8A4A, 0x2C5B33, 0x86B84F, 0xE2D59B, 0x1D3E22, 0xFFF6D2, 0x1A1A0E, 0xE88B5C, 0xB6F06A},
            {0xFFC42E, 0xD08A1C, 0xFFE68A, 0xFFF4C2, 0x8F5A10, 0xFFFFFF, 0x4A2B06, 0xFFA24A, 0xFFE07A},
            {0x927044, 0x614727, 0xB8935A, 0xE8D6A8, 0x3E2B15, 0xFFE98C, 0x1F1408, 0xD98A5E, 0xFFD36A},
            {0x2C1D52, 0x180F31, 0x4C318C, 0x3B2A70, 0x0B0618, 0xB9FBFF, 0x2B0F5C, 0xB64DFF, 0xB072FF}};
    /** What flies around when it lands: soil and grass first. */
    private static final int[][] SPLASH = {Stage.EARTH, {0x7A4E2E, 0xB9783E, 0x5E3A22, 0xD9A05A}, {0xC9DCE6, 0xFFFFFF, 0xA9C6D6, 0xE6F4FA}, {0x6B4A2C, 0x4F9A3A, 0x86B84F, 0x3B6B30},
            {0xD9962A, 0xFFD95E, 0xFFC42E, 0xFFF0B0}, {0x8A6A48, 0x6F9A46, 0xFFC93A, 0xE8364F}, {0x20143C, 0x6A3FD0, 0x3B2A70, 0xB9FBFF}};

    /** A giant frog falls from the sky, catches the spirit with its tongue, swallows it and jumps away. */
    static void stomp(Brush b, float t, Motion m) {
        float land = 0.34f, age = t - land, leave = part(t, 2.05f, 2.55f), p = Math.min(1, t / land);
        int kind = m.style;
        int[] c = kind < FROGS.length ? FROGS[kind] : new int[]{m.color, shade(m.color, 0.62f), mix(m.color, 0xFFFFFF, 0.42f), mix(m.color, 0xFFFFFF, 0.84f), shade(m.color, 0.36f), 0xFFFFFF, 0x14121A, mix(m.color, 0xFF6F8F, 0.6f), mix(m.color, 0xFFFFFF, 0.3f)};
        int[] pieces = kind < SPLASH.length ? SPLASH[kind] : Stage.EARTH;
        Stage.ground(b, BURNT, 0.3f, 74 * out(age * 6), 0xFFFFFF, age > 0 ? 1 - part(t, 2.1f, 2.6f) : 0);
        if (age < 0) {
            Stage.ground(b, SOFT, 0.35f, 26 + 44 * p, 0x000000, 0.3f + p * 0.6f);
            Stage.doll(b, 0xDDF3FF, 0.7f, 150 + 14 * wave(t, 7), 150 - 14 * wave(t, 7), 0, true);
        }
        float y = age < 0 ? 170 * (1 - p * p) : 190 * leave * leave, crouch = hill(part(t, 1.82f, 2.12f)), gulp = hill(part(t, 1.2f, 1.5f));
        // it is squeezed when it lands and stretched when it falls or jumps
        float q = age < 0 ? 0.2f * p : -0.62f * (float) (Math.exp(-6.5f * age) * Math.cos(17 * age)) - 0.34f * crouch + 0.22f * Math.min(1, leave * 4);
        Stage.rush(b, y + 40, 30, 90, c[8], 0.4f * (age < 0 ? p : hill(leave)));
        // the spirit gets away for a moment, seen from the frog
        float look = 48 * smooth(part(t, 0.62f, 0.85f)) * (1 - smooth(part(t, 1.45f, 1.75f))), lick = part(t, 0.98f, 1.24f), tongue = lick < 0.4f ? out(lick / 0.4f) : 1 - in((lick - 0.4f) / 0.6f);
        float flee = part(t, 0.5f, 0.98f), far = lick < 0.4f ? 64 : lerp(30, 64, tongue);
        if (flee > 0 && lick < 0.94f) {
            b.push().turnY(48).move(3 * wave(t, 3), lerp(4, 19, out(flee)), far * (0.55f + 0.45f * out(flee))).turnY(150).turnZ(10 * wave(t, 4)).size(0.42f * out(flee * 4));
            Stage.doll(b, 0xDDF3FF, 0.85f, 120 + 40 * wave(t, 5), 120 - 40 * wave(t, 5), 30 * wave(t, 4), true);
            b.pop();
        }
        float old = b.fade(1 - part(leave, 0.6f, 1)), wide = 6 * (1 + 0.1f * gulp) / (float) Math.sqrt(1 + q);
        b.push().move(0, y, 0).turnY(look).size(wide, 6 * (1 + q), wide);
        giantFrog(b, t, c, kind, 0.8f * Math.max(hill(part(t, 0.9f, 1.32f)), 0.5f * hill(part(t, 0.5f, 0.68f))), lick > 0 && lick < 1 ? 5.4f * tongue : 0, gulp);
        b.pop();
        b.unfade(old);
        Stage.impact(b, age, 84, c[8], pieces);
        // the jump away leaves a wave, too
        Stage.shock(b, (t - 2.05f) / 0.45f, 54, 7, c[8]);
        if (kind == GOLD || kind == KING) for (int i = 0; i < 9; i++) Props.glint(b, sin(i * 137) * 34, 8 + 44 * rnd(i + 5), cos(i * 137) * 34, 10 * (1 - leave) * Math.min(1, Math.max(0, age * 4)), t * 1.5f, i + 40, 0xFFF6D0);
        if (kind == VOID && age > 0) Stage.sparks(b, t, 26, 26, 46, 70, 160, 2.4f * (1 - leave), 60, 0xB072FF, 0x7DF3FF, 0x6A3FD0);
    }

    /** Points on the back, and stars on the skin of the frog of the void. */
    private static final String[] STARS = {"A.......", ".....B..", "........", "..A.....", "......A."};

    /** The frog of the finisher; it sits on 0, 0, 0, looks to +z and is about 9 wide. tongue: how far it reaches out of the mouth, puff: how thick the throat is. */
    static void giantFrog(Brush b, float t, int[] c, int kind, float mouth, float tongue, float puff) {
        Pic skin = kind == GOLD ? METAL : kind == KING ? SCALES : GRAIN;
        float breath = 0.12f * wave(t, 0.7f);
        b.skin(skin).bright(kind == GOLD);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 3.9f, 0, -1.4f, 2.4f, 2.9f, 4.2f, c[1]);
            b.on(s * 4.2f, 0, 1.4f, 2.5f, 0.7f, 2.8f, c[0]);
            b.on(s * 2.7f, 0, 3.2f, 1.4f, 2, 1.4f, c[0]);
            b.on(s * 2.7f, 0, 3.7f, 2, 0.5f, 1.6f, c[2]);
            // toes
            b.on(s * 2.1f, 0, 4.7f, 0.5f, 0.4f, 0.6f, c[2]).on(s * 3.3f, 0, 4.7f, 0.5f, 0.4f, 0.6f, c[2]);
        }
        b.on(0, 0.4f, -0.4f, 6.8f, 3.4f + breath, 6.4f, c[0]);
        b.on(0, 0.6f, 2.7f, 5, 2.4f, 0.5f + puff, c[3]);
        if (kind == JUNGLE) for (int s = -1; s <= 1; s++) b.on(s * 2, 3.78f + breath, -1.8f, 0.8f, 0.14f, 3.4f, c[2]);
        else b.on(-1.6f, 3.78f + breath, -2, 1.5f, 0.12f, 1.4f, c[1]).on(1.3f, 3.78f + breath, -2.4f, 1.1f, 0.12f, 1.1f, c[1]);
        if (kind == KING) {
            // warts, and a red cape with fur
            for (int i = 0; i < 6; i++) b.on(-2.6f + i * 1.05f, 3.7f + breath, -0.4f - 1.1f * (i % 3), 0.6f, 0.4f, 0.6f, c[2]);
            b.skin(FUR).box(-3.7f, 0.2f, -4.1f, 7.4f, 3.7f, 0.4f, 0xC4243A).on(0, 3.3f, -3.3f, 7.8f, 0.9f, 1.6f, 0xFFF7E6).skin(skin);
        }
        if (kind == VOID) for (int s = 0; s < 4; s++) b.push().turnY(s * 90).pixels(STARS, -2.8f, 0.9f, s % 2 == 0 ? s == 0 ? 3.7f : 3.65f : 3.45f, 0.62f, 0, 0xFFFFFF, 0x7DF3FF).pop();
        // head: the jaw stays, the top opens
        b.push().move(0, 3 + breath, 0.2f);
        if (kind == SNOW) b.skin(FUR).on(0, -0.5f, 0.3f, 8, 1, 6.9f, 0xD8414F).on(2.2f, -2.4f, 3.9f, 1.4f, 2.4f, 0.4f, 0xD8414F).on(2.2f, -2.7f, 3.9f, 1.4f, 0.4f, 0.4f, 0xFFFFFF).skin(skin);
        b.on(0, 0, 0.4f, 7.6f, 1.2f, 6.4f, c[3]);
        if (tongue > 0) {
            b.skin(SMOOTH).box(-0.9f, 1.05f, 2, 1.8f, 0.5f, 1.6f + tongue, 0xF0517E);
            b.box(-1.3f, 0.95f, 3.4f + tongue, 2.6f, 0.75f, 1.5f, 0xFF7FA2).skin(skin);
        }
        b.push().move(0, 1.2f, -2.6f).turnX(-34 * mouth);
        if (mouth > 0.02f) b.bright(false).on(0, -0.1f, 3, 6.6f, 0.2f, 5.6f, 0xA82A50).bright(kind == GOLD);
        b.on(0, 0, 3, 7.8f, 1.9f, 6.6f, c[0]);
        b.on(0, 1.9f, 2.6f, 6.6f, 0.5f, 5, c[2]);
        b.on(0, -0.12f, 3.05f, 7.9f, 0.3f, 6.7f, c[4]);
        if (kind == VOID) b.pixels(STARS, -2.6f, 0.2f, 6.33f, 0.5f, 0, 0xFFFFFF, 0x7DF3FF);
        else for (int s = -1; s <= 1; s += 2) b.cube(s * 0.7f, 1.3f, 6.35f, 0.35f, 0.3f, 0.1f, c[1]);
        // it blinks, and closes its eyes when it swallows
        boolean blink = puff > 0.5f || fract(t * 0.6f) > 0.94f;
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 2.4f, 1.7f, 3.9f, 2.5f, 2.2f, 2.5f, c[0]);
            b.on(s * 2.4f, 3.7f, 3.9f, 2, 0.45f, 2, c[2]);
            if (blink) b.cube(s * 2.4f, 2.9f, 5.2f, 1.7f, 0.25f, 0.12f, c[4]);
            else {
                b.bright(kind == VOID).cube(s * 2.4f, 2.9f, 5.18f, 1.8f, 1.7f, 0.14f, c[5]).bright(false);
                b.cube(s * 2.25f, 2.85f, 5.28f, 1, 1.3f, 0.12f, c[6]);
                b.bright(true).cube(s * 2.25f + 0.25f, 3.25f, 5.36f, 0.4f, 0.4f, 0.06f, 0xFFFFFF).bright(kind == GOLD);
            }
            b.cube(s * 3.2f, 0.7f, 6.33f, 0.9f, 0.45f, 0.1f, c[7]);
        }
        if (kind == SNOW) b.skin(SMOOTH).on(0, 2.35f, 2.2f, 3.4f, 0.7f, 4, 0xFFFFFF).on(0.4f, 3, 1.8f, 2.2f, 0.4f, 2.6f, 0xEAF6FF);
        if (kind == JUNGLE) lilyHat(b.push().move(-2.5f, 4.15f, 3.8f).turnZ(9).turnX(5).size(0.82f));
        if (kind == KING) crown(b.push().move(0, 2.38f, 0.3f).size(1.4f));
        if (kind == JUNGLE || kind == KING) b.pop();
        b.pop().pop().bright(false).skin(GRAIN);
    }

    /** A lily pad with a pink flower, as a hat. */
    private static void lilyHat(Brush b) {
        b.skin(GRAIN).on(0, 0, 0, 5.4f, 0.35f, 3.6f, 0x5FA83C).on(0, 0.02f, 0, 3.8f, 0.31f, 5, 0x5FA83C).on(0, 0.33f, 0, 3.4f, 0.1f, 0.4f, 0x86C95A);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, 0.4f, 0.55f).turnX(28).on(0, 0, 0, 0.8f, 1.1f, 0.3f, i % 2 == 0 ? 0xFF9CC2 : 0xFFC0DA).pop();
        b.on(0, 0.4f, 0, 0.6f, 0.7f, 0.6f, 0xFFD95E);
    }

    /** A crown with four teeth and four gems. */
    static void crown(Brush b) {
        b.skin(METAL).bright(true).ring(0, 0.9f, 1.5f, 0.35f, 0xFFC93A);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            b.on(0, 0.9f, 1.67f, 0.8f, 0.7f, 0.35f, 0xFFDD66).on(1.67f, 0.9f, 1.67f, 0.5f, 1.2f, 0.5f, 0xFFE58A);
            b.cube(0, 0.5f, 1.9f, 0.6f, 0.5f, 0.12f, i % 2 == 0 ? 0xE8364F : 0x3FA8FF).pop();
        }
        b.bright(false);
    }


    /** For every kind of cut: the light, the color inside of the blade, the spirit, and three colors for what flies around. */
    private static final int[][] CUTS = {{0xFF3D5E, 0xFFFFFF, 0xFFE3EA, 0xFF6F9C, 0xFFB3CD, 0xFFE6EF}, {0xC9D8F0, 0xFFFFFF, 0xF4F8FF, 0x14161C, 0xFFFFFF, 0x2B2F3A},
            {0xFF2A14, 0xFFE9C8, 0xFFDDD2, 0xE8331E, 0xFF8A2A, 0xA8140F}, {0x9A3DFF, 0x0A0214, 0xD9C2FF, 0x9A3DFF, 0x2A0F52, 0xD9A8FF},
            {0x4FB4FF, 0xFFFFFF, 0xDDF1FF, 0xFFE95C, 0xFFFFFF, 0x7CCBFF}};
    private static final int PAPER = 1, MAPLE = 2, DARK = 3, STORM = 4;

    /** A warrior dashes past and cuts twice. Only when the sword is back in its sheath, the spirit falls apart. */
    static void slash(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < CUTS.length ? CUTS[kind] : new int[]{m.color, 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.82f), m.color, mix(m.color, 0xFFFFFF, 0.5f), mix(m.color, 0xFFFFFF, 0.85f)};
        float click = 0.56f, age = t - click, apart = out(part(age, 0, 0.9f)), a = 0.8f * (1 - part(age, 0.35f, 1.05f));
        // the two halves slide apart along the cut
        b.push().move(-4.4f * apart, 2.6f * apart, 0).turnZ(10 * apart);
        Stage.figure(b, c[2], a, 17, 40);
        b.pop();
        b.push().move(2.8f * apart, 0, 0).turnZ(-5 * apart);
        Stage.figure(b, c[2], a, 0, 17);
        b.pop();
        warrior(b, t, c, click);
        cut(b, t - 0.09f, 38, c[0], c[1], kind);
        cut(b, t - 0.19f, -34, c[0], c[1], kind);
        // the line of the last cut waits for the click
        float line = part(t, 0.3f, 0.38f), over = part(age, 0, 0.3f);
        if (line > 0 && over < 1) {
            b.push().move(0, 17, 5).turnZ(4).bright(true).skin(SMOOTH);
            b.cube(0, 0, 0, 34 * line + 100 * out(over), 0.45f * line * (1 - over) + 0.8f * hill(over), 0.3f, c[1]);
            b.light(true).cube(0, 0, 0, 34 * line + 100 * out(over), 1.6f * line * (1 - over) + 4 * hill(over), 0.4f, alpha(c[0], 0.6f));
            b.light(false).bright(false).skin(GRAIN).pop();
        }
        b.glow(0, 17, 6, 90, c[0], 1.3f * hill(part(t, 0.1f, 0.42f)));
        Stage.shock(b, (t - 0.12f) / 0.4f, 46, 4, c[0]);
        if (age <= 0) return;
        Stage.flash(b, age, 14, 100, c[0]);
        Stage.shock(b, age / 0.5f, 66, 7, mix(c[0], 0xFFFFFF, 0.35f));
        b.bright(true);
        for (int i = 0; i < 64; i += b.rough ? 2 : 1) {
            float s = rnd(i, 14, 62) * out(age * 1.3f), w = rnd(i * 3) * 360, y = 17 + (rnd(i * 5) - 0.35f) * 44 * out(age * 1.5f) - age * age * 9, k = (2.4f + 2 * rnd(i + 4)) * (1 - part(age, 0.9f, 1.55f));
            if (k <= 0.05f) continue;
            // leaves and petals sail to the side while they fall
            float sail = 4 * sin(age * 260 + i * 50);
            b.push().move(sin(w) * s + sail, Math.max(0.4f, y), cos(w) * s).turnY(w + age * 160).turnX(age * 230 + i * 40).turnZ(i * 60);
            int color = c[3 + i % 3];
            if (kind == PAPER || kind == DARK || kind == STORM) b.skin(SMOOTH).cube(0, 0, 0, k * 0.5f, k * (i % 4 == 0 ? 1.3f : 0.5f), k * 0.5f, color);
            else b.pic(kind == MAPLE ? LEAF : PETAL, k, k, color);
            b.pop();
        }
        b.bright(false).skin(GRAIN);
        if (kind == STORM && age < 0.7f) for (int i = 0; i < 6; i++) {
            int s = (int) (t * 18) * 7 + i * 13;
            float w = rnd(s) * 360, r = 12 + 26 * rnd(s + 1), y = 4 + 28 * rnd(s + 2);
            Props.bolt(b, sin(w) * r, y, cos(w) * r, sin(w + 40) * (r + 10), y + 12 * (rnd(s + 3) - 0.5f), cos(w + 40) * (r + 10), 4, 0.8f * (1 - age / 0.7f), s, c[0]);
        }
        if (kind == DARK) for (int i = 0; i < 12; i++) Props.glint(b, sin(i * 137) * 44 * out(age * 2), 8 + 34 * rnd(i + 6), cos(i * 137) * 44 * out(age * 2), 9 * (1 - part(age, 0.8f, 1.4f)), t * 1.6f, i + 700, 0xE6CCFF);
    }

    /** The shadow of a warrior with a straw hat. It stands on the left, dashes to the right, puts the sword away and is gone. */
    private static void warrior(Brush b, float t, int[] c, float click) {
        float dash = part(t, 0.08f, 0.17f), gone = part(t, click + 0.12f, click + 0.5f), here = Math.min(1, t / 0.06f) * (1 - gone);
        // pictures that stay behind for a moment while it dashes
        for (int i = 0; i < 5 && t < 0.42f; i++) {
            float x = -40 + i * 18, seen = (1 - part(t, 0.12f + i * 0.02f, 0.3f + i * 0.03f)) * (dash * 5 > i ? 1 : 0);
            if (seen > 0.02f) stand(b, x, t, c, 0.34f * seen, 1, 0, false);
        }
        if (here > 0.02f) stand(b, lerp(-40, 40, dash), t, c, 0.92f * here, dash < 1 ? 1 : 1 - 0.7f * smooth(part(t, 0.22f, 0.45f)), smooth(part(t, 0.24f, click)), dash >= 1);
        Stage.dissolve(b.push().move(40, 0, 12), gone, 26, 16, 34, 16, 3, 40, 0x1A1420, c[0], c[3]);
        b.pop();
        // the sheath flashes when it closes
        float f = 1 - Math.abs(t - click) / 0.09f;
        if (f > 0) b.push().move(38, 14, 18).turnZ(20).bright(true).pic(GLINT, 26 * f, 26 * f, 0xFFFFFF).bright(false).pop();
    }

    /** The warrior at x looks to the right. low: how deep it stands, away: how far the sword is in its sheath, drawn: if it holds it at all. */
    private static void stand(Brush b, float x, float t, int[] c, float a, float low, float away, boolean drawn) {
        float old = b.fade(a);
        int cloth = 0x1C1824, dark = 0x100D16, straw = 0x3A2F33;
        b.skin(GRAIN).push().move(x, -3.5f * low, 12).turnY(90);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 2.4f, 12.5f, 0).turnX(s * 44 * low).on(0, -12.5f + 2.4f * low, 0, 4.4f, 12.5f, 5, dark).pop();
        b.push().move(0, 12, 0).turnX(26 * low);
        b.on(0, 0, 0, 8.4f, 11.5f, 4.8f, cloth).on(0, 0.4f, 0, 8.8f, 1.8f, 5.2f, c[0]);
        b.on(0, 11.5f, 0.3f, 7, 6.4f, 7, dark);
        b.bright(true).cube(-1.7f, 14, 3.86f, 1.6f, 0.8f, 0.1f, c[0]).cube(1.7f, 14, 3.86f, 1.6f, 0.8f, 0.1f, c[0]).bright(false);
        // the hat in three steps, and a scarf that flies behind
        b.skin(STRAW).on(0, 16, 0.3f, 16, 1.4f, 16, straw).on(0, 17.4f, 0.3f, 11, 1.6f, 11, shade(straw, 1.2f)).on(0, 19, 0.3f, 5.4f, 1.6f, 5.4f, straw).skin(FUR);
        b.on(0, 10.6f, 0.2f, 7.6f, 1.8f, 6.6f, c[0]);
        float y = 11.6f, z = -3;
        for (int i = 0; i < 4; i++) {
            float y2 = y + 1.4f * wave(t - i * 0.12f, 2.2f) - 0.6f, z2 = z - 4.2f;
            b.push().move(2.2f, y, z).aim(0, y2 - y, z2 - z).box(-1.1f + i * 0.2f, -0.35f, 0, 2.2f - i * 0.4f, 0.7f, 4.4f, i % 2 == 0 ? c[0] : shade(c[0], 0.8f)).pop();
            y = y2;
            z = z2;
        }
        b.skin(GRAIN);
        // the left hand holds the sheath, the right one the sword
        b.push().move(4.8f, 10, 0).turnX(-30).on(0, -8.5f, 0, 3, 9.5f, 3.4f, cloth).pop();
        b.push().move(5.4f, 2.5f, 1).turnX(18).box(-0.6f, -0.7f, -15, 1.2f, 1.6f, 17, dark).box(-0.75f, -0.85f, 1, 1.5f, 1.9f, 1.2f, c[0]).pop();
        float swing = drawn ? lerp(-150, -38, away) : -38;
        b.push().move(-4.8f, 10, 0).turnX(swing).turnZ(drawn ? -16 * (1 - away) : 14).on(0, -8.5f, 0, 3, 9.5f, 3.4f, cloth);
        if (drawn && away < 0.96f) b.move(0, -8.5f, 0).turnX(-70 * (1 - away)).skin(METAL).bright(true).box(-0.35f, -21 * (1 - 0.8f * away), -0.8f, 0.7f, 21 * (1 - 0.8f * away), 1.6f, 0xF2F6FF).box(-0.2f, -21 * (1 - 0.8f * away), 0.8f, 0.4f, 21 * (1 - 0.8f * away), 0.4f, c[0]).bright(false).on(0, -0.6f, 0, 2.6f, 0.8f, 2.6f, 0xE8B84A).skin(GRAIN);
        b.pop().pop().pop();
        b.unfade(old);
    }

    /** One cut: a crescent of light that is drawn fast and fades. in is the color of its edge. */
    private static void cut(Brush b, float t, float roll, int color, int in, int kind) {
        float draw = out(part(t, 0, 0.13f)), a = 1 - part(t, 0.16f, 0.5f);
        if (t <= 0 || a <= 0) return;
        int n = b.rough ? 12 : 22, none = 0x01000000 | color;
        b.push().move(0, 17, 7).turnZ(roll).turnX(-8).bright(true);
        // first the light, then the blade itself: a black one would be lost under it
        for (int k = 1; k >= 0; k--) for (int i = 0; i < n; i++) {
            float u0 = i / (float) n, u1 = (i + 1) / (float) n;
            if (u0 > draw) break;
            float a0 = -78 + 156 * u0, a1 = -78 + 156 * u1, r = 40, g = k == 0 ? 0.42f : 1.5f, w0 = 7.5f * hill(u0) * g, w1 = 7.5f * hill(u1) * g, z = k == 0 ? 0.3f : 0;
            b.light(k == 1);
            int mid = k == 0 ? alpha(in, a) : alpha(color, 0.85f * a), rim = k == 0 ? alpha(mix(in, color, 0.3f), a) : none;
            for (int s = -1; s <= 1; s += 2) b.quad(sin(a0) * r, cos(a0) * r - r + 12, z, mid, sin(a1) * r, cos(a1) * r - r + 12, z, mid,
                    sin(a1) * (r + s * w1), cos(a1) * (r + s * w1) - r + 12, z, rim, sin(a0) * (r + s * w0), cos(a0) * (r + s * w0) - r + 12, z, rim);
        }
        b.light(false);
        // lightning runs along the edge
        if (kind == STORM) for (int i = 0; i < 4 && i / 4f < draw; i++) {
            float a0 = -74 + 37 * i, a1 = a0 + 37, r = 44;
            Props.bolt(b, sin(a0) * r, cos(a0) * r - 28, 0.6f, sin(a1) * r, cos(a1) * r - 28, 0.6f, 4, 0.8f * a, (int) (t * 24) * 5 + i, 0xFFE95C);
        }
        b.bright(false).pop();
    }


    /** For every kind of lightning: its light, the cloud below and on top, three colors for the sparks. */
    private static final int[][] STORMS = {{0xA9C4FF, 0x3A4152, 0x5C6680, 0xFFFFFF, 0x9CC0FF, 0xFFF3B0}, {0xB98CFF, 0x36274F, 0x5F4590, 0xE9D6FF, 0xA66BFF, 0xFF9CF0}, {0xFFD23C, 0x45424C, 0x6E6A78, 0xFFFFFF, 0xFFD23C, 0xFFF3B0},
            {0xFF5236, 0x351619, 0x63262A, 0xFFE0B0, 0xFF6A2A, 0xFFB03A}, {0x62F07A, 0x203A28, 0x3C6B47, 0xE8FFD8, 0x62F07A, 0xC6FF5A}};
    private static final int VIOLET = 1, YELLOW = 2, RED = 3, GREEN = 4;
    /** The cloud: x, y, z, width, height and depth of its boxes. */
    private static final float[][] CLOUD = {{0, 0, 0, 44, 9, 26}, {-15, 6, 3, 22, 9, 19}, {9, 7, -2, 26, 11, 20}, {-1, 13, 1, 17, 8, 14}, {-25, 1, -2, 15, 7, 15}, {26, 1, 3, 14, 7, 16}, {4, -3, 10, 24, 6, 10}, {-9, -3, -8, 22, 6, 11}};
    /** The bones one sees when the lightning strikes, as big as a body. */
    private static final String[] BONES = {"................", ".....aaaaaa.....", "....aaaaaaaa....", "....a..aa..a....", "....a..aa..a....", "....aaaaaaaa....", ".....a.aa.a.....", ".......aa.......",
            ".aaaaaaaaaaaaaa.", ".a..aaaaaaaa..a.", ".a.....aa.....a.", ".a..aaaaaaaa..a.", ".a.....aa.....a.", ".a...aaaaaa...a.", ".a.....aa.....a.", ".a.....aa.....a.",
            ".a..aaaaaaaa..a.", ".a..aa.aa.aa..a.", "aaa..........aaa", "................", ".....aa..aa.....", ".....aa..aa.....", ".....aa..aa.....", ".....aa..aa.....",
            ".....aa..aa.....", "....aaa..aaa....", ".....aa..aa.....", ".....aa..aa.....", ".....aa..aa.....", ".....aa..aa.....", ".....aa..aa.....", "....aaa..aaa...."};

    /** A cloud comes up and strikes three times. What is left blinks once and falls to ashes. */
    static void lightning(Brush b, float t, Motion m) {
        float[] at = {0.16f, 0.36f, 0.6f};
        int kind = m.style;
        int[] c = kind < STORMS.length ? STORMS[kind] : new int[]{m.color, shade(m.color, 0.24f), shade(m.color, 0.42f), 0xFFFFFF, m.color, mix(m.color, 0xFFFFFF, 0.5f)};
        float last = t - at[2], flash = 0;
        Stage.ground(b, BURNT, 0.3f, 66, 0xFFFFFF, part(t, at[0], at[0] + 0.03f) * (1 - part(t, 1.6f, 2.15f)));
        for (int k = 0; k < 3; k++) {
            float age = t - at[k];
            if (age < 0 || age > 0.17f) continue;
            flash = Math.max(flash, 1 - age / 0.17f);
            if (fract(age * 14) > 0.7f && age > 0.05f) continue;
            float w = (k == 2 ? 3.4f : 2.1f) * (kind == YELLOW ? 1.35f : 1), x = k == 2 ? 0 : (k * 2 - 1) * 7;
            // the yellow one has few, big corners like a drawn one
            Props.bolt(b, x * 2, 106, -6, x, 0, 0, kind == YELLOW ? 5 : 8, w, k * 11 + 3, c[0]);
            for (int i = 0; i < 3; i++) {
                float y = 46 + i * 24, s = i % 2 == 0 ? 1 : -1;
                Props.bolt(b, x * (1 + y / 105), y, -3 * y / 105, x + s * (20 + 9 * i), y - 28, 14 * (rnd(i + k) - 0.5f), 4, w * 0.42f, k * 17 + i, c[0]);
            }
            b.glow(x, 10, 0, 170, c[0], (k == 2 ? 1.1f : 0.8f) * (1 - age / 0.17f));
            if (k == 2) Stage.flash(b, age, 8, 110, c[0]);
        }
        storm(b, t, c, flash);
        // the spirit: bones while it is struck, then coal that blinks and crumbles
        float crumble = part(last, 0.62f, 1.05f);
        if (flash > 0.25f) {
            Stage.doll(b, 0x0B0B12, 0.95f, 120, 120, 0, false);
            for (int s = 0; s < 2; s++) b.push().turnY(s * 180).bright(true).skin(SMOOTH).pixels(BONES, -8, 0, 4.2f, 1, 0, 0xFFFFFF).bright(false).skin(GRAIN).pop();
        } else if (last < 0) Stage.doll(b, mix(c[0], 0xFFFFFF, 0.6f), 0.7f, 150, 150, 0, true);
        else if (crumble < 1) {
            coal(b, last, crumble);
            Stage.debris(b, last - 0.62f, 26, 26, 24, 3.4f, 420, 0x24222A, 0x35323C, 0x18171D);
        }
        if (last > 1.0f) {
            // a small heap of ashes sinks away
            float h = 3.4f * (1 - part(t, 1.75f, 2.1f));
            b.skin(GRAIN).on(0, 0, 0, 14, h * 0.5f, 11, 0x2B2930).on(1, h * 0.5f, 0, 8, h * 0.5f, 7, 0x3A3742);
        }
        Stage.shock(b, (t - at[0]) / 0.45f, 50, 6, mix(c[0], 0xFFFFFF, 0.6f));
        Stage.impact(b, last, 74, c[0], Stage.EARTH);
        // the ground stays charged for a moment
        int step = (int) (t * 16);
        if (t < 1.5f) for (int i = 0; i < (b.rough ? 2 : 5); i++) {
            int s = step * 9 + i * 23;
            float a = rnd(s) * 360, d = a + rnd(s + 1, -60, 60), r = 10 + 26 * rnd(s + 2);
            Props.bolt(b, sin(a) * r, 0.6f, cos(a) * r, sin(d) * (r + 12), 1 + 9 * rnd(s + 3), cos(d) * (r + 12), 4, 0.5f * (1.55f - t), s, c[0]);
        }
        b.bright(true).skin(SMOOTH);
        float old = b.fade(1 - part(last, 0.6f, 1.1f));
        if (kind == YELLOW) Stage.toss(b, last, 16, 85, 110, 190, 31, (i, age) -> b.turnY(age * 300 + i * 40).move(0, 3, 0).thick(BOLT, 7, 1, i % 2 == 0 ? 0xFFD23C : 0xFFF3B0));
        else Stage.debris(b, last, 26, 85, 100, 1.7f, 31, c[3], c[4], c[5]);
        b.unfade(old);
        b.bright(false).skin(GRAIN);
        after(b, t, last, kind);
    }

    /** What the lightning leaves on the ground: crystals, red or green fire. */
    private static void after(Brush b, float t, float last, int kind) {
        if (last < 0 || kind != VIOLET && kind != RED && kind != GREEN) return;
        for (int i = 0; i < 7; i++) {
            float w = i * 51.4f + 12, r = 24 + 11 * rnd(i + 3), k = kind == VIOLET ? back(part(last, 0.02f * i, 0.2f + 0.02f * i)) * (1 - in(part(last, 1.0f, 1.45f))) : 1 - part(last, 0.7f, 1.4f);
            if (k < 0.05f) continue;
            if (kind == VIOLET) Props.crystal(b, sin(w) * r, 0, cos(w) * r, 4.6f * k, (11 + 11 * rnd(i + 5)) * k, 22, w, 0x9A5CFF, 0xF3E0FF);
            else Props.fire(b, sin(w) * r, 0.3f, cos(w) * r, 4.4f * k, 15 * k, t, i * 9 + 200, kind == RED ? Props.FIRE : Props.TOXIC);
        }
    }

    /** The dark cloud above. It glows from the inside when it strikes, and breaks up afterwards. */
    private static void storm(Brush b, float t, int[] c, float flash) {
        float gone = part(t, 0.85f, 1.35f);
        if (gone >= 1) return;
        float old = b.fade(1 - gone);
        b.skin(FUR);
        for (int i = 0; i < CLOUD.length; i++) {
            float[] q = CLOUD[i];
            float k = back(part(t, i * 0.012f, 0.13f + i * 0.012f)) * (1 - 0.4f * gone);
            if (k < 0.05f) continue;
            // the lower boxes are darker
            int color = mix(mix(c[1], c[2], q[1] / 13), 0xFFFFFF, 0.55f * flash * rnd(i + (int) (t * 30)));
            b.cube(q[0] * (1 + 0.35f * gone) + wave(t + i * 0.3f, 0.4f), 104 + q[1] + q[4] / 2, q[2] * (1 + 0.35f * gone), q[3] * k, q[4] * k, q[5] * k, color);
        }
        b.unfade(old);
        b.skin(GRAIN);
        if (flash > 0) b.glow(0, 106, 0, 110, c[0], flash);
    }

    /** The beaten one as coal: only the eyes are still white. They blink, then it crumbles from the top. */
    private static void coal(Brush b, float age, float crumble) {
        float top = 32 * (1 - crumble), shake = crumble > 0 ? 0.6f * wave(age, 14) : 0;
        b.push().move(shake, 0, 0).skin(GRAIN);
        float[][] body = {{-2.05f, 0, 3.9f, 12, 3.9f}, {2.05f, 0, 3.9f, 12, 3.9f}, {0, 12, 8, 12, 4}, {-6.05f, 12, 3.9f, 12, 3.9f}, {6.05f, 12, 3.9f, 12, 3.9f}, {0, 24.1f, 8, 8, 8}};
        for (int i = 0; i < body.length; i++) {
            float[] q = body[i];
            float h = Math.min(q[3], top - q[1]);
            if (h > 0) b.on(q[0], q[1], 0, q[2], h, q[4], i % 2 == 0 ? 0x26242C : 0x302D37);
        }
        boolean blink = age > 0.28f && age < 0.35f || age > 0.42f && age < 0.49f;
        if (top > 30) for (int s = -1; s <= 1; s += 2) b.bright(true).cube(s * 2, 28, 4.06f, 2, blink ? 0.4f : 2, 0.1f, 0xFFFFFF).bright(false).cube(s * 2, 28, 4.12f, 0.8f, blink ? 0 : 0.9f, 0.1f, 0x111116);
        b.pop();
    }


    /** For every kind of sword: blade, groove, edge, guard, grip, gem, and its light. */
    private static final int[][] SWORDS = {{0xC9D1DC, 0x8791A0, 0xF4F8FF, 0xB98A3E, 0x6A4326, 0x3FA8FF, 0xDCE8FF}, {0x4FE3DC, 0x25A7AE, 0xC9FFFA, 0x2B8C93, 0x5A3A22, 0xFFFFFF, 0x6DF5F0},
            {0x4A4148, 0x2C262C, 0x8C7F88, 0xE0A93A, 0x241C20, 0xFF5A2A, 0xFF8A4A}, {0xFFCB3A, 0xD08A1C, 0xFFF3B0, 0xE8A21E, 0x7A2A2A, 0xFF3D5E, 0xFFD95E}, {0xFF3DC8, 0x55FF3DC8, 0xFFFFFF, 0x1B1B26, 0x2B2B3A, 0x3DF0FF, 0xFF3DC8}};
    private static final int NEON = 5;

    /** Eight swords gather above, strike one after the other, and then comes the big one. */
    static void blades(Brush b, float t, Motion m) {
        int kind = m.style, l = mix(m.color, 0xFFFFFF, 0.5f);
        int[] c = kind > 0 && kind <= SWORDS.length ? SWORDS[kind - 1] : new int[]{l, mix(m.color, 0, 0.12f), 0xFFFFFF, mix(m.color, 0, 0.28f), mix(m.color, 0, 0.5f), 0xFFFFFF, m.color};
        int light = c[6];
        float big = 1.12f, age = t - big, end = part(t, 2.2f, 2.8f), show = 1 - part(end, 0, 0.6f);
        b.bright(true).push().turnY(t * 40);
        Stage.ground(b, RUNES, 0.35f, 78 * back(t * 3.4f), light, 0.95f * (1 - end));
        b.pop().bright(false);
        Stage.ground(b, BURNT, 0.3f, 64, 0xFFFFFF, age > 0 ? 1 - end : 0);
        if (age < 0) Stage.doll(b, mix(light, 0xFFFFFF, 0.55f), 0.65f, 60 + 90 * part(t, 0.1f, 0.3f), 60 + 90 * part(t, 0.1f, 0.3f), 0, true);
        for (int i = 0; i < 8; i++) {
            // each one turns into its place in the ring, waits, and falls
            float hit = 0.42f + i * 0.07f, on = t - hit, born = back(part(t, i * 0.02f, 0.18f + i * 0.02f)), p = in(part(on, -0.13f, 0)), a = i * 135;
            if (born < 0.03f || show <= 0) continue;
            float shake = on > 0 ? 7 * (float) (Math.exp(-9 * on) * Math.sin(50 * on)) : 0, again = age > 0 ? 5 * (float) (Math.exp(-8 * age) * Math.sin(44 * age + i)) : 0, old = b.fade(show);
            b.push().turnY(a).move(0, on < 0 ? lerp(66 + 3 * wave(t + i * 0.2f, 0.8f), -4, p) : -4, 21).turnX(16 * p + shake + again).turnY(on < 0 ? 360 * (1 - born) : 0).size(born);
            if (on > -0.13f && on < 0) Stage.rush(b, 20, 3, 50, light, 0.5f);
            sword(b, c, kind, on > 0 ? fract(t * 0.9f - i * 0.12f) : 0);
            b.pop();
            b.unfade(old);
            Stage.dissolve(b.push().turnY(a).move(0, 0, 25), end, 7, 8, 28, 5, 2.4f, i * 20 + 500, c[0], c[2], light);
            b.pop();
            b.push().turnY(a).move(0, 0, 21);
            Stage.shock(b, on / 0.3f, 15, 5, light);
            if (on > 0 && on < 0.8f) Stage.debris(b, on, 4, 34, 60, 2.6f * (1 - part(on, 0.55f, 0.8f)), i * 9 + 200, Stage.EARTH);
            b.pop();
        }
        // the big one comes last
        float p = in(part(age, -0.16f, 0)), born = back(part(t, 0.62f, 0.86f));
        if (born > 0.03f && show > 0) {
            float shake = age > 0 ? 3 * (float) (Math.exp(-7 * age) * Math.sin(46 * age)) : 0, old = b.fade(show);
            b.push().move(0, age < 0 ? lerp(98, -9, p) : -9, 0).turnZ(shake).turnY(age < 0 ? 180 * (1 - born) : 0).size(3.1f * born);
            sword(b, c, kind, age > 0 ? fract(t * 0.9f - 0.3f) : 0);
            b.pop();
            b.unfade(old);
            if (age < 0) Stage.rush(b, lerp(130, 60, p), 12, 60, light, 0.55f * p);
        }
        Stage.dissolve(b, end, 34, 22, 92, 14, 4.4f, 700, c[0], c[2], light);
        Stage.impact(b, age, 90, light, Stage.EARTH);
        if (kind == 3 && age > 0) for (int i = 0; i < 5; i++) Props.fire(b, sin(i * 72) * 13, 0.3f, cos(i * 72) * 13, 4 * (1 - end), 13 * (1 - end), t, i * 9 + 600, Props.FIRE);
        else if (age > 0) Stage.sparks(b, t, 18, 8, 34, 70, 60, 1.8f * (1 - end), 800, light, c[2]);
    }

    /** A sword that stands on its tip, 31 high. A shine runs up the blade while shine goes from 0 to 1. */
    private static void sword(Brush b, int[] c, int kind, float shine) {
        boolean energy = kind == 0 || kind == NEON;
        b.skin(kind == 2 ? GEM : energy ? SMOOTH : METAL).bright(energy || kind == 2 || kind == 4);
        if (kind == NEON) {
            // only the outline is there, the inside is glass
            b.on(0, 4.6f, 0, 3.2f, 15.4f, 0.5f, c[1]);
            for (int s = -1; s <= 1; s += 2) {
                b.on(s * 1.9f, 4.4f, 0, 0.8f, 15.6f, 1.2f, c[0]);
                b.bar(s * 1.9f, 4.6f, 0, 0, 0.2f, 0, 0.8f, c[2]);
            }
            b.on(0, 6, 0, 0.6f, 13, 0.9f, c[5]);
        } else {
            b.taper(0, 0, 0, 0, 0, 5, 4.6f, 1.5f, c[2]);
            b.on(0, 5, 0, 4.6f, 15, 1.5f, c[0]);
            for (int s = -1; s <= 1; s += 2) b.on(s * 2, 5, 0, 0.7f, 15, 1.7f, c[2]);
            b.on(0, 6, 0, 1.3f, 14, 1.9f, c[1]);
        }
        if (shine > 0) b.bright(true).skin(SMOOTH).on(0, 4 + 14 * shine, 0, 5, 2.4f, 2.1f, alpha(0xFFFFFF, 0.8f * hill(shine)));
        b.skin(energy ? SMOOTH : METAL).bright(energy);
        b.on(0, 20, 0, 11, 1.9f, 2.6f, c[3]);
        for (int s = -1; s <= 1; s += 2) b.on(s * 5.6f, 19.3f, 0, 1.7f, 3.4f, 3.1f, mix(c[3], 0xFFFFFF, 0.25f));
        b.on(0, 21.9f, 0, 1.8f, 6.4f, 1.8f, c[4]).on(0, 23, 0, 2.1f, 0.8f, 2.1f, mix(c[4], 0xFFFFFF, 0.2f)).on(0, 25.4f, 0, 2.1f, 0.8f, 2.1f, mix(c[4], 0xFFFFFF, 0.2f));
        b.on(0, 28.2f, 0, 3, 2.6f, 3, c[3]);
        b.bright(true).skin(SMOOTH).cube(0, 20.95f, 0, 2.1f, 2.1f, 3.3f, c[5]);
        if (energy && !b.rough) {
            // a veil of light around the blade
            int in = alpha(c[6], 0.35f), none = 0x01000000 | c[6] & 0xFFFFFF;
            b.light(true);
            for (int s = -1; s <= 1; s += 2) b.quad(s * 2.2f, 20, 0, in, s * 6, 20, 0, none, s * 4.5f, 2, 0, none, 0, 0, 0, in);
            b.light(false);
        }
        b.bright(false).skin(GRAIN);
    }


    /** For every kind of dragon: body, belly, mane and claws, eyes, and its light. */
    private static final int[][] DRAGONS = {{0xD93A2B, 0xFFD98A, 0xFFB52E, 0xFFF3A0, 0xFFB13D}, {0x3A2C66, 0x9C8AD6, 0xC05CFF, 0x9CFFF0, 0xB45CFF}, {0x6FB8E8, 0xF2FBFF, 0xC9F1FF, 0xFFFFFF, 0x9BDCFF},
            {0xF0B429, 0xFFF3C4, 0xFFE07A, 0xFF4D4D, 0xFFD95E}, {0x2FA27A, 0xE6F7CF, 0xFF9CC2, 0xFFF3A0, 0x7DF0B4}, {0xE6DFCB, 0xBDB296, 0x35C4E8, 0x86F7F2, 0x35C4E8}};
    /** Their breath, from hot to cold. */
    private static final int[][] BREATH = {Props.FIRE, {0xFFF0FF, 0xE6A8FF, 0xB45CFF, 0x6A22D0, 0x2B0B5A}, {0xFFFFFF, 0xDDF7FF, 0x96DEFF, 0x55AEEA, 0x2D66B0}, {0xFFFFFF, 0xFFF3B0, 0xFFD23C, 0xE8A21E, 0x9A6414},
            {0xF6FFE8, 0xC2FFD6, 0x5FE8A8, 0x23A87C, 0x0F5A48}, Props.SOUL};
    private static final int FROST = 2, GOLDEN = 3, JADE = 4, BONE = 5;

    /** A dragon breaks out of the ground, winds itself around the spirit, breathes on it from above and flies away. */
    static void dragon(Brush b, float t, Motion m) {
        int kind = Math.min(m.style, DRAGONS.length - 1);
        int[] c = DRAGONS[kind], breath = BREATH[kind];
        float a = Math.min(1, t * 5) * (1 - part(t, 2.6f, 3.15f)), out = 0.24f, spit = part(t, 1.32f, 2.0f), low = smooth(part(t, 1.0f, 1.3f)) * (1 - smooth(part(t, 2.02f, 2.3f)));
        b.bright(true).push().turnY(-t * 70);
        Stage.ground(b, RUNES, 0.35f, 74 * back(t * 2.6f), c[4], a);
        b.pop().bright(false);
        Stage.column(b, 30, 150, c[4], 0.75f * a);
        // the head is this far on its way: 1 is above the spirit, more is up in the sky
        float head = lerp(0.12f, 1, smooth(part(t, 0.12f, 1.2f))) + 0.75f * in(part(t, 2.05f, 3.1f)), turn = 46 * Math.max(0, t - 1);
        b.push().turnY(turn);
        wyrm(b, t, c, kind, head, low, hill(part(t, 1.2f, 2.15f)));
        float[] from = new float[3];
        way(1, low, from);
        if (spit > 0 && spit < 1) flames(b, t, from[0] * 0.8f, from[1] - 6, from[2] * 0.8f, spit, breath, c[4]);
        way(0.26f, 0, from);
        b.pop();
        // where it comes out of the ground
        b.push().move(from[0], 0, from[2]);
        Stage.quake(b, t - out, 30, 11, 0x8A6A48, 0x6F9A46);
        float old = b.fade(1 - part(t, 1.1f, 1.5f));
        Stage.debris(b, t - out, 22, 62, 95, 4, 91, Stage.EARTH);
        b.unfade(old);
        Stage.smoke(b, t - out, 12, 26, 14, 0xBFA88A, 0.6f, 91);
        b.pop();
        Stage.shock(b, t / 0.6f, 70, 12, c[4]);
        burned(b, t, spit, kind, c, breath);
        Stage.sparks(b, t, 34, 12, 34, 118, 200, 1.6f * a, 300, c[2], breath[2], c[4]);
        Stage.shock(b, (t - 1.45f) / 0.5f, 62, 8, c[4]);
        Stage.shock(b, (t - 1.75f) / 0.5f, 74, 10, breath[1]);
    }

    /** What the breath does to the spirit: it burns away, freezes, turns to gold or is blown away as petals. */
    private static void burned(Brush b, float t, float spit, int kind, int[] c, int[] breath) {
        float gone = part(t, 1.7f, 2.3f), after = t - 1.95f, shake = spit > 0 && spit < 1 ? 0.8f * wave(t, 15) : 0;
        b.push().move(shake, 0, 0);
        if (kind == GOLDEN && spit > 0.3f) {
            // a statue that breaks into coins
            if (after < 0) {
                b.skin(METAL).bright(true);
                b.on(0, 0, 0, 7.8f, 12, 3.9f, 0xE8A82A).on(0, 12, 0, 16, 12, 3.9f, 0xFFC93A).on(0, 24, 0, 8, 8, 8, 0xFFD95E).bright(false).skin(GRAIN);
            }
        } else Stage.doll(b, mix(mix(c[4], 0xFFFFFF, 0.65f), kind == FROST ? 0x9BDCFF : breath[4], part(spit, 0.1f, 0.5f)), 0.7f * (1 - part(t, 1.7f, 2.0f)), 60 + 90 * part(t, 0.3f, 0.6f), 60 + 90 * part(t, 0.3f, 0.6f), 0, true);
        b.pop();
        if (kind == GOLDEN) {
            Stage.flash(b, after, 14, 90, c[4]);
            float s = 1 - part(after, 0.7f, 1.05f);
            b.bright(true);
            if (s > 0) Stage.toss(b, after, 24, 52, 105, 190, 340, (i, age) -> b.turnY(age * 500 + i * 40).move(0, 2 * s, 0).thick(COIN, 5.4f * s, 1.1f, 0xFFFFFF));
            b.bright(false);
        } else if (kind == FROST) {
            float grow = 1 - in(part(t, 2.45f, 2.95f));
            for (int i = 0; i < 9; i++) {
                float w = i * 40, r = 10 + 9 * rnd(i), k = back(part(t, 1.42f + 0.03f * i, 1.7f + 0.03f * i)) * grow;
                if (k > 0.03f) Props.crystal(b, sin(w) * r, 0, cos(w) * r, 6 * k, (13 + 18 * rnd(i + 4)) * k, 20 + 16 * rnd(i + 8), w, 0x9BDCFF, 0xF4FDFF);
            }
        } else if (kind == JADE) {
            b.bright(true);
            for (int i = 0; i < 34 && spit > 0 && gone < 1; i += b.rough ? 2 : 1) {
                float q = part(t, 1.45f + 0.4f * rnd(i), 2.2f + 0.7f * rnd(i + 5)), w = rnd(i * 5) * 360 + 420 * q, r = 6 + 40 * q * rnd(i, 0.5f, 1), k = 5 * hill(q);
                if (k > 0.05f) b.push().move(sin(w) * r, 4 + 46 * q * rnd(i + 3, 0.5f, 1), cos(w) * r).turnY(w).turnX(300 * q).pic(i % 3 == 0 ? LEAF : PETAL, k, k, i % 3 == 0 ? 0x5FE8A8 : 0xFFC0DA).pop();
            }
            b.bright(false);
        }
        Stage.dissolve(b, gone, 30, 15, 32, 6, 3, 360, breath[0], breath[1], breath[2]);
    }

    /** Fire that comes from a mouth at x, y, z, hits the ground in the middle and spreads there. */
    private static void flames(Brush b, float t, float x, float y, float z, float p, int[] colors, int light) {
        float power = Math.min(1, Math.min(p * 8, (1 - p) * 5));
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 40; i += b.rough ? 2 : 1) {
            float q = fract(t * 2.6f + i / 40f), wide = 9 * q * q, k = (2.5f + 7 * q) * (1 - 0.55f * q * q) * power;
            b.push().move(x * (1 - q) + (rnd(i) - 0.5f) * 2 * wide, lerp(y, 5, q) + (rnd(i + 50) - 0.5f) * wide, z * (1 - q) + (rnd(i + 90) - 0.5f) * 2 * wide).turnY(i * 40 + t * 90).turnX(i * 30);
            b.cube(0, 0, 0, k, alpha(ramp(colors, q * 0.62f + 0.1f * rnd(i + 20)), 1 - 0.5f * q)).pop();
        }
        // it runs to all sides over the ground
        for (int i = 0; i < 26; i += b.rough ? 2 : 1) {
            float q = fract(t * 2 + rnd(i)), w = i * 137.5f, r = 8 + 32 * out(q), k = 7.5f * (1 - q) * power;
            b.push().move(sin(w) * r, k * 0.4f, cos(w) * r).turnY(w).cube(0, 0, 0, k, k * 0.8f, k, ramp(colors, 0.15f + 0.6f * q)).pop();
        }
        b.bright(false).skin(GRAIN);
        b.glow(0, 9, 0, 105, light, 0.9f * power);
    }

    /** The way of the dragon: out of the ground, around the middle and up. At 1 it bends over the spirit, as far as low says. */
    private static void way(float s, float low, float[] o) {
        float q = part(s, 0.76f, 1), w = s * 600, r = lerp(28 - 9 * clamp(s), 10, low * q * q) + 14 * Math.max(0, s - 1);
        o[0] = sin(w) * r;
        o[1] = -30 + 122 * s + low * (12 * sin(180 * q) - 24 * q * q);
        o[2] = cos(w) * r;
    }

    /** The long body along its way; head is where the head is, open how far the mouth is open. */
    private static void wyrm(Brush b, float t, int[] c, int kind, float head, float low, float open) {
        float[] p = new float[3], q = new float[3];
        int n = b.rough ? 20 : 40;
        float length = 0.8f, size = 8;
        b.skin(kind == GOLDEN ? METAL : kind == BONE ? GRAIN : SCALES);
        for (int i = n; i > 0; i--) {
            float k = i / (float) n, w = size * (k < 0.12f ? 0.8f + k * 1.7f : 1.04f - 0.84f * (k - 0.12f));
            way(head - length * k, low, p);
            way(head - length * (i - 1) / n, low, q);
            float seen = 1 - part(p[1], 108, 140), dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 1.1f;
            if (p[1] < -10 || seen <= 0) continue;
            float old = b.fade(seen);
            b.push().move(p[0], p[1], p[2]).aim(dx, dy, dz);
            if (kind == BONE) {
                b.box(-w * 0.24f, -w * 0.24f, 0, w * 0.48f, w * 0.48f, len * 0.8f, c[0]).box(-w * 0.12f, w * 0.2f, len * 0.1f, w * 0.24f, w * 0.5f, len * 0.4f, c[1]);
                if (i % 2 == 0) for (int s = -1; s <= 1; s += 2) b.push().move(s * w * 0.2f, 0, len * 0.2f).turnZ(s * 24).box(s < 0 ? -w * 0.45f : 0, -w * 0.12f, 0, w * 0.45f, w * 0.2f, len * 0.4f, c[0]).box(s * w * 0.4f - w * 0.09f, -w * 0.62f, 0, w * 0.18f, w * 0.6f, len * 0.4f, c[1]).pop();
            } else {
                b.box(-w / 2, -w / 2, 0, w, w, len, i % 2 == 0 ? c[0] : shade(c[0], 0.86f));
                b.box(-w * 0.36f, -w * 0.6f, 0, w * 0.72f, w * 0.2f, len, c[1]);
                b.bright(true).taper(0, w * 0.45f, len / 2, w * 0.24f, len * 0.75f, w * 0.72f, 0, 0.1f, c[2]);
                b.bright(false);
            }
            // four legs that paddle
            if (i == n / 4 || i == n * 5 / 8) for (int s = -1; s <= 1; s += 2) {
                b.push().move(s * w * 0.5f, -w * 0.2f, 0).turnZ(s * 38).turnX(26 * wave(t + s * 0.2f, 1.2f));
                b.box(-w * 0.16f, -w * 1.1f, 0, w * 0.32f, w * 1.1f, w * 0.36f, c[0]).box(-w * 0.26f, -w * 1.32f, -w * 0.08f, w * 0.52f, w * 0.26f, w * 0.8f, c[2]).pop();
            }
            if (i == n) {
                b.bright(true).turnX(180);
                for (int s = -1; s <= 1; s++) b.push().turnY(s * 24).turnX(90).taper(0, 0, 0, w * 1.2f, w * 0.5f, size * (s == 0 ? 2 : 1.4f), 0, 0, c[2]);
                b.pop().pop().pop().bright(false);
            }
            b.pop();
            b.unfade(old);
        }
        way(head, low, p);
        way(head - 0.025f, low, q);
        float seen = 1 - part(p[1], 108, 140);
        if (p[1] > -12 && seen > 0) {
            float old = b.fade(seen);
            wyrmHead(b.push().move(p[0], p[1], p[2]).aim(p[0] - q[0], p[1] - q[1], p[2] - q[2]).size(size / 3), t, c, kind, open);
            b.pop();
            b.unfade(old);
            b.glow(p[0], p[1], p[2], 46, c[4], 0.7f * seen);
        }
        b.skin(GRAIN);
    }

    /** Its head looks to +z and is about 5 wide without the horns. */
    private static void wyrmHead(Brush b, float t, int[] c, int kind, float open) {
        int body = c[0], light = mix(body, 0xFFFFFF, 0.28f), dark = shade(body, 0.68f), horn = c[1];
        b.cube(0, 0.6f, 1, 4.8f, 3.6f, 4.6f, body).cube(0, 0.7f, 4.8f, 3.2f, 2, 3.6f, body).cube(0, 1.8f, 5.7f, 2.6f, 0.6f, 1.6f, light).cube(0, 2.5f, 0.8f, 2.6f, 0.5f, 3.6f, light);
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 0.9f, 1.95f, 6.4f, 0.6f, 0.5f, 0.6f, dark);
            // teeth above, brows, eyes
            b.cube(s * 1.35f, -0.55f, 6.1f, 0.45f, 0.8f, 0.45f, 0xFFFFFF).cube(s * 1.4f, -0.5f, 4.6f, 0.35f, 0.6f, 0.35f, 0xFFFFFF);
            b.push().move(s * 1.95f, 2.3f, 2.6f).turnZ(s * 16).cube(0, 0, 0, 1.5f, 0.6f, 2.2f, dark).pop();
            b.bright(true).cube(s * 2.05f, 1.5f, 2.95f, 0.9f, 0.9f, 1, c[3]).bright(false).cube(s * 2.2f, 1.5f, 3.3f, 0.75f, 0.95f, 0.4f, 0x17121C);
            // antlers with two ends
            b.push().move(s * 1.3f, 2.5f, -0.2f).turnX(-56).turnZ(-s * 18).skin(GRAIN);
            b.on(0, 0, 0, 0.9f, 3.4f, 0.9f, horn);
            b.push().move(0, 2, 0).turnX(-40).on(0, 0, 0, 0.6f, 2, 0.6f, horn).pop();
            b.move(0, 3.2f, 0).turnX(26).on(0, 0, 0, 0.65f, 2.8f, 0.65f, mix(horn, 0xFFFFFF, 0.3f)).pop();
            // the mane, and whiskers that swing
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 2; i++) b.push().move(s * 2.1f, 0.9f - i * 1.4f, -0.6f).turnY(s * (150 - i * 8)).turnX(7 * wave(t + s + i * 0.3f, 1)).turnX(90).taper(0, 0, 0, 1.5f, 2, 4.4f - i, 0, 0, c[2]);
            b.pop().pop();
            float x = s * 1.6f, y = 0.6f, z = 5.9f;
            for (int k = 0; k < 5; k++) {
                float x2 = x + s * 1.2f, y2 = y + 0.9f * wave(t - k * 0.13f + s * 0.1f, 0.9f), z2 = z - 1.3f - k * 0.25f;
                b.bar(x, y, z, x2, y2, z2, 0.4f - k * 0.05f, c[2]);
                x = x2;
                y = y2;
                z = z2;
            }
            b.bright(false).skin(kind == GOLDEN ? METAL : kind == BONE ? GRAIN : SCALES);
        }
        b.push().move(0, -0.7f, 1).turnX(8 + 34 * open);
        b.cube(0, -0.5f, 2.6f, 2.9f, 0.9f, 5, horn);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1.1f, 0.2f, 4.6f, 0.4f, 0.8f, 0.4f, 0xFFFFFF);
        b.bright(true).cube(0, 0.02f, 2.4f, 1.6f, 0.2f, 3.6f, 0xE8364F).push().move(0, -0.9f, 4.4f).turnX(200).taper(0, 0, 0, 1.4f, 1, 2.6f, 0, 0, c[2]);
        b.pop().bright(false).pop();
    }


    /** For every kind of hole: the core, three rings from the outside to the inside, its light, and two colors what it swallows gets on the way. */
    private static final int[][] HOLES = {{0x010003, 0x9A5CFF, 0xFFC38A, 0xFFFFFF, 0x7A35FF, 0x5A2AB0, 0xEBC2FF}, {0xFFFFFF, 0x2F6BFF, 0x9FE0FF, 0xFFFFFF, 0x8FC8FF, 0xFFFFFF, 0x3F8CFF}, {0x080000, 0xE0301E, 0xFF9A3C, 0xFFF0C0, 0xFF3A1E, 0x8A1410, 0xFFB46A},
            {0x04020E, 0x3F6BFF, 0xFF7AD0, 0xFFF6FF, 0x5A7AFF, 0x3F6BFF, 0xFFB8EC}};
    private static final int WHITE = 1, GALACTIC = 3;

    /** A hole in space swallows everything around it and collapses. The white one spits everything out instead. */
    static void hole(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < HOLES.length ? HOLES[kind] : new int[]{0x030303, m.color, mix(m.color, 0xFFFFFF, 0.5f), 0xFFFFFF, m.color, mix(m.color, 0, 0.45f), mix(m.color, 0xFFFFFF, 0.6f)};
        float end = 2.42f, s = back(part(t, 0.1f, 0.48f)) * (1 - in(part(t, 2.15f, end))), y = 26, burst = t - end;
        // the air falls in first
        if (t < 0.24f) Stage.shock(b, 1 - t / 0.24f, 74, 8, c[4]);
        Stage.ground(b, SOFT, 0.35f, 70 * s, 0x000000, 0.75f);
        if (s > 0.01f) {
            b.push().move(0, y, 0).skin(SMOOTH).bright(true);
            float beat = 1 + 0.03f * wave(t, 3);
            b.push().turnY(t * 30);
            pixelBall(b, 10.5f * s * beat, c[0], c[0], c[0]);
            b.pop().turnX(20 + 6 * wave(t, 0.3f)).turnZ(12);
            for (int i = 0; i < 3; i++) b.push().turnY(-t * (330 - i * 70) + i * 60).move(0, (i - 1) * 0.6f, 0).flat(SWIRL, 0, (84 - i * 16) * s, c[1 + i]).pop();
            // a thin bright edge, and light that streams along the axis
            b.light(true).disc(20, 0, 11.5f * s, alpha(c[3], 0.9f), 15.5f * s, 0x01000000 | c[2]);
            for (int k = -1; k <= 1; k += 2) b.tube(8, 0, 2.6f * s, alpha(c[4], 0.55f), k * 46 * s, 0.6f, 0x01000000 | c[4]);
            b.light(false);
            if (kind == GALACTIC) galaxy(b, t, s);
            b.bright(false).skin(GRAIN).pop();
            b.glow(0, y, 0, 115 * s, c[4], 0.85f);
        }
        spirit(b, t, y, kind == WHITE, c[6]);
        torn(b, t, y, kind == WHITE, end);
        b.bright(true);
        if (t > 0.12f && t < end) for (int i = 0; i < 64; i += b.rough ? 2 : 1) {
            float q = fract(t * rnd(i, 0.55f, 1) + rnd(i * 3));
            if (kind == WHITE) q = 1 - q;
            float w = rnd(i * 5) * 360 + q * q * 560, r = lerp(66, 3, out(q) * 0.4f + q * 0.6f), h = lerp(50 * rnd(i * 7), y, smooth(q)), k = (2.6f - 1.8f * q) * (0.5f + rnd(i + 2)) * Math.min(1, Math.min(q * 5, (t - 0.12f) * 4));
            b.push().move(sin(w) * r, h, cos(w) * r).turnY(w).turnX(t * 300).cube(0, 0, 0, k, mix(i % 3 == 0 ? Stage.EARTH[i % 4] : c[5], c[6], q)).pop();
        }
        b.bright(false);
        if (burst <= 0) return;
        b.push().move(0, y, 0);
        Stage.flash(b, burst, 0, 170, c[6]);
        b.turnX(20).turnZ(12);
        Stage.shock(b, burst / 0.55f, 84, 3, c[4]);
        b.pop();
        Stage.shock(b, burst / 0.55f, 74, 10, c[6]);
        for (int i = 0; i < 26; i += b.rough ? 2 : 1) {
            float w = i * 137.5f, r = 70 * out(burst * 2.2f) * rnd(i, 0.5f, 1);
            Props.glint(b, sin(w) * r, y + (rnd(i + 5) - 0.4f) * 60 * out(burst * 2), cos(w) * r, 9 * (1 - part(burst, 0.2f, 0.56f)), 0.37f - rnd(i + 400) / 0.45f, i + 400, mix(c[6], 0xFFFFFF, 0.5f));
        }
    }

    /** The spirit is stretched and pulled in, or thrown away by the white hole. */
    private static void spirit(Brush b, float t, float y, boolean white, int color) {
        float p = in(part(t, 0.25f, white ? 0.9f : 1.2f)), wave = 40 * wave(t, 5);
        if (p >= 1) return;
        b.push();
        if (white) b.turnY(70).move(0, 40 * p * (1 - p) + 26 * p, 72 * p).turnX(-400 * p);
        else b.move(0, y * p, 0).turnY(p * 500).size(1 - p, (1 - p) * (1 + 1.6f * p), 1 - p);
        Stage.doll(b, mix(color, 0xFFFFFF, 0.4f), white ? 0.75f * (1 - part(p, 0.6f, 1)) : 0.75f, 150 + wave, 150 - wave, wave, true);
        b.pop();
    }

    /** Whole blocks break out of the ground, fly around the hole and get smaller, or come out of it. */
    private static void torn(Brush b, float t, float y, boolean white, float end) {
        for (int i = 0; i < 16; i += b.rough ? 2 : 1) {
            float from = 0.1f + 0.1f * i, q = part(t, from, from + 0.85f), w = i * 137.5f, k = 9 * rnd(i, 0.7f, 1.1f);
            if (q <= 0 || q >= 1 || t > end) continue;
            if (white) q = 1 - q;
            float p = q * q, r = lerp(46 + 12 * rnd(i + 8), 4, p), s = k * (1 - 0.85f * p) * Math.min(1, white ? 6 * (1 - q) + 0.2f : 1);
            b.push().move(sin(w + 300 * p) * r, lerp(-k * 0.9f, y, white ? smooth(q) : out(q * 0.7f) / 0.973f), cos(w + 300 * p) * r).turnY(w + 260 * p).turnX(200 * p);
            b.on(0, -s / 2, 0, s, s * 0.76f, s, Stage.EARTH[0]).on(0, s * 0.26f, 0, s, s * 0.24f, s, Stage.EARTH[1]).pop();
        }
    }

    /** Two arms of stars and three planets on the disc of the hole. */
    private static void galaxy(Brush b, float t, float s) {
        for (int i = 0; i < 40; i += b.rough ? 2 : 1) {
            float u = (i / 2) / 20f, w = (i % 2) * 180 + u * 250 - t * 150, r = lerp(16, 47, u) * s;
            b.cube(sin(w) * r, 1.6f * (rnd(i) - 0.5f), cos(w) * r, (1 + 1.2f * rnd(i + 9)) * s, i % 5 == 0 ? 0xFFF3B0 : i % 3 == 0 ? 0xFFB8EC : 0xD6E4FF);
        }
        b.bright(false);
        for (int i = 0; i < 3; i++) {
            float fall = in(part(t, 1.35f + 0.22f * i, 1.95f + 0.22f * i)), w = i * 125 - t * (120 - 20 * i) - 300 * fall, r = lerp(30 + 9 * i, 4, fall) * s, k = (3.4f + i * 0.8f) * (1 - 0.8f * fall) * s;
            if (fall >= 1) continue;
            b.push().move(sin(w) * r, 2, cos(w) * r).turnY(t * 90);
            pixelBall(b, k, i == 0 ? 0xE8834A : i == 1 ? 0x4FA8E8 : 0xE8C98A, i == 0 ? 0xB9582E : i == 1 ? 0x6FCB6A : 0xC79E5E, i == 0 ? 0xF4B27A : i == 1 ? 0xF2FBFF : 0xF6E6B8);
            if (i == 2) b.push().turnX(16).ring(-0.2f, 0.4f, k * 1.35f, k * 0.45f, 0xD8B0FF).pop();
            b.pop();
        }
        b.bright(true);
    }

    /** A ball out of boxes, like a circle of pixels: the middle, a band around it, and the caps. */
    static void pixelBall(Brush b, float r, int main, int band, int cap) {
        b.cube(0, 0, 0, 1.96f * r, r, r, main).cube(0, 0, 0, r, r, 1.96f * r, main).cube(0, 0, 0, r * 0.98f, 2 * r, r * 0.98f, cap);
        b.cube(0, 0, 0, 1.5f * r, 0.96f * r, 1.5f * r, band).cube(0, 0, 0, 1.52f * r, 1.5f * r, r * 1.02f, main).cube(0, 0, 0, r * 1.02f, 1.52f * r, 1.5f * r, main);
    }


    /** For every kind of meteor: rock, its light and dark spots, what glows in it, and its light. */
    private static final int[][] ROCKS = {{0x4A332C, 0x5E443A, 0x2C1D19, 0xFF8A2A, 0xFF9A3A}, {0x5F9CCB, 0x9BD3F2, 0x35618F, 0xEFFCFF, 0x9BDCFF}, {0x5A6660, 0x76857D, 0x3A443F, 0x35E87A, 0x4DF08C}, {0xE0DDA0, 0xF4F2C4, 0xB5B074, 0xA94DFF, 0xB45CFF}};
    /** Their fire, from hot to cold. */
    private static final int[][] TAILS = {Props.FIRE, BREATH[FROST], {0xF4FFF4, 0xA6FFC0, 0x35E87A, 0x149A4C, 0x0B4526}, {0xFFF0FF, 0xE6A8FF, 0xA94DFF, 0x5A1FC0, 0x24084F}};
    private static final int COMET = 1, EMERALDS = 2;

    /** A burning rock falls from the sky. It stays in its crater, cools down and falls apart. */
    static void meteor(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < ROCKS.length ? ROCKS[kind] : new int[]{0x3E3A44, 0x565160, 0x26232B, m.color, m.color};
        int[] hot = kind < TAILS.length ? TAILS[kind] : new int[]{0xFFFFFF, mix(m.color, 0xFFFFFF, 0.55f), m.color, mix(m.color, 0, 0.45f), mix(m.color, 0, 0.8f)};
        float land = 0.5f, p = t / land, age = t - land;
        if (age < 0) {
            float x = -84 * (1 - p), y = 128 * (1 - p) + 7, z = -40 * (1 - p);
            Stage.doll(b, 0xDDF3FF, 0.7f, 100 + 70 * p, 100 + 70 * p, 24 * wave(t, 6), true);
            b.push().move(x, y, z).push().turnX(t * 420).turnZ(t * 260);
            boulder(b, c, 1);
            b.pop().bright(true).skin(SMOOTH);
            // the tail: big and hot at the rock, small and cold behind
            for (int i = 0; i < 34; i += b.rough ? 2 : 1) {
                float q = fract(t * 3 + i / 34f), s = (17 * (1 - q) + 1) * (0.7f + 0.5f * rnd(i + 30));
                b.push().move(-42 * q + (rnd(i) - 0.5f) * 18 * q, 64 * q + (rnd(i + 5) - 0.5f) * 18 * q, -20 * q + (rnd(i + 9) - 0.5f) * 18 * q).turnZ(33).turnX(i * 40);
                b.cube(0, 0, 0, s, alpha(ramp(hot, 0.08f + q * 0.85f), 1 - q * q)).pop();
            }
            b.bright(false).skin(GRAIN).pop();
            b.glow(x, y, z, 80, c[4], 0.9f);
            Stage.ground(b, SOFT, 0.35f, 24 + 56 * p, 0x000000, 0.25f + p * 0.6f);
            return;
        }
        float cool = part(age, 0.55f, 1.4f), gone = part(age, 1.35f, 1.85f);
        Stage.ground(b, BURNT, 0.3f, 96, 0xFFFFFF, 1 - part(age, 1.4f, 1.9f));
        b.glow(0, 12, 0, 190 * out(age * 6), c[4], 1.6f * (1 - part(age, 0, 0.4f)));
        Stage.impact(b, age, 96, c[4], Stage.EARTH);
        // the ball of fire
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 44; i += b.rough ? 2 : 1) {
            float q = part(age, 0.1f * rnd(i), 0.4f + 0.4f * rnd(i * 3)), w = rnd(i * 5) * 360, r = 44 * out(q) * rnd(i * 7), s = 14 * hill(q * 0.8f + 0.12f) * rnd(i + 2, 0.5f, 1);
            if (q <= 0 || q >= 1) continue;
            b.push().move(sin(w) * r, 6 + 36 * out(q) * rnd(i * 11), cos(w) * r).turnY(w).turnX(age * 90).cube(0, 0, 0, s, alpha(ramp(hot, q * 1.05f), 1 - q * q)).pop();
        }
        float old = b.fade(1 - part(age, 1, 1.5f));
        if (kind == EMERALDS) Stage.toss(b, age, 22, 88, 130, 190, 171, (i, a) -> b.turnY(a * 400 + i * 40).move(0, 3, 0).thick(EMERALD, 6, 1.1f, 0xFFFFFF));
        else Stage.debris(b, age, 26, 100, 140, 1.8f, 171, hot[1], hot[2], hot[0]);
        b.unfade(old);
        // the rock lies in the crater, tilted, and loses its glow
        b.bright(false).skin(GRAIN);
        if (gone < 1) {
            old = b.fade(1 - part(gone, 0, 0.7f));
            b.push().move(0, 5.5f - 1.5f * gone + 2 * hill(part(age, 0, 0.12f)), 0).turnY(24).turnZ(17).turnX(-11);
            boulder(b, new int[]{c[0], c[1], c[2], mix(c[3], c[2], cool), c[4]}, 1 - cool);
            b.pop();
            b.unfade(old);
        }
        Stage.dissolve(b, gone, 26, 20, 16, 20, 3.6f, 180, c[0], c[1], c[3]);
        for (int i = 0; i < 7; i++) {
            float w = i * 51.4f, r = 19 + 10 * rnd(i + 3), k = 1 - part(age, 0.8f, 1.5f), grow = back(part(age, 0.03f * i, 0.24f + 0.03f * i)) * (1 - in(gone));
            if (kind == COMET && grow > 0.05f) Props.crystal(b, sin(w) * r, 0, cos(w) * r, 5.5f * grow, (12 + 15 * rnd(i + 4)) * grow, 26, w, 0x9BDCFF, 0xF4FDFF);
            else if (kind != COMET && k > 0.05f) Props.fire(b, sin(w) * r, 0.3f, cos(w) * r, 5 * k, 17 * k, t, i * 9 + 200, hot);
        }
        Stage.smoke(b, age - 0.15f, 12, 20, 62, mix(c[2], 0x3A3436, 0.6f), 0.6f, 211);
    }

    /** Glowing veins on one side of the rock. */
    private static final String[] VEINS = {"a.......", "aa....a.", ".aa..aa.", "..aaaa..", "...aa...", "..aa.aa.", ".aa...aa", ".a......"};

    /** A rock out of boxes around the middle, 21 wide, with veins that glow. */
    private static void boulder(Brush b, int[] c, float glow) {
        b.skin(GRAIN);
        pixelBall(b, 10.4f, c[0], c[1], c[0]);
        // lumps on the corners
        for (int i = 0; i < 8; i++) b.push().turnY(i * 45 + 22).turnX(i % 2 == 0 ? 40 : -40).cube(0, 0, 9.2f, 5 + 2 * rnd(i), 4.4f + 2 * rnd(i + 5), 2.6f, i % 3 == 0 ? c[2] : c[1]).pop();
        b.skin(SMOOTH).bright(glow > 0.25f);
        for (int i = 0; i < 5; i++) b.push().turnY(i * 90).turnX(i == 4 ? -90 : 0).turnZ(i * 90).pixels(VEINS, -5.2f, -5.2f, 10.45f, 1.3f, 0, c[3]).pop();
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90 + 45).turnZ(i * 90 + 90).pixels(VEINS, -4.4f, -4.4f, 11.15f, 1.1f, 0, c[3]).pop();
        b.bright(false).skin(GRAIN);
    }


}
