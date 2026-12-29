package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** Everything made of coins. It belongs to the first secret: only who knows the code can wear it, but everybody sees it. */
final class Treasures {
    private Treasures() {
    }

    static void list() {
        String secret = "COINS";
        styles(Wardrobe.hat("coincrown", "Coin crown", 13, Treasures::crown)).secret(secret);
        styles(Wardrobe.face("coineyes", "Coin eyes", Treasures::eyes)).secret(secret);
        styles(Wardrobe.back("moneybag", "Money bag", Treasures::bag)).secret(secret);
        styles(Wardrobe.buddy("luckycoin", "Lucky coin", Treasures::buddy)).secret(secret);
        styles(Wardrobe.aura("treasure", "Treasure", Treasures::treasure)).secret(secret);
        styles(Wardrobe.trail("bills", "Bank notes", 3.2f, Treasures::bills)).secret(secret);
        styles(Wardrobe.kill("midas", "Midas touch", 3.4f, Treasures::midas).moment(0.24f)).secret(secret);
    }

    private static Wardrobe.Thing styles(Wardrobe.Thing thing) {
        return thing.style("Gold", 0xFFD021, 0x3E9A14).style("Silver", 0xD5DCE6, 0x3F5B8C).style("Emerald", 0x43D66B, 0x0C4A1E).style("Midnight", 0x2B2618, 0xFFE61F).style("Theme", 0x4ADE80).fresh();
    }

    // ---------- coins ----------

    /** The edge of a coin, its field, its light and its sign, then the field and the number on its back. */
    private static final int[][] TONES = {{0xD89A00, 0xFFD021, 0xFFF7B8, 0x3E9A14, 0x15130C, 0xFFE61F}, {0x8E98A8, 0xD5DCE6, 0xFFFFFF, 0x3F5B8C, 0x3F5B8C, 0xFFFFFF}, {0x1B7D36, 0x43D66B, 0xD2FFDC, 0x0C4A1E, 0x0C4A1E, 0x7CF59C},
            {0xFFD021, 0x2B2618, 0xFFF7B8, 0xFFE61F, 0xFFE61F, 0x2B2618}};
    private static final String[] FACE = {"b....b", "a....a", "......", "a....a", ".aaaa."}, WINK = {"......", "a....b", "......", "a....a", ".aaaa."}, WIDE = {"aaaaaa"}, THIN = {"aaaa"},
            THIRTY = {"aaa.aaa", "..a.a.a", ".aa.a.a", "..a.a.a", "aaa.aaa"}, GLOSS = {".aa", "a..", "a.."}, PLAIN = {};

    private static int[] tones(Motion m) {
        int c = m.color, dark = mix(c, 0, 0.62f), light = mix(c, 0xFFFFFF, 0.75f);
        return m.palette(TONES[0], TONES[1], TONES[2], TONES[3], new int[]{mix(c, 0, 0.32f), c, light, dark, dark, light});
    }

    /** The round field on one side of a coin: two bars across each other. */
    private static void field(Brush b, int color) {
        b.push().size(1, 4, 1).pixels(WIDE, -3, -0.5f, 0.88f, 1, 0, color).pop();
        b.push().size(1, 6, 1).pixels(THIN, -2, -0.5f, 0.88f, 1, 0, color).pop();
    }

    /** A coin around 0, 0, 0 that looks to +z, r is its radius. In front it smiles or has only its light, on the back of the big ones is a 30. */
    private static void coin(Brush b, int[] c, float r, String[] face) {
        boolean big = r >= 1.9f;
        b.push().size(r / 4).skin(METAL);
        if (big) b.cube(0, 0, 0, 8, 4, 1.5f, c[0]).cube(0, 0, 0, 6, 6, 1.6f, c[0]).cube(0, 0, 0, 4, 8, 1.7f, c[0]);
        else b.cube(0, 0, 0, 8, 4.8f, 1.6f, c[0]).cube(0, 0, 0, 4.8f, 8, 1.7f, c[0]);
        b.skin(SMOOTH).bright(true);
        for (int i = 0; i < 2; i++) {
            b.push().turnY(i * 180);
            field(b, i == 1 && big ? c[4] : c[1]);
            if (!b.rough) {
                if (i == 1 && big) b.pixels(THIRTY, -2.45f, -1.75f, 0.92f, 0.7f, 0, c[5]);
                else if (i == 0 && face == null) b.pixels(GLOSS, -2, -0.5f, 0.92f, 0.8f, 0, c[2]);
                else if (i == 0 && face != PLAIN) b.pixels(face, -2.1f, -1.9f, 0.92f, 0.7f, 0, c[3], face == FACE ? c[3] : c[2]);
            }
            b.pop();
        }
        b.bright(false).pop().skin(GRAIN);
    }

