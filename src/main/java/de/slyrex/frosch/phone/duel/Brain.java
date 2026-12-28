package de.slyrex.frosch.phone.duel;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

/** Thinks ahead for the buddy. Takes up to two seconds, so it never runs in the thread of the game. */
public final class Brain {
    private static final int WIN = 1_000_000, FAR = 10_000_000;

    private final Random random = new Random();
    private long until;
    private int looked;
    private boolean late;

    private Brain() {
    }

    /** Looks for a good move in the background. level 0 is easy, 1 is normal and 2 is hard. */
    public static CompletableFuture<Integer> ask(Board g, int level) {
        // the copy is made here, because the game may go on in its own thread
        Board now = g.copy();
        return CompletableFuture.supplyAsync(() -> new Brain().think(now, level));
    }

    private static int depth(Board g, int level) {
        if (level == 0) return 1;
        boolean hard = level > 1;
        return switch (g) {
            case Chess c -> hard ? 5 : 2;
            case Checkers c -> hard ? 11 : 4;
            case FourRow f -> hard ? 10 : 4;
            case Reversi r -> hard ? 7 : 3;
            default -> 9;
        };
    }

    private int think(Board g, int level) {
        int[] all = g.moves();
        if (all.length == 1) return all[0];
        // an easy buddy often just plays something
        if (random.nextInt(100) < (level == 0 ? 30 : level == 1 && g instanceof TicTac ? 25 : 0)) return all[random.nextInt(all.length)];
        sort(g, all);
        int noise = level == 0 ? 50 : level == 1 ? 14 : 3, best = all[0];
        until = System.nanoTime() + (level > 1 ? 1_700_000_000L : 900_000_000L);
        for (int depth = 1; depth <= depth(g, level); depth++) {
            int top = -FAR, pick = all[0];
            for (int m : all) {
                Board next = g.copy();
                next.make(m);
                int v = -search(next, depth - 1, -FAR, noise - top);
                if (late) break;
                // about equally good moves take turns
                if (Math.abs(v) < WIN / 2) v += random.nextInt(noise + 1);
                if (v > top) {
                    top = v;
                    pick = m;
                }
            }
            if (late) break;
            best = pick;
            // the best move so far is looked at first the next time
            for (int i = 0; i < all.length; i++) if (all[i] == pick) {
                System.arraycopy(all, 0, all, 1, i);
                all[0] = pick;
                break;
            }
            if (Math.abs(top) > WIN / 2) break;
        }
        return best;
    }

    private static void sort(Board g, int[] all) {
        for (int i = 1; i < all.length; i++) {
            int m = all[i], w = g.weight(m), k = i;
            while (k > 0 && g.weight(all[k - 1]) < w) all[k] = all[--k];
            all[k] = m;
        }
    }

    private int search(Board g, int depth, int alpha, int beta) {
        if ((++looked & 255) == 0 && System.nanoTime() > until) late = true;
        if (late) return 0;
        int r = g.result();
        // a win soon is better than one later
        if (r != Duel.OPEN) return r == Duel.DRAW ? 0 : r == g.turn ? WIN + depth : -WIN - depth;
        if (depth <= 0) return calm(g, depth, alpha, beta);
        int[] all = g.moves().clone();
        sort(g, all);
        for (int m : all) {
            Board next = g.copy();
            next.make(m);
            int v = -search(next, depth - 1, -beta, -alpha);
            if (late) return 0;
            if (v >= beta) return v;
            if (v > alpha) alpha = v;
        }
        return alpha;
    }

    /** Never stops in the middle of taking pieces. */
    private int calm(Board g, int depth, int alpha, int beta) {
        boolean must = g instanceof Checkers && g.weight(g.moves()[0]) > 0;
        if (!must) {
            int v = g.value();
            if (v >= beta || depth < -5 || !(g instanceof Chess)) return v;
            if (v > alpha) alpha = v;
        }
        int[] all = g.moves().clone();
        sort(g, all);
        for (int m : all) {
            if (g.weight(m) <= 0) break;
            Board next = g.copy();
            next.make(m);
            int v = -search(next, depth - 1, -beta, -alpha);
            if (late) return 0;
            if (v >= beta) return v;
            if (v > alpha) alpha = v;
        }
        return alpha;
    }
}
