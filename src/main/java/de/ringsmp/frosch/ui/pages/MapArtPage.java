package de.ringsmp.frosch.ui.pages;

import com.mojang.blaze3d.Blaze3D;
import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.feature.MapArt;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Turns an image into a block list for a flat map art. You place the blocks yourself. */
public class MapArtPage extends Page {
    private static int block;
    private static boolean dither = true;
    private static String file = "";

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        y = Gfx.wrap(g, "Put a picture (PNG or JPG) into the map art folder, choose it and build a plan. You get a "
                + "128 × 128 preview and the exact number of blocks for a flat map art. You place the blocks yourself.",
                x1, y, w(), Gfx.MUTED) + 4;
        List<String> images = MapArt.images();
        Ui.button(g, x1, y, 110, 18, "Open folder", () -> Blaze3D.openPath(MapArt.DIR));
        int x = x1 + 116;
        if (images.isEmpty()) Gfx.text(g, "No images in the folder yet.", x + 4, y + 5, Gfx.DIM);
        for (String img : images) {
            String l = Gfx.clip(img, 120);
            int w = Gfx.width(l) + 16;
            if (x + w > x2) {
                x = x1;
                y += 20;
            }
            x = Ui.chip(g, x, y + 1, l, img.equals(file), () -> file = img);
        }
        y += 24;
        int half = half();
        Ui.cycle(g, x1, y, half, "Blocks", MapArt.BLOCKS[Math.floorMod(block, MapArt.BLOCKS.length)],
                () -> block = (Math.floorMod(block, MapArt.BLOCKS.length) + 1) % MapArt.BLOCKS.length);
        y = Ui.toggle(g, x1 + half + 8, y, half, "Dithering (smoother)", dither, v -> dither = v);
        if (file.isEmpty()) Ui.busyButton(g, x1, y, w(), 20, "Choose an image first", -1);
        else Ui.primary(g, x1, y, w(), 20, "Build plan for " + file, () -> MapArt.build(file, block, dither));
        y += 26;
        if (!MapArt.status.isEmpty()) {
            Gfx.text(g, MapArt.status, x1, y, Gfx.ACCENT);
            y += 14;
        }
        if (!MapArt.hasPreview) return y;
        int ps = 128;
        Gfx.round(g, x1, y, x1 + ps + 8, y + ps + 8, 6, 0x40000000);
        g.blit(RenderPipelines.GUI_TEXTURED, MapArt.PREVIEW, x1 + 4, y + 4, 0, 0, ps, ps, 128, 128, 128, 128);
        int lx = x1 + ps + 16;
        int colW = (x2 - lx - 6) / 2;
        for (int i = 0; i < MapArt.NEEDS.size(); i++) {
            MapArt.Need n = MapArt.NEEDS.get(i);
            int tx = lx + (i % 2) * (colW + 6);
            int ty = y + (i / 2) * 22;
            ItemStack st = Icons.of(n.item());
            Gfx.round(g, tx, ty, tx + colW, ty + 20, 5, Gfx.CARD);
            g.item(st, tx + 2, ty + 2);
            String cnt = n.count() + "  (" + (n.count() / 64) + "×64)";
            Gfx.text(g, Gfx.clip(st.getHoverName().getString(), colW - 30 - Gfx.smallWidth(cnt)), tx + 21, ty + 6, Gfx.TEXT);
            Gfx.small(g, cnt, tx + colW - 5 - Gfx.smallWidth(cnt), ty + 7, Gfx.MUTED);
        }
        return Math.max(y + ps + 12, y + ((MapArt.NEEDS.size() + 1) / 2) * 22);
    }
}
