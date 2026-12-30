package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BeforeCoins;
import de.slyrex.frosch.config.HudSettings;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.cosmetic.Wardrobe;
import de.slyrex.frosch.feature.Secrets.Secret;
import de.slyrex.frosch.hud.HudPart;

import java.util.LinkedHashMap;

/** The design of a secret for the menu, the HUD and the phone at once. Everything can still be changed one by one afterwards. */
public final class SecretLook {
    /** The place of the color of the menu in the list of phone.Style. */
    private static final int TINT = 7;

    /** id: its scene and its wallpaper. cover and frame are places in the lists of phone.Style. buddy: the one that comes along, or "". */
    private record Look(String id, int cover, int frame, int box, int mascot, Designs.Preset design, String buddy) {
    }

    /** Seconds a found secret is celebrated. */
    private static final float PARTY = 3.4f;
    private static long party;
    private static Secret found;

    private SecretLook() {
    }

    private static Look look(Secret s) {
        return switch (s) {
            case COINS -> new Look("coins", 6, 7, HudPart.COINS, Mascot.COIN, Designs.COINS, "");
            case BANANAS -> new Look("bananas", 7, 7, HudPart.BANANAS, Mascot.BANANA, Designs.BANANAS, "");
            case SMOKE -> new Look("smoke", 8, 6, HudPart.SMOKE, Mascot.SMOKER, Designs.SMOKE, "smokefrog");
            case SHEEP -> new Look("sheep", 9, 2, HudPart.SHEEP, Mascot.SHEEP, Designs.SHEEP, "bluesheep");
        };
    }

    /** Only one of them can be on, so the other one has to be switched off before. */
    public static void set(Secret s, boolean on) {
        FroschConfig c = FroschConfig.get();
        if (on) on(c, s);
        else if (c.beforeCoins.saved) off(c, s);
        // the calculator and the HUD show it at once, not only when the menu opens
        Gfx.applyTheme();
    }

    private static void on(FroschConfig c, Secret secret) {
        BeforeCoins b = c.beforeCoins;
        PhoneSettings p = c.phone;
        Look look = look(secret);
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
            b.buddy = c.buddy;
        }
        Designs.use(look.design.design());
        HudSettings.Style s = new HudSettings.Style();
        s.box = look.box;
        s.opacity = HudPart.OPACITY[s.box];
        s.pixelFont = true;
        c.hud.style = s;
        c.hud.styles = new LinkedHashMap<>();
        c.home.scene = look.id;
        p.wallpaper = look.id;
        p.cover = look.cover;
        p.frame = look.frame;
        p.tint = TINT;
        if (!look.buddy.isEmpty()) Outfit.wear(Wardrobe.Slot.BUDDY, look.buddy);
    }

    /** What the player has changed in the meantime stays as it is. */
    private static void off(FroschConfig c, Secret secret) {
        BeforeCoins b = c.beforeCoins;
        PhoneSettings p = c.phone;
        Look look = look(secret);
        b.saved = false;
        if (Design.now().get(Design.Part.MASCOT) == look.mascot) Designs.use(Design.read(b.design));
        if (c.hud.style.box == look.box) {
            c.hud.style = b.hud;
            if (c.hud.styles.isEmpty()) c.hud.styles = b.parts;
        }
        if (c.home.scene.equals(look.id)) c.home.scene = b.scene;
        if (p.wallpaper.equals(look.id)) p.wallpaper = b.wallpaper;
        if (p.cover == look.cover) p.cover = b.cover;
        if (p.frame == look.frame) p.frame = b.frame;
        if (p.tint == TINT) p.tint = b.tint;
        if (!look.buddy.isEmpty() && c.buddy.equals(look.buddy)) Outfit.wear(Wardrobe.Slot.BUDDY, b.buddy);
    }

    // ---------- when a secret is found ----------

    public static void celebrate(Secret s) {
        party = Anim.now();
        found = s;
    }

    /** Coins, bananas or animals fall through a box for a few seconds after a secret was found. */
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
            switch (found) {
                case COINS -> Coin.draw(x, y, r, turn);
                case BANANAS -> Banana.draw(x, y, r * 1.3f, turn * 57);
                default -> Critter.draw(found == Secret.SHEEP, x, y, r * 1.2f, 25 * (float) Math.sin(turn));
            }
        }
    }
}
