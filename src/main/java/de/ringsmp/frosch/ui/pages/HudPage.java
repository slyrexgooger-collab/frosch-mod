package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.HudEditorScreen;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphics;

/** The info panel and the warnings about your own gear. */
public class HudPage extends Page {
    private static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    private static final int[] STEPS = {5, 10, 15, 20, 25, 30};

    @Override
    public int render(GuiGraphics g, int y) {
        FroschConfig c = FroschConfig.get();
        int half = half();
        int bw = (w() - 6) / 2;
        Ui.primary(g, x1, y, bw, 20, "Move HUD on screen", () -> mc().setScreen(new HudEditorScreen(s)));
        Ui.button(g, x1 + bw + 6, y, w() - bw - 6, 20, "Reset position", () -> {
            c.hudX = c.hudY = -1;
            FroschConfig.save();
        });
        y += 28;
        int yl = Ui.section(g, x1, y, half, "HUD panel");
        yl = Ui.toggle(g, x1, yl, half, "Show HUD", c.hudEnabled, v -> c.hudEnabled = v);
        yl = Ui.toggle(g, x1, yl, half, "FPS", c.hudFps, v -> c.hudFps = v);
        yl = Ui.toggle(g, x1, yl, half, "Coordinates", c.hudCoords, v -> c.hudCoords = v);
        yl = Ui.toggle(g, x1, yl, half, "Time", c.hudClock, v -> c.hudClock = v);
        yl = Ui.toggle(g, x1, yl, half, "Totem counter", c.hudTotems, v -> c.hudTotems = v);
        yl = Ui.toggle(g, x1, yl, half, "Armor", c.hudArmor, v -> c.hudArmor = v);
        yl = Ui.toggle(g, x1, yl, half, "Giveaway countdown", c.hudGiveaway, v -> c.hudGiveaway = v);
        yl = Ui.toggle(g, x1, yl, half, "Money this session", c.moneyHud, v -> c.moneyHud = v);
        if (c.hudX < 0) {
            yl = Ui.cycle(g, x1, yl, half, "Corner", CORNERS[Math.floorMod(c.hudCorner, 4)],
                    () -> c.hudCorner = (Math.floorMod(c.hudCorner, 4) + 1) % 4);
        }
        int rx = x1 + half + 8;
        int yr = Ui.section(g, rx, y, half, "Warnings (your own gear)");
        yr = Ui.toggle(g, rx, yr, half, "Armor almost broken", c.armorWarn, v -> c.armorWarn = v);
        yr = Ui.cycle(g, rx, yr, half, "Warn armor at", c.armorWarnPercent + " %",
                () -> c.armorWarnPercent = PageUtil.nextStep(STEPS, c.armorWarnPercent));
        yr = Ui.toggle(g, rx, yr, half, "Tool almost broken", c.toolWarn, v -> c.toolWarn = v);
        yr = Ui.cycle(g, rx, yr, half, "Warn tool at", c.toolWarnPercent + " %",
                () -> c.toolWarnPercent = PageUtil.nextStep(STEPS, c.toolWarnPercent));
        yr = Ui.toggle(g, rx, yr, half, "Warning sound", c.warnSound, v -> c.warnSound = v);
        yr = Ui.toggle(g, rx, yr, half, "Giveaway reminder", c.giveawayChatReminder, v -> c.giveawayChatReminder = v);
        return Math.max(yl, yr);
    }
}
