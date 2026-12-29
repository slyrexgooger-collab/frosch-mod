package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.cosmetic.Emote.At;
import de.slyrex.frosch.feature.Secrets;
import net.minecraft.sounds.SoundEvents;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Emote.add;

/** All emotes for one player. Everything is a function of the time since the start, so it looks the same on every computer. */
final class Moves {
    private static final int[] PARTY = {0xFF5D73, 0xFFC93A, 0x4ADE80, 0x5BC8FF, 0xB98CFF, 0xFFFFFF};
    private static final int INK = 0x23262E, PAPER = 0xFFFFFF, TEAR = 0x6CC6FF;
    private static final String[] RIBBIT = {
            ".bbbbbbbbbbbbbbbbbbbbbbbbbbb.", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "bbbbbbabbbabbbabbbbabbbabbbbb", "bbbbbbbbbabbbabbbbbbbbbabbbbb", "bbbaabbabbaabbaabbbabbaaabbbb",
            "bbbabbbabbababababbabbbabbbbb", "bbbabbbabbababababbabbbabbbbb", "bbbabbbabbaabbaabbbabbbbabbbb", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbb", ".bbbbbbbbbbbbbbbbbbbbbbbbbbb.", ".....bbb.....................", ".....bb......................"},
            HA = {"a.a..a.", "a.a.a.a", "aaa.aaa", "a.a.a.a", "a.a.a.a"},
            ASK = {".aaa.", "aa.aa", "...aa", "..aa.", "..a..", ".....", "..a.."},
            RAGE = {".aa..aa.", "a..aa..a", "a..aa..a", ".aa..aa.", ".aa..aa.", "a..aa..a", "a..aa..a", ".aa..aa."},
            BULB = {"..aaa..", ".acaaa.", "acaaaaa", "aaaaaaa", ".aaaaa.", "..aaa..", "..bbb..", "..bbb..", "...b..."},
            ZED = {"aaaa", "...a", "..a.", ".a..", "aaaa"};

    private Moves() {
    }

    static void list() {
        add("wave", "Wave", 2.4f, (b, t) -> {
            b.right.set(10, 150 + 20 * wave(t, 2.1f), 0);
            b.left.set(0, 7, 0);
            b.sway = 5;
            b.tip = 8 * wave(t, 1.05f);
            b.nod = -5;
        }).moment(0.12f);

        add("ribbit", "Ribbit", 3.2f, Moves::ribbit).moment(0.3f)
                .with(At.GROUND, (p, t, b) -> {
                    for (int i = 0; i < 2; i++) {
                        float a = part(t, 0.72f + 1.6f * i, 0.86f + 1.6f * i) - part(t, 1.5f + 1.6f * i, 1.6f + 1.6f * i);
                        if (a > 0) p.push().move(9, 31, 5).size(0.42f * back(a)).pixels(RIBBIT, 0, 0, 0, 1, 1, 0x2F9E55, PAPER).pop();
                    }
                }).sound(0.36f, SoundEvents.FROG_LONG_JUMP, 0.5f, 1.1f).sound(0.74f, SoundEvents.FROG_AMBIENT, 0.9f, 1).sound(1.96f, SoundEvents.FROG_LONG_JUMP, 0.5f, 1.2f).sound(2.34f, SoundEvents.FROG_AMBIENT, 0.9f, 1.15f);

        add("cheer", "Cheer", 2.7f, (b, t) -> {
            float up = Math.abs(wave(t, 0.95f));
            b.y = 8 * up;
            b.arms(12, 152 + 12 * wave(t, 3.8f), 0);
            b.legs(0, 14 * up, 0);
            b.nod = -14;
        }).moment(0.3f).with(At.GROUND, (p, t, b) -> {
            p.push().move(0, 34, 0);
            for (int k = 0; k < 2; k++) {
                float age = t - 0.12f - k * 1.05f;
                if (age <= 0 || age > 1.7f) continue;
                int go = k;
                Stage.toss(p, age, 34, 24, 44, 66, 40 * k + 3, (i, a) -> {
                    if (a * 66 > 44 * 2 * rnd(40 * go + 3 + i * 5 + 2, 0.45f, 1)) return;
                    p.turnX(a * 500 + i * 40).turnZ(a * 300).cube(0, 0, 0, 2, 2, 0.3f, PARTY[i % PARTY.length]);
                });
            }
            p.pop();
        }).sound(0.12f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.5f, 1.3f).sound(1.17f, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.5f, 1.5f);

        Emote clap = add("clap", "Clap", 2.7f, (b, t) -> {
            float c = Math.abs(sin(t * 540));
            b.arms(80, 0, 6 + 27 * c);
            b.nod = 5;
            b.tip = 6 * wave(t, 0.75f);
            b.sway = 3 * wave(t, 0.75f);
        }).moment(1 / 6f).with(At.GROUND, (p, t, b) -> {
            float near = Math.abs(sin(t * 540));
            if (near < 0.75f) return;
            p.bright(true).skin(SMOOTH);
            for (int i = 0; i < 6; i++) {
                float w = i * 60 + 30, r = 3 + 9 * (near - 0.75f) * 2;
                p.push().move(sin(w) * r, 23.5f + cos(w) * r, 11).turnZ(-w).cube(0, 0, 0, 0.5f, 2.2f, 0.5f, 0xFFF3B0).pop();
            }
            p.bright(false).skin(GRAIN);
        });
        for (int i = 0; i < 8; i++) clap.sound(1 / 6f + i / 3f, SoundEvents.PLAYER_ATTACK_WEAK, 0.35f, 1.5f + 0.1f * (i % 2));

        add("laugh", "Laugh", 3, (b, t) -> {
            float shakes = wave(t, 5), back = smooth(part(t, 1.35f, 1.8f)) - smooth(part(t, 2.5f, 3));
            b.bend = 20 - 34 * back + 4 * shakes;
            b.nod = 4 - 22 * back + 7 * shakes;
            b.y = 0.5f * shakes;
            b.arms(50, 0, 50);
            b.legs(0, 5, 0);
        }).moment(0.55f).with(At.GROUND, (p, t, b) -> {
            for (int i = 0; i < 7; i++) {
                float a = (t - 0.15f - i * 0.38f) / 1.1f;
                if (a <= 0 || a >= 1) continue;
                int side = i % 2 * 2 - 1;
                p.push().move(side * (9 + 8 * a), 30 + 13 * a, 4).turnZ(-side * 14).size(0.75f * back(Math.min(1, a * 5)) * (1 - part(a, 0.75f, 1)));
                p.bright(true).pixels(HA, -3.5f, -2.5f, 0, 1, 1, i % 2 == 0 ? 0xFFD34D : 0xFF9F5A).bright(false).pop();
            }
        });

        add("cry", "Cry", 3.4f, (b, t) -> {
            float sob = wave(t, 1.7f);
            b.bend = 16 + 3 * sob;
            b.nod = 20 + 3 * sob;
            b.arms(128 + 5 * wave(t, 3.4f), 0, 34);
            b.y = 0.35f * sob;
        }).moment(1.2f).with(At.GROUND, Moves::tears).sound(0.3f, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1, 1).sound(1.1f, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1, 1.2f).sound(2, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1, 0.9f);

        add("angry", "Angry", 2.8f, (b, t) -> {
            float step = wave(t, 1.8f);
            b.rightLeg.set(48 * Math.max(0, step), 0, 0);
            b.leftLeg.set(48 * Math.max(0, -step), 0, 0);
            b.right.set(-14 * step, 20 + 3 * wave(t, 9), 0);
            b.left.set(14 * step, 20 - 3 * wave(t, 9), 0);
            b.bend = 12;
            b.nod = 4;
            b.shake = 9 * wave(t, 3.6f);
            b.sway = -5 * step;
        }).moment(0.14f).with(At.GROUND, (p, t, b) -> {
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 5; i++) {
                float a = fract(t * 1.1f + i / 5f);
                p.cube(s * (5 + 9 * a), 29 + 5 * a + 1.5f * rnd(i), 3, 1.2f + 2.6f * a, alpha(0xF4F4F4, 0.75f * (1 - a) * Math.min(1, t * 4)));
            }
            p.bright(true).push().move(7.5f, 35, 5).size(0.62f + 0.08f * wave(t, 3.6f)).turnZ(8).pixels(RAGE, -4, -4, 0, 1, 1, 0xFF3B4A).pop().bright(false);
        }).sound(0.28f, SoundEvents.PLAYER_SMALL_FALL, 0.6f, 0.7f).sound(0.56f, SoundEvents.PLAYER_SMALL_FALL, 0.6f, 0.7f).sound(0.84f, SoundEvents.PLAYER_SMALL_FALL, 0.6f, 0.7f).sound(0.1f, SoundEvents.FIRE_EXTINGUISH, 0.25f, 1.6f);

        add("facepalm", "Facepalm", 2.7f, (b, t) -> {
            float up = back(part(t, 0.1f, 0.45f)), after = smooth(part(t, 0.4f, 0.65f));
            b.right.set(127 * up, 0, 33 * up);
            b.left.set(0, 6, 0);
            b.nod = 24 * after;
            b.shake = 14 * wave(t - 0.8f, 0.8f) * part(t, 0.8f, 1);
            b.bend = 7 * after;
            b.sway = -4 * after;
        }).moment(1.1f).sound(0.38f, SoundEvents.PLAYER_ATTACK_WEAK, 0.5f, 1.3f);

        add("shrug", "Shrug", 2.3f, (b, t) -> {
            float up = back(part(t, 0.05f, 0.35f));
            b.arms(38 * up, 52 * up, -24 * up);
            b.tip = 15 * up;
            b.nod = -4 * up;
            b.y = 0.8f * up;
        }).moment(1).with(At.GROUND, (p, t, b) -> {
            float a = back(part(t, 0.3f, 0.55f));
            if (a > 0) p.bright(true).push().move(0, 39 + 0.6f * wave(t, 0.8f), 0).turnY(18 * wave(t, 0.5f)).size(a).pixels(ASK, -2.5f, -3.5f, -0.5f, 1, 1, 0xFFD34D).pop().bright(false);
        });

        add("think", "Idea", 3.8f, (b, t) -> {
            float idea = back(part(t, 2.3f, 2.5f)), wonder = 1 - part(t, 2.2f, 2.35f);
            b.right.set(lerp(120, 168, idea), 0, lerp(33, 0, idea));
            b.left.set(50 * wonder, 6, 58 * wonder);
            b.nod = 8 * wonder - 14 * idea;
            b.shake = 14 * wave(t, 0.35f) * wonder;
            b.tip = 7 * wonder;
            b.y = 1.2f * idea;
        }).moment(3).with(At.GROUND, (p, t, b) -> {
            float bulb = back(part(t, 2.3f, 2.5f));
            for (int i = 0; i < 3 && t < 2.3f; i++) {
                float a = part(t, 0.4f + i * 0.35f, 0.55f + i * 0.35f);
                if (a > 0) p.cube(4 - 4 * i, 37 + 0.7f * wave(t - i * 0.15f, 1.2f), 0, 2.1f * back(a), PAPER);
            }
            if (bulb <= 0) return;
            p.bright(true).push().move(2, 39.5f, 0).size(bulb).pixels(BULB, -3.5f, -4.5f, -0.5f, 1, 1, 0xFFD94A, 0x9AA3B2, 0xFFF6C8).pop().bright(false);
            p.glow(2, 41, 0, 15 * bulb * (1 + 0.06f * wave(t, 2)), 0xFFD94A, 0.55f);
        }).sound(2.3f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5f, 1.4f);

        add("heart", "Heart", 3, (b, t) -> {
            // both hands hold it in front of the chest, then they open and it flies up
            float hold = smooth(part(t, 0, 0.3f)), open = back(part(t, 0.55f, 0.9f));
            b.arms(lerp(76 * hold, 62, open), 50 * open, lerp(27 * hold, -14, open));
            b.sway = 5 * wave(t, 0.7f) * open;
            b.nod = 8 * hold - 16 * open;
            b.tip = 6 * wave(t, 0.7f);
            b.bend = 5 * hold - 8 * open;
        }).moment(1.2f).with(At.GROUND, (p, t, b) -> {
            float a = back(part(t, 0.12f, 0.4f)) * (1 - part(t, 2.75f, 3)), up = smooth(part(t, 0.55f, 1)), big = lerp(5, 11, up) * a;
            if (a > 0) p.bright(true).push().move(-1.5f * wave(t, 0.7f) * up, lerp(24, 43, up), lerp(12, 0, up)).size(1 + 0.12f * hill(fract(t * 1.7f))).thick(HEART, big, 0.2f * big, 0xFF4D7A).pop().bright(false);
            for (int i = 0; i < 7; i++) {
                float q = (t - 0.6f - i * 0.28f) / 1.2f;
                if (q <= 0 || q >= 1) continue;
                float s = 3.4f * hill(q) + 0.6f;
                p.bright(true).push().move((rnd(i) - 0.5f) * 22 + 1.5f * wave(q, 1.5f), 36 + 15 * q, (rnd(i + 9) - 0.5f) * 8).thick(HEART, s, 0.8f, i % 2 == 0 ? 0xFF8FB0 : 0xFF5C86).pop().bright(false);
            }
        }).sound(0.4f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.4f).sound(0.7f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.8f);

        add("salute", "Salute", 2.2f, (b, t) -> {
            float up = back(part(t, 0.05f, 0.3f)), off = smooth(part(t, 1.6f, 1.85f));
            b.right.set(lerp(131 * up, 75, off), 0, lerp(24 * up, -8, off));
            b.nod = -5 * up;
            b.bend = -3 * up;
        }).moment(0.9f);

        add("bow", "Bow", 2.6f, (b, t) -> {
            float low = smooth(part(t, 0.1f, 0.65f)) - smooth(part(t, 1.7f, 2.3f));
            b.bend = 55 * low;
            b.nod = -6 * low;
            b.right.set(66 * low, 0, 56 * low);
            b.left.set(-34 * low, 16 * low, 0);
            b.leftLeg.set(-10 * low, 0, 0);
        }).moment(1.1f);

        add("flex", "Flex", 3.2f, (b, t) -> {
            float next = smooth(part(t, 1.45f, 1.7f)), pump = Math.abs(wave(t, 0.85f));
            b.arms(lerp(20, 50 + 6 * pump, next), lerp(118 + 12 * pump, 0, next), lerp(0, 40 + 8 * pump, next));
            b.bend = -5 + 17 * next;
            b.nod = -8 * next;
            b.shake = 16 * wave(t, 0.6f) * next;
            b.legs(0, 6, 0);
            b.y = 0.6f * pump;
        }).moment(0.3f).with(At.GROUND, (p, t, b) -> {
            for (int i = 0; i < 5; i++) Props.glint(p, (rnd(i + 3) - 0.5f) * 30, 18 + 18 * rnd(i + 11), 5, 4.5f, t + i * 0.31f, i * 7, 0xFFF3B0);
        });

        add("selfie", "Selfie", 3.4f, (b, t) -> {
            float up = back(part(t, 0.05f, 0.4f));
            b.right.set(98 * up, 0, -14 * up);
            b.left.set(12 * up, 142 * smooth(part(t, 0.6f, 0.85f)), 0);
            b.shake = -14 * up;
            b.tip = 12 * smooth(part(t, 0.7f, 1));
            b.nod = -6 * up;
            b.twist = 10 * up;
            b.sway = 4 * smooth(part(t, 0.7f, 1));
        }).moment(1.5f).with(At.ARM, (p, t, b) -> {
            float flash = 1 - Math.abs(t - 1.95f) / 0.11f;
            p.push().move(-1, -11.4f, 1.6f);
            p.cube(0, 0, 0, 3.8f, 0.9f, 6.6f, 0x3BB273).bright(true).cube(0, 0.5f, 0, 3.2f, 0.12f, 5.9f, t > 2.05f ? 0xFFE9B8 : 0x9BD8FF).bright(false);
            p.cube(-1, -0.5f, 2.2f, 1, 0.3f, 1, INK);
            if (flash > 0) p.glow(0, 2, 2, 34 * flash, PAPER, 1.6f * flash);
            p.pop();
        }).sound(1.87f, SoundEvents.SPYGLASS_USE, 1, 1.5f);

        add("backflip", "Backflip", 2.2f, (b, t) -> {
            float p = part(t, 0.3f, 1.05f), low = hill(part(t, 0.04f, 0.36f)) + 0.8f * hill(part(t, 1.03f, 1.35f)), tuck = hill(p), end = back(part(t, 1.3f, 1.55f));
            b.pivot = 15;
            b.y = 29 * tuck - squat(38 * low);
            b.lean = -360 * lerp(p, smooth(p), 0.6f);
            b.bend = 24 * low + 14 * tuck;
            b.arms(70 * tuck - 45 * hill(part(t, 0.04f, 0.4f)), 150 * end, 0);
            b.rightLeg.set(72 * tuck + 38 * low, 0, 0);
            b.leftLeg.set(72 * tuck - 38 * low, 0, 0);
        }).moment(0.62f).sound(0.3f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.4f, 1.6f).sound(1.05f, SoundEvents.PLAYER_SMALL_FALL, 0.7f, 1);

        add("spin", "Pirouette", 2.6f, (b, t) -> {
            float p = part(t, 0.25f, 1.95f), high = smooth(part(t, 0.3f, 0.7f)) - smooth(part(t, 1.9f, 2.15f)), end = smooth(part(t, 2, 2.2f));
            b.turn = 1440 * smooth(p);
            b.arms(10 * high, lerp(75 * smooth(part(t, 0, 0.25f)), 158, high) * (1 - end) + 60 * end, 0);
            b.rightLeg.set(38 * high - 22 * end, 16 * high, 0);
            b.y = 1.6f * high;
            b.bend = 24 * end;
        }).moment(1.1f).with(At.GROUND, (p, t, b) -> {
            float a = smooth(part(t, 0.4f, 0.8f)) - smooth(part(t, 1.6f, 2));
            for (int i = 0; i < 10 && a > 0; i++) {
                float w = i * 36 + t * 260, y = fract(i / 10f + t * 0.45f);
                p.bright(true).push().turnY(w).move(0, 2 + 30 * y, 9 + 2 * y).turnY(t * 400).pic(STAR, 2.6f * a * hill(y), 2.6f * a * hill(y), 0xFFE48A).pop().bright(false);
            }
        }).sound(0.3f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.3f, 1.8f);

        add("groove", "Groove", 2, (b, t) -> {
            float s = wave(t, 1), beat = Math.abs(s);
            b.y = 1.8f * beat;
            b.sway = 10 * s;
            b.twist = 14 * wave(t, 0.5f);
            b.right.set(95 + 38 * s, 6, 14);
            b.left.set(95 - 38 * s, 6, 14);
            b.rightLeg.set(16 * Math.max(0, s), 4, 0);
            b.leftLeg.set(16 * Math.max(0, -s), 4, 0);
            b.tip = -9 * s;
            b.nod = 7 * beat;
        }).loops().moment(0.25f);

        add("swing", "Side swing", 1.6f, (b, t) -> {
            float s = wave(t, 1.25f), front = wave(t, 0.625f);
            b.right.set(22 * front, 44 * s, 0);
            b.left.set(-22 * front, -44 * s, 0);
            b.sway = -11 * s;
            b.x = -1.4f * s;
            b.legs(0, 5, 0);
            b.y = 0.8f * Math.abs(s);
            b.tip = 7 * s;
        }).loops().moment(0.2f);

        add("robot", "Robot", 4, Moves::robot).loops().moment(0.9f);

        add("kicks", "Squat kicks", 1.2f, (b, t) -> {
            float f = fract(t / 1.2f), one = hill(part(f, 0, 0.5f)), two = hill(part(f, 0.5f, 1));
            b.y = -squat(66) + 1.2f * (one + two);
            b.rightLeg.set(66 + 32 * one, 6, 0);
            b.leftLeg.set(66 + 32 * two, 6, 0);
            b.arms(86, 0, 62);
            b.bend = -9;
            b.tip = 5 * (one - two);
        }).loops().moment(0.3f);

        add("breaks", "Breakdance", 2.4f, (b, t) -> {
            float in = smooth(part(t, 0, 0.35f));
            b.pivot = 14;
            b.lean = -90 * in;
            b.y = -11 * in;
            b.turn = 430 * Math.max(0, t - 0.15f);
            b.rightLeg.set(78 + 26 * wave(t, 1.3f), 30, 0);
            b.leftLeg.set(78 - 26 * wave(t, 1.3f), 30, 0);
            b.arms(10, 82, 0);
            b.low = 18 * in;
            b.look = 1 - in;
            b.nod = 14;
        }).loops().moment(0.75f).with(At.GROUND, (p, t, b) -> {
            for (int i = 0; i < 8; i++) {
                float a = fract(t * 1.4f + i / 8f), w = i * 45 + t * 430;
                p.cube(sin(w) * (13 + 7 * a), 0.8f + 3 * a, cos(w) * (13 + 7 * a), 2.6f * (1 - a) + 0.6f, alpha(0xE9E2D3, 0.7f * (1 - a) * part(t, 0.3f, 0.6f)));
            }
        });

        add("guitar", "Guitar solo", 2, (b, t) -> {
            float beat = Math.abs(wave(t, 1));
            b.right.set(44 + 13 * wave(t, 4), 0, 40);
            b.left.set(66, 34 + 4 * wave(t, 1), 0);
            b.bend = -9 + 5 * wave(t, 0.5f);
            b.nod = 2 + 17 * beat;
            b.twist = 8 * wave(t, 0.5f);
            b.rightLeg.set(-8, 10, 0);
            b.leftLeg.set(14, 8, 0);
            b.y = 0.5f * beat;
        }).loops().moment(0.25f).with(At.CHEST, (p, t, b) -> guitar(p)).with(At.GROUND, (p, t, b) -> {
            for (int i = 0; i < 6; i++) {
                float a = fract(t * 0.5f + i / 6f);
                p.bright(true).push().move((i % 2 * 2 - 1) * (9 + 6 * a) + wave(a, 1.5f), 20 + 26 * a, 4).pic(i % 3 == 0 ? NOTES : NOTE, 4.4f * hill(a), 5 * hill(a), PARTY[i % 5]).pop().bright(false);
            }
        }).sound(0, SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.5f, 0.75f).sound(0.5f, SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.5f, 1).sound(1, SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.5f, 1.12f).sound(1.25f, SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.5f, 1.33f).sound(1.5f, SoundEvents.NOTE_BLOCK_GUITAR.value(), 0.5f, 1.12f);

        add("zombie", "Zombie", 2, (b, t) -> {
            float s = wave(t, 0.5f);
            b.right.set(88 + 5 * wave(t, 1.5f), 0, 2);
            b.left.set(94 + 5 * wave(t + 0.2f, 1.5f), 0, 2);
            b.rightLeg.set(20 * s, 0, 0);
            b.leftLeg.set(-20 * s, 0, 0);
            b.sway = 7 * s;
            b.tip = 14 + 4 * s;
            b.bend = 9;
            b.nod = -4;
        }).loops().moment(0.4f).sound(0.2f, SoundEvents.ZOMBIE_AMBIENT, 0.35f, 1.2f);

        add("sit", "Sit down", 4, (b, t) -> {
            float air = wave(t, 0.25f);
            b.y = -10;
            b.legs(87, 0, -11);
            b.arms(-16, 15, 0);
            b.bend = -5 + 1.2f * air;
            b.nod = -1.2f * air;
            b.low = 10;
        }).loops().moment(1);

        add("sleep", "Nap", 4, (b, t) -> {
            float air = wave(t, 0.25f);
            b.pivot = 14;
            b.lean = -90;
            b.y = -9.4f;
            b.right.set(24 + 2 * air, 0, 30);
            b.left.set(26 + 2 * air, 0, 26);
            b.legs(2, 2, 0);
            b.look = 0;
            b.low = 20;
        }).loops().moment(1.4f).with(At.GROUND, (p, t, b) -> {
            float air = 0.35f * wave(t, 0.25f);
            p.on(0, 0, -14, 14, 2.4f, 9, 0xF3F0E6).on(0, 0.4f, -14, 13, 2.6f, 8, 0xFFFFFF);
            p.on(0, 0, 5.5f, 12.5f, 7.6f + air, 17, 0x3F8F6B).on(0, 7.6f + air, -2, 12.7f, 0.5f, 2.6f, 0xF3F0E6);
            for (int i = 0; i < 3; i++) {
                float a = fract(t * 0.32f + i / 3f);
                p.bright(true).push().move(5 + 7 * a, 12 + 16 * a, -13).turnZ(-8 + 10 * wave(a, 1)).size((0.5f + 0.7f * a) * Math.min(1, 5 * hill(a))).pixels(ZED, -2, -2.5f, 0, 1, 0.8f, 0x9BD0FF).pop().bright(false);
            }
        });

        add("rain", "Money rain", 2.4f, (b, t) -> {
            float s = wave(t, 1.25f);
            b.right.set(120 + 48 * s, 0, -6);
            b.left.set(120 - 48 * s, 0, -6);
            b.nod = -16;
            b.sway = 4 * s;
            b.y = 1.2f * Math.abs(s);
        }).loops().moment(1.3f).secret(Secrets.Secret.COINS).with(At.GROUND, Moves::money).sound(0.2f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25f, 0.8f).sound(0.6f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25f, 1).sound(1, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25f, 1.2f).sound(1.4f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25f, 0.9f).sound(1.8f, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25f, 1.1f);

        add("slip", "Banana slip", 3.2f, Moves::slip).moment(1.05f).secret(Secrets.Secret.BANANAS).with(At.GROUND, Moves::stars)
                .sound(0.78f, SoundEvents.SLIME_SQUISH_SMALL, 0.8f, 1.4f).sound(1.3f, SoundEvents.PLAYER_SMALL_FALL, 0.8f, 0.9f).sound(1.5f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 1.6f).sound(2.6f, SoundEvents.CHICKEN_EGG, 0.4f, 1.3f);
    }

