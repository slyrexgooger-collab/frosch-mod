package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * What the tricks and signs of a buddy look like. They fit every buddy: it is moved as a whole, and what belongs to
 * the trick is painted around it. The feet of the buddy are at 0, 0, 0, top is the height of its head and wide how
 * far it reaches to the sides.
 */
public final class Acts {
    private Acts() {
    }

    /** What a buddy learns with time. New ones go to the end: hotkeys know them by their number. */
    public enum Trick {
        HOP("Hop", 1, 2.4f), SPIN("Spin", 2, 2.2f), WAVE("Wave", 3, 3), DANCE("Dance", 4, 6.4f), FLIP("Flip", 6, 1.7f), NAP("Nap", 8, 8), JUGGLE("Juggle", 10, 6), VANISH("Vanish", 12, 4);

        public final String title;
        /** The level of the buddy that is needed for it. */
        public final int level;
        public final float seconds;

        Trick(String title, int level, float seconds) {
            this.title = title;
            this.level = level;
            this.seconds = seconds;
        }
    }

    /** Small pictures that say what it thinks. */
    public enum Sign {
        /** Something has come: a message, a timer. */
        CALL,
        ASK, HUNGRY, HELLO,
        /** It eats. */
        MUNCH,
        STARS, CONFETTI,
        /** A totem saved its player. */
        TOTEM
    }

    private static final int[] PARTY = {0xFF5C8A, 0xFFD34D, 0x4DD7FF, 0x7CF29B, 0xC48BFF};
    private static final String[] MARK = {"bbbb", "baab", "baab", "baab", "baab", "bbbb", "baab", "baab", "bbbb"},
            QUESTION = {".bbbbb.", "bbaaabb", "baabaab", "bbbbaab", ".bbaabb", ".baabb.", ".bbbb..", ".baab..", ".bbbb.."},
            HI = {".aaaaaaaaa.", "aaaaaaaaaaa", "aabababbbaa", "aababaabaaa", "aabbbaabaaa", "aababaabaaa", "aabababbbaa", "aaaaaaaaaaa", ".aaaaaaaaa.", "...aaa.....", "...a......."},
            FLY = {"..aaaaaaa..", ".aaaaaaaaa.", "aabbaaabbaa", "aabbbcbbbaa", "aaabbcbbaaa", "aaaadcdaaaa", ".aaaacaaaa.", "..eeeeeee.."},
            COOKIE = {".aaa.", "aabaa", "abaaa", "aaaba", ".aaa."}, MOON = {"..aaa.", ".aaa..", "aaa...", "aaa...", ".aaa.a", "..aaa."}, FLOOR = {"abcd", "cdab", "badc", "dcba"};

    /** How flat a body gets before and after a jump; p goes from 0 to 1 for the whole jump. */
    private static float squash(float p) {
        return 0.15f * hill(part(p, 0.2f, 0.5f)) - 0.22f * hill(part(p, 0, 0.2f)) - 0.17f * hill(part(p, 0.85f, 1));
    }

