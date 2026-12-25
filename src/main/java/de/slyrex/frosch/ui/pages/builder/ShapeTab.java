package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.Shape;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Circles, balls, domes and more: the plan of one layer, the whole thing from the side, and how many blocks it needs. */
final class ShapeTab extends Part {
    private static final Shape.Kind[] KINDS = Shape.Kind.values();
    /** Cells have to be this big for lines between them, and for numbers in them. */
    private static final float LINES = 3.5f, NUMBERS = 8;

    private final ShapeView view = new ShapeView();
    private Shape shape;
    private int made, counted = -1;
    /** The straight pieces of the layer: the middle of each, and its length. That is what builders count. */
    private final List<float[]> pieces = new ArrayList<>();

    @Override
    public int draw(int x, int y, int w, int h) {
        BuilderSettings c = settings();
        update(c);
        int layer = Math.clamp(c.layer, 0, shape.h - 1), size = Math.max(130, Math.min(h - 26, Math.round(w * 0.44f)));
        plan(x, y, size, layer);
        layers(x, y + size + 6, size, layer);
        int sx = x + size + 12, side = w - size - 12, below = sizes(sx, y, side);
        boolean wide = side >= 290;
        int look = wide ? Math.clamp(h - (below - y) - 4, 120, 164) : Math.min(side, 150);
        BlockTones.Tone tone = BlockTones.of(c.block);
        view.draw(shape, layer, tone == null ? 0x9A9A9A : tone.rgb, sx, below, look);
        int end = wide ? details(sx + look + 10, below, side - look - 10, layer) : details(sx, below + look + 8, side, layer);
        return Math.max(y + size + 26, Math.max(end, below + look));
    }

    private static Shape.Kind kind() {
        return KINDS[Math.clamp(settings().shape, 0, KINDS.length - 1)];
    }

    private void update(BuilderSettings c) {
        int now = ((((c.shape * 128 + c.width) * 128 + c.depth) * 128 + c.height) * 16 + c.thickness) * 2 + (c.filled ? 1 : 0);
        if (shape != null && now == made) return;
        made = now;
        counted = -1;
        shape = new Shape(kind(), c.width, c.depth, c.height, Math.clamp(c.thickness, 1, 10), c.filled);
    }

    private void go(int layer) {
        settings().layer = Math.clamp(layer, 0, shape.h - 1);
        FroschConfig.save();
    }

    // ---------- the plan ----------

    private void plan(int x, int y, int size, int layer) {
        Gfx.round(x, y, x + size, y + size, 8, Gfx.WELL);
        float pixel = Gfx.pixel(), cell = (size - 14f) / Math.max(shape.w, shape.d);
        // whole pixels, so that all blocks look the same
        if (cell > 4 * pixel) cell = (float) Math.floor(cell / pixel) * pixel;
        float left = Gfx.snap(x + (size - cell * shape.w) / 2), top = Gfx.snap(y + (size - cell * shape.d) / 2), right = left + cell * shape.w, bottom = top + cell * shape.d;
        if (cell >= LINES) lines(left, top, right, bottom, cell, Gfx.STROKE_SOFT);
        if (layer > 0) rows(layer - 1, left, top, cell, Gfx.alpha(Gfx.ACCENT, 0.24f));
        rows(layer, left, top, cell, Gfx.ACCENT);
        if (cell >= LINES) lines(left, top, right, bottom, cell, Gfx.WELL);
        // the middle, where everybody starts to count
        float mx = left + cell * shape.w / 2, my = top + cell * shape.d / 2, t = pixel / 2;
        Gfx.fill(mx - t, y + 5, mx + t, y + size - 5, Gfx.alpha(Gfx.TEXT, 0.28f));
        Gfx.fill(x + 5, my - t, x + size - 5, my + t, Gfx.alpha(Gfx.TEXT, 0.28f));
        if (counted != layer) count(layer);
        if (cell >= NUMBERS) for (float[] p : pieces) Gfx.centered(true, Gfx.SMALL, String.valueOf((int) p[2]), left + p[0] * cell, top + p[1] * cell - 3.2f, Gfx.ON_ACCENT);
        if (!Ui.over(left, top, right, bottom)) return;
        int cx = (int) ((Ui.mouseX - left) / cell), cz = (int) ((Ui.mouseY - top) / cell);
        Gfx.outline(left + cx * cell, top + cz * cell, left + (cx + 1) * cell, top + (cz + 1) * cell, 0, 1, Gfx.TEXT);
        Ui.tooltip(spot(cx, layer, cz));
    }

    private static void lines(float left, float top, float right, float bottom, float cell, int color) {
        float t = Gfx.pixel() / 2;
        for (float x = left; x <= right + t; x += cell) Gfx.fill(x - t, top, x + t, bottom, color);
        for (float y = top; y <= bottom + t; y += cell) Gfx.fill(left, y - t, right, y + t, color);
    }

    private void rows(int layer, float left, float top, float cell, int color) {
        for (int z = 0; z < shape.d; z++) {
            int a = shape.start(layer, z), b = shape.hole(layer, z), w = shape.w;
            if (a >= w) continue;
            float y1 = top + z * cell, y2 = y1 + cell;
            boolean whole = 2 * b >= w;
            Gfx.fill(left + a * cell, y1, left + (whole ? w - a : b) * cell, y2, color);
            if (!whole) Gfx.fill(left + (w - b) * cell, y1, left + (w - a) * cell, y2, color);
        }
    }

