package de.slyrex.frosch.cosmetic;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Everything there is to wear, sorted by where it goes. */
public final class Wardrobe {
    public enum Slot {
        HAT, FACE, WINGS, BUDDY, AURA, TRAIL, KILL
    }

    public interface Painter {
        /** t is the time in seconds; for a kill effect the time since the kill. */
        void paint(Brush b, float t, Motion m);
    }

    /** size: how far a hat stands above the head in pixels, how many seconds a trail stays, or how many a kill effect takes. */
    public record Thing(Slot slot, String id, String title, float size, Painter painter) {
        /** New in 3.2. */
        public boolean isNew() {
            return ALL.get(slot).indexOf(this) >= NEW_FROM[slot.ordinal()];
        }
    }

    /** How many things each slot had in 3.1; the new ones come after them. */
    private static final int[] NEW_FROM = {99, 0, 14, 16, 17, 0, 16};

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
        add(Slot.HAT, "royal", "Royal crown", 11, Hats::royal);
        add(Slot.HAT, "laurel", "Golden laurel", 3, Hats::laurel);
        add(Slot.HAT, "viking", "Viking helmet", 10.5f, Hats::viking);
        add(Slot.HAT, "pirate", "Pirate hat", 8.5f, Hats::pirate);
        add(Slot.HAT, "cowboy", "Cowboy hat", 7, Hats::cowboy);
        add(Slot.HAT, "sombrero", "Sombrero", 9, Hats::sombrero);
        add(Slot.HAT, "beanie", "Beanie", 8, Hats::beanie);
        add(Slot.HAT, "chef", "Chef hat", 9, Hats::chef);
        add(Slot.HAT, "mushroom", "Mushroom", 6.5f, Hats::mushroom);
        add(Slot.HAT, "bunny", "Bunny ears", 11, Hats::bunny);
        add(Slot.HAT, "party", "Party hat", 12, Hats::party);
        add(Slot.HAT, "cake", "Birthday cake", 10, Hats::cake);
        add(Slot.HAT, "nest", "Chick nest", 9, Hats::nest);
        add(Slot.HAT, "rainbow", "Rainbow", 11, Hats::rainbow);
        add(Slot.FACE, "shades", "Pixel shades", 0, Masks::shades);
        add(Slot.FACE, "round", "Round glasses", 0, Masks::round);
        add(Slot.FACE, "hearts", "Heart glasses", 0, Masks::hearts);
        add(Slot.FACE, "visor", "Cyber visor", 0, Masks::visor);
        add(Slot.FACE, "vr", "VR headset", 0, Masks::vr);
        add(Slot.FACE, "laser", "Laser eyes", 0, Masks::laser);
        add(Slot.FACE, "flames", "Burning eyes", 0, Masks::flames);
        add(Slot.FACE, "oni", "Oni mask", 0, Masks::oni);
        add(Slot.FACE, "kitsune", "Fox mask", 0, Masks::kitsune);
        add(Slot.FACE, "plague", "Plague doctor", 0, Masks::plague);
        add(Slot.FACE, "gas", "Gas mask", 0, Masks::gas);
        add(Slot.FACE, "skull", "Skull mask", 0, Masks::skull);
        add(Slot.FACE, "ninja", "Ninja", 0, Masks::ninja);
        add(Slot.FACE, "patch", "Eye patch", 0, Masks::patch);
        add(Slot.FACE, "gentleman", "Gentleman", 0, Masks::gentleman);
        add(Slot.FACE, "beard", "Santa beard", 0, Masks::beard);
        add(Slot.FACE, "gum", "Bubble gum", 0, Masks::gum);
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
        add(Slot.WINGS, "bones", "Bone wings", 0, Wings::bones);
        add(Slot.WINGS, "mecha", "Mecha wings", 0, Wings::mecha);
        add(Slot.WINGS, "amethyst", "Amethyst wings", 0, Wings::amethyst);
        add(Slot.WINGS, "storm", "Lightning wings", 0, Wings::storm);
        add(Slot.WINGS, "tentacles", "Tentacles", 0, Wings::tentacles);
        add(Slot.WINGS, "katanas", "Crossed katanas", 0, Wings::katanas);
        add(Slot.WINGS, "balloons", "Balloons", 0, Wings::balloons);
        add(Slot.WINGS, "shell", "Turtle shell", 0, Wings::shell);
        add(Slot.WINGS, "backpack", "Frog backpack", 0, Wings::backpack);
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
        add(Slot.BUDDY, "whale", "Whale", 0, Buddies::whale);
        add(Slot.BUDDY, "turtle", "Sea turtle", 0, Buddies::turtle);
        add(Slot.BUDDY, "octopus", "Octopus", 0, Buddies::octopus);
        add(Slot.BUDDY, "robot", "Robot", 0, Buddies::robot);
        add(Slot.BUDDY, "panda", "Panda", 0, Buddies::panda);
        add(Slot.BUDDY, "fox", "Fox", 0, Buddies::fox);
        add(Slot.BUDDY, "saturn", "Little planet", 0, Buddies::saturn);
        add(Slot.BUDDY, "flame", "Fire spirit", 0, Buddies::flame);
        add(Slot.BUDDY, "balloon", "Frog balloon", 0, Buddies::balloon);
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
        add(Slot.AURA, "aurora", "Northern lights", 0, Auras::aurora);
        add(Slot.AURA, "shield", "Force field", 0, Auras::shield);
        add(Slot.AURA, "koi", "Two koi", 0, Auras::koi);
        add(Slot.AURA, "butterflies", "Butterflies", 0, Auras::butterflies);
        add(Slot.AURA, "roses", "Roses", 0, Auras::roses);
        add(Slot.AURA, "bubbles", "Soap bubbles", 0, Auras::bubbles);
        add(Slot.AURA, "clock", "Time circle", 0, Auras::clock);
        add(Slot.AURA, "ghosts", "Ghosts", 0, Auras::ghosts);
        trail("rainbow", "Rainbow", 1.1f, Trails::rainbow);
        trail("fire", "Fire", 1.3f, Trails::fire);
        trail("frogs", "Little frogs", 1.7f, Trails::frogs);
        trail("lilies", "Lily pads", 1.9f, Trails::lilies);
        trail("flowers", "Flowers", 2.3f, Trails::flowers);
        trail("ice", "Ice", 1.7f, Trails::ice);
        trail("lightning", "Lightning", 0.9f, Trails::lightning);
        trail("stardust", "Stardust", 1.3f, Trails::stardust);
        trail("hearts", "Hearts", 1.5f, Trails::hearts);
        trail("coins", "Coins", 1.8f, Trails::coins);
        trail("music", "Music", 1.4f, Trails::music);
        trail("void", "Void", 1.4f, Trails::void_);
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
        add(Slot.KILL, "anvil", "Giant anvil", 2.7f, Kills::anvil);
        add(Slot.KILL, "shark", "Shark attack", 3, Kills::shark);
        add(Slot.KILL, "reaper", "Reaper", 3.2f, Kills::reaper);
        add(Slot.KILL, "kraken", "Kraken", 3.1f, Kills::kraken);
        add(Slot.KILL, "tnt", "TNT", 3.3f, Kills::tnt);
        add(Slot.KILL, "glove", "Boxing glove", 2.2f, Kills::glove);
        add(Slot.KILL, "dust", "Turned to dust", 2.8f, Kills::dust);
        add(Slot.KILL, "tree", "Cherry tree", 3.5f, Kills::tree);
        add(Slot.KILL, "gg", "GG", 3.05f, Kills::gg);
    }

    private Wardrobe() {
    }

    private interface Walker {
        void paint(Brush b, float t, Motion m, float life);
    }

    private static void trail(String id, String title, float seconds, Walker w) {
        add(Slot.TRAIL, id, title, seconds, (b, t, m) -> w.paint(b, t, m, seconds));
    }

    private static void add(Slot slot, String id, String title, float size, Painter painter) {
        Thing thing = new Thing(slot, id, title, size, slot == Slot.HAT || slot == Slot.FACE ? (b, t, m) -> painter.paint(b.fit(m.hair), t, m) : painter);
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
