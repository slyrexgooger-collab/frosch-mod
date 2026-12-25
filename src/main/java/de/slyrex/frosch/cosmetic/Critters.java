package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Mobs.*;

/** More block-shaped creatures as buddies, see {@link Mobs}. */
final class Critters {
    private Critters() {
    }

    /** Puts everything from here on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.buddy("parrot", "Parrot", Critters::parrot).style("Scarlet", 0xE0403A, 0x3A78D8).style("Ocean", 0x3A7CE0, 0xFFC83C).style("Leaf", 0x5CC24A, 0xE04A3A).style("Sunny", 0xFFD23E, 0xFF9A2E)
                .style("Stone", 0xA0A6B0, 0xE04A44).style("Cockatoo", 0xFAF8F2, 0xFFD84A).style("Blossom", 0xF58AA4, 0xA8B0BC).style("Lagoon", 0x3CC8C8, 0xF2C84A).fresh();
        Wardrobe.buddy("armadillo", "Armadillo", Critters::armadillo).style("Clay", 0xC98A6A, 0xF0D0B0).style("Sand", 0xDCC08A, 0xF6E6C6).style("Slate", 0x7C8698, 0xC8CED8).style("Moss", 0x7C9A5C, 0xD8DCB0)
                .style("Rose", 0xE58AA0, 0xFFDCE0).style("Gold", 0xFFC93A, 0xFFF0B8).style("Theme", 0x4ADE80, 0xF0F0F0).fresh();
        Wardrobe.buddy("chicken", "Chicken", Critters::chicken).style("White", 0xF8F6F0, 0xE0484E).style("Ginger", 0xC87A3C, 0x6A3A20).style("Frost", 0xBCD0E4, 0x7A94B4).style("Black", 0x3C3A46, 0xE0484E)
                .style("Speckled", 0xE8E0D0, 0x5A5048).style("Chick", 0xFFDC5A, 0xF29A34).style("Egg rider", 0xF8F6F0, 0xF2DDBE).style("Easter egg", 0xFFDC5A, 0xF28AB8).fresh();
        Wardrobe.buddy("pig", "Pig", Critters::pig).style("Pink", 0xF5A3AE).style("Ginger", 0xC87E52, 0x7A4830).style("Woolly", 0xDCC6A8, 0x9A7C5C).style("Saddle", 0xF5A3AE, 0x9A5A32).style("Carrot", 0xF5A3AE, 0xF28A2E)
                .style("Flying", 0xF9BAC4, 0xFFFFFF).style("Spotted", 0xF3B4B8, 0x4A4048).style("Muddy", 0xF5A3AE, 0x6E4A32).style("Piggy bank", 0xFFCB45, 0xB57A1C).fresh();
        Wardrobe.buddy("wither", "Hydra", Critters::hydra).style("Moss", 0x6FAE5A, 0xE8DC9A).style("Ember", 0xD85A3A, 0xFFC86A).style("Frost", 0x8CC8E8, 0xFFFFFF).style("Royal", 0x8A5AC8, 0xFFD25A)
                .style("Armored", 0x5A8AD8, 0xD8E4F4).style("Three colors", 0xF06A6A, 0x6AA8F0).style("Theme", 0x4ADE80, 0xF4F0D8).fresh();
        Wardrobe.buddy("sniffer", "Garden tapir", Critters::tapir).style("Sprout", 0x6A7486, 0x74C45E).style("Tulips", 0x6A7486, 0xF05A6A).style("Sunflower", 0x7A6A5E, 0xFFC93A).style("Mushrooms", 0x5E5A6E, 0xE0484E)
                .style("Berries", 0x566A62, 0x7A5AD8).style("Cactus", 0xA88E6A, 0x4E9A4A).style("Cherry tree", 0x6E6276, 0xFFB4D0).fresh();
        Wardrobe.buddy("rabbit", "Rabbit", Critters::rabbit).style("Brown", 0xA8794E, 0xF0E0C8).style("White", 0xF8F6F4, 0xF4A8B4).style("Black", 0x3E3A46, 0x8A8494).style("Gold", 0xEDB95A, 0xFFF2D0).style("Pepper", 0x9A9690, 0xE4E0DA)
                .style("Patches", 0xF8F6F4, 0x5A4A44).style("Magpie", 0x34323C, 0xFFFFFF).style("Lop ears", 0xD8BE9C, 0xFFF4E4).style("Scarf", 0xC8CCD4, 0x4ADE80).fresh();
        Wardrobe.buddy("blaze", "Ember", Critters::ember).style("Fire", 0xFF8A1E, 0x3A3036).style("Blue fire", 0x25BEDC, 0x2C3444).style("Green fire", 0x4AD338, 0x2E3A30).style("Wind", 0xD8F4F4, 0x7C94A8)
                .style("Violet fire", 0xB46AF0, 0x362C48).style("Theme", 0x4ADE80, 0x34343E).fresh();
        Wardrobe.buddy("villager", "Gnome", Critters::gnome).style("Gardener", 0xD84A44, 0x4F8AC8).style("Reader", 0x3F7A5C, 0xE8DCC0).style("Baker", 0xFFFFFF, 0xE8B878).style("Smith", 0x6A5A50, 0xB8C0CA).style("Wizard", 0x5A48B8, 0xFFD25A)
                .style("Miner", 0xF2B43A, 0x5A6A7C).style("Traveler", 0x3E86B8, 0xE8923A).style("Winter", 0xC83C44, 0xFFFFFF).fresh();
    }

    // ---------- the parrot ----------

    /** Body, belly, wing, tips and tail, crest, beak. */
    private static final int[][] PARROTS = {{0xE8463F, 0xF47062, 0xFFC93A, 0x3A78D8, 0xC8302E, 0x3E383E}, {0x3F84EC, 0xFFCB45, 0x2F68CC, 0x214C9C, 0x72ACF6, 0x34323C}, {0x64CC50, 0xA8E886, 0x46A640, 0xE04A3A, 0xFFD84A, 0xF0A04A},
            {0xFFD84A, 0xFFAA3E, 0xF4AE32, 0x4FB85A, 0xFFEE9C, 0x4E3E38}, {0xAEB4BE, 0xD4D8DE, 0x8A909B, 0xE04A44, 0xC6CCD4, 0x3A3840}, {0xFFFDF8, 0xFFFFFF, 0xEEEAE0, 0xDCD6C8, 0xFFD84A, 0x504C56},
            {0xF7929E, 0xFFC8D2, 0xB4BCC8, 0x969EAC, 0xFFE6EA, 0xEADFCE}, {0x46D2D0, 0xB4F4E6, 0x2FA4B0, 0xF2C84A, 0x8CEEE6, 0x3E3E48}};

