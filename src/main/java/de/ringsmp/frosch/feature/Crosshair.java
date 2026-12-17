package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Eigenes Fadenkreuz (Form, Farbe, Größe). */
public final class Crosshair {
    public static final String[] STYLES = {"Cross", "Dot", "Cross + dot", "Circle", "T-shape"};
    public static final int[] COLORS = {0xFF3DDC84, 0xFFB8F5C8, 0xFFFFFFFF, 0xFFFF5555, 0xFFFFE066, 0xFF55FFFF, 0xFFFF77DD, 0xFF000000};

    private Crosshair() {
    }

    public static HudElement replace(HudElement original) {
        return (g, delta) -> {
            if (!FroschConfig.get().crosshairCustom) {
                original.extractRenderState(g, delta);
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.hud.isHidden() || !mc.options.getCameraType().isFirstPerson()) return;
            if (mc.player != null && mc.player.isSpectator()) return;
            draw(g, g.guiWidth() / 2, g.guiHeight() / 2);
        };
    }

    /** Zeichnet das Fadenkreuz um (cx, cy) - auch für die Vorschau im Menü. */
    public static void draw(GuiGraphicsExtractor g, int cx, int cy) {
        FroschConfig c = FroschConfig.get();
        int t = Math.max(1, c.crosshairThickness);
        int s = Math.max(1, c.crosshairSize);
        int gap = Math.max(0, c.crosshairGap);
        int h = t / 2;
        int col = c.crosshairColor;
        boolean o = c.crosshairOutline;
        int style = Math.floorMod(c.crosshairStyle, STYLES.length);

        boolean arms = style == 0 || style == 2 || style == 4;
        boolean dot = style == 1 || style == 2;
        if (arms) {
            rect(g, cx - gap - s, cy - h, cx - gap, cy - h + t, col, o);           // links
            rect(g, cx + gap + 1, cy - h, cx + gap + 1 + s, cy - h + t, col, o);   // rechts
            rect(g, cx - h, cy + gap + 1, cx - h + t, cy + gap + 1 + s, col, o);   // unten
            if (style != 4) rect(g, cx - h, cy - gap - s, cx - h + t, cy - gap, col, o); // oben
        }
        if (dot) rect(g, cx - h, cy - h, cx - h + t, cy - h + t, col, o);
        if (style == 3) {
            int r = gap + s;
            rect(g, cx - r, cy - r, cx + r + 1, cy - r + t, col, o);
            rect(g, cx - r, cy + r + 1 - t, cx + r + 1, cy + r + 1, col, o);
            rect(g, cx - r, cy - r, cx - r + t, cy + r + 1, col, o);
            rect(g, cx + r + 1 - t, cy - r, cx + r + 1, cy + r + 1, col, o);
        }
    }

    private static void rect(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color, boolean outline) {
        if (outline) g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xC0000000);
        g.fill(x1, y1, x2, y2, color);
    }
}
