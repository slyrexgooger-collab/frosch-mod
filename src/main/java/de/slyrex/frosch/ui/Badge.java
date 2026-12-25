package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.Tasks.Goal;
import de.slyrex.frosch.feature.Tasks.Group;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The badges of the goals, drawn out of 19 x 19 pixels: the shape shows the group, the metal the level, and the small
 * sign in the middle the goal. As long as a badge is not reached it is gray, and a secret one shows a question mark.
 */
public final class Badge {
    public static final int SIZE = 19;
    /** The parts of a badge, from the outside to the inside. */
    private static final int RIM = 1, LIT = 2, METAL = 3, DARK = 4, GROUND = 5, SIGN = 6, SHADE = 7;
    /** Their colors in bronze, silver, gold and for secrets. */
    private static final int[][] COLORS = {
            {0, 0xFF3B2112, 0xFFF2B27C, 0xFFC87A42, 0xFF8C4C25, 0xFF5C331C, 0xFFFFDDB8, 0xFFD69A68},
            {0, 0xFF2B3139, 0xFFF6FAFD, 0xFFB4C0CC, 0xFF74808D, 0xFF48525D, 0xFFFFFFFF, 0xFFB9C7D4},
            {0, 0xFF4C2F08, 0xFFFFF4AE, 0xFFF6C432, 0xFFB87A14, 0xFF7A4B0E, 0xFFFFFBD6, 0xFFFFD75E},
            {0, 0xFF22143A, 0xFFE9CEFF, 0xFFA874EE, 0xFF6A3CB2, 0xFF3E2270, 0xFFFFFFFF, 0xFFD5B4FF}};
    private static final String HIDDEN = "hidden";
    /** The signs, 9 x 9 pixels: a is light and b its shade. */
    private static final Map<String, String> SIGNS = new HashMap<>();
    /** Every badge as boxes of one color, five numbers each: x, y, width, height and the part. */
    private static final Map<String, int[]> BOXES = new HashMap<>();
    /** For every shape how deep its pixels are inside. */
    private static final Map<Group, int[][]> DEPTHS = new EnumMap<>(Group.class);