    /** Runs, slips on a peel, lies there with stars around the head, and gets up again. */
    private static void slip(Body b, float t) {
        float run = part(t, 0, 0.12f) * (1 - part(t, 0.72f, 0.8f)), fall = part(t, 0.78f, 1.3f), up = smooth(part(t, 2.55f, 3.1f)), flat = smooth(fall) * (1 - up);
        float step = wave(t, 2.4f) * run;
        b.right.set(-48 * step + 120 * flat, 34 * flat, 0);
        b.left.set(48 * step + 120 * flat, 34 * flat, 0);
        b.rightLeg.set(46 * step + 58 * hill(fall) + 8 * flat, 6 * flat, 0);
        b.leftLeg.set(-46 * step + 72 * hill(fall) + 14 * flat, 6 * flat, 0);
        b.bend = 9 * run;
        b.lean = -88 * flat;
        b.y = 1.2f * Math.abs(step) + 13 * hill(fall) - 9.8f * flat + 1.5f * hill(part(t, 1.3f, 1.5f));
        b.z = 5 * flat;
        b.nod = 12 * flat * (0.5f + 0.5f * wave(t, 1.2f));
        b.look = 1 - flat;
        b.low = 20 * flat;
    }

    private static final String[] TWINKLE = {"..a..", "aaaaa", ".aaa.", ".a.a."};

