package de.slyrex.frosch.ui.games;

import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Pal;

import java.util.ArrayList;
import java.util.List;

/** A small picture made of letters: a is its first color, b the second one, a dot is empty. Pixels of one color next to each other are one box, so it costs little. */
final class Art {
    private static final int GREEN = 0x5FD068, DARK = 0x2F8F46, LIGHT = 0xDDF5B8, CHEEK = 0xFF9E9E, WHITE = 0xFFFFFF, BLACK = 0x14201A;
    private static final int[] FROG_COLORS = {GREEN, DARK, CHEEK, 0x1F6B35, LIGHT, WHITE};

    /** The frog from the front. Its pupils are drawn on top, see {@link #frog}. */
    private static final Art SITS = new Art(FROG_COLORS,
            "..aaa....aaa..",
            ".affaa..aaffa.",
            ".affaa..aaffa.",
            ".aaaaaaaaaaaa.",
            "aaaaaaaaaaaaaa",
            "acaaaaaaaaaaca",
            "aaaddddddddaaa",
            ".aeeeeeeeeeea.",
            "aaaeeeeeeeeaaa",
            "abaaeeeeeeaaba",
            "bbb.bb..bb.bbb"),
            FLIES = new Art(FROG_COLORS,
                    "..aaa....aaa..",
                    ".affaa..aaffa.",
                    ".affaa..aaffa.",
                    ".aaaaaaaaaaaa.",
                    "aaaaaaaaaaaaaa",
                    "acaaaaaaaaaaca",
                    "aaaddddddddaaa",
                    "baeeeeeeeeeeab",
                    "b.aeeeeeeeea.b",
                    "...aeeeeeea...",
                    "...aa.bb.aa...",
                    "...aa....aa...",
                    "..aa......aa..",
                    "..b........b..",
                    ".bb........bb."),
            FALLS = new Art(FROG_COLORS,
                    "b.aaa....aaa.b",
                    "baffaa..aaffab",
                    "aaffaa..aaffaa",
                    "aaaaaaaaaaaaaa",
                    ".aaaaaaaaaaaa.",
                    ".caaaaaaaaaac.",
                    ".aaaddddddaaa.",
                    ".aeeeddddeeea.",
                    ".aaeeeeeeeeaa.",
                    "aa.aeeeeeea.aa",
                    "ab..aa..aa..ba",
                    "b............b");
    static final Art[] GOLD_FLY = {
            new Art(new int[]{0xFFF6D0, 0xFFC93C, 0xFF7A3C}, "a...a", ".a.a.", ".bbb.", ".cbc."),
            new Art(new int[]{0xFFF6D0, 0xFFC93C, 0xFF7A3C}, ".....", "aabaa", ".bbb.", ".cbc.")},
            WASP = {
                    new Art(new int[]{0x2A2420, 0xFFCE3A, 0xDCEBFA, 0xFF5A4A}, "...cc.cc...", "....ccc....", ".aababab...", "adabababaa.", ".aababab..."),
                    new Art(new int[]{0x2A2420, 0xFFCE3A, 0xDCEBFA, 0xFF5A4A}, "...........", "..ccccccc..", ".aababab...", "adabababaa.", ".aababab...")};
    static final Art FLOWER = new Art(new int[]{0xFFB3D6, 0xFF7FB8, 0xFFE27A}, "..a.a..", "aabbbaa", "abbcbba", ".aabaa.");
    static final Art MUSHROOM = new Art(new int[]{0xE5484D, 0xFFFFFF, 0xF1E3C8, 0xB52F38}, "....aaaaaa....", "..aabbaaaaaa..", ".aaabbaaabbaa.", "aaaaaaaaabbaaa", "dddddddddddddd", "....cccccc....", "....cccccc....");
    /** The head of the tadpole from above; it swims to the right. */
    static final Art HEAD = new Art(new int[]{0x8C7A5E, WHITE, BLACK, 0x6E5F49}, ".aaaaa..", "aaaaaaa.", "aaaaabc.", "aaaaaaaa", "aaaaaaaa", "aaaaabc.", "aaaaaaa.", ".aaaaa..");
    static final Art STONE = new Art(new int[]{0x8D9693, 0x6B7471, 0xB4BDB9, 0x4F5755}, "..aaaa..", ".accaaa.", "acaaaaab", "aaaaaabb", "aaabaabb", "aaaaabbd", ".bbbbbd.", "..dddd..");
    static final Art CREEPER = new Art(new int[]{0x5DBB4F, 0x7AD26A, 0x121A12, 0x469A3C}, "abaadaab", "aadabaad", "bccaacca", "accaacca", "adaccaba", "aaccccad", "baccccaa", "aacdacab");
    static final Art FLAG = new Art(new int[]{0xFF6464, 0xD94444, 0xE9E2D0}, "ca....", "caaa..", "caaaab", "caaab.", "cab...", "c.....", "c.....");
    static final Art CLOUD = new Art(new int[]{0xFFFFFF}, "....aaaaa........", "..aaaaaaaaaa.....", ".aaaaaaaaaaaaaa..", "aaaaaaaaaaaaaaaaa");

