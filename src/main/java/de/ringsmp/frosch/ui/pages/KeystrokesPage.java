package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Keystrokes;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.HudEditorScreen;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shows your movement keys and clicks per second on screen. */
public class KeystrokesPage extends Page {
    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int pw = 120;
        int ph = Math.max(Keystrokes.height() + 30, 100);
        Gfx.round(g, x1, y, x1 + pw, y + ph, 9, 0x30000000);
        Gfx.outline(g, x1, y, x1 + pw, y + ph, 9, Gfx.STROKE_SOFT);
        Gfx.smallBold(g, "LIVE PREVIEW", x1 + 8, y + 7, Gfx.MUTED);
        Keystrokes.draw(g, x1 + pw / 2 - Keystrokes.width() / 2, y + 20);

        int x = x1 + pw + 10, w = x2 - x;
        int yy = Ui.toggle(g, x, y, w, "Show keystrokes", c.keystrokes, v -> c.keystrokes = v);
        yy = Ui.toggle(g, x, yy, w, "Clicks per second (CPS)", c.keystrokesCps, v -> c.keystrokesCps = v);
        yy = Ui.toggle(g, x, yy, w, "Space bar", c.keystrokesSpace, v -> c.keystrokesSpace = v);
        int bw = (w - 6) / 2;
        Ui.primary(g, x, yy, bw, 20, "Move on screen", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        Ui.button(g, x + bw + 6, yy, w - bw - 6, 20, "Reset position", () -> {
            c.keysX = c.keysY = -1;
            FroschConfig.save();
        });
        yy += 28;
        yy = Gfx.wrap(g, "Shows only your own keys and clicks, like a stream overlay. It never presses or clicks anything for you.",
                x + 2, yy, w - 4, Gfx.DIM);
        return Math.max(y + ph + 4, yy);
    }
}
