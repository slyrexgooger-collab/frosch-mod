package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Everything made of bananas. It belongs to the second secret: only who knows the code can wear it, but everybody sees it. */
final class Bananas {
    /** Places in the colors of a style. */
    private static final int PEEL = 0, DEEP = 1, LIGHT = 2, TIP = 3, STEM = 4, FRUIT = 5, LEAF = 6, FRESH = 7;
    static final int[][] TONES = {{0xFFDC32, 0xE0A81C, 0xFFF3A0, 0x5A3818, 0xA9B83A, 0xFFF4D0, 0x3F9A34, 0x86D24E}, {0xA8D83C, 0x74A828, 0xDFF68C, 0x4A5A1C, 0x6FA524, 0xF6FFDC, 0x2F8A3C, 0x6CC85A},
            {0xCB503C, 0x8E2E26, 0xF2906C, 0x3A1A14, 0x8A7A3A, 0xFFE4C8, 0x4E8A2E, 0x9CC84E}, {0x70422A, 0x4A2A18, 0xA06A44, 0xFFF0D0, 0xE8C23A, 0xFFF4D0, 0x3F9A34, 0x86D24E}, {0x6CB6F2, 0x3C80C4, 0xC8EAFF, 0x24486E, 0x8CD0C0, 0xF4FBFF, 0x2A9A90, 0x74E0CC}};

    private Bananas() {
    }

    static void list() {
        String secret = "BANANAS";
        styles(Wardrobe.hat("bananapeel", "Peeled banana", 9, Bananas::hat)).secret(secret);
        styles(Wardrobe.face("bananasmile", "Banana smile", Bananas::smile)).secret(secret);
        styles(Wardrobe.back("bananabunch", "Bunch of bananas", Bananas::bunch)).secret(secret);
        styles(Wardrobe.back("bananaleaf", "Banana leaves", Bananas::wings)).secret(secret);
        styles(Wardrobe.buddy("bananapal", "Banana pal", Bananas::pal)).secret(secret);
        Wardrobe.buddy("monkey", "Banana monkey", Bananas::monkey).style("Brown", 0x8A5A34, 0xFFDC32).style("Golden", 0xE0A040, 0xFFDC32).style("White", 0xF2EDE4, 0xFFDC32).style("Gorilla", 0x3A3C46, 0xFFDC32)
                .style("Blue", 0x4F86D8, 0xFFDC32).style("Theme", 0x4ADE80).fresh().secret(secret);
        styles(Wardrobe.aura("jungle", "Banana jungle", Bananas::jungle)).secret(secret);
        styles(Wardrobe.trail("bananapeels", "Banana peels", 3, Bananas::peels)).secret(secret);
        styles(Wardrobe.kill("slip", "Banana slip", 3.4f, Bananas::slip).moment(0.62f)).secret(secret);
    }

    private static Wardrobe.Thing styles(Wardrobe.Thing thing) {
        return thing.style("Ripe", 0xFFDC32, 0x5A3818).style("Unripe", 0xA8D83C, 0x4A5A1C).style("Red", 0xCB503C, 0x3A1A14).style("Chocolate", 0x70422A, 0xFFF0D0).style("Blue", 0x6CB6F2, 0x24486E).style("Theme", 0x4ADE80).fresh();
    }

    private static int[] tones(Motion m) {
        int c = m.color;
        return m.palette(TONES[0], TONES[1], TONES[2], TONES[3], TONES[4], new int[]{c, mix(c, 0, 0.3f), mix(c, 0xFFFFFF, 0.6f), mix(c, 0, 0.72f), mix(c, 0x6FA524, 0.5f), 0xFFF4D0, 0x3F9A34, 0x86D24E});
    }

    // ---------- the pieces ----------

    private static final float[] THICK = {1.5f, 2.1f, 2.35f, 2.1f, 1.5f};

    /** A banana around 0, 0, 0, about 10 wide. It lies there like a smile, with its stem on the right. */
    static void banana(Brush b, int[] c) {
        banana(b, c, !b.rough);
    }

