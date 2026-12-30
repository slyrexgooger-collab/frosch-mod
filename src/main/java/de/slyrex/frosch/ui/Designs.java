package de.slyrex.frosch.ui;

import java.util.stream.IntStream;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ThemeSettings.Own;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.feature.ShareCode;
import de.slyrex.frosch.ui.Design.Part;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static de.slyrex.frosch.ui.Design.Part.*;

/** Ready-made designs, the ones the player saved, codes for friends, and the way back after a change. */
public final class Designs {
    public record Preset(String name, Design design) {
    }

    /** Belongs to a secret: black with bright yellow, like the coin itself. */
    static final Preset COINS = preset("Coins", ACCENT, 0xFFE61F, SECOND, 0xFFB800, BLEND, 1, BASE, 0x0D0C08, PATTERN, 17, GRAIN, 34, ROUNDNESS, 1, HEADINGS, 1, BACKDROP, Backdrop.COINS, AMOUNT, 45,
            WATER, 0xA87400, PADS, 0xFFD21F, MASCOT, Mascot.COIN);
    /** And the one of the second secret: ripe bananas in the sun. */
    static final Preset BANANAS = preset("Bananas", ACCENT, 0x4F8A1C, SECOND, 0x8A5418, BASE, 0xFFE58A, OPACITY, 100, HEADINGS, 1, BACKDROP, Backdrop.BANANAS, AMOUNT, 45,
            WATER, 0xE2AE22, PADS, 0x5C9A2C, MASCOT, Mascot.BANANA);
    /** The third one: dark red and cream. */
    static final Preset SMOKE = preset("Red frog", ACCENT, 0xE6E6CC, SECOND, 0xE8A09A, BASE, 0x360309, OPACITY, 97, ROUNDNESS, 1, HEADINGS, 1, BACKDROP, Backdrop.SMOKE, AMOUNT, 55,
            WATER, 0x7A0F1A, PADS, 0xC4303A, MASCOT, Mascot.SMOKER);
    /** The fourth one: light blue wool and a little orange. */
    static final Preset SHEEP = preset("Blue sheep", ACCENT, 0xC24E24, SECOND, 0x0E7F98, BASE, 0xBDEEF8, OPACITY, 100, ROUNDNESS, 2, HEADINGS, 1, BACKDROP, Backdrop.SHEEP, AMOUNT, 40,
            WATER, 0x2FC2DA, PADS, 0xF2FCFF, MASCOT, Mascot.SHEEP);
    /** The numbers for blocks, animals and backdrops are places in Theme.BLOCKS, Mascot.NAMES and Backdrop.NAMES. */
    private static final List<Preset> PRESETS = List.of(
            preset("Pond"),
            preset("Block", ACCENT, 0x86CF55, BASE, 0x2B2119, PATTERN, 1, GRAIN, 40, OPACITY, 100, ROUNDNESS, 0, EDGES, 2, SHADOWS, 0, HEADINGS, 1, TEXTS, 1,
                    TEXT_SHADOW, 1, NAVIGATION, 2, BACKDROP, 6, AMOUNT, 40, WATER, 0x3F76E4, PADS, 0x3F8F2F),
            preset("Chest", ACCENT, 0x3F7F2A, BASE, 0xC6C6C6, OPACITY, 100, ROUNDNESS, 0, EDGES, 2, SHADOWS, 0, HEADINGS, 1, TEXTS, 1,
                    NAVIGATION, 2, BACKDROP, 0, WATER, 0x3F76E4, PADS, 0x3F8F2F),
            preset("Midnight", ACCENT, 0x93A8FF, SECOND, 0x7CE7FF, BLEND, 1, BASE, 0x0C1122, BACKDROP, 5, AMOUNT, 90, NAVIGATION, 1),
            preset("Neon", ACCENT, 0xFF3DD4, SECOND, 0x2BE4FF, BLEND, 1, BASE, 0x0B0616, OPACITY, 90, ROUNDNESS, 1, BACKDROP, 6, AMOUNT, 70,
                    WATER, 0x5A14A0, PADS, 0x22D3EE),
            preset("Sakura", ACCENT, 0xFF9EC4, SECOND, 0xFFC9A8, BLEND, 2, BASE, 0x26161F, PATTERN, 6, GRAIN, 14, BACKDROP, 4, AMOUNT, 60,
                    WATER, 0x8C4A6E, PADS, 0x86B86B),
            preset("End", ACCENT, 0xCF93FF, BASE, 0x150D1F, PATTERN, 12, GRAIN, 45, ROUNDNESS, 1, EDGES, 2, BACKDROP, 5, AMOUNT, 80,
                    WATER, 0x2B1748, PADS, 0xDFE3A6),
            preset("Nether", ACCENT, 0xFF8442, SECOND, 0xFFC83D, BLEND, 1, BASE, 0x210E0C, PATTERN, 8, GRAIN, 45, ROUNDNESS, 1, EDGES, 2, BACKDROP, 7, AMOUNT, 90,
                    WATER, 0xD4500F, PADS, 0x7A2230),
            preset("Ice", ACCENT, 0x1F86D1, SECOND, 0x1FA0B8, BLEND, 1, BASE, 0xE6F2FA, PATTERN, 14, GRAIN, 22, BACKDROP, 2, AMOUNT, 90,
                    WATER, 0x8CCBF2, PADS, 0xF2FAFF),
            preset("Gold", ACCENT, 0xFFCF4A, SECOND, 0xFF9E2C, BLEND, 2, BASE, 0x19140A, PATTERN, 16, GRAIN, 9, ROUNDNESS, 2, AMOUNT, 70,
                    WATER, 0xA86E12, PADS, 0xD9A62E),
            preset("Paper", ACCENT, 0x2E8B62, BASE, 0xF4EFE4, ROUNDNESS, 2, BACKDROP, 0),
            preset("Ocean", ACCENT, 0x3CCBF2, SECOND, 0x4A86FF, BLEND, 1, BASE, 0x081C2B, PATTERN, 15, GRAIN, 28, BACKDROP, 3, AMOUNT, 70,
                    WATER, 0x1273AA, PADS, 0x3FC48F),
            preset("Mono", ACCENT, 0xE9E9E9, BASE, 0x131313, ROUNDNESS, 2, BACKDROP, 0, NAVIGATION, 1, MASCOT, 11, WATER, 0x333333, PADS, 0x6A6A6A),
            preset("Deep dark", ACCENT, 0x2FE3D2, SECOND, 0x1F9FC5, BLEND, 1, BASE, 0x060B0F, PATTERN, 3, GRAIN, 34, ROUNDNESS, 0, EDGES, 2,
                    WATER, 0x0A3D49, PADS, 0x14757F),
            preset("Candy", ACCENT, 0xE3559F, SECOND, 0x8A78FF, BLEND, 1, BASE, 0xFDECF4, BACKDROP, 3, AMOUNT, 60, WATER, 0xF7A8CF, PADS, 0x8FD9B6),
            preset("Retro", ACCENT, 0x2F5D2B, BASE, 0xA3B547, OPACITY, 100, ROUNDNESS, 0, EDGES, 2, SHADOWS, 0, HEADINGS, 1, TEXTS, 1,
                    NAVIGATION, 2, BACKDROP, 0, WATER, 0x5F7F2F, PADS, 0x2F5D2B));