    /** The peel that shoots away, and the stars. */
    private static void stars(Brush p, float t, Body b) {
        float come = smooth(part(t, 0.15f, 0.75f)), away = part(t, 0.8f, 1.9f), size = Math.min(1, come * 6) * (1 - part(t, 1.7f, 1.95f));
        if (size > 0.02f) {
            p.push().move(3 * away, 13 * hill(part(away, 0, 0.7f)), 30 * (1 - come) + 2 + 44 * out(away)).turnX(620 * smooth(away)).turnY(40).size(0.95f * size);
            Bananas.peel(p, Bananas.TONES[0]);
            p.pop();
        }
        float on = part(t, 1.35f, 1.5f) * (1 - part(t, 2.5f, 2.65f));
        if (on > 0) for (int i = 0; i < 4; i++) {
            float a = t * 240 + i * 90;
            p.bright(true).push().move(7.5f * sin(a), 7 + wave(t + i * 0.25f, 1), -17 + 7.5f * cos(a)).size(0.75f * back(on)).pixels(TWINKLE, -2.5f, -2, 0, 1, 0.8f, 0xFFE24A).pop().bright(false);
        }
    }

    /** How far the hips sink when both legs are this far away from standing straight, so that the feet stay on the ground. */
    private static float squat(float degrees) {
        return 12 - 12 * cos(degrees) - 2 * sin(degrees) * (degrees > 0 ? 1 : 0);
    }

