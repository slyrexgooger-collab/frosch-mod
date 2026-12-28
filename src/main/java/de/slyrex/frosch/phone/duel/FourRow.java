package de.slyrex.frosch.phone.duel;

import java.util.Arrays;

/** Four in a row: 7 columns, 6 rows. A move is a column. Place 0 is at the bottom left. */
public final class FourRow extends Board {
    public static final int COLS = 7, ROWS = 6;
    private static final int[] ORDER = {3, 2, 4, 1, 5, 0, 6};
    /** All rows of four places on the board. */
    private static final int[][] FOURS = fours();

    private final byte[] b;

    public FourRow() {
        b = new byte[COLS * ROWS];
    }

    private FourRow(FourRow o) {
        b = o.b.clone();
        turn = o.turn;
        last = o.last;
    }

    private static int[][] fours() {
        int[][] out = new int[69][];
        int n = 0;
        int[][] ways = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int y = 0; y < ROWS; y++) for (int x = 0; x < COLS; x++) for (int[] w : ways) {
            int ex = x + 3 * w[0], ey = y + 3 * w[1];
            if (ex >= COLS || ey >= ROWS || ey < 0) continue;
            int[] f = new int[4];
            for (int i = 0; i < 4; i++) f[i] = (y + i * w[1]) * COLS + x + i * w[0];
            out[n++] = f;
        }
        return out;
    }

    @Override
    Board copy() {
        return new FourRow(this);
    }

    @Override
    public int at(int place) {
        return b[place];
    }

    /** The place where a stone in this column comes to rest, or -1 if it is full. */
    public int rests(int col) {
        for (int y = 0; y < ROWS; y++) if (b[y * COLS + col] == 0) return y * COLS + col;
        return -1;
    }

    @Override
    public int[] moves() {
        if (row() != null) return new int[0];
        int[] out = new int[COLS];
        int n = 0;
        for (int c : ORDER) if (b[(ROWS - 1) * COLS + c] == 0) out[n++] = c;
        return Arrays.copyOf(out, n);
    }

    @Override
    public void make(int col) {
        b[rests(col)] = (byte) (turn == 0 ? 1 : -1);
        turn = 1 - turn;
        last = col;
    }

    @Override
    public String name(int m) {
        return "" + (char) ('a' + m);
    }

    /** The four places of the winner, or null. */
    public int[] row() {
        for (int[] f : FOURS) {
            int s = b[f[0]] + b[f[1]] + b[f[2]] + b[f[3]];
            if (s == 4 || s == -4) return f;
        }
        return null;
    }

    @Override
    public int result() {
        int[] r = row();
        if (r != null) return b[r[0]] > 0 ? 0 : 1;
        for (int x = 0; x < COLS; x++) if (b[(ROWS - 1) * COLS + x] == 0) return OPEN;
        return DRAW;
    }

    @Override
    int value() {
        int sum = 0;
        for (int[] f : FOURS) {
            int mine = 0, other = 0;
            for (int i : f) {
                if (b[i] > 0) mine++;
                else if (b[i] < 0) other++;
            }
            if (mine > 0 && other > 0) continue;
            sum += worth(mine) - worth(other);
        }
        return turn == 0 ? sum : -sum;
    }

    private static int worth(int n) {
        return n == 3 ? 40 : n == 2 ? 9 : n;
    }
}
