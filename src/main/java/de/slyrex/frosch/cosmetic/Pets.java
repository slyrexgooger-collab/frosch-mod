package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Buddies.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The second half of the animals. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Pets {
    private Pets() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.buddy("penguin", "Penguin", Pets::penguin).style("Classic", 0x2F3546, 0xD62839).style("Emperor", 0x262A35, 0xFFC43A).style("Rockhopper", 0x2B2F3C, 0xFFD93A).style("Chick", 0xA7B0BE, 0xFFFFFF)
                .style("Pink scarf", 0xFF8FBE, 0x2F3546).style("Blue scarf", 0x3F7BE8, 0x2F3546).style("Green scarf", 0x3FA34D, 0x2F3546).style("Gold", 0xFFC83A, 0x9B4DE0).style("Theme", 0x4ADE80);
        Wardrobe.buddy("cat", "Cat on a cloud", Pets::cat).style("Black", 0x2F2B3A, 0xB8F24A).style("Tabby", 0xA88C69, 0x5F4833).style("Siamese", 0xF4E9D6, 0x5A4436).style("Calico", 0xFCF8F1, 0xE58F3F).style("British", 0x8D95A6, 0xFFA824)
                .style("Ragdoll", 0xF9F4EC, 0xA3846C).style("Red", 0xEA8E3D, 0xFFF4E4).style("White", 0xF9FAFD, 0x5FB4F5).style("Tuxedo", 0x24222D, 0xFFFFFF).style("Theme", 0x4ADE80);
        Wardrobe.buddy("duck", "Cool duck", Pets::duck).style("Yellow", 0xFFD93A, 0xFF8A1E).style("Mallard", 0x1F8250, 0xB8AFA2).style("White", 0xF7F8FB, 0xFF9A2E).style("Rubber duck", 0xFFCF1F, 0xF2442A)
                .style("Black swan", 0x32313E, 0xE23A3A).style("Theme", 0x4ADE80);
        Wardrobe.buddy("capybara", "Capybara", Pets::capybara).style("Brown", 0xA57650, 0xFF9A24).style("Dark", 0x68493A, 0xFF9A24).style("White", 0xF4EDE2, 0x6FB4F0).style("Golden", 0xF0BC50, 0x7C8F3A)
                .style("Pink", 0xF9B2C8, 0xE0679B).style("Mossy", 0x8CA856, 0xF07CC8).style("Spa", 0xC0926A, 0x9CD66A).style("Ocean", 0x6E95E0, 0xF7C832).style("Nether", 0x4E2E30, 0xFF7A1E).style("Ender", 0x3A2C58, 0x2FBF9E).style("Theme", 0x4ADE80);
        Wardrobe.buddy("turtle", "Sea turtle", Pets::turtle).style("Green", 0x7CC46A, 0x8F6232).style("Sea blue", 0x63CADB, 0x2F6FB2).style("Lava", 0x4E3A40, 0xFF7A1E).style("Moss", 0x9CB85C, 0xFF9CC4)
                .style("Gold", 0xFFD65A, 0xE3A021).style("Cherry", 0xFFC6D8, 0xDF7EA6).style("Theme", 0x4ADE80);
        Wardrobe.buddy("panda", "Panda", Pets::panda).style("Panda", 0xF7F5F1, 0x302E38).style("Brown", 0xEBDDC8, 0x7C5438).style("Lazy", 0xF7F5F1, 0x5A5668).style("Playful", 0xF7F5F1, 0xFF7A8C)
                .style("Aggressive", 0x302E38, 0xE0412F).style("Worried", 0x302E38, 0x8FD8FF).style("Red panda", 0xB8532C, 0xE9B07A).style("Theme", 0x4ADE80);
        Wardrobe.buddy("fox", "Fox", Pets::fox).style("Red", 0xEB8A3C, 0xFFF6E9).style("Snow", 0xF1F5F9, 0xA9B8CA).style("Black", 0x3A3845, 0xFFC247).style("Fennec", 0xF2D59F, 0x4A3626)
                .style("Spirit", 0xE6EEFF, 0x5FE9FF).style("Theme", 0x4ADE80);
    }

    // ---------- penguin ----------

    /** Back, belly, face, flippers, beak and feet, iris, lines, cheeks. */
    private static final int[][] PENGUINS = {
            {0x2F3546, 0xF7FAFF, 0xF7FAFF, 0x222736, 0xFF9A2E, 0x14121A, 0x2F3546, 0xFFB3C4}, {0x262A35, 0xFFFCF2, 0xFFFCF2, 0x1B1E27, 0xF08A3C, 0x14121A, 0x262A35, 0xFFC43A},
            {0x2B2F3C, 0xF4F7FC, 0xF4F7FC, 0x1E212B, 0xE8542E, 0xD8342B, 0x2B2F3C, 0xFFB3C4}, {0xA7B0BE, 0xDDE3EB, 0xFFFFFF, 0x8E98A8, 0x4A4F5C, 0x14121A, 0x3A3F4C, 0xFFC6D2},
            {0xFFC83A, 0xFFF3C4, 0xFFF3C4, 0xE0A020, 0xFF7E22, 0x14121A, 0x8A5A08, 0xFFA24E}};
    /** The scarves of the styles. 0: it wears none. */
    private static final int[] SCARVES = {0xD62839, 0, 0xFFC93A, 0x6DBBF7, 0xFF8FBE, 0x3F7BE8, 0x3FA34D, 0x9B4DE0};
    private static final String[] PENGUIN_FACE = {"......", "aa..aa", "aaaaaa", "aaaaaa", ".aaaa."}, TASSELS = {"a.a"};

    /** A penguin on an ice floe. Now and then a fish jumps by. */
    static void penguin(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = PENGUINS[kind < 4 ? kind : kind == 7 ? 4 : 0];
        int scarf = kind < SCARVES.length ? SCARVES[kind] : m.color;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, angry = Feel.of(m, Motion.ANGRY), hunt = m.mood == Motion.CALM ? part(fract(t / 8), 0.6f, 0.76f) : 0;
        b.push().size(0.62f);
        // the floe rocks a little
        b.push().move(0, 0.2f + 0.2f * wave(t, 0.25f), 0).turnY(20).turnZ(1.6f * wave(t, 0.2f)).skin(GEM);
        b.on(0, 0, 0, 8, 1.2f, 7, 0x8CCBEF).on(0, 1.2f, 0, 11, 1.2f, 9.6f, 0xCDEEFF);
        b.skin(FUR).on(-1.2f, 2.4f, 0.6f, 7, 0.3f, 6.6f, 0xFFFFFF).on(4, 2.4f, -2.6f, 2.2f, 1.1f, 2.6f, 0xEAF8FF).pop();
        b.move(0, 2.7f, 0).push();
        Feel.move(b, t, m, 4);
        b.turnZ(5 * awake * wave(t, 0.9f)).skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) b.on(s * 1.6f, 0, 1.3f + sleep, 2.3f, 0.7f, 3.4f, c[4]);
        b.move(0, 0.5f * awake, 0).skin(kind == 7 ? METAL : FUR);
        b.on(0, 0, 0, 7, 5.4f, 5.4f, c[0]).on(0, 0.2f, 0.6f, 5.6f, 4.8f, 5.2f, c[1]).on(0, 0.4f, -3, 2.2f, 1.2f, 1.4f, c[3]);
        if (kind == 1) b.on(0, 3.8f, 0.65f, 5.4f, 1.2f, 5.2f, 0xFFD97A);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).move(3.5f, 4.9f, 0).turnZ(9 + 18 * awake * Math.max(0, wave(t + s * 0.1f, 0.8f)) + 95 * Feel.jump(m) + 40 * angry * Math.abs(wave(t, 2)));
            b.cube(0.35f, -2.1f, 0, 0.9f, 4.6f, 3, c[3]).pop();
        }
        penguinHead(b, t, m, c, hunt);
        if (scarf != 0) {
            int light = mix(scarf, 0xFFFFFF, 0.4f);
            b.skin(FUR).on(0, 4.5f, 0, 7.7f, 1.6f, 6.1f, scarf);
            b.push().move(2, 5.2f, 3.1f).turnZ(6 * wave(t, 0.6f));
            b.box(-1, -3.9f, 0, 2, 4, 0.7f, scarf).box(-1.05f, -3.1f, -0.05f, 2.1f, 0.6f, 0.8f, light);
            front(b, TASSELS, 0, -4.2f, 0.4f, 0.66f, light).pop();
        }
        b.pop();
        if (hunt > 0 && hunt < 1 && !b.rough) {
            b.push().move(lerp(-7, 7, hunt), 7 * hill(hunt) - 1, 6.5f).turnZ(lerp(62, -62, hunt)).skin(SCALES);
            b.cube(0, 0, 0, 2.8f, 1.6f, 1, 0x5DA8E8).cube(-1.9f, 0, 0, 1, 2, 0.5f, 0x3F7FC4).cube(0.2f, 0.9f, 0, 1, 0.5f, 0.4f, 0x3F7FC4);
            front(b, PIXEL, 0.9f, 0.3f, 0.5f, 0.45f, 0x14121A).pop();
        }
        b.pop().skin(GRAIN);
        Feel.show(b, t, m, 8.8f - sleep);
    }

    /** hunt: how far the fish has come that it follows with its eyes. */
    private static void penguinHead(Brush b, float t, Motion m, int[] c, float hunt) {
        int kind = m.style;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep;
        b.push().move(0, 5.9f - 0.9f * sleep, 0.2f).turnY(hunt > 0 && hunt < 1 ? lerp(-48, 48, hunt) : 14 * awake * wave(t, 0.17f)).turnX(12 * sleep - 10 * hill(hunt)).turnZ(4 * awake * wave(t, 0.23f));
        b.on(0, 0, 0, 6.2f, 5, 5.2f, c[0]);
        front(b, PENGUIN_FACE, 0, 2.5f, 2.6f, 1, c[2]);
        b.skin(GRAIN).cube(0, 1.9f, 3.4f, 2.2f, 0.9f, 1.8f, c[4]).cube(0, 1.2f, 3.1f, 1.7f, 0.5f, 1.2f, shade(c[4], 0.8f)).skin(FUR);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            front(b, PIXEL, 2.4f, 1.6f, 2.63f, 0.7f, Feel.cheek(m, c[7]));
            if (kind == 1) b.cube(2.95f, 2, -0.4f, 0.6f, 2.6f, 2.4f, 0xFFC43A);
            // the yellow feathers of a rockhopper
            if (kind == 2) for (int i = 0; i < 3; i++) b.push().move(2.2f, 4.3f, 1.5f - i).turnZ(-56 - 18 * i).turnX(-22).on(0, 0, 0, 0.8f, 3.6f - 0.4f * i, 0.8f, 0xFFD93A).pop();
            b.pop();
        }
        if ((kind == 2 || kind == 3) && m.hat == null) for (int i = -1; i <= 1; i++) b.on(i * 1.3f, 5, 0.4f - Math.abs(i), 0.9f, i == 0 ? 1.7f : 1.1f, 0.9f, c[0]);
        Feel.eyes(b, t, m, 1.6f, 3, 2.63f, 0.46f, 10, c[6], BEADS, c[5], 0xFFFFFF);
        m.wearHat(b, t, 5.4f, -0.1f, 5.6f);
        b.skin(FUR).pop();
    }

    // ---------- cat ----------

    /** Coat, paws, muzzle, ears, inside of the ears, iris, lines, first and second marking, tip of the tail. */
    private static final int[][] CATS = {
            {0x2F2B3A, 0x443E55, 0x443E55, 0x2F2B3A, 0xFF9CC0, 0xB8F24A, 0xD9D2EC, 0, 0, 0xF4F8FF}, {0xA88C69, 0xEDE2D0, 0xF3EADB, 0xA88C69, 0xE8A99A, 0x9BDD55, 0x3A2A1E, 0x5F4833, 0, 0x5F4833},
            {0xF4E9D6, 0x5A4436, 0x5A4436, 0x5A4436, 0xB08A78, 0x5DB9FF, 0x241812, 0x6E5545, 0, 0x5A4436}, {0xFCF8F1, 0xFCF8F1, 0xFFFFFF, 0xE58F3F, 0xFFB3C4, 0xF0B63A, 0x3A2A24, 0xE58F3F, 0x3B302E, 0x3B302E},
            {0x8D95A6, 0x747C8E, 0xAAB2C1, 0x8D95A6, 0xD0A7AF, 0xFFA824, 0x30364A, 0, 0, 0x747C8E}, {0xF9F4EC, 0xFFFFFF, 0xFFFFFF, 0xA3846C, 0xE3B7A8, 0x6DBBF7, 0x5A4638, 0xC4A78F, 0, 0xA3846C},
            {0xEA8E3D, 0xFFF1DE, 0xFFF4E4, 0xEA8E3D, 0xFFB79C, 0x9ADB4F, 0x5E2C0C, 0xC2641F, 0, 0xFFF4E4}, {0xF9FAFD, 0xFFFFFF, 0xFFFFFF, 0xF9FAFD, 0xFFB9CC, 0x5FB4F5, 0x565C70, 0, 0, 0xF9FAFD},
            {0x24222D, 0xFFFFFF, 0xFFFFFF, 0x24222D, 0xFF9CC0, 0xF7D84C, 0xDCD6EA, 0xFFFFFF, 0, 0x24222D}};
    private static final String[] CAT_EYE = {"AAB", "AcA", "AcA", "AAA"},
            TIGER_FACE = {"a.aaa.a", "..a.a..", ".......", ".......", "......."}, TIGER_HEAD = {"a.a.a.a", "a.a.a.a", "..a.a.."}, TIGER_BACK = {"aaaaaa", "......", "aaaaaa", "......", "aaaaaa", "......", "aaaaaa"},
            TIGER_SIDE = {"a.a.a.a.", "a.a.a.a.", "..a...a.", "..a....."}, MASK = {".......", ".......", "..aaa..", ".aaaaa.", "..aaa.."}, HALVES = {"aaa..bb", "aa....b", "a......", ".......", "......."},
            PATCH_HEAD = {"aaa....", "aaa..bb", "aaa..bb"}, PATCH_BACK = {"aaa...", "aaaa..", ".aa.bb", "....bb", "bb..bb", "bbb...", ".bb..."}, PATCH_SIDE = {"..bbb..a", "..bb..aa", ".......a", "........"},
            BLAZE = {"aa...aa", "aa...aa", "aa...aa", "a.....a", "......."}, BIB = {".......", ".......", "...a...", "..aaa..", ".aaaaa."};
    /** The pictures of the breeds: face, top of the head, back and side. */
    private static final String[][] TIGER = {TIGER_FACE, TIGER_HEAD, TIGER_BACK, TIGER_SIDE}, CALICO = {HALVES, PATCH_HEAD, PATCH_BACK, PATCH_SIDE}, PLAIN = {null, null, null, null};
    private static final String[][][] BREEDS = {PLAIN, TIGER, {MASK, null, null, null}, CALICO, PLAIN, {BLAZE, null, null, null}, TIGER, PLAIN, {BIB, null, null, null}, TIGER};

    /** A cat lies on a cloud. Its collar has the color of the theme. */
    static void cat(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < CATS.length ? CATS[kind] : themeCat(m.color);
        String[][] marks = BREEDS[kind % BREEDS.length];
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, scared = Feel.of(m, Motion.SCARED), angry = Feel.of(m, Motion.ANGRY);
        b.push().size(0.58f).skin(FUR);
        cushion(b, t, kind >= CATS.length ? mix(m.color, 0xFFFFFF, 0.86f) : 0xFBFDFF);
        b.move(0, 3.4f, 0).size(1.16f);
        b.push();
        Feel.move(b, t, m, 4);
        b.skin(FUR).on(0, 0, -1.2f, 6, 4.4f + 0.2f * wave(t, 0.35f) + 0.8f * scared, 8, c[0]);
        if (kind == 8 || kind == 3 || kind == 5) b.on(0, 0.4f, 2.7f, 4.4f, 2.4f, 0.5f, 0xFFFFFF);
        if (marks[2] != null && !b.rough) top(b, marks[2], 0, 4.7f + 0.8f * scared, -1.7f, 1, c[7], c[8]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            b.on(2.7f, 0, -3.2f, 1.8f, 3.2f, 3.8f, c[0]).on(2.9f, 0, -0.6f, 1.7f, 1.1f, 2, c[1]).on(1.5f, 0, 3.6f, 1.8f, 1.4f, 2.8f, c[1]);
            if (marks[3] != null && !b.rough) side(b, marks[3], 3.62f, 2.4f, -1.2f, 1, c[7], c[8]);
            b.pop();
        }
        b.on(0, 2.4f, 2.4f, 5.4f, 1, 3.6f, m.color);
        b.skin(METAL).cube(0, 2.1f, 4.4f, 1.1f, 0xFFD24A).skin(FUR);
        catHead(b, t, m, c, marks, Math.max(scared, angry));
        // the tail: up and curled, around the body in its sleep, thick when it is afraid
        b.push().move(0, lerp(2.6f, 0.7f, sleep), -4.8f).turnZ(80 * sleep);
        float w = 1.5f + 1.2f * scared;
        for (int i = 0; i < 5; i++) {
            b.turnX((18 + 10 * sleep) * (1 - scared)).turnZ((14 * awake + 12 * angry) * wave(t - i * 0.12f, 0.45f));
            b.on(0, 0, 0, w, 2.3f, w, i == 4 ? c[9] : (kind == 1 || kind == 6) && i % 2 == 1 ? c[7] : c[0]).move(0, 2, 0);
        }
        b.pop().pop().pop().skin(GRAIN);
        Feel.show(b, t, m, 6.8f - 1.4f * sleep);
    }

    private static int[] themeCat(int c) {
        int[] k = tones(c);
        return new int[]{k[2], k[3], 0xFFFFFF, k[2], 0xFFB3C4, 0xFFD84C, k[4], c, 0, k[3]};
    }

    /** back: how far the ears are laid back. */
    private static void catHead(Brush b, float t, Motion m, int[] c, String[][] marks, float back) {
        int kind = m.style;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep;
        b.push().move(0, 3.2f - 2 * sleep, 3 + 0.6f * sleep).turnY(14 * awake * wave(t, 0.13f) + 12 * sleep).turnZ(5 * awake * wave(t, 0.19f) - 6 * sleep);
        b.on(0, 0, 0, 7, 5, 5, c[0]);
        if (marks[0] != null) front(b, marks[0], 0, 2.5f, 2.5f, 1, c[7], c[8]);
        if (marks[1] != null && !b.rough) top(b, marks[1], 0, 5, -0.4f, 1, c[7], c[8]);
        b.on(0, 0.4f, 2.6f, 3.2f, 1.9f, 0.9f, c[2]);
        front(b, NOSE, 0, 2.05f, 3.05f, 0.5f, kind == 2 ? 0x2B1E18 : 0xFF8FB0);
        for (int s = -1; s <= 1; s += 2) {
            // now and then one ear twitches
            float twitch = fract(t * 0.21f + s * 0.2f) > 0.96f ? 14 * wave(t, 8) : 0;
            int ear = kind == 3 && s > 0 ? c[8] : c[3];
            b.push().size(s, 1, 1).push().move(2.3f, 4.9f, -0.2f).turnZ(-6 - 40 * back + twitch).turnX(-20 * back);
            b.on(0, 0, 0, 2.3f, 1.6f, 1.2f, ear).on(0.25f, 1.6f, 0, 1.3f, 1, 1.2f, ear);
            front(b, PIXEL, 0, 0.8f, 0.6f, 1.2f, c[4]);
            b.pop();
            if (!b.rough) for (int i = 0; i < 2; i++) {
                float y = 1.5f - i * 0.7f, up = (0.5f - i) * 0.7f;
                b.quad(1.5f, y, 3, 0xE8E8F4, 1.5f, y + 0.16f, 3, 0xE8E8F4, 4.7f, y + up + 0.16f, 2.6f, 0xE8E8F4, 4.7f, y + up, 2.6f, 0xE8E8F4);
            }
            b.pop();
            b.push().move(s * 1.95f, 3.1f, 2.54f);
            // a white cat has two different eyes
            Feel.eye(b, t, m, s, 0.5f, 12, c[6], CAT_EYE, kind == 7 && s > 0 ? 0xF7B63C : c[5], 0xFFFFFF, 0x15121C);
            b.pop();
        }
        Feel.mouth(b, t, m, 1.05f, 3.05f, 0.4f, c[2] == 0x5A4436 ? 0x1E1410 : shade(c[2], 0.45f));
        m.wearHat(b, t, 5.5f, -0.2f, 5.6f);
        b.skin(FUR).pop();
    }

    private static final String[] NOSE = {"aa"};

    /** A cloud out of boxes, 13 wide. Its top is at 3.4. */
    private static void cushion(Brush b, float t, int color) {
        float[][] p = {{0, 1, 0, 13, 2.4f, 9}, {-4.6f, 0.6f, 1.4f, 6.4f, 2.5f, 7.4f}, {4.7f, 0.4f, -0.8f, 6.8f, 2.6f, 7.4f}, {0.6f, 0, 0.4f, 8.6f, 1.6f, 6.6f}, {-5, 2.6f, -2.6f, 4.4f, 1.9f, 3.8f}, {5.6f, 2.4f, 1.8f, 3.4f, 1.7f, 3.6f}};
        for (int i = 0; i < p.length; i++) {
            float[] q = p[i];
            b.on(q[0], Math.max(0, q[1] + (i == 0 ? 0 : 0.2f * wave(t + i * 0.7f, 0.3f))), q[2], q[3], q[4], q[5], i == 3 ? shade(color, 0.86f) : color);
        }
    }

    // ---------- duck ----------

    /** Body, chest, wings, head, beak, glasses. */
    private static final int[][] DUCKS = {
            {0xFFD93A, 0xFFE873, 0xF2BE22, 0xFFE04A, 0xFF8A1E, 0x16171D}, {0xB8AFA2, 0x7A4C36, 0x8E8578, 0x1F8250, 0xF2C13C, 0x16171D}, {0xF7F8FB, 0xFFFFFF, 0xDDE3EC, 0xFBFCFE, 0xFF9A2E, 0x16171D},
            {0xFFCF1F, 0xFFE368, 0xF5B70C, 0xFFD62E, 0xF2442A, 0x2F6FE0}, {0x32313E, 0x454456, 0x23222D, 0x32313E, 0xE23A3A, 0xE8B23C}};
    private static final String[] SHADES = {"aaaaaaaaaaaaa", ".aabaa.aabaa.", ".abaaa.abaaa.", "..aaa...aaa.."};

    private static int[] themeDuck(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[2], k[1], mix(c, 0xFFFFFF, 0.12f), 0xFF8A1E, 0x16171D};
    }

    /** A duck with sunglasses. It pushes them up when it is happy, and they slip down when it is upset. */
    static void duck(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < DUCKS.length ? DUCKS[kind] : themeDuck(m.color);
        boolean calm = m.mood == Motion.CALM, swan = kind == 4;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, jump = Feel.jump(m), upset = Math.max(Feel.of(m, Motion.SCARED), Feel.of(m, Motion.ANGRY)), up = Math.max(sleep, Feel.of(m, Motion.HAPPY));
        float swim = wave(t, 0.7f), neck = swan ? 3.2f - 2.2f * sleep : 0;
        b.push().size(0.62f);
        // square rings on the water
        if (!b.rough) for (int i = 0; i < 2; i++) {
            float q = fract(t * 0.5f + i * 0.5f), r = 7 + q * 5;
            b.push().turnY(45).bright(true).disc(4, 0.1f, r, 0x0180D8FF, r + 1.2f, alpha(0x9BE4FF, 0.6f * (1 - q)));
            b.bright(false).pop();
        }
        b.push();
        Feel.move(b, t, m, 4);
        b.turnZ(4 * awake * swim).move(0, 0.3f + 0.3f * swim, 0).skin(kind == 3 ? SMOOTH : FUR);
        b.on(0, 0, -0.6f, 7.6f, 4.4f, 9, c[0]).on(0, 0.5f, 4.1f, 6.2f, 3.6f, 0.9f, c[1]);
        // the tail wags now and then
        b.push().move(0, 3.4f, -4.6f).turnY(16 * wave(t, 2.6f) * hill(part(fract(t / 4), 0.55f, 0.95f))).turnX(26).cube(0, 0.3f, -0.9f, 5, 1.7f, 2.8f, c[0]).cube(0, 0.8f, -2.5f, 3, 1.2f, 2, c[2]).pop();
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).move(3.8f, 4, 0.6f).turnZ(5 + 8 * awake * Math.max(0, wave(t, 1.4f)) + 85 * jump + 30 * upset * Math.abs(wave(t, 2.4f)));
            b.box(0, -3.2f, -3.8f, 1, 3.4f, 5.6f, c[2]);
            if (!b.rough) b.box(0.1f, -2.6f, -5.3f, 0.8f, 1.7f, 1.5f, shade(c[2], 0.84f));
            if (kind == 1) b.box(0.15f, -2.5f, -2.8f, 1, 0.9f, 3.2f, 0x3C6FE0).box(0.12f, -1.6f, -2.8f, 1, 0.4f, 3.2f, 0xF4F4F0);
            b.pop();
        }
        b.push().move(0, 4.1f + neck - 1.4f * sleep, 1.9f).turnY(12 * awake * wave(t, 0.17f)).turnX(9 * sleep);
        if (swan) b.on(0, -neck - 1, -0.4f, 3.2f, neck + 1.4f, 3.2f, c[0]);
        b.on(0, 0, 0, 6, 5.4f, 5.6f, c[3]);
        if (kind == 1) b.on(0, -0.3f, 0, 6.3f, 0.8f, 5.9f, 0xF4F4F0);
        if (m.hat == null && !b.rough) b.on(0, 5.4f, -0.5f, 1.5f, 0.8f, 1.6f, c[3]).on(0, 6, -1.1f, 0.9f, 0.9f, 1, c[3]);
        // the beak says something
        float word = fract(t / 5), quack = calm ? hill(part(word, 0.5f, 0.55f)) + hill(part(word, 0.58f, 0.63f)) : jump;
        b.skin(GRAIN).cube(0, 1.7f, 4, 4, 0.9f, 2.6f, c[4]);
        if (swan) b.cube(0, 1.7f, 4.8f, 4.1f, 1, 0.5f, 0xFFFFFF);
        if (!b.rough) b.push().move(0, 1.2f, 2.7f).turnX(24 * quack).cube(0, -0.2f, 1, 3.2f, 0.6f, 2.1f, shade(c[4], 0.82f)).pop();
        if (!calm) Feel.eyes(b, t, m, 1.6f, 3.4f, 2.8f, 0.48f, 8, swan ? 0xE4E0F0 : 0x14121A, BEADS, 0x14121A, 0xFFFFFF);
        shades(b.push().move(0, 2.1f * up - 1.3f * upset, 0.9f * upset), t, c[5]);
        b.pop();
        m.wearHat(b, t, 5.8f, -0.3f, 5.6f);
        b.pop();
        // rubber shines
        if (kind == 3) for (int i = 0; i < 2; i++) Props.glint(b, i == 0 ? 2.6f : -3, 3 + i * 4, i == 0 ? 4.8f : 3, 3.2f, t, 40 + i, 0xFFFFFF);
        b.pop().pop().skin(GRAIN);
        Feel.show(b, t, m, 6.6f + 0.62f * neck);
    }

    /** The sunglasses. */
    private static void shades(Brush b, float t, int color) {
        b.skin(SMOOTH).cube(0, 4.05f, 2.95f, 6.5f, 0.5f, 0.35f, color);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 1.6f, 3.3f, 2.95f, 2.5f, 1.5f, 0.35f, color).cube(s * 3.12f, 4.05f, 0.95f, 0.25f, 0.5f, 4.2f, color);
        if (b.rough) return;
        front(b, SHADES, 0, 3.3f, 3.13f, 0.5f, color, 0xFFFFFF);
        // a light runs over them
        float p = fract(t * 0.22f) * 3;
        if (p < 1) b.bright(true).cube(-2.6f + 5.2f * p, 3.35f, 3.2f, 0.4f, 1.5f, 0.05f, alpha(0xFFFFFF, hill(p))).bright(false);
    }

    // ---------- capybara ----------

    /** Fur, darker fur, muzzle, lines, iris, wood, darker wood, hoops, water, what it has on its head, what swims in the tub. */
    private static final int[][] CAPYBARAS = {
            {0xA57650, 0x7C5232, 0x8D6040, 0x2A1A10, 0x14121A, 0xB98048, 0x8E5C30, 0x5E6675, 0x4FC3E8, 0, 0}, {0x68493A, 0x46322A, 0x543B2F, 0x17100C, 0x0C0A0E, 0x7D5A36, 0x5A3E22, 0x4A505C, 0x4FC3E8, 0, 1},
            {0xF4EDE2, 0xD3C4B0, 0xE6D9C7, 0x6A5646, 0x14121A, 0xE3D3A2, 0xC0AA74, 0x8A93A3, 0x6FD4F0, 1, 1}, {0xF0BC50, 0xC98F2C, 0xDCA43C, 0x5E3A0E, 0x14121A, 0xDDBE55, 0xB2912F, 0x7C8F3A, 0x5AD0DE, 0, 3},
            {0xF9B2C8, 0xDC83A2, 0xEE9DB7, 0x7A3450, 0x14121A, 0xEFC3BE, 0xD19A98, 0xB86C84, 0x9AD9F2, 2, 2}, {0x8CA856, 0x627F3B, 0x76934A, 0x2A3A16, 0x14121A, 0x7E4C3C, 0x5A3128, 0x5F7C39, 0x4FB8A0, 3, 3},
            {0xC0926A, 0x916848, 0xA97A54, 0x2F1E12, 0x14121A, 0xECE7E0, 0xCFC8BE, 0xE9B84A, 0x8FE6EE, 1, 1}, {0x6E95E0, 0x4668BA, 0x5A80CE, 0x14234E, 0x14121A, 0x63A99A, 0x3F7F78, 0x2B5F5C, 0x3F8BE8, 4, 0},
            {0x4E2E30, 0x331D1F, 0x613638, 0xFFB23C, 0xFFC247, 0x86364A, 0x5A2230, 0x2A1A1E, 0xFF7A1E, 5, 0}, {0x3A2C58, 0x251B3E, 0x4C3A78, 0xE6B8FF, 0xD58BFF, 0xE4E2A8, 0xC2BF86, 0x7A4AAE, 0x6A35DA, 6, 0}};
    private static final String[] NOSTRILS = {"a..a"}, LID = {"ccc", "aaB", "aaa"}, SLICE = {"aaa", "aba", "aaa"};

    private static int[] themeCapybara(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[1], shade(c, 0.84f), k[4], 0x14121A, 0xB98048, 0x8E5C30, 0x5E6675, 0x4FC3E8, 0, 1};
    }

    /** Nothing can upset it. It sits in a tub of warm water and has something on its head. */
    static void capybara(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < CAPYBARAS.length ? CAPYBARAS[kind] : themeCapybara(m.color);
        boolean lava = kind == 8;
        float scared = Feel.of(m, Motion.SCARED), jump = Feel.jump(m);
        b.push().size(0.58f).skin(WOOD);
        // the tub: planks, a floor, hoops and handles
        b.ring(0, 5.2f, 5.4f, 1, c[5]).on(0, 0.02f, 0, 10.8f, 0.8f, 10.8f, c[6]);
        if (!b.rough) {
            for (int s = -1; s <= 1; s += 2) b.on(s * 5.9f, 5.2f, -1, 1, 1.3f, 3, c[6]);
            b.skin(METAL).ring(0.9f, 0.8f, 5.42f, 1.15f, c[7]).ring(3.5f, 0.8f, 5.42f, 1.15f, c[7]);
        }
        b.skin(SMOOTH).bright(lava).on(0, 3.2f, 0, 10.8f, 0.4f, 10.8f, lava ? c[8] : alpha(c[8], 0.78f)).bright(false);
        if (!b.rough) toy(b, t, c[10]);
        // scared, it goes under up to its eyes
        b.push().move(0, 1 + 0.25f * wave(t, 0.3f) - 2.4f * scared, 0);
        Feel.move(b, t, m, 6);
        b.skin(FUR).on(0, 2.6f * scared, -2, 6.6f, 6 - 2.6f * scared, 6.2f, c[0]);
        capybaraHead(b, t, m, c);
        b.pop();
        b.skin(FUR);
        if (!b.rough) for (int s = -1; s <= 1; s += 2) b.on(s * 4.1f, 5 + 7 * jump, 5.6f, 1.9f, 1, 2.4f, c[1]);
        // steam, or sparks out of the lava; and drops when it jumps
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 2 : 5); i++) {
            float p = fract(t * 0.3f + i * 0.2f);
            b.cube((rnd(i) - 0.5f) * 9 + wave(t + i, 0.3f), 4.5f + p * 9, (rnd(i + 6) - 0.5f) * 9, lava ? 1.3f * (1 - p) : 1 + p * 1.8f, alpha(lava ? 0xFFB23C : 0xFFFFFF, (lava ? 0.9f : 0.3f) * hill(p)));
        }
        if (jump > 0 && !b.rough) for (int i = 0; i < 6; i++) b.cube(sin(i * 60 + 20) * (4 + 3 * jump), 4 + (3 + 3 * rnd(i)) * jump, cos(i * 60 + 20) * (4 + 3 * jump), 0.9f, alpha(c[8], 0.9f * jump));
        b.bright(false).skin(GRAIN).pop();
        Feel.show(b, t, m, 7 - 1.6f * scared);
    }

    private static void capybaraHead(Brush b, float t, Motion m, int[] c) {
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep;
        b.push().move(0, 4.5f - 0.5f * sleep, 0.4f + 0.6f * sleep - 2.2f * Feel.of(m, Motion.SCARED)).turnY(10 * awake * wave(t, 0.11f)).turnZ(3 * awake * wave(t, 0.17f)).turnX(5 * sleep);
        b.on(0, 0, 0.8f, 5.6f, 6, 7, c[0]).on(0, 0.1f, 4.6f, 5, 3.6f, 2.2f, c[2]);
        front(b, NOSTRILS, 0, 2.9f, 5.7f, 0.8f, c[3]);
        Feel.mouth(b, t, m, 1.2f, 5.7f, 0.5f, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            float twitch = fract(t * 0.19f + s * 0.23f) > 0.95f ? 16 * wave(t, 7) : 0;
            b.push().size(s, 1, 1).push().move(2.2f, 5.7f, -1.7f).turnZ(-12 + twitch).on(0, 0, 0, 1.5f, 1.4f, 0.9f, c[1]).pop();
            front(b, PIXEL, 2.3f, 3.9f, 4.3f, 0.8f, Feel.cheek(m, mix(c[0], 0xFF8C8C, 0.35f))).pop();
        }
        if (m.style == 6 && (m.mood == Motion.CALM || m.mood == Motion.ASLEEP)) for (int s = -1; s <= 1; s += 2) {
            // slices of cucumber on the eyes
            b.cube(s * 1.7f, 4.8f, 4.45f, 2, 2, 0.4f, 0x4E9A3A);
            front(b, SLICE, s * 1.7f, 4.8f, 4.65f, 0.55f, 0xDDF5AE, 0x9CD66A);
        } else Feel.eyes(b, t, m, 1.7f, 4.9f, 4.33f, 0.5f, 16, c[3], LID, c[4], 0xFFFFFF, c[1]);
        if (m.hat == null) {
            b.push().move(0, 6, 1).turnZ(4 * wave(t, 0.3f));
            treat(b, t, c[9]);
            b.pop();
        } else m.wearHat(b, t, 6.7f, 0.4f, 4.8f);
        b.pop();
    }

    /** What lies on its head: 0 a mandarin, 1 a towel, 2 and 3 a flower, 4 a puffer fish, 5 a flame, 6 an ender pearl. */
    private static void treat(Brush b, float t, int kind) {
        b.skin(GRAIN);
        switch (kind) {
            case 0 -> b.on(0, 0, 0, 2.8f, 2.3f, 2.8f, 0xFF9A24).on(0, 2.3f, 0, 0.6f, 0.6f, 0.6f, 0x5A7A2A).on(0.9f, 2.5f, 0, 1.5f, 0.3f, 0.9f, 0x5CBF4C);
            case 1 -> b.skin(FUR).on(0, 0, 0, 4.8f, 0.9f, 3.8f, 0xFFFFFF).on(0, 0.9f, 0.1f, 4.6f, 0.9f, 3.6f, 0xEEF3FA).on(1.2f, -0.02f, 0.05f, 0.8f, 1.9f, 3.9f, 0x6FB4F0);
            case 2, 3 -> {
                for (int i = 0; i < 4; i++) b.push().turnY(i * 90 + 45).turnX(-14).on(0, 0, 1.5f, 1.9f, 0.5f, 2, kind == 2 ? 0xFFD3E4 : 0xF07CC8).pop();
                b.on(0, 0, 0, 1.4f, 1.1f, 1.4f, kind == 2 ? 0xE0679B : 0xFFE36B);
            }
            case 4 -> {
                b.on(0, 0, 0, 2.8f, 2.4f, 2.6f, 0xF7C832).on(0, -0.02f, 0.04f, 2.6f, 0.9f, 2.7f, 0xFFF6DC);
                front(b, NOSTRILS, 0, 1.6f, 1.3f, 0.6f, 0x14121A);
                for (int s = -1; s <= 1; s += 2) b.cube(s * 1.7f, 1.2f, 0, 0.7f, 0.9f, 0.3f, 0xE8952A).on(s * 0.9f, 2.4f, 0, 0.5f, 0.6f, 0.5f, 0xE8952A);
            }
            case 5 -> {
                b.bright(true).skin(SMOOTH);
                for (int i = 0; i < 4; i++) {
                    float p = fract(t * 0.9f + i / 4f), s = 2 - 1.5f * p;
                    b.cube(0.5f * wave(p + i, 1), 0.8f + 3 * p, 0, s, s * 1.2f, s, ramp(Props.FIRE, 0.15f + 0.6f * p));
                }
                b.bright(false);
            }
            default -> {
                float y = 1.3f + 0.3f * wave(t, 0.4f);
                b.bright(true).skin(GEM).cube(0, y, 0, 2, 0x2FBF9E).bright(false);
                front(b, PIXEL, -0.3f, y + 0.3f, 1, 0.7f, 0xC8FFF0);
            }
        }
    }

    /** What swims next to it: 0 nothing, 1 a rubber duck, 2 petals, 3 a lily pad. */
    private static void toy(Brush b, float t, int kind) {
        if (kind == 0) return;
        b.push().move(4, 3.5f + 0.1f * wave(t, 0.5f), 2.4f + wave(t, 0.07f)).turnY(20 + 30 * wave(t, 0.1f)).skin(GRAIN);
        switch (kind) {
            case 1 -> b.on(0, 0, -0.2f, 2, 1.2f, 2.6f, 0xFFD93A).on(0, 1.1f, 0.6f, 1.5f, 1.4f, 1.5f, 0xFFE04A).on(0, 1.4f, 1.6f, 0.9f, 0.4f, 0.8f, 0xFF8A1E);
            case 2 -> {
                for (int i = 0; i < 4; i++) b.on(i % 2 * 1.4f - 0.7f, 0, i * 1.7f - 5, 1, 0.2f, 1.2f, i == 1 ? 0xFFE3EE : 0xFFB3D1);
            }
            default -> b.on(0, 0, 0, 2.4f, 0.2f, 2.6f, 0x4E9A3A).on(0.2f, 0.2f, -0.2f, 1, 0.7f, 1, 0xFFC1DA);
        }
        b.pop();
    }

    // ---------- turtle ----------

    /** Skin, spots, lines of the shell, its plates, its rim, belly, lines of the face, iris. */
    private static final int[][] TURTLES = {
            {0x7CC46A, 0x559C4C, 0xCDA364, 0x8F6232, 0x6E4A22, 0xEBDCA6, 0x24401E, 0x14121A}, {0x63CADB, 0x3B98B5, 0x9BE6EC, 0x2F6FB2, 0x1F4E8C, 0xE8FAFF, 0x12405A, 0x14121A},
            {0x4E3A40, 0x34262B, 0xFF7A1E, 0x2A1E20, 0x3A2B2D, 0xFF9E3C, 0xFFB23C, 0xFFC247}, {0x9CB85C, 0x748F40, 0xA9CF6A, 0x5E8C3A, 0x47702B, 0xE6DFB0, 0x2E3E16, 0x14121A},
            {0xFFD65A, 0xE0A92E, 0xFFF0B8, 0xE3A021, 0xB87A14, 0xFFF6D6, 0x7A4A08, 0x14121A}, {0xFFC6D8, 0xEE94B4, 0xFFEAF1, 0xDF7EA6, 0x8A4A5C, 0xFFF6FA, 0x8A3A58, 0x14121A}};
    private static final String[] LOW_PLATES = {"aaaa.aaaaa.aaaa", "aaaa.aaaaa.aaaa"}, HIGH_PLATES = {"aaaa.aaaaaa.aaaa", "aaaa.aaaaaa.aaaa"}, FIN_SPOTS = {".a...a", "a..aa.", "....a."},
            HEAD_SPOTS = {"aa.aa", "..a..", "a...a", "aa.aa"}, CHILD = {"a...a", "a...a"}, CHILD_ASLEEP = {"aa.aa"};

    private static int[] themeTurtle(int c) {
        int[] k = tones(c);
        return new int[]{k[2], k[0], k[3], k[1], shade(c, 0.5f), k[3], k[4], 0x14121A};
    }

    /** A sea turtle that swims. Its child rides on the shell; when it is scared it goes into it. */
    static void turtle(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < TURTLES.length ? TURTLES[kind] : themeTurtle(m.color);
        boolean lava = kind == 2, moss = kind == 3;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, hide = Feel.of(m, Motion.SCARED), swim = awake * wave(t, 0.5f);
        b.push().size(0.6f).push().move(0, awake * (1.6f + 0.7f * swim), 0);
        Feel.move(b, t, m, 4);
        b.turnX(-4 * awake * wave(t - 0.25f, 0.5f)).turnZ(4 * awake * wave(t, 0.27f)).skin(kind == 4 ? METAL : GRAIN);
        b.on(0, 0.3f, -0.6f, 9.4f, 1.6f, 11, c[5]).on(0, 1.5f, -0.6f, 13, 1.2f, 13.4f, c[4]);
        b.bright(lava).on(0, 2.7f, -0.6f, 12, 2.2f, 12.4f, c[2]).on(0, 4.9f, -0.6f, 9.6f, 1.6f, 10, c[2]).on(0, 6.5f, -0.6f, 5.8f, 0.7f, 6.2f, c[2]).bright(false);
        b.push().move(0, 0, -0.6f);
        for (int i = 0; i < 4; i++) {
            float more = i % 2 * 0.2f;
            b.turnY(90);
            front(b, LOW_PLATES, 0, 3.8f, 6 + more, 0.8f, c[3]);
            front(b, HIGH_PLATES, 0, 5.7f, 4.8f + more, 0.6f, c[3]);
        }
        b.pop();
        top(b, PIXEL, 0, 7.2f, -0.6f, 4.8f, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).push().move(4.6f - 2.4f * hide, 1.5f, 3.2f - hide).turnY(4 + 20 * awake * wave(t + 0.3f, 0.5f)).turnZ(-4 - 24 * swim).size(1 - 0.5f * hide);
            b.box(0, -0.5f, -1.9f, 6.2f, 1, 3.8f, c[0]);
            if (!b.rough) top(b, FIN_SPOTS, 3.2f, 0.5f, 0, 0.9f, c[1]);
            b.pop().move(3.2f - 1.4f * hide, 1.4f, -5.2f + 1.4f * hide).turnY(-34).turnX(14 * awake * wave(t - 0.3f, 0.5f));
            b.box(-1.5f, -0.5f, -4.2f, 3, 1, 4.4f, c[0]).pop();
        }
        turtleHead(b, t, m, c, hide);
        if (moss) garden(b, t);
        else if (!b.rough) {
            b.push().move(0, 7.2f, -0.6f).turnY(24 * awake * wave(t, 0.13f)).skin(GRAIN);
            b.on(0, 0, 0, 3.8f, 0.6f, 4, c[4]).on(0, 0.6f, 0, 3.2f, 1.3f, 3.4f, c[3]).on(0, 0.3f, 2.5f - 1.2f * hide, 2.3f, 2, 2, c[0]);
            front(b, m.mood == Motion.ASLEEP ? CHILD_ASLEEP : CHILD, 0, 1.6f, 3.5f - 1.2f * hide, 0.38f, c[6]);
            for (int s = -1; s <= 1; s += 2) b.push().size(s, 1, 1).move(1.7f, 0.4f, 1.2f).turnZ(-10 - 22 * awake * wave(t, 1)).box(0, 0, -0.6f, 1.5f, 0.4f, 1.3f, c[0]).pop();
            b.pop();
        }
        b.pop().pop().skin(GRAIN);
        Feel.show(b, t, m, 6.6f - 0.6f * sleep);
    }

    /** hide: how far it has gone into the shell. */
    private static void turtleHead(Brush b, float t, Motion m, int[] c, float hide) {
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep;
        b.push().move(0, 1.7f - 1.6f * sleep - 0.9f * hide, 5.4f - 3.8f * hide).turnY(12 * awake * (1 - hide) * wave(t, 0.19f)).turnX(-5 * awake);
        b.on(0, 0.2f, -0.6f, 3.6f, 3, 2.6f, c[0]).on(0, 0, 2.9f, 5.6f, 5, 5.4f, c[0]);
        if (!b.rough) top(b, HEAD_SPOTS, 0, 5, 2.7f, 1, c[1]);
        for (int s = -1; s <= 1; s += 2) front(b, PIXEL, s * 2.3f, 1.7f, 5.6f, 0.8f, Feel.cheek(m, mix(c[0], 0xFF9DB4, 0.4f)));
        Feel.mouth(b, t, m, 1.2f, 5.6f, 0.46f, c[6]);
        Feel.eyes(b, t, m, 1.6f, 3.2f, 5.63f, 0.5f, 14, c[6], c[7] == 0x14121A ? BEADS : CAT_EYE, c[7], 0xFFFFFF, 0x15121C);
        m.wearHat(b, t, 5.5f, 2.5f, 5);
        b.pop();
    }

    /** What grows on a shell full of moss. */
    private static void garden(Brush b, float t) {
        b.skin(FUR).on(0, 7, -0.6f, 6.4f, 0.8f, 6.8f, 0x6FA93C).on(-3.6f, 6.2f, 1.2f, 2.4f, 0.8f, 3, 0x7DB84A).on(3.4f, 6.2f, -2.4f, 2.4f, 0.8f, 3.4f, 0x7DB84A);
        b.push().move(0, 7.8f, -0.6f).turnZ(5 * wave(t, 0.4f)).skin(GRAIN).on(0, 0, 0, 0.6f, 2, 0.6f, 0x4E8C34).on(0.8f, 0.5f, 0, 1.4f, 0.3f, 0.8f, 0x5CA83C).move(0, 2.2f, 0);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).turnX(-18).on(0, 0, 1.3f, 1.7f, 0.5f, 1.7f, 0xFF9CC4).pop();
        b.on(0, 0, 0, 1.2f, 1, 1.2f, 0xFFE36B).pop();
        b.on(2, 7.8f, 1.4f, 0.4f, 1.1f, 0.4f, 0x5CA83C).on(-2, 7.8f, -2.4f, 0.4f, 1.4f, 0.4f, 0x5CA83C);
    }

    // ---------- panda ----------

    /** Fur, patches, muzzle, soles, closed eyes on the patches, nose. */
    private static final int[][] PANDAS = {{0xF7F5F1, 0x302E38, 0xFFFFFF, 0x7A6C7A, 0xECE9F4, 0x1D1B22}, {0xEBDDC8, 0x7C5438, 0xFCF5E9, 0xC09A80, 0xFFF3DF, 0x4A2E1E}};
    private static final String[] SOLE = {"a.a.a", ".....", ".aaa.", ".aaa."}, PATCH = {"aa.", "aaa", "aaa", ".aa"}, PANDA_NOSE = {"aaa", ".a."}, PANDA_EYE = {"aBB", "aaB", "aaa", "caa"};

    private static int[] themePanda(int c) {
        return new int[]{0xF7F5F1, shade(c, 0.62f), 0xFFFFFF, mix(c, 0xFFFFFF, 0.3f), 0xFFFFFF, shade(c, 0.32f)};
    }

    /** It sits and eats bamboo, one bite after the other, then it takes a new one. The styles are the characters pandas have in the game. */
    static void panda(Brush b, float t, Motion m) {
        int kind = m.style;
        if (kind == 6) {
            runner(b, t, m, 5, FOXES[5]);
            return;
        }
        int[] c = kind == 7 ? themePanda(m.color) : PANDAS[kind == 1 ? 1 : 0];
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, jump = Feel.jump(m), meal = m.mood == Motion.CALM ? fract(t / 9) : 0, fresh = part(meal, 0.84f, 0.98f);
        int bites = (int) (5.99f * part(meal, 0.1f, 0.8f)), left = fresh > 0.5f ? 5 : 5 - bites;
        float chew = bites > 0 && fresh == 0 ? Math.abs(wave(t, 1.2f)) : 0;
        b.push().size(0.6f).push();
        Feel.move(b, t, m, 4);
        b.turnZ((kind == 3 ? 5 : 2) * awake * wave(t, 0.4f)).turnX(kind == 2 ? -8 * awake : 0).skin(FUR);
        b.on(0, 0, -0.8f, 9.2f, 8, 7.4f, c[0]).on(0, 5.2f, -0.8f, 9.5f, 2.6f, 7.7f, c[1]).cube(0, 1.6f, -4.8f, 2.4f, 2.2f, 1.2f, c[0]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).push().move(3.1f, 0, 2).turnY(14).on(0, 0, 1.6f, 3.2f, 3, 4.4f, c[1]);
            if (!b.rough) front(b, SOLE, 0, 1.5f, 3.8f, 0.5f, c[3]);
            // the arms: around the bamboo, up when it jumps, down when it sleeps
            b.pop().move(4, 6.4f, 1).turnY(-32 * (1 - jump)).turnX(-74 * awake - 16 * sleep + (s > 0 ? 40 * hill(fresh) : 0) - 80 * jump - 4 * chew);
            b.cube(0, -2.2f, 0, 2.8f, 5.4f, 2.8f, c[1]);
            if (s > 0 && sleep < 0.5f) bamboo(b.move(0, -4.6f, 0).turnY(-24), left);
            b.skin(FUR).pop();
        }
        if (sleep >= 0.5f) {
            bamboo(b.push().move(0, 3.5f, 3.6f).turnY(90), 5);
            b.pop();
        }
        pandaHead(b, t, m, c, chew);
        b.pop().pop().skin(GRAIN);
        Feel.show(b, t, m, 8.6f - sleep);
    }

    /** A stick that lies along z. It is eaten from the front end, which stays where it is. */
    private static void bamboo(Brush b, int left) {
        if (left == 0) return;
        b.skin(GRAIN);
        for (int i = 0; i < left; i++) b.cube(0, 0, 2.3f - i * 1.3f, 1, 1, 1.25f, i % 2 == 0 ? 0x7CC24A : 0x93D65E);
        float end = 2.9f - left * 1.3f;
        b.cube(0.9f, 0.4f, end, 1.7f, 0.4f, 1, 0x5FA83A).cube(-0.8f, -0.4f, end - 0.4f, 1.6f, 0.4f, 1, 0x4E9A3A);
    }

    private static void pandaHead(Brush b, float t, Motion m, int[] c, float chew) {
        int kind = m.style;
        boolean calm = m.mood == Motion.CALM;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep;
        b.push().move(0, 7.2f - 1.7f * sleep, 0.6f + 0.6f * sleep).turnY(9 * awake * wave(t, 0.13f)).turnX(10 * sleep + 3 * chew).turnZ((kind == 3 ? 9 : 4) * awake * wave(t, 0.3f) + 7 * sleep).skin(FUR);
        b.on(0, 0, 0, 9.6f, 7.4f, 6.8f, c[0]).on(0, 0.3f, 3.9f, 5, 3, 1.4f, c[2]);
        front(b, PANDA_NOSE, 0, 2.8f, 4.6f, 0.6f, c[5]);
        Feel.mouth(b, t, m, 1.25f, 4.6f, 0.5f, c[5]);
        if (kind == 3 && calm) b.cube(0.3f, 0.4f - 0.2f * wave(t, 0.8f), 4.75f, 1.2f, 1.3f, 0.3f, 0xFF7A8C);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).on(3.9f, 6.2f, -0.4f, 3.4f, 3, 1.5f, c[1]);
            front(b, PATCH, 2.55f, 4.3f, 3.4f, 1, c[1]);
            front(b, PIXEL, 3.9f, 1.9f, 3.4f, 0.9f, Feel.cheek(m, mix(c[0], 0xFFA6B8, 0.45f)));
            // the brows of an angry and of a worried one
            if (calm && (kind == 4 || kind == 5)) b.push().move(2.4f, 6.5f, 3.5f).turnZ(kind == 4 ? 20 : -20).cube(0, 0, 0, 3, 0.8f, 0.3f, c[5]).pop();
            b.pop();
        }
        if (calm && kind == 5) {
            float p = fract(t * 0.45f);
            b.cube(4.2f, 5.4f - 3 * p, 3.6f, 0.7f, 1.1f, 0.4f, alpha(0x8FD8FF, 1 - p));
        }
        Feel.eyes(b, t, m, 2.45f, 4.4f, 3.45f, 0.5f, 20, c[4], kind == 2 ? LID : PANDA_EYE, 0x0C0B10, 0xFFFFFF, kind == 2 ? mix(c[1], 0xFFFFFF, 0.25f) : 0x6A6678);
        m.wearHat(b, t, 7.9f, -0.2f, 8.2f);
        b.skin(FUR).pop();
    }

    // ---------- fox and red panda ----------

    /** Fur, darker fur, belly, socks, inside of the ears, iris, lines, tip of the tail. The last one is the red panda. */
    private static final int[][] FOXES = {
            {0xEB8A3C, 0xC9661F, 0xFFF6E9, 0x3B2A2C, 0xFFD3BE, 0x14121A, 0x2E1D18, 0xFFF6E9}, {0xF1F5F9, 0xCBD7E4, 0xFFFFFF, 0xA9B8CA, 0xF4C9CF, 0x14121A, 0x46536A, 0xFFFFFF},
            {0x3A3845, 0x282631, 0x8B8C9B, 0x1C1A22, 0x8E6F7C, 0xFFC247, 0xDAD8E8, 0xF1F1F6}, {0xF2D59F, 0xDCB274, 0xFFF9EC, 0xE4C28C, 0xFFC9BD, 0x14121A, 0x5A3D22, 0x4A3626},
            {0xE6EEFF, 0xBFD0F4, 0xFFFFFF, 0x5FE9FF, 0x7FE6FF, 0x2FB4FF, 0x3558B8, 0x5FE9FF}, {0xB8532C, 0x8C3A1E, 0x3A2320, 0x2E1B1A, 0x5A2E26, 0x14121A, 0x241210, 0xE9B07A}};
    private static final String[] MUZZLE = {"........", "........", "........", "a......a", "aa....aa", "aaa..aaa"}, MASKED = {"........", "aa....aa", "........", "a......a", "aa.aa.aa", ".a.aa.a."},
            SPIRIT_MARK = {"..A..", ".A.A.", "A.A.A", "..A.."};
    /** Each part of the tail: how wide it is, how far it turns to the side and up when the fox sits, and to the side when it sleeps. */
    private static final float[][] TAIL = {{2.9f, -52, -6, -70}, {4.1f, -34, 22, -60}, {4.5f, -14, 34, -35}, {3.4f, 0, 28, -35}, {2.8f, 0, 8, -20}};

    private static int[] themeFox(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[1], k[3], k[4], mix(c, 0xFFD3DE, 0.7f), 0x14121A, k[4], k[3]};
    }

    /** A fox with sweet berries in its mouth. */
    static void fox(Brush b, float t, Motion m) {
        if (m.style < 5) runner(b, t, m, m.style, FOXES[m.style]);
        else runner(b, t, m, 6, themeFox(m.color));
    }

    /**
     * Everything that is built like a fox. It sits while its owner stands and trots when they walk; asleep it rolls up.
     *
     * @param kind 0 to 4 as the styles of the fox, 5 is the red panda, 6 the fox in the color of the theme
     */
    private static void runner(Brush b, float t, Motion m, int kind, int[] c) {
        boolean spirit = kind == 4, red = kind == 5, calm = m.mood == Motion.CALM;
        float sleep = Feel.of(m, Motion.ASLEEP), walk = calm ? smooth(m.speed * 4) : Feel.of(m, Motion.ANGRY), sit = (1 - walk) * (1 - sleep);
        // the hips, and the chest that goes up when it sits
        float hip = lerp(lerp(5.4f, 3, sit), 2.5f, sleep), lean = 30 * sit, step = calm ? 34 * clamp(m.speed) : 0, chest = hip + 7 * sin(lean), ahead = -3.4f + 7 * cos(lean);
        b.push().size(0.62f).push();
        Feel.move(b, t, m, 4);
        b.skin(FUR).push().move(0, hip, -3.4f).turnX(-lean);
        b.cube(0, 0, 3.4f, 5.6f, 5, 9.4f, c[0]).cube(0, -0.5f, 7.9f, 4.2f, 4, 1.2f, c[2]);
        if (!b.rough) b.cube(0, -1.5f, 3.6f, 5, 2.4f, 9.2f, c[2]);
        b.pop();
        for (int s = -1; s <= 1; s += 2) {
            float swing = step * wave(t + (s > 0 ? 0.23f : 0), 2.2f);
            b.push().size(s, 1, 1).push().move(1.6f, chest, ahead - 0.6f + 1.4f * sleep).turnX(swing);
            if (!b.rough) b.on(0, -chest, 0, 2, chest, 2, c[0]);
            b.bright(spirit).on(0, -chest, 0.15f, 2.3f, b.rough ? chest : Math.min(2.4f, chest * 0.5f), 2.5f, c[3]).bright(false).pop();
            b.push().move(1.9f, hip, -3.2f).turnX(-swing).cube(0.9f, -0.8f, 1.2f * sit, 2, 3.4f, lerp(3, 4.6f, sit), c[0]);
            b.bright(spirit).on(0.8f, -hip, 2.6f * sit, 2, lerp(Math.max(0.9f, hip - 2.4f), 1.2f, sit), lerp(2.2f, 3.6f, sit), c[3]).bright(false).pop().pop();
        }
        b.push().move(0, lerp(hip + 0.9f, 1.8f, sleep), -4);
        int parts = red ? 5 : 4;
        for (int i = 0; i < parts; i++) {
            float[] q = TAIL[i];
            boolean tip = i == parts - 1;
            b.turnY(8 * (1 - sleep) * wave(t - i * 0.12f, walk > 0.5f ? 1.3f : 0.5f) + sit * q[1] + sleep * q[3]).turnX(sit * q[2] + 7 * walk);
            b.bright(spirit && tip).cube(0, 0, -1.6f, q[0], q[0] * 0.96f, 3.6f, red ? tip ? c[3] : i % 2 == 1 ? c[7] : c[0] : tip ? c[7] : c[0]).bright(false).move(0, 0, -3);
        }
        b.pop().push().move(0, lerp(chest - 1, 0.1f, sleep), ahead + 1.2f - 0.4f * sleep);
        runnerHead(b, t, m, kind, c);
        b.pop().pop();
        // the fire of a spirit goes around it
        if (spirit) for (int i = 0; i < 2; i++) {
            b.push().turnY(t * 60 + i * 180).move(0, 6 + wave(t + i * 0.7f, 0.4f), 7.2f).bright(true).skin(SMOOTH);
            for (int k = 0; k < 3; k++) {
                float p = fract(t * 0.9f + k / 3f), w = 1.7f - 1.3f * p;
                b.cube(0, 2.6f * p, 0, w, w * 1.2f, w, ramp(Props.SOUL, 0.1f + 0.6f * p));
            }
            b.bright(false).pop();
        }
        b.pop().skin(GRAIN);
        Feel.show(b, t, m, lerp(8, 4.6f, sleep));
    }

    private static void runnerHead(Brush b, float t, Motion m, int kind, int[] c) {
        boolean spirit = kind == 4, red = kind == 5;
        float sleep = Feel.of(m, Motion.ASLEEP), laid = Math.max(Feel.of(m, Motion.SCARED), Feel.of(m, Motion.ANGRY));
        // now and then it throws up what it carries and catches it again
        float toss = m.mood == Motion.CALM ? part(fract(t / 7), 0.5f, 0.61f) : 0;
        int light = red ? 0xFFF2E4 : c[2];
        b.turnY(16 * (1 - sleep) * wave(t, 0.15f) + 26 * sleep).turnZ(6 * (1 - sleep) * wave(t, 0.22f)).turnX(-14 * hill(toss));
        b.on(0, 0, 0, 8, 6, 6, c[0]);
        front(b, red ? MASKED : MUZZLE, 0, 3, 3, 1, light);
        b.on(0, 0, 4.1f, 3.8f, 1.1f, 2.6f, light).on(0, 1.1f, 4, 3.6f, 1, 2.4f, red ? light : c[0]).cube(0, 2, 5.1f, 1.4f, 0.9f, 0.8f, 0x1E1A20);
        if (spirit) front(b, SPIRIT_MARK, 0, 4.7f, 3, 0.5f, c[7]);
        for (int s = -1; s <= 1; s += 2) {
            float twitch = fract(t * 0.23f + s * 0.21f) > 0.95f ? 15 * wave(t, 7) : 0;
            b.push().size(s, 1, 1);
            if (!b.rough) b.on(3.9f, 0.3f, 0.7f, 1, 2.4f, 3.2f, light);
            front(b, PIXEL, 3.3f, 1.9f, 3.03f, 0.8f, Feel.cheek(m, mix(light, 0xFF9DB4, 0.6f)));
            b.move(2.6f, 5.8f, -0.2f).turnZ(-8 - 46 * laid + twitch).turnX(-18 * laid);
            if (kind == 3) {
                // a fennec has very big ears
                b.on(0.3f, 0, 0, 3.6f, 2.6f, 1.2f, c[0]).on(0.6f, 2.6f, 0, 2.8f, 2, 1.2f, c[0]).on(0.9f, 4.6f, 0, 1.6f, 1.3f, 1.2f, c[1]);
                front(b, PIXEL, 0.4f, 1.6f, 0.6f, 2.2f, c[4]);
                front(b, PIXEL, 0.6f, 3.5f, 0.6f, 1.6f, c[4]);
            } else {
                b.on(0, 0, 0, 2.7f, 1.9f, 1.3f, red ? light : c[0]);
                if (!red && !b.rough) b.bright(spirit).on(0.15f, 1.9f, 0, 1.6f, 1.1f, 1.3f, c[3]).bright(false);
                front(b, PIXEL, 0, 0.95f, 0.65f, 1.4f, c[4]);
            }
            b.pop();
        }
        Feel.eyes(b, t, m, 2.3f, 3.5f, 3.03f, 0.5f, 18, c[6], c[5] == 0x14121A ? BEADS : CAT_EYE, c[5], 0xFFFFFF, 0x15121C);
        Feel.mouth(b, t, m, 0.6f, 5.4f, 0.4f, 0x3A2420);
        m.wearHat(b, t, 6.5f, -0.2f, 6.6f);
        if (m.mood != Motion.CALM || b.rough || spirit) return;
        b.push().move(0, 0.3f + 7 * hill(toss), 5.9f).turnZ(360 * toss).skin(GRAIN);
        if (red) b.cube(0.4f, 0, 0, 5.4f, 0.8f, 0.8f, 0x7CC24A).cube(2.8f, 0.7f, 0, 1.8f, 0.6f, 0.9f, 0x5FA83A);
        else b.cube(-0.9f, -0.6f, 0.2f, 1.5f, 0xE8323C).cube(0.8f, -0.9f, 0.4f, 1.5f, 0xC4202E).cube(0, 0.2f, 0, 2.4f, 0.5f, 1, 0x4E9A3A);
        b.pop();
    }
}
