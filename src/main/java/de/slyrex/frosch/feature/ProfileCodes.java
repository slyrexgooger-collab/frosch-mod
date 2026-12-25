package de.slyrex.frosch.feature;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.ItemLook;
import de.slyrex.frosch.art.Art;
import de.slyrex.frosch.art.Dye;
import de.slyrex.frosch.config.HomeSettings;
import de.slyrex.frosch.config.HudSettings.Layout;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.ProfileParts.Area;
import de.slyrex.frosch.feature.ProfileParts.Setting;
import de.slyrex.frosch.feature.Profiles.Profile;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.ui.Design;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Profiles as a text for friends. Only settings that are marked for it go in, so nothing tells who or where the player is. What comes in was
 * written by anybody: only settings this version knows are taken, and every value is checked.
 */
public final class ProfileCodes {
    private static final String KIND = "profile", HUD = "hud";
    /** So many entries of a list or map are enough. */
    private static final int MOST = 200;
    /** Settings that make up the design of the menu, by their name in FroschConfig. */
    private static final Map<String, Design.Part> DESIGN = new LinkedHashMap<>();

    static {
        for (Design.Part p : Design.Part.values()) {
            DESIGN.put(switch (p) {
                case ACCENT -> "accent";
                case HEADINGS -> "theme.pixelHeadings";
                case TEXTS -> "theme.pixelTexts";
                case TEXT_SHADOW -> "theme.textShadow";
                case TEXT_SIZE -> "theme.textSize";
                default -> "theme." + p.name().toLowerCase(Locale.ROOT);
            }, p);
        }
    }

    private ProfileCodes() {
    }

    /** The design in these values. What they do not say is like now. */
    static Design design(JsonObject values) {
        Design d = Design.now();
        for (Map.Entry<String, Design.Part> e : DESIGN.entrySet()) if (values.get(e.getKey()) instanceof JsonPrimitive v) d = d.with(e.getValue(), number(v));
        return d;
    }

    private static int number(JsonPrimitive v) {
        return v.isBoolean() ? v.getAsBoolean() ? 1 : 0 : v.isNumber() ? (int) Math.max(-1, Math.min(0xFFFFFF, v.getAsDouble())) : 0;
    }

    // ---------- writing ----------

    /** Something of this area can go into a code. */
    public static boolean shared(Area a) {
        return a != Area.TOOLS;
    }

    /** Only what is different from the start goes in, so that the code stays short. */
    public static String write(Profile p) {
        FroschConfig c = ProfileParts.filled(p.values);
        JsonObject out = new JsonObject(), values = new JsonObject();
        JsonArray areas = new JsonArray();
        for (Area a : Area.values()) if (shared(a) && Profiles.has(p, a)) areas.add(a.name());
        out.addProperty("name", p.name);
        out.addProperty("icon", p.icon);
        out.add("areas", areas);
        // the HUD and the outfit have their own way to write themselves down, and that leaves out servers and own pictures
        if (Profiles.has(p, Area.HUD)) out.add(HUD, ShareCode.read(HUD, Layouts.code(ProfileParts.layout(c))));
        if (Profiles.has(p, Area.OUTFIT)) out.addProperty("outfit", ProfileParts.outfit(c).text());
        for (Setting s : ProfileParts.SETTINGS.values()) {
            JsonElement v = s.shared() && Profiles.has(p, s.area()) ? p.values.get(s.path()) : null;
            if (v != null) v = checked(s, v);
            if (v != null && !same(v, s.read(ProfileParts.DEFAULT))) values.add(s.path(), v);
        }
        out.add("values", values);
        return ShareCode.write(KIND, out);
    }

    private static boolean same(JsonElement a, JsonElement b) {
        return ProfileParts.text(a).equals(ProfileParts.text(b));
    }

    // ---------- reading ----------

    /** The profile in a code, or null when it is none. It is not saved and not used yet. */
    public static Profile read(String code) {
        JsonObject in = ShareCode.read(KIND, code);
        if (in == null) return null;
        try {
            Profile p = new Profile();
            p.name = Profiles.name(in.get("name").getAsString().replaceAll("[^\\p{L}\\p{N} .,'+-]", ""));
            if (p.name.isEmpty()) p.name = "From a friend";
            String icon = in.get("icon").getAsString();
            if (icon.matches("[a-z0-9_]{1,60}")) p.icon = icon;
            JsonObject values = in.getAsJsonObject("values");
            for (Area a : Area.values()) {
                if (!shared(a) || !in.getAsJsonArray("areas").contains(new JsonPrimitive(a.name()))) continue;
                for (Setting s : ProfileParts.SETTINGS.values()) {
                    if (s.area() != a || !s.shared()) continue;
                    JsonElement v = values.has(s.path()) ? checked(s, values.get(s.path())) : null;
                    p.values.add(s.path(), v == null ? s.read(ProfileParts.DEFAULT) : v);
                }
                JsonObject more = null;
                if (a == Area.HUD) {
                    Layout l = Layouts.read(ShareCode.write(HUD, in.getAsJsonObject(HUD)));
                    if (l != null) more = ProfileParts.values(l);
                } else if (a == Area.OUTFIT) {
                    Outfit o = Outfit.read(in.get("outfit").getAsString());
                    if (o != null) more = ProfileParts.values(o, "");
                }
                if (more != null) more.entrySet().forEach(e -> p.values.add(e.getKey(), e.getValue()));
            }
            return p.values.isEmpty() ? null : p;
        } catch (RuntimeException e) {
            // something is missing or of another kind than it should be
            return null;
        }
    }

