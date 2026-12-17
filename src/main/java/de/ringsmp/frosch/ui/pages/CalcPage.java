package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.Calc;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

import java.util.ArrayList;
import java.util.List;

/** Calculator with k, m and b. */
public class CalcPage extends Page {
    private static String text = "";
    private static final List<String> HISTORY = new ArrayList<>();
    private EditBox input;
    private String result = "";
    private boolean error;

    @Override
    public void init() {
        input = box("e.g. 10m / 64 or 3.5k*12", 120, this::update);
        input.setValue(text);
        update(text);
        input.setFocused(true);
        s.setFocused(input);
    }

    private void update(String t) {
        text = t;
        if (t.isBlank()) {
            result = "";
            error = false;
            return;
        }
        try {
            double v = Calc.eval(t);
            result = Calc.formatLong(v) + "   (" + Calc.formatShort(v) + ")";
            error = false;
        } catch (Exception e) {
            result = "Invalid input";
            error = true;
        }
    }

    @Override
    public boolean enter() {
        if (input == null || !input.isFocused()) return false;
        if (!error && !result.isEmpty()) {
            HISTORY.add(text + " = " + result);
            if (HISTORY.size() > 10) HISTORY.remove(0);
        }
        return true;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        Ui.field(g, input, x1, y, w());
        y += 26;
        Gfx.glass(g, x1, y, x2, y + 34, 8, 0x40000000, Gfx.STROKE_SOFT);
        Gfx.big(g, Gfx.clip(result.isEmpty() ? "= …" : "= " + result, Math.round((w() - 24) / 1.4f)), x1 + 12, y + 11, 1.4f,
                error ? Gfx.RED : Gfx.ACCENT);
        y += 42;
        Gfx.text(g, "Shortcuts: k = thousand · m = million · b = billion · Enter saves", x1, y, Gfx.DIM);
        y += 16;
        for (int i = HISTORY.size() - 1; i >= 0; i--) {
            Gfx.text(g, HISTORY.get(i), x1 + 2, y, Gfx.MUTED);
            y += 12;
        }
        return y;
    }
}
