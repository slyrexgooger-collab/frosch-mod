package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.cosmetic.Wardrobe.Slot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * Things that belong together. Whoever wears three things of one set gets a small show around the feet, five make
 * the big one. It follows from the outfit alone, so everybody with the mod sees it and nothing has to be sent.
 */
public final class Sets {
    /** So many things of a set are needed for the small and for the big show. */
    public static final int SMALL = 3, BIG = 5;

    /** How the pictures of a set move around the player. */
    private enum Way {
        RISE, FALL, ORBIT, HOP
    }

    /** A small picture: one from the sheet of the cosmetics in one color, or a drawing out of pixels. */
    public record Piece(Pic pic, String[] art, int... colors) {
        /** One side for a picture, because it is seen from both sides. A drawing is painted twice. */
        private int sides() {
            return pic != null ? 1 : new Brush().pixels(art, 0, 0, 0, 1, 0, colors).faces[SOLID].count * 2;
        }
    }

    /** A family of things that belong together. */
    public static final class Family {
        private final String id, title;
        private final int light, dark;
        private final Way way;
        private final Piece[] pieces;
        /** For every slot the ids that count. */
        private final List<List<String>> things = new ArrayList<>();
        private int sides = 1;

        private Family(String id, String title, int light, int dark, Way way, Piece... pieces) {
            this.id = id;
            this.title = title;
            this.light = light;
            this.dark = dark;
            this.way = way;
            this.pieces = pieces;
            for (Piece p : pieces) sides = Math.max(sides, p.sides());
        }

        public String id() {
            return id;
        }

        public String title() {
            return title;
        }

        /** Its bright color, 0xRRGGBB. */
        public int color() {
            return light;
        }

        /** The picture for the menu. */
        public Piece icon() {
            return pieces[0];
        }

        /** The ids that count in a slot, the most typical one first. Empty if the set has nothing there. */
        public List<String> things(Slot slot) {
            return things.get(slot.ordinal());
        }

        /** In how many slots the set has something. */
        public int slots() {
            int n = 0;
            for (List<String> l : things) if (!l.isEmpty()) n++;
            return n;
        }

        /** How many of its things somebody wears. */
        public int parts(Function<Slot, String> worn) {
            int n = 0;
            for (Slot s : Slot.values()) if (things(s).contains(worn.apply(s))) n++;
            return n;
        }
    }

    /** A set, and how many of its things somebody wears. */
    public record Found(Family set, int parts) {
        public boolean big() {
            return parts >= BIG;
        }
    }

    private static final List<Family> ALL = new ArrayList<>();
    /** For every slot: the sets a thing belongs to, one bit for each. */
    private static final List<Map<String, Integer>> MEMBERS = new ArrayList<>();

    private static final String[] BANANA = {"...b", "...a", "..aa", "..aa", ".aa.", "baa."};
    private static final String[] CROWN = {"a.a.a", "aaaaa", "bbbbb"}, BLADE = {".a.", ".a.", ".a.", ".a.", "ccc", ".b."}, FLAME = {".a..", "aaa.", "abba", "abba", ".bb."},
            EYE = {".aa.", "abba", "abba", ".aa."}, PLANET = {"..aa..", ".aaaa.", "bbbbbb", ".aaaa.", "..aa.."}, GIFT = {".b.b.", "aabaa", "aabaa", "bbbbb", "aabaa"},
            CREEPER = {"aaaaa", "abaab", "aabba", "abbba"}, FLOWER = {".a.", "aba", ".a."}, SQUARE = {"aa", "aa"}, BLOCK = {"aab", "abb", "bbb"};

