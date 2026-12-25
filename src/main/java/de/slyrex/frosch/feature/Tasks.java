package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ProgressSettings;
import de.slyrex.frosch.cosmetic.BuddyLife;
import de.slyrex.frosch.cosmetic.Motion;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Sets;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.feature.Moments.Moment;
import de.slyrex.frosch.feature.Stats.Period;
import de.slyrex.frosch.feature.Stats.Stat;
import de.slyrex.frosch.feature.Stats.Unit;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

/**
 * Daily tasks, one task for the week and badges for long goals. All of them only look at {@link Stats}. They pay with
 * flies for the buddy and with a title; nothing in the mod ever needs them.
 */
public final class Tasks {
    /** Something small for one day or one week: done when its numbers of that time together reach the amount. */
    public static final class Task {
        public final String title, about;
        /** Where it can be done, or null if that is out in the world. */
        public final Module page;
        private final String id;
        private final Item item;
        private final long amount;
        private final Stat[] stats;
        private ItemStack stack;

        private Task(String id, Item item, Module page, String title, String about, long amount, Stat... stats) {
            this.id = id;
            this.item = item;
            this.page = page;
            this.title = title;
            this.about = about;
            this.amount = amount;
            this.stats = stats;
        }

        public ItemStack stack() {
            if (stack == null) stack = Icons.of(item);
            return stack;
        }

        public boolean weekly() {
            return WEEKLY.contains(this);
        }

        public int pays() {
            return weekly() ? 40 : 10;
        }

        private long value() {
            long sum = 0;
            for (Stat s : stats) sum += Stats.get(weekly() ? Period.WEEK : Period.TODAY, s);
            return Math.min(amount, sum);
        }

        /** 0 to 1. Once it is done it stays done, even if the numbers are deleted. */
        public float part() {
            return done() ? 1 : value() / (float) amount;
        }

        /** For example "1.2 km of 2 km". */
        public String progress() {
            Unit u = stats[0].unit;
            return u.show(value()) + " of " + u.show(amount);
        }

        public boolean done() {
            Stats.Saved saved = Stats.saved();
            return weekly() ? saved.doneWeek == Stats.monday() : saved.doneOn == day() && saved.done.contains(id);
        }
    }

    /** The groups of the badges; each one has a shape of its own. */
    public enum Group {
        EXPLORER("Explorer"), FIGHTER("Fighter"), BUILDER("Builder"), COLLECTOR("Collector"), FRIEND("Friend"), FROG("Frog"), SECRET("Secret");

        public final String title;
        public final List<Goal> goals = new ArrayList<>();

        Group(String title) {
            this.title = title;
        }
    }

    /** A long goal with three levels, or a secret one with a single level. hint is what a secret says before it is found. */
    public record Goal(String id, Group group, String title, String about, String hint, Item item, Unit unit, LongSupplier value, long... levels) {
        /** 0 not reached yet, then 1 bronze, 2 silver, 3 gold. */
        public int level() {
            List<Long> days = Stats.saved().goals.get(id);
            return days == null ? 0 : Math.min(levels.length, days.size());
        }

        /** The day since 1970 on which a level was reached. */
        public long reached(int level) {
            return Stats.saved().goals.get(id).get(level - 1);
        }

        /** How far the next level is, 0 to 1. */
        public float part() {
            int level = level();
            return level == levels.length ? 1 : Math.min(1, value.getAsLong() / (float) levels[level]);
        }

        /** Flies for a level. */
        public int pays(int level) {
            return group == Group.SECRET ? 30 : level == 1 ? 10 : level == 2 ? 25 : 60;
        }
    }

    public static final String[] LEVELS = {"", "Bronze", "Silver", "Gold"};
    /** What the last of the three daily tasks pays on top. */
    private static final int ALL_THREE = 10;
    private static final long MINUTE = 60_000;

