package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.Shape;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.Ui;
import de.slyrex.frosch.ui.pages.builder.Part;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Small tools for builders: circles and domes, block colors, portals, amounts and a shopping list. */
public class BuilderPage extends Page {
    private static final String[] TABS = {"Shapes", "Gradient", "Palette", "Portals", "Amounts", "Shopping list"};
    private static final int CARD = 9;
    /** The blocks of a small circle for the card, in the order they are built. */
    private static final List<int[]> CIRCLE = circle();

    private final Part[] parts = Part.all();
    private final Scroll list = new Scroll();

    public BuilderPage() {
        BlockTones.load();
    }

    @Override
    public boolean fixedLayout() {
        return true;
    }

    @Override
    public int render(int y) {
        BuilderSettings c = FroschConfig.get().builder;
        int tab = Math.clamp(c.tab, 0, TABS.length - 1), top = Ui.tabs("builderTabs", x1, y, w(), TABS, tab, i -> {
            c.tab = i;
            list.top();
            FroschConfig.save();
        });
        int start = list.begin(x1, top, x2, bottom);
        // the scroll bar gets the last pixels
        list.end(start, parts[tab].draw(x1, start, w() - 5, bottom - top));
        return bottom;
    }

    private static List<int[]> circle() {
        Shape shape = new Shape(Shape.Kind.CIRCLE, CARD, CARD, 1, 1, false);
        List<int[]> out = new ArrayList<>();
        for (int z = 0; z < CARD; z++) for (int x = 0; x < CARD; x++) if (shape.at(x, 0, z)) out.add(new int[]{x, z});
        out.sort(Comparator.comparingDouble(p -> Math.atan2(p[0] - CARD / 2, p[1] - CARD / 2)));
        return out;
    }

    /** The small moving picture on the card of this page: a circle that is built block by block. t are seconds, lift goes to 1 while the mouse is on the card. */
    public static void card(float x1, float y1, float x2, float y2, float t, float lift) {
        float size = Math.min(x2 - x1, y2 - y1) * 0.92f, cell = size / CARD, left = (x1 + x2 - size) / 2, top = (y1 + y2 - size) / 2;
        // half a second for the empty place, two to build, two to look at it
        float now = t % 4.5f, gone = 1 - Anim.clamp((now - 4.2f) / 0.3f);
        for (int i = 0; i < CIRCLE.size(); i++) {
            float in = Anim.clamp((now - 0.3f - i * 0.075f) / 0.18f) * gone, x = left + CIRCLE.get(i)[0] * cell, y = top + CIRCLE.get(i)[1] * cell - (1 - in) * 5;
            float edge = cell * 0.14f;
            Gfx.fill(x, y, x + cell - 0.5f, y + cell - 0.5f, Gfx.alpha(Gfx.ACCENT, in));
            Gfx.fill(x, y + cell - 0.5f - edge, x + cell - 0.5f, y + cell - 0.5f, Gfx.alpha(0xFF000000, 0.28f * in));
            Gfx.fill(x, y, x + cell - 0.5f, y + edge, Gfx.alpha(0xFFFFFFFF, 0.25f * in));
        }
        float item = size * (0.36f + 0.05f * lift);
        Gfx.item(Module.BUILDER.stack(), (x1 + x2 - item) / 2, (y1 + y2 - item) / 2 + (float) Math.sin(t * 2), item);
    }
}
