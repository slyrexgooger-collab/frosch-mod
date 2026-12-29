package de.slyrex.frosch.hud;

import java.util.stream.IntStream;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.Window;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.config.HudSettings.Layout;
import de.slyrex.frosch.config.HudSettings.Pin;
import de.slyrex.frosch.config.HudSettings.Style;
import de.slyrex.frosch.feature.ShareCode;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/** Layouts of the HUD: which parts are there, where they stand and how they look. There are ready-made ones, own ones, and share codes. */
public final class Layouts {
    private static final Gson GSON = new Gson();
    private static final String KIND = "hud";
    private static final int NAME = 24;

    private record Switch(Predicate<FroschConfig> get, BiConsumer<FroschConfig, Boolean> set) {
    }

    private record Amount(ToIntFunction<FroschConfig> get, ObjIntConsumer<FroschConfig> set) {
    }

    /** Settings from before 4.0 that belong to the HUD, by their name in FroschConfig. */
    private static final Map<String, Switch> SWITCHES = new LinkedHashMap<>();
    private static final Map<String, Amount> AMOUNTS = new LinkedHashMap<>();
    /** Parts from before 4.0 and their switch. */
    private static final Map<String, String> OLD = Map.of("info", "hudEnabled", "effects", "hudEffects", "timers", "hudTimers", "todos", "hudTodos",
            "keys", "keystrokes", "compass", "compass", "combo", "comboCounter", "kills", "killBanner", "chat", "secondChat");
    /** The second chat is more than a picture: a layout does not turn it on or off. */
    private static final String CHAT = "chat";

    static {
        SWITCHES.put("hudEnabled", new Switch(c -> c.hudEnabled, (c, v) -> c.hudEnabled = v));
        SWITCHES.put("hudFps", new Switch(c -> c.hudFps, (c, v) -> c.hudFps = v));
        SWITCHES.put("hudPing", new Switch(c -> c.hudPing, (c, v) -> c.hudPing = v));
        SWITCHES.put("hudCoords", new Switch(c -> c.hudCoords, (c, v) -> c.hudCoords = v));
        SWITCHES.put("hudClock", new Switch(c -> c.hudClock, (c, v) -> c.hudClock = v));
        SWITCHES.put("hudSession", new Switch(c -> c.hudSession, (c, v) -> c.hudSession = v));
        SWITCHES.put("hudTotems", new Switch(c -> c.hudTotems, (c, v) -> c.hudTotems = v));
        SWITCHES.put("hudArmor", new Switch(c -> c.hudArmor, (c, v) -> c.hudArmor = v));
        SWITCHES.put("kitHud", new Switch(c -> c.kitHud, (c, v) -> c.kitHud = v));
        SWITCHES.put("hudEffects", new Switch(c -> c.hudEffects, (c, v) -> c.hudEffects = v));
        SWITCHES.put("hudTimers", new Switch(c -> c.hudTimers, (c, v) -> c.hudTimers = v));
        SWITCHES.put("hudTodos", new Switch(c -> c.hudTodos, (c, v) -> c.hudTodos = v));
        SWITCHES.put("keystrokes", new Switch(c -> c.keystrokes, (c, v) -> c.keystrokes = v));
        SWITCHES.put("keystrokesCps", new Switch(c -> c.keystrokesCps, (c, v) -> c.keystrokesCps = v));
        SWITCHES.put("keystrokesSpace", new Switch(c -> c.keystrokesSpace, (c, v) -> c.keystrokesSpace = v));
        SWITCHES.put("compass", new Switch(c -> c.compass, (c, v) -> c.compass = v));
        SWITCHES.put("compassDegrees", new Switch(c -> c.compassDegrees, (c, v) -> c.compassDegrees = v));
        SWITCHES.put("compassCoords", new Switch(c -> c.compassCoords, (c, v) -> c.compassCoords = v));
        SWITCHES.put("compassPlaces", new Switch(c -> c.compassPlaces, (c, v) -> c.compassPlaces = v));
        SWITCHES.put("comboCounter", new Switch(c -> c.comboCounter, (c, v) -> c.comboCounter = v));
        SWITCHES.put("killBanner", new Switch(c -> c.killBanner, (c, v) -> c.killBanner = v));
        SWITCHES.put("secondChat", new Switch(c -> c.secondChat, (c, v) -> c.secondChat = v));
        AMOUNTS.put("compassWidth", new Amount(c -> c.compassWidth, (c, v) -> c.compassWidth = v));
        AMOUNTS.put("secondChatWidth", new Amount(c -> c.secondChatWidth, (c, v) -> c.secondChatWidth = v));
        AMOUNTS.put("secondChatLines", new Amount(c -> c.secondChatLines, (c, v) -> c.secondChatLines = v));
    }

