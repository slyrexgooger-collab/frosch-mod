package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;

/** Which particles are shown, the fire on the screen and the totem animation. */
public class ParticlesPage extends Page {
    private static final String[] FIRE = {"Normal", "Low", "Off"};

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int half = half(), rx = x1 + half + 8;
        int yl = Ui.section(x1, y, half, "Particles");
        yl = Ui.toggle(x1, yl, half, "Broken blocks", c.particlesBlock, v -> c.particlesBlock = v);
        yl = Ui.toggle(x1, yl, half, "Totems", c.particlesTotem, v -> c.particlesTotem = v);
        yl = Ui.toggle(x1, yl, half, "Fireworks", c.particlesFirework, v -> c.particlesFirework = v);
        yl = Ui.toggle(x1, yl, half, "Explosions", c.particlesExplosion, v -> c.particlesExplosion = v);
        yl = Ui.toggle(x1, yl, half, "Potion effects", c.particlesPotion, v -> c.particlesPotion = v);
        yl = Ui.toggle(x1, yl, half, "Wind gusts", c.particlesGust, v -> c.particlesGust = v);
        int yr = Ui.section(rx, y, half, "On your screen");
        yr = Ui.choice(rx, yr, half, "Fire", FIRE, c.fireOverlay, v -> c.fireOverlay = v);
        yr = Ui.toggle(rx, yr, half, "Totem animation", "The big totem that flies over the screen when yours pops", c.totemAnimation, v -> c.totemAnimation = v);
        return Math.max(yl, yr);
    }
}