    static {
        for (int i = 0; i < Slot.values().length; i++) MEMBERS.add(new HashMap<>());
        // hat, face, back, buddy, aura, trail, finisher
        set("frogking", "Frog king", 0x6BE58B, 0x1E8C4E, Way.HOP, new Piece[]{pic(FROG, 0x7CF29B), art(CROWN, 0xFFD34D, 0xD9962A)}, "frogking", "", "backpack", "frog", "frogs", "lilies frogs", "frogs stomp");
        set("samurai", "Samurai", 0xFF6A5C, 0x8E1B24, Way.ORBIT, new Piece[]{art(BLADE, 0xF2F5FA, 0x5A1A20, 0xFFC94D), pic(PETAL, 0xFFB7CF)}, "samurai ronin", "oni ninja warpaint", "katanas", "sword fox", "swords", "leaves", "slash blades");
        set("ender", "Ender", 0xD58CFF, 0x4B1E78, Way.RISE, new Piece[]{art(EYE, 0x2E8F7D, 0xC6FFE0), art(SQUARE, 0xC26BFF)}, "void dragonhead", "ender", "ender", "eye", "portal crystals", "portal void", "crystal portal");
        set("inferno", "Inferno", 0xFFB13B, 0xB3260E, Way.RISE, new Piece[]{art(FLAME, 0xFF6A1F, 0xFFD35C), art(SQUARE, 0xFF9A2E)}, "fire horns", "flames laser", "phoenix", "blaze flame strider", "inferno", "fire", "meteor");
        set("soul", "Lost souls", 0x7CF5FF, 0x14617A, Way.RISE, new Piece[]{art(FLAME, 0x2BC4DE, 0xC9FCFF), art(SQUARE, 0x57E3F2)}, "soulfire", "skull", "bones", "ghost", "soulfire ghosts", "ghost", "dust reaper");
        set("ice", "Ice age", 0xCFF3FF, 0x4AA3D8, Way.FALL, new Piece[]{pic(FLAKE, 0xDDF7FF)}, "ice beanie", "", "ice", "penguin warden crystal", "winter aurora", "ice", "ice");
        set("heaven", "Heaven", 0xFFF3C4, 0xE0B24A, Way.FALL, new Piece[]{pic(FEATHER, 0xFFFFFF), pic(GLINT, 0xFFE48A)}, "halo laurel", "", "angel", "cloud ghast", "beacon totem", "rainbow", "angel");
        set("space", "Space", 0xB8C4FF, 0x3A2F8F, Way.ORBIT, new Piece[]{art(PLANET, 0xFFB45C, 0xFFE3B0), pic(STAR, 0xFFF0A0)}, "space ufo", "visor", "galaxy jetpack", "ufo saturn star", "planets blackhole rings", "stardust", "ufo blackhole meteor");
        set("pirate", "Pirate", 0xFFD35C, 0x5B3A1E, Way.HOP, new Piece[]{pic(COIN, 0xFFD34D), pic(SKULL, 0xF4F1E6)}, "pirate", "patch beard", "tentacles", "parrot chest octopus", "money", "coins", "kraken shark creeper");
        set("party", "Party", 0xFF7AC8, 0x4C7DFF, Way.FALL, new Piece[]{art(SQUARE, 0xFF5C8A), art(SQUARE, 0xFFD34D), art(SQUARE, 0x4DD7FF), art(SQUARE, 0x7CF29B)}, "party cake propeller pancakes", "clown glasses3d gum lollipop", "balloons", "balloon", "disco bubbles", "rainbow paint", "confetti jackpot firework bowling");
        set("christmas", "Christmas", 0xFF6B6B, 0x1F8A45, Way.FALL, new Piece[]{art(GIFT, 0xE23B3B, 0xFFE08A), pic(FLAKE, 0xFFFFFF)}, "santa antlers", "beard", "", "snowman penguin", "winter", "ice", "ice tree");
        set("cyber", "Cyber", 0x5CF7FF, 0xD13BFF, Way.RISE, new Piece[]{pic(ONE, 0x5CF7FF), pic(ZERO, 0xFF6BE8)}, "headphones", "visor vr screen laser", "neon mecha", "robot golem", "matrix redstone", "redstone", "lightning");
        set("sakura", "Cherry blossom", 0xFFC4DC, 0xE0699B, Way.FALL, new Piece[]{pic(PETAL, 0xFFB7D2), art(FLOWER, 0xFFD3E4, 0xE86A9C)}, "flowers", "kitsune", "butterfly fairy", "fox rabbit", "sakura butterflies", "flowers lanterns", "tree");
        set("ocean", "Ocean", 0x8CE4FF, 0x1D6FB8, Way.RISE, new Piece[]{pic(BUBBLE, 0xC6F2FF)}, "turtle bucket lighthouse", "diver", "shell tentacles fishtank", "turtle whale jellyfish octopus axolotl", "koi bubbles", "bubbles", "shark trident kraken");
        set("storm", "Storm", 0xFFF07A, 0x4A5E9E, Way.ORBIT, new Piece[]{pic(BOLT, 0xFFF07A)}, "storm", "", "storm", "cloud ghast", "thunder", "lightning", "lightning tornado trident");
        set("royal", "Royal", 0xFFE08A, 0x9C2F6E, Way.ORBIT, new Piece[]{art(CROWN, 0xFFD34D, 0xD9962A), pic(DIAMOND, 0x7DF0F5)}, "royal gold diamond", "gentleman", "", "crystal cat", "money beacon", "coins", "jackpot");
        set("grave", "Graveyard", 0xB9F08C, 0x3B4A3C, Way.RISE, new Piece[]{pic(SKULL, 0xE8F2DC), art(SQUARE, 0x8FD36A)}, "pumpkin", "plague skull fangs", "raven bones", "bat ghost", "ghosts", "ghost", "grave reaper wither");
        set("music", "Music", 0xFF8AE0, 0x5C5CFF, Way.RISE, new Piece[]{pic(NOTE, 0xFF8AE0), pic(NOTES, 0x7CD7FF)}, "headphones", "shades", "neon", "duck", "music disco", "music", "gg confetti");
        set("miner", "Miner", 0x7DF0F5, 0x5E6470, Way.HOP, new Piece[]{pic(DIAMOND, 0x7DF0F5), pic(EMERALD, 0x4DEB8B), pic(INGOT, 0xFFD34D)}, "miner goggles", "beard", "amethyst", "enderman golem armadillo", "crystals train", "rails blocks", "anvil tnt crystal train");
        set("farm", "Farm", 0xFFE07A, 0x6FA33B, Way.HOP, new Piece[]{art(FLOWER, 0xFFF3C4, 0xFFB52E), pic(LEAF, 0x8FD94F)}, "cowboy sombrero nest beehive", "bandana", "leaves", "pig sheep chicken bee villager sniffer mooshroom goat", "butterflies fireflies", "flowers leaves", "tornado chicken");
        set("wizard", "Wizard", 0xC9A2FF, 0x4A2E9E, Way.ORBIT, new Piece[]{pic(GLINT, 0xFFE48A), art(SQUARE, 0xB483FF)}, "wizard tophat", "round", "fairy raven", "book allay cat", "magic enchant clock cards", "stardust", "dust portal");
        set("boom", "Boom", 0x8CF08A, 0x2F7A33, Way.HOP, new Piece[]{art(CREEPER, 0x5FD45C, 0x14301A)}, "creeper tntbox", "creeper", "", "creeper slime", "slimes redstone", "redstone slime", "tnt creeper");
        set("dragon", "Dragon", 0xFF9A5C, 0x5E1030, Way.ORBIT, new Piece[]{art(FLAME, 0xB32DE0, 0xFFB8F5)}, "dragonhead horns", "flames", "dragon swamp ender", "dragon wither", "dragon", "fire", "dragon");
        set("deepdark", "Deep dark", 0x4DF0E0, 0x0B3A46, Way.RISE, new Piece[]{art(BLOCK, 0x4DF0E0, 0x0F5C68), art(SQUARE, 0x2BC9C4)}, "void", "", "ender", "enderman bat warden", "sculk", "sculk", "warden");
        set("knight", "Knight", 0xE4ECF5, 0x4A5A78, Way.ORBIT, new Piece[]{art(BLADE, 0xDDE6F0, 0x6B4A2A, 0x8A97AB)}, "knight viking", "knightvisor", "blades quiver", "sword", "shield swords", "", "mace blades arrows");
        set("love", "In love", 0xFF9DB8, 0xD1315F, Way.RISE, new Piece[]{pic(HEART, 0xFF5C7E)}, "flowers cat", "hearts", "butterfly", "rabbit cat", "hearts roses", "hearts", "angel");
        set("wild", "Wild", 0xD9E88A, 0x7A5A34, Way.HOP, new Piece[]{pic(LEAF, 0x9CCB4F)}, "cat bunny antlers", "catface", "leaves quiver", "wolf fox rabbit panda capybara cat goat", "fireflies", "footprints leaves", "stomp");
        set("fair", "Funfair", 0xFFD25A, 0xD8343C, Way.FALL, new Piece[]{pic(STAR, 0xFFD25A), art(SQUARE, 0xFF5C6E), art(SQUARE, 0x4DD7FF)}, "jester propeller", "lollipop clown", "windup balloons", "hamster golem", "carousel train cards", "paint rainbow", "bowling train chicken");
        set("coins", "Coins", 0xFFD021, 0x3E9A14, Way.FALL, new Piece[]{pic(COIN, 0xFFD021), pic(MONEY, 0x8CE07A)}, "coincrown", "coineyes", "moneybag", "luckycoin", "treasure", "bills", "midas");
        set("bananas", "Bananas", 0xFFDC32, 0x4F8A1C, Way.FALL, new Piece[]{art(BANANA, 0xFFDC32, 0x6B4420), pic(LEAF, 0x86D24E)}, "bananapeel", "bananasmile", "bananabunch bananaleaf", "bananapal monkey", "jungle", "bananapeels", "slip");
    }

