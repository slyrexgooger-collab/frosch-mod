package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Wings of feathers, skin, leaves and light. The body is the box from -4, -12, -2 to 4, 0, 2; its back looks to -z.
 * Their pictures are in {@link Sails}, wings that are built out of parts in {@link Frames}, bags and weapons in {@link Packs} and {@link Gear}.
 */
final class Wings {
    private Wings() {
    }

    /** Puts everything for the back on the list of the wardrobe. The first name is saved and sent to others: it never changes. */
    static void list() {
        Wardrobe.back("angel", "Angel", Wings::angel).style("White", 0xFFFFFF, 0xCBD4E8).style("Golden", 0xFFDF7A, 0xF2B438).style("Fallen", 0x3A3640, 0xE03C20).style("Rainbow", 0xFFB0C8, 0xB0D8FF)
                .style("Frost", 0xBFE9FF, 0x4A8CC8).style("Rose", 0xFFCFE2, 0xF7A3C6).style("Dawn", 0xFFC58A, 0xB4557A).style("Theme", 0x4ADE80);
        Wardrobe.back("raven", "Raven", Wings::raven).style("Night", 0x4A3C78, 0x1A142E).style("Crow", 0x2B3A58, 0x10141F).style("Blood", 0xC93A44, 0x1C0C12).style("Magpie", 0xF4F7FA, 0x3FB6B0).style("White", 0xDADDE6, 0x80879C);
        Wardrobe.back("dragon", "Dragon", Wings::dragon).style("Red", 0xD23B2C, 0xFFB03C).style("Blue", 0x2E78D8, 0x8CF0FF).style("Green", 0x3FAE3E, 0xE8FF7A).style("Gold", 0xF2B630, 0xFFFAD0)
                .style("White", 0xDDE4F0, 0xBFEFFF).style("Black", 0x302C3A, 0xFF3A3A).style("Theme", 0x4ADE80);
        Wardrobe.back("ender", "Ender dragon", Wings::ender).style("Ender", 0x2E2638, 0xD06BFF).style("Chorus", 0x8A5E9A, 0xF2D0FF).style("End stone", 0xDCDCA0, 0xC77BFF).style("Void", 0x16204A, 0x5CE0FF).style("Crystal", 0xF08AD8, 0xFFFFFF);
        Wardrobe.back("swamp", "Swamp dragon", Wings::swamp).style("Swamp", 0x37B070, 0xD8FF6A).style("Mud", 0x7E5E3C, 0xC8E05A).style("Mangrove", 0x9A4430, 0x8CF07A).style("Lush", 0x5C9A34, 0xFFC04A).style("Toxic", 0x8CE82A, 0xF4FFB0);
        Wardrobe.back("phoenix", "Phoenix", Wings::phoenix).style("Fire", 0xFFB02A, 0xE8420E).style("Soul fire", 0x4FE0EA, 0x1A6CC0).style("Ash", 0x6A626C, 0xF0642A).style("Golden", 0xFFE070, 0xE89410)
                .style("Toxic", 0x86E83C, 0x148C40).style("Pink", 0xFF86C4, 0xC42A94);
        Wardrobe.back("galaxy", "Galaxy", Wings::galaxy).style("Nebula", 0x8A3CE0, 0x1C1050).style("Red nebula", 0xE0405A, 0x340C34).style("Comet", 0x4AB0F0, 0x0E1E58).style("Black hole", 0x14101E, 0xFFA23A)
                .style("Aurora", 0x2EC8A0, 0x2A5AA8).style("Theme", 0x4ADE80, 0x101018);
        Wardrobe.back("blades", "Blades", Frames::blades).style("Theme", 0x4ADE80).style("Steel", 0xC8D0DC, 0x6A7284).style("Gold", 0xFFD64A, 0xC88A1E).style("Diamond", 0x5CE8DC, 0x2A9C98).style("Netherite", 0x4A444C, 0x8C6A5A).style("Laser", 0xFF4A5E, 0xFFFFFF);
        Wardrobe.back("neon", "Neon", Wings::neon).style("Theme", 0x4ADE80).style("Cyan", 0x2AE8FF).style("Pink", 0xFF4FC0).style("Green", 0x5CFF4A).style("Sunset", 0xFF8A3A, 0xFF3A9C).style("RGB", 0xFF4A4A, 0x4A7CFF).style("White", 0xFFFFFF);
        Wardrobe.back("ice", "Ice", Wings::ice).style("Ice", 0xC8ECFF, 0x8CCBF4).style("Blue ice", 0x6AAEF8, 0x3C78D8).style("Rose", 0xFFD0E4, 0xF09CC0).style("Mint", 0xC0FFE8, 0x7CE0C0).style("Ember", 0xFFB060, 0xD85A30).style("Black ice", 0x3A4668, 0x1C2238).style("Theme", 0x4ADE80);
        Wardrobe.back("butterfly", "Butterfly", Wings::butterfly).style("Blue morpho", 0x2FA0FF, 0x0C1028).style("Monarch", 0xFF9020, 0x1C100C).style("Luna moth", 0xC0F0B0, 0x5E9C7C).style("Cherry", 0xFFBCD8, 0x8C2C58)
                .style("Swallowtail", 0xFFE04A, 0x17130C).style("Emerald", 0x4AD86A, 0x08241E).style("Theme", 0x4ADE80, 0x101018);
        Wardrobe.back("fairy", "Fairy", Wings::fairy).style("Fairy", 0xB8FFE4).style("Pixie", 0xFFB8E4).style("Dragonfly", 0x5AC8FF, 0x2A6CC0).style("Firefly", 0xFFE27A, 0xF29A2E).style("Night", 0xA88CFF, 0x4A2CA0).style("Theme", 0x4ADE80);
        Wardrobe.back("leaves", "Leaves", Wings::leaves).style("Oak", 0x6CC24A, 0x1F5E2A).style("Cherry", 0xFFB8D6, 0xA84878).style("Autumn", 0xF29A2E, 0x7E2A14).style("Azalea", 0x7AA83C, 0xF07AC8).style("Snowy", 0xDCEEF4, 0x4E7C86)
                .style("Pale oak", 0xC4C8C2, 0x5E625E).style("Theme", 0x4ADE80);
        Wardrobe.back("jetpack", "Jetpack", Packs::jet).style("Rocket", 0xD8DEE9, 0xE23B3B).style("TNT", 0xD8392A, 0xF2F0E8).style("Firework", 0xEFEAE0, 0x3A78E0).style("Frogs", 0x4ADE80, 0xE8FBD0).style("Copper", 0xD0744E, 0x52A284).style("Soul fire", 0x5A4638, 0x4FE0EA)
                .style("Netherite", 0x4A444C, 0xE2B04A).style("Theme", 0x4ADE80);
        Wardrobe.back("bones", "Bone wings", Frames::bones).style("Skeleton", 0xF2ECDC, 0x4FF0C8).style("Wither", 0x3A3640, 0x8C8CA8).style("Golden", 0xFFD75A, 0xFFF0A0).style("Blood", 0xE8DCC8, 0xFF3A3A).style("Soul", 0xCFE4E8, 0x3AD8FF).style("Theme", 0x4ADE80);
        Wardrobe.back("mecha", "Mecha wings", Frames::mecha).style("White", 0xE6EAF2, 0x363C4C).style("Stealth", 0x3A3E4A, 0x14161C).style("Racer", 0xE23B3B, 0xF4F4F4).style("Gold", 0xFFCF4A, 0x4A3218).style("Forest", 0x5E8C4A, 0x26341E).style("Copper", 0xE08A5A, 0x5AA890);
        Wardrobe.back("amethyst", "Amethyst wings", Frames::amethyst).style("Amethyst", 0xA25BF0).style("Emerald", 0x2ED07A).style("Ruby", 0xE8324A).style("Diamond", 0x5CE8E8).style("Quartz", 0xF4ECE4).style("Obsidian", 0x3A2A5A).style("Theme", 0x4ADE80);
        Wardrobe.back("storm", "Lightning wings", Frames::storm).style("Lightning", 0x7FB4FF).style("Thunder", 0xFFD84A).style("Ender", 0xC77BFF).style("Red", 0xFF5A4A).style("Soul", 0x4AF0E0).style("Theme", 0x4ADE80);
        Packs.list();
        Wardrobe.back("bee", "Bee wings", Wings::bee).style("Honey", 0xFFC93A, 0x4A2F1C).style("Angry", 0xF25A3A, 0x3A1412).style("Pollen", 0xFFE9A0, 0xF2A83A).style("Bumble", 0x2A2420, 0xFFB02A).style("Carpenter", 0x3A4A8C, 0x14182C).style("Frog", 0x4ADE80, 0x1B6B3A).fresh();
        Wardrobe.back("allay", "Allay wings", Wings::allay).style("Allay", 0x8ADFFF).style("Vex", 0xB8C8DC, 0xD84A4A).style("Rose", 0xFFA8CC).style("Golden", 0xFFDC6A).style("Mint", 0x8CF0C0).style("Theme", 0x4ADE80).fresh();
        Gear.list();
    }

