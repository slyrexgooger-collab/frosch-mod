package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Outline;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Color and width of the frame around the block the player looks at. */
public class OutlinePage extends Page {
    private static final int[] COLORS = {0x4ADE80, 0xFFFFFF, 0x000000, 0xFF4D5E, 0xFFD166, 0x7FD8FF, 0xB57FFF, 0xFF8FD1};
    private static final float[] WIDTHS = {0.7f, 1, 1.7f, 2.5f, 3.5f};
    private static final ItemStack BLOCK = Icons.of(Items.GRASS_BLOCK);

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int left = w() >= 440 ? 170 : 130, h = 124, x = x1 + left + 10, w = x2 - x;
        Scene.draw(x1, y, x1 + left, y + h, 10, 1, true);
        Gfx.outline(x1, y, x1 + left, y + h, 10, Gfx.STROKE);
        cube(x1 + left / 2f, y + h / 2f, 80);
        int yr = Ui.color(x, y, w, "Color", c.outlineColor, COLORS, v -> {
            c.outlineColor = v;
            c.outlineRainbow = false;
        });
        yr = Ui.toggle(x, yr, w, "Rainbow", c.outlineRainbow, v -> c.outlineRainbow = v);
        yr = Ui.choice(x, yr, w, "Width", Outline.WIDTH_NAMES, Math.max(0, Math.min(4, c.outlineWidth - 1)), v -> c.outlineWidth = v + 1);
        return Math.max(y + h, yr);
    }

    /** A block the way the inventory shows it, with the frame around its edges. */
    public static void cube(float cx, float cy, float size) {
        FroschConfig c = FroschConfig.get();
        Gfx.item(BLOCK, cx - size / 2, cy - size / 2, size);
        // corners of the block icon: 30 degrees from the side, as wide as 14 of its 16 pixels
        float dx = size * 0.4419f, top = -size * 0.4911f, side = -size * 0.2701f, mid = -size * 0.0491f, low = size * 0.2701f, bottom = size * 0.4911f;
        float width = Anim.to("outlineWidth", c.outlineEnabled ? WIDTHS[Math.max(0, Math.min(4, c.outlineWidth - 1))] : 0.8f, 16);
        int color = c.outlineEnabled ? 0xE6000000 | (c.outlineRainbow ? Gfx.rainbow(0) : c.outlineColor) & 0xFFFFFF : 0x66000000;
        float[][] lines = {{0, top, dx, side}, {dx, side, 0, mid}, {0, mid, -dx, side}, {-dx, side, 0, top},
                {-dx, side, -dx, low}, {dx, side, dx, low}, {0, mid, 0, bottom}, {-dx, low, 0, bottom}, {dx, low, 0, bottom}};
        for (float[] l : lines) Gfx.line(cx + l[0], cy + l[1], cx + l[2], cy + l[3], width, color);
    }
}
