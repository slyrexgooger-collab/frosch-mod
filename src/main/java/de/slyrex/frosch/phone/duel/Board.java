package de.slyrex.frosch.phone.duel;

/** A game in which both see everything. Moves are numbers here, so that the buddy can think ahead quickly. */
public abstract class Board extends Duel {
    /** The last move, or -1. */
    public int last = -1;

    /** Everything that is allowed now. Empty only when the game is over. */
    public abstract int[] moves();

    /** Makes a move out of {@link #moves}. */
    public abstract void make(int move);

    public abstract String name(int move);

    /** What stands on a place: 0 = nothing, above 0 = the first player, below 0 = the other one. */
    public abstract int at(int place);

    abstract Board copy();

    /** How good it looks for the player who is next. */
    abstract int value();

    /** Moves that change a lot are looked at one step further, and first. 0 = a quiet move. */
    int weight(int move) {
        return 0;
    }

    @Override
    public boolean play(String move) {
        for (int m : moves()) {
            if (!name(m).equals(move)) continue;
            make(m);
            return true;
        }
        return false;
    }

    static String square(int file, int rank) {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }
}
