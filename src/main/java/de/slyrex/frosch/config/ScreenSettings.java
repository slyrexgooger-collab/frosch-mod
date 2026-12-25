package de.slyrex.frosch.config;

/** Color, film look and decoration over the whole game picture. Everything is off until the player wants it. */
public final class ScreenSettings {
    /** 0 = no tint, the last one takes the own color. The strength is in percent. */
    public int tint = 0, tintColor = 0xFFA640, tintStrength = 12;
    /** Dark corners and film grain in percent, height of one film bar in percent of the screen; 0 = off. */
    public int vignette = 0, grain = 0, bars = 0;
    /** 0 = none, 1 = pixel, 2 = rounded. */
    public int frame = 0, frameColor = 0xE8E2D4;
    /** 0 = nothing falls, 1 = petals, 2 = snow, and how much of it in percent. */
    public int falling = 0, amount = 50;
    public boolean lowHealth = false, rain = false;
}