    public static final List<Layout> READY = List.of(
            new Make("Classic Frosch", "The panel with the frog, like from the start")
                    .on("hudEnabled", "hudTimers", "hudTodos", "comboCounter", "killBanner").layout,
            new Make("Minimal", "Three quiet lines without boxes")
                    .on("hudTimers").column(0, 0, 3, 2, 11, "fps", "coords", "clock").at("timers", 0, 0, 5, 40)
                    .style(s -> {
                        s.box = HudPart.NO_BOX;
                        s.shadow = true;
                        s.icons = false;
                    }).layout,
            new Make("PvP", "Keys, effects, armor and what you carry")
                    .on("keystrokes", "comboCounter", "killBanner", "hudEffects", "hudTimers").add("swing", "cooldowns")
                    .column(0, 0, 5, 4, 19, "fps", "ping", "killrow", "popped").at("timers", 0, 0, 5, 82)
                    .at("armor", 0.5f, 1, 145, -23).at("totems", 0.5f, 1, 121, -4).at("gapples", 0.5f, 1, 161, -4).at("pearls", 0.5f, 1, 201, -4).layout,
            new Make("Builder", "Where you are, and what you look at")
                    .on("compass", "hudTimers", "hudTodos")
                    .column(0, 0, 5, 4, 19, "coords", "othercoords", "facing", "biome", "light").at("timers", 0, 0, 5, 101).at("todos", 0, 0, 5, 123)
                    .column(1, 0, -5, 54, 19, "worldtime", "weather", "day").at("target", 0.5f, 0, 0, 36).at("held", 0.5f, 1, 137, -4).layout,
            new Make("Streamer", "Big keys and numbers, and nothing about where you are")
                    .on("keystrokes", "comboCounter", "killBanner", "hudTimers").add("frog")
                    .column(0, 0, 6, 5, 24, "fps", "session", "clock", "killrow").at("timers", 0, 0, 6, 103).at("keys", 1, 0.5f, -8, 0)
                    .size(1.25f, "fps", "session", "clock", "killrow", "timers", "keys")
                    .style(s -> {
                        s.box = HudPart.SOLID;
                        s.opacity = 90;
                    }).layout,
            new Make("Empty", "Nothing on the screen, to build your own").layout);

    /** Builds a ready-made layout. */
    private static final class Make {
        private final Layout layout = new Layout();

        Make(String name, String about) {
            layout.name = name;
            layout.about = about;
            SWITCHES.keySet().forEach(s -> layout.switches.put(s, false));
            layout.switches.remove(OLD.get(CHAT));
            on("hudFps", "hudCoords", "hudClock", "hudTotems", "kitHud", "keystrokesCps", "keystrokesSpace", "compassDegrees", "compassPlaces");
        }

        Make on(String... switches) {
            for (String s : switches) layout.switches.put(s, true);
            return this;
        }

        /** Parts at their first place. */
        Make add(String... parts) {
            for (String p : parts) layout.spots.computeIfAbsent(p, k -> new FroschConfig.Spot()).on = true;
            return this;
        }

