package de.slyrex.frosch.hud;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;

/** One part of the HUD. The player can move, resize and switch it in the HUD editor. */
public abstract class HudPart {
    public static final float MIN_SIZE = 0.6f, MAX_SIZE = 2;

    public final String id, title;
    /** Place before anybody moved it: 0 = left or top edge, 1 = right or bottom edge, plus a distance. */
    private final float homeX, homeY;
    private final int dx, dy;

    protected HudPart(String id, String title, float homeX, float homeY, int dx, int dy) {
        this.id = id;
        this.title = title;
        this.homeX = homeX;
        this.homeY = homeY;
        this.dx = dx;
        this.dy = dy;
    }

    public abstract boolean on();

    public abstract void set(boolean on);

    /** False while there is nothing to show, e.g. no timer is running. */
    protected boolean filled() {
        return true;
    }

    /** Size at 100 %. A sample is what the HUD editor shows when there is nothing real to show. */
    public abstract int width(boolean sample);

    public abstract int height(boolean sample);

    /** Draws the part with its top left corner at 0, 0. */
    protected abstract void draw(boolean sample);

    private FroschConfig.Spot spot() {
        return FroschConfig.get().hudSpots.get(id);
    }

    public float size() {
        FroschConfig.Spot s = spot();
        return s == null ? 1 : Math.max(MIN_SIZE, Math.min(MAX_SIZE, s.size));
    }

    /** Where the part is on a screen of this size: x, y, width, height. */
    public float[] place(int screenW, int screenH, boolean sample) {
        float k = size(), w = width(sample) * k, h = height(sample) * k;
        float freeX = Math.max(0, screenW - w), freeY = Math.max(0, screenH - h);
        FroschConfig.Spot s = spot();
        float x = s != null && s.x >= 0 ? s.x * freeX : homeX * freeX + dx;
        float y = s != null && s.y >= 0 ? s.y * freeY : homeY * freeY + top(sample);
        return new float[]{Gfx.snap(Math.max(0, Math.min(freeX, x))), Gfx.snap(Math.max(0, Math.min(freeY, y))), w, h};
    }

    /** Extra distance to the top while something of Minecraft is in the way. */
    protected float pushDown() {
        return 0;
    }

    /** The part this one stands under until the player moves one of them. */
    protected HudPart above() {
        return null;
    }

    private float top(boolean sample) {
        HudPart a = above();
        if (a == null) return dy + pushDown();
        FroschConfig.Spot s = a.spot();
        float y = a.top(sample);
        if (a.on() && (sample || a.filled()) && (s == null || s.x < 0 && s.y < 0)) y += a.height(sample) * a.size() + 4;
        return sample ? y : Anim.to("hudTop" + id, y, 16);
    }

    /** Remembers a new place (as fractions of the free space, so it fits every window size). */
    public void moveTo(float x, float y, int screenW, int screenH, boolean sample) {
        FroschConfig.Spot s = FroschConfig.get().hudSpots.computeIfAbsent(id, k -> new FroschConfig.Spot());
        float freeX = screenW - width(sample) * size(), freeY = screenH - height(sample) * size();
        s.x = freeX <= 0 ? 0 : Math.max(0, Math.min(1, x / freeX));
        s.y = freeY <= 0 ? 0 : Math.max(0, Math.min(1, y / freeY));
    }

    public void resize(float size) {
        FroschConfig.get().hudSpots.computeIfAbsent(id, k -> new FroschConfig.Spot()).size = Math.max(MIN_SIZE, Math.min(MAX_SIZE, size));
    }

    public void reset() {
        FroschConfig.get().hudSpots.remove(id);
    }

    /** Draws the part at its place. */
    public final void show(int screenW, int screenH, boolean sample) {
        float[] p = place(screenW, screenH, sample);
        showAt(p[0], p[1], size(), sample);
    }

    /** Draws the part somewhere else, e.g. as a preview in the menu. */
    public final void showAt(float x, float y, float size, boolean sample) {
        Gfx.push();
        Gfx.move(x, y);
        Gfx.zoom(size, 0, 0);
        float old = Gfx.unit(size);
        draw(sample);
        Gfx.unitBack(old);
        Gfx.pop();
    }

    /** Dark see-through box that HUD parts sit on. */
    protected static void box(float x1, float y1, float x2, float y2) {
        Gfx.round(x1, y1, x2, y2, 6, 0xA8000000 | Gfx.WINDOW_TOP & 0xFFFFFF);
        Gfx.outline(x1, y1, x2, y2, 6, Gfx.STROKE_SOFT);
    }
}
