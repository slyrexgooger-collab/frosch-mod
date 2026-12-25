package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * How buddies show what they feel. A painter uses it like this:
 * <pre>
 * b.push();
 * Feel.move(b, t, m, 3);                    // jumps, trembles, stamps, breathes
 * ... the body and the head ...
 * Feel.eyes(b, t, m, 1, 5, 2.4f, 0.3f, 7);  // on a face that looks to +z
 * Feel.mouth(b, t, m, 3.6f, 2.4f, 0.3f, 0x5A2A34);
 * b.pop();
 * Feel.show(b, t, m, 7.5f);                 // the signs above the head, they do not jump with it
 * </pre>
 */
final class Feel {
    private Feel() {
    }

    /** How often a happy buddy jumps in a second. */
    private static final float JUMPS = 1.25f;
    private static final int DARK = 0x14121A, WHITE = 0xFFFFFF;

    /** 0 to 1: how far this mood has come. It comes softly, only calm is there at once. 0 while the buddy feels something else. */
    static float of(Motion m, int mood) {
        return m.mood != mood ? 0 : mood == Motion.CALM ? 1 : smooth(m.moodFor * 3);
    }

    /** How high a happy buddy is in its jump right now: 0 on the ground, 1 at the top. For arms, ears and wings that go up with it. */
    static float jump(Motion m) {
        return m.mood == Motion.HAPPY ? hill(part(fract(m.moodFor * JUMPS), 0.2f, 0.85f)) : 0;
    }

    /**
     * Moves everything that follows the way the buddy feels, with its feet at 0, 0, 0. Call it right after push().
     *
     * @param jump how high it jumps when it is happy, in pixels
     */
    static Brush move(Brush b, float t, Motion m, float jump) {
        float k = of(m, m.mood), squash = 0;
        switch (m.mood) {
            case Motion.HAPPY -> {
                float all = m.moodFor * JUMPS, p = fract(all), fly = part(p, 0.2f, 0.85f);
                int n = (int) all % 3;
                b.move(0, jump * hill(fly), 0);
                // every third jump is a full turn, the others lean to one side
                if (n == 2) b.turnY(360 * smooth(fly));
                else b.turnZ((n == 0 ? 9 : -9) * hill(fly));
                squash = 0.1f * hill(part(p, 0.2f, 0.5f)) - 0.17f * hill(part(p, 0, 0.2f)) - 0.14f * hill(part(p, 0.85f, 1));
            }
            case Motion.ASLEEP -> squash = 0.03f * k * wave(t, 0.2f);
            case Motion.SCARED -> {
                b.move(0.13f * k * wave(t, 13), 0, 0).turnY(9 * k * wave(t, 0.45f));
                squash = -0.13f * k;
            }
            case Motion.ANGRY -> {
                // slowly up, fast down
                float p = fract(m.moodFor * 1.9f);
                b.move(0.05f * k * wave(t, 14), 0.8f * k * (p < 0.6f ? smooth(p / 0.6f) : 1 - in(part(p, 0.6f, 0.78f))), 0).turnX(5 * k);
                squash = -0.1f * k * hill(part(p, 0.78f, 1));
            }
            default -> squash = 0.012f * wave(t, 0.45f);
        }
        return b.size(1 - squash * 0.6f, 1 + squash, 1 - squash * 0.6f);
    }

    /** True while the eyes are closed: asleep, or for the blink of an eye. seed: a number of its own for every buddy. */
    static boolean shut(Motion m, float t, int seed) {
        return m.mood == Motion.ASLEEP || m.mood != Motion.SCARED && fract(t * 0.24f + rnd(seed)) > 0.96f;
    }

    private static final String[] BEAD = {"aaB", "aaa", "aaa", "aaa"}, DOT = {"a"}, BLINK = {"aaa"}, GLAD = {".aa.", "aaaa", "a..a"}, CLOSED = {"a..a", "aaaa", ".aa."},
            GLARE = {"...aa", ".aaab", "aacbb", ".bcbb", ".bbb."};

