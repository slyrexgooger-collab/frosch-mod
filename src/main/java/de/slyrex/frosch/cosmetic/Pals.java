package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Mobs.*;

/** The buddies of version 5, see {@link Mobs}. */
final class Pals {
    private Pals() {
    }

    static void list() {
        Wardrobe.buddy("strider", "Strider", Pals::strider).style("Warm", 0xA8383C, 0xFF8A2A).style("Cold", 0x7E5A86, 0xB8D8F0).style("Saddled", 0xA8383C, 0x8A5632).style("Soul", 0x2A6E78, 0x5FF0E8).style("Gold", 0xFFC93A, 0xFF8A2A)
                .style("Snow", 0xE8F0F8, 0x7CC4F2).style("Theme", 0x4ADE80).fresh();
        Wardrobe.buddy("mooshroom", "Mooshroom", Pals::mooshroom).style("Red", 0xC8302C, 0xE8E8EC).style("Brown", 0x9A7050, 0xD8C8B8).style("Warped", 0x1F8A84, 0xFF8A2A).style("Flowers", 0xFFD43A, 0xFFFFFF)
                .style("Cow", 0x5A3E2C, 0xF4F4F4).style("Strawberry", 0xF7A8C4, 0xF0304A).style("Theme", 0x4ADE80).fresh();
        Wardrobe.buddy("goat", "Mountain goat", Pals::goat).style("White", 0xF0EEEA, 0x8E8A84).style("Screaming", 0xE4E0D8, 0xF0304A).style("Ibex", 0x9A7450, 0x5A4632).style("Black", 0x34343E, 0xD8C8A0).style("Gold", 0xFFD65C, 0xB8791A)
                .style("Ice", 0xD8F2FF, 0x6CC4F0).style("Theme", 0x4ADE80).fresh();
        Wardrobe.buddy("hamster", "Hamster ball", Pals::hamster).style("Golden", 0xE8A850, 0x7CD0FF).style("White", 0xF8F6F2, 0xFF8CC0).style("Grey", 0x9AA0AC, 0xFFD43A).style("Panda", 0xF4F4F4, 0x2A2A32).style("Chocolate", 0x7A4E34, 0x9CF08A)
                .style("Disco", 0xE8A850, 0xB07CFF).style("Theme", 0xE8A850, 0x4ADE80).fresh();
    }

    // ---------- strider ----------

    /** Body, its light, belly and legs, hair, eyes, lava, its light. */
    private static final int[][] STRIDERS = {{0xA8383C, 0xC4545A, 0x7A2C3C, 0x5A2430, 0xF4E8E0, 0xF0701A, 0xFFC23A}, {0x7E5A86, 0x9A76A2, 0x5C4468, 0x43304E, 0xE8F0F8, 0x8CCBEF, 0xDDF4FF}, {0xA8383C, 0xC4545A, 0x7A2C3C, 0x5A2430, 0xF4E8E0, 0xF0701A, 0xFFC23A},
            {0x2A6E78, 0x3F929C, 0x1C4C56, 0x12343C, 0xDFFFFC, 0x1FB8C8, 0x9CFFF6}, {0xF0B52E, 0xFFDC78, 0xB87A18, 0x8A5A10, 0xFFFBE8, 0xF0701A, 0xFFC23A}, {0xE8F0F8, 0xFFFFFF, 0xB4C6DA, 0x8CA6C2, 0x24303E, 0x8CCBEF, 0xFFFFFF}};
    private static final String[] STARE = {"aab", "aab", "aaa"}, GRUMPY = {".aaaaaaaa.", "aabbbbbbaa"};