        Make at(String part, float ax, float ay, float dx, float dy) {
            add(part);
            FroschConfig.Spot s = layout.spots.get(part);
            Pin p = new Pin();
            s.x = p.x = p.ax = ax;
            s.y = p.y = p.ay = ay;
            p.dx = dx;
            p.dy = dy;
            layout.pins.put(part, p);
            return this;
        }

        /** Lines below each other. */
        Make column(float ax, float ay, float dx, float dy, int step, String... parts) {
            for (int i = 0; i < parts.length; i++) at(parts[i], ax, ay, dx, dy + i * step);
            return this;
        }

        Make size(float size, String... parts) {
            for (String p : parts) layout.spots.get(p).size = size;
            return this;
        }

        Make style(Consumer<Style> change) {
            change.accept(layout.style);
            return this;
        }
    }

    private static HudSettings seen;
    /** The HUD before the last {@link #use}. */
    private static String before;

    private Layouts() {
    }

    // ---------- the HUD of the player as a layout ----------

    /** The HUD as it is right now. It shares its lists with the settings, so it has to be copied or written at once. */
    private static Layout current() {
        FroschConfig c = FroschConfig.get();
        HudSettings h = c.hud;
        Layout l = new Layout();
        l.spots = c.hudSpots;
        l.pins = h.pins;
        l.style = h.style;
        l.styles = h.styles;
        l.when = h.when;
        l.choices = h.choices;
        l.order = h.order;
        l.locked = h.locked;
        l.keys = h.keys;
        SWITCHES.forEach((name, s) -> l.switches.put(name, s.get.test(c)));
        AMOUNTS.forEach((name, a) -> l.numbers.put(name, a.get.applyAsInt(c)));
        return l;
    }

    private static void put(Layout l) {
        FroschConfig c = FroschConfig.get();
        HudSettings h = c.hud;
        c.hudSpots = l.spots;
        h.pins = l.pins;
        h.style = l.style;
        h.styles = l.styles;
        h.when = l.when;
        h.choices = l.choices;
        h.order = l.order;
        h.locked = l.locked;
        h.keys = l.keys;
        SWITCHES.forEach((name, s) -> {
            Boolean on = l.switches.get(name);
            if (on != null) s.set.accept(c, on);
        });
        AMOUNTS.forEach((name, a) -> {
            Integer n = l.numbers.get(name);
            if (n != null) a.set.accept(c, n);
        });
        FroschConfig.save();
    }

    /** The HUD as it is right now, as a layout of its own. */
    public static Layout now() {
        return copy(current());
    }

    private static Layout copy(Layout l) {
        return GSON.fromJson(GSON.toJson(l), Layout.class);
    }

    /** Everything about the HUD in one text, for undo. */
    public static String snapshot() {
        return GSON.toJson(current());
    }

    public static void restore(String snapshot) {
        put(clean(GSON.fromJson(snapshot, Layout.class)));
        FroschConfig.get().hud.layout = "";
    }

    /** Puts a layout on the screen. {@link #undo} brings back what was there before. */
    public static void use(Layout layout) {
        FroschConfig c = FroschConfig.get();
        before = snapshot();
        Layout l = clean(copy(layout));
        l.switches.remove(OLD.get(CHAT));
        if (!l.spots.containsKey(CHAT) && c.hudSpots.containsKey(CHAT)) {
            l.spots.put(CHAT, c.hudSpots.get(CHAT));
            if (c.hud.pins.containsKey(CHAT)) l.pins.put(CHAT, c.hud.pins.get(CHAT));
        }
        put(l);
        c.hud.layout = l.name;
    }

    public static boolean canUndo() {
        return before != null;
    }

    public static void undo() {
        if (before != null) restore(before);
        before = null;
    }

