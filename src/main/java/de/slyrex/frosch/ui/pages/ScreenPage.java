package de.slyrex.frosch.ui.pages;

import com.mojang.blaze3d.platform.Window;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ScreenSettings;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.feature.ScreenEffects;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.GalleryArt;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.ScreenArt;
import de.slyrex.frosch.ui.Ui;

/** Color tint, film look, frame and decoration over the whole game picture, with a preview on a picture of the player. */
public class ScreenPage extends Page {
    private static final int[] GLASS = {0xFFA030, 0xFF6050, 0xFF4090, 0xB060FF, 0x3098FF, 0x30D8C8, 0x48D850};
    private static final int[] WOOD = {0xE8E2D4, 0x15120E, 0x8A5A34, 0xD9A441, 0xF2A9C4, 0x9FC4E0, 0x4ADE80};
    /** The preview shows the pond instead of a screenshot. */
    private static boolean pond;
    /** The look under the mouse; the preview tries it on. */
    private ScreenEffects.Preset tried;

    @Override
    public int render(int y) {
        ScreenSettings s = FroschConfig.get().screen;
        int left = Math.max(150, Math.min(340, w() * 48 / 100)), x = x1 + left + 10, w = x2 - x;
        int yl = looks(preview(y, left, tried == null ? s : tried.look()), left, s);

        int yr = Ui.section(x, y, w, "Color");
        yr = Ui.choice(x, yr, w, "Tint", ScreenEffects.TINTS, clamp(s.tint, ScreenEffects.OWN), v -> s.tint = v);
        if (s.tint == ScreenEffects.OWN) yr = Ui.color(x, yr, w, "Own color", s.tintColor, GLASS, v -> s.tintColor = v);
        if (s.tint > 0) yr = Ui.slider(x, yr, w, "Strength", s.tintStrength, 2, ScreenEffects.MAX_TINT, 1, " %", v -> s.tintStrength = v);
        yr = Ui.slider(x, yr, w, "Dark corners", s.vignette, 0, 100, 5, " %", v -> s.vignette = v);
        yr = Ui.section(x, yr, w, "Film");
        yr = Ui.slider(x, yr, w, "Black bars", s.bars, 0, ScreenEffects.MAX_BARS, 1, " %", v -> s.bars = v);
        yr = Ui.slider(x, yr, w, "Grain", s.grain, 0, 100, 5, " %", v -> s.grain = v);
        yr = Ui.section(x, yr, w, "Edges");
        yr = Ui.choice(x, yr, w, "Frame", ScreenEffects.FRAMES, clamp(s.frame, 2), v -> s.frame = v);
        if (s.frame > 0) yr = Ui.color(x, yr, w, "Color of the frame", s.frameColor, WOOD, v -> s.frameColor = v);
        yr = Ui.choice(x, yr, w, "Falling", ScreenEffects.FALLING, clamp(s.falling, 2), v -> s.falling = v);
        if (s.falling > 0) yr = Ui.slider(x, yr, w, "How much", s.amount, 10, 100, 10, " %", v -> s.amount = v);
        yr = Ui.section(x, yr, w, "Reacts to the game");
        yr = Ui.toggle(x, yr, w, "Red edge at low health", "Your own health, from three hearts on", s.lowHealth, v -> s.lowHealth = v);
        yr = Ui.toggle(x, yr, w, "Rain on the glass", "Drops run down while it rains on you", s.rain, v -> s.rain = v);
        return Math.max(yl, yr);
    }

    private static int clamp(int v, int max) {
        return Math.max(0, Math.min(max, v));
    }

