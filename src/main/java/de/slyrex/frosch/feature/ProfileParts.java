package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.config.HudSettings.Layout;
import de.slyrex.frosch.cosmetic.Fit;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.hud.HitMark;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Every setting a profile can hold: which area it belongs to, how it is read and written, and whether it may go into a code for friends.
 * What the player collected (places, messages, to-dos, statistics, prices, names, saved outfits and layouts) is not in here on purpose:
 * it stays, whatever profile is used.
 */
public final class ProfileParts {
    /**
     * The parts of a profile. The words are settings by their name in FroschConfig. "theme.*" means every switch, number and text of that class,
     * also the ones that come later; lists and maps have to be written down one by one. A minus in front: it does not go into a code by itself.
     * "=1..15" is the range a code may use.
     */
    public enum Area {
        MENU("Menu", "Design, start page, sounds and notifications", Items.PAINTING, """
                accent theme.* -theme.window -theme.rows -theme.textSize -theme.speed -theme.clickSound -theme.clickVolume
                -theme.toastCorner -theme.toastSize -theme.toastSeconds home.scene home.pose home.tiles quickSwitches
                -uiSounds -uiAnimations -toasts -menuButton"""),
        HUD("HUD", "All parts with their places and styles, compass, keys and warnings", Items.CLOCK, """
                -hudSpots -hud.choices -hud.style -hud.styles -hud.when -hud.pins -hud.locked -hud.order -hud.keys -hud.layout
                -hudEnabled -hudFps -hudPing -hudCoords -hudClock -hudSession -hudTotems -hudArmor -hudEffects -hudTimers -hudTodos -kitHud
                -keystrokes -keystrokesCps -keystrokesSpace -compass -compassDegrees -compassCoords -compassPlaces -compassWidth
                -comboCounter -killBanner armorWarn armorWarnPercent=5..50 toolWarn toolWarnPercent=5..50 warnSound"""),
        OUTFIT("Cosmetics", "Cape, hat, buddy and everything else you wear, and what you see of others", Items.GOLDEN_HELMET, """
                -capeEnabled -cape -hat -face -wings -buddy -aura -trail -killEffect -fit -shareLook -seeLooks -seeEffects
                killSound pet.feels pet.grows pet.hudTalks pet.hudName"""),
        CROSSHAIR("Crosshair", "Crosshair, hit marker, block outline and zoom", Items.TARGET, """
                crosshairCustom crosshairStyle crosshairColor=color crosshairSize=1..15 crosshairGap=0..12 crosshairThickness=1..5
                crosshairOpacity=10..100 crosshairOutline crosshairRainbow crosshairDynamic crosshairFine crosshairCooldown crosshairPixels
                hitMarker hitMarkerStyle hitMarkerColor=color hitMarkerSize=50..200 hitSound hitSoundVolume=5..100
                outlineEnabled outlineColor=color outlineWidth=1..5 outlineRainbow zoom zoomFactor=2..10 zoomSmooth zoomScroll"""),
        COLORS("Colors and sky", "Hit color, totem colors, sky and screen effects", Items.DYE.pick(DyeColor.LIGHT_BLUE), """
                hitColorEnabled hitColor=color hitColorAlpha=25..255 hitRainbow totemColors
                skyEnabled skyColor=color skyStrength=5..100 skyPreset=0..500 skyAlways screen.*"""),
        TEXTURES("Textures", "Texture mixer and your texture packs", Items.END_CRYSTAL, "textureMix mixDark=color mixLight=color"),
        ITEMS("Items", "Size and place of items in your hand and on the ground", Items.DIAMOND_SWORD, "itemLooks flatItems"),
        EFFECTS("Effects", "Particles, fire, the totem and how loud sounds are", Items.BLAZE_POWDER, """
                particlesBlock particlesTotem particlesFirework particlesExplosion particlesPotion particlesGust
                fireOverlay=0..2 totemAnimation soundVolumes"""),
        CHAT("Chat", "Second chat, filter, mentions and emojis", Items.PAPER, """
                chatTimestamps secondChatTime secondChatWidth=140..360 secondChatLines=3..24 secondChatSeconds=5..60 emojiButton
                -secondChat -secondChatPms -secondChatHidePmsInMain -adBlock -mentions -mentionSound -pmSound -emotes -tpaGuard -checkStrangers
                -msgCommand -colorFormat -colorBold -colorFrom -colorTo"""),
        TOOLS("Tools", "Streamer mode, calculator, item info, places and performance", Items.COMPARATOR, """
                -streamerMode -itemInfo -ahPrices -shulkerPreview -calcInventory -calcChests -placesDeath -placesShow -placesBeam
                -performance.* -search.* -gallery.*""");

