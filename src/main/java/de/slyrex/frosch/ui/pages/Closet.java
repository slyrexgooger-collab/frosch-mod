package de.slyrex.frosch.ui.pages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ClosetSettings;
import de.slyrex.frosch.config.ClosetSettings.Saved;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Moments;
import de.slyrex.frosch.feature.ShareCode;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/** Everything that can be done in the wardrobe, without the pictures: putting things on with a way back, stars, dice, saved outfits and their codes. */
final class Closet {
    /** What was worn before a change. The cape is kept on its own, because an own picture is not part of an outfit. */
    private record Before(Outfit outfit, boolean caped, String cape) {
    }

    private static final int STEPS = 50, MOST = 60, NAME = 24;
    private static final String OWN = "own:";
    private static final Deque<Before> BEFORE = new ArrayDeque<>();
    /** Who drags a slider changes something many times, but wants to go back only once. */
    private static Object lastChange;
    private static long lastAt;

    private static final Set<Thing> FAVORITES = new HashSet<>(), WORN = new HashSet<>();
    private static final Set<Slot> LOCKED = EnumSet.noneOf(Slot.class), SEEN = EnumSet.noneOf(Slot.class);
    private static final Map<Saved, Outfit> READ = new IdentityHashMap<>();

    private Closet() {
    }

    private static ClosetSettings settings() {
        return FroschConfig.get().closet;
    }

    /** Reads the settings again; called when the page opens, because a profile may have changed them. */
    static void load() {
        ClosetSettings c = settings();
        things(c.favorites, FAVORITES);
        things(c.worn, WORN);
        slots(c.locked, LOCKED);
        slots(c.seenIn5, SEEN);
        READ.clear();
        c.outfits.removeIf(s -> s == null || s.name == null || s.look == null || s.cape == null || Outfit.read(s.look) == null);
    }

    private static void things(List<String> names, Set<Thing> into) {
        into.clear();
        for (Slot s : Slot.values()) for (Thing t : Wardrobe.all(s)) if (names.contains(t.toString())) into.add(t);
    }

    private static void slots(List<String> names, Set<Slot> into) {
        into.clear();
        for (Slot s : Slot.values()) if (names.contains(s.name())) into.add(s);
    }

    private static <T> void keep(T what, boolean on, Set<T> all, Collection<String> names) {
        if (on ? !all.add(what) : !all.remove(what)) return;
        if (on) names.add(what.toString());
        else names.remove(what.toString());
        FroschConfig.save();
    }

    // ---------- putting on ----------

    /** Remembers what is worn right now. what: the same thing again within a moment is only one step. */
    private static void remember(Object what) {
        long now = Anim.millis();
        if (what == null || !what.equals(lastChange) || now - lastAt > 1500) {
            FroschConfig c = FroschConfig.get();
            BEFORE.addLast(new Before(Outfit.mine(), c.capeEnabled, c.cape));
            if (BEFORE.size() > STEPS) BEFORE.removeFirst();
        }
        lastChange = what;
        lastAt = now;
    }

    static void wear(Thing thing, int style) {
        remember(null);
        Outfit.wear(thing.slot(), thing.id(), style);
        if (thing.isNew()) keep(thing, true, WORN, settings().worn);
        ClosetStage.puff(thing.slot(), color(thing, style));
        Moments.happened(Moments.Moment.OUTFIT);
    }

    static void takeOff(Slot slot) {
        if (Outfit.mine().id(slot).isEmpty()) return;
        remember(null);
        Outfit.wear(slot, "", 0);
        ClosetStage.puff(slot, 0xFFFFFF);
    }

    /** Takes the cape off or puts it on again. */
    static void cape(boolean on) {
        remember(null);
        FroschConfig.get().capeEnabled = on;
        FroschConfig.save();
    }

    static void takeAllOff() {
        remember(null);
        for (Slot s : Slot.values()) Outfit.wear(s, "", 0);
        ClosetStage.puff(null, 0xFFFFFF);
    }

    /** Changes a size, the place or the hat of the buddy; what is one of the numbers in Fit. */
    static void fit(int what, int value) {
        if (Outfit.mine().fit().get(what) == value) return;
        remember("fit " + what);
        Outfit.fit(what, value);
    }

    static boolean canUndo() {
        return !BEFORE.isEmpty();
    }

    static void undo() {
        if (BEFORE.isEmpty()) return;
        Before last = BEFORE.removeLast();
        lastChange = null;
        last.outfit.putOn();
        FroschConfig c = FroschConfig.get();
        c.capeEnabled = last.caped;
        c.cape = last.cape;
        ClosetStage.puff(null, 0xFFFFFF);
    }

    /** Something else in every place that is not locked, also in any of its styles. Sometimes a place stays empty. */
    static void random() {
        remember(null);
        ThreadLocalRandom dice = ThreadLocalRandom.current();
        Outfit o = Outfit.mine();
        for (Slot s : Slot.values()) {
            if (LOCKED.contains(s)) continue;
            List<Thing> all = Wardrobe.all(s);
            Thing t = all.get(dice.nextInt(all.size()));
            o = dice.nextInt(6) == 0 ? o.with(s, "", 0) : o.with(s, t.id(), dice.nextInt(Math.max(1, t.styles().size())));
        }
        o.putOn();
        ClosetStage.puff(null, Gfx.ACCENT);
        Moments.happened(Moments.Moment.OUTFIT);
    }