    /** It walks on a puddle of lava that comes along. The cold one shivers. */
    static void strider(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < STRIDERS.length ? STRIDERS[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.25f), shade(k, 0.68f), shade(k, 0.48f), 0xFFFFFF, 0xF0701A, 0xFFC23A};
        boolean asleep = m.mood == Motion.ASLEEP, cold = kind == 1 || kind == 5;
        int mid = hot(m, c[0]), light = hot(m, c[1]);
        // lava with bright spots that move, or ice
        b.bright(!cold).skin(cold ? GEM : SMOOTH).on(0, 0, 0, 7.4f, 0.35f, 5.4f, c[5]).on(0, 0.01f, 0, 5.4f, 0.35f, 7.4f, c[5]);
        if (!b.rough) for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.2f + rnd(i)), s = 1.3f * hill(p);
            if (s > 0.1f) b.on(-2.6f + 5.2f * rnd(i * 3 + (int) (t * 0.2f + rnd(i))), 0.3f, -2.4f + 4.8f * rnd(i * 7 + (int) (t * 0.2f + rnd(i))), s, 0.12f, s, c[6]);
        }
        b.bright(false).push().move(cold ? 0.07f * wave(t, 11) : 0, 0.3f, 0);
        Feel.move(b, t, m, 2);
        float up = asleep ? 0.4f : 3.2f;
        b.skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) if (!asleep) leg(b, s * 1.35f, up + 0.2f, 0, 1.3f, up + 0.2f, 1.2f * step(t, m, s > 0 ? 0 : 0.5f), c[2], c[3]);
        float sway = 3 * wave(t, 0.5f) + 7 * walk(m) * wave(t, 1 / 0.55f);
        b.push().move(0, up, 0).turnZ(asleep ? 0 : sway * 0.5f);
        b.on(0, 0, 0, 5.6f, 4.6f, 5, mid).on(0, 4.55f, 0, 4.8f, 0.4f, 4.2f, light).on(0, -0.2f, 0, 5, 0.4f, 4.4f, c[2]);
        // hair at the sides, it swings with every step
        b.skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {
            float lift = 34 + i * 26 + 6 * wave(t + i * 0.2f + (s > 0 ? 0 : 0.3f), 0.6f) - 10 * m.swayX * s;
            b.push().move(s * 2.75f, 4.2f - i * 1.3f, 0).turnZ(-s * (180 - lift));
            for (int n = 0; n < (b.rough ? 1 : 4); n++) b.box(-0.12f, 0, b.rough ? -2 : -2.1f + n * 1.15f, 0.24f, 2.3f - 0.35f * i + 0.4f * (n % 2), b.rough ? 4 : 0.6f, c[3]);
            b.pop();
        }
        b.skin(SMOOTH);
        // eyes far apart, a long mouth
        if (asleep || m.mood != Motion.CALM) Feel.eyes(b, t, m, 1.75f, 2.9f, 2.52f, 0.34f, 211, kind == 5 ? 0x24303E : 0xFFF0E8, STARE, c[4], 0x14121A);
        else for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.75f, 2.4f, 2.53f).size(s, 1, 1);
            if (Feel.shut(m, t, 211)) Masks.tile(b, -0.6f, 0.3f, 0, 1.2f, 0.3f, c[3]);
            else b.pixels(STARE, -0.6f, 0, 0, 0.4f, 0, c[4], 0x14121A);
            b.pop();
        }
        b.pixels(GRUMPY, -1.6f, 0.75f, 2.53f, 0.32f, 0, c[3], mix(c[3], 0, 0.4f));
        if (kind == 2) {
            b.skin(WOOD).on(0, 4.9f, -0.2f, 3.4f, 0.6f, 3, 0x8A5632).on(0, 5.4f, 0.9f, 2.6f, 0.6f, 0.6f, 0x633A20).on(0, 5.4f, -1.3f, 3, 0.8f, 0.6f, 0x633A20).on(0, -0.1f, 0.1f, 5.75f, 5, 0.8f, 0x633A20);
        }
        m.wearHat(b, t, kind == 2 ? 5.6f : 4.95f, 0, 5);
        b.pop().pop();
        if (cold && !b.rough) Props.snow(b, t, 4, 3.5f, 9, 6, 0xFFFFFF, 31);
        Feel.show(b, t, m, up + 5.8f);
        b.skin(GRAIN);
    }

    // ---------- mooshroom ----------

    /** Fur, its light, spots, mushroom and its dots, snout. */
    private static final int[][] COWS = {{0xB4282A, 0xD04448, 0xE4E2E4, 0xE0343C, 0xFFFFFF, 0xD8B0A8}, {0x94694A, 0xB08660, 0xD8C8B4, 0xB88660, 0xE8D4BC, 0xD8B0A0}, {0x1F7A78, 0x34A09A, 0xB8E8DC, 0x18B8A8, 0xFF8A2A, 0x9CD8CC}, {0xF4C62E, 0xFFE070, 0xFFFFFF, 0xFFFFFF, 0xFFC020, 0xF8D8A8},
            {0x5A3E2C, 0x755440, 0xF4F0EA, 0, 0, 0xE8B8A8}, {0xF7A8C4, 0xFFC8DC, 0xFFFFFF, 0xF0304A, 0xFFE27A, 0xFFE4EC}};
    private static final String[] SPOT1 = {".aaa..", "aaaaa.", "aaaaaa", ".aaa..", "..a..."}, SPOT2 = {"..aa.", ".aaaa", "aaaa.", ".aa.."}, DAISY = {".a.a.", "aabaa", ".bbb.", "aabaa", ".a.a."};

    /** A little cow with a garden on its back. */
    static void mooshroom(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < COWS.length ? COWS[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.3f), 0xFFFFFF, mix(k, 0, 0.3f), 0xFFFFFF, mix(k, 0xFFE0D8, 0.8f)};
        int mid = hot(m, c[0]), light = hot(m, c[1]), dark = shade(c[0], 0.62f);
        boolean asleep = m.mood == Motion.ASLEEP;
        float down = asleep ? 1.7f : 0;
        b.push();
        Feel.move(b, t, m, 2.2f);
        b.skin(FUR);
        for (int s = -1; s <= 1; s += 2) for (int f = 0; f < 2; f++) leg(b, s * 1.35f, 2 - down, f == 0 ? 1.1f : -2.3f, 1.3f, 2 - down, step(t, m, (s > 0 ? 0 : 0.5f) + f * 0.5f), mid, 0x4A423E);
        b.move(0, -down, 0);
        b.on(0, 1.8f, -0.7f, 4.4f, 3.4f, 5.4f, mid).on(0, 5.1f, -0.7f, 3.6f, 0.3f, 4.6f, light);
        if (!b.rough) {
            b.skin(SMOOTH).on(0, 1.35f, -2, 1.6f, 0.6f, 1.6f, c[5]);
            for (int s = -1; s <= 1; s += 2) b.push().turnY(s * 90).pixels(SPOT1, s > 0 ? -0.4f : -2.4f, 2.3f, 2.23f, 0.55f, 0, c[2]).pixels(SPOT2, s > 0 ? -2.5f : 0.4f, 3.1f, 2.23f, 0.45f, 0, c[2]).pop();
            b.push().turnY(180).pixels(SPOT2, -1.8f, 2.6f, 3.43f, 0.5f, 0, c[2]).pop();
            b.push().move(0, 4.6f, -3.4f).turnZ(14 * wave(t, 0.7f)).turnX(-12).box(-0.25f, -2.4f, -0.4f, 0.5f, 2.5f, 0.4f, mid).box(-0.45f, -3, -0.5f, 0.9f, 0.8f, 0.7f, dark).pop();
        }
        // what grows there
        grow(b, t, kind, -0.9f, 5.3f, 0.2f, 1, c);
        grow(b, t + 1.3f, kind, 0.9f, 5.3f, -2.1f, 0.85f, c);
        b.push().move(0, asleep ? 2.2f : 3.4f, 1.7f).turnX(asleep ? 14 : 4 * wave(t, 0.27f)).turnZ(asleep ? 0 : 5 * wave(t, 0.13f)).skin(FUR);
        b.on(0, 0, 1.2f, 4, 3.9f, 3, mid).on(0, 3.85f, 1.1f, 3.2f, 0.25f, 2.4f, light);
        b.skin(SMOOTH).on(0, 0.05f, 2.75f, 3.2f, 1.5f, 0.7f, c[5]);
        boolean hat = m.hat != null;
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, hat ? 2.3f : 2.9f, 0.9f).turnZ(-s * (100 + 12 * hill(part(fract(t * 0.23f + s * 0.17f), 0.9f, 1)))).skin(FUR).box(-0.3f, 0, -0.5f, 0.6f, 1.6f, 1, dark).pop();
            if (!hat) b.skin(SMOOTH).push().move(s * 1.7f, 3.7f, 0.9f).turnZ(-s * 28).on(0, 0, 0, 0.7f, 1.3f, 0.7f, 0xE4DED2).on(0, 1.1f, 0, 0.45f, 0.6f, 0.45f, 0xFFFFFF).pop();
            if (!b.rough) b.skin(SMOOTH).box(s * 0.75f - 0.25f, 0.8f, 3.1f, 0.5f, 0.35f, 0.05f, shade(c[5], 0.55f));
        }
        if (!b.rough) b.pixels(SPOT2, -0.5f, 2.7f, 2.72f, 0.36f, 0, c[2]);
        eyes(b, t, m, 1.25f, 2.35f, 2.75f, 0.3f, 223, mid, 0xF0C890);
        if (!b.rough && (kind == 4 || m.mood == Motion.HAPPY)) b.skin(METAL).push().move(0, -0.4f, 1.9f).turnZ(16 * wave(t, 0.9f)).on(0, -1.1f, 0, 1.2f, 1.1f, 1, 0xF2B52E).cube(0, -1.2f, 0, 0.4f, 0x8A5A10).pop();
        if (!hat) grow(b, t + 2.1f, kind, 0.2f, 4, 1, 0.7f, c);
        m.wearHat(b, t, 4, 1.1f, 4);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 7.2f : 9);
        b.skin(GRAIN);
    }

    /** One plant on the back of a cow: a mushroom, a fungus, a flower, a strawberry; nothing for a normal cow. */
    private static void grow(Brush b, float t, int kind, float x, float y, float z, float size, int[] c) {
        if (kind == 4) return;
        b.push().move(x, y, z).size(size).turnZ(3 * wave(t, 0.4f)).skin(SMOOTH);
        switch (kind) {
            case 3 -> {
                b.on(0, 0, 0, 0.35f, 2.4f, 0.35f, 0x4F9A44).box(0.1f, 0.4f, -0.3f, 1, 0.35f, 0.6f, 0x74C45E);
                for (int i = 0; i < 2; i++) b.push().move(0, 2.9f, 0).turnY(45 + i * 90).pixels(DAISY, -1.25f, -1.25f, 0, 0.5f, 0, c[3], c[4]).turnY(180).pixels(DAISY, -1.25f, -1.25f, 0, 0.5f, 0, c[3], c[4]).pop();
            }
            case 5 -> b.on(0, 0, 0, 0.3f, 0.7f, 0.3f, 0x4F9A44).skin(GRAIN).on(0, 0.6f, 0, 1.2f, 0.7f, 1.2f, shade(c[3], 0.88f)).on(0, 1.2f, 0, 1.9f, 1.1f, 1.9f, c[3]).skin(SMOOTH).on(0, 2.25f, 0, 2.2f, 0.3f, 0.7f, 0x3FB55C).on(0, 2.27f, 0, 0.7f, 0.3f, 2.2f, 0x3FB55C)
                    .cube(0.4f, 1.8f, 0.96f, 0.25f, 0.25f, 0.05f, c[4]).cube(-0.4f, 1.6f, 0.96f, 0.25f, 0.25f, 0.05f, c[4]);
            default -> {
                b.on(0, 0, 0, 0.8f, 1.5f, 0.8f, 0xF2E8DA).skin(GRAIN).on(0, 1.3f, 0, 2.5f, 0.9f, 2.5f, c[3]).on(0, 2.15f, 0, 1.6f, 0.55f, 1.6f, mix(c[3], 0xFFFFFF, 0.16f)).skin(SMOOTH);
                if (!b.rough) b.bright(kind == 2).cube(0.6f, 1.8f, 1.27f, 0.5f, 0.45f, 0.06f, c[4]).cube(-0.6f, 1.6f, 1.27f, 0.45f, 0.4f, 0.06f, c[4]).cube(1.27f, 1.8f, -0.3f, 0.06f, 0.45f, 0.5f, c[4]).cube(-1.27f, 1.7f, 0.2f, 0.06f, 0.45f, 0.5f, c[4]).on(0.2f, 2.68f, 0.1f, 0.6f, 0.06f, 0.6f, c[4]).bright(false);
            }
        }
        b.pop().skin(FUR);
    }

    // ---------- goat ----------

    /** Fur, its light, its shade, horns, snout, iris. */
    private static final int[][] GOATS = {{0xE6E2DC, 0xFBF9F6, 0xBDB6AC, 0x8E857A, 0xE8C8B8, 0xE0A030}, {0xE0DACF, 0xF6F2EA, 0xB4AA9C, 0x7E746A, 0xE8C8B8, 0xF0304A}, {0x94704C, 0xB08C64, 0x6A4E34, 0x5A4836, 0xD8B898, 0xF0B040}, {0x34343E, 0x4C4C5A, 0x22222A, 0xD8C8A0, 0x8A7A76, 0xFFC93A},
            {0xF6C544, 0xFFE490, 0xC08A1E, 0xFFF3D0, 0xFFE8C0, 0xB4501A}, {0xCDE8F8, 0xF4FCFF, 0x94C0DC, 0x5FB4E8, 0xC8E4F4, 0x2F8AD0}};
    private static final String[] SHOUT = {".aaaa.", "aabbaa", "aabbaa", ".aaaa."}, LOUD = {"a..", ".a.", "..a"};

    /** It stands on the top of a mountain. Now and then it lowers its horns and jumps; one of them screams all day. */
    static void goat(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < GOATS.length ? GOATS[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.4f), shade(k, 0.7f), 0xE4DCC8, mix(k, 0xFFE8E0, 0.75f), 0xFFC93A};
        int mid = hot(m, c[0]), light = hot(m, c[1]);
        boolean asleep = m.mood == Motion.ASLEEP, calm = m.mood == Motion.CALM, walks = walk(m) > 0.3f;
        // the peak
        b.push().size(0.82f).skin(GRAIN).on(0, 0, 0, 5.8f, 0.7f, 6.8f, 0x70747E).on(0.2f, 0.65f, -0.2f, 4.7f, 0.5f, 5.8f, 0x858A94).skin(FUR).on(0.1f, 1.1f, -0.4f, 4.2f, 0.25f, 4.9f, 0xFFFFFF).box(1.6f, 0.6f, 1.2f, 1.1f, 0.75f, 1.5f, 0xF2F8FF);
        float p = fract(t * 0.1f), low = m.mood == Motion.ANGRY ? 1 : calm && !walks ? smooth(part(p, 0.55f, 0.6f)) - smooth(part(p, 0.7f, 0.74f)) : 0, hit = calm && !walks ? hill(part(p, 0.64f, 0.7f)) : 0, down = asleep ? 1.9f : 0;
        b.push().move(0, 1.3f, 0);
        Feel.move(b, t, m, 2.6f);
        b.move(0, 1.6f * hit, 1.4f * hit).skin(FUR);
        for (int s = -1; s <= 1; s += 2) for (int f = 0; f < 2; f++) leg(b, s * 1.15f, 2.3f - down, f == 0 ? 1.1f : -1.8f, 1, 2.3f - down, step(t, m, (s > 0 ? 0 : 0.5f) + f * 0.5f) - 20 * hit, mid, 0x4A423E);
        b.move(0, -down, 0);
        b.on(0, 2, -0.4f, 3.6f, 3.2f, 5, mid).on(0, 5.1f, -0.4f, 2.9f, 0.3f, 4.2f, light);
        // long hair hangs down at the sides
        if (!b.rough) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) b.box(s > 0 ? 1.75f : -2.05f, 1.2f + 0.35f * (i % 2), -2.6f + i * 1.15f, 0.3f, 1.9f - 0.35f * (i % 2), 1, i % 2 == 0 ? light : mid);
        b.push().move(0, 4.8f, -2.9f).turnX(-40 + 14 * wave(t, 0.9f)).box(-0.5f, 0, -0.35f, 1, 1.3f, 0.6f, light).pop();
        // the neck and the head
        b.push().move(0, 4.2f, 1.6f).turnX((asleep ? 40 : 0) + 34 * low);
        b.on(0, -0.6f, 0.4f, 2, 2.6f, 1.8f, mid).move(0, 1.7f, 0.7f).turnZ(asleep ? 0 : 5 * wave(t, 0.17f));
        b.on(0, 0, 0.7f, 2.9f, 2.8f, 3, mid).on(0, 2.75f, 0.6f, 2.3f, 0.25f, 2.4f, light).skin(SMOOTH).on(0, 0.1f, 2.5f, 2.1f, 1.7f, 1, c[4]);
        boolean shouts = kind == 1 && calm && fract(t * 0.14f) < 0.3f;
        if (!b.rough) for (int s = -1; s <= 1; s += 2) b.box(s * 0.5f - 0.18f, 1.2f, 2.98f, 0.36f, 0.3f, 0.05f, shade(c[4], 0.5f));
        if (shouts) {
            b.pixels(SHOUT, -0.9f, -0.1f, 3.04f, 0.3f, 0, 0x5A1420, 0xFF7A8C).bright(true);
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3 && !b.rough; i++) {
                float q = fract(t * 1.6f + i * 0.33f), old = b.fade(1 - q);
                b.push().move(s * (1.6f + 1.8f * q), 0.6f + (i - 1) * (0.9f + q), 3.2f).turnZ(s * (i - 1) * 32).box(s > 0 ? 0 : -1, -0.12f, 0, 1, 0.24f, 0.1f, 0xFFFFFF).pop();
                b.unfade(old);
            }
            b.bright(false);
        } else mouth(b, t, m, 0.6f, 3.02f, 0.24f, shade(c[4], 0.5f));
        // the beard
        b.skin(FUR).push().move(0, 0.15f, 2.2f).turnX(8 * wave(t, 0.6f) - 10 * m.swayZ).box(-0.5f, -1.4f, -0.3f, 1, 1.5f, 0.6f, light).pop();
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.4f, 1.9f, 0.2f).turnZ(-s * (104 + 14 * hill(part(fract(t * 0.21f + s * 0.2f), 0.9f, 1)))).skin(FUR).box(-0.25f, 0, -0.4f, 0.5f, 1.5f, 0.8f, mid).pop();
            if (m.hat != null && kind != 2) continue;
            // horns out of three pieces that bend back; the ibex has the longest ones
            b.push().move(s * 0.75f, 2.7f, 0.9f).turnZ(-s * 9).turnX(-18).skin(WOOD);
            int n = kind == 2 ? 4 : 3;
            for (int i = 0; i < (b.rough ? 2 : n); i++) {
                float w = 0.85f - 0.16f * i;
                b.box(-w / 2, 0, -w / 2, w, 1.25f, w, i % 2 == 0 ? c[3] : mix(c[3], 0xFFFFFF, 0.18f)).move(0, 1.15f, 0).turnX(-26);
            }
            b.pop();
        }
        eyes(b, t, m, 0.95f, 1.95f, 2.22f, 0.27f, 239, mid, c[5]);
        m.wearHat(b, t, 2.95f, 0.6f, 2.9f);
        b.pop().pop();
        if (hit > 0.5f && !b.rough) for (int i = 0; i < 3; i++) b.bright(true).push().move((i - 1) * 1.8f, 6.5f + (i % 2) * 1.2f, 6.5f).pic(STAR, 1.5f * hit, 1.5f * hit, 0xFFE27A).pop().bright(false);
        if (kind == 5) for (int i = 0; i < 3; i++) Props.glint(b, 2 - 2 * i, 4 + i, 2.4f, 2, t, i + 240, 0xFFFFFF);
        b.pop();
        Feel.show(b, t, m, asleep ? 7 : 9);
        b.skin(GRAIN);
    }

    // ---------- hamster ----------

    /** Fur, its light, belly, ears and nose, the ball. */
    private static final int[][] HAMSTERS = {{0xE0A04A, 0xF4C47C, 0xFFF6E8, 0xF29AA0, 0x7CD0FF}, {0xF2EEE8, 0xFFFFFF, 0xFFFFFF, 0xF7A8B4, 0xFF8CC0}, {0x8E94A2, 0xB0B6C2, 0xF0F2F6, 0xF29AA0, 0xFFD43A}, {0x2E2E38, 0x4A4A58, 0xF8F8F8, 0x8A8A98, 0xF4F4F4}, {0x744A32, 0x946448, 0xF0DCC4, 0xD88A80, 0x9CF08A},
            {0xE0A04A, 0xF4C47C, 0xFFF6E8, 0xF29AA0, 0xB07CFF}};
    private static final String[] WHISKERS = {"a...a", ".....", "a...a"};

    /** It runs in a ball of glass, and the ball rolls along. */
    static void hamster(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = kind < HAMSTERS.length ? HAMSTERS[kind] : new int[]{0xE0A04A, 0xF4C47C, 0xFFF6E8, 0xF29AA0, m.color};
        boolean asleep = m.mood == Motion.ASLEEP, awake = !asleep;
        float r = 4.4f, run = walk(m), roll = m.beats * 210;
        b.push();
        Feel.move(b, t, m, 2.4f);
        b.move(0, r, 0).push().move(0, -r + 0.7f + (awake ? 0.22f * run * Math.abs(wave(t, 3)) : 0), awake ? 0.5f * run : 0).turnX(awake ? -5 * run : 0);
        int mid = hot(m, c[0]), light = hot(m, c[1]);
        b.skin(FUR);
        for (int s = -1; s <= 1; s += 2) for (int f = 0; f < 2; f++) b.push().move(s * 1.05f, asleep ? 0.2f : 0.7f, f == 0 ? 0.9f : -1.2f).turnX(awake ? 40 * run * wave(t + (f == 0 ? 0 : 0.17f) + (s > 0 ? 0 : 0.08f), 3) : -80).box(-0.35f, -0.7f, -0.35f, 0.7f, 0.8f, 0.9f, c[3]).pop();
        b.on(0, 0.5f, -0.6f, 3.4f, 2.7f, 3.4f, mid).on(0, 0.45f, -0.5f, 2.7f, 0.5f, 2.8f, c[2]);
        if (!b.rough) b.on(0, 0.7f, -2.6f, 0.7f, 0.7f, 0.8f, c[3]);
        b.push().move(0, asleep ? 0.6f : 1.1f, 1).turnX(asleep ? 6 : 3 * wave(t, 0.4f)).turnZ(asleep ? 0 : 5 * wave(t, 0.19f));
        b.on(0, 0, 0.5f, 3.7f, 3, 2.5f, mid).on(0, 2.95f, 0.4f, 2.8f, 0.25f, 1.9f, light);
        // full cheeks
        float full = 0.25f * (0.5f + 0.5f * wave(t, 1.7f)) * (fract(t * 0.12f) < 0.35f ? 1 : 0);
        for (int s = -1; s <= 1; s += 2) {
            b.on(s * 1.3f, 0.1f, 1.45f, 1.5f + full, 1.4f + full, 1, c[2]);
            b.push().move(s * 1.35f, 2.8f, 0).turnZ(-s * (18 + 10 * hill(part(fract(t * 0.3f + s * 0.2f), 0.88f, 1)))).on(0, 0, 0, 1.1f, 1.1f, 0.5f, mid);
            if (!b.rough) b.on(0, 0.15f, 0.26f, 0.65f, 0.7f, 0.1f, c[3]);
            b.pop();
        }
        b.skin(SMOOTH).box(-0.3f, 1.05f, 1.75f, 0.6f, 0.45f, 0.35f, c[3]);
        if (!b.rough) b.pixels(WHISKERS, -1.5f, 0.6f, 2, 0.6f, 0, mix(c[0], 0xFFFFFF, 0.6f));
        eyes(b, t, m, 0.95f, 2, 1.76f, 0.27f, 251, kind == 3 ? 0xF4F4F4 : mid, 0xF0C890);
        if (kind == 3 && !b.rough) for (int s = -1; s <= 1; s += 2) Masks.tile(b, s * 0.95f - 0.6f, 1.35f, 1.755f, 1.2f, 1.3f, 0xF4F4F4);
        mouth(b, t, m, 0.75f, 1.97f, 0.2f, 0x6A3A34);
        b.pop().pop();
        // the glass with its seams, which show how it rolls
        int glass = kind == 5 ? hue(t * 0.12f) : c[4];
        b.push().turnX(roll).skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnZ(s * -90).lathe(b.rough ? 8 : 12, false, SEAM, glass);
            for (int i = 0; i < 2; i++) b.push().turnY(i * 180).box(-0.5f, 2.55f, 3.45f, 1, 0.9f, 0.5f, mix(glass, 0xFFFFFF, 0.6f)).pop();
            b.on(0, r - 0.15f, 0, 1.6f, 0.35f, 1.6f, mix(glass, 0xFFFFFF, 0.6f)).pop();
        }
        b.ball(0, 0, 0, r, alpha(glass, 0.2f)).pop();
        b.bright(true).push().turnY(-28).turnX(-38).pixels(GLOSS, -1, -0.8f, r + 0.05f, 0.5f, 0, alpha(0xFFFFFF, 0.75f)).pop().bright(false);
        if (kind == 5 && !b.rough) for (int i = 0; i < 4; i++) Props.glint(b, 4.6f * sin(i * 90 + t * 60), 2 * wave(t + i, 0.3f), 4.6f * cos(i * 90 + t * 60), 2.6f, t * 1.5f, i + 260, hue(t * 0.12f + i * 0.25f));
        m.wearHat(b, t, r + 0.3f, 0, 4.4f);
        b.pop();
        Feel.show(b, t, m, 2 * r + 0.6f);
        b.skin(GRAIN);
    }

    private static final String[] GLOSS = {".aaa", "aa..", "a..."};
    /** The two rings that hold the glass ball together. */
    private static final float[] SEAM = {3.2f, 2.7f, 3.75f, 2.7f, 3.75f, 3.3f, 3.2f, 3.3f, 3.2f, 2.7f};
}