    /**
     * Moves the buddy for a trick.
     *
     * @param p   seconds since it began
     * @param mid height of the middle of the body
     * @return false while the buddy cannot be seen
     */
    static boolean move(Brush b, Trick trick, float p, float mid) {
        float q = p / trick.seconds, soft = clamp(4 * Math.min(p, trick.seconds - p)), flat = 0;
        switch (trick) {
            case HOP -> {
                float f = fract(p / 0.8f);
                b.move(0, 5.5f * hill(part(f, 0.2f, 0.85f)), 0);
                flat = squash(f);
            }
            case SPIN -> {
                b.move(0, 3 * hill(part(q, 0.12f, 0.9f)), 0).turnY(1440 * smooth(part(q, 0.1f, 0.92f)));
                flat = squash(q);
            }
            case WAVE -> b.move(0, 0.8f * soft * Math.abs(wave(p, 1.3f)), 0).turnZ(13 * soft * wave(p, 1.3f));
            case DANCE -> {
                // two steps to each side, a turn in the middle and two at the end
                float beat = p * 2.2f, side = soft * sin(beat * 90);
                b.move(2.6f * side, 1.7f * soft * hill(fract(beat)), 0).turnY(26 * soft * cos(beat * 90) + 360 * smooth(part(q, 0.44f, 0.56f)) + 720 * smooth(part(q, 0.84f, 0.98f))).turnZ(-10 * side);
                flat = 0.12f * soft * (hill(fract(beat)) - 0.5f);
            }
            case FLIP -> {
                b.move(0, 11 * hill(part(q, 0.2f, 0.85f)) + mid, 0).turnX(-360 * smooth(part(q, 0.24f, 0.8f))).move(0, -mid, 0);
                flat = squash(q);
            }
            case NAP -> b.move(0, 1.7f * nap(p), 0);
            case JUGGLE -> {
                b.turnZ(4 * soft * wave(p, 0.75f));
                flat = 0.05f * soft * wave(p, 1.5f);
            }
            case VANISH -> {
                float size = p < 1 ? 1 - in(part(p, 0.75f, 1)) : back(part(p, 2.6f, 3.1f));
                if (size < 0.02f) return false;
                b.turnY(p < 1 ? 720 * in(part(p, 0.2f, 1)) : 0).size(size);
            }
        }
        b.size(1 - flat * 0.6f, 1 + flat, 1 - flat * 0.6f);
        return true;
    }

    /** How far it has climbed onto its pillow. */
    private static float nap(float p) {
        return smooth(clamp(2.5f * Math.min(p, Trick.NAP.seconds - p)));
    }

    /** Paints what belongs to a trick and does not move with the buddy. color: the theme color of its player. */
    static void props(Brush b, Trick trick, float p, float top, float wide, int color) {
        float q = p / trick.seconds, soft = clamp(4 * Math.min(p, trick.seconds - p));
        b.bright(true).skin(SMOOTH);
        switch (trick) {
            case HOP -> dust(b, fract(p / 0.8f + 0.14f) * 2.4f, wide, 0xE9F2EA);
            case SPIN -> {
                float old = b.fade(3 * hill(q));
                for (int i = 0; i < 8; i++) {
                    float a = p * 420 + i * 45, up = fract(q * 1.6f + i / 8f);
                    b.cube(sin(a) * (wide + 1.6f), top * up, cos(a) * (wide + 1.6f), 0.7f * hill(up) + 0.1f, i % 2 == 0 ? mix(color, 0xFFFFFF, 0.3f) : 0xFFFFFF);
                }
                b.unfade(old);
            }
            case WAVE -> plate(b, HI, 1.6f, top + 0.9f, 0.5f * soft * back(p * 4), 0xFFFFFF, 0x26352C);
            case DANCE -> {
                int beat = (int) (p * 2.2f);
                b.push().move(0, 0.12f, 0).size(soft).turnX(-90).pixels(FLOOR, -8, -8, 0, 4, 0, PARTY[beat % 5], PARTY[(beat + 1) % 5], PARTY[(beat + 2) % 5], PARTY[(beat + 3) % 5]).pop();
                for (int i = 0; i < 3; i++) {
                    float k = fract(p * 0.5f + i / 3f), old = b.fade(3 * hill(k) * soft);
                    b.push().move((i - 1) * (wide + 1.5f) + wave(p + i, 0.6f), top * 0.6f + 7 * k, -1).turnZ(12 * wave(p + i, 0.8f)).pic(i == 1 ? NOTES : NOTE, 2.6f, 3, PARTY[(i + beat) % 5]).pop();
                    b.unfade(old);
                }
            }
            case FLIP -> dust(b, (q - 0.84f) * 5, wide, 0xE9F2EA);
            case NAP -> pillow(b, p, nap(p), top, wide, color);
            case JUGGLE -> {
                for (int i = 0; i < 4; i++) {
                    float u = fract(p * 0.75f + i / 4f), side = (i % 2 == 0 ? 1 : -1) * (1 - 2 * u);
                    b.push().move(side * (wide + 1.2f), top * 0.45f + (top * 0.55f + 5) * hill(u), wide * 0.5f).turnZ(p * 240 + i * 60).size(soft);
                    b.cube(0, 0, 0, 1.8f, PARTY[i]).pop();
                }
            }
            case VANISH -> vanish(b, p, top, wide);
        }
        b.bright(false).skin(GRAIN);
    }

