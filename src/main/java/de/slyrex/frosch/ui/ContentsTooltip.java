package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.ItemInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

/** Draws the inside of a shulker box in its tooltip. */
public record ContentsTooltip(ItemInfo.Contents box) implements ClientTooltipComponent {
    private static final int CELL = 18;

    @Override
    public int getHeight(Font font) {
        return 3 * CELL + 6;
    }

    @Override
    public int getWidth(Font font) {
        return 9 * CELL + 2;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor g) {
        Gfx.begin(g);
        int color = 0xFF000000 | box.color();
        Gfx.round(x, y, x + 9 * CELL + 2, y + 3 * CELL + 2, 4, Gfx.alpha(color, 0.35f));
        for (int i = 0; i < 27; i++) {
            float cx = x + 1 + i % 9 * CELL, cy = y + 1 + i / 9 * CELL;
            Gfx.round(cx + 0.5f, cy + 0.5f, cx + CELL - 0.5f, cy + CELL - 0.5f, 3, 0x90101418);
        }
        Gfx.outline(x, y, x + 9 * CELL + 2, y + 3 * CELL + 2, 4, Gfx.alpha(color, 0.9f));
        Gfx.end();
        for (int i = 0; i < box.items().size(); i++) {
            ItemStack stack = box.items().get(i);
            if (stack.isEmpty()) continue;
            int ix = x + 2 + i % 9 * CELL, iy = y + 2 + i / 9 * CELL;
            g.item(stack, ix, iy);
            g.itemDecorations(font, stack, ix, iy);
        }
    }
}
