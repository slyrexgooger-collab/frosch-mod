package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Outfits;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/** The wardrobe: the figure at the left, a bar with everything that is worn, and below it the list of one place, the outfits or the options. */
public class CosmeticsPage extends Page {
    private static final Slot[] SLOTS = Slot.values();
    /** One tab for each place, then these two. */
    private static final int OUTFITS = SLOTS.length, OPTIONS = OUTFITS + 1;
    private static final String[] TABS = {"Hats", "Faces", "Back", "Buddies", "Auras", "Trails", "Finishers", "Outfits", "Options"};
    /** These stand in the empty places of the bar. */
    private static final String[] SAMPLES = {"gold", "shades", "angel", "frog", "magic", "rainbow", "stomp"};
    private static int tab;

    private final ClosetStage stage = new ClosetStage();
    private final ClosetGrid grid = new ClosetGrid(stage);
    private final ClosetOutfits outfits = new ClosetOutfits(stage);
    private final Scroll scroll = new Scroll();
    private final Map<Thing, Model3D> small = new HashMap<>();
    private int shown = -1;

    public CosmeticsPage() {
        Closet.load();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    // ---------- for other pages ----------

    static String name(Slot slot) {
        return TABS[slot.ordinal()];
    }

    /** The next wardrobe opens with this place; the number of a slot. */
    static void open(int i) {
        tab = i;
    }

    static void random() {
        Closet.random();
    }

    /**
     * The place for collections like "Frog king 3 of 5", at the bottom of the figure. Draws nothing until there are
     * sets; whoever adds them draws up from b, the lower edge of the free room.
     */
    private void sets(float x, float b, float w) {
    }

    @Override
    public int render(int y) {
        if (shown != tab) {
            shown = tab;
            scroll.top();
            if (tab < SLOTS.length) {
                grid.open(SLOTS[tab]);
                Closet.seen(SLOTS[tab]);
            }
        }
        int left = Math.max(112, Math.min(214, w() * 36 / 100)), x = x1 + left + 10, w = x2 - x;
        stage.draw(x1, y, left, bottom, tab < SLOTS.length ? SLOTS[tab] : null);
        sets(x1 + 8, bottom - 32, left - 16);
        int top = bar(x, y, w);
        if (tab < SLOTS.length) {
            grid.draw(x, top, w, bottom);
            return bottom;
        }
        int start = scroll.begin(x - 3, top - 3, x2 + 1, bottom);
        scroll.end(start, tab == OUTFITS ? outfits.draw(x, start + 3, w - 5) : options(x, start + 3, w - 5));
        return bottom;
    }

    // ---------- the bar ----------

    /** Everything that is worn, one picture for each place; they open the lists too. The cape has its own page. */
    private int bar(int x, int y, int w) {
        int n = TABS.length + 1, gap = w < 340 ? 2 : 4;
        float cw = (w - gap * (n - 1)) / (float) n;
        // in a small window there is no room for the names
        boolean names = cw >= 31;
        int h = names ? 42 : 30;
        Outfit worn = Outfit.mine();
        cape(x, y, cw, h, names);
        for (int i = 0; i < TABS.length; i++) {
            float px = x + (i + 1) * (cw + gap), cx = px + cw / 2;
            long id = Anim.id("closetTab", i);
            float a = cell(id, px, y, cw, h, i == tab, names ? TABS[i] : null);
            Slot slot = i < SLOTS.length ? SLOTS[i] : null;
            Thing mine = slot == null ? null : worn.thing(slot);
            if (slot != null) {
                Thing show = mine != null ? mine : Wardrobe.get(slot, SAMPLES[i]);
                float old = Gfx.fade(mine != null ? 1 : 0.22f + 0.2f * a);
                Ui.clip(px + 1, y + 1, px + cw - 1, y + 30);
                small.computeIfAbsent(show, Model3D::new).style(mine != null ? worn.style(slot) : 0).draw(cx, y + 16, Math.min(28, cw - 4) * (1 + 0.1f * a), 0);
                Ui.unclip();
                Gfx.unfade(old);
            } else (i == OUTFITS ? Icon.SHIRT : Icon.SLIDERS).draw(cx, y + 16, 14 + 2 * a, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ACCENT, i == tab ? 1 : 0));
            int pick = i;
            if (mine != null) Ui.tip(px, y, px + cw, y + h, mine.title() + ", right click takes it off");
            else if (!names) Ui.tip(px, y, px + cw, y + h, TABS[i]);
            Ui.hit(px, y, px + cw, y + h, () -> open(pick));
            if (slot == null) continue;
            if (mine != null) Ui.hitRight(px, y, px + cw, y + h, () -> Closet.takeOff(slot));
            if (Closet.hasNews(slot)) Gfx.circle(px + 6, y + 6, 2, Gfx.ACCENT);
            lock(slot, id + 7, px + cw - 13, y + 1, a);
        }
        return y + h + 8;
    }

    /** One picture of the bar with its name. Returns how much the mouse is on it. */
    private static float cell(long id, float x, int y, float w, int h, boolean open, String name) {
        float a = Ui.surface(id, x, y, x + w, y + h, 8, open), on = Anim.to(id + 3, open ? 1 : 0, 14);
        if (on > 0.01f) Gfx.round(x, y, x + w, y + h, 8, Gfx.alpha(Gfx.ACCENT, 0.13f * on));
        if (name != null) Gfx.smallCentered(Gfx.clipSmall(name, w - 2), x + w / 2, y + 31, Gfx.lerpColor(Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a), Gfx.ACCENT, on));
        return a;
    }

    private void cape(int x, int y, float w, int h, boolean name) {
        FroschConfig c = FroschConfig.get();
        float a = cell(Anim.id("closetCape"), x, y, w, h, false, name ? "Cape" : null), ch = 23 * (1 + 0.08f * a), cw = ch * Cape.W / Cape.H, cx = x + w / 2;
        Identifier tex = Cape.texture(c.cape, false);
        if (tex != null) {
            float old = Gfx.fade(c.capeEnabled ? 1 : 0.22f + 0.2f * a);
            Gfx.image(tex, cx - cw / 2, y + 16 - ch / 2, cw, ch, 8, 8, Cape.W, Cape.H, 512, 256, 0xFFFFFFFF);
            Gfx.unfade(old);
        }
        Ui.tip(x, y, x + w, y + h, c.capeEnabled ? Cape.titleOf(c.cape) + ", right click takes it off" : "Choose a cape");
        Ui.hit(x, y, x + w, y + h, () -> s.open(Module.CAPE));
        Ui.hitRight(x, y, x + w, y + h, () -> Closet.cape(!c.capeEnabled));
    }

    /** The dice leave a locked place as it is. */
    private static void lock(Slot slot, long id, float x, float y, float hover) {
        boolean locked = Closet.locked(slot), hot = Ui.over(x, y, x + 12, y + 12);
        float a = Math.max(hover, locked ? 1 : 0);
        if (a < 0.02f) return;
        (locked ? Icon.LOCK : Icon.UNLOCK).draw(x + 6, y + 6, 8 + Anim.on(id, hot), Gfx.alpha(locked ? Gfx.ACCENT : hot ? Gfx.TEXT : Gfx.MUTED, a));
        if (hot) Ui.tooltip(locked ? "Random leaves this as it is" : "Keep this when you press Random");
        Ui.hit(x, y, x + 12, y + 12, () -> Closet.lock(slot));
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
