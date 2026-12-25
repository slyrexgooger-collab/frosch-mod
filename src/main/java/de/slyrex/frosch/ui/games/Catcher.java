package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scene;

import java.util.ArrayList;
import java.util.List;

/** The frog sits on its pad, and its tongue goes where the mouse points. Every fly gives a little more time. */
final class Catcher extends Game {
    private static final int FLY = 0, GOLD = 1, WASP = 2, HEARTS = 3;
    /** Speed of the tongue in pixels a second, and how many seconds the frog can be full for. */
    private static final float OUT = 520, BACK = 640, FULL = 25;
    private static final int PINK = 0xFFF27A94;

    private static final class Bug {
        final int kind;
        float u, v, way, turn, wish, next, speed, age;
        /** It only flies through the picture. */
        boolean passes, stuck;

        Bug(int kind, float u, float v, float way, float speed) {
            this.kind = kind;
            this.u = u;
            this.v = v;
            this.way = way;
            this.speed = speed;
        }
    }

    private final List<Bug> bugs = new ArrayList<>();
    private float full = 18, tipU, tipV, aimU, aimV, shape = 1, nextGold = 6, nextSwarm = 16, hurt;
    /** 0 = the tongue is in the mouth, 1 = it goes out, 2 = it comes back. */
    private int tongue, hearts = HEARTS, caught, most;
    /** Clicked while the tongue was still out: seconds the next shot waits for it. */
    private float again;

    @Override
    protected void fit(float maxW, float maxH) {
        px = near(maxH / 88);
        w = (float) Math.floor(Math.min(maxW, maxH * 1.8f) / px) * px;
        h = (float) Math.floor(maxH / px) * px;
    }

    private float wide() {
        return w / px;
    }

    private float tall() {
        return h / px;
    }

    private float mouthU() {
        return wide() / 2;
    }

    private float mouthV() {
        return tall() - 13;
    }

    @Override
    protected void start() {
        for (int i = 0; i < 5; i++) bugs.add(new Bug(FLY, random(12, wide() - 12), random(12, tall() * 0.55f), random(0, 6), 22));
    }

    @Override
    protected void press(float mx, float my, boolean right) {
        if (tongue != 0) {
            again = 0.25f;
            return;
        }
        tongue = 1;
        tipU = mouthU();
        tipV = mouthV();
        aimU = mouseU();
        aimV = Math.min(mouseV(), mouthV() - 6);
        Beep.TONGUE.play();
    }

    @Override
    protected void key(Key k) {
        if (k == Key.JUMP) press(0, 0, false);
    }

    @Override
    protected void update(float dt) {
        full -= dt * (1 + time / 130);
        hurt -= dt;
        again -= dt;
        shape = approach(shape, 1, 10, dt);
        come(dt);
        for (Bug b : bugs) fly(b, dt);
        bugs.removeIf(b -> b.passes && !b.stuck && (b.u < -14 || b.u > wide() + 14 || b.v < -14));
        if (tongue == 1) out(dt);
        else if (tongue == 2) back(dt);
        else if (again > 0) {
            again = 0;
            press(0, 0, false);
        }
        if (full > 0 && hearts > 0) return;
        full = Math.max(0, full);
        over = true;
        Beep.OVER.play();
    }

    /** New flies come from the sides, later also wasps. From time to time there is a golden one or a whole swarm. */
    private void come(float dt) {
        int flies = 0, wasps = 0;
        for (Bug b : bugs) {
            if (b.kind == FLY && !b.passes) flies++;
            else if (b.kind == WASP) wasps++;
        }
        if (flies < 5 + Math.min(3, (int) (time / 30))) enter(FLY, random(20, 26 + Math.min(22, time * 0.3f)));
        if (time > 10 && wasps < Math.min(6, 1 + (int) ((time - 10) / 17))) enter(WASP, random(16, 22 + Math.min(16, time * 0.2f)));
        if ((nextGold -= dt) < 0) {
            nextGold = random(7, 12);
            enter(GOLD, 48);
        }
        if ((nextSwarm -= dt) > 0) return;
        nextSwarm = random(18, 26);
        boolean left = RANDOM.nextBoolean();
        float v = random(14, tall() * 0.42f);
        for (int i = 0; i < 7; i++) {
            Bug b = new Bug(FLY, left ? -6 - i * 7 : wide() + 6 + i * 7, v + 3 * (i % 2), left ? 0 : (float) Math.PI, 34);
            b.passes = true;
            bugs.add(b);
        }
        sparks.word("A swarm", wide() / 2, 20, 0xFFFFFFFF);
    }

