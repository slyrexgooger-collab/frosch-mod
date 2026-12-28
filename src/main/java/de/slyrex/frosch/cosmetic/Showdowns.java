package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The finishers of version 5. The winner stands at +z. */
final class Showdowns {
    private Showdowns() {
    }

    static void list() {
        Wardrobe.kill("train", "Express train", 3.6f, Showdowns::train).moment(0.3f, 34).style("Steam", 0xC8302C, 0x24242C).style("Mine train", 0x8C8C98, 0xD8442E).style("Candy", 0xFF9CC8, 0xFFFFFF).style("Night train", 0x24407A, 0xFFD86A)
                .style("Gold", 0xFFC93A, 0x7DF0F5).style("Frog", 0x4CBB5A, 0xF2C84A).style("Theme", 0x4ADE80).fresh();
        Wardrobe.kill("chicken", "Chicken out", 3.8f, Showdowns::chicken).moment(0.33f, 26).style("White", 0xF6F4EE, 0xE0342C).style("Rooster", 0xC8602A, 0x1E5A48).style("Black", 0x2A2A34, 0xE0342C).style("Golden", 0xFFC93A, 0xFFF3C0).style("Duck", 0xFFE04A, 0xFF9A2E)
                .style("Ghostly", 0x8CF4FF, 0xDFFFFF).style("Theme", 0x4ADE80).fresh();
        Wardrobe.kill("bowling", "Strike", 3.6f, Showdowns::bowling).moment(0.28f, 30).style("Classic", 0x2E5FC0, 0xE0342C).style("Neon", 0xFF3CD8, 0x3CF0FF).style("Frog", 0x4CBB5A, 0xF6FFC8).style("Fire", 0xFF6A1F, 0x2A1A18).style("Spooky", 0xF08A24, 0x6A3FA0)
                .style("Gold", 0xFFC93A, 0xFFFFFF).style("Theme", 0x4ADE80).fresh();
    }

    /** Twice around and then flat on the back. */
    private static final float SPIN = 810;

    /** The ghost flies away in an arc after a hit, turns over and lies there for the rest. */
    private static void thrown(Brush b, int color, float age, float land, float x, float z, float high, float left) {
        if (left <= 0) return;
        float p = Math.min(1, age / land), down = part(age, land, land + 0.12f);
        b.push().move(x * p, high * 4 * p * (1 - p) + 3 * down, z * p);
        b.turnY(35).move(0, 14 * (1 - down), 0).turnX(-SPIN * p).move(0, -14 * (1 - down), 0);
        Scene.ghost(b, color, 0.85f * left, 60 + 50 * wave(age, 3) * (1 - down), 30 * wave(age, 2.6f) * (1 - down), down > 0 ? Scene.DIZZY : Scene.SCARED);
        b.pop();
        // stars around the head
        if (down >= 1 && !b.rough) for (int i = 0; i < 4; i++) {
            float a = age * 260 + i * 90;
            b.bright(true).push().move(x + sin(a) * 9, 12 + 1.5f * sin(a * 2), z + cos(a) * 9).turnY(a).pic(STAR, 5 * left, 5 * left, 0xFFE27A).pop().bright(false);
        }
    }

    // ---------- train ----------

    /** Size of the train against the one of the aura, and how fast it is. */
    private static final float BIG = 6.2f, FAST = 235;