        public final String title, about;
        private final Item item;
        private final String words;
        private ItemStack icon;

        Area(String title, String about, Item item, String words) {
            this.title = title;
            this.about = about;
            this.item = item;
            this.words = words;
        }

        public ItemStack icon() {
            if (icon == null) icon = Icons.of(item);
            return icon;
        }
    }

    static final Gson GSON = new GsonBuilder().serializeNulls().disableHtmlEscaping().create();
    /** The packs are no setting of the mod, so they have their own name in a profile. */
    static final String PACKS = "packs";
    /** The second chat stands where the player wants it, a HUD from somebody else does not move it. */
    private static final String CHAT = "chat";
    /** How everything is from the start. Only for reading. */
    static final FroschConfig DEFAULT = new FroschConfig();
    /** Settings that are a place in a list, and how long the list is. */
    private static final Map<String, Integer> COUNTS = Map.of("crosshairStyle", Crosshair.STYLES.length, "hitMarkerStyle", HitMark.STYLES.length,
            "hitSound", Hits.SOUNDS.length, "totemColors", Looks.TOTEMS.length);
    /** Names that would not explain themselves. */
    private static final Map<String, String> TITLES = Map.of("hudSpots", "Places of the parts", "hud.pins", "Places of the parts", "hud.order", "Order of the parts",
            "hud.when", "When parts are shown", "textureMix", "Texture mixer", PACKS, "Texture packs", "itemLooks", "Item model", "home.tiles", "Parts of the start page",
            "crosshairPixels", "Painted crosshair", "fit", "Styles and sizes");
    static final Map<String, Setting> SETTINGS = new LinkedHashMap<>();

    static {
        for (Area a : Area.values()) describe(a);
    }

    /** One setting. group is the class it is in, or null when it is right in FroschConfig. min and max are only for codes. */
    record Setting(String path, Area area, Field group, Field field, boolean shared, double min, double max) {
        Object get(FroschConfig c) {
            try {
                return field.get(group == null ? c : group.get(c));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }

        JsonElement read(FroschConfig c) {
            return GSON.toJsonTree(get(c), field.getGenericType());
        }

        /** False when the value does not fit to the setting; then nothing changes. */
        boolean write(FroschConfig c, JsonElement value) {
            try {
                Object v = GSON.fromJson(value, field.getGenericType());
                if (v == null && get(DEFAULT) != null) return false;
                field.set(group == null ? c : group.get(c), v);
                return true;
            } catch (IllegalAccessException | RuntimeException e) {
                FroschClient.LOG.warn("Setting {} of a profile: {}", path, e.toString());
                return false;
            }
        }
    }

    private ProfileParts() {
    }

    // ---------- the list of settings ----------

    private static void describe(Area area) {
        List<String> stars = new ArrayList<>();
        for (String word : area.words.strip().split("\\s+")) {
            if (word.endsWith(".*")) stars.add(word.substring(0, word.length() - 2));
            else add(area, word);
        }
        for (String star : stars) {
            boolean own = star.startsWith("-");
            String group = own ? star.substring(1) : star;
            try {
                for (Field f : FroschConfig.class.getField(group).getType().getFields()) {
                    Class<?> t = f.getType();
                    String path = group + "." + f.getName();
                    if (t != boolean.class && t != int.class && t != float.class && t != String.class) continue;
                    if (Modifier.isStatic(f.getModifiers()) || Modifier.isTransient(f.getModifiers()) || SETTINGS.containsKey(path)) continue;
                    // nobody knows what is written in a text, so it stays on this computer
                    add(area, own || t == String.class ? "-" + path : path);
                }
            } catch (NoSuchFieldException e) {
                FroschClient.LOG.warn("Profiles: there are no settings called {}", group);
            }
        }
    }

