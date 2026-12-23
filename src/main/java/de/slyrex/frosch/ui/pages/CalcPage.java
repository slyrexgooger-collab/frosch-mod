package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Calculator;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;

/** The calculator with its keys, and everything that was calculated. */
public class CalcPage extends Page {
    @Override
    public boolean enter() {
        Calculator.equals();
        return true;
    }

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int left = Math.min(250, w() * 55 / 100), keyH = Math.max(13, Math.min(27, (bottom - top - 70) / 5 - Calculator.GAP));
        int yl = Calculator.display(x1, y, left);
        yl = Calculator.keys(x1, yl, left, keyH, 1);
        yl = Calculator.functions(x1, yl, left, null, null, null);
        int x = x1 + left + 10, w = x2 - x;
        int yr = Ui.toggle(x, y, w, "Also next to chests", "The calculator you can unfold next to your inventory also shows up in chests and server menus", c.calcChests, v -> c.calcChests = v);
        yr = Ui.section(x, yr, w, "Last results", "Clear", () -> {
            c.calcHistory.clear();
            FroschConfig.save();
        });
        return Math.max(yl, Calculator.history(x, yr, w, 30));
    }
}
