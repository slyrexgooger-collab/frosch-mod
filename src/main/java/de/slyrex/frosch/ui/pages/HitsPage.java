package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Crosshair;
import de.slyrex.frosch.feature.Hits;
import de.slyrex.frosch.hud.HitMark;
import de.slyrex.frosch.hud.Hud;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;

/** What the player sees and hears when a hit counts. */
public class HitsPage extends Page {
    private static final String[] KINDS = {"Hit", "Critical hit", "Kill"};

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int left = w() >= 440 ? 230 : 150, x = x1 + left + 10, w = x2 - x;
        int yl = preview(y, left);
        Ui.primary(x1, yl, left, 20, Icon.MOVE, "Move and resize", () -> mc().gui.setScreen(new HudEditorScreen(s)));
        yl = Gfx.wrapSmall("Only your own hits count here. The health of others is never shown.", x1 + 2, yl + 27, left - 4, Gfx.DIM);

        int yr = Ui.section(x, y, w, "Hit marker");
        yr = Ui.toggle(x, yr, w, "Mark at the crosshair", "White for a hit, gold for a critical hit, red for a kill", c.hitMarker, v -> c.hitMarker = v);
        yr = Ui.choice(x, yr, w, "Shape", HitMark.STYLES, c.hitMarkerStyle, v -> c.hitMarkerStyle = v);
        yr = Ui.color(x, yr, w, "Color", c.hitMarkerColor, HitMark.COLORS, v -> c.hitMarkerColor = v);
        yr = Ui.slider(x, yr, w, "Size", c.hitMarkerSize, 50, 200, 10, " %", v -> c.hitMarkerSize = v);
        yr = Ui.section(x, yr, w, "Sound");
        yr = Ui.choice(x, yr, w, "Hit sound", Hits.SOUNDS, c.hitSound, v -> {
            c.hitSound = v;
            Hits.play(v, 1);
        });
        if (c.hitSound > 0) {
            Ui.iconButton(x2 - 19, yr + 1, 18, Icon.PLAY, "Listen", () -> Hits.play(c.hitSound, 1));
            yr = Ui.slider(x, yr, w - 24, "Volume", c.hitSoundVolume, 5, 100, 5, " %", v -> c.hitSoundVolume = v);
        }
        yr = Ui.section(x, yr, w, "Combo and kills");
        yr = Ui.toggle(x, yr, w, "Combo counter", "Counts your hits in a row until somebody hits you", c.comboCounter, v -> c.comboCounter = v);
        yr = Ui.toggle(x, yr, w, "Kill banner", "Shows who you have beaten, and double kills", c.killBanner, v -> c.killBanner = v);
        return Math.max(yl, yr);
    }

    /** A small screen where all three marks play one after the other. */
    private int preview(int y, int w) {
        FroschConfig c = FroschConfig.get();
        int h = 150;
        float cx = x1 + w / 2f, cy = y + h * 0.62f, t = Anim.time() % 4.2f;
        int kind = (int) (t / 1.4f);
        Scene.draw(x1, y, x1 + w, y + h, 10, 1, true);
        Ui.clip(x1, y, x1 + w, y + h);
        if (c.killBanner) Hud.KILLS.showAt(cx - Hud.KILLS.width(true) * 0.45f, y + 9, 0.9f, true);
        Gfx.push();
        Gfx.zoom(1.5f, cx, cy);
        if (c.crosshairCustom) Crosshair.draw(cx, cy, c.crosshairStyle, 0);
        else {
            Gfx.fill(cx - 4, cy - 0.5f, cx + 4, cy + 0.5f, 0xE0FFFFFF);
            Gfx.fill(cx - 0.5f, cy - 4, cx + 0.5f, cy + 4, 0xE0FFFFFF);
        }
        if (c.hitMarker) HitMark.draw(cx, cy, kind, t % 1.4f - 0.2f);
        Gfx.pop();
        if (c.comboCounter) Hud.COMBO.showAt(cx + 34, cy - 18, 1, true);
        if (c.hitMarker) {
            float old = Gfx.fade(Anim.clamp(3 - Math.abs(t % 1.4f - 0.7f) * 4.4f));
            Gfx.pill(cx - 30, y + h - 19, cx + 30, y + h - 6, 0xA0000000);
            Gfx.smallCentered(KINDS[kind], cx, y + h - 15.5f, kind == Hits.KILL ? Gfx.RED : kind == Hits.CRIT ? Gfx.GOLD : 0xFFFFFFFF);
            Gfx.unfade(old);
        }
        Ui.unclip();
        Gfx.outline(x1, y, x1 + w, y + h, 10, Gfx.STROKE);
        return y + h + 8;
    }
}
