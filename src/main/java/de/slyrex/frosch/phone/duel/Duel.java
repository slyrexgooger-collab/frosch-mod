package de.slyrex.frosch.phone.duel;

/** The rules of a game for two. A move is a short word, the way it travels to the other player. */
public abstract class Duel {
    /** Results: nobody has won yet, or nobody will. Otherwise the player who won, 0 or 1. */
    public static final int OPEN = -1, DRAW = 2;

    /** Who is next: 0 began the game, 1 is the other one. */
    public int turn;

    /** Makes a move of the player who is next. False if the rules do not allow it, then nothing happens. */
    public abstract boolean play(String move);

    public abstract int result();

    public static Duel of(String kind) {
        return switch (kind) {
            case "chess" -> new Chess();
            case "checkers" -> new Checkers();
            case "four" -> new FourRow();
            case "reversi" -> new Reversi();
            case "tictac" -> new TicTac();
            case "sea" -> new Sea();
            default -> null;
        };
    }
}
