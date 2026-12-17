package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Crosshair;
import de.ringsmp.frosch.feature.Outline;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Crosshair shape and color, plus the block outline. */
public class CrosshairPage extends Page {
    private static final int[] OUTLINE_COLORS = {0x4ADE80, 0xFFFFFF, 0x000000, 0xFF4D5E, 0xFFD166, 0x7FD8FF, 0xB57FFF, 0xFF8FD1};
    private static final int[] PREVIEW_PX = {1, 1, 2, 2, 3};

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int pw = w() >= 480 ? 130 : 100;
        int x = x1 + pw + 10;
        int w = x2 - x;

        // ---- crosshair ----
        y = Ui.section(g, x1, y, w(), "Crosshair");
        Gfx.round(g, x1, y, x1 + pw, y + 120, 9, 0xFF5E7F69);
        Gfx.round(g, x1, y + 70, x1 + pw, y + 120, 9, 0xFF3F6B3A);
        g.fill(x1, y + 70, x1 + pw, y + 80, 0xFF3F6B3A);
        Gfx.outline(g, x1, y, x1 + pw, y + 120, 9, Gfx.STROKE);
        Gfx.smallBold(g, "PREVIEW", x1 + 8, y + 7, 0xC0FFFFFF);
        Crosshair.draw(g, x1 + pw / 2, y + 60);
        int yy = Ui.toggle(g, x, y, w, "Use custom crosshair", c.crosshairCustom, v -> c.crosshairCustom = v);
        yy = Ui.cycle(g, x, yy, w, "Shape", Crosshair.STYLES[Math.floorMod(c.crosshairStyle, Crosshair.STYLES.length)],
                () -> c.crosshairStyle = (Math.floorMod(c.crosshairStyle, Crosshair.STYLES.length) + 1) % Crosshair.STYLES.length);
        yy = Ui.swatches(g, x, yy, w, "Color", c.crosshairColor, Crosshair.COLORS, v -> c.crosshairColor = 0xFF000000 | v);
        yy = Ui.stepper(g, x, yy, w, "Length", c.crosshairSize, 1, 15, v -> c.crosshairSize = v);
        yy = Ui.stepper(g, x, yy, w, "Gap", c.crosshairGap, 0, 12, v -> c.crosshairGap = v);
        yy = Ui.stepper(g, x, yy, w, "Thickness", c.crosshairThickness, 1, 5, v -> c.crosshairThickness = v);
        yy = Ui.toggle(g, x, yy, w, "Black outline", c.crosshairOutline, v -> c.crosshairOutline = v);
        y = Math.max(y + 124, yy) + 6;

        // ---- block outline ----
        y = Ui.section(g, x1, y, w(), "Block outline");
        int ph = 96;
        Gfx.round(g, x1, y, x1 + pw, y + ph, 9, 0x30000000);
        Gfx.outline(g, x1, y, x1 + pw, y + ph, 9, Gfx.STROKE_SOFT);
        int bs = 44;
        int bx = x1 + pw / 2 - bs / 2, by = y + ph / 2 - bs / 2;
        g.fill(bx, by, bx + bs, by + bs, 0xFF8B5A2B);
        g.fill(bx, by, bx + bs, by + 10, 0xFF5D9B3A);
        for (int i = 0; i < 8; i++) g.fill(bx + 3 + i * 5, by + 10, bx + 5 + i * 5, by + 12 + (i % 3) * 2, 0xFF5D9B3A);
        int t = c.outlineEnabled ? PREVIEW_PX[Math.max(0, Math.min(4, c.outlineWidth - 1))] : 1;
        int col = c.outlineEnabled ? 0xE6000000 | ((c.outlineRainbow ? Gfx.rainbow(0f) : c.outlineColor) & 0xFFFFFF) : 0x66000000;
        g.fill(bx - t, by - t, bx + bs + t, by, col);
        g.fill(bx - t, by + bs, bx + bs + t, by + bs + t, col);
        g.fill(bx - t, by, bx, by + bs, col);
        g.fill(bx + bs, by, bx + bs + t, by + bs, col);
        yy = Ui.toggle(g, x, y, w, "Custom block outline", c.outlineEnabled, v -> c.outlineEnabled = v);
        yy = Ui.swatches(g, x, yy, w, "Color", c.outlineColor, OUTLINE_COLORS, v -> {
            c.outlineColor = v;
            c.outlineRainbow = false;
        });
        yy = Ui.toggle(g, x, yy, w, "Rainbow", c.outlineRainbow, v -> c.outlineRainbow = v);
        yy = Ui.cycle(g, x, yy, w, "Thickness", Outline.WIDTH_NAMES[Math.max(0, Math.min(4, c.outlineWidth - 1))],
                () -> c.outlineWidth = Math.max(1, Math.min(5, c.outlineWidth)) % 5 + 1);
        return Math.max(y + ph + 4, yy);
    }
}
