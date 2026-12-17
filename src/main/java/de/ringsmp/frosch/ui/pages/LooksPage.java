package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Looks;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Module;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

/** Hit color, totem pop colors and sky color. */
public class LooksPage extends Page {
    private static final ItemStack ZOMBIE = Icons.of(Items.ZOMBIE_HEAD);

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int half = half();
        int rx = x1 + half + 8;

        int yl = Ui.section(g, x1, y, half, "Hit color");
        yl = Ui.toggle(g, x1, yl, half, "Custom hit color", c.hitColorEnabled, v -> {
            c.hitColorEnabled = v;
            Looks.applyHitColor();
        });
        yl = Ui.swatches(g, x1, yl, half, "Color", c.hitColor, Looks.COLORS, v -> {
            c.hitColor = v;
            Looks.applyHitColor();
        });
        yl = Ui.stepper(g, x1, yl, half, "Strength", Math.round(c.hitColorAlpha / 25.5f), 1, 10, v -> {
            c.hitColorAlpha = Math.round(v * 25.5f);
            Looks.applyHitColor();
        });
        Gfx.round(g, x1, yl, x1 + half, yl + 36, 7, 0x30000000);
        g.item(ZOMBIE, x1 + 10, yl + 10);
        int tint = c.hitColorEnabled ? (Math.min(255, c.hitColorAlpha) << 24) | c.hitColor : 0xB2FF0000;
        g.fill(x1 + 10, yl + 10, x1 + 26, yl + 26, Gfx.alpha(tint, 0.6f));
        Gfx.text(g, "This is how a hit looks", x1 + 34, yl + 14, Gfx.MUTED);
        yl += 40;

        int yr = Ui.section(g, rx, y, half, "Totem pop colors");
        yr = Ui.cycle(g, rx, yr, half, "Colors", Looks.TOTEM_STYLES[Math.floorMod(c.totemColors, Looks.TOTEM_STYLES.length)],
                () -> c.totemColors = (Math.floorMod(c.totemColors, Looks.TOTEM_STYLES.length) + 1) % Looks.TOTEM_STYLES.length);
        Gfx.round(g, rx, yr, rx + half, yr + 24, 6, 0x30000000);
        Random rnd = new Random(System.currentTimeMillis() / 400);
        for (int i = 0; i < 18; i++) {
            float[] col = Looks.totemColor();
            int rgb = col == null ? (rnd.nextBoolean() ? 0xF5E663 : 0x8BE04B)
                    : ((int) (col[0] * 255) << 16) | ((int) (col[1] * 255) << 8) | (int) (col[2] * 255);
            int px = rx + 8 + rnd.nextInt(Math.max(1, half - 16)), py = yr + 4 + rnd.nextInt(16);
            g.fill(px, py, px + 3, py + 3, 0xFF000000 | rgb);
        }
        yr += 28;

        yr = Ui.section(g, rx, yr, half, "Sky color");
        yr = Ui.toggle(g, rx, yr, half, "Custom sky", c.skyEnabled, v -> c.skyEnabled = v);
        yr = Ui.cycle(g, rx, yr, half, "Sky style", Looks.SKY_PRESETS[Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length)],
                () -> c.skyPreset = (Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length) + 1) % Looks.SKY_PRESETS.length);
        if (Math.floorMod(c.skyPreset, Looks.SKY_PRESETS.length) == 0) {
            yr = Ui.swatches(g, rx, yr, half, "Color", c.skyColor, Looks.COLORS, v -> c.skyColor = v);
            yr = Ui.slider(g, rx, yr, half, "Strength", c.skyStrength, v -> c.skyStrength = Math.max(5, v));
        }
        String link = "Suns, moon and clouds: Texture mixer ›";
        boolean hover = Ui.over(rx, yr + 1, rx + Gfx.smallWidth(link) + 4, yr + 11);
        Gfx.small(g, link, rx + 2, yr + 3, hover ? Gfx.ACCENT : Gfx.DIM);
        Ui.hit(rx, yr + 1, rx + Gfx.smallWidth(link) + 4, yr + 11, () -> s.open(Module.MIXER));
        yr += 14;
        return Math.max(yl, yr);
    }
}