    private Sets() {
    }

    private static Piece pic(Pic pic, int color) {
        return new Piece(pic, null, color);
    }

    private static Piece art(String[] rows, int... colors) {
        return new Piece(null, rows, colors);
    }

    /** things: for every slot the ids with a space between them, in the order of {@link Slot}. */
    private static void set(String id, String title, int light, int dark, Way way, Piece[] pieces, String... things) {
        Family f = new Family(id, title, light, dark, way, pieces);
        int bit = 1 << ALL.size();
        for (int i = 0; i < things.length; i++) {
            List<String> ids = things[i].isEmpty() ? List.of() : List.of(things[i].split(" "));
            f.things.add(ids);
            for (String s : ids) MEMBERS.get(i).merge(s, bit, (a, b) -> a | b);
        }
        ALL.add(f);
    }

    /** All of them, but one out of things that only a code unlocks stays hidden until then. */
    public static List<Family> all() {
        return ALL.stream().filter(f -> Wardrobe.get(Slot.BUDDY, f.things(Slot.BUDDY).get(0)).open()).toList();
    }

    /** The set somebody wears the most things of, or null if there is none with at least three. worn gives the id for a slot: <code>Sets.of(outfit::id)</code>. */
    public static Found of(Function<Slot, String> worn) {
        Found f = closest(worn);
        return f == null || f.parts < SMALL ? null : f;
    }

