package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Names, levels and wishes of the buddies. */
public final class PetSettings {
    /** The life with one kind of buddy. */
    public static final class Pal {
        /** "" until the player gives it one. */
        public String name = "";
        public int xp, minutes, meals, strokes;
        /** When you met, when it last ate and when you were last together, in milliseconds. 0 = not yet. */
        public long met, ate, seen;
        /** How happy it is, 0 to 100. */
        public float joy = 50;
    }

    /** One line of the diary. */
    public static final class Note {
        public long at;
        /** Name of the picture in front of it, and the kind of buddy it is about. */
        public String icon = "", pal = "", text = "";
        /** How often it happened in a row. */
        public int times = 1;
    }

    /** All buddies the player has met, by their id in the wardrobe. */
    public Map<String, Pal> pals = new LinkedHashMap<>();
    /** The newest one first. */
    public List<Note> diary = new ArrayList<>();
    /** Food for the buddies. */
    public int flies = 6;
    /** The flies that wait at the pond are counted from here, in milliseconds. */
    public long fliesFrom;

    /** Buddies show what they feel; the own one grows with its level. */
    public boolean feels = true, grows = true;
    /** The buddy on the screen talks, and shows its name and level. */
    public boolean hudTalks = true, hudName = false;
}
