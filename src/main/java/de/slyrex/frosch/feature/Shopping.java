package de.slyrex.frosch.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.slyrex.frosch.Calc;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.config.BuilderSettings.Want;
import de.slyrex.frosch.ui.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The shopping list of the builder tools, and how much of it the player already carries. */
public final class Shopping {
    private static final int MOST = 9_999_999;
    private static final Map<String, ItemStack> STACKS = new HashMap<>();
    /** What the player has with them, also inside of boxes. It is counted twice a second while somebody asks. */
    private static final Map<String, Integer> HAVE = new HashMap<>();
    private static long counted;

    private Shopping() {
    }

    public static List<Want> list() {
        BuilderSettings c = FroschConfig.get().builder;
        if (c.list == null) c.list = new ArrayList<>();
        c.list.removeIf(w -> w == null || w.item == null || w.amount < 1);
        return c.list;
    }

    /** Puts something on the list, or more of it when it is already there. */
    public static void add(String item, int amount) {
        if (amount < 1 || stack(item).isEmpty()) return;
        Want w = list().stream().filter(x -> x.item.equals(item)).findFirst().orElse(null);
        if (w == null) {
            w = new Want();
            w.item = item;
            w.amount = 0;
            list().add(w);
        }
        // Want.amount may never be 0 when the list is read again
        w.amount = (int) Math.min(MOST, (long) w.amount + amount);
        w.done = false;
        FroschConfig.save();
    }

    /** The item with this id; empty when the game does not have it. */
    public static ItemStack stack(String id) {
        return STACKS.computeIfAbsent(id, k -> {
            Identifier at = Identifier.tryParse(k);
            return at == null || !BuiltInRegistries.ITEM.containsKey(at) ? ItemStack.EMPTY : Icons.of(BuiltInRegistries.ITEM.getValue(at));
        });
    }

    public static String name(String id) {
        ItemStack stack = stack(id);
        return stack.isEmpty() ? id : stack.getHoverName().getString();
    }

    /** How many of an item the player carries. */
    public static int have(String id) {
        long now = System.currentTimeMillis();
        var player = Minecraft.getInstance().player;
        if (now - counted > 500) {
            counted = now;
            HAVE.clear();
            if (player != null) {
                Inventory mine = player.getInventory();
                for (int i = 0; i < mine.getContainerSize(); i++) count(mine.getItem(i), 1);
            }
        }
        return HAVE.getOrDefault(id, 0);
    }

    private static void count(ItemStack stack, int times) {
        if (stack.isEmpty() || stack.is(Items.AIR)) return;
        HAVE.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount() * times, Integer::sum);
        ItemContainerContents box = stack.get(DataComponents.CONTAINER);
        if (box != null) box.nonEmptyItemCopyStream().filter(s -> !s.isEmpty()).forEach(s -> count(s, stack.getCount() * times));
    }

    /** True when something is ticked off or the player carries enough of it. */
    public static boolean done(Want w) {
        return w.done || have(w.item) >= w.amount;
    }

    /** The first thing that is still missing, for the HUD: "Bricks 64 / 320". */
    public static String next() {
        for (Want w : list()) if (!done(w)) return name(w.item) + " " + Calc.formatLong(have(w.item)) + " / " + Calc.formatLong(w.amount);
        return "";
    }

    /** The whole list as text. */
    public static String text() {
        StringBuilder out = new StringBuilder();
        for (Want w : list()) {
            String stacks = Calc.formatStacks(w.amount);
            out.append(w.done ? "[x] " : "[ ] ").append(w.amount).append(" ").append(name(w.item)).append(stacks.isEmpty() ? "" : " (" + stacks + ")").append('\n');
        }
        return out.toString().trim();
    }

    public static String code() {
        JsonObject all = new JsonObject();
        for (Want w : list()) all.addProperty(w.item, w.amount);
        return ShareCode.write("list", all);
    }

    /** Adds the list of a friend. Returns how many things were added. */
    public static int paste(String code) {
        JsonObject all = ShareCode.read("list", code);
        int n = 0;
        if (all != null) for (Map.Entry<String, JsonElement> e : all.entrySet()) {
            if (stack(e.getKey()).isEmpty() || !e.getValue().isJsonPrimitive() || !e.getValue().getAsJsonPrimitive().isNumber()) continue;
            add(e.getKey(), e.getValue().getAsInt());
            n++;
        }
        return n;
    }
}
