package de.slyrex.frosch.phone.duel;

/** Three in a row. */
public final class TicTac extends Board {
    private static final int[][] ROWS = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
    private final byte[] b;

    public TicTac() {
        b = new byte[9];
    }

    private TicTac(TicTac o) {
        b = o.b.clone();
        turn = o.turn;
        last = o.last;
    }

    @Override
    Board copy() {
        return new TicTac(this);
    }

    @Override
    public int at(int place) {
        return b[place];
    }

    @Override
    public int[] moves() {
        if (row() != null) return new int[0];
        int n = 0;
        int[] out = new int[9];
        for (int i = 0; i < 9; i++) if (b[i] == 0) out[n++] = i;
        return java.util.Arrays.copyOf(out, n);
    }

    @Override
    public void make(int m) {
        b[m] = (byte) (turn == 0 ? 1 : -1);
        turn = 1 - turn;
        last = m;
    }

    @Override
    public String name(int m) {
        return square(m % 3, m / 3);
    }

    /** The three places of the winner, or null. */
    public int[] row() {
        for (int[] r : ROWS) if (b[r[0]] != 0 && b[r[0]] == b[r[1]] && b[r[1]] == b[r[2]]) return r;
        return null;
    }

    @Override
    public int result() {
        int[] r = row();
        if (r != null) return b[r[0]] > 0 ? 0 : 1;
        return moves().length == 0 ? DRAW : OPEN;
    }

    @Override
    int value() {
        return 0;
    }
}
