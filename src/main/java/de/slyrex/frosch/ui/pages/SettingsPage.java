package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Frog;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Toasts;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.sounds.SoundEvents;

/** Theme, menu, HUD and starter packs. */
public class SettingsPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        y = colors(y) + 6;
        int half = half(), rx = x1 + half + 8;

        int yl = Ui.section(x1, y, half, "Menu");
        yl = Ui.toggle(x1, yl, half, "Animations", c.uiAnimations, v -> c.uiAnimations = v);
        yl = Ui.toggle(x1, yl, half, "Click sounds", c.uiSounds, v -> c.uiSounds = v);
        yl = Ui.toggle(x1, yl, half, "Notifications", "Small messages at the edge of the screen, e.g. when a timer rings", c.toasts, v -> {
            c.toasts = v;
            if (v) Toasts.show("Notifications on", "They look like this", null);
        });
        yl = Ui.toggle(x1, yl, half, "Frosch button in menus", "In the title screen and the pause menu", c.menuButton, v -> c.menuButton = v);
        Ui.button(x1, yl, half, 20, Icon.KEYBOARD, "Menu key: " + FroschClient.openKey().getTranslatedKeyMessage().getString(), () -> mc().gui.setScreen(new KeyBindsScreen(s, mc().options)));
        yl += 26;

        int yr = Ui.section(rx, y, half, "Streaming and HUD");
        yr = Ui.toggle(rx, yr, half, "Streamer mode", "Hides your coordinates, your places and the text of private messages", c.streamerMode, v -> c.streamerMode = v);
        Ui.button(rx, yr, half, 20, Icon.MOVE, "Move and resize the HUD", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        Ui.button(rx, yr + 24, half, 20, Icon.UNDO, "Put the HUD back", () -> {
            c.hudSpots.clear();
            FroschConfig.save();
            Ui.note("Back in place");
        });
        yr = Ui.toggle(rx, yr + 48, half, "Starter packs on first start", "Downloads the starter packs from Modrinth when the mod is new", c.starterAutoInstall, v -> c.starterAutoInstall = v);
        int missing = StarterPacks.PACKS.size() - StarterPacks.installedCount();
        if (StarterPacks.busy()) Ui.busyButton(rx, yr, half, 20, StarterPacks.activity(), StarterPacks.activityProgress());
        else if (missing > 0) Ui.button(rx, yr, half, 20, Icon.DOWNLOAD, "Install " + missing + " missing packs", StarterPacks::installAll);
        else Ui.button(rx, yr, half, 20, Icon.IMAGE, "Texture packs", () -> s.open(Module.PACKS));

        return about(Math.max(yl, yr + 26));
    }

    /** The theme colors as big drops. The menu changes its color right away. */
    private int colors(int y) {
        FroschConfig c = FroschConfig.get();
        int n = Gfx.ACCENTS.length, h = 44;
        Ui.card(x1, y, x2, y + h);
        float step = (w() - 16) / (float) n;
        for (int i = 0; i < n; i++) {
            int color = Gfx.ACCENTS[i];
            boolean on = color == (c.accent & 0xFFFFFF);
            float cx = x1 + 8 + step * (i + 0.5f), cy = y + 17;
            boolean hover = Ui.over(cx - step / 2, y, cx + step / 2, y + h);
            float r = Anim.spring(Anim.id("theme", i), on ? 10 : hover ? 9.5f : 7.5f, 420, 14);
            Gfx.glow(cx, cy, 22, 22, Gfx.alpha(0xFF000000 | color, 0.45f * Anim.on(Anim.id("themeGlow", i), hover || on)));
            Gfx.ellipse(cx, cy, r, r, 0xFF000000 | Gfx.mix(color, 0xFFFFFF, 0.25f), 0xFF000000 | Gfx.mix(color, 0x000000, 0.12f));
            float check = Anim.spring(Anim.id("themeCheck", i), on ? 1 : 0, 480, 15);
            if (check > 0.05f) Icon.CHECK.draw(cx, cy, 11 * check, Gfx.luminance(color) > 0.35f ? 0xFF08140D : 0xFFFFFFFF);
            Gfx.smallCentered(Gfx.clipSmall(Gfx.ACCENT_NAMES[i], step - 2), cx, y + 32, on ? Gfx.TEXT : Gfx.DIM);
            Ui.hit(cx - step / 2, y, cx + step / 2, y + h, () -> {
                c.accent = color;
                Gfx.applyTheme(color);
                FroschConfig.save();
            });
        }
        return y + h;
    }

    private int about(int y) {
        int h = 42;
        Ui.card(x1, y, x2, y + h);
        // the frog hops when it is clicked
        float hop = Math.max(0, Anim.spring(Anim.id("aboutHop"), 0, 260, 9));
        Frog.draw(x1 + 11, y + 11 - 0.6f * hop, 2);
        Ui.hitSilent(x1 + 6, y + 4, x1 + 40, y + h - 4, () -> {
            Anim.kick(Anim.id("aboutHop"), 190);
            Ui.sound(SoundEvents.FROG_AMBIENT, 1, 0.6f);
        });
        Gfx.bold("Frosch Mod " + FroschScreen.VERSION, x1 + 46, y + 10, Gfx.TEXT);
        Gfx.small("Made by Slyrex. Texture packs belong to their authors.", x1 + 46, y + 23, Gfx.MUTED);
        return y + h;
    }
}
