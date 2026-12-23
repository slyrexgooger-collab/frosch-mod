package de.slyrex.frosch.art;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The Frosch originals: own pixel art for the texture mixer. Everything is drawn in code
 * by the mod itself, nothing is copied from Minecraft or from other packs.
 */
public final class Art {
    /** A set of designs that belong together; it can be applied with one click. */
    public record Theme(String id, String name, String about, int color) {
    }

    /**
     * One design for one mixer category. make() returns every texture it replaces
     * (path under assets/minecraft/ -> image); preview picks the picture for the menu.
     */
    public record Design(String id, String category, String name, String theme,
                         Supplier<Map<String, Px>> make, Function<Map<String, Px>, Px> preview) {
    }

    public static final List<Theme> THEMES = List.of(
            new Theme("pvp", "PvP", "Close to vanilla, drawn clean and sharp for fights", 0xFF5A66),
            new Theme("frosch", "Frosch", "Frog guards, lily pads and frog eyes", 0x3DDC84),
            new Theme("crystal", "Crystal", "Cut gems, cold glass and sparkles", 0x7FD8FF),
            new Theme("royal", "Royal", "Gold, rubies and crowns", 0xFFC83D),
            new Theme("inferno", "Inferno", "Black iron with flowing lava", 0xFF6A2A),
            new Theme("galaxy", "Galaxy", "Windows into space, moons and rockets", 0x9A7BFF),
            new Theme("sakura", "Sakura", "Cherry blossoms, a lucky cat and falling petals", 0xFF9EC4));

    private static final List<Design> DESIGNS = new ArrayList<>();
    private static final Map<String, Map<String, Px>> CACHE = new ConcurrentHashMap<>();

    static {
        Pvp.register();
        Swords.register();
        Tools.register();
        Charms.register();
        Gear.register();
        Inferno.register();
        Galaxy.register();
        Sakura.register();
    }

    private Art() {
    }

    static void add(String id, String category, String name, String theme, Supplier<Map<String, Px>> make,
                    Function<Map<String, Px>, Px> preview) {
        DESIGNS.add(new Design(id, category, name, theme, make, preview));
    }

    public static List<Design> all() {
        return Collections.unmodifiableList(DESIGNS);
    }

    public static List<Design> forCategory(String category) {
        List<Design> out = new ArrayList<>();
        for (Design d : DESIGNS) if (d.category().equals(category)) out.add(d);
        return out;
    }

    public static Design get(String id) {
        for (Design d : DESIGNS) if (d.id().equals(id)) return d;
        return null;
    }

    public static List<Design> inTheme(String theme) {
        List<Design> out = new ArrayList<>();
        for (Design d : DESIGNS) if (theme.equals(d.theme())) out.add(d);
        return out;
    }

    /** Every texture of a design (drawn once, then kept). */
    public static Map<String, Px> textures(Design d) {
        return CACHE.computeIfAbsent(d.id(), k -> Collections.unmodifiableMap(d.make().get()));
    }

    /** The picture shown for a design in the menu (animated ones keep all their frames). */
    public static Px preview(Design d) {
        Map<String, Px> tex = textures(d);
        Px p = d.preview() != null ? d.preview().apply(tex) : null;
        return p != null ? p : tex.values().iterator().next();
    }

    /** The first frame of an animated picture, the picture itself otherwise. */
    public static Px still(Px p) {
        return p.frame(0);
    }

    /** True if any texture of the design moves. */
    public static boolean animated(Design d) {
        for (Px p : textures(d).values()) if (p.anim != null) return true;
        return false;
    }

    /** The same drawing for every tier: "sword" -> textures/item/wooden_sword.png and so on. */
    static Map<String, Px> tiered(String kind, Function<Tier, Px> draw) {
        Map<String, Px> out = new LinkedHashMap<>();
        for (Tier t : Tier.values()) out.put("textures/item/" + t.file + "_" + kind + ".png", draw.apply(t));
        return out;
    }

    /** Shows the diamond tier in the menu. */
    static Function<Map<String, Px>, Px> diamond(String kind) {
        return tex -> tex.get("textures/item/diamond_" + kind + ".png");
    }

    /** Extra metadata file needed next to a texture (.mcmeta), or null. */
    public static String meta(String path, Px img) {
        if (path.startsWith("textures/misc/enchanted_glint_")) return "{\"texture\":{\"blur\":true}}";
        return img.anim != null ? img.anim.json(img.w, img.fh) : null;
    }

    static Map<String, Px> one(String path, Px img) {
        Map<String, Px> out = new LinkedHashMap<>();
        out.put(path, img);
        return out;
    }
}