    /** A parrot with a crest. Now and then it dances and sings. */
    static void parrot(Brush b, float t, Motion m) {
        int[] c = m.palette(PARROTS);
        int body = hot(m, c[0]), belly = c[1], wing = c[2], tip = c[3], beak = c[5];
        boolean asleep = m.mood == Motion.ASLEEP;
        float p = fract(t / 10), dance = m.mood == Motion.CALM ? smooth(part(p, 0.55f, 0.6f) * (1 - part(p, 0.9f, 0.95f))) : 0;
        float beat = wave(t, 1.6f), flap = Math.max(m.mood == Motion.HAPPY ? 62 * Feel.jump(m) : 0, 26 * dance * Math.abs(beat));
        b.push();
        Feel.move(b, t, m, 2.6f);
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) leg(b, k * 0.85f, 1.1f, 0, 0.6f, 1.1f, step(t, m, k > 0 ? 0 : 0.5f), beak, beak);
        b.move(0, 0.5f * dance * Math.abs(beat), 0).turnZ(11 * dance * beat).skin(FUR);
        b.push().move(0, 1.4f, -1.4f).turnX(28 + 5 * m.swayZ);
        for (int k = -1; k <= 1; k++) if (k == 0 || !b.rough) b.push().turnY(k * 13).box(-0.45f, k == 0 ? -0.1f : -0.25f, k == 0 ? -4 : -3.2f, 0.9f, 0.4f, k == 0 ? 4 : 3.2f, k == 0 ? tip : body).pop();
        b.pop();
        b.on(0, 0.9f, -0.1f, 3.7f, 3.3f, 3.3f, body);
        b.on(0, 1.1f, 1.45f, 2.7f, 2.8f, 0.5f, belly);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.85f, 3.9f, -0.1f).turnZ(k * (6 + flap + 3 * wave(t, 0.4f)));
            b.box(k > 0 ? 0 : -0.7f, -1.5f, -1.4f, 0.7f, 1.6f, 2.8f, body);
            b.box(k > 0 ? 0.05f : -0.65f, -2.5f, -1.6f, 0.6f, 1.1f, 2.7f, wing);
            if (!b.rough) b.box(k > 0 ? 0.1f : -0.6f, -3.3f, -1.9f, 0.5f, 0.9f, 2.2f, tip);
            b.pop();
        }
        b.push().move(0, 4, 0.2f).turnZ(-16 * dance * beat + (asleep ? 0 : 6 * wave(t, 0.17f))).turnX(asleep ? 14 : 8 * dance * wave(t, 3.2f));
        b.on(0, 0, 0, 4.7f, 3.7f, 4, body);
        if (!b.rough) b.on(0, 3.6f, 0, 3.8f, 0.4f, 3.2f, mix(body, 0xFFFFFF, 0.22f));
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) b.box(k * 1.45f - 0.8f, 0.9f, 1.95f, 1.6f, 2.1f, 0.1f, m.style == 4 || m.style == 5 ? 0xE4E8EE : 0xFFF8F0);
        b.on(0, 0.85f, 2.35f, 1.35f, 1.35f, 1.1f, beak);
        b.on(0, 0.4f, 2.75f, 0.9f, 0.7f, 0.75f, shade(beak, 0.8f));
        float open = m.mood == Motion.ANGRY || dance > 0.4f ? 0.3f * Math.max(0, wave(t, 1.6f)) : 0;
        if (!b.rough) b.on(0, 0.35f - open, 2.2f, 1.1f, 0.6f, 0.7f, shade(beak, 0.7f));
        eyes(b, t, m, 1.5f, 2, 2.05f, 0.31f, 131, 0xFFFFFF, m.style == 4 ? 0xF0D060 : 0x9A6A3A);
        b.skin(FUR);
        // the crest stands up when it is excited
        float up = asleep ? 62 : 34 - 34 * Math.max(dance, m.mood == Motion.CALM ? 0 : 1);
        if (m.hat == null) for (int i = 0; i < (b.rough ? 1 : 3); i++) {
            b.push().move(0, 3.7f, 1.1f - i * 0.9f).turnX(-up - 14 * i).taper(0, 0, 0, 1.1f - i * 0.15f, 0.7f, 2.3f - i * 0.3f, 0.5f, 0.4f, i == 1 ? mix(c[4], 0xFFFFFF, 0.25f) : c[4]);
            b.pop();
        }
        m.wearHat(b, t, 3.95f, 0, 4.7f);
        b.pop();
        if (dance > 0.1f && !b.rough) for (int i = 0; i < 2; i++) {
            float q = fract(t * 0.7f + i * 0.5f), old = b.fade((2 - 2 * q) * dance * 2);
            b.pic(NOTE, (i == 0 ? 2.4f : -3.8f) + q, 5 + 3.4f * q, 1.2f, 1.5f, 1.5f, i == 0 ? tip : c[4]);
            b.unfade(old);
        }
        b.pop();
        Feel.show(b, t, m, asleep ? 8 : 9);
        b.skin(GRAIN);
    }

    // ---------- the armadillo ----------

    /** Upper edge of the shell, plates, grooves, skin. */
    private static final int[][] SHELLS = {{0xE09A74, 0xC47A58, 0x7E4632, 0xF8DEC4}, {0xF2D592, 0xDAB66E, 0x94703C, 0xFCF0D6}, {0x9CA8BC, 0x74809A, 0x444C60, 0xE0E4EA}, {0x9CC070, 0x74984E, 0x445C30, 0xEAECC8}, {0xF8A4B8, 0xE27C98, 0x9C4866, 0xFFEAEC},
            {0xFFE27A, 0xFFC93A, 0xC08A24, 0xFFF2C4}};
    private static final String[] PLATES = {"a.a.a.a.", ".a.a.a.a", "a.a.a.a."};

    /** An armadillo in a shell of bands. Asleep or scared it is a ball and only the face looks out. */
    static void armadillo(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7);
        int[] c = style == 6 ? new int[]{mix(m.color, 0xFFFFFF, 0.3f), m.color, shade(m.color, 0.66f), 0xF0EEE8} : SHELLS[style];
        int top = hot(m, c[0]), plate = hot(m, c[1]), groove = c[2], skin = c[3];
        boolean asleep = m.mood == Motion.ASLEEP;
        b.push();
        Feel.move(b, t, m, 2.4f);
        if (asleep || m.mood == Motion.SCARED) {
            float in = back(m.moodFor * 3.5f);
            b.move(0, 0.1f, 0).size(0.75f + 0.25f * in).turnZ(asleep ? 5 * wave(t, 0.1f) : 0).skin(SMOOTH);
            b.on(0, 0, -0.2f, 3.6f, 5.4f, 3.8f, plate).on(0, 0.7f, -0.2f, 3.4f, 4, 5.4f, top);
            for (int i = 0; i < 4; i++) b.on(-1.95f + i * 1.3f, 0.45f - (i % 2) * 0.1f, -0.2f, 1.24f, 4.5f, 4.7f, i % 2 == 0 ? plate : groove);
            b.on(0, 1.1f, -0.2f, 5.7f, 3.1f, 3.4f, plate).on(0, 5.3f, -0.2f, 2.6f, 0.35f, 2.6f, top);
            // the face in the gap
            b.on(0, 0.9f, 2, 3.7f, 2.7f, 1.2f, groove).on(0, 1.05f, 2.2f, 3.3f, 2.3f, 1, skin).on(0, 1.15f, 3, 1.2f, 0.8f, 0.7f, mix(skin, 0xF0A0A8, 0.3f));
            Feel.eyes(b, t, m, 1, 2.6f, 2.72f, 0.24f, 141);
            for (int k = -1; k <= 1; k += 2) b.box(k * 1.2f - 0.4f, 0.55f, 2.2f, 0.8f, 0.6f, 0.9f, skin);
            m.wearHat(b, t, 5.5f, -0.2f, 4.2f);
            b.pop();
            Feel.show(b, t, m, 6.6f);
            b.skin(GRAIN);
            return;
        }
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) leg(b, k * 1.4f, 1.4f, f == 0 ? 1 : -2, 1.1f, 1.4f, step(t, m, (k > 0 ? 0 : 0.5f) + f * 0.5f), skin, shade(skin, 0.8f));
        b.push().move(0, 1.9f, -3).turnY(12 * wave(t, 0.45f)).turnX(-14);
        for (int i = 0; i < 3; i++) b.box(-0.6f + i * 0.14f, -0.6f + i * 0.14f, -1.1f - i, 1.2f - i * 0.28f, 1.2f - i * 0.28f, 1.1f, i % 2 == 0 ? plate : top);
        b.pop();
        // two big plates and the bands between them, which move a little when it walks
        b.on(0, 1, -0.5f, 4.3f, 3.6f, 5, groove).on(0, 4.5f, -0.5f, 3.2f, 0.5f, 3.6f, groove);
        for (int i = 0; i < 3; i++) {
            float wide = 5 + 0.1f * wave(t + i * 0.12f, 0.9f) * walk(m);
            b.on(0, 1.05f, 0.58f - i * 0.98f, wide, b.rough ? 4.1f : 3.5f, 0.7f, i % 2 == 0 ? top : plate);
            if (!b.rough) b.on(0, 4.5f, 0.58f - i * 0.98f, 3.7f, 0.75f, 0.7f, i % 2 == 0 ? top : plate);
        }
        b.on(0, 1.15f, 1.75f, 4.8f, 3.2f, 1.2f, plate).on(0, 4.3f, 1.65f, 3.4f, 0.5f, 1, top);
        b.on(0, 1.15f, -2.7f, 4.8f, 3.2f, 1.2f, plate);
        if (!b.rough) b.on(0, 4.3f, -2.6f, 3.4f, 0.5f, 1, top).on(0, 1.4f, -3.4f, 3.8f, 2.3f, 0.5f, plate);
        if (!b.rough) for (int k = -1; k <= 1; k += 2) b.push().turnY(k * 90).pixels(PLATES, k > 0 ? -2.3f : 1.2f, 2.1f, 2.42f, 0.14f, 0, groove).pop();
        b.push().move(0, 1.2f, 2.5f).turnX(5 * wave(t, 0.27f)).turnZ(5 * wave(t, 0.16f));
        b.on(0, 0, 0.8f, 3.9f, 3.1f, 2.8f, skin);
        b.on(0, 2.6f, 0.7f, 4.1f, 0.8f, 2.6f, plate).on(0, 3.35f, 0.6f, 3.1f, 0.35f, 2, top);
        b.on(0, 0.15f, 2.6f, 1.7f, 1.2f, 1, mix(skin, 0xFFFFFF, 0.12f)).on(0, 0.2f, 3.4f, 1.2f, 0.95f, 1, mix(skin, 0xFFFFFF, 0.12f));
        if (!b.rough) b.on(0, 0.65f, 3.95f, 0.8f, 0.55f, 0.3f, 0xD8707C);
        for (int k = -1; k <= 1; k += 2) {
            boolean hat = m.hat != null;
            b.push().move(k * (hat ? 1.8f : 1.35f), hat ? 2.3f : 3, 0.2f).turnZ(-k * ((hat ? 66 : 14) + 8 * hill(part(fract(t * 0.23f + k * 0.2f), 0.88f, 1)))).turnX(-10);
            b.on(0, 0, 0, 1.1f, 1.5f, 0.6f, skin);
            if (!b.rough) b.on(0, 0.25f, 0.28f, 0.6f, 0.9f, 0.12f, 0xF0A0A0);
            b.pop();
        }
        eyes(b, t, m, 1.25f, 1.75f, 2.22f, 0.29f, 141, skin, 0x9A6A4A);
        cheeks(b, m, 1.55f, 0.6f, 2.2f, 0.24f, 0xF2A098);
        m.wearHat(b, t, 3.65f, 0.3f, 3.6f);
        b.pop().pop();
        Feel.show(b, t, m, 7);
        b.skin(GRAIN);
    }

    // ---------- the chicken ----------

    private static final int[][] HENS = {{0xFFFFFF, 0xF6F3EC, 0xDAD4C8}, {0xE09A58, 0xC87A3C, 0x86492A}, {0xE4EEF8, 0xBCD0E4, 0x8AA4C2}, {0x5A5868, 0x42404E, 0x2C2A36}, {0xFFFAEE, 0xEAE2D2, 0xB8AC9A}, {0xFFEE94, 0xFFDC5A, 0xE8B436}, {0xFFFFFF, 0xF6F3EC, 0xDAD4C8}, {0xFFEE94, 0xFFDC5A, 0xE8B436}};
    private static final String[] FLECKS = {".a...a..", "...a...a", "a....a..", "..a...a."}, ZIGZAG = {"a...a...a...a...", ".a.a.a.a.a.a.a.a", "..a...a...a...a."};

    /** A hen with a comb, a chick, or one of them on an egg that wobbles under its feet. */
    static void chicken(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 8);
        int[] c = HENS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2], orange = 0xF29A34, red = 0xE0484E;
        boolean asleep = m.mood == Motion.ASLEEP, chick = style == 5 || style == 7, rides = style > 5;
        float wobble = rides ? 5 * wave(t, 0.55f) : 0, down = asleep ? 1.3f : 0;
        b.push();
        Feel.move(b, t, m, 2.4f);
        if (rides) {
            egg(b, wobble, style == 7);
            b.move(-0.03f * wobble, 3.35f, 0).turnZ(-0.4f * wobble).size(0.78f);
        }
        if (chick) b.size(rides ? 0.95f : 0.9f);
        b.skin(SMOOTH);
        if (!asleep) for (int k = -1; k <= 1; k += 2) {
            float swing = rides ? 16 * wave(t + k * 0.25f, 1.1f) : step(t, m, k > 0 ? 0 : 0.5f);
            b.push().move(k * 0.95f, 1.6f, 0).turnX(swing).on(0, -1.6f, 0, 0.45f, 1.7f, 0.45f, orange).on(0, -1.6f, 0.4f, 1.3f, 0.35f, 1.3f, orange).pop();
        }
        b.move(0, -down, 0).skin(FUR);
        b.on(0, 1.4f, -0.3f, 4.2f, 3, 4.2f, mid);
        if (!b.rough) b.on(0, 1.2f, -0.3f, 3.4f, 0.4f, 3.4f, dark);
        b.on(0, 1.9f, 1.7f, 3.4f, 2.2f, 0.5f, light);
        b.push().move(0, 3.6f, -2.2f).turnX(34 + 5 * wave(t, 0.7f));
        if (chick) b.on(0, -0.8f, 0, 1.3f, 1.2f, 1, mid);
        else for (int k = -1; k <= 1; k++) if (k == 0 || !b.rough) b.push().turnZ(k * 17).on(k * 0.8f, -0.8f, k == 0 ? -0.1f : 0.1f, 1, k == 0 ? 2.6f : 2.1f, 1.1f, k == 0 ? dark : mid).pop();
        b.pop();
        float flap = 4 + 3 * wave(t, 0.5f) + 58 * Feel.jump(m) + (m.mood == Motion.ANGRY ? 24 + 20 * wave(t, 5) : 0) + (rides ? 9 + 9 * wave(t, 1.1f) : 0) + 24 * m.air * Math.abs(wave(t, 5));
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 2.05f, 4, -0.3f).turnZ(k * flap);
            b.box(k > 0 ? 0 : -0.7f, -2, -1.4f, 0.7f, 2.1f, 2.8f, light);
            if (!b.rough) b.box(k > 0 ? 0.05f : -0.6f, -2.5f, -1.6f, 0.55f, 0.6f, 2.1f, dark);
            b.pop();
        }
        if (style == 4 && !b.rough) for (int k = -1; k <= 1; k += 2) b.push().turnY(k * 90).pixels(FLECKS, k > 0 ? -1.6f : -2, 1.6f, 2.12f, 0.45f, 0, 0x6A5E54).pop();
        // it nods while it walks, like every hen
        float peck = 0.45f * walk(m) * wave(t, 1 / 0.55f);
        b.push().move(0, 4, 0.9f + peck).turnX(asleep ? 16 : 0).turnZ(6 * wave(t, 0.19f)).turnY(asleep ? 0 : 14 * smooth(2 * wave(t, 0.12f)) - 7);
        b.on(0, 0, 0, 4, 3.6f, 3.5f, light);
        b.on(0, 0.1f, 0, 4.2f, 0.7f, 3.7f, mid);
        b.skin(SMOOTH).on(0, 1.1f, 2.1f, 1.5f, 0.55f, 1.1f, orange);
        if (!b.rough) b.on(0, 0.7f, 2, 1.2f, 0.45f, 0.8f, shade(orange, 0.85f));
        if (!chick) b.on(0, -0.2f, 1.9f, 0.9f, 0.95f, 0.5f, red);
        if (m.hat == null) {
            if (chick) b.push().move(0, 3.5f, 0).turnZ(9 * wave(t, 0.8f)).on(0, 0, 0, 0.4f, 1, 0.4f, dark).on(0.3f, 0.8f, 0, 0.5f, 0.35f, 0.4f, dark).pop();
            else b.on(0, 3.4f, 0.1f, 0.8f, 0.7f, 2.6f, red).on(0, 4, 0.9f, 0.8f, 0.6f, 0.7f, red).on(0, 4, -0.2f, 0.8f, 0.9f, 0.7f, red);
        }
        Feel.eyes(b, t, m, 1.25f, 2.1f, 1.76f, 0.3f, 151);
        cheeks(b, m, 1.5f, 0.95f, 1.86f, 0.26f, 0xF5A3A0);
        m.wearHat(b, t, 3.6f, 0, 4);
        b.pop().pop();
        Feel.show(b, t, m, (rides ? 9 : 8.4f) - down * 0.8f);
        b.skin(GRAIN);
    }

    /** An egg in steps, 3.4 high. The painted one has two bands. */
    private static void egg(Brush b, float turn, boolean painted) {
        int shell = painted ? 0xF28AB8 : 0xF6E6CC, dark = painted ? 0xC8608E : 0xD8C09C;
        b.push().turnZ(turn).skin(SMOOTH);
        b.on(0, 0, 0, 2.6f, 0.5f, 2.6f, dark).on(0, 0.4f, 0, 3.8f, 2, 3.8f, shell).on(0, 0.7f, 0, 4.2f, 1.3f, 4.2f, shell).on(0, 2.3f, 0, 3, 0.7f, 3, shell).on(0, 2.95f, 0, 2, 0.4f, 2, mix(shell, 0xFFFFFF, 0.4f));
        if (b.rough) {
            b.pop();
            return;
        }
        if (painted) for (int i = 0; i < 4; i++) b.push().turnY(i * 90).pixels(ZIGZAG, -2.08f, 0.95f, 2.12f, 0.26f, 0, i % 2 == 0 ? 0xFFF3B0 : 0x8FE0D0).pop();
        else b.box(0.4f, 1.3f, 2.08f, 0.6f, 0.6f, 0.05f, dark).box(-1.4f, 0.9f, 2.08f, 0.5f, 0.4f, 0.05f, dark);
        b.pop();
    }

    // ---------- the pig ----------

    private static final int[][] PIGS = {{0xFBC0C8, 0xF5A3AE, 0xD87E90, 0xE88A9C}, {0xDC9A6C, 0xC87E52, 0x8E5438, 0x9A5A40}, {0xEEDCC0, 0xDCC6A8, 0xA88C6C, 0xC89A80}, {0xFBC0C8, 0xF5A3AE, 0xD87E90, 0xE88A9C}, {0xFBC0C8, 0xF5A3AE, 0xD87E90, 0xE88A9C}, {0xFFD6DC, 0xF9BAC4, 0xE092A4, 0xF09AAC},
            {0xFBCACC, 0xF3B4B8, 0xC88A92, 0xE8929C}, {0xFBC0C8, 0xF5A3AE, 0xD87E90, 0xE88A9C}, {0xFFE27A, 0xFFCB45, 0xC88C28, 0xE8A834}};
    private static final String[] PATCH = {"..aaa...", ".aaaa...", ".aaa..aa", ".....aaa"}, FEATHERS = {".aaaaaa.", "aaaaaaaa", "abbabbab", ".abbabb.", "..ab.ab."}, CARROT = {".b.b.", "..b..", ".aaa.", ".aaa.", "..aa.", "..a..", "..a.."};

    /** A pig with a curly tail; the styles bring a saddle, a carrot on a rod, wings, mud or a slot for coins. */
    static void pig(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 9);
        int[] c = PIGS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2];
        boolean asleep = m.mood == Motion.ASLEEP, flies = style == 5 && !asleep, bank = style == 8;
        float down = asleep ? 1.3f : 0;
        b.push();
        Feel.move(b, t, m, 2.4f);
        if (flies) b.move(0, 0.9f + 0.5f * wave(t, 0.7f), 0).turnX(-5);
        b.skin(bank ? METAL : SMOOTH);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) leg(b, k * 1.35f, 1.5f - down, f == 0 ? 0.8f : -2.2f, 1.2f, 1.5f - down, flies ? 18 + 10 * wave(t + k * 0.2f, 0.7f) : step(t, m, (k > 0 ? 0 : 0.5f) + f * 0.5f), mid, dark);
        b.move(0, -down, 0);
        b.on(0, 1.2f, -0.8f, 4.6f, 3.3f, 4.6f, mid);
        if (!b.rough) b.on(0, 4.4f, -0.9f, 3.8f, 0.35f, 3.8f, light);
        if (!b.rough) b.push().move(0, 3.3f, -3.1f).turnZ(16 * wave(t, 1.1f)).box(-0.25f, -0.25f, -0.6f, 0.5f, 0.5f, 0.7f, dark).box(-0.25f, 0.1f, -1, 0.9f, 0.45f, 0.45f, dark).box(0.3f, 0.4f, -1.3f, 0.45f, 0.8f, 0.45f, dark).pop();
        if (style == 2) for (int k = -1; k <= 1; k += 2) b.skin(FUR).on(k * 2.35f, 1.5f, -0.9f, 0.5f, 2.4f, 4.2f, light).on(k * 2.4f, 0.9f, -1.6f, 0.45f, 0.9f, 1.2f, light).on(k * 2.4f, 1, 0.3f, 0.45f, 0.8f, 1.2f, light).skin(SMOOTH);
        if (style == 3 || style == 4) {
            b.on(0, 4.4f, -0.9f, 4, 0.6f, 2.8f, 0x9A5A32).on(0, 4.9f, 0.3f, 3, 0.7f, 0.6f, 0x7A4424).on(0, 4.9f, -2, 3.4f, 0.8f, 0.6f, 0x7A4424).on(0, 1.15f, -0.9f, 4.72f, 3.4f, 0.8f, 0x7A4424);
            for (int k = -1; k <= 1; k += 2) b.skin(METAL).on(k * 2.55f, 1.5f, -0.9f, 0.4f, 0.9f, 1.1f, 0xD0D6DE).skin(SMOOTH);
        }
        if ((style == 6 || style == 7) && !b.rough) {
            int spot = style == 6 ? 0x5A4E56 : 0x7A543A;
            for (int k = -1; k <= 1; k += 2) b.push().turnY(k * 90).pixels(PATCH, k > 0 ? -1.4f : -2.9f, 1.5f, 2.33f, 0.55f, 0, spot).pop();
            b.on(-0.7f, 4.7f, -1.4f, 1.8f, 0.1f, 1.5f, spot);
        }
        if (style == 7) b.on(0, 1.17f, -0.8f, 4.7f, 0.8f, 4.7f, 0x7A543A);
        if (style == 5) for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.7f, 4, -0.9f).size(k, 1, 1).turnZ(asleep ? -50 : 20 + 32 * wave(t, 1.7f)).turnY(12);
            sheet(b, FEATHERS, 0, -1.4f, 0.6f, 0xFFFFFF, 0xDCE6F4).pop();
        }
        if (bank) {
            b.on(0, 4.72f, -0.9f, 0.6f, 0.06f, 2.2f, INK);
            float p = fract(t * 0.22f);
            if (p < 0.4f && !asleep) b.push().move(0, 5 + 3.4f * (1 - in(p / 0.4f)), -0.9f).turnY(90).pic(COIN, 1.9f, 1.9f, 0xFFFFFF).pop();
        }
        b.push().move(0, asleep ? 1.7f : 2.4f, 1.6f).turnX(asleep ? 6 : 4 * wave(t, 0.31f)).turnZ(asleep ? 0 : 6 * wave(t, 0.15f)).skin(bank ? METAL : SMOOTH);
        b.on(0, 0, 0.7f, 5, 4, 3.6f, mid).on(0, 3.9f, 0.6f, 4.2f, 0.35f, 2.9f, light);
        float sniff = 1 + 0.08f * Math.max(0, wave(t, 2.4f)) * (fract(t * 0.17f) < 0.4f ? 1 : 0);
        b.push().move(0, 1.35f, 2.5f).size(sniff).box(-1.15f, -0.75f, 0, 2.3f, 1.5f, 0.8f, c[3]);
        if (!b.rough) for (int k = -1; k <= 1; k += 2) b.box(k * 0.55f - 0.22f, -0.3f, 0.78f, 0.44f, 0.65f, 0.06f, shade(dark, 0.65f));
        b.pop();
        for (int k = -1; k <= 1; k += 2) {
            boolean hat = m.hat != null;
            b.push().move(k * (hat ? 2.4f : 1.75f), hat ? 3.2f : 3.9f, 1.4f).turnZ(-k * (hat ? 50 : 20)).turnX((m.mood == Motion.SCARED ? 74 : 40) + 6 * wave(t + k * 0.3f, 0.5f));
            b.taper(0, 0, 0, 1.6f, 0.6f, 1.5f, 0.8f, 0.4f, dark);
            b.pop();
        }
        if (style == 2) b.skin(FUR).on(0, 3.5f, 2.2f, 2.8f, 0.9f, 0.8f, light).on(-0.6f, 2.9f, 2.4f, 0.8f, 0.7f, 0.4f, light).skin(SMOOTH);
        if (style == 6) b.box(0.5f, 1.35f, 2.52f, 1.9f, 1.9f, 0.04f, 0x5A4E56);
        eyes(b, t, m, 1.5f, 2.45f, 2.55f, 0.31f, 161, 0xFFFFFF, 0x8A4A5A);
        cheeks(b, m, 2, 1.1f, 2.5f, 0.28f, 0xEF7F92);
        m.wearHat(b, t, 4.15f, 0.2f, 4.2f);
        b.pop();
        if (style == 4) {
            // the rod sways, the carrot swings after it
            float s = 5 * wave(t, 0.4f);
            b.push().move(0, 5.3f, -1.4f).turnY(s).skin(WOOD);
            b.bar(1.6f, -0.4f, 0, 0.2f, 4.6f, 7.6f, 0.32f, 0x9A6A3C);
            b.move(0.2f, 4.6f, 7.5f).turnZ(9 * wave(t - 0.3f, 0.4f) + 12 * m.swayX).turnX(6 * wave(t, 0.5f)).box(-0.06f, -1, -0.06f, 0.12f, 1, 0.12f, 0xF0F0F0);
            solid(b.skin(SMOOTH), CARROT, -1, -3.7f, -0.25f, 0.4f, 0.5f, 0xF28A2E, 0x5FB84E);
            b.pop();
        }
        b.pop();
        Feel.show(b, t, m, asleep ? 6 : flies ? 8.6f : 7.6f);
        b.skin(GRAIN);
    }

    // ---------- the hydra ----------

    /** Upper side, body, dark parts, belly, fins. */
    private static final int[][] HYDRAS = {{0x8ECB74, 0x6FAE5A, 0x4C7E40, 0xEDE3AC, 0xF2A04A}, {0xF08458, 0xD85A3A, 0x963A2A, 0xFFD48A, 0xFFB43C}, {0xB8E2F6, 0x8CC8E8, 0x5E98C0, 0xF6FCFF, 0x5A8AE0}, {0xAE82E4, 0x8A5AC8, 0x5E3A94, 0xF6E2B0, 0xFFD25A},
            {0x86C27C, 0x68A660, 0x487844, 0xEDE3AC, 0x5A8AD8}, {0xF6CE62, 0xEEB43C, 0xB0802A, 0xFFF2CC, 0xF06A6A}};
    private static final int[] FLAVORS = {0xF06A6A, 0x6AD07A, 0x6AA8F0};

    /** A hatchling with three necks. Every head looks around on its own, and the one in the middle wears the hat. */
    static void hydra(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7);
        int[] c = style == 6 ? new int[]{mix(m.color, 0xFFFFFF, 0.3f), m.color, shade(m.color, 0.66f), 0xF4F0D8, mix(m.color, 0xFFE27A, 0.6f)} : HYDRAS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), dark = c[2], belly = c[3];
        boolean asleep = m.mood == Motion.ASLEEP, armor = style == 4;
        float down = asleep ? 0.9f : 0;
        b.push();
        Feel.move(b, t, m, 2.4f);
        b.skin(SCALES);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) leg(b, k * 1.5f, 1.1f - down * 0.8f, f == 0 ? 1.1f : -1.4f, 1.3f, 1.1f - down * 0.8f, step(t, m, (k > 0 ? 0 : 0.5f) + f * 0.5f), mid, dark);
        b.move(0, -down, 0);
        b.on(0, 0.9f, -0.2f, 4.6f, 2.6f, 4.2f, mid).on(0, 3.4f, -0.2f, 3.8f, 0.4f, 3.4f, light).on(0, 0.8f, 0.4f, 3.2f, 2.2f, 3.8f, belly);
        if (armor) b.skin(METAL).on(0, 1.5f, -0.6f, 4.9f, 2.4f, 2.2f, 0x5A8AD8).on(0, 3.85f, -0.6f, 4, 0.4f, 2, 0x8AB4F0).skin(SCALES);
        // the tail
        b.push().move(0, 1.7f, -2.1f).turnX(8);
        for (int i = 0; i < 3; i++) {
            float w = 1.7f - i * 0.45f;
            b.turnY(15 * wave(t - i * 0.15f, 0.5f)).turnX(-10).box(-w / 2, -w / 2, -1.5f, w, w, 1.7f, i % 2 == 0 ? mid : light).move(0, 0, -1.4f);
        }
        b.turnX(-90).taper(0, -0.2f, 0, 1.4f, 0.5f, 1.3f, 0, 0.2f, c[4]);
        b.pop();
        for (int i = 0; i < 3; i++) {
            int k = i - 1;
            boolean middle = k == 0;
            int own = style == 5 ? hot(m, FLAVORS[i]) : mid, bright = style == 5 ? mix(own, 0xFFFFFF, 0.3f) : light, low = style == 5 ? shade(own, 0.7f) : dark;
            // each neck has its own rhythm
            float side = k * (asleep ? 48 : 40) + (asleep ? 0 : 7 * wave(t + i * 1.7f, 0.21f + i * 0.04f)), fore = asleep ? 34 : 9 + 6 * wave(t + i * 2.3f, 0.26f - i * 0.03f);
            float s = middle ? 1 : 0.88f, len = asleep ? 1.4f : middle ? 2.9f : 2.3f;
            b.push().move(k * 1.4f, 3.1f, middle ? 0.5f : 0.7f).turnZ(-side).turnX(fore);
            if (b.rough) b.on(0, -0.5f, 0, 1.4f, len + 0.5f, 1.4f, own);
            else b.on(0, -0.5f, 0, 1.5f, len * 0.45f + 0.5f, 1.5f, own).on(0, len * 0.4f, 0, 1.25f, len * 0.35f, 1.25f, bright).on(0, len * 0.7f, 0, 1.35f, len * 0.45f, 1.35f, own);
            b.move(0, len, 0).turnX(-fore + (asleep ? 14 : 0)).turnZ(side * (asleep ? 0.8f : 0.92f)).turnY(asleep ? k * 10 : 20 * smooth(1.5f * wave(t + i * 3.1f, 0.13f)) - 10 + k * 8).size(s);
            b.on(0, 0, 0.3f, 2.9f, 2.4f, 2.8f, own).on(0, 2.3f, 0.2f, 2.3f, 0.35f, 2.2f, bright);
            b.on(0, 0.12f, 2, 2, 0.75f, 0.9f, bright);
            if (!b.rough) b.on(0, -0.05f, 1.8f, 1.7f, 0.3f, 1.1f, belly);
            for (int e = -1; e <= 1; e += 2) {
                if (!b.rough) b.box(e * 0.5f - 0.13f, 0.52f, 2.44f, 0.26f, 0.2f, 0.05f, low);
                b.push().move(e * 1.4f, 1.5f, -0.4f).turnZ(-e * (42 + 8 * wave(t + i, 0.6f))).taper(0, 0, 0, 1.1f, 0.4f, 1.3f, 0.2f, 0.2f, c[4]);
                b.pop();
            }
            Feel.eyes(b, t + i * 1.3f, m, 0.85f, 1.5f, 1.71f, 0.25f, 170 + i);
            if (armor) {
                b.skin(METAL).on(0, 2.05f, 0.1f, 3.1f, 0.7f, 2.9f, 0x5A8AD8);
                if (middle) b.on(0, 1.9f, 1.55f, 0.7f, 0.9f, 0.3f, 0xFFD25A);
                b.skin(SCALES);
            } else if (!b.rough && !middle || middle && m.hat == null) for (int e = -1; e <= 1; e += 2) {
                b.push().move(e * 0.7f, 2.5f, -0.2f).turnX(-24).turnZ(-e * 12).taper(0, 0, 0, 0.5f, 0.5f, middle ? 1.3f : 0.9f, 0, 0, belly);
                b.pop();
            }
            if (middle) m.wearHat(b, t, armor ? 2.7f : 2.55f, 0.2f, 3.1f);
            if (m.mood == Motion.ANGRY && !b.rough) {
                float p = fract(t * 1.3f + i / 3f), old = b.fade(1 - p);
                b.bright(true).cube(0, 0.5f, 2.8f + 1.6f * p, 0.4f + 0.5f * p, c[4]).bright(false);
                b.unfade(old);
            }
            b.pop();
        }
        b.pop();
        Feel.show(b, t, m, asleep ? 6 : 8.4f);
        b.skin(GRAIN);
    }

    // ---------- the garden tapir ----------

    private static final int[] TAPIRS = {0x6A7486, 0x6A7486, 0x7A6A5E, 0x5E5A6E, 0x566A62, 0xA88E6A, 0x6E6276};
    private static final String[] TULIP = {"a.a.a", "aaaaa", "aaaaa", ".aaa."}, SUNFLOWER = {"..aaa..", ".aaaaa.", "aabbbaa", "aabbbaa", "aabbbaa", ".aaaaa.", "..aaa.."};

    /** A tapir with a long nose that sniffs everything. A small garden grows on its back. */
    static void tapir(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 7), mid = hot(m, TAPIRS[style]), light = mix(mid, 0xFFFFFF, 0.2f), dark = shade(mid, 0.7f), cream = 0xF2EAD8;
        boolean asleep = m.mood == Motion.ASLEEP;
        float down = asleep ? 1.4f : 0;
        b.push();
        Feel.move(b, t, m, 2);
        b.skin(FUR);
        for (int k = -1; k <= 1; k += 2) for (int f = 0; f < 2; f++) leg(b, k * 1.4f, 1.6f - down, f == 0 ? 1.1f : -2.4f, 1.3f, 1.6f - down, step(t, m, (k > 0 ? 0 : 0.5f) + f * 0.5f), f == 0 ? mid : cream, dark);
        b.move(0, -down, 0);
        // front in color, the rest wears the pale blanket of a tapir
        b.on(0, 1.2f, 0.9f, 4.6f, 3.2f, 1.8f, mid).on(0, 1.25f, -1.6f, 4.7f, 3.2f, 3.4f, cream);
        if (!b.rough) b.on(0, 1.1f, -0.7f, 3.8f, 0.4f, 4.6f, dark);
        if (!b.rough) b.push().move(0, 2.8f, -3.2f).turnX(28 + 12 * wave(t, 0.8f)).box(-0.3f, -0.9f, -0.5f, 0.6f, 1.2f, 0.6f, cream).pop();
        b.skin(GRAIN).on(0, 4.35f, -1.1f, 4, 0.5f, 3.6f, 0x7A5638).on(0, 4.75f, -1.1f, 4.2f, 0.45f, 3.8f, 0x6CB04E);
        if (!b.rough) for (int i = 0; i < 4; i++) b.box(-1.9f + i * 1.1f, 4.25f - (i % 2) * 0.25f, 0.72f, 0.6f, 0.6f, 0.12f, 0x5A9A42);
        b.push().move(0, 5.15f, -1.2f).turnZ(4 * wave(t, 0.35f) - 5 * m.swayX).size(1.12f);
        garden(b, t, style);
        b.pop();
        b.skin(FUR).push().move(0, asleep ? 1.4f : 1.9f, 1.7f).turnX(asleep ? 8 : 5 * wave(t, 0.23f)).turnZ(asleep ? 0 : 5 * wave(t, 0.14f));
        b.on(0, 0, 0.8f, 4.4f, 3.6f, 3.4f, mid).on(0, 3.5f, 0.7f, 3.6f, 0.4f, 2.6f, light);
        for (int k = -1; k <= 1; k += 2) {
            boolean hat = m.hat != null;
            b.push().move(k * (hat ? 2.1f : 1.6f), hat ? 2.7f : 3.4f, 0.1f).turnZ(-k * ((hat ? 62 : 24) + 9 * hill(part(fract(t * 0.29f + k * 0.21f), 0.88f, 1))));
            b.on(0, 0, 0, 1.4f, 1.5f, 0.7f, mid);
            if (!b.rough) b.on(0, 1.2f, 0, 1.2f, 0.4f, 0.75f, cream).on(0, 0.2f, 0.32f, 0.8f, 0.9f, 0.12f, 0xE8A0A8);
            b.pop();
        }
        eyes(b, t, m, 1.45f, 2.25f, 2.52f, 0.3f, 181, mid, 0xF0C070);
        cheeks(b, m, 1.75f, 1, 2.5f, 0.26f, 0xE88A98);
        // the nose bends, and sniffs in short bursts
        boolean smells = fract(t * 0.16f) < 0.45f;
        float sniff = asleep ? 0 : smells ? 9 * wave(t, 2.6f) : 3 * wave(t, 0.5f), aside = asleep ? 0 : 16 * smooth(2 * wave(t, 0.16f)) - 8;
        b.push().move(0, 1.35f, 2.4f).turnX(asleep ? 0 : 16);
        for (int i = 0; i < 3; i++) {
            float w = 2 - i * 0.25f;
            b.turnY(aside * 0.5f).turnX((asleep ? 5 : 17) - sniff * 0.5f).box(-w / 2, -w / 2, -0.1f, w, w, 1.1f, i == 1 ? light : mid).move(0, 0, 0.9f);
        }
        b.skin(SMOOTH).box(-0.8f, -0.8f, 0.05f, 1.6f, 1.6f, 0.35f, 0xE8949E);
        if (!b.rough) for (int k = -1; k <= 1; k += 2) b.box(k * 0.4f - 0.18f, -0.2f, 0.38f, 0.36f, 0.4f, 0.06f, 0x7A3A48);
        b.pop();
        m.wearHat(b, t, 3.75f, 0.5f, 4.1f);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 6.6f : 8.2f);
        b.skin(GRAIN);
    }

    /** What grows on the back of the tapir; it stands on 0, 0, 0. */
    private static void garden(Brush b, float t, int style) {
        int stem = 0x4F9A44, leaf = 0x74C45E;
        b.skin(SMOOTH);
        switch (style) {
            case 0 -> {
                // the sprout grows, and starts again as a small one
                float g = 0.95f + 0.6f * smooth(fract(t / 24) * 1.15f);
                b.push().size(g).on(0, 0, 0, 0.5f, 2.4f, 0.5f, stem);
                for (int k = -1; k <= 1; k += 2) b.push().move(0, 2.3f, 0).turnZ(k * (24 + 6 * wave(t, 0.5f))).box(k > 0 ? 0 : -2, 0, -0.6f, 2, 0.5f, 1.2f, leaf).box(k > 0 ? 0.4f : -1.6f, 0.45f, -0.35f, 1.2f, 0.25f, 0.7f, 0x9ADE7C).pop();
                b.pop();
            }
            case 1 -> {
                int[] colors = {0xF05A6A, 0xFFD25A, 0xF58AC8};
                for (int i = 0; i < 3; i++) {
                    b.push().move(-1.2f + i * 1.2f, 0, i == 1 ? -0.8f : 0.5f).turnZ(9 - i * 9);
                    b.on(0, 0, 0, 0.35f, i == 1 ? 2.2f : 1.5f, 0.35f, stem).box(0.1f, 0.2f, -0.2f, 0.7f, 0.9f, 0.4f, leaf);
                    solid(b, TULIP, -0.85f, i == 1 ? 2.1f : 1.4f, -0.5f, 0.34f, 1, colors[i]);
                    b.pop();
                }
            }
            case 2 -> b.on(0, 0, 0, 0.5f, 2.2f, 0.5f, stem).box(0.2f, 0.7f, -0.35f, 1.3f, 0.4f, 0.7f, leaf).box(-1.5f, 1.1f, -0.35f, 1.3f, 0.4f, 0.7f, leaf).push().move(0, 3.1f, 0.3f).turnX(-8).pixels(SUNFLOWER, -1.6f, -1.6f, 0, 0.46f, 0.5f, 0xFFC93A, 0x7A4A26).pop();
            case 3 -> {
                b.on(-0.6f, 0, -0.2f, 0.9f, 1.4f, 0.9f, 0xF6EBDC).on(-0.6f, 1.2f, -0.2f, 2.6f, 0.9f, 2.6f, 0xE0484E).on(-0.6f, 2.05f, -0.2f, 1.7f, 0.5f, 1.7f, 0xF06468);
                b.box(-1.4f, 1.5f, 1.08f, 0.5f, 0.4f, 0.08f, 0xFFFFFF).box(-0.2f, 1.7f, 1.08f, 0.4f, 0.3f, 0.08f, 0xFFFFFF).on(-0.8f, 2.5f, -0.3f, 0.5f, 0.12f, 0.5f, 0xFFFFFF);
                b.on(1.3f, 0, 0.7f, 0.6f, 0.8f, 0.6f, 0xF6EBDC).on(1.3f, 0.7f, 0.7f, 1.4f, 0.6f, 1.4f, 0xC98A54).on(1.2f, 0, -1.1f, 0.5f, 1.1f, 0.5f, 0xF6EBDC).on(1.2f, 1, -1.1f, 1.2f, 0.5f, 1.2f, 0xE0484E);
            }
            case 4 -> {
                b.skin(FUR).on(0, 0, 0, 2.8f, 2, 2.6f, 0x4E8A44).on(0, 0.4f, 0, 3.3f, 1.2f, 2, 0x5EA052).on(0, 1.9f, 0, 1.9f, 0.6f, 1.8f, leaf).skin(SMOOTH);
                for (int i = 0; i < (b.rough ? 2 : 6); i++) b.cube(rnd(i + 11, -1.3f, 1.3f), rnd(i + 21, 0.4f, 1.8f), i % 2 == 0 ? 1.36f : -1.36f, 0.5f, 0x7A5AD8);
                b.cube(1.68f, 1.1f, 0.3f, 0.5f, 0x7A5AD8).cube(-1.68f, 0.9f, -0.2f, 0.5f, 0x7A5AD8);
            }
            case 5 -> b.on(0, 0, 0, 1.5f, 3, 1.5f, 0x5CAE56).box(0.7f, 1, -0.4f, 1, 0.8f, 0.8f, 0x5CAE56).box(1.2f, 1.4f, -0.4f, 0.7f, 1.2f, 0.8f, 0x74C46A).box(-1.6f, 0.6f, -0.35f, 0.9f, 0.7f, 0.7f, 0x5CAE56).box(-1.7f, 1, -0.35f, 0.6f, 1, 0.7f, 0x74C46A).on(0, 3, 0, 1, 0.45f, 1, 0xF78AB0);
            default -> {
                b.skin(WOOD).on(0, 0, 0, 0.7f, 1.7f, 0.7f, 0x7A5240).push().move(0, 1.2f, 0).turnZ(-38).on(0, 0, 0, 0.5f, 1.3f, 0.5f, 0x7A5240).pop();
                b.skin(FUR).on(-0.3f, 1.6f, 0, 3, 1.2f, 2.6f, 0xFFB4D0).on(-0.3f, 2.7f, 0, 2, 0.8f, 1.8f, 0xFFD0E2).on(1.2f, 1.9f, 0.1f, 1.6f, 1, 1.6f, 0xF798BC);
                if (!b.rough) Props.petals(b, t, 4, 2.6f, 2.4f, 4.5f, 3);
            }
        }
    }

    // ---------- the rabbit ----------

    /** Upper side, fur, belly, inside of the ears. */
    private static final int[][] RABBITS = {{0xBE9066, 0xA8794E, 0xF0E0C8, 0xE8A8A0}, {0xFFFFFF, 0xF8F6F4, 0xFFFFFF, 0xF8B4BE}, {0x585464, 0x403C4A, 0x8A8494, 0xB07C8C}, {0xF8D080, 0xEDB95A, 0xFFF2D0, 0xF0A890}, {0xB4B0AA, 0x9A9690, 0xE4E0DA, 0xD8A09C},
            {0xFFFFFF, 0xF8F6F4, 0xFFFFFF, 0xF8B4BE}, {0x504C5A, 0x3A3844, 0xFFFFFF, 0xC88C9A}, {0xE8D2B2, 0xD8BE9C, 0xFFF4E4, 0xEDAA9E}, {0xDCE0E6, 0xC8CCD4, 0xFFFFFF, 0xF0B0B8}};
    private static final String[] PEPPER = {"a...b..a", "..b...a.", ".a..a..b", "b...a.b."}, SPLASH = {"aaa.....", "aaaa..aa", ".aa..aaa", "......a."};

    /** A rabbit that sits up, hops when it walks and lets one ear hang now and then. */
    static void rabbit(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 9);
        int[] c = RABBITS[style];
        int light = hot(m, c[0]), mid = hot(m, c[1]), belly = c[2];
        boolean asleep = m.mood == Motion.ASLEEP, lop = style == 7;
        float go = walk(m), hop = Math.abs(wave(t, 1.15f)), down = asleep ? 1.2f : 0;
        b.push();
        Feel.move(b, t, m, 3.2f);
        b.move(0, 1.7f * hop * go, 0).turnX(-9 * go * wave(t, 2.3f)).skin(FUR);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 1.25f, 0.5f, -0.5f).turnX(26 * go * hop).box(-0.65f, -0.5f, -0.3f, 1.3f, 0.8f, 3, light).box(-0.75f, 0, -1, 1.5f, 1.9f - down * 0.6f, 2.2f, mid).pop();
            b.push().move(k * 0.8f, 2.5f - down, 1.5f).turnX(-16 - 40 * go * hop - 70 * Feel.jump(m)).box(-0.45f, -1.9f + down * 0.7f, -0.45f, 0.9f, 2 - down * 0.7f, 0.9f, light).pop();
        }
        b.move(0, -down, 0);
        b.on(0, 0.5f + down * 0.8f, -0.1f, 3.6f, 3.2f - down * 0.8f, 3.4f, mid).on(0, 0.7f + down * 0.8f, 1.5f, 2.6f, 2.7f - down * 0.8f, 0.4f, belly);
        b.push().move(0, 1.4f + down * 0.6f, -2).turnZ(12 * wave(t, 1.3f)).cube(0, 0, 0, 1.7f, 1.6f, 1.3f, belly).pop();
        if (style == 8) {
            int d = shade(m.color, 0.75f);
            b.skin(SMOOTH).on(0, 3.1f, 0.1f, 4, 0.9f, 3.8f, m.color).push().move(1, 3.4f, 2).turnX(-8 - 14 * m.swayZ).turnZ(5 * wave(t, 0.5f)).box(-0.6f, -2.2f, -0.1f, 1.2f, 2.3f, 0.4f, m.color).box(-0.62f, -1.6f, -0.12f, 1.24f, 0.5f, 0.44f, d).pop().skin(FUR);
        }
        b.push().move(0, 3.5f, 0.4f).turnX(asleep ? 14 : 3 * wave(t, 0.27f)).turnZ(asleep ? 0 : 7 * wave(t, 0.15f));
        b.on(0, 0, 0, 4.6f, 3.7f, 3.9f, mid).on(0, 3.6f, -0.1f, 3.8f, 0.4f, 3.1f, light);
        b.on(0, 0.1f, 1.8f, 2.6f, 1.6f, 0.7f, belly);
        if (style == 6) b.box(-0.55f, 1.6f, 1.93f, 1.1f, 2.1f, 0.06f, belly);
        if (style == 5) b.box(0.45f, 1.15f, 1.94f, 1.87f, 2.4f, 0.04f, 0x5A4A44).on(1.2f, 3.75f, 0, 1.6f, 0.32f, 2, 0x5A4A44);
        if (!b.rough && (style == 4 || style == 5)) for (int k = -1; k <= 1; k += 2) b.push().turnY(k * 90).pixels(style == 4 ? PEPPER : SPLASH, -1.7f, 0.9f, 2.34f, 0.42f, 0, style == 4 ? 0x6A6660 : 0x5A4A44, 0xF0ECE6).pop();
        // the nose never stands still
        if (!b.rough) b.skin(SMOOTH).on(0, 1.15f + (asleep ? 0 : 0.08f * wave(t, 3.2f)), 2.2f, 0.9f, 0.5f, 0.35f, 0xF08A9A).on(0, -0.1f, 2, 0.8f, 0.6f, 0.3f, 0xFFFFFF).skin(FUR);
        for (int k = -1; k <= 1; k += 2) {
            // one of the ears folds in the middle from time to time
            float fold = lop || m.mood == Motion.SCARED ? 0 : k > 0 ? 78 * smooth(4 * part(fract(t * 0.09f), 0.5f, 0.9f)) * (1 - part(fract(t * 0.09f), 0.9f, 0.93f)) : 0;
            float lean = lop ? 148 : m.mood == Motion.SCARED ? 96 : asleep ? 70 : m.hat != null ? 58 : 9 + 3 * wave(t + k * 0.4f, 0.4f);
            b.push().move(k * (lop || lean > 50 ? 1.9f : 1.15f), lop || lean > 50 ? 3.2f : 3.7f, -0.3f).turnZ(-k * lean).turnX(-6 - 10 * m.swayZ);
            if (b.rough && fold < 1) {
                b.on(0, 0, 0, 1.4f, 3.1f, 0.8f, light).on(0, 0.2f, 0.38f, 0.8f, 2.5f, 0.12f, c[3]).pop();
                continue;
            }
            b.on(0, 0, 0, 1.4f, 1.7f, 0.8f, light).on(0, 0.2f, 0.38f, 0.8f, 1.5f, 0.12f, c[3]);
            b.move(0, 1.6f, 0).turnX(fold).on(0, 0, 0, 1.4f, 1.5f, 0.8f, light).on(0, 0, 0.38f, 0.8f, 1.1f, 0.12f, c[3]).pop();
        }
        eyes(b, t, m, 1.5f, 2.15f, 2, 0.3f, 191, style == 6 || style == 2 ? 0x40404A : 0xFFFFFF, style == 1 ? 0xE86A80 : 0xB07A50);
        cheeks(b, m, 1.75f, 0.95f, 1.95f, 0.26f, 0xF5A0A8);
        m.wearHat(b, t, 3.75f, -0.1f, 4.4f);
        b.pop().pop();
        Feel.show(b, t, m, asleep ? 6.6f : 9);
        b.skin(GRAIN);
    }

    // ---------- the ember ----------

    /** Heart of the flame, middle, edge, coal, light of the coal. */
    private static final int[][] FIRES = {{0xFFF3A8, 0xFFB52E, 0xF0601C, 0x4A3E46, 0x33292F}, {0xE8FFFF, 0x6CE6F4, 0x2696D8, 0x3C465A, 0x28303F}, {0xF2FFC8, 0x9AEC52, 0x3CB046, 0x3E4C42, 0x29332C}, {0xFFFFFF, 0xDDF4F8, 0xA4CFE0, 0x8CA2B6, 0x6C8298}, {0xFBE8FF, 0xCE8CFF, 0x8A48D8, 0x463A5C, 0x2F2640}};
    private static final String[] CRACKS = {"..a......", "..aa...a.", "...a..aa.", ".aaa..a..", ".a....aaa", "aa......a"};

    /** A piece of coal on small feet with a flame as its hair. Sparks circle around it; for the wind they are stripes of air. */
    static void ember(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 6);
        int[] c = style == 5 ? new int[]{mix(m.color, 0xFFFFFF, 0.75f), mix(m.color, 0xFFFFFF, 0.25f), m.color, 0x44444F, 0x2E2E37} : FIRES[style];
        boolean asleep = m.mood == Motion.ASLEEP, wind = style == 3;
        // the fire burns low when it sleeps and high when it is angry
        float power = asleep ? 0.45f : m.mood == Motion.ANGRY ? 1.35f : m.mood == Motion.SCARED ? 0.65f : 1;
        int coal = mix(c[3], c[2], 0.3f * Feel.of(m, Motion.ANGRY)), crack = mix(c[2], c[1], 0.5f + 0.5f * wave(t, 0.5f));
        b.push();
        Feel.move(b, t, m, 2.4f);
        for (int k = -1; k <= 1; k += 2) leg(b, k * 1.2f, 1.2f, 0.2f, 1.1f, 1.2f, step(t, m, k > 0 ? 0 : 0.5f), c[4], c[4]);
        b.move(0, 1 + (asleep ? 0 : 0.2f * wave(t, 0.5f)), 0).skin(GRAIN);
        b.on(0, 0.3f, 0, 5.4f, 3.6f, 4.6f, coal).on(0, 0, 0, 4.4f, 4.4f, 3.8f, c[4]).on(0, 0.8f, 0, 6, 2.4f, 3.8f, coal).on(0, 0.7f, 0, 4.4f, 2.8f, 5, coal);
        b.skin(SMOOTH);
        if (!b.rough) for (int i = 1; i < 4; i++) b.push().turnY(i * 90).bright(true).pixels(CRACKS, -1.9f, 0.7f, i == 2 ? 2.53f : 3.03f, 0.42f, 0, crack).bright(false).pop();
        b.bright(true).box(-1.9f, 0.45f, 2.33f, 1.3f, 0.3f, 0.05f, crack).box(0.9f, 0.4f, 2.33f, 0.4f, 0.35f, 0.05f, crack);
        b.bright(false);
        eyes(b, t, m, 1.2f, 2.35f, 2.52f, 0.34f, 201, coal, c[1]);
        mouth(b, t, m, 1.35f, 2.5f, 0.24f, wind ? INK : c[0]);
        // the flame: columns of boxes that flicker, the highest one in the middle
        b.bright(true);
        boolean hat = m.hat != null;
        for (int i = 0; i < 7; i++) {
            float a = i * 60, r = i == 6 ? 0 : 1.45f, h = (i == 6 ? 4.2f : 2 + 1.1f * rnd(i + 5)) * power * (0.8f + 0.4f * noise(t * 3.2f, i * 17)), lean = 0.5f * wave(t + i * 0.3f, 1.1f) - 1.1f * m.swayX;
            // under a hat only the outer ones are left, and they come out at the side
            if (hat && i == 6 || b.rough && i % 2 == 1) continue;
            b.push().move(sin(a) * r * (hat ? 1.75f : 1), hat ? 2.9f : 3.9f, cos(a) * r * (hat ? -1.3f : 1)).turnZ(hat ? -sin(a) * 34 : 0);
            if (hat) h *= 0.8f;
            b.on(0, 0, 0, 1.7f, h * 0.5f, 1.7f, i == 6 ? c[1] : c[2]).on(lean * 0.3f, h * 0.45f, 0, 1.2f, h * 0.35f, 1.2f, i == 6 ? c[0] : c[1]);
            if (!b.rough) b.on(lean * 0.7f, h * 0.75f, 0, 0.7f, h * 0.35f, 0.7f, i == 6 ? c[1] : c[2]);
            b.pop();
        }
        // sparks that circle
        int n = b.rough ? 3 : 6;
        for (int i = 0; i < n; i++) {
            float a = i * 360f / n + t * (asleep ? 14 : m.mood == Motion.CALM ? 55 : 120), y = 2.4f + 1.1f * wave(t + i * 0.7f, 0.4f);
            b.push().turnY(a).move(0, y, 4.3f);
            if (wind) b.box(-1.1f, 0, 0, 2.2f, 0.3f, 0.3f, 0xD0F2FAFF).box(-0.4f, 0.6f, 0.1f, 1.5f, 0.24f, 0.24f, 0xA0DDF0F8);
            else {
                b.turnX(i * 50 + t * 60).cube(0, 0, 0, 0.8f, c[2]);
                if (!b.rough) b.cube(0, 0, 0, 0.55f, 0.9f, 0.55f, c[0]);
            }
            b.pop();
        }
        b.bright(false);
        b.glow(0, 4.6f, 0, 13 * power, c[2], wind ? 0.25f : 0.5f + 0.12f * noise(t * 5, 3));
        m.wearHat(b, t, 4.4f, -0.2f, 4.8f);
        b.pop();
        Feel.show(b, t, m, asleep ? 7.4f : 9);
        b.skin(GRAIN);
    }

    // ---------- the gnome ----------

    /** Coat, dark coat, trousers, hat, band of the hat, beard. */
    private static final int[][] GNOMES = {{0x4F8AC8, 0x376599, 0x6A5444, 0xD84A44, 0xFFE27A, 0xF6F2EA}, {0x4E9270, 0x356A50, 0x6A5A4A, 0x3F7A5C, 0xE8DCC0, 0xC9854A}, {0xFBF8F2, 0xD9D2C6, 0x7A86A0, 0xFFFFFF, 0xE6E0D6, 0x8A5A3A}, {0x7A6658, 0x5A493E, 0x4A4650, 0x8A6A50, 0x5A493E, 0x4A4048},
            {0x6C5ACC, 0x4A3C98, 0x3E3870, 0x5A48B8, 0xFFD25A, 0xE4E8F2}, {0xD89A4A, 0xA87030, 0x4E5E74, 0xF2B43A, 0x8A94A0, 0xA86A3E}, {0x4E98CC, 0x34709C, 0x7A6248, 0x3E86B8, 0xE8923A, 0xEDCB84}, {0xD0444C, 0x982C38, 0x4E5A78, 0xC83C44, 0xFFFFFF, 0xFFFFFF}};
    private static final String[] HM = {"a...a......", "aaa.aaaaaa.", "a.a.a.a..a.", "a.a.a.a..a."}, BOOK = {"aaaaaa", "abbbca", "abccba", "acbbba", "aaaaaa"}, GOLD_STAR = {"..a..", "aaaaa", ".aaa.", ".a.a."};

    /** A gnome with a big nose and a beard. Every style has a job, with its own hat and tool. Now and then it nods and says hm. */
    static void gnome(Brush b, float t, Motion m) {
        int style = Math.floorMod(m.style, 8);
        int[] c = GNOMES[style];
        int coat = hot(m, c[0]), dark = c[1], skin = hot(m, 0xF4C3A0), beard = c[5], shine = mix(beard, 0xFFFFFF, 0.3f);
        boolean asleep = m.mood == Motion.ASLEEP;
        float p = fract(t / 8), says = m.mood == Motion.CALM ? part(p, 0.6f, 0.63f) * (1 - part(p, 0.8f, 0.84f)) : 0, down = asleep ? 0.9f : 0;
        b.push();
        Feel.move(b, t, m, 2.2f);
        b.skin(SMOOTH);
        for (int k = -1; k <= 1; k += 2) {
            b.push().move(k * 0.95f, 1.2f - down, 0).turnX(asleep ? -82 : step(t, m, k > 0 ? 0 : 0.5f)).on(0, -1.2f, 0, 1.3f, 1.3f, 1.3f, c[2]).on(0, -1.25f, 0.3f, 1.5f, 0.75f, 2.1f, 0x5A3C2A).pop();
        }
        b.move(0, -down, 0);
        b.on(0, 1, 0, 4.2f, 3, 3.2f, coat).on(0, 0.85f, 0, 4.5f, 0.7f, 3.5f, dark).on(0, 1.8f, 0, 4.36f, 0.6f, 3.36f, 0x6A4630);
        if (!b.rough) b.box(-0.5f, 1.75f, 1.66f, 1, 0.7f, 0.14f, 0xFFD25A);
        if (style == 6) b.on(0, 1.2f, -2.2f, 3.2f, 2.8f, 1.5f, 0x9A6A44).on(0, 3.9f, -2.2f, 3.8f, 1.1f, 1.1f, 0x5E9A6A).on(0, 1.5f, -3, 2, 1.3f, 0.4f, 0x7A5030);
        if (style == 3) b.on(0, 0.9f, 1.62f, 3, 2.6f, 0.2f, 0x4E3E36);
        for (int k = -1; k <= 1; k += 2) {
            float lift = k > 0 ? 30 + 5 * wave(t, 0.5f) : 14;
            b.push().move(k * 2.1f, 3.7f, 0.1f).turnZ(k * 9).turnX(-lift - 100 * Feel.jump(m) + step(t, m, k > 0 ? 0.5f : 0) * 0.6f - (m.mood == Motion.SCARED && k < 0 ? 70 : 0));
            b.on(k * 0.4f, -2, 0, 1.2f, 2.2f, 1.4f, coat);
            if (!b.rough) b.on(k * 0.4f, -2.2f, 0, 1.3f, 0.5f, 1.5f, dark);
            b.on(k * 0.4f, -2.9f, 0, 1, 0.8f, 1.1f, skin);
            if (k > 0 && !asleep) tool(b.move(0.4f, -2.5f, 0.5f).turnX(lift).skin(SMOOTH), t, style);
            b.pop();
        }
        b.push().move(0, 3.7f, 0.1f).turnX(asleep ? 14 : 13 * says * Math.max(0, wave(t, 1.3f))).turnZ(4 * wave(t, 0.18f));
        b.on(0, 0, 0, 4.8f, 3.4f, 4, skin);
        if (!b.rough) for (int k = -1; k <= 1; k += 2) b.on(k * 2.6f, 1, 0, 0.6f, 1.2f, 1.1f, skin).on(k * 1.95f, -0.3f, 1.3f, 1.1f, 2, 1.9f, beard);
        b.on(0, 0.3f, -1.95f, 4.4f, 3, 0.5f, beard);
        // the beard in steps, the moustache and the nose above it
        b.on(0, -0.5f, 1.75f, 4, 1.6f, 1.1f, beard).on(0, -1.5f, 1.8f, 2.9f, 1.1f, 0.9f, beard).on(0, -2.2f, 1.85f, 1.6f, 0.8f, 0.7f, shine);
        float talk = 0.22f * says * Math.abs(wave(t, 2.1f));
        for (int k = -1; k <= 1; k += 2) b.push().move(k * 0.85f, 0.95f - talk, 2.4f).turnZ(-k * 12).cube(0, 0, 0, 1.7f, 0.65f, 0.6f, shine).pop();
        b.on(0, 1, 2.6f, 1.4f, 1.3f, 1.3f, mix(skin, 0xE8705A, 0.3f));
        eyes(b, t, m, 1.35f, 2.15f, 2.02f, 0.28f, 211, 0xFFFFFF, 0x6A8AB0);
        if (m.mood != Motion.ANGRY && !b.rough) for (int k = -1; k <= 1; k += 2) b.box(k * 1.35f - 0.6f, 2.95f, 2, 1.2f, 0.35f, 0.25f, beard);
        cheeks(b, m, 1.9f, 1.3f, 2, 0.24f, 0xEE8A78);
        if (style == 1 && !b.rough) for (int k = -1; k <= 1; k += 2) b.pixels(RIM, k * 1.35f - 0.8f, 1.4f, 2.1f, 0.32f, 0.12f, 0xFFD25A);
        if (m.hat == null) cap(b, t, m, style, c);
        m.wearHat(b, t, 3.45f, -0.3f, 4.2f);
        b.pop();
        if (says > 0.05f) {
            float s = 0.3f * says;
            b.push().move(2.8f, 7.6f + 0.2f * wave(t, 0.9f), 1.2f).turnZ(5).pixels(HM, 0, 0, 0, s, 0.12f, 0xF6F2EA).pop();
        }
        b.pop();
        Feel.show(b, t, m, asleep ? 7.6f : 9);
        b.skin(GRAIN);
    }

    private static final String[] RIM = {"aaaaa", "a...a", "a...a", "a...a", "aaaaa"};

    /** The hat of the job; it stands on the head of the gnome. */
    private static void cap(Brush b, float t, Motion m, int style, int[] c) {
        int main = c[3], band = c[4], light = mix(main, 0xFFFFFF, 0.18f);
        b.push().move(0, 3.1f, 0);
        if (style == 2) {
            // the tall white one of a baker
            b.on(0, 0, 0, 4.9f, 1.2f, 4.1f, band).on(0, 1.1f, 0, 5.4f, 1.6f, 4.6f, main).on(-0.4f, 2.6f, 0, 4, 0.7f, 3.6f, main);
        } else if (style == 3) {
            // a leather cap with goggles
            b.on(0, 0, 0, 5, 1.1f, 4.2f, main).on(0, 1, 0, 4, 0.6f, 3.4f, light).on(0, 0.1f, 0, 5.1f, 0.5f, 4.3f, band);
            for (int k = -1; k <= 1; k += 2) b.skin(METAL).on(k * 1.1f, 0.1f, 2.2f, 1.6f, 1.2f, 0.5f, 0xB8C0CA).skin(GEM).on(k * 1.1f, 0.35f, 2.35f, 1, 0.7f, 0.3f, 0x8FE0F0).skin(SMOOTH);
        } else if (style == 5) {
            b.skin(METAL).on(0, 0, 0, 5.1f, 1.3f, 4.3f, main).on(0, 1.2f, 0, 4, 0.7f, 3.4f, light).on(0, 0, 0.5f, 5.6f, 0.4f, 5.4f, main).on(0, 0.5f, 2.3f, 1.7f, 1.3f, 0.6f, band).skin(SMOOTH);
            b.bright(true).on(0, 0.75f, 2.6f, 1.1f, 0.8f, 0.4f, 0xFFF6C0).bright(false);
            if (!b.rough) b.glow(0, 1.1f, 3.2f, 5, 0xFFE9A0, 0.6f);
        } else {
            // the pointed cap in steps; its end hangs over
            boolean wide = style == 4;
            if (wide) b.on(0, 0, 0, 7, 0.4f, 6.2f, main);
            b.on(0, 0, 0, 5.1f, 0.9f, 4.3f, style == 7 ? 0xFFFFFF : band).on(0, 0.8f, 0, 4.5f, 0.9f, 3.8f, main);
            b.move(0, 1.6f, 0).turnZ(-6 - 4 * m.swayX + 2 * wave(t, 0.4f)).on(0, 0, 0, 3.4f, 0.9f, 2.9f, light).move(0, 0.8f, 0).turnZ(-14 - 6 * m.swayX).on(0, 0, 0, 2.3f, 0.9f, 2, main);
            b.move(0, 0.8f, 0).turnZ(-32 - 8 * m.swayX + 4 * wave(t, 0.5f)).on(0, 0, 0, 1.3f, 1.1f, 1.2f, light);
            if (style == 7) b.cube(0, 1.5f, 0, 1.4f, 0xFFFFFF);
            else if (style == 1) b.skin(SMOOTH).cube(0, 1.3f, 0, 0.8f, band);
            else if (wide) b.push().move(-0.1f, 1, 0.8f).bright(true).pixels(GOLD_STAR, -0.75f, 0.2f, 0, 0.3f, 0.2f, 0xFFD25A).bright(false).pop();
        }
        b.pop().skin(SMOOTH);
    }

    /** What the gnome holds in its right hand; it stands upright around 0, 0, 0. */
    private static void tool(Brush b, float t, int style) {
        switch (style) {
            case 0 -> b.push().move(-0.3f, 0, 0.8f).turnZ(6 * wave(t, 0.4f)).on(0, -0.4f, 0, 1.7f, 1.6f, 1.5f, 0x7FA8B8).on(0, 1.1f, 0, 1.3f, 0.3f, 1.1f, 0x5E8494).bar(0.8f, 0.2f, 0, 2.1f, 1.4f, 0, 0.5f, 0x7FA8B8);
            case 1 -> solid(b.push().move(-1.2f, -0.2f, 0.9f).turnX(-18), BOOK, -0.6f, 0, 0, 0.42f, 0.6f, 0xA84A3E, 0xF6EED8, 0xC8BCA0);
            case 2 -> b.push().move(-0.4f, 0, 0.9f).skin(GRAIN).on(0, -0.1f, 0, 3, 0.9f, 1.3f, 0xD99A54).on(0, 0.7f, 0, 2.4f, 0.4f, 1, 0xECB870).box(-0.8f, 1.05f, -0.4f, 0.3f, 0.12f, 0.8f, 0xF8DCA8).box(0.3f, 1.05f, -0.4f, 0.3f, 0.12f, 0.8f, 0xF8DCA8);
            case 3 -> b.push().move(0, 0, 0.4f).turnZ(-10).skin(WOOD).on(0, -1, 0, 0.45f, 3, 0.45f, 0x8A5C38).skin(METAL).on(0, 1.8f, 0, 2.3f, 1.1f, 1.1f, 0xB8C0CA);
            case 4 -> {
                b.push().move(0, 0, 0.5f).skin(WOOD).on(0, -2, 0, 0.45f, 5.2f, 0.45f, 0x7A5240).skin(GEM).bright(true).cube(0, 3.8f, 0, 1.2f, 0x9AE8FF).bright(false);
                if (!b.rough) b.glow(0, 3.8f, 0, 5, 0x9AE8FF, 0.5f + 0.2f * wave(t, 0.6f));
            }
            case 5 -> b.push().move(0, 0, 0.4f).turnZ(-14).skin(WOOD).on(0, -1.2f, 0, 0.45f, 3.6f, 0.45f, 0x8A5C38).skin(METAL).on(0, 2.2f, 0, 1.4f, 0.7f, 0.7f, 0x9AA6B4).box(0.6f, 1.8f, -0.3f, 1, 0.7f, 0.6f, 0x9AA6B4).box(-1.6f, 1.8f, -0.3f, 1, 0.7f, 0.6f, 0x9AA6B4);
            case 6 -> b.push().move(0.1f, 0, 0.5f).skin(WOOD).on(0, -2.2f, 0, 0.5f, 6, 0.5f, 0x8A6444).box(-0.2f, 3.5f, -0.25f, 1.2f, 0.5f, 0.5f, 0x8A6444);
            default -> {
                float warm = 0.5f + 0.5f * wave(t, 0.7f);
                b.push().move(0.1f, -1.2f, 0.7f).skin(METAL).on(0, 0, 0, 1.5f, 0.35f, 1.5f, 0x4A4650).on(0, 1.7f, 0, 1.5f, 0.4f, 1.5f, 0x4A4650).skin(SMOOTH).bright(true).on(0, 0.3f, 0, 1, 1.45f, 1, mix(0xFFB43C, 0xFFE9A0, warm)).bright(false);
                if (!b.rough) b.glow(0, 1, 0, 5.5f, 0xFFB43C, 0.5f + 0.15f * warm);
            }
        }
        b.pop().skin(SMOOTH);
    }
}