    static void train(Brush b, float t, Motion m) {
        int kind = m.style;
        int[] c = Rides.colors(m);
        float hit = 1.08f, age = t - hit, gone = part(t, 2.95f, 3.45f), front = -9 + FAST * age;
        // the rails build themselves up from the left
        b.skin(WOOD);
        for (int i = 0; i < 23; i++) {
            float x = -110 + i * 10, k = back(clamp((t - 0.02f - i * 0.018f) * 6)) * (1 - smooth(part(gone * 1.6f - i * 0.026f, 0, 1)));
            if (k > 0.03f) b.push().move(x, 0, 0).size(k).on(0, 0.2f, 0, 5.4f, 2, 34, i % 3 == 0 ? shade(c[6], 1.15f) : c[6]).pop();
        }
        float from = lerp(-114, 114, smooth(gone)), to = lerp(-114, 114, smooth(part(t, 0.05f, 0.5f)));
        b.skin(METAL).bright(kind == 3);
        if (to - from > 1) for (int s = -1; s <= 1; s += 2) b.box(from, 2.2f, s * 10.5f - 1.1f, to - from, 2.2f, 2.2f, c[7]);
        b.bright(false);
        signal(b, t, gone);
        if (age < 0) {
            // the lamp of the engine comes closer
            float near = part(t, 0.35f, hit);
            b.push().turnY(-55 * smooth(part(t, 0.3f, 0.5f)));
            Scene.ghost(b, 0xCDEBFF, 0.85f, 20 + 110 * near + 12 * wave(t, 9) * near, 6 * wave(t, 8) * near, near > 0 ? Scene.SCARED : Scene.CALM);
            b.pop();
            if (near > 0) {
                b.light(true).push().move(Math.max(-104, front + 4), 0, 0).turnZ(-90);
                b.tube(8, 0, 4, alpha(c[4], 0.5f * near), 62, 22, 0x01000000 | c[4] & 0xFFFFFF);
                b.pop().light(false);
            }
        } else {
            thrown(b, 0xCDEBFF, age, 1.05f, 34, -46, 62, 1 - smooth(part(t, 2.9f, 3.5f)));
            Scene.flash(b, age, 18, 110, 0xFFF6D8);
            Scene.wave(b, age / 0.5f, 66, 4, c[4]);
            Scene.pieces(b, age, 1.3f, 14, 60, 85, 4, 2100, 0xFFE27A, c[3], 0xFFFFFF);
        }
        // the engine and its three cars; they come out of nothing at one end and vanish at the other one
        if (t > 0.3f && t < 2.9f) for (int i = 0; i < 4; i++) {
            float x = front - (i == 0 ? 4.6f : 4.4f + 8.8f + (i - 1) * 7.8f) * BIG, k = smooth(part(132 - Math.abs(x), 0, 26));
            if (k < 0.04f) continue;
            b.push().move(x, 4.4f + 0.35f * wave(t + i * 0.1f, 9), 0).turnY(90).size(BIG * k);
            if (i == 0) Rides.engine(b, t * 7, kind, c);
            else Rides.wagon(b, t * 7, kind, i - 1, c);
            b.pop();
        }
        // smoke that stays behind, and steam beside the wheels
        b.skin(SMOOTH);
        for (int i = 0; i < (b.rough ? 8 : 16); i++) {
            float start = 0.62f + i * (b.rough ? 0.13f : 0.065f), old = (t - start) / 1.05f;
            if (old <= 0 || old >= 1) continue;
            float x = -9 + FAST * (start - hit) - 1.5f * BIG, k = 7 + 11 * out(old);
            if (Math.abs(x) > 125) continue;
            float before = b.fade((float) Math.ceil((1 - old) * 5) / 5 * 0.85f);
            b.push().move(x + 9 * old, 44 + 30 * out(old), -6 * old + 5 * rnd(i) - 2).turnY(i * 40 + 60 * old).cube(0, 0, 0, k, i % 3 == 0 ? shade(c[5], 0.85f) : c[5]).pop();
            b.unfade(before);
        }
        b.skin(GRAIN);
        // wind
        if (age > -0.4f && age < 1.2f && !b.rough) {
            b.light(true);
            for (int i = 0; i < 9; i++) {
                float x = -120 + FAST * 1.25f * (fract(t * 0.9f + rnd(i + 5)) * 1.1f), y = 6 + 36 * rnd(i * 3 + 1), z = (i % 2 == 0 ? 1 : -1) * (15 + 10 * rnd(i * 7));
                b.box(x, y, z, 26 + 20 * rnd(i), 0.7f, 0.7f, alpha(0xFFFFFF, 0.4f * hill(part(age, -0.4f, 1.2f))));
            }
            b.light(false);
        }
        shout(b, t, 0.42f, 1.02f, "TOOT", -34, 41, 2, 0xFFFFFF, c[0]);
    }

    /** Letters that jump up out of a point and shrink again. */
    private static void shout(Brush b, float t, float from, float to, String word, float x, float y, float s, int color, int back) {
        float k = back(clamp((t - from) * 6)) * (1 - smooth(part(t, to - 0.12f, to)));
        if (k < 0.04f || t > to) return;
        b.push().move(x, y + 1.2f * wave(t, 5), 6).turnZ(5 * wave(t, 2.3f)).size(k).bright(true).skin(SMOOTH);
        Scene.word(b, word, s, 1.2f, 0, color);
        b.move(s * 0.5f, -s * 0.5f, 0);
        Scene.word(b, word, s, -0.6f, 0, back);
        b.pop().bright(false).skin(GRAIN);
    }

