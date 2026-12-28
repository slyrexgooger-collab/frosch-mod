package de.slyrex.frosch.phone.duel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Chess with all rules: castling, en passant, promotion, stalemate, repetition, fifty moves and too few pieces. Place 0 is a1, 7 is h1, 63 is h8. */
public final class Chess extends Board {
    public static final int PAWN = 1, KNIGHT = 2, BISHOP = 3, ROOK = 4, QUEEN = 5, KING = 6;
    private static final int[] WORTH = {0, 100, 320, 330, 500, 900, 20000};
    private static final int[][] JUMPS = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}};
    private static final int[][] LINES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final String LETTERS = " pnbrqk";
    /** How good a place is for each piece, from the last rank down to the first one of the player. */
    private static final int[][] PLACES = {null,
            {0, 0, 0, 0, 0, 0, 0, 0, 50, 50, 50, 50, 50, 50, 50, 50, 10, 10, 20, 30, 30, 20, 10, 10, 5, 5, 10, 25, 25, 10, 5, 5, 0, 0, 0, 20, 20, 0, 0, 0, 5, -5, -10, 0, 0, -10, -5, 5, 5, 10, 10, -20, -20, 10, 10, 5, 0, 0, 0, 0, 0, 0, 0, 0},
            {-50, -40, -30, -30, -30, -30, -40, -50, -40, -20, 0, 0, 0, 0, -20, -40, -30, 0, 10, 15, 15, 10, 0, -30, -30, 5, 15, 20, 20, 15, 5, -30, -30, 0, 15, 20, 20, 15, 0, -30, -30, 5, 10, 15, 15, 10, 5, -30, -40, -20, 0, 5, 5, 0, -20, -40, -50, -40, -30, -30, -30, -30, -40, -50},
            {-20, -10, -10, -10, -10, -10, -10, -20, -10, 0, 0, 0, 0, 0, 0, -10, -10, 0, 5, 10, 10, 5, 0, -10, -10, 5, 5, 10, 10, 5, 5, -10, -10, 0, 10, 10, 10, 10, 0, -10, -10, 10, 10, 10, 10, 10, 10, -10, -10, 5, 0, 0, 0, 0, 5, -10, -20, -10, -10, -10, -10, -10, -10, -20},
            {0, 0, 0, 0, 0, 0, 0, 0, 5, 10, 10, 10, 10, 10, 10, 5, -5, 0, 0, 0, 0, 0, 0, -5, -5, 0, 0, 0, 0, 0, 0, -5, -5, 0, 0, 0, 0, 0, 0, -5, -5, 0, 0, 0, 0, 0, 0, -5, -5, 0, 0, 0, 0, 0, 0, -5, 0, 0, 0, 5, 5, 0, 0, 0},
            {-20, -10, -10, -5, -5, -10, -10, -20, -10, 0, 0, 0, 0, 0, 0, -10, -10, 0, 5, 5, 5, 5, 0, -10, -5, 0, 5, 5, 5, 5, 0, -5, 0, 0, 5, 5, 5, 5, 0, -5, -10, 5, 5, 5, 5, 5, 0, -10, -10, 0, 5, 0, 0, 0, 0, -10, -20, -10, -10, -5, -5, -10, -10, -20},
            {-30, -40, -40, -50, -50, -40, -40, -30, -30, -40, -40, -50, -50, -40, -40, -30, -30, -40, -40, -50, -50, -40, -40, -30, -30, -40, -40, -50, -50, -40, -40, -30, -20, -30, -30, -40, -40, -30, -30, -20, -10, -20, -20, -20, -20, -20, -20, -10, 20, 20, 0, 0, 0, 0, 20, 20, 20, 30, 10, 0, 0, 10, 30, 20}};
    private static final int[] KING_LATE = {-50, -40, -30, -20, -20, -30, -40, -50, -30, -20, -10, 0, 0, -10, -20, -30, -30, -10, 20, 30, 30, 20, -10, -30, -30, -10, 30, 40, 40, 30, -10, -30, -30, -10, 30, 40, 40, 30, -10, -30, -30, -10, 20, 30, 30, 20, -10, -30, -30, -30, 0, 0, 0, 0, -30, -30, -50, -30, -30, -30, -30, -30, -30, -50};

    private final byte[] b;
    /** Who may still castle: 1 and 2 for the first player (short, long), 4 and 8 for the other one. */
    private int castle = 15;
    /** The place a pawn has just jumped over, or -1. */
    private int jumped = -1;
    /** Half moves since a pawn moved or a piece was taken. */
    private int quiet;
    /** How often each position was there. Not kept while the buddy thinks ahead. */
    private Map<String, Integer> seen = new HashMap<>();
    private int[] allowed;

    public Chess() {
        b = new byte[64];
        int[] row = {ROOK, KNIGHT, BISHOP, QUEEN, KING, BISHOP, KNIGHT, ROOK};
        for (int i = 0; i < 8; i++) {
            b[i] = (byte) row[i];
            b[8 + i] = PAWN;
            b[48 + i] = -PAWN;
            b[56 + i] = (byte) -row[i];
        }
        seen.put(key(), 1);
    }

    private Chess(Chess o) {
        b = o.b.clone();
        castle = o.castle;
        jumped = o.jumped;
        quiet = o.quiet;
        turn = o.turn;
        last = o.last;
        seen = null;
    }

    /** Reads a position in the usual notation, for tests. */
    static Chess position(String fen) {
        Chess c = new Chess();
        String[] p = fen.split(" ");
        Arrays.fill(c.b, (byte) 0);
        int at = 56;
        for (char ch : p[0].toCharArray()) {
            if (ch == '/') at -= 16;
            else if (Character.isDigit(ch)) at += ch - '0';
            else c.b[at++] = (byte) (LETTERS.indexOf(Character.toLowerCase(ch)) * (Character.isUpperCase(ch) ? 1 : -1));
        }
        c.turn = p[1].equals("w") ? 0 : 1;
        c.castle = (p[2].contains("K") ? 1 : 0) | (p[2].contains("Q") ? 2 : 0) | (p[2].contains("k") ? 4 : 0) | (p[2].contains("q") ? 8 : 0);
        c.jumped = p[3].equals("-") ? -1 : p[3].charAt(0) - 'a' + 8 * (p[3].charAt(1) - '1');
        c.seen.clear();
        c.seen.put(c.key(), 1);
        return c;
    }

    @Override
    Board copy() {
        return new Chess(this);
    }

    @Override
    public int at(int place) {
        return b[place];
    }

    public static int from(int move) {
        return move & 63;
    }

    public static int to(int move) {
        return move >> 6 & 63;
    }

    /** The piece a pawn becomes, or 0. */
    public static int becomes(int move) {
        return move >> 12;
    }

    @Override
    public String name(int m) {
        return square(from(m) & 7, from(m) >> 3) + square(to(m) & 7, to(m) >> 3) + (becomes(m) == 0 ? "" : LETTERS.charAt(becomes(m)));
    }

    // ---------- moves ----------

    @Override
    public int[] moves() {
        if (allowed != null) return allowed;
        int[] all = new int[256];
        int n = all(all), keep = 0;
        for (int i = 0; i < n; i++) {
            Chess c = new Chess(this);
            c.set(all[i]);
            if (!c.hit(c.king(turn), 1 - turn)) all[keep++] = all[i];
        }
        return allowed = Arrays.copyOf(all, keep);
    }

    /** All moves of the pieces, also those that leave the own king in danger. */
    private int all(int[] out) {
        int n = 0, side = turn == 0 ? 1 : -1;
        for (int at = 0; at < 64; at++) {
            int p = b[at] * side, x = at & 7, y = at >> 3;
            if (p <= 0) continue;
            if (p == PAWN) {
                int up = at + 8 * side;
                if (b[up] == 0) {
                    n = pawn(out, n, at, up);
                    if (y == (turn == 0 ? 1 : 6) && b[up + 8 * side] == 0) out[n++] = at | up + 8 * side << 6;
                }
                for (int d = -1; d <= 1; d += 2) if (x + d >= 0 && x + d < 8 && (b[up + d] * side < 0 || up + d == jumped)) n = pawn(out, n, at, up + d);
            } else if (p == KNIGHT) {
                for (int[] j : JUMPS) {
                    int tx = x + j[0], ty = y + j[1];
                    if ((tx | ty) >= 0 && tx < 8 && ty < 8 && b[ty * 8 + tx] * side <= 0) out[n++] = at | ty * 8 + tx << 6;
                }
            } else {
                for (int i = p == BISHOP ? 4 : 0; i < (p == ROOK ? 4 : 8); i++) {
                    int tx = x + LINES[i][0], ty = y + LINES[i][1];
                    while ((tx | ty) >= 0 && tx < 8 && ty < 8) {
                        int there = b[ty * 8 + tx] * side;
                        if (there > 0) break;
                        out[n++] = at | ty * 8 + tx << 6;
                        if (there < 0 || p == KING) break;
                        tx += LINES[i][0];
                        ty += LINES[i][1];
                    }
                }
                if (p == KING && !hit(at, 1 - turn)) {
                    int right = turn == 0 ? castle : castle >> 2;
                    if ((right & 1) != 0 && b[at + 1] == 0 && b[at + 2] == 0 && !hit(at + 1, 1 - turn)) out[n++] = at | at + 2 << 6;
                    if ((right & 2) != 0 && b[at - 1] == 0 && b[at - 2] == 0 && b[at - 3] == 0 && !hit(at - 1, 1 - turn)) out[n++] = at | at - 2 << 6;
                }
            }
        }
        return n;
    }

    private static int pawn(int[] out, int n, int from, int to) {
        if (to >= 8 && to < 56) out[n++] = from | to << 6;
        else for (int p = QUEEN; p >= KNIGHT; p--) out[n++] = from | to << 6 | p << 12;
        return n;
    }

    private int king(int who) {
        int k = who == 0 ? KING : -KING;
        for (int i = 0; i < 64; i++) if (b[i] == k) return i;
        return -1;
    }

    /** True if a piece of this player could take something on the place. */
    private boolean hit(int at, int by) {
        if (at < 0) return true;
        int side = by == 0 ? 1 : -1, x = at & 7, y = at >> 3;
        for (int d = -1; d <= 1; d += 2) if (y - side >= 0 && y - side < 8 && x + d >= 0 && x + d < 8 && b[(y - side) * 8 + x + d] == PAWN * side) return true;
        for (int[] j : JUMPS) {
            int tx = x + j[0], ty = y + j[1];
            if ((tx | ty) >= 0 && tx < 8 && ty < 8 && b[ty * 8 + tx] == KNIGHT * side) return true;
        }
        for (int i = 0; i < 8; i++) {
            int tx = x + LINES[i][0], ty = y + LINES[i][1], far = 1;
            while ((tx | ty) >= 0 && tx < 8 && ty < 8) {
                int p = b[ty * 8 + tx] * side;
                if (p == QUEEN || p == (i < 4 ? ROOK : BISHOP) || p == KING && far == 1) return true;
                if (p != 0) break;
                tx += LINES[i][0];
                ty += LINES[i][1];
                far++;
            }
        }
        return false;
    }

    /** The king that stands in check, or -1. */
    public int check() {
        int k = king(turn);
        return hit(k, 1 - turn) ? k : -1;
    }

    /** Moves the pieces without asking whether it is allowed. */
    private void set(int m) {
        int from = from(m), to = to(m), p = b[from], kind = Math.abs(p), side = p > 0 ? 1 : -1;
        quiet = kind == PAWN || b[to] != 0 ? 0 : quiet + 1;
        if (kind == PAWN && to == jumped) b[to - 8 * side] = 0;
        jumped = kind == PAWN && Math.abs(to - from) == 16 ? (from + to) / 2 : -1;
        if (kind == KING && Math.abs(to - from) == 2) {
            boolean small = to > from;
            b[small ? to + 1 : to - 2] = 0;
            b[small ? to - 1 : to + 1] = (byte) (ROOK * side);
        }
        b[to] = (byte) (becomes(m) == 0 ? p : becomes(m) * side);
        b[from] = 0;
        // a king or a rook that moved, or a rook that was taken, cannot castle anymore
        castle &= ~(lost(from) | lost(to));
        turn = 1 - turn;
        last = m;
        allowed = null;
    }

    private static int lost(int at) {
        return switch (at) {
            case 0 -> 2;
            case 4 -> 3;
            case 7 -> 1;
            case 56 -> 8;
            case 60 -> 12;
            case 63 -> 4;
            default -> 0;
        };
    }

    @Override
    public void make(int m) {
        set(m);
        if (seen != null) seen.merge(key(), 1, Integer::sum);
    }

    /** The same place with the same rights is the same position. */
    private String key() {
        return new String(b, java.nio.charset.StandardCharsets.ISO_8859_1) + turn + castle + "," + jumped;
    }

    // ---------- the end ----------

    @Override
    public int result() {
        if (moves().length == 0) return check() >= 0 ? 1 - turn : DRAW;
        if (quiet >= 100 || few()) return DRAW;
        return seen != null && seen.getOrDefault(key(), 0) >= 3 ? DRAW : OPEN;
    }

    /** Why it is a draw, for the player. */
    public String why() {
        if (moves().length == 0) return check() >= 0 ? "Checkmate" : "Stalemate";
        return few() ? "Too few pieces" : quiet >= 100 ? "50 moves without a capture" : "The same position three times";
    }

    /** Nobody can win with only a bishop or a knight. */
    private boolean few() {
        int light = 0;
        for (byte p : b) {
            int k = Math.abs(p);
            if (k == PAWN || k == ROOK || k == QUEEN) return false;
            if (k == KNIGHT || k == BISHOP) light++;
        }
        return light <= 1;
    }

    // ---------- for the buddy ----------

    @Override
    int value() {
        int sum = 0, heavy = 0;
        for (byte p : b) if (Math.abs(p) > PAWN && Math.abs(p) < KING) heavy += WORTH[Math.abs(p)];
        for (int i = 0; i < 64; i++) {
            int p = b[i], k = Math.abs(p);
            if (p == 0) continue;
            int place = p > 0 ? (7 - (i >> 3)) * 8 + (i & 7) : i, v = WORTH[k] + (k == KING && heavy < 2600 ? KING_LATE[place] : PLACES[k][place]);
            sum += p > 0 ? v : -v;
        }
        return turn == 0 ? sum : -sum;
    }

    @Override
    int weight(int m) {
        int taken = Math.abs(b[to(m)]), more = becomes(m) == 0 ? 0 : WORTH[becomes(m)];
        if (taken == 0) return Math.abs(b[from(m)]) == PAWN && to(m) == jumped ? WORTH[PAWN] : more;
        return more + WORTH[taken] * 10 - WORTH[Math.abs(b[from(m)])] / 100 + 1;
    }
}