    /** The value if it makes sense for the setting, pulled into its range; null if not. One broken value does not spoil the others. */
    private static JsonElement checked(Setting s, JsonElement v) {
        try {
            return fitting(s, v);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static JsonElement fitting(Setting s, JsonElement v) {
        Class<?> t = s.field().getType();
        if (DESIGN.containsKey(s.path())) {
            if (!(v instanceof JsonPrimitive p) || p.isString()) return null;
            Design.Part part = DESIGN.get(s.path());
            int n = Design.POND.with(part, number(p)).get(part);
            return t == boolean.class ? new JsonPrimitive(n > 0) : new JsonPrimitive(n);
        }
        if (t == boolean.class) return v instanceof JsonPrimitive p && p.isBoolean() ? p : null;
        if (t == int.class || t == float.class) {
            if (!(v instanceof JsonPrimitive p) || !p.isNumber()) return null;
            double n = Math.max(s.min(), Math.min(s.max(), p.getAsDouble()));
            return Double.isNaN(n) ? null : t == int.class ? new JsonPrimitive((int) Math.round(n)) : new JsonPrimitive((float) n);
        }
        return switch (s.path()) {
            case "home.scene", "home.pose" -> word(v, "[a-z_]{1,24}");
            // a painted crosshair that cannot be read becomes the one from the start
            case "crosshairPixels" -> word(v, "[ -~]{0,90}");
            case "quickSwitches" -> words(v);
            case "home.tiles" -> tiles(v);
            case "textureMix" -> map(v, (id, style) -> TextureMixer.category(id) != null && TextureMixer.category(id).id().equals(id) && style(style) ? style : null);
            case "soundVolumes" -> map(v, (group, n) -> Sounds.GROUPS.containsKey(group) ? new JsonPrimitive(within(n.getAsInt(), 0, 100)) : null);
            case "itemLooks" -> map(v, (id, look) -> id.matches("[a-z0-9_.-]{1,40}:[a-z0-9_./-]{1,80}") ? item(look) : null);
            default -> null;
        };
    }

    private static JsonElement word(JsonElement v, String pattern) {
        return v instanceof JsonPrimitive p && p.isString() && p.getAsString().matches(pattern) ? p : null;
    }

    private static JsonElement words(JsonElement v) {
        JsonArray out = new JsonArray();
        for (JsonElement e : v.getAsJsonArray()) if (out.size() < MOST && word(e, "[a-zA-Z0-9_]{1,24}") != null) out.add(e);
        return out;
    }

    private static JsonElement map(JsonElement v, BiFunction<String, JsonElement, JsonElement> check) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> e : v.getAsJsonObject().entrySet()) {
            JsonElement fine = out.size() < MOST ? check.apply(e.getKey(), e.getValue()) : null;
            if (fine != null) out.add(e.getKey(), fine);
        }
        return out;
    }

    /** Styles that come with the mod, and colors. The ones out of a pack have its file name in them, so they stay out. */
    private static boolean style(JsonElement v) {
        String s = v.getAsString();
        if (s.startsWith("orig:")) return Art.get(s.substring(5)) != null;
        return Dye.isColor(s) && s.matches("[a-z]{1,8}(:[a-zA-Z0-9_]{1,20}){1,4}") && (!s.startsWith("fx:") || Dye.effect(s) != null);
    }

    private static JsonElement item(JsonElement v) {
        ItemLook l = ProfileParts.GSON.fromJson(v, ItemLook.class);
        l.ground = within(l.ground, 10, 400);
        l.hand = within(l.hand, 10, 300);
        l.handX = within(l.handX, -100, 100);
        l.handY = within(l.handY, -100, 100);
        l.handZ = within(l.handZ, -100, 100);
        l.tiltX = within(l.tiltX, -180, 180);
        l.tiltY = within(l.tiltY, -180, 180);
        l.tiltZ = within(l.tiltZ, -180, 180);
        return ProfileParts.GSON.toJsonTree(l);
    }

    private static JsonElement tiles(JsonElement v) {
        // nobody changed the start page
        if (v.isJsonNull()) return JsonNull.INSTANCE;
        JsonArray out = new JsonArray();
        for (JsonElement e : v.getAsJsonArray()) {
            HomeSettings.Tile t = ProfileParts.GSON.fromJson(e, HomeSettings.Tile.class);
            if (out.size() >= 40 || t.id == null || !t.id.matches("[a-zA-Z0-9_]{1,24}")) continue;
            out.add(ProfileParts.GSON.toJsonTree(new HomeSettings.Tile(t.id, within(t.cols, 1, 4), within(t.rows, 1, 4))));
        }
        return out;
    }

    private static int within(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