    private static void add(Area area, String word) {
        boolean shared = !word.startsWith("-");
        int cut = word.indexOf('='), dot = word.indexOf('.');
        String path = word.substring(shared ? 0 : 1, cut < 0 ? word.length() : cut), range = cut < 0 ? "" : word.substring(cut + 1);
        if (cut >= 0 && dot > cut) dot = -1;
        try {
            Field group = dot < 0 ? null : FroschConfig.class.getField(path.substring(0, path.indexOf('.')));
            Field field = (group == null ? FroschConfig.class : group.getType()).getField(path.substring(path.indexOf('.') + 1));
            Setting plain = new Setting(path, area, group, field, shared, 0, 0);
            double min = 0, max = 0xFFFFFF;
            if (COUNTS.containsKey(path)) max = COUNTS.get(path) - 1;
            else if (range.contains("..")) {
                min = Double.parseDouble(range.substring(0, range.indexOf("..")));
                max = Double.parseDouble(range.substring(range.indexOf("..") + 2));
            } else if (range.isEmpty() && plain.get(DEFAULT) instanceof Number n) {
                // nobody said how far it goes, but the value from the start tells it: a color stays a color, everything else keeps about its size
                double d = n.doubleValue();
                boolean color = d == -1 || d > 5000;
                min = color ? Math.min(d, 0) : Math.min(4 * d, 0);
                max = color ? max : Math.max(100, 4 * Math.abs(d));
            }
            SETTINGS.put(path, new Setting(path, area, group, field, shared, min, max));
        } catch (NoSuchFieldException e) {
            FroschClient.LOG.warn("Profiles: there is no setting called {}", path);
        }
    }

    /** The area a value of a profile belongs to, or null when this version does not know it. */
    static Area area(String path) {
        if (path.equals(PACKS)) return Area.TEXTURES;
        Setting s = SETTINGS.get(path);
        return s == null ? null : s.area;
    }

