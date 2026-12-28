package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BeforeCoins;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.hud.HudPart;

import java.util.LinkedHashMap;

/** The design of the coins for the menu, the HUD and the phone at once. Everything can still be changed one by one afterwards. */
public final class CoinLook {
    private static final String ID = "coins";
    /** Places in the lists of phone.Style: the cover with the coin, the golden frame, and the color of the menu. */
    private static final int COVER = 6, FRAME = 7, TINT = 7;

    private CoinLook() {
    }

    public static void set(boolean on) {
        FroschConfig c = FroschConfig.get();
        if (on) on(c);
        else if (c.beforeCoins.saved) off(c);
    }

    private static void on(FroschConfig c) {
        BeforeCoins b = c.beforeCoins;
        PhoneSettings p = c.phone;
        if (!b.saved) {
            b.saved = true;
            b.design = Design.now().json();
            b.hud = c.hud.style;
            b.parts = c.hud.styles;
            b.scene = c.home.scene;
            b.wallpaper = p.wallpaper;
            b.cover = p.cover;
            b.frame = p.frame;
            b.tint = p.tint;
        }
        Designs.use(Designs.COINS.design());
        HudSettings.Style s = new HudSettings.Style();
        s.box = HudPart.COINS;
        s.opacity = HudPart.OPACITY[HudPart.COINS];
        s.pixelFont = true;
        c.hud.style = s;
        c.hud.styles = new LinkedHashMap<>();
        c.home.scene = ID;
        p.wallpaper = ID;
        p.cover = COVER;
        p.frame = FRAME;
        p.tint = TINT;
    }

    /** What the player has changed in the meantime stays as it is. */
    private static void off(FroschConfig c) {
        BeforeCoins b = c.beforeCoins;
        PhoneSettings p = c.phone;
        b.saved = false;
        if (Design.now().get(Design.Part.MASCOT) == Mascot.COIN) Designs.use(Design.read(b.design));
        if (c.hud.style.box == HudPart.COINS) {
            c.hud.style = b.hud;
            if (c.hud.styles.isEmpty()) c.hud.styles = b.parts;
        }
        if (c.home.scene.equals(ID)) c.home.scene = b.scene;
        if (p.wallpaper.equals(ID)) p.wallpaper = b.wallpaper;
        if (p.cover == COVER) p.cover = b.cover;
        if (p.frame == FRAME) p.frame = b.frame;
        if (p.tint == TINT) p.tint = b.tint;
    }
}
