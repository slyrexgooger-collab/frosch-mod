package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.cosmetic.Fit;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Looks: one click changes the texture packs, the outfit, the colors and the crosshair together.
 * A few come with the mod, the player can change them and save own ones.
 */
public final class MyLooks {
    /** What a look can bring along. A part that is not in a look stays the way it is. */
    public enum Part {
        PACKS("Texture packs"),
        TEXTURES("Texture mixer", "textureMix"),
        OUTFIT("Cape and cosmetics", "capeEnabled", "cape", "hat", "face", "wings", "buddy", "aura", "trail", "killEffect", "fit"),
        COLORS("Hit color and sky", "hitColorEnabled", "hitColor", "hitColorAlpha", "hitRainbow", "totemColors", "skyEnabled", "skyColor", "skyStrength", "skyPreset", "skyAlways"),
        CROSSHAIR("Crosshair and block outline", "crosshairCustom", "crosshairStyle", "crosshairColor", "crosshairSize", "crosshairGap", "crosshairThickness",
                "crosshairOpacity", "crosshairOutline", "crosshairRainbow", "crosshairDynamic", "crosshairFine", "crosshairPixels",
                "outlineEnabled", "outlineColor", "outlineWidth", "outlineRainbow"),
        HUD("HUD", "hudSpots", "hud", "hudEnabled", "hudFps", "hudPing", "hudCoords", "hudClock", "hudSession", "hudTotems", "hudArmor", "hudEffects", "hudTimers", "hudTodos",
                "keystrokes", "keystrokesCps", "keystrokesSpace", "compass"),
        MENU("Menu design", "accent", "theme");

        public final String title;
        private final String[] fields;

        Part(String title, String... fields) {
            this.title = title;
            this.fields = fields;
        }
    }

    private static final Gson GSON = new Gson();
    /** In front of the Modrinth id of a starter pack; every other entry is a file name. */
    private static final String STARTER = "modrinth:";
    private static final Map<String, ItemStack> ICONS = new HashMap<>();
    private static final List<Look> READY = new ArrayList<>();

    static {
        ready("pvp", "PvP", "end_crystal", "", "6SLU7tS5", "6udpuGCH", "XsLCz9bM", "BpaObV8j", "YSKIEHWP", "CZrLuVQo");
        ready("clean", "Clean", "oak_leaves", "", "6SLU7tS5", "dspVZXKP", "uvpymuxq", "6udpuGCH", "tPtjib62");
        ready("hd", "HD", "item_frame", "", "w0TnApzs", "dspVZXKP", "6SLU7tS5");
        ready("vanilla", "Vanilla", "grass_block", "{textureMix:{},hitColorEnabled:false,skyEnabled:false,totemColors:0,crosshairCustom:false,outlineEnabled:false}");
        ready("inferno", "Inferno", "magma_cream", style("inferno", 107, 0xFF5A1E, 7, 0xFF8A3D, "fx:ember:2a0805:ffb03d", "",
                "lava", "horns", "", "phoenix", "flame", "inferno", "fire", "meteor"));
        ready("galaxy", "Galaxy", "ender_eye", style("galaxy", 100, 0x9A6BFF, 10, 0xA98BFF, "fx:stars:120a34:d6c8ff", "grad:2a0f7a:ff9bf0",
                "galaxy", "space", "", "galaxy", "saturn", "planets", "stardust", "blackhole"));
        ready("sakura", "Sakura", "cherry_sapling", style("sakura", 105, 0xFF8FB8, 8, 0xFF9EC4, "grad:4a1b2e:ff9ec4", "grad:c0386f:ffe3ee",
                "", "samurai", "kitsune", "katanas", "fox", "sakura", "flowers", "tree"));
    }

    private MyLooks() {
    }

    /** A whole style: an own texture set, a painted sky, colors and an outfit. outfit: cape, hat, face, back, buddy, aura, trail, finisher. */
    private static String style(String set, int sky, int hit, int totem, int accent, String obsidian, String fire, String... outfit) {
        JsonObject o = new JsonObject(), mix = new JsonObject();
        for (Art.Design d : Art.inTheme(set)) mix.addProperty(d.category(), "orig:" + d.id());
        mix.addProperty("obsidian", obsidian);
        if (!fire.isEmpty()) mix.addProperty("fire", fire);
        o.add("textureMix", mix);
        o.addProperty("skyEnabled", true);
        o.addProperty("skyPreset", sky);
        o.addProperty("skyAlways", true);
        o.addProperty("hitColorEnabled", true);
        o.addProperty("hitRainbow", false);
        o.addProperty("hitColor", hit);
        o.addProperty("totemColors", totem);
        o.addProperty("accent", accent);
        o.addProperty("capeEnabled", !outfit[0].isEmpty());
        for (int i = outfit[0].isEmpty() ? 1 : 0; i < outfit.length; i++) o.addProperty(Part.OUTFIT.fields[i + 1], outfit[i]);
        return o.toString();
    }