    /** What a setting is called in a list: "crosshairSize" becomes "Crosshair size". */
    static String title(String path) {
        String known = TITLES.get(path);
        if (known != null) return known;
        String name = path.substring(path.indexOf('.') + 1).replaceAll("([A-Z])", " $1").toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    // ---------- values ----------

    /** How a setting is right now, or null when this version does not know it. */
    static JsonElement now(String path) {
        if (path.equals(PACKS)) return GSON.toJsonTree(MyLooks.packsNow());
        Setting s = SETTINGS.get(path);
        return s == null ? null : s.read(FroschConfig.get());
    }

    /** Everything in these areas as it is right now. */
    static JsonObject now(Collection<Area> areas) {
        JsonObject out = new JsonObject();
        for (Setting s : SETTINGS.values()) if (areas.contains(s.area)) out.add(s.path, s.read(FroschConfig.get()));
        if (areas.contains(Area.TEXTURES)) out.add(PACKS, now(PACKS));
        return out;
    }

    /** New settings with these values in them. Everything else is like from the start. */
    static FroschConfig filled(JsonObject values) {
        FroschConfig c = new FroschConfig();
        for (Map.Entry<String, JsonElement> e : values.entrySet()) {
            Setting s = SETTINGS.get(e.getKey());
            if (s != null) s.write(c, e.getValue());
        }
        return c;
    }

    /** A value as a text that is the same for the same value, whatever order its parts are in. */
    static String text(JsonElement e) {
        StringBuilder out = new StringBuilder();
        if (e instanceof JsonObject o) new TreeMap<>(o.asMap()).forEach((k, v) -> out.append(k).append(':').append(text(v)).append(';'));
        else if (e instanceof JsonArray a) a.forEach(v -> out.append(text(v)).append(','));
        else return String.valueOf(e);
        return "(" + out + ")";
    }

    // ---------- the HUD and the outfit in one piece ----------

    /** The HUD in these settings as a layout. It shares its lists with them. */
    static Layout layout(FroschConfig c) {
        Layout l = new Layout();
        l.spots = c.hudSpots;
        l.pins = c.hud.pins;
        l.style = c.hud.style;
        l.styles = c.hud.styles;
        l.when = c.hud.when;
        l.choices = c.hud.choices;
        l.order = c.hud.order;
        l.locked = c.hud.locked;
        l.keys = c.hud.keys;
        for (Setting s : SETTINGS.values()) if (s.area == Area.HUD && s.get(c) instanceof Boolean on) l.switches.put(s.path, on);
        l.numbers.put("compassWidth", c.compassWidth);
        return l;
    }

    /** The values of a layout, the way they are in a profile. */
    static JsonObject values(Layout l) {
        FroschConfig c = new FroschConfig(), now = FroschConfig.get();
        c.hudSpots = new LinkedHashMap<>(l.spots);
        c.hud.pins = new LinkedHashMap<>(l.pins);
        if (!l.spots.containsKey(CHAT) && now.hudSpots.containsKey(CHAT)) {
            c.hudSpots.put(CHAT, now.hudSpots.get(CHAT));
            if (now.hud.pins.containsKey(CHAT)) c.hud.pins.put(CHAT, now.hud.pins.get(CHAT));
        }
        c.hud.style = l.style;
        c.hud.styles = l.styles;
        c.hud.when = l.when;
        c.hud.choices = l.choices;
        c.hud.order = l.order;
        c.hud.locked = l.locked;
        c.hud.keys = l.keys;
        l.switches.forEach((name, on) -> {
            Setting s = SETTINGS.get(name);
            if (on != null && s != null && s.area == Area.HUD && s.field.getType() == boolean.class) s.write(c, new JsonPrimitive(on));
        });
        Integer wide = l.numbers.get("compassWidth");
        if (wide != null) c.compassWidth = Math.max(120, Math.min(340, wide));
        JsonObject out = new JsonObject();
        for (Setting s : SETTINGS.values()) if (s.area == Area.HUD && !s.shared) out.add(s.path, s.read(c));
        return out;
    }

    /** What is worn in these settings. An own picture as a cape is not part of an outfit. */
    static Outfit outfit(FroschConfig c) {
        String cape = c.capeEnabled && !c.cape.startsWith("own:") ? c.cape : "";
        return new Outfit(cape, c.hat, c.face, c.wings, c.buddy, c.aura, c.trail, c.killEffect, c.accent & 0xFFFFFF, new Fit(c.fit));
    }

    /** The values of an outfit. ownCape: an own picture as the cape, or "". */
    static JsonObject values(Outfit o, String ownCape) {
        JsonObject out = new JsonObject();
        String cape = ownCape.isEmpty() ? o.cape() : ownCape;
        out.addProperty("capeEnabled", !cape.isEmpty());
        if (!cape.isEmpty()) out.addProperty("cape", cape);
        out.addProperty("hat", o.hat());
        out.addProperty("face", o.face());
        out.addProperty("wings", o.wings());
        out.addProperty("buddy", o.buddy());
        out.addProperty("aura", o.aura());
        out.addProperty("trail", o.trail());
        out.addProperty("killEffect", o.kill());
        out.addProperty("fit", o.fit().code());
        return out;
    }

    /** The values of a look without its packs. "hud" and "theme" are whole classes in there. */
    static JsonObject values(Look l) {
        JsonObject out = new JsonObject();
        l.settings.entrySet().forEach(e -> {
            if (SETTINGS.containsKey(e.getKey())) out.add(e.getKey(), e.getValue());
            else if (e.getValue() instanceof JsonObject o) o.entrySet().forEach(i -> {
                String path = e.getKey() + "." + i.getKey();
                if (SETTINGS.containsKey(path)) out.add(path, i.getValue());
            });
        });
        return out;
    }
}