    /** The same, but also with one or two things: the set somebody is closest to. Null if nothing they wear belongs to a set. */
    public static Found closest(Function<Slot, String> worn) {
        int most = 0, which = 0;
        long a = 0, b = 0;
        // four bits of a and b count for each of the sets
        for (Slot s : Slot.values()) {
            int sets = MEMBERS.get(s.ordinal()).getOrDefault(worn.apply(s), 0);
            for (int i = 0; sets != 0; i++, sets >>>= 1) {
                if ((sets & 1) == 0) continue;
                if (i < 16) a += 1L << i * 4;
                else b += 1L << (i - 16) * 4;
            }
        }
        for (int i = 0; i < ALL.size(); i++) {
            int parts = (int) ((i < 16 ? a >>> i * 4 : b >>> (i - 16) * 4) & 15);
            if (parts <= most) continue;
            most = parts;
            which = i;
        }
        return most == 0 ? null : new Found(ALL.get(which), most);
    }

    // ---------- the show ----------

    /** Paints the show of a set around somebody who stands at 0, 0, 0 and is 32 pixels high. big: five things or more. */
    public static void draw(Brush b, float t, Motion m, Family f, boolean big) {
        draw(b, t, m, f, big, 9);
    }

    /** since: seconds since the set was put on, it opens in the first one. */
    static void draw(Brush b, float t, Motion m, Family f, boolean big, float since) {
        float open = since < 1 ? back(since) : 1, old = b.fade(1 - 0.5f * m.speed);
        b.bright(true).skin(SMOOTH);
        ring(b, t, f, big ? 24 : 8, (big ? 12.5f : 9) * open, big ? 1.8f : 0.6f);
        if (big && !b.rough) {
            for (int i = 0; i < 4; i++) beam(b, 9.5f * open * (i < 2 ? 1 : -1), 9.5f * open * (i % 3 == 0 ? 1 : -1), 9 + 5 * wave(t + i * 0.45f, 0.35f), i % 2 == 0 ? f.light : f.dark);
        }
        int n = Math.min(big ? 10 : 6, (big ? 88 : 32) / f.sides);
        if (b.rough) n = (n + 1) / 2;
        for (int i = 0; i < n; i++) piece(b, t, f, i, n, big, open);
        b.bright(false).skin(GRAIN);
        b.unfade(old);
    }

