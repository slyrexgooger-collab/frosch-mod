package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;

/** Color and thickness of the block outline (the box around the block you look at). Purely visual. */
public final class Outline {
    /** Vanilla outline: black with alpha 102. */
    private static final int VANILLA = 0x66000000;
    public static final String[] WIDTH_NAMES = {"Thin", "Normal", "Thick", "Bold", "Extra bold"};
    private static final float[] WIDTHS = {0.7f, 1f, 1.6f, 2.3f, 3.2f};

    private Outline() {
    }

    public static int color(int color) {
        FroschConfig c = FroschConfig.get();
        if (!c.outlineEnabled || color != VANILLA) return color;
        int rgb = c.outlineRainbow ? Gfx.rainbow(0f) : c.outlineColor;
        return 0xE6000000 | (rgb & 0xFFFFFF);
    }

    public static float width(float width) {
        FroschConfig c = FroschConfig.get();
        // 7.0 is the extra outline of the high contrast option - leave it alone
        if (!c.outlineEnabled || width >= 6.9f) return width;
        return width * WIDTHS[Math.max(0, Math.min(WIDTHS.length - 1, c.outlineWidth - 1))];
    }
}
