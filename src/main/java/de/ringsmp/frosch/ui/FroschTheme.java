package de.ringsmp.frosch.ui;

import net.minecraft.client.gui.GuiGraphics;

/** Grüne Farben und kleine Zeichenhilfen. */
public final class FroschTheme {
    public static final int BACKDROP = 0xA0041008;
    public static final int WINDOW = 0xF20B1A10;
    public static final int SIDEBAR = 0xF2081409;
    public static final int CARD = 0xFF12291A;
    public static final int CARD_HOVER = 0xFF183622;
    public static final int BORDER = 0xFF1F4A2E;
    public static final int ACCENT = 0xFF3DDC84;
    public static final int ACCENT_DARK = 0xFF1E8C4E;
    public static final int ACCENT_SOFT = 0xFF2A6B45;
    public static final int TEXT = 0xFFE8FFEE;
    public static final int MUTED = 0xFF8FB89A;
    public static final int DIM = 0xFF5B7D66;
    public static final int GOLD = 0xFFB8F5C8;

    private FroschTheme() {
    }

    public static void box(GuiGraphics g, int x1, int y1, int x2, int y2, int fill, int border) {
        g.fill(x1, y1, x2, y2, border);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, fill);
    }

    private static final String[] FROG = {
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

    /** Zeichnet einen Pixel-Frosch (12 x 10 Pixel mal Größe). */
    public static void frog(GuiGraphics g, int x, int y, int px) {
        for (int r = 0; r < FROG.length; r++) {
            String row = FROG[r];
            for (int c = 0; c < row.length(); c++) {
                int color = switch (row.charAt(c)) {
                    case 'G' -> ACCENT;
                    case 'D' -> ACCENT_DARK;
                    case 'L' -> GOLD;
                    case 'W' -> 0xFFFFFFFF;
                    case 'B' -> 0xFF0B1A10;
                    default -> 0;
                };
                if (color != 0) g.fill(x + c * px, y + r * px, x + (c + 1) * px, y + (r + 1) * px, color);
            }
        }
    }
}