    /** Where the wings grow out of the back. */
    static final float Y = -2.6f, Z = -2.5f;

    /**
     * How a pair of wings hangs on the back: where it grows out, how far it points backwards while resting, how far it
     * beats, how much its tips go up and down, and how much every part bends against the one before it.
     */
    record Joint(float x, float y, float open, float swing, float lift, float bend) {
    }

    static final Joint BIRD = new Joint(1.6f, -4.6f, 26, 24, 12, 8);

    /** What is painted on a wing: called for both sides, x goes outwards. bend: how far its parts turn right now. */
    interface Wing {
        void paint(int side, float bend);
    }

    /**
     * Both wings. While standing they breathe and now and then they shake; in the air they beat, with some speed they glide,
     * and in a long fall the wind pushes them up. In a curve the outer one goes up.
     */
    static void pair(Brush b, float t, Motion m, Joint j, Wing w) {
        float glide = m.air * part(m.speed, 0.7f, 1) * part(m.rise, 3, -2), fall = m.air * part(m.rise, -9, -20) * (1 - glide);
        float power = (0.32f + 0.68f * m.air) * (1 - 0.7f * glide) * (1 - 0.6f * fall);
        float shake = (1 - m.air) * hill(part(fract(t * 0.09f + 0.4f), 0, 0.06f)) * 5 * wave(t, 6.5f) + fall * 3 * wave(t, 5);
        float back = j.open * (1 - 0.7f * glide) + 10 * Math.max(0, m.swayZ) * (1 - m.air) + 12 * fall + j.swing * power * wave(m.beats, 1);
        float up = j.lift * power * wave(m.beats - 0.2f, 1) + 5 * m.air + 24 * fall + shake;
        float bend = j.bend * (1 - 0.4f * glide) + j.bend * 1.5f * power * wave(m.beats - 0.17f, 1) + 6 * fall;
        for (int side = -1; side <= 1; side += 2) {
            b.push().move(side * j.x, j.y, Z).size(side, 1, 1).turnY(back).turnZ(up + side * 9 * m.swayX);
            w.paint(side, bend);
            b.pop();
        }
    }

    // ---------- feathers ----------

