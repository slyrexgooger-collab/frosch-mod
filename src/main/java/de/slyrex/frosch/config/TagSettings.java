package de.slyrex.frosch.config;

/** The name above the own head, see the page "Nametags". The words are ids of cosmetic.Tag and cosmetic.TagArt. */
public final class TagSettings {
    /** The own name has a look at all. */
    public boolean on = true;
    /** The player sees the own name too, when the camera is behind or in front of them. */
    public boolean own = true;
    /** The others with the mod get the look over the phone server, and the player sees theirs. */
    public boolean share = true, others = true;
    /** No names at all, for pictures and films. */
    public boolean none = false;
    /** Size of the names on this screen, in percent. */
    public int size = 100;

    public String plate = "soft";
    /** One of Tag.MODES. */
    public int mode = 1;
    public int first = 0x4ADE80, second = 0x5EEAD4;
    public String icon = "frog", title = "";
    public boolean bold = false, shadow = true;
}
