package de.slyrex.frosch.ui;

/** Shows how another design looks without changing the menu: a small picture of the window, and some real switches and buttons. */
public final class Sample {
    private Sample() {
    }

    /** A small window in front of the game. */
    public static void window(Design design, float x1, float y1, float x2, float y2) {
        Theme t = Theme.of(design), old = Gfx.use(t);
        boolean only = Ui.onlyPicture(true), tabs = t.navigation == Theme.TABS, side = t.navigation == Theme.SIDE, pond = t.navigation == Theme.POND;
        // everything grows with the picture
        float w = x2 - x1, h = y2 - y1, px = h / 58;
        Gfx.round(x1, y1, x2, y2, 6, 6, 0xFF33494F, 0xFF141D1D);
        Backdrop.draw(t.backdrop, 5 + t.amount / 10, x1, y1, x2, y2, px * 0.7f, 1, null);
        float l = x1 + w * 0.1f, r = x2 - w * 0.1f, top = y1 + h * (tabs ? 0.25f : 0.12f), b = y2 - h * 0.1f;
        Gfx.shadow(l, top + px, r, b + px, 5 * px, 4 * px, 0x70000000);
        Gfx.window(l, top, r, b, 6 * px);
        float in = l + (side ? 15 : 4) * px, low = pond ? b - 9 * px : b;
        // the name in the letters of the design, and a button
        Gfx.text(true, 8 * px, "Aa", in, top + 3.5f * px, Gfx.TEXT);
        Gfx.accent(r - 20 * px, top + 4 * px, r - 4 * px, top + 10 * px, 3 * px, 1, 0);
        float cy = top + 14 * px, ch = low - (pond ? 7 : 4) * px - cy, cw = (r - 4 * px - in - 4 * px) / 3;
        for (int i = 0; i < 3; i++) {
            float cx = in + i * (cw + 2 * px);
            Gfx.round(cx, cy, cx + cw, cy + ch, 3 * px, Gfx.CARD);
            Gfx.outline(cx, cy, cx + cw, cy + ch, 3 * px, i == 0 ? Gfx.ACCENT : Gfx.STROKE_SOFT);
            float line = 1.1f * px, lx = cx + 3 * px, room = cw - 6 * px;
            Gfx.fill(lx, cy + ch - 7 * px, lx + room * 0.8f, cy + ch - 7 * px + line, Gfx.TEXT);
            Gfx.fill(lx, cy + ch - 4.4f * px, lx + room * 0.55f, cy + ch - 4.4f * px + line, Gfx.MUTED);
        }
        if (pond) {
            Gfx.round(l, low, r, b, 0, 6 * px, Gfx.lerpColor(Gfx.WATER, Gfx.ACCENT, 0.16f), Gfx.DEEP);
            for (int i = 0; i < 4; i++) Gfx.ellipse(l + (r - l) * (0.2f + 0.2f * i), low + 0.6f * px, 5 * px, 1.4f * px, t.pad, t.padLow);
        }
        Gfx.outline(l, top, r, b, 6 * px, Gfx.STROKE);
        if (side) {
            Gfx.round(l + 2 * px, top + 2 * px, l + 12 * px, b - 2 * px, 3 * px, Gfx.WELL);
            for (int i = 0; i < 4; i++) {
                float y = top + (5 + i * 9) * px;
                if (i != 1 || t.mascot >= Mascot.NAMES.length - 1) Gfx.round(l + 5 * px, y, l + 9 * px, y + 4 * px, 2 * px, i == 1 ? Gfx.ACCENT : Gfx.MUTED);
            }
        }
        for (int i = 0; i < 4 && tabs; i++) {
            float tw = (r - l - 8 * px) / 4, tx = l + 4 * px + i * tw, up = i == 1 ? 7 * px : 5 * px;
            int c = i == 1 ? Gfx.WINDOW_TOP : Gfx.WINDOW_BOTTOM;
            Gfx.round(tx, top - up, tx + tw - px, top + (i == 1 ? 2 * px : 0), 2 * px, 0, c, c);
            Gfx.fill(tx + 3 * px, top - 3 * px, tx + tw - 4 * px, top - 2 * px, i == 1 ? Gfx.ACCENT : Gfx.MUTED);
        }
        float ax = pond ? l + (r - l) * 0.4f : side ? l + 7 * px : l + 4 * px + (r - l - 8 * px) * 0.36f, ay = pond ? low + px : side ? top + 19 * px : top - 7 * px;
        Mascot.picture(t.mascot, ax, ay, side ? 0.85f * px : px);
        Ui.onlyPicture(only);
        Gfx.use(old);
    }