    private static final int[] RAINBOW = {0xFF9EBB, 0xFFC08A, 0xFFE98A, 0xA8EFA0, 0x8ADFF2, 0xA0B4FF, 0xDCA0F8, 0xFF9EBB};
    private static final int[] WHITE = {0xFFFFFF, 0xE8EDF7, 0xCBD4E8, 0x9AA8C8}, GOLDEN = {0xFFF7CC, 0xFFDF7A, 0xF2B438, 0xB97A16},
            FALLEN = {0x6A6472, 0x45404E, 0x302C38, 0x18161E}, FROST = {0xF4FDFF, 0xBFE9FF, 0x86C8F2, 0x4A8CC8}, ROSE = {0xFFF2F7, 0xFFCFE2, 0xF7A3C6, 0xC96A98},
            DAWN = {0xFFF3D6, 0xFFC58A, 0xF58A7A, 0xB4557A};

    static void angel(Brush b, float t, Motion m) {
        int[] c = m.palette(WHITE, GOLDEN, FALLEN, WHITE, FROST, ROSE, DAWN, tones(m.color));
        boolean fallen = c == FALLEN;
        b.skin(SMOOTH).bright(!fallen);
        pair(b, t, m, BIRD, (side, bend) -> {
            if (fallen) Sails.TORN.paint(b, bend, 0.6f, c[0], c[1], c[2], c[3], mix(0xFF6A2A, 0xB01E1E, 0.5f + 0.5f * wave(t, 0.35f)));
            else if (m.style == 3) Sails.ANGEL.paint(b, bend, 0.6f, (tone, x, y) -> mix(ramp(RAINBOW, fract((x + 21 - y) / 48 - t * 0.05f)), tone == 3 ? 0x7A6AA8 : 0xFFFFFF, tone == 0 ? 0.55f : tone == 3 ? 0.4f : 0));
            else Sails.ANGEL.paint(b, bend, 0.6f, c);
        });
        shoulders(b, c);
        b.bright(false);
        feathers(b, t, 3, c);
        for (int i = 0; i < 5; i++) glint(b, t, i, fallen ? 0xFF7A3A : 0xFFF3C4);
        b.skin(GRAIN);
    }

    /** Five tones of one color, from light to dark. */
    static int[] tones(int color) {
        return new int[]{mix(color, 0xFFFFFF, 0.75f), mix(color, 0xFFFFFF, 0.4f), color, shade(color, 0.6f), shade(color, 0.4f)};
    }

    /** Small feathers on the shoulder blades, so that the wings do not grow out of nothing. */
    private static void shoulders(Brush b, int[] c) {
        if (b.rough) return;
        for (int s = -1; s <= 1; s += 2) {
            b.cube(s * 1.9f, -4.6f, -2.8f, 2.6f, 5, 1.2f, c[1]);
            b.cube(s * 1.8f, -5.4f, -3.3f, 1.8f, 3.6f, 1, c[0]);
        }
    }

    private static final int[] NIGHT = {0x7A62B8, 0x4A3C78, 0x2F2650, 0x1A142E, 0x100C1E}, CROW = {0x4C6E9C, 0x2B3A58, 0x1C2438, 0x10141F, 0x0A0C14}, BLOOD = {0xC93A44, 0x5C1C28, 0x34141C, 0x1C0C12, 0x12080C},
            MAGPIE = {0x3FB6B0, 0xF4F7FA, 0x26304A, 0x151A28, 0x0C0F18}, PALE = {0xFFFFFF, 0xDADDE6, 0xB4B9C8, 0x80879C, 0x646B80};

    static void raven(Brush b, float t, Motion m) {
        int[] c = m.palette(NIGHT, CROW, BLOOD, MAGPIE, PALE);
        b.skin(SMOOTH);
        pair(b, t, m, BIRD, (side, bend) -> Sails.RAVEN.paint(b, bend, 0.6f, c));
        shoulders(b, new int[]{c[1], c[2]});
        feathers(b, t, 3, c);
        smoke(b, t, m.pick(0x9A5CFF, 0x4C8CD8, 0xE0303C, 0x3FB6B0, 0xC8D0E4));
        b.skin(GRAIN);
    }

    private static final int[] FIRE = {0xFFFCE0, 0xFFE25A, 0xFFB02A, 0xFF7A18, 0xE8420E, 0xA8200C}, SOUL = {0xF2FFFF, 0xA8FBF6, 0x4FE0EA, 0x22AEDC, 0x1A6CC0, 0x123C86},
            ASH = {0xFFB04A, 0xF0642A, 0x8A8088, 0x6A626C, 0x4C4650, 0x322E38}, SUN = {0xFFFFFF, 0xFFF6BE, 0xFFE070, 0xFFC032, 0xE89410, 0xB06408},
            TOXIC = {0xF8FFD8, 0xD2FA62, 0x86E83C, 0x3CC83C, 0x148C40, 0x0C5434}, PINK = {0xFFF6FA, 0xFFC2E2, 0xFF86C4, 0xF84EA8, 0xC42A94, 0x7E1A78};

