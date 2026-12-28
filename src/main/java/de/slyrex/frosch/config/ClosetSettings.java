package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.List;

/** Saved outfits and favorites of the wardrobe. */
public final class ClosetSettings {
    /** One saved outfit. */
    public static final class Saved {
        public String name = "";
        /** Everything that is worn, see Outfit.text(). */
        public String look = "";
        /** The cape, if it is an own picture; "" for the capes of the mod. */
        public String cape = "";
    }

    public List<Saved> outfits = new ArrayList<>();
    /** Things with a star, for example "HAT gold". */
    public List<String> favorites = new ArrayList<>();
    /** New things the player already had on; they lose their mark. */
    public List<String> worn = new ArrayList<>();
    /** Places the dice leave alone, for example "BUDDY". */
    public List<String> locked = new ArrayList<>();
    /** Places whose list was already opened in this version, so there is nothing new to point at. */
    public List<String> seenIn5 = new ArrayList<>();
    /** The figure stands in the sun and not under the moon. */
    public boolean day;
}