    /** Some coins that lie on top of each other, not quite straight. */
    private static void stack(Brush b, int[] c, int n, float r, int seed) {
        b.skin(METAL);
        for (int i = 0; i < n; i++) {
            float x = 0.5f * rnd(seed + i) - 0.25f, z = 0.5f * rnd(seed + i * 3) - 0.25f, h = r * 0.42f;
            b.push().move(x, i * h, z).turnY(rnd(seed + i * 5) * 40);
            b.on(0, 0, 0, 2 * r, h * 0.92f, r * 1.2f, i % 2 == 0 ? c[1] : c[0]).on(0, 0.02f, 0, r * 1.2f, h * 0.9f, 2 * r, i % 2 == 0 ? c[1] : c[0]);
            b.pop();
        }
        b.skin(GRAIN);
    }

    // ---------- to wear ----------

    /** Coins stand around a band, and a big one turns above it. */
    static void crown(Brush b, float t, Motion m) {
        int[] c = tones(m);
        b.push().move(0, 6.4f, 0).skin(METAL);
        b.ring(0, 1.9f, 4.45f, 0.75f, c[1]).ring(-0.05f, 0.5f, 4.45f, 0.9f, c[0]).ring(1.5f, 0.5f, 4.45f, 0.9f, c[0]);
        for (int i = 0; i < 4; i++) {
            b.push().turnY(i * 90);
            // green stones between the coins
            if (!b.rough) for (int s = -1; s <= 1; s += 2) b.bright(true).box(s * 2.6f - 0.45f, 0.65f, 5.2f, 0.9f, 0.7f, 0.25f, m.style == 0 ? 0x72DD22 : c[2]).bright(false);
            // now and then a coin turns around once
            float flip = 360 * smooth(part(fract(t * 0.21f + i * 0.25f), 0.8f, 1));
            b.push().move(0, i == 0 ? 3.7f : 3.3f, 4.95f).turnX(-7).turnY(flip);
            coin(b, c, i == 0 ? 3 : 2.4f, i == 0 ? Masks.blinks(t, 3) ? WINK : FACE : null);
            b.pop().turnY(45).move(0, 2.9f, 6.3f).turnX(-9).turnY(360 * smooth(part(fract(t * 0.21f + i * 0.25f + 0.12f), 0.8f, 1)));
            coin(b, c, 1.75f, null);
            b.pop();
        }
        b.move(0, 9.2f + 0.5f * wave(t, 0.4f), 0).turnY(t * 110);
        coin(b, c, 2.7f, FACE);
        b.pop();
        for (int i = 0; i < 4; i++) Props.glint(b, sin(i * 97) * 5, 9 + 6 * rnd(i + 5), cos(i * 97) * 5, 3, t, i + 20, 0xFFFFFF);
        b.glow(0, 15.6f, 0, 12, c[1] == TONES[3][1] ? c[0] : c[1], 0.35f);
    }

