package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** A popup to choose a block, or any item: a search field and all of them in a grid. */
final class BlockPicker implements Ui.Popup {
    private static final int COLS = 11, CELL = 22, WIDTH = COLS * CELL + 18, HEIGHT = 200;

    /** words are the name and the English id in small letters. */
    private record Choice(String id, String name, String words, ItemStack stack) {
        Choice(String id, String name, ItemStack stack) {
            this(id, name, name.toLowerCase(Locale.ROOT) + " " + id.substring(id.indexOf(':') + 1).replace('_', ' '), stack);
        }
    }

    private final List<Choice> all = new ArrayList<>();
    private List<Choice> shown;
    private final Consumer<String> pick;
    private final Scroll list = new Scroll();
    private final TextField field;

    BlockPicker(boolean items, Consumer<String> pick) {
        this.pick = pick;
        if (items) for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = Icons.of(item);
            if (item != Items.AIR) all.add(new Choice(BuiltInRegistries.ITEM.getKey(item).toString(), stack.getHoverName().getString(), stack));
        }
        else for (BlockTones.Tone t : BlockTones.all()) all.add(new Choice(t.id, t.name, t.stack));
        shown = all;
        field = new TextField(items ? "Search an item" : "Search a block", 40, t -> find()).icon(Icon.SEARCH).enter(() -> {
            if (!shown.isEmpty()) choose(shown.getFirst());
        });
        Ui.focus(field);
    }

    private void find() {
        String[] words = field.trimmed().toLowerCase(Locale.ROOT).split(" ");
        shown = all.stream().filter(c -> {
            for (String w : words) if (!c.words.contains(w)) return false;
            return true;
        }).toList();
        list.top();
    }

    private void choose(Choice c) {
        Ui.closePopup();
        Ui.focus(null);
        pick.accept(c.id);
    }

    @Override
    public int width() {
        return WIDTH;
    }

    @Override
    public int height() {
        return HEIGHT;
    }

    @Override
    public void draw(int x, int y) {
        field.draw(x + 7, y + 7, WIDTH - 14);
        int left = x + 7, top = y + 31, end = y + HEIGHT - 20;
        Choice under = null;
        if (shown.isEmpty()) Gfx.smallCentered(all.isEmpty() ? "One moment, the blocks are being read" : "Nothing found", x + WIDTH / 2f, top + 30, Gfx.MUTED);
        int start = list.begin(left, top, x + WIDTH - 5, end);
        for (int i = 0; i < shown.size(); i++) {
            int cx = left + i % COLS * CELL, cy = start + i / COLS * CELL;
            if (!Ui.visible(cy, cy + CELL)) continue;
            Choice c = shown.get(i);
            boolean over = Ui.over(cx, cy, cx + CELL, cy + CELL);
            float a = Anim.on(Anim.id("pickBlock", i), over), s = 16 + 2 * a;
            if (a > 0.01f) Gfx.round(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, 5, Gfx.alpha(Gfx.ACCENT_BG, a));
            Gfx.item(c.stack, cx + (CELL - s) / 2, cy + (CELL - s) / 2, s);
            Ui.hit(cx, cy, cx + CELL, cy + CELL, () -> choose(c));
            if (over) under = c;
        }
        list.end(start, start + (shown.size() + COLS - 1) / COLS * CELL);
        Gfx.small(under == null ? shown.size() + " to choose from" : Gfx.clipSmall(under.name, WIDTH - 18), x + 9, y + HEIGHT - 13, under == null ? Gfx.DIM : Gfx.TEXT);
    }
}
