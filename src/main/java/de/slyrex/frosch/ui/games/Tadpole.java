package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.BuddyView;
import de.slyrex.frosch.ui.Gfx;

import java.util.ArrayList;
import java.util.List;

/** The snake game with a tadpole: the more it eats, the longer it gets, and the more it looks like a frog. The pond goes on on the other side. */
final class Tadpole extends Game {
    private static final int COLS = 24, ROWS = 14, CELL = 8, STONES = 22, BROWN = 0xFFA08B6A, GREEN = 0xFF5FD068;
    /** After so many flies it gets legs, then arms, and then it is a frog. */
    private static final int LEGS = 8, ARMS = 18, FROG = 30;
    /** Right, down, left, up. */
    private static final int[] DX = {1, 0, -1, 0}, DY = {0, 1, 0, -1};

    /** The cells of the body: the head swims from the second one to the first one, and the rest follows. */
    private final List<Integer> body = new ArrayList<>();
    private final boolean[] stones = new boolean[COLS * ROWS];
    /** The next turns, because fast players press two keys within one step. */
    private final List<Integer> asked = new ArrayList<>();
    private int way, eaten, food = -1, flower = -1, laid;
    private float step, flowerLeft, chew;
    private String bumped = "";
    /** Where {@link #place} has found a part of the body, and which way it goes there. */
    private float pu, pv, du, dv;

    @Override
    protected void fit(float maxW, float maxH) {
        px = whole(Math.min(maxW / (COLS * CELL), maxH / (ROWS * CELL)));
        w = COLS * CELL * px;
        h = ROWS * CELL * px;
    }

    @Override
    protected void start() {
        for (int i = 0; i < 4; i++) body.add(ROWS / 2 * COLS + 7 - i);
        food = ROWS / 2 * COLS + 15;
    }

    @Override
    protected void key(Key k) {
        if (k.ordinal() <= Key.DOWN.ordinal()) turn(k == Key.RIGHT ? 0 : k == Key.DOWN ? 1 : k == Key.LEFT ? 2 : 3);
    }

    /** A click turns to the side of the way it is on. */
    @Override
    protected void press(float mx, float my, boolean right) {
        place(0);
        boolean across = (asked.isEmpty() ? way : asked.get(asked.size() - 1)) % 2 == 0;
        turn(across ? mouseV() > (pv + 0.5f) * CELL ? 1 : 3 : mouseU() > (pu + 0.5f) * CELL ? 0 : 2);
    }

    private void turn(int to) {
        int from = asked.isEmpty() ? way : asked.get(asked.size() - 1);
        if (to % 2 != from % 2 && asked.size() < 2) asked.add(to);
    }

    @Override
    protected void update(float dt) {
        chew -= dt;
        if (flower >= 0 && (flowerLeft -= dt) <= 0) flower = -1;
        step += dt * (6 + Math.min(6, eaten * 0.13f));
        while (step >= 1 && !over) {
            step--;
            swim();
        }
    }

    private void swim() {
        if (!asked.isEmpty()) way = asked.remove(0);
        int head = body.get(0), next = Math.floorMod(head % COLS + DX[way], COLS) + Math.floorMod(head / COLS + DY[way], ROWS) * COLS;
        // the end of the tail is gone when the head arrives
        boolean self = body.subList(0, body.size() - 2).contains(next);
        if (stones[next] || self) {
            step = 1;
            over = true;
            bumped = self ? "It bit its own tail" : "That was a stone";
            shake = 3;
            (self ? Beep.STING : Beep.PLACE).play(0.8f);
            Beep.OVER.play();
            burst(mid(head % COLS), mid(head / COLS), 16, 60, 0.6f, 0xFFFFFF, 0xFFE27A, color());
            return;
        }
        body.add(0, next);
        if (next == food) eat(next);
        else if (next == flower) {
            int worth = 20 + 10 * Math.round(flowerLeft);
            score += worth;
            flower = -1;
            Beep.CHIME.play(1.2f);
            burst(mid(next % COLS), mid(next / COLS), 16, 60, 0.6f, 0xFFB3D6, 0xFF7FB8, 0xFFE27A);
            sparks.word("+" + worth, mid(next % COLS), mid(next / COLS) - 4, 0xFFFFB3D6);
            body.remove(body.size() - 1);
        } else body.remove(body.size() - 1);
    }

    private void eat(int at) {
        eaten++;
        score += 10;
        chew = 0.2f;
        Beep.EAT.play(1 + 0.02f * Math.min(20, eaten));
        burst(mid(at % COLS), mid(at / COLS), 7, 40, 0.4f, 0xD6EAF5, 0xFFE27A);
        String news = eaten == LEGS ? "It has legs" : eaten == ARMS ? "It has arms" : eaten == FROG ? "It is a frog now" : null;
        sparks.word(news == null ? "+10" : news, mid(at % COLS), mid(at / COLS) - 4, news == null ? 0xFFFFFFFF : 0xFFFFD84D);
        if (news != null) Beep.GROW.play();
        food = free(false);
        if (eaten % 4 == 0 && laid < STONES) {
            int stone = free(true);
            if (stone >= 0) {
                stones[stone] = true;
                laid++;
                burst(mid(stone % COLS), mid(stone / COLS), 8, 30, 0.5f, 0x8D9693, 0xBFE6F5);
            }
        }
        if (eaten % 6 == 0) {
            flower = free(false);
            flowerLeft = 8;
        }
    }

