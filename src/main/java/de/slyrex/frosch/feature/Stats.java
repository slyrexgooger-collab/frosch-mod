package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Sets;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.feature.Moments.Moment;
import de.slyrex.frosch.ui.Icon;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Counts what the player does: for every day, for this week and for all time. Only the own doings count. The numbers
 * are in config/froschmod-stats.json, together with what {@link Tasks} has to remember.
 */
public final class Stats {
    /** How a number is written. */
    public enum Unit {
        COUNT, TIME, WAY, SPEED;

        /** For example "3 h 20 min", "12.4 km" or "1,234". Ways are saved in blocks, times in seconds, speeds in tenths. */
        public String show(long n) {
            return switch (this) {
                case TIME -> n < 3600 ? n / 60 + " min" : n < 36_000 ? n / 3600 + " h " + n / 60 % 60 + " min" : grouped(n / 3600) + " h";
                case WAY -> n < 1000 ? n + " m" : n < 100_000 && n % 1000 != 0 ? String.format(Locale.ROOT, "%.1f km", n / 1000.0) : grouped(n / 1000) + " km";
                case SPEED -> n % 10 == 0 ? n / 10 + " m/s" : n / 10 + "." + n % 10 + " m/s";
                case COUNT -> grouped(n);
            };
        }

        private static String grouped(long n) {
            return n < 1000 ? "" + n : String.format(Locale.ENGLISH, "%,d", n);
        }
    }

    /** The groups in the list of all numbers. */
    public enum Area {
        LIVING("Everyday"), MOVING("On the move"), BUILDING("Blocks"), FIGHTING("Fights"), FROG("Frosch Mod");

        public final String title;

        Area(String title) {
            this.title = title;
        }
    }

    /** Everything that is counted. The names are in the file, so they stay as they are. */
    public enum Stat {
        TIME(Area.LIVING, "Time played", Icon.CLOCK, Unit.TIME, false),
        DAYS(Area.LIVING, "Days played", Icon.FLAG),
        EATEN(Area.LIVING, "Meals and drinks", Icon.SMILE),
        LEVELS(Area.LIVING, "Levels gained", Icon.STAR),
        MESSAGES(Area.LIVING, "Messages written", Icon.CHAT),
        MAIL(Area.LIVING, "Private messages", Icon.BELL),
        SHOTS(Area.LIVING, "Screenshots", Icon.CAMERA),

        WAY(Area.MOVING, "Distance", Icon.COMPASS, Unit.WAY, false),
        WALK(Area.MOVING, "On foot", Icon.PLACE, Unit.WAY, false),
        FLY(Area.MOVING, "Flying", Icon.SEND, Unit.WAY, false),
        SWIM(Area.MOVING, "Swimming", Icon.DROP, Unit.WAY, false),
        RIDE(Area.MOVING, "Riding", Icon.MOVE, Unit.WAY, false),
        SPEED(Area.MOVING, "Top speed", Icon.BOLT, Unit.SPEED, true),
        JUMPS(Area.MOVING, "Jumps", Icon.EXPAND),
        PORTALS(Area.MOVING, "Dimension changes", Icon.REFRESH),

        PLACED(Area.BUILDING, "Blocks placed", Icon.BOX),
        BROKEN(Area.BUILDING, "Blocks broken", Icon.TOOLS),

        HITS(Area.FIGHTING, "Hits", Icon.SWORD),
        CRITS(Area.FIGHTING, "Critical hits", Icon.TARGET),
        COMBO(Area.FIGHTING, "Best combo", Icon.FLAME, Unit.COUNT, true),
        KILLS(Area.FIGHTING, "Players beaten", Icon.TROPHY),
        ROW(Area.FIGHTING, "Wins in a row", Icon.STAR_ON, Unit.COUNT, true),
        DEATHS(Area.FIGHTING, "Deaths", Icon.SKULL),
        TOTEMS(Area.FIGHTING, "Totems used", Icon.SHIELD),

