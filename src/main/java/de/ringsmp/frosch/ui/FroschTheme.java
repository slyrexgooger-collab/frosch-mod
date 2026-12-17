package de.ringsmp.frosch.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The pixel frog mascot. It always stays frog green, whatever the theme is. */
public final class FroschTheme {
    public static final int FROG = 0xFF3DDC84;
    public static final int FROG_DARK = 0xFF1E8C4E;
    public static final int FROG_LIGHT = 0xFFB8F5C8;

    private static final String[] FROG_PIXELS = {
            "..GG....GG..",
            ".GWBG..GWBG.",
            ".GGGGGGGGGG.",
            "GGGGGGGGGGGG",
            "GDGGGGGGGGDG",
            "GGDDDDDDDDGG",
            "GGGGGGGGGGGG",
            ".GLLLLLLLLG.",
            "GG.LLLLLL.GG",
            "GGG......GGG",
    };

    private FroschTheme() {
    }

    /** Draws the pixel frog (12 x 10 pixels times the size). */
    public static void frog(GuiGraphicsExtractor g, int x, int y, int px) {
        for (int r = 0; r < FROG_PIXELS.length; r++) {
            String row = FROG_PIXELS[r];
            for (int c = 0; c < row.length(); c++) {
                int color = switch (row.charAt(c)) {
                    case 'G' -> FROG;
                    case 'D' -> FROG_DARK;
                    case 'L' -> FROG_LIGHT;
                    case 'W' -> 0xFFFFFFFF;
                    case 'B' -> 0xFF0B1A10;
                    default -> 0;
                };
                if (color != 0) g.fill(x + c * px, y + r * px, x + (c + 1) * px, y + (r + 1) * px, color);
            }
        }
    }

    /** The frog, blinking every few seconds (for the menu logo). */
    public static void frogAnimated(GuiGraphicsExtractor g, int x, int y, int px) {
        frog(g, x, y, px);
        long t = System.currentTimeMillis() % 4200L;
        if (t < 140) {
            // eyes closed
            g.fill(x + px, y + px, x + 4 * px, y + 2 * px, FROG);
            g.fill(x + 8 * px, y + px, x + 11 * px, y + 2 * px, FROG);
            g.fill(x + px, y + 2 * px - Math.max(1, px / 2), x + 4 * px, y + 2 * px, FROG_DARK);
            g.fill(x + 8 * px, y + 2 * px - Math.max(1, px / 2), x + 11 * px, y + 2 * px, FROG_DARK);
        }
    }
}