    private static final int STEPS = 40;
    /** The designs before the last changes, the newest one first. */
    private static final ArrayDeque<Design> BEFORE = new ArrayDeque<>();
    private static Design last;
    private static long changedAt;
    /** Saved designs that were already read. */
    private static final Map<Own, Design> READ = new IdentityHashMap<>();

    private Designs() {
    }

    /** The designs everybody has. */
    public static List<Preset> shown() {
        return PRESETS;
    }

    /** All ready-made designs; the ones of found secrets come first. */
    public static List<Preset> presets() {
        List<Preset> all = new ArrayList<>(PRESETS);
        if (Secrets.has(Secrets.Secret.COINS)) all.addFirst(COINS);
        if (Secrets.has(Secrets.Secret.BANANAS)) all.addFirst(BANANAS);
        if (Secrets.has(Secrets.Secret.SMOKE)) all.addFirst(SMOKE);
        if (Secrets.has(Secrets.Secret.SHEEP)) all.addFirst(SHEEP);
        return all;
    }

    /** A design that differs from the pond in some parts: part, value, part, value ... */
    private static Preset preset(String name, Object... parts) {
        Design d = Design.POND;
        for (int i = 0; i < parts.length; i += 2) d = d.with((Part) parts[i], (Integer) parts[i + 1]);
        return new Preset(name, d);
    }

    // ---------- changes ----------

    /** A round design without any pictures, for the phone. */
    static Design plain(int base, int accent) {
        return Design.POND.with(Part.BASE, base).with(Part.ACCENT, accent & 0xFFFFFF).with(Part.OPACITY, 100);
    }

    /** Called in every frame of the menu: notices each change of a setting, whoever made it, and remembers the design before it. */
    static void check() {
        if (last != null && last.unchanged()) return;
        Design now = Design.now();
        long time = Anim.millis();
        if (last != null) {
            // everything a slider passes on its way is one change
            if (time - changedAt > 700) {
                BEFORE.push(last);
                if (BEFORE.size() > STEPS) BEFORE.removeLast();
            }
            changedAt = time;
        }
        last = now;
        Gfx.applyTheme();
    }

    public static boolean canUndo() {
        return !BEFORE.isEmpty();
    }

    public static void undo() {
        if (BEFORE.isEmpty()) return;
        last = BEFORE.pop();
        last.apply();
        Gfx.applyTheme();
    }

    /** Takes over a ready-made or shared design; the sizes and the speed stay as the player likes them. */
    public static void use(Design d) {
        changedAt = 0;
        d.comfortOf(Design.now()).apply();
    }

    /** True if the menu looks like this design right now. */
    public static boolean active(Design d) {
        return last != null && d.comfortOf(last).equals(last);
    }

