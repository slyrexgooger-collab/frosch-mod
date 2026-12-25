package de.slyrex.frosch.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** Finds pages and single settings while typing; opens with Ctrl+F or by just starting to type. */
final class SearchPopup implements Ui.Popup {
    private static final int WIDTH = 236, LINE = 22, MAX = 7;

    private final FroschScreen screen;
    private final TextField field = new TextField("Search a page or a setting", 40, s -> find()).icon(Icon.SEARCH).enter(this::go);
    /** Pages first, then settings; a page has no label. */
    private List<Finder.Found> found = new ArrayList<>();
    private int chosen;

    SearchPopup(FroschScreen screen, String start) {
        this.screen = screen;
        field.set(start);
        find();
        Ui.focus(field);
    }

    private void find() {
        List<Finder.Found> settings = Finder.search(field.trimmed(), 5);
        found = new ArrayList<>();
        for (Module m : Module.search(field.trimmed(), MAX - Math.min(3, settings.size()))) found.add(new Finder.Found(m, 0, null));
        for (Finder.Found f : settings) if (found.size() < MAX) found.add(f);
        chosen = 0;
    }

    private void go() {
        if (!found.isEmpty()) pick(found.get(chosen));
    }

    private void pick(Finder.Found f) {
        Ui.closePopup();
        Ui.focus(null);
        Finder.want(f.label() == null ? null : f);
        screen.open(f.page());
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
            Finder.Found f = found.get(i);
            Module m = f.page();
            int ly = ry + i * LINE;
            if (Ui.over(x + 5, ly, x + WIDTH - 5, ly + LINE) && Ui.moved()) chosen = i;
            // a setting shows the page it is on
            String where = f.label() == null ? m.tab.title : m.title;
            float room = WIDTH - 50 - Gfx.smallWidth(where);
            if (f.label() == null) Gfx.item(m.stack(), x + 11, ly + 3, 14);
            else Icon.SLIDERS.draw(x + 18, ly + 10, 9, Gfx.MUTED);
            Gfx.text(Gfx.clip(f.label() == null ? m.title : f.label(), room), x + 31, ly + 6, Gfx.TEXT);
            Gfx.smallRight(where, x + WIDTH - 12, ly + 7, Gfx.MUTED);
            Ui.hit(x + 5, ly, x + WIDTH - 5, ly + LINE, () -> pick(f));
        }
    }
}