    static void phoenix(Brush b, float t, Motion m) {
        int[] c = m.palette(FIRE, SOUL, ASH, SUN, TOXIC, PINK);
        b.skin(SMOOTH).bright(true);
        // hot at the arm and cooler at the tips; waves of heat run outwards
        pair(b, t, m, BIRD, (side, bend) -> Sails.PHOENIX.paint(b, bend, 0.6f, (tone, x, y) -> {
            float far = (x * 0.8f + Math.max(0, 17 - y) * 0.9f) / 30, heat = 0.09f * wave(t - far * 1.3f + side * 0.1f, 0.9f) + 0.1f * (noise(x * 0.4f + t * 2, (int) y) - 0.5f);
            return ramp(c, far * 0.95f + heat + (tone == 3 ? 0.22f : tone == 0 ? -0.06f : 0));
        }));
        shoulders(b, c);
        // sparks fly off the tips
        for (int i = 0; i < (b.rough ? 8 : 18); i++) {
            float p = fract(t * rnd(i, 0.5f, 0.9f) + rnd(i + 7)), x = (4 + 22 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1), y = Y - 4 + 11 * rnd(i + 50) - Math.abs(x) * 0.1f;
            float old = b.fade(1 - p);
            b.cube(x + wave(t + i, 0.6f), y + p * 7, Z - 2 - Math.abs(x) * 0.35f - p * 3, p < 0.5f ? 0.8f : 0.5f, ramp(c, 0.1f + p * 0.6f));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    /** The stars of the galaxy wing in the pixels of its picture, with their size, and which of them are joined. */
    private static final float[][] STARS = {{1.5f, 7.5f, 1.1f}, {5, 13.4f, 1}, {10.6f, 18.8f, 1.6f}, {20, 19.4f, 1.1f}, {27.4f, 17.2f, 1.4f}, {24, 10.6f, 1}, {18, 6.4f, 1.3f}, {10, 2.8f, 1}};
    private static final int[][] JOINED = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {3, 6}, {2, 7}};
    private static final int[] NEBULA = {0xF08CFF, 0x9A46EE, 0x4A24A4, 0x1C1050}, EMBER = {0xFFA070, 0xE0405A, 0x8A1C50, 0x340C34}, COMET = {0xC0F8FF, 0x4AB0F0, 0x2458B8, 0x0E1E58},
            HOLE = {0x6A4A5A, 0x2A2238, 0x14101E, 0x08060E}, AURORA = {0x9CFFC8, 0x2EC8A0, 0x2A5AA8, 0x181C58};

    /** A piece of the night sky: the clouds drift, the stars twinkle and are joined to a picture. */
    static void galaxy(Brush b, float t, Motion m) {
        int[] c = m.palette(NEBULA, EMBER, COMET, HOLE, AURORA, new int[]{mix(m.color, 0xFFFFFF, 0.5f), m.color, shade(m.color, 0.45f), shade(m.color, 0.2f)});
        int rim = m.pick(0xD0A8FF, 0xFFC0A0, 0xE0FBFF, 0xFFA23A, 0xC8FFE0, mix(m.color, 0xFFFFFF, 0.6f));
        b.skin(SMOOTH).bright(true);
        pair(b, t, m, BIRD, (side, bend) -> Sails.GALAXY.paint(b, bend, 0.5f, (tone, x, y) -> {
            if (tone == 4) return mix(rim, c[1], 0.3f + 0.3f * wave(t - x * 0.03f, 0.4f));
            int sky = ramp(c, Math.min(tone, 3) / 3f + 0.2f * wave(t * 0.13f + x * 0.035f - y * 0.05f, 1));
            return tone == 5 ? mix(sky, 0xFFFFFF, 0.25f + hill(fract(t * 0.4f + rnd((int) (x * 5 + y * 77))))) : sky;
        }, b.rough ? null : s -> {
            for (int[] q : JOINED) s.bone(STARS[q[0]][0], STARS[q[0]][1], STARS[q[1]][0], STARS[q[1]][1], 0.3f, 1.2f, rim);
            for (int i = 0; i < STARS.length; i++) s.knob(STARS[i][0], STARS[i][1], STARS[i][2] * (1.1f + 0.35f * wave(t + i * 0.37f, 0.5f)), 0xFFFFFF);
        }));
        b.push().move(0, -5, -3.3f);
        if (m.style == 3) {
            // the black hole with its glowing ring
            b.cube(0, 0, 0, 3.4f, 3.4f, 1.4f, 0x08060E).turnX(62).turnY(t * 90);
            for (int i = 0; i < 10; i++) b.push().turnY(i * 36).cube(0, 0, 3.6f, 1.5f, 0.5f, 0.9f, ramp(EMBER, i / 12f)).pop();
        } else b.pic(GLINT, 7 + wave(t, 0.5f), 7 + wave(t, 0.5f), rim);
        b.pop().bright(false).skin(GRAIN);
    }

    // ---------- skin ----------

    private static final Joint LEATHER = new Joint(1, -4.4f, 24, 28, 10, 11);
    /** The fingers of a dragon wing in the pixels of its picture. They all start at the wrist. */
    private static final float WRIST_X = 12.7f, WRIST_Y = 22.6f;
    private static final float[][] FINGERS = {{30.8f, 22.5f}, {30.6f, 11.6f}, {23.2f, 3.2f}, {13.4f, 0.6f}, {1.4f, 1.8f}};

    /**
     * @param c    the skin from light to dark, the bones, the glowing edge
     * @param horn color of the claws
     * @param old  with holes in the skin and moss on the bones
     */
    private static void dragon(Brush b, float t, Motion m, int[] c, int horn, boolean old) {
        int glow = mix(c[4], c[2], 0.3f + 0.3f * wave(t, 0.4f)), bone = c[3], arm = mix(c[3], c[1], 0.35f);
        pair(b, t, m, LEATHER, (side, bend) -> Sails.DRAGON.paint(b, bend, 0.5f, (tone, x, y) -> tone == 4 ? glow : old && tone < 2 && x > 6 && rnd((int) (x * 14 + y * 62)) < 0.1f ? 0x01000000 : c[tone], s -> {
            b.skin(SCALES);
            s.bone(0, 10, WRIST_X, WRIST_Y, 2.2f, 2.2f, arm);
            if (!b.rough) {
                for (float[] f : FINGERS) s.bone(WRIST_X, WRIST_Y, f[0], f[1], 1.1f, 1.2f, bone);
                s.knob(WRIST_X, WRIST_Y, 2.8f, arm);
                s.horn(WRIST_X, WRIST_Y + 1, -14, 1.7f, 3.8f, horn);
                s.horn(30.6f, 22.4f, -95, 1.2f, 2.2f, horn);
                s.horn(30.4f, 11.8f, -122, 1.2f, 2.2f, horn);
                s.horn(5.4f, 16.4f, 38, 1.1f, 1.8f, horn);
                if (old) for (int i = 0; i < 4; i++) {
                    // moss that hangs down and swings
                    float x = 4 + i * 6.4f, y = i == 0 ? 13 : 21.6f - i, h = 4 + 3 * rnd(i + 5);
                    s.bone(x, y, x + 0.6f * wave(t + i * 0.3f, 0.4f) + 1.5f * m.swayX, y - h, 0.8f, 1.6f, i % 2 == 0 ? 0x4E8A2E : 0x6FAE3A);
                }
            }
            b.skin(GRAIN);
        }));
        if (b.rough) return;
        // a plate with spikes along the spine
        b.skin(SCALES).cube(0, -5, -2.8f, 3, 7, 1.2f, c[2]);
        for (int i = 0; i < 3; i++) {
            b.push().move(0, -2.6f - i * 2.3f, -3.3f).turnX(-70);
            b.taper(0, 0, 0, 1.3f, 1.3f, 2.2f, 0, 0, horn);
            b.pop();
        }
        b.skin(GRAIN);
    }

    static void dragon(Brush b, float t, Motion m) {
        int[] c = tones(m.color);
        dragon(b, t, m, m.palette(new int[]{0xF2604A, 0xD23B2C, 0x9C2420, 0x5E1A16, 0xFFB03C}, new int[]{0x5AA8F2, 0x2E78D8, 0x1E4FA0, 0x16305E, 0x8CF0FF}, new int[]{0x7ADB5A, 0x3FAE3E, 0x26782E, 0x174A22, 0xE8FF7A},
                new int[]{0xFFE27A, 0xF2B630, 0xBC7C18, 0x7A4E10, 0xFFFAD0}, new int[]{0xFFFFFF, 0xDDE4F0, 0xAEBBD2, 0x7C8AA4, 0xBFEFFF}, new int[]{0x4A4654, 0x302C3A, 0x1E1A26, 0x14111A, 0xFF3A3A},
                new int[]{c[1], c[2], c[3], c[4], c[0]}), m.pick(0xF2E2BC, 0xE4F0FF, 0xF4F0C8, 0xFFFFFF, 0x5A6684, 0xB02020, 0xF4F4F4), false);
    }

    static void ender(Brush b, float t, Motion m) {
        dragon(b, t, m, m.palette(new int[]{0x4E4260, 0x322A40, 0x1E1828, 0x15101C, 0xD06BFF}, new int[]{0xB48CC0, 0x8A5E9A, 0x5E3C70, 0x442C54, 0xF2D0FF}, new int[]{0xF4F4C4, 0xDCDCA0, 0xB0B078, 0x84845A, 0xC77BFF},
                new int[]{0x2A3A6A, 0x16204A, 0x0C1230, 0x0A0E24, 0x5CE0FF}, new int[]{0xFFC8F0, 0xF08AD8, 0xB050A8, 0x743A78, 0xFFFFFF}), m.pick(0xB8B4C0, 0xF4E4F8, 0x6A4A8C, 0x5CE0FF, 0xF4F8FF), false);
        smoke(b, t, m.pick(0xE08CFF, 0xE0A8F0, 0xC77BFF, 0x5CE0FF, 0xFFC8F0));
    }

    static void swamp(Brush b, float t, Motion m) {
        dragon(b, t, m, m.palette(new int[]{0x5CE09A, 0x37B070, 0x237A50, 0x17503A, 0xD8FF6A}, new int[]{0xA88458, 0x7E5E3C, 0x583F28, 0x3A2A1C, 0xC8E05A}, new int[]{0xC86A4A, 0x9A4430, 0x6A2C22, 0x46201A, 0x8CF07A},
                new int[]{0x8CC850, 0x5C9A34, 0x3C6E26, 0x5A4028, 0xFFC04A}, new int[]{0xC8FF5A, 0x8CE82A, 0x4CAA1E, 0x246A1A, 0xF4FFB0}), 0xE4E0B8, true);
        // fireflies around them
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 3 : 7); i++) {
            float a = t * 0.3f + i * 1.7f, on = Math.max(0, wave(t + rnd(i), 0.5f)), x = 17 * wave(a * 1.3f + i, 0.16f), y = Y - 2 + 8 * wave(a * 1.9f + i * 2, 0.16f);
            b.cube(x, y, Z - 6 - 2 * wave(a, 0.16f), 0.6f, mix(0x3A5A1A, m.pick(0xF0FF8A, 0xF0FF8A, 0xB8FF9A, 0xFFD27A, 0xF4FFB0), on));
        }
        b.bright(false).skin(GRAIN);
    }

    // ---------- insects ----------

    private static final Joint FLY = new Joint(0.8f, -4.4f, 28, 30, 5, 6);

    static void butterfly(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0x7CE4FF, 0x2FA0FF, 0x2458E8, 0x0C1028, 0xFFFFFF, 0xFFB25A}, new int[]{0xFFC85A, 0xFF9020, 0xE8600C, 0x1C100C, 0xFFFFFF, 0xFFE0A0}, new int[]{0xF0FFE0, 0xC0F0B0, 0x94DCA0, 0x5E9C7C, 0xFFF2B0, 0xC86AA0},
                new int[]{0xFFF0F6, 0xFFBCD8, 0xF788B4, 0x8C2C58, 0xFFFFFF, 0xFFE27A}, new int[]{0xFFF6B8, 0xFFE04A, 0xF2BC20, 0x17130C, 0x5AB4FF, 0xFF5A3A}, new int[]{0xC8FF9A, 0x4AD86A, 0x14905A, 0x08241E, 0xEAFFF0, 0xFFD23A},
                new int[]{mix(m.color, 0xFFFFFF, 0.6f), m.color, shade(m.color, 0.7f), 0x101018, 0xFFFFFF, mix(m.color, 0xFFFFFF, 0.8f)});
        boolean tails = m.style == 2 || m.style == 4;
        b.bright(true).skin(SMOOTH);
        pair(b, t, m, FLY, (side, bend) -> {
            b.push().size(0.9f);
            Sails.BUTTERFLY.paint(b, bend, 0.5f, (tone, x, y) -> c[tone], s -> {
                if (!tails) return;
                float swing = wave(t + side * 0.1f, 0.5f) + 2 * m.swayX;
                s.bone(17.6f, 1.2f, 18.6f + swing, -6, 1.6f, 0.5f, c[3]);
                s.knob(18.6f + swing, -6.6f, 2.4f, c[1]);
            });
            b.pop();
        });
        b.bright(false);
        thorax(b, c[3], mix(c[3], c[1], 0.3f));
        dust(b, t, c[0], 0xFFFFFF);
    }

    /** The furry body between the wings of an insect. */
    private static void thorax(Brush b, int dark, int light) {
        if (b.rough) return;
        b.skin(FUR).cube(0, -3.4f, -3, 2.2f, 2.6f, 1.6f, light).cube(0, -6, -3, 1.8f, 2.8f, 1.5f, dark).cube(0, -8.6f, -2.8f, 1.3f, 2.4f, 1.1f, light).skin(GRAIN);
    }

    /**
     * Two pairs of thin wings that whir. A weak second picture of each one shows where it just was.
     *
     * @param upper  how far the upper ones point up, in degrees, and the lower ones down
     * @param perSec beats a second
     * @param c      rim, skin and veins
     */
    private static void whir(Brush b, float t, Motion m, Sail wing, float y, float upper, float lower, float size, float thin, float perSec, int... c) {
        float fall = m.air * part(m.rise, -9, -20) * 24;
        b.bright(true).skin(SMOOTH);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 2; i++) for (int k = b.rough ? 0 : 1; k >= 0; k--) {
            float s = wave(t - k * 0.35f / perSec, perSec) * (i == 0 ? 1 : -1), old = b.fade(k == 0 ? 1 : 0.4f), w = size * (i == 0 ? 1 : 0.72f);
            b.push().move(side * 0.9f, y - i * 1.6f, Z - 0.1f * i).size(side * w, w * thin, 1).turnY(24 + 10 * Math.max(0, m.swayZ) + (9 + 9 * m.air) * s).turnZ((i == 0 ? upper : -lower) + fall + side * 8 * m.swayX);
            wing.paint(b, 0, 0, c);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void fairy(Brush b, float t, Motion m) {
        int c = m.pick(0xB8FFE4, 0xFFB8E4, 0x7CD4FF, 0xFFE27A, 0xB49CFF, m.color);
        boolean long_ = m.style == 2;
        whir(b, t, m, Sails.GAUZE, -3.6f, long_ ? 14 : 30, long_ ? 6 : 24, long_ ? 1.15f : 1, long_ ? 0.72f : 1.1f, 3.4f + 4 * m.air, mix(c, 0xFFFFFF, 0.65f), alpha(c, 0.42f), alpha(mix(c, 0xFFFFFF, 0.45f), 0.8f));
        halo(b, 0, -4.4f, -2.9f, 11, c, 0.7f);
        if (long_) thorax(b, 0x1E4C8C, 0x3A7CC8);
        else b.bright(true).skin(SMOOTH).cube(0, -4.2f, -2.9f, 1.6f, 2.8f, 1, mix(c, 0xFFFFFF, 0.6f)).bright(false).skin(GRAIN);
        dust(b, t, c, mix(c, 0xFFFFFF, 0.6f));
    }

    static void bee(Brush b, float t, Motion m) {
        int c = m.pick(0xFFC93A, 0xF25A3A, 0xFFDF7A, 0x2A2420, 0x3A4A8C, 0x4ADE80), d = m.pick(0x4A2F1C, 0x3A1412, 0xB87428, 0xFFB02A, 0x14182C, 0x1B6B3A), light = mix(c, 0xFFFFFF, 0.3f);
        whir(b, t, m, Sails.BEE, -2.8f, 26, 14, 1.35f, 1.1f, 6.5f + 3 * m.air, 0xF4FCFF, 0x8CD4EEFF, 0xC0A8D0E8);
        // the striped end of the bee points down and wiggles
        b.push().move(0, -5.2f, -2.2f).turnX(38 + 3 * wave(t, 1.1f)).turnY(4 * wave(t, 0.7f)).skin(FUR);
        b.cube(0, -0.6f, -1, 5.4f, 4.8f, 2.4f, c).cube(0, -0.6f, -2.9f, 5.6f, 5, 1.4f, d).cube(0, -0.6f, -4.3f, 5, 4.4f, 1.4f, light).cube(0, -0.6f, -5.6f, 4.2f, 3.6f, 1.2f, d).cube(0, -0.6f, -6.6f, 2.8f, 2.4f, 0.9f, c);
        b.skin(SMOOTH).cube(0, -0.6f, -7.6f, 0.7f, 0.7f, 1.2f, 0x2A2024).cube(0, -0.6f, -8.5f, 0.35f, 0.35f, 0.8f, 0x14101A);
        b.pop().skin(FUR).cube(0, -3.2f, -3, 4, 2.6f, 1.6f, light).skin(SMOOTH).bright(true);
        // pollen
        for (int i = 0; i < (b.rough ? 0 : 6); i++) {
            float p = fract(t * 0.3f + rnd(i + 3)), old = b.fade(hill(p) * 2);
            b.cube(8 * (rnd(i + 9) - 0.5f) + wave(t + i, 0.5f), -6 - p * 9, -8 - 3 * rnd(i), 0.6f, m.style == 1 ? 0xFF7A5A : 0xFFE27A);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void allay(Brush b, float t, Motion m) {
        int c = m.pick(0x5CC8FF, 0xA8BCD4, 0xFF8ABC, 0xFFC93A, 0x5CE0A4, m.color), l = mix(c, 0xFFFFFF, 0.6f), heart = m.style == 1 ? 0xE04848 : 0xFFFFFF;
        float beat = wave(t, 1.6f + 2.4f * m.air);
        b.bright(true).skin(SMOOTH);
        for (int side = -1; side <= 1; side += 2) for (int k = b.rough ? 1 : 2; k >= 1; k--) {
            // a bigger, weaker one behind it is its glow
            float old = b.fade(k == 1 ? 1 : 0.35f);
            b.push().move(side * 0.9f, -4.4f, Z - 0.2f * k).size(side * (1.05f + 0.16f * k), 1.05f + 0.16f * k, 1).turnY(24 + 10 * Math.max(0, m.swayZ) + 13 * beat).turnZ(16 + 6 * wave(t - 0.1f, 1.6f + 2.4f * m.air) + 22 * m.air * part(m.rise, -9, -20) + side * 8 * m.swayX);
            Sails.ALLAY.paint(b, 7 * wave(t - 0.14f, 1.6f + 2.4f * m.air), 0, l, alpha(c, 0.6f), alpha(mix(c, 0xFFFFFF, 0.3f), 0.72f), mix(heart, c, 0.2f + 0.2f * wave(t, 0.6f)));
            b.pop();
            b.unfade(old);
        }
        b.cube(0, -4.6f, -2.9f, 1.8f, 3.2f, 1.1f, l).bright(false);
        halo(b, 0, -4.6f, -3.6f, 12, c, 0.6f);
        // it loves music
        for (int i = 0; i < (b.rough ? 0 : 3); i++) {
            float p = fract(t * 0.22f + i / 3f), old = b.fade(hill(p) * 2.5f);
            b.push().move((i - 1) * 9 + 1.5f * wave(t + i, 0.6f), -4 + 14 * p, -7).bright(true).pic(i == 1 ? NOTES : NOTE, 2.6f, 2.8f, l).bright(false).pop();
            b.unfade(old);
        }
        dust(b, t, c, 0xFFFFFF);
    }

    // ---------- leaves, ice and light ----------

    private static final Joint STIFF = new Joint(0.9f, -4.4f, 24, 20, 7, 8);

    static void leaves(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0xB8F08A, 0x6CC24A, 0x3F9A3A, 0x1F5E2A}, new int[]{0xFFF0F6, 0xFFB8D6, 0xF08AB8, 0xA84878}, new int[]{0xFFE08A, 0xF29A2E, 0xD85A1E, 0x7E2A14}, new int[]{0xC8F088, 0x7AA83C, 0x56842E, 0x34521E},
                new int[]{0xFFFFFF, 0xDCEEF4, 0x9CC4CC, 0x4E7C86}, new int[]{0xF0F2EE, 0xC4C8C2, 0x9A9E9A, 0x5E625E}, tones(m.color));
        int twig = m.pick(0x7A5A34, 0x5A2C34, 0x5E3E24, 0x7A6238, 0x6A5444, 0x8C8880, 0x6A5034), r = Sails.LEAVES.rootY;
        pair(b, t, m, STIFF, (side, bend) -> Sails.LEAVES.paint(b, bend, 0.5f, (tone, x, y) -> c[tone], s -> {
            // the twigs they hang on
            b.skin(WOOD);
            s.bone(0, r, 20, r + 12.4f, 1, 1.3f, twig);
            s.bone(0, r, 11.4f, r - 9.2f, 0.9f, 1.2f, twig);
            if (m.style == 3 && !b.rough) for (int i = 0; i < 4; i++) {
                float x = 5 + i * 4.6f, y = i == 1 ? r - 5 : r + 4 + i * 2.4f;
                s.knob(x, y, 2, 0xF07AC8);
                s.knob(x, y, 2.4f * 0.45f + 1.1f, 0xFFE27A);
            }
            b.skin(GRAIN);
        }));
        if (!b.rough) b.skin(WOOD).cube(0, -4.6f, -2.8f, 2.2f, 5.6f, 1.2f, twig).cube(0.3f, -7.8f, -2.7f, 1, 1.8f, 0.9f, shade(twig, 0.8f)).skin(GRAIN);
        for (int i = 0; i < 5; i++) {
            float p = fract(t * 0.15f + i * 0.2f), side = i % 2 == 0 ? 1 : -1, old = b.fade(Math.min(1, hill(p) * 3));
            b.push().move(side * (7 + 8 * rnd(i + 3)) + 2.4f * sin(p * 640), Y + 3 - p * 22, Z - 5).turnY(p * 260).turnZ(50 * sin(p * 640)).turnX(40);
            b.pic(m.style == 4 ? FLAKE : m.style == 1 ? PETAL : LEAF, 2, 2, c[i % 2]);
            b.pop();
            b.unfade(old);
        }
    }

    static void ice(Brush b, float t, Motion m) {
        int[] c = m.palette(new int[]{0xFFFFFF, 0xC8ECFF, 0x8CCBF4}, new int[]{0xBFE4FF, 0x6AAEF8, 0x3C78D8}, new int[]{0xFFFFFF, 0xFFD0E4, 0xF09CC0}, new int[]{0xFFFFFF, 0xC0FFE8, 0x7CE0C0}, new int[]{0xFFF6D0, 0xFFB060, 0xD85A30},
                new int[]{0x8AA0C8, 0x3A4668, 0x1C2238}, new int[]{mix(m.color, 0xFFFFFF, 0.8f), mix(m.color, 0xFFFFFF, 0.4f), m.color});
        b.bright(true).skin(SMOOTH);
        pair(b, t, m, STIFF, (side, bend) -> {
            Sails.ICE.paint(b, bend * 0.6f, 0.5f, c);
            if (b.rough) return;
            // solid crystals grow out of the middle
            b.skin(GEM);
            for (int i = 0; i < 5; i++) {
                float h = 12.5f - Math.abs(i - 1.4f) * 1.8f;
                b.push().move(0, 0, i % 2 == 0 ? 0.7f : -0.7f).turnZ(-28 - i * 27);
                b.taper(0, 1, 0, 1.2f, 1.2f, h * 0.6f, 2, 2, c[1 + i % 2]);
                b.taper(0, 1 + h * 0.6f, 0, 2, 2, h * 0.4f, 0, 0, c[0]);
                b.pop();
            }
            b.skin(SMOOTH);
        });
        b.bright(false).skin(GRAIN);
        halo(b, 0, -4.4f, -3.2f, 13, c[1], 0.6f);
        b.push().move(0, -8, -6);
        Props.snow(b, t, b.rough ? 4 : 10, 14, 12, 22, c[0], 41);
        b.pop();
        for (int i = 0; i < 5; i++) glint(b, t, i, c[0]);
    }

    /** Tubes of light in the shape of feathers. The light runs from one to the next one. */
    static void neon(Brush b, float t, Motion m) {
        b.bright(true).skin(SMOOTH);
        pair(b, t, m, STIFF, (side, bend) -> {
            for (int i = 0; i < 6; i++) {
                float len = 23.5f - Math.abs(i - 1.6f) * 2.6f, on = 0.55f + 0.45f * wave(t - i * 0.12f, 0.8f);
                int c = switch (m.style) {
                    case 0 -> m.color;
                    case 1 -> 0x2AE8FF;
                    case 2 -> 0xFF4FC0;
                    case 3 -> 0x5CFF4A;
                    case 4 -> mix(0xFFA03A, 0xFF2E9C, i / 5f);
                    case 5 -> hue(t * 0.12f + i * 0.09f);
                    default -> 0xDCE8FF;
                }, core = mix(c, 0xFFFFFF, 0.35f + 0.4f * on), in = alpha(c, 0.1f + 0.22f * on);
                b.push().turnZ(58 - i * 25).turnY(bend * 0.8f);
                float x = 2.5f, mid = len * 0.62f, w = 1.7f;
                if (!b.rough) {
                    b.bar(x, 0, 0, mid, w, 0, 0.55f, core);
                    b.bar(x, 0, 0, mid, -w, 0, 0.55f, core);
                }
                b.bar(mid, w, 0, len, 0, 0, 0.55f, core);
                b.bar(mid, -w, 0, len, 0, 0, 0.55f, core);
                b.light(true).quad(x, 0, 0, in, mid, w, 0, in, len, 0, 0, in, mid, -w, 0, in);
                // a weaker copy behind it
                b.quad(x, 0, -1.4f, in, mid, w * 1.5f, -1.4f, alpha(c, 0.12f), len * 1.06f, 0, -1.4f, alpha(c, 0.05f), mid, -w * 1.5f, -1.4f, alpha(c, 0.12f));
                b.light(false).pop();
            }
        });
        int c = m.pick(m.color, 0x2AE8FF, 0xFF4FC0, 0x5CFF4A, 0xFF6A6A, hue(t * 0.12f), 0xDCE8FF);
        b.bright(false).skin(METAL).cube(0, -4.6f, -2.8f, 3.4f, 5.4f, 1.2f, 0x22262F).skin(SMOOTH).bright(true).cube(0, -4.6f, -3.3f, 1.2f, 3.6f, 0.6f, mix(c, 0xFFFFFF, 0.5f));
        b.bright(false).skin(GRAIN);
        halo(b, 0, -4.6f, -3.8f, 16, c, 0.6f);
    }

    // ---------- small things around them ----------

    /** Soft light on the back, a single picture. */
    static void halo(Brush b, float x, float y, float z, float size, int color, float a) {
        b.bright(true).pic(SOFT, x - size / 2, y - size / 2, size, size, z, alpha(color, a)).bright(false);
    }

    /** Feathers that come loose and sail down, swinging from side to side. */
    private static void feathers(Brush b, float t, int n, int[] c) {
        for (int i = 0; i < n; i++) {
            float p = fract(t * 0.15f + i / (float) n), side = i % 2 == 0 ? 1 : -1, swing = sin(p * 900), old = b.fade(Math.min(1, hill(p) * 4));
            b.push().move(side * (9 + 8 * rnd(i + 3)) + 2.5f * swing, 1 - p * 21, Z - 5).turnY(p * 200 + i * 60).turnZ(40 * swing).size(0.7f);
            Sails.QUILL.paint(b, 0, 0, c);
            b.pop();
            b.unfade(old);
        }
    }

    static void glint(Brush b, float t, int i, int color) {
        float side = i % 2 == 0 ? 1 : -1, x = 5 + 18 * rnd(i + 11);
        Props.glint(b, side * x, Y + 2 + 6 * (rnd(i + 31) - 0.4f), Z - 3 - x * 0.42f, 3, t, i + 90, color);
    }

    private static void smoke(Brush b, float t, int color) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 4 : 9); i++) {
            float p = fract(t * rnd(i, 0.3f, 0.6f) + rnd(i + 7)), x = (3 + 18 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1);
            float old = b.fade(0.8f * (1 - p));
            b.cube(x, Y - 6 + 9 * rnd(i + 50) + p * 5, Z - 1.5f - Math.abs(x) * 0.4f, p < 0.5f ? 0.7f : 0.5f, mix(0x2A1450, color, 0.4f + 0.6f * rnd(i + 5)));
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }

    static void dust(Brush b, float t, int c1, int c2) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 4 : 10); i++) {
            float p = fract(t * rnd(i, 0.2f, 0.4f) + rnd(i + 7)), x = (3 + 18 * rnd(i + 20)) * (i % 2 == 0 ? 1 : -1);
            float old = b.fade(hill(p));
            b.cube(x + wave(t + i, 0.3f), Y + 7 - 14 * rnd(i + 50) - p * 6, Z - 2 - Math.abs(x) * 0.4f, 0.5f, i % 2 == 0 ? c1 : c2);
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }
}
