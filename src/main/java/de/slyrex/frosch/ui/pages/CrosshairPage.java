package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Crosshair;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

/** Shape and color of the crosshair, and a grid to paint one. */
public class CrosshairPage extends Page {
    private static boolean day = true;
    /** What the mouse does while it paints: true = set pixels, false = delete them. */
    private boolean brush;
    private int lastK, lastR;
    private final TextField code = new TextField("Paste a code", 60);

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int left = w() >= 440 ? 150 : 112, x = x1 + left + 10, w = x2 - x;
        boolean painted = Math.floorMod(c.crosshairStyle, Crosshair.STYLES.length) == Crosshair.PAINTED;
        int yl = preview(y, left), yr = y;
        yr = shapes(x, yr, w);
        if (painted) yr = painter(x, yr, w);
        yr = Ui.color(x, yr, w, "Color", c.crosshairColor, Crosshair.COLORS, v -> {
            c.crosshairColor = v;
            c.crosshairRainbow = false;
        });
        yr = Ui.toggle(x, yr, w, "Rainbow", c.crosshairRainbow, v -> c.crosshairRainbow = v);
        if (!painted) {
            yr = Ui.stepper(x, yr, w, "Length", c.crosshairSize, 1, 15, v -> c.crosshairSize = v);
            yr = Ui.stepper(x, yr, w, "Gap", c.crosshairGap, 0, 12, v -> c.crosshairGap = v);
            yr = Ui.stepper(x, yr, w, "Thickness", c.crosshairThickness, 1, 5, v -> c.crosshairThickness = v);
        }
        yr = Ui.slider(x, yr, w, "Opacity", c.crosshairOpacity, 10, 100, 5, " %", v -> c.crosshairOpacity = v);