    /** Two black eyes with a light in them, each 3 x 4 pixels. */
    static void eyes(Brush b, float t, Motion m, float x, float y, float z, float s, int seed) {
        eyes(b, t, m, x, y, z, s, seed, DARK, BEAD, DARK, WHITE);
    }

    /**
     * Two pixel eyes for every mood, on a face that looks to +z.
     *
     * @param x      how far the middle of each eye is from the middle of the face
     * @param y      height of their middle
     * @param z      the surface of the face
     * @param s      size of one pixel, around 0.3
     * @param line   color of closed eyes and of the eyebrows: it has to be seen on the fur
     * @param open   the open eye as a picture, see {@link Brush#pixels}, about 3 x 4 pixels
     * @param colors the colors of that picture, first the one of the iris
     */
    static void eyes(Brush b, float t, Motion m, float x, float y, float z, float s, int seed, int line, String[] open, int... colors) {
        for (int side = -1; side <= 1; side += 2) {
            b.push().move(side * x, y, z);
            eye(b, t, m, side, s, seed, line, open, colors);
            b.pop();
        }
    }

    /** Only one eye around 0, 0, 0 that looks to +z, for example on the side of a head. side: 1 for the right one, -1 for the left one. */
    static void eye(Brush b, float t, Motion m, int side, float s, int seed, int line, String[] open, int... colors) {
        b.push().move(0, 0, 0.03f);
        if (m.mood == Motion.HAPPY) middle(b, GLAD, s, line);
        else if (m.mood == Motion.ASLEEP) middle(b, CLOSED, s, line);
        else if (shut(m, t, seed)) middle(b.move(0, -s / 2, 0), BLINK, s, line);
        else if (m.mood == Motion.SCARED) {
            // wide open, and the pupils tremble
            middle(b, DOT, s * 5.2f, line);
            middle(b.move(0, 0, 0.03f), DOT, s * 4.2f, WHITE);
            middle(b.move(0.3f * s * wave(t, 6), 0.4f * s * wave(t, 4.1f), 0.03f), DOT, s * 1.6f, DARK);
        } else if (m.mood == Motion.ANGRY) {
            int c = colors[0];
            boolean dark = (c >> 16 & 255) + (c >> 8 & 255) + (c & 255) < 240;
            middle(b.size(side, 1, 1), GLARE, s, line, dark ? WHITE : c, DARK);
        } else middle(b, open, s, colors);
        b.pop();
    }

    /** A flat picture around 0, 0. */
    private static void middle(Brush b, String[] rows, float s, int... colors) {
        b.pixels(rows, -rows[0].length() * s / 2, -rows.length * s / 2, 0, s, 0, colors);
    }

    private static final String[] SMILE = {"a..a", ".aa."}, LAUGH = {"aaaa", "abba", ".aa."}, SNORE = {".a.", "a.a", ".a."}, SHIVER = {"a.a.", ".a.a"}, FROWN = {".aa.", "a..a"};

    /** A pixel mouth for every mood, 4 pixels wide. y is its middle, z the surface of the face and s the size of a pixel. */
    static void mouth(Brush b, float t, Motion m, float y, float z, float s, int line) {
        b.push().move(0, y, z + 0.03f);
        switch (m.mood) {
            case Motion.HAPPY -> middle(b, LAUGH, s, line, 0xFF7A8C);
            case Motion.ASLEEP -> middle(b, SNORE, s * (0.8f + 0.2f * wave(t, 0.2f)), line);
            case Motion.SCARED -> middle(b, SHIVER, s, line);
            case Motion.ANGRY -> middle(b, FROWN, s, line);
            default -> middle(b, SMILE, s, line);
        }
        b.pop();
    }

    /** The color of the cheeks: as they are, or red when it is angry. */
    static int cheek(Motion m, int color) {
        return mix(color, 0xFF3B2E, of(m, Motion.ANGRY));
    }