    /** An empty cell. A stone stays away from the head and from other stones, so there is always a way around it. */
    private int free(boolean stone) {
        for (int tries = 0; tries < 400; tries++) {
            int c = RANDOM.nextInt(COLS), r = RANDOM.nextInt(ROWS), at = r * COLS + c;
            if (stones[at] || at == food || at == flower || body.contains(at)) continue;
            if (!stone) return at;
            int hc = body.get(0) % COLS, hr = body.get(0) / COLS;
            if (Math.abs(hc - c) + Math.abs(hr - r) < 7) continue;
            boolean alone = true;
            for (int i = 0; i < 9 && alone; i++) alone = !stones[Math.floorMod(c + i % 3 - 1, COLS) + Math.floorMod(r + i / 3 - 1, ROWS) * COLS];
            if (alone) return at;
        }
        return -1;
    }

    private static float mid(int cell) {
        return (cell + 0.5f) * CELL;
    }

    /** Finds the place this many cells behind the head. */
    private void place(float behind) {
        float t = 1 - step + behind;
        int i = Math.min((int) t, body.size() - 2), a = body.get(i), b = body.get(i + 1);
        du = near(a % COLS - b % COLS, COLS);
        dv = near(a / COLS - b / COLS, ROWS);
        pu = a % COLS - du * Math.min(1, t - i);
        pv = a / COLS - dv * Math.min(1, t - i);
    }

    /** From one side of the pond to the other it is only one step. */
    private static int near(int way, int n) {
        return way > 1 ? way - n : way < -1 ? way + n : way;
    }

    // ---------- drawing ----------

    private int color() {
        return Gfx.lerpColor(BROWN, GREEN, Math.min(1, eaten / (float) FROG));
    }

    @Override
    protected void draw() {
        Gfx.fill(x, y, x + w, y + h, Gfx.WATER, Gfx.DEEP);
        float cell = CELL * px;
        for (int r = 0; r < ROWS; r++) for (int c = r % 2; c < COLS; c += 2) Gfx.fill(x + c * cell, y + r * cell, x + (c + 1) * cell, y + (r + 1) * cell, 0x0CFFFFFF);
        for (int i = 0; i < 9; i++) {
            float u = Gfx.snap(sx((i * 43 + time * (3 + i % 4)) % (COLS * CELL + 20) - 20)), v = Gfx.snap(sy(i * 31 % (ROWS * CELL)));
            Gfx.fill(u, v, u + (8 + i % 3 * 5) * px, v + px, 0x18FFFFFF);
        }
        for (int i = 0; i < stones.length; i++) if (stones[i]) Art.STONE.draw(x + i % COLS * cell, y + i / COLS * cell, px);
        if (flower >= 0) {
            float fx = sx(mid(flower % COLS)), fy = sy(mid(flower / COLS));
            Gfx.glow(fx, fy, cell, cell, 0x50FFB3D6);
            if (flowerLeft > 2 || flowerLeft % 0.3f < 0.2f) Art.FLOWER.at(fx, fy, px, false);
        }
        if (food >= 0) {
            Gfx.glow(sx(mid(food % COLS)), sy(mid(food / COLS)), cell, cell, 0x38FFFFFF);
            BuddyView.fly(sx(mid(food % COLS)), sy(mid(food / COLS)) + px * (float) Math.sin(time * 5), px);
        }
        tadpole();
    }

    private void tadpole() {
        int n = body.size() - 1, main = color(), dark = Gfx.lerpColor(main, 0xFF000000, 0.2f);
        if (over && time % 0.16f < 0.08f) main = dark = 0xFFFFFFFF;
        for (float s = n - 0.7f; s > 0.4f; s -= 0.34f) {
            place(s);
            float size = Anim.lerp(6.6f, eaten >= FROG ? 4.4f : 2.4f, s / n);
            blob(pu, pv, size, (int) (s + 1 - step) % 2 == 0 ? main : dark);
        }
        if (eaten >= LEGS) limbs(n * 0.62f, dark);
        if (eaten >= ARMS) limbs(0.9f, dark);
        place(0);
        float grow = chew > 0 ? 1.2f : 1, hx = sx((pu + 0.5f) * CELL), hy = sy((pv + 0.5f) * CELL), wide = COLS * CELL * px, high = ROWS * CELL * px;
        for (int i = 0; i < 9; i++) {
            float ax = hx + (i % 3 - 1) * wide, ay = hy + (i / 3 - 1) * high, half = CELL * px * grow / 2;
            if (ax > x - half * 2 && ax < x + wide + half * 2 && ay > y - half * 2 && ay < y + high + half * 2) Art.HEAD.draw(ax - half, ay - half, px * grow, way, false, main & 0xFFFFFF);
        }
    }

