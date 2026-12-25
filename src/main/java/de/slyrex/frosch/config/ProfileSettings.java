package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.List;

/** Rules for switching by itself, and own keys. The profiles have their own file, see feature/Profiles. */
public final class ProfileSettings {
    /** Uses a profile, a look or an outfit as long as something is true. */
    public static final class Rule {
        /** Never changes, so that the mod knows which rule is on. */
        public String id = "";
        /** One of Profiles.When, and the server or world that goes with PLACE. */
        public String when = "", place = "";
        /** What it uses, for example "profile:k3x9a", see ui/pages/Actions. */
        public String use = "";
        public boolean on = true;
        /** Changes the textures too, which takes a moment to load. */
        public boolean textures;
    }

    /** One own key. */
    public static final class Key {
        /** Minecraft's name for it like "key.keyboard.g"; "" = none. */
        public String key = "";
        /** What has to be held with it: Hotkeys.CTRL + SHIFT + ALT. */
        public int held;
        /** What it does, see ui/pages/Actions. */
        public String action = "";
    }

    // ---------- Switching by itself ----------
    /** The first one that fits counts. */
    public List<Rule> rules = new ArrayList<>();
    public boolean automatic = true;
    /** What the player changes while a rule is on goes into the profile of the rule. */
    public boolean keepChanges = true;

    // ---------- Own keys ----------
    public List<Key> keys = new ArrayList<>();
    /** The key that opens the wheel, and what is on its places, starting at the top. */
    public Key wheel = new Key();
    public List<String> slices = new ArrayList<>();
    /** A small line above the hotbar says what a key did. */
    public boolean sayKeys = true;
}
