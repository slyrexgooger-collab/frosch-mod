package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.slyrex.frosch.FroschClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Price list: when you look through /ah or /orders, the mod notes the prices it sees there. It then
 * knows the cheapest AH price and the best order price per item. It only reads what is on your
 * screen; nothing is clicked or sent.
 */
public final class AhPrices {
    /** Lowest AH or highest order price per item, and when it was seen. */
    public record Seen(double each, long at) {
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod-prices.json");
    private static final Pattern MONEY = Pattern.compile("\\$\\s*([0-9][0-9.,]*\\s*[kKmMbB]?)");
    /** A price older than this is replaced instead of compared. */
    private static final long FRESH = 6 * 3600_000L;

    private static Map<String, Seen> ah = new HashMap<>(), order = new HashMap<>();
    private static boolean loaded, dirty;
    private static long lastSave;

    private AhPrices() {
    }

    /** Called a few times a second: reads the prices of an open AH or orders menu. */
    public static void tick(Minecraft mc) {
        load();
        if (mc.gui.screen() instanceof AbstractContainerScreen<?> screen) {
            String title = screen.getTitle().getString().toLowerCase(Locale.ROOT);
            Boolean isOrder = title.contains("order") || title.contains("auftr") ? Boolean.TRUE
                    : title.matches(".*\\b(ah|auction|auktion)s?\\b.*") ? Boolean.FALSE : null;
            for (Slot slot : screen.getMenu().slots) {
                if (!(slot.container instanceof Inventory) && slot.hasItem()) read(slot.getItem(), isOrder);
            }
        }
        if (dirty && System.currentTimeMillis() - lastSave > 10_000) save();
    }

    /** One listing: finds its price in the lore. isOrder null = the menu title did not say, the lore decides. */
    private static void read(ItemStack stack, Boolean isOrder) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return;
        Double price = null;
        boolean each = false, orderWords = false, ahWords = false;
        for (Component line : lore.lines()) {
            String s = line.getString().toLowerCase(Locale.ROOT);
            Matcher m = MONEY.matcher(s);
            if (price == null && m.find()) price = Money.parse(m.group(1));
            if (s.contains("each") || s.contains("per item") || s.contains("pro stück") || s.contains("/item")) each = true;
            if (s.contains("order")) orderWords = true;
            if (s.contains("seller") || s.contains("verkäufer") || s.contains("expires") || s.contains("läuft ab")) ahWords = true;
        }
        if (price == null || price <= 0) return;
        if (isOrder == null && !orderWords && !ahWords) return; // some other shop menu
        boolean o = isOrder != null ? isOrder : orderWords && !ahWords;
        double perItem = each ? price : price / Math.max(1, stack.getCount());
        String key = key(stack);
        Map<String, Seen> map = o ? order : ah;
        Seen old = map.get(key);
        long now = System.currentTimeMillis();
        boolean better = old == null || now - old.at() > FRESH || (o ? perItem > old.each() : perItem < old.each());
        if (better) {
            map.put(key, new Seen(perItem, now));
            dirty = true;
        } else if (Math.abs(perItem - old.each()) < 1e-9) {
            map.put(key, new Seen(old.each(), now)); // seen again: still current
        }
    }

    private static String key(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** Price of one item: the cheapest in the AH, else the best order. Null when it was never seen. */
    public static Double price(ItemStack stack) {
        load();
        if (stack.isEmpty()) return null;
        Seen s = ah.getOrDefault(key(stack), order.get(key(stack)));
        return s == null ? null : s.each();
    }

    /** What a list of stacks is worth, as far as the prices are known. */
    public static double value(Iterable<ItemStack> stacks) {
        double sum = 0;
        for (ItemStack s : stacks) {
            Double each = price(s);
            if (each != null) sum += each * s.getCount();
        }
        return sum;
    }

    // ---------- the list in the menu ----------

    /** Ids of all items with a known price, sorted by name. */
    public static List<String> known() {
        load();
        TreeSet<String> all = new TreeSet<>(ah.keySet());
        all.addAll(order.keySet());
        return List.copyOf(all);
    }

    public static Seen ah(String id) {
        return ah.get(id);
    }

    public static Seen order(String id) {
        return order.get(id);
    }

    public static void forget() {
        ah.clear();
        order.clear();
        save();
    }

    // ---------- tooltip ----------

    /** Adds the AH and order price to an item's tooltip. */
    static void tooltip(ItemStack stack, List<Component> lines) {
        load();
        if (stack.isEmpty() || ah.isEmpty() && order.isEmpty()) return;
        line(lines, "AH: ", ah.get(key(stack)), stack.getCount(), ChatFormatting.GOLD);
        line(lines, "Order: ", order.get(key(stack)), stack.getCount(), ChatFormatting.AQUA);
    }

    private static void line(List<Component> lines, String label, Seen s, int count, ChatFormatting color) {
        if (s == null) return;
        String text = Money.fmt(s.each()) + " each" + (count > 1 ? " · x" + count + " = " + Money.fmt(s.each() * count) : "");
        lines.add(Component.literal(label).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(text).withStyle(color))
                .append(Component.literal(" (" + age(s.at()) + ")").withStyle(ChatFormatting.DARK_GRAY)));
    }

    public static String age(long at) {
        long min = (System.currentTimeMillis() - at) / 60_000;
        if (min < 1) return "just now";
        if (min < 60) return min + " min ago";
        if (min < 48 * 60) return min / 60 + " h ago";
        return min / 1440 + " days ago";
    }

    // ---------- saving ----------

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (!Files.exists(FILE)) return;
            Map<String, Map<String, Seen>> all = new Gson().fromJson(Files.readString(FILE, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, Map<String, Seen>>>() { }.getType());
            if (all == null) return;
            if (all.get("ah") != null) ah = new HashMap<>(all.get("ah"));
            if (all.get("order") != null) order = new HashMap<>(all.get("order"));
        } catch (Exception e) {
            FroschClient.LOG.warn("Could not read the price list: {}", e.toString());
        }
    }

    private static void save() {
        dirty = false;
        lastSave = System.currentTimeMillis();
        try {
            Files.writeString(FILE, new Gson().toJson(Map.of("ah", ah, "order", order)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            FroschClient.LOG.warn("Could not save the price list: {}", e.toString());
        }
    }
}