    /** Every day brings one out of each of these three lists. Their lengths have no common divisor, so it takes 210 days until a day comes again. */
    private static final List<Task> COZY = List.of(
            new Task("feed", Items.COOKIE, Module.BUDDY, "Feed your buddy twice", "A fly, a cookie or what it likes best", 2, Stat.FED),
            new Task("set", Items.ARMOR_STAND, Module.BUDDY, "Try a set", "Put on three things that belong together. All sets are on the page of your buddy", 1, Stat.SETS),
            new Task("games", Items.SLIME_BALL, Module.GAMES, "Play small games", "Three rounds. A new record counts twice", 3, Stat.ROUNDS, Stat.RECORDS),
            new Task("shot", Items.SPYGLASS, Module.GALLERY, "Take two screenshots", "With the key for screenshots or in the photo mode", 2, Stat.SHOTS),
            new Task("stroke", Items.FEATHER, Module.BUDDY, "Stroke your buddy", "Go over its fur with the mouse, three times with a little break", 3, Stat.PETTED),
            new Task("outfit", Items.LEATHER_CHESTPLATE, Module.COSMETICS, "Change your outfit", "Three times, with whatever you like", 3, Stat.OUTFITS));
    private static final List<Task> WORLD = List.of(
            new Task("walk", Items.LEATHER_BOOTS, null, "Walk 2 km", "On your own feet", 2000, Stat.WALK),
            new Task("break", Items.IRON_PICKAXE, null, "Break 150 blocks", "Every kind counts", 150, Stat.BROKEN),
            new Task("eat", Items.BREAD, null, "Eat five times", "Food or potions", 5, Stat.EATEN),
            new Task("place", Items.BRICKS, null, "Place 100 blocks", "Every kind counts", 100, Stat.PLACED),
            new Task("travel", Items.COMPASS, null, "Travel 4 km", "On foot, flying, swimming or riding", 4000, Stat.WAY),
            new Task("jump", Items.RABBIT_FOOT, null, "Jump 150 times", "Over something or just like that", 150, Stat.JUMPS),
            new Task("swim", Items.TROPICAL_FISH, null, "Swim 200 blocks", "Every water counts", 200, Stat.SWIM));
    private static final List<Task> FIGHT = List.of(
            new Task("combo", Items.BLAZE_POWDER, null, "Make a combo of 5", "Five hits in a row without being hit. Mobs count too", 5, Stat.COMBO),
            new Task("time", Items.CLOCK, null, "Play for 30 minutes", "The pause menu does not count", 1800, Stat.TIME),
            new Task("hits", Items.IRON_SWORD, null, "Land 40 hits", "Mobs count too", 40, Stat.HITS),
            new Task("levels", Items.EXPERIENCE_BOTTLE, null, "Gain 3 levels", "Mine, fight, fish or smelt", 3, Stat.LEVELS),
            new Task("crits", Items.DIAMOND_SWORD, null, "Land 15 critical hits", "Hit while you are falling. Mobs count too", 15, Stat.CRITS));
    private static final List<Task> WEEKLY = List.of(
            new Task("weekTravel", Items.ELYTRA, null, "Travel 25 km", "On foot, flying, swimming or riding", 25_000, Stat.WAY),
            new Task("weekHits", Items.NETHERITE_SWORD, null, "Land 300 hits", "Mobs count too", 300, Stat.HITS),
            new Task("weekTasks", Items.WRITTEN_BOOK, null, "Finish 10 daily tasks", "There are three every day", 10, Stat.TASKS),
            new Task("weekBlocks", Items.DIAMOND_PICKAXE, null, "Move 2,000 blocks", "Placed and broken ones together", 2000, Stat.PLACED, Stat.BROKEN),
            new Task("weekFeed", Items.CAKE, Module.BUDDY, "Feed your buddy 10 times", "A fly, a cookie or what it likes best", 10, Stat.FED),
            new Task("weekTime", Items.CLOCK, null, "Play for 5 hours", "The pause menu does not count", 18_000, Stat.TIME));

    /** The tasks of today and the one of this week, and the day they are for. */
    private static List<Task> now = List.of();
    private static long nowFor = Long.MIN_VALUE;
    private static int ticks;
    private static long totemAt;
    private static boolean twoTotems;

