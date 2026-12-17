package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

/** Small pieces several pages share. */
final class PageUtil {
    private PageUtil() {
    }

    /** Text box with an Add button, then the words as removable chips. */
    static int wordList(GuiGraphicsExtractor g, int x1, int x2, int y, EditBox input, List<String> list) {
        Ui.field(g, input, x1, y, x2 - x1 - 96);
        Ui.primary(g, x2 - 90, y, 90, 18, "Add", () -> addWord(input, list));
        y += 24;
        if (list.isEmpty()) {
            Gfx.text(g, "Empty.", x1 + 2, y + 2, Gfx.DIM);
            return y + 14;
        }
        int x = x1;
        for (int i = 0; i < list.size(); i++) {
            String w = list.get(i);
            int cw = Gfx.width(w) + 26;
            if (x + cw > x2) {
                x = x1;
                y += 20;
            }
            Gfx.pill(g, x, y, x + cw, y + 16, Gfx.CARD_HOVER);
            Gfx.text(g, w, x + 8, y + 4, Gfx.TEXT);
            final int idx = i;
            Ui.removeX(g, x + cw - 12, y + 4, () -> {
                if (idx < list.size()) list.remove(idx);
                FroschConfig.save();
            });
            x += cw + 5;
        }
        return y + 22;
    }

    static boolean addWord(EditBox input, List<String> list) {
        if (input == null) return false;
        String t = input.getValue().trim();
        if (t.isEmpty()) return false;
        for (String s : list) {
            if (s.equalsIgnoreCase(t)) {
                input.setValue("");
                return true;
            }
        }
        list.add(t);
        FroschConfig.save();
        input.setValue("");
        return true;
    }

    /** Opens a web page after Minecraft's own "open this link?" question. */
    static void openUrl(Screen parent, String url) {
        ConfirmLinkScreen.confirmLinkNow(parent, java.net.URI.create(url));
    }

    static int nextStep(int[] steps, int value) {
        for (int s : steps) if (s > value) return s;
        return steps[0];
    }

    /** Splits text into lines that fit into w pixels. */
    static List<String> lines(String text, int w) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (Gfx.width(test) > w && !line.isEmpty()) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (!line.isEmpty()) out.add(line.toString());
        if (out.isEmpty()) out.add("");
        return out;
    }
}
