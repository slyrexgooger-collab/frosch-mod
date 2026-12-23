package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** Finds pages while typing; opens with Ctrl+F or by just starting to type. */
final class SearchPopup implements Ui.Popup {
    private static final int WIDTH = 236, LINE = 22, MAX = 6;

    private final FroschScreen screen;
    private final TextField field = new TextField("Search a page", 40, s -> find()).icon(Icon.SEARCH).enter(this::go);
    private List<Module> found = new ArrayList<>();
    private int chosen;

    SearchPopup(FroschScreen screen, String start) {
        this.screen = screen;
        field.set(start);
        find();
        Ui.focus(field);
    }

    private void find() {
        found = Module.search(field.trimmed(), MAX);
        chosen = 0;
    }

    private void go() {
        if (!found.isEmpty()) pick(found.get(chosen));
    }

    private void pick(Module m) {
        Ui.closePopup();
        Ui.focus(null);
        screen.open(m);
    }

    @Override
    public boolean key(KeyEvent e) {
        int step = e.key() == InputConstants.KEY_DOWN ? 1 : e.key() == InputConstants.KEY_UP ? -1 : 0;
        if (step == 0 || found.isEmpty()) return false;
        chosen = Math.floorMod(chosen + step, found.size());
        return true;
    }

    @Override
    public int width() {
        return WIDTH;
    }

    @Override
    public int height() {
        return 34 + Math.max(1, found.size()) * LINE;
    }

    @Override
    public void draw(int x, int y) {
        field.draw(x + 7, y + 7, WIDTH - 14);
        int ry = y + 30;
        if (found.isEmpty()) {
            Gfx.smallCentered("Nothing found", x + WIDTH / 2f, ry + 7, Gfx.MUTED);
            return;
        }
        float at = Anim.to("searchAt", chosen, 22);
        Gfx.round(x + 5, ry + at * LINE, x + WIDTH - 5, ry + at * LINE + LINE - 2, 6, Gfx.ACCENT_BG);
        for (int i = 0; i < found.size(); i++) {
            Module m = found.get(i);
            int ly = ry + i * LINE;
            if (Ui.over(x + 5, ly, x + WIDTH - 5, ly + LINE) && Ui.moved()) chosen = i;
            Gfx.item(m.stack(), x + 11, ly + 3, 14);
            Gfx.text(Gfx.clip(m.title, 130), x + 31, ly + 6, Gfx.TEXT);
            Gfx.smallRight(m.tab.title, x + WIDTH - 12, ly + 7, Gfx.MUTED);
            Ui.hit(x + 5, ly, x + WIDTH - 5, ly + LINE, () -> pick(m));
        }
    }
}