    private static final String[] CROSS1 = {"aa.......aa", "aaa.....aaa", ".aaa...aaa.", "..aaa.aaa..", "...aaaaa...", "....aaa....", "...aaaaa...", "..aaa.aaa..", ".aaa...aaa.", "aaa.....aaa", "aa.......aa"};

    /** The sign of a railway crossing with its two red lights. */
    private static void signal(Brush b, float t, float gone) {
        float k = back(clamp((t - 0.05f) * 5)) * (1 - smooth(gone));
        if (k < 0.04f) return;
        b.push().move(27, 0, -23).turnY(-12).size(k).skin(METAL).on(0, 0, 0, 2, 34, 2, 0xD8DCE4).on(0, 0, 0, 5, 2, 5, 0x5A5E68).on(0, 19, 0.4f, 17, 5.4f, 2.2f, 0x22242C);
        boolean left = fract(t * 2.6f) < 0.5f;
        b.skin(SMOOTH).bright(true);
        for (int s = -1; s <= 1; s += 2) {
            boolean on = s < 0 == left;
            b.cube(s * 5.4f, 21.7f, 1.8f, 4, 4, 1, on ? 0xFF3A2C : 0x5A1410);
            if (on) AuraKit.gleam(b, s * 5.4f, 21.7f, 3, 18, 0xFF3A2C, 0.7f);
        }
        b.bright(false).pixels(CROSS1, -8.25f, 26, 1.4f, 1.5f, 0.8f, 0xF4F4F0).pop().skin(GRAIN);
    }

    // ---------- chicken ----------

    /** Feathers, their light, wings, beak, comb, legs, tail, egg. */
    private static final int[][] HENS = {{0xF2F0EA, 0xFFFFFF, 0xDCD8CE, 0xF2B03A, 0xE0342C, 0xF2A02E, 0xE4E0D6, 0xF6E8D0}, {0xC8602A, 0xF0A04A, 0x7A3418, 0xF2B03A, 0xE0242C, 0xF2A02E, 0x1E6A58, 0xD8A880}, {0x2A2A34, 0x44445A, 0x1C1C24, 0x8A8A94, 0xE0342C, 0x6E6E78, 0x3A2A5A, 0x4A4A58},
            {0xF2B52E, 0xFFE07A, 0xD8921A, 0xFFF3C0, 0xE0342C, 0xFFE07A, 0xFFD25A, 0xFFD25A}, {0xFFD83A, 0xFFEE8A, 0xF2BE22, 0xFF8A1E, 0xFFD83A, 0xFF8A1E, 0xF2BE22, 0xD8F0E8}, {0x5FD8EC, 0xC8FAFF, 0x3FB0C8, 0xFFFFFF, 0x2A8AA8, 0xA8F0FF, 0x3FB0C8, 0xDFFFFF}};

