package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PetSettings;
import de.slyrex.frosch.config.PetSettings.Note;
import de.slyrex.frosch.config.PetSettings.Pal;
import de.slyrex.frosch.cosmetic.Acts.Sign;
import de.slyrex.frosch.cosmetic.Acts.Trick;
import de.slyrex.frosch.cosmetic.BuddyLife;
import de.slyrex.frosch.cosmetic.Motion;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.feature.Moments.Moment;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * The life with your buddy: its name, what it learns, its food and the diary. It listens to what happens to the
 * player and tells {@link BuddyLife#MINE} what to feel. Nothing can go wrong here: a buddy is never ill, and
 * whoever forgets it for a week only finds it hungry. Every kind of buddy has a level of its own, but they teach each
 * other their tricks.
 */
public final class BuddyCare {
    /** Something to eat: what it costs, how much the buddy learns and how happy it gets. The fly has no item. */
    public record Snack(String title, ItemStack stack, int flies, int xp, int joy) {
    }

    /** Something that happens a moment later. */
    private record Later(long at, Runnable what) {
    }

    private static final int TOP_LEVEL = 50, MOST_FLIES = 9999, LINES = 40;
    private static final long SECOND = 1000, MINUTE = 60 * SECOND, DAY = 24 * 60 * MINUTE;
    /** A fly comes to the pond every three minutes, and up to three wait there. */
    private static final long FLY = 3 * MINUTE;
    private static final int WAITING = 3;

    private static final String[] NAMES = {"Quaki", "Mochi", "Pip", "Waffle", "Biscuit", "Noodle", "Pebble", "Bean", "Toffee", "Nugget", "Pixel", "Sprout", "Dumpling", "Poppy", "Olive", "Kiwi", "Mango", "Peanut",
            "Marble", "Button", "Tofu", "Pudding", "Maple", "Clover", "Ziggy", "Momo", "Taco", "Coco", "Juno", "Ollie", "Pogo", "Fizz", "Rolo", "Sushi", "Blobby", "Socks"};
    private static final String[] PETTED = {"That is nice", "A bit to the left", "Again please", "I like you"}, FED = {"Yum", "Thank you", "That was good"}, WON = {"Well done", "That was great", "You did it"},
            HELLO = {"Hello", "There you are", "Ready when you are"};
    private static final Random RANDOM = new Random();

    /** The buddy the player tries on. It is only written down when they stay together or do something. */
    private static Pal guest = new Pal();
    private static String guestId = "";
    private static final List<Later> LATER = new ArrayList<>();
    private static String says = "";
    private static long saidAt, saysUntil;
    private static long sadUntil, petted, askedForFood;
    private static int ticks, together, hits;
    /** Goes up with every blow and slowly down again. */
    private static float anger;
    /** What it has already warned of, so that it says it once. */
    private static boolean bagsFull, starving;
    private static final boolean[] worn = new boolean[Warnings.ARMOR.length];

    private BuddyCare() {
    }

    /** Called once when the game starts. */
    public static void init() {
        PetSettings pet = pet();
        // the file can be edited by hand
        if (pet.diary == null) pet.diary = new ArrayList<>();
        pet.diary.removeIf(Objects::isNull);
        pet.pals.values().removeIf(Objects::isNull);
        pet.flies = Math.max(0, Math.min(MOST_FLIES, pet.flies));
        for (Pal p : pet.pals.values()) {
            p.xp = Math.max(0, Math.min(needed(TOP_LEVEL), p.xp));
            p.joy = Math.max(0, Math.min(100, p.joy));
            if (p.name == null) p.name = "";
        }
        Moments.listen(BuddyCare::happened);
    }

    private static PetSettings pet() {
        return FroschConfig.get().pet;
    }

    // ---------- who it is ----------

    /** The life with the buddy the player wears, or null without one. */
    public static Pal pal() {
        String id = FroschConfig.get().buddy;
        if (Wardrobe.get(Slot.BUDDY, id) == null) return null;
        Pal p = pet().pals.get(id);
        if (p != null) return p;
        if (!guestId.equals(id)) {
            guestId = id;
            guest = new Pal();
            together = 0;
        }
        return guest;
    }

    /** The same, and from now on it is remembered. */
    private static Pal keep() {
        Pal p = pal();
        String id = FroschConfig.get().buddy;
        if (p != null && pet().pals.putIfAbsent(id, p) == null) {
            p.met = p.seen = System.currentTimeMillis();
            note("PAW", "You met");
        }
        return p;
    }

    /** Its name, or what it is as long as it has none. */
    public static String name() {
        Pal p = pal();
        return p == null ? "" : name(FroschConfig.get().buddy, p);
    }

    public static String name(String id, Pal p) {
        return p != null && !p.name.isBlank() ? p.name : Wardrobe.get(Slot.BUDDY, id).title();
    }

    public static void rename(String name) {
        Pal p = keep();
        if (p == null) return;
        p.name = name.strip();
        FroschConfig.save();
    }

    /** Another name than the one it has. */
    public static String randomName() {
        String name;
        do name = pick(NAMES); while (name.equals(name()));
        return name;
    }

    private static String pick(String[] all) {
        return all[RANDOM.nextInt(all.length)];
    }

    // ---------- level and tricks ----------

    /** How much experience a level needs from the start: 0, 30, 90, 180, 300 ... */
    public static int needed(int level) {
        return 15 * level * (level - 1);
    }

    public static int level(Pal p) {
        return Math.max(1, Math.min(TOP_LEVEL, (int) ((1 + Math.sqrt(1 + p.xp * 4 / 15.0)) / 2 + 1e-6)));
    }

    /** The highest level of all buddies: what one has learned it shows the others. */
    public static int best() {
        int best = 1;
        for (Pal p : pet().pals.values()) best = Math.max(best, level(p));
        return best;
    }

    /** Plays one of the {@link Trick}s by its number, if your buddies have already learned it. Hotkeys may call it too. */
    public static void trick(int i) {
        Trick[] all = Trick.values();
        if (i < 0 || i >= all.length || keep() == null) return;
        if (best() < all[i].level) say("I will learn that at level " + all[i].level);
        else BuddyLife.MINE.play(all[i]);
    }

    private static void learn(Pal p, int xp) {
        int before = level(p), best = best();
        p.xp = Math.min(needed(TOP_LEVEL), p.xp + xp);
        FroschConfig.save();
        int level = level(p);
        if (level == before) return;
        note("STAR_ON", "Reached level " + level);
        say("I am level " + level + " now");
        later(400, () -> {
            BuddyLife.MINE.feel(Motion.HAPPY, 4);
            BuddyLife.MINE.show(Sign.STARS, 1.6f);
        });
        for (Trick t : Trick.values()) {
            if (t.level <= best || t.level > level) continue;
            note("MUSIC", "Learned a trick: " + t.title);
            Toasts.show(name() + " learned a trick", t.title + ". Try it on the page of your buddy.", Icons.of(Items.FROGSPAWN));
        }
    }

    // ---------- food ----------

    /** Tasks, games and playing pay with flies. */
    public static void addFlies(int n) {
        PetSettings pet = pet();
        pet.flies = Math.max(0, Math.min(MOST_FLIES, pet.flies + n));
        FroschConfig.save();
    }

    /** How many flies are at the pond right now. */
    public static int waiting() {
        PetSettings pet = pet();
        long now = System.currentTimeMillis();
        if (pet.fliesFrom > now) pet.fliesFrom = now;
        return (int) Math.min(WAITING, (now - pet.fliesFrom) / FLY);
    }

    public static void catchFly() {
        if (waiting() == 0) return;
        PetSettings pet = pet();
        pet.fliesFrom = Math.max(pet.fliesFrom, System.currentTimeMillis() - WAITING * FLY) + FLY;
        addFlies(1);
    }

    /** What there is to eat: 0 a fly, 1 a cookie, 2 what this kind of buddy likes best. */
    public static Snack snack(int i) {
        if (i == 0) return new Snack("Fly", ItemStack.EMPTY, 1, 6, 8);
        ItemStack s = Icons.of(i == 1 ? Items.COOKIE : favorite(FroschConfig.get().buddy));
        return i == 1 ? new Snack(s.getHoverName().getString(), s, 3, 22, 14) : new Snack(s.getHoverName().getString(), s, 6, 55, 25);
    }

    /** False if there are not enough flies. */
    public static boolean feed(Snack s) {
        Pal p = keep();
        PetSettings pet = pet();
        if (p == null || pet.flies < s.flies) return false;
        pet.flies -= s.flies;
        p.meals++;
        p.ate = System.currentTimeMillis();
        p.joy = Math.min(100, p.joy + s.joy);
        note("GIFT", "Ate: " + s.title);
        say(s.joy > 20 ? "My favorite" : pick(FED));
        BuddyLife.MINE.feel(Motion.CALM, 2);
        BuddyLife.MINE.show(Sign.MUNCH, 2.1f);
        later(2100, () -> BuddyLife.MINE.feel(Motion.HAPPY, 2.6f));
        learn(p, s.xp);
        Moments.happened(Moment.FED);
        return true;
    }

    /** The mouse goes over its fur. */
    public static void stroke() {
        Pal p = keep();
        if (p == null) return;
        p.strokes++;
        p.joy = Math.min(100, p.joy + 1);
        BuddyLife.MINE.feel(Motion.HAPPY, 2.2f);
        FroschConfig.save();
        long now = System.currentTimeMillis();
        if (now - petted < 6 * SECOND) return;
        petted = now;
        say(pick(PETTED));
        learn(p, 2);
        Moments.happened(Moment.PET);
    }

    /** What each kind likes best. */
    private static Item favorite(String buddy) {
        return switch (buddy) {
            case "frog" -> Items.SLIME_BALL;
            case "dragon" -> Items.CHORUS_FRUIT;
            case "slime" -> Items.SUGAR;
            case "bat", "armadillo" -> Items.SPIDER_EYE;
            case "bee" -> Items.HONEY_BOTTLE;
            case "axolotl" -> Items.TROPICAL_FISH;
            case "parrot", "chicken" -> Items.WHEAT_SEEDS;
            case "pig", "snowman" -> Items.CARROT;
            case "wither" -> Items.ROTTEN_FLESH;
            case "sniffer" -> Items.TORCHFLOWER_SEEDS;
            case "rabbit" -> Items.GOLDEN_CARROT;
            case "blaze" -> Items.COAL;
            case "villager", "duck" -> Items.BREAD;
            case "ghast" -> Items.SNOWBALL;
            case "allay" -> Items.GLOW_BERRIES;
            case "creeper" -> Items.GUNPOWDER;
            case "wolf" -> Items.BONE;
            case "enderman" -> Items.BEETROOT;
            case "warden", "crystal" -> Items.AMETHYST_SHARD;
            case "golem" -> Items.IRON_NUGGET;
            case "sheep" -> Items.WHEAT;
            case "penguin" -> Items.COD;
            case "cat" -> Items.SALMON;
            case "capybara" -> Items.MELON_SLICE;
            case "turtle" -> Items.SEAGRASS;
            case "panda" -> Items.BAMBOO;
            case "fox" -> Items.SWEET_BERRIES;
            case "ghost" -> Items.PUMPKIN_PIE;
            case "jellyfish", "whale" -> Items.DRIED_KELP;
            case "octopus" -> Items.INK_SAC;
            case "star" -> Items.GLOWSTONE_DUST;
            case "robot", "ufo" -> Items.REDSTONE;
            case "saturn" -> Items.GOLD_NUGGET;
            case "flame" -> Items.BLAZE_POWDER;
            case "balloon" -> Items.FEATHER;
            case "totem" -> Items.EMERALD;
            case "book" -> Items.PAPER;
            case "sword" -> Items.IRON_INGOT;
            case "eye" -> Items.ENDER_PEARL;
            case "chest" -> Items.GOLD_INGOT;
            case "cloud" -> Items.WATER_BUCKET;
            default -> Items.APPLE;
        };
    }

    // ---------- what it says ----------

    /** How it feels in one or two words. */
    public static String mood() {
        Pal p = pal();
        if (p == null) return "";
        boolean feels = pet().feels;
        if (BuddyLife.MINE.trick() != null) return BuddyLife.MINE.trick().title;
        if (feels && BuddyLife.MINE.sad) return "Sad";
        return switch (BuddyLife.MINE.mood()) {
            case Motion.HAPPY -> "Happy";
            case Motion.ASLEEP -> "Asleep";
            case Motion.SCARED -> "Scared";
            case Motion.ANGRY -> "Angry";
            default -> hungry(p) ? "Hungry" : feels && BuddyLife.MINE.wet() ? "Under its umbrella" : p.joy >= 85 ? "Very happy" : p.joy >= 65 ? "Cheerful" : "Calm";
        };
    }

    public static boolean hungry(Pal p) {
        return p.met > 0 && System.currentTimeMillis() - Math.max(p.ate, p.met) > DAY;
    }

    /** What it says right now, or "". */
    public static String says() {
        return Anim.now() < saysUntil ? says : "";
    }

    /** 0 to 1: the bubble comes fast and goes softly. */
    public static float saysNow() {
        long now = Anim.now();
        return Math.max(0, Math.min(1, Math.min((now - saidAt) / 1.5e8f, (saysUntil - now) / 3e8f)));
    }

    private static void say(String text) {
        says = text;
        saidAt = Anim.now();
        saysUntil = saidAt + (long) ((3 + 0.05 * text.length()) * 1e9);
    }

    /** Only when it is not talking about something else. */
    private static void mumble(String text) {
        if (says().isEmpty()) say(text);
    }

    /** Writes a line into the diary. The same thing again within an hour only counts up. */
    private static void note(String icon, String text) {
        List<Note> diary = pet().diary;
        String pal = FroschConfig.get().buddy;
        long now = System.currentTimeMillis();
        Note n = diary.isEmpty() ? null : diary.get(0);
        if (n != null && text.equals(n.text) && pal.equals(n.pal) && now - n.at < 60 * MINUTE) n.times++;
        else {
            n = new Note();
            n.icon = icon;
            n.pal = pal;
            n.text = text;
            diary.add(0, n);
            while (diary.size() > LINES) diary.remove(diary.size() - 1);
        }
        n.at = now;
        FroschConfig.save();
    }

    private static void later(long ms, Runnable what) {
        LATER.add(new Later(System.currentTimeMillis() + ms, what));
    }

    // ---------- what happens ----------

    private static void happened(Moment what, String text) {
        Pal p = pal();
        if (p == null) return;
        BuddyLife.Mind mind = BuddyLife.MINE;
        switch (what) {
            case JOIN -> later(1500, () -> {
                mind.show(Sign.HELLO, 3);
                say(pick(HELLO));
            });
            case DIMENSION -> {
                mind.show(Sign.ASK, 4);
                note("FLAG", "Went to " + switch (text) {
                    case "the_nether" -> "the Nether";
                    case "the_end" -> "the End";
                    case "overworld" -> "the Overworld";
                    default -> text.replace('_', ' ');
                });
            }
            case HIT, CRIT -> {
                if (++hits % 10 == 0) learn(p, 1);
            }
            case KILL -> {
                cheer(p, 15, 4);
                note("SWORD", "Cheered when you won");
                say(pick(WON));
            }
            case HURT -> {
                if (++anger < 4) return;
                anger = 0;
                mind.feel(Motion.ANGRY, 4);
            }
            case LOW_HEALTH -> say("Take care");
            case TOTEM -> {
                mind.startle();
                mind.feel(Motion.HAPPY, 3);
                mind.show(Sign.TOTEM, 2.2f);
                say("Phew, that was close");
                note("SHIELD", "A totem saved you");
            }
            case DEATH -> {
                sadUntil = System.currentTimeMillis() + MINUTE;
                say("Oh no");
                note("SKULL", "You died, it was sad");
            }
            case RESPAWN -> {
                sadUntil = System.currentTimeMillis() + 5 * SECOND;
                later(5000, () -> mind.feel(Motion.HAPPY, 3));
            }
            case MESSAGE -> {
                mind.show(Sign.CALL, 4);
                say(FroschConfig.get().streamerMode ? "New private message" : "New message from " + text);
            }
            case MENTION -> {
                mind.show(Sign.CALL, 4);
                say("Somebody wrote your name");
            }
            case TIMER -> {
                mind.startle();
                mind.show(Sign.CALL, 6);
                say(text.isBlank() ? "Your timer is up" : text + " is up");
            }
            case EAT -> {
                mind.show(Sign.MUNCH, 2.1f);
                learn(p, 1);
            }
            case LEVEL_UP -> {
                LocalPlayer me = Minecraft.getInstance().player;
                cheer(p, 3, 1);
                mind.show(Sign.STARS, 1.6f);
                if (me != null) say("You are level " + me.experienceLevel);
            }
            case SCREENSHOT -> {
                mind.feel(Motion.HAPPY, 2);
                mumble("Cheese");
            }
            case OUTFIT -> mumble("That looks good");
            case TASK -> {
                cheer(p, 25, 6);
                note("CHECK", "Task done: " + text);
                say("Done: " + text);
            }
            case RECORD -> {
                cheer(p, 15, 4);
                note("TROPHY", "New record: " + text);
                say("New record");
            }
            default -> {
            }
        }
    }

    private static void cheer(Pal p, int xp, int joy) {
        BuddyLife.MINE.feel(Motion.HAPPY, 4.5f);
        BuddyLife.MINE.show(Sign.CONFETTI, 1.8f);
        p.joy = Math.min(100, p.joy + joy);
        keep();
        learn(p, xp);
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        for (int i = LATER.size() - 1; i >= 0; i--) if (LATER.get(i).at <= now) LATER.remove(i).what.run();
        LocalPlayer me = mc.player;
        Pal p = pal();
        if (me == null || p == null) BuddyLife.MINE.rest();
        if (p == null) return;
        if (me != null) {
            BuddyLife.MINE.watch(me);
            BuddyLife.MINE.weak = me.getHealth() <= 6 && !me.isDeadOrDying();
            BuddyLife.MINE.sad = me.isDeadOrDying() || now < sadUntil;
        }
        if (++ticks % 20 != 0) return;
        anger = Math.max(0, anger - 0.5f);
        // half a pixel more with every level
        float grown = pet().grows ? 1 + 0.005f * (level(p) - 1) : 1;
        BuddyLife.grown = Math.min(1.25f, grown);
        if (++together == 20) keep();
        if (me == null) return;
        missed(p, now);
        look(me, p, now);
        if (ticks % 1200 != 0 || !pet().pals.containsValue(p)) return;
        p.minutes++;
        learn(p, 2);
        if (p.minutes % 10 == 0) addFlies(1);
    }

    /** After some days it is glad to see you. It gets a little calmer, but never less happy than at the start. */
    private static void missed(Pal p, long now) {
        long days = p.seen == 0 ? 0 : (now - p.seen) / DAY;
        p.seen = now;
        if (days < 1) return;
        p.joy = Math.max(Math.min(50, p.joy), p.joy - 8 * days);
        BuddyLife.MINE.feel(Motion.HAPPY, 4);
        say(days == 1 ? "I waited for you" : "I missed you for " + days + " days");
    }

    /** Once a second: tells the player about the own armor, food and bags, and about its own hunger. */
    private static void look(LocalPlayer me, Pal p, long now) {
        for (int i = 0; i < worn.length; i++) {
            ItemStack s = me.getItemBySlot(Warnings.ARMOR[i]);
            boolean bad = s.isDamageableItem() && Warnings.percent(s) <= FroschConfig.get().armorWarnPercent;
            if (bad && !worn[i]) say("Nearly broken: " + s.getHoverName().getString());
            worn[i] = bad;
        }
        boolean full = me.getInventory().getFreeSlot() < 0;
        if (full && !bagsFull) mumble("Your bags are full");
        bagsFull = full;
        int food = me.getFoodData().getFoodLevel();
        if (food <= 6 && !starving) mumble("You should eat something");
        starving = food <= 6 || starving && food < 12;
        if (hungry(p) && now - askedForFood > 2 * MINUTE && BuddyLife.MINE.mood() == Motion.CALM) {
            askedForFood = now;
            BuddyLife.MINE.show(Sign.HUNGRY, 7);
            mumble("I would like a fly");
        }
    }

    /** Whether the pond of the menu lies in the sun: like the world, and without one like outside. */
    public static boolean day() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return Math.abs(LocalTime.now().getHour() - 13) < 6;
        long time = Math.floorMod(mc.level.getOverworldClockTime(), 24000L);
        return time < 12800 || time > 23200;
    }
}
