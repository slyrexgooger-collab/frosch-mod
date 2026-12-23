package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.feature.AhPrices;
import de.slyrex.frosch.feature.AhPrices.Seen;
import de.slyrex.frosch.feature.Kits;
import de.slyrex.frosch.feature.Money;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Page;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** What the tooltip of an item shows, and the prices the mod saw so far. */
public class TooltipsPage extends Page {
    private final Map<String, ItemStack> stacks = new HashMap<>();
    private final TextField search = new TextField("Search an item", 40).icon(Icon.SEARCH);

    @Override
    public int render(int y) {
        FroschConfig c = FroschConfig.get();
        int half = half(), rx = x1 + half + 8;
        Ui.toggle(x1, y, half, "Durability and food", "Shows how long tools last and how much food gives", c.itemInfo, v -> c.itemInfo = v);
        y = Ui.toggle(rx, y, half, "Shulker boxes", "Shows what is inside while you point at a shulker box", c.shulkerPreview, v -> c.shulkerPreview = v);
        y = Ui.toggle(x1, y, half, "AH and order prices", "Shows the last seen prices in the tooltip of every item", c.ahPrices, v -> c.ahPrices = v);

        List<String> known = AhPrices.known();
        if (known.isEmpty()) {
            y = Ui.section(x1, y + 2, w(), "Price list");
            return Ui.empty(x1, y, w(), Icon.SEARCH, "Look through the /ah or /orders menu of your server, and the prices show up here");
        }
        y = Ui.section(x1, y + 2, w(), "Price list", "Forget all", AhPrices::forget);
        search.draw(x1, y, w());
        y += 24;
        List<String> list = new ArrayList<>();
        String q = search.trimmed().toLowerCase(Locale.ROOT);
        for (String id : known) if (q.isEmpty() || name(id).toLowerCase(Locale.ROOT).contains(q) || id.contains(q)) list.add(id);
        if (list.isEmpty()) return Ui.empty(x1, y, w(), Icon.SEARCH, "No price for this item yet");
        int cols = w() >= 460 ? 2 : 1, cw = cols == 1 ? w() : half;
        for (int i = 0; i < list.size(); i++) {
            int x = i % cols == 0 ? x1 : rx, py = y + i / cols * 30;
            if (Ui.visible(py, py + 26)) price(list.get(i), x, py, cw);
        }
        return y + (list.size() + cols - 1) / cols * 30;
    }

    private ItemStack stack(String id) {
        return stacks.computeIfAbsent(id, k -> Icons.of(Kits.item(k)));
    }

    private String name(String id) {
        return stack(id).getHoverName().getString();
    }

    private void price(String id, int x, int y, int w) {
        Ui.card(x, y, x + w, y + 26);
        Gfx.item(stack(id), x + 6, y + 5, 16);
        Seen ah = AhPrices.ah(id), order = AhPrices.order(id);
        float at = x + w - 8;
        at = part("Order", order, at, y, 0xFF7DD3FC);
        at = part("AH", ah, at, y, Gfx.GOLD);
        Gfx.text(Gfx.clip(name(id), at - x - 30), x + 27, y + 9, Gfx.TEXT);
        Ui.tip(x, y, x + w, y + 26, "Seen " + AhPrices.age(Math.max(ah == null ? 0 : ah.at(), order == null ? 0 : order.at())) + ". Prices are for one item.");
    }

    /** One price, right aligned. Returns the x left of it. */
    private static float part(String label, Seen seen, float right, int y, int color) {
        if (seen == null) return right;
        String value = Money.fmt(seen.each());
        float w = Math.max(Gfx.widthBold(value), Gfx.smallWidth(label));
        Gfx.smallRight(label, right, y + 4, Gfx.DIM);
        Gfx.text(true, Gfx.BODY, value, right - Gfx.measure(true, Gfx.BODY, value), y + 13, color);
        return right - w - 12;
    }
}
