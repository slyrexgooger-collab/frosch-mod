package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.cosmetic.Emote.At;
import net.minecraft.sounds.SoundEvents;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;
import static de.slyrex.frosch.cosmetic.Emote.add;

/**
 * All emotes for two players. They look at each other, so both of them move their right hand. While nobody has joined
 * yet, the first one holds out a hand. What belongs to both is painted by the first one, half of the gap in front.
 */
final class Pairs {
    private static final int LIGHT = 0xFFF0B0;
    private static final String[] WINNER = {"a...a...a", "aa.aaa.aa", "aaaaaaaaa", "aaaaaaaaa", "bbbbbbbbb"};

    private Pairs() {
    }

    static void list() {
        add("highfive", "High five", 1.8f, (b, t) -> {
            if (b.waits) {
                b.right.set(168 + 5 * wave(t, 1), 0, 0);
                b.left.set(0, 7, 0);
                b.sway = 4;
                return;
            }
            float up = smooth(part(t, 0, 0.35f)), hit = in(part(t, 0.4f, 0.56f)), off = smooth(part(t, 0.75f, 1.3f));
            b.right.set(lerp(lerp(178 * up, 111, hit), 40, off), 0, lerp(27 * hit, 0, off));
            b.left.set(0, 8 + 14 * hill(part(t, 0.3f, 0.9f)), 0);
            b.y = 5 * hill(part(t, 0.36f, 0.76f));
            b.twist = 12 * hit * (1 - off);
            b.nod = -6;
        }).pair(17.5f).moment(0.58f).with(At.GROUND, (p, t, b) -> burst(p, b, t - 0.56f, 27.5f, 8.7f)).sound(0.55f, SoundEvents.PLAYER_ATTACK_STRONG, 0.7f, 1.5f).sound(0.56f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, 1.6f);

        add("shake", "Handshake", 2.6f, (b, t) -> {
            float grip = b.waits ? 1 : smooth(part(t, 0, 0.3f)), much = b.waits ? 0.25f : part(t, 0.35f, 0.5f) - part(t, 1.9f, 2.1f);
            b.right.set(65 * grip + 10 * wave(t, 2.6f) * much, 0, 29 * grip);
            b.left.set(0, 6, 0);
            b.bend = 5 * grip;
            b.nod = 7 * hill(part(t, 0.4f, 1.1f));
        }).pair(17).moment(0.9f);

        add("hug", "Hug", 3.4f, (b, t) -> {
            float close = b.waits ? 0 : smooth(part(t, 0, 0.45f)), side = b.role == 0 ? 1 : -1;
            b.arms(lerp(66, 88 + 8 * side, close), lerp(34 + 3 * wave(t, 0.8f), 0, close), lerp(0, 24 + 4 * wave(t, 1.1f), close));
            if (b.waits) return;
            b.x = 1.6f * close;
            b.tip = 14 * close;
            b.sway = 4 * side * wave(t, 0.55f) * close;
            b.bend = 4 * close;
        }).pair(7.5f).moment(1.3f).with(At.GROUND, (p, t, b) -> {
            if (b.role != 0 || b.waits) return;
            for (int i = 0; i < 9; i++) {
                float q = (t - 0.5f - i * 0.27f) / 1.3f;
                if (q <= 0 || q >= 1) continue;
                float s = 3.6f * hill(q) + 0.5f;
                p.bright(true).push().move((rnd(i) - 0.5f) * 20 + 1.5f * wave(q, 1.4f), 32 + 16 * q, 3.7f).turnY(90).thick(HEART, s, 0.8f, i % 2 == 0 ? 0xFF8FB0 : 0xFF4D7A).pop().bright(false);
            }
        }).sound(0.45f, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.2f);

        add("bump", "Fist bump", 1.9f, (b, t) -> {
            if (b.waits) {
                b.right.set(80 + 4 * wave(t, 1.2f), 0, 20);
                b.left.set(0, 7, 0);
                return;
            }
            float back = smooth(part(t, 0, 0.3f)), hit = in(part(t, 0.32f, 0.46f)), boom = back(part(t, 0.62f, 0.9f)), off = smooth(part(t, 1.35f, 1.8f));
            b.right.set(lerp(lerp(lerp(-36 * back, 84, hit), 128, boom), 0, off), 24 * boom * (1 - off) + 5 * wave(t, 9) * boom * (1 - off), lerp(23 * hit, 0, boom));
            b.left.set(0, 7, 0);
            b.twist = (-14 * back + 26 * hit) * (1 - off);
            b.bend = 5 * hit * (1 - boom);
        }).pair(20).moment(0.5f).with(At.GROUND, (p, t, b) -> burst(p, b, t - 0.46f, 21.5f, 10)).sound(0.45f, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.6f, 1.3f).sound(0.64f, SoundEvents.FIREWORK_ROCKET_BLAST, 0.4f, 1.7f);

        add("rps", "Rock paper scissors", 5, Pairs::play).pair(36).moment(2.4f).with(At.GROUND, Pairs::hands)
                .sound(0.45f, SoundEvents.NOTE_BLOCK_HAT.value(), 0.8f, 1).sound(0.95f, SoundEvents.NOTE_BLOCK_HAT.value(), 0.8f, 1).sound(1.45f, SoundEvents.NOTE_BLOCK_HAT.value(), 0.8f, 1)
                .sound(1.95f, SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f, 1.2f).sound(2.9f, SoundEvents.PLAYER_LEVELUP, 0.35f, 1.5f);

        add("waltz", "Dance for two", 8, (b, t) -> {
            float hold = b.waits ? 0.7f : smooth(part(t, 0, 0.5f)), step = wave(t, 0.75f);
            b.right.set(76 * hold + 4 * step, 0, b.waits ? 0 : 8 * hold);
            b.left.set(b.waits ? 0 : 82 * hold - 4 * step, 0, 14 * hold);
            if (b.waits) {
                b.bend = 12;
                return;
            }
            int side = b.role == 0 ? 1 : -1;
            b.orbit = 90 * Math.max(0, t - 0.4f);
            b.y = 1.3f * Math.abs(step) * hold;
            b.rightLeg.set(18 * step * side * hold, 0, 0);
            b.leftLeg.set(-18 * step * side * hold, 0, 0);
            b.sway = 5 * wave(t, 0.375f) * side * hold;
            b.tip = 4 * wave(t, 0.375f) * side * hold;
        }).pair(14).moment(1.5f).with(At.GROUND, (p, t, b) -> {
            if (b.role != 0 || b.waits) return;
            for (int i = 0; i < 6; i++) {
                float a = fract(t * 0.4f + i / 6f), w = i * 60 - b.orbit * 0.5f;
                p.bright(true).push().move(sin(w) * 17, 14 + 26 * a, 7 + cos(w) * 17).turnY(w + 90).pic(i % 2 == 0 ? NOTE : NOTES, 4 * hill(a), 4.6f * hill(a), i % 3 == 0 ? 0xFFC93A : 0x8BE0C0).pop().bright(false);
            }
        }).sound(0.4f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.4f, 0.75f).sound(0.85f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.3f, 1.12f).sound(1.3f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.3f, 1.12f)
                .sound(1.75f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.4f, 0.84f).sound(2.2f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.3f, 1.26f).sound(2.65f, SoundEvents.NOTE_BLOCK_HARP.value(), 0.3f, 1.26f);

        add("catch", "Play ball", 7.2f, Pairs::ball).pair(52).moment(0.75f).with(At.GROUND, (p, t, b) -> {
            if (b.role != 0) return;
            float[] at = flight(b.waits ? 0 : t);
            p.push().move(0, at[0], at[1]).turnX(t * 220).turnZ(25);
            p.ball(0, 0, 0, 3.2f, 0xFF5D73, 0xFFFFFF, 0xFFC93A, 0xFFFFFF, 0x4ADE80, 0xFFFFFF, 0x5BC8FF).pop();
        }).sound(0.42f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.25f, 1.6f).sound(1.3f, SoundEvents.PAINTING_PLACE, 0.8f, 1.1f).sound(2.22f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.25f, 1.6f).sound(3.1f, SoundEvents.PAINTING_PLACE, 0.8f, 1.1f)
                .sound(4.02f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.25f, 1.6f).sound(4.9f, SoundEvents.PAINTING_PLACE, 0.8f, 1.1f).sound(5.82f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.25f, 1.6f).sound(6.7f, SoundEvents.PAINTING_PLACE, 0.8f, 1.1f);
    }

