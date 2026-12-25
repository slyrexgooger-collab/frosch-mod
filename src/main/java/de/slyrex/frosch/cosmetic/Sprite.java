package de.slyrex.frosch.cosmetic;

import java.util.Arrays;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * A pixel picture for the auras, joined to as few rectangles as possible. It is written as text, where 'a' is the first
 * color, 'b' the second one and a dot is empty, or drawn by code out of circles, lines and stamps. Unlike the pictures of
 * {@link Brush#pixels} it is seen from both sides, is lit like a plant and can lie on the ground. It costs one side for
 * each rectangle, so keep it in a static final field and draw it as often as you like.
 */
final class Sprite {
    /** The color of a rectangle, from the number of its letter and where its middle is, in pixels from the middle of the picture. */
    interface Tint {
        int at(int letter, float x, float y);
    }

    /** The color for a part that is left out. */
    static final int NONE = 0x01000000;

    /** The letters, the first row at the bottom. */
    private final char[][] grid;
    private final int w, h;
    private Pic skin = SMOOTH;
    /** x, y, width, height and letter of every rectangle, and the piece of the surface pattern that is on it. */
    private int[] parts;
    private Pic[] cuts;

    /** A picture written as text, from the top row to the bottom row. */
    Sprite(String... rows) {
        h = rows.length;
        int most = 0;
        for (String r : rows) most = Math.max(most, r.length());
        w = most;
        grid = new char[h][w];
        for (int y = 0; y < h; y++) for (int x = 0; x < rows[y].length(); x++) put(x, h - 1 - y, rows[y].charAt(x));
    }

    /** An empty square sheet to draw on. */
    Sprite(int size) {
        w = h = size;
        grid = new char[h][w];
    }

    // ---------- drawing by code; the middle of the sheet is 0, 0 ----------

    private void put(int x, int y, char c) {
        if (x >= 0 && y >= 0 && x < w && y < h && c != '.' && c != ' ') grid[y][x] = c;
    }

    /** The surface pattern, one pixel of it for one pixel of the picture. */
    Sprite skin(Pic pattern) {
        skin = pattern;
        return this;
    }

    /** A thin circle, one pixel wide, with as few steps as possible. */
    Sprite circle(float r, char c) {
        return circle(0, 0, r, c);
    }

    private Sprite circle(float x, float y, float r, char c) {
        // the middle can be in the middle of a pixel or between two
        float first = fract(x + w / 2f) > 0.25f ? 0 : 0.5f;
        for (float i = first; ; i++) {
            float k = (float) Math.floor(Math.sqrt(Math.max(0, r * r - i * i)) - first) + first;
            if (k < i) return this;
            for (int s = 0; s < 8; s++) {
                float u = (s & 1) == 0 ? i : -i, v = (s & 2) == 0 ? k : -k;
                put((int) Math.floor(x + ((s & 4) == 0 ? u : v) + w / 2f), (int) Math.floor(y + ((s & 4) == 0 ? v : u) + h / 2f), c);
            }
        }
    }

    /** Asks for every pixel what is there: d is its distance from the middle and a its direction from 0 to 360; 0 is nothing. */
    interface Rule {
        char at(float d, float a);
    }

    Sprite fill(Rule rule) {
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float dx = x + 0.5f - w / 2f, dy = y + 0.5f - h / 2f;
            char c = rule.at((float) Math.sqrt(dx * dx + dy * dy), (float) Math.toDegrees(Math.atan2(dx, dy)) + 180);
            if (c != 0) grid[y][x] = c;
        }
        return this;
    }

    /** Everything between two distances from the middle. */
    Sprite ring(float from, float to, char c) {
        return fill((d, a) -> d >= from && d < to ? c : 0);
    }

    /** The same with a crumbly edge: the outer distance goes up and down this far. */
    Sprite blob(float from, float to, float crumbly, int seed, char c) {
        return fill((d, a) -> d >= from && d < to + crumbly * (2 * lerp(noise(a / 24, seed), noise((a - 360) / 24, seed), a / 360) - 1) ? c : 0);
    }

    Sprite line(float x0, float y0, float x1, float y1, char c) {
        int n = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
        for (int i = 0; i <= n; i++) put((int) Math.floor(lerp(x0, x1, i / (float) n) + w / 2f), (int) Math.floor(lerp(y0, y1, i / (float) n) + h / 2f), c);
        return this;
    }

    /** Lines between the corners of a polygon: from each corner to the one that is skip corners further. */
    Sprite star(int corners, int skip, float r, float turn, char c) {
        for (int i = 0; i < corners; i++) {
            float a = turn + 360f * i / corners, e = turn + 360f * (i + skip) / corners;
            line(sin(a) * r, cos(a) * r, sin(e) * r, cos(e) * r, c);
        }
        return this;
    }

    /** Puts a small picture on it, with its middle at x and y. */
    Sprite stamp(Sprite s, float x, float y) {
        int left = Math.round(x + (w - s.w) / 2f), low = Math.round(y + (h - s.h) / 2f);
        for (int j = 0; j < s.h; j++) for (int i = 0; i < s.w; i++) if (s.grid[j][i] != 0) put(left + i, low + j, s.grid[j][i]);
        return this;
    }

    /** A small circle with a picture in it; what was there before is gone. */
    Sprite medal(Sprite icon, float x, float y, float r, char c) {
        // so that the middle of the picture is the middle of the circle
        x = (float) Math.floor(x) + (icon.w % 2) / 2f;
        y = (float) Math.floor(y) + (icon.w % 2) / 2f;
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) if (Math.hypot(i + 0.5f - w / 2f - x, j + 0.5f - h / 2f - y) < r) grid[j][i] = 0;
        return circle(x, y, r, c).stamp(icon, x, y);
    }

    /** Single pixels here and there, only where there is something already. */
    Sprite dots(int n, int seed, char... letters) {
        for (int i = 0, tries = 0; i < n && tries < n * 20; tries++) {
            int x = (int) (rnd(seed + tries * 2) * w), y = (int) (rnd(seed + tries * 2 + 1) * h);
            if (grid[y][x] == 0) continue;
            grid[y][x] = letters[i++ % letters.length];
        }
        return this;
    }

    // ---------- to rectangles ----------

    private void join() {
        int[] out = new int[16 * 5];
        int n = 0;
        boolean[][] done = new boolean[h][w];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            char c = grid[y][x];
            if (c == 0 || done[y][x]) continue;
            int wide = 1, high = 1;
            while (x + wide < w && grid[y][x + wide] == c && !done[y][x + wide]) wide++;
            while (y + high < h && same(done, x, y + high, wide, c)) high++;
            for (int j = y; j < y + high; j++) Arrays.fill(done[j], x, x + wide, true);
            if (n + 5 > out.length) out = Arrays.copyOf(out, out.length * 2);
            out[n++] = x;
            out[n++] = y;
            out[n++] = wide;
            out[n++] = high;
            out[n++] = c - 'a';
        }
        cuts = new Pic[n / 5];
        for (int i = 0; i < cuts.length; i++) {
            int cw = Math.min(out[i * 5 + 2], skin.w()), ch = Math.min(out[i * 5 + 3], skin.h());
            cuts[i] = new Pic(skin.u() + out[i * 5] % (skin.w() - cw + 1), skin.v() + out[i * 5 + 1] % (skin.h() - ch + 1), cw, ch);
        }
        parts = Arrays.copyOf(out, n);
    }

    private boolean same(boolean[][] done, int x, int y, int wide, char c) {
        for (int i = x; i < x + wide; i++) if (grid[y][i] != c || done[y][i]) return false;
        return true;
    }

    // ---------- painting ----------

    /** Lies on the ground at y with its middle at 0, 0; the lower edge of the picture looks to the front. s is the size of a pixel. */
    void lay(Brush b, float y, float s, int... colors) {
        lay(b, y, s, (letter, px, py) -> colors[letter]);
    }

    void lay(Brush b, float y, float s, Tint tint) {
        b.push().move(0, y, 0).turnX(-90);
        draw(b, s, -h * s / 2, tint);
        b.pop();
    }

    /** Stands upright on 0, 0 and looks to +z. */
    void stand(Brush b, float s, int... colors) {
        draw(b, s, 0, (letter, px, py) -> colors[letter]);
    }

    /** Two pictures through each other, like the game does it with flowers. */
    void cross(Brush b, float s, int... colors) {
        b.push().turnY(45);
        stand(b, s, colors);
        b.turnY(90);
        stand(b, s, colors);
        b.pop();
    }

    /** Upright, with its middle at 0, 0. */
    void hang(Brush b, float s, int... colors) {
        draw(b, s, -h * s / 2, (letter, px, py) -> colors[letter]);
    }

    private void draw(Brush b, float s, float low, Tint tint) {
        if (parts == null) join();
        for (int i = 0, k = 0; k < cuts.length; i += 5, k++) {
            float x = parts[i] - w / 2f, y = parts[i + 1], wide = parts[i + 2], high = parts[i + 3];
            b.pic(cuts[k], x * s, low + y * s, wide * s, high * s, 0, tint.at(parts[i + 4], x + wide / 2, y + (high - h) / 2));
        }
    }
}