    /** Whether a part is on the screen in a layout. */
    public static boolean has(Layout l, HudPart p) {
        String old = OLD.get(p.id);
        if (old != null) return l.switches.getOrDefault(old, false);
        FroschConfig.Spot s = l.spots.get(p.id);
        return s != null && s.on != null ? s.on : p.onFromStart();
    }

    // ---------- own layouts ----------

    /** Saves the HUD as it is. An own layout with the same name is replaced. */
    public static void save(String wish) {
        String name = name(wish);
        HudSettings h = FroschConfig.get().hud;
        if (name.isEmpty()) name = "My layout";
        if (READY.stream().anyMatch(named(name))) name = free(name);
        Layout l = clean(copy(current()));
        l.name = h.layout = name;
        l.switches.remove(OLD.get(CHAT));
        for (int i = 0; i < h.layouts.size(); i++) {
            if (!h.layouts.get(i).name.equalsIgnoreCase(name)) continue;
            h.layouts.set(i, l);
            FroschConfig.save();
            return;
        }
        h.layouts.add(l);
        FroschConfig.save();
    }

    /** Adds a layout somebody shared, and puts it on the screen. */
    public static void add(Layout l) {
        if (l.name.isEmpty()) l.name = "Shared layout";
        l.name = free(l.name);
        FroschConfig.get().hud.layouts.add(l);
        use(l);
    }

    private static Predicate<Layout> named(String name) {
        return l -> l.name.equalsIgnoreCase(name);
    }

    /** The name with a number behind it when there is such a layout already. */
    private static String free(String wish) {
        String name = wish;
        for (int n = 2; READY.stream().anyMatch(named(name)) || FroschConfig.get().hud.layouts.stream().anyMatch(named(name)); n++) name = wish + " " + n;
        return name;
    }

    /** A look or a profile brings its own HUD settings along. The layouts the player saved must not get lost with that. */
    static void keep() {
        HudSettings now = FroschConfig.get().hud;
        if (now == seen) return;
        if (seen != null) for (Layout l : seen.layouts) if (now.layouts.stream().noneMatch(named(l.name))) now.layouts.add(l);
        seen = now;
    }

    // ---------- share codes ----------

    /** A text to send to a friend. The names of servers stay out of it. */
    public static String code(Layout layout) {
        Layout l = clean(copy(layout));
        l.when.values().forEach(w -> w.worlds.clear());
        l.spots.keySet().removeIf(id -> !has(l, Hud.part(id)));
        l.pins.keySet().retainAll(l.spots.keySet());
        l.order.clear();
        return ShareCode.write(KIND, GSON.toJsonTree(l).getAsJsonObject());
    }

    /** The layout of a share code, or null when it is none. */
    public static Layout read(String code) {
        JsonObject o = ShareCode.read(KIND, code);
        if (o == null) return null;
        try {
            Layout l = clean(GSON.fromJson(o, Layout.class));
            l.when.values().forEach(w -> w.worlds.clear());
            return l;
        } catch (JsonParseException | NumberFormatException e) {
            return null;
        }
    }

    /** Codes were written by anybody: only parts that exist and numbers that make sense stay in. */
    private static Layout clean(Layout l) {
        l.name = name(l.name);
        l.spots = known(l.spots);
        l.spots.values().forEach(s -> {
            s.x = within(s.x, -1, 1, -1);
            s.y = within(s.y, -1, 1, -1);
            s.size = within(s.size, HudPart.MIN_SIZE, HudPart.MAX_SIZE, 1);
        });
        l.pins = known(l.pins);
        l.pins.values().forEach(p -> {
            p.ax = within(p.ax, 0, 1, 0);
            p.ay = within(p.ay, 0, 1, 0);
            p.dx = within(p.dx, -9999, 9999, 0);
            p.dy = within(p.dy, -9999, 9999, 0);
        });
        l.style = clean(l.style);
        l.styles = known(l.styles);
        l.styles.values().forEach(Layouts::clean);
        l.when = known(l.when);
        l.when.values().forEach(w -> {
            w.time = within(w.time, 0, Rules.TIMES.length - 1);
            w.dimensions = texts(w.dimensions);
            w.worlds = texts(w.worlds);
        });
        l.choices = known(l.choices);
        l.choices.replaceAll((id, n) -> within(n, 0, 20));
        l.order = parts(l.order);
        l.locked = parts(l.locked);
        l.keys = l.keys == null ? new HudSettings.Keys() : l.keys;
        l.keys.pressed = color(l.keys.pressed);
        l.switches = l.switches == null ? new LinkedHashMap<>() : l.switches;
        l.numbers = l.numbers == null ? new LinkedHashMap<>() : l.numbers;
        return l;
    }

