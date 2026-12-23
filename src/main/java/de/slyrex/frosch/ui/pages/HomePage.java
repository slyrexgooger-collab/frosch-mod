package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe.Slot;
import de.slyrex.frosch.cosmetic.Wardrobe.Thing;
import de.slyrex.frosch.feature.Cape;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Model3D;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Portrait;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.SortGrid;
import de.slyrex.frosch.ui.Tab;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.QuickSwitches.Quick;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Start page: the pond with the player, quick switches and looks. The player picks what is on it. */
public class HomePage extends Page {
    private static final int SWITCH = 32, GAP = 6;
    private final SortGrid<Quick> grid = new SortGrid<>();
    private final LookCards cards = new LookCards();
    private final Map<Thing, Model3D> models = new HashMap<>();
    /** The switches while they are edited. */
    private List<Quick> editing;
    private boolean editLooks;
    /** The look that is being changed; it fills the page. */
    private LookEditor editor;

    @Override
    public boolean fixedLayout() {
        return editor != null;
    }

    @Override
    public int render(int y) {
        if (editor != null) {
            editor.render(x1, y, x2, bottom);
            return bottom;
        }
        y = pond(y) + 10;
        if (StarterPacks.busy()) y = packs(y);
        float right = header("Quick switches", y);
        link(editing != null ? "Done" : "Edit", editing != null ? Icon.CHECK : Icon.PENCIL, right, y, () -> editing = editing != null ? null : QuickSwitches.mine());
        y = editing != null ? editSwitches(y + 17) : switches(y + 17);
        y += 6;
        right = header("Looks", y);
        right = link("All packs", Icon.NEXT, right, y, () -> s.open(Module.PACKS));
        right = link(editLooks ? "Done" : "Edit", editLooks ? Icon.CHECK : Icon.PENCIL, right, y, () -> editLooks = !editLooks);
        if (MyLooks.canUndo()) right = link("Undo", Icon.UNDO, right, y, MyLooks::undo);
        if (editLooks) link("Bring back the ready-made ones", Icon.REFRESH, right, y, MyLooks::restoreReady);
        return cards.draw(x1, y + 17, w(), editLooks, this::edit);
    }

    private void edit(Look look) {
        editor = new LookEditor(look, () -> {
            editor = null;
            FroschConfig.save();
        });
    }

    private float header(String title, int y) {
        Ui.section(x1, y, w(), title);
        return x2;
    }

