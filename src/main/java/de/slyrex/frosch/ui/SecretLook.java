package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BeforeCoins;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.feature.Secrets.Secret;
import de.slyrex.frosch.hud.HudPart;

import java.util.LinkedHashMap;

/** The design of a secret for the menu, the HUD and the phone at once. Everything can still be changed one by one afterwards. */
public final class SecretLook {
    /** Places in the lists of phone.Style that both secrets use: the golden frame, and the color of the menu. */
    private static final int FRAME = 7, TINT = 7;
    /** Seconds a found secret is celebrated. */
    private static final float PARTY = 3.4f;
    private static long party;
    private static Secret found;

    private SecretLook() {
    }

    /** The id of its scene and its wallpaper. */
    private static String id(Secret s) {
        return s == Secret.COINS ? "coins" : "bananas";
    }

    /** Place in the covers of phone.Style. */
    private static int cover(Secret s) {
        return s == Secret.COINS ? 6 : 7;
    }

    private static int box(Secret s) {
        return s == Secret.COINS ? HudPart.COINS : HudPart.BANANAS;
    }

    private static int mascot(Secret s) {
        return s == Secret.COINS ? Mascot.COIN : Mascot.BANANA;
    }

    /** Only one of them can be on, so the other one has to be switched off before. */
    public static void set(Secret s, boolean on) {
        FroschConfig c = FroschConfig.get();
        if (on) on(c, s);
        else if (c.beforeCoins.saved) off(c, s);
    }

    private static void on(FroschConfig c, Secret secret) {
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
        Designs.use((secret == Secret.COINS ? Designs.COINS : Designs.BANANAS).design());
        HudSettings.Style s = new HudSettings.Style();
        s.box = box(secret);
        s.opacity = HudPart.OPACITY[s.box];
        s.pixelFont = true;
        c.hud.style = s;
        c.hud.styles = new LinkedHashMap<>();
        c.home.scene = id(secret);
        p.wallpaper = id(secret);
        p.cover = cover(secret);
        p.frame = FRAME;
        p.tint = TINT;
    }

    /** What the player has changed in the meantime stays as it is. */
    private static void off(FroschConfig c, Secret secret) {
        BeforeCoins b = c.beforeCoins;
        PhoneSettings p = c.phone;
        b.saved = false;
        if (Design.now().get(Design.Part.MASCOT) == mascot(secret)) Designs.use(Design.read(b.design));
        if (c.hud.style.box == box(secret)) {
            c.hud.style = b.hud;
            if (c.hud.styles.isEmpty()) c.hud.styles = b.parts;
        }
        if (c.home.scene.equals(id(secret))) c.home.scene = b.scene;
        if (p.wallpaper.equals(id(secret))) p.wallpaper = b.wallpaper;
        if (p.cover == cover(secret)) p.cover = b.cover;
        if (p.frame == FRAME) p.frame = b.frame;
        if (p.tint == TINT) p.tint = b.tint;
    }

    // ---------- when a secret is found ----------

    public static void celebrate(Secret s) {
        party = Anim.now();
        found = s;
    }

    /** Coins or bananas fall through a box for a few seconds after a secret was found. */
    public static void party(float x1, float y1, float x2, float y2) {
        float t = (Anim.now() - party) / 1e9f;
        if (party == 0 || t > PARTY) return;
        float w = x2 - x1, h = y2 - y1;
        int n = Math.round(Math.min(60, 14 + w / 9));
        for (int i = 0; i < n; i++) {
            float at = t - (i * 0.37f) % 1.3f, r = 5 + i % 4 * 2;
            if (at <= 0) continue;
            float x = x1 + w * ((i * 0.618f) % 1), y = y1 - r + h * (0.35f * at + 0.55f * at * at) * (0.8f + 0.4f * ((i * 0.31f) % 1)), turn = t * (3 + i % 4) + i;
            if (y >= y2 + r) continue;
            if (found == Secret.COINS) Coin.draw(x, y, r, turn);
            else Banana.draw(x, y, r * 1.3f, turn * 57);
        }
    }
}