    final int w, h;
    /** x, y, length and color of every box, one after the other. */
    private final int[] boxes;
    private final int[] colors;

    Art(int[] colors, String... rows) {
        this.colors = colors;
        h = rows.length;
        w = rows[0].length();
        List<Integer> out = new ArrayList<>();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; ) {
                char k = rows[y].charAt(x);
                int end = x + 1;
                while (end < w && rows[y].charAt(end) == k) end++;
                if (k != '.') out.addAll(List.of(x, y, end - x, k - 'a'));
                x = end;
            }
        }
        boxes = out.stream().mapToInt(i -> i).toArray();
    }

    /** x and y are the top left corner, px is the size of a pixel. */
    void draw(float x, float y, float px) {
        draw(x, y, px, 0, false, 0);
    }

    /**
     * @param turns quarter turns to the right
     * @param flip  looks to the other side
     * @param first another color for its first color, or 0
     */
    void draw(float x, float y, float px, int turns, boolean flip, int first) {
        x = Gfx.snap(x);
        y = Gfx.snap(y);
        for (int i = 0; i < boxes.length; i += 4) {
            float ax = flip ? w - boxes[i] - boxes[i + 2] : boxes[i], ay = boxes[i + 1], bx = ax + boxes[i + 2], by = ay + 1;
            float l = turns == 0 ? ax : turns == 1 ? h - by : turns == 2 ? w - bx : ay, t = turns == 0 ? ay : turns == 1 ? ax : turns == 2 ? h - by : w - bx;
            float wide = turns % 2 == 0 ? bx - ax : 1, high = turns % 2 == 0 ? 1 : bx - ax;
            int c = boxes[i + 3] == 0 && first != 0 ? first : colors[boxes[i + 3]];
            Gfx.fill(x + l * px, y + t * px, x + (l + wide) * px, y + (t + high) * px, 0xFF000000 | c);
        }
    }

    /** Around a point. */
    void at(float cx, float cy, float px, boolean flip) {
        draw(cx - w * px / 2, cy - h * px / 2, px, 0, flip, 0);
    }

    /**
     * The frog, standing on a point.
     *
     * @param pose 0 = sits, 1 = flies up, -1 = falls
     * @param look where it looks, -1 to 1 in both directions
     * @param high 1 = as it is, less = flat, more = long
     */
    static void frog(float cx, float bottom, float px, int pose, float lookX, float lookY, float high, boolean blink) {
        if (Pal.plays(cx, bottom, px, lookX, high)) return;
        Art a = pose > 0 ? FLIES : pose < 0 ? FALLS : SITS;
        boolean bent = high != 1;
        if (bent) {
            Gfx.push();
            Gfx.zoom(2 - high, high, cx, bottom);
        }
        float x = Gfx.snap(cx - 7 * px), y = Gfx.snap(bottom - a.h * px);
        a.draw(x, y, px);
        float ex = Math.round(Math.max(-1, Math.min(1, lookX)) * 0.5f + 0.5f), ey = Math.round(Math.max(-1, Math.min(1, lookY)) * 0.5f + 0.5f);
        for (int i = 0; i < 2; i++) {
            float eye = x + (i == 0 ? 2 : 10) * px, top = y + px;
            if (blink) Gfx.fill(eye, top, eye + 2 * px, top + 2 * px, 0xFF000000 | DARK);
            else Gfx.fill(eye + ex * px, top + ey * px, eye + (ex + 1) * px, top + (ey + 1) * px, 0xFF000000 | BLACK);
        }
        if (bent) Gfx.pop();
    }

    /** A lily pad from the side, in the colors of the design; top is where one stands on it. */
    static void pad(float cx, float top, float wide, float px, boolean old) {
        int main = old ? 0xFF9A7446 : Gfx.lerpColor(Gfx.lerpColor(Gfx.DEEP, 0xFF3FA34D, 0.75f), Gfx.ACCENT, 0.3f), dark = Gfx.lerpColor(main, 0xFF08140E, 0.42f), light = Gfx.lerpColor(main, 0xFFFFFFFF, 0.28f);
        float x1 = Gfx.snap(cx - wide * px / 2), x2 = x1 + wide * px, y = Gfx.snap(top);
        Gfx.fill(x1 + 3 * px, y, x2 - 3 * px, y + px, light);
        Gfx.fill(x1 + px, y + px, x2 - px, y + 2 * px, main);
        Gfx.fill(x1, y + 2 * px, x2, y + 3 * px, main);
        Gfx.fill(x1 + px, y + 3 * px, x2 - px, y + 4 * px, dark);
        Gfx.fill(x1 + 4 * px, y + 4 * px, x2 - 4 * px, y + 5 * px, dark);
        // the cut in the leaf, or the holes of an old one
        if (old) {
            Gfx.fill(x1 + 5 * px, y + px, x1 + 7 * px, y + 3 * px, dark);
            Gfx.fill(x2 - 8 * px, y + 2 * px, x2 - 5 * px, y + 3 * px, dark);
        } else Gfx.fill(x2 - 6 * px, y + px, x2 - 5 * px, y + 3 * px, dark);
    }
}
