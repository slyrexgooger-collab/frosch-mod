package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;

import java.util.ArrayList;
import java.util.List;

/** Jump from lily pad to lily pad, higher and higher. Heights count from the water upwards. */
final class Hop extends Game {
    private static final int WIDE = 116, SHARE = 6;
    /** A jump goes 58 pixels high, so the pads may never be further apart than that. */
    private static final float WEIGHT = 540, JUMP = 250, SPRING = 430;

    /** A BLOSSOM leaf swims from side to side, an OLD one breaks, on a MUSHROOM one the frog flies high. */
    private enum Kind {LEAF, BLOSSOM, OLD, MUSHROOM}

    private static final class Pad {
        final Kind kind;
        float x, y, wide, speed, dip, sunk;
        boolean gone;

        Pad(Kind kind, float x, float y, float wide) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.wide = wide;
        }
    }

    private static final class Bug {
        final boolean gold, wasp;
        float x, y, home, phase = random(0, 6);
        boolean gone;

        Bug(float x, float y, boolean gold, boolean wasp) {
            this.x = home = x;
            this.y = y;
            this.gold = gold;
            this.wasp = wasp;
        }
    }

    private final List<Pad> pads = new ArrayList<>();
    private final List<Bug> bugs = new ArrayList<>();
    /** The frog: its feet and its speed. */
    private float fx = WIDE / 2f, fy = 8.1f, vx, vy, shape = 1, stunned;
    /** The lower edge of the picture, the highest place so far, and how far up the world is made. */
    private float cam = -6, high, made = 8;
    private int bonus, caught;
    /** The frog follows the keys instead of the mouse. Then rest is where the mouse was. */
    private boolean keys;
    private float rest;

    @Override
    protected void fit(float maxW, float maxH) {
        px = near(maxH / 150);
        if (WIDE * px > maxW) px = whole(maxW / WIDE);
        w = WIDE * px;
        h = (float) Math.floor(maxH / px) * px;
    }

    private float view() {
        return h / px;
    }

    @Override
    protected void start() {
        pads.add(new Pad(Kind.LEAF, fx, 8, 44));
        while (made < view() + 40) next();
    }

    /** Makes the next pad, and what is around it. */
    private void next() {
        float hard = Math.min(1, made / 5000), gap = Anim.lerp(20, 43, (float) Math.sqrt(hard)) * random(0.85f, 1.12f), wide = Anim.lerp(30, 19, hard), r = RANDOM.nextFloat();
        made += gap;
        Pad p = new Pad(r < 0.08f ? Kind.MUSHROOM : r < 0.12f + 0.4f * hard ? Kind.BLOSSOM : Kind.LEAF, random(wide / 2 + 1, WIDE - wide / 2 - 1), made, wide);
        if (p.kind == Kind.BLOSSOM) p.speed = random(14, 22 + 34 * hard) * (RANDOM.nextBoolean() ? 1 : -1);
        pads.add(p);
        if (RANDOM.nextFloat() < 0.16f + 0.24f * hard) pads.add(new Pad(Kind.OLD, random(12, WIDE - 12), made - gap / 2, 21));
        if (RANDOM.nextFloat() < 0.32f) bugs.add(new Bug(random(10, WIDE - 10), made + random(12, 26), RANDOM.nextFloat() < 0.16f, false));
        if (hard > 0.1f && RANDOM.nextFloat() < 0.05f + 0.1f * hard) bugs.add(new Bug(random(20, WIDE - 20), made + 30, false, true));
    }

    @Override
    protected void update(float dt) {
        steer(dt);
        float from = fy;
        fy += vy * dt - WEIGHT * dt * dt / 2;
        vy -= WEIGHT * dt;
        shape = approach(shape, vy > 150 ? 1.12f : 1, 13, dt);
        if (vy > JUMP + 20) sparks.add(fx + random(-4, 4), v(fy), 0, 30, 0.4f, 1, 0xFFFFFF);
        for (Pad p : pads) {
            p.x += p.speed * dt;
            if (p.x < p.wide / 2 && p.speed < 0 || p.x > WIDE - p.wide / 2 && p.speed > 0) p.speed = -p.speed;
            p.dip = approach(p.dip, 0, 9, dt);
            if (p.gone) p.sunk += (40 + 6 * p.sunk) * dt;
        }
        if (vy < 0) for (Pad p : pads) if (lands(p, from)) break;
        for (Bug b : bugs) meet(b, dt);
        high = Math.max(high, fy);
        cam = Math.max(cam, approach(cam, fy - view() * 0.44f, 9, dt));
        while (made < cam + view() + 40) next();
        pads.removeIf(p -> p.y < cam - 12 || p.sunk > 60);
        bugs.removeIf(b -> b.gone || b.y < cam - 12);
        score = (int) (high / SHARE) + bonus;
        if (fy > cam - 14) return;
        over = true;
        Beep.SPLASH.play();
        sparks.splash(Math.max(8, Math.min(WIDE - 8, fx)), view(), 14, 30, 120, 0xBFE6F5, 0x7FC4E0, 0xFFFFFF);
    }

    private void steer(float dt) {
        float mouse = mouseU();
        int way = (Key.RIGHT.held() ? 1 : 0) - (Key.LEFT.held() ? 1 : 0);
        if (way != 0) {
            keys = true;
            rest = mouse;
        } else if (Math.abs(mouse - rest) > 3) keys = false;
        float goal = keys ? way * 165 : Math.max(-210, Math.min(210, (Math.max(6, Math.min(WIDE - 6, mouse)) - fx) * 10));
        stunned -= dt;
        vx = approach(vx, stunned > 0 ? 0 : goal, keys ? 12 : 22, dt);
        fx += vx * dt;
        if (keys) fx = fx < -5 ? fx + WIDE + 10 : fx > WIDE + 5 ? fx - WIDE - 10 : fx;
        else fx = Math.max(5, Math.min(WIDE - 5, fx));
    }

    private boolean lands(Pad p, float from) {
        if (p.gone) return false;
        float off = Math.abs(fx - p.x), cap = p.y + 6;
        boolean spring = p.kind == Kind.MUSHROOM && off < 10 && from >= cap && fy <= cap;
        if (!spring && (off > p.wide / 2 + 3 || from < p.y || fy > p.y)) return false;
        fy = spring ? cap : p.y;
        vy = spring ? SPRING : JUMP;
        shape = 0.6f;
        p.dip = 1;
        if (spring) {
            Beep.SPRING.play();
            burst(fx, v(fy), 12, 70, 0.5f, 0xE5484D, 0xFFFFFF);
        } else if (p.kind == Kind.OLD) {
            p.gone = true;
            Beep.CRACK.play();
            burst(p.x, v(p.y), 10, 50, 0.5f, 0x9A7446, 0x6B4F2E);
        } else Beep.STEP.play(random(0.92f, 1.1f));
        return true;
    }

    private void meet(Bug b, float dt) {
        b.phase += dt;
        b.x = home(b);
        if (Math.abs(b.x - fx) > (b.wasp ? 9 : 11) || Math.abs(b.y - fy - 6) > (b.wasp ? 7 : 10) || stunned > 0) return;
        b.gone = true;
        if (!b.wasp || vy > JUMP + 10) {
            // on the way up from a mushroom the frog is stronger than a wasp
            int worth = b.wasp ? 20 : b.gold ? 50 : 10;
            bonus += worth;
            caught++;
            (b.gold ? Beep.GOOD : Beep.EAT).play();
            burst(b.x, v(b.y), 8, 50, 0.4f, 0xFFE27A, 0xFFFFFF);
            sparks.word("+" + worth, b.x, v(b.y) - 4, b.gold ? 0xFFFFD84D : 0xFFFFFFFF);
            return;
        }
        Beep.STING.play();
        vy = Math.min(vy, -30);
        stunned = 0.4f;
        shake = 2.5f;
        burst(fx, v(fy + 6), 10, 60, 0.5f, 0xFF6464, 0xFFCE3A);
        sparks.word("Ouch", fx, v(fy) - 14, 0xFFFF8A8A);
    }

    private static float home(Bug b) {
        return b.home + (b.wasp ? 16 : 5) * (float) Math.sin(b.phase * (b.wasp ? 1.8f : 2.4f));
    }

    /** Where a height is in the picture. */
    private float v(float height) {
        return view() - (height - cam);
    }

    // ---------- drawing ----------

    @Override
    protected void draw() {
        float view = view(), night = Math.min(1, Math.max(0, cam) / 4200);
        Gfx.fill(x, y, x + w, y + h, Gfx.lerpColor(Gfx.DEEP, 0xFF0B1030, 0.2f + 0.7f * night), Gfx.lerpColor(Gfx.WATER, 0xFF1B1846, night));
        for (int i = 0; i < 34; i++) {
            float u = i * 37.7f % WIDE, sv = (i * 61.3f + cam * 0.14f) % (view + 2), a = (0.15f + 0.75f * night) * (0.6f + 0.4f * (float) Math.sin(time * 2 + i));
            float s = i % 7 == 0 ? 2 : 1;
            Gfx.fill(Gfx.snap(sx(u)), Gfx.snap(sy(sv)), Gfx.snap(sx(u)) + s * px, Gfx.snap(sy(sv)) + s * px, Gfx.alpha(0xFFFFFFFF, a));
        }
        float old = Gfx.fade(0.1f * (1 - 0.6f * night));
        for (int i = 0; i < 4; i++) Art.CLOUD.at(sx((i * 47 + time * (2 + i)) % (WIDE + 40) - 20), sy((i * 53 + cam * 0.35f) % (view + 40) - 10), px * (i % 2 + 1), i % 2 == 0);
        Gfx.unfade(old);
        shore(view);
        for (int i = Math.max(1, (int) (cam / (100 * SHARE))); i * 100 * SHARE < cam + view; i++) mark(i * 100);
        for (Pad p : pads) pad(p);
        for (Bug b : bugs) {
            float bv = v(b.y) + (float) Math.sin(b.phase * 3) * 2;
            if (b.wasp) Art.WASP[(int) (time * 16) % 2].at(sx(b.x), sy(bv), px, Math.cos(b.phase * 1.8f) > 0);
            else if (b.gold) Art.GOLD_FLY[(int) (time * 14) % 2].at(sx(b.x), sy(bv), px * 1.5f, false);
            else BuddyView.fly(sx(b.x), sy(bv), px);
        }
        int pose = stunned > 0 || vy < -70 ? -1 : vy > 60 ? 1 : 0;
        Art.frog(sx(fx), sy(v(fy)), px, pose, vx / 60, -vy / 90, shape, time % 3.7f < 0.12f && pose == 0);
    }

    /** The water and the reeds where it all begins. */
    private void shore(float view) {
        float water = v(5);
        if (water > view + 70) return;
        for (int i = 0; i < 9; i++) {
            float u = (i < 5 ? 3 + i * 5 : WIDE - 38 + i * 4) + (float) Math.sin(time + i), top = water - 26 - i * 29 % 40;
            Gfx.fill(Gfx.snap(sx(u)), sy(top), Gfx.snap(sx(u)) + px, sy(water), Gfx.lerpColor(Gfx.DEEP, 0xFF3C7A46, 0.45f));
            if (i % 2 == 0) Gfx.fill(Gfx.snap(sx(u)) - px, sy(top), Gfx.snap(sx(u)) + 2 * px, sy(top + 8), 0xFF6B4630);
        }
        if (water > view) return;
        Gfx.fill(x, sy(water), x + w, y + h, Gfx.lerpColor(Gfx.WATER, 0xFF7FC4E0, 0.35f), Gfx.lerpColor(Gfx.WATER, 0xFF7FC4E0, 0.1f));
        for (int i = 0; i < 6; i++) {
            float u = (i * 23 + time * (4 + i % 3)) % (WIDE + 12) - 12;
            Gfx.fill(Gfx.snap(sx(u)), sy(water + 2 + i % 3 * 3), Gfx.snap(sx(u)) + (6 + i % 3 * 3) * px, sy(water + 3 + i % 3 * 3), 0x40FFFFFF);
        }
    }

    /** A line for every 100 points of height. */
    private void mark(int points) {
        float at = Gfx.snap(sy(v(points * SHARE)));
        for (int u = 0; u < WIDE; u += 8) Gfx.fill(sx(u), at, sx(u + 4), at + px, 0x26FFFFFF);
        Gfx.small(Integer.toString(points), x + 4, at + px + 2, 0x80FFFFFF);
    }

    private void pad(Pad p) {
        float top = v(p.y) + 2 * p.dip + p.sunk;
        if (top > view() + 8 || top < -10) return;
        float old = Gfx.fade(1 - p.sunk / 60);
        Art.pad(sx(p.x), sy(top), p.wide, px, p.kind == Kind.OLD);
        if (p.kind == Kind.MUSHROOM) Art.MUSHROOM.draw(sx(p.x - 7), sy(top - 6 + 2 * p.dip), px);
        else if (p.kind == Kind.BLOSSOM) Art.FLOWER.draw(sx(p.x + p.wide / 2 - 9), sy(top - 3), px);
        Gfx.unfade(old);
    }

    // ---------- result ----------

    @Override
    protected String end() {
        return "Splash";
    }

    @Override
    protected List<String> facts() {
        return List.of("Height", number((int) high / SHARE), "Caught on the way", number(caught));
    }

    @Override
    protected int flies() {
        return Math.min(4, score / 120);
    }

    private static final int[] FROM = {0, 1, 2, 1}, TO = {1, 2, 1, 0}, UP = {0, 9, 3};

    static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float p = near((y2 - y1) / 46), cx = (x1 + x2) / 2, step = Math.min(34 * p, (x2 - x1) * 0.3f), low = y2 - 10 * p, beat = t * 1.15f, u = beat % 1;
        int k = (int) beat % 4;
        for (int i = 0; i < 9; i++) Gfx.fill(x1 + (i * 41 + 9) % (x2 - x1), y1 + (i * 23 + 5) % ((y2 - y1) * 0.6f), x1 + (i * 41 + 9) % (x2 - x1) + p, y1 + (i * 23 + 5) % ((y2 - y1) * 0.6f) + p, 0x50FFFFFF);
        for (int i = 0; i < 3; i++) Art.pad(cx + (i - 1) * step, low - UP[i] * p + (i == FROM[k] ? 2 * p * Math.max(0, 1 - u * 4) : 0), 24, p, false);
        Art.FLOWER.draw(cx + step + 3 * p, low - (UP[2] + 3) * p, p);
        BuddyView.fly(cx + step * 0.5f * (float) Math.sin(t * 0.9f), y1 + 9 * p + 2 * p * (float) Math.sin(t * 2.3f), p * (1 + 0.4f * lift));
        float fx = cx + (Anim.lerp(FROM[k], TO[k], u) - 1) * step, fy = low - Anim.lerp(UP[FROM[k]], UP[TO[k]], u) * p - (13 + 5 * lift) * p * 4 * u * (1 - u);
        int pose = u < 0.08f ? 0 : u < 0.5f ? 1 : u < 0.92f ? -1 : 0;
        Art.frog(fx, fy, p, pose, TO[k] - FROM[k], 0, 1 - 0.3f * Math.max(0, 1 - u * 6) * (t > 0 ? 1 : 0), false);
    }
}
