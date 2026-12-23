package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

/** Shows the player's movement keys and clicks per second on the screen. */
public class KeystrokesPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int left = w() >= 440 ? 170 : 130, h = 116, x = x1 + left + 10, w = x2 - x;
        Scene.draw(x1, y, x1 + left, y + h, 10, 1, false);
        Gfx.outline(x1, y, x1 + left, y + h, 10, Gfx.STROKE);
        float k = 1.2f;
        Hud.KEYS.showAt(x1 + (left - Hud.KEYS.width(true) * k) / 2, y + (h - Hud.KEYS.height(true) * k) / 2, k, true);
        int yr = Ui.toggle(x, y, w, "Clicks per second", "How often you clicked in the last second", c.keystrokesCps, v -> c.keystrokesCps = v);
        yr = Ui.toggle(x, yr, w, "Space bar", c.keystrokesSpace, v -> c.keystrokesSpace = v);
        Ui.primary(x, yr, w, 20, Icon.MOVE, "Move and resize", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        yr = Gfx.wrapSmall("Shows only your own keys and clicks, like on a stream. It never presses anything for you.", x + 2, yr + 29, w - 4, Gfx.DIM);
        return Math.max(y + h, yr);
    }
}