    /** A small text button that ends at right. Returns the x for the next one. */
    private float link(String text, Icon icon, float right, int y, Runnable action) {
        float lw = Gfx.width(text) + 15, x = right - lw;
        float a = Anim.on(Anim.id("homeLink" + text, y - top), Ui.over(x, y, right, y + 14));
        int c = Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a);
        icon.draw(x + 5, y + 7, 8, c);
        Gfx.text(text, x + 12, y + 3, c);
        Ui.hit(x, y, right, y + 14, action);
        return x - 9;
    }

    // ---------- the pond ----------

    private int pond(int y) {
        int h = Math.max(92, Math.min(126, (bottom - top) / 2)), b = y + h;
        Scene.draw(x1, y, x2, b, 12, 1, false);
        float px = x2 - Math.min(80, w() * 0.14f), py = b - h * 0.13f;
        Scene.pad(px, py, h * 0.30f);
        Portrait.turnable(new Portrait.Box(px - h * 0.3f, y, px + h * 0.3f, b));
        Outfit worn = Outfit.mine();
        if (!Portrait.draw(px, py + 1, Portrait.under(h * 0.84f, h * 0.76f, worn), 0.12f, worn, new Portrait.Box(px - h * 0.75f, y + 1, x2 - 1, b - 1))) Frog.draw(px - 24, py - 39 + (float) Math.sin(Anim.time() * 1.6f), 4);

        FroschConfig c = FroschConfig.get();
        int x = x1 + 16, room = (int) (w() * 0.5f), ty = y + (h - 92) / 2;
        String cape = c.capeEnabled ? Cape.titleOf(c.cape) + " cape" : "No cape yet";
        Gfx.text(true, 18, Gfx.clip(cape, room, true, 18), x, ty + 9, 0xFFFFFFFF);
        worn(worn, x, ty + 33);
        Ui.primary(x, ty + 63, 70, 18, "Dress up", () -> s.open(Module.COSMETICS));
        Ui.button(x + 75, ty + 63, 56, 18, "Capes", () -> s.open(Module.CAPE));
        Ui.button(x + 136, ty + 63, 72, 18, Icon.REFRESH, "Random", CosmeticsPage::random);
        Gfx.outline(x1, y, x2, b, 12, Gfx.STROKE);
        return b;
    }

    /** Everything the player wears as small pictures; a click opens its list. */
    private void worn(Outfit worn, int x, int y) {
        int size = 24;
        for (Slot slot : Slot.values()) {
            Thing t = worn.thing(slot);
            long id = Anim.id("homeSlot" + slot);
            float a = Anim.on(id, Ui.over(x, y, x + size, y + size)), grow = Anim.spring(id + 1, a > 0.5f ? 1.15f : 1, 420, 15), cx = x + size / 2f, cy = y + size / 2f;
            Gfx.round(x, y, x + size, y + size, 6, Gfx.lerpColor(0x50081412, 0x90204038, a));
            Gfx.outline(x, y, x + size, y + size, 6, Gfx.lerpColor(0x20FFFFFF, Gfx.ACCENT, a));
            if (t != null) {
                Ui.clip(x + 1, y + 1, x + size - 1, y + size - 1);
                models.computeIfAbsent(t, Model3D::new).draw(cx, cy, (size - 2) * grow, a);
                Ui.unclip();
            } else Icon.PLUS.draw(cx, cy, 8 * grow, Gfx.lerpColor(0x60FFFFFF, Gfx.ACCENT, a));
            Ui.tip(x, y, x + size, y + size, t != null ? t.title() : CosmeticsPage.name(slot));
            Ui.hit(x, y, x + size, y + size, () -> {
                CosmeticsPage.open(slot.ordinal());
                s.open(Module.COSMETICS);
            });
            x += size + 4;
        }
    }

    private int packs(int y) {
        Ui.card(x1, y, x2, y + 24);
        Ui.spinner(x1 + 13, y + 12, 4);
        Gfx.small(Gfx.clipSmall(StarterPacks.activity(), w() / 2f), x1 + 24, y + 9, Gfx.MUTED);
        Ui.progress(x1 + w() * 0.6f, y + 11, w() * 0.4f - 12, StarterPacks.activityProgress());
        return y + 32;
    }

    // ---------- quick switches ----------

    private int switches(int y) {
        List<Quick> list = QuickSwitches.mine();
        if (list.isEmpty()) return Ui.empty(x1, y, w(), Icon.PLUS, "Click on Edit and pick the switches you want here");
        int end = grid.begin(list.size(), x1, y, w(), w() >= 440 ? 4 : 2, SWITCH, GAP);
        for (int i = 0; i < list.size(); i++) {
            float[] at = grid.at(list.get(i), i, list.get(i).id());
            if (Ui.visible((int) at[1], (int) at[1] + SWITCH)) quick(list.get(i), at[0], at[1], grid.width(), false);
        }
        return end;
    }

    /** The tiles can be dragged and taken away; below them is everything else that can be added. */
    private int editSwitches(int y) {
        int end = grid.begin(editing.size(), x1, y, w(), w() >= 440 ? 4 : 2, SWITCH, GAP);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < editing.size(); i++) {
                Quick q = editing.get(i);
                if (grid.held(q) != (pass == 1)) continue;
                float[] at = grid.at(q, i, q.id());
                grid.drag(editing, q, at[0], at[1]);
                Gfx.push();
                if (pass == 1) {
                    Gfx.zoom(1.05f, at[0] + grid.width() / 2, at[1] + SWITCH / 2f);
                    grid.lift(at[0], at[1], 8);
                }
                quick(q, at[0], at[1], grid.width(), true);
                Gfx.pop();
                Ui.remove(at[0] + grid.width() - 11, at[1] + SWITCH / 2f, () -> {
                    editing.remove(q);
                    QuickSwitches.save(editing);
                });
            }
        }
        if (!Ui.dragging() && !QuickSwitches.mine().equals(editing)) QuickSwitches.save(editing);
        y = end + 1;
        float x = x1;
        Gfx.small("Add more", x + 1, y + 5, Gfx.MUTED);
        x += 46;
        for (Quick q : QuickSwitches.ALL.values()) {
            if (editing.contains(q)) continue;
            float cw = Gfx.width(q.title()) + 31;
            if (x + cw > x2) {
                x = x1;
                y += 20;
            }
            add(q, x, y, cw);
            x += cw + 4;
        }
        return y + 22;
    }

    private void add(Quick q, float x, int y, float w) {
        float a = Anim.on(Anim.id("addQuick" + q.id()), Ui.over(x, y, x + w, y + 17));
        Gfx.pill(x, y, x + w, y + 17, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
        Gfx.item(q.icon(), x + 6, y + 2.5f, 12);
        Gfx.text(q.title(), x + 20, y + 4.5f, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Icon.PLUS.draw(x + w - 7, y + 8.5f, 6, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.tip(x, y, x + w, y + 17, q.about());
        Ui.hit(x, y, x + w, y + 17, () -> {
            editing.add(q);
            QuickSwitches.save(editing);
        });
    }

    /** The whole tile is a switch and lights up; the arrow opens the page behind it. */
    private void quick(Quick q, float x, float y, float w, boolean edit) {
        boolean on = q.on();
        int h = SWITCH;
        long id = Anim.id("quick" + q.id());
        float a = Ui.surface(id, x, y, x + w, y + h, 8, on && !edit), lit = Anim.to(id + 3, on && !edit ? 1 : 0, 14), pop = Anim.spring(id + 4, on && !edit ? 1 : 0, 320, 13);
        if (lit > 0.01f) Gfx.round(x, y, x + w, y + h, 8, Gfx.alpha(Gfx.ACCENT, 0.15f * lit));
        float size = 16 + 3 * pop + 1.5f * a, ix = x + 17, iy = y + h / 2f;
        Gfx.push();
        // the pictures shake a little while they can be moved
        if (edit) Gfx.turn(7 * (float) Math.sin(Anim.time() * 9 + q.id().hashCode() % 6), ix, iy);
        Gfx.item(q.icon(), ix - size / 2, iy - size / 2, size);
        Gfx.pop();
        Gfx.bold(Gfx.clipBold(q.title(), w - 54), x + 32, y + 7, Gfx.TEXT);
        Gfx.small(edit ? "Drag to sort" : on ? "On" : "Off", x + 32, y + 18.5f, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, lit));
        if (edit) return;
        Ui.tip(x, y, x + w - 22, y + h, q.about());
        Ui.hit(x, y, x + w, y + h, () -> q.set(!on));
        Ui.iconButton(x + w - 21, y + h / 2f - 8, 16, Icon.NEXT, "Settings", () -> {
            if (q.page() != null) s.open(q.page());
            else s.open(Tab.SETTINGS);
        });
    }
}
