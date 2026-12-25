package de.slyrex.frosch.ui;

import java.util.List;

/** Tiles in rows. They can be dragged to another place, and the others make room. */
public final class SortGrid<T> {
    private static int counter;
    private final long id = Anim.id("sortGrid", ++counter) << 8;
    /** The tile that is being dragged, and where the mouse holds it. */
    private T held;
    private float dx, dy;
    /** Layout of this frame. */
    private float x, y, cw;
    private int cols, h, gap;

    /** Sets the layout and returns the y below the last row. */
    public int begin(int count, float x, int y, float w, int cols, int h, int gap) {
        if (!Ui.dragging()) held = null;
        this.x = x;
        this.y = y;
        this.cols = cols;
        this.h = h;
        this.gap = gap;
        cw = (w - gap * (cols - 1)) / cols;
        return y + (count + cols - 1) / cols * (h + gap);
    }

    public float width() {
        return cw;
    }

    public boolean held(T what) {
        return what != null && what == held;
    }

    /** Where a tile is right now: it glides to its place, or it hangs on the mouse. key tells the tiles apart. */
    public float[] at(T what, int i, String key) {
        long k = id ^ Anim.id(key);
        if (held(what)) {
            float px = Ui.mouseX - dx, py = Ui.mouseY - dy;
            Anim.set(k, px - x);
            Anim.set(k + 1, py - y);
            return new float[]{px, py};
        }
        return new float[]{x + Anim.to(k, i % cols * (cw + gap), 15), y + Anim.to(k + 1, i / cols * (h + gap), 15)};
    }

    /** Under a tile that hangs on the mouse: it covers the others and throws a shadow. */
    public void lift(float px, float py, float r) {
        Gfx.shadow(px, py + 3, px + cw, py + h + 3, r, 9, 0x90000000);
        Gfx.round(px, py, px + cw, py + h, r, 0xFF000000 | Gfx.PANEL);
    }

    /** Lets the player drag a tile that lies at px, py. */
    public void drag(List<T> list, T what, float px, float py) {
        Ui.hitDrag(px, py, px + cw, py + h, (mx, my) -> {
            if (!Ui.dragged()) {
                held = what;
                dx = mx - px;
                dy = my - py;
                return;
            }
            int col = Math.max(0, Math.min(cols - 1, Math.round((mx - dx - x) / (cw + gap)))), row = Math.max(0, Math.round((my - dy - y) / (h + gap)));
            int to = Math.min(list.size() - 1, row * cols + col), from = list.indexOf(what);
            if (from >= 0 && to != from) list.add(to, list.remove(from));
        });
    }
}
