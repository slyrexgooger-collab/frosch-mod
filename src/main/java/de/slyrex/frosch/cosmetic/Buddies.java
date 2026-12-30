package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Small friends that float next to the shoulder. They stand on 0, 0, 0, look to +z and are about 7 pixels wide. */
final class Buddies {
    private Buddies() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.buddy("frog", "Frog on a lily pad", Buddies::frog).style("Green", 0x4ADE80, 0xDCFFE6).style("Temperate", 0xE48B3E, 0xF8E3BC).style("Warm", 0xF3EEE2, 0xB9A98A).style("Cold", 0x5C9148, 0x2F5429)
                .style("Gold", 0xFFC93A, 0xFFF6CE).style("Poison", 0x2F7DFF, 0x0A1024).style("Void", 0x2C2148, 0xD07BFF).style("Theme", 0x4ADE80);
        Wardrobe.buddy("dragon", "Baby dragon", Buddies::dragon).style("Red", 0xE2473B, 0xFFD27A).style("Swamp", 0x55B04B, 0x9AD255).style("Sapphire", 0x3F7BE8, 0xF2F6FF).style("Ender", 0x24202B, 0xE079FF)
                .style("White", 0xF3F5FA, 0xE9C86C).style("Gold", 0xFFC83A, 0xFFF1B8).style("Cherry", 0xFFB3CF, 0x7A4B3C).style("Ice", 0xA6E3FF, 0xF1FCFF).style("Lava", 0x37292B, 0xFF7E22).style("Theme", 0x4ADE80);
        Wardrobe.buddy("slime", "Slime", Buddies::slime).style("Slime", 0x68E87A, 0x4FC95A).style("Magma cube", 0x4A1D16, 0xFF9A2E).style("Sulfur cube", 0xE9E27A, 0x8A5E3C).style("Honey", 0xFFB836, 0xEE9A1E)
                .style("Water", 0x58B4FF, 0xFF8A2A).style("Strawberry", 0xE8324E, 0x4DB84A).style("Ghost", 0xCDEBFF).style("Theme", 0x4ADE80);
        Wardrobe.buddy("bat", "Bat", Buddies::bat).style("Purple", 0x7D589C, 0xFF4B5E).style("Brown", 0x5E4733, 0x8F7050).style("Albino", 0xF2EFF2, 0xFFB3C4).style("Vampire", 0x34303F, 0xC41E34).style("Bone", 0xE9E3D2, 0x8BFF6A).style("Theme", 0x4ADE80);
        Wardrobe.buddy("bee", "Bee", Buddies::bee).style("Bee", 0xFFC93A, 0x3F2D1E).style("Pollen", 0xFFBE2E, 0xFFF3A0).style("Angry", 0xF0A82C, 0xFF3B2E).style("Honey", 0xFFA21E, 0xE8860C).style("Blue", 0x6DBBFF, 0x24365E).style("Robot", 0xC9D2DD, 0x3FE3FF).style("Theme", 0x4ADE80);
        Wardrobe.buddy("axolotl", "Axolotl", Buddies::axolotl).style("Lucy", 0xFFB3D0, 0xE0518C).style("Wild", 0x7B5B46, 0x8A3F5C).style("Gold", 0xFFCF45, 0xF0862C).style("Cyan", 0xBCE9F2, 0xE8658C)
                .style("Blue", 0x5866DB, 0xEC8A26).style("Melon", 0xFF5D6C, 0x2F9440).style("Void", 0x2D204E, 0xE6A2FF).style("Theme", 0x4ADE80);
        Pets.list();
    }

    /** Round eyes that blink; z is the surface of the head there. */
    static void beads(Brush b, float t, float x, float y, float z, float r, int seed) {
        boolean shut = fract(t * 0.24f + rnd(seed)) > 0.96f;
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.ball(s * x, y, z, r, shut ? 0.12f : r * 1.2f, r * 0.4f, 0x14121A);
            if (!shut) b.bright(true).cube(s * x + r * 0.3f, y + r * 0.45f, z + r * 0.36f, r * 0.55f, r * 0.55f, 0.08f, 0xFFFFFF).bright(false);
        }
    }

    // ---------- pictures on the sides of a box ----------

    /** One pixel, for nostrils, cheeks and the like; and a round eye with a light in it. */
    static final String[] PIXEL = {"a"}, BEADS = {"aaB", "aaa", "aaa", "aaa"};

    /** A flat picture that lies on something. Its lower edge is in front; x and z are its middle. */
    static void top(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        b.push().move(x, y + 0.03f, z).turnX(-90);
        b.pixels(rows, -rows[0].length() * s / 2, -rows.length * s / 2, 0, s, 0, colors).pop();
    }

    /** On the right side of something. Its left edge is in front; y and z are its middle. For the left side the brush is mirrored. */
    static void side(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        b.push().move(x + 0.03f, y, z).turnY(90);
        b.pixels(rows, -rows[0].length() * s / 2, -rows.length * s / 2, 0, s, 0, colors).pop();
    }

    static Brush front(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        return b.pixels(rows, x - rows[0].length() * s / 2, y - rows.length * s / 2, z + 0.03f, s, 0, colors);
    }

    /** A thin sheet, seen from both sides: a wing, a fin, a leaf. x and y are its lower left corner. */
    static Brush both(Brush b, String[] rows, float x, float y, float s, int... colors) {
        for (int i = 1; i >= -1; i -= 2) b.push().size(1, 1, i).pixels(rows, x, y, 0.04f, s, 0, colors).pop();
        return b;
    }

    static void rear(Brush b, String[] rows, float x, float y, float z, float s, int... colors) {
        front(b.push().move(x, y, z).turnY(180), rows, 0, 0, 0, s, colors);
        b.pop();
    }

    /** A horn, a thorn or a claw: it stands on 0, 0, 0 and gets thinner. */
    static Brush thorn(Brush b, float w, float h, float tip, int color) {
        b.taper(0, 0, 0, w, w, h, tip, tip, color);
        return b;
    }

    /** Skin, shadow, light, belly and lines out of any color, for the styles that take on the theme. */
    static int[] tones(int c) {
        return new int[]{c, shade(c, 0.68f), mix(c, 0xFFFFFF, 0.42f), mix(c, 0xFFFFFF, 0.8f), shade(c, 0.32f)};
    }

    // ---------- frog ----------

    /** Skin, shadow, light, belly, lines, markings, the ball of the eye, cheeks, lily pad, its veins, the flower. */
    private static final int[][] FROGS = {
            {0x4ADE80, 0x1FA55A, 0x8CF7B2, 0xDCFFE6, 0x17683A, 0x2DBB69, 0xFBFFF4, 0xFF9DB4, 0x3FA34D, 0x2C7D3B, 0xFFA9CF},
            {0xE48B3E, 0xAF5E28, 0xF6B768, 0xF8E3BC, 0x6E3512, 0xB4622A, 0xFFF6DC, 0xFF8F6B, 0x3FA34D, 0x2C7D3B, 0xFFFFFF},
            {0xE3DCCB, 0xB3A68E, 0xF8F5EC, 0xFFFFFF, 0x74664E, 0xB9A98A, 0xFFF3C4, 0xFFB79C, 0x6FA64A, 0x4E7D33, 0xFFD45E},
            {0x5C9148, 0x3C6733, 0x86BA63, 0xD3DDA4, 0x223B1D, 0x2F5429, 0xF4F3C8, 0xD98F7A, 0x3A7F6B, 0x28604F, 0xBFE6FF},
            {0xFFC93A, 0xD2921C, 0xFFE98C, 0xFFF6CE, 0x7E500A, 0xE8A822, 0xFFFFFF, 0xFF9A5E, 0x3FA34D, 0x2C7D3B, 0xFFE36B},
            {0x2F7DFF, 0x1B50C6, 0x66ABFF, 0xA9D6FF, 0x0A1740, 0x0A1024, 0xFFE24A, 0x7FB8FF, 0x2F8F57, 0x1F6B40, 0xFF7A3C},
            {0x2C2148, 0x1A132E, 0x4C3780, 0x7B5CC4, 0x0D0818, 0xD07BFF, 0xE39BFF, 0x8E3FE0, 0x3E2C63, 0x7A4AD0, 0xD07BFF}};
    private static final String[] FROG_EYE = {"aaaaa", "abbCa", "abbba", "abbba", "aaaaa"}, FROG_GLOW = {"AAAAA", "AbbAA", "AbbbA", "AbbbA", "AAAAA"},
            SPOTS = {"..aa.......", "..aa...aaa.", ".......aaa.", "a..........", "....aa....a"},
            BANDS = {"aaa.aaa.aaa", ".aaa...aaa.", "...........", "aaa..a..aaa", ".aa.aaa.aa."},
            DOTS = {"aa...a...aa", "aa..aaa..aa", "....aaa....", ".aa.....aa.", "aaa..a..aaa"},
            VEINS = {".....bb.....", "..b..bb..b..", "...b.bb.b...", ".b..bbbb..b.", "..bbbbbbbb..", "bbbbbbbbbbbb", "..bbbbbccc..", ".b..bbbbccc.", "...b.bb.bccc", "..b..bb..bcc", ".....bb....."};

    /** The color set of a frog in the color of the theme. */
    static int[] themeFrog(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[1], k[2], k[3], k[4], shade(c, 0.8f), 0xFBFFF4, 0xFF9DB4, 0x3FA34D, 0x2C7D3B, mix(c, 0xFFFFFF, 0.5f)};
    }

    static void frog(Brush b, float t, Motion m) {
        int[] c = m.style < FROGS.length ? FROGS[m.style] : themeFrog(m.color);
        boolean voids = m.style == 6, calm = m.mood == Motion.CALM;
        float sleep = Feel.of(m, Motion.ASLEEP), loop = calm ? fract(t / 7) : 0.6f;
        float fly = part(loop, 0.68f, 0.84f), q = 0.14f * sin(fly * 360), sway = wave(t, 0.16f);
        // the pad swims
        b.push().move(0, 0.12f * sway, 0).turnZ(1.6f * sway + 6 * m.swayX).turnX(1.4f * wave(t, 0.13f));
        pad(b, c, voids);
        // how far the mouth is open, and the fly it waits for
        float tongue = calm ? hill(part(loop, 0.38f, 0.43f)) : 0, open = Math.max(tongue, 0.5f * Feel.jump(m));
        float fx = 6 * sin(loop * 900), fy = 9.6f + 1.1f * sin(loop * 2300), fz = 6.6f + 1.4f * cos(loop * 1300);
        boolean caught = loop > 0.405f && loop < 0.8f;
        b.push().move(0, 0.5f, 0);
        Feel.move(b, t, m, 5);
        b.move(0, 4.4f * hill(fly), 0).turnY(360 * smooth(fly)).size(0.68f / (1 + q), 0.68f * (1 + q), 0.68f / (1 + q));
        float gulp = calm ? hill(part(loop, 0.46f, 0.52f)) : 0, look = calm && loop < 0.4f ? 0.5f * (float) Math.toDegrees(Math.atan2(fx, fz)) : 8 * wave(t, 0.09f);
        frogBody(b, t, m, c, open, gulp, look, sleep, voids);
        b.pop();
        if (calm && !b.rough) {
            // the tongue goes to the place where the fly is
            b.push().move(0, 0.5f, 0).size(0.68f);
            if (tongue > 0.02f) {
                float x = fx * tongue, y = lerp(4.6f, fy, tongue), z = lerp(3, fz, tongue);
                b.skin(SMOOTH).bar(0, 4.6f, 3, x, y, z, 0.9f, 0xF0608A);
                b.cube(x, y, z, 1.5f, 0xF77FA4);
            }
            if (!caught || tongue > 0.02f) {
                float k = caught ? tongue : 1, in = caught ? 1 : loop > 0.8f ? part(loop, 0.8f, 0.94f) : 1;
                b.move(fx * k + (1 - in) * 9, lerp(4.6f, fy, k) + (1 - in) * 6, lerp(3, fz, k));
                insect(b, t, in, voids ? 0xB05CFF : 0x2A2A33);
            }
            b.pop();
        }
        // drops splash when it lands
        float d = part(loop, 0.83f, 0.92f);
        if (d > 0 && d < 1) {
            b.bright(true).skin(SMOOTH);
            for (int i = 0; i < 6; i++) b.cube(sin(i * 60) * (3 + d * 3.4f), 0.5f + hill(d) * 2.4f, cos(i * 60) * (3 + d * 3.4f), 0.6f * (1 - d), voids ? 0xC98BFF : 0xA8E4FF);
            b.bright(false);
        }
        b.skin(GRAIN).pop();
        Feel.show(b, t, m, 6.6f - sleep);
    }

    /** A lily pad out of three plates, with a notch and a flower. */
    private static void pad(Brush b, int[] c, boolean glows) {
        b.skin(GRAIN);
        b.on(0, 0, 0, 10.4f, 0.5f, 5.4f, c[8]).on(0, 0.02f, 0, 8.6f, 0.46f, 8.6f, c[8]).on(0, 0.04f, 0, 5.4f, 0.42f, 10.4f, c[8]);
        if (b.rough) return;
        b.bright(glows);
        top(b, VEINS, 0, 0.5f, 0, 0.84f, 0, c[9], shade(c[8], 0.55f));
        b.bright(false).push().move(-3.6f, 0.5f, -2.5f).turnY(20).skin(FUR);
        b.on(0, 0, 0, 2, 0.5f, 2, shade(c[10], 0.86f));
        b.turnY(45).on(0, 0.1f, 0, 1.7f, 0.8f, 1.7f, c[10]).on(0, 0.4f, 0, 0.8f, 0.8f, 0.8f, 0xFFD84A);
        b.skin(GRAIN).pop();
    }

    /** A fly with wings that are too fast to see. */
    private static void insect(Brush b, float t, float size, int color) {
        b.push().size(size).skin(SMOOTH);
        b.cube(0, 0, 0, 0.9f, 0.8f, 1.1f, color);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 0.3f, 0.4f, 0).turnZ(s * (30 + 28 * wave(t, 17)));
            b.box(s > 0 ? 0 : -1.4f, 0, -0.4f, 1.4f, 0.08f, 0.8f, 0xB0E8F4FF).pop();
        }
        b.pop();
    }

    static void frogBody(Brush b, float t, Motion m, int[] c, float open, float gulp, float look, float sleep, boolean glows) {
        float breath = 0.12f * wave(t, sleep > 0 ? 0.2f : 0.7f), low = 0.9f * sleep;
        String[] marks = m.style == 5 ? DOTS : m.style == 3 ? BANDS : SPOTS;
        b.skin(m.style == 4 ? METAL : GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            b.on(3.9f, 0, -1.4f, 2.4f, 2.9f - low, 4.2f, c[1]);
            b.on(4.2f, 0, 1.4f, 2.5f, 0.7f, 2.8f, c[0]);
            b.on(2.7f, 0, 3.2f, 1.4f, 2, 1.4f, c[0]);
            b.on(2.7f, 0, 3.7f, 2.2f, 0.5f, 1.8f, c[2]);
            if (!b.rough) {
                // toes
                b.on(3.4f, 0, 3.1f, 0.7f, 0.5f, 0.8f, c[2]).on(5, 0, 3.1f, 0.7f, 0.5f, 0.8f, c[2]);
                b.bright(glows).cube(5.12f, 1.7f - low, -2.1f, 0.06f, 0.9f, 1.4f, c[5]).cube(5.12f, 1.2f - low / 2, -0.2f, 0.06f, 0.7f, 0.8f, c[5]).bright(false);
            }
            b.pop();
        }
        b.push().move(0, -low, 0).size(1 + breath * 0.2f + gulp * 0.08f, 1, 1);
        b.on(0, 0.4f + low, -0.4f, 6.8f, 3.4f + breath, 6.4f, c[0]);
        b.on(0, 0.6f + low, 2.7f, 5, 2.4f, 0.5f, c[3]);
        if (!b.rough) {
            b.bright(glows);
            rear(b, marks, 0, 2 + low, -3.6f, 0.58f, c[5]);
            b.bright(false);
        }
        b.pop();
        // the throat swells when it croaks
        float croak = m.mood == Motion.HAPPY ? 0.5f + 0.5f * wave(m.moodFor, 2.5f) : m.mood == Motion.CALM ? hill(fract(t / 7 * 4) * 2.4f - 1.2f) : 0;
        b.push().move(0, 3 + breath - low, 0.2f).turnY(look);
        if (croak > 0.05f) b.on(0, -1.7f * croak, 2.2f, 4.6f, 1.7f * croak + 0.1f, 3 + croak, mix(c[3], c[2], 0.35f));
        // the jaw stays, the top opens
        b.on(0, 0, 0.4f, 7.6f, 1.2f, 6.4f, c[3]);
        b.push().move(0, 1.2f, -2.6f).turnX(-34 * open);
        if (open > 0.02f) b.on(0, -0.2f, 3, 7, 0.2f, 6, 0xC2315B);
        b.on(0, 0, 3, 7.8f, 1.9f, 6.6f, c[0]);
        b.on(0, 1.9f, 2.6f, 6.6f, 0.5f, 5, c[2]);
        b.on(0, -0.12f, 3.05f, 7.9f, 0.3f, 6.7f, c[4]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            b.cube(0.7f, 1.3f, 6.35f, 0.35f, 0.3f, 0.1f, c[1]);
            // the corners of the smile
            b.cube(3.75f, 0.35f, 6.3f, 0.34f, 0.5f, 0.2f, c[4]);
            b.cube(3.1f, 0.8f, 6.33f, 1.1f, 0.5f, 0.1f, Feel.cheek(m, c[7]));
            b.on(2.4f, 1.7f, 3.9f, 2.5f, 2.2f - 0.7f * sleep, 2.5f, c[0]);
            b.on(2.4f, 3.7f - 0.7f * sleep, 3.9f, 2, 0.45f, 2, c[2]);
            b.pop();
            b.push().move(s * 2.4f, 2.9f - 0.45f * sleep, 5.15f);
            Feel.eye(b, t, m, s, 0.37f, 9, c[4], glows ? FROG_GLOW : FROG_EYE, c[6], c.length > 11 ? c[11] : 0x0D2017, 0xFFFFFF);
            b.pop();
        }
        if (!b.rough) {
            b.bright(glows);
            top(b, marks, 0, 2.4f, 1.5f, 0.52f, c[5]);
            b.bright(false);
        }
        m.wearHat(b, t, 4, -0.8f, 4.6f);
        b.pop().pop();
    }

    // ---------- bee ----------

    /** Fur, stripes, face, legs, iris, lines, cheeks, wings. */
    private static final int[][] BEES = {
            {0xFFC93A, 0x3F2D1E, 0xFFD65C, 0x2A1C12, 0x14121A, 0x3A2614, 0xFF9A6A, 0xD2F0FF}, {0xFFBE2E, 0x4E3520, 0xFFCF52, 0x2E1E12, 0x14121A, 0x3A2614, 0xFF8F7A, 0xE4F6FF},
            {0xF0A82C, 0x2E1512, 0xF7BC44, 0x22100C, 0xFF3B2E, 0x2E1512, 0xE8542E, 0xFFD9D2}, {0xFFA21E, 0xB85E12, 0xFFBC4A, 0x7A3E0C, 0x14121A, 0x5E2E08, 0xFF7A3C, 0xFFF0C4},
            {0x6DBBFF, 0x24365E, 0x9CD4FF, 0x16203C, 0x14121A, 0x16203C, 0xFF9DC0, 0xE4F4FF}, {0xC9D2DD, 0x4C5768, 0xDCE3EB, 0x39424F, 0x3FE3FF, 0x2A3340, 0x7FE9FF, 0x9FEFFF}};
    private static final String[] BEE_WING = {".aaaaaa", "aaaaaaa", "aabbaaa", ".aaaa.."}, LED = {"AAA", "ABA", "AAA"}, POLLEN = {"a..a..", "...a..", ".a...a", "....a.", "a.a...", "...a.a"},
            DRIPS = {"aaaaaaaaaa", "aa.aaa.aaa", ".a..a...a."};

    private static int[] themeBee(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[4], k[2], shade(c, 0.24f), 0x14121A, k[4], 0xFF9DB4, 0xE4F6FF};
    }

    /** A bee that makes nectar. It sleeps in a flower. */
    static void bee(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < BEES.length ? BEES[kind] : themeBee(m.color);
        boolean robot = kind == 5, calm = m.mood == Motion.CALM;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, scared = Feel.of(m, Motion.SCARED);
        b.push().size(0.62f);
        if (sleep > 0) blossom(b, sleep);
        b.push().move(awake * 1.6f * wave(t, 0.25f), lerp(1.8f + 0.7f * wave(t, 0.5f), 1, sleep), 0);
        Feel.move(b, t, m, 3);
        b.turnZ(-7 * awake * wave(t + 1, 0.25f)).turnX(4 * awake * wave(t, 0.7f)).skin(robot ? METAL : FUR);
        b.on(0, 1, -0.2f, 7, 6.6f, 10, c[0]).on(0, 0.85f, -3.4f, 7.3f, 6.9f, 1.9f, c[1]).on(0, 0.85f, 0.2f, 7.3f, 6.9f, 1.9f, c[1]);
        b.on(0, 1.6f, -5.6f, 5.4f, 5.2f, 1.2f, c[1]).on(0, 1.1f, 4.4f, 6.7f, 6.3f, 1, c[2]);
        if (robot) {
            // somebody has to wind it up
            b.push().move(0, 4.2f, -6.2f).turnZ(t * 130 * awake).cube(0, 0, -0.6f, 0.8f, 0.8f, 1.4f, c[3]).cube(0, 0, -1.7f, 3.8f, 1.3f, 0.7f, 0xE9B84A).pop();
        } else b.cube(0, 3.8f, -6.7f, 0.8f, 0.8f, 1.4f, c[3]);
        if (kind == 1 || kind == 3) for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            side(b, kind == 1 ? POLLEN : DRIPS, 3.65f, kind == 1 ? 4.4f : 6.1f, -0.4f, 1, kind == 1 ? 0xFFF3A0 : 0xE8860C);
            b.pop();
        }
        if (kind == 1) top(b, POLLEN, 0, 7.75f, -0.4f, 1, 0xFFF3A0);
        if (kind == 3) b.skin(SMOOTH).on(0, 7.4f, -0.4f, 7.5f, 0.6f, 10.2f, 0xE8860C).skin(FUR);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1).push().move(1.6f, 7.4f, 4).turnX(38 - 10 * wave(t - 0.1f, 1.1f) + 50 * scared).turnZ(-12);
            b.on(0, 0, 0, 0.7f, 2.4f, 0.7f, c[3]).bright(robot).cube(0, 2.8f, 0, 1.2f, !robot ? c[3] : fract(t * 0.8f) < 0.5f ? 0xFF3B2E : 0x7A1F1A).bright(false).pop();
            b.push().move(1.4f, 7.7f, 0.4f).turnZ(12 + awake * (6 + 34 * wave(t, 11))).turnY(8 + 40 * sleep).turnX(-90).bright(true);
            both(b, BEE_WING, 0, -2, 1.1f, alpha(c[7], 0.7f), alpha(c[1], 0.45f)).bright(false).pop();
            for (int i = 0; i < 3; i++) b.on(2, 0, i * 2.2f - 2.6f, 0.7f, 1.3f, 0.7f, c[3]);
            if (kind == 1) b.cube(2.3f, 0.8f, -2.6f, 1.6f, 0xFFF08A);
            front(b, PIXEL, 2.7f, 3, 4.93f, 0.9f, Feel.cheek(m, c[6]));
            if (kind == 2 && calm) b.push().move(1.9f, 6.5f, 5).turnZ(22).cube(0, 0, 0, 2.6f, 0.7f, 0.3f, c[5]).pop();
            b.pop();
        }
        Feel.eyes(b, t, m, 1.9f, 4.7f, 4.93f, 0.58f, 4, c[5], robot ? LED : kind == 2 ? GLOW_EYE : BEADS, c[4], 0xFFFFFF);
        Feel.mouth(b, t, m, 2.5f, 4.9f, 0.5f, c[5]);
        m.wearHat(b, t, 7.9f, 1.9f, 6);
        // a drop of nectar grows and falls
        float p = fract(t / 4), s = 1.2f * part(p, 0, 0.5f);
        if (calm && !robot && p < 0.8f && !b.rough) b.bright(true).skin(SMOOTH).cube(0, 0.6f - 2.4f * in(part(p, 0.55f, 0.8f)), -1.2f, s, s * 1.3f, s, alpha(0xFFB52E, 0.92f)).bright(false);
        b.pop().pop().skin(GRAIN);
        Feel.show(b, t, m, 6.4f - 0.6f * sleep);
    }

    /** The flower for the night. open: 0 to 1. */
    private static void blossom(Brush b, float open) {
        b.push().size(open).skin(FUR).on(0, 0, 0, 5.6f, 1, 5.6f, 0xFFD84C);
        for (int i = 0; i < 8; i++) b.push().turnY(i * 45).turnX(-12).on(0, 0, 4.8f, 3.3f, 0.6f, 4.4f, i % 2 == 0 ? 0xFF9CC4 : 0xFFBEDA).pop();
        b.pop();
    }

    // ---------- slime ----------

    /** Shell, core, face, light in the eyes. */
    private static final int[][] SLIMES = {
            {0x8068E87A, 0x4FC95A, 0x0C2612, 0xD8FFDC}, {0, 0, 0xFFB03A, 0xFFF3B0}, {0xA0FFEA4A, 0, 0x4A3E0C, 0xFFFFE8}, {0x7CFFB22A, 0xF2A024, 0x4A2404, 0xFFF0C0},
            {0x6E58B4FF, 0, 0x123C74, 0xFFFFFF}, {0x78FF6A8C, 0xE8324E, 0x4C0818, 0xFFE0E6}, {0x58CDEBFF, 0x7094C8F0, 0x17365C, 0xC8FAFF}};
    private static final String[] JELLY_EYE = {"aaB", "aaa", "aaa"}, GLOW_EYE = {"AAB", "AAA", "AAA"},
            HONEY = {"aaaaaaaa", "aaaaa.aa", "a.aaa.aa", "a.a.a.a.", "..a...a."}, SHORT_HONEY = {"aaaaaaaa", "aa.aa.aa", "a......a"}, SEEDS = {"..a....a", "........", "a.......", "....a..a", ".a......", "......a."}, FEW_SEEDS = {"..a..a..", "........", "........", "a......a", "........", ".a....a."},
            CRACKS = {"..a.....", "..aa...a", "......aa", "a.......", "aa...a..", ".....aa."},
            GRASS = {"aaaaaaaa", "a.aa.aaa", "..a...a.", "........", "....b...", ".b....b.", "...b....", "b.....b."},
            ORE = {"........", "..ab....", ".abb..a.", "..a..abb", "......a.", ".ab.....", "abb..ab.", ".a...a.."},
            TNT = {"aaa.a.a.aaa", ".a..aaa..a.", ".a..aaa..a.", ".a..a.a..a."}, HEM = {"aaaaaaaa", "a.aaa.aa", "a..a..a."};

    /** A cube inside of a bigger one, 8 pixels wide like the one in the game. */
    static void slime(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < SLIMES.length ? SLIMES[kind] : new int[]{alpha(m.color, 0.5f), shade(m.color, 0.78f), shade(m.color, 0.24f), mix(m.color, 0xFFFFFF, 0.85f)};
        boolean calm = m.mood == Motion.CALM, magma = kind == 1, ghost = kind == 6;
        float sleep = Feel.of(m, Motion.ASLEEP), p = fract(t * (ghost ? 0.4f : 0.85f)), air = part(p, 0.3f, 1), up = 0, q = -0.34f * sleep, lag = 0;
        if (ghost) up = 1.2f * (1 - sleep) * (1 + 0.6f * wave(t, 0.4f));
        else if (calm) {
            up = 4.4f * hill(air);
            q = p < 0.3f ? -0.26f * hill(p / 0.3f) : 0.14f * hill(part(p, 0.3f, 0.75f));
            // what is inside comes a little later
            lag = air > 0 ? 0.55f * (2 * air - 1) : 0;
        } else if (m.mood == Motion.HAPPY) lag = -0.5f * Feel.jump(m);
        b.push();
        Feel.move(b, t, m, 4);
        b.move(0, up, 0).size(0.7f).size(1 - q * 0.6f, 1 + q, 1 - q * 0.6f);
        float height = 8;
        if (magma) height = magma(b, t, m, calm ? hill(air) : Feel.jump(m), c);
        else jelly(b, t, m, kind, c, lag);
        m.wearHat(b, t, height + 0.4f, 0, 5.4f);
        b.pop();
        // drops when it lands
        if (calm && p < 0.24f && !ghost && !b.rough) for (int i = 0; i < 6; i++) {
            float r = 2.8f + p * 12;
            b.bright(magma).cube(sin(i * 60) * r, hill(p * 4) * 1.6f, cos(i * 60) * r, 0.7f * (1 - p * 4), magma ? 0xFF8A2A : c[0] | 0xFF000000);
        }
        b.bright(false);
        Feel.show(b, t, m, 6 - 2 * sleep);
    }

    private static void jelly(Brush b, float t, Motion m, int kind, int[] c, float lag) {
        boolean sulfur = kind == 2, water = kind == 4, ghost = kind == 6;
        // the face is on the core, or on the shell if there is something else inside
        float face = sulfur || water ? 4.05f : 3, drop = sulfur || water ? 0 : lag;
        b.skin(SMOOTH).push().move(0, drop, 0);
        if (sulfur) block(b, t, lag);
        else if (water) aquarium(b, t);
        else b.bright(ghost).on(0, 1, 0, 6, 6, 6, c[1]).bright(false);
        if (kind == 5) for (int i = 0; i < 4; i++) front(b.turnY(90), i == 3 ? FEW_SEEDS : SEEDS, 0, 4, 3, 0.72f, 0xFFE27A);
        Feel.eyes(b, t, m, 1.75f, 4.9f, face, 0.62f, 3, c[2], ghost ? GLOW_EYE : JELLY_EYE, c[2], c[3]);
        Feel.mouth(b, t, m, 2.8f, face, 0.5f, c[2]);
        b.pop().bright(ghost);
        b.on(0, ghost ? 1 : 0, 0, 8, ghost ? 7 : 8, 8, c[0]);
        if (ghost) for (int i = 0; i < 4; i++) front(b.push().turnY(i * 90).move(0, 1, 0).size(1, 1 + 0.25f * wave(t + i * 0.3f, 0.7f), 1), HEM, 0, -1.5f, 3.97f, 1, c[0]).pop();
        b.bright(false);
        if (kind == 3) for (int i = 0; i < 4; i++) front(b.turnY(90), i == 3 ? SHORT_HONEY : HONEY, 0, i == 3 ? 6.5f : 5.5f, 4, 1, 0xD0F29A14);
        if (kind == 5) leaves(b, t);
        if (kind != 3) b.bright(true).cube(-2.6f, 6.4f, 4.06f, 1.2f, 1.2f, 0.05f, 0xC0FFFFFF).cube(-3.2f, 5.1f, 4.06f, 0.5f, 0.7f, 0.05f, 0x90FFFFFF).bright(false);
        b.skin(GRAIN);
    }

    /** The leaves of a strawberry. */
    private static void leaves(Brush b, float t) {
        b.skin(FUR);
        for (int i = 0; i < 4; i++) b.push().move(0, 8, 0).turnY(i * 90 + 45).turnX(-9 + 3 * wave(t + i * 0.2f, 0.6f)).on(0, 0.03f, 1.9f, 1.8f, 0.4f, 3.6f, i % 2 == 0 ? 0x4DB84A : 0x3C9E3E).pop();
        b.on(0, 8, 0, 0.8f, 1.5f, 0.8f, 0x6FCB55).skin(SMOOTH);
    }

    /** What the sulfur cube has swallowed: every few seconds another block. */
    private static void block(Brush b, float t, float lag) {
        float p = fract(t / 6), s = Math.min(back(p * 8), 1 - in(part(p, 0.95f, 1)));
        int n = (int) (t / 6) % 3;
        b.push().move(0, 4 + 0.5f * lag, 0).size(0.74f * s).turnY(12 * wave(t, 0.2f)).skin(GRAIN);
        b.cube(0, 0, 0, 7, n == 0 ? 0x8A5E3C : n == 1 ? 0xDB3B2E : 0x7E7E82);
        if (n == 0) b.cube(0, 3.2f, 0, 7.1f, 0.8f, 7.1f, 0x6DB24A);
        if (n == 1) b.cube(0, 0, 0, 7.1f, 2.8f, 7.1f, 0xF1EDE4);
        for (int i = 0; i < 4; i++) {
            b.turnY(90);
            if (n == 0) front(b, GRASS, 0, 0, 3.52f, 0.875f, 0x6DB24A, 0x6E4629);
            else if (n == 1) front(b, TNT, 0, 0, 3.57f, 0.56f, 0x2A2326);
            else front(b, ORE, 0, 0, 3.52f, 0.875f, 0x57E8E0, 0xB9FFF8);
        }
        b.skin(SMOOTH).pop();
    }

    /** A little fish swims its rounds in the water slime. */
    private static void aquarium(Brush b, float t) {
        float a = t * 70, y = 3.6f + 0.8f * wave(t, 0.23f);
        b.push().move(2.1f * sin(a), y, 2.1f * cos(a)).turnY(a + 90);
        b.cube(0, 0, 0, 0.9f, 1.8f, 2.6f, 0xFF8A2A).cube(0, 0, 0.35f, 1, 1.9f, 0.6f, 0xFFFFFF).cube(0, 1.15f, -0.2f, 0.3f, 0.6f, 1.2f, 0xFFC04A);
        b.cube(0, 0.25f, 0.95f, 1.02f, 0.4f, 0.4f, 0x1A1420);
        b.move(0, 0, -1.2f).turnY(28 * wave(t, 2.2f)).cube(0, 0, -0.6f, 0.3f, 1.6f, 1.1f, 0xFFC04A).pop();
        b.bright(true);
        for (int i = 0; i < 4; i++) {
            float p = fract(t * 0.45f + i * 0.25f), old = b.fade(hill(p) * 3);
            b.push().move((rnd(i) - 0.5f) * 5, 1 + 6 * p, (rnd(i + 5) - 0.5f) * 5).pic(BUBBLE, 0.8f, 0.8f, 0xFFFFFF).pop();
            b.unfade(old);
        }
        b.bright(false);
    }

    /** Eight plates around a glowing core; they come apart when it jumps, like in the game. Returns how high it is. */
    private static float magma(Brush b, float t, Motion m, float apart, int[] c) {
        float gap = 0.38f * apart, height = 8 + 7 * gap;
        b.skin(SMOOTH).bright(true).on(0, 0.4f, 0, 7.2f, height - 0.8f, 7.2f, mix(0xFF7A1E, 0xFFC24A, 0.5f + 0.5f * wave(t, 0.5f))).bright(false).skin(GRAIN);
        for (int i = 0; i < 8; i++) b.on(0, i * (1 + gap), 0, 8, 1, 8, i % 2 == 0 ? 0x4A1D16 : 0x381510);
        b.push().move(0, height / 2, 0).size(1, 1 + 0.5f * gap, 1);
        if (!b.rough) {
            b.bright(true);
            for (int i = 0; i < 4; i++) if (i != 3) front(b.push().turnY(i * 90 + 90), CRACKS, 0, -0.4f, 4.02f, 0.94f, 0xE0561A).pop();
            top(b, CRACKS, 0, height / 2 / (1 + 0.5f * gap), 0, 0.94f, 0xE0561A);
        }
        b.bright(true);
        Feel.eyes(b, t, m, 1.9f, 0.9f, 4.04f, 0.7f, 3, c[2], GLOW_EYE, c[2], c[3]);
        Feel.mouth(b, t, m, -1.6f, 4.04f, 0.55f, c[2]);
        for (int i = 0; i < 4 && !b.rough; i++) {
            float p = fract(t * 0.6f + i * 0.25f);
            b.cube((rnd(i) - 0.5f) * 9, -3 + 9 * p, (rnd(i + 4) - 0.5f) * 9, 0.7f * (1 - p), ramp(Props.FIRE, 0.2f + p * 0.6f));
        }
        b.bright(false).pop();
        return height;
    }

    // ---------- bat ----------

    /** Fur, lighter fur, inside of the ears, wings, bones of the wings, iris, lines. */
    private static final int[][] BATS = {
            {0x5E4F76, 0x85729E, 0xE58FB8, 0x7D589C, 0x3A3048, 0xFF4B5E, 0xEDE2F8}, {0x5E4733, 0x8F7050, 0xD19A80, 0x4A382C, 0x2C2019, 0x14121A, 0x20150E},
            {0xF2EFF2, 0xFFFFFF, 0xFFB3C4, 0xF4CFD6, 0xD9A5B0, 0xE8324E, 0x7A4A58}, {0x34303F, 0x4E475C, 0xB8324A, 0xA81E30, 0x1B1720, 0xFF3B4E, 0xEDE2F8},
            {0x34313E, 0xE9E3D2, 0x6A6476, 0x01000000, 0xE9E3D2, 0x8BFF6A, 0x1A1820}};
    private static final String[] BAT_IN = {"bbbbbb", "aaaaab", "aaaaab", "aaaaab", "aa.aab", "a...ab"}, BAT_OUT = {"bbbbbb.", "aabaabb", "aabaaab", "aabaaab", ".ab.aab", "..b..ab", "......b"},
            RIBS = {"aaaaa", "..a..", "aaaaa", "..a..", ".aaa."}, FANGS = {"a.a"};

    private static int[] themeBat(int c) {
        return new int[]{shade(c, 0.62f), c, mix(c, 0xFFFFFF, 0.6f), shade(c, 0.85f), shade(c, 0.36f), 0xFF4B5E, mix(c, 0xFFFFFF, 0.86f)};
    }

    /** A bat with wings in two parts. It sleeps head down on a branch. */
    static void bat(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < BATS.length ? BATS[kind] : themeBat(m.color);
        boolean vampire = kind == 3, bone = kind == 4;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, scared = Feel.of(m, Motion.SCARED), s = awake * wave(t, 2.6f);
        b.push().size(0.62f);
        if (sleep > 0) b.push().move(0, 14.6f, 0).size(sleep).skin(WOOD).on(0, 0, 0, 11, 1.5f, 1.7f, 0x7A5632).on(3.6f, 1.4f, 0, 1.1f, 1.6f, 1.1f, 0x6A4828).skin(FUR).on(3.6f, 2.8f, 0, 2.8f, 1.4f, 2.4f, 0x5CA83C).pop();
        b.push().move(0, awake * (1.8f - s), 0);
        Feel.move(b, t, m, 3);
        b.move(0, 7.4f, 0).turnZ(180 * sleep).move(0, -7.4f, 0).skin(FUR);
        b.on(0, 1, 0, 4.6f, 5.2f, 3.8f, c[0]).on(0, 1.8f, 0.4f, 3.4f, 4, 3.6f, bone ? c[0] : c[1]);
        if (bone) front(b, RIBS, 0, 3.8f, 2.2f, 0.66f, c[1]);
        for (int k = -1; k <= 1; k += 2) {
            b.push().size(k, 1, 1).on(1.1f, 0, 0.3f, 1, 1.3f, 1.4f, c[4]);
            // the collar of a cape
            if (vampire) b.push().move(2.2f, 4.8f, -0.8f).turnZ(-18).on(0, 0, 0, 0.8f, 3.4f, 4, 0xC41E34).pop();
            // the wings; asleep they lie around it
            b.push().move(2.1f, 5.6f, lerp(-0.6f, 0.6f, sleep)).turnY(-58 * sleep - 20 * scared).turnZ(awake * (14 + 36 * s) - 40 * scared).size(0.86f - 0.24f * sleep);
            membrane(b, BAT_IN, 5, c).move(6, 0, 0).turnY(-96 * sleep).turnZ(awake * (8 + 30 * wave(t - 0.07f, 2.6f)) - 24 * scared);
            membrane(b, BAT_OUT, 6, c).pop().pop();
        }
        if (vampire) b.cube(0, 5, 2.4f, 1.1f, 1.1f, 0.5f, 0xFFD24A);
        batHead(b, t, m, c);
        b.pop().pop().skin(GRAIN);
        Feel.show(b, t, m, lerp(8, 4.6f, sleep));
    }

    /** One part of a wing. Far away it is only a square. down: how far it hangs down from its bone. */
    private static Brush membrane(Brush b, String[] rows, int down, int[] c) {
        return b.rough && c[3] != 0x01000000 ? both(b, PIXEL, 0, -down, down + 1, c[3]) : both(b, rows, 0, -down, 1, c[3], c[4]);
    }

    private static void batHead(Brush b, float t, Motion m, int[] c) {
        int kind = m.style;
        boolean bone = kind == 4;
        float awake = 1 - Feel.of(m, Motion.ASLEEP), laid = Math.max(Feel.of(m, Motion.SCARED), Feel.of(m, Motion.ANGRY));
        b.push().move(0, 5.6f, 0.4f).turnY(12 * awake * wave(t, 0.17f)).turnZ(5 * awake * wave(t, 0.23f)).skin(FUR);
        b.on(0, 0, 0, 6, 5.2f, 4.8f, bone ? c[1] : c[0]);
        if (!bone) b.on(0, 0.3f, 0.3f, 4.4f, 2.3f, 4.8f, c[1]);
        for (int k = -1; k <= 1; k += 2) {
            float twitch = fract(t * 0.25f + k * 0.22f) > 0.95f ? 14 * wave(t, 8) : 0;
            b.push().size(k, 1, 1);
            // a skull has dark holes
            if (bone) front(b, PIXEL, 1.6f, 3.2f, 2.4f, 2.1f, c[6]);
            else front(b, PIXEL, 2.5f, 1.8f, 2.4f, 0.8f, Feel.cheek(m, c[2]));
            b.move(1.9f, 4.8f, 0).turnZ(-14 - 36 * laid + twitch).on(0, 0, 0, 2.8f, 2.8f, 1.1f, c[0]).on(0.3f, 2.8f, 0, 1.7f, 1.5f, 1.1f, c[0]);
            front(b, PIXEL, 0, 1.5f, 0.55f, 1.7f, c[2]);
            front(b, PIXEL, 0.3f, 2.8f, 0.55f, 0.9f, c[2]).pop();
        }
        front(b, PIXEL, 0, 2.1f, bone ? 2.4f : 2.7f, 0.8f, bone ? c[6] : c[4]);
        if (m.mood != Motion.HAPPY) front(b, FANGS, 0, 0.5f, bone ? 2.45f : 2.75f, kind == 3 ? 0.7f : 0.5f, 0xFFFFFF);
        Feel.mouth(b, t, m, 1.1f, bone ? 2.42f : 2.72f, 0.42f, bone ? c[6] : c[4]);
        Feel.eyes(b, t, m, 1.6f, 3.4f, 2.45f, 0.5f, 22, bone ? 0xE9E3D2 : c[6], c[5] == 0x14121A ? BEADS : GLOW_EYE, c[5], 0xFFFFFF);
        m.wearHat(b, t, 5.7f, -0.1f, 5.4f);
        b.skin(FUR).pop();
    }

    // ---------- dragon ----------

    /** Skin, shadow, belly, wings, horns, iris, pupil, lines. */
    private static final int[][] DRAGONS = {
            {0xE2473B, 0xB02F2E, 0xFFD27A, 0xD9473C, 0xFFD27A, 0x14121A, 0xFFFFFF, 0x5A1416}, {0x55B04B, 0x37803B, 0xF2E6A6, 0x9AD255, 0x7A5634, 0xFFD23C, 0x14121A, 0x1D4A22},
            {0x3F7BE8, 0x2A55B0, 0xD5E9FF, 0x79B0FF, 0xF2F6FF, 0xFFE07A, 0x14121A, 0x15295E}, {0x24202B, 0x15121A, 0x37313F, 0x322B3E, 0x8E889C, 0xE079FF, 0xFFE3FF, 0xE079FF},
            {0xF3F5FA, 0xC6D0E2, 0xFFF3D6, 0xD5E3F7, 0xE9C86C, 0x4AA8F5, 0x14121A, 0x5D6B88}, {0xFFC83A, 0xD08F1B, 0xFFF1B8, 0xFFAF24, 0xFFF6D6, 0xD8342B, 0x14121A, 0x7A4A08},
            {0xFFB3CF, 0xE98BB1, 0xFFF1F6, 0xFFD3E4, 0x7A4B3C, 0x9A3D66, 0xFFFFFF, 0x9A3D66}, {0xA6E3FF, 0x6DBBEA, 0xF1FCFF, 0xC5F0FF, 0xE9FBFF, 0x2468B8, 0xFFFFFF, 0x2468B8},
            {0x37292B, 0x231A1C, 0xFF7E22, 0xD9441A, 0xFFB23C, 0xFFDC5A, 0xFFF9D0, 0xFFB23C}};
    private static final int[] ENDER = {0xFFE6FF, 0xEB7BFF, 0xAE3BE8, 0x641FA6, 0x2C0E50};
    private static final String[] WING = {"....aa......", "...aaaaa....", "..aaaaaaaa..", ".aaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaaa", "aaaaaaaaaaa.", "aaaa.aaaaa..", "aaa..aaa.a..", "aa...aa..a..", ".a....a....."},
            FAR_WING = {".aa.", "aaaa", "aaaa", "a.a."}, SLIT = {"aab", "aba", "aba", "aba"}, GLOW_SLIT = {"AAB", "AAA", "AAA", "AAA"}, PLATES = {"aaaaa", ".....", "aaaaa", ".....", "aaaaa"}, FRILL = {"bbaa", "bb..", "bbaa", "b...", "ba.."};

    private static int[] themeDragon(int c) {
        int[] k = tones(c);
        return new int[]{k[0], k[1], k[3], k[2], k[3], 0x14121A, 0xFFFFFF, k[4]};
    }

    static void dragon(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < DRAGONS.length ? DRAGONS[kind] : themeDragon(m.color);
        boolean ender = kind == 3, lava = kind == 8;
        Pic scales = kind == 5 ? METAL : kind == 7 ? GEM : SCALES;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, scared = Feel.of(m, Motion.SCARED), angry = Feel.of(m, Motion.ANGRY);
        float fire = m.mood == Motion.CALM ? hill(part(fract(t / 5.5f), 0.72f, 0.95f)) : angry * hill(fract(m.moodFor / 1.6f)), s = awake * wave(t, 1.5f);
        b.push();
        Feel.move(b, t, m, 3);
        b.move(0, 0.5f * awake - 0.5f * s, 0).size(0.55f).skin(scales);
        b.push().move(0, 5.7f - 2.6f * sleep, -1).turnX(-8 * awake);
        b.cube(0, 0, 0, 6, 6, 9, c[0]);
        b.bright(lava).cube(0, -0.9f, 1.8f, 4.4f, 4.6f, 6.2f, c[2]).bright(false);
        if (!b.rough) front(b, PLATES, 0, -0.9f, 4.9f, 0.88f, mix(c[2], c[1], 0.3f));
        for (int i = 0; i < 3; i++) spike(b, kind, 0, 2.9f, 2.6f - i * 2.7f, 1.2f, 2.1f - 0.3f * i, c[4]);
        for (int k = -1; k <= 1; k += 2) {
            b.push().size(k, 1, 1).skin(scales);
            float run = 14 * m.speed * wave(t + k * 0.12f, 1.8f);
            b.push().move(2.4f, -2, -2.4f).turnX(run - 62 * sleep).on(0, -3.2f, 0, 2.4f, 3.6f, 3, c[1]).on(0, -3.8f, 0.5f, 2.6f, 0.9f, 3.6f, c[0]).pop();
            b.push().move(2.2f, -1.8f, 2.8f).turnX(-run - 70 * sleep).on(0, -2.7f, 0, 1.8f, 3, 2, c[1]).on(0, -3.2f, 0.4f, 2, 0.8f, 2.6f, c[0]).pop();
            b.push().move(2.7f, 2.2f, -0.8f).turnY(24 + 34 * s + 58 * sleep - 58 * scared).turnZ(24 + 9 * s - 58 * sleep).size(1 - 0.42f * sleep);
            wing(b, c, kind);
            b.pop().pop();
        }
        // the tail
        b.push().move(0, -0.7f, -3.8f);
        float w = 3.3f;
        for (int i = 0; i < 5; i++) {
            b.turnY(13 * wave(t - i * 0.13f, 0.6f) * awake + 30 * sleep).turnX(-7 * awake).skin(scales);
            b.cube(0, 0, -1.6f, w, w, 3.6f, i % 2 == 0 ? c[0] : c[1]);
            if (i < 3) spike(b, kind, 0, w / 2 - 0.1f, -1.6f, 0.8f, 1.4f - 0.2f * i, c[4]);
            b.move(0, 0, -3.1f);
            w *= 0.78f;
        }
        b.bright(lava).turnX(-90).taper(0, -0.7f, 0, 3, 0.9f, 3.1f, 0, 0.3f, c[4]);
        b.bright(false).pop().pop();
        dragonHead(b, t, m, c, kind, fire);
        b.pop();
        Feel.show(b, t, m, 8.2f - 2.4f * sleep);
    }

    /** One of the spikes on the back. The dragon of the End has square ones. */
    private static void spike(Brush b, int kind, float x, float y, float z, float w, float h, int color) {
        if (b.rough) return;
        b.bright(kind == 8);
        if (kind == 3) b.on(x, y, z, w * 0.9f, h * 0.8f, w * 1.9f, color);
        else b.taper(x, y, z, w, w * 1.7f, h, 0.2f, 0.2f, color);
        b.bright(false);
    }

    /** The right wing: an arm, two fingers and the skin between them. */
    private static void wing(Brush b, int[] c, int kind) {
        boolean glows = kind == 8;
        b.skin(FUR).bright(glows);
        both(b, b.rough ? FAR_WING : WING, 0, -6.9f, b.rough ? 3.3f : 1.1f, c[3]);
        b.bright(false).skin(GRAIN);
        int bone = kind == 3 ? c[4] : c[1];
        b.bar(0, 0, 0, 5, 7, 0, 1.1f, bone);
        b.bar(5, 7, 0, 13.4f, 3.2f, 0, 0.8f, bone);
        if (!b.rough) b.bar(5, 7, 0, 9.4f, -5, 0, 0.7f, bone);
        b.push().move(5, 7, 0).turnZ(12).taper(0, 0, 0, 1, 1, 2.2f, 0.1f, 0.1f, c[4]);
        b.pop();
    }

    private static void dragonHead(Brush b, float t, Motion m, int[] c, int kind, float fire) {
        boolean lava = kind == 8, glows = lava || kind == 3;
        float sleep = Feel.of(m, Motion.ASLEEP);
        b.push().move(0, 8.6f - 6.4f * sleep, 3.4f + 1.4f * sleep).turnY(10 * wave(t, 0.21f) * (1 - sleep)).turnX(-10 * fire);
        Pic scales = kind == 5 ? METAL : kind == 7 ? GEM : SCALES;
        b.skin(scales).on(0, -1.6f, -0.6f, 3.6f, 2.4f, 3.6f, c[1]);
        b.on(0, 0, 0.6f, 7, 5.6f, 6.2f, c[0]).on(0, 0.8f, 4.6f, 4.6f, 2.2f, 3.4f, c[0]);
        b.push().move(0, 0.7f, 2.4f).turnX(26 * fire);
        b.bright(lava).on(0, -0.7f, 1.8f, 4.5f, 1, 3.7f, c[2]).bright(false).pop();
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            front(b, PIXEL, 1.2f, 2.3f, 6.3f, 0.6f, c[7]);
            front(b, PIXEL, 2.95f, 1.5f, 3.7f, 0.8f, Feel.cheek(m, kind == 0 ? 0xF0705C : mix(c[0], 0xFF7F9A, 0.35f)));
            // the ridge above the eye
            b.on(2.4f, 5.1f, 2.6f, 2.3f, 0.9f, 2.6f, c[1]);
            horn(b, t, kind, c);
            b.pop();
        }
        b.skin(GRAIN);
        Feel.eyes(b, t, m, 2.3f, 4.05f, 3.7f, 0.52f, 6, c[7], glows ? GLOW_SLIT : c[5] == 0x14121A || kind > 5 ? BEADS : SLIT, c[5], c[6]);
        m.wearHat(b, t, 6.5f, 0.2f, 5.4f);
        if (fire > 0.02f) flame(b, t, kind, fire);
        b.pop();
    }

    /** The right horn, the ear or whatever this dragon has on its head. */
    private static void horn(Brush b, float t, int kind, int[] c) {
        b.bright(kind == 8).push();
        switch (kind) {
            // the frills of a swamp dragon
            case 1 -> {
                thorn(b.push().move(2.2f, 5.4f, -0.6f).turnX(-50).turnZ(-14), 1.4f, 2.6f, 0.3f, c[4]).pop().move(3.4f, 2.6f, -0.4f).turnY(-24 + 6 * wave(t, 0.5f)).skin(FUR);
                both(b, FRILL, 0, -1.9f, 1, c[3], c[1]);
            }
            // long and straight, with a second pair
            case 2 -> {
                thorn(b.push().move(2.2f, 5.2f, -1).turnX(-62).turnZ(-12), 1.4f, 6.4f, 0.2f, c[4]).pop();
                thorn(b.move(3.2f, 3.4f, -1.6f).turnX(-80).turnZ(-30), 1, 3.4f, 0.2f, c[4]);
            }
            // the square scales of the dragon in the End
            case 3 -> b.on(2, 5.4f, -0.2f, 1.2f, 2.2f, 3.4f, c[4]);
            // feathers
            case 4 -> {
                b.skin(FUR);
                for (int i = 0; i < 3; i++) b.push().move(1.1f + 1.1f * i, 5.2f - 1.3f * i, -1.6f).turnX(-52 - 6 * i + 4 * wave(t - i * 0.1f, 0.5f)).turnZ(-10 - 16 * i).on(0, 0, 0, 1.2f, 4.2f - 0.6f * i, 0.5f, i == 1 ? c[4] : c[3]).pop();
            }
            // a crown of horns
            case 5 -> {
                thorn(b.push().move(1.4f, 5.4f, 1.8f).turnZ(-8), 1.3f, 2.6f, 0.2f, c[4]).pop();
                thorn(b.move(2.6f, 5.4f, -1.2f).turnZ(-20).turnX(-20), 1.5f, 4, 0.2f, c[4]);
            }
            // branches of a cherry tree
            case 6 -> {
                b.move(1.9f, 5.2f, -0.8f).turnX(-22).turnZ(-24).skin(WOOD).on(0, 0, 0, 0.9f, 3.6f, 0.9f, c[4]);
                b.push().move(0, 1.7f, 0).turnZ(-52).on(0, 0, 0, 0.7f, 2.3f, 0.7f, c[4]).skin(FUR).cube(0, 2.4f, 0, 1.7f, 0xFF9CC4).pop();
                b.cube(0, 3.9f, 0, 2.1f, 0xFFC1DA);
            }
            case 7 -> {
                b.skin(GEM);
                for (int i = 0; i < 3; i++) thorn(b.push().move(1.4f + 0.9f * i, 5.3f - 0.9f * i, -0.6f - 0.7f * i).turnX(-30).turnZ(-12 - 20 * i), 1.3f, 4.2f - i, 0, i == 1 ? c[3] : c[4]).pop();
            }
            default -> {
                thorn(b.move(2.2f, 5.1f, -1).turnX(-38).turnZ(-14), 1.7f, 2.4f, 1.2f, c[4]);
                thorn(b.move(0, 2.3f, 0).turnX(18), 1.2f, 2.4f, 0.2f, c[4]);
            }
        }
        b.pop().bright(false);
    }

    /** What it breathes: fire, or what fits to it. */
    private static void flame(Brush b, float t, int kind, float fire) {
        int[] colors = kind == 3 ? ENDER : kind == 2 ? Props.SOUL : kind == 1 ? Props.TOXIC : Props.FIRE;
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 6; i++) {
            float p = fract(t * 2.2f + i / 6f), x = (rnd(i) - 0.5f) * 4.4f * p, y = 1 + (rnd(i + 9) - 0.4f) * 3.6f * p, z = 6.4f + p * 11 * fire, s = 0.9f + p * 2.2f;
            if (kind == 6 || kind == 7) {
                b.push().move(x, y, z).turnY(t * 200 + i * 40).turnZ(i * 70).pic(kind == 6 ? PETAL : FLAKE, s * 1.2f, s * 1.2f, 0xFFFFFF).pop();
            } else b.cube(x, y, z, s, alpha(ramp(colors, 0.1f + p * 0.7f), 1 - p * p));
        }
        if (kind != 6 && kind != 7) b.glow(0, 1, 11, 12 * fire, colors[2], 0.8f);
        b.bright(false).skin(GRAIN);
    }

    // ---------- axolotl ----------

    /** Skin, belly, stalks of the gills, their fringes, markings, mouth. */
    private static final int[][] AXOLOTLS = {
            {0xFFB3D0, 0xFFDCE9, 0xE0518C, 0xF98DB8, 0xFFA3C5, 0xB03A6C}, {0x7B5B46, 0xB99C7C, 0x8A3F5C, 0xBB6C86, 0x553D2F, 0x3B261C}, {0xFFCF45, 0xFFEFB4, 0xF0862C, 0xFFB765, 0xF7B52A, 0x9A5210},
            {0xBCE9F2, 0xF4FEFF, 0xE8658C, 0xFFA3BC, 0x9FDCEA, 0x4E8FA6}, {0x5866DB, 0xA3AEFA, 0xEC8A26, 0xFFC861, 0x3F4AB8, 0x262C78}, {0xFF5D6C, 0xE9FBCB, 0x2F9440, 0x74CF5B, 0x2B1218, 0x8E1F30},
            {0x2D204E, 0x4B3584, 0xA63CF5, 0xE6A2FF, 0xC98BFF, 0xE6A2FF}};
    private static final String[] FRINGE = {".b..b..b", ".bb.bb.b", "........", "..bb.bb.", "...b..b."}, SPECKLES = {".aa....", "......a", "a......", "....aa.", ".a....."},
            STARE = {"AAB", "AAA", "AAA", "AAA"};

    static void axolotl(Brush b, float t, Motion m) {
        int[] c = m.style < AXOLOTLS.length ? AXOLOTLS[m.style] : themeAxolotl(m.color);
        boolean voids = m.style == 6;
        float sleep = Feel.of(m, Motion.ASLEEP), awake = 1 - sleep, scared = Feel.of(m, Motion.SCARED), stroke = (0.6f + m.speed) * awake;
        b.push();
        Feel.move(b, t, m, 3.5f);
        b.move(0, 0.1f + 1.9f * awake, 0).turnX(4 * awake * wave(t, 0.5f)).turnY(6 * awake * wave(t, 0.35f)).size(0.62f).skin(GRAIN);
        b.on(0, 0.3f, -2.4f, 5.4f, 3.7f, 7.6f, c[0]).on(0, 0.1f, -2.3f, 4.2f, 2, 7.4f, c[1]);
        b.on(0, 4, -3.2f, 0.5f, 1.2f, 6, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            for (int i = 0; i < 2; i++) {
                b.push().move(2.4f, 0.7f, i == 0 ? 0 : -4.6f).turnY((i == 0 ? 20 : -10) + 30 * stroke * wave(t + i * 0.5f, 0.9f)).turnZ(-24 * awake);
                b.box(0, -0.4f, -0.7f, 3, 0.9f, 1.4f, c[3]).pop();
            }
            if (!b.rough) side(b.bright(voids), SPECKLES, 2.7f, 2.9f, -2.6f, 0.9f, c[4]);
            b.bright(false).pop();
        }
        // the tail is one long fin
        b.push().move(0, 1.9f, -6);
        for (int i = 0; i < 4; i++) {
            b.turnY((15 * awake + 4) * wave(t - i * 0.14f, awake > 0.5f ? 0.9f : 0.2f) + 22 * sleep);
            b.cube(0, 0.3f, -1.2f, i == 0 ? 1.6f : 0.7f, 4.9f - i * 0.9f, 2.8f, i % 2 == 0 ? c[3] : c[0]);
            b.move(0, 0, -2.4f);
        }
        b.pop();
        b.push().move(0, 0, 3.6f).turnY(7 * wave(t, 0.23f)).turnX(-3 * awake);
        b.on(0, 0, 0, 8, 5, 5, c[0]).on(0, -0.1f, 0.05f, 7, 1.9f, 5.1f, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().size(s, 1, 1);
            front(b, PIXEL, 3.2f, 1.95f, 2.6f, 0.8f, Feel.cheek(m, voids ? c[2] : c[3]));
            for (int i = 0; i < 3; i++) {
                // they hang down when it is afraid
                float up = i * 26 - 14 + 9 * wave(t - i * 0.12f, 0.8f) - 50 * scared * (i * 0.5f) + 8 * Feel.of(m, Motion.ANGRY) * i;
                b.push().move(3.8f, 1.7f + i * 1.3f, -1.1f).turnY(18 + 25 * scared).turnZ(up);
                b.bright(voids).box(0, -0.4f, -0.4f, 4, 0.8f, 0.8f, c[2]);
                if (!b.rough) both(b, FRINGE, 0.2f, -1.25f, 0.5f, 0, c[3]);
                b.bright(false).pop();
            }
            b.pop();
        }
        Feel.eyes(b, t, m, 2.4f, 3.1f, 2.5f, 0.5f, 5, voids ? c[3] : 0x1A1420, voids ? STARE : BEADS, voids ? c[3] : 0x1A1420, 0xFFFFFF);
        Feel.mouth(b, t, m, 1.25f, 2.6f, 0.5f, c[5]);
        if (!b.rough) top(b.bright(voids), SPECKLES, 0, 5, 0, 0.9f, c[4]);
        b.bright(false);
        m.wearHat(b, t, 5.5f, -0.6f, 5.6f);
        b.bright(true);
        // the bubble at its nose while it sleeps, and a big one now and then
        float blow = sleep > 0 ? 0.5f + 0.4f * wave(t, 0.2f) : part(fract(t / 5), 0.8f, 1), size = 3 * blow;
        if (blow > 0.05f) b.push().move(sleep > 0 ? 0.9f : 0, 1.6f, 2.8f + size / 2).pic(BUBBLE, size, size, 0xFFFFFF).pop();
        b.pop().pop();
        for (int i = 0; i < 6 && sleep < 0.5f; i++) {
            float p = fract(t * 0.4f + i / 6f), old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move((rnd(i) - 0.5f) * 7 + wave(t + i, 0.6f) * 0.6f, 2 + p * 8, (rnd(i + 8) - 0.5f) * 5).turnY(t * 60);
            b.pic(BUBBLE, 0.8f + rnd(i + 3), 0.8f + rnd(i + 3), 0xFFFFFF).pop();
            b.unfade(old);
        }
        b.bright(false);
        Feel.show(b, t, m, 6 - 1.9f * sleep);
    }

    private static int[] themeAxolotl(int c) {
        int[] k = tones(c);
        return new int[]{k[2], k[3], shade(c, 0.8f), c, mix(c, 0xFFFFFF, 0.25f), k[4]};
    }

}
