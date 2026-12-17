package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.StarterPacks;
import de.ringsmp.frosch.ui.FroschScreen;
import de.ringsmp.frosch.ui.FroschTheme;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.HudEditorScreen;
import de.ringsmp.frosch.ui.Module;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Toasts;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

/** Theme, menu sounds and animations, starter packs. */
public class SettingsPage extends Page {
    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int half = half();
        int rx = x1 + half + 8;

        int yl = Ui.section(g, x1, y, half, "Theme");
        String accentName = "Custom";
        for (int i = 0; i < Gfx.ACCENTS.length; i++) if (Gfx.ACCENTS[i] == (c.accent & 0xFFFFFF)) accentName = Gfx.ACCENT_NAMES[i];
        yl = Ui.swatches(g, x1, yl, half, accentName, c.accent, Gfx.ACCENTS, v -> {
            if ((v & 0xFFFFFF) == (c.accent & 0xFFFFFF)) return;
            c.accent = v & 0xFFFFFF;
            Gfx.applyTheme(c.accent);
            s.reload();
        });
        yl = Ui.toggle(g, x1, yl, half, "Animations", c.uiAnimations, v -> c.uiAnimations = v);
        yl = Ui.toggle(g, x1, yl, half, "Click sounds", c.uiSounds, v -> c.uiSounds = v);
        yl = Ui.toggle(g, x1, yl, half, "Notifications", c.toasts, v -> {
            c.toasts = v;
            if (v) Toasts.show("Notifications on", "Ribbit!", null);
        });
        yl = Ui.toggle(g, x1, yl, half, "Frosch button in menus", c.menuButton, v -> c.menuButton = v);

        int yr = Ui.section(g, rx, y, half, "Menu & HUD");
        String key = FroschClient.openKey() == null ? "?" : FroschClient.openKey().getTranslatedKeyMessage().getString();
        Ui.button(g, rx, yr, half, 20, "Menu key: " + key + " · change", () -> mc().gui.setScreen(new KeyBindsScreen(s, mc().options)));
        yr += 24;
        Ui.button(g, rx, yr, half, 20, "Move HUD and keystrokes", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        yr += 24;
        Ui.button(g, rx, yr, half, 20, "Reset HUD positions", () -> {
            c.hudX = c.hudY = c.keysX = c.keysY = -1;
            FroschConfig.save();
            Toasts.show("HUD positions reset", "", null);
        });
        yr += 26;
        yr = Ui.section(g, rx, yr, half, "Starter packs");
        yr = Ui.toggle(g, rx, yr, half, "Download on first start", c.starterAutoInstall, v -> c.starterAutoInstall = v);
        int missing = StarterPacks.PACKS.size() - StarterPacks.installedCount();
        if (StarterPacks.busy()) Ui.busyButton(g, rx, yr, half, 20, StarterPacks.activity(), StarterPacks.activityProgress());
        else if (missing > 0) Ui.button(g, rx, yr, half, 20, "Install " + missing + " missing packs", StarterPacks::installAll);
        else Ui.button(g, rx, yr, half, 20, "All starter packs installed ›", () -> s.open(Module.PACKS));
        yr += 24;

        y = Math.max(yl, yr) + 6;
        y = Ui.section(g, x1, y, w(), "About");
        int h = 46;
        Ui.card(g, x1, y, x2, y + h);
        FroschTheme.frog(g, x1 + 10, y + 13, 2);
        Gfx.bold(g, "Frosch Mod " + FroschScreen.VERSION + " for RingSmp", x1 + 42, y + 9, Gfx.TEXT);
        Gfx.small(g, "made by ", x1 + 42, y + 22, Gfx.MUTED);
        Gfx.smallBold(g, "Slyrex", x1 + 42 + Gfx.smallWidth("made by "), y + 22, Gfx.ACCENT);
        Gfx.small(g, Gfx.clipSmall("Rule-safe: no macros, no radar, no x-ray. Packs belong to their authors.", w() - 56), x1 + 42, y + 32, Gfx.DIM);
        return y + h;
    }
}