    /** The style a thing comes in when it is put on. */
    static int style(Thing thing) {
        return Math.min(Outfit.remembered(thing.slot(), thing.id()), Math.max(0, thing.styles().size() - 1));
    }

    static String styleName(Thing thing, int style) {
        return style < thing.styles().size() ? thing.styles().get(style).name() : "";
    }

    /** Color of a style; the ones named after the theme have its color. */
    static int color(Thing thing, int style) {
        if (style >= thing.styles().size()) return Gfx.ACCENT;
        Wardrobe.Style s = thing.styles().get(style);
        return s.name().equals("Theme") ? Gfx.ACCENT : 0xFF000000 | s.color();
    }

    // ---------- marks ----------

    static boolean likes(Thing thing) {
        return FAVORITES.contains(thing);
    }

    static void like(Thing thing) {
        keep(thing, !likes(thing), FAVORITES, settings().favorites);
    }

    /** New in this version, and the player never had it on. */
    static boolean isNew(Thing thing) {
        return thing.isNew() && !WORN.contains(thing);
    }

    static boolean locked(Slot slot) {
        return LOCKED.contains(slot);
    }

    static void lock(Slot slot) {
        keep(slot, !locked(slot), LOCKED, settings().locked);
    }

    /** The list of this place has new things and was never opened. */
    static boolean hasNews(Slot slot) {
        return !SEEN.contains(slot);
    }

    static void seen(Slot slot) {
        keep(slot, true, SEEN, settings().seenIn5);
    }

    // ---------- outfits ----------

    static List<Saved> outfits() {
        return settings().outfits;
    }

    static Outfit outfit(Saved s) {
        return READ.computeIfAbsent(s, k -> Outfit.read(k.look).withColor(Gfx.ACCENT & 0xFFFFFF));
    }

    /** The own picture that is worn as a cape, or "". */
    private static String ownCape() {
        FroschConfig c = FroschConfig.get();
        return c.capeEnabled && c.cape.startsWith(OWN) ? c.cape : "";
    }

    static boolean wears(Outfit o, String cape) {
        return o.equals(Outfit.mine()) && cape.equals(ownCape());
    }

    /** Saves what is worn right now; null if there is nothing to save. */
    static Saved save() {
        if (Outfit.mine().isEmpty()) {
            Ui.note("Put something on first");
            return null;
        }
        if (full()) return null;
        Saved s = new Saved();
        s.name = freeName(nameFor(Outfit.mine()));
        settings().outfits.add(s);
        update(s);
        return s;
    }

    private static boolean full() {
        if (settings().outfits.size() < MOST) return false;
        Ui.note("There is no room for more outfits");
        return true;
    }

    /** Puts what is worn right now into an outfit that is already there. */
    static void update(Saved s) {
        s.look = Outfit.mine().text();
        s.cape = ownCape();
        READ.remove(s);
        FroschConfig.save();
    }

    static void delete(Saved s) {
        settings().outfits.remove(s);
        READ.remove(s);
        FroschConfig.save();
    }

    static void use(Outfit o, String ownCape) {
        remember(null);
        o.putOn();
        FroschConfig c = FroschConfig.get();
        String cape = ownCape.isEmpty() ? o.cape() : ownCape;
        c.capeEnabled = !cape.isEmpty();
        if (c.capeEnabled) c.cape = cape;
        ClosetStage.puff(null, Gfx.ACCENT);
        Moments.happened(Moments.Moment.OUTFIT);
    }

    /** An outfit is called after the first thing one sees on it. */
    static String nameFor(Outfit o) {
        for (Slot s : new Slot[]{Slot.HAT, Slot.BUDDY, Slot.WINGS, Slot.FACE, Slot.AURA, Slot.TRAIL, Slot.KILL}) {
            if (o.thing(s) != null) return o.thing(s).title();
        }
        return "Outfit";
    }

    private static String freeName(String name) {
        String free = name;
        for (int i = 2; taken(free); i++) free = name + " " + i;
        return free;
    }

    private static boolean taken(String name) {
        for (Saved s : settings().outfits) if (s.name.equals(name)) return true;
        return false;
    }

    /** Copies an outfit as a code for friends. Own pictures stay here. */
    static void share(Saved s) {
        JsonObject o = new JsonObject();
        o.addProperty("name", s.name);
        o.addProperty("look", s.look);
        Ui.copy(ShareCode.write("outfit", o));
    }

    /** Adds the outfit whose code is in the clipboard; null if there is none. */
    static Saved paste() {
        JsonObject o = ShareCode.read("outfit", Minecraft.getInstance().keyboardHandler.getClipboard());
        Outfit look = o == null ? null : Outfit.read(text(o.get("look")));
        if (look == null || look.isEmpty()) {
            Ui.note("There is no outfit code in the clipboard");
            return null;
        }
        if (full()) return null;
        Saved s = new Saved();
        // the name was written by somebody else
        String name = text(o.get("name")).replaceAll("[^\\p{L}\\p{N} '!?.,&+-]", "").strip();
        s.name = freeName(name.isEmpty() ? nameFor(look) : name.substring(0, Math.min(NAME, name.length())));
        s.look = look.text();
        settings().outfits.add(s);
        FroschConfig.save();
        return s;
    }

    private static String text(JsonElement e) {
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }
}
