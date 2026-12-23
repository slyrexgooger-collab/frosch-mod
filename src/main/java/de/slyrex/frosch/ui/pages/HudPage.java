package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.hud.HudPart;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

/** What the HUD shows, with a small picture of the screen, and warnings about the player's own gear. */
public class HudPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int half = half(), rx = x1 + half + 8;
        int yl = screen(y, half) + 8;
        yl = Ui.section(x1, yl, half, "More on the screen");
        yl = Ui.toggle(x1, yl, half, "Potion effects", "Your effects with the time that is left", c.hudEffects, v -> c.hudEffects = v);
        yl = Ui.toggle(x1, yl, half, "Timers", "Timers you started under Tools", c.hudTimers, v -> c.hudTimers = v);
        yl = Ui.toggle(x1, yl, half, "To-dos", "Your open tasks from Tools", c.hudTodos, v -> c.hudTodos = v);

        int yr = Ui.section(rx, y, half, "Info panel");
        yr = Ui.toggle(rx, yr, half, "FPS", c.hudFps, v -> c.hudFps = v);
        yr = Ui.toggle(rx, yr, half, "Ping", c.hudPing, v -> c.hudPing = v);
        yr = Ui.toggle(rx, yr, half, "Coordinates", c.hudCoords, v -> c.hudCoords = v);
        yr = Ui.toggle(rx, yr, half, "Clock", c.hudClock, v -> c.hudClock = v);
        yr = Ui.toggle(rx, yr, half, "Time played", "How long you have been on this server", c.hudSession, v -> c.hudSession = v);
        yr = Ui.toggle(rx, yr, half, "Totems", "Totems you carry, and how many of yours popped", c.hudTotems, v -> c.hudTotems = v);
        yr = Ui.toggle(rx, yr, half, "Armor", c.hudArmor, v -> c.hudArmor = v);
        yr = Ui.toggle(rx, yr, half, "Fight kit", "What is missing from the kit you picked", c.kitHud, v -> c.kitHud = v);

        y = Math.max(yl, yr) + 4;
        y = Ui.section(x1, y, w(), "Warnings about your own gear");
        int a = Ui.toggle(x1, y, half, "Armor almost broken", c.armorWarn, v -> c.armorWarn = v);
        Ui.toggle(rx, y, half, "Tool almost broken", c.toolWarn, v -> c.toolWarn = v);
        int b = Ui.slider(x1, a, half, "Warn at", c.armorWarnPercent, 5, 50, 5, " %", v -> c.armorWarnPercent = v);
        Ui.slider(rx, a, half, "Warn at", c.toolWarnPercent, 5, 50, 5, " %", v -> c.toolWarnPercent = v);
        return Ui.toggle(x1, b, half, "Warning sound", c.warnSound, v -> c.warnSound = v);
    }

    /** The whole game screen in small, with every part where it really is. */
    private int screen(int y, int w) {
        var window = mc().getWindow();
        int sw = window.getGuiScaledWidth(), sh = window.getGuiScaledHeight();
        float k = w / (float) sw;
        int h = Math.round(sh * k);
        Scene.draw(x1, y, x1 + w, y + h, 6, 1, true);
        Gfx.fill(x1 + w / 2f - 3, y + h / 2f - 0.4f, x1 + w / 2f + 3, y + h / 2f + 0.4f, 0xB0FFFFFF);
        Gfx.fill(x1 + w / 2f - 0.4f, y + h / 2f - 3, x1 + w / 2f + 0.4f, y + h / 2f + 3, 0xB0FFFFFF);
        Gfx.round(x1 + w / 2f - 91 * k, y + h - 23 * k, x1 + w / 2f + 91 * k, y + h - k, 1, 0x80000000);
        Gfx.push();
        Gfx.move(x1, y);
        Gfx.zoom(k, 0, 0);
        for (HudPart p : Hud.PARTS) if (p.on()) p.show(sw, sh, true);
        Gfx.pop();
        Gfx.outline(x1, y, x1 + w, y + h, 6, Gfx.STROKE);
        Ui.hit(x1, y, x1 + w, y + h, this::edit);
        Ui.primary(x1, y + h + 5, w, 18, Icon.MOVE, "Move and resize", this::edit);
        return y + h + 23;
    }

    private void edit() {
        mc().gui.setScreen(new HudEditorScreen(s));
    }
}
