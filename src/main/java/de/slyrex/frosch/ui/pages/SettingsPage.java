package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.ui.SecretLook;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ThemeSettings;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Pal;
import de.slyrex.frosch.ui.Toasts;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** Menu key, privacy, notifications, HUD and starter packs. How the menu looks is on the page "Design". */
public class SettingsPage extends Page {
    private static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    private final TextField code = new TextField("Your code", 40).icon(Icon.KEY).enter(this::unlock);

    @Override
    public int render(int y) {
        int half = half(), rx = x1 + half + 8;
        int left = notifications(x1, menu(x1, y, half) + 6, half), right = codes(rx, packs(rx, hud(rx, y, half) + 6, half) + 6, half);
        return about(Math.max(left, right) + 4);
    }

    /** The field for secret codes, and a switch for every secret that was found. */
    private int codes(int x, int y, int w) {
        y = Ui.section(x, y, w, "Enter a code");
        code.draw(x, y, w - 56);
        Ui.primary(x + w - 50, y, 50, 18, "Open", this::unlock);
        y += 22;
        List<Secrets.Secret> found = Secrets.found();
        if (found.isEmpty()) {
            Gfx.small(Gfx.clipSmall("Some codes open secret things", w), x + 1, y + 1, Gfx.MUTED);
            return y + 11;
        }
        for (Secrets.Secret s : found) y = Ui.toggle(x, y, w, s.title, s.about, Secrets.on(s), v -> Secrets.set(s, v));
        return y;
    }

    private void unlock() {
        if (code.isEmpty()) return;
        Secrets.Secret found = Secrets.enter(code.get());
        if (found == null) {
            Ui.note("This code opens nothing");
            Ui.sound(SoundEvents.VILLAGER_NO, 1, 0.5f);
            return;
        }
        code.clear();
        Ui.focus(null);
        SecretLook.celebrate(found);
        Toasts.show("Secret found: " + found.title, found.about, null);
        Ui.sound(SoundEvents.PLAYER_LEVELUP, 1.2f, 0.6f);
    }

    private int menu(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x, y, w, "Menu");
        y = Ui.toggle(x, y, w, "Click sounds", "The kind of sound is on the page Design", c.uiSounds, v -> c.uiSounds = v);
        y = Ui.toggle(x, y, w, "Frosch button in menus", "In the title screen and the pause menu", c.menuButton, v -> c.menuButton = v);
        Ui.button(x, y, w, 20, Icon.KEYBOARD, "Menu key: " + FroschClient.openKey().getTranslatedKeyMessage().getString(), () -> mc().gui.setScreen(new KeyBindsScreen(s, mc().options)));
        Ui.button(x, y + 24, w, 20, Icon.PALETTE, "Colors and shapes of the menu", () -> s.open(Module.DESIGN));
        return y + 48;
    }

    private int notifications(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        ThemeSettings t = c.theme;
        y = Ui.section(x, y, w, "Notifications");
        y = Ui.toggle(x, y, w, "Show notifications", "Small messages at the edge of the screen, e.g. when a timer rings", c.toasts, v -> c.toasts = v);
        if (!c.toasts) return y;
        y = Ui.choice(x, y, w, "Place", CORNERS, t.toastCorner, v -> {
            t.toastCorner = v;
            example();
        });
        y = Ui.slider(x, y, w, "Size of notifications", t.toastSize, 80, 140, 10, " %", v -> t.toastSize = v);
        y = Ui.slider(x, y, w, "Time on the screen", t.toastSeconds, 2, 12, 1, " s", v -> t.toastSeconds = v);
        Ui.button(x, y, w, 20, Icon.BELL, "Show one", SettingsPage::example);
        return y + 24;
    }

    private static void example() {
        Toasts.show("Notification", "They look like this", null);
    }

    private int hud(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x, y, w, "Streaming and HUD");
        y = Ui.toggle(x, y, w, "Streamer mode", "Hides your coordinates, your places and the text of private messages", c.streamerMode, v -> c.streamerMode = v);
        Ui.button(x, y, w, 20, Icon.MOVE, "Move and resize the HUD", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        Ui.button(x, y + 24, w, 20, Icon.UNDO, "Put the HUD back", () -> {
            c.hudSpots.clear();
            FroschConfig.save();
            Ui.note("Back in place");
        });
        return y + 48;
    }

    private int packs(int x, int y, int w) {
        FroschConfig c = FroschConfig.get();
        y = Ui.section(x, y, w, "Texture packs");
        y = Ui.toggle(x, y, w, "Starter packs on first start", "Downloads the starter packs from Modrinth when the mod is new", c.starterAutoInstall, v -> c.starterAutoInstall = v);
        int missing = StarterPacks.missing();
        if (StarterPacks.busy()) Ui.busyButton(x, y, w, 20, StarterPacks.activity(), StarterPacks.activityProgress());
        else if (missing > 0) Ui.button(x, y, w, 20, Icon.DOWNLOAD, "Get " + missing + " starter packs", StarterPacks::installAll);
        else Ui.button(x, y, w, 20, Icon.IMAGE, "Texture packs", () -> s.open(Module.PACKS));
        return y + 24;
    }

    /** The small moving picture on the card of this page. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        for (int i = 0; i < 3; i++) Ui.switchAt(Anim.id("generalCard", i), cx - 11, cy - 25 + i * 19, (int) (t * 0.7f + i * 1.3f) % 3 != 0);
    }

    private int about(int y) {
        int h = 42;
        Ui.card(x1, y, x2, y + h);
        // the buddy hops when it is clicked
        float hop = Math.max(0, Anim.spring(Anim.id("aboutHop"), 0, 260, 9));
        Pal.draw(x1 + 11, y + 11 - 0.6f * hop, 2);
        Ui.hitSilent(x1 + 6, y + 4, x1 + 40, y + h - 4, () -> {
            Anim.kick(Anim.id("aboutHop"), 190);
            Ui.sound(SoundEvents.FROG_AMBIENT, 1, 0.6f);
        });
        Gfx.bold("Frosch Mod " + FroschScreen.VERSION, x1 + 46, y + 10, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall("Made by Slyrex. Texture packs belong to their authors.", w() - 56), x1 + 46, y + 23, Gfx.MUTED);
        return y + h;
    }
}
