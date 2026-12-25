package de.slyrex.frosch.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.config.ClosetSettings;
import de.slyrex.frosch.config.HudSettings.Layout;
import de.slyrex.frosch.config.ProfileSettings;
import de.slyrex.frosch.config.ProfileSettings.Rule;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.ProfileParts.Area;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.ui.Design;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

/**
 * Saves everything the player has set under a name, brings it back with one click, and switches by itself by server, dimension or time.
 * What was there before can always be brought back, also after a restart. The profiles are in config/froschmod/profiles.json.
 */
public final class Profiles {
    public static final int MOST = 40, NAME = 24;
    /** How many times the player can go back. */
    private static final int STEPS = 10;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod").resolve("profiles.json");
    private static final String[] ICONS = {"ender_chest", "netherite_sword", "bricks", "ender_eye", "cherry_sapling", "spyglass", "snowball", "blaze_powder"};

    /** Everything the player has set, under a name. */
    public static final class Profile {
        /** Never changes, so that keys and rules find it under a new name too. Only saved profiles have one. */
        public String id = "";
        public String name = "", icon = "ender_chest";
        /** One sentence; only the ideas have it. */
        public transient String about = "";
        /** Name of a setting -> value, see ProfileParts. It is never changed, only replaced. */
        public JsonObject values = new JsonObject();
        /** Names of areas that are saved but left alone when the profile is used. */
        public List<String> off = new ArrayList<>();
        /** It is only about some settings and not about whole areas. */
        public boolean some;
        /** The values before the player saved over them; empty = there are none. Never null, because Gson could not read that again. */
        public JsonObject older = new JsonObject();
    }

    /** When a rule is on. */
    public enum When {
        PLACE("Server or world", "While you are there", Items.COMPASS),
        SINGLE("Singleplayer", "In all of your own worlds", Items.GRASS_BLOCK),
        NETHER("Nether", "While you are there", Items.NETHERRACK),
        END("The End", "While you are there", Items.END_STONE),
        NIGHT("Night", "From sunset until the morning", Items.CLOCK),
        THIRD("Third person", "While you see yourself (F5)", Items.ARMOR_STAND);

        public final String title, about;
        private final Item item;
        private ItemStack icon;

        When(String title, String about, Item item) {
            this.title = title;
            this.about = about;
            this.item = item;
        }

        public ItemStack icon() {
            if (icon == null) icon = Icons.of(item);
            return icon;
        }

        /** What a saved rule says; an unknown word can only come from a newer version. */
        public static When of(Rule r) {
            for (When w : values()) if (w.name().equals(r.when)) return w;
            return null;
        }
    }

    /** The settings before a profile was used. */
    private static final class Step {
        String name = "", active = "";
        JsonObject values = new JsonObject();
    }

    /** The rule that is on, and the settings from before it. */
    private static final class Held {
        String rule = "", use = "", active = "";
        boolean textures;
        JsonObject values = new JsonObject();
    }

    private static final class Store {
        List<Profile> list = new ArrayList<>();
        /** The profile that was used or saved last. */
        String active = "";
        List<Step> steps = new ArrayList<>();
        Held held;
    }

    /** What saved values say, so that nobody has to read them again in every frame. */
    private record Known(Map<String, String> texts, Set<Area> areas) {
    }

    /** What is different between a profile and now: how much in each area, and what. */
    private record Diff(int[] counts, Map<Area, Set<String>> titles) {
    }

    private static final Map<JsonObject, Known> KNOWN = new IdentityHashMap<>();
    private static final Map<Profile, Diff> DIFFS = new IdentityHashMap<>();
    private static Map<String, String> now = new HashMap<>();
    private static long looked;

    private static Store store = new Store();
    /** Ticks until the file is written, 0 = nothing changed. */
    private static int unsaved;
    private static int ticks, away;
    /** A rule the player does not want right now. It stays away until it has ended once. */
    private static String quiet = "";

