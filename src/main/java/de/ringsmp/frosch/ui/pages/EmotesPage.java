package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Emotes;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.Locale;
import java.util.Map;

/** :name: emotes in your own messages. */
public class EmotesPage extends Page {
    private EditBox name, value;

    @Override
    public void init() {
        name = box("name", 20, v -> { });
        value = box("symbol or text", 40, v -> { });
    }

    @Override
    public boolean enter() {
        if ((name == null || !name.isFocused()) && (value == null || !value.isFocused())) return false;
        add();
        return true;
    }

    private void add() {
        String n = name.getValue().trim().replace(":", "").toLowerCase(Locale.ROOT);
        String v = value.getValue();
        if (n.isEmpty() || v.isBlank()) return;
        FroschConfig.get().customEmotes.put(n, v);
        FroschConfig.save();
        name.setValue("");
        value.setValue("");
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        y = Ui.toggle(g, x1, y, w(), "Replace :name: in my own messages", c.emotes, v -> c.emotes = v);
        y = Gfx.wrap(g, "Write e.g. \"gg :heart:\" in chat - when you press Enter it is sent as \"gg ❤\". "
                + "Click an emote to copy it.", x1, y + 2, w(), Gfx.DIM) + 6;
        int cols = w() >= 480 ? 5 : 4, gap = 6;
        int tw = (w() - gap * (cols - 1)) / cols;
        int i = 0;
        for (Map.Entry<String, String> e : Emotes.all().entrySet()) {
            int tx = x1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * 34;
            boolean hover = Ui.over(tx, ty, tx + tw, ty + 30);
            Gfx.round(g, tx, ty, tx + tw, ty + 30, 6, hover ? Gfx.CARD_HOVER : Gfx.CARD);
            String sym = e.getValue();
            g.text(Gfx.font(), Gfx.clip(sym, tw - 10), tx + 6, ty + 5, 0xFFFFFFFF, true);
            Gfx.small(g, ":" + e.getKey() + ":", tx + 6, ty + 19, Gfx.MUTED);
            if (c.customEmotes.containsKey(e.getKey())) {
                Ui.removeX(g, tx + tw - 10, ty + 3, () -> {
                    c.customEmotes.remove(e.getKey());
                    FroschConfig.save();
                });
            }
            Ui.hit(tx, ty, tx + tw, ty + 30, () -> mc().keyboardHandler.setClipboard(sym));
            i++;
        }
        y += ((i + cols - 1) / cols) * 34 + 6;
        y = Ui.section(g, x1, y, w(), "Add your own");
        int fw = (w() - 100) / 2;
        Ui.field(g, name, x1, y, fw);
        Ui.field(g, value, x1 + fw + 5, y, fw);
        Ui.primary(g, x2 - 90, y, 90, 18, "Add", this::add);
        return y + 24;
    }
}
