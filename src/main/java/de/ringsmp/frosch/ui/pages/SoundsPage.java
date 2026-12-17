package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Sounds;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Map;

/** Turn loud sounds down. */
public class SoundsPage extends Page {
    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        Gfx.text(g, "Turn loud sounds down. Click or drag the slider.", x1, y, Gfx.MUTED);
        y += 14;
        for (Map.Entry<String, String> e : Sounds.GROUPS.entrySet()) {
            String key = e.getKey();
            y = Ui.slider(g, x1, y, w(), e.getValue(), Sounds.volume(key), v -> c.soundVolumes.put(key, v));
        }
        Ui.button(g, x1, y + 4, 120, 18, "All to 100 %", () -> {
            c.soundVolumes.clear();
            FroschConfig.save();
        });
        return y + 26;
    }
}