    /** A pillow with buttons at its corners, a moon and two stars. */
    private static void pillow(Brush b, float p, float up, float top, float wide, int color) {
        float w = wide * 2 + 1.5f, c = w / 2 - 0.3f;
        b.push().size(up, up, up);
        b.bright(false).skin(FUR).on(0, 0.1f, 0, w, 1.1f, w, mix(color, 0xFFFFFF, 0.45f)).on(0, 0, 0, w - 1.6f, 1.75f, w - 1.6f, mix(color, 0xFFFFFF, 0.6f)).on(0, 0.35f, 0, w + 0.6f, 0.5f, w + 0.6f, mix(color, 0x101820, 0.2f));
        for (int i = 0; i < 4; i++) b.cube(i < 2 ? c + 0.6f : -c - 0.6f, 0.6f, i % 2 == 0 ? c + 0.6f : -c - 0.6f, 0.9f, 0xFFF3D0);
        b.bright(true).skin(SMOOTH).push().move(-wide - 2, top + 3.5f + 0.4f * wave(p, 0.25f), -1);
        plate(b, MOON, 0, 0, 0.55f, 0xFFF0B0);
        b.pop();
        for (int i = 0; i < 2; i++) b.push().move(-wide - 5 + i * 6.5f, top + 7.5f - i * 1.5f, -1).pic(GLINT, 1.4f + 0.7f * wave(p + i * 0.8f, 0.5f), 1.4f + 0.7f * wave(p + i * 0.8f, 0.5f), 0xFFF6D0).pop();
        b.pop();
    }

    /** It goes in a cloud of smoke, sparkles fly around where nobody is, and it comes back with a bang. */
    private static void vanish(Brush b, float p, float top, float wide) {
        for (int k = 0; k < 2; k++) {
            float d = part(p, k == 0 ? 0.75f : 2.5f, k == 0 ? 1.6f : 3.2f);
            if (d <= 0 || d >= 1) continue;
            float old = b.fade(2 * (1 - d));
            for (int i = 0; i < 10; i++) {
                float a = i * 137.5f, r = (1 + wide * rnd(i + 3)) * (0.4f + 1.1f * out(d));
                b.cube(sin(a) * r, top * (0.15f + 0.8f * rnd(i + 9)) + 2.5f * d, cos(a) * r, 2.8f * (1 - 0.7f * d), i % 3 == 0 ? 0xCDB8F2 : 0xF3EEFC);
            }
            b.unfade(old);
        }
        if (p > 1 && p < 2.6f) for (int i = 0; i < 6; i++) {
            float at = part(p - i * 0.06f, 1, 2.6f), a = 540 * at, s = (2.6f - i * 0.35f) * clamp(8 * Math.min(at, 1 - at));
            b.push().move(sin(a) * (wide + 2), top * 0.5f + 2.5f * sin(a * 2), cos(a) * (wide + 2)).pic(GLINT, s, s, i % 2 == 0 ? 0xFFE48A : 0xD9B8FF).pop();
        }
        burst(b, (p - 2.6f) / 1.3f, 14, top * 0.6f, wide + 5, 0.9f, 41, PARTY);
    }

    /** Small boxes that fly away over the ground when something lands; p goes from 0 to 1. */
    private static void dust(Brush b, float p, float wide, int color) {
        if (p <= 0 || p >= 1) return;
        float old = b.fade(2 * (1 - p));
        for (int i = 0; i < 6; i++) b.cube(sin(i * 60 + 20) * (wide + 2.5f * out(p)), 0.4f + 1.3f * hill(p), cos(i * 60 + 20) * (wide + 2.5f * out(p)), 0.9f * (1 - p) + 0.1f, color);
        b.unfade(old);
    }

