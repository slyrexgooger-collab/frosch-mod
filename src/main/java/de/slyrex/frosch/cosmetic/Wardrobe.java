package de.slyrex.frosch.cosmetic;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Everything there is to wear, sorted by where it goes. The classes that paint the things put them on the list. */
public final class Wardrobe {
    public enum Slot {
        HAT, FACE, WINGS, BUDDY, AURA, TRAIL, KILL
    }

    public interface Painter {
        /** t is the time in seconds; for a kill effect the time since the kill. */
        void paint(Brush b, float t, Motion m);
    }

    /** A painter that has to know how many seconds its trail stays. */
    interface Walker {
        void paint(Brush b, float t, Motion m, float life);
    }

    /** One of the kinds a thing comes in: its name, and two colors for the dot in the menu. */
    public record Style(String name, int color, int second) {
    }

    public static final class Thing {
        private final Slot slot;
        private final String id, title;
        private final float size;
        private final Painter painter;
        private final List<Style> styles = new ArrayList<>();
        private float moment = 0.3f, middle = 24;
        private boolean fresh;
        private String secret;

        private Thing(Slot slot, String id, String title, float size, Painter painter) {
            this.slot = slot;
            this.id = id;
            this.title = title;
            this.size = size;
            this.painter = painter;
        }

        /**
         * Adds a style. The first one is what everybody gets; the painter asks {@link Motion#style} or
         * {@link Motion#pick}. Without any style a thing looks always the same. New ones go to the end,
         * because their number is saved. At most 36.
         */
        Thing style(String name, int color) {
            return style(name, color, color);
        }

        Thing style(String name, int color, int second) {
            styles.add(new Style(name, color, second));
            return this;
        }

        /**
         * For finishers: the best moment, shown in the menu while it does not play, from 0 to 1; and which
         * height is in the middle of that picture (24 pixels fit the body, more is for things high up in the sky).
         */
        Thing moment(float part, float height) {
            moment = part;
            middle = height;
            return this;
        }

        Thing moment(float part) {
            return moment(part, 24);
        }

        /** Marks it as new in this version. */
        Thing fresh() {
            fresh = true;
            return this;
        }

        /** Only who has found this secret can wear it; see feature.Secrets. */
        Thing secret(String name) {
            secret = name;
            return this;
        }

        public boolean open() {
            return secret == null || found.test(secret);
        }

        public Slot slot() {
            return slot;
        }

        public String id() {
            return id;
        }

        public String title() {
            return title;
        }

        /** How far a hat stands above the head in pixels, how many seconds a trail stays, or how many a kill effect takes. */
        public float size() {
            return size;
        }

        Painter painter() {
            return painter;
        }

        /** Empty if there is only one. */
        public List<Style> styles() {
            return styles;
        }

        /** The best moment of a finisher in seconds. */
        public float moment() {
            return moment * size;
        }

        public float middle() {
            return middle;
        }

        public boolean isNew() {
            return fresh;
        }

        @Override
        public String toString() {
            return slot + " " + id;
        }
    }

    private static final Map<Slot, List<Thing>> ALL = new EnumMap<>(Slot.class);
    private static final Map<Slot, Map<String, Thing>> BY_ID = new EnumMap<>(Slot.class);

    static {
        for (Slot s : Slot.values()) {
            ALL.put(s, new ArrayList<>());
            BY_ID.put(s, new HashMap<>());
        }
        Crowns.list();
        Hats.list();
        Masks.list();
        Wings.list();
        Buddies.list();
        Spirits.list();
        Mobs.list();
        Auras.list();
        Trails.list();
        Kills.list();
        Finishers.list();
        Caps.list();
        Loads.list();
        Pals.list();
        Rides.list();
        Strolls.list();
        Showdowns.list();
        Treasures.list();
        Bananas.list();
        Outlaws.list();
    }

    /** Says whether the player knows a secret. The game sets it; the tools that only paint know all of them. */
    public static Predicate<String> found = name -> true;

    private Wardrobe() {
    }

    // ---------- for the lists of the painters ----------

    /** height: how far it stands above the head, in pixels. */
    static Thing hat(String id, String title, float height, Painter p) {
        return add(Slot.HAT, id, title, height, (b, t, m) -> p.paint(b.fit(m.hair), t, m));
    }

    static Thing face(String id, String title, Painter p) {
        return add(Slot.FACE, id, title, 0, (b, t, m) -> p.paint(b.fit(m.hair), t, m));
    }

    static Thing back(String id, String title, Painter p) {
        return add(Slot.WINGS, id, title, 0, p);
    }

    static Thing buddy(String id, String title, Painter p) {
        return add(Slot.BUDDY, id, title, 0, p);
    }

    static Thing aura(String id, String title, Painter p) {
        return add(Slot.AURA, id, title, 0, p);
    }

    static Thing trail(String id, String title, float seconds, Walker p) {
        return add(Slot.TRAIL, id, title, seconds, (b, t, m) -> p.paint(b, t, m, seconds));
    }

    static Thing kill(String id, String title, float seconds, Painter p) {
        return add(Slot.KILL, id, title, seconds, p);
    }

    private static Thing add(Slot slot, String id, String title, float size, Painter painter) {
        Thing thing = new Thing(slot, id, title, size, painter);
        ALL.get(slot).add(thing);
        BY_ID.get(slot).put(id, thing);
        return thing;
    }

    // ---------- for everybody ----------

    /** All that this player can wear. */
    public static List<Thing> all(Slot slot) {
        return ALL.get(slot).stream().filter(Thing::open).toList();
    }

    /** Null for nothing, or if this version does not know it. */
    public static Thing get(Slot slot, String id) {
        return BY_ID.get(slot).get(id);
    }
}
