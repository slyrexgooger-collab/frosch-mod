package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Cape;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Module;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** The Frosch cape: drawn by the mod, only visible on your own screen. */
public class CapePage extends Page {
    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        y = Ui.toggle(g, x1, y, w(), "Show my Frosch cape", c.capeEnabled, v -> c.capeEnabled = v);
        y = Gfx.wrap(g, "Only you can see it: in F5, in your inventory and on your elytra. Nothing is sent to the server, "
                + "other players see you as normal.", x1 + 2, y + 2, w() - 4, Gfx.DIM) + 6;
        y = Ui.section(g, x1, y, w(), "Styles");
        y = tiles(g, y, 0, Cape.OWN);
        String link = "\"Theme color\" follows your accent color in Settings ›";
        boolean hover = Ui.over(x1, y, x1 + Gfx.smallWidth(link) + 4, y + 10);
        Gfx.small(g, link, x1 + 2, y + 2, hover ? Gfx.ACCENT : Gfx.DIM);
        Ui.hit(x1, y, x1 + Gfx.smallWidth(link) + 4, y + 10, () -> s.open(Module.SETTINGS));
        y = Ui.section(g, x1, y + 20, w(), "Crew capes");
        y = Gfx.wrap(g, "Animated capes by Slyrex & friends. The one you wear moves.", x1 + 2, y + 2, w() - 4, Gfx.DIM) + 6;
        return tiles(g, y, Cape.OWN, Cape.STYLES.length);
    }

    /** A tile for each style from (inclusive) to to (exclusive); returns the y below them. */
    private int tiles(GuiGraphicsExtractor g, int y, int from, int to) {
        FroschConfig c = FroschConfig.get();
        int n = Cape.STYLES.length;
        int cols = Math.max(2, (w() + 6) / 92);
        int tw = (w() - 6 * (cols - 1)) / cols, th = 104;
        for (int i = from; i < to; i++) {
            final int idx = i;
            int tx = x1 + ((i - from) % cols) * (tw + 6), ty = y + ((i - from) / cols) * (th + 6);
            boolean sel = Math.floorMod(c.capeStyle, n) == i;
            boolean hover = Ui.over(tx, ty, tx + tw, ty + th);
            float a = Gfx.anim("cape:" + i, hover ? 1f : 0f, 18f);
            Gfx.round(g, tx, ty, tx + tw, ty + th, 8, sel ? Gfx.alpha(Gfx.ACCENT, 0.18f) : Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.outline(g, tx, ty, tx + tw, ty + th, 8, sel ? Gfx.ACCENT : Gfx.lerpColor(Gfx.STROKE_SOFT, Gfx.STROKE, a));
            Identifier id = Cape.textureId(i);
            int lift = Math.round(a * 2);
            if (id != null) {
                int cx = tx + tw / 2 - 20, cy = ty + 9 - lift;
                g.fill(cx + 2, cy + 3, cx + 42, cy + 67, 0x40000000);
                g.blit(RenderPipelines.GUI_TEXTURED, id, cx, cy, 1, 1, 40, 64, 10, 16, 64, 32);
            }
            Gfx.textCentered(g, Gfx.clip(Cape.STYLES[i], tw - 8), tx + tw / 2, ty + th - 24, Gfx.TEXT);
            String st = sel ? (c.capeEnabled ? "✓ Wearing" : "Selected") : "Click to wear";
            Gfx.small(g, st, tx + tw / 2 - Gfx.smallWidth(st) / 2, ty + th - 12, sel ? Gfx.ACCENT : Gfx.DIM);
            Ui.hit(tx, ty, tx + tw, ty + th, () -> {
                c.capeStyle = idx;
                c.capeEnabled = true;
                FroschConfig.save();
            });
        }
        return y + ((to - from + cols - 1) / cols) * (th + 6) + 2;
    }
}