    /** Rays and stars where two hands meet. */
    private static void burst(Brush p, Body b, float age, float y, float z) {
        if (b.role != 0 || b.waits || age <= 0 || age > 0.6f) return;
        float a = age / 0.6f, wide = 13 * out(a);
        p.glow(0, y, z, 17 * (1 - a), LIGHT, 1.2f * (1 - a));
        p.bright(true).skin(SMOOTH);
        for (int i = 0; i < 12; i++) {
            float w = i * 30 + 18 * rnd(i), r = wide * rnd(i + 5, 0.7f, 1.1f);
            // half of them can be seen from the front, half from the side
            p.push().move(0, y, z).turnY(i % 4 < 2 ? 0 : 90).turnZ(w).move(0, r, 0);
            if (i % 2 == 0) p.cube(0, 0, 0, 0.6f, 3.4f * (1 - a), 0.6f, 0xFFFFFF);
            else p.turnZ(a * 200).pic(STAR, 3.8f * (1 - a), 3.8f * (1 - a), 0xFFD34D);
            p.pop();
        }
        p.bright(false).skin(GRAIN);
    }

    // ---------- rock, paper, scissors ----------

    /** What somebody shows: 0 rock, 1 paper, 2 scissors. */
    private static int hand(int luck, int role) {
        return role == 0 ? luck % 3 : luck / 3 % 3;
    }