    /** Paper that flies up, turns and falls down while p goes from 0 to 1. y: where it starts, far: how far it flies. */
    private static void burst(Brush b, float p, int n, float y, float far, float size, int seed, int... colors) {
        if (p <= 0 || p >= 1) return;
        float old = b.fade(3 * (1 - p));
        for (int i = 0; i < n; i++) {
            float a = 360 * (i + rnd(seed + i)) / n, r = far * (0.3f + 0.7f * rnd(seed + i * 3)) * out(p), up = 7 + 6 * rnd(seed + i * 7);
            b.push().move(sin(a) * r, Math.max(0.2f, y + up * (2.4f * p - 3.1f * p * p)), cos(a) * r).turnY(400 * p + i * 50).turnX(300 * p + i * 70);
            b.cube(0, 0, 0, size, size, size * 0.3f, colors[i % colors.length]).pop();
        }
        b.unfade(old);
    }

    /** A picture that stands on a point and can be read from the front and from behind. s: size of its pixels. */
    private static void plate(Brush b, String[] rows, float x, float y, float s, int... colors) {
        if (s < 0.02f) return;
        for (int k = 0; k < 2; k++) b.push().move(x, y, 0).turnY(180 * k).pixels(rows, -rows[0].length() * s / 2, 0, 0.04f, s, 0, colors).pop();
    }

    /**
     * Paints a sign.
     *
     * @param p    seconds since it came
     * @param left seconds until it goes
     * @param front how far its face is in front, there it eats
     */
    static void sign(Brush b, Sign sign, float p, float left, float top, float wide, float front) {
        float k = Math.min(back(p * 5), clamp(left * 6)), bounce = 0.8f * Math.abs(wave(p, 0.9f));
        b.bright(true).skin(SMOOTH);
        switch (sign) {
            case CALL -> plate(b, MARK, 0, top + 1.2f + bounce, 0.55f * k, 0xFFD34D, 0x4A2E06);
            case ASK -> plate(b, QUESTION, 0, top + 1.2f + 0.4f * wave(p, 0.5f), 0.5f * k, 0xF2F9FF, 0x2C456B);
            case HELLO -> plate(b, HI, 1.6f, top + 0.9f, 0.5f * k, 0xFFFFFF, 0x26352C);
            case HUNGRY -> {
                plate(b, FLY, 2.8f, top + 2.8f + 0.3f * wave(p, 0.4f), 0.6f * k, 0xFFFFFF, 0x9FC3D9, 0x2A2A33, 0xE0483E, 0xD5DEE8);
                b.cube(0.4f, top + 2, 0, 1.1f * k, 0xFFFFFF).cube(-0.6f, top + 0.8f, 0, 0.7f * k, 0xFFFFFF);
            }
            case MUNCH -> {
                // three bites, then it is gone
                float rest = 1 - 0.34f * (float) Math.floor(Math.min(p, 1.8f) / 0.6f);
                if (p < 1.8f) b.push().move(0, top * 0.42f + 0.4f * Math.abs(wave(p, 1.7f)), front + 1).size(rest * k).pixels(COOKIE, -1.5f, -1.5f, 0, 0.6f, 0.7f, 0xD8934A, 0x5A3114).pop();
                for (int i = 0; i < 6; i++) {
                    float f = fract(p * 1.6f + i / 6f);
                    if (p < 2) b.cube((i % 3 - 1) * (0.6f + 1.4f * f), top * 0.4f * (1 - f * f) + 0.3f, front + 0.5f + f, 0.55f * (1 - 0.5f * f), i % 2 == 0 ? 0xD8934A : 0x8A5426);
                }
            }
            case STARS -> {
                for (int i = 0; i < 10; i++) {
                    float f = clamp(p / 1.5f - i % 2 * 0.12f), a = i * 36 + 60 * f, r = 1.5f + (wide + 4) * out(f), s = 3 * hill(f * 0.9f + 0.05f);
                    b.push().move(sin(a) * r, top * 0.5f + 5 * out(f) + 2 * sin(i * 90), cos(a) * r).turnY(p * 200).pic(i % 2 == 0 ? STAR : GLINT, s, s, i % 3 == 0 ? 0xFFFFFF : 0xFFD94D).pop();
                }
            }
            case CONFETTI -> burst(b, p / 1.7f, 18, top * 0.7f, wide + 6, 0.95f, 17, PARTY);
            case TOTEM -> {
                burst(b, p / 1.6f, 16, top * 0.5f, wide + 6, 1, 5, 0xF7F06A, 0x59D65C, 0xB5F05A);
                burst(b, p / 1.6f - 0.35f, 10, top * 0.5f, wide + 5, 0.8f, 77, 0xFFFFFF, 0x59D65C);
            }
        }
        b.bright(false).skin(GRAIN);
    }