        yl = Ui.toggle(x1, yl, left, "Dark edge", "A dark line around it, so you see it on every background", c.crosshairOutline, v -> c.crosshairOutline = v);
        yl = Ui.toggle(x1, yl, left, "Moves with you", "Opens up while you run and hit", c.crosshairDynamic, v -> c.crosshairDynamic = v);
        yl = Ui.toggle(x1, yl, left, "Fine pixels", "Half as big, for small and exact shapes", c.crosshairFine, v -> c.crosshairFine = v);
        yl = Ui.toggle(x1, yl, left, "Attack bar", "Shows below the crosshair when your next hit is ready", c.crosshairCooldown, v -> c.crosshairCooldown = v);
        return Math.max(yl, yr);
    }

    private int preview(int y, int w) {
        int h = 88;
        Scene.draw(x1, y, x1 + w, y + h, 10, 1, day);
        Gfx.outline(x1, y, x1 + w, y + h, 10, Gfx.STROKE);
        float cx = x1 + w / 2f, cy = y + h / 2f;
        boolean hover = Ui.over(x1, y, x1 + w, y + h);
        float open = Anim.spring("crosshairPreview", hover && FroschConfig.get().crosshairDynamic ? 3 : 0);
        Gfx.push();
        Gfx.zoom(1.5f, cx, cy);
        Crosshair.draw(cx, cy, FroschConfig.get().crosshairStyle, open);
        Gfx.pop();
        Ui.iconButton(x1 + w - 21, y + 3, 18, Icon.EYE, 0xFFFFFFFF, day ? "See it at night" : "See it by day", () -> day = !day);
        return y + h + 6;
    }

    /** One tile per shape; every tile shows the shape with the current settings. */
    private int shapes(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        int n = Crosshair.STYLES.length, cols = Math.max(4, Math.min(n, (w + 4) / 38)), gap = 4;
        if (cols < n && cols > n / 2) cols = (n + 1) / 2;
        float size = (w - gap * (cols - 1)) / (float) cols;
        int h = 30;
        for (int i = 0; i < n; i++) {
            float tx = x + i % cols * (size + gap);
            int ty = y + i / cols * (h + gap), pick = i;
            boolean on = Math.floorMod(c.crosshairStyle, n) == i;
            long id = Anim.id("shape", i);
            float a = Ui.surface(id, tx, ty, tx + size, ty + h, 6, on), grow = Anim.spring(id + 5, a > 0.5f ? 1.25f : 1, 420, 16);
            float cx = tx + size / 2, cy = ty + h / 2f;
            if (i == Crosshair.PAINTED && !on) Icon.PENCIL.draw(cx, cy, 12 * grow, Gfx.lerpColor(Gfx.MUTED, Gfx.ACCENT, a));
            else {
                // long shapes get smaller, so they stay inside their tile
                float reach = (c.crosshairSize + c.crosshairGap) * (c.crosshairFine ? 0.5f : 1) + 1, k = Math.min(1, 11 / Math.max(1, reach));
                if (i == Crosshair.PAINTED) k = Math.min(1, 11f / Crosshair.GRID * 2);
                Gfx.push();
                Gfx.zoom(k * grow, cx, cy);
                Crosshair.draw(cx, cy, i, 0);
                Gfx.pop();
            }
            Ui.tip(tx, ty, tx + size, ty + h, Crosshair.STYLES[i]);
            Ui.hit(tx, ty, tx + size, ty + h, () -> {
                c.crosshairStyle = pick;
                c.crosshairCustom = true;
                FroschConfig.save();
            });
        }
        return y + (n + cols - 1) / cols * (h + gap) + 2;
    }

    // ---------- painting ----------

    private int painter(int x, int y, int w) {
        int n = Crosshair.GRID, cell = 8, size = n * cell;
        Gfx.round(x, y, x + size + 8, y + size + 8, 8, Gfx.WELL);
        Gfx.outline(x, y, x + size + 8, y + size + 8, 8, Gfx.STROKE_SOFT);
        int gx = x + 4, gy = y + 4, color = 0xFF000000 | FroschConfig.get().crosshairColor;
        for (int r = 0; r < n; r++) {
            for (int k = 0; k < n; k++) {
                float px = gx + k * cell, py = gy + r * cell;
                boolean on = Crosshair.painted().get(r * n + k), hover = Ui.over(px, py, px + cell, py + cell);
                float a = Anim.to(Anim.id("px", r * n + k), on ? 1 : 0, 22);
                int empty = k == n / 2 || r == n / 2 ? 0x20FFFFFF : 0x10FFFFFF;
                Gfx.fill(px + 0.5f, py + 0.5f, px + cell - 0.5f, py + cell - 0.5f, hover ? 0x48FFFFFF : empty);
                if (a > 0.01f) {
                    float in = (1 - a) * cell / 2;
                    Gfx.fill(px + 0.5f + in, py + 0.5f + in, px + cell - 0.5f - in, py + cell - 0.5f - in, color);
                }
            }
        }
        Ui.hitDrag(gx, gy, gx + size, gy + size, (mx, my) -> {
            int k = (int) Math.floor((mx - gx) / cell), r = (int) Math.floor((my - gy) / cell);
            if (!Ui.dragged()) {
                brush = !Crosshair.painted().get(r * n + k);
                lastK = k;
                lastR = r;
            }
            // a fast mouse jumps over pixels, so the whole way is painted
            int steps = Math.max(1, Math.max(Math.abs(k - lastK), Math.abs(r - lastR)));
            for (int i = 0; i <= steps; i++) {
                float t = i / (float) steps;
                Crosshair.paint(Math.round(lastK + (k - lastK) * t), Math.round(lastR + (r - lastR) * t), brush);
            }
            lastK = k;
            lastR = r;
        });
        int bx = x + size + 16, bw = x + w - bx, by = y;
        if (bw < 60) {
            bx = x;
            bw = w;
            by = y + size + 14;
        }
        int half = (bw - 6) / 2;
        Ui.button(bx, by, half, 18, Icon.ERASER, "Clear", Crosshair::clear);
        Ui.button(bx + half + 6, by, bw - half - 6, 18, Icon.COPY, "Copy", () -> Ui.copy(Crosshair.code()));
        code.enter(this::use).draw(bx, by + 24, bw - 46);
        Ui.primary(bx + bw - 40, by + 24, 40, 18, "Use", this::use);
        int below = Gfx.wrapSmall("Click and drag to paint. The code holds the whole crosshair, so you can send it to friends.", bx + 1, by + 49, bw - 2, Gfx.DIM);
        return Math.max(y + size + 14, below + 6);
    }

    private void use() {
        if (code.isEmpty()) return;
        boolean ok = Crosshair.use(code.trimmed());
        if (ok) code.clear();
        else Ui.focus(code);
        Ui.note(ok ? "New crosshair" : "This is not a crosshair code");
    }
}