    private static void ready(String id, String name, String icon, String settings, String... packs) {
        Look l = new Look();
        l.id = id;
        l.name = name;
        l.icon = icon;
        l.keepOthers = true;
        l.packs = new ArrayList<>();
        for (String p : packs) l.packs.add(STARTER + p);
        if (!settings.isEmpty()) l.settings = JsonParser.parseString(settings).getAsJsonObject();
        READY.add(l);
    }

    /** Adds the ready-made looks this player has never had. */
    public static void addReady() {
        FroschConfig c = FroschConfig.get();
        for (Look l : READY) {
            if (c.looksKnown.contains(l.id)) continue;
            c.looksKnown.add(l.id);
            c.looks.add(copy(l));
        }
    }

    /** The ready-made looks come back the way they were; own looks stay. */
    public static void restoreReady() {
        FroschConfig c = FroschConfig.get();
        for (int i = 0; i < READY.size(); i++) {
            Look l = copy(READY.get(i));
            int at = -1;
            for (int k = 0; k < c.looks.size(); k++) if (c.looks.get(k).id.equals(l.id)) at = k;
            if (at >= 0) c.looks.set(at, l);
            else c.looks.add(l);
        }
        FroschConfig.save();
    }

    private static Look copy(Look l) {
        return GSON.fromJson(GSON.toJson(l), Look.class);
    }

    // ---------- making and changing ----------

    /** Saves what the player has right now as a new look. */
    public static Look create() {
        FroschConfig c = FroschConfig.get();
        Look l = new Look();
        int n = 1;
        for (Look other : c.looks) if (other.id.isEmpty()) n++;
        l.name = "My look " + n;
        for (Part p : Part.values()) take(l, p);
        c.looks.add(0, l);
        FroschConfig.save();
        return l;
    }

    public static boolean has(Look l, Part p) {
        return p == Part.PACKS ? l.packs != null : l.settings.has(p.fields[0]);
    }

    /** Puts a part of what the player has right now into a look. */
    public static void take(Look l, Part p) {
        if (p == Part.PACKS) {
            l.packs = new ArrayList<>();
            for (String id : Minecraft.getInstance().getResourcePackRepository().getSelectedIds()) {
                if (id.startsWith("file/") && !id.equals(TextureMixer.MIX_ID) && ResourcePacks.shown(id.substring(5))) l.packs.add(entry(id.substring(5)));
            }
            for (String f : ResourcePacks.turnedOn()) if (!l.packs.contains(entry(f))) l.packs.add(entry(f));
            return;
        }
        for (String f : p.fields) l.settings.add(f, now(f));
    }

    public static void drop(Look l, Part p) {
        if (p == Part.PACKS) l.packs = null;
        else for (String f : p.fields) l.settings.remove(f);
    }

