package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.function.Consumer;

/** Small pieces several pages share. */
final class PageUtil {
    private PageUtil() {
    }

    /** Text field with an Add button, then the words as chips that can be removed. */
    static int words(int x, int y, int w, TextField input, List<String> list, String empty) {
        Runnable add = () -> addWord(input, list);
        input.enter(add).draw(x, y, w - 56);
        Ui.primary(x + w - 50, y, 50, 18, "Add", add);
        return chips(x, y + 24, w, list, empty, null, i -> list.remove((int) i));
    }

    /** Chips in rows. A click on the text runs pick (may be null), the small x runs remove. */
    static int chips(int x, int y, int w, List<String> list, String empty, Consumer<Integer> pick, Consumer<Integer> remove) {
        if (list.isEmpty()) {
            Gfx.small(empty, x + 2, y + 4, Gfx.DIM);
            return y + 16;
        }
        float cx = x;
        for (int i = 0; i < list.size(); i++) {
            String text = Gfx.clip(list.get(i), w - 30);
            float cw = Gfx.width(text) + 26;
            if (cx + cw > x + w && cx > x) {
                cx = x;
                y += 20;
            }
            int n = i;
            float a = Anim.on(Anim.id("word" + list.get(i), y), Ui.over(cx, y, cx + cw, y + 16));
            Gfx.pill(cx, y, cx + cw, y + 16, Gfx.lerpColor(Gfx.CARD, Gfx.CARD_HOVER, a));
            Gfx.text(text, cx + 8, y + 4, Gfx.TEXT);
            if (pick != null) Ui.hit(cx, y, cx + cw, y + 16, () -> pick.accept(n));
            Ui.remove(cx + cw - 10, y + 8, () -> {
                if (n < list.size()) remove.accept(n);
                FroschConfig.save();
            });
            cx += cw + 4;
        }
        return y + 22;
    }

    static void addWord(TextField input, List<String> list) {
        String t = input.trimmed();
        if (t.isEmpty()) return;
        if (list.stream().noneMatch(t::equalsIgnoreCase)) list.add(t);
        FroschConfig.save();
        input.clear();
        Ui.focus(input);
    }

    /** Opens a web page after Minecraft's own "open this link?" question. */
    static void openUrl(Screen parent, String url) {
        ConfirmLinkScreen.confirmLinkNow(parent, java.net.URI.create(url));
    }
}