    /** fine: with light and shadow, for the ones that are looked at from nearby. */
    private static void banana(Brush b, int[] c, boolean fine) {
        int n = fine ? 5 : 3;
        float step = 112f / n, r = 5, len = 2 * r * sin(step / 2) + 0.75f;
        b.skin(SMOOTH);
        for (int i = 0; i < n; i++) {
            float a = (i - (n - 1) / 2f) * step, h = THICK[n == 5 ? i : i * 2];
            b.push().move(r * sin(a), r - r * cos(a) - 1.7f, 0).turnZ(a);
            b.cube(0, 0, 0, len, h, h * 0.92f, c[PEEL]);
            if (fine) b.cube(0, -h / 2, 0, len * 0.96f, 0.3f, h * 0.5f, c[DEEP]).cube(0, h * 0.24f, 0, len * 0.97f, h * 0.2f, h * 0.92f + 0.12f, c[LIGHT]);
            b.pop();
        }
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * r * sin(61), r - r * cos(61) - 1.7f, 0).turnZ(s * 61);
            if (s > 0 && !fine) b.cube(0.8f, 0, 0, 1.7f, 0.9f, 0.9f, c[TIP]);
            else if (s > 0) b.cube(0.7f, 0, 0, 1.5f, 0.85f, 0.85f, c[STEM]).cube(1.6f, 0, 0, 0.5f, 1.05f, 1.05f, c[TIP]);
            else b.cube(-0.15f, 0, 0, 0.7f, 0.9f, 0.9f, c[TIP]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** An empty peel that lies on the ground with its four ends around it. */
    static void peel(Brush b, int[] c) {
        peel(b, c, !b.rough);
    }

    private static void peel(Brush b, int[] c, boolean fine) {
        b.skin(SMOOTH).on(0, 1.1f, 0, 1.7f, 1.2f, 1.7f, c[PEEL]).on(0, 2.2f, 0, 0.9f, 1.2f, 0.9f, c[STEM]).on(0, 3.3f, 0, 1.05f, 0.45f, 1.05f, c[TIP]);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90 + 45).move(0, 1.9f, 0.4f).turnX(32).box(-0.95f, -0.4f, 0, 1.9f, 0.45f, 3, c[PEEL]);
            if (fine) b.box(-0.2f, 0, 0.1f, 0.4f, 0.12f, 2.8f, c[LIGHT]);
            b.move(0, 0, 2.8f).turnX(-26 - 9 * (i % 2)).box(-0.8f, -0.4f, 0, 1.6f, 0.42f, 2.3f, i % 2 == 0 ? c[PEEL] : c[DEEP]);
            if (fine) b.box(-0.4f, -0.38f, 2.2f, 0.8f, 0.36f, 0.6f, c[TIP]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    /** A long leaf that grows up from 0, 0, 0 and bends to the back, with torn edges. bend: degrees for the whole leaf. */
    private static void leaf(Brush b, int[] c, float length, float width, float bend, int seed, boolean fine) {
        int n = fine ? 6 : 3;
        float h = length / n;
        b.push().skin(FUR);
        for (int i = 0; i < n; i++) {
            float p = (i + 0.5f) / n, w = width * (float) Math.sqrt(sin(180 * (0.08f + 0.86f * p)));
            if (!fine) b.box(-w / 2, 0, -0.18f, w, h + 0.1f, 0.36f, i == 1 ? mix(c[LEAF], c[FRESH], 0.3f) : c[LEAF]);
            else for (int s = -1; s <= 1; s += 2) {
                float cut = 0.1f * h * rnd(seed + i * 3 + s), out = w / 2 * (0.86f + 0.14f * rnd(seed + i * 5 + s));
                b.push().turnY(s * 14).box(s > 0 ? 0 : -out, 0, -0.18f, out, h - cut + (i == n - 1 ? 0 : 0.1f), 0.36f, (i + s & 3) == 1 ? mix(c[LEAF], c[FRESH], 0.45f) : c[LEAF]).pop();
            }
            b.box(-0.28f, 0, -0.12f, 0.56f, h + 0.05f, 0.6f, c[FRESH]);
            b.move(0, h, 0).turnX(-bend / n);
        }
        b.pop().skin(GRAIN);
    }

    // ---------- to wear ----------

    /** A round banana on the head whose peel hangs down on all sides. */
    static void hat(Brush b, float t, Motion m) {
        int[] c = tones(m);
        float lean = 1.2f * m.swayX, back = 1.1f * m.swayZ + 0.25f * wave(t, 0.4f);
        b.skin(SMOOTH).dome(0, 8.02f, 0, 4.9f, 1.8f, c[DEEP], c[PEEL]);
        b.pipe(10, new float[]{0, 8, 0, 2.5f, 0, 11, 0, 2.45f, 0.5f + lean * 0.3f, 13.6f, back * 0.2f, 2.15f, 1.4f + lean * 0.7f, 15.7f, back * 0.6f, 1.55f, 2.3f + lean, 16.9f, back, 0.75f, 2.6f + lean, 17.2f, back, 0},
                c[FRUIT], c[FRUIT], mix(c[FRUIT], 0xFFFFFF, 0.4f), c[FRUIT], c[TIP]);
        for (int i = 0; i < 5; i++) {
            float swing = 0.45f * wave(t + i * 0.2f, 0.55f) + 1.6f * m.speed * Math.abs(wave(t + i * 0.1f, 1.1f)), long_ = i % 2 == 0 ? 0 : 1.1f;
            b.push().turnY(i * 72 + 36).size(2.1f, 1, 1);
            b.pipe(6, new float[]{0, 9, 1.5f, 1, 0, 11.4f, 2.7f, 1, 0, 12.1f + swing * 0.3f, 4.5f, 0.95f, 0, 10.5f + swing * 0.7f, 6.4f + swing * 0.3f, 0.85f, 0, 7.6f + swing + long_, 7.4f + swing * 0.5f, 0.62f, 0, 5.4f + swing * 1.3f + long_, 7.5f + swing * 0.7f, 0},
                    c[PEEL], c[PEEL], c[PEEL], c[DEEP], c[TIP]);
            // the soft inside, where the peel is turned over
            if (!b.rough) b.size(0.72f, 1, 1).pipe(6, new float[]{0, 11.7f, 2.4f, 0.75f, 0, 12.55f + swing * 0.3f, 4.4f, 0.8f, 0, 11.1f + swing * 0.7f, 6.55f + swing * 0.3f, 0.7f, 0, 8.4f + swing + long_, 7.6f + swing * 0.5f, 0}, c[LIGHT], c[LIGHT], c[LIGHT]);
            b.pop();
        }
        b.skin(GRAIN);
        for (int i = 0; i < 3; i++) Props.glint(b, sin(i * 120) * 3.4f, 11 + 2.4f * i, 3, 2.6f, t, i + 320, 0xFFFFFF);
    }

    /** A banana held in the mouth like a wide smile. Now and then somebody takes a bite. */
    static void smile(Brush b, float t, Motion m) {
        int[] c = tones(m);
        float p = fract(t * 0.17f), chew = p > 0.82f ? Math.abs(wave(t, 2.6f)) : 0;
        b.push().move(0, 1.5f - 0.25f * chew, 4.9f).turnZ(3 * wave(t, 0.35f)).size(0.68f + 0.03f * chew);
        banana(b, c);
        b.pop();
        Props.glint(b, 1.6f, 2, 6, 2.4f, t, 341, 0xFFFFFF);
    }

    /** A whole bunch on the back, with the purple blossom at its end. The faster its wearer is, the more it swings. */
    static void bunch(Brush b, float t, Motion m) {
        int[] c = tones(m);
        b.skin(WOOD);
        for (int s = -1; s <= 1; s += 2) b.box(s * 2.7f - 0.5f, -9, 1.95f, 1, 9.2f, 0.4f, c[LEAF]).box(s * 2.7f - 0.5f, 0, -2.4f, 1, 0.3f, 4.6f, c[LEAF]);
        b.push().move(0, 1, -4.6f).turnX(5 * m.swayZ + 5 * m.speed * wave(t, 1.1f)).turnZ(6 * m.swayX + 2 * wave(t, 0.3f));
        b.skin(WOOD).cube(0, -5.5f, 0, 1.3f, 14, 1.3f, c[STEM]).cube(0, 1.9f, 0, 1.7f, 0.8f, 1.7f, c[TIP]);
        int rows = b.rough ? 2 : 3;
        for (int row = 0; row < rows; row++) {
            int n = 5 - row % 2;
            b.skin(SMOOTH).cube(0, -1.2f - row * 3.7f, -0.3f, 2.6f, 0.9f, 2.4f, c[DEEP]);
            for (int i = 0; i < n; i++) {
                float a = 180 + (i - (n - 1) / 2f) * (n == 5 ? 40 : 46), hop = 2 * m.speed * wave(t + row * 0.2f + i * 0.13f, 1.4f);
                // from the stem outwards and up again
                b.push().move(0, -1.6f - row * 3.7f, 0).turnY(a - 90).turnZ(-6 + hop).move(3.6f, 0.7f, 0).size(0.6f - 0.04f * row);
                banana(b, c, false);
                b.pop();
            }
        }
        b.skin(SMOOTH).cube(0, -12.6f, 0, 2, 1.6f, 2, 0x9A3A62).cube(0, -13.8f, 0, 1.4f, 1.2f, 1.4f, 0x7A2A50).cube(0, -14.7f, 0, 0.7f, 0.8f, 0.7f, 0x5A1C3C);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(0, 1.4f, -0.2f).turnZ(s * -62).turnY(180);
            leaf(b, c, 8, 3.4f, 55 + 6 * wave(t + s, 0.4f), 40 + s, false);
            b.pop();
        }
        b.pop();
        Props.glint(b, 2.4f, -4, -9.4f, 2.6f, t, 361, 0xFFFFFF);
    }

    /** Two pairs of leaves that beat like wings. */
    static void wings(Brush b, float t, Motion m) {
        int[] c = tones(m);
        float beat = wave(m.beats, 1), wide = 14 * beat + 12 * m.air;
        b.skin(WOOD).cube(0, -3.6f, -2.7f, 3, 3.4f, 1.3f, c[STEM]).cube(0, -3.6f, -3.3f, 1.8f, 2.2f, 0.6f, c[TIP]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 1.1f, -2.6f, -3).size(s, 1, 1).turnY(-24 - wide).turnZ(-58 + 5 * beat);
            leaf(b, c, 17.5f, 7, 34 + 10 * beat, 60, !b.rough);
            b.pop().push().move(s * 1.1f, -4.4f, -3).size(s, 1, 1).turnY(-20 - wide * 0.8f).turnZ(-112 + 7 * beat);
            leaf(b, c, 12.5f, 5.4f, 26 + 9 * beat, 80, !b.rough);
            b.pop();
        }
        // small bananas grow where they begin
        for (int i = 0; i < 3; i++) {
            b.push().move(0, -6 - 0.3f * (i % 2), -3.6f).turnY(90 + (i - 1) * 46).move(-1.4f, 0, 0).size(0.36f);
            banana(b, c, false);
            b.pop();
        }
        if (!b.rough) for (int i = 0; i < 2; i++) {
            float p = fract(t * 0.23f + i * 0.5f);
            b.push().move(sin(i * 160 + 40) * 9, 4 - 24 * p, -6 - 3 * p).turnY(t * 60 + i * 90).turnZ(40 * wave(t + i, 0.6f)).size(Math.min(1, 6 * hill(p))).cube(0, 0, 0, 1.9f, 0.2f, 1, c[FRESH]).pop();
        }
        b.skin(GRAIN);
    }

