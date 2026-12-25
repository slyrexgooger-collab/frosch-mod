package de.slyrex.frosch.ui.pages;

import com.mojang.blaze3d.platform.Window;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.hud.Layouts;
import de.slyrex.frosch.ui.Boxes;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.HudRows;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.Locale;

/** The HUD: a small picture of the whole screen, and next to it layouts, the list of parts, the style and the warnings. */
public class HudPage extends Page {
    private static final String[] TABS = {"Layouts", "Parts", "Info panel", "Style", "Warnings"};
    private static final int PARTS = 1;
    private static int tab;

    private final Scroll list = new Scroll();
    private final TextField search = new TextField("Search a part", 30).icon(Icon.SEARCH);
    /** The part under the mouse in the list; it lights up in the picture. */
    private HudPart lit;

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        Window window = mc().getWindow();
        int sw = window.getGuiScaledWidth(), sh = window.getGuiScaledHeight();
        int left = Math.max(110, Math.min(half(), Math.round((bottom - y - 74) * sw / (float) sh))), h = Math.round(left * sh / (float) sw);
        screen(y, left, h, sw, sh);
        int at = y + h + 6, wide = Layouts.canUndo() ? left - 24 : left;
        Ui.primary(x1, at, wide, 20, Icon.MOVE, "Open the editor", () -> edit(null));
        if (Layouts.canUndo()) Ui.iconButton(x1 + left - 20, at, 20, Icon.UNDO, "Back to the HUD before the last layout", Layouts::undo);
        long n = Hud.PARTS.stream().filter(HudPart::on).count();
        Gfx.wrapSmall(n + (n == 1 ? " part is" : " parts are") + " on your HUD. In the editor you can drag them around, resize them and give them another style.", x1 + 2, at + 27, left - 4, Gfx.DIM);

        int x = x1 + left + 10, w = x2 - x - 4, top = Ui.tabs("hudPageTabs", x, y, w, TABS, tab, i -> {
            tab = i;
            list.top();
        });
        if (tab == PARTS) {
            search.draw(x, top, w);
            top += 23;
        }
        lit = null;
        int start = list.begin(x, top, x + w, bottom);
        list.end(start, switch (tab) {
            case PARTS -> parts(x, start, w);
            case 2 -> Hud.INFO.options(x, start, w);
            case 3 -> HudRows.style(x, start, w, FroschConfig.get().hud.style);
            case 4 -> warnings(x, start, w);
            default -> HudRows.layouts(x, start, w, w >= 270 ? 3 : 2);
        });
        return bottom;
    }

    private int parts(int x, int y, int w) {
        String wish = search.trimmed().toLowerCase(Locale.ROOT);
        int start = y;
        for (HudPart.Group g : HudPart.Group.values()) {
            boolean titled = false;
            for (HudPart p : Hud.PARTS) {
                if (p.group != g || !(p.title + " " + p.about).toLowerCase(Locale.ROOT).contains(wish)) continue;
                if (!titled) y = Ui.section(x, y, w, g.title);
                titled = true;
                HudRows.part(x, y, w, p, () -> edit(p));
                if (Ui.over(x, y, x + w, y + HudRows.LINE)) lit = p;
                y += HudRows.LINE;
            }
            if (titled) y += 4;
        }
        return y == start ? Ui.empty(x, y + 10, w, Icon.SEARCH, "No part with this name") : y;
    }

    private static int warnings(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x, y, w, "Your own gear");
        y = Ui.toggle(x, y, w, "Armor almost broken", c.armorWarn, v -> c.armorWarn = v);
        y = Ui.slider(x, y, w, "Warn at", c.armorWarnPercent, 5, 50, 5, " %", v -> c.armorWarnPercent = v) + 4;
        y = Ui.toggle(x, y, w, "Tool almost broken", c.toolWarn, v -> c.toolWarn = v);
        y = Ui.slider(x, y, w, "Warn from", c.toolWarnPercent, 5, 50, 5, " %", v -> c.toolWarnPercent = v) + 4;
        return Ui.toggle(x, y, w, "Warning sound", c.warnSound, v -> c.warnSound = v);
    }

    /** The whole game screen in small, with every part where it really is. */
    private void screen(int y, int w, int h, int sw, int sh) {
        float k = w / (float) sw, cx = x1 + w / 2f, cy = y + h / 2f;
        Scene.draw(x1, y, x1 + w, y + h, 6, 1, true);
        Gfx.fill(cx - 3, cy - 0.4f, cx + 3, cy + 0.4f, 0xB0FFFFFF);
        Gfx.fill(cx - 0.4f, cy - 3, cx + 0.4f, cy + 3, 0xB0FFFFFF);
        Boxes.fill(cx - 91 * k, y + h - 23 * k, cx + 91 * k, y + h - k, 1, 0x80000000);
        for (HudPart p : Hud.order()) {
            if (!p.on() && p != lit) continue;
            float[] at = p.place(sw, sh, true);
            float px = x1 + at[0] * k, py = y + at[1] * k;
            float old = Gfx.fade(p.on() ? 1 : 0.5f);
            p.showAt(px, py, p.size() * k, true);
            Gfx.unfade(old);
            if (p == lit) Gfx.outline(px - 2, py - 2, px + at[2] * k + 2, py + at[3] * k + 2, 3, 1, Gfx.ACCENT);
        }
        Gfx.outline(x1, y, x1 + w, y + h, 6, Gfx.STROKE);
        Ui.hit(x1, y, x1 + w, y + h, () -> edit(null));
    }

    private void edit(HudPart p) {
        mc().gui.setScreen(new HudEditorScreen(s, p));
    }
}