    private Profiles() {
    }

    /** Called once when the game starts. */
    public static void init() {
        ProfileSettings s = settings();
        s.rules.removeIf(r -> r == null || r.id == null || r.when == null || r.place == null || r.use == null);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            if (unsaved > 0) write();
        });
        if (!Files.exists(FILE)) return;
        try {
            Store read = ProfileParts.GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Store.class);
            if (read != null) store = read;
        } catch (IOException | RuntimeException e) {
            FroschClient.LOG.warn("Could not read the profiles", e);
            try {
                Files.copy(FILE, FILE.resolveSibling("profiles.broken.json"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException again) {
                FroschClient.LOG.warn("Could not keep the broken profiles", again);
            }
        }
        if (store.list == null) store.list = new ArrayList<>();
        if (store.steps == null) store.steps = new ArrayList<>();
        if (store.active == null) store.active = "";
        store.list.removeIf(p -> p == null || p.id == null || p.id.isEmpty() || p.name == null || p.icon == null || p.values == null);
        for (Profile p : store.list) if (p.off == null) p.off = new ArrayList<>();
        store.steps.removeIf(t -> t == null || t.values == null || t.name == null || t.active == null);
        if (store.held != null && (store.held.values == null || store.held.rule == null || store.held.use == null || store.held.active == null)) store.held = null;
    }

    private static ProfileSettings settings() {
        return FroschConfig.get().profiles;
    }

    /** Something about the list changed. It is written a second later, because names change with every letter. */
    public static void save() {
        unsaved = 20;
    }

    private static void write() {
        unsaved = 0;
        try {
            Files.createDirectories(FILE.getParent());
            // written next to it first: a crash while writing must not cost all profiles
            Path fresh = FILE.resolveSibling("profiles.json.tmp");
            Files.writeString(fresh, ProfileParts.GSON.toJson(store), StandardCharsets.UTF_8);
            Files.move(fresh, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not save the profiles", e);
        }
    }

    // ---------- the list ----------

    public static List<Profile> list() {
        return store.list;
    }

    public static Profile byId(String id) {
        for (Profile p : store.list) if (p.id.equals(id)) return p;
        return null;
    }

    /** The profile that was used last, or null. Something may have been changed since then. */
    public static Profile current() {
        return byId(store.active);
    }

    public static ItemStack icon(Profile p) {
        return MyLooks.icon(p.icon);
    }

    static String name(String wish) {
        String s = wish.strip();
        return s.length() > NAME ? s.substring(0, NAME).strip() : s;
    }

    /** The name with a number behind it when there is such a profile already. */
    private static String free(String wish) {
        String name = wish;
        for (int n = 2; taken(name); n++) name = wish.substring(0, Math.min(wish.length(), NAME - 3)) + " " + n;
        return name;
    }

    private static boolean taken(String name) {
        return store.list.stream().anyMatch(p -> p.name.equalsIgnoreCase(name));
    }

    /** Adds a profile to the list. Null when there is no room for it. */
    public static Profile add(Profile p) {
        if (store.list.size() >= MOST) return null;
        do p.id = Integer.toString(ThreadLocalRandom.current().nextInt(1 << 20, 1 << 30), 36);
        while (byId(p.id) != null);
        p.name = free(p.name);
        store.list.add(p);
        save();
        return p;
    }

    /** Saves everything as it is right now. */
    public static Profile create() {
        Profile p = new Profile();
        p.name = "Profile " + (store.list.size() + 1);
        p.icon = ICONS[store.list.size() % ICONS.length];
        p.values = ProfileParts.now(EnumSet.allOf(Area.class));
        if (add(p) == null) return null;
        store.active = p.id;
        looked = 0;
        return p;
    }

    public static Profile copy(Profile of) {
        Profile p = new Profile();
        p.name = of.name;
        p.icon = of.icon;
        p.values = of.values;
        p.some = of.some;
        p.off = new ArrayList<>(of.off);
        return add(p);
    }

    /** Puts the settings of now into a profile. {@link #older} brings back what was in it before. */
    public static void update(Profile p) {
        Set<Area> areas = EnumSet.noneOf(Area.class);
        for (Area a : Area.values()) if (has(p, a)) areas.add(a);
        JsonObject fresh = p.values.deepCopy();
        if (p.some) for (String path : p.values.keySet()) renew(fresh, path, areas);
        else ProfileParts.now(areas).entrySet().forEach(e -> fresh.add(e.getKey(), e.getValue()));
        p.older = p.values;
        p.values = fresh;
        looked = 0;
        save();
    }

    private static void renew(JsonObject values, String path, Set<Area> areas) {
        Area a = ProfileParts.area(path);
        if (a != null && areas.contains(a)) values.add(path, ProfileParts.now(path));
    }

    /** Changes places with the version before the last {@link #update}. */
    public static void older(Profile p) {
        if (p.older.size() == 0) return;
        JsonObject now = p.values;
        p.values = p.older;
        p.older = now;
        looked = 0;
        save();
    }

    public static void delete(Profile p) {
        store.list.remove(p);
        save();
    }

    // ---------- areas ----------

    private static Known known(JsonObject values) {
        if (KNOWN.size() > 4 * MOST) KNOWN.clear();
        return KNOWN.computeIfAbsent(values, v -> {
            Known k = new Known(new HashMap<>(), EnumSet.noneOf(Area.class));
            v.entrySet().forEach(e -> {
                Area a = ProfileParts.area(e.getKey());
                if (a == null) return;
                k.areas.add(a);
                k.texts.put(e.getKey(), ProfileParts.text(e.getValue()));
            });
            return k;
        });
    }

    /** The area is saved in the profile, maybe turned off. */
    public static boolean holds(Profile p, Area a) {
        return known(p.values).areas.contains(a);
    }

    /** The profile changes this area when it is used. */
    public static boolean has(Profile p, Area a) {
        return holds(p, a) && !p.off.contains(a.name());
    }

    /** Turns an area of a profile on or off. One that was never saved is taken from the settings of now. */
    public static void area(Profile p, Area a, boolean on) {
        p.off.remove(a.name());
        if (!on) p.off.add(a.name());
        else if (!holds(p, a)) {
            JsonObject more = p.values.deepCopy();
            ProfileParts.now(EnumSet.of(a)).entrySet().forEach(e -> more.add(e.getKey(), e.getValue()));
            p.values = more;
        }
        looked = 0;
        save();
    }

    /** The values of all areas that are on. */
    private static JsonObject on(Profile p) {
        JsonObject out = new JsonObject();
        p.values.entrySet().forEach(e -> {
            Area a = ProfileParts.area(e.getKey());
            if (a != null && !p.off.contains(a.name())) out.add(e.getKey(), e.getValue());
        });
        return out;
    }

    // ---------- what is different ----------

    /** Compares with the settings of now, but only twice a second. */
    private static Diff diff(Profile p) {
        long time = System.currentTimeMillis();
        if (time - looked > 500) {
            looked = time;
            DIFFS.clear();
            Map<String, String> texts = new HashMap<>();
            ProfileParts.now(EnumSet.allOf(Area.class)).entrySet().forEach(e -> texts.put(e.getKey(), ProfileParts.text(e.getValue())));
            now = texts;
        }
        return DIFFS.computeIfAbsent(p, k -> {
            Diff d = new Diff(new int[Area.values().length], new EnumMap<>(Area.class));
            known(k.values).texts.forEach((path, text) -> {
                if (text.equals(now.get(path))) return;
                Area a = ProfileParts.area(path);
                d.counts[a.ordinal()]++;
                d.titles.computeIfAbsent(a, i -> new LinkedHashSet<>()).add(ProfileParts.title(path));
            });
            return d;
        });
    }

    /** How many settings of an area would change. */
    public static int changes(Profile p, Area a) {
        return has(p, a) ? diff(p).counts[a.ordinal()] : 0;
    }

    public static int changes(Profile p) {
        int n = 0;
        for (Area a : Area.values()) n += changes(p, a);
        return n;
    }

    /** The first of them by their names, for a tooltip. */
    public static String changed(Profile p, Area a) {
        List<String> all = new ArrayList<>(diff(p).titles.getOrDefault(a, Set.of()));
        return String.join(", ", all.subList(0, Math.min(6, all.size()))) + (all.size() > 6 ? " and more" : "");
    }

    // ---------- pictures ----------

    /** The design of the menu in a profile, or null when it brings none. */
    public static Design design(Profile p) {
        return has(p, Area.MENU) && p.values.has("accent") ? ProfileCodes.design(p.values) : null;
    }

    public static Layout layout(Profile p) {
        return has(p, Area.HUD) ? ProfileParts.layout(ProfileParts.filled(p.values)) : null;
    }

    public static Outfit outfit(Profile p) {
        return has(p, Area.OUTFIT) && p.values.has("hat") ? ProfileParts.outfit(ProfileParts.filled(p.values)) : null;
    }

    // ---------- using ----------

    public static void use(Profile p) {
        release();
        JsonObject values = on(p);
        Step s = new Step();
        s.name = p.name;
        s.active = store.active;
        values.keySet().forEach(path -> s.values.add(path, ProfileParts.now(path)));
        store.steps.add(s);
        if (store.steps.size() > STEPS) store.steps.remove(0);
        store.active = p.id;
        put(values);
        write();
    }

    /** The profile after the one that is in use. */
    public static Profile next() {
        if (store.list.isEmpty()) return null;
        Profile p = store.list.get((store.list.indexOf(current()) + 1) % store.list.size());
        use(p);
        return p;
    }

    public static boolean canUndo() {
        return store.held != null || !store.steps.isEmpty();
    }

    /** What the next {@link #undo} takes back. */
    public static String undoes() {
        return store.held != null ? nameOf(store.held.use) : store.steps.isEmpty() ? "" : store.steps.get(store.steps.size() - 1).name;
    }

    /** Brings back what was there before the last profile, or before the rule that is on. */
    public static void undo() {
        if (store.held != null) {
            release();
            return;
        }
        if (store.steps.isEmpty()) return;
        Step s = store.steps.remove(store.steps.size() - 1);
        store.active = s.active;
        put(s.values);
        write();
    }

    /** Writes values into the settings. Only what is different is touched, so that textures are not loaded again for nothing. */
    private static void put(JsonObject values) {
        FroschConfig c = FroschConfig.get();
        boolean mixed = false;
        List<String> packs = null;
        for (Map.Entry<String, JsonElement> e : values.entrySet()) {
            JsonElement was = ProfileParts.now(e.getKey());
            if (was == null || ProfileParts.text(was).equals(ProfileParts.text(e.getValue()))) continue;
            if (e.getKey().equals(ProfileParts.PACKS)) {
                packs = new ArrayList<>();
                for (JsonElement p : e.getValue().getAsJsonArray()) packs.add(p.getAsString());
            } else if (ProfileParts.SETTINGS.get(e.getKey()).write(c, e.getValue())) mixed |= ProfileParts.area(e.getKey()) == Area.TEXTURES;
        }
        c.fillGaps();
        FroschConfig.save();
        Gfx.applyTheme();
        Looks.applyHitColor();
        if (packs != null) MyLooks.usePacks(packs, mixed);
        else if (mixed) TextureMixer.buildAsync();
        looked = 0;
    }

    // ---------- switching by itself ----------

    /** Called every tick, also in the main menu (then mc.player is null). */
    public static void tick(Minecraft mc) {
        if (unsaved > 0 && --unsaved == 0) write();
        if (++ticks % 5 != 0 || settings().rules.isEmpty() && store.held == null) return;
        // between two worlds there is no player for a moment, and that is no reason to change everything twice
        away = mc.player == null ? away + 1 : 0;
        if (away > 0 && away < 8) return;
        Rule next = settings().automatic ? fitting(mc) : null;
        if (next != null && next.id.equals(quiet)) return;
        quiet = "";
        Held h = store.held;
        if (next == null ? h != null : h == null || !h.rule.equals(next.id) || !h.use.equals(next.use) || h.textures != next.textures) change(next);
    }

    /** The first rule that fits and still has something to use. */
    private static Rule fitting(Minecraft mc) {
        if (mc.player == null) return null;
        for (Rule r : settings().rules) if (r.on && fits(r, mc) && valuesOf(r.use) != null) return r;
        return null;
    }

    private static boolean fits(Rule r, Minecraft mc) {
        When w = When.of(r);
        return w != null && switch (w) {
            case PLACE -> here(r.place);
            case SINGLE -> mc.getCurrentServer() == null;
            case NETHER -> Session.dimension().equals("the_nether");
            case END -> Session.dimension().equals("the_end");
            case NIGHT -> !BuddyCare.day();
            case THIRD -> !mc.options.getCameraType().isFirstPerson();
        };
    }

    /** "example.net" also means play.example.net and every port. A world has to be called exactly like this. */
    public static boolean here(String place) {
        String want = place.strip().toLowerCase(Locale.ROOT), world = Session.world().toLowerCase(Locale.ROOT);
        if (want.isEmpty() || world.equals(want)) return !want.isEmpty();
        int port = world.lastIndexOf(':');
        String host = port < 0 ? world : world.substring(0, port);
        return host.equals(want) || host.endsWith("." + want);
    }

    /** The rule that is on right now, or null. */
    public static Rule ruleOn() {
        if (store.held != null) for (Rule r : settings().rules) if (r.id.equals(store.held.rule)) return r;
        return null;
    }

    /** Ends the rule that is on. It comes back after it did not fit for a while. */
    public static void release() {
        if (store.held == null) return;
        quiet = store.held.rule;
        change(null);
    }

    /** Goes from the rule that is on (or none) to another one (or none), with one change of the settings. */
    private static void change(Rule next) {
        JsonObject target = new JsonObject();
        String active = store.active;
        if (store.held != null) {
            keep(store.held);
            store.held.values.entrySet().forEach(e -> target.add(e.getKey(), e.getValue()));
            active = store.held.active;
        }
        store.held = null;
        if (next != null) {
            Held h = new Held();
            h.rule = next.id;
            h.use = next.use;
            h.textures = next.textures;
            h.active = active;
            for (Map.Entry<String, JsonElement> e : valuesOf(next.use).entrySet()) {
                String path = e.getKey();
                if (ProfileParts.area(path) == Area.TEXTURES && !next.textures) continue;
                h.values.add(path, target.has(path) ? target.get(path) : ProfileParts.now(path));
                target.add(path, e.getValue());
            }
            store.held = h;
            if (next.use.startsWith("profile:")) active = next.use.substring(8);
            // seeing oneself and the evening come too often to talk about them
            When w = When.of(next);
            if (w != When.THIRD && w != When.NIGHT) Toasts.show(nameOf(next.use), "One of your rules has switched it on", iconOf(next.use));
        }
        store.active = active;
        put(target);
        write();
    }

    /** What the player changed while a rule was on belongs into its profile, otherwise it would be lost. */
    private static void keep(Held h) {
        Profile p = h.use.startsWith("profile:") ? byId(h.use.substring(8)) : null;
        if (p == null || !settings().keepChanges) return;
        JsonObject fresh = p.values.deepCopy();
        boolean any = false;
        for (String path : h.values.keySet()) {
            JsonElement is = ProfileParts.now(path), was = p.values.get(path);
            if (is == null || was == null || ProfileParts.text(is).equals(ProfileParts.text(was))) continue;
            fresh.add(path, is);
            any = true;
        }
        if (!any) return;
        p.older = p.values;
        p.values = fresh;
    }

    /** A new rule that does nothing yet. */
    public static Rule addRule(When when, String place, String use) {
        Rule r = new Rule();
        r.id = Integer.toString(ThreadLocalRandom.current().nextInt(1 << 20, 1 << 30), 36);
        r.when = when.name();
        r.place = place;
        r.use = use;
        settings().rules.add(0, r);
        FroschConfig.save();
        return r;
    }

    // ---------- what a rule can use ----------

    private static ClosetSettings.Saved outfit(String name) {
        for (ClosetSettings.Saved s : FroschConfig.get().closet.outfits) if (s != null && name.equals(s.name)) return s;
        return null;
    }

    /** The settings behind an id like "profile:k3x9a", or null when it is gone. */
    private static JsonObject valuesOf(String use) {
        String name = use.substring(use.indexOf(':') + 1);
        if (use.startsWith("profile:")) {
            Profile p = byId(name);
            return p == null ? null : on(p);
        }
        if (use.startsWith("look:")) {
            Look l = MyLooks.byKey(name);
            return l == null ? null : ProfileParts.values(l);
        }
        ClosetSettings.Saved s = use.startsWith("outfit:") ? outfit(name) : null;
        Outfit o = s == null || s.look == null ? null : Outfit.read(s.look);
        return o == null ? null : ProfileParts.values(o, s.cape == null ? "" : s.cape);
    }

    private static String nameOf(String use) {
        String name = use.substring(use.indexOf(':') + 1);
        Profile p = use.startsWith("profile:") ? byId(name) : null;
        Look l = use.startsWith("look:") ? MyLooks.byKey(name) : null;
        return p != null ? p.name : l != null ? l.name : name;
    }

    private static ItemStack iconOf(String use) {
        String name = use.substring(use.indexOf(':') + 1);
        Profile p = use.startsWith("profile:") ? byId(name) : null;
        Look l = use.startsWith("look:") ? MyLooks.byKey(name) : null;
        return p != null ? icon(p) : l != null ? MyLooks.icon(l) : Area.OUTFIT.icon();
    }

    // ---------- ideas ----------

    /** Something to start with. Each one only changes what it is about. */
    public static List<Profile> ideas() {
        return List.of(
                idea("Fighting", "netherite_sword", "Your keys, your gear and your hits", "PvP", c -> {
                    c.hitMarker = c.performance.calmFights = true;
                    c.fireOverlay = 1;
                }, "hitMarker", "performance.calmFights", "fireOverlay"),
                idea("Building", "bricks", "Where you are and what you look at", "Builder", c -> c.zoom = c.placesShow = c.calcInventory = true,
                        "zoom", "placesShow", "calcInventory"),
                idea("Streaming", "ender_eye", "Big keys, and nothing about where you are", "Streamer", c -> {
                    c.streamerMode = true;
                    c.toasts = false;
                }, "streamerMode", "toasts"),
                idea("Quiet", "feather", "Three small lines and no messages", "Minimal", c -> {
                    c.toasts = c.hitMarker = c.uiSounds = false;
                    c.theme.backdrop = 0;
                }, "toasts", "hitMarker", "uiSounds", "theme.backdrop"));
    }

    /** layout: one of the ready-made ones for the HUD. */
    private static Profile idea(String name, String icon, String about, String layout, Consumer<FroschConfig> change, String... paths) {
        Profile p = new Profile();
        p.name = name;
        p.icon = icon;
        p.about = about;
        p.some = true;
        for (Layout l : Layouts.READY) if (l.name.equals(layout)) p.values = ProfileParts.values(l);
        FroschConfig c = new FroschConfig();
        change.accept(c);
        for (String path : paths) p.values.add(path, ProfileParts.SETTINGS.get(path).read(c));
        return p;
    }
}