    static {
        SIGNS.put("walk", ".aaa...../.aaa...../.aaa...../.aaa...../.aaaa..../.aaaaaa../.aaaaaab./.bbbbbbb./.........");
        SIGNS.put("fly", "a.......a/aa.....aa/aaa...aaa/aaab.baaa/aaab.baaa/.aab.baa./.aa...aa./..a...a../.........");
        SIGNS.put("swim", "........./...aaa..a/.aaaaaa.a/aabaaaaaa/aaaaaaaaa/.aaaaaa.a/...bbb..a/........./.........");
        SIGNS.put("ride", "..aaaaa../.aabbbaa./.aa...aa./aab...baa/aa.....aa/aa.....aa/aab...baa/.aa...aa./.bb...bb.");
        SIGNS.put("speed", "....aaa../...aaa.../..aaa..../..aaaaa../....aaa../...aaa.../...aa..../..aa...../..b......");
        SIGNS.put("worlds", "...aaa.../.abbaaba./.bbbaaab./aabbaaaaa/aaabaabba/aaaaabbba/.aaaabba./.abaaaaa./...aaa...");
        SIGNS.put("hits", ".......aa/......aaa/.....aaa./....aaa../b..aaa.../.baaa..../..ba...../.b.b...../b...b....");
        SIGNS.put("crits", "....a..../....a..../..aaaaa../..a...a../aaa.b.aaa/..a...a../..aaaaa../....a..../....a....");
        SIGNS.put("combo", "....a..../...aaa.../..aa.aa../.aa...aa./....a..../...aaa.../..bb.bb../.bb...bb./.........");
        SIGNS.put("kills", ".aaaaaaa./aaaaaaaba/a.aaaab.a/aaaaaabaa/..aaaab../...aab.../....a..../...aab.../..aaaab..");
        SIGNS.put("row", "....a..../...aa..a./..aaa.aa./.aaaaaaa./.aabaaaa./.aabbbaa./.aabbbaa./..abbba../...aaa...");
        SIGNS.put("totems", "..aaaaa../..ababa../..aaaaa../aaaaaaaaa/baaaaaaab/..aaaaa../..abbba../...aaa.../...bbb...");
        SIGNS.put("placed", "aaaa.aaaa/bbbb.bbbb/........./aa.aaaa.a/bb.bbbb.b/........./aaaa.aaaa/bbbb.bbbb/.........");
        SIGNS.put("broken", "..aaaa.../...aaaaa./.....baa./....b.aaa/...b...aa/..b....aa/.b......a/b......../.........");
        SIGNS.put("bigPlaced", "....a..../...aaa.../..aaaaa../.aaaaaaa./aaaaaaaaa/.aaaaaba./.abbaaaa./.abbaaaa./.abbaaaa.");
        SIGNS.put("bigBroken", "...aaa.../...aaa.../...aaa.../.aaaaaaa./..aaaaa../...aaa.../b...a...b/bb.....bb/bbbbbbbbb");
        SIGNS.put("architect", "aa......./aaa....../a.aa...../aa.aa..../a...aa.../aa...aa../a.a.a.aa./aaaaaaaaa/bbbbbbbbb");
        SIGNS.put("oldMiner", "........./..aaaaa../.abaaaba./aaabbbaaa/baaaaaaab/.baaaaab./..baaab../...bab.../....b....");
        SIGNS.put("things", ".aa...aa./aaaa.aaaa/aaaaaaaaa/a.aaaaa.a/..aaaab../..aaaab../..aaaab../..aaaab../..bbbbb..");
        SIGNS.put("sets", "...aa..../...aa..../aaaaaaa../aaaaaaa../aaaaaaaaa/aaaaaaaaa/aaaaaab../aaa..ab../bbb..bb..");
        SIGNS.put("outfits", "....aa.../...a..a../......a../....aa.../....a..../..aabaa../.aa...aa./aa.....aa/bbbbbbbbb");
        SIGNS.put("shots", "........./..aaa..a./aaaaaaaaa/aaabbbaaa/aab...baa/aab.a.baa/aab...baa/aaabbbaaa/.........");
        SIGNS.put("levels", "........./aaa...aaa/aaaa.aaaa/abba.abba/aaaa.aaaa/abba.abba/aaaa.aaaa/bbbbabbbb/....b....");
        SIGNS.put("eaten", ".....bb../....b..../..aabaa../.aaaaaaa./aa.aaaaab/a.aaaaaab/aaaaaaaab/.aaaaaab./..aa.bb..");
        SIGNS.put("talk", ".aaaaaaa./aaaaaaaaa/aabababaa/aaaaaaaaa/.aaaaaaa./..aa...../.aa....../.a......./.........");
        SIGNS.put("mail", "........./aaaaaaaaa/baaaaaaab/abaaaaaba/aabaaabaa/aaababaaa/aaaabaaaa/aaaaaaaaa/.........");
        SIGNS.put("fed", "..aaaaa../.aabaaaa./aaaaaabaa/aabaaaaaa/aaaaabaaa/abaaaaaa./aaaabaa../.aaaaab../..bbbb...");
        SIGNS.put("petted", "..aa.aa../..aa.aa../aa.....aa/aa.aaa.aa/..aaaaa../.aaaaaaa./.aaaaaaa./.aab.baa./.........");
        SIGNS.put("buddy", "........./.aa...aa./aaaa.aaaa/a.aaaaaab/a.aaaaaab/aaaaaaab./.aaaaab../..aaab.../...ab....");
        SIGNS.put("pals", "...aaa.../..aaaaa../..abaaa../.aabbaaa./.aaaaaba./.aaaabba./.abaaaaa./..aaaab../...bbb...");
        SIGNS.put("time", "..aaaaa../.a..b..a./a...b...a/a...b...a/a...bbb.a/a.......a/a.......a/.a.....a./..aaaaa..");
        SIGNS.put("days", ".b.....b./aaaaaaaaa/aaaaaaaaa/a.......a/a.a.a.a.a/a.......a/a.a.a.b.a/a.......a/aaaaaaaaa");
        SIGNS.put("tasks", "........./.......aa/......aab/.....aab./aa..aab../baaaab.../.baab..../..bb...../.........");
        SIGNS.put("streak", "........./........./.aa...aa./a..a.a..b/a...a...b/a..b.a..b/.ab...ab./........./.........");
        SIGNS.put("games", "........./........./.aaaaaaa./aabaaaaba/abbbaabaa/aabaaaaaa/aaaa.aaaa/aaa...aaa/.a.....a.");
        SIGNS.put("records", "....a..../...aaa.../....a..../........./...aaa.../aaaaaa.../aaaaaaaaa/aaaaaaaaa/bbbbbbbbb");
        SIGNS.put("owl", "...aaa.../..aa...../.aa...a../.aa....../.aa....../.aab...a./..aab.aa./...aaaa../.........");
        SIGNS.put("lives", "a.......a/aa.....aa/aaaaaaaaa/aabaaabaa/aabaaabaa/aaaaaaaaa/aaaabaaaa/.aaaaaaa./..aaaaa..");
        SIGNS.put("king", "........./a...a...a/aa.aaa.aa/aaaaaaaaa/aaaaaaaaa/abaabaaba/aaaaaaaaa/bbbbbbbbb/.........");
        SIGNS.put("sleep", ".....aaaa/......aa./.....aaaa/aaaaa..../...aa..../..aa...../.aa....../aaaaa..../bbbbb....");
        SIGNS.put("ball", "...aaa.../..a.aab../..aaaab../..aaabb../...bbb.../........./.b.....b./..bb.bb../....b....");
        SIGNS.put("badDay", "..aaaaa../.aaaaaaa./aaaaaaaaa/abbaaabba/abbaaabba/aaaabaaaa/.aaaaaaa./.a.a.a.a./.........");
        SIGNS.put("umbrella", "....a..../..aaaaa../.aaaaaaa./aaaaaaaaa/a.aa.aa.a/....b..../....b..../..b.b..../..bbb....");
        SIGNS.put("dressed", "........./..aaaaa../..aaaab../..aaaab../..bbbbb../..aaaab../aaaaaaaaa/bbbbbbbbb/.........");
        SIGNS.put(HIDDEN, "..aaaaa../.aa...aa./.aa...aa./.....aa../....aa.../....aa.../........./....aa.../....aa...");
    }