    /** Two coins in front of the eyes. They turn from time to time, one after the other. */
    static void eyes(Brush b, float t, Motion m) {
        int[] c = tones(m);
        b.skin(METAL).box(-0.7f, 3.6f, 4.15f, 1.4f, 0.6f, 0.4f, c[0]);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s > 0 ? 3.7f : -4.4f, 3.6f, -0.5f, 0.7f, 0.6f, 5, c[0]);
            float p = part(fract(t * 0.19f + (s > 0 ? 0.06f : 0)), 0.72f, 1);
            b.push().move(s * 2.05f, 3.9f, 4.75f).turnY(720 * smooth(p));
            coin(b, c, 1.9f, null);
            b.pop();
            Props.glint(b, s * 2.05f + 1, 5, 5.6f, 2.4f, t * 1.3f, s + 40, 0xFFFFFF);
        }
    }

    private static final String[] EURO = {"..aaa", ".a...", "aaaa.", ".a...", "aaaa.", ".a...", "..aaa"};

    /** A sack that is too full. The faster its wearer is, the more coins jump out. */
    static void bag(Brush b, float t, Motion m) {
        int[] c = tones(m);
        int[] sack = m.palette(new int[]{0xB98A54, 0xD2A76E, 0x8F6538, 0x6B4524}, new int[]{0x6E7C94, 0x8E9DB8, 0x4F5B70, 0x38414F}, new int[]{0x8A6A48, 0xA98560, 0x664A30, 0x4A3420}, new int[]{0x2A2A32, 0x3C3C48, 0x1B1B21, 0x0F0F13},
                new int[]{0xB98A54, 0xD2A76E, 0x8F6538, 0x6B4524});
        float jump = (0.35f + m.speed) * 0.5f * Math.abs(wave(t, 0.35f + 1.1f * m.speed));
        b.skin(WOOD).box(-4.15f, -9.5f, -2.35f, 8.3f, 1.1f, 4.7f, sack[3]);
        for (int s = -1; s <= 1; s += 2) b.box(s * 2.7f - 0.6f, -8.6f, 1.95f, 1.2f, 8.9f, 0.45f, sack[3]).box(s * 2.7f - 0.6f, 0, -2.6f, 1.2f, 0.3f, 4.6f, sack[3]);
        b.push().move(0, jump, -2).turnX(3 * m.swayZ).turnZ(4 * m.swayX).skin(FUR);
        b.on(0, -11, -3.2f, 8.4f, 1.2f, 5, sack[2]).on(0, -10, -3.3f, 9.6f, 4.6f, 5.8f, sack[0]).on(0, -5.5f, -3.2f, 8.4f, 1.6f, 5, sack[0]).on(0, -4, -3, 6, 1.2f, 3.8f, sack[2]);
        // the rope and the open top
        b.skin(METAL).on(0, -3.1f, -3, 5, 0.8f, 3.2f, c[0]).skin(FUR).on(0, -2.4f, -3, 6.2f, 1.3f, 4.2f, sack[1]);
        if (!b.rough) {
            b.box(1.9f, -5.4f, -4.9f, 0.5f, 2.6f, 0.4f, c[0]).box(2.7f, -4.8f, -4.8f, 0.5f, 2, 0.4f, c[0]);
            for (int s = -1; s <= 1; s += 2) b.box(s * 4.1f - 0.9f, -9.6f, -5.4f, 1.8f, 3.4f, 4.2f, sack[1]);
        }
        b.skin(SMOOTH);
        Packs.behind(b.bright(true), EURO, 0, -9.6f, -6.24f, 0.72f, c[0] == TONES[0][0] ? 0xFFD021 : m.style == 3 ? c[3] : c[1]);
        b.bright(false);
        // some look out of it
        for (int i = 0; i < 3; i++) {
            b.push().move((i - 1) * 1.7f, -0.9f + 0.3f * wave(t + i * 0.3f, 0.5f), -3 - i % 2 * 0.7f).turnY(20 - i * 25).turnZ((1 - i) * 18);
            coin(b, c, 1.35f, null);
            b.pop();
        }
        int n = b.rough ? 2 : 5;
        for (int i = 0; i < n; i++) {
            float p = fract(t * 0.9f + i / (float) n), much = part(m.speed, 0.15f + 0.1f * i, 0.4f + 0.1f * i);
            if (much <= 0) continue;
            b.push().move(sin(i * 137) * 5 * p, 0.5f + 6.5f * hill(p * 0.7f) - 12 * p * p, -3 - 9 * p).turnX(p * 700).turnY(i * 50).size(much * Math.min(1, (1 - p) * 5));
            coin(b, c, 1.3f, null);
            b.pop();
        }
        b.pop();
        for (int i = 0; i < 3; i++) Props.glint(b, (i - 1) * 2.4f, -1 - i % 2, -6.6f, 2.6f, t, i + 60, 0xFFFFFF);
    }

    /** A coin with arms and legs that has good moods and bad ones. */
    static void buddy(Brush b, float t, Motion m) {
        int[] c = tones(m);
        boolean asleep = m.mood == Motion.ASLEEP;
        int dark = c[3], limb = mix(c[0], 0, 0.2f), shoe = m.style == 0 ? 0x15130C : mix(c[0], 0, 0.6f);
        float up = asleep ? 0 : 1.7f;
        b.push();
        Feel.move(b, t, m, 3);
        for (int s = -1; s <= 1; s += 2) {
            b.skin(METAL).push().move(s * 1.4f, up + 0.6f, 0).turnX(asleep ? -90 : 1.3f * Mobs.step(t, m, s > 0 ? 0 : 1)).box(-0.35f, -1.7f, -0.35f, 0.7f, 1.7f, 0.7f, limb).box(-0.55f, -2.3f, -0.4f, 1.1f, 0.65f, 1.6f, shoe).pop();
        }
        b.move(0, up + 3.9f, 0).turnZ(asleep ? 9 : 3 * wave(t, 0.3f));
        for (int s = -1; s <= 1; s += 2) {
            // now and then it waves
            float hi = s > 0 && m.mood == Motion.CALM ? smooth(part(fract(t * 0.13f), 0.7f, 0.74f)) * (1 - smooth(part(fract(t * 0.13f), 0.9f, 0.94f))) : 0, open = Math.max(Feel.jump(m), hi);
            b.push().move(s * 3.6f, -0.3f, 0).turnZ(s * lerp(24, 140 + 18 * hi * wave(t, 2.2f), open)).box(-0.35f, -2, -0.35f, 0.7f, 2, 0.7f, limb).cube(0, -2.4f, 0, 1.15f, 0xFFFFFF).pop();
        }
        // a happy one spins, and everybody can read its back
        if (m.mood != Motion.HAPPY) b.turnY(360 * smooth(part(fract(t * 0.07f), 0.93f, 1)));
        coin(b, c, 4, PLAIN);
        b.bright(true).pixels(SHINE, 1.4f, 1.9f, 0.92f, 0.5f, 0, c[2]).bright(false);
        b.push().move(0, 0, 0.93f);
        Feel.eyes(b, t, m, 1.25f, 0.9f, 0, 0.36f, 9, dark, OPEN, dark, 0xFFFFFF);
        Feel.mouth(b, t, m, -1.35f, 0, 0.5f, dark);
        b.pop();
        m.wearHat(b, t, 3.9f, 0, 5);
        b.pop();
        for (int i = 0; i < 2; i++) Props.glint(b, i * 5 - 2.5f, 7.5f - i * 4, 1.6f, 2.6f, t, i + 80, 0xFFFFFF);
        Feel.show(b, t, m, up + 8.6f);
    }

    private static final String[] OPEN = {"aB", "aa", "aa", "aa"}, SHINE = {"aa.", "..a", "..a"};

    // ---------- around the player ----------

    private static final String[] PLANKS = {"aaaaaaaaaa", "bbbbbbbbbb", "aaaaaaaaaa", "bbbbbbbbbb", "aaaaaaaaaa"};

    /** Two bands of coins fly around the player, and there are chests and piles on the ground. */
    static void treasure(Brush b, float t, Motion m) {
        int[] c = tones(m);
        int light = m.style == 3 ? 0xFFD021 : c[1], n = b.rough ? 10 : 18;
        for (int i = 0; i < n; i++) {
            float p = i / (float) n, a = p * 720 + t * 46, y = 3 + 31 * fract(p + t * 0.05f), size = Math.min(1, 7 * Math.min(fract(p + t * 0.05f), 1 - fract(p + t * 0.05f)));
            AuraKit.at(b, a, y, 14.5f + 1.5f * sin(a * 2)).turnY(t * 200 + i * 40).size(size);
            coin(b, c, 1.7f, null);
            b.pop();
        }
        for (int i = 0; i < 2; i++) {
            AuraKit.at(b, 145 + i * 180, 0, 15.5f);
            chest(b, t + i * 1.3f, c, m.style);
            b.pop();
        }
        int piles = b.rough ? 5 : 8;
        for (int i = 0; i < piles; i++) {
            float a = 12 + 360f * i / piles, r = 14 + 4 * rnd(i + 3);
            if (Math.abs(fract((a - 145) / 180 + 0.5f) - 0.5f) < 0.12f) continue;
            AuraKit.at(b, a, 0, r);
            stack(b, c, 1 + (int) (4 * rnd(i + 9)), 1.8f, i * 20);
            b.pop();
            if (i % 2 == 0) Props.glint(b, sin(a) * r, 4, cos(a) * r, 3.4f, t, i + 100, 0xFFFFFF);
        }
        AuraKit.pool(b, 20, light, 0.26f);
        AuraKit.wall(b, t, 20, 6, light, 0.2f);
    }

    /** An open chest full of coins that looks to the outside. */
    private static void chest(Brush b, float t, int[] c, int style) {
        int wood = style == 3 ? 0x3A3440 : 0x9A6A34, dark = style == 3 ? 0x241F29 : 0x6E4720;
        b.skin(WOOD).on(0, 0, 0, 8, 4.4f, 6, wood).on(0, 0, 0, 8.3f, 0.9f, 6.3f, dark).on(0, 3.7f, 0, 8.3f, 0.9f, 6.3f, dark);
        b.skin(METAL).box(-0.8f, 2.6f, 3, 1.6f, 1.9f, 0.6f, c[0]);
        b.push().move(0, 4.6f, -3).turnX(-62 - 5 * wave(t, 0.3f)).skin(WOOD).box(-4, 0, 0, 8, 2.2f, 6, wood).box(-4.15f, -0.05f, -0.1f, 8.3f, 0.8f, 6.3f, dark).pop();
        b.skin(METAL).on(0, 4.4f, 0, 7, 0.8f, 5, c[1]).on(-1.2f, 5, -0.6f, 3.6f, 0.8f, 3, c[0]).on(1.6f, 5, 0.7f, 2.4f, 0.6f, 2.4f, c[1]);
        for (int i = 0; i < 3; i++) {
            float p = fract(t * 0.5f + i / 3f);
            b.push().move((i - 1) * 2.2f + 1.5f * (i - 1) * p, 5.4f + 7 * hill(p * 0.85f), 0.5f + 1.5f * p).turnY(p * 500).size(Math.min(1, Math.min(p, 1 - p) * 8));
            coin(b, c, 1.4f, null);
            b.pop();
        }
        b.skin(GRAIN);
        AuraKit.gleam(b, 0, 7, 0, 12, style == 3 ? 0xFFD021 : c[1], 0.5f);
    }

    /** What is printed on a note besides its number: the signs in the corners and the field in the middle. */
    private static final String[] CORNERS = {"a..........a", "............", "............", "............", "a..........a"}, OVAL = {".aaaaaaa.", "aaaaaaaaa", "aaaaaaaaa", "aaaaaaaaa", ".aaaaaaa."};

    /** The edge of a note, its paper, its field and its print. */
    private static int[] paper(Motion m) {
        return m.palette(new int[]{0x2A7A12, 0x72C83A, 0xDDF7B8, 0x1E5C0C}, new int[]{0x4A6390, 0x9DB6DE, 0xEAF2FF, 0x2F4468}, new int[]{0x0F6B2C, 0x3FD070, 0xC9FFD9, 0x0A4A1E}, new int[]{0x15130C, 0xB98A10, 0xFFE27A, 0x15130C},
                new int[]{mix(m.color, 0, 0.45f), mix(m.color, 0xFFFFFF, 0.15f), mix(m.color, 0xFFFFFF, 0.78f), mix(m.color, 0, 0.62f)});
    }

    /** A note with the size of its pixels. Who lies on the ground needs only the upper side. */
    private static void note(Brush b, int[] c, float s, boolean both) {
        for (int i = 0; i < (both ? 2 : 1); i++) {
            b.push().turnY(i * 180).size(s);
            b.push().size(1, 9, 1).pixels(EDGE, -8, -0.5f, 0.02f, 1, 0, c[0]).pop();
            b.push().size(1, 7, 1).pixels(PAPER, -7, -0.5f, 0.06f, 1, 0, c[1]).pop();
            if (!b.rough) b.pixels(CORNERS, -6, -2.5f, 0.1f, 1, 0, c[2]).pixels(OVAL, -4.5f, -2.5f, 0.1f, 1, 0, c[2]).pixels(THIRTY, -3.5f, -2.5f, 0.14f, 1, 0, c[3]);
            b.pop();
        }
    }

    private static final String[] EDGE = {"aaaaaaaaaaaaaaaa"}, PAPER = {"aaaaaaaaaaaaaa"};

    /** Notes whirl up behind the feet, sail down and lie there. Between them a coin rolls along. */
    static void bills(Brush b, float t, Motion m, float life) {
        int[] c = paper(m), gold = tones(m);
        Way w = new Way(b, t, m, life, 11);
        b.skin(SMOOTH);
        w.every(0.55f, true, (n, p) -> {
            float s = p * life, side = Way.side(n), up = part(s, 0, 0.35f), down = part(s, 0.35f, 1.5f), size = Math.min(1, s * 9) * (1 - part(p, 0.86f, 1)), y = 0.4f + (9 + 5 * rnd(n)) * (s < 0.35f ? out(up) : 1 - smooth(down));
            if (size < 0.03f) return;
            float air = 1 - down, x = side * (2 + 4.5f * rnd(n * 3) + 3 * air * wave(s + rnd(n), 0.9f));
            b.push().move(x, y, -3 * up).turnY(n * 70 + 60 * air * wave(s, 0.5f)).turnX(-90 + 65 * air * wave(s + rnd(n * 5), 1.1f)).turnZ(25 * air * wave(s, 0.8f)).size(size);
            note(b, c, 0.56f, down < 1);
            b.pop();
            if (n % 3 != 1) return;
            // it rolls away to the side, gets slower and falls over
            float roll = out(part(s, 0, 1.4f)), over = back(part(s, 1.4f, 1.75f));
            b.push().move(-side * (1 + 7 * roll), 1.7f - 1.35f * Math.min(1, over), 0).turnY(90 * side).turnY(90).turnX(-90 * over).turnZ(-side * 520 * roll).size(size);
            coin(b, gold, 1.7f, null);
            b.pop();
            Props.glint(b, -side * 6, 3, 0, 4 * size, t * 1.4f, n % 50 + 300, 0xFFFFFF);
        });
        b.skin(GRAIN);
    }

    // ---------- the finisher ----------

    /** The one who was beaten turns to gold from the feet to the head, a giant coin falls onto the statue, and it bursts into treasure. */
    static void midas(Brush b, float t, Motion m) {
        int[] c = tones(m);
        int light = m.style == 3 ? 0xFFD021 : c[1], gold = m.style == 3 ? 0xE0AE1A : c[1];
        float bang = 1.32f, age = t - bang, rise = smooth(part(t, 0.05f, 0.75f)) * 33;
        if (age < 0) {
            Stage.figure(b, 0xCDEBFF, 0.75f, rise, 33);
            // solid gold up to a line of light that moves up
            statue(b, rise, gold, c[0], c[3]);
            if (t < 0.8f) b.bright(true).on(0, rise - 0.5f, 0, 13, 0.9f, 9, alpha(0xFFFFFF, 0.8f)).bright(false).glow(0, rise, 0, 34, light, 0.7f);
            float shine = part(t, 0.8f, 1.1f);
            if (shine > 0 && shine < 1) b.push().move(-9 + 18 * shine, 17, 4.6f).turnZ(-24).bright(true).on(0, -16, 0, 1.6f, 32, 0.1f, alpha(0xFFFFFF, 0.65f * hill(shine))).bright(false).pop();
            Scene.shadow(b, 24, 0.6f * part(t, 0.7f, bang));
        }
        // the coin: it comes down flat, lies there for a moment and then turns on its edge like one on a table
        float fall = in(part(t, 0.85f, bang)), gone = in(part(t, 2.95f, 3.35f));
        if (fall > 0 && gone < 1) {
            float r = 21, spin = part(t, bang + 0.18f, 2.95f), high = age < 0 ? 120 * (1 - fall) + 3 : 3 + 5 * hill(part(age, 0, 0.18f));
            b.push();
            if (spin <= 0) b.move(0, high, 0).turnY(35).turnX(-90);
            else {
                float tilt = lerp(8, 90, back(Math.min(1, spin * 2.4f)));
                b.move(0, 3 + (r + 3) * sin(tilt) + 2.5f * wave(t, 0.5f) * part(spin, 0.4f, 0.6f), 0).turnY(35 + 900 * spin * spin + 380 * spin).turnX(tilt - 90);
            }
            b.size(1 - gone);
            coin(b, c, r, FACE);
            b.pop();
            if (age > 0) b.glow(0, 24, 0, 90 * (1 - gone), light, 0.45f);
        }
        Scene.flash(b, age, 12, 110, light);
        Scene.wave(b, age / 0.55f, 76, 4, light);
        Scene.puffs(b, age, 14, 40, 10, 8, 40, 0xFFFFFF, mix(light, 0xFFFFFF, 0.6f));
        // pieces of the statue, then coins out of the ground
        Scene.pieces(b, age, 1.6f, 16, 46, 60, 4.5f, 700, gold, c[0], c[2]);
        for (int k = 0; k < 2; k++) {
            Scene.toss(b, age - 0.18f - k * 0.4f, 1.8f - 0.4f * k, 18, 52, 95, 760 + k * 50, (i, since) -> {
                b.move(0, 2.5f, 0).turnY(i * 40 + since * 520).turnX(since * 300);
                coin(b, c, 2.8f, null);
            });
        }
        Scene.pillar(b, 15, 110, light, 0.7f * clamp(age * 6) * (1 - part(t, 2.6f, 3.2f)));
        for (int i = 0; i < 10 && age > 0; i++) Props.glint(b, sin(i * 137) * rnd(i, 12, 38), 6 + 50 * rnd(i + 5), cos(i * 137) * rnd(i, 12, 38), 9 * (1 - gone), t * 1.6f, i + 900, 0xFFFFFF);
    }

    /** A body of metal up to a height, scared and with its hands up. */
    private static void statue(Brush b, float to, int light, int dark, int face) {
        b.skin(METAL);
        float[][] parts = {{-2.05f, 0, 0, 3.9f, 12, 3.9f}, {2.05f, 0, 0, 3.9f, 12, 3.9f}, {0, 12, 0, 8, 12, 4}, {-6.05f, 12, 0, 3.9f, 12, 3.9f}, {6.05f, 12, 0, 3.9f, 12, 3.9f}, {0, 24.1f, 0, 8, 8, 8}};
        for (int i = 0; i < parts.length; i++) {
            float[] q = parts[i];
            float h = Math.min(q[1] + q[4], to) - q[1];
            if (h > 0) b.on(q[0], q[1], q[2], q[3], h, q[5], i == 2 || i == 5 ? light : mix(light, dark, 0.35f));
        }
        if (to > 31) b.skin(SMOOTH).pixels(SCARED, -3, 24.8f, 4.06f, 1, 0, face);
        b.skin(GRAIN);
    }

    private static final String[] SCARED = {"aa..aa", "aa..aa", "......", ".aaaa.", ".a..a.", ".aaaa."};
}
