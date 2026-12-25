package de.slyrex.frosch.config;

/** How much the cosmetics and effects may cost. What the numbers mean is written in feature/Performance. */
public final class PerformanceSettings {
    /** 0 automatic, 1 beautiful, 2 fast, 3 own limits. */
    public int mode;
    /** The own limits. */
    public int everything = 8, some = 24, distance = 56, rate = 60;
    /** Show the buddies of others. */
    public boolean buddies = true;
    /** No auras and trails while the player fights with somebody. */
    public boolean calmFights;
}
