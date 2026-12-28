package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;

import java.util.Objects;

/** What a player wears: the ids of the things, "" for nothing, the theme color some of them take on, and how it is all worn. */
public record Outfit(String cape, String hat, String face, String wings, String buddy, String aura, String trail, String kill, int color, Fit fit) {
    private static Outfit last = new Outfit("", "", "", "", "", "", "", "", 0, Fit.PLAIN);

    /** Your own things. */
    public static Outfit mine() {
        FroschConfig c = FroschConfig.get();
        // own pictures stay on this computer
        String cape = c.capeEnabled && !c.cape.startsWith("own:") ? c.cape : "";
        int color = c.accent & 0xFFFFFF;
        Outfit o = last;
        // this is asked for every picture, and nearly always it is the same as before
        if (o.color == color && cape.equals(o.cape) && same(o.hat, c.hat) && same(o.face, c.face) && same(o.wings, c.wings) && same(o.buddy, c.buddy)
                && same(o.aura, c.aura) && same(o.trail, c.trail) && same(o.kill, c.killEffect) && same(o.fit.code(), c.fit)) return o;
        return last = new Outfit(cape, c.hat, c.face, c.wings, c.buddy, c.aura, c.trail, c.killEffect, color, new Fit(c.fit));
    }

    private static boolean same(String a, String b) {
        return Objects.equals(a, b);
    }

    public String id(Slot slot) {
        return switch (slot) {
            case HAT -> hat;
            case FACE -> face;
            case WINGS -> wings;
            case BUDDY -> buddy;
            case AURA -> aura;
            case TRAIL -> trail;
            case KILL -> kill;
        };
    }

    public Thing thing(Slot slot) {
        return Wardrobe.get(slot, id(slot));
    }

    public int style(Slot slot) {
        return fit.style(slot);
    }

    /** The same with one thing exchanged. */
    public Outfit with(Slot slot, String id) {
        return with(slot, id, remembered(slot, id));
    }

    public Outfit with(Slot slot, String id, int style) {
        return new Outfit(cape, slot == Slot.HAT ? id : hat, slot == Slot.FACE ? id : face, slot == Slot.WINGS ? id : wings, slot == Slot.BUDDY ? id : buddy,
                slot == Slot.AURA ? id : aura, slot == Slot.TRAIL ? id : trail, slot == Slot.KILL ? id : kill, color, fit.with(slot.ordinal(), style));
    }

    public Outfit with(Fit fit) {
        return new Outfit(cape, hat, face, wings, buddy, aura, trail, kill, color, fit);
    }

    /** The same in another theme color. */
    public Outfit withColor(int rgb) {
        return new Outfit(cape, hat, face, wings, buddy, aura, trail, kill, rgb, fit);
    }

    /** Puts on everything of this outfit except the cape, and nothing that belongs to a secret the player has not found. The styles the player picked by hand stay remembered. */
    public void putOn() {
        FroschConfig c = FroschConfig.get();
        Outfit o = known();
        c.hat = o.hat;
        c.face = o.face;
        c.wings = o.wings;
        c.buddy = o.buddy;
        c.aura = o.aura;
        c.trail = o.trail;
        c.killEffect = o.kill;
        c.fit = o.fit.code();
        FroschConfig.save();
    }

    /** The same without things nobody knows, or that only a code unlocks. */
    private Outfit known() {
        Outfit o = this;
        for (Slot s : Slot.values()) {
            Thing t = o.thing(s);
            if (t == null || !t.open()) o = o.with(s, "", 0);
        }
        return o;
    }

    /** As a short text for saved outfits and for friends, "" when nothing is worn. */
    public String text() {
        return Outfits.write(this);
    }

    /** What such a text says, or null if it is none. Anybody can have written it, so things and styles nobody knows are left out. */
    public static Outfit read(String text) {
        Outfit o = Outfits.read(text);
        if (o == null) return null;
        o = o.known();
        for (Slot s : Slot.values()) {
            Thing t = o.thing(s);
            if (t != null && o.style(s) >= Math.max(1, t.styles().size())) o = o.with(s, t.id(), 0);
        }
        return o;
    }

    private static final Slot[] ON_THE_DOLL = {Slot.WINGS, Slot.FACE, Slot.HAT, Slot.BUDDY};

    /** Paints everything that is worn on the body, and the buddy, around a doll for a small picture. The neck of the doll is at 0, 0, 0. */
    public void paint(Brush b, float t, Motion m) {
        Thing own = thing(Slot.HAT);
        m.hat = fit.buddyHat(own);
        m.hatStyle = m.hat != null && m.hat == own ? style(Slot.HAT) : 0;
        float hatSize = fit.size(Fit.HAT_SIZE), wingsSize = fit.size(Fit.WINGS_SIZE), buddySize = fit.size(Fit.BUDDY_SIZE);
        for (Slot s : ON_THE_DOLL) {
            Thing thing = thing(s);
            if (thing == null) continue;
            b.push();
            // the same places as in CosmeticLayer
            if (s == Slot.HAT) b.move(0, 7 * (1 - hatSize), 0).size(hatSize);
            else if (s == Slot.WINGS) b.move(0, -3 * (1 - wingsSize), 0).size(wingsSize);
            else if (s == Slot.BUDDY && fit.buddyPlace() == Rig.HEAD) b.move(0, own == null ? 8 : 8 + own.size() * hatSize, 0).size(0.8f * buddySize);
            else if (s == Slot.BUDDY) {
                Rig rig = new Rig();
                rig.place = fit.buddyPlace();
                rig.rest();
                b.move(rig.buddyX, rig.buddyY, rig.buddyZ).size(buddySize);
            }
            m.style = style(s);
            // the painters are used to a clean brush
            float old = b.skin(Brush.GRAIN).bright(false).light(false).curl(0).fade(1);
            Rig.paint(thing, b, t, m);
            b.unfade(old);
            b.pop();
        }
    }

    /** Puts something on, "" takes it off. It comes in the style the player picked for it the last time. */
    public static void wear(Slot slot, String id) {
        wear(slot, id, remembered(slot, id));
    }

    public static void wear(Slot slot, String id, int style) {
        FroschConfig c = FroschConfig.get();
        switch (slot) {
            case HAT -> c.hat = id;
            case FACE -> c.face = id;
            case WINGS -> c.wings = id;
            case BUDDY -> c.buddy = id;
            case AURA -> c.aura = id;
            case TRAIL -> c.trail = id;
            case KILL -> c.killEffect = id;
        }
        c.fit = new Fit(c.fit).with(slot.ordinal(), id.isEmpty() ? 0 : style).code();
        if (!id.isEmpty()) {
            if (style == 0) c.thingStyles.remove(slot + " " + id);
            else c.thingStyles.put(slot + " " + id, style);
        }
        FroschConfig.save();
    }

    /** Changes how something is worn: what is one of the numbers in {@link Fit}. */
    public static void fit(int what, int value) {
        FroschConfig c = FroschConfig.get();
        c.fit = new Fit(c.fit).with(what, value).code();
        FroschConfig.save();
    }

    /** The style the player picked for a thing the last time. */
    public static int remembered(Slot slot, String id) {
        return FroschConfig.get().thingStyles.getOrDefault(slot + " " + id, 0);
    }

    public boolean isEmpty() {
        return cape.isEmpty() && kill.isEmpty() && trail.isEmpty() && isPlain();
    }

    /** Nothing that has to be painted on the player: at most a cape, a trail or a finisher. */
    boolean isPlain() {
        return hat.isEmpty() && face.isEmpty() && wings.isEmpty() && buddy.isEmpty() && aura.isEmpty();
    }
}
