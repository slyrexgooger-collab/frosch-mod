package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.config.HomeSettings.Tile;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Ui;

import java.time.LocalTime;
import java.util.List;

/** Start page: the figure of the player and everything else the player puts on it. */
public class HomePage extends Page {
    private final HomeGrid grid = new HomeGrid();
    private final HomeMe me = new HomeMe();
    private final HomeSwitches switches = new HomeSwitches();
    private final LookCards cards = new LookCards();
    private boolean editLooks;
    /** The look that is being changed; it fills the page. */
    private LookEditor editor;
    /** Not null while the parts are moved around. */
    private HomeEdit edit;

    @Override
    public boolean fixedLayout() {
        return editor != null;
    }

    @Override
    public int render(int y) {
        if (editor != null) {
            editor.render(x1, y, x2, bottom);
            return bottom;
        }
        y = edit != null ? edit.bar(x1, y, w()) : greeting(y);
        if (StarterPacks.busy()) y = packs(y);
        List<Tile> tiles = HomeGrid.mine();
        if (tiles.isEmpty()) return Ui.empty(x1, y, w(), Icon.GRID, edit != null ? "Click on something above to add it" : "Click on Edit page and pick what you want here");
        grid.lay(tiles, w(), this::height);
        if (edit != null) edit.draw(tiles, grid, x1, y, w());
        else for (int i = 0; i < tiles.size(); i++) {
            int[] b = grid.boxes.get(i);
            if (Ui.visible(y + b[1], y + b[1] + b[3])) part(HomeWidget.of(tiles.get(i).id), Math.min(HomeGrid.columns(w()), tiles.get(i).cols), x1 + b[0], y + b[1], b[2], b[3]);
        }
        return y + grid.height;
    }

    private int greeting(int y) {
        int hour = LocalTime.now().getHour();
        String hello = hour >= 5 && hour < 12 ? "Good morning, " : hour >= 12 && hour < 18 ? "Good afternoon, " : "Good evening, ";
        Gfx.bold(Gfx.clipBold(hello + mc().getUser().getName(), w() - 80), x1 + 1, y + 2, Gfx.TEXT);
        HomeWidgets.link("page", "Edit page", Icon.PENCIL, x2, y - 1, () -> {
            switches.stop();
            editLooks = false;
            edit = new HomeEdit(this::part, this::height, () -> edit = null);
        });
        return y + 18;
    }

    /** Shows what is being downloaded right now. */
    private int packs(int y) {
        Ui.card(x1, y, x2, y + 24);
        Ui.spinner(x1 + 13, y + 12, 4);
        Gfx.small(Gfx.clipSmall(StarterPacks.activity(), w() / 2f), x1 + 24, y + 9, Gfx.MUTED);
        Ui.progress(x1 + w() * 0.6f, y + 11, w() * 0.4f - 12, StarterPacks.activityProgress());
        return y + 32;
    }

    private int height(HomeWidget part, int cols) {
        return part == HomeWidget.SWITCHES ? switches.height(cols) : LookCards.height(cols, editLooks);
    }

    private void part(HomeWidget part, int cols, int x, int y, int w, int h) {
        switch (part) {
            case ME -> me.draw(s, x, y, x + w, y + h);
            case SWITCHES -> switches.draw(s, x, y, w, cols);
            case LOOKS -> looks(x, y, w, cols);
            default -> part.painter.draw(s, x, y, x + w, y + h);
        }
    }

    private void looks(int x, int y, int w, int cols) {
        Ui.section(x, y, w, "Looks");
        // only as many links as there is room for
        float right = HomeWidgets.link("looks", editLooks ? "Done" : "Edit", editLooks ? Icon.CHECK : Icon.PENCIL, x + w, y, () -> editLooks = !editLooks);
        if (cols > 1) right = HomeWidgets.link("packs", "All packs", Icon.NEXT, right, y, () -> s.open(Module.PACKS));
        if (cols > 1 && MyLooks.canUndo()) right = HomeWidgets.link("undo", "Undo", Icon.UNDO, right, y, MyLooks::undo);
        if (cols > 2 && editLooks) HomeWidgets.link("ready", "Bring back the ready-made ones", Icon.REFRESH, right, y, MyLooks::restoreReady);
        cards.draw(x, y + LookCards.HEAD, w, cols, editLooks, this::change);
    }

    private void change(Look look) {
        editor = new LookEditor(look, () -> {
            editor = null;
            FroschConfig.save();
        });
    }
}
