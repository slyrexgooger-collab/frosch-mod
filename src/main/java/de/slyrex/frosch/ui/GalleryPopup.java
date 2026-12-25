package de.slyrex.frosch.ui;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.GallerySettings;
import de.slyrex.frosch.feature.Gallery;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.List;

/** The small picture that slides in at a corner after a screenshot. While a screen is open, a click on it opens the picture. */
public final class GalleryPopup {
    private static final int W = 132, OUT = 320;
    private static Gallery.Shot shot;
    private static long start;
    /** How many pictures were taken while it is on the screen. */
    private static int count;
    /** Where it was drawn last, in GUI units. */
    private static float left, top, right, bottom;

    private GalleryPopup() {
    }

    public static void show(Gallery.Shot s) {
        count = shot == null ? 1 : count + 1;
        shot = s;
        // zero = it comes in as soon as the picture is loaded
        start = 0;
    }

    /** HUD hook while no screen is open. */
    public static void renderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (Minecraft.getInstance().gui.screen() == null) render(g);
    }

    public static void render(GuiGraphicsExtractor g) {
        if (shot == null) return;
        GallerySettings s = FroschConfig.get().gallery;
        Gallery.Pic p = Gallery.small(shot);
        long now = Anim.millis(), life = Math.max(2, Math.min(15, s.seconds)) * 1000L;
        if (start == 0 && p.ready()) start = now;
        if (p.broken() || !s.popup || start > 0 && now - start > life) {
            shot = null;
            return;
        }
        if (start == 0) return;

        float k = Gfx.menuScale(), sw = g.guiWidth() / k, sh = g.guiHeight() / k, age = now - start;
        // with more than one picture it is already there
        float in = count > 1 ? 1 : Anim.back(Anim.clamp(age / 420)), out = Anim.inOut(Anim.clamp((age - life + OUT) / OUT));
        float h = Math.max(50, Math.min(100, (W - 8) / p.ratio())) + 24, away = (1 - in + out) * (W + 16);
        boolean onLeft = s.corner % 2 == 0, up = s.corner < 2;
        // the notifications have the same corner sometimes
        float x = onLeft ? 8 - away : sw - 8 - W + away, edge = up && s.corner == FroschConfig.get().theme.toastCorner ? 46 : 8, y = up ? edge : sh - edge - h;
        left = x * k;
        top = y * k;
        right = (x + W) * k;
        bottom = (y + h) * k;

        g.pose().pushMatrix();
        g.pose().scale(k, k);
        Gfx.begin(g, k);
        Gfx.shadow(x, y + 2, x + W, y + h + 2, 9, 9, 0x80000000);
        Gfx.round(x, y, x + W, y + h, 9, 9, 0xF4000000 | Gfx.PANEL & 0xFFFFFF, 0xF4000000 | Gfx.WINDOW_BOTTOM & 0xFFFFFF);
        GalleryArt.photo(p, x + 4, y + 4, x + W - 4, y + h - 20, 6, 1, 0xFFFFFFFF);
        // a short flash, like the one of a camera
        Gfx.round(x + 4, y + 4, x + W - 4, y + h - 20, 6, Gfx.alpha(0xFFFFFFFF, 0.8f * Anim.clamp(1 - age / 380)));
        Gfx.outline(x, y, x + W, y + h, 9, Gfx.alpha(Gfx.ACCENT, 0.45f));
        Icon.CAMERA.draw(x + 12, y + h - 10, 9, Gfx.ACCENT);
        String title = count > 1 ? count + " pictures saved" : "Picture saved";
        Gfx.smallBold(title, x + 20, y + h - 13.5f, Gfx.TEXT);
        String more = Minecraft.getInstance().gui.screen() != null ? "Click to open" : GalleryArt.TIME.format(shot.time());
        if (Gfx.smallBoldWidth(title) + Gfx.smallWidth(more) < W - 32) Gfx.smallRight(more, x + W - 7, y + h - 13.5f, Gfx.DIM);
        float rest = (W - 18) * (1 - age / life);
        if (out == 0 && rest > 2) Gfx.pill(x + 9, y + h - 2.6f, x + 9 + rest, y + h - 1.4f, Gfx.alpha(Gfx.ACCENT, 0.8f));
        Gfx.end();
        g.pose().popMatrix();
    }

    /** True when the click was on the picture; it opens in the big view then. */
    public static boolean click(Screen screen, double x, double y) {
        if (shot == null || start == 0 || x < left || x > right || y < top || y > bottom) return false;
        List<Gallery.Shot> list = Gallery.list(Gallery.ALL);
        int at = list.indexOf(shot);
        shot = null;
        if (at < 0) return true;
        float k = Gfx.menuScale();
        // a chest cannot be opened again from here
        Screen back = screen instanceof AbstractContainerScreen<?> ? null : screen;
        Minecraft.getInstance().gui.setScreen(new GalleryView(back, list, at, left / k, top / k, right / k, bottom / k));
        return true;
    }
}
