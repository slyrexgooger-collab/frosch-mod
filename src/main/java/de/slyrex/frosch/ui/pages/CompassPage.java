package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

/** The compass at the top of the screen. */
public class CompassPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int h = 74;
        Scene.draw(x1, y, x2, y + h, 10, 1, false);
        float cw = Hud.COMPASS.width(true), k = Math.min(1.35f, (w() - 24) / cw);
        Hud.COMPASS.showAt(x1 + (w() - cw * k) / 2, y + 12, k, true);
        Gfx.outline(x1, y, x2, y + h, 10, Gfx.STROKE);
        y += h + 8;
        int half = half(), rx = x1 + half + 8;
        int yl = Ui.toggle(x1, y, half, "Direction in degrees", c.compassDegrees, v -> c.compassDegrees = v);
        yl = Ui.toggle(x1, yl, half, "Your places", "Dots for the places you saved. Look at one to see how far away it is.", c.compassPlaces, v -> c.compassPlaces = v);
        yl = Ui.toggle(x1, yl, half, "Coordinates", c.compassCoords, v -> c.compassCoords = v);
        int yr = Ui.slider(rx, y, half, "Width", c.compassWidth, 120, 340, 10, "", v -> c.compassWidth = v);
        Ui.primary(rx, yr, half, 20, Icon.MOVE, "Move and resize", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        Ui.button(rx, yr + 24, half, 20, Icon.PLACE, "Places", () -> s.open(Module.PLACES));
        return Gfx.wrapSmall("The compass only shows directions and your own places, never other players.", x1 + 2, Math.max(yl, yr + 48) + 2, w() - 4, Gfx.DIM);
    }
}