        TASKS(Area.FROG, "Daily tasks done", Icon.CHECK),
        STREAK(Area.FROG, "Days in a row with a task", Icon.FLAME, Unit.COUNT, true),
        ROUNDS(Area.FROG, "Small games", Icon.GAMEPAD),
        RECORDS(Area.FROG, "Records in games", Icon.TROPHY),
        FED(Area.FROG, "Buddy fed", Icon.GIFT),
        PETTED(Area.FROG, "Buddy stroked", Icon.PAW),
        OUTFITS(Area.FROG, "Outfit changes", Icon.SHIRT),
        SETS(Area.FROG, "Sets put on", Icon.LAYERS);

        public final Area area;
        public final String title;
        public final Icon icon;
        public final Unit unit;
        /** The highest number counts, and not all of them together. */
        public final boolean best;

        Stat(Area area, String title, Icon icon) {
            this(area, title, icon, Unit.COUNT, false);
        }

        Stat(Area area, String title, Icon icon, Unit unit, boolean best) {
            this.area = area;
            this.title = title;
            this.icon = icon;
            this.unit = unit;
            this.best = best;
        }

        private long with(long a, long b) {
            return best ? Math.max(a, b) : a + b;
        }
    }

    public enum Period {
        TODAY("Today"), WEEK("This week"), ALL("All time");

        public final String title;

        Period(String title) {
            this.title = title;
        }
    }

    /** What happened on one day, or on all days together. */
    public static final class Day {
        /** The numbers by the name of their Stat, only for the file. */
        private Map<String, Long> counts = new TreeMap<>();
        /** Seconds in every world and on every server. */
        private Map<String, Long> worlds = new TreeMap<>();
        private transient long[] n = new long[Stat.values().length];
        /** Days since 1970. */
        private transient long at;

        public long get(Stat s) {
            return n[s.ordinal()];
        }

        public LocalDate date() {
            return LocalDate.ofEpochDay(at);
        }

        private void read(long at) {
            this.at = at;
            if (counts == null) counts = new TreeMap<>();
            if (worlds == null) worlds = new TreeMap<>();
            for (Stat s : Stat.values()) {
                Long v = counts.get(s.name());
                n[s.ordinal()] = v == null ? 0 : Math.max(0, v);
            }
        }

        /** The same day with everything that belongs into the file. It is written while this one goes on counting. */
        private Day copy() {
            Day d = new Day();
            d.at = at;
            d.n = n.clone();
            for (Stat s : Stat.values()) if (get(s) != 0) d.counts.put(s.name(), get(s));
            d.worlds.putAll(worlds);
            return d;
        }
    }

    /** The file. */
    static final class Saved {
        private Day all = new Day();
        /** By date, for example 2026-12-25. Today is one of them. */
        private TreeMap<String, Day> days = new TreeMap<>();
        /** For every goal the days (since 1970) on which its levels were reached. */
        TreeMap<String, List<Long>> goals = new TreeMap<>();
        /** Everything and every set that was worn at least once. */
        TreeSet<String> things = new TreeSet<>(), sets = new TreeSet<>();
        /** The daily tasks that are done and the day they belong to, and the last week whose task is done. */
        List<String> done = new ArrayList<>();
        long doneOn, doneWeek;

        /** The file can be edited by hand. */
        private void check() {
            if (all == null) all = new Day();
            if (days == null) days = new TreeMap<>();
            if (goals == null) goals = new TreeMap<>();
            if (things == null) things = new TreeSet<>();
            if (sets == null) sets = new TreeSet<>();
            if (done == null) done = new ArrayList<>();
            goals.values().removeIf(l -> l == null || l.contains(null));
            all.read(0);
            days.entrySet().removeIf(e -> {
                try {
                    e.getValue().read(LocalDate.parse(e.getKey()).toEpochDay());
                    return false;
                } catch (DateTimeException | NullPointerException broken) {
                    return true;
                }
            });
        }

        private Saved copy() {
            Saved s = new Saved();
            s.all = all.copy();
            s.days.putAll(days);
            s.days.put(key(today.at), today.copy());
            goals.forEach((id, l) -> s.goals.put(id, List.copyOf(l)));
            s.things.addAll(things);
            s.sets.addAll(sets);
            s.done.addAll(done);
            s.doneOn = doneOn;
            s.doneWeek = doneWeek;
            return s;
        }
    }