    private void enter(int kind, float speed) {
        boolean left = RANDOM.nextBoolean();
        Bug b = new Bug(kind, left ? -8 : wide() + 8, random(12, tall() * 0.6f), left ? random(-0.5f, 0.5f) : (float) Math.PI + random(-0.5f, 0.5f), speed);
        b.passes = kind == GOLD;
        bugs.add(b);
    }

    private void fly(Bug b, float dt) {
        if (b.stuck) {
            b.u = tipU;
            b.v = tipV;
            return;
        }
        b.age += dt;
        if (!b.passes) {
            if ((b.next -= dt) < 0) {
                b.next = random(0.3f, 1.1f);
                b.wish = random(-3.4f, 3.4f);
            }
            b.turn = approach(b.turn, b.wish, 4, dt);
            b.way += b.turn * dt;
        }
        float du = (float) Math.cos(b.way), dv = (float) Math.sin(b.way);
        if (!b.passes && (b.u < 7 && du < 0 || b.u > wide() - 7 && du > 0)) b.way = (float) Math.PI - b.way;
        if (!b.passes && (b.v < 9 && dv < 0 || b.v > tall() - 27 && dv > 0)) b.way = -b.way;
        b.u += du * b.speed * dt;
        b.v += dv * b.speed * dt + (b.passes ? 9 * (float) Math.cos(b.age * 5) * dt : 0);
    }

    private void out(float dt) {
        float du = aimU - tipU, dv = aimV - tipV, way = (float) Math.hypot(du, dv), step = OUT * dt;
        boolean there = way <= step;
        tipU = there ? aimU : tipU + du / way * step;
        tipV = there ? aimV : tipV + dv / way * step;
        for (Bug b : bugs) {
            if (b.stuck || Math.hypot(b.u - tipU, b.v - tipV) > 6.5f) continue;
            if (b.kind == WASP) {
                sting();
                return;
            }
            b.stuck = true;
            Beep.GOOD.play(0.8f + 0.15f * stuck());
        }
        if (there) tongue = 2;
    }

    private int stuck() {
        int n = 0;
        for (Bug b : bugs) if (b.stuck) n++;
        return n;
    }

    private void sting() {
        tongue = 2;
        hearts--;
        hurt = 0.5f;
        shake = 2;
        Beep.STING.play();
        burst(tipU, tipV, 12, 60, 0.5f, 0xFF6464, 0xFFCE3A);
        sparks.word("Ouch", tipU, tipV - 3, 0xFFFF8A8A);
    }

    private void back(float dt) {
        float du = mouthU() - tipU, dv = mouthV() - tipV, way = (float) Math.hypot(du, dv), step = BACK * dt;
        if (way > step) {
            tipU += du / way * step;
            tipV += dv / way * step;
            return;
        }
        tongue = 0;
        int n = stuck(), sum = 0;
        if (n == 0) return;
        for (Bug b : bugs) {
            if (!b.stuck) continue;
            sum += b.kind == GOLD ? 50 : 10;
            full += (b.kind == GOLD ? 4 : 2) * Math.max(0.45f, 1 - time / 150);
        }
        bugs.removeIf(b -> b.stuck);
        full = Math.min(FULL, full);
        caught += n;
        most = Math.max(most, n);
        score += sum * n;
        shape = 0.7f;
        Beep.EAT.play();
        burst(mouthU(), mouthV(), 5 + 3 * n, 40, 0.4f, 0xFFE27A, 0xFFFFFF);
        sparks.word(n > 1 ? "+" + sum + " x" + n : "+" + sum, mouthU(), mouthV() - 9, n > 1 ? 0xFFFFD84D : 0xFFFFFFFF);
    }

    // ---------- drawing ----------

    @Override
    protected void draw() {
        Scene.draw(x, y, x + w, y + h, 0, 1, BuddyCare.day());
        float cx = sx(mouthU()), feet = sy(tall() - 7);
        Art.pad(cx, feet - px, 40, px, false);
        for (Bug b : bugs) if (!b.stuck) bug(b);
        float du = mouseU() - mouthU(), dv = mouseV() - mouthV();
        Art.frog(cx, feet, px, 0, du / 14, dv / 14, shape, time % 4.1f < 0.12f && tongue == 0);
        if (tongue != 0) {
            Gfx.fill(cx - 4 * px, sy(mouthV() - 1), cx + 4 * px, sy(mouthV() + 2), 0xFF5A1626);
            Gfx.line(cx, sy(mouthV() + 0.5f), sx(tipU), sy(tipV), 2 * px, PINK);
            float tx = Gfx.snap(sx(tipU)), ty = Gfx.snap(sy(tipV));
            Gfx.fill(tx - 2 * px, ty - px, tx + 2 * px, ty + px, PINK);
            Gfx.fill(tx - px, ty - 2 * px, tx + px, ty + 2 * px, PINK);
            for (Bug b : bugs) if (b.stuck) bug(b);
        } else if (!over && dv < -8) aim(cx, du, dv);
        if (hurt > 0) Gfx.fill(x, y, x + w, y + h, Gfx.alpha(0xFFFF5050, 0.3f * hurt));
        gauge();
    }