    /** Texts, a switch, a slider and buttons. Shows as many of them as there is room for. */
    public static void widgets(Design design, int x, int y, int w, int bottom) {
        Theme old = Gfx.use(Theme.of(design));
        boolean only = Ui.onlyPicture(true);
        int l = x + 9, in = w - 18, line = Ui.ROW + Ui.GAP, at = y + 8;
        Gfx.window(x, y, x + w, bottom, 10);
        Gfx.bold("Heading", l, at, Gfx.TEXT);
        Gfx.smallRight("Hint", x + w - 9, at + 1, Gfx.DIM);
        Gfx.small(Gfx.clipSmall("Small texts explain things", in), l, at + 12, Gfx.MUTED);
        at += 25;
        if (at + line + 22 < bottom) at = Ui.toggle(l, at, in, "Switch", true, v -> {
        });
        if (at + line + 22 < bottom) at = Ui.slider(l, at, in, "Slider", 60, v -> {
        });
        if (at + 44 < bottom) {
            int cx = Ui.chip(l, at, "One", true, null);
            Ui.chip(Ui.chip(cx, at, "Two", false, null), at, "Three", false, null);
            at += 21;
        }
        if (at + 22 < bottom) {
            Ui.primary(l, at, in / 2 - 3, 18, "Important", null);
            Ui.button(l + in / 2 + 3, at, in - in / 2 - 3, 18, "Button", null);
        }
        Gfx.outline(x, y, x + w, bottom, 10, Gfx.STROKE);
        Ui.onlyPicture(only);
        Gfx.use(old);
    }

    /** "Aa" in the smooth or in the pixel letters. */
    public static void letters(boolean pixel, float cx, float cy) {
        Theme old = Gfx.use(Theme.of(Design.now().with(Design.Part.HEADINGS, pixel ? 1 : 0)));
        Gfx.centered(true, 16, "Aa", cx, cy - 8, Gfx.TEXT);
        Gfx.use(old);
    }

    /** A button with the corners or edges of another design. */
    public static void shape(Design design, float x1, float y1, float x2, float y2) {
        Theme t = Theme.of(design), old = Gfx.use(t);
        Gfx.round(x1, y1, x2, y2, 9, t.buttonHover);
        Gfx.outline(x1, y1, x2, y2, 9, Gfx.STROKE);
        Gfx.use(old);
    }

    /** What floats around the window, in a small dark box. */
    public static void backdrop(int kind, float x1, float y1, float x2, float y2) {
        Gfx.round(x1, y1, x2, y2, 5, 5, 0xFF22322F, 0xFF0D1413);
        Backdrop.draw(kind, 9, x1 + 2, y1 + 1, x2 - 2, y2 - 1, 0.8f, 1, null);
    }

    /** The block that shines through the window; the first one is none. */
    public static void block(int i, float x1, float y1, float x2, float y2) {
        if (i == 0) {
            Gfx.round(x1, y1, x2, y2, 3, Gfx.WELL);
            Icon.CLOSE.draw((x1 + x2) / 2, (y1 + y2) / 2, 7, Gfx.DIM);
        } else Gfx.tiles(Theme.block(i), x1, y1, x2, y2, 3, x2 - x1, 0xFFFFFFFF);
    }
}
