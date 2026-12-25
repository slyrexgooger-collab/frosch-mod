package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.cosmetic.Brush.Pic;

import java.util.ArrayList;
import java.util.List;

/**
 * The picture of a wing, written as text: one sign is one pixel of the model, 'a' is the first color, 'b' the
 * second one, a dot is empty. Other than {@link Brush#pixels} it is seen from both sides and bends where it is cut.
 * Capital letters have the same colors, but lie on top of the wing on both sides, like small feathers. Digits are
 * boxes: '1' is a bone in the first color, '2' one in the second color.
 */
final class Sail {
    /** A rectangle of one color. kind: 0 lies in the middle, 1 on top of both sides, 2 is a box. */
    private record Cell(Pic pic, float x, float y, int tone, int kind, boolean shines) {
    }

    /** A color for every place of the picture; tone is the number of the letter. */
    interface Dye {
        int at(int tone, float x, float y);
    }

    /** Something that moves with the picture, like bones. It is asked for every strip and uses the pixels of the picture. */
    interface Extra {
        void paint(Strip s);
    }

    /** The part of the wing between two cuts, while it is painted. */
    static final class Strip {
        private final Brush b;
        private final float from, to, left;

        private Strip(Brush b, float from, float to, float left) {
            this.b = b;
            this.from = from;
            this.to = to;
            this.left = left;
        }

        /** A bar from one point of the picture to another, as far as it lies on this part. */
        void bone(float x0, float y0, float x1, float y1, float w, float deep, int color) {
            if (x0 > x1) {
                bone(x1, y1, x0, y0, w, deep, color);
                return;
            }
            float dx = x1 - x0, dy = y1 - y0, p = dx < 0.01f ? 0 : Math.max(0, (from - x0) / dx), q = dx < 0.01f ? 1 : Math.min(1, (to - x0) / dx);
            if (p >= q || x0 >= to || x1 < from) return;
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            b.push().move(x0 + dx * p - left, y0 + dy * p, 0).turnZ((float) Math.toDegrees(Math.atan2(dy, dx)));
            b.box(-0.1f, -w / 2, -deep / 2, len * (q - p) + 0.2f, w, deep, color).pop();
        }

        /** A pointed horn that stands on a point. turn: 0 is up, more than 0 leans to the body. */
        void horn(float x, float y, float turn, float w, float h, int color) {
            if (x < from || x >= to) return;
            b.push().move(x - left, y, 0).turnZ(turn);
            b.taper(0, 0, 0, w, w, h, 0, 0, color);
            b.pop();
        }

        /** A cube around a point, if the point lies on this part. */
        void knob(float x, float y, float s, int color) {
            if (x >= from && x < to) b.cube(x - left, y, 0, s, color);
        }
    }

    /** The cells of every strip, up close and from far away. */
    private final Cell[][] near, far;
    private final int[] cuts;
    private final int rootX;
    /** The pixel where it grows out of the back, counted from the bottom. */
    final int rootY;

    /**
     * @param skin  the pattern on it
     * @param rootX the pixel where it grows out of the back, counted from the left and from the bottom
     * @param far   pairs of letters: from far away the first one looks like the second one, so there are fewer cells
     * @param shine the letters that shine in the dark
     * @param cuts  the columns where it bends
     */
    Sail(Pic skin, int rootX, int rootY, String far, String shine, int[] cuts, String picture) {
        this.rootX = rootX;
        this.rootY = rootY;
        this.cuts = cuts;
        String[] rows = picture.split("\n");
        near = cut(skin, rows, shine);
        for (int i = 0; i < rows.length; i++) for (int k = 0; k + 1 < far.length(); k += 2) rows[i] = rows[i].replace(far.charAt(k), far.charAt(k + 1));
        this.far = cut(skin, rows, shine);
    }