    static void chicken(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < HENS.length ? HENS[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.45f), mix(k, 0, 0.2f), 0xF2B03A, 0xE0342C, 0xF2A02E, mix(k, 0, 0.35f), mix(k, 0xFFFFFF, 0.75f)};
        float poof = 0.95f, age = t - poof;
        boolean bright = kind == 5;
        if (age < 0.02f) {
            // something is wrong: the arms flap like wings, and there are more and more feathers
            float odd = part(t, 0.15f, poof);
            b.push().move(0.8f * wave(t, 13) * odd, 3 * Math.abs(wave(t, 2.4f)) * odd, 0).turnZ(5 * wave(t, 5) * odd).size(1 - 0.25f * in(odd), 1 - 0.35f * in(odd), 1 - 0.25f * in(odd));
            Scene.ghost(b, mix(0xCDEBFF, c[1], 0.8f * odd), 0.85f, 25 + 55 * odd + 45 * odd * wave(t, 5.5f), 10 * odd * wave(t, 5), Scene.SCARED);
            if (odd > 0.3f) b.skin(GRAIN).on(0, 27, 4, 2.6f, 1.6f, 2.4f * part(odd, 0.3f, 0.6f), c[3]);
            if (odd > 0.6f) b.on(0, 32, 0, 1.6f, 3 * part(odd, 0.6f, 0.8f), 5, c[4]);
            b.pop();
        }
        feathers(b, t, c, poof);
        Scene.flash(b, age, 14, 90, 0xFFFFFF);
        Scene.puffs(b, age, 18, 26, 26, 9, 77, 0xFFFFFF, c[1], 0xE4E8F0);
        Scene.wave(b, age / 0.45f, 40, 4, c[1]);
        if (age <= 0) return;
        // it stands there and looks around, lays an egg, and runs away
        float lay = 1.95f, run = 2.45f, away = part(t, run, 3.35f), hop = away > 0 ? Math.abs(wave(t, 3.2f)) * 7 : 0, squat = hill(part(t, lay - 0.42f, lay)) + hill(part(t, 1.62f, 1.7f)) * 0.3f, jump = 13 * hill(part(t, lay, lay + 0.42f));
        float turn = t < lay + 0.3f ? 18 * wave(t, 0.4f) : 18 * wave(t, 0.4f) + 118 * smooth(part(t, lay + 0.3f, run + 0.1f)), k1 = back(clamp(age * 5)) * (1 - smooth(part(t, 3.15f, 3.4f)));
        if (k1 > 0.03f) {
            b.push().move(90 * in(away), hop + jump, -26 * away).turnY(turn).turnZ(away > 0 ? 9 * wave(t, 3.2f) : 0).size(1.5f * k1 * (1 + 0.16f * squat), 1.5f * k1 * (1 - 0.26f * squat), 1.5f * k1 * (1 + 0.16f * squat)).bright(bright);
            hen(b, t, kind, c, away > 0 ? 1 : 0, jump > 0 || t < poof + 0.55f && t > poof + 0.1f || away > 0 ? 1 : 0, t > 1.12f && t < 1.7f);
            b.bright(false).pop();
        }
        shout(b, t, 1.12f, 1.85f, "BAWK", 0, 31, 2, 0xFFFFFF, mix(c[4] == c[0] ? c[3] : c[4], 0, 0.3f));
        egg(b, t, lay, kind, c);
    }

    private static final Sprite FLUFF = new Sprite(".aab", "aab.", "ab..", "b...");

    /** Feathers that burst out and sail down. */
    private static void feathers(Brush b, float t, int[] c, float poof) {
        int n = b.rough ? 10 : 22;
        for (int i = 0; i < n; i++) {
            float start = i < 8 ? 0.2f + i * 0.09f : poof, age = t - start;
            if (age <= 0) continue;
            float left = 1 - smooth(part(age, i < 8 ? 1.2f : 1.7f, i < 8 ? 1.6f : 2.3f));
            if (left <= 0.03f) continue;
            float a = i * 137.5f, r = (i < 8 ? 12 : 30) * rnd(i + 11, 0.5f, 1) * out(clamp(age * 1.3f)), y = 20 + (i < 8 ? 6 : 26 * rnd(i + 3)) * out(clamp(age * 2)) - 17 * Math.max(0, age - 0.3f);
            b.push().move(sin(a) * r + 3 * wave(age + rnd(i), 0.8f), Math.max(0.6f, y), cos(a) * r).turnY(a + 60 * wave(age + rnd(i), 0.8f)).turnX(y < 0.6f ? 90 : 40 * wave(age + rnd(i * 3), 0.8f));
            FLUFF.stand(b, 1.3f * left, i % 3 == 0 ? c[1] : c[0], c[2]);
            b.pop();
        }
    }

    private static final String[] TAIL = {"a..a.a", "aa.aaa", "aaaaaa", ".aaaaa", "..aaaa"};

    /** A hen that stands on 0 and looks to +z, about 17 high. run and flap: 0 or 1. */
    private static void hen(Brush b, float t, int kind, int[] c, float run, float flap, boolean talks) {
        b.skin(GRAIN);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 2, 5, 0).turnX(s * run * 48 * wave(t, 3.2f)).box(-0.6f, -5, -0.6f, 1.2f, 5, 1.2f, c[5]).box(-1.5f, -5, -0.6f, 3, 0.9f, 3.2f, c[5]).pop();
        }
        b.skin(FUR).on(0, 4.5f, -0.5f, 8, 7, 9.5f, c[0]).on(0, 5, 3.8f, 6.6f, 5.4f, 1.8f, c[1]).on(0, 4, -0.5f, 6.4f, 1, 7.6f, c[1]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().move(s * 4, 10.6f, 0).turnZ(s * (6 + flap * (52 + 48 * wave(t, 6)))).box(s > 0 ? 0 : -1.3f, -5.4f, -4, 1.3f, 5.6f, 7, c[2]).box(s > 0 ? 0.3f : -1.6f, -4.2f, -5, 1.3f, 3.6f, 3, shade(c[2], 0.86f)).pop();
        }
        // the tail
        boolean cock = kind == 1;
        b.push().move(0, 9.6f, -4.8f).turnX(-22 + 6 * wave(t, 1.1f)).skin(SMOOTH);
        for (int s = -1; s <= 1; s++) b.push().move(s * 1.7f, 0, 0).turnY(90 + s * 14).pixels(TAIL, cock ? 0 : 0.2f, 0, -0.3f, cock ? 1.5f : 0.9f, 0.6f, s == 0 ? c[6] : cock ? mix(c[6], 0x2AA07A, 0.5f) : c[2]).pop();
        b.pop();
        // neck and head; it nods with every step and looks around in jerks
        float look = run > 0 ? 0 : 34 * (Math.round(wave(t, 0.7f) * 1.4f)), nod = run * 1.4f * wave(t, 6.4f);
        b.push().move(0, 10.5f, 3 + nod).turnY(look).turnZ(run > 0 ? 0 : 10 * wave(t, 0.7f)).skin(FUR).on(0, -1, 0, 3.8f, 4.4f, 3.6f, c[0]).on(0, 2.4f, 0.3f, 5, 5, 4.6f, c[0]);
        float open = talks ? 0.5f + 0.5f * wave(t, 5) : 0;
        b.skin(SMOOTH).on(0, 4.2f + 0.5f * open, 3.5f, kind == 4 ? 4 : 2.6f, 1.1f, 2.4f, c[3]).on(0, 3.3f - 0.5f * open, 3.2f, kind == 4 ? 3.6f : 2.2f, 0.9f, 1.8f, shade(c[3], 0.8f));
        if (kind != 4) b.on(0, 7.2f, 1.4f, 1, 2.1f, 1.4f, c[4]).on(0, 7.2f, 0, 1, 2.8f, 1.5f, c[4]).on(0, 7.2f, -1.5f, 1, 1.8f, 1.4f, c[4]).on(0, 1.4f, 2.9f, 1.4f, 2.2f, 0.7f, c[4]);
        for (int s = -1; s <= 1; s += 2) {
            b.push().turnY(s * 90);
            float z = 2.53f, x = s > 0 ? -2 : 0.3f;
            b.rect(x, 4.6f, z, 1.7f, 1.8f, 0x14121A).bright(true).rect(x + 0.1f, 5.6f, z + 0.03f, 0.7f, 0.7f, 0xFFFFFF).bright(kind == 5).pop();
            b.rect(s * 1.7f - 0.6f, 4.8f, 2.62f, 1.2f, 1.6f, 0x14121A).rect(s * 1.7f - 0.5f, 5.7f, 2.65f, 0.5f, 0.6f, 0xFFFFFF);
        }
        b.pop().skin(GRAIN);
    }

    private static final String[] CRACK = {"a.......", ".a..a...", "..aa.a..", "......a.", ".......a"};

    /** The egg that is left. It wobbles, breaks, and somebody looks out of it. */
    private static void egg(Brush b, float t, float lay, int kind, int[] c) {
        float age = t - lay;
        if (age < 0.05f) return;
        float hatch = 2.95f, gone = smooth(part(t, 3.55f, 3.8f)), y = Math.max(0, 6 - 60 * age * age), shake = t > 2.5f && t < hatch ? 11 * wave(t, 6) * part(t, 2.5f, hatch) : 0, open = out(part(t, hatch, hatch + 0.25f));
        b.push().move(0, y, 0).size(1.35f * (1 - gone));
        if (gone < 1) {
            b.push().turnZ(shake).skin(kind == 3 ? METAL : SMOOTH).on(0, 0, 0, 5.4f, 5, 5.4f, c[7]).on(0, 0.8f, 0, 6.2f, 3.6f, 6.2f, c[7]);
            if (t < hatch) {
                b.on(0, 4.6f, 0, 4.6f, 2.6f, 4.6f, c[7]).on(0, 7, 0, 2.8f, 0.9f, 2.8f, mix(c[7], 0xFFFFFF, 0.3f));
                if (t > 2.65f) b.pixels(CRACK, -2.2f, 2, 3.15f, 0.55f, 0, 0x3A3028);
            }
            b.pop();
            if (open > 0) {
                // the chick with half of the shell on its head
                b.push().move(0, 1.5f + 3.4f * open + 0.5f * Math.abs(wave(t, 2.6f)), 0).turnY(14 * wave(t, 0.9f)).skin(FUR).on(0, 0, 0, 4.2f, 4, 4.2f, kind == 0 || kind == 1 ? 0xFFE04A : c[1]);
                b.skin(SMOOTH).on(0, 1.4f, 2.4f, 1.4f, 0.8f, 1, c[3]);
                for (int s = -1; s <= 1; s += 2) b.rect(s * 1.2f - 0.4f, 2, 2.12f, 0.8f, 0.9f, 0x14121A).bright(true).rect(s * 1.2f - 0.35f, 2.5f, 2.14f, 0.35f, 0.35f, 0xFFFFFF).bright(false);
                b.on(0, 3.6f, 0, 4.8f, 1.9f, 4.8f, c[7]).on(0, 5.4f, 0, 3, 1, 3, mix(c[7], 0xFFFFFF, 0.3f)).pop();
            }
        }
        b.pop().skin(GRAIN);
        Scene.pieces(b, t - hatch, 0.7f, 8, 15, 42, 1.6f, 410, c[7]);
        Scene.puffs(b, t - lay - 0.3f, 5, 8, 3, 3, 90, 0xFFFFFF);
        if (t > hatch) for (int i = 0; i < 6; i++) Props.glint(b, sin(i * 60 + 20) * 10, 5 + 9 * rnd(i + 4), cos(i * 60 + 20) * 10, 6 * (1 - gone), t * 2, i + 640, kind == 3 ? 0xFFE27A : 0xFFFFFF);
    }

    // ---------- bowling ----------

    /** Ball, its light, holes, pin, its stripe, wood 1 and 2, gutter, glow. */
    private static final int[][] LANES = {{0x2E5FC0, 0x5C8CE8, 0x101C3A, 0xF6F4EE, 0xE0342C, 0xD8A468, 0xC48E52, 0x4A4E5A, 0x8CB4FF}, {0xFF3CD8, 0xFF9CEE, 0x2A0A2A, 0x2CF0FF, 0xFF3CD8, 0x1C1440, 0x261A56, 0x3CF0FF, 0xFF3CD8}, {0x3FA850, 0x7CDC8A, 0x10381C, 0xF6FFE8, 0x3FA850, 0x6E9A4A, 0x5C8A3C, 0x3A5A8A, 0x9CF08A},
            {0x2A1A18, 0xFF6A1F, 0xFFC23A, 0xF2E8E0, 0xFF6A1F, 0x4A3230, 0x3A2624, 0xFF6A1F, 0xFF8A2E}, {0xE87A1C, 0xFFB04A, 0x2A140A, 0xE8E4D8, 0x6A3FA0, 0x4A3A5E, 0x3C2E50, 0x2A2038, 0xFFA83C}, {0xF2B52E, 0xFFE68A, 0x8A5A10, 0xFFFFFF, 0xFFC93A, 0xF4ECD8, 0xE4D8BC, 0xD8A020, 0xFFE27A}};

    static void bowling(Brush b, float t, Motion m) {
        int kind = m.style, k = m.color;
        int[] c = kind < LANES.length ? LANES[kind] : new int[]{k, mix(k, 0xFFFFFF, 0.45f), mix(k, 0, 0.75f), 0xF6F4EE, k, 0xD8A468, 0xC48E52, 0x4A4E5A, k};
        float hit = 1.0f, age = t - hit, gone = smooth(part(t, 3.1f, 3.55f)), grow = smooth(part(t, 0, 0.3f));
        boolean neon = kind == 1;
        // the lane rolls out from the winner to the pins
        float near = 74, far = lerp(near, -54, grow), end = lerp(-54, near, gone);
        far = Math.max(far, end);
        end = near;
        if (gone > 0) end = lerp(near, -54, gone);
        b.skin(WOOD);
        if (end - far > 1) {
            for (int i = 0; i < 6; i++) b.push().move(-21 + i * 7, 0.6f, end).turnX(-90).rect(0, 0, 0, 7, end - far, c[5 + i % 2]).pop();
            b.skin(METAL).bright(neon || kind == 3);
            for (int s = -1; s <= 1; s += 2) b.box(s > 0 ? 21 : -23, 0.1f, far, 2, 2, end - far, c[7]);
            b.bright(false).skin(SMOOTH);
            for (int i = -2; i <= 2; i++) {
                float z = 44 - 5 * Math.abs(i);
                if (z > far && z < end) b.push().move(i * 7, 0.75f, z).turnX(-90).bright(neon).pixels(ARROW, -1.5f, -2, 0, 1, 0, c[4]).bright(false).pop();
            }
        }
        float x = 3 * sin(part(t, 0.3f, hit) * 180), z = t < hit ? lerp(96, 12, part(t, 0.3f, hit)) : lerp(12, -92, part(t, hit, hit + 0.75f)), size = Math.min(back(clamp((t - 0.22f) * 7)), 1 - part(t, hit + 0.55f, hit + 0.75f));
        if (size > 0.03f && t < hit + 0.75f) ball(b, t, kind, c, x, z, 9.5f * size);
        // nine pins and the loser in the middle of them
        for (int i = 0; i < 10; i++) {
            int row = i < 1 ? 0 : i < 3 ? 1 : i < 6 ? 2 : 3, first = row * (row + 1) / 2;
            float px = (i - first - row / 2f) * 13, pz = 24 - row * 12;
            if (i == 4) continue;
            float k1 = back(clamp((t - 0.12f - row * 0.06f) * 6)), since = age - (24 - pz) / 230;
            b.push();
            if (since <= 0) b.move(px, 0.7f, pz).size(k1);
            else {
                float left = 1 - smooth(part(since, 1.15f + 0.3f * rnd(i), 1.5f + 0.3f * rnd(i))), go = Math.min(since, 0.95f), a = (float) Math.toDegrees(Math.atan2(px + (rnd(i) - 0.5f) * 8, pz - 34)), v = rnd(i * 3 + 1, 26, 58), up = rnd(i * 5 + 2, 70, 118);
                float y = up * go - 115 * go * go;
                b.move(px + sin(a) * v * go, Math.max(1.5f, y + 1), pz + cos(a) * v * go).turnY(a).move(0, 7, 0).turnX(go * rnd(i + 7, 380, 760)).move(0, -7, 0).size(Math.max(0, left));
            }
            pin(b, kind, c);
            b.pop();
        }
        if (age < 0) {
            float fear = part(t, 0.4f, hit);
            Scene.ghost(b, 0xCDEBFF, 0.85f, 15 + 120 * fear + 10 * wave(t, 9) * fear, 5 * wave(t, 9) * fear, fear > 0 ? Scene.SCARED : Scene.CALM);
        } else thrown(b, 0xCDEBFF, age, 1.15f, -30, -46, 58, 1 - smooth(part(t, 3, 3.5f)));
        Scene.flash(b, age, 12, 110, c[8]);
        Scene.wave(b, age / 0.5f, 60, 4, c[8]);
        Scene.puffs(b, age, 12, 30, 12, 7, 300, 0xFFFFFF, mix(c[8], 0xFFFFFF, 0.6f));
        Scene.pieces(b, age, 1.5f, 18, 56, 95, 3.4f, 1500, kind == 3 ? new int[]{0xFF6A1F, 0xFFC23A, 0x2A1A18} : new int[]{0xFF5C6E, 0xFFD34D, 0x4DD7FF, 0x7CF29B, c[0]});
        // the sign falls down letter by letter
        String word = "STRIKE";
        b.skin(SMOOTH);
        for (int i = 0; i < 6; i++) {
            float at = t - 1.22f - i * 0.07f;
            if (at <= 0 || gone >= 1) continue;
            float y = 40 + 46 * (1 - out(clamp(at * 4.5f))) + 4 * Scene.ring(at - 0.22f, 2.6f, 5) + 1.2f * wave(t + i * 0.12f, 0.9f);
            boolean lit = fract(t * 1.7f - i * 0.12f) < 0.5f;
            b.push().move((i - 2.5f) * 14, y, 2).size(1 - gone).bright(true);
            String[] rows = Scene.glyph(word.charAt(i));
            b.pixels(rows, -5, 0, 0, 2, 0, lit ? mix(c[8], 0xFFFFFF, 0.55f) : c[8]).bright(false);
            b.push().move(0.9f, -0.9f, -1.4f).pixels(rows, -5, 0, 0, 2, 0, mix(c[8], 0x0A0A14, 0.72f)).pop().turnY(180).bright(true).pixels(rows, -5, 0, 1.5f, 2, 0, c[8]).bright(false).pop();
        }
        b.skin(GRAIN);
    }

    private static final String[] ARROW = {".a.", "aaa", "aaa", "a.a"}, FROG = {"cc...cc", "cb...bc", ".......", "b.....b", ".bbbbb."}, GRIN = {"b.....b", "bb...bb", ".......", "b.b.b.b", "bbbbbbb", ".b.b.b."};

    /** A ball out of boxes that rolls to -z. */
    private static void ball(Brush b, float t, int kind, int[] c, float x, float z, float r) {
        b.push().move(x, r + 0.6f, z);
        if (kind == 3) for (int i = 0; i < 9; i++) {
            // it leaves flames behind
            float p = fract(t * 3 + i / 9f), old = b.fade(1 - p);
            b.bright(true).push().move((rnd(i) - 0.5f) * r * 1.4f, (rnd(i * 3) - 0.3f) * r + 6 * p, r * 0.5f + 26 * p).turnY(i * 50).cube(0, 0, 0, r * 0.7f * (1 - 0.6f * p), i % 2 == 0 ? 0xFFC23A : 0xFF6A1F).pop().bright(false);
            b.unfade(old);
        }
        b.turnX(z * -57.3f / Math.max(1, r)).size(r / 9).skin(kind == 5 ? METAL : kind == 4 ? GRAIN : SMOOTH).bright(kind == 1);
        b.cube(0, 0, 0, 18, 10, 10, c[0]).cube(0, 0, 0, 10, 18, 10, c[0]).cube(0, 0, 0, 10, 10, 18, c[0]);
        if (!b.rough) b.cube(0, 0, 0, 15.6f, 15.6f, 9, c[0]).cube(0, 0, 0, 15.6f, 9, 15.6f, c[0]).cube(0, 0, 0, 9, 15.6f, 15.6f, c[0]);
        b.bright(kind == 3 || kind == 1);
        // stripes show how it turns
        b.cube(0, 0, 0, 18.3f, 3, 3, c[1]).cube(0, 0, 0, 2.4f, 18.3f, 7, c[1]);
        if (kind == 2 || kind == 4) b.bright(kind == 4).pixels(kind == 2 ? FROG : GRIN, -4.9f, -4, 9.05f, 1.4f, 0, 0, kind == 2 ? 0x10281A : 0xFFE27A, 0xFFFFFF);
        else for (int i = 0; i < 3; i++) b.rect(i == 2 ? -1 : -3.4f + i * 4.8f, i == 2 ? -3 : 1.2f, 9.05f, 2, 2, c[2]);
        b.bright(false).pop().skin(GRAIN);
    }

    /** A pin that stands on 0, 15 high. */
    private static void pin(Brush b, int kind, int[] c) {
        b.skin(SMOOTH).bright(kind == 1).on(0, 0, 0, 4, 1.6f, 4, c[3]).on(0, 1.5f, 0, 5.6f, 5, 5.6f, c[3]).on(0, 6.4f, 0, 4, 2, 4, c[3]).on(0, 8.3f, 0, 2.7f, 2.8f, 2.7f, c[4]).on(0, 11, 0, 3.6f, 3.4f, 3.6f, c[3]);
        if (!b.rough) {
            b.on(0, 14.3f, 0, 2.2f, 0.7f, 2.2f, c[3]).on(0, 9.2f, 0, 2.8f, 0.8f, 2.8f, c[3]);
            // a little face, afraid of the ball
            for (int s = -1; s <= 1; s += 2) b.rect(s * 0.9f - 0.35f, 12.4f, 1.83f, 0.7f, 1, 0x14121A);
            b.rect(-0.4f, 11.4f, 1.83f, 0.8f, 0.6f, 0x14121A);
        }
        b.bright(false).skin(GRAIN);
    }
}
