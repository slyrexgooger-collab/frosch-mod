package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Which particles you see, fire overlay, totem animation, streamer mode. */
public class ParticlesPage extends Page {
    private static final String[] FIRE = {"Normal", "Low", "Off"};

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        int half = half();
        int yl = Ui.section(g, x1, y, half, "Show particles");
        yl = Ui.toggle(g, x1, yl, half, "Block particles", c.particlesBlock, v -> c.particlesBlock = v);
        yl = Ui.toggle(g, x1, yl, half, "Totem particles", c.particlesTotem, v -> c.particlesTotem = v);
        yl = Ui.toggle(g, x1, yl, half, "Fireworks", c.particlesFirework, v -> c.particlesFirework = v);
        yl = Ui.toggle(g, x1, yl, half, "Explosions", c.particlesExplosion, v -> c.particlesExplosion = v);
        yl = Ui.toggle(g, x1, yl, half, "Potion effects", c.particlesPotion, v -> c.particlesPotion = v);
        yl = Ui.toggle(g, x1, yl, half, "Wind gusts", c.particlesGust, v -> c.particlesGust = v);
        int rx = x1 + half + 8;
        int yr = Ui.section(g, rx, y, half, "Effects");
        yr = Ui.cycle(g, rx, yr, half, "Fire overlay", FIRE[Math.floorMod(c.fireOverlay, 3)],
                () -> c.fireOverlay = (Math.floorMod(c.fireOverlay, 3) + 1) % 3);
        yr = Ui.toggle(g, rx, yr, half, "Totem animation", c.totemAnimation, v -> c.totemAnimation = v);
        yr = Ui.toggle(g, rx, yr, half, "Durability in tooltip", c.itemInfo, v -> c.itemInfo = v);
        yr = Ui.toggle(g, rx, yr, half, "Streamer mode", c.streamerMode, v -> c.streamerMode = v);
        yr = Gfx.wrap(g, "Streamer mode hides coordinates in the HUD and the content of private messages.",
                rx + 2, yr + 2, half - 4, Gfx.DIM);
        return Math.max(yl, yr);
    }
}
