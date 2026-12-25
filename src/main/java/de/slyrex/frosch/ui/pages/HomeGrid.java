package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HomeSettings.Tile;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Where the parts of the start page lie: each one goes as far up as it fits, and then as far to the left. */
final class HomeGrid {
    /** Space between two parts, and the height of a low one. */
    static final int GAP = 8, LOW = 58;
    private static final List<Tile> START = HomeLayout.DASHBOARD.tiles();

    /** How high a part is that takes the height it needs. */
    interface Heights {
        int of(HomeWidget part, int cols);
    }

    /** x, y, width and height of every part, seen from the top left corner. */
    final List<int[]> boxes = new ArrayList<>();
    int height;

    /** A small window only has room for two columns. */
    static int columns(int w) {
        return w >= 440 ? 4 : 2;
    }

    static int high(int rows) {
        return rows * (LOW + GAP) - GAP;
    }

    /** The parts of the player. What this version does not know is left out, and impossible sizes are repaired. */
    static List<Tile> mine() {
        List<Tile> tiles = FroschConfig.get().home.tiles;
        if (tiles == null) return START;
        int seen = 0;
        for (Iterator<Tile> it = tiles.iterator(); it.hasNext(); ) {
            Tile t = it.next();
            HomeWidget part = t == null ? null : HomeWidget.of(t.id);
            if (part == null || (seen & 1 << part.ordinal()) != 0) {
                it.remove();
                continue;
            }
            seen |= 1 << part.ordinal();
            t.cols = Math.max(1, Math.min(4, t.cols));
            if (!part.grows()) t.rows = Math.max(part.low, Math.min(part.high, t.rows));
        }
        return tiles;
    }

    HomeGrid lay(List<Tile> tiles, int w, Heights heights) {
        int n = columns(w);
        int[] ends = new int[n];
        boxes.clear();
        height = 0;
        for (Tile t : tiles) {
            HomeWidget part = HomeWidget.of(t.id);
            int cols = Math.min(n, t.cols), at = 0, y = Integer.MAX_VALUE;
            for (int c = 0; c + cols <= n; c++) {
                int top = 0;
                for (int i = c; i < c + cols; i++) top = Math.max(top, ends[i]);
                if (top < y) {
                    y = top;
                    at = c;
                }
            }
            int x = left(at, n, w), h = part.grows() ? heights.of(part, cols) : high(t.rows);
            for (int i = at; i < at + cols; i++) ends[i] = y + h + GAP;
            boxes.add(new int[]{x, y, left(at + cols, n, w) - GAP - x, h});
            height = Math.max(height, y + h);
        }
        return this;
    }

    private static int left(int col, int n, int w) {
        return Math.round(col * (w + GAP) / (float) n);
    }
}