    private static final String[] LETTER = {"aaaaa", "...a.", "..a..", ".a...", "aaaaa"}, CROSS = {".a.a.", "aa.aa", ".....", "aa.aa", ".a.a."};

    /**
     * The signs above the head: letters when it sleeps, hearts when it is happy, sweat when it is scared, steam when it is angry.
     * Call it once at the end, while the brush does not move with the body.
     *
     * @param top height of the head
     */
    static void show(Brush b, float t, Motion m, float top) {
        if (m.mood == Motion.CALM) return;
        float old = b.fade(of(m, m.mood));
        b.push().move(0, top, 0).bright(true).skin(SMOOTH);
        switch (m.mood) {
            case Motion.HAPPY -> hearts(b, m.moodFor);
            case Motion.ASLEEP -> letters(b, m.moodFor);
            case Motion.SCARED -> drops(b, m.moodFor);
            default -> steam(b, m.moodFor);
        }
        b.bright(false).skin(GRAIN).pop();
        b.unfade(old);
    }

    /** One rises on each side, and one above the head where it is out of the way of the jumps. */
    private static void hearts(Brush b, float t) {
        for (int i = -1; i <= 1; i++) {
            float p = fract(t * 0.42f + i / 3f), s = 2 * back(p * 5), old = b.fade((1 - p) * 3);
            b.push().move(i * (3.1f + p) + 0.4f * wave(p, 1.3f), (i == 0 ? 2.4f : -1.6f) + 3 * p, 0.9f).turnY(30 * wave(t + i, 0.3f));
            b.pic(HEART, s, s * 0.89f, 0xFF5C7E);
            b.pop();
            b.unfade(old);
        }
    }

    /** Three of them rise one after the other and get bigger. They can be read from the front and from behind. */
    private static void letters(Brush b, float t) {
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.3f + i / 3f), s = 0.17f + 0.2f * p, old = b.fade(hill(p) * 3);
            b.push().move(1.4f + 2.4f * p + 0.4f * wave(p, 1.5f), -0.4f + 4.4f * p, 0.5f).turnZ(10 * wave(p + i * 0.3f, 1));
            for (int k = 0; k < 2; k++) {
                // with a shadow, so that it is seen on snow as well as at night
                middle(b.push().move(s * 0.6f, -s * 0.6f, 0.06f), LETTER, s, 0x33406E);
                middle(b.pop().push().move(0, 0, 0.12f), LETTER, s, 0xEAF1FF);
                b.pop().turnY(180);
            }
            b.pop();
            b.unfade(old);
        }
    }

    /** Drops that jump off to both sides. */
    private static void drops(Brush b, float t) {
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 1.1f + i * 0.27f), old = b.fade((1 - p) * 3), s = i % 2 == 0 ? 1 : -1;
            b.push().move(s * (1.8f + 2.3f * p), -0.8f + 2.6f * hill(p * 0.8f), 0.9f).turnZ(s * (15 - 80 * p));
            b.cube(0, 0, 0, 0.6f, 0x6CCBFF).taper(0, 0.3f, 0, 0.6f, 0.6f, 0.7f, 0, 0, 0xA8E2FF);
            b.pop();
            b.unfade(old);
        }
    }

    /** Small clouds on both sides, and the red mark that beats. */
    private static void steam(Brush b, float t) {
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.95f + i / 2 * 0.5f), s = i % 2 == 0 ? 1 : -1, old = b.fade((1 - p) * 1.4f);
            b.cube(s * (1.5f + 2.6f * out(p)), -0.6f + 2.2f * p, 0.3f * (i / 2), 0.55f + p, 0xF2F4F8);
            b.unfade(old);
        }
        float s = 0.36f + 0.05f * wave(t, 3.8f);
        b.move(0.9f, 1.6f, 1);
        for (int k = 0; k < 2; k++) middle(b.turnY(k * 180).move(0, 0, 0.05f), CROSS, s, 0xF0352B);
    }
}