    /** A click with a block in the hand: what was there and next to it before. */
    private record Click(Item item, BlockPos at, BlockState was, BlockPos next, BlockState nextWas) {
    }

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod-stats.json");
    private static final int MOST_DAYS = 400, MOST_WORLDS = 200;
    private static final long MINUTE = 60_000;
    /** Blocks in one tick: whoever moves farther was teleported. */
    private static final double TELEPORT = 8;
    private static final Set<String> WHISPERS = Set.of("msg", "tell", "w", "whisper", "m", "r", "reply", "message", "dm", "pm");

    private static Saved saved = new Saved();
    private static Day today = new Day();
    /** This week without today. */
    private static long[] week = new long[Stat.values().length];

    private static LocalPlayer last;
    private static double lastX, lastY, lastZ;
    private static boolean onGround;
    /** What is left of the ways until it is a whole block, and the way in this second. */
    private static final double[] rest = new double[Stat.values().length];
    private static double second;
    private static Click click;
    private static int ticks, version;
    /** The outfit of a second ago and its set. */
    private static Outfit outfit;
    private static String set;

    /** Whether there is something new for the file, when it was written, and how often. */
    private static boolean changed;
    private static long savedAt;
    private static int saves, written;

    private Stats() {
    }

    /** Called once when the game starts. */
    public static void init() {
        load();
        Moments.listen((moment, text) -> happened(moment));
        ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> add(Stat.BROKEN, 1));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            // the world of a single player asks here too, from its own thread
            if (level.isClientSide() && player == Minecraft.getInstance().player && player.getItemInHand(hand).getItem() instanceof BlockItem item) {
                BlockPos at = hit.getBlockPos(), next = at.relative(hit.getDirection());
                click = new Click(item, at, level.getBlockState(at), next, level.getBlockState(next));
            }
            return InteractionResult.PASS;
        });
        ClientSendMessageEvents.CHAT.register(text -> add(Stat.MESSAGES, 1));
        ClientSendMessageEvents.COMMAND.register(text -> {
            int end = text.indexOf(' ');
            if (end > 0 && WHISPERS.contains(text.substring(0, end).toLowerCase(Locale.ROOT))) add(Stat.MESSAGES, 1);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> save(true));
    }

    private static boolean counts() {
        return FroschConfig.get().progress.counts;
    }

    // ---------- counting ----------

    /** Counts something up. Other features may call it for things that only they know. */
    public static void add(Stat s, long n) {
        if (n <= 0 || !counts()) return;
        today.n[s.ordinal()] = s.with(today.get(s), n);
        saved.all.n[s.ordinal()] = s.with(saved.all.get(s), n);
        changed = true;
    }

    /** A round of a small game is over. */
    public static void played() {
        add(Stat.ROUNDS, 1);
    }

    private static void happened(Moment what) {
        switch (what) {
            case HIT, CRIT -> {
                add(Stat.HITS, 1);
                if (what == Moment.CRIT) add(Stat.CRITS, 1);
                add(Stat.COMBO, Hits.combo());
            }
            case KILL -> {
                add(Stat.KILLS, 1);
                add(Stat.ROW, Hits.row());
            }
            case DEATH -> add(Stat.DEATHS, 1);
            case TOTEM -> add(Stat.TOTEMS, 1);
            case EAT -> add(Stat.EATEN, 1);
            case LEVEL_UP -> add(Stat.LEVELS, 1);
            case MESSAGE -> add(Stat.MAIL, 1);
            case SCREENSHOT -> add(Stat.SHOTS, 1);
            case DIMENSION -> add(Stat.PORTALS, 1);
            case OUTFIT -> add(Stat.OUTFITS, 1);
            case RECORD -> add(Stat.RECORDS, 1);
            case PET -> add(Stat.PETTED, 1);
            case FED -> add(Stat.FED, 1);
            case LEAVE -> save(false);
            default -> {
            }
        }
    }

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        LocalPlayer me = mc.player;
        boolean plays = me != null && !mc.isPaused();
        if (plays) {
            placed(mc);
            move(mc, me);
        } else click = null;
        if (++ticks % 20 == 0) everySecond(plays);
    }

    private static void everySecond(boolean plays) {
        version++;
        long now = LocalDate.now().toEpochDay();
        if (now != today.at) turn(now);
        if (plays && counts()) {
            if (today.get(Stat.TIME) == 0) add(Stat.DAYS, 1);
            add(Stat.TIME, 1);
            add(Stat.SPEED, Math.round(second * 10));
            String world = Session.world();
            if (!world.isEmpty()) {
                today.worlds.merge(world, 1L, Long::sum);
                saved.all.worlds.merge(world, 1L, Long::sum);
            }
        }
        second = 0;
        if (counts()) worn();
        if (System.currentTimeMillis() - savedAt > MINUTE) save(false);
    }

    /** Adds the way since the last tick to the right kind of moving. */
    private static void move(Minecraft mc, LocalPlayer me) {
        double x = me.getX(), y = me.getY(), z = me.getZ(), up = y - lastY, flat = Math.hypot(x - lastX, z - lastZ);
        boolean ground = me.onGround(), jumped = onGround && !ground && me.getDeltaMovement().y > 0 && mc.options.keyJump.isDown();
        lastX = x;
        lastY = y;
        lastZ = z;
        onGround = ground;
        if (me != last) {
            // a new body: after joining, dying and in another dimension
            last = me;
            return;
        }
        if (me.isSpectator() || flat > TELEPORT || Math.abs(up) > TELEPORT) return;
        if (jumped) add(Stat.JUMPS, 1);
        Stat kind = me.isPassenger() ? Stat.RIDE : me.isFallFlying() || me.getAbilities().flying ? Stat.FLY : me.isInWater() ? Stat.SWIM : Stat.WALK;
        second += flat;
        double way = rest[kind.ordinal()] + (kind == Stat.WALK ? flat : Math.hypot(flat, up));
        long whole = (long) way;
        rest[kind.ordinal()] = way - whole;
        add(kind, whole);
        add(Stat.WAY, whole);
    }

    /** Whether the last click has put a block into the world. */
    private static void placed(Minecraft mc) {
        Click c = click;
        click = null;
        if (c == null || mc.level == null) return;
        if (isNew(mc.level.getBlockState(c.at), c.was, c.item) || isNew(mc.level.getBlockState(c.next), c.nextWas, c.item)) add(Stat.PLACED, 1);
    }

    private static boolean isNew(BlockState now, BlockState was, Item item) {
        return now != was && now.getBlock().asItem() == item;
    }

    /** Remembers what was worn, and counts when another set is put on. */
    private static void worn() {
        Outfit mine = Outfit.mine();
        if (mine == outfit) return;
        for (Slot s : Slot.values()) if (!mine.id(s).isEmpty()) changed |= saved.things.add(s + " " + mine.id(s));
        if (!mine.cape().isEmpty()) changed |= saved.things.add("CAPE " + mine.cape());
        Sets.Found f = Sets.of(mine::id);
        String now = f == null ? "" : f.set().title();
        if (!now.isEmpty()) {
            changed |= saved.sets.add(now);
            // the one from the last time the game ran is not new
            if (outfit != null && !now.equals(set)) add(Stat.SETS, 1);
        }
        outfit = mine;
        set = now;
    }

    // ---------- what the numbers are ----------

    public static long get(Period p, Stat s) {
        return switch (p) {
            case TODAY -> today.get(s);
            case WEEK -> s.with(week[s.ordinal()], today.get(s));
            case ALL -> saved.all.get(s);
        };
    }

    /** Changes once a second, so that pages know when to write their numbers again. */
    public static int version() {
        return version;
    }

    public static LocalDate date() {
        return today.date();
    }

    /** The first day of this week, a Monday, in days since 1970. The first of January 1970 was a Thursday. */
    static long monday() {
        return today.at - Math.floorMod(today.at + 3, 7);
    }

    /** What was so many days ago; 0 if nothing is known about that day. */
    public static long ago(int days, Stat s) {
        Day d = saved.days.get(key(today.at - days));
        return d == null ? 0 : d.get(s);
    }

    /** The day with the highest number, or null if there is none. */
    public static Day bestDay(Stat s) {
        Day best = null;
        for (Day d : saved.days.values()) if (d.get(s) > (best == null ? 0 : best.get(s))) best = d;
        return best;
    }

    /** On how many days the number was at least this high. */
    static long daysWith(Stat s, long n) {
        return saved.days.values().stream().filter(d -> d.get(s) >= n).count();
    }

    /** Seconds in every world and on every server. */
    public static Map<String, Long> worlds(Period p) {
        if (p != Period.WEEK) return p == Period.ALL ? saved.all.worlds : today.worlds;
        Map<String, Long> sum = new TreeMap<>();
        for (Day d : saved.days.tailMap(key(monday())).values()) d.worlds.forEach((world, n) -> sum.merge(world, n, Long::sum));
        return sum;
    }

    static Saved saved() {
        return saved;
    }

    /** Something in {@link #saved()} is different now. */
    static void changed() {
        changed = true;
    }

    // ---------- days and the file ----------

    private static String key(long day) {
        return LocalDate.ofEpochDay(day).toString();
    }

    /** Another day begins: the old one is put away, and this week is added up again. */
    private static void turn(long day) {
        if (saved.days.containsKey(key(today.at))) saved.days.put(key(today.at), today.copy());
        saved.days.values().removeIf(d -> d.at != day && d.get(Stat.TIME) == 0);
        today = saved.days.computeIfAbsent(key(day), k -> new Day());
        today.at = day;
        while (saved.days.size() > MOST_DAYS) saved.days.pollFirstEntry();
        week = new long[Stat.values().length];
        for (Day d : saved.days.tailMap(key(monday())).values()) {
            if (d.at >= day) continue;
            for (Stat s : Stat.values()) week[s.ordinal()] = s.with(week[s.ordinal()], d.get(s));
        }
        Map<String, Long> worlds = saved.all.worlds;
        while (worlds.size() > MOST_WORLDS) worlds.remove(worlds.entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow().getKey());
    }

    /** Forgets all numbers. Badges stay. */
    public static void reset() {
        saved.all = new Day();
        saved.days.clear();
        today = new Day();
        turn(LocalDate.now().toEpochDay());
        version++;
        changed = true;
        save(false);
    }

    private static void load() {
        if (Files.exists(FILE)) {
            try {
                Saved file = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Saved.class);
                if (file != null) {
                    file.check();
                    saved = file;
                }
            } catch (IOException | RuntimeException e) {
                FroschClient.LOG.warn("Could not read the statistics, they start again", e);
                keepBroken();
            }
        }
        savedAt = System.currentTimeMillis();
        turn(LocalDate.now().toEpochDay());
    }

    /** The unreadable file stays next to the new one, so that it can be repaired. */
    private static void keepBroken() {
        try {
            Files.copy(FILE, FILE.resolveSibling("froschmod-stats.broken.json"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not keep the broken statistics", e);
        }
    }

    /** Writes the file if there is something new: on the side while playing, at once when the game closes. */
    private static void save(boolean closing) {
        savedAt = System.currentTimeMillis();
        if (!changed) return;
        changed = false;
        Saved copy = saved.copy();
        int number = ++saves;
        if (closing) {
            write(copy, number);
            return;
        }
        Thread t = new Thread(() -> write(copy, number), "Frosch-Stats");
        t.setDaemon(true);
        t.start();
    }

    private static synchronized void write(Saved copy, int number) {
        // a newer one was faster
        if (number < written) return;
        written = number;
        try {
            Files.createDirectories(FILE.getParent());
            Path fresh = FILE.resolveSibling("froschmod-stats.json.tmp");
            Files.writeString(fresh, GSON.toJson(copy), StandardCharsets.UTF_8);
            Files.move(fresh, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not save the statistics: {}", e.toString());
        }
    }
}