    private interface Pixels {
        boolean has(int x, int y);
    }

    private Badge() {
    }

    /** The biggest size of a pixel with which a badge fits into a space, in whole pixels of the screen so that it is sharp. */
    public static float fit(float space) {
        float real = Gfx.pixel();
        return Math.max(1, (float) Math.floor(space / SIZE / real + 0.01f)) * real;
    }

    /** Draws a badge with its top left corner at x, y. px is the size of one of its pixels, level goes from 0 (gray) to 3. */
    public static void draw(Goal g, int level, float x, float y, float px) {
        x = Gfx.snap(x);
        y = Gfx.snap(y);
        int[] colors = level == 0 ? gray() : COLORS[metal(g, level)], boxes = boxes(g, level);
        for (int i = 0; i < boxes.length; i += 5) {
            float ax = x + boxes[i] * px, ay = y + boxes[i + 1] * px;
            Gfx.fill(ax, ay, ax + boxes[i + 2] * px, ay + boxes[i + 3] * px, colors[boxes[i + 4]]);
        }
    }

    /** A strip of light on its way over a badge: at 0 it is at the top left, at 1 it has left at the bottom right. */
    public static void shine(Group g, float x, float y, float px, float at) {
        if (at <= 0 || at >= 1) return;
        x = Gfx.snap(x);
        y = Gfx.snap(y);
        int strip = (int) (at * (2 * SIZE + 3)) - 3;
        for (int row = 0; row < SIZE; row++) {
            int from = strip - row, to = from + 3;
            while (from < to && depth(g, from, row) < 2) from++;
            while (to > from && depth(g, to - 1, row) < 2) to--;
            if (from < to) Gfx.fill(x + from * px, y + row * px, x + to * px, y + (row + 1) * px, 0x80FFFFFF);
        }
    }

    /** The plain color of the metal of a level, for bars and dots. */
    public static int color(Goal g, int level) {
        return COLORS[metal(g, level)][METAL];
    }

    private static int metal(Goal g, int level) {
        return g.group() == Group.SECRET ? 3 : level - 1;
    }

    /** Made out of the colors of the window and its text, so it fits to every design, also to the light ones. */
    private static int[] gray() {
        int[] parts = {0, 14, 38, 27, 20, 9, 48, 32};
        for (int i = 1; i < parts.length; i++) parts[i] = 0xFF000000 | Gfx.mix(Gfx.WINDOW_BOTTOM, Gfx.TEXT, parts[i] / 100f);
        return parts;
    }

    private static int[] boxes(Goal g, int level) {
        String id = level == 0 && g.group() == Group.SECRET ? HIDDEN : g.id();
        int[] boxes = BOXES.get(id);
        if (boxes == null) BOXES.put(id, boxes = layers(g.group(), SIGNS.get(id).split("/")));
        return boxes;
    }

    /** All layers of a badge from the bottom to the top. The light comes from the top left. */
    private static int[] layers(Group g, String[] sign) {
        List<int[]> all = new ArrayList<>();
        layer(all, RIM, (x, y) -> depth(g, x, y) >= 1);
        layer(all, METAL, (x, y) -> depth(g, x, y) >= 2);
        layer(all, LIT, (x, y) -> depth(g, x, y) == 2 && x + y < SIZE - 3);
        layer(all, DARK, (x, y) -> depth(g, x, y) == 2 && x + y > SIZE + 1);
        layer(all, GROUND, (x, y) -> depth(g, x, y) >= 4);
        layer(all, SIGN, (x, y) -> at(sign, x, y) != '.');
        layer(all, SHADE, (x, y) -> at(sign, x, y) == 'b');
        return all.stream().flatMapToInt(Arrays::stream).toArray();
    }

