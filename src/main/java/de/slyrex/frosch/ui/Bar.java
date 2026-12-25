package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.PrivateChats;

import java.util.function.Consumer;

/** The navigation of designs without a pond: a bar at the left side of the window, or tabs on top of it. */
final class Bar {
    /** Width of the bar with names and without them, height of the tabs. */
    static final int WIDE = 90, NARROW = 38, TAB = 20;

    private final Mascot mascot = new Mascot();

    void side(float x1, float y1, float x2, float y2, Tab active, Consumer<Tab> open) {
        Tab[] tabs = Tab.values();
        boolean names = x2 - x1 > 60;
        float step = Math.min(34, (y2 - y1 - 8) / tabs.length), h = step - 4, from = y1 + 6, middle = names ? x1 + 20 : (x1 + x2) / 2;
        Gfx.round(x1, y1, x2, y2, 9, Gfx.WELL);
        Gfx.outline(x1, y1, x2, y2, 9, Gfx.STROKE_SOFT);
        float at = from + step * Anim.to("sideAt", active.ordinal(), 16);
        Gfx.round(x1 + 4, at, x2 - 4, at + h, 7, Gfx.ACCENT_BG);
        Gfx.pill(x1 + 2, at + h / 2 - 6, x1 + 4, at + h / 2 + 6, Gfx.ACCENT);
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            float y = from + i * step, cy = y + h / 2;
            boolean on = tab == active, hover = Ui.over(x1, y, x2, y + step);
            float a = Anim.on(Anim.id("side", i), hover), icon = Anim.spring(Anim.id("sideIcon", i), on && !Mascot.none() ? 0 : 1, 320, 20);
            int color = on ? Gfx.TEXT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a);
            if (icon > 0.05f) tab.icon.draw(middle, cy, (12 + a) * icon, on ? Gfx.ACCENT : color);
            if (names) Gfx.text(on, Gfx.BODY, tab.title, x1 + 35, cy - 4, color);
            else if (hover) Ui.tooltip(tab.title);
            unread(tab, x2 - 16, cy);
            Ui.hit(x1, y, x2, y + step, () -> {
                if (on) mascot.greet();
                open.accept(tab);
            });
        }
        mascot.move(active.ordinal(), middle, from + active.ordinal() * step + h / 2 + 8, x -> {
        }, x -> {
        });
        mascot.draw(1.5f);
    }

    /** Tabs that stand on the upper edge of the window. The open one is a part of the window. */
    void tabs(float x1, float x2, float top, Tab active, Consumer<Tab> open) {
        Tab[] tabs = Tab.values();
        float w = Math.min(92, (x2 - x1 - 24) / tabs.length - 3), from = x1 + 12, edge = Gfx.theme().edges == Theme.PIXEL ? 2 : Gfx.hair();
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            float x = from + i * (w + 3);
            boolean on = tab == active, hover = Ui.over(x, top - TAB, x + w, top);
            float a = Anim.on(Anim.id("tab", i), hover), up = Anim.to(Anim.id("tabUp", i), on ? 1 : 0, 18), y = top - TAB + 4 - 4 * up;
            int color = on ? Gfx.TEXT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a);
            if (on) {
                Gfx.round(x, y, x + w, top + 1, 6, 0, Gfx.WINDOW_TOP, Gfx.WINDOW_TOP);
                Gfx.rim(x, y, x + w, top + 4, 6, 0, Gfx.STROKE);
                // the edge of the window is open below it
                Gfx.window(x + edge, top - 1, x + w - edge, top + (edge > 1 ? 4 : 1.2f), 0);
            } else {
                int ground = 0xD8000000 | Gfx.lerpColor(Gfx.WINDOW_BOTTOM, Gfx.WINDOW_TOP, a) & 0xFFFFFF;
                Gfx.round(x, y, x + w, top, 6, 0, ground, ground);
                Gfx.rim(x, y, x + w, top + (edge > 1 ? 1 : 0), 6, 0, Gfx.STROKE_SOFT);
            }
            String name = Gfx.clip(tab.title, w - 24, on, 7);
            float wide = Gfx.measure(on, 7, name) + 14, tx = x + (w - wide) / 2, cy = (y + top) / 2 + 1;
            tab.icon.draw(tx + 5, cy, 9.5f, on ? Gfx.ACCENT : color);
            Gfx.text(on, 7, name, tx + 14, cy - 3.5f, color);
            unread(tab, x + w - 12, y);
            Ui.hit(x, top - TAB, x + w, top, () -> {
                if (on) mascot.greet();
                open.accept(tab);
            });
        }
        mascot.move(active.ordinal(), from + active.ordinal() * (w + 3) + w / 2, top - TAB + 0.5f, x -> {
        }, x -> {
        });
        mascot.draw(2);
    }

    /** Number of new private messages on the chat tab. */
    static void unread(Tab tab, float x, float cy) {
        if (tab != Tab.CHAT || PrivateChats.unread() == 0) return;
        String n = String.valueOf(PrivateChats.unread());
        float w = Math.max(10, Gfx.measure(true, Gfx.SMALL, n) + 6);
        Gfx.pill(x, cy - 5, x + w, cy + 5, Gfx.ACCENT);
        Gfx.centered(true, Gfx.SMALL, n, x + w / 2, cy - 3, Gfx.ON_ACCENT);
    }
}
