package de.slyrex.frosch.ui.pages;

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
        int left = w() >= 440 ? 210 : 130, h = 160, x = x1 + left + 10;
        Scene.draw(x1, y, x1 + left, y + h, 10, 1, false);
        Gfx.outline(x1, y, x1 + left, y + h, 10, Gfx.STROKE);
        float[] size = Hud.KEYS.extent(true);
        float k = Math.min(1.6f, Math.min((left - 30) / size[0], (h - 26) / size[1]));
        Hud.KEYS.showAt(x1 + (left - size[0] * k) / 2, y + (h - size[1] * k) / 2, k, true);
        Ui.primary(x1, y + h + 6, left, 20, Icon.MOVE, "Move and resize", () -> mc().gui.setScreen(new HudEditorScreen(s, Hud.KEYS)));
        int end = Gfx.wrapSmall("Shows only your own keys and clicks, like on a stream. It never presses anything for you.", x1 + 2, y + h + 34, left - 4, Gfx.DIM);
        return Math.max(end, Hud.KEYS.options(x, y, x2 - x));
    }
}
