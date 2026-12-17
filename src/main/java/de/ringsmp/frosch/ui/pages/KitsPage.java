package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.Kits;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.ArrayList;
import java.util.List;

/** Save your fight kit and see what is missing. Only reads the inventory. */
public class KitsPage extends Page {
    private EditBox input;

    @Override
    public void init() {
        input = box("Kit name …", 24, v -> { });
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        save();
        return true;
    }

    private void save() {
        FroschConfig c = FroschConfig.get();
        String n = input.getValue().trim();
        if (n.isEmpty()) n = "Kit " + (c.kits.size() + 1);
        Kits.saveCurrent(n);
        input.setValue("");
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        y = Gfx.wrap(g, "Put your full kit in your inventory, give it a name and save it. Later the kit shows exactly "
                + "what is missing (also in the HUD). It only reads your inventory - nothing is moved or bought.", x1, y, w(), Gfx.MUTED) + 4;
        boolean roomy = w() >= 380;
        int bw = roomy ? 180 : 90;
        Ui.field(g, input, x1, y, w() - bw - 6);
        Ui.primary(g, x2 - bw, y, bw, 18, roomy ? "Save inventory as kit" : "Save kit", this::save);
        y += 24;
        y = Ui.toggle(g, x1, y, w(), "Show kit status in HUD", c.kitHud, v -> c.kitHud = v);
        if (c.kits.isEmpty()) {
            Gfx.text(g, "No kits yet.", x1 + 2, y + 4, Gfx.DIM);
            return y + 16;
        }
        y = Ui.section(g, x1, y + 2, w(), "Your kits");
        int x = x1;
        for (String name : new ArrayList<>(c.kits.keySet())) {
            String label = name + "  ·  " + Kits.total(c.kits.get(name)) + " items";
            int w = Gfx.width(label) + 30;
            if (x + w > x2) {
                x = x1;
                y += 20;
            }
            boolean active = name.equals(c.activeKit);
            boolean hover = Ui.over(x, y, x + w, y + 16);
            Gfx.pill(g, x, y, x + w, y + 16, active ? Gfx.ACCENT : hover ? Gfx.CARD_HOVER : Gfx.CARD);
            Gfx.text(g, label, x + 8, y + 4, active ? Gfx.ON_ACCENT : Gfx.TEXT);
            Ui.removeX(g, x + w - 12, y + 4, () -> {
                c.kits.remove(name);
                if (name.equals(c.activeKit)) c.activeKit = "";
                FroschConfig.save();
            });
            Ui.hit(x, y, x + w - 15, y + 16, () -> {
                c.activeKit = name;
                FroschConfig.save();
            });
            x += w + 5;
        }
        y += 24;
        if (!c.kits.containsKey(c.activeKit)) return y;
        List<Kits.Missing> missing = Kits.missing();
        if (missing.isEmpty()) {
            Gfx.round(g, x1, y, x2, y + 24, 7, Gfx.alpha(Gfx.ACCENT, 0.25f));
            Gfx.bold(g, "✔ Kit \"" + c.activeKit + "\" is complete!", x1 + 10, y + 8, Gfx.ACCENT);
            return y + 28;
        }
        y = Ui.section(g, x1, y, w(), "Missing from \"" + c.activeKit + "\"");
        int cols = w() >= 480 ? 4 : 3, gap = 6;
        int tw = (w() - gap * (cols - 1)) / cols;
        for (int i = 0; i < missing.size(); i++) {
            Kits.Missing m = missing.get(i);
            int tx = x1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * 26;
            Gfx.round(g, tx, ty, tx + tw, ty + 22, 6, Gfx.CARD);
            g.item(m.stack(), tx + 3, ty + 3);
            String n = m.have() + " / " + m.need();
            Gfx.text(g, Gfx.clip(m.stack().getHoverName().getString(), tw - 32 - Gfx.widthBold(n)), tx + 23, ty + 7, Gfx.TEXT);
            Gfx.bold(g, n, tx + tw - 6 - Gfx.widthBold(n), ty + 7, m.have() == 0 ? Gfx.RED : Gfx.GOLD);
        }
        return y + ((missing.size() + cols - 1) / cols) * 26;
    }
}