    /** A lily pad held up as an umbrella, with drops that jump off. open goes from 0 to 1. */
    static void umbrella(Brush b, float t, float open, float top, float wide) {
        float r = Math.max(5, wide + 1.3f), x = wide + 0.5f;
        b.push().move(0, (1 - open) * -3, 0).turnZ(2.5f * wave(t, 0.2f)).size(0.3f + 0.7f * open);
        b.skin(GRAIN).box(x - 0.35f, top * 0.25f, 0.6f, 0.7f, top * 0.75f + 1.8f, 0.7f, 0x3E8A3A);
        b.push().move(x * 0.35f, top + 1.6f, 0.4f);
        b.on(0, 0, 0, r * 2, 0.7f, r * 1.3f, 0x4FB04A).on(0, 0.03f, 0, r * 1.3f, 0.7f, r * 2, 0x4FB04A).on(0, -0.35f, 0, r * 1.5f, 0.4f, r * 1.5f, 0x2F7D33);
        b.on(0, 0.7f, 0, r * 0.9f, 0.4f, r * 0.9f, 0x6CCB5C).on(0, 1.1f, 0, 1.9f, 0.8f, 1.9f, 0xFF9CC2).on(0, 1.7f, 0, 0.9f, 0.6f, 0.9f, 0xFFE27A);
        if (!b.rough) {
            b.skin(SMOOTH);
            for (int i = 0; i < 5; i++) {
                float all = t * 1.7f + i * 0.41f, p = fract(all);
                int n = i * 11 + (int) Math.floor(all) * 5;
                b.cube((rnd(n) - 0.5f) * r * 1.8f, 1 + 1.5f * hill(p), (rnd(n + 2) - 0.5f) * r * 1.2f, 0.5f * (1 - p), 0xA9DCFF);
            }
        }
        b.pop().pop();
        b.skin(GRAIN);
    }

    /** A grey cloud that rains on a sad buddy. k goes from 0 to 1. */
    static void gloom(Brush b, float t, float k, float top) {
        b.push().move(0.6f * wave(t, 0.13f), top + 3.6f, 0).size(k).skin(SMOOTH);
        b.cube(0, 0, 0, 8.4f, 2.2f, 4.8f, 0x8792A5).cube(-1, 1.5f, 0, 4.8f, 1.8f, 3.6f, 0x9DA8BA).cube(1.9f, 1.1f, 0.3f, 2.8f, 1.2f, 3, 0x95A0B3).cube(0, -1.1f, 0, 6.6f, 0.5f, 3.8f, 0x6B7689);
        for (int i = 0; i < 6; i++) {
            float p = fract(t * 1.3f + i * 0.37f);
            b.cube(-3 + i * 1.2f, -1.6f - 4.6f * p, (i % 3 - 1) * 1.3f, 0.4f, 1.1f, 0.4f, 0x6CB8FF);
        }
        b.pop().skin(GRAIN);
    }
}
