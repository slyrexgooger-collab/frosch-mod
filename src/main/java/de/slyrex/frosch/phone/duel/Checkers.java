package de.slyrex.frosch.phone.duel;

import java.util.Arrays;

/**
 * Checkers on 8 x 8: men go forward, kings in all directions, both one step at a time. Who can jump has to jump, and goes
 * on as long as possible. A man that reaches the other side becomes a king and its move ends. Place 0 is a1.
 * A move is the place it begins (6 bits) and the directions after it (2 bits each, a 1 in front); jumps are negative.
 */
public final class Checkers extends Board {
    public static final int MAN = 1, KING = 2;
    private static final int[][] WAYS = {{-1, 1}, {1, 1}, {-1, -1}, {1, -1}};
    /** Nobody wins anymore when nothing was taken and no man moved for so many half moves. */
    private static final int QUIET = 80;

    private final byte[] b;
    private int quiet;
    private int[] allowed;

    public Checkers() {
        b = new byte[64];
        for (int i = 0; i < 64; i++) if (((i & 7) + (i >> 3)) % 2 == 0) b[i] = (byte) (i < 24 ? MAN : i >= 40 ? -MAN : 0);
    }

    private Checkers(Checkers o) {
        b = o.b.clone();
        quiet = o.quiet;
        turn = o.turn;
        last = o.last;
    }

    @Override
    Board copy() {
        return new Checkers(this);
    }

    @Override
    public int at(int place) {
        return b[place];
    }

    public static boolean jumps(int move) {
        return move < 0;
    }

    /** All places of a move, from the first to the last. */
    public static int[] path(int move) {
        int m = move & 0x7FFFFFFF, from = m & 63, ways = m >> 6, n = (31 - Integer.numberOfLeadingZeros(ways)) / 2, far = move < 0 ? 2 : 1;
        int[] out = new int[n + 1];
        out[0] = from;
        for (int i = 0; i < n; i++) {
            int[] w = WAYS[ways >> 2 * (n - 1 - i) & 3];
            out[i + 1] = out[i] + far * (w[0] + 8 * w[1]);
        }
        return out;
    }

    @Override
    public String name(int m) {
        StringBuilder s = new StringBuilder();
        for (int p : path(m)) s.append(square(p & 7, p >> 3));
        return s.toString();
    }

    @Override
    public int[] moves() {
        if (allowed != null) return allowed;
        int[] out = new int[512];
        int n = 0;
        int side = turn == 0 ? 1 : -1;
        for (int i = 0; i < 64; i++) if (b[i] * side > 0) n = jump(out, n, i, i, 1, 0, b[i]);
        if (n == 0) for (int i = 0; i < 64; i++) {
            if (b[i] * side <= 0) continue;
            for (int w = 0; w < 4; w++) if (goes(b[i], w)) {
                int t = step(i, w, 1);
                if (t >= 0 && b[t] == 0) out[n++] = i | (4 | w) << 6;
            }
        }
        return allowed = Arrays.copyOf(out, n);
    }

    private static boolean goes(int piece, int way) {
        return Math.abs(piece) == KING || WAYS[way][1] == piece;
    }

    private static int step(int at, int way, int far) {
        int x = (at & 7) + far * WAYS[way][0], y = (at >> 3) + far * WAYS[way][1];
        return x < 0 || y < 0 || x > 7 || y > 7 ? -1 : y * 8 + x;
    }

    /** Follows all rows of jumps of one piece. taken remembers the pieces that are gone already. */
    private int jump(int[] out, int n, int from, int at, int ways, long taken, int piece) {
        boolean more = false;
        // 12 jumps are the most that fit, and there are only 12 pieces to take
        for (int w = 0; w < 4; w++) {
            if (!goes(piece, w)) continue;
            int over = step(at, w, 1), to = step(at, w, 2);
            if (to < 0 || b[over] * piece >= 0 || (taken >> over & 1) != 0 || b[to] != 0 && to != from) continue;
            more = true;
            int next = ways << 2 | w;
            boolean crown = Math.abs(piece) == MAN && to >> 3 == (piece > 0 ? 7 : 0);
            if (n > 480) return n;
            if (crown) out[n++] = from | next << 6 | 0x80000000;
            else n = jump(out, n, from, to, next, taken | 1L << over, piece);
        }
        if (!more && ways > 1) out[n++] = from | ways << 6 | 0x80000000;
        return n;
    }

    @Override
    public void make(int m) {
        int[] p = path(m);
        byte piece = b[p[0]];
        b[p[0]] = 0;
        if (m < 0) for (int i = 1; i < p.length; i++) b[(p[i - 1] + p[i]) / 2] = 0;
        int to = p[p.length - 1];
        quiet = m < 0 || Math.abs(piece) == MAN ? 0 : quiet + 1;
        if (piece == MAN && to >= 56) piece = KING;
        if (piece == -MAN && to < 8) piece = -KING;
        b[to] = piece;
        turn = 1 - turn;
        last = m;
        allowed = null;
    }

    @Override
    public int result() {
        // who cannot move has lost
        return moves().length == 0 ? 1 - turn : quiet >= QUIET ? DRAW : OPEN;
    }

    @Override
    int value() {
        int sum = 0;
        for (int i = 0; i < 64; i++) {
            int p = b[i], y = i >> 3, x = i & 7;
            if (p == 0) continue;
            int up = p > 0 ? y : 7 - y, v = Math.abs(p) == KING ? 165 + (x > 1 && x < 6 && y > 1 && y < 6 ? 12 : 0) : 100 + up * 3 + (up == 0 ? 10 : 0) + (x > 1 && x < 6 ? 3 : 0);
            sum += p > 0 ? v : -v;
        }
        return turn == 0 ? sum : -sum;
    }

    @Override
    int weight(int m) {
        return m < 0 ? 100 * (path(m).length - 1) : 0;
    }
}