    /** 0 nobody, 1 this one has won, 2 the other one. */
    private static int result(Body b) {
        return (hand(b.luck, b.role) - hand(b.luck, 1 - b.role) + 3) % 3;
    }

    private static void play(Body b, float t) {
        float count = b.waits ? hill(fract(t)) * 0.4f : t < 1.5f ? Math.abs(sin(t * 360)) : 0, show = b.waits ? 0 : back(part(t, 1.85f, 2.05f)), end = b.waits ? 0 : smooth(part(t, 2.85f, 3.1f));
        b.right.set(lerp(58 + 34 * count, 84, show), 0, lerp(36, 8, show));
        b.left.set(lerp(58, 0, show), 5 * show, lerp(46, 0, show));
        b.nod = 6 * (1 - show);
        b.bend = 5 * show * (1 - end);
        if (end == 0) return;
        float jump = Math.abs(wave(t, 1.1f)) * end;
        switch (result(b)) {
            case 1 -> {
                b.y = 7 * jump;
                b.right.set(lerp(84, 12, end), 155 * end, 0);
                b.left.set(12 * end, 155 * end, 0);
                b.nod = -12 * end;
            }
            case 2 -> {
                b.right.set(lerp(84, 20, end), 0, 0);
                b.left.set(20 * end, 0, 0);
                b.bend = 24 * end;
                b.nod = 20 * end;
                b.shake = 12 * wave(t, 0.6f) * end;
            }
            default -> {
                b.right.set(lerp(84, 38, end), 50 * end, -22 * end);
                b.left.set(38 * end, 50 * end, -22 * end);
                b.tip = 14 * end;
            }
        }
    }