    /** Colors that fit together and everything else by chance. The place of the navigation stays. */
    public static void random() {
        Random r = new Random();
        float hue = r.nextFloat(), tone = r.nextInt(3) > 0 ? hue : (hue + 0.5f) % 1;
        boolean light = r.nextInt(4) == 0, pixel = r.nextInt(3) == 0;
        use(Design.now()
                .with(ACCENT, Gfx.hsv(hue, 0.4f + 0.45f * r.nextFloat(), 0.85f + 0.15f * r.nextFloat()))
                .with(SECOND, Gfx.hsv((hue + 0.07f + 0.12f * r.nextFloat()) % 1, 0.4f + 0.45f * r.nextFloat(), 0.9f))
                .with(BLEND, r.nextInt(4))
                .with(BASE, light ? Gfx.hsv(tone, 0.03f + 0.1f * r.nextFloat(), 0.9f + 0.08f * r.nextFloat()) : Gfx.hsv(tone, 0.2f + 0.45f * r.nextFloat(), 0.05f + 0.12f * r.nextFloat()))
                .with(PATTERN, r.nextInt(3) == 0 ? 1 + r.nextInt(Theme.BLOCKS.length - 1) : 0)
                .with(GRAIN, 12 + r.nextInt(20))
                .with(WATER, r.nextBoolean() ? -1 : Gfx.hsv(r.nextFloat(), 0.5f, light ? 0.85f : 0.55f))
                .with(PADS, r.nextBoolean() ? -1 : Gfx.hsv(r.nextFloat(), 0.45f, 0.75f))
                .with(ROUNDNESS, pixel ? 0 : r.nextInt(4))
                .with(EDGES, pixel ? 2 : r.nextInt(3))
                .with(HEADINGS, pixel || r.nextInt(5) == 0 ? 1 : 0)
                .with(TEXTS, pixel ? 1 : 0)
                .with(TEXT_SHADOW, pixel ? 1 : 0)
                .with(BACKDROP, r.nextInt(Backdrop.COINS))
                .with(AMOUNT, 40 + r.nextInt(50))
                .with(MASCOT, Design.now().get(MASCOT)));
    }

    // ---------- own designs ----------

    /** The saved designs. Broken entries of an edited file are thrown away. */
    public static List<Own> own() {
        List<Own> all = FroschConfig.get().theme.own;
        all.removeIf(o -> o == null || o.name == null || o.values == null);
        return all;
    }

    public static Design of(Own o) {
        return READ.computeIfAbsent(o, k -> Design.read(k.values));
    }

    /** Saves the design of the menu under a name that is still free. */
    public static Own save() {
        int n = own().size() + 1;
        while (named("Design " + n)) n++;
        return add("Design " + n, Design.now());
    }

    private static boolean named(String name) {
        return own().stream().anyMatch(o -> o.name.equalsIgnoreCase(name));
    }

    private static Own add(String name, Design d) {
        Own o = new Own();
        o.name = name;
        o.values = d.json();
        FroschConfig.get().theme.own.add(o);
        FroschConfig.save();
        return o;
    }

    /** Goes back to a saved design with all of its sizes. */
    public static void use(Own o) {
        changedAt = 0;
        of(o).apply();
    }

    public static void delete(Own o) {
        READ.remove(o);
        FroschConfig.get().theme.own.remove(o);
        FroschConfig.save();
    }

    // ---------- codes ----------

    /** A text to send to friends. */
    public static String code(String name, Design d) {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.add("design", d.json());
        return ShareCode.write("theme", o);
    }

    /** Saves and shows a design from a friend. False if the text is no design. */
    public static boolean take(String code) {
        JsonObject o = ShareCode.read("theme", code);
        if (o == null || !o.has("design") || !o.get("design").isJsonObject()) return false;
        String name = o.has("name") && o.get("name").isJsonPrimitive() ? o.get("name").getAsString().replaceAll("[^\\p{L}\\p{N} .,'+-]", "").strip() : "";
        if (name.length() > 24) name = name.substring(0, 24);
        Design d = Design.read(o.getAsJsonObject("design"));
        // what belongs to a secret stays a secret
        int who = d.get(MASCOT), around = d.get(BACKDROP);
        if (IntStream.of(Mascot.choices()).noneMatch(i -> i == who)) d = d.with(MASCOT, Mascot.BUDDY);
        if (IntStream.of(Backdrop.choices()).noneMatch(i -> i == around)) d = d.with(BACKDROP, 0);
        add(name.isEmpty() ? "From a friend" : name, d.comfortOf(Design.now()));
        use(d);
        return true;
    }

    /** Names of all blocks for the window in plain words. */
    public static String[] blockNames() {
        List<String> out = new ArrayList<>();
        for (String id : Theme.BLOCKS) out.add(id.isEmpty() ? "No block" : Character.toUpperCase(id.charAt(0)) + id.substring(1).replace('_', ' '));
        return out.toArray(new String[0]);
    }
}