    private Cell[][] cut(Pic skin, String[] rows, String shine) {
        Cell[][] out = new Cell[cuts.length + 1][];
        int wide = 0;
        for (String r : rows) wide = Math.max(wide, r.length());
        for (int i = 0; i < out.length; i++) out[i] = join(skin, rows, shine, i == 0 ? 0 : cuts[i - 1], i == cuts.length ? wide : cuts[i]);
        return out;
    }

    /** Joins the pixels between two columns to few rectangles. */
    private static Cell[] join(Pic skin, String[] rows, String shine, int from, int to) {
        List<Cell> out = new ArrayList<>();
        int h = rows.length;
        boolean[][] done = new boolean[h][to];
        for (int y = 0; y < h; y++) for (int x = from; x < to; x++) {
            char c = at(rows, x, y);
            if (done[y][x] || c == '.') continue;
            // once as wide as possible, once as high as possible
            int w = 1, d = 1, w2 = 1, d2 = 1;
            while (x + w < to && free(rows, done, x + w, y, 1, 1, c)) w++;
            while (free(rows, done, x, y + d, w, 1, c)) d++;
            while (free(rows, done, x, y + d2, 1, 1, c)) d2++;
            while (x + w2 < to && free(rows, done, x + w2, y, 1, d2, c)) w2++;
            if (w2 * d2 > w * d) {
                w = w2;
                d = d2;
            }
            for (int j = y; j < y + d; j++) for (int i = x; i < x + w; i++) done[j][i] = true;
            int kind = c <= '9' ? 2 : c <= 'Z' ? 1 : 0;
            Pic part = new Pic(skin.u() + (x * 7 + y * 3) % (33 - w), skin.v() + (y * 5 + x) % (33 - d), w, d);
            out.add(new Cell(part, x - from, h - y - d, c - (kind == 2 ? '1' : kind == 1 ? 'A' : 'a'), kind, shine.indexOf(c) >= 0));
        }
        return out.toArray(new Cell[0]);
    }

    private static char at(String[] rows, int x, int y) {
        return y < rows.length && x < rows[y].length() ? rows[y].charAt(x) : '.';
    }

    private static boolean free(String[] rows, boolean[][] done, int x, int y, int w, int h, char c) {
        for (int j = y; j < y + h; j++) for (int i = x; i < x + w; i++) if (at(rows, i, j) != c || done[j][i]) return false;
        return true;
    }

    /** Paints it with its root at 0, 0, 0, outwards to +x. bend: how far every strip turns against the one before it. */
    void paint(Brush b, float bend, float high, int... colors) {
        paint(b, bend, high, (tone, x, y) -> colors[tone]);
    }

    /** high: how far the small feathers stand out. The bones are a little thicker than that. */
    void paint(Brush b, float bend, float high, Dye dye) {
        paint(b, bend, high, dye, null);
    }

    void paint(Brush b, float bend, float high, Dye dye, Extra extra) {
        Cell[][] all = b.rough ? far : near;
        b.push().move(-rootX, -rootY, 0);
        for (int i = 0; i < all.length; i++) {
            int left = i == 0 ? 0 : cuts[i - 1];
            if (i > 0) b.move(left - (i == 1 ? 0 : cuts[i - 2]), 0, 0).turnY(bend);
            for (Cell c : all[i]) {
                int w = c.pic.w(), h = c.pic.h(), color = dye.at(c.tone, left + c.x + w / 2f, c.y + h / 2f);
                if (c.shines) b.bright(true);
                if (c.kind == 0 || b.rough) b.pic(c.pic, c.x, c.y, w, h, 0, color);
                else if (c.kind == 1) b.pic(c.pic, c.x, c.y, w, h, high, color).pic(c.pic, c.x, c.y, w, h, -high, color);
                else b.box(c.x, c.y, -high - 0.4f, w, h, high * 2 + 0.8f, color);
                if (c.shines) b.bright(false);
            }
            if (extra != null) extra.paint(new Strip(b, i == 0 ? -99 : left, i == cuts.length ? 99 : cuts[i], left));
        }
        b.pop();
    }
}
