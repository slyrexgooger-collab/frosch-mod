package de.slyrex.frosch.config;

/** Which statistics and tasks are shown. The numbers themselves are in their own file. */
public final class ProgressSettings {
    /** Counts what the player does. Without it there are no tasks either. */
    public boolean counts = true;
    /** Daily tasks and badges. */
    public boolean tasks = true;
    /** A notification when a task or a badge is done. */
    public boolean tells = true;
    /** The goal whose name the player wears as a title, "" for none. */
    public String title = "";
    /** What the chart of the statistics shows (the name of a Stat), and for how many days. */
    public String chart = "TIME";
    public int chartDays = 14;
    /** The own name is on the card with the statistics. */
    public boolean cardName = true;
}