    /** Dots from the mouth to the mouse. */
    private void aim(float cx, float du, float dv) {
        float way = (float) Math.hypot(du, dv);
        for (float d = 14; d < way - 5; d += 7) {
            float ax = Gfx.snap(cx + du / way * d * px), ay = Gfx.snap(sy(mouthV() + dv / way * d));
            Gfx.fill(ax, ay, ax + px, ay + px, 0x60FFFFFF);
        }
    }

    private void bug(Bug b) {
        float bx = sx(b.u), by = sy(b.v);
        if (b.kind == WASP) Art.WASP[(int) (time * 16 + b.speed) % 2].at(bx, by, px, Math.cos(b.way) > 0);
        else if (b.kind == GOLD) {
            Gfx.glow(bx, by, 9 * px, 9 * px, 0x50FFD84D);
            Art.GOLD_FLY[(int) (time * 14) % 2].at(bx, by, px, false);
        } else BuddyView.fly(bx, by, px);
    }

    /** How full the frog is, and how many stings it can still take. */
    private void gauge() {
        float bar = Math.min(150, w * 0.4f), bx = x + 9, by = y + 9, a = full / FULL;
        boolean low = full < 5;
        Gfx.fill(bx - 2, by - 2, bx + bar + 2, by + 7, 0x90000000);
        Gfx.fill(bx, by, bx + Math.max(0, Gfx.snap(bar * a)), by + 5, low && time % 0.4f < 0.2f ? 0xFFFFFFFF : low ? Gfx.RED : Gfx.GOLD);
        for (int i = 0; i < HEARTS; i++) (i < hearts ? Icon.HEART_ON : Icon.HEART).draw(x + w - 14 - i * 13, by + 3, 11, i < hearts ? 0xFFFF6B6B : 0x80FFFFFF);
    }

    // ---------- result ----------

    @Override
    protected String end() {
        return hearts == 0 ? "The wasps have won" : "Too hungry to go on";
    }

    @Override
    protected List<String> facts() {
        return List.of("Flies", number(caught), "Most with one shot", number(most));
    }

    @Override
    protected int flies() {
        return Math.min(4, score / 200);
    }

    static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float p = near((y2 - y1) / 46), cx = (x1 + x2) / 2, feet = y2 - 6 * p, mouth = feet - 5 * p, beat = t * 0.75f % 1, wide = (x2 - x1) / 2 - 12 * p;
        // the tongue gets one of the three flies after the other
        int turn = (int) (t * 0.75f) % 3;
        float out = beat < 0.12f ? beat / 0.12f : beat < 0.3f ? 1 - (beat - 0.12f) / 0.18f : 0;
        if (t == 0) out = 0;
        Art.pad(cx, feet - p, 34, p, false);
        for (int i = 0; i < 3; i++) {
            float fx = cx + wide * (i - 1) * 0.75f, fy = y1 + (9 + i % 2 * 5) * p + 1.5f * p * (float) Math.sin(t * 3 + i * 2);
            boolean mine = i == turn && t > 0;
            if (mine && beat > 0.3f && beat < 0.7f) continue;
            float back = mine && beat > 0.12f && beat <= 0.3f ? out : 1, bx = cx + (fx - cx) * back, by = mouth + (fy - mouth) * back;
            if (mine && beat <= 0.3f) Gfx.line(cx, mouth, cx + (fx - cx) * out, mouth + (fy - mouth) * out, 2 * p, PINK);
            // the next one comes in from above
            if (mine && beat >= 0.7f) by -= (1 - beat) / 0.3f * 20 * p;
            if (i == 1) Art.GOLD_FLY[(int) (t * 14) % 2].at(bx, by, p, false);
            else BuddyView.fly(bx, by, p);
        }
        Art.frog(cx, feet, p, 0, turn - 1, -1, 1 - 0.2f * (beat > 0.3f && beat < 0.45f && t > 0 ? 1 - (beat - 0.3f) / 0.15f : 0), false);
    }
}