    // ---------- buddies ----------

    private static final String[] OPEN = {"aB", "aa", "aa"};

    /** A banana with arms and legs. How far its peel is open shows how it feels. */
    static void pal(Brush b, float t, Motion m) {
        int[] c = tones(m);
        boolean asleep = m.mood == Motion.ASLEEP;
        int ink = m.style == 3 ? 0xFFF4D0 : 0x3A200C, limb = mix(c[DEEP], 0, 0.25f);
        float up = asleep ? 0.2f : 1.9f, jump = Feel.jump(m);
        float open = asleep || m.mood == Motion.SCARED ? 0 : m.mood == Motion.ANGRY ? 0.75f : Math.max(jump, 0.42f + 0.06f * wave(t, 0.5f));
        b.push();
        Feel.move(b, t, m, 3);
        for (int s = -1; s <= 1; s += 2) b.skin(SMOOTH).push().move(s, up + 0.4f, 0).turnX(asleep ? -90 : 1.3f * Mobs.step(t, m, s > 0 ? 0 : 1)).box(-0.35f, -1.8f, -0.35f, 0.7f, 1.8f, 0.7f, limb).box(-0.6f, -2.3f, -0.45f, 1.2f, 0.65f, 1.7f, c[TIP]).pop();
        b.move(0, up, 0).turnZ(asleep ? 7 : 3 * wave(t, 0.3f));
        for (int s = -1; s <= 1; s += 2) {
            // now and then it waves
            float hi = s > 0 && m.mood == Motion.CALM ? smooth(part(fract(t * 0.13f), 0.7f, 0.74f)) * (1 - smooth(part(fract(t * 0.13f), 0.9f, 0.94f))) : 0, lift = Math.max(jump, hi);
            b.push().move(s * 1.9f, 2.6f, 0).turnZ(s * lerp(26, 142 + 18 * hi * wave(t, 2.2f), lift)).box(-0.32f, -2.1f, -0.32f, 0.64f, 2.1f, 0.64f, limb).cube(0, -2.4f, 0, 1, 0xFFFFFF).pop();
        }
        // the lower half is still in its peel
        b.on(0, 0, 0, 2.7f, 0.8f, 2.5f, c[TIP]).on(0, 0.6f, 0, 3.4f, 1.2f, 3.1f, c[DEEP]).on(0, 1.6f, 0, 3.9f, 3.9f, 3.5f, c[PEEL]);
        if (!b.rough) for (int s = -1; s <= 1; s += 2) b.box(s * 1.86f - 0.1f, 1.7f, 0.9f, 0.2f, 3.7f, 0.5f, c[DEEP]).box(s * 0.95f - 0.15f, 0.9f, 1.62f, 0.3f, 0.9f, 0.15f, c[TIP]);
        b.push().move(0, 5.4f, 0).turnZ(-5).on(0, 0, 0, 2.9f, 1.9f, 2.6f, c[FRUIT]).turnZ(-7).on(0.1f, 1.7f, 0, 2.3f, 1.3f, 2.1f, c[FRUIT]).on(0.2f, 2.9f, 0, 1.3f, 0.55f, 1.2f, mix(c[FRUIT], 0, 0.12f)).pop();
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90 + 45).move(0, 5, 1.55f).turnX(lerp(-13, 118, open) + 4 * wave(t + i * 0.2f, 0.7f));
            b.box(-1.25f, 0, -0.25f, 2.5f, 1.9f, 0.45f, c[PEEL]).box(-1.05f, 0.1f, -0.36f, 2.1f, 1.7f, 0.2f, c[LIGHT]);
            b.move(0, 1.8f, 0).turnX(lerp(-16, 34, open)).box(-0.9f, 0, -0.25f, 1.8f, 1.5f, 0.42f, i % 2 == 0 ? c[PEEL] : c[DEEP]).box(-0.4f, 1.4f, -0.2f, 0.8f, 0.6f, 0.36f, c[TIP]).pop();
        }
        b.push().move(0, 0, 1.78f);
        Feel.eyes(b, t, m, 0.95f, 3.9f, 0, 0.36f, 17, ink, OPEN, ink, 0xFFFFFF);
        Feel.mouth(b, t, m, 2.35f, 0, 0.4f, ink);
        b.pop();
        m.wearHat(b, t, 8.6f, 0, 3.4f);
        b.pop();
        Props.glint(b, 2, up + 7, 1.8f, 2.4f, t, 381, 0xFFFFFF);
        Feel.show(b, t, m, up + 9.4f);
        b.skin(GRAIN);
    }

    /** Fur, light fur, face. */
    private static final int[][] FURS = {{0x8A5A34, 0xA8744A, 0xF2C9A0}, {0xE0A040, 0xF2C068, 0xFFE6C4}, {0xF2EDE4, 0xFFFFFF, 0xF0B8A8}, {0x3A3C46, 0x565964, 0x8E8078}, {0x4F86D8, 0x7CACF0, 0xF2D0B8}};

    /** It holds a banana and eats it bit by bit. */
    static void monkey(Brush b, float t, Motion m) {
        int[] fur = m.style < FURS.length ? FURS[m.style] : new int[]{m.color, mix(m.color, 0xFFFFFF, 0.3f), 0xFFE0C0};
        boolean asleep = m.mood == Motion.ASLEEP;
        int main = Mobs.hot(m, fur[0]), light = Mobs.hot(m, fur[1]), deep = mix(fur[0], 0, 0.28f);
        float up = asleep ? 0.2f : 1.7f, jump = Feel.jump(m), bite = asleep ? 0 : part(fract(t * 0.16f), 0.5f, 0.95f), chew = m.mood == Motion.CALM && bite > 0 && bite < 1 ? Math.abs(wave(t, 2.4f)) : 0;
        b.push();
        Feel.move(b, t, m, 3.4f);
        b.skin(FUR);
        for (int s = -1; s <= 1; s += 2) b.push().move(s * 1.05f, up + 0.6f, 0).turnX(asleep ? -90 : 1.2f * Mobs.step(t, m, s > 0 ? 0 : 1)).box(-0.55f, -1.8f, -0.55f, 1.1f, 1.8f, 1.1f, deep).box(-0.65f, -2.25f, -0.5f, 1.3f, 0.6f, 1.9f, fur[2]).pop();
        // the tail curls up behind it
        b.push().move(0, up + 0.9f, -1.4f).turnY(12 * wave(t, 0.5f));
        for (int i = 0; i < (b.rough ? 3 : 6); i++) b.turnX(i == 0 ? -118 : 34 + 5 * wave(t + i * 0.1f, 0.6f)).box(-0.35f, 0, -0.35f, 0.7f, b.rough ? 2.6f : 1.5f, 0.7f, i % 2 == 0 ? main : deep).move(0, b.rough ? 2.4f : 1.35f, 0);
        b.pop();
        b.on(0, up, 0, 3.4f, 3.4f, 2.7f, main).on(0, up + 0.3f, 1.3f, 2.2f, 2.4f, 0.25f, fur[2]);
        // one arm waves when it is happy, the other one holds the banana
        b.push().move(-1.9f, up + 2.9f, 0).turnZ(-lerp(18, 150, jump)).turnX(1.2f * Mobs.step(t, m, 0.5f)).box(-0.5f, -2.9f, -0.5f, 1, 3, 1, main).box(-0.55f, -3.5f, -0.55f, 1.1f, 0.7f, 1.1f, fur[2]).pop();
        b.push().move(1.9f, up + 2.8f, 0.2f).turnX(asleep ? -20 : lerp(-56 - 14 * chew, -160, jump)).turnZ(asleep ? 10 : 16 - 22 * chew).box(-0.5f, -2.9f, -0.5f, 1, 3, 1, main).box(-0.55f, -3.5f, -0.55f, 1.1f, 0.7f, 1.1f, fur[2]);
        snack(b.move(0, -3.2f, 0.3f).turnX(90), bite);
        b.pop().skin(FUR);
        b.push().move(0, up + 3.2f, 0.2f).turnZ(asleep ? 8 : 4 * wave(t, 0.35f)).turnY(9 * wave(t, 0.21f));
        b.on(0, 0, 0, 4.6f, 4.1f, 3.9f, main).on(0, 4, 0.2f, 3.2f, 0.5f, 2.6f, light).on(0, 4.4f, 0.5f, 1, 0.7f, 1, light);
        for (int s = -1; s <= 1; s += 2) b.cube(s * 2.75f, 2.2f, -0.1f, 1.3f, 1.8f, 0.8f, main).cube(s * 2.85f, 2.2f, 0.36f, 0.8f, 1.1f, 0.2f, fur[2]);
        b.skin(SMOOTH).box(-1.75f, 1.6f, 1.9f, 3.5f, 1.7f, 0.25f, fur[2]).box(-1.4f, 0.2f - 0.2f * chew, 1.9f, 2.8f, 1.6f + 0.2f * chew, 0.95f, fur[2]);
        if (!b.rough) b.box(-0.35f, 1.5f, 2.8f, 0.25f, 0.25f, 0.1f, deep).box(0.1f, 1.5f, 2.8f, 0.25f, 0.25f, 0.1f, deep);
        Feel.eyes(b, t, m, 0.95f, 2.6f, 2.18f, 0.33f, 23, Mobs.INK, OPEN, Mobs.INK, 0xFFFFFF);
        Feel.mouth(b, t, m, 0.85f, 2.88f, 0.34f, Mobs.INK);
        m.wearHat(b, t, 4.5f, 0.1f, 4.4f);
        b.pop().pop();
        Feel.show(b, t, m, up + 8.6f);
        b.skin(GRAIN);
    }

    /** An open banana in a hand, from below. eaten: 0 = all of it is there, 1 = nothing. */
    private static void snack(Brush b, float eaten) {
        int[] c = TONES[0];
        b.skin(SMOOTH).on(0, -1.2f, 0, 1.2f, 2.4f, 1.2f, c[PEEL]).on(0, -1.6f, 0, 0.7f, 0.5f, 0.7f, c[TIP]);
        float left = 2.6f * (1 - eaten);
        if (left > 0.15f) b.on(0, 1.1f, 0, 0.95f, left, 0.95f, c[FRUIT]);
        for (int i = 0; i < 4; i++) b.push().turnY(i * 90).move(0, 1.1f, 0.5f).turnX(128).box(-0.45f, 0, -0.1f, 0.9f, 1.6f, 0.2f, i % 2 == 0 ? c[PEEL] : c[DEEP]).pop();
    }

    // ---------- around the player ----------

    /** Banana plants grow around the player, and bananas dance between them. */
    static void jungle(Brush b, float t, Motion m) {
        int[] c = tones(m);
        for (int i = 0; i < 3; i++) {
            AuraKit.at(b, i * 120 + 60, 0, 18.5f);
            plant(b, t + i * 1.7f, c, 20 + 2.5f * i, i);
            b.pop();
        }
        int n = b.rough ? 4 : 7;
        for (int i = 0; i < n; i++) {
            float p = i / (float) n, a = 360 * p + t * 42, y = 13 + 7 * wave(t + p * 6, 0.22f) + 5 * (i % 3);
            AuraKit.at(b, a, y, 14.5f + 1.5f * wave(t + i, 0.3f)).turnY(t * 90 + i * 40).turnZ(25 * wave(t + i * 0.3f, 0.5f)).size(0.5f + 0.08f * (i % 3));
            banana(b, c, false);
            b.pop();
        }
        // leaves sail down, and some peels lie around
        if (!b.rough) for (int i = 0; i < 6; i++) {
            float p = fract(t * 0.13f + i / 6f), a = i * 137 + 50 * p;
            b.push().move(sin(a) * 16, 30 * (1 - p), cos(a) * 16).turnY(t * 70 + i * 60).turnZ(38 * wave(t + i, 0.5f)).size(Math.min(1, 7 * Math.min(p, 1 - p))).cube(0, 0, 0, 3, 0.25f, 1.5f, i % 2 == 0 ? c[LEAF] : c[FRESH]).pop();
        }
        for (int i = 0; i < (b.rough ? 1 : 3); i++) {
            AuraKit.at(b, i * 120, 0, 16).turnY(i * 50);
            peel(b, c, false);
            b.pop();
        }
        AuraKit.pool(b, 21, c[PEEL], 0.24f);
    }

    /** The trunk, five long leaves that hang over, and a small bunch on the side to the outside. */
    private static void plant(Brush b, float t, int[] c, float high, int seed) {
        float sway = 2.5f * wave(t, 0.24f);
        b.push().turnZ(sway * 0.4f).skin(WOOD);
        int n = b.rough ? 1 : 3;
        for (int i = 0; i < n; i++) b.on(0, i * high / n, 0, 3 - 1.2f * i / n, high / n - 0.4f, 3 - 1.2f * i / n, 0xA08A48).on(0, (i + 1) * high / n - 0.5f, 0, 3.3f - 1.2f * i / n, 0.6f, 3.3f - 1.2f * i / n, 0x74622E);
        b.move(0, high, 0).turnZ(sway);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90 + seed * 31).turnX(-24 - 6 * (i % 2) + 2 * wave(t + i * 0.3f, 0.4f));
            leaf(b, c, 12.5f + 2 * rnd(seed + i), 4.6f, 105, 0, false);
            b.pop();
        }
        for (int i = 0; i < 2; i++) {
            b.push().move(0, -2.4f - i, 0).turnY(i * 180 + 30).move(2.6f, 0, 0).size(0.45f);
            banana(b, c, false);
            b.pop();
        }
        b.pop().skin(GRAIN);
    }

    /** Peels fly over the shoulder and lie on the way, in between whole bananas that rock to and fro. */
    static void peels(Brush b, float t, Motion m, float life) {
        int[] c = tones(m);
        Way w = new Way(b, t, m, life, 11);
        w.every(0.8f, true, (n, p) -> {
            float s = p * life, side = Way.side(n), fly = part(s, 0, 0.42f), size = Math.min(1, s * 8) * (1 - smooth(part(p, 0.84f, 1)));
            if (size < 0.03f) return;
            float x = side * (1.5f + 4.5f * rnd(n * 3)) * out(fly), y = 9 * hill(fly) + 1.4f * hill(part(s, 0.42f, 0.62f));
            b.push().move(x, y, 0).turnY(n * 77 + 260 * (1 - fly));
            if (n % 3 == 1) {
                b.move(0, 1.7f, 0).turnZ(300 * (1 - fly) + 26 * wave(s, 1.1f) * (1 - part(s, 0.4f, 1.8f))).size(0.62f * size);
                banana(b, c, false);
            } else {
                b.turnX(200 * (1 - fly)).size(0.72f * size);
                peel(b, c, false);
            }
            b.pop();
            Props.glint(b, x, y + 3, 0, 3.4f * size, t * 1.3f, n % 50 + 400, 0xFFFFFF);
        });
    }

    // ---------- the finisher ----------

    private static final String[] LOOK = {".aaa.", "aaaBB", "aaaBB", "aaaaa", "aaaaa", ".aaa."}, SPARK = {"..a..", "..a..", "aaaaa", "..a..", "..a.."};

    /** A peel slides under the feet, its victim makes a somersault, and a giant banana lands on top and grins. */
    static void slip(Brush b, float t, Motion m) {
        int[] c = tones(m);
        float bang = 1.42f, age = t - bang, slide = out(part(t, 0, 0.3f)), trip = part(t, 0.32f, 1.08f), gone = in(part(t, 2.95f, 3.35f));
        if (age < 0) {
            // the peel shoots away again when somebody stands on it
            float away = in(part(t, 0.34f, 0.8f));
            b.push().move(0, 0, 46 * (1 - slide) + 60 * away).turnY(500 * slide + 500 * away).size(2.1f * (1 - away));
            peel(b, c);
            b.pop();
            float high = 34 * hill(trip), kick = trip > 0 && trip < 1 ? 60 * wave(t, 3) : 0;
            b.push().move(0, high + 3 * smooth(part(trip, 0.8f, 1)), 0).move(0, 14, 0).turnX(-450 * smooth(trip)).move(0, -14, 0);
            Stage.doll(b, 0xCDEBFF, 0.85f, trip > 0 ? 130 + 30 * wave(t, 3) : 8, trip > 0 ? 130 - 30 * wave(t, 3) : 8, kick, trip > 0);
            b.pop();
            Scene.puffs(b, t - 0.32f, 6, 14, 6, 4, 510, 0xFFFFFF, c[LIGHT]);
            Scene.puffs(b, t - 1.06f, 8, 20, 6, 5, 540, 0xFFFFFF, 0xD8D8D0);
            Scene.shadow(b, 30, 0.6f * part(t, 0.85f, bang));
        }
        float fall = in(part(t, 0.98f, bang));
        if (fall > 0 && gone < 1) {
            // it lands like a smile and rocks until it is still
            float calm = 1 - part(age, 0.1f, 1.3f), rock = age > 0 ? 17 * calm * sin(age * 560) : 40 * (1 - fall), press = age > 0 ? 0.22f * hill(part(age, 0, 0.2f)) : 0, size = 6.6f * (1 - gone);
            b.push().move(0, 150 * (1 - fall) + 1.15f * size * 2.35f, 0).turnZ(rock).size(size * (1 + press * 0.5f), size * (1 - press), size);
            banana(b, c);
            b.pop();
            float eyes = back(part(age, 0.35f, 0.65f)) * (1 - gone);
            if (eyes > 0.02f) for (int s = -1; s <= 1; s += 2) {
                float shut = fract(t * 0.9f) > 0.93f ? 0.15f : 1;
                b.push().move(s * 11, 42 + 1.5f * wave(t, 0.8f), 2).turnZ(rock * 0.4f).size(eyes, eyes * shut, eyes).skin(SMOOTH).pixels(LOOK, -5, -6, -1, 2, 2.4f, 0x2A1B0C, 0xFFFFFF).pop();
            }
        }
        if (age > 0) {
            Scene.flash(b, age, 10, 90, c[LIGHT]);
            Scene.wave(b, age / 0.55f, 72, 4, c[PEEL]);
            Scene.puffs(b, age, 14, 42, 10, 8, 570, 0xFFFFFF, c[LIGHT]);
            for (int k = 0; k < 2; k++) {
                int go = k;
                Scene.toss(b, age - k * 0.22f, 1.75f - 0.2f * k, k == 0 ? 12 : 9, 58, 92, 600 + k * 50, (i, since) -> {
                    b.move(0, 2.2f, 0).turnZ(i * 50 + since * 460).turnX(since * 200 * (go * 2 - 1));
                    if (i % 4 == 3) peel(b.size(1.15f), c);
                    else banana(b.size(0.95f + 0.2f * (i % 3)), c, false);
                });
            }
            Scene.pieces(b, age, 1.2f, 14, 50, 70, 2.8f, 690, c[LEAF], c[FRESH], c[FRUIT]);
            // stars for a good landing
            for (int i = 0; i < 6; i++) {
                float p = part(age, 0.05f * i, 0.55f + 0.05f * i);
                if (p <= 0 || p >= 1) continue;
                b.push().move(sin(i * 60 + 20) * 44 * out(p), 16 + 34 * out(p) * rnd(i + 2, 0.6f, 1), cos(i * 60 + 20) * 20 * out(p)).turnZ(120 * p + i * 20).size(1.5f * hill(p)).bright(true).pixels(SPARK, -2.5f, -2.5f, 0, 1, 0.8f, c[LIGHT]).bright(false).pop();
            }
        }
        b.skin(GRAIN);
    }
}
