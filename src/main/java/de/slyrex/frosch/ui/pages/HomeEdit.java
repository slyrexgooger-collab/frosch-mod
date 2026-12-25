package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.HomeSettings;
import de.slyrex.frosch.config.HomeSettings.Tile;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Changes the start page: its parts are moved, resized, added and taken away. Every step can be undone. */
final class HomeEdit {
    /** Draws the content of a part. */
    interface Parts {
        void draw(HomeWidget part, int cols, int x, int y, int w, int h);
    }

    private static final int STEPS = 40, CARD = 44;
    private final Parts parts;
    private final HomeGrid.Heights heights;
    private final Runnable done;
    private final Deque<List<Tile>> undo = new ArrayDeque<>();
    /** Used to try out places while a part is dragged, and the small pictures of the ready-made pages. */
    private final HomeGrid trial = new HomeGrid();
    private final HomeGrid[] small = new HomeGrid[HomeLayout.values().length];
    /** How the page was when the mouse button went down; the part that hangs on the mouse, and the one that is resized. */
    private List<Tile> before;
    private Tile held, sizing;
    /** Where the mouse holds the part, or the corner of the part that is resized, seen from the top left of the page. */
    private float dx, dy;
    /** The area of this frame. */
    private int x1, y1, w;

    HomeEdit(Parts parts, HomeGrid.Heights heights, Runnable done) {
        this.parts = parts;
        this.heights = heights;
        this.done = done;
        HomeSettings home = FroschConfig.get().home;
        if (home.tiles == null) home.tiles = HomeLayout.DASHBOARD.tiles();
        for (HomeLayout l : HomeLayout.values()) small[l.ordinal()] = new HomeGrid().lay(l.tiles(), 660, heights);
    }

    private static List<Tile> tiles() {
        return FroschConfig.get().home.tiles;
    }

    // ---------- undo ----------

    private static List<Tile> copy(List<Tile> tiles) {
        List<Tile> out = new ArrayList<>();
        for (Tile t : tiles) out.add(t.copy());
        return out;
    }

