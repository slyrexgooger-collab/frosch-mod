package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.SortGrid;
import de.slyrex.frosch.ui.Tab;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.QuickSwitches.Quick;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The quick switches on the start page. While they are edited, they can be sorted, added and taken away. */
final class HomeSwitches {
    private static final int H = 28, GAP = HomeGrid.GAP, HEAD = 17;
    private final SortGrid<Quick> grid = new SortGrid<>();
    /** The switches while they are edited. */
    private List<Quick> editing;
    /** How high everything was in the last frame, and with how many columns. */
    private int drawn, drawnCols;

    int height(int cols) {
        if (cols == drawnCols) return drawn;
        return HEAD + Math.max(1, (QuickSwitches.mine().size() + cols - 1) / cols) * (H + GAP) - GAP;
    }

    /** Ends the sorting, because the whole page is edited now. */
    void stop() {
        editing = null;
    }

    void draw(FroschScreen s, int x, int y, int w, int cols) {
        boolean edit = editing != null;
        Ui.section(x, y, w, "Quick switches");
        HomeWidgets.link("switches", edit ? "Done" : "Edit", edit ? Icon.CHECK : Icon.PENCIL, x + w, y, () -> editing = edit ? null : QuickSwitches.mine());
        int end = edit ? edit(s, x, y + HEAD, w, cols) : show(s, x, y + HEAD, w, cols);
        drawn = end - y;
        drawnCols = cols;
    }

    private int show(FroschScreen s, int x, int y, int w, int cols) {
        List<Quick> list = QuickSwitches.mine();
        if (list.isEmpty()) return Ui.empty(x, y, w, Icon.PLUS, "Click on Edit and pick the switches you want here");
        int end = grid.begin(list.size(), x, y, w, cols, H, GAP);
        for (int i = 0; i < list.size(); i++) {
            float[] at = grid.at(list.get(i), i, list.get(i).id());
            if (Ui.visible(at[1], at[1] + H)) tile(s, list.get(i), at[0], at[1], grid.width(), false);
        }
        return end - GAP;
    }

    /** The tiles can be dragged and taken away; below them is everything else that can be added. */
    private int edit(FroschScreen s, int x1, int y, int w, int cols) {
        int end = grid.begin(editing.size(), x1, y, w, cols, H, GAP);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < editing.size(); i++) {
                Quick q = editing.get(i);
                if (grid.held(q) != (pass == 1)) continue;
                float[] at = grid.at(q, i, q.id());
                grid.drag(editing, q, at[0], at[1]);
                Gfx.push();
                if (pass == 1) {
                    Gfx.zoom(1.05f, at[0] + grid.width() / 2, at[1] + H / 2f);
                    grid.lift(at[0], at[1], 8);
                }
                tile(s, q, at[0], at[1], grid.width(), true);
                Gfx.pop();
                Ui.remove(at[0] + grid.width() - 11, at[1] + H / 2f, () -> {
                    editing.remove(q);
                    QuickSwitches.save(editing);
                });
            }
        }
        if (!Ui.dragging() && !QuickSwitches.mine().equals(editing)) QuickSwitches.save(editing);
        y = end;
        float x = x1;
        for (Quick q : QuickSwitches.ALL.values()) {
            if (editing.contains(q)) continue;
            float cw = chipWidth(q.title());
            if (x + cw > x1 + w && x > x1) {
                x = x1;
                y += 20;
            }
            chip(q.icon(), q.title(), q.about(), x, y, () -> {
                editing.add(q);
                QuickSwitches.save(editing);
            });
            x += cw + 4;
        }
        return y + 18;
    }

    static float chipWidth(String title) {
        return Gfx.width(title) + 31;
    }

    /** Something that can be added with a click. */
    static void chip(ItemStack icon, String title, String about, float x, int y, Runnable add) {
        float w = chipWidth(title), a = Anim.on(Anim.id("homeAdd" + title), Ui.over(x, y, x + w, y + 17));
        Gfx.pill(x, y, x + w, y + 17, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
        Gfx.item(icon, x + 6, y + 2.5f, 12);
        Gfx.text(title, x + 20, y + 4.5f, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
        Icon.PLUS.draw(x + w - 7, y + 8.5f, 6, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.tip(x, y, x + w, y + 17, about);
        Ui.hit(x, y, x + w, y + 17, add);
    }

    /** The whole tile is a switch and lights up; the arrow opens the page behind it. */
    private static void tile(FroschScreen s, Quick q, float x, float y, float w, boolean edit) {
        boolean on = q.on();
        long id = Anim.id("quick" + q.id());
        float a = Ui.surface(id, x, y, x + w, y + H, 8, on && !edit), lit = Anim.to(id + 3, on && !edit ? 1 : 0, 14), pop = Anim.spring(id + 4, on && !edit ? 1 : 0, 320, 13);
        if (lit > 0.01f) Gfx.round(x, y, x + w, y + H, 8, Gfx.alpha(Gfx.ACCENT, 0.15f * lit));
        float size = 15 + 2.5f * pop + 1.5f * a, ix = x + 16, iy = y + H / 2f;
        Gfx.push();
        // the pictures shake a little while they can be moved
        if (edit) Gfx.turn(7 * (float) Math.sin(Anim.time() * 9 + q.id().hashCode() % 6), ix, iy);
        Gfx.item(q.icon(), ix - size / 2, iy - size / 2, size);
        Gfx.pop();
        Gfx.bold(Gfx.clipBold(q.title(), w - 52), x + 30, y + 5.5f, Gfx.TEXT);
        Gfx.small(edit ? "Drag to sort" : on ? "On" : "Off", x + 30, y + 16.5f, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, lit));
        if (edit) return;
        Ui.tip(x, y, x + w - 22, y + H, q.about());
        Ui.hit(x, y, x + w, y + H, () -> q.set(!on));
        Ui.iconButton(x + w - 21, y + H / 2f - 8, 16, Icon.NEXT, "Settings", () -> {
            if (q.page() != null) s.open(q.page());
            else s.open(Tab.SETTINGS);
        });
    }
}
