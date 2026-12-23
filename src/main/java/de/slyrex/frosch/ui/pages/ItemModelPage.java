package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.ItemLooks;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.Scene;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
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

/** Pick an item and change its size on the ground and its size and place in the hand. */
public class ItemModelPage extends Page {
    private record Entry(Item item, String id, String name, ItemStack stack) {
    }

    /** Shown while nothing is typed. */
    private static final List<Item> POPULAR = List.of(Items.TOTEM_OF_UNDYING, Items.NETHERITE_SWORD, Items.END_CRYSTAL, Items.MACE, Items.SHIELD,
            Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.OBSIDIAN, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE, Items.EXPERIENCE_BOTTLE, Items.WIND_CHARGE);
    private static List<Entry> all;
    private static Entry selected;

    private final TextField search = new TextField("Search an item", 40).icon(Icon.SEARCH).enter(() -> {
        List<Entry> r = results();
        if (!r.isEmpty()) selected = r.get(0);
    });

    private static List<Entry> all() {
        if (all == null) {
            all = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR) continue;
                all.add(new Entry(item, BuiltInRegistries.ITEM.getKey(item).toString(), Component.translatable(item.getDescriptionId()).getString(), Icons.of(item)));
            }
        }
        return all;
    }

    private static Entry entry(String id) {
        for (Entry e : all()) if (e.id.equals(id)) return e;
        return null;
    }

    /** Matches of the search; without one the changed items, then popular ones. */
    private List<Entry> results() {
        List<Entry> out = new ArrayList<>();
        String q = search.trimmed().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            for (String id : FroschConfig.get().itemLooks.keySet()) {
                Entry e = entry(id);
                if (e != null) out.add(e);
            }
            for (Item item : POPULAR) {
                Entry e = entry(BuiltInRegistries.ITEM.getKey(item).toString());
                if (e != null && !out.contains(e)) out.add(e);
            }
            return out;
        }
        for (Entry e : all()) {
            if (e.name.toLowerCase(Locale.ROOT).contains(q) || e.id.contains(q.replace(' ', '_'))) out.add(e);
            if (out.size() >= 60) break;
        }
        return out;
    }

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        y = Ui.toggle(x1, y, w(), "Items lie on the ground", "Dropped items lie flat instead of floating and turning, and they tumble while they fall", c.flatItems, v -> c.flatItems = v);
        search.draw(x1, y, w());
        y += 24;
        List<Entry> list = results();
        if (list.isEmpty()) return Ui.empty(x1, y, w(), Icon.SEARCH, "No item with this name");
        int size = 26, gap = 4, cols = (w() + gap) / (size + gap);
        float step = (w() + gap) / (float) cols;
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            float x = x1 + i % cols * step, ty = y + i / cols * (size + gap);
            if (!Ui.visible(ty, ty + size)) continue;
            Ui.tile("model" + e.id, x, ty, size, e.stack, e == selected, () -> selected = e);
            if (c.itemLooks.containsKey(e.id)) Gfx.circle(x + size - 4, ty + 4, 2, Gfx.ACCENT);
            Ui.tip(x, ty, x + size, ty + size, e.name);
        }
        y += (list.size() + cols - 1) / cols * (size + gap) + 4;
        if (selected == null) selected = list.getFirst();
        return editor(y);
    }

    private int editor(int y) {
        FroschConfig c = FroschConfig.get();
        Entry e = selected;
        FroschConfig.ItemLook look = c.itemLooks.getOrDefault(e.id, new FroschConfig.ItemLook());
        int left = w() >= 440 ? 150 : 110, h = 112, x = x1 + left + 10, w = x2 - x;

        Scene.draw(x1, y, x1 + left, y + h, 10, 1, true);
        Gfx.outline(x1, y, x1 + left, y + h, 10, Gfx.STROKE);
        ground(e, look, x1 + left * 0.3f, y + h - 15);
        hand(e, look, x1 + left * 0.76f, y + h * 0.62f);
        Ui.button(x1, y + h + 6, left, 18, Icon.UNDO, "Back to normal", () -> {
            c.itemLooks.remove(e.id);
            ItemLooks.changed();
            FroschConfig.save();
        });

        int yr = Ui.section(x, y, w, e.name);
        yr = slider(x, yr, w, "On the ground", look, 10, 400, 5, " %", l -> l.ground, (l, n) -> l.ground = n);
        yr = slider(x, yr, w, "In your hand", look, 10, 300, 5, " %", l -> l.hand, (l, n) -> l.hand = n);
        yr = slider(x, yr, w, "Left / right", look, -100, 100, 1, "", l -> l.handX, (l, n) -> l.handX = n);
        yr = slider(x, yr, w, "Down / up", look, -100, 100, 1, "", l -> l.handY, (l, n) -> l.handY = n);
        yr = slider(x, yr, w, "Far / near", look, -100, 100, 1, "", l -> l.handZ, (l, n) -> l.handZ = n);
        yr = slider(x, yr, w, "Tilt forward", look, -180, 180, 5, "°", l -> l.tiltX, (l, n) -> l.tiltX = n);
        yr = slider(x, yr, w, "Turn", look, -180, 180, 5, "°", l -> l.tiltY, (l, n) -> l.tiltY = n);
        yr = slider(x, yr, w, "Roll", look, -180, 180, 5, "°", l -> l.tiltZ, (l, n) -> l.tiltZ = n);
        return Math.max(y + h + 28, yr);
    }

    /** The item lying on the ground, floating a little like in the game. */
    private static void ground(Entry e, FroschConfig.ItemLook l, float cx, float floor) {
        float size = Math.min(76, 17 * Anim.to("groundSize", l.ground / 100f, 14)), t = Anim.time();
        float flat = Anim.on(Anim.id("groundFlat"), FroschConfig.get().flatItems);
        Gfx.ellipse(cx, floor, size * 0.42f, size * 0.09f, 0x50000000);
        if (flat > 0.5f) {
            Gfx.push();
            Gfx.zoom(1, 1.4f - flat, cx, floor);
            Gfx.item(e.stack, cx - size / 2, floor - size * 0.75f, size);
            Gfx.pop();
            return;
        }
        Gfx.push();
        Gfx.zoom(Math.max(0.12f, Math.abs((float) Math.cos(t * 1.4f))), 1, cx, floor);
        Gfx.item(e.stack, cx - size / 2, floor - size - 2 + 1.5f * (float) Math.sin(t * 2), size);
        Gfx.pop();
    }

    /** Roughly the way the item is held. */
    private static void hand(Entry e, FroschConfig.ItemLook l, float cx, float cy) {
        float size = Math.min(110, 34 * Anim.to("handSize", l.hand / 100f, 14) * (1 + Anim.to("handZ", l.handZ, 14) / 220f));
        float x = cx + Anim.to("handX", l.handX, 14) * 0.5f, y = cy - Anim.to("handY", l.handY, 14) * 0.5f;
        float flatX = (float) Math.cos(Math.toRadians(Anim.to("handTurn", l.tiltY, 14))), flatY = (float) Math.cos(Math.toRadians(Anim.to("handTilt", l.tiltX, 14)));
        Gfx.push();
        Gfx.turn(-Anim.to("handRoll", l.tiltZ, 14), x, y);
        Gfx.zoom(Math.abs(flatX) < 0.1f ? 0.1f : flatX, Math.abs(flatY) < 0.1f ? 0.1f : flatY, x, y);
        Gfx.item(e.stack, x - size / 2, y - size / 2, size);
        Gfx.pop();
    }

    /** Slider for one value; an item with only normal values is taken off the list again. */
    private int slider(int x, int y, int w, String label, FroschConfig.ItemLook shown, int min, int max, int step, String unit,
                       ToIntFunction<FroschConfig.ItemLook> get, ObjIntConsumer<FroschConfig.ItemLook> set) {
        String id = selected.id;
        return Ui.slider(x, y, w, label, get.applyAsInt(shown), min, max, step, unit, n -> {
            FroschConfig.ItemLook l = FroschConfig.get().itemLooks.computeIfAbsent(id, k -> new FroschConfig.ItemLook());
            set.accept(l, n);
            if (l.isDefault()) FroschConfig.get().itemLooks.remove(id);
            ItemLooks.changed();
        });
    }
}
