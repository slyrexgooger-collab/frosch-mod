package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.KillShow;
import de.slyrex.frosch.cosmetic.KillSounds;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Outfits;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Everything there is to wear. The figure tries on whatever is under the mouse. */
public class CosmeticsPage extends Page {
    private static final Slot[] SLOTS = Slot.values();
    private static final String[] TABS = {"Hats", "Faces", "Back", "Buddies", "Auras", "Trails", "Finishers", "Options"};
    /** These stand in the empty places of the bar. */
    private static final String[] SAMPLES = {"gold", "shades", "angel", "frog", "magic", "rainbow", "stomp"};
    private static int tab;

    private final Scroll scroll = new Scroll();
    private final Map<Thing, Model3D> models = new HashMap<>(), small = new HashMap<>();
    /** The thing under the mouse, and the one the figure tries on: it keeps it on for a moment while the mouse moves to the next one. */
    private Thing hovered, tried;
    private long leftAt;
    /** The finisher that plays on the stage. */
    private Thing playing;
    private long started;
    private float heard;
    private boolean loud;

    public CosmeticsPage() {
        turn();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    private static Slot slot() {
        return tab < SLOTS.length ? SLOTS[tab] : null;
    }

    static String name(Slot slot) {
        return TABS[slot.ordinal()];
    }

    /** Shows the side of the figure where the things are. */
    private static void turn() {
        Portrait.face(slot() == Slot.WINGS ? 22 : slot() == Slot.TRAIL ? 236 : 202);
    }

    static void open(int i) {
        tab = i;
        turn();
    }

    @Override
    public int render(int y) {
        int left = Math.max(112, Math.min(214, w() * 36 / 100)), x = x1 + left + 10, w = x2 - x;
        stage(y, left);
        int top = places(x, y, w);
        hovered = null;
        int start = scroll.begin(x - 3, top - 3, x2 + 1, bottom);
        int end = slot() == null ? options(x, start + 3, w - 5) : tiles(slot(), x, start + 3, w - 5);
        scroll.end(start, end);
        long now = Anim.now();
        if (hovered != null) {
            tried = hovered;
            leftAt = now;
        } else if (now - leftAt > 250_000_000) tried = null;
        return bottom;
    }

    // ---------- the figure ----------

    private void stage(int y, int w) {
        Slot slot = slot();
        boolean kill = slot == Slot.KILL;
        int b = bottom - 26;
        Portrait.run(slot == Slot.TRAIL);
        // the camera comes closer for the head and goes back for finishers
        float zoom = Anim.to("cosmeticZoom", slot == Slot.HAT ? 1.75f : slot == Slot.FACE ? 2.2f : kill ? 0.5f : slot == Slot.TRAIL ? 0.68f : 1, 8), close = Anim.clamp((zoom - 1) / 0.75f);
        float cx = x1 + w / 2f, h = Math.min((b - y) * 0.56f, w * 0.66f) * zoom, floor = Anim.lerp(b - 30, (y + b) / 2f + h * 0.84f, close);
        Portrait.Box box = new Portrait.Box(x1, y, x1 + w, b);
        Scene.draw(x1, y, x1 + w, b, 10, 1 + 0.35f * close, false);
        Portrait.turnable(box);
        Ui.clip(x1 + 1, y + 1, x1 + w - 1, b - 1);
        Scene.pad(cx, floor, w * (kill ? 0.44f : 0.33f) * Math.max(1, zoom));
        Outfit worn = Outfit.mine();
        Thing mine = slot == null ? null : worn.thing(slot), show = tried != null ? tried : mine;
        float tilt = Anim.to("cosmeticTilt", kill || slot == Slot.AURA ? 0.3f : slot == Slot.TRAIL ? 0.42f : 0.12f, 8);
        if (kill) effect(show, cx, floor, h, tilt, box);
        else if (!Portrait.draw(cx, floor + 1, h, tilt, tried == null ? worn : worn.with(tried.slot(), tried.id()), box)) {
            // no world, no player
            if (show == null) Frog.draw(cx - 24, b - 69 + (float) Math.sin(Anim.time() * 1.6f), 4);
            else model(show).big(cx, (y + b) / 2f, w * 0.8f, 0);
        }
        Ui.unclip();
        Gfx.round(x1 + 1, y + 1, x1 + w - 1, y + 40, 9, 0, 0xB0061210, 0x00061210);
        Gfx.boldCentered(slot == null ? "Your look" : show != null ? show.title() : kill ? "No finisher yet" : "Try something on", cx, y + 10, 0xFFFFFFFF);
        String hint = slot == null ? "In the game: press F5" : show == null ? "Move the mouse over the pictures" : show == mine ? kill ? "You use this one" : "You wear this" : kill ? "Click to use it" : "Click to wear it";
        Gfx.smallCentered(Gfx.clipSmall(hint, w - 12), cx, y + 23, show != null && show == mine ? Gfx.ACCENT : 0xB0FFFFFF);
        Gfx.smallCentered("Drag to turn", cx, b - 10, 0x90FFFFFF);
        Gfx.outline(x1, y, x1 + w, b, 10, Gfx.STROKE);

        if (kill && show != null && mc().player != null) {
            Ui.primary(x1, bottom - 20, w - 26, 20, Icon.PLAY, "Play it in the world", () -> {
                KillShow.preview(show);
                mc().gui.setScreen(null);
            });
            Ui.button(x1 + w - 20, bottom - 20, 20, 20, Icon.REFRESH, "Random", CosmeticsPage::random);
            return;
        }
        int half = (w - 6) / 2;
        Ui.button(x1, bottom - 20, half, 20, Icon.REFRESH, "Random", CosmeticsPage::random);
        Ui.button(x1 + w - half, bottom - 20, half, 20, "Take all off", () -> {
            for (Slot s : SLOTS) Outfit.wear(s, "");
        });
    }

    /** Plays the effect again and again; the sounds only once after a click. */
    private void effect(Thing show, float cx, float floor, float h, float tilt, Portrait.Box box) {
        if (show != playing) play(show, false);
        if (show == null) return;
        float t = (Anim.now() - started) / 1e9f;
        if (loud && FroschConfig.get().killSound) KillSounds.between(show.id(), heard, t, c -> Ui.sound(c.sound(), c.pitch(), c.volume() * 0.6f));
        heard = t;
        if (t > show.size() + 0.6f) play(show, false);
        if (t < show.size() && !Portrait.act(show, t, cx, floor, h, tilt, box)) model(show).big(cx, (box.y1() + box.y2()) / 2, h * 2.6f, t);
    }

    private void play(Thing effect, boolean sound) {
        playing = effect;
        started = Anim.now();
        heard = -1;
        loud = sound;
    }

    static void random() {
        ThreadLocalRandom dice = ThreadLocalRandom.current();
        for (Slot s : SLOTS) {
            List<Thing> all = Wardrobe.all(s);
            Outfit.wear(s, dice.nextInt(5) == 0 ? "" : all.get(dice.nextInt(all.size())).id());
        }
    }

    // ---------- the bar ----------

    /** Everything you wear, one picture for each place; they open the lists too. */
    private int places(int x, int y, int w) {
        int n = TABS.length, gap = 4, h = 42;
        float cw = (w - gap * (n - 1)) / (float) n;
        Outfit worn = Outfit.mine();
        for (int i = 0; i < n; i++) {
            float px = x + i * (cw + gap), cx = px + cw / 2;
            long id = Anim.id("cosmeticPlace", i);
            float a = Ui.surface(id, px, y, px + cw, y + h, 8, i == tab), on = Anim.to(id + 3, i == tab ? 1 : 0, 14);
            if (on > 0.01f) Gfx.round(px, y, px + cw, y + h, 8, Gfx.alpha(Gfx.ACCENT, 0.13f * on));
            if (i < SLOTS.length) {
                Thing mine = worn.thing(SLOTS[i]), show = mine != null ? mine : Wardrobe.get(SLOTS[i], SAMPLES[i]);
                float old = Gfx.fade(mine != null ? 1 : 0.22f + 0.2f * a);
                Ui.clip(px + 1, y + 1, px + cw - 1, y + 30);
                small.computeIfAbsent(show, Model3D::new).draw(cx, y + 16, Math.min(28, cw - 6) * (1 + 0.1f * a), 0);
                Ui.unclip();
                Gfx.unfade(old);
            } else Icon.SLIDERS.draw(cx, y + 16, 14 + 2 * a, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ACCENT, on));
            Gfx.smallCentered(Gfx.clipSmall(TABS[i], cw - 2), cx, y + 31, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ACCENT, on));
            int pick = i;
            Ui.hit(px, y, px + cw, y + h, () -> {
                tried = null;
                scroll.top();
                open(pick);
            });
            if (i < SLOTS.length && worn.thing(SLOTS[i]) != null) {
                if (i != tab) Ui.tip(px, y, px + cw, y + h, worn.thing(SLOTS[i]).title() + ", right click takes it off");
                Ui.hitRight(px, y, px + cw, y + h, () -> Outfit.wear(SLOTS[pick], ""));
            }
        }
        return y + h + 8;
    }

    // ---------- all things ----------

    private Model3D model(Thing thing) {
        return models.computeIfAbsent(thing, Model3D::new);
    }

    private int tiles(Slot slot, int x, int y, int w) {
        List<Thing> list = Wardrobe.all(slot);
        Thing mine = Outfit.mine().thing(slot);
        int cols = Math.max(2, (w + 6) / 84), gap = 6, h = 94;
        float tw = (w - gap * (cols - 1)) / (float) cols, t = Anim.fresh("cosmeticList", tab, 0.4f);
        for (int i = 0; i < list.size(); i++) {
            float tx = x + i % cols * (tw + gap);
            int ty = y + i / cols * (h + gap);
            if (Ui.visible(ty, ty + h)) tile(list.get(i), tx, ty, tw, h, list.get(i) == mine, Anim.wave(t, i % cols + i / cols));
        }
        return y + (list.size() + cols - 1) / cols * (h + gap);
    }

    private void tile(Thing thing, float x, int y, float w, int h, boolean worn, float in) {
        long id = Anim.id("cosmetic" + thing.slot() + thing.id());
        float a = Ui.surface(id, x, y, x + w, y + h, 8, worn), lift = Anim.spring(id + 5, a > 0.5f ? 1 : 0, 300, 14), cx = x + w / 2;
        if (Ui.over(x, y, x + w, y + h)) hovered = thing;
        float old = Gfx.fade(in);
        Ui.clip(x + 1, y + 1, x + w - 1, y + h - 1);
        model(thing).draw(cx, y + (h - 14) / 2f + 1, Math.min(h - 16, w) * (0.7f + 0.3f * in) * (1 + 0.07f * lift), a);
        Ui.unclip();
        if (thing.isNew()) badge(x + w - 4, y + 4);
        // finishers and trails reach down to the name
        if (thing.slot() == Slot.KILL || thing.slot() == Slot.TRAIL) Gfx.round(x + 1, y + h - 26, x + w - 1, y + h - 1, 0, 7, 0x000A1410, 0xD00A1410);
        float room = w - (worn ? 18 : 8);
        Gfx.smallCentered(Gfx.clipSmall(thing.title(), room), cx + (worn ? 5 : 0), y + h - 13, worn ? Gfx.ACCENT : Gfx.TEXT);
        if (worn) Icon.CHECK.draw(cx - Math.min(room, Gfx.smallWidth(thing.title())) / 2 - 2, y + h - 10, 7, Gfx.ACCENT);
        Gfx.unfade(old);
        Ui.hit(x, y, x + w, y + h, () -> {
            Outfit.wear(thing.slot(), worn ? "" : thing.id());
            if (thing.slot() == Slot.KILL && !worn) play(thing, true);
        });
    }

    private static void badge(float right, float y) {
        float w = Gfx.smallWidth("New") + 8;
        Gfx.pill(right - w, y, right, y + 10, Gfx.ACCENT);
        Gfx.small("New", right - w + 4, y + 1.5f, Gfx.ON_ACCENT);
    }

    // ---------- options ----------

    private int options(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x, y, w, "With others");
        y = Ui.toggle(x, y, w, "Others see my cosmetics", "Everybody with the mod sees your cape and everything you wear here", c.shareLook, on -> c.shareLook = on);
        y = Ui.toggle(x, y, w, "I see the cosmetics of others", "Their capes too", c.seeLooks, on -> c.seeLooks = on);
        y = Ui.toggle(x, y, w, "Auras, trails and finishers of others", "Turn this off if fights get too colorful", c.seeEffects, on -> c.seeEffects = on);
        y = Gfx.wrapSmall(Outfits.status() + " For that the mod sends your account id, the names of the things you wear and your menu color to the Frosch server. Your own cape pictures are never sent.", x + 2, y + 3, w - 4, Gfx.MUTED) + 12;
        y = Ui.section(x, y, w, "Finishers");
        return Ui.toggle(x, y, w, "With sound", null, c.killSound, on -> c.killSound = on);
    }
}
