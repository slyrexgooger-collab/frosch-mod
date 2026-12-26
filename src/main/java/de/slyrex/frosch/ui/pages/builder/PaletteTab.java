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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** The blocks that come closest to a color, and small palettes that go well with it. */
final class PaletteTab extends Part {
    private static final String[] NAMES = {"Light to dark", "Similar colors", "Contrast"};
    private static final int LINE = 26, FIVE = 5;

    private List<Tone> near = List.of(), from;
    private final List<List<Tone>> palettes = new ArrayList<>();
    private int made;
    private String hex = "";

    @Override
    public int draw(int x, int y, int w, int h) {
        if (!BlockTones.ready()) return loading(x, y, w);
        BuilderSettings c = settings();
        make(c);
        int left = Math.clamp(w * 2 / 5, 150, 236), right = x + left + 12;
        return Math.max(color(x, y, left, c), blocks(right, y, w - left - 12, h));
    }

    private void make(BuilderSettings c) {
        int now = Objects.hash(c.color, c.kinds);
        if (now == made && from == BlockTones.all()) return;
        made = now;
        from = BlockTones.all();
        hex = String.format(Locale.ROOT, "#%06X", c.color & 0xFFFFFF);
        float[] lab = BlockTones.lab(c.color);
        near = BlockTones.near(lab, c.kinds, 16, List.of());
        float l = lab[0], a = lab[1], b = lab[2];
        float[][] shades = new float[FIVE][], similar = new float[FIVE][];
        for (int i = 0; i < FIVE; i++) {
            // the middle one is the color itself, the others go to both sides
            int k = i - FIVE / 2;
            double turn = Math.toRadians(24 * k);
            shades[i] = new float[]{Math.clamp(l - 0.11f * k, 0.08f, 0.98f), a * 0.95f, b * 0.95f};
            similar[i] = new float[]{l + 0.02f * k, (float) (a * Math.cos(turn) - b * Math.sin(turn)), (float) (a * Math.sin(turn) + b * Math.cos(turn))};
        }
        float[][] contrast = {{l, a, b}, {Math.max(0.1f, l - 0.16f), a, b}, {l > 0.6f ? 0.3f : 0.9f, a * 0.1f, b * 0.1f}, {l, -a, -b}, {Math.max(0.1f, l - 0.16f), -a, -b}};
        palettes.clear();
        for (float[][] wishes : new float[][][]{shades, similar, contrast}) {
            List<Tone> row = new ArrayList<>();
            for (float[] wish : wishes) row.addAll(BlockTones.near(wish, c.kinds, 1, row));
            palettes.add(row);
        }
    }

    private int color(int x, int y, int w, BuilderSettings c) {
        int on = Gfx.luminance(c.color) > 0.45f ? 0xE0000000 : 0xF0FFFFFF;
        float a = Anim.on(Anim.id("paletteColor"), Ui.over(x, y, x + w, y + 50));
        Gfx.round(x, y, x + w, y + 50, 8, 0xFF000000 | c.color);
        Gfx.outline(x, y, x + w, y + 50, 8, Gfx.lerpColor(Gfx.STROKE, Gfx.ACCENT, a));
        Gfx.text(true, 13, hex, x + 12, y + 13, on);
        Gfx.small("Click to pick a color", x + 12, y + 30, Gfx.alpha(on, 0.8f));
        int under = y + 54;
        Ui.hit(x, y, x + w, y + 50, () -> Ui.pick(c.color, x, under, v -> c.color = v));
        y = Ui.color(x, y + 56, w, "Color", c.color, Gfx.ACCENTS, v -> c.color = v);
        y = block(x, y, w, "Or the color of a block", c.sample, false, id -> take(BlockTones.of(id)));
        y = kinds(x, y, w);
        return Gfx.wrapSmall("Click a block to go on with its color. A right click puts a stack of it on the shopping list.", x + 1, y + 3, w - 4, Gfx.DIM) + 4;
    }

    private static void take(Tone t) {
        settings().color = t.rgb;
        settings().sample = t.id;
        FroschConfig.save();
    }

    private int blocks(int x, int y, int w, int h) {
        y = Ui.section(x, y, w, "Closest blocks");
        if (near.isEmpty()) return Gfx.wrapSmall("No block fits. Switch on more kinds of blocks.", x + 1, y + 2, w - 4, Gfx.MUTED) + 4;
        int cols = w >= 260 ? 2 : 1, half = (w - 6 * (cols - 1)) / cols, rows = Math.min((near.size() + cols - 1) / cols, Math.max(4, (h - 90) / LINE));
        float[] lab = BlockTones.lab(settings().color);
        for (int i = 0; i < Math.min(near.size(), rows * cols); i++) {
            Tone t = near.get(i);
            int bx = x + i / rows * (half + 6), by = y + i % rows * LINE;
            // 0.02 can hardly be seen, and with 0.33 nothing is left of the color
            String fits = Math.max(0, Math.round(100 - 300 * t.fit(lab))) + " %";
            Ui.surface(Anim.id("paletteNear", i), bx, by, bx + half, by + LINE - 4, 5, false);
            Faces.draw(t, bx + 3, by + 3, bx + 19, by + 19);
            Gfx.text(Gfx.clip(t.name, half - 56), bx + 25, by + 7, Gfx.TEXT);
            Gfx.smallRight(fits, bx + half - 7, by + 8, Gfx.MUTED);
            act(t, bx, by, bx + half, by + LINE - 4);
        }
        y += rows * LINE + 6;
        int third = (w - 16) / 3, size = third / FIVE;
        for (int p = 0; p < palettes.size(); p++) {
            int px = x + p * (third + 8);
            List<Tone> row = palettes.get(p);
            Gfx.small(Gfx.clipSmall(NAMES[p], third - 14), px + 1, y + 2, Gfx.MUTED);
            for (int i = 0; i < row.size(); i++) {
                Tone t = row.get(i);
                float bx = px + i * size, a = Anim.on(Anim.id("palette" + p, i), Ui.over(bx, y + 13, bx + size, y + 13 + size));
                Faces.draw(t, bx, y + 13, bx + size, y + 13 + size);
                if (a > 0.01f) Gfx.outline(bx, y + 13, bx + size, y + 13 + size, 0, 1, Gfx.alpha(Gfx.ACCENT, a));
                Ui.tip(bx, y + 13, bx + size, y + 13 + size, t.name);
                act(t, bx, y + 13, bx + size, y + 13 + size);
            }
            Ui.iconButton(px + size * FIVE - 12, y - 1, 12, Icon.PLUS, "A stack of each on the shopping list", () -> {
                for (Tone t : row) Shopping.add(t.id, 64);
                Ui.note("Added");
            });
        }
        return y + 15 + size;
    }

    private static void act(Tone t, float x1, float y1, float x2, float y2) {
        Ui.hit(x1, y1, x2, y2, () -> take(t));
        Ui.hitRight(x1, y1, x2, y2, () -> {
            Shopping.add(t.id, 64);
            Ui.note("Added");
        });
    }
}