    private static boolean same(List<Tile> a, List<Tile> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Tile t = a.get(i), o = b.get(i);
            if (!t.id.equals(o.id) || t.cols != o.cols || t.rows != o.rows && !HomeWidget.of(t.id).grows()) return false;
        }
        return true;
    }

    /** Remembers how the page was, if it is different now. */
    private void remember(List<Tile> old) {
        if (same(old, tiles())) return;
        undo.push(old);
        if (undo.size() > STEPS) undo.removeLast();
        FroschConfig.save();
    }

    private void use(HomeLayout l) {
        List<Tile> old = tiles();
        FroschConfig.get().home.tiles = l.tiles();
        remember(old);
    }

    private void back() {
        FroschConfig.get().home.tiles = undo.pop();
        FroschConfig.save();
    }

    // ---------- the bar at the top ----------

    /** Ready-made pages and everything that can be added. Returns the y below it. */
    int bar(int x, int y, int w) {
        int right = x + w - 54;
        Gfx.bold("Edit page", x + 1, y + 5, Gfx.TEXT);
        Ui.primary(right, y, 54, 18, "Done", done);
        Ui.button(right - 66, y, 62, 18, Icon.REFRESH, "Reset", () -> use(HomeLayout.DASHBOARD));
        if (!undo.isEmpty()) Ui.button(right - 132, y, 62, 18, Icon.UNDO, "Undo", this::back);
        float hint = x + 10 + Gfx.widthBold("Edit page");
        Gfx.small(Gfx.clipSmall("Drag a part to move it, pull its corner to resize it", right - 140 - hint), hint, y + 6.5f, Gfx.MUTED);
        y += 24;
        HomeLayout[] all = HomeLayout.values();
        int cols = HomeGrid.columns(w), cw = (w - (cols - 1) * HomeGrid.GAP) / cols;
        for (int i = 0; i < all.length; i++) layout(all[i], x + i % cols * (cw + HomeGrid.GAP), y + i / cols * (CARD + HomeGrid.GAP), cw);
        y += (all.length + cols - 1) / cols * (CARD + HomeGrid.GAP);
        float cx = x;
        int first = y;
        for (HomeWidget part : HomeWidget.values()) {
            if (has(part)) continue;
            float width = HomeSwitches.chipWidth(part.title);
            if (cx + width > x + w && cx > x) {
                cx = x;
                y += 20;
            }
            HomeSwitches.chip(part.stack(), part.title, part.about, cx, y, () -> {
                List<Tile> old = copy(tiles());
                tiles().add(new Tile(part.id, part.cols, part.rows));
                remember(old);
                Ui.note("Added at the end");
            });
            cx += width + 4;
        }
        return cx == x && y == first ? y : y + 25;
    }

    private static boolean has(HomeWidget part) {
        for (Tile t : tiles()) if (t.id.equals(part.id)) return true;
        return false;
    }

    /** A ready-made page as a small picture. */
    private void layout(HomeLayout l, int x, int y, int w) {
        HomeGrid g = small[l.ordinal()];
        boolean on = same(tiles(), l.tiles());
        float a = Ui.surface(Anim.id("homeLayout", l.ordinal() * 8), x, y, x + w, y + CARD, 8, on), k = Math.min(50f / 660, 34f / g.height);
        float px = x + 32 - 330 * k, py = y + (CARD - g.height * k) / 2;
        for (int i = 0; i < g.boxes.size(); i++) {
            int[] b = g.boxes.get(i);
            // the figure is the bright one
            int c = i == 0 ? Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, on ? 1 : 0.35f + 0.65f * a) : Gfx.alpha(Gfx.MUTED, 0.5f);
            Gfx.fill(px + b[0] * k, py + b[1] * k, px + (b[0] + b[2]) * k, py + (b[1] + b[3]) * k, c);
        }
        Gfx.bold(Gfx.clipBold(l.title, w - 74), x + 66, y + 12, Gfx.TEXT);
        Gfx.small(on ? "In use" : g.boxes.size() + " parts", x + 66, y + 24.5f, on ? Gfx.ACCENT : Gfx.MUTED);
        Ui.hit(x, y, x + w, y + CARD, () -> use(l));
    }

    // ---------- the parts ----------

    void draw(List<Tile> tiles, HomeGrid grid, int x, int y, int w) {
        x1 = x;
        y1 = y;
        this.w = w;
        if (before != null && !Ui.dragging()) {
            remember(before);
            before = null;
            held = sizing = null;
        }
        // the one that hangs on the mouse lies on top of the others
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < tiles.size(); i++) {
            if ((tiles.get(i) == held) == (pass == 1)) tile(tiles.get(i), grid.boxes.get(i));
        }
    }

    private void tile(Tile t, int[] b) {
        HomeWidget part = HomeWidget.of(t.id);
        long id = Anim.id("homeTile", part.ordinal() * 8);
        int tx = x1 + b[0], ty = y1 + b[1], tw = b[2], th = b[3];
        float px, py;
        if (t == held) {
            // its new place
            Gfx.round(tx, ty, tx + tw, ty + th, 8, Gfx.WELL);
            Gfx.outline(tx, ty, tx + tw, ty + th, 8, Gfx.alpha(Gfx.ACCENT, 0.6f));
            px = Ui.mouseX - dx;
            py = Ui.mouseY - dy;
            Anim.set(id, px - x1);
            Anim.set(id + 1, py - y1);
            Gfx.shadow(px, py + 4, px + tw, py + th + 4, 8, 12, 0x90000000);
            Gfx.round(px, py, px + tw, py + th, 8, Gfx.PANEL);
        } else {
            px = x1 + Anim.to(id, b[0], 15);
            py = y1 + Anim.to(id + 1, b[1], 15);
        }
        if (!Ui.visible(py, py + th)) return;
        boolean active = t == held || t == sizing || held == null && sizing == null && Ui.over(px, py, px + tw, py + th);
        float a = Anim.on(id + 2, active);
        Gfx.push();
        Gfx.move(px - tx, py - ty);
        boolean only = Ui.onlyPicture(true);
        parts.draw(part, Math.min(HomeGrid.columns(w), t.cols), tx, ty, tw, th);
        Ui.onlyPicture(only);
        Gfx.pop();
        Gfx.round(px, py, px + tw, py + th, 8, Gfx.alpha(0xFF000000, 0.42f - 0.17f * a));
        Gfx.outline(px, py, px + tw, py + th, 8, t == held || t == sizing ? 1.4f : 1, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        name(t == sizing ? size(t, part) : part.title, part, px + tw / 2f, py + th / 2f);

        Ui.hitDrag(px, py, px + tw, py + th, (mx, my) -> {
            if (Ui.dragged()) move(t, mx - dx - x1, my - dy - y1);
            else {
                before = copy(tiles());
                held = t;
                dx = mx - px;
                dy = my - py;
            }
        });
        Gfx.circle(px + tw - 10, py + 10, 7.5f, Gfx.PANEL);
        Ui.remove(px + tw - 10, py + 10, () -> {
            List<Tile> old = copy(tiles());
            tiles().remove(t);
            remember(old);
        });
        corner(t, part, px + tw, py + th, tx - x1, ty - y1);
    }

    private static String size(Tile t, HomeWidget part) {
        return t.cols + (t.cols == 1 ? " column" : " columns") + (part.grows() ? "" : t.rows == 1 ? ", 1 row" : ", " + t.rows + " rows");
    }

    private static void name(String text, HomeWidget part, float cx, float cy) {
        float nw = Gfx.widthBold(text) + 32;
        Gfx.pill(cx - nw / 2, cy - 9, cx + nw / 2, cy + 9, Gfx.PANEL);
        Gfx.outline(cx - nw / 2, cy - 9, cx + nw / 2, cy + 9, 9, Gfx.STROKE);
        Gfx.item(part.stack(), cx - nw / 2 + 7, cy - 6, 12);
        Gfx.bold(text, cx - nw / 2 + 23, cy - 3.5f, Gfx.TEXT);
    }

    /** The handle at the bottom right that makes a part bigger or smaller. left and top are the place of the part on the page. */
    private void corner(Tile t, HomeWidget part, float right, float bottom, float left, float top) {
        float cx = right - 10, cy = bottom - 10, a = Anim.on(Anim.id("homeCorner", part.ordinal() * 8), t == sizing || Ui.over(right - 19, bottom - 19, right + 2, bottom + 2));
        int c = Gfx.lerpColor(Gfx.TEXT, Gfx.ACCENT, a);
        Gfx.circle(cx, cy, 7.5f + a, Gfx.PANEL);
        Gfx.line(cx - 3.2f, cy + 3.2f, cx + 3.2f, cy - 3.2f, 1.3f, c);
        Gfx.line(cx + 0.4f, cy + 3.4f, cx + 3.4f, cy + 0.4f, 1.3f, c);
        Ui.tip(right - 19, bottom - 19, right + 2, bottom + 2, "Pull to resize");
        Ui.hitDrag(right - 19, bottom - 19, right + 2, bottom + 2, (mx, my) -> {
            if (Ui.dragged()) resize(t, part, mx - x1 - dx, my - y1 - dy);
            else {
                before = copy(tiles());
                sizing = t;
                // it may jump to another place while it grows, so its first place counts
                dx = left;
                dy = top;
            }
        });
    }

    private void resize(Tile t, HomeWidget part, float width, float height) {
        int n = HomeGrid.columns(w), cols = Math.max(1, Math.min(n, Math.round((width + HomeGrid.GAP) / ((w + HomeGrid.GAP) / (float) n))));
        // a small window cannot show 3 or 4 columns, but they are not lost
        if (cols < n || t.cols < n) t.cols = cols;
        if (!part.grows()) t.rows = Math.max(part.low, Math.min(part.high, Math.round((height + HomeGrid.GAP) / (HomeGrid.LOW + HomeGrid.GAP))));
    }

    /** Puts a part where its place comes closest to the mouse. */
    private void move(Tile t, float x, float y) {
        List<Tile> tiles = tiles(), order = new ArrayList<>(tiles);
        int from = tiles.indexOf(t), best = from;
        if (from < 0) return;
        double near = Double.MAX_VALUE;
        for (int i = 0; i < tiles.size(); i++) {
            order.remove(t);
            order.add(i, t);
            int[] b = trial.lay(order, w, heights).boxes.get(i);
            // the place it has now wins when two are the same
            double d = Math.hypot(b[0] - x, b[1] - y) - (i == from ? 6 : 0);
            if (d < near) {
                near = d;
                best = i;
            }
        }
        if (best != from) tiles.add(best, tiles.remove(from));
    }
}
