package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Small pixels that fly apart, and words that rise. Places and speeds are in pixels of the game. */
final class Sparks {
    private static final int MOST = 200;
    private static final Random RANDOM = new Random();

    private static final class Word {
        String text;
        float x, y, age;
        int color;
    }

    private final float[] x = new float[MOST], y = new float[MOST], vx = new float[MOST], vy = new float[MOST], left = new float[MOST], full = new float[MOST], size = new float[MOST];
    private final int[] color = new int[MOST];
    private final List<Word> words = new ArrayList<>();
    private int count;
    /** How fast they fall. */
    float weight = 160;

    void clear() {
        count = 0;
        words.clear();
    }

    /** Pixels fly out of a point to all sides. */
    void burst(float px, float py, int n, float speed, float seconds, int... colors) {
        for (int i = 0; i < n && count < MOST; i++) {
            double a = RANDOM.nextFloat() * Math.PI * 2;
            float v = speed * (0.3f + 0.7f * RANDOM.nextFloat());
            add(px, py, v * (float) Math.cos(a), v * (float) Math.sin(a), seconds * (0.5f + 0.5f * RANDOM.nextFloat()), RANDOM.nextFloat() < 0.35f ? 2 : 1, colors[RANDOM.nextInt(colors.length)]);
        }
    }

    /** Drops that jump up from a line. */
    void splash(float px, float py, float wide, int n, float speed, int... colors) {
        for (int i = 0; i < n; i++) {
            float side = RANDOM.nextFloat() * 2 - 1;
            add(px + side * wide / 2, py, side * speed * 0.5f, -speed * (0.4f + 0.6f * RANDOM.nextFloat()), 0.4f + 0.5f * RANDOM.nextFloat(), 1, colors[RANDOM.nextInt(colors.length)]);
        }
    }

    void add(float px, float py, float sx, float sy, float seconds, float big, int c) {
        if (count == MOST) return;
        x[count] = px;
        y[count] = py;
        vx[count] = sx;
        vy[count] = sy;
        left[count] = full[count] = seconds;
        size[count] = big;
        color[count++] = 0xFF000000 | c;
    }

    void word(String text, float px, float py, int c) {
        Word w = new Word();
        w.text = text;
        w.x = px;
        w.y = py;
        w.color = c;
        if (words.size() > 7) words.remove(0);
        words.add(w);
    }

    void update(float dt) {
        for (int i = 0; i < count; ) {
            left[i] -= dt;
            if (left[i] <= 0) {
                move(--count, i);
                continue;
            }
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            vy[i] += weight * dt;
            i++;
        }
        for (Word w : words) w.age += dt;
        words.removeIf(w -> w.age > 1);
    }

    private void move(int from, int to) {
        x[to] = x[from];
        y[to] = y[from];
        vx[to] = vx[from];
        vy[to] = vy[from];
        left[to] = left[from];
        full[to] = full[from];
        size[to] = size[from];
        color[to] = color[from];
    }

    /** ox and oy are the place of 0, 0 on the screen, px is the size of a pixel. */
    void draw(float ox, float oy, float px) {
        for (int i = 0; i < count; i++) {
            float s = size[i] * px, ax = Gfx.snap(ox + x[i] * px - s / 2), ay = Gfx.snap(oy + y[i] * px - s / 2);
            Gfx.fill(ax, ay, ax + s, ay + s, Gfx.alpha(color[i], Math.min(1, left[i] / full[i] * 2)));
        }
        for (Word w : words) {
            float a = Anim.clamp((1 - w.age) * 3);
            Gfx.centered(true, Gfx.BODY, w.text, ox + w.x * px + 0.7f, oy + w.y * px - 14 * Anim.out(w.age) - 3.3f, Gfx.alpha(0xB0000000, a));
            Gfx.centered(true, Gfx.BODY, w.text, ox + w.x * px, oy + w.y * px - 14 * Anim.out(w.age) - 4, Gfx.alpha(w.color, a));
        }
    }
}