    /** Square tiles on the ground on a pixel grid; two lights run around and lift them. */
    private static void ring(Brush b, float t, Family f, int n, float r, float lift) {
        for (int i = 0; i < n; i++) {
            float a = i * 360f / n, k = Math.max(0, cos(a * 2 - t * 130));
            k *= k;
            b.push().move(Math.round(r * sin(a)), 0.3f + lift * k, Math.round(r * cos(a)));
            float old = b.fade(0.75f + 0.25f * k);
            b.flat(SMOOTH, 0, 2 + 0.4f * k, mix(f.dark, f.light, 0.25f + 0.75f * k));
            b.unfade(old);
            b.pop();
        }
    }

    /** Light that gets lost towards the top, out of two surfaces through each other. */
    private static void beam(Brush b, float x, float z, float h, int color) {
        int low = alpha(color, 0.4f), top = alpha(color, 0);
        b.light(true);
        b.quad(x - 1, 0.2f, z, low, x + 1, 0.2f, z, low, x + 1, h, z, top, x - 1, h, z, top);
        b.quad(x, 0.2f, z - 1, low, x, 0.2f, z + 1, low, x, h, z + 1, top, x, h, z - 1, top);
        b.light(false);
    }

    /** One of the pictures on its way around the player. They turn like things that lie on the ground in Minecraft. */
    private static void piece(Brush b, float t, Family f, int i, int n, boolean big, float open) {
        float size = big ? 1.15f : 0.95f, show = open;
        b.push();
        switch (f.way) {
            case RISE, FALL -> {
                boolean up = f.way == Way.RISE;
                float all = t / (up ? 3 : 4.2f) + i * 0.618f, p = fract(all), high = big ? 30 : 16;
                int round = (int) Math.floor(all);
                b.turnY(360 * rnd(i * 31 + round * 7)).move(0.9f * wave(t + i, 0.45f), 2 + high * (up ? p : 1 - p), (9 + 5 * rnd(i * 17 + round * 13)) * open).turnY(t * 75 + i * 77);
                show *= clamp(4 * Math.min(p, 1 - p));
                size *= 0.8f + 0.4f * rnd(i * 5);
            }
            case ORBIT -> b.turnY(t * 44 + i * 360f / n).move(0, (big && i % 2 == 1 ? 25 : 12) + 1.3f * wave(t + i * 0.37f, 0.35f), 13.5f * open).turnY(t * 90 + i * 40);
            case HOP -> {
                float all = t * 0.75f + i * 0.37f, p = fract(all), jump = part(p, 0.35f, 0.8f);
                b.turnY((i + ((float) Math.floor(all) + smooth(jump)) * 0.5f) * 360 / n).move(0, 2.2f + 5 * hill(jump), 12.5f * open).turnY(18 * wave(t + i, 0.3f));
            }
        }
        float old = b.fade(show);
        put(b, f.pieces[i % f.pieces.length], size);
        b.unfade(old);
        b.pop();
    }

    /** A piece around 0, 0, 0. */
    private static void put(Brush b, Piece p, float size) {
        if (p.pic != null) {
            b.pic(p.pic, p.pic.w() * 0.42f * size, p.pic.h() * 0.42f * size, p.colors[0]);
            return;
        }
        float s = 0.9f * size, w = p.art[0].length() * s, h = p.art.length * s;
        b.pixels(p.art, -w / 2, -h / 2, 0.02f, s, 0, p.colors).push().turnY(180).pixels(p.art, -w / 2, -h / 2, 0.02f, s, 0, p.colors).pop();
    }

    /** Sparks that jump over to a friend with the same full set; x, y and z say where the friend stands, in pixels. */
    static void sparks(Brush b, float t, Family f, float x, float y, float z) {
        b.bright(true).skin(SMOOTH);
        for (int i = 0; i < 6; i++) {
            float all = t * 0.55f + i / 6f, p = fract(all), old = b.fade(4 * Math.min(p, 1 - p));
            // every second one comes back
            float q = i % 2 == 0 ? p : 1 - p;
            b.push().move(x * q, 17 + y * q + 7 * hill(p) + wave(all * 3 + i, 1), z * q).turnY(t * 160 + i * 50);
            put(b, f.pieces[i % f.pieces.length], 0.8f);
            b.pop();
            b.unfade(old);
        }
        b.bright(false).skin(GRAIN);
    }
}