    static {
        goal("walk", Group.EXPLORER, "Wanderer", "Go on foot", Items.LEATHER_BOOTS, Stat.WALK, 10_000, 100_000, 500_000);
        goal("fly", Group.EXPLORER, "Pilot", "Fly", Items.ELYTRA, Stat.FLY, 25_000, 250_000, 1_000_000);
        goal("swim", Group.EXPLORER, "Swimmer", "Swim", Items.TROPICAL_FISH, Stat.SWIM, 1000, 10_000, 50_000);
        goal("ride", Group.EXPLORER, "Rider", "Ride an animal, a boat or a minecart", Items.SADDLE, Stat.RIDE, 5000, 50_000, 250_000);
        goal("speed", Group.EXPLORER, "Rocket", "Be fast for a whole second", Items.FIREWORK_ROCKET, Stat.SPEED, 200, 330, 600);
        goal("worlds", Group.EXPLORER, "Traveller", "Visit different worlds and servers", Items.COMPASS, () -> Stats.worlds(Period.ALL).size(), 3, 8, 20);

        goal("hits", Group.FIGHTER, "Brawler", "Land hits", Items.IRON_SWORD, Stat.HITS, 100, 2500, 25_000);
        goal("crits", Group.FIGHTER, "Sharp eye", "Land critical hits", Items.DIAMOND_SWORD, Stat.CRITS, 50, 1000, 10_000);
        goal("combo", Group.FIGHTER, "Juggler", "Land hits in a row without being hit", Items.BLAZE_POWDER, Stat.COMBO, 5, 10, 20);
        goal("kills", Group.FIGHTER, "Champion", "Beat players", Items.GOLDEN_SWORD, Stat.KILLS, 5, 50, 500);
        goal("row", Group.FIGHTER, "Unstoppable", "Beat players in a row without dying", Items.NETHERITE_SWORD, Stat.ROW, 3, 7, 15);
        goal("totems", Group.FIGHTER, "Survivor", "Be saved by a totem", Items.TOTEM_OF_UNDYING, Stat.TOTEMS, 1, 25, 250);

        goal("placed", Group.BUILDER, "Mason", "Place blocks", Items.BRICKS, Stat.PLACED, 500, 10_000, 100_000);
        goal("broken", Group.BUILDER, "Miner", "Break blocks", Items.IRON_PICKAXE, Stat.BROKEN, 500, 10_000, 100_000);
        goal("bigPlaced", Group.BUILDER, "Big plans", "Place many blocks on one day", Items.SCAFFOLDING, () -> most(Stat.PLACED), 500, 2000, 6000);
        goal("bigBroken", Group.BUILDER, "Excavator", "Break many blocks on one day", Items.TNT, () -> most(Stat.BROKEN), 1000, 4000, 12_000);
        goal("architect", Group.BUILDER, "Architect", "Days with 100 placed blocks", Items.CRAFTING_TABLE, () -> Stats.daysWith(Stat.PLACED, 100), 5, 25, 100);
        goal("oldMiner", Group.BUILDER, "Old miner", "Days with 100 broken blocks", Items.DIAMOND, () -> Stats.daysWith(Stat.BROKEN, 100), 5, 25, 100);

        goal("things", Group.COLLECTOR, "Trendsetter", "Wear different cosmetics", Items.LEATHER_CHESTPLATE, () -> Stats.saved().things.size(), 10, 60, 200);
        goal("sets", Group.COLLECTOR, "Good match", "Wear different sets", Items.ARMOR_STAND, () -> Stats.saved().sets.size(), 2, 8, Math.min(20, Sets.all().size()));
        goal("outfits", Group.COLLECTOR, "Quick change", "Change your outfit", Items.LOOM, Stat.OUTFITS, 25, 250, 1000);
        goal("shots", Group.COLLECTOR, "Photographer", "Take screenshots", Items.SPYGLASS, Stat.SHOTS, 5, 50, 250);
        goal("levels", Group.COLLECTOR, "Scholar", "Gain levels", Items.EXPERIENCE_BOTTLE, Stat.LEVELS, 10, 100, 1000);
        goal("eaten", Group.COLLECTOR, "Gourmet", "Eat and drink", Items.APPLE, Stat.EATEN, 50, 500, 5000);

        goal("talk", Group.FRIEND, "Chatterbox", "Write messages", Items.PAPER, Stat.MESSAGES, 50, 1000, 10_000);
        goal("mail", Group.FRIEND, "Pen friend", "Get private messages", Items.WRITABLE_BOOK, Stat.MAIL, 10, 200, 2000);
        goal("fed", Group.FRIEND, "Good cook", "Feed your buddy", Items.COOKIE, Stat.FED, 5, 50, 300);
        goal("petted", Group.FRIEND, "Cuddler", "Stroke your buddy", Items.FEATHER, Stat.PETTED, 10, 100, 500);
        goal("buddy", Group.FRIEND, "Best friend", "Bring a buddy to a high level", Items.FROGSPAWN, BuddyCare::best, 5, 15, 30);
        goal("pals", Group.FRIEND, "Big family", "Get to know different buddies", Items.TURTLE_EGG, () -> FroschConfig.get().pet.pals.size(), 3, 12, 30);

        goal("time", Group.FROG, "Pond dweller", "Play", Items.CLOCK, Stat.TIME, 36_000, 360_000, 1_800_000);
        goal("days", Group.FROG, "Regular", "Play on different days", Items.CAKE, Stat.DAYS, 3, 30, 200);
        goal("tasks", Group.FROG, "Busy frog", "Finish daily tasks", Items.WRITTEN_BOOK, Stat.TASKS, 10, 100, 500);
        goal("streak", Group.FROG, "Faithful", "Finish a daily task on days in a row", Items.LEAD, Stat.STREAK, 3, 10, 30);
        goal("games", Group.FROG, "Player one", "Play small games", Items.SLIME_BALL, Stat.ROUNDS, 10, 100, 1000);
        goal("records", Group.FROG, "Record holder", "Set new records in small games", Items.GOLD_INGOT, Stat.RECORDS, 1, 10, 50);

        secret("owl", "Night owl", "Played at four in the morning", "For people who do not sleep", () -> LocalTime.now().getHour() == 4);
        secret("lives", "Nine lives", "Used two totems within a minute", "Once is not enough", () -> twoTotems);
        secret("king", "Royal frog", "Wore the crown of the frog king next to a frog", "A frog needs its king", () -> wears(Slot.HAT, "frogking") && wears(Slot.BUDDY, "frog"));
        secret("sleep", "Lullaby", "Stood still until the buddy fell asleep", "Take a break together", () -> BuddyLife.MINE.mood() == Motion.ASLEEP);
        secret("ball", "Rubber ball", "Jumped 1,000 times on one day", "Do not stay on the ground", () -> Stats.get(Period.TODAY, Stat.JUMPS) >= 1000);
        secret("badDay", "Bad day", "Died ten times on one day", "Tomorrow will be better", () -> Stats.get(Period.TODAY, Stat.DEATHS) >= 10);
        secret("umbrella", "Under one umbrella", "Stood in the rain with a buddy", "Not every day is sunny", () -> BuddyLife.MINE.wet());
        secret("dressed", "Dressed up", "Wore something in every place, and a cape", "More is more", Tasks::fullyDressed);
    }