    /** A pixel of a sign, which sits in the middle of the badge. */
    private static char at(String[] sign, int x, int y) {
        int column = x - 5, row = y - 5;
        return row < 0 || row >= sign.length || column < 0 || column >= sign[row].length() ? '.' : sign[row].charAt(column);
    }

    /** How deep a pixel is inside of the shape: 0 outside, 1 at the edge, at most 4. */
    private static int depth(Group g, int x, int y) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) return 0;
        int[][] all = DEPTHS.get(g);
        if (all == null) {
            DEPTHS.put(g, all = new int[SIZE][SIZE]);
            for (int i = 0; i < SIZE * SIZE; i++) all[i / SIZE][i % SIZE] = measure(g, i % SIZE, i / SIZE);
        }
        return all[y][x];
    }

    private static int measure(Group g, int x, int y) {
        for (int d = 0; d < 4; d++) {
            for (int i = -d; i <= d; i++) {
                int j = d - Math.abs(i);
                if (!inside(g, x + i, y + j) || !inside(g, x + i, y - j)) return d;
            }
        }
        return 4;
    }

    private static boolean inside(Group g, int px, int py) {
        int x = px - SIZE / 2, y = py - SIZE / 2, a = Math.abs(x), b = Math.abs(y);
        if (a > 9 || b > 9) return false;
        return switch (g) {
            // a coin
            case EXPLORER -> x * x + y * y <= 88;
            // a shield
            case FIGHTER -> a <= 8 - (y > 1 ? (y - 1) * (y - 1) / 8 : 0) && !(y == -9 && a > 6);
            // a block
            case BUILDER -> a <= 8 && b <= 8 && a + b < 16;
            // a cut gem
            case COLLECTOR -> a + b <= 13;
            // a flower
            case FRIEND -> Math.hypot(x, y) <= 8.5 + 0.9 * Math.cos(6 * Math.atan2(y, x));
            // a lily pad with its notch
            case FROG -> x * x + y * y <= 88 && !(x >= 4 && y <= -4 && Math.abs(x + y) <= (x - 3) / 2);
            // a star with eight points
            case SECRET -> Math.max(a, b) <= 7 || a + b <= 10;
        };
    }

    /** Covers the pixels of a layer with few boxes. They may overlap, because every layer has one solid color. */
    private static void layer(List<int[]> all, int part, Pixels pixels) {
        boolean[][] covered = new boolean[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (covered[y][x] || !pixels.has(x, y)) continue;
                int[] wide = grow(pixels, x, y, true), high = grow(pixels, x, y, false), box = fresh(wide, covered) >= fresh(high, covered) ? wide : high;
                for (int row = box[1]; row < box[3]; row++) Arrays.fill(covered[row], box[0], box[2], true);
                all.add(new int[]{box[0], box[1], box[2] - box[0], box[3] - box[1], part});
            }
        }
    }

    /** The biggest box around a pixel: first as wide and then as high as possible, or the other way around. */
    private static int[] grow(Pixels p, int x, int y, boolean wideFirst) {
        int[] b = {x, y, x + 1, y + 1};
        for (int turn = 0; turn < 2; turn++) {
            if (wideFirst == (turn == 0)) {
                while (full(p, b[0] - 1, b[1], b[0], b[3])) b[0]--;
                while (full(p, b[2], b[1], b[2] + 1, b[3])) b[2]++;
            } else {
                while (full(p, b[0], b[1] - 1, b[2], b[1])) b[1]--;
                while (full(p, b[0], b[3], b[2], b[3] + 1)) b[3]++;
            }
        }
        return b;
    }

    private static boolean full(Pixels p, int x1, int y1, int x2, int y2) {
        if (x1 < 0 || y1 < 0 || x2 > SIZE || y2 > SIZE) return false;
        for (int y = y1; y < y2; y++) for (int x = x1; x < x2; x++) if (!p.has(x, y)) return false;
        return true;
    }

    /** How many pixels of a box are not covered yet. */
    private static int fresh(int[] b, boolean[][] covered) {
        int n = 0;
        for (int y = b[1]; y < b[3]; y++) for (int x = b[0]; x < b[2]; x++) if (!covered[y][x]) n++;
        return n;
    }
}