    /** Sits like a frog and hops two times. */
    private static void ribbit(Body b, float t) {
        float f = Math.min(t, 3.19f) % 1.6f, up = hill(part(f, 0.36f, 0.72f));
        float low = Math.max(smooth(part(f, 0, 0.2f)) - smooth(part(f, 0.33f, 0.42f)), smooth(part(f, 0.68f, 0.76f)) - smooth(part(f, 1.42f, 1.6f)));
        b.y = 17 * up - squat(76 * low);
        b.bend = 40 * low + 14 * up;
        b.nod = -36 * low - 8 * up;
        b.arms(56 * low + 118 * up, 16 * low, 0);
        b.legs(76 * low - 30 * up, 0, -34 * low);
        b.low = 9 * low;
    }

    private static void robot(Body b, float t) {
        float[][] steps = {{90, 0, 0, 90, 20}, {90, 90, 0, 0, 20}, {0, 90, 90, 0, -20}, {0, 0, 90, 90, -20}, {90, 0, 90, 0, 0}, {160, 0, 20, 0, 24}, {20, 0, 160, 0, -24}, {0, 45, 0, 45, 0}};
        int n = (int) (t * 2);
        float q = out(Math.min(1, fract(t * 2) * 4.5f));
        float[] a = steps[(n + 7) % 8], c = steps[n % 8];
        b.right.set(lerp(a[0], c[0], q), lerp(a[1], c[1], q), 0);
        b.left.set(lerp(a[2], c[2], q), lerp(a[3], c[3], q), 0);
        b.twist = lerp(a[4], c[4], q);
        b.shake = -lerp(a[4], c[4], q) * 1.4f;
        b.y = 0.7f * hill(q);
        b.bend = n % 2 == 0 ? 4 * q : 4 * (1 - q);
    }

