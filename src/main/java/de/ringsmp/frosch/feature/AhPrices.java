package de.ringsmp.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.ringsmp.frosch.FroschClient;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AH checker: when you look through /ah or /orders, the mod notes the prices it sees there.
 * Hovering over an item anywhere then shows the cheapest AH price and the best order price
 * per item. It only reads what is on your screen; nothing is clicked or sent.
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
        boolean o = isOrder != null ? isOrder : orderWords && !ahWords;
        if (isOrder == null && !orderWords && !ahWords) return; // some other shop menu
        double perItem = each ? price : price / Math.max(1, stack.getCount());
        String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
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

    /** Adds the AH and order price lines to an item's tooltip. */
    public static void tooltip(ItemStack stack, List<Component> lines) {
        load();
        if (stack.isEmpty() || ah.isEmpty() && order.isEmpty()) return;
        String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        line(lines, "AH: ", ah.get(key), stack.getCount(), ChatFormatting.GOLD);
        line(lines, "Order: ", order.get(key), stack.getCount(), ChatFormatting.AQUA);
    }

    private static void line(List<Component> lines, String label, Seen s, int count, ChatFormatting color) {
        if (s == null) return;
        String text = Money.fmt(s.each()) + " each" + (count > 1 ? " · x" + count + " = " + Money.fmt(s.each() * count) : "");
        lines.add(Component.literal(label).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(text).withStyle(color))
                .append(Component.literal(" (" + age(s.at()) + ")").withStyle(ChatFormatting.DARK_GRAY)));
    }

    private static String age(long at) {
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
            if (all != null) {
                if (all.get("ah") != null) ah = new HashMap<>(all.get("ah"));
                if (all.get("order") != null) order = new HashMap<>(all.get("order"));
            }
        } catch (Exception e) {
            FroschClient.LOG.warn("Preisliste nicht lesbar: {}", e.toString());
        }
    }

    private static void save() {
        dirty = false;
        lastSave = System.currentTimeMillis();
        try {
            Files.writeString(FILE, new Gson().toJson(Map.of("ah", ah, "order", order)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            FroschClient.LOG.warn("Preisliste nicht gespeichert: {}", e.toString());
        }
    }
}
