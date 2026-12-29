package de.slyrex.frosch.ui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/** Everything that makes up one look of the menu as plain numbers: colors, shapes, letters, motion. A design never changes, {@link #with} makes a new one. */
public final class Design {
    /**
     * One setting of a design: the values it may have, and where it is in the settings of the mod.
     * The names are used in saved and shared designs, so they stay the same forever.
     */
    public enum Part {
        ACCENT(1, 0xFFFFFF, c -> c.accent, (c, v) -> c.accent = v),
        SECOND(0, 0xFFFFFF, c -> c.theme.second, (c, v) -> c.theme.second = v),
        BLEND(0, 3, c -> c.theme.blend, (c, v) -> c.theme.blend = v),
        BASE(0, 0xFFFFFF, c -> c.theme.base, (c, v) -> c.theme.base = v),
        OPACITY(40, 100, c -> c.theme.opacity, (c, v) -> c.theme.opacity = v),
        DARKNESS(0, 100, c -> c.theme.darkness, (c, v) -> c.theme.darkness = v),
        BLUR(c -> c.theme.blur, (c, v) -> c.theme.blur = v),
        PATTERN(0, Theme.BLOCKS.length - 1, c -> c.theme.pattern, (c, v) -> c.theme.pattern = v),
        GRAIN(5, 60, c -> c.theme.grain, (c, v) -> c.theme.grain = v),
        WATER(-1, 0xFFFFFF, c -> c.theme.water, (c, v) -> c.theme.water = v),
        PADS(-1, 0xFFFFFF, c -> c.theme.pads, (c, v) -> c.theme.pads = v),
        ROUNDNESS(0, 3, c -> c.theme.roundness, (c, v) -> c.theme.roundness = v),
        EDGES(0, 2, c -> c.theme.edges, (c, v) -> c.theme.edges = v),
        SHADOWS(c -> c.theme.shadows, (c, v) -> c.theme.shadows = v),
        ROWS(0, 2, c -> c.theme.rows, (c, v) -> c.theme.rows = v),
        WINDOW(0, 3, c -> c.theme.window, (c, v) -> c.theme.window = v),
        HEADINGS(c -> c.theme.pixelHeadings, (c, v) -> c.theme.pixelHeadings = v),
        TEXTS(c -> c.theme.pixelTexts, (c, v) -> c.theme.pixelTexts = v),
        TEXT_SHADOW(c -> c.theme.textShadow, (c, v) -> c.theme.textShadow = v),
        TEXT_SIZE(90, 115, c -> c.theme.textSize, (c, v) -> c.theme.textSize = v),
        SPEED(50, 200, c -> c.theme.speed, (c, v) -> c.theme.speed = v),
        CHANGE(0, 3, c -> c.theme.change, (c, v) -> c.theme.change = v),
        BACKDROP(0, Backdrop.NAMES.length - 1, c -> c.theme.backdrop, (c, v) -> c.theme.backdrop = v),
        AMOUNT(5, 100, c -> c.theme.amount, (c, v) -> c.theme.amount = v),
        SPOT(c -> c.theme.spot, (c, v) -> c.theme.spot = v),
        WAVES(c -> c.theme.waves, (c, v) -> c.theme.waves = v),
        NAVIGATION(0, 2, c -> c.theme.navigation, (c, v) -> c.theme.navigation = v),
        MASCOT(0, Mascot.NAMES.length - 1, c -> c.theme.mascot, (c, v) -> c.theme.mascot = v);

        private final int min, max;
        private final ToIntFunction<FroschConfig> get;
        private final ObjIntConsumer<FroschConfig> set;

        Part(int min, int max, ToIntFunction<FroschConfig> get, ObjIntConsumer<FroschConfig> set) {
            this.min = min;
            this.max = max;
            this.get = get;
            this.set = set;
        }

        /** A switch: 0 is off, 1 is on. */
        Part(Predicate<FroschConfig> get, BiConsumer<FroschConfig, Boolean> set) {
            this(0, 1, c -> get.test(c) ? 1 : 0, (c, v) -> set.accept(c, v > 0));
        }

        private int check(int v) {
            if (max == 0xFFFFFF && v != -1) v &= 0xFFFFFF;
            return Math.max(min, Math.min(max, v));
        }

        private int in(FroschConfig c) {
            return check(get.applyAsInt(c));
        }

        private String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private static final Part[] PARTS = Part.values();
    /** They depend on the screen and the eyes of the player and not on the taste, so a ready-made design does not touch them. */
    private static final Part[] COMFORT = {Part.WINDOW, Part.ROWS, Part.TEXT_SIZE, Part.SPEED};
    /** The pond, how the mod looks from the start. */
    public static final Design POND = in(new FroschConfig());

    private final int[] values;

    private Design(int[] values) {
        this.values = values;
    }

    private static Design in(FroschConfig c) {
        int[] v = new int[PARTS.length];
        for (int i = 0; i < v.length; i++) v[i] = PARTS[i].in(c);
        return new Design(v);
    }

    /** What the player has set right now. */
    public static Design now() {
        return in(FroschConfig.get());
    }

    /** True as long as nobody changed a setting of this design. */
    boolean unchanged() {
        FroschConfig c = FroschConfig.get();
        for (int i = 0; i < values.length; i++) if (values[i] != PARTS[i].in(c)) return false;
        return true;
    }

    /** Writes the design into the settings. */
    void apply() {
        FroschConfig c = FroschConfig.get();
        for (int i = 0; i < values.length; i++) PARTS[i].set.accept(c, values[i]);
        FroschConfig.save();
    }

    public int get(Part p) {
        return values[p.ordinal()];
    }

    boolean is(Part p) {
        return get(p) > 0;
    }

    public Design with(Part p, int value) {
        int[] v = values.clone();
        v[p.ordinal()] = p.check(value);
        return new Design(v);
    }

    /** The same look with the sizes and the speed of another design. */
    Design comfortOf(Design other) {
        Design d = this;
        for (Part p : COMFORT) d = d.with(p, other.get(p));
        return d;
    }

    // ---------- as text ----------

    /** Only what is different from the pond, so that share codes stay short. */
    JsonObject json() {
        JsonObject o = new JsonObject();
        for (Part p : PARTS) if (get(p) != POND.get(p)) o.addProperty(p.key(), get(p));
        return o;
    }

    /** Reads a saved or shared design. Values that are missing or make no sense become the ones of the pond. */
    static Design read(JsonObject o) {
        Design d = POND;
        for (Part p : PARTS) {
            JsonElement e = o.get(p.key());
            if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) d = d.with(p, (int) Math.max(-1, Math.min(0xFFFFFF, e.getAsDouble())));
        }
        return d;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Design d && Arrays.equals(values, d.values);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(values);
    }
}
