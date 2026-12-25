package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;

import java.util.List;

/**
 * How things are worn: the style of every thing, the sizes, and the place and the hat of the buddy.
 * It is kept as a short code of up to 13 signs, one for each of these, so that it fits into the look
 * the other players get. Zeros at the end are left out, so "" means that everything is normal.
 */
public record Fit(String code) {
    public static final Fit PLAIN = new Fit("");
    /** Percent. The first one is the normal size. */
    public static final int[] SIZES = {100, 60, 70, 80, 90, 110, 120, 130, 140, 150};
    public static final String[] PLACES = {"Left side", "Right side", "On the ground", "Flies around you", "On your head", "Behind you"};
    /** After one sign for each slot. */
    public static final int HAT_SIZE = 7, WINGS_SIZE = 8, BUDDY_SIZE = 9, BUDDY_PLACE = 10, NO_BONUS = 11, BUDDY_HAT = 12;
    static final int LENGTH = 13;
    /**
     * The hats for buddies: the ones that sit on a head and do not go around it. A look only holds the place
     * in this list, so nothing may ever be taken out or moved. One sign has room for 34 of them, and they are all used.
     */
    public static final List<String> BUDDY_HATS = List.of("gold", "royal", "diamond", "frogking", "flowers", "laurel", "halo", "fire", "ice", "void",
            "santa", "wizard", "tophat", "party", "propeller", "beanie", "chef", "cake", "mushroom", "nest", "pirate", "viking", "cowboy", "sombrero",
            "ronin", "jester", "bucket", "bunny", "cat", "antlers", "horns", "headphones", "rainbow", "storm");

    /** What others sent can be anything. */
    static Fit read(String code) {
        return code.length() > LENGTH || !code.matches("[0-9a-z]*") ? PLAIN : new Fit(code);
    }

    public int get(int what) {
        return what < code.length() ? Character.digit(code.charAt(what), 36) : 0;
    }

    /** The same with one value changed. */
    public Fit with(int what, int value) {
        StringBuilder s = new StringBuilder(code);
        while (s.length() <= what) s.append('0');
        s.setCharAt(what, Character.forDigit(Math.max(0, Math.min(35, value)), 36));
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '0') end--;
        return new Fit(s.substring(0, end));
    }

    public int style(Slot slot) {
        return get(slot.ordinal());
    }

    /** 1 is the normal size. what: HAT_SIZE, WINGS_SIZE or BUDDY_SIZE. */
    public float size(int what) {
        int i = get(what);
        return i < SIZES.length ? SIZES[i] / 100f : 1;
    }

    public int buddyPlace() {
        return get(BUDDY_PLACE) % PLACES.length;
    }

    /** The hat the buddy wears: 0 none, 1 the same as its owner, from 2 on one of {@link #BUDDY_HATS}. Null for none. */
    public Thing buddyHat(Thing own) {
        int i = get(BUDDY_HAT);
        return i == 0 ? null : i == 1 ? own : i - 2 < BUDDY_HATS.size() ? Wardrobe.get(Slot.HAT, BUDDY_HATS.get(i - 2)) : null;
    }

    /** The number of a size in percent. */
    public static int sizeNumber(int percent) {
        for (int i = 0; i < SIZES.length; i++) if (SIZES[i] == percent) return i;
        return 0;
    }
}