    private static void tears(Brush p, float t, Body b) {
        float start = part(t, 0.3f, 0.6f);
        p.bright(true).skin(SMOOTH);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) {
            float a = fract(t * 1.25f + i / 9f), side = 4 + 10 * a, y = 27 + 17 * a - 44 * a * a;
            p.cube(s * side, Math.max(0.4f, y), 6.5f + 2 * a, (1.5f - 0.7f * a) * start, alpha(TEAR, 0.9f));
        }
        float pool = 9 * smooth(part(t, 0.8f, 3));
        if (pool > 0) p.on(0, 0.05f, 8, pool * 2, 0.3f, pool, alpha(TEAR, 0.6f)).on(0, 0.04f, 8, pool * 1.4f, 0.3f, pool * 1.5f, alpha(TEAR, 0.6f));
        p.bright(false).skin(GRAIN);
    }

    /** Hangs in front of the body; the neck goes up to the left hand. */
    private static void guitar(Brush p) {
        p.push().move(-0.5f, -9, 3.6f).turnZ(-62);
        p.cube(0, -3.2f, 0, 8, 6.2f, 2, 0xC4452E).cube(0, 1.4f, 0, 6, 4.4f, 2, 0xC4452E).cube(0, -3.2f, 0.2f, 6.4f, 4.6f, 2, 0xE86A45);
        p.cube(0, -0.6f, 1.1f, 2.6f, 2.6f, 0.3f, INK).cube(0, -4.4f, 1.3f, 3.6f, 0.8f, 0.5f, INK);
        p.cube(0, 9, 0.6f, 1.5f, 13, 1, 0x6B4428).cube(0, 16.6f, 0.5f, 2.4f, 3, 1.1f, 0x3A2416);
        for (int i = -1; i <= 1; i++) p.cube(i * 0.42f, 5.6f, 1.3f, 0.14f, 20, 0.14f, 0xE8E8E8);
        for (int i = 0; i < 2; i++) p.cube(-1.5f, 15.8f + i * 1.5f, 0.5f, 0.8f, 0.6f, 0.6f, 0xD9D9D9).cube(1.5f, 15.8f + i * 1.5f, 0.5f, 0.8f, 0.6f, 0.6f, 0xD9D9D9);
        p.pop();
    }

    /** Coins and notes that fly up out of both hands and fall around the player. */
    private static void money(Brush p, float t, Body b) {
        int n = p.rough ? 12 : 26;
        for (int i = 0; i < n; i++) {
            float a = fract(t / 2.1f + i / (float) n), go = t - a * 2.1f;
            if (go < 0) continue;
            float w = rnd(i * 3 + 1) * 360, far = 5 + 21 * out(a) * rnd(i * 5 + 2, 0.5f, 1), y = 30 + 52 * a - 82 * a * a;
            p.push().move((i % 2 * 2 - 1) * 5 * (1 - a) + sin(w) * far, Math.max(0.6f, y), 5 * (1 - a) + cos(w) * far);
            if (i % 3 == 0) {
                p.turnY(w + a * 300).turnX(70 + 40 * wave(a, 2)).cube(0, 0, 0, 5, 2.8f, 0.2f, 0x5FBF7A).cube(0, 0, 0.1f, 4, 1.9f, 0.2f, 0x9FE0AE).cube(0, 0, 0.18f, 1.2f, 1.2f, 0.2f, 0x3E8F58);
            } else {
                p.turnY(w + a * 900).turnX(a * 500);
                Stage.coin(p, 1.7f);
            }
            p.pop();
        }
    }
}
