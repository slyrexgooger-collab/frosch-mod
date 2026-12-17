package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.ColorCodes;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;

import java.util.function.Consumer;

/** Gradient color codes for names and chat. */
public class ColorsPage extends Page {
    private static String colorText = "Frosch";
    private EditBox input, hexFrom, hexTo;

    @Override
    public void init() {
        FroschConfig c = FroschConfig.get();
        input = box("Text …", 100, v -> colorText = v);
        input.setValue(colorText);
        hexFrom = box("RRGGBB", 7, v -> {
            c.colorFrom = v;
            FroschConfig.save();
        });
        hexFrom.setValue(c.colorFrom);
        hexTo = box("RRGGBB", 7, v -> {
            c.colorTo = v;
            FroschConfig.save();
        });
        hexTo.setValue(c.colorTo);
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        Gfx.text(g, "Text", x1, y + 5, Gfx.MUTED);
        Ui.field(g, input, x1 + 54, y, w() - 54);
        y += 24;
        y = colorRow(g, y, "Color 1", hexFrom, v -> hexFrom.setValue(v));
        y = colorRow(g, y, "Color 2", hexTo, v -> hexTo.setValue(v));
        int half = half();
        Ui.cycle(g, x1, y, half, "Format", ColorCodes.FORMATS[Math.floorMod(c.colorFormat, ColorCodes.FORMATS.length)],
                () -> c.colorFormat = (Math.floorMod(c.colorFormat, ColorCodes.FORMATS.length) + 1) % ColorCodes.FORMATS.length);
        y = Ui.toggle(g, x1 + half + 8, y, half, "Bold", c.colorBold, v -> c.colorBold = v);
        int from = ColorCodes.parse(c.colorFrom, 0x3DDC84);
        int to = ColorCodes.parse(c.colorTo, 0xB8F5C8);
        String result = ColorCodes.build(colorText, from, to, c.colorFormat, c.colorBold);
        Gfx.glass(g, x1, y, x2, y + 50, 8, 0x40000000, Gfx.STROKE_SOFT);
        g.pose().pushMatrix();
        g.pose().translate(x1 + 10, y + 8);
        g.pose().scale(1.6f, 1.6f);
        g.text(Gfx.font(), ColorCodes.preview(colorText.isEmpty() ? "…" : colorText, from, to, c.colorBold), 0, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
        Gfx.text(g, Gfx.clip(result, w() - 20), x1 + 10, y + 26, Gfx.TEXT);
        boolean tooLong = result.length() > 256;
        Gfx.small(g, result.length() + " characters" + (tooLong ? " · too long for chat!" : ""), x1 + 10, y + 38, tooLong ? Gfx.RED : Gfx.DIM);
        y += 56;
        int bw = (w() - 12) / 3;
        Ui.primary(g, x1, y, bw, 18, "Copy", () -> mc().keyboardHandler.setClipboard(result));
        Ui.button(g, x1 + bw + 6, y, bw, 18, "Put in chat", () -> mc().gui.setScreen(new ChatScreen(result, false)));
        Ui.button(g, x1 + 2 * (bw + 6), y, bw, 18, "Save as template", () -> {
            if (colorText.isBlank()) return;
            c.colorTemplates.add(new FroschConfig.ColorTemplate(colorText, c.colorFrom, c.colorTo, c.colorBold));
            FroschConfig.save();
        });
        y += 26;
        y = Ui.section(g, x1, y, w(), "Templates");
        if (c.colorTemplates.isEmpty()) {
            Gfx.text(g, "No templates yet.", x1 + 2, y, Gfx.DIM);
            return y + 12;
        }
        int tx = x1;
        for (int i = 0; i < c.colorTemplates.size(); i++) {
            FroschConfig.ColorTemplate t = c.colorTemplates.get(i);
            int w = Gfx.font().width(t.text) + 30;
            if (tx + w > x2) {
                tx = x1;
                y += 22;
            }
            Gfx.pill(g, tx, y, tx + w, y + 18, Ui.over(tx, y, tx + w, y + 18) ? Gfx.CARD_HOVER : Gfx.CARD);
            g.text(Gfx.font(), ColorCodes.preview(t.text, ColorCodes.parse(t.from, 0x3DDC84), ColorCodes.parse(t.to, 0xB8F5C8), t.bold),
                    tx + 8, y + 5, 0xFFFFFFFF, true);
            final int idx = i;
            Ui.removeX(g, tx + w - 13, y + 5, () -> {
                if (idx < c.colorTemplates.size()) c.colorTemplates.remove(idx);
                FroschConfig.save();
            });
            Ui.hit(tx, y, tx + w - 16, y + 18, () -> {
                c.colorBold = t.bold;
                input.setValue(t.text);
                hexFrom.setValue(t.from);
                hexTo.setValue(t.to);
                FroschConfig.save();
            });
            tx += w + 6;
        }
        return y + 24;
    }

    private int colorRow(GuiGraphicsExtractor g, int y, String label, EditBox hexBox, Consumer<String> set) {
        Gfx.text(g, label, x1, y + 5, Gfx.MUTED);
        Ui.field(g, hexBox, x1 + 54, y, 70);
        int sx = x1 + 132;
        for (String hex : ColorCodes.PRESETS) {
            if (sx + 16 > x2) break;
            int rgb = ColorCodes.parse(hex, 0);
            Gfx.round(g, sx, y + 1, sx + 16, y + 17, 5, 0xFF000000 | rgb);
            Gfx.outline(g, sx, y + 1, sx + 16, y + 17, 5, Ui.over(sx, y + 1, sx + 16, y + 17) ? 0xFFFFFFFF : 0x40FFFFFF);
            Ui.hit(sx, y + 1, sx + 16, y + 17, () -> set.accept(hex));
            sx += 20;
        }
        return y + 24;
    }
}
