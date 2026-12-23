package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;

/** What a player wears: the ids of the things, "" for nothing, and the theme color some of them take on. */
public record Outfit(String cape, String hat, String wings, String buddy, String aura, String kill, int color) {
    /** Your own things. */
    public static Outfit mine() {
        FroschConfig c = FroschConfig.get();
        // own pictures stay on this computer
        return new Outfit(c.capeEnabled && !c.cape.startsWith("own:") ? c.cape : "", c.hat, c.wings, c.buddy, c.aura, c.killEffect, c.accent & 0xFFFFFF);
    }

    public Thing thing(Slot slot) {
        return Wardrobe.get(slot, switch (slot) {
            case HAT -> hat;
            case WINGS -> wings;
            case BUDDY -> buddy;
            case AURA -> aura;
            case KILL -> kill;
        });
    }

    /** The same with one thing exchanged. */
    public Outfit with(Slot slot, String id) {
        return new Outfit(cape, slot == Slot.HAT ? id : hat, slot == Slot.WINGS ? id : wings, slot == Slot.BUDDY ? id : buddy,
                slot == Slot.AURA ? id : aura, slot == Slot.KILL ? id : kill, color);
    }

    /** Puts something on, "" takes it off. */
    public static void wear(Slot slot, String id) {
        FroschConfig c = FroschConfig.get();
        switch (slot) {
            case HAT -> c.hat = id;
            case WINGS -> c.wings = id;
            case BUDDY -> c.buddy = id;
            case AURA -> c.aura = id;
            case KILL -> c.killEffect = id;
        }
        FroschConfig.save();
    }

    public boolean isEmpty() {
        return (cape + hat + wings + buddy + aura + kill).isEmpty();
    }
}