    private Tasks() {
    }

    private static void goal(String id, Group group, String title, String about, Item item, Stat s, long... levels) {
        group.goals.add(new Goal(id, group, title, about, "", item, s.unit, () -> Stats.get(Period.ALL, s), levels));
    }

    private static void goal(String id, Group group, String title, String about, Item item, LongSupplier value, long... levels) {
        group.goals.add(new Goal(id, group, title, about, "", item, Unit.COUNT, value, levels));
    }

    /** Secrets only happen in a world. */
    private static void secret(String id, String title, String about, String hint, BooleanSupplier found) {
        LongSupplier value = () -> Minecraft.getInstance().player != null && found.getAsBoolean() ? 1 : 0;
        Group.SECRET.goals.add(new Goal(id, Group.SECRET, title, about, hint, Items.NETHER_STAR, Unit.COUNT, value, 1));
    }

    private static long most(Stat s) {
        Stats.Day d = Stats.bestDay(s);
        return d == null ? 0 : d.get(s);
    }

    private static boolean wears(Slot s, String id) {
        return Outfit.mine().id(s).equals(id);
    }

    private static boolean fullyDressed() {
        Outfit mine = Outfit.mine();
        for (Slot s : Slot.values()) if (mine.id(s).isEmpty()) return false;
        return !mine.cape().isEmpty();
    }

