package de.slyrex.frosch.phone.duel;

import java.util.Arrays;

/** Reversi: whoever closes in a row of stones turns them over. A move is a place; who cannot move has to pass. */
public final class Reversi extends Board {
    public static final int PASS = 64;
    private static final int[][] WAYS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final int[] PLACES = {100, -20, 10, 5, 5, 10, -20, 100, -20, -50, -2, -2, -2, -2, -50, -20, 10, -2, 3, 2, 2, 3, -2, 10, 5, -2, 2, 1, 1, 2, -2, 5,
            5, -2, 2, 1, 1, 2, -2, 5, 10, -2, 3, 2, 2, 3, -2, 10, -20, -50, -2, -2, -2, -2, -50, -20, 100, -20, 10, 5, 5, 10, -20, 100};

    private final byte[] b;

    public Reversi() {
        b = new byte[64];
        b[28] = b[35] = 1;
        b[27] = b[36] = -1;
    }

    private Reversi(Reversi o) {
        b = o.b.clone();
        turn = o.turn;
        last = o.last;
    }

    @Override
    Board copy() {
        return new Reversi(this);
    }

    @Override
    public int at(int place) {
        return b[place];
    }

    /** The stones that a move turns over, as bits. 0 = not allowed. */
    public long turns(int at, int who) {
        if (b[at] != 0) return 0;
        int side = who == 0 ? 1 : -1, x = at & 7, y = at >> 3;
        long all = 0;
        for (int[] w : WAYS) {
            long row = 0;
            int tx = x + w[0], ty = y + w[1];
            while ((tx | ty) >= 0 && tx < 8 && ty < 8 && b[ty * 8 + tx] == -side) {
                row |= 1L << ty * 8 + tx;
                tx += w[0];
                ty += w[1];
            }
            if (row != 0 && (tx | ty) >= 0 && tx < 8 && ty < 8 && b[ty * 8 + tx] == side) all |= row;
        }
        return all;
    }

    private int[] places(int who) {
        int[] out = new int[64];
        int n = 0;
        for (int i = 0; i < 64; i++) if (turns(i, who) != 0) out[n++] = i;
        return Arrays.copyOf(out, n);
    }

    @Override
    public int[] moves() {
        int[] mine = places(turn);
        if (mine.length > 0) return mine;
        return places(1 - turn).length > 0 ? new int[]{PASS} : new int[0];
    }

    @Override
    public void make(int m) {
        if (m != PASS) {
            byte side = (byte) (turn == 0 ? 1 : -1);
            long all = turns(m, turn) | 1L << m;
            for (int i = 0; i < 64; i++) if ((all >> i & 1) != 0) b[i] = side;
        }
        turn = 1 - turn;
        last = m;
    }

    @Override
    public String name(int m) {
        return m == PASS ? "pass" : square(m & 7, m >> 3);
    }

    /** How many stones a player has. */
    public int count(int who) {
        int n = 0;
        for (byte p : b) if (p == (who == 0 ? 1 : -1)) n++;
        return n;
    }

    @Override
    public int result() {
        if (moves().length > 0) return OPEN;
        int a = count(0), o = count(1);
        return a == o ? DRAW : a > o ? 0 : 1;
    }

    @Override
    int value() {
        int sum = 0, stones = 0;
        for (int i = 0; i < 64; i++) {
            sum += b[i] * PLACES[i];
            stones += Math.abs(b[i]);
        }
        int free = places(0).length - places(1).length, more = count(0) - count(1);
        // at the start freedom counts, at the end only the stones do
        int v = stones > 54 ? sum / 2 + more * 12 : sum + free * 8;
        return turn == 0 ? v : -v;
    }

    @Override
    int weight(int m) {
        return m == 0 || m == 7 || m == 56 || m == 63 ? 500 : 0;
    }
}
