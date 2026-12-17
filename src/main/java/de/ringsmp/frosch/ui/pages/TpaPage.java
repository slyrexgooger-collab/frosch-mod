package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

/** Notes about teleport requests. Nothing is accepted automatically. */
public class TpaPage extends Page {
    private EditBox input;

    @Override
    public void init() {
        input = box("Player name …", 16, v -> { });
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        PageUtil.addWord(input, FroschConfig.get().trustedPlayers);
        return true;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        y = Gfx.wrap(g, "Shows a note in chat for teleport requests. You get a strong warning if someone wants YOU "
                + "to teleport to THEM. Nothing is ever accepted automatically.", x1, y, w(), Gfx.MUTED);
        y = Ui.toggle(g, x1, y + 6, w(), "TPA guard", c.tpaGuard, v -> c.tpaGuard = v);
        y = Ui.section(g, x1, y + 4, w(), "Trusted players");
        return PageUtil.wordList(g, x1, x2, y, input, c.trustedPlayers);
    }
}