    private static JsonElement now(String field) {
        try {
            return GSON.toJsonTree(FroschConfig.class.getField(field).get(FroschConfig.get()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- the packs of a look ----------

    /** How a pack is written down in a look. */
    public static String entry(String file) {
        StarterPacks.Pack p = StarterPacks.forFile(file);
        return p == null ? file : STARTER + p.id();
    }

    /** The starter pack behind an entry, or null. */
    public static StarterPacks.Pack starter(String entry) {
        return entry.startsWith(STARTER) ? StarterPacks.byId(entry.substring(STARTER.length())) : null;
    }

    public static String entry(StarterPacks.Pack p) {
        return STARTER + p.id();
    }

    private static String file(String entry) {
        StarterPacks.Pack p = starter(entry);
        return p != null ? StarterPacks.file(p) : entry.startsWith(STARTER) ? null : entry;
    }

    /** The packs that are on right now, the way they are written down in looks and profiles. */
    static List<String> packsNow() {
        Look l = new Look();
        take(l, Part.PACKS);
        return l.packs;
    }

    /** Puts on exactly these packs, for profiles. Packs that are not on this computer are left out, nothing is downloaded. mixed: the texture mixer changed too. */
    static void usePacks(List<String> entries, boolean mixed) {
        Look l = new Look();
        l.packs = new ArrayList<>(entries);
        l.packs.removeIf(e -> file(e) == null);
        packs(l, mixed);
    }

    // ---------- looks by name ----------

    /** How keys and rules remember a look: the ready-made ones have an id, the others only their name. */
    public static String key(Look l) {
        return l.id.isEmpty() ? "~" + l.name : l.id;
    }

    public static Look byKey(String key) {
        for (Look l : FroschConfig.get().looks) if (key(l).equals(key)) return l;
        return null;
    }

    // ---------- using ----------

    /** The look that waits for its packs to be downloaded. */
    private static Look waiting;

    public static boolean loading(Look l) {
        return l == waiting && StarterPacks.busy();
    }

    public static void use(Look l) {
        FroschConfig c = FroschConfig.get();
        // so that one click brings back what the player had before
        Look before = new Look();
        before.name = "before";
        for (Part p : Part.values()) if (has(l, p)) take(before, p);
        c.lookBefore = before;
        apply(l, true);
    }

    /** True when something can be taken back. */
    public static boolean canUndo() {
        return FroschConfig.get().lookBefore != null;
    }

    public static void undo() {
        Look before = FroschConfig.get().lookBefore;
        if (before == null) return;
        FroschConfig.get().lookBefore = null;
        waiting = null;
        apply(before, false);
    }

    private static void apply(Look l, boolean announce) {
        FroschConfig c = FroschConfig.get();
        Map<String, String> mix = c.textureMix;
        for (Part p : Part.values()) {
            for (String name : p.fields) {
                JsonElement value = l.settings.get(name);
                if (value == null) continue;
                try {
                    Field f = FroschConfig.class.getField(name);
                    Object v = GSON.fromJson(value, f.getGenericType());
                    if (v != null) f.set(c, v);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    FroschClient.LOG.warn("Look {}, {}: {}", l.name, name, e.toString());
                }
            }
        }
        c.fillGaps();
        FroschConfig.save();
        Gfx.applyTheme();
        Looks.applyHitColor();
        boolean missing = packs(l, !c.textureMix.equals(mix));
        if (announce) Toasts.show("Look: " + l.name, missing ? "Downloading the missing packs" : "One click brings back what you had before", icon(l));
    }

    /** Switches the packs. True when some of them have to be downloaded first. */
    private static boolean packs(Look l, boolean mixed) {
        List<String> on = new ArrayList<>(), off = new ArrayList<>();
        boolean missing = false;
        if (l.packs != null) {
            for (StarterPacks.Pack p : StarterPacks.PACKS) {
                String f = p.starter() ? StarterPacks.file(p) : null;
                if (f != null && !l.packs.contains(entry(p))) off.add(f);
            }
            if (!l.keepOthers) {
                for (String id : Minecraft.getInstance().getResourcePackRepository().getSelectedIds()) {
                    if (id.startsWith("file/") && !id.equals(TextureMixer.MIX_ID) && !l.packs.contains(entry(id.substring(5)))) off.add(id.substring(5));
                }
            }
            for (String e : l.packs) {
                StarterPacks.Pack p = starter(e);
                String f = file(e);
                if (f == null && p != null) {
                    missing = true;
                    StarterPacks.install(p, false);
                } else if (f != null && (p == null || !StarterPacks.unusable(p))) on.add(f);
            }
        }
        waiting = missing ? l : null;
        if (missing) StarterPacks.then(() -> {
            if (waiting == l) packs(l, false);
        });
        // with new textures from the mixer the game only has to load everything once
        if (mixed) {
            if (l.packs != null) ResourcePacks.choose(on, off);
            TextureMixer.buildAsync();
        } else if (l.packs != null) ResourcePacks.set(on, off);
        return missing;
    }

    // ---------- showing ----------

    /** The look that is in use, asked every frame and therefore only checked now and then. */
    private static final Map<Look, Boolean> ACTIVE = new java.util.IdentityHashMap<>();
    private static long checked;

    public static boolean active(Look l) {
        long now = System.currentTimeMillis();
        if (now - checked > 400) {
            checked = now;
            ACTIVE.clear();
        }
        return ACTIVE.computeIfAbsent(l, MyLooks::fits);
    }

    private static boolean fits(Look l) {
        boolean any = false;
        for (Part p : Part.values()) {
            any |= has(l, p);
            if (!fits(l, p)) return false;
        }
        return any;
    }

    private static boolean fits(Look l, Part p) {
        if (p != Part.PACKS) {
            for (String f : p.fields) if (l.settings.has(f) && !ProfileParts.text(l.settings.get(f)).equals(ProfileParts.text(now(f)))) return false;
            return true;
        }
        if (l.packs == null) return true;
        for (String e : l.packs) {
            StarterPacks.Pack s = starter(e);
            String f = file(e);
            if (f == null || !ResourcePacks.shown(f) && (s == null || !StarterPacks.unusable(s))) return false;
        }
        for (StarterPacks.Pack s : StarterPacks.PACKS) {
            String f = s.starter() ? StarterPacks.file(s) : null;
            if (f != null && !l.packs.contains(entry(s)) && ResourcePacks.shown(f)) return false;
        }
        if (l.keepOthers) return true;
        for (String id : Minecraft.getInstance().getResourcePackRepository().getSelectedIds()) {
            if (id.startsWith("file/") && !id.equals(TextureMixer.MIX_ID) && !l.packs.contains(entry(id.substring(5)))) return false;
        }
        return true;
    }

    public static ItemStack icon(Look l) {
        return icon(l.icon);
    }

    /** The picture for the id of an item; a painting when there is no such item. */
    public static ItemStack icon(String item) {
        return ICONS.computeIfAbsent(item, k -> {
            Identifier id = Identifier.tryParse(k);
            ItemStack st = id == null ? ItemStack.EMPTY : Icons.of(BuiltInRegistries.ITEM.getValue(id));
            return st.isEmpty() ? Icons.of(net.minecraft.world.item.Items.PAINTING) : st;
        });
    }

    /** What the player wears in a look, or null when it has no outfit. */
    public static Outfit outfit(Look l) {
        if (!has(l, Part.OUTFIT)) return null;
        String cape = text(l, "cape");
        return new Outfit(l.settings.get("capeEnabled").getAsBoolean() ? cape : "", text(l, "hat"), text(l, "face"), text(l, "wings"), text(l, "buddy"),
                text(l, "aura"), text(l, "trail"), text(l, "killEffect"), number(l, "accent", FroschConfig.get().accent), new Fit(text(l, "fit")));
    }

    private static String text(Look l, String field) {
        return l.settings.has(field) ? l.settings.get(field).getAsString() : "";
    }

    public static int number(Look l, String field, int otherwise) {
        return l.settings.has(field) ? l.settings.get(field).getAsInt() : otherwise;
    }

    public static boolean yes(Look l, String field) {
        return l.settings.has(field) && l.settings.get(field).getAsBoolean();
    }

    /** What is inside of a part, in a few words. */
    public static String about(Look l, Part p) {
        if (!has(l, p)) return "Stays the way it is";
        switch (p) {
            case PACKS -> {
                return l.packs.isEmpty() ? "No packs" : l.packs.size() == 1 ? "1 pack" : l.packs.size() + " packs";
            }
            case TEXTURES -> {
                int n = l.settings.getAsJsonObject("textureMix").size();
                return n == 0 ? "Everything vanilla" : n == 1 ? "1 item" : n + " items";
            }
            case OUTFIT -> {
                Outfit o = outfit(l);
                List<String> names = new ArrayList<>();
                if (!o.cape().isEmpty()) names.add(Cape.titleOf(o.cape()) + " cape");
                for (Wardrobe.Slot s : Wardrobe.Slot.values()) if (o.thing(s) != null) names.add(o.thing(s).title());
                return names.isEmpty() ? "Nothing on" : String.join(", ", names);
            }
            case COLORS -> {
                String hit = yes(l, "hitColorEnabled") ? "Own hit color" : "Red hits";
                return hit + (yes(l, "skyEnabled") ? ", " + Looks.skyName(number(l, "skyPreset", 0)) + " sky" : ", normal sky");
            }
            case CROSSHAIR -> {
                return (yes(l, "crosshairCustom") ? Crosshair.STYLES[Math.floorMod(number(l, "crosshairStyle", 0), Crosshair.STYLES.length)] : "Normal crosshair")
                        + (yes(l, "outlineEnabled") ? ", own outline" : "");
            }
            case HUD -> {
                return yes(l, "hudEnabled") ? "Parts, places and style" : "HUD without the info panel";
            }
            default -> {
                return String.format("#%06X", number(l, "accent", 0) & 0xFFFFFF);
            }
        }
    }
}
