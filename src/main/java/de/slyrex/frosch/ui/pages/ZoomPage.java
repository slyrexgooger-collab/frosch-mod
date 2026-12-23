package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Zoom;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

/** Look closer while a key is held. */
public class ZoomPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int h = 104;
        boolean near = Ui.over(x1, y, x2, y + h);
        float zoom = c.zoomSmooth ? Anim.to("zoomPreview", near ? c.zoomFactor : 1, 9) : near ? c.zoomFactor : 1;
        Scene.draw(x1, y, x2, y + h, 10, zoom, false);
        Gfx.outline(x1, y, x2, y + h, 10, Gfx.STROKE);
        if (!near) {
            float w = Gfx.smallWidth("Point here to try it") + 14;
            Gfx.pill(x1 + 10, y + h - 24, x1 + 10 + w, y + h - 10, 0x90000000);
            Gfx.small("Point here to try it", x1 + 17, y + h - 20, 0xFFFFFFFF);
        }
        y += h + 8;
        int half = half(), rx = x1 + half + 8;
        int yl = Ui.slider(x1, y, half, "How close", c.zoomFactor, 2, 10, 1, "×", v -> c.zoomFactor = v);
        yl = Ui.toggle(x1, yl, half, "Smooth", c.zoomSmooth, v -> c.zoomSmooth = v);
        yl = Ui.toggle(x1, yl, half, "Mouse wheel", "Turn the wheel while you zoom to get even closer", c.zoomScroll, v -> c.zoomScroll = v);
        Ui.button(rx, y, half, 20, Icon.KEYBOARD, "Key: " + Zoom.key.getTranslatedKeyMessage().getString(), () -> mc().gui.setScreen(new KeyBindsScreen(s, mc().options)));
        int yr = Gfx.wrapSmall("Hold the key to look closer, like through a spyglass. Click the button to pick another key.", rx + 2, y + 27, half - 4, Gfx.DIM);
        return Math.max(yl, yr);
    }
}
