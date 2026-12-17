package de.ringsmp.frosch.ui.pages;

import de.ringsmp.frosch.FroschConfig;
import de.ringsmp.frosch.feature.ItemLooks;
import de.ringsmp.frosch.ui.Gfx;
import de.ringsmp.frosch.ui.Icons;
import de.ringsmp.frosch.ui.Page;
import de.ringsmp.frosch.ui.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/** Search an item and change its size on the ground and its size and position in your hand. */
public class ItemModelPage extends Page {
    private record Entry(Item item, String id, String name, ItemStack stack) {
    }

    private static final int MAX_RESULTS = 24;
    private static List<Entry> all;
    private EditBox search;
    private String query = "";
    private Entry selected;

    @Override
    public void init() {
        search = box("Search item …", 40, v -> query = v.trim().toLowerCase(Locale.ROOT));
        search.setValue(query);
    }

    private static List<Entry> all() {
        if (all == null) {
            List<Entry> list = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR) continue;
                ItemStack st = Icons.of(item);
                String name = Component.translatable(item.getDescriptionId()).getString();
                list.add(new Entry(item, BuiltInRegistries.ITEM.getKey(item).toString(), name, st));
            }
            all = list;
        }
        return all;
    }

    private static Entry entry(String id) {
        for (Entry e : all()) if (e.id.equals(id)) return e;
        return null;
    }

    @Override
    public boolean enter() {
        if (search == null || !search.isFocused()) return false;
        List<Entry> r = results();
        if (!r.isEmpty()) selected = r.get(0);
        return true;
    }

    private List<Entry> results() {
        List<Entry> out = new ArrayList<>();
        if (query.isEmpty()) return out;
        for (Entry e : all()) {
            if (e.name.toLowerCase(Locale.ROOT).contains(query) || e.id.contains(query.replace(' ', '_'))) {
                out.add(e);
                if (out.size() >= MAX_RESULTS) break;
            }
        }
        return out;
    }

    @Override
    public int render(GuiGraphicsExtractor g, int y) {
        FroschConfig c = FroschConfig.get();
        y = Gfx.wrap(g, "Search an item and change how big it is on the ground and how it sits in your hand. "
                + "Only you see this.", x1, y, w(), Gfx.MUTED) + 4;
        Ui.field(g, search, x1, y, w());
        y += 24;

        List<Entry> list = results();
        if (query.isEmpty()) {
            List<Entry> changed = new ArrayList<>();
            for (String id : c.itemLooks.keySet()) {
                Entry e = entry(id);
                if (e != null) changed.add(e);
            }
            if (!changed.isEmpty()) y = Ui.section(g, x1, y, w(), "Changed items");
            list = changed;
        } else if (list.isEmpty()) {
            Gfx.text(g, "No item found.", x1 + 2, y + 4, Gfx.DIM);
            y += 18;
        }
        y = grid(g, y, list);

        if (selected != null) y = editor(g, y + 6, c);
        else if (query.isEmpty() && c.itemLooks.isEmpty()) {
            Gfx.text(g, "Type a name, e.g. \"totem\" or \"sword\".", x1 + 2, y + 4, Gfx.DIM);
            y += 18;
        }
        return y;
    }

    private int grid(GuiGraphicsExtractor g, int y, List<Entry> list) {
        int cols = Math.max(2, w() / 130), gap = 6;
        int tw = (w() - gap * (cols - 1)) / cols;
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            int tx = x1 + (i % cols) * (tw + gap);
            int ty = y + (i / cols) * 26;
            boolean sel = selected != null && selected.item == e.item;
            boolean hover = Ui.over(tx, ty, tx + tw, ty + 22);
            Gfx.round(g, tx, ty, tx + tw, ty + 22, 6, sel ? Gfx.alpha(Gfx.ACCENT, 0.35f) : hover ? Gfx.CARD_HOVER : Gfx.CARD);
            g.item(e.stack, tx + 3, ty + 3);
            Gfx.text(g, Gfx.clip(e.name, tw - 28), tx + 23, ty + 7, sel ? Gfx.ACCENT : Gfx.TEXT);
            Ui.hit(tx, ty, tx + tw, ty + 22, () -> selected = e);
        }
        return y + ((list.size() + cols - 1) / cols) * 26;
    }

    private int editor(GuiGraphicsExtractor g, int y, FroschConfig c) {
        Entry e = selected;
        FroschConfig.ItemLook l = c.itemLooks.get(e.id);
        FroschConfig.ItemLook v = l != null ? l : new FroschConfig.ItemLook();
        y = Ui.section(g, x1, y, w(), e.name);
        Gfx.round(g, x1, y, x1 + 40, y + 40, 8, Gfx.CARD);
        g.pose().pushMatrix();
        g.pose().translate(x1 + 4, y + 4);
        g.pose().scale(2f, 2f);
        g.item(e.stack, 0, 0);
        g.pose().popMatrix();
        int tw = x2 - 88 - (x1 + 48);
        Gfx.text(g, Gfx.clip(e.id, tw), x1 + 48, y + 6, Gfx.MUTED);
        Gfx.text(g, Gfx.clip("Shows right away in the game.", tw), x1 + 48, y + 20, Gfx.DIM);
        Ui.button(g, x2 - 80, y + 10, 80, 20, "Reset", () -> {
            c.itemLooks.remove(e.id);
            ItemLooks.changed();
            FroschConfig.save();
        });
        y += 48;
        y = slider(g, y, "Size on ground", v, 10, 400, 5, " %", l2 -> l2.ground, (l2, n) -> l2.ground = n);
        y = Ui.section(g, x1, y + 2, w(), "In your hand");
        y = slider(g, y, "Size", v, 10, 300, 5, " %", l2 -> l2.hand, (l2, n) -> l2.hand = n);
        y = slider(g, y, "Left / right", v, -100, 100, 1, "", l2 -> l2.handX, (l2, n) -> l2.handX = n);
        y = slider(g, y, "Down / up", v, -100, 100, 1, "", l2 -> l2.handY, (l2, n) -> l2.handY = n);
        y = slider(g, y, "Far / near", v, -100, 100, 1, "", l2 -> l2.handZ, (l2, n) -> l2.handZ = n);
        y = slider(g, y, "Tilt forward", v, -180, 180, 5, "°", l2 -> l2.tiltX, (l2, n) -> l2.tiltX = n);
        y = slider(g, y, "Turn", v, -180, 180, 5, "°", l2 -> l2.tiltY, (l2, n) -> l2.tiltY = n);
        y = slider(g, y, "Roll", v, -180, 180, 5, "°", l2 -> l2.tiltZ, (l2, n) -> l2.tiltZ = n);
        return y;
    }

    /** A slider for one value of the selected item; keeps the list clean when everything is back to normal. */
    private int slider(GuiGraphicsExtractor g, int y, String label, FroschConfig.ItemLook shown, int min, int max, int step, String unit,
                       ToIntFunction<FroschConfig.ItemLook> get, ObjIntConsumer<FroschConfig.ItemLook> set) {
        String id = selected.id;
        int value = get.applyAsInt(shown);
        return Ui.slider(g, x1, y, w(), label, value, min, max, step, unit, n -> {
            FroschConfig.ItemLook l = FroschConfig.get().itemLooks.computeIfAbsent(id, k -> new FroschConfig.ItemLook());
            set.accept(l, n);
            if (l.isDefault()) FroschConfig.get().itemLooks.remove(id);
            ItemLooks.changed();
        });
    }
}
