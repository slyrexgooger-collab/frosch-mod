package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Curves.shade;

import de.slyrex.frosch.cosmetic.Brush.Pic;

import java.util.Arrays;

/**
 * A picture cut out of pixels, like the flowers and items of Minecraft: it is seen from both sides and always lit from above.
 * It is written as text with a line for every row, 'a' is the first color, 'b' the second one and so on, a dot is empty, and
 * capital letters shine in the dark. It costs one side for each rectangle of one color, so big areas of one color are cheap.
 * Keep them in static final fields.
 */
final class Cutout {
    /** A small piece of a plain surface, for single rectangles. */
    static final Pic DOT = new Pic(Brush.GRAIN.u() + 4, Brush.GRAIN.v() + 4, 4, 4);

    final int w, h;
    /** Rectangles of one color: x and y of the lower left corner, width, height, number of the color, and 1 if it shines. */
    private final int[] parts;
    /** For every rectangle a piece of the pattern with as many pixels, so a large one is not just plain. */
    private final Pic[] skins;
    private final boolean shines;

    Cutout(String picture) {
        String[] rows = picture.strip().split("\n");
        h = rows.length;
        w = Arrays.stream(rows).mapToInt(String::length).max().orElse(0);
        // to the right first or down first: whatever needs fewer rectangles
        int[] a = join(rows, true), b = join(rows, false);
        parts = a.length <= b.length ? a : b;
        skins = new Pic[parts.length / 6];
        boolean any = false;
        for (int i = 0; i < parts.length; i += 6) {
            skins[i / 6] = new Pic(Brush.GRAIN.u() + parts[i], Brush.GRAIN.v() + parts[i + 1], parts[i + 2], parts[i + 3]);
            any |= parts[i + 5] > 0;
        }
        shines = any;
    }

    private int[] join(String[] rows, boolean right) {
        boolean[][] done = new boolean[h][w];
        int[] out = new int[w * h * 6];
        int n = 0;
        for (int i = 0; i < w * h; i++) {
            int x = right ? i % w : i / h, y = right ? i / w : i % h;
            char c = at(rows, x, y);
            if (c == '.' || done[y][x]) continue;
            int wide = 1, high = 1;
            for (int turn = 0; turn < 2; turn++) {
                if (right == (turn == 0)) while (same(rows, done, c, x + wide, y, 1, high)) wide++;
                else while (same(rows, done, c, x, y + high, wide, 1)) high++;
            }
            for (int j = y; j < y + high; j++) Arrays.fill(done[j], x, x + wide, true);
            boolean big = c >= 'A' && c <= 'Z';
            for (int v : new int[]{x, h - y - high, wide, high, c - (big ? 'A' : 'a'), big ? 1 : 0}) out[n++] = v;
        }
        return Arrays.copyOf(out, n);
    }

    private static char at(String[] rows, int x, int y) {
        return y < rows.length && x < rows[y].length() ? rows[y].charAt(x) : '.';
    }

    private boolean same(String[] rows, boolean[][] done, char c, int x, int y, int wide, int high) {
        if (x + wide > w || y + high > h) return false;
        for (int j = y; j < y + high; j++) for (int i = x; i < x + wide; i++) if (done[j][i] || at(rows, i, j) != c) return false;
        return true;
    }

    /** Stands on 0, 0, 0 and looks to +z. s is the size of a pixel. */
    void stand(Brush b, float s, int... colors) {
        for (int i = 0; i < parts.length; i += 6) {
            if (shines) b.bright(parts[i + 5] > 0);
            b.pic(skins[i / 6], (parts[i] - w / 2f) * s, parts[i + 1] * s, parts[i + 2] * s, parts[i + 3] * s, 0, colors[parts[i + 4]]);
        }
        if (shines) b.bright(false);
    }

    /** Two crossed ones, like a flower in the world. */
    void cross(Brush b, float s, int... colors) {
        b.push().turnY(45);
        stand(b, s, colors);
        b.turnY(90);
        stand(b, s, colors);
        b.pop();
    }

    /** Lies on the ground with its middle at 0, 0, 0; its top looks to +z. */
    void lie(Brush b, float s, int... colors) {
        b.push().turnY(180).turnX(-90).move(0, -h * s / 2, 0);
        stand(b, s, colors);
        b.pop();
    }

    /** Puts the picture around a cube of this size in the middle of 0, 0, 0. The sides are darker than the top, like those of blocks. */
    void wrap(Brush b, float size, boolean top, int... colors) {
        int[] sides = new int[colors.length];
        for (int i = 0; i < sides.length; i++) sides[i] = colors[i] & 0xFF000000 | shade(colors[i], 0.8f) & 0xFFFFFF;
        for (int i = 0; i < (top ? 5 : 4); i++) {
            b.push();
            if (i < 4) b.turnY(i * 90);
            else b.turnX(-90);
            b.move(0, -size / 2, size / 2 + 0.03f);
            stand(b, size / w, i < 4 ? sides : colors);
            b.pop();
        }
    }
}
