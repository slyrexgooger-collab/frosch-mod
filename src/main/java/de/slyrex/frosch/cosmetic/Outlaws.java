package de.slyrex.frosch.cosmetic;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The buddies of the third and the fourth secret. */
final class Outlaws {
    /** Like the colors in Buddies.FROGS, and at the end the pupils: the eyes are a little red. */
    private static final int[][] FROGS = {
            {0xC4303A, 0x7E121E, 0xE8606A, 0xE6E6CC, 0x3A0206, 0x8E1622, 0xFFC4BA, 0xE8505A, 0, 0, 0, 0xB00A18},
            {0x5A0A12, 0x2E0206, 0x861822, 0xE6E6CC, 0x160002, 0xC78F8F, 0xFFB4AA, 0xA02832, 0, 0, 0, 0xB00A18}};
    private static final int[] WOOL = {0xA0EEFF, 0x22CDE8};
    private static final String[] SASE = {".aa..a...aa.aaa", "a...a.a.a...a..", ".a..aaa..a..aa.", "..a.a.a...a.a..", "aa..a.a.aa..aaa"};

    private Outlaws() {
    }

    static void list() {
        Wardrobe.buddy("smokefrog", "Red frog", Outlaws::frog).style("Red", 0xC4303A, 0xE6E6CC).style("Dark red", 0x5A0A12, 0xE6E6CC).style("Theme", 0x4ADE80).fresh().secret("SMOKE");
        Wardrobe.buddy("bluesheep", "Blue sheep", Outlaws::sheep).style("Light blue", 0x8FE0F2, 0xFFC68C).style("Turquoise", 0x1DC8E3, 0xFFC68C).style("Theme", 0x4ADE80).fresh().secret("SHEEP");
    }

    static void frog(Brush b, float t, Motion m) {
        int[] c = m.style < FROGS.length ? FROGS[m.style] : Arrays.copyOf(Buddies.themeFrog(m.color), 12);
        if (m.style >= FROGS.length) {
            c[6] = FROGS[0][6];
            c[11] = FROGS[0][11];
        }
        float sleep = Feel.of(m, Motion.ASLEEP), look = 9 * wave(t, 0.09f), breath = 0.12f * wave(t, sleep > 0 ? 0.2f : 0.7f), low = 0.9f * sleep;
        // every few seconds it takes a drag and blows the smoke out
        float loop = fract(t / 7), drag = hill(part(loop, 0.3f, 0.46f)), out = part(loop, 0.48f, 0.78f);
        b.push();
        Feel.move(b, t, m, 5);
        b.size(0.82f);
        Buddies.frogBody(b, t, m, c, 0, 0, look, sleep, false);
        if (sleep < 0.5f) {
            b.push().move(0, 3 + breath - low, 0.2f).turnY(look).move(1.7f, 1.15f, 3.5f).turnY(24).turnX(-6 + 5 * drag);
            b.skin(SMOOTH).box(-0.4f, -0.4f, -0.3f, 0.8f, 0.8f, 1.5f, 0xE0924A).box(-0.38f, -0.38f, 1.2f, 0.76f, 0.76f, 2.7f, 0xF4F0E4);
            b.box(-0.4f, -0.4f, 3.9f, 0.8f, 0.8f, 0.35f, 0x8C8680).bright(true).box(-0.36f, -0.36f, 4.2f, 0.72f, 0.72f, 0.3f, mix(0xD8401A, 0xFFD060, Math.max(drag, 0.3f + 0.2f * wave(t, 0.8f)))).bright(false);
            b.move(0, 0.2f, 4.4f);
            int n = b.rough ? 2 : 5;
            for (int i = 0; i < n; i++) puff(b, 0.8f * wave(t * 0.4f + i * 0.31f, 1), 6.5f, 0, fract(t * 0.3f + i / (float) n), 0.5f, i);
            b.pop();
            if (out > 0 && out < 1) {
                b.push().move(0, 3.9f + breath, 4.2f).turnY(look);
                for (int i = 0; i < 4; i++) puff(b, (i - 1.5f) * 1.6f, 1.6f + i % 2, 6 + i % 2 * 1.5f, clamp(out * 1.3f - i * 0.08f), 0.7f, i + 7);
                b.pop();
            }
        }
        b.pop();
        b.skin(GRAIN);
        Feel.show(b, t, m, 8.2f - sleep);
    }

    /** A grey cube on its way to x, y, z that gets bigger and vanishes. */
    private static void puff(Brush b, float x, float y, float z, float p, float size, int i) {
        if (p <= 0 || p >= 1) return;
        float old = b.fade(0.8f * (1 - p));
        b.push().move(x * p, y * p, z * p).turnY(40 * i + 60 * p).cube(0, 0, 0, size + 1.1f * p, mix(0xF0ECE6, 0xA8A29C, rnd(i))).pop();
        b.unfade(old);
    }

    static void sheep(Brush b, float t, Motion m) {
        int wool = m.style < WOOL.length ? WOOL[m.style] : m.color;
        Mobs.sheep(b, t, m, 0, wool, wool, wool, 0xFFC68C, 0xD96341);
        // now and then it says its word
        float w = part(fract(t / 9), 0.6f, 0.86f);
        if (m.mood == Motion.ASLEEP || m.mood == Motion.SCARED || w <= 0 || w >= 1) return;
        float s = 0.42f * smooth(clamp(Math.min(w, 1 - w) * 9)) * (1 + 0.04f * wave(t, 1.6f)), half = 7.5f;
        if (s < 0.02f) return;
        b.push().move(0, 11.6f, 2.2f).skin(SMOOTH).bright(true);
        // it can be read from the front and from behind
        b.box(-(half + 2) * s, -4.5f * s, -0.2f, (2 * half + 4) * s, 9 * s, 0.4f, 0xFFFFFF).box(-(half + 1) * s, -5.5f * s, -0.2f, (2 * half + 2) * s, 11 * s, 0.4f, 0xFFFFFF).box(-1.5f * s, -7.5f * s, -0.2f, 3 * s, 2 * s, 0.4f, 0xFFFFFF);
        for (int k = 0; k < 2; k++) {
            b.pixels(SASE, -half * s, -2.5f * s, 0.26f, s, 0, 0x0E6478);
            b.turnY(180);
        }
        b.bright(false).skin(GRAIN).pop();
    }
}
