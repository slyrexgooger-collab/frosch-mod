package de.slyrex.frosch.ui;

/** The pixel frog of the mod. It always stays frog green, whatever the theme is. */
public final class Frog {
    private static final int GREEN = 0xFF3DDC84, DARK = 0xFF1E8C4E, LIGHT = 0xFFB8F5C8, BLACK = 0xFF0B1A10;

    private static final String[] SITTING = {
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
    private static final String[] JUMPING = {
            "..GG....GG..",
            ".GWBG..GWBG.",
            ".GGGGGGGGGG.",
            "GGGGGGGGGGGG",
            "GDDDDDDDDDDG",
            "GGGGGGGGGGGG",
            ".GLLLLLLLLG.",
            "GG.LLLLLL.GG",
            "G.GG.LL.GG.G",
            "..G......G..",
            ".GG......GG.",
            "GG........GG",
    };

    private Frog() {
    }

    /** The sitting frog, 12 x 10 pixels times the size; blinks every few seconds. */
    public static void draw(float x, float y, float px) {
        draw(SITTING, x, y, px, 1, Anim.millis() % 4200 < 140);
    }

    /** Frog for the pond: stands on a point, can be squashed, look around and croak. */
    static void draw(float cx, float bottom, float px, float wide, float high, boolean jumping, int look, float croak) {
        String[] art = jumping ? JUMPING : SITTING;
        Gfx.push();
        Gfx.zoom(wide, high, cx, bottom);
        float x = cx - 6 * px, y = bottom - art.length * px;
        if (croak > 0.02f) Gfx.ellipse(cx, y + 8.2f * px, 3.6f * px * (0.6f + 0.6f * croak), 2.6f * px * croak, LIGHT);
        draw(art, x, y, px, look, !jumping && Anim.millis() % 4200 < 140);
        Gfx.pop();
    }

    /** One pixel of the sitting frog (12 x 10), 0 where there is none. */
    static int pixel(int column, int row) {
        return switch (SITTING[row].charAt(column)) {
            case 'G' -> GREEN;
            case 'D' -> DARK;
            case 'L' -> LIGHT;
            case 'W' -> BLACK;
            case 'B' -> 0xFFFFFFFF;
            default -> 0;
        };
    }

    private static void draw(String[] art, float x, float y, float px, int look, boolean blink) {
        for (int r = 0; r < art.length; r++) {
            String row = art[r];
            for (int c = 0; c < row.length(); ) {
                char k = row.charAt(c);
                int end = c + 1;
                while (end < row.length() && row.charAt(end) == k) end++;
                int color = switch (k) {
                    case 'G' -> GREEN;
                    case 'D' -> DARK;
                    case 'L' -> LIGHT;
                    // the pupils follow the mouse
                    case 'W' -> blink ? GREEN : look > 0 ? 0xFFFFFFFF : BLACK;
                    case 'B' -> blink ? GREEN : look > 0 ? BLACK : 0xFFFFFFFF;
                    default -> 0;
                };
                if (color != 0) Gfx.fill(x + c * px, y + r * px, x + end * px, y + (r + 1) * px, color);
                c = end;
            }
        }
        if (blink) {
            Gfx.fill(x + 2 * px, y + 1.5f * px, x + 4 * px, y + 2 * px, DARK);
            Gfx.fill(x + 8 * px, y + 1.5f * px, x + 10 * px, y + 2 * px, DARK);
        }
    }
}
