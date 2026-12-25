package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.Gfx;

/** Tiny people made of pixels for the buttons of the wardrobe, 8 wide and 14 high. x is their middle, y their top. */
final class ClosetFigures {
    private ClosetFigures() {
    }

    static void stand(float x, float y, int color) {
        box(x - 2, y, 4, 4, color);
        box(x - 4, y + 4, 8, 5, color);
        box(x - 2, y + 9, 4, 5, color);
    }

    static void walk(float x, float y, int color) {
        box(x - 2, y, 4, 4, color);
        box(x - 2, y + 4, 4, 5, color);
        // arms and legs are far apart
        box(x - 4, y + 5, 2, 3, color);
        box(x + 2, y + 5, 2, 3, color);
        box(x - 3, y + 9, 2, 3, color);
        box(x - 5, y + 11, 2, 3, color);
        box(x + 1, y + 9, 2, 3, color);
        box(x + 3, y + 11, 2, 3, color);
    }

    static void sneak(float x, float y, int color) {
        box(x - 5, y + 3, 4, 4, color);
        box(x - 3, y + 6, 4, 3, color);
        box(x - 1, y + 7, 5, 4, color);
        box(x + 1, y + 11, 3, 3, color);
        box(x - 4, y + 9, 2, 3, color);
    }

    /** Somebody seen from behind, and where the buddy is; place is one of Fit.PLACES. */
    static void buddy(int place, float x, float y, int color, int dot) {
        if (place == 5) box(x + 1, y + 1, 5, 5, dot);
        if (place == 3) Gfx.ellipseLine(x, y + 7, 8, 3, 0.8f, Gfx.alpha(dot, 0.6f));
        stand(x, place == 4 ? y + 2 : y, color);
        switch (place) {
            case 0 -> box(x - 8, y + 2, 3, 3, dot);
            case 1 -> box(x + 5, y + 2, 3, 3, dot);
            case 2 -> box(x - 8, y + 11, 3, 3, dot);
            case 3 -> box(x + 5, y + 7, 3, 3, dot);
            case 4 -> box(x - 1.5f, y - 2, 3, 3, dot);
            default -> {
            }
        }
    }

    private static void box(float x, float y, float w, float h, int color) {
        Gfx.fill(x, y, x + w, y + h, color);
    }
}
