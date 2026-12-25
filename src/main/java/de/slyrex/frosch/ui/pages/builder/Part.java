package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Ui;

import java.util.function.Consumer;

/** One of the builder tools, a tab of the builder page. */
public abstract class Part {
    /** All tools, in the order of the tabs. */
    public static Part[] all() {
        return new Part[]{new ShapeTab(), new GradientTab(), new PaletteTab(), new PortalTab(), new AmountTab(), new ListTab()};
    }

    /** Draws the tool and returns the y of its end. h is the height that can be seen without scrolling. */
    public abstract int draw(int x, int y, int w, int h);

    static BuilderSettings settings() {
        return FroschConfig.get().builder;
    }

    /** A row with a block (or any item) that opens the list of all of them. */
    static int block(int x, int y, int w, String label, String id, boolean items, Consumer<String> set) {
        float a = Ui.surface(Anim.id("builderBlock" + label, x), x, y, x + w, y + 24, 6, false);
        Gfx.item(Shopping.stack(id), x + 5, y + 4, 16);
        Gfx.small(Gfx.clipSmall(label, w - 46), x + 27, y + 4, Gfx.MUTED);
        Gfx.text(Gfx.clip(Shopping.name(id), w - 46), x + 27, y + 12, Gfx.TEXT);
        Icon.PENCIL.draw(x + w - 12, y + 12, 8, Gfx.lerpColor(Gfx.DIM, Gfx.ACCENT, a));
        Ui.hit(x, y, x + w, y + 24, () -> Ui.popup(new BlockPicker(items, picked -> {
            set.accept(picked);
            FroschConfig.save();
        }), x, y + 26));
        return y + 28;
    }

    /** Small buttons that switch kinds of blocks on and off. The last one stays on. Returns the y below them. */
    static int kinds(int x, int y, int w) {
        BuilderSettings c = settings();
        int left = x;
        for (BlockTones.Kind k : BlockTones.Kind.values()) {
            if (k == BlockTones.Kind.OTHER) continue;
            if (x > left && x + Gfx.width(k.title) + 16 > left + w) {
                x = left;
                y += 20;
            }
            x = Ui.chip(x, y, k.title, (c.kinds & k.bit()) != 0, () -> {
                if (c.kinds != k.bit()) c.kinds ^= k.bit();
                FroschConfig.save();
            });
        }
        return y + 22;
    }

    /** Shown while the textures are being read, which takes about a second once. */
    static int loading(int x, int y, int w) {
        Ui.card(x, y, x + w, y + 52);
        Ui.spinner(x + w / 2f, y + 19, 8);
        Gfx.smallCentered("Looking at the colors of all blocks", x + w / 2f, y + 36, Gfx.MUTED);
        return y + 56;
    }
}