    // ---------- what there is ----------

    private static long day() {
        return Stats.date().toEpochDay();
    }

    /** The three tasks of today and the one of this week. The date chooses them, so everybody has the same. */
    public static List<Task> now() {
        long day = day();
        if (day != nowFor) {
            nowFor = day;
            now = List.of(of(COZY, day), of(WORLD, day), of(FIGHT, day), of(WEEKLY, Math.floorDiv(Stats.monday(), 7)));
        }
        return now;
    }

    private static Task of(List<Task> list, long n) {
        return list.get((int) Math.floorMod(n, (long) list.size()));
    }

    /** Days until the next task of the week, 1 on a Sunday. */
    public static int daysLeft() {
        return (int) (Stats.monday() + 7 - day());
    }

    /** Days in a row with at least one daily task. Today only counts if there is one already. */
    public static int streak() {
        int days = Stats.get(Period.TODAY, Stat.TASKS) > 0 ? 1 : 0;
        for (int i = 1; Stats.ago(i, Stat.TASKS) > 0; i++) days++;
        return days;
    }

    /** The badge whose name the player wears as a title, or null. */
    public static Goal title() {
        String id = FroschConfig.get().progress.title;
        if (id.isEmpty()) return null;
        for (Group g : Group.values()) for (Goal goal : g.goals) if (goal.id.equals(id)) return goal.level() > 0 ? goal : null;
        return null;
    }

    /** Wears the name of a badge as a title, or takes it off again. */
    public static void wear(Goal g) {
        ProgressSettings p = FroschConfig.get().progress;
        p.title = g.id.equals(p.title) ? "" : g.id;
        FroschConfig.save();
    }

    // ---------- what is done ----------

    /** Called once when the game starts. */
    public static void init() {
        Moments.listen((what, text) -> {
            if (what != Moment.TOTEM) return;
            long at = System.currentTimeMillis();
            twoTotems |= at - totemAt < MINUTE;
            totemAt = at;
        });
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        ProgressSettings p = FroschConfig.get().progress;
        if (++ticks % 20 == 0 && p.tasks && p.counts) check();
    }

    /** Looks once a second if something is done. Only one thing at a time, so that every notification can be read. */
    private static void check() {
        for (Task t : now()) {
            if (t.done() || t.value() < t.amount) continue;
            finish(t);
            return;
        }
        for (Group group : Group.values()) {
            for (Goal g : group.goals) {
                int level = g.level();
                if (level == g.levels.length || g.value.getAsLong() < g.levels[level]) continue;
                reach(g, level + 1);
                return;
            }
        }
    }

    private static void finish(Task t) {
        Stats.Saved saved = Stats.saved();
        int flies = t.pays();
        String title = "Task done";
        if (t.weekly()) {
            saved.doneWeek = Stats.monday();
            title = "Task of the week done";
        } else {
            if (saved.doneOn != day()) saved.done.clear();
            saved.doneOn = day();
            saved.done.add(t.id);
            Stats.add(Stat.TASKS, 1);
            Stats.add(Stat.STREAK, streak());
            if (saved.done.size() == 3) {
                title = "All tasks of today done";
                flies += ALL_THREE;
            }
        }
        reward(t.title, title, t.title, flies, t.stack());
    }

    private static void reach(Goal g, int level) {
        Stats.saved().goals.computeIfAbsent(g.id, k -> new ArrayList<>()).add(day());
        boolean secret = g.group == Group.SECRET;
        reward(secret ? g.title : g.title + " in " + LEVELS[level].toLowerCase(Locale.ROOT), secret ? "Secret found: " + g.title : LEVELS[level] + " badge: " + g.title,
                secret || g.levels[level - 1] == 1 ? g.about : g.about + ": " + g.unit.show(g.levels[level - 1]), g.pays(level), Icons.of(g.item));
    }

    /** name is what the buddy writes into its diary, the rest is for the notification. */
    private static void reward(String name, String title, String text, int flies, ItemStack stack) {
        Stats.changed();
        BuddyCare.addFlies(flies);
        if (FroschConfig.get().progress.tells) Toasts.show(title, text + ". +" + flies + " flies", stack);
        Moments.happened(Moment.TASK, name);
    }
}
