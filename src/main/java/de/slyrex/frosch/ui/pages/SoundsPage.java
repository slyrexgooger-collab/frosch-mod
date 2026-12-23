package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.Sounds;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;

import java.util.Map;

/** Turn loud sounds down. */
public class SoundsPage extends Page {
    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        for (Map.Entry<String, String> e : Sounds.GROUPS.entrySet()) {
            String key = e.getKey();
            Ui.iconButton(x2 - 19, y + 1, 18, Icon.PLAY, "Listen", () -> Sounds.play(key));
            y = Ui.slider(x1, y, w() - 24, e.getValue(), Sounds.volume(key), v -> c.soundVolumes.put(key, v));
        }
        Ui.button(x1, y + 4, 120, 18, Icon.UNDO, "Back to normal", () -> {
            c.soundVolumes.clear();
            FroschConfig.save();
        });
        return Gfx.wrapSmall("Press play to hear how loud a sound is now.", x1 + 130, y + 10, w() - 134, Gfx.DIM);
    }
}
