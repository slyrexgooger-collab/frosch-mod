package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Page;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The RingSmp server rules. */
public class RulesPage extends Page {
    private static final String[] RULES = {
            "No hacks or cheat clients", "No movement mods", "No inventory mods",
            "No health displays", "No radar", "No freecam", "No auto placing",
            "No harmful macros or scripts", "No bug abuse", "No dupe methods",
            "No real money trading", "No rewards for invites", "No cross server trading",
            "No searching or using the seed",
    };

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        int half = half();
        for (int i = 0; i < RULES.length; i++) {
            int x = x1 + (i < 7 ? 0 : half + 8);
            int yy = y + (i % 7) * 22;
            Gfx.round(g, x, yy, x + half, yy + 19, 6, Gfx.CARD);
            Gfx.circle(g, x + 10, yy + 9, 3, Gfx.ACCENT);
            Gfx.text(g, Gfx.clip(RULES[i], half - 26), x + 20, yy + 6, Gfx.TEXT);
        }
        y += 7 * 22 + 8;
        return Gfx.wrap(g, "The Frosch Mod has none of these features: no macros, no radar, no freecam, no inventory "
                + "or movement mods and no health display of other players. X-ray, fullbright and health packs are blocked "
                + "in the pack search. Messages and commands are only sent when you click or press Enter yourself.",
                x1, y, w(), Gfx.MUTED);
    }
}