    /** Above the hand floats what it shows. */
    private static void hands(Brush p, float t, Body b) {
        if (b.waits) {
            for (int i = 0; i < 3; i++) {
                float w = i * 120 + t * 80;
                p.push().move(sin(w) * 6, 38 + wave(t + i, 0.5f), cos(w) * 6).size(0.62f);
                sign(p, i);
                p.pop();
            }
            return;
        }
        float a = back(part(t, 1.9f, 2.1f)) * (1 - part(t, 4.6f, 4.9f));
        if (a <= 0) return;
        int won = result(b);
        float end = smooth(part(t, 2.85f, 3.1f)), size = a * (won == 1 ? 1 + 0.35f * end : won == 2 ? 1 - 0.4f * end : 1);
        p.push().move(-3 * (1 - end), lerp(29, 43 + (won == 1 ? 3 : 0), end), 11 * (1 - end)).turnY(lerp(0, t * 90, end)).size(size);
        sign(p, hand(b.luck, b.role));
        p.pop();
        if (won == 1 && end > 0) p.bright(true).push().move(0, 54 + 0.8f * wave(t, 1), 0).turnY(t * 90).size(0.9f * end).pixels(WINNER, -4.5f, -2.5f, -0.6f, 1, 1.2f, 0xFFD34D, 0xE09A1E).pop().bright(false);
    }

    private static void sign(Brush p, int kind) {
        switch (kind) {
            case 0 -> p.cube(0, 0, 0, 7, 6, 6, 0x8E949C).cube(1.2f, 2, 0.6f, 5, 4.4f, 4.6f, 0xA4AAB2).cube(-2.4f, -0.8f, 1, 4.4f, 4, 4.8f, 0x7B818A);
            case 1 -> {
                p.push().turnZ(-8).cube(0, 0, 0, 7.4f, 9.4f, 0.5f, 0xFBF7EA);
                for (int i = 0; i < 4; i++) p.cube(i == 3 ? -1 : 0, 2.6f - i * 1.8f, 0, i == 3 ? 3.4f : 5.4f, 0.5f, 0.7f, 0x8FA3BF);
                p.pop();
            }
            default -> {
                for (int s = -1; s <= 1; s += 2)
                    p.push().turnZ(s * 17).cube(0, 2.6f, s * 0.25f, 1.5f, 7, 0.5f, 0xDDE3EA).cube(s * 0.4f, -3.6f, s * 0.25f, 2.8f, 2.8f, 0.9f, 0xE8464F).cube(s * 0.4f, -3.6f, s * 0.25f, 1.1f, 1.1f, 1, 0x3A1417).pop();
                p.cube(0, -0.4f, 0, 1.1f, 1.1f, 1.5f, 0xF6C945);
            }
        }
    }

    // ---------- the ball ----------

    /** One throw takes so long; the first one throws first. */
    private static final float THROW = 1.8f;

    /** Height and distance of the ball, seen from the first one. */
    private static float[] flight(float t) {
        int n = (int) (t / THROW);
        float f = t - n * THROW, p = part(f, 0.45f, 1.32f), back = smooth(part(f, 0.05f, 0.35f)) - smooth(part(f, 0.37f, 0.45f));
        float far = lerp(9.5f - 5 * back, 52 - 9.5f, p), y = 23 + 7 * back + 4 * (1 - part(f, 0.35f, 0.5f)) * part(f, 0.05f, 0.35f) + 24 * hill(p);
        return new float[]{y, n % 2 == 0 ? far : 52 - far};
    }

    private static void ball(Body b, float t) {
        if (b.waits) {
            b.arms(82 + 3 * wave(t, 0.9f), 0, 17);
            return;
        }
        int n = (int) (t / THROW);
        float f = t - n * THROW;
        if (n % 2 == b.role) {
            float back = smooth(part(f, 0.05f, 0.35f)), go = in(part(f, 0.35f, 0.47f)), off = smooth(part(f, 0.7f, 1.2f));
            b.arms(lerp(lerp(83, 128, back), 80, go) - 30 * off, 0, 17 * (1 - off));
            b.bend = -10 * back + 24 * go - 14 * off;
            b.nod = 6 * back - 8 * go;
        } else {
            float ready = smooth(part(f, 0.4f, 0.9f)), got = hill(part(f, 1.3f, 1.6f));
            b.arms(50 + 33 * ready - 10 * got, 0, 17 * ready - 7 * (1 - part(f, 1.1f, 1.32f)) * ready);
            b.bend = 5 * got;
            b.y = -0.6f * got;
            b.nod = -10 * hill(part(f, 0.45f, 1.3f));
        }
    }
}