    private static Style clean(Style s) {
        if (s == null) return new Style();
        int box = s.box;
        if (IntStream.of(HudPart.kinds()).noneMatch(i -> i == box)) s.box = HudPart.GLASS;
        s.opacity = within(s.opacity, 0, 100);
        s.round = within(s.round, 0, 10);
        s.padding = within(s.padding, 0, 8);
        s.boxColor = Math.max(HudSettings.THEME, color(s.boxColor));
        s.names = color(s.names);
        s.values = color(s.values);
        s.marks = color(s.marks);
        return s;
    }

    private static int color(int c) {
        return within(c, HudSettings.RAINBOW, 0xFFFFFF);
    }

    private static int within(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float within(float v, float min, float max, float otherwise) {
        return v >= min && v <= max ? v : otherwise;
    }

    /** Without parts that do not exist. A key can be the id of a part, or start with it ("info.frog"). */
    private static <T> Map<String, T> known(Map<String, T> map) {
        Map<String, T> out = new LinkedHashMap<>();
        if (map != null) map.forEach((key, v) -> {
            int dot = key.indexOf('.');
            if (v != null && Hud.part(dot < 0 ? key : key.substring(0, dot)) != null) out.put(key, v);
        });
        return out;
    }

    private static List<String> parts(List<String> ids) {
        List<String> out = texts(ids);
        out.removeIf(id -> Hud.part(id) == null);
        return out;
    }

    private static List<String> texts(List<String> all) {
        return all == null ? new ArrayList<>() : new ArrayList<>(all.stream().filter(Objects::nonNull).limit(200).toList());
    }

    private static String name(String s) {
        String name = s == null ? "" : s.strip();
        return name.length() > NAME ? name.substring(0, NAME).strip() : name;
    }

    // ---------- picture ----------

    /** A small picture of the screen with the parts of a layout. lit is how bright they are, 0 to 1. */
    public static void draw(Layout l, float x, float y, float w, float h, float lit) {
        Window window = Minecraft.getInstance().getWindow();
        int sw = window.getGuiScaledWidth(), sh = window.getGuiScaledHeight();
        float k = w / sw;
        Boxes.fill(x, y, x + w, y + h, 4, Gfx.WELL);
        int game = Gfx.alpha(Gfx.TEXT, 0.16f), color = Gfx.lerpColor(Gfx.alpha(Gfx.TEXT, 0.55f), Gfx.ACCENT, lit);
        Boxes.fill(x + w / 2 - 91 * k, y + h - 22 * k, x + w / 2 + 91 * k, y + h - 1, 1, game);
        Boxes.fill(x + w / 2 - 1, y + h / 2 - 1, x + w / 2 + 1, y + h / 2 + 1, 0, game);
        for (HudPart p : Hud.PARTS) {
            if (p == Hud.CHAT || !has(l, p)) continue;
            float[] at = p.place(l, sw, sh);
            float left = x + at[0] * k, top = y + at[1] * k;
            Boxes.fill(left, top, left + Math.max(2, at[2] * k), top + Math.max(1.5f, at[3] * k - 0.5f), 1, color);
        }
    }
}
