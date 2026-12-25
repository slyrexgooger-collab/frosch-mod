package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.PrivateChats;

import java.util.List;

/** Overview of a tab: one card per page, with a small moving picture of what the page does. */
final class CategoryPage extends Page {
    private static final int SPACE = 8, TEXT = 31;
    private final Tab tab;
    private final long opened = Anim.now();

    CategoryPage(Tab tab) {
        this.tab = tab;
    }

    @Override
    public int render(int y) {
        List<Module> mods = Module.of(tab);
        int cols = w() >= 480 ? 3 : 2, rows = (mods.size() + cols - 1) / cols;
        // the first card is wide enough to leave no hole at the end
        int wide = rows * cols - mods.size();
        // the cards fill the window, so there is nothing to scroll when it is big enough
        int h = Math.max(72, Math.min(132, (bottom - y - 4 - SPACE * (rows - 1)) / rows));
        float cw = (w() - SPACE * (cols - 1)) / (float) cols;
        for (int i = 0; i < mods.size(); i++) {
            int at = i == 0 ? 0 : i + wide;
            float x = x1 + at % cols * (cw + SPACE), width = i == 0 ? cw + wide * (cw + SPACE) : cw;
            int cy = y + at / cols * (h + SPACE);
            // the cards come up one after the other
            float t = FroschConfig.get().uiAnimations ? Anim.back(((Anim.now() - opened) / 1e6f * Anim.speed() - i * 32) / 320f) : 1;
            if (t <= 0 || !Ui.visible(cy, cy + h)) continue;
            float old = Gfx.fade(t);
            Gfx.push();
            Gfx.zoom(0.9f + 0.1f * t, x + width / 2, cy + h / 2f);
            card(mods.get(i), x, cy, width, h);
            Gfx.pop();
            Gfx.unfade(old);
        }
        return y + rows * (h + SPACE) - SPACE;
    }

    private void card(Module m, float x, int y, float w, int h) {
        FroschConfig c = FroschConfig.get();
        boolean on = m.main != null && m.main.get(c);
        long id = Anim.id("card" + m.name());
        float a = Ui.surface(id, x, y, x + w, y + h, 10, false), lift = Anim.spring(id + 7, a > 0.5f ? 1 : 0, 220, 18);
        Previews.draw(m, x + 4, y + 4, x + w - 4, y + h - TEXT, lift);

        float ty = y + h - TEXT + 6, room = w - 20 - (m.main != null ? 28 : 0);
        Gfx.bold(Gfx.clipBold(m.title, room), x + 10, ty, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(m.sub, room), x + 10, ty + 11.5f, Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, 0.4f * a));
        if (Gfx.smallWidth(m.sub) > room) Ui.tip(x, y + h - TEXT, x + w, y + h, m.sub);
        Ui.hit(x, y, x + w, y + h, () -> s.openFrom(m, x, y, x + w, y + h));
        if (m.main != null) {
            int sy = y + h - TEXT + 9;
            Ui.switchAt(id + 3, x + w - 31, sy, on);
            Ui.tip(x + w - 36, sy - 5, x + w - 2, sy + 17, on ? "Turn off" : "Turn on");
            Ui.hit(x + w - 36, sy - 5, x + w - 2, sy + 17, () -> m.main.set(c, !on));
        }
        badge(m, x + w - 9, y + 9);
    }

    private static void badge(Module m, float right, float y) {
        String text = m == Module.MESSAGES && PrivateChats.unread() > 0 ? String.valueOf(PrivateChats.unread())
                : m.fresh() ? "New" : null;
        if (text == null) return;
        float w = Gfx.measure(true, Gfx.SMALL, text) + 9;
        Gfx.pill(right - w, y, right, y + 11, Gfx.ACCENT);
        Gfx.centered(true, Gfx.SMALL, text, right - w / 2, y + 2.5f, Gfx.ON_ACCENT);
    }
}
