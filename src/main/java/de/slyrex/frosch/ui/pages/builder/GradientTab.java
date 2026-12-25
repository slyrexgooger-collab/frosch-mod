package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.BlockTones.Tone;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Even steps from one block to another, shown as a wall of real blocks. */
final class GradientTab extends Part {
    private static final int CELL = BlockTones.SIZE;
    private static final String[] WAYS = {"Across", "Up"};

    private final Picture wall = new Picture("wall");
    /** Which step every block of the wall belongs to. */
    private int[] cells = {};
    /** Blocks the player clicked away; the next best one takes their place. */
    private final Set<String> unwanted = new HashSet<>();
    private List<Tone> steps = List.of(), from;
    private String made = "", painted = "";

    @Override
    public int draw(int x, int y, int w, int h) {
        if (!BlockTones.ready()) return loading(x, y, w);
        BuilderSettings c = settings();
        int start = y, half = (w - 28) / 2, third = (w - 16) / 3;
        block(x, y, half, "First block", c.from, false, id -> {
            c.from = id;
            unwanted.clear();
        });
        Ui.iconButton(x + half + 4, y + 2, 20, Icon.REFRESH, "Swap the two", () -> {
            String first = c.from;
            c.from = c.to;
            c.to = first;
            FroschConfig.save();
        });
        y = block(x + half + 28, y, w - half - 28, "Last block", c.to, false, id -> {
            c.to = id;
            unwanted.clear();
        });
        Ui.slider(x, y, third, "Steps", Math.clamp(c.steps, 3, 16), 3, 16, 1, "", v -> c.steps = v);
        Ui.choice(x + third + 8, y, third, "Direction", WAYS, c.upwards ? 1 : 0, v -> c.upwards = v == 1);
        y = Ui.toggle(x + 2 * (third + 8), y, w - 2 * (third + 8), "Mixed edges", "Neighboring blocks are mixed, so that the steps are hard to see.", c.mixed, v -> c.mixed = v);
        y = kinds(x, y, w) + 2;
        make(c);
        y = wall(x, y, w, Math.max(4, (h - (y - start) - 66) / CELL), c) + 6;
        y = strip(x, y, w) + 6;
        String few = steps.size() < c.steps ? "Only " + steps.size() + " blocks fit between these two. More kinds of blocks give more steps." : "Click a step to get another block for it.";
        Gfx.wrapSmall(few, x + 1, y + 2, w - 222, steps.size() < c.steps ? Gfx.GOLD : Gfx.MUTED);
        Ui.button(x + w - 212, y, 100, 20, Icon.COPY, "Copy names", () -> Ui.copy(steps.stream().map(t -> t.name).collect(Collectors.joining(", "))));
        Ui.button(x + w - 104, y, 104, 20, Icon.PLUS, "Shopping list", () -> {
            for (Tone t : steps) Shopping.add(t.id, 64);
            Ui.note("A stack of each");
        });
        return y + 24;
    }

    private void make(BuilderSettings c) {
        String now = c.from + c.to + c.steps + "/" + c.kinds + unwanted;
        if (now.equals(made) && from == BlockTones.all()) return;
        made = now;
        from = BlockTones.all();
        painted = "";
        steps = BlockTones.gradient(BlockTones.of(c.from), BlockTones.of(c.to), Math.clamp(c.steps, 3, 16), c.kinds, unwanted);
    }

    private int wall(int x, int y, int w, int rows, BuilderSettings c) {
        int cols = w / CELL;
        String now = cols + "x" + rows + c.upwards + c.mixed;
        if (!now.equals(painted)) {
            painted = now;
            cells = new int[cols * rows];
            wall.start(cols * CELL, rows * CELL);
            for (int i = 0; i < cells.length; i++) {
                int col = i % cols, row = i / cols, n = steps.size();
                float at = (c.upwards ? (rows - row - 0.5f) / rows : (col + 0.5f) / cols) * n;
                // mixed: the nearer the next step is, the more of its blocks are there already
                if (c.mixed) at += noise(col, row) - 0.5f;
                cells[i] = Math.clamp((int) Math.floor(at), 0, n - 1);
                Faces.paint(wall, steps.get(cells[i]), col * CELL, row * CELL);
            }
            wall.done();
        }
        float left = Gfx.snap(x + (w - cols * CELL) / 2f), right = left + cols * CELL;
        wall.show(left, y, right, y + rows * CELL);
        if (Ui.over(left, y, right, y + rows * CELL)) {
            int col = Math.clamp((int) ((Ui.mouseX - left) / CELL), 0, cols - 1), row = Math.clamp((int) ((Ui.mouseY - y) / CELL), 0, rows - 1);
            Gfx.outline(left + col * CELL, y + row * CELL, left + (col + 1) * CELL, y + (row + 1) * CELL, 0, 1, Gfx.ACCENT);
            Ui.tooltip(steps.get(cells[row * cols + col]).name);
        }
        return y + rows * CELL;
    }

    /** A number from 0 to 1 that looks random, but is always the same for the same place. */
    private static float noise(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65536f;
    }

    private int strip(int x, int y, int w) {
        int n = steps.size(), size = Math.min(30, (w + 4) / n - 4);
        float left = x + (w - n * (size + 4) + 4) / 2f;
        for (int i = 0; i < n; i++) {
            Tone t = steps.get(i);
            boolean end = i == 0 || i == n - 1;
            float tx = left + i * (size + 4), a = Anim.on(Anim.id("gradientStep", i), Ui.over(tx, y, tx + size, y + size)), up = end ? 0 : 1.5f * a;
            Faces.draw(t, tx, y - up, tx + size, y + size - up);
            Gfx.outline(tx - 0.5f, y - up - 0.5f, tx + size + 0.5f, y + size - up + 0.5f, 1, 1, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
            Ui.tip(tx, y, tx + size, y + size, t.name);
            if (!end) Ui.hit(tx, y, tx + size, y + size, () -> unwanted.add(t.id));
        }
        return y + size;
    }
}