    /** The game screen in small, with the same shape as the window. The HUD lies above the effects, like in the game. */
    private int preview(int y, int w, ScreenSettings look) {
        Window window = mc().getWindow();
        float shape = window.getGuiScaledWidth() / (float) window.getGuiScaledHeight();
        // as big as possible, but the looks below it should fit on the page too
        int free = bottom - top - 30 - (ScreenEffects.PRESETS.size() + cols(w) - 1) / cols(w) * (tile(w) + 25);
        int ph = Math.round(Math.max(70, Math.min((w - 8) / shape, free))), pw = Math.min(w - 8, Math.round(ph * shape));
        int px = x1 + (w - pw) / 2, py = y + 4, qx = px + pw, qy = py + ph;
        Ui.card(x1, y, x1 + w, qy + 4);
        Ui.clip(px, py, qx, qy);
        Gallery.Shot shot = pond ? null : Gallery.best();
        if (!background(shot, px, py, qx, qy, true)) Scene.draw(px, py, qx, qy, 0, 1, true);
        ScreenArt.draw(look, px, py, qx, qy, look.rain ? 1 : 0, look.lowHealth ? 0.7f : 0);
        float k = pw / (float) window.getGuiScaledWidth(), cx = (px + qx) / 2f, cy = (py + qy) / 2f;
        // screenshots mostly have a hotbar of their own
        if (shot == null) {
            Gfx.fill(cx - 91 * k, qy - 22 * k, cx + 91 * k, qy, 0x90000000);
            Gfx.fill(cx - 3, cy - 0.4f, cx + 3, cy + 0.4f, 0xB0FFFFFF);
            Gfx.fill(cx - 0.4f, cy - 3, cx + 0.4f, cy + 3, 0xB0FFFFFF);
        }
        Ui.unclip();
        if (Gallery.best() != null) Ui.iconButton(qx - 22, py + 4, 18, Icon.IMAGE, Gfx.TEXT, pond ? "Show your own picture" : "Show the pond", () -> pond = !pond);
        return qy + 12;
    }

    /** A picture of the player behind the effects. False while there is none. */
    private static boolean background(Gallery.Shot shot, float x1, float y1, float x2, float y2, boolean whole) {
        if (shot == null) return false;
        Gallery.Pic p = whole ? Gallery.big(shot, true) : null;
        if (p == null || !p.ready()) p = Gallery.small(shot);
        if (!p.ready()) return false;
        GalleryArt.photo(p, x1, y1, x2, y2, 0, 1, 0xFFFFFFFF);
        return true;
    }

    /** How many looks lie next to each other, and how high the picture on such a tile is. */
    private static int cols(int w) {
        return w < 240 ? 2 : 3;
    }

    private static int tile(int w) {
        return Math.round(((w - (cols(w) - 1) * 6) / (float) cols(w) - 6) * 9 / 16);
    }

    private int looks(int y, int w, ScreenSettings s) {
        y = Ui.section(x1, y - 4, w, "Looks");
        int cols = cols(w), n = 0, ph = tile(w), th = ph + 19;
        float tw = (w - (cols - 1) * 6) / (float) cols;
        Gallery.Shot shot = pond ? null : Gallery.best();
        tried = null;
        for (ScreenEffects.Preset p : ScreenEffects.PRESETS) {
            float x = x1 + n % cols * (tw + 6), at = y + n / cols * (th + 6);
            n++;
            boolean on = p.on(s);
            float a = Ui.surface(Anim.id("look" + p.name()), x, at, x + tw, at + th, 6, on);
            Ui.clip(x + 3, at + 3, x + tw - 3, at + 3 + ph);
            if (!background(shot, x + 3, at + 3, x + tw - 3, at + 3 + ph, false)) ScreenArt.landscape(x + 3, at + 3, x + tw - 3, at + 3 + ph);
            ScreenArt.draw(p.look(), x + 3, at + 3, x + tw - 3, at + 3 + ph, 0, 0);
            Ui.unclip();
            Gfx.smallCentered(p.name(), x + tw / 2, at + ph + 8, on ? Gfx.ACCENT : Gfx.lerpColor(Gfx.MUTED, Gfx.TEXT, a));
            if (Ui.over(x, at, x + tw, at + th)) tried = p;
            Ui.hit(x, at, x + tw, at + th, () -> p.putOn(s));
        }
        return Math.round(y + (n + cols - 1) / cols * (th + 6));
    }

    /** The small moving picture on the card of this page. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float h = (y2 - y1) * (0.74f + 0.06f * lift), w = Math.min(h * 1.9f, x2 - x1 - 12), x = (x1 + x2 - w) / 2, y = (y1 + y2 - h) / 2;
        Gfx.round(x - 3, y - 3, x + w + 3, y + h + 3, 5, 0xF0000000 | Gfx.PANEL & 0xFFFFFF);
        Gfx.outline(x - 3, y - 3, x + w + 3, y + h + 3, 5, Gfx.STROKE);
        Ui.clip(x, y, x + w, y + h);
        ScreenArt.landscape(x, y, x + w, y + h);
        // one look after the other, without "None"
        float turn = t / 2.4f, k = turn % 1;
        float old = Gfx.fade(Math.min(1, 5 * Math.min(k, 1 - k)));
        ScreenArt.draw(ScreenEffects.PRESETS.get(1 + (int) turn % (ScreenEffects.PRESETS.size() - 1)).look(), x, y, x + w, y + h, 0, 0);
        Gfx.unfade(old);
        Ui.unclip();
    }
}