    /** Finds the straight pieces with two blocks or more: first the rows, then the columns of blocks that stand alone in their row. */
    private void count(int layer) {
        counted = layer;
        pieces.clear();
        for (int z = 0; z < shape.d; z++) {
            for (int x = 0; x < shape.w; x++) {
                int n = row(x, layer, z);
                if (n > 1) pieces.add(new float[]{x + n / 2f, z + 0.5f, n});
                x += n;
            }
        }
        for (int x = 0; x < shape.w; x++) {
            for (int z = 0; z < shape.d; z++) {
                int n = 0;
                while (alone(x, layer, z + n)) n++;
                if (n > 1) pieces.add(new float[]{x + 0.5f, z + n / 2f, n});
                z += n;
            }
        }
    }

    /** How many blocks there are in a row from here on. */
    private int row(int x, int layer, int z) {
        int n = 0;
        while (shape.at(x + n, layer, z)) n++;
        return n;
    }

    private boolean alone(int x, int layer, int z) {
        return shape.at(x, layer, z) && !shape.at(x - 1, layer, z) && !shape.at(x + 1, layer, z);
    }

    /** "5 in a row, 2 left and 7 up from the middle" */
    private String spot(int x, int layer, int z) {
        String way = way(x, shape.w, "left", "right"), up = way(z, shape.d, "up", "down");
        String where = way.isEmpty() && up.isEmpty() ? "The middle" : way + (way.isEmpty() || up.isEmpty() ? "" : " and ") + up + " from the middle";
        if (!shape.at(x, layer, z)) return where;
        int from = x, first = z;
        while (shape.at(from - 1, layer, z)) from--;
        while (alone(x, layer, first - 1)) first--;
        int row = row(from, layer, z), column = 0;
        while (alone(x, layer, first + column)) column++;
        return (row > 1 ? row + " in a row, " : column > 1 ? column + " in a column, " : "") + where;
    }

    /** How far a block is from the middle. An even size has its middle between two blocks. */
    private static String way(int at, int size, String less, String more) {
        int far = size % 2 == 1 ? at - size / 2 : at < size / 2 ? at - size / 2 : at - size / 2 + 1;
        return far == 0 ? "" : Math.abs(far) + " " + (far < 0 ? less : more);
    }

    private void layers(int x, int y, int w, int layer) {
        if (shape.h == 1) {
            Gfx.smallCentered("Every number is a straight piece. Point at a block to see where it is.", x + w / 2f, y + 6, Gfx.DIM);
            return;
        }
        Ui.iconButton(x, y, 20, Icon.MINUS, "One layer down", () -> go(layer - 1));
        Ui.slider(x + 24, y, w - 48, "Layer", layer + 1, 1, shape.h, 1, " / " + shape.h, v -> go(v - 1));
        Ui.iconButton(x + w - 20, y, 20, Icon.PLUS, "Next layer", () -> go(layer + 1));
    }

    // ---------- the rest ----------

    /** How many blocks it needs, and what it is made of. */
    private int details(int x, int y, int w, int layer) {
        BuilderSettings c = settings();
        String stacks = Calc.formatStacks(shape.total);
        Gfx.text(true, 12, Gfx.clip(Calc.formatLong(shape.total) + " blocks", w, true, 12), x + 1, y + 1, Gfx.TEXT);
        Gfx.small(Gfx.clipSmall(stacks.isEmpty() ? "Less than a stack" : stacks, w), x + 1, y + 16, Gfx.MUTED);
        if (shape.h > 1) Gfx.small(Calc.formatLong(shape.layer(layer)) + " in this layer", x + 1, y + 26, Gfx.MUTED);
        y = Ui.toggle(x, y + 38, w, "Filled", c.filled, v -> c.filled = v);
        if (!c.filled) y = Ui.stepper(x, y, w, "Wall", Math.clamp(c.thickness, 1, 10), 1, 10, v -> {
            c.thickness = v;
            FroschConfig.save();
        });
        y = block(x, y, w, "Built with", c.block, false, id -> c.block = id);
        Ui.button(x, y, w, 20, Icon.PLUS, "Shopping list", () -> {
            Shopping.add(c.block, shape.total);
            Ui.note("Added");
        });
        return y + 24;
    }

    /** The kind of the shape, and how big it is. */
    private int sizes(int x, int y, int w) {
        BuilderSettings c = settings();
        int at = x;
        for (Shape.Kind k : KINDS) {
            if (at > x && at + Gfx.width(k.title) + 16 > x + w) {
                at = x;
                y += 20;
            }
            at = Ui.chip(at, y, k.title, k == kind(), () -> {
                c.shape = k.ordinal();
                // half a ball is what most people want for a dome
                if (k == Shape.Kind.DOME) c.height = (c.width + 1) / 2;
                go(0);
            });
        }
        y += 24;
        Shape.Kind kind = kind();
        y = size(x, y, w, kind.deep() || kind.high() ? "Width" : "Size", c.width, Shape.MIN, v -> c.width = v);
        if (kind.deep()) y = size(x, y, w, "Depth", c.depth, Shape.MIN, v -> c.depth = v);
        if (kind.high()) y = size(x, y, w, "Height", c.height, 1, v -> c.height = v);
        return y + 2;
    }

    /** A slider for big steps, with two buttons for single blocks. */
    private static int size(int x, int y, int w, String label, int value, int min, IntConsumer set) {
        int now = Math.clamp(value, min, Shape.MAX);
        IntConsumer save = v -> {
            set.accept(Math.clamp(v, min, Shape.MAX));
            FroschConfig.save();
        };
        Ui.slider(x, y, w - 44, label, now, min, Shape.MAX, 1, "", save);
        Ui.iconButton(x + w - 41, y, 20, Icon.MINUS, "One less", () -> save.accept(now - 1));
        Ui.iconButton(x + w - 20, y, 20, Icon.PLUS, "One more", () -> save.accept(now + 1));
        return y + Ui.ROW + Ui.GAP;
    }
}
