package de.slyrex.frosch.config;

import java.util.List;

/** What is on the start page and where. */
public final class HomeSettings {
    /** One part of the start page. Its place comes from the order of the list. */
    public static final class Tile {
        /** Which part it is, see HomeWidget. */
        public String id = "";
        /** How many of the four columns it is wide, and how many rows it is high. */
        public int cols = 1, rows = 1;

        public Tile() {
        }

        public Tile(String id, int cols, int rows) {
            this.id = id;
            this.cols = cols;
            this.rows = rows;
        }

        public Tile copy() {
            return new Tile(id, cols, rows);
        }
    }

    /** From the top left to the bottom right; null until the player changes something. */
    public List<Tile> tiles;
    /** The picture behind the figure, see HomeScenes; "world" = like the place where the player is. */
    public String scene = "night";
    /** What the figure does, see HomePose. */
    public String pose = "stand";
    /** How many tips the player has skipped. */
    public int tips;
}