    /** A round piece of the body. At the edge it is on both sides. */
    private void blob(float u, float v, float size, int color) {
        for (int i = 0; i < 4; i++) {
            float bu = i % 2 == 0 ? u : u < 0 ? u + COLS : u > COLS - 1 ? u - COLS : -99, bv = i < 2 ? v : v < 0 ? v + ROWS : v > ROWS - 1 ? v - ROWS : -99;
            if (bu < -9 || bv < -9) continue;
            float cx = sx((bu + 0.5f) * CELL), cy = sy((bv + 0.5f) * CELL), r = size * px / 2, cut = size > 4 ? 1.2f * px : 0.7f * px;
            Gfx.fill(cx - r, cy - r + cut, cx + r, cy + r - cut, color);
            Gfx.fill(cx - r + cut, cy - r, cx + r - cut, cy + r, color);
        }
    }

    /** Two legs that row. */
    private void limbs(float behind, int color) {
        place(behind);
        float row = 0.16f * (float) Math.sin(time * 11), u = pu, v = pv;
        for (int side = -1; side <= 1; side += 2) {
            blob(u - dv * side * 0.5f + du * row * side, v + du * side * 0.5f + dv * row * side, 3, color);
            blob(u - dv * side * 0.72f - du * (0.2f - row * side), v + du * side * 0.72f - dv * (0.2f - row * side), 2.4f, color);
        }
    }

    // ---------- result ----------

    @Override
    protected int side(int x, int y, int w) {
        int next = eaten < LEGS ? LEGS : eaten < ARMS ? ARMS : FROG;
        String text = eaten >= FROG ? "A real frog" : (eaten < LEGS ? "Legs" : eaten < ARMS ? "Arms" : "A frog") + " in " + (next - eaten) + (next - eaten == 1 ? " fly" : " flies");
        Gfx.small(Gfx.clipSmall(text, w), x, y + 3, Gfx.MUTED);
        return y + 13;
    }

    @Override
    protected String end() {
        return bumped;
    }

    @Override
    protected List<String> facts() {
        return List.of("Flies", number(eaten), "It became", eaten >= FROG ? "a frog" : eaten >= ARMS ? "nearly a frog" : eaten >= LEGS ? "a tadpole with legs" : "a long tadpole");
    }

    @Override
    protected int flies() {
        return Math.min(4, score / 90);
    }

    static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float p = near((y2 - y1) / 46), a = Math.min(34, (x2 - x1) / p / 2 - 9), b = 11, all = 4 * (a + b), cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, at = t * 34;
        for (int i = 0; i < 4; i++) Art.STONE.draw(cx + (i * 23 - 38) * p, cy - 4 * p + (i % 2 == 0 ? 0 : 2) * p, p * 0.75f);
        for (int i = 26; i >= 0; i--) {
            float s = ((at - 4 - i * 1.6f) % all + all) % all, half = Math.max(1.3f, 3.4f - i * 0.085f) * p, q = p * 0.9f;
            float u = s < 2 * a ? s - a : s < 2 * a + 2 * b ? a : s < 4 * a + 2 * b ? 3 * a + 2 * b - s : -a, v = s < 2 * a ? -b : s < 2 * a + 2 * b ? s - 2 * a - b : s < 4 * a + 2 * b ? b : 4 * a + 3 * b - s;
            int c = i / 3 % 2 == 0 ? Gfx.lerpColor(BROWN, GREEN, lift) : Gfx.lerpColor(Gfx.lerpColor(BROWN, GREEN, lift), 0xFF000000, 0.2f);
            Gfx.fill(cx + u * p - half, cy + v * p - half + q, cx + u * p + half, cy + v * p + half - q, c);
            Gfx.fill(cx + u * p - half + q, cy + v * p - half, cx + u * p + half - q, cy + v * p + half, c);
        }
        float s = at % all;
        int turn = s < 2 * a ? 0 : s < 2 * a + 2 * b ? 1 : s < 4 * a + 2 * b ? 2 : 3;
        float u = turn == 0 ? s - a : turn == 1 ? a : turn == 2 ? 3 * a + 2 * b - s : -a, v = turn == 0 ? -b : turn == 1 ? s - 2 * a - b : turn == 2 ? b : 4 * a + 3 * b - s;
        Art.HEAD.draw(cx + (u - 4) * p, cy + (v - 4) * p, p, turn, false, Gfx.lerpColor(BROWN, GREEN, lift) & 0xFFFFFF);
        float f = (at + 26) % all, fu = f < 2 * a ? f - a : f < 2 * a + 2 * b ? a : f < 4 * a + 2 * b ? 3 * a + 2 * b - f : -a, fv = f < 2 * a ? -b : f < 2 * a + 2 * b ? f - 2 * a - b : f < 4 * a + 2 * b ? b : 4 * a + 3 * b - f;
        BuddyView.fly(cx + fu * p, cy + fv * p, p);
    }
}
