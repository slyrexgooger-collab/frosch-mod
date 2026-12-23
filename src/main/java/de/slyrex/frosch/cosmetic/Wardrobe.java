package de.slyrex.frosch.cosmetic;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Everything there is to wear, sorted by where it goes. */
public final class Wardrobe {
    public enum Slot {
        HAT, WINGS, BUDDY, AURA, KILL
    }

    public interface Painter {
        /** t is the time in seconds; for a kill effect the time since the kill. */
        void paint(Brush b, float t, Motion m);
    }

    /** size: how far a hat stands above the head in pixels, or how many seconds a kill effect takes. */
    public record Thing(Slot slot, String id, String title, float size, Painter painter) {
    }

    private static final Map<Slot, List<Thing>> ALL = new EnumMap<>(Slot.class);
    private static final Map<Slot, Map<String, Thing>> BY_ID = new EnumMap<>(Slot.class);

    static {
        for (Slot s : Slot.values()) {
            ALL.put(s, new ArrayList<>());
            BY_ID.put(s, new HashMap<>());
        }
        add(Slot.HAT, "gold", "Gold crown", 6, Hats::gold);
        add(Slot.HAT, "diamond", "Diamond crown", 7.5f, Hats::diamond);
        add(Slot.HAT, "fire", "Fire crown", 9, (b, t, m) -> Hats.flames(b, t, m, Hats.FIRE));
        add(Slot.HAT, "soulfire", "Soul fire crown", 9, (b, t, m) -> Hats.flames(b, t, m, Hats.SOUL));
        add(Slot.HAT, "ice", "Ice crown", 6, Hats::ice);
        add(Slot.HAT, "void", "Void crown", 8, Hats::void_);
        add(Slot.HAT, "frogking", "Frog king", 9, Hats::frogKing);
        add(Slot.HAT, "halo", "Halo", 5, Hats::halo);
        add(Slot.HAT, "horns", "Demon horns", 12, Hats::horns);
        add(Slot.HAT, "samurai", "Samurai helmet", 9.5f, Hats::samurai);
        add(Slot.HAT, "ronin", "Ronin hat", 5, Hats::ronin);
        add(Slot.HAT, "wizard", "Wizard hat", 12, Hats::wizard);
        add(Slot.HAT, "tophat", "Magic top hat", 12, Hats::topHat);
        add(Slot.HAT, "santa", "Santa hat", 11, Hats::santa);
        add(Slot.HAT, "antlers", "Reindeer", 10.5f, Hats::antlers);
        add(Slot.HAT, "cat", "Cat ears", 5, Hats::cat);
        add(Slot.HAT, "headphones", "Headphones", 3, Hats::phones);
        add(Slot.HAT, "flowers", "Flower crown", 5, Hats::flowers);
        add(Slot.HAT, "propeller", "Propeller cap", 5, Hats::propeller);
        add(Slot.HAT, "space", "Space helmet", 4.5f, Hats::space);
        add(Slot.HAT, "storm", "Storm cloud", 11, Hats::storm);
        add(Slot.HAT, "ufo", "UFO", 14.5f, Hats::ufo);
        add(Slot.WINGS, "angel", "Angel", 0, Wings::angel);
        add(Slot.WINGS, "raven", "Raven", 0, Wings::raven);
        add(Slot.WINGS, "dragon", "Dragon", 0, Wings::red);
        add(Slot.WINGS, "ender", "Ender dragon", 0, Wings::ender);
        add(Slot.WINGS, "swamp", "Swamp dragon", 0, Wings::swamp);
        add(Slot.WINGS, "phoenix", "Phoenix", 0, Wings::phoenix);
        add(Slot.WINGS, "galaxy", "Galaxy", 0, Wings::galaxy);
        add(Slot.WINGS, "blades", "Blades", 0, Wings::blades);
        add(Slot.WINGS, "neon", "Neon", 0, Wings::neon);
        add(Slot.WINGS, "ice", "Ice", 0, Wings::ice);
        add(Slot.WINGS, "butterfly", "Butterfly", 0, Wings::butterfly);
        add(Slot.WINGS, "fairy", "Fairy", 0, Wings::fairy);
        add(Slot.WINGS, "leaves", "Leaves", 0, Wings::leaves);
        add(Slot.WINGS, "jetpack", "Jetpack", 0, Wings::jet);
        add(Slot.BUDDY, "frog", "Frog on a lily pad", 0, Buddies::frog);
        add(Slot.BUDDY, "dragon", "Baby dragon", 0, Buddies::dragon);
        add(Slot.BUDDY, "ghost", "Ghost", 0, Buddies::ghost);
        add(Slot.BUDDY, "slime", "Slime", 0, Buddies::slime);
        add(Slot.BUDDY, "bat", "Bat", 0, Buddies::bat);
        add(Slot.BUDDY, "bee", "Bee", 0, Buddies::bee);
        add(Slot.BUDDY, "axolotl", "Axolotl", 0, Buddies::axolotl);
        add(Slot.BUDDY, "penguin", "Penguin", 0, Buddies::penguin);
        add(Slot.BUDDY, "cat", "Cat on a cloud", 0, Buddies::cat);
        add(Slot.BUDDY, "duck", "Cool duck", 0, Buddies::duck);
        add(Slot.BUDDY, "capybara", "Capybara", 0, Buddies::capybara);
        add(Slot.BUDDY, "jellyfish", "Jellyfish", 0, Buddies::jelly);
        add(Slot.BUDDY, "star", "Star", 0, Buddies::star);
        add(Slot.BUDDY, "ufo", "UFO", 0, Buddies::ufo);
        add(Slot.BUDDY, "crystal", "End crystal", 0, Buddies::crystal);
        add(Slot.BUDDY, "snowman", "Snowman", 0, Buddies::snowman);
        add(Slot.AURA, "magic", "Magic circle", 0, Auras::magic);
        add(Slot.AURA, "frogs", "Frog party", 0, Auras::party);
        add(Slot.AURA, "dragon", "Dragon spirit", 0, Auras::spirit);
        add(Slot.AURA, "inferno", "Inferno", 0, (b, t, m) -> Auras.inferno(b, t, m, Hats.FIRE));
        add(Slot.AURA, "soulfire", "Soul fire", 0, (b, t, m) -> Auras.inferno(b, t, m, Hats.SOUL));
        add(Slot.AURA, "thunder", "Thunder", 0, Auras::thunder);
        add(Slot.AURA, "swords", "Circling swords", 0, Auras::swords);
        add(Slot.AURA, "rings", "Gyro rings", 0, Auras::rings);
        add(Slot.AURA, "planets", "Planets", 0, Auras::planets);
        add(Slot.AURA, "blackhole", "Black hole", 0, Auras::hole);
        add(Slot.AURA, "disco", "Disco", 0, Auras::disco);
        add(Slot.AURA, "matrix", "Matrix", 0, Auras::matrix);
        add(Slot.AURA, "money", "Gold rain", 0, Auras::money);
        add(Slot.AURA, "hearts", "Hearts", 0, Auras::hearts);
        add(Slot.AURA, "sakura", "Cherry wind", 0, Auras::sakura);
        add(Slot.AURA, "winter", "Winter", 0, Auras::winter);
        add(Slot.AURA, "fireflies", "Fireflies", 0, Auras::fireflies);
        add(Slot.KILL, "stomp", "Giant frog", 2.6f, Kills::stomp);
        add(Slot.KILL, "slash", "Samurai cut", 1.65f, Kills::slash);
        add(Slot.KILL, "lightning", "Lightning", 1.9f, Kills::lightning);
        add(Slot.KILL, "blades", "Falling swords", 2.9f, Kills::blades);
        add(Slot.KILL, "dragon", "Dragon", 3.1f, Kills::dragon);
        add(Slot.KILL, "blackhole", "Black hole", 3, Kills::hole);
        add(Slot.KILL, "meteor", "Meteor", 2.4f, Kills::meteor);
        add(Slot.KILL, "ufo", "UFO kidnapping", 3.6f, Kills::ufo);
        add(Slot.KILL, "angel", "Off to heaven", 3.2f, Kills::angel);
        add(Slot.KILL, "tornado", "Tornado", 3, Kills::tornado);
        add(Slot.KILL, "ice", "Frozen", 2.5f, Kills::ice);
        add(Slot.KILL, "grave", "Grave", 4, Kills::grave);
        add(Slot.KILL, "firework", "Frog firework", 3, Kills::firework);
        add(Slot.KILL, "jackpot", "Jackpot", 3, Kills::jackpot);
        add(Slot.KILL, "frogs", "Frog rain", 3.3f, Kills::frogs);
        add(Slot.KILL, "confetti", "Confetti", 2.8f, Kills::confetti);
    }

    private Wardrobe() {
    }

    private static void add(Slot slot, String id, String title, float size, Painter painter) {
        Thing thing = new Thing(slot, id, title, size, slot == Slot.HAT ? (b, t, m) -> painter.paint(b.fit(m.hair), t, m) : painter);
        ALL.get(slot).add(thing);
        BY_ID.get(slot).put(id, thing);
    }

    public static List<Thing> all(Slot slot) {
        return ALL.get(slot);
    }

    /** Null for nothing, or if this version does not know it. */
    public static Thing get(Slot slot, String id) {
        return BY_ID.get(slot).get(id);
    }
}
